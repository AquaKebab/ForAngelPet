package com.boryaaddon.client;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public final class BoryaSettingsScreen extends class_437 {
   private static final int PANEL_W = 372;
   private static final int PANEL_H = 242;
   private final class_437 parent;
   private class_4185 toggle4thWallBtn;

   public BoryaSettingsScreen(class_437 var1) {
      super(class_2561.method_43470("Моды и 4-я стена"));
      this.parent = var1;
   }

   protected void method_25426() {
      super.method_25426();
      int var1 = (this.field_22789 - 372) / 2;
      int var2 = (this.field_22790 - 242) / 2;
      this.toggle4thWallBtn = (class_4185)this.method_37063(class_4185.method_46430(buildToggleLabel(), var0 -> {
         boolean var1x = !BoryaFourthWallConfig.isEnabled();
         BoryaFourthWallConfig.setChoice(var1x);
         var0.method_25355(buildToggleLabel());
      }).method_46434(var1 + 16, var2 + 44, 224, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Окно согласия..."), var1x -> {
         if (this.field_22787 != null) {
            this.field_22787.method_1507(new BoryaFourthWallConsentScreen(this));
         }
      }).method_46434(var1 + 246, var2 + 44, 110, 20).method_46431());
      short var3 = 148;
      this.method_37063(
         class_4185.method_46430(class_2561.method_43470("Готово"), var1x -> this.method_25419())
            .method_46434(var1 + (372 - var3) / 2, var2 + 242 - 30, var3, 20)
            .method_46431()
      );
   }

   private static class_2561 buildToggleLabel() {
      return BoryaFourthWallConfig.isEnabled()
         ? class_2561.method_43470("4-я стена (процессы): §aВКЛ")
         : class_2561.method_43470("4-я стена (процессы): §7ВЫКЛ");
   }

   public void method_25419() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   private static void fillChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25296(var1, var2 + 2, var3, var4 - 2, var5, var6);
      var0.method_25294(var1 + 1, var4 - 2, var3 - 1, var4 - 1, var6);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var6);
   }

   private static void outlineChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var5);
      var0.method_25294(var3 - 2, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25294(var1, var2 + 2, var1 + 1, var4 - 2, var6);
      var0.method_25294(var3 - 1, var2 + 2, var3, var4 - 2, var6);
      var0.method_25294(var1 + 1, var4 - 2, var1 + 2, var4 - 1, var7);
      var0.method_25294(var3 - 2, var4 - 2, var3 - 1, var4 - 1, var7);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var7);
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      try {
         super.method_25420(var1, var2, var3, var4);
      } catch (Throwable var17) {
      }

      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      int var6 = var5 ? -6363905 : -997787;
      var1.method_25296(0, 0, this.field_22789, this.field_22790, 1846086159, -1677326581);
      int var7 = (this.field_22789 - 372) / 2;
      int var8 = (this.field_22790 - 242) / 2;
      fillChamfered(var1, var7 - 4, var8 - 2, var7 + 372 + 4, var8 + 242 + 6, 637534208, 939524096);
      fillChamfered(var1, var7 - 2, var8 - 1, var7 + 372 + 2, var8 + 242 + 3, 1140850688, 1426063360);
      fillChamfered(var1, var7, var8, var7 + 372, var8 + 242, -334096353, -233828073);
      var1.method_25296(var7 + 2, var8 + 1, var7 + 372 - 2, var8 + 38, var5 ? 411752703 : 352311403, 1447967);
      outlineChamfered(var1, var7, var8, var7 + 372, var8 + 242, var5 ? -1717639937 : -1998208663, 922746879, 620756991);
      var1.method_51433(this.field_22793, "Моды и 4-я стена", var7 + 16, var8 + 14, -854793, true);
      String var9 = "Боря · 2.9.4";
      var1.method_51433(this.field_22793, var9, var7 + 372 - 16 - this.field_22793.method_1727(var9), var8 + 14, var6, false);
      var1.method_25294(var7 + 16, var8 + 32, var7 + 372 - 16, var8 + 33, 587202559);
      int var10 = var8 + 74;
      int var11 = var8 + 242 - 40;
      fillChamfered(var1, var7 + 16, var10, var7 + 372 - 16, var11, 2047544336, -1979119090);
      outlineChamfered(var1, var7 + 16, var10, var7 + 372 - 16, var11, 587202559, 419430399, 352321535);
      var1.method_51433(this.field_22793, "Подключённые моды (опционально)", var7 + 24, var10 + 8, -2301204, true);
      List var12 = BoryaModCompatHelper.getCompatEntries();
      int var13 = var10 + 23;

      for (BoryaModCompatHelper.CompatEntry var15 : var12) {
         if (var13 > var11 - 14) {
            break;
         }

         String var16 = (var15.loaded() ? "§a[+]§r " : "§8[-]§7 ") + var15.name() + " §8— " + var15.desc();
         var1.method_51433(this.field_22793, var16, var7 + 24, var13, -3419428, false);
         var13 += 12;
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      if (this.toggle4thWallBtn != null) {
         this.toggle4thWallBtn.method_25355(buildToggleLabel());
      }

      super.method_25394(var1, var2, var3, var4);
   }
}
