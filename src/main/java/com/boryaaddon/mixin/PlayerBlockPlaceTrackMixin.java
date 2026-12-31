package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.CreeperRepairHelper;
import net.minecraft.class_1747;
import net.minecraft.class_1750;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1747.class, remap = false)
public abstract class PlayerBlockPlaceTrackMixin {
   @Inject(method = "method_7708(Lnet/minecraft/class_1750;Lnet/minecraft/class_2680;)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$trackPlayerPlacedBlock(class_1750 var1, class_2680 var2, CallbackInfoReturnable<Boolean> var3) {
      if (Boolean.TRUE.equals(var3.getReturnValue()) && var1 != null && var1.method_8036() != null && var1.method_8045() instanceof class_3218 var4) {
         CreeperRepairHelper.recordPlayerPlacedBlock(var4, var1.method_8037(), var2);
         CoreBugFixHooks.recordPlayerBlockPlace(var4, var1.method_8036(), var1.method_8037());
      }
   }
}
