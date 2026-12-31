package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1321;
import net.minecraft.class_1429;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_9817;

public final class CoopHuntHelper {
   private static final Random RNG = new Random();
   private static final Set<String> FOOD_ANIMALS = Set.of("cow", "pig", "sheep", "chicken", "rabbit", "mooshroom", "goat", "cod", "salmon");
   private static final Map<UUID, CoopHuntHelper.HuntState> STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PLAYER_CLAIMED_MOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POST_HUNT_COOLDOWNS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> SPEECH_COOLDOWNS = new ConcurrentHashMap<>();
   private static final String[] DELIVER_FOOD_LINES = new String[]{
      "Вот, держи добычу — на ужин точно хватит!", "Поймал и принёс! Забирай, напарник!", "Готово, держи свежее мясо!"
   };

   private CoopHuntHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      PLAYER_CLAIMED_MOBS.clear();
      POST_HUNT_COOLDOWNS.clear();
      SPEECH_COOLDOWNS.clear();
   }

   public static boolean isCoopHunting(BoryaEntity var0) {
      return BoryaCombatHelper.isIncapacitated(var0) ? false : STATES.containsKey(var0.method_5667());
   }

   public static boolean isActivelyHunting(BoryaEntity var0) {
      if (BoryaCombatHelper.isUnavailable(var0)) {
         return false;
      }

      CoopHuntHelper.HuntState var1 = STATES.get(var0.method_5667());
      return var1 != null && !var1.delivering;
   }

   public static boolean isCalmlyPausingOrInMelee(BoryaEntity var0, class_3218 var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.method_5667());
         if (var2 == null) {
            return false;
         } else if (var2.reactionWaitTicks > 0 || var2.lootWaitTicks > 0) {
            return true;
         } else if (!var2.delivering && var2.currentTargetUuid != null) {
            class_1297 var3 = var1.method_14190(var2.currentTargetUuid);
            return var3 != null && var3.method_5805() && var0.method_5858(var3) <= 12.25;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isHuntingEntity(BoryaEntity var0, class_1297 var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.method_5667());
         return var2 != null && !var2.delivering && var2.currentTargetUuid != null && var2.currentTargetUuid.equals(var1.method_5667());
      } else {
         return false;
      }
   }

   public static void cancelHunt(BoryaEntity var0) {
      if (var0 != null) {
         CoopHuntHelper.HuntState var1 = STATES.remove(var0.method_5667());
         if (var1 != null) {
            if (var0.method_37908() instanceof class_3218 var2) {
               finishAndDropLeftovers(var0, var2, var1);
            }

            var0.method_5728(false);
         }
      }
   }

   public static boolean isPeacefulAssistTarget(class_1309 var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof class_1657 || var0 instanceof BoryaEntity || var0 instanceof class_1531) {
         return false;
      } else {
         return !(var0 instanceof class_1588) && !(var0 instanceof class_1569) ? !(var0 instanceof class_1321 var1 && var1.method_6181()) : false;
      }
   }

   public static class_243 getActiveHuntTargetVec(BoryaEntity var0, class_3218 var1) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         CoopHuntHelper.HuntState var2 = STATES.get(var0.method_5667());
         if (var2 == null || var2.reactionWaitTicks > 0 || var2.lootWaitTicks > 0) {
            return null;
         }

         if (var2.delivering && var2.playerUuid != null) {
            class_1297 var4 = var1.method_14190(var2.playerUuid);
            return var4 != null && var4.method_5805() ? var4.method_19538() : null;
         }

         if (var2.currentTargetUuid == null) {
            return null;
         }

         class_1297 var3 = var1.method_14190(var2.currentTargetUuid);
         return var3 != null && var3.method_5805() ? var3.method_19538() : null;
      } else {
         return null;
      }
   }

   public static void onPlayerKilledAnimal(class_3218 var0, class_3222 var1, class_1309 var2) {
      onPlayerDamagedPeacefulMob(var0, var1, var2);
   }

   public static void onPlayerDamagedAnimal(class_3218 var0, class_3222 var1, class_1429 var2) {
      onPlayerDamagedPeacefulMob(var0, var1, var2);
   }

   public static void onPlayerDamagedHostileMob(class_3218 var0, class_3222 var1, class_1309 var2) {
      CombatArbiter.playerAssist(var0, var1, var2);
   }

   public static void onPlayerDamagedPeacefulMob(class_3218 var0, class_3222 var1, class_1309 var2) {
      if (CoreBugFixHooks.shouldAllowPeacefulHuntNow(var0, var1, var2)) {
         if (var0 != null && var1 != null && var2 != null && !var1.method_7325()) {
            if (isPeacefulAssistTarget(var2)) {
               if (!isHoldingFarmToolOrFeed(var1)) {
                  long var3 = var0.method_8510();
                  if (PLAYER_CLAIMED_MOBS.size() > 64) {
                     PLAYER_CLAIMED_MOBS.entrySet().removeIf(var2x -> var2x.getValue() < var3);
                  }

                  PLAYER_CLAIMED_MOBS.put(var2.method_5667(), var3 + 180L);
                  String var5 = entityPath(var2);
                  if (!var5.isEmpty()) {
                     List var6 = var0.method_8390(BoryaEntity.class, var1.method_5829().method_1014(26.0), var0x -> !BoryaCombatHelper.isUnavailable(var0x));
                     if (!var6.isEmpty()) {
                        BoryaEntity var7 = (BoryaEntity)var6.get(0);
                        UUID var8 = var7.method_5667();
                        CoopHuntHelper.HuntState var9 = STATES.get(var8);
                        if (var9 == null) {
                           if (var3 >= POST_HUNT_COOLDOWNS.getOrDefault(var8, 0L)) {
                              if (!hasActiveNearbyHostileTarget(var7)
                                 && !var7.method_5765()
                                 && !BoryaSmartBrain.isExplicitStayMode(var7)
                                 && !BoryaPingHelper.hasActivePingOrder(var7)
                                 && !BoryaSmeltHelper.isSmeltingActive(var7)
                                 && !PortalAndDimensionHelper.isGuidingToPortal(var7)
                                 && !PortalAndDimensionHelper.isEnteringPortal(var7)
                                 && !PiglinBarterHelper.isBarteringActive(var7)
                                 && !DragonFightHelper.isControllingBorya(var7)
                                 && !ElytraFlightHelper.isFlying(var7)) {
                                 class_1309 var13 = findNextAssistTarget(var0, var7, var1, var5, var2, var3, false);
                                 boolean var11 = var13 != null;
                                 if (var13 == null && var2.method_5805() && var2.method_6032() > 0.05F) {
                                    var13 = var2;
                                    var11 = false;
                                 }

                                 if (var13 != null) {
                                    var7.stop();
                                    PortalAndDimensionHelper.interruptCompetingTasks(var7);
                                    CoopHuntHelper.HuntState var12 = new CoopHuntHelper.HuntState();
                                    var12.playerUuid = var1.method_5667();
                                    var12.currentTargetUuid = var13.method_5667();
                                    var12.speciesPath = var5;
                                    var12.targetedSibling = var11;
                                    var12.reactionWaitTicks = 11 + RNG.nextInt(7);
                                    var12.spokeStart = false;
                                    var12.remainingKills = 4;
                                    var12.attackCd = 8;
                                    var12.untilTick = var3 + 600L;
                                    STATES.put(var8, var12);
                                 }
                              }
                           }
                        } else {
                           var9.playerUuid = var1.method_5667();
                           var9.speciesPath = var5;
                           var9.untilTick = Math.max(var9.untilTick, var3 + 480L);
                           if (var9.delivering || var9.lootWaitTicks > 0 || var2.method_5667().equals(var9.currentTargetUuid)) {
                              class_1309 var10 = findNextAssistTarget(var0, var7, var1, var5, var2, var3, false);
                              if (var10 != null) {
                                 var9.delivering = false;
                                 var9.lootWaitTicks = 0;
                                 var9.currentTargetUuid = var10.method_5667();
                                 var9.targetedSibling = true;
                                 var9.remainingKills = Math.max(var9.remainingKills, 3);
                                 var9.enteredMelee = false;
                                 var9.attackCd = 8;
                                 var9.lastRepathTick = var3;
                                 var9.lastPathX = var10.method_23317();
                                 var9.lastPathZ = var10.method_23321();
                                 BoryaCombatHelper.ensureMeleeWeaponEquipped(var7);
                                 var7.method_5942().method_6335(var10, 1.02);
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

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (!CoreBugFixHooks.canBoryaFight()) {
         cancelHunt(var0);
      } else if (var0 != null && var1 != null) {
         UUID var4 = var0.method_5667();
         CoopHuntHelper.HuntState var5 = STATES.get(var4);
         if (var5 != null) {
            if (!BoryaCombatHelper.isUnavailable(var0)
               && !(var0.method_6032() <= 8.0F)
               && !hasActiveNearbyHostileTarget(var0)
               && !BoryaPingHelper.hasActivePingOrder(var0)
               && !GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
               && var2 <= var5.untilTick) {
               var0.method_5728(false);
               class_3222 var6 = var5.playerUuid != null && var1.method_14190(var5.playerUuid) instanceof class_3222 var7 ? var7 : null;
               if (var5.reactionWaitTicks > 0) {
                  var5.reactionWaitTicks--;
                  Object var29 = var5.currentTargetUuid != null ? var1.method_14190(var5.currentTargetUuid) : var6;
                  if (var29 != null && var29.method_5805()) {
                     BoryaCombatHelper.turnSmoothlyToward(var0, var29.method_33571(), 12.0F);
                  }

                  if (var5.reactionWaitTicks == 7 && !var5.spokeStart) {
                     var5.spokeStart = true;
                     BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                     if (var2 >= SPEECH_COOLDOWNS.getOrDefault(var4, 0L)) {
                        SPEECH_COOLDOWNS.put(var4, var2 + 220L);
                        String var31 = pickStartHuntLine(var5.speciesPath, var5.targetedSibling);
                        class_243 var35 = var29 != null && var29.method_5805() ? var29.method_33571() : (var6 != null ? var6.method_33571() : null);
                        AddonSpeech.speakExact(var0, var31, "радость", 17, null, var35);
                     }
                  }

                  if (var5.reactionWaitTicks == 0) {
                     BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                     class_1297 var32 = var5.currentTargetUuid != null ? var1.method_14190(var5.currentTargetUuid) : null;
                     if (var32 != null && var32.method_5805()) {
                        var5.lastRepathTick = var2;
                        var5.lastPathX = var32.method_23317();
                        var5.lastPathZ = var32.method_23321();
                        var0.method_5942().method_6335(var32, 1.02);
                     }
                  }
               } else if (var5.delivering) {
                  if (var6 != null && var6.method_5805() && !(var0.method_5858(var6) > 1296.0)) {
                     double var28 = var0.method_5858(var6);
                     if (var28 <= 16.0) {
                        BoryaCombatHelper.turnSmoothlyToward(var0, var6.method_33571(), 12.0F);
                     }

                     if (var28 <= 9.0) {
                        var0.stop();
                        var0.method_5942().method_6340();
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);

                        for (class_1799 var36 : var5.collectedFood) {
                           if (!var36.method_7960()) {
                              tossStackToPlayer(var0, var1, var6, var36.method_7972());
                           }
                        }

                        var5.collectedFood.clear();
                        var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.6F, 1.2F);
                        AddonSpeech.speakExact(var0, DELIVER_FOOD_LINES[RNG.nextInt(DELIVER_FOOD_LINES.length)], "радость", 9, null, var6.method_33571());
                        STATES.remove(var4);
                        POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                     } else {
                        if (var0.method_5942().method_6357() || var2 - var5.lastRepathTick >= 16L) {
                           var5.lastRepathTick = var2;
                           var0.method_5942().method_6335(var6, 1.0);
                        }
                     }
                  } else {
                     finishAndDropLeftovers(var0, var1, var5);
                     STATES.remove(var4);
                     POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                  }
               } else if (var5.lootWaitTicks > 0) {
                  var5.lootWaitTicks--;
                  collectNearbyFoodDrops(var0, var1, var5);
                  if (var5.lootWaitTicks <= 0) {
                     var5.remainingKills--;
                     if (var5.remainingKills > 0 && var5.speciesPath != null && !var5.speciesPath.isEmpty()) {
                        class_1309 var27 = findNextAssistTarget(var1, var0, var6, var5.speciesPath, null, var2, false);
                        if (var27 != null) {
                           var5.currentTargetUuid = var27.method_5667();
                           var5.targetedSibling = true;
                           var5.enteredMelee = false;
                           var5.attackCd = 8;
                           var5.untilTick = var2 + 380L;
                           var5.lastRepathTick = var2;
                           var5.lastPathX = var27.method_23317();
                           var5.lastPathZ = var27.method_23321();
                           BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                           var0.method_5942().method_6335(var27, 1.02);
                           return;
                        }
                     }

                     if (!var5.collectedFood.isEmpty()) {
                        var5.delivering = true;
                        var5.untilTick = var2 + 260L;
                        var5.lastRepathTick = 0L;
                     } else {
                        STATES.remove(var4);
                        POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
                     }
                  }
               } else {
                  BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
                  class_1297 var26 = var5.currentTargetUuid != null ? var1.method_14190(var5.currentTargetUuid) : null;
                  boolean var30 = var26 instanceof class_1309 var9 && var9.method_5805() && isPeacefulAssistTarget(var9);
                  if (!var30) {
                     var0.method_5942().method_6340();
                     collectNearbyFoodDrops(var0, var1, var5);
                     var5.lootWaitTicks = 12 + RNG.nextInt(7);
                  } else {
                     class_1309 var33 = (class_1309)var26;
                     double var10 = var0.method_5858(var33);
                     double var12 = 2.45 + var33.method_17681() * 0.45;
                     double var14 = Math.max(1.9, var12 - 0.35);
                     double var16 = var12 + 0.45;
                     double var18 = Math.abs(var0.method_23318() - var33.method_23318());
                     double var20 = Math.max(2.4, var33.method_17682() + 1.0);
                     if (var10 <= 25.0) {
                        BoryaCombatHelper.turnSmoothlyToward(var0, var33.method_33571(), 15.0F);
                     }

                     if (var5.attackCd > 0) {
                        var5.attackCd--;
                     }

                     if (var10 <= var12 * var12 && var18 <= var20) {
                        if (!var5.enteredMelee) {
                           var5.enteredMelee = true;
                           var5.attackCd = Math.max(var5.attackCd, 6 + RNG.nextInt(4));
                        }

                        if (var10 <= var14 * var14) {
                           var0.method_5942().method_6340();
                        }

                        if (var5.attackCd <= 0 && BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var33, 44.0F)) {
                           var5.attackCd = BoryaCombatHelper.getMeleeCooldownTicks(var0);
                           var5.untilTick = Math.max(var5.untilTick, var2 + 260L);
                        }
                     } else {
                        if (var10 > var16 * var16) {
                           var5.enteredMelee = false;
                        }

                        double var22 = (var33.method_23317() - var5.lastPathX) * (var33.method_23317() - var5.lastPathX)
                           + (var33.method_23321() - var5.lastPathZ) * (var33.method_23321() - var5.lastPathZ);
                        if (var0.method_5942().method_6357() || var22 >= 3.24 || var2 - var5.lastRepathTick >= 14L) {
                           var5.lastRepathTick = var2;
                           var5.lastPathX = var33.method_23317();
                           var5.lastPathZ = var33.method_23321();
                           double var24 = var10 > 20.25 ? 1.08 : 1.0;
                           var0.method_5942().method_6335(var33, var24);
                        }
                     }
                  }
               }
            } else {
               finishAndDropLeftovers(var0, var1, var5);
               STATES.remove(var4);
               POST_HUNT_COOLDOWNS.put(var4, var2 + 40L);
               var0.method_5728(false);
               var0.method_5942().method_6340();
            }
         }
      }
   }

   private static class_1309 findNextAssistTarget(class_3218 var0, BoryaEntity var1, class_3222 var2, String var3, class_1309 var4, long var5, boolean var7) {
      Object var8 = var2 != null && var2.method_5805() ? var2 : var1;
      class_1309 var9 = findClosestMatch(
         var0,
         var1,
         (class_1297)var8,
         26.0,
         var4x -> var4x != var4
            && var4x.method_5805()
            && !isClaimedByPlayer(var4x.method_5667(), var5)
            && var3.equals(entityPath(var4x))
            && isPeacefulAssistTarget(var4x)
            && isSafeSecondaryPrey(var4x)
      );
      if (var9 != null) {
         return var9;
      } else {
         var9 = findClosestMatch(
            var0,
            var1,
            (class_1297)var8,
            26.0,
            var2x -> var2x != var4 && var2x.method_5805() && var3.equals(entityPath(var2x)) && isPeacefulAssistTarget(var2x) && isSafeSecondaryPrey(var2x)
         );
         if (var9 != null || var7) {
            return var9;
         } else {
            return FOOD_ANIMALS.contains(var3)
               ? findClosestMatch(
                  var0,
                  var1,
                  (class_1297)var8,
                  20.0,
                  var3x -> var3x != var4
                     && var3x.method_5805()
                     && !isClaimedByPlayer(var3x.method_5667(), var5)
                     && FOOD_ANIMALS.contains(entityPath(var3x))
                     && isPeacefulAssistTarget(var3x)
                     && isSafeSecondaryPrey(var3x)
               )
               : null;
         }
      }
   }

   private static class_1309 findClosestMatch(class_3218 var0, BoryaEntity var1, class_1297 var2, double var3, Predicate<class_1309> var5) {
      List var6 = var0.method_8390(class_1309.class, var2.method_5829().method_1014(var3), var5);
      class_1309 var7 = null;
      double var8 = Double.MAX_VALUE;

      for (class_1309 var11 : var6) {
         double var12 = var1.method_5858(var11);
         if (var12 < var8) {
            var8 = var12;
            var7 = var11;
         }
      }

      return var7;
   }

   private static boolean isClaimedByPlayer(UUID var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = PLAYER_CLAIMED_MOBS.get(var0);
      return var3 != null && var3 >= var1;
   }

   private static String pickStartHuntLine(String var0, boolean var1) {
      if (!var1) {
         return "Вижу цель! Сейчас помогу добить!";
      } else if ("pig".equals(var0)) {
         return "О, свинок на еду добываем? Ты бей эту, а я помогу с остальными!";
      } else if ("cow".equals(var0) || "mooshroom".equals(var0)) {
         return "Вижу, на коров охотишься! Займусь соседними — вдвоём быстрее!";
      } else if ("sheep".equals(var0)) {
         return "Овечек добываем? Я помогу с остальными рядом!";
      } else if ("chicken".equals(var0)) {
         return "О, курочек ловим? Помогу тебе с остальными!";
      } else if ("rabbit".equals(var0)) {
         return "Шустрые кролики! Я возьму на себя соседних!";
      } else {
         return FOOD_ANIMALS.contains(var0)
            ? "О, добываем еду? Я помогу разобраться с остальными такими же!"
            : "Понял, я помогу тебе разобраться с остальными такими же!";
      }
   }

   private static boolean hasActiveNearbyHostileTarget(BoryaEntity var0) {
      class_1309 var1 = var0.method_5968();
      return (var1 instanceof class_1588 || var1 instanceof class_1569) && var1.method_5805() && var0.method_5858(var1) <= 100.0;
   }

   public static void tossStackToPlayer(BoryaEntity var0, class_3218 var1, class_3222 var2, class_1799 var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.method_7960()) {
         class_243 var4 = var0.method_33571().method_1031(0.0, -0.25, 0.0);
         class_243 var5 = var2.method_19538().method_1031(0.0, 0.9, 0.0);
         class_243 var6 = var5.method_1020(var4);
         double var7 = Math.max(0.2, var6.method_1033());
         double var9 = Math.min(0.32, 0.14 + var7 * 0.06);
         class_243 var11 = new class_243(var6.field_1352 / var7 * var9, 0.18, var6.field_1350 / var7 * var9);
         class_1542 var12 = new class_1542(var1, var4.field_1352, var4.field_1351, var4.field_1350, var3);
         var12.method_18799(var11);
         var12.method_6982(4);
         var1.method_8649(var12);
      }
   }

   private static void collectNearbyFoodDrops(BoryaEntity var0, class_3218 var1, CoopHuntHelper.HuntState var2) {
      for (class_1542 var5 : var1.method_8390(
         class_1542.class, var0.method_5829().method_1014(5.0), var0x -> var0x.method_5805() && !var0x.method_6983().method_7960()
      )) {
         class_1799 var6 = var5.method_6983();
         String var7 = class_7923.field_41178.method_10221(var6.method_7909()).method_12832().toLowerCase(Locale.ROOT);
         boolean var8 = var6.method_57824(class_9334.field_50075) != null
            || var7.contains("beef")
            || var7.contains("porkchop")
            || var7.contains("mutton")
            || var7.contains("chicken")
            || var7.contains("rabbit")
            || var7.equals("leather")
            || var7.contains("wool")
            || var7.equals("feather")
            || var7.equals("ink_sac");
         if (var8) {
            var2.collectedFood.add(var6.method_7972());
            var5.method_31472();
         }
      }
   }

   private static void finishAndDropLeftovers(BoryaEntity var0, class_3218 var1, CoopHuntHelper.HuntState var2) {
      for (class_1799 var4 : var2.collectedFood) {
         if (!var4.method_7960()) {
            AddonBoryaState.stowOrDrop(var0, var4);
         }
      }

      var2.collectedFood.clear();
   }

   private static boolean isSafeSecondaryPrey(class_1309 var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof class_1296 var1 && var1.method_6109()) {
         return false;
      } else if (var0 instanceof class_1321 var2 && var2.method_6181()) {
         return false;
      } else {
         return var0.method_16914() ? false : !(var0 instanceof class_9817 var3 && var3.method_60953());
      }
   }

   private static boolean isHoldingFarmToolOrFeed(class_3222 var0) {
      class_1799 var1 = var0.method_6047();
      if (var1.method_7960()) {
         return false;
      } else if (!var1.method_31574(class_1802.field_8868) && !var1.method_31574(class_1802.field_8550)) {
         String var2 = class_7923.field_41178.method_10221(var1.method_7909()).method_12832().toLowerCase(Locale.ROOT);
         return var2.equals("lead")
            || var2.equals("wheat")
            || var2.equals("carrot")
            || var2.equals("potato")
            || var2.equals("beetroot")
            || var2.contains("seeds");
      } else {
         return true;
      }
   }

   private static String entityPath(class_1297 var0) {
      try {
         return class_7923.field_41177.method_10221(var0.method_5864()).method_12832().toLowerCase(Locale.ROOT);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static final class HuntState {
      UUID playerUuid;
      UUID currentTargetUuid;
      String speciesPath;
      boolean targetedSibling;
      int reactionWaitTicks;
      boolean spokeStart;
      int remainingKills;
      int attackCd;
      boolean enteredMelee;
      int lootWaitTicks;
      boolean delivering;
      long lastRepathTick;
      double lastPathX;
      double lastPathZ;
      final List<class_1799> collectedFood = new ArrayList<>();
      long untilTick;
   }
}
