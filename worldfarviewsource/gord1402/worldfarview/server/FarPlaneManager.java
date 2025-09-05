package gord1402.worldfarview.server;

import gord1402.worldfarview.FarPlaneLOD;
import gord1402.worldfarview.WorldFarView;
import gord1402.worldfarview.config.ServerConfig;
import gord1402.worldfarview.network.ModNetworking;
import gord1402.worldfarview.network.PacketLODUpdateError;
import gord1402.worldfarview.network.PacketServerConfiguration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public class FarPlaneManager {
   private static final ExecutorService executor = Executors.newFixedThreadPool(5);

   public static int generate2Client(ServerPlayer player, ServerLevel level, int lodIndex, int centerX, int centerZ, int resolution, int size) {
      if (lodIndex > (Integer)ServerConfig.SERVER_MAX_LOD_LEVEL.get()) {
         return sendErrorTo(player, Component.m_237113_("LOD level exceeds server maximum (" + String.valueOf(ServerConfig.SERVER_MAX_LOD_LEVEL.get()) + ")"));
      } else if (resolution > (Integer)ServerConfig.SERVER_MAX_RESOLUTION.get()) {
         return sendErrorTo(player, Component.m_237113_("Resolution exceeds server maximum (" + String.valueOf(ServerConfig.SERVER_MAX_RESOLUTION.get()) + ")"));
      } else {
         executor.submit(() -> {
            try {
               FarPlaneLOD.generateOnServer(player, level, lodIndex, centerX, centerZ, resolution, size);
            } catch (Throwable var8) {
               WorldFarView.LOGGER.error("Error generating LOD {}", lodIndex, var8);
               sendErrorTo(player, Component.m_237113_("Unexpected error during generation!"));
            }

         });
         return 0;
      }
   }

   public static void sendServerConfigTo(ServerPlayer player, ServerLevel level) {
      PacketServerConfiguration pkt = new PacketServerConfiguration((Boolean)ServerConfig.USE_CLIENT_SIDE_GENERATION.get(), level.m_7726_().m_8481_(), level.m_7328_());
      ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> {
         return player;
      }), pkt);
   }

   public static int sendErrorTo(ServerPlayer player, Component message) {
      ModNetworking.CHANNEL.send(PacketDistributor.PLAYER.with(() -> {
         return player;
      }), new PacketLODUpdateError(message));
      return 0;
   }
}
