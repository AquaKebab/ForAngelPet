package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1295;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1510;
import net.minecraft.class_1511;
import net.minecraft.class_1521;
import net.minecraft.class_1527;
import net.minecraft.class_1665;
import net.minecraft.class_1667;
import net.minecraft.class_1670;
import net.minecraft.class_1743;
import net.minecraft.class_1744;
import net.minecraft.class_1747;
import net.minecraft.class_1753;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1829;
import net.minecraft.class_1832;
import net.minecraft.class_1834;
import net.minecraft.class_1887;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.class_1665.class_1666;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.server.MinecraftServer;

public final class DragonFightHelper {
   private static final Map<UUID, DragonFightHelper.DragonState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> SHOCKED_BORYAS = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final String[] DRAGON_FIRST_SHOCK = new String[]{
      "ЧТО ЭТО ЗА ГРОМАДНЫЙ ЧЁРНЫЙ ДРАКОН?! У МЕНЯ ШЕРСТЬ ДЫБОМ!! ОН ЖЕ ОГРОМНЫЙ!!",
      "ОГО-ОГО!! ЭТО ЖЕ ДРАКОН КРАЯ!! У меня аж лапы подкосились, но я тебя не брошу!",
      "МАМОЧКИ, ДРАКОН!! Настоящий летающий дракон!! Держись, будем ломать его кристаллы!"
   };
   private static final String[] CRYSTAL_BOW_LINES = new String[]{
      "Вижу кристалл на башне, натягиваю лук!",
      "Щас сниму этот фиолетовый кристалл стрелой!",
      "Занимаю позицию и бью по кристаллу из лука!",
      "Цель на кристалл, лови стрелу!"
   };
   private static final String[] CRYSTAL_ELYTRA_LINES = new String[]{
      "Взлетаю на элитрах прямо к кристаллу!", "Сейчас с воздуха разнесу эту башню на элитрах!", "Запускаю фейерверк, лечу ломать кристалл!"
   };
   private static final String[] CRYSTAL_PILLAR_LINES = new String[]{
      "Стрел нет или решётка мешает, строюсь на башню руками!",
      "Лезу блоками к кристаллу, прикрой снизу!",
      "Раз стрелять нельзя, поднимусь столбом прямо к кристаллу!"
   };
   private static final String[] DRAGON_CRIT_LINES = new String[]{
      "Дракон сел! Бью критами прямо в голову!", "Лови крит, ящерица крылатая!", "Получай по башке! Накидываю критами!"
   };
   private static final String[] DRAGON_VICTORY_LINES = new String[]{
      "МЫ ПОБЕДИЛИ ДРАКОНА!! МЫ ЭТО СДЕЛАЛИ!! УРААА, МЯУ!!",
      "ОН ПОВЕРЖЕН!! Мы одолели Дракона Края!! Лучшая команда в мире!",
      "ПОБЕДА!! Вот это битва была!! У меня до сих пор хвост трясётся от радости!!"
   };

   private DragonFightHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      SHOCKED_BORYAS.clear();
   }

   public static boolean isDragonAlive(class_3218 var0) {
      return var0 != null && PortalAndDimensionHelper.isEnd(var0) && !var0.method_18776().isEmpty();
   }

   public static boolean isManualFocusActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      DragonFightHelper.DragonState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.manualFocusRequested;
   }

   public static boolean isControllingBorya(BoryaEntity var0) {
      if (var0 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         if (var0.method_37908() instanceof class_3218 var1 && isDragonAlive(var1)) {
            DragonFightHelper.DragonState var3 = STATES.get(var0.method_5667());
            return var3 != null && var3.controllingActive && !var3.pausedByPlayer;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isProtectedFromCrystalBlast(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      DragonFightHelper.DragonState var3 = STATES.get(var0.method_5667());
      return var3 != null && var1 <= var3.crystalBlastSafeUntilTick;
   }

   public static boolean isHoldingPortalCritStance(BoryaEntity var0) {
      if (!isControllingBorya(var0)) {
         return false;
      }

      DragonFightHelper.DragonState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.holdingPortalCritStance;
   }

   public static void stopManualFocus(BoryaEntity var0) {
      if (var0 != null) {
         DragonFightHelper.DragonState var1 = STATES.get(var0.method_5667());
         if (var1 != null) {
            long var2 = var0.method_37908() != null ? var0.method_37908().method_8510() : 0L;
            var1.manualFocusRequested = false;
            var1.pausedByPlayer = true;
            var1.controllingActive = false;
            var1.holdingPortalCritStance = false;
            cancelBowDraw(var0, var1, var2);
            var1.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
            var1.currentCrystalId = null;
            var1.elytraTargetPos = null;
            var1.elytraLandedOnTower = false;
            var1.cageRetreatPhase = false;
            var1.critJumpPending = false;
            if (var0.method_37908() instanceof class_3218 var4 && ElytraFlightHelper.isTargetFlightActive(var0)) {
               ElytraFlightHelper.stopTargetFlight(var0, var4, var4.method_8510());
            }
         }
      }
   }

   public static boolean toggleDragonHelp(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      DragonFightHelper.DragonState var3 = STATES.get(var0.method_5667());
      if (var3 != null && (var3.manualFocusRequested || var3.controllingActive && !var3.pausedByPlayer)) {
         stopManualFocus(var0);
         var0.method_5942().method_6340();
         AddonSpeech.speakExact(var0, "Хорошо, отхожу от Дракона, держусь рядом с тобой!", "спокойно", 3, null, var2 != null ? var2.method_33571() : null);
         return true;
      } else {
         return requestDragonHelp(var0, var1, var2);
      }
   }

   public static boolean requestDragonHelp(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (PortalAndDimensionHelper.isEnd(var1) && isDragonAlive(var1)) {
         long var3 = var1.method_8510();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 2400L);
         DragonFightHelper.DragonState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new DragonFightHelper.DragonState());
         var5.pausedByPlayer = false;
         var5.manualFocusRequested = true;
         var5.manualFocusUntilTick = var3 + 3600L;
         var5.nextBowShotTick = 0L;
         var5.nextMeleeHitTick = 0L;
         var5.currentCrystalId = null;
         var5.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
         var5.elytraTargetPos = null;
         var5.elytraLandedOnTower = false;
         var5.cageRetreatPhase = false;
         var5.placedShieldBlockForCrystal = false;
         List var6 = var1.method_8390(class_1511.class, var0.method_5829().method_1014(128.0), class_1297::method_5805);
         if (!var6.isEmpty()) {
            var5.hadCrystalsAlive = true;
            var5.announcedAllCrystalsGone = false;
            if (canShootBow(var0, var1)) {
               AddonSpeech.speakExact(
                  var0,
                  "Есть! Вижу кристаллы (" + var6.size() + " шт.), сбиваю их, а потом сразу к порталу на Дракона!",
                  "злой",
                  11,
                  null,
                  ((class_1511)var6.get(0)).method_19538()
               );
            } else if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
               AddonSpeech.speakExact(
                  var0, "Есть! Взлетаю на элитрах сносить кристаллы (" + var6.size() + " шт.)!", "злой", 11, null, ((class_1511)var6.get(0)).method_19538()
               );
            } else {
               AddonSpeech.speakExact(
                  var0,
                  "Стрел нет, буду строиться блоками к башням и ломать кристаллы (" + var6.size() + " шт.)!",
                  "злой",
                  11,
                  null,
                  ((class_1511)var6.get(0)).method_19538()
               );
            }
         } else {
            var5.announcedAllCrystalsGone = true;
            AddonSpeech.speakExact(
               var0,
               "Кристаллов уже нет, бегу к центру портала ждать Дракона и бить его критами!",
               "злой",
               11,
               null,
               ((class_1510)var1.method_18776().get(0)).method_19538()
            );
         }

         return true;
      } else {
         AddonSpeech.speakExact(
            var0, "Дракона Края тут сейчас нет, можно спокойно исследовать мир!", "радость", 9, null, var2 != null ? var2.method_33571() : null
         );
         return true;
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
   }

   public static void tickEveryTick(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null && PortalAndDimensionHelper.isEnd(var1)) {
         if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
            DragonFightHelper.DragonState var9 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new DragonFightHelper.DragonState());
            if (isBowStack(var0.method_6047())) {
               if (var9.bowHeldTicks < 100) {
                  var9.bowHeldTicks++;
               }
            } else {
               var9.bowHeldTicks = 0;
            }

            List var5 = var1.method_18776();
            if (var5.isEmpty()) {
               var9.controllingActive = false;
               var9.holdingPortalCritStance = false;
               cancelBowDraw(var0, var9, var2);
               if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                  ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
               }

               if (var9.sawDragonAlive) {
                  var9.sawDragonAlive = false;
                  var9.manualFocusRequested = false;
                  var9.pausedByPlayer = false;
                  var9.hadCrystalsAlive = false;
                  var9.announcedAllCrystalsGone = false;
                  var9.currentCrystalId = null;
                  var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                  var9.elytraTargetPos = null;
                  var9.elytraLandedOnTower = false;
                  var9.cageRetreatPhase = false;
                  MinecraftServer var10 = var1.method_8503();
                  if (var10 != null) {
                     AddonSkillsData.get(var10).addXp(var10, AddonBranch.END, 120);
                  }

                  var0.eyes().лицоРеплики(9, 5.0F);
                  var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 20, 0.7, 0.7, 0.7, 0.08);
                  var1.method_14199(class_2398.field_11248, var0.method_23317(), var0.method_23318() + 1.4, var0.method_23321(), 18, 0.5, 0.6, 0.5, 0.12);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.9F, 1.25F);
                  AddonSpeech.speakExact(var0, DRAGON_VICTORY_LINES[RNG.nextInt(DRAGON_VICTORY_LINES.length)], "радость", 9, "CELEBRATE_HOP", null);
               }
            } else {
               class_1510 var6 = (class_1510)var5.get(0);
               if (var6.method_5805() && !(var6.method_6032() <= 0.0F)) {
                  var9.sawDragonAlive = true;
                  if (var9.manualFocusRequested && var2 > var9.manualFocusUntilTick) {
                     var9.manualFocusRequested = false;
                  }

                  if (SHOCKED_BORYAS.add(var0.method_5667())) {
                     var0.eyes().вздрогнуть(var6.method_19538(), 60);
                     var0.eyes().лицоРеплики(5, 5.0F);
                     AddonSpeech.speakExact(var0, DRAGON_FIRST_SHOCK[RNG.nextInt(DRAGON_FIRST_SHOCK.length)], "испуг", 5, "SHOCK_BACK", var6.method_19538());
                     var9.nextDragonLineTick = var2 + 200L;
                  }

                  if (var9.pausedByPlayer || !CoreBugFixHooks.canBoryaFight()) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else if (ElytraFlightHelper.isFlying(var0) && !ElytraFlightHelper.isTargetFlightActive(var0)) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else if (PortalAndDimensionHelper.isEnteringPortal(var0)) {
                     var9.controllingActive = false;
                     var9.holdingPortalCritStance = false;
                     cancelBowDraw(var0, var9, var2);
                  } else {
                     boolean var7 = var0.meters() != null && var0.meters().value("сытость") <= 2.5;
                     if ((var7 || var0.method_6032() <= var0.method_6063() * 0.35F)
                        && !ElytraFlightHelper.isFlying(var0)
                        && var0.method_24828()
                        && !var9.holdingPortalCritStance
                        && BoryaCookingHelper.hasReadyFoodInBag(var0)) {
                        var9.controllingActive = false;
                        cancelBowDraw(var0, var9, var2);
                     } else {
                        var9.controllingActive = true;
                        if (ElytraFlightHelper.isFlying(var0) || !tickEmergencyDodge(var0, var1, var6, var9, var2)) {
                           List var8 = var1.method_8390(class_1511.class, var0.method_5829().method_1014(128.0), class_1297::method_5805);
                           if (!var8.isEmpty()) {
                              var9.holdingPortalCritStance = false;
                              var9.hadCrystalsAlive = true;
                              var9.announcedAllCrystalsGone = false;
                              tickCrystalPhase(var0, var1, var8, var9, var2);
                           } else {
                              if (var9.hadCrystalsAlive && !var9.announcedAllCrystalsGone) {
                                 var9.announcedAllCrystalsGone = true;
                                 var9.currentCrystalId = null;
                                 var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                                 var9.elytraTargetPos = null;
                                 var9.elytraLandedOnTower = false;
                                 var9.cageRetreatPhase = false;
                                 cancelBowDraw(var0, var9, var2);
                                 if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                                    ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
                                 }

                                 AddonSpeech.speakExact(
                                    var0, "ВСЕ КРИСТАЛЛЫ СЛОМАНЫ!! Бегу к центру портала ждать Дракона!", "злой", 11, "CELEBRATE_HOP", var6.method_19538()
                                 );
                              } else if (var9.crystalPlan != DragonFightHelper.CrystalPlan.NONE) {
                                 var9.currentCrystalId = null;
                                 var9.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                                 var9.elytraTargetPos = null;
                                 var9.elytraLandedOnTower = false;
                                 var9.cageRetreatPhase = false;
                                 cancelBowDraw(var0, var9, var2);
                                 if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                                    ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
                                 }
                              }

                              tickPortalAndDragonPhase(var0, var1, var6, var9, var2);
                           }
                        }
                     }
                  }
               } else {
                  var9.controllingActive = false;
                  var9.holdingPortalCritStance = false;
                  cancelBowDraw(var0, var9, var2);
               }
            }
         } else {
            DragonFightHelper.DragonState var4 = STATES.get(var0.method_5667());
            if (var4 != null) {
               var4.controllingActive = false;
               var4.holdingPortalCritStance = false;
               cancelBowDraw(var0, var4, var2);
               if (ElytraFlightHelper.isTargetFlightActive(var0)) {
                  ElytraFlightHelper.stopTargetFlight(var0, var1, var2);
               }
            }
         }
      }
   }

   private static boolean isSafeDodgeDirection(class_3218 var0, BoryaEntity var1, double var2, double var4) {
      for (double var9 : new double[]{1.2, 2.2}) {
         double var11 = var1.method_23317() + var2 * var9;
         double var13 = var1.method_23321() + var4 * var9;
         class_2338 var15 = class_2338.method_49637(var11, var1.method_23318(), var13);
         boolean var16 = false;

         for (int var17 = 0; var17 >= -3; var17--) {
            class_2338 var18 = var15.method_10069(0, var17, 0);
            if (!var0.method_8316(var18).method_15769()) {
               return false;
            }

            if (!var0.method_8320(var18).method_26220(var0, var18).method_1110()) {
               var16 = true;
               break;
            }
         }

         if (!var16) {
            return false;
         }
      }

      return true;
   }

   private static boolean tickEmergencyDodge(BoryaEntity var0, class_3218 var1, class_1510 var2, DragonFightHelper.DragonState var3, long var4) {
      List var6 = var1.method_8390(class_1670.class, var0.method_5829().method_1014(11.0), class_1297::method_5805);
      if (!var6.isEmpty()) {
         class_1670 var24 = (class_1670)var6.get(0);
         class_243 var26 = var24.method_18798();
         double var28 = -var26.field_1350;
         double var30 = var26.field_1352;
         double var32 = Math.hypot(var28, var30);
         if (var32 < 0.05) {
            var28 = var0.method_23317() - var24.method_23317();
            var30 = var0.method_23321() - var24.method_23321();
            var32 = Math.max(0.1, Math.hypot(var28, var30));
         }

         double var33 = var28 / var32;
         double var34 = var30 / var32;
         boolean var19 = isSafeDodgeDirection(var1, var0, var33, var34);
         if (!var19 && isSafeDodgeDirection(var1, var0, -var33, -var34)) {
            var33 = -var33;
            var34 = -var34;
            var19 = true;
         }

         cancelBowDraw(var0, var3, var4);
         if (var19) {
            var0.method_18800(var33 * 0.34, Math.max(var0.method_18798().field_1351, 0.14), var34 * 0.34);
            var0.field_6037 = true;
         }

         if (var4 >= var3.nextDodgeLineTick) {
            var3.nextDodgeLineTick = var4 + 180L;
            AddonSpeech.speakExact(var0, "Осторожно, шар дракона летит!! В сторону!", "испуг", 11, null, var24.method_19538());
         }

         return true;
      } else {
         List var7 = var1.method_8390(class_1295.class, var0.method_5829().method_1014(2.6), class_1297::method_5805);
         if (!var7.isEmpty()) {
            class_1295 var25 = (class_1295)var7.get(0);
            double var27 = var0.method_23317() - var25.method_23317();
            double var29 = var0.method_23321() - var25.method_23321();
            double var31 = Math.hypot(var27, var29);
            if (var31 < 0.1) {
               var27 = 1.0;
               var29 = 0.0;
               var31 = 1.0;
            }

            double var15 = var27 / var31;
            double var17 = var29 / var31;
            cancelBowDraw(var0, var3, var4);
            if (isSafeDodgeDirection(var1, var0, var15, var17)) {
               var0.method_18800(var15 * 0.3, var0.method_18798().field_1351, var17 * 0.3);
               var0.field_6037 = true;
               if (var4 % 6L == 0L) {
                  var0.method_5942().method_6337(var0.method_23317() + var15 * 4.5, var0.method_23318(), var0.method_23321() + var17 * 4.5, 1.3);
               }
            }

            return true;
         } else {
            class_1521 var8 = var2.method_6831().method_6864();
            boolean var9 = var8.method_6848() || var8.method_6849() == class_1527.field_7067 || var8.method_6849() == class_1527.field_7071;
            class_243 var10 = var2.method_18798();
            double var11 = Math.hypot(var10.field_1352, var10.field_1350);
            if (!var9 && !var3.holdingPortalCritStance && var0.method_5858(var2) < 100.0 && var11 > 0.3) {
               class_243 var13 = var0.method_19538().method_1020(var2.method_19538());
               if (var13.field_1352 * var10.field_1352 + var13.field_1350 * var10.field_1350 > 0.0) {
                  double var14 = -var10.field_1350;
                  double var16 = var10.field_1352;
                  double var18 = Math.max(0.1, Math.hypot(var14, var16));
                  double var20 = var14 / var18;
                  double var22 = var16 / var18;
                  if (!isSafeDodgeDirection(var1, var0, var20, var22)) {
                     if (!isSafeDodgeDirection(var1, var0, -var20, -var22)) {
                        return false;
                     }

                     var20 = -var20;
                     var22 = -var22;
                  }

                  cancelBowDraw(var0, var3, var4);
                  var0.method_18800(var20 * 0.32, var0.method_18798().field_1351, var22 * 0.32);
                  var0.field_6037 = true;
                  if (var4 >= var3.nextDodgeLineTick) {
                     var3.nextDodgeLineTick = var4 + 220L;
                     AddonSpeech.speakExact(var0, "Дракон пикирует!! Отскакиваем!", "испуг", 5, null, var2.method_19538());
                  }

                  return true;
               }
            }

            return false;
         }
      }
   }

   private static void tickCrystalPhase(BoryaEntity var0, class_3218 var1, List<class_1511> var2, DragonFightHelper.DragonState var3, long var4) {
      class_1511 var6 = findCrystalById(var2, var3.currentCrystalId);
      if (var6 == null || var3.crystalPlan == DragonFightHelper.CrystalPlan.NONE || var4 > var3.planTimeoutTick) {
         cancelBowDraw(var0, var3, var4);
         if (ElytraFlightHelper.isTargetFlightActive(var0)) {
            ElytraFlightHelper.stopTargetFlight(var0, var1, var4);
         }

         chooseCrystalAndStrategy(var0, var1, var2, var3, var4);
         var6 = findCrystalById(var2, var3.currentCrystalId);
         if (var6 == null) {
            return;
         }
      }

      switch (var3.crystalPlan) {
         case BOW:
            tickCrystalBow(var0, var1, var6, var3, var4);
            break;
         case ELYTRA:
            tickCrystalElytra(var0, var1, var6, var3, var4);
            break;
         case PILLAR:
            tickCrystalPillar(var0, var1, var6, var3, var4);
            break;
         default:
            var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
      }
   }

   private static void chooseCrystalAndStrategy(BoryaEntity var0, class_3218 var1, List<class_1511> var2, DragonFightHelper.DragonState var3, long var4) {
      boolean var6 = canShootBow(var0, var1);
      boolean var7 = ElytraFlightHelper.canLaunchWithElytra(var0, var1);
      boolean var8 = countBuildingBlocks(var0) >= 4 || !findPickaxe(var0).method_7960();
      class_1511 var9 = null;
      double var10 = Double.MAX_VALUE;

      for (class_1511 var13 : var2) {
         double var14 = Math.sqrt(var0.method_5858(var13));
         boolean var16 = isCrystalCaged(var1, var13);
         double var17 = var14;
         if (var16 && var6 && !var7) {
            var17 += 18.0;
         }

         if (var17 < var10) {
            var10 = var17;
            var9 = var13;
         }
      }

      if (var9 != null) {
         boolean var19 = isCrystalCaged(var1, var9);
         DragonFightHelper.CrystalPlan var20;
         if (var19) {
            if (var7) {
               var20 = DragonFightHelper.CrystalPlan.ELYTRA;
            } else if (var8) {
               var20 = DragonFightHelper.CrystalPlan.PILLAR;
            } else if (var6) {
               var20 = DragonFightHelper.CrystalPlan.BOW;
            } else {
               var20 = DragonFightHelper.CrystalPlan.PILLAR;
            }
         } else if (var6 && var7) {
            double var21 = var0.method_5858(var9);
            float var22 = var21 > 1024.0 ? 0.35F : 0.2F;
            var20 = RNG.nextFloat() < var22 ? DragonFightHelper.CrystalPlan.ELYTRA : DragonFightHelper.CrystalPlan.BOW;
         } else if (var6) {
            var20 = DragonFightHelper.CrystalPlan.BOW;
         } else if (var7) {
            var20 = DragonFightHelper.CrystalPlan.ELYTRA;
         } else {
            var20 = DragonFightHelper.CrystalPlan.PILLAR;
         }

         var3.currentCrystalId = var9.method_5667();
         var3.crystalPlan = var20;
         var3.planChosenTick = var4;
         var3.planTimeoutTick = var4 + (var20 == DragonFightHelper.CrystalPlan.PILLAR ? 900L : 520L);
         var3.bowBlockedTicks = 0;
         var3.bowMissCrystalId = var9.method_5667();
         var3.consecutiveCrystalShots = 0;
         var3.pillarBasePos = null;
         var3.pillarBlocksPlaced = 0;
         var3.pillarStuckTicks = 0;
         var3.elytraAssaultActive = false;
         var3.elytraTargetPos = null;
         var3.elytraLandedOnTower = false;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         if (var4 >= var3.nextDragonLineTick && !var0.bubble().говорит()) {
            var3.nextDragonLineTick = var4 + 220L;
            if (var20 == DragonFightHelper.CrystalPlan.BOW) {
               AddonSpeech.speakExact(var0, CRYSTAL_BOW_LINES[RNG.nextInt(CRYSTAL_BOW_LINES.length)], "злой", 11, null, var9.method_19538());
            } else if (var20 == DragonFightHelper.CrystalPlan.ELYTRA) {
               AddonSpeech.speakExact(var0, CRYSTAL_ELYTRA_LINES[RNG.nextInt(CRYSTAL_ELYTRA_LINES.length)], "радость", 9, null, var9.method_19538());
            } else {
               AddonSpeech.speakExact(var0, CRYSTAL_PILLAR_LINES[RNG.nextInt(CRYSTAL_PILLAR_LINES.length)], "злой", 11, null, var9.method_19538());
            }
         }
      }
   }

   private static void tickCrystalBow(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonFightHelper.DragonState var3, long var4) {
      if (!canShootBow(var0, var1)) {
         cancelBowDraw(var0, var3, var4);
         if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
            var3.elytraTargetPos = null;
            var3.elytraLandedOnTower = false;
            var3.planTimeoutTick = var4 + 520L;
            AddonSpeech.speakExact(var0, "Стрелы кончились! Взлетаю на элитрах к кристаллу!", "злой", 11, null, var2.method_19538());
         } else {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
            var3.planTimeoutTick = var4 + 900L;
            AddonSpeech.speakExact(var0, "Стрелы кончились! Строюсь к башне руками!", "злой", 11, null, var2.method_19538());
         }
      } else {
         if (!isBowStack(var0.method_6047())) {
            equipBestBow(var0);
            var3.bowHeldTicks = 0;
         }

         class_243 var6 = var2.method_19538().method_1031(0.0, 1.15, 0.0);
         double var7 = Math.hypot(var2.method_23317() - var0.method_23317(), var2.method_23321() - var0.method_23321());
         boolean var9 = hasClearBowShot(var1, var0, var6);
         boolean var10 = isPerchedHighOnTower(var1, var0);
         double var11 = var10 ? 74.0 : 52.0;
         boolean var13 = var7 >= 8.0 && var7 <= var11;
         boolean var14 = var2.method_5667().equals(var3.bowMissCrystalId) && var3.consecutiveCrystalShots >= 3;
         if (var3.drawingBow) {
            if (var9 && !(var7 > var11 + 6.0) && !var14) {
               tickActiveBowDraw(var0, var1, var2, var6, var3, var4);
               return;
            }

            cancelBowDraw(var0, var3, var4);
         }

         if (var14) {
            var3.consecutiveCrystalShots = 0;
            var3.bowBlockedTicks = 0;
            if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
               var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
               var3.elytraTargetPos = null;
               var3.elytraLandedOnTower = false;
               var3.planTimeoutTick = var4 + 520L;
            } else {
               var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
               var3.planTimeoutTick = var4 + 900L;
            }
         } else if (var9 && var13) {
            var3.bowBlockedTicks = 0;
            var0.method_5942().method_6340();
            aimBodyAndHeadAt(var0, var6);
            if (var4 >= var3.nextBowShotTick) {
               startBowDraw(var0, var3, var2, var6, false, var4);
            }
         } else {
            var3.bowBlockedTicks++;
            if (var10 && var3.bowBlockedTicks >= 16) {
               var3.bowBlockedTicks = 0;
               descendSafelyFromTowerToward(var0, var1, var2.method_19538(), var3, var4);
            } else if (var3.bowBlockedTicks > 85) {
               if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.ELYTRA;
                  var3.elytraTargetPos = null;
                  var3.elytraLandedOnTower = false;
                  var3.planTimeoutTick = var4 + 520L;
               } else {
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
                  var3.planTimeoutTick = var4 + 900L;
               }

               var3.bowBlockedTicks = 0;
            } else {
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 14L;
                  class_2338 var15 = findGoodBowVantagePos(var1, var0, var2);
                  if (var15 != null) {
                     var0.method_5942().method_6337(var15.method_10263() + 0.5, var15.method_10264(), var15.method_10260() + 0.5, 1.25);
                  } else {
                     double var16 = var2.method_23317() - var0.method_23317();
                     double var18 = var2.method_23321() - var0.method_23321();
                     double var20 = Math.max(0.1, Math.hypot(var16, var18));
                     double var22;
                     double var24;
                     if (var7 < 9.0) {
                        var22 = var0.method_23317() - var16 / var20 * 11.0;
                        var24 = var0.method_23321() - var18 / var20 * 11.0;
                     } else if (var7 > 34.0) {
                        var22 = var0.method_23317() + var16 / var20 * 12.0;
                        var24 = var0.method_23321() + var18 / var20 * 12.0;
                     } else {
                        var22 = var0.method_23317() - var18 / var20 * 10.0;
                        var24 = var0.method_23321() + var16 / var20 * 10.0;
                     }

                     var0.method_5942().method_6337(var22, var0.method_23318(), var24, 1.22);
                  }
               }

               aimBodyAndHeadAt(var0, var6);
            }
         }
      }
   }

   private static void tickCrystalElytra(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonFightHelper.DragonState var3, long var4) {
      class_243 var6 = var2.method_19538();
      double var7 = Math.hypot(var0.method_23317() - var6.field_1352, var0.method_23321() - var6.field_1350);
      if (var3.elytraTargetPos == null) {
         var3.elytraTargetPos = computeFixedTowerLandingSpot(var1, var0, var2);
      }

      if (!var3.elytraLandedOnTower && var0.method_23318() >= var6.field_1351 - 3.0 && var7 <= 5.8) {
         if (ElytraFlightHelper.isTargetFlightActive(var0)) {
            ElytraFlightHelper.stopTargetFlight(var0, var1, var4);
         }

         var3.elytraLandedOnTower = true;
         var3.elytraAssaultActive = false;
      }

      if (var3.elytraLandedOnTower) {
         if (!(var0.method_23318() < var6.field_1351 - 7.5)) {
            tickTowerTopCrystalDestroy(var0, var1, var2, var3, var4);
            return;
         }

         var3.elytraLandedOnTower = false;
         var3.elytraTargetPos = null;
         if (canShootBow(var0, var1) && (!isCrystalCaged(var1, var2) || var3.cageBarsBrokenForCrystal > 0)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.BOW;
            var3.planTimeoutTick = var4 + 460L;
            return;
         }
      }

      if (ElytraFlightHelper.isTargetFlightActive(var0)) {
         ElytraFlightHelper.updateTargetFlight(var0, var3.elytraTargetPos, var4);
      } else if (ElytraFlightHelper.canLaunchWithElytra(var0, var1) && ElytraFlightHelper.startTargetFlight(var0, var1, var3.elytraTargetPos, var4)) {
         var3.elytraAssaultActive = true;
         var3.elytraAssaultStartTick = var4;
      } else {
         var3.elytraTargetPos = null;
         if (canShootBow(var0, var1) && !isCrystalCaged(var1, var2)) {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.BOW;
            var3.planTimeoutTick = var4 + 440L;
         } else {
            var3.crystalPlan = DragonFightHelper.CrystalPlan.PILLAR;
            var3.planTimeoutTick = var4 + 900L;
         }
      }
   }

   private static void tickCrystalPillar(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonFightHelper.DragonState var3, long var4) {
      class_243 var6 = var2.method_19538();
      double var7 = var0.method_19538().method_1022(var6);
      boolean var9 = !isCrystalCaged(var1, var2);
      double var10 = var9 ? var6.field_1351 - 1.15 : var6.field_1351 - 1.65;
      if ((!(var7 <= 5.5) || !(var0.method_23318() >= var10)) && (!var3.cageRetreatPhase || !var2.method_5667().equals(var3.cageBreachedCrystalId))) {
         if (var0.method_23318() >= var6.field_1351 - 1.2 && var7 > 4.5) {
            double var27 = var6.field_1352 - var0.method_23317();
            double var28 = var6.field_1350 - var0.method_23321();
            double var29 = Math.max(0.1, Math.hypot(var27, var28));
            var0.method_5942().method_6337(var6.field_1352, var6.field_1351, var6.field_1350, 1.2);
            var0.method_18800(var27 / var29 * 0.16, var0.method_18798().field_1351, var28 / var29 * 0.16);
            var0.field_6037 = true;
            aimBodyAndHeadAt(var0, var6.method_1031(0.0, 0.8, 0.0));
         } else if (countBuildingBlocks(var0) < 4) {
            class_2338 var26 = findNearbyEndStoneToHarvest(var1, var0.method_24515());
            if (var26 != null) {
               if (var0.method_24515().method_10262(var26) > 12.0) {
                  if (var4 >= var3.nextNavTick) {
                     var3.nextNavTick = var4 + 12L;
                     var0.method_5942().method_6337(var26.method_10263() + 0.5, var26.method_10264() + 1.0, var26.method_10260() + 0.5, 1.2);
                  }
               } else {
                  var0.method_5942().method_6340();
                  equipPickaxe(var0);
                  aimBodyAndHeadAt(var0, class_243.method_24953(var26));
                  if (var4 >= var3.nextCageMineTick) {
                     var3.nextCageMineTick = var4 + 14L;
                     class_2680 var13 = var1.method_8320(var26);
                     var0.method_6104(class_1268.field_5808);
                     var1.method_14199(
                        new class_2388(class_2398.field_11217, var13),
                        var26.method_10263() + 0.5,
                        var26.method_10264() + 0.5,
                        var26.method_10260() + 0.5,
                        8,
                        0.25,
                        0.25,
                        0.25,
                        0.05
                     );
                     var1.method_8396(null, var26, var13.method_26231().method_10595(), class_3419.field_15245, 0.7F, 1.0F);
                     var1.method_8651(var26, false, var0);
                     AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_20399, 1));
                  }
               }
            } else {
               if (var4 >= var3.nextNoAmmoWarnTick && !var0.bubble().говорит()) {
                  var3.nextNoAmmoWarnTick = var4 + 360L;
                  AddonSpeech.speakExact(var0, "Нет ни стрел, ни блоков, чтобы залезть на башню! Кинь стрелы или блоки!", "вопрос", 6, null, null);
               }
            }
         } else {
            if (var3.pillarBasePos == null) {
               var3.pillarBasePos = findPillarClimbBase(var1, var0, var2);
               if (var3.pillarBasePos == null) {
                  var3.currentCrystalId = null;
                  var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
                  return;
               }
            }

            double var12 = Math.hypot(
               var0.method_23317() - (var3.pillarBasePos.method_10263() + 0.5), var0.method_23321() - (var3.pillarBasePos.method_10260() + 0.5)
            );
            if (var12 > 3.5 && var0.method_23318() > var3.pillarBasePos.method_10264() + 4.5) {
               descendSafelyFromTowerToward(var0, var1, class_243.method_24953(var3.pillarBasePos), var3, var4);
            } else if (var0.method_23318() <= var3.pillarBasePos.method_10264() + 1.5 && var12 > 1.35) {
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 10L;
                  var0.method_5942()
                     .method_6337(var3.pillarBasePos.method_10263() + 0.5, var3.pillarBasePos.method_10264(), var3.pillarBasePos.method_10260() + 0.5, 1.25);
               }
            } else {
               var0.method_5942().method_6340();
               double var14 = var3.pillarBasePos.method_10263() + 0.5;
               double var16 = var3.pillarBasePos.method_10260() + 0.5;
               double var18 = class_3532.method_15350((var14 - var0.method_23317()) * 0.25, -0.14, 0.14);
               double var20 = class_3532.method_15350((var16 - var0.method_23321()) * 0.25, -0.14, 0.14);
               class_2338 var22 = var0.method_24515().method_10086(2);
               class_2680 var23 = var1.method_8320(var22);
               if (var23.method_26215() || var23.method_27852(class_2246.field_10540) || var23.method_27852(class_2246.field_9987)) {
                  equipBuildingBlock(var0);
                  aimBodyAndHeadAt(var0, new class_243(var14, var0.method_23318() - 0.5, var16));
                  if (var0.method_24828() && var4 >= var3.nextPillarPlaceTick) {
                     var0.method_18800(var18, 0.44, var20);
                     var0.method_24830(false);
                     var0.field_6037 = true;
                     var3.pillarJumpStartTick = var4;
                     var3.pillarWaitingToPlace = true;
                  } else if (var3.pillarWaitingToPlace) {
                     class_2338 var24 = new class_2338(
                        var3.pillarBasePos.method_10263(), class_3532.method_15357(var0.method_23318() - 0.85), var3.pillarBasePos.method_10260()
                     );
                     if (var0.method_23318() >= var24.method_10264() + 0.92 && var1.method_8320(var24).method_45474()) {
                        class_2680 var25 = consumeOneBuildingBlock(var0);
                        if (var25 != null) {
                           var1.method_8652(var24, var25, 3);
                           var1.method_8396(null, var24, var25.method_26231().method_10598(), class_3419.field_15245, 0.75F, 1.0F);
                           var0.method_6104(class_1268.field_5808);
                           var3.pillarBlocksPlaced++;
                           var3.nextPillarPlaceTick = var4 + 7L;
                           var3.pillarWaitingToPlace = false;
                           var0.method_18800(var18, Math.min(var0.method_18798().field_1351, 0.05), var20);
                           var0.field_6037 = true;
                        } else {
                           var3.pillarWaitingToPlace = false;
                        }
                     } else if (var4 - var3.pillarJumpStartTick <= 12L && !var0.method_24828()) {
                        var0.method_18800(var18, var0.method_18798().field_1351, var20);
                        var0.field_6037 = true;
                     } else {
                        var3.pillarWaitingToPlace = false;
                        var3.nextPillarPlaceTick = var4 + 4L;
                     }
                  }
               } else if (var23.method_27852(class_2246.field_10576)) {
                  mineIronBarBlock(var0, var1, var22, var3, var4);
               } else {
                  if (var23.method_26214(var1, var22) >= 0.0F && var4 >= var3.nextCageMineTick) {
                     var3.nextCageMineTick = var4 + 10L;
                     equipPickaxe(var0);
                     var0.method_6104(class_1268.field_5808);
                     var1.method_8651(var22, true, var0);
                  }
               }
            }
         }
      } else {
         tickTowerTopCrystalDestroy(var0, var1, var2, var3, var4);
      }
   }

   private static void tickTowerTopCrystalDestroy(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonFightHelper.DragonState var3, long var4) {
      class_243 var6 = var2.method_19538();
      class_243 var7 = var6.method_1031(0.0, 0.75, 0.0);
      if (!var2.method_5667().equals(var3.cageBreachedCrystalId)) {
         var3.cageBreachedCrystalId = var2.method_5667();
         var3.cageBarsBrokenForCrystal = 0;
         var3.cageBreachedBarPos = null;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         var3.towerTopTicks = 0;
      }

      var3.towerTopTicks++;
      double var8 = Math.hypot(var0.method_23317() - var6.field_1352, var0.method_23321() - var6.field_1350);
      double var10 = var0.method_19538().method_1022(var6);
      boolean var12 = var8 < 1.85 && Math.abs(var0.method_23318() - var6.field_1351) <= 2.0;
      boolean var13 = var3.towerTopTicks >= 45 && var10 <= 6.2;
      if (var12 || var3.towerTopTicks >= 18 && var0.field_5976) {
         class_2338 var14 = findTouchingIronBar(var1, var0.method_24515());
         if (var14 != null && var3.cageBarsBrokenForCrystal < 4) {
            if (mineIronBarBlock(var0, var1, var14, var3, var4)) {
               var3.cageBarsBrokenForCrystal++;
            }

            return;
         }
      }

      if (!var12 && !var13) {
         if (!var3.cageRetreatPhase) {
            if (var3.cageBarsBrokenForCrystal == 0 && !hasClearBowShot(var1, var0, var7)) {
               class_2338 var40 = findSingleCageBarToBreak(var1, var0, var2);
               if (var40 != null) {
                  class_243 var15 = class_243.method_24953(var40);
                  if (var0.method_19538().method_1022(var15) > 4.2) {
                     double var46 = var15.field_1352 - var0.method_23317();
                     double var48 = var15.field_1350 - var0.method_23321();
                     double var49 = Math.max(0.1, Math.hypot(var46, var48));
                     var0.method_18800(var46 / var49 * 0.16, var0.method_18798().field_1351, var48 / var49 * 0.16);
                     var0.field_6037 = true;
                     aimBodyAndHeadAt(var0, var15);
                     return;
                  }

                  var0.method_5942().method_6340();
                  if (mineIronBarBlock(var0, var1, var40, var3, var4)) {
                     var3.cageBarsBrokenForCrystal++;
                     var3.cageBreachedBarPos = var40;
                     var3.cageRetreatPhase = true;
                     var3.cageRetreatStartTick = var4;
                     if (!var0.bubble().говорит()) {
                        AddonSpeech.speakExact(var0, "Пробил одну решётку, отхожу подальше чтобы не задело взрывом!", "злой", 11, null, var7);
                     }
                  }

                  return;
               }
            }

            var3.cageRetreatPhase = true;
            var3.cageRetreatStartTick = var4;
         }

         double var41;
         double var44;
         if (var3.cageBreachedBarPos != null) {
            var41 = var3.cageBreachedBarPos.method_10263() + 0.5 - var6.field_1352;
            var44 = var3.cageBreachedBarPos.method_10260() + 0.5 - var6.field_1350;
         } else {
            var41 = var0.method_23317() - var6.field_1352;
            var44 = var0.method_23321() - var6.field_1350;
         }

         double var47 = Math.hypot(var41, var44);
         if (var47 < 0.1) {
            var41 = 1.0;
            var44 = 0.0;
            var47 = 1.0;
         }

         var41 /= var47;
         var44 /= var47;
         double var20 = var0.method_19538().method_1022(var6);
         double var22 = Math.hypot(var0.method_23317() - var6.field_1352, var0.method_23321() - var6.field_1350);
         long var24 = var4 - var3.cageRetreatStartTick;
         if (var3.drawingBow) {
            if (canShootBow(var0, var1)) {
               var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 40L);
               tickActiveBowDraw(var0, var1, var2, var7, var3, var4);
               return;
            }

            cancelBowDraw(var0, var3, var4);
         }

         boolean var26 = canShootBow(var0, var1) && (!var2.method_5667().equals(var3.bowMissCrystalId) || var3.consecutiveCrystalShots < 1);
         if (var26) {
            if (!isBowStack(var0.method_6047())) {
               equipBestBow(var0);
               var3.bowHeldTicks = 0;
            }

            boolean var27 = var22 < 4.6 && var24 < 16L;
            if (var27) {
               double var28 = var0.method_23317() + var41 * 0.65;
               double var30 = var0.method_23321() + var44 * 0.65;
               double var32 = var0.method_23317() + var41 * 1.25;
               double var34 = var0.method_23321() + var44 * 1.25;
               boolean var36 = hasSolidSupportWithin(
                     var1, class_3532.method_15357(var28), class_3532.method_15357(var0.method_23318()), class_3532.method_15357(var30), 0
                  )
                  && hasSolidSupportWithin(
                     var1, class_3532.method_15357(var32), class_3532.method_15357(var0.method_23318()), class_3532.method_15357(var34), 0
                  );
               if (var36) {
                  var0.method_18800(var41 * 0.2, var0.method_18798().field_1351, var44 * 0.2);
                  var0.field_6037 = true;
                  aimBodyAndHeadAt(var0, var7);
                  return;
               }
            }

            boolean var53 = hasClearBowShot(var1, var0, var7);
            if (var53 && var22 >= 3.8 && var0.method_23320() >= var6.field_1351 + 0.15) {
               var0.method_5942().method_6340();
               aimBodyAndHeadAt(var0, var7);
               var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 55L);
               if (var4 >= var3.nextBowShotTick) {
                  startBowDraw(var0, var3, var2, var7, false, var4);
               }

               return;
            }

            if (!var53 && var3.cageBarsBrokenForCrystal < 2 && var24 >= 10L) {
               class_2338 var29 = findRayBlockingIronBar(var1, var0, var7);
               if (var29 != null && var0.method_19538().method_1022(class_243.method_24953(var29)) <= 4.6) {
                  if (mineIronBarBlock(var0, var1, var29, var3, var4)) {
                     var3.cageBarsBrokenForCrystal++;
                     var3.cageRetreatStartTick = var4;
                  }

                  return;
               }
            }

            if (var22 >= 3.8 && var24 < 20L) {
               aimBodyAndHeadAt(var0, var7);
               return;
            }
         }

         if (var22 < 3.0 && var24 < 12L) {
            double var50 = var0.method_23317() + var41 * 0.65;
            double var56 = var0.method_23321() + var44 * 0.65;
            double var31 = var0.method_23317() + var41 * 1.25;
            double var33 = var0.method_23321() + var44 * 1.25;
            if (hasSolidSupportWithin(var1, class_3532.method_15357(var50), class_3532.method_15357(var0.method_23318()), class_3532.method_15357(var56), 0)
               && hasSolidSupportWithin(var1, class_3532.method_15357(var31), class_3532.method_15357(var0.method_23318()), class_3532.method_15357(var33), 0)) {
               var0.method_18800(var41 * 0.2, var0.method_18798().field_1351, var44 * 0.2);
               var0.field_6037 = true;
               aimBodyAndHeadAt(var0, var7);
               return;
            }
         }

         if (!var3.placedShieldBlockForCrystal && var22 >= 2.2 && var0.method_23318() >= var6.field_1351 - 0.55 && countBuildingBlocks(var0) >= 1) {
            class_2338 var51 = class_2338.method_49637(
               var0.method_23317() - var41 * 1.15, class_3532.method_15357(var0.method_23318()), var0.method_23321() - var44 * 1.15
            );
            if (!var51.equals(var2.method_24515())
               && !var51.equals(var0.method_24515())
               && var1.method_8320(var51).method_45474()
               && !var1.method_8320(var51.method_10074()).method_26220(var1, var51.method_10074()).method_1110()) {
               equipBuildingBlock(var0);
               class_2680 var54 = consumeOneBuildingBlock(var0);
               if (var54 != null) {
                  var1.method_8652(var51, var54, 3);
                  var1.method_8396(null, var51, var54.method_26231().method_10598(), class_3419.field_15245, 0.75F, 1.0F);
                  var0.method_6104(class_1268.field_5808);
                  var3.placedShieldBlockForCrystal = true;
                  var3.cageRetreatStartTick = var4 - 6L;
                  return;
               }
            }

            var3.placedShieldBlockForCrystal = true;
         }

         boolean var52 = !isCrystalCaged(var1, var2);
         if (!var52 && var24 < 8L) {
            aimBodyAndHeadAt(var0, var7);
         } else if (!(var20 > 5.6)) {
            var0.method_5942().method_6340();
            equipBestMeleeWeapon(var0);
            aimBodyAndHeadAt(var0, var7);
            var0.method_6104(class_1268.field_5808);
            var3.crystalBlastSafeUntilTick = var4 + 85L;
            var2.method_5643(var1.method_48963().method_48812(var0), 2.0F);
            var0.method_6092(new class_1293(class_1294.field_5906, 140, 0, true, false));
            if (hasSolidSupportWithin(
               var1,
               class_3532.method_15357(var0.method_23317() + var41),
               class_3532.method_15357(var0.method_23318()),
               class_3532.method_15357(var0.method_23321() + var44),
               1
            )) {
               var0.method_18800(var41 * 0.22, 0.22, var44 * 0.22);
               var0.field_6037 = true;
            } else {
               var0.method_18800(0.0, 0.1, 0.0);
               var0.field_6037 = true;
            }

            var3.currentCrystalId = null;
            var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
            var3.pillarBasePos = null;
            var3.elytraTargetPos = null;
            var3.elytraLandedOnTower = false;
            var3.cageRetreatPhase = false;
            var3.placedShieldBlockForCrystal = false;
         } else {
            double var55 = var6.field_1352 - var0.method_23317();
            double var57 = var6.field_1350 - var0.method_23321();
            double var58 = Math.max(0.1, Math.hypot(var55, var57));
            double var59 = var0.field_5976 && var0.method_24828() ? 0.44 : var0.method_18798().field_1351;
            var0.method_18800(var55 / var58 * 0.16, var59, var57 / var58 * 0.16);
            var0.field_6037 = true;
            aimBodyAndHeadAt(var0, var7);
         }
      } else {
         if (var13 && var3.cageBarsBrokenForCrystal < 4) {
            class_2338 var37 = findRayBlockingIronBar(var1, var0, var7);
            if (var37 != null && var0.method_19538().method_1022(class_243.method_24953(var37)) <= 4.8) {
               if (mineIronBarBlock(var0, var1, var37, var3, var4)) {
                  var3.cageBarsBrokenForCrystal++;
               }

               return;
            }
         }

         cancelBowDraw(var0, var3, var4);
         var0.method_5942().method_6340();
         equipBestMeleeWeapon(var0);
         aimBodyAndHeadAt(var0, var7);
         var0.method_6104(class_1268.field_5808);
         var3.crystalBlastSafeUntilTick = var4 + 90L;
         var2.method_5643(var1.method_48963().method_48812(var0), 2.0F);
         var0.method_6092(new class_1293(class_1294.field_5906, 140, 0, true, false));
         double var38 = var0.method_23317() - var6.field_1352;
         double var16 = var0.method_23321() - var6.field_1350;
         double var18 = Math.hypot(var38, var16);
         if (var18 < 0.1) {
            var38 = 1.0;
            var16 = 0.0;
            var18 = 1.0;
         }

         var38 /= var18;
         var16 /= var18;
         var0.method_18800(var38 * 0.28, 0.24, var16 * 0.28);
         var0.field_6037 = true;
         var3.currentCrystalId = null;
         var3.crystalPlan = DragonFightHelper.CrystalPlan.NONE;
         var3.pillarBasePos = null;
         var3.elytraTargetPos = null;
         var3.elytraLandedOnTower = false;
         var3.cageRetreatPhase = false;
         var3.placedShieldBlockForCrystal = false;
         var3.towerTopTicks = 0;
      }
   }

   private static boolean isPerchedHighOnTower(class_3218 var0, BoryaEntity var1) {
      if (var0 != null && var1 != null && !(var1.method_23318() < 71.0)) {
         class_2338 var2 = var1.method_24515();

         for (int var3 = 1; var3 <= 4; var3++) {
            class_2680 var4 = var0.method_8320(var2.method_10087(var3));
            if (var4.method_27852(class_2246.field_10540) || var4.method_27852(class_2246.field_9987) || var4.method_27852(class_2246.field_10576)) {
               return true;
            }
         }

         int var7 = 0;

         for (class_2350 var5 : class_2353.field_11062) {
            class_2338 var6 = var2.method_10093(var5);
            if (!hasSolidSupportWithin(var0, var6.method_10263(), var6.method_10264(), var6.method_10260(), 4)) {
               var7++;
            }
         }

         return var7 >= 3;
      } else {
         return false;
      }
   }

   private static void descendSafelyFromTowerToward(BoryaEntity var0, class_3218 var1, class_243 var2, DragonFightHelper.DragonState var3, long var4) {
      if (var0 != null && var1 != null && var2 != null) {
         var0.method_6092(new class_1293(class_1294.field_5906, 160, 0, true, false));
         var3.crystalBlastSafeUntilTick = Math.max(var3.crystalBlastSafeUntilTick, var4 + 90L);
         if (ElytraFlightHelper.canLaunchWithElytra(var0, var1)) {
            class_243 var6 = new class_243(var2.field_1352, Math.max(64.0, var2.field_1351 + 4.0), var2.field_1350);
            if (ElytraFlightHelper.startTargetFlight(var0, var1, var6, var4)) {
               return;
            }
         }

         double var29 = Math.atan2(var2.field_1350 - var0.method_23321(), var2.field_1352 - var0.method_23317());
         double var8 = Math.atan2(-var0.method_23321(), -var0.method_23317());
         double var10 = Math.cos(var8);
         double var12 = Math.sin(var8);
         boolean var14 = false;
         double[] var15 = new double[]{0.0, 0.55, -0.55, 1.1, -1.1, 1.8, -1.8, Math.PI};

         for (double var19 : var15) {
            double var21 = var29 + var19;
            double var23 = Math.cos(var21);
            double var25 = Math.sin(var21);
            int var27 = class_3532.method_15357(var0.method_23317() + var23 * 5.0);
            int var28 = class_3532.method_15357(var0.method_23321() + var25 * 5.0);
            if (findSurfaceStandPos(var1, var27, var28, 64) != null) {
               var10 = var23;
               var12 = var25;
               var14 = true;
               break;
            }
         }

         if (!var14) {
            double var30 = Math.max(0.1, Math.hypot(-var0.method_23317(), -var0.method_23321()));
            var10 = -var0.method_23317() / var30;
            var12 = -var0.method_23321() / var30;
         }

         var0.method_5942().method_6340();
         double var31 = var0.method_24828() ? 0.36 : Math.max(-0.18, var0.method_18798().field_1351);
         var0.method_18800(var10 * 0.34, var31, var12 * 0.34);
         var0.field_6037 = true;
         var0.field_6017 = 0.0F;
         aimBodyAndHeadAt(var0, new class_243(var0.method_23317() + var10 * 6.0, var0.method_23318() - 2.0, var0.method_23321() + var12 * 6.0));
      }
   }

   private static boolean mineIronBarBlock(BoryaEntity var0, class_3218 var1, class_2338 var2, DragonFightHelper.DragonState var3, long var4) {
      equipPickaxe(var0);
      aimBodyAndHeadAt(var0, class_243.method_24953(var2));
      if (var4 >= var3.nextCageMineTick) {
         var3.nextCageMineTick = var4 + 12L;
         class_2680 var6 = var1.method_8320(var2);
         var0.method_6104(class_1268.field_5808);
         var1.method_14199(
            new class_2388(class_2398.field_11217, var6),
            var2.method_10263() + 0.5,
            var2.method_10264() + 0.5,
            var2.method_10260() + 0.5,
            8,
            0.25,
            0.25,
            0.25,
            0.05
         );
         var1.method_8396(null, var2, var6.method_26231().method_10595(), class_3419.field_15245, 0.8F, 1.0F);
         var1.method_8651(var2, false, var0);
         class_1799 var7 = var0.method_6047();
         if (var7.method_7963()) {
            var7.method_7970(1, var0, class_1304.field_6173);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void tickPortalAndDragonPhase(BoryaEntity var0, class_3218 var1, class_1510 var2, DragonFightHelper.DragonState var3, long var4) {
      class_2338 var6 = getEndPortalCenter(var1, var3);
      class_243 var7 = new class_243(var6.method_10263() + 0.5, var6.method_10264(), var6.method_10260() + 0.5);
      double var8 = Math.hypot(var0.method_23317() - var7.field_1352, var0.method_23321() - var7.field_1350);
      if (var8 > 9.0 && isPerchedHighOnTower(var1, var0)) {
         var3.holdingPortalCritStance = false;
         descendSafelyFromTowerToward(var0, var1, var7, var3, var4);
      } else {
         class_1521 var10 = var2.method_6831().method_6864();
         class_1527 var11 = var10.method_6849();
         boolean var12 = var10.method_6848() || var11 == class_1527.field_7067 || var11 == class_1527.field_7071;
         if (!var12) {
            var3.critJumpPending = false;
            var3.holdingPortalCritStance = var8 <= 3.2;
            if (var3.drawingBow) {
               class_243 var35 = predictDragonPosition(var0, var2);
               double var38 = var0.method_5858(var2);
               if (!(var38 > 3600.0) && hasClearBowShot(var1, var0, var35)) {
                  tickActiveBowDraw(var0, var1, var2, var35, var3, var4);
                  return;
               }

               cancelBowDraw(var0, var3, var4);
            }

            if (var8 > 3.2) {
               double var37 = var0.method_5858(var2);
               if (canShootBow(var0, var1) && var4 >= var3.nextBowShotTick && var37 >= 144.0 && var37 <= 2500.0) {
                  class_243 var39 = predictDragonPosition(var0, var2);
                  if (hasClearBowShot(var1, var0, var39)) {
                     var0.method_5942().method_6340();
                     startBowDraw(var0, var3, var2, var39, true, var4);
                     return;
                  }
               }

               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 10L;
                  class_243 var40 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.55);
                  var0.method_5942().method_6337(var40.field_1352, var40.field_1351, var40.field_1350, 1.35);
               }

               if (canShootBow(var0, var1)) {
                  if (!isBowStack(var0.method_6047())) {
                     equipBestBow(var0);
                     var3.bowHeldTicks = 0;
                  }
               } else {
                  equipBestMeleeWeapon(var0);
               }

               aimBodyAndHeadAt(var0, var2.method_19538());
            } else {
               var0.method_5942().method_6340();
               double var36 = var0.method_5858(var2);
               if (canShootBow(var0, var1)) {
                  if (!isBowStack(var0.method_6047())) {
                     equipBestBow(var0);
                     var3.bowHeldTicks = 0;
                  }

                  if (var4 >= var3.nextBowShotTick && var36 >= 100.0 && var36 <= 2704.0) {
                     class_243 var15 = predictDragonPosition(var0, var2);
                     if (hasClearBowShot(var1, var0, var15)) {
                        startBowDraw(var0, var3, var2, var15, true, var4);
                        return;
                     }
                  }
               } else {
                  equipBestMeleeWeapon(var0);
               }

               aimBodyAndHeadAt(var0, var2.method_19538());
            }
         } else if (var8 > 13.0) {
            var3.holdingPortalCritStance = false;
            if (!var10.method_6848() && canShootBow(var0, var1)) {
               class_243 var33 = var2.field_7017.method_19538();
               if (!isBowStack(var0.method_6047())) {
                  equipBestBow(var0);
                  var3.bowHeldTicks = 0;
               }

               if (var3.drawingBow) {
                  if (hasClearBowShot(var1, var0, var33)) {
                     tickActiveBowDraw(var0, var1, var2, var33, var3, var4);
                     return;
                  }

                  cancelBowDraw(var0, var3, var4);
               } else if (var4 >= var3.nextBowShotTick && hasClearBowShot(var1, var0, var33)) {
                  startBowDraw(var0, var3, var2, var33, true, var4);
                  return;
               }
            } else {
               cancelBowDraw(var0, var3, var4);
               equipBestMeleeWeapon(var0);
            }

            if (var4 >= var3.nextNavTick) {
               var3.nextNavTick = var4 + 8L;
               class_243 var34 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.5);
               var0.method_5942().method_6337(var34.field_1352, var34.field_1351, var34.field_1350, 1.4);
            }

            aimBodyAndHeadAt(var0, var2.field_7017.method_19538());
         } else {
            cancelBowDraw(var0, var3, var4);
            equipBestMeleeWeapon(var0);
            class_243 var13 = computePortalBasinCritSpot(var1, var0, var2, var6, 1.45);
            double var14 = Math.hypot(var0.method_23317() - var13.field_1352, var0.method_23321() - var13.field_1350);
            var3.holdingPortalCritStance = var8 <= 3.8;
            if (var3.holdingPortalCritStance) {
               class_243 var16 = var0.method_18798();
               double var17 = var0.method_23317() - var7.field_1352;
               double var19 = var0.method_23321() - var7.field_1350;
               double var21 = Math.max(0.1, Math.hypot(var17, var19));
               double var23 = (var16.field_1352 * var17 + var16.field_1350 * var19) / var21;
               if (var23 > 0.24) {
                  var0.method_18800(var16.field_1352 * 0.2, Math.min(var16.field_1351, 0.42), var16.field_1350 * 0.2);
                  var0.field_6037 = true;
               }
            }

            if (var14 > 1.15) {
               var3.critJumpPending = false;
               if (var4 >= var3.nextNavTick) {
                  var3.nextNavTick = var4 + 6L;
                  var0.method_5942().method_6337(var13.field_1352, var13.field_1351, var13.field_1350, 1.38);
               }

               if (var8 <= 6.5) {
                  double var42 = var13.field_1352 - var0.method_23317();
                  double var44 = var13.field_1350 - var0.method_23321();
                  double var45 = Math.max(0.1, Math.hypot(var42, var44));
                  double var46 = var0.method_18798().field_1351;
                  if (var0.method_24828() && (var0.field_5976 || var13.field_1351 > var0.method_23318() + 0.3)) {
                     var46 = 0.43;
                  }

                  var0.method_18800(var42 / var45 * 0.24, var46, var44 / var45 * 0.24);
                  var0.field_6037 = true;
               }

               aimBodyAndHeadAt(var0, var2.field_7017.method_19538());
            } else {
               class_243 var41 = var2.field_7017.method_19538();
               class_243 var43 = var2.method_19538().method_1031(0.0, 1.8, 0.0);
               double var18 = var0.method_5707(var41);
               double var20 = var0.method_5707(var43);
               double var22 = var0.method_5858(var2);
               boolean var24 = var18 <= 32.0;
               boolean var25 = var20 <= 32.0 || var22 <= 36.0;
               class_243 var26 = var24 ? var41 : var43;
               var0.method_5942().method_6340();
               aimBodyAndHeadAt(var0, var26);
               double var27 = class_3532.method_15350((var13.field_1352 - var0.method_23317()) * 0.18, -0.14, 0.14);
               double var29 = class_3532.method_15350((var13.field_1350 - var0.method_23321()) * 0.18, -0.14, 0.14);
               if (!var24 && !var25) {
                  var3.critJumpPending = false;
                  if (var14 > 0.45) {
                     var0.method_18800(var27, var0.method_18798().field_1351, var29);
                     var0.field_6037 = true;
                  }
               } else {
                  if (var4 >= var3.nextMeleeHitTick) {
                     if (!var3.critJumpPending && var0.method_24828()) {
                        var0.method_18800(var27, 0.42, var29);
                        var0.method_24830(false);
                        var0.field_6037 = true;
                        var3.critJumpPending = true;
                        var3.critJumpStartTick = var4;
                        return;
                     }

                     boolean var31 = !var0.method_24828() && var0.method_18798().field_1351 < -0.02;
                     boolean var32 = var3.critJumpPending && var4 - var3.critJumpStartTick >= 8L;
                     if (var31 || var32 || !var3.critJumpPending) {
                        var3.critJumpPending = false;
                        var3.nextMeleeHitTick = var4 + 16L;
                        performMeleeCritStrikeOnDragon(var0, var1, var2, var3, var4, var31 || var32, var24);
                     }
                  }
               }
            }
         }
      }
   }

   private static void performMeleeCritStrikeOnDragon(
      BoryaEntity var0, class_3218 var1, class_1510 var2, DragonFightHelper.DragonState var3, long var4, boolean var6, boolean var7
   ) {
      equipBestMeleeWeapon(var0);
      class_1799 var8 = var0.method_6047();
      float var9 = computeMeleeDamage(var1, var8, var2);
      float var10 = var6 ? var9 * 1.5F : var9;
      class_243 var11 = var7 ? var2.field_7017.method_19538() : var2.method_19538().method_1031(0.0, 1.8, 0.0);
      aimBodyAndHeadAt(var0, var11);
      var0.method_6104(class_1268.field_5808);
      class_1282 var12 = var1.method_48963().method_48812(var0);
      boolean var13 = var2.method_6816(var2.field_7017, var12, var10);
      if (!var13) {
         var2.method_5643(var12, var10);
      }

      if (!var8.method_7960() && var8.method_7963()) {
         var8.method_7970(1, var0, class_1304.field_6173);
         if (var0.bag() != null) {
            var0.bag().method_5431();
         }
      }

      var1.method_14199(class_2398.field_11205, var11.field_1352, var11.field_1351 + 0.4, var11.field_1350, var6 ? 14 : 7, 0.55, 0.45, 0.55, 0.14);
      var1.method_8396(null, var0.method_24515(), var6 ? class_3417.field_15016 : class_3417.field_14840, class_3419.field_15248, 0.95F, var6 ? 1.05F : 1.0F);
      if (var4 >= var3.nextDragonLineTick && !var0.bubble().говорит()) {
         var3.nextDragonLineTick = var4 + 240L;
         AddonSpeech.speakExact(var0, DRAGON_CRIT_LINES[RNG.nextInt(DRAGON_CRIT_LINES.length)], "злой", 11, null, var11);
      }
   }

   private static void startBowDraw(BoryaEntity var0, DragonFightHelper.DragonState var1, class_1297 var2, class_243 var3, boolean var4, long var5) {
      boolean var7 = isBowStack(var0.method_6047());
      if (!var7) {
         if (!equipBestBow(var0)) {
            return;
         }

         var1.bowHeldTicks = 0;
      }

      var0.method_5942().method_6340();
      var1.drawingBow = true;
      var1.bowDrawStarted = false;
      var1.bowDrawTicks = 0;
      var1.bowTargetId = var2 != null ? var2.method_5667() : null;
      var1.bowAimPos = var3;
      var1.bowTargetIsDragon = var4;
      aimBodyAndHeadAt(var0, var3);
      if (var1.bowHeldTicks >= 4 && var5 > var1.lastStopUseTick) {
         var0.method_6019(class_1268.field_5808);
         var1.bowDrawStarted = true;
      }
   }

   private static void tickActiveBowDraw(BoryaEntity var0, class_3218 var1, class_1297 var2, class_243 var3, DragonFightHelper.DragonState var4, long var5) {
      class_1799 var7 = var0.method_6047();
      if (isBowStack(var7) && canShootBow(var0, var1)) {
         var0.method_5942().method_6340();
         var4.bowAimPos = var3;
         aimBodyAndHeadAt(var0, var3);
         if (!var4.bowDrawStarted) {
            if (var4.bowHeldTicks >= 4 && var5 > var4.lastStopUseTick) {
               var0.method_6019(class_1268.field_5808);
               var4.bowDrawStarted = true;
               var4.bowDrawTicks = 0;
            }
         } else {
            if (!var0.method_6115() || !isBowStack(var0.method_6030())) {
               if (var5 > var4.lastStopUseTick) {
                  var0.method_6019(class_1268.field_5808);
                  if (var4.bowDrawTicks < 8) {
                     var4.bowDrawTicks = 0;
                  }
               }

               var4.bowDrawTicks++;
               if (var4.bowDrawTicks < 28) {
                  return;
               }
            }

            var4.bowDrawTicks++;
            if (var4.bowDrawTicks >= 22 && (var0.method_6048() >= 18 || var4.bowDrawTicks >= 28)) {
               var0.method_6021();
               var4.lastStopUseTick = var5;
               var4.drawingBow = false;
               var4.bowDrawStarted = false;
               var4.bowDrawTicks = 0;
               var4.nextBowShotTick = var5 + (var4.bowTargetIsDragon ? 34L : 26L);
               class_1799 var8 = consumeOneArrow(var0, var1, var7);
               if (!var8.method_7960()) {
                  fireRealBowArrow(var1, var0, var7, var8, var3, var4);
                  if (!var4.bowTargetIsDragon && var2 instanceof class_1511 var9) {
                     if (var9.method_5667().equals(var4.bowMissCrystalId)) {
                        var4.consecutiveCrystalShots++;
                     } else {
                        var4.bowMissCrystalId = var9.method_5667();
                        var4.consecutiveCrystalShots = 1;
                     }
                  }
               }
            }
         }
      } else {
         cancelBowDraw(var0, var4, var5);
      }
   }

   private static void cancelBowDraw(BoryaEntity var0, DragonFightHelper.DragonState var1, long var2) {
      if (var1.drawingBow) {
         var1.drawingBow = false;
         var1.bowDrawStarted = false;
         var1.bowDrawTicks = 0;
         var1.bowTargetId = null;
         var1.bowAimPos = null;
         if (var0.method_6115() && isBowStack(var0.method_6030())) {
            var0.method_6021();
            var1.lastStopUseTick = var2;
         }
      }
   }

   private static void fireRealBowArrow(class_3218 var0, BoryaEntity var1, class_1799 var2, class_1799 var3, class_243 var4, DragonFightHelper.DragonState var5) {
      aimBodyAndHeadAt(var1, var4);
      class_243 var6 = var1.method_33571();
      double var7 = var4.field_1352 - var6.field_1352;
      double var9 = var4.field_1351 - var6.field_1351;
      double var11 = var4.field_1350 - var6.field_1350;
      float var13 = 3.0F;
      double var14 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
      double var16 = var14 / var13;
      double var18 = 0.0265 * var16 * var16;
      double var20 = var9 + var18;
      Object var22;
      if (var3.method_7909() instanceof class_1744 var23) {
         var22 = var23.method_7702(var0, var3, var1, var2);
      } else {
         var22 = new class_1667(var0, var1, var3, var2);
      }

      var22.method_7432(var1);
      var22.method_5814(var6.field_1352, var6.field_1351 - 0.1, var6.field_1350);
      var22.method_7439(true);
      int var25 = getEnchantLevel(var0, var2, class_1893.field_9103);
      if (var25 > 0) {
         var22.method_7438(var22.method_7448() + var25 * 0.5 + 0.5);
      }

      int var26 = getEnchantLevel(var0, var2, class_1893.field_9126);
      if (var26 > 0) {
         var22.method_5639(100.0F);
      }

      var22.method_7485(var7, var20, var11, var13, 0.55F);
      ((class_1665)var22).field_7572 = hasInfinity(var0, var2) && var3.method_31574(class_1802.field_8107) ? class_1666.field_7594 : class_1666.field_7593;
      var0.method_8649((class_1297)var22);
      if (var2.method_7963()) {
         var2.method_7970(1, var1, class_1304.field_6173);
         if (var1.bag() != null) {
            var1.bag().method_5431();
         }

         var5.bowHeldTicks = 0;
      }

      var0.method_8396(
         null, var1.method_24515(), class_3417.field_14600, class_3419.field_15248, 1.0F, 1.0F / (var0.method_8409().method_43057() * 0.4F + 1.2F) + 0.5F
      );
   }

   private static boolean isBowStack(class_1799 var0) {
      return var0 != null && !var0.method_7960() && (var0.method_31574(class_1802.field_8102) || var0.method_7909() instanceof class_1753);
   }

   private static boolean isArrowStack(class_1799 var0) {
      return var0 != null && !var0.method_7960() && var0.method_31573(class_3489.field_18317);
   }

   private static boolean canShootBow(BoryaEntity var0, class_3218 var1) {
      return !findBowStack(var0).method_7960() && !findArrowStack(var0).method_7960();
   }

   private static class_1799 findBowStack(BoryaEntity var0) {
      if (isBowStack(var0.method_6047())) {
         return var0.method_6047();
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         class_1799 var2 = class_1799.field_8037;

         for (int var3 = 0; var3 < var1.method_5439(); var3++) {
            class_1799 var4 = var1.method_5438(var3);
            if (isBowStack(var4) && (var2.method_7960() || var4.method_7942())) {
               var2 = var4;
            }
         }

         if (!var2.method_7960()) {
            return var2;
         }
      }

      return isBowStack(var0.method_6079()) ? var0.method_6079() : class_1799.field_8037;
   }

   private static class_1799 findArrowStack(BoryaEntity var0) {
      if (isArrowStack(var0.method_6079())) {
         return var0.method_6079();
      }

      if (isArrowStack(var0.method_6047())) {
         return var0.method_6047();
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            class_1799 var3 = var1.method_5438(var2);
            if (isArrowStack(var3)) {
               return var3;
            }
         }
      }

      return class_1799.field_8037;
   }

   private static class_1799 consumeOneArrow(BoryaEntity var0, class_3218 var1, class_1799 var2) {
      boolean var3 = hasInfinity(var1, var2);
      class_1799 var4 = var0.method_6079();
      if (isArrowStack(var4)) {
         return var3 && var4.method_31574(class_1802.field_8107) ? new class_1799(class_1802.field_8107, 1) : var4.method_7971(1);
      }

      class_1263 var5 = var0.bag();
      if (var5 != null) {
         for (int var6 = 0; var6 < var5.method_5439(); var6++) {
            class_1799 var7 = var5.method_5438(var6);
            if (isArrowStack(var7)) {
               if (var3 && var7.method_31574(class_1802.field_8107)) {
                  return new class_1799(class_1802.field_8107, 1);
               }

               class_1799 var8 = var7.method_7971(1);
               if (var7.method_7960()) {
                  var5.method_5447(var6, class_1799.field_8037);
               }

               var5.method_5431();
               return var8;
            }
         }
      }

      class_1799 var9 = var0.method_6047();
      if (isArrowStack(var9)) {
         return var3 && var9.method_31574(class_1802.field_8107) ? new class_1799(class_1802.field_8107, 1) : var9.method_7971(1);
      } else {
         return class_1799.field_8037;
      }
   }

   private static boolean equipBestBow(BoryaEntity var0) {
      if (isBowStack(var0.method_6047())) {
         return true;
      }

      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      int var2 = -1;

      for (int var3 = 0; var3 < var1.method_5439(); var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (isBowStack(var4) && (var2 < 0 || var4.method_7942())) {
            var2 = var3;
         }
      }

      if (var2 >= 0) {
         swapMainWithBagSlot(var0, var1, var2);
         return true;
      } else if (isBowStack(var0.method_6079())) {
         class_1799 var5 = var0.method_6047().method_7972();
         class_1799 var6 = var0.method_6079().method_7972();
         var0.method_6122(class_1268.field_5808, var6);
         var0.method_6122(class_1268.field_5810, var5);
         return true;
      } else {
         return false;
      }
   }

   private static void equipBestMeleeWeapon(BoryaEntity var0) {
      class_1799 var1 = var0.method_6047();
      class_1263 var2 = var0.bag();
      if (var2 != null) {
         float var3 = meleeWeaponPreference(var1);
         int var4 = -1;

         for (int var5 = 0; var5 < var2.method_5439(); var5++) {
            class_1799 var6 = var2.method_5438(var5);
            float var7 = meleeWeaponPreference(var6);
            if (var7 > var3) {
               var3 = var7;
               var4 = var5;
            }
         }

         if (var4 >= 0) {
            swapMainWithBagSlot(var0, var2, var4);
         }
      }
   }

   private static float meleeWeaponPreference(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && CoreBugFixHooks.canBoryaUseMeleeWeapon(var0)) {
         class_1792 var1 = var0.method_7909();
         if (var1 instanceof class_1829) {
            return 100.0F + Снаряжение.силаМеча(var0);
         } else {
            return var1 instanceof class_1743 var2 ? 50.0F + axeBaseDamage(var2) : 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private static float axeBaseDamage(class_1743 var0) {
      class_1832 var1 = var0.method_8022();
      if (var1 == class_1834.field_22033) {
         return 10.0F;
      } else {
         return var1 != class_1834.field_8930 && var1 != class_1834.field_8923 && var1 != class_1834.field_8927 ? 7.0F : 9.0F;
      }
   }

   private static float computeMeleeDamage(class_3218 var0, class_1799 var1, class_1510 var2) {
      if (var1 != null && !var1.method_7960()) {
         class_1792 var3 = var1.method_7909();
         if (var3 instanceof class_1829) {
            return Math.max(5.0F, Снаряжение.урон(var1, var2));
         } else if (var3 instanceof class_1743 var4) {
            int var5 = getEnchantLevel(var0, var1, class_1893.field_9118);
            float var6 = var5 > 0 ? 0.5F * var5 + 0.5F : 0.0F;
            return axeBaseDamage(var4) + var6;
         } else {
            return 3.0F;
         }
      } else {
         return 2.0F;
      }
   }

   private static class_1799 findPickaxe(BoryaEntity var0) {
      if (CoreBugFixHooks.canBoryaUsePickaxe(var0.method_6047())) {
         return var0.method_6047();
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            class_1799 var3 = var1.method_5438(var2);
            if (!var3.method_7960() && CoreBugFixHooks.canBoryaUsePickaxe(var3)) {
               return var3;
            }
         }
      }

      return class_1799.field_8037;
   }

   private static void equipPickaxe(BoryaEntity var0) {
      if (!CoreBugFixHooks.canBoryaUsePickaxe(var0.method_6047())) {
         class_1263 var1 = var0.bag();
         if (var1 != null) {
            int var2 = -1;
            float var3 = 0.0F;
            class_2680 var4 = class_2246.field_10576.method_9564();

            for (int var5 = 0; var5 < var1.method_5439(); var5++) {
               class_1799 var6 = var1.method_5438(var5);
               if (!var6.method_7960() && CoreBugFixHooks.canBoryaUsePickaxe(var6)) {
                  float var7 = var6.method_7924(var4);
                  if (var7 > var3) {
                     var3 = var7;
                     var2 = var5;
                  }
               }
            }

            if (var2 >= 0) {
               swapMainWithBagSlot(var0, var1, var2);
            }
         }
      }
   }

   private static boolean isCheapBuildingBlock(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && var0.method_7909() instanceof class_1747 var1) {
         class_2248 var3 = var1.method_7711();
         return var3 == class_2246.field_10471
            || var3 == class_2246.field_10445
            || var3 == class_2246.field_29031
            || var3 == class_2246.field_10566
            || var3 == class_2246.field_10253
            || var3 == class_2246.field_10515
            || var3 == class_2246.field_10340
            || var3 == class_2246.field_10115
            || var3 == class_2246.field_10508
            || var3 == class_2246.field_10474
            || var3 == class_2246.field_9979
            || var3 == class_2246.field_10161
            || var3 == class_2246.field_9975
            || var3 == class_2246.field_10148
            || var3 == class_2246.field_10334
            || var3 == class_2246.field_10218
            || var3 == class_2246.field_10075
            || var3 == class_2246.field_23869
            || var3 == class_2246.field_22091;
      } else {
         return false;
      }
   }

   private static int countBuildingBlocks(BoryaEntity var0) {
      int var1 = 0;
      if (isCheapBuildingBlock(var0.method_6047())) {
         var1 += var0.method_6047().method_7947();
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.method_5439(); var3++) {
            class_1799 var4 = var2.method_5438(var3);
            if (isCheapBuildingBlock(var4)) {
               var1 += var4.method_7947();
            }
         }
      }

      return var1;
   }

   private static void equipBuildingBlock(BoryaEntity var0) {
      if (!isCheapBuildingBlock(var0.method_6047())) {
         class_1263 var1 = var0.bag();
         if (var1 != null) {
            for (int var2 = 0; var2 < var1.method_5439(); var2++) {
               if (isCheapBuildingBlock(var1.method_5438(var2))) {
                  swapMainWithBagSlot(var0, var1, var2);
                  return;
               }
            }
         }
      }
   }

   private static class_2680 consumeOneBuildingBlock(BoryaEntity var0) {
      class_1799 var1 = var0.method_6047();
      if (isCheapBuildingBlock(var1) && var1.method_7909() instanceof class_1747 var7) {
         class_2680 var9 = var7.method_7711().method_9564();
         var1.method_7934(1);
         if (var1.method_7960()) {
            var0.method_6122(class_1268.field_5808, class_1799.field_8037);
         }

         return var9;
      } else {
         class_1263 var2 = var0.bag();
         if (var2 != null) {
            for (int var8 = 0; var8 < var2.method_5439(); var8++) {
               class_1799 var4 = var2.method_5438(var8);
               if (isCheapBuildingBlock(var4) && var4.method_7909() instanceof class_1747 var5) {
                  class_2680 var10 = var5.method_7711().method_9564();
                  var4.method_7934(1);
                  if (var4.method_7960()) {
                     var2.method_5447(var8, class_1799.field_8037);
                  }

                  var2.method_5431();
                  return var10;
               }
            }
         }

         return null;
      }
   }

   private static void swapMainWithBagSlot(BoryaEntity var0, class_1263 var1, int var2) {
      class_1799 var3 = var0.method_6047().method_7972();
      class_1799 var4 = var1.method_5438(var2).method_7972();
      int var5 = AddonBoryaState.mainBagLimit(var1);
      if (var2 >= var5 && !var3.method_7960() && !var1.method_5437(var2, var3)) {
         var1.method_5447(var2, class_1799.field_8037);
         AddonBoryaState.stowOrDrop(var0, var3);
      } else {
         var1.method_5447(var2, var3.method_7960() ? class_1799.field_8037 : var3);
      }

      var1.method_5431();
      var0.method_6122(class_1268.field_5808, var4);
   }

   private static void aimBodyAndHeadAt(BoryaEntity var0, class_243 var1) {
      PortalAndDimensionHelper.facePointSmoothly(var0, var1);
      class_243 var2 = var0.method_33571();
      double var3 = var1.field_1352 - var2.field_1352;
      double var5 = var1.field_1351 - var2.field_1351;
      double var7 = var1.field_1350 - var2.field_1350;
      double var9 = Math.hypot(var3, var7);
      float var11 = class_3532.method_15363((float)(-(class_3532.method_15349(var5, Math.max(0.05, var9)) * (180.0 / Math.PI))), -82.0F, 82.0F);
      var0.method_36457(var11);
      var0.field_6004 = var11;
      var0.method_5988().method_6230(var1.field_1352, var1.field_1351, var1.field_1350, 70.0F, 70.0F);
      var0.eyes().смотреть(var1, false);
      if (var0.eyes() instanceof EyesPitchAccessor var13) {
         var13.boryaaddon$forceHeadPitch(var11);
      }
   }

   private static class_243 predictDragonPosition(BoryaEntity var0, class_1510 var1) {
      class_243 var2 = var1.method_19538().method_1031(0.0, 1.8, 0.0);
      double var3 = var0.method_19538().method_1022(var2);
      double var5 = class_3532.method_15350(var3 / 3.0, 1.0, 14.0);
      return var2.method_1019(var1.method_18798().method_1021(var5 * 0.75));
   }

   private static boolean hasClearBowShot(class_3218 var0, BoryaEntity var1, class_243 var2) {
      class_243 var3 = var1.method_33571();
      class_3965 var4 = var0.method_17742(new class_3959(var3, var2, class_3960.field_17558, class_242.field_1348, var1));
      if (var4.method_17783() != class_240.field_1333) {
         class_2680 var5 = var0.method_8320(var4.method_17777());
         if (var5.method_27852(class_2246.field_10576)) {
            return false;
         }

         if (!var5.method_27852(class_2246.field_10540) && !var5.method_27852(class_2246.field_9987)) {
            if (var4.method_17784().method_1025(var2) > 0.64) {
               return false;
            }
         } else if (var4.method_17784().method_1025(var2) > 0.85) {
            return false;
         }
      }

      if (var2.field_1351 <= var3.field_1351 + 3.5) {
         class_243 var9 = var3.method_1031(0.0, -0.2, 0.0);
         class_243 var6 = var2.method_1031(0.0, -0.3, 0.0);
         class_3965 var7 = var0.method_17742(new class_3959(var9, var6, class_3960.field_17558, class_242.field_1348, var1));
         if (var7.method_17783() != class_240.field_1333) {
            class_2680 var8 = var0.method_8320(var7.method_17777());
            if ((var8.method_27852(class_2246.field_10540) || var8.method_27852(class_2246.field_9987) || var8.method_27852(class_2246.field_10576))
               && var7.method_17784().method_1025(var6) > 0.64) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean isCrystalCaged(class_3218 var0, class_1511 var1) {
      return findNearestIronBar(var0, var1.method_24515()) != null;
   }

   private static class_2338 findNearestIronBar(class_3218 var0, class_2338 var1) {
      class_2338 var2 = null;
      double var3 = Double.MAX_VALUE;

      for (class_2338 var6 : class_2338.method_10097(var1.method_10069(-2, -1, -2), var1.method_10069(2, 3, 2))) {
         if (var0.method_8320(var6).method_27852(class_2246.field_10576)) {
            double var7 = var6.method_10262(var1);
            if (var7 < var3) {
               var3 = var7;
               var2 = var6.method_10062();
            }
         }
      }

      return var2;
   }

   private static class_2338 findSingleCageBarToBreak(class_3218 var0, BoryaEntity var1, class_1511 var2) {
      class_2338 var3 = var2.method_24515();
      class_243 var4 = var1.method_19538();
      int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      class_2338 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int[] var12 : var5) {
         for (int var13 = 1; var13 <= 2; var13++) {
            for (int var17 : new int[]{0, 1}) {
               class_2338 var18 = var3.method_10069(var12[0] * var13, var17, var12[1] * var13);
               if (var0.method_8320(var18).method_27852(class_2246.field_10576)) {
                  double var19 = var4.method_1028(var18.method_10263() + 0.5, var18.method_10264() + 0.5, var18.method_10260() + 0.5);
                  double var21 = var19 + (var17 == 1 ? 0.6 : 0.0);
                  if (var21 < var7) {
                     var7 = var21;
                     var6 = var18.method_10062();
                  }
               }
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      class_2338 var23 = findRayBlockingIronBar(var0, var1, var2.method_19538().method_1031(0.0, 0.75, 0.0));
      return var23 != null ? var23 : findNearestIronBar(var0, var3);
   }

   private static class_2338 findRayBlockingIronBar(class_3218 var0, BoryaEntity var1, class_243 var2) {
      class_3965 var3 = var0.method_17742(new class_3959(var1.method_33571(), var2, class_3960.field_17558, class_242.field_1348, var1));
      return var3.method_17783() == class_240.field_1332 && var0.method_8320(var3.method_17777()).method_27852(class_2246.field_10576)
         ? var3.method_17777().method_10062()
         : null;
   }

   private static class_2338 findTouchingIronBar(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         for (int var2 = 0; var2 <= 1; var2++) {
            for (int var3 = -1; var3 <= 1; var3++) {
               for (int var4 = -1; var4 <= 1; var4++) {
                  if (var3 != 0 || var4 != 0 || var2 != 0) {
                     class_2338 var5 = var1.method_10069(var3, var2, var4);
                     if (var0.method_8320(var5).method_27852(class_2246.field_10576)) {
                        return var5.method_10062();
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

   private static class_243 computeFixedTowerLandingSpot(class_3218 var0, BoryaEntity var1, class_1511 var2) {
      class_2338 var3 = var2.method_24515();
      class_243 var4 = var2.method_19538();
      int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
      class_243 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int[] var12 : var5) {
         for (int var16 : new int[]{2, 3}) {
            class_2338 var17 = new class_2338(var3.method_10263() + var12[0] * var16, var3.method_10264(), var3.method_10260() + var12[1] * var16);
            class_2680 var18 = var0.method_8320(var17.method_10074());
            class_2680 var19 = var0.method_8320(var17);
            class_2680 var20 = var0.method_8320(var17.method_10084());
            if (!var18.method_26220(var0, var17.method_10074()).method_1110()
               && var19.method_26220(var0, var17).method_1110()
               && var20.method_26220(var0, var17.method_10084()).method_1110()) {
               double var21 = var1.method_19538().method_1028(var17.method_10263() + 0.5, var17.method_10264(), var17.method_10260() + 0.5);
               if (var21 < var7) {
                  var7 = var21;
                  var6 = new class_243(var17.method_10263() + 0.5, var17.method_10264() + 0.4, var17.method_10260() + 0.5);
               }
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      double var23 = var1.method_23317() - var4.field_1352;
      double var24 = var1.method_23321() - var4.field_1350;
      return Math.abs(var23) >= Math.abs(var24)
         ? new class_243(var4.field_1352 + (var23 >= 0.0 ? 2.2 : -2.2), var4.field_1351 + 0.6, var4.field_1350)
         : new class_243(var4.field_1352, var4.field_1351 + 0.6, var4.field_1350 + (var24 >= 0.0 ? 2.2 : -2.2));
   }

   private static boolean hasSolidSupportWithin(class_3218 var0, int var1, int var2, int var3, int var4) {
      for (int var5 = 0; var5 <= var4; var5++) {
         class_2338 var6 = new class_2338(var1, var2 - 1 - var5, var3);
         class_2680 var7 = var0.method_8320(var6);
         if (!var7.method_26215() && !var7.method_26220(var0, var6).method_1110() && var7.method_26227().method_15769()) {
            return true;
         }
      }

      return false;
   }

   private static class_2338 findGoodBowVantagePos(class_3218 var0, BoryaEntity var1, class_1511 var2) {
      class_243 var3 = var2.method_19538().method_1031(0.0, 1.15, 0.0);
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;
      double var7 = Math.atan2(var1.method_23321() - var3.field_1350, var1.method_23317() - var3.field_1352);

      for (int var12 : new int[]{22, 30, 16, 38}) {
         for (int var13 = 0; var13 < 12; var13++) {
            double var14 = var7 + var13 * (Math.PI / 6);
            int var16 = class_3532.method_15357(var3.field_1352 + Math.cos(var14) * var12);
            int var17 = class_3532.method_15357(var3.field_1350 + Math.sin(var14) * var12);
            class_2338 var18 = findSurfaceStandPos(var0, var16, var17, var1.method_24515().method_10264());
            if (var18 != null) {
               class_243 var19 = new class_243(var18.method_10263() + 0.5, var18.method_10264() + 1.5, var18.method_10260() + 0.5);
               class_3965 var20 = var0.method_17742(new class_3959(var19, var3, class_3960.field_17558, class_242.field_1348, var1));
               boolean var21 = var20.method_17783() == class_240.field_1333
                  || !var0.method_8320(var20.method_17777()).method_27852(class_2246.field_10576) && var20.method_17784().method_1025(var3) <= 0.64;
               if (var21) {
                  double var22 = var18.method_10262(var1.method_24515());
                  if (var22 < var5) {
                     var5 = var22;
                     var4 = var18;
                  }
               }
            }
         }

         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   private static class_2338 findPillarClimbBase(class_3218 var0, BoryaEntity var1, class_1511 var2) {
      class_2338 var3 = var2.method_24515();
      double var4 = Math.atan2(var1.method_23321() - var3.method_10260(), var1.method_23317() - var3.method_10263());
      class_2338 var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int var9 = 2; var9 <= 5; var9++) {
         for (int var10 = 0; var10 < 12; var10++) {
            double var11 = var4 + var10 * (Math.PI / 6);
            int var13 = var3.method_10263() + class_3532.method_15375((float)Math.round(Math.cos(var11) * var9));
            int var14 = var3.method_10260() + class_3532.method_15375((float)Math.round(Math.sin(var11) * var9));
            if (!var0.method_8320(new class_2338(var13, var3.method_10264() - 2, var14)).method_27852(class_2246.field_10540)) {
               class_2338 var15 = findSurfaceStandPos(var0, var13, var14, var1.method_24515().method_10264());
               if (var15 != null) {
                  double var16 = var15.method_10262(var1.method_24515());
                  if (var16 < var7) {
                     var7 = var16;
                     var6 = var15;
                  }
               }
            }
         }

         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   private static class_2338 findNearbyEndStoneToHarvest(class_3218 var0, class_2338 var1) {
      class_2338 var2 = null;
      double var3 = Double.MAX_VALUE;

      for (class_2338 var6 : class_2338.method_10097(var1.method_10069(-5, -1, -5), var1.method_10069(5, 1, 5))) {
         if ((var6.method_10263() != var1.method_10263() || var6.method_10260() != var1.method_10260())
            && var0.method_8320(var6).method_27852(class_2246.field_10471)
            && var0.method_8320(var6.method_10084()).method_26215()) {
            double var7 = var6.method_10262(var1);
            if (var7 < var3) {
               var3 = var7;
               var2 = var6.method_10062();
            }
         }
      }

      return var2;
   }

   private static class_2338 getEndPortalCenter(class_3218 var0, DragonFightHelper.DragonState var1) {
      if (var1.portalCenterCache != null) {
         return var1.portalCenterCache;
      }

      for (int var2 = 85; var2 >= 45; var2--) {
         class_2338 var3 = new class_2338(0, var2, 0);
         if (var0.method_8320(var3).method_27852(class_2246.field_9987)) {
            int var4 = Math.max(55, var2 - 3);
            int[][] var5 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

            for (int var6 = var2 - 1; var6 >= Math.max(45, var2 - 6); var6--) {
               boolean var7 = false;

               for (int[] var11 : var5) {
                  class_2338 var12 = new class_2338(var11[0], var6, var11[1]);
                  if (var0.method_8320(var12).method_27852(class_2246.field_9987)
                     && var0.method_8320(var12.method_10084()).method_26220(var0, var12.method_10084()).method_1110()) {
                     var4 = var6 + 1;
                     var7 = true;
                     break;
                  }
               }

               if (var7) {
                  break;
               }
            }

            var1.portalCenterCache = new class_2338(0, var4, 0);
            return var1.portalCenterCache;
         }
      }

      class_2338 var13 = findSurfaceStandPos(var0, 0, 0, 64);
      var1.portalCenterCache = var13 != null ? var13 : new class_2338(0, 64, 0);
      return var1.portalCenterCache;
   }

   private static class_243 computePortalBasinCritSpot(class_3218 var0, BoryaEntity var1, class_1510 var2, class_2338 var3, double var4) {
      double var6 = var3.method_10263() + 0.5;
      double var8 = var3.method_10260() + 0.5;
      int var10 = var3.method_10264();
      double var11;
      if (var2 != null) {
         class_243 var13 = var2.field_7017.method_19538();
         double var14 = var6 - var13.field_1352;
         double var16 = var8 - var13.field_1350;
         if (var14 * var14 + var16 * var16 > 0.25) {
            var11 = Math.atan2(var16, var14);
         } else {
            var11 = Math.atan2(var1.method_23321() - var8, var1.method_23317() - var6);
         }
      } else {
         var11 = Math.atan2(var1.method_23321() - var8, var1.method_23317() - var6);
      }

      double[] var32 = new double[]{0.0, 0.55, -0.55, 1.15, -1.15, 1.85, -1.85, Math.PI};
      class_243 var33 = null;

      for (double var18 : var32) {
         double var20 = var11 + var18;
         double var22 = var6 + Math.cos(var20) * var4;
         double var24 = var8 + Math.sin(var20) * var4;
         int var26 = class_3532.method_15357(var22);
         int var27 = class_3532.method_15357(var24);
         if (var26 != var3.method_10263() || var27 != var3.method_10260()) {
            class_2338 var28 = findBasinFloorPos(var0, var26, var27, var10);
            if (var28 != null) {
               class_243 var29 = new class_243(var22, var28.method_10264(), var24);
               boolean var30 = !var0.method_8390(
                     class_1295.class, var1.method_5829().method_997(var29.method_1020(var1.method_19538())).method_1014(1.9), class_1297::method_5805
                  )
                  .isEmpty();
               boolean var31 = var2 != null && var2.field_7017.method_19538().method_1028(var29.field_1352, var29.field_1351 + 1.0, var29.field_1350) < 4.4;
               if (!var30 && !var31) {
                  return var29;
               }

               if (!var30 && var33 == null) {
                  var33 = var29;
               }
            }
         }
      }

      return var33 != null ? var33 : new class_243(var6 + Math.cos(var11) * var4, var10, var8 + Math.sin(var11) * var4);
   }

   private static class_2338 findBasinFloorPos(class_3218 var0, int var1, int var2, int var3) {
      for (int var4 = var3 + 2; var4 >= var3 - 2; var4--) {
         class_2338 var5 = new class_2338(var1, var4, var2);
         class_2680 var6 = var0.method_8320(var5.method_10074());
         if (!var6.method_26215() && !var6.method_26220(var0, var5.method_10074()).method_1110() && var6.method_26227().method_15769()) {
            class_2680 var7 = var0.method_8320(var5);
            class_2680 var8 = var0.method_8320(var5.method_10084());
            if (var7.method_26220(var0, var5).method_1110()
               && var8.method_26220(var0, var5.method_10084()).method_1110()
               && var7.method_26227().method_15769()
               && var8.method_26227().method_15769()) {
               return var5;
            }
         }
      }

      return null;
   }

   private static class_2338 findSurfaceStandPos(class_3218 var0, int var1, int var2, int var3) {
      int var4 = class_3532.method_15340(var3 + 6, var0.method_31607() + 4, var0.method_31600() - 3);
      int var5 = Math.max(var0.method_31607() + 2, var3 - 12);

      for (int var6 = var4; var6 >= var5; var6--) {
         class_2338 var7 = new class_2338(var1, var6, var2);
         class_2680 var8 = var0.method_8320(var7.method_10074());
         if (!var8.method_26215() && !var8.method_26220(var0, var7.method_10074()).method_1110() && var8.method_26227().method_15769()) {
            class_2680 var9 = var0.method_8320(var7);
            class_2680 var10 = var0.method_8320(var7.method_10084());
            if (var9.method_26220(var0, var7).method_1110()
               && var10.method_26220(var0, var7.method_10084()).method_1110()
               && var9.method_26227().method_15769()
               && var10.method_26227().method_15769()) {
               return var7;
            }
         }
      }

      return null;
   }

   private static class_1511 findCrystalById(List<class_1511> var0, UUID var1) {
      if (var1 == null) {
         return null;
      }

      for (class_1511 var3 : var0) {
         if (var3.method_5667().equals(var1) && var3.method_5805()) {
            return var3;
         }
      }

      return null;
   }

   private static boolean hasInfinity(class_3218 var0, class_1799 var1) {
      return getEnchantLevel(var0, var1, class_1893.field_9125) > 0;
   }

   private static int getEnchantLevel(class_3218 var0, class_1799 var1, class_5321<class_1887> var2) {
      if (var1 != null && !var1.method_7960()) {
         Optional var3 = var0.method_30349().method_30530(class_7924.field_41265).method_40264(var2);
         return var3.<Integer>map(var1x -> class_1890.method_8225(var1x, var1)).orElse(0);
      } else {
         return 0;
      }
   }

   private enum CrystalPlan {
      NONE,
      BOW,
      ELYTRA,
      PILLAR;
   }

   private static final class DragonState {
      boolean sawDragonAlive;
      boolean hadCrystalsAlive;
      boolean announcedAllCrystalsGone;
      boolean manualFocusRequested;
      long manualFocusUntilTick;
      boolean pausedByPlayer;
      boolean controllingActive;
      boolean holdingPortalCritStance;
      UUID currentCrystalId;
      DragonFightHelper.CrystalPlan crystalPlan = DragonFightHelper.CrystalPlan.NONE;
      long planChosenTick;
      long planTimeoutTick;
      int bowBlockedTicks;
      UUID bowMissCrystalId;
      int consecutiveCrystalShots;
      int bowHeldTicks;
      boolean drawingBow;
      boolean bowDrawStarted;
      int bowDrawTicks;
      long lastStopUseTick;
      UUID bowTargetId;
      class_243 bowAimPos;
      boolean bowTargetIsDragon;
      UUID cageBreachedCrystalId;
      int cageBarsBrokenForCrystal;
      class_2338 cageBreachedBarPos;
      boolean cageRetreatPhase;
      long cageRetreatStartTick;
      boolean placedShieldBlockForCrystal;
      int towerTopTicks;
      class_2338 pillarBasePos;
      int pillarBlocksPlaced;
      int pillarStuckTicks;
      boolean pillarWaitingToPlace;
      long pillarJumpStartTick;
      long nextPillarPlaceTick;
      long nextCageMineTick;
      boolean elytraAssaultActive;
      long elytraAssaultStartTick;
      class_243 elytraTargetPos;
      boolean elytraLandedOnTower;
      long crystalBlastSafeUntilTick;
      class_2338 portalCenterCache;
      boolean critJumpPending;
      long critJumpStartTick;
      long nextBowShotTick;
      long nextMeleeHitTick;
      long nextDragonLineTick;
      long nextDodgeLineTick;
      long nextNoAmmoWarnTick;
      long nextNavTick;
   }
}
