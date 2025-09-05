package com.leclowndu93150.worldfarviewfixes.client;

import com.leclowndu93150.worldfarviewfixes.Worldfarviewfixes;
import com.leclowndu93150.worldfarviewfixes.renderer.ImprovedFarPlaneRenderer;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import gord1402.worldfarview.ModClientEvents;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(modid = Worldfarviewfixes.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientEvents {

    public static ShaderInstance IMPROVED_FAR_TERRAIN_SHADER;

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        new ResourceLocation(Worldfarviewfixes.MODID, "far_terrain"),
                        DefaultVertexFormat.POSITION_COLOR_NORMAL
                ),
                shader -> {
                    IMPROVED_FAR_TERRAIN_SHADER = shader;
                    ModClientEvents.FAR_TERRAIN_SHADER = shader;
                }
        );
    }

    @Mod.EventBusSubscriber(modid = Worldfarviewfixes.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {

        private static double FOV = 70.0;

        @SubscribeEvent
        public static void onComputeFov(ViewportEvent.ComputeFov event) {
            FOV = event.getFOV();
        }

        @SubscribeEvent
        public static void onRenderLevelStage(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                ImprovedFarPlaneRenderer.render(
                        event.getPoseStack(),
                        event.getCamera(),
                        event.getPartialTick(),
                        FOV
                );
            }
        }
    }
}