package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Поесть", priority = 1200, remap = false)
public abstract class BoryaEatOwnerMixin {
   @Inject(
      target = @Desc(value = "рядом", args = {BoryaEntity.class, ServerLevel.class}, ret = ServerPlayer.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictHungerAskOwner(BoryaEntity var0, ServerLevel var1, CallbackInfoReturnable<ServerPlayer> var2) {
      if (var2 != null
         && var2.getReturnValue() != null
         && var0 != null
         && var1 != null
         && !BoryaMultiplayerHelper.isSharedSingleMode(var1.getServer())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         ServerPlayer var3 = (ServerPlayer)var2.getReturnValue();
         if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var3)) {
            var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var1, var0, 64.0));
         }
      }
   }
}
