package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1588;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2302;
import net.minecraft.class_2338;
import net.minecraft.class_2344;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_2338.class_2339;

public final class BoryaCareOfferHelper {
   public static final int REASON_LOW_HP = 1;
   public static final int REASON_HUNGRY = 2;
   public static final int REASON_ON_FIRE = 3;
   public static final int REASON_POISON = 4;
   public static final int REASON_OFFER_FISH = 10;
   public static final int REASON_OFFER_MINE = 11;
   public static final int REASON_OFFER_GARDEN = 12;
   public static final int REASON_OFFER_HOME = 13;
   public static final int REASON_OFFER_PET = 14;
   private static final int OFFER_DURATION_TICKS = 240;
   private static final int PLAY_DURATION_TICKS = 56;
   private static final int EFFECT_TICK = 26;
   private static final long ACCEPT_COOLDOWN_TICKS = 4200L;
   private static final long DECLINE_COOLDOWN_TICKS = 2400L;
   private static final long ACTIVITY_WARMUP_TICKS = 4800L;
   private static final long ACTIVITY_MIN_CD_TICKS = 9600L;
   private static final int ACTIVITY_JITTER_TICKS = 4800;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaCareOfferHelper.PendingOffer> PENDING_BY_PLAYER = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PLAYER_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ACTIVITY_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCareOfferHelper.CareSession> ACTIVE_BY_BORYA = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SCAN_TICK = new ConcurrentHashMap<>();

   private BoryaCareOfferHelper() {
   }

   public static void clearAll() {
      PENDING_BY_PLAYER.clear();
      PLAYER_COOLDOWN_UNTIL.clear();
      ACTIVITY_COOLDOWN_UNTIL.clear();
      ACTIVE_BY_BORYA.clear();
      NEXT_SCAN_TICK.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_BY_BORYA.containsKey(var0.method_5667());
   }

   public static boolean isPlayingScene(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaCareOfferHelper.CareSession var1 = ACTIVE_BY_BORYA.get(var0.method_5667());
      return var1 != null && var1.phase == BoryaCareOfferHelper.Phase.PLAY;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCareOfferHelper.CareSession var1 = ACTIVE_BY_BORYA.remove(var0.method_5667());
         if (var1 != null) {
            restoreProp(var0, var1);
            if (var1.phase == BoryaCareOfferHelper.Phase.PLAY && var0.method_37908() instanceof class_3218 var2) {
               BoryaPetNetwork.broadcastSocialScene(var2, var0.method_5628(), var1.playerUuid, 4, false, 0, var1.playerYaw);
            }
         }
      }
   }

   public static void cancelByPlayer(class_3222 var0, int var1) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var2) {
         if (var2.method_8469(var1) instanceof BoryaEntity var5) {
            BoryaCareOfferHelper.CareSession var6 = ACTIVE_BY_BORYA.get(var5.method_5667());
            if (var6 != null && var0.method_5667().equals(var6.playerUuid)) {
               cancel(var5);
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.method_31481()) {
         long var2 = var1.method_8510();
         BoryaCareOfferHelper.CareSession var4 = ACTIVE_BY_BORYA.get(var0.method_5667());
         if (var4 != null) {
            tickActiveSession(var0, var1, var4, var2);
         } else {
            UUID var5 = var0.method_5667();
            if (var2 >= NEXT_SCAN_TICK.getOrDefault(var5, 0L)) {
               NEXT_SCAN_TICK.put(var5, var2 + 20L);
               if (!var0.method_6113() && !var0.method_6128() && !var0.погиб() && !var0.вОбмороке()) {
                  if (var0.method_5968() == null
                     && !BoryaPetHelper.isAnyPetSessionActive(var0)
                     && !BoryaFriendAnimHelper.isActive(var0)
                     && !BoryaPortalAndSleepHelper.isSleepActive(var0)) {
                     if (var0.свояШахта() == null || !var0.свояШахта().вПоходе()) {
                        class_3222 var6 = findCareTargetPlayer(var1, var0, 14.0);
                        if (var6 != null && var6.method_5805() && !var6.method_14239() && !var6.method_6113() && !var6.method_7325() && !var6.method_7337()) {
                           UUID var7 = var6.method_5667();
                           BoryaCareOfferHelper.PendingOffer var8 = PENDING_BY_PLAYER.get(var7);
                           if (var8 != null) {
                              if (var2 >= var8.expiresAt) {
                                 PENDING_BY_PLAYER.remove(var7, var8);
                                 if (isActivityReason(var8.reason)) {
                                    ACTIVITY_COOLDOWN_UNTIL.put(var7, var2 + 9600L);
                                 } else {
                                    PLAYER_COOLDOWN_UNTIL.put(var7, var2 + 2400L);
                                 }
                              }
                           } else if (!hasImmediateDanger(var1, var0, var6)) {
                              long var9 = PLAYER_COOLDOWN_UNTIL.getOrDefault(var7, 0L);
                              if (var2 >= var9) {
                                 int var11 = detectCareReason(var6);
                                 if (var11 > 0) {
                                    String var12 = titleForReason(var11);
                                    String var15 = subtitleForReason(var11);
                                    PENDING_BY_PLAYER.put(
                                       var7, new BoryaCareOfferHelper.PendingOffer(var0.method_5667(), var0.method_5628(), var11, var2 + 240L)
                                    );
                                    BoryaPetNetwork.sendCareOfferTo(var6, var0.method_5628(), var11, var12, var15, 240);
                                    return;
                                 }
                              }

                              if (!ACTIVITY_COOLDOWN_UNTIL.containsKey(var7)) {
                                 ACTIVITY_COOLDOWN_UNTIL.put(var7, var2 + 4800L);
                              } else {
                                 long var14 = ACTIVITY_COOLDOWN_UNTIL.getOrDefault(var7, 0L);
                                 if (var2 >= var14 && isCalmForActivityOffer(var0, var1, var6)) {
                                    int var13 = pickProactiveActivity(var0, var1, var6);
                                    if (var13 > 0) {
                                       ACTIVITY_COOLDOWN_UNTIL.put(var7, var2 + 9600L + RNG.nextInt(4800));
                                       PENDING_BY_PLAYER.put(
                                          var7, new BoryaCareOfferHelper.PendingOffer(var0.method_5667(), var0.method_5628(), var13, var2 + 240L)
                                       );
                                       BoryaPetNetwork.sendCareOfferTo(var6, var0.method_5628(), var13, titleForReason(var13), subtitleForReason(var13), 240);
                                       var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.48F, 1.12F);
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

   public static void onPlayerResponse(class_3222 var0, int var1, boolean var2) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var3) {
         long var10 = var3.method_8510();
         BoryaCareOfferHelper.PendingOffer var6 = PENDING_BY_PLAYER.remove(var0.method_5667());
         boolean var7 = var6 != null && isActivityReason(var6.reason);
         if (!var2) {
            if (var7) {
               ACTIVITY_COOLDOWN_UNTIL.put(var0.method_5667(), var10 + 9600L);
            } else {
               PLAYER_COOLDOWN_UNTIL.put(var0.method_5667(), var10 + 2400L);
            }

            if (var3.method_8469(var1) instanceof BoryaEntity var11 && var11.method_5805() && var11.method_5858(var0) <= 256.0) {
               var11.eyes().смотреть(var0.method_33571(), true);
               String var14 = var7 ? "Окей, потом как-нибудь!" : "Ладно, если что — я рядом!";
               AddonSpeech.speakExact(var11, var14, "спокойствие", 0, null, var0.method_33571());
            }
         } else if (var3.method_8469(var1) instanceof BoryaEntity var8 && var8.method_5805() && !var8.погиб() && !var8.вОбмороке()) {
            int var12 = var6 != null ? var6.reason : detectCareReason(var0);
            if (isActivityReason(var12)) {
               ACTIVITY_COOLDOWN_UNTIL.put(var0.method_5667(), var10 + 9600L + RNG.nextInt(4800));
               BoryaPetNetwork.sendCareOfferTo(var0, var8.method_5628(), 0, "", "", 0);
               launchProactiveActivity(var8, var3, var0, var12);
            } else {
               if (var12 <= 0) {
                  var12 = 1;
               }

               startCareDelivery(var8, var3, var0, var12, var10);
            }
         }
      }
   }

   public static boolean isCareChatCommand(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.contains("полечи")
            || var0.contains("вылечи")
            || var0.contains("подлечи")
            || var0.contains("боря помоги")
            || var0.contains("помоги мне")
            || var0.contains("позаботься")
            || var0.contains("карточка заботы")
         : false;
   }

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var1.method_5805()) {
         BoryaEntity var3 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 24.0);
         if (var3 == null) {
            var3 = BoryaMultiplayerHelper.findNearestAnyBorya(var0, var1, 24.0);
         }

         if (var3 != null && var3.method_5805() && !var3.погиб() && !var3.вОбмороке()) {
            int var4 = detectCareReason(var1);
            if (var4 <= 0) {
               var4 = 1;
            }

            if (var2 != null && var2.contains("карточка")) {
               long var5 = var0.method_8510();
               PENDING_BY_PLAYER.put(var1.method_5667(), new BoryaCareOfferHelper.PendingOffer(var3.method_5667(), var3.method_5628(), var4, var5 + 240L));
               BoryaPetNetwork.sendCareOfferTo(var1, var3.method_5628(), var4, titleForReason(var4), subtitleForReason(var4), 240);
               return true;
            } else {
               startCareDelivery(var3, var0, var1, var4, var0.method_8510());
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void startCareDelivery(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3, long var4) {
      if (!(var0.method_5858(var2) > 576.0)) {
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var4, 180L);
         PLAYER_COOLDOWN_UNTIL.put(var2.method_5667(), var4 + 4200L);
         PENDING_BY_PLAYER.remove(var2.method_5667());
         BoryaPetNetwork.sendCareOfferTo(var2, var0.method_5628(), 0, "", "", 0);
         BoryaCareOfferHelper.Phase var6 = var0.method_5858(var2) <= 4.0 ? BoryaCareOfferHelper.Phase.PLAY : BoryaCareOfferHelper.Phase.APPROACH;
         BoryaCareOfferHelper.CareSession var7 = new BoryaCareOfferHelper.CareSession(var2.method_5667(), var3, var6, var4);
         ACTIVE_BY_BORYA.put(var0.method_5667(), var7);
         if (var6 == BoryaCareOfferHelper.Phase.PLAY) {
            beginPlayPhase(var0, var1, var2, var7, var4);
         } else {
            var0.stop();
            var0.method_5942().method_6335(var2, 1.25);
            var0.eyes().смотреть(var2.method_33571(), true);
         }
      }
   }

   private static void beginPlayPhase(BoryaEntity var0, class_3218 var1, class_3222 var2, BoryaCareOfferHelper.CareSession var3, long var4) {
      var3.phase = BoryaCareOfferHelper.Phase.PLAY;
      var3.phaseStartTick = var4;
      var3.playerYaw = var2.method_36454();
      var0.stop();
      var0.method_5942().method_6340();
      var0.method_5980(null);
      faceTarget(var0, var2, 0.85F);
      equipProp(var0, var3);
      var0.eyes().лицоРеплики(9, 3.0F);
      var0.eyes().смотреть(var2.method_33571(), true);
      var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.65F, 1.12F);
      BoryaPetNetwork.broadcastSocialScene(var1, var0.method_5628(), var2.method_5667(), 4, true, 56, var3.playerYaw);
   }

   private static void tickActiveSession(BoryaEntity var0, class_3218 var1, BoryaCareOfferHelper.CareSession var2, long var3) {
      class_3222 var5 = var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var2.playerUuid) : null;
      if (var5 != null && var5.method_5805() && !var5.method_14239() && var5.method_37908() == var1) {
         long var6 = var3 - var2.phaseStartTick;
         if (var2.phase == BoryaCareOfferHelper.Phase.APPROACH) {
            if (var6 > 110L || var0.method_5858(var5) > 625.0) {
               cancel(var0);
            } else if (var0.method_5858(var5) <= 3.6) {
               beginPlayPhase(var0, var1, var5, var2, var3);
            } else {
               if (var6 % 6L == 0L) {
                  var0.method_5942().method_6335(var5, 1.28);
               }

               var0.eyes().смотреть(var5.method_33571(), true);
            }
         } else if (var6 < 56L && !(var0.method_5858(var5) > 64.0)) {
            var0.stop();
            var0.method_5942().method_6340();
            var0.method_5980(null);
            class_243 var8 = var0.method_18798();
            var0.method_18800(var8.field_1352 * 0.25, Math.min(0.0, var8.field_1351), var8.field_1350 * 0.25);
            faceTarget(var0, var5, 0.35F);
            if (var6 % 10L == 0L) {
               var0.eyes().смотреть(var5.method_33571(), true);
               var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.55, var0.method_23321(), 1, 0.22, 0.14, 0.22, 0.02);
            }

            if (!var2.effectApplied && var6 >= 26L) {
               var2.effectApplied = true;
               applyCareEffect(var0, var1, var5, var2.reason);
            }
         } else {
            cancel(var0);
         }
      } else {
         cancel(var0);
      }
   }

   private static void applyCareEffect(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3) {
      AddonSpeech.speakExact(var0, switch (var3) {
         case 2 -> {
            var2.method_7344().method_7585(3, 0.4F);
            var1.method_8396(null, var2.method_24515(), class_3417.field_19149, class_3419.field_15248, 0.55F, 1.15F);
            var1.method_14199(class_2398.field_11201, var2.method_23317(), var2.method_23318() + 1.3, var2.method_23321(), 7, 0.38, 0.3, 0.38, 0.03);
            yield "Перекуси немного! Нельзя бегать голодным, держи кусочек!";
         }
         case 3 -> {
            var2.method_5646();
            var2.method_6092(new class_1293(class_1294.field_5918, 70, 0, false, true));
            var1.method_8396(null, var2.method_24515(), class_3417.field_15102, class_3419.field_15248, 0.75F, 1.15F);
            var1.method_14199(class_2398.field_11202, var2.method_23317(), var2.method_23318() + 1.0, var2.method_23321(), 18, 0.45, 0.5, 0.45, 0.08);
            yield "Фух, успел потушить! Держись подальше от огня, ладно?";
         }
         case 4 -> {
            var2.method_6016(class_1294.field_5899);
            var2.method_6025(1.0F);
            var1.method_8396(null, var2.method_24515(), class_3417.field_20613, class_3419.field_15248, 0.75F, 1.15F);
            var1.method_14199(class_2398.field_11211, var2.method_23317(), var2.method_23318() + 1.1, var2.method_23321(), 12, 0.45, 0.45, 0.45, 0.04);
            yield "Выпей молока, яд как рукой снимет! Я за тобой присмотрю!";
         }
         default -> {
            var2.method_6025(2.0F);
            var2.method_6092(new class_1293(class_1294.field_5924, 60, 0, false, true));
            var1.method_8396(null, var2.method_24515(), class_3417.field_26980, class_3419.field_15248, 0.85F, 1.22F);
            var1.method_14199(class_2398.field_11201, var2.method_23317(), var2.method_23318() + 1.35, var2.method_23321(), 9, 0.42, 0.32, 0.42, 0.03);
            var1.method_14199(class_2398.field_11211, var2.method_23317(), var2.method_23318() + 1.1, var2.method_23321(), 8, 0.4, 0.4, 0.4, 0.03);
            yield RNG.nextBoolean() ? "Держи, немного подлечу тебя! Береги себя!" : "Мрр, перевяжу ранку! Будь аккуратнее, ладно?";
         }
      }, "радость", 9, null, var2.method_33571());
      BoryaHumanBehaviorHelper.onPositiveBond(var0, var1, var2);
   }

   private static void equipProp(BoryaEntity var0, BoryaCareOfferHelper.CareSession var1) {
      if (!var1.propEquipped) {
         var1.savedMainHand = var0.method_6047().method_7972();
         var1.propEquipped = true;

         class_1799 var2 = switch (var1.reason) {
            case 2 -> new class_1799(class_1802.field_8509);
            case 3 -> new class_1799(class_1802.field_8705);
            case 4 -> new class_1799(class_1802.field_8103);
            default -> new class_1799(class_1802.field_8463);
         };
         var0.method_6122(class_1268.field_5808, var2);

         try {
            AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
            if (var3 != null) {
               var3.holdingVisualProp = true;
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static void restoreProp(BoryaEntity var0, BoryaCareOfferHelper.CareSession var1) {
      if (var1.propEquipped) {
         var1.propEquipped = false;
         var0.method_6122(class_1268.field_5808, var1.savedMainHand != null ? var1.savedMainHand.method_7972() : class_1799.field_8037);
         var1.savedMainHand = class_1799.field_8037;

         try {
            AddonBoryaState.Data var2 = AddonBoryaState.of(var0);
            if (var2 != null) {
               var2.holdingVisualProp = false;
            }
         } catch (Throwable var3) {
         }
      }
   }

   private static int detectCareReason(class_3222 var0) {
      if (var0.method_5809() && !var0.method_6059(class_1294.field_5918)) {
         return 3;
      } else if (var0.method_6059(class_1294.field_5899)) {
         return 4;
      } else if (var0.method_6032() <= var0.method_6063() * 0.5F) {
         return 1;
      } else {
         return var0.method_7344().method_7586() <= 10 ? 2 : 0;
      }
   }

   private static String titleForReason(int var0) {
      return switch (var0) {
         case 2 -> "Боря хочет покормить тебя";
         case 3 -> "Боря хочет потушить огонь!";
         case 4 -> "Боря принёс молоко от яда!";
         default -> "Боря хочет подлечить тебя";
         case 10 -> "Боря зовёт на рыбалку";
         case 11 -> "Боря предлагает сходить в шахту";
         case 12 -> "Боря хочет заняться грядками";
         case 13 -> "Скоро стемнеет — пора домой?";
         case 14 -> "Боря хочет на минутку привала";
      };
   }

   private static String subtitleForReason(int var0) {
      return switch (var0) {
         case 2 -> "Поделится тёплой рыбкой и подбодрит";
         case 3 -> "Собьёт пламя и даст огнестойкость";
         case 4 -> "Снимет отравление и восстановит силы";
         default -> "Восстановит здоровье и даст регенерацию";
         case 10 -> "Тут рядом вода — закинет удочку и половит рыбу";
         case 11 -> "Возьмёт кирку и пойдёт за тобой копать руду";
         case 12 -> "Проверит урожай и аккуратно соберёт грядки";
         case 13 -> "Пойдёт на отмеченную базу до темноты";
         case 14 -> "Откроет режим «Коснуться» — погладишь за ушком";
      };
   }

   private static boolean isActivityReason(int var0) {
      return var0 >= 10 && var0 <= 14;
   }

   private static boolean isCalmForActivityOffer(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else if (var0.неДоРазговоров() || var0.method_5765() || var2.method_5765() || var2.method_5799()) {
         return false;
      } else {
         return !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaCookingHelper.isCookingActive(var0)
               && !BoryaSmartChestHelper.isActive(var0)
               && !BoryaFollowHelper.isStayMode(var0)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            ? var1.method_8390(class_1588.class, var2.method_5829().method_1014(10.0), class_1309::method_5805).isEmpty()
            : false;
      }
   }

   private static int pickProactiveActivity(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (!class_1937.field_25179.equals(var1.method_27983())) {
         return 14;
      }

      long var3 = var1.method_8532() % 24000L;
      HomeMemory.Дом var5 = var0.дом() != null ? var0.дом().дом() : null;
      if (var5 != null && var3 >= 11500L && var3 <= 13400L && BoryaBugfixes281Helper.canSeeOutsideSky(var1, var0.method_24515())) {
         class_2338 var6 = var0.method_24515();
         boolean var7 = BoryaBed.вДоме(var5, var6);
         class_2338 var8 = var0.кровать() != null ? var0.кровать().где() : null;
         boolean var9 = var8 != null && var8.method_10262(var6) <= 484.0;
         double var10 = var0.method_23317() - var5.x();
         double var12 = var0.method_23321() - var5.z();
         if (!var7 && !var9 && var10 * var10 + var12 * var12 > 1296.0) {
            return 13;
         }
      }

      ArrayList var14 = new ArrayList(4);
      if (AddonSkillsData.has(AddonSkill.FISH_CAST) && hasNearbyWater(var1, var0.method_24515(), 12)) {
         var14.add(10);
      }

      if (AddonSkillsData.has(AddonSkill.GARDEN_HARVEST) && hasNearbyFarmland(var1, var0.method_24515(), 14)) {
         var14.add(12);
      }

      if (OpenSkills.шахта()) {
         var14.add(11);
      }

      var14.add(14);
      return (Integer)var14.get(RNG.nextInt(var14.size()));
   }

   private static boolean hasNearbyWater(class_3218 var0, class_2338 var1, int var2) {
      class_2339 var3 = new class_2339();

      for (int var4 = -var2; var4 <= var2; var4 += 2) {
         for (int var5 = -var2; var5 <= var2; var5 += 2) {
            for (int var6 = -2; var6 <= 1; var6++) {
               var3.method_10103(var1.method_10263() + var4, var1.method_10264() + var6, var1.method_10260() + var5);
               if (var0.method_8477(var3) && var0.method_8316(var3).method_15767(class_3486.field_15517)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean hasNearbyFarmland(class_3218 var0, class_2338 var1, int var2) {
      class_2339 var3 = new class_2339();

      for (int var4 = -var2; var4 <= var2; var4 += 2) {
         for (int var5 = -var2; var5 <= var2; var5 += 2) {
            for (int var6 = -2; var6 <= 2; var6++) {
               var3.method_10103(var1.method_10263() + var4, var1.method_10264() + var6, var1.method_10260() + var5);
               if (var0.method_8477(var3)) {
                  class_2680 var7 = var0.method_8320(var3);
                  if (var7.method_26204() instanceof class_2302 || var7.method_26204() instanceof class_2344) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static void launchProactiveActivity(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3) {
      switch (var3) {
         case 10:
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            AddonBoryaState.startOrder(var0, AddonBoryaState.Order.FISH, 9600L);
            AddonSpeech.speakExact(var0, "Отлично, пошли на берег! Закидываю удочку!", "радость", 9, null, var2.method_33571());
            break;
         case 11:
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            AddonBoryaState.stopOrder(var0);
            var0.flip("ходить за мной", true);
            BoryaFollowHelper.onFollowStarted(var0);
            BoryaReactionAnimHelper.playEmote(var0, var1, 4, 45);
            AddonSpeech.speakExact(var0, "Погнали в шахту! Кирка наготове, веди!", "радость", 9, null, var2.method_33571());
            break;
         case 12:
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            BoryaFollowHelper.onClearedStayMode(var0);
            AddonBoryaState.startOrder(var0, AddonBoryaState.Order.GARDEN, 4800L);
            AddonSpeech.speakExact(var0, "Супер, бегу проверять грядки и урожай!", "радость", 9, null, var2.method_33571());
            break;
         case 13:
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            AddonBoryaState.stopOrder(var0);
            var0.flip("ходить за мной", false);
            BoryaFollowHelper.onSentHome(var0);
            HomeMemory.Дом var4 = var0.дом() != null ? var0.дом().дом() : null;
            if (var4 != null) {
               var0.method_5942().method_6340();
               var0.sendTo(class_2338.method_49637(var4.x(), var4.низ() + 1.0, var4.z()));
               AddonSpeech.speakExact(var0, "Правильно, потопал домой пока не стемнело!", "спокойно", 9, null, var2.method_33571());
            }
            break;
         case 14:
            BoryaPetHelper.tryStartPet(var0, var1, var2, true);
      }
   }

   private static void faceTarget(BoryaEntity var0, class_3222 var1, float var2) {
      double var3 = var1.method_23317() - var0.method_23317();
      double var5 = var1.method_23321() - var0.method_23321();
      if (!(var3 * var3 + var5 * var5 < 0.005)) {
         float var7 = (float)(class_3532.method_15349(var5, var3) * (180.0 / Math.PI)) - 90.0F;
         float var8 = class_3532.method_17821(var2, var0.field_6283, var7);
         var0.method_36456(var8);
         var0.field_6283 = var8;
         var0.field_6241 = class_3532.method_17821(Math.min(1.0F, var2 * 1.35F), var0.field_6241, var7);
      }
   }

   private static class_3222 findCareTargetPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      UUID var6 = BoryaMultiplayerHelper.getOwnerUuid(var1);
      if (var6 != null && var0.method_8503() != null) {
         class_3222 var14 = var0.method_8503().method_3760().method_14602(var6);
         return var14 != null && var14.method_5805() && var14.method_37908() == var0 && var14.method_5858(var1) <= var4 ? var14 : null;
      }

      class_3222 var7 = null;
      double var8 = var4;

      for (class_3222 var11 : var0.method_18456()) {
         if (var11 != null && var11.method_5805() && !var11.method_7325()) {
            double var12 = var11.method_5858(var1);
            if (var12 < var8) {
               var8 = var12;
               var7 = var11;
            }
         }
      }

      return var7;
   }

   private static boolean hasImmediateDanger(class_3218 var0, BoryaEntity var1, class_3222 var2) {
      for (class_1548 var4 : var0.method_8390(class_1548.class, var2.method_5829().method_1014(7.0), class_1309::method_5805)) {
         if (var4.method_7007() > 0 || var4.method_5858(var2) < 25.0 || var4.method_5858(var1) < 25.0) {
            return true;
         }
      }

      return false;
   }

   private static final class CareSession {
      final UUID playerUuid;
      final int reason;
      BoryaCareOfferHelper.Phase phase;
      long phaseStartTick;
      boolean effectApplied;
      boolean propEquipped;
      class_1799 savedMainHand = class_1799.field_8037;
      float playerYaw;

      CareSession(UUID var1, int var2, BoryaCareOfferHelper.Phase var3, long var4) {
         this.playerUuid = var1;
         this.reason = var2;
         this.phase = var3;
         this.phaseStartTick = var4;
      }
   }

   private static final class PendingOffer {
      final UUID boryaUuid;
      final int boryaId;
      final int reason;
      final long expiresAt;

      PendingOffer(UUID var1, int var2, int var3, long var4) {
         this.boryaUuid = var1;
         this.boryaId = var2;
         this.reason = var3;
         this.expiresAt = var4;
      }
   }

   private enum Phase {
      APPROACH,
      PLAY;
   }
}
