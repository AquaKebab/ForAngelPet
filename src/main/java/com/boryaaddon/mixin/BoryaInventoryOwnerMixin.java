package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Инвентарь", priority = 1200, remap = false)
public abstract class BoryaInventoryOwnerMixin {
   @Inject(target = @Desc(value = "ты", args = BoryaEntity.class, ret = Player.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$restrictInventoryOwner(BoryaEntity var0, CallbackInfoReturnable<Player> var1) {
      if (var0 != null
         && var0.level() instanceof ServerLevel var2
         && !BoryaMultiplayerHelper.isSharedSingleMode(var2.getServer())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         var1.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var2, var0, 10.0));
      }
   }
}
