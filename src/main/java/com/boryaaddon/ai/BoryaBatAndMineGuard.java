package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Теснота;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaBatAndMineGuard {
   private BoryaBatAndMineGuard() {
   }

   public static boolean isAmbientNonAnimal(Entity var0) {
      return var0 instanceof AmbientCreature;
   }

   private static boolean isPosUnderground(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         try {
            if (Теснота.подЗемлёй(var0, var1)) {
               return true;
            }
         } catch (Throwable var3) {
         }

         return var1.getY() < 54 && !var0.canSeeSky(var1.above());
      } else {
         return false;
      }
   }

   public static boolean shouldSuppressMineAsk(BoryaEntity var0) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var1)) {
         return false;
      }

      if (isPosUnderground(var1, var0.blockPosition())) {
         return true;
      }

      try {
         if (var0.switched("ходить за мной") || var0.switched("шахта") || var0.switched("добыть")) {
            return true;
         }
      } catch (Throwable var5) {
      }

      try {
         if (CoreBugFixHooks.isPhase8ExclusiveActive(var0) || AddonBoryaState.hasAnyOrder(var0)) {
            return true;
         }
      } catch (Throwable var4) {
      }

      try {
         ServerPlayer var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 28.0);
         if (var6 != null && isPosUnderground(var1, var6.blockPosition())) {
            return true;
         }
      } catch (Throwable var3) {
      }

      return false;
   }
}
