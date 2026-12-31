package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBatAndMineGuard;
import net.donila.friend.task.Sights;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Sights.class, remap = false)
public abstract class BoryaBatSightsMixin {
   @Inject(target = @Desc(value = "живое", args = Entity.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$excludeBatsFromAnimals(Entity var0, CallbackInfoReturnable<Boolean> var1) {
      if (BoryaBatAndMineGuard.isAmbientNonAnimal(var0)) {
         var1.setReturnValue(false);
      }
   }
}
