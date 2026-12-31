package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_7923;

public final class BuddyLifeHelper {
   private static final Map<UUID, BuddyLifeHelper.BuddyState> STATES = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();
   private static final String[] CROUCH_GREET_LINES = new String[]{
      "Привет! Я тоже так умею!", "О, наш секретный знак!", "Хех, понял тебя!", "Мяу! Я с тобой!", "Привет-привет!"
   };
   private static final String[] KILL_PRAISE_LINES = new String[]{
      "Красиво ты его уложил!",
      "Вот это удар был, уважаю!",
      "Отлично сработано!",
      "Ничего себе, чётко ты с ним разобрался!",
      "Хорошая работа! Вместе нам никто не страшен!"
   };
   private static final String[] PLAYER_HURT_EMPATHY = new String[]{
      "Эй, ты цел?! Аккуратнее там!",
      "Ой, больно прилетело! Поешь, я присмотрю по сторонам.",
      "Ого, тебя зацепило! Есть еда восстановиться?",
      "Осторожнее! Не подставляйся так."
   };
   private static final String[] BUILD_WATCH_LINES = new String[]{
      "Красиво строишь! А мне уютный уголок оставишь?", "Интересно, что ты тут строишь. Наблюдаю!", "Мне нравится, как получается! Хороший вкус!"
   };
   private static final String[] SUBTLE_WARM_LINES = new String[]{
      "С тобой правда хорошо. Просто к слову.",
      "Хорошо, что мы вдвоём.",
      "Если устанешь, скажи. Я не спешу.",
      "Мне нравится, как мы справляемся. Даже когда всё идёт криво.",
      "Без тебя тут было бы совсем тихо. Хорошо, что ты есть.",
      "Ты молодец, правда. Рад, что я с тобой."
   };
   private static final String[] CALM_GAZE_LINES = new String[]{"Мрр? Чего так смотришь?", "Всё хорошо?", "Хех, я тут, никуда не делся."};

   private BuddyLifeHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void tick(BoryaEntity var0, class_3218 var1, long var2) {
      if (!BoryaCombatHelper.isUnavailable(var0) && var1 != null) {
         BuddyLifeHelper.BuddyState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BuddyLifeHelper.BuddyState());
         if (var4.boryaCrouchUntilTick > 0L) {
            if (var2 >= var4.boryaCrouchUntilTick) {
               var4.boryaCrouchUntilTick = 0L;
               var0.method_5660(false);
            } else {
               var0.method_5660(true);
            }
         }

         class_3222 var5 = findNearestPlayer(var1, var0, 16.0);
         if (var5 == null) {
            var4.lastPlayerHp = -1.0F;
         } else {
            double var6 = var0.method_5858(var5);
            boolean var8 = var5.method_5715();
            if (var6 <= 49.0 && var0.method_6057(var5) && var8 && !var4.playerWasSneaking) {
               if (var2 - var4.crouchWindowStartTick > 55L) {
                  var4.crouchCount = 0;
                  var4.crouchWindowStartTick = var2;
               }

               var4.crouchCount++;
               if (var4.crouchCount >= 2 && var2 >= var4.nextCrouchGreetTick && !var0.неДоРазговоров()) {
                  var4.crouchCount = 0;
                  var4.nextCrouchGreetTick = var2 + 180L;
                  var4.boryaCrouchUntilTick = var2 + 16L;
                  var0.method_5660(true);
                  PortalAndDimensionHelper.facePointSmoothly(var0, var5.method_33571());
                  var0.eyes().лицоРеплики(9, 4.0F);
                  var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 5, 0.3, 0.25, 0.3, 0.02);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.65F, 1.2F);
                  AddonSpeech.speakExact(var0, CROUCH_GREET_LINES[RNG.nextInt(CROUCH_GREET_LINES.length)], "радость", 9, null, var5.method_33571());
               }
            }

            var4.playerWasSneaking = var8;
            float var9 = var5.method_6032();
            if (var4.lastPlayerHp > 0.0F && true && !var5.method_7325()) {
               float var10 = var4.lastPlayerHp - var9;
               if (var10 >= 4.0F && var9 > 0.0F && var6 <= 196.0 && var2 >= var4.nextEmpathyTick && !var0.неДоРазговоров()) {
                  var4.nextEmpathyTick = var2 + 1000L;
                  var0.eyes().смотреть(var5.method_33571(), false);
                  var0.eyes().лицоРеплики(5, 3.0F);
                  AddonSpeech.speakExact(var0, PLAYER_HURT_EMPATHY[RNG.nextInt(PLAYER_HURT_EMPATHY.length)], "испуг", 5, null, var5.method_33571());
               }
            }

            var4.lastPlayerHp = var9;
            if (var0.method_5968() == null
               && !var0.неДоРазговоров()
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var2)) {
               if (PortalAndDimensionHelper.isOverworld(var1) && var2 >= var4.nextAtmosphereTick) {
                  long var15 = var1.method_8532() % 24000L;
                  int var12 = var15 >= 12600L && var15 < 23200L ? 1 : 0;
                  if (var4.lastDayPhase != -1 && var12 != var4.lastDayPhase && var0.method_23318() >= 55.0) {
                     var4.lastDayPhase = var12;
                     var4.nextAtmosphereTick = var2 + 2400L;
                     if (var12 != 1) {
                        AddonSpeech.speakExact(var0, "Ура, рассвет! Пережили ещё одну ночь вместе!", "радость", 9, null, var5.method_33571());
                        return;
                     }

                     boolean var17 = var0.дом() != null && var0.дом().дом() != null;
                     String var14 = var17 ? "Уже темнеет. Может, домой пойдём?" : "Уже темнеет. Может, факелы поставим?";
                     AddonSpeech.speakExact(var0, var14, "вопрос", 6, null, var5.method_33571());
                     return;
                  }

                  var4.lastDayPhase = var12;
                  boolean var13 = var1.method_8546();
                  if (var13 && !var4.wasThundering && var0.method_23318() >= 55.0) {
                     var4.wasThundering = true;
                     var4.nextAtmosphereTick = var2 + 3000L;
                     AddonSpeech.speakExact(var0, "Ого, гроза! Под крышей бы переждать.", "испуг", 5, null, var5.method_33571());
                     return;
                  }

                  var4.wasThundering = var13;
                  if (var0.method_23318() < 10.0) {
                     if (!var4.reactedDeepCave) {
                        var4.reactedDeepCave = true;
                        var4.nextAtmosphereTick = var2 + 3600L;
                        AddonSpeech.speakExact(var0, "Глубоко забрались. Тихо тут, аж усы шевелятся.", "вопрос", 6, null, var5.method_33571());
                        return;
                     }
                  } else if (var0.method_23318() > 45.0) {
                     var4.reactedDeepCave = false;
                  }

                  if (var12 == 1 && var6 <= 36.0 && isNearLitCampfire(var1, var0.method_24515())) {
                     var4.nextAtmosphereTick = var2 + 4800L;
                     var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.1, var0.method_23321(), 3, 0.25, 0.2, 0.25, 0.01);
                     var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.45F, 1.05F);
                     AddonSpeech.speakExact(var0, "У костра так тепло. Хорошо тут с тобой.", "радость", 9, null, var5.method_33571());
                     return;
                  }
               }

               BoryaCuriosityHelper.tick(var0, var1, var5, var2);
               if (var4.nextCalmGazeTick == 0L) {
                  var4.nextCalmGazeTick = var2 + 1800L;
               }

               if (var4.nextSubtleWarmTick == 0L) {
                  var4.nextSubtleWarmTick = var2 + 6000L + RNG.nextInt(3600);
               }

               if (var6 <= 20.25 && var0.method_6057(var5) && isPlayerLookingAtBorya(var5, var0)) {
                  var4.calmGazeTicks += 4;
                  if (var4.calmGazeTicks >= 72 && var2 >= var4.nextCalmGazeTick) {
                     var4.calmGazeTicks = 0;
                     var4.nextCalmGazeTick = var2 + 7200L;
                     var0.eyes().смотреть(var5.method_33571(), false);
                     var0.eyes().лицоРеплики(4, 3.5F);
                     var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 2, 0.2, 0.15, 0.2, 0.01);
                     var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.4F, 1.12F);
                     AddonSpeech.speakExact(var0, CALM_GAZE_LINES[RNG.nextInt(CALM_GAZE_LINES.length)], "радость", 4, null, var5.method_33571());
                     return;
                  }
               } else {
                  var4.calmGazeTicks = Math.max(0, var4.calmGazeTicks - 4);
               }

               if (var6 <= 64.0 && var2 >= var4.nextSubtleWarmTick && var0.method_6057(var5)) {
                  var4.nextSubtleWarmTick = var2 + 9600L + RNG.nextInt(4800);
                  if (RNG.nextFloat() < 0.35F) {
                     var0.eyes().смотреть(var5.method_33571(), false);
                     var0.eyes().лицоРеплики(4, 3.5F);
                     AddonSpeech.speakExact(var0, SUBTLE_WARM_LINES[RNG.nextInt(SUBTLE_WARM_LINES.length)], "спокойно", 4, null, var5.method_33571());
                     return;
                  }
               }

               class_1799 var16 = var5.method_6047();
               if (var6 <= 64.0 && !var16.method_7960() && var16.method_7909() instanceof class_1747) {
                  var4.playerHoldingBlocksTicks += 4;
                  if (var4.playerHoldingBlocksTicks >= 260 && var2 >= var4.nextBuildWatchTick) {
                     var4.playerHoldingBlocksTicks = 0;
                     var4.nextBuildWatchTick = var2 + 4800L;
                     var0.eyes().смотреть(var5.method_33571(), false);
                     CoreBugFixHooks.handleBuddyBuildWatchSpeak(
                        var0, BUILD_WATCH_LINES[RNG.nextInt(BUILD_WATCH_LINES.length)], "радость", 9, null, var5.method_33571()
                     );
                  }
               } else {
                  var4.playerHoldingBlocksTicks = Math.max(0, var4.playerHoldingBlocksTicks - 4);
               }
            }
         }
      }
   }

   private static boolean isPlayerLookingAtBorya(class_3222 var0, BoryaEntity var1) {
      class_243 var2 = var0.method_5828(1.0F);
      class_243 var3 = var1.method_33571().method_1020(var0.method_33571());
      double var4 = var3.method_1033();
      if (var4 < 0.2) {
         return false;
      }

      double var6 = (var2.field_1352 * var3.field_1352 + var2.field_1351 * var3.field_1351 + var2.field_1350 * var3.field_1350) / var4;
      return var6 >= 0.94;
   }

   public static void onAfterMobDeath(class_1309 var0, class_1282 var1) {
      onAfterMobDamage(var0, var1, 999.0F);
   }

   public static void onAfterMobDamage(class_1309 var0, class_1282 var1, float var2) {
      if (!CoreBugFixHooks.shouldSkipDuplicateMobDamageHook(var0)) {
         BoryaCoopSocialHelper.onLivingDamaged(var0, var1, var2);
         if (var0 != null && var0.method_37908() instanceof class_3218 var3) {
            if (var1 != null) {
               if (var1.method_5529() instanceof BoryaEntity var14) {
                  if (!var0.method_5805() || var0.method_6032() <= 0.01F) {
                     BoryaXpShareHelper.onBoryaKilledMob(var14, var3, var0);
                  }
               } else if (var1.method_5529() instanceof class_3222 var13) {
                  if (CoopHuntHelper.isPeacefulAssistTarget(var0)) {
                     CoopHuntHelper.onPlayerDamagedPeacefulMob(var3, var13, var0);
                  } else {
                     if ((var0 instanceof class_1588 || var0 instanceof class_1569) && var0.method_5805() && var0.method_6032() > 0.01F) {
                        CoopHuntHelper.onPlayerDamagedHostileMob(var3, var13, var0);
                     }

                     if (!var0.method_5805() || !(var0.method_6032() > 0.01F)) {
                        if (var0 instanceof class_1588 var16) {
                           String var6 = class_7923.field_41177.method_10221(var16.method_5864()).method_12832();
                           boolean var7 = "creeper".equals(var6)
                              || "skeleton".equals(var6)
                              || "enderman".equals(var6)
                              || "blaze".equals(var6)
                              || "wither_skeleton".equals(var6)
                              || "ghast".equals(var6)
                              || "piglin_brute".equals(var6)
                              || "hoglin".equals(var6)
                              || "witch".equals(var6)
                              || "ravager".equals(var6)
                              || "phantom".equals(var6);
                           if (var7) {
                              List var8 = var3.method_8390(
                                 BoryaEntity.class,
                                 var13.method_5829().method_1014(14.0),
                                 var0x -> !BoryaCombatHelper.isUnavailable(var0x) && !var0x.неДоРазговоров()
                              );
                              if (!var8.isEmpty()) {
                                 BoryaEntity var9 = (BoryaEntity)var8.get(0);
                                 long var10 = var3.method_8510();
                                 BuddyLifeHelper.BuddyState var12 = STATES.computeIfAbsent(var9.method_5667(), var0x -> new BuddyLifeHelper.BuddyState());
                                 if (var10 >= var12.nextKillPraiseTick) {
                                    var12.nextKillPraiseTick = var10 + 900L;
                                    if (RNG.nextFloat() < 0.65F) {
                                       var9.eyes().смотреть(var13.method_33571(), false);
                                       var9.eyes().лицоРеплики(9, 3.0F);
                                       AddonSpeech.speakExact(
                                          var9, KILL_PRAISE_LINES[RNG.nextInt(KILL_PRAISE_LINES.length)], "радость", 9, null, var13.method_33571()
                                       );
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

   private static boolean isNearLitCampfire(class_3218 var0, class_2338 var1) {
      for (int var2 = -4; var2 <= 4; var2++) {
         for (int var3 = -1; var3 <= 1; var3++) {
            for (int var4 = -4; var4 <= 4; var4++) {
               class_2248 var5 = var0.method_8320(var1.method_10069(var2, var3, var4)).method_26204();
               if (var5 == class_2246.field_17350 || var5 == class_2246.field_23860) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, var2);
   }

   private static final class BuddyState {
      boolean playerWasSneaking;
      int crouchCount;
      long crouchWindowStartTick;
      long boryaCrouchUntilTick;
      long nextCrouchGreetTick;
      float lastPlayerHp = -1.0F;
      long nextEmpathyTick;
      long nextKillPraiseTick;
      int lastDayPhase = -1;
      boolean wasThundering;
      boolean reactedDeepCave;
      long nextAtmosphereTick;
      long nextBuildWatchTick;
      int playerHoldingBlocksTicks;
      long nextSubtleWarmTick;
      long nextCalmGazeTick;
      int calmGazeTicks;
   }
}
