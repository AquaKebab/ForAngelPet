package com.boryaaddon.mixin;

import com.boryaaddon.ai.CreeperRepairHelper;
import net.minecraft.class_1548;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_1548.class, remap = false)
public abstract class CreeperRepairHookMixin {
   @Inject(method = "method_7006()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$snapshotBeforeCreeperBlast(CallbackInfo var1) {
      CreeperRepairHelper.onCreeperAboutToExplode((class_1548)this);
   }
}
