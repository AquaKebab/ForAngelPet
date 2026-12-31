package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1690;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1297.class, remap = false)
public abstract class BoatNoAutoReboardMixin {
   @Inject(method = "method_5873(Lnet/minecraft/class_1297;Z)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$blockPassiveBoatReboardDuringCooldown(class_1297 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof BoryaEntity var4 && var1 instanceof class_1690 && !BoryaSmartBrain.isIntentionalBoard() && BoryaSmartBrain.isBoatCooldownActive(var4)
         )
       {
         var3.setReturnValue(false);
      }
   }
}
