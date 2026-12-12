package com.makarkondrayenkosalym.zombienapliv;

import com.makarkondrayenkosalym.zombienapliv.command.HordeCommands;
import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeManager;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeNoiseTracker;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeZombieLogic;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(ZombieNapliv.MOD_ID)
public final class ZombieNapliv {
    public static final String MOD_ID = "zombie_napliv";

    public ZombieNapliv() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HordeConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(new HordeManager());
        MinecraftForge.EVENT_BUS.register(new HordeZombieLogic());
        MinecraftForge.EVENT_BUS.register(new HordeNoiseTracker());
        MinecraftForge.EVENT_BUS.register(new HordeCommands());
    }
}
