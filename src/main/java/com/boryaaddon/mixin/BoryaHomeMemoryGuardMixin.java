package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBaseFixesHelper;
import java.util.List;
import net.donila.friend.home.HomeGuess;
import net.donila.friend.home.HomeMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HomeMemory.class, priority = 1100, remap = false)
public abstract class BoryaHomeMemoryGuardMixin {
   @Shadow(remap = false)
   private HomeMemory.Дом дом;

   @Inject(
      target = @Desc(value = "предложить", args = {ServerPlayer.class, List.class, long.class}, ret = HomeMemory.Дом.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$protectHomeFromTemporaryCamp(ServerPlayer var1, List<HomeGuess.Оценка> var2, long var3, CallbackInfoReturnable<HomeMemory.Дом> var5) {
      HomeMemory.Дом var6 = (HomeMemory.Дом)var5.getReturnValue();
      if (var6 != null && var1 != null) {
         HomeMemory.Дом var7 = this.дом;
         if (var7 != null) {
            if (BoryaBaseFixesHelper.isManualHome(var7)) {
               var5.setReturnValue(var7);
               return;
            }

            if (Math.hypot(var6.x() - var7.x(), var6.z() - var7.z()) <= 16.0) {
               return;
            }

            if (BoryaBaseFixesHelper.shouldBlockHomeOverwrite(var1, var7, var6)) {
               var5.setReturnValue(var7);
            }
         } else {
            BlockPos var8 = BlockPos.containing(var6.x(), var6.низ(), var6.z());
            if (BoryaBaseFixesHelper.isTemporaryCampLocation(var1.level(), var8)) {
               var5.setReturnValue(null);
            }
         }
      }
   }
}
