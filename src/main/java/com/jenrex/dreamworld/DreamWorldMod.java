package com.jenrex.dreamworld;

import com.jenrex.dreamworld.dimension.ModDimensions;
import com.jenrex.dreamworld.network.ModMessages;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DreamWorldMod.MOD_ID)
public class DreamWorldMod {

    public static final String MOD_ID = "dreamworld";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DreamWorldMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::clientSetup);

        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("Dream World Mod is loading!");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        ModDimensions.register();
        ModMessages.register();
        LOGGER.info("Dream World common setup done!");
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("Dream World client setup done!");
    }
}