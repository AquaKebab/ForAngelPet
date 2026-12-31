package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Sleep.class, priority = 1200, remap = false)
public abstract class BoryaSleepGazeMixin {
   @Inject(target = @Desc(value = "глядеть", args = {BoryaEntity.class, Vec3.class}), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$noSleepGazeThroughWall(BoryaEntity var1, Vec3 var2, CallbackInfo var3) {
      if (var1 != null && var2 != null && var1.level() instanceof ServerLevel var4 && !CoreBugFixHooks.hasLineOfSightToPoint(var1, var4, var2)) {
         var3.cancel();
      }
   }

   @Inject(
      target = @Desc(value = "рядом", args = {BoryaEntity.class, BlockPos.class}, ret = boolean.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$noLieDownThroughWall(BoryaEntity var0, BlockPos var1, CallbackInfoReturnable<Boolean> var2) {
      if (Boolean.TRUE.equals(var2.getReturnValue())
         && var0 != null
         && var1 != null
         && var0.level() instanceof ServerLevel var3
         && !CoreBugFixHooks.canPhysicallyEnterBed(var0, var3, var1)) {
         var2.setReturnValue(false);
      }
   }
}
