package com.boryaaddon.client;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;

public final class BoryaSettingsScreen extends Screen {
   private static final int PANEL_W = 372;
   private static final int PANEL_H = 242;
   private final Screen parent;
   private Button toggle4thWallBtn;

   public BoryaSettingsScreen(Screen var1) {
      super(Component.literal("Моды и 4-я стена"));
      this.parent = var1;
   }

   protected void init() {
      super.init();
      int var1 = (this.width - 372) / 2;
      int var2 = (this.height - 242) / 2;
      this.toggle4thWallBtn = (Button)this.addRenderableWidget(Button.builder(buildToggleLabel(), var0 -> {
         boolean var1x = !BoryaFourthWallConfig.isEnabled();
         BoryaFourthWallConfig.setChoice(var1x);
         var0.setMessage(buildToggleLabel());
      }).bounds(var1 + 16, var2 + 44, 224, 20).build());
      this.addRenderableWidget(Button.builder(Component.literal("Окно согласия..."), var1x -> {
         if (this.minecraft != null) {
            this.minecraft.setScreen(new BoryaFourthWallConsentScreen(this));
         }
      }).bounds(var1 + 246, var2 + 44, 110, 20).build());
      short var3 = 148;
      this.addRenderableWidget(
         Button.builder(Component.literal("Готово"), var1x -> this.onClose())
            .bounds(var1 + (372 - var3) / 2, var2 + 242 - 30, var3, 20)
            .build()
      );
   }

   private static Component buildToggleLabel() {
      return BoryaFourthWallConfig.isEnabled()
         ? Component.literal("4-я стена (процессы): §aВКЛ")
         : Component.literal("4-я стена (процессы): §7ВЫКЛ");
   }

   public void onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }

   private static void fillChamfered(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.fill(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.fill(var1 + 1, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.fillGradient(var1, var2 + 2, var3, var4 - 2, var5, var6);
      var0.fill(var1 + 1, var4 - 2, var3 - 1, var4 - 1, var6);
      var0.fill(var1 + 2, var4 - 1, var3 - 2, var4, var6);
   }

   private static void outlineChamfered(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.fill(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.fill(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var5);
      var0.fill(var3 - 2, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.fill(var1, var2 + 2, var1 + 1, var4 - 2, var6);
      var0.fill(var3 - 1, var2 + 2, var3, var4 - 2, var6);
      var0.fill(var1 + 1, var4 - 2, var1 + 2, var4 - 1, var7);
      var0.fill(var3 - 2, var4 - 2, var3 - 1, var4 - 1, var7);
      var0.fill(var1 + 2, var4 - 1, var3 - 2, var4, var7);
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      try {
         super.renderBackground(var1, var2, var3, var4);
      } catch (Throwable var17) {
      }

      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      int var6 = var5 ? -6363905 : -997787;
      var1.fillGradient(0, 0, this.width, this.height, 1846086159, -1677326581);
      int var7 = (this.width - 372) / 2;
      int var8 = (this.height - 242) / 2;
      fillChamfered(var1, var7 - 4, var8 - 2, var7 + 372 + 4, var8 + 242 + 6, 637534208, 939524096);
      fillChamfered(var1, var7 - 2, var8 - 1, var7 + 372 + 2, var8 + 242 + 3, 1140850688, 1426063360);
      fillChamfered(var1, var7, var8, var7 + 372, var8 + 242, -334096353, -233828073);
      var1.fillGradient(var7 + 2, var8 + 1, var7 + 372 - 2, var8 + 38, var5 ? 411752703 : 352311403, 1447967);
      outlineChamfered(var1, var7, var8, var7 + 372, var8 + 242, var5 ? -1717639937 : -1998208663, 922746879, 620756991);
      var1.drawString(this.font, "Моды и 4-я стена", var7 + 16, var8 + 14, -854793, true);
      String var9 = "Боря · 2.9.4";
      var1.drawString(this.font, var9, var7 + 372 - 16 - this.font.width(var9), var8 + 14, var6, false);
      var1.fill(var7 + 16, var8 + 32, var7 + 372 - 16, var8 + 33, 587202559);
      int var10 = var8 + 74;
      int var11 = var8 + 242 - 40;
      fillChamfered(var1, var7 + 16, var10, var7 + 372 - 16, var11, 2047544336, -1979119090);
      outlineChamfered(var1, var7 + 16, var10, var7 + 372 - 16, var11, 587202559, 419430399, 352321535);
      var1.drawString(this.font, "Подключённые моды (опционально)", var7 + 24, var10 + 8, -2301204, true);
      List var12 = BoryaModCompatHelper.getCompatEntries();
      int var13 = var10 + 23;

      for (BoryaModCompatHelper.CompatEntry var15 : var12) {
         if (var13 > var11 - 14) {
            break;
         }

         String var16 = (var15.loaded() ? "§a[+]§r " : "§8[-]§7 ") + var15.name() + " §8— " + var15.desc();
         var1.drawString(this.font, var16, var7 + 24, var13, -3419428, false);
         var13 += 12;
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      if (this.toggle4thWallBtn != null) {
         this.toggle4thWallBtn.setMessage(buildToggleLabel());
      }

      super.render(var1, var2, var3, var4);
   }
}
