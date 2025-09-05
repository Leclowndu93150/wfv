package gord1402.worldfarview.network;

import gord1402.worldfarview.config.ServerConfig;
import gord1402.worldfarview.server.FarPlaneManager;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent.Context;

public record PacketRequestLODUpdate(int lodIndex, int centerX, int centerZ, int resolution, int size) {
   public PacketRequestLODUpdate(int lodIndex, int centerX, int centerZ, int resolution, int size) {
      this.lodIndex = lodIndex;
      this.centerX = centerX;
      this.centerZ = centerZ;
      this.resolution = resolution;
      this.size = size;
   }

   public static void encode(PacketRequestLODUpdate pkt, FriendlyByteBuf buf) {
      buf.writeInt(pkt.lodIndex);
      buf.writeInt(pkt.centerX);
      buf.writeInt(pkt.centerZ);
      buf.writeInt(pkt.resolution);
      buf.writeInt(pkt.size);
   }

   public static PacketRequestLODUpdate decode(FriendlyByteBuf buf) {
      int lodIndex = buf.readInt();
      int centerX = buf.readInt();
      int centerZ = buf.readInt();
      int resolution = buf.readInt();
      int size = buf.readInt();
      return new PacketRequestLODUpdate(lodIndex, centerX, centerZ, resolution, size);
   }

   public static void handle(PacketRequestLODUpdate pkt, Supplier<Context> ctx) {
      ServerPlayer player = ((Context)ctx.get()).getSender();
      ServerLevel level = player.m_284548_();
      if ((Boolean)ServerConfig.USE_CLIENT_SIDE_GENERATION.get()) {
         ((Context)ctx.get()).enqueueWork(() -> {
            FarPlaneManager.sendServerConfigTo(player, level);
         });
      } else {
         FarPlaneManager.generate2Client(player, level, pkt.lodIndex, pkt.centerX, pkt.centerZ, pkt.resolution, pkt.size);
      }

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
}
