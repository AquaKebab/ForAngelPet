package com.boryaaddon.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.skills.FightScreen$Строка")
public final class TooltipNoteFixMixin {
   @Shadow(remap = false)
   @Final
   @Mutable
   private String t;
   @Shadow(remap = false)
   @Final
   @Mutable
   private int c;

   @Inject(method = "<init>(Ljava/lang/String;I)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$replaceBuggedWarning(String text, int color, CallbackInfo ci) {
      if ("Пока очень забаговано".equals(this.t)) {
         this.t = "Улучшено дополнением (стабильнее и без застреваний)";
         this.c = 5635925;
      }
   }
}
