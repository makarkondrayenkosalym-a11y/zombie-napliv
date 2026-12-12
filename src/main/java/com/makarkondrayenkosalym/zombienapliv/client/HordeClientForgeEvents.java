package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "zombie_napliv", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HordeClientForgeEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        while (HordeKeyMappings.OPEN_MENU.get().consumeClick()) {
            if (minecraft.screen == null) {
                minecraft.setScreen(new HordeControlScreen());
            }
        }
        while (HordeKeyMappings.OPEN_HUB.get().consumeClick()) {
            if (minecraft.screen == null) {
                minecraft.setScreen(new HordeHubScreen());
                HordeNetwork.CHANNEL.sendToServer(new HordeNetwork.SettingsRequestC2S());
            }
        }
    }

    private HordeClientForgeEvents() {
    }
}
