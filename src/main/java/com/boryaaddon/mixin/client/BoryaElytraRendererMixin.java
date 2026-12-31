package com.boryaaddon.mixin.client;

import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.WalkerRenderer;
import net.minecraft.class_979;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaRenderer.class, remap = false)
public abstract class BoryaElytraRendererMixin extends WalkerRenderer {
   protected BoryaElytraRendererMixin(class_5618 var1) {
      super(var1);
   }

   @Inject(method = "<init>(Lnet/minecraft/class_5617$class_5618;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$addElytraLayer(class_5618 var1, CallbackInfo var2) {
      if (var1 != null) {
         this.method_4046(new class_979(this, var1.method_32170()));
      }
   }
}
