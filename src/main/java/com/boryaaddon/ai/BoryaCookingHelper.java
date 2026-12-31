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
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SmokerBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeHolder;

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
   private static final Map<UUID, Set<BlockPos>> TRACKED_STATIONS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_IDLE_CHECK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_NO_STATION_WARN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_HUNGRY_COOK_TRY = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_COOK_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> AUTO_RETRY_BACKOFF_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, long[]> CAN_COOK_CACHE = new ConcurrentHashMap<>();
   private static final Set<Item> COOKABLE_RAW_FOODS = Set.of(
      Items.BEEF,
      Items.PORKCHOP,
      Items.MUTTON,
      Items.CHICKEN,
      Items.RABBIT,
      Items.COD,
      Items.SALMON,
      Items.POTATO,
      Items.KELP
   );
   private static final Set<Item> COOKED_FOOD_OUTPUTS = Set.of(
      Items.COOKED_BEEF,
      Items.COOKED_PORKCHOP,
      Items.COOKED_MUTTON,
      Items.COOKED_CHICKEN,
      Items.COOKED_RABBIT,
      Items.COOKED_COD,
      Items.COOKED_SALMON,
      Items.BAKED_POTATO,
      Items.DRIED_KELP
   );
   private static final Set<Item> DANGEROUS_OR_BAD_FOODS = Set.of(
      Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO, Items.PUFFERFISH, Items.CHORUS_FRUIT, Items.SUSPICIOUS_STEW
   );
   private static final Set<Item> PROTECTED_SPECIAL_FOODS = Set.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE);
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

   public static boolean isCookableRawFood(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && COOKABLE_RAW_FOODS.contains(var0.getItem());
   }

   public static boolean isCookedOutput(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && COOKED_FOOD_OUTPUTS.contains(var0.getItem());
   }

   public static boolean isDangerousRawOrBadFood(ItemStack var0) {
      return var0 != null && !var0.isEmpty() ? DANGEROUS_OR_BAD_FOODS.contains(var0.getItem()) : false;
   }

   public static boolean isReadyToEatFood(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (!Food.edible(var0)) {
         return false;
      } else {
         return !isCookableRawFood(var0) && !isDangerousRawOrBadFood(var0) ? !PROTECTED_SPECIAL_FOODS.contains(var0.getItem()) : false;
      }
   }

   public static boolean hasReadyFoodInBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         Container var1 = var0.bag();

         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            if (isReadyToEatFood(var1.getItem(var2))) {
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
         Container var1 = var0.bag();

         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            if (isCookableRawFood(var1.getItem(var2))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static int countReadyFoodInBag(Container var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (isReadyToEatFood(var3)) {
            var1 += var3.getCount();
         }
      }

      return var1;
   }

   public static int countRawFoodInBag(Container var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (isCookableRawFood(var3)) {
            var1 += var3.getCount();
         }
      }

      return var1;
   }

   public static double computeFoodReserve(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         double var1 = 0.0;
         Container var3 = var0.bag();

         for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
            ItemStack var5 = var3.getItem(var4);
            if (isReadyToEatFood(var5)) {
               var1 += Food.restores(var5) * var5.getCount();
            }
         }

         return var1;
      } else {
         return 0.0;
      }
   }

   public static ItemStack pickBestFoodToEat(BoryaEntity var0, double var1) {
      if (var0 != null && var0.bag() != null) {
         Container var3 = var0.bag();
         Meter var4 = var0.meters() != null ? var0.meters().get("сытость") : null;
         double var5 = var4 != null ? var4.max() : 10.0;
         double var7 = Math.max(0.5, var5 - var1);
         ItemStack var9 = ItemStack.EMPTY;
         double var10 = -1.0;
         ItemStack var12 = ItemStack.EMPTY;
         double var13 = Double.MAX_VALUE;

         for (int var15 = 0; var15 < var3.getContainerSize(); var15++) {
            ItemStack var16 = var3.getItem(var15);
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

         if (!var9.isEmpty()) {
            return var9;
         }

         if (!var12.isEmpty()) {
            return var12;
         }

         ItemStack var23 = ItemStack.EMPTY;
         double var24 = -1.0;
         ItemStack var18 = ItemStack.EMPTY;

         for (int var25 = 0; var25 < var3.getContainerSize(); var25++) {
            ItemStack var20 = var3.getItem(var25);
            if (isCookableRawFood(var20) && Food.edible(var20) && !(Food.restores(var20) <= 0.0)) {
               if (var20.is(Items.CHICKEN)) {
                  if (var18.isEmpty()) {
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

         boolean var26 = !var23.isEmpty() || !var18.isEmpty();
         if (!var26) {
            return ItemStack.EMPTY;
         } else if (var0.level() instanceof ServerLevel var27 && (isCookingActive(var0) || tryStartHungryCook(var0, var27))) {
            return ItemStack.EMPTY;
         } else if (!var23.isEmpty()) {
            return var23;
         } else {
            return !(var1 < 1.5) && !(var0.getHealth() <= 6.0F) ? ItemStack.EMPTY : var18;
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   public static boolean canSpeakRawChickenWarning(BoryaEntity var0) {
      if (var0 != null && var0.level() != null) {
         long var1 = var0.level().getGameTime();
         Long var3 = RAW_CHICKEN_WARN_COOLDOWN.get(var0.getUUID());
         if (var3 != null && var1 < var3) {
            return false;
         }

         RAW_CHICKEN_WARN_COOLDOWN.put(var0.getUUID(), var1 + 600L);
         return true;
      } else {
         return false;
      }
   }

   public static boolean shouldBlockFoodHunting(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var0.bag() != null) {
         if (isCookingActive(var0)) {
            return true;
         }

         if (hasReadyFoodInBag(var0)) {
            return true;
         }

         Container var2 = var0.bag();
         int var3 = 0;
         int var4 = AddonBoryaState.mainBagLimit(var2);

         for (int var5 = 0; var5 < var4; var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (!var6.isEmpty() && isCookableRawFood(var6) && Food.edible(var6)) {
               var3 += var6.getCount();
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
      return var0 == null ? false : ACTIVE_JOBS.containsKey(var0.getUUID());
   }

   public static void cancelCooking(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCookingHelper.CookJob var1 = ACTIVE_JOBS.remove(var0.getUUID());
         if (var1 != null) {
            try {
               var0.getNavigation().stop();
            } catch (Throwable var3) {
            }
         }
      }
   }

   public static void onBoryaHurt(BoryaEntity var0, LivingEntity var1) {
      if (var0 != null && var1 != null) {
         if (!(var1 instanceof Player)) {
            if (ACTIVE_JOBS.containsKey(var0.getUUID())) {
               cancelCooking(var0);
               if (var0.level() instanceof ServerLevel var2) {
                  LAST_HUNGRY_COOK_TRY.put(var0.getUUID(), var2.getGameTime() + 60L);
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
               var4.put(var0.getUUID(), var1);
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static BoryaEntity findNearestBorya(ServerLevel var0, ServerPlayer var1, double var2) {
      if (var0 != null && var1 != null) {
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var2);
         return var4 != null && !BoryaCombatHelper.isUnavailable(var4) ? var4 : null;
      } else {
         return null;
      }
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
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
            speak(var3, "Хорошо, останавливаю готовку! Что делаем дальше?", "спокойно", 3, var1.getEyePosition());
            return true;
         } else {
            return false;
         }
      }
   }

   public static void requestPlayerCookOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (!FieldOrders.blockCookOrder(var0, var2)) {
         if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var0)) {
            Vec3 var3 = var2 != null ? var2.getEyePosition() : null;
            long var4 = var1.getGameTime();
            List var6 = scanCookingStations(var1, var0.blockPosition());
            List var7 = scanStorageChests(var1, var0.blockPosition());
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
                  if (var0.isPassenger()) {
                     var0.stopRiding();
                  }

                  BoryaCookingHelper.CookJob var15 = new BoryaCookingHelper.CookJob();
                  var15.mode = BoryaCookingHelper.CookMode.PLAYER_ORDER;
                  var15.phase = BoryaCookingHelper.Phase.FIND_WORK;
                  var15.playerUuid = var2 != null ? var2.getUUID() : null;
                  var15.startedTick = var4;
                  var15.untilTick = var4 + 4800L;
                  var15.pullChestsAllowed = true;
                  var15.cachedStations = var6;
                  var15.cachedChests = var7;
                  var15.cachedScanTick = var4;
                  ACTIVE_JOBS.put(var0.getUUID(), var15);
                  String var16 = ORDER_START_LINES[RNG.nextInt(ORDER_START_LINES.length)];
                  speak(var0, var16, "радость", 9, var3);
               }
            }
         }
      }
   }

   public static boolean canCookNearbyOrField(BoryaEntity var0, ServerLevel var1) {
      if (!FieldOrders.canCookFood()) {
         return false;
      }

      if (var0 != null && var1 != null && hasRawFoodInBag(var0)) {
         long var2 = var1.getGameTime();
         long[] var4 = CAN_COOK_CACHE.get(var0.getUUID());
         if (var4 != null && var2 < var4[0]) {
            return var4[1] != 0L;
         }

         List var5 = scanCookingStations(var1, var0.blockPosition());
         boolean var6;
         if (findBestCampfireToLoad(var1, var5) != null) {
            var6 = true;
         } else {
            boolean var7 = hasValidFuelInBag(var0.bag());
            boolean var8 = var7 || findChestWithValidFuel(var1, scanStorageChests(var1, var0.blockPosition())) != null;
            BlockPos var9 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var8);
            var6 = var9 != null;
         }

         CAN_COOK_CACHE.put(var0.getUUID(), new long[]{var2 + 60L, var6 ? 1L : 0L});
         return var6;
      } else {
         return false;
      }
   }

   public static boolean tryStartHungryCook(BoryaEntity var0, ServerLevel var1) {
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
         if (var0.getTarget() != null && var0.getTarget().isAlive() && var0.distanceToSqr(var0.getTarget()) <= 36.0) {
            return false;
         }

         if (!hasRawFoodInBag(var0)) {
            return false;
         }

         long var2 = var1.getGameTime();
         Long var4 = AUTO_RETRY_BACKOFF_UNTIL.get(var0.getUUID());
         if (var4 != null && var2 < var4) {
            return false;
         }

         Long var5 = LAST_HUNGRY_COOK_TRY.get(var0.getUUID());
         if (var5 != null && var2 - var5 < 200L) {
            return false;
         }

         LAST_HUNGRY_COOK_TRY.put(var0.getUUID(), var2);
         List var6 = scanCookingStations(var1, var0.blockPosition());
         boolean var7 = findBestCampfireToLoad(var1, var6) != null;
         boolean var8 = hasValidFuelInBag(var0.bag());
         List var9 = var8 ? new ArrayList() : scanStorageChests(var1, var0.blockPosition());
         boolean var10 = var8 || findChestWithValidFuel(var1, var9) != null;
         boolean var11 = findBestFurnaceOrSmokerToLoad(var1, var6, var0.bag(), var10) != null;
         boolean var12 = hasStationKind(var1, var6, 1) || hasStationKind(var1, var6, 2);
         boolean var13 = false;
         if (!var7 && !var11 && !var13) {
            Long var16 = LAST_NO_STATION_WARN.get(var0.getUUID());
            if (var16 == null || var2 - var16 >= 2400L) {
               LAST_NO_STATION_WARN.put(var0.getUUID(), var2);
               if (var12 && !var10) {
                  speak(var0, "Хочу пожарить еду, но топлива для печки нет! Сырую кушать не хочется!", "грусть", 14, null);
               }
            }

            return false;
         } else {
            cancelCompetingOrdersForCook(var0, false);
            if (var0.isPassenger()) {
               var0.stopRiding();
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
            ACTIVE_JOBS.put(var0.getUUID(), var14);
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

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         if (BoryaCombatHelper.isUnavailable(var0) || !var0.isAlive() || var0.isSleeping()) {
            cancelCooking(var0);
         } else if (!BoryaPetHelper.isAnyPetSessionActive(var0) && !CreeperRepairHelper.isRepairing(var0) && !BoryaSmartChestHelper.isActive(var0)) {
            long var2 = var1.getGameTime();
            BoryaCookingHelper.CookJob var4 = ACTIVE_JOBS.get(var0.getUUID());
            if (var4 != null) {
               tickActiveJob(var0, var1, var2, var4);
            } else {
               Long var5 = LAST_IDLE_CHECK.get(var0.getUUID());
               if (var5 == null || var2 - var5 >= 160L) {
                  LAST_IDLE_CHECK.put(var0.getUUID(), var2);
                  tryAutoIdleCookOrCollect(var0, var1, var2);
               }
            }
         }
      }
   }

   private static void tryAutoIdleCookOrCollect(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!var0.isPassenger()
         && !BoryaSmartBrain.isExplicitStayMode(var0)
         && !BoryaSmeltHelper.isSmeltingActive(var0)
         && !BoryaSmeltHelper.isDeliveringFood(var0)
         && !BoryaOrderController.hasActivePlayerOrder(var0)
         && !GhastAndCommandFixes.isFollowingPlayer(var0)) {
         if (var0.getTarget() == null || !var0.getTarget().isAlive() || !(var0.distanceToSqr(var0.getTarget()) <= 64.0)) {
            Set var4 = TRACKED_STATIONS.get(var0.getUUID());
            if (var4 != null && !var4.isEmpty()) {
               BlockPos var5 = null;
               Iterator var6 = var4.iterator();

               while (var6.hasNext()) {
                  BlockPos var7 = (BlockPos)var6.next();
                  if (var1.isLoaded(var7) && !(var7.distSqr(var0.blockPosition()) > 400.0)) {
                     int var8 = getStationKind(var1, var7);
                     if (var8 == 0) {
                        var6.remove();
                     } else if (var8 != 3) {
                        AbstractFurnaceBlockEntity var18 = getFurnaceEntity(var1, var7);
                        if (var18 != null) {
                           boolean var10 = !var18.getItem(2).isEmpty();
                           boolean var11 = var18.getItem(1).is(Items.BUCKET);
                           boolean var12 = var18.getItem(0).isEmpty();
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

                        CampfireBlockEntity var9 = getCampfireEntity(var1, var7);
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
                  ACTIVE_JOBS.put(var0.getUUID(), var16);
                  return;
               }
            }

            Long var13 = AUTO_RETRY_BACKOFF_UNTIL.get(var0.getUUID());
            if (var13 == null || var2 >= var13) {
               if (hasRawFoodInBag(var0)) {
                  List var14 = scanCookingStations(var1, var0.blockPosition());
                  if (!var14.isEmpty()) {
                     boolean var15 = findBestCampfireToLoad(var1, var14) != null;
                     boolean var17 = hasValidFuelInBag(var0.bag());
                     List var19 = var17 ? new ArrayList() : scanStorageChests(var1, var0.blockPosition());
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
                        ACTIVE_JOBS.put(var0.getUUID(), var22);
                        speakThrottled(
                           var0,
                           var1,
                           "У меня в мешке сырая еда, сейчас пожарю её, чтобы была вкусной!",
                           "радость",
                           9,
                           Vec3.atCenterOf((Vec3i)var14.get(0)),
                           600L
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickActiveJob(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var2 >= var4.untilTick) {
         finishJob(var0, var1, var4, var4.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER ? "Закончил готовку!" : null);
      } else {
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         LivingEntity var5 = var0.getTarget();
         if (var5 == null || !var5.isAlive() || !(var0.distanceToSqr(var5) <= 25.0)) {
            if (var2 >= var4.nextInterruptTick) {
               var4.nextInterruptTick = var2 + 20L;

               try {
                  PortalAndDimensionHelper.interruptCompetingTasks(var0);
               } catch (Throwable var12) {
               }
            }

            if (var2 >= var4.nextScoopTick) {
               var4.nextScoopTick = var2 + 10L;
               scoopNearbyCookedDrops(var0, var1, var0.blockPosition(), 3.6, var4);
            }

            if (var4.cachedStations.isEmpty() || var2 - var4.cachedScanTick >= 80L) {
               var4.cachedStations = scanCookingStations(var1, var0.blockPosition());
               var4.cachedChests = scanStorageChests(var1, var0.blockPosition());
               var4.cachedScanTick = var2;
            }

            List var6 = var4.cachedStations;
            List var7 = var4.cachedChests;
            if (!var4.unreachable.isEmpty()) {
               ArrayList var8 = new ArrayList(var6.size());

               for (BlockPos var10 : var6) {
                  if (!var4.unreachable.contains(var10)) {
                     var8.add(var10);
                  }
               }

               var6 = var8;
               ArrayList var13 = new ArrayList(var7.size());

               for (BlockPos var11 : var7) {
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

   private static void stepFindWork(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4, List<BlockPos> var5, List<BlockPos> var6) {
      if (var2 - var4.lastActionTick >= 4L) {
         var4.lastActionTick = var2;
         if (var4.mode == BoryaCookingHelper.CookMode.HUNGRY_SELF && hasReadyFoodInBag(var0)) {
            BlockPos var7 = findStationWithReadyOutput(var0, var1, var5);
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
            BlockPos var14 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var13);
            BlockPos var9 = findBestCampfireToLoad(var1, var5);
            BlockPos var20 = var14 != null ? var14 : var9;
            if (var20 != null) {
               int var11 = getStationKind(var1, var20);
               if (var11 != 3 && !furnaceHasFuelOrBurning(var1, var20) && !hasValidFuelInBag(var0.bag())) {
                  BlockPos var12 = findChestWithValidFuel(var1, var6);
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
            BlockPos var15 = findSafePlaceSpot(var1, var0.blockPosition());
            if (var15 != null) {
               var4.placeSpot = var15;
               var4.phase = BoryaCookingHelper.Phase.PLACE_FURNACE;
               return;
            }
         }

         if (var4.pullChestsAllowed && hasFreeBagSpace(var0.bag())) {
            BlockPos var16 = findBestFurnaceOrSmokerToLoad(var1, var5, null, var13);
            if (var16 == null) {
               var16 = findBestCampfireToLoad(var1, var5);
            }

            if (var16 != null) {
               BlockPos var18 = findChestWithRawFood(var1, var6);
               if (var18 != null) {
                  var4.targetChest = var18;
                  var4.targetStation = var16;
                  var4.phase = BoryaCookingHelper.Phase.PULL_CHEST;
                  return;
               }
            }
         }

         BlockPos var17 = findStationWithReadyOutput(var0, var1, var5);
         if (var17 != null && canBagCollectFromStation(var0.bag(), var1, var17)) {
            var4.targetStation = var17;
            var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
         } else {
            BlockPos var19 = findActivelyCookingStation(var0, var1, var5);
            if (var19 != null) {
               var4.targetStation = var19;
               var4.waitSinceTick = var2;
               var4.phase = BoryaCookingHelper.Phase.WAIT_COOKING;
            } else {
               ItemStack var21 = findFirstCookedOutputInBag(var0.bag());
               if (!var4.depositFailed && var4.mode != BoryaCookingHelper.CookMode.HUNGRY_SELF && !var21.isEmpty() && countReadyFoodInBag(var0.bag()) > 32) {
                  BlockPos var22 = findBestFoodDepositChest(var1, var21, var6);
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

   private static void stepPullChest(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.targetChest == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.targetChest, var2, var4)) {
         if (var2 - var4.lastActionTick >= 5L) {
            var4.lastActionTick = var2;
            Container var5 = resolveStorage(var1, var4.targetChest);
            if (var5 == null) {
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            } else {
               stopAndLookAt(var0, var1, var4.targetChest);
               if (!hasValidFuelInBag(var0.bag()) && hasFreeBagSpace(var0.bag())) {
                  int var6 = Math.max(8, countRawFoodInBag(var0.bag()));
                  ItemStack var7 = extractBestFuel(var5, var6);
                  if (!var7.isEmpty()) {
                     ItemStack var8 = insertInto(var0.bag(), var7);
                     if (!var8.isEmpty()) {
                        insertInto(var5, var8);
                     }
                  }
               }

               if (var4.pullChestsAllowed && !hasRawFoodInBag(var0) && hasFreeBagSpace(var0.bag())) {
                  ItemStack var9 = extractOneKind(var5, BoryaCookingHelper::isCookableRawFood, 64);
                  if (!var9.isEmpty()) {
                     ItemStack var10 = insertInto(var0.bag(), var9);
                     if (!var10.isEmpty()) {
                        insertInto(var5, var10);
                     }
                  }
               }

               var5.setChanged();
               var0.bag().setChanged();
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

   private static void stepPlaceFurnace(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.placeSpot == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.placeSpot, var2, var4)) {
         if (var2 - var4.lastActionTick >= 6L) {
            var4.lastActionTick = var2;
            if (!isSafeToPlaceAt(var1, var4.placeSpot)) {
               var4.placeSpot = findSafePlaceSpot(var1, var0.blockPosition());
               if (var4.placeSpot == null) {
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               }
            } else {
               Container var5 = var0.bag();
               Block var6 = null;
               if (consumeExactItem(var5, Items.SMOKER, 1)) {
                  var6 = Blocks.SMOKER;
               } else if (consumeExactItem(var5, Items.FURNACE, 1)) {
                  var6 = Blocks.FURNACE;
               } else if (consumeFurnaceStone(var5, 8)) {
                  var6 = Blocks.FURNACE;
                  if (!var4.spokeCraft) {
                     var4.spokeCraft = true;
                     speak(var0, "Скрафтил печку из 8 булыжника, сейчас пожарю еду!", "радость", 9, Vec3.atCenterOf(var4.placeSpot));
                  }
               }

               if (var6 == null) {
                  var4.placeSpot = null;
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               } else {
                  stopAndLookAt(var0, var1, var4.placeSpot);
                  Direction var7 = var0.getDirection().getOpposite();
                  BlockState var8 = var6.defaultBlockState();
                  if (var6 == Blocks.SMOKER && var8.hasProperty(SmokerBlock.FACING)) {
                     var8 = (BlockState)var8.setValue(SmokerBlock.FACING, var7);
                  } else if (var6 == Blocks.FURNACE && var8.hasProperty(FurnaceBlock.FACING)) {
                     var8 = (BlockState)var8.setValue(FurnaceBlock.FACING, var7);
                  }

                  var1.setBlock(var4.placeSpot, var8, 3);
                  var1.playSound(null, var4.placeSpot, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                  var5.setChanged();
                  var4.targetStation = var4.placeSpot.immutable();
                  var4.placeSpot = null;
                  var4.phase = BoryaCookingHelper.Phase.TEND_STATION;
               }
            }
         }
      }
   }

   private static void stepTendStation(
      BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4, List<BlockPos> var5, List<BlockPos> var6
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
                  AbstractFurnaceBlockEntity var8 = getFurnaceEntity(var1, var4.targetStation);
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

                     ItemStack var11 = var8.getItem(0);
                     if (!var11.isEmpty() && isCookableRawFood(var11)) {
                        trackStation(var0, var4.targetStation);
                        if (!furnaceHasFuelOrBurning(var1, var4.targetStation)) {
                           int var12 = loadFuelIntoFurnace(var0.bag(), var8, var11.getCount());
                           if (var12 <= 0) {
                              BlockPos var13 = findChestWithValidFuel(var1, var6);
                              if (var13 != null && hasFreeBagSpace(var0.bag())) {
                                 var4.targetChest = var13;
                                 var4.phase = BoryaCookingHelper.Phase.PULL_CHEST;
                                 return;
                              }

                              ItemStack var14 = var8.getItem(0).copy();
                              var8.setItem(0, ItemStack.EMPTY);
                              var8.setChanged();
                              ItemStack var15 = insertInto(var0.bag(), var14);
                              if (!var15.isEmpty()) {
                                 var1.addFreshEntity(new ItemEntity(var1, var0.getX(), var0.getY() + 0.4, var0.getZ(), var15));
                              }

                              var0.bag().setChanged();
                              finishJob(var0, var1, var4, "Топливо закончилось! Подкинь угля или досок, и я дожарю!");
                              return;
                           }

                           var1.playSound(null, var4.targetStation, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.85F, 1.0F);
                        }
                     }

                     if (var8.getItem(0).isEmpty() && var8.getItem(2).isEmpty() && !var8.getItem(1).is(Items.BUCKET)) {
                        untrackStation(var0, var4.targetStation);
                     }

                     var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
                  }
               }
            }
         }
      }
   }

   private static void tendCampfire(BoryaEntity var0, ServerLevel var1, BoryaCookingHelper.CookJob var2) {
      CampfireBlockEntity var3 = getCampfireEntity(var1, var2.targetStation);
      if (var3 == null) {
         var2.targetStation = null;
         var2.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else {
         scoopNearbyCookedDrops(var0, var1, var2.targetStation, 4.5, var2);
         Container var4 = var0.bag();
         int var5 = 0;

         for (int var6 = 0; var6 < 4 && countCampfireItems(var3) < 4; var6++) {
            int var7 = findFirstRawFoodSlot(var4);
            if (var7 < 0) {
               break;
            }

            ItemStack var8 = var4.getItem(var7);
            Optional var9 = var3.getCookableRecipe(var8);
            if (var9.isEmpty()) {
               break;
            }

            ItemStack var10 = var8.copyWithCount(1);
            int var11 = ((CampfireCookingRecipe)((RecipeHolder)var9.get()).comp_1933()).cookingTime();
            if (!var3.placeFood(var0, var10, var11)) {
               break;
            }

            var8.shrink(1);
            if (var8.isEmpty()) {
               var4.setItem(var7, ItemStack.EMPTY);
            }

            var5++;
         }

         if (var5 > 0) {
            var4.setChanged();
            var2.totalLoaded += var5;
            trackStation(var0, var2.targetStation);
            var1.playSound(null, var2.targetStation, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.9F, 1.05F);
         }

         var2.phase = BoryaCookingHelper.Phase.FIND_WORK;
      }
   }

   private static void stepWaitCooking(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4, List<BlockPos> var5) {
      if (var4.targetStation != null && getStationKind(var1, var4.targetStation) != 0) {
         double var6 = Math.abs(var0.getY() - var4.targetStation.getY());
         if (!(var0.blockPosition().distSqr(var4.targetStation) > 12.25) && !(var6 > 1.85)) {
            var0.getNavigation().stop();
            Vec3 var8 = Vec3.atCenterOf(var4.targetStation);
            double var9 = (var8.x - var0.getX()) * (var8.x - var0.getX())
               + (var8.z - var0.getZ()) * (var8.z - var0.getZ());
            if (var9 >= 0.25) {
               var0.getLookControl().setLookAt(var8.x, var8.y, var8.z, 12.0F, 12.0F);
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
               List var15 = scanStorageChests(var1, var0.blockPosition());
               boolean var10 = hasValidFuelInBag(var0.bag()) || findChestWithValidFuel(var1, var15) != null;
               BlockPos var11 = findBestFurnaceOrSmokerToLoad(var1, var5, var0.bag(), var10);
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
               CampfireBlockEntity var18 = getCampfireEntity(var1, var4.targetStation);
               if (var18 == null || countCampfireItems(var18) == 0) {
                  scoopNearbyCookedDrops(var0, var1, var4.targetStation, 5.0, var4);
                  untrackStation(var0, var4.targetStation);
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               }
            } else {
               AbstractFurnaceBlockEntity var17 = getFurnaceEntity(var1, var4.targetStation);
               if (var17 == null) {
                  var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
               } else {
                  ItemStack var19 = var17.getItem(2);
                  boolean var12 = !var19.isEmpty() && (isCookedOutput(var19) || isTracked(var0, var4.targetStation));
                  boolean var13 = var17.getItem(0).isEmpty();
                  if (!var12
                     || !canBagAcceptAny(var0.bag(), var19)
                     || !var13 && (var4.mode != BoryaCookingHelper.CookMode.HUNGRY_SELF || var19.getCount() < 2) && var19.getCount() < 8) {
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

   private static void stepDepositChest(BoryaEntity var0, ServerLevel var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (var4.targetChest == null) {
         var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.targetChest, var2, var4)) {
         if (var2 - var4.lastActionTick >= 5L) {
            var4.lastActionTick = var2;
            Container var5 = resolveStorage(var1, var4.targetChest);
            if (var5 == null) {
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            } else {
               stopAndLookAt(var0, var1, var4.targetChest);
               Container var6 = var0.bag();
               int var7 = countReadyFoodInBag(var6);
               int var8 = Math.max(0, var7 - 32);
               int var9 = 0;
               int var10 = AddonBoryaState.mainBagLimit(var6);

               for (int var11 = 0; var11 < var10 && var8 > 0; var11++) {
                  ItemStack var12 = var6.getItem(var11);
                  if (isCookedOutput(var12)) {
                     int var13 = Math.min(var12.getCount(), var8);
                     ItemStack var14 = var12.copyWithCount(var13);
                     ItemStack var15 = insertInto(var5, var14);
                     int var16 = var13 - var15.getCount();
                     if (var16 > 0) {
                        var12.shrink(var16);
                        if (var12.isEmpty()) {
                           var6.setItem(var11, ItemStack.EMPTY);
                        }

                        var8 -= var16;
                        var9 += var16;
                     }
                  }
               }

               if (var9 == 0) {
                  var4.depositFailed = true;
               }

               var5.setChanged();
               var6.setChanged();
               BoryaSmeltHelper.rememberSortedChest(var0, var1, var4.targetChest, var5);
               var4.targetChest = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            }
         }
      }
   }

   private static void finishJob(BoryaEntity var0, ServerLevel var1, BoryaCookingHelper.CookJob var2, String var3) {
      ACTIVE_JOBS.remove(var0.getUUID());
      long var4 = var1.getGameTime();
      if (var2.mode != BoryaCookingHelper.CookMode.PLAYER_ORDER && var2.totalLoaded == 0 && var2.totalCollected == 0) {
         AUTO_RETRY_BACKOFF_UNTIL.put(var0.getUUID(), var4 + 600L);
      }

      try {
         var0.stop();
         var0.getNavigation().stop();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      } catch (Throwable var9) {
      }

      if (var3 != null && !var3.isEmpty()) {
         Vec3 var6 = null;
         if (var2.playerUuid != null && var1.getEntity(var2.playerUuid) instanceof ServerPlayer var7) {
            var6 = var7.getEyePosition();
         }

         if (var2.mode == BoryaCookingHelper.CookMode.PLAYER_ORDER) {
            speak(var0, var3, "радость", 9, var6);
         } else {
            speakThrottled(var0, var1, var3, "радость", 9, var6, 300L);
         }
      }
   }

   private static int getStationKind(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         Block var3 = var2.getBlock();
         if (var3 == Blocks.SMOKER) {
            return 1;
         } else if (var3 == Blocks.FURNACE) {
            return 2;
         } else {
            return (var3 == Blocks.CAMPFIRE || var3 == Blocks.SOUL_CAMPFIRE)
                  && var2.hasProperty(CampfireBlock.LIT)
                  && Boolean.TRUE.equals(var2.getValue(CampfireBlock.LIT))
               ? 3
               : 0;
         }
      } else {
         return 0;
      }
   }

   private static AbstractFurnaceBlockEntity getFurnaceEntity(ServerLevel var0, BlockPos var1) {
      return var0.getBlockEntity(var1) instanceof AbstractFurnaceBlockEntity var3 ? var3 : null;
   }

   private static CampfireBlockEntity getCampfireEntity(ServerLevel var0, BlockPos var1) {
      return var0.getBlockEntity(var1) instanceof CampfireBlockEntity var3 ? var3 : null;
   }

   private static List<BlockPos> scanCookingStations(ServerLevel var0, BlockPos var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && var1 != null) {
         int var3 = var1.getX();
         int var4 = var1.getY();
         int var5 = var1.getZ();
         short var6 = 400;
         int var7 = var3 - 20 >> 4;
         int var8 = var3 + 20 >> 4;
         int var9 = var5 - 20 >> 4;
         int var10 = var5 + 20 >> 4;

         for (int var11 = var7; var11 <= var8; var11++) {
            for (int var12 = var9; var12 <= var10; var12++) {
               LevelChunk var13 = var0.getChunkSource().getChunkNow(var11, var12);
               if (var13 != null) {
                  for (BlockEntity var15 : var13.getBlockEntities().values()) {
                     if (var15 instanceof AbstractFurnaceBlockEntity || var15 instanceof CampfireBlockEntity) {
                        BlockPos var16 = var15.getBlockPos();
                        int var17 = var16.getX() - var3;
                        int var18 = var16.getZ() - var5;
                        int var19 = var16.getY() - var4;
                        if (var19 >= -5 && var19 <= 6 && var17 * var17 + var18 * var18 <= var6 && getStationKind(var0, var16) != 0) {
                           var2.add(var16.immutable());
                        }
                     }
                  }
               }
            }
         }

         var2.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)));
         return var2;
      } else {
         return var2;
      }
   }

   private static boolean hasStationKind(ServerLevel var0, List<BlockPos> var1, int var2) {
      for (BlockPos var4 : var1) {
         if (getStationKind(var0, var4) == var2) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos findBestFurnaceOrSmokerToLoad(ServerLevel var0, List<BlockPos> var1) {
      return findBestFurnaceOrSmokerToLoad(var0, var1, null, true);
   }

   private static BlockPos findBestFurnaceOrSmokerToLoad(ServerLevel var0, List<BlockPos> var1, Container var2, boolean var3) {
      for (BlockPos var5 : var1) {
         if (getStationKind(var0, var5) == 1 && (var3 || furnaceHasFuelOrBurning(var0, var5)) && isFurnaceEmptyInput(var0, var5, var2)) {
            return var5;
         }
      }

      for (BlockPos var9 : var1) {
         if (getStationKind(var0, var9) == 2 && (var3 || furnaceHasFuelOrBurning(var0, var9)) && isFurnaceEmptyInput(var0, var9, var2)) {
            return var9;
         }
      }

      for (BlockPos var10 : var1) {
         if (getStationKind(var0, var10) == 1 && (var3 || furnaceHasFuelOrBurning(var0, var10)) && canTopUpFurnaceWithRawFood(var0, var10, var2)) {
            return var10;
         }
      }

      for (BlockPos var11 : var1) {
         if (getStationKind(var0, var11) == 2 && (var3 || furnaceHasFuelOrBurning(var0, var11)) && canTopUpFurnaceWithRawFood(var0, var11, var2)) {
            return var11;
         }
      }

      return null;
   }

   private static BlockPos findBestCampfireToLoad(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         if (getStationKind(var0, var3) == 3) {
            CampfireBlockEntity var4 = getCampfireEntity(var0, var3);
            if (var4 != null && countCampfireItems(var4) < 4) {
               return var3;
            }
         }
      }

      return null;
   }

   private static boolean isFurnaceEmptyInput(ServerLevel var0, BlockPos var1, Container var2) {
      AbstractFurnaceBlockEntity var3 = getFurnaceEntity(var0, var1);
      if (var3 != null && var3.getItem(0).isEmpty()) {
         ItemStack var4 = var3.getItem(2);
         if (!var4.isEmpty()) {
            if (!isCookedOutput(var4)) {
               return false;
            }

            if (var2 != null && !canBagAcceptAny(var2, var4)) {
               return false;
            }
         }

         ItemStack var5 = var3.getItem(1);
         return !var5.is(Items.BUCKET) || var2 == null || canBagAcceptAny(var2, var5);
      } else {
         return false;
      }
   }

   private static boolean canTopUpFurnaceWithRawFood(ServerLevel var0, BlockPos var1, Container var2) {
      AbstractFurnaceBlockEntity var3 = getFurnaceEntity(var0, var1);
      if (var3 == null) {
         return false;
      }

      ItemStack var4 = var3.getItem(0);
      if (!var4.isEmpty() && isCookableRawFood(var4) && var4.getCount() < var4.getMaxStackSize()) {
         ItemStack var5 = var3.getItem(2);
         if (!var5.isEmpty() && !isCookedOutput(var5)) {
            return false;
         } else {
            return var2 != null ? hasMatching(var2, var1x -> ItemStack.isSameItemSameComponents(var1x, var4)) : true;
         }
      } else {
         return false;
      }
   }

   private static boolean furnaceHasFuelOrBurning(ServerLevel var0, BlockPos var1) {
      AbstractFurnaceBlockEntity var2 = getFurnaceEntity(var0, var1);
      if (var2 == null) {
         return false;
      }

      ItemStack var3 = var2.getItem(1);
      if (!var3.isEmpty() && !var3.is(Items.BUCKET) && AbstractFurnaceBlockEntity.isFuel(var3)) {
         return true;
      }

      BlockState var4 = var0.getBlockState(var1);
      return var4.hasProperty(FurnaceBlock.LIT) && Boolean.TRUE.equals(var4.getValue(FurnaceBlock.LIT))
         ? true
         : var4.hasProperty(SmokerBlock.LIT) && Boolean.TRUE.equals(var4.getValue(SmokerBlock.LIT));
   }

   private static boolean hasAnyFurnaceWithFuel(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         int var4 = getStationKind(var0, var3);
         if ((var4 == 1 || var4 == 2) && furnaceHasFuelOrBurning(var0, var3)) {
            return true;
         }
      }

      return false;
   }

   private static BlockPos findStationWithReadyOutput(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      for (BlockPos var4 : var2) {
         int var5 = getStationKind(var1, var4);
         if (var5 == 1 || var5 == 2) {
            AbstractFurnaceBlockEntity var6 = getFurnaceEntity(var1, var4);
            if (var6 != null) {
               ItemStack var7 = var6.getItem(2);
               boolean var8 = !var7.isEmpty() && (isCookedOutput(var7) || isTracked(var0, var4));
               boolean var9 = var6.getItem(1).is(Items.BUCKET) && isTracked(var0, var4);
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

   private static BlockPos findActivelyCookingStation(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      for (BlockPos var4 : var2) {
         int var5 = getStationKind(var1, var4);
         if (var5 == 1 || var5 == 2) {
            AbstractFurnaceBlockEntity var8 = getFurnaceEntity(var1, var4);
            if (var8 != null && isCookableRawFood(var8.getItem(0)) && furnaceHasFuelOrBurning(var1, var4)) {
               ItemStack var7 = var8.getItem(2);
               if (var7.isEmpty() || isCookedOutput(var7) && var7.getCount() < var7.getMaxStackSize()) {
                  return var4;
               }
            }
         } else if (var5 == 3) {
            CampfireBlockEntity var6 = getCampfireEntity(var1, var4);
            if (var6 != null && countCampfireItems(var6) > 0 && isTracked(var0, var4)) {
               return var4;
            }
         }
      }

      return null;
   }

   private static boolean hasTrackedOrNearbyFoodActivity(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      return findStationWithReadyOutput(var0, var1, var2) != null || findActivelyCookingStation(var0, var1, var2) != null;
   }

   private static int countCampfireItems(CampfireBlockEntity var0) {
      int var1 = 0;

      for (ItemStack var4 : var0.getItems()) {
         if (!var4.isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   private static boolean hasNearbyDroppedCookedFood(ServerLevel var0, BlockPos var1) {
      AABB var2 = new AABB(var1).inflate(4.2, 2.5, 4.2);
      List var3 = var0.getEntitiesOfClass(ItemEntity.class, var2, var0x -> var0x != null && var0x.isAlive() && isCookedOutput(var0x.getItem()));
      return !var3.isEmpty();
   }

   private static int scoopNearbyCookedDrops(BoryaEntity var0, ServerLevel var1, BlockPos var2, double var3, BoryaCookingHelper.CookJob var5) {
      AABB var6 = new AABB(var2).inflate(var3, 2.5, var3);
      List var7 = var1.getEntitiesOfClass(ItemEntity.class, var6, var0x -> var0x != null && var0x.isAlive() && isCookedOutput(var0x.getItem()));
      if (var7.isEmpty()) {
         return 0;
      }

      int var8 = 0;
      Container var9 = var0.bag();

      for (ItemEntity var11 : var7) {
         ItemStack var12 = var11.getItem().copy();
         int var13 = var12.getCount();
         ItemStack var14 = insertInto(var9, var12);
         int var15 = var13 - var14.getCount();
         if (var15 > 0) {
            var8 += var15;
            if (var5 != null) {
               var5.totalCollected += var15;
            }

            if (var14.isEmpty()) {
               var11.discard();
            } else {
               var11.setItem(var14);
            }
         }
      }

      if (var8 > 0) {
         var9.setChanged();
         var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.15F);
         var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.35, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
      }

      return var8;
   }

   private static int collectFurnaceOutput(BoryaEntity var0, ServerLevel var1, AbstractFurnaceBlockEntity var2, BlockPos var3) {
      Container var4 = var0.bag();
      int var5 = 0;
      ItemStack var6 = var2.getItem(2);
      if (!var6.isEmpty() && (isCookedOutput(var6) || isTracked(var0, var3))) {
         int var7 = var6.getCount();
         ItemStack var8 = insertInto(var4, var6.copy());
         int var9 = var7 - var8.getCount();
         if (var9 > 0) {
            var2.setItem(2, var8);
            var2.setChanged();
            var5 += var9;

            try {
               BoryaXpShareHelper.onBoryaCollectedSmeltOutput(var0, var6, var9);
            } catch (Throwable var12) {
            }

            var1.playSound(null, var3, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.7F, 1.15F);
            var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.35, var0.getZ(), 4, 0.25, 0.2, 0.25, 0.02);
         }
      }

      ItemStack var13 = var2.getItem(1);
      boolean var14 = false;
      if (!var13.isEmpty() && var13.is(Items.BUCKET)) {
         int var15 = var13.getCount();
         ItemStack var10 = insertInto(var4, var13.copy());
         int var11 = var15 - var10.getCount();
         if (var11 > 0) {
            var2.setItem(1, var10);
            var2.setChanged();
            var14 = true;
         }
      }

      if (var5 > 0 || var14) {
         var4.setChanged();
      }

      return var5;
   }

   private static int loadRawFoodIntoFurnace(Container var0, AbstractFurnaceBlockEntity var1) {
      ItemStack var2 = var1.getItem(0);
      if (!var2.isEmpty()) {
         if (isCookableRawFood(var2) && var2.getCount() < var2.getMaxStackSize()) {
            int var5 = var2.getMaxStackSize() - var2.getCount();
            ItemStack var4 = extractSameItem(var0, var2, var5);
            if (!var4.isEmpty()) {
               var2.grow(var4.getCount());
               var1.setChanged();
               var0.setChanged();
               return var4.getCount();
            } else {
               return 0;
            }
         } else {
            return 0;
         }
      } else {
         ItemStack var3 = extractOneKind(var0, BoryaCookingHelper::isCookableRawFood, 64);
         if (!var3.isEmpty()) {
            var1.setItem(0, var3);
            var1.setChanged();
            var0.setChanged();
            return var3.getCount();
         } else {
            return 0;
         }
      }
   }

   private static int loadFuelIntoFurnace(Container var0, AbstractFurnaceBlockEntity var1, int var2) {
      ItemStack var3 = var1.getItem(1);
      if (!var3.isEmpty()) {
         if (var3.is(Items.BUCKET) || var3.is(Items.LAVA_BUCKET) || var3.getCount() >= var3.getMaxStackSize()) {
            return 0;
         } else if (!isSafeFuel(var3)) {
            return 0;
         } else {
            int var6 = Math.min(8, var3.getMaxStackSize() - var3.getCount());
            ItemStack var5 = extractSameItem(var0, var3, var6);
            if (!var5.isEmpty()) {
               var3.grow(var5.getCount());
               var1.setChanged();
               var0.setChanged();
               return var5.getCount();
            } else {
               return 0;
            }
         }
      } else {
         ItemStack var4 = extractBestFuel(var0, var2);
         if (!var4.isEmpty()) {
            var1.setItem(1, var4);
            var1.setChanged();
            var0.setChanged();
            return var4.getCount();
         } else {
            return 0;
         }
      }
   }

   public static boolean isSafeFuel(ItemStack var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (!AbstractFurnaceBlockEntity.isFuel(var0)) {
         return false;
      } else {
         Item var1 = var0.getItem();
         if (var1 != Items.COAL
            && var1 != Items.CHARCOAL
            && var1 != Items.COAL_BLOCK
            && var1 != Items.BLAZE_ROD
            && var1 != Items.DRIED_KELP_BLOCK
            && var1 != Items.LAVA_BUCKET
            && var1 != Items.STICK
            && var1 != Items.BAMBOO
            && var1 != Items.BAMBOO_BLOCK
            && var1 != Items.STRIPPED_BAMBOO_BLOCK) {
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

   private static boolean hasValidFuelInBag(Container var0) {
      if (var0 == null) {
         return false;
      }

      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         if (isSafeFuel(var0.getItem(var1))) {
            return true;
         }
      }

      return false;
   }

   private static ItemStack extractBestFuel(Container var0, int var1) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      int var2 = Math.max(1, var1);
      int var3 = Math.max(1, Math.min(16, (var2 + 7) / 8));
      ItemStack var4 = extractExactItem(var0, Items.COAL, var3);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractExactItem(var0, Items.CHARCOAL, var3);
      if (!var4.isEmpty()) {
         return var4;
      }

      if (var2 >= 16) {
         var4 = extractExactItem(var0, Items.DRIED_KELP_BLOCK, 1);
         if (!var4.isEmpty()) {
            return var4;
         }

         var4 = extractExactItem(var0, Items.COAL_BLOCK, 1);
         if (!var4.isEmpty()) {
            return var4;
         }

         var4 = extractExactItem(var0, Items.LAVA_BUCKET, 1);
         if (!var4.isEmpty()) {
            return var4;
         }
      }

      int var5 = Math.max(1, Math.min(8, (var2 + 11) / 12));
      var4 = extractExactItem(var0, Items.BLAZE_ROD, var5);
      if (!var4.isEmpty()) {
         return var4;
      }

      int var6 = Math.max(2, Math.min(24, (var2 * 2 + 2) / 3));
      var4 = extractOneKind(var0, var0x -> isSafeFuel(var0x) && itemPath(var0x).endsWith("_planks"), var6);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractOneKind(var0, var0x -> {
         if (!isSafeFuel(var0x)) {
            return false;
         }

         String var1x = itemPath(var0x);
         return var1x.endsWith("_log") || var1x.endsWith("_wood") || var0x.is(Items.BAMBOO_BLOCK);
      }, var6);
      if (!var4.isEmpty()) {
         return var4;
      }

      int var7 = Math.max(4, Math.min(32, var2 * 2));
      var4 = extractExactItem(var0, Items.STICK, var7);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractExactItem(var0, Items.BAMBOO, var7);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractExactItem(var0, Items.DRIED_KELP_BLOCK, 1);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractExactItem(var0, Items.COAL_BLOCK, 1);
      if (!var4.isEmpty()) {
         return var4;
      }

      var4 = extractExactItem(var0, Items.LAVA_BUCKET, 1);
      return !var4.isEmpty() ? var4 : extractOneKind(var0, BoryaCookingHelper::isSafeFuel, Math.min(16, var2));
   }

   private static boolean canPlaceOrCraftFieldFurnace(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         Container var1 = var0.bag();
         return countItem(var1, Items.SMOKER) < 1 && countItem(var1, Items.FURNACE) < 1 ? countFurnaceStone(var1) >= 8 : true;
      } else {
         return false;
      }
   }

   private static int countFurnaceStone(Container var0) {
      return countItem(var0, Items.COBBLESTONE) + countItem(var0, Items.COBBLED_DEEPSLATE) + countItem(var0, Items.BLACKSTONE);
   }

   private static boolean consumeFurnaceStone(Container var0, int var1) {
      if (countFurnaceStone(var0) < var1) {
         return false;
      }

      int var2 = var1;
      var2 -= extractExactItem(var0, Items.COBBLESTONE, var2).getCount();
      if (var2 > 0) {
         var2 -= extractExactItem(var0, Items.COBBLED_DEEPSLATE, var2).getCount();
      }

      if (var2 > 0) {
         var2 -= extractExactItem(var0, Items.BLACKSTONE, var2).getCount();
      }

      return var2 <= 0;
   }

   private static BlockPos findSafePlaceSpot(ServerLevel var0, BlockPos var1) {
      for (int var2 = 1; var2 <= 3; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -1; var5 <= 1; var5++) {
                     BlockPos var6 = var1.offset(var3, var5, var4);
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

   private static boolean isSafeToPlaceAt(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      }

      BlockState var2 = var0.getBlockState(var1);
      if (!var2.isAir() && !var2.canBeReplaced()) {
         return false;
      }

      if (!var0.getFluidState(var1).isEmpty()) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1.below());
      return var3.isFaceSturdy(var0, var1.below(), Direction.UP);
   }

   private static List<BlockPos> scanStorageChests(ServerLevel var0, BlockPos var1) {
      try {
         ArrayList var2 = new ArrayList<>(ChestSortLogic.findStorageChests(var0, var1, 20));
         var2.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)));
         return var2;
      } catch (Throwable var3) {
         return List.of();
      }
   }

   private static Container resolveStorage(ServerLevel var0, BlockPos var1) {
      try {
         return ChestSortLogic.resolveContainer(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static BlockPos findChestWithRawFood(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         Container var4 = resolveStorage(var0, var3);
         if (var4 != null && hasMatching(var4, BoryaCookingHelper::isCookableRawFood)) {
            return var3;
         }
      }

      return null;
   }

   private static BlockPos findChestWithValidFuel(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         Container var4 = resolveStorage(var0, var3);
         if (var4 != null && hasMatching(var4, BoryaCookingHelper::isSafeFuel)) {
            return var3;
         }
      }

      return null;
   }

   private static ItemStack findFirstCookedOutputInBag(Container var0) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && isCookedOutput(var2)) {
            return var2.copyWithCount(1);
         }
      }

      return ItemStack.EMPTY;
   }

   private static boolean canBagAcceptAny(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var0.getItem(var3);
            if (var4.isEmpty() && var0.canPlaceItem(var3, var1)) {
               return true;
            }

            int var5 = Math.min(var4.getMaxStackSize(), var0.getMaxStackSize());
            if (!var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var1) && var4.getCount() < var5) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean canBagCollectFromStation(Container var0, ServerLevel var1, BlockPos var2) {
      if (var0 != null && var1 != null && var2 != null) {
         int var3 = getStationKind(var1, var2);
         if (var3 == 3) {
            if (hasFreeBagSpace(var0)) {
               return true;
            }

            int var7 = AddonBoryaState.mainBagLimit(var0);

            for (int var8 = 0; var8 < var7; var8++) {
               ItemStack var9 = var0.getItem(var8);
               if (!var9.isEmpty() && isCookedOutput(var9) && var9.getCount() < var9.getMaxStackSize()) {
                  return true;
               }
            }

            return false;
         } else {
            AbstractFurnaceBlockEntity var4 = getFurnaceEntity(var1, var2);
            if (var4 == null) {
               return false;
            }

            ItemStack var5 = var4.getItem(2);
            if (!var5.isEmpty() && canBagAcceptAny(var0, var5)) {
               return true;
            }

            ItemStack var6 = var4.getItem(1);
            return !var6.isEmpty() && var6.is(Items.BUCKET) && canBagAcceptAny(var0, var6);
         }
      } else {
         return false;
      }
   }

   private static BlockPos findBestFoodDepositChest(ServerLevel var0, ItemStack var1, List<BlockPos> var2) {
      ItemStack var3 = var1 != null && !var1.isEmpty() ? var1 : new ItemStack(Items.COOKED_BEEF);
      BlockPos var4 = BoryaSmartChestHelper.findBestChestForItem(null, var0, var3, var2);
      if (var4 != null) {
         return var4;
      }

      BlockPos var5 = null;

      for (BlockPos var7 : var2) {
         Container var8 = resolveStorage(var0, var7);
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

   private static boolean hasMatching(Container var0, Predicate<ItemStack> var1) {
      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && var1.test(var3)) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasFreeBagSpace(Container var0) {
      if (var0 == null) {
         return false;
      }

      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         if (var0.getItem(var2).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static int findFirstRawFoodSlot(Container var0) {
      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         if (isCookableRawFood(var0.getItem(var1))) {
            return var1;
         }
      }

      return -1;
   }

   private static int countItem(Container var0, Item var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty() && var4.is(var1)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static boolean consumeExactItem(Container var0, Item var1, int var2) {
      return countItem(var0, var1) < var2 ? false : extractExactItem(var0, var1, var2).getCount() >= var2;
   }

   private static ItemStack extractExactItem(Container var0, Item var1, int var2) {
      if (var0 != null && var2 > 0) {
         ItemStack var3 = ItemStack.EMPTY;
         int var4 = var2;

         for (int var5 = 0; var5 < var0.getContainerSize() && var4 > 0; var5++) {
            ItemStack var6 = var0.getItem(var5);
            if (!var6.isEmpty() && var6.is(var1)) {
               int var7 = Math.min(var4, var6.getCount());
               if (var3.isEmpty()) {
                  var3 = var6.copyWithCount(var7);
               } else {
                  var3.grow(var7);
               }

               var6.shrink(var7);
               if (var6.isEmpty()) {
                  var0.setItem(var5, ItemStack.EMPTY);
               }

               var4 -= var7;
            }
         }

         if (!var3.isEmpty()) {
            var0.setChanged();
         }

         return var3;
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static ItemStack extractSameItem(Container var0, ItemStack var1, int var2) {
      if (var0 != null && var1 != null && !var1.isEmpty() && var2 > 0) {
         ItemStack var3 = ItemStack.EMPTY;
         int var4 = var2;

         for (int var5 = 0; var5 < var0.getContainerSize() && var4 > 0; var5++) {
            ItemStack var6 = var0.getItem(var5);
            if (!var6.isEmpty() && ItemStack.isSameItemSameComponents(var6, var1)) {
               int var7 = Math.min(var4, var6.getCount());
               if (var3.isEmpty()) {
                  var3 = var6.copyWithCount(var7);
               } else {
                  var3.grow(var7);
               }

               var6.shrink(var7);
               if (var6.isEmpty()) {
                  var0.setItem(var5, ItemStack.EMPTY);
               }

               var4 -= var7;
            }
         }

         if (!var3.isEmpty()) {
            var0.setChanged();
         }

         return var3;
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static ItemStack extractOneKind(Container var0, Predicate<ItemStack> var1, int var2) {
      if (var0 != null && var2 > 0) {
         ItemStack var3 = ItemStack.EMPTY;

         for (int var4 = 0; var4 < var0.getContainerSize(); var4++) {
            ItemStack var5 = var0.getItem(var4);
            if (!var5.isEmpty() && var1.test(var5)) {
               var3 = var5;
               break;
            }
         }

         return var3.isEmpty() ? ItemStack.EMPTY : extractSameItem(var0, var3, Math.min(var2, var3.getMaxStackSize()));
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static ItemStack insertInto(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = AddonBoryaState.mainBagLimit(var0);
         ItemStack var3 = var1.copy();

         for (int var4 = 0; var4 < var2 && !var3.isEmpty(); var4++) {
            ItemStack var5 = var0.getItem(var4);
            if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var3)) {
               int var6 = Math.min(var5.getMaxStackSize(), var0.getMaxStackSize()) - var5.getCount();
               if (var6 > 0) {
                  int var7 = Math.min(var6, var3.getCount());
                  var5.grow(var7);
                  var3.shrink(var7);
               }
            }
         }

         for (int var8 = 0; var8 < var2 && !var3.isEmpty(); var8++) {
            if (var0.getItem(var8).isEmpty() && var0.canPlaceItem(var8, var3)) {
               int var9 = Math.min(var3.getMaxStackSize(), Math.min(var0.getMaxStackSize(), var3.getCount()));
               var0.setItem(var8, var3.split(var9));
            }
         }

         var0.setChanged();
         return var3;
      } else {
         return var1 == null ? ItemStack.EMPTY : var1;
      }
   }

   private static boolean moveCloser(BoryaEntity var0, BlockPos var1, long var2, BoryaCookingHelper.CookJob var4) {
      if (!(var0.level() instanceof ServerLevel var5 && var1 != null)) {
         return false;
      } else {
         if (CoreBugFixHooks.hasDirectBlockReach(var0, var5, var1, 2.05, 1.55)) {
            var4.stuckTicks = 0;
            var4.noProgressTicks = 0;
            var4.progressTarget = null;
            var4.bestTargetDistSq = Double.MAX_VALUE;
            return true;
         }

         Vec3 var10 = Vec3.atCenterOf(var1);
         if (CoreBugFixHooks.hasLineOfSightToBlock(var0, var5, var1)) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var10);
         }

         if (var2 - var4.lastMoveTick >= 8L || var0.getNavigation().isDone() || var0.isInWater()) {
            var4.lastMoveTick = var2;
            CoreBugFixHooks.navigateToWorkTarget(var0, var5, var1, 1.12);
         }

         if (!var1.equals(var4.progressTarget)) {
            var4.progressTarget = var1.immutable();
            var4.bestTargetDistSq = var0.distanceToSqr(var10);
            var4.noProgressTicks = 0;
            var4.stuckTicks = 0;
         }

         if (var2 >= var4.nextMoveCheckTick) {
            var4.nextMoveCheckTick = var2 + 20L;
            Vec3 var7 = var0.position();
            double var8 = var7.distanceToSqr(var10);
            if (var8 < var4.bestTargetDistSq - 0.55) {
               var4.bestTargetDistSq = var8;
               var4.noProgressTicks = 0;
            } else {
               var4.noProgressTicks += 20;
            }

            if (var4.lastStuckCheckPos != null && var7.distanceToSqr(var4.lastStuckCheckPos) < 0.09) {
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
               var0.getNavigation().stop();
               var4.unreachable.add(var1.immutable());
               var4.targetStation = null;
               var4.targetChest = null;
               var4.placeSpot = null;
               var4.phase = BoryaCookingHelper.Phase.FIND_WORK;
            }
         }

         return false;
      }
   }

   private static void stopAndLookAt(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      var0.stop();
      var0.getNavigation().stop();
      Vec3 var3 = Vec3.atCenterOf(var2);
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
         var0.getNavigation().stop();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      } catch (Throwable var3) {
      }
   }

   private static void trackStation(BoryaEntity var0, BlockPos var1) {
      TRACKED_STATIONS.computeIfAbsent(var0.getUUID(), var0x -> ConcurrentHashMap.newKeySet()).add(var1.immutable());
   }

   private static void untrackStation(BoryaEntity var0, BlockPos var1) {
      Set var2 = TRACKED_STATIONS.get(var0.getUUID());
      if (var2 != null) {
         var2.remove(var1);
      }
   }

   private static boolean isTracked(BoryaEntity var0, BlockPos var1) {
      Set var2 = TRACKED_STATIONS.get(var0.getUUID());
      return var2 != null && var2.contains(var1);
   }

   private static double getSaturation(BoryaEntity var0) {
      try {
         return var0.meters() != null ? var0.meters().value("сытость") : 10.0;
      } catch (Throwable var2) {
         return 10.0;
      }
   }

   private static String itemPath(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Identifier var1 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         return var1 != null ? var1.getPath() : "";
      } else {
         return "";
      }
   }

   private static void speak(BoryaEntity var0, String var1, String var2, int var3, Vec3 var4) {
      try {
         AddonSpeech.speakExact(var0, var1, var2, var3, null, var4);
      } catch (Throwable var6) {
      }
   }

   private static void speakThrottled(BoryaEntity var0, ServerLevel var1, String var2, String var3, int var4, Vec3 var5, long var6) {
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         if (var0.bubble() == null || !var0.bubble().говорит()) {
            long var8 = var1.getGameTime();
            Long var10 = LAST_COOK_SPEAK_TICK.get(var0.getUUID());
            if (var10 == null || var8 - var10 >= var6) {
               LAST_COOK_SPEAK_TICK.put(var0.getUUID(), var8);
               speak(var0, var2, var3, var4, var5);
            }
         }
      }
   }

   private static final class CookJob {
      BoryaCookingHelper.CookMode mode;
      BoryaCookingHelper.Phase phase;
      UUID playerUuid;
      BlockPos targetStation;
      BlockPos targetChest;
      BlockPos placeSpot;
      long startedTick;
      long untilTick;
      long lastActionTick;
      long lastMoveTick;
      long waitSinceTick;
      int totalLoaded;
      int totalCollected;
      int stuckTicks;
      Vec3 lastStuckCheckPos;
      BlockPos progressTarget;
      double bestTargetDistSq = Double.MAX_VALUE;
      int noProgressTicks;
      boolean pullChestsAllowed;
      boolean spokeCraft;
      boolean depositFailed;
      List<BlockPos> cachedStations = List.of();
      List<BlockPos> cachedChests = List.of();
      long cachedScanTick = -9999L;
      long nextInterruptTick = 0L;
      long nextScoopTick = 0L;
      long nextMoveCheckTick = 0L;
      final Set<BlockPos> unreachable = new HashSet<>();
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
