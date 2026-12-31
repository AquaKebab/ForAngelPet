package com.boryaaddon.mixin;

import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.RainWaterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Hide;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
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
            if (var1.method_37908() instanceof class_3218 var3) {
               class_2338 var6 = var1.method_24515();
               class_2338 var5 = var6.method_10084();
               if (!var3.method_8311(var5) && !var3.method_8520(var5) && !var3.method_8520(var6)) {
                  var2.setReturnValue(false);
               }
            }
         } else {
            var2.setReturnValue(false);
         }
      }
   }
}
