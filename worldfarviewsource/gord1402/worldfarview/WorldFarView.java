package gord1402.worldfarview;

import com.mojang.logging.LogUtils;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import gord1402.worldfarview.client.WorldFarViewConfigScreen;
import gord1402.worldfarview.config.Config;
import gord1402.worldfarview.config.ServerConfig;
import gord1402.worldfarview.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.PlayerTickEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod("worldfarview")
public class WorldFarView {
   public static final String MODID = "worldfarview";
   public static final Logger LOGGER = LogUtils.getLogger();

   public WorldFarView() {
      IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
      modEventBus.addListener(this::commonSetup);
      MinecraftForge.EVENT_BUS.register(this);
      ModLoadingContext.get().registerConfig(Type.CLIENT, Config.SPEC);
      ModLoadingContext.get().registerConfig(Type.SERVER, ServerConfig.SPEC);
      ModLoadingContext.get().registerExtensionPoint(ConfigScreenFactory.class, () -> {
         return new ConfigScreenFactory((minecraft, screen) -> {
            return new WorldFarViewConfigScreen(screen);
         });
      });
      FMLJavaModLoadingContext.get().getModEventBus().addListener(ModClientEvents::clientSetup);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(ModNetworking::register);
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
   }

   @SubscribeEvent
   public void onClientTick(PlayerTickEvent event) {
      if (event.phase == Phase.END && Minecraft.m_91087_().m_91403_() != null) {
         Player player = event.player;
         if (player != null) {
            WorldFarPlaneClient.tick(player.m_20185_(), player.m_20189_());
         }
      }
   }

   @EventBusSubscriber(
      modid = "worldfarview",
      bus = Bus.MOD,
      value = {Dist.CLIENT}
   )
   public static class ClientModEvents {
      @SubscribeEvent
      public static void onClientSetup(FMLClientSetupEvent event) {
      }
   }
}
