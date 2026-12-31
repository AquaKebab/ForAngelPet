package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartBrain;
import com.boryaaddon.ai.BoryaXpShareHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1937.class, remap = false)
public abstract class MiningBreakSwingMixin {
   @Inject(method = "method_30093(Lnet/minecraft/class_2338;ZLnet/minecraft/class_1297;I)Z", at = @At("HEAD"))
   private void boryaaddon$swingArmOnBlockBreak(class_2338 var1, boolean var2, class_1297 var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if (var3 instanceof BoryaEntity var6 && this instanceof class_3218 var7) {
         BoryaXpShareHelper.onBoryaMinedBlock(var6, var7, var1, var7.method_8320(var1));
         BoryaSmartBrain.forceVisibleSwing(var6, var7, true);
      }
   }
}
