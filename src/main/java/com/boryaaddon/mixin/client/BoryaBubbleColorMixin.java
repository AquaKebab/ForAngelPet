package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaEmoteClient;
import java.util.List;
import net.donila.friend.client.Bubbles;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.class_1297;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5481;
import net.minecraft.class_898;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Bubbles.class, priority = 1200, remap = false)
public abstract class BoryaBubbleColorMixin {
   private static int boryaaddon$lastWrapBoryaId = -1;
   private static String boryaaddon$lastWrapText = null;
   private static class_327 boryaaddon$lastWrapFont = null;
   private static List<class_5481> boryaaddon$lastWrapLines = List.of();

   @Inject(
      method = "draw(Lnet/minecraft/class_1297;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$drawCatColoredBubble(class_1297 var0, class_4587 var1, class_4597 var2, int var3, CallbackInfo var4) {
      if (var0 instanceof BoryaEntity var5 && !var0.method_5767()) {
         Bubble var6 = var5.bubble();
         if (var6 != null) {
            String var7 = var6.текст();
            if (var7 != null && !var7.isEmpty()) {
               class_310 var8 = class_310.method_1551();
               if (var8 != null && var8.field_1687 != null && var8.field_1772 != null) {
                  int var9 = BoryaEmoteClient.getFurColor(var5);
                  boolean var10 = BoryaEmoteClient.hasMultipleBoryas(var8.field_1687);
                  if (var9 != 0 || var10) {
                     BoryaEmoteClient.trackBubbleRecency(var5, var7);
                     class_898 var11 = var8.method_1561();
                     if (var11.method_23168(var0) > 576.0) {
                        var4.cancel();
                     } else {
                        class_327 var12 = var8.field_1772;
                        List var13;
                        if (var12 == boryaaddon$lastWrapFont && var5.method_5628() == boryaaddon$lastWrapBoryaId && var7.equals(boryaaddon$lastWrapText)) {
                           var13 = boryaaddon$lastWrapLines;
                        } else {
                           var13 = var12.method_1728(class_2561.method_43470(var7), 140);
                           boryaaddon$lastWrapFont = var12;
                           boryaaddon$lastWrapBoryaId = var5.method_5628();
                           boryaaddon$lastWrapText = var7;
                           boryaaddon$lastWrapLines = var13;
                        }

                        if (var13.isEmpty()) {
                           var4.cancel();
                        } else {
                           int var14 = Math.min(3, var13.size());
                           int var15 = BoryaEmoteClient.getSpeechTextColor(var9);
                           int var16 = BoryaEmoteClient.getSpeechAccentColor(var9);
                           int var17 = BoryaEmoteClient.getSpeechBgColor(var9);
                           String var18 = var10 ? BoryaEmoteClient.getSpeakerLabel(var5) : null;
                           var1.method_22903();
                           var1.method_46416(0.0F, var0.method_17682() + 0.5F, 0.0F);
                           var1.method_22907(var11.method_24197());
                           var1.method_22905(0.025F, -0.025F, 0.025F);
                           Matrix4f var19 = var1.method_23760().method_23761();
                           int var20 = var14 * 9;
                           int var21 = 15728880;
                           if (var18 != null && !var18.isEmpty()) {
                              class_5481 var22 = class_2561.method_43470("[" + var18 + "]").method_30937();
                              float var23 = -var12.method_30880(var22) / 2.0F;
                              float var24 = -var20 - 10;
                              var12.method_22942(var22, var23, var24, 0, false, var19, var2, class_6415.field_33993, var17, var21);
                              var12.method_22942(var22, var23, var24, var16, true, var19, var2, class_6415.field_33993, 0, var21);
                           }

                           for (int var26 = 0; var26 < var14; var26++) {
                              class_5481 var27 = (class_5481)var13.get(var26);
                              float var28 = -var12.method_30880(var27) / 2.0F;
                              float var25 = var26 * 9 - var20;
                              var12.method_22942(var27, var28, var25, 0, false, var19, var2, class_6415.field_33993, var17, var21);
                              var12.method_22942(var27, var28, var25, var15, true, var19, var2, class_6415.field_33993, 0, var21);
                           }

                           var1.method_22909();
                           var4.cancel();
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
