package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.CompanionTrail;
import net.donila.friend.entity.BoryaEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Follow", priority = 1200, remap = false)
public abstract class BoryaFollowStopMixin {
   @Shadow(remap = false)
   private int rest;
   @Shadow(remap = false)
   private int неДошёл;

   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockFollowInStayMode(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (BoryaFollowHelper.isStayMode(var1)) {
         var2.setReturnValue(false);
      }
   }

   @Inject(method = "done(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$finishFollowInStayMode(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (BoryaFollowHelper.isStayMode(var1)) {
         var2.setReturnValue(true);
      }
   }

   @Inject(method = "tick(Lnet/donila/friend/entity/BoryaEntity;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$clearStuckFollowRest(BoryaEntity var1, CallbackInfo var2) {
      if (BoryaTaczCompatHelper.isActivelyShootingGun(var1)) {
         var2.cancel();
      } else {
         if (BoryaFollowHelper.consumeFollowRestReset(var1)) {
            this.rest = CompanionTrail.grace(var1);
            this.неДошёл = 0;
         }
      }
   }
}
