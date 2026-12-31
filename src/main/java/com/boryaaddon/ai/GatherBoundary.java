package com.boryaaddon.ai;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wood.Request;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

final class GatherBoundary {
   private GatherBoundary() {
   }

   static boolean ready(class_3218 world, class_2338 pos) {
      return pos != null && world.method_39999(pos) && world.method_8477(pos);
   }

   static boolean margin(class_3218 w, class_2338 p, int reach) {
      if (!ready(w, p)) {
         return false;
      }

      int x = p.method_10263();
      int z = p.method_10260();
      int cx = x >> 4;
      int cz = z >> 4;

      for (int i = x - reach >> 4; i <= x + reach >> 4; i++) {
         for (int j = z - reach >> 4; j <= z + reach >> 4; j++) {
            if ((i != cx || j != cz) && !w.method_39999(new class_2338(i << 4, p.method_10264(), j << 4))) {
               return false;
            }
         }
      }

      return true;
   }

   static boolean tooFar(class_2338 a, class_2338 b, int limit) {
      long dx = (long)a.method_10263() - b.method_10263();
      long dz = (long)a.method_10260() - b.method_10260();
      return dx * dx + dz * dz > (long)limit * limit;
   }

   static boolean inRange(class_3218 w, class_2338 origin, class_2338 goal) {
      return goal != null && (origin == null || !tooFar(origin, goal, 36)) && margin(w, goal, 6);
   }

   static class_3222 client(class_3218 w, UUID id) {
      if (id != null && w.method_8503() != null) {
         class_3222 p = w.method_8503().method_3760().method_14602(id);
         return p != null && p.method_5805() && !p.method_7325() && p.method_37908() == w ? p : null;
      } else {
         return null;
      }
   }

   static boolean mayResume(BoryaEntity b) {
      return b != null
         && b.method_5805()
         && !b.method_31481()
         && !b.погиб()
         && !b.вОбмороке()
         && !b.вПутиДомой()
         && !BoryaFollowHelper.isStayMode(b)
         && !BoryaSmartBrain.isExplicitStayMode(b);
   }

   static void resume(BoryaEntity b) {
      if (mayResume(b) && !AddonBoryaState.hasAnyOrder(b) && !CoreBugFixHooks.isPhase8ExclusiveActive(b)) {
         BoryaFollowHelper.onFollowStarted(b);
      }
   }

   static boolean busyWood(BoryaEntity b) {
      return b != null && b.дрова() != null && b.дрова().идёт();
   }

   static void tickWood(BoryaEntity b, class_3218 w) {
      if (b != null && w != null) {
         Request r = b.дрова();
         if (r != null && !r.себе && r.чей != null && r.идёт() && mayResume(b)) {
            if (r.шаг == Request.Шаг.ИСКАТЬ || r.шаг == Request.Шаг.ИДТИ || r.шаг == Request.Шаг.РУБИТЬ) {
               class_3222 p = client(w, r.чей);
               if (p != null && BoryaMultiplayerHelper.isOwnedByOrUnowned(b, p)) {
                  if (!r.помощь) {
                     r.заМной = true;
                  }

                  if (r.бросил.isEmpty() && b.method_5968() == null) {
                     class_2338 from = p.method_24515();
                     class_2338 here = b.method_24515();
                     if (tooFar(here, from, 32) || !margin(w, here, 12) || r.дерево != null && !inRange(w, from, r.дерево)) {
                        r.бросил = "за мной";
                        b.stop();
                        b.method_5942().method_6340();
                     }
                  }
               }
            }
         }
      }
   }

   static boolean spawnOrKeep(class_3218 w, class_1297 entity, BoryaEntity b) {
      if (w.method_8649(entity)) {
         return true;
      }

      if (entity instanceof class_1542 item && !item.method_6983().method_7960()) {
         AddonBoryaState.stowOrDrop(b, item.method_6983().method_7972());
      }

      return false;
   }
}
