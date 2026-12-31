package com.boryaaddon.ai;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.task.Task;
import net.minecraft.class_1263;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1657;
import net.minecraft.class_1772;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1889;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_7225.class_7226;

public final class BoryaSmartMineHelper {
   private static final Map<UUID, BoryaSmartMineHelper.NativeMineWatch> NATIVE_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, class_2338> KIRKA_DEFER_QUEUE = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmartMineHelper.MineStreak> PLAYER_MINE_STREAK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ASSIST_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ASSIST_SPEAK_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> ACTIVE_AUTO_ASSIST = new ConcurrentHashMap<>();
   private static final Set<UUID> RESTORE_FOLLOW_AFTER_ASSIST = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, class_5321<class_1937>> LAST_BORYA_DIM = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_MINE_FIND_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_MINE_FINDS_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_PROACTIVE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmartMineHelper.SoloMineWatch> SOLO_MINE_WATCH = new ConcurrentHashMap<>();
   private static final class_1792[] FIND_DISCS = new class_1792[]{
      class_1802.field_8075,
      class_1802.field_8425,
      class_1802.field_8623,
      class_1802.field_8502,
      class_1802.field_8534,
      class_1802.field_8344,
      class_1802.field_8834,
      class_1802.field_8065,
      class_1802.field_8355,
      class_1802.field_8806,
      class_1802.field_35358,
      class_1802.field_44705
   };

   public static void watchSoloMineStart(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         long var4 = var1.method_8510();
         SOLO_MINE_WATCH.put(var0.method_5667(), new BoryaSmartMineHelper.SoloMineWatch(var2.method_5667(), var3, var4, var4 + 300L));
      }
   }

   private BoryaSmartMineHelper() {
   }

   public static void clearAll() {
      NATIVE_WATCH.clear();
      KIRKA_DEFER_QUEUE.clear();
      PLAYER_MINE_STREAK.clear();
      ASSIST_COOLDOWN.clear();
      ASSIST_SPEAK_COOLDOWN.clear();
      ACTIVE_AUTO_ASSIST.clear();
      RESTORE_FOLLOW_AFTER_ASSIST.clear();
      LAST_BORYA_DIM.clear();
      LAST_MINE_FIND_TICK.clear();
      NEXT_MINE_FINDS_TICK.clear();
      NEXT_PROACTIVE_SCAN_TICK.clear();
      SOLO_MINE_WATCH.clear();
   }

   public static class_2338 findSmartMineEntrance(BoryaEntity var0, class_3218 var1, Set<?> var2) {
      if (var0 == null || var1 == null || !class_1937.field_25179.equals(var1.method_27983())) {
         return null;
      }

      if (var2 != null && var2.size() >= 4) {
         return null;
      }

      HomeMemory.Дом var3 = var0.дом() != null ? var0.дом().дом() : null;
      class_2338 var4 = var3 != null ? class_2338.method_49637(var3.x(), var0.method_23318(), var3.z()) : var0.method_24515();
      class_2338 var5 = null;
      int var6 = Integer.MIN_VALUE;
      int[] var7 = new int[3];

      for (byte var8 = 12; var8 <= 40; var8 += 4) {
         for (int var9 = -var8; var9 <= var8; var9 += 4) {
            for (int var10 = -var8; var10 <= var8; var10 += 4) {
               if (Math.abs(var9) >= var8 - 3 || Math.abs(var10) >= var8 - 3) {
                  int var11 = var4.method_10263() + var9;
                  int var12 = var4.method_10260() + var10;
                  if (var1.method_8393(var11 >> 4, var12 >> 4)) {
                     int var13 = var1.method_8624(class_2903.field_13203, var11, var12);
                     int var14 = var1.method_31607() + 6;
                     int var15 = var1.method_31600() - 6;
                     var7[0] = Math.max(var14, Math.min(var15, var13));
                     var7[1] = Math.max(var14, Math.min(var15, var4.method_10264()));
                     var7[2] = Math.max(var14, Math.min(var15, var13 - 6));

                     for (int var16 = 0; var16 < var7.length; var16++) {
                        int var17 = var7[var16];
                        if (var16 <= 0 || Math.abs(var17 - var7[var16 - 1]) >= 3) {
                           class_2338 var18 = new class_2338(var11, var17, var12);
                           if (var1.method_8477(var18)
                              && !isInsideHouseZone(var0, var3, var18)
                              && !isNearBadSpot(var2, var18)
                              && isWalkableSafeGround(var1, var18)
                              && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var18.method_10074(), false)) {
                              int var19 = scoreCoveredMineOpeningNear(var1, var18);
                              if (var19 > 0) {
                                 int var20 = (int)Math.round(Math.sqrt(var18.method_10262(var4)));
                                 int var21 = var19 - var20;
                                 if (var21 > var6) {
                                    var6 = var21;
                                    var5 = var18.method_10062();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var6 >= 55 || var5 != null && var8 >= 24) {
            return var5;
         }
      }

      if (var5 != null) {
         return var5;
      }

      class_2338 var22 = null;
      double var23 = Double.MAX_VALUE;

      for (byte var24 = 14; var24 <= 44; var24 += 3) {
         for (int var25 = -var24; var25 <= var24; var25 += 3) {
            for (int var26 = -var24; var26 <= var24; var26 += 3) {
               if (Math.abs(var25) >= var24 - 2 || Math.abs(var26) >= var24 - 2) {
                  int var27 = var4.method_10263() + var25;
                  int var28 = var4.method_10260() + var26;
                  if (var1.method_8393(var27 >> 4, var28 >> 4)) {
                     int var29 = var1.method_8624(class_2903.field_13203, var27, var28);
                     class_2338 var30 = new class_2338(var27, var29, var28);
                     if (var1.method_8477(var30)
                        && !isInsideHouseZone(var0, var3, var30)
                        && !isNearBadSpot(var2, var30)
                        && isWalkableSafeGround(var1, var30)
                        && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var30.method_10074(), false)
                        && hasHillsideCliffAdjacent(var1, var30)) {
                        double var31 = var30.method_10262(var4);
                        if (var31 < var23) {
                           var23 = var31;
                           var22 = var30.method_10062();
                        }
                     }
                  }
               }
            }
         }

         if (var22 != null && var24 <= 38) {
            return var22;
         }
      }

      return var22;
   }

   private static boolean isInsideHouseZone(BoryaEntity var0, HomeMemory.Дом var1, class_2338 var2) {
      if (TargetedMineLogic.isNearHome(var0, var2)) {
         return true;
      } else {
         return var1 == null
            ? false
            : Math.abs(var2.method_10263() + 0.5 - var1.x()) <= 11.0
               && Math.abs(var2.method_10260() + 0.5 - var1.z()) <= 11.0
               && var2.method_10264() >= var1.низ() - 4
               && var2.method_10264() <= var1.верх() + 6;
      }
   }

   private static boolean isNearBadSpot(Set<?> var0, class_2338 var1) {
      if (var0 != null && !var0.isEmpty()) {
         for (Object var3 : var0) {
            class_2338 var4 = null;
            if (var3 instanceof Long var5) {
               var4 = class_2338.method_10092(var5);
            } else if (var3 instanceof class_2338 var6) {
               var4 = var6;
            }

            if (var4 != null && var4.method_10262(var1) <= 9.0) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isWalkableSafeGround(class_3218 var0, class_2338 var1) {
      if (var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10084()).method_15769() && var0.method_8316(var1.method_10074()).method_15769()
         )
       {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         return var2.method_26220(var0, var1).method_1110() && var3.method_26220(var0, var1.method_10084()).method_1110()
            ? var4.method_26206(var0, var1.method_10074(), class_2350.field_11036)
               && !var4.method_27852(class_2246.field_10092)
               && !var4.method_27852(class_2246.field_10029)
            : false;
      } else {
         return false;
      }
   }

   private static int scoreCoveredMineOpeningNear(class_3218 var0, class_2338 var1) {
      int var2 = 0;

      for (byte var3 = -2; var3 <= 2; var3 += 2) {
         for (byte var4 = -2; var4 <= 2; var4 += 2) {
            for (byte var5 = -2; var5 <= 0; var5 += 2) {
               class_2338 var6 = var1.method_10069(var3, var5, var4);
               if (var0.method_8477(var6)
                  && var0.method_8320(var6).method_26220(var0, var6).method_1110()
                  && var0.method_8320(var6.method_10084()).method_26220(var0, var6.method_10084()).method_1110()
                  && var0.method_8316(var6).method_15769()
                  && var0.method_8316(var6.method_10074()).method_15769()
                  && var0.method_8314(class_1944.field_9284, var6) <= 4
                  && hasNaturalRockCeiling(var0, var6)) {
                  boolean var7 = hasInwardShaftAir(var0, var6);
                  boolean var8 = var7 && hasPlayerMineCues(var0, var6);
                  if (var8 || var7) {
                     int var9 = (var8 ? 60 : 0) + (var7 ? 30 : 0);
                     if (hasNaturalStoneWalls(var0, var6)) {
                        var9 += 15;
                     }

                     if (var9 > var2) {
                        var2 = var9;
                     }
                  }
               }
            }
         }
      }

      return var2;
   }

   private static boolean hasNaturalRockCeiling(class_3218 var0, class_2338 var1) {
      for (int var2 = 2; var2 <= 6; var2++) {
         class_2680 var3 = var0.method_8320(var1.method_10086(var2));
         if (isNaturalRockOrDirt(var3)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isNaturalRockOrDirt(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      return var0.method_26164(class_3481.field_25806)
         || var0.method_26164(class_3481.field_29822)
         || var1 == class_2246.field_10445
         || var1 == class_2246.field_29031
         || var1 == class_2246.field_10255
         || var1 == class_2246.field_9979
         || var1 == class_2246.field_10344;
   }

   private static boolean hasPlayerMineCues(class_3218 var0, class_2338 var1) {
      class_2339 var2 = new class_2339();

      for (int var3 = -2; var3 <= 2; var3++) {
         for (int var4 = -1; var4 <= 1; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               var2.method_10103(var1.method_10263() + var3, var1.method_10264() + var4, var1.method_10260() + var5);
               class_2248 var6 = var0.method_8320(var2).method_26204();
               if (var6 == class_2246.field_10336
                  || var6 == class_2246.field_10099
                  || var6 == class_2246.field_9983
                  || var6 == class_2246.field_10167
                  || var6 == class_2246.field_10425
                  || var6 == class_2246.field_10025
                  || var6 == class_2246.field_10596
                  || var6 == class_2246.field_10440) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean hasInwardShaftAir(class_3218 var0, class_2338 var1) {
      for (class_2350 var3 : class_2353.field_11062) {
         int var4 = 0;

         for (int var5 = 1; var5 <= 4; var5++) {
            class_2338 var6 = var1.method_10079(var3, var5);
            class_2338 var7 = var6.method_10087(Math.min(2, var5 - 1));
            if (var0.method_8320(var6).method_26220(var0, var6).method_1110() && var0.method_8314(class_1944.field_9284, var6) <= 4
               || var0.method_8320(var7).method_26220(var0, var7).method_1110() && var0.method_8314(class_1944.field_9284, var7) <= 4) {
               var4++;
            }
         }

         if (var4 >= 3) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasNaturalStoneWalls(class_3218 var0, class_2338 var1) {
      int var2 = 0;

      for (class_2350 var4 : class_2353.field_11062) {
         if (isNaturalRockOrDirt(var0.method_8320(var1.method_10093(var4))) || isNaturalRockOrDirt(var0.method_8320(var1.method_10084().method_10093(var4)))) {
            var2++;
         }
      }

      return var2 >= 2;
   }

   private static boolean hasHillsideCliffAdjacent(class_3218 var0, class_2338 var1) {
      for (class_2350 var3 : class_2353.field_11062) {
         for (int var4 = 1; var4 <= 2; var4++) {
            class_2338 var5 = var1.method_10079(var3, var4);
            int var6 = 0;

            for (int var7 = 0; var7 <= 5; var7++) {
               class_2680 var8 = var0.method_8320(var5.method_10086(var7));
               if (!isNaturalRockOrDirt(var8) || !var8.method_26234(var0, var5.method_10086(var7))) {
                  break;
               }

               var6++;
            }

            if (var6 >= 4) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean checkNativeMineStuck(BoryaEntity var0, class_2338 var1, int var2, int var3) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var4 && var1 != null) {
         UUID var20 = var0.method_5667();
         long var6 = var4.method_8510();
         double var8 = var0.method_5649(var1.method_10263() + 0.5, var1.method_10264() + 0.5, var1.method_10260() + 0.5);
         BoryaSmartMineHelper.NativeMineWatch var10 = NATIVE_WATCH.get(var20);
         if (var10 != null && var1.equals(var10.targetPos)) {
            int var21 = var2 > 0 ? Math.max(0, var0.field_6012 - var2) : 0;
            int var12 = var3 > 0 ? Math.max(0, var0.field_6012 - var3) : 0;
            boolean var13 = var3 > 0 && var12 < 360 && var8 <= 30.0;
            double var14 = (var0.method_23317() - var10.lastX) * (var0.method_23317() - var10.lastX)
               + (var0.method_23318() - var10.lastY) * (var0.method_23318() - var10.lastY)
               + (var0.method_23321() - var10.lastZ) * (var0.method_23321() - var10.lastZ);
            if (var14 >= 0.36) {
               var10.lastX = var0.method_23317();
               var10.lastY = var0.method_23318();
               var10.lastZ = var0.method_23321();
               var10.sinceTick = var6;
            }

            if (var8 < var10.bestDistSq - 0.36) {
               var10.bestDistSq = var8;
               var10.sinceTick = var6;
            } else if (var13 && var6 - var10.firstTick < 600L) {
               var10.sinceTick = var6;
            }

            boolean var16 = !var13 && var21 > 440 && var6 - var10.sinceTick > 220L
               || !var13 && var6 - var10.sinceTick > 340L && var8 >= var10.bestDistSq - 0.36
               || var6 - var10.firstTick > 900L;
            if (var16) {
               NATIVE_WATCH.remove(var20);
               var4.method_8517(var0.method_5628(), var1, -1);

               try {
                  var0.stop();
               } catch (Throwable var19) {
               }

               try {
                  var0.method_5942().method_6340();
               } catch (Throwable var18) {
               }

               queueKirkaDefer(var0, var1);
               return true;
            } else {
               return false;
            }
         } else {
            BoryaSmartMineHelper.NativeMineWatch var11 = new BoryaSmartMineHelper.NativeMineWatch();
            var11.targetPos = var1.method_10062();
            var11.firstTick = var6;
            var11.sinceTick = var6;
            var11.bestDistSq = var8;
            var11.lastX = var0.method_23317();
            var11.lastY = var0.method_23318();
            var11.lastZ = var0.method_23321();
            NATIVE_WATCH.put(var20, var11);
            return false;
         }
      } else {
         if (var0 != null) {
            NATIVE_WATCH.remove(var0.method_5667());
         }

         return false;
      }
   }

   public static void queueKirkaDefer(BoryaEntity var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         KIRKA_DEFER_QUEUE.put(var0.method_5667(), var1.method_10062());
      }
   }

   public static class_2338 pollKirkaDefer(BoryaEntity var0) {
      return var0 == null ? null : KIRKA_DEFER_QUEUE.remove(var0.method_5667());
   }

   public static void onPlayerBrokeBlock(class_3218 var0, class_1657 var1, class_2338 var2, class_2680 var3) {
      if (var0 != null && var1 instanceof class_3222 var4 && var2 != null && var3 != null && !var3.method_26215()) {
         if (!var4.method_7325() && !var4.method_7337()) {
            if (!TargetedMineLogic.isAlwaysProtectedBlock(var0, var2, var3) && !TargetedMineLogic.isBuiltMaterial(var3)) {
               boolean var5 = TargetedMineLogic.isAnyOre(var3);
               if (var5) {
                  boolean var6 = false;
                  long var7 = var0.method_8510();
                  String var9 = var5 ? oreFamilyKey(var3) : "";
                  BoryaSmartMineHelper.MineStreak var10 = PLAYER_MINE_STREAK.get(var4.method_5667());
                  boolean var11 = var10 != null
                     && var7 - var10.lastTick <= 120L
                     && var10.lastPos != null
                     && var2.method_10262(var10.lastPos) <= 49.0
                     && (var5 ? var9.equals(var10.oreGroup) : var10.block == var3.method_26204());
                  if (var11) {
                     var10.count++;
                     var10.lastPos = var2.method_10062();
                     var10.lastTick = var7;
                  } else {
                     var10 = new BoryaSmartMineHelper.MineStreak();
                     var10.block = var3.method_26204();
                     var10.oreGroup = var9;
                     var10.lastPos = var2.method_10062();
                     var10.lastTick = var7;
                     var10.count = 1;
                     PLAYER_MINE_STREAK.put(var4.method_5667(), var10);
                  }

                  int var12 = var5 ? 1 : 3;
                  if (var10.count >= var12) {
                     List var13 = var0.method_8390(
                        BoryaEntity.class,
                        var4.method_5829().method_1014(14.0),
                        var1x -> var1x != null
                           && var1x.method_5805()
                           && var1x.method_5649(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.5) <= 196.0
                     );
                     if (!var13.isEmpty()) {
                        var13.sort(
                           Comparator.comparingDouble(
                              var1x -> var1x.method_5649(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.5)
                           )
                        );
                        BoryaEntity var14 = null;

                        for (BoryaEntity var16 : var13) {
                           if (isEligibleForAutoAssist(var16, var0, var4, var2, var3, var7)) {
                              var14 = var16;
                              break;
                           }
                        }

                        if (var14 != null) {
                           BoryaEntity var23 = var14;
                           List var24 = var5
                              ? collectOreAssistTargets(var0, var23, var4, var2, var3)
                              : collectTunnelAssistTargets(var0, var23, var4, var2, var3);
                           if (!var24.isEmpty()) {
                              boolean var17 = false;

                              for (class_2338 var19 : var24) {
                                 if (hasAnyAirNeighbor(var0, var19) && Math.abs(var19.method_10264() - var23.method_31478()) <= 4) {
                                    var17 = true;
                                    break;
                                 }
                              }

                              if (var17) {
                                 AddonBoryaState.Data var25 = AddonBoryaState.of(var23);
                                 LinkedHashSet var26 = new LinkedHashSet<>(var25.targetedMineQueue);
                                 int var20 = 0;

                                 for (class_2338 var22 : var24) {
                                    if (var26.size() >= 40) {
                                       break;
                                    }

                                    if (var26.add(var22)) {
                                       var25.targetedMineQueue.add(var22);
                                       var20++;
                                    }
                                 }

                                 if (var20 > 0) {
                                    boolean var27 = ACTIVE_AUTO_ASSIST.containsKey(var23.method_5667())
                                       && AddonBoryaState.isOrderActive(var23, AddonBoryaState.Order.MINE_TARGET);
                                    var25.targetedMineLabel = var5 ? "руду рядом" : "породу рядом";
                                    var25.targetedMineDeliverTo = var4.method_5667();
                                    ACTIVE_AUTO_ASSIST.put(var23.method_5667(), var4.method_5667());
                                    if (!var27) {
                                       if (BoryaFollowHelper.isFollowingPlayer(var23)) {
                                          RESTORE_FOLLOW_AFTER_ASSIST.add(var23.method_5667());
                                       }

                                       var23.flip("ходить за мной", false);
                                       BoryaFollowHelper.onClearedStayMode(var23);
                                       AddonBoryaState.startOrder(var23, AddonBoryaState.Order.MINE_TARGET, 1800L);
                                       if (var7 >= ASSIST_SPEAK_COOLDOWN.getOrDefault(var23.method_5667(), 0L)) {
                                          ASSIST_SPEAK_COOLDOWN.put(var23.method_5667(), var7 + 900L);
                                          AddonSpeech.speakExact(var23, "Помогу докопать!", "радость", 9, null, class_243.method_24953(var2));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isEligibleForAutoAssist(BoryaEntity var0, class_3218 var1, class_3222 var2, class_2338 var3, class_2680 var4, long var5) {
      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      }

      if (var0.погиб()
         || var0.вОбмороке()
         || var0.method_6113()
         || var0.method_5765()
         || ElytraFlightHelper.isFlying(var0)
         || BoryaFollowHelper.isStayMode(var0)) {
         return false;
      }

      if (var0.method_5968() != null || CoreBugFixHooks.isPhase8ExclusiveActive(var0) || TargetedMineLogic.isNearHome(var0, var3)) {
         return false;
      }

      if (BoryaModCompatHelper.isProtectedModdedBlock(var4)) {
         return false;
      }

      if (TargetedMineLogic.isAnyOre(var4) && !CoreBugFixHooks.canBoryaMineOre()) {
         return false;
      }

      if (var4.method_29291() && var4.method_26164(class_3481.field_33715) && !CoreBugFixHooks.canBoryaMineOre()) {
         return false;
      }

      if (!hasUsableToolFor(var0, var4)) {
         return false;
      }

      if (var0.tasks() != null && var0.tasks().current() != null) {
         Task var7 = var0.tasks().current();
         String var8 = var7.name();
         if ("Fight".equals(var8)
            || "Foe".equals(var8)
            || "Sleep".equals(var8)
            || "Faint".equals(var8)
            || "Fallen".equals(var8)
            || "Burrow".equals(var8)
            || "Bunker".equals(var8)
            || "Boom".equals(var8)) {
            return false;
         }
      }

      UUID var10 = var0.method_5667();
      AddonBoryaState.Data var11 = AddonBoryaState.of(var0);
      boolean var9 = AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)
         && var2.method_5667().equals(ACTIVE_AUTO_ASSIST.get(var10))
         && var11.targetedMineQueue.size() < 32;
      if (var9) {
         return true;
      } else {
         return AddonBoryaState.hasAnyOrder(var0) ? false : var5 >= ASSIST_COOLDOWN.getOrDefault(var10, 0L);
      }
   }

   private static boolean isNaturalTunnelStone(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      return var0.method_26164(class_3481.field_25806)
         || var0.method_26164(class_3481.field_25807)
         || var1 == class_2246.field_10340
         || var1 == class_2246.field_28888
         || var1 == class_2246.field_29031
         || var1 == class_2246.field_10445
         || var1 == class_2246.field_10115
         || var1 == class_2246.field_10508
         || var1 == class_2246.field_10474
         || var1 == class_2246.field_27165
         || var1 == class_2246.field_10515
         || var1 == class_2246.field_22091
         || var1 == class_2246.field_23869
         || var1 == class_2246.field_9979
         || var1 == class_2246.field_10344
         || var1 == class_2246.field_10255
         || var1 == class_2246.field_10460
         || var1 == class_2246.field_10566;
   }

   private static String oreFamilyKey(class_2680 var0) {
      String var1 = class_7923.field_41175.method_10221(var0.method_26204()).method_12832();
      return var1.startsWith("deepslate_") ? var1.substring("deepslate_".length()) : var1;
   }

   private static boolean matchesSameOreOrBlock(class_2680 var0, class_2680 var1) {
      if (var0 != null && !var0.method_26215()) {
         return var0.method_26204() == var1.method_26204()
            ? true
            : TargetedMineLogic.isAnyOre(var1) && TargetedMineLogic.isAnyOre(var0) && oreFamilyKey(var0).equals(oreFamilyKey(var1));
      } else {
         return false;
      }
   }

   private static boolean hasUsableToolFor(BoryaEntity var0, class_2680 var1) {
      if (isMatchingToolStack(var0.method_6047(), var1)) {
         return true;
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.method_5439(); var3++) {
            if (isMatchingToolStack(var2.method_5438(var3), var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isMatchingToolStack(class_1799 var0, class_2680 var1) {
      if (var0 == null || var0.method_7960()) {
         return false;
      } else if (!(var0.method_7909() instanceof class_1810) && !(var0.method_7909() instanceof class_1821)) {
         return false;
      } else {
         return !CoreBugFixHooks.canBoryaUseToolOrWeapon(var0) ? false : !var1.method_29291() || var0.method_7951(var1);
      }
   }

   private static List<class_2338> collectOreAssistTargets(class_3218 var0, BoryaEntity var1, class_3222 var2, class_2338 var3, class_2680 var4) {
      class_2338 var5 = var2.method_24515().method_10074();
      class_2338 var6 = var1.method_24515().method_10074();
      LinkedHashSet var7 = new LinkedHashSet();
      Predicate var8 = var5x -> {
         if (!var5x.equals(var5) && !var5x.equals(var6)) {
            class_2680 var6x = var0.method_8320(var5x);
            return matchesSameOreOrBlock(var6x, var4)
               && !BoryaModCompatHelper.isProtectedModdedBlock(var6x)
               && TargetedMineLogic.isSafeToMineBlock(var0, var1, var5x, var6x)
               && !TargetedMineLogic.isProtectedHouseBlock(var0, var1, var5x, false);
         } else {
            return false;
         }
      };
      ArrayList var9 = new ArrayList();

      for (int var10 = -1; var10 <= 1; var10++) {
         for (int var11 = -1; var11 <= 1; var11++) {
            for (int var12 = -1; var12 <= 1; var12++) {
               if (var10 != 0 || var11 != 0 || var12 != 0) {
                  class_2338 var13 = var3.method_10069(var10, var11, var12);
                  if (var8.test(var13)) {
                     var9.add(var13.method_10062());
                  }
               }
            }
         }
      }

      var9.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var3)));

      for (class_2338 var16 : var9) {
         if (var7.size() >= 36) {
            break;
         }

         if (!var7.contains(var16)) {
            List var17 = TargetedMineLogic.expandSafeVein(var0, var16, var8, 36 - var7.size());
            var7.addAll(var17);
         }
      }

      ArrayList var15 = new ArrayList(var7);
      var15.sort(Comparator.<class_2338, Boolean>comparing(var1x -> !hasAnyAirNeighbor(var0, var1x)).thenComparingDouble(var1x -> var1x.method_10262(var3)));
      return var15;
   }

   private static List<class_2338> collectTunnelAssistTargets(class_3218 var0, BoryaEntity var1, class_3222 var2, class_2338 var3, class_2680 var4) {
      class_2338 var5 = var2.method_24515();
      class_2338 var6 = var5.method_10074();
      class_2338 var7 = var1.method_24515().method_10074();
      boolean var8 = var3.method_10264() < var5.method_10264();
      ArrayList var9 = new ArrayList();

      for (int var10 = -3; var10 <= 3; var10++) {
         for (int var11 = -3; var11 <= 3; var11++) {
            for (int var12 = -1; var12 <= 2; var12++) {
               class_2338 var13 = var3.method_10069(var10, var12, var11);
               if (!var13.equals(var6) && !var13.equals(var7) && (var8 || var13.method_10264() >= var5.method_10264())) {
                  class_2680 var14 = var0.method_8320(var13);
                  if (matchesSameOreOrBlock(var14, var4)
                     && hasAnyAirNeighbor(var0, var13)
                     && !BoryaModCompatHelper.isProtectedModdedBlock(var14)
                     && TargetedMineLogic.isSafeToMineBlock(var0, var1, var13, var14)
                     && !TargetedMineLogic.isProtectedHouseBlock(var0, var1, var13, false)) {
                     var9.add(var13.method_10062());
                  }
               }
            }
         }
      }

      var9.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var3)));
      return var9.size() > 6 ? new ArrayList<>(var9.subList(0, 6)) : var9;
   }

   private static boolean hasAnyAirNeighbor(class_3218 var0, class_2338 var1) {
      for (class_2350 var5 : class_2350.values()) {
         class_2338 var6 = var1.method_10093(var5);
         if (var0.method_8320(var6).method_26220(var0, var6).method_1110()) {
            return true;
         }
      }

      return false;
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && !var0.method_31481()) {
         UUID var2 = var0.method_5667();
         class_5321 var3 = var1.method_27983();
         class_5321 var4 = LAST_BORYA_DIM.put(var2, var3);
         if (var4 != null && !var4.equals(var3)) {
            ensureSafePostPortalArrival(var0, var1);
         }

         long var5 = var1.method_8510();
         BoryaSmartMineHelper.SoloMineWatch var7 = SOLO_MINE_WATCH.get(var2);
         if (var7 != null) {
            if (var5 <= var7.expiresTick
               && !BoryaFollowHelper.isStayMode(var0)
               && !BoryaFollowHelper.isFollowingPlayer(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !var0.вПутиДомой()) {
               if (var5 - var7.startTick >= 40L) {
                  boolean var8 = var0.свояШахта() != null && (var0.свояШахта().вПоходе() || var0.свояШахта().ждётДождя());
                  if (!var8) {
                     SOLO_MINE_WATCH.remove(var2);
                     List var9 = TargetedMineLogic.findSafeResourceBlocks(
                        var1,
                        var0,
                        var0.method_24515(),
                        36,
                        var0x -> var0x.method_26164(class_3481.field_29193)
                           || var0x.method_26164(class_3481.field_28988)
                           || var0x.method_26164(class_3481.field_29195)
                           || var0x.method_26164(class_3481.field_23062)
                           || var0x.method_26164(class_3481.field_28989)
                           || var0x.method_26164(class_3481.field_28990)
                           || var0x.method_26164(class_3481.field_28991)
                           || var0x.method_26164(class_3481.field_29194),
                        14,
                        false
                     );
                     if (var9.isEmpty()) {
                        var9 = TargetedMineLogic.findSafeResourceBlocks(
                           var1,
                           var0,
                           var0.method_24515(),
                           24,
                           var0x -> var0x.method_27852(class_2246.field_10340)
                              || var0x.method_27852(class_2246.field_28888)
                              || var0x.method_27852(class_2246.field_10418),
                           10,
                           false
                        );
                     }

                     if (!var9.isEmpty()) {
                        AddonBoryaState.Data var10 = AddonBoryaState.of(var0);
                        var10.targetedMineQueue.clear();
                        var10.targetedMineQueue.addAll(var9);
                        var10.targetedMineLabel = var7.label != null ? var7.label : "руду";
                        var10.targetedMineDeliverTo = var7.requesterId;
                        AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, 4800L);
                     }
                  }
               }
            } else {
               SOLO_MINE_WATCH.remove(var2);
            }
         }

         if (var5 >= NEXT_MINE_FINDS_TICK.getOrDefault(var2, 0L)) {
            NEXT_MINE_FINDS_TICK.put(var2, var5 + 20L);
            tickMineFindsTreasure(var0, var1);
         }

         if (var5 >= NEXT_PROACTIVE_SCAN_TICK.getOrDefault(var2, 0L)) {
            NEXT_PROACTIVE_SCAN_TICK.put(var2, var5 + 40L);
            tryStartProactiveOreMining(var0, var1, var5);
         }

         UUID var11 = ACTIVE_AUTO_ASSIST.get(var2);
         if (var11 != null) {
            if (!AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)) {
               clearAutoAssist(var0);
            } else {
               class_3222 var12 = var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var11) : null;
               if (var0.method_5968() != null || var12 == null || !var12.method_5805() || var12.method_37908() != var1 || var12.method_5858(var0) > 784.0) {
                  AddonBoryaState.Data var13 = AddonBoryaState.of(var0);
                  var13.targetedMineQueue.clear();
               }
            }
         }
      }
   }

   public static boolean isAutoAssistActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_AUTO_ASSIST.containsKey(var0.method_5667());
   }

   private static void tryStartProactiveOreMining(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      if (!ACTIVE_AUTO_ASSIST.containsKey(var4)
         && CoreBugFixHooks.canBoryaMineOre()
         && BoryaFollowHelper.isFollowingPlayer(var0)
         && !AddonBoryaState.hasAnyOrder(var0)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
         && var0.method_5968() == null
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.method_6113()
         && !var0.method_5765()
         && !ElytraFlightHelper.isFlying(var0)
         && var2 >= ASSIST_COOLDOWN.getOrDefault(var4, 0L)) {
         class_3222 var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
         if (var5 != null && var5.method_5805() && !var5.method_7325() && !var5.method_7337()) {
            class_2338 var6 = var0.method_24515();
            class_2338 var7 = var5.method_24515().method_10074();
            class_2338 var8 = var6.method_10074();
            class_2338 var9 = null;
            class_2680 var10 = null;
            double var11 = Double.MAX_VALUE;
            class_2339 var13 = new class_2339();

            for (int var14 = -5; var14 <= 5; var14++) {
               for (int var15 = -5; var15 <= 5; var15++) {
                  for (int var16 = -2; var16 <= 3; var16++) {
                     var13.method_10103(var6.method_10263() + var14, var6.method_10264() + var16, var6.method_10260() + var15);
                     if (var1.method_8477(var13) && !var13.equals(var7) && !var13.equals(var8) && !TargetedMineLogic.isNearHome(var0, var13)) {
                        class_2680 var17 = var1.method_8320(var13);
                        if (TargetedMineLogic.isAnyOre(var17)
                           && hasAnyAirNeighbor(var1, var13)
                           && !BoryaModCompatHelper.isProtectedModdedBlock(var17)
                           && hasUsableToolFor(var0, var17)
                           && TargetedMineLogic.isSafeToMineBlock(var1, var0, var13, var17)
                           && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var13, false)) {
                           double var18 = var13.method_10262(var6);
                           if (var18 < var11) {
                              var11 = var18;
                              var9 = var13.method_10062();
                              var10 = var17;
                           }
                        }
                     }
                  }
               }
            }

            if (var9 != null && var10 != null) {
               class_2338 var21 = var9;
               class_2680 var22 = var10;
               List var23 = TargetedMineLogic.expandSafeVein(
                  var1,
                  var21,
                  var5x -> var1.method_8477(var5x)
                     && !var5x.equals(var7)
                     && !var5x.equals(var8)
                     && matchesSameOreOrBlock(var1.method_8320(var5x), var22)
                     && TargetedMineLogic.isSafeToMineBlock(var1, var0, var5x, var1.method_8320(var5x))
                     && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var5x, false),
                  16
               );
               if (!var23.isEmpty()) {
                  AddonBoryaState.Data var24 = AddonBoryaState.of(var0);
                  LinkedHashSet var25 = new LinkedHashSet<>(var24.targetedMineQueue);

                  for (class_2338 var20 : var23) {
                     if (var25.size() >= 18) {
                        break;
                     }

                     if (var25.add(var20)) {
                        var24.targetedMineQueue.add(var20);
                     }
                  }

                  if (!var24.targetedMineQueue.isEmpty()) {
                     var24.targetedMineLabel = "руду рядом";
                     var24.targetedMineDeliverTo = var5.method_5667();
                     ACTIVE_AUTO_ASSIST.put(var4, var5.method_5667());
                     RESTORE_FOLLOW_AFTER_ASSIST.add(var4);
                     var0.flip("ходить за мной", false);
                     BoryaFollowHelper.onClearedStayMode(var0);
                     AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, 1800L);
                     if (var2 >= ASSIST_SPEAK_COOLDOWN.getOrDefault(var4, 0L)) {
                        ASSIST_SPEAK_COOLDOWN.put(var4, var2 + 900L);
                        AddonSpeech.speakExact(
                           var0, "Смотри, тут жила руды! Щас быстренько добуду и догоню!", "радость", 9, null, class_243.method_24953(var21)
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearAutoAssist(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         if (ACTIVE_AUTO_ASSIST.remove(var1) != null && var0.method_37908() instanceof class_3218 var2) {
            ASSIST_COOLDOWN.put(var1, var2.method_8510() + 40L);
         }

         if (RESTORE_FOLLOW_AFTER_ASSIST.remove(var1) && var0.method_5805() && !BoryaFollowHelper.isStayMode(var0) && !AddonBoryaState.hasAnyOrder(var0)) {
            var0.flip("ходить за мной", true);
            BoryaFollowHelper.onFollowStarted(var0);
         }
      }
   }

   public static boolean isStrictlySafeArrival(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         if (var1.method_10264() <= var0.method_31607() + 1) {
            return false;
         }

         if (class_1937.field_25180.equals(var0.method_27983()) && var1.method_10264() >= 122) {
            return false;
         }

         if (var0.method_8316(var1).method_15769()
            && var0.method_8316(var1.method_10084()).method_15769()
            && var0.method_8316(var1.method_10074()).method_15769()) {
            class_2680 var2 = var0.method_8320(var1);
            class_2680 var3 = var0.method_8320(var1.method_10084());
            class_2680 var4 = var0.method_8320(var1.method_10074());
            if (!var2.method_26220(var0, var1).method_1110() || !var3.method_26220(var0, var1.method_10084()).method_1110()) {
               return false;
            }

            if (!isHazardArrivalBlock(var2) && !isHazardArrivalBlock(var3) && !isHazardArrivalBlock(var4)) {
               if (class_1937.field_25180.equals(var0.method_27983()) && var1.method_10264() >= 120 && var4.method_27852(class_2246.field_9987)) {
                  return false;
               } else {
                  return !var4.method_26206(var0, var1.method_10074(), class_2350.field_11036) ? false : hasOpenHorizontalNeighbor(var0, var1);
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasOpenHorizontalNeighbor(class_3218 var0, class_2338 var1) {
      for (class_2350 var3 : class_2353.field_11062) {
         class_2338 var4 = var1.method_10093(var3);
         if (var0.method_8320(var4).method_26220(var0, var4).method_1110()
            && var0.method_8320(var4.method_10084()).method_26220(var0, var4.method_10084()).method_1110()
            && var0.method_8316(var4).method_15769()) {
            return true;
         }
      }

      return false;
   }

   private static boolean isHazardArrivalBlock(class_2680 var0) {
      if (var0 != null && !var0.method_26215()) {
         class_2248 var1 = var0.method_26204();
         return var1 == class_2246.field_10164
            || var1 == class_2246.field_10036
            || var1 == class_2246.field_22089
            || var1 == class_2246.field_10092
            || var1 == class_2246.field_17350
            || var1 == class_2246.field_23860
            || var1 == class_2246.field_10029
            || var1 == class_2246.field_16999
            || var1 == class_2246.field_27879
            || var1 == class_2246.field_10606
            || var1 == class_2246.field_10316
            || var1 == class_2246.field_10027;
      } else {
         return false;
      }
   }

   public static class_2338 findStrictlySafeArrival(class_3218 var0, class_2338 var1, int var2) {
      if (var0 != null && var1 != null) {
         class_2338 var3 = null;
         double var4 = Double.MAX_VALUE;
         class_2339 var6 = new class_2339();

         for (int var7 = 0; var7 <= var2; var7++) {
            for (int var8 = -var7; var8 <= var7; var8++) {
               for (int var9 = -var7; var9 <= var7; var9++) {
                  if (var7 <= 0 || Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                     for (int var10 = -4; var10 <= 6; var10++) {
                        var6.method_10103(var1.method_10263() + var8, var1.method_10264() + var10, var1.method_10260() + var9);
                        if (isStrictlySafeArrival(var0, var6)) {
                           double var11 = var6.method_10262(var1);
                           if (var11 < var4) {
                              var4 = var11;
                              var3 = var6.method_10062();
                           }
                        }
                     }
                  }
               }
            }

            if (var3 != null) {
               return var3;
            }
         }

         if (class_1937.field_25181.equals(var0.method_27983())) {
            class_2338 var13 = new class_2338(100, 49, 0);

            for (int var14 = 0; var14 <= 4; var14++) {
               for (int var15 = -var14; var15 <= var14; var15++) {
                  for (int var16 = -var14; var16 <= var14; var16++) {
                     for (int var17 = -2; var17 <= 3; var17++) {
                        var6.method_10103(var13.method_10263() + var15, var13.method_10264() + var17, var13.method_10260() + var16);
                        if (isStrictlySafeArrival(var0, var6)) {
                           return var6.method_10062();
                        }
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void ensureSafePostPortalArrival(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && !var0.method_31481()) {
         LAST_BORYA_DIM.put(var0.method_5667(), var1.method_27983());
         var0.method_5646();
         var0.field_6017 = 0.0F;
         if (class_1937.field_25180.equals(var1.method_27983())) {
            var0.method_6092(new class_1293(class_1294.field_5918, 100, 0, false, false));
            var0.method_6092(new class_1293(class_1294.field_5907, 60, 0, false, false));
         }

         class_2338 var2 = var0.method_24515();
         if (!class_1937.field_25181.equals(var1.method_27983())
            && (
               var1.method_8320(var2).method_27852(class_2246.field_10316)
                  || var1.method_8320(var2.method_10084()).method_27852(class_2246.field_10316)
                  || var1.method_8320(var2.method_10074()).method_27852(class_2246.field_10316)
            )) {
            class_2338 var3 = PortalAndDimensionHelper.findExactNetherPortalInteriorFeet(var1, var2, 2);
            if (var3 != null) {
               var0.method_5808(var3.method_10263() + 0.5, var3.method_10264() + 0.05, var3.method_10260() + 0.5, var0.method_36454(), var0.method_36455());
               var0.method_18799(class_243.field_1353);
               var0.field_6017 = 0.0F;
               var0.method_30229();
               return;
            }
         }

         if (!isStrictlySafeArrival(var1, var2) || !var1.method_17892(var0) || var0.method_5757()) {
            if (!class_1937.field_25181.equals(var1.method_27983())) {
               class_2338 var11 = PortalAndDimensionHelper.findExactNetherPortalInteriorFeet(var1, var2, 24);
               if (var11 != null) {
                  var0.method_5808(
                     var11.method_10263() + 0.5, var11.method_10264() + 0.05, var11.method_10260() + 0.5, var0.method_36454(), var0.method_36455()
                  );
                  var0.method_18799(class_243.field_1353);
                  var0.field_6017 = 0.0F;
                  var0.method_30229();
                  return;
               }
            }

            class_2338 var12 = findStrictlySafeArrival(var1, var2, 12);
            if (var12 == null) {
               class_3222 var4 = null;
               double var5 = 2304.0;

               for (class_3222 var8 : var1.method_18456()) {
                  if (var8 != null && var8.method_5805() && !var8.method_7325()) {
                     double var9 = var8.method_5858(var0);
                     if (var9 < var5) {
                        var5 = var9;
                        var4 = var8;
                     }
                  }
               }

               if (var4 != null) {
                  var12 = findStrictlySafeArrival(var1, var4.method_24515(), 5);
               }
            }

            if (var12 != null) {
               var0.method_5808(var12.method_10263() + 0.5, var12.method_10264() + 0.05, var12.method_10260() + 0.5, var0.method_36454(), var0.method_36455());
               var0.method_18799(class_243.field_1353);
               var0.field_6017 = 0.0F;
            }
         }
      }
   }

   private static void tickMineFindsTreasure(BoryaEntity var0, class_3218 var1) {
      if (MineProgress.взят("находки")) {
         if (!(var0.method_23318() > 48.0) && var0.method_5968() == null) {
            boolean var2 = AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET) || var0.свояШахта() != null && var0.свояШахта().вПоходе();
            if (!var2) {
               Task var3 = var0.tasks() != null ? var0.tasks().current() : null;
               if (var3 != null) {
                  String var4 = var3.getClass().getSimpleName();
                  var2 = "Добывает".equals(var4) || "СамВШахту".equals(var4) || "СвояШахта".equals(var4);
               }
            }

            if (var2 || var0.field_6252 && var0.method_6047().method_7909() instanceof class_1810) {
               long var16 = var1.method_8510();
               long var5 = LAST_MINE_FIND_TICK.getOrDefault(var0.method_5667(), -99999L);
               if (var16 - var5 >= 2400L) {
                  if (var1.field_9229.method_43048(45) == 0) {
                     class_1799 var7 = rollMineFindLoot(var1);
                     if (!var7.method_7960()) {
                        LAST_MINE_FIND_TICK.put(var0.method_5667(), var16);
                        AddonBoryaState.stowOrDrop(var0, var7);
                        var1.method_14199(class_2398.field_11215, var0.method_23317(), var0.method_23318() + 1.1, var0.method_23321(), 14, 0.4, 0.45, 0.4, 0.15);
                        var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 5, 0.3, 0.25, 0.3, 0.02);
                        var1.method_8396(null, var0.method_24515(), class_3417.field_26980, class_3419.field_15248, 0.8F, 1.15F);
                        class_3222 var8 = null;
                        UUID var9 = BoryaMultiplayerHelper.getOwnerUuid(var0);
                        if (var9 != null && var1.method_8503() != null) {
                           class_3222 var10 = var1.method_8503().method_3760().method_14602(var9);
                           if (var10 != null && var10.method_5805() && var10.method_37908() == var1 && var10.method_5858(var0) <= 576.0) {
                              var8 = var10;
                           }
                        }

                        if (var8 == null) {
                           double var17 = 576.0;

                           for (class_3222 var13 : var1.method_18456()) {
                              if (var13 != null && var13.method_5805() && !var13.method_7325()) {
                                 double var14 = var13.method_5858(var0);
                                 if (var14 < var17) {
                                    var17 = var14;
                                    var8 = var13;
                                 }
                              }
                           }
                        }

                        if (var8 != null) {
                           String var18 = var7.method_31574(class_1802.field_8463)
                              ? "золотое яблоко"
                              : (var7.method_31574(class_1802.field_8598) ? "зачарованную книгу" : "пластинку");
                           AddonSpeech.speakExact(
                              var0,
                              "Ого!! Смотри какую находку я откопал в шахте — " + var18 + "! Положил в свой мешок!",
                              "радость",
                              9,
                              null,
                              var8.method_33571()
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class_1799 rollMineFindLoot(class_3218 var0) {
      int var1 = var0.field_9229.method_43048(100);
      if (var1 < 45) {
         try {
            class_7226 var2 = var0.method_30349().method_46762(class_7924.field_41265);
            class_5321[] var3 = new class_5321[]{
               class_1893.field_9131,
               class_1893.field_9119,
               class_1893.field_9130,
               class_1893.field_9118,
               class_1893.field_9111,
               class_1893.field_9129,
               class_1893.field_9110,
               class_1893.field_9099,
               class_1893.field_9101
            };
            int[] var4 = new int[]{4, 3, 2, 3, 3, 3, 2, 1, 1};
            int var5 = var0.field_9229.method_43048(var3.length);
            class_6880 var6 = (class_6880)var2.method_46746(var3[var5]).orElse(null);
            if (var6 != null) {
               int var7 = 1 + var0.field_9229.method_43048(var4[var5]);
               return class_1772.method_7808(new class_1889(var6, var7));
            }
         } catch (Throwable var8) {
         }

         return new class_1799(class_1802.field_8463);
      } else {
         return var1 < 75 ? new class_1799(class_1802.field_8463) : new class_1799(FIND_DISCS[var0.field_9229.method_43048(FIND_DISCS.length)]);
      }
   }

   private static final class MineStreak {
      class_2248 block;
      String oreGroup;
      class_2338 lastPos;
      long lastTick;
      int count;
   }

   private static final class NativeMineWatch {
      class_2338 targetPos;
      long firstTick;
      long sinceTick;
      double bestDistSq;
      double lastX;
      double lastY;
      double lastZ;
   }

   private static final class SoloMineWatch {
      final UUID requesterId;
      final String label;
      final long startTick;
      final long expiresTick;

      SoloMineWatch(UUID var1, String var2, long var3, long var5) {
         this.requesterId = var1;
         this.label = var2;
         this.startTick = var3;
         this.expiresTick = var5;
      }
   }
}
