package com.boryaaddon.mixin;

import com.boryaaddon.ai.ElytraFlightHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1299;
import net.minecraft.class_1308;
import net.minecraft.class_1313;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WalkerEntity.class, remap = false)
public abstract class WalkerElytraTravelMixin extends class_1308 {
   protected WalkerElytraTravelMixin(class_1299<? extends class_1308> var1, class_1937 var2) {
      super(var1, var2);
   }

   @Inject(method = "method_6091(Lnet/minecraft/class_243;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$smoothElytraTravel(class_243 var1, CallbackInfo var2) {
      if (!this.method_37908().field_9236 && this instanceof BoryaEntity var3 && ElytraFlightHelper.isFlying(var3)) {
         this.method_5784(class_1313.field_6308, this.method_18798());
         this.method_29242(true);
         this.method_38785();
         var2.cancel();
      }
   }
}
