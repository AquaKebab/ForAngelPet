package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import com.boryaaddon.skills.BagArmorRules;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.MinecraftServer;

public final class PiglinBarterHelper {
   private static final Map<UUID, PiglinBarterHelper.BarterState> STATES = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final int MAX_GOLD_PER_SESSION = 64;
   private static final Set<String> USEFUL_LOOT = Set.of(
      "ender_pearl",
      "potion",
      "splash_potion",
      "enchanted_book",
      "iron_boots",
      "obsidian",
      "crying_obsidian",
      "spectral_arrow",
      "string",
      "quartz",
      "iron_nugget",
      "glowstone_dust",
      "fire_charge",
      "soul_sand"
   );
   private static final Set<String> TRASH_LOOT = Set.of("gravel", "blackstone", "leather", "nether_brick");
   private static final String[] TRADE_BULK_LINES = new String[]{
      "Закинул пиглину сразу горсть золота! Посмотрим, чем порадует!",
      "Опа, оптовая сделка пошла! Бросил несколько слитков, жду хороший лут!",
      "На, хрюкай на здоровье! Только без горы гравия, ладно?",
      "Я ему блестяшки — он мне сокровища. Бизнес в Аду кипит!"
   };
   private static final String[] NO_GOLD_ASK_LINES = new String[]{
      "Я бы с радостью поторговал с пиглинами, но золота в мешке нет! Дашь слитки, или мне поискать в сундуках / самому накопать?",
      "Эх, золото закончилось! Подкинешь мне пару слитков — или разрешишь сбегать по сундукам и покопать руду?",
      "Пиглин рядом, а предложить ему нечего... Дашь золота для обмена, или я сам поищу в сундуках и на стенах?"
   };

   private PiglinBarterHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static boolean isBarteringActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      PiglinBarterHelper.BarterState var1 = STATES.get(var0.getUUID());
      return var1 != null && (var1.activeOrder || var1.searchMode != 0);
   }

   public static void stopBarter(BoryaEntity var0, ServerPlayer var1, boolean var2) {
      if (var0 != null) {
         PiglinBarterHelper.BarterState var3 = STATES.get(var0.getUUID());
         if (var3 != null) {
            var3.activeOrder = false;
            var3.searchMode = 0;
            var3.searchTarget = null;
            var3.awaitingGoldPermission = false;
         }

         if (var2) {
            AddonSpeech.speakExact(var0, "Хорошо, заканчиваю торговать с пиглинами!", "спокойно", 3, (String)null, var1 != null ? var1.getEyePosition() : null);
         }
      }
   }

   public static boolean toggleBarter(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (isBarteringActive(var0)) {
         stopBarter(var0, var2, true);
         return true;
      } else {
         return requestBarter(var0, var1, var2);
      }
   }

   public static boolean requestBarter(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null || !var0.isAlive() || var0.погиб() || var0.вОбмороке() || var0.isSleeping()) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
         AddonSpeech.speakExact(
            var0,
            "Я пока не умею торговать с пиглинами... Открой навык «Торговец с пиглинами» в ветке Ад!",
            "вопрос",
            6,
            (String)null,
            var2 != null ? var2.getEyePosition() : null
         );
         return true;
      } else {
         long var3 = var1.getGameTime();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 1800L);
         PiglinBarterHelper.BarterState var5 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PiglinBarterHelper.BarterState());
         var5.activeOrder = true;
         var5.orderUntilTick = var3 + 2400L;
         var5.spentGoldThisSession = 0;
         var5.requesterId = var2 != null ? var2.getUUID() : null;
         checkAndEquipRealGoldArmor(var0, var1, var2, var5, var3, true);
         if (countGoldIngots(var0) <= 0) {
            var5.awaitingGoldPermission = true;
            var5.permissionUntilTick = var3 + 400L;
            var5.nextAskGoldTick = var3 + 500L;
            String var7 = NO_GOLD_ASK_LINES[RNG.nextInt(NO_GOLD_ASK_LINES.length)];
            AddonSpeech.speakExact(var0, var7, "вопрос", 6, (String)null, var2 != null ? var2.getEyePosition() : null);
            return true;
         } else {
            Piglin var6 = findNearestCalmPiglin(var1, var0, 28.0);
            if (var6 == null) {
               AddonSpeech.speakExact(
                  var0,
                  "Золото есть (" + countGoldIngots(var0) + " шт.), я готов меняться! Только рядом ни одного пиглина не вижу.",
                  "вопрос",
                  6,
                  (String)null,
                  var2 != null ? var2.getEyePosition() : null
               );
               return true;
            } else {
               AddonSpeech.speakExact(
                  var0,
                  "О, вижу пиглина! Пойду организую обмен — остановлюсь, когда скажешь или потрачу стак!",
                  "радость",
                  9,
                  (String)null,
                  var6.getEyePosition()
               );
               var0.getNavigation().moveTo(var6, 1.2);
               return true;
            }
         }
      }
   }

   public static void stopBarter(BoryaEntity var0) {
      if (var0 != null) {
         stopBarter(var0, null, false);
      }
   }

   public static boolean tryHandleChat(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || !var0.isAlive() || var0.погиб() || var0.вОбмороке()) {
         return false;
      }

      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      }

      long var4 = var1.getGameTime();
      PiglinBarterHelper.BarterState var6 = STATES.get(var0.getUUID());
      if (var6 != null && var6.awaitingGoldPermission && var4 <= var6.permissionUntilTick) {
         boolean var7 = var3.contains("сундук") || var3.contains("поищи") || var3.contains("возьми");
         boolean var8 = var3.contains("копай") || var3.contains("накопай") || var3.contains("добудь") || var3.contains("руду");
         boolean var9 = var3.equals("да")
            || var3.startsWith("да ")
            || var3.contains("давай")
            || var3.contains("можно")
            || var3.contains("иди")
            || var3.contains("сам")
            || var3.contains("хорошо");
         boolean var10 = var3.equals("нет") || var3.startsWith("нет ") || var3.contains("не надо") || var3.contains("я сам дам");
         if (var10) {
            var6.awaitingGoldPermission = false;
            var6.activeOrder = false;
            AddonSpeech.speakExact(var0, "Понял, тогда жду золотые слитки от тебя!", "радость", 9, (String)null, var2.getEyePosition());
            return true;
         }

         if (var7 || var8 || var9) {
            var6.awaitingGoldPermission = false;
            if (var7) {
               startGoldSearch(var0, var1, var2, var6, 1, var4);
            } else if (var8) {
               startGoldSearch(var0, var1, var2, var6, 2, var4);
            } else if (!startGoldSearch(var0, var1, var2, var6, 1, var4)) {
               startGoldSearch(var0, var1, var2, var6, 2, var4);
            }

            return true;
         }
      }

      if (!var3.contains("хватит торговать") && !var3.contains("стой торговать") && !var3.contains("перестань торговать") && !var3.contains("не торгуй")) {
         boolean var11 = var3.contains("поторгуй")
            || var3.contains("торгуй")
            || var3.contains("бартер")
            || var3.contains("меняйся с пиглин")
            || var3.contains("поменяйся с пиглин")
            || var3.contains("обмен с пиглин")
            || var3.contains("поторгуйся");
         return !var11 ? false : requestBarter(var0, var1, var2);
      } else {
         stopBarter(var0, var2, true);
         return true;
      }
   }

   private static boolean startGoldSearch(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, PiglinBarterHelper.BarterState var3, int var4, long var5) {
      if (var4 == 1) {
         BlockPos var9 = findNearbyChestWithGold(var1, var0.blockPosition(), 18);
         if (var9 != null) {
            var3.searchMode = 1;
            var3.searchTarget = var9;
            var3.searchUntilTick = var5 + 360L;
            AddonSpeech.speakExact(var0, "Отлично, видел тут сундук с золотом! Сейчас сбегаю заберу!", "радость", 9, (String)null, Vec3.atCenterOf(var9));
            Vec3 var10 = CoreBugFixHooks.findAdjacentStandablePos(var0, var9);
            var0.getNavigation().moveTo(var10.x, var10.y, var10.z, 1.2);
            return true;
         } else {
            return false;
         }
      } else {
         BlockPos var7 = findNearbyGoldOre(var1, var0.blockPosition(), 16);
         if (var7 != null) {
            var3.searchMode = 2;
            var3.searchTarget = var7;
            var3.searchUntilTick = var5 + 400L;
            AddonSpeech.speakExact(
               var0, "Есть! Вижу золотую руду неподалёку, сейчас добуду и пойдём торговать!", "радость", 9, (String)null, Vec3.atCenterOf(var7)
            );
            Vec3 var8 = CoreBugFixHooks.findAdjacentStandablePos(var0, var7);
            var0.getNavigation().moveTo(var8.x, var8.y, var8.z, 1.2);
            return true;
         } else {
            AddonSpeech.speakExact(
               var0, "Ни в сундуках, ни в стенах рядом золота не нашёл! Поделишься слитками?", "вопрос", 6, (String)null, var2.getEyePosition()
            );
            return false;
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !ElytraFlightHelper.isFlying(var0)
         )
       {
         PiglinBarterHelper.BarterState var4 = STATES.computeIfAbsent(var0.getUUID(), var0x -> new PiglinBarterHelper.BarterState());
         if (PortalAndDimensionHelper.isNether(var1) && var2 % 32L == 0L) {
            List var5 = var1.getEntitiesOfClass(Piglin.class, var0.getBoundingBox().inflate(20.0), var0x -> var0x.isAlive());
            if (!var5.isEmpty()) {
               ServerPlayer var6 = findNearestPlayer(var1, var0, 24.0);
               checkAndEquipRealGoldArmor(var0, var1, var6, var4, var2, false);
            }
         }

         if (AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
            if (var4.searchMode != 0 && var4.searchTarget != null) {
               if (var2 <= var4.searchUntilTick && var1.isLoaded(var4.searchTarget)) {
                  if (CoreBugFixHooks.hasDirectBlockReach(var0, var1, var4.searchTarget, 2.35, 2.6)) {
                     if (var4.searchMode == 1) {
                        int var26 = takeGoldFromChest(var1, var4.searchTarget, var0);
                        var4.searchMode = 0;
                        var4.searchTarget = null;
                        if (var26 > 0) {
                           AddonSpeech.speakExact(
                              var0,
                              "Забрал " + var26 + " шт. золота из сундука! Теперь можно меняться с пиглинами!",
                              "радость",
                              9,
                              (String)null,
                              (Vec3)null
                           );
                           var4.activeOrder = true;
                           var4.orderUntilTick = var2 + 1800L;
                        }
                     } else if (var4.searchMode == 2) {
                        if (mineGoldOreAt(var1, var4.searchTarget, var0)) {
                           if (countGoldIngots(var0) > 0) {
                              AddonSpeech.speakExact(var0, "Добыл золота и сложил слиток! Пора к пиглинам!", "радость", 9, (String)null, (Vec3)null);
                              var4.activeOrder = true;
                              var4.orderUntilTick = var2 + 1800L;
                           } else {
                              AddonSpeech.speakExact(
                                 var0,
                                 "Добыл золотые самородки/руду — как наберётся на слитки, сразу поторгую с пиглинами!",
                                 "спокойно",
                                 3,
                                 (String)null,
                                 (Vec3)null
                              );
                              var4.activeOrder = false;
                           }
                        }

                        var4.searchMode = 0;
                        var4.searchTarget = null;
                     }
                  } else if (var2 % 16L == 0L) {
                     Vec3 var27 = CoreBugFixHooks.findAdjacentStandablePos(var0, var4.searchTarget);
                     var0.getNavigation().moveTo(var27.x, var27.y, var27.z, 1.2);
                  }

                  return;
               }

               var4.searchMode = 0;
               var4.searchTarget = null;
            }

            if (var4.activeOrder && var2 > var4.orderUntilTick) {
               var4.activeOrder = false;
            } else if (var4.activeOrder) {
               if (var4.spentGoldThisSession >= 64) {
                  var4.activeOrder = false;
                  AddonSpeech.speakExact(
                     var0, "Потратил уже целый стак золота (64 шт.) — заканчиваю торговлю, разбирай добычу!", "радость", 9, "CELEBRATE_HOP", (Vec3)null
                  );
               } else {
                  Piglin var25 = findNearestCalmPiglin(var1, var0, 24.0);
                  if (var25 != null) {
                     int var28 = countGoldIngots(var0);
                     if (var28 <= 0) {
                        if (var2 >= var4.nextAskGoldTick) {
                           var4.nextAskGoldTick = var2 + 500L;
                           var4.awaitingGoldPermission = true;
                           var4.permissionUntilTick = var2 + 400L;
                           var4.activeOrder = false;
                           AddonSpeech.speakExact(
                              var0, NO_GOLD_ASK_LINES[RNG.nextInt(NO_GOLD_ASK_LINES.length)], "вопрос", 6, (String)null, var25.getEyePosition()
                           );
                        }
                     } else {
                        double var7 = var0.distanceToSqr(var25);
                        if (var7 > 18.0) {
                           if (var2 % 12L == 0L) {
                              var0.getNavigation().moveTo(var25, 1.2);
                           }
                        } else {
                           if (!var4.pittedPiglins.contains(var25.getUUID()) && !isInTwoBlockPit(var1, var25.blockPosition())) {
                              if (tryDigSpeedrunnerPit(var1, var0, var25)) {
                                 var4.pittedPiglins.add(var25.getUUID());
                                 if (var4.pittedPiglins.size() > 32) {
                                    var4.pittedPiglins.clear();
                                 }

                                 AddonSpeech.speakExact(
                                    var0,
                                    "Закопал пиглина в яму 2 блока как спидранер — теперь никуда не убежит!",
                                    "радость",
                                    9,
                                    (String)null,
                                    var25.getEyePosition()
                                 );
                              } else {
                                 var4.pittedPiglins.add(var25.getUUID());
                              }
                           }

                           collectAndEvaluateBarterDrops(var1, var0, var25, var4, var2);
                           if (var2 >= var4.nextTradeTick) {
                              List var9 = var1.getEntitiesOfClass(
                                 ItemEntity.class,
                                 var25.getBoundingBox().inflate(3.0),
                                 var0x -> var0x.isAlive() && var0x.getItem().is(Items.GOLD_INGOT)
                              );
                              if (var9.isEmpty()) {
                                 int var10 = 64 - var4.spentGoldThisSession;
                                 int var11 = Math.min(Math.min(6, var28), var10);
                                 if (var11 > 0 && consumeGoldIngots(var0, var11)) {
                                    var4.spentGoldThisSession += var11;
                                    var4.nextTradeTick = var2 + 90L;
                                    PortalAndDimensionHelper.facePointSmoothly(var0, var25.getEyePosition());
                                    Vec3 var12 = var0.getEyePosition();
                                    Vec3 var13 = var25.getEyePosition();
                                    Vec3 var14 = var13.subtract(var12);
                                    double var15 = Math.max(0.1, var14.length());
                                    double var17 = var14.x / var15 * 0.24;
                                    double var19 = 0.16;
                                    double var21 = var14.z / var15 * 0.24;
                                    ItemEntity var23 = new ItemEntity(
                                       var1,
                                       var12.x,
                                       var12.y - 0.2,
                                       var12.z,
                                       new ItemStack(Items.GOLD_INGOT, var11),
                                       var17,
                                       var19,
                                       var21
                                    );
                                    var23.setPickUpDelay(8);
                                    var1.addFreshEntity(var23);
                                    var0.swing(InteractionHand.MAIN_HAND);
                                    var1.sendParticles(
                                       ParticleTypes.HAPPY_VILLAGER, var13.x, var13.y + 0.3, var13.z, 6, 0.25, 0.25, 0.25, 0.02
                                    );
                                    MinecraftServer var24 = var1.getServer();
                                    if (var24 != null) {
                                       AddonSkillsData.get(var24).addXp(var24, AddonBranch.NETHER, 10 + var11 * 2);
                                    }

                                    if (!var0.неДоРазговоров() && var4.spentGoldThisSession == var11) {
                                       AddonSpeech.speakExact(var0, TRADE_BULK_LINES[RNG.nextInt(TRADE_BULK_LINES.length)], "радость", 9, (String)null, var13);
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
      }
   }

   private static void checkAndEquipRealGoldArmor(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, PiglinBarterHelper.BarterState var3, long var4, boolean var6
   ) {
      if (BagArmorRules.tierReady(2)) {
         if (!isWearingAnyGoldArmor(var0)) {
            Container var7 = var0.bag();
            if (var7 != null) {
               int var8 = -1;
               EquipmentSlot var9 = null;
               int var10 = -1;
               boolean var11 = var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA) || ElytraFlightHelper.isFlying(var0);

               for (int var12 = 0; var12 < var7.getContainerSize(); var12++) {
                  ItemStack var13 = var7.getItem(var12);
                  if (!var13.isEmpty()) {
                     EquipmentSlot var14 = goldArmorSlot(var13.getItem());
                     if (var14 != null && (var14 != EquipmentSlot.CHEST || !var11)) {
                        int var15 = var14 == EquipmentSlot.FEET ? 4 : (var14 == EquipmentSlot.HEAD ? 3 : (var14 == EquipmentSlot.LEGS ? 2 : 1));
                        if (var15 > var10) {
                           var10 = var15;
                           var8 = var12;
                           var9 = var14;
                        }
                     }
                  }
               }

               if (var8 >= 0 && var9 != null) {
                  ItemStack var16 = var7.getItem(var8);
                  ItemStack var17 = var0.getItemBySlot(var9);
                  var0.setItemSlot(var9, var16.copy());
                  int var18 = AddonBoryaState.mainBagLimit(var7);
                  if (var17.isEmpty()) {
                     var7.setItem(var8, ItemStack.EMPTY);
                  } else if (var8 >= var18 && !var7.canPlaceItem(var8, var17)) {
                     var7.setItem(var8, ItemStack.EMPTY);
                     AddonBoryaState.stowOrDrop(var0, var17.copy());
                  } else {
                     var7.setItem(var8, var17.copy());
                  }

                  var7.setChanged();
                  AddonSpeech.speakExact(
                     var0,
                     "О, рядом пиглины! Хорошо, что у меня в мешке нашлась золотая броня — надеваю, чтоб не напали!",
                     "радость",
                     9,
                     (String)null,
                     var2 != null ? var2.getEyePosition() : null
                  );
                  var3.nextGoldArmorWarnTick = var4 + 1200L;
                  return;
               }
            }

            if (var6 || var4 >= var3.nextGoldArmorWarnTick) {
               var3.nextGoldArmorWarnTick = var4 + 1200L;
               AddonSpeech.speakExact(
                  var0,
                  "Осторожно, рядом пиглины, а золотой брони у меня нет! Если есть золотые ботинки или шлем — дай мне, а то они злые!",
                  "испуг",
                  5,
                  (String)null,
                  var2 != null ? var2.getEyePosition() : null
               );
            }
         }
      }
   }

   private static boolean isWearingAnyGoldArmor(BoryaEntity var0) {
      for (EquipmentSlot var4 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
         if (goldArmorSlot(var0.getItemBySlot(var4).getItem()) != null) {
            return true;
         }
      }

      return false;
   }

   private static EquipmentSlot goldArmorSlot(Item var0) {
      if (var0 == null) {
         return null;
      }

      return switch (BuiltInRegistries.ITEM.getKey(var0).getPath()) {
         case "golden_helmet" -> EquipmentSlot.HEAD;
         case "golden_chestplate" -> EquipmentSlot.CHEST;
         case "golden_leggings" -> EquipmentSlot.LEGS;
         case "golden_boots" -> EquipmentSlot.FEET;
         default -> null;
      };
   }

   private static boolean isInTwoBlockPit(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         BlockPos[] var2 = new BlockPos[]{var1.north(), var1.south(), var1.east(), var1.west()};

         for (BlockPos var6 : var2) {
            if (var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()) {
               return false;
            }

            if (var0.getBlockState(var6.above()).getCollisionShape(var0, var6.above()).isEmpty()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean tryDigSpeedrunnerPit(ServerLevel var0, BoryaEntity var1, Piglin var2) {
      BlockPos var3 = var2.blockPosition();
      BlockPos var4 = var3.below();
      BlockPos var5 = var4.below();
      BlockPos var6 = var5.below();
      if (isSafeSoftDigBlock(var0, var4) && isSafeSoftDigBlock(var0, var5)) {
         for (ServerPlayer var8 : var0.players()) {
            if (var8 != null && var8.isAlive() && var8.position().distanceToSqr(Vec3.atCenterOf(var3)) <= 6.25) {
               return false;
            }
         }

         for (BlockPos var10 : new BlockPos[]{var4, var5}) {
            for (Direction var12 : Plane.HORIZONTAL) {
               if (!var0.getFluidState(var10.relative(var12)).isEmpty()) {
                  return false;
               }
            }
         }

         if (!var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()
            && var0.getBlockState(var6).getFluidState().isEmpty()
            && var0.getBlockState(var6).getBlock() != Blocks.LAVA) {
            PortalAndDimensionHelper.facePointSmoothly(var1, Vec3.atCenterOf(var4));
            var1.swing(InteractionHand.MAIN_HAND);
            var0.destroyBlock(var4, true);
            var0.destroyBlock(var5, true);
            var2.teleportTo(var5.getX() + 0.5, var5.getY() + 0.05, var5.getZ() + 0.5);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isSafeSoftDigBlock(ServerLevel var0, BlockPos var1) {
      Block var2 = var0.getBlockState(var1).getBlock();
      String var3 = BuiltInRegistries.BLOCK.getKey(var2).getPath();
      return "netherrack".equals(var3)
         || "basalt".equals(var3)
         || "blackstone".equals(var3)
         || "soul_sand".equals(var3)
         || "soul_soil".equals(var3)
         || "gravel".equals(var3)
         || "dirt".equals(var3)
         || "grass_block".equals(var3)
         || "crimson_nylium".equals(var3)
         || "warped_nylium".equals(var3);
   }

   private static void collectAndEvaluateBarterDrops(ServerLevel var0, BoryaEntity var1, Piglin var2, PiglinBarterHelper.BarterState var3, long var4) {
      List var6 = var0.getEntitiesOfClass(
         ItemEntity.class,
         var2.getBoundingBox().inflate(5.0),
         var1x -> {
            if (var1x.isAlive() && !var1x.getItem().isEmpty() && !var1x.getItem().is(Items.GOLD_INGOT) && var1x.tickCount > 14) {
               Entity var2x = var1x.getOwner();
               if (var2x instanceof ServerPlayer) {
                  return false;
               }

               if (var2x != null && var2x.getUUID().equals(var2.getUUID())) {
                  return true;
               }

               String var3x = BuiltInRegistries.ITEM.getKey(var1x.getItem().getItem()).getPath();
               return "ender_pearl".equals(var3x)
                  || "potion".equals(var3x)
                  || "splash_potion".equals(var3x)
                  || "enchanted_book".equals(var3x)
                  || "iron_boots".equals(var3x)
                  || "obsidian".equals(var3x)
                  || "crying_obsidian".equals(var3x)
                  || USEFUL_LOOT.contains(var3x)
                  || TRASH_LOOT.contains(var3x);
            } else {
               return false;
            }
         }
      );
      Container var7 = var1.bag();
      if (var7 != null && !var6.isEmpty()) {
         for (ItemEntity var9 : var6) {
            if (var1.distanceToSqr(var9) <= 20.25) {
               ItemStack var10 = var9.getItem().copy();
               String var11 = BuiltInRegistries.ITEM.getKey(var10.getItem()).getPath();
               if (insertIntoBag(var7, var10)) {
                  var9.discard();
                  if (var4 >= var3.nextLootCommentTick) {
                     var3.nextLootCommentTick = var4 + 90L;
                     if ("ender_pearl".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Ого, эндер-жемчуг выпал!! Вот это шикарный обмен!", "радость", 9, (String)null, var2.getEyePosition());
                     } else if ("potion".equals(var11) || "splash_potion".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Зелье огнестойкости!! В Аду просто бесценно!", "радость", 9, (String)null, var2.getEyePosition());
                     } else if ("enchanted_book".equals(var11) || "iron_boots".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Вау, чары на скорость души! Вот это повезло!", "радость", 9, (String)null, var2.getEyePosition());
                     } else if ("obsidian".equals(var11) || "crying_obsidian".equals(var11)) {
                        AddonSpeech.speakExact(
                           var1, "Обсидиан выпал — пригодится для портала, отличная сделка!", "радость", 9, (String)null, var2.getEyePosition()
                        );
                     } else if (TRASH_LOOT.contains(var11)) {
                        String[] var12 = new String[]{
                           "Мда, опять какой-то мусор подсунул... жадина хрюкающая!",
                           "Гравий и хлам?! Я ему чистое золото дал, а он вот это!",
                           "Фу, бесполезная ерунда... надеюсь, со следующего слитка повезёт лучше!"
                        };
                        AddonSpeech.speakExact(var1, var12[RNG.nextInt(var12.length)], "ворчит", 12, (String)null, var2.getEyePosition());
                     } else if (USEFUL_LOOT.contains(var11)) {
                        AddonSpeech.speakExact(var1, "Неплохой лут! В хозяйстве точно пригодится!", "радость", 9, (String)null, var2.getEyePosition());
                     }
                  }
               }
            }
         }
      }
   }

   private static int countGoldIngots(BoryaEntity var0) {
      int var1 = 0;
      if (!AddonBoryaState.of(var0).holdingVisualProp && var0.getMainHandItem().is(Items.GOLD_INGOT)) {
         var1 += var0.getMainHandItem().getCount();
      }

      if (var0.getOffhandItem().is(Items.GOLD_INGOT)) {
         var1 += var0.getOffhandItem().getCount();
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         int var3 = AddonBoryaState.mainBagLimit(var2);

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = var2.getItem(var4);
            if (var5.is(Items.GOLD_INGOT)) {
               var1 += var5.getCount();
            }
         }
      }

      return var1;
   }

   private static boolean consumeGoldIngots(BoryaEntity var0, int var1) {
      if (countGoldIngots(var0) < var1) {
         return false;
      }

      int var2 = var1;
      Container var3 = var0.bag();
      if (var3 != null) {
         int var4 = AddonBoryaState.mainBagLimit(var3);

         for (int var5 = 0; var5 < var4 && var2 > 0; var5++) {
            ItemStack var6 = var3.getItem(var5);
            if (var6.is(Items.GOLD_INGOT)) {
               int var7 = Math.min(var2, var6.getCount());
               var6.shrink(var7);
               if (var6.isEmpty()) {
                  var3.setItem(var5, ItemStack.EMPTY);
               }

               var2 -= var7;
            }
         }

         var3.setChanged();
      }

      if (var2 > 0 && !AddonBoryaState.of(var0).holdingVisualProp && var0.getMainHandItem().is(Items.GOLD_INGOT)) {
         int var8 = Math.min(var2, var0.getMainHandItem().getCount());
         var0.getMainHandItem().shrink(var8);
         var2 -= var8;
      }

      if (var2 > 0 && var0.getOffhandItem().is(Items.GOLD_INGOT)) {
         int var9 = Math.min(var2, var0.getOffhandItem().getCount());
         var0.getOffhandItem().shrink(var9);
         var2 -= var9;
      }

      return var2 == 0;
   }

   private static boolean insertIntoBag(Container var0, ItemStack var1) {
      int var2 = AddonBoryaState.mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var1) && var4.getCount() + var1.getCount() <= var4.getMaxStackSize()) {
            var4.grow(var1.getCount());
            var0.setChanged();
            return true;
         }
      }

      for (int var5 = 0; var5 < var2; var5++) {
         if (var0.getItem(var5).isEmpty() && var0.canPlaceItem(var5, var1)) {
            var0.setItem(var5, var1);
            var0.setChanged();
            return true;
         }
      }

      return false;
   }

   private static Piglin findNearestCalmPiglin(ServerLevel var0, BoryaEntity var1, double var2) {
      List var4 = var0.getEntitiesOfClass(
         Piglin.class, var1.getBoundingBox().inflate(var2), var1x -> var1x.isAlive() && !var1x.isBaby() && var1x.getTarget() != var1
      );
      Object var5 = null;
      double var6 = Double.MAX_VALUE;

      for (Object var9 : var4) {
         double var10 = var1.distanceToSqr((Entity)var9);
         if (var10 < var6) {
            var6 = var10;
            var5 = var9;
         }
      }

      return (Piglin)var5;
   }

   private static BlockPos findNearbyChestWithGold(ServerLevel var0, BlockPos var1, int var2) {
      int var3 = var1.getX() - var2 >> 4;
      int var4 = var1.getX() + var2 >> 4;
      int var5 = var1.getZ() - var2 >> 4;
      int var6 = var1.getZ() + var2 >> 4;
      int var7 = var2 * var2;
      BlockPos var8 = null;
      double var9 = Double.MAX_VALUE;

      for (int var11 = var3; var11 <= var4; var11++) {
         for (int var12 = var5; var12 <= var6; var12++) {
            LevelChunk var13 = var0.getChunkSource().getChunkNow(var11, var12);
            if (var13 != null) {
               for (BlockEntity var15 : var13.getBlockEntities().values()) {
                  BlockPos var16 = var15.getBlockPos();
                  if (Math.abs(var16.getY() - var1.getY()) <= 4) {
                     double var17 = var16.distSqr(var1);
                     if (!(var17 > var7) && !(var17 >= var9)) {
                        Container var19 = ChestSortLogic.resolveContainer(var0, var16);
                        if (var19 != null) {
                           for (int var20 = 0; var20 < var19.getContainerSize(); var20++) {
                              if (var19.getItem(var20).is(Items.GOLD_INGOT)) {
                                 var9 = var17;
                                 var8 = var16.immutable();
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

      return var8;
   }

   private static int takeGoldFromChest(ServerLevel var0, BlockPos var1, BoryaEntity var2) {
      Container var3 = ChestSortLogic.resolveContainer(var0, var1);
      Container var4 = var2.bag();
      if (var3 != null && var4 != null) {
         int var5 = 0;

         for (int var6 = 0; var6 < var3.getContainerSize() && var5 < 32; var6++) {
            ItemStack var7 = var3.getItem(var6);
            if (var7.is(Items.GOLD_INGOT)) {
               int var8 = Math.min(32 - var5, var7.getCount());
               ItemStack var9 = var7.split(var8);
               if (!insertIntoBag(var4, var9)) {
                  var7.grow(var8);
                  break;
               }

               if (var7.isEmpty()) {
                  var3.setItem(var6, ItemStack.EMPTY);
               }

               var5 += var8;
            }
         }

         var3.setChanged();
         return var5;
      } else {
         return 0;
      }
   }

   private static BlockPos findNearbyGoldOre(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -4; var7 <= 4; var7++) {
            for (int var8 = -var2; var8 <= var2; var8++) {
               BlockPos var9 = var1.offset(var6, var7, var8);
               if (var0.isLoaded(var9)) {
                  Block var10 = var0.getBlockState(var9).getBlock();
                  if (var10 == Blocks.NETHER_GOLD_ORE || var10 == Blocks.GOLD_ORE) {
                     double var11 = var9.distSqr(var1);
                     if (var11 < var4) {
                        var4 = var11;
                        var3 = var9;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static boolean mineGoldOreAt(ServerLevel var0, BlockPos var1, BoryaEntity var2) {
      if (!var0.isLoaded(var1)) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1);
      Block var4 = var3.getBlock();
      if (var4 != Blocks.NETHER_GOLD_ORE && var4 != Blocks.GOLD_ORE) {
         return false;
      }

      boolean var5 = var2.getMainHandItem().getItem() instanceof PickaxeItem && var2.getMainHandItem().isCorrectToolForDrops(var3);
      if (!var5 && var2.bag() != null) {
         for (int var6 = 0; var6 < var2.bag().getContainerSize(); var6++) {
            ItemStack var7 = var2.bag().getItem(var6);
            if (var7.getItem() instanceof PickaxeItem && var7.isCorrectToolForDrops(var3)) {
               var5 = true;
               break;
            }
         }
      }

      if (var5 && TargetedMineLogic.isSafeToMineBlock(var0, var2, var1, var3)) {
         var2.swing(InteractionHand.MAIN_HAND);
         var0.destroyBlock(var1, false, var2);
         var0.playSound((Player)null, var1, SoundEvents.NETHER_GOLD_ORE_BREAK, SoundSource.BLOCKS, 0.85F, 1.0F);
         Container var15 = var2.bag();
         ItemStack var16 = var4 == Blocks.NETHER_GOLD_ORE
            ? new ItemStack(Items.GOLD_NUGGET, 2 + RNG.nextInt(5))
            : new ItemStack(Items.RAW_GOLD, 1);
         if (var15 == null || !insertIntoBag(var15, var16)) {
            var2.spawnAtLocation(var16);
         }

         if (var15 != null) {
            int var8 = AddonBoryaState.mainBagLimit(var15);
            int var9 = 0;

            for (int var10 = 0; var10 < var8; var10++) {
               ItemStack var11 = var15.getItem(var10);
               if (var11.is(Items.GOLD_NUGGET)) {
                  var9 += var11.getCount();
               }
            }

            int var17 = var9 / 9;
            if (var17 > 0) {
               int var18 = var17 * 9;

               for (int var12 = 0; var12 < var8 && var18 > 0; var12++) {
                  ItemStack var13 = var15.getItem(var12);
                  if (var13.is(Items.GOLD_NUGGET)) {
                     int var14 = Math.min(var18, var13.getCount());
                     var13.shrink(var14);
                     if (var13.isEmpty()) {
                        var15.setItem(var12, ItemStack.EMPTY);
                     }

                     var18 -= var14;
                  }
               }

               var15.setChanged();
               ItemStack var19 = new ItemStack(Items.GOLD_INGOT, var17);
               if (!insertIntoBag(var15, var19)) {
                  var2.spawnAtLocation(var19);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (!var8.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var1.distanceToSqr(var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static final class BarterState {
      boolean activeOrder;
      long orderUntilTick;
      int spentGoldThisSession;
      long nextTradeTick;
      long nextAskGoldTick;
      long nextGoldArmorWarnTick;
      long nextLootCommentTick;
      boolean awaitingGoldPermission;
      long permissionUntilTick;
      int searchMode;
      BlockPos searchTarget;
      long searchUntilTick;
      UUID requesterId;
      final Set<UUID> pittedPiglins = ConcurrentHashMap.newKeySet();
   }
}
