package com.boryaaddon.mixin;

import com.boryaaddon.ai.FieldOrders;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Печка", remap = false)
public abstract class BoryaFurnaceGuardMixin {
   @Inject(
      target = @Desc(value = "поставить", args = {BoryaEntity.class, ServerLevel.class, BlockPos.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockUnrequestedFurnacePlace(BoryaEntity var0, ServerLevel var1, BlockPos var2, CallbackInfoReturnable<Boolean> var3) {
      if (var0 != null && var1 != null && var2 != null) {
         if (!FieldOrders.canPlaceFurnace(var0)) {
            var3.setReturnValue(false);
         }
      } else {
         var3.setReturnValue(false);
      }
   }
}
