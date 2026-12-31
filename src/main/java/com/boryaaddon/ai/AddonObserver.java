package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1309;
import net.minecraft.class_1428;
import net.minecraft.class_1429;
import net.minecraft.class_1542;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2302;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2473;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3481;
import net.minecraft.class_3830;
import net.minecraft.class_9334;

public final class AddonObserver {
   private static final long OBS_COOLDOWN_TICKS = 220L;

   private AddonObserver() {
   }

   public static void tickSecond(BoryaEntity var0, class_3218 var1) {
      if (!var0.вОбмороке() && !var0.method_6113()) {
         long var2 = var1.method_8510();
         AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
         if (var4.crouchUntilTick > 0L && var2 >= var4.crouchUntilTick) {
            var4.crouchUntilTick = 0L;
            var0.присесть(false);
         }

         AddonSkillsData var5 = AddonSkillsData.get(var1.method_8503());
         if (var5 != null) {
            AddonSkillsData.BranchState var6 = var5.state(AddonBranch.GARDEN);
            if (!var6.discovered && var6.observations >= 14 && OpenSkills.инструменты() >= 1) {
               completeDiscovery(var0, var1, var5, AddonBranch.GARDEN, "инструменты есть, с грядками разобрался. могу помогать в огороде! (Садовничество в K)");
            }
         }

         int var7 = var0.field_6012 / 20;
         if (var7 % 3 == 0) {
            watchNearbyAnimals(var0, var1, var4, var5);
         } else if (var7 % 3 == 1) {
            watchNearbyCropsAndTrees(var0, var1, var4, var5);
         } else {
            watchCompanionMoments(var0, var1, var4);
         }
      }
   }

   public static void onPlayerHerdAction(BoryaEntity var0, class_3218 var1, class_1429 var2, String var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.method_8503());
      if (var4 != null && !var0.вОбмороке() && !var0.method_6113()) {
         long var5 = var1.method_8510();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.HERD);
         class_243 var9 = var2.method_33571();
         if (var8.discovered) {
            if (var5 >= var7.nextHerdObsTick) {
               var7.nextHerdObsTick = var5 + 100L;
               var4.addXp(var1.method_8503(), AddonBranch.HERD, "milk".equals(var3) ? 3 : 2);
            }

            if ("feed".equals(var3)
               && AddonSkillsData.has(AddonSkill.HERD_FEED)
               && var5 >= var7.nextCoopFeedTick
               && var7.coopFeedPartnerId == null
               && !AddonBoryaState.hasAnyOrder(var0)
               && !var0.неДоРазговоров()) {
               List var10 = var1.method_8390(
                  var2.getClass(),
                  var2.method_5829().method_1014(10.0),
                  var1x -> var1x != var2 && var1x.method_5805() && var1x.method_5618() == 0 && var1x.method_6482() && !var1x.method_6479()
               );
               if (!var10.isEmpty() && !AddonBoryaState.findInBagOrChest(var0, var2::method_6481, 0).method_7960()) {
                  var7.coopFeedPartnerId = ((class_1429)var10.get(0)).method_5667();
                  var7.coopFeedExpiresTick = var5 + 80L;
                  var7.nextCoopFeedTick = var5 + 500L;
                  return;
               }
            }

            if (var1.method_8409().method_43057() < 0.16F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_WORK_CHATTER, var9, false, 520L);
            }
         } else if (var5 >= var7.nextHerdObsTick) {
            var7.nextHerdObsTick = var5 + 220L;
            boolean var12 = "shear".equals(var3) || "milk".equals(var3);
            int var11 = var4.recordObservation(AddonBranch.HERD, 1, var12);
            if (var11 >= 14) {
               if (!var8.sawSpecialEvent) {
                  AddonSpeech.speakExact(
                     var0, "почти перестал их бояться. покажи ещё разок как стричь, доить или как мелкие появляются", "вопрос", 8, "INSPECT_CROUCH", var9
                  );
               } else {
                  completeDiscovery(var0, var1, var4, AddonBranch.HERD, "ладно, больше не боюсь. могу помогать со скотом! (Животноводство в K)");
               }
            } else if ("shear".equals(var3)) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_SHEAR, var9, true, 160L);
            } else if ("milk".equals(var3)) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_MILK, var9, true, 160L);
            } else if (var11 <= 5) {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_SCARED, var9, true, 160L);
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_CURIOUS, var9, true, 160L);
            }
         }
      }
   }

   public static void onPlayerGardenAction(BoryaEntity var0, class_3218 var1, class_2338 var2, String var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.method_8503());
      if (var4 != null && !var0.вОбмороке() && !var0.method_6113()) {
         long var5 = var1.method_8510();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.GARDEN);
         class_243 var9 = class_243.method_24953(var2);
         if (var8.discovered) {
            if (var5 >= var7.nextGardenObsTick) {
               var7.nextGardenObsTick = var5 + 60L;
               var4.addXp(var1.method_8503(), AddonBranch.GARDEN, "bonemeal".equals(var3) ? 2 : 1);
            }

            if ("bonemeal".equals(var3) && var1.method_8409().method_43057() < 0.25F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_BONEMEAL_SHOCK, var9, false, 520L);
            }
         } else if (var5 >= var7.nextGardenObsTick) {
            var7.nextGardenObsTick = var5 + 220L;
            boolean var10 = "bonemeal".equals(var3);
            int var11 = var4.recordObservation(AddonBranch.GARDEN, 1, var10 || "harvest".equals(var3));
            if (var11 >= 14) {
               if (OpenSkills.инструменты() < 1) {
                  AddonSpeech.speakExact(
                     var0, "с грядками я вроде понял, но сначала научи деревянным инструментам в Боре (K)", "вопрос", 8, "INSPECT_CROUCH", var9
                  );
               } else {
                  completeDiscovery(var0, var1, var4, AddonBranch.GARDEN, "разобрался с огородом, можно браться за грядки! (Садовничество в K)");
               }
            } else if (var10) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_BONEMEAL_SHOCK, var9, true, 160L);
            } else if (var11 <= 5) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_CONFUSED, var9, true, 160L);
            } else if (var11 <= 9) {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, var9, true, 160L);
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_CURIOUS, var9, true, 160L);
            }
         }
      }
   }

   public static void onFriendshipMoment(BoryaEntity var0, class_3218 var1, int var2, boolean var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.method_8503());
      if (var4 != null && !var0.вОбмороке() && !var0.method_6113()) {
         long var5 = var1.method_8510();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.FRIEND);
         class_3222 var9 = null;
         double var10 = 256.0;

         for (class_3222 var13 : var1.method_18456()) {
            if (var13 != null && var13.method_5805() && !var13.method_7325()) {
               double var14 = var13.method_5858(var0);
               if (var14 < var10) {
                  var10 = var14;
                  var9 = var13;
               }
            }
         }

         if (var8.discovered) {
            if (var5 >= var7.nextFriendObsTick) {
               var7.nextFriendObsTick = var5 + 80L;
               int var16 = Math.max(3, var2 * 5);
               int var18 = var8.level;
               int var19 = var8.xp;
               var4.addXp(var1.method_8503(), AddonBranch.FRIEND, var16);
               int var15 = var8.level > var18 ? Math.max(1, var16) : Math.max(0, var8.xp - var19);
               if (var9 != null && var15 > 0) {
                  var9.method_7353(class_2561.method_43470("§d❤ §fДружба §a+" + var15 + " XP"), true);
               }
            }

            if (var2 >= 2 && var1.method_8409().method_43057() < 0.25F) {
               AddonReactTask.queue(var0, "CELEBRATE_HOP", var0.method_19538(), 9);
            }
         } else if (var5 >= var7.nextFriendObsTick) {
            var7.nextFriendObsTick = var5 + 40L;
            int var17 = var4.recordObservation(AddonBranch.FRIEND, Math.max(1, var2), var2 >= 2);
            if (var17 >= 8) {
               completeDiscovery(var0, var1, var4, AddonBranch.FRIEND, "слушай, ты реально мой лучший друг. спасибо что берёшь с собой (Дружба в K)");
               var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.4, var0.method_23321(), 14, 0.5, 0.5, 0.5, 0.05);
            } else {
               if (var9 != null) {
                  var9.method_7353(class_2561.method_43470("§d❤ §fБоря привязывается к тебе... §e(" + Math.min(8, var17) + "/8 до ветки Дружба)"), true);
               }

               if (var3 && var17 % 3 == 0) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_WARM, var0.method_19538(), false, 360L);
               }
            }
         }
      }
   }

   private static void watchNearbyAnimals(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2, AddonSkillsData var3) {
      class_238 var4 = var0.method_5829().method_1009(14.0, 5.0, 14.0);
      List var5 = var1.method_8390(class_1429.class, var4, class_1309::method_5805);
      boolean var6 = var2.trackedAnimals.isEmpty();
      long var7 = var1.method_8510();
      if (var7 >= var2.nextAmbientReactTick) {
         List var9 = var1.method_8390(
            class_1542.class,
            var4,
            var1x -> var1x.method_5805()
               && var1x.method_6983().method_31574(class_1802.field_8803)
               && var1x.method_6985() < 60
               && !var2.seenEggDrops.contains(var1x.method_5667())
         );
         if (!var9.isEmpty() && !var1.method_18467(class_1428.class, var4).isEmpty()) {
            class_1542 var18 = (class_1542)var9.get(0);
            var2.seenEggDrops.add(var18.method_5667());
            var2.nextAmbientReactTick = var7 + 420L;
            AddonSpeech.speak(var0, AddonSpeech.Group.HERD_EGG_LAID, var18.method_19538(), true, 160L);
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               var3.recordObservation(AddonBranch.HERD, 1, false);
            }

            return;
         }
      }

      for (class_1429 var10 : var5) {
         UUID var11 = var10.method_5667();
         boolean var12 = var10.method_6109();
         Boolean var13 = var2.trackedAnimals.put(var11, var12);
         if (!var6 && var13 == null && var12) {
            var1.method_14199(class_2398.field_11201, var10.method_23317(), var10.method_23318() + 0.85, var10.method_23321(), 3, 0.25, 0.2, 0.25, 0.03);
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               int var19 = var3.recordObservation(AddonBranch.HERD, 2, true);
               if (var19 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.HERD, "ой какой миленький! всё, я больше не боюсь (Животноводство в K)");
               } else {
                  AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_BORN, var10.method_33571(), true, 180L);
               }
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_BORN, var10.method_33571(), false, 360L);
               if (var3 != null) {
                  var3.addXp(var1.method_8503(), AddonBranch.HERD, 3);
               }
            }

            return;
         }

         if (!var6 && Boolean.TRUE.equals(var13) && !var12) {
            if (var3 != null && !var3.state(AddonBranch.HERD).discovered) {
               int var14 = var3.recordObservation(AddonBranch.HERD, 2, true);
               if (var14 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.HERD, "ОФИГЕТЬ ОНО ВЫРОСЛО! ладно, я должен в этом разобраться (Животноводство в K)");
               } else {
                  AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_GREW_UP, var10.method_33571(), true, 180L);
               }
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.HERD_BABY_GREW_UP, var10.method_33571(), true, 260L);
               if (var3 != null) {
                  var3.addXp(var1.method_8503(), AddonBranch.HERD, 5);
               }
            }

            return;
         }

         if (var10.method_6479() && var7 >= var2.reactedInLove.getOrDefault(var11, 0L) && var7 >= var2.nextAmbientReactTick) {
            var2.reactedInLove.put(var11, var7 + 1800L);
            var2.nextAmbientReactTick = var7 + 360L;
            AddonSpeech.speak(var0, AddonSpeech.Group.HERD_IN_LOVE, var10.method_33571(), true, 180L);
            return;
         }
      }

      if (var2.trackedAnimals.size() > 64) {
         var2.trackedAnimals.clear();

         for (class_1429 var17 : var5) {
            var2.trackedAnimals.put(var17.method_5667(), var17.method_6109());
         }
      }

      if (var2.seenEggDrops.size() > 48) {
         var2.seenEggDrops.clear();
      }
   }

   private static void watchNearbyCropsAndTrees(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2, AddonSkillsData var3) {
      class_2338 var4 = var0.method_24515();
      long var5 = var1.method_8510();
      boolean var7 = var2.watchedCrops.isEmpty();
      Iterator var8 = var2.watchedSaplings.iterator();

      while (var8.hasNext()) {
         class_2338 var9 = (class_2338)var8.next();
         if (var9.method_10262(var4) > 484.0) {
            var8.remove();
         } else {
            class_2680 var10 = var1.method_8320(var9);
            if (!(var10.method_26204() instanceof class_2473)) {
               var8.remove();
               if (var10.method_26164(class_3481.field_15475)) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_TREE_SHOCK, class_243.method_24953(var9).method_1031(0.0, 1.5, 0.0), true, 180L);
                  if (var3 != null && !var3.state(AddonBranch.GARDEN).discovered) {
                     int var11 = var3.recordObservation(AddonBranch.GARDEN, 2, true);
                     if (var11 >= 14 && OpenSkills.инструменты() >= 1) {
                        completeDiscovery(var0, var1, var3, AddonBranch.GARDEN, "ИЗ ПАЛКИ ВЫРОСЛО ДЕРЕВО! всё, я в теме (Садовничество в K)");
                     }
                  } else if (var3 != null) {
                     var3.addXp(var1.method_8503(), AddonBranch.GARDEN, 4);
                  }

                  return;
               }
            }
         }
      }

      Iterator var17 = var2.watchedFarmland.iterator();

      while (var17.hasNext()) {
         class_2338 var18 = (class_2338)var17.next();
         if (var18.method_10262(var4) > 324.0) {
            var17.remove();
         } else {
            class_2680 var21 = var1.method_8320(var18);
            if (!var21.method_27852(class_2246.field_10362)) {
               var17.remove();
               if (var21.method_27852(class_2246.field_10566) && var5 >= var2.nextAmbientReactTick) {
                  var2.nextAmbientReactTick = var5 + 360L;
                  AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_TRAMPLE, class_243.method_24953(var18), true, 180L);
                  return;
               }
            }
         }
      }

      for (int var19 = 0; var19 < 18; var19++) {
         class_2338 var22 = var4.method_10069(
            var1.method_8409().method_43048(17) - 8, var1.method_8409().method_43048(5) - 2, var1.method_8409().method_43048(17) - 8
         );
         class_2680 var12 = var1.method_8320(var22);
         class_2338 var13 = var22.method_10062();
         if (var12.method_26204() instanceof class_2473 && var2.watchedSaplings.size() < 24) {
            var2.watchedSaplings.add(var13);
         } else if (var12.method_27852(class_2246.field_10362) && var2.watchedFarmland.size() < 32) {
            var2.watchedFarmland.add(var13);
         } else {
            int var14 = cropAge(var12);
            if (var14 >= 0) {
               Integer var15 = var2.watchedCrops.put(var13, var14);
               if (!var7 && var15 != null && var14 > var15 && isFullyGrown(var12) && var5 >= var2.nextAmbientReactTick) {
                  var2.nextAmbientReactTick = var5 + 420L;
                  if (var3 != null && !var3.state(AddonBranch.GARDEN).discovered) {
                     int var16 = var3.recordObservation(AddonBranch.GARDEN, 1, true);
                     if (var16 >= 14 && OpenSkills.инструменты() >= 1) {
                        completeDiscovery(
                           var0, var1, var3, AddonBranch.GARDEN, "ОФИГЕТЬ оно прямо передо мной выросло! всё, могу сам сажать (Садовничество в K)"
                        );
                     } else {
                        AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, class_243.method_24953(var13), true, 200L);
                     }
                  } else {
                     AddonSpeech.speak(var0, AddonSpeech.Group.GARDEN_GROW_SHOCK, class_243.method_24953(var13), false, 480L);
                  }

                  return;
               }
            }
         }
      }

      if (var2.watchedCrops.size() > 80) {
         Iterator var20 = var2.watchedCrops.entrySet().iterator();

         while (var20.hasNext() && var2.watchedCrops.size() > 40) {
            var20.next();
            var20.remove();
         }
      }
   }

   private static void watchCompanionMoments(BoryaEntity var0, class_3218 var1, AddonBoryaState.Data var2) {
      long var3 = var1.method_8510();
      class_3222 var5 = null;
      double var6 = 196.0;

      for (class_3222 var9 : var1.method_18456()) {
         if (!var9.method_7325()) {
            double var10 = var9.method_5858(var0);
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      if (var5 != null) {
         if (var5.method_6032() <= 7.0F && var3 >= var2.nextLowHpWarnTick) {
            var2.nextLowHpWarnTick = var3 + 1100L;
            AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_WORRY, var5.method_33571(), true, 180L);
         } else {
            boolean var16 = var1.method_27983() == class_1937.field_25179 && BoryaBugfixes281Helper.canSeeOutsideSky(var1, var0.method_24515());
            long var17 = var1.method_8532() % 24000L;
            long var11 = var1.method_8532() / 24000L;
            if (var16 && var17 >= 50L && var17 <= 500L && var11 > 0L && var2.lastDawnDay != var11 && var3 >= var2.nextAmbientReactTick) {
               var2.lastDawnDay = var11;
               var2.nextAmbientReactTick = var3 + 500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_DAWN, var5.method_33571(), false, 240L);
            } else if (var16 && var1.method_8546() && var3 >= var2.nextAmbientReactTick && var1.method_8409().method_43057() < 0.06F) {
               var2.nextAmbientReactTick = var3 + 1500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.FRIEND_THUNDER, var5.method_33571(), false, 400L);
            } else if (var16 && var17 >= 12500L && var17 <= 13600L && var2.lastNightDay != var11 && var3 >= var2.nextAmbientReactTick) {
               var2.lastNightDay = var11;
               var2.nextAmbientReactTick = var3 + 500L;
               AddonSpeech.speak(var0, AddonSpeech.Group.NIGHT_FALL, var5.method_33571(), false, 240L);
            } else if (var16 && var1.method_8520(var0.method_24515()) && !var1.method_8546() && var3 >= var2.nextRainReactTick) {
               var2.nextRainReactTick = var3 + 2200L;
               AddonSpeech.speak(var0, AddonSpeech.Group.RAIN_COMPLAINT, var5.method_33571(), false, 260L);
            } else if (var5.method_6115() && var5.method_6030().method_57826(class_9334.field_50075) && var3 >= var2.nextEatReactTick) {
               var2.nextEatReactTick = var3 + 900L;
               AddonSpeech.speak(var0, AddonSpeech.Group.PLAYER_EATING_NEARBY, var5.method_33571(), false, 200L);
            } else if (var5.field_7513 != null && var3 >= var2.nextFishWatchReactTick) {
               var2.nextFishWatchReactTick = var3 + 260L;
               class_243 var13 = var5.field_7513.method_19538();
               var0.eyes().разглядывать(var13, 70);
               AddonSkillsData var14 = AddonSkillsData.get(var1.method_8503());
               if (var14 != null && !var14.state(AddonBranch.FISH).discovered) {
                  int var15 = var14.recordObservation(AddonBranch.FISH, 1, false);
                  if (var15 >= 14) {
                     completeDiscovery(
                        var0, var1, var14, AddonBranch.FISH, "всё, я понял как эта палка с верёвкой работает! дай удочку и наловлю нам ужин (Рыбалка в K)"
                     );
                  } else {
                     AddonSpeech.speak(var0, AddonSpeech.Group.FISH_WATCH_CAST, var13, false, 240L);
                  }
               } else if (var1.method_8409().method_43057() < 0.14F) {
                  AddonSpeech.speak(var0, AddonSpeech.Group.FISH_WATCH_CAST, var13, false, 520L);
               }
            } else if (var2.nextCasualChatTick == 0L) {
               var2.nextCasualChatTick = var3 + 1200L + var1.method_8409().method_43048(1200);
            } else if (var3 >= var2.nextCasualChatTick && !AddonBoryaState.hasAnyOrder(var0) && var0.method_5968() == null && !var0.неДоРазговоров()) {
               var2.nextCasualChatTick = var3 + 2600L + var1.method_8409().method_43048(1800);
               AddonSpeech.speak(var0, AddonSpeech.Group.CASUAL_CHATTER, var5.method_33571(), false, 300L);
            }
         }
      }
   }

   public static void onPlayerFishingCatch(BoryaEntity var0, class_3218 var1, class_3222 var2, class_243 var3) {
      AddonSkillsData var4 = AddonSkillsData.get(var1.method_8503());
      if (var4 != null && !var0.вОбмороке() && !var0.method_6113()) {
         long var5 = var1.method_8510();
         AddonBoryaState.Data var7 = AddonBoryaState.of(var0);
         AddonSkillsData.BranchState var8 = var4.state(AddonBranch.FISH);
         class_243 var9 = var3 != null ? var3 : var2.method_33571();
         if (var8.discovered) {
            if (var5 >= var7.nextFishObsTick) {
               var7.nextFishObsTick = var5 + 60L;
               int var10 = AddonSkillsData.has(AddonSkill.FISH_MASTER) ? 7 : 5;
               var4.addXp(var1.method_8503(), AddonBranch.FISH, var10);
            }

            if (var1.method_8409().method_43057() < 0.3F) {
               AddonSpeech.speak(var0, AddonSpeech.Group.FISH_PLAYER_CATCH, var9, false, 360L);
            }
         } else if (var5 >= var7.nextFishObsTick) {
            var7.nextFishObsTick = var5 + 140L;
            int var11 = var4.recordObservation(AddonBranch.FISH, 3, true);
            if (var11 >= 14) {
               completeDiscovery(var0, var1, var4, AddonBranch.FISH, "РЫБА!! всё, я тоже хочу так уметь! дай удочку (Рыбалка в K)");
            } else {
               AddonSpeech.speak(var0, AddonSpeech.Group.FISH_PLAYER_CATCH, var9, true, 160L);
            }
         }
      }
   }

   public static void onPlayerFedFish(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      AddonSkillsData var3 = AddonSkillsData.get(var1.method_8503());
      if (var3 != null && !var0.вОбмороке() && !var0.method_6113()) {
         long var4 = var1.method_8510();
         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         if (var4 >= var6.nextFishObsTick) {
            var6.nextFishObsTick = var4 + 120L;
            AddonSkillsData.BranchState var7 = var3.state(AddonBranch.FISH);
            if (var7.discovered) {
               var3.addXp(var1.method_8503(), AddonBranch.FISH, 3);
            } else {
               int var8 = var3.recordObservation(AddonBranch.FISH, 1, false);
               if (var8 >= 14) {
                  completeDiscovery(var0, var1, var3, AddonBranch.FISH, "ммм, какая вкусная рыба! пора мне самому научиться её ловить (Рыбалка в K)");
               }
            }
         }
      }
   }

   private static void completeDiscovery(BoryaEntity var0, class_3218 var1, AddonSkillsData var2, AddonBranch var3, String var4) {
      if (var2.discoverBranch(var1.method_8503(), var3)) {
         var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.2, var0.method_23321(), 18, 0.5, 0.6, 0.5, 0.1);
         AddonSpeech.speakExact(var0, var4, "радость", 9, "CELEBRATE_HOP", var0.method_19538());
      }
   }

   private static int cropAge(class_2680 var0) {
      if (var0.method_26204() instanceof class_2302 var2) {
         return var2.method_9829(var0);
      } else {
         return var0.method_26204() instanceof class_3830 ? (Integer)var0.method_11654(class_3830.field_17000) : -1;
      }
   }

   private static boolean isFullyGrown(class_2680 var0) {
      if (var0.method_26204() instanceof class_2302 var2) {
         return var2.method_9825(var0);
      } else {
         return var0.method_26204() instanceof class_3830 ? (Integer)var0.method_11654(class_3830.field_17000) >= 3 : false;
      }
   }
}
