package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Moves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, priority = 1200, remap = false)
public abstract class BoryaBodyNoRoofPillarMixin {
   @Inject(method = "body()Lnet/donila/friend/move/Moves$Body;", at = @At("RETURN"), cancellable = true, remap = false)
   private void boryaaddon$noDirtPillarNearHouse(CallbackInfoReturnable<Moves.Body> var1) {
      Moves.Body var2 = (Moves.Body)var1.getReturnValue();
      Moves.Body var3 = CoreBugFixHooks.sanitizeBoryaMoveBody((BoryaEntity)this, var2);
      if (var3 != var2) {
         var1.setReturnValue(var3);
      }
   }

   @Inject(target = @Desc(value = "плывётПоДелу", ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$preventWaterShorePingPong(CallbackInfoReturnable<Boolean> var1) {
      if (CoreBugFixHooks.shouldAllowIntentionalWaterCrossing((BoryaEntity)this)) {
         var1.setReturnValue(Boolean.TRUE);
      }
   }
}
