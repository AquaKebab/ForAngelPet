package com.boryaaddon.mixin;

import com.boryaaddon.skills.BagArmorRules;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.okno.ОкноБори$Броня", remap = false)
public abstract class BoryaBagArmorLockMixin {
   @Shadow(remap = false)
   @Final
   private BoryaEntity боря;

   @Inject(method = "method_5437(ILnet/minecraft/class_1799;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$enforceArmorSkillLock(int slot, class_1799 stack, CallbackInfoReturnable<Boolean> cir) {
      if (!BagArmorRules.permits(slot, stack, this.боря == null, false)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "method_5447(ILnet/minecraft/class_1799;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardArmorWrite(int slot, class_1799 stack, CallbackInfo ci) {
      if (this.боря != null && !BagArmorRules.permits(slot, stack, false, true)) {
         ci.cancel();
      }
   }
}
