package gord1402.worldfarview.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "worldfarview",
   bus = Bus.MOD
)
public class ServerConfig {
   public static final Builder BUILDER = new Builder();
   public static final ForgeConfigSpec SPEC;
   public static final BooleanValue USE_CLIENT_SIDE_GENERATION;
   public static final IntValue SERVER_MAX_RESOLUTION;
   public static final IntValue SERVER_MAX_LOD_LEVEL;

   static {
      BUILDER.push("Server Settings");
      USE_CLIENT_SIDE_GENERATION = BUILDER.comment("If true server will send information about generator and seed for client side world generation. Otherwise LOD's will be generated on server.").define("clientSide", false);
      SERVER_MAX_RESOLUTION = BUILDER.comment("If server side generation it will cancel any generation request's that have more then this resolution.").defineInRange("maxResolution", 400, 0, 1000);
      SERVER_MAX_LOD_LEVEL = BUILDER.comment("If server side generation it will cancel any generation request's that have more then this lod level.").defineInRange("maxLevel", 30, 0, 30);
      BUILDER.pop();
      SPEC = BUILDER.build();
   }
}
