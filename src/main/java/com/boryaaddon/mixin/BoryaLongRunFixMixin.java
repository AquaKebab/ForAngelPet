package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДолгийБег;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ДолгийБег.class, remap = false)
public abstract class BoryaLongRunFixMixin {
   @Inject(
      target = @Desc(value = "сказать", args = {BoryaEntity.class, class_3218.class, class_1657.class}),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$skipLongRunSpeechWhenStill(BoryaEntity var1, class_3218 var2, class_1657 var3, CallbackInfo var4) {
      if (!CoreBugFixHooks.isPlayerActivelyTraveling(var3)) {
         var4.cancel();
      }
   }
}
