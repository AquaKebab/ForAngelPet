package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Инвентарь", priority = 1200, remap = false)
public abstract class BoryaInventoryOwnerMixin {
   @Inject(target = @Desc(value = "ты", args = BoryaEntity.class, ret = class_1657.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$restrictInventoryOwner(BoryaEntity var0, CallbackInfoReturnable<class_1657> var1) {
      if (var0 != null
         && var0.method_37908() instanceof class_3218 var2
         && !BoryaMultiplayerHelper.isSharedSingleMode(var2.method_8503())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         var1.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var2, var0, 10.0));
      }
   }
}
