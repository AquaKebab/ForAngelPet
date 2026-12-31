package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBugfixes281Helper;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaBed.class, priority = 1200, remap = false)
public abstract class BoryaBedAutoClaimFixMixin {
   @Inject(
      target = @Desc(value = "выбрать", args = {ServerLevel.class, HomeMemory.Дом.class, Set.class}, ret = BlockPos.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockSilentBedReclaimAfterBreak(
      ServerLevel var0, HomeMemory.Дом var1, Set<BlockPos> var2, CallbackInfoReturnable<BlockPos> var3
   ) {
      if (BoryaBugfixes281Helper.isAnyBedAutoClaimSuppressed(var0)) {
         var3.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "замена", args = ServerLevel.class, ret = BlockPos.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockSilentReplacementBed(ServerLevel var1, CallbackInfoReturnable<BlockPos> var2) {
      if (var1 != null && BoryaBugfixes281Helper.isBedAutoClaimSuppressed((BoryaBed)this, var1.getGameTime())) {
         var2.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "замена", args = {ServerLevel.class, BlockPos.class}), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockSilentReplacementRecord(ServerLevel var1, BlockPos var2, CallbackInfo var3) {
      if (var1 != null && BoryaBugfixes281Helper.isBedAutoClaimSuppressed((BoryaBed)this, var1.getGameTime())) {
         var3.cancel();
      }
   }

   @Inject(target = @Desc(value = "назначить", args = {BoryaEntity.class, BlockPos.class}), at = @At("HEAD"), remap = false)
   private void boryaaddon$clearSuppressOnManualAssign(BoryaEntity var1, BlockPos var2, CallbackInfo var3) {
      ServerLevel var4 = var1 != null && var1.level() instanceof ServerLevel var5 ? var5 : null;
      BoryaBugfixes281Helper.clearBedAutoClaimSuppression((BoryaBed)this, var4);
   }
}
