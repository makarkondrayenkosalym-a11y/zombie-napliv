package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Server-authoritative personal currency stored in player persistent data. */
public final class CoinEconomy {
    private static final String BALANCE_KEY = "ZombieNaplivCoins";
    private static final String BOUNTY_PAID_KEY = "ZombieNaplivBountyPaid";

    public static int getBalance(ServerPlayer player) {
        return Math.max(0, player.getPersistentData().getInt(BALANCE_KEY));
    }

    public static boolean trySpend(ServerPlayer player, int amount) {
        if (amount < 0 || getBalance(player) < amount) {
            return false;
        }
        player.getPersistentData().putInt(BALANCE_KEY, getBalance(player) - amount);
        return true;
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || victim instanceof Player) {
            return;
        }
        ServerPlayer killer = null;
        Entity causingEntity = event.getSource().getEntity();
        if (causingEntity instanceof ServerPlayer directPlayer) {
            killer = directPlayer;
        } else if (event.getSource().getDirectEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer projectileOwner) {
            // Projectile sources can expose the projectile as the direct entity;
            // credit its player owner instead of silently losing the bounty.
            killer = projectileOwner;
        }
        if (killer == null) {
            return;
        }
        if (victim.getPersistentData().getBoolean(BOUNTY_PAID_KEY)) {
            return;
        }

        int reward = rewardFor(victim);
        if (reward <= 0) {
            return;
        }

        victim.getPersistentData().putBoolean(BOUNTY_PAID_KEY, true);
        int balance = (int) Math.min(Integer.MAX_VALUE, (long) getBalance(killer) + reward);
        killer.getPersistentData().putInt(BALANCE_KEY, balance);
        killer.displayClientMessage(Component.literal("+" + reward + " коинов  •  Баланс: " + balance), true);
        HordeNetwork.syncCoins(killer);
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        int balance = Math.max(0, event.getOriginal().getPersistentData().getInt(BALANCE_KEY));
        event.getEntity().getPersistentData().putInt(BALANCE_KEY, balance);
    }

    private static int rewardFor(LivingEntity victim) {
        if (!(victim instanceof Zombie zombie)) {
            return 1;
        }
        if (!zombie.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)) {
            return 3;
        }
        int nightBonus = Math.min(5,
                Math.max(0, zombie.getPersistentData().getInt(HordeZombieLogic.NIGHT_TAG) - 1) / 10);
        int baseReward;
        if (zombie.getPersistentData().getBoolean(HordeZombieLogic.LEADER_TAG)) baseReward = 25;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.TANK_TAG)) baseReward = 22;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.BERSERKER_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.FLYER_TAG)) baseReward = 12;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.HUNTER_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.MEDIC_TAG)) baseReward = 10;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.SHIELD_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.SHADOW_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.HEAVY_TAG)) baseReward = 9;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.FROST_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.ACID_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.ELECTRIC_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.PYRO_TAG)) baseReward = 8;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.LEAPER_TAG)) baseReward = 7;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.SCREAMER_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.SPITTER_TAG)) baseReward = 8;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.BREACHER_TAG)
                || zombie.getPersistentData().getBoolean(HordeZombieLogic.BOMBER_TAG)) baseReward = 7;
        else if (zombie.getPersistentData().getBoolean(HordeZombieLogic.RUNNER_TAG)) baseReward = 5;
        else baseReward = 3;
        if (zombie.getPersistentData().getBoolean(TaczMobWeaponLogic.GUNNER_TAG)) {
            baseReward += 3;
        }
        return baseReward + nightBonus;
    }
}
