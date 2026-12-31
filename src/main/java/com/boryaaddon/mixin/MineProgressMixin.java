package com.boryaaddon.mixin;

import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.skills.MineProgress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MineProgress.class, remap = false)
public final class MineProgressMixin {
   private static final ThreadLocal<Boolean> IN_BOOST = ThreadLocal.withInitial(() -> Boolean.FALSE);
   @Shadow(remap = false)
   @Final
   @Mutable
   private static int[] ЦЕНЫ;
   @Shadow(remap = false)
   @Final
   @Mutable
   public static int ПОСЛЕДНИЙ;

   @Inject(method = "<clinit>()V", at = @At("TAIL"), remap = false)
   private static void boryaaddon$extendMineLevelCapForTorchSkill(CallbackInfo var0) {
      if (ЦЕНЫ != null && ЦЕНЫ.length < 10) {
         ЦЕНЫ = new int[]{30, 40, 54, 72, 96, 128, 170, 226, 300, 380};
         ПОСЛЕДНИЙ = ЦЕНЫ.length + 1;
      }
   }

   @Inject(target = @Desc(value = "скоро", args = String.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$unlockMineFindsSkill(String var0, CallbackInfoReturnable<Boolean> var1) {
      if ("находки".equals(var0)) {
         var1.setReturnValue(Boolean.FALSE);
      }
   }

   @Inject(target = @Desc(value = "добавитьОпыт", args = int.class, ret = int.class), at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$boostMineXp(int var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 > 0 && !Boolean.TRUE.equals(IN_BOOST.get())) {
         int var2 = AddonSkillsData.applyAllBranchXpBonus("native_mine", var0);
         int var3 = var2 - var0;
         if (var3 > 0) {
            IN_BOOST.set(Boolean.TRUE);

            try {
               int var4 = MineProgress.добавитьОпыт(var3);
               if (var4 > 0) {
                  int var5 = var1.getReturnValue() != null ? (Integer)var1.getReturnValue() : 0;
                  var1.setReturnValue(var5 + var4);
               }
            } finally {
               IN_BOOST.set(Boolean.FALSE);
            }
         }
      }
   }
}
