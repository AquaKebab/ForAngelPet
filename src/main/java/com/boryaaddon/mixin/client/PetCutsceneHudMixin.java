package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Gui.class, remap = false)
public abstract class PetCutsceneHudMixin {
   @Inject(method = "renderHotbarAndDecorations(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$hideHotbarDuringCutscene(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (BoryaPetClient.shouldHideCutsceneHud()) {
         var3.cancel();
      }
   }

   @Inject(method = "renderCrosshair(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$hideCrosshairDuringCutscene(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (BoryaPetClient.shouldHideCrosshair()) {
         var3.cancel();
      }
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderPetCutsceneBars(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (BoryaPetClient.hasAnyActiveScene() || BoryaPetClient.hasCareOffer()) {
         BoryaPetClient.renderCutsceneBars(var1);
      }
   }
}
