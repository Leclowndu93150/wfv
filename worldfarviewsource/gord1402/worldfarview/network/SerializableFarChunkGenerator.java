package gord1402.worldfarview.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ChunkGenerator;

public interface SerializableFarChunkGenerator<T> {
   void writeNBT(ChunkGenerator var1, CompoundTag var2);

   T readNBT(CompoundTag var1);
}
