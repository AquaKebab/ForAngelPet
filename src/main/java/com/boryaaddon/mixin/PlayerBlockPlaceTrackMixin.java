package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.CreeperRepairHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockItem.class, remap = false)
public abstract class PlayerBlockPlaceTrackMixin {
   @Inject(method = "placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$trackPlayerPlacedBlock(BlockPlaceContext var1, BlockState var2, CallbackInfoReturnable<Boolean> var3) {
      if (Boolean.TRUE.equals(var3.getReturnValue()) && var1 != null && var1.getPlayer() != null && var1.getLevel() instanceof ServerLevel var4) {
         CreeperRepairHelper.recordPlayerPlacedBlock(var4, var1.getClickedPos(), var2);
         CoreBugFixHooks.recordPlayerBlockPlace(var4, var1.getPlayer(), var1.getClickedPos());
      }
   }
}
