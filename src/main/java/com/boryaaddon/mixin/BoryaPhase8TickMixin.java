package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaAfkAnimHelper;
import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.BoryaCampHelper;
import com.boryaaddon.ai.BoryaCareOfferHelper;
import com.boryaaddon.ai.BoryaCaveEscapeHelper;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.BoryaCoopSocialHelper;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaFoodForageHelper;
import com.boryaaddon.ai.BoryaFriendAnimHelper;
import com.boryaaddon.ai.BoryaGuardianHelper;
import com.boryaaddon.ai.BoryaHumanBehaviorHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaPetHelper;
import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import com.boryaaddon.ai.BoryaReactionAnimHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.BoryaSmartMineHelper;
import com.boryaaddon.ai.BoryaSocialChatHelper;
import com.boryaaddon.ai.BoryaSocialPlayHelper;
import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.ai.BoryaVehicleHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.CreeperRepairHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import java.util.Set;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, priority = 1150, remap = false)
public abstract class BoryaPhase8TickMixin {
   @Inject(method = "tick()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$prepareVehicleBeforeTick(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.isPassenger() && var2.level() instanceof ServerLevel var3) {
         BoryaVehicleHelper.prepareTickInVehicle(var2, var3);
      }
   }

   @Redirect(method = "customServerAiStep()V", at = @At(value = "INVOKE", target = "Lnet/donila/friend/entity/BoryaEntity;stopSleeping()V"), remap = false)
   private void boryaaddon$keepManagedSleepActive(BoryaEntity var1) {
      if (BoryaPortalAndSleepHelper.isSleepingSessionSleeping(var1)) {
         BoryaPortalAndSleepHelper.anchorSleepingBorya(var1);
      } else {
         var1.stopSleeping();
      }
   }

   @Inject(method = "isPushable()Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$nonPushableWhileSleeping(CallbackInfoReturnable<Boolean> var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.isSleeping()
         || BoryaPortalAndSleepHelper.isSleepActive(var2)
         || BoryaPetHelper.isPettingActive(var2)
         || BoryaFriendAnimHelper.isPlayingScene(var2)
         || BoryaCareOfferHelper.isPlayingScene(var2)) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "teleportTo(DDD)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockNetherBedrockRoofTeleport(double var1, double var3, double var5, CallbackInfo var7) {
      BoryaEntity var8 = (BoryaEntity)this;
      if (var8.level() instanceof ServerLevel var9 && BoryaCaveEscapeHelper.interceptNetherRoofTeleport(var8, var9, var1, var3, var5)) {
         var7.cancel();
      }
   }

   @Inject(method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FF)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockNetherBedrockRoofTeleportEx(
      ServerLevel var1, double var2, double var4, double var6, Set<Relative> var8, float var9, float var10, CallbackInfoReturnable<Boolean> var11
   ) {
      BoryaEntity var12 = (BoryaEntity)this;
      double var13 = var8 != null && var8.contains(Relative.X) ? var12.getX() + var2 : var2;
      double var15 = var8 != null && var8.contains(Relative.Y) ? var12.getY() + var4 : var4;
      double var17 = var8 != null && var8.contains(Relative.Z) ? var12.getZ() + var6 : var6;
      if (var1 != null && BoryaCaveEscapeHelper.interceptNetherRoofTeleport(var12, var1, var13, var15, var17)) {
         var11.setReturnValue(false);
      }
   }

   @Inject(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/world/entity/Entity;", at = @At("RETURN"), remap = false)
   private void boryaaddon$ensureSafePostPortalArrival(TeleportTransition var1, CallbackInfoReturnable<Entity> var2) {
      if (var2 != null && var2.getReturnValue() instanceof BoryaEntity var3 && var3.level() instanceof ServerLevel var4) {
         BoryaSmartMineHelper.ensureSafePostPortalArrival(var3, var4);
      }
   }

   @Inject(method = "tick()V", at = @At("TAIL"), remap = false)
   private void boryaaddon$tickPetAndCreeperRepair(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.level() instanceof ServerLevel var3) {
         try {
            CoreBugFixHooks.registerLiveBorya(var2);
            BoryaCaveEscapeHelper.tickLavaSafety(var2, var3);
            if (var2.погиб() || var2.вОбмороке()) {
               if (var2.getTicksFrozen() > 0) {
                  var2.setTicksFrozen(0);
               }

               if (var2.погиб() && !var2.hasPose(Pose.SLEEPING)) {
                  var2.setPose(Pose.SLEEPING);
               }

               CoreBugFixHooks.cancelAllPhase8Tasks(var2);
               return;
            }

            int var9 = (var2.tickCount + var2.getId()) % 20;
            CoreBugFixHooks.tickPlayerMotionTracking(var2, var3);
            if (var9 == 1) {
               CoreBugFixHooks.tickBrainWatchdog(var2, var3);
            }

            if (var2.tickCount <= 3 || var9 == 2) {
               BoryaMultiplayerHelper.tickBorya(var2, var3);
            }

            if (var9 == 3) {
               BoryaDiaryData.onBoryaPeriodicCheck(var2, var3);
            }

            BoryaFollowHelper.tick(var2, var3);
            BoryaVehicleHelper.tick(var2, var3);
            if (BoryaPortalAndSleepHelper.isSleepActive(var2) || var9 == 4) {
               BoryaPortalAndSleepHelper.tick(var2, var3);
            }

            if (var9 % 4 == 0) {
               BoryaReactionAnimHelper.tick(var2, var3);
            }

            if (var2.isPassenger()) {
               BoryaBaseFixesHelper.cancel(var2);
               BoryaGuardianHelper.cancel(var2);
               BoryaSocialPlayHelper.cancel(var2);
               BoryaCampHelper.cancel(var2);
               BoryaAfkAnimHelper.cancel(var2);
               BoryaFriendAnimHelper.cancel(var2);
               BoryaCareOfferHelper.cancel(var2);
               BoryaPortalAndSleepHelper.cancelSleep(var2);
               BoryaCoopSocialHelper.cancelForBorya(var2);
               if (BoryaPetHelper.isAnyPetSessionActive(var2)) {
                  BoryaPetHelper.cancelForBorya(var2);
               }

               if (CreeperRepairHelper.isRepairing(var2)) {
                  CreeperRepairHelper.cancelRepair(var2);
               }

               if (BoryaCookingHelper.isCookingActive(var2)) {
                  BoryaCookingHelper.cancelCooking(var2);
               }

               if (BoryaSmartChestHelper.isActive(var2)) {
                  BoryaSmartChestHelper.cancel(var2);
               }
            } else {
               try {
                  CoreBugFixHooks.tickCliffEdgeSafety(var2, var3);
                  if (var2.getTarget() != null || var9 == 5) {
                     CoreBugFixHooks.tickAntiCrossfireFlank(var2, var3);
                  }

                  CoreBugFixHooks.tickSmartFenceGateGuard(var2, var3);
                  if (var9 % 4 == 2 || var2.horizontalCollision || var2.onClimbable()) {
                     BoryaBaseFixesHelper.tick(var2, var3);
                  }

                  if (var2.isInLava() || var2.isOnFire() || var2.getY() < 48.0 || var9 == 7) {
                     BoryaCaveEscapeHelper.tick(var2, var3);
                  }

                  if (BoryaSmartMineHelper.isAutoAssistActive(var2) || var9 == 9) {
                     BoryaSmartMineHelper.tick(var2, var3);
                  }

                  if (BoryaPetHelper.isAnyPetSessionActive(var2)) {
                     BoryaPetHelper.tick(var2, var3);
                  }

                  if (BoryaCareOfferHelper.isActive(var2) || var9 == 11) {
                     BoryaCareOfferHelper.tick(var2, var3);
                  }

                  if (CreeperRepairHelper.isRepairing(var2) || var9 == 13) {
                     CreeperRepairHelper.tick(var2, var3);
                  }

                  if (BoryaCookingHelper.isCookingActive(var2) || var9 % 10 == 6) {
                     BoryaCookingHelper.tick(var2, var3);
                  }

                  if (BoryaSmartChestHelper.isActive(var2) || var9 == 15) {
                     BoryaSmartChestHelper.tick(var2, var3);
                  }

                  if (BoryaFriendAnimHelper.isActive(var2)) {
                     BoryaFriendAnimHelper.tick(var2, var3);
                  }

                  if (BoryaAfkAnimHelper.isPlayingAfkAnim(var2) || var9 % 5 == 0) {
                     BoryaAfkAnimHelper.tick(var2, var3);
                  }

                  BoryaHumanBehaviorHelper.tick(var2, var3);
                  BoryaGuardianHelper.tick(var2, var3);
                  if (BoryaSocialPlayHelper.isActive(var2) || var9 % 5 == 3) {
                     BoryaSocialPlayHelper.tick(var2, var3);
                  }

                  if (BoryaCampHelper.isActive(var2) || var9 == 17) {
                     BoryaCampHelper.tick(var2, var3);
                  }

                  if (BoryaFoodForageHelper.isActive(var2)) {
                     BoryaFoodForageHelper.tick(var2, var3);
                  }
               } catch (Throwable var7) {
               }
            }

            if (BoryaTaczCompatHelper.isTaczLoaded()) {
               try {
                  BoryaTaczCompatHelper.tickTaczCombat(var2, var3);
               } catch (Throwable var6) {
               }
            }
         } catch (Throwable var8) {
         }
      }
   }

   @Inject(method = "hurtClient(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$cancelPetOnHurt(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (var2 > 0.0F && Boolean.TRUE.equals(var3.getReturnValue())) {
         BoryaEntity var4 = (BoryaEntity)this;
         if (!(var4.level() instanceof ServerLevel var5)) {
            return;
         }

         try {
            BoryaPetHelper.cancelForBorya(var4);
            BoryaCareOfferHelper.cancel(var4);
            BoryaPortalAndSleepHelper.cancelSleep(var4);
            BoryaAfkAnimHelper.cancel(var4);
            BoryaFriendAnimHelper.cancel(var4);
            BoryaSocialChatHelper.cancelForBorya(var4);
            BoryaCoopSocialHelper.cancelPlayAndGiftForBorya(var4);
            BoryaBaseFixesHelper.cancel(var4);
            BoryaSocialPlayHelper.cancel(var4);
            BoryaCampHelper.cancel(var4);
            BoryaReactionAnimHelper.onHurt(var4, var5, var1, var2);
            BoryaHumanBehaviorHelper.onHurt(var4, var5, var1, var2);
            if (var1 != null && var1.getEntity() instanceof LivingEntity var9) {
               BoryaCookingHelper.onBoryaHurt(var4, var9);
               BoryaSmartChestHelper.onBoryaHurt(var4, var9);
            }
         } catch (Throwable var8) {
         }
      }
   }

   @Inject(method = "remove(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$cleanupOnRemove(RemovalReason var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      if (var3.level() instanceof ServerLevel) {
         try {
            CoreBugFixHooks.unregisterLiveBorya(var3);
            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            if (var1 != RemovalReason.CHANGED_DIMENSION) {
               ElytraFlightHelper.forceLandIfFlying(var3);
            }
         } catch (Throwable var5) {
         }
      }
   }
}
