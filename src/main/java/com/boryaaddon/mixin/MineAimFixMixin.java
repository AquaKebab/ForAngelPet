package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Добывает;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Добывает.class)
public final class MineAimFixMixin {
   @Shadow(remap = false)
   private BlockPos цель;

   @Inject(method = "tick", at = @At("TAIL"), remap = false)
   private void boryaaddon$aimHeadAtTargetOre(BoryaEntity borya, CallbackInfo ci) {
      if (borya != null && this.цель != null && borya.level() instanceof ServerLevel sl) {
         double dSq = borya.distanceToSqr(this.цель.getX() + 0.5, this.цель.getY() + 0.5, this.цель.getZ() + 0.5);
         if (!(dSq > 36.0)) {
            AddonBoryaState.Data st = AddonBoryaState.of(borya);
            st.activeMineAimPos = this.цель.immutable();
            BlockState bs = sl.getBlockState(this.цель);
            if (!bs.isAir()) {
               st.activeMineAimState = bs;
            }

            st.activeMineAimUntilTick = sl.getGameTime() + 6L;
            borya.eyes().смотреть(Vec3.atCenterOf(this.цель), false);
         }
      }
   }
}
