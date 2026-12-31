package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaVehicleHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Entity.class, priority = 1100, remap = false)
public abstract class BoryaVehicleRideMixin {
   @Inject(method = "getVehicleAttachmentPoint(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$fixVehicleSeatHeight(Entity var1, CallbackInfoReturnable<Vec3> var2) {
      if (this instanceof BoryaEntity var3) {
         var2.setReturnValue(new Vec3(0.0, 0.6 * var3.getScale(), 0.0));
      }
   }

   @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockPassiveMinecartReboard(Entity var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof BoryaEntity var4
         && !var2
         && !var4.level().isClientSide()
         && var1 instanceof AbstractMinecart
         && !BoryaVehicleHelper.isIntentionalCartBoard()
         && BoryaVehicleHelper.isCartCooldownActive(var4)) {
         var3.setReturnValue(false);
      }
   }
}
