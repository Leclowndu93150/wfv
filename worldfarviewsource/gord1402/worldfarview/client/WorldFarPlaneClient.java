package gord1402.worldfarview.client;

import gord1402.worldfarview.FarPlaneLOD;
import gord1402.worldfarview.config.Config;
import gord1402.worldfarview.network.ModNetworking;
import gord1402.worldfarview.network.PacketLODUpdate;
import gord1402.worldfarview.network.PacketRequestLODUpdate;
import gord1402.worldfarview.network.PacketRequestServerConfiguration;
import gord1402.worldfarview.network.PacketServerConfiguration;
import gord1402.worldfarview.network.SerializableFarChunkGenerator;
import gord1402.worldfarview.registry.FarChunkGenerators;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class WorldFarPlaneClient {
   private static int START_SIZE = 1024;
   private static int NUM_LODS = 3;
   private static int RESOLUTION = 20;
   private static FarPlaneLOD[] lods;
   private static final Deque<Integer> lodsUpdateQueue;
   private static final Deque<Component> messagesQueue;
   private static int duringUpdate;
   private static int tickTimer;
   private static boolean clientSideGeneration;
   private static ClientFarChunkGenerator clientChunkGenerator;
   private static long clientSeed;
   private static final ExecutorService executor;
   public static boolean disabled;
   public static boolean configDirty;

   public static void loadConfig() {
      START_SIZE = (Integer)Config.LOD0_START_SIZE.get();
      NUM_LODS = (Integer)Config.NUM_LODS.get();
      RESOLUTION = (Integer)Config.RESOLUTION.get();
      clear();
      lods = new FarPlaneLOD[NUM_LODS];
      disabled = false;
      if (Minecraft.m_91087_().m_91403_() != null) {
         ModNetworking.CHANNEL.sendToServer(new PacketRequestServerConfiguration());
      }

   }

   public static void onServerConfig(PacketServerConfiguration pkt) {
      clientSideGeneration = pkt.clientSideGeneration();
      if (clientSideGeneration) {
         SerializableFarChunkGenerator<ClientFarChunkGenerator> farChunkGenerator = FarChunkGenerators.getClient(pkt.chunkGeneratorType);
         if (farChunkGenerator == null) {
            messagesQueue.add(Component.m_237113_("Client side generation is turned on on server side, but client doesn't support this chunk generator!").m_130940_(ChatFormatting.RED));
            messagesQueue.add(Component.m_237113_("Probably " + pkt.chunkGeneratorType.toString() + " not support WorldFarView client side generation.").m_130940_(ChatFormatting.GOLD));
            processMessages();
            disabled = true;
         } else {
            clientChunkGenerator = (ClientFarChunkGenerator)farChunkGenerator.readNBT(pkt.configData);
            clientSeed = pkt.seed;
            disabled = false;
         }
      }

   }

   public static void generationError(Component message) {
      messagesQueue.add(Component.m_237113_("Server responded with error message:"));
      messagesQueue.add(message);
      messagesQueue.add(Component.m_237113_("Client disabled. Fix error to enable it back (Open and close WorldFarView config screen to try again)."));
      processMessages();
      disabled = true;
      duringUpdate = -1;
   }

   public static void clear() {
      FarPlaneLOD[] var0 = lods;
      int var1 = var0.length;

      for(int var2 = 0; var2 < var1; ++var2) {
         FarPlaneLOD lod = var0[var2];
         if (lod != null) {
            lod.close();
         }
      }

   }

   private static void processMessages() {
      Minecraft minecraft = Minecraft.m_91087_();
      if (minecraft.f_91074_ != null) {
         while(!messagesQueue.isEmpty()) {
            minecraft.f_91074_.m_5661_((Component)messagesQueue.pop(), false);
         }
      }

   }

   public static void initLODs() {
      lodsUpdateQueue.clear();

      for(int i = 0; i < NUM_LODS; ++i) {
         int size = (int)Math.pow(2.0D, (double)i) * START_SIZE;
         if (lods[i] != null) {
            lods[i].close();
         }

         lods[i] = new FarPlaneLOD(i, RESOLUTION, size);
         lodsUpdateQueue.add(i);
      }

   }

   public static void requestLODUpdate(double playerX, double playerZ) {
      if (!lodsUpdateQueue.isEmpty() && !disabled) {
         if (clientSideGeneration && clientChunkGenerator == null) {
            disabled = true;
         } else {
            int index = (Integer)lodsUpdateQueue.pop();
            FarPlaneLOD lod = lods[index];
            if (!clientSideGeneration) {
               ModNetworking.CHANNEL.sendToServer(new PacketRequestLODUpdate(lod.getLodIndex(), (int)playerX, (int)playerZ, lod.getResolution(), lod.getSize()));
            } else {
               executor.submit(() -> {
                  PacketLODUpdate pkt = FarPlaneLOD.generateOnClient(clientChunkGenerator, clientSeed, lod.getLodIndex(), (int)playerX, (int)playerZ, lod.getResolution(), lod.getSize());
                  updateLOD(pkt.lodIndex(), pkt.centerX(), pkt.centerZ(), pkt.resolution(), pkt.size(), pkt.heightMap(), pkt.colorMap());
               });
            }

            duringUpdate = index;
         }
      }
   }

   public static void updateLOD(int lodIndex, int centerX, int centerZ, int resolution, int size, int[] heightMapFlat, int[] colorMap) {
      if (lodIndex == duringUpdate) {
         duringUpdate = -1;
      }

      lods[lodIndex].setHeightMap(heightMapFlat);
      lods[lodIndex].setColorMap(colorMap);
      lods[lodIndex].centerX = centerX;
      lods[lodIndex].centerZ = centerZ;
      lods[lodIndex].markDirty();
   }

   private static boolean updateTimer() {
      ++tickTimer;
      if (tickTimer >= 20) {
         tickTimer = 0;
         return true;
      } else {
         return false;
      }
   }

   public static void tick(double playerX, double playerZ) {
      if (configDirty && Minecraft.m_91087_().m_91403_() != null) {
         ModNetworking.CHANNEL.sendToServer(new PacketRequestServerConfiguration());
         configDirty = false;
      }

      if (!messagesQueue.isEmpty()) {
         processMessages();
      }

      if (duringUpdate == -1 && !disabled) {
         if (updateTimer()) {
            requestLODUpdate(playerX, playerZ);
            FarPlaneLOD[] var4 = lods;
            int var5 = var4.length;

            for(int var6 = 0; var6 < var5; ++var6) {
               FarPlaneLOD lod = var4[var6];
               int cx = lod.getCenterX();
               int cz = lod.getCenterZ();
               int size = lod.getSize();
               if ((Math.abs(playerX - (double)cx) > (double)size / 4.0D || Math.abs(playerZ - (double)cz) > (double)size / 4.0D) && lodsUpdateQueue.isEmpty()) {
                  lodsUpdateQueue.add(lod.getLodIndex());
               }
            }

         }
      }
   }

   public static FarPlaneLOD[] getLods() {
      return lods;
   }

   static {
      lods = new FarPlaneLOD[NUM_LODS];
      lodsUpdateQueue = new ArrayDeque();
      messagesQueue = new ArrayDeque();
      duringUpdate = -1;
      tickTimer = 0;
      clientSideGeneration = false;
      executor = Executors.newFixedThreadPool(1);
      disabled = true;
      configDirty = false;
   }
}
