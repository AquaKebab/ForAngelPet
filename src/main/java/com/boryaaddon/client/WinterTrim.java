package com.boryaaddon.client;

import net.minecraft.class_156;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_442;

public final class WinterTrim {
   private static final int[] PALETTE_COLOR = new int[]{-1092784, -13736, -11741546, -10501121, -1735998};
   private static final int[] PALETTE_GOLD = new int[]{-11410, -18355, -6754, -677566};
   private static final int[] PALETTE_ICE = new int[]{-7543041, -1508609, -8410881, -5769757, -3886849};
   private static final class_2960 NORMAL = class_2960.method_60656("widget/button");
   private static final class_2960 FOCUS = class_2960.method_60656("widget/button_highlighted");

   private static int[] activePalette(int var0) {
      return switch (var0) {
         case 1 -> PALETTE_GOLD;
         case 2 -> PALETTE_ICE;
         default -> PALETTE_COLOR;
      };
   }

   private static int scaleRgb(int var0, double var1) {
      int var3 = Math.min(255, (int)Math.round((var0 >> 16 & 0xFF) * var1));
      int var4 = Math.min(255, (int)Math.round((var0 >> 8 & 0xFF) * var1));
      int var5 = Math.min(255, (int)Math.round((var0 & 0xFF) * var1));
      return var3 << 16 | var4 << 8 | var5;
   }

   private static void drawBulb(class_332 var0, int var1, int var2, int var3, int var4, double var5, boolean var7) {
      if (var3 > 0) {
         var0.method_25294(var1, var2, var1 + 1, var2 + var3, -13548483);
      }

      int var8 = var2 + var3;
      var0.method_25294(var1 - 1, var8, var1 + 2, var8 + 2, -10923970);
      var0.method_25294(var1 - 1, var8, var1 + 1, var8 + 1, -7569821);
      int var9 = var8 + 4;
      int var10 = Math.max(6, Math.min(30, (int)Math.round(10.0 + 18.0 * var5)));
      int var11 = Math.max(14, Math.min(58, (int)Math.round(20.0 + 34.0 * var5)));
      int var12 = Math.max(24, Math.min(92, (int)Math.round(34.0 + 52.0 * var5)));
      var0.method_25294(var1 - 5, var9 - 5, var1 + 6, var9 + 6, var10 << 24 | var4 & 16777215);
      var0.method_25294(var1 - 3, var9 - 3, var1 + 4, var9 + 4, var11 << 24 | var4 & 16777215);
      var0.method_25294(var1 - 2, var9 - 2, var1 + 3, var9 + 3, var12 << 24 | var4 & 16777215);
      int var13 = 0xFF000000 | scaleRgb(var4, 0.72 + 0.28 * var5);
      var0.method_25294(var1 - 1, var8 + 2, var1 + 2, var8 + 6, var13);
      var0.method_25294(var1 - 2, var8 + 3, var1 + 3, var8 + 5, var13);
      var0.method_25294(var1, var8 + 6, var1 + 1, var8 + 7, var13);
      int var14 = var7 ? -721409 : -2340;
      int var15 = var5 > 0.55 ? 255 : 184;
      var0.method_25294(var1 - 1, var8 + 3, var1, var8 + 5, var15 << 24 | var14 & 16777215);
      if (var5 > 0.75) {
         var0.method_25294(var1, var8 + 4, var1 + 1, var8 + 5, -855638017);
      }
   }

   private static void drawHorizontalSpan(
      class_332 var0, int var1, int var2, int var3, int var4, int[] var5, double var6, boolean var8, boolean var9, int var10, int var11, int var12
   ) {
      int var13 = var2 - var1;
      if (var13 >= 16) {
         int var14 = var12;
         int var15 = var13 > 130 ? 20 : 18;

         for (int var16 = 0; var16 <= var13; var16++) {
            double var17 = (double)var16 / var13;
            double var19 = 4.0 * var17 * (1.0 - var17);
            int var21 = var1 + var16;
            int var22 = var3 + (int)Math.round(var19 * var4);
            var0.method_25294(var21, var22, var21 + 1, var22 + 2, -300141779);
            var0.method_25294(var21, var22, var21 + 1, var22 + 1, -13807292);
            if ((var16 & 7) == 3) {
               var0.method_25294(var21, var22 - 1, var21 + 1, var22, -868455593);
            } else if ((var16 & 7) == 6) {
               var0.method_25294(var21, var22 + 2, var21 + 1, var22 + 3, -1155317192);
            }

            if (var16 >= 10 && var16 <= var13 - 10 && (var16 - 10) % var15 == 0) {
               var14++;
               if (var21 < var10 || var21 > var11) {
                  int var23 = var5[Math.floorMod(var14, var5.length)];
                  int var24 = 2 + var14 % 3;
                  double var25 = var8 ? 0.56 + 0.44 * (0.5 + 0.5 * Math.sin(var6 * 2.1 - var14 * 0.72)) : 0.9;
                  drawBulb(var0, var21, var22 + 1, var24, var23, var25, var9);
               }
            }
         }
      }
   }

   private static void drawSideDrape(class_332 var0, int var1, int var2, int var3, int var4, int[] var5, double var6, boolean var8, boolean var9, int var10) {
      int var11 = var4 - var3;
      if (var11 >= 28) {
         int var12 = var10;

         for (int var13 = 0; var13 <= var11; var13++) {
            double var14 = (double)var13 / var11;
            double var16 = Math.sin(var14 * Math.PI) * 5.0 + Math.sin(var14 * Math.PI * 2.0) * 1.5;
            int var18 = var1 + var2 * (int)Math.round(3.0 + var16);
            int var19 = var3 + var13;
            var0.method_25294(var18, var19, var18 + 2, var19 + 1, -585354451);
            if ((var13 & 7) == 4) {
               var0.method_25294(var18 + var2, var19, var18 + var2 + 1, var19 + 1, -1154195634);
            }

            if (var13 >= 12 && var13 <= var11 - 10 && (var13 - 12) % 24 == 0) {
               int var20 = var5[Math.floorMod(++var12, var5.length)];
               double var21 = var8 ? 0.56 + 0.44 * (0.5 + 0.5 * Math.sin(var6 * 2.0 - var12 * 0.85)) : 0.9;
               drawBulb(var0, var18 + var2 * 2, var19, 2, var20, var21, var9);
            }
         }
      }
   }

   public static void render(class_332 var0, int var1, int var2) {
      if (var1 >= 240 && var2 >= 160 && MenuDecor.garlandVisible()) {
         int var3 = MenuDecor.mode();
         boolean var4 = MenuDecor.enabled();
         boolean var5 = var3 == 2;
         int[] var6 = activePalette(var3);
         double var7 = var4 ? class_156.method_658() / 1000.0 : 0.0;
         int var9 = var1 / 2 - 44;
         int var10 = var9 - 18;
         int var11 = var9 + 18;
         var0.method_51741(() -> {
            int var10x = Math.min(var1 - 20, 174);
            var0.method_25294(0, 1, var10x, 3, -870567123);
            var0.method_25294(0, 1, var10x, 2, -584232636);
            int var11x = var1 - var10x;
            if (var11x >= 50) {
               int var12 = Math.max(2, Math.min(5, (var11x + 55) / 110));
               int var13 = var10x;
               byte var14 = 0;

               for (int var15 = 0; var15 < var12; var15++) {
                  int var16 = var15 == var12 - 1 ? var1 : var10x + var11x * (var15 + 1) / var12;
                  int var17 = (var13 + var16) / 2;
                  boolean var18 = var17 >= var10 - 36 && var17 <= var11 + 36;
                  int var19 = var18 ? 7 : (var15 == var12 - 1 ? 14 : 11 + var15 % 2 * 3);
                  drawHorizontalSpan(var0, var13, var16, 1, var19, var6, var7, var4, var5, var10, var11, var14);
                  var14 += 7;
                  var13 = var16;
               }
            }

            int var20 = Math.min(138, var2 - 46);
            drawSideDrape(var0, var1 - 2, -1, 4, var20, var6, var7, var4, var5, 31);
            byte var21 = 28;
            int var22 = Math.min(118, var2 - 46);
            if (var22 - var21 >= 36) {
               drawSideDrape(var0, 1, 1, var21, var22, var6, var7, var4, var5, 47);
            }
         });
      }
   }

   public static boolean widgetDecor() {
      if (!MenuDecor.enabled()) {
         return false;
      }

      class_437 var0 = class_310.method_1551().field_1755;
      return !(var0 instanceof class_442) && !(var0 instanceof JournalPage);
   }

   public static void tabs(class_332 var0, int var1, int var2) {
      tab(var0, 8, 68, "Релиз 2.9.6", var1, var2);
      tab(var0, 80, 88, "Настройки Бори", var1, var2);
   }

   private static void tab(class_332 var0, int var1, int var2, String var3, int var4, int var5) {
      var0.method_52706(var4 >= var1 && var4 < var1 + var2 && var5 >= 7 && var5 < 23 ? FOCUS : NORMAL, var1, 7, var2, 16);
      var0.method_25300(class_310.method_1551().field_1772, var3, var1 + var2 / 2, 11, -1);
   }
}
