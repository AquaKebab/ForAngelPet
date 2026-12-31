package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ServerLevel.class, priority = 1100, remap = false)
public abstract class MiningSwingFixMixin {
   @Inject(method = "destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V", at = @At("HEAD"))
   private void boryaaddon$swingArmOnBlockCrack(int var1, BlockPos var2, int var3, CallbackInfo var4) {
      if (var3 >= 0 && var3 <= 9) {
         ServerLevel var5 = (ServerLevel)this;
         if (var5.getEntity(var1) instanceof BoryaEntity var7) {
            BoryaSmartBrain.forceVisibleSwing(var7, var5, false);
         }
      }
   }
}
