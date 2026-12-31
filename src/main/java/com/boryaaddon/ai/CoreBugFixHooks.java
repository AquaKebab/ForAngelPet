package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.face.FacePanel;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Bubble;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.Кирка;
import net.donila.friend.task.Постройка;
import net.donila.friend.task.Снаряжение;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
import net.donila.friend.wood.Request;
import net.minecraft.class_11;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1430;
import net.minecraft.class_1439;
import net.minecraft.class_1440;
import net.minecraft.class_1456;
import net.minecraft.class_1493;
import net.minecraft.class_1501;
import net.minecraft.class_1536;
import net.minecraft.class_1560;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1590;
import net.minecraft.class_1628;
import net.minecraft.class_1641;
import net.minecraft.class_1657;
import net.minecraft.class_1680;
import net.minecraft.class_1681;
import net.minecraft.class_1738;
import net.minecraft.class_1743;
import net.minecraft.class_1747;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1819;
import net.minecraft.class_1820;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1832;
import net.minecraft.class_1835;
import net.minecraft.class_1937;
import net.minecraft.class_2231;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2281;
import net.minecraft.class_2304;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_2354;
import net.minecraft.class_2362;
import net.minecraft.class_2363;
import net.minecraft.class_238;
import net.minecraft.class_2389;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2478;
import net.minecraft.class_2482;
import net.minecraft.class_2488;
import net.minecraft.class_2510;
import net.minecraft.class_2527;
import net.minecraft.class_2531;
import net.minecraft.class_2533;
import net.minecraft.class_2544;
import net.minecraft.class_2561;
import net.minecraft.class_2577;
import net.minecraft.class_2586;
import net.minecraft.class_2609;
import net.minecraft.class_2640;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2742;
import net.minecraft.class_2745;
import net.minecraft.class_2818;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3708;
import net.minecraft.class_3749;
import net.minecraft.class_3922;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3988;
import net.minecraft.class_4174;
import net.minecraft.class_4466;
import net.minecraft.class_4836;
import net.minecraft.class_7260;
import net.minecraft.class_7477;
import net.minecraft.class_7923;
import net.minecraft.class_8103;
import net.minecraft.class_8111;
import net.minecraft.class_8923;
import net.minecraft.class_9236;
import net.minecraft.class_9298;
import net.minecraft.class_9334;
import net.minecraft.class_9362;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.class_4153.class_4155;
import net.minecraft.class_9298.class_8751;
import net.minecraft.server.MinecraftServer;

public final class CoreBugFixHooks {
   private static final Map<UUID, CoreBugFixHooks.HitThrottle> PLAYER_HIT_THROTTLE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> REWARDED_KILL_MOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> BUNKER_HOLD_SINCE = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.GateTracker> GATE_TRACKERS = new ConcurrentHashMap<>();
   private static final Map<class_2338, Long> GATE_CLOSE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> HOUSE_NEAR_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> PEN_GATE_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_GIFT_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<String, Integer> LAST_GIFT_LINE_IDX = new ConcurrentHashMap<>();
   private static final Map<UUID, WeakReference<BoryaEntity>> LIVE_BORYAS = new ConcurrentHashMap<>();
   private static volatile boolean aiChatMuteScriptedSpeech = false;
   private static final ThreadLocal<Boolean> AI_SPEECH_PASS = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static Field walkerOpenedField;
   private static Method walkerCancelCloseMethod;
   private static boolean walkerGateReflectInit;
   private static Field pingActiveOrdersField;
   private static Field pingOrderBlockPosField;
   private static Field pingOrderActionIdField;
   private static boolean pingReflectInit;
   private static final Set<UUID> EATING_PROP_ACTIVE = ConcurrentHashMap.newKeySet();
   private static volatile Field NATIVE_EQUIP_FIGHT_TICK_FIELD;
   private static volatile boolean NATIVE_EQUIP_FIGHT_TICK_SEARCHED = false;
   private static final Map<UUID, double[]> LAST_TELEPORT_CHECK_POS = new ConcurrentHashMap<>();
   private static final double MAX_BORYA_BREAK_REACH_SQ = 72.25;
   private static final Map<UUID, CoreBugFixHooks.BrainWatch> BRAIN_WATCHDOG = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> HUNGRY_WITH_FOOD_SINCE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_FAILSAFE_BITE_TICK = new ConcurrentHashMap<>();
   private static volatile long nextLegacyTorchCheckTick = 0L;
   private static final Map<UUID, CoreBugFixHooks.AnimatedEatSession> ACTIVE_ANIM_EAT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_ANIM_EAT_FINISH_TICK = new ConcurrentHashMap<>();
   private static final Map<class_2248, Boolean> ARCHITECTURAL_BLOCK_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> IGLOO_CURING_CACHE = new ConcurrentHashMap<>();
   private static final Map<UUID, class_2338> PENDING_MLG_PICKUP_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PENDING_MLG_PICKUP_TICK = new ConcurrentHashMap<>();
   private static final Map<class_2338, Long> WALKER_GATE_OPEN_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Map<class_2338, long[]>> RECENT_OPENED_GATES = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.PlayerActivity> PLAYER_ACTIVITY = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_CASUAL_IDX = new ConcurrentHashMap<>();
   private static final Random DIALOGUE_RNG = new Random();
   private static final String[] CUTE_STILL_CASUAL_LINES = new String[]{
      "Хорошо тут. Тихо.",
      "Когда ты рядом, мне как-то спокойнее.",
      "Мрр. Просто сижу рядышком.",
      "Рыбки бы сейчас. Просто так, без повода.",
      "Ушки погрел, хвост на месте. Всё в порядке.",
      "Хорошо, что ты есть.",
      "Если устанешь, я тут посижу. Я не спешу.",
      "Моргни медленно. У котов это значит я тебе доверяю.",
      "У меня нос чешется. Наверное, к чему-то хорошему.",
      "Ты молчишь, и я помолчу. Мне так даже нравится.",
      "С тобой даже просто стоять уютно.",
      "Мне показалось, или там облако похоже на рыбку?",
      "Глаза сами щурятся. Хорошо тут.",
      "Не волнуйся, я тут. Никуда не ухожу.",
      "Если станет скучно, погладь меня. Я помурчу.",
      "Я не мурчал! Ну ладно, может чуть-чуть.",
      "Тихо так. Аж на солнышке полежать захотелось.",
      "Интересно, о чём думают овцы, когда просто стоят?",
      "Люблю, когда никто не шипит и не стреляет.",
      "Ты хороший. Просто хотел сказать."
   };
   private static final String[] CUTE_TRAVEL_CASUAL_LINES = new String[]{
      "Куда мы сегодня? Ладно, мне всё равно, я за тобой.",
      "Хорошо идём. Вдвоём дорога короче.",
      "Интересно, что там за следующим холмом?",
      "С тобой хоть на край света. Только не в воду.",
      "Ушки на макушке! Хорошая прогулка.",
      "Вдвоём бегать намного веселее.",
      "Если найдём что-то красивое, остановимся посмотреть?",
      "Лапы размял, можно и дальше идти!"
   };
   private static final String[] CUTE_BUILD_WATCH_LINES = new String[]{
      "О, красиво выходит! Мне тут уже нравится.",
      "Домик строишь? А мне тёплый уголок оставишь?",
      "Ты строишь, я смотрю. Хороший вкус!",
      "Аккуратно ставишь. Уютно получится.",
      "Мне нравится, как ты строишь. Тихо сижу, не мешаю."
   };
   private static final Map<String, Set<Long>> PLAYER_PLACED_BLOCKS = new ConcurrentHashMap<>();
   private static final Map<UUID, CoreBugFixHooks.ComeHereStuckWatch> COME_HERE_WATCH = new ConcurrentHashMap<>();
   private static double friendXpFraction;
   private static long friendXpWindowStartTick = -1L;
   private static int friendXpGrantedInWindow;
   private static volatile boolean slitWeightCleared = false;
   private static final Map<UUID, Long> LAST_PLAYER_CHAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_AMBIENT_SPEECH_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_SPEECH_TEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_SPEECH_TEXT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, String> LAST_CHAT_ECHO_TEXT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_CHAT_ECHO_TICK = new ConcurrentHashMap<>();

   public static void setAiChatMuteScriptedSpeech(boolean var0) {
      aiChatMuteScriptedSpeech = var0;
   }

   public static boolean isAiChatMuteScriptedSpeech() {
      return aiChatMuteScriptedSpeech;
   }

   public static boolean shouldMuteScriptedSpeech() {
      return aiChatMuteScriptedSpeech && !Boolean.TRUE.equals(AI_SPEECH_PASS.get());
   }

   public static void runWithAiSpeechAllowed(Runnable var0) {
      if (var0 != null) {
         Boolean var1 = AI_SPEECH_PASS.get();
         AI_SPEECH_PASS.set(Boolean.TRUE);

         try {
            var0.run();
         } finally {
            AI_SPEECH_PASS.set(var1);
         }
      }
   }

   private CoreBugFixHooks() {
   }

   public static void clearAll() {
      PLAYER_HIT_THROTTLE.clear();
      REWARDED_KILL_MOBS.clear();
      BUNKER_HOLD_SINCE.clear();
      BRAIN_WATCHDOG.clear();
      EATING_PROP_ACTIVE.clear();
      HUNGRY_WITH_FOOD_SINCE.clear();
      LAST_FAILSAFE_BITE_TICK.clear();
      GATE_TRACKERS.clear();
      GATE_CLOSE_COOLDOWN.clear();
      WALKER_GATE_OPEN_COOLDOWN.clear();
      RECENT_OPENED_GATES.clear();
      HOUSE_NEAR_CACHE.clear();
      PEN_GATE_CACHE.clear();
      LAST_GIFT_SPEAK_TICK.clear();
      LAST_GIFT_LINE_IDX.clear();
      LAST_CHAT_ECHO_TEXT.clear();
      LAST_CHAT_ECHO_TICK.clear();
      LIVE_BORYAS.clear();
      LAST_TELEPORT_CHECK_POS.clear();
      ACTIVE_ANIM_EAT.clear();
      LAST_ANIM_EAT_FINISH_TICK.clear();
      PLAYER_ACTIVITY.clear();
      LAST_CASUAL_IDX.clear();
      PENDING_MLG_PICKUP_POS.clear();
      PENDING_MLG_PICKUP_TICK.clear();
      COME_HERE_WATCH.clear();
      TargetedMineLogic.clearAll();
      nextLegacyTorchCheckTick = 0L;
      resetFriendXpPacing();
      clearStaticMapField(PlayerEmotionAndReactionsHelper.class, "STATES");
      clearStaticMapField(BoryaSmeltHelper.class, "AUTO_SMELT");
      clearStaticMapField(ChatLogicHelper.class, "CONFUSED_BAGS");
   }

   private static void clearStaticMapField(Class<?> var0, String var1) {
      try {
         Field var2 = var0.getDeclaredField(var1);
         var2.setAccessible(true);
         if (var2.get(null) instanceof Map var4) {
            var4.clear();
         }
      } catch (Throwable var5) {
      }
   }

   public static void clearBunkerHold(UUID var0) {
      if (var0 != null) {
         BUNKER_HOLD_SINCE.remove(var0);
      }
   }

   public static boolean checkAndTrackBunkerHold(UUID var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = BUNKER_HOLD_SINCE.putIfAbsent(var0, var1);
      if (var3 != null) {
         if (var1 < var3) {
            BUNKER_HOLD_SINCE.put(var0, var1);
            return true;
         }

         if (var1 - var3 >= 160L) {
            return false;
         }
      }

      return true;
   }

   public static boolean shouldProcessPlayerHitReaction(BoryaEntity var0, class_3218 var1, class_1282 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (var2.method_48789(class_8103.field_42246)) {
         return false;
      }

      if (var2.method_49708(class_8111.field_47737)
         || var2.method_5526() instanceof class_9236
         || var2.method_5526() instanceof class_1680
         || var2.method_5526() instanceof class_1681
         || var2.method_5526() instanceof class_1536) {
         return false;
      }

      if (!(var2.method_5529() instanceof class_3222)) {
         return false;
      }

      long var3 = var1.method_8510();
      CoreBugFixHooks.HitThrottle var5 = PLAYER_HIT_THROTTLE.computeIfAbsent(var0.method_5667(), var0x -> new CoreBugFixHooks.HitThrottle());
      if (var3 - var5.lastHitTick > 700L) {
         var5.recentHits = 0;
      }

      if (var3 < var5.nextSpeakTick) {
         var5.lastHitTick = var3;
         return false;
      } else {
         var5.lastHitTick = var3;
         var5.recentHits++;
         var5.nextSpeakTick = var3 + (var5.recentHits >= 4 ? 240L : 80L);
         return true;
      }
   }

   public static boolean isPhase8ExclusiveActive(BoryaEntity var0) {
      return var0 == null
         ? false
         : BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmartChestHelper.isActive(var0)
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || BoryaVehicleHelper.isPendingMinecart(var0)
            || CreeperRepairHelper.isRepairing(var0)
            || BoryaPortalAndSleepHelper.isSleepActive(var0)
            || PortalAndDimensionHelper.isEnteringPortal(var0)
            || PortalAndDimensionHelper.isGuidingToPortal(var0)
            || BoryaCoopSocialHelper.isCoopActivityActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaFoodForageHelper.isActive(var0)
            || BoryaSocialPlayHelper.isFetchActive(var0)
            || BoryaBaseFixesHelper.isJukeboxJobActive(var0)
            || BoryaFriendAnimHelper.isActive(var0)
            || BoryaCareOfferHelper.isActive(var0)
            || BoryaFoodForageHelper.isActive(var0);
   }

   public static boolean shouldSkipStuckRecovery(BoryaEntity var0) {
      return var0 == null
         ? true
         : var0.method_5765()
            || var0.погиб()
            || var0.вОбмороке()
            || var0.method_6113()
            || isPhase8ExclusiveActive(var0)
            || BoryaPortalAndSleepHelper.isWaitingWithoutBed(var0)
            || BoryaSocialPlayHelper.isStareActive(var0);
   }

   public static boolean shouldAllowEatWhileFollowing(BoryaEntity var0, Task var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!BoryaCombatHelper.isIncapacitated(var0)
         && !BoryaCookingHelper.isCookingActive(var0)
         && !BoryaPetHelper.isAnyPetSessionActive(var0)
         && !BoryaFriendAnimHelper.isActive(var0)
         && !BoryaPortalAndSleepHelper.isSleepActive(var0)
         && !var0.method_6113()) {
         String var2 = var1.getClass().getSimpleName();
         if (!"Поесть".equals(var2) && !"Поесть".equals(var1.name())) {
            return false;
         }

         if (var0.meters() != null) {
            double var3 = var0.meters().value("сытость");
            boolean var5 = isPhase8ExclusiveActive(var0) || BoryaOrderController.isExclusiveAddonMovementActive(var0);
            if (var5) {
               return var3 <= 4.5 && BoryaCookingHelper.hasReadyFoodInBag(var0);
            }

            if (var3 < 7.0 && BoryaCookingHelper.hasReadyFoodInBag(var0)) {
               return true;
            }

            if (var3 <= 4.5 && !BoryaCookingHelper.pickBestFoodToEat(var0, var3).method_7960()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean shouldAllowFreeRoamNativeTask(BoryaEntity var0, Task var1) {
      if (var0 == null || var1 == null) {
         return false;
      } else {
         return !BoryaCombatHelper.isIncapacitated(var0)
               && !isPhase8ExclusiveActive(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
               && !BoryaFollowHelper.isStayMode(var0)
               && !var0.switched("ходить за мной")
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.hasActivePlayerOrder(var0)
            ? !shouldBlockTaskAtBedtime(var0, var1)
            : false;
      }
   }

   public static boolean isNearProtectedVillager(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_238 var2 = new class_238(
            var1.method_10263() - 3.5,
            var1.method_10264() - 2.5,
            var1.method_10260() - 3.5,
            var1.method_10263() + 4.5,
            var1.method_10264() + 3.5,
            var1.method_10260() + 4.5
         );
         return !var0.method_8390(class_3988.class, var2, var0x -> var0x != null && var0x.method_5805()).isEmpty();
      } else {
         return false;
      }
   }

   public static boolean shouldCancelMoveMineForVillager(Object var0, Move var1) {
      if (var0 instanceof BoryaEntity var2 && var1 != null && var2.method_37908() instanceof class_3218 var3) {
         List var7 = var1.breaks();
         if (var7 != null && !var7.isEmpty()) {
            for (class_2338 var6 : var7) {
               if (isNearProtectedVillager(var3, var6)) {
                  return true;
               }
            }
         } else if (var1.to() != null && isNearProtectedVillager(var3, var1.to())) {
            return true;
         }

         return false;
      } else {
         return false;
      }
   }

   public static void setEatingPropActive(BoryaEntity var0, boolean var1) {
      if (var0 != null) {
         if (var1) {
            EATING_PROP_ACTIVE.add(var0.method_5667());
         } else {
            EATING_PROP_ACTIVE.remove(var0.method_5667());
         }
      }
   }

   public static boolean isEatingPropActive(BoryaEntity var0) {
      return var0 != null && EATING_PROP_ACTIVE.contains(var0.method_5667());
   }

   public static boolean hasCloseActiveCombat(BoryaEntity var0) {
      if (var0 != null && var0.method_5805()) {
         try {
            if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
               return true;
            }
         } catch (Throwable var2) {
         }

         class_1309 var1 = var0.method_5968();
         return var1 != null && var1.method_5805() && !var1.method_31481() && var0.method_5858(var1) <= 196.0 && var0.method_6057(var1);
      } else {
         return false;
      }
   }

   public static void touchNativeEquipCombatTimestamp(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() != null) {
         try {
            Снаряжение var1 = var0.снаряжение();
            if (var1 == null) {
               return;
            }

            Field var2 = NATIVE_EQUIP_FIGHT_TICK_FIELD;
            if (var2 == null && !NATIVE_EQUIP_FIGHT_TICK_SEARCHED) {
               NATIVE_EQUIP_FIGHT_TICK_SEARCHED = true;

               try {
                  var2 = var1.getClass().getDeclaredField("дракаВ");
                  var2.setAccessible(true);
                  NATIVE_EQUIP_FIGHT_TICK_FIELD = var2;
               } catch (Throwable var4) {
               }
            }

            if (var2 != null) {
               var2.setLong(var1, var0.method_37908().method_8510());
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static boolean isHoldingEatingProp(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (EATING_PROP_ACTIVE.contains(var0.method_5667())) {
         class_1799 var1 = var0.method_6047();
         if (!var1.method_7960() && var1.method_57826(class_9334.field_50075)) {
            return true;
         }
      }

      if (var0.method_6115()) {
         class_1799 var3 = var0.method_6047();
         if (!var3.method_7960() && var3.method_57826(class_9334.field_50075)) {
            return true;
         }
      }

      try {
         if (var0.tasks() != null && var0.tasks().current() != null) {
            Task var4 = var0.tasks().current();
            if ("Поесть".equals(var4.getClass().getSimpleName()) || "Поесть".equals(var4.name())) {
               return true;
            }
         }
      } catch (Throwable var2) {
      }

      return false;
   }

   public static boolean shouldFreezeEquipmentHandSwap(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (isHoldingEatingProp(var0)) {
         return true;
      }

      if (!BoryaTaczCompatHelper.isTaczLoaded() || !BoryaTaczCompatHelper.isGun(var0.method_6047()) && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)) {
         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               Task var1 = var0.tasks().current();
               String var2 = var1.name();
               String var3 = var1.getClass().getSimpleName();
               if ("инструмент".equals(var2) || "Инструмент".equals(var3)) {
                  return true;
               }
            }
         } catch (Throwable var4) {
         }

         class_1799 var5 = var0.method_6047();
         if (!var5.method_7960() && scoreMeleeWeapon(var5) > 0.0F && hasCloseActiveCombat(var0)) {
            return true;
         }

         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         boolean var7 = var6 != null && var6.holdingVisualProp || BoryaAfkAnimHelper.isPlayingAfkAnim(var0);
         return var7 ? !hasCloseActiveCombat(var0) : false;
      } else {
         return true;
      }
   }

   public static void restoreSaturationAfterSmeltEat(BoryaEntity var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960() && var0.meters() != null) {
         try {
            Meter var2 = var0.meters().get("сытость");
            if (var2 != null) {
               double var3 = Food.restores(var1);
               if (var3 < 2.5) {
                  var3 = 2.5;
               }

               var2.add(var3);
            }
         } catch (Throwable var5) {
         }
      }
   }

   private static boolean isLocationBoundBreakTask(String var0) {
      return var0 == null
         ? false
         : "Shelter".equals(var0)
            || "BedShelter".equals(var0)
            || "Замурован".equals(var0)
            || "Разобрать".equals(var0)
            || "ПослеСна".equals(var0)
            || "Burrow".equals(var0)
            || "Sleep".equals(var0)
            || "КопаетКамень".equals(var0)
            || "Добывает".equals(var0)
            || "Wood".equals(var0)
            || "Блоки".equals(var0)
            || "Печка".equals(var0)
            || "Pillar".equals(var0)
            || "ДеревянныеВещи".equals(var0)
            || "ЖелезныеВещи".equals(var0)
            || "ЗапасБлоков".equals(var0)
            || "ЗапасДерева".equals(var0);
   }

   public static void onBoryaTeleportedCleanup(BoryaEntity var0, class_3218 var1) {
      if (var0 != null) {
         class_3218 var2 = var1 != null ? var1 : (var0.method_37908() instanceof class_3218 var3 ? var3 : null);
         class_243 var12 = var0.method_33571();

         try {
            List var13 = var0.нораОткрыть();
            if (var13 != null && !var13.isEmpty()) {
               boolean var5 = false;

               for (class_2338 var7 : var13) {
                  if (var7 != null && var12.method_1028(var7.method_10263() + 0.5, var7.method_10264() + 0.5, var7.method_10260() + 0.5) > 72.25) {
                     var5 = true;
                     break;
                  }
               }

               if (var5) {
                  if (var2 != null) {
                     for (class_2338 var18 : var13) {
                        if (var18 != null) {
                           var2.method_8517(var0.method_5628(), var18, -1);
                        }
                     }
                  }

                  var0.нораОткрыть(List.of());
                  var0.нораВход(List.of());
                  var0.нораСтоя(false);
               }
            }
         } catch (Throwable var11) {
         }

         try {
            class_2338 var14 = var0.замуровал();
            if (var14 != null && var12.method_1028(var14.method_10263() + 0.5, var14.method_10264() + 0.5, var14.method_10260() + 0.5) > 144.0) {
               if (var2 != null) {
                  var2.method_8517(var0.method_5628(), var14, -1);
               }

               var0.замуровал(null, null);
            }
         } catch (Throwable var10) {
         }

         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               String var15 = var0.tasks().current().getClass().getSimpleName();
               if (isLocationBoundBreakTask(var15)) {
                  stopActiveTasksSafely(var0);
               }
            }
         } catch (Throwable var9) {
         }

         try {
            AddonBoryaState.Data var16 = AddonBoryaState.of(var0);
            if (var16 != null) {
               if (var16.activeMineAimPos != null && var2 != null) {
                  var2.method_8517(var0.method_5628(), var16.activeMineAimPos, -1);
               }

               var16.activeMineAimPos = null;
               var16.activeMineAimState = null;
               var16.activeMineAimUntilTick = 0L;
               var16.pendingBreakPos = null;
               var16.pendingBreakState = null;
               var16.pendingBreakUntilTick = 0L;
            }
         } catch (Throwable var8) {
         }

         BoryaCaveEscapeHelper.clearClimbGoal(var0);
      }
   }

   public static void abortStaleRemoteBreakTask(BoryaEntity var0, class_2338 var1) {
      if (var0 != null) {
         class_3218 var2 = var0.method_37908() instanceof class_3218 var3 ? var3 : null;
         if (var2 != null && var1 != null) {
            try {
               var2.method_8517(var0.method_5628(), var1, -1);
            } catch (Throwable var10) {
            }
         }

         try {
            List var13 = var0.нораОткрыть();
            if (var13 != null && !var13.isEmpty()) {
               class_243 var17 = var0.method_33571();
               boolean var5 = false;

               for (class_2338 var7 : var13) {
                  if (var7 != null
                     && (var7.equals(var1) || var17.method_1028(var7.method_10263() + 0.5, var7.method_10264() + 0.5, var7.method_10260() + 0.5) > 72.25)) {
                     var5 = true;
                     break;
                  }
               }

               if (var5) {
                  if (var2 != null) {
                     for (class_2338 var20 : var13) {
                        if (var20 != null) {
                           var2.method_8517(var0.method_5628(), var20, -1);
                        }
                     }
                  }

                  var0.нораОткрыть(List.of());
                  var0.нораВход(List.of());
                  var0.нораСтоя(false);
               }
            }
         } catch (Throwable var12) {
         }

         try {
            if (var1 != null && var0.постройка() != null) {
               Постройка var14 = var0.постройка();
               Method var18 = var14.getClass().getDeclaredMethod("забыть", class_2338.class);
               var18.setAccessible(true);
               var18.invoke(var14, var1);
            }
         } catch (Throwable var9) {
         }

         try {
            class_2338 var15 = var0.замуровал();
            if (var15 != null
               && (
                  var15.equals(var1)
                     || var0.method_33571().method_1028(var15.method_10263() + 0.5, var15.method_10264() + 0.5, var15.method_10260() + 0.5) > 72.25
               )) {
               var0.замуровал(null, null);
            }
         } catch (Throwable var11) {
         }

         try {
            if (var0.tasks() != null && var0.tasks().current() != null) {
               String var16 = var0.tasks().current().getClass().getSimpleName();
               if (isLocationBoundBreakTask(var16)) {
                  stopActiveTasksSafely(var0);
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   public static void checkTeleportAndRemoteBreakGuard(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805()) {
         UUID var2 = var0.method_5667();
         double var3 = var0.method_23317();
         double var5 = var0.method_23318();
         double var7 = var0.method_23321();
         double var9 = var1.method_27983().method_29177().hashCode();
         double[] var11 = LAST_TELEPORT_CHECK_POS.get(var2);
         if (var11 == null) {
            LAST_TELEPORT_CHECK_POS.put(var2, new double[]{var3, var5, var7, var9});
         } else {
            double var12 = var3 - var11[0];
            double var14 = var5 - var11[1];
            double var16 = var7 - var11[2];
            double var18 = var12 * var12 + var14 * var14 + var16 * var16;
            boolean var20 = var11[3] != var9;
            var11[0] = var3;
            var11[1] = var5;
            var11[2] = var7;
            var11[3] = var9;
            if (var20 || var18 >= 144.0) {
               onBoryaTeleportedCleanup(var0, var1);
            }
         }

         try {
            List var23 = var0.нораОткрыть();
            if (var23 != null && !var23.isEmpty()) {
               class_2338 var13 = (class_2338)var23.get(0);
               if (var13 != null && var0.method_33571().method_1028(var13.method_10263() + 0.5, var13.method_10264() + 0.5, var13.method_10260() + 0.5) > 72.25
                  )
                {
                  abortStaleRemoteBreakTask(var0, var13);
               }
            }
         } catch (Throwable var21) {
         }

         try {
            AddonBoryaState.Data var24 = AddonBoryaState.of(var0);
            if (var24 != null && var24.activeMineAimPos != null) {
               class_2338 var25 = var24.activeMineAimPos;
               boolean var27 = var0.method_33571().method_1028(var25.method_10263() + 0.5, var25.method_10264() + 0.5, var25.method_10260() + 0.5) > 72.25;
               boolean var15 = isForbiddenHardBlockForAutoDig(var1, var0, var25);
               if (var27 || var15) {
                  var1.method_8517(var0.method_5628(), var25, -1);
                  var24.activeMineAimPos = null;
                  var24.activeMineAimState = null;
                  var24.activeMineAimUntilTick = 0L;
                  if (var15) {
                     var0.stop();
                  }

                  abortStaleRemoteBreakTask(var0, var25);
               }
            }

            class_2338 var26 = var0.method_24515();
            if ((var1.method_8320(var26).method_27852(class_2246.field_10316) || var1.method_8320(var26.method_10084()).method_27852(class_2246.field_10316))
               && var0.tasks() != null
               && var0.tasks().current() != null) {
               String var28 = var0.tasks().current().getClass().getSimpleName();
               if ("Burrow".equals(var28) || "Замурован".equals(var28) || "Shelter".equals(var28) || "BedShelter".equals(var28)) {
                  stopActiveTasksSafely(var0);
                  var0.stop();
               }
            }
         } catch (Throwable var22) {
         }
      }
   }

   public static boolean isForbiddenHardBlockForAutoDig(class_1937 var0, BoryaEntity var1, class_2338 var2) {
      if (var0 != null && var2 != null) {
         class_2680 var3 = var0.method_8320(var2);
         if (var3 != null && !var3.method_26215()) {
            class_2248 var4 = var3.method_26204();
            if (var4 != class_2246.field_10316
               && var4 != class_2246.field_10027
               && var4 != class_2246.field_10398
               && var4 != class_2246.field_9987
               && var4 != class_2246.field_10499
               && var4 != class_2246.field_38420
               && var4 != class_2246.field_22423) {
               float var5 = var3.method_26214(var0, var2);
               if (var5 < 0.0F) {
                  return true;
               }

               if (var4 != class_2246.field_10540 && !(var5 >= 40.0F)) {
                  return false;
               }

               for (class_2350 var9 : class_2350.values()) {
                  if (var0.method_8320(var2.method_10093(var9)).method_27852(class_2246.field_10316)) {
                     return true;
                  }
               }

               AddonBoryaState.Data var11 = var1 != null ? AddonBoryaState.of(var1) : null;
               String var12 = var11 != null && var11.statusText != null ? var11.statusText.toLowerCase(Locale.ROOT) : "";
               boolean var13 = var11 != null && (var11.statusIcon == class_1802.field_8281 || var12.contains("обсидиан") || var12.contains("указанный блок"));
               if (!var13) {
                  return true;
               }

               class_1799 var14 = var1.method_6047();
               boolean var10 = var14.method_31574(class_1802.field_8377) || var14.method_31574(class_1802.field_22024);
               return !var10;
            } else {
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void stopActiveTasksSafely(BoryaEntity var0) {
      if (var0 != null && var0.tasks() != null) {
         try {
            if (var0.tasks().current() != null) {
               var0.tasks().прервать(var0, "cancel");
            }
         } catch (Throwable var2) {
         }
      }
   }

   public static void cancelAllPhase8Tasks(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.cancelCooking(var0);
         BoryaSmartChestHelper.cancel(var0);
         BoryaPetHelper.cancelForBorya(var0);
         BoryaCareOfferHelper.cancel(var0);
         BoryaVehicleHelper.cancelPendingCart(var0);
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         BoryaAfkAnimHelper.cancel(var0);
         BoryaFriendAnimHelper.cancel(var0);
         CreeperRepairHelper.cancelRepair(var0);
         BoryaCoopSocialHelper.cancelForBorya(var0);
         PiglinBarterHelper.stopBarter(var0);
         CoopHuntHelper.cancelHunt(var0);
         BoryaBaseFixesHelper.cancel(var0);
         BoryaGuardianHelper.cancel(var0);
         BoryaSocialPlayHelper.cancel(var0);
         BoryaCampHelper.cancel(var0);
         BoryaFoodForageHelper.cancel(var0);
         cancelAnimatedEat(var0);

         try {
            BoryaSmeltHelper.cancelSmelt(var0);
            BoryaSmeltHelper.cancelFoodDelivery(var0);
            BoryaXpShareHelper.cancelXpDelivery(var0);
            BoryaPingHelper.cancelPingOrder(var0);
            BoryaSmartBrain.cancelPendingBoat(var0);
            GhastAndCommandFixes.clearComeHereSpot(var0);
            BoryaFollowHelper.cancelComeHereHold(var0);
            BoryaCaveEscapeHelper.clearClimbGoal(var0);
            PortalAndDimensionHelper.cancelActiveOrders(var0);
         } catch (Throwable var2) {
         }

         BUNKER_HOLD_SINCE.remove(var0.method_5667());
         BRAIN_WATCHDOG.remove(var0.method_5667());
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if (var1 != null && (var1.holdingVisualProp || AddonBoryaState.hasAnyOrder(var0))) {
            var1.holdingVisualProp = false;
            var1.activeMineAimPos = null;
            var1.activeMineAimState = null;
            stopActiveTasksSafely(var0);
         }
      }
   }

   public static boolean isNativeEatTaskActive(BoryaEntity var0) {
      return var0 != null && var0.tasks() != null && var0.tasks().current() != null
         ? "Поесть".equals(var0.tasks().current().getClass().getSimpleName())
         : false;
   }

   public static boolean isAnimatedEating(BoryaEntity var0) {
      return var0 != null && ACTIVE_ANIM_EAT.containsKey(var0.method_5667());
   }

   public static void cancelAnimatedEat(BoryaEntity var0) {
      if (var0 != null) {
         CoreBugFixHooks.AnimatedEatSession var1 = ACTIVE_ANIM_EAT.remove(var0.method_5667());
         if (var1 != null) {
            try {
               var0.method_6021();
            } catch (Throwable var4) {
            }

            setEatingPropActive(var0, false);
            if (!var1.fromMainHand) {
               try {
                  var0.method_6122(class_1268.field_5808, var1.savedMainHand != null ? var1.savedMainHand : class_1799.field_8037);
                  var0.method_5946(class_1304.field_6173, 2.0F);
               } catch (Throwable var3) {
               }
            }
         }
      }
   }

   public static boolean startAnimatedEat(BoryaEntity var0, class_3218 var1, int var2, boolean var3, String var4, class_243 var5) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         UUID var6 = var0.method_5667();
         if (!ACTIVE_ANIM_EAT.containsKey(var6) && !isHoldingEatingProp(var0)) {
            class_1799 var7;
            if (var3) {
               var7 = var0.method_6047();
            } else {
               class_1263 var8 = var0.bag();
               if (var8 == null || var2 < 0 || var2 >= var8.method_5439()) {
                  return false;
               }

               var7 = var8.method_5438(var2);
            }

            if (var7 != null && !var7.method_7960() && var7.method_57826(class_9334.field_50075)) {
               CoreBugFixHooks.AnimatedEatSession var13 = new CoreBugFixHooks.AnimatedEatSession();
               var13.bagSlot = var2;
               var13.fromMainHand = var3;
               var13.propFood = var7.method_46651(1);
               var13.speakAfter = var4;
               var13.lookAt = var5;
               int var9 = 32;

               try {
                  class_4174 var10 = (class_4174)var7.method_57824(class_9334.field_50075);
                  if (var10 != null) {
                     var9 = Math.max(16, Math.round(var10.comp_2494() * 20.0F));
                  }
               } catch (Throwable var12) {
               }

               var13.totalChewTicks = var9;
               if (!var3) {
                  class_1799 var14 = var0.method_6047();
                  var13.savedMainHand = var14 != null && !var14.method_7960() ? var14.method_7972() : class_1799.field_8037;
                  var0.method_6122(class_1268.field_5808, var13.propFood.method_7972());
                  var0.method_5946(class_1304.field_6173, 0.0F);
               }

               setEatingPropActive(var0, true);
               ACTIVE_ANIM_EAT.put(var6, var13);

               try {
                  var0.method_6019(class_1268.field_5808);
               } catch (Throwable var11) {
               }

               return true;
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

   public static void tickAnimatedEat(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         UUID var2 = var0.method_5667();
         CoreBugFixHooks.AnimatedEatSession var3 = ACTIVE_ANIM_EAT.get(var2);
         if (var3 != null) {
            if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
               var3.ticksChewed++;
               if (var3.ticksChewed < var3.totalChewTicks) {
                  if (!var0.method_6115()) {
                     try {
                        if (!var3.fromMainHand) {
                           var0.method_6122(class_1268.field_5808, var3.propFood.method_7972());
                        }

                        var0.method_6019(class_1268.field_5808);
                     } catch (Throwable var14) {
                     }
                  }

                  if (var3.ticksChewed % 4 == 0) {
                     float var18 = 0.92F + var1.method_8409().method_43057() * 0.2F;
                     var1.method_43128(
                        null, var0.method_23317(), var0.method_23318(), var0.method_23321(), class_3417.field_20614, class_3419.field_15254, 0.65F, var18
                     );
                     var1.method_14199(
                        new class_2392(class_2398.field_11218, var3.propFood),
                        var0.method_23317(),
                        var0.method_23320() - 0.15,
                        var0.method_23321(),
                        4,
                        0.16,
                        0.1,
                        0.16,
                        0.05
                     );
                  }
               } else {
                  ACTIVE_ANIM_EAT.remove(var2);
                  LAST_ANIM_EAT_FINISH_TICK.put(var2, var1.method_8510());

                  try {
                     var0.method_6021();
                  } catch (Throwable var17) {
                  }

                  setEatingPropActive(var0, false);
                  if (!var3.fromMainHand) {
                     try {
                        var0.method_6122(class_1268.field_5808, var3.savedMainHand != null ? var3.savedMainHand : class_1799.field_8037);
                        var0.method_5946(class_1304.field_6173, 2.0F);
                     } catch (Throwable var16) {
                     }
                  }

                  class_1799 var4 = class_1799.field_8037;
                  int var5 = -1;
                  if (var3.fromMainHand) {
                     class_1799 var6 = var0.method_6047();
                     if (!var6.method_7960() && var6.method_31574(var3.propFood.method_7909())) {
                        var4 = var6;
                     }
                  } else {
                     class_1263 var19 = var0.bag();
                     if (var19 != null) {
                        if (var3.bagSlot >= 0 && var3.bagSlot < var19.method_5439()) {
                           class_1799 var7 = var19.method_5438(var3.bagSlot);
                           if (!var7.method_7960() && var7.method_31574(var3.propFood.method_7909())) {
                              var4 = var7;
                              var5 = var3.bagSlot;
                           }
                        }

                        if (var4.method_7960()) {
                           for (int var21 = 0; var21 < var19.method_5439(); var21++) {
                              class_1799 var8 = var19.method_5438(var21);
                              if (!var8.method_7960() && var8.method_31574(var3.propFood.method_7909())) {
                                 var4 = var8;
                                 var5 = var21;
                                 break;
                              }
                           }
                        }
                     }
                  }

                  if (!var4.method_7960()) {
                     class_4174 var20 = (class_4174)var4.method_57824(class_9334.field_50075);
                     int var22 = var20 != null ? Math.max(2, var20.comp_2491()) : 4;
                     double var23 = Food.restores(var4);
                     if (var23 <= 0.0) {
                        var23 = Math.min(6.0, var22 * 0.5);
                     }

                     if (var4.method_31574(class_1802.field_8766)) {
                        class_9298 var10 = (class_9298)var4.method_57824(class_9334.field_49652);
                        if (var10 != null) {
                           for (class_8751 var12 : var10.comp_2416()) {
                              class_1293 var13 = var12.method_53247();
                              if (var13.method_55654(class_1294.field_5922)) {
                                 var23 = Math.max(var23, 4.5);
                              }

                              var0.method_6092(var13);
                           }
                        }
                     } else if (var4.method_31574(class_1802.field_8367)) {
                        var23 = Math.max(var23, 6.0);
                        var0.method_6092(new class_1293(class_1294.field_5924, 400, 1));
                        var0.method_6092(new class_1293(class_1294.field_5907, 6000, 0));
                        var0.method_6092(new class_1293(class_1294.field_5918, 6000, 0));
                        var0.method_6092(new class_1293(class_1294.field_5898, 2400, 3));
                     } else if (var4.method_31574(class_1802.field_8463)) {
                        var23 = Math.max(var23, 4.0);
                        var0.method_6092(new class_1293(class_1294.field_5924, 100, 1));
                        var0.method_6092(new class_1293(class_1294.field_5898, 2400, 0));
                     } else if (var4.method_31574(class_1802.field_17534)) {
                        var23 = Math.max(var23, 6.0);
                        var22 = Math.max(var22, 8);
                     }

                     class_1799 var24 = var20 != null
                        ? var20.comp_2794().<class_1799>map(class_1799::method_7972).orElse(class_1799.field_8037)
                        : class_1799.field_8037;
                     if (var24.method_7960() && var4.method_31574(class_1802.field_8766)) {
                        var24 = new class_1799(class_1802.field_8428);
                     }

                     var4.method_7934(1);
                     if (var3.fromMainHand) {
                        if (var4.method_7960()) {
                           var0.method_6122(class_1268.field_5808, var24);
                        } else if (!var24.method_7960()) {
                           AddonBoryaState.stowOrDrop(var0, var24);
                        }
                     } else if (var0.bag() != null && var5 >= 0) {
                        if (var4.method_7960()) {
                           var0.bag().method_5447(var5, var24);
                        } else if (!var24.method_7960()) {
                           AddonBoryaState.stowOrDrop(var0, var24);
                        }

                        var0.bag().method_5431();
                     }

                     if (var0.meters() != null) {
                        Meter var25 = var0.meters().get("сытость");
                        if (var25 != null) {
                           var25.add(var23);
                        }
                     }

                     try {
                        var0.усталость().поел(var0);
                     } catch (Throwable var15) {
                     }

                     if (var0.method_6032() < var0.method_6063() && var0.field_6235 <= 0) {
                        var0.method_6025(Math.max(1.5F, var22 * 0.5F));
                     }

                     var1.method_43128(
                        null, var0.method_23317(), var0.method_23318(), var0.method_23321(), class_3417.field_19149, class_3419.field_15254, 0.45F, 1.0F
                     );
                     var1.method_14199(
                        new class_2392(class_2398.field_11218, var3.propFood),
                        var0.method_23317(),
                        var0.method_23320() - 0.15,
                        var0.method_23321(),
                        8,
                        0.18,
                        0.12,
                        0.18,
                        0.06
                     );
                     if (var3.speakAfter != null && !var3.speakAfter.isBlank()) {
                        AddonSpeech.speakExact(var0, var3.speakAfter, "радость", 4, "CELEBRATE_HOP", var3.lookAt);
                     }
                  }
               }
            } else {
               cancelAnimatedEat(var0);
            }
         }
      }
   }

   private static void tickHungryAutoEatFailsafe(BoryaEntity var0, class_3218 var1, long var2) {
      UUID var4 = var0.method_5667();
      if (var0.method_5805()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.method_6113()
         && var0.meters() != null
         && !BoryaCookingHelper.isCookingActive(var0)
         && !isNativeEatTaskActive(var0)
         && !isAnimatedEating(var0)
         && !isHoldingEatingProp(var0)) {
         long var5 = LAST_ANIM_EAT_FINISH_TICK.getOrDefault(var4, -9999L);
         if (var2 - var5 >= 50L) {
            double var7 = var0.meters().value("сытость");
            boolean var9 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
            double var10 = var9 ? 6.5 : 5.5;
            if (var7 >= var10) {
               HUNGRY_WITH_FOOD_SINCE.remove(var4);
            } else {
               boolean var12 = false;
               int var13 = -1;
               class_1799 var14 = class_1799.field_8037;
               if (BoryaCookingHelper.hasReadyFoodInBag(var0)) {
                  var14 = BoryaCookingHelper.pickBestFoodToEat(var0, var7);
               }

               if (var14.method_7960()) {
                  class_1799 var15 = var0.method_6047();
                  if (!var15.method_7960() && !EATING_PROP_ACTIVE.contains(var4) && BoryaCookingHelper.isReadyToEatFood(var15)) {
                     var14 = var15;
                     var12 = true;
                  }
               }

               if (var14.method_7960() && var7 <= 3.5 && !BoryaCookingHelper.canCookNearbyOrField(var0, var1)) {
                  var14 = BoryaCookingHelper.pickBestFoodToEat(var0, var7);
               }

               if (var14.method_7960()) {
                  HUNGRY_WITH_FOOD_SINCE.remove(var4);
               } else {
                  if (!var12 && var0.bag() != null) {
                     for (int var17 = 0; var17 < var0.bag().method_5439(); var17++) {
                        if (var0.bag().method_5438(var17) == var14) {
                           var13 = var17;
                           break;
                        }
                     }

                     if (var13 < 0) {
                        for (int var18 = 0; var18 < var0.bag().method_5439(); var18++) {
                           class_1799 var16 = var0.bag().method_5438(var18);
                           if (!var16.method_7960() && var16.method_31574(var14.method_7909())) {
                              var13 = var18;
                              break;
                           }
                        }
                     }

                     if (var13 < 0) {
                        return;
                     }
                  }

                  Long var19 = HUNGRY_WITH_FOOD_SINCE.putIfAbsent(var4, var2);
                  if (var19 != null && var2 - var19 >= 120L) {
                     Long var20 = LAST_FAILSAFE_BITE_TICK.get(var4);
                     if (var20 == null || var2 - var20 >= 70L) {
                        LAST_FAILSAFE_BITE_TICK.put(var4, var2);
                        startAnimatedEat(var0, var1, var13, var12, null, null);
                     }
                  }
               }
            }
         }
      } else {
         HUNGRY_WITH_FOOD_SINCE.remove(var4);
      }
   }

   public static void tickBrainWatchdog(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.method_8510();
         BoryaPetHelper.pruneStaleSessions(var1, var2);
         BoryaFriendAnimHelper.pruneStaleSessions(var1, var2);
         tickHungryAutoEatFailsafe(var0, var1, var2);
         if (var2 >= nextLegacyTorchCheckTick) {
            nextLegacyTorchCheckTick = var2 + 40L;
            grantLegacyMaxMineTorchPointIfNeeded();
         }

         class_1309 var4 = var0.method_5968();
         if (var4 != null
            && (
               !canBoryaFight()
                  || !var4.method_5805()
                  || var4.method_31481()
                  || var4.method_37908() != var1
                  || var0.method_5858(var4) > 2304.0
                  || isPeacefulNeutralMob(var4)
            )) {
            var0.method_5980(null);
         }

         stowUnauthorizedHeldToolIfIdle(var0);
         UUID var5 = var0.method_5667();
         boolean var6 = BoryaOrderController.isExclusiveAddonMovementActive(var0);
         boolean var7 = AddonBoryaState.hasAnyOrder(var0);
         boolean var8 = var0.tasks() != null && var0.tasks().current() instanceof Wood;
         boolean var9 = var0.method_6113()
            || var0.method_5765()
            || var0.field_6252
            || BoryaPetHelper.isAnyPetSessionActive(var0)
            || BoryaFriendAnimHelper.isActive(var0)
            || BoryaCampHelper.isResting(var0)
            || BoryaCookingHelper.isCookingActive(var0)
            || BoryaSmeltHelper.isSmeltingActive(var0)
            || BoryaPortalAndSleepHelper.isSleepingSessionSleeping(var0);
         if ((var6 || var7 || var8) && !var9) {
            CoreBugFixHooks.BrainWatch var10 = BRAIN_WATCHDOG.computeIfAbsent(var5, var3 -> {
               CoreBugFixHooks.BrainWatch var4x = new CoreBugFixHooks.BrainWatch();
               var4x.lastX = var0.method_23317();
               var4x.lastY = var0.method_23318();
               var4x.lastZ = var0.method_23321();
               var4x.stalledSinceTick = var2;
               return var4x;
            });
            double var11 = var0.method_23317() - var10.lastX;
            double var13 = var0.method_23318() - var10.lastY;
            double var15 = var0.method_23321() - var10.lastZ;
            if (var11 * var11 + var13 * var13 + var15 * var15 >= 0.25) {
               var10.lastX = var0.method_23317();
               var10.lastY = var0.method_23318();
               var10.lastZ = var0.method_23321();
               var10.stalledSinceTick = var2;
            } else {
               long var17 = var6 || !var7 && !var8 ? 700L : 500L;
               if (var2 - var10.stalledSinceTick >= var17) {
                  cancelAllPhase8Tasks(var0);
                  AddonBoryaState.stopOrder(var0);
                  stopActiveTasksSafely(var0);
                  BRAIN_WATCHDOG.remove(var5);

                  try {
                     var0.stop();
                     var0.method_5942().method_6340();
                  } catch (Throwable var20) {
                  }
               }
            }
         } else {
            BRAIN_WATCHDOG.remove(var5);
         }
      }
   }

   public static void cancelCookAndChest(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.cancelCooking(var0);
         BoryaSmartChestHelper.cancel(var0);
      }
   }

   public static boolean shouldSmeltYieldToPhase8(BoryaEntity var0, class_3218 var1) {
      if (var0 == null || var1 == null) {
         return true;
      } else {
         return isPhase8ExclusiveActive(var0) ? true : BoryaCookingHelper.hasRawFoodInBag(var0) && BoryaCookingHelper.canCookNearbyOrField(var0, var1);
      }
   }

   public static void onLegacyFollowStarted(BoryaEntity var0) {
      if (var0 != null) {
         cancelAllPhase8Tasks(var0);
         BoryaFollowHelper.onFollowStarted(var0);
      }
   }

   public static void safeRestoreFollowFlip(BoryaEntity var0, String var1, boolean var2) {
      if (var0 != null && var1 != null) {
         if (!var2 || !"ходить за мной".equals(var1) || !BoryaSmartBrain.isExplicitStayMode(var0) && !BoryaFollowHelper.isStayMode(var0)) {
            var0.flip(var1, var2);
         }
      }
   }

   public static boolean shouldSkipDuplicateMobDamageHook(class_1309 var0) {
      if (var0 == null) {
         return true;
      }

      if (var0.method_5805() && var0.method_6032() > 0.01F) {
         return false;
      }

      long var1 = var0.method_37908() != null ? var0.method_37908().method_8510() : 0L;
      if (REWARDED_KILL_MOBS.size() > 256) {
         Iterator var3 = REWARDED_KILL_MOBS.entrySet().iterator();

         while (var3.hasNext()) {
            if (var1 - (Long)((Entry)var3.next()).getValue() > 200L) {
               var3.remove();
            }
         }
      }

      Long var13 = REWARDED_KILL_MOBS.putIfAbsent(var0.method_5667(), var1);
      boolean var4 = var13 != null && var1 - var13 < 100L;
      if (!var4 && var0 instanceof class_1569 && var0.method_37908() instanceof class_3218 var5) {
         class_1309 var14 = var0.method_6065();
         boolean var7 = var14 instanceof BoryaEntity || var14 instanceof class_3222;
         if (var7) {
            BoryaEntity var8 = null;
            Iterator var9 = var5.method_8390(
                  BoryaEntity.class,
                  var0.method_5829().method_1009(16.0, 5.0, 16.0),
                  var1x -> var1x != null
                     && var1x.method_5805()
                     && !var1x.погиб()
                     && !var1x.вОбмороке()
                     && Math.abs(var1x.method_23318() - var0.method_23318()) <= 5.0
               )
               .iterator();
            if (var9.hasNext()) {
               BoryaEntity var10 = (BoryaEntity)var9.next();
               var8 = var10;
            }

            if (var8 != null) {
               class_3222 var15 = null;
               if (var14 instanceof class_3222 var16 && var16.method_5858(var0) <= 324.0 && Math.abs(var16.method_23318() - var0.method_23318()) <= 6.0) {
                  var15 = var16;
               } else if (var5.method_18460(var0, 18.0) instanceof class_3222 var11 && Math.abs(var11.method_23318() - var0.method_23318()) <= 6.0) {
                  var15 = var11;
               }

               if (var15 != null) {
                  BoryaDiaryData.onMobVictory(var5, var15);
               }
            }
         }
      }

      return var4;
   }

   public static boolean isNonQuestionWoodId(String var0) {
      return "дрова_хватит".equals(var0) || "дрова_не_надо".equals(var0);
   }

   public static void injectMissingAskSubfolders(List<WheelShow.Ответ> var0, List<?> var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         List var2 = null;

         try {
            Method var3 = null;
            Method var4 = null;

            for (Object var6 : var1) {
               if (var6 != null) {
                  if (var3 == null) {
                     var3 = var6.getClass().getMethod("title");
                     var4 = var6.getClass().getMethod("items");
                  }

                  String var7 = String.valueOf(var3.invoke(var6));
                  if (var7.contains("Добыча") || var7.contains("база")) {
                     var2 = (List)var4.invoke(var6);
                     break;
                  }
               }
            }

            if (var2 == null && var1.size() >= 2 && var4 != null) {
               var2 = (List)var4.invoke(var1.get(1));
            }

            if (var2 == null && var4 != null) {
               var2 = (List)var4.invoke(var1.get(0));
            }
         } catch (Throwable var13) {
            return;
         }

         if (var2 != null) {
            for (WheelShow.Ответ var16 : var0) {
               if (var16 != null && var16.папка() != null) {
                  String var18 = var16.папка();
                  if (var18.startsWith("Попросить…/") && var18.length() > "Попросить…/".length()) {
                     String var20 = var18.substring("Попросить…/".length());
                     int var23 = var20.indexOf(47);
                     if (var23 > 0) {
                        var20 = var20.substring(0, var23);
                     }

                     String var8 = "папка:Попросить…/" + var20;
                     boolean var9 = false;

                     for (WheelShow.Ответ var11 : var2) {
                        if (var11 != null && var8.equals(var11.id())) {
                           var9 = true;
                           break;
                        }
                     }

                     if (!var9) {
                        var2.add(0, new WheelShow.Ответ(var8, var20, true, "", ""));
                     }
                  }
               }
            }

            try {
               Method var15 = var1.get(0).getClass().getMethod("title");
               Method var17 = var1.get(0).getClass().getMethod("items");
               List var19 = null;

               for (Object var24 : var1) {
                  if (var24 != null) {
                     String var27 = String.valueOf(var15.invoke(var24));
                     if (var27.contains("Основное")) {
                        var19 = (List)var17.invoke(var24);
                        break;
                     }
                  }
               }

               if (var19 == null) {
                  var19 = (List)var17.invoke(var1.get(0));
               }

               if (var19 != null) {
                  WheelShow.Ответ var22 = null;

                  for (WheelShow.Ответ var28 : var0) {
                     if (var28 != null && "addon_stop_all".equals(var28.id())) {
                        var22 = new WheelShow.Ответ(var28.id(), var28.текст(), var28.можно(), var28.почему() != null ? var28.почему() : "", "");
                        break;
                     }
                  }

                  if (var22 != null) {
                     for (Object var29 : var1) {
                        if (var29 != null) {
                           List var30 = (List)var17.invoke(var29);
                           if (var30 != null) {
                              var30.removeIf(
                                 var0x -> var0x != null
                                    && ("addon_stop_all".equals(var0x.id()) || "дрова_хватит".equals(var0x.id()) || "addon_stop_farm".equals(var0x.id()))
                              );
                           }
                        }
                     }

                     var19.add(0, var22);
                  }
               }
            } catch (Throwable var12) {
            }
         }
      }
   }

   public static boolean rejectImpossiblePingAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, class_2338 var4) {
      if (var0 != null && var1 != null && var3 != null) {
         if ("mine_block".equals(var3) && var4 != null) {
            class_2680 var5 = var1.method_8320(var4);
            if (TargetedMineLogic.isAnyOre(var5) && !canBoryaMineOre()) {
               String var9 = !OpenSkills.шахта()
                  ? "Я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                  : "Я ещё не научился работать киркой — сходим в шахту, покажи мне руды!";
               AddonSpeech.speakExact(var0, var9, "вопрос", 6, null, var2 != null ? var2.method_33571() : class_243.method_24953(var4));
               return true;
            }

            if (var5.method_29291() && !hasCorrectToolForBlock(var0, var5)) {
               boolean var6 = hasLockedToolForBlock(var0, var5);
               String var7 = var6
                  ? "Я ещё не умею пользоваться такой киркой или инструментом — прокачай навык в дереве (K)!"
                  : "Моя кирка слишком слабая для этого блока, нужна кирка получше!";
               AddonSpeech.speakExact(var0, var7, "вопрос", 6, null, var2 != null ? var2.method_33571() : class_243.method_24953(var4));
               return true;
            }
         }

         if ("toggle_block".equals(var3) && var4 != null && var1.method_8477(var4)) {
            class_2680 var8 = var1.method_8320(var4);
            if (var8.method_27852(class_2246.field_10453)) {
               AddonSpeech.speakExact(
                  var0,
                  "Этот люк железный, лапкой не открыть, нужен редстоун!",
                  "вопрос",
                  6,
                  null,
                  var2 != null ? var2.method_33571() : class_243.method_24953(var4)
               );
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasCorrectToolForBlock(BoryaEntity var0, class_2680 var1) {
      class_1799 var2 = var0.method_6047();
      if (!var2.method_7960() && canBoryaUseToolOrWeapon(var2) && var2.method_7951(var1)) {
         return true;
      }

      if (var0.bag() != null) {
         for (int var3 = 0; var3 < var0.bag().method_5439(); var3++) {
            class_1799 var4 = var0.bag().method_5438(var3);
            if (!var4.method_7960() && canBoryaUseToolOrWeapon(var4) && var4.method_7951(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasLockedToolForBlock(BoryaEntity var0, class_2680 var1) {
      class_1799 var2 = var0.method_6047();
      if (!var2.method_7960() && !canBoryaUseToolOrWeapon(var2) && var2.method_7951(var1)) {
         return true;
      }

      if (var0.bag() != null) {
         for (int var3 = 0; var3 < var0.bag().method_5439(); var3++) {
            class_1799 var4 = var0.bag().method_5438(var3);
            if (!var4.method_7960() && !canBoryaUseToolOrWeapon(var4) && var4.method_7951(var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static class_1799 findBestToolStack(BoryaEntity var0, class_2680 var1) {
      class_1799 var2 = var0.method_6047();
      if (var2.method_7960() || !canBoryaUseToolOrWeapon(var2) || var1.method_29291() && !var2.method_7951(var1)) {
         if (var0.bag() != null) {
            for (int var3 = 0; var3 < var0.bag().method_5439(); var3++) {
               class_1799 var4 = var0.bag().method_5438(var3);
               if (!var4.method_7960() && canBoryaUseToolOrWeapon(var4) && var4.method_7951(var1)) {
                  return var4;
               }
            }
         }

         return canBoryaUseToolOrWeapon(var2) ? var2 : class_1799.field_8037;
      } else {
         return var2;
      }
   }

   public static boolean breakPingBlockWithRealTool(class_3218 var0, class_2338 var1, boolean var2, class_1297 var3) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (var3 instanceof BoryaEntity var4) {
         class_2680 var5 = var0.method_8320(var1);
         if (var5.method_26215()) {
            return false;
         }

         class_2586 var6 = var0.method_8321(var1);
         class_1799 var7 = findBestToolStack(var4, var5);
         var0.method_8517(var4.method_5628(), var1, -1);
         boolean var8 = var2 && (!var5.method_29291() || !var7.method_7960() && var7.method_7951(var5));
         if (var8) {
            class_2248.method_9511(var5, var0, var1, var6, var4, var7.method_7972());
         }

         boolean var9 = var0.method_8651(var1, false, var4);
         if (var9) {
            if (!var7.method_7960() && var7.method_7963()) {
               if (var7 == var4.method_6047()) {
                  var7.method_7970(1, var4, class_1304.field_6173);
               } else {
                  var7.method_7970(1, var4, class_1304.field_6173);
                  if (var4.bag() != null) {
                     var4.bag().method_5431();
                  }
               }
            }

            try {
               BoryaXpShareHelper.onBoryaMinedBlock(var4, var0, var1, var5);
            } catch (Throwable var11) {
            }
         }

         return var9;
      } else {
         return var0.method_8651(var1, var2, var3);
      }
   }

   public static void onPingOrderCancelling(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var1) {
         try {
            if (!pingReflectInit) {
               pingReflectInit = true;
               pingActiveOrdersField = BoryaPingHelper.class.getDeclaredField("ACTIVE_ORDERS");
               pingActiveOrdersField.setAccessible(true);
               Class var8 = Class.forName("com.boryaaddon.ai.BoryaPingHelper$PingOrder");
               pingOrderBlockPosField = var8.getDeclaredField("blockPos");
               pingOrderBlockPosField.setAccessible(true);
               pingOrderActionIdField = var8.getDeclaredField("actionId");
               pingOrderActionIdField.setAccessible(true);
            }

            if (pingActiveOrdersField.get(null) instanceof Map var3) {
               Object var4 = var3.get(var0.method_5667());
               if (var4 != null && pingOrderBlockPosField.get(var4) instanceof class_2338 var6) {
                  var1.method_8517(var0.method_5628(), var6, -1);
               }
            }
         } catch (Throwable var7) {
         }
      }
   }

   public static void onStartingPingOrder(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null) {
         try {
            BoryaPingHelper.cancelPingOrder(var0);
         } catch (Throwable var4) {
         }

         var0.method_5660(false);
         cancelAllPhase8Tasks(var0);
         if (var0.method_5765()) {
            if (BoryaVehicleHelper.isRidingMinecart(var0)) {
               BoryaVehicleHelper.requestDismountMinecart(var0, var1, var2);
            } else if (BoryaSmartBrain.isInBoat(var0)) {
               BoryaSmartBrain.requestDismountBoat(var0, var1, var2);
            } else {
               var0.method_5848();
            }
         }
      }
   }

   public static void handleComeHerePingDispatch(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3, class_2338 var4) {
      if (var3 == 0 && var4 != null) {
         class_2680 var5 = var1.method_8320(var4);
         if (BoryaCaveEscapeHelper.isAnyClimbable(var5)) {
            cancelAllPhase8Tasks(var0);
            if (var0.method_5765()) {
               onStartingPingOrder(var0, var1, var2);
            }

            BoryaFollowHelper.onClearedStayMode(var0);
            BoryaCaveEscapeHelper.setExplicitClimbGoal(var0, var1, var4, 280L);
            class_2338 var6 = BoryaCaveEscapeHelper.findClimbApproachPos(var1, var4);
            if (var6 == null) {
               var6 = var4;
            }

            navigateToWorkTarget(var0, var1, var6, 1.22);
            AddonSpeech.speakExact(var0, "Лезу туда!", "радость", 9, null, class_243.method_24953(var4));
         } else {
            BoryaFollowHelper.startComeHereHold(var0, var1, var2, var4, true);
         }
      } else {
         BoryaFollowHelper.startComeHereHold(var0, var1, var2, null, true);
      }
   }

   public static boolean damageShearsInOffhand(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         class_1799 var1 = var0.method_6079();
         if (!var1.method_7960() && var1.method_7909() instanceof class_1820) {
            var1.method_7970(1, var0, class_1304.field_6171);
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean swapEmptyBucketInOffhand(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      class_1799 var1 = var0.method_6079();
      if (!var1.method_7960() && var1.method_31574(class_1802.field_8550)) {
         if (var1.method_7947() == 1) {
            var0.method_6122(class_1268.field_5810, new class_1799(class_1802.field_8103));
         } else {
            var1.method_7934(1);
            class_1799 var2 = var0.stow(new class_1799(class_1802.field_8103));
            if (!var2.method_7960()) {
               var0.method_5775(var2);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void safeGhastDodgeVelocity(BoryaEntity var0, double var1, double var3, double var5) {
      if (var0 != null) {
         if (var0.method_37908() instanceof class_3218 var7) {
            double var14 = Math.hypot(var1, var5);
            if (var14 > 0.05) {
               double var10 = var1 / var14;
               double var12 = var5 / var14;
               if (!isSafeDodgeStep(var7, var0, var10, var12)) {
                  if (!isSafeDodgeStep(var7, var0, -var10, -var12)) {
                     return;
                  }

                  var1 = -var1;
                  var5 = -var5;
               }
            }
         }

         var0.method_18800(var1, var3, var5);
      }
   }

   private static boolean isSafeDodgeStep(class_3218 var0, BoryaEntity var1, double var2, double var4) {
      for (double var9 : new double[]{1.2, 2.2}) {
         class_2338 var11 = class_2338.method_49637(var1.method_23317() + var2 * var9, var1.method_23318(), var1.method_23321() + var4 * var9);
         boolean var12 = false;

         for (int var13 = 0; var13 >= -3; var13--) {
            class_2338 var14 = var11.method_10069(0, var13, 0);
            if (!var0.method_8316(var14).method_15769()) {
               return false;
            }

            if (!var0.method_8320(var14).method_26220(var0, var14).method_1110()) {
               var12 = true;
               break;
            }
         }

         if (!var12) {
            return false;
         }
      }

      return true;
   }

   public static class_2338 findNearestPortalFastOptimized(class_3218 var0, class_2338 var1, class_2338 var2, int var3, boolean var4) {
      if (var0 != null && var1 != null) {
         class_2338 var5 = var2 != null ? var2 : var1;
         int var6 = Math.min(Math.max(var3, 8), 64);
         if (var4) {
            int var24 = var5.method_10263() - var6 >> 4;
            int var25 = var5.method_10263() + var6 >> 4;
            int var26 = var5.method_10260() - var6 >> 4;
            int var27 = var5.method_10260() + var6 >> 4;
            double var11 = (double)var6 * var6;
            class_2338 var28 = null;

            for (int var29 = var24; var29 <= var25; var29++) {
               for (int var30 = var26; var30 <= var27; var30++) {
                  class_2818 var31 = var0.method_14178().method_21730(var29, var30);
                  if (var31 != null) {
                     for (class_2586 var33 : var31.method_12214().values()) {
                        if (var33 instanceof class_2640) {
                           class_2338 var19 = var33.method_11016();
                           if (Math.abs(var19.method_10264() - var5.method_10264()) <= 32) {
                              double var20 = var19.method_10262(var1);
                              if (var20 < var11) {
                                 var11 = var20;
                                 var28 = var19.method_10062();
                              }
                           }
                        }
                     }
                  }
               }
            }

            return var28;
         } else {
            try {
               Optional var7 = var0.method_19494()
                  .method_34712(
                     var0x -> var0x.method_40225(class_7477.field_39295),
                     var1x -> var0.method_8320(var1x).method_27852(class_2246.field_10316),
                     var1,
                     var6,
                     class_4155.field_18489
                  );
               if (var7.isPresent()) {
                  return ((class_2338)var7.get()).method_10062();
               }
            } catch (Throwable var22) {
            }

            int var23 = Math.min(var6, 20);
            class_2339 var8 = new class_2339();
            class_2338 var9 = null;
            double var10 = Double.MAX_VALUE;

            for (int var12 = -var23; var12 <= var23; var12++) {
               int var13 = var1.method_10263() + var12;

               for (int var14 = -var23; var14 <= var23; var14++) {
                  int var15 = var1.method_10260() + var14;
                  if (var0.method_8393(var13 >> 4, var15 >> 4)) {
                     for (int var16 = -12; var16 <= 12; var16++) {
                        int var17 = var1.method_10264() + var16;
                        var8.method_10103(var13, var17, var15);
                        if (var0.method_8320(var8).method_27852(class_2246.field_10316)) {
                           double var18 = var8.method_10262(var1);
                           if (var18 < var10) {
                              var10 = var18;
                              var9 = var8.method_10062();
                           }
                        }
                     }
                  }
               }
            }

            return var9;
         }
      } else {
         return null;
      }
   }

   public static boolean shouldIgnoreCasualPortalChat(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return true;
      } else if (!var0.contains("портал")) {
         return false;
      } else if (!var0.contains("не трогай")
         && !var0.contains("не лезь")
         && !var0.contains("не ходи")
         && !var0.contains("не заходи")
         && !var0.contains("не входи")
         && !var0.contains("не прыгай")
         && !var0.contains("сломал")
         && !var0.contains("построил")
         && !var0.contains("красивый")
         && !var0.contains("прикольный")
         && !var0.contains("крутой")
         && !var0.contains("большой")) {
         boolean var1 = var0.contains("войд")
            || var0.contains("зайд")
            || var0.contains("вход")
            || var0.contains("заход")
            || var0.contains("прыг")
            || var0.contains("шаг")
            || var0.contains("отвед")
            || var0.contains("покаж")
            || var0.contains("найди")
            || var0.contains("пошли")
            || var0.contains("иди")
            || var0.contains("идем")
            || var0.contains("в портал")
            || var0.contains("к портал")
            || var0.contains("хватит")
            || var0.contains("отмен")
            || var0.contains("стоп");
         return !var1;
      } else {
         return true;
      }
   }

   public static boolean shouldBlockTaskAtBedtime(BoryaEntity var0, Task var1) {
      if (var0 != null && var1 != null) {
         String var2 = var1.getClass().getSimpleName();
         if (!"Fallen".equals(var2) && !"Faint".equals(var2) && !"Тушится".equals(var2) && !"Boom".equals(var2) && !"Замурован".equals(var2)) {
            if (!"Fight".equals(var2) && !"Foe".equals(var2) || var0.method_5968() == null && var0.field_6235 <= 0) {
               return !BoryaPortalAndSleepHelper.isSleepActive(var0)
                     && !BoryaPortalAndSleepHelper.isWaitingWithoutBed(var0)
                     && !var0.method_6113()
                     && !BoryaPortalAndSleepHelper.isOwnerSleepingNearby(var0)
                  ? false
                  : !BoryaPortalAndSleepHelper.isTaskAllowedAtBedtime(var1);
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

   public static boolean isChestProtectedLevel(class_1937 var0, class_2338 var1) {
      if (!(var0 instanceof class_3218 var2 && var1 != null)) {
         return false;
      } else {
         if (BoryaSmartChestHelper.isChestProtected(var2, var1)) {
            return true;
         }

         if (var2.method_8477(var1)) {
            class_2680 var3 = var2.method_8320(var1);
            if (var3.method_26204() instanceof class_2531) {
               return true;
            }

            try {
               if (Box.trapped(var2, var1)) {
                  return true;
               }
            } catch (Throwable var5) {
            }
         }

         return false;
      }
   }

   public static class_243 findAdjacentStandablePos(BoryaEntity var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2) {
         class_2680 var24 = var2.method_8477(var1) ? var2.method_8320(var1) : null;
         if (var24 != null && var24.method_26204() instanceof class_2244) {
            class_243 var4 = findBestStandableBedSpot(var0, var2, var1);
            if (var4 != null) {
               return var4;
            }
         }

         if (isStandableWorkTile(var2, var1)) {
            return class_243.method_24955(var1);
         }

         class_2350 var25 = null;
         boolean var5 = var24 != null && var24.method_26204() instanceof class_2363;
         if (var24 != null && var24.method_28498(class_2741.field_12481)) {
            var25 = (class_2350)var24.method_11654(class_2741.field_12481);
         }

         boolean var6 = var5
            && var25 != null
            && var2.method_8477(var1.method_10093(var25))
            && var2.method_8320(var1.method_10093(var25)).method_26220(var2, var1.method_10093(var25)).method_1110();
         class_243 var7 = null;
         double var8 = Double.MAX_VALUE;

         for (int var10 = -1; var10 <= 1; var10++) {
            for (int var11 = -1; var11 <= 1; var11++) {
               if (var10 != 0 || var11 != 0) {
                  boolean var12 = var10 == 0 || var11 == 0;
                  if (!var6 || var25 == null || var10 != -var25.method_10148() || var11 != -var25.method_10165()) {
                     for (int var13 = -1; var13 <= 1; var13++) {
                        class_2338 var14 = var1.method_10069(var10, var13, var11);
                        if (isStandableWorkTile(var2, var14)) {
                           if (!var12) {
                              class_2338 var15 = var1.method_10069(var10, 0, 0);
                              class_2338 var16 = var1.method_10069(0, 0, var11);
                              if (!var2.method_8320(var15).method_26220(var2, var15).method_1110()
                                 && !var2.method_8320(var16).method_26220(var2, var16).method_1110()) {
                                 continue;
                              }
                           }

                           double var31 = var14.method_10263() + 0.5;
                           double var17 = var14.method_10264();
                           double var19 = var14.method_10260() + 0.5;
                           boolean var21 = hasLineOfSightFromEye(var2, new class_243(var31, var17 + 1.45, var19), var1, var0);
                           if (var21 || var12) {
                              double var22 = var0.method_5649(var31, var17, var19) + Math.abs(var13) * 3.0 + (var12 ? 0.0 : 2.5) + (var21 ? 0.0 : 60.0);
                              if (var25 != null && var10 == var25.method_10148() && var11 == var25.method_10165() && var13 == 0) {
                                 var22 -= 6.0;
                              }

                              if (var22 < var8) {
                                 var8 = var22;
                                 var7 = new class_243(var31, var17, var19);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var7 != null) {
            return var7;
         }

         for (int var26 = -2; var26 <= 2; var26++) {
            for (int var27 = -2; var27 <= 2; var27++) {
               if ((Math.abs(var26) > 1 || Math.abs(var27) > 1) && (!var6 || var25 == null || var26 * var25.method_10148() + var27 * var25.method_10165() >= 0)
                  )
                {
                  for (int var28 = -1; var28 <= 1; var28++) {
                     class_2338 var29 = var1.method_10069(var26, var28, var27);
                     if (isStandableWorkTile(var2, var29)) {
                        double var30 = var29.method_10263() + 0.5;
                        double var32 = var29.method_10264();
                        double var18 = var29.method_10260() + 0.5;
                        boolean var20 = hasLineOfSightFromEye(var2, new class_243(var30, var32 + 1.45, var18), var1, var0);
                        if (var20) {
                           double var33 = var0.method_5649(var30, var32, var18) + Math.abs(var28) * 3.0;
                           if (var33 < var8) {
                              var8 = var33;
                              var7 = new class_243(var30, var32, var18);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var7 != null ? var7 : class_243.method_24955(var1);
      } else {
         return var1 != null ? class_243.method_24953(var1) : class_243.field_1353;
      }
   }

   private static boolean isStandableWorkTile(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      } else {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         if (!var0.method_8316(var1).method_15769() || !var0.method_8316(var1.method_10084()).method_15769()) {
            return false;
         } else if (!var2.method_26220(var0, var1).method_1110()) {
            return false;
         } else if (!var3.method_26220(var0, var1.method_10084()).method_1110()) {
            return false;
         } else if (var4.method_26220(var0, var1.method_10074()).method_1110()) {
            return false;
         } else {
            return !var4.method_26164(class_3481.field_16584) && !var4.method_26164(class_3481.field_15504) && !var4.method_26164(class_3481.field_25147)
               ? !var4.method_27852(class_2246.field_10164)
                  && !var4.method_27852(class_2246.field_10092)
                  && !var4.method_27852(class_2246.field_10036)
                  && !var2.method_27852(class_2246.field_10164)
                  && !var2.method_27852(class_2246.field_10036)
               : false;
         }
      }
   }

   public static boolean hasLineOfSightFromEye(class_3218 var0, class_243 var1, class_2338 var2, class_1297 var3) {
      if (var0 != null && var1 != null && var2 != null && var0.method_8477(var2)) {
         class_2338 var4 = resolvePairedMultiBlock(var0, var2);
         double var5 = var2.method_10263() + 0.5;
         double var7 = var2.method_10264() + 0.5;
         double var9 = var2.method_10260() + 0.5;
         class_243[] var11 = new class_243[]{
            new class_243(var5, var7, var9),
            new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.04),
            new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.96),
            new class_243(var2.method_10263() + 0.04, var2.method_10264() + 0.5, var2.method_10260() + 0.5),
            new class_243(var2.method_10263() + 0.96, var2.method_10264() + 0.5, var2.method_10260() + 0.5),
            new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.92, var2.method_10260() + 0.5),
            new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.25, var2.method_10260() + 0.5)
         };

         for (class_243 var15 : var11) {
            class_3965 var16 = var0.method_17742(new class_3959(var1, var15, class_3960.field_17558, class_242.field_1348, var3));
            if (var16.method_17783() == class_240.field_1333) {
               return true;
            }

            class_2338 var17 = var16.method_17777();
            if (var17.equals(var2) || var4 != null && var17.equals(var4)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static class_2338 resolvePairedMultiBlock(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1);
      if (var2.method_26204() instanceof class_2244) {
         class_2350 var5 = (class_2350)var2.method_11654(class_2244.field_11177);
         class_2742 var4 = (class_2742)var2.method_11654(class_2244.field_9967);
         return var4 == class_2742.field_12560 ? var1.method_10093(var5.method_10153()) : var1.method_10093(var5);
      }

      if (var2.method_26204() instanceof class_2281 && var2.method_28498(class_2281.field_10770)) {
         class_2745 var3 = (class_2745)var2.method_11654(class_2281.field_10770);
         if (var3 != class_2745.field_12569) {
            return var1.method_10093(class_2281.method_9758(var2));
         }
      }

      return null;
   }

   public static boolean hasLineOfSightToBlock(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      return var0 != null && var1 != null && var2 != null ? hasLineOfSightFromEye(var1, var0.method_33571(), var2, var0) : false;
   }

   public static boolean hasLineOfSightToPoint(BoryaEntity var0, class_3218 var1, class_243 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         class_243 var3 = var0.method_33571();
         if (var3.method_1025(var2) < 0.04) {
            return true;
         }

         class_2338 var4 = class_2338.method_49638(var2);
         class_3965 var5 = var1.method_17742(new class_3959(var3, var2, class_3960.field_17558, class_242.field_1348, var0));
         if (var5.method_17783() == class_240.field_1333) {
            return true;
         }

         if (var5.method_17777().equals(var4)) {
            return true;
         }

         class_2338 var6 = resolvePairedMultiBlock(var1, var4);
         return var6 != null && var5.method_17777().equals(var6) ? true : var5.method_17784().method_1025(var2) <= 0.36;
      } else {
         return false;
      }
   }

   public static boolean hasDirectHandLineOfSight(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         int var3 = var2.method_10263() - var0.method_31477();
         int var4 = var2.method_10260() - var0.method_31479();
         if (Math.abs(var3) == 1 && Math.abs(var4) == 1 && var2.method_10264() >= var0.method_31478() && var2.method_10264() <= var0.method_31478() + 1) {
            int var5 = Integer.signum(var3);
            int var6 = Integer.signum(var4);
            class_2338 var7 = new class_2338(var0.method_31477() + var5, var2.method_10264(), var0.method_31479());
            class_2338 var8 = new class_2338(var0.method_31477(), var2.method_10264(), var0.method_31479() + var6);
            if (!var1.method_8320(var7).method_26220(var1, var7).method_1110() && !var1.method_8320(var8).method_26220(var1, var8).method_1110()) {
               return false;
            }
         }

         class_2680 var20 = var1.method_8320(var2);
         class_2350 var21 = null;
         if (var20.method_26204() instanceof class_2363 && var20.method_28498(class_2741.field_12481)) {
            class_2350 var22 = (class_2350)var20.method_11654(class_2741.field_12481);
            class_2338 var24 = var2.method_10093(var22);
            if (var1.method_8477(var24) && var1.method_8320(var24).method_26220(var1, var24).method_1110()) {
               double var9 = var0.method_23317() - (var2.method_10263() + 0.5);
               double var11 = var0.method_23321() - (var2.method_10260() + 0.5);
               double var13 = var9 * var22.method_10148() + var11 * var22.method_10165();
               if (var13 < -0.35) {
                  return false;
               }

               var21 = var22.method_10153();
            }
         }

         class_2338 var23 = resolvePairedMultiBlock(var1, var2);
         double var25 = var0.method_23320();
         double var10 = var0.method_23318() + 0.92;
         boolean var12 = var2.method_10264() < var0.method_31478();
         boolean var26 = var2.method_10264() > var0.method_31478();
         class_243 var14 = !var12 && !var26
            ? new class_243(var0.method_23317(), var10, var0.method_23321())
            : new class_243(var0.method_23317(), var25, var0.method_23321());
         ArrayList var15 = new ArrayList(7);
         var15.add(new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.5));
         if (var12) {
            var15.add(new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.92, var2.method_10260() + 0.5));
         } else {
            if (var26) {
               var15.add(new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.06, var2.method_10260() + 0.5));
            }

            if (var21 != class_2350.field_11043) {
               var15.add(new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.04));
            }

            if (var21 != class_2350.field_11035) {
               var15.add(new class_243(var2.method_10263() + 0.5, var2.method_10264() + 0.5, var2.method_10260() + 0.96));
            }

            if (var21 != class_2350.field_11039) {
               var15.add(new class_243(var2.method_10263() + 0.04, var2.method_10264() + 0.5, var2.method_10260() + 0.5));
            }

            if (var21 != class_2350.field_11034) {
               var15.add(new class_243(var2.method_10263() + 0.96, var2.method_10264() + 0.5, var2.method_10260() + 0.5));
            }
         }

         for (class_243 var17 : var15) {
            class_3965 var18 = var1.method_17742(new class_3959(var14, var17, class_3960.field_17558, class_242.field_1348, var0));
            if (var18.method_17783() == class_240.field_1333) {
               return true;
            }

            class_2338 var19 = var18.method_17777();
            if (var19.equals(var2) || var23 != null && var19.equals(var23)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasDirectBlockReach(BoryaEntity var0, class_3218 var1, class_2338 var2, double var3, double var5) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         double var7 = var0.method_23317() - (var2.method_10263() + 0.5);
         double var9 = var0.method_23321() - (var2.method_10260() + 0.5);
         double var11 = Math.abs(var0.method_23318() - var2.method_10264());
         return !(var7 * var7 + var9 * var9 > var3 * var3) && !(var11 > var5) ? hasDirectHandLineOfSight(var0, var1, var2) : false;
      } else {
         return false;
      }
   }

   public static boolean canReachStationWithLOS(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      return hasDirectBlockReach(var0, var1, var2, 2.05, 1.55);
   }

   public static int handleStationApproach(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return -1;
      }

      if (canReachStationWithLOS(var0, var1, var2)) {
         return 1;
      }

      double var3 = var0.method_23317() - (var2.method_10263() + 0.5);
      double var5 = var0.method_23321() - (var2.method_10260() + 0.5);
      double var7 = Math.abs(var0.method_23318() - var2.method_10264());
      if (var3 * var3 + var5 * var5 <= 9.0 && var7 <= 2.2 && !hasDirectHandLineOfSight(var0, var1, var2)) {
         if (var0.method_5942().method_6357() || var1.method_8510() % 12L == 0L) {
            navigateToWorkTarget(var0, var1, var2, 1.08);
         }

         return 0;
      } else {
         return -1;
      }
   }

   public static boolean smeltIsWithinReach(BoryaEntity var0, class_2338 var1, double var2) {
      return var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var4
         ? hasDirectBlockReach(var0, var4, var1, Math.min(var2, 2.05), 1.55)
         : false;
   }

   public static boolean smeltMoveCloser(BoryaEntity var0, class_2338 var1, long var2) {
      if (!(var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var4)) {
         return false;
      }

      if (hasDirectBlockReach(var0, var4, var1, 2.05, 1.55)) {
         return true;
      }

      class_243 var6 = class_243.method_24953(var1);
      if (hasDirectHandLineOfSight(var0, var4, var1)) {
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
      }

      navigateToWorkTarget(var0, var4, var1, 1.08);
      return false;
   }

   public static boolean shouldAllowPeacefulHuntNow(class_3218 var0, class_3222 var1, class_1309 var2) {
      return BoryaHuntConfirmHelper.shouldAllowPeacefulHuntNow(var0, var1, var2);
   }

   public static boolean isHuntQuestionId(String var0) {
      return BoryaHuntConfirmHelper.isHuntQuestionId(var0);
   }

   public static boolean validatePingPacket(class_3222 var0, int var1, class_2338 var2) {
      if (var0 == null || !var0.method_5805() || var0.method_7325()) {
         return false;
      }

      if (var1 != 0 && var1 != 1) {
         return false;
      }

      if (var1 == 0) {
         class_3218 var3 = var0.method_51469();
         if (var3 == null || var2 == null || !var3.method_8477(var2)) {
            return false;
         }

         if (var0.method_5707(class_243.method_24953(var2)) > 676.0) {
            return false;
         }
      }

      return true;
   }

   public static boolean canBoryaFight() {
      return Fight.всегда || OpenSkills.бой();
   }

   public static boolean canBoryaMineOre() {
      return OpenSkills.шахта() && Кирка.умеет();
   }

   public static boolean canBoryaUseSword(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && canBoryaFight()) {
         int var1 = Снаряжение.ступеньМеча(var0);
         return var1 <= 0 ? false : Снаряжение.умеетНаСтенде >= var1 || OpenSkills.открыт("fight", "м" + var1);
      } else {
         return false;
      }
   }

   public static boolean canBoryaUseShield() {
      return canBoryaFight() && (Снаряжение.щитНаСтенде || OpenSkills.открыт("fight", "щит"));
   }

   public static boolean canBoryaUseBow() {
      return canBoryaFight() && (Снаряжение.лукНаСтенде || OpenSkills.открыт("fight", "лук"));
   }

   public static boolean canBoryaUsePickaxe(class_1799 var0) {
      return var0 != null && !var0.method_7960() && var0.method_7909() instanceof class_1810 ? МешокБори.поСилам(var0) : false;
   }

   public static boolean canBoryaUseToolOrWeapon(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_1792 var1 = var0.method_7909();
         if (var1 instanceof class_1829) {
            return canBoryaUseSword(var0);
         } else if (var1 instanceof class_1819) {
            return canBoryaUseShield();
         } else if (var1 instanceof class_1753 || var1 instanceof class_1764) {
            return canBoryaUseBow();
         } else if (var1 instanceof class_1835 || var1 instanceof class_9362) {
            return canBoryaFight() && (OpenSkills.открыт("fight", "м3") || OpenSkills.инструменты() >= 3);
         } else {
            return !(var1 instanceof class_1810) && !(var1 instanceof class_1743) && !(var1 instanceof class_1821) && !(var1 instanceof class_1794)
               ? true
               : МешокБори.поСилам(var0);
         }
      } else {
         return true;
      }
   }

   public static boolean canBoryaUseMeleeWeapon(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && canBoryaFight()) {
         class_1792 var1 = var0.method_7909();
         if (var1 instanceof class_1829) {
            return canBoryaUseSword(var0);
         } else if (var1 instanceof class_1743) {
            return МешокБори.поСилам(var0);
         } else {
            return !(var1 instanceof class_1835) && !(var1 instanceof class_9362) ? false : canBoryaUseToolOrWeapon(var0);
         }
      } else {
         return false;
      }
   }

   public static void safeSetCombatTarget(BoryaEntity var0, class_1309 var1) {
      if (var0 != null) {
         if (var1 == null) {
            var0.method_5980(null);
         } else if (canBoryaFight()) {
            var0.method_5980(var1);
         }
      }
   }

   private static void stowUnauthorizedHeldToolIfIdle(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && !BoryaCombatHelper.isUnavailable(var0) && !var0.method_6115()) {
         AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
         if ((var1 == null || !var1.holdingVisualProp)
            && !isHoldingEatingProp(var0)
            && !isPhase8ExclusiveActive(var0)
            && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !BoryaFriendAnimHelper.isPlayingScene(var0)) {
            try {
               if (var0.tasks() != null && var0.tasks().current() != null) {
                  Task var2 = var0.tasks().current();
                  String var3 = var2.name();
                  String var4 = var2.getClass().getSimpleName();
                  if ("инструмент".equals(var3) || "Инструмент".equals(var4)) {
                     return;
                  }
               }
            } catch (Throwable var6) {
            }

            class_1799 var7 = var0.method_6047();
            if (!var7.method_7960() && !canBoryaUseToolOrWeapon(var7) && !bagAlreadyContainsExact(var0.bag(), var7)) {
               class_1799 var8 = var0.stow(var7.method_7972());
               if (var8.method_7947() < var7.method_7947()) {
                  var0.method_6122(class_1268.field_5808, var8);
               }
            }

            class_1799 var9 = var0.method_6079();
            if (!var9.method_7960() && !canBoryaUseToolOrWeapon(var9)) {
               boolean var10 = bagAlreadyContainsExact(var0.bag(), var9) || var9.method_7909() instanceof class_1753;
               if (!var10) {
                  class_1799 var5 = var0.stow(var9.method_7972());
                  if (var5.method_7947() < var9.method_7947()) {
                     var0.method_6122(class_1268.field_5810, var5);
                  }
               }
            }
         }
      }
   }

   private static boolean bagAlreadyContainsExact(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         for (int var2 = 0; var2 < var0.method_5439(); var2++) {
            class_1799 var3 = var0.method_5438(var2);
            if (!var3.method_7960() && class_1799.method_31577(var3, var1)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void safeEnsureMeleeWeaponEquipped(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && canBoryaFight()) {
         if (!BoryaTaczCompatHelper.isTaczLoaded()
            || !BoryaTaczCompatHelper.isGun(var0.method_6047())
               && !BoryaTaczCompatHelper.isActivelyShootingGun(var0)
               && !BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var0)) {
            if (hasCloseActiveCombat(var0)) {
               boolean var1 = isHoldingEatingProp(var0);
               if (var1) {
                  class_1309 var2 = var0.method_5968();
                  if (var2 == null || !var2.method_5805() || var0.method_5858(var2) > 30.25) {
                     return;
                  }
               }

               AddonBoryaState.Data var12 = AddonBoryaState.of(var0);
               boolean var3 = var1 || var12 != null && var12.holdingVisualProp;
               class_1263 var4 = var0.bag();
               class_1799 var5 = var0.method_6047();
               float var6 = scoreMeleeWeapon(var5);
               int var7 = -1;
               float var8 = var6;

               for (int var9 = 0; var9 < var4.method_5439(); var9++) {
                  class_1799 var10 = var4.method_5438(var9);
                  float var11 = scoreMeleeWeapon(var10);
                  if (var11 > var8) {
                     var8 = var11;
                     var7 = var9;
                  }
               }

               if (var7 >= 0) {
                  class_1799 var13 = var4.method_5438(var7).method_7972();
                  class_1799 var14 = var3 ? class_1799.field_8037 : var5.method_7972();
                  if (var12 != null && var12.holdingVisualProp) {
                     var12.holdingVisualProp = false;
                  }

                  if (var1) {
                     EATING_PROP_ACTIVE.remove(var0.method_5667());
                  }

                  int var15 = AddonBoryaState.mainBagLimit(var4);
                  if (var7 >= var15 && !var14.method_7960() && !var4.method_5437(var7, var14)) {
                     var4.method_5447(var7, class_1799.field_8037);
                     AddonBoryaState.stowOrDrop(var0, var14);
                  } else {
                     var4.method_5447(var7, var14);
                  }

                  var4.method_5431();
                  var0.method_6122(class_1268.field_5808, var13);
                  touchNativeEquipCombatTimestamp(var0);
               } else if (var6 > 0.0F) {
                  touchNativeEquipCombatTimestamp(var0);
               }
            }
         }
      }
   }

   private static float scoreMeleeWeapon(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && canBoryaUseMeleeWeapon(var0)) {
         if (var0.method_7909() instanceof class_1829 var5) {
            try {
               class_1832 var8 = var5.method_8022();
               return 10.0F + (var8 != null ? var8.method_8028() : 3.0F);
            } catch (Throwable var3) {
               return 13.0F;
            }
         } else if (var0.method_7909() instanceof class_1743 var1) {
            try {
               class_1832 var7 = var1.method_8022();
               return 7.0F + (var7 != null ? var7.method_8028() : 3.0F);
            } catch (Throwable var4) {
               return 10.0F;
            }
         } else if (var0.method_31574(class_1802.field_8547)) {
            return 12.0F;
         } else {
            return var0.method_31574(class_1802.field_49814) ? 11.5F : 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public static void safeEquipPickaxeFromBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null && canBoryaMineOre()) {
         boolean var1 = isHoldingEatingProp(var0);
         if (!var1) {
            if (!canBoryaUsePickaxe(var0.method_6047())) {
               AddonBoryaState.Data var2 = AddonBoryaState.of(var0);
               boolean var3 = var2 != null && var2.holdingVisualProp;
               class_1263 var4 = var0.bag();
               int var5 = -1;
               float var6 = -1.0F;

               for (int var7 = 0; var7 < var4.method_5439(); var7++) {
                  class_1799 var8 = var4.method_5438(var7);
                  if (!var8.method_7960() && var8.method_7909() instanceof class_1810 var9 && canBoryaUsePickaxe(var8)) {
                     float var16 = 4.0F;

                     try {
                        class_1832 var11 = var9.method_8022();
                        if (var11 != null) {
                           var16 = var11.method_8027();
                        }
                     } catch (Throwable var12) {
                     }

                     if (var16 > var6) {
                        var6 = var16;
                        var5 = var7;
                     }
                  }
               }

               if (var5 >= 0) {
                  class_1799 var13 = var4.method_5438(var5).method_7972();
                  class_1799 var14 = var3 ? class_1799.field_8037 : var0.method_6047().method_7972();
                  if (var2 != null && var2.holdingVisualProp) {
                     var2.holdingVisualProp = false;
                  }

                  int var15 = AddonBoryaState.mainBagLimit(var4);
                  if (var5 >= var15 && !var14.method_7960() && !var4.method_5437(var5, var14)) {
                     var4.method_5447(var5, class_1799.field_8037);
                     AddonBoryaState.stowOrDrop(var0, var14);
                  } else {
                     var4.method_5447(var5, var14);
                  }

                  var4.method_5431();
                  var0.method_6122(class_1268.field_5808, var13);
               }
            }
         }
      }
   }

   public static int safeDepositSurplusToChest(BoryaEntity var0, class_1263 var1) {
      if (var0 != null && var0.bag() != null && var1 != null) {
         class_1263 var2 = var0.bag();
         int var3 = AddonBoryaState.mainBagLimit(var2);
         int var4 = 0;

         for (int var5 = 0; var5 < var3; var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (!var6.method_7960()
               && !var6.method_7963()
               && !var6.method_57826(class_9334.field_50075)
               && !var6.method_31574(class_1802.field_8810)
               && !var6.method_31574(class_1802.field_8107)
               && !var6.method_31574(class_1802.field_8288)) {
               int var7 = var6.method_7947();
               class_1799 var8 = safeSmeltInsertIntoInventory(var1, var6.method_7972());
               int var9 = var7 - var8.method_7947();
               if (var9 > 0) {
                  var2.method_5447(var5, var8);
                  var4 += var9;
               }
            }
         }

         if (var4 > 0) {
            var2.method_5431();
            var1.method_5431();
         }

         return var4;
      } else {
         return 0;
      }
   }

   public static boolean safeSmeltHasFreeBagSpace(class_1263 var0) {
      if (var0 == null) {
         return false;
      }

      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         if (var0.method_5438(var2).method_7960()) {
            return true;
         }
      }

      return false;
   }

   public static class_1799 safeSmeltInsertIntoInventory(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);
         class_1799 var3 = var1.method_7972();

         for (int var4 = 0; var4 < var2 && !var3.method_7960(); var4++) {
            class_1799 var5 = var0.method_5438(var4);
            if (!var5.method_7960() && class_1799.method_31577(var5, var3)) {
               int var6 = Math.min(var5.method_7914(), var0.method_5444());
               int var7 = var6 - var5.method_7947();
               if (var7 > 0) {
                  int var8 = Math.min(var7, var3.method_7947());
                  var5.method_7933(var8);
                  var3.method_7934(var8);
               }
            }
         }

         for (int var9 = 0; var9 < var2 && !var3.method_7960(); var9++) {
            if (var0.method_5438(var9).method_7960() && var0.method_5437(var9, var3)) {
               int var10 = Math.min(var3.method_7947(), Math.min(var3.method_7914(), var0.method_5444()));
               var0.method_5447(var9, var3.method_7971(var10));
            }
         }

         var0.method_5431();
         return var3;
      } else {
         return var1 == null ? class_1799.field_8037 : var1;
      }
   }

   public static boolean safeTryCraftCoalBlock(BoryaEntity var0, class_3218 var1, List<class_2338> var2) {
      if (var0 != null && var0.bag() != null && var1 != null) {
         class_1263 var3 = var0.bag();
         int var4 = AddonBoryaState.mainBagLimit(var3);
         int var5 = 0;

         for (int var6 = 0; var6 < var4; var6++) {
            class_1799 var7 = var3.method_5438(var6);
            if (var7.method_31574(class_1802.field_8713)) {
               var5 += var7.method_7947();
            }
         }

         if (var5 < 9) {
            return false;
         }

         int var10 = 9;

         for (int var11 = 0; var11 < var4 && var10 > 0; var11++) {
            class_1799 var8 = var3.method_5438(var11);
            if (var8.method_31574(class_1802.field_8713)) {
               int var9 = Math.min(var10, var8.method_7947());
               var8.method_7934(var9);
               if (var8.method_7960()) {
                  var3.method_5447(var11, class_1799.field_8037);
               }

               var10 -= var9;
            }
         }

         class_1799 var12 = new class_1799(class_1802.field_8797, 1);
         class_1799 var13 = safeSmeltInsertIntoInventory(var3, var12);
         if (!var13.method_7960()) {
            AddonBoryaState.stowOrDrop(var0, var13);
         }

         var3.method_5431();
         return true;
      } else {
         return false;
      }
   }

   public static boolean isTrappedInSmallPitSafe(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         if (var2.method_26215() || var2.method_45474() && var0.method_8316(var1).method_15769()) {
            int var3 = 0;
            class_2350[] var4 = new class_2350[]{class_2350.field_11043, class_2350.field_11035, class_2350.field_11034, class_2350.field_11039};

            for (class_2350 var8 : var4) {
               class_2338 var9 = var1.method_10093(var8);
               if (var0.method_8477(var9)
                  && !var0.method_8320(var9).method_26220(var0, var9).method_1110()
                  && !var0.method_8320(var9.method_10084()).method_26220(var0, var9.method_10084()).method_1110()) {
                  var3++;
               }
            }

            return var3 >= 3;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isAboveNetherRoof(class_3218 var0, class_2338 var1) {
      return var0 != null && var1 != null && class_1937.field_25180.equals(var0.method_27983()) && var1.method_10264() >= 122;
   }

   public static boolean safeTryCrossDimensionComeHere(class_3218 var0, class_3222 var1, String var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else {
         return !BoryaPortalAndSleepHelper.isFarRecallChatCommand(var2) ? false : BoryaPortalAndSleepHelper.tryHandleFarRecallChat(var0, var1, var2);
      }
   }

   public static BoryaEntity findOwnedNearBorya(class_3218 var0, class_1297 var1, double var2) {
      if (var0 != null && var1 != null) {
         if (var1 instanceof class_3222 var11) {
            return BoryaMultiplayerHelper.findOwnedBorya(var0, var11, var2);
         } else {
            BoryaEntity var4 = null;
            double var5 = var2 * var2;

            for (BoryaEntity var8 : var0.method_8390(
               BoryaEntity.class, var1.method_5829().method_1014(var2), var0x -> var0x != null && var0x.method_5805() && !var0x.погиб()
            )) {
               double var9 = var8.method_5858(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   public static class_3222 findOwnedNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         class_3222 var4 = null;
         double var5 = var2 * var2;

         for (class_3222 var8 : var0.method_18456()) {
            if (var8 != null && var8.method_5805() && !var8.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.method_5858(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static class_3222 findOwnedHungrySurvivalPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         class_3222 var4 = null;
         double var5 = var2 * var2;

         for (class_3222 var8 : var0.method_18456()) {
            if (var8 != null
               && var8.method_5805()
               && !var8.method_7325()
               && !var8.method_7337()
               && var8.method_7344().method_7586() <= 14
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.method_5858(var1);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static boolean shouldSkipEntityReactionTick(BoryaEntity var0) {
      return var0 == null || !var0.method_5805() || var0.погиб() || var0.вОбмороке() || var0.method_6113();
   }

   public static void clearCrystalMiningCrack(BoryaEntity var0, Object var1) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2) {
         try {
            Field var7 = var1.getClass().getDeclaredField("miningPos");
            var7.setAccessible(true);
            if (var7.get(var1) instanceof class_2338 var5) {
               var2.method_8517(var0.method_5628(), var5, -1);
            }
         } catch (Throwable var6) {
         }
      }
   }

   public static class_1263 safeFindChestContaining(class_1937 var0, class_2338 var1, int var2, Predicate<class_1799> var3) {
      class_2338 var4 = safeFindNearestChestPosContaining(var0, var1, var2, var3);
      return var4 != null ? AddonBoryaState.resolveStorageContainer(var0, var4) : null;
   }

   public static class_2338 safeFindNearestChestPosContaining(class_1937 var0, class_2338 var1, int var2, Predicate<class_1799> var3) {
      if (var0 != null && var1 != null && var3 != null) {
         class_2338 var4 = null;
         double var5 = Double.MAX_VALUE;
         int var7 = var1.method_10263() - var2 >> 4;
         int var8 = var1.method_10263() + var2 >> 4;
         int var9 = var1.method_10260() - var2 >> 4;
         int var10 = var1.method_10260() + var2 >> 4;

         for (int var11 = var7; var11 <= var8; var11++) {
            for (int var12 = var9; var12 <= var10; var12++) {
               class_2818 var13 = var0 instanceof class_3218 var14
                  ? var14.method_14178().method_21730(var11, var12)
                  : (var0.method_8393(var11, var12) ? var0.method_8497(var11, var12) : null);
               if (var13 != null) {
                  for (class_2586 var15 : var13.method_12214().values()) {
                     if (var15 instanceof class_1263) {
                        class_2338 var16 = var15.method_11016();
                        if (Math.abs(var16.method_10263() - var1.method_10263()) <= var2
                           && Math.abs(var16.method_10260() - var1.method_10260()) <= var2
                           && Math.abs(var16.method_10264() - var1.method_10264()) <= 4
                           && !isChestProtectedLevel(var0, var16)) {
                           class_1263 var17 = AddonBoryaState.resolveStorageContainer(var0, var16);
                           if (var17 != null) {
                              for (int var18 = 0; var18 < var17.method_5439(); var18++) {
                                 class_1799 var19 = var17.method_5438(var18);
                                 if (!var19.method_7960() && var3.test(var19)) {
                                    double var20 = var16.method_10262(var1);
                                    if (var20 < var5) {
                                       var5 = var20;
                                       var4 = var16.method_10062();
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
         }

         return var4;
      } else {
         return null;
      }
   }

   public static class_2338 safeFindNearestChestWithSpace(class_1937 var0, class_2338 var1, int var2) {
      if (var0 != null && var1 != null) {
         class_2338 var3 = null;
         double var4 = Double.MAX_VALUE;
         int var6 = var1.method_10263() - var2 >> 4;
         int var7 = var1.method_10263() + var2 >> 4;
         int var8 = var1.method_10260() - var2 >> 4;
         int var9 = var1.method_10260() + var2 >> 4;

         for (int var10 = var6; var10 <= var7; var10++) {
            for (int var11 = var8; var11 <= var9; var11++) {
               class_2818 var12 = var0 instanceof class_3218 var13
                  ? var13.method_14178().method_21730(var10, var11)
                  : (var0.method_8393(var10, var11) ? var0.method_8497(var10, var11) : null);
               if (var12 != null) {
                  for (class_2586 var14 : var12.method_12214().values()) {
                     if (var14 instanceof class_1263) {
                        class_2338 var15 = var14.method_11016();
                        if (Math.abs(var15.method_10263() - var1.method_10263()) <= var2
                           && Math.abs(var15.method_10260() - var1.method_10260()) <= var2
                           && Math.abs(var15.method_10264() - var1.method_10264()) <= 4
                           && !isChestProtectedLevel(var0, var15)) {
                           class_1263 var16 = AddonBoryaState.resolveStorageContainer(var0, var15);
                           if (var16 != null) {
                              for (int var17 = 0; var17 < var16.method_5439(); var17++) {
                                 if (var16.method_5438(var17).method_7960()) {
                                    double var18 = var15.method_10262(var1);
                                    if (var18 < var4) {
                                       var4 = var18;
                                       var3 = var15.method_10062();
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
         }

         return var3;
      } else {
         return null;
      }
   }

   public static int clampAllowedMarkTierSeen(AddonSkillsData var0, AddonBranch var1, int var2) {
      if (var0 != null && var1 != null) {
         AddonSkillsData.BranchState var3 = var0.state(var1);
         if (var3 != null && var3.discovered) {
            int var4 = var3.computedTier(var1);
            return Math.max(0, Math.min(var2, var4));
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public static void onSkillsResetAll(AddonSkillsData var0) {
      if (var0 != null) {
         var0.creeperPenalties = 0;
      }

      clearStaticMapField(AddonSkillsData.class, "XP_FRAC_CARRY");
      resetFriendXpPacing();
   }

   public static BoryaEntity resolveWheelOwnedBorya(class_3222 var0) {
      if (var0 == null) {
         return null;
      }

      BoryaEntity var1 = BoryaMultiplayerHelper.findOwnedBorya(var0.method_51469(), var0, 32.0);
      if (var1 != null) {
         return var1;
      }

      BoryaEntity var2 = Wheel.ближний(var0);
      return var2 != null && !BoryaMultiplayerHelper.isOwnedByOther(var2, var0) ? var2 : null;
   }

   public static boolean canKeepBagOpen(BoryaEntity var0, class_1657 var1) {
      if (var1 != null && !var1.method_7325() && var0 != null && var0.method_5805()) {
         return var1.method_37908() == var0.method_37908() && !(var1.method_5858(var0) > 64.0) ? BoryaMultiplayerHelper.canOpenBagForPlayer(var1, var0) : false;
      } else {
         return false;
      }
   }

   public static Predicate<class_2338> filterFollowSpotNoRoof(BoryaEntity var0, class_1657 var1, Predicate<class_2338> var2) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var3) {
         class_2338 var7 = var1.method_24515();
         boolean var5 = !var3.method_8311(var7.method_10084());
         int var6 = var7.method_10264();
         return var5x -> {
            if (var2 != null && !var2.test(var5x)) {
               return false;
            }

            if (var5x == null) {
               return false;
            }

            if (var5) {
               if (var5x.method_10264() > var6 + 1) {
                  return false;
               }

               if (var5x.method_10264() > var6 && var3.method_8311(var5x)) {
                  return false;
               }
            } else if (var1.method_24828() && var5x.method_10264() > var6 + 2) {
               return false;
            }

            return true;
         };
      } else {
         return var2;
      }
   }

   public static boolean shouldBlockFollowPillar(BoryaEntity var0, class_1657 var1) {
      if (!(var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2)) {
         return false;
      } else if (!var2.method_8311(var1.method_24515().method_10084())) {
         return true;
      } else {
         return var1.method_23318() <= var0.method_23318() + 2.2 ? true : isNearHouseStructure(var2, var0.method_24515());
      }
   }

   public static Moves.Body sanitizeBoryaMoveBody(BoryaEntity var0, Moves.Body var1) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2) {
         boolean var15 = var1.laying() != null && var1.laying().allowed();
         boolean var4 = var1.digging() != null && var1.digging().allowed();
         if (!var15 && !var4) {
            return var1;
         }

         Task var5 = var0.tasks() != null ? var0.tasks().current() : null;
         String var6 = var5 != null ? var5.getClass().getSimpleName() : "";
         boolean var7 = "Follow".equals(var6);
         boolean var8 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
         boolean var9 = TargetedMineLogic.isNearHome(var0, var0.method_24515());
         boolean var10 = var9 || isNearHouseStructureCached(var0, var2);
         Moves.Body var11 = var1;
         if (var4 && !var8) {
            boolean var12 = var10;
            if (!var12 && var7) {
               if (var2.method_8311(var0.method_24515().method_10084())) {
                  var12 = true;
               } else {
                  class_3222 var13 = findOwnedNearestPlayer(var2, var0, 48.0);
                  if (var13 != null && isNearHouseStructureCachedFor(var13.method_5667(), var13.method_24515(), var2)) {
                     var12 = true;
                  }
               }
            }

            if (var12) {
               var11 = var11.digging(Moves.Digging.NO);
            }
         }

         if (var15 && (var7 || var10 || class_1937.field_25181.equals(var2.method_27983()))) {
            if (!var10 && !class_1937.field_25181.equals(var2.method_27983())) {
               class_3222 var16 = findOwnedNearestPlayer(var2, var0, 48.0);
               if (var16 != null) {
                  boolean var17 = !var2.method_8311(var16.method_24515().method_10084());
                  boolean var14 = var16.method_23318() <= var0.method_23318() + 2.2;
                  if (var17 || var14) {
                     var11 = var11.laying(Moves.Laying.NO);
                  }
               }
            } else {
               var11 = var11.laying(Moves.Laying.NO);
            }
         }

         return var11;
      } else {
         return var1;
      }
   }

   private static boolean isNearHouseStructureCached(BoryaEntity var0, class_3218 var1) {
      return isNearHouseStructureCachedFor(var0.method_5667(), var0.method_24515(), var1);
   }

   private static boolean isNearHouseStructureCachedFor(UUID var0, class_2338 var1, class_3218 var2) {
      long var3 = var2.method_8510();
      long var5 = class_2338.method_10064(var1.method_10263() >> 1, var1.method_10264() >> 1, var1.method_10260() >> 1);
      long[] var7 = HOUSE_NEAR_CACHE.get(var0);
      if (var7 != null && var3 < var7[0] && var7[1] == var5) {
         return var7[2] != 0L;
      }

      boolean var8 = isNearHouseStructure(var2, var1);
      if (HOUSE_NEAR_CACHE.size() > 64) {
         HOUSE_NEAR_CACHE.clear();
      }

      HOUSE_NEAR_CACHE.put(var0, new long[]{var3 + 60L, var5, var8 ? 1L : 0L});
      return var8;
   }

   private static boolean isBuiltOrArchitecturalState(class_3218 var0, class_2338 var1, class_2680 var2) {
      if (var2 == null || var2.method_26215()) {
         return false;
      }

      if (var0 != null && isPlayerPlacedBlock(var0, var1)) {
         return true;
      }

      class_2248 var3 = var2.method_26204();
      Boolean var4 = ARCHITECTURAL_BLOCK_CACHE.get(var3);
      if (var4 != null) {
         return var4;
      }

      boolean var5 = computeArchitecturalBlock(var3, var2);
      ARCHITECTURAL_BLOCK_CACHE.put(var3, var5);
      return var5;
   }

   private static boolean computeArchitecturalBlock(class_2248 var0, class_2680 var1) {
      if (var1.method_26164(class_3481.field_15471)
         || var1.method_26164(class_3481.field_15459)
         || var1.method_26164(class_3481.field_15469)
         || var1.method_26164(class_3481.field_16584)
         || var1.method_26164(class_3481.field_25147)
         || var1.method_26164(class_3481.field_15504)
         || var1.method_26164(class_3481.field_15487)
         || var1.method_26164(class_3481.field_15495)
         || var1.method_26164(class_3481.field_16443)
         || var1.method_26164(class_3481.field_15481)
         || var1.method_26164(class_3481.field_36265)
         || var1.method_26164(class_3481.field_15465)
         || var1.method_26164(class_3481.field_15490)
         || var1.method_26164(class_3481.field_26983)
         || var1.method_26164(class_3481.field_15501)
         || var1.method_26164(class_3481.field_15470)
         || var1.method_26164(class_3481.field_15493)
         || var1.method_26164(class_3481.field_24076)) {
         return true;
      } else if (!(var0 instanceof class_2281)
         && !(var0 instanceof class_3708)
         && !(var0 instanceof class_8923)
         && !(var0 instanceof class_2389)
         && !(var0 instanceof class_3749)
         && !(var0 instanceof class_2527)
         && !(var0 instanceof class_2577)
         && !(var0 instanceof class_2478)
         && !(var0 instanceof class_3922)
         && !(var0 instanceof class_2363)
         && !(var0 instanceof class_2304)
         && !(var0 instanceof class_2260)) {
         String var2 = class_7923.field_41175.method_10221(var0).method_12832();
         return var2.contains("brick")
            || var2.contains("concrete")
            || var2.contains("terracotta")
            || var2.contains("glass")
            || var2.contains("polished_")
            || var2.contains("smooth_")
            || var2.contains("cut_")
            || var2.contains("chiseled_")
            || var2.contains("quartz")
            || var2.contains("copper")
            || var2.contains("prismarine")
            || var2.contains("bookshelf")
            || var2.contains("stripped_")
            || var2.contains("cobblestone")
            || var2.contains("mossy_")
            || var2.contains("purpur")
            || var2.contains("lantern")
            || var2.contains("lamp")
            || var2.contains("redstone")
            || var2.contains("piston")
            || var2.contains("observer")
            || var2.contains("hopper")
            || var2.contains("dispenser")
            || var2.contains("dropper")
            || var2.contains("repeater")
            || var2.contains("comparator")
            || var2.contains("rail")
            || var2.contains("glazed")
            || var2.contains("snow_block")
            || var2.contains("hay_block")
            || var2.contains("bamboo_")
            || var2.contains("crate");
      } else {
         return true;
      }
   }

   private static boolean isNearHouseStructure(class_3218 var0, class_2338 var1) {
      int var2 = 0;
      class_2339 var3 = new class_2339();

      for (byte var4 = -3; var4 <= 3; var4 += 2) {
         for (int var5 = 0; var5 <= 2; var5++) {
            for (byte var6 = -3; var6 <= 3; var6 += 2) {
               var3.method_10103(var1.method_10263() + var4, var1.method_10264() + var5, var1.method_10260() + var6);
               if (var0.method_8477(var3)) {
                  class_2680 var7 = var0.method_8320(var3);
                  if (!var7.method_26215()) {
                     if (var7.method_26164(class_3481.field_15495)
                        || var7.method_26164(class_3481.field_16443)
                        || var7.method_27852(class_2246.field_9980)
                        || var7.method_27852(class_2246.field_10181)
                        || var7.method_27852(class_2246.field_16333)
                        || var7.method_27852(class_2246.field_16334)
                        || var7.method_27852(class_2246.field_10333)
                        || var7.method_27852(class_2246.field_10485)
                        || var7.method_27852(class_2246.field_10576)) {
                        return true;
                     }

                     if (isBuiltOrArchitecturalState(var0, var3, var7)) {
                        if (++var2 >= 3) {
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

   public static boolean isProtectedNonHostileMob(BoryaEntity var0, class_1308 var1) {
      if (var1 == null || !var1.method_5805() || var1.method_31481() || var1.method_5655()) {
         return true;
      }

      if (var1 instanceof class_7260) {
         return true;
      }

      boolean var2 = var1 instanceof class_1641
         || var1 instanceof class_1590
         || var1 instanceof class_4836
         || var1 instanceof class_1560
         || var1 instanceof class_1628
         || var1 instanceof class_1439
         || var1 instanceof class_1493
         || var1 instanceof class_4466
         || var1 instanceof class_1456
         || var1 instanceof class_1440
         || var1 instanceof class_1501;
      if (!var2) {
         return false;
      }

      class_3218 var3 = var1.method_37908() instanceof class_3218 var5 ? var5 : (var0 != null && var0.method_37908() instanceof class_3218 var4 ? var4 : null);
      class_3222 var11 = var0 != null && var3 != null ? findOwnedNearestPlayer(var3, var0, 32.0) : null;
      boolean var12 = var11 != null
         && var11.method_6052() == var1
         && var11.field_6012 - var11.method_6083() >= 0
         && var11.field_6012 - var11.method_6083() <= 100;
      boolean var14 = var0 != null && (var1.method_5968() == var0 || var0.method_6065() == var1);
      boolean var7 = var11 != null && (var1.method_5968() == var11 || var11.method_6065() == var11);

      try {
         if (var1 instanceof class_1641 var18) {
            if (!var18.method_7198() && !var18.method_16914() && !var18.method_5765()) {
               if (var3 != null && isNearIglooOrCuringStationCached(var3, var18)) {
                  return true;
               }

               boolean var20 = var0 != null && var0.method_6065() == var18 && var0.field_6012 - var0.method_6117() <= 60
                  || var11 != null && var11.method_6065() == var18 && var11.field_6012 - var11.method_6117() <= 60;
               return !var12 && !var20;
            }

            return true;
         }

         if (var1 instanceof class_1590 var17) {
            boolean var19 = var17.method_29511() && (var14 || var7) || var12;
            return !var19;
         }

         if (var1 instanceof class_4836) {
            boolean var16 = var14 || var7 || var12;
            return !var16;
         }

         if (var1 instanceof class_1560 var15) {
            boolean var9 = var15.method_7028() || var15.method_29511() || var14 || var7 || var12;
            return !var9;
         }

         if (var1 instanceof class_1628 var8 && var8.method_5718() >= 0.5F) {
            return !var14 && !var7 && !var12;
         }

         if (var1 instanceof class_1439
            || var1 instanceof class_1493
            || var1 instanceof class_4466
            || var1 instanceof class_1456
            || var1 instanceof class_1440
            || var1 instanceof class_1501) {
            return !var14 && (var11 == null || var11.method_6065() != var1 || var11.field_6012 - var11.method_6117() > 60);
         }
      } catch (Throwable var10) {
      }

      return false;
   }

   public static boolean isUnsafeDimensionCombatTarget(BoryaEntity var0, class_1308 var1) {
      if (!(var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var2)) {
         return false;
      }

      if (!var1.method_5771() && !var2.method_8316(var1.method_24515()).method_15767(class_3486.field_15518)) {
         if (class_1937.field_25181.equals(var2.method_27983())) {
            if (isOverEndVoid(var2, var1.method_24515())) {
               return true;
            }

            double var6 = var0.method_5858(var1);
            if (var6 > 9.0) {
               class_2338 var5 = class_2338.method_49637(
                  (var0.method_23317() + var1.method_23317()) * 0.5,
                  Math.min(var0.method_23318(), var1.method_23318()),
                  (var0.method_23321() + var1.method_23321()) * 0.5
               );
               if (isOverEndVoid(var2, var5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean isOverEndVoid(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && class_1937.field_25181.equals(var0.method_27983())) {
         class_2339 var2 = new class_2339();
         int var3 = Math.max(var0.method_31607(), var1.method_10264() - 8);

         for (int var4 = var1.method_10264(); var4 >= var3; var4--) {
            var2.method_10103(var1.method_10263(), var4, var1.method_10260());
            if (!var0.method_8477(var2)) {
               return false;
            }

            if (!var0.method_8320(var2).method_26220(var0, var2).method_1110()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isNearIglooOrCuringStationCached(class_3218 var0, class_1641 var1) {
      long var2 = var0.method_8510();
      UUID var4 = var1.method_5667();
      long[] var5 = IGLOO_CURING_CACHE.get(var4);
      if (var5 != null && var2 < var5[0]) {
         return var5[1] != 0L;
      }

      boolean var6 = isNearIglooOrCuringStation(var0, var1.method_24515());
      if (IGLOO_CURING_CACHE.size() > 64) {
         IGLOO_CURING_CACHE.clear();
      }

      IGLOO_CURING_CACHE.put(var4, new long[]{var2 + 100L, var6 ? 1L : 0L});
      return var6;
   }

   private static boolean isNearIglooOrCuringStation(class_3218 var0, class_2338 var1) {
      class_2339 var2 = new class_2339();

      for (int var3 = -3; var3 <= 3; var3++) {
         for (int var4 = -1; var4 <= 2; var4++) {
            for (int var5 = -3; var5 <= 3; var5++) {
               var2.method_10103(var1.method_10263() + var3, var1.method_10264() + var4, var1.method_10260() + var5);
               if (var0.method_8477(var2)) {
                  class_2680 var6 = var0.method_8320(var2);
                  if (var6.method_27852(class_2246.field_10576)
                     || var6.method_27852(class_2246.field_10333)
                     || var6.method_27852(class_2246.field_10593)
                     || var6.method_27852(class_2246.field_27097)
                     || var6.method_27852(class_2246.field_10491)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public static void tickCliffEdgeSafety(BoryaEntity var0, class_3218 var1) {
      if (var0 != null
         && var1 != null
         && var0.method_5805()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.method_5765()
         && !var0.method_6113()
         && !ElytraFlightHelper.isFlying(var0)) {
         if (PENDING_MLG_PICKUP_POS.isEmpty() && var0.method_24828()) {
            class_243 var2 = var0.method_18798();
            if (var2.field_1352 * var2.field_1352 + var2.field_1350 * var2.field_1350 <= 4.0E-4) {
               return;
            }
         }

         UUID var33 = var0.method_5667();
         long var3 = var1.method_8510();
         class_2338 var5 = PENDING_MLG_PICKUP_POS.get(var33);
         if (var5 != null && var3 >= PENDING_MLG_PICKUP_TICK.getOrDefault(var33, 0L)) {
            PENDING_MLG_PICKUP_POS.remove(var33);
            PENDING_MLG_PICKUP_TICK.remove(var33);
            if (var1.method_8477(var5) && var1.method_8320(var5).method_27852(class_2246.field_10382)) {
               var1.method_8652(var5, class_2246.field_10124.method_9564(), 3);
               var1.method_8396(null, var5, class_3417.field_15126, class_3419.field_15248, 0.7F, 1.0F);
               restoreMlgWaterBucket(var0);
            }
         }

         if (!var0.method_5799() && !var0.method_5771() && !var0.method_6101()) {
            if (var0.method_24828()) {
               if (!BoryaFollowHelper.isParkourHopActive(var0, var3)) {
                  if (!(var0.method_6047().method_7909() instanceof class_1747)) {
                     class_243 var34 = var0.method_18798();
                     double var35 = var34.field_1352;
                     double var36 = var34.field_1350;
                     double var11 = var35 * var35 + var36 * var36;
                     if (var11 > 4.0E-4) {
                        double var13 = Math.sqrt(var11);
                        double var15 = var35 / var13;
                        double var17 = var36 / var13;
                        class_2338 var19 = var0.method_24515();
                        boolean var20 = var1.method_8477(var19.method_10074())
                           && !var1.method_8320(var19.method_10074()).method_26220(var1, var19.method_10074()).method_1110();
                        if (var20) {
                           int var21 = var19.method_10264();
                           int var22 = class_3532.method_15357(var0.method_23317() + var15 * 0.85);
                           int var23 = class_3532.method_15357(var0.method_23321() + var17 * 0.85);
                           int var24 = class_3532.method_15357(var0.method_23317() + var15 * 1.35);
                           int var25 = class_3532.method_15357(var0.method_23321() + var17 * 1.35);
                           boolean var26 = var22 == var19.method_10263() && var23 == var19.method_10260();
                           boolean var27 = var24 == var19.method_10263() && var25 == var19.method_10260();
                           boolean var28 = !var26 && isDangerousDropColumn(var1, var22, var21, var23)
                              || !var27 && isDangerousDropColumn(var1, var24, var21, var25);
                           if (var28 && !hasParkourLandingAhead(var1, var0.method_23317(), var21, var0.method_23321(), var15, var17)) {
                              double var29 = (var19.method_10263() + 0.5 - var0.method_23317()) * 0.35;
                              double var31 = (var19.method_10260() + 0.5 - var0.method_23321()) * 0.35;
                              var0.method_18800(var29, Math.min(var34.field_1351, 0.0), var31);
                              var0.field_6037 = true;
                              var0.method_5942().method_6340();
                              return;
                           }
                        }
                     }
                  }
               }
            } else {
               if (var0.field_6017 >= 5.5F && var0.method_18798().field_1351 < -0.35) {
                  class_2338 var6 = var0.method_24515();
                  boolean var7 = false;

                  for (int var8 = 1; var8 <= 3; var8++) {
                     class_2338 var9 = var6.method_10087(var8);
                     if (!var1.method_8477(var9)) {
                        break;
                     }

                     if (var1.method_8316(var9).method_15767(class_3486.field_15517)) {
                        return;
                     }

                     if (!var1.method_8320(var9).method_26220(var1, var9).method_1110()) {
                        var7 = true;
                        break;
                     }
                  }

                  if (var7) {
                     if (!class_1937.field_25180.equals(var1.method_27983())
                        && var1.method_8477(var6)
                        && var1.method_8320(var6).method_26215()
                        && consumeMlgWaterBucket(var0)) {
                        var1.method_8652(var6, class_2246.field_10382.method_9564(), 3);
                        var1.method_8396(null, var6, class_3417.field_14834, class_3419.field_15248, 0.85F, 1.05F);
                        var0.field_6017 = 0.0F;
                        PENDING_MLG_PICKUP_POS.put(var33, var6.method_10062());
                        PENDING_MLG_PICKUP_TICK.put(var33, var3 + 10L);
                        return;
                     }

                     if (var0.field_6017 > 5.0F) {
                        var0.field_6017 = 5.0F;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean hasParkourLandingAhead(class_3218 var0, double var1, int var3, double var4, double var6, double var8) {
      class_2339 var10 = new class_2339();

      for (int var11 = 2; var11 <= 4; var11++) {
         int var12 = class_3532.method_15357(var1 + var6 * var11);
         int var13 = class_3532.method_15357(var4 + var8 * var11);

         for (int var14 = 1; var14 >= -1; var14--) {
            int var15 = var3 + var14;
            var10.method_10103(var12, var15 - 1, var13);
            if (var0.method_8477(var10)
               && !var0.method_8316(var10).method_15767(class_3486.field_15518)
               && !var0.method_8320(var10).method_26220(var0, var10).method_1110()) {
               var10.method_10103(var12, var15, var13);
               if (var0.method_8320(var10).method_26220(var0, var10).method_1110() && var0.method_8316(var10).method_15769()) {
                  var10.method_10103(var12, var15 + 1, var13);
                  if (var0.method_8320(var10).method_26220(var0, var10).method_1110()) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean isDangerousDropColumn(class_3218 var0, int var1, int var2, int var3) {
      class_2339 var4 = new class_2339();
      var4.method_10103(var1, var2, var3);
      if (!var0.method_8477(var4)) {
         return false;
      }

      if (!var0.method_8320(var4).method_26220(var0, var4).method_1110()) {
         return false;
      }

      if (var0.method_8316(var4).method_15767(class_3486.field_15518)) {
         return true;
      }

      for (int var5 = 1; var5 <= 7; var5++) {
         var4.method_10103(var1, var2 - var5, var3);
         if (!var0.method_8477(var4)) {
            return false;
         }

         if (var0.method_8316(var4).method_15767(class_3486.field_15518)) {
            return true;
         }

         if (var0.method_8316(var4).method_15767(class_3486.field_15517)) {
            return false;
         }

         if (!var0.method_8320(var4).method_26220(var0, var4).method_1110()) {
            return var5 >= 7;
         }
      }

      return true;
   }

   private static boolean consumeMlgWaterBucket(BoryaEntity var0) {
      if (var0.bag() == null) {
         return false;
      }

      class_1263 var1 = var0.bag();

      for (int var2 = 0; var2 < var1.method_5439(); var2++) {
         class_1799 var3 = var1.method_5438(var2);
         if (!var3.method_7960() && var3.method_31574(class_1802.field_8705)) {
            var1.method_5447(var2, new class_1799(class_1802.field_8550));
            var1.method_5431();
            return true;
         }
      }

      return false;
   }

   private static void restoreMlgWaterBucket(BoryaEntity var0) {
      if (var0.bag() != null) {
         class_1263 var1 = var0.bag();

         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            class_1799 var3 = var1.method_5438(var2);
            if (!var3.method_7960() && var3.method_31574(class_1802.field_8550)) {
               if (var3.method_7947() == 1) {
                  var1.method_5447(var2, new class_1799(class_1802.field_8705));
               } else {
                  var3.method_7934(1);
                  var0.stow(new class_1799(class_1802.field_8705));
               }

               var1.method_5431();
               return;
            }
         }
      }
   }

   public static boolean shouldAllowIntentionalWaterCrossing(BoryaEntity var0) {
      if (var0 != null && var0.method_5805() && var0.method_5799() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.method_5669() < 120) {
            return false;
         }

         if (!var0.вПутиДомой() && !AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.FISH)) {
            if (BoryaFollowHelper.isFollowingPlayer(var0) && var0.method_37908() instanceof class_3218 var1) {
               class_3222 var3 = findOwnedNearestPlayer(var1, var0, 64.0);
               if (var3 != null && var3.method_5799()) {
                  return true;
               }

               if (BoryaFollowHelper.isIntentionalSwimActive(var0, var1.method_8510()) && var3 != null && var3.method_5858(var0) > 25.0) {
                  return true;
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void markGiftSpoken(BoryaEntity var0, long var1) {
      if (var0 != null) {
         LAST_GIFT_SPEAK_TICK.put(var0.method_5667(), var1);
      }
   }

   public static boolean wasGiftSpokenRecently(BoryaEntity var0, long var1, long var3) {
      if (var0 == null) {
         return false;
      }

      long var5 = LAST_GIFT_SPEAK_TICK.getOrDefault(var0.method_5667(), -9999L);
      return var1 - var5 < var3;
   }

   public static void onGiftGivenFallback(BoryaEntity var0, class_3218 var1, class_1657 var2, class_1799 var3, String var4) {
      if (var0 != null && var1 != null && var3 != null && !var3.method_7960()) {
         if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
            long var5 = var1.method_8510();
            long var7 = LAST_GIFT_SPEAK_TICK.getOrDefault(var0.method_5667(), -9999L);
            boolean var9 = false;

            try {
               if (var0.bubble() != null) {
                  var9 = var0.bubble().говорит();
               }
            } catch (Throwable var17) {
            }

            if (var5 - var7 >= 90L && (!var9 || !"QUIET".equals(var4))) {
               if (var2 != null) {
                  try {
                     if (var0.eyes() != null) {
                        var0.eyes().смотреть(var2.method_33571(), false);
                     }
                  } catch (Throwable var16) {
                  }
               }

               boolean var10 = var3.method_57826(class_9334.field_50075);
               boolean var11 = var3.method_31574(class_1802.field_8477)
                  || var3.method_31574(class_1802.field_8687)
                  || var3.method_31574(class_1802.field_8695)
                  || var3.method_31574(class_1802.field_22020)
                  || var3.method_31574(class_1802.field_8367)
                  || var3.method_31574(class_1802.field_8463)
                  || var3.method_31574(class_1802.field_8288);
               if (!var10 && !var11) {
                  var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.35F, 1.18F);
               } else {
                  var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.55, var0.method_23321(), 3, 0.25, 0.18, 0.25, 0.02);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.45F, 1.08F);
               }

               if (var5 - var7 >= 90L) {
                  LAST_GIFT_SPEAK_TICK.put(var0.method_5667(), var5);
                  String var12;
                  String[] var13;
                  if (var10) {
                     var12 = "gift_food";
                     var13 = new String[]{
                        "О, вкусняшка! Спасибо, припрячу в мешок!",
                        "Ммм, пахнет аппетитно! Спасибо, напарник!",
                        "Ура, еда! Как раз пригодится в дороге!",
                        "Спасибо за перекус, ты лучший!",
                        "О, ням-ням! Аккуратно положу в мешок!"
                     };
                  } else if (var11) {
                     var12 = "gift_valuable";
                     var13 = new String[]{
                        "Ого, вот это сокровище! Буду беречь как зеницу ока!",
                        "Ничего себе подарок! Спасибо, спрятал поглубже в мешок!",
                        "Блестит-то как! Спасибо огромное, друг!",
                        "Вау, доверяешь мне такое добро? Не подведу!"
                     };
                  } else if (var3.method_7909() instanceof class_1831
                     || var3.method_7909() instanceof class_1753
                     || var3.method_7909() instanceof class_1764
                     || var3.method_7909() instanceof class_1819) {
                     var12 = "gift_tool";
                     var13 = new String[]{
                        "О, отличная штука! В деле точно пригодится!",
                        "Спасибо за снарягу! Сразу стало спокойнее!",
                        "Хороший инструмент, спасибо! Убрал к себе в мешок.",
                        "Круто, теперь я ещё полезнее буду! Спасибо!"
                     };
                  } else if (var3.method_7909() instanceof class_1738) {
                     var12 = "gift_armor";
                     var13 = new String[]{
                        "О, броня! Спасибо, теперь криперы не страшны!",
                        "Круто, спасибо за защиту! Примерю с удовольствием!",
                        "Заботишься обо мне? Приятно, спасибо!"
                     };
                  } else if (var3.method_31574(class_1802.field_8810) || var3.method_31574(class_1802.field_22001)) {
                     var12 = "gift_torch";
                     var13 = new String[]{
                        "Факелы всегда нужны! Спасибо, в пещере пригодятся!",
                        "О, светлячки для шахты! Забрал в мешок, спасибо!",
                        "Спасибо за факелы — теперь в темноте не потеряемся!"
                     };
                  } else if (var3.method_31573(class_3489.field_20344)) {
                     var12 = "gift_flower";
                     var13 = new String[]{
                        "Ой, цветочек? Как мило, спасибо!", "Красивый какой! Прямо настроение поднялось, спасибо!", "Мрр, подарок от души! Сохраню его у себя!"
                     };
                  } else {
                     var12 = "gift_generic";
                     String var14 = var3.method_7964().getString();
                     var13 = new String[]{
                        "О, спасибо! Приберу «" + var14 + "» к себе в мешок!",
                        "Взял, спасибо! Если понадобится — только скажи!",
                        "Ого, мне? Спасибо, аккуратно сложил в мешок!",
                        "Поймал! Пригодится в хозяйстве, спасибо!",
                        "Спасибо, друг! У меня в мешке всё в сохранности будет!"
                     };
                  }

                  int var18 = LAST_GIFT_LINE_IDX.getOrDefault(var12, -1);
                  int var15 = var1.method_8409().method_43048(var13.length);
                  if (var13.length > 1 && var15 == var18) {
                     var15 = (var15 + 1) % var13.length;
                  }

                  LAST_GIFT_LINE_IDX.put(var12, var15);
                  AddonSpeech.speakExact(var0, var13[var15], "радость", 9, null, var2 != null ? var2.method_33571() : null);
               }
            }
         }
      }
   }

   public static boolean isAutoTeleportDisabled(BoryaEntity var0, class_1657 var1) {
      BoryaMultiplayerData var2 = BoryaMultiplayerData.getActive();
      if (var2 == null && var0 != null && var0.method_37908() instanceof class_3218 var3) {
         var2 = BoryaMultiplayerData.get(var3.method_8503());
      }

      if (var2 == null && var1 instanceof class_3222 var6) {
         var2 = BoryaMultiplayerData.get(var6.field_13995);
      }

      if (var2 == null) {
         return false;
      }

      if (var1 != null && var2.isNoTeleport(var1.method_5667())) {
         return true;
      }

      if (var0 != null) {
         UUID var7 = BoryaMultiplayerHelper.getOwnerUuid(var0);
         if (var7 != null && var2.isNoTeleport(var7)) {
            return true;
         }

         if (var7 == null && var0.method_37908() instanceof class_3218 var8 && var8.method_8503() != null) {
            List var9 = var8.method_8503().method_3760().method_14571();
            if (var9.size() == 1 && var2.isNoTeleport(((class_3222)var9.get(0)).method_5667())) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean handleCustomPingAction(class_3222 var0, int var1, class_2338 var2, String var3) {
      if (var0 == null || var3 == null) {
         return false;
      }

      if (!"toggle_chest_lock".equals(var3)) {
         return false;
      }

      if (var1 == 0 && var2 != null) {
         class_3218 var4 = var0.method_51469();
         if (var4 != null && var4.method_8477(var2)) {
            class_2680 var5 = var4.method_8320(var2);
            class_2586 var6 = var4.method_8321(var2);
            String var7 = class_7923.field_41175.method_10221(var5.method_26204()).method_12832();
            boolean var8 = var6 instanceof class_1263 || var7.contains("chest") || var7.equals("barrel") || var7.contains("shulker_box");
            if (!var8) {
               return true;
            }

            BoryaMultiplayerData var9 = BoryaMultiplayerData.get(var4.method_8503());
            if (var9 == null) {
               return true;
            }

            List var10 = BoryaSmartChestHelper.getChestBlockPositions(var4, var2);
            if (var10.isEmpty()) {
               var10 = List.of(var2.method_10062());
            }

            boolean var11 = false;

            for (class_2338 var13 : var10) {
               if (var9.isChestLocked(var4, var13)) {
                  var11 = true;
                  break;
               }
            }

            if (var11) {
               for (class_2338 var18 : var10) {
                  var9.unlockChest(var4, var18);
               }

               var4.method_8396(null, var2, class_3417.field_14627, class_3419.field_15245, 0.65F, 1.25F);
               var4.method_14199(
                  class_2398.field_11211, var2.method_10263() + 0.5, var2.method_10264() + 1.05, var2.method_10260() + 0.5, 8, 0.35, 0.2, 0.35, 0.02
               );
               var0.method_7353(class_2561.method_43470("§aСундук снова открыт для Бори"), true);
            } else {
               for (class_2338 var19 : var10) {
                  var9.lockChest(var4, var19);
               }

               var4.method_8396(null, var2, class_3417.field_14731, class_3419.field_15245, 0.75F, 1.05F);
               var4.method_14199(
                  class_2398.field_11251, var2.method_10263() + 0.5, var2.method_10264() + 1.05, var2.method_10260() + 0.5, 10, 0.3, 0.2, 0.3, 0.02
               );
               var0.method_7353(class_2561.method_43470("§cСундук закрыт для Бори — он не будет в него лазить"), true);

               for (BoryaEntity var20 : var4.method_8390(BoryaEntity.class, var0.method_5829().method_1014(32.0), var0x -> var0x != null && var0x.method_5805())) {
                  if (BoryaSmartChestHelper.isActive(var20)) {
                     BoryaSmartChestHelper.cancel(var20);
                  }

                  if (BoryaSmeltHelper.isSmeltingActive(var20)) {
                     BoryaSmeltHelper.cancelSmelt(var20);
                  }

                  if (AddonBoryaState.isOrderActive(var20, AddonBoryaState.Order.SORT_CHESTS)) {
                     AddonBoryaState.stopOrder(var20);
                  }
               }
            }

            BoryaPetNetwork.broadcastLockedChests(var4);
            BoryaEntity var17 = BoryaMultiplayerHelper.findOwnedBorya(var4, var0, 24.0);
            if (var17 != null && !BoryaCombatHelper.isUnavailable(var17) && !var17.method_6113()) {
               AddonSpeech.speakExact(
                  var17,
                  var11 ? "Хорошо, снова могу пользоваться этим сундуком!" : "Понял, этот сундук теперь только твой, в него не полезу!",
                  "спокойно",
                  var11 ? 9 : 4,
                  null,
                  var0.method_33571()
               );
            }

            return true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean canPhysicallyEnterBed(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         class_2680 var3 = var1.method_8320(var2);
         if (!(var3.method_26204() instanceof class_2244)) {
            return false;
         }

         class_2338 var4 = resolvePairedMultiBlock(var1, var2);
         return hasPhysicalAccessToBedFromPoint(var1, var0.method_23317(), var0.method_23318(), var0.method_23321(), var2, var2, var4, var0)
            ? true
            : var4 != null && hasPhysicalAccessToBedFromPoint(var1, var0.method_23317(), var0.method_23318(), var0.method_23321(), var4, var2, var4, var0);
      } else {
         return false;
      }
   }

   private static boolean hasPhysicalAccessToBedFromPoint(
      class_3218 var0, double var1, double var3, double var5, class_2338 var7, class_2338 var8, class_2338 var9, class_1297 var10
   ) {
      if (var7 != null && var0.method_8477(var7)) {
         double var11 = var7.method_10263() + 0.5;
         double var13 = var7.method_10260() + 0.5;
         double var15 = var1 - var11;
         double var17 = var5 - var13;
         double var19 = Math.abs(var3 - var7.method_10264());
         if (!(var15 * var15 + var17 * var17 > 9.9225) && !(var19 > 1.75)) {
            int var21 = (int)Math.floor(var1);
            int var22 = (int)Math.floor(var5);
            if (Math.abs(var21 - var7.method_10263()) <= 3 && Math.abs(var22 - var7.method_10260()) <= 3) {
               if (Math.abs(var21 - var7.method_10263()) == 1 && Math.abs(var22 - var7.method_10260()) == 1) {
                  class_2338 var23 = new class_2338(var21, var7.method_10264(), var7.method_10260());
                  class_2338 var24 = new class_2338(var7.method_10263(), var7.method_10264(), var22);
                  boolean var25 = isPassableForBedStep(var0, var23, var8, var9);
                  boolean var26 = isPassableForBedStep(var0, var24, var8, var9);
                  if (!var25 && !var26) {
                     return false;
                  }
               }

               class_243 var29 = new class_243(var1, var3 + 0.6, var5);
               class_243 var30 = new class_243(var11, var7.method_10264() + 0.55, var13);
               class_243 var31 = new class_243(var1, var3 + 1.15, var5);
               class_243 var32 = new class_243(var11, var7.method_10264() + 0.7, var13);
               boolean var27 = rayHitsBedOnly(var0, var29, var30, var8, var9, var10);
               boolean var28 = rayHitsBedOnly(var0, var31, var32, var8, var9, var10);
               return var27 && var28 ? true : var28 && !rayHitsSolidWallBlock(var0, var29, var30, var8, var9, var10);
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

   private static boolean rayHitsSolidWallBlock(class_3218 var0, class_243 var1, class_243 var2, class_2338 var3, class_2338 var4, class_1297 var5) {
      if (var1.method_1025(var2) < 0.04) {
         return false;
      } else {
         class_3965 var6 = var0.method_17742(new class_3959(var1, var2, class_3960.field_17558, class_242.field_1348, var5));
         if (var6.method_17783() == class_240.field_1333) {
            return false;
         } else {
            class_2338 var7 = var6.method_17777();
            if (!var7.equals(var3) && (var4 == null || !var7.equals(var4)) && !isNonBlockingForBedAccess(var0, var7, var3, var4)) {
               class_2680 var8 = var0.method_8320(var7);
               return var8.method_26234(var0, var7)
                  || var8.method_26204() instanceof class_2323
                  || var8.method_26204() instanceof class_2354
                  || var8.method_26204() instanceof class_2349
                  || var8.method_26204() instanceof class_2544;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean isNonBlockingForBedAccess(class_3218 var0, class_2338 var1, class_2338 var2, class_2338 var3) {
      if (var1 != null && var0.method_8477(var1)) {
         if (!var1.equals(var2) && (var3 == null || !var1.equals(var3))) {
            class_2680 var4 = var0.method_8320(var1);
            if (!var4.method_26215() && !var4.method_26220(var0, var1).method_1110()) {
               class_2248 var5 = var4.method_26204();
               return var5 instanceof class_2244
                  || var5 instanceof class_2577
                  || var5 instanceof class_2533
                  || var5 instanceof class_2231
                  || var5 instanceof class_2482
                  || var5 instanceof class_2510
                  || var5 instanceof class_2281
                  || var5 instanceof class_3708
                  || var5 instanceof class_3749
                  || var5 instanceof class_2527
                  || var5 instanceof class_2478
                  || var5 instanceof class_2488
                  || var5 instanceof class_2362
                  || var5 instanceof class_2304
                  || var5 instanceof class_2323 && Boolean.TRUE.equals(var4.method_11654(class_2323.field_10945))
                  || var5 instanceof class_2349 && Boolean.TRUE.equals(var4.method_11654(class_2349.field_11026));
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean canReachBedCloseFallback(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         if (Math.abs(var0.method_23318() - var2.method_10264()) > 1.75) {
            return false;
         }

         class_2338 var3 = resolvePairedMultiBlock(var1, var2);
         class_243 var4 = class_243.method_24953(var2);
         class_243 var5 = var3 != null ? class_243.method_24953(var3) : null;
         double var6 = var0.method_19538().method_1025(var4);
         double var8 = var5 != null ? var0.method_19538().method_1025(var5) : Double.MAX_VALUE;
         if (Math.min(var6, var8) > 10.24) {
            return false;
         }

         class_243 var10 = new class_243(var0.method_23317(), var0.method_23318() + 1.25, var0.method_23321());
         return var6 <= 10.24 && !rayHitsSolidWallBlock(var1, var10, var4.method_1031(0.0, 0.25, 0.0), var2, var3, var0)
            ? true
            : var5 != null && var8 <= 10.24 && !rayHitsSolidWallBlock(var1, var10, var5.method_1031(0.0, 0.25, 0.0), var2, var3, var0);
      } else {
         return false;
      }
   }

   public static boolean isPeacefulNeutralMob(class_1309 var0) {
      if (var0 == null) {
         return false;
      } else if (var0 instanceof class_1590 var3) {
         return !var3.method_29511() && var3.method_5968() == null && var3.method_6065() == null;
      } else if (var0 instanceof class_1560 var2) {
         return !var2.method_7028() && var2.method_5968() == null && var2.method_6065() == null;
      } else {
         return !(var0 instanceof class_4836 var1) ? false : var1.method_5968() == null && var1.method_6065() == null && !var1.method_6510();
      }
   }

   private static void grantLegacyMaxMineTorchPointIfNeeded() {
      try {
         if (MineProgress.уровень() != 10 || MineProgress.очки() > 0) {
            return;
         }

         String[] var0 = new String[]{"к2", "к3", "к4", "к5", "удача1", "удача2", "удача3", "сам", "находки", "факел"};
         int var1 = 0;

         for (String var5 : var0) {
            if (MineProgress.взят(var5)) {
               var1++;
            }
         }

         if (var1 >= 9 && var1 < var0.length) {
            MineProgress.плюсУровень();
         }
      } catch (Throwable var6) {
      }
   }

   private static boolean isPassableForBedStep(class_3218 var0, class_2338 var1, class_2338 var2, class_2338 var3) {
      if (!var0.method_8477(var1)) {
         return false;
      } else {
         return !var1.equals(var2) && (var3 == null || !var1.equals(var3))
            ? isNonBlockingForBedAccess(var0, var1, var2, var3) && isNonBlockingForBedAccess(var0, var1.method_10084(), var2, var3)
            : true;
      }
   }

   private static boolean rayHitsBedOnly(class_3218 var0, class_243 var1, class_243 var2, class_2338 var3, class_2338 var4, class_1297 var5) {
      if (var1.method_1025(var2) < 0.04) {
         return true;
      }

      class_3965 var6 = var0.method_17742(new class_3959(var1, var2, class_3960.field_17558, class_242.field_1348, var5));
      if (var6.method_17783() == class_240.field_1333) {
         return true;
      }

      class_2338 var7 = var6.method_17777();
      if (!var7.equals(var3) && (var4 == null || !var7.equals(var4))) {
         if (!isNonBlockingForBedAccess(var0, var7, var3, var4)) {
            return false;
         }

         class_243 var8 = var6.method_17784().method_1019(var2.method_1020(var1).method_1029().method_1021(0.35));
         if (var8.method_1025(var2) < 0.09) {
            return true;
         }

         class_3965 var9 = var0.method_17742(new class_3959(var8, var2, class_3960.field_17558, class_242.field_1348, var5));
         if (var9.method_17783() == class_240.field_1333) {
            return true;
         }

         class_2338 var10 = var9.method_17777();
         return var10.equals(var3) || var4 != null && var10.equals(var4) || isNonBlockingForBedAccess(var0, var10, var3, var4);
      } else {
         return true;
      }
   }

   public static void navigateToBedCleanly(BoryaEntity var0, class_3218 var1, class_2338 var2, double var3) {
      if (var0 != null && var1 != null && var2 != null) {
         safeTryOpenNearbyDoorOrGate(var0, var1);
         class_243 var5 = findBestStandableBedSpot(var0, var1, var2);
         if (var5 != null) {
            class_2338 var6 = class_2338.method_49638(var5);
            double var7 = var0.method_5649(var5.field_1352, var5.field_1351, var5.field_1350);
            if (var7 <= 16.0) {
               class_11 var9 = null;

               try {
                  var9 = var0.method_5942().method_6348(var6, 0);
               } catch (Throwable var11) {
               }

               if (var9 != null && var9.method_21655()) {
                  var0.stop();
                  var0.method_5942().method_6334(var9, var3);
                  return;
               }
            }

            navigateToWorkTarget(var0, var1, var6, var3);
         } else {
            navigateToWorkTarget(var0, var1, var2, var3);
         }
      }
   }

   private static class_243 findBestStandableBedSpot(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      class_2338 var3 = resolvePairedMultiBlock(var1, var2);
      class_2338[] var4 = var3 != null ? new class_2338[]{var2, var3} : new class_2338[]{var2};
      class_243 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (class_2338 var11 : var4) {
         for (int var12 = -1; var12 <= 1; var12++) {
            for (int var13 = -1; var13 <= 1; var13++) {
               if (var12 != 0 || var13 != 0) {
                  boolean var14 = var12 == 0 || var13 == 0;

                  for (int var15 = -1; var15 <= 1; var15++) {
                     class_2338 var16 = var11.method_10069(var12, var15, var13);
                     if (!var16.equals(var2) && (var3 == null || !var16.equals(var3)) && isStandableWorkTile(var1, var16)) {
                        double var17 = var16.method_10263() + 0.5;
                        double var19 = var16.method_10264();
                        double var21 = var16.method_10260() + 0.5;
                        if (hasPhysicalAccessToBedFromPoint(var1, var17, var19, var21, var11, var2, var3, var0)) {
                           double var23 = var0.method_5649(var17, var19, var21) + Math.abs(var15) * 3.0 + (var14 ? 0.0 : 2.0);
                           if (var23 < var6) {
                              var6 = var23;
                              var5 = new class_243(var17, var19, var21);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   private static void initWalkerGateReflection() {
      if (!walkerGateReflectInit) {
         walkerGateReflectInit = true;

         try {
            walkerOpenedField = WalkerEntity.class.getDeclaredField("opened");
            walkerOpenedField.setAccessible(true);
         } catch (Throwable var2) {
         }

         try {
            walkerCancelCloseMethod = WalkerEntity.class.getDeclaredMethod("неЗакрывать", class_2338.class);
            walkerCancelCloseMethod.setAccessible(true);
         } catch (Throwable var1) {
         }
      }
   }

   private static class_2338 getWalkerOpenedGate(BoryaEntity var0, class_3218 var1) {
      initWalkerGateReflection();
      if (walkerOpenedField != null && var0 != null && var1 != null) {
         try {
            if (walkerOpenedField.get(var0) instanceof class_2338 var3 && var1.method_8477(var3)) {
               class_2680 var4 = var1.method_8320(var3);
               if (var4.method_26204() instanceof class_2349 && Boolean.TRUE.equals(var4.method_11654(class_2349.field_11026))) {
                  return var3.method_10062();
               }
            }
         } catch (Throwable var5) {
         }

         return null;
      } else {
         return null;
      }
   }

   private static void clearWalkerOpenedGate(BoryaEntity var0, class_2338 var1) {
      initWalkerGateReflection();
      if (var0 != null && var1 != null) {
         if (walkerCancelCloseMethod != null) {
            try {
               walkerCancelCloseMethod.invoke(var0, var1);
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static boolean isOpenFenceGate(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         return var2.method_26204() instanceof class_2349 && Boolean.TRUE.equals(var2.method_11654(class_2349.field_11026));
      } else {
         return false;
      }
   }

   private static boolean isClosedFenceGate(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         return var2.method_26204() instanceof class_2349 && !Boolean.TRUE.equals(var2.method_11654(class_2349.field_11026));
      } else {
         return false;
      }
   }

   private static boolean isPlayerInGate(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         class_238 var2 = new class_238(var1).method_1009(0.35, 0.2, 0.35);

         for (class_3222 var4 : var0.method_18456()) {
            if (var4 != null && var4.method_5805() && !var4.method_7325() && var4.method_5829().method_994(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void keepAnimalsOutOfOpenGate(class_3218 var0, class_2338 var1, BoryaEntity var2) {
      if (var0 != null && var1 != null) {
         class_243 var3 = class_243.method_24955(var1);
         class_238 var4 = new class_238(var1).method_1009(4.5, 2.0, 4.5);

         for (class_1429 var6 : var0.method_8390(class_1429.class, var4, var0x -> var0x != null && var0x.method_5805())) {
            double var7 = var6.method_19538().method_1025(var3);
            if (var7 <= 16.0) {
               if (!var6.method_5942().method_6357()) {
                  class_243 var9 = var6.method_18798();
                  class_243 var10 = var3.method_1020(var6.method_19538());
                  double var11 = var9.field_1352 * var10.field_1352 + var9.field_1350 * var10.field_1350;
                  if (var7 <= 4.84 || var11 > 0.0) {
                     var6.method_5942().method_6340();
                  }
               }

               if (var7 <= 2.1) {
                  class_243 var14 = var6.method_19538().method_1020(var3);
                  double var15 = Math.hypot(var14.field_1352, var14.field_1350);
                  if (var15 > 0.08) {
                     double var12 = 0.09;
                     double var10001 = var14.field_1352 / var15 * var12;
                     double var10003 = var14.field_1350 / var15;
                     var6.method_18800(var10001, var6.method_18798().field_1351, var10003 * var12);
                  }
               }
            }
         }
      }
   }

   private static boolean isAdjacentHorizontal(class_2338 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_10264() == var1.method_10264()) {
         int var2 = Math.abs(var0.method_10263() - var1.method_10263()) + Math.abs(var0.method_10260() - var1.method_10260());
         return var2 == 1;
      } else {
         return false;
      }
   }

   private static void closeGateAndPair(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         long var3 = var1.method_8510();
         boolean var5 = false;
         class_238 var6 = new class_238(var2).method_1009(0.22, 0.05, 0.22);
         if (isOpenFenceGate(var1, var2) && !isPlayerInGate(var1, var2) && !var0.method_5829().method_994(var6)) {
            class_2680 var7 = var1.method_8320(var2);
            var1.method_8652(var2, (class_2680)var7.method_11657(class_2349.field_11026, Boolean.FALSE), 10);
            var1.method_8396(null, var2, class_3417.field_14861, class_3419.field_15245, 0.9F, 1.0F);
            clearWalkerOpenedGate(var0, var2);
            GATE_CLOSE_COOLDOWN.put(var2.method_10062(), var3 + 45L);
            var5 = true;
         }

         for (class_2350 var8 : class_2353.field_11062) {
            class_2338 var9 = var2.method_10093(var8);
            if (isOpenFenceGate(var1, var9) && !isPlayerInGate(var1, var9)) {
               class_238 var10 = new class_238(var9).method_1009(0.22, 0.05, 0.22);
               if (!var0.method_5829().method_994(var10)) {
                  class_2680 var11 = var1.method_8320(var9);
                  var1.method_8652(var9, (class_2680)var11.method_11657(class_2349.field_11026, Boolean.FALSE), 10);
                  var1.method_8396(null, var9, class_3417.field_14861, class_3419.field_15245, 0.85F, 1.0F);
                  clearWalkerOpenedGate(var0, var9);
                  GATE_CLOSE_COOLDOWN.put(var9.method_10062(), var3 + 45L);
                  var5 = true;
               }
            }
         }

         if (GATE_CLOSE_COOLDOWN.size() > 64) {
            GATE_CLOSE_COOLDOWN.entrySet().removeIf(var2x -> var3 >= var2x.getValue());
         }

         if (var5) {
            class_243 var13 = class_243.method_24953(var2);
            var0.method_5988().method_6230(var13.field_1352, var13.field_1351, var13.field_1350, 20.0F, 20.0F);
            var0.method_6104(class_1268.field_5808);
         }
      }
   }

   public static boolean shouldBlockWalkerGateOpen(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         class_2680 var3 = var1.method_8320(var2);
         if (!(var3.method_26204() instanceof class_2349)) {
            return false;
         }

         long var4 = var1.method_8510();
         if (Boolean.TRUE.equals(var3.method_11654(class_2349.field_11026))) {
            return true;
         }

         long var6 = GATE_CLOSE_COOLDOWN.getOrDefault(var2, 0L);
         if (var4 < var6) {
            return true;
         }

         long var8 = WALKER_GATE_OPEN_COOLDOWN.getOrDefault(var2, 0L);
         if (var4 < var8) {
            return true;
         }

         WALKER_GATE_OPEN_COOLDOWN.put(var2.method_10062(), var4 + 35L);
         if (WALKER_GATE_OPEN_COOLDOWN.size() > 64) {
            WALKER_GATE_OPEN_COOLDOWN.entrySet().removeIf(var2x -> var4 >= var2x.getValue());
         }

         rememberOpenedGate(var0, var2, var4);
         return false;
      } else {
         return false;
      }
   }

   public static boolean shouldHandoffWalkerGateClose(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         class_2680 var3 = var1.method_8320(var2);
         if (!(var3.method_26204() instanceof class_2349)) {
            return false;
         }

         long var4 = var1.method_8510();
         rememberOpenedGate(var0, var2, var4);
         CoreBugFixHooks.GateTracker var6 = GATE_TRACKERS.get(var0.method_5667());
         if (var6 == null || !var2.equals(var6.gatePos)) {
            CoreBugFixHooks.GateTracker var7 = new CoreBugFixHooks.GateTracker();
            var7.gatePos = var2.method_10062();
            var7.entryPos = var0.method_24515().method_10062();
            var7.insideTarget = null;
            var7.openedTick = var4;
            var7.expiresTick = var4 + 110L;
            var7.steppedIntoGate = var0.method_24515().equals(var2) || var0.method_5829().method_994(new class_238(var2).method_1014(0.25));
            var7.herdMode = false;
            GATE_TRACKERS.put(var0.method_5667(), var7);
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean shouldBlockUnrequestedBreak(BoryaEntity var0, class_3218 var1, class_2338 var2, class_2680 var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || var3.method_26215()) {
         return false;
      } else if (isPlayerPlacedBlock(var1, var2)) {
         return true;
      } else if (TargetedMineLogic.isProtectedHouseBlock(var1, var0, var2, false)) {
         return true;
      } else if (var1.method_8321(var2) != null) {
         return true;
      } else {
         return isBuiltOrArchitecturalState(var1, var2, var3)
            ? true
            : var3.method_26164(class_3481.field_15475) && (TargetedMineLogic.isNearHome(var0, var2) || isNearHouseStructureCached(var0, var1));
      }
   }

   private static void rememberOpenedGate(BoryaEntity var0, class_2338 var1, long var2) {
      if (var0 != null && var1 != null) {
         Map var4 = RECENT_OPENED_GATES.computeIfAbsent(var0.method_5667(), var0x -> new ConcurrentHashMap<>());
         var4.put(var1.method_10062(), new long[]{var2, var2 + 400L});
         if (var4.size() > 8) {
            var4.entrySet().removeIf(var2x -> var2 > ((long[])var2x.getValue())[1]);
         }
      }
   }

   public static boolean openAndTrackGate(BoryaEntity var0, class_3218 var1, class_2338 var2, class_243 var3) {
      if (var0 != null && var1 != null && var2 != null && var1.method_8477(var2)) {
         class_2680 var4 = var1.method_8320(var2);
         if (!(var4.method_26204() instanceof class_2349)) {
            return false;
         }

         long var5 = var1.method_8510();
         boolean var7 = !Boolean.TRUE.equals(var4.method_11654(class_2349.field_11026));
         if (var7 && var3 == null) {
            long var8 = GATE_CLOSE_COOLDOWN.getOrDefault(var2, 0L);
            if (var5 < var8) {
               return false;
            }
         }

         keepAnimalsOutOfOpenGate(var1, var2, var0);
         if (var7) {
            class_243 var10 = class_243.method_24953(var2);
            var0.method_5988().method_6230(var10.field_1352, var10.field_1351, var10.field_1350, 20.0F, 20.0F);
            var0.method_6104(class_1268.field_5808);
            var1.method_8652(var2, (class_2680)var4.method_11657(class_2349.field_11026, Boolean.TRUE), 10);
            var1.method_8396(null, var2, class_3417.field_14766, class_3419.field_15245, 0.9F, 1.0F);
         }

         rememberOpenedGate(var0, var2, var5);
         CoreBugFixHooks.GateTracker var11 = new CoreBugFixHooks.GateTracker();
         var11.gatePos = var2.method_10062();
         var11.entryPos = var0.method_24515().method_10062();
         var11.insideTarget = var3;
         var11.openedTick = var5;
         var11.expiresTick = var5 + 110L;
         var11.steppedIntoGate = var0.method_24515().equals(var2);
         var11.herdMode = var3 != null;
         GATE_TRACKERS.put(var0.method_5667(), var11);
         return true;
      } else {
         return false;
      }
   }

   public static boolean safeTryOpenNearbyDoorOrGate(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб()) {
         long var2 = var1.method_8510();
         class_2338 var4 = var0.method_24515();

         for (int var5 = -1; var5 <= 1; var5++) {
            for (int var6 = -1; var6 <= 1; var6++) {
               for (int var7 = 0; var7 <= 1; var7++) {
                  class_2338 var8 = var4.method_10069(var5, var7, var6);
                  if (var1.method_8477(var8)) {
                     class_2680 var9 = var1.method_8320(var8);
                     class_2248 var10 = var9.method_26204();
                     if (var10 instanceof class_2323 var11) {
                        if (var11.method_51169().comp_1471() && !Boolean.TRUE.equals(var9.method_11654(class_2323.field_10945))) {
                           var11.method_10033(var0, var1, var9, var8, true);
                           BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                           return true;
                        }
                     } else if (var10 instanceof class_2349
                        && !Boolean.TRUE.equals(var9.method_11654(class_2349.field_11026))
                        && var2 >= GATE_CLOSE_COOLDOWN.getOrDefault(var8, 0L)
                        && openAndTrackGate(var0, var1, var8, null)) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean safeTryOpenNearbyDoorOnly(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб()) {
         class_2338 var2 = var0.method_24515();

         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -1; var4 <= 1; var4++) {
               for (int var5 = 0; var5 <= 1; var5++) {
                  class_2338 var6 = var2.method_10069(var3, var5, var4);
                  if (var1.method_8477(var6)) {
                     class_2680 var7 = var1.method_8320(var6);
                     if (var7.method_26204() instanceof class_2323 var8
                        && var8.method_51169().comp_1471()
                        && !Boolean.TRUE.equals(var7.method_11654(class_2323.field_10945))) {
                        var8.method_10033(var0, var1, var7, var6, true);
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static class_2338 findOverlappingOpenGate(BoryaEntity var0, class_3218 var1) {
      class_2338 var2 = var0.method_24515();
      if (isOpenFenceGate(var1, var2)) {
         return var2.method_10062();
      }

      class_238 var3 = var0.method_5829().method_1009(0.1, 0.0, 0.1);
      int var4 = class_3532.method_15357(var3.field_1323);
      int var5 = class_3532.method_15357(var3.field_1320);
      int var6 = class_3532.method_15357(var3.field_1321);
      int var7 = class_3532.method_15357(var3.field_1324);
      int var8 = var2.method_10264();
      class_2339 var9 = new class_2339();

      for (int var10 = var4; var10 <= var5; var10++) {
         for (int var11 = var6; var11 <= var7; var11++) {
            var9.method_10103(var10, var8, var11);
            if (isOpenFenceGate(var1, var9)) {
               return var9.method_10062();
            }
         }
      }

      return null;
   }

   public static void tickSmartFenceGateGuard(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.method_6113()) {
         long var2 = var1.method_8510();
         UUID var4 = var0.method_5667();
         CoreBugFixHooks.GateTracker var5 = GATE_TRACKERS.get(var4);
         boolean var6 = Math.abs(var0.method_23317() - var0.field_6014) > 0.01 || Math.abs(var0.method_23321() - var0.field_5969) > 0.01;
         class_2338 var7 = var0.method_24515();
         class_2338 var8 = null;
         if (var5 != null || (var6 ? var2 % 3L == 0L : var2 % 12L == 0L)) {
            var8 = findOverlappingOpenGate(var0, var1);
            if (var8 == null) {
               class_2338 var9 = getWalkerOpenedGate(var0, var1);
               if (var9 != null) {
                  var8 = var9;
               }
            }
         }

         if (var8 != null && (var5 == null || !var8.equals(var5.gatePos))) {
            if (var5 != null && var5.gatePos != null && isAdjacentHorizontal(var5.gatePos, var8)) {
               rememberOpenedGate(var0, var8, var2);
               var5.steppedIntoGate = true;
               if (var2 + 45L > var5.expiresTick) {
                  var5.expiresTick = var2 + 50L;
               }
            } else {
               if (var5 != null && var5.gatePos != null && isOpenFenceGate(var1, var5.gatePos)) {
                  class_238 var28 = new class_238(var5.gatePos).method_1014(0.25);
                  if (!var0.method_5829().method_994(var28) && !isPlayerInGate(var1, var5.gatePos)) {
                     closeGateAndPair(var0, var1, var5.gatePos);
                  }
               }

               rememberOpenedGate(var0, var8, var2);
               CoreBugFixHooks.GateTracker var29 = new CoreBugFixHooks.GateTracker();
               var29.gatePos = var8;
               var29.entryPos = var7.method_10062();
               var29.insideTarget = null;
               var29.openedTick = var2;
               var29.expiresTick = var2 + 120L;
               var29.steppedIntoGate = var7.equals(var8) || var0.method_5829().method_994(new class_238(var8).method_1014(0.12));
               var29.herdMode = false;
               GATE_TRACKERS.put(var4, var29);
               var5 = var29;
            }
         }

         if (var5 != null) {
            if (var5.gatePos != null && isOpenFenceGate(var1, var5.gatePos)) {
               if (var2 % 4L == 0L) {
                  keepAnimalsOutOfOpenGate(var1, var5.gatePos, var0);
               }

               class_238 var30 = new class_238(var5.gatePos).method_1009(0.18, 0.05, 0.18);
               boolean var10 = var0.method_5829().method_994(var30);
               if (!var10) {
                  for (class_2350 var12 : class_2353.field_11062) {
                     class_2338 var13 = var5.gatePos.method_10093(var12);
                     if (isOpenFenceGate(var1, var13) && var0.method_5829().method_994(new class_238(var13).method_1009(0.18, 0.05, 0.18))) {
                        var10 = true;
                        break;
                     }
                  }
               }

               if (!var10 && !var7.equals(var5.gatePos)) {
                  double var33 = var5.gatePos.method_10263() + 0.5;
                  double var36 = var5.gatePos.method_10260() + 0.5;
                  double var15 = Math.hypot(var0.method_23317() - var33, var0.method_23321() - var36);
                  long var17 = var2 - var5.openedTick;
                  boolean var19 = false;
                  if (var5.entryPos != null && !var5.entryPos.equals(var5.gatePos)) {
                     double var20 = var5.entryPos.method_10263() + 0.5 - var33;
                     double var22 = var5.entryPos.method_10260() + 0.5 - var36;
                     double var24 = var0.method_23317() - var33;
                     double var26 = var0.method_23321() - var36;
                     var19 = var20 * var24 + var22 * var26 < -0.15;
                  }

                  boolean var41 = var19 && var15 >= 1.45
                     || var5.steppedIntoGate && !var19 && var17 >= 35L && var15 >= 2.05
                     || !var5.steppedIntoGate && !var19 && var17 >= 40L && var15 >= 3.4
                     || var2 >= var5.expiresTick && var15 >= 1.95;
                  if (var41 && !isPlayerInGate(var1, var5.gatePos)) {
                     closeGateAndPair(var0, var1, var5.gatePos);
                     GATE_TRACKERS.remove(var4);
                  }
               } else {
                  var5.steppedIntoGate = true;
                  if (var2 + 35L > var5.expiresTick) {
                     var5.expiresTick = var2 + 45L;
                  }
               }
            } else {
               GATE_TRACKERS.remove(var4);
            }
         }

         if (var2 % 10L == 0L) {
            Map var31 = RECENT_OPENED_GATES.get(var4);
            if (var31 != null && !var31.isEmpty()) {
               class_2338 var32 = GATE_TRACKERS.get(var4) != null ? GATE_TRACKERS.get(var4).gatePos : null;
               Iterator var34 = var31.entrySet().iterator();

               while (var34.hasNext()) {
                  Entry var35 = (Entry)var34.next();
                  class_2338 var37 = (class_2338)var35.getKey();
                  long[] var14 = (long[])var35.getValue();
                  long var38 = var14[0];
                  long var39 = var14[1];
                  if (var37 == null || var2 > var39 || !var1.method_8477(var37) || !isOpenFenceGate(var1, var37)) {
                     var34.remove();
                  } else if (!var37.equals(var32) && var2 - var38 >= 30L) {
                     double var40 = Math.hypot(var0.method_23317() - (var37.method_10263() + 0.5), var0.method_23321() - (var37.method_10260() + 0.5));
                     class_238 var21 = new class_238(var37).method_1009(0.1, 0.05, 0.1);
                     if (var40 >= 1.75 && var40 <= 16.0 && !var0.method_5829().method_994(var21) && !isPlayerInGate(var1, var37)) {
                        closeGateAndPair(var0, var1, var37);
                        var34.remove();
                     }
                  }
               }
            }
         }
      }
   }

   public static void navigateToWorkTarget(BoryaEntity var0, class_3218 var1, class_2338 var2, double var3) {
      if (var0 != null && var1 != null && var2 != null) {
         long var5 = var1.method_8510();
         UUID var7 = var0.method_5667();
         class_243 var8 = findAdjacentStandablePos(var0, var2);
         class_2338 var9 = class_2338.method_49638(var8);
         CoreBugFixHooks.GateTracker var10 = GATE_TRACKERS.get(var7);
         if (var10 != null && var10.gatePos != null && isOpenFenceGate(var1, var10.gatePos)) {
            if (var5 % 4L == 0L) {
               keepAnimalsOutOfOpenGate(var1, var10.gatePos, var0);
            }

            if (var10.insideTarget == null) {
               var10.insideTarget = computeGateInsideTarget(var1, var10.gatePos, var8);
            }

            class_238 var11 = new class_238(var10.gatePos).method_1009(0.08, 0.05, 0.08);
            double var12 = Math.hypot(var0.method_23317() - (var10.gatePos.method_10263() + 0.5), var0.method_23321() - (var10.gatePos.method_10260() + 0.5));
            if (var0.method_5829().method_994(var11) || !(var12 >= 0.88) || !isSameSideAsPoint(var10.gatePos, var0.method_19538(), var10.insideTarget)) {
               var0.stop();
               if (var5 % 4L == 0L || var0.method_5942().method_6357()) {
                  var0.method_5942()
                     .method_6337(var10.insideTarget.field_1352, var10.insideTarget.field_1351, var10.insideTarget.field_1350, Math.max(var3, 1.15));
               }

               if (var0.method_5829().method_994(var11)) {
                  class_243 var28 = var10.insideTarget.method_1020(var0.method_19538());
                  double var29 = Math.hypot(var28.field_1352, var28.field_1350);
                  if (var29 > 0.1) {
                     double var10001 = var28.field_1352 / var29 * 0.22;
                     double var10003 = var28.field_1350 / var29;
                     var0.method_18800(var10001, var0.method_18798().field_1351, var10003 * 0.22);
                  }
               }

               return;
            }

            if (!isPlayerInGate(var1, var10.gatePos)) {
               closeGateAndPair(var0, var1, var10.gatePos);
               GATE_TRACKERS.remove(var7);
            }
         }

         if (var0.method_5799()) {
            class_2338 var25 = findNearestDryLandSpot(var1, var0.method_24515(), var8);
            if (var25 != null) {
               var0.stop();
               var0.method_5942().method_6337(var25.method_10263() + 0.5, var25.method_10264(), var25.method_10260() + 0.5, Math.max(var3, 1.15));
               return;
            }
         }

         safeTryOpenNearbyDoorOnly(var0, var1);
         class_11 var26 = null;

         try {
            var26 = var0.method_5942().method_6348(var9, 0);
            if ((var26 == null || !var26.method_21655()) && var0.method_5707(var8) > 5.0) {
               var26 = var0.method_5942().method_6348(var9, 1);
            }
         } catch (Throwable var24) {
         }

         boolean var27 = var26 != null && var26.method_21655();
         if (var27) {
            var0.stop();
            var0.method_5942().method_6334(var26, var3);
         } else {
            class_2338 var13 = findBestClosedPenGate(var0, var1, var8);
            if (var13 == null) {
               safeTryOpenNearbyDoorOrGate(var0, var1);
               var0.method_5942().method_6340();
               var0.sendTo(var9);
            } else {
               class_243 var14 = class_243.method_24953(var13);
               double var15 = var0.method_5707(var14);
               double var17 = Math.abs(var0.method_23318() - var13.method_10264());
               if (var15 <= 3.6 && var17 <= 1.35) {
                  class_243 var30 = computeGateInsideTarget(var1, var13, var8);
                  openAndTrackGate(var0, var1, var13, var30);
                  var0.stop();
                  var0.method_5942().method_6337(var30.field_1352, var30.field_1351, var30.field_1350, Math.max(var3, 1.16));
               } else {
                  class_243 var19 = computeGateApproachTarget(var1, var13, var0.method_19538());
                  class_2338 var20 = class_2338.method_49638(var19);
                  class_11 var21 = null;

                  try {
                     var21 = var0.method_5942().method_6348(var20, 0);
                     if ((var21 == null || !var21.method_21655()) && var0.method_5707(var19) > 5.0) {
                        var21 = var0.method_5942().method_6348(var20, 1);
                     }
                  } catch (Throwable var23) {
                  }

                  if (var21 != null && var21.method_21655()) {
                     var0.stop();
                     var0.method_5942().method_6334(var21, Math.max(var3, 1.14));
                  } else {
                     var0.method_5942().method_6340();
                     var0.sendTo(var20);
                  }
               }
            }
         }
      }
   }

   private static class_2338 findBestClosedPenGate(BoryaEntity var0, class_3218 var1, class_243 var2) {
      class_243 var3 = new class_243(var0.method_23317(), var0.method_23318() + 0.55, var0.method_23321());
      class_243 var4 = new class_243(var2.field_1352, var2.field_1351 + 0.55, var2.field_1350);
      class_3965 var5 = var1.method_17742(new class_3959(var3, var4, class_3960.field_17558, class_242.field_1348, var0));
      boolean var6 = false;
      if (var5.method_17783() == class_240.field_1332) {
         class_2248 var7 = var1.method_8320(var5.method_17777()).method_26204();
         var6 = var7 instanceof class_2354 || var7 instanceof class_2349 || var7 instanceof class_2544;
      }

      if (!var6) {
         return null;
      }

      class_2338 var29 = var0.method_24515();
      long var8 = var1.method_8510();
      double var10 = Math.hypot(var2.field_1352 - var0.method_23317(), var2.field_1350 - var0.method_23321());
      class_2338 var12 = null;
      double var13 = Double.MAX_VALUE;
      class_2339 var15 = new class_2339();

      for (int var16 = -6; var16 <= 6; var16++) {
         for (int var17 = -6; var17 <= 6; var17++) {
            for (int var18 = -2; var18 <= 2; var18++) {
               var15.method_10103(var29.method_10263() + var16, var29.method_10264() + var18, var29.method_10260() + var17);
               if (var1.method_8477(var15) && isClosedFenceGate(var1, var15) && var8 >= GATE_CLOSE_COOLDOWN.getOrDefault(var15, 0L)) {
                  double var19 = var15.method_10263() + 0.5;
                  double var21 = var15.method_10260() + 0.5;
                  double var23 = Math.hypot(var0.method_23317() - var19, var0.method_23321() - var21);
                  double var25 = Math.hypot(var2.field_1352 - var19, var2.field_1350 - var21);
                  if (!(var23 + var25 > var10 + 10.0)) {
                     double var27 = var23 * 1.15 + var25 * 0.65 + Math.abs(var18) * 2.5;
                     if (var27 < var13) {
                        var13 = var27;
                        var12 = var15.method_10062();
                     }
                  }
               }
            }
         }
      }

      return var12;
   }

   private static class_2338 findNearestDryLandSpot(class_3218 var0, class_2338 var1, class_243 var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;
      class_2339 var6 = new class_2339();

      for (int var7 = -5; var7 <= 5; var7++) {
         for (int var8 = -5; var8 <= 5; var8++) {
            for (int var9 = 0; var9 <= 2; var9++) {
               var6.method_10103(var1.method_10263() + var7, var1.method_10264() + var9, var1.method_10260() + var8);
               if (isStandableWorkTile(var0, var6)) {
                  double var10 = var6.method_10262(var1);
                  double var12 = Math.hypot(var6.method_10263() + 0.5 - var2.field_1352, var6.method_10260() + 0.5 - var2.field_1350);
                  double var14 = var10 * 2.0 + var12 * 0.35;
                  if (var14 < var4) {
                     var4 = var14;
                     var3 = var6.method_10062();
                  }
               }
            }
         }
      }

      return var3;
   }

   public static boolean hasClearPenAccessToEntity(BoryaEntity var0, class_3218 var1, class_1297 var2) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805()) {
         class_2338 var3 = var0.method_24515();
         if (var1.method_8477(var3) && var1.method_8320(var3).method_26204() instanceof class_2349) {
            return false;
         }

         CoreBugFixHooks.GateTracker var4 = GATE_TRACKERS.get(var0.method_5667());
         if (var4 != null && var4.gatePos != null && isOpenFenceGate(var1, var4.gatePos)) {
            return false;
         }

         class_243 var5 = new class_243(var0.method_23317(), var0.method_23318() + 0.55, var0.method_23321());
         class_243 var6 = new class_243(var2.method_23317(), var2.method_23318() + Math.min(0.55, var2.method_17682() * 0.55), var2.method_23321());
         if (var5.method_1025(var6) < 0.04) {
            return true;
         }

         class_3965 var7 = var1.method_17742(new class_3959(var5, var6, class_3960.field_17558, class_242.field_1348, var0));
         return var7.method_17783() == class_240.field_1333;
      } else {
         return false;
      }
   }

   public static boolean tickHerdGateEntry(BoryaEntity var0, class_3218 var1, class_1297 var2) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805()) {
         long var3 = var1.method_8510();
         UUID var5 = var0.method_5667();
         CoreBugFixHooks.GateTracker var6 = GATE_TRACKERS.get(var5);
         if (var6 != null && var6.gatePos != null && isOpenFenceGate(var1, var6.gatePos)) {
            keepAnimalsOutOfOpenGate(var1, var6.gatePos, var0);
            if (var6.insideTarget == null) {
               var6.insideTarget = computeGateInsideTarget(var1, var6.gatePos, var2.method_19538());
            }

            class_238 var25 = new class_238(var6.gatePos).method_1009(0.08, 0.05, 0.08);
            double var26 = var6.gatePos.method_10263() + 0.5;
            double var29 = var6.gatePos.method_10260() + 0.5;
            double var31 = Math.hypot(var0.method_23317() - var26, var0.method_23321() - var29);
            boolean var32 = !var0.method_5829().method_994(var25) && var31 >= 0.92 && isSameSideAsPoint(var6.gatePos, var0.method_19538(), var6.insideTarget);
            if (var32 && !isPlayerInGate(var1, var6.gatePos)) {
               closeGateAndPair(var0, var1, var6.gatePos);
               GATE_TRACKERS.remove(var5);
               var0.method_5942().method_6340();
               return false;
            }

            var0.stop();
            if (var3 % 4L == 0L || var0.method_5942().method_6357()) {
               var0.method_5942().method_6337(var6.insideTarget.field_1352, var6.insideTarget.field_1351, var6.insideTarget.field_1350, 1.18);
            }

            if (var0.method_5829().method_994(var25)) {
               class_243 var33 = var6.insideTarget.method_1020(var0.method_19538());
               double var34 = Math.hypot(var33.field_1352, var33.field_1350);
               if (var34 > 0.1) {
                  double var10001 = var33.field_1352 / var34 * 0.22;
                  double var10003 = var33.field_1350 / var34;
                  var0.method_18800(var10001, var0.method_18798().field_1351, var10003 * 0.22);
               }
            }

            return true;
         } else {
            class_2338 var7 = var0.method_24515();
            class_2339 var8 = new class_2339();

            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var10 = -1; var10 <= 1; var10++) {
                  var8.method_10103(var7.method_10263() + var9, var7.method_10264(), var7.method_10260() + var10);
                  if (isOpenFenceGate(var1, var8)) {
                     class_238 var11 = new class_238(var8).method_1009(0.08, 0.05, 0.08);
                     if (!var0.method_5829().method_994(var11)
                        && !isPlayerInGate(var1, var8)
                        && isSameSideAsPoint(var8, var0.method_19538(), var2.method_19538())) {
                        closeGateAndPair(var0, var1, var8.method_10062());
                        return true;
                     }
                  }
               }
            }

            class_243 var27 = new class_243(var0.method_23317(), var0.method_23318() + 0.55, var0.method_23321());
            class_243 var28 = new class_243(var2.method_23317(), var2.method_23318() + Math.min(0.55, var2.method_17682() * 0.55), var2.method_23321());
            class_3965 var30 = var1.method_17742(new class_3959(var27, var28, class_3960.field_17558, class_242.field_1348, var0));
            if (var30.method_17783() == class_240.field_1333) {
               return false;
            }

            class_2248 var12 = var1.method_8320(var30.method_17777()).method_26204();
            boolean var13 = var12 instanceof class_2354 || var12 instanceof class_2349 || var12 instanceof class_2544;
            if (!var13) {
               return false;
            }

            class_2338 var14 = findBestPenGate(var0, var1, var2.method_19538());
            if (var14 == null) {
               return false;
            }

            class_243 var15 = class_243.method_24953(var14);
            double var16 = var0.method_5707(var15);
            double var18 = Math.abs(var0.method_23318() - var14.method_10264());
            if (var16 <= 3.1 && var18 <= 1.25) {
               class_243 var35 = computeGateInsideTarget(var1, var14, var2.method_19538());
               openAndTrackGate(var0, var1, var14, var35);
               var0.stop();
               var0.method_5942().method_6337(var35.field_1352, var35.field_1351, var35.field_1350, 1.18);
               return true;
            }

            if (var3 % 8L == 0L || var0.method_5942().method_6357()) {
               class_243 var20 = computeGateApproachTarget(var1, var14, var0.method_19538());
               class_2338 var21 = class_2338.method_49638(var20);
               class_11 var22 = null;

               try {
                  var22 = var0.method_5942().method_6348(var21, 0);
                  if ((var22 == null || !var22.method_21655()) && var0.method_5707(var20) > 5.0) {
                     var22 = var0.method_5942().method_6348(var21, 1);
                  }
               } catch (Throwable var24) {
               }

               if (var22 != null && var22.method_21655()) {
                  var0.stop();
                  var0.method_5942().method_6334(var22, 1.14);
               } else {
                  var0.method_5942().method_6340();
                  var0.sendTo(var21);
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static class_2338 findBestPenGate(BoryaEntity var0, class_3218 var1, class_243 var2) {
      class_2338 var3 = var0.method_24515();
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;
      class_2339 var7 = new class_2339();

      for (int var8 = -10; var8 <= 10; var8++) {
         for (int var9 = -10; var9 <= 10; var9++) {
            for (int var10 = -2; var10 <= 2; var10++) {
               var7.method_10103(var3.method_10263() + var8, var3.method_10264() + var10, var3.method_10260() + var9);
               if (var1.method_8477(var7)) {
                  class_2680 var11 = var1.method_8320(var7);
                  if (var11.method_26204() instanceof class_2349) {
                     double var12 = var7.method_10263() + 0.5;
                     double var14 = var7.method_10264();
                     double var16 = var7.method_10260() + 0.5;
                     double var18 = Math.hypot(var0.method_23317() - var12, var0.method_23321() - var16);
                     double var20 = Math.hypot(var2.field_1352 - var12, var2.field_1350 - var16);
                     double var22 = var18 + var20 * 0.75 + Math.abs(var10) * 2.5;
                     if (var22 < var5) {
                        var5 = var22;
                        var4 = var7.method_10062();
                     }
                  }
               }
            }
         }
      }

      return var4;
   }

   private static class_243 computeGateInsideTarget(class_3218 var0, class_2338 var1, class_243 var2) {
      class_2680 var3 = var0.method_8320(var1);
      class_2350 var4 = var3.method_26204() instanceof class_2349 && var3.method_28498(class_2349.field_11177)
         ? (class_2350)var3.method_11654(class_2349.field_11177)
         : class_2350.field_11043;
      class_2350 var5 = var4.method_10153();
      class_2338 var6 = var1.method_10093(var4);
      class_2338 var7 = var1.method_10093(var5);
      double var8 = class_243.method_24953(var6).method_1025(var2);
      double var10 = class_243.method_24953(var7).method_1025(var2);
      class_2350 var12 = var8 <= var10 ? var4 : var5;
      class_2338 var13 = var1.method_10079(var12, 2);
      if (isStandableWorkTile(var0, var13)) {
         return new class_243(
            var1.method_10263() + 0.5 + var12.method_10148() * 1.55, var13.method_10264(), var1.method_10260() + 0.5 + var12.method_10165() * 1.55
         );
      }

      class_2338 var14 = var1.method_10093(var12);
      return new class_243(
         var1.method_10263() + 0.5 + var12.method_10148() * 1.15, var14.method_10264(), var1.method_10260() + 0.5 + var12.method_10165() * 1.15
      );
   }

   private static class_243 computeGateApproachTarget(class_3218 var0, class_2338 var1, class_243 var2) {
      class_2680 var3 = var0.method_8320(var1);
      class_2350 var4 = var3.method_26204() instanceof class_2349 && var3.method_28498(class_2349.field_11177)
         ? (class_2350)var3.method_11654(class_2349.field_11177)
         : class_2350.field_11043;
      class_2350 var5 = var4.method_10153();
      class_2338 var6 = var1.method_10093(var4);
      class_2338 var7 = var1.method_10093(var5);
      double var8 = class_243.method_24953(var6).method_1025(var2);
      double var10 = class_243.method_24953(var7).method_1025(var2);
      class_2338 var12 = var8 <= var10 ? var6 : var7;
      if (isStandableWorkTile(var0, var12)) {
         return class_243.method_24955(var12);
      }

      class_2338 var13 = var12 == var6 ? var7 : var6;
      return isStandableWorkTile(var0, var13) ? class_243.method_24955(var13) : class_243.method_24955(var1);
   }

   private static boolean isSameSideAsPoint(class_2338 var0, class_243 var1, class_243 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         double var3 = var0.method_10263() + 0.5;
         double var5 = var0.method_10260() + 0.5;
         double var7 = var1.field_1352 - var3;
         double var9 = var1.field_1350 - var5;
         double var11 = var2.field_1352 - var3;
         double var13 = var2.field_1350 - var5;
         return var7 * var11 + var9 * var13 > 0.1;
      } else {
         return false;
      }
   }

   public static boolean isPlayerPlacedBlock(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         Set var2 = PLAYER_PLACED_BLOCKS.get(var0.method_27983().method_29177().toString());
         return var2 != null && var2.contains(var1.method_10063());
      } else {
         return false;
      }
   }

   public static void recordPlayerBlockPlace(class_3218 var0, class_1657 var1, class_2338 var2) {
      if (var0 != null && var1 != null) {
         if (var2 != null) {
            String var3 = var0.method_27983().method_29177().toString();
            Set var4 = PLAYER_PLACED_BLOCKS.computeIfAbsent(var3, var0x -> ConcurrentHashMap.newKeySet());
            if (var4.size() > 8192) {
               var4.clear();
            }

            var4.add(var2.method_10063());
         }

         long var9 = var0.method_8510();
         CoreBugFixHooks.PlayerActivity var5 = PLAYER_ACTIVITY.computeIfAbsent(var1.method_5667(), var0x -> new CoreBugFixHooks.PlayerActivity());
         synchronized (var5) {
            var5.placeTicks.addLast(var9);
            var5.lastPlaceTick = var9;
            pruneActivityWindow(var5, var9);
         }
      }
   }

   public static void recordPlayerBlockBreak(class_3218 var0, class_1657 var1, class_2338 var2) {
      if (var0 != null && var1 != null) {
         long var3 = var0.method_8510();
         CoreBugFixHooks.PlayerActivity var5 = PLAYER_ACTIVITY.computeIfAbsent(var1.method_5667(), var0x -> new CoreBugFixHooks.PlayerActivity());
         synchronized (var5) {
            var5.breakTicks.addLast(var3);
            var5.lastBreakTick = var3;
            pruneActivityWindow(var5, var3);
         }
      }
   }

   private static void pruneActivityWindow(CoreBugFixHooks.PlayerActivity var0, long var1) {
      long var3 = var1 - 240L;

      while (!var0.placeTicks.isEmpty() && var0.placeTicks.peekFirst() < var3) {
         var0.placeTicks.removeFirst();
      }

      while (!var0.breakTicks.isEmpty() && var0.breakTicks.peekFirst() < var3) {
         var0.breakTicks.removeFirst();
      }

      while (var0.placeTicks.size() > 64) {
         var0.placeTicks.removeFirst();
      }

      while (var0.breakTicks.size() > 64) {
         var0.breakTicks.removeFirst();
      }
   }

   public static void tickPlayerMotionTracking(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.method_8510();
         if (var2 % 10L == 0L) {
            for (class_3222 var5 : var1.method_18456()) {
               if (var5 != null && !var5.method_7325() && var5.method_5805()) {
                  CoreBugFixHooks.PlayerActivity var6 = PLAYER_ACTIVITY.computeIfAbsent(var5.method_5667(), var0x -> new CoreBugFixHooks.PlayerActivity());
                  synchronized (var6) {
                     if (var6.lastSampleGameTick != var2) {
                        if (var2 - var6.lastSampleGameTick > 60L) {
                           var6.sampleCount = 0;
                           var6.sampleHead = 0;
                        }

                        var6.lastSampleGameTick = var2;
                        var6.sampleX[var6.sampleHead] = var5.method_23317();
                        var6.sampleZ[var6.sampleHead] = var5.method_23321();
                        var6.sampleTick[var6.sampleHead] = var2;
                        var6.sampleHead = (var6.sampleHead + 1) % var6.sampleX.length;
                        if (var6.sampleCount < var6.sampleX.length) {
                           var6.sampleCount++;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean isPlayerActivelyTraveling(class_1657 var0) {
      if (var0 == null || !var0.method_5805() || var0.method_6113() || var0.method_7325()) {
         return false;
      }

      if (var0.method_5715()) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var1 = PLAYER_ACTIVITY.get(var0.method_5667());
      if (var1 == null) {
         class_243 var17 = var0.method_18798();
         double var3 = var17.field_1352 * var17.field_1352 + var17.field_1350 * var17.field_1350;
         return var0.method_5624() && var3 > 0.015;
      }

      long var2 = var0.method_37908().method_8510();
      synchronized (var1) {
         if (var1.sampleCount >= 3 && var2 - var1.lastSampleGameTick <= 40L) {
            int var5 = (var1.sampleHead + var1.sampleX.length - 1) % var1.sampleX.length;
            int var6 = (var1.sampleHead + var1.sampleX.length - 2) % var1.sampleX.length;
            int var7 = var1.sampleCount < var1.sampleX.length ? 0 : var1.sampleHead;
            double var8 = Math.hypot(var0.method_23317() - var1.sampleX[var6], var0.method_23321() - var1.sampleZ[var6]);
            double var10 = Math.hypot(var0.method_23317() - var1.sampleX[var5], var0.method_23321() - var1.sampleZ[var5]);
            double var12 = Math.hypot(var0.method_23317() - var1.sampleX[var7], var0.method_23321() - var1.sampleZ[var7]);
            boolean var14 = var8 >= 1.6 || var10 >= 0.65 || var0.method_5624();
            return var14 && var12 >= 5.5;
         } else {
            return false;
         }
      }
   }

   public static boolean isPlayerActivelyBreakingBlocks(class_1657 var0, long var1) {
      if (var0 == null) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var3 = PLAYER_ACTIVITY.get(var0.method_5667());
      if (var3 == null) {
         return false;
      }

      synchronized (var3) {
         pruneActivityWindow(var3, var1);
         int var5 = var3.breakTicks.size();
         int var6 = var3.placeTicks.size();
         if (var5 == 0) {
            return false;
         } else {
            return var1 - var3.lastBreakTick <= 120L && var5 >= var6 ? true : var5 >= 2 && var5 > var6;
         }
      }
   }

   public static boolean isPlayerActivelyBuildingBlocks(class_1657 var0, long var1) {
      if (var0 == null) {
         return false;
      }

      CoreBugFixHooks.PlayerActivity var3 = PLAYER_ACTIVITY.get(var0.method_5667());
      if (var3 == null) {
         return false;
      }

      synchronized (var3) {
         pruneActivityWindow(var3, var1);
         int var5 = var3.placeTicks.size();
         int var6 = var3.breakTicks.size();
         return var5 >= 5 && var1 - var3.lastPlaceTick <= 80L && var5 >= var6 * 2 + 2;
      }
   }

   public static boolean shouldBlockHomeStartWhileBreaking(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null) {
         class_3222 var4 = findOwnedNearestPlayer(var1, var0, 24.0);
         return var4 == null ? false : isPlayerActivelyBreakingBlocks(var4, var2);
      } else {
         return false;
      }
   }

   public static void handleCasualChatterSpeak(BoryaEntity var0, AddonSpeech.Group var1, class_243 var2, boolean var3, long var4) {
      if (var0 != null && var0.method_5805() && !var0.method_6113() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.method_37908() instanceof class_3218 var6) {
            long var17 = var6.method_8510();
            AddonBoryaState.Data var9 = AddonBoryaState.of(var0);
            if (!var3) {
               if (var17 < var9.nextBubbleTick) {
                  return;
               }

               if (var0.bubble() != null && var0.bubble().говорит()) {
                  return;
               }
            }

            class_3222 var10 = findOwnedNearestPlayer(var6, var0, 16.0);
            if (var10 != null) {
               boolean var11 = isPlayerActivelyTraveling(var10);
               String[] var12 = var11 ? CUTE_TRAVEL_CASUAL_LINES : CUTE_STILL_CASUAL_LINES;
               int var13 = LAST_CASUAL_IDX.getOrDefault(var0.method_5667(), -1);
               int var14 = DIALOGUE_RNG.nextInt(var12.length);
               if (var12.length > 1 && var14 == var13) {
                  var14 = (var14 + 1 + DIALOGUE_RNG.nextInt(var12.length - 1)) % var12.length;
               }

               LAST_CASUAL_IDX.put(var0.method_5667(), var14);
               var9.nextBubbleTick = var17 + Math.max(var4, 360L);
               String var15 = var11 ? "радость" : (var14 % 3 == 0 ? "радость" : "спокойно");
               int var16 = var11 ? 9 : (var14 % 2 == 0 ? 0 : 9);
               AddonSpeech.speakExact(var0, var12[var14], var15, var16, null, var2 != null ? var2 : var10.method_33571());
            }
         }
      }
   }

   public static void handleObserverSpeakWithLOS(BoryaEntity var0, AddonSpeech.Group var1, class_243 var2, boolean var3, long var4) {
      if (var0 != null && var1 != null) {
         if (var2 == null || !(var0.method_37908() instanceof class_3218 var6 && !hasLineOfSightToPoint(var0, var6, var2))) {
            AddonSpeech.speak(var0, var1, var2, var3, var4);
         }
      }
   }

   public static boolean shouldAbortStuckComeHere(BoryaEntity var0, class_3218 var1, class_243 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null) {
         UUID var5 = var0.method_5667();
         double var6 = var0.method_5649(var2.field_1352, var2.field_1351, var2.field_1350);
         if (var6 <= 5.0) {
            COME_HERE_WATCH.remove(var5);
            return false;
         }

         CoreBugFixHooks.ComeHereStuckWatch var8 = COME_HERE_WATCH.computeIfAbsent(var5, var3x -> {
            CoreBugFixHooks.ComeHereStuckWatch var4 = new CoreBugFixHooks.ComeHereStuckWatch();
            var4.lastX = var0.method_23317();
            var4.lastY = var0.method_23318();
            var4.lastZ = var0.method_23321();
            var4.lastProgressTick = var3;
            return var4;
         });
         double var9 = (var0.method_23317() - var8.lastX) * (var0.method_23317() - var8.lastX)
            + (var0.method_23318() - var8.lastY) * (var0.method_23318() - var8.lastY)
            + (var0.method_23321() - var8.lastZ) * (var0.method_23321() - var8.lastZ);
         if (var9 >= 0.36) {
            var8.lastX = var0.method_23317();
            var8.lastY = var0.method_23318();
            var8.lastZ = var0.method_23321();
            var8.lastProgressTick = var3;
            return false;
         }

         long var11 = var3 - var8.lastProgressTick;
         if (var11 >= 35L && var11 < 85L && var3 - var8.lastSendToTick >= 30L) {
            var8.lastSendToTick = var3;

            try {
               var0.method_5942().method_6340();
               var0.sendTo(class_2338.method_49637(var2.field_1352, var2.field_1351, var2.field_1350));
            } catch (Throwable var14) {
            }

            return false;
         } else if (var11 >= 90L) {
            COME_HERE_WATCH.remove(var5);

            try {
               var0.stop();
               var0.method_5942().method_6340();
            } catch (Throwable var15) {
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void handleBuddyBuildWatchSpeak(BoryaEntity var0, String var1, String var2, int var3, String var4, class_243 var5) {
      if (var0 != null && var0.method_5805() && !var0.method_6113() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.method_37908() instanceof class_3218 var6) {
            long var11 = var6.method_8510();
            class_3222 var9 = findOwnedNearestPlayer(var6, var0, 10.0);
            if (var9 != null && isPlayerActivelyBuildingBlocks(var9, var11)) {
               if (var0.bubble() == null || !var0.bubble().говорит()) {
                  String var10 = CUTE_BUILD_WATCH_LINES[DIALOGUE_RNG.nextInt(CUTE_BUILD_WATCH_LINES.length)];
                  AddonSpeech.speakExact(var0, var10, "радость", 9, null, var5 != null ? var5 : var9.method_33571());
               }
            }
         }
      }
   }

   public static boolean isSilentIncapacitated(BoryaEntity var0) {
      return var0 == null || !var0.method_5805() || var0.погиб() || var0.вОбмороке();
   }

   public static boolean shouldForceAllowNativeMineOrWoodTask(BoryaEntity var0, Task var1) {
      if (var0 != null
         && var1 != null
         && !isSilentIncapacitated(var0)
         && !isPhase8ExclusiveActive(var0)
         && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
         String var2 = var1.getClass().getSimpleName();
         if ("УчитсяКопать".equals(var2)) {
            return !BoryaFollowHelper.isStayMode(var0) && !AddonBoryaState.hasAnyOrder(var0);
         } else if ("СамВШахту".equals(var2)) {
            return var0.свояШахта() != null
               && var0.свояШахта().вПоходе()
               && !var0.switched("ходить за мной")
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaFollowHelper.isStayMode(var0);
         } else if ("ПроситсяВШахту".equals(var2)) {
            return !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой();
         } else if ("Добывает".equals(var2) || "ПодбираетРуду".equals(var2) || "ОтдаётРуду".equals(var2) || "РудуТебе".equals(var2)) {
            boolean var4 = var0.шахта() != null && var0.шахта().заперта() || var0.свояШахта() != null && var0.свояШахта().вПоходе();
            return var4 && !AddonBoryaState.hasAnyOrder(var0);
         } else if ("Wood".equals(var2)) {
            Request var3 = var0.дрова();
            return var3 != null && !var3.себе && !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0);
         } else {
            return "Поесть".equals(var2) && var0.найдиЕды() != null && !AddonBoryaState.hasAnyOrder(var0) && !BoryaFollowHelper.isStayMode(var0);
         }
      } else {
         return false;
      }
   }

   public static boolean hasAnyCancellableTask(BoryaEntity var0) {
      if (var0 != null && !isSilentIncapacitated(var0)) {
         Request var1 = var0.дрова();
         if (var1 == null || !var1.идёт() && (var1.себе || var1.шаг == null)) {
            if (var0.свояШахта() == null || !var0.свояШахта().вПоходе() && !var0.свояШахта().ждётДождя()) {
               if (var0.найдиЕды() != null) {
                  return true;
               } else {
                  return AddonBoryaState.hasAnyOrder(var0)
                     ? true
                     : BoryaCookingHelper.isCookingActive(var0)
                        || BoryaSmartChestHelper.isActive(var0)
                        || BoryaCampHelper.isActive(var0)
                        || BoryaFoodForageHelper.isActive(var0)
                        || CreeperRepairHelper.isRepairing(var0)
                        || BoryaPingHelper.hasActivePingOrder(var0)
                        || CoopHuntHelper.isCoopHunting(var0)
                        || BoryaSmeltHelper.isSmeltingActive(var0)
                        || BoryaSmeltHelper.isDeliveringFood(var0)
                        || PiglinBarterHelper.isBarteringActive(var0)
                        || GhastAndCommandFixes.isWalkingToComeHereSpot(var0)
                        || PortalAndDimensionHelper.hasActivePlayerCommand(var0);
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void stopAllCancellableTasks(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      stopAllCancellableTasks(var0, var1, var2, true);
   }

   public static void stopAllCancellableTasks(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null && var1 != null) {
         try {
            if (var0.дрова() != null) {
               var0.дрова(null);
            }
         } catch (Throwable var9) {
         }

         try {
            if (var0.свояШахта() != null && (var0.свояШахта().вПоходе() || var0.свояШахта().ждётДождя())) {
               var0.свояШахта().кончить(false);
            }
         } catch (Throwable var10) {
         }

         try {
            if (var0.найдиЕды() != null) {
               var0.найдиЕды(null, 0L, false);
            }
         } catch (Throwable var8) {
         }

         try {
            if (var0.запасБлоков() != null) {
               var0.запасБлоков().отпустил();
            }
         } catch (Throwable var7) {
         }

         try {
            var0.flip("ходить за мной", false);
         } catch (Throwable var6) {
         }

         AddonBoryaState.stopOrder(var0);
         cancelAllPhase8Tasks(var0);
         BoryaFoodForageHelper.cancel(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         DragonFightHelper.stopManualFocus(var0);
         BoryaSmartBrain.cancelPendingBoat(var0);

         try {
            var0.method_5980(null);
            var0.stop();
            var0.method_5942().method_6340();
         } catch (Throwable var5) {
         }

         stopActiveTasksSafely(var0);
         if (var3) {
            AddonSpeech.speakExact(var0, "Хорошо, хватит! Останавливаюсь, что делаем дальше?", "спокойно", 3, null, var2 != null ? var2.method_33571() : null);
         }
      }
   }

   public static void safeTurnSmoothlyToward(BoryaEntity var0, class_243 var1, float var2) {
      if (!isSilentIncapacitated(var0) && var1 != null) {
         double var3 = var1.field_1352 - var0.method_23317();
         double var5 = var1.field_1350 - var0.method_23321();
         double var7 = var3 * var3 + var5 * var5;
         if (!(var7 < 0.25)) {
            if (var0.eyes() != null) {
               var0.eyes().смотреть(var1, false);
            }

            float var9 = Math.max(8.0F, Math.min(15.0F, var2 * 0.65F));
            var0.method_5988().method_6230(var1.field_1352, var1.field_1351, var1.field_1350, var9, 15.0F);
            float var10 = (float)(Math.toDegrees(Math.atan2(var5, var3)) - 90.0);
            class_243 var11 = var0.method_18798();
            double var12 = var11.field_1352 * var11.field_1352 + var11.field_1350 * var11.field_1350;
            if (var0.method_5942().method_6357() && var12 < 0.012) {
               float var14 = class_3532.method_15393(var10 - var0.field_6283);
               if (Math.abs(var14) > 12.0F) {
                  float var15 = class_3532.method_15363(var14, -8.0F, 8.0F);
                  var0.field_6283 += var15;
                  if (Math.abs(var0.field_6283 - var0.field_6220) > 180.0F) {
                     var0.field_6220 = var0.field_6283 - var15;
                  }
               }

               float var17 = class_3532.method_15393(var10 - var0.method_36454());
               if (Math.abs(var17) > 12.0F) {
                  float var16 = class_3532.method_15363(var17, -9.0F, 9.0F);
                  var0.method_36456(var0.method_36454() + var16);
               }
            }
         }
      }
   }

   public static class_2338 computeSafeCombatFlankPos(BoryaEntity var0, class_1308 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null && var0.method_37908() instanceof class_3218 var3) {
         class_3222 var30 = findOwnedNearestPlayer(var3, var0, 8.5);
         if (var30 == null || !var30.method_5805() || var30.method_7325()) {
            return var2;
         }

         if (var30.method_5858(var1) > 36.0) {
            return var2;
         }

         class_243 var5 = var30.method_19538();
         class_243 var6 = var1.method_19538();
         class_243 var7 = new class_243(var6.field_1352 - var5.field_1352, 0.0, var6.field_1350 - var5.field_1350);
         double var8 = var7.method_1033();
         if (var8 < 0.6) {
            return var2;
         }

         class_243 var10 = var7.method_1021(1.0 / var8);
         class_243 var11 = var30.method_5720();
         class_243 var12 = new class_243(var11.field_1352, 0.0, var11.field_1350);
         double var13 = var12.method_1033();
         if (var13 < 0.05) {
            return var2;
         }

         var12 = var12.method_1021(1.0 / var13);
         if (var12.method_1026(var10) < 0.42) {
            return var2;
         }

         class_243 var15 = new class_243(-var10.field_1350, 0.0, var10.field_1352);
         class_243 var16 = new class_243(var10.field_1350, 0.0, -var10.field_1352);
         class_243 var17 = var0.method_19538().method_1020(var6);
         boolean var18 = var17.field_1352 * var15.field_1352 + var17.field_1350 * var15.field_1350 >= 0.0;
         class_243 var19 = var18 ? var15 : var16;
         class_243 var20 = var18 ? var16 : var15;
         class_243[] var21 = new class_243[]{
            var6.method_1019(var19.method_1021(2.0)).method_1019(var10.method_1021(0.6)),
            var6.method_1019(var19.method_1021(2.2)).method_1019(var10.method_1021(1.3)),
            var6.method_1019(var20.method_1021(2.0)).method_1019(var10.method_1021(0.6)),
            var6.method_1019(var10.method_1021(2.1))
         };

         for (class_243 var25 : var21) {
            class_2338 var26 = class_2338.method_49637(var25.field_1352, var1.method_23318(), var25.field_1350);

            for (int var27 = 0; var27 <= 1; var27++) {
               class_2338 var28 = var27 == 0 ? var26 : var26.method_10084();
               if (isSafeCombatFlankStand(var3, var28, var5, var12)) {
                  return var28;
               }

               if (var27 == 1) {
                  class_2338 var29 = var26.method_10074();
                  if (isSafeCombatFlankStand(var3, var29, var5, var12)) {
                     return var29;
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   private static boolean isSafeCombatFlankStand(class_3218 var0, class_2338 var1, class_243 var2, class_243 var3) {
      if (!var0.method_8477(var1)) {
         return false;
      }

      if (var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10074()).method_15769()) {
         if (var0.method_8320(var1).method_26220(var0, var1).method_1110()
            && var0.method_8320(var1.method_10084()).method_26220(var0, var1.method_10084()).method_1110()) {
            class_2680 var4 = var0.method_8320(var1.method_10074());
            if (var4.method_26206(var0, var1.method_10074(), class_2350.field_11036)
               && !var4.method_27852(class_2246.field_10092)
               && !var4.method_27852(class_2246.field_10029)) {
               double var5 = var1.method_10263() + 0.5 - var2.field_1352;
               double var7 = var1.method_10260() + 0.5 - var2.field_1350;
               double var9 = Math.hypot(var5, var7);
               if (var9 < 1.6) {
                  return false;
               }

               if (var9 < 3.6) {
                  double var11 = (var5 * var3.field_1352 + var7 * var3.field_1350) / var9;
                  if (var11 > 0.65) {
                     return false;
                  }
               }

               return true;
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

   public static void tickAntiCrossfireFlank(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.field_6012 % 6 == 0 && !isSilentIncapacitated(var0)) {
         if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
            class_3222 var2 = findOwnedNearestPlayer(var1, var0, 4.2);
            if (var2 != null && var2.method_5805() && !var2.method_7325()) {
               class_243 var3 = var2.method_19538();
               class_243 var4 = var2.method_5720();
               class_243 var5 = new class_243(var4.field_1352, 0.0, var4.field_1350);
               double var6 = var5.method_1033();
               if (!(var6 < 0.05)) {
                  var5 = var5.method_1021(1.0 / var6);
                  double var8 = var0.method_23317() - var3.field_1352;
                  double var10 = var0.method_23321() - var3.field_1350;
                  double var12 = Math.hypot(var8, var10);
                  if (!(var12 < 0.4) && !(var12 > 3.5)) {
                     double var14 = (var8 * var5.field_1352 + var10 * var5.field_1350) / var12;
                     if (!(var14 < 0.72)) {
                        List var16 = var1.method_8390(
                           class_1588.class, var2.method_5829().method_1014(6.0), var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481()
                        );
                        if (!var16.isEmpty()) {
                           class_243 var17 = new class_243(-var5.field_1350, 0.0, var5.field_1352);
                           double var18 = var8 * var17.field_1352 + var10 * var17.field_1350 >= 0.0 ? 1.0 : -1.0;
                           class_243 var20 = var0.method_19538().method_1019(var17.method_1021(var18 * 2.1)).method_1019(var5.method_1021(0.4));
                           class_2338 var21 = class_2338.method_49637(var20.field_1352, var0.method_23318(), var20.field_1350);
                           if (!isSafeCombatFlankStand(var1, var21, var3, var5)) {
                              var20 = var0.method_19538().method_1019(var17.method_1021(-var18 * 2.1)).method_1019(var5.method_1021(0.4));
                              var21 = class_2338.method_49637(var20.field_1352, var0.method_23318(), var20.field_1350);
                           }

                           if (isSafeCombatFlankStand(var1, var21, var3, var5)) {
                              var0.sendTo(var21);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static int safeContainerSlotLimit(class_1263 var0) {
      return var0 == null ? 0 : AddonBoryaState.mainBagLimit(var0);
   }

   public static boolean isLivingBoryaFishingHelper(BoryaEntity var0) {
      return var0 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113();
   }

   public static List<BoryaEntity> filterOwnedBoryaList(List<BoryaEntity> var0, class_3222 var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null) {
         ArrayList var2 = new ArrayList(var0.size());

         for (BoryaEntity var4 : var0) {
            if (var4 != null && isLivingBoryaFishingHelper(var4) && BoryaMultiplayerHelper.isOwnedByOrUnowned(var4, var1)) {
               var2.add(var4);
            }
         }

         return var2;
      } else {
         return var0 == null ? List.of() : var0;
      }
   }

   public static boolean isValidBobberOwner(class_1297 var0) {
      return var0 instanceof BoryaEntity var1 && var1.method_5805() && !var1.погиб() && !var1.вОбмороке();
   }

   public static boolean rejectImpossibleEntityPingAction(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, class_1297 var4) {
      if (var0 == null || var1 == null || var3 == null) {
         return false;
      } else if (var0.погиб() || var0.вОбмороке()) {
         return true;
      } else if ("attack".equals(var3) && !canBoryaFight()) {
         AddonSpeech.speakExact(
            var0,
            "Я пока не умею драться — открой навык «Бой» во вкладке Боря (K)!",
            "испуг",
            16,
            null,
            var2 != null ? var2.method_33571() : (var4 != null ? var4.method_33571() : null)
         );
         return true;
      } else if ("milk".equals(var3) && var4 instanceof class_1430 var5 && var5.method_6109()) {
         AddonSpeech.speakExact(var0, "это же ещё телёнок, его доить нельзя!", "вопрос", 8, null, var5.method_33571());
         return true;
      } else if (!("feed".equals(var3) && var4 instanceof class_1429 var6) || !var6.method_6109() && var6.method_5618() == 0 && var6.method_6482()) {
         return false;
      } else {
         AddonSpeech.speakExact(var0, "он сейчас не хочет есть или ещё слишком маленький!", "спокойно", 3, null, var6.method_33571());
         return true;
      }
   }

   public static boolean isBlockPosLoaded(class_3218 var0, class_2338 var1) {
      return var0 != null && var1 != null && var0.method_8477(var1);
   }

   public static boolean hasDirectPingBlockReach(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      return var0 != null && var1 != null && var2 != null && var1.method_8477(var2) ? hasDirectBlockReach(var0, var1, var2, 3.25, 2.8) : false;
   }

   public static void registerLiveBorya(BoryaEntity var0) {
      if (var0 != null && !var0.method_31481()) {
         UUID var1 = var0.method_5667();
         WeakReference var2 = LIVE_BORYAS.get(var1);
         if (var2 == null || var2.get() != var0) {
            LIVE_BORYAS.put(var1, new WeakReference<>(var0));
         }
      }
   }

   public static void unregisterLiveBorya(BoryaEntity var0) {
      if (var0 != null) {
         LIVE_BORYAS.remove(var0.method_5667());
         PEN_GATE_CACHE.remove(var0.method_5667());
      }
   }

   public static int getLiveBoryaCount() {
      return LIVE_BORYAS.size();
   }

   public static List<BoryaEntity> getLiveBoryasInLevel(class_3218 var0) {
      if (var0 != null && !LIVE_BORYAS.isEmpty()) {
         ArrayList var1 = new ArrayList(LIVE_BORYAS.size());
         Iterator var2 = LIVE_BORYAS.entrySet().iterator();

         while (var2.hasNext()) {
            Entry var3 = (Entry)var2.next();
            BoryaEntity var4 = var3.getValue() != null ? (BoryaEntity)((WeakReference)var3.getValue()).get() : null;
            if (var4 != null && !var4.method_31481()) {
               if (var4.method_37908() == var0 && var4.method_5805()) {
                  var1.add(var4);
               }
            } else {
               var2.remove();
            }
         }

         return var1;
      } else {
         return List.of();
      }
   }

   public static List<BoryaEntity> getAllLiveBoryas() {
      if (LIVE_BORYAS.isEmpty()) {
         return List.of();
      }

      ArrayList var0 = new ArrayList(LIVE_BORYAS.size());
      Iterator var1 = LIVE_BORYAS.entrySet().iterator();

      while (var1.hasNext()) {
         Entry var2 = (Entry)var1.next();
         BoryaEntity var3 = var2.getValue() != null ? (BoryaEntity)((WeakReference)var2.getValue()).get() : null;
         if (var3 == null || var3.method_31481()) {
            var1.remove();
         } else if (var3.method_5805()) {
            var0.add(var3);
         }
      }

      return var0;
   }

   public static class_2338 findBlockEntityNearby(class_3218 var0, class_2338 var1, int var2, int var3, int var4, Predicate<class_2586> var5) {
      if (var0 != null && var1 != null && var5 != null && var2 >= 0) {
         int var6 = var1.method_10263() - var2 >> 4;
         int var7 = var1.method_10263() + var2 >> 4;
         int var8 = var1.method_10260() - var2 >> 4;
         int var9 = var1.method_10260() + var2 >> 4;
         int var10 = var1.method_10264() - var3;
         int var11 = var1.method_10264() + var4;
         int var12 = var1.method_10263() - var2;
         int var13 = var1.method_10263() + var2;
         int var14 = var1.method_10260() - var2;
         int var15 = var1.method_10260() + var2;
         class_2338 var16 = null;
         double var17 = Double.MAX_VALUE;
         class_3215 var19 = var0.method_14178();

         for (int var20 = var6; var20 <= var7; var20++) {
            for (int var21 = var8; var21 <= var9; var21++) {
               class_2818 var22 = var19.method_21730(var20, var21);
               if (var22 != null) {
                  Map var23 = var22.method_12214();
                  if (!var23.isEmpty()) {
                     for (class_2586 var25 : var23.values()) {
                        if (var25 != null && !var25.method_11015()) {
                           class_2338 var26 = var25.method_11016();
                           int var27 = var26.method_10263();
                           int var28 = var26.method_10264();
                           int var29 = var26.method_10260();
                           if (var27 >= var12 && var27 <= var13 && var28 >= var10 && var28 <= var11 && var29 >= var14 && var29 <= var15) {
                              double var30 = var26.method_10262(var1);
                              if (!(var30 >= var17) && var5.test(var25)) {
                                 var17 = var30;
                                 var16 = var26.method_10062();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return var16;
      } else {
         return null;
      }
   }

   public static boolean hasBlockEntityNearby(class_3218 var0, class_2338 var1, int var2, int var3, int var4, Predicate<class_2586> var5) {
      if (var0 != null && var1 != null && var5 != null && var2 >= 0) {
         int var6 = var1.method_10263() - var2 >> 4;
         int var7 = var1.method_10263() + var2 >> 4;
         int var8 = var1.method_10260() - var2 >> 4;
         int var9 = var1.method_10260() + var2 >> 4;
         int var10 = var1.method_10264() - var3;
         int var11 = var1.method_10264() + var4;
         int var12 = var1.method_10263() - var2;
         int var13 = var1.method_10263() + var2;
         int var14 = var1.method_10260() - var2;
         int var15 = var1.method_10260() + var2;
         class_3215 var16 = var0.method_14178();

         for (int var17 = var6; var17 <= var7; var17++) {
            for (int var18 = var8; var18 <= var9; var18++) {
               class_2818 var19 = var16.method_21730(var17, var18);
               if (var19 != null) {
                  Map var20 = var19.method_12214();
                  if (!var20.isEmpty()) {
                     for (class_2586 var22 : var20.values()) {
                        if (var22 != null && !var22.method_11015()) {
                           class_2338 var23 = var22.method_11016();
                           int var24 = var23.method_10263();
                           int var25 = var23.method_10264();
                           int var26 = var23.method_10260();
                           if (var24 >= var12 && var24 <= var13 && var25 >= var10 && var25 <= var11 && var26 >= var14 && var26 <= var15 && var5.test(var22)) {
                              return true;
                           }
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static List<class_2338> fastScanNearbyFurnaces(class_3218 var0, class_2338 var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && var1 != null) {
         byte var3 = 18;
         int var4 = var1.method_10263() - var3 >> 4;
         int var5 = var1.method_10263() + var3 >> 4;
         int var6 = var1.method_10260() - var3 >> 4;
         int var7 = var1.method_10260() + var3 >> 4;
         int var8 = var1.method_10264() - 4;
         int var9 = var1.method_10264() + 6;
         int var10 = var1.method_10263() - var3;
         int var11 = var1.method_10263() + var3;
         int var12 = var1.method_10260() - var3;
         int var13 = var1.method_10260() + var3;
         class_3215 var14 = var0.method_14178();

         for (int var15 = var4; var15 <= var5; var15++) {
            for (int var16 = var6; var16 <= var7; var16++) {
               class_2818 var17 = var14.method_21730(var15, var16);
               if (var17 != null) {
                  Map var18 = var17.method_12214();
                  if (!var18.isEmpty()) {
                     for (class_2586 var20 : var18.values()) {
                        if (var20 instanceof class_2609 && !var20.method_11015()) {
                           class_2338 var21 = var20.method_11016();
                           int var22 = var21.method_10263();
                           int var23 = var21.method_10264();
                           int var24 = var21.method_10260();
                           if (var22 >= var10 && var22 <= var11 && var23 >= var8 && var23 <= var9 && var24 >= var12 && var24 <= var13) {
                              var2.add(var21.method_10062());
                           }
                        }
                     }
                  }
               }
            }
         }

         var2.sort((var1x, var2x) -> Double.compare(var1x.method_10262(var1), var2x.method_10262(var1)));
         return var2;
      } else {
         return var2;
      }
   }

   public static synchronized int scaleAndThrottleAddonXp(MinecraftServer var0, AddonBranch var1, int var2) {
      if (var2 <= 0 || var1 == null) {
         return var2;
      }

      if (var1 != AddonBranch.FRIEND) {
         return var2;
      }

      long var3 = 0L;

      try {
         if (var0 != null && var0.method_30002() != null) {
            var3 = var0.method_30002().method_8510();
         }
      } catch (Throwable var8) {
      }

      if (friendXpWindowStartTick < 0L || var3 < friendXpWindowStartTick || var3 - friendXpWindowStartTick >= 2400L) {
         friendXpWindowStartTick = var3;
         friendXpGrantedInWindow = 0;
      }

      int var5 = 10 - friendXpGrantedInWindow;
      if (var5 <= 0) {
         return 0;
      }

      friendXpFraction += var2 * 0.35;
      int var6 = (int)Math.floor(friendXpFraction);
      if (var6 <= 0) {
         return 0;
      }

      int var7 = Math.min(var6, var5);
      friendXpFraction -= var6;
      friendXpGrantedInWindow += var7;
      return var7;
   }

   public static synchronized void resetFriendXpPacing() {
      friendXpFraction = 0.0;
      friendXpWindowStartTick = -1L;
      friendXpGrantedInWindow = 0;
   }

   public static void disableRandomSlitPupilWeight() {
      if (!slitWeightCleared) {
         slitWeightCleared = true;

         try {
            Field var0 = FacePanel.class.getDeclaredField("trickWeights");
            var0.setAccessible(true);
            if (var0.get(null) instanceof float[] var2 && var2.length >= 4) {
               var2[3] = 0.0F;
            }
         } catch (Throwable var3) {
         }

         setStaticFloatField(FacePanel.class, "blinkEvery", 1.85F);
         setStaticFloatField(FacePanel.class, "doubleBlink", 28.0F);
         setStaticFloatField(FacePanel.class, "blinkOnTurn", 11.0F);
      }
   }

   private static void setStaticFloatField(Class<?> var0, String var1, float var2) {
      try {
         Field var3 = var0.getDeclaredField(var1);
         var3.setAccessible(true);
         var3.setFloat(null, var2);
      } catch (Throwable var4) {
      }
   }

   public static int sanitizeEyeTrick(int var0) {
      disableRandomSlitPupilWeight();
      return var0 == 4 ? 0 : var0;
   }

   public static String sanitizeSpeechText(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return var0;
      }

      if (var0.contains("уютная стоянка")) {
         return "О, верстак или печка. Тут можно обустроиться!";
      }

      if (var0.contains("аккуратное место") && var0.contains("Сундук")) {
         return "Сундук! Будет куда лут сложить.";
      }

      if (var0.contains("глаза расширились")) {
         return "Ого, алмаз! Крутая находка, береги его!";
      }

      if (var0.contains("чуть дёргает лапой")) {
         return "О, перо или нитка. Аж лапой потыкать хочется!";
      }

      if (var0.contains("Древние обломки / незерит")) {
         return "Ого, незерит! Вот это редкая штука!";
      }

      if (var0.contains("булава / тяжёлое ядро")) {
         return "Ничего себе, булава! Таким сверху как жахнешь!";
      }

      if (var0.contains("уши встали торчком")) {
         return "О, рыбка! Я ничего не прошу, просто смотрю...";
      }

      if (var0.contains("глаза блестят") && var0.contains("ТОРТ")) {
         return "О, торт! Праздник что ли? Мне хоть кусочек!";
      }

      if (var0.contains("морщит нос")) {
         return "Фу, ну и гадость. Я такое точно есть не буду!";
      }

      if (var0.contains("принюхивается") && var0.contains("цветочек")) {
         return "Прикольный цветок, хорошо пахнет!";
      }

      if (var0.contains("Косточка / костная мука")) {
         return "О, кость! Можно волка приручить или грядки ускорить.";
      }

      if (var0.contains("мох / азалия")) {
         return "Мягкий мох, по такому приятно бегать!";
      }

      if (var0.contains("вечерних посиделок")) {
         return "О, свечка! Неплохо смотрится.";
      }

      if (var0.contains("Самое уютное место на свете")) {
         return "Красивое розовое дерево! Сакура классная.";
      }

      if (var0.contains("аж на душу теплеет")) {
         return "Фонарик! Гораздо красивее обычного факела.";
      }

      if (var0.contains("люблю, когда всё аккуратно")) {
         return "Хороший блок для стройки, ровно ложится.";
      }

      if (var0.contains("Трещит так уютно")) {
         return "О, костёр! Тепло от него и трещит приятно.";
      }

      String var1 = var0;
      if (var1.indexOf(42) >= 0) {
         var1 = var1.replaceAll("\\*[^*]{1,48}\\*", "").replaceAll("\\s+", " ").trim();
      }

      if (var1.contains(" / ")) {
         var1 = var1.replace(" / ", " или ");
      }

      if (var1.contains(" — ")) {
         var1 = var1.replace(" — ", ", ");
      }

      return var1;
   }

   public static void markPlayerChatInteraction(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() != null) {
         LAST_PLAYER_CHAT_TICK.put(var0.method_5667(), var0.method_37908().method_8510());
      }
   }

   private static boolean isRecentPlayerChat(class_1308 var0, long var1) {
      if (var0 == null) {
         return false;
      }

      long var3 = LAST_PLAYER_CHAT_TICK.getOrDefault(var0.method_5667(), -9999L);
      return var1 - var3 <= 100L;
   }

   public static boolean shouldBlockBubbleLine(class_1308 var0, Bubble var1, Lines.Фраза var2, String var3) {
      if (!(var0 != null && var0.method_37908() instanceof class_3218 var4)) {
         return false;
      }

      if (Boolean.TRUE.equals(AI_SPEECH_PASS.get())) {
         return false;
      }

      long var20 = var4.method_8510();
      String var7 = null;

      try {
         var7 = var2 != null ? var2.текст() : null;
      } catch (Throwable var19) {
      }

      String var8 = var7 != null ? var7.toLowerCase(Locale.ROOT).replace('ё', 'е').trim() : "";
      if (!var8.isEmpty()
         && var0 instanceof BoryaEntity var9
         && !var8.contains("пойду прямо за тобой")
         && !var8.contains("вместе с тобой")
         && (
            var8.contains("туда нельзя")
               || var8.contains("порталы меня не пускают")
               || var8.contains("я с тобой не смогу")
               || var8.contains("без меня пойдешь")
               || var8.contains("туда мне не пройти")
               || var8.contains("портал") && var8.contains("не работают")
         )) {
         class_2338 var23 = PortalAndDimensionHelper.findNearestAnyPortal(var4, var9.method_24515(), var9.method_24515(), 28);
         boolean var25 = var23 != null
            && (var4.method_8320(var23).method_27852(class_2246.field_10027) || var4.method_8320(var23).method_27852(class_2246.field_10613));
         String var26 = var25 ? "Ого, портал в Энд открылся! Прыгай — я пойду прямо за тобой!" : "Портал открыт! Не переживай, я пойду туда вместе с тобой!";
         recordSpoken(var0.method_5667(), var8, var20);
         AddonSpeech.speakExact(var9, var26, "радость", 9, null, null);
         return true;
      } else {
         if (isRecentPlayerChat(var0, var20)) {
            recordSpoken(var0.method_5667(), var8, var20);
            return false;
         }

         boolean var21 = false;
         if (var3 != null) {
            String var10 = var3.toLowerCase(Locale.ROOT);
            var21 = var10.contains("first_meet")
               || var10.contains("chat")
               || var10.contains("reply")
               || var10.contains("wheel")
               || var10.contains("hurt")
               || var10.contains("death")
               || var10.contains("revive")
               || var10.contains("creeper")
               || var10.contains("fight")
               || var10.contains("task")
               || var10.contains("give")
               || var10.contains("gift")
               || var10.contains("item")
               || var10.contains("block")
               || var10.contains("mob")
               || var10.contains("inspect")
               || var10.contains("curios")
               || var10.contains("eat")
               || var10.contains("cook")
               || var10.contains("sleep")
               || var10.contains("home")
               || var10.contains("mine")
               || var10.contains("wood");
         }

         boolean var22 = var21
            || var8.contains("крипер")
            || var8.contains("лава")
            || var8.contains("горю")
            || var8.contains("больно")
            || var8.contains("мало здоров")
            || var8.contains("сердечек почти нет")
            || var8.contains("осторожно")
            || var8.contains("прикрываю")
            || var8.contains("патрон")
            || var8.contains("перезаряж")
            || var8.contains("в атаку")
            || var8.contains("не буду ломать")
            || var8.contains("навык")
            || var8.contains("дневник")
            || var8.contains("подбросил монетку")
            || var8.contains("уже бегу")
            || var8.contains("понял")
            || var8.contains("принято")
            || var8.contains("запрыгиваю")
            || var8.contains("достал пушку")
            || var8.contains("спасибо")
            || var8.contains("вот,")
            || var8.contains("держи")
            || var8.contains("еды")
            || var8.contains("дичь")
            || var8.contains("ягоды")
            || var8.contains("что это")
            || var8.contains("блок")
            || var8.contains("руда")
            || var8.contains("сундук")
            || var8.contains("печк")
            || var8.contains("кроват")
            || var8.contains("дом");
         if (var22) {
            recordSpoken(var0.method_5667(), var8, var20);
            return false;
         }

         if (!var8.isEmpty()) {
            boolean var11 = var4.method_27983().equals(class_1937.field_25179);
            long var12 = var4.method_8532() % 24000L;
            boolean var14 = var4.method_8311(var0.method_24515().method_10084());
            boolean var15 = var0.field_27857
               || var0.method_40071()
               || var4.method_8320(var0.method_24515()).method_27852(class_2246.field_27879)
               || var4.method_8320(var0.method_24515().method_10084()).method_27852(class_2246.field_27879);
            if (var15 && (var8.contains("жар") || var8.contains("пекло") || var8.contains("горяч") || var8.contains("подпал"))) {
               return true;
            }

            if (var8.contains("закат") && (!var11 || !var14 || var12 < 11400L || var12 > 13500L)) {
               return true;
            }

            if ((var8.contains("рассвет") || var8.contains("солнце встало") || var8.contains("солнце взошло") || var8.contains("доброе утро"))
               && (!var11 || !var14 || var12 > 2600L && var12 < 22800L)) {
               return true;
            }

            if ((var8.contains("звезд") || var8.contains("луна яркая")) && (!var11 || !var14 || var4.method_8419() || var12 < 13200L || var12 > 22500L)) {
               return true;
            }

            if ((var8.contains("дождь по крыше") || var8.contains("на улице ливень") || var8.contains("гроза началась"))
               && (!var11 || !var4.method_8419() && !var4.method_8546())) {
               return true;
            }

            String var16 = LAST_SPEECH_TEXT.get(var0.method_5667());
            long var17 = LAST_SPEECH_TEXT_TICK.getOrDefault(var0.method_5667(), -9999L);
            if (var8.equals(var16) && var20 - var17 < 700L) {
               return true;
            }
         }

         long var24 = LAST_AMBIENT_SPEECH_TICK.getOrDefault(var0.method_5667(), -9999L);
         if (var20 - var24 < 60L) {
            return true;
         }

         recordSpoken(var0.method_5667(), var8, var20);
         return false;
      }
   }

   private static void recordSpoken(UUID var0, String var1, long var2) {
      LAST_AMBIENT_SPEECH_TICK.put(var0, var2);
      if (var1 != null && !var1.isEmpty()) {
         LAST_SPEECH_TEXT.put(var0, var1);
         LAST_SPEECH_TEXT_TICK.put(var0, var2);
      }
   }

   public static boolean wouldBlockScriptedSpeech(class_1308 var0, String var1) {
      if (shouldMuteScriptedSpeech()) {
         return true;
      }

      if (var0 != null && var1 != null && !var1.isBlank() && var0.method_37908() instanceof class_3218 var2) {
         long var9 = var2.method_8510();
         if (isRecentPlayerChat(var0, var9)) {
            return false;
         }

         String var5 = var1.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
         String var6 = LAST_SPEECH_TEXT.get(var0.method_5667());
         long var7 = LAST_SPEECH_TEXT_TICK.getOrDefault(var0.method_5667(), -9999L);
         return var5.equals(var6) && var9 - var7 < 700L;
      } else {
         return false;
      }
   }

   public static void echoBubbleLineToChat(class_1308 var0, String var1) {
   }

   public static boolean shouldBlockContextOrSpamString(class_1308 var0, Bubble var1, String var2) {
      return false;
   }

   private static final class AnimatedEatSession {
      class_1799 savedMainHand = class_1799.field_8037;
      class_1799 propFood = class_1799.field_8037;
      int bagSlot = -1;
      boolean fromMainHand = false;
      int ticksChewed = 0;
      int totalChewTicks = 32;
      String speakAfter = null;
      class_243 lookAt = null;
   }

   private static final class BrainWatch {
      double lastX;
      double lastY;
      double lastZ;
      long stalledSinceTick;
   }

   private static final class ComeHereStuckWatch {
      double lastX;
      double lastY;
      double lastZ;
      long lastProgressTick;
      long lastSendToTick;
   }

   private static final class GateTracker {
      class_2338 gatePos;
      class_2338 entryPos;
      class_243 insideTarget;
      long openedTick;
      long expiresTick;
      boolean steppedIntoGate;
      boolean herdMode;
   }

   private static final class HitThrottle {
      long lastHitTick = -9999L;
      long nextSpeakTick = -9999L;
      int recentHits = 0;
   }

   private static final class PlayerActivity {
      final ArrayDeque<Long> placeTicks = new ArrayDeque<>();
      final ArrayDeque<Long> breakTicks = new ArrayDeque<>();
      long lastPlaceTick = -9999L;
      long lastBreakTick = -9999L;
      final double[] sampleX = new double[6];
      final double[] sampleZ = new double[6];
      final long[] sampleTick = new long[6];
      int sampleCount = 0;
      int sampleHead = 0;
      long lastSampleGameTick = -9999L;
   }
}
