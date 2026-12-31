package com.boryaaddon.mixin.client;

import java.util.Arrays;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.skills.SkillArt$Картинка", remap = false)
public final class SkillArtImageCropMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   private int h;
   @Shadow(remap = false)
   @Final
   @Mutable
   private int[] p;

   @Inject(method = "<init>(II[I)V", at = @At("RETURN"), remap = false)
   private void boryaaddon$cropAnimatedVerticalStrip(int var1, int var2, int[] var3, CallbackInfo var4) {
      if (var1 > 0 && var2 >= var1 * 2 && var2 % var1 == 0 && var3 != null && var3.length >= var1 * var1) {
         this.h = var1;
         this.p = Arrays.copyOf(var3, var1 * var1);
      }
   }
}
