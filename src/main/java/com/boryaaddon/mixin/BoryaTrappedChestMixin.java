package com.boryaaddon.mixin;

import net.donila.friend.box.Box;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TrappedChestBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Box.class, remap = false)
public abstract class BoryaTrappedChestMixin {
   @Inject(
      target = @Desc(value = "trapped", args = {Level.class, BlockPos.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowSafeTrappedChests(Level var0, BlockPos var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null) {
         if (!(var0.getBlockState(var1).getBlock() instanceof TrappedChestBlock)) {
            var2.setReturnValue(false);
         } else {
            for (Direction var6 : Direction.values()) {
               if (isTrapMechanism(var0.getBlockState(var1.relative(var6)).getBlock())) {
                  var2.setReturnValue(true);
                  return;
               }
            }

            if (isTrapMechanism(var0.getBlockState(var1.below(2)).getBlock())) {
               var2.setReturnValue(true);
            } else {
               var2.setReturnValue(false);
            }
         }
      }
   }

   private static boolean isTrapMechanism(Block var0) {
      return var0 == Blocks.TNT
         || var0 == Blocks.REDSTONE_WIRE
         || var0 == Blocks.REPEATER
         || var0 == Blocks.COMPARATOR
         || var0 == Blocks.DISPENSER
         || var0 == Blocks.DROPPER
         || var0 == Blocks.PISTON
         || var0 == Blocks.STICKY_PISTON;
   }
}
