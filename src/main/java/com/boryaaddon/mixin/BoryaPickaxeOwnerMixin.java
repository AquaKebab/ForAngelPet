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

@Mixin(targets = "net.donila.friend.task.Кирка", priority = 1200, remap = false)
public abstract class BoryaPickaxeOwnerMixin {
   @Inject(
      target = @Desc(value = "ты", args = {ServerLevel.class, BoryaEntity.class, double.class}, ret = Player.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictPickaxeOwner(ServerLevel var0, BoryaEntity var1, double var2, CallbackInfoReturnable<Player> var4) {
      if (var0 != null && var1 != null && !BoryaMultiplayerHelper.isSharedSingleMode(var0.getServer()) && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         var4.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var0, var1, var2));
      }
   }
}
