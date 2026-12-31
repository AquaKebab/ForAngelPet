package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPhase8ClientEntry;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.donila.friend.client.skills.BranchScreen;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BranchScreen.class)
public final class BranchScreenTooltipMixin {
   @Unique
   private static final int MAX_LINE_PX = 162;
   @Unique
   private static boolean boryaaddon$initDone = false;
   @Unique
   private static Field boryaaddon$fPod;
   @Unique
   private static Field boryaaddon$fSince;
   @Unique
   private static Method boryaaddon$mCx;
   @Unique
   private static Method boryaaddon$mCy;
   @Unique
   private static Method boryaaddon$mStroki;
   @Unique
   private static Field boryaaddon$fLineT;
   @Unique
   private static Field boryaaddon$fLineC;
   @Unique
   private Object boryaaddon$savedHover = null;

   @Unique
   private static void boryaaddon$ensureReflect() {
      if (!boryaaddon$initDone) {
         boryaaddon$initDone = true;

         try {
            Class<?> bs = BranchScreen.class;
            Class<?> uzel = Class.forName("net.donila.friend.client.skills.Branches$Узел");
            Class<?> stroka = Class.forName("net.donila.friend.client.skills.FightScreen$Строка");
            boryaaddon$fPod = bs.getDeclaredField("под");
            boryaaddon$fPod.setAccessible(true);
            boryaaddon$fSince = bs.getDeclaredField("подсказкаС");
            boryaaddon$fSince.setAccessible(true);
            boryaaddon$mCx = bs.getDeclaredMethod("цх", uzel);
            boryaaddon$mCx.setAccessible(true);
            boryaaddon$mCy = bs.getDeclaredMethod("цу", uzel);
            boryaaddon$mCy.setAccessible(true);
            boryaaddon$mStroki = bs.getDeclaredMethod("строки", uzel);
            boryaaddon$mStroki.setAccessible(true);
            boryaaddon$fLineT = stroka.getDeclaredField("t");
            boryaaddon$fLineT.setAccessible(true);
            boryaaddon$fLineC = stroka.getDeclaredField("c");
            boryaaddon$fLineC.setAccessible(true);
         } catch (Throwable ignored) {
            boryaaddon$fPod = null;
         }
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
   private void boryaaddon$suppressNativeTooltip(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      boryaaddon$ensureReflect();
      this.boryaaddon$savedHover = null;
      if (boryaaddon$fPod != null) {
         try {
            Object cur = boryaaddon$fPod.get(this);
            if (cur != null) {
               this.boryaaddon$savedHover = cur;
               boryaaddon$fPod.set(this, null);
            }
         } catch (Throwable var7) {
         }
      }
   }

   @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
   private void boryaaddon$drawClampedWrappedTooltip(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      Object node = this.boryaaddon$savedHover;
      this.boryaaddon$savedHover = null;
      if (node != null && boryaaddon$fPod != null) {
         try {
            boryaaddon$fPod.set(this, node);
            List<?> rawLines = (List<?>)boryaaddon$mStroki.invoke(this, node);
            rawLines = BoryaPhase8ClientEntry.fixBranchScreenSparsePrereqLines(this, node, (List<Object>)rawLines);
            if (rawLines == null || rawLines.isEmpty()) {
               return;
            }

            Font font = Minecraft.getInstance().font;
            List<String> texts = new ArrayList<>();
            List<Integer> colors = new ArrayList<>();

            for (Object row : rawLines) {
               String raw = (String)boryaaddon$fLineT.get(row);
               int col = boryaaddon$fLineC.getInt(row);
               if (raw != null && !raw.isEmpty()) {
                  for (String para : raw.split("\n")) {
                     wrapParagraph(font, para.trim(), 162, texts, colors, col);
                  }
               }
            }

            if (texts.isEmpty()) {
               return;
            }

            int boxW = 0;

            for (String line : texts) {
               int w = font.width(line);
               if (w > boxW) {
                  boxW = w;
               }
            }

            int boxH = texts.size() == 1 ? 8 : texts.size() * 10 + 2;
            int cx = (Integer)boryaaddon$mCx.invoke(null, node);
            int cy = (Integer)boryaaddon$mCy.invoke(null, node);
            long since = boryaaddon$fSince != null ? boryaaddon$fSince.getLong(this) : 0L;
            double p = Math.min(1.0, (Util.getMillis() - since) / 160.0);
            double c1 = 1.70158;
            double c3 = c1 + 1.0;
            double scale = Math.max(0.0, 1.0 + c3 * Math.pow(p - 1.0, 3.0) + c1 * Math.pow(p - 1.0, 2.0));
            if (scale < 0.01) {
               return;
            }

            boolean goRight = cx + 16 + boxW <= 362;
            int drawX = goRight ? cx + 16 : cx - 16 - boxW;
            drawX = Math.max(8, Math.min(drawX, 362 - boxW));
            int drawY = cy - 12 - boxH - 4;
            if (drawY < 8) {
               drawY = cy + 16;
            }

            drawY = Math.max(8, Math.min(drawY, 236 - boxH));
            int pivotX = drawX + boxW / 2;
            int pivotY = drawY + boxH / 2;
            PoseStack pose = g.pose();
            pose.pushPose();
            pose.translate(pivotX, pivotY, 400.0F);
            pose.scale((float)scale, (float)scale, 1.0F);
            pose.translate(-pivotX, -pivotY, 0.0F);
            TooltipRenderUtil.renderTooltipBackground(g, drawX, drawY, boxW, boxH, 0);
            int y = drawY;

            for (int i = 0; i < texts.size(); i++) {
               int argb = 0xFF000000 | colors.get(i) & 16777215;
               g.drawString(font, texts.get(i), drawX, y, argb, true);
               y += 10 + (i == 0 ? 2 : 0);
            }

            pose.popPose();
         } catch (Throwable var34) {
         }
      }
   }

   @Unique
   private static void wrapParagraph(Font font, String text, int maxPx, List<String> outTexts, List<Integer> outColors, int color) {
      if (!text.isEmpty()) {
         if (font.width(text) <= maxPx) {
            outTexts.add(text);
            outColors.add(color);
         } else {
            String[] words = text.split("\\s+");
            StringBuilder cur = new StringBuilder();

            for (String w : words) {
               if (cur.isEmpty()) {
                  cur.append(w);
               } else {
                  String cand = cur + " " + w;
                  if (font.width(cand) <= maxPx) {
                     cur.append(' ').append(w);
                  } else {
                     outTexts.add(cur.toString());
                     outColors.add(color);
                     cur.setLength(0);
                     cur.append(w);
                  }
               }
            }

            if (!cur.isEmpty()) {
               outTexts.add(cur.toString());
               outColors.add(color);
            }
         }
      }
   }
}
