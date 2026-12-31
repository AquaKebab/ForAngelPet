package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.HumanCombatAndCreeper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Foe;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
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
   private static boolean boryaaddon$shouldHoldInBunker(BoryaEntity var0, ServerLevel var1) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (!var0.нораСтоя() && !Foe.вНоре(var0)) {
         CoreBugFixHooks.clearBunkerHold(var0.getUUID());
         return false;
      }

      if (var0.проводить() != BoryaEntity.Проводить.НЕТ) {
         CoreBugFixHooks.clearBunkerHold(var0.getUUID());
         return false;
      }

      for (ServerPlayer var3 : var1.players()) {
         if (var3 != null && var3.isAlive() && !var3.isSpectator() && var3.distanceToSqr(var0) <= 36.0) {
            CoreBugFixHooks.clearBunkerHold(var0.getUUID());
            return false;
         }
      }

      boolean var7 = false;
      boolean var8 = var1.isBrightOutside();

      for (Monster var5 : var1.getEntitiesOfClass(Monster.class, var0.getBoundingBox().inflate(6.0, 2.0, 6.0))) {
         if (var5 != null
            && var5.isAlive()
            && Math.abs(var5.getY() - var0.getY()) <= 2.0
            && !(var5 instanceof Warden)
            && (!(var5 instanceof ZombifiedPiglin) && !(var5 instanceof Piglin) || var5.getTarget() == var0)
            && !(var5 instanceof EnderMan var6 && !var6.isCreepy() && var6.getTarget() != var0)
            && (!var8 || var5.getTarget() == var0 || var5 instanceof Creeper)) {
            var7 = true;
            break;
         }
      }

      if (!var7) {
         CoreBugFixHooks.clearBunkerHold(var0.getUUID());
         return false;
      } else {
         return CoreBugFixHooks.checkAndTrackBunkerHold(var0.getUUID(), var1.getGameTime());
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

            if (var1.level() instanceof ServerLevel var4) {
               long var5 = var4.getGameTime();
               if (!PortalAndDimensionHelper.hasActivePlayerCommand(var1, var5)) {
                  return;
               }

               if (var1.getHealth() < var1.getMaxHealth() * 0.4F) {
                  return;
               }

               boolean var7 = !var4.getEntitiesOfClass(
                     Creeper.class, var1.getBoundingBox().inflate(5.0), var0 -> var0.isAlive() && HumanCombatAndCreeper.isCreeperSwelling(var0)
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

   @Inject(target = @Desc(value = "выходит", args = {BoryaEntity.class, ServerLevel.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$preventExitBreakLoop(BoryaEntity var1, ServerLevel var2, CallbackInfo var3) {
      try {
         if (boryaaddon$shouldHoldInBunker(var1, var2)) {
            var3.cancel();
         }
      } catch (Throwable var5) {
      }
   }

   @Inject(target = @Desc(value = "выкапывается", args = {BoryaEntity.class, ServerLevel.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$preventDigOutBreakLoop(BoryaEntity var1, ServerLevel var2, CallbackInfo var3) {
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
         if (var1 != null && !ElytraFlightHelper.isFlying(var1) && !BoryaCombatHelper.isUnavailable(var1) && var1.level() instanceof ServerLevel var4) {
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
