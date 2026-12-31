package com.boryaaddon.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.client.skills.FightScreen;
import net.donila.friend.client.skills.MineScreen;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {MineScreen.class, FightScreen.class}, remap = false)
public abstract class SkillSubScreenDepthFixMixin {
   @Inject(
      target = @Desc(value = "фон", args = {class_332.class, float.class, double.class}, ret = void.class),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_51452()V", shift = Shift.AFTER),
      remap = false
   )
   private void boryaaddon$clearDepthAfterParentRender(class_332 var1, float var2, double var3, CallbackInfo var5) {
      RenderSystem.depthMask(true);
      RenderSystem.clearDepth(1.0);
      RenderSystem.clear(256, class_310.field_1703);
   }

   @Inject(target = @Desc(value = "фон", args = {class_332.class, float.class, double.class}, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$clearDepthAfterBackground(class_332 var1, float var2, double var3, CallbackInfo var5) {
      if (var1 != null) {
         var1.method_51452();
      }

      RenderSystem.depthMask(true);
      RenderSystem.clearDepth(1.0);
      RenderSystem.clear(256, class_310.field_1703);
   }
}
