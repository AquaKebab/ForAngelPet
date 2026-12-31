package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1308;
import net.minecraft.class_1542;
import net.minecraft.class_1545;
import net.minecraft.class_1548;
import net.minecraft.class_1560;
import net.minecraft.class_1588;
import net.minecraft.class_1590;
import net.minecraft.class_1604;
import net.minecraft.class_1613;
import net.minecraft.class_1628;
import net.minecraft.class_1632;
import net.minecraft.class_1640;
import net.minecraft.class_1642;
import net.minecraft.class_1686;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3486;
import net.minecraft.class_4174;
import net.minecraft.class_4836;
import net.minecraft.class_7260;
import net.minecraft.class_9334;

public final class BoryaGuardianHelper {
   private static final Random RNG = new Random();
   private static final long RESCUE_COOLDOWN_TICKS = 300L;
   private static final long GUARD_SPEAK_COOLDOWN_TICKS = 1800L;
   private static final Map<UUID, Long> NEXT_RESCUE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_GUARD_SPEAK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Boolean> GUARDING_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_DEFENSE_SWING_TICK = new ConcurrentHashMap<>();
   private static final String[] GUARD_BACK_LINES = new String[]{
      "Смотри сундук спокойно, я прикрою спину!", "Разбирай вещи, я на стреме сзади!", "Я присматриваю за твоей спиной, копайся смело!"
   };
   private static final String[] RESCUE_POTION_LINES = new String[]{
      "Держись! Кидаю лечебное зелье и отвлекаю монстра!", "Мало здоровья! Лови лечение, я прикрою!"
   };
   private static final String[] RESCUE_FOOD_LINES = new String[]{
      "Держись! Кидаю еду подлечиться, монстра беру на себя!", "Опасно! Лови перекус для регенерации, я задержу их!"
   };
   private static final String[] RESCUE_TAUNT_LINES = new String[]{
      "Отойди! Мало ХП, я отвлекаю монстра на себя!", "Прячься и хилься, я принимаю удар на себя!"
   };

   private BoryaGuardianHelper() {
   }

   public static void clearAll() {
      CombatArbiter.clear();
      NEXT_RESCUE_TICK.clear();
      NEXT_GUARD_SPEAK_TICK.clear();
      GUARDING_STATE.clear();
      NEXT_DEFENSE_SWING_TICK.clear();
   }

   private static boolean isRetreatingOrInBunker(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      try {
         return !var0.нораСтоя() && !Foe.вНоре(var0) ? var0.tasks() != null && var0.tasks().current() instanceof Foe : true;
      } catch (Throwable var2) {
         return false;
      }
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         GUARDING_STATE.remove(var0.method_5667());
         NEXT_DEFENSE_SWING_TICK.remove(var0.method_5667());
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      try {
         if (var0 == null || var1 == null || CombatArbiter.beforeGuardian(var0) || var0.method_5765() || var0.method_6113()) {
            return;
         }

         if (var0.field_6012 % 8 == 0
            && CoreBugFixHooks.canBoryaFight()
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            && !BoryaFollowHelper.isStayMode(var0)
            && !ElytraFlightHelper.isFlying(var0)) {
            try {
               class_3222 var2 = findNearestGuardablePlayer(var1, var0, 18.0);
               if (var2 != null && tickActivePlayerDefense(var0, var1, var2, var1.method_8510())) {
               }
            } catch (Throwable var13) {
            }
         }

         if (var0.field_6012 % 20 != 18 && !GUARDING_STATE.containsKey(var0.method_5667())) {
            return;
         }

         if (var0.field_6012 % 10 != 0 && GUARDING_STATE.containsKey(var0.method_5667())) {
            return;
         }

         UUID var15 = var0.method_5667();
         long var3 = var1.method_8510();
         class_3222 var5 = findNearestGuardablePlayer(var1, var0, 22.0);
         if (var5 == null) {
            GUARDING_STATE.remove(var15);
            return;
         }

         AddonBoryaState.Data var6 = AddonBoryaState.of(var0);
         if (!var5.method_7337() && !var5.method_7325() && var5.method_6032() > 0.0F && var5.method_6032() <= 6.0F) {
            List var7 = var1.method_8390(class_1588.class, var5.method_5829().method_1014(16.0), var2x -> isHostileThreat(var5, var0, var2x));
            boolean var8 = var5.field_6235 > 0
               || var5.method_6065() != null && var5.field_6012 - var5.method_6117() >= 0 && var5.field_6012 - var5.method_6117() <= 100;
            if ((!var7.isEmpty() || var8) && var3 >= NEXT_RESCUE_TICK.getOrDefault(var15, 0L)) {
               NEXT_RESCUE_TICK.put(var15, var3 + 300L);
               executeEmergencyRescue(var0, var1, var5, var7, var6, var3);
               return;
            }
         }

         double var16 = var0.method_5858(var5);
         if (var16 > 196.0) {
            GUARDING_STATE.remove(var15);
            return;
         }

         if (!CoreBugFixHooks.isPhase8ExclusiveActive(var0) && tickBehindPlayerAmbush(var0, var1, var5, var6, var3)) {
            return;
         }

         boolean var9 = !CoreBugFixHooks.canBoryaFight()
            || CoreBugFixHooks.isPhase8ExclusiveActive(var0)
            || BoryaSocialPlayHelper.isActive(var0)
            || BoryaCampHelper.isActive(var0)
            || BoryaFollowHelper.isStayMode(var0)
            || AddonBoryaState.hasAnyOrder(var0)
            || BoryaOrderController.hasActivePlayerOrder(var0)
            || var0.method_5968() != null
            || var0.tasks() != null && var0.tasks().current() != null;
         if (var9 || var16 > 100.0 || Math.abs(var0.method_23318() - var5.method_23318()) > 3.0 || isBoryaStrandedOverLava(var1, var0)) {
            GUARDING_STATE.remove(var15);
            return;
         }

         String var10 = var5.field_7512 != null ? var5.field_7512.getClass().getName() : "";
         boolean var11 = var5.field_7512 != null
            && var5.field_7512 != var5.field_7498
            && !var10.contains("BoryaBag")
            && !var10.contains("BagMenu")
            && !var10.startsWith("net.donila.friend.");
         if (!var11) {
            GUARDING_STATE.remove(var15);
            return;
         }

         boolean var12 = isRiskyAreaForPlayer(var1, var5, var0);
         if (!var12) {
            GUARDING_STATE.remove(var15);
            return;
         }

         performContainerGuardBack(var0, var1, var5, var3);
      } catch (Throwable var14) {
      }
   }

   private static class_3222 findNearestGuardablePlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, var2);
      if (var4 != null && var4.method_5805() && !var4.method_7325()) {
         return var4;
      }

      double var5 = var2 * var2;
      class_3222 var7 = null;

      for (class_3222 var9 : var0.method_18456()) {
         if (var9 != null && var9.method_5805() && !var9.method_7325() && !BoryaMultiplayerHelper.isOwnedByOther(var1, var9)) {
            double var10 = var9.method_5858(var1);
            if (var10 < var5) {
               var5 = var10;
               var7 = var9;
            }
         }
      }

      return var7;
   }

   private static void executeEmergencyRescue(BoryaEntity var0, class_3218 var1, class_3222 var2, List<class_1588> var3, AddonBoryaState.Data var4, long var5) {
      if (!isRetreatingOrInBunker(var0)) {
         BoryaSocialPlayHelper.cancel(var0);
         BoryaCampHelper.cancel(var0);
         BoryaAfkAnimHelper.cancel(var0);
         BoryaFriendAnimHelper.cancel(var0);
         class_1588 var7 = null;
         double var8 = Double.MAX_VALUE;

         for (class_1588 var11 : var3) {
            double var12 = var11.method_5858(var2);
            if (var12 < var8) {
               var8 = var12;
               var7 = var11;
            }
         }

         boolean var18 = CombatArbiter.canShieldCharge(var0);
         if (var7 != null && var18) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            CombatArbiter.accept(var0, var7);
            if (var7.method_5968() == null || var7.method_5968() == var2) {
               var7.method_5980(var0);
            }

            var0.method_5942().method_6335(var7, 1.32);
         }

         boolean var19 = false;
         class_1263 var20 = var0.bag();
         if (var20 != null) {
            if (var5 >= var4.nextMedicPotionTick) {
               class_1799 var13 = takeHealingSplashFromBag(var20);
               if (!var13.method_7960()) {
                  var4.nextMedicPotionTick = var5 + 260L;
                  class_1686 var14 = new class_1686(var1, var0);
                  var14.method_16940(var13);
                  class_243 var15 = var2.method_33571().method_1020(var0.method_33571());
                  double var16 = Math.hypot(var15.field_1352, var15.field_1350);
                  var14.method_7485(var15.field_1352, var15.field_1351 + var16 * 0.22, var15.field_1350, 0.78F, 3.5F);
                  var1.method_8649(var14);
                  var0.method_6104(class_1268.field_5808);
                  var1.method_8396(null, var0.method_24515(), class_3417.field_14910, class_3419.field_15254, 0.8F, 1.0F);
                  AddonSpeech.speakExact(var0, RESCUE_POTION_LINES[RNG.nextInt(RESCUE_POTION_LINES.length)], "радость", 10, null, var2.method_33571());
                  var19 = true;
               }
            }

            if (!var19 && var5 >= var4.nextFoodShareTick) {
               class_1799 var21 = takeBestEmergencyFoodFromBag(var20);
               if (!var21.method_7960()) {
                  var4.nextFoodShareTick = var5 + 260L;
                  tossItemTowardPlayer(var1, var0, var2, var21);
                  var0.method_6104(class_1268.field_5808);
                  AddonSpeech.speakExact(var0, RESCUE_FOOD_LINES[RNG.nextInt(RESCUE_FOOD_LINES.length)], "радость", 10, null, var2.method_33571());
                  var19 = true;
               }
            }
         }

         if (!var19 && var7 != null && var18) {
            AddonSpeech.speakExact(var0, RESCUE_TAUNT_LINES[RNG.nextInt(RESCUE_TAUNT_LINES.length)], "злость", 10, null, var7.method_33571());
         }

         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 10, 2.5F);
      }
   }

   private static boolean tickBehindPlayerAmbush(BoryaEntity var0, class_3218 var1, class_3222 var2, AddonBoryaState.Data var3, long var4) {
      if (var3 != null && var4 >= var3.nextAmbushWarnTick && !isRetreatingOrInBunker(var0)) {
         if (var3.warnedAmbushMobs.size() > 64) {
            var3.warnedAmbushMobs.entrySet().removeIf(var2x -> var2x.getValue() == null || var4 - var2x.getValue() > 400L);
         }

         class_243 var6 = var2.method_5720();
         double var7 = Math.hypot(var6.field_1352, var6.field_1350);
         if (var7 < 0.05) {
            return false;
         }

         double var9 = var6.field_1352 / var7;
         double var11 = var6.field_1350 / var7;
         double var13 = var2.method_23317();
         double var15 = var2.method_23318();
         double var17 = var2.method_23321();
         List var19 = var1.method_8390(
            class_1588.class,
            var2.method_5829().method_1009(14.0, 4.5, 14.0),
            var8 -> isHostileThreat(var2, var0, var8)
               && Math.abs(var8.method_23318() - var15) <= 4.0
               && (var8.method_5968() == var2 || var8.method_5649(var13, var15, var17) <= 81.0)
         );
         class_1588 var20 = null;
         double var21 = Double.MAX_VALUE;

         for (class_1588 var24 : var19) {
            double var25 = var24.method_23317() - var13;
            double var27 = var24.method_23321() - var17;
            double var29 = Math.hypot(var25, var27);
            if (!(var29 < 0.5) && !(var29 > 14.0)) {
               double var31 = (var9 * var25 + var11 * var27) / var29;
               if (var31 < 0.25) {
                  double var33 = var24.method_5649(var13, var15, var17);
                  if (var33 < var21) {
                     Long var35 = var3.warnedAmbushMobs.get(var24.method_5667());
                     if ((var35 == null || var4 - var35 >= 400L) && (var0.method_6057(var24) || var2.method_6057(var24))) {
                        var21 = var33;
                        var20 = var24;
                     }
                  }
               }
            }
         }

         if (var20 == null) {
            return false;
         }

         Long var36 = var3.warnedAmbushMobs.get(var20.method_5667());
         if (var36 != null && var4 - var36 < 400L) {
            return false;
         }

         if (var4 < var3.nextAmbushWarnTick) {
            return false;
         }

         var3.warnedAmbushMobs.put(var20.method_5667(), var4);
         var3.nextAmbushWarnTick = var4 + 500L;
         String var37 = nameMobRu(var20);
         boolean var38 = CoreBugFixHooks.canBoryaFight();
         String var26 = var38 ? "Осторожно, сзади " + var37 + "! Прикрываю, разворачивайся!" : "Осторожно, сзади " + var37 + "! Разворачивайся!";
         AddonSpeech.speakExact(var0, var26, "страх", 11, null, var20.method_33571());
         BoryaReactionAnimHelper.playEmote(var0, var1, 8, 40);
         BoryaReactionAnimHelper.playEyeTrickSilent(var0, 11, 2.5F);
         if (var38 && var0.method_5968() == null) {
            BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
            CombatArbiter.accept(var0, var20);
            if (var20.method_5858(var0) <= 100.0 && (var20.method_5968() == null || var20.method_5968() == var2)) {
               var20.method_5980(var0);
            }

            var0.method_5942().method_6335(var20, 1.25);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void performContainerGuardBack(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3) {
      UUID var5 = var0.method_5667();
      class_243 var6 = var2.method_5720();
      class_243 var7 = new class_243(var6.field_1352, 0.0, var6.field_1350);
      double var8 = var7.method_1033();
      if (var8 < 0.05) {
         var7 = new class_243(0.0, 0.0, 1.0);
      } else {
         var7 = var7.method_1021(1.0 / var8);
      }

      class_243 var10 = var2.method_19538().method_1020(var7.method_1021(1.9));
      class_2338 var11 = class_2338.method_49637(var10.field_1352, var2.method_23318(), var10.field_1350);
      class_243 var12 = CoreBugFixHooks.findAdjacentStandablePos(var0, var11);
      if (var12 == null) {
         var12 = var10;
      }

      BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
      equipShieldOffhandIfEmpty(var0);
      double var13 = var0.method_5707(var12);
      if (var13 > 2.25) {
         var0.method_5942().method_6337(var12.field_1352, var12.field_1351, var12.field_1350, 1.15);
      } else {
         var0.method_5942().method_6340();
         class_243 var15 = var2.method_33571().method_1020(var7.method_1021(7.0));
         BoryaCombatHelper.turnSmoothlyToward(var0, var15, 22.0F);
      }

      BoryaReactionAnimHelper.playEyeTrickSilent(var0, 15, 1.6F);
      boolean var18 = Boolean.TRUE.equals(GUARDING_STATE.put(var5, Boolean.TRUE));
      if (!var18 && var3 >= NEXT_GUARD_SPEAK_TICK.getOrDefault(var5, 0L) && !var0.неДоРазговоров()) {
         NEXT_GUARD_SPEAK_TICK.put(var5, var3 + 1800L);
         String var16 = GUARD_BACK_LINES[RNG.nextInt(GUARD_BACK_LINES.length)];
         AddonSpeech.speakExact(var0, var16, "спокойно", 15, null, var2.method_33571());
      }
   }

   private static boolean tickActivePlayerDefense(BoryaEntity var0, class_3218 var1, class_3222 var2, long var3) {
      if (CoreBugFixHooks.canBoryaFight() && !isRetreatingOrInBunker(var0)) {
         if (var0.method_6032() < var0.method_6063() * 0.25F) {
            return false;
         }

         if (var0.tasks() != null && var0.tasks().current() instanceof Fight) {
            return false;
         }

         List var5 = var1.method_8390(
            class_1588.class,
            var2.method_5829().method_1009(14.0, 6.0, 14.0),
            var2x -> isHostileThreat(var2, var0, var2x)
               && !(var2x instanceof class_1548)
               && Math.abs(var2x.method_23318() - var0.method_23318()) <= 4.5
               && (
                  var2x.method_5968() == var2
                     || var2x.method_5968() == var0
                     || var2x instanceof class_1590 var4 && var4.method_29511()
                     || var2x instanceof class_1560 var3x && var3x.method_7028()
               )
         );
         if (var5.isEmpty()) {
            return false;
         }

         class_1588 var6 = null;
         double var7 = Double.MAX_VALUE;

         for (class_1588 var10 : var5) {
            if (!var10.method_5771() && !var1.method_8316(var10.method_24515()).method_15767(class_3486.field_15518)) {
               double var11 = var0.method_5858(var10);
               double var13 = var2.method_5858(var10);
               double var15 = var11 * 0.65 + var13 * 0.35;
               if (var15 < var7 && var11 <= 225.0) {
                  var7 = var15;
                  var6 = var10;
               }
            }
         }

         if (var6 == null) {
            return false;
         }

         BoryaCombatHelper.ensureMeleeWeaponEquipped(var0);
         CombatArbiter.accept(var0, var6);
         BoryaCombatHelper.turnSmoothlyToward(var0, var6.method_33571(), 28.0F);
         double var17 = var0.method_5858(var6);
         if (var17 > 7.29 && !CombatArbiter.chase(var0, var6.method_24515())) {
            var0.method_5942().method_6335(var6, 1.28);
         }

         if (var17 <= 10.5 && var0.method_6057(var6)) {
            long var18 = NEXT_DEFENSE_SWING_TICK.getOrDefault(var0.method_5667(), 0L);
            if (var3 >= var18) {
               if (var0.щитПоднят()) {
                  var0.опуститьЩит();
               }

               if (BoryaCombatHelper.tryHumanMeleeStrike(var0, var1, var6, 38.0F)) {
                  NEXT_DEFENSE_SWING_TICK.put(var0.method_5667(), var3 + Math.max(10L, BoryaCombatHelper.getMeleeCooldownTicks(var0)));
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isHostileThreat(class_3222 var0, BoryaEntity var1, class_1588 var2) {
      return var2 == null || !var2.method_5805() || var2.method_31481() || var2.method_5655() || var2 instanceof class_7260
         ? false
         : !CoreBugFixHooks.isProtectedNonHostileMob(var1, var2) && !CoreBugFixHooks.isUnsafeDimensionCombatTarget(var1, var2);
   }

   private static boolean isRiskyAreaForPlayer(class_3218 var0, class_3222 var1, BoryaEntity var2) {
      if (!var0.method_27983().equals(class_1937.field_25180) && !var0.method_27983().equals(class_1937.field_25181)) {
         class_2338 var3 = var1.method_24515();
         if (var0.method_22339(var3) <= 7) {
            return true;
         } else {
            return !var0.method_27983().equals(class_1937.field_25179)
                  || !var0.method_23886()
                  || !var0.method_8311(var3.method_10084()) && var0.method_22339(var3) > 9
               ? !var0.method_8390(class_1588.class, var1.method_5829().method_1014(18.0), var2x -> isHostileThreat(var1, var2, var2x)).isEmpty()
               : true;
         }
      } else {
         return true;
      }
   }

   private static boolean isBoryaStrandedOverLava(class_3218 var0, BoryaEntity var1) {
      if (!var1.method_5771() && var1.method_24828()) {
         class_2338 var2 = var1.method_24515();
         int var3 = 0;

         for (int var4 = -1; var4 <= 1; var4++) {
            for (int var5 = -1; var5 <= 1; var5++) {
               if ((var4 != 0 || var5 != 0)
                  && (
                     var0.method_8316(var2.method_10069(var4, 0, var5)).method_15767(class_3486.field_15518)
                        || var0.method_8316(var2.method_10069(var4, -1, var5)).method_15767(class_3486.field_15518)
                  )) {
                  var3++;
               }
            }
         }

         return var3 >= 3;
      } else {
         return true;
      }
   }

   private static void equipShieldOffhandIfEmpty(BoryaEntity var0) {
      if (CoreBugFixHooks.canBoryaUseShield() && var0.method_6079().method_7960() && var0.bag() != null) {
         class_1263 var1 = var0.bag();

         for (int var2 = 0; var2 < var1.method_5439(); var2++) {
            class_1799 var3 = var1.method_5438(var2);
            if (!var3.method_7960() && var3.method_31574(class_1802.field_8255)) {
               var1.method_5447(var2, class_1799.field_8037);
               var1.method_5431();
               var0.method_6122(class_1268.field_5810, var3);
               return;
            }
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

   private static class_1799 takeBestEmergencyFoodFromBag(class_1263 var0) {
      int var1 = -1;
      int var2 = -1;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960()) {
            if (var4.method_31574(class_1802.field_8367)) {
               var1 = var3;
               short var8 = 1000;
               break;
            }

            if (var4.method_31574(class_1802.field_8463) && var2 < 500) {
               var1 = var3;
               var2 = 500;
            } else if (BoryaCookingHelper.isReadyToEatFood(var4) && !BoryaCookingHelper.isDangerousRawOrBadFood(var4)) {
               class_4174 var5 = (class_4174)var4.method_57824(class_9334.field_50075);
               int var6 = var5 != null ? var5.comp_2491() : 2;
               int var7 = var6 * 10 + (BoryaCookingHelper.isCookedOutput(var4) ? 20 : 0);
               if (var7 > var2) {
                  var2 = var7;
                  var1 = var3;
               }
            }
         }
      }

      if (var1 < 0) {
         return class_1799.field_8037;
      }

      class_1799 var9 = var0.method_5438(var1);
      int var10 = !var9.method_31574(class_1802.field_8463) && !var9.method_31574(class_1802.field_8367) ? Math.min(2, var9.method_7947()) : 1;
      class_1799 var11 = var9.method_7971(var10);
      if (var9.method_7960()) {
         var0.method_5447(var1, class_1799.field_8037);
      }

      var0.method_5431();
      return var11;
   }

   private static void tossItemTowardPlayer(class_3218 var0, BoryaEntity var1, class_3222 var2, class_1799 var3) {
      class_243 var4 = var1.method_33571().method_1031(0.0, -0.15, 0.0);
      class_243 var5 = var2.method_33571().method_1020(var4);
      double var6 = Math.max(0.25, Math.hypot(var5.field_1352, var5.field_1350));
      class_1542 var8 = new class_1542(var0, var4.field_1352, var4.field_1351, var4.field_1350, var3);
      var8.method_6982(5);
      var8.method_6981(var1);
      double var9 = Math.min(0.45, var6 * 0.08 + 0.16);
      var8.method_18800(var5.field_1352 / var6 * var9, 0.22, var5.field_1350 / var6 * var9);
      var0.method_8649(var8);
      var0.method_14199(class_2398.field_11201, var4.field_1352, var4.field_1351 + 0.3, var4.field_1350, 2, 0.2, 0.2, 0.2, 0.02);
      var0.method_8396(null, var1.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.7F, 1.1F);
   }

   private static String nameMobRu(class_1308 var0) {
      if (var0 == null) {
         return "монстр";
      }

      if (var0 instanceof class_1590) {
         return "зомби-пиглин";
      }

      if (var0 instanceof class_4836) {
         return "пиглин";
      }

      if (var0 instanceof class_1548) {
         return "крипер";
      }

      if (var0 instanceof class_1613) {
         return "скелет";
      }

      if (var0 instanceof class_1642) {
         return "зомби";
      }

      if (var0 instanceof class_1628) {
         return "паук";
      }

      if (var0 instanceof class_1560) {
         return "эндермен";
      }

      if (var0 instanceof class_1640) {
         return "ведьма";
      }

      if (var0 instanceof class_1604) {
         return "разбойник";
      }

      if (var0 instanceof class_1632) {
         return "поборник";
      }

      if (var0 instanceof class_1545) {
         return "ифрит";
      }

      if (var0 instanceof class_7260) {
         return "Хранитель";
      }

      try {
         String var1 = var0.method_5476().getString();
         if (var1 != null && !var1.isBlank() && var1.length() <= 24 && !var1.startsWith("entity.")) {
            return var1;
         }
      } catch (Throwable var2) {
      }

      return "монстр";
   }
}
