package com.boryaaddon.mixin;

import com.boryaaddon.ai.PiglinBarterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_4836;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1309.class, remap = false)
public abstract class PiglinBarterNoDamageMixin {
   @Inject(method = "method_5643(Lnet/minecraft/class_1282;F)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$protectRegularPiglinFromBoryaDuringBarter(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof class_4836 && var1 != null) {
         BoryaEntity var4 = null;
         if (var1.method_5529() instanceof BoryaEntity var5) {
            var4 = var5;
         } else if (var1.method_5526() instanceof BoryaEntity var6) {
            var4 = var6;
         }

         if (var4 != null && PiglinBarterHelper.isBarteringActive(var4)) {
            var3.setReturnValue(false);
         }
      }
   }
}
