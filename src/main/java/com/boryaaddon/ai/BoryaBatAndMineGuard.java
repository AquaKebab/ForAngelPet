package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Теснота;
import net.minecraft.class_1297;
import net.minecraft.class_1421;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class BoryaBatAndMineGuard {
   private BoryaBatAndMineGuard() {
   }

   public static boolean isAmbientNonAnimal(class_1297 var0) {
      return var0 instanceof class_1421;
   }

   private static boolean isPosUnderground(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         try {
            if (Теснота.подЗемлёй(var0, var1)) {
               return true;
            }
         } catch (Throwable var3) {
         }

         return var1.method_10264() < 54 && !var0.method_8311(var1.method_10084());
      } else {
         return false;
      }
   }

   public static boolean shouldSuppressMineAsk(BoryaEntity var0) {
      if (!(var0 != null && var0.method_37908() instanceof class_3218 var1)) {
         return false;
      }

      if (isPosUnderground(var1, var0.method_24515())) {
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
         class_3222 var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 28.0);
         if (var6 != null && isPosUnderground(var1, var6.method_24515())) {
            return true;
         }
      } catch (Throwable var3) {
      }

      return false;
   }
}
