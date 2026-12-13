package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HordeHubScreen extends Screen {
    private static final int PANEL_WIDTH = 640;
    private static final int PANEL_HEIGHT = 350;
    private static final int[] UNLOCK_LEVELS = {
            1, 2, 4, 5, 5, 6, 7, 8, 8, 8,
            8, 8, 9, 9, 10, 10, 11, 12, 12, 13,
            14, 15, 16, 18, 20, 20, 24, 30, 40, 40, 60, 60, 80, 100, 120, 140, 160, 180,
            20, 24, 28, 32, 36, 40, 44, 48, 52, 56, 60, 64, 68, 72, 76, 80, 84, 88, 92, 96
    };
    private static final String[] VARIANTS = {
            "Обычные зомби", "Мелкие заражённые", "Громила", "Бегун", "Подрывник",
            "Прыгун", "Крикун", "Морозник", "Проломщик", "Стрелки TaCZ",
            "Скелеты-лучники", "Громила-гигант", "Охотник", "Кислотник", "Плевальщик",
            "Медик орды", "Щитоносец", "Вожак орды", "Поджигатель", "Электрик",
            "Танк", "Теневой", "Летун-стрелок", "Берсерк", "Скелеты-стужники",
            "Танк-гигант", "Чумной носитель", "Громила-сокрушитель", "Осадный гигант", "Визер-рыцари", "Разрушитель-гигант",
            "Осадный зверь", "Громила-предвестник", "Колосс 100-й волны", "Титан роя", "Ульевой колосс",
            "Архонт роя", "Прайм-колосс",
            "Станнер", "Ядовитый плевальщик", "Огненный плевальщик", "Шоковый плевальщик",
            "Морозная тварь", "Электропрыгун", "Паутинник", "Кровосос", "Ослепитель",
            "Дымовик", "Едкий коготь", "Чумной громила", "Сокрушитель щитов", "Сирена",
            "Разломник", "Напалмовый плевальщик", "Кислотный мешок", "Дисруптор",
            "Осадный подрывник", "Вой роя"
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
    private int powerOverride;
    private int effectivePowerLevel = 1;
    private EditBox powerInput;
    private EditBox sizeInput;

    public HordeHubScreen() {
        super(Component.literal("Zombie Napliv — Horde Hub"));
    }

    public void updateSettings(boolean enabled, String difficulty, int sizeOverride,
                               boolean blockBreaking, boolean blockBuilding,
                               boolean stoneBreach, boolean noise, int night, int lastHordeSize,
                               int powerOverride, int effectivePowerLevel) {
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
        this.powerOverride = powerOverride;
        this.effectivePowerLevel = Math.max(1, effectivePowerLevel);
        rebuildButtons();
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        powerInput = null;
        sizeInput = null;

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
                    "Фикс. число зомби: " + (sizeOverride == 0 ? "АВТО" : sizeOverride),
                    "Разрушение дерева: " + yesNo(blockBreaking),
                    "Земляные подъёмы: " + yesNo(blockBuilding),
                    "Пролом камня: " + yesNo(stoneBreach),
                    "Реакция на шум: " + yesNo(noise)
            };
            for (int i = 0; i < labels.length; i++) {
                final int action = i;
                addRenderableWidget(Button.builder(Component.literal(labels[i]), button ->
                                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(action)))
                        .bounds(left + 55, top + 60 + i * 23, 350, 20).build());
            }

            powerInput = new EditBox(font, left + 164, top + 229, 52, 20,
                    Component.literal("Уровень силы"));
            powerInput.setMaxLength(3);
            powerInput.setFilter(value -> value.isEmpty()
                    || value.chars().allMatch(Character::isDigit));
            powerInput.setValue(Integer.toString(powerOverride > 0 ? powerOverride : Math.min(300, effectivePowerLevel)));
            addRenderableWidget(powerInput);

            addRenderableWidget(Button.builder(Component.literal("Применить"), button -> applyPowerLevel())
                    .bounds(left + 222, top + 229, 82, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Авто"), button ->
                            HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(8)))
                    .bounds(left + 310, top + 229, 70, 20).build());

            sizeInput = new EditBox(font, left + 164, top + 258, 52, 20,
                    Component.literal("Число зомби"));
            sizeInput.setMaxLength(2);
            sizeInput.setFilter(value -> value.isEmpty()
                    || value.chars().allMatch(Character::isDigit));
            sizeInput.setValue(Integer.toString(sizeOverride));
            addRenderableWidget(sizeInput);
            addRenderableWidget(Button.builder(Component.literal("Применить"), button -> applySizeOverride())
                    .bounds(left + 222, top + 258, 82, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Авто"), button ->
                            HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(9, 0)))
                    .bounds(left + 310, top + 258, 70, 20).build());
        }
    }

    private void applyPowerLevel() {
        if (powerInput == null) {
            return;
        }
        try {
            int value = Integer.parseInt(powerInput.getValue());
            if (value >= 1 && value <= 300) {
                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(7, value));
            }
        } catch (NumberFormatException exception) {
            powerInput.setValue(Integer.toString(effectivePowerLevel));
        }
    }

    private void applySizeOverride() {
        if (sizeInput == null) {
            return;
        }
        try {
            int value = Integer.parseInt(sizeInput.getValue());
            if (value >= 0 && value <= 60) {
                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsUpdateC2S(9, value));
            }
        } catch (NumberFormatException exception) {
            sizeInput.setValue(Integer.toString(sizeOverride));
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

    private static String yesNo(boolean value) {
        return value ? "ДА" : "НЕТ";
    }

    private String nextUnlockText() {
        int nextLevel = Integer.MAX_VALUE;
        int nextIndex = -1;
        for (int i = 0; i < UNLOCK_LEVELS.length; i++) {
            if (UNLOCK_LEVELS[i] > effectivePowerLevel && UNLOCK_LEVELS[i] < nextLevel) {
                nextLevel = UNLOCK_LEVELS[i];
                nextIndex = i;
            }
        }
        if (nextIndex < 0) {
            return "Все 58 классов и боссов уже открыты.";
        }
        return "Следующее открытие: " + VARIANTS[nextIndex] + " — сила " + nextLevel + ".";
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xE8101722);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, 0xFFB88A42);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF6B7785);
        graphics.drawCenteredString(font, "ZOMBIE NAPLIV — ЦЕНТР УПРАВЛЕНИЯ ОРДОЙ",
                width / 2, top + 9, 0xFFF2E5C8);

        if (settingsTab && canSeeSettings()) {
            graphics.drawString(font, "Сила орды: " + (powerOverride == 0
                            ? effectivePowerLevel + " (АВТО)"
                            : powerOverride + " (РУЧНАЯ)"),
                    left + 18, top + 218, 0xFFFFD18A, false);
            graphics.drawString(font, "Число зомби: " + (sizeOverride == 0 ? "АВТО" : sizeOverride),
                    left + 18, top + 254, 0xFFFFD18A, false);
            graphics.drawString(font, "Сила орды: 1–300. Численность: 1–60. 0 = авто.",
                    left + 18, top + 286, 0xFFB0B7C0, false);
            graphics.drawCenteredString(font, settingsLoaded
                    ? "Настройки сохраняются в данных текущего мира."
                    : "Получаем настройки с сервера...", width / 2, top + 306, 0xFFB0B7C0);
        } else {
            graphics.drawString(font, "Ночь мира: " + (settingsLoaded ? currentNight : "..."),
                    left + 18, top + 56, 0xFFF2E5C8, false);
            graphics.drawString(font, "Зомби в последней атаке: " + (settingsLoaded ? lastHordeSize : "..."),
                    left + 235, top + 56, 0xFFE2E5E8, false);
            graphics.drawString(font, "Орда: " + (hordeEnabled ? "активна" : "отключена")
                            + "   Сложность: " + difficultyName(),
                    left + 18, top + 78, 0xFFBFC8D2, false);
            graphics.drawString(font, "Сила волны: " + (settingsLoaded
                            ? effectivePowerLevel + (powerOverride == 0 ? " (авто)" : " (ручная)")
                            : "..."),
                    left + 18, top + 100, 0xFFFFD18A, false);
            graphics.drawString(font, "РАЗБЛОКИРОВАННЫЕ ВИДЫ ЗОМБИ (58)",
                    left + 18, top + 122, 0xFFFFD18A, false);

            for (int i = 0; i < VARIANTS.length; i++) {
                boolean unlocked = settingsLoaded && effectivePowerLevel >= UNLOCK_LEVELS[i];
                String state = unlocked ? "[+] " : "[-] ";
                String label = state + VARIANTS[i] + " — "
                        + (unlocked ? "доступен" : "сила " + UNLOCK_LEVELS[i]);
                int row = i / 5;
                int column = i % 5;
                int x = left + 18 + column * 119;
                int y = top + 145 + row * 14;
                String visibleLabel = font.plainSubstrByWidth(label, 116);
                graphics.drawString(font, visibleLabel, x, y,
                        unlocked ? 0xFF91D49A : 0xFF929BA5, false);
            }

            graphics.drawString(font, settingsLoaded ? nextUnlockText()
                            : "План открытий загрузится после ответа сервера.",
                    left + 18, top + 316, 0xFFFFD18A, false);
            graphics.drawString(font, "Сила орды задаётся отдельно; число зомби — отдельной настройкой.",
                    left + 18, top + 336, 0xFFB0B7C0, false);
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
