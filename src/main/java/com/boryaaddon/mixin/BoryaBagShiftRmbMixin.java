package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaBag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaBag.class, remap = false)
public final class BoryaBagShiftRmbMixin {
   @Inject(
      method = "lambda$register$0(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;)Lnet/minecraft/world/InteractionResult;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$disableShiftLmbBag(
      Player var0, Level var1, InteractionHand var2, Entity var3, EntityHitResult var4, CallbackInfoReturnable<InteractionResult> var5
   ) {
      var5.setReturnValue(InteractionResult.PASS);
   }
}
