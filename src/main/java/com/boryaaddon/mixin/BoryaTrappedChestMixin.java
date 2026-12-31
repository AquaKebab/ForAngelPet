package com.boryaaddon.mixin;

import net.donila.friend.box.Box;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2531;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Box.class, remap = false)
public abstract class BoryaTrappedChestMixin {
   @Inject(
      target = @Desc(value = "trapped", args = {class_1937.class, class_2338.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowSafeTrappedChests(class_1937 var0, class_2338 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null) {
         if (!(var0.method_8320(var1).method_26204() instanceof class_2531)) {
            var2.setReturnValue(false);
         } else {
            for (class_2350 var6 : class_2350.values()) {
               if (isTrapMechanism(var0.method_8320(var1.method_10093(var6)).method_26204())) {
                  var2.setReturnValue(true);
                  return;
               }
            }

            if (isTrapMechanism(var0.method_8320(var1.method_10087(2)).method_26204())) {
               var2.setReturnValue(true);
            } else {
               var2.setReturnValue(false);
            }
         }
      }
   }

   private static boolean isTrapMechanism(class_2248 var0) {
      return var0 == class_2246.field_10375
         || var0 == class_2246.field_10091
         || var0 == class_2246.field_10450
         || var0 == class_2246.field_10377
         || var0 == class_2246.field_10200
         || var0 == class_2246.field_10228
         || var0 == class_2246.field_10560
         || var0 == class_2246.field_10615;
   }
}
