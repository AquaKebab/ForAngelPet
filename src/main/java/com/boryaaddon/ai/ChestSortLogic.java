package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction.Plane;

public final class ChestSortLogic {
   private ChestSortLogic.Phase phase = ChestSortLogic.Phase.DONE;
   private final List<BlockPos> allChests = new ArrayList<>();
   private final List<ChestSortLogic.TransferJob> transfers = new ArrayList<>();
   private final List<BlockPos> sortQueue = new ArrayList<>();
   private final List<ItemStack> carrying = new ArrayList<>();
   private ChestSortLogic.TransferJob activeTransfer = null;
   private BlockPos activeSortChest = null;
   private ItemStack savedMainHand = ItemStack.EMPTY;
   private boolean holdingVisual = false;
   private int sortedCount = 0;
   private int movedStacks = 0;
   private int phaseTimer = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;

   public boolean canRun(BoryaEntity var1) {
      if (!(var1.level() instanceof ServerLevel)) {
         return false;
      } else {
         return !var1.погиб()
               && !var1.вОбмороке()
               && !var1.isSleeping()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaSmartChestHelper.isActive(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)
            : false;
      }
   }

   public void begin(BoryaEntity var1) {
      this.phase = ChestSortLogic.Phase.PLAN;
      this.allChests.clear();
      this.transfers.clear();
      this.sortQueue.clear();
      this.carrying.clear();
      this.activeTransfer = null;
      this.activeSortChest = null;
      this.savedMainHand = ItemStack.EMPTY;
      this.holdingVisual = false;
      this.sortedCount = 0;
      this.movedStacks = 0;
      this.phaseTimer = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      AddonBoryaState.setStatus(var1, "Наводит порядок в сундуках", Items.CHEST);
   }

   public void end(BoryaEntity var1) {
      if (!this.carrying.isEmpty() && var1.level() instanceof ServerLevel var3) {
         BlockPos var4 = this.activeTransfer != null ? this.activeTransfer.from : null;
         Container var5 = var4 != null ? resolveContainer(var3, var4) : null;

         for (ItemStack var7 : this.carrying) {
            if (!var7.isEmpty()) {
               ItemStack var8 = var5 != null ? AddonBoryaState.insertInto(var5, var7) : var7;
               if (!var8.isEmpty()) {
                  AddonBoryaState.stowOrDrop(var1, var8);
               }
            }
         }

         if (var5 != null) {
            var5.setChanged();
         }

         this.carrying.clear();
      }

      this.restoreVisualHand(var1);
      var1.stop();
      var1.getNavigation().stop();
      AddonBoryaState.Data var9 = AddonBoryaState.of(var1);
      var9.holdingVisualProp = false;
      var9.sortSpecificChestPos = null;
      var9.sortAnchorPos = null;
      var9.statusText = null;
      if (AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)) {
         AddonBoryaState.stopOrder(var1);
      }

      this.phase = ChestSortLogic.Phase.DONE;
   }

   private void restoreVisualHand(BoryaEntity var1) {
      if (this.holdingVisual) {
         ItemStack var2 = var1.getMainHandItem();
         if (AddonBoryaState.of(var1).holdingVisualProp || var2.isEmpty()) {
            var1.setItemInHand(InteractionHand.MAIN_HAND, this.savedMainHand.copy());
         } else if (!this.savedMainHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.copy());
         }

         this.savedMainHand = ItemStack.EMPTY;
         this.holdingVisual = false;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }
   }

   public boolean isDone(BoryaEntity var1) {
      if (this.phase == ChestSortLogic.Phase.DONE) {
         return true;
      } else {
         return var1.isAlive()
               && !var1.погиб()
               && !var1.вОбмороке()
               && !var1.isSleeping()
               && !var1.isPassenger()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)
            : true;
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         switch (this.phase) {
            case PLAN:
               this.tickPlan(var1, var3);
               break;
            case WALK_PICKUP:
               this.tickWalkTo(var1, var3, this.activeTransfer != null ? this.activeTransfer.from : null, ChestSortLogic.Phase.DO_PICKUP, 10);
               break;
            case DO_PICKUP:
               this.tickDoPickup(var1, var3);
               break;
            case WALK_DELIVER:
               this.tickWalkTo(var1, var3, this.activeTransfer != null ? this.activeTransfer.to : null, ChestSortLogic.Phase.DO_DELIVER, 10);
               break;
            case DO_DELIVER:
               this.tickDoDeliver(var1, var3);
               break;
            case WALK_SORT:
               this.tickWalkTo(var1, var3, this.activeSortChest, ChestSortLogic.Phase.DO_SORT, 12);
               break;
            case DO_SORT:
               this.tickDoSort(var1, var3);
            case DONE:
         }
      }
   }

   private void tickPlan(BoryaEntity var1, ServerLevel var2) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var1);
      if (var3.sortSpecificChestPos != null) {
         BlockPos var4 = canonicalChestPos(var2, var3.sortSpecificChestPos);
         if (resolveContainer(var2, var4) != null) {
            this.allChests.add(var4);
            this.sortQueue.add(var4);
         }
      } else {
         BlockPos var5 = var3.sortAnchorPos != null ? var3.sortAnchorPos : var1.blockPosition();
         this.allChests.addAll(findStorageChests(var2, var5, 14));
         if (this.allChests.size() >= 2) {
            this.buildMultiChestTransfers(var2);
         }

         this.sortQueue.addAll(this.allChests);
         this.sortQueue.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1.blockPosition())));
      }

      if (this.allChests.isEmpty()) {
         AddonSpeech.speakExact(var1, "рядом сундуков для сортировки не нашлось!", "вопрос", 8, (String)null, (Vec3)null);
         AddonBoryaState.stopOrder(var1);
         this.phase = ChestSortLogic.Phase.DONE;
      } else {
         this.advanceNextJob(var1);
      }
   }

   private void buildMultiChestTransfers(ServerLevel var1) {
      HashMap var2 = new HashMap();
      HashMap var3 = new HashMap();

      for (BlockPos var5 : this.allChests) {
         Container var6 = resolveContainer(var1, var5);
         if (var6 != null) {
            int[] var7 = new int[8];
            int var8 = 0;

            for (int var9 = 0; var9 < var6.getContainerSize(); var9++) {
               ItemStack var10 = var6.getItem(var9);
               if (var10.isEmpty()) {
                  var8++;
               } else {
                  int var11 = categoryOf(var10);
                  var7[var11] += var10.getCount();
               }
            }

            var2.put(var5, var7);
            var3.put(var5, var8);
         }
      }

      HashMap var13 = new HashMap();
      HashSet var14 = new HashSet();

      for (int var15 = 0; var15 < 8; var15++) {
         BlockPos var17 = null;
         int var19 = 0;

         for (BlockPos var23 : this.allChests) {
            int[] var25 = (int[])var2.get(var23);
            if (var25 != null && var25[var15] > var19 && (!var14.contains(var23) || this.allChests.size() < 4)) {
               var19 = var25[var15];
               var17 = var23;
            }
         }

         if (var17 != null && var19 >= 4) {
            var13.put(var15, var17);
            var14.add(var17);
         }
      }

      HashSet var16 = new HashSet();

      for (BlockPos var20 : this.allChests) {
         int[] var22 = (int[])var2.get(var20);
         if (var22 != null) {
            for (int var24 = 0; var24 < 8; var24++) {
               if (var22[var24] > 0) {
                  BlockPos var26 = (BlockPos)var13.get(var24);
                  if (var26 != null && !var26.equals(var20) && var3.getOrDefault(var26, 0) > 0) {
                     String var12 = var20 + "->" + var26 + ":" + var24;
                     if (var16.add(var12)) {
                        this.transfers.add(new ChestSortLogic.TransferJob(var20, var26, var24));
                        if (this.transfers.size() >= 14) {
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void advanceNextJob(BoryaEntity var1) {
      if (!this.transfers.isEmpty()) {
         this.activeTransfer = this.transfers.remove(0);
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.phase = ChestSortLogic.Phase.WALK_PICKUP;
         AddonBoryaState.setStatus(var1, "Перекладывает вещи по сундукам", Items.CHEST);
      } else if (!this.sortQueue.isEmpty()) {
         this.activeSortChest = this.sortQueue.remove(0);
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.phase = ChestSortLogic.Phase.WALK_SORT;
         AddonBoryaState.setStatus(var1, "Сортирует сундук", Items.CHEST);
      } else {
         this.restoreVisualHand(var1);
         if (this.movedStacks == 0 && this.sortedCount == 0) {
            AddonSpeech.speakExact(var1, "не смог добраться до сундуков, путь перекрыт!", "вопрос", 8, (String)null, (Vec3)null);
         } else {
            String var2;
            if (this.movedStacks > 0) {
               var2 = "готово! навёл идеальный порядок в сундуках, разобрал " + this.sortedCount + " и переложил " + this.movedStacks + " стопок!";
            } else if (this.sortedCount == 1) {
               var2 = "готово! аккуратно рассортировал сундук, теперь красота!";
            } else {
               var2 = "готово! навёл идеальный порядок во всех сундуках, их тут " + this.sortedCount + "!";
            }

            AddonSpeech.speakExact(var1, var2, "радость", 9, "CELEBRATE_HOP", var1.position());
         }

         AddonBoryaState.stopOrder(var1);
         this.phase = ChestSortLogic.Phase.DONE;
      }
   }

   private void tickWalkTo(BoryaEntity var1, ServerLevel var2, BlockPos var3, ChestSortLogic.Phase var4, int var5) {
      if (var3 == null) {
         this.advanceNextJob(var1);
      } else if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.15, 1.55)) {
         var1.stop();
         var1.getNavigation().stop();
         Vec3 var6 = Vec3.atCenterOf(var3);
         var1.getLookControl().setLookAt(var6.x, var6.y, var6.z, 20.0F, 20.0F);
         var1.eyes().смотреть(var6, false);
         boolean var7 = var2.getBlockEntity(var3) instanceof BarrelBlockEntity;
         var2.playSound((Player)null, var3, var7 ? SoundEvents.BARREL_OPEN : SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.55F, 1.05F);
         var1.swing(InteractionHand.MAIN_HAND);
         this.phaseTimer = var5;
         this.phase = var4;
      } else if (++this.approachTicks <= 140) {
         if (this.repathCooldown <= 0) {
            CoreBugFixHooks.navigateToWorkTarget(var1, var2, var3, 1.12);
            this.repathCooldown = var1.isInWater() ? 6 : 10;
         }
      } else {
         var1.stop();
         var1.getNavigation().stop();
         if (!this.carrying.isEmpty() && this.activeTransfer != null) {
            Container var10 = resolveContainer(var2, this.activeTransfer.from);

            for (ItemStack var8 : this.carrying) {
               ItemStack var9 = var10 != null ? AddonBoryaState.insertInto(var10, var8) : var8;
               if (!var9.isEmpty()) {
                  AddonBoryaState.stowOrDrop(var1, var9);
               }
            }

            if (var10 != null) {
               var10.setChanged();
            }

            this.carrying.clear();
         }

         this.restoreVisualHand(var1);
         this.activeTransfer = null;
         this.activeSortChest = null;
         this.advanceNextJob(var1);
      }
   }

   private void tickDoPickup(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeTransfer == null) {
            this.advanceNextJob(var1);
         } else {
            Container var3 = resolveContainer(var2, this.activeTransfer.from);
            Container var4 = resolveContainer(var2, this.activeTransfer.to);
            if (var3 != null && var4 != null) {
               int var5 = countFreeSlots(var4);
               if (var5 <= 0) {
                  this.activeTransfer = null;
                  this.advanceNextJob(var1);
                  return;
               }

               int var6 = Math.min(4, var5);
               this.carrying.clear();

               for (int var7 = 0; var7 < var3.getContainerSize() && this.carrying.size() < var6; var7++) {
                  ItemStack var8 = var3.getItem(var7);
                  if (!var8.isEmpty() && categoryOf(var8) == this.activeTransfer.category) {
                     this.carrying.add(var8.copy());
                     var3.setItem(var7, ItemStack.EMPTY);
                  }
               }

               var3.setChanged();
               boolean var9 = var2.getBlockEntity(this.activeTransfer.from) instanceof BarrelBlockEntity;
               var2.playSound(
                  (Player)null, this.activeTransfer.from, var9 ? SoundEvents.BARREL_CLOSE : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, 1.0F
               );
               if (this.carrying.isEmpty()) {
                  this.activeTransfer = null;
                  this.advanceNextJob(var1);
               } else {
                  if (!this.holdingVisual) {
                     this.savedMainHand = var1.getMainHandItem().copy();
                  }

                  var1.setItemInHand(InteractionHand.MAIN_HAND, this.carrying.get(0).copy());
                  this.holdingVisual = true;
                  AddonBoryaState.of(var1).holdingVisualProp = true;
                  this.approachTicks = 0;
                  this.repathCooldown = 0;
                  this.phase = ChestSortLogic.Phase.WALK_DELIVER;
               }
            } else {
               this.activeTransfer = null;
               this.advanceNextJob(var1);
            }
         }
      }
   }

   private void tickDoDeliver(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeTransfer == null) {
            this.advanceNextJob(var1);
         } else {
            Container var3 = resolveContainer(var2, this.activeTransfer.to);
            Container var4 = resolveContainer(var2, this.activeTransfer.from);

            for (ItemStack var6 : this.carrying) {
               if (!var6.isEmpty()) {
                  ItemStack var7 = var3 != null ? AddonBoryaState.insertInto(var3, var6) : var6;
                  if (var7.getCount() < var6.getCount()) {
                     this.movedStacks++;
                  }

                  if (!var7.isEmpty()) {
                     ItemStack var8 = var4 != null ? AddonBoryaState.insertInto(var4, var7) : var7;
                     if (!var8.isEmpty()) {
                        AddonBoryaState.stowOrDrop(var1, var8);
                     }
                  }
               }
            }

            this.carrying.clear();
            if (var3 != null) {
               var3.setChanged();
            }

            if (var4 != null) {
               var4.setChanged();
            }

            var1.swing(InteractionHand.MAIN_HAND);
            boolean var9 = var2.getBlockEntity(this.activeTransfer.to) instanceof BarrelBlockEntity;
            var2.playSound(
               (Player)null, this.activeTransfer.to, var9 ? SoundEvents.BARREL_CLOSE : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55F, 1.05F
            );
            var2.sendParticles(
               ParticleTypes.HAPPY_VILLAGER,
               this.activeTransfer.to.getX() + 0.5,
               this.activeTransfer.to.getY() + 1.0,
               this.activeTransfer.to.getZ() + 0.5,
               5,
               0.28,
               0.18,
               0.28,
               0.03
            );
            this.restoreVisualHand(var1);
            this.activeTransfer = null;
            this.advanceNextJob(var1);
         }
      }
   }

   private void tickDoSort(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeSortChest != null) {
            Container var3 = resolveContainer(var2, this.activeSortChest);
            if (var3 != null) {
               sortSingleContainer(var3);
               BoryaSmeltHelper.rememberSortedChest(var1, var2, this.activeSortChest, var3);
               this.sortedCount++;
               var1.swing(InteractionHand.MAIN_HAND);
               var2.playSound((Player)null, this.activeSortChest, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55F, 1.12F);
               var2.sendParticles(
                  ParticleTypes.HAPPY_VILLAGER,
                  this.activeSortChest.getX() + 0.5,
                  this.activeSortChest.getY() + 1.0,
                  this.activeSortChest.getZ() + 0.5,
                  8,
                  0.35,
                  0.2,
                  0.35,
                  0.04
               );
            }
         }

         this.activeSortChest = null;
         this.advanceNextJob(var1);
      }
   }

   public static void sortSingleContainer(Container var0) {
      int var1 = var0.getContainerSize();
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var1; var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (!var4.isEmpty()) {
            ItemStack var5 = var4.copy();

            for (ItemStack var7 : var2) {
               if (var5.isEmpty()) {
                  break;
               }

               if (ItemStack.isSameItemSameComponents(var7, var5) && var7.getCount() < var7.getMaxStackSize()) {
                  int var8 = Math.min(var5.getCount(), var7.getMaxStackSize() - var7.getCount());
                  var7.grow(var8);
                  var5.shrink(var8);
               }
            }

            if (!var5.isEmpty()) {
               var2.add(var5);
            }
         }
      }

      var2.sort((var0x, var1x) -> {
         int var2x = categoryOf(var0x);
         int var3x = categoryOf(var1x);
         if (var2x != var3x) {
            return Integer.compare(var2x, var3x);
         }

         String var4x = BuiltInRegistries.ITEM.getKey(var0x.getItem()).toString();
         String var5x = BuiltInRegistries.ITEM.getKey(var1x.getItem()).toString();
         int var6 = var4x.compareTo(var5x);
         if (var6 != 0) {
            return var6;
         }

         int var7x = Integer.compare(var1x.getCount(), var0x.getCount());
         return var7x != 0 ? var7x : Integer.compare(var0x.getDamageValue(), var1x.getDamageValue());
      });

      for (int var9 = 0; var9 < var1; var9++) {
         var0.setItem(var9, var9 < var2.size() ? (ItemStack)var2.get(var9) : ItemStack.EMPTY);
      }

      var0.setChanged();
   }

   public static List<BlockPos> findStorageChests(ServerLevel var0, BlockPos var1, int var2) {
      HashSet var3 = new HashSet();
      ArrayList var4 = new ArrayList();
      if (var0 != null && var1 != null) {
         int var5 = var1.getX() - var2 >> 4;
         int var6 = var1.getX() + var2 >> 4;
         int var7 = var1.getZ() - var2 >> 4;
         int var8 = var1.getZ() + var2 >> 4;
         int var9 = var2 * var2;

         for (int var10 = var5; var10 <= var6; var10++) {
            for (int var11 = var7; var11 <= var8; var11++) {
               LevelChunk var12 = var0.getChunkSource().getChunkNow(var10, var11);
               if (var12 != null) {
                  for (BlockEntity var14 : var12.getBlockEntities().values()) {
                     if (var14 instanceof ChestBlockEntity || var14 instanceof BarrelBlockEntity) {
                        BlockPos var15 = var14.getBlockPos();
                        int var16 = var15.getX() - var1.getX();
                        int var17 = var15.getZ() - var1.getZ();
                        int var18 = Math.abs(var15.getY() - var1.getY());
                        if (var18 <= 3 && var16 * var16 + var17 * var17 <= var9) {
                           BlockPos var19 = canonicalChestPos(var0, var15.immutable());
                           if (!BoryaSmartChestHelper.isChestProtected(var0, var19) && var3.add(var19) && resolveContainer(var0, var19) != null) {
                              var4.add(var19);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var4;
      } else {
         return var4;
      }
   }

   public static BlockPos canonicalChestPos(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         if (var2.getBlock() instanceof ChestBlock && var2.hasProperty(ChestBlock.TYPE)) {
            ChestType var3 = (ChestType)var2.getValue(ChestBlock.TYPE);
            if (var3 != ChestType.SINGLE) {
               Direction var4 = ChestBlock.getConnectedDirection(var2);
               BlockPos var5 = var1.relative(var4);
               if (var5.compareTo(var1) < 0) {
                  return var5.immutable();
               }
            }
         }

         return var1.immutable();
      } else {
         return var1 == null ? BlockPos.ZERO : var1.immutable();
      }
   }

   public static Container resolveContainer(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1) && !BoryaSmartChestHelper.isChestProtected(var0, var1) && !Box.trapped(var0, var1)) {
         BlockState var2 = var0.getBlockState(var1);
         Block var3 = var2.getBlock();
         if (var3 instanceof TrappedChestBlock) {
            return null;
         } else if (var3 instanceof ChestBlock var4) {
            return ChestBlock.getContainer(var4, var2, var0, var1, true);
         } else {
            return var0.getBlockEntity(var1) instanceof BarrelBlockEntity var6 ? var6 : null;
         }
      } else {
         return null;
      }
   }

   private static int countFreeSlots(Container var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         if (var0.getItem(var2).isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   private static BlockPos findStandPosNear(ServerLevel var0, BlockPos var1) {
      for (int var2 = 0; var2 >= -2; var2--) {
         for (Direction var4 : Plane.HORIZONTAL) {
            BlockPos var5 = var1.offset(var4.getStepX(), var2, var4.getStepZ());
            if (!var0.getBlockState(var5).blocksMotion()
               && !var0.getBlockState(var5.above()).blocksMotion()
               && var0.getBlockState(var5.below()).isFaceSturdy(var0, var5.below(), Direction.UP)) {
               return var5.immutable();
            }
         }
      }

      return var1;
   }

   public static int categoryOf(ItemStack var0) {
      Item var1 = var0.getItem();
      if (var1 instanceof SwordItem
         || var1 instanceof ArmorItem
         || var1 instanceof ShieldItem
         || var1 instanceof BowItem
         || var1 instanceof CrossbowItem
         || var1 instanceof TridentItem
         || var0.is(ItemTags.ARROWS)
         || var0.is(Items.TOTEM_OF_UNDYING)) {
         return 0;
      }

      if (!(var1 instanceof PickaxeItem)
         && !(var1 instanceof AxeItem)
         && !(var1 instanceof ShovelItem)
         && !(var1 instanceof HoeItem)
         && !(var1 instanceof ShearsItem)
         && !(var1 instanceof FishingRodItem)
         && !(var1 instanceof FlintAndSteelItem)
         && !(var1 instanceof BucketItem)
         && !var0.is(Items.TORCH)
         && !var0.is(Items.SOUL_TORCH)
         && !var0.is(Items.LANTERN)
         && !var0.is(Items.SOUL_LANTERN)
         && !var0.is(Items.COMPASS)
         && !var0.is(Items.CLOCK)
         && !var0.is(Items.SPYGLASS)
         && !var0.is(Items.LEAD)
         && !var0.is(Items.NAME_TAG)
         && !var0.is(Items.SADDLE)) {
         String var2 = BuiltInRegistries.ITEM.getKey(var1).getPath();
         if (var2.contains("_ore")
            || var2.startsWith("raw_")
            || var2.endsWith("_ingot")
            || var2.endsWith("_nugget")
            || var0.is(Items.COAL)
            || var0.is(Items.CHARCOAL)
            || var0.is(Items.DIAMOND)
            || var0.is(Items.EMERALD)
            || var0.is(Items.REDSTONE)
            || var0.is(Items.LAPIS_LAZULI)
            || var0.is(Items.QUARTZ)
            || var0.is(Items.AMETHYST_SHARD)
            || var0.is(Items.NETHERITE_SCRAP)
            || var0.is(Items.ANCIENT_DEBRIS)
            || var0.is(Items.COAL_BLOCK)
            || var0.is(Items.IRON_BLOCK)
            || var0.is(Items.GOLD_BLOCK)
            || var0.is(Items.DIAMOND_BLOCK)
            || var0.is(Items.EMERALD_BLOCK)
            || var0.is(Items.COPPER_BLOCK)
            || var0.is(Items.REDSTONE_BLOCK)
            || var0.is(Items.LAPIS_BLOCK)
            || var0.is(Items.NETHERITE_BLOCK)) {
            return 2;
         } else if (var0.has(DataComponents.FOOD)
            || var1 instanceof PotionItem
            || var0.is(Items.CAKE)
            || var0.is(Items.SUGAR)
            || var0.is(Items.EGG)) {
            return 3;
         } else if (var0.is(ItemTags.SAPLINGS)
            || var0.is(ItemTags.FLOWERS)
            || var0.is(ItemTags.WOOL)
            || var2.contains("seed")
            || var0.is(Items.WHEAT)
            || var0.is(Items.BONE)
            || var0.is(Items.BONE_MEAL)
            || var0.is(Items.STRING)
            || var0.is(Items.LEATHER)
            || var0.is(Items.FEATHER)
            || var0.is(Items.GUNPOWDER)
            || var0.is(Items.ENDER_PEARL)
            || var0.is(Items.BLAZE_ROD)
            || var0.is(Items.BLAZE_POWDER)
            || var0.is(Items.SLIME_BALL)
            || var0.is(Items.INK_SAC)
            || var0.is(Items.GLOW_INK_SAC)
            || var0.is(Items.HONEYCOMB)
            || var0.is(Items.BAMBOO)
            || var0.is(Items.SUGAR_CANE)
            || var0.is(Items.CACTUS)
            || var0.is(Items.NETHER_WART)
            || var0.is(Items.PHANTOM_MEMBRANE)
            || var0.is(Items.GHAST_TEAR)
            || var0.is(Items.MAGMA_CREAM)) {
            return 4;
         } else if (var0.is(ItemTags.LOGS)
            || var0.is(ItemTags.PLANKS)
            || var0.is(ItemTags.WOODEN_DOORS)
            || var0.is(ItemTags.WOODEN_FENCES)
            || var0.is(ItemTags.WOODEN_STAIRS)
            || var0.is(ItemTags.WOODEN_SLABS)
            || var0.is(ItemTags.WOODEN_TRAPDOORS)
            || var0.is(ItemTags.SIGNS)
            || var0.is(ItemTags.BOATS)
            || var0.is(Items.STICK)
            || var0.is(Items.CRAFTING_TABLE)
            || var0.is(Items.CHEST)
            || var0.is(Items.BARREL)
            || var0.is(Items.LADDER)
            || var0.is(Items.BOOKSHELF)) {
            return 5;
         } else if (!var2.contains("rail")
            && !var2.contains("piston")
            && !var2.contains("minecart")
            && !var2.contains("redstone")
            && !var2.contains("repeater")
            && !var2.contains("comparator")
            && !var2.contains("observer")
            && !var2.contains("hopper")
            && !var2.contains("dropper")
            && !var2.contains("dispenser")
            && !var2.contains("lever")
            && !var2.contains("button")
            && !var2.contains("pressure_plate")
            && !var2.contains("book")
            && !var0.is(Items.PAPER)
            && !var2.contains("map")
            && !var2.contains("dye")
            && !var2.contains("music_disc")) {
            return var1 instanceof BlockItem ? 6 : 7;
         } else {
            return 7;
         }
      } else {
         return 1;
      }
   }

   private enum Phase {
      PLAN,
      WALK_PICKUP,
      DO_PICKUP,
      WALK_DELIVER,
      DO_DELIVER,
      WALK_SORT,
      DO_SORT,
      DONE;
   }

   private record TransferJob(BlockPos from, BlockPos to, int category) {
   }
}
