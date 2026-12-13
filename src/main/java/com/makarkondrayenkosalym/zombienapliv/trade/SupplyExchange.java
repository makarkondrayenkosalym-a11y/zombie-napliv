package com.makarkondrayenkosalym.zombienapliv.trade;

import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import com.makarkondrayenkosalym.zombienapliv.logic.CoinEconomy;
import com.makarkondrayenkosalym.zombienapliv.logic.AchievementHandler;
import com.makarkondrayenkosalym.zombienapliv.logic.SurvivorPerks;
import com.makarkondrayenkosalym.zombienapliv.data.HordeSavedData;
import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.Enchantments;
import java.util.UUID;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Supplier;

public final class SupplyExchange {
    public static final int CATEGORY_EQUIPMENT = 0;
    public static final int CATEGORY_ARMOR = 1;
    public static final int CATEGORY_FOOD = 2;
    public static final int CATEGORY_PISTOLS = 3;
    public static final int CATEGORY_SMGS = 4;
    public static final int CATEGORY_RIFLES = 5;
    public static final int CATEGORY_SHOTGUNS = 6;
    public static final int CATEGORY_SNIPERS = 7;
    public static final int CATEGORY_LMGS = 8;
    public static final int CATEGORY_HEAVY = 9;
    public static final int CATEGORY_TACZ_AMMO = 10;
    public static final int CATEGORY_TACZ_ATTACHMENTS = 11;
    public static final int CATEGORY_PERKS = 12;

    public record Offer(int cost, Supplier<List<ItemStack>> rewards, String description, int unlockWave) {
        public Offer(int cost, Supplier<List<ItemStack>> rewards, String description) {
            this(cost, rewards, description, 0);
        }
    }

    private static Offer single(int cost, Supplier<ItemStack> reward, String description) {
        return new Offer(cost, () -> List.of(reward.get()), description);
    }

    private static final Offer[] EQUIPMENT_OFFERS = new Offer[]{
            single(20, () -> new ItemStack(ModItems.CLUB.get()), "20 коинов → Дубинка"),
            single(45, () -> new ItemStack(ModItems.STEEL_INGOT.get()), "45 коинов → стальной слиток"),
            single(90, () -> new ItemStack(Items.IRON_SWORD), "90 коинов → железный меч"),
            single(110, () -> new ItemStack(Items.CROSSBOW), "110 коинов → арбалет"),
            single(150, () -> new ItemStack(ModItems.STEEL_SWORD.get()), "150 коинов → стальной меч"),
            single(180, () -> new ItemStack(ModItems.STEEL_INGOT.get(), 4), "180 коинов → 4 стальных слитка"),
            single(25, () -> new ItemStack(Items.ARROW, 16), "25 коинов → 16 стрел"),
            single(80, () -> new ItemStack(Items.SHIELD), "80 коинов → щит"),
            single(100, () -> new ItemStack(Items.IRON_AXE), "100 коинов → железный топор"),
            single(350, () -> new ItemStack(ModItems.RIOT_SHIELD.get()), "350 коинов → усиленный щит бойца"),
            single(850, () -> new ItemStack(ModItems.CHAINSAW.get()), "850 коинов → бензопила (держи ПКМ, чтобы включить цепь)"),
            single(75, () -> new ItemStack(ModItems.FIELD_MEDKIT.get()), "75 коинов → полевая аптечка"),
            new Offer(250, () -> List.of(new ItemStack(ModItems.SCOUT_GOGGLES.get())),
                    "250 коинов → очки разведчика (подсветка всех враждебных мобов в радиусе 48 блоков на 10 секунд; перезарядка 30 секунд)", 5),
            single(100, () -> new ItemStack(ModItems.BASEBALL_BAT.get()), "100 коинов → бейсбольная бита (отбрасывает заражённых)"),
            single(200, () -> new ItemStack(ModItems.MACHETE.get()), "200 коинов → мачете (тонкий быстрый клинок)"),
            new Offer(950, () -> List.of(new ItemStack(ModItems.SLEDGEHAMMER.get())),
                    "950 коинов → кувалда (ударная волна по толпе без разрушения блоков)", 25),
            new Offer(900, () -> List.of(new ItemStack(ModItems.PHOENIX_MEDKIT.get())),
                    "900 коинов → аптечка «Феникс» (полное лечение и временная защита)", 35),
            new Offer(650, () -> List.of(new ItemStack(Items.IRON_BARS, 32)),
                    "650 коинов → 32 железные решётки для оборонительных заграждений", 10),
            new Offer(1500, () -> List.of(new ItemStack(Items.IRON_BLOCK, 8)),
                    "1500 коинов → 8 железных блоков для укрепления стен", 20),
            new Offer(1100, () -> List.of(new ItemStack(Items.IRON_DOOR, 4)),
                    "1100 коинов → 4 железные двери для укреплённых проходов", 20)
    };

    private static final Offer[] ARMOR_OFFERS = new Offer[]{
            new Offer(220, () -> List.of(
                    new ItemStack(Items.LEATHER_HELMET),
                    new ItemStack(Items.LEATHER_CHESTPLATE),
                    new ItemStack(Items.LEATHER_LEGGINGS),
                    new ItemStack(Items.LEATHER_BOOTS)
            ), "220 коинов → полный комплект кожаной брони"),
            new Offer(480, () -> List.of(
                    new ItemStack(Items.CHAINMAIL_HELMET),
                    new ItemStack(Items.CHAINMAIL_CHESTPLATE),
                    new ItemStack(Items.CHAINMAIL_LEGGINGS),
                    new ItemStack(Items.CHAINMAIL_BOOTS)
            ), "480 коинов → полный комплект кольчуги"),
            new Offer(900, () -> List.of(
                    new ItemStack(Items.IRON_HELMET),
                    new ItemStack(Items.IRON_CHESTPLATE),
                    new ItemStack(Items.IRON_LEGGINGS),
                    new ItemStack(Items.IRON_BOOTS)
            ), "900 коинов → полный комплект железной брони"),
            new Offer(2200, () -> List.of(
                    new ItemStack(Items.DIAMOND_HELMET),
                    new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.DIAMOND_LEGGINGS),
                    new ItemStack(Items.DIAMOND_BOOTS)
            ), "2200 коинов → полный комплект алмазной брони"),
            new Offer(18_000, SupplyExchange::createTitanArmor,
                    "18 000 коинов → комплект «Титан»: незерит, Защита IV, усиленная броня и прочность (доступно при уровне орды 50)", 50)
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

    private static final Offer[] TACZ_PISTOL_OFFERS = new Offer[]{
            single(220, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1911", 1), "220 коинов → M1911 (пистолет)"),
            single(240, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "glock_17", 1), "240 коинов → Glock 17 (пистолет)"),
            single(260, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p320", 1), "260 коинов → SIG P320 (пистолет)"),
            single(360, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "deagle", 1), "360 коинов → Desert Eagle (тяжёлый пистолет)"),
            single(280, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m9a4", 1), "280 коинов → Beretta M9A4 (пистолет)"),
            single(330, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "b93r", 1), "330 коинов → Beretta B93R (пистолет)"),
            single(310, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "cz75", 1), "310 коинов → CZ-75 (пистолет)"),
            single(390, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mk23", 1), "390 коинов → HK MK23 (пистолет)"),
            single(400, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "rhino357", 1), "400 коинов → Rhino .357 (револьвер)"),
            single(450, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "taurus500", 1), "450 коинов → Taurus 500 (револьвер)"),
            single(380, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "taurus943", 1), "380 коинов → Taurus 943 (револьвер)")
    };

    private static final Offer[] TACZ_SMG_OFFERS = new Offer[]{
            single(430, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "uzi", 1), "430 коинов → UZI (пистолет-пулемёт)"),
            single(450, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "tec_9", 1), "450 коинов → TEC-9 (пистолет-пулемёт)"),
            single(520, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp5a5", 1), "520 коинов → MP5A5 (пистолет-пулемёт)"),
            single(580, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "p90", 1), "580 коинов → P90 (пистолет-пулемёт)"),
            single(620, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk_mp7a1", 1), "620 коинов → HK MP7A1 (пистолет-пулемёт)"),
            single(660, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "vector45", 1), "660 коинов → KRISS Vector .45 (пистолет-пулемёт)"),
            single(570, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ump45", 1), "570 коинов → UMP-45 (пистолет-пулемёт)"),
    };

    private static final Offer[] TACZ_RIFLE_OFFERS = new Offer[]{
            single(520, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak47", 1), "520 коинов → AK-47 (штурмовая винтовка)"),
            single(560, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m4a1", 1), "560 коинов → M4A1 (штурмовая винтовка)"),
            single(610, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mk18", 1), "610 коинов → MK18 (штурмовая винтовка)"),
            single(650, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ak12", 1), "650 коинов → АК-12 (штурмовая винтовка)"),
            single(720, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "fn_fal", 1), "720 коинов → FN FAL (боевая винтовка)"),
            single(760, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aug", 1), "760 коинов → AUG (штурмовая винтовка)"),
            single(820, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "scar_l", 1), "820 коинов → SCAR-L (штурмовая винтовка)"),
            single(900, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "scar_h", 1), "900 коинов → SCAR-H (боевая винтовка)"),
            single(800, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "g36k", 1), "800 коинов → G36K (штурмовая винтовка)"),
            single(870, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hk416d", 1), "870 коинов → HK416D (штурмовая винтовка)"),
            single(850, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mcx_spear_lt", 1), "850 коинов → MCX Spear (штурмовая винтовка)"),
            single(930, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "hcar", 1), "930 коинов → HCAR (боевая винтовка)"),
            single(720, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "qbz_95", 1), "720 коинов → QBZ-95 (штурмовая винтовка)"),
            single(890, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "qbz_191", 1), "890 коинов → QBZ-191 (штурмовая винтовка)"),
            single(600, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "sks_tactical", 1), "600 коинов → SKS Tactical (карабин)")
    };

    private static final Offer[] TACZ_SHOTGUN_OFFERS = new Offer[]{
            single(600, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m870", 1), "600 коинов → дробовик M870"),
            single(680, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "spas_12", 1), "680 коинов → дробовик SPAS-12"),
            single(720, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "aa12", 1), "720 коинов → AA-12 (автоматический дробовик)"),
            single(590, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1014", 1), "590 коинов → M1014 (дробовик)"),
            single(480, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "db_short", 1), "480 коинов → короткая двустволка (дробовик)"),
            single(510, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "db_long", 1), "510 коинов → длинная двустволка (дробовик)"),
            single(560, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m1897", 1), "560 коинов → Winchester M1897 (дробовик)")
    };

    private static final Offer[] TACZ_SNIPER_OFFERS = new Offer[]{
            single(680, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m700", 1), "680 коинов → M700 (снайперская винтовка)"),
            single(850, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "ai_awp", 1), "850 коинов → AWM (снайперская винтовка)"),
            single(920, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "svd", 1), "920 коинов → СВД (снайперская винтовка)"),
            single(1150, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m107", 1), "1150 коинов → M107 (крупнокалиберная снайперская винтовка)"),
            single(1280, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mrad", 1), "1280 коинов → MRAD (снайперская винтовка)"),
            single(1450, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m95", 1), "1450 коинов → M95 (снайперская винтовка)"),
            single(760, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "kar98", 1), "760 коинов → Kar98 (снайперская винтовка)"),
            single(800, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "springfield1873", 1), "800 коинов → Springfield 1873 (снайперская винтовка)"),
            single(930, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "mk14", 1), "930 коинов → Mk14 EBR (снайперская винтовка)"),
            single(880, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "spr15hb", 1), "880 коинов → SPR-15HB (снайперская винтовка)")
    };

    private static final Offer[] TACZ_LMG_OFFERS = new Offer[]{
            single(1850, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m249", 1), "1850 коинов → пулемёт M249"),
            single(2200, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "rpk", 1), "2200 коинов → РПК"),
            single(2600, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "pkm", 1), "2600 коинов → ПКМ"),
            single(2400, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "fn_evolys", 1), "2400 коинов → FN Evolys")
    };

    private static final Offer[] TACZ_AMMO_OFFERS = new Offer[]{
            single(80, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "9mm", 30), "80 коинов → 30 патронов 9×19 мм"),
            single(80, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "45acp", 30), "80 коинов → 30 патронов .45 ACP"),
            single(100, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50ae", 24), "100 коинов → 24 патрона .50 AE"),
            single(95, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x39", 30), "95 коинов → 30 патронов 7.62×39 мм"),
            single(95, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "556x45", 30), "95 коинов → 30 патронов 5.56×45 мм"),
            single(90, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "12g", 16), "90 коинов → 16 патронов 12-го калибра"),
            single(120, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "762x54", 24), "120 коинов → 24 патрона 7.62×54 мм"),
            single(110, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "300blk", 30), "110 коинов → 30 патронов .300 BLK"),
            single(130, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "338", 10), "130 коинов → 10 патронов .338 Lapua"),
            single(120, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "30_06", 20), "120 коинов → 20 патронов .30-06"),
            single(160, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "50bmg", 12), "160 коинов → 12 патронов .50 BMG"),
            single(105, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "545x39", 30), "105 коинов → 30 патронов 5.45×39 мм"),
            single(140, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "57x28", 30), "140 коинов → 30 патронов 5.7×28 мм"),
            single(145, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "46x30", 30), "145 коинов → 30 патронов 4.6×30 мм"),
            single(130, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "308", 30), "130 коинов → 30 патронов .308 Winchester"),
            single(280, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "40mm", 4), "280 коинов → 4 гранаты 40 мм"),
            single(400, () -> createTaczStack("ammo", "com.tacz.guns.api.item.IAmmo", "setAmmoId", "rpg_rocket", 3), "400 коинов → 3 ракеты для РПГ-7")
    };

    private static final Offer[] TACZ_HEAVY_OFFERS = new Offer[]{
            new Offer(5000, () -> List.of(createTaczStack("modern_kinetic_gun",
                    "com.tacz.guns.api.item.IGun", "setGunId", "minigun", 1)),
                    "5000 коинов → миниган M134 (разблокируется на 50-м уровне орды)", 50),
            single(2500, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "rpg7", 1), "2500 коинов → РПГ-7"),
            single(1900, () -> createTaczStack("modern_kinetic_gun", "com.tacz.guns.api.item.IGun", "setGunId", "m320", 1), "1900 коинов → гранатомёт M320")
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
        return category == CATEGORY_PERKS ? SurvivorPerks.getPerkCount() : getOffers(category).length;
    }

    public static String getOfferDescription(int category, int index) {
        if (category == CATEGORY_PERKS) return SurvivorPerks.getPerkDescription(index);
        Offer[] offers = getOffers(category);
        if (index < 0 || index >= offers.length) return "";
        Offer offer = offers[index];
        return offer.unlockWave() > 0 && !offer.description().contains("от уровня орды")
                ? offer.description() + " (доступно при уровне орды " + offer.unlockWave() + ")"
                : offer.description();
    }

    public static void execute(ServerPlayer player, int category, int offerId) {
        if (category == CATEGORY_PERKS) {
            if (offerId < 0 || offerId >= SurvivorPerks.getPerkCount()) {
                player.sendSystemMessage(Component.literal("Неизвестное улучшение."));
                return;
            }
            long now = player.serverLevel().getGameTime();
            if (player.getPersistentData().contains("ZombieNaplivTradeTick")
                    && now - player.getPersistentData().getLong("ZombieNaplivTradeTick") < 4L) return;
            player.getPersistentData().putLong("ZombieNaplivTradeTick", now);
            if (SurvivorPerks.purchase(player, offerId)) {
                HordeNetwork.syncCoins(player);
                AchievementHandler.awardPurchase(player);
            }
            return;
        }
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
        HordeSavedData hordeData = HordeSavedData.get(player.serverLevel().getServer().overworld());
        int currentUnlockLevel = hordeData.getEffectiveUnlockLevel();
        if (currentUnlockLevel < offer.unlockWave()) {
            player.sendSystemMessage(Component.literal("Этот комплект доступен при уровне орды "
                    + offer.unlockWave() + ". Текущий уровень разблокировки: " + currentUnlockLevel
                    + " (" + hordeData.getEffectiveUnlockSource() + ")."));
            return;
        }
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
        AchievementHandler.awardPurchase(player);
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
        return category == CATEGORY_PISTOLS || category == CATEGORY_SMGS
                || category == CATEGORY_RIFLES || category == CATEGORY_SHOTGUNS
                || category == CATEGORY_SNIPERS || category == CATEGORY_LMGS
                || category == CATEGORY_HEAVY || category == CATEGORY_TACZ_AMMO
                || category == CATEGORY_TACZ_ATTACHMENTS;
    }

    private static List<ItemStack> createTitanArmor() {
        return List.of(
                titanPiece(Items.NETHERITE_HELMET, EquipmentSlot.HEAD,
                        "Шлем «Титан»", "d34b01d1-80dc-4c12-9df5-8e1671b23b01"),
                titanPiece(Items.NETHERITE_CHESTPLATE, EquipmentSlot.CHEST,
                        "Кираса «Титан»", "d34b01d1-80dc-4c12-9df5-8e1671b23b02"),
                titanPiece(Items.NETHERITE_LEGGINGS, EquipmentSlot.LEGS,
                        "Поножи «Титан»", "d34b01d1-80dc-4c12-9df5-8e1671b23b03"),
                titanPiece(Items.NETHERITE_BOOTS, EquipmentSlot.FEET,
                        "Сапоги «Титан»", "d34b01d1-80dc-4c12-9df5-8e1671b23b04")
        );
    }

    private static ItemStack titanPiece(Item item, EquipmentSlot slot, String name, String uuidSuffix) {
        ItemStack stack = new ItemStack(item);
        stack.setHoverName(Component.literal(name));
        UUID armorId = UUID.fromString(uuidSuffix);
        UUID toughnessId = UUID.nameUUIDFromBytes((uuidSuffix + "-toughness").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        stack.addAttributeModifier(Attributes.ARMOR,
                new AttributeModifier(armorId, "Zombie Napliv Titan Armor", 2.0D,
                        AttributeModifier.Operation.ADDITION), slot);
        stack.addAttributeModifier(Attributes.ARMOR_TOUGHNESS,
                new AttributeModifier(toughnessId, "Zombie Napliv Titan Toughness", 1.0D,
                        AttributeModifier.Operation.ADDITION), slot);
        stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }

    private static Offer[] getOffers(int category) {
        return switch (category) {
            case CATEGORY_ARMOR -> ARMOR_OFFERS;
            case CATEGORY_FOOD -> FOOD_OFFERS;
            case CATEGORY_PISTOLS -> TACZ_PISTOL_OFFERS;
            case CATEGORY_SMGS -> TACZ_SMG_OFFERS;
            case CATEGORY_RIFLES -> TACZ_RIFLE_OFFERS;
            case CATEGORY_SHOTGUNS -> TACZ_SHOTGUN_OFFERS;
            case CATEGORY_SNIPERS -> TACZ_SNIPER_OFFERS;
            case CATEGORY_LMGS -> TACZ_LMG_OFFERS;
            case CATEGORY_HEAVY -> TACZ_HEAVY_OFFERS;
            case CATEGORY_TACZ_AMMO -> TACZ_AMMO_OFFERS;
            case CATEGORY_TACZ_ATTACHMENTS -> TACZ_ATTACHMENT_OFFERS;
            case CATEGORY_EQUIPMENT -> EQUIPMENT_OFFERS;
            default -> new Offer[0];
        };
    }

    private SupplyExchange() {
    }
}
