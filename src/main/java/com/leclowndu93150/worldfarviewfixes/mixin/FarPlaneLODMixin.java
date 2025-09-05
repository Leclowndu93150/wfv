package com.leclowndu93150.worldfarviewfixes.mixin;

import com.leclowndu93150.worldfarviewfixes.config.Config;
import gord1402.worldfarview.FarPlaneLOD;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FarPlaneLOD.class, remap = false)
public class FarPlaneLODMixin {

    @Shadow
    private int lodIndex;

    @Shadow
    private int size;

    @Shadow
    public int centerX;

    @Shadow
    public int centerZ;

    @Inject(method = "getOrBuild", at = @At("HEAD"), cancellable = true)
    private void adjustMeshForRenderDistance(CallbackInfoReturnable<Object> cir) {
        if (lodIndex == 0) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                double playerX = mc.player.getX();
                double playerZ = mc.player.getZ();
                double distanceToCenter = Math.sqrt(
                        Math.pow(playerX - centerX, 2) + Math.pow(playerZ - centerZ, 2)
                );

                float meshStartDistance = getMeshStartDistance();

                if (distanceToCenter < meshStartDistance - size / 2) {
                    cir.setReturnValue(null);
                }
            }
        }
    }

    private float getMeshStartDistance() {
        Minecraft mc = Minecraft.getInstance();
        if (Config.AUTO_FIT_RENDER_DISTANCE.get() || Config.MESH_START_DISTANCE.get() == 0) {
            return mc.options.renderDistance().get() * 16.0f;
        } else {
            return Config.MESH_START_DISTANCE.get().floatValue();
        }
    }
}