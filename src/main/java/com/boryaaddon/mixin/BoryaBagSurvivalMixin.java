package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoryaBag.class)
public final class BoryaBagSurvivalMixin {
   @Shadow(remap = false)
   private BoryaEntity чей;

   @Inject(target = @Desc(value = "можно", args = Player.class, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$allowSurvivalOpen(Player var0, CallbackInfoReturnable<Boolean> var1) {
      var1.setReturnValue(var0 != null && var0.isShiftKeyDown() && !var0.isSpectator());
   }

   @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$allowSurvivalStayOpen(Player var1, CallbackInfoReturnable<Boolean> var2) {
      var2.setReturnValue(CoreBugFixHooks.canKeepBagOpen(this.чей, var1));
   }
}
