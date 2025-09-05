package gord1402.worldfarview.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class PlaneRenderer {
   public static void renderPlane(PoseStack poseStack, Camera camera) {
      Vec3 camPos = camera.m_90583_();
      Tesselator tesselator = Tesselator.m_85913_();
      BufferBuilder buffer = tesselator.m_85915_();
      poseStack.m_85836_();
      poseStack.m_85837_(-camPos.f_82479_, -camPos.f_82480_, -camPos.f_82481_);
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.setShader(GameRenderer::m_172811_);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      buffer.m_166779_(Mode.QUADS, DefaultVertexFormat.f_85815_);
      Matrix4f matrix = poseStack.m_85850_().m_252922_();
      float y = 64.0F;
      int halfSize = 5;
      float r = 0.0F;
      float g = 0.5F;
      float b = 1.0F;
      float a = 1.0F;
      buffer.m_252986_(matrix, (float)(-halfSize), y, (float)(-halfSize)).m_85950_(r, g, b, a).m_5752_();
      buffer.m_252986_(matrix, (float)(-halfSize), y, (float)halfSize).m_85950_(r, g, b, a).m_5752_();
      buffer.m_252986_(matrix, (float)halfSize, y, (float)halfSize).m_85950_(r, g, b, a).m_5752_();
      buffer.m_252986_(matrix, (float)halfSize, y, (float)(-halfSize)).m_85950_(r, g, b, a).m_5752_();
      tesselator.m_85914_();
      poseStack.m_85849_();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }
}
