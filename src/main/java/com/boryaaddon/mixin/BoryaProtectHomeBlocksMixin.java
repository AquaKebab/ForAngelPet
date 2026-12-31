package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.compat.BoryaModCompatHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.BeaconBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.CandleBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Level.class, priority = 1200, remap = false)
public abstract class BoryaProtectHomeBlocksMixin {
   @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$protectHomeStationsAndTorches(BlockPos var1, boolean var2, Entity var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if (var3 instanceof BoryaEntity var6 && var1 != null) {
         Level var7 = (Level)this;
         if (BoryaFollowHelper.isComeHereHoldActive(var6)) {
            try {
               var7.destroyBlockProgress(var6.getId(), var1, -1);
            } catch (Throwable var12) {
            }

            var5.setReturnValue(false);
         } else {
            double var8 = var6.getEyePosition().distanceToSqr(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
            if (var8 > 72.25) {
               try {
                  var7.destroyBlockProgress(var6.getId(), var1, -1);
               } catch (Throwable var13) {
               }

               CoreBugFixHooks.abortStaleRemoteBreakTask(var6, var1);
               var5.setReturnValue(false);
            } else {
               BlockState var10 = var7.getBlockState(var1);
               if (isProtectedBlockForBorya(var10) || CoreBugFixHooks.isForbiddenHardBlockForAutoDig(var7, var6, var1)) {
                  try {
                     var7.destroyBlockProgress(var6.getId(), var1, -1);
                  } catch (Throwable var14) {
                  }

                  var5.setReturnValue(false);
               }
            }
         }
      }
   }

   private static boolean isProtectedBlockForBorya(BlockState var0) {
      if (var0 != null && !var0.isAir()) {
         Block var1 = var0.getBlock();
         if (var1 instanceof BedBlock
            || var1 instanceof AbstractFurnaceBlock
            || var1 instanceof CraftingTableBlock
            || var1 instanceof ChestBlock
            || var1 instanceof BarrelBlock
            || var1 instanceof ShulkerBoxBlock
            || var1 instanceof EnderChestBlock
            || var1 instanceof HopperBlock
            || var1 instanceof DispenserBlock
            || var1 instanceof TorchBlock
            || var1 instanceof RedstoneTorchBlock
            || var1 instanceof LanternBlock
            || var1 instanceof CampfireBlock
            || var1 instanceof CandleBlock
            || var1 instanceof AnvilBlock
            || var1 instanceof EnchantingTableBlock
            || var1 instanceof BrewingStandBlock
            || var1 instanceof LecternBlock
            || var1 instanceof JukeboxBlock
            || var1 instanceof BellBlock
            || var1 instanceof BeaconBlock
            || var1 instanceof RespawnAnchorBlock
            || var1 instanceof DoorBlock
            || var1 instanceof TrapDoorBlock
            || var1 instanceof FenceGateBlock) {
            return true;
         } else {
            return var1 != Blocks.SMITHING_TABLE
                  && var1 != Blocks.CARTOGRAPHY_TABLE
                  && var1 != Blocks.FLETCHING_TABLE
                  && var1 != Blocks.LOOM
                  && var1 != Blocks.STONECUTTER
                  && var1 != Blocks.GRINDSTONE
                  && var1 != Blocks.LODESTONE
                  && var1 != Blocks.NOTE_BLOCK
                  && var1 != Blocks.GLOWSTONE
                  && var1 != Blocks.SEA_LANTERN
                  && var1 != Blocks.SHROOMLIGHT
                  && var1 != Blocks.END_ROD
               ? BoryaModCompatHelper.isProtectedModdedBlock(var0)
               : true;
         }
      } else {
         return false;
      }
   }
}
