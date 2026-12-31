package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaBed.class, priority = 1200, remap = false)
public abstract class BoryaBedSightMixin {
   @Shadow(remap = false)
   private class_2338 где;

   @Inject(
      target = @Desc(value = "видитМесто", args = {BoryaEntity.class, class_2338.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$requireBedLineOfSight(BoryaEntity var0, class_2338 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var3 && !CoreBugFixHooks.hasLineOfSightToBlock(var0, var3, var1)) {
         var2.setReturnValue(false);
      }
   }

   @Inject(target = @Desc(value = "сказатьПроНовую", args = BoryaEntity.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$noNewBedGazeThroughWall(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && this.где != null && var1.method_37908() instanceof class_3218 var3 && !CoreBugFixHooks.hasLineOfSightToBlock(var1, var3, this.где)) {
         var2.cancel();
      }
   }
}
