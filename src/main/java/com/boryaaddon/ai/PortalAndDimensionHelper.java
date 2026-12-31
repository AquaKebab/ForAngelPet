package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1295;
import net.minecraft.class_1297;
import net.minecraft.class_1560;
import net.minecraft.class_1588;
import net.minecraft.class_1606;
import net.minecraft.class_1657;
import net.minecraft.class_1674;
import net.minecraft.class_1678;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2334;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_2423;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2874;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3230;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_5321;
import net.minecraft.class_5454;
import net.minecraft.class_2350.class_2351;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_4153.class_4155;
import net.minecraft.class_5459.class_5460;
import net.minecraft.server.MinecraftServer;

public final class PortalAndDimensionHelper {
   private static final Map<UUID, PortalAndDimensionHelper.DimState> STATES = new ConcurrentHashMap<>();
   private static final Set<UUID> FIRST_NETHER_SEEN = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> FIRST_END_SEEN = ConcurrentHashMap.newKeySet();
   private static final Random RNG = new Random();
   private static final ThreadLocal<Boolean> CUSTOM_TELEPORT_ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final String[] SNIFF_VAGUE_LINES = new String[]{
      "хм... чую вон там в породе какой-то интересный блок, но не разберу что это!",
      "стой, нос щекочет! Вон в той стороне спрятан необычный блок — оно там!",
      "усы прямо задёргались... чую что-то ценное вон там за стеной, глянешь?",
      "мм, странный запах из камня... кажется, вон там что-то хорошее лежит!",
      "тихо... чую какой-то редкий блок неподалёку, но не пойму какая именно руда! Вон туда!",
      "опа, чутьё сработало! Вон туда посмотри — там точно что-то прячется!",
      "хм, камень вон там пахнет по-особенному... наверняка ценный блок внутри!",
      "нюхом чую — вон в той стороне скрыто что-то любопытное!"
   };
   private static final String[] GUIDE_WAIT_LINES = new String[]{
      "Эй, не отставай! Портал в ту сторону, иди за мной!",
      "Жду тебя тут — подходи, поведём дальше к порталу!",
      "Ты где там? Держись рядом, я дорогу к порталу помню!",
      "Давай за мной, я подожду — нам туда, к порталу!"
   };
   private static final String[] GHAST_DEFLECT_LINES = new String[]{
      "ОТБИЛ ОБРАТНО В ГАСТА!! Лови свой шарик!",
      "Назад, огненный мячик!! Получай подачу!",
      "Ух, успел отбить шар гаста! Хороший удар получился!",
      "Не попадёшь по нам!! Отправил его обратно!"
   };
   private static final String[] GHAST_SCARED_LINES = new String[]{
      "ААА, ШАР ГАСТА!! Страшно, отбегаю в сторону!!", "Ой-ой, слишком быстро летит — прыгаем вбок!!"
   };
   private static final String[] GHAST_MISS_LINES = new String[]{"Ой, промахнулся по шару!! Ай!", "Блин, не успел отбить... больно!!"};

   private PortalAndDimensionHelper() {
   }

   public static void clearAll() {
      STATES.clear();
      FIRST_NETHER_SEEN.clear();
      FIRST_END_SEEN.clear();
   }

   public static boolean isCustomTeleportInProgress() {
      return Boolean.TRUE.equals(CUSTOM_TELEPORT_ACTIVE.get());
   }

   public static boolean isNether(class_1937 var0) {
      return var0 != null && var0.method_27983() == class_1937.field_25180;
   }

   public static boolean isEnd(class_1937 var0) {
      return var0 != null && var0.method_27983() == class_1937.field_25181;
   }

   public static boolean isOverworld(class_1937 var0) {
      return var0 != null && var0.method_27983() == class_1937.field_25179;
   }

   public static boolean isAllowedDimension(class_1937 var0) {
      return isOverworld(var0) || isNether(var0) || isEnd(var0);
   }

   public static boolean isGuidingToPortal(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      PortalAndDimensionHelper.DimState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.guidePortalPos != null;
   }

   public static boolean isEnteringPortal(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      PortalAndDimensionHelper.DimState var1 = STATES.get(var0.method_5667());
      return var1 != null && var1.pendingPortalPos != null;
   }

   public static boolean hasActivePlayerCommand(BoryaEntity var0) {
      return var0 != null && var0.method_37908() != null && hasActivePlayerCommand(var0, var0.method_37908().method_8510());
   }

   public static boolean hasActivePlayerCommand(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      } else if (!PiglinBarterHelper.isBarteringActive(var0) && !DragonFightHelper.isManualFocusActive(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.method_5667());
         return var3 == null ? false : var3.pendingPortalPos != null || var3.guidePortalPos != null || var1 < var3.playerCommandPriorityUntilTick;
      } else {
         return true;
      }
   }

   public static void markPlayerCommandPriority(BoryaEntity var0, long var1, long var3) {
      if (var0 != null) {
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         var5.playerCommandPriorityUntilTick = Math.max(var5.playerCommandPriorityUntilTick, var1 + var3);
      }
   }

   public static void suppressPortalForSameDimFollow(BoryaEntity var0, long var1, long var3) {
      if (var0 != null) {
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         var5.pendingPortalPos = null;
         var5.guidePortalPos = null;
         var5.insidePortalTicks = 0;
         var5.portalAvoidUntilTick = Math.max(var5.portalAvoidUntilTick, var1 + var3);
      }
   }

   public static void cancelActiveOrders(BoryaEntity var0) {
      if (var0 != null) {
         ElytraFlightHelper.forceLandIfFlying(var0);
         PortalAndDimensionHelper.DimState var1 = STATES.get(var0.method_5667());
         if (var1 != null) {
            var1.guidePortalPos = null;
            var1.pendingPortalPos = null;
            var1.insidePortalTicks = 0;
            var1.playerCommandPriorityUntilTick = 0L;
         }
      }
   }

   public static boolean togglePortalGuide(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (isGuidingToPortal(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.method_5667());
         if (var3 != null) {
            var3.guidePortalPos = null;
         }

         var0.method_5942().method_6340();
         AddonSpeech.speakExact(var0, "Хорошо, больше не веду к порталу!", "спокойно", 3, (String)null, var2 != null ? var2.method_33571() : null);
         return true;
      } else {
         return startPortalGuide(var0, var1, var2);
      }
   }

   public static boolean toggleEnterPortal(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (isEnteringPortal(var0)) {
         PortalAndDimensionHelper.DimState var3 = STATES.get(var0.method_5667());
         if (var3 != null) {
            var3.pendingPortalPos = null;
            var3.insidePortalTicks = 0;
         }

         var0.method_5942().method_6340();
         AddonSpeech.speakExact(var0, "Ладно, остаюсь здесь — в портал не иду!", "спокойно", 3, (String)null, var2 != null ? var2.method_33571() : null);
         return true;
      } else {
         return requestEnterPortal(var0, var1, var2, false, false);
      }
   }

   public static boolean startPortalGuide(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (!AddonSkillsData.has(AddonSkill.NETHER_PORTAL_COURAGE) && !AddonSkillsData.has(AddonSkill.END_PORTAL_STEP)) {
         AddonSpeech.speakExact(
            var0, "Открой навык «Смелость портала» в ветке Ад — тогда я смогу сам вести тебя к порталу!", "вопрос", 6, (String)null, var2.method_33571()
         );
         return true;
      }

      interruptCompetingTasks(var0);
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      AddonBoryaState.stopOrder(var0);
      BoryaFollowHelper.onClearedStayMode(var0);
      BoryaFollowHelper.onSentHome(var0);
      var0.flip("ходить за мной", false);
      PortalAndDimensionHelper.DimState var3 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
      var3.pendingPortalPos = null;
      PiglinBarterHelper.stopBarter(var0, (class_3222)null, false);
      class_2338 var4 = findNearestPortalFast(var1, var0.method_24515(), var2.method_24515(), 128, false);
      if (var4 == null) {
         var4 = findNearestPortalFast(var1, var0.method_24515(), var2.method_24515(), 64, true);
      }

      if (var4 == null) {
         if (isNether(var1) && var3.lastNetherPortalPos != null) {
            var4 = var3.lastNetherPortalPos;
         } else if (isEnd(var1) && var3.lastEndPortalPos != null) {
            var4 = var3.lastEndPortalPos;
         } else if (var3.lastNetherPortalPos != null) {
            var4 = var3.lastNetherPortalPos;
         }
      }

      if (var4 == null) {
         AddonSpeech.speakExact(
            var0,
            "Я в радиусе 128 блоков портала не чую... Подойдём ближе к порталу или построим его — тогда сразу запомню!",
            "вопрос",
            6,
            (String)null,
            var2.method_33571()
         );
         return true;
      } else {
         class_2338 var5 = findSafeStandableSpot(var1, var4, 3, true);
         class_2338 var6 = var5 != null ? var5.method_10062() : var4.method_10062();
         long var7 = var1.method_8510();
         var3.guidePortalPos = var6;
         var3.guidePlayerId = var2.method_5667();
         var3.guideUntilTick = var7 + 3600L;
         var3.nextGuideWaitLineTick = var7 + 80L;
         var3.nextGuideStepTick = var7;
         var3.lastGuideX = var0.method_23317();
         var3.lastGuideZ = var0.method_23321();
         var3.guideStallCount = 0;
         var3.playerCommandPriorityUntilTick = var7 + 3600L;
         int var9 = (int)Math.round(Math.sqrt(var0.method_24515().method_10262(var6)));
         AddonSpeech.speakExact(
            var0,
            "Нашёл портал! Примерно " + var9 + " блоков отсюда — иди за мной, я приведу тебя прямо к нему!",
            "радость",
            9,
            (String)null,
            class_243.method_24953(var6)
         );
         stepTowardPortalGuide(var0, var1, var2, var3, var7);
         return true;
      }
   }

   public static boolean requestEnterPortal(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3, boolean var4) {
      if (var0 != null && var1 != null) {
         ElytraFlightHelper.forceLandIfFlying(var0);
         interruptCompetingTasks(var0);
         class_2338 var5 = var2 != null ? var2.method_24515() : var0.method_24515();
         class_2338 var6 = findNearestPortalFast(var1, var0.method_24515(), var5, 64, false);
         class_2338 var7 = findNearestPortalFast(var1, var0.method_24515(), var5, 48, true);
         class_2338 var8 = null;
         boolean var9 = false;
         if (var3 && var7 != null) {
            var8 = var7;
            var9 = true;
         } else if (var4 && var6 != null) {
            var8 = var6;
            var9 = false;
         } else if (var6 != null && var7 != null) {
            if (var0.method_24515().method_10262(var7) < var0.method_24515().method_10262(var6)) {
               var8 = var7;
               var9 = true;
            } else {
               var8 = var6;
               var9 = false;
            }
         } else if (var7 != null) {
            var8 = var7;
            var9 = true;
         } else if (var6 != null) {
            var8 = var6;
            var9 = false;
         }

         if (var8 == null) {
            AddonSpeech.speakExact(
               var0,
               "Я рядом портала не вижу... Подведи меня поближе, тогда сразу зайду!",
               "вопрос",
               6,
               (String)null,
               var2 != null ? var2.method_33571() : null
            );
            return true;
         }

         var8 = findPortalFeetPos(var1, var8, var9);
         long var10 = var1.method_8510();
         PortalAndDimensionHelper.DimState var12 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         var12.guidePortalPos = null;
         var12.pendingPortalPos = var8;
         var12.pendingEndPortal = var9;
         var12.pendingPortalStartTick = var10;
         var12.pendingPortalUntilTick = var10 + 500L;
         var12.insidePortalTicks = 0;
         var12.portalCooldownUntilTick = 0L;
         var12.requesterPlayerId = var2 != null ? var2.method_5667() : null;
         var12.playerCommandPriorityUntilTick = var10 + 500L;
         String var13;
         if (var9) {
            var13 = isEnd(var1) ? "Обратно домой через энд-портал? Ура, уже иду внутрь!" : "В Энд?! Ух, страшновато, но с тобой шагну прямо в портал!";
         } else {
            var13 = isNether(var1)
               ? "Уходим из Ада через портал? Отличная идея, уже захожу внутрь!"
               : "В Ад через портал? ладно, жарковато там... но иду прямо туда!";
         }

         AddonSpeech.speakExact(var0, var13, "радость", 6, (String)null, class_243.method_24953(var8));
         var0.method_5942().method_6337(var8.method_10263() + 0.5, var8.method_10264(), var8.method_10260() + 0.5, 1.25);
         return true;
      } else {
         return false;
      }
   }

   public static boolean tryHandlePortalChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, String[] var4) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         long var5 = var1.method_8510();
         if (PlayerEmotionAndReactionsHelper.tryHandleApology(var0, var2, var3)) {
            return true;
         }

         boolean var7 = var3.contains("иди сюда") || var3.contains("встань сюда") || var3.contains("стой сюда") || var3.contains("подойди сюда");
         boolean var8 = var7
            || var3.contains("ко мне")
            || var3.contains("иди ко мне")
            || var3.contains("подойди")
            || var3.contains("иди за мной")
            || var3.contains("пошли за мной")
            || var3.contains("следуй за мной");
         boolean var9 = var3.contains("хватит вести")
            || var3.contains("перестань вести")
            || var3.contains("отмени портал")
            || var3.contains("не иди в портал")
            || var3.contains("хватит торговать")
            || var3.contains("перестань торговать");
         if (var8) {
            boolean var16 = isGuidingToPortal(var0) || isEnteringPortal(var0) || PiglinBarterHelper.isBarteringActive(var0);
            cancelActiveOrders(var0);
            suppressPortalForSameDimFollow(var0, var5, 240L);
            PiglinBarterHelper.stopBarter(var0, (class_3222)null, false);
            DragonFightHelper.stopManualFocus(var0);
            interruptCompetingTasks(var0);
            markPlayerCommandPriority(var0, var5, 240L);
            if (var7) {
               BoryaFollowHelper.startComeHereHold(var0, var1, var2, null, true);
               return true;
            } else {
               var0.flip("ходить за мной", true);
               var0.sendTo(var2.method_24515(), var2);
               var0.method_5942().method_6335(var2, 1.25);
               if (var16) {
                  AddonSpeech.speakExact(var0, "Бросаю дела — уже бегу к тебе!", "радость", 9, (String)null, var2.method_33571());
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            if (var9) {
               cancelActiveOrders(var0);
               PiglinBarterHelper.stopBarter(var0, (class_3222)null, false);
               DragonFightHelper.stopManualFocus(var0);
               var0.method_5942().method_6340();
               AddonSpeech.speakExact(var0, "Понял, остановился! Что делаем дальше?", "спокойно", 3, (String)null, var2.method_33571());
               return true;
            }

            boolean var10 = var3.contains("дракон") || var3.contains("кристалл") || var3.contains("кристал");
            if (!var10 || !var3.contains("бей") && !var3.contains("атак") && !var3.contains("ломай") && !var3.contains("сбей") && !var3.contains("убей")) {
               if (var3.contains("принюх") || var3.contains("понюхай") || var3.contains("нюхай пород")) {
                  return triggerNetherSniffNow(var0, var1, var2);
               }

               if (PiglinBarterHelper.tryHandleChat(var0, var1, var2, var3)) {
                  return true;
               }

               if (ElytraFlightHelper.tryHandleChat(var0, var1, var2, var3)) {
                  return true;
               }

               boolean var11 = var3.contains("портал");
               boolean var12 = var11
                  && (
                     var3.contains("отвед")
                        || var3.contains("вед")
                        || var3.contains("покаж")
                        || var3.contains("где")
                        || var3.contains("дорог")
                        || var3.contains("найди")
                        || var3.contains("провед")
                  );
               if (var12) {
                  return startPortalGuide(var0, var1, var2);
               }

               boolean var13 = var3.contains("в ад") || var3.contains("незер") || var3.contains("в незер");
               boolean var14 = var3.contains("в энд") || var3.contains("в край") || var3.contains("эндер портал") || var3.contains("энд портал");
               boolean var15 = var3.contains("зайди")
                  || var3.contains("зайти")
                  || var3.contains("иди")
                  || var3.contains("пошли")
                  || var3.contains("идём")
                  || var3.contains("идем")
                  || var3.contains("прыгай")
                  || var3.contains("прыгн")
                  || var3.contains("запрыг")
                  || var3.contains("ныря")
                  || var3.contains("заходи")
                  || var3.contains("залезь")
                  || var3.contains("шагай")
                  || var3.contains("вернись")
                  || var3.contains("обратно")
                  || var3.contains("через портал");
               return !var11 && (!var15 || !var13 && !var14) ? false : requestEnterPortal(var0, var1, var2, var14, var13);
            } else {
               return DragonFightHelper.requestDragonHelp(var0, var1, var2);
            }
         }
      } else {
         return false;
      }
   }

   public static boolean onPlayerChangedDimension(BoryaEntity var0) {
      if (!(var0 != null && var0.method_37908() instanceof class_3218 var2)) {
         return false;
      }

      if (!var0.вОбмороке() && !var0.method_6113()) {
         class_2338 var3 = findNearestPortalFast(var2, var0.method_24515(), var0.method_24515(), 40, false);
         class_2338 var4 = findNearestPortalFast(var2, var0.method_24515(), var0.method_24515(), 40, true);
         class_2338 var5 = null;
         boolean var6 = false;
         if (var3 != null && var4 != null) {
            if (var0.method_24515().method_10262(var4) < var0.method_24515().method_10262(var3)) {
               var5 = var4;
               var6 = true;
            } else {
               var5 = var3;
            }
         } else if (var4 != null) {
            var5 = var4;
            var6 = true;
         } else if (var3 != null) {
            var5 = var3;
         }

         if (var5 == null) {
            return false;
         }

         var5 = findPortalFeetPos(var2, var5, var6);
         interruptCompetingTasks(var0);

         try {
            var2.method_14178().method_17297(class_3230.field_19280, new class_1923(var5), 3, var5);
         } catch (Throwable var10) {
         }

         long var7 = var2.method_8510();
         PortalAndDimensionHelper.DimState var9 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         var9.pendingPortalPos = var5;
         var9.pendingEndPortal = var6;
         var9.pendingPortalStartTick = var7;
         var9.pendingPortalUntilTick = var7 + 450L;
         var9.insidePortalTicks = 0;
         var9.portalCooldownUntilTick = 0L;
         var9.playerCommandPriorityUntilTick = var7 + 450L;
         AddonSpeech.speakExact(var0, "Эй, подожди меня! Иду прямо в портал за тобой!", "вопрос", 6, (String)null, class_243.method_24953(var5));
         var0.method_5942().method_6337(var5.method_10263() + 0.5, var5.method_10264(), var5.method_10260() + 0.5, 1.25);
         return true;
      } else {
         return false;
      }
   }

   public static void tickEveryTick(BoryaEntity var0, class_3218 var1) {
      FieldOrders.tickOffhandTotem(var0, var1);
      if (var0 != null && var1 != null) {
         long var2 = var1.method_8510();
         BoryaFollowHelper.tickComeHereHold(var0, var1, var2);
         ElytraFlightHelper.tickEveryTick(var0, var1, var2);
         if (isEnd(var1)) {
            DragonFightHelper.tickEveryTick(var0, var1, var2);
         }

         if (ElytraFlightHelper.isFlying(var0)) {
            return;
         }
      }

      if (var0 != null && var1 != null && var0.method_5805() && !var0.вОбмороке()) {
         long var24 = var1.method_8510();
         PortalAndDimensionHelper.DimState var4 = STATES.get(var0.method_5667());
         if (var4 != null && var4.pointingUntilTick > 0L) {
            if (var24 >= var4.pointingUntilTick) {
               var4.pointingUntilTick = 0L;
               var4.pointingTarget = null;
               var0.показывать(false);
            } else if (var4.pointingTarget != null) {
               var0.показывать(true);
               facePointSmoothly(var0, var4.pointingTarget);
            }
         }

         if (var4 != null && var4.pendingPortalPos != null) {
            if (var24 > var4.pendingPortalUntilTick) {
               var4.pendingPortalPos = null;
               var4.insidePortalTicks = 0;
            } else {
               class_2338 var5 = var4.pendingPortalPos;
               class_243 var6 = new class_243(var5.method_10263() + 0.5, var5.method_10264() + 0.1, var5.method_10260() + 0.5);
               double var7 = var6.field_1352 - var0.method_23317();
               double var9 = var6.field_1350 - var0.method_23321();
               double var11 = var7 * var7 + var9 * var9;
               boolean var13 = isStandingInEndPortal(var1, var0.method_24515());
               boolean var14 = var13 || isStandingInPortal(var1, var0.method_24515());
               boolean var15 = var4.pendingEndPortal && var11 <= 1.35 && Math.abs(var5.method_10264() - var0.method_23318()) <= 1.6;
               long var16 = var4.pendingPortalStartTick > 0L ? var24 - var4.pendingPortalStartTick : 0L;
               if (!var14 && !var15) {
                  if (var1.method_18456().isEmpty() && var16 >= 45L && var11 <= 256.0 && var24 >= var4.portalCooldownUntilTick) {
                     boolean var27 = var4.pendingEndPortal;
                     var4.pendingPortalPos = null;
                     var4.insidePortalTicks = 0;
                     teleportBoryaThroughPortal(var0, var1, var27, var4, var24);
                     return;
                  }

                  if (var11 <= 20.25 && var5.method_10264() <= var0.method_23318() + (var4.pendingEndPortal ? 3.2 : 1.5)) {
                     double var26 = Math.max(0.05, Math.sqrt(var11));
                     double var28 = Math.min(0.28, Math.max(0.18, var26 * 0.18));
                     double var22 = var0.method_18798().field_1351;
                     if ((var5.method_10264() > var0.method_23318() + 0.15 || var0.field_5976 || var4.pendingEndPortal && var11 <= 6.25) && var0.method_24828()
                        )
                      {
                        var22 = 0.45;
                     }

                     var0.method_18800(var7 / var26 * var28, var22, var9 / var26 * var28);
                     var0.field_6037 = true;
                     facePointSmoothly(var0, var6);
                  } else if (var24 % 8L == 0L) {
                     var0.method_5942().method_6337(var6.field_1352, var5.method_10264(), var6.field_1350, 1.25);
                     facePointSmoothly(var0, var6);
                  }
               } else {
                  var4.insidePortalTicks++;
                  if (var11 > 0.08) {
                     double var18 = Math.min(0.18, Math.sqrt(var11) * 0.25);
                     double var20 = Math.max(0.05, Math.sqrt(var11));
                     var0.method_18800(var7 / var20 * var18, var0.method_18798().field_1351, var9 / var20 * var18);
                  }

                  int var25 = !var4.pendingEndPortal && !var13 ? 6 : 1;
                  if (var4.insidePortalTicks >= var25 && var24 >= var4.portalCooldownUntilTick) {
                     boolean var19 = var4.pendingEndPortal || var13;
                     var4.pendingPortalPos = null;
                     var4.insidePortalTicks = 0;
                     teleportBoryaThroughPortal(var0, var1, var19, var4, var24);
                     return;
                  }
               }
            }
         }
      }
   }

   public static void tickFast(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.вОбмороке()) {
         PortalAndDimensionHelper.DimState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         if (var4.pendingPortalPos == null && var2 >= var4.portalCooldownUntilTick && var2 % 8L == 0L && var1.method_18456().isEmpty()) {
            MinecraftServer var5 = var1.method_8503();
            class_3222 var6 = findPlayerInOtherDimension(var5, var1, false);
            class_3222 var7 = findPlayerInOtherDimension(var5, var1, true);
            if (var6 != null) {
               class_2338 var8 = findNearestPortalFast(var1, var0.method_24515(), var0.method_24515(), 40, false);
               if (var8 != null) {
                  var4.pendingPortalPos = findPortalFeetPos(var1, var8, false);
                  var4.pendingEndPortal = false;
                  var4.pendingPortalStartTick = var2;
                  var4.pendingPortalUntilTick = var2 + 450L;
                  var4.insidePortalTicks = 0;
                  var4.requesterPlayerId = var6.method_5667();
                  interruptCompetingTasks(var0);
               }
            } else if (var7 != null) {
               class_2338 var15 = findNearestPortalFast(var1, var0.method_24515(), var0.method_24515(), 40, true);
               if (var15 != null) {
                  var4.pendingPortalPos = findPortalFeetPos(var1, var15, true);
                  var4.pendingEndPortal = true;
                  var4.pendingPortalStartTick = var2;
                  var4.pendingPortalUntilTick = var2 + 450L;
                  var4.insidePortalTicks = 0;
                  var4.requesterPlayerId = var7.method_5667();
                  interruptCompetingTasks(var0);
               }
            }
         }

         if (var4.pendingPortalPos == null && var2 >= var4.portalCooldownUntilTick && isStandingInPortal(var1, var0.method_24515())) {
            boolean var12 = isStandingInEndPortal(var1, var0.method_24515());
            class_3222 var13 = findOwnerInSameDimension(var1, var0);
            boolean var14 = findPlayerInOtherDimension(var1.method_8503(), var1, var12) != null;
            boolean var16 = isSurroundedByLava(var1, var0.method_24515());
            boolean var9 = var13 != null && (var0.switched("ходить за мной") || BoryaFollowHelper.isFollowingPlayer(var0));
            boolean var10 = var13 != null && !var14 && !var16;
            if (var2 >= var4.portalAvoidUntilTick && !var9 && !var10) {
               var4.insidePortalTicks += 4;
               int var17 = var14 ? 8 : (var16 ? 12 : 40);
               if (var4.insidePortalTicks >= var17) {
                  var4.insidePortalTicks = 0;
                  teleportBoryaThroughPortal(var0, var1, var12, var4, var2);
                  return;
               }
            } else {
               var4.insidePortalTicks = 0;
               if (var13 != null) {
                  stepOutOfPortalToward(var0, var1, var13.method_19538());
               } else {
                  class_2338 var11 = findSafeStandableSpot(var1, var0.method_24515(), 2, true);
                  if (var11 != null && !isStandingInPortal(var1, var11)) {
                     stepOutOfPortalToward(var0, var1, class_243.method_24953(var11));
                  }
               }
            }
         } else if (var4.pendingPortalPos == null) {
            var4.insidePortalTicks = 0;
         }

         if (var4.guidePortalPos != null) {
            tickPortalGuide(var0, var1, var4, var2);
         }

         if (isNether(var1)) {
            tickNetherAI(var0, var1, var4, var2);
         } else if (isEnd(var1)) {
            tickEndAI(var0, var1, var4, var2);
            DragonFightHelper.tick(var0, var1, var2);
         }

         PiglinBarterHelper.tick(var0, var1, var2);
         ElytraFlightHelper.tick(var0, var1, var2);
         if (!var0.method_6113() && !ElytraFlightHelper.isFlying(var0)) {
            PlayerEmotionAndReactionsHelper.tick(var0, var1, var2);
         }
      }
   }

   private static void tickPortalGuide(BoryaEntity var0, class_3218 var1, PortalAndDimensionHelper.DimState var2, long var3) {
      if (var3 > var2.guideUntilTick) {
         var2.guidePortalPos = null;
      } else {
         class_3222 var5 = findPlayerByIdOrNearest(var1, var0, var2.guidePlayerId, 64.0);
         if (var5 == null) {
            var2.guidePortalPos = null;
         } else {
            double var6 = var0.method_24515().method_10262(var2.guidePortalPos);
            double var8 = var5.method_24515().method_10262(var2.guidePortalPos);
            if (var6 <= 25.0 && var8 <= 49.0) {
               class_2338 var12 = var2.guidePortalPos;
               var2.guidePortalPos = null;
               var0.method_5942().method_6340();
               facePointSmoothly(var0, class_243.method_24953(var12));
               AddonSpeech.speakExact(var0, "Вот и пришли! Портал прямо здесь — можешь заходить!", "радость", 9, "CELEBRATE_HOP", class_243.method_24953(var12));
            } else if (var6 <= 16.0) {
               var0.method_5942().method_6340();
               facePointSmoothly(var0, var5.method_33571());
               if (var3 >= var2.nextGuideWaitLineTick) {
                  var2.nextGuideWaitLineTick = var3 + 140L;
                  AddonSpeech.speakExact(var0, "Я уже у портала! Подходи сюда!", "радость", 9, (String)null, var5.method_33571());
               }
            } else {
               double var10 = var0.method_5858(var5);
               if (var10 > 196.0) {
                  var0.method_5942().method_6340();
                  facePointSmoothly(var0, var5.method_33571());
                  if (var3 >= var2.nextGuideWaitLineTick) {
                     var2.nextGuideWaitLineTick = var3 + 140L;
                     AddonSpeech.speakExact(var0, GUIDE_WAIT_LINES[RNG.nextInt(GUIDE_WAIT_LINES.length)], "вопрос", 6, (String)null, var5.method_33571());
                  }
               } else if (var3 >= var2.nextGuideStepTick || var0.method_5942().method_6357()) {
                  var2.nextGuideStepTick = var3 + 10L;
                  stepTowardPortalGuide(var0, var1, var5, var2, var3);
               }
            }
         }
      }
   }

   private static void stepTowardPortalGuide(BoryaEntity var0, class_3218 var1, class_3222 var2, PortalAndDimensionHelper.DimState var3, long var4) {
      class_243 var6 = var0.method_19538();
      class_243 var7 = class_243.method_24953(var3.guidePortalPos);
      class_243 var8 = var7.method_1020(var6);
      double var9 = var8.method_1033();
      double var11 = Math.hypot(var6.field_1352 - var3.lastGuideX, var6.field_1350 - var3.lastGuideZ);
      if (var11 < 0.45) {
         var3.guideStallCount++;
      } else {
         var3.guideStallCount = 0;
         var3.lastGuideX = var6.field_1352;
         var3.lastGuideZ = var6.field_1350;
      }

      class_2338 var13;
      if (var9 <= 16.0) {
         var13 = var3.guidePortalPos;
      } else {
         double var14 = Math.min(12.0, var9);
         class_243 var16 = var6.method_1019(var8.method_1021(var14 / var9));
         int var17 = class_3532.method_15357(var16.field_1352);
         int var18 = class_3532.method_15357(var16.field_1350);
         int var19 = class_3532.method_15357(var16.field_1351);
         if (isOverworld(var1) && var1.method_8311(var0.method_24515().method_10084())) {
            int var20 = var1.method_8624(class_2903.field_13203, var17, var18);
            if (var20 > var1.method_31607() + 4) {
               var19 = var20;
            }
         }

         class_2338 var26 = new class_2338(var17, var19, var18);
         class_2338 var21 = findSafeStandableSpot(var1, var26, 6, false);
         if (var21 == null && !isOverworld(var1)) {
            var21 = findSafeStandableSpot(var1, new class_2338(var17, var0.method_24515().method_10264(), var18), 8, false);
         }

         var13 = var21 != null ? var21 : var3.guidePortalPos;
      }

      boolean var23 = var0.method_5942().method_6337(var13.method_10263() + 0.5, var13.method_10264(), var13.method_10260() + 0.5, 1.22);
      facePointSmoothly(var0, class_243.method_24953(var13));
      if (!var23 || var3.guideStallCount >= 2) {
         try {
            var0.sendTo(var13);
         } catch (Throwable var22) {
         }

         if (var3.guideStallCount >= 3 && var0.method_24828()) {
            double var15 = var13.method_10263() + 0.5 - var6.field_1352;
            double var24 = var13.method_10260() + 0.5 - var6.field_1350;
            double var25 = Math.max(0.1, Math.hypot(var15, var24));
            var0.method_18800(var15 / var25 * 0.24, var0.field_5976 ? 0.44 : var0.method_18798().field_1351, var24 / var25 * 0.24);
            var0.field_6037 = true;
         }
      }
   }

   public static class_5454 ensurePlayerNearTransition(BoryaEntity var0, class_5454 var1) {
      if (!isCustomTeleportInProgress() && var0 != null && var1 != null) {
         class_3218 var2 = var1.comp_2820();
         if (var2 != null && var0.method_37908() instanceof class_3218 var4) {
            PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
            boolean var6 = isEnd(var4) || isEnd(var2);
            if (var1.comp_2821() != null) {
               class_2338 var7 = class_2338.method_49638(var1.comp_2821());
               if (!var6) {
                  class_2338 var8 = findExactNetherPortalInteriorFeet(var2, var7, 24);
                  if (var8 != null) {
                     return new class_5454(
                        var2,
                        new class_243(var8.method_10263() + 0.5, var8.method_10264() + 0.05, var8.method_10260() + 0.5),
                        class_243.field_1353,
                        var0.method_5791(),
                        var0.method_36455(),
                        class_5454.field_52246.then(class_5454.field_52247)
                     );
                  }
               }

               if (BoryaSmartMineHelper.isStrictlySafeArrival(var2, var7)) {
                  return var1;
               }
            }

            class_243 var9 = findSafePortalDestination(var0, var4, var2, var6, var5);
            return new class_5454(
               var2, var9, class_243.field_1353, var0.method_5791(), var0.method_36455(), class_5454.field_52246.then(class_5454.field_52247)
            );
         } else {
            return var1;
         }
      } else {
         return var1;
      }
   }

   public static class_2338 findExactNetherPortalInteriorFeet(class_3218 var0, class_2338 var1, int var2) {
      if (var0 != null && var1 != null) {
         class_2338 var3 = null;
         if (var0.method_8320(var1).method_26204() == class_2246.field_10316) {
            var3 = var1;
         } else if (var0.method_8320(var1.method_10074()).method_26204() == class_2246.field_10316) {
            var3 = var1.method_10074();
         } else if (var0.method_8320(var1.method_10084()).method_26204() == class_2246.field_10316) {
            var3 = var1.method_10084();
         }

         if (var3 == null) {
            try {
               Optional var4 = var0.method_14173().method_30483(var1, isNether(var0), var0.method_8621());
               if (var4.isPresent()
                  && ((class_2338)var4.get()).method_10262(var1) <= (double)var2 * var2
                  && var0.method_8320((class_2338)var4.get()).method_26204() == class_2246.field_10316) {
                  var3 = (class_2338)var4.get();
               }
            } catch (Throwable var10) {
            }
         }

         if (var3 == null) {
            var3 = findNearestPortalFast(var0, var1, var1, var2, false);
         }

         if (var3 == null) {
            return null;
         }

         class_2338 var11 = findPortalFeetPos(var0, var3, false);
         class_2680 var5 = var0.method_8320(var11);
         class_2680 var6 = var0.method_8320(var11.method_10084());
         class_2680 var7 = var0.method_8320(var11.method_10074());
         boolean var8 = !isDangerousHotBlock(var0, var11.method_10084())
            && var6.method_26220(var0, var11.method_10084()).method_1110()
            && var6.method_26227().method_15769();
         boolean var9 = !var7.method_26215()
            && var7.method_26227().method_15769()
            && !isDangerousHotBlock(var0, var11.method_10074())
            && !var7.method_26220(var0, var11.method_10074()).method_1110();
         return var5.method_26204() == class_2246.field_10316 && var8 && var9 ? var11 : null;
      } else {
         return null;
      }
   }

   private static void teleportBoryaThroughPortal(BoryaEntity var0, class_3218 var1, boolean var2, PortalAndDimensionHelper.DimState var3, long var4) {
      MinecraftServer var6 = var1.method_8503();
      if (var6 != null) {
         class_5321 var7;
         if (var2) {
            var7 = isEnd(var1) ? class_1937.field_25179 : class_1937.field_25181;
         } else {
            var7 = isNether(var1) ? class_1937.field_25179 : class_1937.field_25180;
         }

         class_3218 var8 = var6.method_3847(var7);
         if (var8 != null) {
            if (isNether(var1)) {
               var3.lastNetherPortalPos = var0.method_24515();
            } else if (isEnd(var1)) {
               var3.lastEndPortalPos = var0.method_24515();
            }

            class_5454 var9 = resolveVanillaOrSafeTransition(var0, var1, var8, var2, var3);
            var3.portalCooldownUntilTick = var4 + 180L;
            CUSTOM_TELEPORT_ACTIVE.set(Boolean.TRUE);

            class_1297 var10;
            try {
               var10 = var0.method_5731(var9);
            } finally {
               CUSTOM_TELEPORT_ACTIVE.set(Boolean.FALSE);
            }

            if (var10 instanceof BoryaEntity var11) {
               PortalAndDimensionHelper.DimState var12 = STATES.computeIfAbsent(var11.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
               var12.portalCooldownUntilTick = var8.method_8510() + 300L;
               var12.portalAvoidUntilTick = var8.method_8510() + 600L;
               var11.method_30229();
               var11.field_6017 = 0.0F;
               var11.method_18799(class_243.field_1353);
               var12.pendingPortalPos = null;
               var12.insidePortalTicks = 0;
               var11.method_5942().method_6340();
               BoryaSmartMineHelper.ensureSafePostPortalArrival(var11, var8);
               if (isNether(var8)) {
                  var12.lastNetherPortalPos = var11.method_24515();
                  AddonSkillsData var17 = AddonSkillsData.get(var6);
                  boolean var19 = FIRST_NETHER_SEEN.add(var11.method_5667()) && !AddonSkillsData.isDiscovered(AddonBranch.NETHER);
                  var17.discoverBranch(var6, AddonBranch.NETHER);
                  var17.addXp(var6, AddonBranch.NETHER, 18);
                  if (var19) {
                     AddonSpeech.speakExact(
                        var11,
                        "ОГО!! ГДЕ ЭТО МЫ?! Всё красное, лава повсюду и воздух как из печки... ЭТО НАСТОЯЩИЙ АД?! У меня аж усы встопорщились!",
                        "испуг",
                        5,
                        "SHOCK_BACK",
                        (class_243)null
                     );
                  } else {
                     AddonSpeech.speakExact(var11, "Ух, снова в Аду! Держись рядом, я смотрю за лавой!", "испуг", 6, (String)null, (class_243)null);
                  }
               } else if (!isEnd(var8)) {
                  if (!var2) {
                     var12.lastNetherPortalPos = var11.method_24515();
                  }

                  AddonSpeech.speakExact(var11, "фух, вернулись в обычный мир! Родная травка и небо!", "радость", 9, (String)null, (class_243)null);
               } else {
                  var12.lastEndPortalPos = var11.method_24515();
                  AddonSkillsData var13 = AddonSkillsData.get(var6);
                  boolean var14 = FIRST_END_SEEN.add(var11.method_5667()) && !AddonSkillsData.isDiscovered(AddonBranch.END);
                  var13.discoverBranch(var6, AddonBranch.END);
                  var13.addXp(var6, AddonBranch.END, 18);
                  if (var14) {
                     AddonSpeech.speakExact(
                        var11,
                        "ВАУ!! ЧТО ЭТО ЗА МЕСТО?! Чёрное небо, звёздная пустота и парящие острова... Мы правда попали в Энд?!",
                        "испуг",
                        5,
                        "SHOCK_BACK",
                        (class_243)null
                     );
                  } else {
                     AddonSpeech.speakExact(var11, "Ого, снова Энд! Осторожнее у обрыва, я рядом!", "испуг", 6, (String)null, (class_243)null);
                  }
               }

               var8.method_14199(class_2398.field_11214, var11.method_23317(), var11.method_23318() + 1.0, var11.method_23321(), 24, 0.45, 0.6, 0.45, 0.08);
               var8.method_8396((class_1657)null, var11.method_24515(), class_3417.field_14716, class_3419.field_15248, 0.55F, 1.05F);
               if (!var2) {
                  class_3222 var18 = findPlayerByIdOrNearest(var8, var11, var4 != 0L ? var12.requesterPlayerId : null, 24.0);
                  if (var18 != null && var11.method_5858(var18) > 4.0) {
                     stepOutOfPortalToward(var11, var8, var18.method_19538());
                     var11.method_5942().method_6337(var18.method_23317(), var18.method_23318(), var18.method_23321(), 1.12);
                  } else {
                     class_2338 var20 = findSafeStandableSpot(var8, var11.method_24515(), 2, true);
                     if (var20 != null && !isStandingInPortal(var8, var20)) {
                        stepOutOfPortalToward(var11, var8, class_243.method_24953(var20));
                        var11.method_5942().method_6337(var20.method_10263() + 0.5, var20.method_10264(), var20.method_10260() + 0.5, 1.08);
                     }
                  }
               }
            }
         }
      }
   }

   private static class_5454 resolveVanillaOrSafeTransition(
      BoryaEntity var0, class_3218 var1, class_3218 var2, boolean var3, PortalAndDimensionHelper.DimState var4
   ) {
      class_2338 var5 = var0.method_24515();
      if (!var3 && (isNether(var2) || isOverworld(var2))) {
         class_2338 var17 = null;
         if (var1.method_8320(var5).method_26204() == class_2246.field_10316) {
            var17 = var5;
         } else if (var1.method_8320(var5.method_10084()).method_26204() == class_2246.field_10316) {
            var17 = var5.method_10084();
         } else if (var1.method_8320(var5.method_10074()).method_26204() == class_2246.field_10316) {
            var17 = var5.method_10074();
         } else {
            var17 = findNearestPortalFast(var1, var5, var5, 8, false);
         }

         if (var17 != null) {
            try {
               double var20 = class_2874.method_31109(var1.method_8597(), var2.method_8597());
               class_2338 var9 = var2.method_8621().method_39538(var0.method_23317() * var20, var0.method_23318(), var0.method_23321() * var20);
               boolean var10 = isNether(var2);
               Optional var11 = var2.method_14173().method_30483(var9, var10, var2.method_8621());
               if (var11.isEmpty()) {
                  class_3222 var12 = findPlayerByIdOrNearest(var2, var0, var4.requesterPlayerId, 512.0);
                  if (var12 != null) {
                     class_2338 var13 = findExactNetherPortalInteriorFeet(var2, var12.method_24515(), 36);
                     if (var13 != null && var13.method_10262(var9) <= 4096.0) {
                        class_243 var14 = new class_243(var13.method_10263() + 0.5, var13.method_10264() + 0.05, var13.method_10260() + 0.5);
                        return new class_5454(
                           var2, var14, class_243.field_1353, var0.method_5791(), var0.method_36455(), class_5454.field_52246.then(class_5454.field_52247)
                        );
                     }
                  }
               }

               class_5454 var21 = ((class_2423)class_2246.field_10316).method_60770(var1, var0, var17);
               if (var21 != null && !var21.comp_2825() && var21.comp_2820() == var2 && var21.comp_2821() != null) {
                  return new class_5454(
                     var2,
                     var21.comp_2821(),
                     class_243.field_1353,
                     var0.method_5791(),
                     var0.method_36455(),
                     class_5454.field_52246.then(class_5454.field_52247)
                  );
               }
            } catch (Throwable var16) {
            }
         }
      } else if (var3 && isEnd(var2)) {
         try {
            class_2338 var6 = var1.method_8320(var5).method_26204() == class_2246.field_10027 ? var5 : var5.method_10074();
            class_5454 var7 = ((class_2334)class_2246.field_10027).method_60770(var1, var0, var6);
            if (var7 != null && var7.comp_2820() == var2 && var7.comp_2821() != null) {
               return new class_5454(
                  var2, var7.comp_2821(), class_243.field_1353, var0.method_5791(), var0.method_36455(), class_5454.field_52246.then(class_5454.field_52247)
               );
            }
         } catch (Throwable var15) {
         }
      }

      class_243 var19 = findSafePortalDestination(var0, var1, var2, var3, var4);
      return new class_5454(var2, var19, class_243.field_1353, var0.method_5791(), var0.method_36455(), class_5454.field_52246.then(class_5454.field_52247));
   }

   private static class_243 findSafePortalDestination(BoryaEntity var0, class_3218 var1, class_3218 var2, boolean var3, PortalAndDimensionHelper.DimState var4) {
      class_3222 var5 = null;
      if (var4.requesterPlayerId != null) {
         for (class_3222 var7 : var2.method_18456()) {
            if (var7.method_5667().equals(var4.requesterPlayerId) && !var7.method_7325()) {
               var5 = var7;
               break;
            }
         }
      }

      if (var5 == null) {
         for (class_3222 var27 : var2.method_18456()) {
            if (!var27.method_7325()) {
               var5 = var27;
               break;
            }
         }
      }

      if (var3 || !isNether(var2) && !isOverworld(var2)) {
         if (var5 != null) {
            class_2338 var26 = findSafeStandableSpot(var2, var5.method_24515(), 5, true);
            return var26 != null
               ? new class_243(var26.method_10263() + 0.5, var26.method_10264(), var26.method_10260() + 0.5)
               : new class_243(var5.method_23317(), var5.method_23318(), var5.method_23321());
         } else if (isEnd(var2)) {
            class_2338 var25 = new class_2338(100, 49, 0);
            class_2338 var30 = findSafeStandableSpot(var2, var25, 6, true);
            return var30 != null
               ? new class_243(var30.method_10263() + 0.5, var30.method_10264(), var30.method_10260() + 0.5)
               : new class_243(100.5, 50.0, 0.5);
         } else if (var3 && isOverworld(var2)) {
            class_3222 var24 = findAnyPlayer(var1.method_8503(), var4.requesterPlayerId);
            class_2338 var29 = var24 != null && var24.method_26280() != null ? var24.method_26280() : var2.method_43126();
            class_2338 var31 = findSafeStandableSpot(var2, var29, 8, true);
            return var31 != null
               ? new class_243(var31.method_10263() + 0.5, var31.method_10264(), var31.method_10260() + 0.5)
               : new class_243(var29.method_10263() + 0.5, var29.method_10264() + 1.0, var29.method_10260() + 0.5);
         } else {
            class_3222 var23 = findNearestPlayer(var1, var0, 48.0);
            double var28 = var23 != null ? var23.method_23317() : var0.method_23317();
            double var32 = var23 != null ? var23.method_23321() : var0.method_23321();
            double var33 = isNether(var2) ? 0.125 : 8.0;
            int var34 = class_3532.method_15357(var28 * var33);
            int var36 = class_3532.method_15340(var0.method_24515().method_10264(), isNether(var2) ? 32 : 40, isNether(var2) ? 115 : 180);
            int var37 = class_3532.method_15357(var32 * var33);
            class_2338 var38 = new class_2338(var34, var36, var37);
            class_2338 var17 = findNearestPortalFast(var2, var38, var38, 128, false);
            if (var17 != null) {
               class_2338 var39 = findSafeStandableSpot(var2, var17, 5, true);
               return var39 != null
                  ? new class_243(var39.method_10263() + 0.5, var39.method_10264(), var39.method_10260() + 0.5)
                  : new class_243(var17.method_10263() + 0.5, var17.method_10264(), var17.method_10260() + 0.5);
            } else {
               class_2338 var18 = findSafeStandableSpot(var2, var38, 16, true);
               return var18 != null
                  ? new class_243(var18.method_10263() + 0.5, var18.method_10264(), var18.method_10260() + 0.5)
                  : new class_243(var34 + 0.5, var36, var37 + 0.5);
            }
         }
      } else {
         if (var5 != null) {
            class_2338 var21 = findExactNetherPortalInteriorFeet(var2, var5.method_24515(), 36);
            if (var21 != null) {
               return new class_243(var21.method_10263() + 0.5, var21.method_10264() + 0.05, var21.method_10260() + 0.5);
            }
         }

         double var22 = isNether(var2) ? 0.125 : 8.0;
         class_2338 var8 = var0.method_24515();
         int var9 = class_3532.method_15357(var8.method_10263() * var22);
         int var10 = class_3532.method_15340(var8.method_10264(), isNether(var2) ? 32 : 40, isNether(var2) ? 118 : 180);
         int var11 = class_3532.method_15357(var8.method_10260() * var22);
         class_2338 var12 = new class_2338(var9, var10, var11);
         class_2338 var13 = findExactNetherPortalInteriorFeet(var2, var12, 128);
         if (var13 != null) {
            return new class_243(var13.method_10263() + 0.5, var13.method_10264() + 0.05, var13.method_10260() + 0.5);
         }

         if (var5 != null) {
            class_2338 var35 = BoryaSmartMineHelper.findStrictlySafeArrival(var2, var5.method_24515(), 6);
            if (var35 == null) {
               var35 = findSafeStandableSpot(var2, var5.method_24515(), 6, false);
            }

            return var35 != null
               ? new class_243(var35.method_10263() + 0.5, var35.method_10264(), var35.method_10260() + 0.5)
               : new class_243(var5.method_23317(), var5.method_23318(), var5.method_23321());
         } else {
            class_2338 var14 = BoryaSmartMineHelper.findStrictlySafeArrival(var2, var12, 16);
            if (var14 == null) {
               var14 = findSafeStandableSpot(var2, var12, 16, false);
            }

            if (var14 != null) {
               return new class_243(var14.method_10263() + 0.5, var14.method_10264(), var14.method_10260() + 0.5);
            }

            try {
               Optional var15 = var2.method_14173().method_30482(var12, class_2351.field_11048);
               if (var15.isPresent()) {
                  class_2338 var16 = ((class_5460)var15.get()).field_25936;
                  return new class_243(var16.method_10263() + 0.5, var16.method_10264() + 0.05, var16.method_10260() + 0.5);
               }
            } catch (Throwable var19) {
            }

            return new class_243(var9 + 0.5, var10, var11 + 0.5);
         }
      }
   }

   private static void tickNetherAI(BoryaEntity var0, class_3218 var1, PortalAndDimensionHelper.DimState var2, long var3) {
      MinecraftServer var5 = var1.method_8503();
      class_3222 var6 = findNearestPlayer(var1, var0, 24.0);
      if (var5 != null && var6 != null && var3 >= var2.nextDimXpTick) {
         var2.nextDimXpTick = var3 + 400L;
         AddonSkillsData var7 = AddonSkillsData.get(var5);
         var7.discoverBranch(var5, AddonBranch.NETHER);
         var7.addXp(var5, AddonBranch.NETHER, 6);
      }

      class_2338 var21 = var0.method_24515();
      if (!ElytraFlightHelper.isFlying(var0) && !var0.method_5765()) {
         if (!isDangerousHotBlock(var1, var21) && !isDangerousHotBlock(var1, var21.method_10074())) {
            class_243 var22 = var0.method_18798();
            double var26 = Math.hypot(var22.field_1352, var22.field_1350);
            if (var26 > 0.05) {
               double var11 = var0.method_23317() + var22.field_1352 / var26 * 0.52;
               double var13 = var0.method_23321() + var22.field_1350 / var26 * 0.52;
               class_2338 var15 = class_2338.method_49637(var11, var0.method_23318() + 0.1, var13);
               if (!var15.equals(var21)) {
                  class_2680 var16 = var1.method_8320(var15);
                  class_2680 var17 = var1.method_8320(var15.method_10074());
                  boolean var18 = !var16.method_26220(var1, var15).method_1110() && !isDangerousHotBlock(var1, var15);
                  boolean var19 = !var17.method_26220(var1, var15.method_10074()).method_1110() && !isDangerousHotBlock(var1, var15.method_10074());
                  boolean var20 = isDangerousHotBlock(var1, var15) || !var18 && !var19 && isDangerousHotBlock(var1, var15.method_10074());
                  if (var20) {
                     var0.method_18800(-var22.field_1352 * 0.35, var22.field_1351, -var22.field_1350 * 0.35);
                  }
               }
            }
         } else if (!var0.method_5771()) {
            class_2338 var8 = findSafeStandableSpot(var1, var21, 5, true);
            if (var8 != null) {
               class_243 var9 = class_243.method_24953(var8).method_1020(var0.method_19538());
               double var10 = Math.hypot(var9.field_1352, var9.field_1350);
               if (var10 > 0.05) {
                  double var10001 = var9.field_1352 / var10 * 0.24;
                  double var10003 = var9.field_1350 / var10;
                  var0.method_18800(var10001, var0.method_18798().field_1351, var10003 * 0.24);
               }

               var0.sendTo(var8);
            }
         }
      }

      if (var0.method_5809() && AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR)) {
         int var23 = var0.method_20802();
         if (var23 > 10) {
            var0.method_20803(var23 - 8);
         }
      }

      if (AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         if (var0.method_5809() && !var0.method_5771()) {
            var0.method_20803(0);
         }

         if (var6 != null && var0.method_5858(var6) <= 196.0) {
            var6.method_6092(new class_1293(class_1294.field_5918, 80, 0, true, false));
         }
      }

      if (AddonSkillsData.has(AddonSkill.NETHER_GOLD_FRIEND) && var3 >= var2.nextFireAuraSaveTick) {
         boolean var24 = var0.method_5771();
         boolean var27 = var6 != null && var0.method_5858(var6) <= 256.0 && var6.method_5771();
         if (var24 || var27) {
            var2.nextFireAuraSaveTick = var3 + 2400L;
            var0.method_6092(new class_1293(class_1294.field_5918, 600, 0, false, true));
            if (var6 != null && var0.method_5858(var6) <= 256.0) {
               var6.method_6092(new class_1293(class_1294.field_5918, 600, 0, false, true));
            }

            AddonSpeech.speakExact(
               var0, "ЛАВА!! Держи Огнестойкость на 30 секунд — выбирайся быстрее!", "испуг", 11, (String)null, var6 != null ? var6.method_33571() : null
            );
         }
      }

      tickGhastFireballDefense(var0, var1, var6, var2, var3);
      BoryaNetherUpgradeHelper.tickNetherUpgrade(var0, var1, var6, var3);
      if (AddonSkillsData.has(AddonSkill.NETHER_QUARTZ_NOSE) && var6 != null && var3 >= var2.nextOreSenseTick && !var0.неДоРазговоров()) {
         var2.nextOreSenseTick = var3 + 560L;
         class_2338 var25 = scanValuablesRadius20(var1, var21, true);
         if (var25 != null) {
            performSniffAndPoint(var0, var1, var2, var25, var3);
         }
      }
   }

   private static void tickGhastFireballDefense(BoryaEntity var0, class_3218 var1, class_3222 var2, PortalAndDimensionHelper.DimState var3, long var4) {
      if (var3.handledFireballs.size() > 64) {
         var3.handledFireballs.clear();
      }

      List var6 = var1.method_8390(class_1674.class, var0.method_5829().method_1014(12.0), var1x -> var1x.method_5805() && var0.method_6057(var1x));
      if (!var6.isEmpty()) {
         for (Object var8 : var6) {
            class_243 var9 = ((class_1674)var8).method_18798();
            class_243 var10 = var0.method_19538().method_1020(((class_1674)var8).method_19538());
            boolean var11 = var10.method_1026(var9) > 0.0;
            boolean var12 = var2 != null && var2.method_19538().method_1020(((class_1674)var8).method_19538()).method_1026(var9) > 0.0;
            if (var11 || var12) {
               double var13 = var0.method_5858((class_1297)var8);
               if (var13 > 49.0) {
                  if (var4 >= var3.nextHazardWarnTick) {
                     var3.nextHazardWarnTick = var4 + 140L;
                     var0.eyes().вздрогнуть(((class_1674)var8).method_19538(), 25);
                     AddonSpeech.speakExact(var0, "Осторожно, шар гаста летит!!", "испуг", 11, (String)null, ((class_1674)var8).method_19538());
                  }
               } else if (var3.handledFireballs.add(((class_1674)var8).method_5667())) {
                  float var15 = RNG.nextFloat();
                  float var16 = AddonSkillsData.has(AddonSkill.NETHER_LORD) ? 1.0F : (AddonSkillsData.has(AddonSkill.NETHER_GHAST_SENSE) ? 0.95F : 0.78F);
                  if (var15 < var16) {
                     facePointSmoothly(var0, ((class_1674)var8).method_19538());
                     var0.method_6104(class_1268.field_5808);
                     class_1297 var23 = ((class_1674)var8).method_24921();
                     class_243 var18;
                     if (var23 != null && var23.method_5805()) {
                        var18 = var23.method_33571().method_1020(((class_1674)var8).method_19538()).method_1029();
                     } else {
                        var18 = var9.method_1027() > 1.0E-4 ? var9.method_1029().method_1021(-1.0) : var0.method_5720();
                     }

                     ((class_1674)var8).method_18800(var18.field_1352 * 1.45, var18.field_1351 * 1.45, var18.field_1350 * 1.45);
                     ((class_1674)var8).method_7432(var0);
                     ((class_1674)var8).field_6037 = true;
                     var1.method_14199(
                        class_2398.field_11205,
                        ((class_1674)var8).method_23317(),
                        ((class_1674)var8).method_23318(),
                        ((class_1674)var8).method_23321(),
                        8,
                        0.25,
                        0.25,
                        0.25,
                        0.1
                     );
                     var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14706, class_3419.field_15248, 0.95F, 1.2F);
                     BoryaNetherUpgradeHelper.onGhastFireballDeflected(var0, var1);
                     if (var4 >= var3.nextHazardWarnTick) {
                        var3.nextHazardWarnTick = var4 + 100L;
                        AddonSpeech.speakExact(
                           var0, GHAST_DEFLECT_LINES[RNG.nextInt(GHAST_DEFLECT_LINES.length)], "радость", 9, (String)null, ((class_1674)var8).method_19538()
                        );
                     }

                     return;
                  }

                  if (var15 < 0.9F) {
                     double var17 = -var9.field_1350;
                     double var19 = var9.field_1352;
                     double var21 = Math.max(0.1, Math.hypot(var17, var19));
                     var0.method_18800(var17 / var21 * 0.36, 0.22, var19 / var21 * 0.36);
                     var0.eyes().вздрогнуть(((class_1674)var8).method_19538(), 35);
                     if (var4 >= var3.nextHazardWarnTick) {
                        var3.nextHazardWarnTick = var4 + 120L;
                        AddonSpeech.speakExact(
                           var0, GHAST_SCARED_LINES[RNG.nextInt(GHAST_SCARED_LINES.length)], "испуг", 5, (String)null, ((class_1674)var8).method_19538()
                        );
                     }

                     return;
                  }

                  facePointSmoothly(var0, ((class_1674)var8).method_19538());
                  var0.method_6104(class_1268.field_5808);
                  if (var4 >= var3.nextHazardWarnTick) {
                     var3.nextHazardWarnTick = var4 + 120L;
                     AddonSpeech.speakExact(
                        var0, GHAST_MISS_LINES[RNG.nextInt(GHAST_MISS_LINES.length)], "испуг", 5, (String)null, ((class_1674)var8).method_19538()
                     );
                  }
               }
            }
         }
      }
   }

   private static void performSniffAndPoint(BoryaEntity var0, class_3218 var1, PortalAndDimensionHelper.DimState var2, class_2338 var3, long var4) {
      double var6 = (RNG.nextDouble() - 0.5) * 2.2;
      double var8 = (RNG.nextDouble() - 0.5) * 1.4;
      double var10 = (RNG.nextDouble() - 0.5) * 2.2;
      class_243 var12 = class_243.method_24953(var3).method_1031(var6, var8, var10);
      var2.pointingTarget = var12;
      var2.pointingUntilTick = var4 + 44L;
      var0.показывать(true);
      facePointSmoothly(var0, var12);
      class_243 var13 = var12.method_1020(var0.method_33571()).method_1029();

      for (int var14 = 1; var14 <= 3; var14++) {
         class_243 var15 = var0.method_33571().method_1019(var13.method_1021(var14 * 0.9));
         var1.method_14199(class_2398.field_11207, var15.field_1352, var15.field_1351, var15.field_1350, 1, 0.05, 0.05, 0.05, 0.0);
      }

      var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_18063, class_3419.field_15248, 0.38F, 1.15F + RNG.nextFloat() * 0.12F);
      String var16 = SNIFF_VAGUE_LINES[RNG.nextInt(SNIFF_VAGUE_LINES.length)];
      AddonSpeech.speakExact(var0, var16, "вопрос", 6, (String)null, var12);
      if (isNether(var1)) {
         BoryaNetherUpgradeHelper.onNetherSniffFound(var0, var1);
      }
   }

   public static boolean triggerNetherSniffNow(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.NETHER_QUARTZ_NOSE)) {
         AddonSpeech.speakExact(
            var0,
            "Открой «Нюх на обломки» в ветке Ад — тогда я смогу принюхиваться к породе!",
            "вопрос",
            6,
            (String)null,
            var2 != null ? var2.method_33571() : null
         );
         return true;
      } else {
         long var3 = var1.method_8510();
         PortalAndDimensionHelper.DimState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PortalAndDimensionHelper.DimState());
         class_2338 var6 = scanValuablesRadius20(var1, var0.method_24515(), isNether(var1));
         if (var6 == null) {
            var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_18063, class_3419.field_15248, 0.38F, 1.18F);
            AddonSpeech.speakExact(
               var0,
               "хм... принюхался на 20 блоков вокруг, но рядом одна обычная порода. Пройдём чуть дальше!",
               "вопрос",
               6,
               (String)null,
               var2 != null ? var2.method_33571() : null
            );
            return true;
         } else {
            performSniffAndPoint(var0, var1, var5, var6, var3);
            return true;
         }
      }
   }

   private static void tickEndAI(BoryaEntity var0, class_3218 var1, PortalAndDimensionHelper.DimState var2, long var3) {
      MinecraftServer var5 = var1.method_8503();
      class_3222 var6 = findNearestPlayer(var1, var0, 24.0);
      boolean var7 = DragonFightHelper.isDragonAlive(var1);
      if (var5 != null && var6 != null && var3 >= var2.nextDimXpTick) {
         var2.nextDimXpTick = var3 + 400L;
         AddonSkillsData var8 = AddonSkillsData.get(var5);
         var8.discoverBranch(var5, AddonBranch.END);
         var8.addXp(var5, AddonBranch.END, 6);
      }

      class_2338 var19 = var0.method_24515();
      boolean var9 = ElytraFlightHelper.isFlying(var0);
      class_243 var10 = var0.method_18798();
      if (!var9 && var0.method_24828() && Math.hypot(var10.field_1352, var10.field_1350) > 0.04) {
         int var11 = class_3532.method_15357(var0.method_23317() + Math.signum(var10.field_1352));
         int var12 = class_3532.method_15357(var0.method_23321() + Math.signum(var10.field_1350));
         if (isVoidDrop(var1, new class_2338(var11, var19.method_10264(), var12))) {
            var0.method_18800(-var10.field_1352 * 0.5, var10.field_1351, -var10.field_1350 * 0.5);
         }
      }

      if (!var9) {
         List var20 = var1.method_8390(
            class_1560.class, var0.method_5829().method_1014(10.0), var0x -> var0x.method_5805() && !var0x.method_7028() && var0x.method_5968() == null
         );
         if (!var20.isEmpty()) {
            var0.eyes().смотреть(new class_243(var0.method_23317(), var0.method_23318() - 1.5, var0.method_23321()), false);
         }
      }

      List var21 = var1.method_8390(class_1295.class, var0.method_5829().method_1014(2.8), var0x -> var0x.method_5805());
      if (!var9 && !var21.isEmpty()) {
         class_1295 var22 = (class_1295)var21.get(0);
         double var13 = var0.method_23317() - var22.method_23317();
         double var15 = var0.method_23321() - var22.method_23321();
         double var17 = Math.max(0.1, Math.hypot(var13, var15));
         var0.method_18800(var13 / var17 * 0.28, var0.method_18798().field_1351, var15 / var17 * 0.28);
         if (var3 >= var2.nextHazardWarnTick) {
            var2.nextHazardWarnTick = var3 + 160L;
            AddonSpeech.speakExact(var0, "фу, дыхание дракона! Отходим из этого облака!", "испуг", 11, (String)null, var22.method_19538());
         }
      }

      boolean var23 = !var0.method_6128() && (var0.method_23318() < 8.0 || var0.field_6017 > 6.0F && isVoidDrop(var1, var19));
      if (var23 && (AddonSkillsData.has(AddonSkill.END_VOID_BALANCE) || var0.method_23318() < -4.0) && var3 >= var2.nextVoidRescueTick) {
         var2.nextVoidRescueTick = var3 + 100L;
         class_2338 var24 = var6 != null && !isVoidDrop(var1, var6.method_24515()) ? var6.method_24515() : new class_2338(100, 50, 0);
         class_2338 var14 = findSafeStandableSpot(var1, var24, 8, true);
         if (var14 != null) {
            var0.field_6017 = 0.0F;
            var0.method_5859(var14.method_10263() + 0.5, var14.method_10264(), var14.method_10260() + 0.5);
            var0.method_18800(0.0, 0.0, 0.0);
            var1.method_8396((class_1657)null, var14, class_3417.field_14890, class_3419.field_15248, 0.9F, 1.1F);
            AddonSpeech.speakExact(var0, "ух, чуть в Бездну не свалился!! Хорошо, что лапы удержали!", "испуг", 5, (String)null, (class_243)null);
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_SHULKER_DODGE)) {
         if (var0.method_6059(class_1294.field_5902)) {
            var0.method_6016(class_1294.field_5902);
         }

         List var25 = var1.method_8390(class_1678.class, var0.method_5829().method_1014(10.0), var0x -> var0x.method_5805());
         if (!var25.isEmpty() && var3 >= var2.nextHazardWarnTick) {
            var2.nextHazardWarnTick = var3 + 160L;
            AddonSpeech.speakExact(var0, "Снаряд шалкера летит! Сбивай его!", "испуг", 11, (String)null, ((class_1678)var25.get(0)).method_19538());
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_SLOW_FALL) && var3 >= var2.nextSlowFallTick) {
         boolean var26 = !var0.method_6128() && var0.field_6017 > 3.5F && !var0.method_5740();
         boolean var29 = var6 != null && var0.method_5858(var6) <= 256.0 && var6.field_6017 > 4.0F && !var6.method_6128();
         if (var26 || var29) {
            var2.nextSlowFallTick = var3 + 600L;
            var0.method_6092(new class_1293(class_1294.field_5906, 160, 0, true, false));
            if (var6 != null && var0.method_5858(var6) <= 256.0) {
               var6.method_6092(new class_1293(class_1294.field_5906, 160, 0, true, false));
            }
         }
      }

      if (!var7 && AddonSkillsData.has(AddonSkill.END_TREASURE_SENSE) && var6 != null && var3 >= var2.nextEndSenseTick && !var0.неДоРазговоров()) {
         var2.nextEndSenseTick = var3 + 600L;
         List var27 = var1.method_8390(class_1606.class, var0.method_5829().method_1014(18.0), var0x -> var0x.method_5805());
         if (!var27.isEmpty()) {
            AddonSpeech.speakExact(
               var0, "Чует мой хвост — рядом шалкеры, значит где-то здесь сокровища!", "радость", 9, (String)null, ((class_1606)var27.get(0)).method_19538()
            );
         }
      }

      if (AddonSkillsData.has(AddonSkill.END_CHAMPION) && var6 != null) {
         if (var0.method_5858(var6) <= 324.0) {
            var6.method_6092(new class_1293(class_1294.field_5925, 260, 0, true, false));
         }

         if (var6.method_23318() < 0.0 && var3 >= var2.nextPlayerVoidRescueTick) {
            class_2338 var28 = findSafeStandableSpot(var1, var19, 8, true);
            if (var28 == null) {
               var28 = findSafeStandableSpot(var1, new class_2338(100, 50, 0), 8, true);
            }

            if (var28 != null) {
               var2.nextPlayerVoidRescueTick = var3 + 1800L;
               var6.field_6017 = 0.0F;
               var6.method_5859(var28.method_10263() + 0.5, var28.method_10264(), var28.method_10260() + 0.5);
               var6.method_6092(new class_1293(class_1294.field_5906, 120, 0, false, true));
               var1.method_8396((class_1657)null, var28, class_3417.field_14890, class_3419.field_15248, 1.0F, 1.0F);
               AddonSpeech.speakExact(var0, "ПОЙМАЛ ТЕБЯ!! Держись за край, не падай в Бездну!", "испуг", 11, (String)null, var6.method_33571());
            }
         }
      }
   }

   public static float bonusDamageForDimensionSkills(BoryaEntity var0, class_1588 var1, float var2) {
      if (!(var0 != null && var1 != null && var1.method_37908() instanceof class_3218 var4)) {
         return 0.0F;
      } else if (isNether(var4) && AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         return var2 * 0.2F;
      } else {
         return isEnd(var4) && AddonSkillsData.has(AddonSkill.END_TREASURE_SENSE) ? var2 * 0.3F : 0.0F;
      }
   }

   public static void interruptCompetingTasks(BoryaEntity var0) {
      if (var0 != null) {
         AddonBoryaState.stopOrder(var0);

         try {
            if (var0.tasks() != null) {
               var0.tasks().прервать(var0, "команда");
            }
         } catch (Throwable var2) {
         }

         var0.method_5942().method_6340();
      }
   }

   public static void facePointSmoothly(BoryaEntity var0, class_243 var1) {
      if (var0 != null && var1 != null) {
         double var2 = var1.field_1352 - var0.method_23317();
         double var4 = var1.field_1351 - var0.method_23320();
         double var6 = var1.field_1350 - var0.method_23321();
         double var8 = Math.max(1.0E-4, Math.hypot(var2, var6));
         float var10 = (float)(Math.toDegrees(Math.atan2(var6, var2)) - 90.0);
         float var11 = (float)(-Math.toDegrees(Math.atan2(var4, var8)));
         var0.method_36456(var10);
         var0.field_6283 = var10;
         var0.field_6241 = var10;
         var0.method_36457(class_3532.method_15363(var11, -65.0F, 65.0F));
         var0.method_5988().method_6230(var1.field_1352, var1.field_1351, var1.field_1350, 60.0F, 45.0F);
         var0.eyes().смотреть(var1, false);
      }
   }

   private static class_2338 scanValuablesRadius20(class_3218 var0, class_2338 var1, boolean var2) {
      class_2338 var3 = null;
      byte var4 = 0;
      double var5 = Double.MAX_VALUE;
      byte var7 = 20;

      for (int var8 = -var7; var8 <= var7; var8++) {
         for (int var9 = -8; var9 <= 8; var9++) {
            for (int var10 = -var7; var10 <= var7; var10++) {
               if (var8 * var8 + var10 * var10 <= var7 * var7) {
                  class_2338 var11 = var1.method_10069(var8, var9, var10);
                  class_2248 var12 = var0.method_8320(var11).method_26204();
                  byte var13 = 0;
                  if (var12 == class_2246.field_22109) {
                     var13 = 5;
                  } else if (var12 == class_2246.field_10442 || var12 == class_2246.field_29029) {
                     var13 = 4;
                  } else if (var12 == class_2246.field_10013 || var12 == class_2246.field_29220) {
                     var13 = 4;
                  } else if (var12 == class_2246.field_23077 || var12 == class_2246.field_10571 || var12 == class_2246.field_29026) {
                     var13 = 3;
                  } else if (var2 && var12 == class_2246.field_10213) {
                     var13 = 2;
                  }

                  if (var13 > 0) {
                     double var14 = var11.method_10262(var1);
                     if (var13 > var4 || var13 == var4 && var14 < var5) {
                        var4 = var13;
                        var5 = var14;
                        var3 = var11;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   public static class_2338 findNearestAnyPortal(class_3218 var0, class_2338 var1, class_2338 var2, int var3) {
      if (var0 != null && var1 != null) {
         class_2338 var4 = var2 != null ? var2 : var1;
         class_2338 var5 = findNearestPortalFast(var0, var1, var4, var3, false);
         class_2338 var6 = findNearestPortalFast(var0, var1, var4, var3, true);
         if (var5 != null && var6 != null) {
            return var1.method_10262(var6) < var1.method_10262(var5) ? var6 : var5;
         } else {
            return var6 != null ? var6 : var5;
         }
      } else {
         return null;
      }
   }

   private static class_2338 findNearestPortalFast(class_3218 var0, class_2338 var1, class_2338 var2, int var3, boolean var4) {
      if (!var4) {
         try {
            Optional var5 = var0.method_19494()
               .method_20006(
                  var0x -> var0x.method_40230().map(var0xx -> "nether_portal".equals(var0xx.method_29177().method_12832())).orElse(false),
                  var1,
                  var3,
                  class_4155.field_18489
               );
            if (var5.isPresent() && var0.method_8320((class_2338)var5.get()).method_26204() == class_2246.field_10316) {
               return (class_2338)var5.get();
            }
         } catch (Throwable var19) {
         }
      }

      int var20 = Math.min(var3, var4 ? 64 : 36);
      class_2248 var6 = var4 ? class_2246.field_10027 : class_2246.field_10316;
      class_2338 var7 = null;
      double var8 = Double.MAX_VALUE;
      int var10 = Math.max(var0.method_31607() + 1, var1.method_10264() - 24);
      int var11 = Math.min(var0.method_31600() - 2, var1.method_10264() + 24);

      for (int var12 = -var20; var12 <= var20; var12++) {
         for (int var13 = -var20; var13 <= var20; var13++) {
            for (int var14 = var10; var14 <= var11; var14++) {
               class_2338 var15 = new class_2338(var1.method_10263() + var12, var14, var1.method_10260() + var13);
               class_2248 var16 = var0.method_8320(var15).method_26204();
               if (var16 == var6 || var4 && var16 == class_2246.field_10613) {
                  double var17 = var15.method_10262(var1) * 0.7 + var15.method_10262(var2) * 0.3;
                  if (var17 < var8) {
                     var8 = var17;
                     var7 = var15;
                  }
               }
            }
         }
      }

      return var7;
   }

   private static class_2338 findPortalFeetPos(class_3218 var0, class_2338 var1, boolean var2) {
      if (var2) {
         return var1;
      }

      class_2338 var3 = var1;

      for (int var4 = 0; var4 < 6; var4++) {
         class_2338 var5 = var3.method_10074();
         if (var0.method_8320(var5).method_26204() != class_2246.field_10316) {
            break;
         }

         var3 = var5;
      }

      return var3;
   }

   private static boolean isDangerousHotBlock(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1);
      class_2248 var3 = var2.method_26204();
      return var3 == class_2246.field_10164 || var3 == class_2246.field_10036 || var3 == class_2246.field_22089 || var3 == class_2246.field_10092;
   }

   private static boolean isVoidDrop(class_3218 var0, class_2338 var1) {
      for (int var2 = 1; var2 <= 7; var2++) {
         class_2338 var3 = var1.method_10087(var2);
         if (var3.method_10264() < var0.method_31607()) {
            return true;
         }

         if (!var0.method_8320(var3).method_26220(var0, var3).method_1110()) {
            return false;
         }
      }

      return true;
   }

   private static boolean isStandingInPortal(class_3218 var0, class_2338 var1) {
      class_2248 var2 = var0.method_8320(var1).method_26204();
      class_2248 var3 = var0.method_8320(var1.method_10084()).method_26204();
      class_2248 var4 = var0.method_8320(var1.method_10074()).method_26204();
      return var2 == class_2246.field_10316
         || var3 == class_2246.field_10316
         || var2 == class_2246.field_10027
         || var3 == class_2246.field_10027
         || var4 == class_2246.field_10027
         || var2 == class_2246.field_10613
         || var3 == class_2246.field_10613
         || var4 == class_2246.field_10613;
   }

   private static boolean isStandingInEndPortal(class_3218 var0, class_2338 var1) {
      class_2248 var2 = var0.method_8320(var1).method_26204();
      class_2248 var3 = var0.method_8320(var1.method_10084()).method_26204();
      class_2248 var4 = var0.method_8320(var1.method_10074()).method_26204();
      return var2 == class_2246.field_10027
         || var3 == class_2246.field_10027
         || var4 == class_2246.field_10027
         || var2 == class_2246.field_10613
         || var3 == class_2246.field_10613
         || var4 == class_2246.field_10613;
   }

   private static class_2338 findSafeStandableSpot(class_3218 var0, class_2338 var1, int var2, boolean var3) {
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (int var7 = var3 ? 1 : 0; var7 <= var2; var7++) {
         for (int var8 = -var7; var8 <= var7; var8++) {
            for (int var9 = -var7; var9 <= var7; var9++) {
               if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                  for (int var10 = 0; var10 <= 5; var10++) {
                     for (int var14 : var10 == 0 ? new int[]{0} : new int[]{1, -1}) {
                        class_2338 var15 = var1.method_10069(var8, var10 * var14, var9);
                        if ((!var3 || !isStandingInPortal(var0, var15)) && isSafeStandable(var0, var15)) {
                           double var16 = var15.method_10262(var1);
                           if (var16 < var5) {
                              var5 = var16;
                              var4 = var15;
                           }
                        }
                     }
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

   private static boolean isSafeStandable(class_3218 var0, class_2338 var1) {
      class_2338 var2 = var1.method_10074();
      class_2680 var3 = var0.method_8320(var2);
      if (var3.method_26215() || !var3.method_26227().method_15769() || isDangerousHotBlock(var0, var2)) {
         return false;
      }

      if (var3.method_26220(var0, var2).method_1110()) {
         return false;
      }

      class_2680 var4 = var0.method_8320(var1);
      class_2680 var5 = var0.method_8320(var1.method_10084());
      return !isDangerousHotBlock(var0, var1)
         && !isDangerousHotBlock(var0, var1.method_10084())
         && var4.method_26220(var0, var1).method_1110()
         && var4.method_26227().method_15769()
         && var5.method_26220(var0, var1.method_10084()).method_1110()
         && var5.method_26227().method_15769();
   }

   private static class_3222 findPlayerInOtherDimension(MinecraftServer var0, class_3218 var1, boolean var2) {
      if (var0 == null) {
         return null;
      }

      class_5321 var3 = var2
         ? (isEnd(var1) ? class_1937.field_25179 : class_1937.field_25181)
         : (isNether(var1) ? class_1937.field_25179 : class_1937.field_25180);
      class_3218 var4 = var0.method_3847(var3);
      if (var4 == null) {
         return null;
      }

      for (Object var6 : var4.method_18456()) {
         if (!((class_3222)var6).method_7325()) {
            return (class_3222)var6;
         }
      }

      return null;
   }

   private static class_3222 findAnyPlayer(MinecraftServer var0, UUID var1) {
      if (var0 == null) {
         return null;
      }

      List var2 = var0.method_3760().method_14571();
      if (var1 != null) {
         for (Object var4 : var2) {
            if (((class_3222)var4).method_5667().equals(var1)) {
               return (class_3222)var4;
            }
         }
      }

      return var2.isEmpty() ? null : (class_3222)var2.get(0);
   }

   private static class_3222 findPlayerByIdOrNearest(class_3218 var0, BoryaEntity var1, UUID var2, double var3) {
      if (var2 != null) {
         for (Object var6 : var0.method_18456()) {
            if (((class_3222)var6).method_5667().equals(var2) && !((class_3222)var6).method_7325()) {
               return (class_3222)var6;
            }
         }
      }

      return findNearestPlayer(var0, var1, var3);
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      Object var4 = null;
      double var5 = var2 * var2;

      for (Object var8 : var0.method_18456()) {
         if (!((class_3222)var8).method_7325()) {
            double var9 = var1.method_5858((class_1297)var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return (class_3222)var4;
   }

   private static class_3222 findOwnerInSameDimension(class_3218 var0, BoryaEntity var1) {
      if (var0 != null && var1 != null) {
         UUID var2 = BoryaMultiplayerHelper.getOwnerUuid(var1);
         if (var2 != null) {
            for (class_3222 var4 : var0.method_18456()) {
               if (var4 != null && var4.method_5805() && !var4.method_7325() && var2.equals(var4.method_5667())) {
                  return var4;
               }
            }

            return null;
         } else {
            return findNearestPlayer(var0, var1, 64.0);
         }
      } else {
         return null;
      }
   }

   private static boolean isSurroundedByLava(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         int var2 = 0;

         for (class_2350 var4 : class_2353.field_11062) {
            class_2338 var5 = var1.method_10093(var4);
            if (isDangerousHotBlock(var0, var5)
               || isDangerousHotBlock(var0, var5.method_10074())
               || var0.method_8316(var5).method_15767(class_3486.field_15518)
               || var0.method_8316(var5.method_10074()).method_15767(class_3486.field_15518)) {
               var2++;
            }
         }

         return var2 >= 2;
      } else {
         return false;
      }
   }

   public static void stepOutOfPortalToward(BoryaEntity var0, class_3218 var1, class_243 var2) {
      if (var0 != null && var1 != null && var2 != null && isStandingInPortal(var1, var0.method_24515())) {
         class_2338 var3 = var0.method_24515();
         class_2338 var4 = null;
         double var5 = Double.MAX_VALUE;

         for (int var7 = -2; var7 <= 2; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               if (var7 != 0 || var8 != 0) {
                  for (int var9 = -1; var9 <= 1; var9++) {
                     class_2338 var10 = var3.method_10069(var7, var9, var8);
                     if (!isStandingInPortal(var1, var10) && isSafeStandable(var1, var10)) {
                        double var11 = var10.method_10268(var2.field_1352, var2.field_1351, var2.field_1350);
                        if (var11 < var5) {
                           var5 = var11;
                           var4 = var10;
                        }
                     }
                  }
               }
            }
         }

         if (var4 != null) {
            double var15 = var4.method_10263() + 0.5 - var0.method_23317();
            double var16 = var4.method_10260() + 0.5 - var0.method_23321();
            double var17 = Math.max(0.05, Math.hypot(var15, var16));
            double var13 = var4.method_10264() > var0.method_23318() + 0.25 && var0.method_24828() ? 0.42 : var0.method_18798().field_1351;
            var0.method_18800(var15 / var17 * 0.28, var13, var16 / var17 * 0.28);
            var0.field_6037 = true;
            var0.method_5942().method_6337(var4.method_10263() + 0.5, var4.method_10264(), var4.method_10260() + 0.5, 1.25);
         }
      }
   }

   private static final class DimState {
      class_2338 pendingPortalPos;
      boolean pendingEndPortal;
      long pendingPortalStartTick;
      long pendingPortalUntilTick;
      int insidePortalTicks;
      long portalCooldownUntilTick;
      long portalAvoidUntilTick;
      UUID requesterPlayerId;
      class_2338 lastNetherPortalPos;
      class_2338 lastEndPortalPos;
      class_2338 guidePortalPos;
      UUID guidePlayerId;
      long guideUntilTick;
      long nextGuideWaitLineTick;
      long nextGuideStepTick;
      double lastGuideX;
      double lastGuideZ;
      int guideStallCount;
      long pointingUntilTick;
      class_243 pointingTarget;
      long playerCommandPriorityUntilTick;
      long nextDimXpTick;
      long nextHazardWarnTick;
      long nextOreSenseTick;
      long nextFireAuraSaveTick;
      long nextVoidRescueTick;
      long nextPlayerVoidRescueTick;
      long nextSlowFallTick;
      long nextEndSenseTick;
      final Set<UUID> handledFireballs = ConcurrentHashMap.newKeySet();
   }
}
