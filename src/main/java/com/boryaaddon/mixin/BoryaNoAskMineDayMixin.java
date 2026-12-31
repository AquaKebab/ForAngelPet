package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBatAndMineGuard;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ПроситсяДнём;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ПроситсяДнём.class, remap = false)
public abstract class BoryaNoAskMineDayMixin {
   @Inject(method = "claims", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$noAskMineDayWhenAlreadyInMine(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (BoryaBatAndMineGuard.shouldSuppressMineAsk(var1)) {
         var2.setReturnValue(false);
      }
   }
}
