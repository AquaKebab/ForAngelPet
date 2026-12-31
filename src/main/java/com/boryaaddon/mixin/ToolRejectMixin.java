package com.boryaaddon.mixin;

import net.donila.friend.task.Инструменты;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Инструменты.class)
public final class ToolRejectMixin {
   @Inject(target = @Desc(value = "род", args = ItemStack.class, ret = Инструменты.Род.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$allowFishingRod(ItemStack stack, CallbackInfoReturnable<Инструменты.Род> cir) {
      if (stack != null && !stack.isEmpty() && stack.getItem() instanceof FishingRodItem) {
         cir.setReturnValue(null);
      }
   }
}
