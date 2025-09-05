package com.leclowndu93150.worldfarviewfixes.mixin;

import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = gord1402.worldfarview.ModClientEvents.ForgeEvents.class, remap = false)
public class ModClientEventsMixin {

    /**
     * @author leclowndu93150
     * @reason Replace their render handler with our improved version
     */
    @Overwrite
    public static void onRenderLevelStage(RenderLevelStageEvent event) {

    }
}