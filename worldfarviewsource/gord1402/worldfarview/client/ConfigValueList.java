package gord1402.worldfarview.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

public class ConfigValueList extends ContainerObjectSelectionList<ConfigValueList.ConfigValueEntry> {
   public ConfigValueList(Minecraft minecraft, int width, int height, int y0, int y1, int itemHeight) {
      super(minecraft, width, height, y0, y1, itemHeight);
   }

   public void addConfigValue(ConfigValueList.AbstractConfigValue<?> configValue) {
      ConfigValueList.ConfigValueEntry entry = new ConfigValueList.ConfigValueEntry(configValue);
      configValue.setParentEntry(entry);
      this.m_7085_(entry);
   }

   public static class ConfigValueEntry extends Entry<ConfigValueList.ConfigValueEntry> {
      private final ConfigValueList.AbstractConfigValue<?> configValue;
      private final List<GuiEventListener> children = new ArrayList();
      private final List<NarratableEntry> narratables = new ArrayList();

      public ConfigValueEntry(ConfigValueList.AbstractConfigValue<?> configValue) {
         this.configValue = configValue;
      }

      public void m_6311_(GuiGraphics guiGraphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
         this.configValue.render(guiGraphics, left, top, width, height, mouseX, mouseY, isMouseOver, partialTick);
      }

      public List<? extends GuiEventListener> m_6702_() {
         return this.children;
      }

      public List<? extends NarratableEntry> m_142437_() {
         return this.narratables;
      }

      public boolean m_6375_(double mouseX, double mouseY, int button) {
         this.configValue.onClick(mouseX, mouseY);
         return super.m_6375_(mouseX, mouseY, button) || this.configValue.mouseClicked(mouseX, mouseY, button);
      }
   }

   public abstract static class AbstractConfigValue<T> {
      protected final Component label;
      protected final ConfigValue<T> configValue;
      protected ConfigValueList.ConfigValueEntry parentEntry;

      public AbstractConfigValue(Component label, ConfigValue<T> configValue) {
         this.label = label;
         this.configValue = configValue;
      }

      public void setParentEntry(ConfigValueList.ConfigValueEntry entry) {
         this.parentEntry = entry;
      }

      public abstract void render(GuiGraphics var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, float var9);

      public abstract void onClick(double var1, double var3);

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         return false;
      }
   }

   public static class IntegerConfigValue extends ConfigValueList.AbstractConfigValue<Integer> {
      private final int min;
      private final int max;
      private EditBox textField;

      public IntegerConfigValue(Component label, IntValue configValue, int min, int max) {
         super(label, configValue);
         this.min = min;
         this.max = max;
      }

      public void render(GuiGraphics guiGraphics, int x, int y, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
         if (this.textField == null) {
            this.textField = new EditBox(Minecraft.m_91087_().f_91062_, x + width - 100, y, 80, 20, Component.m_237113_(String.valueOf(this.configValue.get())));
            this.textField.m_94144_(String.valueOf(this.configValue.get()));
            this.textField.m_94151_((value) -> {
               try {
                  int intValue = Integer.parseInt(value);
                  int clamped = Mth.m_14045_(intValue, this.min, this.max);
                  if (intValue == clamped) {
                     this.configValue.set(intValue);
                  } else {
                     this.textField.m_94144_(String.valueOf(clamped));
                  }
               } catch (NumberFormatException var4) {
               }

            });
            if (this.parentEntry != null) {
               this.parentEntry.children.add(this.textField);
               this.parentEntry.narratables.add(this.textField);
            }
         }

         guiGraphics.m_280430_(Minecraft.m_91087_().f_91062_, this.label, x + 10, y + 6, 16777215);
         this.textField.m_88315_(guiGraphics, mouseX, mouseY, partialTick);
      }

      public void onClick(double mouseX, double mouseY) {
         if (this.textField != null) {
            this.textField.m_6375_(mouseX, mouseY, 0);
         }

      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         return this.textField != null && this.textField.m_6375_(mouseX, mouseY, button);
      }
   }
}
