package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.PiglinBarterHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Добывает;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Добывает.class, priority = 1100, remap = false)
public abstract class NoRandomFarDiggingMixin {
   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$preventUncommandedFarDigging(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      if (var1 != null) {
         if (!AddonBoryaState.hasAnyOrder(var1) && (var1.свояШахта() == null || !var1.свояШахта().вПоходе())) {
            if (!PortalAndDimensionHelper.hasActivePlayerCommand(var1)
               && !PortalAndDimensionHelper.isGuidingToPortal(var1)
               && !PortalAndDimensionHelper.isEnteringPortal(var1)
               && !PiglinBarterHelper.isBarteringActive(var1)) {
               if (var1.method_37908() instanceof class_3218 var3) {
                  class_3222 var11 = null;
                  double var5 = Double.MAX_VALUE;

                  for (class_3222 var8 : var3.method_18456()) {
                     if (var8.method_5805() && !var8.method_7325()) {
                        double var9 = var1.method_5858(var8);
                        if (var9 < var5) {
                           var5 = var9;
                           var11 = var8;
                        }
                     }
                  }

                  if (var11 != null && var5 > 64.0) {
                     var2.setReturnValue(false);
                  } else {
                     if (var1.switched("ходить за мной")) {
                        var2.setReturnValue(false);
                     }
                  }
               }
            } else {
               var2.setReturnValue(false);
            }
         }
      }
   }
}
