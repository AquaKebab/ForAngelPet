package com.boryaaddon.mixin.client;

import net.donila.friend.client.BoryaBagScreen;
import net.donila.friend.entity.BoryaBag;
import net.minecraft.world.inventory.Slot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoryaBagScreen.class)
public final class BoryaBagScreenMixin {
   @Unique
   private static final int MAIN_W = 176;
   @Unique
   private static final int MAIN_H = 204;

   @Inject(method = "renderBg", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$renderCustomCatBagBg(GuiGraphics g, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
      BoryaBagScreen self = (BoryaBagScreen)this;
      int left = (self.width - 176) / 2;
      int top = (self.height - 204) / 2;
      long now = System.currentTimeMillis();
      float t = (float)(now % 100000L) / 1000.0F;
      drawCatEar(g, left + 12, top - 11, true, t);
      drawCatEar(g, left + 176 - 32, top - 11, false, t);
      int sideX1 = left - 42;
      int sideY1 = top;
      int sideX2 = left - 2;
      int sideY2 = top + 125;
      g.fill(sideX1 + 3, sideY1 + 3, sideX2 + 3, sideY2 + 3, 1711276032);
      g.fillGradient(sideX1, sideY1, sideX2, sideY2, -183232990, -182574539);
      g.fillGradient(sideX1 + 2, sideY1 + 2, sideX2 - 2, sideY1 + 36, 819567416, 148478776);
      g.fillGradient(sideX1 + 2, sideY1 + 38, sideX2 - 2, sideY2 - 2, 575064296, 205965544);
      g.fill(sideX1 + 4, sideY1 + 36, sideX2 - 4, sideY1 + 37, -1435872730);
      drawGildedFrame(g, sideX1, sideY1, sideX2 - sideX1, sideY2 - sideY1, now + 900L, true);
      g.fill(left + 3, top + 3, left + 176 + 3, top + 204 + 3, 1996488704);
      g.fillGradient(left, top, left + 176, top + 109, -149678816, -149086674);
      g.fillGradient(left, top + 109, left + 176, top + 204, -149743580, -149413838);
      g.fillGradient(left + 2, top + 2, left + 176 - 2, top + 16, -299752906, -585689051);
      g.fill(left + 2, top + 15, left + 176 - 2, top + 16, -1148425941);
      int divY = top + 108;
      g.fill(left + 2, divY, left + 176 - 2, divY + 1, -862161877);
      g.fill(left + 2, divY + 1, left + 176 - 2, divY + 2, 1429095014);
      int divSparkX = left + 4 + (int)(now / 16L % 148L);
      g.fill(divSparkX, divY, divSparkX + 22, divY + 1, -6268);
      drawGildedFrame(g, left, top, 176, 204, now, false);
      drawCornerGem(g, left + 2, top + 2);
      drawCornerGem(g, left + 176 - 4, top + 2);
      drawCornerGem(g, left + 2, top + 204 - 4);
      drawCornerGem(g, left + 176 - 4, top + 204 - 4);
      drawInteractiveBoryaFace(g, left + 153, top + 2, mouseX, mouseY, now);
      BoryaBag menu = (BoryaBag)self.getMenu();
      float pulse = 0.5F + 0.5F * Mth.sin(t * 2.8F);

      for (Slot slot : menu.slots) {
         int sx = left + slot.x - 1;
         int sy = top + slot.y - 1;
         boolean hovered = mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18;
         int bgCol;
         int borderTop;
         int borderBot;
         if (slot.x < 0 && slot.y < 40) {
            bgCol = -15527656;
            borderTop = lerpColor(-7577054, -13988, 0.35F + 0.45F * pulse);
            borderBot = -12111082;
         } else if (slot.x < 0) {
            bgCol = -15854563;
            borderTop = lerpColor(-13731431, -9116417, 0.3F + 0.35F * pulse);
            borderBot = -15058355;
         } else if (slot.y < 70) {
            bgCol = -15921385;
            borderTop = -9743832;
            borderBot = -13753062;
         } else if (slot.y < 88) {
            bgCol = -15985386;
            borderTop = -13005712;
            borderBot = -14991308;
         } else if (slot.y < 110) {
            bgCol = -15593444;
            borderTop = -9809240;
            borderBot = -13819318;
         } else {
            bgCol = -15855075;
            borderTop = -12957335;
            borderBot = -14866888;
         }

         drawStyledSlot(g, sx, sy, bgCol, borderTop, borderBot, hovered);
      }

      drawAnimatedPawBadge(g, left + 151, top + 71, pulse);
      drawFloatingSparkles(g, left, top, t);
      ci.cancel();
   }

   @Inject(method = "renderLabels", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$renderCustomCatBagLabels(GuiGraphics g, int mouseX, int mouseY, CallbackInfo ci) {
      Font font = Minecraft.getInstance().font;
      g.drawString(font, "Мешок Бори", 8, 5, 16769920, true);
      g.drawString(font, "Инвентарь", 8, 112, 11064575, true);
      String handTxt = "в руке";
      int hw = font.width(handTxt);
      g.drawString(font, handTxt, -22 - hw / 2, 6, 16764006, true);
      String armorTxt = "броня";
      int aw = font.width(armorTxt);
      g.drawString(font, armorTxt, -22 - aw / 2, 39, 8186111, true);
      ci.cancel();
   }

   @Unique
   private static void drawStyledSlot(GuiGraphics g, int x, int y, int bg, int rimLight, int rimDark, boolean hovered) {
      g.fill(x, y, x + 18, y + 18, bg);
      g.fill(x, y, x + 18, y + 1, rimDark);
      g.fill(x, y, x + 1, y + 18, rimDark);
      g.fill(x, y + 17, x + 18, y + 18, rimLight);
      g.fill(x + 17, y, x + 18, y + 18, rimLight);
      g.fill(x + 1, y + 1, x + 17, y + 17, bg);
      if (hovered) {
         int glow = -1426070918;
         g.fill(x, y, x + 18, y + 1, glow);
         g.fill(x, y + 17, x + 18, y + 18, glow);
         g.fill(x, y, x + 1, y + 18, glow);
         g.fill(x + 17, y, x + 18, y + 18, glow);
      }
   }

   @Unique
   private static void drawGildedFrame(GuiGraphics g, int x, int y, int w, int h, long now, boolean compact) {
      int goldOuter = -3894472;
      int goldInner = -11584742;
      int darkOutline = -16119024;
      g.fill(x - 1, y - 1, x + w + 1, y, darkOutline);
      g.fill(x - 1, y + h, x + w + 1, y + h + 1, darkOutline);
      g.fill(x - 1, y, x, y + h, darkOutline);
      g.fill(x + w, y, x + w + 1, y + h, darkOutline);
      g.fill(x, y, x + w, y + 1, goldOuter);
      g.fill(x, y + h - 1, x + w, y + h, -7707356);
      g.fill(x, y, x + 1, y + h, -5866706);
      g.fill(x + w - 1, y, x + w, y + h, -7707356);
      g.fill(x + 1, y + 1, x + w - 1, y + 2, goldInner);
      g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, goldInner);
      g.fill(x + 1, y + 1, x + 2, y + h - 1, goldInner);
      g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, goldInner);
      int perim = 2 * (w + h);
      int gleamLen = compact ? 20 : 34;
      int start = (int)(now / 15L % perim);

      for (int i = 0; i < gleamLen; i++) {
         float frac = 1.0F - Math.abs((float)i / (gleamLen - 1) * 2.0F - 1.0F);
         int alpha = Math.round(frac * 240.0F);
         int col = alpha << 24 | 16773786;
         int p = (start + i) % perim;
         int px;
         int py;
         if (p < w) {
            px = x + p;
            py = y;
         } else if (p < w + h) {
            px = x + w - 1;
            py = y + (p - w);
         } else if (p < 2 * w + h) {
            px = x + w - 1 - (p - w - h);
            py = y + h - 1;
         } else {
            px = x;
            py = y + h - 1 - (p - 2 * w - h);
         }

         g.fill(px, py, px + 1, py + 1, col);
      }
   }

   @Unique
   private static void drawCatEar(GuiGraphics g, int x, int y, boolean leftEar, float t) {
      int fur = -15658469;
      int gold = -2842044;
      int inner = lerpColor(-3900844, -1859982, 0.5F + 0.5F * Mth.sin(t * 2.0F));

      for (int row = 0; row < 11; row++) {
         int rem = 10 - row;
         int padL = leftEar ? rem / 3 : rem * 13 / 10;
         int padR = leftEar ? rem * 13 / 10 : rem / 3;
         int rx1 = x + padL;
         int rx2 = x + 18 - padR;
         if (rx2 > rx1) {
            if (row == 0) {
               g.fill(rx1, y - 1, rx2, y, gold);
            }

            g.fill(rx1 - 1, y + row, rx2 + 1, y + row + 1, gold);
            g.fill(rx1, y + row, rx2, y + row + 1, fur);
            if (row >= 4 && row <= 9 && rx2 - rx1 >= 7) {
               g.fill(rx1 + 3, y + row, rx2 - 3, y + row + 1, inner);
            }
         }
      }
   }

   @Unique
   private static void drawInteractiveBoryaFace(GuiGraphics g, int x, int y, int mouseX, int mouseY, long now) {
      int fur = -16119024;
      int rim = -14013118;
      int earInner = -3044772;
      g.fill(x + 1, y, x + 4, y + 3, fur);
      g.fill(x + 10, y, x + 13, y + 3, fur);
      g.fill(x + 2, y + 1, x + 3, y + 3, earInner);
      g.fill(x + 11, y + 1, x + 12, y + 3, earInner);
      g.fill(x, y + 2, x + 14, y + 12, rim);
      g.fill(x + 1, y + 3, x + 13, y + 11, fur);
      boolean blinking = now % 3800L < 140L;
      if (blinking) {
         g.fill(x + 3, y + 7, x + 6, y + 8, -9741014);
         g.fill(x + 8, y + 7, x + 11, y + 8, -9741014);
      } else {
         int eyeCol = -7606;
         int shineCol = -1864;
         g.fill(x + 3, y + 5, x + 6, y + 8, eyeCol);
         g.fill(x + 8, y + 5, x + 11, y + 8, eyeCol);
         g.fill(x + 3, y + 5, x + 4, y + 6, shineCol);
         g.fill(x + 8, y + 5, x + 9, y + 6, shineCol);
         int cx = x + 7;
         int cy = y + 6;
         int dx = mouseX - cx;
         int dy = mouseY - cy;
         int pxOff = dx < -18 ? 0 : (dx > 18 ? 2 : 1);
         int pyOff = dy < -18 ? 0 : (dy > 18 ? 2 : 1);
         int pupil = -15593456;
         g.fill(x + 3 + pxOff, y + 5 + pyOff, x + 4 + pxOff, y + 6 + pyOff, pupil);
         g.fill(x + 8 + pxOff, y + 5 + pyOff, x + 9 + pxOff, y + 6 + pyOff, pupil);
      }
   }

   @Unique
   private static void drawAnimatedPawBadge(GuiGraphics g, int x, int y, float pulse) {
      g.fill(x + 1, y + 1, x + 17, y + 17, 1712329504);
      int pawCol = lerpColor(-8561628, -9101, 0.35F + 0.55F * pulse);
      g.fill(x + 4, y + 5, x + 6, y + 7, pawCol);
      g.fill(x + 8, y + 4, x + 10, y + 6, pawCol);
      g.fill(x + 12, y + 5, x + 14, y + 7, pawCol);
      g.fill(x + 6, y + 8, x + 12, y + 13, pawCol);
      g.fill(x + 5, y + 9, x + 13, y + 12, pawCol);
   }

   @Unique
   private static void drawFloatingSparkles(GuiGraphics g, int left, int top, float t) {
      int[][] anchors = new int[][]{{-38, 12}, {-8, 118}, {48, 4}, {104, 5}, {138, 8}, {170, 56}, {5, 108}, {166, 108}, {88, 198}, {14, 198}};

      for (int i = 0; i < anchors.length; i++) {
         float phase = t * (1.4F + i % 3 * 0.45F) + i * 1.15F;
         float bright = 0.25F + 0.75F * (0.5F + 0.5F * Mth.sin(phase));
         int a = Math.round(bright * 220.0F);
         int rgb = i % 3 == 0 ? 16770688 : (i % 3 == 1 ? 8189374 : 9099775);
         int sx = left + anchors[i][0] + Math.round(Mth.cos(phase * 0.7F) * 2.0F);
         int sy = top + anchors[i][1] + Math.round(Mth.sin(phase * 0.9F) * 1.8F);
         int sz = bright > 0.78F ? 2 : 1;
         g.fill(sx, sy, sx + sz, sy + sz, a << 24 | rgb);
      }
   }

   @Unique
   private static void drawCornerGem(GuiGraphics g, int x, int y) {
      g.fill(x, y, x + 2, y + 2, -8326);
   }

   @Unique
   private static int lerpColor(int c1, int c2, float f) {
      float k = Mth.clamp(f, 0.0F, 1.0F);
      int a = Math.round((c1 >>> 24 & 0xFF) + ((c2 >>> 24 & 0xFF) - (c1 >>> 24 & 0xFF)) * k);
      int r = Math.round((c1 >>> 16 & 0xFF) + ((c2 >>> 16 & 0xFF) - (c1 >>> 16 & 0xFF)) * k);
      int g = Math.round((c1 >>> 8 & 0xFF) + ((c2 >>> 8 & 0xFF) - (c1 >>> 8 & 0xFF)) * k);
      int b = Math.round((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * k);
      return a << 24 | r << 16 | g << 8 | b;
   }
}
