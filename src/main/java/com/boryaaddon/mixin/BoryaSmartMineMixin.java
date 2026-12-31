package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartMineHelper;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.СамВШахту", remap = false)
public abstract class BoryaSmartMineMixin {
   @Inject(
      target = @Desc(value = "найтиМесто", args = {BoryaEntity.class, class_3218.class, Set.class}, ret = class_2338.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$preferExistingMineOrHillside(BoryaEntity var1, class_3218 var2, Set<?> var3, CallbackInfoReturnable<class_2338> var4) {
      class_2338 var5 = BoryaSmartMineHelper.findSmartMineEntrance(var1, var2, var3);
      if (var5 != null) {
         var4.setReturnValue(var5);
      }
   }
}
