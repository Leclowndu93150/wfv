package gord1402.worldfarview;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import gord1402.worldfarview.config.Config;
import gord1402.worldfarview.renderer.FarPlaneRenderer;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.client.event.ViewportEvent.ComputeFov;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(
   value = {Dist.CLIENT},
   bus = Bus.MOD
)
public class ModClientEvents {
   public static ShaderInstance FAR_TERRAIN_SHADER;

   @SubscribeEvent
   public static void clientSetup(FMLClientSetupEvent event) {
      Config.update();
   }

   @SubscribeEvent
   public void onClientLogin(LoggingIn event) {
      WorldFarPlaneClient.configDirty = true;
   }

   @SubscribeEvent
   public static void shaderRegistry(RegisterShadersEvent event) throws IOException {
      event.registerShader(new ShaderInstance(event.getResourceProvider(), new ResourceLocation("worldfarview", "far_terrain"), DefaultVertexFormat.f_85815_), (shader) -> {
         FAR_TERRAIN_SHADER = shader;
      });
   }

   @EventBusSubscriber(
      value = {Dist.CLIENT},
      bus = Bus.FORGE
   )
   public static class ForgeEvents {
      @SubscribeEvent
      public static void onComputeFov(ComputeFov event) {
         FarPlaneRenderer.FOV = event.getFOV();
      }

      @SubscribeEvent
      public static void onRenderLevelStage(RenderLevelStageEvent event) {
         if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
            FarPlaneRenderer.render(event.getPoseStack(), event.getCamera(), event.getPartialTick());
         }

      }
   }
}
