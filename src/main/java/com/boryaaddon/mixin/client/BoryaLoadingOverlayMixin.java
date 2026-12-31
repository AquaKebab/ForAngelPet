package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaLoadingScreenClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_425;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_425.class, remap = false)
public abstract class BoryaLoadingOverlayMixin {
   @Shadow(remap = false)
   @Final
   private class_310 field_18217;
   @Shadow(remap = false)
   @Final
   private boolean field_18219;
   @Shadow(remap = false)
   private float field_17770;
   @Shadow(remap = false)
   private long field_17771;

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderBoryaFishingLoading(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (!this.field_18219) {
         if (this.field_18217 != null && this.field_18217.method_18506() == this) {
            long var6 = class_156.method_658();
            float var8 = this.field_17771 > -1L ? (float)(var6 - this.field_17771) / 1000.0F : -1.0F;
            if (!(var8 >= 2.0F)) {
               float var9 = var8 >= 1.0F ? 1.0F - class_3532.method_15363(var8 - 1.0F, 0.0F, 1.0F) : 1.0F;
               if (!(var9 <= 0.02F)) {
                  float var10 = var8 >= 1.0F ? 0.0F : 1.0F - class_3532.method_15363(var8, 0.0F, 1.0F);
                  int var11 = var1.method_51421();
                  int var12 = var1.method_51443();

                  try {
                     BoryaLoadingScreenClient.renderFishingScene(var1, var11, var12, this.field_17770, var9, var10, var8 >= 0.0F, var6);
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
