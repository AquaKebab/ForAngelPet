package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Добывает;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Добывает.class)
public final class MineAimFixMixin {
   @Shadow(remap = false)
   private class_2338 цель;

   @Inject(method = "tick", at = @At("TAIL"), remap = false)
   private void boryaaddon$aimHeadAtTargetOre(BoryaEntity borya, CallbackInfo ci) {
      if (borya != null && this.цель != null && borya.method_37908() instanceof class_3218 sl) {
         double dSq = borya.method_5649(this.цель.method_10263() + 0.5, this.цель.method_10264() + 0.5, this.цель.method_10260() + 0.5);
         if (!(dSq > 36.0)) {
            AddonBoryaState.Data st = AddonBoryaState.of(borya);
            st.activeMineAimPos = this.цель.method_10062();
            class_2680 bs = sl.method_8320(this.цель);
            if (!bs.method_26215()) {
               st.activeMineAimState = bs;
            }

            st.activeMineAimUntilTick = sl.method_8510() + 6L;
            borya.eyes().смотреть(class_243.method_24953(this.цель), false);
         }
      }
   }
}
