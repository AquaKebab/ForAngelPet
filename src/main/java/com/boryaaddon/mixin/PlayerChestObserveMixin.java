package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import net.minecraft.class_1263;
import net.minecraft.class_1657;
import net.minecraft.class_1707;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_1707.class, priority = 1100, remap = false)
public abstract class PlayerChestObserveMixin {
   @Inject(method = "method_7595(Lnet/minecraft/class_1657;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$learnFromPlayerChestClose(class_1657 var1, CallbackInfo var2) {
      if (var1 instanceof class_3222 var3 && !var3.method_7325() && var3.method_37908() instanceof class_3218 var4) {
         class_1263 var6 = ((class_1707)this).method_7629();
         if (var6 != null) {
            BoryaSmartChestHelper.onPlayerClosedChest(var4, var3, var6);
         }
      }
   }
}
