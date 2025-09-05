package gord1402.worldfarview.network;

import gord1402.worldfarview.client.WorldFarPlaneClient;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public record PacketLODUpdate(int lodIndex, int centerX, int centerZ, int resolution, int size, int[] heightMap, int[] colorMap) {
   public PacketLODUpdate(int lodIndex, int centerX, int centerZ, int resolution, int size, int[] heightMap, int[] colorMap) {
      this.lodIndex = lodIndex;
      this.centerX = centerX;
      this.centerZ = centerZ;
      this.resolution = resolution;
      this.size = size;
      this.heightMap = heightMap;
      this.colorMap = colorMap;
   }

   public static void encode(PacketLODUpdate pkt, FriendlyByteBuf buf) {
      buf.writeInt(pkt.lodIndex);
      buf.writeInt(pkt.centerX);
      buf.writeInt(pkt.centerZ);
      buf.writeInt(pkt.resolution);
      buf.writeInt(pkt.size);
      buf.writeInt(pkt.heightMap.length);
      int[] var2 = pkt.heightMap;
      int var3 = var2.length;

      int var4;
      int h;
      for(var4 = 0; var4 < var3; ++var4) {
         h = var2[var4];
         buf.writeInt(h);
      }

      var2 = pkt.colorMap;
      var3 = var2.length;

      for(var4 = 0; var4 < var3; ++var4) {
         h = var2[var4];
         buf.writeInt(h);
      }

   }

   public static PacketLODUpdate decode(FriendlyByteBuf buf) {
      int lodIndex = buf.readInt();
      int centerX = buf.readInt();
      int centerZ = buf.readInt();
      int resolution = buf.readInt();
      int size = buf.readInt();
      int length = buf.readInt();
      int[] heightMap = new int[length];

      for(int i = 0; i < length; ++i) {
         heightMap[i] = buf.readInt();
      }

      int[] colorMap = new int[length];

      for(int i = 0; i < length; ++i) {
         colorMap[i] = buf.readInt();
      }

      return new PacketLODUpdate(lodIndex, centerX, centerZ, resolution, size, heightMap, colorMap);
   }

   public static void handle(PacketLODUpdate pkt, Supplier<Context> ctx) {
      ((Context)ctx.get()).enqueueWork(() -> {
         Minecraft mc = Minecraft.m_91087_();
         if (mc.f_91073_ != null) {
            WorldFarPlaneClient.updateLOD(pkt.lodIndex, pkt.centerX, pkt.centerZ, pkt.resolution, pkt.size, pkt.heightMap, pkt.colorMap);
         }
      });
      ((Context)ctx.get()).setPacketHandled(true);
   }

   public int lodIndex() {
      return this.lodIndex;
   }

   public int centerX() {
      return this.centerX;
   }

   public int centerZ() {
      return this.centerZ;
   }

   public int resolution() {
      return this.resolution;
   }

   public int size() {
      return this.size;
   }

   public int[] heightMap() {
      return this.heightMap;
   }

   public int[] colorMap() {
      return this.colorMap;
   }
}
