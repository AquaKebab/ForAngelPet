package com.boryaaddon.mixin;

import com.boryaaddon.ai.CreeperRepairHelper;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Creeper.class, remap = false)
public abstract class CreeperRepairHookMixin {
   @Inject(method = "explodeCreeper()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$snapshotBeforeCreeperBlast(CallbackInfo var1) {
      CreeperRepairHelper.onCreeperAboutToExplode((Creeper)this);
   }
}
