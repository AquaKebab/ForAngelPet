package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2344;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_2344.class)
public final class FarmBlockMixin {
   @Inject(method = "turnToDirt", at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$softCatPaws(class_1297 entity, class_2680 state, class_1937 level, class_2338 pos, CallbackInfo ci) {
      if (entity instanceof BoryaEntity) {
         ci.cancel();
      }
   }
}
