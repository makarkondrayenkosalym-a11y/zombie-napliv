package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Permanent, server-authoritative survivor upgrades bought with the existing
 * coin balance. Perks live in player persistent NBT and survive death/relog.
 */
public final class SurvivorPerks {
    public static final int FIELD_MEDIC = 0;
    public static final int SCAVENGER = 1;
    public static final int REINFORCED_VEST = 2;
    public static final int ADRENALINE = 3;
    public static final int SECOND_WIND = 4;

    private static final String PREFIX = "ZombieNaplivPerk_";
    private static final String SECOND_WIND_READY = "ZombieNaplivSecondWindReady";
    private static final String ADRENALINE_READY = "ZombieNaplivAdrenalineReady";

    private record Perk(String id, String name, String effect, int cost, int unlockWave) { }

    private static final Perk[] PERKS = {
            new Perk("FieldMedic", "Полевой медик", "Аптечки лечат ещё на 3 HP", 350, 5),
            new Perk("Scavenger", "Собиратель", "+20% коинов за убийства", 700, 10),
            new Perk("ReinforcedVest", "Усиленный жилет", "На 10% меньше входящего урона", 1200, 20),
            new Perk("Adrenaline", "Адреналин", "Убийство заражённого даёт Скорость I", 1800, 35),
            new Perk("SecondWind", "Второе дыхание", "Спасает от смертельного удара раз в 10 минут", 2800, 50)
    };

    public static int getPerkCount() {
        return PERKS.length;
    }

    public static String getPerkDescription(int index) {
        if (index < 0 || index >= PERKS.length) return "";
        Perk perk = PERKS[index];
        return perk.cost() + " коинов → " + perk.name() + " — " + perk.effect()
                + " (открывается с волны " + perk.unlockWave() + ")";
    }

    public static boolean hasPerk(Player player, int index) {
        return index >= 0 && index < PERKS.length
                && player.getPersistentData().getBoolean(PREFIX + PERKS[index].id());
    }

    public static int getMedkitBonus(Player player) {
        return hasPerk(player, FIELD_MEDIC) ? 3 : 0;
    }

    public static int applyCoinBonus(ServerPlayer player, int baseReward) {
        return hasPerk(player, SCAVENGER) ? (baseReward * 120 + 99) / 100 : baseReward;
    }

    public static boolean purchase(ServerPlayer player, int index) {
        if (index < 0 || index >= PERKS.length) {
            player.sendSystemMessage(Component.literal("Неизвестное улучшение."));
            return false;
        }

        Perk perk = PERKS[index];
        String key = PREFIX + perk.id();
        if (player.getPersistentData().getBoolean(key)) {
            player.sendSystemMessage(Component.literal("Это улучшение уже куплено: " + perk.name() + "."));
            return false;
        }

        int currentWave = HordeSavedData.get(player.serverLevel().getServer().overworld()).getCurrentNight();
        if (currentWave < perk.unlockWave()) {
            player.sendSystemMessage(Component.literal("Улучшение «" + perk.name()
                    + "» откроется с волны " + perk.unlockWave() + ". Сейчас волна " + currentWave + "."));
            return false;
        }

        if (!CoinEconomy.trySpend(player, perk.cost())) {
            player.sendSystemMessage(Component.literal("Не хватает коинов. Нужно: " + perk.cost() + "."));
            return false;
        }

        player.getPersistentData().putBoolean(key, true);
        player.sendSystemMessage(Component.literal("Куплено улучшение «" + perk.name() + "»: " + perk.effect() + "."));
        return true;
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        for (Perk perk : PERKS) {
            String key = PREFIX + perk.id();
            if (event.getOriginal().getPersistentData().getBoolean(key)) {
                event.getEntity().getPersistentData().putBoolean(key, true);
            }
        }
        event.getEntity().getPersistentData().putLong(SECOND_WIND_READY,
                event.getOriginal().getPersistentData().getLong(SECOND_WIND_READY));
        event.getEntity().getPersistentData().putLong(ADRENALINE_READY,
                event.getOriginal().getPersistentData().getLong(ADRENALINE_READY));
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (hasPerk(player, REINFORCED_VEST)) {
            event.setAmount(event.getAmount() * 0.90F);
        }

        if (!hasPerk(player, SECOND_WIND) || event.getAmount() < player.getHealth()) return;
        long now = player.serverLevel().getGameTime();
        long readyAt = player.getPersistentData().getLong(SECOND_WIND_READY);
        if (now < readyAt) return;

        // Cancel only the lethal hit. The long cooldown keeps this from becoming immortality.
        event.setAmount(0.0F);
        player.getPersistentData().putLong(SECOND_WIND_READY, now + 12000L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
        player.displayClientMessage(Component.literal("ВТОРОЕ ДЫХАНИЕ! Ты избежал смертельного удара."), true);
        if (player.serverLevel() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    28, 0.45D, 0.7D, 0.45D, 0.08D);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)
                || !victim.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)
                || !hasPerk(killer, ADRENALINE)) {
            return;
        }

        long now = killer.serverLevel().getGameTime();
        if (now < killer.getPersistentData().getLong(ADRENALINE_READY)) return;
        killer.getPersistentData().putLong(ADRENALINE_READY, now + 100L);
        killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
    }
}
