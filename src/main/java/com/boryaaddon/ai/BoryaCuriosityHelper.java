package com.boryaaddon.ai;

import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;

public final class BoryaCuriosityHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaCuriosityHelper.CuriosityState> STATES = new ConcurrentHashMap<>();
   private static final Set<String> MUNDANE_AMBIENT_BLOCKS = Set.of(
      "air",
      "cave_air",
      "void_air",
      "water",
      "bedrock",
      "stone",
      "cobblestone",
      "deepslate",
      "cobbled_deepslate",
      "granite",
      "diorite",
      "andesite",
      "tuff",
      "calcite",
      "dirt",
      "grass_block",
      "coarse_dirt",
      "rooted_dirt",
      "podzol",
      "mud",
      "clay",
      "sand",
      "red_sand",
      "sandstone",
      "red_sandstone",
      "gravel",
      "netherrack",
      "basalt",
      "smooth_basalt",
      "blackstone",
      "soul_soil",
      "end_stone",
      "snow",
      "snow_block",
      "ice",
      "packed_ice",
      "blue_ice",
      "short_grass",
      "tall_grass",
      "fern",
      "large_fern",
      "dead_bush",
      "seagrass",
      "tall_seagrass",
      "vine",
      "oak_log",
      "oak_leaves",
      "birch_log",
      "birch_leaves",
      "spruce_log",
      "spruce_leaves",
      "jungle_log",
      "jungle_leaves",
      "acacia_log",
      "acacia_leaves",
      "dark_oak_log",
      "dark_oak_leaves",
      "mangrove_log",
      "mangrove_leaves",
      "mangrove_roots",
      "torch",
      "wall_torch"
   );

   private BoryaCuriosityHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3) {
      if (var3 % 5L == 0L) {
         if (var0 != null && var1 != null && var2 != null) {
            if (!BoryaCombatHelper.isUnavailable(var0) && !var0.неДоРазговоров()) {
               if (var0.getTarget() == null
                  && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
                  && !ElytraFlightHelper.isFlying(var0)
                  && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var3)
                  && !PortalAndDimensionHelper.isGuidingToPortal(var0)
                  && !PortalAndDimensionHelper.isEnteringPortal(var0)
                  && !PiglinBarterHelper.isBarteringActive(var0)
                  && !DragonFightHelper.isControllingBorya(var0)
                  && !GhastAndCommandFixes.isWalkingToComeHereSpot(var0)) {
                  BoryaCuriosityHelper.CuriosityState var5 = STATES.computeIfAbsent(var0.getUUID(), var2x -> {
                     BoryaCuriosityHelper.CuriosityState var3x = new BoryaCuriosityHelper.CuriosityState();
                     var3x.nextAmbientBlockTick = var3 + 300L + RNG.nextInt(300);
                     var3x.nextHeldReactionTick = var3 + 160L;
                     return var3x;
                  });
                  double var6 = var0.distanceToSqr(var2);
                  if (var6 <= 30.25 && var0.hasLineOfSight(var2)) {
                     ItemStack var8 = var2.getMainHandItem();
                     if (!var8.isEmpty()) {
                        String var9 = itemPath(var8.getItem());
                        if (var9.equals(var5.lastHeldPath)) {
                           var5.heldStableTicks += 4;
                        } else {
                           var5.lastHeldPath = var9;
                           var5.heldStableTicks = 4;
                        }

                        if (var5.heldStableTicks >= 44 && var3 >= var5.nextHeldReactionTick) {
                           BoryaCuriosityHelper.Reaction var10 = classifyItem(var9, var8);
                           if (var10 != null && !var5.seenKeys.contains(var10.key)) {
                              var5.seenKeys.add(var10.key);
                              var5.heldStableTicks = 0;
                              var5.nextHeldReactionTick = var3 + 800L + RNG.nextInt(500);
                              var5.nextAmbientBlockTick = Math.max(var5.nextAmbientBlockTick, var3 + 600L);
                              speakReaction(var0, var10, var2.getEyePosition());
                              return;
                           }
                        }
                     } else {
                        var5.lastHeldPath = "";
                        var5.heldStableTicks = 0;
                     }
                  } else {
                     var5.heldStableTicks = Math.max(0, var5.heldStableTicks - 4);
                  }

                  if (var3 >= var5.nextAmbientBlockTick && var3 % 40L == 0L && var6 <= 196.0) {
                     if (RNG.nextFloat() > 0.42F) {
                        var5.nextAmbientBlockTick = var3 + 400L + RNG.nextInt(300);
                        return;
                     }

                     if (tryNoticeInterestingNearbyBlock(var0, var1, var5, var3)) {
                        return;
                     }

                     var5.nextAmbientBlockTick = var3 + 500L + RNG.nextInt(400);
                  }
               }
            }
         }
      }
   }

   public static void onGiftGiven(BoryaEntity var0, Player var1, ItemStack var2) {
      if (!BoryaMultiplayerHelper.handleSpecialGiftReaction(var0, var1, var2)) {
         if (var0 != null && var2 != null && !var2.isEmpty()) {
            if (var0.level() instanceof ServerLevel var3) {
               if (!BoryaCombatHelper.isUnavailable(var0)) {
                  long var10 = var3.getGameTime();
                  BoryaCuriosityHelper.CuriosityState var6 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new BoryaCuriosityHelper.CuriosityState());
                  if (var10 >= var6.nextGiftReactionTick) {
                     String var7 = itemPath(var2.getItem());
                     BoryaCuriosityHelper.Reaction var8 = classifyItem(var7, var2);
                     if (var8 != null && !var6.seenKeys.contains(var8.key)) {
                        var6.seenKeys.add(var8.key);
                        var6.nextGiftReactionTick = var10 + 500L;
                        var6.nextHeldReactionTick = Math.max(var6.nextHeldReactionTick, var10 + 600L);
                        var6.nextAmbientBlockTick = Math.max(var6.nextAmbientBlockTick, var10 + 700L);
                        Vec3 var9 = var1 != null ? var1.getEyePosition() : null;
                        speakReaction(var0, var8, var9);
                     }
                  }
               }
            }
         }
      }
   }

   public static void inspectExplicitBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      BoryaInspectDialogueHelper.inspectBlock(var0, var1, var2);
   }

   public static void inspectExplicitItem(BoryaEntity var0, ItemStack var1, Vec3 var2) {
      BoryaInspectDialogueHelper.inspectItem(var0, var1, var2);
   }

   private static boolean tryNoticeInterestingNearbyBlock(BoryaEntity var0, ServerLevel var1, BoryaCuriosityHelper.CuriosityState var2, long var3) {
      BlockPos var5 = var0.blockPosition();
      BlockPos var6 = null;
      BoryaCuriosityHelper.Reaction var7 = null;
      int var8 = -1;

      for (int var9 = -5; var9 <= 5; var9++) {
         for (int var10 = -2; var10 <= 3; var10++) {
            for (int var11 = -5; var11 <= 5; var11++) {
               if (var9 != 0 || var11 != 0 || var10 > 0) {
                  BlockPos var12 = var5.offset(var9, var10, var11);
                  BlockState var13 = var1.getBlockState(var12);
                  if (!var13.isAir()) {
                     Block var14 = var13.getBlock();
                     String var15 = blockPath(var14);
                     if (!MUNDANE_AMBIENT_BLOCKS.contains(var15)) {
                        BoryaCuriosityHelper.Reaction var16 = classifyAmbientBlock(var15, var14, var13);
                        if (var16 != null && !var2.seenKeys.contains(var16.key)) {
                           int var17 = scoreCuriosity(var16.key);
                           if (var17 > var8) {
                              var8 = var17;
                              var6 = var12;
                              var7 = var16;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (var7 != null && var6 != null) {
         var2.seenKeys.add(var7.key);
         var2.nextAmbientBlockTick = var3 + 1600L + RNG.nextInt(1000);
         var2.nextHeldReactionTick = Math.max(var2.nextHeldReactionTick, var3 + 500L);
         Vec3 var18 = Vec3.atCenterOf(var6);
         speakReaction(var0, var7, var18);
         return true;
      } else {
         return false;
      }
   }

   private static void speakReaction(BoryaEntity var0, BoryaCuriosityHelper.Reaction var1, Vec3 var2) {
      String var3 = var1.lines[RNG.nextInt(var1.lines.length)];
      if (var2 != null) {
         var0.eyes().разглядывать(var2, 55);
      }

      var0.eyes().лицоРеплики(var1.trickId, 3.8F);
      AddonSpeech.speakExact(var0, var3, var1.voiceMood, var1.trickId, null, var2);
   }

   private static int scoreCuriosity(String var0) {
      return var0.startsWith("cat:") ? 1 : 5;
   }

   private static String itemPath(Item var0) {
      try {
         return BuiltInRegistries.ITEM.getKey(var0).getPath().toLowerCase(Locale.ROOT);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static String blockPath(Block var0) {
      try {
         return BuiltInRegistries.BLOCK.getKey(var0).getPath().toLowerCase(Locale.ROOT);
      } catch (Throwable var2) {
         return "";
      }
   }

   private static BoryaCuriosityHelper.Reaction classifyAmbientBlock(String var0, Block var1, BlockState var2) {
      BoryaCuriosityHelper.Reaction var3 = matchCurated(var0);
      if (var3 != null) {
         return var3;
      } else if (var0.contains("ore")) {
         return new BoryaCuriosityHelper.Reaction(
            "cat:ore_" + var0,
            "вопрос",
            6,
            new String[]{
               "Ого, смотри какая жила в породе! Интересно, насколько глубоко она идёт?", "О, руда торчит! Блестит красиво, давай запомним это место!"
            }
         );
      } else if (var0.contains("coral")) {
         return new BoryaCuriosityHelper.Reaction(
            "cat:coral",
            "радость",
            6,
            new String[]{"Какие яркие кораллы! Будто целый цветной сад под водой!", "Ого, коралл! На ощупь наверное колючий, но красивый!"}
         );
      } else if (var0.contains("candle")) {
         return new BoryaCuriosityHelper.Reaction(
            "cat:candle",
            "радость",
            4,
            new String[]{"Свечка! Маленькая, а сразу так уютно становится.", "Ух ты, свечка — аккуратно только, чтоб усы не подпалить!"}
         );
      } else if (var0.contains("banner")) {
         return new BoryaCuriosityHelper.Reaction(
            "cat:banner", "вопрос", 3, new String[]{"Ух ты, знамя! Как флаг настоящего лагеря смотрится!", "Классный флаг! Красиво на ветру колышется."}
         );
      } else if (var0.contains("glazed_terracotta")) {
         return new BoryaCuriosityHelper.Reaction(
            "cat:glazed_terracotta",
            "вопрос",
            6,
            new String[]{"Ого, какой узор на плитке! Прям глаза разбегаются разглядывать!", "Ничего себе рисунок на блоке — красиво выложено!"}
         );
      } else if (var2.getLightEmission() >= 12 && !var0.contains("fire") && !var0.contains("torch")) {
         String var4 = safeBlockName(var1);
         return new BoryaCuriosityHelper.Reaction(
            "cat:bright_" + var0,
            "вопрос",
            4,
            new String[]{
               "Ого, «" + var4 + "» так приятно светится! Мне нравится смотреть на свет.",
               "Хм, «" + var4 + "» светит как маленький маячок — здорово придумано!"
            }
         );
      } else {
         return null;
      }
   }

   private static BoryaCuriosityHelper.Reaction classifyItem(String var0, ItemStack var1) {
      if (var0 != null && !var0.isEmpty()) {
         BoryaCuriosityHelper.Reaction var2 = matchCurated(var0);
         if (var2 != null) {
            return var2;
         } else if (var0.contains("smithing_template") || var0.contains("armor_trim")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:armor_trim",
               "вопрос",
               6,
               new String[]{"Ого, шаблон отделки! Это ж броню можно красиво расписать?!", "Ничего себе узор на пластине! Давай потом примерим на броню!"}
            );
         } else if (var0.contains("pottery_sherd")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:pottery_sherd",
               "вопрос",
               3,
               new String[]{
                  "Древний черепок с рисунком! Интересно, кто эту вазу делал сто лет назад...",
                  "Ого, археология! С такими черепками можно целый кувшин собрать!"
               }
            );
         } else if (var0.contains("music_disc")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:music_disc",
               "радость",
               9,
               new String[]{
                  "Пластинка!! Включай скорее, я хочу послушать какая там мелодия!", "Ух ты, музыкальная пластинка! Надеюсь, она не жуткая, а весёлая!"
               }
            );
         } else if (var0.contains("spawn_egg")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:spawn_egg",
               "вопрос",
               6,
               new String[]{"Подожди... это странное разноцветное яйцо?! Кто там внутри сидит?!", "Ого, какое необычное яйцо! Я такое точно впервые вижу!"}
            );
         } else if (var0.contains("potion") || var0.contains("tipped_arrow")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:potion",
               "вопрос",
               8,
               new String[]{
                  "Булькает и светится... это точно можно пить? Выглядит как настоящая алхимия!", "Ого, зелье! Пахнет странно, но наверняка полезная штука!"
               }
            );
         } else if (var0.contains("banner")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:banner", "радость", 3, new String[]{"Красивое знамя! Можно на щит повесить или над входом поставить!", "Ух ты, флаг! Выглядит солидно!"}
            );
         } else if (var0.endsWith("_boat") || var0.endsWith("_raft") || var0.contains("chest_boat")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:boat",
               "радость",
               9,
               new String[]{"О, лодка! Если поплывём — я с тобой, место в корме моё!", "Лодочка! На ней по воде в сто раз быстрее, чем лапы мочить!"}
            );
         } else if (var0.contains("minecart") || var0.contains("rail")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:rail",
               "вопрос",
               8,
               new String[]{"Ого, железная дорога! Покатай меня потом в вагонетке, а?", "Рельсы и вагонетки — вот это уже серьёзная техника!"}
            );
         } else if (var0.endsWith("_sword")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:sword", "радость", 17, new String[]{"Хороший клинок! Блестит остро — монстрам не поздоровится.", "О, меч! Люблю, когда оружие наготове."}
            );
         } else if (var0.endsWith("_pickaxe")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:pickaxe", "спокойно", 3, new String[]{"Добротная кирка! С такой любой камень поддастся.", "О, кирка — чую, намечается поход за ресурсами?"}
            );
         } else if (var0.endsWith("_axe")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:axe", "спокойно", 3, new String[]{"Серьёзный топор! И для леса, и для щита вражеского сгодится.", "Ух, тяжёлый топор! Выглядит надёжно."}
            );
         } else if (var0.endsWith("_shovel")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:shovel",
               "спокойно",
               8,
               new String[]{"Лопата! Песок и гравий с ней в секунду разлетаются.", "О, лопата — что-то копать или ровнять собираешься?"}
            );
         } else if (var0.endsWith("_hoe")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:hoe", "вопрос", 8, new String[]{"Мотыга! Задумал что-то посадить или листву сбивать?", "О, мотыга — тихая, мирная штука."}
            );
         } else if (var0.endsWith("_helmet") || var0.endsWith("_chestplate") || var0.endsWith("_leggings") || var0.endsWith("_boots")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:armor_" + materialOf(var0),
               "спокойно",
               3,
               new String[]{"Крепкая броня! Выглядит надёжно, в такой спокойнее ходить.", "О, доспехи! Хорошая защита никогда лишней не бывает."}
            );
         } else if (var0.contains("wool") || var0.contains("carpet")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:wool",
               "радость",
               4,
               new String[]{"Мягкая шерсть... так и хочется помять лапами и свернуться клубочком!", "О, мягонько! Из этого бы отличный коврик вышел!"}
            );
         } else if (var0.contains("glass")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:glass",
               "вопрос",
               4,
               new String[]{"Ого, стекло — всё насквозь видно, а лапой стукнешь — твёрдое!", "Прозрачное! Главное не врезаться в него с разбегу, хех."}
            );
         } else if (var0.contains("terracotta") || var0.contains("concrete")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:color_block",
               "радость",
               3,
               new String[]{"Какой насыщенный цвет! В постройке будет круто смотреться.", "Красивый строительный блок — яркий и ровный!"}
            );
         } else if (var0.contains("candle")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:candle", "радость", 4, new String[]{"Свечка! Такая маленькая и уютная, прям для вечерних посиделок.", "О, свечка — смотрится мило!"}
            );
         } else if (var0.contains("bed")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:bed",
               "радость",
               4,
               new String[]{"Кровать!! Вот это вещь первой необходимости, поспать я всегда за!", "Мяу, мягкая кровать! Только в Аду её не ставь, ладно?!"}
            );
         } else if (var0.contains("flower")
            || var0.contains("tulip")
            || var0.contains("orchid")
            || var0.contains("poppy")
            || var0.contains("dandelion")
            || var0.contains("cornflower")
            || var0.contains("allium")
            || var0.contains("bluet")
            || var0.contains("daisy")
            || var0.contains("lily")
            || var0.contains("peony")
            || var0.contains("lilac")
            || var0.contains("rose")
            || var0.contains("sunflower")
            || var0.contains("torchflower")
            || var0.contains("pitcher_plant")
            || var0.contains("spore_blossom")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:flower",
               "радость",
               4,
               new String[]{"Какой симпатичный цветочек! *принюхивается* Пахнет свежо!", "О, цветок! Апчхи!.. ой, пыльца в нос попала, но красивый!"}
            );
         } else if (var0.contains("sapling") || var0.contains("propagule")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:sapling",
               "вопрос",
               8,
               new String[]{
                  "Такой крошечный росток, а вырастет из него целое дерево! Удивительно.", "Саженец! Интересно, быстро ли он поднимется, если посадить?"
               }
            );
         } else if (var0.contains("seeds") || var0.equals("wheat") || var0.equals("carrot") || var0.equals("potato") || var0.equals("beetroot")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:crop",
               "вопрос",
               8,
               new String[]{"Семена и урожай! Из мелочи всегда вырастает что-то полезное.", "Хм, выглядит съедобно... ну или хотя бы для посадки годится!"}
            );
         } else if (var0.contains("dye")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:dye",
               "вопрос",
               4,
               new String[]{"Краситель! Осторожно, а то я случайно в него лапой наступлю и стану цветным!", "Яркая краска! Что-нибудь перекрашивать задумал?"}
            );
         } else if (var0.contains("planks")
            || var0.contains("_log")
            || var0.contains("_wood")
            || var0.contains("_door")
            || var0.contains("_trapdoor")
            || var0.contains("_fence")
            || var0.contains("_sign")
            || var0.contains("_stairs")
            || var0.contains("_slab")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:woodwork",
               "спокойно",
               3,
               new String[]{"Дерево пахнет приятно и свежо! Что-то мастерить или строить будем?", "Хороший материал для стройки — люблю, когда всё аккуратно."}
            );
         } else if (var0.contains("stone")
            || var0.contains("brick")
            || var0.contains("deepslate")
            || var0.contains("granite")
            || var0.contains("diorite")
            || var0.contains("andesite")
            || var0.contains("tuff")
            || var0.contains("basalt")
            || var0.contains("cobble")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:stonework",
               "спокойно",
               3,
               new String[]{"Тяжёлый камушек! Но стены из такого крепкие выходят.", "О, камень — классика! Из него полмира держится."}
            );
         } else if (var0.contains("dirt")
            || var0.contains("grass")
            || var0.contains("sand")
            || var0.contains("gravel")
            || var0.contains("mud")
            || var0.contains("clay")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:earth",
               "вопрос",
               3,
               new String[]{
                  "Хм, обычная земля-песок, а ведь без неё никуда не подстроишься!", "Показываешь мне комок земли? Хех, ладно, тоже в хозяйстве сгодится!"
               }
            );
         } else if (var0.contains("coral")) {
            return new BoryaCuriosityHelper.Reaction(
               "cat:coral",
               "радость",
               6,
               new String[]{"Ого, морской коралл! Какой яркий, только без воды он быстро сереет!", "Красивый коралл! Прямо кусочек океана в руке."}
            );
         } else if (var1.get(DataComponents.FOOD) != null) {
            String var4 = safeItemName(var1);
            return new BoryaCuriosityHelper.Reaction(
               "cat:food_" + var0,
               "радость",
               9,
               new String[]{"Ммм, «" + var4 + "»! Выглядит аппетитно, аж живот заурчал!", "О, «" + var4 + "» — вкусно пахнет! В дороге перекус всегда кстати."}
            );
         } else {
            String var3 = safeItemName(var1);
            return var1.getItem() instanceof BlockItem
               ? new BoryaCuriosityHelper.Reaction(
                  "cat:misc_block_" + var0,
                  "вопрос",
                  8,
                  new String[]{
                     "Ого, «" + var3 + "»! Любопытный блок — я его раньше вблизи не разглядывал.",
                     "Интересно, куда ты «" + var3 + "» хочешь применить? Наблюдаю!"
                  }
               )
               : new BoryaCuriosityHelper.Reaction(
                  "cat:misc_item_" + var0,
                  "вопрос",
                  8,
                  new String[]{
                     "Хм, «" + var3 + "»... любопытная вещица! Как она вообще работает?", "Ого, «" + var3 + "»! Первый раз такую штуку вблизи вижу, интересно!"
                  }
               );
         }
      } else {
         return null;
      }
   }

   private static BoryaCuriosityHelper.Reaction matchCurated(String var0) {
      if (var0.contains("diamond")) {
         return new BoryaCuriosityHelper.Reaction(
            "diamond",
            "радость",
            6,
            new String[]{
               "АЛМАЗ!! *глаза расширились* Как он переливается на свету — красота!",
               "Ого, алмазы!! Вот это настоящая находка, береги их!",
               "Сияет так, что даже мне жмуриться хочется! Крутая добыча!"
            }
         );
      } else if (var0.contains("netherite") || var0.contains("ancient_debris")) {
         return new BoryaCuriosityHelper.Reaction(
            "netherite",
            "вопрос",
            6,
            new String[]{
               "Ничего себе, это же незерит?! Тяжеленный и в лаве не горит — легендарная штука!",
               "Древние обломки / незерит!! Вот это сокровище из глубин Ада!"
            }
         );
      } else if (var0.contains("emerald")) {
         return new BoryaCuriosityHelper.Reaction(
            "emerald",
            "радость",
            9,
            new String[]{"Изумруд!! Зелёненький, блестящий — жители за него душу отдадут!", "О, изумруд! Красивый камень, и торговаться с ним выгодно!"}
         );
      } else if (var0.contains("amethyst")) {
         return new BoryaCuriosityHelper.Reaction(
            "amethyst",
            "радость",
            6,
            new String[]{
               "Аметист!! Слышишь, как он нежно звенит, если задеть?! Волшебный кристалл!",
               "Какой фиолетовый блеск! Аметист — один из самых красивых камней тут!"
            }
         );
      } else if (var0.equals("gold_ingot") || var0.equals("raw_gold") || var0.equals("gold_block") || var0.contains("gold_ore")) {
         return new BoryaCuriosityHelper.Reaction(
            "gold",
            "радость",
            4,
            new String[]{"Золото! Блестит мягко и тепло — и пиглины от него без ума!", "О, золотишко! И для яблок, и для сделок в Аду пригодится."}
         );
      } else if (var0.equals("iron_ingot") || var0.equals("raw_iron") || var0.equals("iron_block") || var0.contains("iron_ore")) {
         return new BoryaCuriosityHelper.Reaction(
            "iron",
            "спокойно",
            3,
            new String[]{"Железо — основа основ! Из него хоть броню, хоть щит, хоть ведро.", "О, железо! Надёжный металл, всегда в деле."}
         );
      } else if (var0.contains("copper")) {
         return new BoryaCuriosityHelper.Reaction(
            "copper",
            "вопрос",
            8,
            new String[]{
               "Медь! Забавно, что со временем она зеленеет, будто стареет прямо на глазах.", "О, медь! Тёплый рыжий оттенок, очень необычно выглядит."
            }
         );
      } else if (var0.contains("lapis")) {
         return new BoryaCuriosityHelper.Reaction(
            "lapis",
            "вопрос",
            6,
            new String[]{"Лазурит! Такой глубокий синий цвет — и для чар незаменимая штука!", "О, лазурит! Красивый камень, будто кусочек ночного неба."}
         );
      } else if (var0.equals("redstone") || var0.equals("redstone_block") || var0.contains("redstone_ore")) {
         return new BoryaCuriosityHelper.Reaction(
            "redstone",
            "вопрос",
            8,
            new String[]{
               "Редстоун! Искрится, будто живой! Я до сих пор не до конца понимаю, как эти схемы работают...",
               "Красная пыль! Стоит тронуть — и уже светится. Люблю наблюдать за механизмами!"
            }
         );
      } else if (var0.contains("quartz")) {
         return new BoryaCuriosityHelper.Reaction(
            "quartz",
            "спокойно",
            3,
            new String[]{"Кварц! Такой белый и гладкий, прямо не верится, что он в Аду растёт.", "О, кварц — и для механизмов, и для красивых колонн хорош!"}
         );
      } else if (var0.equals("coal") || var0.equals("charcoal") || var0.contains("coal_ore")) {
         return new BoryaCuriosityHelper.Reaction(
            "coal",
            "спокойно",
            3,
            new String[]{"Уголь! Главный друг факелов и тёплой печки.", "О, уголёк — немного пачкает лапы, зато без него в темноте никак."}
         );
      } else if (var0.equals("elytra")) {
         return new BoryaCuriosityHelper.Reaction(
            "elytra",
            "радость",
            6,
            new String[]{
               "ЭЛИТРЫ!! Настоящие крылья!! Представляю, какой оттуда сверху вид!", "Ого, элитры!! С ними можно летать над облаками, дух захватывает!"
            }
         );
      } else if (var0.equals("dragon_egg")) {
         return new BoryaCuriosityHelper.Reaction(
            "dragon_egg",
            "вопрос",
            6,
            new String[]{
               "ЯЙЦО ДРАКОНА?! Ого... тронешь — а оно вдруг телепортируется! Настоящий трофей!",
               "Ничего себе, яйцо самого Дракона!! Оно будто чуть тёплое на ощупь..."
            }
         );
      } else if (var0.equals("end_crystal")) {
         return new BoryaCuriosityHelper.Reaction(
            "end_crystal",
            "испуг",
            15,
            new String[]{
               "Кристалл Края! Красивый, но аккуратнее с ним — бахнет так, что мало не покажется!",
               "Ох, кристалл... парит в воздухе и гудит. Держимся чуть подальше!"
            }
         );
      } else if (var0.equals("ender_pearl")) {
         return new BoryaCuriosityHelper.Reaction(
            "ender_pearl",
            "вопрос",
            6,
            new String[]{
               "Жемчуг Края! Внутри будто целый космос крутится — кинешь и рраз, уже там!",
               "Любопытная штука этот жемчуг... только приземляться после него больновато."
            }
         );
      } else if (var0.equals("ender_eye")) {
         return new BoryaCuriosityHelper.Reaction(
            "ender_eye",
            "вопрос",
            7,
            new String[]{
               "Око Края!! Оно прямо смотрит на меня... или на крепость? Жуть, но круто!", "Ого, Око Края! Оно ведь само знает, где спрятан портал в Энд!"
            }
         );
      } else if (var0.contains("chorus")) {
         return new BoryaCuriosityHelper.Reaction(
            "chorus",
            "вопрос",
            8,
            new String[]{
               "Хорус! Странное растение из Энда — съешь плод и тебя куда-то перекинет!", "Какой диковинный плод... на вкус, наверное, как фиолетовый воздух."
            }
         );
      } else if (var0.contains("shulker")) {
         return new BoryaCuriosityHelper.Reaction(
            "shulker",
            "радость",
            6,
            new String[]{
               "Шалкер!! Ящик, который можно носить в кармане со всем добром — гениально!", "Ого, шалкеровый ящик! Удобнее сундука ещё ничего не придумали!"
            }
         );
      } else if (var0.equals("totem_of_undying")) {
         return new BoryaCuriosityHelper.Reaction(
            "totem",
            "радость",
            6,
            new String[]{
               "Тотем бессмертия!! С такой штукой в руке и самый страшный бой не страшен!",
               "Ого, золотой тотем! Говорят, он прямо в последний миг спасает жизнь!"
            }
         );
      } else if (var0.equals("trident")) {
         return new BoryaCuriosityHelper.Reaction(
            "trident",
            "радость",
            17,
            new String[]{"Трезубец!! Настоящее оружие морей — блестит мощно!", "Ничего себе, трезубец! В дождь с ним, наверное, вообще как молния!"}
         );
      } else if (var0.equals("mace") || var0.equals("heavy_core")) {
         return new BoryaCuriosityHelper.Reaction(
            "mace",
            "вопрос",
            6,
            new String[]{"Ого, булава / тяжёлое ядро!! С высоты таким ударить — земля задрожит!", "Ничего себе тяжеленная штука!! Вот это мощь!"}
         );
      } else if (var0.equals("breeze_rod") || var0.equals("wind_charge")) {
         return new BoryaCuriosityHelper.Reaction(
            "wind_charge",
            "радость",
            6,
            new String[]{"Заряд ветра! Будто пойманный вихрь в ладони — можно высоко подпрыгнуть!", "Ух ты, штука вихря! Прямо ветерок от неё чувствуется!"}
         );
      } else if (var0.equals("blaze_rod") || var0.equals("blaze_powder")) {
         return new BoryaCuriosityHelper.Reaction(
            "blaze",
            "испуг",
            15,
            new String[]{
               "Огненный стержень! Горячий, аж воздух вокруг дрожит — осторожно с лапами!", "Ого, пылает прямо в руке! Для зелий и Ока Края бесценная вещь."
            }
         );
      } else if (var0.equals("ghast_tear")) {
         return new BoryaCuriosityHelper.Reaction(
            "ghast_tear",
            "вопрос",
            3,
            new String[]{"Слеза гаста... странно, кричит он страшно, а слезинка такая хрустальная.", "Ого, слеза гаста! Редкий трофей из Ада."}
         );
      } else if (var0.contains("wither_skeleton_skull") || var0.contains("wither_rose")) {
         return new BoryaCuriosityHelper.Reaction(
            "wither",
            "испуг",
            16,
            new String[]{
               "Брр, череп визер-скелета... от него прямо холодом и мраком веет!", "Ой-ой, жуткая штука... ты ведь не собираешься Визера прямо тут вызывать?!"
            }
         );
      } else if (var0.equals("nether_star") || var0.equals("beacon")) {
         return new BoryaCuriosityHelper.Reaction(
            "beacon",
            "радость",
            6,
            new String[]{
               "Звезда Незера / Маяк!! Светит аж до самых облаков — невероятно красиво!", "Ого, настоящий маяк!! Рядом с таким чувствуешь себя как супергерой!"
            }
         );
      } else if (var0.equals("conduit") || var0.equals("heart_of_the_sea")) {
         return new BoryaCuriosityHelper.Reaction(
            "conduit",
            "вопрос",
            6,
            new String[]{
               "Сердце моря / Морской источник! Прямо слышно, как океан в нём шумит!", "Ого, такая редкая морская реликвия! С ней под водой дышать можно!"
            }
         );
      } else if (var0.equals("respawn_anchor")) {
         return new BoryaCuriosityHelper.Reaction(
            "respawn_anchor",
            "вопрос",
            15,
            new String[]{
               "Якорь возрождения! В Аду полезный, но в обычном мире лучше по нему не тыкать!", "Ого, светится фиолетовым и гудит... загадочная штука из Ада."
            }
         );
      } else if (var0.equals("lodestone")) {
         return new BoryaCuriosityHelper.Reaction(
            "lodestone",
            "вопрос",
            3,
            new String[]{
               "Магнетит! К нему компас привязать можно, чтоб никогда дорогу не терять — умно!",
               "Хм, магнетит — выглядит спокойно, а компас на него прямо тянет."
            }
         );
      } else if (var0.equals("crying_obsidian")) {
         return new BoryaCuriosityHelper.Reaction(
            "crying_obsidian",
            "вопрос",
            6,
            new String[]{
               "Плачущий обсидиан... фиолетовые капельки светятся, красиво и чуть грустно.", "Смотри, он будто светится изнутри фиолетовым! Необычный камень."
            }
         );
      } else if (var0.equals("obsidian")) {
         return new BoryaCuriosityHelper.Reaction(
            "obsidian",
            "спокойно",
            3,
            new String[]{"Обсидиан! Твёрже камня и не найти — из такого порталы строят.", "Тёмный, гладкий и крепкий как скала. Любопытный камень!"}
         );
      } else if (var0.contains("lava")) {
         return new BoryaCuriosityHelper.Reaction(
            "lava",
            "испуг",
            15,
            new String[]{"Ой, горячо!! Лава — штука красивая, но я лучше на шаг подальше постою!", "Ух, жар от лавы аж до усов доходит! Смотрим под ноги!"}
         );
      } else if (var0.equals("magma_block") || var0.equals("magma_cream")) {
         return new BoryaCuriosityHelper.Reaction(
            "magma",
            "испуг",
            15,
            new String[]{"Магма! Тёплая, но если наступить без приседа — лапки точно припечёт!", "Ого, потрескивает как угли! Осторожнее с ней."}
         );
      } else if (var0.equals("tnt") || var0.equals("tnt_minecart")) {
         return new BoryaCuriosityHelper.Reaction(
            "tnt",
            "испуг",
            15,
            new String[]{"Эй, динамит!! Только спички рядом не чиркай, я ещё жить хочу!", "ТНТ?! *настораживается* Надеюсь, ты знаешь, куда это ставить!"}
         );
      } else if (var0.equals("flint_and_steel") || var0.equals("fire_charge")) {
         return new BoryaCuriosityHelper.Reaction(
            "flint_and_steel",
            "испуг",
            15,
            new String[]{
               "Огниво! Искры летят — главное случайно деревянный пол не поджечь!", "О, огниво — для портала и костра вещь нужная, но с огнём поаккуратнее."
            }
         );
      } else if (var0.contains("sculk_shrieker") || var0.contains("sculk_catalyst") || var0.contains("sculk_sensor")) {
         return new BoryaCuriosityHelper.Reaction(
            "sculk_deep",
            "испуг",
            16,
            new String[]{
               "Тссс!! Это же скалк!! Тише, на цыпочках — вдруг кто-то под землёй услышит!",
               "Брр, жуткий скалк... он прямо реагирует на каждый шаг, аж мурашки!"
            }
         );
      } else if (var0.contains("sculk")) {
         return new BoryaCuriosityHelper.Reaction(
            "sculk",
            "вопрос",
            15,
            new String[]{
               "Скалк... светится как звёздное небо, но выглядит как-то зловеще.", "Странный тёмный мох с огоньками... интересно, откуда он вообще взялся?"
            }
         );
      } else if (var0.contains("trial_spawner") || var0.equals("vault") || var0.equals("spawner")) {
         return new BoryaCuriosityHelper.Reaction(
            "spawner",
            "испуг",
            16,
            new String[]{
               "Ого, спавнер / хранилище испытаний!! Тут точно скучно не будет, держим ухо востро!",
               "Смотри, внутри огонёк крутится! Надо быть начеку рядом с таким!"
            }
         );
      } else if (var0.equals("spyglass")) {
         return new BoryaCuriosityHelper.Reaction(
            "spyglass",
            "радость",
            6,
            new String[]{"Подзорная труба!! Дай потом тоже вдаль посмотреть, а? Интересно же!", "Ого, труба! С ней и за сто блоков всё видно как на ладони!"}
         );
      } else if (var0.equals("compass") || var0.equals("recovery_compass")) {
         return new BoryaCuriosityHelper.Reaction(
            "compass",
            "вопрос",
            8,
            new String[]{"Компас! Стрелка сама крутится — как она вообще знает, куда показывать?!", "О, компас! Хорошая штука, с ним точно не заблудимся."}
         );
      } else if (var0.equals("clock")) {
         return new BoryaCuriosityHelper.Reaction(
            "clock",
            "вопрос",
            3,
            new String[]{
               "Часики! Удобно под землёй — сразу понятно, день там наверху или уже ночь.", "Тик-так... люблю смотреть, как солнышко на циферблате крутится!"
            }
         );
      } else if (var0.contains("map")) {
         return new BoryaCuriosityHelper.Reaction(
            "map",
            "вопрос",
            3,
            new String[]{
               "Карта! Ого, смотри, все реки и поля сверху нарисованы — как птичка смотришь!", "Хм, карта... люблю маршруты разглядывать, куда дальше двинем?"
            }
         );
      } else if (var0.equals("brush")) {
         return new BoryaCuriosityHelper.Reaction(
            "brush",
            "вопрос",
            4,
            new String[]{
               "Кисточка! Такая пушистая — ей песок аккуратно смахивают, да? Щекотно наверное!",
               "О, кисточка для раскопок! Интересно, что в подозрительном песке прячется!"
            }
         );
      } else if (var0.equals("goat_horn")) {
         return new BoryaCuriosityHelper.Reaction(
            "goat_horn",
            "радость",
            6,
            new String[]{
               "Козий рог!! Дунешь — и на всю долину слышно! Только не прямо мне в ухо, ладно?", "Ух ты, рог! Звучит эпично, как сигнал к приключению!"
            }
         );
      } else if (var0.equals("firework_rocket")) {
         return new BoryaCuriosityHelper.Reaction(
            "firework",
            "радость",
            9,
            new String[]{
               "Фейерверк!! Либо праздник устроим, либо в небо с элитрами — оба варианта супер!", "О, ракетки! Яркие, громкие — только не в помещении пускай!"
            }
         );
      } else if (var0.equals("bow") || var0.equals("crossbow")) {
         return new BoryaCuriosityHelper.Reaction(
            "ranged",
            "радость",
            17,
            new String[]{
               "Лук / арбалет! С таким можно врагов снимать ещё до того, как они подойдут!", "Хорошая штука для дальней дистанции — меткого глаза, напарник!"
            }
         );
      } else if (var0.equals("shield")) {
         return new BoryaCuriosityHelper.Reaction(
            "shield",
            "спокойно",
            3,
            new String[]{"Щит — лучший друг против скелетов и криперов! Надёжная вещь.", "Крепкий щит! С ним в ближнем бою намного спокойнее."}
         );
      } else if (var0.equals("fishing_rod")) {
         return new BoryaCuriosityHelper.Reaction(
            "fishing_rod",
            "радость",
            17,
            new String[]{
               "Удочка!! *уши насторожились* Если пойдём к воде — порыбачим вместе, я обожаю рыбу!", "О, удочка! Спокойное дело, да ещё и рыбка на ужин!"
            }
         );
      } else if (var0.equals("name_tag")) {
         return new BoryaCuriosityHelper.Reaction(
            "name_tag", "вопрос", 8, new String[]{"Бирка с именем! Кого-то хочешь назвать и приручить?", "О, бирка! Приятно, когда у зверушки есть своё имя."}
         );
      } else if (var0.equals("lead") || var0.equals("saddle")) {
         return new BoryaCuriosityHelper.Reaction(
            "lead_saddle",
            "вопрос",
            8,
            new String[]{"Поводок / седло! Собираешься кого-то приручить или покататься?", "О, для животных штука! Любопытно, кто нам попадётся."}
         );
      } else if (var0.equals("shears")) {
         return new BoryaCuriosityHelper.Reaction(
            "shears",
            "вопрос",
            4,
            new String[]{
               "Ножницы! Клац-клац — для овечек и кустиков, только мою шерсть не трогай, хех!", "О, ножницы! Удобно и шерсть стричь, и листву целой собирать."
            }
         );
      } else if (var0.equals("axolotl_bucket")) {
         return new BoryaCuriosityHelper.Reaction(
            "axolotl_bucket",
            "радость",
            9,
            new String[]{"АКСОЛОТЛЬ В ВЕДРЕ!! Какой он милый, улыбается прямо из воды!!", "Ой, смотри какая мордочка в ведре! Он просто очаровательный!"}
         );
      } else if (var0.equals("milk_bucket")) {
         return new BoryaCuriosityHelper.Reaction(
            "milk_bucket",
            "радость",
            4,
            new String[]{
               "Ведро молока!! *облизывается* И вкусно, и всякие плохие эффекты снимает!", "Ммм, молочко! Я кот простой — вижу молоко, сразу радуюсь."
            }
         );
      } else if (var0.contains("_bucket")) {
         return new BoryaCuriosityHelper.Reaction(
            "bucket",
            "вопрос",
            3,
            new String[]{"Ведро — самая универсальная штука в мире, чего только туда не нальёшь!", "О, ведро! С водой в руке даже падать не так страшно."}
         );
      } else if (var0.equals("enchanting_table")) {
         return new BoryaCuriosityHelper.Reaction(
            "enchanting_table",
            "вопрос",
            6,
            new String[]{
               "Стол зачарования!! Смотри, книга сама открывается и буквы из полок летят — магия!",
               "Ух ты, зачаровальня! Я могу бесконечно смотреть, как эта книжка в воздухе парит!"
            }
         );
      } else if (var0.equals("bookshelf") || var0.equals("chiseled_bookshelf") || var0.equals("book") || var0.equals("enchanted_book")) {
         return new BoryaCuriosityHelper.Reaction(
            "books",
            "спокойно",
            3,
            new String[]{
               "Книги! Интересно, про что там написано? Наверное, про дальние миры и рецепты.", "О, книжечка! Выглядит умно, надо будет почитать на досуге."
            }
         );
      } else if (var0.equals("brewing_stand")) {
         return new BoryaCuriosityHelper.Reaction(
            "brewing_stand",
            "вопрос",
            8,
            new String[]{"Зельеварка! Бутылочки, пузырьки — прямо настоящая лаборатория!", "Ого, алхимическая стойка! Какие зелья будем варить?"}
         );
      } else if (var0.equals("jukebox")) {
         return new BoryaCuriosityHelper.Reaction(
            "jukebox",
            "радость",
            9,
            new String[]{
               "Проигрыватель!! Если есть пластинка — включай, потанцуем немного!", "О, музыкальный ящик! Люблю, когда вокруг играет хорошая мелодия."
            }
         );
      } else if (var0.equals("note_block")) {
         return new BoryaCuriosityHelper.Reaction(
            "note_block",
            "радость",
            4,
            new String[]{"Нотный блок! Ткнёшь — и он *динь*! Можно целую песенку выложить!", "О, музыкальный блок! Забавно, что от блока снизу звук меняется!"}
         );
      } else if (var0.equals("bell")) {
         return new BoryaCuriosityHelper.Reaction(
            "bell", "радость", 6, new String[]{"Колокол! *динь-дон!* Громкий такой, аж уши закладывает!", "О, золотой колокол! Звенит красиво на всю округу."}
         );
      } else if (var0.contains("anvil")) {
         return new BoryaCuriosityHelper.Reaction(
            "anvil",
            "спокойно",
            3,
            new String[]{
               "Наковальня! Тяжеленная — главное на голову себе не уронить, зато чинит всё!", "О, наковальня — и починить, и имя красивое оружию дать можно."
            }
         );
      } else if (var0.equals("smithing_table")
         || var0.equals("grindstone")
         || var0.equals("stonecutter")
         || var0.equals("loom")
         || var0.equals("cartography_table")
         || var0.equals("lectern")) {
         return new BoryaCuriosityHelper.Reaction(
            "workstation_" + var0,
            "вопрос",
            3,
            new String[]{
               "Классный станок! Люблю, когда есть специальный инструмент под каждое дело.", "О, мастерская штука! Выглядит серьёзно, прямо по-мастерски."
            }
         );
      } else if (var0.equals("campfire") || var0.equals("soul_campfire")) {
         return new BoryaCuriosityHelper.Reaction(
            "campfire",
            "радость",
            4,
            new String[]{"Костёр! Трещит так уютно, тепло от него идёт... красота!", "О, огонёк! У костра и еду пожарить, и просто дух перевести приятно."}
         );
      } else if (var0.equals("lantern") || var0.equals("soul_lantern")) {
         return new BoryaCuriosityHelper.Reaction(
            "lantern",
            "радость",
            4,
            new String[]{"Фонарик! Светит намного красивее и уютнее обычного факела!", "Ух ты, фонарь — такой аккуратный, аж на душу теплеет."}
         );
      } else if (var0.equals("piston")
         || var0.equals("sticky_piston")
         || var0.equals("observer")
         || var0.equals("hopper")
         || var0.equals("dispenser")
         || var0.equals("dropper")
         || var0.equals("repeater")
         || var0.equals("comparator")
         || var0.equals("redstone_lamp")) {
         return new BoryaCuriosityHelper.Reaction(
            "mechanism_" + var0,
            "вопрос",
            8,
            new String[]{
               "Ух ты, механизм! Что-то хитрое из редстоуна задумываешь? Я посмотрю!",
               "Интересная деталька! Как вы вообще эти редстоун-машины в голове держите?!"
            }
         );
      } else if (var0.equals("ender_chest")) {
         return new BoryaCuriosityHelper.Reaction(
            "ender_chest",
            "вопрос",
            6,
            new String[]{
               "Эндер-сундук!! В одном месте положил, а за тысячу блоков достал — вот это фокус!",
               "Ого, сундук Края! Светится загадочно и вещи в нём всегда в безопасности."
            }
         );
      } else if (var0.equals("crafting_table") || var0.equals("furnace") || var0.equals("blast_furnace") || var0.equals("smoker")) {
         return new BoryaCuriosityHelper.Reaction(
            "base_station_" + var0,
            "спокойно",
            3,
            new String[]{"Верстак / печка — с этого всегда начинается уютная стоянка!", "Хорошая штука! Без верстака и печки в этом мире никуда."}
         );
      } else if (var0.equals("chest") || var0.equals("barrel")) {
         return new BoryaCuriosityHelper.Reaction(
            "storage",
            "спокойно",
            3,
            new String[]{"Сундук / бочка! Хорошо, когда для находок есть аккуратное место.", "О, хранилище! Я люблю, когда вещи по полочкам лежат."}
         );
      } else if (var0.equals("painting")) {
         return new BoryaCuriosityHelper.Reaction(
            "painting",
            "радость",
            3,
            new String[]{"Картина! Сразу стену оживляет — интересно, какой сюжет выпадет?", "О, искусство! Уют сразу в два раза выше!"}
         );
      } else if (var0.contains("beehive") || var0.contains("bee_nest") || var0.contains("honey")) {
         return new BoryaCuriosityHelper.Reaction(
            "honey_bee",
            "радость",
            4,
            new String[]{"Мёд и пчёлки! Пахнет сладко-сладко — главное пчёл не злить, ладно?", "Ого, медовое! Липкое, сладкое и жужжащее — но мне нравится!"}
         );
      } else if (var0.contains("sponge")) {
         return new BoryaCuriosityHelper.Reaction(
            "sponge",
            "вопрос",
            6,
            new String[]{
               "Губка!! Ого, она же целую комнату воды за секунду впитывает — вот это фокус!", "Хм, вся в дырочках... смешная штука эта морская губка!"
            }
         );
      } else if (var0.contains("froglight") || var0.equals("sea_lantern") || var0.equals("glowstone") || var0.equals("shroomlight")) {
         return new BoryaCuriosityHelper.Reaction(
            "glow_block",
            "радость",
            6,
            new String[]{"Как красиво светится!! Мягкий, тёплый свет — мне очень нравится!", "Ого, светящийся блок! С таким в любой пещере сразу не страшно."}
         );
      } else if (var0.contains("prismarine")) {
         return new BoryaCuriosityHelper.Reaction(
            "prismarine",
            "вопрос",
            3,
            new String[]{
               "Призмарин! Кажется, он чуть-чуть меняет оттенок на свету — необычный камень!", "Ого, морской камень из подводной крепости! Красивый цвет."
            }
         );
      } else if (var0.equals("turtle_egg") || var0.equals("sniffer_egg")) {
         return new BoryaCuriosityHelper.Reaction(
            "rare_egg",
            "радость",
            4,
            new String[]{
               "Тсс, редкое яйцо!! Не наступаем на него — интересно, кто скоро вылупится!",
               "Ого, какое особенное яйцо! Надо беречь его, чтоб малыш вылупился целым!"
            }
         );
      } else if (var0.equals("cactus") || var0.equals("pointed_dripstone") || var0.equals("sweet_berry_bush")) {
         return new BoryaCuriosityHelper.Reaction(
            "prickly",
            "испуг",
            15,
            new String[]{"Ай, колючее!! Держу лапы и нос подальше от этих иголок!", "Острая штука! Красиво, но обниматься с таким точно не советую."}
         );
      } else if (var0.equals("cobweb")) {
         return new BoryaCuriosityHelper.Reaction(
            "cobweb",
            "испуг",
            14,
            new String[]{"Фу, паутина! Если влипну шерстью — потом полчаса вычёсывать!", "Брр, липкая паутина... где-то рядом явно пауки шуршали."}
         );
      } else if (var0.equals("slime_block") || var0.equals("slime_ball")) {
         return new BoryaCuriosityHelper.Reaction(
            "slime",
            "вопрос",
            4,
            new String[]{"Слизь!! Прыгучая и хлюпает смешно — только к лапам липнет!", "Пружинит как батут!! На таком блоке можно мягко приземляться!"}
         );
      } else if (var0.equals("cake")) {
         return new BoryaCuriosityHelper.Reaction(
            "cake",
            "радость",
            9,
            new String[]{
               "ТОРТ!! *глаза блестят* У нас праздник?! Мне самый маленький кусочек... ну ладно, средний!",
               "Ого, настоящий торт с ягодками! Выглядит невероятно вкусно!"
            }
         );
      } else if (var0.equals("cookie")) {
         return new BoryaCuriosityHelper.Reaction(
            "cookie", "радость", 9, new String[]{"Печенька!! Хрустящая и с шоколадом — отличный перекус!", "Ммм, печенье! Пахнет прямо как из печки!"}
         );
      } else if (var0.equals("enchanted_golden_apple") || var0.equals("golden_apple")) {
         return new BoryaCuriosityHelper.Reaction(
            "golden_apple",
            "радость",
            6,
            new String[]{
               "Золотое яблоко!! Сияет и пахнет победой — держи на самый важный бой!",
               "Ого, золотое яблочко! Как оно хрустит, интересно — как яблоко или как золото?!"
            }
         );
      } else if (var0.equals("sweet_berries") || var0.equals("glow_berries")) {
         return new BoryaCuriosityHelper.Reaction(
            "berries", "радость", 9, new String[]{"Ягодки!! Сладкие, сочные — люблю такие находки!", "О, вкусные ягоды! И светятся / блестят так аппетитно!"}
         );
      } else if (var0.equals("pumpkin") || var0.equals("carved_pumpkin") || var0.equals("jack_o_lantern")) {
         return new BoryaCuriosityHelper.Reaction(
            "pumpkin",
            "радость",
            4,
            new String[]{"Тыква! Смешная рыжая рожица — и от взгляда эндерменов спасает, говорят!", "О, тыковка! Такая яркая, сразу осенним уютом веет."}
         );
      } else if (var0.contains("melon")) {
         return new BoryaCuriosityHelper.Reaction(
            "melon", "радость", 9, new String[]{"Арбуз!! Сочный, прохладный — в жару самое то!", "О, арбузик! Сладкая штука!"}
         );
      } else if (var0.contains("cod") || var0.contains("salmon") || var0.contains("tropical_fish")) {
         return new BoryaCuriosityHelper.Reaction(
            "fish",
            "радость",
            17,
            new String[]{
               "РЫБКА!! *уши встали торчком* Мрр, я ничего не прошу, просто очень внимательно смотрю...", "Ммм, свежая рыба!! Моё самое любимое лакомство!"
            }
         );
      } else if (var0.equals("pufferfish")) {
         return new BoryaCuriosityHelper.Reaction(
            "pufferfish",
            "испуг",
            14,
            new String[]{
               "Ой, иглобрюх!! Надувается как шарик с колючками — есть это точно не надо!", "Фу, ядовитая колючая рыба... но смешная, когда раздувается!"
            }
         );
      } else if (var0.equals("rotten_flesh") || var0.equals("spider_eye") || var0.equals("fermented_spider_eye") || var0.equals("poisonous_potato")) {
         return new BoryaCuriosityHelper.Reaction(
            "gross_food",
            "спокойно",
            14,
            new String[]{
               "Фууу... *морщит нос* Это точно не в мой рацион, даже с голодухи!", "Брр, пахнет так, что усы в трубочку сворачиваются! Убери подальше, хех."
            }
         );
      } else if (var0.contains("cherry")) {
         return new BoryaCuriosityHelper.Reaction(
            "cherry",
            "радость",
            4,
            new String[]{
               "Сакура!! Нежно-розовая, лепестки так красиво кружатся — прямо сказка!", "Какое красивое розовое дерево! Самое уютное место на свете."
            }
         );
      } else if (var0.contains("mushroom")) {
         return new BoryaCuriosityHelper.Reaction(
            "mushroom",
            "вопрос",
            8,
            new String[]{"Грибочек! Из них вкусный суп выходит, только сырыми лучше не хрустеть.", "О, гриб! Любопытно, что они прямо в темноте растут."}
         );
      } else if (var0.contains("moss") || var0.contains("azalea")) {
         return new BoryaCuriosityHelper.Reaction(
            "moss_azalea",
            "радость",
            4,
            new String[]{"Мягкий зелёный мох / азалия! Лапкам по такому ходить одно удовольствие!", "Какая сочная зелень! Прямо как мягкий ковёр из леса."}
         );
      } else if (var0.contains("bamboo")) {
         return new BoryaCuriosityHelper.Reaction(
            "bamboo",
            "вопрос",
            4,
            new String[]{"Бамбук! Растёт вверх с бешеной скоростью — и палки из него выходят!", "О, бамбук! Тонкий, звонкий и высокий-высокий!"}
         );
      } else if (var0.contains("kelp")) {
         return new BoryaCuriosityHelper.Reaction(
            "kelp",
            "вопрос",
            4,
            new String[]{"Водоросли! В воде колышутся как ленточки, а сушёные даже хрустят.", "Хм, мокрая морская трава... но для топлива и перекуса годится!"}
         );
      } else if (var0.equals("bone") || var0.equals("bone_meal")) {
         return new BoryaCuriosityHelper.Reaction(
            "bone",
            "вопрос",
            3,
            new String[]{
               "Косточка / костная мука! Волкам нравится, а растения от неё прямо на глазах растут!",
               "О, кость — полезная штука, если захотим приручить пёсика или ускорить ростки."
            }
         );
      } else if (var0.equals("feather") || var0.equals("string")) {
         return new BoryaCuriosityHelper.Reaction(
            "feather_string",
            "радость",
            4,
            new String[]{
               "Пёрышко / ниточка!! *чуть дёргает лапой* Эх, кошачьи инстинкты просыпаются — так и хочется поиграть!",
               "О, нитка / перо! Полезно для лука и стрел... и немножко хочется потыкать лапой!"
            }
         );
      } else if (var0.equals("egg")) {
         return new BoryaCuriosityHelper.Reaction(
            "egg",
            "вопрос",
            8,
            new String[]{"Яичко! Аккуратнее не разбей — хотя если кинуть, вдруг цыплёнок выскочит?", "О, яйцо — для торта или тыквенного пирога самое то!"}
         );
      } else if (var0.equals("leather")) {
         return new BoryaCuriosityHelper.Reaction(
            "leather", "спокойно", 3, new String[]{"Кожа! Из неё книги, рамки и мешочки хорошие получаются.", "О, кожа — мягкая и прочная штука."}
         );
      } else {
         return !var0.equals("torch") && !var0.equals("soul_torch")
            ? null
            : new BoryaCuriosityHelper.Reaction(
               "torch",
               "спокойно",
               3,
               new String[]{"Факел — главный спаситель от темноты! Всегда приятно видеть огонёк.", "О, факел! С ним и пещера сразу дружелюбнее становится."}
            );
      }
   }

   private static String materialOf(String var0) {
      int var1 = var0.indexOf(95);
      return var1 > 0 ? var0.substring(0, var1) : var0;
   }

   private static String safeItemName(ItemStack var0) {
      try {
         String var1 = var0.getHoverName().getString();
         if (var1 != null && !var1.isBlank()) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return itemPath(var0.getItem()).replace('_', ' ');
   }

   private static String safeBlockName(Block var0) {
      try {
         String var1 = var0.getName().getString();
         if (var1 != null && !var1.isBlank()) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return blockPath(var0).replace('_', ' ');
   }

   private static final class CuriosityState {
      final Set<String> seenKeys = ConcurrentHashMap.newKeySet();
      String lastHeldPath = "";
      int heldStableTicks = 0;
      long nextHeldReactionTick = 0L;
      long nextAmbientBlockTick = 0L;
      long nextGiftReactionTick = 0L;
   }

   private record Reaction(String key, String voiceMood, int trickId, String[] lines) {
   }
}
