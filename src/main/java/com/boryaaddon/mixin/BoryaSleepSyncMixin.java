package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Sleep.class, priority = 1200, remap = false)
public abstract class BoryaSleepSyncMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockUnsafeDimensionSleep(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && var1.level() instanceof ServerLevel var3 && !var3.dimensionType().comp_648()) {
         if (var1.isSleeping()) {
            var1.stopSleeping();
         }

         var2.setReturnValue(false);
      }
   }

   @Inject(target = @Desc(value = "спитДолго", args = BoryaEntity.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$syncSleepingForNightSkip(BoryaEntity var0, CallbackInfoReturnable<Boolean> var1) {
      if (BoryaPortalAndSleepHelper.hasSleptLongEnough(var0)) {
         var1.setReturnValue(true);
      }
   }

   @Inject(target = @Desc(value = "идётСпать", args = BoryaEntity.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$syncHeadingToBed(BoryaEntity var0, CallbackInfoReturnable<Boolean> var1) {
      if (BoryaPortalAndSleepHelper.isHeadingToBed(var0)) {
         var1.setReturnValue(true);
      }
   }
}
