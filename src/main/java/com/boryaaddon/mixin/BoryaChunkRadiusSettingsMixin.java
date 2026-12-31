package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaChunkLoadingHelper;
import net.donila.friend.mind.Settings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Settings.class, priority = 1100, remap = false)
public abstract class BoryaChunkRadiusSettingsMixin {
   @Inject(method = "ownLoading()I", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$overrideChunkRadius(CallbackInfoReturnable<Integer> var1) {
      int var2 = BoryaChunkLoadingHelper.getRadius();
      if (var2 > 0) {
         var1.setReturnValue(var2);
      }
   }
}
