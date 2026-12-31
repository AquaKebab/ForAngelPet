package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaEmoteClient;
import java.util.List;
import net.donila.friend.client.Bubbles;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.gui.Font.DisplayMode;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Bubbles.class, priority = 1200, remap = false)
public abstract class BoryaBubbleColorMixin {
   private static int boryaaddon$lastWrapBoryaId = -1;
   private static String boryaaddon$lastWrapText = null;
   private static Font boryaaddon$lastWrapFont = null;
   private static List<FormattedCharSequence> boryaaddon$lastWrapLines = List.of();

   @Inject(
      method = "draw(Lnet/minecraft/world/entity/Entity;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$drawCatColoredBubble(Entity var0, PoseStack var1, MultiBufferSource var2, int var3, CallbackInfo var4) {
      if (var0 instanceof BoryaEntity var5 && !var0.isInvisible()) {
         Bubble var6 = var5.bubble();
         if (var6 != null) {
            String var7 = var6.текст();
            if (var7 != null && !var7.isEmpty()) {
               Minecraft var8 = Minecraft.getInstance();
               if (var8 != null && var8.level != null && var8.font != null) {
                  int var9 = BoryaEmoteClient.getFurColor(var5);
                  boolean var10 = BoryaEmoteClient.hasMultipleBoryas(var8.level);
                  if (var9 != 0 || var10) {
                     BoryaEmoteClient.trackBubbleRecency(var5, var7);
                     EntityRenderDispatcher var11 = var8.getEntityRenderDispatcher();
                     if (var11.distanceToSqr(var0) > 576.0) {
                        var4.cancel();
                     } else {
                        Font var12 = var8.font;
                        List var13;
                        if (var12 == boryaaddon$lastWrapFont && var5.getId() == boryaaddon$lastWrapBoryaId && var7.equals(boryaaddon$lastWrapText)) {
                           var13 = boryaaddon$lastWrapLines;
                        } else {
                           var13 = var12.split(Component.literal(var7), 140);
                           boryaaddon$lastWrapFont = var12;
                           boryaaddon$lastWrapBoryaId = var5.getId();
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
                           var1.pushPose();
                           var1.translate(0.0F, var0.getBbHeight() + 0.5F, 0.0F);
                           var1.mulPose(var11.cameraOrientation());
                           var1.scale(0.025F, -0.025F, 0.025F);
                           Matrix4f var19 = var1.last().pose();
                           int var20 = var14 * 9;
                           int var21 = 15728880;
                           if (var18 != null && !var18.isEmpty()) {
                              FormattedCharSequence var22 = Component.literal("[" + var18 + "]").getVisualOrderText();
                              float var23 = -var12.width(var22) / 2.0F;
                              float var24 = -var20 - 10;
                              var12.drawInBatch(var22, var23, var24, 0, false, var19, var2, DisplayMode.NORMAL, var17, var21);
                              var12.drawInBatch(var22, var23, var24, var16, true, var19, var2, DisplayMode.NORMAL, 0, var21);
                           }

                           for (int var26 = 0; var26 < var14; var26++) {
                              FormattedCharSequence var27 = (FormattedCharSequence)var13.get(var26);
                              float var28 = -var12.width(var27) / 2.0F;
                              float var25 = var26 * 9 - var20;
                              var12.drawInBatch(var27, var28, var25, 0, false, var19, var2, DisplayMode.NORMAL, var17, var21);
                              var12.drawInBatch(var27, var28, var25, var15, true, var19, var2, DisplayMode.NORMAL, 0, var21);
                           }

                           var1.popPose();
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
