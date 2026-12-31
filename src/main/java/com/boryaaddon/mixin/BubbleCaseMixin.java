package com.boryaaddon.mixin;

import com.boryaaddon.ai.SpeechFormatHelper;
import com.boryaaddon.dialog.CoopDialogSync;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Bubble.class, remap = false)
public abstract class BubbleCaseMixin {
   @Shadow(remap = false)
   @Final
   private Mob who;
   @Shadow(remap = false)
   private int номер;
   @Shadow(remap = false)
   private int номерСейчас;
   @Shadow(remap = false)
   private Lines.Фраза фразаСейчас;

   @Inject(target = @Desc(value = "положить", args = String.class, ret = void.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$committed(String line, CallbackInfo ci) {
      Mob var4 = this.who;
      if (this.who instanceof BoryaEntity) {
         BoryaEntity b = (BoryaEntity)var4;
         if (b.level() instanceof ServerLevel) {
            CoopDialogSync.committed(b, this.номер, line, this.фразаСейчас != null && this.фразаСейчас.тебе());
         }
      }
   }

   @Inject(target = @Desc(value = "текст", args = {}, ret = String.class), at = @At("RETURN"), cancellable = true, remap = false)
   private void boryaaddon$naturalCapitalization(CallbackInfoReturnable<String> cir) {
      String original = (String)cir.getReturnValue();
      String line = original;
      if (line == null || line.isBlank()) {
         Mob var5 = this.who;
         if (this.who instanceof BoryaEntity) {
            BoryaEntity b = (BoryaEntity)var5;
            if (b.level().isClientSide()) {
               line = CoopDialogSync.fallback(b, this.номерСейчас);
            }
         }
      }

      if (line != null && !line.isEmpty()) {
         String formatted = SpeechFormatHelper.formatNaturalCase(line);
         if (!formatted.equals(original)) {
            cir.setReturnValue(formatted);
         }
      }
   }
}
