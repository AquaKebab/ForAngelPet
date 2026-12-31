package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaTitleEasterEggClient;
import net.minecraft.class_156;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_442.class, remap = false)
public abstract class BoryaTitleScreenMixin {
   @Shadow(remap = false)
   private boolean field_18222;
   @Shadow(remap = false)
   private long field_17772;

   @Unique
   private float boryaaddon$computeFadeAlpha() {
      if (!this.field_18222) {
         return 1.0F;
      }

      if (this.field_17772 <= 0L) {
         return 0.0F;
      }

      float var1 = class_3532.method_15363((float)(class_156.method_658() - this.field_17772) / 2000.0F, 0.0F, 1.0F);
      return class_3532.method_37958(var1, 0.5F, 1.0F, 0.0F, 1.0F);
   }

   @Inject(method = "method_25426()V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$onTitleInit(CallbackInfo var1) {
      BoryaTitleEasterEggClient.onTitleInit();
   }

   @Inject(
      method = "method_25394(Lnet/minecraft/class_332;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_437;method_25394(Lnet/minecraft/class_332;IIF)V"),
      require = 0,
      remap = false
   )
   private void boryaaddon$renderBehindTitleWidgets(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_442 var6 = (class_442)this;
      BoryaTitleEasterEggClient.renderBehindWidgets(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(
      method = "method_25394(Lnet/minecraft/class_332;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_8020;method_48209(Lnet/minecraft/class_332;IF)V"),
      require = 0,
      remap = false
   )
   private void boryaaddon$renderBoryaBehindLogo(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_442 var6 = (class_442)this;
      BoryaTitleEasterEggClient.renderBehindLogo(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderBoryaInFrontOfLogo(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_442 var6 = (class_442)this;
      BoryaTitleEasterEggClient.renderInFrontOfLogo(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(method = "method_25402(DDI)Z", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$onTitleMouseClick(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      class_442 var7 = (class_442)this;
      if (BoryaTitleEasterEggClient.handleClick(var7, var1, var3, var5)) {
         var6.setReturnValue(true);
      }
   }
}
