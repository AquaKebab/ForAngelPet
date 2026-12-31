package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaBag;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, remap = false)
public abstract class BoryaEntityShiftRmbBagMixin {
   @Inject(
      method = "mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$openBagOnShiftRmb(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      if (var1 != null && var2 == InteractionHand.MAIN_HAND) {
         if (var1.isShiftKeyDown() && !var1.isSpectator()) {
            BoryaEntity var4 = (BoryaEntity)this;
            if (!var4.level().isClientSide() && BoryaMultiplayerHelper.canOpenBagForPlayer(var1, var4)) {
               BoryaBag.открыть(var1, var4);
            }

            var3.setReturnValue(InteractionResult.SUCCESS);
         }
      }
   }
}
