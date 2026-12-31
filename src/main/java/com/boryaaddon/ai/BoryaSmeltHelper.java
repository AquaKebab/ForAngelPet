package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.registries.BuiltInRegistries;

public final class BoryaSmeltHelper {
   public static final String MODE_ALL = "all";
   public static final String MODE_ORE = "ore";
   public static final String MODE_FOOD = "food";
   public static final String MODE_COLLECT = "collect";
   public static final String MODE_FUEL = "fuel";
   public static final String MODE_STASH_RAW_FOOD = "stash_raw_food";
   private static final int KIND_NONE = 0;
   private static final int KIND_FURNACE = 1;
   private static final int KIND_BLAST = 2;
   private static final int KIND_SMOKER = 3;
   private static final int SEARCH_RADIUS = 18;
   private static final int SEARCH_Y_DOWN = 4;
   private static final int SEARCH_Y_UP = 6;
   private static final int MIN_COOKED_RESERVE = 64;
   private static final int MAX_COOKED_RESERVE = 128;
   private static final long JOB_MAX_TICKS = 6000L;
   private static final Set<String> RAW_ORES = Set.of(
      "raw_iron",
      "raw_gold",
      "raw_copper",
      "ancient_debris",
      "iron_ore",
      "deepslate_iron_ore",
      "gold_ore",
      "deepslate_gold_ore",
      "copper_ore",
      "deepslate_copper_ore",
      "nether_gold_ore"
   );
   private static final Set<String> RAW_FOODS = Set.of("beef", "porkchop", "mutton", "chicken", "rabbit", "cod", "salmon", "potato", "kelp");
   private static final Set<String> READY_COOKED_FOODS = Set.of(
      "cooked_beef",
      "cooked_porkchop",
      "cooked_mutton",
      "cooked_chicken",
      "cooked_rabbit",
      "cooked_cod",
      "cooked_salmon",
      "baked_potato",
      "dried_kelp",
      "bread",
      "pumpkin_pie",
      "golden_carrot",
      "cookie",
      "apple",
      "golden_apple",
      "mushroom_stew",
      "rabbit_stew",
      "beetroot_soup"
   );
   private static final Set<String> HEARTY_COOKED_FOODS = Set.of(
      "cooked_beef",
      "cooked_porkchop",
      "cooked_mutton",
      "golden_carrot",
      "cooked_salmon",
      "cooked_chicken",
      "cooked_rabbit",
      "baked_potato",
      "cooked_cod",
      "bread",
      "pumpkin_pie"
   );
   private static final Set<String> SMELTED_ORE_OUTPUTS = Set.of("iron_ingot", "gold_ingot", "copper_ingot", "netherite_scrap", "iron_nugget", "gold_nugget");
   private static final String[] SHARE_FOOD_LINES = new String[]{
      "Держи перекус, напарник! Только что с огня — подкрепись!",
      "Вижу, проголодался — вот тебе 2–3 кусочка готовой еды!",
      "Поешь, напарник! Я специально ношу с собой готовую еду для нас двоих.",
      "Угощайся! Свежая прожарка, силы сразу вернутся!"
   };
   private static final String[] GIVE_FOOD_REQUEST_LINES = new String[]{
      "Держи, напарник! Вот тебе готовой еды перекусить!",
      "Лови! Специально ношу запас готовой еды для нас!",
      "Угощайся! Только готовое, сырым кормить не буду!",
      "Вот, держи пару-тройку кусочков — подкрепись!"
   };
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaSmeltHelper.SmeltJob> JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmeltHelper.FoodDeliveryOrder> FOOD_DELIVERIES = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> AUTO_SMELT = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmeltHelper.CareState> CARE_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmeltHelper.BaseSnapshot> BASE_CACHE = new ConcurrentHashMap<>();
   private static final Map<String, BlockPos> REMEMBERED_ITEM_CHEST = new ConcurrentHashMap<>();
   private static final Map<String, BlockPos> REMEMBERED_CAT_CHEST = new ConcurrentHashMap<>();
   private static final Map<UUID, Set<BlockPos>> LOADED_FURNACES = new ConcurrentHashMap<>();

   private BoryaSmeltHelper() {
   }

   public static void clearAll() {
      JOBS.clear();
      FOOD_DELIVERIES.clear();
      CARE_STATES.clear();
      BASE_CACHE.clear();
      REMEMBERED_ITEM_CHEST.clear();
      REMEMBERED_CAT_CHEST.clear();
      LOADED_FURNACES.clear();
   }

   public static boolean hasFurnaceSkill() {
      try {
         return OpenSkills.открыт("borya", "печка");
      } catch (Throwable var1) {
         return false;
      }
   }

   public static boolean isAutoSmeltEnabled(BoryaEntity var0) {
      return var0 != null && Boolean.TRUE.equals(AUTO_SMELT.get(var0.getUUID()));
   }

   public static boolean isDeliveringFood(BoryaEntity var0) {
      return var0 != null && FOOD_DELIVERIES.containsKey(var0.getUUID());
   }

   public static void cancelFoodDelivery(BoryaEntity var0) {
      if (var0 != null) {
         FOOD_DELIVERIES.remove(var0.getUUID());
      }
   }

   public static Vec3 getFoodDeliveryTarget(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaSmeltHelper.FoodDeliveryOrder var2 = FOOD_DELIVERIES.get(var0.getUUID());
         if (var2 != null && var2.playerUuid != null) {
            Entity var3 = var1.getEntity(var2.playerUuid);
            return var3 != null && var3.isAlive() ? var3.position() : null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void rememberSortedChest(BoryaEntity var0, ServerLevel var1, BlockPos var2, Container var3) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         BlockPos var4 = canonicalPos(var1, var2);
         HashMap var5 = new HashMap();
         int var6 = 0;
         int var7 = 0;

         for (int var8 = 0; var8 < var3.getContainerSize(); var8++) {
            ItemStack var9 = var3.getItem(var8);
            if (var9 != null && !var9.isEmpty()) {
               String var10 = itemPath(var9);
               if (!var10.isEmpty()) {
                  REMEMBERED_ITEM_CHEST.put(itemMemKey(var0, var1, var10), var4);
               }

               int var11 = safeCategoryOf(var9);
               if (var11 >= 0) {
                  var5.merge(var11, var9.getCount(), Integer::sum);
               }

               if (isRawFood(var9) || isCookedFood(var9)) {
                  var6 += var9.getCount();
               }

               if (isSmeltedOreOutput(var9) || isRawOre(var9)) {
                  var7 += var9.getCount();
               }
            }
         }

         if (var6 > 0) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "food_any"), var4);
         }

         if (var7 > 0) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "ore_any"), var4);
         }

         int var12 = -1;
         int var13 = 0;

         for (Entry var15 : var5.entrySet()) {
            if ((Integer)var15.getValue() > var13) {
               var13 = (Integer)var15.getValue();
               var12 = (Integer)var15.getKey();
            }
         }

         if (var12 >= 0) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "sortcat_" + var12), var4);
         }
      }
   }

   private static void rememberItemAndCategory(BoryaEntity var0, ServerLevel var1, ItemStack var2, BlockPos var3) {
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty() && var3 != null) {
         BlockPos var4 = canonicalPos(var1, var3);
         String var5 = itemPath(var2);
         if (!var5.isEmpty()) {
            REMEMBERED_ITEM_CHEST.put(itemMemKey(var0, var1, var5), var4);
         }

         int var6 = safeCategoryOf(var2);
         if (var6 >= 0) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "sortcat_" + var6), var4);
         }

         if (isRawFood(var2) || isCookedFood(var2)) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "food_any"), var4);
         } else if (isSmeltedOreOutput(var2) || isRawOre(var2)) {
            REMEMBERED_CAT_CHEST.put(catMemKey(var0, var1, "ore_any"), var4);
         }
      }
   }

   private static String itemMemKey(BoryaEntity var0, ServerLevel var1, String var2) {
      return var0.getUUID() + "|" + var1.dimension().identifier() + "|" + var2;
   }

   private static String catMemKey(BoryaEntity var0, ServerLevel var1, String var2) {
      return var0.getUUID() + "|" + var1.dimension().identifier() + "|" + var2;
   }

   public static boolean handleGiveCookedFoodRequest(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null && var2 != null) {
         Container var3 = var0.bag();
         if (var3 == null) {
            return false;
         }

         PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
         int var4 = countInInventory(var3, BoryaSmeltHelper::isCookedFood);
         if (var4 > 0) {
            if (var0.distanceToSqr(var2) <= 9.610000000000001) {
               deliverCookedFoodNow(var0, var1, var2, true);
               return true;
            } else {
               startFoodDelivery(var0, var1, var2, true);
               AddonSpeech.speakExact(var0, "Уже бегу, несу перекус!", "радость", 9, null, var2.getEyePosition());
               return true;
            }
         } else {
            boolean var5 = hasInInventory(var3, BoryaSmeltHelper::isRawFood);
            BoryaSmeltHelper.BaseSnapshot var6 = getOrRefreshBase(var0, var1, var1.getGameTime(), true);
            if (var5 && hasFurnaceSkill() && findFirstFurnaceForFood(var1, var6.furnaces) != null) {
               AddonSpeech.speakExact(
                  var0, "Готовой еды в мешке сейчас нет — только сырая! Сейчас сбегаю к печке и пожарю для нас!", "вопрос", 8, null, var2.getEyePosition()
               );
               requestSmeltOrder(var0, var1, var2, null, "food");
            } else if (var5) {
               AddonSpeech.speakExact(
                  var0, "Готовой еды нет, осталась только сырая — сырую давать не буду! Как пожарим, сразу поделюсь!", "вопрос", 8, null, var2.getEyePosition()
               );
            } else {
               AddonSpeech.speakExact(
                  var0, "У меня в мешке сейчас нет готовой еды! Как пожарю или раздобудем — сразу угощу!", "вопрос", 8, null, var2.getEyePosition()
               );
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static void startFoodDelivery(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null) {
         if (var3) {
            BoryaPingHelper.cancelPingOrder(var0);
            cancelSmelt(var0);
            CoopHuntHelper.cancelHunt(var0);
            AddonBoryaState.stopOrder(var0);
            GhastAndCommandFixes.clearComeHereSpot(var0);
            BoryaSmartBrain.setExplicitStayMode(var0, false);
         }

         var0.stop();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BoryaSmeltHelper.FoodDeliveryOrder var4 = new BoryaSmeltHelper.FoodDeliveryOrder();
         var4.playerUuid = var2.getUUID();
         var4.explicitRequest = var3;
         var4.untilTick = var1.getGameTime() + 260L;
         FOOD_DELIVERIES.put(var0.getUUID(), var4);
         var0.getNavigation().moveTo(var2, 1.06);
      }
   }

   private static void tickFoodDelivery(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.FoodDeliveryOrder var4) {
      if (var2 <= var4.untilTick && var4.playerUuid != null) {
         if (var1.getEntity(var4.playerUuid) instanceof ServerPlayer var6 && var6.isAlive() && !(var0.distanceToSqr(var6) > 1296.0)) {
            if (var0.isPassenger()) {
               var0.stopRiding();
            }

            PortalAndDimensionHelper.facePointSmoothly(var0, var6.getEyePosition());
            if (var0.distanceToSqr(var6) <= 9.0) {
               var0.stop();
               var0.getNavigation().stop();
               FOOD_DELIVERIES.remove(var0.getUUID());
               deliverCookedFoodNow(var0, var1, var6, var4.explicitRequest);
            } else {
               if (var0.getNavigation().isDone() || var2 % 14L == 0L) {
                  var0.getNavigation().moveTo(var6, 1.06);
               }
            }
         } else {
            FOOD_DELIVERIES.remove(var0.getUUID());
         }
      } else {
         FOOD_DELIVERIES.remove(var0.getUUID());
      }
   }

   private static void deliverCookedFoodNow(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      Container var4 = var0.bag();
      if (var4 != null) {
         int var5 = countInInventory(var4, BoryaSmeltHelper::isCookedFood);
         if (var5 > 0) {
            int var6 = var5 >= 3 ? 2 + RNG.nextInt(2) : var5;
            ItemStack var7 = extractItems(var4, BoryaSmeltHelper::isHeartyCookedFood, var6);
            if (var7.isEmpty()) {
               var7 = extractItems(var4, BoryaSmeltHelper::isCookedFood, var6);
            }

            if (!var7.isEmpty()) {
               PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               CoopHuntHelper.tossStackToPlayer(var0, var1, var2, var7);
               var1.playSound(null, var0.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.65F, 1.22F);
               String[] var8 = var3 ? GIVE_FOOD_REQUEST_LINES : SHARE_FOOD_LINES;
               AddonSpeech.speakExact(var0, var8[RNG.nextInt(var8.length)], "радость", 4, null, var2.getEyePosition());
            }
         }
      }
   }

   public static void toggleAutoSmelt(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (!BoryaCombatHelper.isIncapacitated(var0) && var1 != null) {
         if (!hasFurnaceSkill()) {
            AddonSpeech.speakExact(
               var0,
               "Я пока не освоил печку! Открой навык «Печка» в ветке Боря (H), и я смогу хозяйничать у печей сам!",
               "вопрос",
               8,
               null,
               var2 != null ? var2.getEyePosition() : null
            );
         } else {
            UUID var3 = var0.getUUID();
            boolean var4 = !Boolean.TRUE.equals(AUTO_SMELT.get(var3));
            AUTO_SMELT.put(var3, var4);
            if (var4) {
               AddonSpeech.speakExact(
                  var0,
                  "Режим «Печник дома» включён! Когда мы на базе, я сам буду следить за печами, плавить руду, жарить еду и раскладывать всё по нужным сундукам.",
                  "радость",
                  9,
                  null,
                  var2 != null ? var2.getEyePosition() : null
               );
            } else {
               BoryaSmeltHelper.SmeltJob var5 = JOBS.get(var3);
               if (var5 != null && var5.active && var5.autoTriggered) {
                  cancelSmelt(var0);
               }

               AddonSpeech.speakExact(
                  var0,
                  "Хорошо, «Печник дома» выключен. Буду топить печки только когда попросишь!",
                  "спокойно",
                  3,
                  null,
                  var2 != null ? var2.getEyePosition() : null
               );
            }
         }
      }
   }

   public static boolean isSmeltingActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaSmeltHelper.SmeltJob var1 = JOBS.get(var0.getUUID());
      return var1 != null && var1.active;
   }

   public static void cancelSmelt(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmeltHelper.SmeltJob var1 = JOBS.remove(var0.getUUID());
         if (var1 != null) {
            var1.active = false;
         }
      }
   }

   public static Vec3 getActiveSmeltTarget(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      BoryaSmeltHelper.SmeltJob var1 = JOBS.get(var0.getUUID());
      return var1 != null && var1.active && var1.currentTargetPos != null ? Vec3.atCenterOf(var1.currentTargetPos) : null;
   }

   public static void requestSmeltOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BlockPos var3, String var4) {
      CoreBugFixHooks.cancelCookAndChest(var0);
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         Vec3 var5 = var3 != null ? Vec3.atCenterOf(var3) : (var2 != null ? var2.getEyePosition() : null);
         if (!hasFurnaceSkill()) {
            AddonSpeech.speakExact(
               var0, "Я ещё не умею пользоваться печкой! Прокачай навык «Печка» в ветке Боря (H) — и сразу возьмусь за дело!", "вопрос", 8, null, var5
            );
         } else {
            String var6 = var4 != null && !var4.isEmpty() ? var4 : "all";
            long var7 = var1.getGameTime();
            BoryaSmeltHelper.BaseSnapshot var9 = getOrRefreshBase(var0, var1, var7, true);
            ArrayList var10 = new ArrayList<>(var9.furnaces);
            if (var3 != null && getFurnaceKind(var1, var3) != 0) {
               var10.remove(var3);
               var10.add(0, var3);
            }

            if (var10.isEmpty()) {
               AddonSpeech.speakExact(var0, "Поблизости нет ни печки, ни плавильни, ни коптильни! Поставь рядом — и я всё сделаю.", "вопрос", 8, null, var5);
            } else {
               if (var3 != null) {
                  int var11 = getFurnaceKind(var1, var3);
                  if ("food".equals(var6) && var11 == 2) {
                     BlockPos var19 = findFirstFurnaceForFood(var1, var10);
                     if (var19 == null) {
                        AddonSpeech.speakExact(
                           var0,
                           "Это плавильня — она только для руды и металла! Поставь обычную печку или коптильню, и я мигом пожарю еду.",
                           "вопрос",
                           8,
                           null,
                           var5
                        );
                        return;
                     }

                     AddonSpeech.speakExact(
                        var0,
                        "В плавильне еду не пожарить — она для руды! Но рядом есть печка, понесу еду туда!",
                        "радость",
                        4,
                        null,
                        Vec3.atCenterOf(var19)
                     );
                     var3 = var19;
                  } else if ("ore".equals(var6) && var11 == 3) {
                     BlockPos var12 = findFirstFurnaceForOre(var1, var10);
                     if (var12 == null) {
                        AddonSpeech.speakExact(
                           var0, "Это коптильня — в ней жарят только еду! Для руды нужна обычная печка или плавильня.", "вопрос", 8, null, var5
                        );
                        return;
                     }

                     AddonSpeech.speakExact(
                        var0, "Коптильня только для еды, но рядом есть печка под руду — перенесу туда!", "радость", 4, null, Vec3.atCenterOf(var12)
                     );
                     var3 = var12;
                  }
               }

               if ("collect".equals(var6)) {
                  if (!hasAnyOutputOrEmptyBucket(var1, var10, var3)) {
                     AddonSpeech.speakExact(var0, "Заглянул в печки — там пока ничего готового нет!", "вопрос", 8, null, var5);
                     return;
                  }
               } else if ("fuel".equals(var6)) {
                  if (!hasAnyFuelAvailable(var0, var1, var9.chests)) {
                     AddonSpeech.speakExact(var0, "Топлива нигде нет — ни в мешке, ни в сундуках (угля, лавы или досок).", "вопрос", 8, null, var5);
                     return;
                  }
               } else {
                  boolean var17 = "all".equals(var6) || "ore".equals(var6);
                  boolean var20 = "all".equals(var6) || "food".equals(var6);
                  boolean var13 = var17 && hasSmeltableAvailable(var0, var1, var9.chests, true);
                  boolean var14 = var20 && hasSmeltableAvailable(var0, var1, var9.chests, false);
                  boolean var15 = hasAnyActiveOrOutputFurnace(var1, var10, var3);
                  if (!var13 && !var14 && !var15) {
                     String var16 = "ore".equals(var6)
                        ? "Ни в мешке, ни в сундуках рядом нет сырой руды для плавки!"
                        : (
                           "food".equals(var6)
                              ? "Сырой еды ни в мешке, ни в сундуках рядом не нашлось — жарить пока нечего!"
                              : "Проверил мешок и сундуки — ни руды, ни сырой еды для плавки сейчас нет!"
                        );
                     AddonSpeech.speakExact(var0, var16, "вопрос", 8, null, var5);
                     return;
                  }

                  if ((var13 || var14) && !hasAnyFuelAvailable(var0, var1, var9.chests) && !hasAnyFurnaceWithFuel(var1, var10)) {
                     AddonSpeech.speakExact(
                        var0, "Сырьё есть, а топлива нигде нет — ни в мешке, ни в сундуках (ни угля, ни лавы, ни досок)!", "грусть", 14, null, var5
                     );
                     return;
                  }
               }

               BoryaPingHelper.cancelPingOrder(var0);
               cancelFoodDelivery(var0);
               CoopHuntHelper.cancelHunt(var0);
               AddonBoryaState.stopOrder(var0);
               GhastAndCommandFixes.cancelSpotAndFollowForExternalOrder(var0);
               var0.stop();
               BoryaSmeltHelper.SmeltJob var18 = new BoryaSmeltHelper.SmeltJob();
               var18.active = true;
               var18.autoTriggered = false;
               var18.mode = var6;
               var18.specificFurnacePos = var3;
               var18.playerUuid = var2 != null ? var2.getUUID() : null;
               var18.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               var18.startedTick = var7;
               var18.untilTick = var7 + 6000L;
               JOBS.put(var0.getUUID(), var18);

               String var21 = switch (var6) {
                  case "ore" -> "Понял! Беру руду, разжигаю плавильню и печки — слитки сложу в нужный сундук!";
                  case "food" -> "Есть! Сейчас пожарю всю еду — запас возьму с собой, лишнее уберу в сундук с едой!";
                  case "collect" -> "Иду забирать готовое из печек и раскладывать по своим сундукам!";
                  case "fuel" -> "Понял! Сейчас проверю топливо и аккуратно заправлю печку!";
                  default -> "Принято! Займусь печами — всё переплавлю и разложу по местам!";
               };
               AddonSpeech.speakExact(var0, var21, "радость", 9, null, var5);
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         BoryaSmeltHelper.CareState var4 = CARE_STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaSmeltHelper.CareState());
         if (var2 >= var4.nextBaseScanTick) {
            var4.nextBaseScanTick = var2 + 300L;
            getOrRefreshBase(var0, var1, var2, false);
         }

         BoryaSmeltHelper.FoodDeliveryOrder var5 = FOOD_DELIVERIES.get(var0.getUUID());
         if (var5 != null) {
            tickFoodDelivery(var0, var1, var2, var5);
         } else {
            if (var2 % 40L == 0L) {
               tickCookedFoodCare(var0, var1, var2, var4);
            }

            BoryaSmeltHelper.SmeltJob var6 = JOBS.get(var0.getUUID());
            if (var6 != null && var6.active) {
               tickSmeltJob(var0, var1, var2, var6);
            } else {
               if (var2 >= var4.nextHomeRawFoodCheckTick) {
                  var4.nextHomeRawFoodCheckTick = var2 + 120L;
                  if (tryHandleHomeBagDropAndCollect(var0, var1, var2)) {
                     return;
                  }
               }

               if (hasFurnaceSkill() && isAutoSmeltEnabled(var0) && var2 >= var4.nextAutoCheckTick) {
                  var4.nextAutoCheckTick = var2 + 200L;
                  tryStartAutoSmelt(var0, var1, var2);
               }
            }
         }
      } else {
         cancelSmelt(var0);
         cancelFoodDelivery(var0);
      }
   }

   private static BoryaSmeltHelper.BaseSnapshot getOrRefreshBase(BoryaEntity var0, ServerLevel var1, long var2, boolean var4) {
      UUID var5 = var0.getUUID();
      BlockPos var6 = var0.blockPosition();
      BoryaSmeltHelper.BaseSnapshot var7 = BASE_CACHE.get(var5);
      if (!var4 && var7 != null && var2 - var7.scannedTick < 50L && var7.origin != null && var7.origin.distSqr(var6) <= 36.0) {
         return var7;
      }

      BoryaSmeltHelper.BaseSnapshot var8 = new BoryaSmeltHelper.BaseSnapshot();
      var8.scannedTick = var2;
      var8.origin = var6;
      var8.furnaces.addAll(scanNearbyFurnaces(var1, var6));
      var8.chests.addAll(scanNearbyStorageChests(var1, var6));
      BASE_CACHE.put(var5, var8);

      for (BlockPos var10 : var8.chests) {
         Container var11 = getStorageInventory(var1, var10);
         if (var11 != null) {
            rememberSortedChest(var0, var1, var10, var11);
         }
      }

      return var8;
   }

   private static void tickCookedFoodCare(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.CareState var4) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         Container var5 = var0.bag();
         if (var5 != null) {
            if (var2 >= var4.nextSelfEatTick && var0.getHealth() <= var0.getMaxHealth() - 3.0F) {
               int var6 = findFirstSlot(var5, BoryaSmeltHelper::isCookedFood);
               if (var6 >= 0) {
                  ItemStack var7 = var5.getItem(var6);
                  CoreBugFixHooks.restoreSaturationAfterSmeltEat(var0, var7);
                  var7.shrink(1);
                  if (var7.isEmpty()) {
                     var5.setItem(var6, ItemStack.EMPTY);
                  }

                  var5.setChanged();
                  var0.heal(5.0F);
                  var4.nextSelfEatTick = var2 + 140L;
                  var1.playSound(null, var0.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.7F, 1.05F);
                  var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.35, var0.getZ(), 3, 0.25, 0.2, 0.25, 0.02);
               }
            }

            if (hasFurnaceSkill() && var2 >= var4.nextShareTick && var0.getTarget() == null) {
               if (!BoryaOrderController.hasActivePlayerOrder(var0) && !BoryaSmartBrain.isExplicitStayMode(var0)) {
                  int var8 = countInInventory(var5, BoryaSmeltHelper::isCookedFood);
                  if (var8 >= 4) {
                     ServerPlayer var9 = findNearestHungrySurvivalPlayer(var1, var0, 12.0);
                     if (var9 != null) {
                        var4.nextShareTick = var2 + 1800L;
                        if (var0.distanceToSqr(var9) <= 9.610000000000001) {
                           deliverCookedFoodNow(var0, var1, var9, false);
                        } else {
                           startFoodDelivery(var0, var1, var9, false);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean tryHandleHomeBagDropAndCollect(BoryaEntity var0, ServerLevel var1, long var2) {
      if (CoreBugFixHooks.shouldSmeltYieldToPhase8(var0, var1)) {
         return false;
      }

      if (var0.getTarget() != null || var0.isPassenger() || BoryaSmartBrain.isExplicitStayMode(var0)) {
         return false;
      }

      if (!BoryaOrderController.hasActivePlayerOrder(var0) && !GhastAndCommandFixes.isFollowingPlayer(var0)) {
         BoryaSmeltHelper.BaseSnapshot var4 = getOrRefreshBase(var0, var1, var2, false);
         Set var5 = LOADED_FURNACES.get(var0.getUUID());
         if (hasFurnaceSkill() && var5 != null && !var5.isEmpty()) {
            BlockPos var6 = null;

            for (BlockPos var8 : new ArrayList(var5)) {
               if (!(var8.distSqr(var0.blockPosition()) > 324.0)) {
                  AbstractFurnaceBlockEntity var9 = getFurnaceEntity(var1, var8);
                  if (var9 != null) {
                     boolean var10 = var9.getItem(0).isEmpty();
                     boolean var11 = !var9.getItem(2).isEmpty();
                     boolean var12 = !var9.getItem(1).isEmpty() && var9.getItem(1).getItem() == Items.BUCKET;
                     if (var10 && (var11 || var12)) {
                        var6 = var8;
                        break;
                     }

                     if (var10 && !var11 && !var12) {
                        var5.remove(var8);
                     }
                  } else {
                     var5.remove(var8);
                  }
               }
            }

            if (var6 != null) {
               var0.stop();
               BoryaSmeltHelper.SmeltJob var15 = new BoryaSmeltHelper.SmeltJob();
               var15.active = true;
               var15.autoTriggered = true;
               var15.bagOnly = true;
               var15.mode = "collect";
               var15.specificFurnacePos = var6;
               var15.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               var15.startedTick = var2;
               var15.untilTick = var2 + 600L;
               JOBS.put(var0.getUUID(), var15);
               return true;
            }
         }

         boolean var13 = hasInInventory(var0.bag(), BoryaSmeltHelper::isRawFood);
         boolean var14 = hasInInventory(var0.bag(), BoryaSmeltHelper::isRawOre);
         if (!var13 && !var14) {
            return false;
         }

         if (hasFurnaceSkill() && !var4.furnaces.isEmpty()) {
            BlockPos var16 = var13 ? findBestFurnaceForItem(var1, var4.furnaces, null, false) : null;
            BlockPos var18 = var14 ? findBestFurnaceForItem(var1, var4.furnaces, null, true) : null;
            BlockPos var20 = var16 != null ? var16 : var18;
            if (var20 != null && (hasAnyFuelAvailable(var0, var1, var4.chests) || hasAnyFurnaceWithFuel(var1, var4.furnaces))) {
               var0.stop();
               BoryaSmeltHelper.SmeltJob var23 = new BoryaSmeltHelper.SmeltJob();
               var23.active = true;
               var23.autoTriggered = true;
               var23.bagOnly = true;
               var23.mode = var16 != null && var18 != null ? "all" : (var16 != null ? "food" : "ore");
               var23.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               var23.startedTick = var2;
               var23.untilTick = var2 + 700L;
               JOBS.put(var0.getUUID(), var23);
               String var24 = var16 != null && var18 == null
                  ? "Закину сырую еду из мешка в печку, пусть жарится!"
                  : (var18 != null && var16 == null ? "Закину руду из мешка в печку, пусть плавится!" : "Закину руду и еду из мешка в печки — пусть готовятся!");
               AddonSpeech.speakExact(var0, var24, "радость", 9, null, Vec3.atCenterOf(var20));
               return true;
            }
         }

         if (var13) {
            int var17 = findFirstSlot(var0.bag(), BoryaSmeltHelper::isRawFood);
            if (var17 >= 0) {
               ItemStack var19 = var0.bag().getItem(var17);
               BlockPos var21 = findExistingOrRememberedFoodChest(var0, var1, var0.blockPosition(), var4.chests, var19);
               if (var21 != null) {
                  var0.stop();
                  BoryaSmeltHelper.SmeltJob var22 = new BoryaSmeltHelper.SmeltJob();
                  var22.active = true;
                  var22.autoTriggered = true;
                  var22.bagOnly = true;
                  var22.mode = "stash_raw_food";
                  var22.currentChestPos = var21;
                  var22.currentTargetPos = var21;
                  var22.depositTargetPath = itemPath(var19);
                  var22.depositTargetCategory = safeCategoryOf(var19);
                  var22.depositIsRawFood = true;
                  var22.phase = BoryaSmeltHelper.Phase.DEPOSIT_CHEST;
                  var22.startedTick = var2;
                  var22.untilTick = var2 + 500L;
                  JOBS.put(var0.getUUID(), var22);
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void tryStartAutoSmelt(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (var0.getTarget() == null && !var0.isPassenger() && !BoryaSmartBrain.isExplicitStayMode(var0)) {
            if (!BoryaOrderController.hasActivePlayerOrder(var0) && !GhastAndCommandFixes.isFollowingPlayer(var0)) {
               BoryaSmeltHelper.BaseSnapshot var4 = getOrRefreshBase(var0, var1, var2, false);
               if (!var4.furnaces.isEmpty()) {
                  boolean var5 = hasAnyOutputOrEmptyBucket(var1, var4.furnaces, null);
                  boolean var6 = hasSmeltableAvailable(var0, var1, var4.chests, true) && findFirstFurnaceForOre(var1, var4.furnaces) != null;
                  boolean var7 = hasSmeltableAvailable(var0, var1, var4.chests, false) && findFirstFurnaceForFood(var1, var4.furnaces) != null;
                  boolean var8 = countInInventory(var0.bag(), BoryaSmeltHelper::isCookedFood) < 64;
                  boolean var9 = hasAnyFuelAvailable(var0, var1, var4.chests) || hasAnyFurnaceWithFuel(var1, var4.furnaces);
                  if (var5 || (var6 || var7) && var9) {
                     var0.stop();
                     BoryaSmeltHelper.SmeltJob var10 = new BoryaSmeltHelper.SmeltJob();
                     var10.active = true;
                     var10.autoTriggered = true;
                     var10.mode = var8 && var7 && !var6 ? "food" : "all";
                     var10.phase = BoryaSmeltHelper.Phase.FIND_WORK;
                     var10.startedTick = var2;
                     var10.untilTick = var2 + 6000L;
                     JOBS.put(var0.getUUID(), var10);
                     String var11 = var5 && !var6 && !var7
                        ? "В печках уже всё готово — заберу и разложу по сундукам!"
                        : (
                           var8 && var7
                              ? "Запас готовой еды поредел — пожарю нам в дорогу!"
                              : "Дома накопилась работа для печей — сейчас всё переплавлю и разложу!"
                        );
                     AddonSpeech.speakExact(var0, var11, "радость", 9, null, Vec3.atCenterOf((Vec3i)var4.furnaces.get(0)));
                  }
               }
            }
         }
      }
   }

   private static void tickSmeltJob(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.SmeltJob var4) {
      if (var2 >= var4.untilTick) {
         finishJob(var0, var1, var4, var4.autoTriggered ? null : "Закончил дела с печами!");
      } else {
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         if (var0.getTarget() == null || !var0.getTarget().isAlive() || !(var0.distanceToSqr(var0.getTarget()) <= 25.0)) {
            if ("stash_raw_food".equals(var4.mode)) {
               if (var4.phase == BoryaSmeltHelper.Phase.DEPOSIT_CHEST) {
                  stepDepositToChest(var0, var1, var2, var4);
               } else {
                  finishJob(var0, var1, var4, null);
               }
            } else {
               BoryaSmeltHelper.BaseSnapshot var5 = getOrRefreshBase(var0, var1, var2, false);
               ArrayList var6 = new ArrayList<>(var5.furnaces);
               if (var4.specificFurnacePos != null && getFurnaceKind(var1, var4.specificFurnacePos) != 0) {
                  var6.remove(var4.specificFurnacePos);
                  var6.add(0, var4.specificFurnacePos);
               }

               if (var6.isEmpty()) {
                  finishJob(var0, var1, var4, "Печки рядом пропали — останавливаю плавку.");
               } else {
                  switch (var4.phase) {
                     case FIND_WORK:
                        stepFindWork(var0, var1, var2, var4, var6, var5.chests);
                        break;
                     case PULL_CHEST:
                        stepPullFromChest(var0, var1, var2, var4);
                        break;
                     case LOAD_FURNACE:
                        stepLoadOrTendFurnace(var0, var1, var2, var4, var5.chests);
                        break;
                     case DEPOSIT_CHEST:
                        stepDepositToChest(var0, var1, var2, var4);
                  }
               }
            }
         }
      }
   }

   private static void stepFindWork(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.SmeltJob var4, List<BlockPos> var5, List<BlockPos> var6) {
      if (var2 - var4.lastActionTick >= 3L) {
         var4.lastActionTick = var2;
         if ("collect".equals(var4.mode)) {
            BlockPos var16 = findFurnaceWithOutputOrEmptyBucket(var1, var5, var4.specificFurnacePos);
            if (var16 != null) {
               var4.currentFurnacePos = var16;
               var4.currentTargetPos = var16;
               var4.phase = BoryaSmeltHelper.Phase.LOAD_FURNACE;
            } else if (hasDepositableFinishedInBag(var0)) {
               prepareDepositPhase(var0, var1, var4, var6);
            } else {
               finishJob(
                  var0,
                  var1,
                  var4,
                  var4.totalCollected > 0 ? "Готово! Забрал из печек (" + var4.totalCollected + " шт.) и разложил по нужным сундукам." : "В печках уже пусто!"
               );
            }
         } else if ("fuel".equals(var4.mode)) {
            BlockPos var15 = findFurnaceNeedingFuel(var1, var5, var4.specificFurnacePos, true);
            if (var15 == null) {
               finishJob(var0, var1, var4, var4.totalFuelAdded > 0 ? "Заправил печки топливом! Всё готово к работе." : "В печках уже достаточно топлива!");
            } else if (hasFuelInBag(var0.bag())) {
               var4.currentFurnacePos = var15;
               var4.currentTargetPos = var15;
               var4.phase = BoryaSmeltHelper.Phase.LOAD_FURNACE;
            } else {
               BlockPos var17 = findChestInListWith(var1, var6, BoryaSmeltHelper::isAnyAllowedFuel);
               if (var17 != null) {
                  var4.currentChestPos = var17;
                  var4.currentTargetPos = var17;
                  var4.currentFurnacePos = var15;
                  var4.phase = BoryaSmeltHelper.Phase.PULL_CHEST;
               } else {
                  finishJob(var0, var1, var4, "Топливо закончилось — ни в мешке, ни в сундуках больше нет.");
               }
            }
         } else {
            boolean var7 = "all".equals(var4.mode) || "ore".equals(var4.mode);
            boolean var8 = "all".equals(var4.mode) || "food".equals(var4.mode);
            BlockPos var9 = var7 && hasInInventory(var0.bag(), BoryaSmeltHelper::isRawOre)
               ? findBestFurnaceForItem(var1, var5, var4.specificFurnacePos, true)
               : null;
            BlockPos var10 = var8 && hasInInventory(var0.bag(), BoryaSmeltHelper::isRawFood)
               ? findBestFurnaceForItem(var1, var5, var4.specificFurnacePos, false)
               : null;
            BlockPos var11 = var9 != null ? var9 : var10;
            if (var11 == null) {
               if (!var4.bagOnly) {
                  BlockPos var18 = null;
                  BlockPos var20 = null;
                  if (var7) {
                     var20 = findBestFurnaceForItem(var1, var5, var4.specificFurnacePos, true);
                     if (var20 != null) {
                        var18 = findChestInListWith(var1, var6, BoryaSmeltHelper::isRawOre);
                     }
                  }

                  if (var18 == null && var8) {
                     var20 = findBestFurnaceForItem(var1, var5, var4.specificFurnacePos, false);
                     if (var20 != null) {
                        var18 = findChestInListWith(var1, var6, BoryaSmeltHelper::isRawFood);
                     }
                  }

                  if (var18 != null && hasFreeBagSpace(var0.bag())) {
                     var4.currentChestPos = var18;
                     var4.currentTargetPos = var18;
                     var4.currentFurnacePos = var20;
                     var4.phase = BoryaSmeltHelper.Phase.PULL_CHEST;
                     return;
                  }
               }

               BlockPos var19 = findFurnaceWithOutputOrEmptyBucket(var1, var5, var4.specificFurnacePos);
               if (var19 != null && hasFreeBagSpace(var0.bag())) {
                  var4.currentFurnacePos = var19;
                  var4.currentTargetPos = var19;
                  var4.phase = BoryaSmeltHelper.Phase.LOAD_FURNACE;
               } else if (hasDepositableFinishedInBag(var0)) {
                  prepareDepositPhase(var0, var1, var4, var6);
               } else {
                  String var21;
                  if (var4.totalLoaded > 0) {
                     var21 = var4.autoTriggered ? null : "Закинул всё в печь — пусть плавится, а я пока с тобой! Как доготовится, сам заберу и разложу!";
                  } else if (var4.totalCollected > 0) {
                     int var22 = countInInventory(var0.bag(), BoryaSmeltHelper::isCookedFood);
                     var21 = var4.autoTriggered
                        ? null
                        : (
                           var22 > 0
                              ? "Готово! Забрал из печек и разложил по сундукам (и " + var22 + " шт. готовой еды взял с собой!)."
                              : "Готово! Забрал всё из печек и аккуратно разложил по сундукам!"
                        );
                  } else {
                     var21 = var4.autoTriggered ? null : "В печках уже всё работает или класть больше нечего!";
                  }

                  finishJob(var0, var1, var4, var21);
               }
            } else {
               AbstractFurnaceBlockEntity var12 = getFurnaceEntity(var1, var11);
               boolean var13 = var12 != null && !var12.getItem(1).isEmpty() && var12.getItem(1).getItem() != Items.BUCKET;
               if (!var13 && !hasFuelInBag(var0.bag())) {
                  BlockPos var14 = findChestInListWith(var1, var6, BoryaSmeltHelper::isAnyAllowedFuel);
                  if (var14 != null) {
                     var4.currentChestPos = var14;
                     var4.currentTargetPos = var14;
                     var4.currentFurnacePos = var11;
                     var4.phase = BoryaSmeltHelper.Phase.PULL_CHEST;
                     return;
                  }
               }

               var4.currentFurnacePos = var11;
               var4.currentTargetPos = var11;
               var4.phase = BoryaSmeltHelper.Phase.LOAD_FURNACE;
            }
         }
      }
   }

   private static void stepPullFromChest(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.SmeltJob var4) {
      if (var4.currentChestPos == null) {
         var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.currentChestPos, var2)) {
         if (var2 - var4.lastActionTick >= 4L) {
            var4.lastActionTick = var2;
            BlockPos var5 = canonicalPos(var1, var4.currentChestPos);
            Container var6 = getStorageInventory(var1, var5);
            if (var6 == null) {
               var4.currentChestPos = null;
               var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
            } else {
               var0.stop();
               var0.getNavigation().stop();
               PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var5));
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               boolean var7 = "all".equals(var4.mode) || "ore".equals(var4.mode);
               boolean var8 = "all".equals(var4.mode) || "food".equals(var4.mode);
               if (!"fuel".equals(var4.mode) && !"collect".equals(var4.mode)) {
                  if (var7 && hasFreeBagSpace(var0.bag())) {
                     ItemStack var9 = extractOneKindFromInventory(var6, BoryaSmeltHelper::isRawOre, 64);
                     if (!var9.isEmpty()) {
                        ItemStack var10 = insertIntoInventory(var0.bag(), var9);
                        if (!var10.isEmpty()) {
                           insertIntoInventory(var6, var10);
                        } else {
                           var4.lastSourceChestPos = var5;
                        }
                     }
                  }

                  if (var8 && hasFreeBagSpace(var0.bag())) {
                     ItemStack var12 = extractOneKindFromInventory(var6, BoryaSmeltHelper::isRawFood, 64);
                     if (!var12.isEmpty()) {
                        ItemStack var14 = insertIntoInventory(var0.bag(), var12);
                        if (!var14.isEmpty()) {
                           insertIntoInventory(var6, var14);
                        } else {
                           var4.lastSourceChestPos = var5;
                           rememberItemAndCategory(var0, var1, var12, var5);
                        }
                     }
                  }
               }

               if (!hasGoodFuelInBag(var0.bag()) && hasFreeBagSpace(var0.bag())) {
                  int var13 = Math.max(20, countSmeltableInBag(var0.bag(), var4.mode));
                  ItemStack var15 = pullBestFuelFromInventory(var6, var13, false);
                  if (!var15.isEmpty()) {
                     ItemStack var11 = insertIntoInventory(var0.bag(), var15);
                     if (!var11.isEmpty()) {
                        insertIntoInventory(var6, var11);
                     }
                  }
               }

               var4.currentChestPos = null;
               if (var4.currentFurnacePos != null && getFurnaceKind(var1, var4.currentFurnacePos) != 0) {
                  var4.currentTargetPos = var4.currentFurnacePos;
                  var4.phase = BoryaSmeltHelper.Phase.LOAD_FURNACE;
               } else {
                  var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               }
            }
         }
      }
   }

   private static void stepLoadOrTendFurnace(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.SmeltJob var4, List<BlockPos> var5) {
      if (var4.currentFurnacePos == null) {
         var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
      } else {
         AbstractFurnaceBlockEntity var6 = getFurnaceEntity(var1, var4.currentFurnacePos);
         if (var6 == null) {
            var4.currentFurnacePos = null;
            var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
         } else if (moveCloser(var0, var4.currentFurnacePos, var2)) {
            if (var2 - var4.lastActionTick >= 4L) {
               var4.lastActionTick = var2;
               var0.stop();
               var0.getNavigation().stop();
               Vec3 var7 = Vec3.atCenterOf(var4.currentFurnacePos);
               PortalAndDimensionHelper.facePointSmoothly(var0, var7);
               var0.eyes().разглядывать(var7, 35);
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               int var8 = collectOutputAndEmptyBucket(var0, var6);
               var4.totalCollected += var8;
               if ("collect".equals(var4.mode)) {
                  if (var6.getItem(0).isEmpty() && var6.getItem(2).isEmpty()) {
                     Set var17 = LOADED_FURNACES.get(var0.getUUID());
                     if (var17 != null) {
                        var17.remove(var4.currentFurnacePos);
                     }
                  }

                  var4.currentFurnacePos = null;
                  var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               } else {
                  int var9 = getFurnaceKind(var1, var4.currentFurnacePos);
                  boolean var10 = ("all".equals(var4.mode) || "ore".equals(var4.mode)) && (var9 == 2 || var9 == 1);
                  boolean var11 = ("all".equals(var4.mode) || "food".equals(var4.mode)) && (var9 == 3 || var9 == 1);
                  int var12 = 0;
                  if (!"fuel".equals(var4.mode)) {
                     if (var10) {
                        var12 += loadSmeltableIntoSlot0(var0.bag(), var6, BoryaSmeltHelper::isRawOre);
                     }

                     if (var12 == 0 && var11) {
                        var12 += loadSmeltableIntoSlot0(var0.bag(), var6, BoryaSmeltHelper::isRawFood);
                     }

                     if (var12 > 0) {
                        var4.totalLoaded += var12;
                        LOADED_FURNACES.computeIfAbsent(var0.getUUID(), var0x -> ConcurrentHashMap.newKeySet()).add(var4.currentFurnacePos.immutable());
                        if (var4.lastSourceChestPos != null) {
                           var4.furnaceSourceChest.putIfAbsent(var4.currentFurnacePos, var4.lastSourceChestPos);
                        }
                     }
                  }

                  int var13 = var6.getItem(0).getCount();
                  boolean var14 = "fuel".equals(var4.mode) || var13 > 0;
                  if (var14) {
                     int var15 = Math.max(var13, "fuel".equals(var4.mode) ? 32 : var13);
                     int var16 = loadSmartFuelIntoSlot1(var0, var1, var6, var5, var15, var4);
                     var4.totalFuelAdded += var16;
                     if (var16 > 0) {
                        var1.playSound(null, var4.currentFurnacePos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.PLAYERS, 0.7F, 1.0F);
                     } else if (var6.getItem(1).isEmpty() && var13 > 0 && var2 - var4.lastFuelWarnTick >= 400L) {
                        var4.lastFuelWarnTick = var2;
                        if (!hasAnyFuelAvailable(var0, var1, var5)) {
                           AddonSpeech.speakExact(
                              var0,
                              "Загрузил сырьё в печку, а топлива больше нигде нет! Подкинь угля, лавы или досок — сразу разожгу.",
                              "вопрос",
                              8,
                              null,
                              var7
                           );
                           finishJob(var0, var1, var4, null);
                           return;
                        }
                     }
                  }

                  if ("fuel".equals(var4.mode)) {
                     var4.currentFurnacePos = null;
                  }

                  var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
               }
            }
         }
      }
   }

   private static void prepareDepositPhase(BoryaEntity var0, ServerLevel var1, BoryaSmeltHelper.SmeltJob var2, List<BlockPos> var3) {
      ItemStack var4 = findFirstDepositableFinishedStack(var0);
      if (var4.isEmpty()) {
         var2.phase = BoryaSmeltHelper.Phase.FIND_WORK;
      } else {
         BlockPos var5 = findBestDepositChest(var0, var1, var0.blockPosition(), var3, var4, var2);
         if (var5 == null) {
            finishJob(var0, var1, var2, "Переплавил всё! Свободного места в сундуках нет, поэтому сложил готовое к себе в мешок.");
         } else {
            var2.currentChestPos = var5;
            var2.currentTargetPos = var5;
            var2.depositTargetPath = itemPath(var4);
            var2.depositTargetCategory = safeCategoryOf(var4);
            var2.depositIsRawFood = false;
            var2.phase = BoryaSmeltHelper.Phase.DEPOSIT_CHEST;
         }
      }
   }

   private static void stepDepositToChest(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmeltHelper.SmeltJob var4) {
      if (var4.currentChestPos == null) {
         var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
      } else if (moveCloser(var0, var4.currentChestPos, var2)) {
         if (var2 - var4.lastActionTick >= 4L) {
            var4.lastActionTick = var2;
            BlockPos var5 = canonicalPos(var1, var4.currentChestPos);
            Container var6 = getStorageInventory(var1, var5);
            if (var6 == null) {
               var4.currentChestPos = null;
               var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
            } else {
               var0.stop();
               var0.getNavigation().stop();
               PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var5));
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               Container var7 = var0.bag();
               boolean var8 = false;
               if (!var4.depositIsRawFood && !"stash_raw_food".equals(var4.mode)) {
                  int var19 = countInInventory(var7, BoryaSmeltHelper::isCookedFood);
                  int var20 = Math.max(0, var19 - 128);

                  for (int var21 = 0; var21 < CoreBugFixHooks.safeContainerSlotLimit(var7); var21++) {
                     ItemStack var12 = var7.getItem(var21);
                     if (!var12.isEmpty()) {
                        String var13 = itemPath(var12);
                        boolean var14 = var13.equals(var4.depositTargetPath)
                           || containsSameItem(var6, var12)
                           || var4.depositTargetCategory >= 0 && safeCategoryOf(var12) == var4.depositTargetCategory;
                        if (var14) {
                           if (isSmeltedOreOutput(var12) || var12.getItem() == Items.BUCKET) {
                              ItemStack var22 = insertIntoInventory(var6, var12.copy());
                              if (var22.getCount() != var12.getCount()) {
                                 rememberItemAndCategory(var0, var1, var12, var5);
                                 var7.setItem(var21, var22);
                                 var8 = true;
                              }
                           } else if (isCookedFood(var12) && var20 > 0) {
                              int var15 = Math.min(var12.getCount(), var20);
                              if (var15 > 0) {
                                 ItemStack var16 = var12.copy();
                                 var16.setCount(var15);
                                 ItemStack var17 = insertIntoInventory(var6, var16);
                                 int var18 = var15 - var17.getCount();
                                 if (var18 > 0) {
                                    rememberItemAndCategory(var0, var1, var12, var5);
                                    var12.shrink(var18);
                                    if (var12.isEmpty()) {
                                       var7.setItem(var21, ItemStack.EMPTY);
                                    }

                                    var20 -= var18;
                                    var8 = true;
                                 }
                              }
                           }
                        }
                     }
                  }

                  var7.setChanged();
                  var6.setChanged();
                  var4.currentChestPos = null;
                  if (!var8) {
                     finishJob(var0, var1, var4, "Готово! В подходящем сундуке место кончилось — остальное приберёг в мешке.");
                  } else {
                     var4.phase = BoryaSmeltHelper.Phase.FIND_WORK;
                  }
               } else {
                  for (int var9 = 0; var9 < CoreBugFixHooks.safeContainerSlotLimit(var7); var9++) {
                     ItemStack var10 = var7.getItem(var9);
                     if (!var10.isEmpty() && isRawFood(var10)) {
                        ItemStack var11 = insertIntoInventory(var6, var10.copy());
                        if (var11.getCount() != var10.getCount()) {
                           rememberItemAndCategory(var0, var1, var10, var5);
                           var7.setItem(var9, var11);
                           var8 = true;
                        }
                     }
                  }

                  var7.setChanged();
                  var6.setChanged();
                  var4.currentChestPos = null;
                  finishJob(var0, var1, var4, var8 ? "Убрал сырую еду в сундук с едой — потом пожарю, когда разожжём печку!" : null);
               }
            }
         }
      }
   }

   private static void finishJob(BoryaEntity var0, ServerLevel var1, BoryaSmeltHelper.SmeltJob var2, String var3) {
      var2.active = false;
      JOBS.remove(var0.getUUID());
      var0.stop();
      var0.getNavigation().stop();
      if (var3 != null && !var3.isEmpty()) {
         ServerPlayer var5 = (var2.playerUuid != null ? var1.getEntity(var2.playerUuid) : null) instanceof ServerPlayer var6 ? var6 : null;
         AddonSpeech.speakExact(var0, var3, "радость", 9, null, var5 != null ? var5.getEyePosition() : null);
      }
   }

   private static BlockPos findBestDepositChest(
      BoryaEntity var0, ServerLevel var1, BlockPos var2, List<BlockPos> var3, ItemStack var4, BoryaSmeltHelper.SmeltJob var5
   ) {
      if (var3.isEmpty()) {
         return null;
      }

      String var6 = itemPath(var4);
      int var7 = safeCategoryOf(var4);

      for (BlockPos var9 : var3) {
         Container var10 = getStorageInventory(var1, var9);
         if (var10 != null && containsSameItem(var10, var4) && canAcceptSome(var10, var4)) {
            rememberItemAndCategory(var0, var1, var4, var9);
            return var9;
         }
      }

      BlockPos var13 = REMEMBERED_ITEM_CHEST.get(itemMemKey(var0, var1, var6));
      if (isUsableRememberedChest(var1, var2, var13, var4)) {
         return var13;
      }

      if (var7 >= 0) {
         BlockPos var14 = REMEMBERED_CAT_CHEST.get(catMemKey(var0, var1, "sortcat_" + var7));
         if (isUsableRememberedChest(var1, var2, var14, var4)) {
            return var14;
         }
      }

      String var15 = !isRawFood(var4) && !isCookedFood(var4) ? (!isSmeltedOreOutput(var4) && !isRawOre(var4) ? null : "ore_any") : "food_any";
      if (var15 != null) {
         BlockPos var16 = REMEMBERED_CAT_CHEST.get(catMemKey(var0, var1, var15));
         if (isUsableRememberedChest(var1, var2, var16, var4)) {
            return var16;
         }
      }

      for (BlockPos var11 : var3) {
         Container var12 = getStorageInventory(var1, var11);
         if (var12 != null && chestMatchesCategory(var12, var4, var7) && canAcceptSome(var12, var4)) {
            rememberItemAndCategory(var0, var1, var4, var11);
            return var11;
         }
      }

      if (var5.lastSourceChestPos != null && isUsableRememberedChest(var1, var2, var5.lastSourceChestPos, var4)) {
         return var5.lastSourceChestPos;
      }

      for (BlockPos var20 : var5.furnaceSourceChest.values()) {
         if (isUsableRememberedChest(var1, var2, var20, var4)) {
            return var20;
         }
      }

      for (BlockPos var21 : var3) {
         Container var22 = getStorageInventory(var1, var21);
         if (var22 != null && canAcceptSome(var22, var4)) {
            rememberItemAndCategory(var0, var1, var4, var21);
            return var21;
         }
      }

      return null;
   }

   private static BlockPos findExistingOrRememberedFoodChest(BoryaEntity var0, ServerLevel var1, BlockPos var2, List<BlockPos> var3, ItemStack var4) {
      if (var3.isEmpty()) {
         return null;
      }

      for (BlockPos var6 : var3) {
         Container var7 = getStorageInventory(var1, var6);
         if (var7 != null && containsSameItem(var7, var4) && canAcceptSome(var7, var4)) {
            return var6;
         }
      }

      BlockPos var10 = REMEMBERED_CAT_CHEST.get(catMemKey(var0, var1, "food_any"));
      if (isUsableRememberedChest(var1, var2, var10, var4)) {
         return var10;
      }

      int var11 = safeCategoryOf(var4);
      if (var11 >= 0) {
         BlockPos var12 = REMEMBERED_CAT_CHEST.get(catMemKey(var0, var1, "sortcat_" + var11));
         if (isUsableRememberedChest(var1, var2, var12, var4)) {
            return var12;
         }
      }

      for (BlockPos var8 : var3) {
         Container var9 = getStorageInventory(var1, var8);
         if (var9 != null
            && (hasInInventory(var9, BoryaSmeltHelper::isRawFood) || hasInInventory(var9, BoryaSmeltHelper::isCookedFood))
            && canAcceptSome(var9, var4)) {
            return var8;
         }
      }

      return null;
   }

   private static boolean isUsableRememberedChest(ServerLevel var0, BlockPos var1, BlockPos var2, ItemStack var3) {
      if (var2 != null && !(var2.distSqr(var1) > 576.0)) {
         Container var4 = getStorageInventory(var0, var2);
         return var4 != null && canAcceptSome(var4, var3);
      } else {
         return false;
      }
   }

   private static boolean chestMatchesCategory(Container var0, ItemStack var1, int var2) {
      if (isRawFood(var1) || isCookedFood(var1)) {
         return hasInInventory(var0, var0x -> isRawFood(var0x) || isCookedFood(var0x));
      }

      if (!isSmeltedOreOutput(var1) && !isRawOre(var1)) {
         if (var2 >= 0) {
            for (int var3 = 0; var3 < var0.getContainerSize(); var3++) {
               ItemStack var4 = var0.getItem(var3);
               if (!var4.isEmpty() && safeCategoryOf(var4) == var2) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return hasInInventory(var0, var0x -> isSmeltedOreOutput(var0x) || isRawOre(var0x));
      }
   }

   private static int safeCategoryOf(ItemStack var0) {
      try {
         return ChestSortLogic.categoryOf(var0);
      } catch (Throwable var2) {
         return -1;
      }
   }

   private static BlockPos canonicalPos(ServerLevel var0, BlockPos var1) {
      try {
         BlockPos var2 = ChestSortLogic.canonicalChestPos(var0, var1);
         return var2 != null ? var2 : var1;
      } catch (Throwable var3) {
         return var1;
      }
   }

   private static int loadSmartFuelIntoSlot1(
      BoryaEntity var0, ServerLevel var1, AbstractFurnaceBlockEntity var2, List<BlockPos> var3, int var4, BoryaSmeltHelper.SmeltJob var5
   ) {
      Container var6 = var0.bag();
      ItemStack var7 = var2.getItem(1);
      if (!var7.isEmpty() && var7.getItem() == Items.BUCKET) {
         ItemStack var8 = insertIntoInventory(var6, var7.copy());
         var2.setItem(1, var8);
         var2.setChanged();
         var7 = var2.getItem(1);
      }

      if (!var7.isEmpty()) {
         String var11 = itemPath(var7);
         if ("lava_bucket".equals(var11) || "coal_block".equals(var11) || var7.getCount() >= 8) {
            return 0;
         }
      }

      if (var4 >= 16 && (var7.isEmpty() || "coal_block".equals(itemPath(var7))) && tryCraftCoalBlock(var0, var1, var3) && !var5.announcedCoalBlock) {
         var5.announcedCoalBlock = true;
         AddonSpeech.speakExact(
            var0,
            "Собрал 9 угля в угольный блок — так хватит на 80 переплавок вместо 72, выгоднее!",
            "радость",
            4,
            null,
            Vec3.atCenterOf(var2.getBlockPos())
         );
      }

      if (var7.isEmpty() && var4 >= 20) {
         ItemStack var12 = extractByPath(var6, "lava_bucket", 1);
         if (!var12.isEmpty()) {
            var2.setItem(1, var12);
            var2.setChanged();
            if (!var5.announcedLava) {
               var5.announcedLava = true;
               AddonSpeech.speakExact(
                  var0,
                  "Партия большая — заправил печку ведром лавы, пустое ведро потом сам заберу!",
                  "радость",
                  9,
                  null,
                  Vec3.atCenterOf(var2.getBlockPos())
               );
            }

            return 1;
         }
      }

      if (!var7.isEmpty() && var7.getCount() < var7.getMaxStackSize()) {
         String var14 = itemPath(var7);
         if (isAllowedFuelPath(var14) && !"lava_bucket".equals(var14)) {
            int var9 = Math.min(8, var7.getMaxStackSize() - var7.getCount());
            ItemStack var10 = extractByPath(var6, var14, var9);
            if (!var10.isEmpty()) {
               var7.grow(var10.getCount());
               var2.setChanged();
               return var10.getCount();
            }
         }

         return 0;
      } else {
         ItemStack var13 = pullBestFuelFromInventory(var6, var4, true);
         if (!var13.isEmpty()) {
            var2.setItem(1, var13);
            var2.setChanged();
            if ("lava_bucket".equals(itemPath(var13)) && !var5.announcedLava) {
               var5.announcedLava = true;
               AddonSpeech.speakExact(
                  var0,
                  "Заправил печку ведром лавы — хватит надолго, пустое ведро потом верну!",
                  "радость",
                  9,
                  null,
                  Vec3.atCenterOf(var2.getBlockPos())
               );
            }

            return var13.getCount();
         } else {
            return 0;
         }
      }
   }

   private static boolean tryCraftCoalBlock(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      return CoreBugFixHooks.safeTryCraftCoalBlock(var0, var1, var2);
   }

   private static ItemStack pullBestFuelFromInventory(Container var0, int var1, boolean var2) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      if (var1 >= 20) {
         ItemStack var3 = extractByPath(var0, "lava_bucket", 1);
         if (!var3.isEmpty()) {
            return var3;
         }
      }

      if (var1 >= 10 || countByPath(var0, "coal_block") > 0) {
         int var10 = Math.max(1, Math.min(2, (var1 + 79) / 80));
         ItemStack var4 = extractByPath(var0, "coal_block", var10);
         if (!var4.isEmpty()) {
            return var4;
         }
      }

      int var11 = Math.max(1, Math.min(16, (var1 + 7) / 8));
      ItemStack var12 = extractByPath(var0, "coal", var11);
      if (!var12.isEmpty()) {
         return var12;
      } else {
         ItemStack var5 = extractByPath(var0, "charcoal", var11);
         if (!var5.isEmpty()) {
            return var5;
         } else {
            int var6 = Math.max(2, Math.min(24, (var1 * 2 + 2) / 3));
            ItemStack var7 = extractOneKindFromInventory(var0, BoryaSmeltHelper::isWoodenPlank, var6);
            if (!var7.isEmpty()) {
               return var7;
            } else {
               int var8 = Math.max(4, Math.min(32, var1 * 2));
               ItemStack var9 = extractByPath(var0, "stick", var8);
               if (!var9.isEmpty()) {
                  return var9;
               } else {
                  return var2 ? extractByPath(var0, "lava_bucket", 1) : ItemStack.EMPTY;
               }
            }
         }
      }
   }

   private static int collectOutputAndEmptyBucket(BoryaEntity var0, AbstractFurnaceBlockEntity var1) {
      Container var2 = var0.bag();
      int var3 = 0;
      ItemStack var4 = var1.getItem(2);
      if (!var4.isEmpty()) {
         int var5 = var4.getCount();
         ItemStack var6 = insertIntoInventory(var2, var4.copy());
         int var7 = var5 - var6.getCount();
         if (var7 > 0) {
            BoryaXpShareHelper.onBoryaCollectedSmeltOutput(var0, var4, var7);
            var1.setItem(2, var6);
            var1.setChanged();
            var3 += var7;
         }
      }

      ItemStack var8 = var1.getItem(1);
      if (!var8.isEmpty() && var8.getItem() == Items.BUCKET) {
         ItemStack var9 = insertIntoInventory(var2, var8.copy());
         if (var9.isEmpty()) {
            var1.setItem(1, ItemStack.EMPTY);
            var1.setChanged();
         }
      }

      return var3;
   }

   private static int loadSmeltableIntoSlot0(Container var0, AbstractFurnaceBlockEntity var1, Predicate<ItemStack> var2) {
      ItemStack var3 = var1.getItem(0);
      if (!var3.isEmpty()) {
         if (var2.test(var3) && var3.getCount() < var3.getMaxStackSize()) {
            int var6 = var3.getMaxStackSize() - var3.getCount();
            ItemStack var5 = extractSameItem(var0, var3, var6);
            if (!var5.isEmpty()) {
               var3.grow(var5.getCount());
               var1.setChanged();
               return var5.getCount();
            } else {
               return 0;
            }
         } else {
            return 0;
         }
      } else {
         ItemStack var4 = extractOneKindFromInventory(var0, var2, 64);
         if (!var4.isEmpty()) {
            var1.setItem(0, var4);
            var1.setChanged();
            return var4.getCount();
         } else {
            return 0;
         }
      }
   }

   private static BlockPos findBestFurnaceForItem(ServerLevel var0, List<BlockPos> var1, BlockPos var2, boolean var3) {
      if (var2 != null && canLoadFurnace(var0, var2, var3)) {
         return var2;
      }

      int var4 = var3 ? 2 : 3;

      for (BlockPos var6 : var1) {
         if (getFurnaceKind(var0, var6) == var4 && isFurnaceSlot0Empty(var0, var6)) {
            return var6;
         }
      }

      for (BlockPos var10 : var1) {
         if (getFurnaceKind(var0, var10) == 1 && isFurnaceSlot0Empty(var0, var10)) {
            return var10;
         }
      }

      for (BlockPos var11 : var1) {
         if (getFurnaceKind(var0, var11) == var4 && canLoadFurnace(var0, var11, var3)) {
            return var11;
         }
      }

      for (BlockPos var12 : var1) {
         if (getFurnaceKind(var0, var12) == 1 && canLoadFurnace(var0, var12, var3)) {
            return var12;
         }
      }

      return null;
   }

   private static boolean isFurnaceSlot0Empty(ServerLevel var0, BlockPos var1) {
      AbstractFurnaceBlockEntity var2 = getFurnaceEntity(var0, var1);
      return var2 != null && var2.getItem(0).isEmpty();
   }

   private static boolean canLoadFurnace(ServerLevel var0, BlockPos var1, boolean var2) {
      int var3 = getFurnaceKind(var0, var1);
      if (var2 && var3 != 2 && var3 != 1) {
         return false;
      }

      if (!var2 && var3 != 3 && var3 != 1) {
         return false;
      }

      AbstractFurnaceBlockEntity var4 = getFurnaceEntity(var0, var1);
      if (var4 == null) {
         return false;
      }

      ItemStack var5 = var4.getItem(0);
      return var5.isEmpty() || (var2 ? isRawOre(var5) : isRawFood(var5)) && var5.getCount() < var5.getMaxStackSize();
   }

   private static BlockPos findFirstFurnaceForOre(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         if (getFurnaceKind(var0, var3) == 2) {
            return var3;
         }
      }

      for (BlockPos var5 : var1) {
         if (getFurnaceKind(var0, var5) == 1) {
            return var5;
         }
      }

      return null;
   }

   private static BlockPos findFirstFurnaceForFood(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         if (getFurnaceKind(var0, var3) == 3) {
            return var3;
         }
      }

      for (BlockPos var5 : var1) {
         if (getFurnaceKind(var0, var5) == 1) {
            return var5;
         }
      }

      return null;
   }

   private static BlockPos findFurnaceWithOutputOrEmptyBucket(ServerLevel var0, List<BlockPos> var1, BlockPos var2) {
      for (BlockPos var5 : var2 != null ? List.of(var2) : var1) {
         AbstractFurnaceBlockEntity var6 = getFurnaceEntity(var0, var5);
         if (var6 != null) {
            if (!var6.getItem(2).isEmpty()) {
               return var5;
            }

            ItemStack var7 = var6.getItem(1);
            if (!var7.isEmpty() && var7.getItem() == Items.BUCKET) {
               return var5;
            }
         }
      }

      return null;
   }

   private static BlockPos findFurnaceNeedingFuel(ServerLevel var0, List<BlockPos> var1, BlockPos var2, boolean var3) {
      for (BlockPos var6 : var2 != null ? List.of(var2) : var1) {
         AbstractFurnaceBlockEntity var7 = getFurnaceEntity(var0, var6);
         if (var7 != null && (var3 || !var7.getItem(0).isEmpty())) {
            ItemStack var8 = var7.getItem(1);
            if (var8.isEmpty() || var8.getItem() == Items.BUCKET) {
               return var6;
            }
         }
      }

      return null;
   }

   private static BlockPos findActiveOrOutputFurnace(ServerLevel var0, List<BlockPos> var1, BlockPos var2) {
      for (BlockPos var5 : var2 != null ? List.of(var2) : var1) {
         AbstractFurnaceBlockEntity var6 = getFurnaceEntity(var0, var5);
         if (var6 != null) {
            if (!var6.getItem(0).isEmpty() || !var6.getItem(2).isEmpty()) {
               return var5;
            }

            ItemStack var7 = var6.getItem(1);
            if (!var7.isEmpty() && var7.getItem() == Items.BUCKET) {
               return var5;
            }
         }
      }

      return null;
   }

   private static boolean hasAnyOutputOrEmptyBucket(ServerLevel var0, List<BlockPos> var1, BlockPos var2) {
      return findFurnaceWithOutputOrEmptyBucket(var0, var1, var2) != null;
   }

   private static boolean hasAnyActiveOrOutputFurnace(ServerLevel var0, List<BlockPos> var1, BlockPos var2) {
      return findActiveOrOutputFurnace(var0, var1, var2) != null;
   }

   private static boolean hasAnyFurnaceWithFuel(ServerLevel var0, List<BlockPos> var1) {
      for (BlockPos var3 : var1) {
         AbstractFurnaceBlockEntity var4 = getFurnaceEntity(var0, var3);
         if (var4 != null) {
            ItemStack var5 = var4.getItem(1);
            if (!var5.isEmpty() && var5.getItem() != Items.BUCKET) {
               return true;
            }
         }
      }

      return false;
   }

   private static List<BlockPos> scanNearbyFurnaces(ServerLevel var0, BlockPos var1) {
      return CoreBugFixHooks.fastScanNearbyFurnaces(var0, var1);
   }

   private static List<BlockPos> scanNearbyStorageChests(ServerLevel var0, BlockPos var1) {
      try {
         ArrayList var2 = new ArrayList<>(ChestSortLogic.findStorageChests(var0, var1, 18));
         var2.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)));
         return var2;
      } catch (Throwable var3) {
         return List.of();
      }
   }

   private static BlockPos findChestInListWith(ServerLevel var0, List<BlockPos> var1, Predicate<ItemStack> var2) {
      for (BlockPos var4 : var1) {
         Container var5 = getStorageInventory(var0, var4);
         if (var5 != null && hasInInventory(var5, var2)) {
            return var4;
         }
      }

      return null;
   }

   private static Container getStorageInventory(ServerLevel var0, BlockPos var1) {
      try {
         return ChestSortLogic.resolveContainer(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static AbstractFurnaceBlockEntity getFurnaceEntity(ServerLevel var0, BlockPos var1) {
      if (!CoreBugFixHooks.isBlockPosLoaded(var0, var1)) {
         return null;
      } else {
         return var0.getBlockEntity(var1) instanceof AbstractFurnaceBlockEntity var3 ? var3 : null;
      }
   }

   private static int getFurnaceKind(ServerLevel var0, BlockPos var1) {
      if (!CoreBugFixHooks.isBlockPosLoaded(var0, var1)) {
         return 0;
      }

      Block var2 = var0.getBlockState(var1).getBlock();
      Identifier var3 = BuiltInRegistries.BLOCK.getKey(var2);
      if (var3 == null) {
         return 0;
      }

      return switch (var3.getPath()) {
         case "furnace" -> 1;
         case "blast_furnace" -> 2;
         case "smoker" -> 3;
         default -> 0;
      };
   }

   private static boolean isWithinReach(BoryaEntity var0, BlockPos var1, double var2) {
      return CoreBugFixHooks.smeltIsWithinReach(var0, var1, var2);
   }

   private static boolean moveCloser(BoryaEntity var0, BlockPos var1, long var2) {
      return CoreBugFixHooks.smeltMoveCloser(var0, var1, var2);
   }

   private static String itemPath(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Identifier var1 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         return var1 != null ? var1.getPath() : "";
      } else {
         return "";
      }
   }

   public static boolean isRawOre(ItemStack var0) {
      return RAW_ORES.contains(itemPath(var0));
   }

   public static boolean isRawFood(ItemStack var0) {
      return RAW_FOODS.contains(itemPath(var0));
   }

   public static boolean isCookedFood(ItemStack var0) {
      return READY_COOKED_FOODS.contains(itemPath(var0));
   }

   private static boolean isHeartyCookedFood(ItemStack var0) {
      return HEARTY_COOKED_FOODS.contains(itemPath(var0));
   }

   public static boolean isSmeltedOreOutput(ItemStack var0) {
      return SMELTED_ORE_OUTPUTS.contains(itemPath(var0));
   }

   private static boolean isWoodenPlank(ItemStack var0) {
      return itemPath(var0).endsWith("_planks");
   }

   private static boolean isAllowedFuelPath(String var0) {
      return "coal_block".equals(var0)
         || "coal".equals(var0)
         || "charcoal".equals(var0)
         || "lava_bucket".equals(var0)
         || "stick".equals(var0)
         || var0.endsWith("_planks");
   }

   private static boolean isAnyAllowedFuel(ItemStack var0) {
      return isAllowedFuelPath(itemPath(var0));
   }

   private static boolean hasFuelInBag(Container var0) {
      return hasInInventory(var0, BoryaSmeltHelper::isAnyAllowedFuel);
   }

   private static boolean hasGoodFuelInBag(Container var0) {
      return countByPath(var0, "coal_block") > 0
         || countByPath(var0, "lava_bucket") > 0
         || countByPath(var0, "coal") >= 4
         || countByPath(var0, "charcoal") >= 4;
   }

   private static boolean hasAnyFuelAvailable(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      return hasFuelInBag(var0.bag()) || findChestInListWith(var1, var2, BoryaSmeltHelper::isAnyAllowedFuel) != null;
   }

   private static boolean hasSmeltableAvailable(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2, boolean var3) {
      Predicate var4 = var3 ? BoryaSmeltHelper::isRawOre : BoryaSmeltHelper::isRawFood;
      return hasInInventory(var0.bag(), var4) || findChestInListWith(var1, var2, var4) != null;
   }

   private static int countSmeltableInBag(Container var0, String var1) {
      int var2 = 0;
      if ("all".equals(var1) || "ore".equals(var1)) {
         var2 += countInInventory(var0, BoryaSmeltHelper::isRawOre);
      }

      if ("all".equals(var1) || "food".equals(var1)) {
         var2 += countInInventory(var0, BoryaSmeltHelper::isRawFood);
      }

      return var2;
   }

   private static boolean hasDepositableFinishedInBag(BoryaEntity var0) {
      return !findFirstDepositableFinishedStack(var0).isEmpty();
   }

   private static ItemStack findFirstDepositableFinishedStack(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return ItemStack.EMPTY;
      }

      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var1); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (!var3.isEmpty() && (isSmeltedOreOutput(var3) || var3.getItem() == Items.BUCKET)) {
            return var3;
         }
      }

      int var4 = countInInventory(var1, BoryaSmeltHelper::isCookedFood);
      if (var4 > 128) {
         int var5 = findFirstSlot(var1, BoryaSmeltHelper::isCookedFood);
         if (var5 >= 0) {
            return var1.getItem(var5);
         }
      }

      return ItemStack.EMPTY;
   }

   private static boolean hasInInventory(Container var0, Predicate<ItemStack> var1) {
      return findFirstSlot(var0, var1) >= 0;
   }

   private static int findFirstSlot(Container var0, Predicate<ItemStack> var1) {
      if (var0 == null) {
         return -1;
      }

      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var0); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && var1.test(var3)) {
            return var2;
         }
      }

      return -1;
   }

   private static int countInInventory(Container var0, Predicate<ItemStack> var1) {
      if (var0 == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < CoreBugFixHooks.safeContainerSlotLimit(var0); var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty() && var1.test(var4)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private static int countByPath(Container var0, String var1) {
      return countInInventory(var0, var1x -> var1.equals(itemPath(var1x)));
   }

   private static boolean hasFreeBagSpace(Container var0) {
      return CoreBugFixHooks.safeSmeltHasFreeBagSpace(var0);
   }

   private static boolean containsSameItem(Container var0, ItemStack var1) {
      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var0); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && ItemStack.isSameItemSameComponents(var3, var1)) {
            return true;
         }
      }

      return false;
   }

   private static boolean canAcceptSome(Container var0, ItemStack var1) {
      for (int var2 = 0; var2 < CoreBugFixHooks.safeContainerSlotLimit(var0); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (var3.isEmpty()) {
            return true;
         }

         if (ItemStack.isSameItemSameComponents(var3, var1) && var3.getCount() < var3.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private static ItemStack extractByPath(Container var0, String var1, int var2) {
      return extractOneKindFromInventory(var0, var1x -> var1.equals(itemPath(var1x)), var2);
   }

   private static ItemStack extractSameItem(Container var0, ItemStack var1, int var2) {
      return extractOneKindFromInventory(var0, var1x -> ItemStack.isSameItemSameComponents(var1x, var1), var2);
   }

   private static ItemStack extractItems(Container var0, Predicate<ItemStack> var1, int var2) {
      return extractOneKindFromInventory(var0, var1, var2);
   }

   private static ItemStack extractOneKindFromInventory(Container var0, Predicate<ItemStack> var1, int var2) {
      if (var0 != null && var2 > 0) {
         ItemStack var3 = ItemStack.EMPTY;

         for (int var4 = 0; var4 < CoreBugFixHooks.safeContainerSlotLimit(var0); var4++) {
            ItemStack var5 = var0.getItem(var4);
            if (!var5.isEmpty() && var1.test(var5)) {
               if (var3.isEmpty()) {
                  int var6 = Math.min(var2, Math.min(var5.getCount(), var5.getMaxStackSize()));
                  var3 = var5.split(var6);
                  if (var5.isEmpty()) {
                     var0.setItem(var4, ItemStack.EMPTY);
                  }
               } else if (ItemStack.isSameItemSameComponents(var3, var5)) {
                  int var8 = Math.min(var2, var3.getMaxStackSize()) - var3.getCount();
                  if (var8 <= 0) {
                     break;
                  }

                  int var7 = Math.min(var8, var5.getCount());
                  var5.shrink(var7);
                  if (var5.isEmpty()) {
                     var0.setItem(var4, ItemStack.EMPTY);
                  }

                  var3.grow(var7);
               }

               if (!var3.isEmpty() && var3.getCount() >= Math.min(var2, var3.getMaxStackSize())) {
                  break;
               }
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

   private static ItemStack insertIntoInventory(Container var0, ItemStack var1) {
      return CoreBugFixHooks.safeSmeltInsertIntoInventory(var0, var1);
   }

   private static ServerPlayer findNearestHungrySurvivalPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      return CoreBugFixHooks.findOwnedHungrySurvivalPlayer(var0, var1, var2);
   }

   private static final class BaseSnapshot {
      long scannedTick;
      BlockPos origin;
      final List<BlockPos> furnaces = new ArrayList<>();
      final List<BlockPos> chests = new ArrayList<>();
   }

   private static final class CareState {
      long nextSelfEatTick;
      long nextShareTick;
      long nextAutoCheckTick;
      long nextHomeRawFoodCheckTick;
      long nextBaseScanTick;
   }

   private static final class FoodDeliveryOrder {
      UUID playerUuid;
      boolean explicitRequest;
      long untilTick;
   }

   private enum Phase {
      FIND_WORK,
      PULL_CHEST,
      LOAD_FURNACE,
      DEPOSIT_CHEST;
   }

   private static final class SmeltJob {
      boolean active;
      boolean autoTriggered;
      boolean bagOnly;
      String mode = "all";
      BlockPos specificFurnacePos;
      UUID playerUuid;
      BoryaSmeltHelper.Phase phase = BoryaSmeltHelper.Phase.FIND_WORK;
      BlockPos currentTargetPos;
      BlockPos currentFurnacePos;
      BlockPos currentChestPos;
      BlockPos lastSourceChestPos;
      String depositTargetPath;
      int depositTargetCategory = -1;
      boolean depositIsRawFood;
      final Map<BlockPos, BlockPos> furnaceSourceChest = new HashMap<>();
      long startedTick;
      long untilTick;
      long lastActionTick;
      long lastFuelWarnTick;
      int totalLoaded;
      int totalCollected;
      int totalFuelAdded;
      boolean announcedCoalBlock;
      boolean announcedLava;
   }
}
