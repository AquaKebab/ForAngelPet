package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBatAndMineGuard;
import net.donila.friend.talk.HearBorya;
import net.minecraft.class_1308;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HearBorya.class, remap = false)
public abstract class BoryaBatNoHearMixin {
   @Shadow(remap = false)
   @Final
   private class_1308 зверь;

   @Inject(method = "method_6264", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$batsDoNotListenLikeAnimals(CallbackInfoReturnable<Boolean> var1) {
      if (BoryaBatAndMineGuard.isAmbientNonAnimal(this.зверь)) {
         var1.setReturnValue(false);
      }
   }
}
