package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Плавильня")
public final class SmelterReachMixin {
   @Shadow(remap = false)
   private BlockPos печка;

   @Inject(target = @Desc(value = "подойти", args = {BoryaEntity.class, ServerLevel.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$allowDiagonalFurnaceReach(BoryaEntity borya, ServerLevel sl, CallbackInfoReturnable<Boolean> cir) {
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
