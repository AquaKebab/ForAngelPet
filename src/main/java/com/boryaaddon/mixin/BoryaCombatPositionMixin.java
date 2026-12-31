package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Fight.class, remap = false)
public abstract class BoryaCombatPositionMixin {
   @Unique
   private static final Map<UUID, Long> boryaaddon$bowWindowUntil = new ConcurrentHashMap<>();
   @Unique
   private static final Map<UUID, Long> boryaaddon$shieldStartTick = new ConcurrentHashMap<>();
   @Unique
   private static final Map<UUID, Long> boryaaddon$chargeFallbackTick = new ConcurrentHashMap<>();
   @Unique
   private static Method boryaaddon$mUmeetLuk;
   @Unique
   private static Method boryaaddon$mDostatLuk;
   @Unique
   private static boolean boryaaddon$bowReflectInit;
   @Shadow(remap = false)
   private long готовВ;
   @Shadow(remap = false)
   private long натягиваетС;

   @Unique
   private static boolean boryaaddon$canUseBow(BoryaEntity var0) {
      try {
         if (!boryaaddon$bowReflectInit) {
            boryaaddon$bowReflectInit = true;
            Class<Снаряжение> var1 = Снаряжение.class;
            boryaaddon$mUmeetLuk = var1.getDeclaredMethod("умеетЛук", BoryaEntity.class);
            boryaaddon$mUmeetLuk.setAccessible(true);
            boryaaddon$mDostatLuk = var1.getDeclaredMethod("достатьЛук", BoryaEntity.class);
            boryaaddon$mDostatLuk.setAccessible(true);
         }

         if (boryaaddon$mUmeetLuk != null && Boolean.TRUE.equals(boryaaddon$mUmeetLuk.invoke(null, var0))) {
            return true;
         }
      } catch (Throwable var6) {
      }

      try {
         if (!FightProgress.взят("лук") && !OpenSkills.открыт("fight", "лук")) {
            return false;
         }

         boolean var8 = var0.getMainHandItem().getItem() instanceof BowItem;
         boolean var2 = var0.getOffhandItem().getItem() instanceof ArrowItem;
         Container var3 = var0.bag();
         if (var3 != null) {
            for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
               ItemStack var5 = var3.getItem(var4);
               if (!var5.isEmpty()) {
                  if (!var8 && var5.getItem() instanceof BowItem) {
                     var8 = true;
                  }

                  if (!var2 && var5.getItem() instanceof ArrowItem) {
                     var2 = true;
                  }

                  if (var8 && var2) {
                     return true;
                  }
               }
            }
         }

         return var8 && var2;
      } catch (Throwable var7) {
         return false;
      }
   }

   @Unique
   private static void boryaaddon$equipBow(BoryaEntity var0) {
      try {
         if (var0.getMainHandItem().getItem() instanceof BowItem) {
            return;
         }

         if (boryaaddon$mDostatLuk != null && var0.снаряжение() != null) {
            boryaaddon$mDostatLuk.invoke(var0.снаряжение(), var0);
         }

         if (var0.getMainHandItem().getItem() instanceof BowItem) {
            return;
         }

         Container var1 = var0.bag();
         if (var1 != null) {
            int var2 = -1;

            for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
               ItemStack var4 = var1.getItem(var3);
               if (!var4.isEmpty() && var4.getItem() instanceof BowItem) {
                  var2 = var3;
                  break;
               }
            }

            if (var2 >= 0) {
               ItemStack var6 = var1.getItem(var2).copy();
               ItemStack var7 = var0.getMainHandItem().copy();
               var1.setItem(var2, var7);
               var1.setChanged();
               var0.setItemInHand(InteractionHand.MAIN_HAND, var6);
            }
         }
      } catch (Throwable var5) {
      }
   }

   @Shadow(remap = false)
   private void выстрел(BoryaEntity var1, Mob var2, long var3) {
   }

   @Inject(method = "claims(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$yieldFightClaimsToTaczGun(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(method = "done(Lnet/donila/friend/entity/BoryaEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$yieldFightDoneToTaczGun(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            var2.setReturnValue(true);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "возьмётся", args = {BoryaEntity.class, Mob.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$protectNeutralAndSafeTargets(BoryaEntity var0, Mob var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(var0, var1)
            || CoreBugFixHooks.isUnsafeDimensionCombatTarget(var0, var1)
            || BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var0)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "бьёт", args = {BoryaEntity.class, Mob.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$protectNeutralStrike(BoryaEntity var0, Mob var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(var0, var1) || BoryaTaczCompatHelper.isHoldingReadyGun(var0)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }

   @Inject(
      target = @Desc(value = "сКрипером", args = {BoryaEntity.class, Creeper.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$fleeCreeperInsteadOfShieldCamping(BoryaEntity var1, Creeper var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      try {
         if (!(var1 != null && var2 != null && var2.isAlive() && var1.level() instanceof ServerLevel var8)) {
            return;
         }

         boolean var12 = var2.getSwellDir() > 0 || var2.isIgnited();
         if (!var12) {
            return;
         }

         float var10 = var2.getSwelling(1.0F);
         if (var10 >= 0.85F && var3 < 4.5) {
            return;
         }

         if (var3 < 8.5) {
            HumanCombatAndCreeper.fleeFromCreeperFast(var1, var8, var2, var5);
            var7.setReturnValue(true);
         }
      } catch (Throwable var11) {
      }
   }

   @Inject(
      target = @Desc(value = "луком", args = {BoryaEntity.class, Mob.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$fixBowVsRangedStupor(BoryaEntity var1, Mob var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      try {
         if (var1 == null || var2 == null || !var2.isAlive() || BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
            return;
         }

         if (var2 instanceof Creeper && var3 < 6.0) {
            return;
         }

         boolean var8 = var2 instanceof RangedAttackMob;
         boolean var9 = var3 >= (var8 ? 3.5 : 4.5) && var3 <= 24.0 && var1.hasLineOfSight(var2);
         if (!var9) {
            return;
         }

         if (!boryaaddon$canUseBow(var1)) {
            if (var8 && var3 >= 2.8) {
               UUID var17 = var1.getUUID();
               long var18 = boryaaddon$chargeFallbackTick.getOrDefault(var17, 0L);
               if (var5 >= var18 && var1.getDeltaMovement().horizontalDistanceSqr() < 0.01) {
                  boryaaddon$chargeFallbackTick.put(var17, var5 + 8L);
                  var1.опуститьЩит();
                  var1.stopUsingItem();
                  var1.sendTo(var2.blockPosition());
                  var1.getNavigation().moveTo(var2, 1.32);
               }
            }

            return;
         }

         UUID var10 = var1.getUUID();
         boolean var11 = var1.isUsingItem() && var1.getUseItem().is(Items.SHIELD);
         long var12 = boryaaddon$bowWindowUntil.getOrDefault(var10, 0L);
         if (var8 && var11) {
            long var14 = boryaaddon$shieldStartTick.computeIfAbsent(var10, var2x -> var5);
            if (var5 - var14 >= 14L) {
               boryaaddon$shieldStartTick.remove(var10);
               boryaaddon$bowWindowUntil.put(var10, var5 + 36L);
               var12 = var5 + 36L;
            }
         } else if (!var11) {
            boryaaddon$shieldStartTick.remove(var10);
         }

         if (var5 < var12 || var3 > 16.0 || var8 && !var11) {
            boryaaddon$equipBow(var1);
            if (!(var1.getMainHandItem().getItem() instanceof BowItem)) {
               return;
            }

            var1.опуститьЩит();
            if (var1.getRoute() != null && !var1.getRoute().moves().isEmpty()) {
               var1.stop();
            }

            var1.getLookControl().setLookAt(var2, 35.0F, 35.0F);
            if (!var1.isUsingItem()) {
               if (var5 >= this.готовВ) {
                  var1.startUsingItem(InteractionHand.MAIN_HAND);
                  this.натягиваетС = var5;
               }
            } else if (var1.getUseItem().getItem() instanceof BowItem) {
               if (var5 - this.натягиваетС >= 16L) {
                  this.выстрел(var1, var2, var5);
                  boryaaddon$bowWindowUntil.remove(var10);
               }
            } else {
               var1.stopUsingItem();
            }

            var7.setReturnValue(true);
         }
      } catch (Throwable var16) {
      }
   }

   @Redirect(
      target = @Desc(value = "подойти", args = {BoryaEntity.class, Mob.class, long.class}, ret = void.class),
      at = @At(value = "INVOKE", target = "Lnet/donila/friend/entity/BoryaEntity;sendTo(Lnet/minecraft/core/BlockPos;)Z"),
      remap = false
   )
   private boolean boryaaddon$flankOutsidePlayerSwingCone(BoryaEntity var1, BlockPos var2, BoryaEntity var3, Mob var4, long var5) {
      if (var1 != null && var2 != null) {
         try {
            if (BoryaTaczCompatHelper.isActivelyShootingGun(var1)) {
               return false;
            }

            BlockPos var7 = CoreBugFixHooks.computeSafeCombatFlankPos(var1, var4, var2);
            BlockPos var8 = var7 != null ? var7 : var2;
            return var8 == null
                  || !(
                     var1.level() instanceof ServerLevel var9
                        && (
                           CoreBugFixHooks.isOverEndVoid(var9, var8)
                              || var9.getFluidState(var8).is(FluidTags.LAVA)
                              || var9.getFluidState(var8.below()).is(FluidTags.LAVA)
                        )
                  )
               ? var8 != null && var1.sendTo(var8)
               : false;
         } catch (Throwable var11) {
            return var1.sendTo(var2);
         }
      } else {
         return false;
      }
   }
}
