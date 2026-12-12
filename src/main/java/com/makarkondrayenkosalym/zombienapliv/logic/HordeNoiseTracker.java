package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class HordeNoiseTracker {
    private static final List<Noise> NOISES = new ArrayList<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !HordeConfig.REACT_TO_NOISE.get()) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player) || player.tickCount % 10 != 0) {
            return;
        }

        if (player.isSprinting()) {
            record(player, 14.0D, 36L);
        }
    }

    @SubscribeEvent
    public void onPlayerDamage(LivingHurtEvent event) {
        if (!HordeConfig.REACT_TO_NOISE.get()) {
            return;
        }

        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof ServerPlayer player) {
            record(player, 24.0D, 50L);
        }
    }

    @SubscribeEvent
    public void onProjectileSpawn(EntityJoinLevelEvent event) {
        if (!HordeConfig.REACT_TO_NOISE.get() || !(event.getLevel() instanceof ServerLevel)) {
            return;
        }

        if (event.getEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer player) {
            record(player, 30.0D, 55L);
        }
    }

    private static void record(ServerPlayer player, double radius, long duration) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        synchronized (NOISES) {
            prune(now);
            NOISES.add(new Noise(level, player.getUUID(), player.position(), radius, now + duration));
            if (NOISES.size() > 256) {
                NOISES.subList(0, NOISES.size() - 256).clear();
            }
        }
    }

    public static ServerPlayer findHeardPlayer(ServerLevel level, Vec3 listenerPosition) {
        if (!HordeConfig.REACT_TO_NOISE.get()) {
            return null;
        }

        long now = level.getGameTime();
        synchronized (NOISES) {
            prune(now);
            Noise nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (Noise noise : NOISES) {
                if (noise.level != level) {
                    continue;
                }
                double distance = listenerPosition.distanceToSqr(noise.position);
                if (distance <= noise.radius * noise.radius && distance < nearestDistance) {
                    nearest = noise;
                    nearestDistance = distance;
                }
            }

            if (nearest == null) {
                return null;
            }

            ServerPlayer player = level.getServer().getPlayerList().getPlayer(nearest.playerId);
            return player != null && player.serverLevel() == level ? player : null;
        }
    }

    private static void prune(long now) {
        Iterator<Noise> iterator = NOISES.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().expiresAt < now) {
                iterator.remove();
            }
        }
    }

    private record Noise(ServerLevel level, UUID playerId, Vec3 position, double radius, long expiresAt) {
    }
}
