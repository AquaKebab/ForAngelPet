package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.item.Чары;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.donila.friend.task.Снаряжение;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1588;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1832;
import net.minecraft.class_1834;
import net.minecraft.class_1893;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;

public final class BoryaCombatHelper {
   private static final Random RNG = new Random();
   private static final Map<UUID, Long> SHIELD_BRACE_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SHIELD_BRACE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_RETREAT_STRIKE = new ConcurrentHashMap<>();

   private BoryaCombatHelper() {
   }

   public static void clearAll() {
      SHIELD_BRACE_UNTIL.clear();
      NEXT_SHIELD_BRACE.clear();
      LAST_RETREAT_STRIKE.clear();
   }

   public static boolean isIncapacitated(BoryaEntity var0) {
      return var0 == null || !var0.method_5805() || var0.погиб() || var0.вОбмороке();
   }

   public static boolean isUnavailable(BoryaEntity var0) {
      return isIncapacitated(var0) || var0.method_6113();
   }

   public static boolean abortAllIfIncapacitated(BoryaEntity var0) {
      if (!isIncapacitated(var0)) {
         return false;
      }

      if (var0 != null && !var0.method_37908().method_8608()) {
         CoopHuntHelper.cancelHunt(var0);
         BoryaPingHelper.cancelPingOrder(var0);
         BoryaSmeltHelper.cancelSmelt(var0);
         BoryaSmeltHelper.cancelFoodDelivery(var0);
         BoryaXpShareHelper.cancelXpDelivery(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         BoryaSmartBrain.cancelPendingBoat(var0);
         AddonBoryaState.stopOrder(var0);
         var0.method_5980(null);
         var0.method_5942().method_6340();
         var0.method_5728(false);
         var0.method_5660(false);
         if (var0.щитПоднят()) {
            var0.опуститьЩит();
         }

         UUID var1 = var0.method_5667();
         SHIELD_BRACE_UNTIL.remove(var1);
      }

      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      return true;
   }

   public static void turnSmoothlyToward(BoryaEntity var0, class_243 var1, float var2) {
      CoreBugFixHooks.safeTurnSmoothlyToward(var0, var1, var2);
   }

   public static boolean isFacingTarget(BoryaEntity var0, class_1297 var1, float var2) {
      if (!isIncapacitated(var0) && var1 != null) {
         double var3 = var1.method_23317() - var0.method_23317();
         double var5 = var1.method_23321() - var0.method_23321();
         if (var3 * var3 + var5 * var5 < 0.09) {
            return true;
         }

         float var7 = (float)(Math.toDegrees(Math.atan2(var5, var3)) - 90.0);
         float var8 = Math.abs(class_3532.method_15393(var7 - var0.field_6241));
         float var9 = Math.abs(class_3532.method_15393(var7 - var0.field_6283));
         return var8 <= var2 && var9 <= Math.max(72.0F, var2 + 28.0F);
      } else {
         return false;
      }
   }

   public static boolean shouldKeepWeaponDrawn(BoryaEntity var0) {
      if (isUnavailable(var0)) {
         return false;
      } else {
         return BoryaPingHelper.isAttackingAny(var0) || CoopHuntHelper.isActivelyHunting(var0)
            ? true
            : var0.tasks() != null && var0.tasks().current() instanceof Fight;
      }
   }

   public static boolean isMeleeWeapon(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_1792 var1 = var0.method_7909();
         return var1 instanceof class_1829 || var1 instanceof class_1743;
      } else {
         return false;
      }
   }

   private static float scoreMeleeWeapon(class_1799 var0) {
      if (!isMeleeWeapon(var0)) {
         return -1.0F;
      }

      float var1 = 0.0F;
      if (var0.method_7963()) {
         int var2 = var0.method_7936() - var0.method_7919();
         if (var2 <= 1) {
            var1 = -100.0F;
         }
      }

      class_1792 var3 = var0.method_7909();
      return var3 instanceof class_1829 ? Math.max(4.0F, Снаряжение.урон(var0, null)) + 2.5F + var1 : estimateAxeDamage(var0) + var1;
   }

   public static float estimateAxeDamage(class_1799 var0) {
      if (var0 != null && !var0.method_7960() && var0.method_7909() instanceof class_1743) {
         float var1 = 7.0F;
         if (var0.method_7909() instanceof class_1831 var2) {
            class_1832 var6 = var2.method_8022();
            if (var6 == class_1834.field_8922 || var6 == class_1834.field_8929) {
               var1 = 7.0F;
            } else if (var6 == class_1834.field_8927 || var6 == class_1834.field_8923 || var6 == class_1834.field_8930) {
               var1 = 9.0F;
            } else if (var6 == class_1834.field_22033) {
               var1 = 10.0F;
            } else {
               var1 = 7.0F + var6.method_8028();
            }
         }

         try {
            int var5 = Чары.уровень(var0, class_1893.field_9118);
            if (var5 > 0) {
               var1 += 0.5F * var5 + 0.5F;
            }
         } catch (Throwable var4) {
         }

         return var1;
      } else {
         return 4.0F;
      }
   }

   public static void ensureMeleeWeaponEquipped(BoryaEntity var0) {
      CoreBugFixHooks.safeEnsureMeleeWeaponEquipped(var0);
   }

   public static float computeMeleeDamage(BoryaEntity var0, class_1309 var1) {
      class_1799 var2 = var0.method_6047();
      if (var2.method_7960()) {
         return 3.0F;
      } else if (var2.method_7909() instanceof class_1829) {
         return Math.max(4.5F, Снаряжение.урон(var2, var1));
      } else {
         return var2.method_7909() instanceof class_1743 ? Math.max(6.0F, estimateAxeDamage(var2)) : 3.0F;
      }
   }

   public static int getMeleeCooldownTicks(BoryaEntity var0) {
      class_1799 var1 = var0.method_6047();
      if (!var1.method_7960() && var1.method_7909() instanceof class_1743) {
         return 26 + RNG.nextInt(7);
      } else {
         return !var1.method_7960() && var1.method_7909() instanceof class_1829 ? 21 + RNG.nextInt(6) : 19 + RNG.nextInt(5);
      }
   }

   public static boolean tryHumanMeleeStrike(BoryaEntity var0, class_3218 var1, class_1309 var2, float var3) {
      if (!CoreBugFixHooks.canBoryaFight()) {
         return false;
      }

      if (!isUnavailable(var0) && var1 != null && var2 != null && CombatArbiter.validStrike(var2, var0, var1)) {
         ensureMeleeWeaponEquipped(var0);
         turnSmoothlyToward(var0, var2.method_33571(), 15.0F);
         if (isFacingTarget(var0, var2, var3) && var0.method_6057(var2)) {
            class_1799 var4 = var0.method_6047();
            boolean var5 = isMeleeWeapon(var4);
            float var6 = computeMeleeDamage(var0, var2);
            BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
            boolean var7 = BoryaHotfix.hit(var2, var1.method_48963().method_48812(var0), var6, var0, null);
            if (var7) {
               if (var5) {
                  var4.method_7970(1, var0, class_1304.field_6173);
                  var1.method_14199(
                     class_2398.field_11205, var2.method_23317(), var2.method_23318() + var2.method_17682() * 0.55, var2.method_23321(), 4, 0.2, 0.2, 0.2, 0.06
                  );
                  var1.method_8396(
                     null,
                     var2.method_24515(),
                     var4.method_7909() instanceof class_1829 ? class_3417.field_14706 : class_3417.field_14999,
                     class_3419.field_15248,
                     0.8F,
                     1.0F
                  );
               } else {
                  var1.method_8396(null, var2.method_24515(), class_3417.field_15016, class_3419.field_15248, 0.65F, 1.05F);
               }
            }

            return var7;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tickCalmCombatStance(BoryaEntity var0, class_1308 var1, long var2) {
      if (CoreBugFixHooks.canBoryaFight()) {
         if (!isUnavailable(var0) && var1 != null && var1.method_5805()) {
            if (var0.method_37908() instanceof class_3218 var4) {
               if (!Foe.вНоре(var0) && !(var1 instanceof class_1548)) {
                  UUID var9 = var0.method_5667();
                  long var6 = SHIELD_BRACE_UNTIL.getOrDefault(var9, 0L);
                  if (var2 < var6) {
                     if (var0.щитМожно()) {
                        var0.поднятьЩит();
                     }
                  } else {
                     if (var6 > 0L) {
                        SHIELD_BRACE_UNTIL.remove(var9);
                        if (var0.щитПоднят()) {
                           var0.опуститьЩит();
                        }
                     }

                     if (var2 >= NEXT_SHIELD_BRACE.getOrDefault(var9, 0L)) {
                        List var8 = var4.method_8390(
                           class_1588.class,
                           var0.method_5829().method_1009(3.6, 2.0, 3.6),
                           var1x -> CoreBugFixHooks.isPeacefulNeutralMob(var1x)
                              ? false
                              : var1x.method_5805() && !(var1x instanceof class_1548) && var0.method_6057(var1x)
                        );
                        if (var8.size() >= 2 && var0.method_6032() < var0.method_6063() * 0.7F && var0.щитМожно()) {
                           SHIELD_BRACE_UNTIL.put(var9, var2 + 16L);
                           NEXT_SHIELD_BRACE.put(var9, var2 + 100L);
                           var0.поднятьЩит();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void tickFightingRetreat(BoryaEntity var0, class_3218 var1) {
      if (CoreBugFixHooks.canBoryaFight()) {
         if (!isUnavailable(var0) && var1 != null) {
            if (!Foe.вНоре(var0)) {
               List var2 = var1.method_8390(
                  class_1588.class,
                  var0.method_5829().method_1009(6.0, 2.5, 6.0),
                  var1x -> CoreBugFixHooks.isPeacefulNeutralMob(var1x)
                     ? false
                     : var1x.method_5805() && !(var1x instanceof class_1548 var2x && HumanCombatAndCreeper.isCreeperSwelling(var2x)) && var0.method_6057(var1x)
               );
               if (!var2.isEmpty()) {
                  ensureMeleeWeaponEquipped(var0);
                  class_1588 var3 = null;
                  double var4 = 9.0;

                  for (class_1588 var7 : var2) {
                     double var8 = var0.method_5858(var7);
                     if (var8 < var4) {
                        var4 = var8;
                        var3 = var7;
                     }
                  }

                  if (var3 != null) {
                     turnSmoothlyToward(var0, var3.method_33571(), 14.0F);
                     long var10 = var1.method_8510();
                     long var11 = LAST_RETREAT_STRIKE.getOrDefault(var0.method_5667(), 0L);
                     if (var10 - var11 >= getMeleeCooldownTicks(var0) + 6L) {
                        if (isFacingTarget(var0, var3, 42.0F)) {
                           if (tryHumanMeleeStrike(var0, var1, var3, 42.0F)) {
                              LAST_RETREAT_STRIKE.put(var0.method_5667(), var10);
                              var3.method_6005(0.4, var0.method_23317() - var3.method_23317(), var0.method_23321() - var3.method_23321());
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
