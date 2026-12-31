package com.boryaaddon.ai;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.food.Food;
import net.donila.friend.meter.Meter;
import net.minecraft.class_1263;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2609;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3716;
import net.minecraft.class_3865;
import net.minecraft.class_3920;
import net.minecraft.class_3922;
import net.minecraft.class_3924;
import net.minecraft.class_7923;
import net.minecraft.class_8786;

public final class BoryaCookingHelper {
   private static final int SCAN_RADIUS = 20;
   private static final int SCAN_Y_DOWN = 5;
   private static final int SCAN_Y_UP = 6;
   private static final int KEEP_COOKED_IN_BAG = 32;
   private static final long MAX_JOB_TICKS = 4800L;
   private static final int STATION_NONE = 0;
   private static final int STATION_SMOKER = 1;
   private static final int STATION_FURNACE = 2;
   private static final int STATION_CAMPFIRE = 3;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaCookingHelper.CookJob> ACTIVE_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Set<class_2338>> TRACKED_STATIONS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_IDLE_CHECK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_NO_STATION_WARN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_HUNGRY_COOK_TRY = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_COOK_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> AUTO_RETRY_BACKOFF_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> CAN_COOK_CACHE = new ConcurrentHashMap<>();
   private static final Set<class_1792> COOKABLE_RAW_FOODS = Set.of(
      class_1802.field_8046,
      class_1802.field_8389,
      class_1802.field_8748,
      class_1802.field_8726,
      class_1802.field_8504,
      class_1802.field_8429,
      class_1802.field_8209,
      class_1802.field_8567,
      class_1802.field_17532
   );
   private static final Set<class_1792> COOKED_FOOD_OUTPUTS = Set.of(
      class_1802.field_8176,
      class_1802.field_8261,
      class_1802.field_8347,
      class_1802.field_8544,
      class_1802.field_8752,
      class_1802.field_8373,
      class_1802.field_8509,
      class_1802.field_8512,
      class_1802.field_8551
   );
   private static final Set<class_1792> DANGEROUS_OR_BAD_FOODS = Set.of(
      class_1802.field_8511, class_1802.field_8680, class_1802.field_8635, class_1802.field_8323, class_1802.field_8233, class_1802.field_8766
   );
   private static final Set<class_1792> PROTECTED_SPECIAL_FOODS = Set.of(class_1802.field_8463, class_1802.field_8367);
   private static final String[] HUNGRY_COOK_FURNACE_LINES = new String[]{
      "Сырое есть не буду, сейчас быстренько пожарю в печке!",
      "Фу, сырое не вкусно! Сейчас закину в печку и нормально поем!",
      "Подожди секундочку, пожарю себе еду, сырую кушать не хочется!"
   };
   private static final String[] HUNGRY_COOK_CAMPFIRE_LINES = new String[]{
      "Сырое есть не буду, сейчас пожарю на костре!",
      "О, костёр горит! Сейчас поджарю вкуснятину и поем!",
      "На костре получится супер вкусно, сейчас быстренько пожарю!"
   };
   private static final String[] HUNGRY_CRAFT_FURNACE_LINES = new String[]{
      "Печки рядом нет, но у меня есть булыжник! Сейчас поставлю печку и пожарю еду!",
      "Сырое кушать не буду, сейчас сделаю печку из булыжника и нормально приготовлю!"
   };
   private static final String[] ORDER_START_LINES = new String[]{
      "Принято! Сейчас пережарю всю сырую еду!", "Есть! Уже иду к огню, сейчас всё вкусно пожарю!", "Понял! Сейчас приготовлю всю еду, сырого не останется!"
   };
   private static final String[] ORDER_DONE_LINES = new String[]{
      "Всё пережарил! Вкуснятина готова, часть взял с собой в дорогу!",
      "Готово! Вся еда прожарена, теперь точно не придётся есть сырое!",
      "Ура, готовка закончена! Горяченькая еда готова!"
   };
   private static Field cachedLastChatTickField;
   private static boolean triedLastChatTickField;
   private static final Map<UUID, Long> RAW_CHICKEN_WARN_COOLDOWN = new ConcurrentHashMap<>();

   private BoryaCookingHelper() {
   }

   public static void clearAll() {
      ACTIVE_JOBS.clear();
      TRACKED_STATIONS.clear();
      LAST_IDLE_CHECK.clear();
      LAST_NO_STATION_WARN.clear();
      LAST_HUNGRY_COOK_TRY.clear();
      LAST_COOK_SPEAK_TICK.clear();
      AUTO_RETRY_BACKOFF_UNTIL.clear();
      CAN_COOK_CACHE.clear();
   }

   public static boolean isCookableRawFood(class_1799 var0) {
      return var0 != null && !var0.method_7960() && COOKABLE_RAW_FOODS.contains(var0.method_7909());
   }

   public static boolean isCookedOutput(class_1799 var0) {
      return var0 != null && !var0.method_7960() && COOKED_FOOD_OUTPUTS.contains(var0.method_7909());
   }

   public static boolean isDangerousRawOrBadFood(class_1799 var0) {
      return var0 != null && !var0.method_7960() ? DANGEROUS_OR_BAD_FOODS.contains(var0.method_7909()) : false;
   }

   public static boolean isReadyToEatFood(class_1799 var0) {
      if (var0 == null || var0.method_7960()) {
         return false;
      } else if (!Food.edible(var0)) {
         return false;
      } else {
         return !isCookableRawFood(var0) && !isDangerousRawOrBadFood(var0) ? !PROTECTED_SPECIAL_FOODS.contains(var0.method_7909()) : false;
      }
   }

   public static boolean hasReadyFoodInBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         class_1263 var1 = var0.bag();

         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            if (isReadyToEatFood(var1.method_5438(var2))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasRawFoodInBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         class_1263 var1 = var0.bag();

         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            if (isCookableRawFood(var1.method_5438(var2))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static int countReadyFoodInBag(class_1263 var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (isReadyToEatFood(var3)) {
            var1 += var3.method_7947();
         }
      }

      return var1;
   }

   public static int countRawFoodInBag(class_1263 var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (isCookableRawFood(var3)) {
            var1 += var3.method_7947();
         }
      }

      return var1;
   }

   public static double computeFoodReserve(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         double var1 = 0.0;
         class_1263 var3 = var0.bag();

         for (int var4 = 0; var4 < var3.method_5439(); var4++) {
            class_1799 var5 = var3.method_5438(var4);
            if (isReadyToEatFood(var5)) {
               var1 += Food.restores(var5) * var5.method_7947();
            }
         }

         return var1;
      } else {
         return 0.0;
      }
   }

   public static class_1799 pickBestFoodToEat(BoryaEntity var0, double var1) {
      if (var0 != null && var0.bag() != null) {
         class_1263 var3 = var0.bag();
         Meter var4 = var0.meters() != null ? var0.meters().get("сытость") : null;
         double var5 = var4 != null ? var4.max() : 10.0;
         double var7 = Math.max(0.5, var5 - var1);
         class_1799 var9 = class_1799.field_8037;
         double var10 = -1.0;
         class_1799 var12 = class_1799.field_8037;
         double var13 = Double.MAX_VALUE;

         for (int var15 = 0; var15 < var3.method_5439(); var15++) {
            class_1799 var16 = var3.method_5438(var15);
            if (isReadyToEatFood(var16)) {
               double var17 = Food.restores(var16);
               if (!(var17 <= 0.0)) {
                  double var19 = isCookedOutput(var16) ? 0.35 : 0.0;
                  if (var17 <= var7 + 1.5 && var17 + var19 > var10) {
                     var10 = var17 + var19;
                     var9 = var16;
                  }

                  if (var17 < var13) {
                     var13 = var17;
                     var12 = var16;
                  }
               }
            }
         }

         if (!var9.method_7960()) {
            return var9;
         }

         if (!var12.method_7960()) {
            return var12;
         }

         class_1799 var23 = class_1799.field_8037;
         double var24 = -1.0;
         class_1799 var18 = class_1799.field_8037;

         for (int var25 = 0; var25 < var3.method_5439(); var25++) {
            class_1799 var20 = var3.method_5438(var25);
            if (isCookableRawFood(var20) && Food.edible(var20) && !(Food.restores(var20) <= 0.0)) {
               if (var20.method_31574(class_1802.field_8726)) {
                  if (var18.method_7960()) {
                     var18 = var20;
                  }
               } else {
                  double var21 = Food.restores(var20);
                  if (var21 > var24) {
                     var24 = var21;
                     var23 = var20;
                  }
               }
            }
         }

         boolean var26 = !var23.method_7960() || !var18.method_7960();
         if (!var26) {
            return class_1799.field_8037;
         } else if (var0.method_37908() instanceof class_3218 var27 && (isCookingActive(var0) || tryStartHungryCook(var0, var27))) {
            return class_1799.field_8037;
         } else if (!var23.method_7960()) {
            return var23;
         } else {
            return !(var1 < 1.5) && !(var0.method_6032() <= 6.0F) ? class_1799.field_8037 : var18;
         }
      } else {
         return class_1799.field_8037;
      }
   }

   public static boolean canSpeakRawChickenWarning(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() != null) {
         long var1 = var0.method_37908().method_8510();
         Long var3 = RAW_CHICKEN_WARN_COOLDOWN.get(var0.method_5667());
         if (var3 != null && var1 < var3) {
            return false;
         }

         RAW_CHICKEN_WARN_COOLDOWN.put(var0.method_5667(), var1 + 600L);
         return true;
      } else {
         return false;
      }
   }

   public static boolean shouldBlockFoodHunting(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var0.bag() != null) {
         if (isCookingActive(var0)) {
            return true;
         }

         if (hasReadyFoodInBag(var0)) {
            return true;
         }

         class_1263 var2 = var0.bag();
         int var3 = 0;
         int var4 = AddonBoryaState.mainBagLimit(var2);

         for (int var5 = 0; var5 < var4; var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (!var6.method_7960() && isCookableRawFood(var6) && Food.edible(var6)) {
               var3 += var6.method_7947();
               if (var3 >= 2) {
                  return true;
               }
            }
         }

         if (var1 != null && hasRawFoodInBag(var0) && canCookNearbyOrField(var0, var1)) {
            tryStartHungryCook(var0, var1);
            return true;
         }

         try {
            if (var0.meters() != null && var0.meters().value("сытость") < 4.5) {
               return false;
            }
         } catch (Throwable var7) {
         }

         return !hasFreeBagSpace(var2);
      } else {
         return false;
      }
   }

   public static boolean isCookingActive(BoryaEntity var0) {
      return var0 == null ? false : ACTIVE_JOBS.containsKey(var0.method_5667());
   }

   public static void cancelCooking(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.CookJob var1 = ACTIVE_JOBS.remove(var0.method_5667());
         if (var1 != null) {
            try {
               var0.method_5942().method_6340();
            } catch (Throwable var3) {
            }
         }
      }
   }

   public static void onBoryaHurt(BoryaEntity var0, class_1309 var1) {
      if (var0 != null && var1 != null) {
         if (!(var1 instanceof class_1657)) {
            if (ACTIVE_JOBS.containsKey(var0.method_5667())) {
               cancelCooking(var0);
               if (var0.method_37908() instanceof class_3218 var2) {
                  LAST_HUNGRY_COOK_TRY.put(var0.method_5667(), var2.method_8510() + 60L);
               }
            }
         }
      }
   }

   public static boolean isCookingChatCommand(String var0) {
      return var0 != null && !var0.isBlank() ? isStopCookPhrase(var0) || isStartCookPhrase(var0) : false;
   }

   private static boolean isStopCookPhrase(String var0) {
      return var0.contains("хватит жарить")
         || var0.contains("хватит готовить")
         || var0.contains("отмени готовк")
         || var0.contains("останови готовк")
         || var0.contains("не жарь");
   }

   private static boolean isStartCookPhrase(String var0) {
      boolean var1 = var0.contains("пожар") || var0.contains("приготов") || var0.contains("пережар") || var0.contains("жарь ");
      boolean var2 = var0.contains("еду")
         || var0.contains("еды")
         || var0.contains("мяс")
         || var0.contains("рыб")
         || var0.contains("картош")
         || var0.contains("куриц")
         || var0.contains("баранин")
         || var0.contains("свинин")
         || var0.contains("говядин")
         || var0.contains("кролик")
         || var0.contains("стейк")
         || var0.contains("покуш")
         || var0.contains("пожрат")
         || var0.contains("всё")
         || var0.contains("все");
      return var1 && var2 ? true : var0.equals("пожарь") || var0.equals("боря пожарь") || var0.equals("боря приготовь") || var0.equals("приготовь");
   }

   public static void suppressLegacyFoodChat(BoryaEntity var0, long var1) {
      if (var0 != null) {
         try {
            if (!triedLastChatTickField) {
               triedLastChatTickField = true;
               Field var3 = GhastAndCommandFixes.class.getDeclaredField("LAST_CHAT_CMD_TICK");
               var3.setAccessible(true);
               cachedLastChatTickField = var3;
            }

            if (cachedLastChatTickField != null && cachedLastChatTickField.get(null) instanceof Map var4) {
               var4.put(var0.method_5667(), var1);
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static BoryaEntity findNearestBorya(class_3218 var0, class_3222 var1, double var2) {
      if (var0 != null && var1 != null) {
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
         return var4 != null && !BoryaCombatHelper.isUnavailable(var4) ? var4 : null;
      } else {
         return null;
      }
   }

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else if (!isCookingChatCommand(var2)) {
         return false;
      } else {
         BoryaEntity var3 = findNearestBorya(var0, var1, 28.0);
         if (var3 == null) {
            return false;
         } else if (!isStopCookPhrase(var2)) {
            requestPlayerCookOrder(var3, var0, var1);
            return true;
         } else if (isCookingActive(var3)) {
            cancelCooking(var3);
            speak(var3, "Хорошо, останавливаю готовку! Что делаем дальше?", "спокойно", 3, var1.method_33571());
            return true;
         } else {
            return false;
         }
      }
   }

   public static void requestPlayerCookOrder(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (!FieldOrders.blockCookOrder(var0, var2)) {
         if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var0)) {
            class_243 var3 = var2 != null ? var2.method_33571() : null;
            long var4 = var1.method_8510();
            List var6 = scanCookingStations(var1, var0.method_24515());
            List var7 = scanStorageChests(var1, var0.method_24515());
            boolean var8 = hasRawFoodInBag(var0);
            boolean var9 = findChestWithRawFood(var1, var7) != null;
            boolean var10 = hasTrackedOrNearbyFoodActivity(var0, var1, var6);
            if (!var8 && !var9 && !var10) {
               speak(var0, "Проверил мешок и сундуки рядом, сырой еды сейчас нет! Принеси мясо, рыбу или картошку, сразу пожарю!", "вопрос", 8, var3);
            } else {
               boolean var11 = hasStationKind(var1, var6, 3);
               boolean var12 = hasStationKind(var1, var6, 1) || hasStationKind(var1, var6, 2);
               boolean var13 = !var12 && !var11 && canPlaceOrCraftFieldFurnace(var0);
               boolean var14 = hasValidFuelInBag(var0.bag()) || findChestWithValidFuel(var1, var7) != null || hasAnyFurnaceWithFuel(var1, var6);
               if (!var11 && !var12 && !var13) {
                  speak(
                     var0, "Рядом нет ни печки, ни коптильни, ни костра! Поставь рядом или дай 8 булыжника и топливо, я сам сделаю печку!", "вопрос", 8, var3
                  );
               } else if ((var8 || var9) && !var11 && !var14) {
                  speak(var0, "Сырая еда есть, а топлива нигде нет! Подкинь угля, досок, палок или зажги костёр!", "грусть", 14, var3);
               } else {
                  cancelCompetingOrdersForCook(var0, true);
                  if (var0.method_5765()) {
                     var0.method_5848();
                  }

                  BoryaCookingHelper.CookJob var15 = new BoryaCookingHelper.CookJob();
                  var15.mode = BoryaCookingHelper.CookMode.PLAYER_ORDER;
                  var15.phase = BoryaCookingHelper.Phase.FIND_WORK;
                  var15.playerUuid = var2 != null ? var2.method_5667() : null;
                  var15.startedTick = var4;
                  var15.untilTick = var4 + 4800L;
                  var15.pullChestsAllowed = true;
                  var15.cachedStations = var6;
                  var15.cachedChests = var7;
                  var15.cachedScanTick = var4;
                  ACTIVE_JOBS.put(var0.method_5667(), var15);
                  String var16 = ORDER_START_LINES[RNG.nextInt(ORDER_START_LINES.length)];
                  speak(var0, var16, "радость", 9, var3);
               }
            }
         }
      }
   }

   public static boolean canCookNearbyOrField(BoryaEntity var0, class_3218 var1) {
      if (!FieldOrders.canCookFood()) {
         return false;
      }

      if (var0 != null && var1 != null && hasRawFoodInBag(var0)) {
         long var2 = var1.method_8510();
         long[] var4 = CAN_COOK_CACHE.get(var0.method_5667());
         if (var4 != null && var2 < var4[0]) {
            return var4[1] != 0L;
         }

         List var5 = scanCookingStations(var1, var0.method_24515());
         boolean var6;
         if (findBestCampfireToLoad(var1, var5) != null) {
            var6 = true;
         } else {
            boolean var7 = hasValidFuelInBag(var0.bag());
            boolean var8 = var7 || findChestWithValidFuel(var1, scanStorageChests(var1, var0.method_24515())) != null;
            class_2338 var9 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var8);
            var6 = var9 != null;
         }

         CAN_COOK_CACHE.put(var0.method_5667(), new long[]{var2 + 60L, var6 ? 1L : 0L});
         return var6;
      } else {
         return false;
      }
   }

   public static boolean tryStartHungryCook(BoryaEntity var0, class_3218 var1) {
      if (!FieldOrders.canCookFood()) {
         return false;
      }

      if (var0 == null || var1 == null || BoryaCombatHelper.isUnavailable(var0)) {
         return false;
      }

      if (isCookingActive(var0)) {
         return true;
      }

      if (!BoryaPetHelper.isAnyPetSessionActive(var0) && !CreeperRepairHelper.isRepairing(var0)) {
         if (var0.method_5968() != null && var0.method_5968().method_5805() && var0.method_5858(var0.method_5968()) <= 36.0) {
            return false;
         }

         if (!hasRawFoodInBag(var0)) {
            return false;
         }

         long var2 = var1.method_8510();
         Long var4 = AUTO_RETRY_BACKOFF_UNTIL.get(var0.method_5667());
         if (var4 != null && var2 < var4) {
            return false;
         }

         Long var5 = LAST_HUNGRY_COOK_TRY.get(var0.method_5667());
         if (var5 != null && var2 - var5 < 200L) {
            return false;
         }

         LAST_HUNGRY_COOK_TRY.put(var0.method_5667(), var2);
         List var6 = scanCookingStations(var1, var0.method_24515());
         boolean var7 = findBestCampfireToLoad(var1, var6) != null;
         boolean var8 = hasValidFuelInBag(var0.bag());
         List var9 = var8 ? new ArrayList() : scanStorageChests(var1, var0.method_24515());
         boolean var10 = var8 || findChestWithValidFuel(var1, var9) != null;
         boolean var11 = findBestFurnaceOrSmokerToLoad(var1, var6, var0.bag(), var10) != null;
         boolean var12 = hasStationKind(var1, var6, 1) || hasStationKind(var1, var6, 2);
         boolean var13 = false;
         if (!var7 && !var11 && !var13) {
            Long var16 = LAST_NO_STATION_WARN.get(var0.method_5667());
            if (var16 == null || var2 - var16 >= 2400L) {
               LAST_NO_STATION_WARN.put(var0.method_5667(), var2);
               if (var12 && !var10) {
                  speak(var0, "Хочу пожарить еду, но топлива для печки нет! Сырую кушать не хочется!", "грусть", 14, null);
               }
            }

            return false;
         } else {
            cancelCompetingOrdersForCook(var0, false);
            if (var0.method_5765()) {
               var0.method_5848();
            }

            BoryaCookingHelper.CookJob var14 = new BoryaCookingHelper.CookJob();
            var14.mode = BoryaCookingHelper.CookMode.HUNGRY_SELF;
            var14.phase = BoryaCookingHelper.Phase.FIND_WORK;
            var14.startedTick = var2;
            var14.untilTick = var2 + 2400L;
            var14.pullChestsAllowed = false;
            var14.cachedStations = var6;
            var14.cachedChests = var9;
            var14.cachedScanTick = var2;
            ACTIVE_JOBS.put(var0.method_5667(), var14);
            String var15;
            if (var13) {
               var15 = HUNGRY_CRAFT_FURNACE_LINES[RNG.nextInt(HUNGRY_CRAFT_FURNACE_LINES.length)];
            } else if (!var11 && var7) {
               var15 = HUNGRY_COOK_CAMPFIRE_LINES[RNG.nextInt(HUNGRY_COOK_CAMPFIRE_LINES.length)];
            } else {
               var15 = HUNGRY_COOK_FURNACE_LINES[RNG.nextInt(HUNGRY_COOK_FURNACE_LINES.length)];
            }

            speakThrottled(var0, var1, var15, "радость", 9, null, 500L);
            return true;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         if (BoryaCombatHelper.isUnavailable(var0) || !var0.method_5805() || var0.method_6113()) {
            cancelCooking(var0);
         } else if (!BoryaPetHelper.isAnyPetSessionActive(var0) && !CreeperRepairHelper.isRepairing(var0) && !BoryaSmartChestHelper.isActive(var0)) {
            long var2 = var1.method_8510();
            BoryaCookingHelper.CookJob var4 = ACTIVE_JOBS.get(var0.method_5667());
            if (var4 != null) {
               tickActiveJob(var0, var1, var2, var4);
            } else {
               Long var5 = LAST_IDLE_CHECK.get(var0.method_5667());
               if (var5 == null || var2 - var5 >= 160L) {
                  LAST_IDLE_CHECK.put(var0.method_5667(), var2);
                  tryAutoIdleCookOrCollect(var0, var1, var2);
               }
            }
         }
      }
   }

   private static void tryAutoIdleCookOrCollect(BoryaEntity var0, class_3218 var1, long var2) {
      if (!var0.method_5765()
         && !BoryaSmartBrain.isExplicitStayMode(var0)
         && !BoryaSmeltHelper.isSmeltingActive(var0)
         && !BoryaSmeltHelper.isDeliveringFood(var0)
         && !BoryaOrderController.hasActivePlayerOrder(var0)
         && !GhastAndCommandFixes.isFollowingPlayer(var0)) {
         if (var0.method_5968() == null || !var0.method_5968().method_5805() || !(var0.method_5858(var0.method_5968()) <= 64.0)) {
            Set var4 = TRACKED_STATIONS.get(var0.method_5667());
            if (var4 != null && !var4.isEmpty()) {
               class_2338 var5 = null;
               Iterator var6 = var4.iterator();

               while (var6.hasNext()) {
                  class_2338 var7 = (class_2338)var6.next();
                  if (var1.method_8477(var7) && !(var7.method_10262(var0.method_24515()) > 400.0)) {
                     int var8 = getStationKind(var1, var7);
                     if (var8 == 0) {
                        var6.remove();
                     } else if (var8 != 3) {
                        class_2609 var18 = getFurnaceEntity(var1, var7);
                        if (var18 != null) {
                           boolean var10 = !var18.method_5438(2).method_7960();
                           boolean var11 = var18.method_5438(1).method_31574(class_1802.field_8550);
                           boolean var12 = var18.method_5438(0).method_7960();
                           if (var10 || var11) {
                              var5 = var7;
                              break;
                           }

                           if (var12) {
                              var6.remove();
                           }
                        } else {
                           var6.remove();
                        }
                     } else {
                        if (hasNearbyDroppedCookedFood(var1, var7)) {
                           var5 = var7;
                           break;
                        }

                        class_3924 var9 = getCampfireEntity(var1, var7);
                        if (var9 != null && countCampfireItems(var9) == 0) {
                           var6.remove();
                        }
                     }
                  }
               }

               if (var5 != null && canBagCollectFromStation(var0.bag(), var1, var5)) {
                  BoryaCookingHelper.CookJob var16 = new BoryaCookingHelper.CookJob();
                  var16.mode = BoryaCookingHelper.CookMode.AUTO_BAG;
                  var16.phase = BoryaCookingHelper.Phase.TEND_STATION;
                  var16.targetStation = var5;
                  var16.startedTick = var2;
                  var16.untilTick = var2 + 900L;
                  var16.pullChestsAllowed = false;
                  ACTIVE_JOBS.put(var0.method_5667(), var16);
                  return;
               }
            }

            Long var13 = AUTO_RETRY_BACKOFF_UNTIL.get(var0.method_5667());
            if (var13 == null || var2 >= var13) {
               if (hasRawFoodInBag(var0)) {
                  List var14 = scanCookingStations(var1, var0.method_24515());
                  if (!var14.isEmpty()) {
                     boolean var15 = findBestCampfireToLoad(var1, var14) != null;
                     boolean var17 = hasValidFuelInBag(var0.bag());
                     List var19 = var17 ? new ArrayList() : scanStorageChests(var1, var0.method_24515());
                     boolean var20 = var17 || findChestWithValidFuel(var1, var19) != null;
                     boolean var21 = findBestFurnaceOrSmokerToLoad(var1, var14, var0.bag(), var20) != null;
                     if (var15 || var21) {
                        BoryaCookingHelper.CookJob var22 = new BoryaCookingHelper.CookJob();
                        var22.mode = BoryaCookingHelper.CookMode.AUTO_BAG;
                        var22.phase = BoryaCookingHelper.Phase.FIND_WORK;
                        var22.startedTick = var2;
                        var22.untilTick = var2 + 2400L;
                        var22.pullChestsAllowed = false;
                        var22.cachedStations = var14;
                        var22.cachedChests = var19;
                        var22.cachedScanTick = var2;
                        ACTIVE_JOBS.put(var0.method_5667(), var22);
                        speakThrottled(
                           var0,
                           var1,
                           "У меня в мешке сырая еда, сейчас пожарю её, чтобы была вкусной!",
                           "радость",
                           9,
                           class_243.method_24953((class_2382)var14.get(0)),
                           600L
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickActiveJob(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var2 >= var4.untilTick) {
         finishJob(var0, var1, var4, var4.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER ? "Закончил готовку!" : null);
      } else {
         if (var0.method_5765()) {
            var0.method_5848();
         }

         class_1309 var5 = var0.method_5968();
         if (var5 == null || !var5.method_5805() || !(var0.method_5858(var5) <= 25.0)) {
            if (var2 >= var4.nextInterruptTick) {
               var4.nextInterruptTick = var2 + 20L;

               try {
                  PortalAndDimensionHelper.interruptCompetingTasks(var0);
               } catch (Throwable var12) {
               }
            }

            if (var2 >= var4.nextScoopTick) {
               var4.nextScoopTick = var2 + 10L;
               scoopNearbyCookedDrops(var0, var1, var0.method_24515(), 3.6, var4);
            }

            if (var4.cachedStations.isEmpty() || var2 - var4.cachedScanTick >= 80L) {
               var4.cachedStations = scanCookingStations(var1, var0.method_24515());
               var4.cachedChests = scanStorageChests(var1, var0.method_24515());
               var4.cachedScanTick = var2;
            }

            List var6 = var4.cachedStations;
            List var7 = var4.cachedChests;
            if (!var4.unreachable.isEmpty()) {
               ArrayList var8 = new ArrayList(var6.size());

               for (class_2338 var10 : var6) {
                  if (!var4.unreachable.contains(var10)) {
                     var8.add(var10);
                  }
               }

               var6 = var8;
               ArrayList var13 = new ArrayList(var7.size());

               for (class_2338 var11 : var7) {
                  if (!var4.unreachable.contains(var11)) {
                     var13.add(var11);
                  }
               }

               var7 = var13;
            }

            switch (var4.phase) {
               case FIND_WORK:
                  stepFindWork(var0, var1, var2, var4, var6, var7);
                  break;
               case PULL_CHEST:
                  stepPullChest(var0, var1, var2, var4);
                  break;
               case PLACE_FURNACE:
                  stepPlaceFurnace(var0, var1, var2, var4);
                  break;
               case TEND_STATION:
                  stepTendStation(var0, var1, var2, var4, var6, var7);
                  break;
               case WAIT_COOKING:
                  stepWaitCooking(var0, var1, var2, var4, var6);
                  break;
               case DEPOSIT_CHEST:
                  stepDepositChest(var0, var1, var2, var4);
            }
         }
      }
   }

   private static void stepFindWork(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4, List<class_2338> var5, List<class_2338> var6) {
      if (var2 - var4.lastActionTick >= 4L) {
         var4.lastActionTick = var2;
         if (var4.mode == BoryaCookingHelper.CookMode.HUNGRY_SELF && hasReadyFoodInBag(var0)) {
            class_2338 var7 = findStationWithReadyOutput(var0, var1, var5);
            if (var7 != null && canBagCollectFromStation(var0.bag(), var1, var7)) {
               var4.targetStation = var7;
               var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
               return;
            }

            double var8 = getSaturation(var0);
            int var10 = countReadyFoodInBag(var0.bag());
            if (var8 < 2.5 && var10 >= 1 || var8 < 5.0 && var10 >= 2) {
               finishJob(var0, var1, var4, "Ммм, поджарилось! Сейчас перекушу!");
               return;
            }
         }

         boolean var13 = hasValidFuelInBag(var0.bag()) || findChestWithValidFuel(var1, var6) != null;
         if (hasRawFoodInBag(var0)) {
            class_2338 var14 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var13);
            class_2338 var9 = findBestCampfireToLoad(var1, var5);
            class_2338 var20 = var14 != null ? var14 : var9;
            if (var20 != null) {
               int var11 = getStationKind(var1, var20);
               if (var11 != 3 && !furnaceHasFuelOrBurning(var1, var20) && !hasValidFuelInBag(var0.bag())) {
                  class_2338 var12 = findChestWithValidFuel(var1, var6);
                  if (var12 != null && hasFreeBagSpace(var0.bag())) {
                     var4.targetChest = var12;
                     var4.targetStation = var20;
                     var4.phase = BoryaCookingHelper.Phase.PULL_CHEST;
                     return;
                  }

                  if (var9 != null) {
                     var20 = var9;
                  } else if (var12 != null && !hasFreeBagSpace(var0.bag())) {
                     var20 = null;
                  }
               }

               if (var20 != null) {
                  var4.targetStation = var20;
                  var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
                  return;
               }
            }
         }

         if (var4.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER
            && var5.isEmpty()
            && canPlaceOrCraftFieldFurnace(var0)
            && var13
            && (hasRawFoodInBag(var0) || var4.pullChestsAllowed && findChestWithRawFood(var1, var6) != null)) {
            class_2338 var15 = findSafePlaceSpot(var1, var0.method_24515());
            if (var15 != null) {
               var4.placeSpot = var15;
               var4.phase = BoryaCookingHelper.Phase.PLACE_FURNACE;
               return;
            }
         }

         if (var4.pullChestsAllowed && hasFreeBagSpace(var0.bag())) {
            class_2338 var16 = findBestFurnaceOrSmokerToLoad(var1, var5, null, var13);
            if (var16 == null) {
               var16 = findBestCampfireToLoad(var1, var5);
            }

            if (var16 != null) {
               class_2338 var18 = findChestWithRawFood(var1, var6);
               if (var18 != null) {
                  var4.targetChest = var18;
                  var4.targetStation = var16;
                  var4.phase = BoryaCookingHelper.Phase.PULL_CHEST;
                  return;
               }
            }
         }

         class_2338 var17 = findStationWithReadyOutput(var0, var1, var5);
         if (var17 != null && canBagCollectFromStation(var0.bag(), var1, var17)) {
            var4.targetStation = var17;
            var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
         } else {
            class_2338 var19 = findActivelyCookingStation(var0, var1, var5);
            if (var19 != null) {
               var4.targetStation = var19;
               var4.waitSinceTick = var2;
               var4.phase = BoryaCookingHelper.Phase.WAIT_COOKING;
            } else {
               class_1799 var21 = findFirstCookedOutputInBag(var0.bag());
               if (!var4.depositFailed && var4.mode != BoryaCookingHelper.CookMode.HUNGRY_SELF && !var21.method_7960() && countReadyFoodInBag(var0.bag()) > 32) {
                  class_2338 var22 = findBestFoodDepositChest(var1, var21, var6);
                  if (var22 != null) {
                     var4.targetChest = var22;
                     var4.phase = BoryaCookingHelper.Phase.DEPOSIT_CHEST;
                     return;
                  }
               }

               String var23 = null;
               if (var4.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER) {
                  if (var4.totalCollected <= 0 && var4.totalLoaded <= 0) {
                     var23 = "Вся еда уже готова, сырого больше не осталось!";
                  } else {
                     var23 = ORDER_DONE_LINES[RNG.nextInt(ORDER_DONE_LINES.length)];
                  }
               } else if (var4.mode == BoryaCookingHelper.CookMode.HUNGRY_SELF && hasReadyFoodInBag(var0)) {
                  var23 = "Пожарил! Теперь можно вкусно поесть!";
               }

               finishJob(var0, var1, var4, var23);
            }
         }
      }
   }

   private static void stepPullChest(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.targetChest == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.targetChest, var2, var4)) {
         if (var2 - var4.lastActionTick >= 5L) {
            var4.lastActionTick = var2;
            class_1263 var5 = resolveStorage(var1, var4.targetChest);
            if (var5 == null) {
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            } else {
               stopAndLookAt(var0, var1, var4.targetChest);
               if (!hasValidFuelInBag(var0.bag()) && hasFreeBagSpace(var0.bag())) {
                  int var6 = Math.max(8, countRawFoodInBag(var0.bag()));
                  class_1799 var7 = extractBestFuel(var5, var6);
                  if (!var7.method_7960()) {
                     class_1799 var8 = insertInto(var0.bag(), var7);
                     if (!var8.method_7960()) {
                        insertInto(var5, var8);
                     }
                  }
               }

               if (var4.pullChestsAllowed && !hasRawFoodInBag(var0) && hasFreeBagSpace(var0.bag())) {
                  class_1799 var9 = extractOneKind(var5, BoryaCookingHelper::isCookableRawFood, 64);
                  if (!var9.method_7960()) {
                     class_1799 var10 = insertInto(var0.bag(), var9);
                     if (!var10.method_7960()) {
                        insertInto(var5, var10);
                     }
                  }
               }

               var5.method_5431();
               var0.bag().method_5431();
               var4.targetChest = null;
               if (var4.targetStation != null && getStationKind(var1, var4.targetStation) != 0) {
                  var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
               } else {
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               }
            }
         }
      }
   }

   private static void stepPlaceFurnace(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.placeSpot == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.placeSpot, var2, var4)) {
         if (var2 - var4.lastActionTick >= 6L) {
            var4.lastActionTick = var2;
            if (!isSafeToPlaceAt(var1, var4.placeSpot)) {
               var4.placeSpot = findSafePlaceSpot(var1, var0.method_24515());
               if (var4.placeSpot == null) {
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               }
            } else {
               class_1263 var5 = var0.bag();
               class_2248 var6 = null;
               if (consumeExactItem(var5, class_1802.field_16309, 1)) {
                  var6 = class_2246.field_16334;
               } else if (consumeExactItem(var5, class_1802.field_8732, 1)) {
                  var6 = class_2246.field_10181;
               } else if (consumeFurnaceStone(var5, 8)) {
                  var6 = class_2246.field_10181;
                  if (!var4.spokeCraft) {
                     var4.spokeCraft = true;
                     speak(var0, "Скрафтил печку из 8 булыжника, сейчас пожарю еду!", "радость", 9, class_243.method_24953(var4.placeSpot));
                  }
               }

               if (var6 == null) {
                  var4.placeSpot = null;
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               } else {
                  stopAndLookAt(var0, var1, var4.placeSpot);
                  class_2350 var7 = var0.method_5735().method_10153();
                  class_2680 var8 = var6.method_9564();
                  if (var6 == class_2246.field_16334 && var8.method_28498(class_3716.field_11104)) {
                     var8 = (class_2680)var8.method_11657(class_3716.field_11104, var7);
                  } else if (var6 == class_2246.field_10181 && var8.method_28498(class_3865.field_11104)) {
                     var8 = (class_2680)var8.method_11657(class_3865.field_11104, var7);
                  }

                  var1.method_8652(var4.placeSpot, var8, 3);
                  var1.method_8396(null, var4.placeSpot, class_3417.field_14574, class_3419.field_15245, 1.0F, 1.0F);
                  var5.method_5431();
                  var4.targetStation = var4.placeSpot.method_10062();
                  var4.placeSpot = null;
                  var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
               }
            }
         }
      }
   }

   private static void stepTendStation(
      BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4, List<class_2338> var5, List<class_2338> var6
   ) {
      if (var4.targetStation == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else {
         int var7 = getStationKind(var1, var4.targetStation);
         if (var7 == 0) {
            var4.targetStation = null;
            var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
         } else if (moveCloser(var0, var4.targetStation, var2, var4)) {
            if (var2 - var4.lastActionTick >= 5L) {
               var4.lastActionTick = var2;
               stopAndLookAt(var0, var1, var4.targetStation);
               if (var7 == 3) {
                  tendCampfire(var0, var1, var4);
               } else {
                  class_2609 var8 = getFurnaceEntity(var1, var4.targetStation);
                  if (var8 == null) {
                     var4.targetStation = null;
                     var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                  } else {
                     int var9 = collectFurnaceOutput(var0, var1, var8, var4.targetStation);
                     var4.totalCollected += var9;
                     int var10 = loadRawFoodIntoFurnace(var0.bag(), var8);
                     if (var10 > 0) {
                        var4.totalLoaded += var10;
                        trackStation(var0, var4.targetStation);
                     }

                     class_1799 var11 = var8.method_5438(0);
                     if (!var11.method_7960() && isCookableRawFood(var11)) {
                        trackStation(var0, var4.targetStation);
                        if (!furnaceHasFuelOrBurning(var1, var4.targetStation)) {
                           int var12 = loadFuelIntoFurnace(var0.bag(), var8, var11.method_7947());
                           if (var12 <= 0) {
                              class_2338 var13 = findChestWithValidFuel(var1, var6);
                              if (var13 != null && hasFreeBagSpace(var0.bag())) {
                                 var4.targetChest = var13;
                                 var4.phase = BoryaCookingHelper.Phase.PULL_CHEST;
                                 return;
                              }

                              class_1799 var14 = var8.method_5438(0).method_7972();
                              var8.method_5447(0, class_1799.field_8037);
                              var8.method_5431();
                              class_1799 var15 = insertInto(var0.bag(), var14);
                              if (!var15.method_7960()) {
                                 var1.method_8649(new class_1542(var1, var0.method_23317(), var0.method_23318() + 0.4, var0.method_23321(), var15));
                              }

                              var0.bag().method_5431();
                              finishJob(var0, var1, var4, "Топливо закончилось! Подкинь угля или досок, и я дожарю!");
                              return;
                           }

                           var1.method_8396(null, var4.targetStation, class_3417.field_15006, class_3419.field_15245, 0.85F, 1.0F);
                        }
                     }

                     if (var8.method_5438(0).method_7960() && var8.method_5438(2).method_7960() && !var8.method_5438(1).method_31574(class_1802.field_8550)) {
                        untrackStation(var0, var4.targetStation);
                     }

                     var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                  }
               }
            }
         }
      }
   }

   private static void tendCampfire(BoryaEntity var0, class_3218 var1, BoryaCookingHelper.CookJob var2) {
      class_3924 var3 = getCampfireEntity(var1, var2.targetStation);
      if (var3 == null) {
         var2.targetStation = null;
         var2.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else {
         scoopNearbyCookedDrops(var0, var1, var2.targetStation, 4.5, var2);
         class_1263 var4 = var0.bag();
         int var5 = 0;

         for (int var6 = 0; var6 < 4 && countCampfireItems(var3) < 4; var6++) {
            int var7 = findFirstRawFoodSlot(var4);
            if (var7 < 0) {
               break;
            }

            class_1799 var8 = var4.method_5438(var7);
            Optional var9 = var3.method_17502(var8);
            if (var9.isEmpty()) {
               break;
            }

            class_1799 var10 = var8.method_46651(1);
            int var11 = ((class_3920)((class_8786)var9.get()).comp_1933()).method_8167();
            if (!var3.method_17503(var0, var10, var11)) {
               break;
            }

            var8.method_7934(1);
            if (var8.method_7960()) {
               var4.method_5447(var7, class_1799.field_8037);
            }

            var5++;
         }

         if (var5 > 0) {
            var4.method_5431();
            var2.totalLoaded += var5;
            trackStation(var0, var2.targetStation);
            var1.method_8396(null, var2.targetStation, class_3417.field_17483, class_3419.field_15245, 0.9F, 1.05F);
         }

         var2.phase = BoryaCookingHelper.Phase.FIND_WORK;
      }
   }

   private static void stepWaitCooking(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4, List<class_2338> var5) {
      if (var4.targetStation != null && getStationKind(var1, var4.targetStation) != 0) {
         double var6 = Math.abs(var0.method_23318() - var4.targetStation.method_10264());
         if (!(var0.method_24515().method_10262(var4.targetStation) > 12.25) && !(var6 > 1.85)) {
            var0.method_5942().method_6340();
            class_243 var8 = class_243.method_24953(var4.targetStation);
            double var9 = (var8.field_1352 - var0.method_23317()) * (var8.field_1352 - var0.method_23317())
               + (var8.field_1350 - var0.method_23321()) * (var8.field_1350 - var0.method_23321());
            if (var9 >= 0.25) {
               var0.method_5988().method_6230(var8.field_1352, var8.field_1351, var8.field_1350, 12.0F, 12.0F);
               if (var2 % 10L == 0L && var0.eyes() != null) {
                  var0.eyes().смотреть(var8, false);
               }
            }
         } else {
            moveCloser(var0, var4.targetStation, var2, var4);
         }

         int var14 = scoopNearbyCookedDrops(var0, var1, var4.targetStation, 4.5, var4);
         if (var14 > 0) {
            var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
         } else if (var2 - var4.lastActionTick >= 15L) {
            var4.lastActionTick = var2;
            if (hasRawFoodInBag(var0)) {
               List var15 = scanStorageChests(var1, var0.method_24515());
               boolean var10 = hasValidFuelInBag(var0.bag()) || findChestWithValidFuel(var1, var15) != null;
               class_2338 var11 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var10);
               if (var11 == null) {
                  var11 = findBestCampfireToLoad(var1, var5);
               }

               if (var11 != null) {
                  var4.targetStation = var11;
                  var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
                  return;
               }
            }

            int var16 = getStationKind(var1, var4.targetStation);
            if (var16 == 3) {
               class_3924 var18 = getCampfireEntity(var1, var4.targetStation);
               if (var18 == null || countCampfireItems(var18) == 0) {
                  scoopNearbyCookedDrops(var0, var1, var4.targetStation, 5.0, var4);
                  untrackStation(var0, var4.targetStation);
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               }
            } else {
               class_2609 var17 = getFurnaceEntity(var1, var4.targetStation);
               if (var17 == null) {
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               } else {
                  class_1799 var19 = var17.method_5438(2);
                  boolean var12 = !var19.method_7960() && (isCookedOutput(var19) || isTracked(var0, var4.targetStation));
                  boolean var13 = var17.method_5438(0).method_7960();
                  if (!var12
                     || !canBagAcceptAny(var0.bag(), var19)
                     || !var13 && (var4.mode != BoryaCookingHelper.CookMode.HUNGRY_SELF || var19.method_7947() < 2) && var19.method_7947() < 8) {
                     if (var12 && var13 && !canBagAcceptAny(var0.bag(), var19)) {
                        var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                     } else if (!var13 && !furnaceHasFuelOrBurning(var1, var4.targetStation)) {
                        var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
                     } else if (var13 && !var12) {
                        untrackStation(var0, var4.targetStation);
                        var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                     } else {
                        if (var2 - var4.waitSinceTick > 900L && !var12) {
                           var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                        }
                     }
                  } else {
                     var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
                  }
               }
            }
         }
      } else {
         var4.targetStation = null;
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      }
   }

   private static void stepDepositChest(BoryaEntity var0, class_3218 var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.targetChest == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.targetChest, var2, var4)) {
         if (var2 - var4.lastActionTick >= 5L) {
            var4.lastActionTick = var2;
            class_1263 var5 = resolveStorage(var1, var4.targetChest);
            if (var5 == null) {
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            } else {
               stopAndLookAt(var0, var1, var4.targetChest);
               class_1263 var6 = var0.bag();
               int var7 = countReadyFoodInBag(var6);
               int var8 = Math.max(0, var7 - 32);
               int var9 = 0;
               int var10 = AddonBoryaState.mainBagLimit(var6);

               for (int var11 = 0; var11 < var10 && var8 > 0; var11++) {
                  class_1799 var12 = var6.method_5438(var11);
                  if (isCookedOutput(var12)) {
                     int var13 = Math.min(var12.method_7947(), var8);
                     class_1799 var14 = var12.method_46651(var13);
                     class_1799 var15 = insertInto(var5, var14);
                     int var16 = var13 - var15.method_7947();
                     if (var16 > 0) {
                        var12.method_7934(var16);
                        if (var12.method_7960()) {
                           var6.method_5447(var11, class_1799.field_8037);
                        }

                        var8 -= var16;
                        var9 += var16;
                     }
                  }
               }

               if (var9 == 0) {
                  var4.depositFailed = true;
               }

               var5.method_5431();
               var6.method_5431();
               BoryaSmeltHelper.rememberSortedChest(var0, var1, var4.targetChest, var5);
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            }
         }
      }
   }

   private static void finishJob(BoryaEntity var0, class_3218 var1, BoryaCookingHelper.CookJob var2, String var3) {
      ACTIVE_JOBS.remove(var0.method_5667());
      long var4 = var1.method_8510();
      if (var2.mode != BoryaCookingHelper.CookMode.PLAYER_ORDER && var2.totalLoaded == 0 && var2.totalCollected == 0) {
         AUTO_RETRY_BACKOFF_UNTIL.put(var0.method_5667(), var4 + 600L);
      }

      try {
         var0.stop();
         var0.method_5942().method_6340();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      } catch (Throwable var9) {
      }

      if (var3 != null && !var3.isEmpty()) {
         class_243 var6 = null;
         if (var2.playerUuid != null && var1.method_14190(var2.playerUuid) instanceof class_3222 var7) {
            var6 = var7.method_33571();
         }

         if (var2.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER) {
            speak(var0, var3, "радость", 9, var6);
         } else {
            speakThrottled(var0, var1, var3, "радость", 9, var6, 300L);
         }
      }
   }

   private static int getStationKind(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         class_2248 var3 = var2.method_26204();
         if (var3 == class_2246.field_16334) {
            return 1;
         } else if (var3 == class_2246.field_10181) {
            return 2;
         } else {
            return (var3 == class_2246.field_17350 || var3 == class_2246.field_23860)
                  && var2.method_28498(class_3922.field_17352)
                  && Boolean.TRUE.equals(var2.method_11654(class_3922.field_17352))
               ? 3
               : 0;
         }
      } else {
         return 0;
      }
   }

   private static class_2609 getFurnaceEntity(class_3218 var0, class_2338 var1) {
      return var0.method_8321(var1) instanceof class_2609 var3 ? var3 : null;
   }

   private static class_3924 getCampfireEntity(class_3218 var0, class_2338 var1) {
      return var0.method_8321(var1) instanceof class_3924 var3 ? var3 : null;
   }

   private static List<class_2338> scanCookingStations(class_3218 var0, class_2338 var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && var1 != null) {
         int var3 = var1.method_10263();
         int var4 = var1.method_10264();
         int var5 = var1.method_10260();
         short var6 = 400;
         int var7 = var3 - 20 >> 4;
         int var8 = var3 + 20 >> 4;
         int var9 = var5 - 20 >> 4;
         int var10 = var5 + 20 >> 4;

         for (int var11 = var7; var11 <= var8; var11++) {
            for (int var12 = var9; var12 <= var10; var12++) {
               class_2818 var13 = var0.method_14178().method_21730(var11, var12);
               if (var13 != null) {
                  for (class_2586 var15 : var13.method_12214().values()) {
                     if (var15 instanceof class_2609 || var15 instanceof class_3924) {
                        class_2338 var16 = var15.method_11016();
                        int var17 = var16.method_10263() - var3;
                        int var18 = var16.method_10260() - var5;
                        int var19 = var16.method_10264() - var4;
                        if (var19 >= -5 && var19 <= 6 && var17 * var17 + var18 * var18 <= var6 && getStationKind(var0, var16) != 0) {
                           var2.add(var16.method_10062());
                        }
                     }
                  }
               }
            }
         }

         var2.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var1)));
         return var2;
      } else {
         return var2;
      }
   }

   private static boolean hasStationKind(class_3218 var0, List<class_2338> var1, int var2) {
      for (class_2338 var4 : var1) {
         if (getStationKind(var0, var4) == var2) {
            return true;
         }
      }

      return false;
   }

   private static class_2338 findBestFurnaceOrSmokerToLoad(class_3218 var0, List<class_2338> var1) {
      return findBestFurnaceOrSmokerToLoad(var0, var1, null, true);
   }

   private static class_2338 findBestFurnaceOrSmokerToLoad(class_3218 var0, List<class_2338> var1, class_1263 var2, boolean var3) {
      for (class_2338 var5 : var1) {
         if (getStationKind(var0, var5) == 1 && (var3 || furnaceHasFuelOrBurning(var0, var5)) && isFurnaceEmptyInput(var0, var5, var2)) {
            return var5;
         }
      }

      for (class_2338 var9 : var1) {
         if (getStationKind(var0, var9) == 2 && (var3 || furnaceHasFuelOrBurning(var0, var9)) && isFurnaceEmptyInput(var0, var9, var2)) {
            return var9;
         }
      }

      for (class_2338 var10 : var1) {
         if (getStationKind(var0, var10) == 1 && (var3 || furnaceHasFuelOrBurning(var0, var10)) && canTopUpFurnaceWithRawFood(var0, var10, var2)) {
            return var10;
         }
      }

      for (class_2338 var11 : var1) {
         if (getStationKind(var0, var11) == 2 && (var3 || furnaceHasFuelOrBurning(var0, var11)) && canTopUpFurnaceWithRawFood(var0, var11, var2)) {
            return var11;
         }
      }

      return null;
   }

   private static class_2338 findBestCampfireToLoad(class_3218 var0, List<class_2338> var1) {
      for (class_2338 var3 : var1) {
         if (getStationKind(var0, var3) == 3) {
            class_3924 var4 = getCampfireEntity(var0, var3);
            if (var4 != null && countCampfireItems(var4) < 4) {
               return var3;
            }
         }
      }

      return null;
   }

   private static boolean isFurnaceEmptyInput(class_3218 var0, class_2338 var1, class_1263 var2) {
      class_2609 var3 = getFurnaceEntity(var0, var1);
      if (var3 != null && var3.method_5438(0).method_7960()) {
         class_1799 var4 = var3.method_5438(2);
         if (!var4.method_7960()) {
            if (!isCookedOutput(var4)) {
               return false;
            }

            if (var2 != null && !canBagAcceptAny(var2, var4)) {
               return false;
            }
         }

         class_1799 var5 = var3.method_5438(1);
         return !var5.method_31574(class_1802.field_8550) || var2 == null || canBagAcceptAny(var2, var5);
      } else {
         return false;
      }
   }

   private static boolean canTopUpFurnaceWithRawFood(class_3218 var0, class_2338 var1, class_1263 var2) {
      class_2609 var3 = getFurnaceEntity(var0, var1);
      if (var3 == null) {
         return false;
      }

      class_1799 var4 = var3.method_5438(0);
      if (!var4.method_7960() && isCookableRawFood(var4) && var4.method_7947() < var4.method_7914()) {
         class_1799 var5 = var3.method_5438(2);
         if (!var5.method_7960() && !isCookedOutput(var5)) {
            return false;
         } else {
            return var2 != null ? hasMatching(var2, var1x -> class_1799.method_31577(var1x, var4)) : true;
         }
      } else {
         return false;
      }
   }

   private static boolean furnaceHasFuelOrBurning(class_3218 var0, class_2338 var1) {
      class_2609 var2 = getFurnaceEntity(var0, var1);
      if (var2 == null) {
         return false;
      }

      class_1799 var3 = var2.method_5438(1);
      if (!var3.method_7960() && !var3.method_31574(class_1802.field_8550) && class_2609.method_11195(var3)) {
         return true;
      }

      class_2680 var4 = var0.method_8320(var1);
      return var4.method_28498(class_3865.field_11105) && Boolean.TRUE.equals(var4.method_11654(class_3865.field_11105))
         ? true
         : var4.method_28498(class_3716.field_11105) && Boolean.TRUE.equals(var4.method_11654(class_3716.field_11105));
   }

   private static boolean hasAnyFurnaceWithFuel(class_3218 var0, List<class_2338> var1) {
      for (class_2338 var3 : var1) {
         int var4 = getStationKind(var0, var3);
         if ((var4 == 1 || var4 == 2) && furnaceHasFuelOrBurning(var0, var3)) {
            return true;
         }
      }

      return false;
   }

   private static class_2338 findStationWithReadyOutput(BoryaEntity var0, class_3218 var1, List<class_2338> var2) {
      for (class_2338 var4 : var2) {
         int var5 = getStationKind(var1, var4);
         if (var5 == 1 || var5 == 2) {
            class_2609 var6 = getFurnaceEntity(var1, var4);
            if (var6 != null) {
               class_1799 var7 = var6.method_5438(2);
               boolean var8 = !var7.method_7960() && (isCookedOutput(var7) || isTracked(var0, var4));
               boolean var9 = var6.method_5438(1).method_31574(class_1802.field_8550) && isTracked(var0, var4);
               if (var8 || var9) {
                  return var4;
               }
            }
         } else if (var5 == 3 && hasNearbyDroppedCookedFood(var1, var4)) {
            return var4;
         }
      }

      return null;
   }

   private static class_2338 findActivelyCookingStation(BoryaEntity var0, class_3218 var1, List<class_2338> var2) {
      for (class_2338 var4 : var2) {
         int var5 = getStationKind(var1, var4);
         if (var5 == 1 || var5 == 2) {
            class_2609 var8 = getFurnaceEntity(var1, var4);
            if (var8 != null && isCookableRawFood(var8.method_5438(0)) && furnaceHasFuelOrBurning(var1, var4)) {
               class_1799 var7 = var8.method_5438(2);
               if (var7.method_7960() || isCookedOutput(var7) && var7.method_7947() < var7.method_7914()) {
                  return var4;
               }
            }
         } else if (var5 == 3) {
            class_3924 var6 = getCampfireEntity(var1, var4);
            if (var6 != null && countCampfireItems(var6) > 0 && isTracked(var0, var4)) {
               return var4;
            }
         }
      }

      return null;
   }

   private static boolean hasTrackedOrNearbyFoodActivity(BoryaEntity var0, class_3218 var1, List<class_2338> var2) {
      return findStationWithReadyOutput(var0, var1, var2) != null || findActivelyCookingStation(var0, var1, var2) != null;
   }

   private static int countCampfireItems(class_3924 var0) {
      int var1 = 0;

      for (class_1799 var4 : var0.method_17505()) {
         if (!var4.method_7960()) {
            var1++;
         }
      }

      return var1;
   }

   private static boolean hasNearbyDroppedCookedFood(class_3218 var0, class_2338 var1) {
      class_238 var2 = new class_238(var1).method_1009(4.2, 2.5, 4.2);
      List var3 = var0.method_8390(class_1542.class, var2, var0x -> var0x != null && var0x.method_5805() && isCookedOutput(var0x.method_6983()));
      return !var3.isEmpty();
   }

   private static int scoopNearbyCookedDrops(BoryaEntity var0, class_3218 var1, class_2338 var2, double var3, BoryaCookingHelper.CookJob var5) {
      class_238 var6 = new class_238(var2).method_1009(var3, 2.5, var3);
      List var7 = var1.method_8390(class_1542.class, var6, var0x -> var0x != null && var0x.method_5805() && isCookedOutput(var0x.method_6983()));
      if (var7.isEmpty()) {
         return 0;
      }

      int var8 = 0;
      class_1263 var9 = var0.bag();

      for (class_1542 var11 : var7) {
         class_1799 var12 = var11.method_6983().method_7972();
         int var13 = var12.method_7947();
         class_1799 var14 = insertInto(var9, var12);
         int var15 = var13 - var14.method_7947();
         if (var15 > 0) {
            var8 += var15;
            if (var5 != null) {
               var5.totalCollected += var15;
            }

            if (var14.method_7960()) {
               var11.method_31472();
            } else {
               var11.method_6979(var14);
            }
         }
      }

      if (var8 > 0) {
         var9.method_5431();
         var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.7F, 1.15F);
         var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.35, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
      }

      return var8;
   }

   private static int collectFurnaceOutput(BoryaEntity var0, class_3218 var1, class_2609 var2, class_2338 var3) {
      class_1263 var4 = var0.bag();
      int var5 = 0;
      class_1799 var6 = var2.method_5438(2);
      if (!var6.method_7960() && (isCookedOutput(var6) || isTracked(var0, var3))) {
         int var7 = var6.method_7947();
         class_1799 var8 = insertInto(var4, var6.method_7972());
         int var9 = var7 - var8.method_7947();
         if (var9 > 0) {
            var2.method_5447(2, var8);
            var2.method_5431();
            var5 += var9;

            try {
               BoryaXpShareHelper.onBoryaCollectedSmeltOutput(var0, var6, var9);
            } catch (Throwable var12) {
            }

            var1.method_8396(null, var3, class_3417.field_15197, class_3419.field_15248, 0.7F, 1.15F);
            var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.35, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
         }
      }

      class_1799 var13 = var2.method_5438(1);
      boolean var14 = false;
      if (!var13.method_7960() && var13.method_31574(class_1802.field_8550)) {
         int var15 = var13.method_7947();
         class_1799 var10 = insertInto(var4, var13.method_7972());
         int var11 = var15 - var10.method_7947();
         if (var11 > 0) {
            var2.method_5447(1, var10);
            var2.method_5431();
            var14 = true;
         }
      }

      if (var5 > 0 || var14) {
         var4.method_5431();
      }

      return var5;
   }

   private static int loadRawFoodIntoFurnace(class_1263 var0, class_2609 var1) {
      class_1799 var2 = var1.method_5438(0);
      if (!var2.method_7960()) {
         if (isCookableRawFood(var2) && var2.method_7947() < var2.method_7914()) {
            int var5 = var2.method_7914() - var2.method_7947();
            class_1799 var4 = extractSameItem(var0, var2, var5);
            if (!var4.method_7960()) {
               var2.method_7933(var4.method_7947());
               var1.method_5431();
               var0.method_5431();
               return var4.method_7947();
            } else {
               return 0;
            }
         } else {
            return 0;
         }
      } else {
         class_1799 var3 = extractOneKind(var0, BoryaCookingHelper::isCookableRawFood, 64);
         if (!var3.method_7960()) {
            var1.method_5447(0, var3);
            var1.method_5431();
            var0.method_5431();
            return var3.method_7947();
         } else {
            return 0;
         }
      }
   }

   private static int loadFuelIntoFurnace(class_1263 var0, class_2609 var1, int var2) {
      class_1799 var3 = var1.method_5438(1);
      if (!var3.method_7960()) {
         if (var3.method_31574(class_1802.field_8550) || var3.method_31574(class_1802.field_8187) || var3.method_7947() >= var3.method_7914()) {
            return 0;
         } else if (!isSafeFuel(var3)) {
            return 0;
         } else {
            int var6 = Math.min(8, var3.method_7914() - var3.method_7947());
            class_1799 var5 = extractSameItem(var0, var3, var6);
            if (!var5.method_7960()) {
               var3.method_7933(var5.method_7947());
               var1.method_5431();
               var0.method_5431();
               return var5.method_7947();
            } else {
               return 0;
            }
         }
      } else {
         class_1799 var4 = extractBestFuel(var0, var2);
         if (!var4.method_7960()) {
            var1.method_5447(1, var4);
            var1.method_5431();
            var0.method_5431();
            return var4.method_7947();
         } else {
            return 0;
         }
      }
   }

   public static boolean isSafeFuel(class_1799 var0) {
      if (var0 == null || var0.method_7960()) {
         return false;
      } else if (!class_2609.method_11195(var0)) {
         return false;
      } else {
         class_1792 var1 = var0.method_7909();
         if (var1 != class_1802.field_8713
            && var1 != class_1802.field_8665
            && var1 != class_1802.field_8797
            && var1 != class_1802.field_8894
            && var1 != class_1802.field_17533
            && var1 != class_1802.field_8187
            && var1 != class_1802.field_8600
            && var1 != class_1802.field_8648
            && var1 != class_1802.field_41066
            && var1 != class_1802.field_41065) {
            String var2 = itemPath(var0);
            return var2.endsWith("_planks")
               || var2.endsWith("_log")
               || var2.endsWith("_wood")
               || var2.endsWith("_slab")
                  && (
                     var2.contains("oak")
                        || var2.contains("spruce")
                        || var2.contains("birch")
                        || var2.contains("jungle")
                        || var2.contains("acacia")
                        || var2.contains("cherry")
                        || var2.contains("mangrove")
                        || var2.contains("bamboo")
                  );
         } else {
            return true;
         }
      }
   }

   private static boolean hasValidFuelInBag(class_1263 var0) {
      if (var0 == null) {
         return false;
      }

      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         if (isSafeFuel(var0.method_5438(var1))) {
            return true;
         }
      }

      return false;
   }

   private static class_1799 extractBestFuel(class_1263 var0, int var1) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      int var2 = Math.max(1, var1);
      int var3 = Math.max(1, Math.min(16, (var2 + 7) / 8));
      class_1799 var4 = extractExactItem(var0, class_1802.field_8713, var3);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractExactItem(var0, class_1802.field_8665, var3);
      if (!var4.method_7960()) {
         return var4;
      }

      if (var2 >= 16) {
         var4 = extractExactItem(var0, class_1802.field_17533, 1);
         if (!var4.method_7960()) {
            return var4;
         }

         var4 = extractExactItem(var0, class_1802.field_8797, 1);
         if (!var4.method_7960()) {
            return var4;
         }

         var4 = extractExactItem(var0, class_1802.field_8187, 1);
         if (!var4.method_7960()) {
            return var4;
         }
      }

      int var5 = Math.max(1, Math.min(8, (var2 + 11) / 12));
      var4 = extractExactItem(var0, class_1802.field_8894, var5);
      if (!var4.method_7960()) {
         return var4;
      }

      int var6 = Math.max(2, Math.min(24, (var2 * 2 + 2) / 3));
      var4 = extractOneKind(var0, var0x -> isSafeFuel(var0x) && itemPath(var0x).endsWith("_planks"), var6);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractOneKind(var0, var0x -> {
         if (!isSafeFuel(var0x)) {
            return false;
         }

         String var1x = itemPath(var0x);
         return var1x.endsWith("_log") || var1x.endsWith("_wood") || var0x.method_31574(class_1802.field_41066);
      }, var6);
      if (!var4.method_7960()) {
         return var4;
      }

      int var7 = Math.max(4, Math.min(32, var2 * 2));
      var4 = extractExactItem(var0, class_1802.field_8600, var7);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractExactItem(var0, class_1802.field_8648, var7);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractExactItem(var0, class_1802.field_17533, 1);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractExactItem(var0, class_1802.field_8797, 1);
      if (!var4.method_7960()) {
         return var4;
      }

      var4 = extractExactItem(var0, class_1802.field_8187, 1);
      return !var4.method_7960() ? var4 : extractOneKind(var0, BoryaCookingHelper::isSafeFuel, Math.min(16, var2));
   }

   private static boolean canPlaceOrCraftFieldFurnace(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         class_1263 var1 = var0.bag();
         return countItem(var1, class_1802.field_16309) < 1 && countItem(var1, class_1802.field_8732) < 1 ? countFurnaceStone(var1) >= 8 : true;
      } else {
         return false;
      }
   }

   private static int countFurnaceStone(class_1263 var0) {
      return countItem(var0, class_1802.field_20412) + countItem(var0, class_1802.field_29025) + countItem(var0, class_1802.field_23843);
   }

   private static boolean consumeFurnaceStone(class_1263 var0, int var1) {
      if (countFurnaceStone(var0) < var1) {
         return false;
      }

      int var2 = var1;
      var2 -= extractExactItem(var0, class_1802.field_20412, var2).method_7947();
      if (var2 > 0) {
         var2 -= extractExactItem(var0, class_1802.field_29025, var2).method_7947();
      }

      if (var2 > 0) {
         var2 -= extractExactItem(var0, class_1802.field_23843, var2).method_7947();
      }

      return var2 <= 0;
   }

   private static class_2338 findSafePlaceSpot(class_3218 var0, class_2338 var1) {
      for (int var2 = 1; var2 <= 3; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -1; var5 <= 1; var5++) {
                     class_2338 var6 = var1.method_10069(var3, var5, var4);
                     if (isSafeToPlaceAt(var0, var6)) {
                        return var6;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isSafeToPlaceAt(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      }

      class_2680 var2 = var0.method_8320(var1);
      if (!var2.method_26215() && !var2.method_45474()) {
         return false;
      }

      if (!var0.method_8316(var1).method_15769()) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1.method_10074());
      return var3.method_26206(var0, var1.method_10074(), class_2350.field_11036);
   }

   private static List<class_2338> scanStorageChests(class_3218 var0, class_2338 var1) {
      try {
         ArrayList var2 = new ArrayList<>(ChestSortLogic.findStorageChests(var0, var1, 20));
         var2.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var1)));
         return var2;
      } catch (Throwable var3) {
         return List.of();
      }
   }

   private static class_1263 resolveStorage(class_3218 var0, class_2338 var1) {
      try {
         return ChestSortLogic.resolveContainer(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static class_2338 findChestWithRawFood(class_3218 var0, List<class_2338> var1) {
      for (class_2338 var3 : var1) {
         class_1263 var4 = resolveStorage(var0, var3);
         if (var4 != null && hasMatching(var4, BoryaCookingHelper::isCookableRawFood)) {
            return var3;
         }
      }

      return null;
   }

   private static class_2338 findChestWithValidFuel(class_3218 var0, List<class_2338> var1) {
      for (class_2338 var3 : var1) {
         class_1263 var4 = resolveStorage(var0, var3);
         if (var4 != null && hasMatching(var4, BoryaCookingHelper::isSafeFuel)) {
            return var3;
         }
      }

      return null;
   }

   private static class_1799 findFirstCookedOutputInBag(class_1263 var0) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         class_1799 var2 = var0.method_5438(var1);
         if (!var2.method_7960() && isCookedOutput(var2)) {
            return var2.method_46651(1);
         }
      }

      return class_1799.field_8037;
   }

   private static boolean canBagAcceptAny(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            class_1799 var4 = var0.method_5438(var3);
            if (var4.method_7960() && var0.method_5437(var3, var1)) {
               return true;
            }

            int var5 = Math.min(var4.method_7914(), var0.method_5444());
            if (!var4.method_7960() && class_1799.method_31577(var4, var1) && var4.method_7947() < var5) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean canBagCollectFromStation(class_1263 var0, class_3218 var1, class_2338 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         int var3 = getStationKind(var1, var2);
         if (var3 == 3) {
            if (hasFreeBagSpace(var0)) {
               return true;
            }

            int var7 = AddonBoryaState.mainBagLimit(var0);

            for (int var8 = 0; var8 < var7; var8++) {
               class_1799 var9 = var0.method_5438(var8);
               if (!var9.method_7960() && isCookedOutput(var9) && var9.method_7947() < var9.method_7914()) {
                  return true;
               }
            }

            return false;
         } else {
            class_2609 var4 = getFurnaceEntity(var1, var2);
            if (var4 == null) {
               return false;
            }

            class_1799 var5 = var4.method_5438(2);
            if (!var5.method_7960() && canBagAcceptAny(var0, var5)) {
               return true;
            }

            class_1799 var6 = var4.method_5438(1);
            return !var6.method_7960() && var6.method_31574(class_1802.field_8550) && canBagAcceptAny(var0, var6);
         }
      } else {
         return false;
      }
   }

   private static class_2338 findBestFoodDepositChest(class_3218 var0, class_1799 var1, List<class_2338> var2) {
      class_1799 var3 = var1 != null && !var1.method_7960() ? var1 : new class_1799(class_1802.field_8176);
      class_2338 var4 = BoryaSmartChestHelper.findBestChestForItem(null, var0, var3, var2);
      if (var4 != null) {
         return var4;
      }

      class_2338 var5 = null;

      for (class_2338 var7 : var2) {
         class_1263 var8 = resolveStorage(var0, var7);
         if (var8 != null && canBagAcceptAny(var8, var3)) {
            if (hasMatching(var8, var0x -> isCookedOutput(var0x) || isCookableRawFood(var0x))) {
               return var7;
            }

            if (var5 == null) {
               var5 = var7;
            }
         }
      }

      return var5;
   }

   private static boolean hasMatching(class_1263 var0, Predicate<class_1799> var1) {
      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (!var3.method_7960() && var1.test(var3)) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasFreeBagSpace(class_1263 var0) {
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

   private static int findFirstRawFoodSlot(class_1263 var0) {
      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         if (isCookableRawFood(var0.method_5438(var1))) {
            return var1;
         }
      }

      return -1;
   }

   private static int countItem(class_1263 var0, class_1792 var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var4.method_31574(var1)) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static boolean consumeExactItem(class_1263 var0, class_1792 var1, int var2) {
      return countItem(var0, var1) < var2 ? false : extractExactItem(var0, var1, var2).method_7947() >= var2;
   }

   private static class_1799 extractExactItem(class_1263 var0, class_1792 var1, int var2) {
      if (var0 != null && var2 > 0) {
         class_1799 var3 = class_1799.field_8037;
         int var4 = var2;

         for (int var5 = 0; var5 < var0.method_5439() && var4 > 0; var5++) {
            class_1799 var6 = var0.method_5438(var5);
            if (!var6.method_7960() && var6.method_31574(var1)) {
               int var7 = Math.min(var4, var6.method_7947());
               if (var3.method_7960()) {
                  var3 = var6.method_46651(var7);
               } else {
                  var3.method_7933(var7);
               }

               var6.method_7934(var7);
               if (var6.method_7960()) {
                  var0.method_5447(var5, class_1799.field_8037);
               }

               var4 -= var7;
            }
         }

         if (!var3.method_7960()) {
            var0.method_5431();
         }

         return var3;
      } else {
         return class_1799.field_8037;
      }
   }

   private static class_1799 extractSameItem(class_1263 var0, class_1799 var1, int var2) {
      if (var0 != null && var1 != null && !var1.method_7960() && var2 > 0) {
         class_1799 var3 = class_1799.field_8037;
         int var4 = var2;

         for (int var5 = 0; var5 < var0.method_5439() && var4 > 0; var5++) {
            class_1799 var6 = var0.method_5438(var5);
            if (!var6.method_7960() && class_1799.method_31577(var6, var1)) {
               int var7 = Math.min(var4, var6.method_7947());
               if (var3.method_7960()) {
                  var3 = var6.method_46651(var7);
               } else {
                  var3.method_7933(var7);
               }

               var6.method_7934(var7);
               if (var6.method_7960()) {
                  var0.method_5447(var5, class_1799.field_8037);
               }

               var4 -= var7;
            }
         }

         if (!var3.method_7960()) {
            var0.method_5431();
         }

         return var3;
      } else {
         return class_1799.field_8037;
      }
   }

   private static class_1799 extractOneKind(class_1263 var0, Predicate<class_1799> var1, int var2) {
      if (var0 != null && var2 > 0) {
         class_1799 var3 = class_1799.field_8037;

         for (int var4 = 0; var4 < var0.method_5439(); var4++) {
            class_1799 var5 = var0.method_5438(var4);
            if (!var5.method_7960() && var1.test(var5)) {
               var3 = var5;
               break;
            }
         }

         return var3.method_7960() ? class_1799.field_8037 : extractSameItem(var0, var3, Math.min(var2, var3.method_7914()));
      } else {
         return class_1799.field_8037;
      }
   }

   private static class_1799 insertInto(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);
         class_1799 var3 = var1.method_7972();

         for (int var4 = 0; var4 < var2 && !var3.method_7960(); var4++) {
            class_1799 var5 = var0.method_5438(var4);
            if (!var5.method_7960() && class_1799.method_31577(var5, var3)) {
               int var6 = Math.min(var5.method_7914(), var0.method_5444()) - var5.method_7947();
               if (var6 > 0) {
                  int var7 = Math.min(var6, var3.method_7947());
                  var5.method_7933(var7);
                  var3.method_7934(var7);
               }
            }
         }

         for (int var8 = 0; var8 < var2 && !var3.method_7960(); var8++) {
            if (var0.method_5438(var8).method_7960() && var0.method_5437(var8, var3)) {
               int var9 = Math.min(var3.method_7914(), Math.min(var0.method_5444(), var3.method_7947()));
               var0.method_5447(var8, var3.method_7971(var9));
            }
         }

         var0.method_5431();
         return var3;
      } else {
         return var1 == null ? class_1799.field_8037 : var1;
      }
   }

   private static boolean moveCloser(BoryaEntity var0, class_2338 var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (!(var0.method_37908() instanceof class_3218 var5 && var1 != null)) {
         return false;
      } else {
         if (CoreBugFixHooks.hasDirectBlockReach(var0, var5, var1, 2.05, 1.55)) {
            var4.stuckTicks = 0;
            var4.noProgressTicks = 0;
            var4.progressTarget = null;
            var4.bestTargetDistSq = Double.MAX_VALUE;
            return true;
         }

         class_243 var10 = class_243.method_24953(var1);
         if (CoreBugFixHooks.hasLineOfSightToBlock(var0, var5, var1)) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var10);
         }

         if (var2 - var4.lastMoveTick >= 8L || var0.method_5942().method_6357() || var0.method_5799()) {
            var4.lastMoveTick = var2;
            CoreBugFixHooks.navigateToWorkTarget(var0, var5, var1, 1.12);
         }

         if (!var1.equals(var4.progressTarget)) {
            var4.progressTarget = var1.method_10062();
            var4.bestTargetDistSq = var0.method_5707(var10);
            var4.noProgressTicks = 0;
            var4.stuckTicks = 0;
         }

         if (var2 >= var4.nextMoveCheckTick) {
            var4.nextMoveCheckTick = var2 + 20L;
            class_243 var7 = var0.method_19538();
            double var8 = var7.method_1025(var10);
            if (var8 < var4.bestTargetDistSq - 0.55) {
               var4.bestTargetDistSq = var8;
               var4.noProgressTicks = 0;
            } else {
               var4.noProgressTicks += 20;
            }

            if (var4.lastStuckCheckPos != null && var7.method_1025(var4.lastStuckCheckPos) < 0.09) {
               var4.stuckTicks += 20;
            } else {
               var4.stuckTicks = 0;
            }

            var4.lastStuckCheckPos = var7;
            if (var4.stuckTicks >= 120 || var4.noProgressTicks >= 160) {
               var4.stuckTicks = 0;
               var4.noProgressTicks = 0;
               var4.progressTarget = null;
               var4.bestTargetDistSq = Double.MAX_VALUE;
               var0.stop();
               var0.method_5942().method_6340();
               var4.unreachable.add(var1.method_10062());
               var4.targetStation = null;
               var4.targetChest = null;
               var4.placeSpot = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            }
         }

         return false;
      }
   }

   private static void stopAndLookAt(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      var0.stop();
      var0.method_5942().method_6340();
      class_243 var3 = class_243.method_24953(var2);
      PortalAndDimensionHelper.facePointSmoothly(var0, var3);

      try {
         var0.eyes().разглядывать(var3, 30);
      } catch (Throwable var5) {
      }

      BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
   }

   private static void cancelCompetingOrdersForCook(BoryaEntity var0, boolean var1) {
      try {
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         if (var1) {
            BoryaPingHelper.cancelPingOrder(var0);
            CoopHuntHelper.cancelHunt(var0);
            AddonBoryaState.stopOrder(var0);
            GhastAndCommandFixes.cancelSpotAndFollowForExternalOrder(var0);
         }

         var0.stop();
         var0.method_5942().method_6340();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      } catch (Throwable var3) {
      }
   }

   private static void trackStation(BoryaEntity var0, class_2338 var1) {
      TRACKED_STATIONS.computeIfAbsent(var0.method_5667(), var0x -> ConcurrentHashMap.newKeySet()).add(var1.method_10062());
   }

   private static void untrackStation(BoryaEntity var0, class_2338 var1) {
      Set var2 = TRACKED_STATIONS.get(var0.method_5667());
      if (var2 != null) {
         var2.remove(var1);
      }
   }

   private static boolean isTracked(BoryaEntity var0, class_2338 var1) {
      Set var2 = TRACKED_STATIONS.get(var0.method_5667());
      return var2 != null && var2.contains(var1);
   }

   private static double getSaturation(BoryaEntity var0) {
      try {
         return var0.meters() != null ? var0.meters().value("сытость") : 10.0;
      } catch (Throwable var2) {
         return 10.0;
      }
   }

   private static String itemPath(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_2960 var1 = class_7923.field_41178.method_10221(var0.method_7909());
         return var1 != null ? var1.method_12832() : "";
      } else {
         return "";
      }
   }

   private static void speak(BoryaEntity var0, String var1, String var2, int var3, class_243 var4) {
      try {
         AddonSpeech.speakExact(var0, var1, var2, var3, null, var4);
      } catch (Throwable var6) {
      }
   }

   private static void speakThrottled(BoryaEntity var0, class_3218 var1, String var2, String var3, int var4, class_243 var5, long var6) {
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         if (var0.bubble() == null || !var0.bubble().говорит()) {
            long var8 = var1.method_8510();
            Long var10 = LAST_COOK_SPEAK_TICK.get(var0.method_5667());
            if (var10 == null || var8 - var10 >= var6) {
               LAST_COOK_SPEAK_TICK.put(var0.method_5667(), var8);
               speak(var0, var2, var3, var4, var5);
            }
         }
      }
   }

   private static final class CookJob {
      BoryaCookingHelper.CookMode mode;
      BoryaCookingHelper.Phase phase;
      UUID playerUuid;
      class_2338 targetStation;
      class_2338 targetChest;
      class_2338 placeSpot;
      long startedTick;
      long untilTick;
      long lastActionTick;
      long lastMoveTick;
      long waitSinceTick;
      int totalLoaded;
      int totalCollected;
      int stuckTicks;
      class_243 lastStuckCheckPos;
      class_2338 progressTarget;
      double bestTargetDistSq = Double.MAX_VALUE;
      int noProgressTicks;
      boolean pullChestsAllowed;
      boolean spokeCraft;
      boolean depositFailed;
      List<class_2338> cachedStations = List.of();
      List<class_2338> cachedChests = List.of();
      long cachedScanTick = -9999L;
      long nextInterruptTick = 0L;
      long nextScoopTick = 0L;
      long nextMoveCheckTick = 0L;
      final Set<class_2338> unreachable = new HashSet<>();
   }

   public enum CookMode {
      HUNGRY_SELF,
      PLAYER_ORDER,
      AUTO_BAG;
   }

   private enum Phase {
      FIND_WORK,
      PULL_CHEST,
      PLACE_FURNACE,
      TEND_STATION,
      WAIT_COOKING,
      DEPOSIT_CHEST;
   }
}
