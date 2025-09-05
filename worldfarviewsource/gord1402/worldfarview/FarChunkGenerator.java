package gord1402.worldfarview;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

public abstract class FarChunkGenerator {
   public abstract void init(ChunkGenerator var1, ServerLevel var2);

   public abstract int getHeightAt(int var1, int var2);

   public abstract int getHexColorAt(int var1, int var2, int var3);
}
