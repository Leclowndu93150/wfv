package gord1402.worldfarview.renderer;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import gord1402.worldfarview.FarPlaneLOD;
import gord1402.worldfarview.ModClientEvents;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class FarPlaneRenderer {
   public static double FOV = 70.0D;

   public static void render(PoseStack poseStack, Camera camera, float partialTick) {
      if (!WorldFarPlaneClient.disabled) {
         Vec3 camPos = camera.m_90583_();
         Matrix4f originalProjection = RenderSystem.getProjectionMatrix();
         Matrix4f farProjection = new Matrix4f();
         float fov = (float)FOV;
         float aspectRatio = (float)Minecraft.m_91087_().m_91268_().m_85441_() / (float)Minecraft.m_91087_().m_91268_().m_85442_();
         float near = 0.05F;
         float far = 4.0E7F;
         farProjection.setPerspective(fov * 0.017453292F, aspectRatio, near, far);
         RenderSystem.setProjectionMatrix(farProjection, VertexSorting.f_276450_);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         PoseStack bobStack = new PoseStack();
         bobHurt(bobStack, camera.m_90592_(), partialTick);
         if ((Boolean)Minecraft.m_91087_().f_91066_.m_231830_().m_231551_()) {
            bobView(bobStack, camera.m_90592_(), partialTick);
         }

         bobStack.m_252781_(Axis.f_252403_.m_252977_(0.0F));
         bobStack.m_252781_(Axis.f_252529_.m_252977_(camera.m_90589_()));
         bobStack.m_252781_(Axis.f_252436_.m_252977_(camera.m_90590_() + 180.0F));
         bobStack.m_85837_(-camPos.f_82479_, -camPos.f_82480_, -camPos.f_82481_);
         ShaderInstance shader = ModClientEvents.FAR_TERRAIN_SHADER;
         if (shader != null) {
            Uniform sunDirUniform = shader.m_173348_("SunDirection");
            if (sunDirUniform != null) {
               float celestialAngle = camera.m_90592_().m_9236_().m_46942_(partialTick);
               float sunYaw = 0.0F;
               float sunPitch = (float)(Math.cos((double)(celestialAngle * 2.0F) * 3.141592653589793D) * 3.141592653589793D / 2.0D);
               Vec3 sunDirection = new Vec3(Math.cos((double)sunYaw) * Math.cos((double)sunPitch), Math.sin((double)sunPitch), Math.sin((double)sunYaw) * Math.cos((double)sunPitch));
               sunDirUniform.m_5889_((float)sunDirection.f_82479_, (float)sunDirection.f_82480_, (float)sunDirection.f_82481_);
            }
         }

         RenderSystem.setShader(() -> {
            return shader;
         });
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         Matrix4f matrix = bobStack.m_85850_().m_252922_();
         FarPlaneLOD[] var19 = WorldFarPlaneClient.getLods();
         int var20 = var19.length;

         for(int var21 = 0; var21 < var20; ++var21) {
            FarPlaneLOD lod = var19[var21];
            if (lod != null) {
               MeshData mesh = lod.getOrBuild();
               if (mesh != null && mesh.isValid()) {
                  mesh.render(matrix, farProjection);
               }
            }
         }

         RenderSystem.disableBlend();
         RenderSystem.enableCull();
         RenderSystem.setProjectionMatrix(originalProjection, VertexSorting.f_276450_);
      }
   }

   public static void bobHurt(PoseStack poseStack, Entity cameraEntity, float partialTick) {
      Minecraft minecraft = Minecraft.m_91087_();
      if (cameraEntity instanceof LivingEntity) {
         LivingEntity livingEntity = (LivingEntity)cameraEntity;
         float f = (float)livingEntity.f_20916_ - partialTick;
         float f3;
         if (livingEntity.m_21224_()) {
            f3 = Math.min((float)livingEntity.f_20919_ + partialTick, 20.0F);
            poseStack.m_252781_(Axis.f_252403_.m_252977_(40.0F - 8000.0F / (f3 + 200.0F)));
         }

         if (f < 0.0F) {
            return;
         }

         f /= (float)livingEntity.f_20917_;
         f = Mth.m_14031_(f * f * f * f * 3.1415927F);
         f3 = livingEntity.m_264297_();
         poseStack.m_252781_(Axis.f_252436_.m_252977_(-f3));
         float f2 = (float)((double)(-f) * 14.0D * (Double)minecraft.f_91066_.m_269326_().m_231551_());
         poseStack.m_252781_(Axis.f_252403_.m_252977_(f2));
         poseStack.m_252781_(Axis.f_252436_.m_252977_(f3));
      }

   }

   public static void bobView(PoseStack poseStack, Entity cameraEntity, float partialTick) {
      if (cameraEntity instanceof Player) {
         Player player = (Player)cameraEntity;
         float f = player.f_19787_ - player.f_19867_;
         float f1 = -(player.f_19787_ + f * partialTick);
         float f2 = Mth.m_14179_(partialTick, player.f_36099_, player.f_36100_);
         poseStack.m_252880_(Mth.m_14031_(f1 * 3.1415927F) * f2 * 0.5F, -Math.abs(Mth.m_14089_(f1 * 3.1415927F) * f2), 0.0F);
         poseStack.m_252781_(Axis.f_252403_.m_252977_(Mth.m_14031_(f1 * 3.1415927F) * f2 * 3.0F));
         poseStack.m_252781_(Axis.f_252529_.m_252977_(Math.abs(Mth.m_14089_(f1 * 3.1415927F - 0.2F) * f2) * 5.0F));
      }

   }
}
