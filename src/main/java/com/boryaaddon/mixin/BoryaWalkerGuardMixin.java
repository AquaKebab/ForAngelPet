package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerEntity.class, remap = false)
public abstract class BoryaWalkerGuardMixin {
   @Shadow(remap = false)
   private BlockPos opened;
   @Shadow(remap = false)
   private int turning;

   @Inject(target = @Desc(value = "open", args = {BlockPos.class, Direction.class}, ret = void.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardFenceGateOpen(BlockPos var1, Direction var2, CallbackInfo var3) {
      if (this instanceof BoryaEntity var4 && var4.level() instanceof ServerLevel var5 && CoreBugFixHooks.shouldBlockWalkerGateOpen(var4, var5, var1)) {
         var3.cancel();
      }
   }

   @Inject(method = "closeUp()Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardFenceGateClose(CallbackInfoReturnable<Boolean> var1) {
      if (this.opened != null) {
         if (this instanceof BoryaEntity var2
            && var2.level() instanceof ServerLevel var3
            && CoreBugFixHooks.shouldHandoffWalkerGateClose(var2, var3, this.opened)) {
            this.opened = null;
            this.turning = 0;
            var1.setReturnValue(false);
         }
      }
   }

   @Inject(
      target = @Desc(value = "выкапывать", args = {BlockPos.class, BlockState.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$guardUnrequestedBreak(BlockPos var1, BlockState var2, CallbackInfo var3) {
      if (this instanceof BoryaEntity var4
         && var4.level() instanceof ServerLevel var5
         && CoreBugFixHooks.shouldBlockUnrequestedBreak(var4, var5, var1, var2)) {
         var3.cancel();
      }
   }

   @Inject(method = "createAttributes()Lnet/minecraft/world/entity/ai/attributes/AttributeSupplier$Builder;", at = @At("RETURN"), remap = false)
   private static void boryaaddon$ensureAttackAttributes(CallbackInfoReturnable<Builder> var0) {
      Builder var1 = (Builder)var0.getReturnValue();
      if (var1 != null) {
         var1.add(Attributes.ATTACK_DAMAGE, 2.0);
         var1.add(Attributes.ATTACK_KNOCKBACK, 0.0);
      }
   }
}
