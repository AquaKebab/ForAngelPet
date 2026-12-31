package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import net.donila.friend.box.Box;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Box.class, priority = 1200, remap = false)
public abstract class BoryaPrivateChestBoxMixin {
   @Inject(method = "trapped(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$respectPrivateChest(Level var0, BlockPos var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 instanceof ServerLevel var3 && var1 != null && BoryaSmartChestHelper.isChestProtected(var3, var1)) {
         var2.setReturnValue(true);
      }
   }
}
