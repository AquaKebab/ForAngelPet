package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.ЗапасБлоков;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.core.BlockPos.MutableBlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ЗапасБлоков.class, remap = false)
public abstract class BoryaNoDigNearHomeMixin {
   private static final double HOME_KEEP_OUT_RADIUS_SQ = 576.0;

   @Inject(
      target = @Desc(value = "можноТутГде", args = {ServerLevel.class, BoryaEntity.class, BlockPos.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigHereNearHome(ServerLevel var1, BoryaEntity var2, BlockPos var3, CallbackInfoReturnable<Boolean> var4) {
      if (isTooCloseToHomeOrBase(var1, var2, null, var3)) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "считатьРядом", args = {ServerLevel.class, BoryaEntity.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigNearbyAtHome(ServerLevel var1, BoryaEntity var2, long var3, CallbackInfoReturnable<Boolean> var5) {
      if (var2 != null && isTooCloseToHomeOrBase(var1, var2, null, var2.blockPosition())) {
         var5.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "считатьУВхода", args = {ServerLevel.class, BoryaEntity.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigAtEntranceNearHome(ServerLevel var1, BoryaEntity var2, CallbackInfoReturnable<Boolean> var3) {
      if (var2 != null && isTooCloseToHomeOrBase(var1, var2, null, var2.blockPosition())) {
         var3.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "найтиМесто", args = {ServerLevel.class, BoryaEntity.class, HomeMemory.Дом.class, BlockPos.class}, ret = BlockPos.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$rejectDigSpotNearHome(
      ServerLevel var1, BoryaEntity var2, HomeMemory.Дом var3, BlockPos var4, CallbackInfoReturnable<BlockPos> var5
   ) {
      BlockPos var6 = (BlockPos)var5.getReturnValue();
      if (var6 != null && isTooCloseToHomeOrBase(var1, var2, var3, var6)) {
         var5.setReturnValue(null);
      }
   }

   private static boolean isTooCloseToHomeOrBase(ServerLevel var0, BoryaEntity var1, HomeMemory.Дом var2, BlockPos var3) {
      if (var0 != null && var3 != null) {
         HomeMemory.Дом var4 = var2;
         if (var4 == null && var1 != null && var1.дом() != null) {
            var4 = var1.дом().дом();
         }

         if (var4 != null) {
            double var5 = var3.getX() + 0.5 - var4.x();
            double var7 = var3.getZ() + 0.5 - var4.z();
            if (var5 * var5 + var7 * var7 <= 576.0) {
               return true;
            }
         }

         for (ServerPlayer var6 : var0.players()) {
            if (var6 != null && var6.getRespawnPosition() != null && var0.dimension().equals(var6.getRespawnDimension())) {
               BlockPos var13 = var6.getRespawnPosition();
               double var8 = var3.getX() - var13.getX();
               double var10 = var3.getZ() - var13.getZ();
               if (var8 * var8 + var10 * var10 <= 576.0) {
                  return true;
               }
            }
         }

         return hasBaseStationNearby(var0, var3);
      } else {
         return false;
      }
   }

   private static boolean hasBaseStationNearby(ServerLevel var0, BlockPos var1) {
      BlockPos var2 = CoreBugFixHooks.findBlockEntityNearby(
         var0,
         var1,
         12,
         3,
         5,
         var0x -> var0x instanceof BedBlockEntity || var0x instanceof ChestBlockEntity || var0x instanceof BarrelBlockEntity || var0x instanceof AbstractFurnaceBlockEntity
      );
      if (var2 != null) {
         return true;
      }

      MutableBlockPos var3 = new MutableBlockPos();
      int var4 = var1.getX();
      int var5 = var1.getY();
      int var6 = var1.getZ();

      for (byte var7 = -10; var7 <= 10; var7 += 2) {
         for (byte var8 = -10; var8 <= 10; var8 += 2) {
            for (byte var9 = -2; var9 <= 4; var9 += 2) {
               var3.set(var4 + var7, var5 + var9, var6 + var8);
               if (var0.isLoaded(var3)) {
                  Block var10 = var0.getBlockState(var3).getBlock();
                  if (var10 instanceof CraftingTableBlock || var10 instanceof DoorBlock) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }
}
