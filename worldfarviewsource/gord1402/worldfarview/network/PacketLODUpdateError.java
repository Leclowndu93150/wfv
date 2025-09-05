package gord1402.worldfarview.network;

import gord1402.worldfarview.client.WorldFarPlaneClient;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent.Context;

public record PacketLODUpdateError(Component message) {
   public PacketLODUpdateError(Component message) {
      this.message = message;
   }

   public static void encode(PacketLODUpdateError pkt, FriendlyByteBuf buf) {
      buf.m_130083_(pkt.message);
   }

   public static PacketLODUpdateError decode(FriendlyByteBuf buf) {
      return new PacketLODUpdateError(buf.m_130238_());
   }

   public static void handle(PacketLODUpdateError pkt, Supplier<Context> ctx) {
      ((Context)ctx.get()).enqueueWork(() -> {
         WorldFarPlaneClient.generationError(pkt.message);
      });
      ((Context)ctx.get()).setPacketHandled(true);
   }

   public Component message() {
      return this.message;
   }
}
