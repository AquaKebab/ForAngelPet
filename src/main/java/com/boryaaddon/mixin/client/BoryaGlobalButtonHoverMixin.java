package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaButtonHoverClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AbstractWidget.class, remap = false)
public abstract class BoryaGlobalButtonHoverMixin {
   @Shadow(remap = false)
   protected float alpha;

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderGlobalButtonHover(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      AbstractWidget var6 = (AbstractWidget)this;
      BoryaButtonHoverClient.renderGlobalHover(var6, var1, var2, var3, this.alpha);
   }
}
