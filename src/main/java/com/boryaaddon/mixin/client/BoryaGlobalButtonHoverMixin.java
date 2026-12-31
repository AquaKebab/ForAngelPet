package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaButtonHoverClient;
import net.minecraft.class_332;
import net.minecraft.class_339;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_339.class, remap = false)
public abstract class BoryaGlobalButtonHoverMixin {
   @Shadow(remap = false)
   protected float field_22765;

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderGlobalButtonHover(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      class_339 var6 = (class_339)this;
      BoryaButtonHoverClient.renderGlobalHover(var6, var1, var2, var3, this.field_22765);
   }
}
