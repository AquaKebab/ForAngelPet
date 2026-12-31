package com.boryaaddon.mixin.client;

import com.boryaaddon.client.WheelPageState;
import java.util.List;
import net.donila.friend.wheel.WheelShow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WheelShow.class, remap = false)
public final class WheelShowPageMixin {
   @Inject(target = @Desc(value = "вПапке", args = {List.class, String.class}, ret = List.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$filterRootPage(List<WheelShow.Ответ> var0, String var1, CallbackInfoReturnable<List<WheelShow.Ответ>> var2) {
      if (var1 == null || var1.isEmpty()) {
         List var3 = WheelPageState.computeAndFilterRoot(var0, (List<WheelShow.Ответ>)var2.getReturnValue());
         if (var3 != null && !var3.isEmpty()) {
            var2.setReturnValue(var3);
         }
      }
   }
}
