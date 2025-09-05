package gord1402.worldfarview;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import gord1402.worldfarview.client.ClientFarChunkGenerator;
import gord1402.worldfarview.network.ModNetworking;
import gord1402.worldfarview.network.PacketLODUpdate;
import gord1402.worldfarview.registry.FarChunkGenerators;
import gord1402.worldfarview.renderer.MeshData;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

public class FarPlaneLOD {
   private final int resolution;
   private final int size;
   private int[] heightMap;
   private int[] colorMap;
   private final int lodIndex;
   public final int arraySize;
   public int centerX = 0;
   public int centerZ = 0;
   private MeshData cachedMesh;
   private boolean dirty = true;

   public void markDirty() {
      this.dirty = true;
   }

   public FarPlaneLOD(int lodIndex, int resolution, int size) {
      this.lodIndex = lodIndex;
      this.resolution = resolution;
      this.size = size;
      int arraySize = 1;

      for(int x = -size; x < size; x += size / resolution) {
         for(int z = -size; z < size; z += size / resolution) {
            if (Math.abs(x) >= size / 2 - size / resolution || Math.abs(z) >= size / 2 - size / resolution) {
               ++arraySize;
            }
         }
      }

      this.arraySize = arraySize;
      WorldFarView.LOGGER.info("LOD {} requires array {}", lodIndex, arraySize);
      this.heightMap = new int[arraySize];
      this.colorMap = new int[arraySize];
   }

   public static void generateOnServer(ServerPlayer player, ServerLevel level, int lodIndex, int centerX, int centerZ, int resolution, int size) {
      ChunkGenerator generator = level.m_7726_().m_8481_();
      FarChunkGenerator farChunkGenerator = FarChunkGenerators.getServer(generator);
      if (farChunkGenerator == null) {
         WorldFarView.LOGGER.error("Not found far chunk generator for {}", generator.getClass());
      } else {
         farChunkGenerator.init(generator, level);
         int arraySize = 1;

         int index;
         for(index = -size; index < size; index += size / resolution) {
            for(int z = -size; z < size; z += size / resolution) {
               if (Math.abs(index) >= size / 2 - size / resolution || Math.abs(z) >= size / 2 - size / resolution) {
                  ++arraySize;
               }
            }
         }

         index = 0;
         int[] flatHeightMap = new int[arraySize];
         int[] colorMap = new int[arraySize];

         for(int x = -size; x < size; x += size / resolution) {
            for(int z = -size; z < size; z += size / resolution) {
               if (Math.abs(x) >= size / 2 - size / resolution || Math.abs(z) >= size / 2 - size / resolution) {
                  int worldX = centerX + x;
                  int worldZ = centerZ + z;
                  int height = farChunkGenerator.getHeightAt(worldX, worldZ);
                  flatHeightMap[index] = height;
                  colorMap[index] = farChunkGenerator.getHexColorAt(worldX, height, worldZ);
                  ++index;
               }
            }
         }

         PacketLODUpdate pkt = new PacketLODUpdate(lodIndex, centerX, centerZ, resolution, size, flatHeightMap, colorMap);
         ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> {
            return player;
         }), pkt);
      }
   }

   public static PacketLODUpdate generateOnClient(ClientFarChunkGenerator farChunkGenerator, long seed, int lodIndex, int centerX, int centerZ, int resolution, int size) {
      farChunkGenerator.init(seed);
      int arraySize = 1;

      int index;
      for(index = -size; index < size; index += size / resolution) {
         for(int z = -size; z < size; z += size / resolution) {
            if (Math.abs(index) >= size / 2 - size / resolution || Math.abs(z) >= size / 2 - size / resolution) {
               ++arraySize;
            }
         }
      }

      index = 0;
      int[] flatHeightMap = new int[arraySize];
      int[] colorMap = new int[arraySize];

      for(int x = -size; x < size; x += size / resolution) {
         for(int z = -size; z < size; z += size / resolution) {
            if (Math.abs(x) >= size / 2 - size / resolution || Math.abs(z) >= size / 2 - size / resolution) {
               int worldX = centerX + x;
               int worldZ = centerZ + z;
               int height = farChunkGenerator.getHeightAt(worldX, worldZ);
               flatHeightMap[index] = height;
               colorMap[index] = farChunkGenerator.getHexColorAt(worldX, height, worldZ);
               ++index;
            }
         }
      }

      PacketLODUpdate pkt = new PacketLODUpdate(lodIndex, centerX, centerZ, resolution, size, flatHeightMap, colorMap);
      return pkt;
   }

   public MeshData getOrBuild() {
      return (this.dirty || this.cachedMesh == null || !this.cachedMesh.isValid()) && !this.buildMesh() ? null : this.cachedMesh;
   }

   public boolean buildMesh() {
      if (this.heightMap != null && this.colorMap != null) {
         MeshData newMesh = this.createNewMesh();
         if (newMesh != null) {
            if (this.cachedMesh != null) {
               this.cachedMesh.close();
            }

            this.cachedMesh = newMesh;
            this.dirty = false;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private MeshData createNewMesh() {
      WorldFarView.LOGGER.info("Building mesh data for {}", this.lodIndex);
      BufferBuilder bufferBuilder = Tesselator.m_85913_().m_85915_();

      try {
         int index = 0;
         int quads_count = 0;
         Map<FarPlaneLOD.Vertex, Integer> vertices = new HashMap();
         Map<FarPlaneLOD.Vertex, Integer> vertices_colors = new HashMap();
         Map<FarPlaneLOD.Vertex, Vec3> normalAccumulator = new HashMap();
         Map<FarPlaneLOD.Vertex, Integer> vertexRefCount = new HashMap();
         bufferBuilder.m_166779_(Mode.TRIANGLES, DefaultVertexFormat.f_166851_);
         int step = this.size / this.resolution;

         for(int x = -this.size; x < this.size; x += step) {
            for(int z = -this.size; z < this.size; z += step) {
               if (Math.abs(x) >= this.size / 2 - step || Math.abs(z) >= this.size / 2 - step) {
                  if (index >= this.arraySize) {
                     break;
                  }

                  int worldX = this.centerX + x;
                  int worldZ = this.centerZ + z;
                  int worldY = this.heightMap[index];
                  int color = this.colorMap[index];
                  int a = color >> 24 & 255;
                  int r = color >> 16 & 255;
                  int g = color >> 8 & 255;
                  int b = color & 255;
                  FarPlaneLOD.Vertex v0 = new FarPlaneLOD.Vertex(worldX, worldZ);
                  FarPlaneLOD.Vertex v1 = new FarPlaneLOD.Vertex(worldX - step, worldZ);
                  FarPlaneLOD.Vertex v2 = new FarPlaneLOD.Vertex(worldX, worldZ - step);
                  FarPlaneLOD.Vertex v3 = new FarPlaneLOD.Vertex(worldX - step, worldZ - step);
                  Integer y1 = (Integer)vertices.get(v1);
                  Integer y2 = (Integer)vertices.get(v2);
                  Integer y3 = (Integer)vertices.get(v3);
                  vertices.put(v0, worldY);
                  vertices_colors.put(v0, color);
                  if (y1 != null && y2 != null && y3 != null) {
                     int color1 = (Integer)vertices_colors.get(v1);
                     int a1 = color1 >> 24 & 255;
                     int r1 = color1 >> 16 & 255;
                     int g1 = color1 >> 8 & 255;
                     int b1 = color1 & 255;
                     int color2 = (Integer)vertices_colors.get(v2);
                     int a2 = color2 >> 24 & 255;
                     int r2 = color2 >> 16 & 255;
                     int g2 = color2 >> 8 & 255;
                     int b2 = color2 & 255;
                     int color3 = (Integer)vertices_colors.get(v3);
                     int a3 = color3 >> 24 & 255;
                     int r3 = color3 >> 16 & 255;
                     int g3 = color3 >> 8 & 255;
                     int b3 = color3 & 255;
                     Vec3 p0 = new Vec3((double)worldX, (double)worldY, (double)worldZ);
                     Vec3 p1 = new Vec3((double)(worldX - step), (double)y1, (double)worldZ);
                     Vec3 p2 = new Vec3((double)worldX, (double)y2, (double)(worldZ - step));
                     Vec3 edge1 = p1.m_82546_(p0);
                     Vec3 edge2 = p2.m_82546_(p0);
                     Vec3 normal1 = edge1.m_82537_(edge2).m_82541_();
                     addNormal(normalAccumulator, vertexRefCount, v0, normal1);
                     addNormal(normalAccumulator, vertexRefCount, v1, normal1);
                     addNormal(normalAccumulator, vertexRefCount, v2, normal1);
                     Vec3 p3 = new Vec3((double)(worldX - step), (double)y3, (double)(worldZ - step));
                     Vec3 edge3 = p3.m_82546_(p1);
                     Vec3 edge4 = p2.m_82546_(p1);
                     Vec3 normal2 = edge3.m_82537_(edge4).m_82541_();
                     addNormal(normalAccumulator, vertexRefCount, v1, normal2);
                     addNormal(normalAccumulator, vertexRefCount, v3, normal2);
                     addNormal(normalAccumulator, vertexRefCount, v2, normal2);
                     Vec3 n0 = getSmoothNormal(normalAccumulator, vertexRefCount, v0);
                     Vec3 n1 = getSmoothNormal(normalAccumulator, vertexRefCount, v1);
                     Vec3 n2 = getSmoothNormal(normalAccumulator, vertexRefCount, v2);
                     Vec3 n3 = getSmoothNormal(normalAccumulator, vertexRefCount, v3);
                     bufferBuilder.m_5483_((double)worldX, (double)worldY, (double)worldZ).m_6122_(r, g, b, a).m_5601_((float)(-n0.f_82479_), (float)(-n0.f_82480_), (float)(-n0.f_82481_)).m_5752_();
                     bufferBuilder.m_5483_((double)(worldX - step), (double)y1, (double)worldZ).m_6122_(r1, g1, b1, a1).m_5601_((float)(-n1.f_82479_), (float)(-n1.f_82480_), (float)(-n1.f_82481_)).m_5752_();
                     bufferBuilder.m_5483_((double)worldX, (double)y2, (double)(worldZ - step)).m_6122_(r2, g2, b2, a2).m_5601_((float)(-n2.f_82479_), (float)(-n2.f_82480_), (float)(-n2.f_82481_)).m_5752_();
                     bufferBuilder.m_5483_((double)(worldX - step), (double)y1, (double)worldZ).m_6122_(r1, g1, b1, a1).m_5601_((float)(-n1.f_82479_), (float)(-n1.f_82480_), (float)(-n1.f_82481_)).m_5752_();
                     bufferBuilder.m_5483_((double)(worldX - step), (double)y3, (double)(worldZ - step)).m_6122_(r3, g3, b3, a3).m_5601_((float)(-n3.f_82479_), (float)(-n3.f_82480_), (float)(-n3.f_82481_)).m_5752_();
                     bufferBuilder.m_5483_((double)worldX, (double)y2, (double)(worldZ - step)).m_6122_(r2, g2, b2, a2).m_5601_((float)(-n2.f_82479_), (float)(-n2.f_82480_), (float)(-n2.f_82481_)).m_5752_();
                     ++quads_count;
                  }

                  ++index;
               }
            }
         }

         if (quads_count > 0) {
            RenderedBuffer renderedBuffer = bufferBuilder.m_231175_();
            VertexBuffer vertexBuffer = new VertexBuffer(Usage.DYNAMIC);
            vertexBuffer.m_85921_();
            vertexBuffer.m_231221_(renderedBuffer);
            VertexBuffer.m_85931_();
            return new MeshData(vertexBuffer);
         } else {
            return null;
         }
      } catch (Exception var55) {
         bufferBuilder.m_85730_();
         WorldFarView.LOGGER.error("Failed to create mesh", var55);
         return null;
      }
   }

   private static void addNormal(Map<FarPlaneLOD.Vertex, Vec3> accumulator, Map<FarPlaneLOD.Vertex, Integer> refCount, FarPlaneLOD.Vertex v, Vec3 normal) {
      accumulator.merge(v, normal, Vec3::m_82549_);
      refCount.merge(v, 1, Integer::sum);
   }

   private static Vec3 getSmoothNormal(Map<FarPlaneLOD.Vertex, Vec3> accumulator, Map<FarPlaneLOD.Vertex, Integer> refCount, FarPlaneLOD.Vertex v) {
      Vec3 raw = (Vec3)accumulator.getOrDefault(v, new Vec3(0.0D, 1.0D, 0.0D));
      int count = (Integer)refCount.getOrDefault(v, 1);
      return raw.m_82490_(1.0D / (double)count).m_82541_();
   }

   public int[] getHeightMap() {
      return this.heightMap;
   }

   public void setHeightMap(int[] heightMap) {
      this.heightMap = heightMap;
   }

   public int[] getColorMap() {
      return this.colorMap;
   }

   public void setColorMap(int[] colorMap) {
      this.colorMap = colorMap;
   }

   public int getLodIndex() {
      return this.lodIndex;
   }

   public int getSize() {
      return this.size;
   }

   public int getResolution() {
      return this.resolution;
   }

   public int getCenterX() {
      return this.centerX;
   }

   public int getCenterZ() {
      return this.centerZ;
   }

   public void close() {
      if (this.cachedMesh != null) {
         this.cachedMesh.close();
      }

   }

   static record Vertex(int x, int z) {
      Vertex(int x, int z) {
         this.x = x;
         this.z = z;
      }

      public int x() {
         return this.x;
      }

      public int z() {
         return this.z;
      }
   }
}
