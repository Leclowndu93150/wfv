package gord1402.worldfarview.client;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.chunk.ChunkGenerator;

public abstract class ClientFarChunkGenerator {
   public static void writeNBT(ChunkGenerator generator, FriendlyByteBuf buf) {
   }

   public static ClientFarChunkGenerator readNBT(FriendlyByteBuf buf) {
      return null;
   }

   public abstract void init(long var1);

   public abstract int getHeightAt(int var1, int var2);

   public abstract int getHexColorAt(int var1, int var2, int var3);
}
