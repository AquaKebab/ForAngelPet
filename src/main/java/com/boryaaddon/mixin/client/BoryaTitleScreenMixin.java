package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaTitleEasterEggClient;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TitleScreen.class, remap = false)
public abstract class BoryaTitleScreenMixin {
   @Shadow(remap = false)
   private boolean fading;
   @Shadow(remap = false)
   private long fadeInStart;

   @Unique
   private float boryaaddon$computeFadeAlpha() {
      if (!this.fading) {
         return 1.0F;
      }

      if (this.fadeInStart <= 0L) {
         return 0.0F;
      }

      float var1 = Mth.clamp((float)(Util.getMillis() - this.fadeInStart) / 2000.0F, 0.0F, 1.0F);
      return Mth.clampedMap(var1, 0.5F, 1.0F, 0.0F, 1.0F);
   }

   @Inject(method = "init()V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$onTitleInit(CallbackInfo var1) {
      BoryaTitleEasterEggClient.onTitleInit();
   }

   @Inject(
      method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"),
      require = 0,
      remap = false
   )
   private void boryaaddon$renderBehindTitleWidgets(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      TitleScreen var6 = (TitleScreen)this;
      BoryaTitleEasterEggClient.renderBehindWidgets(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(
      method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"),
      require = 0,
      remap = false
   )
   private void boryaaddon$renderBoryaBehindLogo(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      TitleScreen var6 = (TitleScreen)this;
      BoryaTitleEasterEggClient.renderBehindLogo(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$renderBoryaInFrontOfLogo(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      TitleScreen var6 = (TitleScreen)this;
      BoryaTitleEasterEggClient.renderInFrontOfLogo(var6, var1, var2, var3, this.boryaaddon$computeFadeAlpha());
   }

   @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$onTitleMouseClick(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      TitleScreen var7 = (TitleScreen)this;
      if (BoryaTitleEasterEggClient.handleClick(var7, var1, var3, var5)) {
         var6.setReturnValue(true);
      }
   }
}
