package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1282;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1799;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class PlayerEmotionAndReactionsHelper {
   private static final Map<UUID, PlayerEmotionAndReactionsHelper.EmotionState> STATES = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final Map<String, String> NEW_ITEM_REACTIONS = Map.ofEntries(
      Map.entry("diamond", "Ого, настоящий АЛМАЗ?! Как блестит — глаза не оторвать!"),
      Map.entry("netherite_ingot", "Ничего себе, незеритовый слиток!! Выглядит тяжелее наковальни!"),
      Map.entry("netherite_sword", "Ух ты, незеритовый меч!! С таким даже в Аду не страшно!"),
      Map.entry("ancient_debris", "Ого, это же древние обломки!! Вот что я чуял в Аду!"),
      Map.entry("ender_pearl", "Ух, эндер-жемчуг... странно переливается, прямо манит лапкой потрогать!"),
      Map.entry("ender_eye", "Ой, оно на меня смотрит?! Жутковатый глаз, но красивый!"),
      Map.entry("elytra", "ЭЛИТРЫ?! Настоящие крылья!! Я тоже хочу с такими полетать!"),
      Map.entry("totem_of_undying", "Ого, золотой тотем!! Чувствую от него какую-то древнюю магию!"),
      Map.entry("trident", "Вау, трезубец!! Им же и рыбу ловить, и молнией бить можно!"),
      Map.entry("nether_star", "ЗВЕЗДА НЕЗЕРА?! Она светится ярче солнца — невероятно!!"),
      Map.entry("enchanted_golden_apple", "ВАУ!! Зачарованное золотое яблоко!! Береги его как зеницу ока!"),
      Map.entry("golden_apple", "Мм, золотое яблочко! Выглядит одновременно дорого и очень вкусно!"),
      Map.entry("blaze_rod", "Ой, горячая палка ифрита! Держи подальше от моих усов, ладно?"),
      Map.entry("ghast_tear", "Слеза гаста... грустная штучка, зато для зелий полезная!"),
      Map.entry("dragon_egg", "ЭТО ЖЕ ЯЙЦО ДРАКОНА!! Не трогай резко, а то телепортируется!!"),
      Map.entry("dragon_breath", "Фиолетовое дыхание дракона в бутылочке?! Храбро ты его собрал!"),
      Map.entry("shulker_box", "Шалкеровый ящик! Рюкзак внутри рюкзака — гениальная штука!"),
      Map.entry("heart_of_the_sea", "Сердце моря... прямо слышу, как внутри шумит океан!"),
      Map.entry("spyglass", "Подзорная труба! Дашь посмотреть? Вдруг вдали рыбка плавает!"),
      Map.entry("mace", "Ого, булава!! Вот это дубина — криперам точно не поздоровится!"),
      Map.entry("wind_charge", "Заряд ветра?! Выглядит как живой комочек облака!"),
      Map.entry("beacon", "Маяк!! Когда поставим, весь мир наш будет!"),
      Map.entry("crying_obsidian", "Плачущий обсидиан... почему он светится фиолетовыми каплями?"),
      Map.entry("amethyst_shard", "Ой, аметист! Если по нему стукнуть, он так нежно звенит!"),
      Map.entry("diamond_sword", "Ого, алмазный меч! Вот это уже серьёзное оружие!"),
      Map.entry("diamond_pickaxe", "Алмазная кирка! Теперь никакой обсидиан нас не остановит!")
   );
   private static final String[] HIT_ONCE_LINES = new String[]{
      "Ай! Ты чего дерешься?! Надеюсь, это случайно...", "Ой!! Я же свой, не бей меня!", "Мяу, больно! Аккуратнее с руками, пожалуйста!"
   };
   private static final String[] HIT_FEW_LINES = new String[]{
      "Эй, мне правда больно... За что ты меня бьёшь?", "Хватит меня бить, пожалуйста, мне уже обидно...", "Не надо так, я же твой друг... правда неприятно."
   };
   private static final String[] MILD_GRUDGE_LINES = new String[]{
      "Ладно... я немного обиделся. Посижу чуть в сторонке, пока остыну...",
      "Не очень приятно, когда друг долго бьёт... Я всё равно рядом, просто настроение ты мне испортил.",
      "Эх... ладно, не буду ругаться, но мне грустно. Помолчу немного."
   };
   private static final String[] MILD_GRUDGE_SIGH_LINES = new String[]{
      "эх... всё ещё чуть обидно.", "ладно, скоро пройдёт... просто не бей меня больше, ладно?"
   };

   private PlayerEmotionAndReactionsHelper() {
   }

   public static void onBoryaDamaged(BoryaEntity var0, class_3218 var1, class_1282 var2, float var3) {
      if (CoreBugFixHooks.shouldProcessPlayerHitReaction(var0, var1, var2)) {
         if (var0 != null && var1 != null && var2 != null) {
            if (var2.method_5529() instanceof class_3222 var4) {
               long var8 = var1.method_8510();
               PlayerEmotionAndReactionsHelper.EmotionState var7 = STATES.computeIfAbsent(
                  var0.method_5667(), var0x -> new PlayerEmotionAndReactionsHelper.EmotionState()
               );
               if (var8 - var7.lastPlayerHitTick > 700L) {
                  var7.recentPlayerHits = 0;
               }

               var7.lastPlayerHitTick = var8;
               var7.recentPlayerHits++;
               PortalAndDimensionHelper.facePointSmoothly(var0, var4.method_33571());
               if (var7.recentPlayerHits == 1) {
                  var0.eyes().лицоРеплики(5, 3.0F);
                  AddonSpeech.speakExact(var0, HIT_ONCE_LINES[RNG.nextInt(HIT_ONCE_LINES.length)], "обида", 5, null, var4.method_33571());
               } else if (var7.recentPlayerHits <= 3) {
                  var0.eyes().лицоРеплики(12, 4.0F);
                  AddonSpeech.speakExact(var0, HIT_FEW_LINES[RNG.nextInt(HIT_FEW_LINES.length)], "обида", 12, null, var4.method_33571());
               } else {
                  var7.sadUntilTick = var8 + 900L;
                  var7.nextSadSighTick = var8 + 320L;
                  var7.announcedForgiven = false;
                  var0.eyes().лицоРеплики(12, 6.0F);
                  var1.method_14199(class_2398.field_11251, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 5, 0.25, 0.25, 0.25, 0.02);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.55F, 0.8F);
                  AddonSpeech.speakExact(var0, MILD_GRUDGE_LINES[RNG.nextInt(MILD_GRUDGE_LINES.length)], "ворчит", 12, null, var4.method_33571());
               }
            }
         }
      }
   }

   public static boolean tryHandleApology(BoryaEntity var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         PlayerEmotionAndReactionsHelper.EmotionState var3 = STATES.get(var0.method_5667());
         if (var3 != null && (var3.sadUntilTick > 0L || var3.recentPlayerHits != 0)) {
            boolean var4 = var2.contains("прости")
               || var2.contains("извини")
               || var2.contains("сори")
               || var2.contains("случайно")
               || var2.contains("не хотел");
            if (!var4) {
               return false;
            }

            var3.sadUntilTick = 0L;
            var3.recentPlayerHits = 0;
            var3.announcedForgiven = true;
            var0.eyes().лицоРеплики(9, 4.0F);
            AddonSpeech.speakExact(var0, "Ладно, мир! Я уже не обижаюсь — только больше не бей меня, договорились?", "радость", 9, null, var1.method_33571());
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (!CoreBugFixHooks.shouldSkipEntityReactionTick(var0)) {
         BuddyLifeHelper.tick(var0, var1, var2);
         if (var0 != null && var1 != null && var0.method_5805() && !var0.вОбмороке()) {
            PlayerEmotionAndReactionsHelper.EmotionState var4 = STATES.computeIfAbsent(
               var0.method_5667(), var0x -> new PlayerEmotionAndReactionsHelper.EmotionState()
            );
            class_3222 var5 = findNearestPlayer(var1, var0, 14.0);
            if (var4.sadUntilTick > 0L) {
               if (var2 >= var4.sadUntilTick) {
                  var4.sadUntilTick = 0L;
                  var4.recentPlayerHits = 0;
                  if (!var4.announcedForgiven && var5 != null && !var0.неДоРазговоров()) {
                     var4.announcedForgiven = true;
                     var0.eyes().лицоРеплики(3, 3.0F);
                     AddonSpeech.speakExact(
                        var0, "Ладно, я уже остыл и не обижаюсь... Только больше так не делай, хорошо?", "спокойно", 3, null, var5.method_33571()
                     );
                  }
               } else {
                  if (var2 % 40L == 0L) {
                     var0.eyes().лицоРеплики(12, 3.0F);
                  }

                  if (var5 != null && var2 >= var4.nextSadSighTick && !var0.неДоРазговоров()) {
                     var4.nextSadSighTick = var2 + 380L;
                     AddonSpeech.speakExact(var0, MILD_GRUDGE_SIGH_LINES[RNG.nextInt(MILD_GRUDGE_SIGH_LINES.length)], "ворчит", 12, null, null);
                  }
               }
            }

            if (var0.method_5968() == null && !PortalAndDimensionHelper.isEnteringPortal(var0)) {
               if (var2 >= var4.nextNewItemReactTick && !var0.неДоРазговоров()) {
                  var4.nextNewItemReactTick = var2 + 40L;
                  if (var5 != null && var0.method_5858(var5) <= 81.0 && var0.method_6057(var5)) {
                     if (tryReactToItem(var0, var5.method_6047(), var5.method_33571(), var4, var2)) {
                        return;
                     }

                     if (tryReactToItem(var0, var5.method_6079(), var5.method_33571(), var4, var2)) {
                        return;
                     }
                  }

                  for (class_1542 var8 : var1.method_8390(
                     class_1542.class, var0.method_5829().method_1014(7.0), var1x -> var1x.method_5805() && var0.method_6057(var1x)
                  )) {
                     if (tryReactToItem(var0, var8.method_6983(), var8.method_19538(), var4, var2)) {
                        return;
                     }
                  }
               }

               if (var2 >= var4.nextEyeGlanceTick) {
                  var4.nextEyeGlanceTick = var2 + 50L + RNG.nextInt(45);
                  List var9 = var1.method_8390(class_1542.class, var0.method_5829().method_1014(8.0), var1x -> var1x.method_5805() && var0.method_6057(var1x));
                  if (!var9.isEmpty()) {
                     class_1542 var11 = (class_1542)var9.get(RNG.nextInt(var9.size()));
                     var0.eyes().смотреть(var11.method_19538().method_1031(0.0, 0.2, 0.0), false);
                     return;
                  }

                  List var10 = var1.method_8390(class_1429.class, var0.method_5829().method_1014(9.0), var1x -> var1x.method_5805() && var0.method_6057(var1x));
                  if (!var10.isEmpty() && RNG.nextFloat() < 0.55F) {
                     class_1429 var12 = (class_1429)var10.get(RNG.nextInt(var10.size()));
                     var0.eyes().смотреть(var12.method_33571(), false);
                     return;
                  }

                  if (var5 != null && !var5.method_6047().method_7960() && RNG.nextFloat() < 0.45F) {
                     var0.eyes().смотреть(var5.method_33571().method_1031(0.0, -0.35, 0.0), false);
                  }
               }
            }
         }
      }
   }

   private static boolean tryReactToItem(BoryaEntity var0, class_1799 var1, class_243 var2, PlayerEmotionAndReactionsHelper.EmotionState var3, long var4) {
      if (var1 != null && !var1.method_7960()) {
         String var6 = class_7923.field_41178.method_10221(var1.method_7909()).method_12832();
         if (var6 == null) {
            return false;
         }

         String var7 = NEW_ITEM_REACTIONS.get(var6);
         if (var7 == null && var6.startsWith("music_disc_")) {
            var7 = "Ого, пластинка!! Поставим в проигрыватель? Я люблю музыку!";
         }

         if (var7 == null) {
            return false;
         }

         if (!var3.seenItems.add(var6)) {
            return false;
         }

         var3.nextNewItemReactTick = var4 + 220L;
         var0.eyes().смотреть(var2, false);
         var0.eyes().лицоРеплики(9, 4.0F);
         AddonSpeech.speakExact(var0, var7, "радость", 9, null, var2);
         return true;
      } else {
         return false;
      }
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325()) {
            double var9 = var1.method_5858(var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static final class EmotionState {
      final Set<String> seenItems = ConcurrentHashMap.newKeySet();
      long nextEyeGlanceTick;
      long nextNewItemReactTick;
      int recentPlayerHits;
      long lastPlayerHitTick;
      long sadUntilTick;
      long nextSadSighTick;
      boolean announcedForgiven = true;
   }
}
