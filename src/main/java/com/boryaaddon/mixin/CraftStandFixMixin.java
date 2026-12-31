package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ДеревянныеВещи.class)
public final class CraftStandFixMixin {
   @Inject(
      target = @Desc(value = "гдеВстать", args = {class_3218.class, BoryaEntity.class, class_2338.class}, ret = class_2338.class),
      at = @At("RETURN"),
      cancellable = true
   )
   private static void boryaaddon$fallbackStandSpot(class_3218 sl, BoryaEntity borya, class_2338 target, CallbackInfoReturnable<class_2338> cir) {
      if (cir.getReturnValue() == null && sl != null && borya != null && target != null) {
         class_2338 best = null;
         double bestScore = Double.MAX_VALUE;

         for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
               if (dx != 0 || dz != 0) {
                  int distSqTarget = dx * dx + dz * dz;
                  if (distSqTarget <= 5) {
                     for (int dy = -1; dy <= 2; dy++) {
                        class_2338 cand = target.method_10069(dx, dy, dz);
                        if (isLenientStandable(sl, cand)) {
                           double score = distSqTarget * 6.0 + cand.method_19770(borya.method_19538()) * 0.25 + Math.abs(dy) * 2.0;
                           if (score < bestScore) {
                              bestScore = score;
                              best = cand.method_10062();
                           }
                        }
                     }
                  }
               }
            }
         }

         if (best != null) {
            cir.setReturnValue(best);
         }
      }
   }

   private static boolean isLenientStandable(class_3218 sl, class_2338 pos) {
      if (sl.method_8316(pos).method_15769() && sl.method_8316(pos.method_10084()).method_15769()) {
         class_2680 feet = sl.method_8320(pos);
         class_2680 head = sl.method_8320(pos.method_10084());
         class_2680 floor = sl.method_8320(pos.method_10074());
         return !feet.method_51366() && !head.method_51366() ? !floor.method_26220(sl, pos.method_10074()).method_1110() : false;
      } else {
         return false;
      }
   }
}
