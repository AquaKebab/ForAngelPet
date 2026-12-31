package com.boryaaddon.mixin;

import com.boryaaddon.ai.EyesPitchAccessor;
import net.donila.friend.face.Eyes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Eyes.class)
public final class EyesAimMixin implements EyesPitchAccessor {
   @Shadow(remap = false)
   private float наклонСейчас;
   @Shadow(remap = false)
   private boolean наклонЗаведён;
   @Shadow(remap = false)
   private boolean ведёмГолову;

   @Override
   public void boryaaddon$forceHeadPitch(float pitchDeg) {
      this.наклонЗаведён = true;
      this.наклонСейчас = pitchDeg;
      this.ведёмГолову = true;
   }
}
