package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
    private static final int MAX_REINFORCEMENT_SIZE = 12;
    // Keep old hordes from accumulating forever and dragging down long-running worlds.
    private static final int MAX_ACTIVE_HORDE_MOBS_PER_CLUSTER = 60;
    private static final double ACTIVE_CLUSTER_RADIUS = 96.0D;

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

        HordeSavedData data = HordeSavedData.get(overworld);

        // Check the previous night before any new horde can advance progression.
        // This also catches up safely when the server had no players at dawn.
        rewardCompletedWave(server, data, worldDay, timeOfDay);
        if (timeOfDay < 12000L || timeOfDay >= 23000L) {
            return;
        }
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
                    : Math.max(1, night);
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
            for (ServerPlayer player : overworld.players()) {
                AchievementHandler.awardWaveMilestones(player, night);
            }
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


    private static void rewardCompletedWave(MinecraftServer server, HordeSavedData data,
                                             long worldDay, long timeOfDay) {
        int wave = data.getCurrentNight();
        long lastTriggeredDay = data.getLastTriggeredDay();
        boolean nightEnded = lastTriggeredDay >= 0L
                && (worldDay > lastTriggeredDay
                || (worldDay == lastTriggeredDay && timeOfDay >= 23000L));
        if (!nightEnded || wave <= 0 || data.getLastWaveRewardedNight() >= wave) {
            return;
        }

        boolean paidAtLeastOnePlayer = false;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator()) {
                continue;
            }
            CoinEconomy.awardWaveCompletion(player, wave);
            paidAtLeastOnePlayer = true;
        }

        // Empty or spectator-only servers do not consume the saved reward.
        if (paidAtLeastOnePlayer) {
            data.setLastWaveRewardedNight(wave);
        }
    }

    private static int countActiveHordeMobs(ServerLevel level, Vec3 center) {
        AABB area = new AABB(
                center.x - ACTIVE_CLUSTER_RADIUS, center.y - 48.0D, center.z - ACTIVE_CLUSTER_RADIUS,
                center.x + ACTIVE_CLUSTER_RADIUS, center.y + 48.0D, center.z + ACTIVE_CLUSTER_RADIUS
        );
        return level.getEntitiesOfClass(Mob.class, area,
                mob -> mob.isAlive() && mob.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)).size();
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
            int activeBefore = countActiveHordeMobs(level, center);
            int available = Math.max(0, MAX_ACTIVE_HORDE_MOBS_PER_CLUSTER - activeBefore);

            // A cluster has a hard live-mob budget. At capacity, skip the
            // reinforcement interval instead of retrying every five seconds.
            if (available == 0) {
                if (reinforcement) {
                    HordeSavedData.get(level.getServer().overworld())
                            .setLastReinforcementGameTime(level.getGameTime());
                } else {
                    // A previous night's survivors are already defending this
                    // cluster; do not stall progression by demanding more mobs.
                    totalSpawned += activeBefore;
                }
                continue;
            }

            int requested = Math.min(size, available);
            int spawned = spawnHorde(level, center, night, powerLevel, requested);

            // If the village center has no usable terrain (for example, it is
            // boxed in by buildings), make a second attempt around the player.
            if (spawned == 0 && center.distanceToSqr(player.position()) > 4.0D) {
                int remaining = Math.max(0, MAX_ACTIVE_HORDE_MOBS_PER_CLUSTER
                        - countActiveHordeMobs(level, player.position()));
                if (remaining > 0) {
                    spawned = spawnHorde(level, player.position(), night, powerLevel, Math.min(size, remaining));
                }
            }
            totalSpawned += spawned;

            if (spawned > 0) {
                // One distant warning cue for the start of the night; reinforcements
                // stay quiet so a long siege does not turn into constant horn spam.
                if (!reinforcement) {
                    level.playSound(null, BlockPos.containing(center), SoundEvents.RAID_HORN.value(),
                            SoundSource.HOSTILE, 0.72F, powerLevel >= 15 ? 0.72F : 0.92F);
                    level.sendParticles(ParticleTypes.ASH,
                            center.x, center.y + 0.45D, center.z, 14,
                            2.2D, 0.35D, 2.2D, 0.018D);
                }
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
        return spawnHorde(level, findVillageCenter(level, player), night, powerLevel, size);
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

    private static int spawnHorde(ServerLevel level, Vec3 center, int worldNight, int powerLevel, int size) {
        RandomSource random = level.random;
        HordeSavedData data = HordeSavedData.get(level.getServer().overworld());
        int spawned = 0;
        int regularGiantBrutes = 0;
        int guaranteedRangedGunners = powerLevel >= 50
                ? Math.min(6, Math.max(2, size / 12)) : 0;
        int rangedGunnersAdded = 0;

        for (int i = 0; i < size; i++) {
            Mob mob = createHordeMob(level, powerLevel, random);
            if (mob == null) {
                continue;
            }
            // One roaming Giant Gromila per player cluster; milestone bosses
            // are spawned separately below. Prevents a wave full of 12-block mobs.
            if (mob instanceof Giant && regularGiantBrutes >= 1) {
                mob = EntityType.ZOMBIE.create(level);
                if (mob == null) {
                    continue;
                }
            }

            BlockPos spawnPos = mob instanceof Giant giant
                    ? findLargeSpawnPosition(level, center, random, giant)
                    : findSpawnPosition(level, center, random);
            if (spawnPos == null) {
                continue;
            }

            mob.moveTo(
                    spawnPos.getX() + 0.5D,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5D,
                    random.nextFloat() * 360.0F,
                    0.0F
            );

            if (!level.noCollision(mob)) {
                continue;
            }

            boolean armedGunner = false;
            if (mob instanceof Zombie zombie) {
                configureHordeZombie(zombie, powerLevel, data.getDifficulty(), random);
                armedGunner = isRangedHordeZombie(zombie);
                if (powerLevel >= 50 && !armedGunner
                        && rangedGunnersAdded < guaranteedRangedGunners
                        && canBecomeRangedGunner(zombie)) {
                    equipGuaranteedRangedWeapon(zombie, powerLevel, random);
                    armedGunner = isRangedHordeZombie(zombie);
                }
            } else if (mob instanceof Giant giant) {
                configureGiantBrute(giant, powerLevel);
            } else if (mob instanceof Ravager ravager) {
                configureSiegeRavager(ravager, powerLevel);
            } else {
                configureHordeSkeleton(mob, powerLevel, random);
            }

            if (level.addFreshEntity(mob)) {
                spawned++;
                if (armedGunner) {
                    rangedGunnersAdded++;
                }
                if (mob instanceof Giant && !mob.getPersistentData().getBoolean(HordeZombieLogic.FINAL_BOSS_TAG)) {
                    regularGiantBrutes++;
                }
            }
        }

        // Every twentieth wave brings one huge siege giant. The saved marker
        // prevents reinforcements or a server restart from duplicating it.
        if (worldNight >= 20 && worldNight % 20 == 0 && data.getLastGiantWaveSpawned() < worldNight
                && spawnMilestoneGiant(level, center, worldNight, random, data)) {
            spawned++;
        }

        return spawned;
    }

    private static boolean isRangedHordeZombie(Zombie zombie) {
        return zombie.getPersistentData().getBoolean(TaczMobWeaponLogic.GUNNER_TAG)
                || zombie.getMainHandItem().is(Items.BOW)
                || zombie.getMainHandItem().is(Items.CROSSBOW);
    }

    private static boolean canBecomeRangedGunner(Zombie zombie) {
        var data = zombie.getPersistentData();
        return (!data.contains(HordeZombieLogic.MUTANT_INDEX_TAG)
                || data.getInt(HordeZombieLogic.MUTANT_INDEX_TAG) < 0)
                && !data.getBoolean(HordeZombieLogic.BOMBER_TAG)
                && !data.getBoolean(HordeZombieLogic.SPITTER_TAG)
                && !data.getBoolean(HordeZombieLogic.FLYER_TAG)
                && !data.getBoolean(HordeZombieLogic.PYRO_TAG)
                && !data.getBoolean(HordeZombieLogic.CADAVER_TAG)
                && !data.getBoolean(HordeZombieLogic.PLAGUE_TAG)
                && !data.getBoolean(HordeZombieLogic.SHOCKWAVE_TAG)
                && !data.getBoolean(HordeZombieLogic.SIEGE_BEAST_TAG);
    }

    private static void equipGuaranteedRangedWeapon(Zombie zombie, int wave, RandomSource random) {
        if (wave >= 50) {
            String[] lateGuns = {"m4a1", "ak47", "hk_mp5a5", "p90", "m249", "rpk", "svd"};
            String gunId = lateGuns[random.nextInt(lateGuns.length)];
            boolean automatic = !gunId.equals("svd");
            int magazine = gunId.equals("m249") || gunId.equals("rpk") ? 60
                    : gunId.equals("svd") ? 10 : 30;
            if (TaczMobWeaponLogic.equip(zombie, gunId, automatic, magazine)) {
                zombie.setCustomName(Component.literal("Стрелок орды"));
                zombie.setCustomNameVisible(true);
                return;
            }
        }

        Item weapon = wave >= 60 || random.nextFloat() < 0.65F ? Items.CROSSBOW : Items.BOW;
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
        zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        zombie.setCustomName(Component.literal("Стрелок орды"));
        zombie.setCustomNameVisible(true);
    }

    private static Mob createHordeMob(ServerLevel level, int night, RandomSource random) {
        // Rare oversized Gromilas join the ordinary zombie mix from night 8.
        float giantBruteChance = night < 8 ? 0.0F : Math.min(0.10F, 0.015F + (night - 8) * 0.0012F);
        if (DefaultAttributes.hasSupplier(EntityType.GIANT)
                && random.nextFloat() < giantBruteChance) {
            Giant giant = EntityType.GIANT.create(level);
            if (giant != null) {
                return giant;
            }
        }

        float siegeBeastChance = night < 60 ? 0.0F : Math.min(0.06F, 0.015F + (night - 60) * 0.00045F);
        if (random.nextFloat() < siegeBeastChance) {
            Mob ravager = EntityType.RAVAGER.create(level);
            if (ravager != null) return ravager;
        }

        float skeletonChance = night >= 50 ? Math.min(0.55F, 0.36F + (night - 50) * 0.0014F)
                : night >= 20 ? 0.19F : night >= 8 ? 0.12F : 0.0F;
        if (random.nextFloat() < skeletonChance) {
            EntityType<? extends Mob> skeletonType;
            float witherChance = night >= 40 ? Math.min(0.60F, 0.28F + (night - 40) * 0.0025F) : 0.0F;
            if (night >= 40 && random.nextFloat() < witherChance) {
                skeletonType = EntityType.WITHER_SKELETON;
            } else if (night >= 20 && random.nextFloat() < 0.42F) {
                skeletonType = EntityType.STRAY;
            } else {
                skeletonType = EntityType.SKELETON;
            }
            Mob skeleton = skeletonType.create(level);
            if (skeleton != null) {
                return skeleton;
            }
        }
        return EntityType.ZOMBIE.create(level);
    }

    private static void configureGiantBrute(Giant giant, int wave) {
        giant.getPersistentData().putBoolean(HordeZombieLogic.HORDE_TAG, true);
        giant.getPersistentData().putBoolean(HordeZombieLogic.GIANT_TAG, true);
        giant.getPersistentData().putInt(HordeZombieLogic.NIGHT_TAG, wave);
        giant.setCustomName(Component.literal(wave >= 35 ? "ГРОМИЛА-БОЕЦ" : "ГРОМИЛА-ГИГАНТ"));
        giant.setCustomNameVisible(true);
        giant.setPersistenceRequired();
        giant.setCanPickUpLoot(false);

        double postCenturyTier = Math.max(0.0D, (wave - 100) / 20.0D);
        double maxHealth = Math.min(420.0D, 150.0D + wave * 2.4D)
                * (1.0D + Math.min(1.5D, postCenturyTier * 0.06D));
        setAttribute(giant, Attributes.MAX_HEALTH, maxHealth);
        setAttribute(giant, Attributes.ATTACK_DAMAGE, (14.0D + wave * 0.22D)
                * (1.0D + Math.min(0.75D, postCenturyTier * 0.05D)));
        setAttribute(giant, Attributes.MOVEMENT_SPEED,
                (0.16D + Math.min(0.05D, wave * 0.0005D))
                        * (1.0D + Math.min(0.20D, postCenturyTier * 0.015D)));
        setAttribute(giant, Attributes.ARMOR, 10.0D + Math.min(16.0D, wave * 0.18D)
                + Math.min(8.0D, postCenturyTier * 0.5D));
        setAttribute(giant, Attributes.ARMOR_TOUGHNESS, 3.0D + Math.min(7.0D, wave * 0.08D)
                + Math.min(4.0D, postCenturyTier * 0.3D));
        setAttribute(giant, Attributes.KNOCKBACK_RESISTANCE, 0.85D);
        setAttribute(giant, Attributes.FOLLOW_RANGE, 64.0D);
        giant.setHealth((float) maxHealth);

        Item chestplate = wave >= 60 ? Items.DIAMOND_CHESTPLATE : Items.IRON_CHESTPLATE;
        giant.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chestplate));
        giant.setDropChance(EquipmentSlot.CHEST, 0.0F);
        giant.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        giant.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private static void configureSiegeRavager(Ravager ravager, int wave) {
        ravager.getPersistentData().putBoolean(HordeZombieLogic.HORDE_TAG, true);
        ravager.getPersistentData().putBoolean(HordeZombieLogic.SIEGE_BEAST_TAG, true);
        ravager.getPersistentData().putInt(HordeZombieLogic.NIGHT_TAG, wave);
        ravager.setCustomName(Component.literal("ОСАДНЫЙ ЗВЕРЬ"));
        ravager.setCustomNameVisible(true);
        ravager.setPersistenceRequired();
        ravager.setCanPickUpLoot(false);
        double postCenturyTier = Math.max(0.0D, (wave - 100) / 20.0D);
        double maxHealth = Math.min(600.0D, 140.0D + wave * 1.6D) * (1.0D + Math.min(0.75D, postCenturyTier * 0.05D));
        setAttribute(ravager, Attributes.MAX_HEALTH, maxHealth);
        setAttribute(ravager, Attributes.ATTACK_DAMAGE, (8.0D + wave * 0.08D) * (1.0D + Math.min(0.50D, postCenturyTier * 0.04D)));
        setAttribute(ravager, Attributes.MOVEMENT_SPEED, 0.28D + Math.min(0.06D, wave * 0.0003D));
        setAttribute(ravager, Attributes.ARMOR, 6.0D + Math.min(18.0D, wave * 0.10D));
        setAttribute(ravager, Attributes.KNOCKBACK_RESISTANCE, 0.90D);
        setAttribute(ravager, Attributes.FOLLOW_RANGE, 64.0D);
        ravager.setHealth((float) maxHealth);
    }

    private static void configureHordeSkeleton(Mob skeleton, int night, RandomSource random) {
        boolean wither = skeleton.getType() == EntityType.WITHER_SKELETON;
        boolean stray = skeleton.getType() == EntityType.STRAY;
        skeleton.getPersistentData().putBoolean(HordeZombieLogic.HORDE_TAG, true);
        skeleton.getPersistentData().putBoolean(HordeZombieLogic.SKELETON_TAG, true);
        skeleton.getPersistentData().putInt(HordeZombieLogic.NIGHT_TAG, night);

        String name = wither ? "Костяной рыцарь" : stray ? "Скелет-стужник" : "Скелет-стрелок";
        skeleton.setCustomName(Component.literal(name));
        skeleton.setCustomNameVisible(true);
        skeleton.setPersistenceRequired();

        double postCenturyTier = Math.max(0.0D, (night - 100) / 20.0D);
        double lateHealthMultiplier = 1.0D + Math.min(1.5D, postCenturyTier * 0.08D);
        double lateDamageMultiplier = 1.0D + Math.min(0.75D, postCenturyTier * 0.05D);
        double maxHealth = (wither ? Math.min(110.0D, 35.0D + night * 0.75D)
                : stray ? Math.min(75.0D, 26.0D + night * 0.42D)
                : Math.min(60.0D, 22.0D + night * 0.30D)) * lateHealthMultiplier;
        setAttribute(skeleton, Attributes.MAX_HEALTH, maxHealth);
        setAttribute(skeleton, Attributes.ATTACK_DAMAGE,
                (wither ? 8.0D + night * 0.12D : 2.5D + night * 0.08D) * lateDamageMultiplier);
        setAttribute(skeleton, Attributes.MOVEMENT_SPEED,
                (0.25D + Math.min(0.12D, night * 0.0012D))
                        * (1.0D + Math.min(0.20D, postCenturyTier * 0.015D)));
        skeleton.setHealth((float) maxHealth);

        Item weapon = wither ? (night >= 60 ? Items.NETHERITE_SWORD : Items.IRON_SWORD) : Items.BOW;
        skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
        skeleton.setDropChance(EquipmentSlot.MAINHAND, 0.0F);

        if (night >= 18 && random.nextFloat() < 0.48F) {
            Item helmet = night >= 60 ? Items.DIAMOND_HELMET : Items.IRON_HELMET;
            skeleton.setItemSlot(EquipmentSlot.HEAD, new ItemStack(helmet));
            skeleton.setDropChance(EquipmentSlot.HEAD, 0.0F);
        }
        if (wither && night >= 50) {
            skeleton.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
            skeleton.setDropChance(EquipmentSlot.CHEST, 0.0F);
        }
    }

    private static boolean spawnMilestoneGiant(ServerLevel level, Vec3 center, int wave,
                                                RandomSource random, HordeSavedData data) {
        if (!DefaultAttributes.hasSupplier(EntityType.GIANT)) {
            return false;
        }

        Giant giant;
        try {
            giant = EntityType.GIANT.create(level);
        } catch (RuntimeException exception) {
            return false;
        }
        if (giant == null) {
            return false;
        }

        BlockPos spawnPos = findLargeSpawnPosition(level, center, random, giant);
        if (spawnPos == null) {
            return false;
        }

        giant.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        boolean finalBoss = wave >= 100;
        double postCenturyTier = Math.max(0.0D, (wave - 100) / 20.0D);
        giant.getPersistentData().putBoolean(HordeZombieLogic.HORDE_TAG, true);
        giant.getPersistentData().putBoolean(HordeZombieLogic.GIANT_TAG, true);
        giant.getPersistentData().putBoolean(HordeZombieLogic.FINAL_BOSS_TAG, finalBoss);
        giant.getPersistentData().putInt(HordeZombieLogic.NIGHT_TAG, wave);
        String bossName = wave >= 180 ? "ПРАЙМ-КОЛОСС"
                : wave >= 160 ? "АРХОНТ РОЯ"
                : wave >= 140 ? "УЛЬЕВОЙ КОЛОСС"
                : wave >= 120 ? "ТИТАН РОЯ"
                : finalBoss ? "КОЛОСС ОРДЫ"
                : wave >= 80 ? "Громила-предвестник"
                : wave >= 60 ? "Осадный разрушитель"
                : wave >= 40 ? "Бронированный гигант"
                : "ГРОМИЛА-ТАНК";
        giant.setCustomName(Component.literal(bossName));
        giant.setCustomNameVisible(true);
        giant.setPersistenceRequired();
        giant.setCanPickUpLoot(false);

        double maxHealth = finalBoss ? 2400.0D + postCenturyTier * 400.0D : 280.0D + wave * 7.0D;
        double attackDamage = finalBoss ? 48.0D + postCenturyTier * 3.0D : 17.0D + wave * 0.38D;
        double movementSpeed = finalBoss ? Math.min(0.42D, 0.31D + postCenturyTier * 0.012D) : 0.17D + wave * 0.0007D;
        double armorValue = finalBoss ? Math.min(40.0D, 28.0D + postCenturyTier * 1.5D) : 12.0D + wave * 0.18D;
        setAttribute(giant, Attributes.MAX_HEALTH, maxHealth);
        setAttribute(giant, Attributes.ATTACK_DAMAGE, attackDamage);
        setAttribute(giant, Attributes.MOVEMENT_SPEED, movementSpeed);
        setAttribute(giant, Attributes.ARMOR, armorValue);
        setAttribute(giant, Attributes.ARMOR_TOUGHNESS, finalBoss ? Math.min(20.0D, 12.0D + postCenturyTier) : 4.0D + wave * 0.06D);
        setAttribute(giant, Attributes.KNOCKBACK_RESISTANCE, 1.0D);
        setAttribute(giant, Attributes.FOLLOW_RANGE, 80.0D);
        giant.setHealth((float) maxHealth);

        giant.setItemSlot(EquipmentSlot.MAINHAND,
                new ItemStack(finalBoss ? Items.NETHERITE_AXE : Items.IRON_AXE));
        giant.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        Item armor = finalBoss || wave >= 80 ? Items.NETHERITE_CHESTPLATE
                : wave >= 40 ? Items.DIAMOND_CHESTPLATE : Items.IRON_CHESTPLATE;
        giant.setItemSlot(EquipmentSlot.CHEST, new ItemStack(armor));
        giant.setDropChance(EquipmentSlot.CHEST, 0.0F);

        if (!level.addFreshEntity(giant)) {
            return false;
        }

        data.setLastGiantWaveSpawned(wave);
        String warning = finalBoss
                ? "[Zombie Napliv] ФИНАЛЬНЫЙ БОСС! " + bossName + " ВЫШЕЛ НА ОХОТУ!"
                : "[Zombie Napliv] ОПАСНОСТЬ! Появился огромный " + giant.getCustomName().getString() + ".";
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(Component.literal(warning));
        }
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                giant.getX(), giant.getY() + 0.5D, giant.getZ(), 8, 1.2D, 0.6D, 1.2D, 0.04D);
        return true;
    }

    private static void setAttribute(Mob giant, net.minecraft.world.entity.ai.attributes.Attribute attribute,
                                     double value) {
        AttributeInstance instance = giant.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    private static BlockPos findLargeSpawnPosition(ServerLevel level, Vec3 center,
                                                    RandomSource random, Giant giant) {
        int minRadius = Math.min(HordeConfig.MIN_SPAWN_RADIUS.get(), HordeConfig.MAX_SPAWN_RADIUS.get());
        int maxRadius = Math.max(HordeConfig.MIN_SPAWN_RADIUS.get(), HordeConfig.MAX_SPAWN_RADIUS.get());

        for (int attempt = 0; attempt < 160; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int radius = minRadius + random.nextInt(Math.max(1, maxRadius - minRadius + 1));
            int x = (int) Math.floor(center.x + Math.cos(angle) * radius);
            int z = (int) Math.floor(center.z + Math.sin(angle) * radius);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (y <= level.getMinBuildHeight() + 12) {
                continue;
            }
            giant.moveTo(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            BlockPos groundPos = new BlockPos(x, y - 1, z);
            if (level.getBlockState(groundPos).getFluidState().isEmpty()
                    && level.getBlockState(groundPos).isSolidRender(level, groundPos)
                    && level.noCollision(giant)) {
                return new BlockPos(x, y, z);
            }
        }
        return null;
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
        double postCenturyTier = Math.max(0.0D, (night - 100) / 20.0D);
        double lateHealthMultiplier = 1.0D + Math.min(1.5D, postCenturyTier * 0.08D);
        double lateDamageMultiplier = 1.0D + Math.min(0.75D, postCenturyTier * 0.05D);
        double lateSpeedMultiplier = 1.0D + Math.min(0.20D, postCenturyTier * 0.015D);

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
        // Cadavers are slow, durable infected whose death releases a short-range toxic cloud.
        boolean cadaver = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && !shadow && !flyer && !berserker && night >= 12 && random.nextFloat() < 0.045F;
        boolean plague = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && !shadow && !flyer && !berserker && !cadaver && night >= 24
                && random.nextFloat() < Math.min(0.10F, 0.045F + (night - 24) * 0.0007F);
        boolean shockwave = !oldSpecial && !leaper && !frost && !acid && !medic && !shield && !pyro && !electric
                && !shadow && !flyer && !berserker && !cadaver && !plague && night >= 30
                && random.nextFloat() < Math.min(0.10F, 0.055F + (night - 30) * 0.0005F);

        boolean anotherExistingRole = oldSpecial || leaper || frost || acid || medic || shield || pyro
                || electric || shadow || flyer || berserker || cadaver || plague || shockwave;
        int extraMutantIndex = -1;
        float extraMutantChance = Math.min(0.20F, 0.07F + Math.max(0, night - 20) * 0.0017F);
        if (!anotherExistingRole && night >= 20 && random.nextFloat() < extraMutantChance) {
            int unlockedMutants = Math.min(HordeZombieLogic.EXTRA_MUTANT_COUNT,
                    1 + Math.max(0, night - 20) / 4);
            extraMutantIndex = random.nextInt(unlockedMutants);
        }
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
        zombie.getPersistentData().putBoolean(HordeZombieLogic.CADAVER_TAG, cadaver);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.PLAGUE_TAG, plague);
        zombie.getPersistentData().putBoolean(HordeZombieLogic.SHOCKWAVE_TAG, shockwave);
        // -1 is the explicit "not an extra mutant" value; absent NBT on old
        // saved entities is also treated as -1 by the ability controller.
        zombie.getPersistentData().putInt(HordeZombieLogic.MUTANT_INDEX_TAG, extraMutantIndex);

        AttributeInstance speed = zombie.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            double nightSpeed = 0.23D + Math.min(0.17D, Math.max(0, night - 1) * 0.006D);
            double roleSpeed = runner ? 1.42D : hunter ? 1.55D : shadow ? 1.42D
                    : bomber ? 1.16D : leaper ? 1.14D : flyer ? 1.0D
                    : screamer ? 0.88D : spitter ? 0.92D : shield ? 0.74D
                    : tank ? 0.48D : cadaver ? 0.62D : shockwave ? 0.64D : plague ? 0.84D : heavy ? 0.70D : medic ? 0.92D : frost ? 0.90D : 1.0D;
            double mutantSpeed = switch (extraMutantIndex) {
                case 5, 14 -> 1.34D;
                case 7, 11, 18 -> 0.78D;
                case 0, 3, 4, 9, 13, 17 -> 0.90D;
                default -> 1.0D;
            };
            speed.setBaseValue(nightSpeed * difficultySpeed * roleSpeed * mutantSpeed * lateSpeedMultiplier);
        }

        AttributeInstance followRange = zombie.getAttribute(Attributes.FOLLOW_RANGE);
        if (followRange != null) {
            followRange.setBaseValue(leader ? 64.0D : flyer ? 56.0D : shadow ? 48.0D
                    : 36.0D + Math.min(40.0D, night * 2.0D));
        }

        AttributeInstance damage = zombie.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage != null) {
            double nightDamage = 3.0D + Math.min(5.0D, Math.max(0, night - 1) * 0.18D);
            double roleDamage = leader ? 1.45D : tank ? 1.82D : berserker ? 1.60D
                    : hunter ? 1.38D : electric ? 1.18D : pyro ? 0.95D : medic ? 0.88D
                    : cadaver ? 1.12D : shockwave ? 1.55D : plague ? 1.18D : shield ? 1.08D : heavy ? 1.18D : breacher ? 1.12D
                    : screamer ? 1.08D : spitter ? 0.92D : 1.0D;
            double mutantDamage = switch (extraMutantIndex) {
                case 11, 12, 18 -> 1.30D;
                case 7, 10 -> 1.18D;
                case 0, 3, 17 -> 1.12D;
                case 1, 2, 4, 6, 8, 9, 13, 15, 16, 19 -> 0.90D;
                default -> 1.0D;
            };
            damage.setBaseValue(nightDamage * difficultyDamage * roleDamage * mutantDamage * lateDamageMultiplier);
        }

        double maxHealth = leader ? 76.0D
                : tank ? Math.min(280.0D, 100.0D + night * 2.2D)
                : cadaver ? Math.min(115.0D, 58.0D + night * 0.9D)
                : shockwave ? Math.min(220.0D, 110.0D + night * 0.8D)
                : plague ? Math.min(120.0D, 50.0D + night * 0.9D)
                : shield ? 52.0D : berserker ? 46.0D
                : heavy ? 70.0D + Math.min(80.0D, night * 0.9D) : hunter ? 32.0D : frost ? 34.0D : electric ? 34.0D
                : medic ? 30.0D : acid ? 30.0D : leaper ? 30.0D : flyer ? 26.0D
                : pyro ? 28.0D : shadow ? 26.0D : runner ? 18.0D : bomber ? 26.0D
                : screamer ? 32.0D : spitter ? 25.0D
                : 20.0D + Math.min(15.0D, night * 0.60D);
        if (difficulty.equals("hard")) {
            maxHealth *= 1.12D;
        } else if (difficulty.equals("easy")) {
            maxHealth *= 0.90D;
        }
        maxHealth = leader ? Math.min(110.0D, maxHealth)
                : tank ? Math.min(300.0D, maxHealth)
                : heavy ? Math.min(170.0D, maxHealth)
                : shield ? Math.min(60.0D, maxHealth)
                : berserker ? Math.min(54.0D, maxHealth)
                : cadaver ? Math.min(115.0D, maxHealth)
                : shockwave ? Math.min(230.0D, maxHealth)
                : plague ? Math.min(120.0D, maxHealth)
                : Math.min(50.0D, maxHealth);
        if (extraMutantIndex >= 0) {
            maxHealth = Math.min(115.0D, maxHealth * switch (extraMutantIndex) {
                case 7, 11, 12, 18 -> 1.42D;
                case 0, 3, 4, 10, 17 -> 1.22D;
                case 2, 5, 8, 14, 15 -> 0.92D;
                default -> 1.10D;
            });
        }
        maxHealth *= lateHealthMultiplier;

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
            if (!runner && !bomber && !screamer && !spitter && !medic && !pyro && !shadow && !flyer && !cadaver && !plague) {
                equipArmor(zombie, night, elite, random);
            }
            if (heavy) {
                zombie.setCustomName(Component.literal(night >= 30 ? "Громила-боец" : "Громила"));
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
            } else if (cadaver) {
                zombie.setCustomName(Component.literal("Кадавр"));
            } else if (plague) {
                zombie.setCustomName(Component.literal("Чумной носитель"));
            } else if (shockwave) {
                zombie.setCustomName(Component.literal("Громила-сокрушитель"));
            } else if (extraMutantIndex >= 0) {
                zombie.setCustomName(Component.literal(HordeZombieLogic.EXTRA_MUTANT_NAMES[extraMutantIndex]));
            }
            if (heavy || runner || breacher || bomber || screamer || spitter
                    || leaper || frost || acid || medic || pyro || electric || shadow || flyer || berserker || cadaver || plague || shockwave
                    || extraMutantIndex >= 0) {
                zombie.setCustomNameVisible(true);
            }
        }

        if (extraMutantIndex >= 0) {
            Item mutantItem = switch (extraMutantIndex) {
                case 1, 10, 16 -> Items.SLIME_BALL;
                case 2, 15 -> Items.FIRE_CHARGE;
                case 3, 17 -> Items.PRISMARINE_SHARD;
                case 4 -> Items.PACKED_ICE;
                case 6 -> Items.COBWEB;
                case 7 -> Items.FERMENTED_SPIDER_EYE;
                case 9 -> Items.GRAY_DYE;
                case 11 -> Items.ROTTEN_FLESH;
                case 12 -> Items.IRON_AXE;
                case 13, 19 -> Items.GOAT_HORN;
                case 14 -> Items.ENDER_PEARL;
                case 18 -> Items.TNT;
                default -> Items.IRON_INGOT;
            };
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(mutantItem));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (bomber) {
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
        } else if (cadaver) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.ROTTEN_FLESH));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (plague) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FERMENTED_SPIDER_EYE));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        } else if (shockwave) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.ANVIL));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }

        AttributeInstance armor = zombie.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = zombie.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (shield) {
            if (armor != null) armor.setBaseValue(12.0D);
            if (toughness != null) toughness.setBaseValue(3.0D);
            zombie.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            zombie.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
        } else if (cadaver) {
            if (armor != null) armor.setBaseValue(6.0D);
            if (toughness != null) toughness.setBaseValue(1.0D);
        } else if (shockwave) {
            if (armor != null) armor.setBaseValue(10.0D + Math.min(8.0D, night * 0.035D));
            if (toughness != null) toughness.setBaseValue(4.0D);
        }

        float babyChance = runner ? Math.min(0.22F, 0.08F + night * 0.005F)
                : Math.min(0.16F, 0.045F + night * 0.006F);
        boolean special = extraMutantIndex >= 0 || leader || tank || hunter || heavy || runner || breacher || bomber || screamer || spitter
                || leaper || frost || acid || medic || shield || pyro || electric || shadow || flyer || berserker || cadaver || plague || shockwave;
        if (random.nextFloat() < babyChance && !special) {
            zombie.setBaby(true);
            zombie.getPersistentData().putBoolean(HordeZombieLogic.SMALL_TAG, true);
            zombie.setCustomName(Component.literal("Мелкий заражённый"));
            zombie.setCustomNameVisible(true);

            AttributeInstance smallHealth = zombie.getAttribute(Attributes.MAX_HEALTH);
            if (smallHealth != null) {
                double healthValue = Math.min(18.0D, Math.max(12.0D, smallHealth.getBaseValue() * 0.72D));
                smallHealth.setBaseValue(healthValue);
                zombie.setHealth((float) healthValue);
            }
            AttributeInstance smallSpeed = zombie.getAttribute(Attributes.MOVEMENT_SPEED);
            if (smallSpeed != null) {
                smallSpeed.setBaseValue(smallSpeed.getBaseValue() * 1.28D);
            }
            AttributeInstance smallDamage = zombie.getAttribute(Attributes.ATTACK_DAMAGE);
            if (smallDamage != null) {
                smallDamage.setBaseValue(smallDamage.getBaseValue() * 0.78D);
            }
        }

        if (!leader && !tank && !bomber && !screamer && !spitter && !flyer && !pyro && !shockwave
                && extraMutantIndex < 0) {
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
        Item[] armor = night >= 60
                ? new Item[]{Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET}
                : night >= 30
                    ? new Item[]{Items.DIAMOND_BOOTS, Items.DIAMOND_LEGGINGS, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_HELMET}
                    : new Item[]{Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET};
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        for (int i = 0; i < slots.length; i++) {
            zombie.setItemSlot(slots[i], new ItemStack(armor[i]));
            zombie.setDropChance(slots[i], 0.0F);
        }
    }

    private static void equipLeaderArmor(Zombie zombie, int night) {
        Item[] armor = night >= 80
                ? new Item[]{Items.NETHERITE_BOOTS, Items.NETHERITE_LEGGINGS, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_HELMET}
                : night >= 20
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
        float rangedChance = Math.min(0.78F, 0.12F + (night - 3) * 0.0068F);
        if (random.nextFloat() >= rangedChance) {
            return;
        }

        // TaCZ is optional. Later waves introduce more disciplined gun crews:
        // snipers hold distance, shotgunners breach close lanes, and machine guns
        // become increasingly common without replacing the melee horde.
        float taczChance = night >= 50 ? 0.90F : night >= 20 ? 0.80F : 0.70F;
        if (night >= 8 && random.nextFloat() < taczChance) {
            float loadout = random.nextFloat();
            String gunId;
            boolean automatic;
            int magazine;

            float minigunChance = night < 25 ? 0.0F
                    : Math.min(0.20F, 0.07F + (night - 25) * 0.0015F);
            if (night >= 25 && loadout < minigunChance) {
                gunId = "minigun";
                automatic = true;
                magazine = 60;
            } else if (night >= 35 && loadout < 0.20F) {
                String[] snipers = night >= 70
                        ? new String[]{"m107", "m95", "mrad", "ai_awp"}
                        : new String[]{"m700", "svd", "kar98", "mk14"};
                gunId = snipers[random.nextInt(snipers.length)];
                automatic = false;
                magazine = 10;
            } else if (night >= 25 && loadout < 0.34F) {
                String[] shotguns = {"m870", "m1014", "spas_12", "aa12"};
                gunId = shotguns[random.nextInt(shotguns.length)];
                automatic = gunId.equals("aa12");
                magazine = 8;
            } else if (night >= 21 && loadout < 0.46F) {
                String[] machineGuns = {"pkm", "rpk"};
                gunId = machineGuns[random.nextInt(machineGuns.length)];
                automatic = true;
                magazine = 75;
            } else if (night >= 18 && loadout < 0.58F) {
                String[] machineGuns = {"m249", "fn_evolys"};
                gunId = machineGuns[random.nextInt(machineGuns.length)];
                automatic = true;
                magazine = 75;
            } else if (night >= 15 && loadout < 0.74F) {
                String[] submachineGuns = {"p90", "hk_mp5a5", "hk_mp7a1", "uzi", "tec_9", "ump45", "vector45"};
                gunId = submachineGuns[random.nextInt(submachineGuns.length)];
                automatic = true;
                magazine = 30;
            } else if (night >= 13 && loadout < 0.88F) {
                String[] rifles = {"ak47", "m4a1", "ak12", "mk18", "fn_fal", "aug", "g36k", "hk416d", "scar_h"};
                gunId = rifles[random.nextInt(rifles.length)];
                automatic = true;
                magazine = 30;
            } else {
                String[] pistols = {"glock_17", "m1911", "p320", "deagle", "m9a4", "b93r", "cz75", "hk_mk23"};
                gunId = pistols[random.nextInt(pistols.length)];
                // The default TaCZ CZ-75 pack entry is full-auto only.
                automatic = gunId.equals("cz75");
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
