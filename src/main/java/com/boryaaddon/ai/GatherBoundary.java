package com.boryaaddon.ai;

import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wood.Request;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

final class GatherBoundary {
   private GatherBoundary() {
   }

   static boolean ready(ServerLevel world, BlockPos pos) {
      return pos != null && world.isNaturalSpawningAllowed(pos) && world.isLoaded(pos);
   }

   static boolean margin(ServerLevel w, BlockPos p, int reach) {
      if (!ready(w, p)) {
         return false;
      }

      int x = p.getX();
      int z = p.getZ();
      int cx = x >> 4;
      int cz = z >> 4;

      for (int i = x - reach >> 4; i <= x + reach >> 4; i++) {
         for (int j = z - reach >> 4; j <= z + reach >> 4; j++) {
            if ((i != cx || j != cz) && !w.isNaturalSpawningAllowed(new BlockPos(i << 4, p.getY(), j << 4))) {
               return false;
            }
         }
      }

      return true;
   }

   static boolean tooFar(BlockPos a, BlockPos b, int limit) {
      long dx = (long)a.getX() - b.getX();
      long dz = (long)a.getZ() - b.getZ();
      return dx * dx + dz * dz > (long)limit * limit;
   }

   static boolean inRange(ServerLevel w, BlockPos origin, BlockPos goal) {
      return goal != null && (origin == null || !tooFar(origin, goal, 36)) && margin(w, goal, 6);
   }

   static ServerPlayer client(ServerLevel w, UUID id) {
      if (id != null && w.getServer() != null) {
         ServerPlayer p = w.getServer().getPlayerList().getPlayer(id);
         return p != null && p.isAlive() && !p.isSpectator() && p.level() == w ? p : null;
      } else {
         return null;
      }
   }

   static boolean mayResume(BoryaEntity b) {
      return b != null
         && b.isAlive()
         && !b.isRemoved()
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

   static void tickWood(BoryaEntity b, ServerLevel w) {
      if (b != null && w != null) {
         Request r = b.дрова();
         if (r != null && !r.себе && r.чей != null && r.идёт() && mayResume(b)) {
            if (r.шаг == Request.Шаг.ИСКАТЬ || r.шаг == Request.Шаг.ИДТИ || r.шаг == Request.Шаг.РУБИТЬ) {
               ServerPlayer p = client(w, r.чей);
               if (p != null && BoryaMultiplayerHelper.isOwnedByOrUnowned(b, p)) {
                  if (!r.помощь) {
                     r.заМной = true;
                  }

                  if (r.бросил.isEmpty() && b.getTarget() == null) {
                     BlockPos from = p.blockPosition();
                     BlockPos here = b.blockPosition();
                     if (tooFar(here, from, 32) || !margin(w, here, 12) || r.дерево != null && !inRange(w, from, r.дерево)) {
                        r.бросил = "за мной";
                        b.stop();
                        b.getNavigation().stop();
                     }
                  }
               }
            }
         }
      }
   }

   static boolean spawnOrKeep(ServerLevel w, Entity entity, BoryaEntity b) {
      if (w.addFreshEntity(entity)) {
         return true;
      }

      if (entity instanceof ItemEntity item && !item.getItem().isEmpty()) {
         AddonBoryaState.stowOrDrop(b, item.getItem().copy());
      }

      return false;
   }
}
