package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.task.Task;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1569;
import net.minecraft.class_1589;
import net.minecraft.class_1621;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2272;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3922;
import net.minecraft.class_4095;
import net.minecraft.class_4140;
import net.minecraft.class_5419;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.server.MinecraftServer;

public final class BoryaBugfixes281Helper {
   private static final Random RNG = new Random();
   private static final Map<BoryaBed, Long> BED_SUPPRESS_UNTIL = Collections.synchronizedMap(new WeakHashMap<>());
   private static final Map<String, Long> LEVEL_BED_SUPPRESS_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBugfixes281Helper.IdleWatch> IDLE_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SPECIAL_EAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAKE_BITE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_BED_BOUNCE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> BED_BOUNCE_STREAK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAMPFIRE_LEAP_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_ORE_CALLOUT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_ORE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, class_2338> LAST_EMPTY_ORE_SCAN_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_MOB_CALLOUT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAKE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, class_2338> CACHED_CAKE_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_ANNOUNCED_ORE_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> LAST_ANNOUNCED_MOB_ID = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> FOLLOW_STUCK_CHECKS = new ConcurrentHashMap<>();
   private static final Map<UUID, class_243> FOLLOW_LAST_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBugfixes281Helper.HopWatch> HOP_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ANTI_HOP_SUPPRESS_UNTIL = new ConcurrentHashMap<>();
   private static final class_2339 SCRATCH_POS = new class_2339();
   private static final class_2339 SCRATCH_POS_2 = new class_2339();

   private BoryaBugfixes281Helper() {
   }

   public static void clearAll() {
      BED_SUPPRESS_UNTIL.clear();
      LEVEL_BED_SUPPRESS_UNTIL.clear();
      IDLE_WATCH.clear();
      NEXT_SPECIAL_EAT_TICK.clear();
      NEXT_CAKE_BITE_TICK.clear();
      NEXT_BED_BOUNCE_TICK.clear();
      BED_BOUNCE_STREAK.clear();
      NEXT_CAMPFIRE_LEAP_TICK.clear();
      NEXT_ORE_CALLOUT_TICK.clear();
      NEXT_ORE_SCAN_TICK.clear();
      LAST_EMPTY_ORE_SCAN_POS.clear();
      NEXT_MOB_CALLOUT_TICK.clear();
      NEXT_CAKE_SCAN_TICK.clear();
      CACHED_CAKE_POS.clear();
      LAST_ANNOUNCED_ORE_POS.clear();
      LAST_ANNOUNCED_MOB_ID.clear();
      FOLLOW_STUCK_CHECKS.clear();
      FOLLOW_LAST_POS.clear();
      HOP_WATCH.clear();
      ANTI_HOP_SUPPRESS_UNTIL.clear();
   }

   public static boolean canSeeOutsideSky(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8597().comp_642()) {
         class_2338 var2 = var1.method_10084();
         if (hasDirectOpenSky(var0, var2)) {
            return true;
         }

         for (class_2350 var4 : class_2353.field_11062) {
            class_2339 var5 = var2.method_25503();

            for (int var6 = 1; var6 <= 5; var6++) {
               var5.method_10098(var4);
               if (!var0.method_8477(var5)) {
                  break;
               }

               class_2680 var7 = var0.method_8320(var5);
               if (isOpaqueBlocker(var0, var5, var7)) {
                  break;
               }

               if (hasDirectOpenSky(var0, var5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasDirectOpenSky(class_3218 var0, class_2338 var1) {
      if (!var0.method_8311(var1) && var0.method_8314(class_1944.field_9284, var1) < 12) {
         return false;
      }

      int var2 = Math.min(var0.method_31600() - 1, var1.method_10264() + 32);
      class_2339 var3 = var1.method_25503();

      for (int var4 = var1.method_10264(); var4 <= var2; var4++) {
         var3.method_33098(var4);
         class_2680 var5 = var0.method_8320(var3);
         if (isOpaqueBlocker(var0, var3, var5)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isOpaqueBlocker(class_3218 var0, class_2338 var1, class_2680 var2) {
      return var2 != null && !var2.method_26215() && var2.method_26225() && var2.method_26193(var0, var1) >= 15;
   }

   public static boolean isBedAutoClaimSuppressed(BoryaBed var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = BED_SUPPRESS_UNTIL.get(var0);
      return var3 != null && var1 < var3;
   }

   public static boolean isAnyBedAutoClaimSuppressed(class_3218 var0) {
      if (var0 == null) {
         return false;
      }

      Long var1 = LEVEL_BED_SUPPRESS_UNTIL.get(var0.method_27983().method_29177().toString());
      return var1 != null && var0.method_8510() < var1;
   }

   public static void clearBedAutoClaimSuppression(BoryaBed var0, class_3218 var1) {
      if (var0 != null) {
         BED_SUPPRESS_UNTIL.remove(var0);
      }

      if (var1 != null) {
         LEVEL_BED_SUPPRESS_UNTIL.remove(var1.method_27983().method_29177().toString());
      }
   }

   public static void onPlayerBrokeBlock(class_1937 var0, class_1657 var1, class_2338 var2, class_2680 var3) {
      if (var0 instanceof class_3218 var4 && var3 != null && var3.method_26204() instanceof class_2244) {
         long var5 = var4.method_8510();

         for (BoryaEntity var8 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var8 != null && var8.method_5805() && var8.method_37908() == var4 && var8.кровать() != null) {
               BoryaBed var9 = var8.кровать();
               class_2338 var10 = var9.где();
               if (var10 != null && var10.method_10262(var2) <= 4.5) {
                  BED_SUPPRESS_UNTIL.put(var9, var5 + 24000L);
                  LEVEL_BED_SUPPRESS_UNTIL.put(var4.method_27983().method_29177().toString(), var5 + 24000L);

                  try {
                     var9.нетНаМесте(var8);
                  } catch (Throwable var12) {
                  }
               }
            }
         }
      }
   }

   public static void hopOffCampfire(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && !var0.method_5765()) {
         class_2338 var2 = var0.method_24515();
         class_2680 var3 = var1.method_8320(var2);
         class_2680 var4 = var1.method_8320(var2.method_10074());
         if (var3.method_26204() instanceof class_3922 || var4.method_26204() instanceof class_3922) {
            class_2338 var5 = findSafeAdjacentGround(var1, var2, 3);
            if (var5 != null) {
               class_243 var6 = class_243.method_24953(var5).method_1020(var0.method_19538());
               double var7 = Math.hypot(var6.field_1352, var6.field_1350);
               if (var7 > 0.05) {
                  var0.method_18800(var6.field_1352 / var7 * 0.34, 0.32, var6.field_1350 / var7 * 0.34);
                  var0.field_6037 = true;
               }

               var0.method_5942().method_6337(var5.method_10263() + 0.5, var5.method_10264(), var5.method_10260() + 0.5, 1.2);
            }
         }
      }
   }

   public static void tickFastMovementFixes(BoryaEntity var0, class_3218 var1) {
      if (var0 != null
         && var1 != null
         && var0.method_5805()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.method_6113()
         && !var0.method_5765()
         && !var0.method_6128()) {
         long var2 = var1.method_8510();
         UUID var4 = var0.method_5667();
         class_2338 var5 = var0.method_24515();
         class_2680 var6 = var1.method_8320(var5);
         class_2680 var7 = var1.method_8320(var5.method_10074());
         if (!isLitCampfire(var6) && !isLitCampfire(var7)) {
            if (var0.method_24828() && var2 >= NEXT_CAMPFIRE_LEAP_TICK.getOrDefault(var4, 0L)) {
               class_243 var8 = var0.method_18798();
               double var9 = var8.field_1352;
               double var11 = var8.field_1350;
               double var13 = var9 * var9 + var11 * var11;
               if (var13 < 0.002) {
                  var9 = var0.method_23317() - var0.field_6014;
                  var11 = var0.method_23321() - var0.field_5969;
                  var13 = var9 * var9 + var11 * var11;
               }

               if (var13 < 0.002 && !BoryaFollowHelper.isStayMode(var0) && !var0.method_6113()) {
                  class_3222 var15 = BoryaFollowHelper.isFollowingPlayer(var0) ? findClosestOwnerOrPlayer(var1, var0, 24.0) : null;
                  if (var15 != null && var15.method_5858(var0) > 2.25) {
                     var9 = var15.method_23317() - var0.method_23317();
                     var11 = var15.method_23321() - var0.method_23321();
                     var13 = var9 * var9 + var11 * var11;
                  } else if (var0.method_5968() != null && var0.method_5968().method_5805()) {
                     var9 = var0.method_5968().method_23317() - var0.method_23317();
                     var11 = var0.method_5968().method_23321() - var0.method_23321();
                     var13 = var9 * var9 + var11 * var11;
                  } else if (AddonBoryaState.hasAnyOrder(var0) || var0.method_5942().method_23966() || var0.вПутиДомой()) {
                     class_243 var16 = var0.method_5720();
                     var9 = var16.field_1352;
                     var11 = var16.field_1350;
                     var13 = var9 * var9 + var11 * var11;
                  }
               }

               if (var13 >= 0.002) {
                  double var51 = Math.sqrt(var13);
                  double var17 = var9 / var51;
                  double var19 = var11 / var51;
                  double var21 = -1.0;

                  for (double var26 : new double[]{0.8, 1.2, 1.55}) {
                     int var28 = class_3532.method_15357(var0.method_23317() + var17 * var26);
                     int var29 = class_3532.method_15357(var0.method_23318() + 0.1);
                     int var30 = class_3532.method_15357(var0.method_23321() + var19 * var26);
                     SCRATCH_POS.method_10103(var28, var29, var30);
                     SCRATCH_POS_2.method_10103(var28, var29 - 1, var30);
                     if (isLitCampfire(var1.method_8320(SCRATCH_POS)) || isLitCampfire(var1.method_8320(SCRATCH_POS_2))) {
                        var21 = var26;
                        break;
                     }
                  }

                  if (var21 > 0.0) {
                     class_2338 var53 = null;

                     for (double var27 : new double[]{1.15, 1.65, 2.2}) {
                        double var61 = var21 + var27;
                        int var31 = class_3532.method_15357(var0.method_23317() + var17 * var61);
                        int var32 = class_3532.method_15357(var0.method_23318());
                        int var33 = class_3532.method_15357(var0.method_23321() + var19 * var61);
                        class_2338 var34 = new class_2338(var31, var32, var33);
                        class_2680 var35 = var1.method_8320(var34);
                        class_2680 var36 = var1.method_8320(var34.method_10084());
                        class_2680 var37 = var1.method_8320(var34.method_10074());
                        if (!isLitCampfire(var35)
                           && !isLitCampfire(var37)
                           && var1.method_8316(var34).method_15769()
                           && var35.method_26220(var1, var34).method_1110()
                           && var36.method_26220(var1, var34.method_10084()).method_1110()
                           && !var37.method_26220(var1, var34.method_10074()).method_1110()
                           && !var37.method_27852(class_2246.field_10092)) {
                           var53 = var34;
                           break;
                        }
                     }

                     if (var53 != null) {
                        double var56 = var53.method_10263() + 0.5 - var0.method_23317();
                        double var59 = var53.method_10260() + 0.5 - var0.method_23321();
                        double var60 = Math.max(0.5, Math.hypot(var56, var59));
                        double var62 = Math.min(0.54, Math.max(0.42, var60 * 0.21));

                        try {
                           var0.stop();
                        } catch (Throwable var38) {
                        }

                        var0.method_5942().method_6340();
                        var0.method_6100(true);
                        var0.method_5993().method_6233();
                        var0.method_24830(false);
                        var0.field_6007 = true;
                        var0.method_18800(var56 / var60 * var62, 0.48, var59 / var60 * var62);
                        var0.field_6037 = true;
                        NEXT_CAMPFIRE_LEAP_TICK.put(var4, var2 + 14L);
                        return;
                     }

                     class_2338 var55 = findSafeAdjacentGround(var1, var5, 2);
                     if (var55 != null) {
                        var0.method_5942().method_6337(var55.method_10263() + 0.5, var55.method_10264(), var55.method_10260() + 0.5, 1.15);
                        NEXT_CAMPFIRE_LEAP_TICK.put(var4, var2 + 16L);
                        return;
                     }
                  }
               }
            }

            boolean var39 = var6.method_26204() instanceof class_2244 || var7.method_26204() instanceof class_2244;
            if (var39
               && var0.method_24828()
               && var0.method_5968() == null
               && !var0.method_6115()
               && !BoryaFollowHelper.isStayMode(var0)
               && var2 >= NEXT_BED_BOUNCE_TICK.getOrDefault(var4, 0L)) {
               class_3222 var40 = findClosestOwnerOrPlayer(var1, var0, 8.0);
               boolean var10 = var40 != null
                  && (
                     var40.method_18798().field_1351 > 0.12
                        || var1.method_8320(var40.method_24515()).method_26204() instanceof class_2244
                        || var1.method_8320(var40.method_24515().method_10074()).method_26204() instanceof class_2244
                  );
               int var45 = BED_BOUNCE_STREAK.getOrDefault(var4, 0);
               if (var10 || var40 != null && var45 < 3) {
                  var0.method_6100(true);
                  var0.method_5993().method_6233();
                  var0.method_18800(var0.method_18798().field_1352 * 0.5, 0.48, var0.method_18798().field_1350 * 0.5);
                  var0.field_6037 = true;
                  var1.method_43128(
                     null, var0.method_23317(), var0.method_23318(), var0.method_23321(), class_3417.field_15181, class_3419.field_15254, 0.65F, 1.25F
                  );
                  var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23320() + 0.2, var0.method_23321(), 2, 0.2, 0.15, 0.2, 0.02);
                  int var12 = var45 + 1;
                  if (var12 >= 3 && !var10) {
                     BED_BOUNCE_STREAK.put(var4, 0);
                     NEXT_BED_BOUNCE_TICK.put(var4, var2 + 220L);
                  } else {
                     BED_BOUNCE_STREAK.put(var4, var12);
                     NEXT_BED_BOUNCE_TICK.put(var4, var2 + 18L);
                  }
               }
            } else if (!var39 && BED_BOUNCE_STREAK.containsKey(var4)) {
               BED_BOUNCE_STREAK.remove(var4);
            }

            tickAntiHopInPlace(var0, var1, var4, var2, var5, var6, var7, var39);
            if (var0.field_6012 % 6 == 0 && var0.field_6008 <= 0) {
               for (class_1621 var43 : var1.method_8390(
                  class_1621.class,
                  var0.method_5829().method_1014(0.32),
                  var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481() && (var0x instanceof class_1589 || !var0x.method_7157())
               )) {
                  if (var43.method_5829().method_1014(0.24).method_994(var0.method_5829()) && var43.method_6057(var0)) {
                     float var46 = var43 instanceof class_1589 ? var43.method_7152() + 2 : Math.max(1, var43.method_7152());
                     if (var0.method_5643(var1.method_48963().method_48812(var43), var46)) {
                        var1.method_43128(
                           null,
                           var0.method_23317(),
                           var0.method_23318(),
                           var0.method_23321(),
                           var43 instanceof class_1589 ? class_3417.field_14949 : class_3417.field_14863,
                           class_3419.field_15251,
                           0.85F,
                           1.0F
                        );
                        double var48 = var0.method_23317() - var43.method_23317();
                        double var14 = var0.method_23321() - var43.method_23321();
                        double var52 = Math.max(0.1, Math.hypot(var48, var14));
                        var0.method_5762(var48 / var52 * 0.28, 0.16, var14 / var52 * 0.28);
                     }
                     break;
                  }
               }
            }

            int var42 = class_1937.field_25180.equals(var1.method_27983()) ? 10 : 40;
            if (var0.field_6012 % var42 == 0) {
               for (class_5419 var47 : var1.method_8390(
                  class_5419.class, var0.method_5829().method_1009(14.0, 6.0, 14.0), var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481()
               )) {
                  if (var47.method_6057(var0)) {
                     class_4095 var49 = var47.method_18868();
                     Optional var50 = var49.method_18904(class_4140.field_22355);
                     if (var50.isEmpty() || !((class_1309)var50.get()).method_5805()) {
                        var49.method_18878(class_4140.field_22355, var0);
                        var49.method_24525(class_4140.field_22333, var0.method_5667(), 600L);
                        var47.method_5980(var0);
                     }
                  }
               }
            }
         } else {
            hopOffCampfire(var0, var1);
         }
      }
   }

   private static class_3222 findClosestOwnerOrPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         double var4 = var2 * var2;
         class_3222 var6 = null;

         for (class_3222 var8 : var0.method_18456()) {
            if (var8 != null && !var8.method_7325() && var8.method_5805() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.method_5858(var1);
               if (var9 <= var4) {
                  var4 = var9;
                  var6 = var8;
               }
            }
         }

         return var6;
      } else {
         return null;
      }
   }

   private static void tickAntiHopInPlace(
      BoryaEntity var0, class_3218 var1, UUID var2, long var3, class_2338 var5, class_2680 var6, class_2680 var7, boolean var8
   ) {
      Long var9 = ANTI_HOP_SUPPRESS_UNTIL.get(var2);
      if (var9 != null) {
         if (var3 < var9) {
            var0.method_6100(false);
            class_243 var23 = var0.method_18798();
            if (!var0.method_24828() && var23.field_1351 > 0.16 && var23.field_1352 * var23.field_1352 + var23.field_1350 * var23.field_1350 < 0.015) {
               var0.method_18800(var23.field_1352, 0.0, var23.field_1350);
               var0.field_6037 = true;
            }

            return;
         }

         ANTI_HOP_SUPPRESS_UNTIL.remove(var2);
      }

      if (!var8
         && !var0.method_5799()
         && !var0.method_5771()
         && var0.method_5968() == null
         && !var0.method_6101()
         && !BoryaCaveEscapeHelper.isAnyClimbable(var6)
         && !BoryaCaveEscapeHelper.isAnyClimbable(var1.method_8320(var5.method_10084()))
         && var3 >= NEXT_CAMPFIRE_LEAP_TICK.getOrDefault(var2, 0L)) {
         BoryaBugfixes281Helper.HopWatch var10 = HOP_WATCH.computeIfAbsent(var2, var0x -> new BoryaBugfixes281Helper.HopWatch());
         boolean var11 = var0.method_24828();
         class_243 var12 = var0.method_18798();
         if (var10.wasOnGround && !var11 && var12.field_1351 > 0.22) {
            double var13 = (var0.method_23317() - var10.originX) * (var0.method_23317() - var10.originX)
               + (var0.method_23321() - var10.originZ) * (var0.method_23321() - var10.originZ);
            if (var10.hopsInPlace != 0 && var3 - var10.windowStartTick <= 75L && !(var13 > 0.45)) {
               var10.hopsInPlace++;
               if (var10.hopsInPlace >= 3) {
                  var10.hopsInPlace = 0;
                  ANTI_HOP_SUPPRESS_UNTIL.put(var2, var3 + 16L);
                  var0.method_6100(false);

                  try {
                     var0.stop();
                  } catch (Throwable var22) {
                  }

                  var0.method_5942().method_6340();
                  class_2338 var15 = findSafeAdjacentGround(var1, var5, 2);
                  if (var15 != null) {
                     double var16 = var15.method_10263() + 0.5 - var0.method_23317();
                     double var18 = var15.method_10260() + 0.5 - var0.method_23321();
                     double var20 = Math.max(0.25, Math.hypot(var16, var18));
                     var0.method_18800(var16 / var20 * 0.24, Math.min(0.05, var12.field_1351), var18 / var20 * 0.24);
                     var0.method_5942().method_6337(var15.method_10263() + 0.5, var15.method_10264(), var15.method_10260() + 0.5, 1.12);
                  } else {
                     var0.method_18800(var12.field_1352, Math.min(0.0, var12.field_1351), var12.field_1350);
                  }

                  var0.field_6037 = true;
               }
            } else {
               var10.originX = var0.method_23317();
               var10.originZ = var0.method_23321();
               var10.windowStartTick = var3;
               var10.hopsInPlace = 1;
            }
         }

         var10.wasOnGround = var11;
      } else {
         HOP_WATCH.remove(var2);
      }
   }

   private static boolean isLitCampfire(class_2680 var0) {
      return var0 != null && var0.method_26204() instanceof class_3922
         ? !var0.method_28498(class_3922.field_17352) || Boolean.TRUE.equals(var0.method_11654(class_3922.field_17352))
         : false;
   }

   public static void tickServer(MinecraftServer var0) {
      if (var0 != null) {
         long var1 = var0.method_3780();
         if (var1 % 20L == 0L) {
            for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var4 != null
                  && var4.method_5805()
                  && !var4.method_31481()
                  && !var4.погиб()
                  && !var4.вОбмороке()
                  && !var4.method_6113()
                  && var4.method_37908() instanceof class_3218 var5) {
                  long var8 = var5.method_8510();
                  tickSpecialFoodsIfHungry(var4, var5, var8);
                  tickNearbyCakeBlockEat(var4, var5, var8);
                  tickAntiFreezeWatchdog(var4, var5, var8);
                  tickPromptOreAndMobCallouts(var4, var5, var8);
                  tickSoloIdleActivity(var4, var5, var8);
               }
            }
         }
      }
   }

   private static void tickSpecialFoodsIfHungry(BoryaEntity var0, class_3218 var1, long var2) {
      if (!var0.method_6115() && var0.method_5968() == null) {
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_SPECIAL_EAT_TICK.getOrDefault(var4, 0L)) {
            double var5;
            try {
               var5 = var0.meters().value("сытость");
            } catch (Throwable var15) {
               return;
            }

            boolean var7 = var0.method_6032() < var0.method_6063() * 0.62F;
            boolean var8 = var5 < 5.0;
            boolean var9 = var5 < 3.0;
            if (var8 || var7) {
               class_1263 var10 = var0.bag();
               if (var10 != null) {
                  boolean var11 = false;

                  for (int var12 = 0; var12 < var10.method_5439(); var12++) {
                     class_1799 var13 = var10.method_5438(var12);
                     if (!var13.method_7960()
                        && !var13.method_31574(class_1802.field_8463)
                        && !var13.method_31574(class_1802.field_8367)
                        && !var13.method_31574(class_1802.field_8766)
                        && !var13.method_31574(class_1802.field_17534)
                        && BoryaCookingHelper.isReadyToEatFood(var13)) {
                        var11 = true;
                        break;
                     }
                  }

                  int var16 = -1;

                  for (int var17 = 0; var17 < var10.method_5439(); var17++) {
                     class_1799 var14 = var10.method_5438(var17);
                     if (!var14.method_7960()) {
                        if (var14.method_31574(class_1802.field_17534) && (var8 || var7)) {
                           var16 = var17;
                           break;
                        }

                        if (var14.method_31574(class_1802.field_8766) && (var8 || var7)) {
                           var16 = var17;
                           break;
                        }

                        if ((var14.method_31574(class_1802.field_8463) || var14.method_31574(class_1802.field_8367)) && (var7 || var9 && !var11) && var16 < 0) {
                           var16 = var17;
                        }
                     }
                  }

                  if (var16 >= 0 && !CoreBugFixHooks.isAnimatedEating(var0) && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
                     NEXT_SPECIAL_EAT_TICK.put(var4, var2 + 180L);
                     CoreBugFixHooks.startAnimatedEat(var0, var1, var16, false, null, null);
                  }
               }
            }
         }
      }
   }

   private static void tickNearbyCakeBlockEat(BoryaEntity var0, class_3218 var1, long var2) {
      if (!var0.method_6115()
         && var0.method_5968() == null
         && !var0.method_5765()
         && !CoreBugFixHooks.isAnimatedEating(var0)
         && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_CAKE_BITE_TICK.getOrDefault(var4, 0L)) {
            double var5;
            try {
               var5 = var0.meters() != null ? var0.meters().value("сытость") : 10.0;
            } catch (Throwable var21) {
               return;
            }

            boolean var7 = var0.method_6032() < var0.method_6063() * 0.72F;
            if (!(var5 >= 7.2) || var7) {
               class_2338 var8 = var0.method_24515();
               class_2338 var9 = CACHED_CAKE_POS.get(var4);
               if (var9 != null && (var9.method_10262(var8) > 100.0 || !(var1.method_8320(var9).method_26204() instanceof class_2272))) {
                  CACHED_CAKE_POS.remove(var4);
                  var9 = null;
               }

               if (var9 == null) {
                  if (var2 < NEXT_CAKE_SCAN_TICK.getOrDefault(var4, 0L)) {
                     return;
                  }

                  NEXT_CAKE_SCAN_TICK.put(var4, var2 + 80L);
                  double var10 = Double.MAX_VALUE;
                  int var12 = var8.method_10263();
                  int var13 = var8.method_10264();
                  int var14 = var8.method_10260();

                  for (int var15 = -6; var15 <= 6; var15++) {
                     for (int var16 = -6; var16 <= 6; var16++) {
                        for (int var17 = -2; var17 <= 2; var17++) {
                           SCRATCH_POS.method_10103(var12 + var15, var13 + var17, var14 + var16);
                           if (var1.method_8320(SCRATCH_POS).method_26204() instanceof class_2272) {
                              double var18 = var15 * var15 + var17 * var17 + var16 * var16;
                              if (var18 < var10) {
                                 var10 = var18;
                                 var9 = SCRATCH_POS.method_10062();
                              }
                           }
                        }
                     }
                  }

                  if (var9 != null) {
                     CACHED_CAKE_POS.put(var4, var9);
                  }
               }

               if (var9 != null) {
                  class_243 var22 = class_243.method_24953(var9);
                  if (var0.method_19538().method_1025(var22) > 7.5) {
                     if (!BoryaFollowHelper.isStayMode(var0)) {
                        var0.method_5942().method_6337(var22.field_1352, var9.method_10264(), var22.field_1350, 1.05);
                     }
                  } else {
                     class_2680 var11 = var1.method_8320(var9);
                     if (var11.method_26204() instanceof class_2272) {
                        PortalAndDimensionHelper.facePointSmoothly(var0, var22);
                        var0.method_6104(class_1268.field_5808);
                        int var23 = var11.method_28498(class_2272.field_10739) ? (Integer)var11.method_11654(class_2272.field_10739) : 0;
                        if (var23 < 6) {
                           var1.method_8652(var9, (class_2680)var11.method_11657(class_2272.field_10739, var23 + 1), 3);
                        } else {
                           var1.method_8650(var9, false);
                        }

                        if (var0.meters() != null) {
                           Meter var24 = var0.meters().get("сытость");
                           if (var24 != null) {
                              var24.add(2.2);
                           }
                        }

                        try {
                           var0.усталость().поел(var0);
                        } catch (Throwable var20) {
                        }

                        if (var0.method_6032() < var0.method_6063()) {
                           var0.method_6025(2.0F);
                        }

                        var1.method_43128(
                           null, var22.field_1352, var22.field_1351, var22.field_1350, class_3417.field_20614, class_3419.field_15254, 0.8F, 1.05F
                        );
                        var1.method_14199(
                           new class_2392(class_2398.field_11218, new class_1799(class_1802.field_17534)),
                           var22.field_1352,
                           var22.field_1351 + 0.35,
                           var22.field_1350,
                           10,
                           0.22,
                           0.15,
                           0.22,
                           0.05
                        );
                        NEXT_CAKE_BITE_TICK.put(var4, var2 + 50L);
                        if (!var0.bubble().говорит() && (var23 == 0 || var23 == 6)) {
                           AddonSpeech.speakExact(
                              var0, var23 == 6 ? "Ммм, доел тортик до последней крошки!" : "Ммм, какой вкусный тортик!", "радость", 9, "CELEBRATE_HOP", var22
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickAntiFreezeWatchdog(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      boolean var5 = BoryaPetHelper.isAnyPetSessionActive(var0) || BoryaFriendAnimHelper.isActive(var0);
      if (var0.method_5987() && !var5) {
         var0.method_5977(false);
      }

      if (!var5
         && !var0.method_5765()
         && !var0.method_6128()
         && var0.method_5968() == null
         && !BoryaFollowHelper.isStayMode(var0)
         && !CoreBugFixHooks.isAnimatedEating(var0)
         && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         boolean var6 = BoryaFollowHelper.isFollowingPlayer(var0);
         if (!var6) {
            FOLLOW_STUCK_CHECKS.remove(var4);
            FOLLOW_LAST_POS.put(var4, var0.method_19538());
         } else {
            class_3222 var7 = findClosestOwnerOrPlayer(var1, var0, 96.0);
            if (var7 != null && !var7.method_7325()) {
               double var8 = var0.method_5858(var7);
               if (var8 <= 25.0) {
                  FOLLOW_STUCK_CHECKS.remove(var4);
                  FOLLOW_LAST_POS.put(var4, var0.method_19538());
               } else {
                  class_243 var10 = var0.method_19538();
                  class_243 var11 = FOLLOW_LAST_POS.put(var4, var10);
                  if (var11 != null && var11.method_1025(var10) < 0.04) {
                     int var12 = FOLLOW_STUCK_CHECKS.getOrDefault(var4, 0) + 1;
                     FOLLOW_STUCK_CHECKS.put(var4, var12);
                     if (var12 >= 5) {
                        FOLLOW_STUCK_CHECKS.put(var4, 0);
                        var0.method_5660(false);
                        var0.method_5977(false);

                        try {
                           var0.stop();
                        } catch (Throwable var14) {
                        }

                        var0.method_5942().method_6340();
                        if (var8 > 784.0 && !CoreBugFixHooks.isAutoTeleportDisabled(var0, var7)) {
                           class_2338 var13 = findSafeAdjacentGround(var1, var7.method_24515(), 3);
                           if (var13 != null) {
                              var0.method_5859(var13.method_10263() + 0.5, var13.method_10264(), var13.method_10260() + 0.5);
                              var0.method_18799(class_243.field_1353);
                              var0.field_6017 = 0.0F;
                              CoreBugFixHooks.onBoryaTeleportedCleanup(var0, var1);
                              return;
                           }
                        }

                        class_2338 var15 = findSafeWaypoint(var1, var7.method_24515());
                        if (var15 != null) {
                           var0.method_5942().method_6337(var15.method_10263() + 0.5, var15.method_10264(), var15.method_10260() + 0.5, 1.25);
                        } else {
                           var0.method_5942().method_6335(var7, 1.25);
                        }
                     }
                  } else {
                     FOLLOW_STUCK_CHECKS.put(var4, 0);
                  }
               }
            } else {
               FOLLOW_STUCK_CHECKS.remove(var4);
            }
         }
      } else {
         FOLLOW_STUCK_CHECKS.remove(var4);
         FOLLOW_LAST_POS.put(var4, var0.method_19538());
      }
   }

   private static void tickPromptOreAndMobCallouts(BoryaEntity var0, class_3218 var1, long var2) {
      if (!var0.bubble().говорит() && !var0.неДоРазговоров() && !var0.method_5765()) {
         UUID var4 = var0.method_5667();
         class_3222 var5 = findClosestOwnerOrPlayer(var1, var0, 24.0);
         if (var5 != null) {
            if (var2 >= NEXT_MOB_CALLOUT_TICK.getOrDefault(var4, 0L)) {
               class_1308 var6 = null;
               double var7 = 144.0;

               for (class_1308 var10 : var1.method_8390(
                  class_1308.class,
                  var0.method_5829().method_1009(12.0, 4.0, 12.0),
                  var1x -> var1x != null && var1x.method_5805() && var1x instanceof class_1569 && !CoreBugFixHooks.isProtectedNonHostileMob(var0, var1x)
               )) {
                  double var11 = var0.method_5858(var10);
                  if (var11 < var7 && var0.method_6057(var10)) {
                     var7 = var11;
                     var6 = var10;
                  }
               }

               if (var6 != null && !var6.method_5667().equals(LAST_ANNOUNCED_MOB_ID.get(var4))) {
                  LAST_ANNOUNCED_MOB_ID.put(var4, var6.method_5667());
                  NEXT_MOB_CALLOUT_TICK.put(var4, var2 + 240L);
                  String var22 = var6.method_5476() != null ? var6.method_5476().getString() : "моб";
                  AddonSpeech.speakExact(var0, "Осторожно, рядом " + var22 + "!", "испуг", 5, null, var6.method_33571());
                  return;
               }
            }

            if (var0.method_5968() == null && var2 >= NEXT_ORE_CALLOUT_TICK.getOrDefault(var4, 0L) && var2 >= NEXT_ORE_SCAN_TICK.getOrDefault(var4, 0L)) {
               class_2338 var19 = var0.method_24515();
               class_2338 var20 = LAST_EMPTY_ORE_SCAN_POS.get(var4);
               if (var20 != null && var20.method_10262(var19) < 9.0) {
                  return;
               }

               NEXT_ORE_SCAN_TICK.put(var4, var2 + 60L);
               class_2338 var8 = null;
               String var21 = null;
               int var23 = -1;
               int var24 = var19.method_10263();
               int var12 = var19.method_10264();
               int var13 = var19.method_10260();

               for (int var14 = -6; var14 <= 6; var14++) {
                  for (int var15 = -6; var15 <= 6; var15++) {
                     for (int var16 = -3; var16 <= 3; var16++) {
                        SCRATCH_POS.method_10103(var24 + var14, var12 + var16, var13 + var15);
                        class_2248 var17 = var1.method_8320(SCRATCH_POS).method_26204();
                        int var18 = orePriority(var17);
                        if (var18 > var23
                           && isOreExposed(var1, SCRATCH_POS)
                           && SCRATCH_POS.method_10063() != LAST_ANNOUNCED_ORE_POS.getOrDefault(var4, Long.MIN_VALUE)) {
                           var23 = var18;
                           var8 = SCRATCH_POS.method_10062();
                           var21 = oreRuName(var17);
                        }
                     }
                  }
               }

               if (var8 != null && var21 != null) {
                  LAST_EMPTY_ORE_SCAN_POS.remove(var4);
                  LAST_ANNOUNCED_ORE_POS.put(var4, var8.method_10063());
                  NEXT_ORE_CALLOUT_TICK.put(var4, var2 + 500L);
                  class_243 var25 = class_243.method_24953(var8);
                  PortalAndDimensionHelper.facePointSmoothly(var0, var25);
                  AddonSpeech.speakExact(var0, "О, смотри — вижу " + var21 + "!", "удивление", 6, null, var25);
               } else {
                  LAST_EMPTY_ORE_SCAN_POS.put(var4, var19);
               }
            }
         }
      }
   }

   private static int orePriority(class_2248 var0) {
      if (var0 == class_2246.field_22109) {
         return 10;
      } else if (var0 == class_2246.field_10442 || var0 == class_2246.field_29029) {
         return 9;
      } else if (var0 == class_2246.field_10013 || var0 == class_2246.field_29220) {
         return 8;
      } else if (var0 == class_2246.field_10571 || var0 == class_2246.field_29026 || var0 == class_2246.field_23077) {
         return 6;
      } else if (var0 == class_2246.field_10212 || var0 == class_2246.field_29027) {
         return 5;
      } else if (var0 == class_2246.field_10090 || var0 == class_2246.field_29028) {
         return 4;
      } else if (var0 == class_2246.field_10080 || var0 == class_2246.field_29030) {
         return 3;
      } else if (var0 == class_2246.field_10418 || var0 == class_2246.field_29219) {
         return 2;
      } else {
         return var0 != class_2246.field_27120 && var0 != class_2246.field_29221 && var0 != class_2246.field_10213 ? -1 : 1;
      }
   }

   private static String oreRuName(class_2248 var0) {
      if (var0 == class_2246.field_22109) {
         return "древние обломки";
      } else if (var0 == class_2246.field_10442 || var0 == class_2246.field_29029) {
         return "алмазы";
      } else if (var0 == class_2246.field_10013 || var0 == class_2246.field_29220) {
         return "изумруды";
      } else if (var0 == class_2246.field_10571 || var0 == class_2246.field_29026 || var0 == class_2246.field_23077) {
         return "золото";
      } else if (var0 == class_2246.field_10212 || var0 == class_2246.field_29027) {
         return "железо";
      } else if (var0 == class_2246.field_10090 || var0 == class_2246.field_29028) {
         return "лазурит";
      } else if (var0 == class_2246.field_10080 || var0 == class_2246.field_29030) {
         return "редстоун";
      } else if (var0 == class_2246.field_10418 || var0 == class_2246.field_29219) {
         return "уголь";
      } else {
         return var0 == class_2246.field_10213 ? "кварц" : "медь";
      }
   }

   private static boolean isOreExposed(class_3218 var0, class_2338 var1) {
      int var2 = var1.method_10263();
      int var3 = var1.method_10264();
      int var4 = var1.method_10260();

      for (class_2350 var8 : class_2350.values()) {
         SCRATCH_POS_2.method_10103(var2 + var8.method_10148(), var3 + var8.method_10164(), var4 + var8.method_10165());
         if (var0.method_8320(SCRATCH_POS_2).method_26220(var0, SCRATCH_POS_2).method_1110()) {
            return true;
         }
      }

      return false;
   }

   private static void tickSoloIdleActivity(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      if (class_1937.field_25179.equals(var1.method_27983())
         && !var0.method_5765()
         && var0.method_5968() == null
         && !var0.ordered()
         && !DragonFightHelper.isControllingBorya(var0)
         && !DragonFightHelper.isManualFocusActive(var0)
         && !BoryaFollowHelper.isStayMode(var0)
         && !BoryaFollowHelper.isFollowingPlayer(var0)
         && !AddonBoryaState.hasAnyOrder(var0)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var0)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
         && !BoryaCookingHelper.isCookingActive(var0)
         && !BoryaSmartChestHelper.isActive(var0)
         && !ElytraFlightHelper.isFlying(var0)) {
         for (class_3222 var6 : var1.method_18456()) {
            if (!var6.method_7325() && var6.method_5858(var0) <= 324.0) {
               IDLE_WATCH.remove(var4);
               return;
            }
         }

         BoryaBugfixes281Helper.IdleWatch var18 = IDLE_WATCH.computeIfAbsent(var4, var1x -> {
            BoryaBugfixes281Helper.IdleWatch var2x = new BoryaBugfixes281Helper.IdleWatch();
            var2x.lastX = var0.method_23317();
            var2x.lastY = var0.method_23318();
            var2x.lastZ = var0.method_23321();
            return var2x;
         });
         double var19 = (var0.method_23317() - var18.lastX) * (var0.method_23317() - var18.lastX)
            + (var0.method_23321() - var18.lastZ) * (var0.method_23321() - var18.lastZ);
         var18.lastX = var0.method_23317();
         var18.lastY = var0.method_23318();
         var18.lastZ = var0.method_23321();
         if (!(var19 > 0.25) && var0.method_5942().method_6357()) {
            var18.stillChecks++;
            if (var18.stillChecks >= 8 && var2 >= var18.nextMoveTick) {
               var18.stillChecks = 0;
               var18.nextMoveTick = var2 + 120L;
               HomeMemory.Дом var8 = var0.дом() != null ? var0.дом().дом() : null;
               if (var8 != null && class_1937.field_25179.equals(var1.method_27983())) {
                  double var9 = var8.x() - var0.method_23317();
                  double var11 = var8.z() - var0.method_23321();
                  double var13 = Math.hypot(var9, var11);
                  if (var13 > 12.0 && var13 < 240.0) {
                     double var15 = Math.min(12.0, var13);
                     class_2338 var17 = findSafeWaypoint(
                        var1,
                        class_2338.method_49637(var0.method_23317() + var9 / var13 * var15, var0.method_23318(), var0.method_23321() + var11 / var13 * var15)
                     );
                     if (var17 != null) {
                        var0.method_5942().method_6337(var17.method_10263() + 0.5, var17.method_10264(), var17.method_10260() + 0.5, 1.05);
                        return;
                     }
                  }
               }

               class_2338 var20 = var0.method_24515();

               for (int var10 = 0; var10 < 8; var10++) {
                  double var21 = RNG.nextDouble() * Math.PI * 2.0;
                  double var22 = 4.0 + RNG.nextDouble() * 4.5;
                  class_2338 var23 = findSafeWaypoint(
                     var1, var20.method_10069((int)Math.round(Math.cos(var21) * var22), 0, (int)Math.round(Math.sin(var21) * var22))
                  );
                  if (var23 != null) {
                     var0.method_5942().method_6337(var23.method_10263() + 0.5, var23.method_10264(), var23.method_10260() + 0.5, 0.95);
                     return;
                  }
               }
            }
         } else {
            var18.stillChecks = 0;
         }
      } else {
         IDLE_WATCH.remove(var4);
      }
   }

   public static class_2338 findSafeWaypoint(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         for (int var2 = 0; var2 <= 5; var2++) {
            for (int var6 : var2 == 0 ? new int[]{0} : new int[]{1, -1}) {
               class_2338 var7 = var1.method_10069(0, var2 * var6, 0);
               if (isStandableDry(var0, var7)) {
                  return var7;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static class_2338 findSafeAdjacentGround(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            if (var6 != 0 || var7 != 0) {
               for (int var8 = -1; var8 <= 1; var8++) {
                  class_2338 var9 = var1.method_10069(var6, var8, var7);
                  if (isStandableDry(var0, var9)) {
                     double var10 = var9.method_10262(var1);
                     if (var10 < var4) {
                        var4 = var10;
                        var3 = var9;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static boolean isStandableDry(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      } else {
         class_2680 var2 = var0.method_8320(var1.method_10074());
         if (var2.method_26215() || !var2.method_26227().method_15769() || var2.method_26220(var0, var1.method_10074()).method_1110()) {
            return false;
         } else if (!var2.method_27852(class_2246.field_10164)
            && !var2.method_27852(class_2246.field_10092)
            && !var2.method_27852(class_2246.field_10036)
            && !var2.method_27852(class_2246.field_22089)
            && !(var2.method_26204() instanceof class_3922)) {
            class_2680 var3 = var0.method_8320(var1);
            class_2680 var4 = var0.method_8320(var1.method_10084());
            return var3.method_26220(var0, var1).method_1110()
               && var3.method_26227().method_15769()
               && !var3.method_27852(class_2246.field_10164)
               && !var3.method_27852(class_2246.field_10036)
               && !var3.method_27852(class_2246.field_22089)
               && !(var3.method_26204() instanceof class_3922)
               && var4.method_26220(var0, var1.method_10084()).method_1110()
               && var4.method_26227().method_15769();
         } else {
            return false;
         }
      }
   }

   public static void preemptForImmediateOrder(BoryaEntity var0) {
      if (var0 != null && !var0.method_37908().field_9236) {
         try {
            AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
            if (var1 != null) {
               var1.pendingReactType = null;
               var1.pendingReactTarget = null;
            }
         } catch (Throwable var5) {
         }

         try {
            if (var0.tasks() != null) {
               Task var7 = var0.tasks().current();
               if (var7 != null) {
                  String var2 = var7.getClass().getSimpleName();
                  boolean var3 = "Fallen".equals(var2)
                     || "Faint".equals(var2)
                     || "Fight".equals(var2)
                     || "Foe".equals(var2)
                     || "Boom".equals(var2)
                     || "Fear".equals(var2)
                     || "Тушится".equals(var2);
                  if (!var3) {
                     var0.tasks().прервать(var0, "player_order");
                  }
               }
            }
         } catch (Throwable var6) {
         }

         try {
            if (!var0.method_5765()) {
               var0.stop();
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static final class HopWatch {
      boolean wasOnGround = true;
      double originX;
      double originZ;
      long windowStartTick;
      int hopsInPlace;
   }

   private static final class IdleWatch {
      double lastX;
      double lastY;
      double lastZ;
      int stillChecks;
      long nextMoveTick;
   }
}
