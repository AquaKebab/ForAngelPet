package com.boryaaddon.skills;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class ProgressClock {
   private ProgressClock() {
   }

   public static long credit(long delta, ServerLevel level) {
      if (delta <= 1L) {
         return delta;
      }

      boolean waking = false;
      if (delta <= 24001L && Math.floorMod(level.getDayTime(), 24000L) <= 1L) {
         for (ServerPlayer p : level.players()) {
            if (p.getSleepTimer() >= 100) {
               waking = true;
               break;
            }
         }
      }

      return accepted(delta, level.getDayTime(), waking);
   }

   static long accepted(long delta, long dayTime, boolean waking) {
      if (delta <= 1L) {
         return delta;
      } else {
         return waking && delta <= 24001L && Math.floorMod(dayTime, 24000L) <= 1L ? delta : 1L;
      }
   }
}
