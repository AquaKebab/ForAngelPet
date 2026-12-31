package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Deque;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.minecraft.class_1308;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Bubble.class, priority = 1200, remap = false)
public abstract class BoryaAiSpeechMuteMixin {
   @Shadow(remap = false)
   @Final
   private class_1308 who;
   @Shadow(remap = false)
   @Final
   private Deque<?> ждут;

   @Inject(target = @Desc(value = "замолчать", args = {}), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$preventStraySilenceWhileAiActive(CallbackInfo var1) {
      if (CoreBugFixHooks.shouldMuteScriptedSpeech()) {
         if (!(this.who instanceof BoryaEntity var2 && (!var2.method_5805() || var2.погиб() || var2.вОбмороке() || var2.method_6113()))) {
            var1.cancel();
         }
      }
   }

   @Inject(
      target = @Desc(value = "сказать", args = {Lines.Фраза.class, Object.class, boolean.class, String.class}),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$muteScriptedLinesWhenAiActive(Lines.Фраза var1, Object var2, boolean var3, String var4, CallbackInfo var5) {
      if (var4 == null || !var4.contains("first_meet")) {
         if (CoreBugFixHooks.shouldMuteScriptedSpeech()) {
            var5.cancel();
         } else {
            if (this.ждут != null && this.ждут.size() > 2) {
               while (this.ждут.size() > 2) {
                  this.ждут.pollFirst();
               }
            }

            if (CoreBugFixHooks.shouldBlockBubbleLine(this.who, (Bubble)this, var1, var4)) {
               var5.cancel();
            }
         }
      }
   }

   @Inject(target = @Desc(value = "сказать", args = {String.class, String.class, Object.class}), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$muteScriptedStringsWhenAiActive(String var1, String var2, Object var3, CallbackInfo var4) {
      if (CoreBugFixHooks.shouldMuteScriptedSpeech()) {
         var4.cancel();
      }
   }
}
