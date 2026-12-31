package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class AddonReactTask implements Task {
   private String type = null;
   private Vec3 target = null;
   private Vec3 awayLook = null;
   private int trick = 0;
   private int ticks = 0;
   private int maxTicks = 55;

   public static void queue(BoryaEntity var0, String var1, Vec3 var2, int var3) {
      if (var0 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !var0.неДоРазговоров()) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
         var4.pendingReactType = var1;
         var4.pendingReactTarget = var2;
         var4.pendingReactTrick = var3;
         var4.pendingReactExpiresTick = var0.level().getGameTime() + 50L;
      }
   }

   @Override
   public String name() {
      return "addon_react";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      if ("SHOCK_BACK".equals(this.type)) {
         return "в шоке от увиденного";
      } else if ("TURN_AWAY".equals(this.type)) {
         return "отвернулся с отвращением";
      } else if ("INSPECT_CROUCH".equals(this.type)) {
         return "присел и разглядывает";
      } else if ("ORBIT_WATCH".equals(this.type)) {
         return "осторожно наблюдает";
      } else {
         return "CELEBRATE_HOP".equals(this.type) ? "радуется" : "наблюдает";
      }
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (!var1.погиб()
         && !var1.вОбмороке()
         && !var1.isSleeping()
         && !var1.неДоРазговоров()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaFollowHelper.isStayMode(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !BoryaFriendAnimHelper.isActive(var1)
         && !BoryaCookingHelper.isCookingActive(var1)
         && !BoryaSmartChestHelper.isActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
         if (var2.pendingReactType == null) {
            return false;
         } else if (var1.level().getGameTime() > var2.pendingReactExpiresTick) {
            var2.pendingReactType = null;
            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity var1) {
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      this.type = var2.pendingReactType;
      this.target = var2.pendingReactTarget;
      this.trick = var2.pendingReactTrick;
      this.awayLook = null;
      var2.pendingReactType = null;
      this.ticks = 0;
      if ("SHOCK_BACK".equals(this.type)) {
         this.maxTicks = 56;
         if (this.target != null) {
            var1.eyes().вздрогнуть(this.target, 65);
            if (var1.onGround()) {
               var1.getJumpControl().jump();
            }

            if (var1.position().distanceToSqr(this.target) < 42.0) {
               Vec3 var3 = var1.position().subtract(this.target);
               double var4 = Math.hypot(var3.x, var3.z);
               if (var4 > 0.01) {
                  var1.sendTo(
                     BlockPos.containing(
                        var1.getX() + var3.x / var4 * 2.8, var1.getY(), var1.getZ() + var3.z / var4 * 2.8
                     )
                  );
               }
            }
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.5F);
         }
      } else if ("TURN_AWAY".equals(this.type)) {
         this.maxTicks = 60;
         if (this.target != null) {
            Vec3 var16 = var1.position().subtract(this.target);
            double var19 = Math.hypot(var16.x, var16.z);
            double var6 = var19 > 0.01 ? var16.x / var19 : 1.0;
            double var8 = var19 > 0.01 ? var16.z / var19 : 0.0;
            this.awayLook = new Vec3(var1.getX() + var6 * 6.0, var1.getEyeY() - 0.1, var1.getZ() + var8 * 6.0);
            var1.sendTo(BlockPos.containing(var1.getX() + var6 * 2.2, var1.getY(), var1.getZ() + var8 * 2.2));
            var1.eyes().смотреть(this.awayLook, false);
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.5F);
         }
      } else if ("INSPECT_CROUCH".equals(this.type)) {
         this.maxTicks = 68;
         if (this.target != null) {
            var1.eyes().разглядывать(this.target, 75);
            double var17 = var1.position().distanceToSqr(this.target);
            if (var17 > 8.5 && var17 < 144.0) {
               var1.sendTo(BlockPos.containing(this.target));
            }
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.0F);
         }
      } else if ("ORBIT_WATCH".equals(this.type)) {
         this.maxTicks = 74;
         if (this.target != null) {
            var1.eyes().разглядывать(this.target, 80);
            Vec3 var18 = var1.position().subtract(this.target);
            double var20 = Math.hypot(var18.x, var18.z);
            double var21 = var20 > 0.01 ? var18.x / var20 : 1.0;
            double var22 = var20 > 0.01 ? var18.z / var20 : 0.0;
            double var10 = var1.getRandom().nextBoolean() ? 1.0 : -1.0;
            double var12 = (var21 * 0.65 - var22 * 0.75 * var10) * 3.3;
            double var14 = (var22 * 0.65 + var21 * 0.75 * var10) * 3.3;
            var1.sendTo(BlockPos.containing(this.target.x + var12, var1.getY(), this.target.z + var14));
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.2F);
         }
      } else if ("CELEBRATE_HOP".equals(this.type)) {
         this.maxTicks = 40;
         var1.stop();
         if (var1.onGround()) {
            var1.getJumpControl().jump();
         }

         var1.показывать(true);
         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.0F);
         }
      }
   }

   @Override
   public void tick(BoryaEntity var1) {
      this.ticks++;
      if ("TURN_AWAY".equals(this.type)) {
         if (this.awayLook != null) {
            var1.getLookControl().setLookAt(this.awayLook.x, this.awayLook.y, this.awayLook.z, 35.0F, 35.0F);
            var1.eyes().смотреть(this.awayLook, false);
         }

         if (this.ticks == 16) {
            var1.stop();
            var1.присесть(true);
         }
      } else {
         if (this.target != null) {
            if (("INSPECT_CROUCH".equals(this.type) || "ORBIT_WATCH".equals(this.type)) && this.ticks == 40) {
               ServerPlayer var2 = findNearestPlayer(var1);
               if (var2 != null) {
                  var1.eyes().смотреть(var2);
                  var1.getLookControl().setLookAt(var2, 35.0F, 35.0F);
               }
            } else if (this.ticks < 40 || this.ticks > 56) {
               var1.getLookControl().setLookAt(this.target.x, this.target.y, this.target.z, 32.0F, 32.0F);
            }
         }

         if ("SHOCK_BACK".equals(this.type)) {
            if (this.ticks == 14) {
               var1.stop();
               var1.присесть(true);
            }
         } else if ("INSPECT_CROUCH".equals(this.type)) {
            if (this.target != null && var1.position().distanceToSqr(this.target) <= 9.5) {
               var1.stop();
               var1.присесть(true);
            } else if (this.ticks == 22) {
               var1.stop();
               var1.присесть(true);
            }
         } else if ("ORBIT_WATCH".equals(this.type)) {
            if (this.ticks == 22) {
               var1.stop();
               var1.присесть(true);
            }
         } else if ("CELEBRATE_HOP".equals(this.type)) {
            if (this.ticks == 14 && var1.onGround()) {
               var1.getJumpControl().jump();
            }

            if (this.ticks == 28) {
               var1.показывать(false);
            }
         }
      }
   }

   @Override
   public boolean done(BoryaEntity var1) {
      return !var1.погиб()
            && !var1.вОбмороке()
            && !var1.isSleeping()
            && !var1.неДоРазговоров()
            && !ElytraFlightHelper.isFlying(var1)
            && !BoryaPetHelper.isAnyPetSessionActive(var1)
            && !BoryaFriendAnimHelper.isActive(var1)
            && !BoryaCookingHelper.isCookingActive(var1)
            && !BoryaSmartChestHelper.isActive(var1)
            && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
         ? this.ticks >= this.maxTicks
         : true;
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.присесть(false);
      var1.показывать(false);
      this.type = null;
      this.target = null;
      this.awayLook = null;
   }

   private static ServerPlayer findNearestPlayer(BoryaEntity var0) {
      if (var0.level() instanceof ServerLevel var2) {
         ServerPlayer var3 = null;
         double var4 = 256.0;

         for (ServerPlayer var7 : var2.players()) {
            if (!var7.isSpectator()) {
               double var8 = var7.distanceToSqr(var0);
               if (var8 < var4) {
                  var4 = var8;
                  var3 = var7;
               }
            }
         }

         return var3;
      } else {
         return null;
      }
   }
}
