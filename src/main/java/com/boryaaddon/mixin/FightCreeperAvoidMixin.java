package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaHotfix;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Enemies;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Foe;
import net.minecraft.class_1308;
import net.minecraft.class_1548;
import net.minecraft.class_1743;
import net.minecraft.class_1799;
import net.minecraft.class_1829;
import net.minecraft.class_3218;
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
   private class_1308 цель;

   @Shadow(remap = false)
   private void отскочить(BoryaEntity var1, class_1308 var2, long var3) {
   }

   @Inject(
      target = @Desc(value = "ударить", args = {BoryaEntity.class, class_1308.class, long.class, boolean.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private void boryaaddon$faceEnemyOnAttack(BoryaEntity var1, class_1308 var2, long var3, boolean var5, CallbackInfo var6) {
      if (!BoryaHotfix.validTarget(var1, var2)) {
         var6.cancel();
      } else if (var1 != null && var2 != null && var2.method_5805()) {
         BoryaCombatHelper.ensureMeleeWeaponEquipped(var1);
         BoryaCombatHelper.turnSmoothlyToward(var1, var2.method_33571(), 14.0F);
         if (!BoryaCombatHelper.isFacingTarget(var1, var2, 38.0F) || !var1.method_6057(var2)) {
            var6.cancel();
         }
      }
   }

   @Inject(target = @Desc(value = "ударить", args = {BoryaEntity.class, class_1308.class, long.class, boolean.class}, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$applyAxeBonusOnAttack(BoryaEntity var1, class_1308 var2, long var3, boolean var5, CallbackInfo var6) {
      if (var1 != null) {
         this.готовВ = var3 + BoryaCombatHelper.getMeleeCooldownTicks(var1);
      }
   }

   @Inject(target = @Desc(value = "кого", args = BoryaEntity.class, ret = class_1308.class), at = @At("RETURN"), cancellable = true)
   private void boryaaddon$dontIgnoreCrowdForCreeper(BoryaEntity var1, CallbackInfoReturnable<class_1308> var2) {
      class_1308 var3 = (class_1308)var2.getReturnValue();
      class_1308 var4 = HumanCombatAndCreeper.pickBetterCrowdTarget(var1, var3);
      if (var4 != var3) {
         this.отскокДо = 0L;
         var2.setReturnValue(var4);
      }
   }

   @Inject(
      target = @Desc(value = "сКрипером", args = {BoryaEntity.class, class_1548.class, double.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private void boryaaddon$cautiousCreeper(BoryaEntity var1, class_1548 var2, double var3, long var5, CallbackInfoReturnable<Boolean> var7) {
      if (var1 != null && var2 != null && !Foe.вНоре(var1) && var1.method_6057(var2)) {
         boolean var8 = Enemies.шипит(var2);
         if (!var8) {
            boolean var9 = var1.method_37908() instanceof class_3218 var10 && HumanCombatAndCreeper.hasImmediateNonCreeperThreat(var10, var1, 4.5);
            if (!var9 && !(var3 >= 3.2)) {
               class_1799 var12 = var1.method_6047();
               boolean var13 = !var12.method_7960() && (var12.method_7909() instanceof class_1829 || var12.method_7909() instanceof class_1743);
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
      if (var1 != null && this.цель != null && this.цель.method_5805()) {
         BoryaCombatHelper.ensureMeleeWeaponEquipped(var1);
      }
   }

   @Inject(target = @Desc(value = "tick", args = BoryaEntity.class, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$combatPatterns(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && var1.method_37908() instanceof class_3218 var3) {
         if (this.цель != null && this.цель.method_5805()) {
            if (var1.method_5858(this.цель) <= 20.25) {
               BoryaCombatHelper.turnSmoothlyToward(var1, this.цель.method_33571(), 14.0F);
            }

            if (!(this.цель instanceof class_1548)) {
               this.отскокДо = 0L;
               BoryaCombatHelper.tickCalmCombatStance(var1, this.цель, var3.method_8510());
            }
         }
      }
   }
}
