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

@Mixin(targets = "net.donila.friend.task.Foe", priority = 1200, remap = false)
public abstract class BoryaFoeOwnerMixin {
   @Inject(
      target = @Desc(value = "игрок", args = {BoryaEntity.class, double.class}, ret = Player.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictFoeOwner(BoryaEntity var0, double var1, CallbackInfoReturnable<Player> var3) {
      if (var0 != null
         && var0.level() instanceof ServerLevel var4
         && !BoryaMultiplayerHelper.isSharedSingleMode(var4.getServer())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         var3.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var4, var0, var1));
      }
   }

   @Inject(target = @Desc(value = "прячетсяЗа", args = BoryaEntity.class, ret = Player.class), at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$keepMobAggroIfHidingBehindCreative(BoryaEntity var0, CallbackInfoReturnable<Player> var1) {
      Player var2 = (Player)var1.getReturnValue();
      if (var2 != null && !var2.canBeSeenAsEnemy()) {
         var1.setReturnValue(null);
      }
   }
}
