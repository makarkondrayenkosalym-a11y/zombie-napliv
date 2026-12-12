package com.makarkondrayenkosalym.zombienapliv.trade;

import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public final class SupplyExchange {
    public record Offer(int cost, Supplier<ItemStack> reward, String description) {
    }

    private static final Offer[] OFFERS = new Offer[]{
            new Offer(24, () -> new ItemStack(ModItems.STEEL_INGOT.get()), "24 плоти → стальной слиток"),
            new Offer(48, () -> new ItemStack(Items.IRON_SWORD), "48 плоти → железный меч"),
            new Offer(64, () -> new ItemStack(Items.CROSSBOW), "64 плоти → арбалет"),
            new Offer(72, () -> new ItemStack(ModItems.STEEL_SWORD.get()), "72 плоти → стальной меч"),
            new Offer(96, () -> new ItemStack(ModItems.STEEL_INGOT.get(), 4), "96 плоти → 4 стальных слитка"),
            new Offer(20, () -> new ItemStack(Items.ARROW, 16), "20 плоти → 16 стрел"),
            new Offer(56, () -> new ItemStack(Items.SHIELD), "56 плоти → щит"),
            new Offer(80, () -> new ItemStack(Items.IRON_AXE), "80 плоти → железный топор")
    };

    public static int getOfferCount() {
        return OFFERS.length;
    }

    public static String getOfferDescription(int index) {
        return index >= 0 && index < OFFERS.length ? OFFERS[index].description() : "";
    }

    public static void execute(ServerPlayer player, int offerId) {
        if (offerId < 0 || offerId >= OFFERS.length) {
            player.sendSystemMessage(Component.literal("Неизвестный товар."));
            return;
        }

        long now = player.serverLevel().getGameTime();
        if (player.getPersistentData().contains("ZombieNaplivTradeTick")
                && now - player.getPersistentData().getLong("ZombieNaplivTradeTick") < 4L) {
            return;
        }
        player.getPersistentData().putLong("ZombieNaplivTradeTick", now);

        Offer offer = OFFERS[offerId];
        Inventory inventory = player.getInventory();
        if (countRottenFlesh(inventory) < offer.cost()) {
            player.sendSystemMessage(Component.literal("Не хватает гнилой плоти. Нужно: " + offer.cost() + "."));
            return;
        }

        removeRottenFlesh(inventory, offer.cost());
        ItemStack reward = offer.reward().get();
        inventory.add(reward);
        if (!reward.isEmpty()) {
            player.drop(reward, false);
        }
        player.sendSystemMessage(Component.literal("Обмен выполнен: " + offer.description() + "."));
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
