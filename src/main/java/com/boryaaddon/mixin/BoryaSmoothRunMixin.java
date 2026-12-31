package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaHumanBehaviorHelper;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.donila.friend.move.Move;
import net.donila.friend.move.Route;
import net.minecraft.class_2338;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerEntity.class, priority = 1200, remap = false)
public abstract class BoryaSmoothRunMixin {
   @Shadow(remap = false)
   private Route route;
   @Shadow(remap = false)
   private int step;
   @Shadow(remap = false)
   private int stuck;
   @Shadow(remap = false)
   private boolean running;
   @Shadow(remap = false)
   private boolean leaping;
   @Shadow(remap = false)
   private boolean laying;
   @Shadow(remap = false)
   private boolean fleeing;
   @Shadow(remap = false)
   private class_2338 opened;
   @Shadow(remap = false)
   @Final
   private List<class_2338> breaking;

   @Inject(method = "walk()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$advancePassedFlatSteps(CallbackInfo var1) {
      if (this instanceof BoryaEntity var2
         && !this.leaping
         && !this.laying
         && this.opened == null
         && (this.breaking == null || this.breaking.isEmpty())
         && this.route != null
         && !this.route.isEmpty()
         && this.step >= 0
         && this.step < this.route.size()) {
         int var4 = BoryaHumanBehaviorHelper.advancePassedFlatSteps(var2, this.route, this.step);
         if (var4 > this.step) {
            this.step = var4;
            this.stuck = 0;
         }
      }
   }

   @Inject(target = @Desc(value = "reached", args = class_2338.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$flatReachedWithJumpTolerance(class_2338 var1, CallbackInfoReturnable<Boolean> var2) {
      if (this instanceof BoryaEntity var3
         && !this.leaping
         && !this.laying
         && this.opened == null
         && (this.breaking == null || this.breaking.isEmpty())
         && BoryaHumanBehaviorHelper.isFlatReachedWithJumpTolerance(var3, this.route, this.step, var1)) {
         var2.setReturnValue(true);
      }
   }

   @Inject(method = "drive(Lnet/donila/friend/move/Move;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$smoothDriveAndSprintJump(Move var1, CallbackInfo var2) {
      if (this instanceof BoryaEntity var3 && !this.leaping && !this.laying && this.opened == null && (this.breaking == null || this.breaking.isEmpty())) {
         BoryaHumanBehaviorHelper.applySmoothDriveAndSprintJump(var3, this.route, this.step, this.running, var1);
      }
   }
}
