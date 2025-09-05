package com.leclowndu93150.worldfarviewfixes.mixin;

import com.leclowndu93150.worldfarviewfixes.config.Config;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WorldFarPlaneClient.class, remap = false)
public class WorldFarPlaneClientMixin {

    @Shadow
    private static int START_SIZE;

    @Inject(method = "initLODs", at = @At("HEAD"))
    private static void adjustStartSizeForRenderDistance(CallbackInfo ci) {
        if (Config.AUTO_FIT_RENDER_DISTANCE.get()) {
            Minecraft mc = Minecraft.getInstance();
            int renderDistance = mc.options.renderDistance().get();

            if (renderDistance <= 16) {
                START_SIZE = 512;
            } else if (renderDistance <= 32) {
                START_SIZE = 1024;
            } else {
                START_SIZE = 2048;
            }
        }
    }

    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lgord1402/worldfarview/client/WorldFarPlaneClient;requestLODUpdate(DD)V"),
            index = 0
    )
    private static double adjustPlayerXForMeshStart(double playerX) {
        if (Config.AUTO_FIT_RENDER_DISTANCE.get() || Config.MESH_START_DISTANCE.get() > 0) {
            return playerX;
        }
        return playerX;
    }
}