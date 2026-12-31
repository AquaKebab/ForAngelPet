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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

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
      return var0 == null || !var0.isAlive() || var0.погиб() || var0.вОбмороке();
   }

   public static boolean isUnavailable(BoryaEntity var0) {
      return isIncapacitated(var0) || var0.isSleeping();
   }

   public static boolean abortAllIfIncapacitated(BoryaEntity var0) {
      if (!isIncapacitated(var0)) {
         return false;
      }

      if (var0 != null && !var0.level().isClientSide()) {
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
         var0.setTarget(null);
         var0.getNavigation().stop();
         var0.setSprinting(false);
         var0.setShiftKeyDown(false);
         if (var0.щитПоднят()) {
            var0.опуститьЩит();
         }

         UUID var1 = var0.getUUID();
         SHIELD_BRACE_UNTIL.remove(var1);
      }

      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      return true;
   }

   public static void turnSmoothlyToward(BoryaEntity var0, Vec3 var1, float var2) {
      CoreBugFixHooks.safeTurnSmoothlyToward(var0, var1, var2);
   }

   public static boolean isFacingTarget(BoryaEntity var0, Entity var1, float var2) {
      if (!isIncapacitated(var0) && var1 != null) {
         double var3 = var1.getX() - var0.getX();
         double var5 = var1.getZ() - var0.getZ();
         if (var3 * var3 + var5 * var5 < 0.09) {
            return true;
         }

         float var7 = (float)(Math.toDegrees(Math.atan2(var5, var3)) - 90.0);
         float var8 = Math.abs(Mth.wrapDegrees(var7 - var0.yHeadRot));
         float var9 = Math.abs(Mth.wrapDegrees(var7 - var0.yBodyRot));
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

   public static boolean isMeleeWeapon(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         Item var1 = var0.getItem();
         return var1 instanceof SwordItem || var1 instanceof AxeItem;
      } else {
         return false;
      }
   }

   private static float scoreMeleeWeapon(ItemStack var0) {
      if (!isMeleeWeapon(var0)) {
         return -1.0F;
      }

      float var1 = 0.0F;
      if (var0.isDamageableItem()) {
         int var2 = var0.getMaxDamage() - var0.getDamageValue();
         if (var2 <= 1) {
            var1 = -100.0F;
         }
      }

      Item var3 = var0.getItem();
      return var3 instanceof SwordItem ? Math.max(4.0F, Снаряжение.урон(var0, null)) + 2.5F + var1 : estimateAxeDamage(var0) + var1;
   }

   public static float estimateAxeDamage(ItemStack var0) {
      if (var0 != null && !var0.isEmpty() && var0.getItem() instanceof AxeItem) {
         float var1 = 7.0F;
         if (var0.getItem() instanceof TieredItem var2) {
            Tier var6 = var2.getTier();
            if (var6 == Tiers.WOOD || var6 == Tiers.GOLD) {
               var1 = 7.0F;
            } else if (var6 == Tiers.STONE || var6 == Tiers.IRON || var6 == Tiers.DIAMOND) {
               var1 = 9.0F;
            } else if (var6 == Tiers.NETHERITE) {
               var1 = 10.0F;
            } else {
               var1 = 7.0F + var6.getAttackDamageBonus();
            }
         }

         try {
            int var5 = Чары.уровень(var0, Enchantments.SHARPNESS);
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

   public static float computeMeleeDamage(BoryaEntity var0, LivingEntity var1) {
      ItemStack var2 = var0.getMainHandItem();
      if (var2.isEmpty()) {
         return 3.0F;
      } else if (var2.getItem() instanceof SwordItem) {
         return Math.max(4.5F, Снаряжение.урон(var2, var1));
      } else {
         return var2.getItem() instanceof AxeItem ? Math.max(6.0F, estimateAxeDamage(var2)) : 3.0F;
      }
   }

   public static int getMeleeCooldownTicks(BoryaEntity var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (!var1.isEmpty() && var1.getItem() instanceof AxeItem) {
         return 26 + RNG.nextInt(7);
      } else {
         return !var1.isEmpty() && var1.getItem() instanceof SwordItem ? 21 + RNG.nextInt(6) : 19 + RNG.nextInt(5);
      }
   }

   public static boolean tryHumanMeleeStrike(BoryaEntity var0, ServerLevel var1, LivingEntity var2, float var3) {
      if (!CoreBugFixHooks.canBoryaFight()) {
         return false;
      }

      if (!isUnavailable(var0) && var1 != null && var2 != null && CombatArbiter.validStrike(var2, var0, var1)) {
         ensureMeleeWeaponEquipped(var0);
         turnSmoothlyToward(var0, var2.getEyePosition(), 15.0F);
         if (isFacingTarget(var0, var2, var3) && var0.hasLineOfSight(var2)) {
            ItemStack var4 = var0.getMainHandItem();
            boolean var5 = isMeleeWeapon(var4);
            float var6 = computeMeleeDamage(var0, var2);
            BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
            boolean var7 = BoryaHotfix.hit(var2, var1.damageSources().mobAttack(var0), var6, var0, null);
            if (var7) {
               if (var5) {
                  var4.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
                  var1.sendParticles(
                     ParticleTypes.CRIT, var2.getX(), var2.getY() + var2.getBbHeight() * 0.55, var2.getZ(), 4, 0.2, 0.2, 0.2, 0.06
                  );
                  var1.playSound(
                     null,
                     var2.blockPosition(),
                     var4.getItem() instanceof SwordItem ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                     SoundSource.PLAYERS,
                     0.8F,
                     1.0F
                  );
               } else {
                  var1.playSound(null, var2.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.65F, 1.05F);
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

   public static void tickCalmCombatStance(BoryaEntity var0, Mob var1, long var2) {
      if (CoreBugFixHooks.canBoryaFight()) {
         if (!isUnavailable(var0) && var1 != null && var1.isAlive()) {
            if (var0.level() instanceof ServerLevel var4) {
               if (!Foe.вНоре(var0) && !(var1 instanceof Creeper)) {
                  UUID var9 = var0.getUUID();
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
                        List var8 = var4.getEntitiesOfClass(
                           Monster.class,
                           var0.getBoundingBox().inflate(3.6, 2.0, 3.6),
                           var1x -> CoreBugFixHooks.isPeacefulNeutralMob(var1x)
                              ? false
                              : var1x.isAlive() && !(var1x instanceof Creeper) && var0.hasLineOfSight(var1x)
                        );
                        if (var8.size() >= 2 && var0.getHealth() < var0.getMaxHealth() * 0.7F && var0.щитМожно()) {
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

   public static void tickFightingRetreat(BoryaEntity var0, ServerLevel var1) {
      if (CoreBugFixHooks.canBoryaFight()) {
         if (!isUnavailable(var0) && var1 != null) {
            if (!Foe.вНоре(var0)) {
               List var2 = var1.getEntitiesOfClass(
                  Monster.class,
                  var0.getBoundingBox().inflate(6.0, 2.5, 6.0),
                  var1x -> CoreBugFixHooks.isPeacefulNeutralMob(var1x)
                     ? false
                     : var1x.isAlive() && !(var1x instanceof Creeper var2x && HumanCombatAndCreeper.isCreeperSwelling(var2x)) && var0.hasLineOfSight(var1x)
               );
               if (!var2.isEmpty()) {
                  ensureMeleeWeaponEquipped(var0);
                  Monster var3 = null;
                  double var4 = 9.0;

                  for (Monster var7 : var2) {
                     double var8 = var0.distanceToSqr(var7);
                     if (var8 < var4) {
                        var4 = var8;
                        var3 = var7;
                     }
                  }

                  if (var3 != null) {
                     turnSmoothlyToward(var0, var3.getEyePosition(), 14.0F);
                     long var10 = var1.getGameTime();
                     long var11 = LAST_RETREAT_STRIKE.getOrDefault(var0.getUUID(), 0L);
                     if (var10 - var11 >= getMeleeCooldownTicks(var0) + 6L) {
                        if (isFacingTarget(var0, var3, 42.0F)) {
                           if (tryHumanMeleeStrike(var0, var1, var3, 42.0F)) {
                              LAST_RETREAT_STRIKE.put(var0.getUUID(), var10);
                              var3.knockback(0.4, var0.getX() - var3.getX(), var0.getZ() - var3.getZ());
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
