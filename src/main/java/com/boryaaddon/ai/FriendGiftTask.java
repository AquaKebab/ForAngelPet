package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.core.component.DataComponents;

public final class FriendGiftTask implements Task {
   private FriendGiftTask.Phase phase = FriendGiftTask.Phase.SEARCH_BLOCK;
   private ItemEntity targetDrop = null;
   private BlockPos targetBlock = null;
   private ItemStack realGift = ItemStack.EMPTY;
   private ItemStack savedOffhand = ItemStack.EMPTY;
   private Item heldOffhandItem = null;
   private int timer = 0;
   private int totalTicks = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private boolean finished = false;
   private long nextClaimsScanTick = 0L;

   @Override
   public String name() {
      return "addon_friend_gift";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return this.realGift.isEmpty() ? "ищет подарок для тебя" : "несёт тебе гостинец";
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         if (!AddonSkillsData.has(AddonSkill.FRIEND_GIFT)) {
            return false;
         }

         if (!var1.погиб()
            && !var1.вОбмороке()
            && !var1.isSleeping()
            && !var1.неДоРазговоров()
            && !ElytraFlightHelper.isFlying(var1)
            && !BoryaFollowHelper.isFollowingPlayer(var1)
            && !BoryaFollowHelper.isStayMode(var1)
            && !BoryaPetHelper.isAnyPetSessionActive(var1)
            && !BoryaCookingHelper.isCookingActive(var1)
            && !BoryaSmartChestHelper.isActive(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1, var3.getGameTime())
            && !AddonBoryaState.hasAnyOrder(var1)) {
            AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
            if (!var4.wantToFindGift) {
               return false;
            }

            long var5 = var3.getGameTime();
            if (var5 < this.nextClaimsScanTick) {
               return false;
            }

            this.nextClaimsScanTick = var5 + 30L;
            ServerPlayer var7 = findNearestPlayer(var3, var1, 14.0);
            if (var7 != null && !var7.isSprinting() && !var7.isFallFlying()) {
               boolean var8 = findGiftDrop(var3, var1) != null || findNaturalGiftBlock(var3, var1) != null || hasSpareBagGift(var1.bag());
               if (!var8) {
                  var4.wantToFindGift = false;
                  return false;
               } else {
                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void begin(BoryaEntity var1) {
      ServerLevel var2 = (ServerLevel)var1.level();
      AddonBoryaState.of(var1).wantToFindGift = false;
      this.targetDrop = null;
      this.targetBlock = null;
      this.realGift = ItemStack.EMPTY;
      this.savedOffhand = var1.getOffhandItem().copy();
      this.heldOffhandItem = null;
      this.timer = 0;
      this.totalTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.finished = false;
      ItemEntity var3 = findGiftDrop(var2, var1);
      if (var3 != null) {
         this.targetDrop = var3;
         this.phase = FriendGiftTask.Phase.SEARCH_DROP;
         AddonBoryaState.setStatus(var1, "Ищет подарок для тебя", var3.getItem().getItem());
         var1.eyes().смотреть(var3.position(), false);
      } else {
         BlockPos var4 = findNaturalGiftBlock(var2, var1);
         if (var4 != null) {
            this.targetBlock = var4;
            this.phase = FriendGiftTask.Phase.SEARCH_BLOCK;
            AddonBoryaState.setStatus(var1, "Ищет подарок для тебя", Items.POPPY);
            var1.eyes().смотреть(Vec3.atCenterOf(var4), false);
         } else {
            ItemStack var5 = takeSpareGiftFromBag(var1.bag());
            if (!var5.isEmpty()) {
               this.startDelivery(var1, var5);
            } else {
               this.finished = true;
            }
         }
      }
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         this.totalTicks++;
         if (this.totalTicks > 400) {
            this.finished = true;
         } else {
            if (this.repathCooldown > 0) {
               this.repathCooldown--;
            }

            switch (this.phase) {
               case SEARCH_DROP:
                  this.tickSearchDrop(var1, var3);
                  break;
               case SEARCH_BLOCK:
                  this.tickSearchBlock(var1, var3);
                  break;
               case CROUCH_PICK:
                  this.tickCrouchPick(var1, var3);
                  break;
               case WALK_TO_PLAYER:
                  this.tickWalkToPlayer(var1, var3);
                  break;
               case PRESENT_GIFT:
                  this.tickPresentGift(var1, var3);
            }
         }
      } else {
         this.finished = true;
      }
   }

   private void tickSearchDrop(BoryaEntity var1, ServerLevel var2) {
      if (this.targetDrop != null && this.targetDrop.isAlive() && !this.targetDrop.getItem().isEmpty()) {
         double var3 = var1.distanceToSqr(this.targetDrop);
         if (var3 > 6.5) {
            if (++this.approachTicks > 90) {
               AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.getUUID());
               this.finished = true;
            } else {
               if (this.repathCooldown <= 0) {
                  var1.sendTo(this.targetDrop.blockPosition());
                  this.repathCooldown = 16;
               }

               var1.eyes().смотреть(this.targetDrop.position(), false);
            }
         } else {
            var1.stop();
            var1.присесть(true);
            var1.eyes().разглядывать(this.targetDrop.position(), 25);
            this.timer = 12;
            this.phase = FriendGiftTask.Phase.CROUCH_PICK;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickSearchBlock(BoryaEntity var1, ServerLevel var2) {
      if (this.targetBlock != null && isNaturalGiftBlock(var2.getBlockState(this.targetBlock))) {
         Vec3 var3 = Vec3.atCenterOf(this.targetBlock);
         if (var1.distanceToSqr(var3.x, var3.y, var3.z) > 4.2) {
            if (++this.approachTicks > 95) {
               AddonBoryaState.markBlockUnreachable(var1, this.targetBlock);
               this.finished = true;
            } else {
               if (this.repathCooldown <= 0) {
                  var1.sendTo(this.targetBlock);
                  this.repathCooldown = 14;
               }

               var1.eyes().смотреть(var3, false);
            }
         } else {
            var1.stop();
            var1.присесть(true);
            var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 34.0F, 34.0F);
            var1.eyes().разглядывать(var3, 30);
            var1.eyes().лицоРеплики(9, 2.0F);
            this.timer = 15 + var2.getRandom().nextInt(10);
            this.phase = FriendGiftTask.Phase.CROUCH_PICK;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickCrouchPick(BoryaEntity var1, ServerLevel var2) {
      if (--this.timer <= 0) {
         var1.присесть(false);
         var1.swing(InteractionHand.MAIN_HAND);
         ItemStack var3 = ItemStack.EMPTY;
         if (this.targetDrop != null && this.targetDrop.isAlive() && !this.targetDrop.getItem().isEmpty()) {
            ItemStack var7 = this.targetDrop.getItem();
            var3 = var7.split(1);
            if (var7.isEmpty()) {
               this.targetDrop.discard();
            } else {
               this.targetDrop.setItem(var7);
            }

            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.5F, 1.3F);
            this.targetDrop = null;
         } else if (this.targetBlock != null) {
            BlockState var4 = var2.getBlockState(this.targetBlock);
            var2.sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, var4),
               this.targetBlock.getX() + 0.5,
               this.targetBlock.getY() + 0.45,
               this.targetBlock.getZ() + 0.5,
               8,
               0.22,
               0.18,
               0.22,
               0.05
            );
            if (var4.getBlock() instanceof SweetBerryBushBlock && (Integer)var4.getValue(SweetBerryBushBlock.AGE) >= 2) {
               var3 = new ItemStack(Items.SWEET_BERRIES, 1 + var2.getRandom().nextInt(2));
               var2.setBlock(this.targetBlock, (BlockState)var4.setValue(SweetBerryBushBlock.AGE, 1), 2);
               var2.playSound((Player)null, this.targetBlock, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.85F, 1.0F);
            } else if (CaveVines.hasGlowBerries(var4)) {
               var3 = new ItemStack(Items.GLOW_BERRIES, 1);
               var2.setBlock(this.targetBlock, (BlockState)var4.setValue(CaveVines.BERRIES, false), 2);
               var2.playSound((Player)null, this.targetBlock, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 0.85F, 1.0F);
            } else if (isNaturalGiftBlock(var4)) {
               List var5 = Block.getDrops(var4, var2, this.targetBlock, (BlockEntity)null, var1, ItemStack.EMPTY);
               var2.destroyBlock(this.targetBlock, false, var1);
               if (!var5.isEmpty()) {
                  var3 = ((ItemStack)var5.get(0)).copy();

                  for (int var6 = 1; var6 < var5.size(); var6++) {
                     AddonBoryaState.stowOrDrop(var1, ((ItemStack)var5.get(var6)).copy());
                  }
               }
            }

            this.targetBlock = null;
         }

         if (var3.isEmpty()) {
            this.finished = true;
         } else {
            this.startDelivery(var1, var3);
         }
      }
   }

   private void startDelivery(BoryaEntity var1, ItemStack var2) {
      this.realGift = var2.copy();
      this.savedOffhand = ItemStack.EMPTY;
      this.heldOffhandItem = null;
      var1.показывать(true);
      var1.eyes().лицоРеплики(9, 3.5F);
      AddonBoryaState.setStatus(var1, "Несёт тебе гостинец", this.realGift.getItem());
      this.phase = FriendGiftTask.Phase.WALK_TO_PLAYER;
      this.approachTicks = 0;
      this.repathCooldown = 0;
   }

   private void tickWalkToPlayer(BoryaEntity var1, ServerLevel var2) {
      ServerPlayer var3 = findNearestPlayer(var2, var1, 24.0);
      if (var3 != null && !this.realGift.isEmpty()) {
         var1.eyes().смотреть(var3);
         if (var1.distanceToSqr(var3) > 4.6) {
            if (++this.approachTicks > 105) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(var3.blockPosition());
               this.repathCooldown = 10;
            }
         } else {
            var1.stop();
            var1.присесть(true);
            var1.getLookControl().setLookAt(var3, 36.0F, 36.0F);
            var1.eyes().смотреть(var3);
            var1.eyes().лицоРеплики(9, 3.2F);
            AddonSpeech.speak(var1, AddonSpeech.Group.FRIEND_GIFT, var3.getEyePosition(), true, 160L);
            this.timer = 24;
            this.phase = FriendGiftTask.Phase.PRESENT_GIFT;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickPresentGift(BoryaEntity var1, ServerLevel var2) {
      ServerPlayer var3 = findNearestPlayer(var2, var1, 18.0);
      if (var3 != null) {
         var1.getLookControl().setLookAt(var3, 35.0F, 35.0F);
         var1.eyes().смотреть(var3);
      }

      if (--this.timer <= 0) {
         var1.присесть(false);
         if (var3 != null && !this.realGift.isEmpty()) {
            var1.swing(InteractionHand.OFF_HAND);
            ItemStack var4 = this.realGift.copy();
            this.realGift = ItemStack.EMPTY;
            this.restoreOffhand(var1);
            var1.показывать(false);
            ItemEntity var5 = new ItemEntity(var2, var1.getX(), var1.getEyeY() - 0.15, var1.getZ(), var4);
            Vec3 var6 = var3.position().add(0.0, 0.55, 0.0).subtract(var1.getEyePosition()).normalize().scale(0.24);
            var5.setDeltaMovement(var6.x, Math.max(0.14, var6.y), var6.z);
            var5.setPickUpDelay(6);
            var2.addFreshEntity(var5);
            var2.sendParticles(ParticleTypes.HEART, var1.getX(), var1.getY() + 1.3, var1.getZ(), 5, 0.3, 0.3, 0.3, 0.04);
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.7F, 1.15F);
            AddonSkillsData var7 = AddonSkillsData.get(var2.getServer());
            if (var7 != null) {
               var7.addXp(var2.getServer(), AddonBranch.FRIEND, 2);
            }
         }

         this.finished = true;
      }
   }

   @Override
   public boolean done(BoryaEntity var1) {
      return this.finished
         ? true
         : !var1.isAlive()
            || var1.погиб()
            || var1.вОбмороке()
            || var1.isSleeping()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || BoryaPetHelper.isAnyPetSessionActive(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1);
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.присесть(false);
      var1.показывать(false);
      this.restoreOffhand(var1);
      if (!this.realGift.isEmpty()) {
         AddonBoryaState.stowOrDrop(var1, this.realGift);
         this.realGift = ItemStack.EMPTY;
      }

      var1.stop();
      AddonBoryaState.of(var1).statusText = null;
   }

   private void restoreOffhand(BoryaEntity var1) {
      if (this.heldOffhandItem != null) {
         if (var1.getOffhandItem().is(this.heldOffhandItem)) {
            var1.setItemInHand(InteractionHand.OFF_HAND, this.savedOffhand);
         } else if (!this.savedOffhand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffhand);
         }

         this.savedOffhand = ItemStack.EMPTY;
         this.heldOffhandItem = null;
      }
   }

   private static ItemEntity findGiftDrop(ServerLevel var0, BoryaEntity var1) {
      AABB var2 = var1.getBoundingBox().inflate(14.0, 4.0, 14.0);
      List var3 = var0.getEntitiesOfClass(
         ItemEntity.class,
         var2,
         var1x -> var1x.isAlive()
            && !var1x.getItem().isEmpty()
            && isNiceGiftItem(var1x.getItem())
            && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
      );
      var3.sort(Comparator.comparingDouble(var1::distanceToSqr));
      return var3.isEmpty() ? null : (ItemEntity)var3.get(0);
   }

   private static BlockPos findNaturalGiftBlock(ServerLevel var0, BoryaEntity var1) {
      BlockPos var2 = var1.blockPosition();
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BlockPos var7 : BlockPos.betweenClosed(var2.offset(-14, -3, -14), var2.offset(14, 3, 14))) {
         if (var0.isLoaded(var7) && !AddonBoryaState.isBlockUnreachable(var1, var7)) {
            BlockState var8 = var0.getBlockState(var7);
            if (isNaturalGiftBlock(var8)) {
               double var9 = var7.distSqr(var2);
               if (var9 < var4) {
                  var4 = var9;
                  var3 = var7.immutable();
               }
            }
         }
      }

      return var3;
   }

   private static boolean isNaturalGiftBlock(BlockState var0) {
      Block var1 = var0.getBlock();
      if (var1 == Blocks.DANDELION
         || var1 == Blocks.POPPY
         || var1 == Blocks.BLUE_ORCHID
         || var1 == Blocks.ALLIUM
         || var1 == Blocks.AZURE_BLUET
         || var1 == Blocks.RED_TULIP
         || var1 == Blocks.ORANGE_TULIP
         || var1 == Blocks.WHITE_TULIP
         || var1 == Blocks.PINK_TULIP
         || var1 == Blocks.OXEYE_DAISY
         || var1 == Blocks.CORNFLOWER
         || var1 == Blocks.LILY_OF_THE_VALLEY) {
         return true;
      } else if (var1 instanceof SweetBerryBushBlock) {
         return (Integer)var0.getValue(SweetBerryBushBlock.AGE) >= 2;
      } else {
         return CaveVines.hasGlowBerries(var0) ? true : var1 == Blocks.RED_MUSHROOM || var1 == Blocks.BROWN_MUSHROOM;
      }
   }

   private static boolean hasSpareBagGift(Container var0) {
      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && isSpareShareableFromBag(var3)) {
            return true;
         }
      }

      return false;
   }

   private static ItemStack takeSpareGiftFromBag(Container var0) {
      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && isSpareShareableFromBag(var3)) {
            ItemStack var4 = var3.split(1);
            if (var3.isEmpty()) {
               var0.setItem(var2, ItemStack.EMPTY);
            }

            var0.setChanged();
            return var4;
         }
      }

      return ItemStack.EMPTY;
   }

   private static boolean isSpareShareableFromBag(ItemStack var0) {
      if (var0.is(ItemTags.FLOWERS)) {
         return isNiceGiftItem(var0);
      } else {
         return var0.getCount() < 3 ? false : isNiceGiftItem(var0);
      }
   }

   private static boolean isNiceGiftItem(ItemStack var0) {
      if (var0.is(ItemTags.FLOWERS)) {
         return !var0.is(Items.WITHER_ROSE) && !var0.is(Items.CHERRY_LEAVES) && !var0.is(Items.FLOWERING_AZALEA_LEAVES);
      }

      Item var1 = var0.getItem();
      return var0.has(DataComponents.FOOD) && FriendshipPerks.isSafeGiftFood(var0)
         ? true
         : var1 == Items.APPLE
            || var1 == Items.SWEET_BERRIES
            || var1 == Items.GLOW_BERRIES
            || var1 == Items.RED_MUSHROOM
            || var1 == Items.BROWN_MUSHROOM
            || var1 == Items.COAL
            || var1 == Items.RAW_IRON
            || var1 == Items.RAW_GOLD
            || var1 == Items.LAPIS_LAZULI
            || var1 == Items.AMETHYST_SHARD
            || var1 == Items.EGG
            || var1 == Items.HONEYCOMB
            || var1 == Items.FEATHER;
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      ServerPlayer var4 = null;
      double var5 = var2 * var2;

      for (ServerPlayer var8 : var0.players()) {
         if (!var8.isSpectator() && var8.isAlive() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private enum Phase {
      SEARCH_DROP,
      SEARCH_BLOCK,
      CROUCH_PICK,
      WALK_TO_PLAYER,
      PRESENT_GIFT;
   }
}
