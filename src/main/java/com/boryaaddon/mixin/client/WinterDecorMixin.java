package com.boryaaddon.mixin.client;

import com.boryaaddon.client.WinterTrim;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class WinterDecorMixin {
   @Inject(method = "renderPanorama", at = @At("RETURN"), remap = false)
   private void borya$addLight(GuiGraphics var1, float var2, CallbackInfo var3) {
      TitleScreen var4 = (TitleScreen)this;
      WinterTrim.render(var1, var4.width, var4.height);
   }
}
