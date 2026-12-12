package com.makarkondrayenkosalym.zombienapliv.client;

import com.makarkondrayenkosalym.zombienapliv.ZombieNapliv;
import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Registers only on the physical client. The shield keeps the vanilla blocking
 * pose without ever loading client renderer classes on a dedicated server.
 */
@Mod.EventBusSubscriber(
        modid = ZombieNapliv.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class RiotShieldClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(
                ModItems.RIOT_SHIELD.get(),
                new ResourceLocation("minecraft", "blocking"),
                (stack, level, entity, seed) ->
                        entity != null && entity.isUsingItem() && entity.getUseItem() == stack
                                ? 1.0F : 0.0F
        ));
    }

    private RiotShieldClientEvents() {
    }
}
