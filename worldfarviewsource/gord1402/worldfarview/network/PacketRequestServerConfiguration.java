package gord1402.worldfarview.network;

import gord1402.worldfarview.server.FarPlaneManager;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent.Context;

public record PacketRequestServerConfiguration() {
   public static void encode(PacketRequestServerConfiguration pkt, FriendlyByteBuf buf) {
   }

   public static PacketRequestServerConfiguration decode(FriendlyByteBuf buf) {
      return new PacketRequestServerConfiguration();
   }

   public static void handle(PacketRequestServerConfiguration pkt, Supplier<Context> ctx) {
      ServerPlayer player = ((Context)ctx.get()).getSender();
      ServerLevel level = player.m_284548_();
      ((Context)ctx.get()).enqueueWork(() -> {
         FarPlaneManager.sendServerConfigTo(player, level);
      });
      ((Context)ctx.get()).setPacketHandled(true);
   }
}
