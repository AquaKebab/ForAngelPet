package com.boryaaddon.mixin;

import com.boryaaddon.ai.PortalAndDimensionHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДругойМир;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ДругойМир.class, remap = false)
public final class DrugoiMirAllowMixin {
   @Inject(
      target = @Desc(value = "тыПерешёл", args = {BoryaEntity.class, ДругойМир.Мир.class, ДругойМир.Мир.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private void boryaaddon$followPlayerThroughPortal(BoryaEntity var1, ДругойМир.Мир var2, ДругойМир.Мир var3, CallbackInfo var4) {
      if (PortalAndDimensionHelper.onPlayerChangedDimension(var1)) {
         var4.cancel();
      }
   }
}
