package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ДеревянныеВещи.class)
public final class CraftStandFixMixin {
   @Inject(
      target = @Desc(value = "гдеВстать", args = {ServerLevel.class, BoryaEntity.class, BlockPos.class}, ret = BlockPos.class),
      at = @At("RETURN"),
      cancellable = true
   )
   private static void boryaaddon$fallbackStandSpot(ServerLevel sl, BoryaEntity borya, BlockPos target, CallbackInfoReturnable<BlockPos> cir) {
      if (cir.getReturnValue() == null && sl != null && borya != null && target != null) {
         BlockPos best = null;
         double bestScore = Double.MAX_VALUE;

         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               if (dx != 0 || dz != 0) {
                  int distSqTarget = dx * dx + dz * dz;
                  if (distSqTarget <= 5) {
                     for (int dy = -1; dy <= 2; dy++) {
                        BlockPos cand = target.offset(dx, dy, dz);
                        if (isLenientStandable(sl, cand)) {
                           double score = distSqTarget * 6.0 + cand.distToCenterSqr(borya.position()) * 0.25 + Math.abs(dy) * 2.0;
                           if (score < bestScore) {
                              bestScore = score;
                              best = cand.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }

         if (best != null) {
            cir.setReturnValue(best);
         }
      }
   }

   private static boolean isLenientStandable(ServerLevel sl, BlockPos pos) {
      if (sl.getFluidState(pos).isEmpty() && sl.getFluidState(pos.above()).isEmpty()) {
         BlockState feet = sl.getBlockState(pos);
         BlockState head = sl.getBlockState(pos.above());
         BlockState floor = sl.getBlockState(pos.below());
         return !feet.blocksMotion() && !head.blocksMotion() ? !floor.getCollisionShape(sl, pos.below()).isEmpty() : false;
      } else {
         return false;
      }
   }
}
