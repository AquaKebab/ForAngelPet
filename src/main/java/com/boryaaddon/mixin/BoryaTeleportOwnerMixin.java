package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.Locale;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Teleport;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Teleport.class, priority = 1250, remap = false)
public abstract class BoryaTeleportOwnerMixin {
   @Inject(
      target = @Desc(value = "ближний", args = {ServerLevel.class, BoryaEntity.class}, ret = Player.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictTeleportTarget(ServerLevel var0, BoryaEntity var1, CallbackInfoReturnable<Player> var2) {
      if (var0 != null && var1 != null && !BoryaMultiplayerHelper.isSharedSingleMode(var0.getServer()) && BoryaMultiplayerHelper.getOwnerUuid(var1) != null) {
         var2.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var0, var1, -1.0));
      }
   }

   @Inject(
      target = @Desc(value = "перенести", args = {ServerLevel.class, BoryaEntity.class, Player.class, BlockPos.class, String.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$preferWalkingOverShortTeleport(
      ServerLevel var0, BoryaEntity var1, Player var2, BlockPos var3, String var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (var0 != null && var1 != null && var2 != null && var1.level() == var2.level()) {
         if (CoreBugFixHooks.isAutoTeleportDisabled(var1, var2)) {
            var5.setReturnValue(false);
         } else {
            String var6 = var4 != null ? var4.toLowerCase(Locale.ROOT) : "";
            boolean var7 = var6.contains("выбр") || var6.contains("застр") || var6.contains("шахт") || var6.contains("обвал");
            double var8 = var1.distanceToSqr(var2);
            double var10 = Math.abs(var2.getY() - var1.getY());
            if (!var7 && var8 < 1296.0 && var10 < 10.0) {
               try {
                  if (!var1.sendTo(var2.blockPosition())) {
                     var1.getNavigation().moveTo(var2, 1.25);
                  }
               } catch (Throwable var13) {
               }

               var5.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "перенести", args = {ServerLevel.class, BoryaEntity.class, Player.class, BlockPos.class, String.class}, ret = boolean.class),
      at = @At("RETURN"),
      remap = false
   )
   private static void boryaaddon$cleanupBurrowAfterTeleport(
      ServerLevel var0, BoryaEntity var1, Player var2, BlockPos var3, String var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (Boolean.TRUE.equals(var5.getReturnValue()) && var1 != null && var0 != null) {
         CoreBugFixHooks.onBoryaTeleportedCleanup(var1, var0);
      }
   }
}
