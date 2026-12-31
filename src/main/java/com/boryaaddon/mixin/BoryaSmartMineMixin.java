package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartMineHelper;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.СамВШахту", remap = false)
public abstract class BoryaSmartMineMixin {
   @Inject(
      target = @Desc(value = "найтиМесто", args = {BoryaEntity.class, ServerLevel.class, Set.class}, ret = BlockPos.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$preferExistingMineOrHillside(BoryaEntity var1, ServerLevel var2, Set<?> var3, CallbackInfoReturnable<BlockPos> var4) {
      BlockPos var5 = BoryaSmartMineHelper.findSmartMineEntrance(var1, var2, var3);
      if (var5 != null) {
         var4.setReturnValue(var5);
      }
   }
}
