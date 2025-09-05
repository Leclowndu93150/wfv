package com.leclowndu93150.worldfarviewfixes;

import com.leclowndu93150.worldfarviewfixes.config.Config;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Worldfarviewfixes.MODID)
public class Worldfarviewfixes {

    public static final String MODID = "worldfarviewfixes";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Worldfarviewfixes() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC);

        modEventBus.addListener(this::onClientSetup);

        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("WorldFarView Fixes loading...");
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.info("WorldFarView Fixes initialized!");
        LOGGER.info("Vanilla fog disabled: {}", Config.DISABLE_VANILLA_FOG.get());
        LOGGER.info("Auto-fit render distance: {}", Config.AUTO_FIT_RENDER_DISTANCE.get());
        LOGGER.info("Crossfade enabled: {}", Config.ENABLE_CROSSFADE.get());
    }
}