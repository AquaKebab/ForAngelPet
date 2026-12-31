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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_4836;
import net.minecraft.class_7923;
import net.minecraft.class_2350.class_2353;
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

      PiglinBarterHelper.BarterState var1 = STATES.get(var0.method_5667());
      return var1 != null && (var1.activeOrder || var1.searchMode != 0);
   }

   public static void stopBarter(BoryaEntity var0, class_3222 var1, boolean var2) {
      if (var0 != null) {
         PiglinBarterHelper.BarterState var3 = STATES.get(var0.method_5667());
         if (var3 != null) {
            var3.activeOrder = false;
            var3.searchMode = 0;
            var3.searchTarget = null;
            var3.awaitingGoldPermission = false;
         }

         if (var2) {
            AddonSpeech.speakExact(var0, "Хорошо, заканчиваю торговать с пиглинами!", "спокойно", 3, (String)null, var1 != null ? var1.method_33571() : null);
         }
      }
   }

   public static boolean toggleBarter(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (isBarteringActive(var0)) {
         stopBarter(var0, var2, true);
         return true;
      } else {
         return requestBarter(var0, var1, var2);
      }
   }

   public static boolean requestBarter(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null || !var0.method_5805() || var0.погиб() || var0.вОбмороке() || var0.method_6113()) {
         return false;
      } else if (!AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
         AddonSpeech.speakExact(
            var0,
            "Я пока не умею торговать с пиглинами... Открой навык «Торговец с пиглинами» в ветке Ад!",
            "вопрос",
            6,
            (String)null,
            var2 != null ? var2.method_33571() : null
         );
         return true;
      } else {
         long var3 = var1.method_8510();
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var3, 1800L);
         PiglinBarterHelper.BarterState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PiglinBarterHelper.BarterState());
         var5.activeOrder = true;
         var5.orderUntilTick = var3 + 2400L;
         var5.spentGoldThisSession = 0;
         var5.requesterId = var2 != null ? var2.method_5667() : null;
         checkAndEquipRealGoldArmor(var0, var1, var2, var5, var3, true);
         if (countGoldIngots(var0) <= 0) {
            var5.awaitingGoldPermission = true;
            var5.permissionUntilTick = var3 + 400L;
            var5.nextAskGoldTick = var3 + 500L;
            String var7 = NO_GOLD_ASK_LINES[RNG.nextInt(NO_GOLD_ASK_LINES.length)];
            AddonSpeech.speakExact(var0, var7, "вопрос", 6, (String)null, var2 != null ? var2.method_33571() : null);
            return true;
         } else {
            class_4836 var6 = findNearestCalmPiglin(var1, var0, 28.0);
            if (var6 == null) {
               AddonSpeech.speakExact(
                  var0,
                  "Золото есть (" + countGoldIngots(var0) + " шт.), я готов меняться! Только рядом ни одного пиглина не вижу.",
                  "вопрос",
                  6,
                  (String)null,
                  var2 != null ? var2.method_33571() : null
               );
               return true;
            } else {
               AddonSpeech.speakExact(
                  var0,
                  "О, вижу пиглина! Пойду организую обмен — остановлюсь, когда скажешь или потрачу стак!",
                  "радость",
                  9,
                  (String)null,
                  var6.method_33571()
               );
               var0.method_5942().method_6335(var6, 1.2);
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

   public static boolean tryHandleChat(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || !var0.method_5805() || var0.погиб() || var0.вОбмороке()) {
         return false;
      }

      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      }

      long var4 = var1.method_8510();
      PiglinBarterHelper.BarterState var6 = STATES.get(var0.method_5667());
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
            AddonSpeech.speakExact(var0, "Понял, тогда жду золотые слитки от тебя!", "радость", 9, (String)null, var2.method_33571());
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

   private static boolean startGoldSearch(BoryaEntity var0, class_3218 var1, class_3222 var2, PiglinBarterHelper.BarterState var3, int var4, long var5) {
      if (var4 == 1) {
         class_2338 var9 = findNearbyChestWithGold(var1, var0.method_24515(), 18);
         if (var9 != null) {
            var3.searchMode = 1;
            var3.searchTarget = var9;
            var3.searchUntilTick = var5 + 360L;
            AddonSpeech.speakExact(var0, "Отлично, видел тут сундук с золотом! Сейчас сбегаю заберу!", "радость", 9, (String)null, class_243.method_24953(var9));
            class_243 var10 = CoreBugFixHooks.findAdjacentStandablePos(var0, var9);
            var0.method_5942().method_6337(var10.field_1352, var10.field_1351, var10.field_1350, 1.2);
            return true;
         } else {
            return false;
         }
      } else {
         class_2338 var7 = findNearbyGoldOre(var1, var0.method_24515(), 16);
         if (var7 != null) {
            var3.searchMode = 2;
            var3.searchTarget = var7;
            var3.searchUntilTick = var5 + 400L;
            AddonSpeech.speakExact(
               var0, "Есть! Вижу золотую руду неподалёку, сейчас добуду и пойдём торговать!", "радость", 9, (String)null, class_243.method_24953(var7)
            );
            class_243 var8 = CoreBugFixHooks.findAdjacentStandablePos(var0, var7);
            var0.method_5942().method_6337(var8.field_1352, var8.field_1351, var8.field_1350, 1.2);
            return true;
         } else {
            AddonSpeech.speakExact(
               var0, "Ни в сундуках, ни в стенах рядом золота не нашёл! Поделишься слитками?", "вопрос", 6, (String)null, var2.method_33571()
            );
            return false;
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113() && !ElytraFlightHelper.isFlying(var0)
         )
       {
         PiglinBarterHelper.BarterState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new PiglinBarterHelper.BarterState());
         if (PortalAndDimensionHelper.isNether(var1) && var2 % 32L == 0L) {
            List var5 = var1.method_8390(class_4836.class, var0.method_5829().method_1014(20.0), var0x -> var0x.method_5805());
            if (!var5.isEmpty()) {
               class_3222 var6 = findNearestPlayer(var1, var0, 24.0);
               checkAndEquipRealGoldArmor(var0, var1, var6, var4, var2, false);
            }
         }

         if (AddonSkillsData.has(AddonSkill.NETHER_PIGLIN_BARTER)) {
            if (var4.searchMode != 0 && var4.searchTarget != null) {
               if (var2 <= var4.searchUntilTick && var1.method_8477(var4.searchTarget)) {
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
                              (class_243)null
                           );
                           var4.activeOrder = true;
                           var4.orderUntilTick = var2 + 1800L;
                        }
                     } else if (var4.searchMode == 2) {
                        if (mineGoldOreAt(var1, var4.searchTarget, var0)) {
                           if (countGoldIngots(var0) > 0) {
                              AddonSpeech.speakExact(var0, "Добыл золота и сложил слиток! Пора к пиглинам!", "радость", 9, (String)null, (class_243)null);
                              var4.activeOrder = true;
                              var4.orderUntilTick = var2 + 1800L;
                           } else {
                              AddonSpeech.speakExact(
                                 var0,
                                 "Добыл золотые самородки/руду — как наберётся на слитки, сразу поторгую с пиглинами!",
                                 "спокойно",
                                 3,
                                 (String)null,
                                 (class_243)null
                              );
                              var4.activeOrder = false;
                           }
                        }

                        var4.searchMode = 0;
                        var4.searchTarget = null;
                     }
                  } else if (var2 % 16L == 0L) {
                     class_243 var27 = CoreBugFixHooks.findAdjacentStandablePos(var0, var4.searchTarget);
                     var0.method_5942().method_6337(var27.field_1352, var27.field_1351, var27.field_1350, 1.2);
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
                     var0, "Потратил уже целый стак золота (64 шт.) — заканчиваю торговлю, разбирай добычу!", "радость", 9, "CELEBRATE_HOP", (class_243)null
                  );
               } else {
                  class_4836 var25 = findNearestCalmPiglin(var1, var0, 24.0);
                  if (var25 != null) {
                     int var28 = countGoldIngots(var0);
                     if (var28 <= 0) {
                        if (var2 >= var4.nextAskGoldTick) {
                           var4.nextAskGoldTick = var2 + 500L;
                           var4.awaitingGoldPermission = true;
                           var4.permissionUntilTick = var2 + 400L;
                           var4.activeOrder = false;
                           AddonSpeech.speakExact(
                              var0, NO_GOLD_ASK_LINES[RNG.nextInt(NO_GOLD_ASK_LINES.length)], "вопрос", 6, (String)null, var25.method_33571()
                           );
                        }
                     } else {
                        double var7 = var0.method_5858(var25);
                        if (var7 > 18.0) {
                           if (var2 % 12L == 0L) {
                              var0.method_5942().method_6335(var25, 1.2);
                           }
                        } else {
                           if (!var4.pittedPiglins.contains(var25.method_5667()) && !isInTwoBlockPit(var1, var25.method_24515())) {
                              if (tryDigSpeedrunnerPit(var1, var0, var25)) {
                                 var4.pittedPiglins.add(var25.method_5667());
                                 if (var4.pittedPiglins.size() > 32) {
                                    var4.pittedPiglins.clear();
                                 }

                                 AddonSpeech.speakExact(
                                    var0,
                                    "Закопал пиглина в яму 2 блока как спидранер — теперь никуда не убежит!",
                                    "радость",
                                    9,
                                    (String)null,
                                    var25.method_33571()
                                 );
                              } else {
                                 var4.pittedPiglins.add(var25.method_5667());
                              }
                           }

                           collectAndEvaluateBarterDrops(var1, var0, var25, var4, var2);
                           if (var2 >= var4.nextTradeTick) {
                              List var9 = var1.method_8390(
                                 class_1542.class,
                                 var25.method_5829().method_1014(3.0),
                                 var0x -> var0x.method_5805() && var0x.method_6983().method_31574(class_1802.field_8695)
                              );
                              if (var9.isEmpty()) {
                                 int var10 = 64 - var4.spentGoldThisSession;
                                 int var11 = Math.min(Math.min(6, var28), var10);
                                 if (var11 > 0 && consumeGoldIngots(var0, var11)) {
                                    var4.spentGoldThisSession += var11;
                                    var4.nextTradeTick = var2 + 90L;
                                    PortalAndDimensionHelper.facePointSmoothly(var0, var25.method_33571());
                                    class_243 var12 = var0.method_33571();
                                    class_243 var13 = var25.method_33571();
                                    class_243 var14 = var13.method_1020(var12);
                                    double var15 = Math.max(0.1, var14.method_1033());
                                    double var17 = var14.field_1352 / var15 * 0.24;
                                    double var19 = 0.16;
                                    double var21 = var14.field_1350 / var15 * 0.24;
                                    class_1542 var23 = new class_1542(
                                       var1,
                                       var12.field_1352,
                                       var12.field_1351 - 0.2,
                                       var12.field_1350,
                                       new class_1799(class_1802.field_8695, var11),
                                       var17,
                                       var19,
                                       var21
                                    );
                                    var23.method_6982(8);
                                    var1.method_8649(var23);
                                    var0.method_6104(class_1268.field_5808);
                                    var1.method_14199(
                                       class_2398.field_11211, var13.field_1352, var13.field_1351 + 0.3, var13.field_1350, 6, 0.25, 0.25, 0.25, 0.02
                                    );
                                    MinecraftServer var24 = var1.method_8503();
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
      BoryaEntity var0, class_3218 var1, class_3222 var2, PiglinBarterHelper.BarterState var3, long var4, boolean var6
   ) {
      if (BagArmorRules.tierReady(2)) {
         if (!isWearingAnyGoldArmor(var0)) {
            class_1263 var7 = var0.bag();
            if (var7 != null) {
               int var8 = -1;
               class_1304 var9 = null;
               int var10 = -1;
               boolean var11 = var0.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) || ElytraFlightHelper.isFlying(var0);

               for (int var12 = 0; var12 < var7.method_5439(); var12++) {
                  class_1799 var13 = var7.method_5438(var12);
                  if (!var13.method_7960()) {
                     class_1304 var14 = goldArmorSlot(var13.method_7909());
                     if (var14 != null && (var14 != class_1304.field_6174 || !var11)) {
                        int var15 = var14 == class_1304.field_6166 ? 4 : (var14 == class_1304.field_6169 ? 3 : (var14 == class_1304.field_6172 ? 2 : 1));
                        if (var15 > var10) {
                           var10 = var15;
                           var8 = var12;
                           var9 = var14;
                        }
                     }
                  }
               }

               if (var8 >= 0 && var9 != null) {
                  class_1799 var16 = var7.method_5438(var8);
                  class_1799 var17 = var0.method_6118(var9);
                  var0.method_5673(var9, var16.method_7972());
                  int var18 = AddonBoryaState.mainBagLimit(var7);
                  if (var17.method_7960()) {
                     var7.method_5447(var8, class_1799.field_8037);
                  } else if (var8 >= var18 && !var7.method_5437(var8, var17)) {
                     var7.method_5447(var8, class_1799.field_8037);
                     AddonBoryaState.stowOrDrop(var0, var17.method_7972());
                  } else {
                     var7.method_5447(var8, var17.method_7972());
                  }

                  var7.method_5431();
                  AddonSpeech.speakExact(
                     var0,
                     "О, рядом пиглины! Хорошо, что у меня в мешке нашлась золотая броня — надеваю, чтоб не напали!",
                     "радость",
                     9,
                     (String)null,
                     var2 != null ? var2.method_33571() : null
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
                  var2 != null ? var2.method_33571() : null
               );
            }
         }
      }
   }

   private static boolean isWearingAnyGoldArmor(BoryaEntity var0) {
      for (class_1304 var4 : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166}) {
         if (goldArmorSlot(var0.method_6118(var4).method_7909()) != null) {
            return true;
         }
      }

      return false;
   }

   private static class_1304 goldArmorSlot(class_1792 var0) {
      if (var0 == null) {
         return null;
      }

      return switch (class_7923.field_41178.method_10221(var0).method_12832()) {
         case "golden_helmet" -> class_1304.field_6169;
         case "golden_chestplate" -> class_1304.field_6174;
         case "golden_leggings" -> class_1304.field_6172;
         case "golden_boots" -> class_1304.field_6166;
         default -> null;
      };
   }

   private static boolean isInTwoBlockPit(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         class_2338[] var2 = new class_2338[]{var1.method_10095(), var1.method_10072(), var1.method_10078(), var1.method_10067()};

         for (class_2338 var6 : var2) {
            if (var0.method_8320(var6).method_26220(var0, var6).method_1110()) {
               return false;
            }

            if (var0.method_8320(var6.method_10084()).method_26220(var0, var6.method_10084()).method_1110()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean tryDigSpeedrunnerPit(class_3218 var0, BoryaEntity var1, class_4836 var2) {
      class_2338 var3 = var2.method_24515();
      class_2338 var4 = var3.method_10074();
      class_2338 var5 = var4.method_10074();
      class_2338 var6 = var5.method_10074();
      if (isSafeSoftDigBlock(var0, var4) && isSafeSoftDigBlock(var0, var5)) {
         for (class_3222 var8 : var0.method_18456()) {
            if (var8 != null && var8.method_5805() && var8.method_19538().method_1025(class_243.method_24953(var3)) <= 6.25) {
               return false;
            }
         }

         for (class_2338 var10 : new class_2338[]{var4, var5}) {
            for (class_2350 var12 : class_2353.field_11062) {
               if (!var0.method_8316(var10.method_10093(var12)).method_15769()) {
                  return false;
               }
            }
         }

         if (!var0.method_8320(var6).method_26220(var0, var6).method_1110()
            && var0.method_8320(var6).method_26227().method_15769()
            && var0.method_8320(var6).method_26204() != class_2246.field_10164) {
            PortalAndDimensionHelper.facePointSmoothly(var1, class_243.method_24953(var4));
            var1.method_6104(class_1268.field_5808);
            var0.method_22352(var4, true);
            var0.method_22352(var5, true);
            var2.method_5859(var5.method_10263() + 0.5, var5.method_10264() + 0.05, var5.method_10260() + 0.5);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isSafeSoftDigBlock(class_3218 var0, class_2338 var1) {
      class_2248 var2 = var0.method_8320(var1).method_26204();
      String var3 = class_7923.field_41175.method_10221(var2).method_12832();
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

   private static void collectAndEvaluateBarterDrops(class_3218 var0, BoryaEntity var1, class_4836 var2, PiglinBarterHelper.BarterState var3, long var4) {
      List var6 = var0.method_8390(
         class_1542.class,
         var2.method_5829().method_1014(5.0),
         var1x -> {
            if (var1x.method_5805() && !var1x.method_6983().method_7960() && !var1x.method_6983().method_31574(class_1802.field_8695) && var1x.field_6012 > 14) {
               class_1297 var2x = var1x.method_24921();
               if (var2x instanceof class_3222) {
                  return false;
               }

               if (var2x != null && var2x.method_5667().equals(var2.method_5667())) {
                  return true;
               }

               String var3x = class_7923.field_41178.method_10221(var1x.method_6983().method_7909()).method_12832();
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
      class_1263 var7 = var1.bag();
      if (var7 != null && !var6.isEmpty()) {
         for (class_1542 var9 : var6) {
            if (var1.method_5858(var9) <= 20.25) {
               class_1799 var10 = var9.method_6983().method_7972();
               String var11 = class_7923.field_41178.method_10221(var10.method_7909()).method_12832();
               if (insertIntoBag(var7, var10)) {
                  var9.method_31472();
                  if (var4 >= var3.nextLootCommentTick) {
                     var3.nextLootCommentTick = var4 + 90L;
                     if ("ender_pearl".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Ого, эндер-жемчуг выпал!! Вот это шикарный обмен!", "радость", 9, (String)null, var2.method_33571());
                     } else if ("potion".equals(var11) || "splash_potion".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Зелье огнестойкости!! В Аду просто бесценно!", "радость", 9, (String)null, var2.method_33571());
                     } else if ("enchanted_book".equals(var11) || "iron_boots".equals(var11)) {
                        AddonSpeech.speakExact(var1, "Вау, чары на скорость души! Вот это повезло!", "радость", 9, (String)null, var2.method_33571());
                     } else if ("obsidian".equals(var11) || "crying_obsidian".equals(var11)) {
                        AddonSpeech.speakExact(
                           var1, "Обсидиан выпал — пригодится для портала, отличная сделка!", "радость", 9, (String)null, var2.method_33571()
                        );
                     } else if (TRASH_LOOT.contains(var11)) {
                        String[] var12 = new String[]{
                           "Мда, опять какой-то мусор подсунул... жадина хрюкающая!",
                           "Гравий и хлам?! Я ему чистое золото дал, а он вот это!",
                           "Фу, бесполезная ерунда... надеюсь, со следующего слитка повезёт лучше!"
                        };
                        AddonSpeech.speakExact(var1, var12[RNG.nextInt(var12.length)], "ворчит", 12, (String)null, var2.method_33571());
                     } else if (USEFUL_LOOT.contains(var11)) {
                        AddonSpeech.speakExact(var1, "Неплохой лут! В хозяйстве точно пригодится!", "радость", 9, (String)null, var2.method_33571());
                     }
                  }
               }
            }
         }
      }
   }

   private static int countGoldIngots(BoryaEntity var0) {
      int var1 = 0;
      if (!AddonBoryaState.of(var0).holdingVisualProp && var0.method_6047().method_31574(class_1802.field_8695)) {
         var1 += var0.method_6047().method_7947();
      }

      if (var0.method_6079().method_31574(class_1802.field_8695)) {
         var1 += var0.method_6079().method_7947();
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         int var3 = AddonBoryaState.mainBagLimit(var2);

         for (int var4 = 0; var4 < var3; var4++) {
            class_1799 var5 = var2.method_5438(var4);
            if (var5.method_31574(class_1802.field_8695)) {
               var1 += var5.method_7947();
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
      class_1263 var3 = var0.bag();
      if (var3 != null) {
         int var4 = AddonBoryaState.mainBagLimit(var3);

         for (int var5 = 0; var5 < var4 && var2 > 0; var5++) {
            class_1799 var6 = var3.method_5438(var5);
            if (var6.method_31574(class_1802.field_8695)) {
               int var7 = Math.min(var2, var6.method_7947());
               var6.method_7934(var7);
               if (var6.method_7960()) {
                  var3.method_5447(var5, class_1799.field_8037);
               }

               var2 -= var7;
            }
         }

         var3.method_5431();
      }

      if (var2 > 0 && !AddonBoryaState.of(var0).holdingVisualProp && var0.method_6047().method_31574(class_1802.field_8695)) {
         int var8 = Math.min(var2, var0.method_6047().method_7947());
         var0.method_6047().method_7934(var8);
         var2 -= var8;
      }

      if (var2 > 0 && var0.method_6079().method_31574(class_1802.field_8695)) {
         int var9 = Math.min(var2, var0.method_6079().method_7947());
         var0.method_6079().method_7934(var9);
         var2 -= var9;
      }

      return var2 == 0;
   }

   private static boolean insertIntoBag(class_1263 var0, class_1799 var1) {
      int var2 = AddonBoryaState.mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && class_1799.method_31577(var4, var1) && var4.method_7947() + var1.method_7947() <= var4.method_7914()) {
            var4.method_7933(var1.method_7947());
            var0.method_5431();
            return true;
         }
      }

      for (int var5 = 0; var5 < var2; var5++) {
         if (var0.method_5438(var5).method_7960() && var0.method_5437(var5, var1)) {
            var0.method_5447(var5, var1);
            var0.method_5431();
            return true;
         }
      }

      return false;
   }

   private static class_4836 findNearestCalmPiglin(class_3218 var0, BoryaEntity var1, double var2) {
      List var4 = var0.method_8390(
         class_4836.class, var1.method_5829().method_1014(var2), var1x -> var1x.method_5805() && !var1x.method_6109() && var1x.method_5968() != var1
      );
      Object var5 = null;
      double var6 = Double.MAX_VALUE;

      for (Object var9 : var4) {
         double var10 = var1.method_5858((class_1297)var9);
         if (var10 < var6) {
            var6 = var10;
            var5 = var9;
         }
      }

      return (class_4836)var5;
   }

   private static class_2338 findNearbyChestWithGold(class_3218 var0, class_2338 var1, int var2) {
      int var3 = var1.method_10263() - var2 >> 4;
      int var4 = var1.method_10263() + var2 >> 4;
      int var5 = var1.method_10260() - var2 >> 4;
      int var6 = var1.method_10260() + var2 >> 4;
      int var7 = var2 * var2;
      class_2338 var8 = null;
      double var9 = Double.MAX_VALUE;

      for (int var11 = var3; var11 <= var4; var11++) {
         for (int var12 = var5; var12 <= var6; var12++) {
            class_2818 var13 = var0.method_14178().method_21730(var11, var12);
            if (var13 != null) {
               for (class_2586 var15 : var13.method_12214().values()) {
                  class_2338 var16 = var15.method_11016();
                  if (Math.abs(var16.method_10264() - var1.method_10264()) <= 4) {
                     double var17 = var16.method_10262(var1);
                     if (!(var17 > var7) && !(var17 >= var9)) {
                        class_1263 var19 = ChestSortLogic.resolveContainer(var0, var16);
                        if (var19 != null) {
                           for (int var20 = 0; var20 < var19.method_5439(); var20++) {
                              if (var19.method_5438(var20).method_31574(class_1802.field_8695)) {
                                 var9 = var17;
                                 var8 = var16.method_10062();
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

   private static int takeGoldFromChest(class_3218 var0, class_2338 var1, BoryaEntity var2) {
      class_1263 var3 = ChestSortLogic.resolveContainer(var0, var1);
      class_1263 var4 = var2.bag();
      if (var3 != null && var4 != null) {
         int var5 = 0;

         for (int var6 = 0; var6 < var3.method_5439() && var5 < 32; var6++) {
            class_1799 var7 = var3.method_5438(var6);
            if (var7.method_31574(class_1802.field_8695)) {
               int var8 = Math.min(32 - var5, var7.method_7947());
               class_1799 var9 = var7.method_7971(var8);
               if (!insertIntoBag(var4, var9)) {
                  var7.method_7933(var8);
                  break;
               }

               if (var7.method_7960()) {
                  var3.method_5447(var6, class_1799.field_8037);
               }

               var5 += var8;
            }
         }

         var3.method_5431();
         return var5;
      } else {
         return 0;
      }
   }

   private static class_2338 findNearbyGoldOre(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -4; var7 <= 4; var7++) {
            for (int var8 = -var2; var8 <= var2; var8++) {
               class_2338 var9 = var1.method_10069(var6, var7, var8);
               if (var0.method_8477(var9)) {
                  class_2248 var10 = var0.method_8320(var9).method_26204();
                  if (var10 == class_2246.field_23077 || var10 == class_2246.field_10571) {
                     double var11 = var9.method_10262(var1);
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

   private static boolean mineGoldOreAt(class_3218 var0, class_2338 var1, BoryaEntity var2) {
      if (!var0.method_8477(var1)) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1);
      class_2248 var4 = var3.method_26204();
      if (var4 != class_2246.field_23077 && var4 != class_2246.field_10571) {
         return false;
      }

      boolean var5 = var2.method_6047().method_7909() instanceof class_1810 && var2.method_6047().method_7951(var3);
      if (!var5 && var2.bag() != null) {
         for (int var6 = 0; var6 < var2.bag().method_5439(); var6++) {
            class_1799 var7 = var2.bag().method_5438(var6);
            if (var7.method_7909() instanceof class_1810 && var7.method_7951(var3)) {
               var5 = true;
               break;
            }
         }
      }

      if (var5 && TargetedMineLogic.isSafeToMineBlock(var0, var2, var1, var3)) {
         var2.method_6104(class_1268.field_5808);
         var0.method_8651(var1, false, var2);
         var0.method_8396((class_1657)null, var1, class_3417.field_24071, class_3419.field_15245, 0.85F, 1.0F);
         class_1263 var15 = var2.bag();
         class_1799 var16 = var4 == class_2246.field_23077
            ? new class_1799(class_1802.field_8397, 2 + RNG.nextInt(5))
            : new class_1799(class_1802.field_33402, 1);
         if (var15 == null || !insertIntoBag(var15, var16)) {
            var2.method_5775(var16);
         }

         if (var15 != null) {
            int var8 = AddonBoryaState.mainBagLimit(var15);
            int var9 = 0;

            for (int var10 = 0; var10 < var8; var10++) {
               class_1799 var11 = var15.method_5438(var10);
               if (var11.method_31574(class_1802.field_8397)) {
                  var9 += var11.method_7947();
               }
            }

            int var17 = var9 / 9;
            if (var17 > 0) {
               int var18 = var17 * 9;

               for (int var12 = 0; var12 < var8 && var18 > 0; var12++) {
                  class_1799 var13 = var15.method_5438(var12);
                  if (var13.method_31574(class_1802.field_8397)) {
                     int var14 = Math.min(var18, var13.method_7947());
                     var13.method_7934(var14);
                     if (var13.method_7960()) {
                        var15.method_5447(var12, class_1799.field_8037);
                     }

                     var18 -= var14;
                  }
               }

               var15.method_5431();
               class_1799 var19 = new class_1799(class_1802.field_8695, var17);
               if (!insertIntoBag(var15, var19)) {
                  var2.method_5775(var19);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var1.method_5858(var8);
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
      class_2338 searchTarget;
      long searchUntilTick;
      UUID requesterId;
      final Set<UUID> pittedPiglins = ConcurrentHashMap.newKeySet();
   }
}
