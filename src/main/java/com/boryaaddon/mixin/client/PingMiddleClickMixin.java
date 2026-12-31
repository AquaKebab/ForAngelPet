package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPingClient;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_310.class, remap = false)
public abstract class PingMiddleClickMixin {
   @Inject(method = "method_1511()V", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$openPingWheelOnMiddleClick(CallbackInfo var1) {
      if (BoryaPingClient.tryInterceptMiddleClick((class_310)this)) {
         var1.cancel();
      }
   }
}
