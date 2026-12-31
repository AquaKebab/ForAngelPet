package net.donila.friend.mixin;

import net.donila.friend.home.Placed;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class ChunkBlockChange {
   @Inject(method = "setBlockState", at = @At("RETURN"))
   private void mcfriend$сменился(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
      BlockState было = (BlockState)cir.getReturnValue();
      if (было != null && было.getBlock() != state.getBlock() && ((LevelChunk)this).getLevel() instanceof ServerLevel server) {
         Placed.сменился(server, pos, было, state);
      }
   }
}
