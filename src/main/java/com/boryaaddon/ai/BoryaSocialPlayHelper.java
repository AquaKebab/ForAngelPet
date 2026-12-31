package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class BoryaSocialPlayHelper {
   private static final Random RNG = new Random();
   private static final long FETCH_COOLDOWN_TICKS = 240L;
   private static final long STARE_COOLDOWN_TICKS = 3600L;
   private static final Map<UUID, BoryaSocialPlayHelper.FetchJob> FETCH_JOBS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSocialPlayHelper.StareState> STARE_STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_FETCH_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_FETCH_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_STARE_MONSTER_SCAN_TICK = new ConcurrentHashMap<>();

   private BoryaSocialPlayHelper() {
   }

   public static void clearAll() {
      FETCH_JOBS.clear();
      STARE_STATES.clear();
      NEXT_FETCH_TICK.clear();
      NEXT_STARE_TICK.clear();
      NEXT_FETCH_SCAN_TICK.clear();
      NEXT_STARE_SCAN_TICK.clear();
      NEXT_STARE_MONSTER_SCAN_TICK.clear();
   }

   public static boolean isFetchActive(BoryaEntity var0) {
      return var0 != null && FETCH_JOBS.containsKey(var0.method_5667());
   }

   public static boolean isStareActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaSocialPlayHelper.StareState var1 = STARE_STATES.get(var0.method_5667());
      return var1 != null && var1.active;
   }

   public static boolean isActive(BoryaEntity var0) {
      return isFetchActive(var0) || isStareActive(var0);
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.method_5667();
         STARE_STATES.remove(var1);
         BoryaSocialPlayHelper.FetchJob var2 = FETCH_JOBS.remove(var1);
         if (var2 != null) {
            restoreHandsAndStowFetch(var0, var2, true);
         }
      }
   }

   private static void restoreHandsAndStowFetch(BoryaEntity var0, BoryaSocialPlayHelper.FetchJob var1, boolean var2) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
      var3.holdingVisualProp = false;
      class_1799 var4 = var1.carriedItem;
      class_1799 var5 = var0.method_6047();
      if (!var1.savedMainHand.method_7960()) {
         if (!var5.method_7960() && !class_1799.method_31577(var5, var4)) {
            AddonBoryaState.stowOrDrop(var0, var5);
         }

         var0.method_6122(class_1268.field_5808, var1.savedMainHand);
         var1.savedMainHand = class_1799.field_8037;
      } else if (!var5.method_7960() && class_1799.method_31577(var5, var4)) {
         var0.method_6122(class_1268.field_5808, class_1799.field_8037);
      }

      if (var2 && !var4.method_7960()) {
         AddonBoryaState.stowOrDrop(var0, var4);
      }

      var1.carriedItem = class_1799.field_8037;
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 == null || var1 == null || BoryaCombatHelper.isUnavailable(var0) || var0.method_5765() || var0.method_6113()) {
         cancel(var0);
      } else if (!tickFetch(var0, var1)) {
         tickStareContest(var0, var1);
      }
   }

   private static boolean tickFetch(BoryaEntity var0, class_3218 var1) {
      UUID var2 = var0.method_5667();
      long var3 = var1.method_8510();
      BoryaSocialPlayHelper.FetchJob var5 = FETCH_JOBS.get(var2);
      if (var5 != null) {
         if (var3 < var5.untilTick
            && var0.method_5968() == null
            && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))
            && (
               var3 % 10L != 0L
                  || var1.method_8390(class_1588.class, var0.method_5829().method_1014(9.0), var0x -> var0x != null && var0x.method_5805()).isEmpty()
            )) {
            if (var5.phase == BoryaSocialPlayHelper.FetchPhase.CHASE) {
               if (var1.method_14190(var5.itemEntityId) instanceof class_1542 var22 && var22.method_5805() && !var22.method_6983().method_7960()) {
                  double var25 = var0.method_5858(var22);
                  if (!(var25 > 3.6)) {
                     class_1799 var27 = var22.method_6983();
                     class_1799 var30 = var27.method_7971(1);
                     if (var27.method_7960()) {
                        var22.method_31472();
                     } else {
                        var22.method_6979(var27);
                     }

                     var5.carriedItem = var30.method_7972();
                     var5.savedMainHand = var0.method_6047().method_7972();
                     AddonBoryaState.of(var0).holdingVisualProp = true;
                     var0.method_6122(class_1268.field_5808, var30);
                     var0.method_6104(class_1268.field_5808);
                     var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.7F, 1.2F);
                     var5.phase = BoryaSocialPlayHelper.FetchPhase.RETURN;
                     var5.untilTick = var3 + 180L;
                     return true;
                  } else {
                     if ((var3 - var5.startedTick) % 4L == 0L || var0.method_5942().method_6357()) {
                        var0.method_5942().method_6335(var22, 1.28);
                     }

                     BoryaCombatHelper.turnSmoothlyToward(var0, var22.method_19538(), 28.0F);
                     return true;
                  }
               } else {
                  cancel(var0);
                  return false;
               }
            } else if (var1.method_14190(var5.throwerUuid) instanceof class_3222 var21 && var21.method_5805() && var21.method_51469() == var1) {
               double var24 = var0.method_5858(var21);
               if (!(var24 > 6.25)) {
                  FETCH_JOBS.remove(var2);
                  var0.method_5942().method_6340();
                  class_1799 var26 = var5.carriedItem.method_7972();
                  restoreHandsAndStowFetch(var0, var5, false);
                  class_243 var29 = var0.method_33571().method_1031(0.0, -0.15, 0.0);
                  class_243 var31 = var21.method_33571().method_1020(var29);
                  double var13 = Math.max(0.25, Math.hypot(var31.field_1352, var31.field_1350));
                  class_1542 var15 = new class_1542(var1, var29.field_1352, var29.field_1351, var29.field_1350, var26);
                  var15.method_6982(5);
                  var15.method_6981(var0);
                  var15.method_18800(var31.field_1352 / var13 * 0.24, 0.18, var31.field_1350 / var13 * 0.24);
                  var1.method_8649(var15);
                  var0.method_6104(class_1268.field_5808);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.65F, 1.25F);
                  var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.9, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
                  BoryaReactionAnimHelper.playEmote(var0, var1, 15, 45);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.8F);
                  if (var0.meters() != null) {
                     double var16 = var0.meters().value("отношения");
                     var0.meters().set("отношения", Math.min(10.0, var16 + 0.15));
                  }

                  NEXT_FETCH_TICK.put(var2, var3 + 240L);
                  String var32 = var26.method_31574(class_1802.field_8606) ? "Принес косточку! Кидай еще!" : "Апорт выполнен, вот палочка! Я молодец?";
                  AddonSpeech.speakExact(var0, var32, "радость", 9, null, var21.method_33571());
                  return true;
               } else {
                  if (var3 % 4L == 0L || var0.method_5942().method_6357()) {
                     var0.method_5942().method_6335(var21, 1.22);
                  }

                  BoryaCombatHelper.turnSmoothlyToward(var0, var21.method_33571(), 24.0F);
                  return true;
               }
            } else {
               cancel(var0);
               return false;
            }
         } else {
            cancel(var0);
            return false;
         }
      } else if (var3 >= NEXT_FETCH_SCAN_TICK.getOrDefault(var2, 0L) && var3 >= NEXT_FETCH_TICK.getOrDefault(var2, 0L)) {
         NEXT_FETCH_SCAN_TICK.put(var2, var3 + 30L);
         if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaCampHelper.isActive(var0)
            && var0.method_5968() == null
            && (var0.tasks() == null || !(var0.tasks().current() instanceof Fight))) {
            if (var0.tasks() != null && var0.tasks().current() != null && !var0.tasks().заТобой()) {
               return false;
            }

            boolean var6 = false;

            for (class_3222 var8 : var1.method_18456()) {
               if (var8 != null && var8.method_5805() && !var8.method_7325() && var8.method_5858(var0) <= 324.0) {
                  var6 = true;
                  break;
               }
            }

            if (!var6) {
               return false;
            }

            List var20 = var1.method_8390(
               class_1542.class,
               var0.method_5829().method_1014(14.0),
               var0x -> var0x != null
                  && var0x.method_5805()
                  && var0x.method_24828()
                  && var0x.method_6985() >= 8
                  && var0x.method_6985() <= 220
                  && !var0x.method_6983().method_7960()
                  && var0x.method_6983().method_7947() <= 4
                  && (var0x.method_6983().method_31574(class_1802.field_8600) || var0x.method_6983().method_31574(class_1802.field_8606))
            );
            if (var20.isEmpty()) {
               return false;
            }

            if (!var1.method_8390(class_1588.class, var0.method_5829().method_1014(10.0), var0x -> var0x != null && var0x.method_5805()).isEmpty()) {
               return false;
            }

            for (class_1542 var9 : var20) {
               if (var9.method_24921() instanceof class_3222 var10
                  && var10.method_5805()
                  && !var10.method_7325()
                  && var10.method_51469() == var1
                  && !BoryaMultiplayerHelper.isOwnedByOther(var0, var10)
                  && !(var10.method_5858(var9) < 7.8)
                  && !(var10.method_5858(var0) > 324.0)) {
                  STARE_STATES.remove(var2);
                  BoryaAfkAnimHelper.cancel(var0);
                  BoryaFriendAnimHelper.cancel(var0);
                  if (var0.tasks() != null && var0.tasks().current() != null) {
                     var0.tasks().прервать(var0, "fetch");
                  }

                  BoryaSocialPlayHelper.FetchJob var28 = new BoryaSocialPlayHelper.FetchJob();
                  var28.phase = BoryaSocialPlayHelper.FetchPhase.CHASE;
                  var28.itemEntityId = var9.method_5667();
                  var28.throwerUuid = var10.method_5667();
                  var28.startedTick = var3;
                  var28.untilTick = var3 + 200L;
                  FETCH_JOBS.put(var2, var28);
                  NEXT_FETCH_TICK.put(var2, var3 + 240L);
                  String var12 = var9.method_6983().method_31574(class_1802.field_8606) ? "О, косточка! Бегу за ней!" : "Апорт! Бегу за палочкой!";
                  BoryaReactionAnimHelper.playEmote(var0, var1, 8, 35);
                  AddonSpeech.speakExact(var0, var12, "радость", 9, null, var9.method_19538());
                  return true;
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

   private static boolean isOtherExclusiveActive(BoryaEntity var0) {
      return var0.method_5765()
         || var0.погиб()
         || var0.вОбмороке()
         || var0.method_6113()
         || BoryaPetHelper.isAnyPetSessionActive(var0)
         || BoryaCookingHelper.isCookingActive(var0)
         || BoryaSmartChestHelper.isActive(var0)
         || CreeperRepairHelper.isRepairing(var0)
         || BoryaPortalAndSleepHelper.isSleepActive(var0)
         || PortalAndDimensionHelper.isEnteringPortal(var0)
         || BoryaCoopSocialHelper.isCoopActivityActive(var0)
         || BoryaCampHelper.isResting(var0);
   }

   private static void tickStareContest(BoryaEntity var0, class_3218 var1) {
      UUID var2 = var0.method_5667();
      long var3 = var1.method_8510();
      BoryaSocialPlayHelper.StareState var5 = STARE_STATES.get(var2);
      if (!isOtherExclusiveActive(var0)
         && !BoryaCampHelper.isActive(var0)
         && var0.method_5968() == null
         && (var0.tasks() == null || var0.tasks().current() == null)) {
         if (var5 != null && var5.active) {
            if (var0.field_6012 % 10 == 0
               && !var1.method_8390(class_1588.class, var0.method_5829().method_1014(12.0), var0x -> var0x != null && var0x.method_5805()).isEmpty()) {
               STARE_STATES.remove(var2);
               NEXT_STARE_TICK.put(var2, var3 + 3600L);
            } else {
               class_1297 var9 = var1.method_14190(var5.playerUuid);
               if (!(
                  var9 instanceof class_3222 var7
                     && var7.method_5805()
                     && var7.method_51469() == var1
                     && !(var7.method_5858(var0) > 36.0)
                     && (var0.field_6012 % 5 != 0 || isPlayerStaringAtBorya(var7, var0, 0.86))
               )) {
                  STARE_STATES.remove(var2);
                  NEXT_STARE_TICK.put(var2, var3 + 3600L);
                  if (var9 instanceof class_3222 var8 && var8.method_5805() && var8.method_51469() == var1) {
                     BoryaReactionAnimHelper.playEmote(var0, var1, 4, 50);
                     BoryaReactionAnimHelper.playEyeTrickSilent(var0, 9, 2.5F);
                     var1.method_14199(class_2398.field_11211, var0.method_23317(), var0.method_23318() + 1.9, var0.method_23321(), 5, 0.3, 0.2, 0.3, 0.02);
                     AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 1), "радость", 9, null, var8.method_33571());
                  }
               } else {
                  var0.method_5942().method_6340();
                  BoryaCombatHelper.turnSmoothlyToward(var0, var7.method_33571(), 26.0F);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 1.0F);
                  if (var3 >= var5.endTick) {
                     STARE_STATES.remove(var2);
                     NEXT_STARE_TICK.put(var2, var3 + 3600L);
                     BoryaReactionAnimHelper.playEmote(var0, var1, 9, 55);
                     BoryaReactionAnimHelper.playEyeTrickSilent(var0, 6, 2.5F);
                     var1.method_14199(class_2398.field_11201, var0.method_23317(), var0.method_23318() + 1.9, var0.method_23321(), 4, 0.25, 0.2, 0.25, 0.02);
                     AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 2), "удивление", 6, null, var7.method_33571());
                  }
               }
            }
         } else if (var3 >= NEXT_STARE_SCAN_TICK.getOrDefault(var2, 0L) && var3 >= NEXT_STARE_TICK.getOrDefault(var2, 0L)) {
            NEXT_STARE_SCAN_TICK.put(var2, var3 + 5L);
            class_3222 var6 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 4.5);
            if (var6 == null || var6.method_7325() || var6.method_5858(var0) > 20.25) {
               STARE_STATES.remove(var2);
            } else if (!isPlayerStaringAtBorya(var6, var0, 0.96)) {
               if (var5 != null) {
                  var5.chargeTicks = Math.max(0, var5.chargeTicks - 10);
                  if (var5.chargeTicks <= 0) {
                     STARE_STATES.remove(var2);
                  }
               }
            } else {
               if (var3 >= NEXT_STARE_MONSTER_SCAN_TICK.getOrDefault(var2, 0L)) {
                  NEXT_STARE_MONSTER_SCAN_TICK.put(var2, var3 + 15L);
                  if (!var1.method_8390(class_1588.class, var0.method_5829().method_1014(12.0), var0x -> var0x != null && var0x.method_5805()).isEmpty()) {
                     STARE_STATES.remove(var2);
                     return;
                  }
               }

               if (var5 == null || !var6.method_5667().equals(var5.playerUuid)) {
                  var5 = new BoryaSocialPlayHelper.StareState();
                  var5.playerUuid = var6.method_5667();
                  STARE_STATES.put(var2, var5);
               }

               var5.chargeTicks += 5;
               if (var5.chargeTicks >= 100) {
                  BoryaAfkAnimHelper.cancel(var0);
                  var5.active = true;
                  var5.endTick = var3 + 120L + RNG.nextInt(81);
                  NEXT_STARE_TICK.put(var2, var3 + 3600L);
                  var0.stop();
                  var0.method_5942().method_6340();
                  BoryaCombatHelper.turnSmoothlyToward(var0, var6.method_33571(), 32.0F);
                  BoryaReactionAnimHelper.playEyeTrickSilent(var0, 7, 3.0F);
                  AddonSpeech.speakExact(var0, BoryaSpeechGate.stare(var0, 0), "прищур", 7, null, var6.method_33571());
               }
            }
         }
      } else {
         if (var5 != null && var5.active) {
            NEXT_STARE_TICK.put(var2, var3 + 3600L);
         }

         STARE_STATES.remove(var2);
      }
   }

   private static boolean isPlayerStaringAtBorya(class_3222 var0, BoryaEntity var1, double var2) {
      class_243 var4 = var1.method_33571().method_1020(var0.method_33571());
      double var5 = var4.method_1033();
      if (var5 < 0.4) {
         return false;
      }

      class_243 var7 = var0.method_5720().method_1029();
      return var7.method_1026(var4.method_1021(1.0 / var5)) < var2 ? false : var0.method_6057(var1);
   }

   private static final class FetchJob {
      BoryaSocialPlayHelper.FetchPhase phase;
      UUID itemEntityId;
      UUID throwerUuid;
      class_1799 carriedItem = class_1799.field_8037;
      class_1799 savedMainHand = class_1799.field_8037;
      long startedTick;
      long untilTick;
   }

   private enum FetchPhase {
      CHASE,
      RETURN;
   }

   private static final class StareState {
      UUID playerUuid;
      int chargeTicks = 0;
      boolean active = false;
      long endTick = 0L;
   }
}
