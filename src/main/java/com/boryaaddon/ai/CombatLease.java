package com.boryaaddon.ai;

import java.util.UUID;

final class CombatLease {
   static final int NATIVE = 1;
   static final int RETREAT = 2;
   static final int INJURED = 4;
   static final int RESERVED = 8;
   private UUID request;
   private UUID managed;
   private long proposed;
   private long confirmed;
   private boolean returnToOwner;

   static boolean allowGuard(int flags) {
      return flags == 0;
   }

   void propose(UUID id, long tick) {
      if (this.request == null || this.proposed != tick) {
         this.request = id;
         this.proposed = tick;
      }
   }

   UUID take(long now, boolean ready) {
      UUID id = this.request;
      this.request = null;
      return ready && now >= this.proposed && now - this.proposed <= 3L ? id : null;
   }

   void acquired(UUID id, long now) {
      this.managed = id;
      this.confirmed = now;
   }

   boolean release(UUID id, long now, boolean nativeFight, boolean retreat, boolean reserved, boolean combatEnabled, double distanceSquared) {
      if (this.managed != null && this.managed.equals(id)) {
         if (nativeFight && !retreat && !reserved) {
            this.confirmed = now;
         }

         if (!retreat && !reserved && combatEnabled && !(distanceSquared > 576.0) && now >= this.confirmed && now - this.confirmed < 80L) {
            return false;
         }

         this.managed = null;
         return true;
      } else {
         this.managed = null;
         return false;
      }
   }

   boolean updateFollow(boolean fighting, boolean explicit, boolean reserved) {
      if (reserved || !explicit) {
         this.returnToOwner = false;
      } else if (fighting) {
         this.returnToOwner = true;
      } else if (this.returnToOwner) {
         this.returnToOwner = false;
         return true;
      }

      return false;
   }

   static boolean reusePath(boolean pending, boolean traversing, double previousGoalSq) {
      return pending && previousGoalSq <= 9.0 || traversing && previousGoalSq <= 2.25;
   }

   static double ownerScore(boolean ownedByPlayer, boolean ownedByOther, double distSq) {
      if (!ownedByOther && distSq >= 0.0 && distSq <= 484.0) {
         return ownedByPlayer ? distSq : distSq + 485.0;
      } else {
         return Double.POSITIVE_INFINITY;
      }
   }
}
