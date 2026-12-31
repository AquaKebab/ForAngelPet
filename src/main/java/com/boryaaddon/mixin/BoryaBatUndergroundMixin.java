package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBatAndMineGuard;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.ПодЗемлёй", remap = false)
public abstract class BoryaBatUndergroundMixin {
   @Inject(
      target = @Desc(value = "виденЗверь", args = {class_3218.class, BoryaEntity.class}, ret = class_1297.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$ignoreBatsAsCaveAnimals(class_3218 var0, BoryaEntity var1, CallbackInfoReturnable<class_1297> var2) {
      if (BoryaBatAndMineGuard.isAmbientNonAnimal((class_1297)var2.getReturnValue())) {
         var2.setReturnValue(null);
      }
   }
}
