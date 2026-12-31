package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Плавильня")
public final class SmelterReachMixin {
   @Shadow(remap = false)
   private class_2338 печка;

   @Inject(target = @Desc(value = "подойти", args = {BoryaEntity.class, class_3218.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$allowDiagonalFurnaceReach(BoryaEntity borya, class_3218 sl, CallbackInfoReturnable<Boolean> cir) {
      int var4 = CoreBugFixHooks.handleStationApproach(borya, sl, this.печка);
      if (var4 == 1) {
         borya.stop();
         cir.setReturnValue(Boolean.TRUE);
      } else {
         if (var4 == 0) {
            cir.setReturnValue(Boolean.FALSE);
         }
      }
   }
}
