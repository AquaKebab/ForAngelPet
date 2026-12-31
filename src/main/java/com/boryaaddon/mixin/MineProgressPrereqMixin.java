package com.boryaaddon.mixin;

import net.donila.friend.skills.MineProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MineProgress.class, remap = false)
public abstract class MineProgressPrereqMixin {
   @Inject(target = @Desc(value = "взять", args = String.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$enforceTorchPrereq(String var0, CallbackInfoReturnable<Boolean> var1) {
      if ("факел".equals(var0) && !MineProgress.взят("к2")) {
         var1.setReturnValue(false);
      }
   }
}
