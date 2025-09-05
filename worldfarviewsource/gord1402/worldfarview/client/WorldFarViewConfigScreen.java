package gord1402.worldfarview.client;

import gord1402.worldfarview.config.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

public class WorldFarViewConfigScreen extends Screen {
   private final Screen parentScreen;
   private final ForgeConfigSpec configSpec;
   private ConfigValueList entries;
   private Button doneButton;

   public WorldFarViewConfigScreen(Screen parent) {
      super(Component.m_237113_("World Far View Configuration"));
      this.parentScreen = parent;
      this.configSpec = Config.SPEC;
   }

   protected void m_7856_() {
      super.m_7856_();
      this.entries = new ConfigValueList(this.f_96541_, this.f_96543_, this.f_96544_, 32, this.f_96544_ - 32, 25);
      this.m_142416_(this.entries);
      this.entries.addConfigValue(new ConfigValueList.IntegerConfigValue(Component.m_237113_("LOD0 Start Size"), Config.LOD0_START_SIZE, 128, 8192));
      this.entries.addConfigValue(new ConfigValueList.IntegerConfigValue(Component.m_237113_("Number of LODs"), Config.NUM_LODS, 1, 30));
      this.entries.addConfigValue(new ConfigValueList.IntegerConfigValue(Component.m_237113_("Resolution Quality"), Config.RESOLUTION, 1, 500));
      this.doneButton = (Button)this.m_142416_(Button.m_253074_(Component.m_237113_("Done"), (button) -> {
         this.m_7379_();
      }).m_252987_(this.f_96543_ / 2 - 100, this.f_96544_ - 26, 200, 20).m_253136_());
   }

   public void m_88315_(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      this.m_280273_(guiGraphics);
      this.entries.m_88315_(guiGraphics, mouseX, mouseY, partialTicks);
      guiGraphics.m_280653_(this.f_96547_, this.f_96539_, this.f_96543_ / 2, 15, 16777215);
      super.m_88315_(guiGraphics, mouseX, mouseY, partialTicks);
   }

   public void m_7379_() {
      this.f_96541_.m_91152_(this.parentScreen);
      Config.update();
   }
}
