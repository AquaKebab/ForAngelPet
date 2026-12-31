package com.boryaaddon.mixin;

import com.boryaaddon.ai.ElytraFlightHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WalkerEntity.class, remap = false)
public abstract class WalkerElytraTravelMixin extends Mob {
   protected WalkerElytraTravelMixin(EntityType<? extends Mob> var1, Level var2) {
      super(var1, var2);
   }

   @Inject(method = "travel(Lnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$smoothElytraTravel(Vec3 var1, CallbackInfo var2) {
      if (!this.level().isClientSide() && this instanceof BoryaEntity var3 && ElytraFlightHelper.isFlying(var3)) {
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.calculateEntityAnimation(true);
         this.resetFallDistance();
         var2.cancel();
      }
   }
}
