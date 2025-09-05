package gord1402.worldfarview.config;

import gord1402.worldfarview.client.WorldFarPlaneClient;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber(
   modid = "worldfarview",
   bus = Bus.MOD
)
public class Config {
   private static final Builder BUILDER = new Builder();
   public static final IntValue LOD0_START_SIZE;
   public static final int LOD0_START_SIZE_MIN = 128;
   public static final int LOD0_START_SIZE_MAX = 8192;
   public static final IntValue NUM_LODS;
   public static final int NUM_LODS_MIN = 1;
   public static final int NUM_LODS_MAX = 30;
   public static final IntValue RESOLUTION;
   public static final int RESOLUTION_MIN = 1;
   public static final int RESOLUTION_MAX = 500;
   public static ForgeConfigSpec SPEC;

   private static boolean validateItemName(Object obj) {
      boolean var10000;
      if (obj instanceof String) {
         String itemName = (String)obj;
         if (ForgeRegistries.ITEMS.containsKey(new ResourceLocation(itemName))) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   @SubscribeEvent
   static void onLoad(ModConfigEvent event) {
   }

   public static void update() {
      WorldFarPlaneClient.loadConfig();
      WorldFarPlaneClient.initLODs();
   }

   static {
      BUILDER.push("Client Settings");
      LOD0_START_SIZE = BUILDER.comment("The starting size for LOD0 (default: 1024)").defineInRange("lod0StartSize", 1024, 128, 8192);
      NUM_LODS = BUILDER.comment("Number of LOD levels (default: 3)").defineInRange("numLods", 3, 1, 30);
      RESOLUTION = BUILDER.comment("Resolution parameter (default: 20)").defineInRange("resolution", 20, 1, 500);
      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
