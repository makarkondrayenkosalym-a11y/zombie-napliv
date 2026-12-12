package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HordeControlScreen extends Screen {
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 280;

    private boolean settingsTab;
    private boolean settingsLoaded;
    private boolean hordeEnabled = true;
    private String difficulty = "normal";
    private int sizeOverride;
    private boolean blockBreaking = true;
    private boolean blockBuilding = true;
    private boolean stoneBreach = true;
    private boolean noise = true;
    private int currentNight;

    public HordeControlScreen() {
        super(Component.literal("Zombie Napliv"));
    }

    public void updateSettings(boolean enabled, String difficulty, int sizeOverride,
                               boolean blockBreaking, boolean blockBuilding,
                               boolean stoneBreach, boolean noise, int night) {
        this.settingsLoaded = true;
        this.hordeEnabled = enabled;
        this.difficulty = difficulty;
        this.sizeOverride = sizeOverride;
        this.blockBreaking = blockBreaking;
        this.blockBuilding = blockBuilding;
        this.stoneBreach = stoneBreach;
        this.noise = noise;
        this.currentNight = night;
        rebuildButtons();
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        addRenderableWidget(Button.builder(Component.literal("Обмен"), button -> {
            settingsTab = false;
            rebuildButtons();
        }).bounds(left + 14, top + 28, 90, 20).build());

        if (canSeeSettings()) {
            addRenderableWidget(Button.builder(Component.literal("Настройки"), button -> {
                settingsTab = true;
                rebuildButtons();
            }).bounds(left + 111, top + 28, 100, 20).build());
        } else {
            settingsTab = false;
        }

        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(left + PANEL_WIDTH - 84, top + 28, 70, 20).build());

        if (settingsTab && canSeeSettings()) {
            addSettingButton(left, top, 0, "Орда: " + (hordeEnabled ? "ВКЛЮЧЕНА" : "ВЫКЛЮЧЕНА"));
            addSettingButton(left, top, 1, "Сложность: " + difficultyName());
            addSettingButton(left, top, 2, "Размер: " + (sizeOverride == 0 ? "АВТО" : sizeOverride + " зомби"));
            addSettingButton(left, top, 3, "Разрушение дерева: " + yesNo(blockBreaking));
            addSettingButton(left, top, 4, "Земляные подъёмы: " + yesNo(blockBuilding));
            addSettingButton(left, top, 5, "Пролом камня: " + yesNo(stoneBreach));
            addSettingButton(left, top, 6, "Реакция на шум: " + yesNo(noise));
        } else {
            for (int i = 0; i < 8; i++) {
                final int offer = i;
                int y = top + 58 + i * 25;
                addRenderableWidget(Button.builder(Component.literal("Обменять"), button ->
                                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.TradeRequestC2S(offer)))
                        .bounds(left + 318, y, 94, 21).build());
            }
        }
    }

    private void addSettingButton(int left, int top, int action, String label) {
        addRenderableWidget(Button.builder(Component.literal(label), button ->
                        HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(action)))
                .bounds(left + 70, top + 60 + action * 22, 290, 20).build());
    }

    private boolean canSeeSettings() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && minecraft.player.getAbilities().instabuild;
    }

    private String difficultyName() {
        return switch (difficulty) {
            case "easy" -> "ЛЁГКАЯ";
            case "hard" -> "ТЯЖЁЛАЯ";
            default -> "НОРМАЛЬНАЯ";
        };
    }

    private static String yesNo(boolean value) {
        return value ? "ДА" : "НЕТ";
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

        if (settingsTab && canSeeSettings()) {
            graphics.drawString(this.font, "Ночь прогресса: " + (settingsLoaded ? currentNight : "..."),
                    left + 18, top + 50, 0xFFDDDDDD, false);
            graphics.drawString(this.font, settingsLoaded
                            ? "Доступно владельцу одиночного мира или оператору сервера."
                            : "Получаем настройки с сервера...",
                    left + 18, top + PANEL_HEIGHT - 15, 0xFFB0B7C0, false);
        } else {
            String[] offers = {
                    "24 плоти  →  Стальной слиток",
                    "48 плоти  →  Железный меч",
                    "64 плоти  →  Арбалет",
                    "72 плоти  →  Стальной меч",
                    "96 плоти  →  4 стальных слитка",
                    "20 плоти  →  16 стрел",
                    "56 плоти  →  Щит",
                    "80 плоти  →  Железный топор"
            };
            for (int i = 0; i < offers.length; i++) {
                graphics.drawString(this.font, offers[i], left + 20, top + 64 + i * 25, 0xFFE2E5E8, false);
            }
            graphics.drawString(this.font, "Оплата списывается с инвентаря на сервере.",
                    left + 18, top + PANEL_HEIGHT - 19, 0xFFB0B7C0, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }
}
