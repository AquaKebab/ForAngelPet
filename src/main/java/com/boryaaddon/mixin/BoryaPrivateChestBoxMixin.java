package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import net.donila.friend.box.Box;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Box.class, priority = 1200, remap = false)
public abstract class BoryaPrivateChestBoxMixin {
   @Inject(method = "trapped(Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$respectPrivateChest(class_1937 var0, class_2338 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 instanceof class_3218 var3 && var1 != null && BoryaSmartChestHelper.isChestProtected(var3, var1)) {
         var2.setReturnValue(true);
      }
   }
}
