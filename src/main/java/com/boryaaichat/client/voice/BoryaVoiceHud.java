package com.boryaaichat.client.voice;

import com.boryaaichat.BoryaAiConfig;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_9779;

public final class BoryaVoiceHud {
   private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

   private BoryaVoiceHud() {
   }

   public static void register() {
      if (REGISTERED.compareAndSet(false, true)) {
         HudRenderCallback.EVENT.register(BoryaVoiceHud::onHudRender);
      }
   }

   private static void onHudRender(class_332 var0, class_9779 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null && !var2.field_1690.field_1842) {
         BoryaAiConfig var3 = BoryaAiConfig.get();
         if (var3.voiceHudEnabled) {
            BoryaVoiceController.State var4 = BoryaVoiceController.getState();
            String var5 = BoryaVoiceController.getToastText();
            if (var4 != BoryaVoiceController.State.IDLE || !var5.isEmpty()) {
               class_327 var6 = var2.field_1772;
               int var7 = var2.method_22683().method_4486();
               byte var8 = 20;
               byte var9 = 8;
               byte var10 = 8;
               if (var4 == BoryaVoiceController.State.RECORDING) {
                  double var33 = BoryaVoiceController.getElapsedMs() / 1000.0;
                  int var36 = BoryaVoiceController.getMaxSeconds();
                  String var37 = "Боря слушает...";
                  String var15 = String.format(Locale.ROOT, "%.1f/%dс", var33, var36);
                  byte var16 = 10;
                  int var17 = var16 * 4 - 1;
                  int var18 = var6.method_1727(var37);
                  int var19 = var6.method_1727(var15);
                  int var20 = Math.min(var7 - 16, 28 + var18 + 7 + var17 + 7 + var19 + 8);
                  drawPill(var0, var9, var10, var20, var8, -1553075);
                  boolean var21 = (System.currentTimeMillis() / 300L & 1L) == 0L;
                  int var22 = var21 ? -43691 : -6741470;
                  var0.method_25294(var9 + 6, var10 + 7, var9 + 11, var10 + 12, var22);
                  drawMicIcon(var0, var9 + 15, var10 + 5, -30584);
                  int var23 = var9 + 27;
                  var0.method_51433(var6, var37, var23, var10 + 6, -657409, true);
                  float var24 = BoryaVoiceController.getCurrentRms();
                  float var25 = Math.min(1.0F, (float)Math.sqrt(var24 * 5.5F));
                  int var26 = Math.max(1, Math.round(var25 * var16));
                  int var27 = var23 + var18 + 7;

                  for (int var28 = 0; var28 < var16; var28++) {
                     int var29 = 4 + (var28 % 3 == 1 ? 6 : 4);
                     int var30 = var10 + (var8 - var29) / 2;
                     int var31;
                     if (var28 < var26) {
                        var31 = var28 >= 8 ? -39339 : (var28 >= 6 ? -10133 : -10033014);
                     } else {
                        var31 = 1429946453;
                     }

                     var0.method_25294(var27 + var28 * 4, var30, var27 + var28 * 4 + 3, var30 + var29, var31);
                  }

                  var0.method_51433(var6, var15, var27 + var17 + 7, var10 + 6, -3090712, true);
               } else if (var4 == BoryaVoiceController.State.TRANSCRIBING) {
                  int var32 = (int)(System.currentTimeMillis() / 280L % 4L);
                  String var34 = "Распознаю" + ".".repeat(var32);
                  int var35 = Math.min(var7 - 16, 19 + var6.method_1727(var34) + 10);
                  drawPill(var0, var9, var10, var35, var8, -10133);
                  drawMicIcon(var0, var9 + 6, var10 + 5, -10133);
                  var0.method_51433(var6, var34, var9 + 19, var10 + 6, -6759, true);
               } else {
                  int var11 = BoryaVoiceController.getToastColor();
                  int var12 = Math.max(60, var7 - 44);
                  String var13 = var6.method_27523(var5, var12);
                  int var14 = Math.min(var7 - 16, 19 + var6.method_1727(var13) + 8);
                  drawPill(var0, var9, var10, var14, var8, var11);
                  drawMicIcon(var0, var9 + 6, var10 + 5, var11);
                  var0.method_51433(var6, var13, var9 + 19, var10 + 6, var11, true);
               }
            }
         }
      }
   }

   private static void drawPill(class_332 var0, int var1, int var2, int var3, int var4, int var5) {
      var0.method_25294(var1 - 1, var2 - 1, var1 + var3 + 1, var2 + var4 + 1, -2013265920);
      var0.method_25294(var1, var2, var1 + var3, var2 + var4, -669772254);
      var0.method_25294(var1, var2, var1 + var3, var2 + 1, var5);
      var0.method_25294(var1, var2 + var4 - 1, var1 + var3, var2 + var4, 1728053247 & var5 | 1140850688);
   }

   private static void drawMicIcon(class_332 var0, int var1, int var2, int var3) {
      var0.method_25294(var1 + 2, var2, var1 + 5, var2 + 5, var3);
      var0.method_25294(var1, var2 + 3, var1 + 1, var2 + 6, var3);
      var0.method_25294(var1 + 6, var2 + 3, var1 + 7, var2 + 6, var3);
      var0.method_25294(var1 + 1, var2 + 6, var1 + 6, var2 + 7, var3);
      var0.method_25294(var1 + 3, var2 + 7, var1 + 4, var2 + 9, var3);
      var0.method_25294(var1 + 1, var2 + 9, var1 + 6, var2 + 10, var3);
   }
}
