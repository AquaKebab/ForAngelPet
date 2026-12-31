package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.task.Follow", priority = 1250, remap = false)
public abstract class BoryaFollowOwnerMixin {
   @Shadow(remap = false)
   private Player player;

   @Inject(target = @Desc(value = "look", args = BoryaEntity.class), at = @At("TAIL"), remap = false)
   private void boryaaddon$restrictFollowToOwner(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null
         && var1.level() instanceof ServerLevel var3
         && !BoryaMultiplayerHelper.isSharedSingleMode(var3.getServer())
         && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         double var6 = var1.былРядом() ? 64.0 : -1.0;
         this.player = BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var3, var1, var6);
      }
   }
}
