package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Снаряжение;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Снаряжение.class, priority = 1100, remap = false)
public abstract class BoryaWeaponHandGuardMixin {
   @Inject(target = @Desc(value = "тик", args = BoryaEntity.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$protectVisualPropsAndEating(BoryaEntity var1, CallbackInfo var2) {
      try {
         if (CoreBugFixHooks.shouldFreezeEquipmentHandSwap(var1)) {
            var2.cancel();
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(target = @Desc(value = "тик", args = BoryaEntity.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$guardMainHand(BoryaEntity var1, CallbackInfo var2) {
      try {
         BoryaBaseFixesHelper.guardMainHandFromJunk(var1);
      } catch (Throwable var4) {
      }
   }
}
