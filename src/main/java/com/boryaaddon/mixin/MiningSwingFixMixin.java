package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_3218.class, priority = 1100, remap = false)
public abstract class MiningSwingFixMixin {
   @Inject(method = "method_8517(ILnet/minecraft/class_2338;I)V", at = @At("HEAD"))
   private void boryaaddon$swingArmOnBlockCrack(int var1, class_2338 var2, int var3, CallbackInfo var4) {
      if (var3 >= 0 && var3 <= 9) {
         class_3218 var5 = (class_3218)this;
         if (var5.method_8469(var1) instanceof BoryaEntity var7) {
            BoryaSmartBrain.forceVisibleSwing(var7, var5, false);
         }
      }
   }
}
