package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartMineHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.task.Добывает", remap = false)
public abstract class BoryaMineStuckGuardMixin {
   @Shadow(remap = false)
   private BlockPos цель;
   @Shadow(remap = false)
   private int кЦелиС;
   @Shadow(remap = false)
   private int бьюС;

   @Inject(method = "tick(Lnet/donila/friend/entity/BoryaEntity;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$guardStuckOreTarget(BoryaEntity var1, CallbackInfo var2) {
      if (BoryaSmartMineHelper.checkNativeMineStuck(var1, this.цель, this.кЦелиС, this.бьюС)) {
         this.цель = null;
         this.кЦелиС = 0;
         this.бьюС = 0;
      }
   }
}
