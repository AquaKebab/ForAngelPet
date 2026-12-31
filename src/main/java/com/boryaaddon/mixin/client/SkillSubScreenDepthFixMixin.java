package com.boryaaddon.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.MineScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {MineScreen.class, FightScreen.class}, remap = false)
public abstract class SkillSubScreenDepthFixMixin {
   @Inject(
      target = @Desc(value = "фон", args = {GuiGraphics.class, float.class, double.class}, ret = void.class),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;flush()V", shift = Shift.AFTER),
      remap = false
   )
   private void boryaaddon$clearDepthAfterParentRender(GuiGraphics var1, float var2, double var3, CallbackInfo var5) {
      RenderSystem.depthMask(true);
      RenderSystem.clearDepth(1.0);
      RenderSystem.clear(256, Minecraft.ON_OSX);
   }

   @Inject(target = @Desc(value = "фон", args = {GuiGraphics.class, float.class, double.class}, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$clearDepthAfterBackground(GuiGraphics var1, float var2, double var3, CallbackInfo var5) {
      if (var1 != null) {
         var1.flush();
      }

      RenderSystem.depthMask(true);
      RenderSystem.clearDepth(1.0);
      RenderSystem.clear(256, Minecraft.ON_OSX);
   }
}
