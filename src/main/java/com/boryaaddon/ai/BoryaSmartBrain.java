package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.move.Moves;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.core.registries.BuiltInRegistries;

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

   public static void forceVisibleSwing(BoryaEntity var0, ServerLevel var1, boolean var2) {
      if (var0 != null && var1 != null && var0.isAlive()) {
         long var3 = var1.getGameTime();
         long var5 = LAST_SWING_TICK.getOrDefault(var0.getUUID(), -100L);
         if (var2 || var3 - var5 >= 5L) {
            LAST_SWING_TICK.put(var0.getUUID(), var3);
            var0.swinging = false;
            var0.swingTime = 0;
            var0.swing(InteractionHand.MAIN_HAND);
         }
      }
   }

   public static boolean isValidBuildingBlockStack(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         if (!(var0.getItem() instanceof BlockItem var2)) {
            return false;
         } else {
            Block var3 = var2.getBlock();
            String var4 = BuiltInRegistries.BLOCK.getKey(var3).getPath();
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
               BlockState var5 = var3.defaultBlockState();
               return !var5.isAir() && var5.getFluidState().isEmpty();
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
      ItemStack var2 = var0.getMainHandItem();
      if (isValidBuildingBlockStack(var2)) {
         var1 += var2.getCount();
      }

      Container var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
            ItemStack var5 = var3.getItem(var4);
            if (isValidBuildingBlockStack(var5)) {
               var1 += var5.getCount();
            }
         }
      }

      return var1;
   }

   public static BlockState consumeRealBuildingBlock(BoryaEntity var0) {
      if (var0 == null) {
         return null;
      }

      ItemStack var1 = var0.getMainHandItem();
      if (isValidBuildingBlockStack(var1)) {
         BlockState var9 = ((BlockItem)var1.getItem()).getBlock().defaultBlockState();
         var1.shrink(1);
         return var9;
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         int var3 = -1;
         byte var4 = -1;

         for (int var5 = 0; var5 < var2.getContainerSize(); var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (isValidBuildingBlockStack(var6)) {
               String var7 = BuiltInRegistries.BLOCK.getKey(((BlockItem)var6.getItem()).getBlock()).getPath();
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
            ItemStack var10 = var2.getItem(var3);
            BlockState var11 = ((BlockItem)var10.getItem()).getBlock().defaultBlockState();
            var10.shrink(1);
            if (var10.isEmpty()) {
               var2.setItem(var3, ItemStack.EMPTY);
            }

            var2.setChanged();
            return var11;
         }
      }

      return null;
   }

   public static ItemStack pickBestScaffoldStack(BoryaEntity var0, boolean var1) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return ItemStack.EMPTY;
      }

      ItemStack var3 = ItemStack.EMPTY;
      int var4 = Integer.MIN_VALUE;

      for (int var5 = 0; var5 < var2.getContainerSize(); var5++) {
         ItemStack var6 = var2.getItem(var5);
         if (var6 != null && !var6.isEmpty()) {
            boolean var7 = var6.is(ItemTags.LOGS);
            if ((var7 ? var1 : Moves.canLayWith(var6)) && var6.getItem() instanceof BlockItem) {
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

   public static int scoreScaffoldBlock(ItemStack var0, boolean var1) {
      if (var1) {
         return 5;
      } else {
         Identifier var2 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         String var3 = var2 != null ? var2.getPath() : "";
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

   public static void warnNoBlocks(BoryaEntity var0, ServerLevel var1, String var2) {
      if (var0 != null && var1 != null) {
         long var3 = var1.getGameTime();
         long var5 = LAST_NO_BLOCKS_MSG.getOrDefault(var0.getUUID(), 0L);
         if (var3 >= var5) {
            LAST_NO_BLOCKS_MSG.put(var0.getUUID(), var3 + 260L);
            AddonSpeech.speakExact(var0, var2, "вопрос", 6, null, null);
         }
      }
   }

   public static boolean hasRealPickaxe(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.getMainHandItem().getItem() instanceof PickaxeItem) {
         return true;
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            if (var1.getItem(var2).getItem() instanceof PickaxeItem) {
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
            EXPLICIT_STAY_MODE.put(var0.getUUID(), Boolean.TRUE);
            if (Boolean.TRUE.equals(PENDING_BOAT_AUTO.get(var0.getUUID()))) {
               cancelPendingBoat(var0);
            }
         } else {
            EXPLICIT_STAY_MODE.remove(var0.getUUID());
         }
      }
   }

   public static boolean isExplicitStayMode(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else if (var0.switched("ходить за мной")) {
         EXPLICIT_STAY_MODE.remove(var0.getUUID());
         return false;
      } else {
         return Boolean.TRUE.equals(EXPLICIT_STAY_MODE.get(var0.getUUID()));
      }
   }

   public static boolean isInBoat(BoryaEntity var0) {
      return var0 != null && var0.isPassenger() && var0.getVehicle() instanceof Boat;
   }

   public static boolean isRidingWithPlayer(BoryaEntity var0) {
      if (!isInBoat(var0)) {
         return false;
      }

      Entity var1 = var0.getVehicle();
      if (var1 == null) {
         return false;
      }

      for (Entity var3 : var1.getPassengers()) {
         if (var3 instanceof ServerPlayer) {
            return true;
         }
      }

      return false;
   }

   public static boolean isBoatCooldownActive(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         long var4 = BOAT_NO_REBOARD_UNTIL.getOrDefault(var0.getUUID(), 0L);
         return var1.getGameTime() < var4;
      } else {
         return false;
      }
   }

   public static boolean hasPendingBoatBoard(BoryaEntity var0) {
      return var0 != null && PENDING_BOAT_ID.containsKey(var0.getUUID());
   }

   public static void cancelPendingBoat(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         PENDING_BOAT_ID.remove(var1);
         PENDING_BOAT_UNTIL.remove(var1);
         PENDING_BOAT_AUTO.remove(var1);
      }
   }

   public static boolean isIntentionalBoard() {
      return Boolean.TRUE.equals(INTENTIONAL_BOARD.get());
   }

   public static boolean toggleBoatCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (BoryaVehicleHelper.isRidingMinecart(var0)) {
         return BoryaVehicleHelper.requestDismountMinecart(var0, var1, var2);
      } else if (var0 == null || var1 == null) {
         return false;
      } else {
         return var0.isPassenger() ? requestDismountBoat(var0, var1, var2) : requestBoardBoat(var0, var1, var2);
      }
   }

   public static boolean requestDismountBoat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      return performDismountBoat(var0, var1, var2, false);
   }

   private static boolean performDismountBoat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null) {
         UUID var4 = var0.getUUID();
         cancelPendingBoat(var0);
         SHARED_BOAT_ID.remove(var4);
         SHARED_BOAT_PLAYER.remove(var4);
         long var5 = var1.getGameTime();
         BOAT_NO_REBOARD_UNTIL.put(var4, var5 + (var3 ? 120L : 200L));
         if (!var0.isPassenger()) {
            if (!var3) {
               AddonSpeech.speakExact(var0, "Я и так уже на своих лапах, не в лодке!", "спокойно", 3, null, var2 != null ? var2.getEyePosition() : null);
            }

            return true;
         } else {
            Entity var7 = var0.getVehicle();
            if (!var3 && var7 instanceof Boat) {
               for (Entity var9 : var7.getPassengers()) {
                  if (var9 instanceof ServerPlayer) {
                     MANUAL_DECLINED_BOAT_ID.put(var4, var7.getUUID());
                     break;
                  }
               }
            }

            BlockPos var10 = var7 != null ? var7.blockPosition() : var0.blockPosition();
            var0.stopRiding();
            var0.getNavigation().stop();
            BlockPos var11 = findDryDismountSpot(var1, var10);
            if (var11 != null) {
               var0.setPos(var11.getX() + 0.5, var11.getY(), var11.getZ() + 0.5);
               var0.setDeltaMovement(0.0, 0.08, 0.0);
            } else if (var7 != null) {
               var0.setPos(var7.getX() + 1.4, var7.getY() + 0.4, var7.getZ() + 1.4);
            }

            var0.hurtMarked = true;
            if (var2 != null) {
               PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
            }

            if (!var3) {
               AddonSpeech.speakExact(var0, "Вылез из лодки! Разминаю лапки!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean requestBoardBoat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      if (var0 != null && var1 != null) {
         UUID var3 = var0.getUUID();
         EXPLICIT_STAY_MODE.remove(var3);
         MANUAL_DECLINED_BOAT_ID.remove(var3);
         if (isInBoat(var0)) {
            AddonSpeech.speakExact(var0, "Я уже сижу в лодке, поплыли!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
            return true;
         }

         Boat var4 = findBestAvailableBoat(var1, var0, var2, 18.0);
         if (var4 == null) {
            AddonSpeech.speakExact(var0, "Рядом нет свободной лодки! Поставь лодку поближе!", "вопрос", 6, null, var2 != null ? var2.getEyePosition() : null);
            return true;
         }

         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         BOAT_NO_REBOARD_UNTIL.remove(var3);
         if (var0.distanceToSqr(var4) <= 10.24 && tryEnterBoatNow(var0, var4, var2, false)) {
            return true;
         }

         long var5 = var1.getGameTime();
         PENDING_BOAT_ID.put(var3, var4.getUUID());
         PENDING_BOAT_UNTIL.put(var3, var5 + 240L);
         PENDING_BOAT_AUTO.remove(var3);
         var0.getNavigation().moveTo(var4, 1.3);
         PortalAndDimensionHelper.facePointSmoothly(var0, var4.position());
         AddonSpeech.speakExact(var0, "Бегу к лодке, сейчас залезу!", "радость", 9, null, var4.position());
         return true;
      } else {
         return false;
      }
   }

   private static boolean tryEnterBoatNow(BoryaEntity var0, Boat var1, ServerPlayer var2, boolean var3) {
      if (var1 != null && var1.isAlive() && var1.getPassengers().size() < 2) {
         cancelPendingBoat(var0);
         var0.getNavigation().stop();
         INTENTIONAL_BOARD.set(Boolean.TRUE);

         boolean var4;
         try {
            var4 = var0.startRiding(var1, true);
         } finally {
            INTENTIONAL_BOARD.set(Boolean.FALSE);
         }

         if (var4) {
            ServerPlayer var5 = findPlayerInBoat(var1);
            if (var5 != null) {
               SHARED_BOAT_ID.put(var0.getUUID(), var1.getUUID());
               SHARED_BOAT_PLAYER.put(var0.getUUID(), var5.getUUID());
            }

            if (!var3) {
               AddonSpeech.speakExact(var0, "Запрыгнул в лодку! Поплыли!", "радость", 9, null, var2 != null ? var2.getEyePosition() : null);
            }
         }

         return var4;
      } else {
         return false;
      }
   }

   private static ServerPlayer findPlayerInBoat(Boat var0) {
      if (var0 == null) {
         return null;
      }

      for (Entity var2 : var0.getPassengers()) {
         if (var2 instanceof ServerPlayer var3 && var3.isAlive() && !var3.isSpectator()) {
            return var3;
         }
      }

      return null;
   }

   public static void tickBoatBoarding(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            UUID var4 = var0.getUUID();
            UUID var5 = MANUAL_DECLINED_BOAT_ID.get(var4);
            if (var5 != null
               && var2 % 10L == 0L
               && !(var1.getEntity(var5) instanceof Boat var7 && var7.isAlive() && findPlayerInBoat(var7) != null)) {
               MANUAL_DECLINED_BOAT_ID.remove(var4);
            }

            if (var0.isPassenger() && var0.getVehicle() instanceof Boat var17) {
               cancelPendingBoat(var0);
               ServerPlayer var21 = findPlayerInBoat(var17);
               if (var21 != null) {
                  SHARED_BOAT_ID.put(var4, var17.getUUID());
                  SHARED_BOAT_PLAYER.put(var4, var21.getUUID());
                  MANUAL_DECLINED_BOAT_ID.remove(var4);
               } else {
                  UUID var23 = SHARED_BOAT_ID.get(var4);
                  if (var23 != null && var23.equals(var17.getUUID())) {
                     UUID var24 = SHARED_BOAT_PLAYER.get(var4);
                     ServerPlayer var25 = var24 != null && var1.getEntity(var24) instanceof ServerPlayer var27 ? var27 : null;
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
                  } else if (!(var1.getEntity(var16) instanceof Boat var26 && var26.isAlive() && var26.getPassengers().size() < 2)) {
                     cancelPendingBoat(var0);
                     if (!var20) {
                        AddonSpeech.speakExact(var0, "Лодка уже занята или пропала!", "вопрос", 6, null, null);
                     }
                  } else if (!var20 || findPlayerInBoat(var26) != null && !isExplicitStayMode(var0)) {
                     double var28 = var0.distanceToSqr(var26);
                     if (var28 <= 10.24) {
                        tryEnterBoatNow(var0, var26, findPlayerInBoat(var26), var20);
                     } else {
                        if (var2 % 10L == 0L || var0.getNavigation().isDone()) {
                           var0.getNavigation().moveTo(var26, 1.08);
                        }
                     }
                  } else {
                     cancelPendingBoat(var0);
                     var0.getNavigation().stop();
                  }
               } else if (var2 % 8L == 0L && !var0.isPassenger() && !isBoatCooldownActive(var0) && !isExplicitStayMode(var0)) {
                  if (!ElytraFlightHelper.isFlying(var0)
                     && !PortalAndDimensionHelper.isGuidingToPortal(var0)
                     && !PortalAndDimensionHelper.isEnteringPortal(var0)
                     && !PiglinBarterHelper.isBarteringActive(var0)
                     && !DragonFightHelper.isControllingBorya(var0)
                     && var0.getTarget() == null) {
                     ServerPlayer var19 = null;
                     Boat var8 = null;
                     double var9 = 196.0;

                     for (ServerPlayer var12 : var1.players()) {
                        if (var12.isAlive()
                           && !var12.isSpectator()
                           && var12.isPassenger()
                           && var12.getVehicle() instanceof Boat var13
                           && var13.isAlive()
                           && var13.getPassengers().size() < 2
                           && (var5 == null || !var5.equals(var13.getUUID()))) {
                           double var30 = var0.distanceToSqr(var13);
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
                           PENDING_BOAT_ID.put(var4, var8.getUUID());
                           PENDING_BOAT_UNTIL.put(var4, var2 + 220L);
                           PENDING_BOAT_AUTO.put(var4, Boolean.TRUE);
                           var0.getNavigation().moveTo(var8, 1.08);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static Boat findBestAvailableBoat(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, double var3) {
      if (var2 != null
         && var2.isPassenger()
         && var2.getVehicle() instanceof Boat var5
         && var5.isAlive()
         && var5.getPassengers().size() < 2
         && var1.distanceToSqr(var5) <= var3 * var3) {
         return var5;
      }

      List var13 = var0.getEntitiesOfClass(Boat.class, var1.getBoundingBox().inflate(var3), var0x -> var0x.isAlive() && var0x.getPassengers().size() < 2);
      Boat var14 = null;
      double var7 = Double.MAX_VALUE;

      for (Boat var10 : var13) {
         double var11 = var1.distanceToSqr(var10);
         if (var11 < var7) {
            var7 = var11;
            var14 = var10;
         }
      }

      return var14;
   }

   private static BlockPos findDryDismountSpot(ServerLevel var0, BlockPos var1) {
      for (int var2 = 1; var2 <= 3; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.max(Math.abs(var3), Math.abs(var4)) == var2) {
                  for (int var5 = 1; var5 >= -1; var5--) {
                     BlockPos var6 = var1.offset(var3, var5, var4);
                     BlockState var7 = var0.getBlockState(var6.below());
                     BlockState var8 = var0.getBlockState(var6);
                     BlockState var9 = var0.getBlockState(var6.above());
                     if (!var7.getCollisionShape(var0, var6.below()).isEmpty()
                        && var8.getCollisionShape(var0, var6).isEmpty()
                        && var9.getCollisionShape(var0, var6.above()).isEmpty()
                        && var8.getFluidState().isEmpty()
                        && var9.getFluidState().isEmpty()) {
                        return var6;
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void tickStuckRecovery(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!CoreBugFixHooks.shouldSkipStuckRecovery(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            if (!ElytraFlightHelper.isFlying(var0) && !DragonFightHelper.isControllingBorya(var0) && !isRidingWithPlayer(var0)) {
               Vec3 var4 = resolveGoalTarget(var0, var1);
               boolean var5 = var4 != null && var4.distanceToSqr(var0.position()) > 12.96;
               boolean var6 = !var0.getNavigation().isDone();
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

               BoryaSmartBrain.StuckState var11 = STUCK_STATES.computeIfAbsent(var0.getUUID(), var3 -> {
                  BoryaSmartBrain.StuckState var4x = new BoryaSmartBrain.StuckState();
                  var4x.lastX = var0.getX();
                  var4x.lastY = var0.getY();
                  var4x.lastZ = var0.getZ();
                  var4x.lastProgressTick = var2;
                  return var4x;
               });
               boolean var12 = var0.swinging
                  || CoopHuntHelper.isCalmlyPausingOrInMelee(var0, var1)
                  || BoryaPingHelper.isInCloseCombat(var0, var1)
                  || var8 && !var6
                  || "Wood".equals(var7) && !var5
                  || "Добывает".equals(var7) && !var5;
               if (var10 && !var12 && var0.getTarget() == null) {
                  double var13 = (var0.getX() - var11.lastX) * (var0.getX() - var11.lastX)
                     + (var0.getZ() - var11.lastZ) * (var0.getZ() - var11.lastZ)
                     + (var0.getY() - var11.lastY) * (var0.getY() - var11.lastY);
                  if (var13 >= 0.45) {
                     var11.lastX = var0.getX();
                     var11.lastY = var0.getY();
                     var11.lastZ = var0.getZ();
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
                              double var23 = var4.x - var0.getX();
                              double var25 = var4.z - var0.getZ();
                              double var27 = Math.sqrt(var23 * var23 + var25 * var25);
                              if (var27 > 0.1) {
                                 var19 = var23 / var27;
                                 var21 = var25 / var27;
                              } else {
                                 double var29 = Math.toRadians(var0.getYRot());
                                 var19 = -Math.sin(var29);
                                 var21 = Math.cos(var29);
                              }
                           } else {
                              double var31 = Math.toRadians(var0.getYRot());
                              var19 = -Math.sin(var31);
                              var21 = Math.cos(var31);
                           }

                           double var32 = -var21 * var11.sideDir;
                           double var33 = var19 * var11.sideDir;
                           if (tryOpenNearbyDoorOrGate(var0, var1)) {
                              var11.lastProgressTick = var2;
                           } else if (var11.recoveryStage == 1) {
                              if (var0.isInWater()) {
                                 var0.setDeltaMovement(var19 * 0.24, 0.22, var21 * 0.24);
                                 var0.hurtMarked = true;
                              } else if (var0.onGround()) {
                                 var0.setDeltaMovement(var32 * 0.28 + var19 * 0.16, 0.42, var33 * 0.28 + var21 * 0.16);
                                 var0.hurtMarked = true;
                              }

                              if (var4 != null) {
                                 var0.getNavigation().moveTo(var4.x, var4.y, var4.z, 1.08);
                              } else {
                                 var0.getNavigation()
                                    .moveTo(
                                       var0.getX() + var32 * 2.5 + var19 * 1.5,
                                       var0.getY(),
                                       var0.getZ() + var33 * 2.5 + var21 * 1.5,
                                       1.08
                                    );
                              }
                           } else if (var11.recoveryStage == 2) {
                              if (isTrappedInSmallPit(var1, var0.blockPosition())) {
                                 BlockState var37 = consumeRealBuildingBlock(var0);
                                 if (var37 != null) {
                                    BlockPos var28 = var0.blockPosition();
                                    if (var1.getBlockState(var28.above().above())
                                       .getCollisionShape(var1, var28.above().above())
                                       .isEmpty()) {
                                       var0.setPos(var28.getX() + 0.5, var28.getY() + 1.05, var28.getZ() + 0.5);
                                       var0.setDeltaMovement(0.0, 0.22, 0.0);
                                       var1.setBlock(var28, var37, 3);
                                       forceVisibleSwing(var0, var1, true);
                                       SoundType var40 = var37.getSoundType();
                                       var1.playSound(null, var28, var40.getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                                       var11.lastProgressTick = var2;
                                       return;
                                    }

                                    AddonBoryaState.stowOrDrop(var0, new ItemStack(var37.getBlock(), 1));
                                 }
                              }

                              if (tryDigSoftObstacleAhead(var0, var1, var19, var21)) {
                                 var11.lastProgressTick = var2;
                              } else {
                                 var11.sideDir = -var11.sideDir;
                                 if (var0.onGround()) {
                                    var0.setDeltaMovement(-var32 * 0.34, 0.42, -var33 * 0.34);
                                    var0.hurtMarked = true;
                                 }
                              }
                           } else if (var11.recoveryStage == 3) {
                              var11.sideDir = -var11.sideDir;
                              double var36 = var0.getX() + -var21 * var11.sideDir * 4.2 + var19 * 1.2;
                              double var39 = var0.getZ() + var19 * var11.sideDir * 4.2 + var21 * 1.2;
                              var0.getNavigation().moveTo(var36, var0.getY(), var39, 1.28);
                              if (var0.onGround()) {
                                 var0.setDeltaMovement(-var21 * var11.sideDir * 0.3, 0.42, var19 * var11.sideDir * 0.3);
                                 var0.hurtMarked = true;
                              }
                           } else if (var11.recoveryStage == 4 && var4 != null) {
                              double var35 = var4.x + -var21 * var11.sideDir * 2.4;
                              double var38 = var4.z + var19 * var11.sideDir * 2.4;
                              var0.getNavigation().moveTo(var35, var4.y, var38, 1.08);
                              if (var0.onGround()) {
                                 var0.setDeltaMovement(0.0, 0.42, 0.0);
                                 var0.hurtMarked = true;
                              }
                           } else {
                              var0.getNavigation().stop();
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
                  var11.lastX = var0.getX();
                  var11.lastY = var0.getY();
                  var11.lastZ = var0.getZ();
                  var11.lastProgressTick = var2;
                  var11.recoveryStage = 0;
               }
            }
         }
      }
   }

   private static Vec3 resolveGoalTarget(BoryaEntity var0, ServerLevel var1) {
      Vec3 var2 = BoryaSmeltHelper.getFoodDeliveryTarget(var0, var1);
      if (var2 != null) {
         return var2;
      }

      Vec3 var3 = BoryaXpShareHelper.getXpDeliveryTarget(var0, var1);
      if (var3 != null) {
         return var3;
      }

      Vec3 var4 = BoryaPingHelper.getActivePingTargetVec(var0, var1);
      if (var4 != null) {
         return var4;
      }

      Vec3 var5 = CoopHuntHelper.getActiveHuntTargetVec(var0, var1);
      if (var5 != null) {
         return var5;
      }

      Vec3 var6 = BoryaSmeltHelper.getActiveSmeltTarget(var0);
      if (var6 != null) {
         return var6;
      }

      Vec3 var7 = GhastAndCommandFixes.getComeHereSpotTarget(var0);
      if (var7 != null) {
         return var7;
      }

      if (var0.switched("ходить за мной")) {
         ServerPlayer var8 = null;
         double var9 = 2304.0;

         for (ServerPlayer var12 : var1.players()) {
            if (var12.isAlive() && !var12.isSpectator()) {
               double var13 = var0.distanceToSqr(var12);
               if (var13 > 30.25 && var13 <= var9) {
                  var9 = var13;
                  var8 = var12;
               }
            }
         }

         if (var8 != null) {
            return var8.position();
         }
      }

      return null;
   }

   public static void tickBuddyProximity(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
            if (var2 % 10L == 0L) {
               if (!isExplicitStayMode(var0)
                  && !var0.switched("ходить за мной")
                  && !var0.вПутиДомой()
                  && !var0.isPassenger()
                  && var0.getTarget() == null
                  && !ElytraFlightHelper.isFlying(var0)
                  && !BoryaOrderController.hasActivePlayerOrder(var0)) {
                  if (var0.tasks() == null || var0.tasks().current() == null || BoryaOrderController.isIdleOrPassiveTask(var0.tasks().current())) {
                     AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
                     if (var4.craftAskUntilTick <= var2 || var4.craftAskReply != null) {
                        ServerPlayer var5 = null;
                        double var6 = 4096.0;

                        for (ServerPlayer var9 : var1.players()) {
                           if (var9 != null && var9.isAlive() && !var9.isSpectator()) {
                              double var10 = var0.distanceToSqr(var9);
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
                                 var0.getNavigation().moveTo(var5, var12);
                                 PortalAndDimensionHelper.facePointSmoothly(var0, var5.getEyePosition());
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

   private static boolean tryOpenNearbyDoorOrGate(BoryaEntity var0, ServerLevel var1) {
      return CoreBugFixHooks.safeTryOpenNearbyDoorOrGate(var0, var1);
   }

   private static String diagnosePhysicalBlocker(BoryaEntity var0, ServerLevel var1, double var2, double var4) {
      BlockPos var6 = var0.blockPosition();
      if (isTrappedInSmallPit(var1, var6) && countRealBuildingBlocks(var0) == 0) {
         return "Застрял в яме, а блоков в мешке нет, чтобы подстроиться! Кинь пару любых блоков или вытащи меня!";
      }

      BlockPos var7 = new BlockPos(
         Mth.floor(var0.getX() + var2 * 1.35),
         Mth.floor(var0.getY()),
         Mth.floor(var0.getZ() + var4 * 1.35)
      );

      for (int var8 = 0; var8 >= -2; var8--) {
         BlockState var9 = var1.getBlockState(var7.offset(0, var8, 0));
         if (var9.getBlock() == Blocks.LAVA) {
            return "Впереди лава — я не могу безопасно пройти! Покажи обход или перекрой её!";
         }
      }

      BlockState var13 = var1.getBlockState(var7);
      BlockState var14 = var1.getBlockState(var7.above());
      Block var10 = !var13.isAir() ? var13.getBlock() : var14.getBlock();
      String var11 = BuiltInRegistries.BLOCK.getKey(var10).getPath();
      if (var10 instanceof DoorBlock var12 && !var12.type().comp_1471()) {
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

   private static boolean isTrappedInSmallPit(ServerLevel var0, BlockPos var1) {
      return CoreBugFixHooks.isTrappedInSmallPitSafe(var0, var1);
   }

   private static boolean tryDigSoftObstacleAhead(BoryaEntity var0, ServerLevel var1, double var2, double var4) {
      BlockPos var6 = new BlockPos(
         Mth.floor(var0.getX() + var2 * 1.15),
         Mth.floor(var0.getY()),
         Mth.floor(var0.getZ() + var4 * 1.15)
      );
      BlockPos[] var7 = new BlockPos[]{var6.above(), var6};
      boolean var8 = false;

      for (BlockPos var12 : var7) {
         BlockState var13 = var1.getBlockState(var12);
         if (!var13.isAir() && !var13.getCollisionShape(var1, var12).isEmpty()) {
            String var14 = BuiltInRegistries.BLOCK.getKey(var13.getBlock()).getPath();
            if (SOFT_NATURAL_DIG_PATHS.contains(var14)) {
               PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var12));
               forceVisibleSwing(var0, var1, true);
               var1.sendParticles(
                  new BlockParticleOption(ParticleTypes.BLOCK, var13),
                  var12.getX() + 0.5,
                  var12.getY() + 0.5,
                  var12.getZ() + 0.5,
                  6,
                  0.25,
                  0.25,
                  0.25,
                  0.05
               );
               var1.destroyBlock(var12, true, var0);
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
