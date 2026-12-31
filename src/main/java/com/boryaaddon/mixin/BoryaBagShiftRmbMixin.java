package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaBag;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_3966;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaBag.class, remap = false)
public final class BoryaBagShiftRmbMixin {
   @Inject(
      method = "lambda$register$0(Lnet/minecraft/class_1657;Lnet/minecraft/class_1937;Lnet/minecraft/class_1268;Lnet/minecraft/class_1297;Lnet/minecraft/class_3966;)Lnet/minecraft/class_1269;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$disableShiftLmbBag(
      class_1657 var0, class_1937 var1, class_1268 var2, class_1297 var3, class_3966 var4, CallbackInfoReturnable<class_1269> var5
   ) {
      var5.setReturnValue(class_1269.field_5811);
   }
}
