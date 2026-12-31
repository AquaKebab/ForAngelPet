package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaHotfix;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Fight.class, remap = false)
public abstract class FightCreeperAvoidMixin {
   @Shadow(remap = false)
   private long отскокДо;
   @Shadow(remap = false)
   private long готовВ;
   @Shadow(remap = false)
   private Mob цель;

   @Shadow(remap = false)
   private void отскочить(BoryaEntity var1, Mob var2, long var3) {
   }

   @Inject(
      target = @Desc(value = "ударить", args = {BoryaEntity.class, Mob.class, long.class, boolean.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private void boryaaddon$faceEnemyOnAttack(BoryaEntity var1, Mob var2, long var3, boolean var5, CallbackInfo var6) {
      if (!BoryaHotfix.validTarget(var1, var2)) {
         var6.cancel();
      } else if (var1 != null && var2 != null && var2.isAlive()) {
         BoryaCombatHelper.ensureMeleeWeaponEquipped(var1);
         BoryaCombatHelper.turnSmoothlyToward(var1, var2.getEyePosition(), 14.0F);
         if (!BoryaCombatHelper.isFacingTarget(var1, var2, 38.0F) || !var1.hasLineOfSight(var2)) {
            var6.cancel();
         }
      }
   }

   @Inject(target = @Desc(value = "ударить", args = {BoryaEntity.class, Mob.class, long.class, boolean.class}, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$applyAxeBonusOnAttack(BoryaEntity var1, Mob var2, long var3, boolean var5, CallbackInfo var6) {
      if (var1 != null) {
         this.готовВ = var3 + BoryaCombatHelper.getMeleeCooldownTicks(var1);
      }
   }

   @Inject(target = @Desc(value = "кого", args = BoryaEntity.class, ret = Mob.class), at = @At("RETURN"), cancellable = true)
   private void boryaaddon$dontIgnoreCrowdForCreeper(BoryaEntity var1, CallbackInfoReturnable<Mob> var2) {
      Mob var3 = (Mob)var2.getReturnValue();
      Mob var4 = HumanCombatAndCreeper.pickBetterCrowdTarget(var1, var3);
      if (var4 != var3) {
         this.отскокДо = 0L;
         var2.setReturnValue(var4);
      }
   }

   @Inject(
      target = @Desc(value = "сКрипером", args = {BoryaEntity.class, Creeper.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private void boryaaddon$cautiousCreeper(BoryaEntity var1, Creeper var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      if (var1 != null && var2 != null && !Foe.вНоре(var1) && var1.hasLineOfSight(var2)) {
         boolean var8 = Enemies.шипит(var2);
         if (!var8) {
            boolean var9 = var1.level() instanceof ServerLevel var10 && HumanCombatAndCreeper.hasImmediateNonCreeperThreat(var10, var1, 4.5);
            if (!var9 && !(var3 >= 3.2)) {
               ItemStack var12 = var1.getMainHandItem();
               boolean var13 = !var12.isEmpty() && (var12.getItem() instanceof SwordItem || var12.getItem() instanceof AxeItem);
               if (!var13 && var3 < 3.0) {
                  var1.опуститьЩит();
                  this.отскочить(var1, var2, var5);
                  var7.setReturnValue(true);
               }
            } else {
               this.отскокДо = 0L;
               if (var1.щитПоднят()) {
                  var1.опуститьЩит();
               }

               var7.setReturnValue(false);
            }
         } else if (!(var3 < 3.2) || !var1.щитМожно()) {
            if (var3 < 6.0) {
               var1.опуститьЩит();
               this.отскочить(var1, var2, var5);
               var7.setReturnValue(true);
            }
         }
      }
   }

   @Inject(target = @Desc(value = "tick", args = BoryaEntity.class, ret = void.class), at = @At("HEAD"))
   private void boryaaddon$equipWeaponOnFightTick(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && this.цель != null && this.цель.isAlive()) {
         BoryaCombatHelper.ensureMeleeWeaponEquipped(var1);
      }
   }

   @Inject(target = @Desc(value = "tick", args = BoryaEntity.class, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$combatPatterns(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && var1.level() instanceof ServerLevel var3) {
         if (this.цель != null && this.цель.isAlive()) {
            if (var1.distanceToSqr(this.цель) <= 20.25) {
               BoryaCombatHelper.turnSmoothlyToward(var1, this.цель.getEyePosition(), 14.0F);
            }

            if (!(this.цель instanceof Creeper)) {
               this.отскокДо = 0L;
               BoryaCombatHelper.tickCalmCombatStance(var1, this.цель, var3.getGameTime());
            }
         }
      }
   }
}
