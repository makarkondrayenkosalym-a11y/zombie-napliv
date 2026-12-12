package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

/**
 * Lightweight, server-only sound memory for horde AI.
 *
 * Noise is intentionally an approximation rather than a global sound-event
 * listener: it records player movement, combat and projectiles without
 * subscribing to every sound emitted by every entity in the world.
 */
public final class HordeNoiseTracker {
    private static final List<Noise> NOISES = new ArrayList<>();
    private static final int MAX_NOISE_EVENTS = 256;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        if (!(event.player instanceof ServerPlayer player)
                || player.tickCount % 10 != 0 || !player.onGround()
                || !noiseEnabled(player.serverLevel())) {
            return;
        }

        // Do not create footsteps for a stationary player. Horizontal velocity
        // is used instead of position polling, keeping this cheap on servers.
        if (player.getDeltaMovement().horizontalDistanceSqr() < 0.0025D) {
            return;
        }

        if (player.isSprinting()) {
            record(player, 18.0D, 36L);
        } else if (player.isCrouching()) {
            // Sneaking is quieter, not completely silent.
            record(player, 4.5D, 12L);
        } else {
            record(player, 9.0D, 20L);
        }
    }

    @SubscribeEvent
    public void onPlayerDamage(LivingHurtEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof ServerPlayer player && noiseEnabled(player.serverLevel())) {
            record(player, 26.0D, 50L);
        }
    }

    @SubscribeEvent
    public void onProjectileSpawn(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !noiseEnabled(level)) {
            return;
        }

        if (event.getEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer player) {
            record(player, 30.0D, 55L);
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        synchronized (NOISES) {
            NOISES.clear();
        }
    }

    private static boolean noiseEnabled(ServerLevel level) {
        return HordeConfig.REACT_TO_NOISE.get()
                && HordeSavedData.get(level.getServer().overworld()).isNoiseEnabled();
    }

    private static void record(ServerPlayer player, double radius, long duration) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        synchronized (NOISES) {
            prune(now);
            NOISES.add(new Noise(level, player.getUUID(), player.position(), radius, now + duration));
            if (NOISES.size() > MAX_NOISE_EVENTS) {
                NOISES.subList(0, NOISES.size() - MAX_NOISE_EVENTS).clear();
            }
        }
    }

    public static ServerPlayer findHeardPlayer(ServerLevel level, Vec3 listenerPosition) {
        if (!noiseEnabled(level)) {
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
