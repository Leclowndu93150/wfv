package com.leclowndu93150.worldfarviewfixes.mixin;

import net.minecraftforge.client.event.RegisterShadersEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = gord1402.worldfarview.ModClientEvents.class, remap = false)
class ModClientEventsShaderMixin {

    /**
     * @author leclowndu93150
     * @reason Replace their shader registration with our own
     */
    @Overwrite
    public static void shaderRegistry(RegisterShadersEvent event) {

    }
}