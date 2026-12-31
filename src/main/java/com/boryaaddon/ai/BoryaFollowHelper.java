package com.boryaaddon.ai;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_11;
import net.minecraft.class_2246;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_9;
import net.minecraft.class_2338.class_2339;

public final class BoryaFollowHelper {
   private static final Set<UUID> EXPLICIT_FOLLOW = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> RESET_FOLLOW_REST = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, BoryaFollowHelper.FollowWatch> FOLLOW_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> INTENTIONAL_SWIM_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_PARKOUR_HOP_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_WATER_PLAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ICE_LAND_BRAKE_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SEA_GRUMBLE_TICK = new ConcurrentHashMap<>();
   private static final Map<class_2338, Long> OPENED_IRON_DOORS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaFollowHelper.ComeHereHold> COME_HERE_HOLDS = new ConcurrentHashMap<>();
   private static final String[] COME_HERE_HOLD_LINES = new String[]{
      "Понял, спешу к тебе!", "Иду-иду! Уже бегу вставать туда!", "Уже рядом, бегу!", "Есть! Сейчас подойду и встану тут!"
   };
   private static final String[] SEA_SWIM_GRUMBLE_LINES = new String[]{
      "Брр, холодная вода! Ни мостика, ни льдинки рядом — приходится плыть!",
      "Фу, я же кот, я воду терпеть не могу! Зачем ты в это море полез?!",
      "Вся шерсть насквозь мокрая... плыву уже, плыву!",
      "Ох, лапы сводит! Не люблю плавать, но тебя одного не брошу!",
      "Мяу, мокро и холодно! Давай поскорее на сушу!"
   };

   public static boolean isIntentionalSwimActive(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = INTENTIONAL_SWIM_UNTIL.get(var0.method_5667());
      return var3 != null && var1 <= var3;
   }

   public static boolean isParkourHopActive(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = NEXT_PARKOUR_HOP_TICK.get(var0.method_5667());
      return var3 != null && var1 <= var3 + 6L;
   }

   private BoryaFollowHelper() {
   }

   public static void clearAll() {
      EXPLICIT_FOLLOW.clear();
      RESET_FOLLOW_REST.clear();
      FOLLOW_WATCH.clear();
      INTENTIONAL_SWIM_UNTIL.clear();
      NEXT_PARKOUR_HOP_TICK.clear();
      NEXT_WATER_PLAN_TICK.clear();
      ICE_LAND_BRAKE_UNTIL.clear();
      NEXT_SEA_GRUMBLE_TICK.clear();
      OPENED_IRON_DOORS.clear();
      COME_HERE_HOLDS.clear();
   }

   public static void onBoryaRemoved(UUID var0) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0);
         RESET_FOLLOW_REST.remove(var0);
         FOLLOW_WATCH.remove(var0);
         INTENTIONAL_SWIM_UNTIL.remove(var0);
         NEXT_PARKOUR_HOP_TICK.remove(var0);
         NEXT_WATER_PLAN_TICK.remove(var0);
         ICE_LAND_BRAKE_UNTIL.remove(var0);
         NEXT_SEA_GRUMBLE_TICK.remove(var0);
         COME_HERE_HOLDS.remove(var0);
      }
   }

   public static boolean consumeFollowRestReset(BoryaEntity var0) {
      return var0 != null && RESET_FOLLOW_REST.remove(var0.method_5667());
   }

   public static boolean isStayMode(BoryaEntity var0) {
      return var0 != null && BoryaSmartBrain.isExplicitStayMode(var0);
   }

   public static boolean isExplicitFollow(BoryaEntity var0) {
      return var0 != null && EXPLICIT_FOLLOW.contains(var0.method_5667());
   }

   private static boolean isFollowTask(Task var0) {
      return var0 != null && ("Follow".equals(var0.getClass().getSimpleName()) || "ходить за мной".equals(var0.name()));
   }

   public static boolean isFollowingPlayer(BoryaEntity var0) {
      if (var0 != null && !isStayMode(var0)) {
         if (EXPLICIT_FOLLOW.contains(var0.method_5667())) {
            return true;
         } else {
            return var0.switched("ходить за мной") ? true : var0.tasks() != null && isFollowTask(var0.tasks().current());
         }
      } else {
         return false;
      }
   }

   public static void onFollowStarted(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         EXPLICIT_FOLLOW.add(var0.method_5667());
         RESET_FOLLOW_REST.add(var0.method_5667());
         FOLLOW_WATCH.remove(var0.method_5667());
         var0.flip("ходить за мной", true);
      }
   }

   public static void startFollowReliably(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         PortalAndDimensionHelper.suppressPortalForSameDimFollow(var0, var1.method_8510(), 240L);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         cancelComeHereHold(var0);
         if (var0.method_5765()) {
            var0.method_5848();
         }

         if (var0.method_5740() && !ElytraFlightHelper.isFlying(var0)) {
            var0.method_5875(false);
         }

         if (var0.method_5968() != null && var0.method_5858(var0.method_5968()) > 25.0) {
            var0.method_5980(null);
         }

         if (var0.tasks() != null && var0.tasks().current() != null) {
            String var4 = var0.tasks().current().getClass().getSimpleName();
            if (!"Fight".equals(var4) && !"Foe".equals(var4) && !"Faint".equals(var4) && !"Fallen".equals(var4)) {
               try {
                  var0.tasks().прервать(var0, "иди за мной");
               } catch (Throwable var8) {
               }
            }
         }

         onFollowStarted(var0);

         try {
            var0.stop();
         } catch (Throwable var7) {
         }

         try {
            var0.method_5942().method_6340();
            PortalAndDimensionHelper.stepOutOfPortalToward(var0, var1, var2.method_19538());
            var0.sendTo(var2.method_24515());
            var0.method_5942().method_6335(var2, 1.22);
         } catch (Throwable var6) {
         }

         if (var3) {
            String[] var9 = new String[]{
               "Есть! Бегу прямо за тобой, не отстану!",
               "Понял, иду следом!",
               "Погнали! Я прямо за спиной!",
               "Уже бегу к тебе, напарник!",
               "За тобой хоть на край света!"
            };
            AddonSpeech.speakExact(var0, var9[var1.method_8409().method_43048(var9.length)], "радость", 9, null, var2.method_33571());
         }
      }
   }

   public static void onClearedStayMode(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmartBrain.setExplicitStayMode(var0, false);
      }
   }

   public static void onSentHome(BoryaEntity var0) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0.method_5667());
         FOLLOW_WATCH.remove(var0.method_5667());
         COME_HERE_HOLDS.remove(var0.method_5667());
         BoryaSmartBrain.setExplicitStayMode(var0, false);
      }
   }

   public static void stopFollowing(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0.method_5667());
         FOLLOW_WATCH.remove(var0.method_5667());
         COME_HERE_HOLDS.remove(var0.method_5667());
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         ElytraFlightHelper.forceLandIfFlying(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, true);
         var0.flip("ходить за мной", false);

         try {
            if (var0.запасБлоков() != null) {
               var0.запасБлоков().отпустил();
            }
         } catch (Throwable var9) {
         }

         if (var0.tasks() != null && isFollowTask(var0.tasks().current())) {
            try {
               var0.tasks().прервать(var0, "не ходи за мной");
            } catch (Throwable var8) {
            }
         }

         try {
            var0.stop();
         } catch (Throwable var7) {
         }

         try {
            var0.method_5942().method_6340();
         } catch (Throwable var6) {
         }

         if (var3 && var2 != null) {
            String[] var4 = new String[]{
               "Хорошо, остаюсь здесь! Займусь пока своими делами.",
               "Понял, не бегу за тобой — подожду тут!",
               "Ладно, побуду на месте. Если что — позови!",
               "Договорились, я тут передохну пока.",
               "Окей, никуда за тобой не иду, я на подхвате!"
            };
            int var5 = var1 != null ? var1.method_8409().method_43048(var4.length) : 0;
            AddonSpeech.speakExact(var0, var4[var5], "спокойно", 3, null, var2.method_33571());
         }
      }
   }

   public static void restoreFollowBeforeTasks(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var1 && var0.method_5805()) {
         if (!isComeHereHoldActive(var0)) {
            if (!isStayMode(var0) && !var0.вПутиДомой()) {
               if (EXPLICIT_FOLLOW.contains(var0.method_5667()) && !var0.switched("ходить за мной")) {
                  if (CoreBugFixHooks.isPhase8ExclusiveActive(var0)
                     || AddonBoryaState.hasAnyOrder(var0)
                     || BoryaOrderController.isExclusiveAddonMovementActive(var0)
                     || var0.method_5968() != null) {
                     return;
                  }

                  String var3 = var0.tasks() != null && var0.tasks().current() != null ? var0.tasks().current().getClass().getSimpleName() : "";
                  if ("Fight".equals(var3) || "Foe".equals(var3) || "Faint".equals(var3) || "Fallen".equals(var3)) {
                     return;
                  }

                  var0.flip("ходить за мной", true);
                  RESET_FOLLOW_REST.add(var0.method_5667());
               }
            } else {
               EXPLICIT_FOLLOW.remove(var0.method_5667());
               if (var0.switched("ходить за мной")) {
                  var0.flip("ходить за мной", false);
               }
            }
         }
      }
   }

   public static boolean isStopFollowChatCommand(String var0) {
      if (var0 == null || var0.isBlank()) {
         return false;
      } else {
         return var0.contains("не стой")
            ? false
            : var0.contains("не иди за мной")
               || var0.contains("не ходи за мной")
               || var0.contains("хватит ходить за мной")
               || var0.contains("отстань")
               || var0.contains("стой тут")
               || var0.contains("жди тут")
               || var0.contains("останься тут")
               || var0.equals("стой")
               || var0.equals("боря стой");
      }
   }

   public static boolean isStartFollowChatCommand(String var0) {
      if (var0 == null || var0.isBlank() || isStopFollowChatCommand(var0)) {
         return false;
      } else {
         return var0.contains("не ")
            ? false
            : var0.contains("иди за мной")
               || var0.contains("ходи за мной")
               || var0.contains("следуй за мной")
               || var0.contains("пошли со мной")
               || var0.contains("пойдём со мной")
               || var0.contains("пойдем со мной")
               || var0.equals("за мной")
               || var0.endsWith(" за мной");
      }
   }

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (isStopFollowChatCommand(var2)) {
         BoryaEntity var4 = BoryaCookingHelper.findNearestBorya(var0, var1, 32.0);
         if (var4 != null && !BoryaCombatHelper.isUnavailable(var4)) {
            stopFollowing(var4, var0, var1, true);
            return true;
         } else {
            return false;
         }
      } else if (isStartFollowChatCommand(var2)) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 48.0);
         if (var3 != null && !var3.погиб() && !var3.вОбмороке()) {
            startFollowReliably(var3, var0, var1, true);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.method_8510();
         if (!OPENED_IRON_DOORS.isEmpty() && var2 % 10L == 0L) {
            tickCloseOpenedIronDoors(var1, var2);
         }

         UUID var4 = var0.method_5667();
         if (!var0.method_5805()) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
         } else if (var0.вПутиДомой()) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
            BoryaSmartBrain.setExplicitStayMode(var0, false);
         } else if (isStayMode(var0)) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
            if (var0.switched("ходить за мной")) {
               var0.flip("ходить за мной", false);
            }

            if (var0.tasks() != null && isFollowTask(var0.tasks().current())) {
               try {
                  var0.tasks().прервать(var0, "не ходи за мной");
               } catch (Throwable var26) {
               }

               try {
                  var0.stop();
               } catch (Throwable var25) {
               }

               try {
                  var0.method_5942().method_6340();
               } catch (Throwable var24) {
               }
            }
         } else if (isComeHereHoldActive(var0)) {
            FOLLOW_WATCH.remove(var4);
         } else {
            if (EXPLICIT_FOLLOW.contains(var4)
               && !var0.switched("ходить за мной")
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.method_6113()
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
               var0.flip("ходить за мной", true);
            }

            if (isFollowingPlayer(var0)
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.method_6113()
               && !var0.method_5765()
               && !ElytraFlightHelper.isFlying(var0)
               && var0.method_5968() == null
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
               if (var2 % 5L != 0L) {
                  Long var28 = ICE_LAND_BRAKE_UNTIL.get(var4);
                  if (var28 != null) {
                     if (var2 > var28) {
                        ICE_LAND_BRAKE_UNTIL.remove(var4);
                     } else if (var0.method_24828() && !var0.method_5799()) {
                        class_243 var29 = var0.method_18798();
                        if (var29.field_1352 * var29.field_1352 + var29.field_1350 * var29.field_1350 > 0.01) {
                           var0.method_18800(var29.field_1352 * 0.45, var29.field_1351, var29.field_1350 * 0.45);
                           var0.field_6037 = true;
                        }

                        ICE_LAND_BRAKE_UNTIL.remove(var4);
                     }
                  }
               } else {
                  class_3222 var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 128.0);
                  if (var5 != null && var5.method_5805() && !var5.method_7325()) {
                     double var6 = var0.method_5858(var5);
                     if (var6 <= 22.0) {
                        FOLLOW_WATCH.remove(var4);
                     } else {
                        openNearbyIronDoorForPassage(var0, var1, var2);
                        BoryaFollowHelper.FollowWatch var8 = FOLLOW_WATCH.computeIfAbsent(var4, var1x -> {
                           BoryaFollowHelper.FollowWatch var2x = new BoryaFollowHelper.FollowWatch();
                           var2x.lastX = var0.method_23317();
                           var2x.lastY = var0.method_23318();
                           var2x.lastZ = var0.method_23321();
                           return var2x;
                        });
                        assistRiverCrossing(var0, var1, var5, var2, var8);
                        assistDryParkourGap(var0, var1, var5, var2, var8);
                        double var9 = (var0.method_23317() - var8.lastX) * (var0.method_23317() - var8.lastX)
                           + (var0.method_23318() - var8.lastY) * (var0.method_23318() - var8.lastY)
                           + (var0.method_23321() - var8.lastZ) * (var0.method_23321() - var8.lastZ);
                        if (var9 >= 0.16) {
                           var8.lastX = var0.method_23317();
                           var8.lastY = var0.method_23318();
                           var8.lastZ = var0.method_23321();
                           var8.stillTicks = 0;
                        } else {
                           var8.stillTicks += 5;
                        }

                        int var11 = !var1.method_8311(var0.method_24515().method_10084()) ? 10 : 15;
                        boolean var12 = var0.method_5942().method_6357() && var6 > 25.0 && var8.stillTicks >= 10;
                        if ((var8.stillTicks >= var11 || var12) && var2 - var8.lastNudgeTick >= 15L) {
                           var8.lastNudgeTick = var2;
                           var8.stillTicks = 0;
                           RESET_FOLLOW_REST.add(var4);

                           try {
                              var0.stop();
                              var0.method_5942().method_6340();
                              boolean var13 = false;
                              if (var6 > 225.0) {
                                 double var14 = var5.method_23317() - var0.method_23317();
                                 double var16 = var5.method_23321() - var0.method_23321();
                                 double var18 = Math.hypot(var14, var16);
                                 if (var18 > 1.0) {
                                    double var20 = Math.min(12.0, var18 - 2.0);
                                    class_2338 var22 = class_2338.method_49637(
                                       var0.method_23317() + var14 / var18 * var20, var0.method_23318(), var0.method_23321() + var16 / var18 * var20
                                    );
                                    class_2338 var23 = BoryaBugfixes281Helper.findSafeWaypoint(var1, var22);
                                    if (var23 != null) {
                                       var13 = var0.method_5942()
                                          .method_6337(var23.method_10263() + 0.5, var23.method_10264(), var23.method_10260() + 0.5, 1.24);
                                       if (!var13) {
                                          var13 = var0.sendTo(var23);
                                       }
                                    }
                                 }
                              }

                              if (!var13 && !var0.sendTo(var5.method_24515())) {
                                 var0.method_5942().method_6335(var5, 1.24);
                              }
                           } catch (Throwable var27) {
                           }
                        }
                     }
                  } else {
                     FOLLOW_WATCH.remove(var4);
                  }
               }
            } else {
               FOLLOW_WATCH.remove(var4);
            }
         }
      }
   }

   private static void assistRiverCrossing(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3, BoryaFollowHelper.FollowWatch var5) {
      double var6 = var2.method_23317() - var0.method_23317();
      double var8 = var2.method_23321() - var0.method_23321();
      double var10 = Math.hypot(var6, var8);
      if (!(var10 < 3.5) && !(var10 > 60.0)) {
         boolean var12 = var0.method_5799();
         boolean var13 = var2.method_5799();
         boolean var14 = var12;
         double var15 = var6 / var10;
         double var17 = var8 / var10;
         int var19 = -1;
         if (!var14) {
            int var20 = (int)Math.min(10.0, Math.ceil(var10));
            class_2339 var21 = new class_2339();

            for (int var22 = 1; var22 <= var20; var22++) {
               int var23 = (int)Math.floor(var0.method_23317() + var15 * var22);
               int var24 = (int)Math.floor(var0.method_23321() + var17 * var22);
               int var25 = (int)Math.floor(var0.method_23318());
               var21.method_10103(var23, var25, var24);
               boolean var26 = var1.method_8477(var21) && var1.method_8316(var21).method_15767(class_3486.field_15517);
               if (!var26) {
                  var21.method_10103(var23, var25 - 1, var24);
                  var26 = var1.method_8477(var21) && var1.method_8316(var21).method_15767(class_3486.field_15517);
               }

               if (var26) {
                  var14 = true;
                  var19 = var22;
                  break;
               }
            }
         }

         if (var14) {
            if (!var12 && !var13) {
               try {
                  INTENTIONAL_SWIM_UNTIL.remove(var0.method_5667());
                  var0.вплавь(false);
                  var0.вплавьДо(0L);
               } catch (Throwable var31) {
               }

               int var32 = (int)Math.ceil(var10 * 2.5 + 16.0);
               class_11 var34 = var0.method_5942().method_6345();
               if (isDryPathReachingNear(var1, var34, var2.method_24515(), 16.0) && var34.method_38() <= var32) {
                  return;
               }

               UUID var35 = var0.method_5667();
               boolean var38 = var3 >= NEXT_WATER_PLAN_TICK.getOrDefault(var35, 0L);
               class_2338 var40 = null;
               if (var38) {
                  NEXT_WATER_PLAN_TICK.put(var35, var3 + 20L);
                  class_11 var42 = var0.method_5942().method_6349(var2, 1);
                  if (isDryPathReachingNear(var1, var42, var2.method_24515(), 16.0) && var42.method_38() <= var32) {
                     var0.method_5942().method_6334(var42, 1.22);
                     return;
                  }

                  var40 = findNearbyBridgeOrDryCrossing(var1, var0, var2, var15, var17, var19 > 0 ? var19 : 3);
                  if (var40 != null && var40.method_10262(var0.method_24515()) <= 81.0) {
                     class_11 var45 = var0.method_5942().method_6348(var40, 1);
                     if (isDryPathReachingNear(var1, var45, var40, 9.0)) {
                        var0.method_5942().method_6334(var45, 1.22);
                        return;
                     }
                  }
               }

               if (trySteppingStoneHop(var0, var1, var2, var3, false)) {
                  if (var5 != null) {
                     var5.stillTicks = 0;
                  }

                  return;
               }

               if (var40 != null) {
                  class_11 var43 = var0.method_5942().method_6348(var40, 1);
                  if (isDryPathReachingNear(var1, var43, var40, 9.0)) {
                     var0.method_5942().method_6334(var43, 1.22);
                     return;
                  }
               }

               if (var5 != null && var5.stillTicks < 15) {
                  return;
               }
            }

            if (var12 && !var13 && trySteppingStoneHop(var0, var1, var2, var3, true)) {
               if (var5 != null) {
                  var5.stillTicks = 0;
               }
            } else {
               INTENTIONAL_SWIM_UNTIL.put(var0.method_5667(), var3 + 100L);

               try {
                  var0.вплавь(true);
                  var0.вплавьДо(var3 + 100L);
               } catch (Throwable var30) {
               }

               if (var12) {
                  long var33 = NEXT_SEA_GRUMBLE_TICK.getOrDefault(var0.method_5667(), 0L);
                  if (var3 >= var33 && var10 >= 6.0 && !var0.неДоРазговоров() && (var0.bubble() == null || !var0.bubble().говорит())) {
                     NEXT_SEA_GRUMBLE_TICK.put(var0.method_5667(), var3 + 800L);
                     String var36 = SEA_SWIM_GRUMBLE_LINES[var1.method_8409().method_43048(SEA_SWIM_GRUMBLE_LINES.length)];
                     AddonSpeech.speakExact(var0, var36, "ворчит", 14, null, var2.method_33571());
                  }

                  class_243 var37 = var0.method_18798();
                  class_2338 var39 = class_2338.method_49637(var0.method_23317() + var15 * 0.85, var0.method_23318() + 0.15, var0.method_23321() + var17 * 0.85);
                  boolean var41 = var1.method_8477(var39)
                     && !var1.method_8320(var39).method_26220(var1, var39).method_1110()
                     && var1.method_8320(var39.method_10084()).method_26220(var1, var39.method_10084()).method_1110();
                  double var44 = var41 ? 0.34 : Math.max(var37.field_1351, 0.04);
                  var0.method_18800(var15 * 0.2, var44, var17 * 0.2);
                  float var27 = (float)(Math.toDegrees(Math.atan2(var17, var15)) - 90.0);
                  float var28 = class_3532.method_15393(var27 - var0.field_6283);
                  float var29 = class_3532.method_15363(var28, -35.0F, 35.0F);
                  var0.field_6283 += var29;
                  if (Math.abs(var0.field_6283 - var0.field_6220) > 180.0F) {
                     var0.field_6220 = var0.field_6283 - var29;
                  }

                  var0.method_36456(var0.field_6283);
                  var0.method_5847(var0.field_6283);
                  var0.method_5988().method_6230(var2.method_23317(), var2.method_23320(), var2.method_23321(), 35.0F, 35.0F);
                  var0.field_6037 = true;
               }
            }
         }
      }
   }

   private static void assistDryParkourGap(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3, BoryaFollowHelper.FollowWatch var5) {
      if (!var0.method_5799() && !var0.method_5771() && var0.method_24828() && !var2.method_5799()) {
         UUID var6 = var0.method_5667();
         if (var3 >= NEXT_PARKOUR_HOP_TICK.getOrDefault(var6, 0L)) {
            double var7 = var2.method_23317() - var0.method_23317();
            double var9 = var2.method_23321() - var0.method_23321();
            double var11 = Math.hypot(var7, var9);
            if (!(var11 < 2.2) && !(var11 > 48.0)) {
               double var13 = var7 / var11;
               double var15 = var9 / var11;
               int var17 = var0.method_24515().method_10263();
               int var18 = var0.method_24515().method_10264();
               int var19 = var0.method_24515().method_10260();
               int var20 = (int)Math.floor(var0.method_23317() + var13 * 1.15);
               int var21 = (int)Math.floor(var0.method_23321() + var15 * 1.15);
               if (var20 != var17 || var21 != var19) {
                  class_2339 var22 = new class_2339();
                  var22.method_10103(var20, var18 - 1, var21);
                  if (var1.method_8477(var22) && var1.method_8320(var22).method_26220(var1, var22).method_1110() && var1.method_8316(var22).method_15769()) {
                     var22.method_10103(var20, var18 - 2, var21);
                     if (var1.method_8477(var22) && var1.method_8320(var22).method_26220(var1, var22).method_1110()) {
                        class_2338 var23 = null;
                        double var24 = Double.MAX_VALUE;
                        class_2339 var26 = new class_2339();

                        for (int var27 = -4; var27 <= 4; var27++) {
                           for (int var28 = -4; var28 <= 4; var28++) {
                              double var29 = Math.hypot(var27, var28);
                              if (!(var29 < 1.65) && !(var29 > 4.25)) {
                                 double var31 = var17 + var27 + 0.5;
                                 double var33 = var19 + var28 + 0.5;
                                 double var35 = Math.hypot(var2.method_23317() - var31, var2.method_23321() - var33);
                                 if (!(var11 - var35 < 0.75) && !((var27 * var13 + var28 * var15) / var29 < 0.35)) {
                                    for (int var37 = 1; var37 >= -1; var37--) {
                                       int var38 = var18 + var37;
                                       var26.method_10103(var17 + var27, var38 - 1, var19 + var28);
                                       if (var1.method_8477(var26)
                                          && !var1.method_8320(var26).method_26220(var1, var26).method_1110()
                                          && var1.method_8316(var26).method_15769()) {
                                          var26.method_10103(var17 + var27, var38, var19 + var28);
                                          if (var1.method_8320(var26).method_26220(var1, var26).method_1110() && var1.method_8316(var26).method_15769()) {
                                             var26.method_10103(var17 + var27, var38 + 1, var19 + var28);
                                             if (var1.method_8320(var26).method_26220(var1, var26).method_1110()) {
                                                if (var35 < var24) {
                                                   var24 = var35;
                                                   var23 = new class_2338(var17 + var27, var38, var19 + var28);
                                                }
                                                break;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        if (var23 != null) {
                           double var42 = var23.method_10263() + 0.5;
                           double var43 = var23.method_10260() + 0.5;
                           double var44 = var42 - var0.method_23317();
                           double var45 = var43 - var0.method_23321();
                           double var46 = Math.max(0.2, Math.hypot(var44, var45));
                           float var47 = (float)(Math.toDegrees(Math.atan2(var45, var44)) - 90.0);
                           var0.method_36456(var47);
                           var0.method_5847(var47);
                           var0.method_5942().method_6340();
                           double var48 = var23.method_10264() > var18 ? 0.49 : 0.43;
                           double var40 = Math.max(0.24, Math.min(0.45, var46 / 9.6));
                           var0.method_18800(var44 / var46 * var40, var48, var45 / var46 * var40);
                           var0.field_6037 = true;
                           var0.field_6017 = 0.0F;
                           NEXT_PARKOUR_HOP_TICK.put(var6, var3 + 12L);
                           ICE_LAND_BRAKE_UNTIL.put(var6, var3 + 18L);
                           if (var5 != null) {
                              var5.stillTicks = 0;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean trySteppingStoneHop(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3, boolean var5) {
      UUID var6 = var0.method_5667();
      if (var3 < NEXT_PARKOUR_HOP_TICK.getOrDefault(var6, 0L)) {
         return true;
      }

      if (!var5 && !var0.method_24828()) {
         return false;
      }

      double var7 = Math.hypot(var2.method_23317() - var0.method_23317(), var2.method_23321() - var0.method_23321());
      int var9 = var0.method_24515().method_10263();
      int var10 = var0.method_24515().method_10264();
      int var11 = var0.method_24515().method_10260();
      int var12 = var5 ? 3 : 4;
      double var13 = var5 ? 0.9 : 1.35;
      double var15 = var5 ? 2.8 : 4.25;
      class_2338[] var17 = new class_2338[3];
      double[] var18 = new double[]{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
      double[] var19 = new double[3];
      class_2339 var20 = new class_2339();
      class_2339 var21 = new class_2339();

      for (int var22 = -var12; var22 <= var12; var22++) {
         label218:
         for (int var23 = -var12; var23 <= var12; var23++) {
            double var24 = Math.hypot(var22, var23);
            if (!(var24 < var13) && !(var24 > var15)) {
               int var26 = 1;

               boolean var31;
               class_2680 var32;
               double var37;
               while (true) {
                  if (var26 < -1) {
                     continue label218;
                  }

                  int var27 = var9 + var22;
                  int var28 = var10 + var26;
                  int var29 = var11 + var23;
                  var20.method_10103(var27, var28, var29);
                  if (var1.method_8477(var20) && var1.method_8316(var20).method_15769()) {
                     class_2680 var30 = var1.method_8320(var20);
                     var31 = var30.method_27852(class_2246.field_10588);
                     if (var31 || var30.method_26220(var1, var20).method_1110()) {
                        var21.method_10103(var27, var28 + 1, var29);
                        if (var1.method_8320(var21).method_26220(var1, var21).method_1110()) {
                           var21.method_10103(var27, var28 - 1, var29);
                           var32 = var1.method_8320(var21);
                           if (var31 || !var32.method_26220(var1, var21).method_1110() && var1.method_8316(var21).method_15769()) {
                              double var33 = var27 + 0.5;
                              double var35 = var29 + 0.5;
                              var37 = Math.hypot(var2.method_23317() - var33, var2.method_23321() - var35);
                              double var39 = var7 - var37;
                              if (!(var39 < (var5 ? 0.25 : 0.65))) {
                                 if (var5) {
                                    break;
                                 }

                                 int var41 = (int)Math.floor((var0.method_23317() + var33) * 0.5);
                                 int var42 = Math.min(var10, var28);
                                 int var43 = (int)Math.floor((var0.method_23321() + var35) * 0.5);
                                 var21.method_10103(var41, var42, var43);
                                 boolean var44 = var1.method_8477(var21) && var1.method_8316(var21).method_15767(class_3486.field_15517);
                                 if (!var44) {
                                    var21.method_10103(var41, var42 - 1, var43);
                                    var44 = var1.method_8477(var21) && var1.method_8316(var21).method_15767(class_3486.field_15517);
                                 }

                                 if (var44) {
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  var26--;
               }

               boolean var59 = var32.method_27852(class_2246.field_10295)
                  || var32.method_27852(class_2246.field_10225)
                  || var32.method_27852(class_2246.field_10384)
                  || var32.method_27852(class_2246.field_10491);
               double var60 = var37 - (!var59 && !var31 ? 0.0 : 0.65) + Math.abs(var26) * 0.45;
               if (var60 < var18[2]) {
                  int var62 = var60 < var18[0] ? 0 : (var60 < var18[1] ? 1 : 2);

                  for (int var45 = 2; var45 > var62; var45--) {
                     var18[var45] = var18[var45 - 1];
                     var17[var45] = var17[var45 - 1];
                     var19[var45] = var19[var45 - 1];
                  }

                  var18[var62] = var60;
                  var17[var62] = var20.method_10062();
                  var19[var62] = var37;
               }
            }
         }
      }

      class_2338 var47 = null;
      double var48 = Double.MAX_VALUE;

      for (int var25 = 0; var25 < 3; var25++) {
         if (var17[var25] != null) {
            boolean var50 = var19[var25] <= 4.2 || hasContinuationStone(var1, var17[var25], var2, var19[var25]);
            double var51 = var18[var25] - (var50 ? 3.5 : -3.0);
            if (var51 < var48) {
               var48 = var51;
               var47 = var17[var25];
            }
         }
      }

      if (var47 == null) {
         return false;
      }

      double var49 = var47.method_10263() + 0.5;
      double var52 = var47.method_10260() + 0.5;
      double var53 = var49 - var0.method_23317();
      double var54 = var52 - var0.method_23321();
      double var55 = Math.max(0.2, Math.hypot(var53, var54));
      double var56 = var53 / var55;
      double var57 = var54 / var55;
      float var58 = (float)(Math.toDegrees(Math.atan2(var54, var53)) - 90.0);
      var0.method_36456(var58);
      var0.method_5847(var58);
      var0.method_5942().method_6340();
      double var40 = !(var47.method_10264() > var0.method_23318() + 0.15) && !var5 ? 0.43 : 0.48;
      double var61 = Math.max(0.24, Math.min(0.45, var55 / 10.0));
      var0.method_18800(var56 * var61, var40, var57 * var61);
      var0.field_6037 = true;
      var0.field_6017 = 0.0F;
      INTENTIONAL_SWIM_UNTIL.remove(var6);

      try {
         var0.вплавь(false);
         var0.вплавьДо(0L);
      } catch (Throwable var46) {
      }

      NEXT_PARKOUR_HOP_TICK.put(var6, var3 + 12L);
      ICE_LAND_BRAKE_UNTIL.put(var6, var3 + 18L);
      var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.25F, 1.35F);
      return true;
   }

   private static boolean hasContinuationStone(class_3218 var0, class_2338 var1, class_3222 var2, double var3) {
      class_2339 var5 = new class_2339();

      for (byte var6 = -4; var6 <= 4; var6 += 2) {
         for (byte var7 = -4; var7 <= 4; var7 += 2) {
            if (var6 != 0 || var7 != 0) {
               double var8 = Math.hypot(var2.method_23317() - (var1.method_10263() + var6 + 0.5), var2.method_23321() - (var1.method_10260() + var7 + 0.5));
               if (!(var8 >= var3 - 0.6)) {
                  for (int var10 = 1; var10 >= -1; var10--) {
                     var5.method_10103(var1.method_10263() + var6, var1.method_10264() + var10, var1.method_10260() + var7);
                     if (var0.method_8477(var5) && var0.method_8316(var5).method_15769()) {
                        class_2680 var11 = var0.method_8320(var5);
                        boolean var12 = var11.method_27852(class_2246.field_10588);
                        if ((var12 || var11.method_26220(var0, var5).method_1110())
                           && var0.method_8320(var5.method_10084()).method_26220(var0, var5.method_10084()).method_1110()
                           && (
                              var12
                                 || !var0.method_8320(var5.method_10074()).method_26220(var0, var5.method_10074()).method_1110()
                                    && var0.method_8316(var5.method_10074()).method_15769()
                           )) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean isDryPathReachingNear(class_3218 var0, class_11 var1, class_2338 var2, double var3) {
      if (var1 != null && var1.method_38() != 0 && var2 != null) {
         class_9 var5 = var1.method_45();
         if (var5 == null) {
            return false;
         }

         double var6 = var5.field_40 + 0.5 - (var2.method_10263() + 0.5);
         double var8 = var5.field_39 - var2.method_10264();
         double var10 = var5.field_38 + 0.5 - (var2.method_10260() + 0.5);
         if (var6 * var6 + var8 * var8 * 2.0 + var10 * var10 > var3) {
            return false;
         }

         int var12 = var1.method_38();
         class_2339 var13 = new class_2339();

         for (int var14 = var1.method_39(); var14 < var12; var14++) {
            class_9 var15 = var1.method_40(var14);
            var13.method_10103(var15.field_40, var15.field_39, var15.field_38);
            if (var0.method_8477(var13) && var0.method_8316(var13).method_15767(class_3486.field_15517)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static class_2338 findNearbyBridgeOrDryCrossing(class_3218 var0, BoryaEntity var1, class_3222 var2, double var3, double var5, int var7) {
      double var8 = -var5;
      double var10 = var3;
      double var12 = Math.min(Math.max(var7 + 1.5, 3.0), 10.0);
      double var14 = var1.method_23317() + var3 * var12;
      double var16 = var1.method_23321() + var5 * var12;
      int var18 = var1.method_24515().method_10264();
      class_2338 var19 = null;
      double var20 = Double.MAX_VALUE;
      class_2339 var22 = new class_2339();

      for (byte var23 = 2; var23 <= 16; var23 += 2) {
         for (byte var24 = -1; var24 <= 1; var24 += 2) {
            int var25 = (int)Math.floor(var14 + var8 * (var23 * var24));
            int var26 = (int)Math.floor(var16 + var10 * (var23 * var24));

            for (int var27 = 3; var27 >= -2; var27--) {
               int var28 = var18 + var27;
               var22.method_10103(var25, var28, var26);
               if (var0.method_8477(var22)
                  && var0.method_8316(var22).method_15769()
                  && var0.method_8320(var22).method_26220(var0, var22).method_1110()
                  && var0.method_8320(var22.method_10084()).method_26220(var0, var22.method_10084()).method_1110()) {
                  class_2338 var29 = var22.method_10074();
                  if (!var0.method_8320(var29).method_26220(var0, var29).method_1110() && var0.method_8316(var29).method_15769()) {
                     boolean var30 = var0.method_8316(var29.method_10074()).method_15767(class_3486.field_15517)
                        || var0.method_8316(var29.method_10095()).method_15767(class_3486.field_15517)
                        || var0.method_8316(var29.method_10072()).method_15767(class_3486.field_15517)
                        || var0.method_8316(var29.method_10078()).method_15767(class_3486.field_15517)
                        || var0.method_8316(var29.method_10067()).method_15767(class_3486.field_15517);
                     double var31 = var23 + (var30 ? -3.0 : 2.0) + Math.abs(var27) * 0.6;
                     if (var31 < var20) {
                        var20 = var31;
                        var19 = var22.method_10062();
                     }
                     break;
                  }
               }
            }
         }
      }

      return var19;
   }

   private static void openNearbyIronDoorForPassage(BoryaEntity var0, class_3218 var1, long var2) {
      class_2338 var4 = var0.method_24515();
      class_2339 var5 = new class_2339();

      for (int var6 = -2; var6 <= 2; var6++) {
         for (int var7 = 0; var7 <= 1; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               var5.method_10103(var4.method_10263() + var6, var4.method_10264() + var7, var4.method_10260() + var8);
               if (var1.method_8477(var5)) {
                  class_2680 var9 = var1.method_8320(var5);
                  if (var9.method_27852(class_2246.field_9973)
                     && var9.method_28498(class_2323.field_10945)
                     && !Boolean.TRUE.equals(var9.method_11654(class_2323.field_10945))) {
                     class_2338 var10 = var5.method_10062();
                     var1.method_8652(var10, (class_2680)var9.method_11657(class_2323.field_10945, true), 10);
                     var1.method_8396(null, var10, class_3417.field_14567, class_3419.field_15245, 0.55F, 1.0F);
                     OPENED_IRON_DOORS.put(var10, var2 + 50L);
                  }
               }
            }
         }
      }
   }

   private static void tickCloseOpenedIronDoors(class_3218 var0, long var1) {
      Iterator var3 = OPENED_IRON_DOORS.entrySet().iterator();

      while (var3.hasNext()) {
         Entry var4 = (Entry)var3.next();
         if (var1 >= (Long)var4.getValue()) {
            class_2338 var5 = (class_2338)var4.getKey();
            var3.remove();
            if (var0.method_8477(var5)) {
               class_2680 var6 = var0.method_8320(var5);
               if (var6.method_27852(class_2246.field_9973)
                  && var6.method_28498(class_2323.field_10945)
                  && Boolean.TRUE.equals(var6.method_11654(class_2323.field_10945))) {
                  var0.method_8652(var5, (class_2680)var6.method_11657(class_2323.field_10945, false), 10);
                  var0.method_8396(null, var5, class_3417.field_14819, class_3419.field_15245, 0.45F, 1.0F);
               }
            }
         }
      }
   }

   public static boolean isComeHereHoldActive(BoryaEntity var0) {
      return var0 != null && COME_HERE_HOLDS.containsKey(var0.method_5667());
   }

   public static void cancelComeHereHold(BoryaEntity var0) {
      if (var0 != null) {
         COME_HERE_HOLDS.remove(var0.method_5667());
      }
   }

   public static void startComeHereHold(BoryaEntity var0, class_3218 var1, class_3222 var2, class_2338 var3, boolean var4) {
      if (var0 != null && var1 != null && var2 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
         long var5 = var1.method_8510();
         boolean var7 = isFollowingPlayer(var0);
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PortalAndDimensionHelper.suppressPortalForSameDimFollow(var0, var5, 260L);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var5, 320L);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         onClearedStayMode(var0);
         if (var0.method_5765()) {
            var0.method_5848();
         }

         if (var0.method_5740() && !ElytraFlightHelper.isFlying(var0)) {
            var0.method_5875(false);
         }

         if (var0.method_5968() != null && var0.method_5858(var0.method_5968()) > 25.0) {
            var0.method_5980(null);
         }

         var0.flip("ходить за мной", false);
         if (var0.tasks() != null && var0.tasks().current() != null) {
            String var8 = var0.tasks().current().getClass().getSimpleName();
            if (!"Fight".equals(var8) && !"Foe".equals(var8) && !"Faint".equals(var8) && !"Fallen".equals(var8)) {
               try {
                  var0.tasks().прервать(var0, "иди сюда");
               } catch (Throwable var12) {
               }
            }
         }

         try {
            var0.stop();
         } catch (Throwable var11) {
         }

         var0.method_5942().method_6340();
         class_2338 var13;
         if (var3 != null) {
            class_2338 var9 = var3.method_10084();
            var13 = isSafeComeHereStandTile(var1, var9) ? var9 : findBestComeHereSpotNear(var1, var9, 2);
            if (var13 == null) {
               var13 = var9;
            }
         } else {
            class_2338 var14 = var2.method_24515();
            var13 = isSafeComeHereStandTile(var1, var14) ? var14 : findBestComeHereSpotNear(var1, var14, 2);
            if (var13 == null) {
               var13 = var14;
            }
         }

         BoryaFollowHelper.ComeHereHold var15 = new BoryaFollowHelper.ComeHereHold();
         var15.targetPos = var13.method_10062();
         var15.callerId = var2.method_5667();
         var15.explicitBlock = var3 != null;
         var15.wasFollowing = var7;
         var15.arrived = false;
         var15.walkUntilTick = var5 + 320L;
         var15.holdUntilTick = 0L;
         var15.nextNavTick = var5;
         var15.nextStepAssistTick = var5 + 4L;
         var15.lastX = var0.method_23317();
         var15.lastY = var0.method_23318();
         var15.lastZ = var0.method_23321();
         var15.stallTicks = 0;
         COME_HERE_HOLDS.put(var0.method_5667(), var15);
         var0.method_5942().method_6337(var15.targetPos.method_10263() + 0.5, var15.targetPos.method_10264(), var15.targetPos.method_10260() + 0.5, 1.24);
         PortalAndDimensionHelper.facePointSmoothly(var0, var3 != null ? class_243.method_24953(var15.targetPos) : var2.method_33571());
         BoryaCaveEscapeHelper.scheduleFairCallRescue(var0, var1, var2);
         if (var4) {
            String var10 = var3 != null ? "Бегу вставать на эту точку!" : COME_HERE_HOLD_LINES[var1.method_8409().method_43048(COME_HERE_HOLD_LINES.length)];
            AddonSpeech.speakExact(var0, var10, "радость", 9, null, var2.method_33571());
         }
      }
   }

   public static void tickComeHereHold(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null) {
         UUID var4 = var0.method_5667();
         BoryaFollowHelper.ComeHereHold var5 = COME_HERE_HOLDS.get(var4);
         if (var5 != null) {
            if (var0.method_5805()
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.method_6113()
               && !var0.method_5765()
               && !ElytraFlightHelper.isFlying(var0)
               && !isStayMode(var0)
               && !var0.вПутиДомой()) {
               if (var0.method_5968() != null && var0.method_5968().method_5805() && var0.method_5858(var0.method_5968()) <= 25.0) {
                  COME_HERE_HOLDS.remove(var4);
               } else {
                  class_3222 var6 = null;
                  if (var5.callerId != null && var1.method_8503() != null) {
                     class_3222 var7 = var1.method_8503().method_3760().method_14602(var5.callerId);
                     if (var7 != null && var7.method_5805() && !var7.method_7325() && var7.method_37908() == var1) {
                        var6 = var7;
                     }
                  }

                  double var40 = var5.targetPos.method_10263() + 0.5;
                  double var9 = var5.targetPos.method_10264();
                  double var11 = var5.targetPos.method_10260() + 0.5;
                  double var13 = var40 - var0.method_23317();
                  double var15 = var9 - var0.method_23318();
                  double var17 = var11 - var0.method_23321();
                  double var19 = Math.hypot(var13, var17);
                  if (var5.arrived) {
                     if (var2 > var5.holdUntilTick) {
                        COME_HERE_HOLDS.remove(var4);
                        if (var5.wasFollowing && var6 != null) {
                           onFollowStarted(var0);
                        }
                     } else {
                        if (var5.wasFollowing && var6 != null) {
                           double var41 = var6.method_5649(var40, var9, var11);
                           if (var41 > 42.25) {
                              COME_HERE_HOLDS.remove(var4);
                              startFollowReliably(var0, var1, var6, false);
                              return;
                           }
                        }

                        if (!var0.method_5942().method_6357()) {
                           var0.method_5942().method_6340();
                        }

                        if (var0.method_24828() && !var0.method_5771() && !var0.method_5799()) {
                           class_243 var42 = var0.method_18798();
                           if (var42.field_1352 * var42.field_1352 + var42.field_1350 * var42.field_1350 > 0.0025) {
                              var0.method_18800(var42.field_1352 * 0.2, var42.field_1351, var42.field_1350 * 0.2);
                              var0.field_6037 = true;
                           }
                        }

                        if (var6 != null && var2 % 5L == 0L) {
                           PortalAndDimensionHelper.facePointSmoothly(var0, var6.method_33571());

                           try {
                              if (var0.eyes() != null) {
                                 var0.eyes().смотреть(var6.method_33571(), false);
                              }
                           } catch (Throwable var38) {
                           }
                        }
                     }
                  } else if (var2 > var5.walkUntilTick) {
                     COME_HERE_HOLDS.remove(var4);
                     var0.method_5942().method_6340();
                     if (var5.wasFollowing && var6 != null) {
                        onFollowStarted(var0);
                     }
                  } else {
                     double var21 = var5.explicitBlock ? 1.15 : 1.6;
                     if (var19 <= var21 && Math.abs(var15) <= 0.85 && var0.method_24828()) {
                        var5.arrived = true;
                        var5.holdUntilTick = var2 + 400L;

                        try {
                           var0.stop();
                        } catch (Throwable var39) {
                        }

                        var0.method_5942().method_6340();
                        class_243 var43 = var0.method_18798();
                        var0.method_18800(0.0, var43.field_1351, 0.0);
                        var0.field_6037 = true;
                        if (var6 != null) {
                           PortalAndDimensionHelper.facePointSmoothly(var0, var6.method_33571());
                        }
                     } else {
                        double var23 = (var0.method_23317() - var5.lastX) * (var0.method_23317() - var5.lastX)
                           + (var0.method_23318() - var5.lastY) * (var0.method_23318() - var5.lastY)
                           + (var0.method_23321() - var5.lastZ) * (var0.method_23321() - var5.lastZ);
                        if (var23 >= 0.04) {
                           var5.lastX = var0.method_23317();
                           var5.lastY = var0.method_23318();
                           var5.lastZ = var0.method_23321();
                           var5.stallTicks = 0;
                        } else {
                           var5.stallTicks++;
                        }

                        if (var2 >= var5.nextNavTick || var0.method_5942().method_6357()) {
                           var5.nextNavTick = var2 + 6L;
                           var0.method_5942().method_6337(var40, var9, var11, 1.24);
                        }

                        boolean var25 = var0.method_5942().method_6357() || var0.field_5976 || var5.stallTicks >= 5;
                        if (var25 && var0.method_24828() && !var0.method_5771() && var2 >= var5.nextStepAssistTick && var19 <= 12.0 && Math.abs(var15) <= 3.5) {
                           class_2338 var26 = findSafeBridgeStep(var1, var0.method_24515(), var5.targetPos);
                           if (var26 != null) {
                              double var27 = var26.method_10263() + 0.5 - var0.method_23317();
                              double var29 = var26.method_10260() + 0.5 - var0.method_23321();
                              double var31 = Math.max(0.15, Math.hypot(var27, var29));
                              boolean var33 = var26.method_10264() > var0.method_24515().method_10264();
                              double var34 = var33 ? 0.24 : 0.22;
                              double var36 = var33 ? 0.44 : var0.method_18798().field_1351;
                              if (var33) {
                                 var0.method_24830(false);
                                 var0.field_6007 = true;
                              }

                              var0.method_18800(var27 / var31 * var34, var36, var29 / var31 * var34);
                              var0.field_6037 = true;
                              PortalAndDimensionHelper.facePointSmoothly(var0, class_243.method_24953(var26));
                              var5.nextStepAssistTick = var2 + (var33 ? 10L : 5L);
                              var5.stallTicks = 0;
                           }
                        }
                     }
                  }
               }
            } else {
               COME_HERE_HOLDS.remove(var4);
            }
         }
      }
   }

   private static boolean isSafeComeHereStandTile(class_3218 var0, class_2338 var1) {
      if (var0 == null || var1 == null || !var0.method_8477(var1)) {
         return false;
      }

      if (var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10084()).method_15769() && var0.method_8316(var1.method_10074()).method_15769()
         )
       {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         if (!var2.method_26220(var0, var1).method_1110() || !var3.method_26220(var0, var1.method_10084()).method_1110()) {
            return false;
         } else {
            return !var2.method_27852(class_2246.field_10164)
                  && !var2.method_27852(class_2246.field_10036)
                  && !var2.method_27852(class_2246.field_22089)
                  && !var2.method_27852(class_2246.field_17350)
                  && !var2.method_27852(class_2246.field_23860)
                  && !var2.method_27852(class_2246.field_16999)
                  && !var2.method_27852(class_2246.field_10029)
                  && !var2.method_27852(class_2246.field_27879)
               ? !var4.method_26220(var0, var1.method_10074()).method_1110()
                  && !var4.method_27852(class_2246.field_10164)
                  && !var4.method_27852(class_2246.field_10092)
                  && !var4.method_27852(class_2246.field_10036)
                  && !var4.method_27852(class_2246.field_22089)
                  && !var4.method_27852(class_2246.field_17350)
                  && !var4.method_27852(class_2246.field_23860)
                  && !var4.method_27852(class_2246.field_10029)
               : false;
         }
      } else {
         return false;
      }
   }

   private static class_2338 findBestComeHereSpotNear(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = 0; var6 <= var2; var6++) {
         for (int var7 = -var6; var7 <= var6; var7++) {
            for (int var8 = -var6; var8 <= var6; var8++) {
               if (var6 <= 0 || Math.abs(var7) == var6 || Math.abs(var8) == var6) {
                  for (int var9 = 0; var9 <= 1; var9++) {
                     int[] var10 = var9 == 0 ? new int[]{0} : new int[]{1, -1};

                     for (int var14 : var10) {
                        class_2338 var15 = var1.method_10069(var7, var9 * var14, var8);
                        if (isSafeComeHereStandTile(var0, var15)) {
                           double var16 = var15.method_10262(var1);
                           if (var16 < var4) {
                              var4 = var16;
                              var3 = var15;
                           }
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

   private static class_2338 findSafeBridgeStep(class_3218 var0, class_2338 var1, class_2338 var2) {
      double var3 = var1.method_10262(var2);
      class_2338 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (int var8 = -1; var8 <= 1; var8++) {
         for (int var9 = -1; var9 <= 1; var9++) {
            if (var8 != 0 || var9 != 0) {
               if (var8 != 0 && var9 != 0) {
                  class_2338 var10 = var1.method_10069(var8, 0, 0);
                  class_2338 var11 = var1.method_10069(0, 0, var9);
                  boolean var12 = !var0.method_8320(var10).method_26220(var0, var10).method_1110();
                  boolean var13 = !var0.method_8320(var11).method_26220(var0, var11).method_1110();
                  boolean var14 = var0.method_8320(var10.method_10074()).method_26220(var0, var10.method_10074()).method_1110()
                     || var0.method_8316(var10.method_10074()).method_15767(class_3486.field_15518);
                  boolean var15 = var0.method_8320(var11.method_10074()).method_26220(var0, var11.method_10074()).method_1110()
                     || var0.method_8316(var11.method_10074()).method_15767(class_3486.field_15518);
                  if (var12 || var13 || var14 || var15) {
                     continue;
                  }
               }

               for (int var16 = 1; var16 >= -1; var16--) {
                  class_2338 var17 = var1.method_10069(var8, var16, var9);
                  if (isSafeComeHereStandTile(var0, var17)
                     && (var16 != 1 || var0.method_8320(var1.method_10086(2)).method_26220(var0, var1.method_10086(2)).method_1110())) {
                     double var18 = var17.method_10262(var2);
                     if (!(var18 >= var3 - 0.05)) {
                        double var19 = var18 + (var8 != 0 && var9 != 0 ? 0.35 : 0.0);
                        if (var19 < var6) {
                           var6 = var19;
                           var5 = var17;
                        }
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   private static final class ComeHereHold {
      class_2338 targetPos;
      UUID callerId;
      boolean explicitBlock;
      boolean wasFollowing;
      boolean arrived;
      long walkUntilTick;
      long holdUntilTick;
      long nextNavTick;
      long nextStepAssistTick;
      double lastX;
      double lastY;
      double lastZ;
      int stallTicks;
   }

   private static final class FollowWatch {
      double lastX;
      double lastY;
      double lastZ;
      int stillTicks;
      long lastNudgeTick;
   }
}
