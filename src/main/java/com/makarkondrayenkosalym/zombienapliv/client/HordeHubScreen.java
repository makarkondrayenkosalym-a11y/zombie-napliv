package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HordeHubScreen extends Screen {
    private static final int PANEL_WIDTH = 460;
    private static final int PANEL_HEIGHT = 300;
    private static final int[] UNLOCK_NIGHTS = {1, 4, 5, 5, 7, 8, 10, 12};
    private static final String[] VARIANTS = {
            "Обычные зомби", "Громила", "Бегун", "Подрывник",
            "Крикун", "Проломщик", "Плевальщик", "Вожак орды"
    };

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
    private int lastHordeSize;

    public HordeHubScreen() {
        super(Component.literal("Zombie Napliv — Horde Hub"));
    }

    public void updateSettings(boolean enabled, String difficulty, int sizeOverride,
                               boolean blockBreaking, boolean blockBuilding,
                               boolean stoneBreach, boolean noise, int night, int lastHordeSize) {
        settingsLoaded = true;
        hordeEnabled = enabled;
        this.difficulty = difficulty;
        this.sizeOverride = sizeOverride;
        this.blockBreaking = blockBreaking;
        this.blockBuilding = blockBuilding;
        this.stoneBreach = stoneBreach;
        this.noise = noise;
        currentNight = night;
        this.lastHordeSize = lastHordeSize;
        rebuildButtons();
    }

    @Override protected void init() { rebuildButtons(); }

    private void rebuildButtons() {
        clearWidgets();
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        addRenderableWidget(Button.builder(Component.literal("Сводка орды"), button -> {
            settingsTab = false;
            rebuildButtons();
        }).bounds(left + 14, top + 29, 120, 20).build());
        if (canSeeSettings()) {
            addRenderableWidget(Button.builder(Component.literal("Настройки"), button -> {
                settingsTab = true;
                rebuildButtons();
            }).bounds(left + 140, top + 29, 100, 20).build());
        } else {
            settingsTab = false;
        }
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), button -> onClose())
                .bounds(left + PANEL_WIDTH - 84, top + 29, 70, 20).build());

        if (settingsTab && canSeeSettings()) {
            String[] labels = {
                    "Орда: " + (hordeEnabled ? "ВКЛЮЧЕНА" : "ВЫКЛЮЧЕНА"),
                    "Сложность: " + difficultyName(),
                    "Размер: " + (sizeOverride == 0 ? "АВТО" : sizeOverride + " зомби"),
                    "Разрушение дерева: " + yesNo(blockBreaking),
                    "Земляные подъёмы: " + yesNo(blockBuilding),
                    "Пролом камня: " + yesNo(stoneBreach),
                    "Реакция на шум: " + yesNo(noise)
            };
            for (int i = 0; i < labels.length; i++) {
                final int action = i;
                addRenderableWidget(Button.builder(Component.literal(labels[i]), button ->
                                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(action)))
                        .bounds(left + 55, top + 61 + i * 25, 350, 21).build());
            }
        }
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
    private static String yesNo(boolean value) { return value ? "ДА" : "НЕТ"; }

    private String nextUnlockText() {
        for (int i = 0; i < UNLOCK_NIGHTS.length; i++) {
            if (currentNight < UNLOCK_NIGHTS[i]) {
                return "Следующее открытие: " + VARIANTS[i] + " — ночь " + UNLOCK_NIGHTS[i] + ".";
            }
        }
        return "Все основные варианты орды уже открыты.";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8101722);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFFB88A42);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF6B7785);
        graphics.drawCenteredString(font, "ZOMBIE NAPLIV — ЦЕНТР УПРАВЛЕНИЯ ОРДОЙ", width / 2, top + 9, 0xFFF2E5C8);

        if (settingsTab && canSeeSettings()) {
            graphics.drawCenteredString(font, settingsLoaded
                    ? "Настройки сохраняются в данных текущего мира."
                    : "Получаем настройки с сервера...", width / 2, top + 264, 0xFFB0B7C0);
        } else {
            graphics.drawString(font, "Ночь прогресса: " + (settingsLoaded ? currentNight : "..."),
                    left + 18, top + 56, 0xFFF2E5C8, false);
            graphics.drawString(font, "Зомби в последней атаке: " + (settingsLoaded ? lastHordeSize : "..."),
                    left + 235, top + 56, 0xFFE2E5E8, false);
            graphics.drawString(font, "Орда: " + (hordeEnabled ? "активна" : "отключена")
                            + "   Сложность: " + difficultyName(),
                    left + 18, top + 78, 0xFFBFC8D2, false);
            graphics.drawString(font, "РАЗБЛОКИРОВАННЫЕ ВИДЫ ЗОМБИ", left + 18, top + 101, 0xFFFFD18A, false);
            for (int i = 0; i < VARIANTS.length; i++) {
                boolean unlocked = settingsLoaded && currentNight >= UNLOCK_NIGHTS[i];
                String state = unlocked ? "[+] " : "[-] ";
                String label = state + VARIANTS[i] + " — " + (unlocked ? "доступен" : "ночь " + UNLOCK_NIGHTS[i]);
                int row = i < 4 ? i : i - 4;
                int x = i < 4 ? left + 18 : left + 238;
                int y = top + 126 + row * 25;
                graphics.drawString(font, label, x, y, unlocked ? 0xFF91D49A : 0xFF929BA5, false);
            }
            graphics.drawString(font, settingsLoaded ? nextUnlockText() : "План открытий загрузится после ответа сервера.",
                    left + 18, top + 245, 0xFFFFD18A, false);
            graphics.drawString(font, "Сила и численность орды растут с каждой ночью.",
                    left + 18, top + 266, 0xFFB0B7C0, false);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { Minecraft.getInstance().setScreen(null); }
}
