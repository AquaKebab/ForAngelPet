package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.BoryaPortalAndSleepHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Tasks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.boat.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Tasks.class, priority = 1200, remap = false)
public abstract class BoryaVehicleAiPauseMixin {
   @Inject(method = "tick(Lnet/donila/friend/entity/BoryaEntity;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$pauseTasksWhileRiding(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null) {
         BoryaFollowHelper.restoreFollowBeforeTasks(var1);
         Tasks var3 = (Tasks)this;
         if (BoryaFollowHelper.isComeHereHoldActive(var1)) {
            Task var4 = var3.current();
            if (var4 != null) {
               String var5 = var4.getClass().getSimpleName();
               if (!"Fight".equals(var5) && !"Foe".equals(var5) && !"Faint".equals(var5) && !"Fallen".equals(var5)) {
                  try {
                     var3.прервать(var1, "иди сюда");
                  } catch (Throwable var12) {
                  }
               }
            }

            if (var1.getTarget() == null) {
               var2.cancel();
               return;
            }
         }

         if (!BoryaPortalAndSleepHelper.isSleepActive(var1) && !BoryaPortalAndSleepHelper.isWaitingWithoutBed(var1)) {
            if (var1.isSleeping() || BoryaPortalAndSleepHelper.isOwnerSleepingNearby(var1)) {
               Task var14 = var3.current();
               if (var14 != null && !BoryaPortalAndSleepHelper.isTaskAllowedAtBedtime(var14)) {
                  try {
                     var3.прервать(var1, "пора спать");
                  } catch (Throwable var10) {
                  }
               }

               if (var1.isSleeping() && !(var3.current() instanceof Sleep)) {
                  var2.cancel();
                  return;
               }
            }

            if (var1.isPassenger()) {
               Entity var15 = var1.getVehicle();
               if (var15 instanceof AbstractMinecart || var15 instanceof Boat) {
                  if (var3.current() != null) {
                     try {
                        var3.прервать(var1, "в транспорте");
                     } catch (Throwable var9) {
                     }
                  }

                  try {
                     var1.stop();
                  } catch (Throwable var8) {
                  }

                  try {
                     var1.getNavigation().stop();
                  } catch (Throwable var7) {
                  }

                  CoreBugFixHooks.cancelAllPhase8Tasks(var1);
                  var2.cancel();
               }
            }
         } else {
            Task var13 = var3.current();
            if (var13 != null) {
               try {
                  var3.прервать(var1, "пора спать");
               } catch (Throwable var11) {
               }
            }

            var2.cancel();
         }
      }
   }
}
