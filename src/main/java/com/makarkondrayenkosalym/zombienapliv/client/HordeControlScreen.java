package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import com.makarkondrayenkosalym.zombienapliv.trade.SupplyExchange;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HordeControlScreen extends Screen {
    private static final int MAX_PANEL_WIDTH = 560;
    private static final int MAX_PANEL_HEIGHT = 300;
    private static final int OFFERS_PER_PAGE = 5;

    private int category = SupplyExchange.CATEGORY_EQUIPMENT;
    private int page;
    private int coins;

    public HordeControlScreen() {
        super(Component.literal("Zombie Napliv — Supply Station"));
    }

    private int panelWidth() {
        return Math.min(MAX_PANEL_WIDTH, Math.max(320, width - 12));
    }

    private int panelHeight() {
        return Math.min(MAX_PANEL_HEIGHT, Math.max(220, height - 12));
    }

    @Override
    protected void init() {
        rebuildButtons();
        HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.CoinsRequestC2S());
    }

    public void updateCoins(int balance) {
        coins = Math.max(0, balance);
    }

    private int pageCount() {
        int count = SupplyExchange.getOfferCount(category);
        return Math.max(1, (count + OFFERS_PER_PAGE - 1) / OFFERS_PER_PAGE);
    }

    private void setCategory(int nextCategory) {
        category = nextCategory;
        page = 0;
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int panelWidth = panelWidth();
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight()) / 2;

        int tabGap = 4;
        int tabWidth = (panelWidth - 24 - tabGap * 2) / 3;
        int tabX = left + 12;

        addRenderableWidget(Button.builder(Component.literal("Снаряжение"), button ->
                setCategory(SupplyExchange.CATEGORY_EQUIPMENT))
                .bounds(tabX, top + 26, tabWidth, 19).build());
        addRenderableWidget(Button.builder(Component.literal("Броня"), button ->
                setCategory(SupplyExchange.CATEGORY_ARMOR))
                .bounds(tabX + tabWidth + tabGap, top + 26, tabWidth, 19).build());
        addRenderableWidget(Button.builder(Component.literal("Еда"), button ->
                setCategory(SupplyExchange.CATEGORY_FOOD))
                .bounds(tabX + (tabWidth + tabGap) * 2, top + 26, tabWidth, 19).build());

        addRenderableWidget(Button.builder(Component.literal("TACZ: оружие"), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_WEAPONS))
                .bounds(tabX, top + 48, tabWidth, 19).build());
        addRenderableWidget(Button.builder(Component.literal("TACZ: патроны"), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_AMMO))
                .bounds(tabX + tabWidth + tabGap, top + 48, tabWidth, 19).build());
        addRenderableWidget(Button.builder(Component.literal("TACZ: обвесы"), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_ATTACHMENTS))
                .bounds(tabX + (tabWidth + tabGap) * 2, top + 48, tabWidth, 19).build());

        addRenderableWidget(Button.builder(Component.literal("TACZ: тяжёлое"), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_HEAVY))
                .bounds(tabX, top + 70, tabWidth, 19).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(tabX + tabWidth + tabGap, top + 70, tabWidth, 19).build());

        boolean taczCategory = SupplyExchange.isTaczCategory(category);
        if (taczCategory && !SupplyExchange.isTaczAvailable()) {
            return;
        }

        int start = page * OFFERS_PER_PAGE;
        int end = Math.min(SupplyExchange.getOfferCount(category), start + OFFERS_PER_PAGE);
        for (int offer = start; offer < end; offer++) {
            final int offerId = offer;
            int y = top + 106 + (offer - start) * 26;
            addRenderableWidget(Button.builder(Component.literal("Купить"), button ->
                            HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.TradeRequestC2S(category, offerId)))
                    .bounds(left + panelWidth - 108, y, 96, 20).build());
        }

        int centerX = left + panelWidth / 2;
        if (page > 0) {
            addRenderableWidget(Button.builder(Component.literal("← Назад"), button -> {
                page--;
                rebuildButtons();
            }).bounds(centerX - 94, top + 238, 82, 20).build());
        }
        if (page + 1 < pageCount()) {
            addRenderableWidget(Button.builder(Component.literal("Вперёд →"), button -> {
                page++;
                rebuildButtons();
            }).bounds(centerX + 12, top + 238, 92, 20).build());
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta < 0 && page + 1 < pageCount()) {
            page++;
            rebuildButtons();
            return true;
        }
        if (delta > 0 && page > 0) {
            page--;
            rebuildButtons();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xE8101722);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFFB88A42);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFF6B7785);
        graphics.drawCenteredString(font, "ZOMBIE NAPLIV — ПОЛЕВАЯ СТАНЦИЯ",
                width / 2, top + 9, 0xFFF2E5C8);

        graphics.drawString(font, "Баланс: " + coins + " коинов",
                left + 18, top + 96, 0xFFFFD18A);

        boolean taczCategory = SupplyExchange.isTaczCategory(category);
        if (taczCategory && !SupplyExchange.isTaczAvailable()) {
            graphics.drawCenteredString(font, "TACZ не найден", width / 2, top + 112, 0xFFFFB36B);
            graphics.drawCenteredString(font, "Установи TACZ 1.20.1 на клиент и сервер,",
                    width / 2, top + 134, 0xFFE2E5E8);
            graphics.drawCenteredString(font, "чтобы покупать оружие и боеприпасы.",
                    width / 2, top + 151, 0xFFE2E5E8);
        } else {
            int count = SupplyExchange.getOfferCount(category);
            int start = page * OFFERS_PER_PAGE;
            int end = Math.min(count, start + OFFERS_PER_PAGE);
            int descriptionMaxWidth = panelWidth - 145;
            for (int offer = start; offer < end; offer++) {
                int row = offer - start;
                String description = SupplyExchange.getOfferDescription(category, offer);
                String visibleText = font.plainSubstrByWidth(description, descriptionMaxWidth);
                graphics.drawString(font, visibleText, left + 18, top + 112 + row * 26,
                        0xFFE2E5E8, false);
            }
            graphics.drawCenteredString(font,
                    "Страница " + (page + 1) + " / " + pageCount() + "  •  листай кнопками или колёсиком мыши",
                    width / 2, top + 260, 0xFFFFD18A);
        }

        graphics.drawString(font, "Оплата: коины за убийства. H — магазин; J — хаб.",
                left + 18, top + panelHeight - 14, 0xFFB0B7C0, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
}
