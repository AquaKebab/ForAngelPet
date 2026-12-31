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

@Mixin(targets = "net.donila.friend.task.NothingToDo", priority = 1200, remap = false)
public abstract class BoryaNothingToDoOwnerMixin {
   @Inject(target = @Desc(value = "player", args = BoryaEntity.class, ret = Player.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$restrictIdleLookOwner(BoryaEntity var1, CallbackInfoReturnable<Player> var2) {
      if (var1 != null
         && var1.level() instanceof ServerLevel var3
         && !BoryaMultiplayerHelper.isSharedSingleMode(var3.getServer())
         && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var3, var1, 64.0));
      }
   }
}
