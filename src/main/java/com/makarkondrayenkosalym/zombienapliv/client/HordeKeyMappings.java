package com.makarkondrayenkosalym.zombienapliv.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.common.util.Lazy;
import org.lwjgl.glfw.GLFW;

public final class HordeKeyMappings {
    public static final Lazy<KeyMapping> OPEN_MENU = Lazy.of(() -> new KeyMapping(
            "key.zombie_napliv.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.zombie_napliv"
    ));

    public static final Lazy<KeyMapping> OPEN_HUB = Lazy.of(() -> new KeyMapping(
            "key.zombie_napliv.open_hub",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_J,
            "key.categories.zombie_napliv"
    ));

    private HordeKeyMappings() {
    }
}
