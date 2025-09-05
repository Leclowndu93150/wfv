package com.leclowndu93150.worldfarviewfixes.renderer;

import com.leclowndu93150.worldfarviewfixes.client.ClientEvents;
import com.leclowndu93150.worldfarviewfixes.config.Config;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import gord1402.worldfarview.FarPlaneLOD;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import gord1402.worldfarview.renderer.MeshData;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class ImprovedFarPlaneRenderer {

    public static void render(PoseStack poseStack, Camera camera, float partialTick, double fov) {
        if (WorldFarPlaneClient.disabled) {
            return;
        }

        ShaderInstance shader = ClientEvents.IMPROVED_FAR_TERRAIN_SHADER;
        if (shader == null) {
            return;
        }

        Vec3 camPos = camera.getPosition();
        Matrix4f originalProjection = RenderSystem.getProjectionMatrix();

        Matrix4f farProjection = new Matrix4f();
        float fovRad = (float) fov;
        float aspectRatio = (float) Minecraft.getInstance().getWindow().getWidth() /
                (float) Minecraft.getInstance().getWindow().getHeight();
        float near = 0.05f;
        float far = 40000000.0f;
        farProjection.setPerspective(fovRad * 0.017453292f, aspectRatio, near, far);

        RenderSystem.setProjectionMatrix(farProjection, VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
        );

        PoseStack bobStack = new PoseStack();
        bobHurt(bobStack, camera.getEntity(), partialTick);

        if (Minecraft.getInstance().options.bobView().get()) {
            bobView(bobStack, camera.getEntity(), partialTick);
        }

        bobStack.mulPose(Axis.ZP.rotationDegrees(0.0f));
        bobStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        bobStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() + 180.0f));
        bobStack.translate(-camPos.x, -camPos.y, -camPos.z);

        setupShaderUniforms(shader, camera, partialTick);

        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();

        Matrix4f matrix = bobStack.last().pose();

        FarPlaneLOD[] lods = WorldFarPlaneClient.getLods();
        if (lods != null) {
            for (FarPlaneLOD lod : lods) {
                if (lod != null && shouldRenderLOD(lod, camPos)) {
                    MeshData mesh = lod.getOrBuild();
                    if (mesh != null && mesh.isValid()) {
                        mesh.render(matrix, farProjection);
                    }
                }
            }
        }

        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.setProjectionMatrix(originalProjection, VertexSorting.DISTANCE_TO_ORIGIN);
    }

    private static void setupShaderUniforms(ShaderInstance shader, Camera camera, float partialTick) {
        Minecraft mc = Minecraft.getInstance();

        Uniform sunDirUniform = shader.getUniform("SunDirection");
        if (sunDirUniform != null) {
            float celestialAngle = camera.getEntity().level().getTimeOfDay(partialTick);
            float sunYaw = 0.0f;
            float sunPitch = (float)(Math.cos(celestialAngle * 2.0f * Math.PI) * Math.PI / 2.0);
            Vec3 sunDirection = new Vec3(
                    Math.cos(sunYaw) * Math.cos(sunPitch),
                    Math.sin(sunPitch),
                    Math.sin(sunYaw) * Math.cos(sunPitch)
            );
            sunDirUniform.set((float)sunDirection.x, (float)sunDirection.y, (float)sunDirection.z);
        }

        float renderDistance = mc.options.renderDistance().get() * 16.0f;

        Uniform fogStartUniform = shader.getUniform("CustomFogStart");
        if (fogStartUniform != null) {
            fogStartUniform.set(renderDistance * Config.CUSTOM_FOG_START.get().floatValue());
        }

        Uniform fogEndUniform = shader.getUniform("CustomFogEnd");
        if (fogEndUniform != null) {
            fogEndUniform.set(renderDistance * Config.CUSTOM_FOG_END.get().floatValue());
        }

        Uniform enableFogUniform = shader.getUniform("EnableCustomFog");
        if (enableFogUniform != null) {
            enableFogUniform.set(Config.DISABLE_VANILLA_FOG.get() ? 1.0f : 0.0f);
        }

        Uniform enableCrossfadeUniform = shader.getUniform("EnableCrossfade");
        if (enableCrossfadeUniform != null) {
            enableCrossfadeUniform.set(Config.ENABLE_CROSSFADE.get() ? 1.0f : 0.0f);
        }

        float meshStart = getMeshStartDistance();
        float crossfadeDistance = Config.CROSSFADE_DISTANCE.get().floatValue();

        Uniform crossfadeStartUniform = shader.getUniform("CrossfadeStart");
        if (crossfadeStartUniform != null) {
            crossfadeStartUniform.set(meshStart - crossfadeDistance);
        }

        Uniform crossfadeEndUniform = shader.getUniform("CrossfadeEnd");
        if (crossfadeEndUniform != null) {
            crossfadeEndUniform.set(meshStart);
        }
    }

    private static boolean shouldRenderLOD(FarPlaneLOD lod, Vec3 camPos) {
        if (lod.getLodIndex() == 0 && (Config.AUTO_FIT_RENDER_DISTANCE.get() || Config.MESH_START_DISTANCE.get() > 0)) {
            double distanceToCenter = Math.sqrt(
                    Math.pow(camPos.x - lod.centerX, 2) +
                            Math.pow(camPos.z - lod.centerZ, 2)
            );

            float meshStartDistance = getMeshStartDistance();
            return distanceToCenter >= meshStartDistance - lod.getSize() / 2;
        }
        return true;
    }

    private static float getMeshStartDistance() {
        Minecraft mc = Minecraft.getInstance();
        if (Config.AUTO_FIT_RENDER_DISTANCE.get() || Config.MESH_START_DISTANCE.get() == 0) {
            return mc.options.renderDistance().get() * 16.0f;
        } else {
            return Config.MESH_START_DISTANCE.get().floatValue();
        }
    }

    private static void bobHurt(PoseStack poseStack, Entity cameraEntity, float partialTick) {
        if (cameraEntity instanceof LivingEntity livingEntity) {
            float f = (float)livingEntity.hurtTime - partialTick;

            if (livingEntity.isDeadOrDying()) {
                float f3 = Math.min((float)livingEntity.deathTime + partialTick, 20.0f);
                poseStack.mulPose(Axis.ZP.rotationDegrees(40.0f - 8000.0f / (f3 + 200.0f)));
            }

            if (f < 0.0f) {
                return;
            }

            f /= (float)livingEntity.hurtDuration;
            f = Mth.sin(f * f * f * f * (float)Math.PI);
            float f3 = livingEntity.getHurtDir();
            poseStack.mulPose(Axis.YP.rotationDegrees(-f3));
            float f2 = (float)((double)(-f) * 14.0 * Minecraft.getInstance().options.damageTiltStrength().get());
            poseStack.mulPose(Axis.ZP.rotationDegrees(f2));
            poseStack.mulPose(Axis.YP.rotationDegrees(f3));
        }
    }

    private static void bobView(PoseStack poseStack, Entity cameraEntity, float partialTick) {
        if (cameraEntity instanceof Player player) {
            float f = player.walkDist - player.walkDistO;
            float f1 = -(player.walkDist + f * partialTick);
            float f2 = Mth.lerp(partialTick, player.oBob, player.bob);
            poseStack.translate(Mth.sin(f1 * (float)Math.PI) * f2 * 0.5f,
                    -Math.abs(Mth.cos(f1 * (float)Math.PI) * f2), 0.0f);
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(f1 * (float)Math.PI) * f2 * 3.0f));
            poseStack.mulPose(Axis.XP.rotationDegrees(Math.abs(Mth.cos(f1 * (float)Math.PI - 0.2f) * f2) * 5.0f));
        }
    }
}