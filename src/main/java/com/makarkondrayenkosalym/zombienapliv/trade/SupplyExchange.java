package com.makarkondrayenkosalym.zombienapliv.trade;

import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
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
import java.util.List;
import java.util.function.Supplier;

public final class SupplyExchange {
    public static final int CATEGORY_EQUIPMENT = 0;
    public static final int CATEGORY_ARMOR = 1;
    public static final int CATEGORY_TACZ_WEAPONS = 2;
    public static final int CATEGORY_TACZ_AMMO = 3;
    public static final int CATEGORY_TACZ_ATTACHMENTS = 4;

    public record Offer(int cost, Supplier<List<ItemStack>> rewards, String description) {
    }

    private static Offer single(int cost, Supplier<ItemStack> reward, String description) {
        return new Offer(cost, () -> List.of(reward.get()), description);
    }

    private static final Offer[] EQUIPMENT_OFFERS = new Offer[]{
            single(20, () -> new ItemStack(ModItems.CLUB.get()), "20 плоти → Дубинка"),
            single(24, () -> new ItemStack(ModItems.STEEL_INGOT.get()), "24 плоти → стальной слиток"),
            single(48, () -> new ItemStack(Items.IRON_SWORD), "48 плоти → железный меч"),
            single(64, () -> new ItemStack(Items.CROSSBOW), "64 плоти → арбалет"),
            single(72, () -> new ItemStack(ModItems.STEEL_SWORD.get()), "72 плоти → стальной меч"),
            single(96, () -> new ItemStack(ModItems.STEEL_INGOT.get(), 4), "96 плоти → 4 стальных слитка"),
            single(20, () -> new ItemStack(Items.ARROW, 16), "20 плоти → 16 стрел"),
            single(56, () -> new ItemStack(Items.SHIELD), "56 плоти → щит"),
            single(80, () -> new ItemStack(Items.IRON_AXE), "80 плоти → железный топор")
    };

    private static final Offer[] ARMOR_OFFERS = new Offer[]{
            new Offer(40, () -> List.of(
                    new ItemStack(Items.LEATHER_HELMET),
                    new ItemStack(Items.LEATHER_CHESTPLATE),
                    new ItemStack(Items.LEATHER_LEGGINGS),
                    new ItemStack(Items.LEATHER_BOOTS)
            ), "40 плоти → полный комплект кожаной брони"),
            new Offer(100, () -> List.of(
                    new ItemStack(Items.CHAINMAIL_HELMET),
                    new ItemStack(Items.CHAINMAIL_CHESTPLATE),
                    new ItemStack(Items.CHAINMAIL_LEGGINGS),
                    new ItemStack(Items.CHAINMAIL_BOOTS)
            ), "100 плоти → полный комплект кольчуги"),
            new Offer(180, () -> List.of(
                    new ItemStack(Items.IRON_HELMET),
                    new ItemStack(Items.IRON_CHESTPLATE),
                    new ItemStack(Items.IRON_LEGGINGS),
                    new ItemStack(Items.IRON_BOOTS)
            ), "180 плоти → полный комплект железной брони"),
            new Offer(440, () -> List.of(
                    new ItemStack(Items.DIAMOND_HELMET),
                    new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS),
                    new ItemStack(Items.DIAMOND_BOOTS)
            ), "440 плоти → полный комплект алмазной брони")
    };

    private static final Offer[] TACZ_WEAPON_OFFERS = new Offer[]{
            single(135, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1911", 1), "135 плоти → пистолет M1911"),
            single(140, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "glock_17", 1), "140 плоти → Glock 17"),
            single(155, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p320", 1), "155 плоти → SIG P320"),
            single(220, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "deagle", 1), "220 плоти → Desert Eagle"),
            single(240, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp5a5", 1), "240 плоти → MP5A5"),
            single(290, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak47", 1), "290 плоти → AKM"),
            single(300, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m4a1", 1), "300 плоти → M4A1"),
            single(330, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aa12", 1), "330 плоти → AA-12"),
            single(220, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m700", 1), "220 плоти → снайперская винтовка M700"),
            single(300, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ai_awp", 1), "300 плоти → снайперская винтовка AWM"),
            single(360, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m107", 1), "360 плоти → крупнокалиберная M107")
    };

    private static final Offer[] TACZ_AMMO_OFFERS = new Offer[]{
            single(35, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "9mm", 30), "35 плоти → 30 патронов 9×19 мм"),
            single(35, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "45acp", 30), "35 плоти → 30 патронов .45 ACP"),
            single(50, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50ae", 24), "50 плоти → 24 патрона .50 AE"),
            single(45, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x39", 30), "45 плоти → 30 патронов 7.62×39 мм"),
            single(45, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "556x45", 30), "45 плоти → 30 патронов 5.56×45 мм"),
            single(45, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "12g", 16), "45 плоти → 16 патронов 12-го калибра"),
            single(55, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x54", 24), "55 плоти → 24 патрона 7.62×54 мм"),
            single(50, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "300blk", 30), "50 плоти → 30 патронов .300 BLK"),
            single(60, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "338", 10), "60 плоти → 10 патронов .338 Lapua"),
            single(55, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "30_06", 20), "55 плоти → 20 патронов .30-06"),
            single(80, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50bmg", 12), "80 плоти → 12 патронов .50 BMG")
    };

    private static final Offer[] TACZ_ATTACHMENT_OFFERS = new Offer[]{
            single(6, () -> createTaczAttachmentStack("sight_sro_dot"), "6 плоти → коллиматор SRO"),
            single(8, () -> createTaczAttachmentStack("scope_acog_ta31"), "8 плоти → прицел ACOG"),
            single(9, () -> createTaczAttachmentStack("scope_pso_1"), "9 плоти → оптический прицел ПСО-1"),
            single(10, () -> createTaczAttachmentStack("scope_standard_8x"), "10 плоти → прицел Scout 8x"),
            single(12, () -> createTaczAttachmentStack("scope_mk5hd"), "12 плоти → дальнобойный Mark 5 HD"),
            single(8, () -> createTaczAttachmentStack("muzzle_silencer_mirage"), "8 плоти → глушитель Mirage"),
            single(10, () -> createTaczAttachmentStack("muzzle_silencer_socom_rc1"), "10 плоти → глушитель SOCOM RC1"),
            single(10, () -> createTaczAttachmentStack("muzzle_silencer_phantom_s1"), "10 плоти → глушитель Phantom S1"),
            single(6, () -> createTaczAttachmentStack("light_extended_mag_1"), "6 плоти → увеличенный лёгкий магазин"),
            single(7, () -> createTaczAttachmentStack("extended_mag_1"), "7 плоти → увеличенный тяжёлый магазин"),
            single(8, () -> createTaczAttachmentStack("sniper_extended_mag_1"), "8 плоти → увеличенный снайперский магазин")
    };

    public static boolean isTaczAvailable() {
        if (!ModList.get().isLoaded("tacz")) {
            return false;
        }
        Item gun = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "modern_kinetic_gun"));
        Item ammo = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "ammo"));
        Item attachment = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "attachment"));
        return gun != null && gun != Items.AIR
                && ammo != null && ammo != Items.AIR
                && attachment != null && attachment != Items.AIR;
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
        boolean taczCategory = category == CATEGORY_TACZ_WEAPONS
                || category == CATEGORY_TACZ_AMMO || category == CATEGORY_TACZ_ATTACHMENTS;
        if (taczCategory && !isTaczAvailable()) {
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

        List<ItemStack> rewards = offer.rewards().get();
        if (rewards.isEmpty() || rewards.stream().anyMatch(ItemStack::isEmpty)) {
            player.sendSystemMessage(Component.literal("Награда не найдена. Проверьте установленные моды и наборы предметов."));
            return;
        }

        removeRottenFlesh(inventory, offer.cost());
        for (ItemStack reward : rewards) {
            inventory.add(reward);
            if (!reward.isEmpty()) {
                player.drop(reward, false);
            }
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

    private static ItemStack createTaczAttachmentStack(String attachmentId) {
        if (!isTaczAvailable()) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("tacz", "attachment"));
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        try {
            Class<?> api = Class.forName("com.tacz.guns.api.item.IAttachment", false, item.getClass().getClassLoader());
            if (!api.isInstance(item)) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = new ItemStack(item);
            Method setter = api.getMethod("setAttachmentId", ItemStack.class, ResourceLocation.class);
            setter.invoke(item, stack, new ResourceLocation("tacz", attachmentId));
            return stack;
        } catch (ReflectiveOperationException | LinkageError exception) {
            return ItemStack.EMPTY;
        }
    }

    private static Offer[] getOffers(int category) {
        return switch (category) {
            case CATEGORY_ARMOR -> ARMOR_OFFERS;
            case CATEGORY_TACZ_WEAPONS -> TACZ_WEAPON_OFFERS;
            case CATEGORY_TACZ_AMMO -> TACZ_AMMO_OFFERS;
            case CATEGORY_TACZ_ATTACHMENTS -> TACZ_ATTACHMENT_OFFERS;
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
