package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBatAndMineGuard;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.ПодЗемлёй", remap = false)
public abstract class BoryaBatUndergroundMixin {
   @Inject(
      target = @Desc(value = "виденЗверь", args = {ServerLevel.class, BoryaEntity.class}, ret = Entity.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$ignoreBatsAsCaveAnimals(ServerLevel var0, BoryaEntity var1, CallbackInfoReturnable<Entity> var2) {
      if (BoryaBatAndMineGuard.isAmbientNonAnimal((Entity)var2.getReturnValue())) {
         var2.setReturnValue(null);
      }
   }
}
