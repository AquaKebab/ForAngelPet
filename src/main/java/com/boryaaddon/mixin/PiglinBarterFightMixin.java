package com.boryaaddon.mixin;

import com.boryaaddon.ai.PiglinBarterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.minecraft.class_1308;
import net.minecraft.class_4836;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Fight.class, priority = 900, remap = false)
public abstract class PiglinBarterFightMixin {
   @Inject(target = @Desc(value = "возьмётся", args = {BoryaEntity.class, class_1308.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$noEngageRegularPiglinDuringBarter(BoryaEntity var0, class_1308 var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 instanceof class_4836 && PiglinBarterHelper.isBarteringActive(var0)) {
         var2.setReturnValue(false);
      }
   }

   @Inject(target = @Desc(value = "кого", args = BoryaEntity.class, ret = class_1308.class), at = @At("RETURN"), cancellable = true)
   private void boryaaddon$skipRegularPiglinTargetDuringBarter(BoryaEntity var1, CallbackInfoReturnable<class_1308> var2) {
      if (var2.getReturnValue() instanceof class_4836 && PiglinBarterHelper.isBarteringActive(var1)) {
         var2.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "ударить", args = {BoryaEntity.class, class_1308.class, long.class, boolean.class}), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$cancelMeleeOnRegularPiglinDuringBarter(BoryaEntity var1, class_1308 var2, long var3, boolean var5, CallbackInfo var6) {
      if (var2 instanceof class_4836 && PiglinBarterHelper.isBarteringActive(var1)) {
         var6.cancel();
      }
   }

   @Inject(target = @Desc(value = "выстрел", args = {BoryaEntity.class, class_1308.class, long.class}), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$cancelBowOnRegularPiglinDuringBarter(BoryaEntity var1, class_1308 var2, long var3, CallbackInfo var5) {
      if (var2 instanceof class_4836 && PiglinBarterHelper.isBarteringActive(var1)) {
         var5.cancel();
      }
   }
}
