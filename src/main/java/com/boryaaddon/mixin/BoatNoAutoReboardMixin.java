package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, remap = false)
public abstract class BoatNoAutoReboardMixin {
   @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$blockPassiveBoatReboardDuringCooldown(Entity var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof BoryaEntity var4 && var1 instanceof Boat && !BoryaSmartBrain.isIntentionalBoard() && BoryaSmartBrain.isBoatCooldownActive(var4)
         )
       {
         var3.setReturnValue(false);
      }
   }
}
