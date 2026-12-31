package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Foe;
import net.minecraft.class_1548;
import net.minecraft.class_1560;
import net.minecraft.class_1588;
import net.minecraft.class_1590;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_4836;
import net.minecraft.class_7260;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Foe.class, remap = false)
public abstract class FoeBunkerAndRetreatMixin {
   @Unique
   private static boolean boryaaddon$shouldHoldInBunker(BoryaEntity var0, class_3218 var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!var0.нораСтоя() && !Foe.вНоре(var0)) {
         CoreBugFixHooks.clearBunkerHold(var0.method_5667());
         return false;
      }

      if (var0.проводить() != BoryaEntity.Проводить.НЕТ) {
         CoreBugFixHooks.clearBunkerHold(var0.method_5667());
         return false;
      }

      for (class_3222 var3 : var1.method_18456()) {
         if (var3 != null && var3.method_5805() && !var3.method_7325() && var3.method_5858(var0) <= 36.0) {
            CoreBugFixHooks.clearBunkerHold(var0.method_5667());
            return false;
         }
      }

      boolean var7 = false;
      boolean var8 = var1.method_8530();

      for (class_1588 var5 : var1.method_18467(class_1588.class, var0.method_5829().method_1009(6.0, 2.0, 6.0))) {
         if (var5 != null
            && var5.method_5805()
            && Math.abs(var5.method_23318() - var0.method_23318()) <= 2.0
            && !(var5 instanceof class_7260)
            && (!(var5 instanceof class_1590) && !(var5 instanceof class_4836) || var5.method_5968() == var0)
            && !(var5 instanceof class_1560 var6 && !var6.method_7028() && var6.method_5968() != var0)
            && (!var8 || var5.method_5968() == var0 || var5 instanceof class_1548)) {
            var7 = true;
            break;
         }
      }

      if (!var7) {
         CoreBugFixHooks.clearBunkerHold(var0.method_5667());
         return false;
      } else {
         return CoreBugFixHooks.checkAndTrackBunkerHold(var0.method_5667(), var1.method_8510());
      }
   }

   @Inject(target = @Desc(value = "claims", args = BoryaEntity.class, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$respectPlayerCommandOverMildFear(BoryaEntity var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (var1 != null) {
            if (ElytraFlightHelper.isFlying(var1)) {
               var2.setReturnValue(false);
               return;
            }

            if (var1.нораСтоя() || Foe.вНоре(var1) || !var1.нораОткрыть().isEmpty()) {
               return;
            }

            if (BoryaTaczCompatHelper.hasReadyGunInBagOrHand(var1)) {
               var2.setReturnValue(false);
               return;
            }

            if (var1.method_37908() instanceof class_3218 var4) {
               long var5 = var4.method_8510();
               if (!PortalAndDimensionHelper.hasActivePlayerCommand(var1, var5)) {
                  return;
               }

               if (var1.method_6032() < var1.method_6063() * 0.4F) {
                  return;
               }

               boolean var7 = !var4.method_8390(
                     class_1548.class, var1.method_5829().method_1014(5.0), var0 -> var0.method_5805() && HumanCombatAndCreeper.isCreeperSwelling(var0)
                  )
                  .isEmpty();
               if (!var7 && !HumanCombatAndCreeper.hasHostileNear(var4, var1, 2.8)) {
                  var2.setReturnValue(false);
                  return;
               }

               return;
            }
         }
      } catch (Throwable var8) {
      }
   }

   @Inject(target = @Desc(value = "выходит", args = {BoryaEntity.class, class_3218.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$preventExitBreakLoop(BoryaEntity var1, class_3218 var2, CallbackInfo var3) {
      try {
         if (boryaaddon$shouldHoldInBunker(var1, var2)) {
            var3.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(target = @Desc(value = "выкапывается", args = {BoryaEntity.class, class_3218.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$preventDigOutBreakLoop(BoryaEntity var1, class_3218 var2, CallbackInfo var3) {
      try {
         if (boryaaddon$shouldHoldInBunker(var1, var2)) {
            var3.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(target = @Desc(value = "tick", args = BoryaEntity.class, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$fightingRetreatAgainstCrowd(BoryaEntity var1, CallbackInfo var2) {
      try {
         if (var1 != null && !ElytraFlightHelper.isFlying(var1) && !BoryaCombatHelper.isUnavailable(var1) && var1.method_37908() instanceof class_3218 var4) {
            if (!Foe.вНоре(var1) && !var1.нораСтоя()) {
               HumanCombatAndCreeper.tickFightingRetreat(var1, var4);
               return;
            }

            return;
         }
      } catch (Throwable var5) {
      }
   }
}
