package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.phys.HitResult.Type;

public final class BoryaSmartChestHelper {
   private static final int SCAN_RADIUS = 22;
   private static final int KEEP_COOKED_RESERVE = 16;
   private static final long MAX_JOB_TICKS = 3600L;
   private static final Random RNG = new Random();
   private static final Map<ResourceKey<Level>, Map<BlockPos, BoryaSmartChestHelper.ChestMemory>> MEMORY = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmartChestHelper.StashJob> ACTIVE_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_LEARN_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<String, Long> RECENTLY_ANNOUNCED_CHEST = new ConcurrentHashMap<>();

   private BoryaSmartChestHelper() {
   }

   public static void clearAll() {
      MEMORY.clear();
      ACTIVE_JOBS.clear();
      LAST_LEARN_SPEAK_TICK.clear();
      RECENTLY_ANNOUNCED_CHEST.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_JOBS.containsKey(var0.getUUID());
   }

   private static void returnCarriedItems(BoryaEntity var0, ServerLevel var1, BoryaSmartChestHelper.StashJob var2, BlockPos var3) {
      if (var0 != null && var2 != null && !var2.carrying.isEmpty()) {
         Container var4 = var1 != null && var3 != null ? resolveContainer(var1, var3) : null;

         for (ItemStack var6 : var2.carrying) {
            if (var6 != null && !var6.isEmpty()) {
               ItemStack var7 = var4 != null ? insertInto(var4, var6) : var6;
               if (!var7.isEmpty()) {
                  var7 = var0.stow(var7);
               }

               if (!var7.isEmpty()) {
                  var0.spawnAtLocation(var7);
               }
            }
         }

         var2.carrying.clear();
      }
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmartChestHelper.StashJob var1 = ACTIVE_JOBS.remove(var0.getUUID());
         if (var1 != null) {
            if (var0.level() instanceof ServerLevel var2) {
               closeOpenLid(var2, var1);
               BlockPos var6 = var1.activeTransfer != null ? var1.activeTransfer.fromChest : null;
               returnCarriedItems(var0, var2, var1, var6);
            }

            try {
               var0.stop();
            } catch (Throwable var5) {
            }

            try {
               var0.getNavigation().stop();
            } catch (Throwable var4) {
            }
         }
      }
   }

   public static void onBoryaHurt(BoryaEntity var0, LivingEntity var1) {
      if (var0 != null && var1 != null && ACTIVE_JOBS.containsKey(var0.getUUID())) {
         cancel(var0);
      }
   }

   public static BoryaSmartChestHelper.Category categorize(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         String var2 = itemPath(var0);
         if (var1 == Items.COAL
            || var1 == Items.CHARCOAL
            || var1 == Items.COAL_BLOCK
            || var1 == Items.LAVA_BUCKET
            || var1 == Items.DRIED_KELP_BLOCK) {
            return BoryaSmartChestHelper.Category.FUEL;
         }

         if (BoryaTaczCompatHelper.isTaczGear(var0)
            || var1 instanceof SwordItem
            || var1 instanceof TieredItem
            || var1 instanceof ArmorItem
            || var1 instanceof BowItem
            || var1 instanceof CrossbowItem
            || var1 instanceof ShieldItem
            || var1 instanceof ElytraItem
            || var1 instanceof ArrowItem
            || var1 instanceof FireworkRocketItem
            || var1 == Items.TRIDENT
            || var1 == Items.MACE
            || var1 == Items.FLINT_AND_STEEL
            || var1 == Items.SHEARS
            || var1 == Items.FISHING_ROD
            || var1 == Items.TOTEM_OF_UNDYING
            || var1 == Items.SPYGLASS
            || var1 == Items.BRUSH
            || var1 == Items.COMPASS
            || var1 == Items.CLOCK) {
            return BoryaSmartChestHelper.Category.TOOLS_COMBAT;
         }

         if (BoryaCookingHelper.isCookedOutput(var0)
            || BoryaCookingHelper.isCookableRawFood(var0)
            || BoryaCookingHelper.isReadyToEatFood(var0)
            || var1 == Items.GOLDEN_APPLE
            || var1 == Items.ENCHANTED_GOLDEN_APPLE
            || var1 == Items.GOLDEN_CARROT
            || var1 == Items.CAKE
            || var1 == Items.MILK_BUCKET
            || var1 == Items.EGG
            || var1 == Items.SUGAR
            || var1 == Items.WHEAT) {
            return BoryaSmartChestHelper.Category.FOOD;
         }

         if (var2.endsWith("_ore")
            || var2.startsWith("raw_")
            || var2.endsWith("_ingot")
            || var2.endsWith("_nugget")
            || var2.equals("diamond")
            || var2.equals("diamond_block")
            || var2.equals("emerald")
            || var2.equals("emerald_block")
            || var2.equals("lapis_lazuli")
            || var2.equals("lapis_block")
            || var2.equals("amethyst_shard")
            || var2.equals("iron_block")
            || var2.equals("gold_block")
            || var2.equals("copper_block")
            || var2.equals("netherite_scrap")
            || var2.equals("netherite_block")
            || var2.equals("ancient_debris")
            || var2.equals("quartz")
            || var2.equals("flint")) {
            return BoryaSmartChestHelper.Category.ORES_METALS;
         }

         if (var2.contains("redstone")
            || var2.contains("piston")
            || var2.contains("repeater")
            || var2.contains("comparator")
            || var2.contains("observer")
            || var2.contains("hopper")
            || var2.contains("dropper")
            || var2.contains("dispenser")
            || var2.contains("lever")
            || var2.contains("button")
            || var2.contains("pressure_plate")
            || var2.contains("rail")
            || var2.contains("minecart")
            || var2.contains("daylight")
            || var2.contains("target")
            || var2.contains("tripwire")
            || var2.contains("tnt")
            || var2.contains("sculk_sensor")
            || var2.contains("crafter")) {
            return BoryaSmartChestHelper.Category.REDSTONE;
         }

         if (var1 instanceof PotionItem
            || var1 == Items.ENCHANTED_BOOK
            || var1 == Items.BOOK
            || var1 == Items.WRITABLE_BOOK
            || var1 == Items.WRITTEN_BOOK
            || var1 == Items.PAPER
            || var1 == Items.EXPERIENCE_BOTTLE
            || var1 == Items.GLASS_BOTTLE
            || var1 == Items.NETHER_WART
            || var1 == Items.GLISTERING_MELON_SLICE
            || var1 == Items.FERMENTED_SPIDER_EYE
            || var1 == Items.MAGMA_CREAM
            || var1 == Items.GHAST_TEAR
            || var1 == Items.RABBIT_FOOT
            || var1 == Items.PHANTOM_MEMBRANE
            || var1 == Items.BLAZE_POWDER
            || var1 == Items.BREWING_STAND
            || var1 == Items.DRAGON_BREATH
            || var1 == Items.LAPIS_LAZULI) {
            return BoryaSmartChestHelper.Category.MAGIC_BOOKS;
         }

         if (var2.contains("nether")
            || var2.contains("soul_")
            || var2.contains("crimson")
            || var2.contains("warped")
            || var2.contains("blackstone")
            || var2.contains("basalt")
            || var2.contains("glowstone")
            || var2.contains("magma")
            || var2.contains("end_")
            || var2.contains("ender_")
            || var2.contains("purpur")
            || var2.contains("shulker")
            || var2.contains("chorus")
            || var2.equals("blaze_rod")
            || var2.equals("obsidian")
            || var2.equals("crying_obsidian")) {
            return BoryaSmartChestHelper.Category.NETHER_END;
         }

         if (var1 == Items.BONE
            || var1 == Items.BONE_MEAL
            || var1 == Items.STRING
            || var1 == Items.GUNPOWDER
            || var1 == Items.ROTTEN_FLESH
            || var1 == Items.SPIDER_EYE
            || var1 == Items.SLIME_BALL
            || var1 == Items.LEATHER
            || var1 == Items.FEATHER
            || var1 == Items.INK_SAC
            || var1 == Items.GLOW_INK_SAC
            || var1 == Items.PRISMARINE_SHARD
            || var1 == Items.PRISMARINE_CRYSTALS
            || var1 == Items.HONEYCOMB
            || var1 == Items.TURTLE_SCUTE
            || var1 == Items.ARMADILLO_SCUTE
            || var1 == Items.BREEZE_ROD) {
            return BoryaSmartChestHelper.Category.MOB_LOOT;
         }

         if (!var2.endsWith("_log")
            && !var2.endsWith("_wood")
            && !var2.endsWith("_planks")
            && !var2.endsWith("_stem")
            && !var2.endsWith("_hyphae")
            && !var2.equals("stick")
            && !var2.equals("bamboo")
            && !var2.equals("bamboo_block")
            && !var2.endsWith("_fence")
            && !var2.endsWith("_fence_gate")
            && !var2.endsWith("_door")
            && !var2.endsWith("_trapdoor")
            && !var2.endsWith("_sign")
            && !var2.endsWith("_boat")
            && !var2.equals("crafting_table")
            && !var2.equals("chest")
            && !var2.equals("barrel")
            && !var2.equals("ladder")
            && (!var2.endsWith("_stairs") && !var2.endsWith("_slab") || !isWoodWord(var2))) {
            if (var2.endsWith("_seeds")
               || var2.endsWith("_sapling")
               || var2.endsWith("_leaves")
               || var2.endsWith("_wool")
               || var2.endsWith("_carpet")
               || var2.endsWith("_dye")
               || var2.contains("flower")
               || var2.contains("tulip")
               || var2.equals("poppy")
               || var2.equals("dandelion")
               || var2.equals("cornflower")
               || var2.equals("lily_of_the_valley")
               || var2.equals("rose_bush")
               || var2.equals("peony")
               || var2.equals("sunflower")
               || var2.equals("lilac")
               || var2.equals("sugar_cane")
               || var2.equals("cactus")
               || var2.equals("vine")
               || var2.equals("moss_block")
               || var2.equals("pumpkin")
               || var2.equals("melon")
               || var2.equals("hay_block")
               || var2.equals("cocoa_beans")
               || var2.equals("bamboo")
               || var2.equals("kelp")) {
               return BoryaSmartChestHelper.Category.FARM_PLANTS;
            } else {
               return var1 instanceof BlockItem ? BoryaSmartChestHelper.Category.STONE_BLOCKS : BoryaSmartChestHelper.Category.MISC;
            }
         } else {
            return BoryaSmartChestHelper.Category.WOOD;
         }
      } else {
         return BoryaSmartChestHelper.Category.MISC;
      }
   }

   private static boolean isWoodWord(String var0) {
      return var0.contains("oak")
         || var0.contains("spruce")
         || var0.contains("birch")
         || var0.contains("jungle")
         || var0.contains("acacia")
         || var0.contains("cherry")
         || var0.contains("mangrove")
         || var0.contains("bamboo");
   }

   public static List<BlockPos> getChestBlockPositions(ServerLevel var0, BlockPos var1) {
      ArrayList var2 = new ArrayList(2);
      BlockPos var3 = canonicalPos(var0, var1);
      var2.add(var3);
      if (var0 != null && var0.isLoaded(var3)) {
         BlockState var4 = var0.getBlockState(var3);
         if (var4.getBlock() instanceof ChestBlock && var4.hasProperty(ChestBlock.TYPE)) {
            ChestType var5 = (ChestType)var4.getValue(ChestBlock.TYPE);
            if (var5 != ChestType.SINGLE) {
               Direction var6 = ChestBlock.getConnectedDirection(var4);
               BlockPos var7 = var3.relative(var6);
               if (!var7.equals(var3)) {
                  var2.add(var7);
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public static List<ItemStack> getAttachedFrameItems(ServerLevel var0, BlockPos var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null && var1 != null) {
         List var3 = getChestBlockPositions(var0, var1);
         AABB var4 = new AABB(var1).inflate(2.2, 1.5, 2.2);

         for (ItemFrame var7 : var0.getEntitiesOfClass(ItemFrame.class, var4, var0x -> var0x != null && var0x.isAlive())) {
            ItemStack var8 = var7.getItem();
            if (var8 != null && !var8.isEmpty()) {
               BlockPos var9 = var7.getPos().relative(var7.getDirection().getOpposite());

               for (BlockPos var11 : var3) {
                  if (var11.equals(var9)) {
                     var2.add(var8);
                     break;
                  }
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public static String getAttachedSignText(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         List var2 = getChestBlockPositions(var0, var1);
         StringBuilder var3 = new StringBuilder();
         HashSet var4 = new HashSet();
         Direction[] var5 = new Direction[]{
            Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP
         };

         for (BlockPos var7 : var2) {
            for (Direction var11 : var5) {
               BlockPos var12 = var7.relative(var11);
               if (var4.add(var12) && var0.isLoaded(var12) && var0.getBlockEntity(var12) instanceof SignBlockEntity var14) {
                  BlockState var15 = var0.getBlockState(var12);
                  if (var15.getBlock() instanceof WallSignBlock) {
                     Direction var16 = (Direction)var15.getValue(WallSignBlock.FACING);
                     if (!var12.relative(var16.getOpposite()).equals(var7)) {
                        continue;
                     }
                  }

                  appendSignText(var3, var14.getFrontText());
                  appendSignText(var3, var14.getBackText());
               }
            }
         }

         return var3.toString().trim().toLowerCase(Locale.ROOT);
      } else {
         return "";
      }
   }

   private static void appendSignText(StringBuilder var0, SignText var1) {
      if (var1 != null) {
         for (int var2 = 0; var2 < 4; var2++) {
            Component var3 = var1.getMessage(var2, false);
            if (var3 != null) {
               String var4 = var3.getString();
               if (var4 != null && !var4.isBlank()) {
                  var0.append(var4.trim()).append(' ');
               }
            }
         }
      }
   }

   public static BoryaSmartChestHelper.Category parseSignCategory(String var0) {
      if (var0 != null && !var0.isBlank()) {
         if (containsAny(
            var0, "руд", "метал", "слит", "желез", "золот", "алмаз", "изумруд", "незерит", "драгоцен", "ценн", "ore", "ingot", "gem", "mineral", "valuable"
         )) {
            return BoryaSmartChestHelper.Category.ORES_METALS;
         }

         if (containsAny(var0, "еда", "еду", "еды", "мяс", "рыб", "кухн", "пищ", "продук", "жарен", "food", "eat", "meat", "cook")) {
            return BoryaSmartChestHelper.Category.FOOD;
         }

         if (containsAny(var0, "дерев", "брёв", "брев", "доск", "лес", "дров", "wood", "log", "plank", "timber")) {
            return BoryaSmartChestHelper.Category.WOOD;
         }

         if (containsAny(var0, "инструм", "оруж", "брон", "снаряж", "меч", "кирк", "лук", "щит", "бое", "tool", "weapon", "armor", "gear")) {
            return BoryaSmartChestHelper.Category.TOOLS_COMBAT;
         }

         if (containsAny(var0, "топлив", "угол", "угл", "печ", "лав", "fuel", "coal")) {
            return BoryaSmartChestHelper.Category.FUEL;
         }

         if (containsAny(var0, "редстоун", "красн", "механизм", "порш", "рельс", "redstone", "mech", "tech")) {
            return BoryaSmartChestHelper.Category.REDSTONE;
         }

         if (containsAny(var0, "ферм", "сад", "семен", "урожай", "цвет", "растен", "шерст", "сажен", "farm", "seed", "crop", "plant", "flower", "wool")) {
            return BoryaSmartChestHelper.Category.FARM_PLANTS;
         }

         if (containsAny(var0, "моб", "лут", "трофе", "кост", "порох", "нитк", "mob", "loot", "drop")) {
            return BoryaSmartChestHelper.Category.MOB_LOOT;
         }

         if (containsAny(var0, "зел", "алхим", "книг", "зачар", "potion", "brew", "book", "enchant", "magic")) {
            return BoryaSmartChestHelper.Category.MAGIC_BOOKS;
         }

         if (!containsAny(var0, "незер", "ада", "аду", "адск", "энд", "край", "nether") && !hasWholeWord(var0, "ад") && !hasWholeWord(var0, "end")) {
            if (containsAny(var0, "блок", "строй", "камен", "камн", "булыж", "земл", "песок", "стекл", "кирпич", "block", "stone", "build", "cobble", "dirt")) {
               return BoryaSmartChestHelper.Category.STONE_BLOCKS;
            } else {
               return containsAny(var0, "мусор", "хлам", "разн", "проч", "всяк", "misc", "junk", "trash", "other") ? BoryaSmartChestHelper.Category.MISC : null;
            }
         } else {
            return BoryaSmartChestHelper.Category.NETHER_END;
         }
      } else {
         return null;
      }
   }

   public static boolean isChestProtected(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         List var2 = getChestBlockPositions(var0, var1);
         BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var0.getServer());
         if (var3 != null) {
            for (BlockPos var5 : var2) {
               if (var3.isChestLocked(var0, var5)) {
                  return true;
               }
            }
         }

         BlockPos var6 = var2.isEmpty() ? canonicalPos(var0, var1) : (BlockPos)var2.get(0);
         String var7 = getAttachedSignText(var0, var6);
         return isPrivateSignText(var7);
      } else {
         return false;
      }
   }

   public static boolean isPrivateSignText(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.replace('ё', 'е');
         return containsAny(var1, "приват", "не трог", "не лез", "личн", "запрет", "закрыт", "private", "locked", "do not touch", "dont touch", "hands off")
            || hasWholeWord(var1, "мое")
            || hasWholeWord(var1, "lock");
      } else {
         return false;
      }
   }

   public static void onBlockBroken(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         BoryaMultiplayerData var2 = BoryaMultiplayerData.get(var0.getServer());
         if (var2 != null && var2.unlockChest(var0, var1)) {
            BoryaPetNetwork.broadcastLockedChests(var0);
         }
      }
   }

   public static void onPlayerClosedChest(ServerLevel var0, ServerPlayer var1, Container var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BlockPos var3 = resolveContainerBlockPos(var0, var1, var2);
         if (var3 != null) {
            BlockPos var4 = canonicalPos(var0, var3);
            if (!isChestProtected(var0, var4)) {
               Container var5 = resolveContainer(var0, var4);
               if (var5 == null) {
                  var5 = var2;
               }

               HashMap var6 = new HashMap();
               HashSet var7 = new HashSet();
               int var8 = 0;

               for (int var9 = 0; var9 < var5.getContainerSize(); var9++) {
                  ItemStack var10 = var5.getItem(var9);
                  if (var10 != null && !var10.isEmpty()) {
                     var8++;
                     String var11 = itemPath(var10);
                     if (!var11.isEmpty()) {
                        var7.add(var11);
                     }

                     BoryaSmartChestHelper.Category var12 = categorize(var10);
                     var6.merge(var12, 1, Integer::sum);
                  }
               }

               if (var8 == 0) {
                  Map var23 = MEMORY.get(var0.dimension());
                  if (var23 != null) {
                     var23.remove(var4);
                  }
               } else {
                  BoryaSmartChestHelper.Category var22 = null;
                  int var24 = 0;

                  for (Entry var27 : var6.entrySet()) {
                     if ((Integer)var27.getValue() > var24) {
                        var24 = (Integer)var27.getValue();
                        var22 = (BoryaSmartChestHelper.Category)var27.getKey();
                     }
                  }

                  BoryaSmartChestHelper.Category var26 = var22 != null && var24 * 100 / var8 >= 55 ? var22 : null;
                  Map var28 = MEMORY.computeIfAbsent(var0.dimension(), var0x -> new ConcurrentHashMap<>());
                  BoryaSmartChestHelper.ChestMemory var13 = var28.computeIfAbsent(var4, var0x -> new BoryaSmartChestHelper.ChestMemory());
                  BoryaSmartChestHelper.Category var14 = var13.dominantCategory;
                  var13.exactItems.clear();
                  var13.exactItems.addAll(var7);
                  var13.dominantCategory = var26;
                  var13.updatedAtTick = var0.getGameTime();
                  BoryaEntity var15 = BoryaCookingHelper.findNearestBorya(var0, var1, 16.0);
                  if (var15 != null) {
                     try {
                        BoryaSmeltHelper.rememberSortedChest(var15, var0, var4, var5);
                     } catch (Throwable var21) {
                     }

                     long var16 = var0.getGameTime();
                     String var18 = var0.dimension().identifier() + "|" + var4.asLong() + "|" + var26;
                     Long var19 = LAST_LEARN_SPEAK_TICK.get(var15.getUUID());
                     Long var20 = RECENTLY_ANNOUNCED_CHEST.get(var18);
                     if (var26 != null
                        && var26 != BoryaSmartChestHelper.Category.MISC
                        && var26 != var14
                        && var8 >= 2
                        && (var19 == null || var16 - var19 >= 1200L)
                        && (var20 == null || var16 - var20 >= 6000L)
                        && !BoryaPetHelper.isAnyPetSessionActive(var15)
                        && !isActive(var15)) {
                        LAST_LEARN_SPEAK_TICK.put(var15.getUUID(), var16);
                        RECENTLY_ANNOUNCED_CHEST.put(var18, var16);
                        PortalAndDimensionHelper.facePointSmoothly(var15, Vec3.atCenterOf(var4));
                        AddonSpeech.speakExact(
                           var15, "Ага, запомнил! В этот сундук складываем " + var26.ruLabel + "!", "радость", 6, null, Vec3.atCenterOf(var4)
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockPos resolveContainerBlockPos(ServerLevel var0, ServerPlayer var1, Container var2) {
      if (var2 instanceof BlockEntity var4) {
         return var4.getLevel() == var0 && !var4.isRemoved() ? var4.getBlockPos() : null;
      } else {
         return var2 instanceof CompoundContainer var3
            ? CoreBugFixHooks.findBlockEntityNearby(var0, var1.blockPosition(), 6, 4, 4, var1x -> var1x instanceof Container var2x && var3.contains(var2x))
            : null;
      }
   }

   private static Map<BlockPos, BoryaSmartChestHelper.ChestSnapshot> buildChestSnapshots(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2) {
      LinkedHashMap var3 = new LinkedHashMap();
      if (var1 != null && var2 != null && !var2.isEmpty()) {
         double var4 = Double.POSITIVE_INFINITY;
         double var6 = Double.POSITIVE_INFINITY;
         double var8 = Double.POSITIVE_INFINITY;
         double var10 = Double.NEGATIVE_INFINITY;
         double var12 = Double.NEGATIVE_INFINITY;
         double var14 = Double.NEGATIVE_INFINITY;
         ArrayList var16 = new ArrayList(var2.size());
         HashSet var17 = new HashSet();

         for (BlockPos var19 : var2) {
            if (var19 != null) {
               BlockPos var20 = canonicalPos(var1, var19);
               if (var17.add(var20) && !isChestProtected(var1, var20)) {
                  var16.add(var20);
                  if (var20.getX() < var4) {
                     var4 = var20.getX();
                  }

                  if (var20.getY() < var6) {
                     var6 = var20.getY();
                  }

                  if (var20.getZ() < var8) {
                     var8 = var20.getZ();
                  }

                  if (var20.getX() + 1 > var10) {
                     var10 = var20.getX() + 1;
                  }

                  if (var20.getY() + 1 > var12) {
                     var12 = var20.getY() + 1;
                  }

                  if (var20.getZ() + 1 > var14) {
                     var14 = var20.getZ() + 1;
                  }
               }
            }
         }

         if (var16.isEmpty()) {
            return var3;
         }

         HashMap var35 = new HashMap();
         AABB var36 = new AABB(var4, var6, var8, var10, var12, var14).inflate(2.5, 1.5, 2.5);

         for (ItemFrame var22 : var1.getEntitiesOfClass(ItemFrame.class, var36, var0x -> var0x != null && var0x.isAlive())) {
            ItemStack var23 = var22.getItem();
            if (var23 != null && !var23.isEmpty()) {
               BlockPos var24 = var22.getPos().relative(var22.getDirection().getOpposite()).immutable();
               var35.computeIfAbsent(var24, var0x -> new ArrayList<>()).add(var23);
            }
         }

         Map var38 = MEMORY.get(var1.dimension());
         BlockPos var39 = var0 != null ? var0.blockPosition() : null;

         for (BlockPos var41 : var16) {
            Container var25 = resolveContainer(var1, var41);
            if (var25 != null) {
               BoryaSmartChestHelper.ChestSnapshot var26 = new BoryaSmartChestHelper.ChestSnapshot();
               var26.canon = var41;
               var26.container = var25;
               List var27 = getChestBlockPositions(var1, var41);
               ArrayList var28 = null;

               for (BlockPos var30 : var27) {
                  List var31 = (List)var35.get(var30);
                  if (var31 != null && !var31.isEmpty()) {
                     if (var28 == null) {
                        var28 = new ArrayList();
                     }

                     var28.addAll(var31);
                  }
               }

               if (var28 != null) {
                  var26.frameItems = var28;
               }

               String var42 = getAttachedSignText(var1, var41);
               if (!var42.isEmpty()) {
                  var26.signCat = parseSignCategory(var42);
               }

               var26.mem = var38 != null ? (BoryaSmartChestHelper.ChestMemory)var38.get(var41) : null;
               HashMap var43 = new HashMap();
               int var44 = var25.getContainerSize();

               for (int var32 = 0; var32 < var44; var32++) {
                  ItemStack var33 = var25.getItem(var32);
                  if (var33 != null && !var33.isEmpty()) {
                     var26.totalStacks++;
                     var26.containedItems.add(var33.getItem());
                     BoryaSmartChestHelper.Category var34 = categorize(var33);
                     var26.containedCats.add(var34);
                     var43.merge(var34, 1, Integer::sum);
                  }
               }

               for (Entry var47 : var43.entrySet()) {
                  if ((Integer)var47.getValue() > var26.liveDomCount) {
                     var26.liveDomCount = (Integer)var47.getValue();
                     var26.liveDom = (BoryaSmartChestHelper.Category)var47.getKey();
                  }
               }

               if (var39 != null) {
                  double var46 = Math.sqrt(var39.distSqr(var41));
                  var26.distPenalty = (int)Math.min(30.0, var46 * 1.2);
               }

               var3.put(var41, var26);
            }
         }

         return var3;
      } else {
         return var3;
      }
   }

   private static int scoreChestSnapshot(BoryaSmartChestHelper.ChestSnapshot var0, ItemStack var1, boolean var2) {
      if (var0 == null || var0.container == null || var1 == null || var1.isEmpty()) {
         return Integer.MIN_VALUE;
      }

      if (var2 && !canAcceptSome(var0.container, var1)) {
         return Integer.MIN_VALUE;
      }

      BoryaSmartChestHelper.Category var3 = categorize(var1);
      String var4 = itemPath(var1);
      short var5 = 0;
      if (!var0.frameItems.isEmpty()) {
         boolean var6 = false;
         boolean var7 = false;

         for (ItemStack var9 : var0.frameItems) {
            if (ItemStack.isSameItem(var9, var1)) {
               var6 = true;
            } else if (categorize(var9) == var3) {
               var7 = true;
            }
         }

         if (var6) {
            var5 += 1000;
         } else if (var7) {
            var5 += 500;
         } else {
            var5 -= 400;
         }
      }

      if (var0.signCat != null) {
         if (var0.signCat == var3) {
            var5 += 650;
         } else if (var0.signCat == BoryaSmartChestHelper.Category.MISC) {
            var5 += 40;
         } else {
            var5 -= 350;
         }
      }

      if (var0.mem != null) {
         if (!var4.isEmpty() && var0.mem.exactItems.contains(var4)) {
            var5 += 450;
         } else if (var0.mem.dominantCategory != null) {
            if (var0.mem.dominantCategory == var3) {
               var5 += 260;
            } else if (var0.mem.dominantCategory != BoryaSmartChestHelper.Category.MISC) {
               var5 -= 140;
            }
         }
      }

      if (var0.totalStacks == 0) {
         var5 += 10;
      } else {
         boolean var10 = var0.containedItems.contains(var1.getItem());
         if (var10) {
            var5 += 350;
         }

         if (var0.liveDom != null && var0.liveDomCount * 100 / var0.totalStacks >= 55) {
            if (var0.liveDom == var3) {
               var5 += 200;
            } else if (var0.liveDom != BoryaSmartChestHelper.Category.MISC && !var10) {
               var5 -= 180;
            }
         } else if (var0.containedCats.contains(var3)) {
            var5 += 70;
         }
      }

      return var5 - var0.distPenalty;
   }

   private static BlockPos findBestChestFromSnapshots(ItemStack var0, Map<BlockPos, BoryaSmartChestHelper.ChestSnapshot> var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         BlockPos var2 = null;
         int var3 = Integer.MIN_VALUE;

         for (BoryaSmartChestHelper.ChestSnapshot var5 : var1.values()) {
            int var6 = scoreChestSnapshot(var5, var0, true);
            if (var6 > var3) {
               var3 = var6;
               var2 = var5.canon;
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   private static boolean doesItemBelongInChestSnapshot(BlockPos var0, ItemStack var1, Map<BlockPos, BoryaSmartChestHelper.ChestSnapshot> var2) {
      if (var0 != null && var2 != null && var2.size() > 1) {
         BoryaSmartChestHelper.ChestSnapshot var3 = (BoryaSmartChestHelper.ChestSnapshot)var2.get(var0);
         if (var3 == null) {
            return false;
         }

         int var4 = scoreChestSnapshot(var3, var1, true);
         if (var4 == Integer.MIN_VALUE) {
            return false;
         }

         int var5 = Integer.MIN_VALUE;

         for (BoryaSmartChestHelper.ChestSnapshot var7 : var2.values()) {
            if (!var7.canon.equals(var0)) {
               int var8 = scoreChestSnapshot(var7, var1, true);
               if (var8 > var5) {
                  var5 = var8;
               }
            }
         }

         return var5 == Integer.MIN_VALUE || var4 >= var5 - 80;
      } else {
         return true;
      }
   }

   public static int scoreChestForItem(BoryaEntity var0, ServerLevel var1, BlockPos var2, ItemStack var3) {
      return scoreChestForItem(var0, var1, var2, var3, true);
   }

   public static int scoreChestForItem(BoryaEntity var0, ServerLevel var1, BlockPos var2, ItemStack var3, boolean var4) {
      if (var1 != null && var2 != null && var3 != null && !var3.isEmpty()) {
         BlockPos var5 = canonicalPos(var1, var2);
         if (isChestProtected(var1, var5)) {
            return Integer.MIN_VALUE;
         }

         Container var6 = resolveContainer(var1, var5);
         if (var6 != null && (!var4 || canAcceptSome(var6, var3))) {
            BoryaSmartChestHelper.Category var7 = categorize(var3);
            String var8 = itemPath(var3);
            int var9 = 0;
            List var10 = getAttachedFrameItems(var1, var5);
            if (!var10.isEmpty()) {
               boolean var11 = false;
               boolean var12 = false;

               for (ItemStack var14 : var10) {
                  if (ItemStack.isSameItem(var14, var3)) {
                     var11 = true;
                  } else if (categorize(var14) == var7) {
                     var12 = true;
                  }
               }

               if (var11) {
                  var9 += 1000;
               } else if (var12) {
                  var9 += 500;
               } else {
                  var9 -= 400;
               }
            }

            String var22 = getAttachedSignText(var1, var5);
            if (!var22.isEmpty()) {
               BoryaSmartChestHelper.Category var23 = parseSignCategory(var22);
               if (var23 != null) {
                  if (var23 == var7) {
                     var9 += 650;
                  } else if (var23 == BoryaSmartChestHelper.Category.MISC) {
                     var9 += 40;
                  } else {
                     var9 -= 350;
                  }
               }
            }

            Map var24 = MEMORY.get(var1.dimension());
            BoryaSmartChestHelper.ChestMemory var25 = var24 != null ? (BoryaSmartChestHelper.ChestMemory)var24.get(var5) : null;
            if (var25 != null) {
               if (!var8.isEmpty() && var25.exactItems.contains(var8)) {
                  var9 += 450;
               } else if (var25.dominantCategory != null) {
                  if (var25.dominantCategory == var7) {
                     var9 += 260;
                  } else if (var25.dominantCategory != BoryaSmartChestHelper.Category.MISC) {
                     var9 -= 140;
                  }
               }
            }

            boolean var26 = false;
            int var15 = 0;
            int var16 = 0;
            HashMap var17 = new HashMap();

            for (int var18 = 0; var18 < var6.getContainerSize(); var18++) {
               ItemStack var19 = var6.getItem(var18);
               if (var19 != null && !var19.isEmpty()) {
                  var15++;
                  if (ItemStack.isSameItem(var19, var3)) {
                     var26 = true;
                  }

                  BoryaSmartChestHelper.Category var20 = categorize(var19);
                  if (var20 == var7) {
                     var16++;
                  }

                  var17.merge(var20, 1, Integer::sum);
               }
            }

            if (var15 == 0) {
               var9 += 10;
            } else {
               if (var26) {
                  var9 += 350;
               }

               BoryaSmartChestHelper.Category var27 = null;
               int var29 = 0;

               for (Entry var21 : var17.entrySet()) {
                  if ((Integer)var21.getValue() > var29) {
                     var29 = (Integer)var21.getValue();
                     var27 = (BoryaSmartChestHelper.Category)var21.getKey();
                  }
               }

               if (var27 != null && var29 * 100 / var15 >= 55) {
                  if (var27 == var7) {
                     var9 += 200;
                  } else if (var27 != BoryaSmartChestHelper.Category.MISC && !var26) {
                     var9 -= 180;
                  }
               } else if (var16 > 0) {
                  var9 += 70;
               }
            }

            if (var0 != null) {
               double var28 = Math.sqrt(var0.blockPosition().distSqr(var5));
               var9 -= (int)Math.min(30.0, var28 * 1.2);
            }

            return var9;
         } else {
            return Integer.MIN_VALUE;
         }
      } else {
         return Integer.MIN_VALUE;
      }
   }

   public static BlockPos findBestChestForItem(BoryaEntity var0, ServerLevel var1, ItemStack var2, List<BlockPos> var3) {
      if (var1 != null && var2 != null && !var2.isEmpty() && var3 != null && !var3.isEmpty()) {
         BlockPos var4 = null;
         int var5 = Integer.MIN_VALUE;

         for (BlockPos var7 : var3) {
            int var8 = scoreChestForItem(var0, var1, var7, var2);
            if (var8 > var5) {
               var5 = var8;
               var4 = var7;
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public static boolean doesItemBelongInChest(BoryaEntity var0, ServerLevel var1, BlockPos var2, ItemStack var3, List<BlockPos> var4) {
      if (var2 != null && var4 != null && var4.size() > 1) {
         BlockPos var5 = canonicalPos(var1, var2);
         int var6 = scoreChestForItem(var0, var1, var5, var3);
         if (var6 == Integer.MIN_VALUE) {
            return false;
         }

         int var7 = Integer.MIN_VALUE;

         for (BlockPos var9 : var4) {
            BlockPos var10 = canonicalPos(var1, var9);
            if (!var10.equals(var5)) {
               int var11 = scoreChestForItem(var0, var1, var10, var3);
               if (var11 > var7) {
                  var7 = var11;
               }
            }
         }

         return var7 == Integer.MIN_VALUE || var6 >= var7 - 80;
      } else {
         return true;
      }
   }

   public static void compactAndSortContainer(Container var0) {
      if (var0 != null) {
         try {
            int var1 = var0.getContainerSize();
            ArrayList var2 = new ArrayList();

            for (int var3 = 0; var3 < var1; var3++) {
               ItemStack var4 = var0.getItem(var3);
               if (var4 != null && !var4.isEmpty()) {
                  ItemStack var5 = var4.copy();

                  for (ItemStack var7 : var2) {
                     if (var5.isEmpty()) {
                        break;
                     }

                     int var8 = Math.min(var7.getMaxStackSize(), var0.getMaxStackSize());
                     if (ItemStack.isSameItemSameComponents(var7, var5) && var7.getCount() < var8) {
                        int var9 = Math.min(var5.getCount(), var8 - var7.getCount());
                        var7.grow(var9);
                        var5.shrink(var9);
                     }
                  }

                  if (!var5.isEmpty()) {
                     var2.add(var5);
                  }
               }
            }

            var2.sort(
               Comparator.<ItemStack>comparingInt(var0x -> categorize(var0x).ordinal())
                  .thenComparing(BoryaSmartChestHelper::itemPath)
                  .thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed())
            );

            for (int var11 = 0; var11 < var1; var11++) {
               var0.setItem(var11, var11 < var2.size() ? (ItemStack)var2.get(var11) : ItemStack.EMPTY);
            }

            var0.setChanged();
         } catch (Throwable var10) {
         }
      }
   }

   public static boolean isSmartChestChatCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? isStopPhrase(var0)
            || isLockChestPhrase(var0)
            || isUnlockChestPhrase(var0)
            || isMemorizePhrase(var0)
            || isReorganizePhrase(var0)
            || isStashBagPhrase(var0)
         : false;
   }

   private static boolean isLockChestPhrase(String var0) {
      return var0.contains("запривать сундук")
         || var0.contains("заприватить сундук")
         || var0.contains("приват сундук")
         || var0.contains("привать сундук")
         || var0.contains("не трогай этот сундук")
         || var0.contains("не лезь в этот сундук")
         || var0.contains("не открывай этот сундук")
         || var0.contains("личный сундук")
         || var0.contains("закрой сундук для бори")
         || var0.contains("запрети этот сундук")
         || var0.contains("запривать бочку")
         || var0.contains("не трогай эту бочку");
   }

   private static boolean isUnlockChestPhrase(String var0) {
      return var0.contains("разпривать сундук")
         || var0.contains("распривать сундук")
         || var0.contains("сними приват")
         || var0.contains("убери приват")
         || var0.contains("открой сундук для бори")
         || var0.contains("разреши этот сундук")
         || var0.contains("можно трогать этот сундук")
         || var0.contains("разпривать бочку")
         || var0.contains("распривать бочку");
   }

   private static boolean isStopPhrase(String var0) {
      return var0.contains("хватит разбирать") || var0.contains("останови разбор") || var0.contains("не разбирай") || var0.contains("хватит раскладывать");
   }

   private static boolean isMemorizePhrase(String var0) {
      return var0.contains("запомни сундук") || var0.contains("изучи сундук") || var0.contains("посмотри сундук");
   }

   private static boolean isReorganizePhrase(String var0) {
      return var0.contains("наведи порядок")
         || var0.contains("отсортируй")
         || var0.contains("рассортир")
         || var0.contains("сортируй сундук")
         || var0.contains("перебери сундук")
         || var0.contains("разбери сундук")
         || var0.contains("прибери сундук")
         || var0.contains("порядок в сундук");
   }

   private static boolean isStashBagPhrase(String var0) {
      return var0.contains("разложи вещи")
         || var0.contains("сложи вещи")
         || var0.contains("сложи в сундук")
         || var0.contains("положи в сундук")
         || var0.contains("выложи в сундук")
         || var0.contains("скинь в сундук")
         || var0.contains("сбрось в сундук")
         || var0.contains("убери вещи")
         || var0.contains("убери в сундук")
         || var0.contains("разложи по сундук")
         || var0.contains("разгрузись")
         || var0.contains("разгрузи мешок");
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 == null || var1 == null || !isSmartChestChatCommand(var2)) {
         return false;
      }

      if (isLockChestPhrase(var2)) {
         return handleLockOrUnlockLookedChest(var0, var1, true);
      }

      if (isUnlockChestPhrase(var2)) {
         return handleLockOrUnlockLookedChest(var0, var1, false);
      }

      BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 28.0);
      if (var3 == null) {
         return false;
      }

      if (isStopPhrase(var2)) {
         if (isActive(var3)) {
            cancel(var3);
            speak(var3, "Хорошо, останавливаю разбор сундуков!", "спокойно", 3, var1.getEyePosition());
            return true;
         } else {
            return false;
         }
      } else if (isMemorizePhrase(var2)) {
         memorizeAllNearbyChests(var3, var0, var1);
         return true;
      } else {
         boolean var4 = isReorganizePhrase(var2);
         requestSmartStashOrder(var3, var0, var1, var4);
         return true;
      }
   }

   private static boolean handleLockOrUnlockLookedChest(ServerLevel var0, ServerPlayer var1, boolean var2) {
      HitResult var3 = var1.pick(6.0, 0.0F, false);
      BoryaEntity var4 = BoryaCookingHelper.findNearestBorya(var0, var1, 28.0);
      if (var3 instanceof BlockHitResult var5 && var3.getType() == Type.BLOCK) {
         BlockPos var6 = var5.getBlockPos();
         BlockState var7 = var0.getBlockState(var6);
         if (!(var7.getBlock() instanceof ChestBlock) && !(var7.getBlock() instanceof BarrelBlock)) {
            notifyChestPrivacy(var1, var4, "Это не сундук и не бочка! Посмотри прямо на нужный сундук!", "вопрос", 6);
            return true;
         }

         BoryaMultiplayerData var8 = BoryaMultiplayerData.get(var0.getServer());
         if (var8 == null) {
            return true;
         }

         List var9 = getChestBlockPositions(var0, var6);
         BlockPos var10 = var9.isEmpty() ? canonicalPos(var0, var6) : (BlockPos)var9.get(0);
         if (var2) {
            for (BlockPos var12 : var9) {
               var8.lockChest(var0, var12);
            }

            Map var14 = MEMORY.get(var0.dimension());
            if (var14 != null) {
               var14.remove(var10);
            }

            BoryaPetNetwork.broadcastLockedChests(var0);
            var0.playSound(null, var10, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.75F, 1.2F);
            var0.sendParticles(
               ParticleTypes.WAX_ON, var10.getX() + 0.5, var10.getY() + 1.05, var10.getZ() + 0.5, 10, 0.35, 0.2, 0.35, 0.02
            );
            notifyChestPrivacy(var1, var4, "Понял! Этот сундук теперь твой личный, ни одной лапой туда больше не залезу!", "спокойно", 8);
         } else {
            boolean var15 = false;

            for (BlockPos var13 : var9) {
               if (var8.unlockChest(var0, var13)) {
                  var15 = true;
               }
            }

            if (var15) {
               BoryaPetNetwork.broadcastLockedChests(var0);
            }

            var0.playSound(null, var10, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.75F, 1.15F);
            var0.sendParticles(
               ParticleTypes.WAX_OFF, var10.getX() + 0.5, var10.getY() + 1.05, var10.getZ() + 0.5, 10, 0.35, 0.2, 0.35, 0.02
            );
            if (isPrivateSignText(getAttachedSignText(var0, var10))) {
               notifyChestPrivacy(
                  var1, var4, "Приват по команде снял, но на сундуке ещё висит приватная табличка, убери её чтобы я мог им пользоваться!", "вопрос", 8
               );
            } else if (var15) {
               notifyChestPrivacy(var1, var4, "Хорошо, снял приват с этого сундука! Теперь снова могу аккуратно им пользоваться!", "радость", 8);
            } else {
               notifyChestPrivacy(var1, var4, "Этот сундук и так был открыт для меня!", "спокойно", 6);
            }
         }

         return true;
      } else {
         notifyChestPrivacy(var1, var4, "Наведи прицел прямо на сундук или бочку (до 6 блоков) и напиши снова!", "вопрос", 6);
         return true;
      }
   }

   private static void notifyChestPrivacy(ServerPlayer var0, BoryaEntity var1, String var2, String var3, int var4) {
      if (var1 != null) {
         speak(var1, var2, var3, var4, var0 != null ? var0.getEyePosition() : null);
      } else if (var0 != null) {
         var0.displayClientMessage(Component.literal("[Боря] " + var2), false);
      }
   }

   public static void memorizeAllNearbyChests(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      List var3 = scanChests(var1, var0.blockPosition());
      Vec3 var4 = var2 != null ? var2.getEyePosition() : null;
      if (var3.isEmpty()) {
         speak(var0, "Рядом нет сундуков или бочек, чтобы их запомнить!", "вопрос", 6, var4);
      } else {
         Map var5 = MEMORY.computeIfAbsent(var1.dimension(), var0x -> new ConcurrentHashMap<>());
         int var6 = 0;
         int var7 = 0;

         for (BlockPos var9 : var3) {
            BlockPos var10 = canonicalPos(var1, var9);
            Container var11 = resolveContainer(var1, var10);
            if (var11 != null) {
               var7++;
               String var12 = getAttachedSignText(var1, var10);
               BoryaSmartChestHelper.Category var13 = parseSignCategory(var12);
               List var14 = getAttachedFrameItems(var1, var10);
               if (var13 != null || !var14.isEmpty()) {
                  var6++;
               }

               BoryaSmartChestHelper.ChestMemory var15 = var5.computeIfAbsent(var10, var0x -> new BoryaSmartChestHelper.ChestMemory());
               var15.exactItems.clear();
               HashMap var16 = new HashMap();
               int var17 = 0;

               for (int var18 = 0; var18 < var11.getContainerSize(); var18++) {
                  ItemStack var19 = var11.getItem(var18);
                  if (var19 != null && !var19.isEmpty()) {
                     var17++;
                     String var20 = itemPath(var19);
                     if (!var20.isEmpty()) {
                        var15.exactItems.add(var20);
                     }

                     var16.merge(categorize(var19), 1, Integer::sum);
                  }
               }

               if (var13 != null) {
                  var15.dominantCategory = var13;
               } else if (!var14.isEmpty()) {
                  var15.dominantCategory = categorize((ItemStack)var14.get(0));
               } else if (var17 > 0) {
                  BoryaSmartChestHelper.Category var24 = null;
                  int var25 = 0;

                  for (Entry var21 : var16.entrySet()) {
                     if ((Integer)var21.getValue() > var25) {
                        var25 = (Integer)var21.getValue();
                        var24 = (BoryaSmartChestHelper.Category)var21.getKey();
                     }
                  }

                  var15.dominantCategory = var24 != null && var25 * 100 / var17 >= 50 ? var24 : null;
               }

               var15.updatedAtTick = var1.getGameTime();

               try {
                  BoryaSmeltHelper.rememberSortedChest(var0, var1, var10, var11);
               } catch (Throwable var22) {
               }
            }
         }

         String var23 = var6 > 0 ? " Вижу таблички и рамки (" + var6 + "), буду складывать строго по ним!" : " Буду раскладывать всё аккуратно по категориям!";
         speak(var0, "Запомнил " + var7 + " сундуков рядом!" + var23, "радость", 8, var4);
      }
   }

   public static void requestSmartStashOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var0)) {
         Vec3 var4 = var2 != null ? var2.getEyePosition() : null;
         List var5 = scanChests(var1, var0.blockPosition());
         if (var5.isEmpty()) {
            speak(var0, "Рядом нет сундуков или бочек, некуда складывать вещи!", "вопрос", 7, var4);
         } else {
            boolean var6 = hasStashableBagItems(var0);
            if (!var6 && !var3) {
               var3 = true;
            }

            cancel(var0);
            cancelCompetingForStash(var0);
            if (var0.isPassenger()) {
               var0.stopRiding();
            }

            long var7 = var1.getGameTime();
            BoryaSmartChestHelper.StashJob var9 = new BoryaSmartChestHelper.StashJob();
            var9.reorganizeChests = var3;
            var9.phase = BoryaSmartChestHelper.Phase.PLAN;
            var9.playerUuid = var2 != null ? var2.getUUID() : null;
            var9.startedTick = var7;
            var9.untilTick = var7 + 3600L;
            var9.cachedChests = var5;
            var9.cachedChestsTick = var7;
            ACTIVE_JOBS.put(var0.getUUID(), var9);
            String var10 = var3 && !var6
               ? "В мешке лишнего нет, но сейчас аккуратно разберу и отсортирую сундуки по местам!"
               : "Понял! Сейчас аккуратно разложу вещи по нужным сундукам, всё по полочкам!";
            speak(var0, var10, "радость", 8, var4);
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         BoryaSmartChestHelper.StashJob var2 = ACTIVE_JOBS.get(var0.getUUID());
         if (var2 != null) {
            if (BoryaCombatHelper.isUnavailable(var0) || !var0.isAlive() || var0.isSleeping()) {
               cancel(var0);
            } else if (!BoryaPetHelper.isAnyPetSessionActive(var0) && !CreeperRepairHelper.isRepairing(var0)) {
               long var3 = var1.getGameTime();
               if (var3 >= var2.untilTick) {
                  finishJob(var0, var1, var2);
               } else {
                  if (var0.isPassenger()) {
                     var0.stopRiding();
                  }

                  LivingEntity var5 = var0.getTarget();
                  if (var5 != null && var5.isAlive() && var0.distanceToSqr(var5) <= 25.0) {
                     closeOpenLid(var1, var2);
                  } else {
                     if (var3 >= var2.nextInterruptTick) {
                        var2.nextInterruptTick = var3 + 20L;

                        try {
                           PortalAndDimensionHelper.interruptCompetingTasks(var0);
                        } catch (Throwable var7) {
                        }
                     }

                     if (var2.phase == BoryaSmartChestHelper.Phase.PLAN || var2.cachedChests.isEmpty() || var3 - var2.cachedChestsTick >= 40L) {
                        var2.cachedChests = scanChests(var1, var0.blockPosition());
                        var2.cachedChestsTick = var3;
                     }

                     List var6 = var2.cachedChests;
                     if (var6.isEmpty()) {
                        finishJob(var0, var1, var2);
                     } else {
                        switch (var2.phase) {
                           case PLAN:
                              stepPlan(var0, var1, var3, var2, var6);
                              break;
                           case WALK_CHEST:
                              stepWalkChest(var0, var1, var3, var2);
                              break;
                           case OPEN_AND_ACT:
                              stepOpenAndAct(var0, var1, var3, var2, var6);
                              break;
                           case TIDY_PICKUP:
                              stepTidyPickup(var0, var1, var3, var2);
                              break;
                           case TIDY_DELIVER:
                              stepTidyDeliver(var0, var1, var3, var2);
                        }
                     }
                  }
               }
            } else {
               closeOpenLid(var1, var2);
            }
         }
      }
   }

   private static void stepPlan(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmartChestHelper.StashJob var4, List<BlockPos> var5) {
      closeOpenLid(var1, var4);
      if (!var4.carrying.isEmpty()) {
         returnCarriedItems(var0, var1, var4, null);
      }

      ArrayList var6 = new ArrayList();

      for (BlockPos var8 : var5) {
         if (!var4.unreachableChests.contains(var8)) {
            var6.add(var8);
         }
      }

      if (var6.isEmpty()) {
         finishJob(var0, var1, var4);
      } else {
         List var19 = findStashableBagSlots(var0);
         if (!var19.isEmpty()) {
            Map var20 = buildChestSnapshots(var0, var1, var6);
            LinkedHashMap var9 = new LinkedHashMap();

            for (int var11 : var19) {
               ItemStack var12 = var0.bag().getItem(var11);
               BlockPos var13 = findBestChestFromSnapshots(var12, var20);
               if (var13 != null) {
                  var9.merge(var13, var12.getCount(), Integer::sum);
               }
            }

            BlockPos var24 = null;
            double var26 = -Double.MAX_VALUE;

            for (Entry var14 : var9.entrySet()) {
               double var15 = Math.sqrt(var0.blockPosition().distSqr((Vec3i)var14.getKey()));
               double var17 = ((Integer)var14.getValue()).intValue() * 2.0 - var15;
               if (var17 > var26) {
                  var26 = var17;
                  var24 = (BlockPos)var14.getKey();
               }
            }

            if (var24 != null) {
               var4.targetChest = var24;
               var4.expectingDeposit = true;
               var4.phase = BoryaSmartChestHelper.Phase.WALK_CHEST;
               return;
            }
         }

         if (var4.reorganizeChests) {
            if (!var4.transfersBuilt) {
               var4.transfersBuilt = true;
               buildReorganizeTransfers(var0, var1, var6, var4.transferQueue);
            }

            while (!var4.transferQueue.isEmpty()) {
               BoryaSmartChestHelper.TransferPlan var21 = var4.transferQueue.remove(0);
               if (var21 != null && !var4.unreachableChests.contains(var21.fromChest) && !var4.unreachableChests.contains(var21.toChest)) {
                  var4.activeTransfer = var21;
                  var4.phase = BoryaSmartChestHelper.Phase.TIDY_PICKUP;
                  return;
               }
            }

            for (BlockPos var23 : var6) {
               if (!var4.visitedForSort.contains(var23)) {
                  Container var25 = resolveContainer(var1, var23);
                  if (var25 != null && !var25.isEmpty()) {
                     var4.targetChest = var23;
                     var4.expectingDeposit = false;
                     var4.phase = BoryaSmartChestHelper.Phase.WALK_CHEST;
                     return;
                  }

                  var4.visitedForSort.add(var23);
               }
            }
         }

         finishJob(var0, var1, var4);
      }
   }

   private static void stepWalkChest(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmartChestHelper.StashJob var4) {
      if (var4.targetChest == null) {
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      } else if (moveCloser(var0, var4.targetChest, var2, var4)) {
         var0.stop();
         var0.getNavigation().stop();
         Vec3 var5 = Vec3.atCenterOf(var4.targetChest);
         PortalAndDimensionHelper.facePointSmoothly(var0, var5);

         try {
            var0.eyes().разглядывать(var5, 25);
         } catch (Throwable var7) {
         }

         openLid(var1, var4, var4.targetChest);
         var4.pauseUntilTick = var2 + 8L;
         var4.phase = BoryaSmartChestHelper.Phase.OPEN_AND_ACT;
      }
   }

   private static void stepOpenAndAct(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmartChestHelper.StashJob var4, List<BlockPos> var5) {
      if (var4.targetChest == null) {
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      } else {
         PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var4.targetChest));
         if (var2 >= var4.pauseUntilTick) {
            Container var6 = resolveContainer(var1, var4.targetChest);
            if (var6 != null) {
               ArrayList var7 = new ArrayList();

               for (BlockPos var9 : var5) {
                  if (!var4.unreachableChests.contains(var9)) {
                     var7.add(var9);
                  }
               }

               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               int var11 = depositMatchingBagItemsIntoChest(var0, var1, var4.targetChest, var6, var7);
               var4.depositedItems += var11;
               compactAndSortContainer(var6);
               var4.visitedForSort.add(var4.targetChest);
               var4.organizedChests++;

               try {
                  BoryaSmeltHelper.rememberSortedChest(var0, var1, var4.targetChest, var6);
               } catch (Throwable var10) {
               }

               if (var11 > 0) {
                  var1.playSound(null, var4.targetChest, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.65F, 1.12F);
                  var1.sendParticles(
                     ParticleTypes.HAPPY_VILLAGER,
                     var4.targetChest.getX() + 0.5,
                     var4.targetChest.getY() + 1.1,
                     var4.targetChest.getZ() + 0.5,
                     3,
                     0.25,
                     0.15,
                     0.25,
                     0.02
                  );
               } else if (var4.expectingDeposit && !findStashableBagSlots(var0).isEmpty()) {
                  var4.unreachableChests.add(var4.targetChest);
               }
            } else {
               var4.unreachableChests.add(var4.targetChest);
            }

            closeOpenLid(var1, var4);
            var4.expectingDeposit = false;
            var4.targetChest = null;
            var4.phase = BoryaSmartChestHelper.Phase.PLAN;
         }
      }
   }

   private static void stepTidyPickup(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmartChestHelper.StashJob var4) {
      BoryaSmartChestHelper.TransferPlan var5 = var4.activeTransfer;
      if (var5 == null || var5.fromChest == null || var5.toChest == null) {
         var4.activeTransfer = null;
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      } else if (moveCloser(var0, var5.fromChest, var2, var4)) {
         var0.stop();
         var0.getNavigation().stop();
         PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var5.fromChest));
         BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
         Container var6 = resolveContainer(var1, var5.fromChest);
         if (var6 != null) {
            ItemStack var7 = extractSameItem(var6, var5.sample, var5.maxCount);
            if (!var7.isEmpty()) {
               var4.carrying.add(var7);
               compactAndSortContainer(var6);
               var4.phase = BoryaSmartChestHelper.Phase.TIDY_DELIVER;
               return;
            }
         }

         var4.activeTransfer = null;
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      }
   }

   private static void stepTidyDeliver(BoryaEntity var0, ServerLevel var1, long var2, BoryaSmartChestHelper.StashJob var4) {
      BoryaSmartChestHelper.TransferPlan var5 = var4.activeTransfer;
      if (var5 == null || var5.toChest == null || var4.carrying.isEmpty()) {
         var4.activeTransfer = null;
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      } else if (moveCloser(var0, var5.toChest, var2, var4)) {
         var0.stop();
         var0.getNavigation().stop();
         PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var5.toChest));
         BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
         Container var6 = resolveContainer(var1, var5.toChest);
         if (var6 != null) {
            ArrayList var7 = new ArrayList();

            for (ItemStack var9 : var4.carrying) {
               int var10 = var9.getCount();
               ItemStack var11 = insertInto(var6, var9);
               if (var11.getCount() < var10) {
                  var4.movedBetweenChests++;
               }

               if (!var11.isEmpty()) {
                  var7.add(var11);
               }
            }

            var4.carrying.clear();
            if (!var7.isEmpty()) {
               var4.carrying.addAll(var7);
               returnCarriedItems(var0, var1, var4, var5.fromChest);
            }

            compactAndSortContainer(var6);
            var4.visitedForSort.add(var5.toChest);
            var1.playSound(null, var5.toChest, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.65F, 1.15F);
         } else {
            returnCarriedItems(var0, var1, var4, var5.fromChest);
         }

         var4.activeTransfer = null;
         var4.phase = BoryaSmartChestHelper.Phase.PLAN;
      }
   }

   private static void buildReorganizeTransfers(BoryaEntity var0, ServerLevel var1, List<BlockPos> var2, List<BoryaSmartChestHelper.TransferPlan> var3) {
      if (var2.size() >= 2) {
         Map var4 = buildChestSnapshots(var0, var1, var2);
         if (var4.size() >= 2) {
            int var5 = 0;

            for (BoryaSmartChestHelper.ChestSnapshot var7 : var4.values()) {
               if (var5 >= 16) {
                  break;
               }

               BlockPos var8 = var7.canon;
               Container var9 = var7.container;
               if (var9 != null) {
                  for (int var10 = 0; var10 < var9.getContainerSize() && var5 < 16; var10++) {
                     ItemStack var11 = var9.getItem(var10);
                     if (var11 != null && !var11.isEmpty()) {
                        int var12 = scoreChestSnapshot(var7, var11, false);
                        if (var12 != Integer.MIN_VALUE) {
                           BlockPos var13 = null;
                           int var14 = Integer.MIN_VALUE;

                           for (BoryaSmartChestHelper.ChestSnapshot var16 : var4.values()) {
                              int var17 = scoreChestSnapshot(var16, var11, true);
                              if (var17 > var14) {
                                 var14 = var17;
                                 var13 = var16.canon;
                              }
                           }

                           if (var13 != null && !var13.equals(var8) && var14 != Integer.MIN_VALUE && var14 >= var12 + 220) {
                              BoryaSmartChestHelper.TransferPlan var18 = new BoryaSmartChestHelper.TransferPlan();
                              var18.fromChest = var8;
                              var18.toChest = var13;
                              var18.sample = var11.copyWithCount(1);
                              var18.maxCount = var11.getCount();
                              var3.add(var18);
                              var5++;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void finishJob(BoryaEntity var0, ServerLevel var1, BoryaSmartChestHelper.StashJob var2) {
      closeOpenLid(var1, var2);
      BlockPos var3 = var2.activeTransfer != null ? var2.activeTransfer.fromChest : null;
      returnCarriedItems(var0, var1, var2, var3);
      ACTIVE_JOBS.remove(var0.getUUID());

      try {
         var0.stop();
         var0.getNavigation().stop();
      } catch (Throwable var7) {
      }

      Vec3 var4 = null;
      if (var2.playerUuid != null && var1.getEntity(var2.playerUuid) instanceof ServerPlayer var5) {
         var4 = var5.getEyePosition();
      }

      String var8;
      if (var2.depositedItems > 0 && var2.movedBetweenChests > 0) {
         var8 = "Готово! Всё разложил по нужным сундукам и навёл порядок!";
      } else if (var2.depositedItems > 0) {
         var8 = "Готово! Разложил " + var2.depositedItems + " шт. по нужным сундукам, всё лежит аккуратно!";
      } else if (var2.movedBetweenChests > 0 || var2.organizedChests > 0) {
         var8 = "Навёл порядок в сундуках! Всё сложил аккуратно по категориям!";
      } else if (!var2.unreachableChests.isEmpty()) {
         var8 = "Не смог добраться до сундуков, проход закрыт или слишком далеко!";
      } else {
         var8 = "Проверил сундуки, там и так уже полный порядок!";
      }

      speak(var0, var8, "радость", 8, var4);
   }

   private static boolean isProtectedBoryaGear(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         return var0.is(ItemTags.BEDS)
            || BoryaTaczCompatHelper.isTaczGear(var0)
            || var1 instanceof SwordItem
            || var1 instanceof TieredItem
            || var1 instanceof ArmorItem
            || var1 instanceof BowItem
            || var1 instanceof CrossbowItem
            || var1 instanceof ShieldItem
            || var1 instanceof ElytraItem
            || var1 instanceof ArrowItem
            || var1 instanceof FireworkRocketItem
            || var1 == Items.TRIDENT
            || var1 == Items.MACE
            || var1 == Items.TOTEM_OF_UNDYING
            || var1 == Items.TORCH
            || var1 == Items.WATER_BUCKET
            || var1 == Items.FISHING_ROD
            || var1 == Items.SHEARS
            || var1 == Items.FLINT_AND_STEEL;
      } else {
         return true;
      }
   }

   private static boolean hasStashableBagItems(BoryaEntity var0) {
      return !findStashableBagSlots(var0).isEmpty();
   }

   private static List<Integer> findStashableBagSlots(BoryaEntity var0) {
      ArrayList var1 = new ArrayList();
      if (var0 != null && var0.bag() != null) {
         Container var2 = var0.bag();
         int var3 = AddonBoryaState.mainBagLimit(var2);
         int var4 = 0;

         for (int var5 = 0; var5 < var3; var5++) {
            ItemStack var6 = var2.getItem(var5);
            if (var6 != null && !var6.isEmpty() && !isProtectedBoryaGear(var6)) {
               if (BoryaCookingHelper.isReadyToEatFood(var6)) {
                  var4 += var6.getCount();
                  if (var4 <= 16) {
                     continue;
                  }
               }

               var1.add(var5);
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static int depositMatchingBagItemsIntoChest(BoryaEntity var0, ServerLevel var1, BlockPos var2, Container var3, List<BlockPos> var4) {
      Container var5 = var0.bag();
      int var6 = AddonBoryaState.mainBagLimit(var5);
      int var7 = 0;
      int var8 = 0;
      BlockPos var9 = canonicalPos(var1, var2);
      Map var10 = var4 != null && var4.size() > 1 ? buildChestSnapshots(var0, var1, var4) : null;

      for (int var11 = 0; var11 < var6; var11++) {
         ItemStack var12 = var5.getItem(var11);
         if (var12 != null && !var12.isEmpty() && !isProtectedBoryaGear(var12)) {
            int var13 = var12.getCount();
            if (BoryaCookingHelper.isReadyToEatFood(var12)) {
               int var14 = Math.max(0, 16 - var8);
               int var15 = Math.min(var14, var13);
               var8 += var15;
               var13 -= var15;
               if (var13 <= 0) {
                  continue;
               }
            }

            if (var10 == null || doesItemBelongInChestSnapshot(var9, var12, var10)) {
               ItemStack var17 = var12.copyWithCount(var13);
               ItemStack var18 = insertInto(var3, var17);
               int var16 = var13 - var18.getCount();
               if (var16 > 0) {
                  var12.shrink(var16);
                  if (var12.isEmpty()) {
                     var5.setItem(var11, ItemStack.EMPTY);
                  }

                  var7 += var16;
               }
            }
         }
      }

      if (var7 > 0) {
         var5.setChanged();
         var3.setChanged();
      }

      return var7;
   }

   public static List<BlockPos> scanChests(ServerLevel var0, BlockPos var1) {
      try {
         List var2 = ChestSortLogic.findStorageChests(var0, var1, 22);
         ArrayList var3 = new ArrayList(var2.size());

         for (BlockPos var5 : var2) {
            if (!isChestProtected(var0, var5)) {
               var3.add(var5);
            }
         }

         var3.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)));
         return var3;
      } catch (Throwable var6) {
         return List.of();
      }
   }

   public static BlockPos canonicalPos(ServerLevel var0, BlockPos var1) {
      try {
         BlockPos var2 = ChestSortLogic.canonicalChestPos(var0, var1);
         return var2 != null ? var2.immutable() : var1.immutable();
      } catch (Throwable var3) {
         return var1.immutable();
      }
   }

   public static Container resolveContainer(ServerLevel var0, BlockPos var1) {
      try {
         return ChestSortLogic.resolveContainer(var0, var1);
      } catch (Throwable var3) {
         return null;
      }
   }

   private static boolean canAcceptSome(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
            ItemStack var3 = var0.getItem(var2);
            if (var3.isEmpty()) {
               return true;
            }

            if (ItemStack.isSameItemSameComponents(var3, var1) && var3.getCount() < var3.getMaxStackSize()) {
               return true;
            }
         }

         return false;
      } else {
         return false;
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

   private static boolean moveCloser(BoryaEntity var0, BlockPos var1, long var2, BoryaSmartChestHelper.StashJob var4) {
      if (!(var0.level() instanceof ServerLevel var5 && var1 != null)) {
         return false;
      } else {
         if (CoreBugFixHooks.hasDirectBlockReach(var0, var5, var1, 2.15, 1.55)) {
            var4.stuckTicks = 0;
            var4.noProgressTicks = 0;
            var4.progressTarget = null;
            var4.bestTargetDistSq = Double.MAX_VALUE;
            return true;
         }

         Vec3 var13 = Vec3.atCenterOf(var1);
         if (CoreBugFixHooks.hasLineOfSightToBlock(var0, var5, var1)) {
            PortalAndDimensionHelper.facePointSmoothly(var0, var13);
         }

         long var7 = var0.isInWater() ? 6L : 8L;
         if (var2 - var4.lastMoveTick >= var7 || var0.getNavigation().isDone()) {
            var4.lastMoveTick = var2;
            CoreBugFixHooks.navigateToWorkTarget(var0, var5, var1, 1.12);
         }

         if (!var1.equals(var4.progressTarget)) {
            var4.progressTarget = var1.immutable();
            var4.bestTargetDistSq = var0.distanceToSqr(var13);
            var4.noProgressTicks = 0;
            var4.stuckTicks = 0;
         }

         if (var2 >= var4.nextMoveCheckTick) {
            var4.nextMoveCheckTick = var2 + 20L;
            Vec3 var9 = var0.position();
            double var10 = var9.distanceToSqr(var13);
            if (var10 < var4.bestTargetDistSq - 0.55) {
               var4.bestTargetDistSq = var10;
               var4.noProgressTicks = 0;
            } else {
               var4.noProgressTicks += 20;
            }

            if (var4.lastPos != null && var9.distanceToSqr(var4.lastPos) < 0.09) {
               var4.stuckTicks += 20;
            } else {
               var4.stuckTicks = 0;
            }

            var4.lastPos = var9;
            if (var4.stuckTicks >= 100 || var4.noProgressTicks >= 160) {
               var4.stuckTicks = 0;
               var4.noProgressTicks = 0;
               var4.progressTarget = null;
               var4.bestTargetDistSq = Double.MAX_VALUE;
               var0.stop();
               var0.getNavigation().stop();
               var4.unreachableChests.add(var1);
               var4.visitedForSort.add(var1);
               if (var4.targetChest != null) {
                  var4.unreachableChests.add(var4.targetChest);
                  var4.visitedForSort.add(var4.targetChest);
                  var4.targetChest = null;
               }

               if (!var4.carrying.isEmpty()) {
                  BlockPos var12 = var4.activeTransfer != null ? var4.activeTransfer.fromChest : null;
                  returnCarriedItems(var0, var5, var4, var12);
               }

               var4.activeTransfer = null;
               var4.phase = BoryaSmartChestHelper.Phase.PLAN;
            }
         }

         return false;
      }
   }

   private static void openLid(ServerLevel var0, BoryaSmartChestHelper.StashJob var1, BlockPos var2) {
      closeOpenLid(var0, var1);

      try {
         if (var0 != null && var2 != null && var0.isLoaded(var2)) {
            Box.open(var0, var2);
            var1.openLidPos = var2.immutable();
            var1.openLidDim = var0.dimension();
         }
      } catch (Throwable var4) {
      }
   }

   private static void closeOpenLid(ServerLevel var0, BoryaSmartChestHelper.StashJob var1) {
      if (var1 != null && var1.openLidPos != null) {
         try {
            ServerLevel var2 = var0;
            if (var1.openLidDim != null && var0 != null && var0.getServer() != null && !var0.dimension().equals(var1.openLidDim)) {
               var2 = var0.getServer().method_3847(var1.openLidDim);
            }

            if (var2 != null && var2.isLoaded(var1.openLidPos)) {
               Box.close(var2, var1.openLidPos);
            }
         } catch (Throwable var3) {
         }

         var1.openLidPos = null;
         var1.openLidDim = null;
      }
   }

   private static void cancelCompetingForStash(BoryaEntity var0) {
      try {
         BoryaCookingHelper.cancelCooking(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         CoopHuntHelper.cancelHunt(var0);
         AddonBoryaState.stopOrder(var0);
         GhastAndCommandFixes.cancelSpotAndFollowForExternalOrder(var0);
         var0.stop();
         var0.getNavigation().stop();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
      } catch (Throwable var2) {
      }
   }

   private static boolean containsAny(String var0, String... var1) {
      for (String var5 : var1) {
         if (var0.contains(var5)) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasWholeWord(String var0, String var1) {
      if (var0 != null && !var0.isEmpty() && var1 != null && !var1.isEmpty()) {
         int var2 = 0;
         int var3 = var1.length();

         while ((var2 = var0.indexOf(var1, var2)) >= 0) {
            boolean var4 = var2 == 0 || !Character.isLetter(var0.charAt(var2 - 1));
            int var5 = var2 + var3;
            boolean var6 = var5 >= var0.length() || !Character.isLetter(var0.charAt(var5));
            if (var4 && var6) {
               return true;
            }

            var2 += var3;
         }

         return false;
      } else {
         return false;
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

   public enum Category {
      ORES_METALS("руду и слитки"),
      FOOD("еду"),
      WOOD("дерево"),
      STONE_BLOCKS("строительные блоки"),
      TOOLS_COMBAT("оружие, инструменты и броню"),
      FARM_PLANTS("семена, растения и ферму"),
      REDSTONE("редстоун и механизмы"),
      MOB_LOOT("лут с мобов"),
      FUEL("топливо"),
      MAGIC_BOOKS("книги, зелья и алхимию"),
      NETHER_END("вещи из Ада и Энда"),
      MISC("разное");

      public final String ruLabel;

      Category(String nullxx) {
         this.ruLabel = nullxx;
      }
   }

   private static final class ChestMemory {
      final Set<String> exactItems = ConcurrentHashMap.newKeySet();
      volatile BoryaSmartChestHelper.Category dominantCategory = null;
      volatile long updatedAtTick = 0L;
   }

   private static final class ChestSnapshot {
      BlockPos canon;
      Container container;
      List<ItemStack> frameItems = List.of();
      BoryaSmartChestHelper.Category signCat;
      BoryaSmartChestHelper.ChestMemory mem;
      int totalStacks;
      Set<Item> containedItems = new HashSet<>();
      Set<BoryaSmartChestHelper.Category> containedCats = new HashSet<>();
      BoryaSmartChestHelper.Category liveDom;
      int liveDomCount;
      int distPenalty;
   }

   private enum Phase {
      PLAN,
      WALK_CHEST,
      OPEN_AND_ACT,
      TIDY_PICKUP,
      TIDY_DELIVER;
   }

   private static final class StashJob {
      boolean reorganizeChests;
      boolean transfersBuilt;
      boolean expectingDeposit;
      BoryaSmartChestHelper.Phase phase;
      UUID playerUuid;
      BlockPos targetChest;
      BlockPos openLidPos;
      ResourceKey<Level> openLidDim;
      BoryaSmartChestHelper.TransferPlan activeTransfer;
      final List<ItemStack> carrying = new ArrayList<>();
      final List<BoryaSmartChestHelper.TransferPlan> transferQueue = new ArrayList<>();
      final Set<BlockPos> visitedForSort = new HashSet<>();
      final Set<BlockPos> unreachableChests = new HashSet<>();
      List<BlockPos> cachedChests = List.of();
      long cachedChestsTick = -9999L;
      long nextInterruptTick = 0L;
      long nextMoveCheckTick = 0L;
      long startedTick;
      long untilTick;
      long pauseUntilTick;
      long lastMoveTick;
      int stuckTicks;
      Vec3 lastPos;
      BlockPos progressTarget;
      double bestTargetDistSq = Double.MAX_VALUE;
      int noProgressTicks;
      int depositedItems;
      int organizedChests;
      int movedBetweenChests;
   }

   private static final class TransferPlan {
      BlockPos fromChest;
      BlockPos toChest;
      ItemStack sample;
      int maxCount;
   }
}
