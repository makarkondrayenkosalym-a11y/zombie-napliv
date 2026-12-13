package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
    private static final String KILLS_KEY = "ZombieNaplivTotalKills";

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

    /**
     * Applies an operator-issued balance adjustment and immediately synchronizes the
     * authoritative server balance with the player's shop UI. This deliberately does
     * not award coin milestone advancements.
     */
    public static int adjustBalanceForCommand(ServerPlayer player, int delta) {
        int previous = getBalance(player);
        long adjusted = (long) previous + delta;
        int balance = (int) Math.max(0L, Math.min((long) Integer.MAX_VALUE, adjusted));
        if (balance != previous) {
            player.getPersistentData().putInt(BALANCE_KEY, balance);
            HordeNetwork.syncCoins(player);
        }
        return balance;
    }

    private static int addCoins(ServerPlayer player, int amount) {
        if (amount <= 0) {
            return getBalance(player);
        }
        int balance = (int) Math.min(Integer.MAX_VALUE, (long) getBalance(player) + amount);
        player.getPersistentData().putInt(BALANCE_KEY, balance);
        return balance;
    }

    /** Pays a completed horde night once per player, without kill-bounty multipliers. */
    public static void awardWaveCompletion(ServerPlayer player, int wave) {
        if (wave <= 0) {
            return;
        }
        // Keep the original early-game curve through wave 50. After that,
        // add a quadratic component so each later night pays more than the one
        // before it: the marginal increase itself grows with wave progression.
        long scaledReward;
        if (wave <= 50) {
            scaledReward = (long) wave * 10L;
        } else {
            long afterFifty = (long) wave - 50L;
            scaledReward = 500L + afterFifty * 20L + (afterFifty * afterFifty) / 5L;
        }
        int reward = (int) Math.min(Integer.MAX_VALUE, scaledReward);
        int balance = addCoins(player, reward);
        AchievementHandler.awardCoinMilestones(player, balance);
        HordeNetwork.syncCoins(player);
        player.displayClientMessage(Component.literal(
                "ВОЛНА " + wave + " ПЕРЕЖИТА!  +" + reward + " коинов  •  Баланс: " + balance
        ), true);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide || victim instanceof Player
                || victim.getPersistentData().getBoolean(BOUNTY_PAID_KEY)) {
            return;
        }

        ServerPlayer killer = resolvePlayerKiller(event);
        if (killer == null) {
            return;
        }

        int reward = rewardFor(victim);
        if (reward <= 0) {
            return;
        }

        // Every horde kill earns an additional progression bonus: +1 coin
        // per four horde-strength levels. This scales ordinary infected as
        // well as specialist roles, while leaving passive/non-horde kills alone.
        reward = applyHordeWaveBonus(victim, reward);
        reward = SurvivorPerks.applyCoinBonus(killer, reward);
        victim.getPersistentData().putBoolean(BOUNTY_PAID_KEY, true);
        if (victim.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)) {
            playHordeKillFeedback(victim, reward);
        }
        int balance = addCoins(killer, reward);
        long kills = killer.getPersistentData().getLong(KILLS_KEY) + 1L;
        killer.getPersistentData().putLong(KILLS_KEY, kills);

        killer.displayClientMessage(Component.literal("+" + reward + " коинов  •  Баланс: " + balance), true);
        HordeNetwork.syncCoins(killer);
        AchievementHandler.awardKillAchievements(killer, victim, kills, balance);
    }

    /**
     * Small coin-like feedback on regular horde kills, with a much clearer
     * celebration for elite enemies and milestone bosses. Kept server-side so
     * nearby clients hear/see the same event in multiplayer.
     */
    private static void playHordeKillFeedback(LivingEntity victim, int reward) {
        if (!(victim.level() instanceof ServerLevel level)) {
            return;
        }

        double x = victim.getX();
        double y = victim.getY() + Math.max(0.45D, victim.getBbHeight() * 0.55D);
        double z = victim.getZ();
        boolean boss = victim.getPersistentData().getBoolean(HordeZombieLogic.FINAL_BOSS_TAG)
                || victim.getPersistentData().getBoolean(HordeZombieLogic.GIANT_TAG)
                || reward >= 150;

        if (boss) {
            level.sendParticles(ParticleTypes.EXPLOSION, x, y, z,
                    3, 0.45D, 0.5D, 0.45D, 0.025D);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z,
                    22, 0.75D, 0.9D, 0.75D, 0.08D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z,
                    16, 0.7D, 0.75D, 0.7D, 0.025D);
            level.playSound(null, victim.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS, 0.9F, 0.88F);
        } else if (reward >= 18) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z,
                    8, 0.42D, 0.55D, 0.42D, 0.045D);
            level.sendParticles(ParticleTypes.CRIT, x, y, z,
                    10, 0.35D, 0.45D, 0.35D, 0.055D);
            level.playSound(null, victim.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, 0.55F, 1.15F);
        } else {
            level.sendParticles(ParticleTypes.CRIT, x, y, z,
                    5, 0.24D, 0.32D, 0.24D, 0.035D);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z,
                    2, 0.2D, 0.28D, 0.2D, 0.01D);
            level.playSound(null, victim.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS, 0.22F, 1.35F);
        }
    }

    private static ServerPlayer resolvePlayerKiller(LivingDeathEvent event) {
        Entity causingEntity = event.getSource().getEntity();
        if (causingEntity instanceof ServerPlayer player) {
            return player;
        }
        if (event.getSource().getDirectEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer owner) {
            return owner;
        }
        return null;
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        int balance = Math.max(0, event.getOriginal().getPersistentData().getInt(BALANCE_KEY));
        long kills = Math.max(0L, event.getOriginal().getPersistentData().getLong(KILLS_KEY));
        event.getEntity().getPersistentData().putInt(BALANCE_KEY, balance);
        event.getEntity().getPersistentData().putLong(KILLS_KEY, kills);
    }

    /**
     * Progressive bonus paid for every horde kill, including ordinary zombies
     * and special roles. The configured horde level is stored in NIGHT_TAG when
     * the mob is created, so manually raised levels and 100+ waves scale alike.
     */
    public static int applyHordeWaveBonus(LivingEntity victim, int baseReward) {
        if (baseReward <= 0 || !victim.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)) {
            return Math.max(0, baseReward);
        }
        int wave = Math.max(1, victim.getPersistentData().getInt(HordeZombieLogic.NIGHT_TAG));
        long waveBonus = wave / 4L;
        return (int) Math.min(Integer.MAX_VALUE, (long) baseReward + waveBonus);
    }

    /**
     * Bounties deliberately scale more slowly for common enemies and sharply
     * for the dangerous special units. This keeps the early shop useful without
     * making late-game bosses feel like ordinary zombies.
     */
    public static int rewardFor(LivingEntity victim) {
        var data = victim.getPersistentData();
        int wave = Math.max(1, data.getInt(HordeZombieLogic.NIGHT_TAG));

        if (data.getBoolean(HordeZombieLogic.FINAL_BOSS_TAG)) {
            return (int) Math.min(Integer.MAX_VALUE, 500L + (long) wave * 5L);
        }
        if (data.getBoolean(HordeZombieLogic.PLAGUE_TAG)) {
            return 10 + wave / 3;
        }
        if (data.getBoolean(HordeZombieLogic.CADAVER_TAG)) {
            return 12 + wave / 3;
        }
        if (data.getBoolean(HordeZombieLogic.SHOCKWAVE_TAG)) {
            return 30 + wave;
        }
        if (data.getBoolean(HordeZombieLogic.SIEGE_BEAST_TAG)) {
            return 35 + wave / 2;
        }
        if (data.getBoolean(HordeZombieLogic.GIANT_TAG)) {
            // Milestone giants: wave 20 ≈ 85 coins, increasing every appearance.
            return 55 + (int) Math.round(wave * 1.5D);
        }

        if (data.getBoolean(HordeZombieLogic.HORDE_TAG)) {
            if (data.getBoolean(HordeZombieLogic.TANK_TAG)) {
                return 45 + wave * 2;
            }
            if (data.getBoolean(HordeZombieLogic.SMALL_TAG)) {
                return 2 + wave / 10;
            }
            if (data.getBoolean(HordeZombieLogic.SKELETON_TAG)) {
                if (victim.getType() == EntityType.WITHER_SKELETON) return 10 + wave / 2;
                if (victim.getType() == EntityType.STRAY) return 5 + wave / 3;
                return 4 + wave / 4;
            }
            if (data.getBoolean(HordeZombieLogic.LEADER_TAG)) {
                return 28 + wave;
            }
            if (data.getBoolean(HordeZombieLogic.HEAVY_TAG)) {
                return 8 + (int) Math.round(wave * 0.60D);
            }
            if (data.getBoolean(HordeZombieLogic.BERSERKER_TAG)) {
                return 12 + (int) Math.round(wave * 0.65D);
            }
            if (data.getBoolean(HordeZombieLogic.HUNTER_TAG)
                    || data.getBoolean(HordeZombieLogic.MEDIC_TAG)
                    || data.getBoolean(HordeZombieLogic.FLYER_TAG)) {
                return 8 + wave / 2;
            }
            if (data.getBoolean(HordeZombieLogic.SHIELD_TAG)
                    || data.getBoolean(HordeZombieLogic.SHADOW_TAG)) {
                return 7 + wave / 3;
            }
            if (data.getBoolean(HordeZombieLogic.FROST_TAG)
                    || data.getBoolean(HordeZombieLogic.ACID_TAG)
                    || data.getBoolean(HordeZombieLogic.ELECTRIC_TAG)
                    || data.getBoolean(HordeZombieLogic.PYRO_TAG)
                    || data.getBoolean(HordeZombieLogic.SCREAMER_TAG)
                    || data.getBoolean(HordeZombieLogic.SPITTER_TAG)) {
                return 6 + wave / 4;
            }
            if (data.getBoolean(HordeZombieLogic.BREACHER_TAG)
                    || data.getBoolean(HordeZombieLogic.BOMBER_TAG)) {
                return 6 + wave / 3;
            }
            if (data.getBoolean(HordeZombieLogic.RUNNER_TAG)
                    || data.getBoolean(HordeZombieLogic.LEAPER_TAG)) {
                return 4 + wave / 4;
            }
            if (data.getBoolean(TaczMobWeaponLogic.GUNNER_TAG)) {
                return 6 + wave / 4;
            }

            // Ordinary horde zombies slowly become more valuable every five waves.
            return 3 + wave / 5;
        }

        EntityType<?> type = victim.getType();
        if (type == EntityType.COW || type == EntityType.PIG || type == EntityType.SHEEP
                || type == EntityType.CHICKEN || type == EntityType.RABBIT) {
            return 2;
        }
        if (type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER) {
            return 3;
        }
        if (type == EntityType.PILLAGER) return 6;
        if (type == EntityType.VINDICATOR) return 8;
        if (type == EntityType.EVOKER) return 14;
        if (type == EntityType.RAVAGER) return 25;
        if (type == EntityType.WITCH) return 8;
        if (type == EntityType.SKELETON) return 4;
        if (type == EntityType.STRAY) return 5;
        if (type == EntityType.WITHER_SKELETON) return 12;
        if (type == EntityType.CREEPER) return 5;
        if (type == EntityType.SPIDER || type == EntityType.CAVE_SPIDER) return 3;
        if (type == EntityType.ENDERMAN) return 6;
        if (type == EntityType.GUARDIAN) return 7;
        if (type == EntityType.ELDER_GUARDIAN) return 50;
        if (type == EntityType.BLAZE) return 8;
        if (type == EntityType.GHAST) return 12;
        if (type == EntityType.PIGLIN_BRUTE) return 10;
        if (type == EntityType.HOGLIN) return 7;
        if (type == EntityType.PHANTOM) return 5;
        if (type == EntityType.SLIME || type == EntityType.MAGMA_CUBE) return 2;
        if (victim instanceof Zombie) return 3;
        return 1;
    }
}
