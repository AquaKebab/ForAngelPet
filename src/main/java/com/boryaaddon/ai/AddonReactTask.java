package com.boryaaddon.ai;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;

public final class AddonReactTask implements Task {
   private String type = null;
   private class_243 target = null;
   private class_243 awayLook = null;
   private int trick = 0;
   private int ticks = 0;
   private int maxTicks = 55;

   public static void queue(BoryaEntity var0, String var1, class_243 var2, int var3) {
      if (var0 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113() && !var0.неДоРазговоров()) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
         var4.pendingReactType = var1;
         var4.pendingReactTarget = var2;
         var4.pendingReactTrick = var3;
         var4.pendingReactExpiresTick = var0.method_37908().method_8510() + 50L;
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
         && !var1.method_6113()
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
         } else if (var1.method_37908().method_8510() > var2.pendingReactExpiresTick) {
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
            if (var1.method_24828()) {
               var1.method_5993().method_6233();
            }

            if (var1.method_19538().method_1025(this.target) < 42.0) {
               class_243 var3 = var1.method_19538().method_1020(this.target);
               double var4 = Math.hypot(var3.field_1352, var3.field_1350);
               if (var4 > 0.01) {
                  var1.sendTo(
                     class_2338.method_49637(
                        var1.method_23317() + var3.field_1352 / var4 * 2.8, var1.method_23318(), var1.method_23321() + var3.field_1350 / var4 * 2.8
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
            class_243 var16 = var1.method_19538().method_1020(this.target);
            double var19 = Math.hypot(var16.field_1352, var16.field_1350);
            double var6 = var19 > 0.01 ? var16.field_1352 / var19 : 1.0;
            double var8 = var19 > 0.01 ? var16.field_1350 / var19 : 0.0;
            this.awayLook = new class_243(var1.method_23317() + var6 * 6.0, var1.method_23320() - 0.1, var1.method_23321() + var8 * 6.0);
            var1.sendTo(class_2338.method_49637(var1.method_23317() + var6 * 2.2, var1.method_23318(), var1.method_23321() + var8 * 2.2));
            var1.eyes().смотреть(this.awayLook, false);
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.5F);
         }
      } else if ("INSPECT_CROUCH".equals(this.type)) {
         this.maxTicks = 68;
         if (this.target != null) {
            var1.eyes().разглядывать(this.target, 75);
            double var17 = var1.method_19538().method_1025(this.target);
            if (var17 > 8.5 && var17 < 144.0) {
               var1.sendTo(class_2338.method_49638(this.target));
            }
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.0F);
         }
      } else if ("ORBIT_WATCH".equals(this.type)) {
         this.maxTicks = 74;
         if (this.target != null) {
            var1.eyes().разглядывать(this.target, 80);
            class_243 var18 = var1.method_19538().method_1020(this.target);
            double var20 = Math.hypot(var18.field_1352, var18.field_1350);
            double var21 = var20 > 0.01 ? var18.field_1352 / var20 : 1.0;
            double var22 = var20 > 0.01 ? var18.field_1350 / var20 : 0.0;
            double var10 = var1.method_59922().method_43056() ? 1.0 : -1.0;
            double var12 = (var21 * 0.65 - var22 * 0.75 * var10) * 3.3;
            double var14 = (var22 * 0.65 + var21 * 0.75 * var10) * 3.3;
            var1.sendTo(class_2338.method_49637(this.target.field_1352 + var12, var1.method_23318(), this.target.field_1350 + var14));
         }

         if (this.trick > 0) {
            var1.eyes().лицоРеплики(this.trick, 4.2F);
         }
      } else if ("CELEBRATE_HOP".equals(this.type)) {
         this.maxTicks = 40;
         var1.stop();
         if (var1.method_24828()) {
            var1.method_5993().method_6233();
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
            var1.method_5988().method_6230(this.awayLook.field_1352, this.awayLook.field_1351, this.awayLook.field_1350, 35.0F, 35.0F);
            var1.eyes().смотреть(this.awayLook, false);
         }

         if (this.ticks == 16) {
            var1.stop();
            var1.присесть(true);
         }
      } else {
         if (this.target != null) {
            if (("INSPECT_CROUCH".equals(this.type) || "ORBIT_WATCH".equals(this.type)) && this.ticks == 40) {
               class_3222 var2 = findNearestPlayer(var1);
               if (var2 != null) {
                  var1.eyes().смотреть(var2);
                  var1.method_5988().method_6226(var2, 35.0F, 35.0F);
               }
            } else if (this.ticks < 40 || this.ticks > 56) {
               var1.method_5988().method_6230(this.target.field_1352, this.target.field_1351, this.target.field_1350, 32.0F, 32.0F);
            }
         }

         if ("SHOCK_BACK".equals(this.type)) {
            if (this.ticks == 14) {
               var1.stop();
               var1.присесть(true);
            }
         } else if ("INSPECT_CROUCH".equals(this.type)) {
            if (this.target != null && var1.method_19538().method_1025(this.target) <= 9.5) {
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
            if (this.ticks == 14 && var1.method_24828()) {
               var1.method_5993().method_6233();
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
            && !var1.method_6113()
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

   private static class_3222 findNearestPlayer(BoryaEntity var0) {
      if (var0.method_37908() instanceof class_3218 var2) {
         class_3222 var3 = null;
         double var4 = 256.0;

         for (class_3222 var7 : var2.method_18456()) {
            if (!var7.method_7325()) {
               double var8 = var7.method_5858(var0);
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
