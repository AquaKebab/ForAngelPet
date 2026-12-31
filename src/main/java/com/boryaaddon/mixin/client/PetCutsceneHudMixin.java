package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_329.class, remap = false)
public abstract class PetCutsceneHudMixin {
   @Inject(method = "method_55805(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$hideHotbarDuringCutscene(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (BoryaPetClient.shouldHideCutsceneHud()) {
         var3.cancel();
      }
   }

   @Inject(method = "method_1736(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$hideCrosshairDuringCutscene(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (BoryaPetClient.shouldHideCrosshair()) {
         var3.cancel();
      }
   }

   @Inject(method = "method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderPetCutsceneBars(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (BoryaPetClient.hasAnyActiveScene() || BoryaPetClient.hasCareOffer()) {
         BoryaPetClient.renderCutsceneBars(var1);
      }
   }
}
