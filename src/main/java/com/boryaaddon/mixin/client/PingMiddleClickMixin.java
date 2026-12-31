package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPingClient;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, remap = false)
public abstract class PingMiddleClickMixin {
   @Inject(method = "pickBlock()V", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$openPingWheelOnMiddleClick(CallbackInfo var1) {
      if (BoryaPingClient.tryInterceptMiddleClick((Minecraft)this)) {
         var1.cancel();
      }
   }
}
