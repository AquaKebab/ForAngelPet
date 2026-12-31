package com.boryaaddon.mixin;

import net.donila.friend.wheel.WheelShow;
import net.minecraft.class_2540;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = WheelShow.class, remap = false)
public abstract class WheelShowNullSafeMixin {
   @Redirect(
      method = "write(Lnet/minecraft/class_2540;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_2540;method_10814(Ljava/lang/String;)Lnet/minecraft/class_2540;"),
      require = 1,
      remap = false
   )
   private class_2540 boryaaddon$nullSafeUtf(class_2540 var1, String var2) {
      return var1.method_10814(var2 == null ? "" : var2);
   }
}
