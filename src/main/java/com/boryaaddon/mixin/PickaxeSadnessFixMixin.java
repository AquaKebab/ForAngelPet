package com.boryaaddon.mixin;

import com.boryaaddon.ai.ToolCheckHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ГрустьОКирке;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ГрустьОКирке.class, remap = false)
public final class PickaxeSadnessFixMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$noPickaxeRequestIfOwned(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null && ToolCheckHelper.hasAnyWorkingPickaxe(var1)) {
         var2.setReturnValue(false);
      }
   }
}
