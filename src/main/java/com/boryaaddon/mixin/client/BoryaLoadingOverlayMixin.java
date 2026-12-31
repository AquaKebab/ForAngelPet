package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaLoadingScreenClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LoadingOverlay.class, remap = false)
public abstract class BoryaLoadingOverlayMixin {
   @Shadow(remap = false)
   @Final
   private Minecraft minecraft;
   @Shadow(remap = false)
   @Final
   private boolean fadeIn;
   @Shadow(remap = false)
   private float currentProgress;
   @Shadow(remap = false)
   private long fadeOutStart;

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderBoryaFishingLoading(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!this.fadeIn) {
         if (this.minecraft != null && this.minecraft.getOverlay() == this) {
            long var6 = Util.getMillis();
            float var8 = this.fadeOutStart > -1L ? (float)(var6 - this.fadeOutStart) / 1000.0F : -1.0F;
            if (!(var8 >= 2.0F)) {
               float var9 = var8 >= 1.0F ? 1.0F - Mth.clamp(var8 - 1.0F, 0.0F, 1.0F) : 1.0F;
               if (!(var9 <= 0.02F)) {
                  float var10 = var8 >= 1.0F ? 0.0F : 1.0F - Mth.clamp(var8, 0.0F, 1.0F);
                  int var11 = var1.guiWidth();
                  int var12 = var1.guiHeight();

                  try {
                     BoryaLoadingScreenClient.renderFishingScene(var1, var11, var12, this.currentProgress, var9, var10, var8 >= 0.0F, var6);
                  } catch (Throwable var17) {
                  } finally {
                     RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                     RenderSystem.defaultBlendFunc();
                     RenderSystem.disableBlend();
                     RenderSystem.enableDepthTest();
                  }
               }
            }
         }
      }
   }
}
