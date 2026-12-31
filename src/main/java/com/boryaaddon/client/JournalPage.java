package com.boryaaddon.client;

import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button.OnPress;

abstract class JournalPage extends Screen {
   final Screen parent;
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

   JournalPage(Screen var1, String var2) {
      this(var1, var2, "Боря · версия 2.9.6");
   }

   JournalPage(Screen var1, String var2, String var3) {
      super(Component.literal(var2));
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

   protected void init() {
      this.w = Math.min(this.prefWidth(), this.width - 20);
      this.h = Math.min(this.prefHeight(), this.height - 28);
      this.x = (this.width - this.w) / 2;
      this.y = Math.max(16, (this.height - this.h) / 2);
   }

   final void button(String var1, int var2, int var3, int var4, OnPress var5) {
      this.addRenderableWidget(Button.builder(Component.literal(var1), var5).bounds(this.x + var2, this.y + var3, var4, 20).build());
   }

   final void go(Screen var1) {
      this.minecraft.setScreen(var1);
   }

   public void onClose() {
      this.go(this.parent);
   }

   final void text(GuiGraphics var1, String var2, int var3, int var4, int var5) {
      var1.drawString(this.font, var2, this.x + var3, this.y + var4, var5, false);
   }

   final void textShadow(GuiGraphics var1, String var2, int var3, int var4, int var5) {
      var1.drawString(this.font, var2, this.x + var3, this.y + var4, var5, true);
   }

   static void fillChamfered(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.fill(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.fill(var1 + 1, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.fillGradient(var1, var2 + 2, var3, var4 - 2, var5, var6);
      var0.fill(var1 + 1, var4 - 2, var3 - 1, var4 - 1, var6);
      var0.fill(var1 + 2, var4 - 1, var3 - 2, var4, var6);
   }

   static void outlineChamfered(GuiGraphics var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.fill(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.fill(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var5);
      var0.fill(var3 - 2, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.fill(var1, var2 + 2, var1 + 1, var4 - 2, var6);
      var0.fill(var3 - 1, var2 + 2, var3, var4 - 2, var6);
      var0.fill(var1 + 1, var4 - 2, var1 + 2, var4 - 1, var7);
      var0.fill(var3 - 2, var4 - 2, var3 - 1, var4 - 1, var7);
      var0.fill(var1 + 2, var4 - 1, var3 - 2, var4, var7);
   }

   final void rowItem(GuiGraphics var1, int var2, ItemStack var3, String var4, String var5, boolean var6, int var7) {
      int var8 = this.x + 15;
      int var9 = this.x + this.w - 15 - var7;
      int var10 = var2;
      int var11 = var10 + 38;
      if (var6) {
         var1.fill(var8 + 8, var10, var9 - 8, var10 + 1, 452984831);
      }

      boolean var12 = this.curMx >= var8 && this.curMx < var9 && this.curMy >= var10 && this.curMy < var11;
      if (var12) {
         var1.fill(var8 + 1, var10 + 1, var9 - 1, var11 - 1, 385875967);
      }

      int var13 = var8 + 10;
      int var14 = var10 + 11;
      var1.fill(var13 - 2, var14 - 2, var13 + 18, var14 + 18, var12 ? 654311423 : 352321535);
      if (var3 != null && !var3.isEmpty()) {
         var1.renderItem(var3, var13, var14);
      }

      int var15 = var8 + 36;
      var1.drawString(this.font, var4, var15, var10 + 8, var12 ? -1 : -854793, true);
      var1.drawString(this.font, var5, var15, var10 + 22, var12 ? -4011306 : -6379854, false);
   }

   private void drawSnowfall(GuiGraphics var1, double var2) {
      if (BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER) {
         int var4 = this.width;
         int var5 = this.height;

         for (int var6 = 0; var6 < 20; var6++) {
            double var7 = 11.0 + var6 % 5 * 4.0;
            double var9 = (var6 * 97 + 31) % 1000 / 1000.0;
            double var11 = (var6 * 53 + 17) % 1000 / 1000.0;
            int var13 = Math.floorMod((long)(var9 * var4 + Math.sin(var2 * 0.65 + var6) * 12.0), var4);
            int var14 = Math.floorMod((long)(var11 * var5 + var2 * var7), var5);
            int var15 = var6 % 4 == 0 ? 2 : 1;
            int var16 = var6 % 3 == 0 ? 85 : 51;
            var1.fill(var13, var14, var13 + var15, var14 + var15, var16 << 24 | 15595519);
         }
      }
   }

   private void drawBoryaPortrait(GuiGraphics var1, int var2, int var3, boolean var4, double var5) {
      int var7 = var4 ? 513534207 : 520083530;
      var1.fill(var2 - 12, var3 - 11, var2 + 12, var3 + 11, var7);
      var1.fill(var2 - 9, var3 - 10, var2 - 4, var3 - 5, -16119283);
      var1.fill(var2 - 8, var3 - 9, var2 - 5, var3 - 6, -11260616);
      var1.fill(var2 + 4, var3 - 10, var2 + 9, var3 - 5, -16119283);
      var1.fill(var2 + 5, var3 - 9, var2 + 8, var3 - 6, -11260616);
      var1.fill(var2 - 9, var3 - 6, var2 + 9, var3 + 8, -16053489);
      var1.fill(var2 - 10, var3 - 3, var2 + 10, var3 + 6, -16053489);
      var1.fill(var2 - 8, var3 - 6, var2 + 8, var3 - 5, -14802904);
      boolean var8 = var5 % 4.4 > 4.24;
      if (var8) {
         var1.fill(var2 - 6, var3 + 1, var2 - 2, var3 + 2, -10166);
         var1.fill(var2 + 2, var3 + 1, var2 + 6, var3 + 2, -10166);
      } else {
         var1.fill(var2 - 6, var3 - 2, var2 - 2, var3 + 3, -10166);
         var1.fill(var2 + 2, var3 - 2, var2 + 6, var3 + 3, -10166);
         var1.fill(var2 - 4, var3 - 1, var2 - 3, var3 + 2, -15724524);
         var1.fill(var2 + 3, var3 - 1, var2 + 4, var3 + 2, -15724524);
         var1.fill(var2 - 6, var3 - 2, var2 - 5, var3 - 1, -1056);
         var1.fill(var2 + 2, var3 - 2, var2 + 3, var3 - 1, -1056);
      }

      var1.fill(var2 - 1, var3 + 3, var2 + 1, var3 + 4, -1863518);
      if (var4) {
         var1.fill(var2 - 8, var3 - 8, var2 + 8, var3 - 5, -853505);
         var1.fill(var2 - 7, var3 - 6, var2 + 7, var3 - 5, -3612432);
         var1.fill(var2 - 6, var3 - 11, var2 + 6, var3 - 8, -2544067);
         var1.fill(var2 - 4, var3 - 13, var2 + 4, var3 - 11, -2544067);
         var1.fill(var2 - 5, var3 - 10, var2 - 2, var3 - 8, -42390);
         var1.fill(var2 + 4, var3 - 12, var2 + 8, var3 - 9, -2544067);
         var1.fill(var2 + 7, var3 - 10, var2 + 10, var3 - 7, -853505);
      }
   }

   abstract void rows(GuiGraphics var1);

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      this.curMx = var2;
      this.curMy = var3;

      try {
         super.renderBackground(var1, var2, var3, var4);
      } catch (Throwable var11) {
      }

      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      int var6 = var5 ? -6363905 : -997787;
      double var7 = Util.getMillis() / 1000.0;
      var1.fillGradient(0, 0, this.width, this.height, 1846086159, -1677326581);
      this.drawSnowfall(var1, var7);
      if (MenuDecor.garlandVisible()) {
         WinterTrim.render(var1, this.width, this.height);
      }

      fillChamfered(var1, this.x - 4, this.y - 2, this.x + this.w + 4, this.y + this.h + 6, 637534208, 939524096);
      fillChamfered(var1, this.x - 2, this.y - 1, this.x + this.w + 2, this.y + this.h + 3, 1140850688, 1426063360);
      fillChamfered(var1, this.x, this.y, this.x + this.w, this.y + this.h, -334096353, -233828073);
      var1.fillGradient(this.x + 2, this.y + 1, this.x + this.w - 2, this.y + 48, var5 ? 411752703 : 352311403, 1447967);
      outlineChamfered(var1, this.x, this.y, this.x + this.w, this.y + this.h, var5 ? -1717639937 : -1998208663, 922746879, 620756991);
      if (var5) {
         var1.fill(this.x + 6, this.y, this.x + this.w - 6, this.y + 1, -857147393);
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

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      this.curMx = var2;
      this.curMy = var3;
      super.render(var1, var2, var3, var4);
   }
}
