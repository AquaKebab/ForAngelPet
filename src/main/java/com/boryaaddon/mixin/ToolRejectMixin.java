package com.boryaaddon.mixin;

import net.donila.friend.task.Инструменты;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Инструменты.class)
public final class ToolRejectMixin {
   @Inject(target = @Desc(value = "род", args = class_1799.class, ret = Инструменты.Род.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$allowFishingRod(class_1799 stack, CallbackInfoReturnable<Инструменты.Род> cir) {
      if (stack != null && !stack.method_7960() && stack.method_7909() instanceof class_1787) {
         cir.setReturnValue(null);
      }
   }
}
