package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_2248;
import net.minecraft.class_2266;
import net.minecraft.class_2338;
import net.minecraft.class_2358;
import net.minecraft.class_2398;
import net.minecraft.class_2413;
import net.minecraft.class_243;
import net.minecraft.class_2563;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_3830;
import net.minecraft.class_3922;

public final class BoryaFriendAnimHelper {
   private static final long HIGH_FIVE_COOLDOWN = 400L;
   private static final long HUG_COOLDOWN = 1200L;
   public static final int DUR_HIGH_FIVE = 54;
   public static final int DUR_HUG = 86;
   private static final double HIGH_FIVE_DIST = 1.02;
   private static final double HUG_DIST = 0.68;
   private static final String[] HIGH_FIVE_LINES = new String[]{
      "Дай пять! Лучшая команда на свете!",
      "Хлоп! Отличный настрой!",
      "Есть контакт! Мягкая лапа на удачу!",
      "Пять в ответ! С тобой хоть куда!",
      "Хлоп по лапе! Вот это дружба!",
      "Мягкий хлоп! Мы молодцы!"
   };
   private static final String[] HUG_LINES = new String[]{
      "Мррр! Спасибо за обнимашки, сразу так тепло на душе!",
      "Обнимаю крепко-крепко! Ты самый лучший друг на свете!",
      "Мяу, как уютно! С такими обнимашками ничего не страшно!",
      "Мурр! Моя любимая подзарядка настроения!",
      "Уии, обнимашки! Всегда буду рядом с тобой!",
      "Так тепло! Можно ещё секундочку так постоять?"
   };
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaFriendAnimHelper.Session> SESSIONS = new ConcurrentHashMap<>();
   private static final Map<String, Long> COOLDOWNS = new ConcurrentHashMap<>();

   private BoryaFriendAnimHelper() {
   }

   public static void clearAll() {
      SESSIONS.clear();
      COOLDOWNS.clear();
   }

   public static void pruneStaleSessions(class_3218 var0, long var1) {
      if (!SESSIONS.isEmpty() && var0 != null) {
         SESSIONS.entrySet()
            .removeIf(
               var3 -> {
                  BoryaFriendAnimHelper.Session var4 = var3.getValue();
                  if (var4 == null) {
                     return true;
                  }

                  long var5 = var4.phase == BoryaFriendAnimHelper.Phase.APPROACH ? 160L : var4.durationTicks + 40L;
                  return var1 <= var4.phaseStartTick + var5 && var1 >= var4.phaseStartTick - 20L
                     ? !(var0.method_14190(var3.getKey()) instanceof BoryaEntity var8 && var8.method_5805() && !var8.method_31481())
                     : true;
               }
            );
      }
   }

   public static boolean hasHugHighFiveUnlocked() {
      return AddonSkillsData.has(AddonSkill.FRIEND_HUG_HIGHFIVE);
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && SESSIONS.containsKey(var0.method_5667());
   }

   public static boolean isPlayingScene(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaFriendAnimHelper.Session var1 = SESSIONS.get(var0.method_5667());
      return var1 != null && var1.phase == BoryaFriendAnimHelper.Phase.PLAY;
   }

   public static long getRemainingCooldownTicks(BoryaEntity var0, BoryaFriendAnimHelper.Kind var1, long var2) {
      if (var0 != null && var1 != null) {
         long var4 = COOLDOWNS.getOrDefault(cdKey(var0, var1), 0L);
         return Math.max(0L, var4 - var2);
      } else {
         return 0L;
      }
   }

   public static String formatCooldown(long var0) {
      long var2 = Math.max(1L, (var0 + 19L) / 20L);
      if (var2 >= 60L) {
         long var4 = var2 / 60L;
         long var6 = var2 % 60L;
         return var6 > 0L ? var4 + "м " + var6 + "с" : var4 + "м";
      } else {
         return var2 + "с";
      }
   }

   private static String cdKey(BoryaEntity var0, BoryaFriendAnimHelper.Kind var1) {
      return var0.method_5667() + ":" + var1.name();
   }

   private static int sceneTypeFor(BoryaFriendAnimHelper.Kind var0) {
      return var0 == BoryaFriendAnimHelper.Kind.HUG ? 2 : 1;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaFriendAnimHelper.Session var1 = SESSIONS.remove(var0.method_5667());
         if (var1 != null && var0.method_37908() instanceof class_3218 var2 && var1.phase == BoryaFriendAnimHelper.Phase.PLAY) {
            BoryaPetNetwork.broadcastSocialScene(var2, var0.method_5628(), var1.playerUuid, sceneTypeFor(var1.kind), false, 0, var1.playerYaw);
         }
      }
   }

   public static void cancelByPlayer(class_3222 var0, int var1) {
      if (var0 != null) {
         UUID var2 = var0.method_5667();
         if (var0.method_37908() instanceof class_3218 var3) {
            if (var3.method_8469(var1) instanceof BoryaEntity var7) {
               BoryaFriendAnimHelper.Session var9 = SESSIONS.get(var7.method_5667());
               if (var9 != null && var2.equals(var9.playerUuid)) {
                  cancel(var7);
                  return;
               }
            }

            for (BoryaEntity var10 : var3.method_18467(BoryaEntity.class, var0.method_5829().method_1014(24.0))) {
               BoryaFriendAnimHelper.Session var6 = SESSIONS.get(var10.method_5667());
               if (var6 != null && var2.equals(var6.playerUuid)) {
                  cancel(var10);
               }
            }
         }
      }
   }

   public static boolean isFriendAnimChatCommand(String var0) {
      return var0 != null && !var0.isBlank() ? isHighFivePhrase(var0) || isHugPhrase(var0) : false;
   }

   private static boolean isHighFivePhrase(String var0) {
      return var0.contains("дай пять")
         || var0.contains("дай 5")
         || var0.equals("пять")
         || var0.contains("боря пять")
         || var0.contains("дай лапу")
         || var0.contains("пятюню");
   }

   private static boolean isHugPhrase(String var0) {
      return var0.contains("обним") || var0.contains("обнять") || var0.contains("обниму") || var0.equals("обними");
   }

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 22.0);
         if (var3 == null) {
            var3 = BoryaMultiplayerHelper.findNearestAnyBorya(var0, var1, 14.0);
         }

         if (var3 == null) {
            return false;
         } else if (isHighFivePhrase(var2)) {
            return tryStart(var3, var0, var1, BoryaFriendAnimHelper.Kind.HIGH_FIVE, true);
         } else {
            return isHugPhrase(var2) ? tryStart(var3, var0, var1, BoryaFriendAnimHelper.Kind.HUG, true) : false;
         }
      } else {
         return false;
      }
   }

   public static boolean tryStart(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaFriendAnimHelper.Kind var3, boolean var4) {
      if (var0 == null || var1 == null || var2 == null || var3 == null) {
         return false;
      }

      if (var0.погиб() || var0.вОбмороке() || var0.method_6113()) {
         return false;
      }

      if (!hasHugHighFiveUnlocked()) {
         if (var4) {
            String var12 = var3 == BoryaFriendAnimHelper.Kind.HUG ? "обниматься" : "давать пять";
            AddonSpeech.speakExact(
               var0, "Открой «Дай пять и обнимашки» в ветке Дружбы (ступень 3), и будем " + var12 + "!", "вопрос", 8, null, var2.method_33571()
            );
         }

         return true;
      } else if (!var0.method_5765() && !var2.method_5765() && !var0.method_5799() && !var0.method_6128() && !var2.method_6128()) {
         long var5 = var1.method_8510();
         pruneStaleSessions(var1, var5);
         if (SESSIONS.containsKey(var0.method_5667())) {
            return true;
         }

         for (BoryaFriendAnimHelper.Session var8 : SESSIONS.values()) {
            if (var8 != null && var2.method_5667().equals(var8.playerUuid)) {
               return true;
            }
         }

         long var13 = getRemainingCooldownTicks(var0, var3, var5);
         if (var13 > 0L) {
            if (var4) {
               AddonSpeech.speakExact(var0, "Подожди чуть-чуть, ещё " + formatCooldown(var13) + "!", "спокойно", 9, null, var2.method_33571());
            }

            return true;
         } else {
            BoryaDiaryData.onFriendHugOrHighFive(var1, var2);
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            PortalAndDimensionHelper.interruptCompetingTasks(var0);
            PortalAndDimensionHelper.markPlayerCommandPriority(var0, var5, 130L);
            BoryaAfkAnimHelper.cancel(var0);
            BoryaPetHelper.cancelForBorya(var0);
            BoryaSocialChatHelper.cancelForBorya(var0);
            var0.stop();
            var0.method_5942().method_6340();
            int var9 = var3 == BoryaFriendAnimHelper.Kind.HUG ? 86 : 54;
            BoryaFriendAnimHelper.Session var10 = new BoryaFriendAnimHelper.Session(var3, var2.method_5667(), BoryaFriendAnimHelper.Phase.APPROACH, var5, var9);
            SESSIONS.put(var0.method_5667(), var10);
            boolean var11 = Math.abs(var0.method_23318() - var2.method_23318()) <= 0.55;
            if (var0.method_5858(var2) <= 3.24 && var11) {
               beginPlay(var0, var1, var2, var10, var5);
            } else {
               var0.method_5942().method_6335(var2, 1.24);
            }

            return true;
         }
      } else {
         if (var4) {
            AddonSpeech.speakExact(var0, "Давай сначала встанем на ровную землю!", "вопрос", 8, null, var2.method_33571());
         }

         return true;
      }
   }

   private static boolean isHazardBlock(class_2248 var0) {
      return var0 instanceof class_2358
         || var0 instanceof class_3922
         || var0 instanceof class_2413
         || var0 instanceof class_2266
         || var0 instanceof class_3830
         || var0 instanceof class_2563;
   }

   private static class_243 findSameLevelSpot(BoryaEntity var0, class_3218 var1, class_3222 var2, double var3) {
      class_243 var5 = var0.method_19538().method_1020(var2.method_19538());
      class_243 var6 = new class_243(var5.field_1352, 0.0, var5.field_1350);
      if (var6.method_1027() < 0.04) {
         class_243 var7 = var2.method_5720();
         var6 = new class_243(var7.field_1352, 0.0, var7.field_1350);
      }

      if (var6.method_1027() < 0.001) {
         var6 = new class_243(0.0, 0.0, 1.0);
      } else {
         var6 = var6.method_1029();
      }

      double[] var45 = new double[]{0.0, 25.0, -25.0, 55.0, -55.0, 90.0, -90.0, 135.0, -135.0, 180.0};
      double[] var8 = new double[]{var3, var3 + 0.06};
      double[] var9 = new double[]{0.0, 0.25, -0.25, 0.5, -0.5};

      for (double var13 : var9) {
         double var15 = var2.method_23318() + var13;

         for (double var20 : var45) {
            double var22 = Math.toRadians(var20);
            double var24 = Math.cos(var22);
            double var26 = Math.sin(var22);
            double var28 = var6.field_1352 * var24 - var6.field_1350 * var26;
            double var30 = var6.field_1352 * var26 + var6.field_1350 * var24;

            for (double var35 : var8) {
               double var37 = var2.method_23317() + var28 * var35;
               double var39 = var2.method_23321() + var30 * var35;
               if (var1.method_8587(var0, var0.method_5829().method_989(var37 - var0.method_23317(), var15 - var0.method_23318(), var39 - var0.method_23321()))
                  )
                {
                  class_2338 var41 = class_2338.method_49637(var37, var15 + 0.1, var39);
                  class_2338 var42 = var41.method_10084();
                  class_2338 var43 = class_2338.method_49637(var37, var15 - 0.15, var39);
                  if (var1.method_8316(var41).method_15769()
                     && var1.method_8316(var42).method_15769()
                     && var1.method_8316(var43).method_15769()
                     && !var1.method_8320(var43).method_26220(var1, var43).method_1110()
                     && !isHazardBlock(var1.method_8320(var41).method_26204())
                     && !isHazardBlock(var1.method_8320(var42).method_26204())
                     && !isHazardBlock(var1.method_8320(var43).method_26204())) {
                     return new class_243(var37, var15, var39);
                  }
               }
            }
         }
      }

      return null;
   }

   private static void beginPlay(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaFriendAnimHelper.Session var3, long var4) {
      double var6 = var3.kind == BoryaFriendAnimHelper.Kind.HUG ? 0.68 : 1.02;
      class_243 var8 = findSameLevelSpot(var0, var1, var2, var6);
      if (var8 == null) {
         SESSIONS.remove(var0.method_5667());
         AddonSpeech.speakExact(var0, "Давай на ровное местечко рядом, а то тут тесновато!", "вопрос", 8, null, var2.method_33571());
      } else {
         double var9 = var8.field_1352 - var2.method_23317();
         double var11 = var8.field_1350 - var2.method_23321();
         double var13 = Math.sqrt(var9 * var9 + var11 * var11);
         if (var13 < 0.05) {
            var9 = 0.0;
            var11 = 1.0;
            var13 = 1.0;
         }

         var3.dirX = var9 / var13;
         var3.dirZ = var11 / var13;
         var3.playerStartPos = var2.method_19538();
         var3.boryaAnchorPos = new class_243(var2.method_23317() + var3.dirX * var6, var8.field_1351, var2.method_23321() + var3.dirZ * var6);
         var3.playerYaw = (float)(class_3532.method_15349(var3.dirZ, var3.dirX) * 180.0F / (float)Math.PI) - 90.0F;
         var3.boryaYaw = class_3532.method_15393(var3.playerYaw + 180.0F);
         var3.phase = BoryaFriendAnimHelper.Phase.PLAY;
         var3.phaseStartTick = var4;
         var3.effectApplied = false;
         SESSIONS.put(var0.method_5667(), var3);
         var0.stop();
         var0.method_5942().method_6340();
         var0.method_18799(class_243.field_1353);
         var0.method_5808(var3.boryaAnchorPos.field_1352, var3.boryaAnchorPos.field_1351, var3.boryaAnchorPos.field_1350, var3.boryaYaw, 0.0F);
         applyLockedFacing(var0, var3.boryaYaw, var2);
         long var15 = var3.kind == BoryaFriendAnimHelper.Kind.HUG ? 1200L : 400L;
         COOLDOWNS.put(cdKey(var0, var3.kind), var4 + var15);
         if (var3.kind == BoryaFriendAnimHelper.Kind.HIGH_FIVE) {
            BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.8F);
         } else {
            BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 4.4F);
         }

         BoryaPetNetwork.broadcastSocialScene(var1, var0.method_5628(), var2.method_5667(), sceneTypeFor(var3.kind), true, var3.durationTicks, var3.playerYaw);
      }
   }

   private static void applyLockedFacing(BoryaEntity var0, float var1, class_3222 var2) {
      if (var0 != null) {
         var0.method_36456(var1);
         var0.method_5847(var1);
         var0.field_6283 = var1;
         var0.field_6220 = var1;
         var0.field_6259 = var1;
         if (var2 != null) {
            var0.method_5988().method_6230(var2.method_23317(), var2.method_23320(), var2.method_23321(), 80.0F, 45.0F);
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         BoryaFriendAnimHelper.Session var2 = SESSIONS.get(var0.method_5667());
         if (var2 != null) {
            if (var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113() && !var0.method_5765() && var0.method_5968() == null) {
               class_3222 var3 = var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var2.playerUuid) : null;
               if (var3 != null && var3.method_5805() && var3.method_37908() == var1 && !var3.method_5765() && !(var0.method_5858(var3) > 324.0)) {
                  long var4 = var1.method_8510();
                  int var6 = (int)(var4 - var2.phaseStartTick);
                  if (var2.phase == BoryaFriendAnimHelper.Phase.APPROACH) {
                     boolean var21 = Math.abs(var0.method_23318() - var3.method_23318()) <= 0.55;
                     if (var0.method_5858(var3) <= 3.24 && var21) {
                        beginPlay(var0, var1, var3, var2, var4);
                     } else if (var6 > 80) {
                        cancel(var0);
                     } else {
                        if (var6 % 6 == 0) {
                           var0.method_5942().method_6335(var3, 1.25);
                        }
                     }
                  } else if (var2.playerStartPos != null && var3.method_19538().method_1025(var2.playerStartPos) > 1.44) {
                     cancel(var0);
                  } else if (var6 >= var2.durationTicks) {
                     SESSIONS.remove(var0.method_5667());
                     BoryaPetNetwork.broadcastSocialScene(var1, var0.method_5628(), var2.playerUuid, sceneTypeFor(var2.kind), false, 0, var2.playerYaw);
                  } else {
                     var0.method_5942().method_6340();
                     var0.method_18799(class_243.field_1353);
                     if (var2.boryaAnchorPos != null && var0.method_19538().method_1025(var2.boryaAnchorPos) > 0.04) {
                        var0.method_5814(var2.boryaAnchorPos.field_1352, var2.boryaAnchorPos.field_1351, var2.boryaAnchorPos.field_1350);
                     }

                     applyLockedFacing(var0, var2.boryaYaw, var3);
                     if (var2.kind == BoryaFriendAnimHelper.Kind.HIGH_FIVE) {
                        if (var6 == 4) {
                           var1.method_8396(null, var0.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.36F, 1.38F);
                        }

                        if (var6 == 19 && !var2.effectApplied) {
                           var2.effectApplied = true;
                           double var7 = -var2.dirZ;
                           double var9 = var2.dirX;
                           double var11 = (var0.method_23317() + var3.method_23317()) * 0.5 + var7 * 0.3;
                           double var13 = var3.method_23318() + 1.72;
                           double var15 = (var0.method_23321() + var3.method_23321()) * 0.5 + var9 * 0.3;
                           var1.method_14199(class_2398.field_11205, var11, var13, var15, 8, 0.08, 0.08, 0.08, 0.1);
                           var1.method_14199(class_2398.field_11211, var11, var13, var15, 10, 0.2, 0.16, 0.2, 0.04);
                           var1.method_14199(class_2398.field_11207, var11, var13, var15, 4, 0.06, 0.06, 0.06, 0.04);
                           var1.method_8396(null, var0.method_24515(), class_3417.field_14625, class_3419.field_15248, 0.8F, 1.5F);
                           var1.method_8396(null, var0.method_24515(), class_3417.field_14718, class_3419.field_15248, 0.45F, 1.7F);
                           var1.method_8396(null, var0.method_24515(), class_3417.field_14627, class_3419.field_15248, 0.42F, 1.42F);
                           var3.method_6092(new class_1293(class_1294.field_5904, 240, 0, false, true));
                           var0.method_6092(new class_1293(class_1294.field_5904, 240, 0, false, false));

                           try {
                              var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.35));
                              var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.4));
                              var0.meters().set("желание внимания", Math.max(0.0, var0.meters().value("желание внимания") - 1.5));
                           } catch (Throwable var19) {
                           }

                           AddonObserver.onFriendshipMoment(var0, var1, 2, false);
                           BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var3);
                           AddonSpeech.speakExact(var0, HIGH_FIVE_LINES[RNG.nextInt(HIGH_FIVE_LINES.length)], "радость", 9, null, var3.method_33571());
                        }
                     } else if (var2.kind == BoryaFriendAnimHelper.Kind.HUG) {
                        if (var6 == 18 || var6 == 36 || var6 == 54) {
                           var1.method_8396(null, var0.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.68F, 1.04F);
                        }

                        if (var6 == 22 || var6 == 34 || var6 == 46 || var6 == 58) {
                           double var20 = (var0.method_23317() + var3.method_23317()) * 0.5;
                           double var22 = var3.method_23318() + 1.55;
                           double var23 = (var0.method_23321() + var3.method_23321()) * 0.5;
                           var1.method_14199(class_2398.field_11201, var20, var22, var23, 4, 0.25, 0.18, 0.25, 0.03);
                        }

                        if (var6 == 28 && !var2.effectApplied) {
                           var2.effectApplied = true;
                           var3.method_6092(new class_1293(class_1294.field_5924, 160, 0, false, true));
                           var0.method_6025(3.0F);

                           try {
                              var0.meters().set("отношения", Math.min(10.0, var0.meters().value("отношения") + 0.65));
                              var0.meters().set("энергия", Math.min(10.0, var0.meters().value("энергия") + 0.6));
                              var0.meters().set("желание внимания", Math.max(0.0, var0.meters().value("желание внимания") - 2.5));
                           } catch (Throwable var18) {
                           }

                           AddonObserver.onFriendshipMoment(var0, var1, 3, true);
                           BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var3);
                           AddonSpeech.speakExact(var0, HUG_LINES[RNG.nextInt(HUG_LINES.length)], "радость", 7, null, var3.method_33571());
                        }
                     }
                  }
               } else {
                  cancel(var0);
               }
            } else {
               cancel(var0);
            }
         }
      }
   }

   public enum Kind {
      HIGH_FIVE,
      HUG;
   }

   private enum Phase {
      APPROACH,
      PLAY;
   }

   private static final class Session {
      final BoryaFriendAnimHelper.Kind kind;
      final UUID playerUuid;
      BoryaFriendAnimHelper.Phase phase;
      long phaseStartTick;
      int durationTicks;
      boolean effectApplied;
      class_243 playerStartPos;
      class_243 boryaAnchorPos;
      double dirX;
      double dirZ;
      float playerYaw;
      float boryaYaw;

      Session(BoryaFriendAnimHelper.Kind var1, UUID var2, BoryaFriendAnimHelper.Phase var3, long var4, int var6) {
         this.kind = var1;
         this.playerUuid = var2;
         this.phase = var3;
         this.phaseStartTick = var4;
         this.durationTicks = var6;
      }
   }
}
