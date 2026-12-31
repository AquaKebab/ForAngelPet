package com.boryaaddon.ai;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.minecraft.class_11;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1304;
import net.minecraft.class_1313;
import net.minecraft.class_1588;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_1944;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_2399;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2533;
import net.minecraft.class_2541;
import net.minecraft.class_2555;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3489;
import net.minecraft.class_4050;
import net.minecraft.class_7923;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.server.MinecraftServer;

public final class BoryaCaveEscapeHelper {
   private static final long RESCUE_COOLDOWN_TICKS = 900L;
   private static final long CALL_RESCUE_COOLDOWN_TICKS = 1200L;
   private static final Map<UUID, BoryaCaveEscapeHelper.StuckTrack> STUCK_TRACK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> RESCUE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.CallRescue> PENDING_CALL_RESCUE = new ConcurrentHashMap<>();
   private static final Set<UUID> WAS_DOWNED = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, BoryaCaveEscapeHelper.DownedReviveState> DOWNED_REVIVE = new ConcurrentHashMap<>();
   private static final int AUTO_REVIVE_NORMAL_TICKS = 900;
   private static final int AUTO_REVIVE_TOTEM_TICKS = 100;
   private static final Map<UUID, Long> LAVA_HOP_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAVA_AIR_STUCK_TICKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> FIRE_STEP_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POWDER_SNOW_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POWDER_SNOW_SPEAK_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> POWDER_SNOW_TICKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NETHER_ROOF_RESCUE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> TORCH_CHEST_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LADDER_EXIT_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.ClimbGoal> ACTIVE_CLIMB_GOAL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SURFACE_CHECK_TICK = new ConcurrentHashMap<>();
   private static final Set<UUID> SCAFFOLD_DESCENDING = ConcurrentHashMap.newKeySet();
   private static final ThreadLocal<Boolean> IN_ROOF_REDIRECT = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, double[]> PIT_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PIT_ACTION_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> FENCE_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.TempFenceStep> TEMP_FENCE_STEP = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.PendingFenceRestore> PENDING_FENCE_RESTORE = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> BAMBOO_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> CLIMB_PROGRESS = new ConcurrentHashMap<>();

   private BoryaCaveEscapeHelper() {
   }

   public static void clearAll() {
      STUCK_TRACK.clear();
      RESCUE_COOLDOWN.clear();
      PENDING_CALL_RESCUE.clear();
      WAS_DOWNED.clear();
      DOWNED_REVIVE.clear();
      LAVA_HOP_COOLDOWN.clear();
      LAVA_AIR_STUCK_TICKS.clear();
      FIRE_STEP_COOLDOWN.clear();
      POWDER_SNOW_COOLDOWN.clear();
      POWDER_SNOW_SPEAK_COOLDOWN.clear();
      POWDER_SNOW_TICKS.clear();
      NETHER_ROOF_RESCUE_COOLDOWN.clear();
      TORCH_CHEST_COOLDOWN.clear();
      LADDER_EXIT_COOLDOWN.clear();
      ACTIVE_CLIMB_GOAL.clear();
      NEXT_SURFACE_CHECK_TICK.clear();
      SCAFFOLD_DESCENDING.clear();
      PIT_STUCK_STATE.clear();
      PIT_ACTION_COOLDOWN.clear();
      FENCE_STUCK_STATE.clear();
      TEMP_FENCE_STEP.clear();
      PENDING_FENCE_RESTORE.clear();
      CLIMB_PROGRESS.clear();
      BAMBOO_STUCK_STATE.clear();
   }

   private static boolean isAnyPlayerOnNetherRoofNear(class_3218 var0, double var1, double var3, double var5) {
      double var7 = var5 * var5;

      for (class_3222 var10 : var0.method_18456()) {
         if (var10 != null && var10.method_5805() && !var10.method_7325() && var10.method_23318() >= 123.5) {
            double var11 = var10.method_23317() - var1;
            double var13 = var10.method_23321() - var3;
            if (var11 * var11 + var13 * var13 <= var7) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean interceptNetherRoofTeleport(BoryaEntity var0, class_3218 var1, double var2, double var4, double var6) {
      if (var0 == null || var1 == null || Boolean.TRUE.equals(IN_ROOF_REDIRECT.get())) {
         return false;
      }

      if (!class_1937.field_25180.equals(var1.method_27983()) || var4 < 122.5) {
         return false;
      }

      if (isAnyPlayerOnNetherRoofNear(var1, var2, var6, 64.0)) {
         return false;
      }

      class_2338 var8 = findSafeSpotBelowNetherRoof(var0, var1, class_2338.method_49637(var2, 118.0, var6));
      if (var8 != null) {
         IN_ROOF_REDIRECT.set(Boolean.TRUE);

         try {
            if (var0.method_37908() != var1) {
               var0.method_48105(var1, var8.method_10263() + 0.5, var8.method_10264() + 0.05, var8.method_10260() + 0.5, Set.of(), var0.method_36454(), 0.0F);
            } else {
               var0.method_5859(var8.method_10263() + 0.5, var8.method_10264() + 0.05, var8.method_10260() + 0.5);
            }

            var0.method_18799(class_243.field_1353);
            var0.field_6017 = 0.0F;
         } finally {
            IN_ROOF_REDIRECT.set(Boolean.FALSE);
         }
      }

      return true;
   }

   private static void tickNetherRoofSafety(BoryaEntity var0, class_3218 var1, long var2) {
      if (class_1937.field_25180.equals(var1.method_27983()) && !(var0.method_23318() < 122.5)) {
         if (!isAnyPlayerOnNetherRoofNear(var1, var0.method_23317(), var0.method_23321(), 64.0)) {
            UUID var4 = var0.method_5667();
            if (var2 >= NETHER_ROOF_RESCUE_COOLDOWN.getOrDefault(var4, 0L)) {
               NETHER_ROOF_RESCUE_COOLDOWN.put(var4, var2 + 20L);
               class_2338 var5 = findSafeSpotBelowNetherRoof(var0, var1, var0.method_24515());
               if (var5 != null) {
                  ElytraFlightHelper.forceLandIfFlying(var0);
                  if (var0.method_5765()) {
                     var0.method_5848();
                  }

                  if (var0.tasks() != null && var0.tasks().current() != null) {
                     try {
                        var0.tasks().прервать(var0, "крыша ада");
                     } catch (Throwable var13) {
                     }
                  }

                  try {
                     var0.stop();
                  } catch (Throwable var12) {
                  }

                  var0.method_5942().method_6340();
                  IN_ROOF_REDIRECT.set(Boolean.TRUE);

                  try {
                     var0.method_5859(var5.method_10263() + 0.5, var5.method_10264() + 0.08, var5.method_10260() + 0.5);
                  } finally {
                     IN_ROOF_REDIRECT.set(Boolean.FALSE);
                  }

                  var0.method_18799(class_243.field_1353);
                  var0.method_5646();
                  var0.field_6017 = 0.0F;
                  var0.method_6092(new class_1293(class_1294.field_5918, 120, 0, false, false));
                  var1.method_14199(
                     class_2398.field_11214, var5.method_10263() + 0.5, var5.method_10264() + 0.8, var5.method_10260() + 0.5, 16, 0.35, 0.4, 0.35, 0.06
                  );
                  if (!var0.погиб() && !var0.вОбмороке()) {
                     class_3222 var6 = findNearestBelowRoofPlayer(var0, var1, 320.0);
                     AddonSpeech.speakExact(
                        var0,
                        "Ого, как я вообще оказался над бедроком?! Спустился обратно вниз!",
                        "удивление",
                        6,
                        null,
                        var6 != null ? var6.method_33571() : null
                     );
                  }
               }
            }
         }
      }
   }

   private static class_3222 findNearestBelowRoofPlayer(BoryaEntity var0, class_3218 var1, double var2) {
      class_3222 var4 = resolveOwnerOrNearestInLevel(var0, var1, var2);
      if (var4 != null && var4.method_23318() < 122.0) {
         return var4;
      }

      class_3222 var5 = null;
      double var6 = var2 * var2;

      for (class_3222 var9 : var1.method_18456()) {
         if (var9 != null && var9.method_5805() && !var9.method_7325() && var9.method_23318() < 122.0) {
            double var10 = var9.method_5858(var0);
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static class_2338 findSafeSpotBelowNetherRoof(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      class_3222 var3 = findNearestBelowRoofPlayer(var0, var1, 320.0);
      if (var3 != null) {
         class_2338 var4 = var3.method_24515();

         for (int var5 = 0; var5 <= 5; var5++) {
            for (int var6 = -var5; var6 <= var5; var6++) {
               for (int var7 = -var5; var7 <= var5; var7++) {
                  if (var5 <= 0 || Math.abs(var6) == var5 || Math.abs(var7) == var5) {
                     for (int var8 = -2; var8 <= 2; var8++) {
                        class_2338 var9 = var4.method_10069(var6, var8, var7);
                        if (var9.method_10264() < 122 && var1.method_8477(var9) && isDrySafeBlock(var1, var9)) {
                           return var9.method_10062();
                        }
                     }
                  }
               }
            }
         }

         if (var4.method_10264() < 122 && !var3.method_5771() && var1.method_8316(var4).method_15769()) {
            return var4.method_10062();
         }
      }

      class_2339 var11 = new class_2339();

      for (byte var12 = 0; var12 <= 16; var12 += 2) {
         for (int var13 = -var12; var13 <= var12; var13 += var12 == 0 ? 1 : 2) {
            for (int var14 = -var12; var14 <= var12; var14 += var12 == 0 ? 1 : 2) {
               if (var12 <= 0 || Math.abs(var13) == var12 || Math.abs(var14) == var12) {
                  int var15 = var2.method_10263() + var13;
                  int var16 = var2.method_10260() + var14;

                  for (int var10 = 120; var10 >= 32; var10--) {
                     var11.method_10103(var15, var10, var16);
                     if (!var1.method_8477(var11)) {
                        break;
                     }

                     if (isDrySafeBlock(var1, var11)) {
                        return var11.method_10062();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void tickLavaSafety(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && !var0.method_31481()) {
         UUID var2 = var0.method_5667();
         long var3 = var1.method_8510();
         tickNetherRoofSafety(var0, var1, var3);
         boolean var5 = var0.погиб() || var0.вОбмороке();
         if (var5) {
            WAS_DOWNED.add(var2);
            if (isInLavaOrHazard(var0, var1)) {
               moveOutOfLavaHazard(var0, var1, false);
            } else if (var0.method_5809()) {
               var0.method_5646();
            }

            if (var0.погиб()) {
               tickAutoSelfRevive(var0, var1, var2, var3);
            }
         } else {
            DOWNED_REVIVE.remove(var2);
            if (WAS_DOWNED.remove(var2)) {
               var0.method_5646();
               var0.method_6092(new class_1293(class_1294.field_5918, 200, 0, false, true));
               var0.method_6092(new class_1293(class_1294.field_5907, 80, 1, false, false));
               if (isInLavaOrHazard(var0, var1)) {
                  moveOutOfLavaHazard(var0, var1, true);
               }
            } else {
               if (var0.method_5740() && !ElytraFlightHelper.isFlying(var0) && !var0.method_5765()) {
                  var0.method_5875(false);
               }

               if (var0.method_5805() && !var0.method_5765() && !ElytraFlightHelper.isFlying(var0)) {
                  boolean var6 = var0.method_5771();
                  if (var6) {
                     var0.field_6017 = 0.0F;
                     if (var3 >= LAVA_HOP_COOLDOWN.getOrDefault(var2, 0L)) {
                        LAVA_HOP_COOLDOWN.put(var2, var3 + 5L);
                        class_2338 var13 = findDryShoreNear(var1, var0.method_24515(), 14);
                        if (var13 != null) {
                           var0.method_5942().method_6337(var13.method_10263() + 0.5, var13.method_10264(), var13.method_10260() + 0.5, 1.25);
                           class_243 var14 = new class_243(
                              var13.method_10263() + 0.5 - var0.method_23317(), 0.0, var13.method_10260() + 0.5 - var0.method_23321()
                           );
                           double var16 = Math.hypot(var14.field_1352, var14.field_1350);
                           if (var16 > 0.1) {
                              double var17 = var0.field_5976 ? 0.36 : Math.min(0.14, var0.method_18798().field_1351 + 0.06);
                              var0.method_18800(var14.field_1352 / var16 * 0.16, var17, var14.field_1350 / var16 * 0.16);
                              var0.field_6037 = true;
                           }
                        } else {
                           double var15 = Math.min(0.14, var0.method_18798().field_1351 + 0.06);
                           var0.method_18800(var0.method_18798().field_1352, var15, var0.method_18798().field_1350);
                           var0.field_6037 = true;
                        }
                     }

                     return;
                  }

                  LAVA_AIR_STUCK_TICKS.remove(var2);
                  if (!var0.method_6059(class_1294.field_5918) && var3 >= FIRE_STEP_COOLDOWN.getOrDefault(var2, 0L)) {
                     class_2338 var7 = var0.method_24515();
                     if (var1.method_8477(var7)) {
                        class_2680 var8 = var1.method_8320(var7);
                        if (var8.method_27852(class_2246.field_10036) || var8.method_27852(class_2246.field_22089)) {
                           FIRE_STEP_COOLDOWN.put(var2, var3 + 12L);
                           class_2338 var9 = findDryShoreNear(var1, var7, 4);
                           if (var9 != null) {
                              var0.method_5942().method_6337(var9.method_10263() + 0.5, var9.method_10264(), var9.method_10260() + 0.5, 1.28);
                              class_243 var10 = new class_243(
                                 var9.method_10263() + 0.5 - var0.method_23317(), 0.0, var9.method_10260() + 0.5 - var0.method_23321()
                              );
                              double var11 = Math.hypot(var10.field_1352, var10.field_1350);
                              if (var11 > 0.1) {
                                 var0.method_18800(
                                    var10.field_1352 / var11 * 0.28, Math.max(var0.method_18798().field_1351, 0.15), var10.field_1350 / var11 * 0.28
                                 );
                                 var0.field_6037 = true;
                              }
                           }
                        }
                     }
                  }

                  tickPowderSnowSafety(var0, var1, var2, var3);
               }
            }
         }
      }
   }

   private static void tickPowderSnowSafety(BoryaEntity var0, class_3218 var1, UUID var2, long var3) {
      class_2338 var5 = var0.method_24515();
      if (var1.method_8477(var5)) {
         boolean var6 = var1.method_8320(var5).method_27852(class_2246.field_27879);
         boolean var7 = var1.method_8320(var5.method_10084()).method_27852(class_2246.field_27879);
         boolean var8 = var0.field_27857 || var6 || var7;
         if (!var8) {
            POWDER_SNOW_TICKS.remove(var2);
         } else if (var0.method_6118(class_1304.field_6166).method_31574(class_1802.field_8370)) {
            POWDER_SNOW_TICKS.remove(var2);
         } else {
            var0.method_32319(true);
            int var9 = POWDER_SNOW_TICKS.getOrDefault(var2, 0) + 1;
            POWDER_SNOW_TICKS.put(var2, var9);
            int var10 = var0.method_32315();
            if (var0.method_32312() < var10) {
               var0.method_32317(Math.min(var10, var0.method_32312() + 2));
            }

            if (var9 >= 90 && var9 % 30 == 0 && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
               var0.method_5643(var1.method_48963().method_48836(), 1.5F);
            }

            if (var9 >= 12 && var3 >= POWDER_SNOW_SPEAK_COOLDOWN.getOrDefault(var2, 0L) && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
               POWDER_SNOW_SPEAK_COOLDOWN.put(var2, var3 + 200L);
               BoryaReactionAnimHelper.playEmote(var0, var1, 2, 44);
               class_3222 var11 = resolveOwnerOrNearestInLevel(var0, var1, 24.0);
               AddonSpeech.speakExact(var0, "Брр, провалился в рыхлый снег! Холодно, вылезаю!", "испуг", 16, null, var11 != null ? var11.method_33571() : null);
            }

            if (var3 >= POWDER_SNOW_COOLDOWN.getOrDefault(var2, 0L)) {
               POWDER_SNOW_COOLDOWN.put(var2, var3 + 6L);
               class_2338 var24 = null;
               double var12 = Double.MAX_VALUE;

               for (int var14 = 1; var14 <= 4; var14++) {
                  for (int var15 = -var14; var15 <= var14; var15++) {
                     for (int var16 = -var14; var16 <= var14; var16++) {
                        if (Math.abs(var15) == var14 || Math.abs(var16) == var14) {
                           for (int var17 = 1; var17 >= -1; var17--) {
                              class_2338 var18 = var5.method_10069(var15, var17, var16);
                              if (var1.method_8477(var18)) {
                                 class_2680 var19 = var1.method_8320(var18);
                                 class_2680 var20 = var1.method_8320(var18.method_10084());
                                 class_2680 var21 = var1.method_8320(var18.method_10074());
                                 if (!var19.method_27852(class_2246.field_27879)
                                    && !var20.method_27852(class_2246.field_27879)
                                    && !var21.method_27852(class_2246.field_27879)
                                    && var19.method_26220(var1, var18).method_1110()
                                    && var20.method_26220(var1, var18.method_10084()).method_1110()
                                    && !var21.method_26220(var1, var18.method_10074()).method_1110()
                                    && var1.method_8316(var18).method_15769()
                                    && var1.method_8316(var18.method_10074()).method_15769()) {
                                    double var22 = var18.method_10262(var5);
                                    if (var22 < var12) {
                                       var12 = var22;
                                       var24 = var18.method_10062();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var24 != null) {
                     break;
                  }
               }

               if (var24 != null) {
                  double var25 = var24.method_10263() + 0.5 - var0.method_23317();
                  double var27 = var24.method_10260() + 0.5 - var0.method_23321();
                  double var28 = Math.max(0.2, Math.hypot(var25, var27));
                  double var29 = var24.method_10264() <= var5.method_10264() && !var7 ? 0.22 : 0.38;
                  var0.method_5784(class_1313.field_6308, new class_243(var25 / var28 * 0.28, var29 * 0.65, var27 / var28 * 0.28));
                  var0.method_18800(var25 / var28 * 0.28, var29, var27 / var28 * 0.28);
                  var0.field_6037 = true;
                  var0.method_5942().method_6337(var24.method_10263() + 0.5, var24.method_10264(), var24.method_10260() + 0.5, 1.25);
               }

               if (var9 >= 24) {
                  class_2338 var26 = var7 ? var5.method_10084() : (var6 ? var5 : null);
                  if (var26 != null && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var26, true)) {
                     var0.method_6104(class_1268.field_5808);
                     var1.method_8651(var26, false, var0);
                     var0.method_18800(var0.method_18798().field_1352, 0.42, var0.method_18798().field_1350);
                     var0.field_6037 = true;
                  }
               }
            }
         }
      }
   }

   private static void tickAutoSelfRevive(BoryaEntity var0, class_3218 var1, UUID var2, long var3) {
      BoryaCaveEscapeHelper.DownedReviveState var5 = DOWNED_REVIVE.computeIfAbsent(var2, var1x -> {
         BoryaCaveEscapeHelper.DownedReviveState var2x = new BoryaCaveEscapeHelper.DownedReviveState();
         var2x.hasTotem = hasRealTotem(var0);
         var2x.targetTicks = var2x.hasTotem ? 100 : 900;
         return var2x;
      });
      if (!var5.hasTotem && var3 % 10L == 0L && hasRealTotem(var0)) {
         var5.hasTotem = true;
         var5.targetTicks = 100;
      }

      if (!var5.announced) {
         var5.announced = true;
         class_3222 var6 = resolveOwnerOrNearestInLevel(var0, var1, 256.0);
         if (var6 == null && var1.method_8503() != null) {
            UUID var7 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            if (var7 != null) {
               var6 = var1.method_8503().method_3760().method_14602(var7);
            }
         }

         if (var6 != null && !var6.method_14239()) {
            var6.method_43496(
               class_2561.method_43470(
                  var5.hasTotem
                     ? "§6✦ §eБоря §8» §fпотерял сознание, но сработал §eТотем бессмертия§f! Он сам очнётся через 5 сек."
                     : "§6✦ §eБоря §8» §fпотерял сознание! Он §aсам придёт в себя через 45 сек §7(присядь рядом — оклемается вдвое быстрее, /боря очнись больше не нужен)."
               )
            );
         }
      }

      boolean var14 = false;
      if (var3 % 4L == 0L) {
         for (class_3222 var8 : var1.method_18456()) {
            if (var8 != null && var8.method_5805() && !var8.method_7325() && var8.method_18276() && var8.method_5858(var0) <= 25.0) {
               var14 = true;
               break;
            }
         }
      }

      var5.progressTicks += var14 ? 2 : 1;
      if (var14 && var3 % 24L == 0L) {
         var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 0.6, var0.method_23321(), 2, 0.25, 0.12, 0.25, 0.02);
      }

      if (var5.progressTicks >= var5.targetTicks) {
         boolean var16 = var5.hasTotem && consumeOneRealTotem(var0);
         DOWNED_REVIVE.remove(var2);
         WAS_DOWNED.remove(var2);

         try {
            var0.очнуться();
         } catch (Throwable var13) {
            return;
         }

         var0.method_5646();
         var0.field_6017 = 0.0F;
         var0.method_18380(class_4050.field_18076);
         if (isInLavaOrHazard(var0, var1)) {
            moveOutOfLavaHazard(var0, var1, true);
         }

         float var17 = Math.max(20.0F, var0.method_6063());
         if (var16) {
            var0.method_6033(Math.min(var17, var17 * 0.8F));
            var0.method_6092(new class_1293(class_1294.field_5924, 100, 1, false, true));
            var0.method_6092(new class_1293(class_1294.field_5898, 200, 1, false, true));
            var0.method_6092(new class_1293(class_1294.field_5918, 300, 0, false, true));
            var0.method_6092(new class_1293(class_1294.field_5907, 80, 1, false, false));
            var1.method_8396(null, var0.method_24515(), class_3417.field_14931, class_3419.field_15254, 0.85F, 1.05F);
            var1.method_14199(class_2398.field_11220, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 24, 0.45, 0.65, 0.45, 0.22);
         } else {
            var0.method_6033(Math.min(var17, Math.max(10.0F, var17 * 0.55F)));
            var0.method_6092(new class_1293(class_1294.field_5924, 100, 0, false, true));
            var0.method_6092(new class_1293(class_1294.field_5918, 200, 0, false, true));
            var0.method_6092(new class_1293(class_1294.field_5907, 80, 1, false, false));
            var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.78F, 1.06F);
            var1.method_8396(null, var0.method_24515(), class_3417.field_26980, class_3419.field_15254, 0.55F, 1.18F);
            var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 7, 0.35, 0.3, 0.35, 0.03);
            var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 0.9, var0.method_23321(), 8, 0.35, 0.35, 0.35, 0.03);
         }

         class_3222 var9 = resolveOwnerOrNearestInLevel(var0, var1, 64.0);
         String var10 = var16
            ? "Фух, тотем спас! Аж искры из глаз посыпались, но я снова в строю!"
            : (
               var3 % 3L == 0L
                  ? "Уф, голова гудит... сам еле оклемался, но я снова на лапах!"
                  : (
                     var3 % 3L == 1L
                        ? "Ох, отлежался и пришёл в себя! Больше так глупо падать не буду!"
                        : "Фух, очнулся! Потянулся, отряхнулся — можно идти дальше!"
                  )
            );
         AddonSpeech.speakExact(var0, var10, "радость", 9, null, var9 != null ? var9.method_33571() : null);
         if (var1.method_8503() != null) {
            UUID var11 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            class_3222 var12 = var11 != null ? var1.method_8503().method_3760().method_14602(var11) : null;
            if (var12 != null && !var12.method_14239() && (var12.method_37908() != var1 || var12.method_5858(var0) > 576.0)) {
               var12.method_43496(class_2561.method_43470("§6✦ §eБоря §8» §aсам пришёл в себя и снова на лапах!"));
            }
         }
      }
   }

   private static boolean hasRealTotem(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (!var0.method_6047().method_31574(class_1802.field_8288) && !var0.method_6079().method_31574(class_1802.field_8288)) {
         class_1263 var1 = var0.bag();
         if (var1 != null) {
            for (int var2 = 0; var2 < var1.method_5439(); var2++) {
               if (var1.method_5438(var2).method_31574(class_1802.field_8288)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean consumeOneRealTotem(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      class_1799 var1 = var0.method_6079();
      if (var1.method_31574(class_1802.field_8288)) {
         var1.method_7934(1);
         if (var1.method_7960()) {
            var0.method_6122(class_1268.field_5810, class_1799.field_8037);
         }

         return true;
      } else {
         class_1799 var2 = var0.method_6047();
         if (var2.method_31574(class_1802.field_8288)) {
            var2.method_7934(1);
            if (var2.method_7960()) {
               var0.method_6122(class_1268.field_5808, class_1799.field_8037);
            }

            return true;
         } else {
            class_1263 var3 = var0.bag();
            if (var3 != null) {
               for (int var4 = 0; var4 < var3.method_5439(); var4++) {
                  class_1799 var5 = var3.method_5438(var4);
                  if (var5.method_31574(class_1802.field_8288)) {
                     var5.method_7934(1);
                     if (var5.method_7960()) {
                        var3.method_5447(var4, class_1799.field_8037);
                     }

                     var3.method_5431();
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   public static void boostDownedReviveShortly(BoryaEntity var0) {
      if (var0 != null && var0.погиб()) {
         BoryaCaveEscapeHelper.DownedReviveState var1 = DOWNED_REVIVE.computeIfAbsent(
            var0.method_5667(), var0x -> new BoryaCaveEscapeHelper.DownedReviveState()
         );
         var1.progressTicks = Math.max(var1.progressTicks, var1.targetTicks - 60);
      }
   }

   private static boolean isHoveringOverLava(class_3218 var0, class_2338 var1) {
      if (var1 != null && var0.method_8477(var1)) {
         if (var0.method_8316(var1).method_15767(class_3486.field_15518)) {
            return true;
         }

         class_2339 var2 = new class_2339(var1.method_10263(), var1.method_10264(), var1.method_10260());

         for (int var3 = 1; var3 <= 5; var3++) {
            var2.method_33098(var1.method_10264() - var3);
            if (var2.method_10264() <= var0.method_31607()) {
               return false;
            }

            if (var0.method_8316(var2).method_15767(class_3486.field_15518)) {
               return true;
            }

            if (!var0.method_8320(var2).method_26220(var0, var2).method_1110()) {
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isInLavaOrHazard(BoryaEntity var0, class_3218 var1) {
      class_2338 var2 = var0.method_24515();
      if (var2.method_10264() <= var1.method_31607()) {
         return true;
      } else if (var0.method_5771()) {
         return true;
      } else if (!var1.method_8477(var2)) {
         return false;
      } else if (!var1.method_8316(var2).method_15767(class_3486.field_15518) && !var1.method_8316(var2.method_10074()).method_15767(class_3486.field_15518)) {
         class_2680 var3 = var1.method_8320(var2);
         class_2680 var4 = var1.method_8320(var2.method_10074());
         return var3.method_27852(class_2246.field_10036) || var3.method_27852(class_2246.field_22089) || var4.method_27852(class_2246.field_10092);
      } else {
         return true;
      }
   }

   private static void moveOutOfLavaHazard(BoryaEntity var0, class_3218 var1, boolean var2) {
      class_2338 var3 = findDryShoreNear(var1, var0.method_24515(), 24);
      if (var3 == null) {
         class_3222 var4 = resolveOwnerOrNearestInLevel(var0, var1, 160.0);
         if (var4 != null) {
            var3 = findSafeStandNear(var1, var4.method_24515());
         }
      }

      if (var3 != null) {
         try {
            var0.stop();
         } catch (Throwable var5) {
         }

         var0.method_5942().method_6340();
         if (var0.method_5765()) {
            var0.method_5848();
         }

         var0.method_5859(var3.method_10263() + 0.5, var3.method_10264() + 0.08, var3.method_10260() + 0.5);
         var0.method_18799(class_243.field_1353);
         var0.method_5646();
         var0.field_6017 = 0.0F;
         var1.method_14199(class_2398.field_11251, var3.method_10263() + 0.5, var3.method_10264() + 0.6, var3.method_10260() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
         if (var2) {
            AddonSpeech.speakExact(var0, "Фух, еле выкарабкался из этой лавы! Больше близко к ней не подойду!", "страх", 16, null, null);
         }
      }
   }

   private static class_2338 findDryShoreNear(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;
      class_2339 var6 = new class_2339();

      for (int var7 = 1; var7 <= var2; var7++) {
         for (int var8 = -var7; var8 <= var7; var8++) {
            for (int var9 = -var7; var9 <= var7; var9++) {
               if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                  for (int var10 = -2; var10 <= 6; var10++) {
                     var6.method_10103(var1.method_10263() + var8, var1.method_10264() + var10, var1.method_10260() + var9);
                     if (var6.method_10264() > var0.method_31607() + 1 && var0.method_8477(var6) && isDrySafeBlock(var0, var6)) {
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

      return null;
   }

   private static boolean isDrySafeBlock(class_3218 var0, class_2338 var1) {
      if (class_1937.field_25180.equals(var0.method_27983()) && var1.method_10264() >= 123) {
         return false;
      }

      if (var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10074()).method_15769() && var0.method_8316(var1.method_10084()).method_15769()
         )
       {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         if (class_1937.field_25180.equals(var0.method_27983()) && var1.method_10264() >= 120 && var4.method_27852(class_2246.field_9987)) {
            return false;
         } else if (!var2.method_26220(var0, var1).method_1110() || !var3.method_26220(var0, var1.method_10084()).method_1110()) {
            return false;
         } else {
            return !var2.method_27852(class_2246.field_10036)
                  && !var2.method_27852(class_2246.field_22089)
                  && !var2.method_27852(class_2246.field_10164)
                  && !var2.method_27852(class_2246.field_17350)
                  && !var2.method_27852(class_2246.field_23860)
               ? var4.method_26206(var0, var1.method_10074(), class_2350.field_11036)
                  && !var4.method_27852(class_2246.field_10092)
                  && !var4.method_27852(class_2246.field_10029)
                  && !var4.method_27852(class_2246.field_17350)
                  && !var4.method_27852(class_2246.field_23860)
               : false;
         }
      } else {
         return false;
      }
   }

   public static void scheduleFairCallRescue(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         if (!BoryaFollowHelper.isStayMode(var0) && !var0.method_5765() && !var0.method_6113() && !var0.погиб() && !var0.вОбмороке()) {
            long var3 = var1.method_8510();
            if (var3 >= RESCUE_COOLDOWN.getOrDefault(var0.method_5667(), 0L)) {
               double var5 = var0.method_5858(var2);
               double var7 = var2.method_23318() - var0.method_23318();
               if (var5 >= 400.0 || var7 >= 8.0) {
                  PENDING_CALL_RESCUE.put(var0.method_5667(), new BoryaCaveEscapeHelper.CallRescue(var2.method_5667(), var5, var3 + 100L));
               }
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113() && !var0.method_5765()) {
         long var2 = var1.method_8510();
         tickLadderClimb(var0, var1, var2);
         tickPitEscape(var0, var1, var2);
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_SURFACE_CHECK_TICK.getOrDefault(var4, 0L)) {
            NEXT_SURFACE_CHECK_TICK.put(var4, var2 + 20L);
            tickOffhandTorchAndCaveLighting(var0, var1, var2);
            tickFairCaveRescue(var0, var1, var2);
         }
      }
   }

   private static void tickOffhandTorchAndCaveLighting(BoryaEntity var0, class_3218 var1, long var2) {
      if (MineProgress.взят("факел")) {
         class_2338 var4 = var0.method_24515();
         int var5 = var1.method_8314(class_1944.field_9282, var4);
         int var6 = var1.method_8314(class_1944.field_9284, var4);
         boolean var7 = var5 <= 5 && (var6 <= 4 || var1.method_23886());
         boolean var8 = var6 >= 10 && !var1.method_23886();
         class_1799 var9 = var0.method_6079();
         if (var7 && var9.method_7960()) {
            class_1799 var15 = takeOneTorchFromBag(var0, var1, var2);
            if (!var15.method_7960()) {
               var0.method_5673(class_1304.field_6171, var15);
               var9 = var0.method_6079();
            }
         } else if (var8 && var9.method_31574(class_1802.field_8810)) {
            class_1799 var10 = var9.method_7972();
            class_1799 var11 = var0.stow(var10);
            var0.method_5673(class_1304.field_6171, var11.method_7960() ? class_1799.field_8037 : var11);
            var9 = var0.method_6079();
         }

         AddonBoryaState.Data var16 = AddonBoryaState.of(var0);
         if (var16 != null && var2 >= var16.nextMineTorchTick) {
            if (var0.method_5968() == null && !var0.method_5799() && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
               if (var5 <= 2 && var6 <= 4 && !hasTorchNearby(var1, var4, 6)) {
                  class_2680[] var17 = new class_2680[1];
                  class_2338 var12 = findTorchPlaceTarget(var1, var4, var17);
                  if (var12 != null && var17[0] != null) {
                     boolean var13 = false;
                     if (var9.method_31574(class_1802.field_8810)) {
                        var9.method_7934(1);
                        if (var9.method_7960()) {
                           var0.method_5673(class_1304.field_6171, class_1799.field_8037);
                           class_1799 var14 = takeOneTorchFromBag(var0, var1, var2);
                           if (!var14.method_7960()) {
                              var0.method_5673(class_1304.field_6171, var14);
                           }
                        }

                        var13 = true;
                     } else {
                        class_1799 var18 = takeOneTorchFromBag(var0, var1, var2);
                        if (!var18.method_7960()) {
                           var13 = true;
                        }
                     }

                     if (var13) {
                        var1.method_8652(var12, var17[0], 3);
                        var0.method_6104(class_1268.field_5810);
                        var1.method_8396(null, var12, class_3417.field_14718, class_3419.field_15245, 0.72F, 1.05F);
                        var16.nextMineTorchTick = var2 + 160L;
                     }
                  }
               }
            }
         }
      }
   }

   private static class_2338 findTorchPlaceTarget(class_3218 var0, class_2338 var1, class_2680[] var2) {
      if (var0.method_8320(var1).method_26215() && var0.method_8320(var1.method_10074()).method_26206(var0, var1.method_10074(), class_2350.field_11036)) {
         var2[0] = class_2246.field_10336.method_9564();
         return var1;
      }

      class_2338[] var3 = new class_2338[]{var1, var1.method_10084()};

      for (class_2338 var7 : var3) {
         if (var0.method_8320(var7).method_26215()) {
            for (class_2350 var9 : class_2353.field_11062) {
               class_2680 var10 = (class_2680)class_2246.field_10099.method_9564().method_11657(class_2555.field_11731, var9);
               if (var10.method_26184(var0, var7)) {
                  var2[0] = var10;
                  return var7;
               }
            }
         }
      }

      return null;
   }

   private static class_1799 takeOneTorchFromBag(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 == null) {
         return class_1799.field_8037;
      } else {
         class_1263 var4 = var0.bag();
         class_1799 var5 = extractOneTorchFromContainer(var4);
         if (!var5.method_7960()) {
            return var5;
         } else {
            class_1799 var6 = tryCraftTorchesInBag(var0, var4);
            if (!var6.method_7960()) {
               return var6;
            } else if (var1 != null && var2 >= TORCH_CHEST_COOLDOWN.getOrDefault(var0.method_5667(), 0L)) {
               TORCH_CHEST_COOLDOWN.put(var0.method_5667(), var2 + 200L);
               return tryRestockTorchesFromChests(var0, var1, var4);
            } else {
               return class_1799.field_8037;
            }
         }
      }
   }

   private static class_1799 extractOneTorchFromContainer(class_1263 var0) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         class_1799 var2 = var0.method_5438(var1);
         if (!var2.method_7960() && var2.method_31574(class_1802.field_8810)) {
            class_1799 var3 = var2.method_7971(1);
            if (var2.method_7960()) {
               var0.method_5447(var1, class_1799.field_8037);
            }

            var0.method_5431();
            return var3;
         }
      }

      return class_1799.field_8037;
   }

   private static int findSlotMatching(class_1263 var0, Predicate<class_1799> var1) {
      if (var0 == null) {
         return -1;
      }

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (!var3.method_7960() && var1.test(var3)) {
            return var2;
         }
      }

      return -1;
   }

   private static class_1792 planksItemForLog(class_1799 var0) {
      String var1 = class_7923.field_41178.method_10221(var0.method_7909()).method_12832();
      if (var1.contains("spruce")) {
         return class_1802.field_8113;
      } else if (var1.contains("birch")) {
         return class_1802.field_8191;
      } else if (var1.contains("jungle")) {
         return class_1802.field_8842;
      } else if (var1.contains("acacia")) {
         return class_1802.field_8651;
      } else if (var1.contains("dark_oak")) {
         return class_1802.field_8404;
      } else if (var1.contains("mangrove")) {
         return class_1802.field_37507;
      } else if (var1.contains("cherry")) {
         return class_1802.field_42687;
      } else if (var1.contains("crimson")) {
         return class_1802.field_22031;
      } else if (var1.contains("warped")) {
         return class_1802.field_22032;
      } else {
         return var1.contains("bamboo") ? class_1802.field_40213 : class_1802.field_8118;
      }
   }

   private static boolean canBagReceiveSticks(class_1263 var0, int var1) {
      if (var1 > 0) {
         return true;
      }

      int var2 = AddonBoryaState.mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (var4.method_7960()) {
            return true;
         }

         if (var4.method_31574(class_1802.field_8600) && var4.method_7947() <= var4.method_7914() - 4) {
            return true;
         }
      }

      return false;
   }

   private static boolean ensureSticksInBag(BoryaEntity var0, class_1263 var1) {
      if (findSlotMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600)) >= 0) {
         return true;
      }

      int var2 = findSlotMatching(var1, var0x -> var0x.method_31573(class_3489.field_15537));
      if (var2 >= 0) {
         class_1799 var3 = var1.method_5438(var2);
         if (var3.method_7947() >= 2) {
            if (!canBagReceiveSticks(var1, var3.method_7947() == 2 ? 1 : 0)) {
               return false;
            }

            var3.method_7934(2);
            if (var3.method_7960()) {
               var1.method_5447(var2, class_1799.field_8037);
            }

            var1.method_5431();
            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, 4));
            return true;
         }

         for (int var4 = var2 + 1; var4 < var1.method_5439(); var4++) {
            class_1799 var5 = var1.method_5438(var4);
            if (!var5.method_7960() && var5.method_31573(class_3489.field_15537)) {
               int var6 = (var3.method_7947() == 1 ? 1 : 0) + (var5.method_7947() == 1 ? 1 : 0);
               if (!canBagReceiveSticks(var1, var6)) {
                  return false;
               }

               var3.method_7934(1);
               if (var3.method_7960()) {
                  var1.method_5447(var2, class_1799.field_8037);
               }

               var5.method_7934(1);
               if (var5.method_7960()) {
                  var1.method_5447(var4, class_1799.field_8037);
               }

               var1.method_5431();
               AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, 4));
               return true;
            }
         }
      }

      int var7 = findSlotMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539));
      if (var7 >= 0) {
         class_1799 var8 = var1.method_5438(var7);
         if (!canBagReceiveSticks(var1, 0)) {
            return false;
         }

         class_1799 var9 = var8.method_7971(1);
         if (var8.method_7960()) {
            var1.method_5447(var7, class_1799.field_8037);
         }

         var1.method_5431();
         class_1792 var10 = planksItemForLog(var9);
         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, 4));
         AddonBoryaState.stowOrDrop(var0, new class_1799(var10, 2));
         return true;
      } else {
         return false;
      }
   }

   private static class_1799 tryCraftTorchesInBag(BoryaEntity var0, class_1263 var1) {
      if (var0 != null && var1 != null) {
         int var2 = findSlotMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665));
         if (var2 < 0) {
            return class_1799.field_8037;
         }

         if (!ensureSticksInBag(var0, var1)) {
            return class_1799.field_8037;
         }

         int var3 = findSlotMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600));
         var2 = findSlotMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665));
         if (var2 >= 0 && var3 >= 0) {
            class_1799 var4 = var1.method_5438(var2);
            var4.method_7934(1);
            if (var4.method_7960()) {
               var1.method_5447(var2, class_1799.field_8037);
            }

            class_1799 var5 = var1.method_5438(var3);
            var5.method_7934(1);
            if (var5.method_7960()) {
               var1.method_5447(var3, class_1799.field_8037);
            }

            var1.method_5431();
            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8810, 3));
            return new class_1799(class_1802.field_8810, 1);
         } else {
            return class_1799.field_8037;
         }
      } else {
         return class_1799.field_8037;
      }
   }

   private static class_1799 tryRestockTorchesFromChests(BoryaEntity var0, class_3218 var1, class_1263 var2) {
      List var3 = BoryaSmartChestHelper.scanChests(var1, var0.method_24515());
      if (var3 != null && !var3.isEmpty()) {
         var3.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var0.method_24515())));

         for (class_2338 var5 : var3) {
            if (var5.method_10262(var0.method_24515()) > 100.0) {
               break;
            }

            if (!BoryaSmartChestHelper.isChestProtected(var1, var5)) {
               class_1263 var6 = AddonBoryaState.resolveStorageContainer(var1, var5);
               if (var6 != null) {
                  int var7 = pullItemsFromContainer(var6, var0x -> var0x.method_31574(class_1802.field_8810), 8, var0, true);
                  if (var7 > 0) {
                     return new class_1799(class_1802.field_8810, 1);
                  }
               }
            }
         }

         boolean var9 = findSlotMatching(var2, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665)) < 0;
         boolean var10 = findSlotMatching(
               var2,
               var0x -> var0x.method_31574(class_1802.field_8600) || var0x.method_31573(class_3489.field_15537) || var0x.method_31573(class_3489.field_15539)
            )
            < 0;
         if (!var9 && !var10) {
            return class_1799.field_8037;
         }

         for (class_2338 var12 : var3) {
            if (var12.method_10262(var0.method_24515()) > 100.0) {
               break;
            }

            if (!BoryaSmartChestHelper.isChestProtected(var1, var12)) {
               class_1263 var8 = AddonBoryaState.resolveStorageContainer(var1, var12);
               if (var8 != null) {
                  if (var9
                     && pullItemsFromContainer(
                           var8, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665), 4, var0, false
                        )
                        > 0) {
                     var9 = false;
                  }

                  if (var10
                     && pullItemsFromContainer(
                           var8, var0x -> var0x.method_31574(class_1802.field_8600) || var0x.method_31573(class_3489.field_15537), 4, var0, false
                        )
                        > 0) {
                     var10 = false;
                  }

                  if (!var9 && !var10) {
                     break;
                  }
               }
            }
         }

         return tryCraftTorchesInBag(var0, var2);
      } else {
         return class_1799.field_8037;
      }
   }

   private static int pullItemsFromContainer(class_1263 var0, Predicate<class_1799> var1, int var2, BoryaEntity var3, boolean var4) {
      int var5 = 0;
      boolean var6 = false;

      for (int var7 = 0; var7 < var0.method_5439() && var5 < var2; var7++) {
         class_1799 var8 = var0.method_5438(var7);
         if (!var8.method_7960() && var1.test(var8)) {
            int var9 = Math.min(var2 - var5, var8.method_7947());
            class_1799 var10 = var8.method_7971(var9);
            if (var8.method_7960()) {
               var0.method_5447(var7, class_1799.field_8037);
            }

            var0.method_5431();
            var5 += var10.method_7947();
            if (var4 && !var6 && !var10.method_7960()) {
               var6 = true;
               var10.method_7934(1);
               if (!var10.method_7960()) {
                  AddonBoryaState.stowOrDrop(var3, var10);
               }
            } else if (!var10.method_7960()) {
               AddonBoryaState.stowOrDrop(var3, var10);
            }
         }
      }

      return var5;
   }

   private static boolean hasTorchNearby(class_3218 var0, class_2338 var1, int var2) {
      class_2339 var3 = new class_2339();

      for (int var4 = -var2; var4 <= var2; var4++) {
         for (int var5 = -2; var5 <= 2; var5++) {
            for (int var6 = -var2; var6 <= var2; var6++) {
               var3.method_10103(var1.method_10263() + var4, var1.method_10264() + var5, var1.method_10260() + var6);
               if (var0.method_8477(var3)) {
                  class_2680 var7 = var0.method_8320(var3);
                  if (var7.method_27852(class_2246.field_10336)
                     || var7.method_27852(class_2246.field_10099)
                     || var7.method_27852(class_2246.field_22092)
                     || var7.method_27852(class_2246.field_22093)
                     || var7.method_27852(class_2246.field_16541)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static void releaseScaffoldCrouch(BoryaEntity var0) {
      if (var0 != null && SCAFFOLD_DESCENDING.remove(var0.method_5667())) {
         try {
            var0.method_5660(false);
         } catch (Throwable var2) {
         }
      }
   }

   private static void tryOpenWoodenTrapdoor(class_3218 var0, class_2338 var1) {
      if (var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         if (var2.method_26204() instanceof class_2533
            && !var2.method_27852(class_2246.field_10453)
            && !Boolean.TRUE.equals(var2.method_11654(class_2533.field_11631))) {
            var0.method_8652(var1, (class_2680)var2.method_11657(class_2533.field_11631, true), 3);
            var0.method_8396(null, var1, class_3417.field_14932, class_3419.field_15245, 0.7F, 1.0F);
         }
      }
   }

   public static void clearClimbGoal(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         ACTIVE_CLIMB_GOAL.remove(var1);
         CLIMB_PROGRESS.remove(var1);
         releaseScaffoldCrouch(var0);
      }
   }

   public static boolean isAnyClimbable(class_2680 var0) {
      return isLadderOrScaffold(var0) || isWildVine(var0);
   }

   public static class_2338 findClimbApproachPos(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         class_2338 var2 = var1.method_10062();

         label58:
         for (int var3 = 0; var3 < 24; var3++) {
            class_2338 var4 = var2.method_10074();
            if (!var0.method_8477(var4)) {
               break;
            }

            class_2680 var5 = var0.method_8320(var4);
            if (!isAnyClimbable(var5)) {
               if (var5.method_26220(var0, var4).method_1110() && var0.method_8316(var4).method_15769()) {
                  class_2338 var6 = var4;

                  for (int var7 = 0; var7 < 3; var7++) {
                     class_2338 var8 = var6.method_10074();
                     if (!var0.method_8477(var8)) {
                        break label58;
                     }

                     if (var0.method_8320(var8).method_26206(var0, var8, class_2350.field_11036)
                        && var0.method_8316(var6).method_15769()
                        && var0.method_8320(var6).method_26220(var0, var6).method_1110()) {
                        return var6.method_10062();
                     }

                     var6 = var8;
                  }
               }
               break;
            }

            var2 = var4;
         }

         if (var0.method_8320(var2.method_10074()).method_26206(var0, var2.method_10074(), class_2350.field_11036) && var0.method_8316(var2).method_15769()) {
            return var2.method_10062();
         }

         class_2338 var9 = findNearestNonVineFloor(var0, var2);
         return var9 != null ? var9 : var2.method_10062();
      } else {
         return var1;
      }
   }

   public static void setExplicitClimbGoal(BoryaEntity var0, class_3218 var1, class_2338 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null) {
         UUID var5 = var0.method_5667();
         long var6 = var1.method_8510();
         LADDER_EXIT_COOLDOWN.remove(var5);
         CLIMB_PROGRESS.remove(var5);
         class_2680 var8 = var1.method_8320(var2);
         if (!isAnyClimbable(var8)) {
            class_2338 var13 = var2.method_10084();
            ACTIVE_CLIMB_GOAL.put(
               var5, new BoryaCaveEscapeHelper.ClimbGoal(var13.method_10263() + 0.5, var13.method_10264(), var13.method_10260() + 0.5, var6 + var3, true, null)
            );
         } else {
            if (var2.method_10264() >= var0.method_31478() - 1) {
               class_2338 var9 = var2.method_10062();

               for (int var10 = 0; var10 < 24; var10++) {
                  class_2338 var11 = var9.method_10084();
                  if (!var1.method_8477(var11) || !isAnyClimbable(var1.method_8320(var11))) {
                     break;
                  }

                  var9 = var11;
               }

               class_2338 var14 = findBestTopLedge(var1, var9, var9.method_10263() + 0.5, var9.method_10260() + 0.5);
               if (var14 != null) {
                  ACTIVE_CLIMB_GOAL.put(
                     var5,
                     new BoryaCaveEscapeHelper.ClimbGoal(var14.method_10263() + 0.5, var14.method_10264(), var14.method_10260() + 0.5, var6 + var3, true, var9)
                  );
               } else {
                  double var15 = Math.max(var2.method_10264() + 0.5, var9.method_10264());
                  ACTIVE_CLIMB_GOAL.put(
                     var5, new BoryaCaveEscapeHelper.ClimbGoal(var9.method_10263() + 0.5, var15, var9.method_10260() + 0.5, var6 + var3, true, var9)
                  );
               }
            } else {
               ACTIVE_CLIMB_GOAL.put(
                  var5,
                  new BoryaCaveEscapeHelper.ClimbGoal(
                     var2.method_10263() + 0.5, var2.method_10264(), var2.method_10260() + 0.5, var6 + var3, true, var2.method_10062()
                  )
               );
            }
         }
      }
   }

   private static void alignFacingToClimbable(BoryaEntity var0, class_2680 var1) {
      if (var1 != null) {
         if (var1.method_27852(class_2246.field_9983) && var1.method_28498(class_2399.field_11253)) {
            class_2350 var4 = ((class_2350)var1.method_11654(class_2399.field_11253)).method_10153();
            float var5 = var4.method_10144();
            var0.method_36456(var5);
            var0.field_6283 = var5;
            var0.method_5847(var5);
         } else {
            if (var1.method_27852(class_2246.field_10597)) {
               class_2350 var2 = null;
               if (var1.method_28498(class_2541.field_11706) && Boolean.TRUE.equals(var1.method_11654(class_2541.field_11706))) {
                  var2 = class_2350.field_11043;
               } else if (var1.method_28498(class_2541.field_11699) && Boolean.TRUE.equals(var1.method_11654(class_2541.field_11699))) {
                  var2 = class_2350.field_11035;
               } else if (var1.method_28498(class_2541.field_11702) && Boolean.TRUE.equals(var1.method_11654(class_2541.field_11702))) {
                  var2 = class_2350.field_11034;
               } else if (var1.method_28498(class_2541.field_11696) && Boolean.TRUE.equals(var1.method_11654(class_2541.field_11696))) {
                  var2 = class_2350.field_11039;
               }

               if (var2 != null) {
                  float var3 = var2.method_10144();
                  var0.method_36456(var3);
                  var0.field_6283 = var3;
                  var0.method_5847(var3);
               }
            }
         }
      }
   }

   private static void tickLadderClimb(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      if (!BoryaFollowHelper.isStayMode(var0) && var0.method_5968() == null && !var0.method_6113() && !var0.method_5765()) {
         if (var2 < LADDER_EXIT_COOLDOWN.getOrDefault(var4, 0L)) {
            ACTIVE_CLIMB_GOAL.remove(var4);
            var0.method_6100(false);
            releaseScaffoldCrouch(var0);
         } else if (CoreBugFixHooks.isPhase8ExclusiveActive(var0) && !BoryaPortalAndSleepHelper.isSleepActive(var0)) {
            ACTIVE_CLIMB_GOAL.remove(var4);
            var0.method_6100(false);
            releaseScaffoldCrouch(var0);
         } else {
            boolean var5 = BoryaFollowHelper.isFollowingPlayer(var0) || PENDING_CALL_RESCUE.containsKey(var4);
            boolean var6 = var0.вПутиДомой();
            BoryaCaveEscapeHelper.ClimbGoal var7 = ACTIVE_CLIMB_GOAL.get(var4);
            if (var7 != null && var2 > var7.expiresTick) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               var7 = null;
            }

            class_243 var8 = GhastAndCommandFixes.getComeHereSpotTarget(var0);
            class_243 var9 = BoryaPingHelper.getActivePingTargetVec(var0, var1);
            boolean var10 = false;
            boolean var11 = false;
            boolean var12 = false;
            boolean var13 = false;
            class_2338 var14 = null;
            double var15;
            double var17;
            double var19;
            if (var7 != null && var7.explicitVineAllowed) {
               var10 = true;
               var13 = true;
               var14 = var7.preferredColumn;
               var15 = var7.x;
               var17 = var7.y;
               var19 = var7.z;
            } else if (var8 != null) {
               var11 = true;
               var13 = true;
               var15 = var8.field_1352;
               var17 = var8.field_1351;
               var19 = var8.field_1350;
            } else if (var9 != null) {
               var12 = true;
               var13 = true;
               var15 = var9.field_1352;
               var17 = var9.field_1351;
               var19 = var9.field_1350;
            } else if (var5) {
               class_3222 var69 = resolveOwnerOrNearestInLevel(var0, var1, 96.0);
               if (var69 == null) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               var15 = var69.method_23317();
               var17 = var69.method_23318();
               var19 = var69.method_23321();
               boolean var72 = isWildVine(var1.method_8320(var0.method_24515())) || isWildVine(var1.method_8320(var0.method_24515().method_10084()));
               double var74 = Math.hypot(var15 - var0.method_23317(), var19 - var0.method_23321());
               var13 = var72 && var17 - var0.method_23318() >= 1.8 && var74 <= 4.5;
               ACTIVE_CLIMB_GOAL.remove(var4);
            } else if (var6) {
               HomeMemory.Дом var68 = var0.дом() != null ? var0.дом().дом() : null;
               if (var68 == null) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               var15 = var68.x();
               var17 = var68.низ() + 1.0;
               var19 = var68.z();
               var13 = false;
               ACTIVE_CLIMB_GOAL.remove(var4);
            } else {
               class_2338 var21 = null;

               try {
                  class_11 var22 = var0.method_5942().method_6345();
                  if (var22 != null && !var22.method_46()) {
                     var21 = var22.method_48();
                  }
               } catch (Throwable var66) {
               }

               if (var21 == null) {
                  try {
                     var21 = var0.цельХода();
                  } catch (Throwable var65) {
                  }
               }

               if (var21 != null) {
                  var15 = var21.method_10263() + 0.5;
                  var17 = var21.method_10264();
                  var19 = var21.method_10260() + 0.5;
                  var13 = var1.method_8477(var21) && isWildVine(var1.method_8320(var21));
               } else if (var7 != null) {
                  var15 = var7.x;
                  var17 = var7.y;
                  var19 = var7.z;
                  var13 = var7.explicitVineAllowed;
                  var14 = var7.preferredColumn;
               } else {
                  class_3222 var71 = resolveOwnerOrNearestInLevel(var0, var1, 18.0);
                  class_2338 var23 = var0.method_24515();
                  boolean var24 = isAnyClimbable(var1.method_8320(var23))
                     || isAnyClimbable(var1.method_8320(var23.method_10084()))
                     || isAnyClimbable(var1.method_8320(var23.method_10095()))
                     || isAnyClimbable(var1.method_8320(var23.method_10072()))
                     || isAnyClimbable(var1.method_8320(var23.method_10078()))
                     || isAnyClimbable(var1.method_8320(var23.method_10067()));
                  if (var71 == null
                     || !var24
                     || !(var71.method_23318() - var0.method_23318() >= 1.2)
                     || !(Math.hypot(var71.method_23317() - var0.method_23317(), var71.method_23321() - var0.method_23321()) <= 14.0)) {
                     ACTIVE_CLIMB_GOAL.remove(var4);
                     releaseScaffoldCrouch(var0);
                     return;
                  }

                  var15 = var71.method_23317();
                  var17 = var71.method_23318();
                  var19 = var71.method_23321();
                  boolean var25 = isWildVine(var1.method_8320(var23)) || isWildVine(var1.method_8320(var23.method_10084()));
                  var13 = var25 && var17 - var0.method_23318() >= 1.8 && Math.hypot(var15 - var0.method_23317(), var19 - var0.method_23321()) <= 4.5;
               }
            }

            class_2338 var70 = var0.method_24515();
            class_2680 var73 = var1.method_8320(var70);
            class_2680 var75 = var1.method_8320(var70.method_10084());
            class_2680 var76 = var1.method_8320(var70.method_10074());
            double var77 = var17 - var0.method_23318();
            double var27 = Math.hypot(var15 - var0.method_23317(), var19 - var0.method_23321());
            boolean var29 = var10 || var11 || var12;
            if (var10 && var27 <= 1.25 && Math.abs(var77) <= 0.85) {
               if (!isAnyClimbable(var73) && var0.method_24828()) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  CLIMB_PROGRESS.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               if (isWildVine(var73) || isWildVine(var75)) {
                  class_2338 var30 = isWildVine(var73) ? var70 : var70.method_10084();
                  class_2338 var31 = findBestTopLedge(var1, var30, var15, var19);
                  if (var31 == null) {
                     try {
                        var0.stop();
                     } catch (Throwable var59) {
                     }

                     var0.method_5942().method_6340();
                     alignFacingToClimbable(var0, var1.method_8320(var30));
                     double var80 = var30.method_10263() + 0.5 - var0.method_23317();
                     double var81 = var30.method_10260() + 0.5 - var0.method_23321();
                     var0.method_18800(var80 * 0.18, 0.02, var81 * 0.18);
                     var0.field_6017 = 0.0F;
                     var0.field_6037 = true;
                     return;
                  }
               }
            }

            boolean var78 = isClimbable(var73, var13) || isClimbable(var75, var13);
            boolean var79 = !var78 && isClimbable(var76, var13) && findBestTopLedge(var1, var70.method_10074(), var15, var19) != null;
            boolean var32 = var73.method_27852(class_2246.field_16492)
               || var75.method_27852(class_2246.field_16492)
               || var1.method_8320(var70.method_10095()).method_27852(class_2246.field_16492)
               || var1.method_8320(var70.method_10072()).method_27852(class_2246.field_16492)
               || var1.method_8320(var70.method_10078()).method_27852(class_2246.field_16492)
               || var1.method_8320(var70.method_10067()).method_27852(class_2246.field_16492);
            boolean var33 = var73.method_27852(class_2246.field_9983)
               || var75.method_27852(class_2246.field_9983)
               || var76.method_27852(class_2246.field_9983)
               || var1.method_8320(var70.method_10095()).method_27852(class_2246.field_9983)
               || var1.method_8320(var70.method_10072()).method_27852(class_2246.field_9983)
               || var1.method_8320(var70.method_10078()).method_27852(class_2246.field_9983)
               || var1.method_8320(var70.method_10067()).method_27852(class_2246.field_9983);
            boolean var34;
            if (!var78 && !var79) {
               var34 = !var29 && !var32 && !var33 ? var77 >= 1.45 : var77 >= 0.7;
            } else {
               class_2338 var35 = isClimbable(var73, var13) ? var70 : (isClimbable(var75, var13) ? var70.method_10084() : var70.method_10074());
               var34 = var77 >= 0.2 || var77 >= -0.55 && (var79 || !isClimbable(var1.method_8320(var35.method_10084()), var13));
            }

            boolean var82 = !var34 && (var29 ? var77 <= -1.35 : var77 <= -1.75);
            if (!var34 && !var82) {
               if ((isWildVine(var73) || isWildVine(var75)) && !var10) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  class_2338 var86 = findBestNonVineFloorToward(var1, var70, var15, var19);
                  if (var86 != null) {
                     double var90 = var86.method_10263() + 0.5 - var0.method_23317();
                     double var99 = var86.method_10260() + 0.5 - var0.method_23321();
                     double var109 = Math.max(0.25, Math.hypot(var90, var99));
                     var0.method_5784(class_1313.field_6308, new class_243(var90 / var109 * 0.28, 0.08, var99 / var109 * 0.28));
                     var0.method_18800(var90 / var109 * 0.3, 0.22, var99 / var109 * 0.3);
                     var0.field_6037 = true;
                  } else {
                     if (var73.method_27852(class_2246.field_10597)) {
                        var1.method_8651(var70, false, var0);
                     }

                     if (var75.method_27852(class_2246.field_10597)) {
                        var1.method_8651(var70.method_10084(), false, var0);
                     }
                  }

                  LADDER_EXIT_COOLDOWN.put(var4, var2 + 10L);
               } else {
                  if (!var10) {
                     ACTIVE_CLIMB_GOAL.remove(var4);
                  }

                  var0.method_6100(false);
                  releaseScaffoldCrouch(var0);
               }
            } else if ((isWildVine(var73) || isWildVine(var75)) && !var13) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               releaseScaffoldCrouch(var0);
               class_2338 var85 = findBestNonVineFloorToward(var1, var70, var15, var19);
               if (var85 != null) {
                  double var89 = var85.method_10263() + 0.5 - var0.method_23317();
                  double var98 = var85.method_10260() + 0.5 - var0.method_23321();
                  double var108 = Math.max(0.25, Math.hypot(var89, var98));
                  var0.method_5784(class_1313.field_6308, new class_243(var89 / var108 * 0.28, 0.08, var98 / var108 * 0.28));
                  var0.method_18800(var89 / var108 * 0.3, 0.22, var98 / var108 * 0.3);
                  var0.field_6037 = true;
               } else {
                  if (var73.method_27852(class_2246.field_10597)) {
                     var1.method_8651(var70, false, var0);
                  }

                  if (var75.method_27852(class_2246.field_10597)) {
                     var1.method_8651(var70.method_10084(), false, var0);
                  }
               }

               LADDER_EXIT_COOLDOWN.put(var4, var2 + 10L);
            } else if (var34 && (var78 || var79)) {
               class_2338 var36 = isClimbable(var73, var13) ? var70 : (isClimbable(var75, var13) ? var70.method_10084() : var70.method_10074());
               class_2680 var37 = var1.method_8320(var36);
               boolean var38 = !var79 && isClimbable(var1.method_8320(var36.method_10084()), var13);
               if (isClimbStalled(var4, var0.method_23318(), var2)) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  class_2338 var94 = !var38 ? findBestTopLedge(var1, var36, var15, var19) : null;
                  if (var94 != null) {
                     var0.method_6100(false);
                     var0.method_5859(var94.method_10263() + 0.5, var94.method_10264() + 0.05, var94.method_10260() + 0.5);
                     var0.method_18800(0.0, 0.0, 0.0);
                     var0.field_6017 = 0.0F;
                     var0.field_6037 = true;
                     LADDER_EXIT_COOLDOWN.put(var4, var2 + 26L);
                  } else {
                     class_2338 var101 = findNearestNonVineFloor(var1, var70);
                     if (var101 != null) {
                        double var103 = var101.method_10263() + 0.5 - var0.method_23317();
                        double var113 = var101.method_10260() + 0.5 - var0.method_23321();
                        double var45 = Math.max(0.25, Math.hypot(var103, var113));
                        var0.method_18800(var103 / var45 * 0.28, 0.12, var113 / var45 * 0.28);
                        var0.field_6037 = true;
                     }

                     LADDER_EXIT_COOLDOWN.put(var4, var2 + 35L);
                  }
               } else {
                  releaseScaffoldCrouch(var0);
                  if (!var5 && !var6 && !var10 && !var11 && !var12) {
                     ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 45L, var13, var14));
                  }

                  try {
                     var0.stop();
                  } catch (Throwable var60) {
                  }

                  var0.method_5942().method_6340();
                  tryOpenWoodenTrapdoor(var1, var36.method_10084());
                  tryOpenWoodenTrapdoor(var1, var36.method_10086(2));
                  alignFacingToClimbable(var0, var37);
                  if (!var38) {
                     class_2338 var39 = findBestTopLedge(var1, var36, var15, var19);
                     if (var39 != null) {
                        double var100 = var39.method_10263() + 0.5 - var0.method_23317();
                        double var110 = var39.method_10260() + 0.5 - var0.method_23321();
                        double var115 = Math.hypot(var100, var110);
                        double var120 = Math.max(0.2, var115);
                        double var48 = var36.method_10263() + 0.5 - var0.method_23317();
                        double var50 = var36.method_10260() + 0.5 - var0.method_23321();
                        var0.method_5660(false);
                        var0.method_6100(true);
                        var0.method_24830(false);
                        var0.field_6007 = true;
                        if (var0.method_23318() < var39.method_10264() - 0.06) {
                           double var52 = Math.min(0.26, Math.max(0.14, var39.method_10264() + 0.08 - var0.method_23318()));
                           boolean var54 = var0.method_23318() >= var39.method_10264() - 0.3;
                           double var55 = var54 ? var100 / var120 * 0.14 : var48 * 0.22;
                           double var57 = var54 ? var110 / var120 * 0.14 : var50 * 0.22;
                           var0.method_5784(class_1313.field_6308, new class_243(var55, var52, var57));
                           var0.method_18800(var55, 0.22, var57);
                        } else {
                           double var126 = Math.min(0.3, var115);
                           var0.method_5784(class_1313.field_6308, new class_243(var100 / var120 * var126, 0.04, var110 / var120 * var126));
                           var0.method_18800(var100 / var120 * 0.26, 0.08, var110 / var120 * 0.26);
                        }

                        var0.field_6017 = 0.0F;
                        var0.field_6037 = true;
                        double var127 = Math.hypot(var39.method_10263() + 0.5 - var0.method_23317(), var39.method_10260() + 0.5 - var0.method_23321());
                        if (var0.method_23318() >= var39.method_10264() - 0.1 && var127 <= 0.65) {
                           var0.method_6100(false);
                           LADDER_EXIT_COOLDOWN.put(var4, var2 + 26L);
                           ACTIVE_CLIMB_GOAL.remove(var4);
                           CLIMB_PROGRESS.remove(var4);
                        }

                        return;
                     }

                     if (var37.method_27852(class_2246.field_16492)
                        && var1.method_8320(var36.method_10084()).method_26220(var1, var36.method_10084()).method_1110()
                        && var1.method_8320(var36.method_10086(2)).method_26220(var1, var36.method_10086(2)).method_1110()) {
                        double var40 = var36.method_10263() + 0.5 - var0.method_23317();
                        double var42 = var36.method_10260() + 0.5 - var0.method_23321();
                        double var44 = var36.method_10264() + 1.04;
                        double var46 = Math.min(0.26, Math.max(0.1, var44 - var0.method_23318()));
                        var0.method_5660(false);
                        var0.method_6100(true);
                        var0.method_24830(false);
                        var0.field_6007 = true;
                        var0.method_5784(class_1313.field_6308, new class_243(var40 * 0.24, var46, var42 * 0.24));
                        var0.method_18800(var40 * 0.18, 0.24, var42 * 0.18);
                        var0.field_6017 = 0.0F;
                        var0.field_6037 = true;
                        if (var0.method_23318() >= var36.method_10264() + 0.96) {
                           var0.method_6100(false);
                           LADDER_EXIT_COOLDOWN.put(var4, var2 + 18L);
                           ACTIVE_CLIMB_GOAL.remove(var4);
                           CLIMB_PROGRESS.remove(var4);
                        }

                        return;
                     }
                  }

                  double var93 = var36.method_10263() + 0.5 - var0.method_23317();
                  double var41 = var36.method_10260() + 0.5 - var0.method_23321();
                  boolean var43 = var37.method_27852(class_2246.field_16492) || var75.method_27852(class_2246.field_16492);
                  var0.method_5660(false);
                  var0.method_6100(true);
                  var0.method_24830(false);
                  var0.field_6007 = true;
                  if (var43) {
                     var0.method_5993().method_6233();
                     var0.method_5784(class_1313.field_6308, new class_243(var93 * 0.25, 0.26, var41 * 0.25));
                     var0.method_18800(var93 * 0.24, 0.3, var41 * 0.24);
                  } else {
                     var0.method_5784(class_1313.field_6308, new class_243(var93 * 0.24, 0.22, var41 * 0.24));
                     var0.method_18800(var93 * 0.18, 0.22, var41 * 0.18);
                  }

                  var0.field_6017 = 0.0F;
                  var0.field_6037 = true;
               }
            } else if (!var82 || !isClimbable(var73, var13) && !isClimbable(var76, var13)) {
               releaseScaffoldCrouch(var0);
               boolean var84 = (var32 || var33) && var34 && var27 <= 14.0 && var77 >= 0.7;
               boolean var88 = (var29 || var5 || var6 || ACTIVE_CLIMB_GOAL.containsKey(var4) || var84)
                  && Math.abs(var77) >= (!var29 && !var32 && !var33 ? 1.5 : 0.7)
                  && (var29 || var32 || var33 || var27 <= 24.0 || !var1.method_8311(var70.method_10084()));
               if (var88) {
                  boolean var92 = var10 || var29 && var13;
                  if (var34) {
                     class_2338 var96 = findPreferredClimbBase(var1, var14, var70, var92);
                     if (var96 == null) {
                        var96 = findUpwardLadderBase(var1, var70, 2, var15, var19, var92, var29);
                     }

                     if (var96 != null
                        && var96.method_10262(var70) <= 6.25
                        && var96.method_10264() - var70.method_10264() >= -1
                        && var96.method_10264() - var70.method_10264() <= 2) {
                        try {
                           var0.stop();
                        } catch (Throwable var62) {
                        }

                        var0.method_5942().method_6340();
                        class_2680 var102 = var1.method_8320(var96);
                        alignFacingToClimbable(var0, var102);
                        var0.method_5660(false);
                        double var107 = var96.method_10263() + 0.5 - var0.method_23317();
                        double var114 = var96.method_10260() + 0.5 - var0.method_23321();
                        double var119 = Math.max(0.2, Math.hypot(var107, var114));
                        if ((var102.method_27852(class_2246.field_16492) || var102.method_27852(class_2246.field_9983) || isWildVine(var102))
                           && var96.method_10264() <= var70.method_10264()) {
                           var0.method_6100(false);
                           double var123 = Math.min(0.24, var119);
                           var0.method_5784(class_1313.field_6308, new class_243(var107 / var119 * var123, 0.04, var114 / var119 * var123));
                           var0.method_18800(var107 / var119 * 0.28, Math.max(0.04, var0.method_18798().field_1351), var114 / var119 * 0.28);
                        } else {
                           var0.method_6100(true);
                           var0.method_5993().method_6233();
                           double var47 = var96.method_10264() > var70.method_10264() ? 0.42 : 0.26;
                           double var49 = Math.min(0.22, var119);
                           var0.method_5784(class_1313.field_6308, new class_243(var107 / var119 * var49, 0.14, var114 / var119 * var49));
                           var0.method_18800(var107 / var119 * 0.28, var47, var114 / var119 * 0.28);
                        }

                        var0.field_6017 = 0.0F;
                        var0.field_6037 = true;
                        return;
                     }
                  }

                  long var97 = var29 ? 6L : 10L;
                  if (var2 % var97 == 0L) {
                     if (var34) {
                        class_2338 var105 = findPreferredClimbBase(var1, var14, var70, var92);
                        if (var105 == null) {
                           var105 = findUpwardLadderBase(var1, var70, 12, var15, var19, var92, var29);
                        }

                        if (var105 != null) {
                           double var111 = Math.hypot(var105.method_10263() + 0.5 - var15, var105.method_10260() + 0.5 - var19);
                           if (!var29 && var111 > var27 + 10.0 && var1.method_8311(var70.method_10084())) {
                              return;
                           }

                           if (!var5 && !var6 && !var10 && !var11 && !var12) {
                              ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 50L, var13, var14));
                           }

                           if (var105.method_10262(var70) <= 6.25
                              && var105.method_10264() - var70.method_10264() >= -1
                              && var105.method_10264() - var70.method_10264() <= 2) {
                              try {
                                 var0.stop();
                              } catch (Throwable var64) {
                              }

                              var0.method_5942().method_6340();
                              var0.method_5660(false);
                              var0.method_6100(true);
                              double var117 = var105.method_10263() + 0.5 - var0.method_23317();
                              double var121 = var105.method_10260() + 0.5 - var0.method_23321();
                              double var124 = Math.max(0.2, Math.hypot(var117, var121));
                              double var125 = var105.method_10264() > var70.method_10264() ? 0.42 : 0.26;
                              var0.method_18800(var117 / var124 * 0.28, var125, var121 / var124 * 0.28);
                              var0.field_6037 = true;
                           } else {
                              class_2338 var116 = findClimbApproachPos(var1, var105);
                              CoreBugFixHooks.navigateToWorkTarget(var0, var1, var116 != null ? var116 : var105, 1.22);
                           }
                        }
                     } else if (var82) {
                        class_2338 var106 = findDownwardLadderTop(var1, var70, 12, var15, var19, var92);
                        if (var106 != null) {
                           double var112 = Math.hypot(var106.method_10263() + 0.5 - var15, var106.method_10260() + 0.5 - var19);
                           if (!var29 && var112 > var27 + 10.0 && var1.method_8311(var70.method_10084())) {
                              return;
                           }

                           if (!var5 && !var6 && !var10 && !var11 && !var12) {
                              ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 50L, var13, var14));
                           }

                           tryOpenWoodenTrapdoor(var1, var106);
                           tryOpenWoodenTrapdoor(var1, var106.method_10084());
                           if (var106.method_10262(var70) <= 4.0 && Math.abs(var106.method_10264() - (var70.method_10264() - 1)) <= 1) {
                              try {
                                 var0.stop();
                              } catch (Throwable var63) {
                              }

                              var0.method_5942().method_6340();
                              if (var1.method_8320(var106).method_27852(class_2246.field_16492)) {
                                 var0.method_5660(true);
                                 SCAFFOLD_DESCENDING.add(var4);
                              }

                              double var118 = var106.method_10263() + 0.5 - var0.method_23317();
                              double var122 = var106.method_10260() + 0.5 - var0.method_23321();
                              var0.method_18800(var118 * 0.24, -0.16, var122 * 0.24);
                              var0.field_6037 = true;
                           } else {
                              CoreBugFixHooks.navigateToWorkTarget(var0, var1, var106.method_10084(), 1.18);
                           }
                        }
                     }
                  }
               }
            } else if (isClimbStalled(var4, var0.method_23318(), var2)) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               releaseScaffoldCrouch(var0);
               LADDER_EXIT_COOLDOWN.put(var4, var2 + 100L);
            } else {
               if (!var5 && !var6 && !var10 && !var11 && !var12) {
                  ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 45L, var13, var14));
               }

               try {
                  var0.stop();
               } catch (Throwable var61) {
               }

               var0.method_5942().method_6340();
               class_2338 var83 = isClimbable(var73, var13) ? var70 : var70.method_10074();
               class_2680 var87 = var1.method_8320(var83);
               tryOpenWoodenTrapdoor(var1, var70);
               tryOpenWoodenTrapdoor(var1, var70.method_10074());
               alignFacingToClimbable(var0, var87);
               boolean var91 = var73.method_27852(class_2246.field_16492) || var76.method_27852(class_2246.field_16492);
               if (var91) {
                  var0.method_5660(true);
                  SCAFFOLD_DESCENDING.add(var4);
               } else {
                  releaseScaffoldCrouch(var0);
               }

               double var95 = var83.method_10263() + 0.5 - var0.method_23317();
               double var104 = var83.method_10260() + 0.5 - var0.method_23321();
               var0.method_18800(var95 * 0.22, -0.18, var104 * 0.22);
               var0.field_6017 = 0.0F;
               var0.field_6037 = true;
            }
         }
      } else {
         ACTIVE_CLIMB_GOAL.remove(var4);
         releaseScaffoldCrouch(var0);
      }
   }

   private static boolean isBamboo(class_2680 var0) {
      return var0 != null && (var0.method_27852(class_2246.field_10211) || var0.method_27852(class_2246.field_10108));
   }

   private static boolean isNaturalWildBamboo(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      if (var0.method_8477(var2) && isBamboo(var0.method_8320(var2))) {
         if (TargetedMineLogic.isProtectedHouseBlock(var0, var1, var2, true)) {
            return false;
         }

         class_2338 var3 = var2;

         for (int var4 = 0; var4 < 16; var4++) {
            class_2338 var5 = var3.method_10074();
            if (!var0.method_8477(var5)) {
               return false;
            }

            class_2680 var6 = var0.method_8320(var5);
            if (!isBamboo(var6)) {
               return var6.method_26164(class_3481.field_29822)
                  || var6.method_27852(class_2246.field_10219)
                  || var6.method_27852(class_2246.field_10520)
                  || var6.method_27852(class_2246.field_10253)
                  || var6.method_27852(class_2246.field_10402)
                  || var6.method_27852(class_2246.field_37576)
                  || var6.method_27852(class_2246.field_10255)
                  || var6.method_27852(class_2246.field_10102)
                  || var6.method_27852(class_2246.field_10534);
            }

            var3 = var5;
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean tickBambooNavigation(BoryaEntity var0, class_3218 var1, UUID var2, long var3) {
      if (!BoryaFollowHelper.isStayMode(var0)
         && var0.method_5968() == null
         && !var0.method_6113()
         && !var0.method_5765()
         && !ElytraFlightHelper.isFlying(var0)
         && !var0.method_5771()) {
         class_2338 var5 = var0.method_24515();
         if (!var1.method_8477(var5)) {
            return false;
         }

         boolean var6 = isBamboo(var1.method_8320(var5)) || isBamboo(var1.method_8320(var5.method_10084()));
         if (!var6) {
            for (class_2350 var8 : class_2353.field_11062) {
               class_2338 var9 = var5.method_10093(var8);
               if (var1.method_8477(var9) && (isBamboo(var1.method_8320(var9)) || isBamboo(var1.method_8320(var9.method_10084())))) {
                  var6 = true;
                  break;
               }
            }
         }

         if (!var6) {
            BAMBOO_STUCK_STATE.remove(var2);
            return false;
         }

         class_3222 var11 = resolveOwnerOrNearestInLevel(var0, var1, 36.0);
         double var34;
         double var35;
         if (var11 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var0.method_5858(var11) >= 9.0)) {
            if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
               BAMBOO_STUCK_STATE.remove(var2);
               return false;
            }

            HomeMemory.Дом var12 = var0.дом().дом();
            var34 = var12.x();
            var35 = var12.z();
         } else {
            var34 = var11.method_23317();
            var35 = var11.method_23321();
         }

         double var36 = var34 - var0.method_23317();
         double var14 = var35 - var0.method_23321();
         double var16 = Math.hypot(var36, var14);
         if (!(var16 < 2.2) && !(var16 > 40.0)) {
            double[] var18 = BAMBOO_STUCK_STATE.get(var2);
            if (var18 != null && !(Math.hypot(var0.method_23317() - var18[0], var0.method_23321() - var18[1]) > 1.1) && var3 - (long)var18[2] <= 120L) {
               long var19 = var3 - (long)var18[2];
               if (var19 < 10L && !var0.field_5976) {
                  return false;
               }

               class_2338 var21 = null;
               double var22 = var16 + 0.8;

               for (int var24 = -2; var24 <= 2; var24++) {
                  for (int var25 = -2; var25 <= 2; var25++) {
                     if (var24 != 0 || var25 != 0) {
                        for (int var26 = 1; var26 >= -1; var26--) {
                           class_2338 var27 = var5.method_10069(var24, var26, var25);
                           if (var1.method_8477(var27)) {
                              class_2680 var28 = var1.method_8320(var27);
                              class_2680 var29 = var1.method_8320(var27.method_10084());
                              class_2680 var30 = var1.method_8320(var27.method_10074());
                              if (!isBamboo(var28)
                                 && !isBamboo(var29)
                                 && !isBamboo(var30)
                                 && var28.method_26220(var1, var27).method_1110()
                                 && var29.method_26220(var1, var27.method_10084()).method_1110()
                                 && !var30.method_26220(var1, var27.method_10074()).method_1110()
                                 && var1.method_8316(var27).method_15769()
                                 && var1.method_8316(var27.method_10074()).method_15769()) {
                                 double var31 = Math.hypot(var27.method_10263() + 0.5 - var34, var27.method_10260() + 0.5 - var35);
                                 if (var31 < var22) {
                                    var22 = var31;
                                    var21 = var27.method_10062();
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }
               }

               if (var21 != null && var19 < 18L) {
                  double var38 = var21.method_10263() + 0.5 - var0.method_23317();
                  double var41 = var21.method_10260() + 0.5 - var0.method_23321();
                  double var44 = Math.max(0.2, Math.hypot(var38, var41));
                  double var47 = var21.method_10264() > var5.method_10264() && var0.method_24828() ? 0.42 : 0.04;
                  var0.method_6100(false);
                  var0.method_5784(class_1313.field_6308, new class_243(var38 / var44 * 0.32, var47 > 0.2 ? 0.16 : 0.02, var41 / var44 * 0.32));
                  var0.method_18800(var38 / var44 * 0.26, var47, var41 / var44 * 0.26);
                  var0.field_6037 = true;
                  var0.method_5942().method_6337(var21.method_10263() + 0.5, var21.method_10264(), var21.method_10260() + 0.5, 1.22);
                  PIT_ACTION_COOLDOWN.put(var2, var3 + 8L);
                  return true;
               }

               class_2350 var37 = class_2350.method_10142(var36, 0.0, var14);
               if (var37.method_10166().method_10178()) {
                  var37 = class_2350.field_11043;
               }

               class_2338[] var39 = new class_2338[]{
                  var5,
                  var5.method_10084(),
                  var5.method_10093(var37),
                  var5.method_10093(var37).method_10084(),
                  var5.method_10093(var37.method_10170()),
                  var5.method_10093(var37.method_10160())
               };

               for (class_2338 var45 : var39) {
                  if (isNaturalWildBamboo(var1, var0, var45)) {
                     var0.method_6104(class_1268.field_5808);
                     var1.method_8651(var45, true, var0);
                     var0.method_6100(false);
                     double var46 = var36 / var16;
                     double var32 = var14 / var16;
                     var0.method_5784(class_1313.field_6308, new class_243(var46 * 0.28, 0.02, var32 * 0.28));
                     var0.method_18800(var46 * 0.26, Math.max(0.02, var0.method_18798().field_1351), var32 * 0.26);
                     var0.field_6037 = true;
                     PIT_ACTION_COOLDOWN.put(var2, var3 + 10L);
                     BAMBOO_STUCK_STATE.put(var2, new double[]{var0.method_23317(), var0.method_23321(), var3});
                     return true;
                  }
               }

               return false;
            } else {
               BAMBOO_STUCK_STATE.put(var2, new double[]{var0.method_23317(), var0.method_23321(), var3});
               return false;
            }
         } else {
            BAMBOO_STUCK_STATE.remove(var2);
            return false;
         }
      } else {
         BAMBOO_STUCK_STATE.remove(var2);
         return false;
      }
   }

   private static boolean isFenceOrWall(class_2680 var0) {
      return var0 != null && !var0.method_26215() && (var0.method_26164(class_3481.field_16584) || var0.method_26164(class_3481.field_15504));
   }

   private static boolean isCarpetToppedFence(class_3218 var0, class_2338 var1) {
      if (var0.method_8477(var1) && isFenceOrWall(var0.method_8320(var1))) {
         class_2680 var2 = var0.method_8320(var1.method_10084());
         class_2680 var3 = var0.method_8320(var1.method_10086(2));
         return var2.method_26164(class_3481.field_15479)
            && var3.method_26220(var0, var1.method_10086(2)).method_1110()
            && var0.method_8316(var1.method_10086(2)).method_15769();
      } else {
         return false;
      }
   }

   private static boolean isSafeFenceLanding(class_3218 var0, class_2338 var1) {
      if (var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         return !isFenceOrWall(var2) && !isFenceOrWall(var3)
            ? var2.method_26220(var0, var1).method_1110()
               && var3.method_26220(var0, var1.method_10084()).method_1110()
               && var0.method_8316(var1).method_15769()
               && var0.method_8316(var1.method_10074()).method_15769()
               && !var4.method_26215()
               && !var4.method_26220(var0, var1.method_10074()).method_1110()
               && !var4.method_27852(class_2246.field_10092)
               && !var4.method_27852(class_2246.field_17350)
               && !var4.method_27852(class_2246.field_23860)
               && !var4.method_27852(class_2246.field_10029)
            : false;
      } else {
         return false;
      }
   }

   private static class_2338 findFenceOutsideLanding(class_3218 var0, class_2338 var1, class_2338 var2, double var3, double var5) {
      class_2338 var7 = null;
      double var8 = Double.MAX_VALUE;

      for (class_2350 var11 : class_2353.field_11062) {
         class_2338 var12 = var1.method_10093(var11);
         if (!var12.equals(var2)) {
            for (int var13 = 0; var13 >= -1; var13--) {
               class_2338 var14 = var12.method_10086(var13);
               if (isSafeFenceLanding(var0, var14)) {
                  double var15 = (var14.method_10263() + 0.5 - var3) * (var14.method_10263() + 0.5 - var3)
                     + (var14.method_10260() + 0.5 - var5) * (var14.method_10260() + 0.5 - var5);
                  double var17 = (var2.method_10263() + 0.5 - var3) * (var2.method_10263() + 0.5 - var3)
                     + (var2.method_10260() + 0.5 - var5) * (var2.method_10260() + 0.5 - var5);
                  if (var15 < var17 + 1.5 && var15 < var8) {
                     var8 = var15;
                     var7 = var14.method_10062();
                  }
                  break;
               }
            }
         }
      }

      return var7;
   }

   private static class_2680 consumeOneCarpetFromBag(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return null;
      }

      for (int var2 = 0; var2 < var1.method_5439(); var2++) {
         class_1799 var3 = var1.method_5438(var2);
         if (!var3.method_7960() && var3.method_31573(class_3489.field_15542) && var3.method_7909() instanceof class_1747 var4) {
            var3.method_7934(1);
            if (var3.method_7960()) {
               var1.method_5447(var2, class_1799.field_8037);
            }

            var1.method_5431();
            return var4.method_7711().method_9564();
         }
      }

      return null;
   }

   private static void tickFenceCleanup(BoryaEntity var0, class_3218 var1, UUID var2, long var3) {
      BoryaCaveEscapeHelper.TempFenceStep var5 = TEMP_FENCE_STEP.get(var2);
      if (var5 != null) {
         double var6 = Math.hypot(var0.method_23317() - (var5.pos.method_10263() + 0.5), var0.method_23321() - (var5.pos.method_10260() + 0.5));
         if (var6 >= 1.35 || var3 - var5.placedTick >= 36L) {
            TEMP_FENCE_STEP.remove(var2);
            if (var1.method_8477(var5.pos) && var1.method_8320(var5.pos).method_27852(var5.state.method_26204())) {
               var1.method_8652(var5.pos, class_2246.field_10124.method_9564(), 3);
               var1.method_8396(null, var5.pos, var5.state.method_26231().method_10595(), class_3419.field_15245, 0.55F, 1.0F);
               if (var5.refundStack != null && !var5.refundStack.method_7960()) {
                  AddonBoryaState.stowOrDrop(var0, var5.refundStack.method_7972());
               }
            }
         }
      }

      BoryaCaveEscapeHelper.PendingFenceRestore var9 = PENDING_FENCE_RESTORE.get(var2);
      if (var9 != null) {
         double var7 = Math.hypot(var0.method_23317() - (var9.pos.method_10263() + 0.5), var0.method_23321() - (var9.pos.method_10260() + 0.5));
         if (var7 >= 1.25 && var3 - var9.brokenTick >= 6L || var3 - var9.brokenTick >= 36L) {
            PENDING_FENCE_RESTORE.remove(var2);
            if (var1.method_8477(var9.pos) && var1.method_8320(var9.pos).method_26215()) {
               var1.method_8652(var9.pos, var9.state, 3);
               var1.method_8396(null, var9.pos, var9.state.method_26231().method_10598(), class_3419.field_15245, 0.65F, 1.0F);
            }
         }
      }
   }

   private static boolean tickFencePenEscape(BoryaEntity var0, class_3218 var1, UUID var2, long var3) {
      tickFenceCleanup(var0, var1, var2, var3);
      if (!BoryaFollowHelper.isStayMode(var0)
         && var0.method_5968() == null
         && !var0.method_6113()
         && !var0.method_5765()
         && !ElytraFlightHelper.isFlying(var0)
         && !var0.method_5771()) {
         class_3222 var9 = resolveOwnerOrNearestInLevel(var0, var1, 28.0);
         double var5;
         double var7;
         if (var9 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var0.method_5858(var9) >= 9.0)) {
            if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
               FENCE_STUCK_STATE.remove(var2);
               return false;
            }

            HomeMemory.Дом var10 = var0.дом().дом();
            var5 = var10.x();
            var7 = var10.z();
         } else {
            var5 = var9.method_23317();
            var7 = var9.method_23321();
         }

         double var34 = Math.hypot(var5 - var0.method_23317(), var7 - var0.method_23321());
         if (!(var34 < 2.6) && !(var34 > 28.0)) {
            class_2338 var12 = var0.method_24515();
            class_2350 var13 = class_2350.method_10142(var5 - var0.method_23317(), 0.0, var7 - var0.method_23321());
            if (var13.method_10166().method_10178()) {
               var13 = class_2350.field_11043;
            }

            class_2338 var14 = null;
            class_2338 var15 = null;
            class_2350[] var16 = new class_2350[]{var13, var13.method_10170(), var13.method_10160(), var13.method_10153()};

            for (class_2350 var20 : var16) {
               for (int var21 = 1; var21 <= 2; var21++) {
                  class_2338 var22 = var12.method_10079(var20, var21);
                  if (var1.method_8477(var22) && isFenceOrWall(var1.method_8320(var22))) {
                     class_2338 var23 = findFenceOutsideLanding(var1, var22, var12, var5, var7);
                     if (var23 != null) {
                        var14 = var22.method_10062();
                        var15 = var23;
                        break;
                     }
                  }
               }

               if (var14 != null) {
                  break;
               }
            }

            class_2338 var35 = null;
            class_2338 var36 = null;
            double var37 = Double.MAX_VALUE;

            for (int var38 = -6; var38 <= 6; var38++) {
               for (int var40 = -6; var40 <= 6; var40++) {
                  class_2338 var42 = var12.method_10069(var38, 0, var40);
                  if (isCarpetToppedFence(var1, var42)) {
                     class_2338 var24 = findFenceOutsideLanding(var1, var42, var12, var5, var7);
                     if (var24 != null) {
                        double var25 = var42.method_10262(var12);
                        if (var25 < var37) {
                           var37 = var25;
                           var35 = var42.method_10062();
                           var36 = var24;
                        }
                     }
                  }
               }
            }

            if (var14 == null && var35 == null) {
               FENCE_STUCK_STATE.remove(var2);
               return false;
            }

            double[] var39 = FENCE_STUCK_STATE.get(var2);
            if (var39 != null && !(Math.hypot(var0.method_23317() - var39[0], var0.method_23321() - var39[1]) > 1.05) && var3 - (long)var39[2] <= 140L) {
               long var41 = var3 - (long)var39[2];
               if (var35 != null && var41 >= 12L) {
                  double var43 = Math.hypot(var0.method_23317() - (var35.method_10263() + 0.5), var0.method_23321() - (var35.method_10260() + 0.5));
                  if (var43 <= 2.1) {
                     var0.method_5859(var36.method_10263() + 0.5, var36.method_10264() + 0.15, var36.method_10260() + 0.5);
                     double var51 = var36.method_10263() + 0.5 - (var35.method_10263() + 0.5);
                     double var54 = var36.method_10260() + 0.5 - (var35.method_10260() + 0.5);
                     var0.method_18800(var51 * 0.22, 0.36, var54 * 0.22);
                     var0.field_6037 = true;
                     var0.field_6017 = 0.0F;
                     var1.method_8396(null, var35, class_3417.field_15181, class_3419.field_15245, 0.7F, 1.1F);
                     PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                     FENCE_STUCK_STATE.remove(var2);
                     return true;
                  }

                  var0.method_5942().method_6337(var35.method_10263() + 0.5, var35.method_10264(), var35.method_10260() + 0.5, 1.22);
               }

               if (var41 >= 22L && var14 != null && var15 != null) {
                  for (int var44 = -6; var44 <= 6; var44++) {
                     for (int var47 = -6; var47 <= 6; var47++) {
                        class_2338 var26 = var12.method_10069(var44, 0, var47);
                        if (var1.method_8477(var26)) {
                           class_2680 var27 = var1.method_8320(var26);
                           if (var27.method_26204() instanceof class_2349) {
                              if (var26.method_10262(var12) <= 6.0 && !(Boolean)var27.method_11654(class_2349.field_11026)) {
                                 var1.method_8652(var26, (class_2680)var27.method_11657(class_2349.field_11026, true), 10);
                                 var1.method_8396(null, var26, class_3417.field_14766, class_3419.field_15245, 0.7F, 1.0F);
                                 var0.method_6104(class_1268.field_5808);
                              }

                              var0.method_5942().method_6337(var26.method_10263() + 0.5, var26.method_10264(), var26.method_10260() + 0.5, 1.22);
                              PIT_ACTION_COOLDOWN.put(var2, var3 + 14L);
                              return true;
                           }
                        }
                     }
                  }

                  if (var1.method_8320(var14.method_10084()).method_26215()
                     && var1.method_8320(var14.method_10086(2)).method_26220(var1, var14.method_10086(2)).method_1110()) {
                     class_2680 var45 = consumeOneCarpetFromBag(var0);
                     if (var45 != null) {
                        var1.method_8652(var14.method_10084(), var45, 3);
                        var0.method_6104(class_1268.field_5808);
                        var1.method_8396(null, var14.method_10084(), class_3417.field_15226, class_3419.field_15245, 0.75F, 1.0F);
                        var0.method_5859(var15.method_10263() + 0.5, var15.method_10264() + 0.12, var15.method_10260() + 0.5);
                        var0.method_18800(0.0, 0.34, 0.0);
                        var0.field_6037 = true;
                        var0.field_6017 = 0.0F;
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  class_2680 var46 = var1.method_8320(var12);
                  boolean var48 = (var46.method_26215() || BoryaFoliageHelper.canReplaceForPillarOrWood(var46))
                     && var1.method_8320(var12.method_10084()).method_26220(var1, var12.method_10084()).method_1110()
                     && var1.method_8320(var12.method_10086(2)).method_26220(var1, var12.method_10086(2)).method_1110()
                     && var1.method_8320(var14.method_10084()).method_26220(var1, var14.method_10084()).method_1110()
                     && var1.method_8320(var14.method_10086(2)).method_26220(var1, var14.method_10086(2)).method_1110();
                  if (var48) {
                     class_2680 var49 = consumeOnePitPillarBlock(var0);
                     if (var49 != null) {
                        if (!var46.method_26215()) {
                           var1.method_8651(var12, true, var0);
                        }

                        var1.method_8652(var12, var49, 3);
                        var0.method_6104(class_1268.field_5808);
                        var1.method_8396(null, var12, var49.method_26231().method_10598(), class_3419.field_15245, 0.75F, 1.0F);
                        var0.method_5859(var15.method_10263() + 0.5, var15.method_10264() + 0.18, var15.method_10260() + 0.5);
                        double var53 = var15.method_10263() + 0.5 - (var12.method_10263() + 0.5);
                        double var29 = var15.method_10260() + 0.5 - (var12.method_10260() + 0.5);
                        double var31 = Math.max(0.1, Math.hypot(var53, var29));
                        var0.method_18800(var53 / var31 * 0.22, 0.34, var29 / var31 * 0.22);
                        var0.field_6037 = true;
                        var0.field_6017 = 0.0F;
                        TEMP_FENCE_STEP.put(
                           var2,
                           new BoryaCaveEscapeHelper.TempFenceStep(var12.method_10062(), var49, new class_1799(var49.method_26204().method_8389(), 1), var3)
                        );
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  if (var41 >= 36L && !CoreBugFixHooks.isNearProtectedVillager(var1, var14)) {
                     class_2680 var50 = var1.method_8320(var14);
                     float var52 = var50.method_26214(var1, var14);
                     if (var52 >= 0.0F && var52 <= 5.0F) {
                        var0.method_6104(class_1268.field_5808);
                        var1.method_8652(var14, class_2246.field_10124.method_9564(), 3);
                        var1.method_8396(null, var14, var50.method_26231().method_10595(), class_3419.field_15245, 0.75F, 1.0F);
                        var0.method_5859(var15.method_10263() + 0.5, var15.method_10264() + 0.08, var15.method_10260() + 0.5);
                        double var28 = var15.method_10263() + 0.5 - (var14.method_10263() + 0.5);
                        double var30 = var15.method_10260() + 0.5 - (var14.method_10260() + 0.5);
                        double var32 = Math.max(0.1, Math.hypot(var28, var30));
                        var0.method_18800(var28 / var32 * 0.25, 0.16, var30 / var32 * 0.25);
                        var0.field_6037 = true;
                        var0.field_6017 = 0.0F;
                        PENDING_FENCE_RESTORE.put(var2, new BoryaCaveEscapeHelper.PendingFenceRestore(var14, var50, var3));
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  return false;
               } else {
                  return false;
               }
            } else {
               FENCE_STUCK_STATE.put(var2, new double[]{var0.method_23317(), var0.method_23321(), var3});
               return false;
            }
         } else {
            FENCE_STUCK_STATE.remove(var2);
            return false;
         }
      } else {
         FENCE_STUCK_STATE.remove(var2);
         return false;
      }
   }

   private static void tickPitEscape(BoryaEntity var0, class_3218 var1, long var2) {
      if (var2 % 6L == 0L) {
         UUID var4 = var0.method_5667();
         tickFenceCleanup(var0, var1, var4, var2);
         if (var2 < PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L) || !tickFencePenEscape(var0, var1, var4, var2)) {
            if (var2 < PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L) || !tickBambooNavigation(var0, var1, var4, var2)) {
               if (!BoryaFollowHelper.isStayMode(var0)
                  && var0.method_5968() == null
                  && !var0.method_6113()
                  && !var0.method_5765()
                  && !ElytraFlightHelper.isFlying(var0)
                  && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
                  if (var2 >= PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L)) {
                     class_2338 var5 = var0.method_24515();
                     if (var1.method_8477(var5) && !var0.method_5771()) {
                        class_2680 var6 = var1.method_8320(var5);
                        class_2680 var7 = var1.method_8320(var5.method_10084());
                        boolean var8 = !var6.method_26215() && !var6.method_26220(var1, var5).method_1110() && !isAnyClimbable(var6) && !isBamboo(var6);
                        boolean var9 = !var7.method_26215()
                           && !var7.method_26220(var1, var5.method_10084()).method_1110()
                           && !isAnyClimbable(var7)
                           && !isBamboo(var7);
                        if (var0.method_5757() || var8 || var9) {
                           if (var9 && canHonestlyDigPitBlock(var0, var1, var5.method_10084(), var7)) {
                              var0.method_6104(class_1268.field_5808);
                              var1.method_8651(var5.method_10084(), true, var0);
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                              return;
                           }

                           if (var8 && canHonestlyDigPitBlock(var0, var1, var5, var6)) {
                              var0.method_6104(class_1268.field_5808);
                              var1.method_8651(var5, true, var0);
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                              return;
                           }

                           class_2338 var10 = findDryShoreNear(var1, var5, 2);
                           if (var10 != null && !var10.equals(var5)) {
                              var0.method_5784(
                                 class_1313.field_6308,
                                 new class_243(
                                    (var10.method_10263() + 0.5 - var0.method_23317()) * 0.55,
                                    Math.max(0.0, (var10.method_10264() - var0.method_23318()) * 0.55),
                                    (var10.method_10260() + 0.5 - var0.method_23321()) * 0.55
                                 )
                              );
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                              return;
                           }
                        }
                     }

                     class_3222 var12 = resolveOwnerOrNearestInLevel(var0, var1, 28.0);
                     double var47;
                     double var48;
                     double var49;
                     if (var12 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var12.method_23318() - var0.method_23318() >= 1.25)) {
                        if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
                           PIT_STUCK_STATE.remove(var4);
                           return;
                        }

                        HomeMemory.Дом var13 = var0.дом().дом();
                        var47 = var13.x();
                        var48 = var13.низ() + 1.0;
                        var49 = var13.z();
                     } else {
                        var47 = var12.method_23317();
                        var48 = var12.method_23318();
                        var49 = var12.method_23321();
                     }

                     double var50 = var48 - var0.method_23318();
                     double var15 = Math.hypot(var47 - var0.method_23317(), var49 - var0.method_23321());
                     if (!(var50 > 18.0) && !(var15 > 28.0) && (!(var50 < 1.15) || !(var15 < 3.0))) {
                        class_2338 var17 = var0.method_24515();
                        if (var1.method_8477(var17) && !isAnyClimbable(var1.method_8320(var17)) && !isAnyClimbable(var1.method_8320(var17.method_10084()))) {
                           class_2350 var18 = class_2350.method_10142(var47 - var0.method_23317(), 0.0, var49 - var0.method_23321());
                           if (var18.method_10166().method_10178()) {
                              var18 = class_2350.field_11043;
                           }

                           class_2338 var19 = var17.method_10093(var18);
                           boolean var20 = !isBamboo(var1.method_8320(var19)) && !var1.method_8320(var19).method_26220(var1, var19).method_1110();
                           boolean var21 = !isBamboo(var1.method_8320(var19.method_10084()))
                              && !var1.method_8320(var19.method_10084()).method_26220(var1, var19.method_10084()).method_1110();
                           boolean var22 = !isBamboo(var1.method_8320(var19.method_10086(2)))
                              && !var1.method_8320(var19.method_10086(2)).method_26220(var1, var19.method_10086(2)).method_1110();
                           boolean var23 = var20 && (var21 || var22);
                           boolean var24 = !var20 && var21 && var15 >= 3.0;
                           int var25 = 0;

                           for (class_2350 var27 : class_2353.field_11062) {
                              class_2338 var28 = var17.method_10093(var27);
                              boolean var29 = !isBamboo(var1.method_8320(var28)) && !var1.method_8320(var28).method_26220(var1, var28).method_1110();
                              boolean var30 = !isBamboo(var1.method_8320(var28.method_10084()))
                                 && !var1.method_8320(var28.method_10084()).method_26220(var1, var28.method_10084()).method_1110();
                              boolean var31 = !isBamboo(var1.method_8320(var28.method_10086(2)))
                                 && !var1.method_8320(var28.method_10086(2)).method_26220(var1, var28.method_10086(2)).method_1110();
                              if (var29 && var30 || var29 && var31) {
                                 var25++;
                              }
                           }

                           boolean var51 = var50 >= 1.15 && (var25 >= 2 || var23 || var20);
                           boolean var52 = (var23 || var24) && var15 >= 3.0;
                           if (!var51 && !var52) {
                              PIT_STUCK_STATE.remove(var4);
                           } else {
                              double[] var53 = PIT_STUCK_STATE.get(var4);
                              if (var53 == null
                                 || Math.abs(var0.method_23318() - var53[0]) > 0.65
                                 || var53.length >= 4 && Math.hypot(var0.method_23317() - var53[2], var0.method_23321() - var53[3]) > 0.95
                                 || var2 - (long)var53[1] > 140L) {
                                 PIT_STUCK_STATE.put(var4, new double[]{var0.method_23318(), var2, var0.method_23317(), var0.method_23321()});
                              } else if (var2 - (long)var53[1] >= 24L) {
                                 class_2338 var54 = var17;
                                 class_2338 var55 = var17.method_10086(2);
                                 class_2338 var56 = var17.method_10086(3);
                                 boolean var32 = var1.method_8320(var17.method_10084()).method_26220(var1, var17.method_10084()).method_1110()
                                    && var1.method_8320(var55).method_26220(var1, var55).method_1110()
                                    && (var50 <= 2.3 || var1.method_8320(var56).method_26220(var1, var56).method_1110());
                                 class_2680 var33 = var1.method_8320(var54);
                                 boolean var34 = var33.method_26215() || BoryaFoliageHelper.canReplaceForPillarOrWood(var33);
                                 if (var50 >= 1.15 && var32 && var34 && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var54, true)) {
                                    class_2680 var35 = consumeOnePitPillarBlock(var0);
                                    if (var35 != null) {
                                       if (!var33.method_26215()) {
                                          var1.method_8651(var54, true, var0);
                                       }

                                       var0.method_5859(var54.method_10263() + 0.5, var54.method_10264() + 1.05, var54.method_10260() + 0.5);
                                       var0.method_18800(0.0, 0.22, 0.0);
                                       var0.field_6037 = true;
                                       var0.field_6017 = 0.0F;
                                       var1.method_8652(var54, var35, 3);
                                       var0.method_6104(class_1268.field_5808);
                                       class_2498 var58 = var35.method_26231();
                                       var1.method_8396(null, var54, var58.method_10598(), class_3419.field_15245, 0.75F, 0.95F);
                                       PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                                       PIT_STUCK_STATE.put(var4, new double[]{var0.method_23318(), var2 - 16.0, var0.method_23317(), var0.method_23321()});
                                       return;
                                    }
                                 }

                                 class_2350[] var57 = new class_2350[]{var18, var18.method_10170(), var18.method_10160(), var18.method_10153()};

                                 for (class_2350 var39 : var57) {
                                    if (!var39.method_10166().method_10178()) {
                                       class_2338 var40 = var17.method_10093(var39);
                                       class_2338[] var41 = var50 >= 0.85
                                          ? new class_2338[]{var40.method_10084(), var40.method_10086(2)}
                                          : new class_2338[]{var40.method_10084(), var40};

                                       for (class_2338 var45 : var41) {
                                          class_2680 var46 = var1.method_8320(var45);
                                          if (!var46.method_26215()
                                             && !var46.method_26220(var1, var45).method_1110()
                                             && canHonestlyDigPitBlock(var0, var1, var45, var46)) {
                                             var0.method_5988()
                                                .method_6230(var45.method_10263() + 0.5, var45.method_10264() + 0.5, var45.method_10260() + 0.5, 40.0F, 40.0F);
                                             var0.method_6104(class_1268.field_5808);
                                             var1.method_8651(var45, true, var0);
                                             PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                                             return;
                                          }
                                       }

                                       if (!var1.method_8320(var40).method_26220(var1, var40).method_1110()
                                          && var1.method_8320(var40.method_10084()).method_26220(var1, var40.method_10084()).method_1110()
                                          && var1.method_8320(var40.method_10086(2)).method_26220(var1, var40.method_10086(2)).method_1110()
                                          && var1.method_8316(var40.method_10084()).method_15769()) {
                                          double var59 = var40.method_10263() + 0.5 - var0.method_23317();
                                          double var60 = var40.method_10260() + 0.5 - var0.method_23321();
                                          var0.method_18800(var59 * 0.34, 0.44, var60 * 0.34);
                                          var0.field_6037 = true;
                                          PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                                          return;
                                       }
                                    }
                                 }
                              }
                           }
                        } else {
                           PIT_STUCK_STATE.remove(var4);
                        }
                     } else {
                        PIT_STUCK_STATE.remove(var4);
                     }
                  }
               } else {
                  PIT_STUCK_STATE.remove(var4);
               }
            }
         }
      }
   }

   private static class_2680 consumeOnePitPillarBlock(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return null;
      }

      class_1792[] var2 = new class_1792[]{
         class_1802.field_8831,
         class_1802.field_20412,
         class_1802.field_29025,
         class_1802.field_8328,
         class_1802.field_22000,
         class_1802.field_23843,
         class_1802.field_21999,
         class_1802.field_20399,
         class_1802.field_20407,
         class_1802.field_20401,
         class_1802.field_20394,
         class_1802.field_27021,
         class_1802.field_20391,
         class_1802.field_20384,
         class_1802.field_8118,
         class_1802.field_8113,
         class_1802.field_8191,
         class_1802.field_42687,
         class_1802.field_8404,
         class_1802.field_8651,
         class_1802.field_8842
      };

      for (class_1792 var6 : var2) {
         for (int var7 = 0; var7 < var1.method_5439(); var7++) {
            class_1799 var8 = var1.method_5438(var7);
            if (!var8.method_7960() && var8.method_31574(var6) && var8.method_7909() instanceof class_1747 var9) {
               var8.method_7934(1);
               if (var8.method_7960()) {
                  var1.method_5447(var7, class_1799.field_8037);
               }

               var1.method_5431();
               return var9.method_7711().method_9564();
            }
         }
      }

      return null;
   }

   private static boolean canHonestlyDigPitBlock(BoryaEntity var0, class_3218 var1, class_2338 var2, class_2680 var3) {
      if (var3 == null || var3.method_26215() || var3.method_26214(var1, var2) < 0.0F || var3.method_26214(var1, var2) > 5.0F) {
         return false;
      }

      if (!TargetedMineLogic.isProtectedHouseBlock(var1, var0, var2, true) && !BoryaModCompatHelper.isProtectedModdedBlock(var3)) {
         boolean var4 = var3.method_26164(class_3481.field_29822)
            || var3.method_26164(class_3481.field_15466)
            || var3.method_26164(class_3481.field_29823)
            || var3.method_27852(class_2246.field_10255)
            || var3.method_27852(class_2246.field_10460)
            || var3.method_26164(class_3481.field_15503)
            || var3.method_26164(class_3481.field_25806)
            || var3.method_26164(class_3481.field_25807)
            || var3.method_27852(class_2246.field_10114)
            || var3.method_27852(class_2246.field_22090)
            || var3.method_27852(class_2246.field_22120)
            || var3.method_27852(class_2246.field_22113)
            || var3.method_27852(class_2246.field_10541)
            || var3.method_27852(class_2246.field_22115)
            || var3.method_27852(class_2246.field_29032)
            || var3.method_27852(class_2246.field_10092)
            || var3.method_27852(class_2246.field_10445)
            || var3.method_27852(class_2246.field_29031)
            || var3.method_27852(class_2246.field_9979)
            || var3.method_27852(class_2246.field_10344)
            || var3.method_26164(class_3481.field_36265)
            || var3.method_27852(class_2246.field_10491)
            || var3.method_27852(class_2246.field_37576)
            || var3.method_27852(class_2246.field_10295)
            || var3.method_27852(class_2246.field_10225);
         if (!var4) {
            return false;
         }

         if (!var3.method_29291()) {
            return true;
         }

         if (var0.method_6047().method_7951(var3)) {
            return true;
         }

         class_1263 var5 = var0.bag();
         if (var5 != null) {
            for (int var6 = 0; var6 < var5.method_5439(); var6++) {
               if (var5.method_5438(var6).method_7951(var3)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static class_2338 findBestTopLedge(class_3218 var0, class_2338 var1, double var2, double var4) {
      class_2338 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (class_2350 var10 : class_2353.field_11062) {
         for (int var11 = 1; var11 >= 0; var11--) {
            class_2338 var12 = var1.method_10093(var10).method_10086(var11);
            if (var0.method_8477(var12)
               && var0.method_8316(var12).method_15769()
               && var0.method_8320(var12).method_26220(var0, var12).method_1110()
               && var0.method_8320(var12.method_10084()).method_26220(var0, var12.method_10084()).method_1110()
               && var0.method_8320(var12.method_10074()).method_26206(var0, var12.method_10074(), class_2350.field_11036)) {
               double var13 = var12.method_10263() + 0.5 - var2;
               double var15 = var12.method_10260() + 0.5 - var4;
               double var17 = var13 * var13 + var15 * var15;
               if (var17 < var7) {
                  var7 = var17;
                  var6 = var12.method_10062();
               }
               break;
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      int[][] var22 = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

      for (int[] var26 : var22) {
         for (int var14 = 1; var14 >= 0; var14--) {
            class_2338 var27 = var1.method_10069(var26[0], var14, var26[1]);
            if (var0.method_8477(var27)
               && var0.method_8316(var27).method_15769()
               && var0.method_8320(var27).method_26220(var0, var27).method_1110()
               && var0.method_8320(var27.method_10084()).method_26220(var0, var27.method_10084()).method_1110()
               && var0.method_8320(var27.method_10074()).method_26206(var0, var27.method_10074(), class_2350.field_11036)) {
               double var16 = var27.method_10263() + 0.5 - var2;
               double var18 = var27.method_10260() + 0.5 - var4;
               double var20 = var16 * var16 + var18 * var18;
               if (var20 < var7) {
                  var7 = var20;
                  var6 = var27.method_10062();
               }
               break;
            }
         }
      }

      return var6;
   }

   private static class_2338 findPreferredClimbBase(class_3218 var0, class_2338 var1, class_2338 var2, boolean var3) {
      if (var1 != null && var2 != null) {
         int var4 = var1.method_10263();
         int var5 = var1.method_10260();
         class_2338 var6 = null;
         int var7 = Integer.MAX_VALUE;

         for (int var8 = -2; var8 <= 3; var8++) {
            int var9 = var2.method_10264() + var8;
            class_2338 var10 = new class_2338(var4, var9, var5);
            if (var0.method_8477(var10) && isClimbable(var0.method_8320(var10), var3)) {
               int var11 = Math.abs(var8);
               if (var11 < var7) {
                  var7 = var11;
                  var6 = var10;
               }
            }
         }

         if (var6 != null) {
            return var6;
         }

         class_2338 var12 = var1.method_10062();

         for (int var13 = 0; var13 < 24; var13++) {
            class_2338 var14 = var12.method_10074();
            if (!var0.method_8477(var14) || !isClimbable(var0.method_8320(var14), var3)) {
               break;
            }

            var12 = var14;
         }

         return isClimbable(var0.method_8320(var12), var3) ? var12 : null;
      } else {
         return null;
      }
   }

   private static class_2338 findDownwardLadderTop(class_3218 var0, class_2338 var1, int var2, double var3, double var5, boolean var7) {
      class_2338 var8 = null;
      double var9 = Double.MAX_VALUE;
      class_2339 var11 = new class_2339();
      int var12 = var1.method_10263();
      int var13 = var1.method_10264();
      int var14 = var1.method_10260();

      for (int var15 = -var2; var15 <= var2; var15++) {
         for (int var16 = -var2; var16 <= var2; var16++) {
            for (int var17 = -2; var17 <= 1; var17++) {
               int var18 = var13 + var17;
               var11.method_10103(var12 + var15, var18, var14 + var16);
               if (var0.method_8477(var11) && isClimbable(var0.method_8320(var11), var7)) {
                  var11.method_33098(var18 - 1);
                  if (isClimbable(var0.method_8320(var11), var7)) {
                     var11.method_33098(var18);
                     double var19 = var11.method_10262(var1);
                     double var21 = (var11.method_10263() + 0.5 - var3) * (var11.method_10263() + 0.5 - var3)
                        + (var11.method_10260() + 0.5 - var5) * (var11.method_10260() + 0.5 - var5);
                     double var23 = var19 + var21 * 0.2;
                     if (var23 < var9) {
                        var9 = var23;
                        var8 = var11.method_10062();
                     }
                  }
               }
            }
         }
      }

      return var8;
   }

   private static boolean isClimbStalled(UUID var0, double var1, long var3) {
      double[] var5 = CLIMB_PROGRESS.get(var0);
      if (var5 == null || var3 - (long)var5[1] > 90L) {
         CLIMB_PROGRESS.put(var0, new double[]{var1, var3});
         return false;
      } else if (Math.abs(var1 - var5[0]) >= 0.45) {
         var5[0] = var1;
         var5[1] = var3;
         return false;
      } else if (var3 - (long)var5[1] >= 65L) {
         CLIMB_PROGRESS.remove(var0);
         return true;
      } else {
         return false;
      }
   }

   private static boolean isLadderOrScaffold(class_2680 var0) {
      return var0 != null && !var0.method_26215() ? var0.method_27852(class_2246.field_9983) || var0.method_27852(class_2246.field_16492) : false;
   }

   private static boolean isWildVine(class_2680 var0) {
      return var0 != null && !var0.method_26215()
         ? var0.method_27852(class_2246.field_10597)
            || var0.method_27852(class_2246.field_22123)
            || var0.method_27852(class_2246.field_22124)
            || var0.method_27852(class_2246.field_23078)
            || var0.method_27852(class_2246.field_23079)
            || var0.method_27852(class_2246.field_28675)
            || var0.method_27852(class_2246.field_28676)
         : false;
   }

   private static class_2338 findBestNonVineFloorToward(class_3218 var0, class_2338 var1, double var2, double var4) {
      class_2338 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int var9 = -2; var9 <= 2; var9++) {
         for (int var10 = -2; var10 <= 2; var10++) {
            if (var9 != 0 || var10 != 0) {
               for (int var11 = 1; var11 >= -1; var11--) {
                  class_2338 var12 = var1.method_10069(var9, var11, var10);
                  if (var0.method_8477(var12)) {
                     class_2680 var13 = var0.method_8320(var12);
                     class_2680 var14 = var0.method_8320(var12.method_10084());
                     if (!isWildVine(var13)
                        && !isWildVine(var14)
                        && !isLadderOrScaffold(var13)
                        && var13.method_26220(var0, var12).method_1110()
                        && var14.method_26220(var0, var12.method_10084()).method_1110()
                        && var0.method_8316(var12).method_15769()
                        && var0.method_8320(var12.method_10074()).method_26206(var0, var12.method_10074(), class_2350.field_11036)) {
                        double var15 = var12.method_10263() + 0.5 - var2;
                        double var17 = var12.method_10260() + 0.5 - var4;
                        double var19 = var15 * var15 + var17 * var17 + (var9 * var9 + var10 * var10) * 0.6;
                        if (var19 < var7) {
                           var7 = var19;
                           var6 = var12.method_10062();
                        }
                        break;
                     }
                  }
               }
            }
         }
      }

      return var6 != null ? var6 : findNearestNonVineFloor(var0, var1);
   }

   private static class_2338 findNearestNonVineFloor(class_3218 var0, class_2338 var1) {
      for (class_2350 var3 : class_2353.field_11062) {
         for (int var4 = 0; var4 >= -1; var4--) {
            class_2338 var5 = var1.method_10093(var3).method_10086(var4);
            if (var0.method_8477(var5)) {
               class_2680 var6 = var0.method_8320(var5);
               class_2680 var7 = var0.method_8320(var5.method_10084());
               if (!isWildVine(var6)
                  && !isLadderOrScaffold(var6)
                  && var6.method_26220(var0, var5).method_1110()
                  && var7.method_26220(var0, var5.method_10084()).method_1110()
                  && var0.method_8316(var5).method_15769()
                  && var0.method_8320(var5.method_10074()).method_26206(var0, var5.method_10074(), class_2350.field_11036)) {
                  return var5.method_10062();
               }
            }
         }
      }

      return null;
   }

   private static boolean isClimbable(class_2680 var0) {
      return isLadderOrScaffold(var0);
   }

   private static boolean isClimbable(class_2680 var0, boolean var1) {
      return var1 ? isAnyClimbable(var0) : isLadderOrScaffold(var0);
   }

   private static class_2338 findUpwardLadderBase(class_3218 var0, class_2338 var1, int var2, double var3, double var5, boolean var7, boolean var8) {
      class_2338 var9 = null;
      double var10 = Double.MAX_VALUE;
      class_2339 var12 = new class_2339();
      int var13 = var1.method_10263();
      int var14 = var1.method_10264();
      int var15 = var1.method_10260();

      for (int var16 = -var2; var16 <= var2; var16++) {
         for (int var17 = -var2; var17 <= var2; var17++) {
            for (int var18 = -2; var18 <= 3; var18++) {
               int var19 = var14 + var18;
               var12.method_10103(var13 + var16, var19, var15 + var17);
               if (var0.method_8477(var12)) {
                  class_2680 var20 = var0.method_8320(var12);
                  if (isClimbable(var20, var7)) {
                     var12.method_33098(var19 + 1);
                     boolean var21 = isClimbable(var0.method_8320(var12), var7);
                     var12.method_33098(var19);
                     if (var21 || var8 && findBestTopLedge(var0, var12, var3, var5) != null) {
                        double var22 = var12.method_10262(var1);
                        double var24 = (var12.method_10263() + 0.5 - var3) * (var12.method_10263() + 0.5 - var3)
                           + (var12.method_10260() + 0.5 - var5) * (var12.method_10260() + 0.5 - var5);
                        double var26 = isWildVine(var20) ? 1.25 : 0.0;
                        double var28 = var22 + var24 * 0.2 + var26;
                        if (var28 < var10) {
                           var10 = var28;
                           var9 = var12.method_10062();
                        }
                     }
                  }
               }
            }
         }
      }

      return var9;
   }

   private static void tickFairCaveRescue(BoryaEntity var0, class_3218 var1, long var2) {
      if (!ElytraFlightHelper.isFlying(var0) && var0.method_5968() == null && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой()) {
            BoryaCaveEscapeHelper.CallRescue var4 = PENDING_CALL_RESCUE.get(var0.method_5667());
            if (var4 != null) {
               class_3222 var5 = var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var4.playerUuid) : null;
               if (var5 == null || !var5.method_5805() || var5.method_37908() != var1) {
                  PENDING_CALL_RESCUE.remove(var0.method_5667());
               } else if (var2 >= var4.triggerAtTick) {
                  PENDING_CALL_RESCUE.remove(var0.method_5667());
                  double var6 = var0.method_5858(var5);
                  boolean var8 = Math.sqrt(var4.startDistSq) - Math.sqrt(var6) >= 5.0;
                  if (!var8 && var6 > 144.0 && isPlayerSafeForRescue(var1, var5)) {
                     performFairCaveRescue(var0, var1, var5, var2, 1200L);
                     return;
                  }
               }
            }

            if (BoryaFollowHelper.isFollowingPlayer(var0) && !AddonBoryaState.hasAnyOrder(var0)) {
               if (var2 >= RESCUE_COOLDOWN.getOrDefault(var0.method_5667(), 0L)) {
                  class_3222 var12 = resolveOwnerOrNearestInLevel(var0, var1, 220.0);
                  if (var12 != null && isPlayerSafeForRescue(var1, var12)) {
                     double var13 = var0.method_5858(var12);
                     double var14 = var12.method_23318() - var0.method_23318();
                     boolean var10 = !var1.method_8311(var0.method_24515().method_10084()) || var14 >= 9.0;
                     if (var10 && (!(var13 < 196.0) || !(var14 < 9.0))) {
                        BoryaCaveEscapeHelper.StuckTrack var11 = STUCK_TRACK.computeIfAbsent(var0.method_5667(), var4x -> {
                           BoryaCaveEscapeHelper.StuckTrack var5x = new BoryaCaveEscapeHelper.StuckTrack();
                           var5x.bestDistSq = var13;
                           var5x.lastProgressTick = var2;
                           return var5x;
                        });
                        if (Math.sqrt(var11.bestDistSq) - Math.sqrt(var13) >= 3.0) {
                           var11.bestDistSq = var13;
                           var11.lastProgressTick = var2;
                        } else {
                           if (var13 < var11.bestDistSq) {
                              var11.bestDistSq = var13;
                           }

                           if (var2 - var11.lastProgressTick >= 240L) {
                              STUCK_TRACK.remove(var0.method_5667());
                              performFairCaveRescue(var0, var1, var12, var2, 900L);
                           }
                        }
                     } else {
                        STUCK_TRACK.remove(var0.method_5667());
                     }
                  }
               }
            } else {
               STUCK_TRACK.remove(var0.method_5667());
            }
         } else {
            STUCK_TRACK.remove(var0.method_5667());
            PENDING_CALL_RESCUE.remove(var0.method_5667());
         }
      }
   }

   private static boolean isPlayerSafeForRescue(class_3218 var0, class_3222 var1) {
      if (var1 == null || !var1.method_5805() || var1.method_7325()) {
         return false;
      }

      if (var1.method_24828() && !var1.method_6128() && !var1.method_5771() && !var1.method_5809() && var1.field_6235 <= 0) {
         int var2 = var1.field_6012 - var1.method_6117();
         if (var1.method_6117() > 0 && var2 >= 0 && var2 < 120) {
            return false;
         }

         List var3 = var0.method_8390(
            class_1588.class, var1.method_5829().method_1014(7.0), var1x -> var1x != null && var1x.method_5805() && var1x.method_5968() == var1
         );
         return var3.isEmpty();
      } else {
         return false;
      }
   }

   private static void performFairCaveRescue(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3, long var5) {
      if (!CoreBugFixHooks.isAutoTeleportDisabled(var0, var2)) {
         class_2338 var7 = findSafeStandNear(var1, var2.method_24515());
         if (var7 != null) {
            RESCUE_COOLDOWN.put(var0.method_5667(), var3 + var5);

            try {
               var0.stop();
            } catch (Throwable var9) {
            }

            var0.method_5942().method_6340();
            var0.method_5859(var7.method_10263() + 0.5, var7.method_10264() + 0.05, var7.method_10260() + 0.5);
            var0.field_6017 = 0.0F;
            CoreBugFixHooks.onBoryaTeleportedCleanup(var0, var1);
            var1.method_14199(class_2398.field_11204, var7.method_10263() + 0.5, var7.method_10264() + 0.6, var7.method_10260() + 0.5, 10, 0.3, 0.3, 0.3, 0.03);
            var1.method_8396(null, var7, class_3417.field_14589, class_3419.field_15254, 0.75F, 1.1F);
            AddonSpeech.speakExact(var0, "Фух, еле выбрался из этой шахты по обходному ходу! Больше не отстаю!", "радость", 9, null, var2.method_33571());
         }
      }
   }

   private static class_2338 findSafeStandNear(class_3218 var0, class_2338 var1) {
      for (int var2 = 2; var2 <= 4; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -2; var5 <= 2; var5++) {
                     class_2338 var6 = var1.method_10069(var3, var5, var4);
                     if (var0.method_8477(var6)
                        && (!class_1937.field_25180.equals(var0.method_27983()) || var6.method_10264() < 123)
                        && var0.method_8316(var6).method_15769()
                        && var0.method_8316(var6.method_10074()).method_15769()
                        && var0.method_8320(var6).method_26220(var0, var6).method_1110()
                        && var0.method_8320(var6.method_10084()).method_26220(var0, var6.method_10084()).method_1110()) {
                        class_2680 var7 = var0.method_8320(var6.method_10074());
                        if ((!class_1937.field_25180.equals(var0.method_27983()) || var6.method_10264() < 120 || !var7.method_27852(class_2246.field_9987))
                           && var7.method_26206(var0, var6.method_10074(), class_2350.field_11036)
                           && !var7.method_27852(class_2246.field_10092)
                           && !var7.method_27852(class_2246.field_10029)) {
                           return var6.method_10062();
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static class_3222 resolveOwnerOrNearestInLevel(BoryaEntity var0, class_3218 var1, double var2) {
      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var0);
      MinecraftServer var5 = var1.method_8503();
      if (var4 != null && var5 != null) {
         class_3222 var13 = var5.method_3760().method_14602(var4);
         return var13 != null && var13.method_5805() && !var13.method_7325() && var13.method_37908() == var1 && var13.method_5858(var0) <= var2 * var2
            ? var13
            : null;
      }

      class_3222 var6 = null;
      double var7 = var2 * var2;

      for (class_3222 var10 : var1.method_18456()) {
         if (var10 != null && var10.method_5805() && !var10.method_7325()) {
            double var11 = var10.method_5858(var0);
            if (var11 < var7) {
               var7 = var11;
               var6 = var10;
            }
         }
      }

      return var6;
   }

   private static final class CallRescue {
      final UUID playerUuid;
      final double startDistSq;
      final long triggerAtTick;

      CallRescue(UUID var1, double var2, long var4) {
         this.playerUuid = var1;
         this.startDistSq = var2;
         this.triggerAtTick = var4;
      }
   }

   private static final class ClimbGoal {
      final double x;
      final double y;
      final double z;
      final boolean explicitVineAllowed;
      final class_2338 preferredColumn;
      long expiresTick;

      ClimbGoal(double var1, double var3, double var5, long var7) {
         this(var1, var3, var5, var7, false, null);
      }

      ClimbGoal(double var1, double var3, double var5, long var7, boolean var9, class_2338 var10) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
         this.expiresTick = var7;
         this.explicitVineAllowed = var9;
         this.preferredColumn = var10;
      }
   }

   private static final class DownedReviveState {
      int progressTicks = 0;
      int targetTicks = 900;
      boolean hasTotem = false;
      boolean announced = false;
   }

   private static final class PendingFenceRestore {
      final class_2338 pos;
      final class_2680 state;
      final long brokenTick;

      PendingFenceRestore(class_2338 var1, class_2680 var2, long var3) {
         this.pos = var1;
         this.state = var2;
         this.brokenTick = var3;
      }
   }

   private static final class StuckTrack {
      double bestDistSq = Double.MAX_VALUE;
      long lastProgressTick = 0L;
   }

   private static final class TempFenceStep {
      final class_2338 pos;
      final class_2680 state;
      final class_1799 refundStack;
      final long placedTick;

      TempFenceStep(class_2338 var1, class_2680 var2, class_1799 var3, long var4) {
         this.pos = var1;
         this.state = var2;
         this.refundStack = var3;
         this.placedTick = var4;
      }
   }
}
