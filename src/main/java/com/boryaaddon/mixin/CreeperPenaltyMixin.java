package com.boryaaddon.mixin;

import com.boryaaddon.ai.FriendshipPerks;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public final class CreeperPenaltyMixin {
   @Inject(method = "explodeCreeper", at = @At("HEAD"))
   private void boryaaddon$onCreeperExplode(CallbackInfo ci) {
      FriendshipPerks.onCreeperExploded((Creeper)this);
   }
}
