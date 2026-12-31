package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import com.boryaaddon.ai.BoryaXpShareHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Level.class, remap = false)
public abstract class MiningBreakSwingMixin {
   @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"))
   private void boryaaddon$swingArmOnBlockBreak(BlockPos var1, boolean var2, Entity var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if (var3 instanceof BoryaEntity var6 && this instanceof ServerLevel var7) {
         BoryaXpShareHelper.onBoryaMinedBlock(var6, var7, var1, var7.getBlockState(var1));
         BoryaSmartBrain.forceVisibleSwing(var6, var7, true);
      }
   }
}
