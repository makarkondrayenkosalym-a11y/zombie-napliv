package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;

public final class HordeManager {
    private static final int CLUSTER_DISTANCE = 96;
    private static final long SPAWN_RETRY_TICKS = 100L;
    private static final long REINFORCEMENT_INTERVAL_TICKS = 1500L; // 75 seconds
    private static final double REINFORCEMENT_RATIO = 0.25D;
    private static final int MIN_REINFORCEMENT_SIZE = 3;
    private static final int MAX_REINFORCEMENT_SIZE = 10;

    // Retry state is intentionally runtime-only. If the server restarts during
    // a failed attempt, the next tick simply tries again.
    private long retryWorldDay = Long.MIN_VALUE;
    private long nextAttemptGameTime;
    private long notifiedFailureDay = Long.MIN_VALUE;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        MinecraftServer server = event.getServer();
        ServerLevel overworld = server.overworld();
        long dayTime = overworld.getDayTime();
        long worldDay = dayTime / 24000L;
        long timeOfDay = Math.floorMod(dayTime, 24000L);

        // The horde window runs from dusk until dawn. Sleeping through the night
        // naturally skips the remaining waves.
        if (timeOfDay < 12000L || timeOfDay >= 23000L) {
            return;
        }

        HordeSavedData data = HordeSavedData.get(overworld);
        if (!data.isEnabled() || !HordeConfig.ENABLED.get() || overworld.players().isEmpty()) {
            return;
        }

        // Compatibility recovery for old 0.2.5 worlds that recorded a night as
        // triggered even though the failed spawn count was zero.
        if (data.getLastTriggeredDay() == worldDay
                && data.getLastHordeSize() <= 0
                && data.getCurrentNight() > 0) {
            data.setLastTriggeredDay(worldDay - 1L);
        }

        if (retryWorldDay != worldDay) {
            retryWorldDay = worldDay;
            nextAttemptGameTime = 0L;
        }

        long gameTime = overworld.getGameTime();

        // Phase 1: guarantee one initial horde for every active night.
        if (data.getLastTriggeredDay() != worldDay) {
            if (gameTime < nextAttemptGameTime) {
                return;
            }

            // Do not advance progression until at least one horde zombie has
            // actually been added to the world.
            int night = data.getCurrentNight() + 1;
            int powerLevel = data.getPowerOverride() > 0
                    ? data.getPowerOverride()
                    : Math.min(100, Math.max(1, night));
            int size = calculateHordeSize(data, powerLevel);
            int spawned = spawnForOnlinePlayers(overworld, night, powerLevel, size, false);

            if (spawned <= 0) {
                // Retry a failed initial wave every five seconds. This avoids
                // consuming the night because of unsuitable terrain.
                nextAttemptGameTime = gameTime + SPAWN_RETRY_TICKS;
                if (notifiedFailureDay != worldDay) {
                    Component warning = Component.literal(
                            "[Zombie Napliv] Орда задерживается: не нашлось безопасных мест для появления. " +
                            "Мод попробует снова через несколько секунд."
                    );
                    for (ServerPlayer player : overworld.players()) {
                        player.sendSystemMessage(warning);
                    }
                    notifiedFailureDay = worldDay;
                }
                return;
            }

            data.setCurrentNight(night);
            data.setLastHordeSize(spawned);
            data.setLastTriggeredDay(worldDay);
            data.setLastReinforcementGameTime(gameTime);
            nextAttemptGameTime = 0L;
            return;
        }

        // Old saves from 0.2.6 have no reinforcement timestamp. Initialize it
        // on first load, so upgrading mid-night does not instantly dump a wave.
        if (!data.hasLastReinforcementTimestamp()) {
            data.setLastReinforcementGameTime(gameTime);
            return;
        }

        // Phase 2: keep sending smaller reinforcement groups for the whole
        // night, with a paced interval so the server is not flooded every tick.
        if (gameTime - data.getLastReinforcementGameTime() < REINFORCEMENT_INTERVAL_TICKS
                || gameTime < nextAttemptGameTime) {
            return;
        }

        int night = Math.max(1, data.getCurrentNight());
        int powerLevel = data.getEffectivePowerLevel();
        int fullHordeSize = calculateHordeSize(data, powerLevel);
        int reinforcementSize = calculateReinforcementSize(fullHordeSize);
        int spawned = spawnForOnlinePlayers(overworld, night, powerLevel, reinforcementSize, true);

        if (spawned > 0) {
            data.setLastReinforcementGameTime(gameTime);
            nextAttemptGameTime = 0L;
        } else {
            // Keep retrying failed reinforcement placement every five seconds;
            // the successful-wave timestamp is not advanced until mobs spawn.
            nextAttemptGameTime = gameTime + SPAWN_RETRY_TICKS;
        }
    }

    private static int calculateReinforcementSize(int fullHordeSize) {
        int scaled = (int) Math.ceil(fullHordeSize * REINFORCEMENT_RATIO);
        return Math.max(MIN_REINFORCEMENT_SIZE, Math.min(MAX_REINFORCEMENT_SIZE, scaled));
    }

    private static int spawnForOnlinePlayers(ServerLevel level, int night, int powerLevel,
                                             int size, boolean reinforcement) {
        List<Vec3> usedCenters = new ArrayList<>();
        int totalSpawned = 0;
        for (ServerPlayer player : level.players()) {
            Vec3 center = findVillageCenter(level, player);
            boolean alreadyCovered = usedCenters.stream()
                    .anyMatch(existing -> existing.distanceToSqr(center) < CLUSTER_DISTANCE * CLUSTER_DISTANCE);
            if (alreadyCovered) {
                continue;
            }

            usedCenters.add(center);
            int spawned = spawnHorde(level, center, powerLevel, size);

            // If the village center has no usable terrain (for example, it is
            // boxed in by buildings), make a second attempt around the player.
            if (spawned == 0 && center.distanceToSqr(player.position()) > 4.0D) {
                spawned = spawnHorde(level, player.position(), powerLevel, size);
            }
            totalSpawned += spawned;

            if (spawned > 0) {
                String alert = reinforcement
                        ? "Подкрепление орды прибыло к деревне!"
                        : powerLevel >= 15
                            ? "ОСАДА! К деревне идёт усиленная орда!"
                            : powerLevel >= 8
                                ? "Внимание! К деревне приближается большая орда."
                                : "К деревне приближается орда зомби.";
                Component warning = Component.literal(
                        "[Zombie Napliv] " + alert + " Ночь мира " + night
                                + ", сила орды " + powerLevel + ", замечено зомби: " + spawned + "."
                );
                for (ServerPlayer nearby : level.players()) {
                    if (nearby.distanceToSqr(center.x, center.y, center.z) <= 128.0D * 128.0D) {
                        nearby.sendSystemMessage(warning);
                    }
                }
            }
        }
        return totalSpawned;
    }

    public static int spawnForPlayer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        HordeSavedData data = HordeSavedData.get(level.getServer().overworld());
        int night = Math.max(1, data.getCurrentNight());
        int powerLevel = data.getEffectivePowerLevel();
        int size = calculateHordeSize(data, powerLevel);
        // Manual test spawns must not overwrite the saved automatic-wave
        // result; the night migration uses that value to detect old failed waves.
        return spawnHorde(level, findVillageCenter(level, player), powerLevel, size);
    }

    private static int calculateHordeSize(HordeSavedData data, int powerLevel) {
        if (data.getSizeOverride() > 0) {
            return data.getSizeOverride();
        }

        int normal = HordeConfig.BASE_HORDE_SIZE.get()
                + Math.max(0, powerLevel - 1) * HordeConfig.GROWTH_PER_NIGHT.get();
        double difficultyMultiplier = switch (data.getDifficulty()) {
            case "easy" -> 0.75D;
            case "hard" -> 1.25D;
            default -> 1.0D;
        };
        int calculated = (int) Math.round(normal * difficultyMultiplier);
        return Math.max(1, Math.min(HordeConfig.MAX_HORDE_SIZE.get(), calculated));
    }

    private static Vec3 findVillageCenter(ServerLevel level, ServerPlayer player) {
        AABB searchBox = player.getBoundingBox().inflate(64.0D, 24.0D, 64.0D);
        Villager nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (Villager villager : level.getEntitiesOfClass(Villager.class, searchBox, Villager::isAlive)) {
            double distance = player.distanceToSqr(villager);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = villager;
            }
        }

        return nearest == null ? player.position() : nearest.position();
    }

    private static int spawnHorde(ServerLevel level, Vec3 center, int night, int size) {
        RandomSource random = level.random;
        HordeSavedData data = HordeSavedData.get(level.getServer().overworld());
        int spawned = 0;

        for (int i = 0; i < size; i++) {
            BlockPos spawnPos = findSpawnPosition(level, center, random);
            if (spawnPos == null) {
                continue;
            }

            Zombie zombie = EntityType.ZOMBIE.create(level);
            if (zombie == null) {
                continue;
            }

            zombie.moveTo(
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5D,
                    random.nextFloat() * 360.0F,
                    0.0F
            );

            if (!level.noCollision(zombie)) {
                continue;
            }

            configureHordeZombie(zombie, night, data.getDifficulty(), random);
            if (level.addFreshEntity(zombie)) {
                spawned++;
            }
        }

        return spawned;
    }

    private static BlockPos findSpawnPosition(ServerLevel level, Vec3 center, RandomSource random) {
        int minRadius = Math.min(HordeConfig.MIN_SPAWN_RADIUS.get(), HordeConfig.MAX_SPAWN_RADIUS.get());
        int maxRadius = Math.max(HordeConfig.MIN_SPAWN_RADIUS.get(), HordeConfig.MAX_SPAWN_RADIUS.get());

        for (int attempt = 0; attempt < 72; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int radius = minRadius + random.nextInt(Math.max(1, maxRadius - minRadius + 1));
            int x = (int) Math.floor(center.x + Math.cos(angle) * radius);
            int z = (int) Math.floor(center.z + Math.sin(angle) * radius);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos pos = new BlockPos(x, y, z);
            BlockState ground = level.getBlockState(pos.below());

            if (y <= level.getMinBuildHeight() + 1
                    || !level.getBlockState(pos).isAir()
                    || !level.getBlockState(pos.above()).isAir()
                    || !ground.isSolidRender(level, pos.below())
                    || !ground.getFluidState().isEmpty()) {
                continue;
            }

            return pos;
        }

        return null;
    }

    private static void configureHordeZombie(Zombie zombie, int night, String difficulty, RandomSource random) {
        zombie.getPersistentData().putBoolean(HordeZombieLogic.HORDE_TAG, true);
        zombie.getPersistentData().putInt(HordeZombieLogic.NIGHT_TAG, night);

        double difficultySpeed = difficulty.equals("hard") ? 1.10D : difficulty.equals("easy") ? 0.92D : 1.0D;
        double difficultyDamage = difficulty.equals("hard") ? 1.20D : difficulty.equals("easy") ? 0.85D : 1.0D;

        // Existing variants keep their established chances and unlock nights.
        boolean leader = night >= 12 && random.nextFloat() < Math.min(0.045F, 0.010F + (night - 12) * 0.0025F);
        boolean tank = !leader && night >= 14
                && random.nextFloat() < Math.min(0.12F, 0.018F + (night - 14) * 0.0015F);
        boolean hunter = !leader && !tank && night >= 9
                && random.nextFloat() < Math.min(0.16F, 0.035F + (night - 9) * 0.004F);
        boolean heavy = !leader && !tank && !hunter && night >= 4
                && random.nextFloat() < Math.min(0.18F, 0.025F + night * 0.008F);
        boolean runner = !leader && !tank && !hunter && !heavy && night >= 5
                && random.nextFloat() < Math.min(0.20F, 0.045F + night * 0.004F);
        boolean breacher = !leader && !tank && !hunter && !heavy && !runner && night >= 8
                && random.nextFloat() < Math.min(0.18F, 0.025F + night * 0.004F);
        boolean bomber = !leader && !tank && !hunter && !heavy && !runner && !breacher && night >= 5
                && random.nextFloat() < Math.min(0.10F, 0.018F + night * 0.003F);
        boolean screamer = !leader && !tank && !hunter && !heavy && !runner && !breacher && !bomber && night >= 7
                && random.nextFloat() < Math.min(0.09F, 0.020F + night * 0.0025F);
        boolean spitter = !leader && !tank && !hunter && !heavy && !runner && !breacher && !bomber && !screamer
                && night >= 10 && random.nextFloat() < Math.min(0.085F, 0.018F + night * 0.002F);

        // Ten new special roles are selected only after the established roles.
        // This keeps the old variants' appearance rates intact and leaves normal
        // zombies in the mix even on late nights.
        boolean oldSpecial = leader || tank || hunter || heavy || runner || breacher || bomber || screamer || spitter;
        boolean leaper = !oldSpecial && night >= 6 && random.nextFloat() < 0.055F;
        boolean frost = !oldSpecial && !leaper && night >= 8 && random.nextFloat() < 0.055F;
        boolean acid = !oldSpecial && !leaper && !frost && night >= 9 && random.nextFloat() < 0.055F;
        boolean medic = !oldSpecial && !leaper && !frost && !acid && night >= 10 && random.nextFloat() < 0.05F;
        boolean shield = !oldSpecial && !leaper && !frost && !acid && !medic && night >= 11
                && random.nextFloat() < 0.05F;
        boolean pyro = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && night >= 12
                && random.nextFloat() < 0.05F;
        boolean electric = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro
                && night >= 13 && random.nextFloat() < 0.05F;
        boolean shadow = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && night >= 15 && random.nextFloat() < 0.045F;
        boolean flyer = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && !shadow && night >= 16 && random.nextFloat() < 0.05F;
        boolean berserker = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && !shadow && !flyer && night >= 18 && random.nextFloat() < 0.05F;
        boolean elite = night >= 5 && random.nextFloat() < Math.min(0.22F, 0.015F + night * 0.009F);

        zombie.getPersistentData().putBoolean(HordeZombieLogic.LEADER_TAG, leader);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.TANK_TAG, tank);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.HUNTER_TAG, hunter);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.HEAVY_TAG, heavy);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.RUNNER_TAG, runner);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.BREACHER_TAG, breacher);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.BOMBER_TAG, bomber);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.SCREAMER_TAG, screamer);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.SPITTER_TAG, spitter);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.LEAPER_TAG, leaper);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.FROST_TAG, frost);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.ACID_TAG, acid);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.MEDIC_TAG, medic);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.SHIELD_TAG, shield);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.PYRO_TAG, pyro);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.ELECTRIC_TAG, electric);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.SHADOW_TAG, shadow);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.FLYER_TAG, flyer);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.BERSERKER_TAG, berserker);

        AttributeInstance speed = zombie.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            double nightSpeed = 0.23D + Math.min(0.17D, Math.max(0, night - 1) * 0.006D);
            double roleSpeed = runner ? 1.42D : hunter ? 1.55D : shadow ? 1.42D
                    : bomber ? 1.16D : leaper ? 1.14D : flyer ? 1.0D
                    : screamer ? 0.88D : spitter ? 0.92D : shield ? 0.74D
                    : tank ? 0.58D : heavy ? 0.78D : medic ? 0.92D : frost ? 0.90D : 1.0D;
            speed.setBaseValue(nightSpeed * difficultySpeed * roleSpeed);
        }

        AttributeInstance followRange = zombie.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(leader ? 64.0D : flyer ? 56.0D : shadow ? 48.0D
                    : 36.0D + Math.min(40.0D, night * 2.0D));
        }

        AttributeInstance damage = zombie.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            double nightDamage = 3.0D + Math.min(5.0D, Math.max(0, night - 1) * 0.18D);
            double roleDamage = leader ? 1.45D : tank ? 1.65D : berserker ? 1.60D
                    : hunter ? 1.38D : electric ? 1.18D : pyro ? 0.95D : medic ? 0.88D
                    : shield ? 1.08D : heavy ? 1.18D : breacher ? 1.12D
                    : screamer ? 1.08D : spitter ? 0.92D : 1.0D;
            damage.setBaseValue(nightDamage * difficultyDamage * roleDamage);
        }

        double maxHealth = leader ? 64.0D : tank ? 88.0D : shield ? 52.0D : berserker ? 46.0D
                : heavy ? 40.0D : hunter ? 32.0D : frost ? 34.0D : electric ? 34.0D
                : medic ? 30.0D : acid ? 30.0D : leaper ? 30.0D : flyer ? 26.0D
                : pyro ? 28.0D : shadow ? 26.0D : runner ? 18.0D : bomber ? 26.0D
                : screamer ? 32.0D : spitter ? 25.0D
                : 20.0D + Math.min(15.0D, night * 0.60D);
        if (difficulty.equals("hard")) {
            maxHealth *= 1.12D;
        } else if (difficulty.equals("easy")) {
            maxHealth *= 0.90D;
        }
        maxHealth = leader ? Math.min(84.0D, maxHealth)
                : tank ? Math.min(96.0D, maxHealth)
                : shield ? Math.min(60.0D, maxHealth)
                : berserker ? Math.min(54.0D, maxHealth)
                : Math.min(50.0D, maxHealth);

        AttributeInstance health = zombie.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(maxHealth);
            zombie.setHealth((float) maxHealth);
        }

        if (flyer) {
            zombie.setNoGravity(true);
        }

        if (leader) {
            zombie.setCustomName(Component.literal("Вожак орды"));
            zombie.setCustomNameVisible(true);
            equipLeaderArmor(zombie, night);
        } else if (tank) {
            zombie.setCustomName(Component.literal("Танк"));
            zombie.setCustomNameVisible(true);
            equipTankArmor(zombie, night);
        } else if (shield) {
            zombie.setCustomName(Component.literal("Щитоносец"));
            zombie.setCustomNameVisible(true);
            equipShieldArmor(zombie);
        } else if (hunter) {
            zombie.setCustomName(Component.literal("Охотник"));
            zombie.setCustomNameVisible(true);
            equipArmor(zombie, night, elite, random);
        } else {
            if (!runner && !bomber && !screamer && !spitter && !medic && !pyro && !shadow && !flyer) {
                equipArmor(zombie, night, elite, random);
            }
            if (heavy) {
                zombie.setCustomName(Component.literal("Громила"));
            } else if (runner) {
                zombie.setCustomName(Component.literal("Бегун"));
            } else if (breacher) {
                zombie.setCustomName(Component.literal("Проломщик"));
            } else if (bomber) {
                zombie.setCustomName(Component.literal("Подрывник"));
            } else if (screamer) {
                zombie.setCustomName(Component.literal("Крикун"));
            } else if (spitter) {
                zombie.setCustomName(Component.literal("Плевальщик"));
            } else if (leaper) {
                zombie.setCustomName(Component.literal("Прыгун"));
            } else if (frost) {
                zombie.setCustomName(Component.literal("Морозник"));
            } else if (acid) {
                zombie.setCustomName(Component.literal("Кислотник"));
            } else if (medic) {
                zombie.setCustomName(Component.literal("Медик орды"));
            } else if (pyro) {
                zombie.setCustomName(Component.literal("Поджигатель"));
            } else if (electric) {
                zombie.setCustomName(Component.literal("Электрик"));
            } else if (shadow) {
                zombie.setCustomName(Component.literal("Теневой"));
            } else if (flyer) {
                zombie.setCustomName(Component.literal("Летун-стрелок"));
            } else if (berserker) {
                zombie.setCustomName(Component.literal("Берсерк"));
            }
            if (heavy || runner || breacher || bomber || screamer || spitter
                    || leaper || frost || acid || medic || pyro || electric || shadow || flyer || berserker) {
                zombie.setCustomNameVisible(true);
            }
        }

        if (bomber) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TNT));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (screamer) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOAT_HORN));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (spitter || acid) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SLIME_BALL));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (flyer || pyro) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (medic) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GHAST_TEAR));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }

        AttributeInstance armor = zombie.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = zombie.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (shield) {
            if (armor != null) armor.setBaseValue(12.0D);
            if (toughness != null) toughness.setBaseValue(3.0D);
            zombie.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            zombie.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        }

        float babyChance = runner ? Math.min(0.22F, 0.08F + night * 0.005F)
                : Math.min(0.16F, 0.045F + night * 0.006F);
        boolean special = leader || tank || hunter || heavy || bomber || screamer || spitter
                || leaper || frost || acid || medic || shield || pyro || electric || shadow || flyer || berserker;
        if (random.nextFloat() < babyChance && !special) {
            zombie.setBaby(true);
        }

        if (!leader && !tank && !bomber && !screamer && !spitter && !flyer && !pyro) {
            equipRangedWeapon(zombie, night, random);
        }
    }

    private static void equipShieldArmor(Zombie zombie) {
        Item[] armor = {Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.CHAINMAIL_CHESTPLATE, Items.IRON_HELMET};
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < slots.length; i++) {
            zombie.setItemSlot(slots[i], new ItemStack(armor[i]));
            zombie.setDropChance(slots[i], 0.0F);
        }
    }

    private static void equipTankArmor(Zombie zombie, int night) {
        Item[] armor = night >= 30
                ? new Item[]{Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}
                : new Item[]{Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < slots.length; i++) {
            zombie.setItemSlot(slots[i], new ItemStack(armor[i]));
            zombie.setDropChance(slots[i], 0.0F);
        }
    }

    private static void equipLeaderArmor(Zombie zombie, int night) {
        Item[] armor = night >= 20
                ? new Item[]{Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}
                : new Item[]{Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < slots.length; i++) {
            zombie.setItemSlot(slots[i], new ItemStack(armor[i]));
            zombie.setDropChance(slots[i], 0.0F);
        }
    }

    private static void equipArmor(Zombie zombie, int night, boolean elite, RandomSource random) {
        if (night < 2) {
            return;
        }

        float armorChance = night >= 10 ? 0.78F : Math.min(0.68F, 0.10F + night * 0.055F);
        if (random.nextFloat() > armorChance) {
            return;
        }

        Item[] armor;
        boolean diamond = night >= 8 && (elite || random.nextFloat() < Math.min(0.12F, 0.008F + night * 0.004F));
        if (diamond) {
            armor = new Item[]{Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET};
        } else if (night >= 6) {
            armor = new Item[]{Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};
        } else if (night >= 3 && random.nextBoolean()) {
            armor = new Item[]{Items.CHAINMAIL_BOOTS, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_HELMET};
        } else {
            armor = new Item[]{Items.LEATHER_BOOTS, Items.LEATHER_LEGGINGS, Items.LEATHER_CHESTPLATE, Items.LEATHER_HELMET};
        }

        int pieces = night == 2 ? 1 : night >= 10 ? (random.nextFloat() < 0.72F ? 4 : 2 + random.nextInt(2))
                : 1 + random.nextInt(Math.min(3, 1 + night / 2));
        boolean[] selected = new boolean[4];
        for (int i = 0; i < pieces; i++) {
            int slot;
            do {
                slot = random.nextInt(4);
            } while (selected[slot]);
            selected[slot] = true;
            EquipmentSlot equipmentSlot = switch (slot) {
                case 0 -> EquipmentSlot.FEET;
                case 1 -> EquipmentSlot.LEGS;
                case 2 -> EquipmentSlot.CHEST;
                default -> EquipmentSlot.HEAD;
            };
            zombie.setItemSlot(equipmentSlot, new ItemStack(armor[slot]));
            zombie.setDropChance(equipmentSlot, 0.0F);
        }
    }

    private static void equipRangedWeapon(Zombie zombie, int night, RandomSource random) {
        if (night < 3) {
            return;
        }

        // Armed enemies become more common as the siege escalates, but plenty
        // of ordinary melee zombies remain in every wave.
        float rangedChance = Math.min(0.46F, 0.07F + (night - 3) * 0.018F);
        if (random.nextFloat() >= rangedChance) {
            return;
        }

        // TaCZ is optional. When installed, use its real gun API and projectile
        // entities; without it, preserve the old vanilla bow/crossbow behavior.
        if (night >= 8 && random.nextFloat() < 0.70F) {
            float loadout = random.nextFloat();
            String gunId;
            boolean automatic;
            int magazine;

            if (night >= 25 && loadout < 0.07F) {
                gunId = "minigun";
                automatic = true;
                magazine = 120;
            } else if (night >= 21 && loadout < 0.19F) {
                gunId = "pkm";
                automatic = true;
                magazine = 75;
            } else if (night >= 18 && loadout < 0.32F) {
                gunId = "m249";
                automatic = true;
                magazine = 75;
            } else if (night >= 15 && loadout < 0.54F) {
                String[] submachineGuns = {"p90", "hk_mp5a5", "hk_mp7a1", "uzi", "tec_9"};
                gunId = submachineGuns[random.nextInt(submachineGuns.length)];
                automatic = true;
                magazine = 40;
            } else if (night >= 13 && loadout < 0.72F) {
                String[] rifles = {"ak47", "m4a1", "ak12", "mk18"};
                gunId = rifles[random.nextInt(rifles.length)];
                automatic = true;
                magazine = 30;
            } else {
                String[] pistols = {"glock_17", "m1911", "p320", "deagle", "m9a4"};
                gunId = pistols[random.nextInt(pistols.length)];
                automatic = false;
                magazine = 15;
            }

            if (TaczMobWeaponLogic.equip(zombie, gunId, automatic, magazine)) {
                if (!zombie.hasCustomName()) {
                    zombie.setCustomName(Component.literal("Стрелок орды"));
                    zombie.setCustomNameVisible(true);
                }
                return;
            }
        }

        Item weapon = night >= 6 && random.nextFloat() < 0.40F ? Items.CROSSBOW : Items.BOW;
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
        zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public HordeManager() {
    }
}
