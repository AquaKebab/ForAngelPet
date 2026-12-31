package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyboardHandler.class, remap = false)
public abstract class BoryaTouchKeyMixin {
   @Inject(method = "keyPress(JIIII)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchKeys(long var1, int var3, int var4, int var5, int var6, CallbackInfo var7) {
      if (var5 == 1) {
         try {
            Minecraft var8 = Minecraft.getInstance();
            if (var8 == null || var8.screen != null || var8.level == null || var8.getWindow().handle() != var1) {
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
