package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.minecraft.class_11;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2231;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2266;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2504;
import net.minecraft.class_2506;
import net.minecraft.class_2533;
import net.minecraft.class_2560;
import net.minecraft.class_2563;
import net.minecraft.class_2609;
import net.minecraft.class_2619;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_3830;
import net.minecraft.class_3924;
import net.minecraft.class_3965;
import net.minecraft.class_4050;
import net.minecraft.class_7923;
import net.minecraft.class_9;
import net.minecraft.class_9334;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;

public final class BoryaHumanBehaviorHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaHumanBehaviorHelper.HumanState> STATES = new ConcurrentHashMap<>();
   private static final double[] AHEAD_DISTS = new double[]{0.0, 1.0, 2.0, 2.8};
   private static final double[] LATS = new double[]{0.0, 0.26, -0.26};
   private static Field buddyStatesField;
   private static Field buddyNextCrouchField;
   private static Field buddyCrouchUntilField;
   private static boolean buddyReflectInit;
   private static Field emoStatesField;
   private static Field emoSadUntilField;
   private static Field emoRecentHitsField;
   private static Field emoForgivenField;
   private static boolean emoReflectInit;
   private static final String[] CROUCH_GREET_LINES = new String[]{
      "Привет! Я тоже так умею!", "О, здороваемся по-нашему!", "Присед засчитан!", "Хех, привет-привет!", "Понял, вижу тебя!"
   };
   private static final String[] WAVE_BACK_LINES = new String[]{"Привет!", "Ага, я тут!", "Хех, помахал в ответ!", "Чё как?", "Я рядом!"};
   private static final String[] RAIN_WINDOW_SAD_LINES = new String[]{
      "Эх, опять этот дождь. Даже не погулять...",
      "Льёт как из ведра. Придётся дома сидеть.",
      "Когда уже дождь кончится? Хочу на улицу...",
      "Мокро там, лапы промокнут. Посижу пока тут."
   };
   private static final String[] CROUCH_SULK_LINES = new String[]{
      "Хмф. Приседаниями не подкупишь. Сначала извинись.", "Не буду я с тобой приседать, я обиделся.", "Угу, вижу тебя. Но я все еще дуюсь."
   };
   private static final String[] CROUCH_MELT_LINES = new String[]{
      "Ладно, ладно, смешно приседаешь. Мир!",
      "Ох, ну тебя! Невозможно на тебя долго дуться. Мир!",
      "Хех, ладно, сдаюсь! Приседания сработали, больше не злюсь!"
   };
   private static final String[] PLAYER_SAD_COMFORT_LINES = new String[]{
      "Эй, не грусти. Я тут рядом, хочешь просто посижу с тобой?",
      "Мрр, иди обниму или погладь за ушком. Все наладится!",
      "Бывают тяжелые дни, понимаю. Но ты не один, мы прорвемся!",
      "Не вешай нос! Давай передохнем или сходим за вкусной рыбкой!"
   };
   private static final String[] INSULT_SULK_LINES = new String[]{
      "Эй! Обидно вообще-то! Я между прочим стараюсь!",
      "Хмф! Вот так вот, да? Ну и ладно, я обиделся!",
      "Не говори так! У кота тоже чувства есть!",
      "Ладно. Пойду тогда подуюсь в сторонке, раз я плохой."
   };
   private static final String[] INSULT_ANGRY_LINES = new String[]{
      "Фыр! Хватит уже дразниться, я правда злюсь!",
      "Ну все, усы набок! Не разговариваю с тобой, пока не извинишься!",
      "Шшш! Не смей так обзываться, сам ты вредный!"
   };
   private static final String[] APOLOGY_FORGIVE_LINES = new String[]{
      "Мурр! Ладно, прощаю! Мир и больше не ссоримся!",
      "Вот сразу бы так! Все, я уже не обижаюсь!",
      "Хех, спасибо! Конечно мир, ты же мой лучший друг!",
      "Ладно, ушки снова торчком! Забыли и погнали дальше!"
   };
   private static final String[] AFFECTION_CUTE_LINES = new String[]{
      "Мррр! Спасибо, у меня аж хвостик виляет!",
      "Ой, как приятно! Я тут весь растаял, мур!",
      "Хе-хе, мурр! С тобой мне всегда тепло и уютно!",
      "Мяу! Когда ты так говоришь, я самый счастливый кот на свете!"
   };

   private BoryaHumanBehaviorHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void onEntityRemoved(BoryaEntity var0) {
      if (var0 != null) {
         BoryaHumanBehaviorHelper.HumanState var1 = STATES.remove(var0.method_5667());
         if (var1 != null) {
            cancelBagRummage(var0, var1);
            cancelRainWindowGaze(var1);
         }
      }
   }

   public static BoryaHumanBehaviorHelper.Mood getMood(BoryaEntity var0) {
      if (var0 == null) {
         return BoryaHumanBehaviorHelper.Mood.CALM;
      }

      BoryaHumanBehaviorHelper.HumanState var1 = STATES.get(var0.method_5667());
      if (var1 == null) {
         return BoryaHumanBehaviorHelper.Mood.CALM;
      }

      if (var0.method_37908() instanceof class_3218 var2 && var1.mood != BoryaHumanBehaviorHelper.Mood.CALM && var2.method_8510() > var1.moodUntilTick) {
         var1.mood = BoryaHumanBehaviorHelper.Mood.CALM;
      }

      return var1.mood;
   }

   public static boolean canSprintJumpInMood(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaHumanBehaviorHelper.Mood var1 = getMood(var0);
      if (var1 != BoryaHumanBehaviorHelper.Mood.SAD && var1 != BoryaHumanBehaviorHelper.Mood.SULKING) {
         if (var0.method_6063() > 0.0F && var0.method_6032() < var0.method_6063() * 0.35F) {
            return false;
         }

         try {
            if (Tiredness.шагом(var0)) {
               return false;
            }
         } catch (Throwable var4) {
         }

         try {
            if (var0.meters() != null && var0.meters().value("энергия") < 2.5) {
               return false;
            }
         } catch (Throwable var3) {
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isSpecialNavBlock(class_2680 var0) {
      if (var0 == null) {
         return false;
      }

      class_2248 var1 = var0.method_26204();
      return !(var1 instanceof class_2323) && !(var1 instanceof class_2349) && !(var1 instanceof class_2533) && !(var1 instanceof class_2231)
         ? var0.method_26164(class_3481.field_22414) || var0.method_26164(class_3481.field_24076)
         : true;
   }

   private static boolean isHazardFootOrHeadBlock(class_2680 var0) {
      if (var0 == null) {
         return false;
      }

      class_2248 var1 = var0.method_26204();
      return var0.method_27852(class_2246.field_10036)
         || var0.method_27852(class_2246.field_22089)
         || var0.method_27852(class_2246.field_17350)
         || var0.method_27852(class_2246.field_23860)
         || var0.method_27852(class_2246.field_27879)
         || var0.method_27852(class_2246.field_10343)
         || var0.method_27852(class_2246.field_10606)
         || var1 instanceof class_2266
         || var1 instanceof class_3830
         || var1 instanceof class_2563
         || var1 instanceof class_2560;
   }

   private static boolean isHazardFloorBlock(class_2680 var0) {
      if (var0 == null) {
         return false;
      }

      class_2248 var1 = var0.method_26204();
      return var0.method_27852(class_2246.field_10092)
         || var0.method_27852(class_2246.field_10036)
         || var0.method_27852(class_2246.field_22089)
         || var0.method_27852(class_2246.field_17350)
         || var0.method_27852(class_2246.field_23860)
         || var1 instanceof class_2266;
   }

   private static boolean isFlatWalkMove(class_3218 var0, Move var1, int var2) {
      if (var1 != null && var1.from() != null && var1.to() != null) {
         if (var1.kind() != Move.Kind.WALK && var1.kind() != Move.Kind.DIAGONAL) {
            return false;
         }

         if (var1.from().method_10264() != var2 || var1.to().method_10264() != var2) {
            return false;
         }

         if (var1.breaks() != null && !var1.breaks().isEmpty()) {
            return false;
         }

         if (!var0.method_8477(var1.to())) {
            return false;
         }

         class_2680 var3 = var0.method_8320(var1.to());
         class_2680 var4 = var0.method_8320(var1.to().method_10084());
         return !isSpecialNavBlock(var3) && !isSpecialNavBlock(var4) && !isHazardFootOrHeadBlock(var3) && !isHazardFootOrHeadBlock(var4);
      } else {
         return false;
      }
   }

   private static boolean isTileColumnSafeForRun(class_3218 var0, class_2339 var1, int var2, int var3, int var4) {
      var1.method_10103(var2, var3, var4);
      if (!var0.method_8477(var1)) {
         return false;
      }

      class_2680 var5 = var0.method_8320(var1);
      if (var5.method_26215()
         || var5.method_26227().method_15769() && var5.method_26220(var0, var1).method_1110() && !isSpecialNavBlock(var5) && !isHazardFootOrHeadBlock(var5)) {
         var1.method_33098(var3 + 1);
         class_2680 var6 = var0.method_8320(var1);
         if (var6.method_26215()
            || var6.method_26227().method_15769() && var6.method_26220(var0, var1).method_1110() && !isSpecialNavBlock(var6) && !isHazardFootOrHeadBlock(var6)) {
            var1.method_33098(var3 - 1);
            class_2680 var7 = var0.method_8320(var1);
            return var7.method_26215() || !var7.method_26227().method_15769() || isHazardFloorBlock(var7)
               ? false
               : var7.method_26216(var0, var1) || !var7.method_26220(var0, var1).method_1110();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isStraightChordSafe(class_3218 var0, BoryaEntity var1, class_243 var2, int var3) {
      double var4 = var1.method_23317();
      double var6 = var1.method_23321();
      double var8 = var2.field_1352 - var4;
      double var10 = var2.field_1350 - var6;
      double var12 = Math.hypot(var8, var10);
      if (var12 < 0.25) {
         return true;
      }

      double var14 = var8 / var12;
      double var16 = var10 / var12;
      double var18 = -var16;
      double var20 = var14;
      int var22 = Math.max(2, (int)Math.ceil(var12 / 0.65));
      class_2339 var23 = new class_2339();
      int var24 = Integer.MIN_VALUE;
      int var25 = Integer.MIN_VALUE;

      for (int var26 = 1; var26 <= var22; var26++) {
         double var27 = var12 * ((double)var26 / var22);
         double var29 = var4 + var14 * var27;
         double var31 = var6 + var16 * var27;
         int var33 = class_3532.method_15357(var29);
         int var34 = class_3532.method_15357(var31);
         if (var33 != var24 || var34 != var25) {
            var24 = var33;
            var25 = var34;
            if (!isTileColumnSafeForRun(var0, var23, var33, var3, var34)) {
               return false;
            }
         }

         int var35 = class_3532.method_15357(var29 + var18 * 0.3);
         int var36 = class_3532.method_15357(var31 + var20 * 0.3);
         if ((var35 != var33 || var36 != var34) && !isTileColumnSafeForRun(var0, var23, var35, var3, var36)) {
            return false;
         }

         int var37 = class_3532.method_15357(var29 - var18 * 0.3);
         int var38 = class_3532.method_15357(var31 - var20 * 0.3);
         if ((var37 != var33 || var38 != var34) && (var37 != var35 || var38 != var36) && !isTileColumnSafeForRun(var0, var23, var37, var3, var38)) {
            return false;
         }
      }

      return true;
   }

   private static boolean hasClearSprintJumpRunway(class_3218 var0, BoryaEntity var1, class_243 var2, int var3) {
      double var4 = var2.field_1352 - var1.method_23317();
      double var6 = var2.field_1350 - var1.method_23321();
      double var8 = Math.hypot(var4, var6);
      if (var8 < 2.6) {
         return false;
      }

      double var10 = var4 / var8;
      double var12 = var6 / var8;
      double var14 = -var12;
      double var16 = var10;
      class_2339 var18 = new class_2339();

      for (double var22 : AHEAD_DISTS) {
         double var24 = var1.method_23317() + var10 * var22;
         double var26 = var1.method_23321() + var12 * var22;

         for (double var31 : LATS) {
            int var33 = class_3532.method_15357(var24 + var14 * var31);
            int var34 = class_3532.method_15357(var26 + var16 * var31);
            if (!var0.method_8477(var18.method_10103(var33, var3, var34))) {
               return false;
            }

            for (int var35 = 0; var35 <= 3; var35++) {
               var18.method_10103(var33, var3 + var35, var34);
               class_2680 var36 = var0.method_8320(var18);
               if (!var36.method_26215()
                  && (
                     !var36.method_26227().method_15769()
                        || !var36.method_26220(var0, var18).method_1110()
                        || isSpecialNavBlock(var36)
                        || isHazardFootOrHeadBlock(var36)
                  )) {
                  return false;
               }
            }

            if (var22 > 0.1) {
               var18.method_10103(var33, var3 - 1, var34);
               class_2680 var37 = var0.method_8320(var18);
               if (var37.method_26215()
                  || !var37.method_26227().method_15769()
                  || isHazardFloorBlock(var37)
                  || !var37.method_26216(var0, var18) && var37.method_26220(var0, var18).method_1110()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public static int advancePassedFlatSteps(BoryaEntity var0, Route var1, int var2) {
      if (var0 != null && var1 != null && var0.method_37908() instanceof class_3218 var3) {
         while (var2 >= 0 && var2 < var1.size() - 1) {
            Move var23 = var1.move(var2);
            Move var5 = var1.move(var2 + 1);
            if (var23 == null || var5 == null) {
               break;
            }

            int var6 = var23.to().method_10264();
            if (!isFlatWalkMove(var3, var23, var6) || !isFlatWalkMove(var3, var5, var6) || Math.abs(var0.method_23318() - var6) > 1.6) {
               break;
            }

            class_243 var7 = class_243.method_24955(var23.to());
            class_243 var8 = class_243.method_24955(var5.to());
            class_243 var9 = class_243.method_24955(var23.from());
            double var10 = Math.hypot(var0.method_23317() - var7.field_1352, var0.method_23321() - var7.field_1350);
            double var12 = Math.hypot(var0.method_23317() - var8.field_1352, var0.method_23321() - var8.field_1350);
            boolean var14 = var10 <= 0.78;
            if (!var14 && var10 <= 1.25) {
               double var15 = var7.field_1352 - var9.field_1352;
               double var17 = var7.field_1350 - var9.field_1350;
               double var19 = Math.hypot(var15, var17);
               if (var19 > 0.1) {
                  double var21 = ((var0.method_23317() - var7.field_1352) * var15 + (var0.method_23321() - var7.field_1350) * var17) / var19;
                  if (var21 >= -0.05) {
                     var14 = true;
                  }
               }
            }

            if (!var14 && var10 <= 1.65 && var12 < var10 - 0.18) {
               var14 = true;
            }

            if (!var14) {
               break;
            }

            var2++;
         }

         return var2;
      } else {
         return var2;
      }
   }

   public static boolean isFlatReachedWithJumpTolerance(BoryaEntity var0, Route var1, int var2, class_2338 var3) {
      if (!(var0 != null && var1 != null && var3 != null && var0.method_37908() instanceof class_3218 var4)) {
         return false;
      }

      if (var2 >= 0 && var2 < var1.size()) {
         Move var13 = var1.move(var2);
         if (var13 != null && isFlatWalkMove(var4, var13, var3.method_10264())) {
            class_243 var6 = class_243.method_24955(var3);
            double var7 = var0.method_23317() - var6.field_1352;
            double var9 = var0.method_23321() - var6.field_1350;
            double var11 = Math.abs(var0.method_23318() - var6.field_1351);
            return var7 * var7 + var9 * var9 < 0.36 && var11 <= 1.55;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void applySmoothDriveAndSprintJump(BoryaEntity var0, Route var1, int var2, boolean var3, Move var4) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var5 && var1 != null && var4 != null) {
         if (var2 >= 0 && var2 < var1.size()) {
            if (!var0.method_5799()
               && !var0.method_5771()
               && !var0.method_6101()
               && !var0.method_18276()
               && !var0.method_6113()
               && !var0.method_5765()
               && !var0.method_6128()) {
               int var16 = var4.to().method_10264();
               if (isFlatWalkMove(var5, var4, var16) && !(Math.abs(var0.method_23318() - var16) > 1.55)) {
                  BoryaHumanBehaviorHelper.HumanState var7 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
                  long var8 = var5.method_8510();
                  int var10;
                  if (var7.cachedChordRoute == var1
                     && var7.cachedChordStep == var2
                     && var7.cachedFurthestK >= var2
                     && var7.cachedFurthestK < var1.size()
                     && var8 - var7.cachedChordTick < 3L) {
                     var10 = var7.cachedFurthestK;
                  } else {
                     var10 = var2;
                     int var11 = Math.min(var1.size() - 1, var2 + 6);

                     for (int var12 = var2 + 1; var12 <= var11; var10 = var12++) {
                        Move var13 = var1.move(var12);
                        if (!isFlatWalkMove(var5, var13, var16)) {
                           break;
                        }

                        class_243 var14 = class_243.method_24955(var1.target(var12));
                        if (!isStraightChordSafe(var5, var0, var14, var16)) {
                           break;
                        }
                     }

                     var7.cachedChordRoute = var1;
                     var7.cachedChordStep = var2;
                     var7.cachedFurthestK = var10;
                     var7.cachedChordTick = var8;
                  }

                  class_243 var17 = class_243.method_24955(var1.target(var10));
                  if (var10 > var2) {
                     double var18 = Math.hypot(var17.field_1352 - var0.method_23317(), var17.field_1350 - var0.method_23321());
                     double var21 = 1.0;
                     if (var10 >= var1.size() - 1 && var18 < 0.9) {
                        var21 = class_3532.method_15350(0.55 + 0.45 * (var18 - 0.45) / 0.45, 0.55, 1.0);
                     }

                     var0.method_5962().method_6239(var17.field_1352, var17.field_1351, var17.field_1350, var21);
                  }

                  int var19 = var10 - var2;
                  boolean var20 = var3 || var0.method_5624();
                  if (!var20 && var19 >= 3 && var1.size() - var2 >= 5 && canSprintJumpInMood(var0) && !var0.method_6115()) {
                     var20 = true;
                  }

                  if (var20 && canSprintJumpInMood(var0) && !var0.method_6115()) {
                     var0.method_5728(true);
                     if (var19 >= 2) {
                        tryPlayerSprintJump(var0, var5, var7, var17, var16);
                     }
                  } else if (var0.method_5624()) {
                     var0.method_5728(false);
                  }
               }
            } else {
               if (var0.method_5624()) {
                  var0.method_5728(false);
               }
            }
         }
      }
   }

   private static void tryPlayerSprintJump(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, class_243 var3, int var4) {
      if (var0.method_24828()
         && canSprintJumpInMood(var0)
         && !var0.method_6115()
         && !var0.method_18276()
         && !var0.method_5799()
         && !var0.method_5771()
         && !var0.method_6101()
         && !var0.method_5765()
         && !var0.method_6113()
         && !var0.method_6128()) {
         long var5 = var1.method_8510();
         if (var2.onGroundTicks >= 2 && var5 - var2.lastSprintJumpTick >= 9L) {
            double var7 = var3.field_1352 - var0.method_23317();
            double var9 = var3.field_1350 - var0.method_23321();
            double var11 = Math.hypot(var7, var9);
            if (!(var11 < 2.8)) {
               class_243 var13 = var0.method_18798();
               double var14 = Math.hypot(var13.field_1352, var13.field_1350);
               if (!(var14 < 0.11)) {
                  double var16 = var13.field_1352 / var14 * (var7 / var11) + var13.field_1350 / var14 * (var9 / var11);
                  if (!(var16 < 0.85)) {
                     if (hasClearSprintJumpRunway(var1, var0, var3, var4)) {
                        var0.method_5728(true);
                        var0.method_5993().method_6233();
                        var2.lastSprintJumpTick = var5;
                        var2.onGroundTicks = 0;
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickVanillaNavigationSprint(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2) {
      if (!var0.ногиВедутТело() && var0.цельХода() == null) {
         if (!var0.method_5942().method_23966()) {
            if (var0.method_5624()) {
               var0.method_5728(false);
            }
         } else {
            class_11 var3 = var0.method_5942().method_6345();
            if (var3 != null) {
               class_2338 var4 = var3.method_48();
               if (var4 != null) {
                  double var5 = Math.hypot(var4.method_10263() + 0.5 - var0.method_23317(), var4.method_10260() + 0.5 - var0.method_23321());
                  if (var5 < 2.3) {
                     if (var0.method_5624()) {
                        var0.method_5728(false);
                     }
                  } else {
                     if (var5 >= 5.0
                        && canSprintJumpInMood(var0)
                        && !var0.method_5799()
                        && !var0.method_5771()
                        && !var0.method_6101()
                        && !var0.method_18276()
                        && !var0.method_6115()
                        && !var0.method_6113()) {
                        var0.method_5728(true);
                        long var7 = var1.method_8510();
                        int var9 = var0.method_24515().method_10264();
                        if (var0.method_24828()
                           && var2.onGroundTicks >= 2
                           && var7 - var2.lastSprintJumpTick >= 9L
                           && Math.abs(var0.method_23318() - var9) <= 0.35) {
                           int var10 = var3.method_39();
                           class_243 var11 = null;
                           int var12 = Math.min(var3.method_38() - 1, var10 + 4);

                           for (int var13 = var12; var13 >= var10; var13--) {
                              class_9 var14 = var3.method_40(var13);
                              if (var14 != null && var14.field_39 == var9) {
                                 class_243 var15 = new class_243(var14.field_40 + 0.5, var14.field_39, var14.field_38 + 0.5);
                                 if (isStraightChordSafe(var1, var0, var15, var9)) {
                                    var11 = var15;
                                    break;
                                 }
                              }
                           }

                           if (var11 != null) {
                              tryPlayerSprintJump(var0, var1, var2, var11, var9);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void onPositiveBond(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб()) {
         long var3 = var1.method_8510();
         BoryaHumanBehaviorHelper.HumanState var5 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         var5.hitCounter = 0;
         setMood(var0, var1, var5, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var3 + 1400L);
         clearLegacyGrudge(var0);
         var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.38F, 1.05F);
         var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.85, var0.method_23321(), 3, 0.25, 0.15, 0.25, 0.02);
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.0F);
      }
   }

   public static void onVictory(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб()) {
         BoryaHumanBehaviorHelper.HumanState var2 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         long var3 = var1.method_8510();
         setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.PLAYFUL, var3 + 600L);
         if (canPlayEmoteSafely(var0) && var0.method_24828()) {
            var2.joyHopsRemaining = Math.max(var2.joyHopsRemaining, 1);
            var2.nextJoyHopTick = var3;
         }
      }
   }

   public static void onHurt(BoryaEntity var0, class_3218 var1, class_1282 var2, float var3) {
      if (var0 != null && var1 != null && var2 != null && !(var3 <= 0.0F) && !var0.погиб() && !var0.вОбмороке()) {
         long var4 = var1.method_8510();
         BoryaHumanBehaviorHelper.HumanState var6 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         if (var6.crouchHeld) {
            setBoryaCrouchVisual(var0, var6, false);
         }

         cancelBagRummage(var0, var6);
         cancelRainWindowGaze(var6);
         var6.crouchReplyRemaining = 0;
         var6.crouchHoldMirrorUntilTick = 0L;
         if (var2.method_5529() instanceof class_3222) {
            if (var4 - var6.lastPlayerHitTick > 500L) {
               var6.hitCounter = 0;
            }

            var6.hitCounter++;
            var6.lastPlayerHitTick = var4;
            if (var6.hitCounter <= 1) {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SAD, var4 + 400L);
            } else if (var6.hitCounter <= 3) {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SULKING, var4 + 900L);
            } else {
               setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 1200L);
               var1.method_8396(null, var0.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.42F, 1.12F);
               var1.method_14199(class_2398.field_11251, var0.method_23317(), var0.method_23318() + 1.35, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
            }
         } else if (var2.method_5529() instanceof class_1309) {
            setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 500L);
         } else if (var3 >= 3.5F) {
            setMood(var0, var1, var6, BoryaHumanBehaviorHelper.Mood.SAD, var4 + 650L);
         }
      }
   }

   private static void setBoryaCrouchVisual(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1, boolean var2) {
      if (var2) {
         if (!var0.method_5805() || var0.погиб() || var0.вОбмороке() || var0.method_6113() || var0.method_5765() || var0.method_6128() || var0.method_5681()) {
            return;
         }

         var1.crouchHeld = true;

         try {
            var0.присесть(true);
         } catch (Throwable var5) {
         }

         var0.method_5660(true);
         if (!var0.method_41328(class_4050.field_18081)) {
            var0.method_18380(class_4050.field_18081);
         }
      } else {
         var1.crouchHeld = false;

         try {
            var0.присесть(false);
         } catch (Throwable var4) {
         }

         var0.method_5660(false);
         if (var0.method_41328(class_4050.field_18081)) {
            var0.method_18380(class_4050.field_18076);
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.method_8510();
         BoryaHumanBehaviorHelper.HumanState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
         if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
            if (var0.method_24828() && !var0.method_5799() && !var0.method_5771()) {
               var4.onGroundTicks++;
            } else {
               var4.onGroundTicks = 0;
            }

            tickVanillaNavigationSprint(var0, var1, var4);
            if (var4.mood != BoryaHumanBehaviorHelper.Mood.CALM && var2 > var4.moodUntilTick) {
               var4.mood = BoryaHumanBehaviorHelper.Mood.CALM;
               if (!BoryaAfkAnimHelper.isPlayingAfkAnim(var0)) {
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 0, 0);
               }
            }

            if (var2 % 60L == 0L) {
               suppressLegacyCrouchGreet(var0, var2);
            }

            boolean var5 = var0.method_6113()
               || var0.method_5765()
               || var0.method_5968() != null
               || var0.method_6128()
               || var0.method_5681()
               || CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               || BoryaPetHelper.isAnyPetSessionActive(var0)
               || BoryaFriendAnimHelper.isActive(var0);
            if (var5) {
               if (var4.crouchHeld) {
                  setBoryaCrouchVisual(var0, var4, false);
               }

               cancelBagRummage(var0, var4);
               cancelRainWindowGaze(var4);
               var4.crouchReplyRemaining = 0;
               var4.crouchHoldMirrorUntilTick = 0L;
               var4.joyHopsRemaining = 0;
            } else {
               if (var4.crouchReplyRemaining > 0 && var2 >= var4.nextCrouchToggleTick) {
                  var4.nextCrouchToggleTick = var2 + 5L;
                  if (!var4.crouchHeld) {
                     setBoryaCrouchVisual(var0, var4, true);
                  } else {
                     setBoryaCrouchVisual(var0, var4, false);
                     var4.crouchReplyRemaining--;
                  }
               } else if (var4.crouchReplyRemaining <= 0) {
                  if (var2 < var4.crouchHoldMirrorUntilTick) {
                     if (!var4.crouchHeld || !var0.method_41328(class_4050.field_18081)) {
                        setBoryaCrouchVisual(var0, var4, true);
                     }
                  } else if (var4.crouchHeld) {
                     setBoryaCrouchVisual(var0, var4, false);
                  }
               }

               if (var4.joyHopsRemaining > 0 && var0.method_24828() && var2 >= var4.nextJoyHopTick) {
                  var0.method_5993().method_6233();
                  var0.method_6104(class_1268.field_5808);
                  var4.joyHopsRemaining--;
                  var4.nextJoyHopTick = var2 + 9L;
               }
            }

            if (var2 % 10L == 0L) {
               updateNaturalMood(var0, var1, var4, var2);
               tickPersistentMoodVisuals(var0, var1, var4, var2);
            }

            if (!var5) {
               class_3222 var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 12.0);
               if (var6 != null && var6.method_5805() && !var6.method_7325() && var6.method_5858(var0) <= 144.0) {
                  tickPlayerHabits(var0, var1, var4, var6, var2);
               } else {
                  var4.playerWasSneaking = false;
                  var4.playerSneakHoldTicks = 0;
                  var4.playerWasOnGround = true;
                  var4.playerWasSwinging = false;
               }

               tickWorldMiniHabits(var0, var1, var4, var2);
            }
         } else {
            if (var4.crouchHeld || var0.method_41328(class_4050.field_18081)) {
               setBoryaCrouchVisual(var0, var4, false);
            }

            cancelBagRummage(var0, var4);
            cancelRainWindowGaze(var4);
            var4.crouchReplyRemaining = 0;
            var4.crouchHoldMirrorUntilTick = 0L;
            var4.joyHopsRemaining = 0;
         }
      }
   }

   private static void updateNaturalMood(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      boolean var5 = var1.method_27983().equals(class_1937.field_25179)
         && var1.method_8520(var0.method_24515().method_10084())
         && var1.method_8311(var0.method_24515().method_10084());
      if (var5) {
         var2.rainExposureTicks += 10;
      } else {
         var2.rainExposureTicks = Math.max(0, var2.rainExposureTicks - 20);
      }

      if (var2.mood == BoryaHumanBehaviorHelper.Mood.CALM) {
         if (var2.rainExposureTicks >= 160) {
            setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var3 + 400L);
            return;
         }

         try {
            double var6 = var0.meters() != null ? var0.meters().value("сытость") : 10.0;
            if (var6 <= 2.6 || var0.method_6063() > 0.0F && var0.method_6032() <= var0.method_6063() * 0.35F) {
               setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var3 + 300L);
               return;
            }
         } catch (Throwable var8) {
         }

         if (!var5 && var1.method_8419() && !var1.method_8311(var0.method_24515().method_10084()) && hasNearCampfire(var1, var0.method_24515(), 6)) {
            setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var3 + 600L);
            if (var3 >= var2.nextCozyPurrTick) {
               var2.nextCozyPurrTick = var3 + 800L;
               var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.28F, 1.04F);
            }
         }
      } else if (var2.mood == BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION
         && !var5
         && var3 >= var2.nextCozyPurrTick
         && hasNearCampfire(var1, var0.method_24515(), 5)
         && RNG.nextFloat() < 0.22F) {
         var2.nextCozyPurrTick = var3 + 800L;
         var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.26F, 1.02F);
      }
   }

   private static void tickPersistentMoodVisuals(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.mood != BoryaHumanBehaviorHelper.Mood.CALM && canPlayEmoteSafely(var0)) {
         if (var3 >= var2.nextMoodVisualTick) {
            switch (var2.mood) {
               case CUTE_AFFECTION:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 23, 110);
                  break;
               case PLAYFUL:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 23, 110);
                  break;
               case SAD:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 12, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 24, 110);
                  break;
               case SULKING:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 14, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 25, 110);
                  if (var3 >= var2.nextPoutLookTick && !var0.ногиВедутТело() && !var0.method_5942().method_23966()) {
                     class_1657 var5 = var1.method_18460(var0, 2.3);
                     if (var5 != null) {
                        var2.nextPoutLookTick = var3 + 60L;
                        float var6 = var0.field_6283 + 55.0F;
                        double var7 = Math.toRadians(var6);
                        class_243 var9 = new class_243(
                           var0.method_23317() - Math.sin(var7) * 3.0, var0.method_23320(), var0.method_23321() + Math.cos(var7) * 3.0
                        );
                        var0.method_5988().method_6230(var9.field_1352, var9.field_1351, var9.field_1350, 28.0F, 20.0F);
                     }
                  }
                  break;
               case ANGRY:
                  var2.nextMoodVisualTick = var3 + 60L;
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 11, 3.8F);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 25, 110);
            }
         }
      }
   }

   private static void tickPlayerHabits(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, class_3222 var3, long var4) {
      boolean var6 = var3.method_5715();
      boolean var7 = var3.method_24828();
      boolean var8 = var3.field_6252;
      boolean var9 = var6 && !var2.playerWasSneaking;
      boolean var10 = !var7 && var2.playerWasOnGround && !var3.method_5799() && !var3.method_6128();
      boolean var11 = var8 && !var2.playerWasSwinging && var3.method_6047().method_7960();
      boolean var12 = var4 % 20L == 0L && var4 >= var2.nextItemNoticeTick;
      boolean var13 = var4 % 25L == 0L && var4 >= var2.nextGazeMirrorTick;
      if (var6) {
         var2.playerSneakHoldTicks++;
      } else {
         var2.playerSneakHoldTicks = 0;
      }

      if (!var9 && !var10 && !var11 && !var12 && !var13) {
         var2.playerWasSneaking = var6;
         var2.playerWasOnGround = var7;
         var2.playerWasSwinging = var8;
      } else {
         class_243 var14 = var0.method_33571().method_1020(var3.method_33571());
         double var15 = var14.method_1033();
         double var17 = var15 > 0.05 ? var3.method_5720().method_1026(var14.method_1021(1.0 / var15)) : 1.0;
         double var19 = var3.method_5858(var0);
         if (var13
            && var19 <= 42.0
            && var17 < 0.4
            && !var0.ногиВедутТело()
            && !var0.method_5942().method_23966()
            && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
            && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
            var2.nextGazeMirrorTick = var4 + 110L + RNG.nextInt(80);

            try {
               class_239 var21 = var3.method_5745(6.5, 0.0F, false);
               if (var21 instanceof class_3965 var22 && var21.method_17783() == class_240.field_1332) {
                  class_2338 var23 = var22.method_17777();
                  if (!var1.method_8320(var23).method_26215() && var23.method_10262(var0.method_24515()) <= 49.0) {
                     var0.eyes().глянуть(class_243.method_24953(var23));
                  }
               }
            } catch (Throwable var26) {
            }
         }

         if (!(var17 < 0.42) && var0.method_6057(var3)) {
            if (var9 && var17 >= 0.5 && var19 <= 100.0) {
               if (var4 - var2.crouchWindowStartTick > 55L) {
                  var2.playerCrouchBurst = 0;
                  var2.crouchWindowStartTick = var4;
               }

               var2.playerCrouchBurst++;
               if (var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
                  if (var2.playerCrouchBurst >= 2) {
                     if (var4 >= var2.nextCrouchReactTick) {
                        var2.playerCrouchBurst = 0;
                        var2.nextCrouchReactTick = var4 + 240L + RNG.nextInt(120);
                        setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.PLAYFUL, var4 + 400L);
                        var2.crouchReplyRemaining = 2;
                        var2.nextCrouchToggleTick = var4 + 3L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.2F);
                        var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.28F, 1.15F);
                        if (var4 >= var2.nextCrouchSpeechTick && RNG.nextFloat() < 0.35F && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                           var2.nextCrouchSpeechTick = var4 + 420L;
                           AddonSpeech.speakExact(var0, CROUCH_GREET_LINES[RNG.nextInt(CROUCH_GREET_LINES.length)], "радость", 9, null, var3.method_33571());
                        }
                     } else if (var2.playerCrouchBurst >= 5 && var4 >= var2.nextCrouchSpeechTick && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                        var2.playerCrouchBurst = 0;
                        var2.nextCrouchSpeechTick = var4 + 480L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 8, 2.5F);
                        String var27 = RNG.nextBoolean() ? "Ты чего, зарядку делаешь? Я уже наприседался!" : "Ладно-ладно, вижу тебя, хорош шифтить!";
                        AddonSpeech.speakExact(var0, var27, "спокойно", 8, null, var3.method_33571());
                     }
                  }
               } else if (var2.playerCrouchBurst >= 4) {
                  var2.playerCrouchBurst = 0;
                  var2.hitCounter = 0;
                  clearLegacyGrudge(var0);
                  setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 900L);
                  var2.crouchReplyRemaining = 3;
                  var2.nextCrouchToggleTick = var4;
                  var2.nextCrouchReactTick = var4 + 45L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.4F, 1.1F);
                  var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.85, var0.method_23321(), 4, 0.3, 0.2, 0.3, 0.02);
                  AddonSpeech.speakExact(var0, CROUCH_MELT_LINES[RNG.nextInt(CROUCH_MELT_LINES.length)], "радость", 9, null, var3.method_33571());
               } else if (var4 >= var2.nextCrouchReactTick && var2.playerCrouchBurst == 2) {
                  var2.nextCrouchReactTick = var4 + 180L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 14, 2.5F);
                  AddonSpeech.speakExact(var0, CROUCH_SULK_LINES[RNG.nextInt(CROUCH_SULK_LINES.length)], "ворчит", 14, null, var3.method_33571());
               }
            }

            var2.playerWasSneaking = var6;
            if (var11
               && var17 >= 0.92
               && var19 <= 49.0
               && var4 >= var2.nextWaveReactTick
               && var4 - var2.lastPlayerHitTick > 60L
               && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
               boolean var28 = false;

               try {
                  class_239 var30 = var3.method_5745(4.8, 0.0F, false);
                  if (var30 != null && var30.method_17783() == class_240.field_1332) {
                     double var32 = var30.method_17784().method_1025(var3.method_33571());
                     if (var32 <= var19 + 0.75) {
                        var28 = true;
                     }
                  }
               } catch (Throwable var25) {
               }

               if (!var28) {
                  var2.nextWaveReactTick = var4 + 80L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                  var0.method_6104(class_1268.field_5808);
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 6, 34);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.2F);
                  if (var4 >= var2.nextWaveSpeechTick && RNG.nextFloat() < 0.32F && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                     var2.nextWaveSpeechTick = var4 + 380L;
                     AddonSpeech.speakExact(var0, WAVE_BACK_LINES[RNG.nextInt(WAVE_BACK_LINES.length)], "радость", 9, null, var3.method_33571());
                  }
               }
            }

            var2.playerWasSwinging = var8;
            if (var10 && var19 <= 49.0 && var17 >= 0.45) {
               if (var4 - var2.jumpWindowStartTick > 45L) {
                  var2.playerJumpBurst = 0;
                  var2.jumpWindowStartTick = var4;
               }

               var2.playerJumpBurst++;
               if (var2.playerJumpBurst >= 2
                  && var4 >= var2.nextJumpReactTick
                  && (
                     var2.mood == BoryaHumanBehaviorHelper.Mood.CALM
                        || var2.mood == BoryaHumanBehaviorHelper.Mood.PLAYFUL
                        || var2.mood == BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION
                  )
                  && var0.method_24828()
                  && !var0.ногиВедутТело()
                  && !var0.method_5942().method_23966()) {
                  var2.playerJumpBurst = 0;
                  var2.nextJumpReactTick = var4 + 110L;
                  var2.joyHopsRemaining = 2;
                  var2.nextJoyHopTick = var4;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                  BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 26, 34);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.4F);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.36F, 1.28F);
               }
            }

            var2.playerWasOnGround = var7;
            if (var4 % 20L == 0L
               && var4 >= var2.nextItemNoticeTick
               && var19 <= 49.0
               && var17 >= 0.5
               && !var0.ногиВедутТело()
               && !var0.неДоРазговоров()
               && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY) {
               class_1799 var29 = var3.method_6047();
               if (!var29.method_7960()) {
                  String var31 = getSpecialItemRemark(var29);
                  if (var31 != null) {
                     String var33 = class_7923.field_41178.method_10221(var29.method_7909()).toString();
                     if (!var33.equals(var2.lastNoticedItemKey)) {
                        var2.lastNoticedItemKey = var33;
                        var2.nextItemNoticeTick = var4 + 1500L;
                        PortalAndDimensionHelper.facePointSmoothly(var0, var3.method_33571());
                        int var24 = !var29.method_31574(class_1802.field_8477)
                              && !var29.method_31574(class_1802.field_8687)
                              && !var29.method_31574(class_1802.field_8547)
                              && !var29.method_31574(class_1802.field_8833)
                           ? 9
                           : 6;
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, var24, 2.4F);
                        BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 7, 45);
                        if (!isBubbleBusy(var0)) {
                           AddonSpeech.speakExact(var0, var31, "радость", var24, null, var3.method_33571());
                        }
                     }
                  }
               }
            }
         } else {
            var2.playerWasSneaking = var6;
            var2.playerWasOnGround = var7;
            var2.playerWasSwinging = var8;
         }
      }
   }

   private static void tickWorldMiniHabits(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      tickRainyWindowGaze(var0, var1, var2, var3);
      tickBagRummage(var0, var1, var2, var3);
      if (!var0.ногиВедутТело()
         && !var0.method_5942().method_23966()
         && var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING
         && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY
         && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)) {
         if (var3 >= var2.nextJukeboxScanTick) {
            var2.nextJukeboxScanTick = var3 + 60L;
            var2.nearJukebox = CoreBugFixHooks.hasBlockEntityNearby(
               var1,
               var0.method_24515(),
               8,
               3,
               3,
               var0x -> var0x instanceof class_2619 var1x && var1x.method_60784() != null && var1x.method_60784().method_60754()
            );
         }

         if (var2.nearJukebox && var2.crouchReplyRemaining <= 0 && var3 >= var2.nextJukeboxGrooveTick) {
            var2.nextJukeboxGrooveTick = var3 + 18L;
            var2.crouchHoldMirrorUntilTick = var3 + 7L;
         }

         if (var3 % 20L == 11L && var3 >= var2.nextDropPeekTick && var2.crouchReplyRemaining <= 0) {
            List var5 = var1.method_8390(
               class_1542.class,
               var0.method_5829().method_1009(5.0, 2.0, 5.0),
               var0x -> var0x != null && var0x.method_5805() && var0x.method_6985() < 45 && !var0x.method_6983().method_7960()
            );
            if (!var5.isEmpty()) {
               class_1542 var6 = (class_1542)var5.get(0);
               var2.nextDropPeekTick = var3 + 140L;
               var0.eyes().глянуть(var6.method_19538().method_1031(0.0, 0.25, 0.0));
               BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 7, 32);
               if (var6.method_5858(var0) <= 9.0) {
                  var2.crouchHoldMirrorUntilTick = Math.max(var2.crouchHoldMirrorUntilTick, var3 + 12L);
               }
            }
         }
      }
   }

   private static void restoreBagRummageSwap(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var1.bagRummageSwappedSlot < 0) {
         var1.bagRummageExpectedHand = class_1799.field_8037;
      } else {
         int var2 = var1.bagRummageSwappedSlot;
         class_1799 var3 = var1.bagRummageExpectedHand;
         var1.bagRummageSwappedSlot = -1;
         var1.bagRummageExpectedHand = class_1799.field_8037;
         if (var0 != null) {
            try {
               class_1263 var4 = var0.bag();
               if (var4 == null || var2 >= var4.method_5439()) {
                  return;
               }

               class_1799 var5 = var0.method_6047();
               if (var3.method_7960() || var5.method_7960() || !class_1799.method_31577(var5, var3) || var5.method_7947() != var3.method_7947()) {
                  return;
               }

               if (!var4.method_5437(var2, var5)) {
                  return;
               }

               class_1799 var6 = var4.method_5438(var2).method_7972();
               var4.method_5447(var2, var5.method_7972());
               var4.method_5431();
               var0.method_5673(class_1304.field_6173, var6);
            } catch (Throwable var7) {
            }
         }
      }
   }

   private static void cancelBagRummage(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var1 != null) {
         restoreBagRummageSwap(var0, var1);
         var1.bagRummageActive = false;
         var1.bagRummageStepsLeft = 0;
         var1.bagRummageLastPickedSlot = -1;
      }
   }

   private static boolean canRummageBagSafely(BoryaEntity var0, BoryaHumanBehaviorHelper.HumanState var1) {
      if (var0 == null
         || !var0.method_24828()
         || var0.method_5799()
         || var0.method_5771()
         || var0.method_5809()
         || var0.method_6115()
         || var0.field_6252
         || var0.field_6235 > 0) {
         return false;
      } else if (var0.ногиВедутТело() || var0.method_5942().method_23966() || var0.цельХода() != null) {
         return false;
      } else {
         return var1.mood != BoryaHumanBehaviorHelper.Mood.SULKING
               && var1.mood != BoryaHumanBehaviorHelper.Mood.ANGRY
               && !var1.crouchHeld
               && var1.rainWindowPos == null
            ? !BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
               && !AddonBoryaState.of(var0).holdingVisualProp
               && !AddonBoryaState.hasAnyOrder(var0)
               && (var0.tasks() == null || var0.tasks().current() == null)
            : false;
      }
   }

   private static void tickBagRummage(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.bagRummageActive) {
         if (!canRummageBagSafely(var0, var2)) {
            cancelBagRummage(var0, var2);
            var2.nextBagRummageAllowedTick = var3 + 800L;
         } else if (var3 >= var2.bagRummageNextStepTick) {
            restoreBagRummageSwap(var0, var2);
            if (var2.bagRummageStepsLeft <= 0) {
               cancelBagRummage(var0, var2);
               var2.nextBagRummageAllowedTick = var3 + 2200L + RNG.nextInt(1400);
            } else {
               class_1263 var14 = var0.bag();
               if (var14 == null) {
                  cancelBagRummage(var0, var2);
               } else {
                  int var15 = Math.min(27, AddonBoryaState.mainBagLimit(var14));
                  ArrayList var16 = new ArrayList();

                  for (int var17 = 0; var17 < var15; var17++) {
                     if (var17 != var2.bagRummageLastPickedSlot && !var14.method_5438(var17).method_7960()) {
                        var16.add(var17);
                     }
                  }

                  if (var16.isEmpty()) {
                     cancelBagRummage(var0, var2);
                     var2.nextBagRummageAllowedTick = var3 + 1800L;
                  } else {
                     int var18 = (Integer)var16.get(RNG.nextInt(var16.size()));
                     class_1799 var19 = var0.method_6047().method_7972();
                     class_1799 var10 = var14.method_5438(var18).method_7972();
                     if (!var19.method_7960() && !var14.method_5437(var18, var19)) {
                        cancelBagRummage(var0, var2);
                        var2.nextBagRummageAllowedTick = var3 + 1800L;
                     } else {
                        var14.method_5447(var18, var19);
                        var0.method_5673(class_1304.field_6173, var10);
                        var14.method_5431();
                        var2.bagRummageSwappedSlot = var18;
                        var2.bagRummageLastPickedSlot = var18;
                        var2.bagRummageExpectedHand = var10.method_7972();
                        var2.bagRummageStepsLeft--;
                        var2.bagRummageNextStepTick = var3 + 12L;
                        var1.method_8396(null, var0.method_24515(), class_3417.field_34377, class_3419.field_15254, 0.24F, 1.08F + RNG.nextFloat() * 0.16F);
                        double var11 = Math.toRadians(var0.field_6283);
                        class_243 var13 = var0.method_19538().method_1031(-Math.sin(var11) * 0.75, 0.95, Math.cos(var11) * 0.75);
                        var0.eyes().глянуть(var13);
                        if (var2.bagRummageStepsLeft == 0) {
                           BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), 7, 24);
                        }
                     }
                  }
               }
            }
         }
      } else if (var3 % 40L == 17L && var3 >= var2.nextBagRummageAllowedTick) {
         if (var2.nextBagRummageAllowedTick == 0L) {
            var2.nextBagRummageAllowedTick = var3 + 1200L + RNG.nextInt(1000);
         } else if (canRummageBagSafely(var0, var2)) {
            class_3222 var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
            if (var5 != null) {
               class_1263 var6 = var0.bag();
               if (var6 != null) {
                  int var7 = Math.min(27, AddonBoryaState.mainBagLimit(var6));
                  int var8 = 0;

                  for (int var9 = 0; var9 < var7; var9++) {
                     if (!var6.method_5438(var9).method_7960()) {
                        var8++;
                     }
                  }

                  if (var8 < 5) {
                     var2.nextBagRummageAllowedTick = var3 + 400L;
                  } else {
                     var2.bagRummageActive = true;
                     var2.bagRummageStepsLeft = 2 + (var8 >= 10 && RNG.nextBoolean() ? 1 : 0);
                     var2.bagRummageLastPickedSlot = -1;
                     var2.bagRummageNextStepTick = var3;
                  }
               }
            }
         }
      }
   }

   private static void cancelRainWindowGaze(BoryaHumanBehaviorHelper.HumanState var0) {
      if (var0 != null) {
         var0.rainWindowPos = null;
         var0.rainStandPos = null;
         var0.rainOutsidePoint = null;
         var0.rainWindowArrived = false;
         var0.rainWindowWalkUntilTick = 0L;
         var0.rainWindowGazeUntilTick = 0L;
      }
   }

   private static boolean isWindowBlock(class_2680 var0) {
      if (var0 != null && !var0.method_26215()) {
         class_2248 var1 = var0.method_26204();
         return var0.method_27852(class_2246.field_10033)
            || var0.method_27852(class_2246.field_10285)
            || var0.method_27852(class_2246.field_27115)
            || var1 instanceof class_2506
            || var1 instanceof class_2504;
      } else {
         return false;
      }
   }

   private static boolean canDoRainWindowGaze(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2) {
      if (!class_1937.field_25179.equals(var1.method_27983()) || !var1.method_8419()) {
         return false;
      }

      if (var0.method_5799() || var0.method_5771() || var0.method_5809() || !var0.method_24828()) {
         return false;
      }

      if (var1.method_8311(var0.method_24515().method_10084())) {
         return false;
      }

      if (var2.mood != BoryaHumanBehaviorHelper.Mood.SULKING && var2.mood != BoryaHumanBehaviorHelper.Mood.ANGRY && !var2.bagRummageActive) {
         if (!BoryaAfkAnimHelper.isPlayingAfkAnim(var0)
            && !AddonBoryaState.hasAnyOrder(var0)
            && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
            && (var0.tasks() == null || var0.tasks().current() == null)) {
            if (BoryaFollowHelper.isFollowingPlayer(var0)) {
               class_3222 var3 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 14.0);
               if (var3 == null || var3.method_5858(var0) > 81.0) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void tickRainyWindowGaze(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, long var3) {
      if (var2.rainWindowPos != null) {
         if (!canDoRainWindowGaze(var0, var1, var2) || !var1.method_8477(var2.rainWindowPos) || !isWindowBlock(var1.method_8320(var2.rainWindowPos))) {
            cancelRainWindowGaze(var2);
         } else if (!var2.rainWindowArrived) {
            double var24 = var2.rainStandPos != null ? var0.method_19538().method_1025(class_243.method_24955(var2.rainStandPos)) : 99.0;
            if (var24 <= 2.25) {
               var2.rainWindowArrived = true;
               var2.rainWindowGazeUntilTick = var3 + 130L + RNG.nextInt(50);
               var0.method_5942().method_6340();
               setMood(var0, var1, var2, BoryaHumanBehaviorHelper.Mood.SAD, var2.rainWindowGazeUntilTick + 30L);
               BoryaReactionAnimHelper.playEyeTrickSilent(var0, 12, 4.5F);
               var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.25F, 0.85F);
               if (var3 >= var2.nextRainWindowSpeechTick && !isBubbleBusy(var0) && !var0.неДоРазговоров()) {
                  class_3222 var25 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 14.0);
                  if (var25 != null) {
                     var2.nextRainWindowSpeechTick = var3 + 6000L;
                     AddonSpeech.speakExact(var0, RAIN_WINDOW_SAD_LINES[RNG.nextInt(RAIN_WINDOW_SAD_LINES.length)], "грусть", 12, null, var2.rainOutsidePoint);
                  }
               }
            } else if (var3 > var2.rainWindowWalkUntilTick) {
               cancelRainWindowGaze(var2);
               var2.nextRainWindowAllowedTick = var3 + 600L;
            } else if (var3 % 15L == 0L && var2.rainStandPos != null && !BoryaFollowHelper.isStayMode(var0)) {
               var0.method_5942()
                  .method_6337(var2.rainStandPos.method_10263() + 0.5, var2.rainStandPos.method_10264(), var2.rainStandPos.method_10260() + 0.5, 0.92);
            }
         } else if (var3 >= var2.rainWindowGazeUntilTick) {
            cancelRainWindowGaze(var2);
            var2.nextRainWindowAllowedTick = var3 + 1600L + RNG.nextInt(1000);
         } else {
            if (var2.rainOutsidePoint != null && var3 % 4L == 0L) {
               PortalAndDimensionHelper.facePointSmoothly(var0, var2.rainOutsidePoint);
               var0.eyes().глянуть(var2.rainOutsidePoint);
            }
         }
      } else if (var3 % 40L == 29L && var3 >= var2.nextRainWindowAllowedTick) {
         if (canDoRainWindowGaze(var0, var1, var2) && !var0.ногиВедутТело() && !var0.method_5942().method_23966()) {
            class_3222 var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
            if (var5 != null) {
               class_2338 var6 = var0.method_24515();
               class_2338 var7 = null;
               class_2338 var8 = null;
               class_243 var9 = null;
               double var10 = Double.MAX_VALUE;
               class_2339 var12 = new class_2339();
               int var13 = BoryaFollowHelper.isStayMode(var0) ? 1 : 7;

               for (int var14 = -var13; var14 <= var13; var14++) {
                  for (int var15 = -var13; var15 <= var13; var15++) {
                     for (int var16 = 0; var16 <= 2; var16++) {
                        var12.method_10103(var6.method_10263() + var14, var6.method_10264() + var16, var6.method_10260() + var15);
                        if (var1.method_8477(var12) && isWindowBlock(var1.method_8320(var12))) {
                           for (class_2350 var18 : class_2353.field_11062) {
                              class_2338 var19 = var12.method_10093(var18);
                              if (var1.method_8477(var19) && var1.method_8311(var19.method_10084())) {
                                 class_2338 var20 = var12.method_10093(var18.method_10153());
                                 class_2338 var21 = null;

                                 for (int var22 = 0; var22 >= -2; var22--) {
                                    class_2338 var23 = var20.method_10086(var22);
                                    if (var1.method_8477(var23)
                                       && !var1.method_8311(var23.method_10084())
                                       && var1.method_8316(var23).method_15769()
                                       && var1.method_8320(var23).method_26220(var1, var23).method_1110()
                                       && var1.method_8320(var23.method_10084()).method_26220(var1, var23.method_10084()).method_1110()
                                       && var1.method_8320(var23.method_10074()).method_26206(var1, var23.method_10074(), class_2350.field_11036)) {
                                       var21 = var23.method_10062();
                                       break;
                                    }
                                 }

                                 if (var21 != null) {
                                    double var26 = var21.method_10262(var6);
                                    if (var26 < var10) {
                                       var10 = var26;
                                       var7 = var12.method_10062();
                                       var8 = var21;
                                       var9 = class_243.method_24953(var19).method_1031(var18.method_10148() * 2.5, -0.15, var18.method_10165() * 2.5);
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               if (var7 != null && var8 != null) {
                  var2.rainWindowPos = var7;
                  var2.rainStandPos = var8;
                  var2.rainOutsidePoint = var9;
                  var2.rainWindowArrived = false;
                  var2.rainWindowWalkUntilTick = var3 + 90L;
                  if (!BoryaFollowHelper.isStayMode(var0) && var8.method_10262(var6) > 2.25) {
                     var0.method_5942().method_6337(var8.method_10263() + 0.5, var8.method_10264(), var8.method_10260() + 0.5, 0.92);
                  }
               } else {
                  var2.nextRainWindowAllowedTick = var3 + 600L;
               }
            }
         }
      }
   }

   private static String getSpecialItemRemark(class_1799 var0) {
      if (var0.method_7960()) {
         return null;
      }

      if (var0.method_31574(class_1802.field_8509)
         || var0.method_31574(class_1802.field_8373)
         || var0.method_31574(class_1802.field_8209)
         || var0.method_31574(class_1802.field_8429)
         || var0.method_31574(class_1802.field_8846)) {
         return "О, рыбка! А мне кусочек дашь?";
      }

      if (var0.method_31574(class_1802.field_8477)
         || var0.method_31574(class_1802.field_8687)
         || var0.method_31574(class_1802.field_8603)
         || var0.method_31574(class_1802.field_8733)) {
         return "Ого, блестяшка! Красивый камушек!";
      }

      if (var0.method_31574(class_1802.field_17534)
         || var0.method_31574(class_1802.field_8463)
         || var0.method_31574(class_1802.field_8367)
         || var0.method_31574(class_1802.field_8423)
         || var0.method_31574(class_1802.field_8741)
         || var0.method_31574(class_1802.field_16998)) {
         return "Вкусняшка! Давай пополам?";
      }

      if (var0.method_31574(class_1802.field_8176)
         || var0.method_31574(class_1802.field_8261)
         || var0.method_31574(class_1802.field_8347)
         || var0.method_31574(class_1802.field_8544)
         || var0.method_31574(class_1802.field_8229)) {
         return "Ммм, как вкусно пахнет! У меня аж животик заурчал!";
      }

      if (var0.method_31573(class_3489.field_20344)) {
         return "Красивый цветочек. Это мне?";
      }

      if (var0.method_31574(class_1802.field_8288)) {
         return "Тотем! С таким оберегом намного спокойнее.";
      }

      if (var0.method_31574(class_1802.field_8547)
         || var0.method_31574(class_1802.field_8833)
         || var0.method_31574(class_1802.field_22022)
         || var0.method_31574(class_1802.field_22024)
         || var0.method_31574(class_1802.field_22028)
         || var0.method_31574(class_1802.field_22020)
         || var0.method_31574(class_1802.field_49814)
         || var0.method_31574(class_1802.field_49098)) {
         return "Вот это вещь! Серьезно готовимся!";
      }

      if (var0.method_31574(class_1802.field_8102) || var0.method_31574(class_1802.field_8399)) {
         return "Стрелять будем? Я прикрою, если кто подбежит!";
      }

      if (var0.method_31574(class_1802.field_8255)) {
         return "Надёжный щит! За ним как за каменной стеной!";
      }

      if (var0.method_31574(class_1802.field_27070)) {
         return "Подзорная труба! И кого это ты там высматриваешь?";
      }

      if (var0.method_31574(class_1802.field_8378)) {
         return "Удочка! Может, сходим на бережок порыбачить?";
      }

      if (var0.method_31574(class_1802.field_8810)
         || var0.method_31574(class_1802.field_16539)
         || var0.method_31574(class_1802.field_22016)
         || var0.method_31574(class_1802.field_17346)) {
         return "Тёплый огонёк! Сразу уютнее стало!";
      }

      if (var0.method_31574(class_1802.field_28354)) {
         return "Ооо, аксолотль в ведёрке! Не урони малыша!";
      }

      if (var0.method_31574(class_1802.field_8705) || var0.method_31574(class_1802.field_8103)) {
         return var0.method_31574(class_1802.field_8103) ? "Мяу! Молочко! А мне нальёшь чуть-чуть?" : "Ведро воды всегда выручит на высоте и в лаве!";
      }

      if (var0.method_31574(class_1802.field_8187)) {
         return "Ой, аккуратнее с лавой! Держи подальше от моей шерсти!";
      }

      if (var0.method_31574(class_1802.field_8634) || var0.method_31574(class_1802.field_8449) || var0.method_31574(class_1802.field_8894)) {
         return "Ого, пахнет Эндом и Незером! Нас ждёт большое приключение!";
      }

      if (!var0.method_31574(class_1802.field_8574) && !var0.method_31574(class_1802.field_8436) && !var0.method_31574(class_1802.field_8150)) {
         if (var0.method_57826(class_9334.field_52175) || class_7923.field_41178.method_10221(var0.method_7909()).method_12832().startsWith("music_disc")) {
            return "Пластинка! Давай включим в проигрывателе, я потанцую!";
         } else if (var0.method_31574(class_1802.field_8251)
            || var0.method_31574(class_1802.field_8204)
            || var0.method_31574(class_1802.field_8895)
            || var0.method_31574(class_1802.field_8557)) {
            return "Штурман на месте! С тобой точно не заблудимся!";
         } else if (var0.method_31573(class_3489.field_16444)) {
            return "О, кроватка! Если устанем в пути — сразу устроим привал!";
         } else if (var0.method_31574(class_1802.field_8719) || var0.method_31574(class_1802.field_8448)) {
            return "Ого, поводок или бирка! Кого-то приручать собираемся?";
         } else if (var0.method_31574(class_1802.field_8626)) {
            return "Эээ, динамит?! Только не взрывай наш дом, пожалуйста!";
         } else if (var0.method_31574(class_1802.field_8137) || var0.method_31574(class_1802.field_8668) || var0.method_31574(class_1802.field_8840)) {
            return "ВАУ!! Вот это легендарная реликвия! Мы реально крутые!";
         } else if (var0.method_31574(class_1802.field_8377) || var0.method_31574(class_1802.field_8802) || var0.method_31574(class_1802.field_8556)) {
            return "Алмазный инструмент блестит! Выглядит мощно!";
         } else {
            return !var0.method_31574(class_1802.field_8529) && !var0.method_31574(class_1802.field_8674) && !var0.method_31574(class_1802.field_8598)
               ? null
               : "Книжечка! Узнаём что-то новое или чары накладываем?";
         }
      } else {
         return "Бутылочка с зельем! Главное не перепутать, где лечебное!";
      }
   }

   private static boolean containsCommandIntent(String var0) {
      return var0.contains("добуд")
         || var0.contains("копа")
         || var0.contains("иди ")
         || var0.contains("пошли")
         || var0.contains("спать")
         || var0.contains("ложись")
         || var0.contains("домой")
         || var0.contains("сундук")
         || var0.contains("пожар")
         || var0.contains("переплав")
         || var0.contains("рыбалк")
         || var0.contains("огород")
         || var0.contains("шахт")
         || var0.contains("стой")
         || var0.contains("хватит")
         || var0.contains("отдай")
         || var0.contains("скинь")
         || var0.contains("возьми")
         || var0.contains("портал")
         || var0.contains("атаку")
         || var0.contains("бей ")
         || var0.contains("тп ")
         || var0.contains("телепорт")
         || var0.contains("ко мне")
         || var0.contains("за мной");
   }

   public static boolean isMoodChat(String var0) {
      return var0 != null && !var0.isEmpty() && !containsCommandIntent(var0)
         ? isMoodInquiry(var0) || isApologyChat(var0) || isPlayerSadChat(var0) || isInsultChat(var0) || isCuteAffectionChat(var0)
         : false;
   }

   private static boolean isMoodInquiry(String var0) {
      return var0.contains("как настроение")
         || var0.equals("как дела")
         || var0.equals("как дела боря")
         || var0.equals("боря как дела")
         || var0.equals("как ты")
         || var0.equals("боря как ты")
         || var0.contains("ты злишься")
         || var0.contains("ты обиделся")
         || var0.contains("ты грустишь")
         || var0.contains("что с тобой")
         || var0.contains("почему грустный")
         || var0.contains("почему злой");
   }

   private static boolean isApologyChat(String var0) {
      return var0.contains("прости")
         || var0.contains("извини")
         || var0.contains("сорян")
         || var0.contains("сорри")
         || var0.contains("не обижайся")
         || var0.contains("не злись")
         || var0.contains("не грусти")
         || var0.contains("давай мириться")
         || var0.equals("мир")
         || var0.equals("мир боря")
         || var0.equals("боря мир");
   }

   private static boolean isPlayerSadChat(String var0) {
      return var0.contains("мне грустно")
         || var0.contains("я грущу")
         || var0.contains("плохой день")
         || var0.contains("мне одиноко")
         || var0.contains("я устал")
         || var0.contains("я устала");
   }

   private static boolean isInsultChat(String var0) {
      return var0.contains("ты тупой")
         || var0.contains("ты дурак")
         || var0.contains("плохой кот")
         || var0.contains("бесишь")
         || var0.contains("отвали")
         || var0.contains("ненавижу тебя")
         || var0.contains("глупый кот")
         || var0.contains("тупой боря");
   }

   private static boolean isCuteAffectionChat(String var0) {
      return var0.contains("ты милый")
         || var0.contains("какой милый")
         || var0.contains("хороший кот")
         || var0.contains("люблю тебя")
         || var0.contains("ты лучший")
         || var0.contains("помурчи")
         || var0.contains("кис кис");
   }

   public static void tryHandleMoodChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 24.0);
         if (var3 != null && !var3.погиб() && !var3.вОбмороке()) {
            long var4 = var0.method_8510();
            BoryaHumanBehaviorHelper.HumanState var6 = STATES.computeIfAbsent(var3.method_5667(), var0x -> new BoryaHumanBehaviorHelper.HumanState());
            class_243 var7 = var1.method_33571();
            BoryaHumanBehaviorHelper.Mood var8 = getMood(var3);
            if (isMoodInquiry(var2)) {
               int var9 = Math.round(var3.method_6032());
               int var10 = Math.round(var3.method_6063());
               switch (var8) {
                  case CUTE_AFFECTION:
                     var0.method_8396(null, var3.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.36F, 1.06F);
                     AddonSpeech.speakExact(var3, "Мурр! Всё отлично, рядом с тобой хорошо!", "радость", 9, null, var7);
                     break;
                  case PLAYFUL:
                     AddonSpeech.speakExact(
                        var3, "Настроение огонь! Полон сил (" + var9 + "/" + var10 + " хп), хоть прямо сейчас прыгать и бегать!", "радость", 9, null, var7
                     );
                     break;
                  case SAD:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 12, 3.0F);
                     AddonSpeech.speakExact(var3, "Грустновато что-то сегодня, но когда ты спрашиваешь, уже теплее.", "грусть", 12, null, var7);
                     break;
                  case SULKING:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 13, 3.0F);
                     AddonSpeech.speakExact(var3, "Обиделся немного. Погладь за ушком или помирись со мной!", "ворчит", 13, null, var7);
                     break;
                  case ANGRY:
                     BoryaReactionAnimHelper.playEyeTrickSilent(var3, 11, 3.0F);
                     AddonSpeech.speakExact(var3, "Злюсь я еще! Уши до сих пор прижаты, лучше извинись.", "ворчит", 11, null, var7);
                     break;
                  default:
                     if (var3.method_6063() > 0.0F && var3.method_6032() < var3.method_6063() * 0.55F) {
                        AddonSpeech.speakExact(var3, "Чуть поцарапали (" + var9 + "/" + var10 + " хп), но с тобой держусь отлично!", "спокойно", 3, null, var7);
                     } else {
                        AddonSpeech.speakExact(var3, "Все отлично, полон сил и спокоен! Спасибо, что спросил!", "радость", 9, null, var7);
                     }
               }
            } else if (isApologyChat(var2)) {
               var6.hitCounter = 0;
               clearLegacyGrudge(var3);
               setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1100L);
               var0.method_8396(null, var3.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.42F, 1.08F);
               var0.method_14199(class_2398.field_11201, var3.method_23317(), var3.method_23318() + 1.85, var3.method_23321(), 5, 0.32, 0.22, 0.32, 0.02);
               if (var3.method_24828() && canPlayEmoteSafely(var3)) {
                  var6.joyHopsRemaining = 1;
                  var6.nextJoyHopTick = var4;
               }

               AddonSpeech.speakExact(var3, APOLOGY_FORGIVE_LINES[RNG.nextInt(APOLOGY_FORGIVE_LINES.length)], "радость", 9, null, var7);
            } else if (isPlayerSadChat(var2)) {
               setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1200L);
               var0.method_8396(null, var3.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.4F, 1.02F);
               var0.method_14199(class_2398.field_11201, var3.method_23317(), var3.method_23318() + 1.85, var3.method_23321(), 4, 0.3, 0.2, 0.3, 0.02);
               AddonSpeech.speakExact(var3, PLAYER_SAD_COMFORT_LINES[RNG.nextInt(PLAYER_SAD_COMFORT_LINES.length)], "спокойно", 0, null, var7);
            } else if (!isInsultChat(var2)) {
               if (isCuteAffectionChat(var2)) {
                  var6.hitCounter = 0;
                  clearLegacyGrudge(var3);
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.CUTE_AFFECTION, var4 + 1300L);
                  var0.method_8396(null, var3.method_24515(), class_3417.field_14741, class_3419.field_15248, 0.44F, 1.08F);
                  var0.method_14199(class_2398.field_11201, var3.method_23317(), var3.method_23318() + 1.85, var3.method_23321(), 5, 0.32, 0.22, 0.32, 0.02);
                  AddonSpeech.speakExact(var3, AFFECTION_CUTE_LINES[RNG.nextInt(AFFECTION_CUTE_LINES.length)], "радость", 7, null, var7);
               }
            } else {
               if (var8 != BoryaHumanBehaviorHelper.Mood.SULKING && var8 != BoryaHumanBehaviorHelper.Mood.ANGRY) {
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.SULKING, var4 + 750L);
                  var0.method_8396(null, var3.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.45F, 0.78F);
                  var0.method_14199(class_2398.field_11251, var3.method_23317(), var3.method_23318() + 1.45, var3.method_23321(), 3, 0.22, 0.18, 0.22, 0.02);
                  AddonSpeech.speakExact(var3, INSULT_SULK_LINES[RNG.nextInt(INSULT_SULK_LINES.length)], "ворчит", 13, null, var7);
               } else {
                  setMood(var3, var0, var6, BoryaHumanBehaviorHelper.Mood.ANGRY, var4 + 900L);
                  var0.method_8396(null, var3.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.45F, 1.15F);
                  var0.method_14199(class_2398.field_11251, var3.method_23317(), var3.method_23318() + 1.45, var3.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
                  AddonSpeech.speakExact(var3, INSULT_ANGRY_LINES[RNG.nextInt(INSULT_ANGRY_LINES.length)], "ворчит", 11, null, var7);
               }
            }
         }
      }
   }

   private static void setMood(BoryaEntity var0, class_3218 var1, BoryaHumanBehaviorHelper.HumanState var2, BoryaHumanBehaviorHelper.Mood var3, long var4) {
      var2.mood = var3;
      var2.moodUntilTick = var4;
      var2.nextMoodVisualTick = 0L;
      if ((var3 == BoryaHumanBehaviorHelper.Mood.SULKING || var3 == BoryaHumanBehaviorHelper.Mood.ANGRY)
         && var0.method_5624()
         && var3 == BoryaHumanBehaviorHelper.Mood.SULKING) {
         var0.method_5728(false);
      }

      tickPersistentMoodVisuals(var0, var1, var2, var1.method_8510());
   }

   private static boolean canPlayEmoteSafely(BoryaEntity var0) {
      if (!var0.method_5805() || var0.погиб() || var0.вОбмороке() || var0.method_6113() || var0.method_5765()) {
         return false;
      } else {
         return var0.method_5771() || var0.method_5809() || var0.method_40071()
            ? false
            : !BoryaPetHelper.isAnyPetSessionActive(var0) && !BoryaFriendAnimHelper.isActive(var0) && !BoryaAfkAnimHelper.isPlayingAfkAnim(var0);
      }
   }

   private static boolean isBubbleBusy(BoryaEntity var0) {
      try {
         return var0.bubble() != null && var0.bubble().говорит();
      } catch (Throwable var2) {
         return false;
      }
   }

   private static boolean hasNearCampfire(class_3218 var0, class_2338 var1, int var2) {
      return CoreBugFixHooks.hasBlockEntityNearby(var0, var1, var2, 2, 2, var0x -> {
         if (!(var0x instanceof class_3924) && !(var0x instanceof class_2609)) {
            return false;
         }

         class_2680 var1x = var0x.method_11010();
         return !var1x.method_28498(class_2741.field_12548) || Boolean.TRUE.equals(var1x.method_11654(class_2741.field_12548));
      });
   }

   private static void suppressLegacyCrouchGreet(BoryaEntity var0, long var1) {
      try {
         if (!buddyReflectInit) {
            buddyReflectInit = true;
            buddyStatesField = BuddyLifeHelper.class.getDeclaredField("STATES");
            buddyStatesField.setAccessible(true);
         }

         if (buddyStatesField == null) {
            return;
         }

         if (buddyStatesField.get(null) instanceof Map var4) {
            Object var5 = var4.get(var0.method_5667());
            if (var5 != null) {
               if (buddyNextCrouchField == null) {
                  Field var6 = var5.getClass().getDeclaredField("nextCrouchGreetTick");
                  var6.setAccessible(true);
                  Field var7 = var5.getClass().getDeclaredField("boryaCrouchUntilTick");
                  var7.setAccessible(true);
                  buddyNextCrouchField = var6;
                  buddyCrouchUntilField = var7;
               }

               buddyNextCrouchField.setLong(var5, var1 + 200L);
               if (buddyCrouchUntilField.getLong(var5) > 0L) {
                  buddyCrouchUntilField.setLong(var5, 0L);
               }
            }
         }
      } catch (Throwable var8) {
      }
   }

   private static void clearLegacyGrudge(BoryaEntity var0) {
      try {
         var0.обиделсяДо(0L);
      } catch (Throwable var8) {
      }

      try {
         if (!emoReflectInit) {
            emoReflectInit = true;
            emoStatesField = PlayerEmotionAndReactionsHelper.class.getDeclaredField("STATES");
            emoStatesField.setAccessible(true);
         }

         if (emoStatesField == null) {
            return;
         }

         if (emoStatesField.get(null) instanceof Map var2) {
            Object var3 = var2.get(var0.method_5667());
            if (var3 != null) {
               if (emoSadUntilField == null) {
                  Field var4 = var3.getClass().getDeclaredField("sadUntilTick");
                  var4.setAccessible(true);
                  Field var5 = var3.getClass().getDeclaredField("recentPlayerHits");
                  var5.setAccessible(true);
                  Field var6 = var3.getClass().getDeclaredField("announcedForgiven");
                  var6.setAccessible(true);
                  emoSadUntilField = var4;
                  emoRecentHitsField = var5;
                  emoForgivenField = var6;
               }

               emoSadUntilField.setLong(var3, 0L);
               emoRecentHitsField.setInt(var3, 0);
               emoForgivenField.setBoolean(var3, true);
            }
         }
      } catch (Throwable var7) {
      }
   }

   private static final class HumanState {
      BoryaHumanBehaviorHelper.Mood mood = BoryaHumanBehaviorHelper.Mood.CALM;
      long moodUntilTick = 0L;
      int hitCounter = 0;
      long lastPlayerHitTick = -9999L;
      int onGroundTicks = 0;
      long lastSprintJumpTick = -9999L;
      Route cachedChordRoute = null;
      int cachedChordStep = -1;
      int cachedFurthestK = -1;
      long cachedChordTick = -9999L;
      int crouchReplyRemaining = 0;
      long nextCrouchToggleTick = 0L;
      boolean crouchHeld = false;
      long crouchHoldMirrorUntilTick = 0L;
      long nextCrouchSpeechTick = 0L;
      int joyHopsRemaining = 0;
      long nextJoyHopTick = 0L;
      boolean playerWasSneaking = false;
      int playerSneakHoldTicks = 0;
      int playerCrouchBurst = 0;
      long crouchWindowStartTick = -9999L;
      long nextCrouchReactTick = 0L;
      boolean playerWasOnGround = true;
      int playerJumpBurst = 0;
      long jumpWindowStartTick = -9999L;
      long nextJumpReactTick = 0L;
      boolean playerWasSwinging = false;
      long nextWaveReactTick = 0L;
      long nextWaveSpeechTick = 0L;
      long nextDropPeekTick = 0L;
      long nextGazeMirrorTick = 0L;
      long nextJukeboxGrooveTick = 0L;
      long nextJukeboxScanTick = 0L;
      boolean nearJukebox = false;
      boolean bagRummageActive = false;
      int bagRummageStepsLeft = 0;
      int bagRummageSwappedSlot = -1;
      int bagRummageLastPickedSlot = -1;
      class_1799 bagRummageExpectedHand = class_1799.field_8037;
      long bagRummageNextStepTick = 0L;
      long nextBagRummageAllowedTick = 0L;
      class_2338 rainWindowPos = null;
      class_2338 rainStandPos = null;
      class_243 rainOutsidePoint = null;
      long rainWindowWalkUntilTick = 0L;
      long rainWindowGazeUntilTick = 0L;
      boolean rainWindowArrived = false;
      long nextRainWindowAllowedTick = 0L;
      long nextRainWindowSpeechTick = 0L;
      int rainExposureTicks = 0;
      long nextCozyPurrTick = 0L;
      long nextMoodVisualTick = 0L;
      long nextPoutLookTick = 0L;
      String lastNoticedItemKey = "";
      long nextItemNoticeTick = 0L;
   }

   public enum Mood {
      CALM,
      CUTE_AFFECTION,
      PLAYFUL,
      SAD,
      SULKING,
      ANGRY;
   }
}
