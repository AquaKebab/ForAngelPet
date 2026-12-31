package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1282;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1296;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1548;
import net.minecraft.class_1569;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1686;
import net.minecraft.class_1702;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_1937;
import net.minecraft.class_2202;
import net.minecraft.class_2211;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2256;
import net.minecraft.class_2302;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2473;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3830;
import net.minecraft.class_3922;
import net.minecraft.class_3924;
import net.minecraft.class_4985;
import net.minecraft.class_8103;
import net.minecraft.class_9334;

public final class FriendshipPerks {
   private static final Map<UUID, double[]> PLAYER_ACTIVITY_TRACK = new ConcurrentHashMap<>();

   private FriendshipPerks() {
   }

   private static boolean isPlayerActivelyPlaying(class_3222 var0, long var1) {
      if (var0 == null) {
         return false;
      }

      UUID var3 = var0.method_5667();
      double[] var4 = PLAYER_ACTIVITY_TRACK.get(var3);
      double var5 = var0.method_23317();
      double var7 = var0.method_23318();
      double var9 = var0.method_23321();
      if (var4 == null) {
         PLAYER_ACTIVITY_TRACK.put(var3, new double[]{var5, var7, var9, var1});
         return false;
      }

      double var11 = (var5 - var4[0]) * (var5 - var4[0]) + (var7 - var4[1]) * (var7 - var4[1]) + (var9 - var4[2]) * (var9 - var4[2]);
      if (!(var11 >= 2.25) && !var0.field_6252 && !var0.method_6115()) {
         return var1 - (long)var4[3] <= 900L;
      }

      var4[0] = var5;
      var4[1] = var7;
      var4[2] = var9;
      var4[3] = var1;
      return true;
   }

   public static void tickSecond(BoryaEntity var0) {
      if (var0.method_37908() instanceof class_3218 var2 && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
         long var3 = var2.method_8510();
         AddonBoryaState.Data var5 = AddonBoryaState.of(var0);
         AddonObserver.tickSecond(var0, var2);
         if (OpenSkills.шахта()) {
            tickMineWatchdog(var0, var2, var5, var3);
         }

         BoryaNativePerks.tickSecond(var0, var2, var5, var3);
         if (AddonSkillsData.has(AddonSkill.GARDEN_GREEN_THUMB) && var3 >= var5.nextGreenThumbTick) {
            var5.nextGreenThumbTick = var3 + 80L;
            tickGreenThumb(var0, var2);
         }

         if ((AddonSkillsData.has(AddonSkill.HERD_CARE) || AddonSkillsData.has(AddonSkill.HERD_MILK)) && var3 >= var5.nextHerdCareTick) {
            var5.nextHerdCareTick = var3 + 100L;
            tickHerdAuras(var0, var2);
         }

         if (AddonSkillsData.has(AddonSkill.FISH_COOP) && var3 >= var5.nextFishPerkTick) {
            var5.nextFishPerkTick = var3 + 40L;
            tickFishingPerks(var0, var2);
         }

         class_3222 var6 = findNearestPlayer(var2, var0, 16.0);
         if (var6 != null) {
            List var7 = null;
            AddonSkillsData var8 = AddonSkillsData.get(var2.method_8503());
            if (var8 != null && isPlayerActivelyPlaying(var6, var3)) {
               if (!var8.state(AddonBranch.FRIEND).discovered) {
                  var5.togetherSeconds++;
                  if (var5.togetherSeconds >= 60) {
                     var5.togetherSeconds = 0;
                     AddonObserver.onFriendshipMoment(var0, var2, 1, true);
                  }
               } else if (var3 >= var5.nextFriendXpTick) {
                  var5.nextFriendXpTick = var3 + 2400L;
                  var8.addXp(var2.method_8503(), AddonBranch.FRIEND, 4);
               }
            }

            double var9 = var0.method_5858(var6);
            if (AddonSkillsData.has(AddonSkill.FRIEND_WARMTH) && var9 <= 144.0 && var3 >= var5.nextWarmthTick) {
               var5.nextWarmthTick = var3 + 80L;
               class_1702 var11 = var6.method_7344();
               if (var6.method_6032() < var6.method_6063() && var11.method_7586() >= 10) {
                  var6.method_6025(1.0F);
                  var6.method_7322(4.0F);
                  if (var11.method_7589() < 2.0F && var11.method_7586() >= 12) {
                     var11.method_7580(var11.method_7586() - 1);
                     var11.method_7581(Math.min(var11.method_7586(), var11.method_7589() + 2.0F));
                  }
               } else if (isNearLitCampfire(var2, var6.method_24515()) && var11.method_7586() >= 12 && var11.method_7589() < 4.0F) {
                  var11.method_7580(var11.method_7586() - 1);
                  var11.method_7581(Math.min(var11.method_7586(), var11.method_7589() + 2.5F));
               }

               if (var0.method_6032() < var0.method_6063() && !var0.field_27857 && !var0.method_40071()) {
                  double var12 = var0.meters().value("сытость");
                  if (var12 > 3.0) {
                     var0.method_6025(1.0F);
                     var0.meters().set("сытость", Math.max(2.5, var12 - 0.18));
                  }
               }

               double var18 = var0.meters().value("отношения");
               if (var18 < 9.5) {
                  var0.meters().set("отношения", Math.min(10.0, var18 + 0.08));
               }

               double var14 = var0.meters().value("энергия");
               if (var14 < 9.5) {
                  var0.meters().set("энергия", Math.min(10.0, var14 + 0.06));
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_TEAMWORK) && var9 <= 196.0) {
               if (var7 == null) {
                  var7 = var2.method_18467(class_1588.class, var0.method_5829().method_1014(12.0));
               }

               if (!var7.isEmpty()) {
                  var6.method_6092(new class_1293(class_1294.field_5904, 60, 0, true, false));
                  var0.method_6092(new class_1293(class_1294.field_5904, 60, 0, true, false));
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_LUCK)) {
               tickForFriendTier4(var0, var2, var6, var5, var3, var9);
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND) && var9 <= 256.0) {
               if (var7 == null) {
                  var7 = var2.method_18467(class_1588.class, var0.method_5829().method_1014(12.0));
               }

               tickLuckyPartnerTier5(var0, var2, var6, var5, var3, var9, var7);
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SHIELD)
               && var9 <= 256.0
               && var6.method_6032() <= var6.method_6063() * 0.4F
               && var3 >= var5.nextShieldTick
               && !ElytraFlightHelper.isFlying(var0)) {
               List var16 = var2.method_8390(
                  class_1588.class,
                  var6.method_5829().method_1014(12.0),
                  var1 -> var1.method_5805() && var0.method_6057(var1) && !(var1 instanceof class_1548 var2x && HumanCombatAndCreeper.isCreeperSwelling(var2x))
               );
               if (!var16.isEmpty()) {
                  var5.nextShieldTick = var3 + 900L;
                  var6.method_6092(new class_1293(class_1294.field_5898, 240, 0, false, true));
                  if (!AddonSkillsData.has(AddonSkill.FRIEND_LUCK) && CoreBugFixHooks.canBoryaFight()) {
                     var0.method_6092(new class_1293(class_1294.field_5904, 160, 1, false, true));
                     var0.method_6092(new class_1293(class_1294.field_5907, 160, 0, false, true));

                     for (class_1588 var13 : var16) {
                        if (var13 instanceof class_1308) {
                           var13.method_5980(var0);
                        }
                     }

                     var0.sendTo(((class_1588)var16.get(0)).method_24515());
                     var0.eyes().лицоРеплики(11, 4.0F);
                     var2.method_14199(class_2398.field_11215, var6.method_23317(), var6.method_23318() + 1.0, var6.method_23321(), 14, 0.5, 0.6, 0.5, 0.2);
                     var2.method_8396((class_1657)null, var0.method_24515(), class_3417.field_15150, class_3419.field_15248, 0.9F, 1.15F);
                     AddonSpeech.speakExact(var0, "отойди, я их на себя возьму!", "злой", 11, (String)null, var6.method_33571());
                  } else {
                     var2.method_14199(class_2398.field_11215, var6.method_23317(), var6.method_23318() + 1.0, var6.method_23321(), 10, 0.5, 0.6, 0.5, 0.2);
                  }
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_SHARE_FOOD)
               && var9 <= 256.0
               && var6.method_7344().method_7586() <= 11
               && var3 >= var5.nextFoodShareTick
               && !var0.неДоРазговоров()
               && hasSpareFoodInBag(var0.bag())) {
               var5.nextFoodShareTick = var3 + 600L;
               var5.pendingSnackPlayerId = var6.method_5667();
               var5.pendingSnackExpiresTick = var3 + 100L;
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_WARMTH)
               && var9 <= 16.0
               && var6.method_18276()
               && var3 >= var5.nextCrouchHangoutTick
               && !var0.неДоРазговоров()
               && !AddonBoryaState.hasAnyOrder(var0)) {
               if (var7 == null) {
                  var7 = var2.method_18467(class_1588.class, var0.method_5829().method_1014(12.0));
               }

               boolean var17 = true;

               for (class_1588 var21 : var7) {
                  if (var21 != null && var21.method_5805() && var21.method_5858(var0) <= 100.0) {
                     var17 = false;
                     break;
                  }
               }

               if (var17) {
                  var5.nextCrouchHangoutTick = var3 + 1200L;
                  var5.pendingPetPlayerId = var6.method_5667();
                  var5.pendingPetIsCrouch = true;
                  var5.pendingPetExpiresTick = var3 + 60L;
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_GIFT) && var9 <= 256.0 && !var0.неДоРазговоров() && var3 >= var5.nextGiftTick) {
               if (var5.nextGiftTick == 0L) {
                  var5.nextGiftTick = var3 + 2400L;
               } else {
                  var5.nextGiftTick = var3 + 4800L;
                  var5.wantToFindGift = true;
               }
            }

            if (AddonSkillsData.has(AddonSkill.FRIEND_ORE_SENSE) && var0.method_23318() < 52.0 && !var0.неДоРазговоров() && var3 >= var5.nextOrePingTick) {
               var5.nextOrePingTick = var3 + 1100L;
               scanAndAnnounceOre(var0, var2, false);
            }
         }
      }
   }

   public static boolean scanAndAnnounceOre(BoryaEntity var0, class_3218 var1, boolean var2) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         class_2338 var3 = var0.method_24515();
         class_2338 var4 = null;
         int var5 = 0;
         double var6 = Double.MAX_VALUE;
         String var8 = null;
         int var9 = var3.method_10263() - 16;
         int var10 = var3.method_10263() + 16;
         int var11 = Math.max(var1.method_31607(), var3.method_10264() - 8);
         int var12 = Math.min(var1.method_31600() - 1, var3.method_10264() + 8);
         int var13 = var3.method_10260() - 16;
         int var14 = var3.method_10260() + 16;
         int var15 = var1.method_32891();
         int var16 = var11 >> 4;
         int var17 = var12 >> 4;
         class_3215 var18 = var1.method_14178();

         for (int var19 = var9 >> 4; var19 <= var10 >> 4; var19++) {
            int var20 = Math.max(var9, var19 << 4);
            int var21 = Math.min(var10, (var19 << 4) + 15);

            for (int var22 = var13 >> 4; var22 <= var14 >> 4; var22++) {
               class_2818 var23 = var18.method_21730(var19, var22);
               if (var23 != null) {
                  class_2826[] var24 = var23.method_12006();
                  int var25 = Math.max(var13, var22 << 4);
                  int var26 = Math.min(var14, (var22 << 4) + 15);

                  for (int var27 = var16; var27 <= var17; var27++) {
                     int var28 = var27 - var15;
                     if (var28 >= 0 && var28 < var24.length) {
                        class_2826 var29 = var24[var28];
                        if (var29 != null && !var29.method_38292() && var29.method_19523(var0x -> orePriority(var0x.method_26204()) > 0)) {
                           int var30 = Math.max(var11, var27 << 4);
                           int var31 = Math.min(var12, (var27 << 4) + 15);

                           for (int var32 = var30; var32 <= var31; var32++) {
                              int var33 = var32 & 15;

                              for (int var34 = var20; var34 <= var21; var34++) {
                                 int var35 = var34 & 15;

                                 for (int var36 = var25; var36 <= var26; var36++) {
                                    class_2248 var37 = var29.method_12254(var35, var33, var36 & 15).method_26204();
                                    int var38 = orePriority(var37);
                                    if (var38 > 0) {
                                       double var39 = var34 - var3.method_10263();
                                       double var41 = var32 - var3.method_10264();
                                       double var43 = var36 - var3.method_10260();
                                       double var45 = var39 * var39 + var41 * var41 + var43 * var43;
                                       if (var38 > var5 || var38 == var5 && var45 < var6) {
                                          var5 = var38;
                                          var6 = var45;
                                          var4 = new class_2338(var34, var32, var36);
                                          var8 = oreRuName(var37);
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

         if (var4 == null) {
            if (var2) {
               AddonSpeech.speakExact(var0, "пусто, рядом вообще ничего ценного не чую", "ворчит", 3, (String)null, (class_243)null);
            }

            return false;
         } else {
            if (!var0.неДоРазговоров()
               && !var0.вОбмороке()
               && !var0.method_6113()
               && !var0.method_5765()
               && !ElytraFlightHelper.isFlying(var0)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var1.method_8510())) {
               AddonBoryaState.Data var48 = AddonBoryaState.of(var0);
               var48.pendingOrePointPos = var4;
               var48.pendingOrePointName = var8;
               var48.pendingOreExplicit = var2;
               var48.pendingOreExpiresTick = var1.method_8510() + 80L;
               return true;
            }

            int var47 = (int)Math.round(Math.sqrt(var6));
            String var49 = describeDirection(var3, var4);
            String var50 = describeVertical(var3.method_10264(), var4.method_10264());
            AddonSpeech.speakExact(
               var0, "о, чую " + var8 + "! " + var49 + ", блоков " + var47 + var50, "радость", 6, (String)null, class_243.method_24953(var4)
            );
            class_243 var51 = var0.method_33571();
            class_243 var52 = class_243.method_24953(var4);
            class_243 var53 = var52.method_1020(var51).method_1029();

            for (int var54 = 1; var54 <= 8; var54++) {
               class_243 var56 = var51.method_1019(var53.method_1021(var54 * 0.75));
               var1.method_14199(class_2398.field_11207, var56.field_1352, var56.field_1351, var56.field_1350, 1, 0.05, 0.05, 0.05, 0.01);
            }

            var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_26980, class_3419.field_15254, 0.8F, 1.35F);
            AddonSkillsData var55 = AddonSkillsData.get(var1.method_8503());
            if (var55 != null && var2) {
               var55.addXp(var1.method_8503(), AddonBranch.FRIEND, 10);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private static void tickMineWatchdog(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2, long var3) {
      if (var1.method_27983() == class_1937.field_25179 && !ElytraFlightHelper.isFlying(var0)) {
         class_2338 var5 = var0.method_24515();
         boolean var6 = var1.method_8311(var5.method_10084()) && var0.method_23318() >= 56.0;
         class_3222 var7 = findNearestPlayer(var1, var0, 64.0);
         if (var0.шахта() != null && var0.шахта().заперта() && var0.шахта() instanceof MineLockAccessor var9) {
            boolean var10 = var7 == null || var1.method_8311(var7.method_24515().method_10084()) && var7.method_23318() >= 56.0;
            if (var6 && var10) {
               var9.boryaaddon$clearStuckMineLock();
            }
         }

         var2.mineStuckSeconds = 0;
      } else {
         var2.mineStuckSeconds = 0;
      }
   }

   private static class_2338 findSafeCaveSpotNear(class_3218 var0, class_2338 var1) {
      for (int var2 = 2; var2 <= 4; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -2; var5 <= 2; var5++) {
                     class_2338 var6 = var1.method_10069(var3, var5, var4);
                     if (var0.method_8316(var6).method_15769()
                        && var0.method_8316(var6.method_10074()).method_15769()
                        && !var0.method_8320(var6).method_51366()
                        && !var0.method_8320(var6.method_10084()).method_51366()) {
                        class_2680 var7 = var0.method_8320(var6.method_10074());
                        if (var7.method_26206(var0, var6.method_10074(), class_2350.field_11036)
                           && !var7.method_27852(class_2246.field_10092)
                           && !var7.method_27852(class_2246.field_10029)) {
                           return var6.method_10062();
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void onCreeperExploded(class_1548 var0) {
      HumanCombatAndCreeper.onCreeperExploded(var0);
   }

   public static boolean pingAndHighlightBorya(class_3222 var0, double var1) {
      if (var0 != null && SpeechFormatHelper.isPingReady(var0)) {
         class_3218 var3 = var0.method_51469();
         BoryaEntity var4 = BoryaMultiplayerHelper.findOwnedBoryaAcrossServer(var3.method_8503(), var0.method_5667());
         if (var4 != null && var4.method_37908() != var3) {
            SpeechFormatHelper.recordPing(var0);
            String var14 = var4.method_37908().method_27983() == class_1937.field_25180
               ? "в Аду"
               : (var4.method_37908().method_27983() == class_1937.field_25181 ? "в Энде" : "в Обычном мире");
            var0.method_43496(
               class_2561.method_43470(
                  "§6[Боря] §eТвой Боря сейчас "
                     + var14
                     + " (§7X="
                     + var4.method_24515().method_10263()
                     + " Y="
                     + var4.method_24515().method_10264()
                     + " Z="
                     + var4.method_24515().method_10260()
                     + "§e)!"
               )
            );
            return true;
         }

         double var5 = var4 != null ? var4.method_5858(var0) : Double.MAX_VALUE;
         if (var4 == null) {
            double var7 = Math.max(var1, 256.0);
            List var9 = var3.method_8390(BoryaEntity.class, var0.method_5829().method_1014(var7), class_1309::method_5805);
            var5 = var7 * var7;

            for (BoryaEntity var11 : var9) {
               if (!BoryaMultiplayerHelper.isOwnedByOther(var11, var0)) {
                  double var12 = var11.method_5858(var0);
                  if (var12 <= var5) {
                     var5 = var12;
                     var4 = var11;
                  }
               }
            }
         }

         if (var4 == null) {
            var0.method_43496(class_2561.method_43470("§6[Боря] §cТвой Боря сейчас в выгруженных чанках (слишком далеко)!"));
            return false;
         }

         if (!var4.погиб() && !var4.вОбмороке()) {
            SpeechFormatHelper.recordPing(var0);
            var4.method_6092(new class_1293(class_1294.field_5912, 400, 0, false, false));

            for (int var16 = 0; var16 < 6; var16++) {
               var3.method_14199(
                  class_2398.field_11207, var4.method_23317(), var4.method_23318() + 0.5 + var16 * 0.55, var4.method_23321(), 2, 0.2, 0.1, 0.2, 0.02
               );
            }

            var3.method_14199(class_2398.field_29642, var4.method_23317(), var4.method_23318() + 1.1, var4.method_23321(), 14, 0.45, 0.6, 0.45, 0.05);
            var3.method_8396((class_1657)null, var0.method_24515(), class_3417.field_26980, class_3419.field_15248, 0.85F, 1.35F);
            var3.method_8396((class_1657)null, var0.method_24515(), class_3417.field_15051, class_3419.field_15248, 0.7F, 1.05F);
            var3.method_8396((class_1657)null, var4.method_24515(), class_3417.field_15051, class_3419.field_15254, 1.0F, 1.05F);
            int var17 = (int)Math.round(Math.sqrt(var5));
            String var18 = describeDirection8(var0.method_24515(), var4.method_24515());
            String var20 = describeVertical(var0.method_24515().method_10264(), var4.method_24515().method_10264());
            var0.method_43496(
               class_2561.method_43470(
                  "§6[Боря] §eПодсвечен на 20 сек! §7(" + var17 + " бл., " + var18 + var20 + ", Y=" + var4.method_24515().method_10264() + ")"
               )
            );
            if (!var4.погиб() && !var4.вОбмороке() && !var4.method_6113()) {
               var4.eyes().смотреть(var0.method_33571(), true);
               AddonSpeech.speak(var4, AddonSpeech.Group.PING_RESPONSE, var0.method_33571(), true, 80L);
               BoryaCaveEscapeHelper.scheduleFairCallRescue(var4, var3, var0);
            }

            return true;
         } else {
            int var15 = (int)Math.round(Math.sqrt(var5));
            String var8 = describeDirection8(var0.method_24515(), var4.method_24515());
            String var19 = describeVertical(var0.method_24515().method_10264(), var4.method_24515().method_10264());
            var0.method_43496(
               class_2561.method_43470(
                  "§6[Боря] §cБоря сейчас без сознания и не откликается (§7"
                     + var15
                     + " бл., "
                     + var8
                     + var19
                     + ", X="
                     + var4.method_24515().method_10263()
                     + " Y="
                     + var4.method_24515().method_10264()
                     + " Z="
                     + var4.method_24515().method_10260()
                     + "§c)"
               )
            );
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tickFast(BoryaEntity var0) {
      HumanCombatAndCreeper.tickFast(var0);
   }

   private static void tickAntiCreeperUrgent(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2, long var3) {
      HumanCombatAndCreeper.tickAntiCreeperUrgent(var0, var1, var2, var3);
   }

   private static void tickForFriendTier4(BoryaEntity var0, class_3218 var1, class_3222 var2, AddonBoryaState.Data var3, long var4, double var6) {
      HumanCombatAndCreeper.tickForFriendTier4(var0, var1, var2, var3, var4, var6);
   }

   private static void tickLuckyPartnerTier5(
      BoryaEntity var0, class_3218 var1, class_3222 var2, AddonBoryaState.Data var3, long var4, double var6, List<class_1588> var8
   ) {
      if (var6 <= 196.0) {
         var2.method_6092(new class_1293(class_1294.field_5926, 80, 0, true, false));
      }

      double var9 = var0.meters().value("отношения");
      if (var9 < 9.9) {
         var0.meters().set("отношения", Math.min(10.0, var9 + 0.15));
      }

      double var11 = var0.meters().value("энергия");
      if (var11 < 9.8) {
         var0.meters().set("энергия", Math.min(10.0, var11 + 0.12));
      }

      if (var8 != null && !var8.isEmpty()) {
         var2.method_6092(new class_1293(class_1294.field_5907, 60, 0, true, false));
         var0.method_6092(new class_1293(class_1294.field_5907, 60, 0, true, false));
      }

      if (var6 <= 144.0 && var2.method_6032() <= var2.method_6063() * 0.5F && var4 >= var3.nextMedicPotionTick) {
         class_1799 var13 = takeHealingSplashFromBag(var0.bag());
         if (!var13.method_7960()) {
            var3.nextMedicPotionTick = var4 + 240L;
            class_1686 var14 = new class_1686(var1, var0);
            var14.method_16940(var13);
            class_243 var15 = var2.method_33571().method_1020(var0.method_33571());
            double var16 = Math.hypot(var15.field_1352, var15.field_1350);
            var14.method_7485(var15.field_1352, var15.field_1351 + var16 * 0.22, var15.field_1350, 0.75F, 4.0F);
            var1.method_8649(var14);
            var0.method_6104(class_1268.field_5808);
            var1.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14910, class_3419.field_15254, 0.7F, 1.0F);
            AddonSpeech.speakExact(var0, "лови зелье, подлечись скорее!", "радость", 9, (String)null, var2.method_33571());
         }
      }
   }

   private static class_1799 takeHealingSplashFromBag(class_1263 var0) {
      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         class_1799 var2 = var0.method_5438(var1);
         if (!var2.method_7960() && (var2.method_31574(class_1802.field_8436) || var2.method_31574(class_1802.field_8150))) {
            class_1844 var3 = (class_1844)var2.method_57824(class_9334.field_49651);
            if (var3 != null) {
               boolean var4 = false;

               for (class_1293 var6 : var3.method_57397()) {
                  if (var6.method_5579().equals(class_1294.field_5915) || var6.method_5579().equals(class_1294.field_5924)) {
                     var4 = true;
                     break;
                  }
               }

               if (var4) {
                  class_1799 var7 = var2.method_7971(1);
                  if (var2.method_7960()) {
                     var0.method_5447(var1, class_1799.field_8037);
                  }

                  var0.method_5431();
                  return var7;
               }
            }
         }
      }

      return class_1799.field_8037;
   }

   public static boolean trySoulboundSave(class_3222 var0) {
      return trySoulboundSave(var0, null);
   }

   public static boolean trySoulboundSave(class_3222 var0, class_1282 var1) {
      if (var0 == null || !AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
         return false;
      }

      if (var1 != null && var1.method_48789(class_8103.field_42242)) {
         return false;
      }

      if (var0.method_37908() instanceof class_3218 var3) {
         if (var0.method_23318() < var3.method_31607() - 32.0) {
            return false;
         }

         List var4 = var3.method_8390(
            BoryaEntity.class,
            var0.method_5829().method_1014(24.0),
            var1x -> var1x.method_5805()
               && !var1x.погиб()
               && !var1x.вОбмороке()
               && !var1x.method_6113()
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1x, var0)
         );
         if (var4.isEmpty()) {
            return false;
         }

         long var5 = var3.method_8510();
         var4.sort((var1x, var2) -> {
            boolean var3x = var0.method_5667().equals(BoryaMultiplayerHelper.getOwnerUuid(var1x));
            boolean var4x = var0.method_5667().equals(BoryaMultiplayerHelper.getOwnerUuid(var2));
            if (var3x != var4x) {
               return var3x ? -1 : 1;
            } else {
               return Double.compare(var1x.method_5858(var0), var2.method_5858(var0));
            }
         });

         for (BoryaEntity var8 : var4) {
            AddonBoryaState.Data var9 = AddonBoryaState.of(var8);
            if (var5 >= var9.nextSoulboundTick) {
               var9.nextSoulboundTick = var5 + 12000L;
               var0.method_6033(4.0F);
               var0.method_6012();
               var0.method_6092(new class_1293(class_1294.field_5924, 160, 1));
               var0.method_6092(new class_1293(class_1294.field_5907, 100, 1));
               var0.method_6092(new class_1293(class_1294.field_5918, 160, 0));
               var3.method_14199(class_2398.field_11220, var0.method_23317(), var0.method_23318() + 1.0, var0.method_23321(), 32, 0.6, 0.8, 0.6, 0.25);
               var3.method_8396((class_1657)null, var0.method_24515(), class_3417.field_14931, class_3419.field_15248, 0.85F, 1.15F);
               AddonSpeech.speakExact(var8, "эй! не вздумай тут помирать! вытащил тебя", "урон", 5, (String)null, var0.method_33571());
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void tickGreenThumb(BoryaEntity var0, class_3218 var1) {
      class_2338 var2 = var0.method_24515();
      int var3 = 0;

      for (int var4 = 0; var4 < 28 && var3 < 2; var4++) {
         int var8 = var1.method_8409().method_43048(21) - 10;
         int var9 = var1.method_8409().method_43048(5) - 2;
         int var10 = var1.method_8409().method_43048(21) - 10;
         class_2338 var5 = var2.method_10069(var8, var9, var10);
         class_2680 var6 = var1.method_8320(var5);
         class_2248 var7 = var6.method_26204();
         if ((
               var7 instanceof class_2302 var11 && !var11.method_9825(var6)
                  || var7 instanceof class_3830 && (Integer)var6.method_11654(class_3830.field_17000) < 3
                  || var7 instanceof class_2473
                  || var7 instanceof class_2211
                  || var7 instanceof class_2202
            )
            && var7 instanceof class_2256 var12
            && var12.method_9651(var1, var5, var6)) {
            var12.method_9652(var1, var1.method_8409(), var5, var6);
            var1.method_14199(class_2398.field_11211, var5.method_10263() + 0.5, var5.method_10264() + 0.5, var5.method_10260() + 0.5, 3, 0.25, 0.2, 0.25, 0.02);
            var3++;
         }
      }
   }

   private static void tickHerdAuras(BoryaEntity var0, class_3218 var1) {
      class_238 var2 = var0.method_5829().method_1009(14.0, 5.0, 14.0);
      boolean var3 = AddonSkillsData.has(AddonSkill.HERD_CARE);
      boolean var4 = AddonSkillsData.has(AddonSkill.HERD_MILK);

      for (class_1429 var6 : var1.method_8390(
         class_1429.class, var2, var0x -> var0x.method_5805() && !(var0x instanceof class_1569) && !(var0x instanceof class_4985)
      )) {
         if (var3) {
            if (var6.method_6032() < var6.method_6063()) {
               var6.method_6025(1.5F);
               var1.method_14199(class_2398.field_11201, var6.method_23317(), var6.method_23318() + 0.8, var6.method_23321(), 2, 0.25, 0.2, 0.25, 0.02);
            }

            if (var6 instanceof class_1296 && var6.method_6109()) {
               var6.method_5615(10);
               var1.method_14199(class_2398.field_11211, var6.method_23317(), var6.method_23318() + 0.65, var6.method_23321(), 2, 0.22, 0.2, 0.22, 0.02);
            }
         }

         if (var4 && var6.method_5618() > 0) {
            var6.method_5614(Math.max(0, var6.method_5618() - 100));
         }
      }
   }

   private static void tickFishingPerks(BoryaEntity var0, class_3218 var1) {
      class_3222 var2 = findNearestPlayer(var1, var0, 14.0);
      if (var2 != null && AddonSkillsData.has(AddonSkill.FISH_COOP)) {
         boolean var3 = var2.field_7513 != null
            || var2.method_6047().method_7909() instanceof class_1787
            || var2.method_6079().method_7909() instanceof class_1787;
         if (var3) {
            var2.method_6092(new class_1293(class_1294.field_5926, 80, 0, true, false));
         }
      }
   }

   private static boolean isNearLitCampfire(class_3218 var0, class_2338 var1) {
      return CoreBugFixHooks.hasBlockEntityNearby(var0, var1, 6, 2, 2, var0x -> {
         if (!(var0x instanceof class_3924)) {
            return false;
         }

         class_2680 var1x = var0x.method_11010();
         return var1x.method_28498(class_3922.field_17352) && (Boolean)var1x.method_11654(class_3922.field_17352);
      });
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325() && var8.method_5805() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.method_5858(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   static boolean isSafeGiftFood(class_1799 var0) {
      return var0 != null && !var0.method_7960() && var0.method_57826(class_9334.field_50075)
         ? !var0.method_31574(class_1802.field_8511)
            && !var0.method_31574(class_1802.field_8680)
            && !var0.method_31574(class_1802.field_8635)
            && !var0.method_31574(class_1802.field_8323)
            && !var0.method_31574(class_1802.field_8233)
            && !var0.method_31574(class_1802.field_8766)
            && !var0.method_31574(class_1802.field_8726)
            && !var0.method_31574(class_1802.field_8463)
            && !var0.method_31574(class_1802.field_8367)
            && !var0.method_31574(class_1802.field_50140)
         : false;
   }

   static boolean hasSpareFoodInBag(class_1263 var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (isSafeGiftFood(var3)) {
            var1 += var3.method_7947();
            if (var1 >= 3) {
               return true;
            }
         }
      }

      return false;
   }

   static class_1799 takeSpareFoodFromBag(class_1263 var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (isSafeGiftFood(var3)) {
            var1 += var3.method_7947();
         }
      }

      if (var1 < 3) {
         return class_1799.field_8037;
      }

      for (int var5 = 0; var5 < var0.method_5439(); var5++) {
         class_1799 var6 = var0.method_5438(var5);
         if (isSafeGiftFood(var6)) {
            class_1799 var4 = var6.method_7971(1);
            if (var6.method_7960()) {
               var0.method_5447(var5, class_1799.field_8037);
            }

            var0.method_5431();
            return var4;
         }
      }

      return class_1799.field_8037;
   }

   private static void tossItemToward(class_3218 var0, BoryaEntity var1, class_1657 var2, class_1799 var3) {
      class_1542 var4 = new class_1542(var0, var1.method_23317(), var1.method_23320() - 0.2, var1.method_23321(), var3);
      class_243 var5 = var2.method_19538().method_1031(0.0, 0.6, 0.0).method_1020(var1.method_33571()).method_1029().method_1021(0.32);
      var4.method_18800(var5.field_1352, Math.max(0.15, var5.field_1351), var5.field_1350);
      var4.method_6982(10);
      var0.method_8649(var4);
   }

   private static int orePriority(class_2248 var0) {
      if (var0 == class_2246.field_22109) {
         return 6;
      } else if (var0 == class_2246.field_10442 || var0 == class_2246.field_29029) {
         return 5;
      } else if (var0 == class_2246.field_10013 || var0 == class_2246.field_29220) {
         return 4;
      } else if (var0 == class_2246.field_10571 || var0 == class_2246.field_29026 || var0 == class_2246.field_23077) {
         return 3;
      } else if (var0 != class_2246.field_10090 && var0 != class_2246.field_29028 && var0 != class_2246.field_10080 && var0 != class_2246.field_29030) {
         return var0 != class_2246.field_10212 && var0 != class_2246.field_29027 ? 0 : 1;
      } else {
         return 2;
      }
   }

   private static String oreRuName(class_2248 var0) {
      if (var0 == class_2246.field_22109) {
         return "древние обломки";
      } else if (var0 == class_2246.field_10442 || var0 == class_2246.field_29029) {
         return "алмазы";
      } else if (var0 == class_2246.field_10013 || var0 == class_2246.field_29220) {
         return "изумруды";
      } else if (var0 == class_2246.field_10571 || var0 == class_2246.field_29026 || var0 == class_2246.field_23077) {
         return "золото";
      } else if (var0 != class_2246.field_10090 && var0 != class_2246.field_29028) {
         return var0 != class_2246.field_10080 && var0 != class_2246.field_29030 ? "железо" : "редстоун";
      } else {
         return "лазурит";
      }
   }

   static String describeDirection(class_2338 var0, class_2338 var1) {
      int var2 = var1.method_10263() - var0.method_10263();
      int var3 = var1.method_10260() - var0.method_10260();
      if (Math.abs(var2) <= 2 && Math.abs(var3) <= 2) {
         return "прямо тут";
      } else if (Math.abs(var2) > Math.abs(var3)) {
         return var2 > 0 ? "на восток" : "на запад";
      } else {
         return var3 > 0 ? "на юг" : "на север";
      }
   }

   static String describeDirection8(class_2338 var0, class_2338 var1) {
      int var2 = var1.method_10263() - var0.method_10263();
      int var3 = var1.method_10260() - var0.method_10260();
      if (var2 * var2 + var3 * var3 <= 9) {
         return "совсем рядом";
      } else {
         double var4 = Math.toDegrees(Math.atan2(var3, var2));
         if (var4 >= -22.5 && var4 < 22.5) {
            return "на восток";
         } else if (var4 >= 22.5 && var4 < 67.5) {
            return "на юго-восток";
         } else if (var4 >= 67.5 && var4 < 112.5) {
            return "на юг";
         } else if (var4 >= 112.5 && var4 < 157.5) {
            return "на юго-запад";
         } else if (var4 >= 157.5 || var4 < -157.5) {
            return "на запад";
         } else if (var4 >= -157.5 && var4 < -112.5) {
            return "на северо-запад";
         } else {
            return var4 >= -112.5 && var4 < -67.5 ? "на север" : "на северо-восток";
         }
      }
   }

   static String describeVertical(int var0, int var1) {
      int var2 = var1 - var0;
      if (var2 >= 3) {
         return ", выше";
      } else {
         return var2 <= -3 ? ", ниже" : "";
      }
   }
}
