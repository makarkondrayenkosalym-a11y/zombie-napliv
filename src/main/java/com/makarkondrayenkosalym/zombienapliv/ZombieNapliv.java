package com.makarkondrayenkosalym.zombienapliv;

import com.makarkondrayenkosalym.zombienapliv.command.HordeCommands;
import com.makarkondrayenkosalym.zombienapliv.logic.ClubCombatHandler;
import com.makarkondrayenkosalym.zombienapliv.logic.CoinEconomy;
import com.makarkondrayenkosalym.zombienapliv.config.HordeConfig;
import com.makarkondrayenkosalym.zombienapliv.item.ModItems;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeManager;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeNoiseTracker;
import com.makarkondrayenkosalym.zombienapliv.logic.HordeZombieLogic;
import com.makarkondrayenkosalym.zombienapliv.logic.GiantBossLogic;
import com.makarkondrayenkosalym.zombienapliv.logic.SurvivorPerks;
import com.makarkondrayenkosalym.zombienapliv.network.HordeNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ZombieNapliv.MOD_ID)
public final class ZombieNapliv {
    public static final String MOD_ID = "zombie_napliv";

    public ZombieNapliv() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, HordeConfig.SPEC);
        ModItems.register(modBus);
        HordeNetwork.register();
        modBus.addListener(GiantBossLogic::registerAttributes);

        MinecraftForge.EVENT_BUS.register(new HordeManager());
        MinecraftForge.EVENT_BUS.register(new GiantBossLogic());
        MinecraftForge.EVENT_BUS.register(new ClubCombatHandler());
        MinecraftForge.EVENT_BUS.register(new CoinEconomy());
        MinecraftForge.EVENT_BUS.register(new HordeZombieLogic());
        MinecraftForge.EVENT_BUS.register(new HordeNoiseTracker());
        MinecraftForge.EVENT_BUS.register(new SurvivorPerks());
        MinecraftForge.EVENT_BUS.register(new HordeCommands());
    }
}
