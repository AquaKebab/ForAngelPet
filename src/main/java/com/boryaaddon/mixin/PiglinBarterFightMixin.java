package com.boryaaddon.mixin;

import com.boryaaddon.ai.PiglinBarterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Fight.class, priority = 900, remap = false)
public abstract class PiglinBarterFightMixin {
   @Inject(target = @Desc(value = "возьмётся", args = {BoryaEntity.class, Mob.class}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$noEngageRegularPiglinDuringBarter(BoryaEntity var0, Mob var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 instanceof Piglin && PiglinBarterHelper.isBarteringActive(var0)) {
         var2.setReturnValue(false);
      }
   }

   @Inject(target = @Desc(value = "кого", args = BoryaEntity.class, ret = Mob.class), at = @At("RETURN"), cancellable = true)
   private void boryaaddon$skipRegularPiglinTargetDuringBarter(BoryaEntity var1, CallbackInfoReturnable<Mob> var2) {
      if (var2.getReturnValue() instanceof Piglin && PiglinBarterHelper.isBarteringActive(var1)) {
         var2.setReturnValue(null);
      }
   }

   @Inject(target = @Desc(value = "ударить", args = {BoryaEntity.class, Mob.class, long.class, boolean.class}), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$cancelMeleeOnRegularPiglinDuringBarter(BoryaEntity var1, Mob var2, long var3, boolean var5, CallbackInfo var6) {
      if (var2 instanceof Piglin && PiglinBarterHelper.isBarteringActive(var1)) {
         var6.cancel();
      }
   }

   @Inject(target = @Desc(value = "выстрел", args = {BoryaEntity.class, Mob.class, long.class}), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$cancelBowOnRegularPiglinDuringBarter(BoryaEntity var1, Mob var2, long var3, CallbackInfo var5) {
      if (var2 instanceof Piglin && PiglinBarterHelper.isBarteringActive(var1)) {
         var5.cancel();
      }
   }
}
