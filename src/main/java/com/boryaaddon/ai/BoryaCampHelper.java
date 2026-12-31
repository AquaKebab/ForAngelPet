package com.boryaaddon.ai;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Sleep;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1560;
import net.minecraft.class_1588;
import net.minecraft.class_1590;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3920;
import net.minecraft.class_3922;
import net.minecraft.class_3924;
import net.minecraft.class_4836;
import net.minecraft.class_5321;
import net.minecraft.class_7260;
import net.minecraft.class_8786;
import net.minecraft.class_2350.class_2353;

public final class BoryaCampHelper {
   private static final long CAMP_SPOT_TTL_TICKS = 72000L;
   private static final long MAX_REST_TICKS = 900L;
   private static final Map<class_5321<class_1937>, Map<class_2338, Long>> TEMP_CAMP_SPOTS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCampHelper.CampJob> ACTIVE_CAMPS = new ConcurrentHashMap<>();

   private BoryaCampHelper() {
   }

   public static void clearAll() {
      TEMP_CAMP_SPOTS.clear();
      ACTIVE_CAMPS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_CAMPS.containsKey(var0.method_5667());
   }

   public static boolean isResting(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaCampHelper.CampJob var1 = ACTIVE_CAMPS.get(var0.method_5667());
      return var1 != null && var1.phase == BoryaCampHelper.Phase.COOK_AND_REST;
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         BoryaCampHelper.CampJob var1 = ACTIVE_CAMPS.remove(var0.method_5667());
         if (var1 != null) {
            var0.method_5660(false);

            try {
               var0.stop();
            } catch (Throwable var4) {
            }

            try {
               var0.method_5942().method_6340();
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static boolean hasNearbyCampThreat(class_3218 var0, BoryaEntity var1) {
      return !var0.method_8390(
            class_1588.class,
            var1.method_5829().method_1009(10.0, 4.0, 10.0),
            var1x -> {
               if (var1x == null || !var1x.method_5805() || Math.abs(var1x.method_23318() - var1.method_23318()) > 4.0) {
                  return false;
               } else if (var1x instanceof class_7260) {
                  return false;
               } else if (var1x instanceof class_1590 || var1x instanceof class_4836) {
                  return var1x.method_5968() != null;
               } else {
                  return var1x instanceof class_1560 var2
                     ? var2.method_7028() || var2.method_5968() != null
                     : var1.method_6057(var1x) || var1x.method_5858(var1) <= 25.0;
               }
            }
         )
         .isEmpty();
   }

   public static void registerTemporaryCamp(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         Map var2 = TEMP_CAMP_SPOTS.computeIfAbsent(var0.method_27983(), var0x -> new ConcurrentHashMap<>());
         long var3 = var0.method_8510();
         if (var2.size() > 64) {
            var2.entrySet().removeIf(var2x -> var2x.getValue() == null || (Long)var2x.getValue() < var3);
         }

         var2.put(var1.method_10062(), var3 + 72000L);
      }
   }

   public static boolean isNearTemporaryCamp(class_3218 var0, class_2338 var1, double var2) {
      if (var0 != null && var1 != null) {
         Map var4 = TEMP_CAMP_SPOTS.get(var0.method_27983());
         if (var4 != null && !var4.isEmpty()) {
            long var5 = var0.method_8510();
            double var7 = var2 * var2;
            Iterator var9 = var4.entrySet().iterator();

            while (var9.hasNext()) {
               Entry var10 = (Entry)var9.next();
               if (var10.getValue() != null && (Long)var10.getValue() >= var5) {
                  if (((class_2338)var10.getKey()).method_10262(var1) <= var7) {
                     return true;
                  }
               } else {
                  var9.remove();
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isCampChatCommand(String var0) {
      return var0 != null && !var0.isEmpty()
         ? var0.equals("привал")
            || var0.equals("лагерь")
            || var0.contains("разбей лагерь")
            || var0.contains("разбивай лагерь")
            || var0.contains("сделай лагерь")
            || var0.contains("поставь костер")
            || var0.contains("разведи костер")
            || var0.contains("давай привал")
            || var0.contains("устроим привал")
            || var0.contains("отдохнем здесь")
            || var0.equals("боря привал")
            || var0.equals("боря лагерь")
            || isCancelCampChat(var0)
         : false;
   }

   private static boolean isCancelCampChat(String var0) {
      return var0.contains("сверни лагерь")
         || var0.contains("сворачиваем лагерь")
         || var0.contains("хватит привал")
         || var0.contains("заканчивай привал")
         || var0.contains("убираем лагерь");
   }

   public static void tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = resolveOwnedBorya(var0, var1);
         if (var3 != null && !BoryaCombatHelper.isUnavailable(var3)) {
            if (isCancelCampChat(var2)) {
               if (isActive(var3)) {
                  cancel(var3);
                  AddonSpeech.speakExact(var3, "Сворачиваем лагерь, идем дальше!", "спокойно", 9, null, var1.method_33571());
               }
            } else {
               startCampOrder(var3, var0, var1);
            }
         }
      }
   }

   public static void toggleCampOrder(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null && !BoryaCombatHelper.isUnavailable(var0)) {
         if (isActive(var0)) {
            cancel(var0);
            AddonSpeech.speakExact(var0, "Сворачиваю привал! Куда двигаемся?", "спокойно", 9, null, var2.method_33571());
         } else {
            startCampOrder(var0, var1, var2);
         }
      }
   }

   private static BoryaEntity resolveOwnedBorya(class_3218 var0, class_3222 var1) {
      BoryaEntity var2 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 28.0);
      if (var2 != null) {
         return var2;
      }

      BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 28.0);
      return var3 != null && !BoryaMultiplayerHelper.isOwnedByOther(var3, var1) ? var3 : null;
   }

   private static void startCampOrder(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (hasNearbyCampThreat(var1, var0)) {
         AddonSpeech.speakExact(var0, "Сначала разберемся с монстрами рядом, потом привал!", "злость", 15, null, var2.method_33571());
      } else {
         class_2338 var3 = findLitCampfireNearby(var1, var0.method_24515(), 6);
         long var4 = var1.method_8510();
         if (var3 != null) {
            CoreBugFixHooks.cancelAllPhase8Tasks(var0);
            registerTemporaryCamp(var1, var3);
            BoryaCampHelper.CampJob var8 = new BoryaCampHelper.CampJob();
            var8.phase = BoryaCampHelper.Phase.COOK_AND_REST;
            var8.playerUuid = var2.method_5667();
            var8.campfirePos = var3;
            var8.restSpot = findCozySpotNearFire(var0, var1, var3);
            var8.startedTick = var4;
            var8.untilTick = var4 + 900L;
            ACTIVE_CAMPS.put(var0.method_5667(), var8);
            AddonSpeech.speakExact(var0, "Тут уже горит отличный костер! Устраиваю привал!", "радость", 9, null, class_243.method_24953(var3));
         } else if (!ensureCampfireInBag(var0)) {
            AddonSpeech.speakExact(var0, "Чтобы развести костер для привала, мне нужны 3 бревна, 3 палки и уголь!", "вопрос", 8, null, var2.method_33571());
         } else {
            class_2338 var6 = findSafeCampfireSpot(var0, var1, var2);
            if (var6 == null) {
               AddonSpeech.speakExact(var0, "Тут нет ровного безопасного места для костра, отойдем на полянку!", "вопрос", 8, null, var2.method_33571());
            } else {
               CoreBugFixHooks.cancelAllPhase8Tasks(var0);
               BoryaCampHelper.CampJob var7 = new BoryaCampHelper.CampJob();
               var7.phase = BoryaCampHelper.Phase.WALK_PLACE;
               var7.playerUuid = var2.method_5667();
               var7.campfirePos = var6;
               var7.startedTick = var4;
               var7.untilTick = var4 + 220L;
               ACTIVE_CAMPS.put(var0.method_5667(), var7);
               AddonSpeech.speakExact(var0, "Отличная мысль! Ставлю костер и устраиваем привал!", "радость", 9, null, class_243.method_24953(var6));
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         BoryaCampHelper.CampJob var2 = ACTIVE_CAMPS.get(var0.method_5667());
         if (var2 != null) {
            class_3222 var3 = var1.method_8503().method_3760().method_14602(var2.playerUuid);
            boolean var4 = var0.method_6113()
               || BoryaPortalAndSleepHelper.isSleepActive(var0)
               || var0.tasks() != null && var0.tasks().current() instanceof Sleep
               || var3 != null && var3.method_6113();
            long var5 = var1.method_8510();
            if (!var4
               && var5 < var2.untilTick
               && !BoryaCombatHelper.isUnavailable(var0)
               && !var0.method_5765()
               && var0.method_5968() == null
               && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))
               && (var5 % 10L != 0L || !hasNearbyCampThreat(var1, var0))) {
               if (var3 != null && var3.method_51469() == var1 && var3.method_5858(var0) > 324.0) {
                  cancel(var0);
               } else if (var2.phase == BoryaCampHelper.Phase.WALK_PLACE) {
                  if (var2.campfirePos != null && var1.method_8477(var2.campfirePos)) {
                     if (!var1.method_8320(var2.campfirePos).method_45474()) {
                        class_2338 var11 = findSafeCampfireSpot(var0, var1, (class_1297)(var3 != null ? var3 : var0));
                        if (var11 == null) {
                           cancel(var0);
                           return;
                        }

                        var2.campfirePos = var11;
                     }

                     double var12 = var0.method_5707(class_243.method_24953(var2.campfirePos));
                     if (!(var12 > 10.24)) {
                        class_1799 var9 = consumeOneCampfire(var0.bag());
                        if (var9.method_7960()) {
                           cancel(var0);
                        } else {
                           class_2680 var10 = var9.method_31574(class_1802.field_23842)
                              ? class_2246.field_23860.method_9564()
                              : class_2246.field_17350.method_9564();
                           var1.method_8652(var2.campfirePos, var10, 3);
                           var1.method_8396(null, var2.campfirePos, class_3417.field_14718, class_3419.field_15245, 1.0F, 0.9F);
                           var1.method_8396(null, var2.campfirePos, class_3417.field_15145, class_3419.field_15245, 0.8F, 1.0F);
                           var0.method_6104(class_1268.field_5808);
                           registerTemporaryCamp(var1, var2.campfirePos);
                           var2.phase = BoryaCampHelper.Phase.COOK_AND_REST;
                           var2.restSpot = findCozySpotNearFire(var0, var1, var2.campfirePos);
                           var2.untilTick = var5 + 900L;
                        }
                     } else {
                        if (var5 % 5L == 0L || var0.method_5942().method_6357()) {
                           CoreBugFixHooks.navigateToWorkTarget(var0, var1, var2.campfirePos, 1.15);
                        }
                     }
                  } else {
                     cancel(var0);
                  }
               } else if (var2.campfirePos != null
                  && var1.method_8477(var2.campfirePos)
                  && var1.method_8320(var2.campfirePos).method_26204() instanceof class_3922) {
                  registerTemporaryCamp(var1, var2.campfirePos);
                  if (!var2.loadedMeat && var0.method_5707(class_243.method_24953(var2.campfirePos)) <= 16.0) {
                     var2.loadedMeat = true;
                     if (tryLoadRawFoodOnCampfire(var0, var1, var2.campfirePos)) {
                        var0.method_6104(class_1268.field_5808);
                        AddonSpeech.speakExact(var0, "Закинул еду на костер, сейчас поджарится!", "радость", 9, null, class_243.method_24953(var2.campfirePos));
                     }
                  }

                  class_243 var7 = var2.restSpot != null ? var2.restSpot : class_243.method_24953(var2.campfirePos);
                  if (!(var0.method_5707(var7) > 1.0)) {
                     var0.stop();
                     var0.method_5942().method_6340();
                     var0.method_5660(true);
                     BoryaCombatHelper.turnSmoothlyToward(var0, class_243.method_24953(var2.campfirePos), 14.0F);
                     if (!var2.restedSpoken) {
                        var2.restedSpoken = true;
                        BoryaReactionAnimHelper.playEmote(var0, var1, 9, 70);
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 3.0F);
                     }

                     if (var5 % 10L == 0L && var0.meters() != null) {
                        double var8 = var0.meters().value("энергия");
                        if (var8 < 9.5) {
                           var0.meters().set("энергия", Math.min(9.5, var8 + 0.12));
                        }
                     }

                     if (var5 % 80L == 0L) {
                        var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.8, var0.method_23321(), 1, 0.2, 0.15, 0.2, 0.01);
                        BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 2.5F);
                     }
                  } else {
                     var0.method_5660(false);
                     if (var5 % 6L == 0L || var0.method_5942().method_6357()) {
                        var0.stop();
                        var0.method_5942().method_6337(var7.field_1352, var7.field_1351, var7.field_1350, 1.02);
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

   private static boolean tryLoadRawFoodOnCampfire(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (!(var1.method_8321(var2) instanceof class_3924 var3)) {
         return false;
      } else {
         class_1263 var10 = var0.bag();
         if (var10 == null) {
            return false;
         }

         int var5 = 0;

         for (int var6 = 0; var6 < var10.method_5439() && var5 < 4; var6++) {
            class_1799 var7 = var10.method_5438(var6);
            if (!var7.method_7960() && !BoryaCookingHelper.isDangerousRawOrBadFood(var7) && BoryaCookingHelper.isCookableRawFood(var7)) {
               while (!var7.method_7960() && var5 < 4) {
                  Optional var8 = var3.method_17502(var7);
                  if (var8.isEmpty()) {
                     break;
                  }

                  int var9 = ((class_3920)((class_8786)var8.get()).comp_1933()).method_8167();
                  if (!var3.method_17503(var0, var7, var9)) {
                     break;
                  }

                  var5++;
               }

               if (var7.method_7960()) {
                  var10.method_5447(var6, class_1799.field_8037);
               }
            }
         }

         if (var5 > 0) {
            var10.method_5431();
            return true;
         } else {
            return false;
         }
      }
   }

   private static boolean ensureCampfireInBag(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return false;
      }

      for (int var2 = 0; var2 < var1.method_5439(); var2++) {
         class_1799 var3 = var1.method_5438(var2);
         if (!var3.method_7960() && (var3.method_31574(class_1802.field_17346) || var3.method_31574(class_1802.field_23842))) {
            return true;
         }
      }

      int var8 = countMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539));
      int var9 = countMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665));
      int var4 = countMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600));
      int var5 = countMatching(var1, var0x -> var0x.method_31573(class_3489.field_15537));
      if (var8 >= 3 && var9 >= 1) {
         int var6 = Math.max(0, 3 - var4);
         if (var6 == 0) {
            consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539), 3);
            consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665), 1);
            consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600), 3);
         } else if (var5 >= 2) {
            consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539), 3);
            consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665), 1);
            if (var4 > 0) {
               consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600), var4);
            }

            consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15537), 2);
            int var7 = 4 - var6;
            if (var7 > 0) {
               AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, var7));
            }
         } else {
            if (var8 < 4) {
               return false;
            }

            consumeMatching(var1, var0x -> var0x.method_31573(class_3489.field_15539), 4);
            consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8713) || var0x.method_31574(class_1802.field_8665), 1);
            if (var4 > 0) {
               consumeMatching(var1, var0x -> var0x.method_31574(class_1802.field_8600), var4);
            }

            AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8118, 2));
            int var10 = 4 - var6;
            if (var10 > 0) {
               AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_8600, var10));
            }
         }

         AddonBoryaState.stowOrDrop(var0, new class_1799(class_1802.field_17346, 1));
         return true;
      } else {
         return false;
      }
   }

   private static int countMatching(class_1263 var0, Predicate<class_1799> var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var1.test(var4)) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static boolean consumeMatching(class_1263 var0, Predicate<class_1799> var1, int var2) {
      if (countMatching(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;

      for (int var4 = 0; var4 < var0.method_5439() && var3 > 0; var4++) {
         class_1799 var5 = var0.method_5438(var4);
         if (!var5.method_7960() && var1.test(var5)) {
            int var6 = Math.min(var3, var5.method_7947());
            var5.method_7934(var6);
            var3 -= var6;
            if (var5.method_7960()) {
               var0.method_5447(var4, class_1799.field_8037);
            }
         }
      }

      var0.method_5431();
      return var3 == 0;
   }

   private static class_1799 consumeOneCampfire(class_1263 var0) {
      if (var0 == null) {
         return class_1799.field_8037;
      }

      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         class_1799 var2 = var0.method_5438(var1);
         if (!var2.method_7960() && (var2.method_31574(class_1802.field_17346) || var2.method_31574(class_1802.field_23842))) {
            class_1799 var3 = var2.method_7971(1);
            if (var2.method_7960()) {
               var0.method_5447(var1, class_1799.field_8037);
            }

            var0.method_5431();
            return var3;
         }
      }

      return class_1799.field_8037;
   }

   private static class_2338 findLitCampfireNearby(class_3218 var0, class_2338 var1, int var2) {
      return CoreBugFixHooks.findBlockEntityNearby(var0, var1, var2, 2, 2, var0x -> {
         if (!(var0x instanceof class_3924)) {
            return false;
         }

         class_2680 var1x = var0x.method_11010();
         return !var1x.method_28498(class_3922.field_17352) || Boolean.TRUE.equals(var1x.method_11654(class_3922.field_17352));
      });
   }

   private static class_2338 findSafeCampfireSpot(BoryaEntity var0, class_3218 var1, class_1297 var2) {
      class_2338 var3 = var0.method_24515();

      for (int var4 = 2; var4 <= 4; var4++) {
         for (int var5 = -var4; var5 <= var4; var5++) {
            for (int var6 = -var4; var6 <= var4; var6++) {
               if (Math.abs(var5) + Math.abs(var6) >= 2) {
                  for (int var7 = -1; var7 <= 1; var7++) {
                     class_2338 var8 = var3.method_10069(var5, var7, var6);
                     if ((var2 == null || !var2.method_24515().equals(var8)) && isValidCampfireSpot(var1, var8)) {
                        return var8.method_10062();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isValidCampfireSpot(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      }

      class_2680 var2 = var0.method_8320(var1);
      if (var2.method_45474() && var2.method_26227().method_15769()) {
         class_2680 var3 = var0.method_8320(var1.method_10084());
         if (var3.method_26215() && var3.method_26227().method_15769()) {
            class_2338 var4 = var1.method_10074();
            class_2680 var5 = var0.method_8320(var4);
            return var5.method_26206(var0, var4, class_2350.field_11036) && var5.method_26227().method_15769()
               ? !var5.method_26164(class_3481.field_15503)
                  && !var5.method_26164(class_3481.field_15481)
                  && !var5.method_26164(class_3481.field_16443)
                  && !var5.method_27852(class_2246.field_10375)
               : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static class_243 findCozySpotNearFire(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      for (class_2350 var4 : class_2353.field_11062) {
         for (int var5 = 2; var5 >= 1; var5--) {
            class_2338 var6 = var2.method_10079(var4, var5);

            for (int var7 = -1; var7 <= 1; var7++) {
               class_2338 var8 = var6.method_10069(0, var7, 0);
               if (!var8.equals(var2)
                  && var1.method_8320(var8).method_26220(var1, var8).method_1110()
                  && var1.method_8320(var8.method_10084()).method_26220(var1, var8.method_10084()).method_1110()
                  && var1.method_8320(var8.method_10074()).method_26206(var1, var8.method_10074(), class_2350.field_11036)
                  && var1.method_8316(var8).method_15769()) {
                  return class_243.method_24955(var8);
               }
            }
         }
      }

      return class_243.method_24955(var0.method_24515());
   }

   private static final class CampJob {
      BoryaCampHelper.Phase phase;
      UUID playerUuid;
      class_2338 campfirePos;
      class_243 restSpot;
      boolean loadedMeat;
      boolean restedSpoken;
      long startedTick;
      long untilTick;
   }

   private enum Phase {
      WALK_PLACE,
      COOK_AND_REST;
   }
}
