package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import com.makarkondrayenkosalym.zombienapliv.trade.SupplyExchange;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HordeControlScreen extends Screen {
    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 280;

    private int category = SupplyExchange.CATEGORY_EQUIPMENT;

    public HordeControlScreen() {
        super(Component.literal("Zombie Napliv — Supply Station"));
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        addRenderableWidget(Button.builder(Component.literal("Снаряжение"), button -> {
            category = SupplyExchange.CATEGORY_EQUIPMENT;
            rebuildButtons();
        }).bounds(left + 12, top + 29, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("TACZ: оружие"), button -> {
            category = SupplyExchange.CATEGORY_TACZ_WEAPONS;
            rebuildButtons();
        }).bounds(left + 128, top + 29, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("TACZ: патроны"), button -> {
            category = SupplyExchange.CATEGORY_TACZ_AMMO;
            rebuildButtons();
        }).bounds(left + 244, top + 29, 112, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(left + PANEL_WIDTH - 82, top + 29, 70, 20).build());

        if (category != SupplyExchange.CATEGORY_EQUIPMENT && !SupplyExchange.isTaczAvailable()) return;
        for (int i = 0; i < SupplyExchange.getOfferCount(category); i++) {
            final int offer = i;
            int y = top + 59 + i * 25;
            addRenderableWidget(Button.builder(Component.literal("Обменять"), button ->
                            HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.TradeRequestC2S(category, offer)))
                    .bounds(left + 350, y, 96, 21).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8101722);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFFB88A42);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF6B7785);
        graphics.drawCenteredString(this.font, "ZOMBIE NAPLIV — ПОЛЕВАЯ СТАНЦИЯ", this.width / 2, top + 9, 0xFFF2E5C8);

        if (category != SupplyExchange.CATEGORY_EQUIPMENT && !SupplyExchange.isTaczAvailable()) {
            graphics.drawCenteredString(this.font, "TACZ не найден", this.width / 2, top + 112, 0xFFFFB36B);
            graphics.drawCenteredString(this.font, "Установи TACZ 1.20.1 на клиент и сервер,", this.width / 2, top + 134, 0xFFE2E5E8);
            graphics.drawCenteredString(this.font, "чтобы покупать оружие и боеприпасы.", this.width / 2, top + 151, 0xFFE2E5E8);
        } else {
            for (int i = 0; i < SupplyExchange.getOfferCount(category); i++) {
                graphics.drawString(this.font, SupplyExchange.getOfferDescription(category, i),
                        left + 18, top + 65 + i * 25, 0xFFE2E5E8, false);
            }
        }
        graphics.drawString(this.font, "Оплата: гнилая плоть. H — магазин; J — хаб.",
                left + 18, top + PANEL_HEIGHT - 19, 0xFFB0B7C0, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
}
