package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBugfixes281Helper;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaEntity.class, remap = false)
public abstract class BoryaFastOrderMixin {
   @Inject(target = @Desc(value = "flip", args = {String.class, boolean.class}), at = @At("TAIL"))
   private void boryaaddon$instantOrderOnFlip(String var1, boolean var2, CallbackInfo var3) {
      if (var2 && var1 != null) {
         String var4 = var1.toLowerCase(Locale.ROOT);
         if (var4.contains("ходить")
            || var4.contains("домой")
            || var4.contains("дерев")
            || var4.contains("шахт")
            || var4.contains("добы")
            || var4.contains("ед")
            || var4.contains("огород")
            || var4.contains("рыбал")
            || var4.contains("копа")) {
            BoryaBugfixes281Helper.preemptForImmediateOrder((BoryaEntity)this);
         }
      }
   }
}
