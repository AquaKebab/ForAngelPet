package com.boryaaddon.ai;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_11;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1304;
import net.minecraft.class_1511;
import net.minecraft.class_1665;
import net.minecraft.class_1675;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_1665.class_1666;

public final class CrystalRoute {
   private static final Map<BoryaEntity, CrystalRoute.Route> routes = new WeakHashMap<>();

   private CrystalRoute() {
   }

   public static boolean isBowActive(BoryaEntity var0) {
      CrystalRoute.Route var1 = routes.get(var0);
      return var1 != null && var0 != null && var0.method_37908() != null && var0.method_37908().method_8510() <= var1.bowHoldUntil;
   }

   private static boolean clear(class_3218 var0, class_2338 var1) {
      return var0.method_8320(var1).method_26220(var0, var1).method_1110() && var0.method_8320(var1).method_26227().method_15769();
   }

   private static boolean solid(class_3218 var0, class_2338 var1) {
      return var0.method_8320(var1).method_26212(var0, var1);
   }

   private static boolean walkable(class_3218 var0, class_2338 var1) {
      return solid(var0, var1.method_10074()) && clear(var0, var1) && clear(var0, var1.method_10084());
   }

   private static class_11 pathToTop(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      HashSet var3 = new HashSet();

      for (int var4 = -3; var4 <= 3; var4++) {
         for (int var5 = -3; var5 <= 3; var5++) {
            if (var4 * var4 + var5 * var5 <= 10 && (var4 != 0 || var5 != 0)) {
               for (int var6 = -1; var6 <= 1; var6++) {
                  class_2338 var7 = var2.method_10069(var4, var6, var5);
                  if (walkable(var1, var7)) {
                     var3.add(var7);
                  }
               }
            }
         }
      }

      if (var3.isEmpty()) {
         return null;
      }

      class_11 var8 = var0.method_5942().method_29934(var3, 0);
      return var8 != null && var8.method_21655() ? var8 : null;
   }

   static int[] nextStep(int var0, int var1, int var2) {
      int var3 = Math.abs(var0);
      int var4 = Math.abs(var2);
      if (var3 + var4 == 0) {
         return null;
      }

      int var5 = var1 < -1 ? -1 : (var1 > 1 ? 1 : 0);
      return new int[]{var3 >= var4 ? Integer.signum(var0) : 0, var5, var4 > var3 ? Integer.signum(var2) : 0};
   }

   private static boolean putSupport(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (solid(var1, var2)) {
         return true;
      }

      if (!var1.method_8320(var2).method_26215()) {
         return false;
      }

      for (int var3 = -1; var3 < var0.bag().method_5439(); var3++) {
         class_1799 var4 = var3 < 0 ? var0.method_6047() : var0.bag().method_5438(var3);
         if (BoryaSmartBrain.isValidBuildingBlockStack(var4)) {
            class_2248 var5 = ((class_1747)var4.method_7909()).method_7711();
            if (!(var5 instanceof class_2346)) {
               class_2680 var6 = var5.method_9564();
               if (var6.method_26212(var1, var2) && var6.method_26184(var1, var2)) {
                  if (!var1.method_8652(var2, var6, 3)) {
                     return false;
                  }

                  var4.method_7934(1);
                  var0.bag().method_5431();
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, false);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean advanceBridge(BoryaEntity var0, class_3218 var1, class_2338 var2, class_2338 var3, CrystalRoute.Route var4, long var5) {
      int var7 = var3.method_10263() - var2.method_10263();
      int var8 = var3.method_10260() - var2.method_10260();
      int var9 = var3.method_10264() - var2.method_10264();
      if (var2.method_10264() < 72 || Math.max(Math.abs(var7), Math.abs(var8)) <= 3 || !solid(var1, var2.method_10074())) {
         return false;
      }

      if (!var0.method_24828()) {
         return var4.step != null;
      }

      if (var4.step != null && !var4.step.equals(var2) && var5 - var4.changedAt < 30L && walkable(var1, var4.step)) {
         if (var5 >= var4.moveAt) {
            var4.moveAt = var5 + 6L;
            return var0.method_5942().method_6337(var4.step.method_10263() + 0.5, var4.step.method_10264(), var4.step.method_10260() + 0.5, 1.05);
         } else {
            return true;
         }
      } else {
         if (var4.step != null && !var4.step.equals(var2)) {
            var4.step = null;
            return false;
         }

         if (var5 < var4.moveAt) {
            return true;
         }

         var4.moveAt = var5 + 5L;
         int[] var10 = nextStep(var7, var9, var8);
         class_2338 var11 = var2.method_10069(var10[0], 0, var10[2]);
         class_2338[] var12 = new class_2338[]{var11.method_10069(0, var10[1], 0), var11, var11.method_10084(), var11.method_10074()};
         class_2338 var13 = null;

         for (class_2338 var17 : var12) {
            if (walkable(var1, var17)) {
               var13 = var17;
               break;
            }
         }

         if (var13 == null) {
            var13 = var12[0];
            if (!clear(var1, var13) || !clear(var1, var13.method_10084())) {
               return false;
            }

            class_2338 var18 = var13.method_10074();
            class_2338 var19 = var10[1] > 0 ? var11.method_10074() : var2.method_10074().method_10074();
            if (var10[1] != 0 && !solid(var1, var19)) {
               if (!putSupport(var0, var1, var19)) {
                  return false;
               }

               return true;
            }

            if (!putSupport(var0, var1, var18)) {
               return false;
            }
         }

         if (!walkable(var1, var13)) {
            return false;
         }

         var4.step = var13;
         return var0.method_5942().method_6337(var13.method_10263() + 0.5, var13.method_10264(), var13.method_10260() + 0.5, 1.05);
      }
   }

   private static boolean hasIronCage(class_3218 var0, class_2338 var1) {
      for (int var2 = -2; var2 <= 2; var2++) {
         for (int var3 = -1; var3 <= 2; var3++) {
            for (int var4 = -2; var4 <= 2; var4++) {
               if (var0.method_8320(var1.method_10069(var2, var3, var4)).method_27852(class_2246.field_10506)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean isArrow(class_1799 var0) {
      return var0 != null
         && !var0.method_7960()
         && (var0.method_31574(class_1802.field_8107) || var0.method_31574(class_1802.field_8087) || var0.method_31574(class_1802.field_8436));
   }

   private static class_1799 findArrowStack(BoryaEntity var0) {
      if (isArrow(var0.method_6079())) {
         return var0.method_6079();
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            class_1799 var3 = var1.method_5438(var2);
            if (isArrow(var3)) {
               return var3;
            }
         }
      }

      return class_1799.field_8037;
   }

   private static boolean ensureBowEquipped(BoryaEntity var0) {
      class_1799 var1 = var0.method_6047();
      if (var1 != null && !var1.method_7960() && var1.method_31574(class_1802.field_8102)) {
         return true;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < var2.method_5439(); var3++) {
         class_1799 var4 = var2.method_5438(var3);
         if (var4 != null && !var4.method_7960() && var4.method_31574(class_1802.field_8102)) {
            var2.method_5447(var3, var1 == null ? class_1799.field_8037 : var1);
            var0.method_6122(class_1268.field_5808, var4);
            return true;
         }
      }

      return false;
   }

   private static boolean tryShootCrystalWithBow(BoryaEntity var0, class_3218 var1, class_1511 var2, CrystalRoute.Route var3, long var4) {
      double var6 = var0.method_5858(var2);
      if (var6 < 20.25 || var6 > 2304.0) {
         return false;
      }

      if (var0.method_6057(var2) && !hasIronCage(var1, var2.method_24515())) {
         class_1799 var8 = findArrowStack(var0);
         if (!var8.method_7960() && ensureBowEquipped(var0)) {
            var3.bowHoldUntil = var4 + 30L;
            var0.method_5942().method_6340();
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
            if (var4 < var3.bowShotAt) {
               return true;
            }

            var3.bowShotAt = var4 + 24L;
            class_1799 var9 = var0.method_6047();
            class_1799 var10 = new class_1799(var8.method_7909(), 1);
            class_1665 var11 = class_1675.method_18813(var0, var10, 1.0F, var9);
            var11.field_7572 = class_1666.field_7593;
            double var12 = var2.method_23317() - var0.method_23317();
            double var14 = var2.method_23321() - var0.method_23321();
            double var16 = Math.max(0.01, Math.hypot(var12, var14));
            var11.method_24203(var0.method_23317() + var12 / var16 * 0.5, var0.method_23320() - 0.15, var0.method_23321() + var14 / var16 * 0.5);
            double var18 = var16 / 2.75;
            double var20 = var2.method_23318() + 1.0 - var11.method_23318() + 0.024 * var18 * var18;
            var11.method_7485(var12, var20, var14, 2.9F, 0.2F);
            var1.method_8649(var11);
            var0.method_5783(class_3417.field_14600, 1.0F, 1.0F / (var0.method_59922().method_43057() * 0.4F + 0.8F));
            var0.method_6104(class_1268.field_5808);
            var8.method_7934(1);
            if (var0.bag() != null) {
               var0.bag().method_5431();
            }

            var9.method_7970(1, var0, class_1304.field_6173);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1, class_1511 var2, long var3) {
      if (var2.method_5805() && !BoryaCombatHelper.isIncapacitated(var0)) {
         if (!DragonCrystalChainHelper.isCrystalTemporarilySkipped(var2.method_5667(), var3)) {
            CrystalRoute.Route var5 = routes.computeIfAbsent(var0, var0x -> new CrystalRoute.Route());
            class_2338 var6 = var0.method_24515();
            class_2338 var7 = var2.method_24515();
            boolean var8 = !var2.method_5667().equals(var5.target);
            if (var8) {
               var5.target = var2.method_5667();
               var5.searchAt = var3;
               var5.moveAt = var3;
               var5.path = null;
               var5.step = null;
               var5.last = var6;
               var5.changedAt = var3;
               var0.method_5942().method_6340();
            }

            if (!var6.equals(var5.last)) {
               var5.last = var6;
               var5.changedAt = var3;
            }

            if (Math.abs(var0.method_23318() - var2.method_23318()) <= 2.5
               && Math.hypot(var0.method_23317() - var2.method_23317(), var0.method_23321() - var2.method_23321()) <= 3.75) {
               DragonCrystalChainHelper.tickCrystalPillarChain(var0, var1, var2, var3);
            } else if (!tryShootCrystalWithBow(var0, var1, var2, var5, var3)) {
               if (var5.path == null || var0.method_5942().method_6345() != var5.path || var5.path.method_46() || var3 - var5.changedAt >= 40L) {
                  var5.path = null;
                  if (var3 >= var5.searchAt) {
                     var5.searchAt = var3 + 32L;
                     class_11 var9 = pathToTop(var0, var1, var7);
                     if (var9 != null && !var9.method_46() && var0.method_5942().method_6334(var9, 1.2)) {
                        var5.path = var0.method_5942().method_6345();
                        var5.step = null;
                        var5.changedAt = var3;
                        return;
                     }
                  }

                  if (!advanceBridge(var0, var1, var6, var7, var5, var3)) {
                     DragonCrystalChainHelper.tickCrystalPillarChain(var0, var1, var2, var3);
                  }
               }
            }
         }
      }
   }

   private static final class Route {
      UUID target;
      long searchAt;
      long moveAt;
      long changedAt;
      long bowShotAt;
      long bowHoldUntil;
      class_2338 last;
      class_2338 step;
      class_11 path;
   }
}
