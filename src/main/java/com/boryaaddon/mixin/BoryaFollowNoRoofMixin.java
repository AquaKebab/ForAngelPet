package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Follow", priority = 1200, remap = false)
public abstract class BoryaFollowNoRoofMixin {
   @Shadow(remap = false)
   private Player player;

   @Inject(target = @Desc(value = "вровень", args = BoryaEntity.class, ret = Predicate.class), at = @At("RETURN"), cancellable = true, remap = false)
   private void boryaaddon$rejectHouseRoofFollowSpots(BoryaEntity var1, CallbackInfoReturnable<Predicate<BlockPos>> var2) {
      Predicate var3 = (Predicate)var2.getReturnValue();
      Predicate var4 = CoreBugFixHooks.filterFollowSpotNoRoof(var1, this.player, var3);
      if (var4 != var3) {
         var2.setReturnValue(var4);
      }
   }

   @Inject(target = @Desc(value = "столбКТебе", args = BoryaEntity.class, ret = BlockPos.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$blockIndoorsFollowPillar(BoryaEntity var1, CallbackInfoReturnable<BlockPos> var2) {
      if (CoreBugFixHooks.shouldBlockFollowPillar(var1, this.player)) {
         var2.setReturnValue(null);
      }
   }
}
