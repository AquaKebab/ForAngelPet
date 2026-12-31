package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Лишнее;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Лишнее", priority = 1200, remap = false)
public final class BoryaSmartChestMixin {
   @Inject(
      target = @Desc(value = "сундук", args = {BoryaEntity.class, ServerLevel.class, double.class}, ret = BlockPos.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$pickSmartestChest(BoryaEntity var0, ServerLevel var1, double var2, CallbackInfoReturnable<BlockPos> var4) {
      if (var0 != null && var1 != null && var0.bag() != null) {
         int[] var5 = Лишнее.своё(var0);
         Container var6 = var0.bag();
         ItemStack var7 = ItemStack.EMPTY;
         int var8 = 0;

         for (int var9 = 0; var9 < Math.min(27, var6.getContainerSize()); var9++) {
            ItemStack var10 = var6.getItem(var9);
            if (var10 != null && !var10.isEmpty()) {
               int var11 = var10.getCount() - (var9 < var5.length ? var5[var9] : 0);
               if (var11 > var8) {
                  var8 = var11;
                  var7 = var10.copyWithCount(var11);
               }
            }
         }

         if (!var7.isEmpty()) {
            HomeMemory.Дом var15 = var0.дом() != null ? var0.дом().дом() : null;
            if (var15 != null) {
               List var16 = BoryaSmartChestHelper.scanChests(var1, var0.blockPosition());
               if (!var16.isEmpty()) {
                  double var17 = var2 * var2;
                  List var13 = var16.stream()
                     .filter(var3 -> var0.blockPosition().distSqr(var3) <= var17)
                     .filter(var1x -> var1.getBlockState(var1x).getBlock() instanceof ChestBlock)
                     .filter(var1x -> !Box.trapped(var1, var1x))
                     .filter(var1x -> !BoryaSmartChestHelper.isChestProtected(var1, var1x))
                     .filter(var1x -> BoryaBed.вДоме(var15, var1x))
                     .toList();
                  if (!var13.isEmpty()) {
                     BlockPos var14 = BoryaSmartChestHelper.findBestChestForItem(var0, var1, var7, var13);
                     if (var14 != null) {
                        var4.setReturnValue(var14);
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "положить", args = {BoryaEntity.class, Container.class}, ret = int.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$depositOnlyMatchingAndSort(BoryaEntity var0, Container var1, CallbackInfoReturnable<Integer> var2) {
      if (var0 != null && var1 != null && var0.bag() != null && var0.level() instanceof ServerLevel var3) {
         BlockPos var13 = resolvePosNearBorya(var3, var0, var1);
         if (var13 != null && BoryaSmartChestHelper.isChestProtected(var3, var13)) {
            var2.setReturnValue(0);
         } else {
            List var5 = var13 != null ? BoryaSmartChestHelper.scanChests(var3, var0.blockPosition()) : List.of();
            Container var6 = var0.bag();
            int[] var7 = Лишнее.своё(var0);
            int var8 = 0;

            for (int var9 = 0; var9 < Math.min(27, var6.getContainerSize()); var9++) {
               ItemStack var10 = var6.getItem(var9);
               if (var10 != null && !var10.isEmpty()) {
                  int var11 = var10.getCount() - (var9 < var7.length ? var7[var9] : 0);
                  if (var11 > 0 && (var13 == null || var5.size() <= 1 || BoryaSmartChestHelper.doesItemBelongInChest(var0, var3, var13, var10, var5))) {
                     int var12 = putIntoChest(var1, var10, var11);
                     if (var12 > 0) {
                        var10.shrink(var12);
                        if (var10.isEmpty()) {
                           var6.setItem(var9, ItemStack.EMPTY);
                        }

                        var8 += var12;
                     }
                  }
               }
            }

            if (var8 == 0) {
               for (int var14 = 0; var14 < Math.min(27, var6.getContainerSize()); var14++) {
                  ItemStack var15 = var6.getItem(var14);
                  if (var15 != null && !var15.isEmpty()) {
                     int var16 = var15.getCount() - (var14 < var7.length ? var7[var14] : 0);
                     if (var16 > 0) {
                        int var17 = putIntoChest(var1, var15, var16);
                        if (var17 > 0) {
                           var15.shrink(var17);
                           if (var15.isEmpty()) {
                              var6.setItem(var14, ItemStack.EMPTY);
                           }

                           var8 += var17;
                        }
                     }
                  }
               }
            }

            if (var8 > 0) {
               BoryaSmartChestHelper.compactAndSortContainer(var1);
               var6.setChanged();
               var1.setChanged();
            }

            var2.setReturnValue(var8);
         }
      }
   }

   private static int putIntoChest(Container var0, ItemStack var1, int var2) {
      ItemStack var3 = var1.copyWithCount(var2);

      for (int var4 = 0; var4 < var0.getContainerSize() && !var3.isEmpty(); var4++) {
         ItemStack var5 = var0.getItem(var4);
         int var6 = Math.min(var5.getMaxStackSize(), var0.getMaxStackSize());
         if (!var5.isEmpty() && ItemStack.isSameItemSameComponents(var5, var3) && var5.getCount() < var6 && var0.canPlaceItem(var4, var3)) {
            int var7 = Math.min(var6 - var5.getCount(), var3.getCount());
            var5.grow(var7);
            var3.shrink(var7);
         }
      }

      for (int var8 = 0; var8 < var0.getContainerSize() && !var3.isEmpty(); var8++) {
         if (var0.getItem(var8).isEmpty() && var0.canPlaceItem(var8, var3)) {
            int var9 = Math.min(var3.getMaxStackSize(), Math.min(var0.getMaxStackSize(), var3.getCount()));
            var0.setItem(var8, var3.split(var9));
         }
      }

      return var2 - var3.getCount();
   }

   private static BlockPos resolvePosNearBorya(ServerLevel var0, BoryaEntity var1, Container var2) {
      if (var2 instanceof BlockEntity var11) {
         return var11.getBlockPos();
      } else {
         if (var2 instanceof CompoundContainer var3) {
            BlockPos var4 = var1.blockPosition();

            for (int var5 = -5; var5 <= 5; var5++) {
               for (int var6 = -3; var6 <= 3; var6++) {
                  for (int var7 = -5; var7 <= 5; var7++) {
                     BlockPos var8 = var4.offset(var5, var6, var7);
                     if (var0.isLoaded(var8) && var0.getBlockEntity(var8) instanceof Container var10 && var3.contains(var10)) {
                        return var8;
                     }
                  }
               }
            }
         }

         return null;
      }
   }
}
