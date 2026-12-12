package com.makarkondrayenkosalym.zombienapliv.trade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public final class SupplyExchange {
    public static final int CATEGORY_EQUIPMENT = 0;
    public static final int CATEGORY_TACZ_WEAPONS = 1;
    public static final int CATEGORY_TACZ_AMMO = 2;

    public record Offer(int cost, Supplier<ItemStack> reward, String description) {
    }

    private static final Offer[] EQUIPMENT_OFFERS = new Offer[]{
            new Offer(24, () -> new ItemStack(com.makarkondrayenkosalym.zombienapliv.item.ModItems.STEEL_INGOT.get()), "24 плоти → стальной слиток"),
            new Offer(48, () -> new ItemStack(Items.IRON_SWORD), "48 плоти → железный меч"),
            new Offer(64, () -> new ItemStack(Items.CROSSBOW), "64 плоти → арбалет"),
            new Offer(72, () -> new ItemStack(com.makarkondrayenkosalym.zombienapliv.item.ModItems.STEEL_SWORD.get()), "72 плоти → стальной меч"),
            new Offer(96, () -> new ItemStack(com.makarkondrayenkosalym.zombienapliv.item.ModItems.STEEL_INGOT.get(), 4), "96 плоти → 4 стальных слитка"),
            new Offer(20, () -> new ItemStack(Items.ARROW, 16), "20 плоти → 16 стрел"),
            new Offer(56, () -> new ItemStack(Items.SHIELD), "56 плоти → щит"),
            new Offer(80, () -> new ItemStack(Items.IRON_AXE), "80 плоти → железный топор")
    };

    private static final Offer[] TACZ_WEAPON_OFFERS = new Offer[]{
            new Offer(180, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1911", 1), "180 плоти → пистолет M1911"),
            new Offer(190, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "glock_17", 1), "190 плоти → Glock 17"),
            new Offer(210, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p320", 1), "210 плоти → SIG P320"),
            new Offer(290, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "deagle", 1), "290 плоти → Desert Eagle"),
            new Offer(320, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp5a5", 1), "320 плоти → MP5A5"),
            new Offer(390, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak47", 1), "390 плоти → AK-47"),
            new Offer(410, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m4a1", 1), "410 плоти → M4A1"),
            new Offer(450, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aa12", 1), "450 плоти → AA-12")
    };

    private static final Offer[] TACZ_AMMO_OFFERS = new Offer[]{
            new Offer(55, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "9mm", 30), "55 плоти → 30 патронов 9×19 мм"),
            new Offer(60, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "45acp", 30), "60 плоти → 30 патронов .45 ACP"),
            new Offer(75, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50ae", 24), "75 плоти → 24 патрона .50 AE"),
            new Offer(80, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x39", 30), "80 плоти → 30 патронов 7.62×39 мм"),
            new Offer(80, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "556x45", 30), "80 плоти → 30 патронов 5.56×45 мм"),
            new Offer(85, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "12g", 16), "85 плоти → 16 патронов 12-го калибра"),
            new Offer(95, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x54", 24), "95 плоти → 24 патрона 7.62×54 мм"),
            new Offer(90, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "300blk", 30), "90 плоти → 30 патронов .300 BLK")
    };

    public static boolean isTaczAvailable() {
        if (!ModList.get().isLoaded("tacz")) {
            return false;
        }
        Item gun = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "modern_kinetic_gun"));
        Item ammo = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "ammo"));
        return gun != null && gun != Items.AIR && ammo != null && ammo != Items.AIR;
    }

    public static int getOfferCount(int category) {
        return getOffers(category).length;
    }

    public static String getOfferDescription(int category, int index) {
        Offer[] offers = getOffers(category);
        return index >= 0 && index < offers.length ? offers[index].description() : "";
    }

    public static void execute(ServerPlayer player, int category, int offerId) {
        Offer[] offers = getOffers(category);
        if (offerId < 0 || offerId >= offers.length) {
            player.sendSystemMessage(Component.literal("Неизвестный товар."));
            return;
        }
        if (category != CATEGORY_EQUIPMENT && !isTaczAvailable()) {
            player.sendSystemMessage(Component.literal("TACZ не установлен на сервере. Обмен оружия недоступен."));
            return;
        }

        long now = player.serverLevel().getGameTime();
        if (player.getPersistentData().contains("ZombieNaplivTradeTick")
                && now - player.getPersistentData().getLong("ZombieNaplivTradeTick") < 4L) {
            return;
        }
        player.getPersistentData().putLong("ZombieNaplivTradeTick", now);

        Offer offer = offers[offerId];
        Inventory inventory = player.getInventory();
        if (countRottenFlesh(inventory) < offer.cost()) {
            player.sendSystemMessage(Component.literal("Не хватает гнилой плоти. Нужно: " + offer.cost() + "."));
            return;
        }

        ItemStack reward = offer.reward().get();
        if (reward.isEmpty()) {
            player.sendSystemMessage(Component.literal("Предмет TACZ не найден. Проверьте версию TACZ и набор оружия."));
            return;
        }

        removeRottenFlesh(inventory, offer.cost());
        inventory.add(reward);
        if (!reward.isEmpty()) {
            player.drop(reward, false);
        }
        player.sendSystemMessage(Component.literal("Обмен выполнен: " + offer.description() + "."));
    }

    private static ItemStack createTaczStack(String itemPath, String apiClassName,
                                             String setterName, String contentId, int count) {
        if (!ModList.get().isLoaded("tacz")) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", itemPath));
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        try {
            Class<?> api = Class.forName(apiClassName, false, item.getClass().getClassLoader());
            if (!api.isInstance(item)) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = new ItemStack(item);
            Method setter = api.getMethod(setterName, ItemStack.class, ResourceLocation.class);
            setter.invoke(item, stack, new ResourceLocation("tacz", contentId));
            stack.setCount(count);
            return stack;
        } catch (ReflectiveOperationException | LinkageError exception) {
            return ItemStack.EMPTY;
        }
    }

    private static Offer[] getOffers(int category) {
        return switch (category) {
            case CATEGORY_TACZ_WEAPONS -> TACZ_WEAPON_OFFERS;
            case CATEGORY_TACZ_AMMO -> TACZ_AMMO_OFFERS;
            case CATEGORY_EQUIPMENT -> EQUIPMENT_OFFERS;
            default -> new Offer[0];
        };
    }

    private static int countRottenFlesh(Inventory inventory) {
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.ROTTEN_FLESH)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static void removeRottenFlesh(Inventory inventory, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(Items.ROTTEN_FLESH)) {
                continue;
            }

            int removed = Math.min(remaining, stack.getCount());
            stack.shrink(removed);
            remaining -= removed;
            if (stack.isEmpty()) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        inventory.setChanged();
    }

    private SupplyExchange() {
    }
}
