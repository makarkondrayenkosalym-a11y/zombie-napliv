package com.makarkondrayenkosalym.zombienapliv.item;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ZombieNapliv.MOD_ID);

    public static final RegistryObject<Item> STEEL_INGOT =
            ITEMS.register("steel_ingot", () -> new Item(new Item.Properties()));

    private static final Tier STEEL_TIER = new Tier() {
        @Override public int getUses() { return 600; }
        @Override public float getSpeed() { return 7.5F; }
        @Override public float getAttackDamageBonus() { return 2.5F; }
        @Override public int getLevel() { return 2; }
        @Override public int getEnchantmentValue() { return 15; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(STEEL_INGOT.get()); }
    };

    public static final RegistryObject<Item> STEEL_SWORD =
            ITEMS.register("steel_sword", () -> new SwordItem(STEEL_TIER, 3, -2.4F, new Item.Properties()));

    // A deliberately weak wooden sword with a separate wide-area sweep handler.
    public static final RegistryObject<Item> CLUB =
            ITEMS.register("club", () -> new SwordItem(Tiers.WOOD, 1, -2.4F, new Item.Properties()));

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(STEEL_INGOT);
        } else if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(STEEL_SWORD);
            event.accept(CLUB);
        }
    }

    private ModItems() {
    }
}
