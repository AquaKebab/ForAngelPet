package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Поесть", priority = 1200, remap = false)
public abstract class BoryaEatOwnerMixin {
   @Inject(
      target = @Desc(value = "рядом", args = {BoryaEntity.class, class_3218.class}, ret = class_3222.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictHungerAskOwner(BoryaEntity var0, class_3218 var1, CallbackInfoReturnable<class_3222> var2) {
      if (var2 != null
         && var2.getReturnValue() != null
         && var0 != null
         && var1 != null
         && !BoryaMultiplayerHelper.isSharedSingleMode(var1.method_8503())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         class_3222 var3 = (class_3222)var2.getReturnValue();
         if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var3)) {
            var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var1, var0, 64.0));
         }
      }
   }
}
