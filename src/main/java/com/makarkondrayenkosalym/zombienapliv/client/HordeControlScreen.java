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
    private static final int MAX_PANEL_HEIGHT = 286;
    private static final int OFFERS_PER_PAGE = 5;

    private int category = SupplyExchange.CATEGORY_EQUIPMENT;
    private int page;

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

        int[] tabWidths = {92, 58, 96, 110, 68};
        String[] tabLabels = {"Снаряжение", "Броня", "TACZ: оружие", "TACZ: патроны", "Закрыть"};
        int totalTabsWidth = 0;
        for (int tabWidth : tabWidths) {
            totalTabsWidth += tabWidth;
        }
        totalTabsWidth += 4 * (tabWidths.length - 1);
        int tabX = left + (panelWidth - totalTabsWidth) / 2;

        addRenderableWidget(Button.builder(Component.literal(tabLabels[0]), button ->
                setCategory(SupplyExchange.CATEGORY_EQUIPMENT))
                .bounds(tabX, top + 29, tabWidths[0], 20).build());
        tabX += tabWidths[0] + 4;

        addRenderableWidget(Button.builder(Component.literal(tabLabels[1]), button ->
                setCategory(SupplyExchange.CATEGORY_ARMOR))
                .bounds(tabX, top + 29, tabWidths[1], 20).build());
        tabX += tabWidths[1] + 4;

        addRenderableWidget(Button.builder(Component.literal(tabLabels[2]), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_WEAPONS))
                .bounds(tabX, top + 29, tabWidths[2], 20).build());
        tabX += tabWidths[2] + 4;

        addRenderableWidget(Button.builder(Component.literal(tabLabels[3]), button ->
                setCategory(SupplyExchange.CATEGORY_TACZ_AMMO))
                .bounds(tabX, top + 29, tabWidths[3], 20).build());
        tabX += tabWidths[3] + 4;

        addRenderableWidget(Button.builder(Component.literal(tabLabels[4]), button -> onClose())
                .bounds(tabX, top + 29, tabWidths[4], 20).build());

        boolean taczCategory = category == SupplyExchange.CATEGORY_TACZ_WEAPONS
                || category == SupplyExchange.CATEGORY_TACZ_AMMO;
        if (taczCategory && !SupplyExchange.isTaczAvailable()) {
            return;
        }

        int start = page * OFFERS_PER_PAGE;
        int end = Math.min(SupplyExchange.getOfferCount(category), start + OFFERS_PER_PAGE);
        for (int offer = start; offer < end; offer++) {
            final int offerId = offer;
            int y = top + 59 + (offer - start) * 28;
            addRenderableWidget(Button.builder(Component.literal("Купить"), button ->
                            HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.TradeRequestC2S(category, offerId)))
                    .bounds(left + panelWidth - 108, y, 96, 22).build());
        }

        int centerX = left + panelWidth / 2;
        if (page > 0) {
            addRenderableWidget(Button.builder(Component.literal("← Назад"), button -> {
                page--;
                rebuildButtons();
            }).bounds(centerX - 94, top + 207, 82, 20).build());
        }
        if (page + 1 < pageCount()) {
            addRenderableWidget(Button.builder(Component.literal("Вперёд →"), button -> {
                page++;
                rebuildButtons();
            }).bounds(centerX + 12, top + 207, 92, 20).build());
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

        boolean taczCategory = category == SupplyExchange.CATEGORY_TACZ_WEAPONS
                || category == SupplyExchange.CATEGORY_TACZ_AMMO;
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
                graphics.drawString(font, visibleText, left + 18, top + 65 + row * 28,
                        0xFFE2E5E8, false);
            }
            graphics.drawCenteredString(font,
                    "Страница " + (page + 1) + " / " + pageCount() + "  •  листай кнопками или колёсиком мыши",
                    width / 2, top + 231, 0xFFFFD18A);
        }

        graphics.drawString(font, "Оплата: гнилая плоть. H — магазин; J — хаб.",
                left + 18, top + panelHeight - 14, 0xFFB0B7C0, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
}
