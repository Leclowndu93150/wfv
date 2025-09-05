package gord1402.worldfarview.network;

import gord1402.worldfarview.WorldFarView;
import gord1402.worldfarview.client.ClientFarChunkGenerator;
import gord1402.worldfarview.client.WorldFarPlaneClient;
import gord1402.worldfarview.mixin.ChunkGeneratorAccessor;
import gord1402.worldfarview.registry.FarChunkGenerators;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.network.NetworkEvent.Context;

public class PacketServerConfiguration {
   public final boolean clientSideGeneration;
   public final CompoundTag configData;
   public final ResourceLocation chunkGeneratorType;
   public final Long seed;

   public PacketServerConfiguration(boolean clientSideGeneration, ChunkGenerator generator, Long seed) {
      this.clientSideGeneration = clientSideGeneration;
      if (clientSideGeneration) {
         this.chunkGeneratorType = BuiltInRegistries.f_256914_.m_7981_(((ChunkGeneratorAccessor)generator).callCodec());
         this.configData = new CompoundTag();
         SerializableFarChunkGenerator<ClientFarChunkGenerator> farChunkGenerator = FarChunkGenerators.getClient(this.chunkGeneratorType);
         if (farChunkGenerator == null) {
            WorldFarView.LOGGER.error("Client side generation enabled for unsupported chunk generator!");
         } else {
            farChunkGenerator.writeNBT(generator, this.configData);
         }

         this.seed = seed;
      } else {
         this.configData = null;
         this.chunkGeneratorType = null;
         this.seed = null;
      }

   }

   public PacketServerConfiguration(boolean clientSideGeneration, CompoundTag configData, ResourceLocation chunkGeneratorType, Long seed) {
      this.clientSideGeneration = clientSideGeneration;
      this.configData = configData;
      this.chunkGeneratorType = chunkGeneratorType;
      this.seed = seed;
   }

   public static void encode(PacketServerConfiguration pkt, FriendlyByteBuf buf) {
      buf.writeBoolean(pkt.clientSideGeneration);
      if (pkt.clientSideGeneration) {
         buf.m_130085_(pkt.chunkGeneratorType);
         buf.m_130079_(pkt.configData);
         buf.writeLong(pkt.seed);
      }

   }

   public static PacketServerConfiguration decode(FriendlyByteBuf buf) {
      boolean clientSideGeneration = buf.readBoolean();
      if (clientSideGeneration) {
         ResourceLocation chunkGeneratorType = buf.m_130281_();
         CompoundTag configData = buf.m_130260_();
         long seed = buf.readLong();
         return new PacketServerConfiguration(true, configData, chunkGeneratorType, seed);
      } else {
         return new PacketServerConfiguration(false, (CompoundTag)null, (ResourceLocation)null, (Long)null);
      }
   }

   public static void handle(PacketServerConfiguration pkt, Supplier<Context> ctx) {
      ((Context)ctx.get()).enqueueWork(() -> {
         WorldFarPlaneClient.onServerConfig(pkt);
      });
      ((Context)ctx.get()).setPacketHandled(true);
   }

   public boolean clientSideGeneration() {
      return this.clientSideGeneration;
   }
}
