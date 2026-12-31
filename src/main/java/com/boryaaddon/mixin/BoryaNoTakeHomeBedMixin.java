package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_2338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.ПослеСна", priority = 1200, remap = false)
public abstract class BoryaNoTakeHomeBedMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$neverPickUpHomeBeds(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null) {
         if (var1.дом() != null && var1.дом().дом() != null) {
            HomeMemory.Дом var3 = var1.дом().дом();
            double var4 = var1.method_23317() - var3.x();
            double var6 = var1.method_23321() - var3.z();
            if (var4 * var4 + var6 * var6 <= 2500.0) {
               var2.setReturnValue(false);
               return;
            }
         }

         class_2338 var8 = var1.кровать() != null ? var1.кровать().где() : null;
         if (var8 != null && var1.method_24515().method_10262(var8) <= 1024.0) {
            var2.setReturnValue(false);
         }
      }
   }
}
