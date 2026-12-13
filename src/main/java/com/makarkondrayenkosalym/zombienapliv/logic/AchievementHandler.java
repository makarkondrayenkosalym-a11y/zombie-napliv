package com.makarkondrayenkosalym.zombienapliv.logic;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** Small, server-awarded advancement set for horde kills and progression milestones. */
public final class AchievementHandler {
    private static final String ROOT = "first_blood";

    public static void award(ServerPlayer player, String id) {
        if (player == null || player.getServer() == null || id == null || id.isBlank()) {
            return;
        }
        if (!ROOT.equals(id)) {
            awardSingle(player, ROOT);
        }
        awardSingle(player, id);
    }

    private static void awardSingle(ServerPlayer player, String id) {
        Advancement advancement = player.getServer().getAdvancements()
                .getAdvancement(new ResourceLocation("zombie_napliv", id));
        if (advancement != null) {
            player.getAdvancements().award(advancement, "complete");
        }
    }

    public static void awardKillAchievements(ServerPlayer player, LivingEntity victim,
                                             long totalKills, int balance) {
        var data = victim.getPersistentData();
        if (totalKills <= 1L) award(player, ROOT);
        if (data.getBoolean(HordeZombieLogic.HORDE_TAG)) award(player, "horde_hunter");

        if (data.getBoolean(HordeZombieLogic.HEAVY_TAG)) award(player, "bruiser_slayer");
        if (data.getBoolean(HordeZombieLogic.SMALL_TAG)) award(player, "small_hunter");
        if (data.getBoolean(TaczMobWeaponLogic.GUNNER_TAG)) award(player, "gunner_hunter");
        if (data.getBoolean(HordeZombieLogic.TANK_TAG)) award(player, "tank_slayer");
        if (data.getBoolean(HordeZombieLogic.LEADER_TAG)) award(player, "leader_hunter");
        if (data.getBoolean(HordeZombieLogic.GIANT_TAG)) award(player, "giant_slayer");
        if (data.getBoolean(HordeZombieLogic.FINAL_BOSS_TAG)) award(player, "colossus_slayer");

        if (victim.getType() == EntityType.SKELETON) award(player, "bone_collector");
        if (victim.getType() == EntityType.STRAY) award(player, "frozen_bones");
        if (victim.getType() == EntityType.WITHER_SKELETON) award(player, "wither_bones");

        if (totalKills >= 100L) award(player, "hundred_kills");
        if (totalKills >= 500L) award(player, "five_hundred_kills");
        awardCoinMilestones(player, balance);
    }

    public static void awardCoinMilestones(ServerPlayer player, int balance) {
        if (balance >= 1000) award(player, "coin_saver");
        if (balance >= 5000) award(player, "coin_tycoon");
    }

    public static void awardWaveMilestones(ServerPlayer player, int wave) {
        if (wave >= 5) award(player, "wave_five");
        if (wave >= 10) award(player, "wave_ten");
        if (wave >= 20) award(player, "wave_twenty");
        if (wave >= 50) award(player, "wave_fifty");
        if (wave >= 100) award(player, "wave_one_hundred");
    }

    public static void awardPurchase(ServerPlayer player) {
        award(player, "first_purchase");
    }

    private AchievementHandler() {
    }
}
