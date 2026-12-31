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
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2709;
import net.minecraft.class_3218;
import net.minecraft.class_4050;
import net.minecraft.class_5454;
import net.minecraft.class_1297.class_5529;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, priority = 1150, remap = false)
public abstract class BoryaPhase8TickMixin {
   @Inject(method = "method_5773()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$prepareVehicleBeforeTick(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.method_5765() && var2.method_37908() instanceof class_3218 var3) {
         BoryaVehicleHelper.prepareTickInVehicle(var2, var3);
      }
   }

   @Redirect(method = "method_5958()V", at = @At(value = "INVOKE", target = "Lnet/donila/friend/entity/BoryaEntity;method_18400()V"), remap = false)
   private void boryaaddon$keepManagedSleepActive(BoryaEntity var1) {
      if (BoryaPortalAndSleepHelper.isSleepingSessionSleeping(var1)) {
         BoryaPortalAndSleepHelper.anchorSleepingBorya(var1);
      } else {
         var1.method_18400();
      }
   }

   @Inject(method = "method_5810()Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$nonPushableWhileSleeping(CallbackInfoReturnable<Boolean> var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.method_6113()
         || BoryaPortalAndSleepHelper.isSleepActive(var2)
         || BoryaPetHelper.isPettingActive(var2)
         || BoryaFriendAnimHelper.isPlayingScene(var2)
         || BoryaCareOfferHelper.isPlayingScene(var2)) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "method_5859(DDD)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockNetherBedrockRoofTeleport(double var1, double var3, double var5, CallbackInfo var7) {
      BoryaEntity var8 = (BoryaEntity)this;
      if (var8.method_37908() instanceof class_3218 var9 && BoryaCaveEscapeHelper.interceptNetherRoofTeleport(var8, var9, var1, var3, var5)) {
         var7.cancel();
      }
   }

   @Inject(method = "method_48105(Lnet/minecraft/class_3218;DDDLjava/util/Set;FF)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockNetherBedrockRoofTeleportEx(
      class_3218 var1, double var2, double var4, double var6, Set<class_2709> var8, float var9, float var10, CallbackInfoReturnable<Boolean> var11
   ) {
      BoryaEntity var12 = (BoryaEntity)this;
      double var13 = var8 != null && var8.contains(class_2709.field_12400) ? var12.method_23317() + var2 : var2;
      double var15 = var8 != null && var8.contains(class_2709.field_12398) ? var12.method_23318() + var4 : var4;
      double var17 = var8 != null && var8.contains(class_2709.field_12403) ? var12.method_23321() + var6 : var6;
      if (var1 != null && BoryaCaveEscapeHelper.interceptNetherRoofTeleport(var12, var1, var13, var15, var17)) {
         var11.setReturnValue(false);
      }
   }

   @Inject(method = "method_5731(Lnet/minecraft/class_5454;)Lnet/minecraft/class_1297;", at = @At("RETURN"), remap = false)
   private void boryaaddon$ensureSafePostPortalArrival(class_5454 var1, CallbackInfoReturnable<class_1297> var2) {
      if (var2 != null && var2.getReturnValue() instanceof BoryaEntity var3 && var3.method_37908() instanceof class_3218 var4) {
         BoryaSmartMineHelper.ensureSafePostPortalArrival(var3, var4);
      }
   }

   @Inject(method = "method_5773()V", at = @At("TAIL"), remap = false)
   private void boryaaddon$tickPetAndCreeperRepair(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (var2.method_37908() instanceof class_3218 var3) {
         try {
            CoreBugFixHooks.registerLiveBorya(var2);
            BoryaCaveEscapeHelper.tickLavaSafety(var2, var3);
            if (var2.погиб() || var2.вОбмороке()) {
               if (var2.method_32312() > 0) {
                  var2.method_32317(0);
               }

               if (var2.погиб() && !var2.method_41328(class_4050.field_18078)) {
                  var2.method_18380(class_4050.field_18078);
               }

               CoreBugFixHooks.cancelAllPhase8Tasks(var2);
               return;
            }

            int var9 = (var2.field_6012 + var2.method_5628()) % 20;
            CoreBugFixHooks.tickPlayerMotionTracking(var2, var3);
            if (var9 == 1) {
               CoreBugFixHooks.tickBrainWatchdog(var2, var3);
            }

            if (var2.field_6012 <= 3 || var9 == 2) {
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

            if (var2.method_5765()) {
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
                  if (var2.method_5968() != null || var9 == 5) {
                     CoreBugFixHooks.tickAntiCrossfireFlank(var2, var3);
                  }

                  CoreBugFixHooks.tickSmartFenceGateGuard(var2, var3);
                  if (var9 % 4 == 2 || var2.field_5976 || var2.method_6101()) {
                     BoryaBaseFixesHelper.tick(var2, var3);
                  }

                  if (var2.method_5771() || var2.method_5809() || var2.method_23318() < 48.0 || var9 == 7) {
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

   @Inject(method = "method_5643(Lnet/minecraft/class_1282;F)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$cancelPetOnHurt(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (var2 > 0.0F && Boolean.TRUE.equals(var3.getReturnValue())) {
         BoryaEntity var4 = (BoryaEntity)this;
         if (!(var4.method_37908() instanceof class_3218 var5)) {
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
            if (var1 != null && var1.method_5529() instanceof class_1309 var9) {
               BoryaCookingHelper.onBoryaHurt(var4, var9);
               BoryaSmartChestHelper.onBoryaHurt(var4, var9);
            }
         } catch (Throwable var8) {
         }
      }
   }

   @Inject(method = "method_5650(Lnet/minecraft/class_1297$class_5529;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$cleanupOnRemove(class_5529 var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      if (var3.method_37908() instanceof class_3218) {
         try {
            CoreBugFixHooks.unregisterLiveBorya(var3);
            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            if (var1 != class_5529.field_27002) {
               ElytraFlightHelper.forceLandIfFlying(var3);
            }
         } catch (Throwable var5) {
         }
      }
   }
}
