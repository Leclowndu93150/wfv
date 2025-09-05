package gord1402.worldfarview.registry;

import gord1402.worldfarview.FarChunkGenerator;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate.Sampler;
import net.minecraft.world.level.biome.Climate.TargetPoint;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;

public class VanilaFarChunkGenerator extends FarChunkGenerator {
   ServerLevel level;
   ChunkGenerator generator;
   RandomState randomState;
   LevelHeightAccessor accessor;
   DensityFunction densityFunction;
   NoiseGeneratorSettings settings;

   public void init(ChunkGenerator generator, ServerLevel level) {
      this.randomState = level.m_7726_().m_214994_();
      this.accessor = level;
      this.level = level;
      this.generator = (NoiseBasedChunkGenerator)generator;
      this.settings = (NoiseGeneratorSettings)((NoiseBasedChunkGenerator)generator).m_224341_().m_203334_();
      this.densityFunction = this.randomState.m_224578_().f_209391_();
   }

   public int getHeightAt(int x, int z) {
      int low = this.settings.f_64444_();
      int high = this.settings.f_64444_() + this.settings.f_64439_().f_64508_();
      int result = low;

      while(low <= high) {
         int mid = low + high >>> 1;
         if (this.sampleDensity(x, mid, z) > 0.0D) {
            result = mid;
            low = mid + 1;
         } else {
            high = mid - 1;
         }
      }

      return result;
   }

   private double sampleDensity(int x, int y, int z) {
      return this.densityFunction.m_207386_(new SinglePointContext(x, y, z));
   }

   public int getHexColorAt(int x, int y, int z) {
      Holder<Biome> biome = this.generator.m_62218_().m_203407_(QuartPos.m_175400_(x), QuartPos.m_175400_(y), QuartPos.m_175400_(z), this.randomState.m_224579_());
      ResourceLocation biomeId = ((ResourceKey)biome.m_203543_().orElseThrow()).m_135782_();
      Sampler sampler = this.randomState.m_224579_();
      TargetPoint climate = sampler.m_183445_(x, y, z);
      double temperature = (double)climate.f_187003_();
      int color;
      if (y <= this.settings.f_64444_()) {
         color = 4219088;
      } else {
         String var11 = biomeId.m_135815_();
         byte var12 = -1;
         switch(var11.hashCode()) {
         case -2144081149:
            if (var11.equals("badlands")) {
               var12 = 7;
            }
            break;
         case -1335249899:
            if (var11.equals("desert")) {
               var12 = 0;
            }
            break;
         case -959033102:
            if (var11.equals("snowy_plains")) {
               var12 = 2;
            }
            break;
         case -872722127:
            if (var11.equals("snowy_slopes")) {
               var12 = 3;
            }
            break;
         case -379260720:
            if (var11.equals("windswept_hills")) {
               var12 = 5;
            }
            break;
         case 388079437:
            if (var11.equals("snowy_taiga")) {
               var12 = 1;
            }
            break;
         case 621605409:
            if (var11.equals("eroded_badlands")) {
               var12 = 8;
            }
            break;
         case 1380886805:
            if (var11.equals("frozen_peaks")) {
               var12 = 4;
            }
            break;
         case 1720855657:
            if (var11.equals("windswept_gravelly_hills")) {
               var12 = 6;
            }
            break;
         case 1872710280:
            if (var11.equals("savanna")) {
               var12 = 9;
            }
         }

         int var10000;
         switch(var12) {
         case 0:
            var10000 = 15654280;
            break;
         case 1:
         case 2:
         case 3:
         case 4:
            var10000 = 16777215;
            break;
         case 5:
         case 6:
            var10000 = 8947848;
            break;
         case 7:
         case 8:
            var10000 = 13793351;
            break;
         case 9:
            var10000 = 12433259;
            break;
         default:
            var10000 = y > 150 ? 16777215 : ((Biome)biome.m_203334_()).m_47464_((double)x, (double)z);
         }

         color = var10000;
      }

      return -16777216 | color;
   }
}
