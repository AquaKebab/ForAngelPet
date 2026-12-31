package com.boryaaddon.mixin;

import com.boryaaddon.skills.BagArmorRules;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.item.ItemStack;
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

   @Inject(method = "canPlaceItem(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$enforceArmorSkillLock(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if (!BagArmorRules.permits(slot, stack, this.боря == null, false)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "setItem(ILnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardArmorWrite(int slot, ItemStack stack, CallbackInfo ci) {
      if (this.боря != null && !BagArmorRules.permits(slot, stack, false, true)) {
         ci.cancel();
      }
   }
}
