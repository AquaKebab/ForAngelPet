package com.boryaaddon.mixin.client;

import java.util.Arrays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.skills.SkillArt", remap = false)
public final class SkillArtGlintFixMixin {
   @Inject(
      target = @Desc(value = "блеск", args = {int.class, int.class, boolean.class, float.class, long.class, int.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private static void boryaaddon$disableGlitchedGlint(int[] var0, int var1, boolean[] var2, float[] var3, long var4, int[] var6, CallbackInfo var7) {
      if (var6 != null) {
         Arrays.fill(var6, 0);
      }

      var7.cancel();
   }
}
