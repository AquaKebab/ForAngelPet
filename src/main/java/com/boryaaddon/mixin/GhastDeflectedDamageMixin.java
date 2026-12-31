package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1282;
import net.minecraft.class_1571;
import net.minecraft.class_1674;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1571.class, remap = false)
public abstract class GhastDeflectedDamageMixin {
   @Inject(method = "method_44320(Lnet/minecraft/class_1282;)Z", at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$allowBoryaDeflectedFireballKill(class_1282 var0, CallbackInfoReturnable<Boolean> var1) {
      if (!var1.getReturnValueZ() && var0 != null && var0.method_5526() instanceof class_1674 && var0.method_5529() instanceof BoryaEntity) {
         var1.setReturnValue(true);
      }
   }
}
