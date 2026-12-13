package com.makarkondrayenkosalym.zombienapliv.logic;

import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.TickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public final class SurvivorPerks {
    public static final int FIELD_MEDIC = 0;
    public static final int SCAVENGER = 1;
    public static final int REINFORCED_VEST = 2;
    public static final int ADRENALINE = 3;
    public static final int SECOND_WIND = 4;
    public static final int INFINITE_AMMO = 5;
    public static final int TACTICAL_SPRINT = 6;
    public static final int COMBAT_REFLEX = 7;
    public static final int BLOOD_HARVEST = 8;
    public static final int FIELD_SURGEON = 9;
    public static final int WAR_PROFITEER = 10;
    public static final int ASSAULT_TRAINING = 11;
    public static final int VETERAN_HEART = 12;
    public static final int VETERAN_ARMOR = 13;
    public static final int EXTRA_HEARTS = 14;
    public static final int FIELD_REGENERATION = 15;

    private static final String PREFIX = "ZombieNaplivPerk_";
    private static final String SECOND_WIND_READY = "ZombieNaplivSecondWindReady";
    private static final String ADRENALINE_READY = "ZombieNaplivAdrenalineReady";
    private static final String TACTICAL_SPRINT_READY = "ZombieNaplivTacticalSprintReady";
    private static final String COMBAT_REFLEX_READY = "ZombieNaplivCombatReflexReady";
    private static final String BLOOD_HARVEST_READY = "ZombieNaplivBloodHarvestReady";
    private static final String FIELD_REGENERATION_READY = "ZombieNaplivFieldRegenerationReady";
    private static final UUID EXTRA_HEARTS_MODIFIER =
            UUID.fromString("5b9c2362-9fb0-4b79-9a7a-8fc7c9f1e4c3");
    private static final UUID VETERAN_HEART_MODIFIER =
            UUID.fromString("62b68b73-1e4a-4a81-b31c-eaf7caac0d70");

    private record Perk(String id, String name, String effect, int cost, int unlockWave) {
    }

    private static final Perk[] PERKS = {
            new Perk("FieldMedic", "Полевой медик", "Аптечки лечат ещё на 3 HP", 280, 5),
            new Perk("Scavenger", "Собиратель", "+20% коинов за убийства", 900, 10),
            new Perk("ReinforcedVest", "Усиленный жилет", "На 10% меньше входящего урона", 2_400, 20),
            new Perk("Adrenaline", "Адреналин", "Убийство заражённого даёт Скорость I", 4_500, 35),
            new Perk("SecondWind", "Второе дыхание",
                    "Спасает от смертельного удара раз в 10 минут", 8_500, 50),
            new Perk("InfiniteAmmo", "Бесконечный боезапас",
                    "Бесконечный универсальный запас патронов TaCZ; перезарядка остаётся обычной",
                    10_000, 50),
            new Perk("TacticalSprint", "Тактический рывок",
                    "Скорость II после убийства орды (кд 8 сек.)", 11_500, 60),
            new Perk("CombatReflex", "Боевые рефлексы",
                    "Когда удар опускает здоровье до 50% или ниже, даёт Сопротивление I на 4 сек. (кд 30 сек.)",
                    14_500, 75),
            new Perk("BloodHarvest", "Кровавая жатва",
                    "Убийство заражённого восстанавливает 2 HP (кд 5 сек.)", 18_500, 90),
            new Perk("FieldSurgeon", "Полевой хирург",
                    "Аптечки лечат ещё на 4 HP и перезаряжаются за 3 сек.", 22_000, 100),
            new Perk("AssaultTraining", "Штурмовая подготовка",
                    "+15% урона по заражённым орды", 28_000, 110),
            new Perk("WarProfiteer", "Ветеран снабжения",
                    "Ещё +20% коинов за убийства", 32_000, 125),
            new Perk("VeteranHeart", "Крепкое сердце",
                    "+4 к максимальному здоровью (2 сердца)", 32_000, 130),
            new Perk("VeteranArmor", "Броня ветерана",
                    "Дополнительно −8% входящего урона (до −18% вместе с жилетом)", 40_000, 150),
            new Perk("ExtraHearts", "Запас здоровья",
                    "+4 к максимальному здоровью (ещё 2 сердца)", 4_500, 25),
            new Perk("FieldRegeneration", "Полевая регенерация",
                    "Регенерация I на 4 секунды после убийства орды (перезарядка 12 секунд)", 6_500, 45)
    };

    public static int getPerkCount() {
        return PERKS.length;
    }

    public static String getPerkDescription(int index) {
        if (index < 0 || index >= PERKS.length) {
            return "";
        }
        Perk perk = PERKS[index];
        return perk.cost() + " коинов → " + perk.name() + " — " + perk.effect()
                + " (доступно при уровне орды " + perk.unlockWave() + ")";
    }

    public static boolean hasPerk(Player player, int index) {
        return index >= 0 && index < PERKS.length
                && player.getPersistentData().getBoolean(PREFIX + PERKS[index].id());
    }

    public static int getMedkitBonus(Player player) {
        return (hasPerk(player, FIELD_MEDIC) ? 3 : 0)
                + (hasPerk(player, FIELD_SURGEON) ? 4 : 0);
    }

    public static int getMedkitCooldown(Player player) {
        return hasPerk(player, FIELD_SURGEON) ? 60 : 100;
    }

    public static int applyCoinBonus(ServerPlayer player, int baseReward) {
        int percent = 100
                + (hasPerk(player, SCAVENGER) ? 20 : 0)
                + (hasPerk(player, WAR_PROFITEER) ? 20 : 0);
        return (int) Math.min(Integer.MAX_VALUE, ((long) baseReward * percent + 99L) / 100L);
    }

    public static boolean purchase(ServerPlayer player, int index) {
        if (index < 0 || index >= PERKS.length) {
            player.sendSystemMessage(Component.literal("Неизвестное улучшение."));
            return false;
        }

        Perk perk = PERKS[index];
        if (index == INFINITE_AMMO && !ModList.get().isLoaded("tacz")) {
            player.sendSystemMessage(Component.literal(
                    "Для бесконечного боезапаса необходим TaCZ 1.20.1 на сервере и клиенте."));
            return false;
        }
        String key = PREFIX + perk.id();
        if (player.getPersistentData().getBoolean(key)) {
            player.sendSystemMessage(Component.literal("Это улучшение уже куплено: " + perk.name() + "."));
            return false;
        }

        // In manual mode the selected horde strength also determines shop/perk unlocks.
        // Automatic mode falls back to the real progression night.
        HordeSavedData hordeData = HordeSavedData.get(player.serverLevel().getServer().overworld());
        int unlockLevel = hordeData.getEffectiveUnlockLevel();
        if (unlockLevel < perk.unlockWave()) {
            player.sendSystemMessage(Component.literal("Улучшение «" + perk.name()
                    + "» доступно при уровне орды " + perk.unlockWave()
                    + ". Текущий уровень разблокировки: " + unlockLevel
                    + " (" + hordeData.getEffectiveUnlockSource() + ")."));
            return false;
        }

        if (!CoinEconomy.trySpend(player, perk.cost())) {
            player.sendSystemMessage(Component.literal("Не хватает коинов. Нужно: " + perk.cost() + "."));
            return false;
        }

        player.getPersistentData().putBoolean(key, true);
        if (index == INFINITE_AMMO) {
            ensureInfiniteAmmoBox(player);
        }
        if (index == VETERAN_HEART) {
            applyVeteranHeart(player, true);
        }
        if (index == EXTRA_HEARTS) {
            applyExtraHearts(player, true);
        }
        player.sendSystemMessage(Component.literal("Куплено улучшение «" + perk.name()
                + "»: " + perk.effect() + "."));
        return true;
    }

    private static void applyExtraHearts(Player player, boolean restoreHealth) {
        if (!hasPerk(player, EXTRA_HEARTS)) {
            return;
        }
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null || maxHealth.getModifier(EXTRA_HEARTS_MODIFIER) != null) {
            return;
        }
        maxHealth.addPermanentModifier(new AttributeModifier(
                EXTRA_HEARTS_MODIFIER,
                "Zombie Napliv Extra Hearts",
                4.0D,
                AttributeModifier.Operation.ADDITION
        ));
        if (restoreHealth) {
            player.heal(4.0F);
        }
    }

    private static void applyVeteranHeart(Player player, boolean restoreHealth) {
        if (!hasPerk(player, VETERAN_HEART)) {
            return;
        }
        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null || maxHealth.getModifier(VETERAN_HEART_MODIFIER) != null) {
            return;
        }

        maxHealth.addPermanentModifier(new AttributeModifier(
                VETERAN_HEART_MODIFIER,
                "Zombie Napliv Veteran Heart",
                4.0D,
                AttributeModifier.Operation.ADDITION
        ));
        if (restoreHealth) {
            player.heal(4.0F);
        }
    }

    private static ServerPlayer resolvePlayerAttacker(DamageSource source) {
        Entity attacker = source.getEntity();
        if (attacker instanceof ServerPlayer player) {
            return player;
        }
        if (source.getDirectEntity() instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer owner) {
            return owner;
        }
        return null;
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        for (Perk perk : PERKS) {
            String key = PREFIX + perk.id();
            if (event.getOriginal().getPersistentData().getBoolean(key)) {
                event.getEntity().getPersistentData().putBoolean(key, true);
            }
        }

        String[] keys = {
                SECOND_WIND_READY, ADRENALINE_READY, TACTICAL_SPRINT_READY,
                COMBAT_REFLEX_READY, BLOOD_HARVEST_READY, FIELD_REGENERATION_READY
        };
        for (String key : keys) {
            event.getEntity().getPersistentData().putLong(key,
                    event.getOriginal().getPersistentData().getLong(key));
        }

        if (event.getEntity() instanceof ServerPlayer player) {
            applyVeteranHeart(player, false);
            applyExtraHearts(player, false);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            applyVeteranHeart(player, false);
            applyExtraHearts(player, false);
            ensureInfiniteAmmoBox(player);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 100 != 0
                || !hasPerk(player, INFINITE_AMMO)) {
            return;
        }
        ensureInfiniteAmmoBox(player);
    }

    /**
     * TaCZ exposes a universal creative ammo box. It supplies every compatible
     * gun with an unlimited reserve while preserving normal magazine/reload timing.
     * Reflection keeps TaCZ fully optional for servers without the dependency.
     */
    private static void ensureInfiniteAmmoBox(ServerPlayer player) {
        if (!hasPerk(player, INFINITE_AMMO) || !ModList.get().isLoaded("tacz")) {
            return;
        }

        Item ammoBoxItem = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "ammo_box"));
        if (ammoBoxItem == null || ammoBoxItem == net.minecraft.world.item.Items.AIR) {
            return;
        }

        try {
            ClassLoader loader = ammoBoxItem.getClass().getClassLoader();
            Class<?> ammoBoxApi = Class.forName("com.tacz.guns.api.item.IAmmoBox", false, loader);
            if (!ammoBoxApi.isInstance(ammoBoxItem)) {
                return;
            }
            var isAllTypeCreative = ammoBoxApi.getMethod("isAllTypeCreative", ItemStack.class);
            for (ItemStack stack : player.getInventory().items) {
                if (!stack.isEmpty() && stack.getItem() == ammoBoxItem
                        && Boolean.TRUE.equals(isAllTypeCreative.invoke(ammoBoxItem, stack))) {
                    return;
                }
            }
            for (ItemStack stack : player.getInventory().offhand) {
                if (!stack.isEmpty() && stack.getItem() == ammoBoxItem
                        && Boolean.TRUE.equals(isAllTypeCreative.invoke(ammoBoxItem, stack))) {
                    return;
                }
            }
            for (ItemEntity itemEntity : player.serverLevel().getEntitiesOfClass(
                    ItemEntity.class, player.getBoundingBox().inflate(8.0D))) {
                ItemStack droppedStack = itemEntity.getItem();
                if (itemEntity.isAlive() && droppedStack.getItem() == ammoBoxItem
                        && Boolean.TRUE.equals(isAllTypeCreative.invoke(ammoBoxItem, droppedStack))) {
                    return;
                }
            }

            ItemStack infiniteBox = new ItemStack(ammoBoxItem);
            ammoBoxApi.getMethod("setCreative", ItemStack.class, boolean.class)
                    .invoke(ammoBoxItem, infiniteBox, true);
            if (!player.getInventory().add(infiniteBox)) {
                player.drop(infiniteBox, false);
            }
            player.getInventory().setChanged();
            player.sendSystemMessage(Component.literal(
                    "Бесконечный боезапас готов: универсальный ящик TaCZ добавлен в инвентарь."));
        } catch (ReflectiveOperationException | LinkageError | RuntimeException exception) {
            player.sendSystemMessage(Component.literal(
                    "Не удалось создать ящик TaCZ. Проверь версию TaCZ 1.20.1."));
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        // Applies to melee and player-owned projectiles when the source exposes its owner.
        if (event.getEntity().getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)) {
            ServerPlayer attacker = resolvePlayerAttacker(event.getSource());
            if (attacker != null && hasPerk(attacker, ASSAULT_TRAINING)) {
                event.setAmount(event.getAmount() * 1.15F);
            }
        }

        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        float reduction = 0.0F;
        if (hasPerk(player, REINFORCED_VEST)) {
            reduction += 0.10F;
        }
        if (hasPerk(player, VETERAN_ARMOR)) {
            reduction += 0.08F;
        }
        if (reduction > 0.0F) {
            event.setAmount(event.getAmount() * Math.max(0.75F, 1.0F - reduction));
        }

        long now = player.serverLevel().getGameTime();
        if (hasPerk(player, COMBAT_REFLEX) && event.getAmount() > 0.0F
                && player.getHealth() - event.getAmount() <= player.getMaxHealth() * 0.50F
                && now >= player.getPersistentData().getLong(COMBAT_REFLEX_READY)) {
            player.getPersistentData().putLong(COMBAT_REFLEX_READY, now + 600L);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0));
            player.displayClientMessage(Component.literal("БОЕВЫЕ РЕФЛЕКСЫ!"), true);
            player.serverLevel().sendParticles(ParticleTypes.CRIT,
                    player.getX(), player.getY() + 1.0D, player.getZ(),
                    10, 0.35D, 0.45D, 0.35D, 0.03D);
        }

        if (!hasPerk(player, SECOND_WIND) || event.getAmount() < player.getHealth()) {
            return;
        }
        if (now < player.getPersistentData().getLong(SECOND_WIND_READY)) {
            return;
        }

        event.setAmount(0.0F);
        player.getPersistentData().putLong(SECOND_WIND_READY, now + 12_000L);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
        player.displayClientMessage(Component.literal(
                "ВТОРОЕ ДЫХАНИЕ! Ты избежал смертельного удара."), true);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                player.getX(), player.getY() + 1.0D, player.getZ(),
                28, 0.45D, 0.7D, 0.45D, 0.08D);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        ServerPlayer killer = resolvePlayerAttacker(event.getSource());
        if (killer == null || !victim.getPersistentData().getBoolean(HordeZombieLogic.HORDE_TAG)) {
            return;
        }

        long now = killer.serverLevel().getGameTime();
        if (hasPerk(killer, ADRENALINE)
                && now >= killer.getPersistentData().getLong(ADRENALINE_READY)) {
            killer.getPersistentData().putLong(ADRENALINE_READY, now + 100L);
            killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
        }

        if (hasPerk(killer, TACTICAL_SPRINT)
                && now >= killer.getPersistentData().getLong(TACTICAL_SPRINT_READY)) {
            killer.getPersistentData().putLong(TACTICAL_SPRINT_READY, now + 160L);
            killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
            killer.displayClientMessage(Component.literal("ТАКТИЧЕСКИЙ РЫВОК!"), true);
        }

        if (hasPerk(killer, BLOOD_HARVEST)
                && now >= killer.getPersistentData().getLong(BLOOD_HARVEST_READY)
                && killer.getHealth() < killer.getMaxHealth()) {
            killer.getPersistentData().putLong(BLOOD_HARVEST_READY, now + 100L);
            killer.heal(2.0F);
            killer.serverLevel().sendParticles(ParticleTypes.HEART,
                    killer.getX(), killer.getY() + 1.0D, killer.getZ(),
                    3, 0.25D, 0.35D, 0.25D, 0.01D);
        }

        if (hasPerk(killer, FIELD_REGENERATION)
                && now >= killer.getPersistentData().getLong(FIELD_REGENERATION_READY)
                && killer.getHealth() < killer.getMaxHealth()) {
            killer.getPersistentData().putLong(FIELD_REGENERATION_READY, now + 240L);
            killer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0));
            killer.serverLevel().sendParticles(ParticleTypes.HEART,
                    killer.getX(), killer.getY() + 1.0D, killer.getZ(),
                    7, 0.32D, 0.45D, 0.32D, 0.02D);
            killer.displayClientMessage(Component.literal("ПОЛЕВАЯ РЕГЕНЕРАЦИЯ!"), true);
        }
    }
}
