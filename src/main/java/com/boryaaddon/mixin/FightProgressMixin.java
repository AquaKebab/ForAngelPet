package com.boryaaddon.mixin;

import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.skills.FightProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FightProgress.class, remap = false)
public final class FightProgressMixin {
   @Unique
   private static final ThreadLocal<Boolean> IN_BOOST = ThreadLocal.withInitial(() -> Boolean.FALSE);

   @Inject(target = @Desc(value = "добавитьОпыт", args = int.class, ret = int.class), at = @At("RETURN"), cancellable = true)
   private static void boryaaddon$boostFightXp(int delta, CallbackInfoReturnable<Integer> cir) {
      if (delta > 0 && !Boolean.TRUE.equals(IN_BOOST.get())) {
         int boosted = AddonSkillsData.applyAllBranchXpBonus("native_fight", delta);
         int extra = boosted - delta;
         if (extra > 0) {
            IN_BOOST.set(Boolean.TRUE);

            try {
               int extraLevels = FightProgress.добавитьОпыт(extra);
               if (extraLevels > 0) {
                  cir.setReturnValue((Integer)cir.getReturnValue() + extraLevels);
               }
            } finally {
               IN_BOOST.set(Boolean.FALSE);
            }
         }
      }
   }
}
