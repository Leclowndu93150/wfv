package com.leclowndu93150.worldfarviewfixes;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Worldfarviewfixes.MODID)
public class Worldfarviewfixes {

    public static final String MODID = "worldfarviewfixes";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Worldfarviewfixes() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        //ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
