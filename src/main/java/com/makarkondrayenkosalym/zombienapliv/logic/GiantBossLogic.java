package com.makarkondrayenkosalym.zombienapliv.logic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Giant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Restores a usable melee AI to vanilla's normally-unused Giant entity and gives it a telegraphed stomp. */
public final class GiantBossLogic {
    private static final String STOMP_COOLDOWN = "ZombieNaplivGiantStompCooldown";
    private static final String STOMP_WINDUP = "ZombieNaplivGiantStompWindup";
    private static final Map<Giant, Boolean> CONFIGURED = new WeakHashMap<>();

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        if (!DefaultAttributes.hasSupplier(EntityType.GIANT)) {
            event.put(EntityType.GIANT, Giant.createAttributes().build());
        }
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Giant giant) || giant.level().isClientSide
                || !giant.getPersistentData().getBoolean(HordeZombieLogic.GIANT_TAG)) {
            return;
        }
        if (CONFIGURED.put(giant, Boolean.TRUE) != null) {
            return;
        }

        giant.goalSelector.addGoal(0, new FloatGoal(giant));
        giant.goalSelector.addGoal(2, new MeleeAttackGoal(giant,
                giant.getPersistentData().getBoolean(HordeZombieLogic.FINAL_BOSS_TAG) ? 0.62D : 0.72D, true));
        giant.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(giant, 0.55D));
        giant.goalSelector.addGoal(8, new LookAtPlayerGoal(giant, Player.class, 24.0F));
        giant.goalSelector.addGoal(9, new RandomLookAroundGoal(giant));
        giant.targetSelector.addGoal(1, new HurtByTargetGoal(giant));
        giant.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(giant, Player.class, true));
        giant.setPersistenceRequired();
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Giant giant) || giant.level().isClientSide
                || !(giant.level() instanceof ServerLevel level)
                || !giant.getPersistentData().getBoolean(HordeZombieLogic.GIANT_TAG)) {
            return;
        }

        boolean finalBoss = giant.getPersistentData().getBoolean(HordeZombieLogic.FINAL_BOSS_TAG);
        if (finalBoss && Math.floorMod(giant.tickCount, 12) == Math.floorMod(giant.getId(), 12)) {
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    giant.getX(), giant.getY() + 3.2D, giant.getZ(), 5,
                    0.65D, 1.0D, 0.65D, 0.02D);
            level.sendParticles(ParticleTypes.SMOKE,
                    giant.getX(), giant.getY() + 0.2D, giant.getZ(), 3,
                    0.55D, 0.12D, 0.55D, 0.008D);
        } else if (!finalBoss && giant.tickCount % 32 == Math.floorMod(giant.getId(), 32)) {
            level.sendParticles(ParticleTypes.CLOUD,
                    giant.getX(), giant.getY() + 0.1D, giant.getZ(), 3,
                    0.5D, 0.08D, 0.5D, 0.006D);
        }

        int cooldown = giant.getPersistentData().getInt(STOMP_COOLDOWN);
        if (cooldown > 0) {
            giant.getPersistentData().putInt(STOMP_COOLDOWN, cooldown - 1);
            return;
        }

        double radius = finalBoss ? 5.5D : 4.0D;
        var victims = level.getEntitiesOfClass(Player.class,
                giant.getBoundingBox().inflate(radius, 1.5D, radius),
                player -> player.isAlive() && !player.isSpectator());
        if (victims.isEmpty()) {
            // Cancel a wind-up if everyone escapes the danger circle.
            giant.getPersistentData().putInt(STOMP_WINDUP, 0);
            return;
        }

        int windup = giant.getPersistentData().getInt(STOMP_WINDUP);
        if (windup <= 0) {
            giant.getPersistentData().putInt(STOMP_WINDUP, finalBoss ? 36 : 24);
            level.playSound(null, giant.blockPosition(), SoundEvents.RAVAGER_ROAR,
                    SoundSource.HOSTILE, finalBoss ? 2.0F : 1.35F, finalBoss ? 0.55F : 0.72F);
            level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                    giant.getX(), giant.getY() + 2.0D, giant.getZ(), 16,
                    radius * 0.55D, 1.1D, radius * 0.55D, 0.02D);
            if (finalBoss) {
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        giant.getX(), giant.getY() + 0.5D, giant.getZ(), 18,
                        radius * 0.7D, 0.2D, radius * 0.7D, 0.025D);
            }
            return;
        }
        if (windup > 1) {
            giant.getPersistentData().putInt(STOMP_WINDUP, windup - 1);
            if (windup % 6 == 0) {
                level.sendParticles(ParticleTypes.CRIT,
                        giant.getX(), giant.getY() + 0.4D, giant.getZ(), 8,
                        radius * 0.45D, 0.25D, radius * 0.45D, 0.06D);
            }
            return;
        }

        giant.getPersistentData().putInt(STOMP_WINDUP, 0);
        float damage = finalBoss ? 16.0F : 9.0F;
        for (Player player : victims) {
            player.hurt(level.damageSources().mobAttack(giant), damage);
            Vec3 away = player.position().subtract(giant.position());
            Vec3 horizontal = new Vec3(away.x, 0.0D, away.z);
            if (horizontal.lengthSqr() > 0.001D) {
                horizontal = horizontal.normalize().scale(finalBoss ? 1.35D : 1.05D);
                player.push(horizontal.x, finalBoss ? 0.78D : 0.62D, horizontal.z);
            }
        }

        level.sendParticles(ParticleTypes.EXPLOSION,
                giant.getX(), giant.getY() + 0.15D, giant.getZ(), 3,
                1.4D, 0.2D, 1.4D, 0.02D);
        level.sendParticles(ParticleTypes.CLOUD,
                giant.getX(), giant.getY() + 0.15D, giant.getZ(), 22,
                radius * 0.55D, 0.12D, radius * 0.55D, 0.08D);
        if (finalBoss) {
            level.sendParticles(ParticleTypes.SONIC_BOOM,
                    giant.getX(), giant.getY() + 0.8D, giant.getZ(), 1,
                    0.0D, 0.0D, 0.0D, 0.0D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    giant.getX(), giant.getY() + 0.2D, giant.getZ(), 26,
                    radius * 0.8D, 0.12D, radius * 0.8D, 0.03D);
        }
        level.playSound(null, giant.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE, finalBoss ? 1.8F : 1.0F, finalBoss ? 0.52F : 0.78F);
        giant.getPersistentData().putInt(STOMP_COOLDOWN, finalBoss ? 90 : 110);
    }
}
