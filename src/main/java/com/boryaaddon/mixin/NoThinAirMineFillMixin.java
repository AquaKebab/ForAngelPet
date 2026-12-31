package com.boryaaddon.mixin;

import net.donila.friend.task.СвояШахта;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = СвояШахта.class, remap = false)
public abstract class NoThinAirMineFillMixin {
   @Inject(target = @Desc(value = "засыпатьИЗабыть", args = class_3218.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$noThinAirMineBackfill(class_3218 var1, CallbackInfo var2) {
      var2.cancel();
   }
}
