package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, remap = false)
public abstract class BoryaEntityShiftRmbBagMixin {
   @Inject(
      method = "method_5992(Lnet/minecraft/class_1657;Lnet/minecraft/class_1268;)Lnet/minecraft/class_1269;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$openBagOnShiftRmb(class_1657 var1, class_1268 var2, CallbackInfoReturnable<class_1269> var3) {
      if (var1 != null && var2 == class_1268.field_5808) {
         if (var1.method_5715() && !var1.method_7325()) {
            BoryaEntity var4 = (BoryaEntity)this;
            if (!var4.method_37908().method_8608() && BoryaMultiplayerHelper.canOpenBagForPlayer(var1, var4)) {
               BoryaBag.открыть(var1, var4);
            }

            var3.setReturnValue(class_1269.field_5812);
         }
      }
   }
}
