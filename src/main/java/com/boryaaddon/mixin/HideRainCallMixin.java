package com.boryaaddon.mixin;

import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.RainWaterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Hide;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Hide.class, remap = false)
public final class HideRainCallMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$allowReluctantRainExit(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null) {
         if (!ElytraFlightHelper.isFlying(var1) && !RainWaterHelper.shouldOverrideRainHide(var1)) {
            if (var1.level() instanceof ServerLevel var3) {
               BlockPos var6 = var1.blockPosition();
               BlockPos var5 = var6.above();
               if (!var3.canSeeSky(var5) && !var3.isRainingAt(var5) && !var3.isRainingAt(var6)) {
                  var2.setReturnValue(false);
               }
            }
         } else {
            var2.setReturnValue(false);
         }
      }
   }
}
