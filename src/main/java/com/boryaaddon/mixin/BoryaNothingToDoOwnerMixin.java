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

@Mixin(targets = "net.donila.friend.task.NothingToDo", priority = 1200, remap = false)
public abstract class BoryaNothingToDoOwnerMixin {
   @Inject(target = @Desc(value = "player", args = BoryaEntity.class, ret = class_1657.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$restrictIdleLookOwner(BoryaEntity var1, CallbackInfoReturnable<class_1657> var2) {
      if (var1 != null
         && var1.method_37908() instanceof class_3218 var3
         && !BoryaMultiplayerHelper.isSharedSingleMode(var3.method_8503())
         && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var3, var1, 64.0));
      }
   }
}
