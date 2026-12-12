package com.makarkondrayenkosalym.zombienapliv.client;

import net.minecraft.client.Minecraft;

public final class HordeClientPacketHandler {
    public static void applySettings(boolean enabled, String difficulty, int sizeOverride,
                                     boolean blockBreaking, boolean blockBuilding,
                                     boolean stoneBreach, boolean noise, int night, int lastHordeSize,
                                     int powerOverride, int effectivePowerLevel) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof HordeHubScreen screen) {
            screen.updateSettings(enabled, difficulty, sizeOverride,
                    blockBreaking, blockBuilding, stoneBreach, noise, night, lastHordeSize,
                    powerOverride, effectivePowerLevel);
        }
    }

    public static void applyCoins(int balance) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof HordeControlScreen screen) {
            screen.updateCoins(balance);
        }
    }

    private HordeClientPacketHandler() {
    }
}
