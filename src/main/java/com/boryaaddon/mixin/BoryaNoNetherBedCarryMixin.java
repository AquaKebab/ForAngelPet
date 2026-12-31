package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.BedCarry;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BedCarry.class, priority = 1200, remap = false)
public abstract class BoryaNoNetherBedCarryMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockUnsafeDimensionBedCarry(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && var1.level() instanceof ServerLevel var3 && !var3.dimensionType().comp_648()) {
         var2.setReturnValue(false);
      }
   }
}
