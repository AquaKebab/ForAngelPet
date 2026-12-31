package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaVehicleHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1688;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1297.class, priority = 1100, remap = false)
public abstract class BoryaVehicleRideMixin {
   @Inject(method = "method_55668(Lnet/minecraft/class_1297;)Lnet/minecraft/class_243;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$fixVehicleSeatHeight(class_1297 var1, CallbackInfoReturnable<class_243> var2) {
      if (this instanceof BoryaEntity var3) {
         var2.setReturnValue(new class_243(0.0, 0.6 * var3.method_55693(), 0.0));
      }
   }

   @Inject(method = "method_5873(Lnet/minecraft/class_1297;Z)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockPassiveMinecartReboard(class_1297 var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof BoryaEntity var4
         && !var2
         && !var4.method_37908().field_9236
         && var1 instanceof class_1688
         && !BoryaVehicleHelper.isIntentionalCartBoard()
         && BoryaVehicleHelper.isCartCooldownActive(var4)) {
         var3.setReturnValue(false);
      }
   }
}
