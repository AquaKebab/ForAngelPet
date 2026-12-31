package com.boryaaddon.mixin;

import net.donila.friend.move.Terrain;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Terrain.class, priority = 1100, remap = false)
public abstract class BoryaTrapdoorTerrainMixin {
   private static boolean boryaaddon$isPassableWoodenTrapdoor(BlockGetter var0, BlockPos var1, BlockState var2) {
      if (var0 != null && var1 != null && var2 != null && var2.getBlock() instanceof TrapDoorBlock && var2.is(BlockTags.WOODEN_TRAPDOORS)) {
         if (var2.getFluidState().is(FluidTags.LAVA)) {
            return false;
         } else {
            return var2.hasProperty(TrapDoorBlock.OPEN) && var2.getValue(TrapDoorBlock.OPEN)
               ? true
               : var2.hasProperty(TrapDoorBlock.HALF)
                  && var2.getValue(TrapDoorBlock.HALF) == Half.TOP
                  && var0.getBlockState(var1.below()).is(BlockTags.CLIMBABLE);
         }
      } else {
         return false;
      }
   }

   @Inject(
      target = @Desc(value = "passable", args = {BlockGetter.class, BlockPos.class, BlockState.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowWoodenTrapdoorPassable(BlockGetter var0, BlockPos var1, BlockState var2, CallbackInfoReturnable<Boolean> var3) {
      if (boryaaddon$isPassableWoodenTrapdoor(var0, var1, var2)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(
      target = @Desc(value = "enters", args = {BlockGetter.class, BlockPos.class, double.class, BlockState.class}, ret = boolean.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowWoodenTrapdoorHeadroom(
      BlockGetter var0, BlockPos var1, double var2, BlockState var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (!Boolean.TRUE.equals(var5.getReturnValue()) && var0 != null && var1 != null && var4 != null) {
         MutableBlockPos var6 = new MutableBlockPos();
         boolean var7 = false;
         int var8 = var1.getX();
         int var9 = var1.getZ();

         for (int var10 = var1.getY() + 1; var10 < var2; var10++) {
            var6.set(var8, var10, var9);
            if (var0.getBlockState(var6).getBlock() instanceof TrapDoorBlock) {
               var7 = true;
               break;
            }
         }

         if (var7) {
            if (Terrain.passable(var0, var1, var4)) {
               boolean var16 = false;

               for (int var11 = var1.getY() + 1; var11 < var2; var11++) {
                  var6.set(var8, var11, var9);
                  BlockState var12 = var0.getBlockState(var6);
                  if (Terrain.burning(var0, var6) || Terrain.ранит(var0, var6)) {
                     return;
                  }

                  if (!var12.isAir() && !var12.is(BlockTags.CLIMBABLE) && !Terrain.openableDoor(var12)) {
                     if (!var12.getFluidState().isEmpty() && var12.getFluidState().is(FluidTags.LAVA)) {
                        return;
                     }

                     if (var12.getBlock() instanceof TrapDoorBlock
                        && var12.is(BlockTags.WOODEN_TRAPDOORS)
                        && !var12.getFluidState().is(FluidTags.LAVA)) {
                        var16 = true;
                     } else {
                        if (!var12.getFluidState().isEmpty() && !var12.getFluidState().is(FluidTags.WATER)) {
                           return;
                        }

                        VoxelShape var13 = var12.getCollisionShape(var0, var6);
                        if (!var13.isEmpty()) {
                           double var14 = var13.min(Axis.Y);
                           if (var14 < var2 - var11) {
                              return;
                           }
                        }
                     }
                  }
               }

               if (var16) {
                  var5.setReturnValue(true);
               }
            }
         }
      }
   }
}
