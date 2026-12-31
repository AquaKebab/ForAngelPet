package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Wood;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wood.class, priority = 1100, remap = false)
public final class WoodScaffoldBlockMixin {
   @Inject(target = @Desc(value = "чемСтавить", args = {BoryaEntity.class, boolean.class}, ret = ItemStack.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$preferSoftCheapScaffoldBlock(BoryaEntity var0, boolean var1, CallbackInfoReturnable<ItemStack> var2) {
      if (var0 != null) {
         var2.setReturnValue(BoryaSmartBrain.pickBestScaffoldStack(var0, var1));
      }
   }
}
