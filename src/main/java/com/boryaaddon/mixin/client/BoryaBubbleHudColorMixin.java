package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaEmoteClient;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.donila.friend.client.BubbleHud;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BubbleHud.class, priority = 1050, remap = false)
public abstract class BoryaBubbleHudColorMixin {
   private static int boryaaddon$lastLosBoryaId = -1;
   private static long boryaaddon$lastLosTick = Long.MIN_VALUE;
   private static boolean boryaaddon$lastLosResult = false;
   private static String boryaaddon$lastWrappedText = null;
   private static class_327 boryaaddon$lastWrappedFont = null;
   private static List<class_5481> boryaaddon$lastWrappedLines = List.of();
   private static int boryaaddon$lastMaxLineW = 0;

   @Inject(method = "draw(Lnet/minecraft/class_332;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$drawCatColoredHud(class_332 var0, CallbackInfo var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null && var2.field_1687 != null && !var2.field_1690.field_1842 && var2.field_1772 != null) {
         if (BoryaEmoteClient.hasAnyVisibleBubble()) {
            List var3 = BoryaEmoteClient.getCachedBoryas(var2.field_1687);
            if (!var3.isEmpty()) {
               boolean var4 = var3.size() >= 2;
               boolean var5 = BubbleHud.где() == BubbleHud.Где.НАД_ГОЛОВОЙ;
               class_243 var6 = null;
               class_243 var7 = null;
               long var8 = var2.field_1687.method_8510();
               ArrayList var10 = new ArrayList(2);
               ArrayList var11 = new ArrayList(2);
               ArrayList var12 = new ArrayList(2);
               Iterator var13 = var3.iterator();

               while (true) {
                  BoryaEntity var14;
                  String var16;
                  while (true) {
                     if (!var13.hasNext()) {
                        if (var10.isEmpty()) {
                           return;
                        }

                        if (var10.size() == 1 && !var4 && BoryaEmoteClient.getFurColor((class_1297)var10.get(0)) == 0) {
                           return;
                        }

                        class_327 var42 = var2.field_1772;
                        int var43 = var0.method_51421() / 2;
                        int var44 = var0.method_51443() - 72;
                        byte var45 = 11;
                        int var46 = Math.min(3, var10.size());

                        for (int var18 = 0; var18 < var46; var18++) {
                           BoryaEntity var48 = (BoryaEntity)var10.get(var18);
                           String var49 = (String)var11.get(var18);
                           int var50 = BoryaEmoteClient.getFurColor(var48);
                           int var23;
                           List var52;
                           if (var18 == 0 && var42 == boryaaddon$lastWrappedFont && var49.equals(boryaaddon$lastWrappedText)) {
                              var52 = boryaaddon$lastWrappedLines;
                              var23 = boryaaddon$lastMaxLineW;
                           } else {
                              var52 = var42.method_1728(class_2561.method_43470(var49), 220);
                              var23 = 0;

                              for (class_5481 var25 : var52) {
                                 int var26 = var42.method_30880(var25);
                                 if (var26 > var23) {
                                    var23 = var26;
                                 }
                              }

                              if (var18 == 0) {
                                 boryaaddon$lastWrappedFont = var42;
                                 boryaaddon$lastWrappedText = var49;
                                 boryaaddon$lastWrappedLines = var52;
                                 boryaaddon$lastMaxLineW = var23;
                              }
                           }

                           if (!var52.isEmpty()) {
                              int var53 = BoryaEmoteClient.getSpeechTextColor(var50);
                              int var54 = BoryaEmoteClient.getSpeechAccentColor(var50);
                              int var55 = BoryaEmoteClient.getSpeechBgColor(var50);
                              String var27 = BoryaEmoteClient.getSpeakerLabel(var48);
                              class_5481 var28 = class_2561.method_43470(var27).method_30937();
                              int var29 = var42.method_30880(var28);
                              int var30 = var44 - (var52.size() - 1) * var45;
                              int var31 = var30 - 13;
                              int var32 = var43 - var29 / 2;
                              var0.method_25294(var32 - 5, var31 - 2, var32 + var29 + 5, var31 + 9, var55);
                              var0.method_25294(var32 - 5, var31 - 2, var32 - 3, var31 + 9, var54);
                              var0.method_25294(var32 + var29 + 3, var31 - 2, var32 + var29 + 5, var31 + 9, var54);
                              var0.method_51430(var42, var28, var32, var31, var54, true);
                              int var33 = var43 - var23 / 2 - 5;
                              int var34 = var43 + var23 / 2 + 5;
                              int var35 = var30 - 2;
                              int var36 = var44 + 10;
                              var0.method_25294(var33, var35, var34, var36, var55);
                              var0.method_25294(var33, var35, var33 + 2, var36, var54);
                              var0.method_25294(var34 - 2, var35, var34, var36, var54);

                              for (int var37 = 0; var37 < var52.size(); var37++) {
                                 class_5481 var38 = (class_5481)var52.get(var37);
                                 int var39 = var42.method_30880(var38);
                                 int var40 = var43 - var39 / 2;
                                 int var41 = var30 + var37 * var45;
                                 var0.method_51430(var42, var38, var40, var41, var53, true);
                              }

                              var44 = var31 - 18;
                              if (var44 < 40) {
                                 break;
                              }
                           }
                        }

                        var1.cancel();
                        return;
                     }

                     var14 = (BoryaEntity)var13.next();
                     if (var14 != null && var14.method_5805() && !var14.method_31481() && !var14.method_5767()) {
                        Bubble var15 = var14.bubble();
                        if (var15 != null) {
                           var16 = var15.текст();
                           if (var16 != null && !var16.isEmpty()) {
                              double var17 = var14.method_5858(var2.field_1724);
                              if (!(var17 > 576.0)) {
                                 if (!var5 || !(var17 <= 144.0)) {
                                    break;
                                 }

                                 if (var6 == null) {
                                    var6 = var2.field_1724.method_5828(1.0F).method_1029();
                                    var7 = var2.field_1724.method_33571();
                                 }

                                 class_243 var19 = var14.method_33571().method_1020(var7);
                                 double var20 = var19.method_1033();
                                 if (!(var20 > 0.05) || !(var6.method_1026(var19.method_1021(1.0 / var20)) >= 0.766)) {
                                    break;
                                 }

                                 boolean var22;
                                 if (var14.method_5628() == boryaaddon$lastLosBoryaId && var8 == boryaaddon$lastLosTick) {
                                    var22 = boryaaddon$lastLosResult;
                                 } else {
                                    var22 = var2.field_1724.method_6057(var14);
                                    boryaaddon$lastLosBoryaId = var14.method_5628();
                                    boryaaddon$lastLosTick = var8;
                                    boryaaddon$lastLosResult = var22;
                                 }

                                 if (!var22) {
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  long var47 = BoryaEmoteClient.trackBubbleRecency(var14, var16);
                  int var21 = var10.size();

                  for (int var51 = 0; var51 < var10.size(); var51++) {
                     if (var47 > (Long)var12.get(var51)) {
                        var21 = var51;
                        break;
                     }
                  }

                  var10.add(var21, var14);
                  var11.add(var21, var16);
                  var12.add(var21, var47);
               }
            }
         }
      }
   }
}
