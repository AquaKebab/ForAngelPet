package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Moves;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1690;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1810;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_7923;

public final class BoryaSmartBrain {
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> LAST_SWING_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> BOAT_NO_REBOARD_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> PENDING_BOAT_ID = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PENDING_BOAT_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> PENDING_BOAT_AUTO = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> SHARED_BOAT_ID = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> SHARED_BOAT_PLAYER = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> MANUAL_DECLINED_BOAT_ID = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> EXPLICIT_STAY_MODE = new ConcurrentHashMap<>();
   private static final ThreadLocal<Boolean> INTENTIONAL_BOARD = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, BoryaSmartBrain.StuckState> STUCK_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_NO_BLOCKS_MSG = new ConcurrentHashMap<>();
   private static final Set<String> SOFT_NATURAL_DIG_PATHS = Set.of(
      "dirt",
      "grass_block",
      "coarse_dirt",
      "rooted_dirt",
      "podzol",
      "mycelium",
      "mud",
      "sand",
      "red_sand",
      "gravel",
      "clay",
      "snow",
      "snow_block",
      "powder_snow",
      "netherrack",
      "soul_sand",
      "soul_soil",
      "end_stone",
      "cobweb",
      "oak_leaves",
      "spruce_leaves",
      "birch_leaves",
      "jungle_leaves",
      "acacia_leaves",
      "dark_oak_leaves",
      "mangrove_leaves",
      "cherry_leaves",
      "azalea_leaves",
      "flowering_azalea_leaves",
      "short_grass",
      "tall_grass",
      "fern",
      "large_fern"
   );
   private static final Set<String> FORBIDDEN_BUILDING_PATHS = Set.of(
      "chest",
      "trapped_chest",
      "ender_chest",
      "barrel",
      "furnace",
      "blast_furnace",
      "smoker",
      "crafting_table",
      "enchanting_table",
      "anvil",
      "chipped_anvil",
      "damaged_anvil",
      "tnt",
      "sand",
      "red_sand",
      "gravel",
      "scaffolding",
      "torch",
      "soul_torch",
      "redstone_torch",
      "lantern",
      "soul_lantern",
      "campfire",
      "soul_campfire",
      "spawner",
      "beacon",
      "hopper",
      "dropper",
      "dispenser",
      "observer",
      "piston",
      "sticky_piston",
      "shulker_box",
      "cactus",
      "magma_block",
      "glass",
      "ice",
      "packed_ice",
      "blue_ice",
      "slime_block",
      "honey_block"
   );

   private BoryaSmartBrain() {
   }

   public static void clearAll() {
      LAST_SWING_TICK.clear();
      BOAT_NO_REBOARD_UNTIL.clear();
      PENDING_BOAT_ID.clear();
      PENDING_BOAT_UNTIL.clear();
      PENDING_BOAT_AUTO.clear();
      SHARED_BOAT_ID.clear();
      SHARED_BOAT_PLAYER.clear();
      MANUAL_DECLINED_BOAT_ID.clear();
      EXPLICIT_STAY_MODE.clear();
      INTENTIONAL_BOARD.set(Boolean.FALSE);
      STUCK_STATES.clear();
      LAST_NO_BLOCKS_MSG.clear();
      DragonCrystalChainHelper.clearAll();
   }

   public static void forceVisibleSwing(BoryaEntity var0, class_3218 var1, boolean var2) {
      if (var0 != null && var1 != null && var0.method_5805()) {
         long var3 = var1.method_8510();
         long var5 = LAST_SWING_TICK.getOrDefault(var0.method_5667(), -100L);
         if (var2 || var3 - var5 >= 5L) {
            LAST_SWING_TICK.put(var0.method_5667(), var3);
            var0.field_6252 = false;
            var0.field_6279 = 0;
            var0.method_6104(class_1268.field_5808);
         }
      }
   }

   public static boolean isValidBuildingBlockStack(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         if (!(var0.method_7909() instanceof class_1747 var2)) {
            return false;
         } else {
            class_2248 var3 = var2.method_7711();
            String var4 = class_7923.field_41175.method_10221(var3).method_12832();
            if (!FORBIDDEN_BUILDING_PATHS.contains(var4)
               && !var4.contains("bed")
               && !var4.contains("door")
               && !var4.contains("trapdoor")
               && !var4.contains("shulker")
               && !var4.contains("sapling")
               && !var4.contains("flower")
               && !var4.contains("torch")
               && !var4.contains("ore")
               && !var4.contains("slab")
               && !var4.contains("stairs")
               && !var4.contains("fence")
               && !var4.contains("wall")
               && !var4.contains("sign")
               && !var4.contains("carpet")
               && !var4.contains("pressure_plate")
               && !var4.contains("button")
               && !var4.contains("glass")
               && !var4.contains("rail")
               && !var4.contains("leaves")) {
               class_2680 var5 = var3.method_9564();
               return !var5.method_26215() && var5.method_26227().method_15769();
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static int countRealBuildingBlocks(BoryaEntity var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;
      class_1799 var2 = var0.method_6047();
      if (isValidBuildingBlockStack(var2)) {
         var1 += var2.method_7947();
      }

      class_1263 var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.method_5439(); var4++) {
            class_1799 var5 = var3.method_5438(var4);
            if (isValidBuildingBlockStack(var5)) {
               var1 += var5.method_7947();
            }
         }
      }

      return var1;
   }

   public static class_2680 consumeRealBuildingBlock(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      class_1799 var1 = var0.method_6047();
      if (isValidBuildingBlockStack(var1)) {
         class_2680 var9 = ((class_1747)var1.method_7909()).method_7711().method_9564();
         var1.method_7934(1);
         return var9;
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         int var3 = -1;
         byte var4 = -1;

         for (int var5 = 0; var5 < var2.method_5439(); var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (isValidBuildingBlockStack(var6)) {
               String var7 = class_7923.field_41175.method_10221(((class_1747)var6.method_7909()).method_7711()).method_12832();
               byte var8 = 15;
               if (var7.equals("dirt")
                  || var7.equals("coarse_dirt")
                  || var7.equals("rooted_dirt")
                  || var7.equals("mud")
                  || var7.equals("moss_block")
                  || var7.equals("netherrack")) {
                  var8 = 120;
               } else if (var7.equals("cobblestone") || var7.equals("cobbled_deepslate") || var7.equals("end_stone")) {
                  var8 = 90;
               } else if (var7.equals("stone")
                  || var7.equals("deepslate")
                  || var7.equals("andesite")
                  || var7.equals("diorite")
                  || var7.equals("granite")
                  || var7.equals("tuff")
                  || var7.equals("basalt")) {
                  var8 = 75;
               } else if (var7.endsWith("_planks")) {
                  var8 = 35;
               } else if (var7.endsWith("_log") || var7.endsWith("_wood") || var7.endsWith("_stem")) {
                  var8 = 5;
               }

               if (var8 > var4) {
                  var4 = var8;
                  var3 = var5;
               }
            }
         }

         if (var3 >= 0) {
            class_1799 var10 = var2.method_5438(var3);
            class_2680 var11 = ((class_1747)var10.method_7909()).method_7711().method_9564();
            var10.method_7934(1);
            if (var10.method_7960()) {
               var2.method_5447(var3, class_1799.field_8037);
            }

            var2.method_5431();
            return var11;
         }
      }

      return null;
   }

   public static class_1799 pickBestScaffoldStack(BoryaEntity var0, boolean var1) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return class_1799.field_8037;
      }

      class_1799 var3 = class_1799.field_8037;
      int var4 = Integer.MIN_VALUE;

      for (int var5 = 0; var5 < var2.method_5439(); var5++) {
         class_1799 var6 = var2.method_5438(var5);
         if (var6 != null && !var6.method_7960()) {
            boolean var7 = var6.method_31573(class_3489.field_15539);
            if ((var7 ? var1 : Moves.canLayWith(var6)) && var6.method_7909() instanceof class_1747) {
               int var8 = scoreScaffoldBlock(var6, var7);
               if (var8 > var4) {
                  var4 = var8;
                  var3 = var6;
               }
            }
         }
      }

      return var3;
   }

   public static int scoreScaffoldBlock(class_1799 var0, boolean var1) {
      if (var1) {
         return 5;
      } else {
         class_2960 var2 = class_7923.field_41178.method_10221(var0.method_7909());
         String var3 = var2 != null ? var2.method_12832() : "";
         if (var3.equals("dirt")) {
            return 120;
         } else if (var3.equals("coarse_dirt")) {
            return 118;
         } else if (var3.equals("rooted_dirt")) {
            return 116;
         } else if (var3.equals("mud")) {
            return 114;
         } else if (var3.equals("moss_block")) {
            return 112;
         } else if (var3.equals("netherrack")) {
            return 110;
         } else if (var3.equals("soul_soil")) {
            return 106;
         } else if (var3.equals("clay")) {
            return 104;
         } else if (var3.equals("snow_block")) {
            return 102;
         } else if (var3.equals("grass_block") || var3.equals("podzol") || var3.equals("mycelium")) {
            return 100;
         } else if (var3.equals("cobblestone")) {
            return 80;
         } else if (var3.equals("cobbled_deepslate")) {
            return 78;
         } else if (var3.equals("tuff")) {
            return 76;
         } else if (var3.equals("andesite") || var3.equals("diorite") || var3.equals("granite")) {
            return 74;
         } else if (var3.equals("stone")) {
            return 70;
         } else if (var3.equals("deepslate") || var3.equals("basalt") || var3.equals("smooth_basalt")) {
            return 66;
         } else if (var3.equals("blackstone") || var3.equals("end_stone") || var3.equals("sandstone") || var3.equals("red_sandstone")) {
            return 62;
         } else if (var3.equals("terracotta") || var3.endsWith("_terracotta")) {
            return 58;
         } else if (var3.endsWith("_planks")) {
            return 30;
         } else {
            return !var3.endsWith("_ore")
                  && !var3.equals("ancient_debris")
                  && !var3.equals("diamond_block")
                  && !var3.equals("emerald_block")
                  && !var3.equals("gold_block")
                  && !var3.equals("iron_block")
                  && !var3.equals("netherite_block")
                  && !var3.equals("lapis_block")
                  && !var3.equals("redstone_block")
                  && !var3.equals("coal_block")
                  && !var3.equals("copper_block")
                  && !var3.equals("obsidian")
                  && !var3.equals("crying_obsidian")
                  && !var3.equals("amethyst_block")
                  && !var3.equals("bookshelf")
                  && !var3.equals("hay_block")
                  && !var3.equals("sponge")
               ? 45
               : 1;
         }
      }
   }

   public static void warnNoBlocks(BoryaEntity var0, class_3218 var1, String var2) {
      if (var0 != null && var1 != null) {
         long var3 = var1.method_8510();
         long var5 = LAST_NO_BLOCKS_MSG.getOrDefault(var0.method_5667(), 0L);
         if (var3 >= var5) {
            LAST_NO_BLOCKS_MSG.put(var0.method_5667(), var3 + 260L);
            AddonSpeech.speakExact(var0, var2, "вопрос", 6, null, null);
         }
      }
   }

   public static boolean hasRealPickaxe(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.method_6047().method_7909() instanceof class_1810) {
         return true;
      }

      class_1263 var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            if (var1.method_5438(var2).method_7909() instanceof class_1810) {
               return true;
            }
         }
      }

      return false;
   }

   public static void equipPickaxeFromBag(BoryaEntity var0) {
      CoreBugFixHooks.safeEquipPickaxeFromBag(var0);
   }

   public static void setExplicitStayMode(BoryaEntity var0, boolean var1) {
      if (var0 != null) {
         if (var1) {
            EXPLICIT_STAY_MODE.put(var0.method_5667(), Boolean.TRUE);
            if (Boolean.TRUE.equals(PENDING_BOAT_AUTO.get(var0.method_5667()))) {
               cancelPendingBoat(var0);
            }
         } else {
            EXPLICIT_STAY_MODE.remove(var0.method_5667());
         }
      }
   }

   public static boolean isExplicitStayMode(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0.switched("ходить за мной")) {
         EXPLICIT_STAY_MODE.remove(var0.method_5667());
         return false;
      } else {
         return Boolean.TRUE.equals(EXPLICIT_STAY_MODE.get(var0.method_5667()));
      }
   }

   public static boolean isInBoat(BoryaEntity var0) {
      return var0 != null && var0.method_5765() && var0.method_5854() instanceof class_1690;
   }

   public static boolean isRidingWithPlayer(BoryaEntity var0) {
      if (!isInBoat(var0)) {
         return false;
      }

      class_1297 var1 = var0.method_5854();
      if (var1 == null) {
         return false;
      }

      for (class_1297 var3 : var1.method_5685()) {
         if (var3 instanceof class_3222) {
            return true;
         }
      }

      return false;
   }

   public static boolean isBoatCooldownActive(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var1) {
         long var4 = BOAT_NO_REBOARD_UNTIL.getOrDefault(var0.method_5667(), 0L);
         return var1.method_8510() < var4;
      } else {
         return false;
      }
   }

   public static boolean hasPendingBoatBoard(BoryaEntity var0) {
      return var0 != null && PENDING_BOAT_ID.containsKey(var0.method_5667());
   }

   public static void cancelPendingBoat(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         PENDING_BOAT_ID.remove(var1);
         PENDING_BOAT_UNTIL.remove(var1);
         PENDING_BOAT_AUTO.remove(var1);
      }
   }

   public static boolean isIntentionalBoard() {
      return Boolean.TRUE.equals(INTENTIONAL_BOARD.get());
   }

   public static boolean toggleBoatCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (BoryaVehicleHelper.isRidingMinecart(var0)) {
         return BoryaVehicleHelper.requestDismountMinecart(var0, var1, var2);
      } else if (var0 == null || var1 == null) {
         return false;
      } else {
         return var0.method_5765() ? requestDismountBoat(var0, var1, var2) : requestBoardBoat(var0, var1, var2);
      }
   }

   public static boolean requestDismountBoat(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      return performDismountBoat(var0, var1, var2, false);
   }

   private static boolean performDismountBoat(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null && var1 != null) {
         UUID var4 = var0.method_5667();
         cancelPendingBoat(var0);
         SHARED_BOAT_ID.remove(var4);
         SHARED_BOAT_PLAYER.remove(var4);
         long var5 = var1.method_8510();
         BOAT_NO_REBOARD_UNTIL.put(var4, var5 + (var3 ? 120L : 200L));
         if (!var0.method_5765()) {
            if (!var3) {
               AddonSpeech.speakExact(var0, "Я и так уже на своих лапах, не в лодке!", "спокойно", 3, null, var2 != null ? var2.method_33571() : null);
            }

            return true;
         } else {
            class_1297 var7 = var0.method_5854();
            if (!var3 && var7 instanceof class_1690) {
               for (class_1297 var9 : var7.method_5685()) {
                  if (var9 instanceof class_3222) {
                     MANUAL_DECLINED_BOAT_ID.put(var4, var7.method_5667());
                     break;
                  }
               }
            }

            class_2338 var10 = var7 != null ? var7.method_24515() : var0.method_24515();
            var0.method_5848();
            var0.method_5942().method_6340();
            class_2338 var11 = findDryDismountSpot(var1, var10);
            if (var11 != null) {
               var0.method_5814(var11.method_10263() + 0.5, var11.method_10264(), var11.method_10260() + 0.5);
               var0.method_18800(0.0, 0.08, 0.0);
            } else if (var7 != null) {
               var0.method_5814(var7.method_23317() + 1.4, var7.method_23318() + 0.4, var7.method_23321() + 1.4);
            }

            var0.field_6037 = true;
            if (var2 != null) {
               PortalAndDimensionHelper.facePointSmoothly(var0, var2.method_33571());
            }

            if (!var3) {
               AddonSpeech.speakExact(var0, "Вылез из лодки! Разминаю лапки!", "радость", 9, null, var2 != null ? var2.method_33571() : null);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean requestBoardBoat(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null) {
         UUID var3 = var0.method_5667();
         EXPLICIT_STAY_MODE.remove(var3);
         MANUAL_DECLINED_BOAT_ID.remove(var3);
         if (isInBoat(var0)) {
            AddonSpeech.speakExact(var0, "Я уже сижу в лодке, поплыли!", "радость", 9, null, var2 != null ? var2.method_33571() : null);
            return true;
         }

         class_1690 var4 = findBestAvailableBoat(var1, var0, var2, 18.0);
         if (var4 == null) {
            AddonSpeech.speakExact(var0, "Рядом нет свободной лодки! Поставь лодку поближе!", "вопрос", 6, null, var2 != null ? var2.method_33571() : null);
            return true;
         }

         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BOAT_NO_REBOARD_UNTIL.remove(var3);
         if (var0.method_5858(var4) <= 10.24 && tryEnterBoatNow(var0, var4, var2, false)) {
            return true;
         }

         long var5 = var1.method_8510();
         PENDING_BOAT_ID.put(var3, var4.method_5667());
         PENDING_BOAT_UNTIL.put(var3, var5 + 240L);
         PENDING_BOAT_AUTO.remove(var3);
         var0.method_5942().method_6335(var4, 1.3);
         PortalAndDimensionHelper.facePointSmoothly(var0, var4.method_19538());
         AddonSpeech.speakExact(var0, "Бегу к лодке, сейчас залезу!", "радость", 9, null, var4.method_19538());
         return true;
      } else {
         return false;
      }
   }

   private static boolean tryEnterBoatNow(BoryaEntity var0, class_1690 var1, class_3222 var2, boolean var3) {
      if (var1 != null && var1.method_5805() && var1.method_5685().size() < 2) {
         cancelPendingBoat(var0);
         var0.method_5942().method_6340();
         INTENTIONAL_BOARD.set(Boolean.TRUE);

         boolean var4;
         try {
            var4 = var0.method_5873(var1, true);
         } finally {
            INTENTIONAL_BOARD.set(Boolean.FALSE);
         }

         if (var4) {
            class_3222 var5 = findPlayerInBoat(var1);
            if (var5 != null) {
               SHARED_BOAT_ID.put(var0.method_5667(), var1.method_5667());
               SHARED_BOAT_PLAYER.put(var0.method_5667(), var5.method_5667());
            }

            if (!var3) {
               AddonSpeech.speakExact(var0, "Запрыгнул в лодку! Поплыли!", "радость", 9, null, var2 != null ? var2.method_33571() : null);
            }
         }

         return var4;
      } else {
         return false;
      }
   }

   private static class_3222 findPlayerInBoat(class_1690 var0) {
      if (var0 == null) {
         return null;
      }

      for (class_1297 var2 : var0.method_5685()) {
         if (var2 instanceof class_3222 var3 && var3.method_5805() && !var3.method_7325()) {
            return var3;
         }
      }

      return null;
   }

   public static void tickBoatBoarding(BoryaEntity var0, class_3218 var1, long var2) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            UUID var4 = var0.method_5667();
            UUID var5 = MANUAL_DECLINED_BOAT_ID.get(var4);
            if (var5 != null
               && var2 % 10L == 0L
               && !(var1.method_14190(var5) instanceof class_1690 var7 && var7.method_5805() && findPlayerInBoat(var7) != null)) {
               MANUAL_DECLINED_BOAT_ID.remove(var4);
            }

            if (var0.method_5765() && var0.method_5854() instanceof class_1690 var17) {
               cancelPendingBoat(var0);
               class_3222 var21 = findPlayerInBoat(var17);
               if (var21 != null) {
                  SHARED_BOAT_ID.put(var4, var17.method_5667());
                  SHARED_BOAT_PLAYER.put(var4, var21.method_5667());
                  MANUAL_DECLINED_BOAT_ID.remove(var4);
               } else {
                  UUID var23 = SHARED_BOAT_ID.get(var4);
                  if (var23 != null && var23.equals(var17.method_5667())) {
                     UUID var24 = SHARED_BOAT_PLAYER.get(var4);
                     class_3222 var25 = var24 != null && var1.method_14190(var24) instanceof class_3222 var27 ? var27 : null;
                     performDismountBoat(var0, var1, var25, true);
                  }
               }
            } else {
               SHARED_BOAT_ID.remove(var4);
               SHARED_BOAT_PLAYER.remove(var4);
               UUID var16 = PENDING_BOAT_ID.get(var4);
               if (var16 != null) {
                  boolean var20 = Boolean.TRUE.equals(PENDING_BOAT_AUTO.get(var4));
                  long var22 = PENDING_BOAT_UNTIL.getOrDefault(var4, 0L);
                  if (var2 > var22) {
                     cancelPendingBoat(var0);
                     if (!var20) {
                        AddonSpeech.speakExact(var0, "Не смог добраться до лодки — подгони её чуть поближе!", "вопрос", 6, null, null);
                     }
                  } else if (!(var1.method_14190(var16) instanceof class_1690 var26 && var26.method_5805() && var26.method_5685().size() < 2)) {
                     cancelPendingBoat(var0);
                     if (!var20) {
                        AddonSpeech.speakExact(var0, "Лодка уже занята или пропала!", "вопрос", 6, null, null);
                     }
                  } else if (!var20 || findPlayerInBoat(var26) != null && !isExplicitStayMode(var0)) {
                     double var28 = var0.method_5858(var26);
                     if (var28 <= 10.24) {
                        tryEnterBoatNow(var0, var26, findPlayerInBoat(var26), var20);
                     } else {
                        if (var2 % 10L == 0L || var0.method_5942().method_6357()) {
                           var0.method_5942().method_6335(var26, 1.08);
                        }
                     }
                  } else {
                     cancelPendingBoat(var0);
                     var0.method_5942().method_6340();
                  }
               } else if (var2 % 8L == 0L && !var0.method_5765() && !isBoatCooldownActive(var0) && !isExplicitStayMode(var0)) {
                  if (!ElytraFlightHelper.isFlying(var0)
                     && !PortalAndDimensionHelper.isGuidingToPortal(var0)
                     && !PortalAndDimensionHelper.isEnteringPortal(var0)
                     && !PiglinBarterHelper.isBarteringActive(var0)
                     && !DragonFightHelper.isControllingBorya(var0)
                     && var0.method_5968() == null) {
                     class_3222 var19 = null;
                     class_1690 var8 = null;
                     double var9 = 196.0;

                     for (class_3222 var12 : var1.method_18456()) {
                        if (var12.method_5805()
                           && !var12.method_7325()
                           && var12.method_5765()
                           && var12.method_5854() instanceof class_1690 var13
                           && var13.method_5805()
                           && var13.method_5685().size() < 2
                           && (var5 == null || !var5.equals(var13.method_5667()))) {
                           double var30 = var0.method_5858(var13);
                           if (var30 <= var9) {
                              var9 = var30;
                              var19 = var12;
                              var8 = var13;
                           }
                        }
                     }

                     if (var8 != null) {
                        if (var9 <= 10.24) {
                           tryEnterBoatNow(var0, var8, var19, true);
                        } else {
                           PENDING_BOAT_ID.put(var4, var8.method_5667());
                           PENDING_BOAT_UNTIL.put(var4, var2 + 220L);
                           PENDING_BOAT_AUTO.put(var4, Boolean.TRUE);
                           var0.method_5942().method_6335(var8, 1.08);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static class_1690 findBestAvailableBoat(class_3218 var0, BoryaEntity var1, class_3222 var2, double var3) {
      if (var2 != null
         && var2.method_5765()
         && var2.method_5854() instanceof class_1690 var5
         && var5.method_5805()
         && var5.method_5685().size() < 2
         && var1.method_5858(var5) <= var3 * var3) {
         return var5;
      }

      List var13 = var0.method_8390(class_1690.class, var1.method_5829().method_1014(var3), var0x -> var0x.method_5805() && var0x.method_5685().size() < 2);
      class_1690 var14 = null;
      double var7 = Double.MAX_VALUE;

      for (class_1690 var10 : var13) {
         double var11 = var1.method_5858(var10);
         if (var11 < var7) {
            var7 = var11;
            var14 = var10;
         }
      }

      return var14;
   }

   private static class_2338 findDryDismountSpot(class_3218 var0, class_2338 var1) {
      for (int var2 = 1; var2 <= 3; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.max(Math.abs(var3), Math.abs(var4)) == var2) {
                  for (int var5 = 1; var5 >= -1; var5--) {
                     class_2338 var6 = var1.method_10069(var3, var5, var4);
                     class_2680 var7 = var0.method_8320(var6.method_10074());
                     class_2680 var8 = var0.method_8320(var6);
                     class_2680 var9 = var0.method_8320(var6.method_10084());
                     if (!var7.method_26220(var0, var6.method_10074()).method_1110()
                        && var8.method_26220(var0, var6).method_1110()
                        && var9.method_26220(var0, var6.method_10084()).method_1110()
                        && var8.method_26227().method_15769()
                        && var9.method_26227().method_15769()) {
                        return var6;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void tickStuckRecovery(BoryaEntity var0, class_3218 var1, long var2) {
      if (!CoreBugFixHooks.shouldSkipStuckRecovery(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            if (!ElytraFlightHelper.isFlying(var0) && !DragonFightHelper.isControllingBorya(var0) && !isRidingWithPlayer(var0)) {
               class_243 var4 = resolveGoalTarget(var0, var1);
               boolean var5 = var4 != null && var4.method_1025(var0.method_19538()) > 12.96;
               boolean var6 = !var0.method_5942().method_6357();
               String var7 = var0.tasks() != null && var0.tasks().current() != null ? BoryaOrderController.simpleTaskName(var0.tasks().current()) : "";
               boolean var8 = "Wood".equals(var7)
                  || "Добывает".equals(var7)
                  || "TargetedMineTask".equals(var7)
                  || "FishTasks$OrderTask".equals(var7)
                  || "FishTasks$CoopFishTask".equals(var7)
                  || "CraftTasks$AutoTask".equals(var7)
                  || "ChestSortTask".equals(var7)
                  || "Роща".equals(var7)
                  || "СажаетРощу".equals(var7)
                  || "СвояШахта".equals(var7)
                  || "Печка".equals(var7)
                  || "ДелаетВещи".equals(var7);
               boolean var9 = var0.tasks() != null && !BoryaOrderController.isIdleOrPassiveTask(var0.tasks().current());
               boolean var10 = var6
                  || var5
                  || PortalAndDimensionHelper.isGuidingToPortal(var0)
                  || PortalAndDimensionHelper.isEnteringPortal(var0)
                  || PiglinBarterHelper.isBarteringActive(var0)
                  || hasPendingBoatBoard(var0);
               if (var10 && var2 % 6L == 0L) {
                  tryOpenNearbyDoorOrGate(var0, var1);
               }

               BoryaSmartBrain.StuckState var11 = STUCK_STATES.computeIfAbsent(var0.method_5667(), var3 -> {
                  BoryaSmartBrain.StuckState var4x = new BoryaSmartBrain.StuckState();
                  var4x.lastX = var0.method_23317();
                  var4x.lastY = var0.method_23318();
                  var4x.lastZ = var0.method_23321();
                  var4x.lastProgressTick = var2;
                  return var4x;
               });
               boolean var12 = var0.field_6252
                  || CoopHuntHelper.isCalmlyPausingOrInMelee(var0, var1)
                  || BoryaPingHelper.isInCloseCombat(var0, var1)
                  || var8 && !var6
                  || "Wood".equals(var7) && !var5
                  || "Добывает".equals(var7) && !var5;
               if (var10 && !var12 && var0.method_5968() == null) {
                  double var13 = (var0.method_23317() - var11.lastX) * (var0.method_23317() - var11.lastX)
                     + (var0.method_23321() - var11.lastZ) * (var0.method_23321() - var11.lastZ)
                     + (var0.method_23318() - var11.lastY) * (var0.method_23318() - var11.lastY);
                  if (var13 >= 0.45) {
                     var11.lastX = var0.method_23317();
                     var11.lastY = var0.method_23318();
                     var11.lastZ = var0.method_23321();
                     var11.lastProgressTick = var2;
                     var11.recoveryStage = 0;
                  } else {
                     long var15 = var2 - var11.lastProgressTick;
                     long var17 = var8 ? 60L : 36L;
                     if (var15 >= var17 && var2 >= var11.nextActionTick) {
                        if (isInBoat(var0) && !hasPendingBoatBoard(var0)) {
                           performDismountBoat(var0, var1, null, true);
                           var11.lastProgressTick = var2;
                           var11.recoveryStage = 0;
                        } else {
                           var11.recoveryStage++;
                           var11.nextActionTick = var2 + 26L;
                           double var19;
                           double var21;
                           if (var4 != null) {
                              double var23 = var4.field_1352 - var0.method_23317();
                              double var25 = var4.field_1350 - var0.method_23321();
                              double var27 = Math.sqrt(var23 * var23 + var25 * var25);
                              if (var27 > 0.1) {
                                 var19 = var23 / var27;
                                 var21 = var25 / var27;
                              } else {
                                 double var29 = Math.toRadians(var0.method_36454());
                                 var19 = -Math.sin(var29);
                                 var21 = Math.cos(var29);
                              }
                           } else {
                              double var31 = Math.toRadians(var0.method_36454());
                              var19 = -Math.sin(var31);
                              var21 = Math.cos(var31);
                           }

                           double var32 = -var21 * var11.sideDir;
                           double var33 = var19 * var11.sideDir;
                           if (tryOpenNearbyDoorOrGate(var0, var1)) {
                              var11.lastProgressTick = var2;
                           } else if (var11.recoveryStage == 1) {
                              if (var0.method_5799()) {
                                 var0.method_18800(var19 * 0.24, 0.22, var21 * 0.24);
                                 var0.field_6037 = true;
                              } else if (var0.method_24828()) {
                                 var0.method_18800(var32 * 0.28 + var19 * 0.16, 0.42, var33 * 0.28 + var21 * 0.16);
                                 var0.field_6037 = true;
                              }

                              if (var4 != null) {
                                 var0.method_5942().method_6337(var4.field_1352, var4.field_1351, var4.field_1350, 1.08);
                              } else {
                                 var0.method_5942()
                                    .method_6337(
                                       var0.method_23317() + var32 * 2.5 + var19 * 1.5,
                                       var0.method_23318(),
                                       var0.method_23321() + var33 * 2.5 + var21 * 1.5,
                                       1.08
                                    );
                              }
                           } else if (var11.recoveryStage == 2) {
                              if (isTrappedInSmallPit(var1, var0.method_24515())) {
                                 class_2680 var37 = consumeRealBuildingBlock(var0);
                                 if (var37 != null) {
                                    class_2338 var28 = var0.method_24515();
                                    if (var1.method_8320(var28.method_10084().method_10084())
                                       .method_26220(var1, var28.method_10084().method_10084())
                                       .method_1110()) {
                                       var0.method_5814(var28.method_10263() + 0.5, var28.method_10264() + 1.05, var28.method_10260() + 0.5);
                                       var0.method_18800(0.0, 0.22, 0.0);
                                       var1.method_8652(var28, var37, 3);
                                       forceVisibleSwing(var0, var1, true);
                                       class_2498 var40 = var37.method_26231();
                                       var1.method_8396(null, var28, var40.method_10598(), class_3419.field_15245, 0.75F, 1.0F);
                                       var11.lastProgressTick = var2;
                                       return;
                                    }

                                    AddonBoryaState.stowOrDrop(var0, new class_1799(var37.method_26204(), 1));
                                 }
                              }

                              if (tryDigSoftObstacleAhead(var0, var1, var19, var21)) {
                                 var11.lastProgressTick = var2;
                              } else {
                                 var11.sideDir = -var11.sideDir;
                                 if (var0.method_24828()) {
                                    var0.method_18800(-var32 * 0.34, 0.42, -var33 * 0.34);
                                    var0.field_6037 = true;
                                 }
                              }
                           } else if (var11.recoveryStage == 3) {
                              var11.sideDir = -var11.sideDir;
                              double var36 = var0.method_23317() + -var21 * var11.sideDir * 4.2 + var19 * 1.2;
                              double var39 = var0.method_23321() + var19 * var11.sideDir * 4.2 + var21 * 1.2;
                              var0.method_5942().method_6337(var36, var0.method_23318(), var39, 1.28);
                              if (var0.method_24828()) {
                                 var0.method_18800(-var21 * var11.sideDir * 0.3, 0.42, var19 * var11.sideDir * 0.3);
                                 var0.field_6037 = true;
                              }
                           } else if (var11.recoveryStage == 4 && var4 != null) {
                              double var35 = var4.field_1352 + -var21 * var11.sideDir * 2.4;
                              double var38 = var4.field_1350 + var19 * var11.sideDir * 2.4;
                              var0.method_5942().method_6337(var35, var4.field_1351, var38, 1.08);
                              if (var0.method_24828()) {
                                 var0.method_18800(0.0, 0.42, 0.0);
                                 var0.field_6037 = true;
                              }
                           } else {
                              var0.method_5942().method_6340();
                              String var34 = diagnosePhysicalBlocker(var0, var1, var19, var21);
                              if (hasPendingBoatBoard(var0)) {
                                 cancelPendingBoat(var0);
                              }

                              if (GhastAndCommandFixes.isWalkingToComeHereSpot(var0)) {
                                 GhastAndCommandFixes.clearComeHereSpot(var0);
                              }

                              if (BoryaPingHelper.hasActivePingOrder(var0)) {
                                 BoryaPingHelper.cancelPingOrder(var0);
                              }

                              if (BoryaSmeltHelper.isSmeltingActive(var0)) {
                                 BoryaSmeltHelper.cancelSmelt(var0);
                              }

                              if (BoryaSmeltHelper.isDeliveringFood(var0)) {
                                 BoryaSmeltHelper.cancelFoodDelivery(var0);
                              }

                              if (BoryaXpShareHelper.isDeliveringXp(var0)) {
                                 BoryaXpShareHelper.cancelXpDelivery(var0);
                              }

                              if (CoopHuntHelper.isCoopHunting(var0)) {
                                 CoopHuntHelper.cancelHunt(var0);
                              }

                              if (PortalAndDimensionHelper.isGuidingToPortal(var0) || PortalAndDimensionHelper.isEnteringPortal(var0)) {
                                 PortalAndDimensionHelper.cancelActiveOrders(var0);
                              }

                              if (AddonBoryaState.hasAnyOrder(var0)) {
                                 AddonBoryaState.stopOrder(var0);
                              }

                              if (var9 && var0.tasks() != null) {
                                 var0.tasks().прервать(var0, "физически не пройти");
                              }

                              if (var2 >= var11.nextWarnTick) {
                                 var11.nextWarnTick = var2 + 500L;
                                 AddonSpeech.speakExact(var0, var34, "вопрос", 8, null, null);
                              }

                              var11.lastProgressTick = var2;
                              var11.recoveryStage = 0;
                           }
                        }
                     }
                  }
               } else {
                  var11.lastX = var0.method_23317();
                  var11.lastY = var0.method_23318();
                  var11.lastZ = var0.method_23321();
                  var11.lastProgressTick = var2;
                  var11.recoveryStage = 0;
               }
            }
         }
      }
   }

   private static class_243 resolveGoalTarget(BoryaEntity var0, class_3218 var1) {
      class_243 var2 = BoryaSmeltHelper.getFoodDeliveryTarget(var0, var1);
      if (var2 != null) {
         return var2;
      }

      class_243 var3 = BoryaXpShareHelper.getXpDeliveryTarget(var0, var1);
      if (var3 != null) {
         return var3;
      }

      class_243 var4 = BoryaPingHelper.getActivePingTargetVec(var0, var1);
      if (var4 != null) {
         return var4;
      }

      class_243 var5 = CoopHuntHelper.getActiveHuntTargetVec(var0, var1);
      if (var5 != null) {
         return var5;
      }

      class_243 var6 = BoryaSmeltHelper.getActiveSmeltTarget(var0);
      if (var6 != null) {
         return var6;
      }

      class_243 var7 = GhastAndCommandFixes.getComeHereSpotTarget(var0);
      if (var7 != null) {
         return var7;
      }

      if (var0.switched("ходить за мной")) {
         class_3222 var8 = null;
         double var9 = 2304.0;

         for (class_3222 var12 : var1.method_18456()) {
            if (var12.method_5805() && !var12.method_7325()) {
               double var13 = var0.method_5858(var12);
               if (var13 > 30.25 && var13 <= var9) {
                  var9 = var13;
                  var8 = var12;
               }
            }
         }

         if (var8 != null) {
            return var8.method_19538();
         }
      }

      return null;
   }

   public static void tickBuddyProximity(BoryaEntity var0, class_3218 var1, long var2) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            if (var2 % 10L == 0L) {
               if (!isExplicitStayMode(var0)
                  && !var0.switched("ходить за мной")
                  && !var0.вПутиДомой()
                  && !var0.method_5765()
                  && var0.method_5968() == null
                  && !ElytraFlightHelper.isFlying(var0)
                  && !BoryaOrderController.hasActivePlayerOrder(var0)) {
                  if (var0.tasks() == null || var0.tasks().current() == null || BoryaOrderController.isIdleOrPassiveTask(var0.tasks().current())) {
                     AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
                     if (var4.craftAskUntilTick <= var2 || var4.craftAskReply != null) {
                        class_3222 var5 = null;
                        double var6 = 4096.0;

                        for (class_3222 var9 : var1.method_18456()) {
                           if (var9 != null && var9.method_5805() && !var9.method_7325()) {
                              double var10 = var0.method_5858(var9);
                              if (var10 < var6) {
                                 var6 = var10;
                                 var5 = var9;
                              }
                           }
                        }

                        if (var5 != null) {
                           if (!(var6 <= 30.25)) {
                              if (var6 > 110.25) {
                                 double var12 = var6 > 400.0 ? 1.12 : 1.04;
                                 var0.method_5942().method_6335(var5, var12);
                                 PortalAndDimensionHelper.facePointSmoothly(var0, var5.method_33571());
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

   private static boolean tryOpenNearbyDoorOrGate(BoryaEntity var0, class_3218 var1) {
      return CoreBugFixHooks.safeTryOpenNearbyDoorOrGate(var0, var1);
   }

   private static String diagnosePhysicalBlocker(BoryaEntity var0, class_3218 var1, double var2, double var4) {
      class_2338 var6 = var0.method_24515();
      if (isTrappedInSmallPit(var1, var6) && countRealBuildingBlocks(var0) == 0) {
         return "Застрял в яме, а блоков в мешке нет, чтобы подстроиться! Кинь пару любых блоков или вытащи меня!";
      }

      class_2338 var7 = new class_2338(
         class_3532.method_15357(var0.method_23317() + var2 * 1.35),
         class_3532.method_15357(var0.method_23318()),
         class_3532.method_15357(var0.method_23321() + var4 * 1.35)
      );

      for (int var8 = 0; var8 >= -2; var8--) {
         class_2680 var9 = var1.method_8320(var7.method_10069(0, var8, 0));
         if (var9.method_26204() == class_2246.field_10164) {
            return "Впереди лава — я не могу безопасно пройти! Покажи обход или перекрой её!";
         }
      }

      class_2680 var13 = var1.method_8320(var7);
      class_2680 var14 = var1.method_8320(var7.method_10084());
      class_2248 var10 = !var13.method_26215() ? var13.method_26204() : var14.method_26204();
      String var11 = class_7923.field_41175.method_10221(var10).method_12832();
      if (var10 instanceof class_2323 var12 && !var12.method_51169().comp_1471()) {
         return "Впереди железная дверь, я её руками не открою! Открой проход или позови с другой стороны!";
      } else if (!var11.contains("planks")
         && !var11.contains("fence")
         && !var11.contains("wall")
         && !var11.contains("glass")
         && !var11.contains("brick")
         && !var11.contains("concrete")
         && !var11.contains("terracotta")
         && !var11.contains("chest")
         && !var11.contains("door")) {
         return (var11.contains("stone") || var11.contains("deepslate") || var11.contains("obsidian")) && !hasRealPickaxe(var0)
            ? "Впереди глухая каменная стена, а кирки у меня нет и обход не находится! Кинь кирку или покажи другой проход!"
            : "Перепробовал все обходы, но физически не могу добраться до цели! Покажи другой путь или помоги!";
      } else {
         return "Упёрся в стену или забор — ломать постройки не буду, а обхода не нашёл! Открой проход или покажи другой путь!";
      }
   }

   private static boolean isTrappedInSmallPit(class_3218 var0, class_2338 var1) {
      return CoreBugFixHooks.isTrappedInSmallPitSafe(var0, var1);
   }

   private static boolean tryDigSoftObstacleAhead(BoryaEntity var0, class_3218 var1, double var2, double var4) {
      class_2338 var6 = new class_2338(
         class_3532.method_15357(var0.method_23317() + var2 * 1.15),
         class_3532.method_15357(var0.method_23318()),
         class_3532.method_15357(var0.method_23321() + var4 * 1.15)
      );
      class_2338[] var7 = new class_2338[]{var6.method_10084(), var6};
      boolean var8 = false;

      for (class_2338 var12 : var7) {
         class_2680 var13 = var1.method_8320(var12);
         if (!var13.method_26215() && !var13.method_26220(var1, var12).method_1110()) {
            String var14 = class_7923.field_41175.method_10221(var13.method_26204()).method_12832();
            if (SOFT_NATURAL_DIG_PATHS.contains(var14)) {
               PortalAndDimensionHelper.facePointSmoothly(var0, class_243.method_24953(var12));
               forceVisibleSwing(var0, var1, true);
               var1.method_14199(
                  new class_2388(class_2398.field_11217, var13),
                  var12.method_10263() + 0.5,
                  var12.method_10264() + 0.5,
                  var12.method_10260() + 0.5,
                  6,
                  0.25,
                  0.25,
                  0.25,
                  0.05
               );
               var1.method_8651(var12, true, var0);
               var8 = true;
            }
         }
      }

      return var8;
   }

   private static final class StuckState {
      double lastX;
      double lastY;
      double lastZ;
      long lastProgressTick;
      int recoveryStage;
      int sideDir = 1;
      long nextActionTick;
      long nextWarnTick;
   }
}
