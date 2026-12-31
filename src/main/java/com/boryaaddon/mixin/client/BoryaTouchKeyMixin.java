package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_309.class, remap = false)
public abstract class BoryaTouchKeyMixin {
   @Inject(method = "method_1466(JIIII)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchKeys(long var1, int var3, int var4, int var5, int var6, CallbackInfo var7) {
      if (var5 == 1) {
         try {
            class_310 var8 = class_310.method_1551();
            if (var8 == null || var8.field_1755 != null || var8.field_1687 == null || var8.method_22683().method_4490() != var1) {
               return;
            }

            if (var3 == 256) {
               if (BoryaPetClient.handleEscapeKey()) {
                  var7.cancel();
               }

               return;
            }

            if (BoryaPetClient.hasCareOffer()) {
               if (var3 == 89) {
                  if (BoryaPetClient.handleCareKey(true)) {
                     var7.cancel();
                  }
               } else if (var3 == 86 && BoryaPetClient.handleCareKey(false)) {
                  var7.cancel();
               }
            }
         } catch (Throwable var9) {
         }
      }
   }
}
