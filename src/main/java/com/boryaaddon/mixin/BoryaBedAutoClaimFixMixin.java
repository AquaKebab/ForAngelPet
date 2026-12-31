package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBugfixes281Helper;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaBed.class, priority = 1200, remap = false)
public abstract class BoryaBedAutoClaimFixMixin {
   @Inject(
      target = @Desc(value = "выбрать", args = {class_3218.class, HomeMemory.Дом.class, Set.class}, ret = class_2338.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockSilentBedReclaimAfterBreak(
      class_3218 var0, HomeMemory.Дом var1, Set<class_2338> var2, CallbackInfoReturnable<class_2338> var3
   ) {
      if (BoryaBugfixes281Helper.isAnyBedAutoClaimSuppressed(var0)) {
         var3.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "замена", args = class_3218.class, ret = class_2338.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockSilentReplacementBed(class_3218 var1, CallbackInfoReturnable<class_2338> var2) {
      if (var1 != null && BoryaBugfixes281Helper.isBedAutoClaimSuppressed((BoryaBed)this, var1.method_8510())) {
         var2.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "замена", args = {class_3218.class, class_2338.class}), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockSilentReplacementRecord(class_3218 var1, class_2338 var2, CallbackInfo var3) {
      if (var1 != null && BoryaBugfixes281Helper.isBedAutoClaimSuppressed((BoryaBed)this, var1.method_8510())) {
         var3.cancel();
      }
   }

   @Inject(target = @Desc(value = "назначить", args = {BoryaEntity.class, class_2338.class}), at = @At("HEAD"), remap = false)
   private void boryaaddon$clearSuppressOnManualAssign(BoryaEntity var1, class_2338 var2, CallbackInfo var3) {
      class_3218 var4 = var1 != null && var1.method_37908() instanceof class_3218 var5 ? var5 : null;
      BoryaBugfixes281Helper.clearBedAutoClaimSuppression((BoryaBed)this, var4);
   }
}
