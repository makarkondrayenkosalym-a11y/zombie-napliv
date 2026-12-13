package com.makarkondrayenkosalym.zombienapliv.logic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public final class HordeZombieLogic {
    public static final String HORDE_TAG = "ZombieNaplivHorde";
    public static final String NIGHT_TAG = "ZombieNaplivNight";
    public static final String LEADER_TAG = "ZombieNaplivLeader";
    public static final String HEAVY_TAG = "ZombieNaplivHeavy";
    public static final String RUNNER_TAG = "ZombieNaplivRunner";
    public static final String BREACHER_TAG = "ZombieNaplivBreacher";
    public static final String BOMBER_TAG = "ZombieNaplivBomber";
    public static final String SCREAMER_TAG = "ZombieNaplivScreamer";
    public static final String SPITTER_TAG = "ZombieNaplivSpitter";
    public static final String HUNTER_TAG = "ZombieNaplivHunter";
    public static final String TANK_TAG = "ZombieNaplivTank";
    public static final String LEAPER_TAG = "ZombieNaplivLeaper";
    public static final String FROST_TAG = "ZombieNaplivFrost";
    public static final String ACID_TAG = "ZombieNaplivAcid";
    public static final String MEDIC_TAG = "ZombieNaplivMedic";
    public static final String SHIELD_TAG = "ZombieNaplivShield";
    public static final String PYRO_TAG = "ZombieNaplivPyro";
    public static final String ELECTRIC_TAG = "ZombieNaplivElectric";
    public static final String SHADOW_TAG = "ZombieNaplivShadow";
    public static final String FLYER_TAG = "ZombieNaplivFlyer";
    public static final String BERSERKER_TAG = "ZombieNaplivBerserker";
    public static final String CADAVER_TAG = "ZombieNaplivCadaver";
    public static final String PLAGUE_TAG = "ZombieNaplivPlagueCarrier";
    public static final String SIEGE_BEAST_TAG = "ZombieNaplivSiegeBeast";
    public static final String SMALL_TAG = "ZombieNaplivSmall";
    public static final String SKELETON_TAG = "ZombieNaplivHordeSkeleton";
    public static final String GIANT_TAG = "ZombieNaplivGiant";
    public static final String FINAL_BOSS_TAG = "ZombieNaplivFinalBoss";
    public static final String SHOCKWAVE_TAG = "ZombieNaplivShockwave";

    private static final String BREAK_TARGET = "ZombieNaplivBreakTarget";
    private static final String BREAK_PROGRESS = "ZombieNaplivBreakProgress";
    private static final String STONE_SELECTED = "ZombieNaplivStoneSelected";
    private static final String BUILD_COUNT = "ZombieNaplivBuildCount";
    private static final String BUILD_COOLDOWN = "ZombieNaplivBuildCooldown";
    private static final String RANGED_COOLDOWN = "ZombieNaplivRangedCooldown";
    private static final String BOMBER_FUSE = "ZombieNaplivBomberFuse";
    private static final String SCREAMER_COOLDOWN = "ZombieNaplivScreamerCooldown";
    private static final String SPITTER_COOLDOWN = "ZombieNaplivSpitterCooldown";
    private static final String LEAPER_COOLDOWN = "ZombieNaplivLeaperCooldown";
    private static final String ACID_COOLDOWN = "ZombieNaplivAcidCooldown";
    private static final String ELECTRIC_COOLDOWN = "ZombieNaplivElectricCooldown";
    private static final String MEDIC_COOLDOWN = "ZombieNaplivMedicCooldown";
    private static final String SHADOW_COOLDOWN = "ZombieNaplivShadowCooldown";
    private static final String BERSERKER_COOLDOWN = "ZombieNaplivBerserkerCooldown";
    private static final String PLAGUE_HIT_COOLDOWN = "ZombieNaplivPlagueHitCooldown";
    private static final String SHOCKWAVE_COOLDOWN = "ZombieNaplivShockwaveCooldown";
    private static final String SHOCKWAVE_WINDUP = "ZombieNaplivShockwaveWindup";
    private static final String ABANDONED_SINCE = "ZombieNaplivAbandonedSince";
    private static final int ABANDONED_CHECK_INTERVAL = 200;
    private static final long ABANDONED_GRACE_TICKS = 6_000L;


    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().level().isClientSide
                || !(event.getEntity() instanceof Mob mob)
                || !(mob.level() instanceof ServerLevel level)
                || !mob.getPersistentData().getBoolean(HORDE_TAG)) {
            return;
        }

        // Named skeletons and siege giants are persistence-required so an
        // active attack can survive chunk transitions. Only truly abandoned
        // horde mobs are forgotten; live targets and nearby fights are safe.
        if (tickAbandonedCleanup(mob, level)) {
            return;
        }
        if (!(mob instanceof Zombie zombie)) {
            return;
        }

        // A faint spore trail warns players that this infected will burst when killed.
        if (zombie.getPersistentData().getBoolean(CADAVER_TAG) && zombie.tickCount % 30 == 0) {
            level.sendParticles(ParticleTypes.WITCH,
                    zombie.getX(), zombie.getY() + 0.7D, zombie.getZ(),
                    3, 0.28D, 0.35D, 0.28D, 0.015D);
        }
        if (zombie.getPersistentData().getBoolean(PLAGUE_TAG) && zombie.tickCount % 28 == 0) {
            level.sendParticles(ParticleTypes.COMPOSTER,
                    zombie.getX(), zombie.getY() + 0.8D, zombie.getZ(),
                    2, 0.24D, 0.35D, 0.24D, 0.01D);
        }

        // Staggered role auras make special infected readable without flooding late waves.
        tickRoleAura(zombie, level);

        if (tickBomber(zombie, level)) {
            return;
        }
        tickFlyer(zombie);
        tickLeaper(zombie, level);
        tickAcidPulse(zombie, level);
        tickElectricPulse(zombie, level);
        tickMedic(zombie, level);
        tickShadow(zombie, level);
        tickBerserker(zombie, level);
        tickShockwave(zombie, level);
        tickScreamer(zombie, level);
        performSpitterAttack(zombie, level);
        boolean taczGunner = TaczMobWeaponLogic.tick(zombie);
        if (!taczGunner) {
            performRangedAttack(zombie);
        }
        // Expensive neighborhood queries are deliberately staggered:
        // target/noise scans every second, group coordination every two seconds,
        // and obstruction progress every half-second.
        int entityPhase = Math.floorMod(zombie.getId(), 40);
        if (Math.floorMod(zombie.tickCount, 20) == entityPhase % 20) {
            reactToNoise(zombie, level);
        }
        if (Math.floorMod(zombie.tickCount, 40) == entityPhase) {
            coordinateNearbyZombies(zombie, level);
        }
        if (Math.floorMod(zombie.tickCount, 10) == entityPhase % 10) {
            tryBreakBlock(zombie, level);
        }

        tryBuildUpward(zombie, level);
    }

    /**
     * Emits a subtle role-specific aura at most once every 24 ticks per zombie.
     * Entity-ID staggering prevents large waves from sending every particle
     * on the same tick. This is purely visual and does not change mob stats.
     */
    private static void tickRoleAura(Zombie zombie, ServerLevel level) {
        if (Math.floorMod(zombie.tickCount, 24) != Math.floorMod(zombie.getId(), 24)) {
            return;
        }

        var data = zombie.getPersistentData();
        double x = zombie.getX();
        double y = zombie.getY() + 0.85D;
        double z = zombie.getZ();

        if (data.getBoolean(FINAL_BOSS_TAG)) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z,
                    4, 0.38D, 0.5D, 0.38D, 0.015D);
        } else if (data.getBoolean(ELECTRIC_TAG)) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z,
                    3, 0.3D, 0.4D, 0.3D, 0.035D);
        } else if (data.getBoolean(FROST_TAG)) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z,
                    3, 0.32D, 0.45D, 0.32D, 0.012D);
        } else if (data.getBoolean(ACID_TAG) || data.getBoolean(SPITTER_TAG)) {
            level.sendParticles(ParticleTypes.WITCH, x, y, z,
                    2, 0.28D, 0.38D, 0.28D, 0.018D);
        } else if (data.getBoolean(MEDIC_TAG)) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.45D, z,
                    2, 0.38D, 0.35D, 0.38D, 0.01D);
        } else if (data.getBoolean(SHIELD_TAG)) {
            level.sendParticles(ParticleTypes.END_ROD, x, y, z,
                    2, 0.32D, 0.4D, 0.32D, 0.012D);
        } else if (data.getBoolean(PYRO_TAG) || data.getBoolean(BOMBER_TAG)) {
            level.sendParticles(ParticleTypes.FLAME, x, y, z,
                    2, 0.25D, 0.35D, 0.25D, 0.008D);
        } else if (data.getBoolean(SHADOW_TAG)) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z,
                    2, 0.28D, 0.42D, 0.28D, 0.018D);
        } else if (data.getBoolean(BERSERKER_TAG)) {
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER, x, y, z,
                    2, 0.3D, 0.4D, 0.3D, 0.01D);
        } else if (data.getBoolean(LEADER_TAG)) {
            level.sendParticles(ParticleTypes.ENCHANT, x, y + 0.35D, z,
                    3, 0.42D, 0.48D, 0.42D, 0.02D);
        } else if (data.getBoolean(TANK_TAG) || data.getBoolean(HEAVY_TAG)
                || data.getBoolean(SHOCKWAVE_TAG)) {
            level.sendParticles(ParticleTypes.SMOKE, x, zombie.getY() + 0.15D, z,
                    3, 0.36D, 0.12D, 0.36D, 0.006D);
        } else if (data.getBoolean(RUNNER_TAG) || data.getBoolean(LEAPER_TAG)
                || data.getBoolean(FLYER_TAG)) {
            level.sendParticles(ParticleTypes.CLOUD, x, zombie.getY() + 0.15D, z,
                    2, 0.3D, 0.1D, 0.3D, 0.008D);
        } else if (data.getBoolean(HUNTER_TAG) || data.getBoolean(BREACHER_TAG)) {
            level.sendParticles(ParticleTypes.CRIT, x, y, z,
                    2, 0.28D, 0.35D, 0.28D, 0.025D);
        }
    }

    /**
     * Removes horde mobs left behind in loaded chunks after a fight moves on.
     * Each mob performs the nearby-player query only once every 10 seconds;
     * entity IDs stagger checks across ticks. A live target, including a
     * villager being attacked, always protects the mob from cleanup.
     */
    private static boolean tickAbandonedCleanup(Mob mob, ServerLevel level) {
        int phase = Math.floorMod(mob.getId(), ABANDONED_CHECK_INTERVAL);
        if (Math.floorMod(mob.tickCount, ABANDONED_CHECK_INTERVAL) != phase) {
            return false;
        }

        LivingEntity target = mob.getTarget();
        boolean hasLiveTarget = target != null && target.isAlive() && target.level() == level;
        boolean hasNearbyPlayer = !level.getEntitiesOfClass(ServerPlayer.class,
                mob.getBoundingBox().inflate(48.0D, 32.0D, 48.0D),
                player -> player.isAlive() && !player.isSpectator()).isEmpty();

        if (hasLiveTarget || hasNearbyPlayer) {
            mob.getPersistentData().remove(ABANDONED_SINCE);
            return false;
        }

        long now = level.getGameTime();
        if (!mob.getPersistentData().contains(ABANDONED_SINCE)) {
            mob.getPersistentData().putLong(ABANDONED_SINCE, now);
            return false;
        }

        long abandonedSince = mob.getPersistentData().getLong(ABANDONED_SINCE);
        if (now < abandonedSince || now - abandonedSince < ABANDONED_GRACE_TICKS) {
            return false;
        }

        mob.discard();
        return true;
    }

    /** Returns true while this zombie is acting as a suicide bomber. */
    private static boolean tickBomber(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(BOMBER_TAG)) {
            return false;
        }
        LivingEntity target = zombie.getTarget();
        int fuse = zombie.getPersistentData().getInt(BOMBER_FUSE);
        if (fuse <= 0) {
            if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 18.0D
                    || !zombie.hasLineOfSight(target)) {
                return false;
            }
            fuse = 50;
            zombie.getPersistentData().putInt(BOMBER_FUSE, fuse);
            zombie.getNavigation().stop();
            zombie.setGlowingTag(true);
            zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.TNT_PRIMED,
                    SoundSource.HOSTILE, 1.0F, 0.9F);
        }
        zombie.getNavigation().stop();
        if (target != null && target.isAlive()) {
            zombie.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
        fuse--;
        zombie.getPersistentData().putInt(BOMBER_FUSE, fuse);
        if (fuse % 10 == 0 || fuse <= 5) {
            zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(),
                    SoundSource.HOSTILE, 0.8F, 1.5F + (50 - fuse) * 0.012F);
        }
        level.sendParticles(ParticleTypes.FLAME, zombie.getX(), zombie.getY() + 1.0D, zombie.getZ(),
                3, 0.22D, 0.35D, 0.22D, 0.01D);
        level.sendParticles(ParticleTypes.SMOKE, zombie.getX(), zombie.getY() + 1.0D, zombie.getZ(),
                2, 0.18D, 0.25D, 0.18D, 0.005D);
        if (fuse <= 0) {
            // MOB explosion obeys the world's mobGriefing rule.
            level.explode(zombie, zombie.getX(), zombie.getY(0.5D), zombie.getZ(),
                    3.2F, Level.ExplosionInteraction.MOB);
            zombie.discard();
        }
        return true;
    }

    private static void tickScreamer(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(SCREAMER_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(SCREAMER_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(SCREAMER_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 784.0D
                || !zombie.hasLineOfSight(target)) {
            zombie.getPersistentData().putInt(SCREAMER_COOLDOWN, 30);
            return;
        }

        zombie.playSound(SoundEvents.ZOMBIE_AMBIENT, 1.8F, 0.55F);
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER, zombie.getX(), zombie.getY() + 1.6D,
                zombie.getZ(), 12, 0.55D, 0.45D, 0.55D, 0.02D);
        for (Zombie ally : level.getEntitiesOfClass(Zombie.class,
                zombie.getBoundingBox().inflate(28.0D, 8.0D, 28.0D),
                other -> other != zombie && other.isAlive()
                        && other.getPersistentData().getBoolean(HORDE_TAG))) {
            ally.setTarget(target);
            if (ally.getEffect(MobEffects.MOVEMENT_SPEED) == null) {
                ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            }
        }
        zombie.getPersistentData().putInt(SCREAMER_COOLDOWN, 240);
    }

    private static void performSpitterAttack(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(SPITTER_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(SPITTER_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(SPITTER_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) return;
        double distance = zombie.distanceToSqr(target);
        if (distance < 36.0D || distance > 400.0D || !zombie.hasLineOfSight(target)) return;

        ItemStack acidPotion = PotionUtils.setCustomEffects(new ItemStack(Items.SPLASH_POTION), List.of(
                new MobEffectInstance(MobEffects.POISON, 100, 0),
                new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0)));
        ThrownPotion potion = new ThrownPotion(level, zombie);
        potion.setItem(acidPotion);
        double dx = target.getX() - zombie.getX();
        double dz = target.getZ() - zombie.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY(0.3333333333333333D) - potion.getY() + horizontal * 0.10D;
        potion.shoot(dx, dy, dz, 0.95F, 2.0F);
        level.addFreshEntity(potion);
        level.sendParticles(ParticleTypes.SPIT, zombie.getX(), zombie.getY() + 1.1D, zombie.getZ(),
                7, 0.18D, 0.18D, 0.18D, 0.03D);
        level.sendParticles(ParticleTypes.WITCH, zombie.getX(), zombie.getY() + 1.0D, zombie.getZ(),
                6, 0.2D, 0.2D, 0.2D, 0.04D);
        zombie.playSound(SoundEvents.SPLASH_POTION_THROW, 0.95F, 0.72F);
        zombie.getPersistentData().putInt(SPITTER_COOLDOWN, 140);
    }

    private static void performRangedAttack(Zombie zombie) {
        boolean crossbow = zombie.getMainHandItem().is(Items.CROSSBOW);
        if (!crossbow && !zombie.getMainHandItem().is(Items.BOW)) {
            return;
        }

        int cooldown = zombie.getPersistentData().getInt(RANGED_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(RANGED_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        double distance = zombie.distanceToSqr(target);
        if (distance < 16.0D || distance > 576.0D || !zombie.hasLineOfSight(target)) {
            return;
        }

        zombie.getLookControl().setLookAt(target, 30.0F, 30.0F);
        Arrow arrow = new Arrow(zombie.level(), zombie);
        double dx = target.getX() - zombie.getX();
        double dz = target.getZ() - zombie.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY(0.3333333333333333D) - arrow.getY() + horizontal * 0.20D;
        int night = zombie.getPersistentData().getInt(NIGHT_TAG);
        arrow.setBaseDamage(crossbow
                ? Math.min(28.0D, 5.0D + night * 0.12D)
                : Math.min(20.0D, 3.5D + night * 0.10D));
        if (zombie.getPersistentData().getBoolean(PYRO_TAG)) {
            arrow.setSecondsOnFire(3);
        }
        arrow.shoot(dx, dy, dz, crossbow ? 1.85F : 1.55F, crossbow ? 2.0F : 4.5F);
        zombie.level().addFreshEntity(arrow);
        zombie.level().playSound(null, zombie.blockPosition(), SoundEvents.ARROW_SHOOT,
                SoundSource.HOSTILE, 0.85F, crossbow ? 0.85F : 1.05F);
        zombie.getPersistentData().putInt(RANGED_COOLDOWN, crossbow ? 46 : 30);
    }

    /** Keeps the flying archer airborne and at a useful bow range. */
    private static void tickFlyer(Zombie zombie) {
        if (!zombie.getPersistentData().getBoolean(FLYER_TAG)) return;

        zombie.setNoGravity(true);
        zombie.getNavigation().stop();
        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) {
            zombie.setDeltaMovement(zombie.getDeltaMovement().scale(0.82D));
            return;
        }

        Vec3 hoverPoint = target.position().add(0.0D, 3.8D, 0.0D);
        Vec3 offset = hoverPoint.subtract(zombie.position());
        double distance = offset.length();
        Vec3 desired;
        if (distance > 8.0D) {
            desired = offset.normalize().scale(0.30D);
        } else if (distance < 6.0D) {
            desired = offset.normalize().scale(-0.16D);
        } else {
            desired = new Vec3(0.0D, Math.sin(zombie.tickCount * 0.08D) * 0.025D, 0.0D);
        }

        Vec3 velocity = zombie.getDeltaMovement().scale(0.72D).add(desired.scale(0.28D));
        if (velocity.lengthSqr() > 0.16D) {
            velocity = velocity.normalize().scale(0.40D);
        }
        zombie.setDeltaMovement(velocity);
        zombie.getLookControl().setLookAt(target, 30.0F, 30.0F);
    }

    /** Leapers make a controlled gap-closing jump rather than running like a normal zombie. */
    private static void tickLeaper(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(LEAPER_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(LEAPER_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(LEAPER_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) return;
        double distance = zombie.distanceToSqr(target);
        if (distance < 25.0D || distance > 196.0D || !zombie.hasLineOfSight(target)) return;

        Vec3 direction = target.position().subtract(zombie.position());
        Vec3 horizontal = new Vec3(direction.x, 0.0D, direction.z);
        if (horizontal.lengthSqr() < 0.001D) return;
        horizontal = horizontal.normalize().scale(0.72D);
        zombie.setDeltaMovement(horizontal.x, 0.48D, horizontal.z);
        zombie.getPersistentData().putInt(LEAPER_COOLDOWN, 90);
        level.sendParticles(ParticleTypes.CLOUD, zombie.getX(), zombie.getY() + 0.1D, zombie.getZ(),
                7, 0.25D, 0.08D, 0.25D, 0.02D);
    }

    /** Acid zombies weaken and poison one nearby target on a slow cooldown. */
    private static void tickAcidPulse(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(ACID_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(ACID_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(ACID_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 49.0D
                || !zombie.hasLineOfSight(target)) return;

        target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
        level.sendParticles(ParticleTypes.WITCH, target.getX(), target.getY() + 1.0D, target.getZ(),
                12, 0.35D, 0.45D, 0.35D, 0.03D);
        zombie.getPersistentData().putInt(ACID_COOLDOWN, 180);
    }

    /** Electric zombies briefly disrupt a close target; this is not a world lightning strike. */
    private static void tickElectricPulse(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(ELECTRIC_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(ELECTRIC_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(ELECTRIC_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 36.0D
                || !zombie.hasLineOfSight(target)) return;

        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
        target.hurt(level.damageSources().magic(), 1.0F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                target.getX(), target.getY() + 1.0D, target.getZ(), 16, 0.5D, 0.65D, 0.5D, 0.08D);
        zombie.getPersistentData().putInt(ELECTRIC_COOLDOWN, 180);
    }

    /** Medics heal nearby members of this horde, with a per-medic cooldown and a small target cap. */
    private static void tickMedic(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(MEDIC_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(MEDIC_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(MEDIC_COOLDOWN, cooldown - 1);
            return;
        }

        int healed = 0;
        if (zombie.getHealth() < zombie.getMaxHealth()) {
            zombie.heal(3.0F);
            healed++;
        }
        for (Zombie ally : level.getEntitiesOfClass(Zombie.class,
                zombie.getBoundingBox().inflate(10.0D, 5.0D, 10.0D),
                other -> other != zombie && other.isAlive()
                        && other.getPersistentData().getBoolean(HORDE_TAG)
                        && other.getHealth() < other.getMaxHealth())) {
            ally.heal(4.0F);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
            healed++;
            if (healed >= 5) break;
        }

        if (healed > 0) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    zombie.getX(), zombie.getY() + 1.6D, zombie.getZ(), 10,
                    0.6D, 0.45D, 0.6D, 0.02D);
            zombie.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.55F, 0.65F);
        }
        zombie.getPersistentData().putInt(MEDIC_COOLDOWN, 200);
    }

    /** A heavy shockwave brute telegraphs its ground slam before dealing area damage. */
    private static void tickShockwave(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(SHOCKWAVE_TAG)) {
            return;
        }

        int windup = zombie.getPersistentData().getInt(SHOCKWAVE_WINDUP);
        if (windup > 0) {
            if (windup % 5 == 0) {
                level.sendParticles(ParticleTypes.CRIT,
                        zombie.getX(), zombie.getY() + 0.15D, zombie.getZ(),
                        9, 0.7D, 0.08D, 0.7D, 0.03D);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        zombie.getX(), zombie.getY() + 0.4D, zombie.getZ(),
                        5, 0.55D, 0.12D, 0.55D, 0.02D);
            }
            zombie.getPersistentData().putInt(SHOCKWAVE_WINDUP, windup - 1);
            if (windup == 1) {
                performShockwave(zombie, level);
            }
            return;
        }

        int cooldown = zombie.getPersistentData().getInt(SHOCKWAVE_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(SHOCKWAVE_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 64.0D) {
            return;
        }

        zombie.getPersistentData().putInt(SHOCKWAVE_WINDUP, 24);
        zombie.getPersistentData().putInt(SHOCKWAVE_COOLDOWN, 240);
        zombie.playSound(SoundEvents.RAVAGER_ROAR, 1.0F, 0.62F);
        level.sendParticles(ParticleTypes.CLOUD,
                zombie.getX(), zombie.getY() + 0.1D, zombie.getZ(),
                16, 0.7D, 0.12D, 0.7D, 0.035D);
    }

    private static void performShockwave(Zombie zombie, ServerLevel level) {
        double radius = 4.5D;
        int wave = Math.max(1, zombie.getPersistentData().getInt(NIGHT_TAG));
        float damage = (float) Math.min(13.0D, 7.0D + wave * 0.025D);
        List<LivingEntity> victims = level.getEntitiesOfClass(LivingEntity.class,
                zombie.getBoundingBox().inflate(radius, 2.0D, radius),
                entity -> entity != zombie && entity.isAlive()
                        && (entity instanceof ServerPlayer || entity instanceof Villager)
                        && entity.distanceToSqr(zombie) <= radius * radius);

        for (LivingEntity victim : victims) {
            victim.hurt(level.damageSources().mobAttack(zombie), damage);
            victim.knockback(1.05D,
                    victim.getX() - zombie.getX(), victim.getZ() - zombie.getZ());
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0));
        }

        level.sendParticles(ParticleTypes.SONIC_BOOM,
                zombie.getX(), zombie.getY() + 0.4D, zombie.getZ(), 1,
                0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.EXPLOSION,
                zombie.getX(), zombie.getY() + 0.2D, zombie.getZ(), 2,
                0.45D, 0.1D, 0.45D, 0.02D);
        for (int i = 0; i < 20; i++) {
            double angle = Math.PI * 2.0D * i / 20.0D;
            level.sendParticles(ParticleTypes.CLOUD,
                    zombie.getX() + Math.cos(angle) * 2.3D, zombie.getY() + 0.12D,
                    zombie.getZ() + Math.sin(angle) * 2.3D,
                    2, 0.12D, 0.05D, 0.12D, 0.015D);
        }
        level.playSound(null, zombie.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE, 1.2F, 0.58F);
    }

    /** Shadows periodically vanish while engaged, then reappear for a short attack window. */
    private static void tickShadow(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(SHADOW_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(SHADOW_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(SHADOW_COOLDOWN, cooldown - 1);
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 400.0D) {
            zombie.getPersistentData().putInt(SHADOW_COOLDOWN, 40);
            return;
        }

        zombie.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 55, 0, false, false));
        level.sendParticles(ParticleTypes.POOF, zombie.getX(), zombie.getY() + 1.0D, zombie.getZ(),
                8, 0.25D, 0.4D, 0.25D, 0.02D);
        zombie.getPersistentData().putInt(SHADOW_COOLDOWN, 240);
    }

    /** Berserkers rage briefly when badly wounded; the cooldown prevents permanent stacking. */
    private static void tickBerserker(Zombie zombie, ServerLevel level) {
        if (!zombie.getPersistentData().getBoolean(BERSERKER_TAG)) return;
        int cooldown = zombie.getPersistentData().getInt(BERSERKER_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(BERSERKER_COOLDOWN, cooldown - 1);
            return;
        }
        if (zombie.getHealth() > zombie.getMaxHealth() * 0.5F) return;

        zombie.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
        zombie.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0));
        level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                zombie.getX(), zombie.getY() + 1.4D, zombie.getZ(), 8,
                0.35D, 0.4D, 0.35D, 0.02D);
        zombie.getPersistentData().putInt(BERSERKER_COOLDOWN, 240);
    }

    /**
     * Cadavers burst into a small toxic spore cloud when killed.
     * The warning particles and short poison duration make the effect readable and avoid instant-kill traps.
     */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Zombie cadaver)
                || cadaver.level().isClientSide
                || !cadaver.getPersistentData().getBoolean(CADAVER_TAG)
                || !(cadaver.level() instanceof ServerLevel level)) {
            return;
        }

        List<ServerPlayer> victims = level.getEntitiesOfClass(ServerPlayer.class,
                cadaver.getBoundingBox().inflate(3.5D, 2.0D, 3.5D),
                player -> player.isAlive() && !player.isSpectator()
                        && player.distanceToSqr(cadaver) <= 12.25D);
        for (ServerPlayer player : victims) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        }

        level.sendParticles(ParticleTypes.WITCH,
                cadaver.getX(), cadaver.getY() + 0.8D, cadaver.getZ(),
                28, 1.0D, 0.55D, 1.0D, 0.06D);
        level.playSound(null, cadaver.blockPosition(), SoundEvents.ZOMBIE_AMBIENT,
                SoundSource.HOSTILE, 1.1F, 0.55F);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Zombie defender
                && defender.getPersistentData().getBoolean(SHIELD_TAG)) {
            event.setAmount(Math.max(0.5F, event.getAmount() * 0.55F));
            if (defender.level() instanceof ServerLevel level && defender.tickCount % 4 == 0) {
                level.sendParticles(ParticleTypes.CRIT, defender.getX(), defender.getY() + 1.0D,
                        defender.getZ(), 5, 0.28D, 0.42D, 0.28D, 0.035D);
                level.playSound(null, defender.blockPosition(), SoundEvents.SHIELD_BLOCK,
                        SoundSource.HOSTILE, 0.25F, 1.35F);
            }
        }

        if (event.getSource().getEntity() instanceof Zombie attacker && event.getEntity().isAlive()) {
            if (attacker.getPersistentData().getBoolean(FROST_TAG)) {
                event.getEntity().addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0));
                if (attacker.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.SNOWFLAKE,
                            event.getEntity().getX(), event.getEntity().getY() + 0.9D,
                            event.getEntity().getZ(), 8, 0.3D, 0.45D, 0.3D, 0.015D);
                }
            }
            if (attacker.getPersistentData().getBoolean(ELECTRIC_TAG)
                    && attacker.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        event.getEntity().getX(), event.getEntity().getY() + 0.9D,
                        event.getEntity().getZ(), 9, 0.35D, 0.48D, 0.35D, 0.06D);
            }
            if (attacker.getPersistentData().getBoolean(PYRO_TAG)
                    && attacker.level() instanceof ServerLevel level) {
                event.getEntity().setSecondsOnFire(2);
                level.sendParticles(ParticleTypes.FLAME,
                        event.getEntity().getX(), event.getEntity().getY() + 0.9D,
                        event.getEntity().getZ(), 7, 0.3D, 0.42D, 0.3D, 0.025D);
            }
            if (attacker.getPersistentData().getBoolean(PLAGUE_TAG)
                    && event.getEntity() instanceof ServerPlayer player
                    && attacker.level() instanceof ServerLevel level) {
                long now = level.getGameTime();
                long nextHit = attacker.getPersistentData().getLong(PLAGUE_HIT_COOLDOWN);
                if (now >= nextHit) {
                    player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                    level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D,
                            player.getZ(), 10, 0.35D, 0.45D, 0.35D, 0.03D);
                    attacker.getPersistentData().putLong(PLAGUE_HIT_COOLDOWN, now + 160L);
                }
            }
        }
    }

    private static void reactToNoise(Zombie zombie, ServerLevel level) {
        ServerPlayer noisyPlayer = HordeNoiseTracker.findHeardPlayer(level, zombie.position());
        if (noisyPlayer != null && noisyPlayer.isAlive()) {
            // Loud player actions can briefly draw the horde away from the village.
            zombie.setTarget(noisyPlayer);
            return;
        }

        // Villagers are the default siege objective. A nearby villager takes
        // priority over a vanilla player target unless a fresh player noise was heard.
        List<Villager> villagers = level.getEntitiesOfClass(
                Villager.class,
                zombie.getBoundingBox().inflate(24.0D),
                Villager::isAlive
        );
        Villager nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Villager villager : villagers) {
            double distance = zombie.distanceToSqr(villager);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = villager;
            }
        }

        if (nearest != null) {
            LivingEntity currentTarget = zombie.getTarget();
            if (!(currentTarget instanceof Villager)
                    || !currentTarget.isAlive()
                    || nearestDistance < zombie.distanceToSqr(currentTarget)) {
                zombie.setTarget(nearest);
            }
        }
    }

    private static void coordinateNearbyZombies(Zombie zombie, ServerLevel level) {
        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }

        boolean leader = zombie.getPersistentData().getBoolean(LEADER_TAG);
        double commandRadius = leader ? 18.0D : 10.0D;
        for (Zombie ally : level.getEntitiesOfClass(
                Zombie.class,
                zombie.getBoundingBox().inflate(commandRadius, 5.0D, commandRadius),
                other -> other != zombie && other.isAlive()
                        && other.getPersistentData().getBoolean(HORDE_TAG)
        )) {
            if (ally.getTarget() == null || !ally.getTarget().isAlive()) {
                ally.setTarget(target);
            }

            // Leaders rally nearby horde members with a short Speed I aura.
            // Reapply every 30 ticks; do not overwrite a stronger existing effect.
            if (leader) {
                long now = level.getGameTime();
                long nextBuff = ally.getPersistentData().getLong("ZombieNaplivLeaderBuffNext");
                if (now >= nextBuff && ally.getEffect(MobEffects.MOVEMENT_SPEED) == null) {
                    ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0));
                    ally.getPersistentData().putLong("ZombieNaplivLeaderBuffNext", now + 30L);
                }
            }
        }
    }

    private static void tryBreakBlock(Zombie zombie, ServerLevel level) {
        if (zombie.getPersistentData().getBoolean(FLYER_TAG)) {
            return;
        }
        if (!com.makarkondrayenkosalym.zombienapliv.config.HordeConfig.ALLOW_BLOCK_BREAKING.get()
                || !HordeSavedData.get(level.getServer().overworld()).isBlockBreakingEnabled()
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }

        LivingEntity target = zombie.getTarget();
        if (target == null || !target.isAlive() || zombie.distanceToSqr(target) > 144.0D) {
            resetBreaking(zombie);
            return;
        }

        BlockPos obstruction = findBreachableObstruction(zombie, level, target);
        BlockState obstructionState = obstruction == null ? level.getBlockState(zombie.blockPosition()) : level.getBlockState(obstruction);

        if (obstruction == null || level.getBlockEntity(obstruction) != null) {
            resetBreaking(zombie);
            return;
        }

        boolean stone = isStoneTarget(obstructionState, zombie);
        long packed = obstruction.asLong();
        if (zombie.getPersistentData().getLong(BREAK_TARGET) != packed) {
            zombie.getPersistentData().putLong(BREAK_TARGET, packed);
            zombie.getPersistentData().putInt(BREAK_PROGRESS, 0);
            zombie.getPersistentData().putBoolean(STONE_SELECTED, false);
        }

        if (stone && !zombie.getPersistentData().getBoolean(STONE_SELECTED)) {
            // High-tier breachers and armored brutes deliberately seek stone;
            // other zombies need a very late night before trying it.
            int chance = zombie.getPersistentData().getBoolean(BREACHER_TAG) ? 82
                    : zombie.getPersistentData().getBoolean(TANK_TAG) ? 68
                    : zombie.getPersistentData().getBoolean(BERSERKER_TAG) ? 62
                    : zombie.getPersistentData().getBoolean(HEAVY_TAG) ? 55 : 22;
            if (level.random.nextInt(100) >= chance) {
                return;
            }
            zombie.getPersistentData().putBoolean(STONE_SELECTED, true);
        }

        int requiredTicks;
        if (stone) {
            int night = zombie.getPersistentData().getInt(NIGHT_TAG);
            if (zombie.getPersistentData().getBoolean(BREACHER_TAG)) {
                requiredTicks = Math.max(80, 160 - Math.max(0, night - 15) * 4);
            } else if (zombie.getPersistentData().getBoolean(TANK_TAG)
                    || zombie.getPersistentData().getBoolean(BERSERKER_TAG)
                    || zombie.getPersistentData().getBoolean(HEAVY_TAG)) {
                requiredTicks = Math.max(100, 220 - Math.max(0, night - 20) * 5);
            } else {
                requiredTicks = Math.max(180, 440 - Math.max(0, night - 28) * 9);
            }
        } else if (obstructionState.is(BlockTags.LOGS)) {
            requiredTicks = 100;
        } else if (obstructionState.is(BlockTags.PLANKS)) {
            requiredTicks = 75;
        } else {
            requiredTicks = 90;
        }

        // Breachers damage the approved obstruction faster after its base
        // material-specific break time has been selected.
        if (zombie.getPersistentData().getBoolean(BREACHER_TAG)) {
            requiredTicks = Math.max(35, (int) (requiredTicks * 0.55D));
        }

        int progress = zombie.getPersistentData().getInt(BREAK_PROGRESS) + 10;
        zombie.getPersistentData().putInt(BREAK_PROGRESS, progress);
        if (progress >= requiredTicks) {
            level.destroyBlock(obstruction, true, zombie);
            resetBreaking(zombie);
        }
    }

    /**
     * Finds the first allowed obstruction on several body-height rays toward
     * the actual target. This works for diagonal approaches and avoids chewing
     * a random adjacent block merely because the target is diagonally offset.
     */
    private static BlockPos findBreachableObstruction(Zombie zombie, ServerLevel level, LivingEntity target) {
        double[] rayHeights = {0.55D, 0.95D, 1.35D};
        for (double height : rayHeights) {
            Vec3 start = zombie.position().add(0.0D, height, 0.0D);
            Vec3 end = target.position().add(0.0D, Math.min(height, target.getBbHeight() * 0.75D), 0.0D);
            BlockHitResult hit = level.clip(new ClipContext(
                    start,
                    end,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    zombie
            ));

            if (hit.getType() != HitResult.Type.BLOCK) {
                continue;
            }

            BlockPos hitPos = hit.getBlockPos();
            BlockState hitState = level.getBlockState(hitPos);
            if (isWoodTarget(hitState) || isStoneTarget(hitState, zombie)) {
                return hitPos;
            }
        }
        return null;
    }

    private static boolean isWoodTarget(BlockState state) {
        return state.is(BlockTags.LOGS)
                || state.is(BlockTags.PLANKS)
                || state.getBlock() instanceof DoorBlock
                || state.getBlock() instanceof TrapDoorBlock
                || state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof FenceGateBlock;
    }

    private static boolean isStoneTarget(BlockState state, Zombie zombie) {
        int night = zombie.getPersistentData().getInt(NIGHT_TAG);
        boolean specialist = zombie.getPersistentData().getBoolean(BREACHER_TAG)
                || zombie.getPersistentData().getBoolean(HEAVY_TAG)
                || zombie.getPersistentData().getBoolean(TANK_TAG)
                || zombie.getPersistentData().getBoolean(BERSERKER_TAG);
        // Skilled demolition variants start attacking stone at night 15.
        // Ordinary horde members only gain this behavior at night 28+.
        if ((!specialist && night < 28) || (specialist && night < 15)
                || !com.makarkondrayenkosalym.zombienapliv.config.HordeConfig.ALLOW_STONE_BREACH.get()) {
            return false;
        }
        if (!(zombie.level() instanceof ServerLevel level)
                || !HordeSavedData.get(level.getServer().overworld()).isStoneBreachEnabled()) {
            return false;
        }

        // Safe stone whitelist: never includes ores, obsidian, containers or bedrock.
        return state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.STONE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.POLISHED_GRANITE)
                || state.is(Blocks.POLISHED_DIORITE)
                || state.is(Blocks.POLISHED_ANDESITE)
                || state.is(Blocks.POLISHED_DEEPSLATE)
                || state.is(Blocks.DEEPSLATE_BRICKS)
                || state.is(Blocks.DEEPSLATE_TILES)
                || state.is(Blocks.CRACKED_DEEPSLATE_BRICKS)
                || state.is(Blocks.CRACKED_DEEPSLATE_TILES)
                || state.is(Blocks.STONE_BRICKS)
                || state.is(Blocks.CRACKED_STONE_BRICKS)
                || state.is(Blocks.MOSSY_STONE_BRICKS)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.POLISHED_BLACKSTONE)
                || state.is(Blocks.POLISHED_BLACKSTONE_BRICKS);
    }

    private static void resetBreaking(Zombie zombie) {
        zombie.getPersistentData().putLong(BREAK_TARGET, 0L);
        zombie.getPersistentData().putInt(BREAK_PROGRESS, 0);
        zombie.getPersistentData().putBoolean(STONE_SELECTED, false);
    }

    private static void tryBuildUpward(Zombie zombie, ServerLevel level) {
        if (zombie.getPersistentData().getBoolean(FLYER_TAG)) {
            return;
        }
        if (!com.makarkondrayenkosalym.zombienapliv.config.HordeConfig.ALLOW_BLOCK_BUILDING.get()
                || !HordeSavedData.get(level.getServer().overworld()).isBlockBuildingEnabled()
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            return;
        }

        int night = zombie.getPersistentData().getInt(NIGHT_TAG);
        int maxBlocks = night >= 15 ? 4 : night >= 10 ? 3 : night >= 7 ? 2 : night >= 3 ? 1 : 0;
        if (maxBlocks == 0 || !zombie.horizontalCollision || zombie.getTarget() == null) {
            return;
        }

        int cooldown = zombie.getPersistentData().getInt(BUILD_COOLDOWN);
        if (cooldown > 0) {
            zombie.getPersistentData().putInt(BUILD_COOLDOWN, cooldown - 1);
            return;
        }

        int built = zombie.getPersistentData().getInt(BUILD_COUNT);
        if (built >= maxBlocks) {
            return;
        }

        BlockPos feet = zombie.blockPosition();
        BlockPos support = feet.below();
        double dx = zombie.getTarget().getX() - zombie.getX();
        double dz = zombie.getTarget().getZ() - zombie.getZ();
        Direction towardTarget = Direction.getNearest(dx, 0.0D, dz);
        BlockPos frontFeet = feet.relative(towardTarget);
        BlockPos frontHead = frontFeet.above();

        boolean blockedAhead = level.getBlockState(frontFeet).isSolidRender(level, frontFeet)
                || level.getBlockState(frontHead).isSolidRender(level, frontHead);

        if (!blockedAhead
                || !level.isEmptyBlock(feet)
                || level.getBlockEntity(feet) != null
                || !level.getBlockState(support).isSolidRender(level, support)
                || !level.isEmptyBlock(feet.above())
                || !level.isEmptyBlock(feet.above(2))) {
            return;
        }

        // Build directly beneath the feet, then step onto the new dirt block.
        // The per-night cap prevents endless towers while allowing a real climb from flat ground.
        if (level.setBlock(feet, Blocks.DIRT.defaultBlockState(), 3)) {
            zombie.setPos(zombie.getX(), feet.getY() + 1.0D, zombie.getZ());
            zombie.setDeltaMovement(
                    zombie.getDeltaMovement().x,
                    0.0D,
                    zombie.getDeltaMovement().z
            );
            zombie.getPersistentData().putInt(BUILD_COUNT, built + 1);
            zombie.getPersistentData().putInt(BUILD_COOLDOWN, 35);
        }
    }
}