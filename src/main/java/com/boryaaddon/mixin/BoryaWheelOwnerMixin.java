package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 900, remap = false)
public abstract class BoryaWheelOwnerMixin {
   @Inject(target = @Desc(value = "ближний", args = ServerPlayer.class, ret = BoryaEntity.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$resolveOwnedBorya(ServerPlayer var0, CallbackInfoReturnable<BoryaEntity> var1) {
      if (var0 != null) {
         var1.setReturnValue(BoryaMultiplayerHelper.resolveBoryaForWheel(var0));
      }
   }
}
