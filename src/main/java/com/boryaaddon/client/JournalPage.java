package com.boryaaddon.client;

import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_4185.class_4241;

abstract class JournalPage extends class_437 {
   final class_437 parent;
   final String heading;
   final String subtitle;
   int x;
   int y;
   int w;
   int h;
   int curMx = -1;
   int curMy = -1;
   static final int INK = -854793;
   static final int MUTED = -6379854;

   JournalPage(class_437 var1, String var2) {
      this(var1, var2, "Боря · версия 2.9.6");
   }

   JournalPage(class_437 var1, String var2, String var3) {
      super(class_2561.method_43470(var2));
      this.parent = var1;
      this.heading = var2;
      this.subtitle = var3;
   }

   int prefWidth() {
      return 364;
   }

   int prefHeight() {
      return 178;
   }

   int boxTop() {
      return 52;
   }

   int boxBottomPad() {
      return 46;
   }

   protected void method_25426() {
      this.w = Math.min(this.prefWidth(), this.field_22789 - 20);
      this.h = Math.min(this.prefHeight(), this.field_22790 - 28);
      this.x = (this.field_22789 - this.w) / 2;
      this.y = Math.max(16, (this.field_22790 - this.h) / 2);
   }

   final void button(String var1, int var2, int var3, int var4, class_4241 var5) {
      this.method_37063(class_4185.method_46430(class_2561.method_43470(var1), var5).method_46434(this.x + var2, this.y + var3, var4, 20).method_46431());
   }

   final void go(class_437 var1) {
      this.field_22787.method_1507(var1);
   }

   public void method_25419() {
      this.go(this.parent);
   }

   final void text(class_332 var1, String var2, int var3, int var4, int var5) {
      var1.method_51433(this.field_22793, var2, this.x + var3, this.y + var4, var5, false);
   }

   final void textShadow(class_332 var1, String var2, int var3, int var4, int var5) {
      var1.method_51433(this.field_22793, var2, this.x + var3, this.y + var4, var5, true);
   }

   static void fillChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25296(var1, var2 + 2, var3, var4 - 2, var5, var6);
      var0.method_25294(var1 + 1, var4 - 2, var3 - 1, var4 - 1, var6);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var6);
   }

   static void outlineChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var5);
      var0.method_25294(var3 - 2, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25294(var1, var2 + 2, var1 + 1, var4 - 2, var6);
      var0.method_25294(var3 - 1, var2 + 2, var3, var4 - 2, var6);
      var0.method_25294(var1 + 1, var4 - 2, var1 + 2, var4 - 1, var7);
      var0.method_25294(var3 - 2, var4 - 2, var3 - 1, var4 - 1, var7);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var7);
   }

   final void rowItem(class_332 var1, int var2, class_1799 var3, String var4, String var5, boolean var6, int var7) {
      int var8 = this.x + 15;
      int var9 = this.x + this.w - 15 - var7;
      int var10 = var2;
      int var11 = var10 + 38;
      if (var6) {
         var1.method_25294(var8 + 8, var10, var9 - 8, var10 + 1, 452984831);
      }

      boolean var12 = this.curMx >= var8 && this.curMx < var9 && this.curMy >= var10 && this.curMy < var11;
      if (var12) {
         var1.method_25294(var8 + 1, var10 + 1, var9 - 1, var11 - 1, 385875967);
      }

      int var13 = var8 + 10;
      int var14 = var10 + 11;
      var1.method_25294(var13 - 2, var14 - 2, var13 + 18, var14 + 18, var12 ? 654311423 : 352321535);
      if (var3 != null && !var3.method_7960()) {
         var1.method_51427(var3, var13, var14);
      }

      int var15 = var8 + 36;
      var1.method_51433(this.field_22793, var4, var15, var10 + 8, var12 ? -1 : -854793, true);
      var1.method_51433(this.field_22793, var5, var15, var10 + 22, var12 ? -4011306 : -6379854, false);
   }

   private void drawSnowfall(class_332 var1, double var2) {
      if (BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER) {
         int var4 = this.field_22789;
         int var5 = this.field_22790;

         for (int var6 = 0; var6 < 20; var6++) {
            double var7 = 11.0 + var6 % 5 * 4.0;
            double var9 = (var6 * 97 + 31) % 1000 / 1000.0;
            double var11 = (var6 * 53 + 17) % 1000 / 1000.0;
            int var13 = Math.floorMod((long)(var9 * var4 + Math.sin(var2 * 0.65 + var6) * 12.0), var4);
            int var14 = Math.floorMod((long)(var11 * var5 + var2 * var7), var5);
            int var15 = var6 % 4 == 0 ? 2 : 1;
            int var16 = var6 % 3 == 0 ? 85 : 51;
            var1.method_25294(var13, var14, var13 + var15, var14 + var15, var16 << 24 | 15595519);
         }
      }
   }

   private void drawBoryaPortrait(class_332 var1, int var2, int var3, boolean var4, double var5) {
      int var7 = var4 ? 513534207 : 520083530;
      var1.method_25294(var2 - 12, var3 - 11, var2 + 12, var3 + 11, var7);
      var1.method_25294(var2 - 9, var3 - 10, var2 - 4, var3 - 5, -16119283);
      var1.method_25294(var2 - 8, var3 - 9, var2 - 5, var3 - 6, -11260616);
      var1.method_25294(var2 + 4, var3 - 10, var2 + 9, var3 - 5, -16119283);
      var1.method_25294(var2 + 5, var3 - 9, var2 + 8, var3 - 6, -11260616);
      var1.method_25294(var2 - 9, var3 - 6, var2 + 9, var3 + 8, -16053489);
      var1.method_25294(var2 - 10, var3 - 3, var2 + 10, var3 + 6, -16053489);
      var1.method_25294(var2 - 8, var3 - 6, var2 + 8, var3 - 5, -14802904);
      boolean var8 = var5 % 4.4 > 4.24;
      if (var8) {
         var1.method_25294(var2 - 6, var3 + 1, var2 - 2, var3 + 2, -10166);
         var1.method_25294(var2 + 2, var3 + 1, var2 + 6, var3 + 2, -10166);
      } else {
         var1.method_25294(var2 - 6, var3 - 2, var2 - 2, var3 + 3, -10166);
         var1.method_25294(var2 + 2, var3 - 2, var2 + 6, var3 + 3, -10166);
         var1.method_25294(var2 - 4, var3 - 1, var2 - 3, var3 + 2, -15724524);
         var1.method_25294(var2 + 3, var3 - 1, var2 + 4, var3 + 2, -15724524);
         var1.method_25294(var2 - 6, var3 - 2, var2 - 5, var3 - 1, -1056);
         var1.method_25294(var2 + 2, var3 - 2, var2 + 3, var3 - 1, -1056);
      }

      var1.method_25294(var2 - 1, var3 + 3, var2 + 1, var3 + 4, -1863518);
      if (var4) {
         var1.method_25294(var2 - 8, var3 - 8, var2 + 8, var3 - 5, -853505);
         var1.method_25294(var2 - 7, var3 - 6, var2 + 7, var3 - 5, -3612432);
         var1.method_25294(var2 - 6, var3 - 11, var2 + 6, var3 - 8, -2544067);
         var1.method_25294(var2 - 4, var3 - 13, var2 + 4, var3 - 11, -2544067);
         var1.method_25294(var2 - 5, var3 - 10, var2 - 2, var3 - 8, -42390);
         var1.method_25294(var2 + 4, var3 - 12, var2 + 8, var3 - 9, -2544067);
         var1.method_25294(var2 + 7, var3 - 10, var2 + 10, var3 - 7, -853505);
      }
   }

   abstract void rows(class_332 var1);

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      this.curMx = var2;
      this.curMy = var3;

      try {
         super.method_25420(var1, var2, var3, var4);
      } catch (Throwable var11) {
      }

      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      int var6 = var5 ? -6363905 : -997787;
      double var7 = class_156.method_658() / 1000.0;
      var1.method_25296(0, 0, this.field_22789, this.field_22790, 1846086159, -1677326581);
      this.drawSnowfall(var1, var7);
      if (MenuDecor.garlandVisible()) {
         WinterTrim.render(var1, this.field_22789, this.field_22790);
      }

      fillChamfered(var1, this.x - 4, this.y - 2, this.x + this.w + 4, this.y + this.h + 6, 637534208, 939524096);
      fillChamfered(var1, this.x - 2, this.y - 1, this.x + this.w + 2, this.y + this.h + 3, 1140850688, 1426063360);
      fillChamfered(var1, this.x, this.y, this.x + this.w, this.y + this.h, -334096353, -233828073);
      var1.method_25296(this.x + 2, this.y + 1, this.x + this.w - 2, this.y + 48, var5 ? 411752703 : 352311403, 1447967);
      outlineChamfered(var1, this.x, this.y, this.x + this.w, this.y + this.h, var5 ? -1717639937 : -1998208663, 922746879, 620756991);
      if (var5) {
         var1.method_25294(this.x + 6, this.y, this.x + this.w - 6, this.y + 1, -857147393);
      }

      this.drawBoryaPortrait(var1, this.x + 28, this.y + 27, var5, var7);
      this.textShadow(var1, this.heading, 48, 15, -854793);
      this.text(var1, this.subtitle, 48, 29, var6);
      int var9 = this.y + this.boxTop();
      int var10 = this.y + this.h - this.boxBottomPad();
      fillChamfered(var1, this.x + 14, var9, this.x + this.w - 14, var10, 2047544336, -1979119090);
      outlineChamfered(var1, this.x + 14, var9, this.x + this.w - 14, var10, 587202559, 419430399, 352321535);
      this.rows(var1);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      this.curMx = var2;
      this.curMy = var3;
      super.method_25394(var1, var2, var3, var4);
   }
}
