package com.boryaaddon.skills;

import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class ProgressClock {
   private ProgressClock() {
   }

   public static long credit(long delta, class_3218 level) {
      if (delta <= 1L) {
         return delta;
      }

      boolean waking = false;
      if (delta <= 24001L && Math.floorMod(level.method_8532(), 24000L) <= 1L) {
         for (class_3222 p : level.method_18456()) {
            if (p.method_7297() >= 100) {
               waking = true;
               break;
            }
         }
      }

      return accepted(delta, level.method_8532(), waking);
   }

   static long accepted(long delta, long dayTime, boolean waking) {
      if (delta <= 1L) {
         return delta;
      } else {
         return waking && delta <= 24001L && Math.floorMod(dayTime, 24000L) <= 1L ? delta : 1L;
      }
   }
}
