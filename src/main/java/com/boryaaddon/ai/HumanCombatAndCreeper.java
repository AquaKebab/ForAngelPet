package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1829;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5354;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class HumanCombatAndCreeper {
   private static final String[] CREEPER_UPSET_LINES = new String[]{
      "эх, всё-таки бахнул... жалко, не успел уберечь",
      "ой-ой... ну вот, опять воронка. обидно как-то",
      "блин, рванул-таки зелёный... аж настроение пропало",
      "уф, не уберёг... прости, я правда старался его отвести",
      "ну зачем он так громко... теперь яму засыпать, грустно",
      "эх, чуть-чуть не хватило... не люблю когда они взрываются",
      "ой, дымится всё... аж усы поникли от такого",
      "эх, проглядел зелёного... обидно, хорошо хоть целы",
      "бум и всё разлетелось... ну вот, испортил всю полянку",
      "мда, крипер своего добился... ладно, в следующий раз подальше отойду",
      "ух, аж сердце ёкнуло... жаль что не вышло его остановить",
      "опять эта зелёная зараза рванула... прямо руки опускаются",
      "эх... такая тишина была, и на тебе — бабах. грустно",
      "прости, не вышло его удержать... самому неприятно, честное слово",
      "ну вот, дыра в земле и пыль в носу... не задалось с этим крипером",
      "эх, рванул всё-таки... пойду потише, а то совсем расстроился"
   };
   private static final String[] CREEPER_UPSET_VOICES = new String[]{"ворчит", "ворчит", "ворчит", "испуг"};
   private static final int[] CREEPER_UPSET_FACES = new int[]{12, 12, 14, 5};
   private static final String[] CREEPER_CAUTION_LINES = new String[]{
      "тихо-тихо, там крипер... отойду подальше, не дай бог рванёт",
      "зелёный шипун рядом, держим дистанцию!",
      "аккуратнее, крипер близко — лучше обойдём стороной",
      "не подхожу к нему близко, пусть сам сдувается!",
      "стой, там крипер! не лезем вплотную, чтобы не бахнул"
   };
   private static final String[] CREEPER_SHOVE_LINES = new String[]{
      "отойди от него, крипер!!", "аккуратнее! оттолкнул его, отходим оба!", "не лезь к нам, зелёный! отходим подальше!"
   };
   private static final Map<UUID, List<Integer>> UPSET_BAGS = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_UPSET_INDEX = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_RETREAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, HumanCombatAndCreeper.CombatPatternState> COMBAT_PATTERNS = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> LAST_RETREAT_STRIKE_TICK = new ConcurrentHashMap<>();

   private HumanCombatAndCreeper() {
   }

   public static void clearAll() {
      UPSET_BAGS.clear();
      LAST_UPSET_INDEX.clear();
      LAST_RETREAT_TICK.clear();
      COMBAT_PATTERNS.clear();
      LAST_RETREAT_STRIKE_TICK.clear();
   }

   private static int nextUpsetLineIndex(UUID var0) {
      List var1 = UPSET_BAGS.computeIfAbsent(var0, var0x -> new ArrayList<>());
      if (var1.isEmpty()) {
         for (int var2 = 0; var2 < CREEPER_UPSET_LINES.length; var2++) {
            var1.add(var2);
         }

         Collections.shuffle(var1, RNG);
         Integer var3 = LAST_UPSET_INDEX.get(var0);
         if (var3 != null && var1.size() > 1 && ((Integer)var1.get(var1.size() - 1)).equals(var3)) {
            Collections.swap(var1, 0, var1.size() - 1);
         }
      }

      int var4 = (Integer)var1.remove(var1.size() - 1);
      LAST_UPSET_INDEX.put(var0, var4);
      return var4;
   }

   public static void onCreeperExploded(class_1548 var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var2) {
         List var3 = var2.method_8390(BoryaEntity.class, var0.method_5829().method_1014(20.0), var0x -> var0x.method_5805() && !var0x.вОбмороке());
         if (!var3.isEmpty()) {
            long var4 = var2.method_8510();

            for (Object var7 : var3) {
               AddonBoryaState.Data var8 = AddonBoryaState.of((BoryaEntity)var7);
               var8.creeperAlertUntilTick = 0L;
               var8.creeperShameUntilTick = var4 + 160L;
               double var9 = ((BoryaEntity)var7).meters().value("энергия");
               if (var9 > 0.25) {
                  ((BoryaEntity)var7).meters().set("энергия", Math.max(0.25, var9 - 0.015));
               }

               ((BoryaEntity)var7).eyes().смотреть(var0.method_19538(), false);
               ((BoryaEntity)var7).eyes().лицоРеплики(12, 3.5F);
               var2.method_14199(
                  class_2398.field_11251,
                  ((BoryaEntity)var7).method_23317(),
                  ((BoryaEntity)var7).method_23318() + 1.0,
                  ((BoryaEntity)var7).method_23321(),
                  6,
                  0.25,
                  0.3,
                  0.25,
                  0.02
               );
               var2.method_8396((class_1657)null, ((BoryaEntity)var7).method_24515(), class_3417.field_15051, class_3419.field_15254, 0.55F, 0.85F);
               if (var4 >= var8.nextCreeperStopLineTick && !((BoryaEntity)var7).method_6113()) {
                  var8.nextCreeperStopLineTick = var4 + 80L;
                  int var11 = nextUpsetLineIndex(((BoryaEntity)var7).method_5667());
                  String var12 = CREEPER_UPSET_LINES[var11];
                  String var13 = CREEPER_UPSET_VOICES[var11 % CREEPER_UPSET_VOICES.length];
                  int var14 = CREEPER_UPSET_FACES[var11 % CREEPER_UPSET_FACES.length];
                  String var15 = var11 % 4 == 0 ? "SHOCK_BACK" : null;
                  AddonSpeech.speakExact((BoryaEntity)var7, var12, var13, var14, var15, var0.method_19538());
               }
            }
         }
      }
   }

   public static void tickFast(BoryaEntity var0) {
      if (var0.method_37908() instanceof class_3218 var2 && var0.method_5805()) {
         long var3 = var2.method_8510();
         AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
         boolean var6 = var0.method_6113();
         if (var5.wasSleeping && !var6 && !var0.вОбмороке()) {
            class_3222 var7 = findNearestPlayer(var2, var0, 24.0);
            class_243 var8 = var7 != null ? var7.method_33571() : null;
            AddonSpeech.speak(var0, AddonSpeech.Group.WAKE_UP, var8, true, 100L);
         }

         var5.wasSleeping = var6;
         if (!var0.вОбмороке() && !var6) {
            boolean var9 = var0.method_5799();
            if (!var5.wasInWater && var9 && var3 >= var5.nextWetReactTick) {
               var5.nextWetReactTick = var3 + 260L;
               AddonSpeech.speak(var0, AddonSpeech.Group.WATER_WET_CAT, (class_243)null, true, 120L);
            }

            var5.wasInWater = var9;
            tickAntiCreeperUrgent(var0, var2, var5, var3);
            RainWaterHelper.tick(var0, var2, var3);
            PortalAndDimensionHelper.tickFast(var0, var2, var3);
         }
      }
   }

   public static void tickAntiCreeperUrgent(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2, long var3) {
      var2.creeperAlertUntilTick = 0L;
      HumanCombatAndCreeper.CombatPatternState var5 = COMBAT_PATTERNS.get(var0.method_5667());
      if (!ElytraFlightHelper.isFlying(var0) && !isHidingOrEnclosed(var0, var1)) {
         class_3222 var6 = findNearestPlayer(var1, var0, 16.0);
         List var7 = var1.method_8390(
            class_1548.class,
            var0.method_5829().method_1009(11.0, 4.0, 11.0),
            var3x -> var3x.method_5805()
               && hasUnobstructedLine(var1, var0, var3x)
               && (
                  var3x.method_7007() > 0
                     || var3x.method_7000()
                     || var0.method_5858(var3x) <= 36.0
                     || var6 != null && var6.method_5858(var3x) <= 16.0 && var0.method_5858(var3x) <= 100.0
               )
         );
         if (var7.isEmpty()) {
            if (var5 != null && var5.creeperShieldRaised) {
               var5.creeperShieldRaised = false;
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }
            }
         } else {
            class_1548 var8 = (class_1548)var7.get(0);

            for (Object var10 : var7) {
               boolean var11 = isCreeperSwelling((class_1548)var10);
               boolean var12 = isCreeperSwelling(var8);
               if (var11 && !var12) {
                  var8 = (class_1548)var10;
               } else if (var11 == var12 && var0.method_5858((class_1297)var10) < var0.method_5858(var8)) {
                  var8 = (class_1548)var10;
               }
            }

            double var16 = var0.method_5858(var8);
            boolean var17 = isCreeperSwelling(var8);
            if (var17) {
               if (var16 <= 72.25) {
                  var0.eyes().вздрогнуть(var8.method_33571(), 24);
                  float var18 = var8.method_7003(1.0F);
                  if (var18 >= 0.85F && var16 <= 20.25 && var0.щитМожно()) {
                     var0.method_5988().method_6230(var8.method_23317(), var8.method_33571().field_1351, var8.method_23321(), 60.0F, 45.0F);
                     var0.поднятьЩит();
                     COMBAT_PATTERNS.computeIfAbsent(var0.method_5667(), var0x -> new HumanCombatAndCreeper.CombatPatternState()).creeperShieldRaised = true;
                  } else {
                     if (var5 != null && var5.creeperShieldRaised) {
                        var5.creeperShieldRaised = false;
                     }

                     if (var0.щитПоднят() || var0.method_6115() && var0.method_6030().method_31574(class_1802.field_8255)) {
                        var0.опуститьЩит();
                        var0.method_6021();
                     }

                     fleeFromCreeperFast(var0, var1, var8, var3);
                  }
               } else if (var5 != null && var5.creeperShieldRaised) {
                  var5.creeperShieldRaised = false;
                  if (var0.щитПоднят()) {
                     var0.опуститьЩит();
                  }
               }
            } else {
               if (var5 != null && var5.creeperShieldRaised) {
                  var5.creeperShieldRaised = false;
                  if (var0.щитПоднят()) {
                     var0.опуститьЩит();
                  }
               }

               class_1799 var19 = var0.method_6047();
               boolean var13 = !var19.method_7960() && (var19.method_7909() instanceof class_1829 || var19.method_7909() instanceof class_1743);
               if (var6 != null
                  && var6.method_5858(var8) <= 10.25
                  && var16 <= 6.25
                  && hasUnobstructedLine(var1, var0, var8)
                  && var3 >= var2.nextAntiCreeperTick) {
                  var2.nextAntiCreeperTick = var3 + 36L;
                  PortalAndDimensionHelper.facePointSmoothly(var0, var8.method_33571());
                  var0.method_6104(class_1268.field_5808);
                  float var20 = var13 ? Math.min(7.0F, Math.max(3.5F, Снаряжение.урон(var19, var8))) : 2.0F;
                  var8.method_5643(var1.method_48963().method_48812(var0), var20);
                  var8.method_6005(0.65, var0.method_23317() - var8.method_23317(), var0.method_23321() - var8.method_23321());
                  if (var13 && OpenSkills.открыт("fight", "размах")) {
                     var1.method_14199(class_2398.field_11227, var8.method_23317(), var8.method_23318() + 0.9, var8.method_23321(), 1, 0.0, 0.0, 0.0, 0.0);
                     var1.method_8396((class_1657)null, var8.method_24515(), class_3417.field_14706, class_3419.field_15248, 0.85F, 1.0F);
                  } else {
                     var1.method_14199(class_2398.field_11205, var8.method_23317(), var8.method_23318() + 0.9, var8.method_23321(), 4, 0.25, 0.25, 0.25, 0.08);
                     var1.method_8396((class_1657)null, var8.method_24515(), class_3417.field_14999, class_3419.field_15248, 0.85F, 1.05F);
                  }

                  if (var13) {
                     var19.method_7970(1, var0, class_1304.field_6173);
                  }

                  sendRetreat(var0, var1, var8, 6.8, var3);
                  if (var3 >= var2.nextCreeperStopLineTick) {
                     var2.nextCreeperStopLineTick = var3 + 160L;
                     String var15 = CREEPER_SHOVE_LINES[RNG.nextInt(CREEPER_SHOVE_LINES.length)];
                     AddonSpeech.speakExact(var0, var15, "испуг", 5, (String)null, var8.method_33571());
                  }
               } else if (!var13 && var16 <= 9.0 && !hasImmediateNonCreeperThreat(var1, var0, 4.8)
                  || var16 <= 5.76 && !hasImmediateNonCreeperThreat(var1, var0, 3.8)) {
                  var0.eyes().смотреть(var8.method_33571(), false);
                  sendRetreat(var0, var1, var8, 5.2, var3);
                  if (var3 >= var2.nextCreeperStopLineTick && !var0.неДоРазговоров() && var16 <= 12.0) {
                     var2.nextCreeperStopLineTick = var3 + 300L;
                     String var14 = CREEPER_CAUTION_LINES[RNG.nextInt(CREEPER_CAUTION_LINES.length)];
                     AddonSpeech.speakExact(var0, var14, "ворчит", 15, (String)null, var8.method_33571());
                  }
               }
            }
         }
      } else {
         if (var5 != null && var5.creeperShieldRaised) {
            var5.creeperShieldRaised = false;
            if (var0.щитПоднят()) {
               var0.опуститьЩит();
            }
         }
      }
   }

   public static boolean hasImmediateNonCreeperThreat(class_3218 var0, BoryaEntity var1, double var2) {
      return !var0.method_8390(
            class_1588.class,
            var1.method_5829().method_1009(var2, 2.5, var2),
            var1x -> var1x.method_5805() && !(var1x instanceof class_1548) && var1.method_6057(var1x)
         )
         .isEmpty();
   }

   public static class_1308 pickBetterCrowdTarget(BoryaEntity var0, class_1308 var1) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var3) {
         if (var1 instanceof class_1548 var4) {
            boolean var5 = isCreeperSwelling(var4);
            double var6 = var0.method_5858(var4);
            if (!var5 || var6 > 17.64) {
               List var8 = var3.method_8390(
                  class_1588.class,
                  var0.method_5829().method_1009(6.0, 3.0, 6.0),
                  var1x -> var1x.method_5805() && !(var1x instanceof class_1548) && var0.method_6057(var1x)
               );
               Object var9 = null;
               double var10 = Double.MAX_VALUE;

               for (Object var13 : var8) {
                  double var14 = var0.method_5858((class_1297)var13);
                  boolean var16 = ((class_1588)var13).method_5968() == var0;
                  double var17 = var14 - (var16 ? 6.0 : 0.0);
                  if (var17 < var10) {
                     var10 = var17;
                     var9 = var13;
                  }
               }

               if (var9 != null && (var0.method_5858((class_1297)var9) <= 25.0 || var0.method_5858((class_1297)var9) < var6)) {
                  return (class_1308)var9;
               }
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   public static void onBoryaLandedHit(BoryaEntity var0, class_1309 var1, long var2) {
      if (var0 != null && var1 != null) {
         HumanCombatAndCreeper.CombatPatternState var4 = COMBAT_PATTERNS.computeIfAbsent(
            var0.method_5667(), var0x -> new HumanCombatAndCreeper.CombatPatternState()
         );
         if (!var1.method_5667().equals(var4.lastTargetId)) {
            var4.lastTargetId = var1.method_5667();
            var4.hitsOnTarget = 0;
         }

         var4.hitsOnTarget++;
         if (!(var1 instanceof class_1548) && var4.hitsOnTarget >= 2 + RNG.nextInt(2)) {
            var4.hitsOnTarget = 0;
            if (RNG.nextFloat() < 0.55F) {
               var4.microBackstepUntilTick = var2 + 10L + RNG.nextInt(5);
            }
         }
      }
   }

   public static void tickCombatPatterns(BoryaEntity var0, class_1308 var1, long var2) {
      if (var0 != null
         && var1 != null
         && var1.method_5805()
         && var0.method_37908() instanceof class_3218 var5
         && !isHidingOrEnclosed(var0, var5)
         && var0.method_24828()
         && !var0.method_5799()
         && !(var1 instanceof class_1548)) {
         HumanCombatAndCreeper.CombatPatternState var6 = COMBAT_PATTERNS.computeIfAbsent(
            var0.method_5667(), var0x -> new HumanCombatAndCreeper.CombatPatternState()
         );
         if (var2 < var6.shieldBraceUntilTick) {
            if (var0.щитМожно()) {
               var0.поднятьЩит();
            }
         } else {
            if (var6.shieldBraceUntilTick > 0L && var2 >= var6.shieldBraceUntilTick) {
               var6.shieldBraceUntilTick = 0L;
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }
            }

            double var7 = var0.method_5858(var1);
            List var9 = var5.method_8390(
               class_1588.class,
               var0.method_5829().method_1009(3.6, 2.0, 3.6),
               var1x -> var1x.method_5805() && !(var1x instanceof class_1548) && var0.method_6057(var1x)
            );
            if (var9.size() >= 2 && var0.method_6032() < var0.method_6063() * 0.7F && var0.щитМожно() && var2 >= var6.nextShieldBraceTick) {
               var6.shieldBraceUntilTick = var2 + 14L;
               var6.nextShieldBraceTick = var2 + 90L;
               var0.поднятьЩит();
            } else if (var2 >= var6.nextPatternMoveTick) {
               class_243 var10 = var0.method_19538();
               class_243 var11 = var1.method_19538();
               double var12 = var10.field_1352 - var11.field_1352;
               double var14 = var10.field_1350 - var11.field_1350;
               double var16 = Math.hypot(var12, var14);
               if (!(var16 < 0.05)) {
                  double var18 = var12 / var16;
                  double var20 = var14 / var16;
                  if (var2 < var6.microBackstepUntilTick && var7 < 6.25) {
                     double var27 = var18 * 0.14;
                     double var28 = var20 * 0.14;
                     if (isSafeFootStep(var5, var0, var27 * 5.0, var28 * 5.0)) {
                        class_243 var29 = var0.method_18798();
                        var0.method_18800(var29.field_1352 * 0.5 + var27, var29.field_1351, var29.field_1350 * 0.5 + var28);
                     }

                     var6.nextPatternMoveTick = var2 + 2L;
                  } else if (var7 >= 4.0 && var7 <= 27.0) {
                     if (var2 >= var6.nextStrafeFlipTick) {
                        var6.strafeDir = RNG.nextBoolean() ? 1 : -1;
                        var6.nextStrafeFlipTick = var2 + 32L + RNG.nextInt(24);
                     }

                     double var22 = -var20 * var6.strafeDir * 0.09;
                     double var24 = var18 * var6.strafeDir * 0.09;
                     if (isSafeFootStep(var5, var0, var22 * 8.0, var24 * 8.0)) {
                        class_243 var26 = var0.method_18798();
                        var0.method_18800(var26.field_1352 + var22, var26.field_1351, var26.field_1350 + var24);
                        var6.nextPatternMoveTick = var2 + 3L;
                     } else {
                        var6.strafeDir = -var6.strafeDir;
                        var6.nextPatternMoveTick = var2 + 8L;
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isSafeFootStep(class_3218 var0, BoryaEntity var1, double var2, double var4) {
      int var6 = class_3532.method_15357(var1.method_23317() + var2);
      int var7 = var1.method_24515().method_10264();
      int var8 = class_3532.method_15357(var1.method_23321() + var4);
      class_2338 var9 = new class_2338(var6, var7, var8);
      if (!isPassableColumn(var0, var9)) {
         return false;
      }

      for (int var10 = 1; var10 <= 2; var10++) {
         class_2338 var11 = var9.method_10087(var10);
         class_2680 var12 = var0.method_8320(var11);
         if (!var12.method_26227().method_15769()) {
            return false;
         }

         if (!var12.method_26220(var0, var11).method_1110()) {
            return true;
         }
      }

      return false;
   }

   public static void tickForFriendTier4(BoryaEntity var0, class_3218 var1, class_3222 var2, AddonBoryaState.Data var3, long var4, double var6) {
      if (!isHidingOrEnclosed(var0, var1) && var6 <= 144.0 && var2.method_6032() <= var2.method_6063() * 0.4F && var4 >= var3.nextBerserkTick) {
         List var8 = var1.method_8390(class_1588.class, var0.method_5829().method_1009(8.0, 4.0, 8.0), var1x -> var1x.method_5805() && var0.method_6057(var1x));
         if (!var8.isEmpty()) {
            var3.nextBerserkTick = var4 + 800L;
            var0.method_6092(new class_1293(class_1294.field_5904, 160, 0, false, true));
            var0.method_6092(new class_1293(class_1294.field_5907, 160, 0, false, true));
            Object var9 = null;
            double var10 = Double.MAX_VALUE;

            for (Object var13 : var8) {
               if (var13 instanceof class_1308) {
                  ((class_1308)var13).method_5980(var0);
               }

               double var14 = var0.method_5858((class_1297)var13);
               if (!(var13 instanceof class_1548) && var14 <= 6.25) {
                  ((class_1588)var13)
                     .method_6005(0.45, var0.method_23317() - ((class_1588)var13).method_23317(), var0.method_23321() - ((class_1588)var13).method_23321());
               }

               if (!(var13 instanceof class_1548 var16 && isCreeperSwelling(var16)) && var14 < var10) {
                  var10 = var14;
                  var9 = var13;
               }
            }

            if (var9 != null) {
               var0.method_5980((class_1309)var9);
               var0.sendTo(((class_1588)var9).method_24515());
            }

            var0.eyes().лицоРеплики(11, 4.0F);
            var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14938, class_3419.field_15248, 0.85F, 0.9F);
            class_1588 var21 = (class_1588)(var9 != null ? var9 : (class_1588)var8.get(0));
            AddonSpeech.speakExact(var0, "держись, я прикрою!", "злой", 11, (String)null, var21.method_33571());
         }
      }

      if (var6 <= 256.0 && var4 >= var3.nextAmbushWarnTick && !DragonFightHelper.isDragonAlive(var1)) {
         class_243 var17 = var2.method_5720();
         class_243 var18 = new class_243(var17.field_1352, 0.0, var17.field_1350);
         if (var18.method_1027() > 1.0E-4) {
            var18 = var18.method_1029();

            for (Object var11 : var1.method_8390(
               class_1588.class,
               var2.method_5829().method_1009(13.0, 4.0, 13.0),
               var4x -> var4x.method_5805() && var4 >= var3.warnedAmbushMobs.getOrDefault(var4x.method_5667(), 0L) && var0.method_6057(var4x)
            )) {
               class_243 var22 = ((class_1588)var11).method_19538().method_1020(var2.method_19538());
               class_243 var23 = new class_243(var22.field_1352, 0.0, var22.field_1350);
               if (!(var23.method_1027() < 1.0) && var23.method_1029().method_1026(var18) < 0.15) {
                  var3.warnedAmbushMobs.put(((class_1588)var11).method_5667(), var4 + 240L);
                  var3.nextAmbushWarnTick = var4 + 100L;
                  if (var3.warnedAmbushMobs.size() > 48) {
                     var3.warnedAmbushMobs.clear();
                  }

                  ((class_1588)var11).method_6092(new class_1293(class_1294.field_5912, 100, 0, false, false));
                  var0.eyes().вздрогнуть(((class_1588)var11).method_33571(), 45);
                  if (var0.method_5968() == null && !(var11 instanceof class_1548 var24 && isCreeperSwelling(var24))) {
                     var0.method_5980((class_1309)var11);
                  }

                  var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14938, class_3419.field_15254, 0.75F, 1.1F);
                  String var25 = var11 instanceof class_1548 ? "СЗАДИ КРИПЕР!! осторожнее!" : "осторожно, со спины моб подкрался!";
                  AddonSpeech.speakExact(var0, var25, "испуг", 11, (String)null, ((class_1588)var11).method_33571());
                  break;
               }
            }
         }
      }
   }

   public static void onAfterMobDamage(class_1309 var0, class_1282 var1, float var2, float var3, boolean var4) {
      if (!var4 && var0 instanceof class_1588 var5 && var0.method_37908() instanceof class_3218 var7) {
         long var8 = var7.method_8510();
         class_1297 var10 = var1.method_5529();
         if (var10 instanceof BoryaEntity var11) {
            onBoryaLandedHit(var11, var5, var8);
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_LUCK)) {
            if (var10 instanceof class_3222 var15) {
               BoryaEntity var12 = findNearBorya(var7, var15, 16.0);
               if (var12 != null && !var12.method_6113() && !var12.вОбмороке()) {
                  if (canBoryaSafelyTarget(var12, var5)) {
                     var12.method_5980(var5);
                  }

                  AddonBoryaState.Data var13 = AddonBoryaState.of(var12);
                  var13.lastPlayerHitMobId = var5.method_5667();
                  var13.lastPlayerHitTick = var8;
                  if (var5.method_5667().equals(var13.lastBoryaHitMobId) && var8 - var13.lastBoryaHitTick <= 50L && var8 >= var13.nextComboTick) {
                     triggerComboCrit(var7, var5, var15.method_19538(), var3, var13, var8, var15);
                  }
               }
            } else if (var10 instanceof BoryaEntity var16) {
               AddonBoryaState.Data var19 = AddonBoryaState.of(var16);
               var19.lastBoryaHitMobId = var5.method_5667();
               var19.lastBoryaHitTick = var8;
               if (var5.method_5667().equals(var19.lastPlayerHitMobId) && var8 - var19.lastPlayerHitTick <= 50L && var8 >= var19.nextComboTick) {
                  triggerComboCrit(var7, var5, var16.method_19538(), var3, var19, var8, var16);
               }
            }
         }

         if (var10 instanceof BoryaEntity var17) {
            float var20 = PortalAndDimensionHelper.bonusDamageForDimensionSkills(var17, var5, var3);
            if (var20 > 0.2F && var0.method_5805()) {
               float var22 = Math.max(0.5F, var0.method_6032() - var20);
               if (var22 < var0.method_6032()) {
                  var0.method_6033(var22);
               }
            }
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_TEAMWORK)) {
            if (var10 instanceof class_3222 var18) {
               if (findNearBorya(var7, var18, 14.0) != null) {
                  float var23 = var3 * 0.15F;
                  if (var23 > 0.25F && var0.method_5805()) {
                     float var14 = Math.max(0.5F, var0.method_6032() - var23);
                     if (var14 < var0.method_6032()) {
                        var0.method_6033(var14);
                     }
                  }
               }
            } else if (var10 instanceof BoryaEntity var21 && !var7.method_18467(class_3222.class, var21.method_5829().method_1014(14.0)).isEmpty()) {
               float var24 = var3 * 0.15F;
               if (var24 > 0.25F && var0.method_5805()) {
                  float var25 = Math.max(0.5F, var0.method_6032() - var24);
                  if (var25 < var0.method_6032()) {
                     var0.method_6033(var25);
                  }
               }
            }
         }
      }
   }

   public static void triggerComboCrit(class_3218 var0, class_1588 var1, class_243 var2, float var3, AddonBoryaState.Data var4, long var5, class_1297 var7) {
      var4.nextComboTick = var5 + 60L;
      float var8 = Math.max(1.5F, var3 * 0.25F);
      if (var1.method_5805()) {
         float var9 = Math.max(0.5F, var1.method_6032() - var8);
         if (var9 < var1.method_6032()) {
            var1.method_6033(var9);
         }
      }

      var1.method_6005(0.4, var2.field_1352 - var1.method_23317(), var2.field_1350 - var1.method_23321());
      boolean var11;
      if (var7 instanceof class_1309 var10 && !var10.method_6047().method_7960() && var10.method_6047().method_7909() instanceof class_1829) {
         var11 = true;
      } else {
         var11 = false;
      }

      boolean var12 = var11;
      if (var12) {
         var0.method_14199(class_2398.field_11227, var1.method_23317(), var1.method_23318() + 0.9, var1.method_23321(), 1, 0.0, 0.0, 0.0, 0.0);
      }

      var0.method_14199(class_2398.field_11205, var1.method_23317(), var1.method_23318() + 0.9, var1.method_23321(), 6, 0.3, 0.3, 0.3, 0.12);
      var0.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15016, class_3419.field_15248, 0.85F, 1.1F);
   }

   public static boolean isCreeperSwelling(class_1548 var0) {
      return var0.method_5805() && (var0.method_7007() > 0 || var0.method_7000());
   }

   private static boolean canBoryaSafelyTarget(BoryaEntity var0, class_1588 var1) {
      if (var1 instanceof class_1548 var2) {
         if (isCreeperSwelling(var2)) {
            return false;
         }

         class_1799 var3 = var0.method_6047();
         return !var3.method_7960() && (var3.method_7909() instanceof class_1829 || var3.method_7909() instanceof class_1743) && var0.method_6057(var2);
      } else {
         return true;
      }
   }

   private static boolean isHidingOrEnclosed(BoryaEntity var0, class_3218 var1) {
      if (Foe.вНоре(var0)) {
         return true;
      } else {
         return var0.tasks() != null && var0.tasks().current() instanceof Foe ? true : isEnclosedInShelter(var1, var0.method_24515());
      }
   }

   private static boolean isEnclosedInShelter(class_3218 var0, class_2338 var1) {
      int[][] var2 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

      for (int[] var6 : var2) {
         class_2338 var7 = var1.method_10069(var6[0], 0, var6[1]);
         if (isPassableColumn(var0, var7) || isPassableColumn(var0, var7.method_10084())) {
            return false;
         }
      }

      return true;
   }

   private static boolean isPassableColumn(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1);
      class_2680 var3 = var0.method_8320(var1.method_10084());
      return var2.method_26220(var0, var1).method_1110()
         && var2.method_26227().method_15769()
         && var3.method_26220(var0, var1.method_10084()).method_1110()
         && var3.method_26227().method_15769();
   }

   private static boolean hasUnobstructedLine(class_3218 var0, BoryaEntity var1, class_1297 var2) {
      if (!var1.method_6057(var2)) {
         return false;
      }

      class_243 var3 = var1.method_33571();
      class_243 var4 = var2.method_33571();
      class_3965 var5 = var0.method_17742(new class_3959(var3, var4, class_3960.field_17558, class_242.field_1348, var1));
      return var5.method_17783() == class_240.field_1333;
   }

   public static void fleeFromCreeperFast(BoryaEntity var0, class_3218 var1, class_1548 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805()) {
         if (var0.щитПоднят() || var0.method_6115() && var0.method_6030().method_31574(class_1802.field_8255)) {
            var0.опуститьЩит();
            var0.method_6021();
         }

         double var5 = var0.method_5858(var2);
         float var7 = var2.method_7003(1.0F);
         AddonBoryaState.Data var8 = AddonBoryaState.of(var0);
         if (var5 <= 10.89 && var7 < 0.45F && var3 >= var8.nextAntiCreeperTick && hasUnobstructedLine(var1, var0, var2)) {
            var8.nextAntiCreeperTick = var3 + 26L;
            var0.method_6104(class_1268.field_5808);
            var2.method_6005(0.95, var0.method_23317() - var2.method_23317(), var0.method_23321() - var2.method_23321());
            var1.method_8396((class_1657)null, var2.method_24515(), class_3417.field_14999, class_3419.field_15248, 0.85F, 1.05F);
         }

         class_2338 var9 = findSafeRetreatPos(var0, var1, var2, 9.5);
         Long var10 = LAST_RETREAT_TICK.get(var0.method_5667());
         if (var9 != null && (var10 == null || var3 - var10 >= 5L)) {
            LAST_RETREAT_TICK.put(var0.method_5667(), var3);
            var0.method_5728(true);
            var0.sendTo(var9);
            var0.method_5942().method_6337(var9.method_10263() + 0.5, var9.method_10264(), var9.method_10260() + 0.5, 1.38);
         }

         double var11 = var9 != null ? var9.method_10263() + 0.5 - var0.method_23317() : var0.method_23317() - var2.method_23317();
         double var13 = var9 != null ? var9.method_10260() + 0.5 - var0.method_23321() : var0.method_23321() - var2.method_23321();
         double var15 = Math.hypot(var11, var13);
         if (var15 > 0.05 && var0.method_24828()) {
            double var17 = var11 / var15;
            double var19 = var13 / var15;
            class_2338 var21 = class_2338.method_49637(var0.method_23317() + var17 * 0.9, var0.method_23318(), var0.method_23321() + var19 * 0.9);
            boolean var22 = var1.method_8316(var21).method_15769()
               && var1.method_8316(var21.method_10074()).method_15769()
               && !CoreBugFixHooks.isOverEndVoid(var1, var21);
            if (var22) {
               double var23 = var0.field_5976 ? 0.42 : var0.method_18798().field_1351;
               var0.method_18800(var17 * 0.34, var23, var19 * 0.34);
               var0.field_6037 = true;
            }
         }
      }
   }

   private static void sendRetreat(BoryaEntity var0, class_3218 var1, class_1297 var2, double var3, long var5) {
      Long var7 = LAST_RETREAT_TICK.get(var0.method_5667());
      if (var7 == null || var5 - var7 >= 6L) {
         class_2338 var8 = findSafeRetreatPos(var0, var1, var2, var3);
         if (var8 != null) {
            LAST_RETREAT_TICK.put(var0.method_5667(), var5);
            var0.sendTo(var8);
            var0.method_5942().method_6337(var8.method_10263() + 0.5, var8.method_10264(), var8.method_10260() + 0.5, 1.32);
         }
      }
   }

   private static class_2338 findSafeRetreatPos(BoryaEntity var0, class_3218 var1, class_1297 var2, double var3) {
      class_243 var5 = var0.method_19538();
      class_243 var6 = var2.method_19538();
      double var7 = var5.field_1352 - var6.field_1352;
      double var9 = var5.field_1350 - var6.field_1350;
      double var11 = Math.hypot(var7, var9);
      double var13 = var11 > 0.05 ? Math.atan2(var9, var7) : var0.method_5791() * Math.PI / 180.0;
      int[] var15 = new int[]{0, 28, -28, 56, -56, 85, -85};
      class_2338 var16 = null;
      double var17 = -1.0;
      class_2338 var19 = var0.method_24515();
      int var20 = var19.method_10264();

      for (int var24 : var15) {
         double var25 = var13 + Math.toRadians(var24);
         double var27 = Math.cos(var25);
         double var29 = Math.sin(var25);
         int var31 = (int)Math.round(var27);
         int var32 = (int)Math.round(var29);
         if (var31 != 0 || var32 != 0) {
            class_2338 var33 = var19.method_10069(var31, 0, var32);
            if (!isPassableColumn(var1, var33) && !isPassableColumn(var1, var33.method_10084()) && !isPassableColumn(var1, var33.method_10074())) {
               continue;
            }
         }

         int var44 = class_3532.method_15357(var6.field_1352 + var27 * var3);
         int var34 = class_3532.method_15357(var6.field_1350 + var29 * var3);

         for (int var38 : new int[]{0, 1, -1, 2, -2}) {
            class_2338 var39 = new class_2338(var44, var20 + var38, var34);
            if (isStandable(var1, var39)) {
               double var40 = var39.method_10262(var2.method_24515());
               double var42 = var40 - Math.abs(var24) * 0.15;
               if (var42 > var17) {
                  var17 = var42;
                  var16 = var39;
               }
               break;
            }
         }
      }

      return var16;
   }

   public static boolean hasMeleeWeaponInHandOrBag(BoryaEntity var0) {
      return var0 == null
         ? false
         : ToolCheckHelper.hasWorkingItem(
            var0, var0x -> !var0x.method_7960() && (var0x.method_7909() instanceof class_1829 || var0x.method_7909() instanceof class_1743)
         );
   }

   public static boolean hasHostileNear(class_3218 var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         List var4 = var0.method_8390(class_1588.class, var1.method_5829().method_1009(var2, 3.5, var2), var0x -> {
            if (var0x.method_5805()) {
               if (!(var0x instanceof class_5354 var1x)) {
                  return true;
               }

               if (var1x.method_29511()) {
                  return true;
               }
            }

            return false;
         });
         return !var4.isEmpty();
      } else {
         return false;
      }
   }

   public static void equipBestWeaponForDefense(BoryaEntity var0) {
      if (var0 != null) {
         class_1799 var1 = var0.method_6047();
         if (var1.method_7960() || !(var1.method_7909() instanceof class_1829) && !(var1.method_7909() instanceof class_1743)) {
            class_1263 var2 = var0.bag();
            if (var2 != null) {
               int var3 = -1;
               float var4 = -1.0F;
               int var5 = var2.method_5439();

               for (int var6 = 0; var6 < var5; var6++) {
                  class_1799 var7 = var2.method_5438(var6);
                  if (!var7.method_7960() && (var7.method_7909() instanceof class_1829 || var7.method_7909() instanceof class_1743)) {
                     float var8 = var7.method_7909() instanceof class_1829 ? Снаряжение.силаМеча(var7) + 2.0F : 4.0F;
                     if (var8 > var4) {
                        var4 = var8;
                        var3 = var6;
                     }
                  }
               }

               if (var3 >= 0) {
                  class_1799 var9 = var2.method_5438(var3);
                  var2.method_5447(var3, var1.method_7960() ? class_1799.field_8037 : var1.method_7972());
                  var0.method_6122(class_1268.field_5808, var9.method_7972());
               }
            }
         }
      }
   }

   public static void tickFightingRetreat(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.вОбмороке() && !isEnclosedInShelter(var1, var0.method_24515())) {
         List var2 = var1.method_8390(class_1588.class, var0.method_5829().method_1009(6.0, 2.5, 6.0), var2x -> {
            if (var2x.method_5805()) {
               if (var2x instanceof class_1548 var3x && isCreeperSwelling(var3x)) {
                  return false;
               }

               if (hasUnobstructedLine(var1, var0, var2x)) {
                  return true;
               }
            }

            return false;
         });
         if (!var2.isEmpty()) {
            equipBestWeaponForDefense(var0);
            long var3 = var1.method_8510();
            Long var5 = LAST_RETREAT_STRIKE_TICK.get(var0.method_5667());
            if (var5 == null || var3 - var5 >= 18L) {
               Object var6 = null;
               double var7 = 10.89;

               for (Object var10 : var2) {
                  double var11 = var0.method_5858((class_1297)var10);
                  if (var11 < var7) {
                     var7 = var11;
                     var6 = var10;
                  }
               }

               if (var6 != null) {
                  LAST_RETREAT_STRIKE_TICK.put(var0.method_5667(), var3);
                  class_1799 var13 = var0.method_6047();
                  boolean var14 = !var13.method_7960() && var13.method_7909() instanceof class_1829;
                  boolean var15 = !var13.method_7960() && var13.method_7909() instanceof class_1743;
                  float var12 = var14 ? Math.max(4.0F, Снаряжение.урон(var13, (class_1297)var6)) : (var15 ? 5.5F : 2.0F);
                  PortalAndDimensionHelper.facePointSmoothly(var0, ((class_1588)var6).method_33571());
                  var0.method_6104(class_1268.field_5808);
                  ((class_1588)var6).method_5643(var1.method_48963().method_48812(var0), var12);
                  ((class_1588)var6)
                     .method_6005(0.48, var0.method_23317() - ((class_1588)var6).method_23317(), var0.method_23321() - ((class_1588)var6).method_23321());
                  if (var14 || var15) {
                     var13.method_7970(1, var0, class_1304.field_6173);
                  }

                  var1.method_14199(
                     class_2398.field_11205,
                     ((class_1588)var6).method_23317(),
                     ((class_1588)var6).method_23318() + 0.9,
                     ((class_1588)var6).method_23321(),
                     4,
                     0.25,
                     0.25,
                     0.25,
                     0.08
                  );
                  var1.method_8396(
                     (class_1657)null,
                     ((class_1588)var6).method_24515(),
                     var14 ? class_3417.field_14706 : class_3417.field_14999,
                     class_3419.field_15248,
                     0.8F,
                     1.05F
                  );
               }
            }
         }
      }
   }

   private static boolean isStandable(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1.method_10074());
      if (var2.method_26215() || !var2.method_26227().method_15769()) {
         return false;
      }

      if (var2.method_26220(var0, var1.method_10074()).method_1110()) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1);
      class_2680 var4 = var0.method_8320(var1.method_10084());
      return var3.method_26220(var0, var1).method_1110()
         && var3.method_26227().method_15769()
         && var4.method_26220(var0, var1.method_10084()).method_1110()
         && var4.method_26227().method_15769();
   }

   private static BoryaEntity findNearBorya(class_3218 var0, class_1297 var1, double var2) {
      List var4 = var0.method_8390(BoryaEntity.class, var1.method_5829().method_1014(var2), var0x -> var0x.method_5805() && !var0x.вОбмороке());
      return var4.isEmpty() ? null : (BoryaEntity)var4.get(0);
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      Object var4 = null;
      double var5 = var2 * var2;

      for (Object var8 : var0.method_18456()) {
         if (!((class_3222)var8).method_7325()) {
            double var9 = var1.method_5858((class_1297)var8);
            if (var9 <= var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return (class_3222)var4;
   }

   private static final class CombatPatternState {
      int hitsOnTarget;
      UUID lastTargetId;
      int strafeDir = 1;
      long nextStrafeFlipTick;
      long microBackstepUntilTick;
      long shieldBraceUntilTick;
      long nextShieldBraceTick;
      long nextPatternMoveTick;
      boolean creeperShieldRaised;
   }
}
