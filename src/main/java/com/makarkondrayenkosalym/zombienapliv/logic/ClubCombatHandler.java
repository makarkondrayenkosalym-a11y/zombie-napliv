package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClubCombatHandler {
    private static final double SWEEP_RADIUS = 4.5D;
    private static final float SWEEP_DAMAGE = 1.0F;
    private static final ThreadLocal<Boolean> APPLYING_SWEEP = ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (APPLYING_SWEEP.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || event.getSource().getDirectEntity() != player
                || !player.getMainHandItem().is(ModItems.CLUB.get())
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }

        LivingEntity primaryTarget = event.getEntity();
        AABB area = player.getBoundingBox().inflate(SWEEP_RADIUS, 2.0D, SWEEP_RADIUS);
        var nearbyEnemies = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != primaryTarget
                        && entity != player
                        && entity.isAlive()
                        && entity instanceof Enemy
                        && player.distanceToSqr(entity) <= SWEEP_RADIUS * SWEEP_RADIUS
                        && player.hasLineOfSight(entity));

        if (nearbyEnemies.isEmpty()) {
            return;
        }

        APPLYING_SWEEP.set(true);
        try {
            for (LivingEntity enemy : nearbyEnemies) {
                if (enemy.hurt(level.damageSources().playerAttack(player), SWEEP_DAMAGE)) {
                    double dx = enemy.getX() - player.getX();
                    double dz = enemy.getZ() - player.getZ();
                    enemy.knockback(0.55D, -dx, -dz);
                }
            }
        } finally {
            APPLYING_SWEEP.set(false);
        }

        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 0.55F, 0.9F + level.random.nextFloat() * 0.18F);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
    }
}
