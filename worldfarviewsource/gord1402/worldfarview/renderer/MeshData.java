package gord1402.worldfarview.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.util.Objects;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;

public class MeshData {
   private final VertexBuffer vertexBuffer;
   private boolean valid;

   public MeshData(VertexBuffer buffer) {
      this.vertexBuffer = buffer;
      this.valid = true;
   }

   public void render(Matrix4f pose, Matrix4f projection) {
      if (this.valid) {
         this.vertexBuffer.m_85921_();
         this.vertexBuffer.m_253207_(pose, projection, (ShaderInstance)Objects.requireNonNull(RenderSystem.getShader()));
         VertexBuffer.m_85931_();
      }
   }

   public void close() {
      if (this.valid) {
         VertexBuffer var10000 = this.vertexBuffer;
         Objects.requireNonNull(var10000);
         RenderSystem.recordRenderCall(var10000::close);
         this.valid = false;
      }

   }

   public boolean isValid() {
      return this.valid && this.vertexBuffer != null;
   }
}
