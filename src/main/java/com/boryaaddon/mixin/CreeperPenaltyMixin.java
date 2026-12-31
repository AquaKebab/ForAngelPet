package com.boryaaddon.mixin;

import com.boryaaddon.ai.FriendshipPerks;
import net.minecraft.class_1548;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_1548.class)
public final class CreeperPenaltyMixin {
   @Inject(method = "explodeCreeper", at = @At("HEAD"))
   private void boryaaddon$onCreeperExplode(CallbackInfo ci) {
      FriendshipPerks.onCreeperExploded((class_1548)this);
   }
}
