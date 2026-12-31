package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;

public final class AddonBoryaState {
   private static final Map<UUID, AddonBoryaState.Data> STATES = new ConcurrentHashMap<>();

   private AddonBoryaState() {
   }

   public static AddonBoryaState.Data of(BoryaEntity var0) {
      return STATES.computeIfAbsent(var0.getUUID(), var0x -> new AddonBoryaState.Data());
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void stowOrDrop(BoryaEntity var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         ItemStack var2 = var0.stow(var1);
         if (var0.bag() != null) {
            var0.bag().setChanged();
         }

         if (var2 != null && !var2.isEmpty()) {
            var0.spawnAtLocation(var2);
         }
      }
   }

   public static boolean canAddToMainBag(Container var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         int var2 = mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var0.getItem(var3);
            if (var4.isEmpty()) {
               return true;
            }

            if (ItemStack.isSameItemSameComponents(var4, var1) && var4.getCount() < Math.min(var4.getMaxStackSize(), var0.getMaxStackSize())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void saveRescuedToNbt(BoryaEntity var0, CompoundTag var1) {
      if (var0 != null && var1 != null) {
         AddonBoryaState.Data var2 = STATES.get(var0.getUUID());
         if (var2 != null && (!var2.rescuedItems.isEmpty() || var2.rescueDeathPos != null)) {
            RegistryAccess var3 = var0.level().registryAccess();
            CompoundTag var4 = new CompoundTag();
            if (var2.rescueDeathPos != null) {
               var4.putInt("dx", var2.rescueDeathPos.getX());
               var4.putInt("dy", var2.rescueDeathPos.getY());
               var4.putInt("dz", var2.rescueDeathPos.getZ());
            }

            if (var2.rescueDeathDim != null) {
               var4.putString("dim", var2.rescueDeathDim.identifier().toString());
            }

            if (var2.rescueOwnerUuid != null) {
               var4.store("owner", net.minecraft.core.UUIDUtil.CODEC, var2.rescueOwnerUuid);
            }

            var4.putLong("until", var2.rescueUntilTick);
            ListTag var5 = new ListTag();

            for (ItemStack var7 : var2.rescuedItems) {
               if (var7 != null && !var7.isEmpty()) {
                  var5.add(var7.save(var3));
               }
            }

            var4.put("items", var5);
            var1.put("BoryaAddonRescue", var4);
         }
      }
   }

   public static void loadRescuedFromNbt(BoryaEntity var0, CompoundTag var1) {
      if (var0 != null && var1 != null && var1.contains("BoryaAddonRescue")) {
         CompoundTag var2 = var1.getCompoundOrEmpty("BoryaAddonRescue");
         AddonBoryaState.Data var3 = of(var0);
         if (var2.contains("dx")) {
            var3.rescueDeathPos = new BlockPos(var2.getIntOr("dx", 0), var2.getIntOr("dy", 0), var2.getIntOr("dz", 0));
         }

         if (var2.contains("dim")) {
            Identifier var4 = Identifier.tryParse(var2.getStringOr("dim", ""));
            if (var4 != null) {
               var3.rescueDeathDim = ResourceKey.create(Registries.DIMENSION, var4);
            }
         }

         if (var2.contains("owner")) {
            var3.rescueOwnerUuid = var2.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
         }

         var3.rescueUntilTick = var2.getLongOr("until", 0L);
         var3.rescuedItems.clear();
         RegistryAccess var7 = var0.level().registryAccess();
         ListTag var5 = var2.getListOrEmpty("items");

         for (int var6 = 0; var6 < var5.size(); var6++) {
            ItemStack.parse(var7, var5.getCompoundOrEmpty(var6)).ifPresent(var3.rescuedItems::add);
         }
      }
   }

   public static void startOrder(BoryaEntity var0, AddonBoryaState.Order var1, long var2) {
      FieldOrders.replaceOldOrder(var0, var1);
      AddonBoryaState.Data var4 = of(var0);
      var4.activeOrder = var1;
      var4.orderUntilTick = var0.level().getGameTime() + var2;
      var4.anchorPos = var0.blockPosition();
      BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
   }

   public static void stopOrder(BoryaEntity var0) {
      AddonBoryaState.Data var1 = of(var0);
      var1.activeOrder = AddonBoryaState.Order.NONE;
      var1.orderUntilTick = 0L;
      var1.statusText = null;
      long var2 = System.currentTimeMillis() + 300000L;
      if (var1.nextAutoGardenMs < var2) {
         var1.nextAutoGardenMs = var2;
      }

      if (var1.nextAutoHerdMs < var2) {
         var1.nextAutoHerdMs = var2;
      }
   }

   public static boolean isOrderActive(BoryaEntity var0, AddonBoryaState.Order var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.activeOrder != var1) {
         return false;
      } else if (var0.level().getGameTime() > var2.orderUntilTick) {
         var2.activeOrder = AddonBoryaState.Order.NONE;
         var2.statusText = null;
         return false;
      } else {
         return true;
      }
   }

   public static boolean hasAnyOrder(BoryaEntity var0) {
      return isOrderActive(var0, AddonBoryaState.Order.HERD)
         || isOrderActive(var0, AddonBoryaState.Order.GARDEN)
         || isOrderActive(var0, AddonBoryaState.Order.FISH)
         || isOrderActive(var0, AddonBoryaState.Order.CRAFT)
         || isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)
         || isOrderActive(var0, AddonBoryaState.Order.SORT_CHESTS);
   }

   public static void setStatus(BoryaEntity var0, String var1, Item var2) {
      AddonBoryaState.Data var3 = of(var0);
      var3.statusText = var1;
      var3.statusIcon = var2 == null ? Items.WHEAT : var2;
      var3.statusUntilTick = var0.level().getGameTime() + 60L;
   }

   public static void sayCool(BoryaEntity var0, String var1, long var2) {
      AddonBoryaState.Data var4 = of(var0);
      long var5 = var0.level().getGameTime();
      if (var5 >= var4.nextBubbleTick) {
         var4.nextBubbleTick = var5 + var2;
         if (!var0.bubble().говорит()) {
            var0.bubble().сказать(var1);
         }
      }
   }

   public static boolean hasOrPullAdjacent(BoryaEntity var0, Predicate<ItemStack> var1, int var2, boolean var3) {
      Container var4 = var0.bag();

      for (int var5 = 0; var5 < var4.getContainerSize(); var5++) {
         ItemStack var6 = var4.getItem(var5);
         if (!var6.isEmpty() && var1.test(var6)) {
            return true;
         }
      }

      Container var13 = findChestContaining(var0.level(), var0.blockPosition(), 4, var1);
      if (var13 == null) {
         return false;
      }

      if (!var3) {
         return true;
      }

      int var14 = 0;

      for (int var7 = 0; var7 < var13.getContainerSize() && var14 < var2; var7++) {
         ItemStack var8 = var13.getItem(var7);
         if (!var8.isEmpty() && var1.test(var8)) {
            int var9 = Math.min(var8.getCount(), var2 - var14);
            ItemStack var10 = var8.split(var9);
            if (var8.isEmpty()) {
               var13.setItem(var7, ItemStack.EMPTY);
            }

            ItemStack var11 = var0.stow(var10);
            if (!var11.isEmpty()) {
               ItemStack var12 = insertInto(var13, var11);
               if (!var12.isEmpty()) {
                  var0.spawnAtLocation(var12);
               }

               var14 += var9 - var11.getCount();
               break;
            }

            var14 += var9;
         }
      }

      if (var14 > 0) {
         var13.setChanged();
         var4.setChanged();
      }

      return var14 > 0;
   }

   public static ItemStack findInBagOrChest(BoryaEntity var0, Predicate<ItemStack> var1, int var2) {
      Container var3 = var0.bag();

      for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            return var5;
         }
      }

      int var8 = Math.min(var2, 4);
      if (var8 > 0) {
         Container var9 = findChestContaining(var0.level(), var0.blockPosition(), var8, var1);
         if (var9 != null) {
            for (int var6 = 0; var6 < var9.getContainerSize(); var6++) {
               ItemStack var7 = var9.getItem(var6);
               if (!var7.isEmpty() && var1.test(var7)) {
                  return var7;
               }
            }
         }
      }

      return ItemStack.EMPTY;
   }

   public static boolean consumeOneFromBagOrChest(BoryaEntity var0, Predicate<ItemStack> var1, int var2) {
      Container var3 = var0.bag();

      for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
         ItemStack var5 = var3.getItem(var4);
         if (!var5.isEmpty() && var1.test(var5)) {
            var5.shrink(1);
            if (var5.isEmpty()) {
               var3.setItem(var4, ItemStack.EMPTY);
            }

            var3.setChanged();
            return true;
         }
      }

      int var8 = Math.min(var2, 4);
      if (var8 > 0) {
         Container var9 = findChestContaining(var0.level(), var0.blockPosition(), var8, var1);
         if (var9 != null) {
            for (int var6 = 0; var6 < var9.getContainerSize(); var6++) {
               ItemStack var7 = var9.getItem(var6);
               if (!var7.isEmpty() && var1.test(var7)) {
                  var7.shrink(1);
                  if (var7.isEmpty()) {
                     var9.setItem(var6, ItemStack.EMPTY);
                  }

                  var9.setChanged();
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean isBlockUnreachable(BoryaEntity var0, BlockPos var1) {
      Long var2 = of(var0).unreachableBlocks.get(var1);
      if (var2 == null) {
         return false;
      } else if (var0.level().getGameTime() >= var2) {
         of(var0).unreachableBlocks.remove(var1);
         return false;
      } else {
         return true;
      }
   }

   public static void markBlockUnreachable(BoryaEntity var0, BlockPos var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.unreachableBlocks.size() > 64) {
         var2.unreachableBlocks.clear();
      }

      var2.unreachableBlocks.put(var1.immutable(), var0.level().getGameTime() + 1200L);
   }

   public static boolean isEntityUnreachable(BoryaEntity var0, UUID var1) {
      Long var2 = of(var0).unreachableEntities.get(var1);
      if (var2 == null) {
         return false;
      } else if (var0.level().getGameTime() >= var2) {
         of(var0).unreachableEntities.remove(var1);
         return false;
      } else {
         return true;
      }
   }

   public static void markEntityUnreachable(BoryaEntity var0, UUID var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.unreachableEntities.size() > 64) {
         var2.unreachableEntities.clear();
      }

      var2.unreachableEntities.put(var1, var0.level().getGameTime() + 1200L);
   }

   public static boolean isStorageContainer(BlockEntity var0) {
      return var0 instanceof ChestBlockEntity || var0 instanceof BarrelBlockEntity;
   }

   public static Container resolveStorageContainer(Level var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         BlockEntity var2 = var0.getBlockEntity(var1);
         if (var2 instanceof ChestBlockEntity) {
            BlockState var6 = var0.getBlockState(var1);
            if (var6.getBlock() instanceof ChestBlock var4) {
               Container var7 = ChestBlock.getContainer(var4, var6, var0, var1, true);
               if (var7 != null) {
                  return var7;
               }
            }

            return (ChestBlockEntity)var2;
         } else {
            return var2 instanceof BarrelBlockEntity var3 ? var3 : null;
         }
      } else {
         return null;
      }
   }

   public static BlockPos findNearestStoragePosContaining(Level var0, BlockPos var1, int var2, Predicate<ItemStack> var3) {
      return findNearestStoragePosContaining(null, var0, var1, var2, var3);
   }

   public static BlockPos findNearestStoragePosContaining(BoryaEntity var0, Level var1, BlockPos var2, int var3, Predicate<ItemStack> var4) {
      BlockPos var5 = null;
      double var6 = Double.MAX_VALUE;

      for (BlockPos var9 : BlockPos.betweenClosed(var2.offset(-var3, -3, -var3), var2.offset(var3, 3, var3))) {
         if (var0 == null || !isBlockUnreachable(var0, var9)) {
            Container var10 = resolveStorageContainer(var1, var9);
            if (var10 != null) {
               for (int var11 = 0; var11 < var10.getContainerSize(); var11++) {
                  ItemStack var12 = var10.getItem(var11);
                  if (!var12.isEmpty() && var4.test(var12)) {
                     double var13 = var9.distSqr(var2);
                     if (var13 < var6) {
                        var6 = var13;
                        var5 = var9.immutable();
                     }
                     break;
                  }
               }
            }
         }
      }

      return var5;
   }

   public static BlockPos findNearestStorageWithSpace(Level var0, BlockPos var1, int var2) {
      return findNearestStorageWithSpace(null, var0, var1, var2);
   }

   public static BlockPos findNearestStorageWithSpace(BoryaEntity var0, Level var1, BlockPos var2, int var3) {
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (BlockPos var8 : BlockPos.betweenClosed(var2.offset(-var3, -3, -var3), var2.offset(var3, 3, var3))) {
         if (var0 == null || !isBlockUnreachable(var0, var8)) {
            Container var9 = resolveStorageContainer(var1, var8);
            if (var9 != null && hasAnyFreeSlot(var9)) {
               double var10 = var8.distSqr(var2);
               if (var10 < var5) {
                  var5 = var10;
                  var4 = var8.immutable();
               }
            }
         }
      }

      return var4;
   }

   public static int pullMatchingFromContainer(BoryaEntity var0, Container var1, Predicate<ItemStack> var2, int var3) {
      Container var4 = var0.bag();
      int var5 = 0;
      boolean var6 = false;

      for (int var7 = 0; var7 < var1.getContainerSize() && var5 < var3; var7++) {
         ItemStack var8 = var1.getItem(var7);
         if (!var8.isEmpty() && var2.test(var8)) {
            int var9 = Math.min(var8.getCount(), var3 - var5);
            ItemStack var10 = var8.split(var9);
            var6 = true;
            if (var8.isEmpty()) {
               var1.setItem(var7, ItemStack.EMPTY);
            }

            ItemStack var11 = var0.stow(var10);
            if (!var11.isEmpty()) {
               ItemStack var12 = insertInto(var1, var11);
               if (!var12.isEmpty()) {
                  var0.spawnAtLocation(var12);
               }

               var5 += var9 - var11.getCount();
               break;
            }

            var5 += var9;
         }
      }

      if (var6 || var5 > 0) {
         var1.setChanged();
         var4.setChanged();
      }

      return var5;
   }

   public static int mainBagLimit(Container var0) {
      if (var0 == null) {
         return 0;
      } else {
         return var0 instanceof МешокБори ? Math.min(27, var0.getContainerSize()) : var0.getContainerSize();
      }
   }

   public static int depositMatchingToContainer(Container var0, Container var1, Predicate<ItemStack> var2, int var3) {
      int var4 = 0;
      int var5 = 0;
      int var6 = mainBagLimit(var0);

      for (int var7 = 0; var7 < var6; var7++) {
         ItemStack var8 = var0.getItem(var7);
         if (!var8.isEmpty() && var2.test(var8)) {
            if (var5 < var3) {
               int var9 = Math.min(var8.getCount(), var3 - var5);
               var5 += var9;
               if (var8.getCount() > var9) {
                  ItemStack var10 = var8.split(var8.getCount() - var9);
                  ItemStack var11 = insertInto(var1, var10);
                  var4 += var10.getCount() - var11.getCount();
                  if (!var11.isEmpty()) {
                     var8.grow(var11.getCount());
                  }
               }
            } else {
               ItemStack var12 = insertInto(var1, var8.copy());
               int var13 = var8.getCount() - var12.getCount();
               if (var13 > 0) {
                  var4 += var13;
                  var0.setItem(var7, var12);
               }
            }
         }
      }

      if (var4 > 0) {
         var0.setChanged();
         var1.setChanged();
      }

      return var4;
   }

   public static BlockPos findNearestChestPosContaining(Level var0, BlockPos var1, int var2, Predicate<ItemStack> var3) {
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (BlockPos var8 : BlockPos.betweenClosed(var1.offset(-var2, -3, -var2), var1.offset(var2, 3, var2))) {
         if (var0.getBlockEntity(var8) instanceof ChestBlockEntity var10) {
            for (int var11 = 0; var11 < var10.getContainerSize(); var11++) {
               ItemStack var12 = var10.getItem(var11);
               if (!var12.isEmpty() && var3.test(var12)) {
                  double var13 = var8.distSqr(var1);
                  if (var13 < var5) {
                     var5 = var13;
                     var4 = var8.immutable();
                  }
                  break;
               }
            }
         }
      }

      return var4;
   }

   public static int pullMatchingFromChest(BoryaEntity var0, ChestBlockEntity var1, Predicate<ItemStack> var2, int var3) {
      Container var4 = var0.bag();
      int var5 = 0;

      for (int var6 = 0; var6 < var1.getContainerSize() && var5 < var3; var6++) {
         ItemStack var7 = var1.getItem(var6);
         if (!var7.isEmpty() && var2.test(var7)) {
            int var8 = Math.min(var7.getCount(), var3 - var5);
            ItemStack var9 = var7.split(var8);
            if (var7.isEmpty()) {
               var1.setItem(var6, ItemStack.EMPTY);
            }

            ItemStack var10 = var0.stow(var9);
            if (!var10.isEmpty()) {
               ItemStack var11 = insertInto(var1, var10);
               if (!var11.isEmpty()) {
                  var0.spawnAtLocation(var11);
               }

               var5 += var8 - var10.getCount();
               break;
            }

            var5 += var8;
         }
      }

      if (var5 > 0) {
         var1.setChanged();
         var4.setChanged();
      }

      return var5;
   }

   public static Container findChestContaining(Level var0, BlockPos var1, int var2, Predicate<ItemStack> var3) {
      for (BlockPos var5 : BlockPos.betweenClosed(var1.offset(-var2, -3, -var2), var1.offset(var2, 3, var2))) {
         if (var0.getBlockEntity(var5) instanceof ChestBlockEntity var7) {
            for (int var8 = 0; var8 < var7.getContainerSize(); var8++) {
               ItemStack var9 = var7.getItem(var8);
               if (!var9.isEmpty() && var3.test(var9)) {
                  return var7;
               }
            }
         }
      }

      return null;
   }

   public static BlockPos findNearestChestWithSpace(Level var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BlockPos var7 : BlockPos.betweenClosed(var1.offset(-var2, -3, -var2), var1.offset(var2, 3, var2))) {
         if (var0.getBlockEntity(var7) instanceof ChestBlockEntity var9 && hasAnyFreeSlot(var9)) {
            double var10 = var7.distSqr(var1);
            if (var10 < var4) {
               var4 = var10;
               var3 = var7.immutable();
            }
         }
      }

      return var3;
   }

   private static boolean hasAnyFreeSlot(Container var0) {
      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         if (var0.getItem(var1).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static int countOccupiedSlots(Container var0) {
      int var1 = 0;
      int var2 = mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         if (!var0.getItem(var3).isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   public static int depositMatchingToChest(Container var0, ChestBlockEntity var1, Predicate<ItemStack> var2, int var3) {
      int var4 = 0;
      int var5 = 0;
      int var6 = mainBagLimit(var0);

      for (int var7 = 0; var7 < var6; var7++) {
         ItemStack var8 = var0.getItem(var7);
         if (!var8.isEmpty() && var2.test(var8)) {
            if (var5 < var3) {
               int var9 = Math.min(var8.getCount(), var3 - var5);
               var5 += var9;
               if (var8.getCount() > var9) {
                  ItemStack var10 = var8.split(var8.getCount() - var9);
                  ItemStack var11 = insertInto(var1, var10);
                  var4 += var10.getCount() - var11.getCount();
                  if (!var11.isEmpty()) {
                     var8.grow(var11.getCount());
                  }
               }
            } else {
               ItemStack var12 = insertInto(var1, var8.copy());
               int var13 = var8.getCount() - var12.getCount();
               if (var13 > 0) {
                  var4 += var13;
                  var0.setItem(var7, var12);
               }
            }
         }
      }

      if (var4 > 0) {
         var0.setChanged();
         var1.setChanged();
      }

      return var4;
   }

   public static ItemStack insertInto(Container var0, ItemStack var1) {
      if (var1.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack var2 = var1.copy();

      for (int var3 = 0; var3 < var0.getContainerSize() && !var2.isEmpty(); var3++) {
         ItemStack var4 = var0.getItem(var3);
         int var5 = Math.min(var4.getMaxStackSize(), var0.getMaxStackSize());
         if (!var4.isEmpty() && ItemStack.isSameItemSameComponents(var4, var2) && var4.getCount() < var5) {
            int var6 = Math.min(var2.getCount(), var5 - var4.getCount());
            var4.grow(var6);
            var2.shrink(var6);
         }
      }

      for (int var7 = 0; var7 < var0.getContainerSize() && !var2.isEmpty(); var7++) {
         if (var0.getItem(var7).isEmpty()) {
            int var8 = Math.min(var2.getCount(), Math.min(var2.getMaxStackSize(), var0.getMaxStackSize()));
            var0.setItem(var7, var2.split(var8));
         }
      }

      return var2;
   }

   public static final class Data {
      public AddonBoryaState.Order activeOrder = AddonBoryaState.Order.NONE;
      public long orderUntilTick = 0L;
      public BlockPos anchorPos = null;
      public String statusText = null;
      public Item statusIcon = Items.WHEAT;
      public long statusUntilTick = 0L;
      public long nextWarmthTick = 0L;
      public long nextFriendXpTick = 0L;
      public long nextGiftTick = 0L;
      public long nextFoodShareTick = 0L;
      public long nextOrePingTick = 0L;
      public long nextShieldTick = 0L;
      public long nextSoulboundTick = 0L;
      public long nextGreenThumbTick = 0L;
      public long nextHerdCareTick = 0L;
      public long nextBubbleTick = 0L;
      public long nextHerdObsTick = 0L;
      public long nextGardenObsTick = 0L;
      public long nextFriendObsTick = 0L;
      public long nextFishObsTick = 0L;
      public long nextFishPerkTick = 0L;
      public long nextFishWatchReactTick = 0L;
      public boolean wasSleeping = false;
      public boolean wasInWater = false;
      public long lastNightDay = -1L;
      public long nextWetReactTick = 0L;
      public long nextHookReactTick = 0L;
      public long nextPlayerHitReactTick = 0L;
      public long nextHurtReactTick = 0L;
      public long nextRainReactTick = 0L;
      public long nextEatReactTick = 0L;
      public long nextCasualChatTick = 0L;
      public long nextAmbientReactTick = 0L;
      public long nextLowHpWarnTick = 0L;
      public long lastDawnDay = -1L;
      public long crouchUntilTick = 0L;
      public int togetherSeconds = 0;
      public boolean wantToFindGift = false;
      public long nextAutoGardenMs = 0L;
      public long nextAutoHerdMs = 0L;
      public long nextAutoCraftMs = 0L;
      public long nextCraftAskDeniedMs = 0L;
      public long nextCraftCheckTick = 0L;
      public long nextAutoGardenScanTick = 0L;
      public long nextAutoHerdScanTick = 0L;
      public long craftAskUntilTick = 0L;
      public Boolean craftAskReply = null;
      public boolean craftAskHasReadyChest = false;
      public String craftAskSummary = null;
      public double lastMineX = 0.0;
      public double lastMineY = 0.0;
      public double lastMineZ = 0.0;
      public int mineStuckSeconds = 0;
      public long nextMineTorchTick = 0L;
      public String pendingReactType = null;
      public Vec3 pendingReactTarget = null;
      public int pendingReactTrick = 0;
      public long pendingReactExpiresTick = 0L;
      public UUID coopFeedPartnerId = null;
      public long coopFeedExpiresTick = 0L;
      public long nextCoopFeedTick = 0L;
      public UUID pendingSnackPlayerId = null;
      public long pendingSnackExpiresTick = 0L;
      public BlockPos pendingOrePointPos = null;
      public String pendingOrePointName = null;
      public boolean pendingOreExplicit = false;
      public long pendingOreExpiresTick = 0L;
      public UUID pendingPetPlayerId = null;
      public boolean pendingPetIsCrouch = false;
      public long pendingPetExpiresTick = 0L;
      public long nextPetReactTick = 0L;
      public long nextCrouchHangoutTick = 0L;
      public long nextTorchPlaceTick = 0L;
      public long nextAmbushWarnTick = 0L;
      public long nextAntiCreeperTick = 0L;
      public long creeperAlertUntilTick = 0L;
      public long creeperShameUntilTick = 0L;
      public long nextCreeperStopLineTick = 0L;
      public long nextChatTriggerTick = 0L;
      public long nextNineLivesTick = 0L;
      public long nextArrowBlockTick = 0L;
      public long nextBerserkTick = 0L;
      public long nextMedicPotionTick = 0L;
      public UUID lastPlayerHitMobId = null;
      public long lastPlayerHitTick = 0L;
      public UUID lastBoryaHitMobId = null;
      public long lastBoryaHitTick = 0L;
      public long nextComboTick = 0L;
      public final List<BlockPos> targetedMineQueue = new ArrayList<>();
      public String targetedMineLabel = null;
      public UUID targetedMineDeliverTo = null;
      public final List<ItemStack> targetedMineCollected = new ArrayList<>();
      public BlockPos sortSpecificChestPos = null;
      public BlockPos sortAnchorPos = null;
      public boolean holdingVisualProp = false;
      public long nextCoopFishRetryTick = 0L;
      public BlockPos activeMineAimPos = null;
      public BlockState activeMineAimState = null;
      public long activeMineAimUntilTick = 0L;
      public BlockPos pendingBreakPos = null;
      public BlockState pendingBreakState = null;
      public long pendingBreakUntilTick = 0L;
      public BlockPos rescueDeathPos = null;
      public ResourceKey<Level> rescueDeathDim = null;
      public UUID rescueOwnerUuid = null;
      public long rescueUntilTick = 0L;
      public final List<ItemStack> rescuedItems = new ArrayList<>();
      public final Map<UUID, Long> warnedAmbushMobs = new ConcurrentHashMap<>();
      public final Map<UUID, Long> milkCooldowns = new ConcurrentHashMap<>();
      public final Map<UUID, Boolean> trackedAnimals = new ConcurrentHashMap<>();
      public final Map<UUID, Long> reactedInLove = new ConcurrentHashMap<>();
      public final Set<UUID> seenEggDrops = ConcurrentHashMap.newKeySet();
      public final Map<BlockPos, Integer> watchedCrops = new ConcurrentHashMap<>();
      public final Set<BlockPos> watchedSaplings = ConcurrentHashMap.newKeySet();
      public final Set<BlockPos> watchedFarmland = ConcurrentHashMap.newKeySet();
      public final Map<BlockPos, Long> unreachableBlocks = new ConcurrentHashMap<>();
      public final Map<UUID, Long> unreachableEntities = new ConcurrentHashMap<>();
   }

   public enum Order {
      NONE,
      HERD,
      GARDEN,
      FISH,
      CRAFT,
      MINE_TARGET,
      SORT_CHESTS;
   }
}
