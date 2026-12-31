package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Foe;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1571;
import net.minecraft.class_1588;
import net.minecraft.class_1674;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2266;
import net.minecraft.class_2334;
import net.minecraft.class_2338;
import net.minecraft.class_2358;
import net.minecraft.class_2398;
import net.minecraft.class_2413;
import net.minecraft.class_2423;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_4775;
import net.minecraft.class_4836;
import net.minecraft.class_5321;

public final class GhastAndCommandFixes {
   private static final Random RNG = new Random();
   private static final Set<UUID> HANDLED_FIREBALLS = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, Long> LAST_GHAST_MSG_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.OrderFollowState> FOLLOW_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_CHAT_CMD_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.LastBoryaLoc> LAST_BORYA_LOCS = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.PortalExitWalkState> PORTAL_EXIT_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, GhastAndCommandFixes.ComeHereSpotState> COME_HERE_SPOTS = new ConcurrentHashMap<>();
   private static final ThreadLocal<Boolean> CROSS_DIM_COME_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final String[] FOLLOW_ME_LINES = new String[]{
      "Понял, иду за тобой! Пока не скажешь «стой» — я рядом!",
      "Есть! Хвостиком за тобой, веди!",
      "Пошли! Следую за тобой, пока не остановишь!",
      "Хорошо, держусь за тобой!"
   };
   private static final String[] CATCH_UP_LINES = new String[]{
      "Фух, чуть отстал, еле догнал!",
      "Ой, потерял тебя на секунду — уже тут!",
      "Я прямо за тобой шёл, чуть задержался!",
      "Фух, догнал! Не убегай так быстро!",
      "Тут я, тут! Чуть замешкался позади!",
      "Уже рядом! Извини, немного отстал!"
   };
   private static final String[] GHAST_DEFLECT_LINES = new String[]{
      "ОТБИЛ ОБРАТНО В ГАСТА!! Лови свой шарик!",
      "Назад, огненный мячик!! Получай подачу!",
      "Ух, чётко отбил шар прямо в гаста!!",
      "Не попадёшь по нам!! Отправил обратно к хозяину!"
   };
   private static final String[] GHAST_SCARED_LINES = new String[]{
      "ААА, ШАР ГАСТА!! Страшно, отбегаю в сторону!!", "Ой-ой, слишком близко летит — прыгаем вбок!!"
   };
   private static final String[] GHAST_MISS_LINES = new String[]{"Ой, промахнулся по шару!! Ай!", "Блин, чуть-чуть не успел отбить... больно!!"};
   private static final String[] COME_HERE_LINES = new String[]{"Иду-иду! Уже бегу к тебе!", "Понял, спешу к тебе!", "Уже рядом, бегу!", "Ага, иду за тобой!"};
   private static final String[] WAIT_HERE_LINES = new String[]{
      "Хорошо, стою и жду тебя здесь!", "Понял, никуда не ухожу — посижу тут.", "Ладно, остаюсь на месте, позовёшь как будешь готов!"
   };

   private GhastAndCommandFixes() {
   }

   public static void clearAll() {
      HANDLED_FIREBALLS.clear();
      LAST_GHAST_MSG_TICK.clear();
      FOLLOW_STATES.clear();
      LAST_CHAT_CMD_TICK.clear();
      LAST_BORYA_LOCS.clear();
      PORTAL_EXIT_STATES.clear();
      COME_HERE_SPOTS.clear();
      CROSS_DIM_COME_ACTIVE.set(Boolean.FALSE);
      BuddyLifeHelper.clearAll();
      BoryaSmartBrain.clearAll();
      BoryaCuriosityHelper.clearAll();
      RainWaterHelper.clearAll();
      BoryaPingHelper.clearAll();
      CoopHuntHelper.clearAll();
      BoryaSmeltHelper.clearAll();
      BoryaXpShareHelper.clearAll();
      BoryaCombatHelper.clearAll();
   }

   public static boolean isFollowingPlayer(BoryaEntity var0) {
      return var0 != null && var0.switched("ходить за мной");
   }

   public static void cancelSpotAndFollowForExternalOrder(BoryaEntity var0) {
      if (var0 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      }
   }

   public static void clearComeHereSpot(BoryaEntity var0) {
      if (var0 != null) {
         COME_HERE_SPOTS.remove(var0.method_5667());
      }
   }

   public static boolean isWalkingToComeHereSpot(BoryaEntity var0) {
      return var0 != null && COME_HERE_SPOTS.containsKey(var0.method_5667());
   }

   public static class_243 getComeHereSpotTarget(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      GhastAndCommandFixes.ComeHereSpotState var1 = COME_HERE_SPOTS.get(var0.method_5667());
      return var1 != null ? var1.targetVec : null;
   }

   public static void startComeHereSpotCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.method_8510();
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.cancelPendingBoat(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         BoryaCaveEscapeHelper.scheduleFairCallRescue(var0, var1, var2);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 260L);
         var0.flip("ходить за мной", false);
         GhastAndCommandFixes.ComeHereSpotState var5 = new GhastAndCommandFixes.ComeHereSpotState();
         var5.targetVec = var2.method_19538();
         var5.targetPos = var2.method_24515();
         var5.callerId = var2.method_5667();
         var5.untilTick = var3 + 260L;
         COME_HERE_SPOTS.put(var0.method_5667(), var5);
         var0.sendTo(var5.targetPos, var2);
         var0.method_5942().method_6337(var5.targetVec.field_1352, var5.targetVec.field_1351, var5.targetVec.field_1350, 1.08);
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
         if (!RainWaterHelper.tryHandleRainOrWaterCall(var0, var1, var2, "иди сюда", null)) {
            AddonSpeech.speakExact(var0, COME_HERE_LINES[RNG.nextInt(COME_HERE_LINES.length)], "радость", 9, null, var2.method_33571());
         }
      }
   }

   public static void startFollowMeCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.method_8510();
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 220L);
         var0.flip("ходить за мной", true);
         var0.sendTo(var2.method_24515(), var2);
         var0.method_5942().method_6335(var2, 1.08);
         PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
         if (!RainWaterHelper.tryHandleRainOrWaterCall(var0, var1, var2, "иди за мной", null)) {
            AddonSpeech.speakExact(var0, FOLLOW_ME_LINES[RNG.nextInt(FOLLOW_ME_LINES.length)], "радость", 9, null, var2.method_33571());
         }

         CoreBugFixHooks.onLegacyFollowStarted(var0);
      } else {
         CoreBugFixHooks.onLegacyFollowStarted(var0);
      }
   }

   public static void onWheelFollowSelected(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         var0.flip("ходить за мной", true);
         if (var2 != null) {
            var0.method_5942().method_6335(var2, 1.28);
         }

         CoreBugFixHooks.onLegacyFollowStarted(var0);
      } else {
         CoreBugFixHooks.onLegacyFollowStarted(var0);
      }
   }

   public static void stopFollowingCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null) {
         clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         CoopHuntHelper.cancelHunt(var0);
         clearPausedFollow(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, true);
         var0.flip("ходить за мной", false);
         var0.method_5942().method_6340();
         if (var2 != null) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
         }

         AddonSpeech.speakExact(var0, WAIT_HERE_LINES[RNG.nextInt(WAIT_HERE_LINES.length)], "спокойно", 3, null, var2 != null ? var2.method_33571() : null);
      }
   }

   public static boolean isCrossDimTeleportActive() {
      return Boolean.TRUE.equals(CROSS_DIM_COME_ACTIVE.get());
   }

   public static void tickGhastFireballDefense(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3) {
      if (!BoryaCombatHelper.isIncapacitated(var0) && var1 != null) {
         if (HANDLED_FIREBALLS.size() > 64) {
            HANDLED_FIREBALLS.clear();
         }

         List var5 = var1.method_8390(
            class_1674.class,
            var0.method_5829().method_1014(14.0),
            var1x -> var1x.method_5805() && !(var1x.method_24921() instanceof BoryaEntity) && var0.method_6057(var1x)
         );
         if (!var5.isEmpty()) {
            long var6 = LAST_GHAST_MSG_TICK.getOrDefault(var0.method_5667(), 0L);

            for (class_1674 var9 : var5) {
               class_243 var10 = var9.method_18798();
               class_243 var11 = var0.method_19538().method_1020(var9.method_19538());
               boolean var12 = var11.method_1026(var10) > 0.0;
               boolean var13 = var2 != null && var2.method_19538().method_1020(var9.method_19538()).method_1026(var10) > 0.0;
               if (var12 || var13) {
                  double var14 = var0.method_5858(var9);
                  if (var14 > 81.0) {
                     if (var3 >= var6) {
                        LAST_GHAST_MSG_TICK.put(var0.method_5667(), var3 + 120L);
                        var0.eyes().вздрогнуть(var9.method_19538(), 25);
                        AddonSpeech.speakExact(var0, "Осторожно, шар гаста летит!!", "испуг", 11, null, var9.method_19538());
                     }
                  } else if (HANDLED_FIREBALLS.add(var9.method_5667())) {
                     float var16 = RNG.nextFloat();
                     if (var16 < 0.9F) {
                        Object var26 = var9.method_24921();
                        if (!(var26 instanceof class_1571) || !var26.method_5805()) {
                           List var18 = var1.method_8390(class_1571.class, var0.method_5829().method_1014(72.0), var0x -> var0x.method_5805());
                           if (!var18.isEmpty()) {
                              class_1571 var28 = (class_1571)var18.get(0);
                              double var20 = var0.method_5858(var28);

                              for (class_1571 var23 : var18) {
                                 double var24 = var0.method_5858(var23);
                                 if (var24 < var20) {
                                    var20 = var24;
                                    var28 = var23;
                                 }
                              }

                              var26 = var28;
                           }
                        }

                        class_243 var27 = var9.method_19538();
                        class_243 var29;
                        if (var26 != null && var26.method_5805()) {
                           double var30 = var27.method_1022(var26.method_19538());
                           double var33 = Math.min(14.0, var30 / 1.5);
                           class_243 var34 = var26.method_18798();
                           class_243 var25 = new class_243(
                              var26.method_23317() + var34.field_1352 * var33 * 0.5,
                              var26.method_23318() + var26.method_17682() * 0.5 + var34.field_1351 * var33 * 0.3,
                              var26.method_23321() + var34.field_1350 * var33 * 0.5
                           );
                           var29 = var25.method_1020(var27).method_1029();
                        } else {
                           var29 = var10.method_1027() > 1.0E-4 ? var10.method_1029().method_1021(-1.0) : var0.method_5720().method_1029();
                        }

                        PortalAndDimensionHelper.facePointSmoothly(var0, var27);
                        var0.method_6104(class_1268.field_5808);
                        class_243 var31 = var0.method_33571().method_1019(var29.method_1021(1.55));
                        var9.method_31472();
                        class_1674 var32 = new class_1674(var1, var0, var29, 1);
                        var32.method_5814(var31.field_1352, var31.field_1351, var31.field_1350);
                        var32.method_18800(var29.field_1352 * 1.45, var29.field_1351 * 1.45, var29.field_1350 * 1.45);
                        var32.field_51893 = 0.1;
                        var32.field_6037 = true;
                        HANDLED_FIREBALLS.add(var32.method_5667());
                        var1.method_8649(var32);
                        var1.method_14199(class_2398.field_11205, var31.field_1352, var31.field_1351, var31.field_1350, 10, 0.25, 0.25, 0.25, 0.1);
                        var1.method_8396(null, var0.method_24515(), class_3417.field_14706, class_3419.field_15248, 0.95F, 1.2F);
                        if (var3 >= var6) {
                           LAST_GHAST_MSG_TICK.put(var0.method_5667(), var3 + 100L);
                           AddonSpeech.speakExact(var0, GHAST_DEFLECT_LINES[RNG.nextInt(GHAST_DEFLECT_LINES.length)], "радость", 9, null, var31);
                        }

                        return;
                     }

                     if (var16 < 0.9F) {
                        double var17 = -var10.field_1350;
                        double var19 = var10.field_1352;
                        double var21 = Math.max(0.1, Math.hypot(var17, var19));
                        CoreBugFixHooks.safeGhastDodgeVelocity(var0, var17 / var21 * 0.36, 0.22, var19 / var21 * 0.36);
                        var0.eyes().вздрогнуть(var9.method_19538(), 35);
                        if (var3 >= var6) {
                           LAST_GHAST_MSG_TICK.put(var0.method_5667(), var3 + 120L);
                           AddonSpeech.speakExact(var0, GHAST_SCARED_LINES[RNG.nextInt(GHAST_SCARED_LINES.length)], "испуг", 5, null, var9.method_19538());
                        }

                        return;
                     }

                     PortalAndDimensionHelper.facePointSmoothly(var0, var9.method_19538());
                     var0.method_6104(class_1268.field_5808);
                     if (var3 >= var6) {
                        LAST_GHAST_MSG_TICK.put(var0.method_5667(), var3 + 120L);
                        AddonSpeech.speakExact(var0, GHAST_MISS_LINES[RNG.nextInt(GHAST_MISS_LINES.length)], "испуг", 5, null, var9.method_19538());
                     }
                  }
               }
            }
         }
      }
   }

   public static void tickForFriendTier4(BoryaEntity var0, class_3218 var1, class_3222 var2, AddonBoryaState.Data var3, long var4, double var6) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         if (!Foe.вНоре(var0) && var6 <= 144.0 && var2.method_6032() <= var2.method_6063() * 0.4F && var4 >= var3.nextBerserkTick) {
            boolean var8 = PiglinBarterHelper.isBarteringActive(var0);
            List var9 = var1.method_8390(
               class_1588.class,
               var0.method_5829().method_1009(8.0, 4.0, 8.0),
               var2x -> var2x.method_5805() && var0.method_6057(var2x) && (!var8 || !(var2x instanceof class_4836))
            );
            if (!var9.isEmpty()) {
               var3.nextBerserkTick = var4 + 800L;
               var0.method_6092(new class_1293(class_1294.field_5904, 160, 0, false, true));
               var0.method_6092(new class_1293(class_1294.field_5907, 160, 0, false, true));
               class_1588 var10 = null;
               double var11 = Double.MAX_VALUE;

               for (class_1588 var14 : var9) {
                  if (var14 instanceof class_1308) {
                     class_1588 var15 = var14;
                     var15.method_5980(var0);
                  }

                  double var26 = var0.method_5858(var14);
                  if (!(var14 instanceof class_1548) && var26 <= 6.25) {
                     var14.method_6005(0.45, var0.method_23317() - var14.method_23317(), var0.method_23321() - var14.method_23321());
                  }

                  if (!(var14 instanceof class_1548 var17 && HumanCombatAndCreeper.isCreeperSwelling(var17)) && var26 < var11) {
                     var11 = var26;
                     var10 = var14;
                  }
               }

               if (var10 != null) {
                  CoreBugFixHooks.safeSetCombatTarget(var0, var10);
                  var0.sendTo(var10.method_24515());
               }

               var0.eyes().лицоРеплики(11, 4.0F);
               var1.method_8396(null, var0.method_24515(), class_3417.field_14938, class_3419.field_15248, 0.85F, 0.9F);
               class_1588 var23 = var10 != null ? var10 : (class_1588)var9.get(0);
               AddonSpeech.speakExact(var0, "Держись, я прикрою!", "злой", 11, null, var23.method_33571());
            }
         }

         if (var6 <= 196.0 && var4 >= var3.nextAmbushWarnTick && !DragonFightHelper.isDragonAlive(var1)) {
            class_243 var18 = var2.method_5720();
            class_243 var19 = new class_243(var18.field_1352, 0.0, var18.field_1350);
            if (var19.method_1027() > 1.0E-4) {
               var19 = var19.method_1029();

               for (class_1588 var12 : var1.method_8390(
                  class_1588.class,
                  var2.method_5829().method_1009(7.5, 3.0, 7.5),
                  var5 -> var5.method_5805()
                     && var4 >= var3.warnedAmbushMobs.getOrDefault(var5.method_5667(), 0L)
                     && var0.method_6057(var5)
                     && (var5 instanceof class_1548 && var2.method_5858(var5) <= 56.25 || var2.method_5858(var5) <= 30.25 && var5.method_5968() == var2)
               )) {
                  class_243 var24 = var12.method_19538().method_1020(var2.method_19538());
                  class_243 var25 = new class_243(var24.field_1352, 0.0, var24.field_1350);
                  if (!(var25.method_1027() < 0.8) && var25.method_1029().method_1026(var19) < -0.15) {
                     var3.warnedAmbushMobs.put(var12.method_5667(), var4 + 2400L);
                     var3.nextAmbushWarnTick = var4 + 1200L;
                     if (var3.warnedAmbushMobs.size() > 48) {
                        var3.warnedAmbushMobs.clear();
                     }

                     var12.method_6092(new class_1293(class_1294.field_5912, 60, 0, false, false));
                     var0.eyes().вздрогнуть(var12.method_33571(), 35);
                     if (var0.method_5968() == null && !(var12 instanceof class_1548 var27 && HumanCombatAndCreeper.isCreeperSwelling(var27))) {
                        CoreBugFixHooks.safeSetCombatTarget(var0, var12);
                     }

                     var1.method_8396(null, var0.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.7F, 1.1F);
                     String var28 = var12 instanceof class_1548 ? "СЗАДИ КРИПЕР!! Осторожнее!" : "Осторожно, прямо со спины моб подкрался!";
                     AddonSpeech.speakExact(var0, var28, "испуг", 11, null, var12.method_33571());
                     break;
                  }
               }
            }
         }
      }
   }

   public static boolean tryHandlePriorityChatCommand(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      if (!BoryaCombatHelper.isIncapacitated(var0) && var1 != null && var2 != null && var3 != null && !var3.isEmpty()) {
         long var5 = var1.method_8510();
         Long var7 = LAST_CHAT_CMD_TICK.get(var0.method_5667());
         if (var7 != null && var5 - var7 < 4L) {
            return false;
         }

         if (PlayerEmotionAndReactionsHelper.tryHandleApology(var0, var2, var3)) {
            LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
            return true;
         }

         boolean var8 = var3.contains("вылезь из лодки")
            || var3.contains("слезь с лодки")
            || var3.contains("вылезай из лодки")
            || var3.contains("выйди из лодки")
            || var3.contains("слезай с лодки")
            || var3.contains("выходи из лодки");
         if (var8) {
            LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
            BoryaSmartBrain.requestDismountBoat(var0, var1, var2);
            return true;
         }

         boolean var9 = var3.contains("сядь в лодку")
            || var3.contains("садись в лодку")
            || var3.contains("залезь в лодку")
            || var3.contains("залезай в лодку")
            || var3.equals("в лодку")
            || var3.contains("боря в лодку")
            || var3.contains("поплыли в лодке");
         if (var9) {
            LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
            BoryaSmartBrain.requestBoardBoat(var0, var1, var2);
            return true;
         }

         boolean var10 = var3.equals("отмена")
            || var3.equals("отмени")
            || var3.equals("стоп")
            || var3.equals("боря стоп")
            || var3.equals("хватит")
            || var3.equals("боря хватит")
            || var3.contains("отмени задание")
            || var3.contains("брось это");
         if (!var10
            || !PortalAndDimensionHelper.isGuidingToPortal(var0)
               && !PortalAndDimensionHelper.isEnteringPortal(var0)
               && !PiglinBarterHelper.isBarteringActive(var0)
               && !DragonFightHelper.isManualFocusActive(var0)
               && !BoryaSmeltHelper.isSmeltingActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)) {
            boolean var11 = var3.equals("стой")
               || var3.startsWith("стой ")
               || var3.endsWith(" стой")
               || var3.contains("жди тут")
               || var3.contains("жди здесь")
               || var3.contains("подожди тут")
               || var3.contains("останься тут")
               || var3.contains("останься здесь")
               || var3.contains("не иди за мной")
               || var3.contains("не ходи за мной");
            if (var11) {
               LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
               stopFollowingCommand(var0, var1, var2);
               return true;
            }

            boolean var12 = var3.contains("ходи за мной")
               || var3.contains("иди за мной")
               || var3.contains("пошли со мной")
               || var3.equals("за мной")
               || var3.endsWith(" за мной");
            if (var12) {
               LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
               startFollowMeCommand(var0, var1, var2);
               return true;
            }

            boolean var13 = var3.contains("иди сюда")
               || var3.contains("ко мне")
               || var3.contains("иди ко мне")
               || var3.contains("подойди")
               || var3.equals("сюда")
               || var3.equals("боря сюда")
               || var3.equals("сюда иди");
            if (var13) {
               LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
               startComeHereSpotCommand(var0, var1, var2);
               return true;
            }

            if (!var3.contains("сколько опыта") && !var3.contains("сколько у тебя опыта")) {
               boolean var14 = var3.contains("дай опыт")
                  || var3.contains("скинь опыт")
                  || var3.contains("отдай опыт")
                  || var3.contains("поделись опытом")
                  || var3.contains("сбрось опыт")
                  || var3.contains("кинь опыт");
               if (var14) {
                  LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                  BoryaXpShareHelper.requestDropXp(var0, var1, var2);
                  return true;
               } else {
                  boolean var15 = var3.contains("дай еды")
                     || var3.contains("дай поесть")
                     || var3.contains("поделись едой")
                     || var3.contains("дай покушать")
                     || var3.contains("скинь еды")
                     || var3.contains("кинь еды")
                     || var3.contains("еду дай")
                     || var3.contains("есть еда")
                     || var3.equals("хочу есть")
                     || var3.contains("боря дай еды")
                     || var3.contains("дай перекусить");
                  if (var15) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.handleGiveCookedFoodRequest(var0, var1, var2);
                     return true;
                  } else if (var3.contains("печник") || var3.contains("автоплавк") || var3.contains("авто-плавк") || var3.contains("авто плавк")) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.toggleAutoSmelt(var0, var1, var2);
                     return true;
                  } else if (var3.contains("забери из печк") || var3.contains("забери из плавильн") || var3.contains("забери готовое")) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "collect");
                     return true;
                  } else if (var3.contains("пожарь еду") || var3.contains("пожарь мясо") || var3.contains("приготовь еду") || var3.contains("жарь еду")) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "food");
                     return true;
                  } else if (var3.contains("переплавь руд") || var3.contains("плавь руд") || var3.contains("выплавь руд")) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "ore");
                     return true;
                  } else if (var3.contains("переплавь") || var3.contains("пожарь") || var3.contains("растопи печк") || var3.contains("в печку")) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     BoryaSmeltHelper.requestSmeltOrder(var0, var1, var2, null, "all");
                     return true;
                  } else if (PortalAndDimensionHelper.tryHandlePortalChat(var0, var1, var2, var3, var4)) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     return true;
                  } else if (BoryaChatCommands.tryExecute(var0, var1, var2, var3, var4)) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     return true;
                  } else if (tryHandleFriendlyCoopChat(var0, var1, var2, var3, var5)) {
                     LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
                     return true;
                  } else {
                     return false;
                  }
               }
            } else {
               LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
               BoryaXpShareHelper.reportStoredXp(var0, var2);
               return true;
            }
         } else {
            LAST_CHAT_CMD_TICK.put(var0.method_5667(), var5);
            PortalAndDimensionHelper.cancelActiveOrders(var0);
            PiglinBarterHelper.stopBarter(var0, null, false);
            DragonFightHelper.stopManualFocus(var0);
            BoryaSmeltHelper.cancelSmelt(var0);
            AddonBoryaState.stopOrder(var0);
            clearPausedFollow(var0);
            PortalAndDimensionHelper.interruptCompetingTasks(var0);
            var0.method_5942().method_6340();
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
            AddonSpeech.speakExact(var0, "Понял, всё отменяю! Что делаем дальше?", "спокойно", 3, null, var2.method_33571());
            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean tryHandleFriendlyCoopChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, long var4) {
      class_243 var6 = var2.method_33571();
      if (var3.contains("молодец")
         || var3.contains("хороший кот")
         || var3.contains("умница")
         || var3.contains("лучший друг")
         || var3.contains("ты лучший")
         || var3.contains("красавчик")
         || var3.equals("спасибо")
         || var3.startsWith("спасибо ")
         || var3.contains("спасибо боря")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 6, 0.35, 0.3, 0.35, 0.02);
         var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.7F, 1.15F);
         String[] var14 = new String[]{
            "Мурр, спасибо!! С тобой в команде — хоть на край света!",
            "Хех, я стараюсь! Ты тоже отличный напарник!",
            "Ой, аж уши покраснели... Всегда рад помочь, друг!",
            "Мяу! Когда хвалишь — сразу сил вдвое больше!"
         };
         AddonSpeech.speakExact(var0, var14[RNG.nextInt(var14.length)], "радость", 9, "CELEBRATE_HOP", var6);
         return true;
      }

      if (var3.contains("как дела") || var3.contains("как ты") || var3.contains("как настроение") || var3.contains("ты как")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         float var13 = var0.method_6032() / Math.max(1.0F, var0.method_6063());
         String var15;
         if (var13 < 0.5F) {
            var15 = "Честно говоря, потрёпанный немного... Подлечиться бы едой, а так держусь!";
         } else if (PortalAndDimensionHelper.isNether(var1)) {
            var15 = "Жарковато тут в Аду, но рядом с тобой спокойно! Куда дальше?";
         } else if (PortalAndDimensionHelper.isEnd(var1)) {
            var15 = "В Энде немного жутковато, зато красиво! Я начеку!";
         } else {
            String[] var16 = new String[]{
               "Отлично! Хвост трубой, усы бодрячком — готов к приключениям!",
               "Супер! Рад, что мы вместе бегаем по миру. Какие планы?",
               "Всё замечательно! Только рыбки бы попозже... шучу, я готов идти!"
            };
            var15 = var16[RNG.nextInt(var16.length)];
         }

         AddonSpeech.speakExact(var0, var15, "радость", 9, null, var6);
         return true;
      } else if (var3.contains("что в мешке") || var3.contains("что у тебя в мешке") || var3.contains("что у тебя есть")) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         int var12 = 0;
         int var8 = 0;
         class_1263 var9 = var0.bag();
         if (var9 != null) {
            for (int var10 = 0; var10 < var9.method_5439(); var10++) {
               class_1799 var11 = var9.method_5438(var10);
               if (!var11.method_7960()) {
                  var12++;
                  var8 += var11.method_7947();
               }
            }
         }

         String var17 = var12 == 0
            ? "В мешке пока пусто — нажми Shift + ПКМ по мне, можешь сложить туда вещи!"
            : "В мешке занято " + var12 + " слотов (всего " + var8 + " шт.)! Открой на Shift + ПКМ, посмотри сам!";
         AddonSpeech.speakExact(var0, var17, "спокойно", 3, null, var6);
         return true;
      } else {
         if (var3.equals("привет") || var3.startsWith("привет ") || var3.contains("здарова") || var3.contains("приветик")) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var6);
            String[] var7 = new String[]{
               "Привееет!! Ну что, куда сегодня отправимся?", "Здарова, напарник! Я уже готов к приключениям!", "Мяу, привет! Рад тебя видеть!"
            };
            AddonSpeech.speakExact(var0, var7[RNG.nextInt(var7.length)], "радость", 9, null, var6);
            return true;
         }

         if (!var3.contains("спокойной ночи") && !var3.contains("сладких снов")) {
            return false;
         }

         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         AddonSpeech.speakExact(var0, "Спокойной ночи! Я покараулю, чтобы монстры не мешали.", "спокойно", 3, null, var6);
         return true;
      }
   }

   public static void tickResponsiveAssist(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         if (!BoryaCombatHelper.abortAllIfIncapacitated(var0)) {
            long var2 = var1.method_8510();
            GhastAndCommandFixes.LastBoryaLoc var4 = LAST_BORYA_LOCS.computeIfAbsent(var0.method_5667(), var0x -> new GhastAndCommandFixes.LastBoryaLoc());
            var4.dimKey = var1.method_27983();
            var4.chunkX = var0.method_24515().method_10263() >> 4;
            var4.chunkZ = var0.method_24515().method_10260() >> 4;
            var4.updatedTick = var2;
            boolean var5 = tickPortalExitWalkOut(var0, var1, var2);
            tickComeHereSpotWalk(var0, var1, var2);
            BoryaPingHelper.tick(var0, var1, var2);
            BoryaSmeltHelper.tick(var0, var1, var2);
            BoryaXpShareHelper.tick(var0, var1, var2);
            CoopHuntHelper.tick(var0, var1, var2);
            BoryaSmartBrain.tickBoatBoarding(var0, var1, var2);
            if (!var5) {
               BoryaSmartBrain.tickBuddyProximity(var0, var1, var2);
               BoryaSmartBrain.tickStuckRecovery(var0, var1, var2);
            }

            if (PiglinBarterHelper.isBarteringActive(var0)) {
               if (var0.method_5968() instanceof class_4836) {
                  CoreBugFixHooks.safeSetCombatTarget(var0, null);
               }

               if (var0.method_6065() instanceof class_4836) {
                  var0.method_6015(null);
               }
            }

            GhastAndCommandFixes.OrderFollowState var6 = FOLLOW_STATES.computeIfAbsent(var0.method_5667(), var0x -> new GhastAndCommandFixes.OrderFollowState());
            boolean var7 = var5
               || PortalAndDimensionHelper.isGuidingToPortal(var0)
               || PortalAndDimensionHelper.isEnteringPortal(var0)
               || PiglinBarterHelper.isBarteringActive(var0)
               || BoryaSmeltHelper.isSmeltingActive(var0)
               || BoryaSmeltHelper.isDeliveringFood(var0)
               || BoryaXpShareHelper.isDeliveringXp(var0)
               || CoopHuntHelper.isCoopHunting(var0)
               || BoryaPingHelper.hasActivePingOrder(var0);
            if (var7) {
               if (!var6.pausedFollow) {
                  var6.savedFollowValue = var0.switched("ходить за мной");
                  var6.pausedFollow = true;
                  if (var6.savedFollowValue) {
                     CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", false);
                  }
               } else if (var0.switched("ходить за мной")) {
                  CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", false);
               }

               if (var2 - var6.lastMoveCheckTick >= 24L) {
                  double var8 = (var0.method_23317() - var6.lastX) * (var0.method_23317() - var6.lastX)
                     + (var0.method_23321() - var6.lastZ) * (var0.method_23321() - var6.lastZ);
                  var6.lastX = var0.method_23317();
                  var6.lastZ = var0.method_23321();
                  var6.lastMoveCheckTick = var2;
                  if (var8 < 0.08 && var0.method_24828() && !var0.method_5942().method_6357()) {
                     var0.method_18800(var0.method_18798().field_1352, 0.42, var0.method_18798().field_1350);
                     var0.field_6037 = true;
                  }
               }
            } else if (var6.pausedFollow) {
               var6.pausedFollow = false;
               if (var6.savedFollowValue) {
                  CoreBugFixHooks.safeRestoreFollowFlip(var0, "ходить за мной", true);
               }
            }
         }
      }
   }

   public static void clearPausedFollow(BoryaEntity var0) {
      if (var0 != null) {
         GhastAndCommandFixes.OrderFollowState var1 = FOLLOW_STATES.get(var0.method_5667());
         if (var1 != null) {
            var1.pausedFollow = false;
         }
      }
   }

   private static void tickComeHereSpotWalk(BoryaEntity var0, class_3218 var1, long var2) {
      GhastAndCommandFixes.ComeHereSpotState var4 = COME_HERE_SPOTS.get(var0.method_5667());
      if (var4 != null) {
         if (var2 <= var4.untilTick && !var0.switched("ходить за мной")) {
            double var5 = var0.method_23317() - var4.targetVec.field_1352;
            double var7 = var0.method_23318() - var4.targetVec.field_1351;
            double var9 = var0.method_23321() - var4.targetVec.field_1350;
            double var11 = var5 * var5 + var7 * var7 + var9 * var9;
            if (var11 <= 3.24) {
               COME_HERE_SPOTS.remove(var0.method_5667());
               var0.method_5942().method_6340();
               if ((var4.callerId != null ? var1.method_14190(var4.callerId) : null) instanceof class_3222 var14) {
                  PortalAndDimensionHelper.facePointSmoothly(var0, var14.method_33571());
                  var0.eyes().смотреть(var14.method_33571(), false);
               }
            } else {
               if (var2 % 14L == 0L || var0.method_5942().method_6357()) {
                  var0.method_5942().method_6337(var4.targetVec.field_1352, var4.targetVec.field_1351, var4.targetVec.field_1350, 1.08);
               }
            }
         } else {
            COME_HERE_SPOTS.remove(var0.method_5667());
         }
      }
   }

   public static boolean tryCrossDimensionComeHere(class_3218 var0, class_3222 var1, String var2) {
      return CoreBugFixHooks.safeTryCrossDimensionComeHere(var0, var1, var2);
   }

   public static void onAfterPortalExit(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805()) {
         var0.method_30229();
         var0.method_5942().method_6340();
         var0.method_18800(0.0, 0.0, 0.0);
         class_2338 var2 = var0.method_24515();
         class_2338 var3 = findPortalStepOutSpot(var1, var2);
         if (isDirectPortalBlock(var1, var2) && var3 != null) {
            double var4 = (var2.method_10263() + var3.method_10263()) * 0.5 + 0.5;
            double var6 = (var2.method_10260() + var3.method_10260()) * 0.5 + 0.5;
            class_2338 var8 = new class_2338(class_3532.method_15357(var4), var3.method_10264(), class_3532.method_15357(var6));
            if (isCleanSafeStandable(var1, var8)) {
               var0.method_5814(var8.method_10263() + 0.5, var8.method_10264(), var8.method_10260() + 0.5);
            } else {
               var0.method_5814(var3.method_10263() + 0.5, var3.method_10264(), var3.method_10260() + 0.5);
            }

            var0.method_18800(0.0, 0.0, 0.0);
            var0.field_6037 = true;
         }

         if (var3 != null) {
            GhastAndCommandFixes.PortalExitWalkState var9 = new GhastAndCommandFixes.PortalExitWalkState();
            var9.exitTarget = var3;
            var9.untilTick = var1.method_8510() + 70L;
            PORTAL_EXIT_STATES.put(var0.method_5667(), var9);
            var0.method_5942().method_6337(var3.method_10263() + 0.5, var3.method_10264(), var3.method_10260() + 0.5, 1.18);
            PortalAndDimensionHelper.facePointSmoothly(var0, class_243.method_24953(var3));
         }
      }
   }

   private static boolean tickPortalExitWalkOut(BoryaEntity var0, class_3218 var1, long var2) {
      GhastAndCommandFixes.PortalExitWalkState var4 = PORTAL_EXIT_STATES.get(var0.method_5667());
      if (var4 == null) {
         return false;
      }

      if (var2 <= var4.untilTick && var4.exitTarget != null) {
         double var5 = var4.exitTarget.method_10263() + 0.5 - var0.method_23317();
         double var7 = var4.exitTarget.method_10260() + 0.5 - var0.method_23321();
         double var9 = var5 * var5 + var7 * var7;
         if (var9 <= 0.45 && !isPortalBlockOrAdjacent(var1, var0.method_24515())) {
            PORTAL_EXIT_STATES.remove(var0.method_5667());
            var0.method_5942().method_6340();
            var0.method_18800(0.0, var0.method_18798().field_1351, 0.0);
            return false;
         }

         if (var2 % 5L == 0L) {
            var0.method_5942().method_6337(var4.exitTarget.method_10263() + 0.5, var4.exitTarget.method_10264(), var4.exitTarget.method_10260() + 0.5, 1.18);
         }

         if (isDirectPortalBlock(var1, var0.method_24515())) {
            double var11 = Math.max(0.1, Math.hypot(var5, var7));
            var0.method_18800(var5 / var11 * 0.22, var0.method_18798().field_1351, var7 / var11 * 0.22);
            var0.field_6037 = true;
         }

         return true;
      } else {
         PORTAL_EXIT_STATES.remove(var0.method_5667());
         var0.method_5942().method_6340();
         return false;
      }
   }

   private static class_2338 findPortalStepOutSpot(class_3218 var0, class_2338 var1) {
      int[] var2 = new int[]{2, 3, 1, 4};

      for (int var6 : var2) {
         class_2338 var7 = null;
         double var8 = Double.MAX_VALUE;

         for (int var10 = -var6; var10 <= var6; var10++) {
            for (int var11 = -var6; var11 <= var6; var11++) {
               if (Math.max(Math.abs(var10), Math.abs(var11)) == var6) {
                  for (int var12 = 0; var12 <= 1; var12++) {
                     class_2338 var13 = var1.method_10069(var10, var12, var11);
                     if (isCleanSafeStandable(var0, var13) && (var6 >= 2 ? !isPortalBlockOrAdjacent(var0, var13) : !isDirectPortalBlock(var0, var13))) {
                        double var14 = var10 * var10 + var11 * var11 + var12 * 1.5;
                        if (var14 < var8) {
                           var8 = var14;
                           var7 = var13;
                        }
                     }
                  }

                  class_2338 var16 = var1.method_10069(var10, -1, var11);
                  if (isCleanSafeStandable(var0, var16) && (var6 >= 2 ? !isPortalBlockOrAdjacent(var0, var16) : !isDirectPortalBlock(var0, var16))) {
                     double var17 = var10 * var10 + var11 * var11 + 2.0;
                     if (var17 < var8) {
                        var8 = var17;
                        var7 = var16;
                     }
                  }
               }
            }
         }

         if (var7 != null) {
            return var7;
         }
      }

      return findSafeNonPortalExitSpot(var0, var1, 5);
   }

   private static boolean isDirectPortalBlock(class_3218 var0, class_2338 var1) {
      class_2248 var2 = var0.method_8320(var1).method_26204();
      class_2248 var3 = var0.method_8320(var1.method_10084()).method_26204();
      return var2 instanceof class_2423 || var2 instanceof class_2334 || var3 instanceof class_2423 || var3 instanceof class_2334;
   }

   private static BoryaEntity findAwakeBoryaInWorld(class_3218 var0, class_5321<class_1937> var1) {
      for (class_1297 var3 : var0.method_27909()) {
         if (var3 instanceof BoryaEntity var4 && !BoryaCombatHelper.isIncapacitated(var4)) {
            return var4;
         }
      }

      for (GhastAndCommandFixes.LastBoryaLoc var8 : LAST_BORYA_LOCS.values()) {
         if (var8 != null && var1.equals(var8.dimKey)) {
            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var5 = -1; var5 <= 1; var5++) {
                  var0.method_8497(var8.chunkX + var9, var8.chunkZ + var5);
               }
            }

            for (class_1297 var11 : var0.method_27909()) {
               if (var11 instanceof BoryaEntity var6 && !BoryaCombatHelper.isIncapacitated(var6)) {
                  return var6;
               }
            }
         }
      }

      return null;
   }

   private static class_243 findSafeBehindPlayerSpot(class_3218 var0, class_3222 var1) {
      class_243 var2 = var1.method_19538();
      class_243 var3 = var1.method_5720();
      double var4 = var3.field_1352;
      double var6 = var3.field_1350;
      double var8 = Math.hypot(var4, var6);
      if (var8 < 1.0E-4) {
         var4 = 0.0;
         var6 = 1.0;
      } else {
         var4 /= var8;
         var6 /= var8;
      }

      double var10 = -var4;
      double var12 = -var6;
      double var14 = Math.atan2(var12, var10);
      int var16 = class_3532.method_15357(var2.field_1351);
      double[] var17 = new double[]{4.8, 4.2, 5.5, 6.0, 4.0};
      double[] var18 = new double[]{0.0, 16.0, -16.0, 32.0, -32.0, 48.0, -48.0};
      class_2338 var19 = scanArcForSafeSpot(var0, var2, var16, var14, var17, var18);
      if (var19 != null) {
         return new class_243(var19.method_10263() + 0.5, var19.method_10264(), var19.method_10260() + 0.5);
      }

      double[] var20 = new double[]{3.2, 6.8, 2.6, 7.5};
      double[] var21 = new double[]{0.0, 25.0, -25.0, 60.0, -60.0, 85.0, -85.0};
      var19 = scanArcForSafeSpot(var0, var2, var16, var14, var20, var21);
      if (var19 != null) {
         return new class_243(var19.method_10263() + 0.5, var19.method_10264(), var19.method_10260() + 0.5);
      }

      class_2338 var22 = findSafeNonPortalExitSpot(var0, var1.method_24515(), 5);
      return var22 != null ? new class_243(var22.method_10263() + 0.5, var22.method_10264(), var22.method_10260() + 0.5) : var2;
   }

   private static class_2338 scanArcForSafeSpot(class_3218 var0, class_243 var1, int var2, double var3, double[] var5, double[] var6) {
      int[] var7 = new int[]{0, 1, -1, 2, -2, 3, -3};

      for (double var11 : var5) {
         for (double var16 : var6) {
            double var18 = var3 + Math.toRadians(var16);
            int var20 = class_3532.method_15357(var1.field_1352 + Math.cos(var18) * var11);
            int var21 = class_3532.method_15357(var1.field_1350 + Math.sin(var18) * var11);

            for (int var25 : var7) {
               class_2338 var26 = new class_2338(var20, var2 + var25, var21);
               if (isCleanSafeStandable(var0, var26)) {
                  return var26;
               }
            }
         }
      }

      return null;
   }

   private static class_2338 findSafeNonPortalExitSpot(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = 2; var6 <= var2; var6++) {
         for (int var7 = -var6; var7 <= var6; var7++) {
            for (int var8 = -var6; var8 <= var6; var8++) {
               if (Math.max(Math.abs(var7), Math.abs(var8)) == var6) {
                  for (int var9 = -2; var9 <= 2; var9++) {
                     class_2338 var10 = var1.method_10069(var7, var9, var8);
                     if (isCleanSafeStandable(var0, var10) && !isPortalBlockOrAdjacent(var0, var10)) {
                        double var11 = var7 * var7 + var8 * var8 + Math.abs(var9) * 2.0;
                        if (var11 < var4) {
                           var4 = var11;
                           var3 = var10;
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

      for (int var13 = 1; var13 <= var2; var13++) {
         for (int var14 = -var13; var14 <= var13; var14++) {
            for (int var15 = -var13; var15 <= var13; var15++) {
               for (int var16 = -2; var16 <= 2; var16++) {
                  class_2338 var17 = var1.method_10069(var14, var16, var15);
                  if (isCleanSafeStandable(var0, var17)) {
                     return var17;
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isCleanSafeStandable(class_3218 var0, class_2338 var1) {
      class_2338 var2 = var1.method_10074();
      class_2338 var3 = var1.method_10084();
      class_2680 var4 = var0.method_8320(var2);
      class_2680 var5 = var0.method_8320(var1);
      class_2680 var6 = var0.method_8320(var3);
      if (var4.method_26220(var0, var2).method_1110()) {
         return false;
      } else if (isHazardOrPortal(var4) || isHazardOrPortal(var5) || isHazardOrPortal(var6)) {
         return false;
      } else {
         return !var5.method_26227().method_15769() || !var6.method_26227().method_15769()
            ? false
            : var5.method_26220(var0, var1).method_1110() && var6.method_26220(var0, var3).method_1110();
      }
   }

   private static boolean isHazardOrPortal(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      return var1 instanceof class_2423
         || var1 instanceof class_2334
         || var1 instanceof class_2358
         || var1 instanceof class_4775
         || var1 instanceof class_2413
         || var1 instanceof class_2266;
   }

   private static boolean isPortalBlockOrAdjacent(class_3218 var0, class_2338 var1) {
      for (int var2 = -1; var2 <= 1; var2++) {
         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = 0; var4 <= 1; var4++) {
               class_2248 var5 = var0.method_8320(var1.method_10069(var2, var4, var3)).method_26204();
               if (var5 instanceof class_2423 || var5 instanceof class_2334) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static float faceYawTowards(class_243 var0, class_243 var1) {
      double var2 = var1.field_1352 - var0.field_1352;
      double var4 = var1.field_1350 - var0.field_1350;
      return (float)(Math.atan2(var4, var2) * (180.0 / Math.PI)) - 90.0F;
   }

   private static final class ComeHereSpotState {
      class_243 targetVec;
      class_2338 targetPos;
      UUID callerId;
      long untilTick;
   }

   private static final class LastBoryaLoc {
      class_5321<class_1937> dimKey;
      int chunkX;
      int chunkZ;
      long updatedTick;
   }

   private static final class OrderFollowState {
      boolean pausedFollow;
      boolean savedFollowValue;
      double lastX;
      double lastZ;
      long lastMoveCheckTick;
   }

   private static final class PortalExitWalkState {
      class_2338 exitTarget;
      long untilTick;
   }
}
