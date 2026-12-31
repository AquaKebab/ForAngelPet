package com.boryaaddon.ai;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.world.level.block.WitherRoseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.PinkPetalsBlock;

public final class BoryaFoliageHelper {
   private BoryaFoliageHelper() {
   }

   public static boolean canReplaceForPillarOrWood(BlockState var0) {
      if (var0 == null) {
         return false;
      } else if (var0.canBeReplaced()) {
         return true;
      } else {
         Block var1 = var0.getBlock();
         if (var1 == Blocks.WITHER_ROSE || var1 instanceof WitherRoseBlock) {
            return false;
         } else {
            return !var0.is(Blocks.PINK_PETALS)
                  && !var0.is(BlockTags.FLOWERS)
                  && !var0.is(BlockTags.SMALL_FLOWERS)
                  && !var0.is(BlockTags.TALL_FLOWERS)
                  && !var0.is(Blocks.MOSS_CARPET)
                  && !var0.is(Blocks.DEAD_BUSH)
                  && !var0.is(Blocks.BROWN_MUSHROOM)
                  && !var0.is(Blocks.RED_MUSHROOM)
                  && !var0.is(Blocks.SNOW)
               ? var1 instanceof FlowerBlock || var1 instanceof PinkPetalsBlock || var1 instanceof TallFlowerBlock
               : true;
         }
      }
   }
}
