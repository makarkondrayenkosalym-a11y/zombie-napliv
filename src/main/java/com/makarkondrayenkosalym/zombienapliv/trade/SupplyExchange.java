package com.makarkondrayenkosalym.zombienapliv.trade;

import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import com.makarkondrayenkosalym.zombienapliv.logic.CoinEconomy;
import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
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
    public static final int CATEGORY_FOOD = 5;
    public static final int CATEGORY_TACZ_HEAVY = 6;

    public record Offer(int cost, Supplier<List<ItemStack>> rewards, String description) {
    }

    private static Offer single(int cost, Supplier<ItemStack> reward, String description) {
        return new Offer(cost, () -> List.of(reward.get()), description);
    }

    private static final Offer[] EQUIPMENT_OFFERS = new Offer[]{
            single(35, () -> new ItemStack(ModItems.CLUB.get()), "35 коинов → Дубинка"),
            single(55, () -> new ItemStack(ModItems.STEEL_INGOT.get()), "55 коинов → стальной слиток"),
            single(90, () -> new ItemStack(Items.IRON_SWORD), "90 коинов → железный меч"),
            single(110, () -> new ItemStack(Items.CROSSBOW), "110 коинов → арбалет"),
            single(150, () -> new ItemStack(ModItems.STEEL_SWORD.get()), "150 коинов → стальной меч"),
            single(180, () -> new ItemStack(ModItems.STEEL_INGOT.get(), 4), "180 коинов → 4 стальных слитка"),
            single(25, () -> new ItemStack(Items.ARROW, 16), "25 коинов → 16 стрел"),
            single(80, () -> new ItemStack(Items.SHIELD), "80 коинов → щит"),
            single(100, () -> new ItemStack(Items.IRON_AXE), "100 коинов → железный топор")
    };

    private static final Offer[] ARMOR_OFFERS = new Offer[]{
            new Offer(180, () -> List.of(
                    new ItemStack(Items.LEATHER_HELMET),
                    new ItemStack(Items.LEATHER_CHESTPLATE),
                    new ItemStack(Items.LEATHER_LEGGINGS),
                    new ItemStack(Items.LEATHER_BOOTS)
            ), "180 коинов → полный комплект кожаной брони"),
            new Offer(360, () -> List.of(
                    new ItemStack(Items.CHAINMAIL_HELMET),
                    new ItemStack(Items.CHAINMAIL_CHESTPLATE),
                    new ItemStack(Items.CHAINMAIL_LEGGINGS),
                    new ItemStack(Items.CHAINMAIL_BOOTS)
            ), "360 коинов → полный комплект кольчуги"),
            new Offer(650, () -> List.of(
                    new ItemStack(Items.IRON_HELMET),
                    new ItemStack(Items.IRON_CHESTPLATE),
                    new ItemStack(Items.IRON_LEGGINGS),
                    new ItemStack(Items.IRON_BOOTS)
            ), "650 коинов → полный комплект железной брони"),
            new Offer(1200, () -> List.of(
                    new ItemStack(Items.DIAMOND_HELMET),
                    new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS),
                    new ItemStack(Items.DIAMOND_BOOTS)
            ), "1200 коинов → полный комплект алмазной брони")
    };

    private static final Offer[] FOOD_OFFERS = new Offer[]{
            single(35, () -> new ItemStack(Items.BREAD, 8), "35 коинов → 8 буханок хлеба"),
            single(80, () -> new ItemStack(Items.COOKED_BEEF, 8), "80 коинов → 8 стейков"),
            single(70, () -> new ItemStack(Items.COOKED_CHICKEN, 10), "70 коинов → 10 жареных куриц"),
            single(65, () -> new ItemStack(Items.COOKED_PORKCHOP, 8), "65 коинов → 8 жареных свиных отбивных"),
            single(55, () -> new ItemStack(Items.BAKED_POTATO, 12), "55 коинов → 12 печёных картофелин"),
            single(35, () -> new ItemStack(Items.CARROT, 16), "35 коинов → 16 морковок"),
            single(75, () -> new ItemStack(Items.COOKED_SALMON, 8), "75 коинов → 8 жареных лососей"),
            single(85, () -> new ItemStack(Items.PUMPKIN_PIE, 5), "85 коинов → 5 тыквенных пирогов"),
            single(95, () -> new ItemStack(Items.GOLDEN_CARROT, 5), "95 коинов → 5 золотых морковок"),
            single(30, () -> new ItemStack(Items.HONEY_BOTTLE, 4), "30 коинов → 4 бутылочки мёда"),
            single(40, () -> new ItemStack(Items.MUSHROOM_STEW), "40 коинов → грибной суп"),
            single(150, () -> new ItemStack(Items.GOLDEN_APPLE, 1), "150 коинов → золотое яблоко")
    };

    private static final Offer[] TACZ_WEAPON_OFFERS = new Offer[]{
            single(300, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1911", 1), "300 коинов → пистолет M1911"),
            single(330, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "glock_17", 1), "330 коинов → Glock 17"),
            single(360, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p320", 1), "360 коинов → SIG P320"),
            single(480, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "deagle", 1), "480 коинов → Desert Eagle"),
            single(550, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp5a5", 1), "550 коинов → MP5A5"),
            single(620, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak47", 1), "620 коинов → AKM"),
            single(650, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m4a1", 1), "650 коинов → M4A1"),
            single(700, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aa12", 1), "700 коинов → AA-12"),
            single(500, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m700", 1), "500 коинов → снайперская винтовка M700"),
            single(750, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ai_awp", 1), "750 коинов → снайперская винтовка AWM"),
            single(950, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m107", 1), "950 коинов → крупнокалиберная M107"),
            single(670, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mk18", 1), "670 коинов → карабин MK18"),
            single(1250, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m249", 1), "1250 коинов → пулемёт M249"),
            single(620, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p90", 1), "620 коинов → PDW P90"),
            single(450, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m870", 1), "450 коинов → дробовик M870"),
            single(760, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "spas_12", 1), "760 коинов → дробовик SPAS-12"),
            single(780, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "svd", 1), "780 коинов → снайперская винтовка СВД"),
            single(1200, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mrad", 1), "1200 коинов → снайперская винтовка MRAD"),
            single(1400, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m95", 1), "1400 коинов → крупнокалиберная M95"),
            single(720, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak12", 1), "720 коинов → автомат АК-12"),
            single(850, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "fn_fal", 1), "850 коинов → FN FAL"),
            single(640, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp7a1", 1), "640 коинов → HK MP7A1"),
            single(900, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "scar_h", 1), "900 коинов → SCAR-H"),
            single(670, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "vector45", 1), "670 коинов → KRISS Vector .45"),
            single(410, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "uzi", 1), "410 коинов → UZI"),
            single(430, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "tec_9", 1), "430 коинов → TEC-9"),
            single(790, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aug", 1), "790 коинов → AUG"),
            single(820, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mcx_spear_lt", 1), "820 коинов → MCX Spear"),
            single(930, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hcar", 1), "930 коинов → HCAR")
    };

    private static final Offer[] TACZ_AMMO_OFFERS = new Offer[]{
            single(100, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "9mm", 30), "100 коинов → 30 патронов 9×19 мм"),
            single(100, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "45acp", 30), "100 коинов → 30 патронов .45 ACP"),
            single(120, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50ae", 24), "120 коинов → 24 патрона .50 AE"),
            single(110, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x39", 30), "110 коинов → 30 патронов 7.62×39 мм"),
            single(110, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "556x45", 30), "110 коинов → 30 патронов 5.56×45 мм"),
            single(110, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "12g", 16), "110 коинов → 16 патронов 12-го калибра"),
            single(140, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x54", 24), "140 коинов → 24 патрона 7.62×54 мм"),
            single(130, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "300blk", 30), "130 коинов → 30 патронов .300 BLK"),
            single(145, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "338", 10), "145 коинов → 10 патронов .338 Lapua"),
            single(140, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "30_06", 20), "140 коинов → 20 патронов .30-06"),
            single(180, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50bmg", 12), "180 коинов → 12 патронов .50 BMG"),
            single(125, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "545x39", 30), "125 коинов → 30 патронов 5.45×39 мм"),
            single(160, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "57x28", 30), "160 коинов → 30 патронов 5.7×28 мм"),
            single(170, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "46x30", 30), "170 коинов → 30 патронов 4.6×30 мм"),
            single(150, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "308", 30), "150 коинов → 30 патронов .308 Winchester"),
            single(300, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "40mm", 4), "300 коинов → 4 гранаты 40 мм"),
            single(450, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "rpg_rocket", 3), "450 коинов → 3 ракеты для РПГ-7")
    };

    private static final Offer[] TACZ_HEAVY_OFFERS = new Offer[]{
            single(2200, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "minigun", 1), "2200 коинов → миниган M134"),
            single(1250, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m249", 1), "1250 коинов → пулемёт M249"),
            single(1500, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "pkm", 1), "1500 коинов → пулемёт ПКМ"),
            single(1050, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "rpk", 1), "1050 коинов → ручной пулемёт РПК"),
            single(1300, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "fn_evolys", 1), "1300 коинов → пулемёт FN Evolys"),
            single(1650, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "rpg7", 1), "1650 коинов → РПГ-7"),
            single(1150, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m320", 1), "1150 коинов → гранатомёт M320")
    };

    private static final Offer[] TACZ_ATTACHMENT_OFFERS = new Offer[]{
            single(25, () -> createTaczAttachmentStack("sight_sro_dot"), "25 коинов → коллиматор SRO"),
            single(30, () -> createTaczAttachmentStack("scope_acog_ta31"), "30 коинов → прицел ACOG"),
            single(32, () -> createTaczAttachmentStack("scope_pso_1"), "32 коинов → оптический прицел ПСО-1"),
            single(35, () -> createTaczAttachmentStack("scope_standard_8x"), "35 коинов → прицел Scout 8x"),
            single(40, () -> createTaczAttachmentStack("scope_mk5hd"), "40 коинов → дальнобойный Mark 5 HD"),
            single(30, () -> createTaczAttachmentStack("muzzle_silencer_mirage"), "30 коинов → глушитель Mirage"),
            single(35, () -> createTaczAttachmentStack("muzzle_silencer_socom_rc1"), "35 коинов → глушитель SOCOM RC1"),
            single(35, () -> createTaczAttachmentStack("muzzle_silencer_phantom_s1"), "35 коинов → глушитель Phantom S1"),
            single(25, () -> createTaczAttachmentStack("light_extended_mag_1"), "25 коинов → увеличенный лёгкий магазин"),
            single(28, () -> createTaczAttachmentStack("extended_mag_1"), "28 коинов → увеличенный тяжёлый магазин"),
            single(32, () -> createTaczAttachmentStack("sniper_extended_mag_1"), "32 коинов → увеличенный снайперский магазин")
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
        boolean taczCategory = isTaczCategory(category);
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
        if (CoinEconomy.getBalance(player) < offer.cost()) {
            player.sendSystemMessage(Component.literal("Не хватает коинов. Нужно: " + offer.cost() + "."));
            return;
        }

        List<ItemStack> rewards = offer.rewards().get();
        if (rewards.isEmpty() || rewards.stream().anyMatch(ItemStack::isEmpty)) {
            player.sendSystemMessage(Component.literal("Награда не найдена. Проверьте установленные моды и наборы предметов."));
            return;
        }

        if (!CoinEconomy.trySpend(player, offer.cost())) {
            player.sendSystemMessage(Component.literal("Не хватает коинов. Нужно: " + offer.cost() + "."));
            return;
        }
        for (ItemStack reward : rewards) {
            ItemStack remaining = reward.copy();
            player.getInventory().add(remaining);
            if (!remaining.isEmpty()) {
                player.drop(remaining, false);
            }
        }
        player.getInventory().setChanged();
        HordeNetwork.syncCoins(player);
        player.sendSystemMessage(Component.literal("Покупка выполнена: " + offer.description() + "."));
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

    public static boolean isTaczCategory(int category) {
        return category == CATEGORY_TACZ_WEAPONS
                || category == CATEGORY_TACZ_AMMO
                || category == CATEGORY_TACZ_ATTACHMENTS
                || category == CATEGORY_TACZ_HEAVY;
    }

    private static Offer[] getOffers(int category) {
        return switch (category) {
            case CATEGORY_ARMOR -> ARMOR_OFFERS;
            case CATEGORY_FOOD -> FOOD_OFFERS;
            case CATEGORY_TACZ_WEAPONS -> TACZ_WEAPON_OFFERS;
            case CATEGORY_TACZ_AMMO -> TACZ_AMMO_OFFERS;
            case CATEGORY_TACZ_ATTACHMENTS -> TACZ_ATTACHMENT_OFFERS;
            case CATEGORY_TACZ_HEAVY -> TACZ_HEAVY_OFFERS;
            case CATEGORY_EQUIPMENT -> EQUIPMENT_OFFERS;
            default -> new Offer[0];
        };
    }

    private SupplyExchange() {
    }
}
