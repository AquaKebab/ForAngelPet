package com.boryaaddon.ai;

import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootParams.Builder;

public final class FishWorkLogic {
   private FishWorkLogic.Phase phase = FishWorkLogic.Phase.FIND_SPOT;
   private FishWorkLogic.StorageAction storageAction = FishWorkLogic.StorageAction.NONE;
   private BlockPos shorePos = null;
   private BlockPos waterPos = null;
   private BlockPos storagePos = null;
   private ItemStack savedMainHand = ItemStack.EMPTY;
   private ItemStack savedOffHand = ItemStack.EMPTY;
   private boolean holdingRodProp = false;
   private Item heldOffCatch = null;
   private int phaseTimer = 0;
   private int waitTicksLeft = 0;
   private int wakeAngleTicks = 0;
   private float wakeAngle = 0.0F;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private double lastWalkDistSq = Double.MAX_VALUE;
   private int noProgressTicks = 0;
   private int catchesDone = 0;
   private int sessionTicks = 0;
   private int idleTicks = 0;
   private int coopMissingPlayerTicks = 0;
   private boolean finished = false;
   private boolean coopMode = false;
   private boolean warnedNoRod = false;
   private boolean warnedNoWater = false;

   public boolean canRun(BoryaEntity var1, boolean var2) {
      if (!(var1.level() instanceof ServerLevel var4)) {
         return false;
      } else if (!var1.погиб()
         && !var1.вОбмороке()
         && !var1.isSleeping()
         && !var1.неДоРазговоров()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && (var2 || !PortalAndDimensionHelper.hasActivePlayerCommand(var1))) {
         if (var2) {
            return AddonSkillsData.has(AddonSkill.FISH_CAST) && AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.FISH);
         }

         if (var4.dimension() != Level.OVERWORLD
            || BoryaFollowHelper.isStayMode(var1)
            || BoryaCookingHelper.isCookingActive(var1)
            || BoryaSmartChestHelper.isActive(var1)) {
            return false;
         }

         if (!AddonSkillsData.has(AddonSkill.FISH_COOP)) {
            return false;
         }

         if (AddonBoryaState.hasAnyOrder(var1)) {
            return false;
         }

         if (var1.switched("ходить за мной")) {
            return false;
         }

         if (var4.getGameTime() < AddonBoryaState.of(var1).nextCoopFishRetryTick) {
            return false;
         }

         if (findRodInBag(var1).isEmpty()) {
            return false;
         }

         ServerPlayer var5 = findNearbyFishingPlayer(var4, var1, 14.0);
         return var5 != null;
      } else {
         return false;
      }
   }

   public void begin(BoryaEntity var1, boolean var2) {
      this.coopMode = !var2;
      this.phase = FishWorkLogic.Phase.FIND_SPOT;
      this.storageAction = FishWorkLogic.StorageAction.NONE;
      this.shorePos = null;
      this.waterPos = null;
      this.storagePos = null;
      this.phaseTimer = 0;
      this.waitTicksLeft = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.catchesDone = 0;
      this.sessionTicks = 0;
      this.idleTicks = 0;
      this.coopMissingPlayerTicks = 0;
      this.finished = false;
      this.warnedNoRod = false;
      this.warnedNoWater = false;
      this.savedMainHand = var1.getMainHandItem().copy();
      this.savedOffHand = var1.getOffhandItem().copy();
      this.holdingRodProp = false;
      this.heldOffCatch = null;
      AddonBoryaState.setStatus(var1, this.coopMode ? "Рыбачит вместе с тобой" : "Рыбачит у воды", Items.FISHING_ROD);
      if (this.coopMode && var1.level() instanceof ServerLevel var4) {
         ServerPlayer var5 = findNearbyFishingPlayer(var4, var1, 14.0);
         AddonSpeech.speak(var1, AddonSpeech.Group.FISH_COOP_JOIN, var5 != null ? var5.getEyePosition() : null, true, 160L);
      }
   }

   public void end(BoryaEntity var1) {
      if (var1.level() instanceof ServerLevel var3) {
         AddonNetworking.broadcastBobber(var3, var1.getId(), false, 0.0, 0.0, 0.0, false);
      }

      this.restoreHands(var1);
      var1.присесть(false);
      var1.показывать(false);
      var1.stop();
      var1.getNavigation().stop();
      this.phase = FishWorkLogic.Phase.FIND_SPOT;
      this.shorePos = null;
      this.waterPos = null;
      this.storagePos = null;
      AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
      var4.holdingVisualProp = false;
      var4.statusText = null;
   }

   public boolean isDone(BoryaEntity var1, boolean var2) {
      if (this.finished) {
         return true;
      }

      if (!var1.isAlive()
         || var1.погиб()
         || var1.вОбмороке()
         || var1.isSleeping()
         || var1.isPassenger()
         || var1.неДоРазговоров()
         || ElytraFlightHelper.isFlying(var1)
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         || !var2 && PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var2 && (!var1.isAlive() || var1.погиб() || var1.isSleeping() || var1.вОбмороке() || var1.isPassenger() || ElytraFlightHelper.isFlying(var1))
            )
          {
            AddonBoryaState.stopOrder(var1);
         }

         return true;
      } else {
         if (var2 && !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.FISH)) {
            return true;
         }

         boolean var3 = this.phase == FishWorkLogic.Phase.SHOW_CATCH
            || this.phase == FishWorkLogic.Phase.WALK_STORAGE
            || this.phase == FishWorkLogic.Phase.STORAGE_WORK;
         if (!var2 || var3 || this.catchesDone < 24 && this.sessionTicks < 9600) {
            if (this.idleTicks >= 35) {
               if (var2) {
                  AddonBoryaState.stopOrder(var1);
               }

               return true;
            } else {
               return false;
            }
         } else {
            AddonBoryaState.stopOrder(var1);
            AddonSpeech.speakExact(var1, "фух, славно порыбачили! весь мешок рыбой пахнет", "радость", 9, (String)null, (Vec3)null);
            return true;
         }
      }
   }

   public void tick(BoryaEntity var1, boolean var2) {
      if (var1.level() instanceof ServerLevel var4) {
         this.sessionTicks++;
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         if (this.coopMode) {
            ServerPlayer var5 = findNearbyFishingPlayer(var4, var1, 18.0);
            if (var5 == null) {
               this.coopMissingPlayerTicks++;
               if (this.coopMissingPlayerTicks > 140) {
                  if (this.phase == FishWorkLogic.Phase.WAIT_BITE || this.phase == FishWorkLogic.Phase.BITE_SPLASH) {
                     var4.playSound((Player)null, var1.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 0.7F, 1.0F);
                  }

                  this.finished = true;
                  return;
               }
            } else {
               this.coopMissingPlayerTicks = 0;
            }
         }

         switch (this.phase) {
            case FIND_SPOT:
               this.tickFindSpot(var1, var4, var2);
               break;
            case WALK_TO_SHORE:
               this.tickWalkToShore(var1, var4);
               break;
            case CAST_ANIM:
               this.tickCastAnim(var1, var4);
               break;
            case WAIT_BITE:
               this.tickWaitBite(var1, var4);
               break;
            case BITE_SPLASH:
               this.tickBiteSplash(var1, var4);
               break;
            case SHOW_CATCH:
               this.tickShowCatch(var1, var4, var2);
               break;
            case WALK_STORAGE:
               this.tickWalkStorage(var1, var4);
               break;
            case STORAGE_WORK:
               this.tickStorageWork(var1, var4);
         }
      }
   }

   private void tickFindSpot(BoryaEntity var1, ServerLevel var2, boolean var3) {
      if (var2.dimension() == Level.NETHER) {
         if (var3) {
            AddonSpeech.speakExact(var1, "в Аду воды нет, тут не порыбачишь!", "вопрос", 8, (String)null, (Vec3)null);
            AddonBoryaState.stopOrder(var1);
         }

         this.finished = true;
      } else {
         if (AddonSkillsData.has(AddonSkill.FISH_STASH) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 14 && hasMainBagFishLoot(var1)) {
            BlockPos var4 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var1.blockPosition(), 16);
            if (var4 != null) {
               this.storageAction = FishWorkLogic.StorageAction.STASH_LOOT;
               this.storagePos = var4;
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.phase = FishWorkLogic.Phase.WALK_STORAGE;
               boolean var9 = var2.getBlockState(var4).getBlock() instanceof BarrelBlock;
               AddonBoryaState.setStatus(
                  var1, var9 ? "Складывает улов в бочку" : "Складывает улов в сундук", var9 ? Items.BARREL : Items.CHEST
               );
               return;
            }
         }

         ItemStack var7 = findRodInBag(var1);
         if (var7.isEmpty()) {
            if (AddonSkillsData.has(AddonSkill.FISH_STASH) && AddonBoryaState.canAddToMainBag(var1.bag(), new ItemStack(Items.FISHING_ROD))) {
               BlockPos var5 = AddonBoryaState.findNearestStoragePosContaining(
                  var1, var2, var1.blockPosition(), 16, var0 -> var0.getItem() instanceof FishingRodItem
               );
               if (var5 != null) {
                  this.storageAction = FishWorkLogic.StorageAction.FETCH_ROD;
                  this.storagePos = var5;
                  this.approachTicks = 0;
                  this.repathCooldown = 0;
                  this.phase = FishWorkLogic.Phase.WALK_STORAGE;
                  AddonBoryaState.setStatus(var1, "Идёт за удочкой", Items.FISHING_ROD);
                  return;
               }
            }

            if (!this.warnedNoRod) {
               this.warnedNoRod = true;
               AddonSpeech.speakExact(var1, "мне нужна удочка в мешке! положи удочку и пойдём рыбачить", "вопрос", 8, (String)null, (Vec3)null);
            }

            if (var3) {
               AddonBoryaState.stopOrder(var1);
            }

            this.finished = true;
         } else if (this.shorePos != null
            && this.waterPos != null
            && isWalkableDrySpot(var2, this.shorePos)
            && isFishableWater(var2, this.waterPos)
            && var1.blockPosition().distSqr(this.shorePos) <= 6.25
            && var1.distanceToSqr(waterSurfacePos(this.waterPos)) <= 42.0) {
            this.holdRod(var1, var7);
            this.beginCast(var1, var2);
         } else {
            if (this.idleTicks > 0 && this.idleTicks % 5 != 0) {
               this.idleTicks++;
               return;
            }

            BlockPos var8 = var1.blockPosition();
            if (this.coopMode) {
               ServerPlayer var6 = findNearbyFishingPlayer(var2, var1, 16.0);
               if (var6 != null) {
                  var8 = var6.blockPosition();
               }
            }

            BlockPos[] var10 = findBestFishingSpot(var2, var1, var8, this.coopMode ? 8 : 16);
            if (var10 == null) {
               this.idleTicks++;
               if (this.coopMode) {
                  AddonBoryaState.of(var1).nextCoopFishRetryTick = var2.getGameTime() + 200L;
                  this.finished = true;
                  return;
               }

               if (!this.warnedNoWater) {
                  this.warnedNoWater = true;
                  AddonSpeech.speakExact(var1, "воды рядом не вижу, отведи меня к речке или озеру!", "вопрос", 8, (String)null, (Vec3)null);
               }

               if (var3 && this.idleTicks >= 15) {
                  AddonBoryaState.stopOrder(var1);
                  this.finished = true;
               }
            } else {
               this.shorePos = var10[0];
               this.waterPos = var10[1];
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.lastWalkDistSq = Double.MAX_VALUE;
               this.noProgressTicks = 0;
               this.idleTicks = 0;
               this.holdRod(var1, var7);
               var1.присесть(false);
               this.phase = FishWorkLogic.Phase.WALK_TO_SHORE;
               AddonBoryaState.setStatus(var1, this.coopMode ? "Идёт рыбачить с тобой" : "Идёт к берегу", Items.FISHING_ROD);
            }
         }
      }
   }

   private void tickWalkToShore(BoryaEntity var1, ServerLevel var2) {
      if (this.shorePos != null && this.waterPos != null && isFishableWater(var2, this.waterPos)) {
         double var3 = this.shorePos.getX() + 0.5 - var1.getX();
         double var5 = this.shorePos.getZ() + 0.5 - var1.getZ();
         double var7 = var3 * var3 + var5 * var5;
         double var9 = Math.abs(this.shorePos.getY() - var1.getY());
         if (var7 <= 2.2 && var9 <= 1.5) {
            var1.stop();
            var1.getNavigation().stop();
            this.beginCast(var1, var2);
            return;
         }

         if (var7 + 0.2 < this.lastWalkDistSq) {
            this.lastWalkDistSq = var7;
            this.noProgressTicks = 0;
         } else {
            this.noProgressTicks++;
         }

         if (++this.approachTicks <= 130 && this.noProgressTicks <= 55) {
            if (this.repathCooldown <= 0) {
               CoreBugFixHooks.navigateToWorkTarget(var1, var2, this.shorePos, 1.15);
               this.repathCooldown = 10;
            }

            var1.eyes().смотреть(Vec3.atCenterOf(this.waterPos), false);
         } else {
            AddonBoryaState.markBlockUnreachable(var1, this.shorePos);
            this.shorePos = null;
            this.waterPos = null;
            this.lastWalkDistSq = Double.MAX_VALUE;
            this.noProgressTicks = 0;
            var1.stop();
            var1.getNavigation().stop();
            this.phase = FishWorkLogic.Phase.FIND_SPOT;
         }
      } else {
         this.shorePos = null;
         this.waterPos = null;
         this.lastWalkDistSq = Double.MAX_VALUE;
         this.noProgressTicks = 0;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void beginCast(BoryaEntity var1, ServerLevel var2) {
      var1.stop();
      var1.getNavigation().stop();
      Vec3 var3 = waterSurfacePos(this.waterPos);
      var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
      var1.eyes().смотреть(var3, false);
      this.phaseTimer = 16;
      this.phase = FishWorkLogic.Phase.CAST_ANIM;
   }

   private void tickCastAnim(BoryaEntity var1, ServerLevel var2) {
      if (this.waterPos != null && isFishableWater(var2, this.waterPos)) {
         Vec3 var3 = waterSurfacePos(this.waterPos);
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            var1.присесть(false);
            var1.swing(InteractionHand.MAIN_HAND);
            var2.playSound(
               (Player)null, var1.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.75F, 0.9F + var2.getRandom().nextFloat() * 0.2F
            );
            var2.sendParticles(ParticleTypes.SPLASH, var3.x, var3.y + 0.05, var3.z, 8, 0.18, 0.08, 0.18, 0.05);
            AddonNetworking.broadcastBobber(var2, var1.getId(), true, var3.x, var3.y, var3.z, false);
            ItemStack var4 = findRodInBag(var1);
            this.waitTicksLeft = this.computeWaitTicks(var2, var4, this.waterPos);
            this.wakeAngle = var2.getRandom().nextFloat() * (float) (Math.PI * 2);
            this.wakeAngleTicks = 0;
            this.phase = FishWorkLogic.Phase.WAIT_BITE;
            AddonBoryaState.setStatus(var1, this.coopMode ? "Рыбачит рядом" : "Ждёт поклёвку", Items.FISHING_ROD);
         }
      } else {
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickWaitBite(BoryaEntity var1, ServerLevel var2) {
      if (this.waterPos != null
         && isFishableWater(var2, this.waterPos)
         && !findRodInBag(var1).isEmpty()
         && var1.distanceToSqr(waterSurfacePos(this.waterPos)) <= 49.0) {
         Vec3 var3 = waterSurfacePos(this.waterPos);
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 30.0F, 30.0F);
         var1.eyes().смотреть(var3, false);
         if (this.sessionTicks % 20 == 0) {
            AddonNetworking.broadcastBobber(var2, var1.getId(), true, var3.x, var3.y, var3.z, false);
         }

         if (this.waitTicksLeft <= 35 && this.waitTicksLeft > 0) {
            if (this.waitTicksLeft == 35) {
               var1.eyes().лицоРеплики(3, 2.5F);
            }

            this.wakeAngleTicks++;
            float var4 = this.waitTicksLeft / 35.0F;
            float var5 = 0.25F + var4 * 1.45F;
            float var6 = this.wakeAngle + (1.0F - var4) * 0.55F;
            double var7 = var3.x + Math.cos(var6) * var5;
            double var9 = var3.z + Math.sin(var6) * var5;
            if (this.waitTicksLeft % 3 == 0) {
               var2.sendParticles(ParticleTypes.FISHING, var7, var3.y + 0.04, var9, 2, 0.06, 0.02, 0.06, 0.01);
            }
         }

         if (--this.waitTicksLeft <= 0) {
            AddonNetworking.broadcastBobber(var2, var1.getId(), true, var3.x, var3.y, var3.z, true);
            var2.playSound(
               (Player)null, this.waterPos, SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.NEUTRAL, 0.85F, 1.0F + (var2.getRandom().nextFloat() - 0.5F) * 0.2F
            );
            var2.sendParticles(ParticleTypes.SPLASH, var3.x, var3.y + 0.08, var3.z, 18, 0.28, 0.12, 0.28, 0.1);
            var2.sendParticles(ParticleTypes.BUBBLE_POP, var3.x, var3.y + 0.05, var3.z, 6, 0.22, 0.08, 0.22, 0.04);
            var1.eyes().лицоРеплики(6, 2.2F);
            this.phaseTimer = 11;
            this.phase = FishWorkLogic.Phase.BITE_SPLASH;
         }
      } else {
         AddonNetworking.broadcastBobber(var2, var1.getId(), false, 0.0, 0.0, 0.0, false);
         var1.присесть(false);
         this.shorePos = null;
         this.waterPos = null;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickBiteSplash(BoryaEntity var1, ServerLevel var2) {
      if (this.waterPos != null && isFishableWater(var2, this.waterPos) && !findRodInBag(var1).isEmpty()) {
         Vec3 var3 = waterSurfacePos(this.waterPos).add(0.0, -0.16, 0.0);
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            AddonNetworking.broadcastBobber(var2, var1.getId(), false, 0.0, 0.0, 0.0, false);
            var1.присесть(false);
            var1.swing(InteractionHand.MAIN_HAND);
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 0.8F, 1.05F);
            this.performCatch(var1, var2);
            this.phaseTimer = 42;
            this.phase = FishWorkLogic.Phase.SHOW_CATCH;
         }
      } else {
         AddonNetworking.broadcastBobber(var2, var1.getId(), false, 0.0, 0.0, 0.0, false);
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickShowCatch(BoryaEntity var1, ServerLevel var2, boolean var3) {
      ServerPlayer var4 = findNearestPlayer(var2, var1, 14.0);
      if (var4 != null) {
         var1.getLookControl().setLookAt(var4, 30.0F, 30.0F);
         var1.eyes().смотреть(var4);
      }

      if (--this.phaseTimer <= 0) {
         var1.показывать(false);
         this.restoreOffHand(var1);
         if (var3 && this.catchesDone >= 24 && AddonSkillsData.has(AddonSkill.FISH_STASH)) {
            BlockPos var5 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var1.blockPosition(), 16);
            if (var5 != null) {
               this.storageAction = FishWorkLogic.StorageAction.STASH_LOOT;
               this.storagePos = var5;
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.phase = FishWorkLogic.Phase.WALK_STORAGE;
               return;
            }
         }

         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickWalkStorage(BoryaEntity var1, ServerLevel var2) {
      if (this.storagePos != null && AddonBoryaState.resolveStorageContainer(var2, this.storagePos) != null) {
         Vec3 var3 = Vec3.atCenterOf(this.storagePos);
         if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, this.storagePos, 2.35, 1.8)) {
            var1.stop();
            var1.getNavigation().stop();
            var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
            boolean var4 = var2.getBlockState(this.storagePos).getBlock() instanceof BarrelBlock;
            var2.playSound((Player)null, this.storagePos, var4 ? SoundEvents.BARREL_OPEN : SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.6F, 1.0F);
            this.phaseTimer = 14;
            this.phase = FishWorkLogic.Phase.STORAGE_WORK;
         } else if (++this.approachTicks > 110) {
            AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
            this.storagePos = null;
            var1.stop();
            var1.getNavigation().stop();
            this.phase = FishWorkLogic.Phase.FIND_SPOT;
         } else if (this.repathCooldown <= 0) {
            CoreBugFixHooks.navigateToWorkTarget(var1, var2, this.storagePos, 1.12);
            this.repathCooldown = 12;
         }
      } else {
         this.storagePos = null;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickStorageWork(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         if (this.storagePos != null) {
            Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.storagePos);
            if (var3 != null) {
               boolean var4 = var2.getBlockState(this.storagePos).getBlock() instanceof BarrelBlock;
               var1.swing(InteractionHand.MAIN_HAND);
               if (this.storageAction == FishWorkLogic.StorageAction.FETCH_ROD) {
                  int var5 = AddonBoryaState.pullMatchingFromContainer(var1, var3, var0 -> var0.getItem() instanceof FishingRodItem, 1);
                  if (var5 > 0) {
                     AddonSpeech.speakExact(var1, "взял запасную удочку, возвращаюсь к воде!", "радость", 9, (String)null, (Vec3)null);
                  } else {
                     AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
                     AddonSpeech.speakExact(var1, "мешок забит, некуда положить удочку!", "вопрос", 8, (String)null, (Vec3)null);
                     if (!this.coopMode) {
                        AddonBoryaState.stopOrder(var1);
                     }

                     this.finished = true;
                  }
               } else if (this.storageAction == FishWorkLogic.StorageAction.STASH_LOOT) {
                  int var6 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, FishWorkLogic::isFishLoot, 0);
                  if (var6 > 0) {
                     AddonSpeech.speakExact(
                        var1, var4 ? "сложил улов в бочку, порядок!" : "сложил улов в сундук, порядок!", "спокойно", 9, (String)null, (Vec3)null
                     );
                  } else {
                     AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
                  }
               }

               var2.playSound((Player)null, this.storagePos, var4 ? SoundEvents.BARREL_CLOSE : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.6F, 1.0F);
            }
         }

         this.storagePos = null;
         this.storageAction = FishWorkLogic.StorageAction.NONE;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void performCatch(BoryaEntity var1, ServerLevel var2) {
      ItemStack var3 = findRodInBag(var1);
      if (!var3.isEmpty()) {
         RandomSource var4 = var2.getRandom();
         int var5 = getEnchantLevel(var2, var3, Enchantments.LUCK_OF_THE_SEA);
         int var6 = getEnchantLevel(var2, var3, Enchantments.UNBREAKING);
         int var7 = getEnchantLevel(var2, var3, Enchantments.MENDING);
         boolean var8 = isOpenWater(var2, this.waterPos);
         float var9 = var8 ? 0.05F + var5 * 0.022F + (AddonSkillsData.has(AddonSkill.FISH_TREASURE) ? 0.06F : 0.0F) : 0.0F;
         float var10 = Math.max(0.01F, 0.1F - var5 * 0.02F - (AddonSkillsData.has(AddonSkill.FISH_TREASURE) ? 0.04F : 0.0F));
         float var11 = var4.nextFloat();
         ResourceKey var12 = BuiltInLootTables.FISHING_FISH;
         String var13;
         if (var11 < var9) {
            var13 = "treasure";
            var12 = BuiltInLootTables.FISHING_TREASURE;
         } else if (var11 < var9 + var10) {
            var13 = "junk";
            var12 = BuiltInLootTables.FISHING_JUNK;
         } else {
            var13 = "fish";
            var12 = BuiltInLootTables.FISHING_FISH;
         }

         LootParams var14 = new Builder(var2)
            .withParameter(LootContextParams.ORIGIN, waterSurfacePos(this.waterPos))
            .withParameter(LootContextParams.TOOL, var3)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, var1)
            .withLuck(var5 + (AddonSkillsData.has(AddonSkill.FISH_MASTER) ? 1.0F : 0.0F))
            .create(LootContextParamSets.FISHING);
         LootTable var15 = var2.getServer().reloadableRegistries().getLootTable(var12);
         ObjectArrayList var16 = var15.getRandomItems(var14);
         ItemStack var17 = var16.isEmpty() ? new ItemStack(Items.COD) : ((ItemStack)var16.get(0)).copy();
         boolean var18 = false;
         if (AddonSkillsData.has(AddonSkill.FISH_COOK) && isNearLitCampfire(var2, var1.blockPosition(), 12)) {
            if (var17.is(Items.COD)) {
               var17 = new ItemStack(Items.COOKED_COD, var17.getCount());
               var18 = true;
            } else if (var17.is(Items.SALMON)) {
               var17 = new ItemStack(Items.COOKED_SALMON, var17.getCount());
               var18 = true;
            }
         }

         boolean var19 = false;
         if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
            if ("fish".equals(var13) && var4.nextFloat() < 0.25F) {
               var17.grow(1);
               var19 = true;
            }

            if (var8 && "treasure".equals(var13) && var4.nextFloat() < 0.14F) {
               Item var21 = switch (var4.nextInt(3)) {
                  case 0 -> Items.PRISMARINE_SHARD;
                  case 1 -> Items.PRISMARINE_CRYSTALS;
                  default -> Items.WET_SPONGE;
               };
               AddonBoryaState.stowOrDrop(var1, new ItemStack(var21, var21 == Items.WET_SPONGE ? 1 : 1 + var4.nextInt(2)));
            }
         }

         Vec3 var32 = waterSurfacePos(this.waterPos);
         Vec3 var33 = var1.getEyePosition();

         for (int var22 = 1; var22 <= 5; var22++) {
            double var23 = var22 / 6.0;
            double var25 = Mth.lerp(var23, var32.x, var33.x);
            double var27 = Mth.lerp(var23, var32.y, var33.y) + Math.sin(var23 * Math.PI) * 1.1;
            double var29 = Mth.lerp(var23, var32.z, var33.z);
            var2.sendParticles(ParticleTypes.SPLASH, var25, var27, var29, 3, 0.08, 0.08, 0.08, 0.02);
         }

         var2.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, var17), var33.x, var33.y, var33.z, 8, 0.22, 0.22, 0.22, 0.07);
         if (var18) {
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.8F, 1.1F);
            var2.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, var1.getX(), var1.getY() + 1.1, var1.getZ(), 4, 0.18, 0.15, 0.18, 0.02);
         }

         boolean var34 = false;
         if (var18) {
            ServerPlayer var35 = findNearestPlayer(var2, var1, 8.0);
            if (var35 != null
               && var35.isAlive()
               && !var35.isCreative()
               && !var35.isSpectator()
               && var35.getFoodData().getFoodLevel() <= 15
               && var17.getCount() >= 1) {
               ItemStack var24 = var17.split(1);
               if (!var35.getInventory().add(var24)) {
                  var35.drop(var24, false);
               }

               var2.playSound((Player)null, var35.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
               AddonSpeech.speakExact(var1, "держи горячую рыбку прямо с костра!", "радость", 9, (String)null, var35.getEyePosition());
               var34 = true;
            }
         }

         Item var36 = var17.isEmpty() ? Items.COOKED_COD : var17.getItem();
         this.holdOffCatch(var1, new ItemStack(var36));
         if (!var17.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, var17.copy());
         }

         boolean var37 = AddonSkillsData.has(AddonSkill.FISH_TREASURE) && var4.nextFloat() < 0.35F || var6 > 0 && var4.nextInt(var6 + 1) > 0;
         if (var7 > 0 && var3.isDamaged()) {
            var3.setDamageValue(Math.max(0, var3.getDamageValue() - 2));
         } else if (!var37 && var3.isDamageableItem()) {
            var3.setDamageValue(var3.getDamageValue() + 1);
            if (var3.getDamageValue() >= var3.getMaxDamage()) {
               var3.shrink(1);
               this.restoreHands(var1);
               var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.8F, 1.0F);
               AddonSpeech.speakExact(var1, "ой, удочка сломалась!", "испуг", 6, (String)null, (Vec3)null);
            }
         }

         var1.bag().setChanged();
         int var38 = "treasure".equals(var13) ? 6 : ("junk".equals(var13) ? 2 : 4);
         if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
            var38 = Math.max(var38 + 1, Math.round(var38 * 1.3F));
         }

         AddonSkillsData var26 = AddonSkillsData.get(var2.getServer());
         if (var26 != null) {
            var26.addXp(var2.getServer(), AddonBranch.FISH, var38);
         }

         this.catchesDone++;
         if (!var34) {
            if ("treasure".equals(var13)) {
               var2.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var1.getX(), var1.getY() + 1.2, var1.getZ(), 10, 0.35, 0.35, 0.35, 0.08);
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_TREASURE, (Vec3)null, true, 220L);
            } else if ("junk".equals(var13)) {
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_JUNK, (Vec3)null, false, 360L);
            } else if (var19) {
               AddonSpeech.speakExact(var1, "ОГО! сразу две рыбины на один крючок!", "радость", 6, "CELEBRATE_HOP", (Vec3)null);
            } else if (var4.nextFloat() < 0.38F) {
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_BORYA_CATCH, (Vec3)null, false, 340L);
            } else {
               var1.eyes().лицоРеплики(9, 2.2F);
            }
         }
      }
   }

   private int computeWaitTicks(ServerLevel var1, ItemStack var2, BlockPos var3) {
      RandomSource var4 = var1.getRandom();
      int var5 = getEnchantLevel(var1, var2, Enchantments.LURE);
      int var6 = 300 + var4.nextInt(260) - var5 * 45;
      if (AddonSkillsData.has(AddonSkill.FISH_QUICK)) {
         var6 = Math.round(var6 * 0.82F);
      }

      if (var1.isRainingAt(var3.above())) {
         var6 = Math.round(var6 * 0.88F);
      }

      if (isOpenWater(var1, var3)) {
         var6 = Math.round(var6 * 0.95F);
      }

      return Mth.clamp(var6, 150, 620);
   }

   private void holdRod(BoryaEntity var1, ItemStack var2) {
      if (var2 != var1.getMainHandItem()) {
         if (!this.holdingRodProp) {
            this.savedMainHand = var1.getMainHandItem().copy();
         }

         this.holdingRodProp = true;
         AddonBoryaState.of(var1).holdingVisualProp = true;
         var1.setItemInHand(InteractionHand.MAIN_HAND, var2.copy());
      }
   }

   private void holdOffCatch(BoryaEntity var1, ItemStack var2) {
      var1.показывать(true);
   }

   private void restoreOffHand(BoryaEntity var1) {
      if (this.heldOffCatch != null) {
         if (var1.getOffhandItem().is(this.heldOffCatch)) {
            var1.setItemInHand(InteractionHand.OFF_HAND, this.savedOffHand);
         } else if (!this.savedOffHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffHand.copy());
         }

         this.savedOffHand = ItemStack.EMPTY;
         this.heldOffCatch = null;
      }
   }

   private void restoreHands(BoryaEntity var1) {
      if (this.holdingRodProp) {
         if (var1.getMainHandItem().getItem() instanceof FishingRodItem) {
            var1.setItemInHand(InteractionHand.MAIN_HAND, this.savedMainHand);
         } else if (!this.savedMainHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.copy());
         }

         this.savedMainHand = ItemStack.EMPTY;
         this.holdingRodProp = false;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }

      this.restoreOffHand(var1);
   }

   private static BlockPos[] findBestFishingSpot(ServerLevel var0, BoryaEntity var1, BlockPos var2, int var3) {
      BlockPos var4 = null;
      BlockPos var5 = null;
      double var6 = Double.MAX_VALUE;
      int var8 = 0;

      for (int var9 = -var3; var9 <= var3; var9 += 2) {
         for (int var10 = -var3; var10 <= var3; var10 += 2) {
            for (int var11 = -3; var11 <= 2; var11++) {
               BlockPos var12 = var2.offset(var9, var11, var10);
               if (isFishableWater(var0, var12)) {
                  boolean var13 = !var0.getFluidState(var12.offset(3, 0, 0)).is(FluidTags.WATER)
                     || !var0.getFluidState(var12.offset(-3, 0, 0)).is(FluidTags.WATER)
                     || !var0.getFluidState(var12.offset(0, 0, 3)).is(FluidTags.WATER)
                     || !var0.getFluidState(var12.offset(0, 0, -3)).is(FluidTags.WATER)
                     || !var0.getFluidState(var12.offset(2, 1, 2)).is(FluidTags.WATER)
                     || !var0.getFluidState(var12.offset(-2, 1, -2)).is(FluidTags.WATER);
                  if (var13) {
                     BlockPos var14 = findShoreForWater(var0, var1, var12);
                     var8++;
                     if (var14 != null) {
                        boolean var15 = isOpenWater(var0, var12);
                        double var16 = Math.sqrt(var14.distSqr(var2)) - (var15 ? 6.5 : 0.0);
                        if (var16 < var6) {
                           var6 = var16;
                           var4 = var14;
                           var5 = var12.immutable();
                        }
                     }

                     if (var8 >= 80 && var4 != null) {
                        return new BlockPos[]{var4, var5};
                     }
                     break;
                  }
               }
            }
         }
      }

      return var4 != null ? new BlockPos[]{var4, var5} : null;
   }

   private static BlockPos findShoreForWater(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -4; var6 <= 4; var6++) {
         for (int var7 = -4; var7 <= 4; var7++) {
            int var8 = var6 * var6 + var7 * var7;
            if (var8 >= 4 && var8 <= 17) {
               for (int var9 = 0; var9 <= 2; var9++) {
                  BlockPos var10 = var2.offset(var6, var9, var7);
                  if (!AddonBoryaState.isBlockUnreachable(var1, var10) && isWalkableDrySpot(var0, var10)) {
                     double var11 = var10.distSqr(var1.blockPosition());
                     if (var11 < var4) {
                        var4 = var11;
                        var3 = var10.immutable();
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static boolean isWalkableDrySpot(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      }

      if (var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.below()).isEmpty()) {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (!var2.getCollisionShape(var0, var1).isEmpty()) {
            return false;
         } else if (!var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else if (var4.getCollisionShape(var0, var1.below()).isEmpty()) {
            return false;
         } else {
            return !var4.is(BlockTags.FENCES) && !var4.is(BlockTags.WALLS) && !var4.is(BlockTags.FENCE_GATES)
               ? !var4.is(Blocks.CACTUS)
                  && !var4.is(Blocks.MAGMA_BLOCK)
                  && !var4.is(Blocks.CAMPFIRE)
                  && !var4.is(Blocks.SOUL_CAMPFIRE)
               : false;
         }
      } else {
         return false;
      }
   }

   public static boolean isFishableWater(Level var0, BlockPos var1) {
      return var0.isLoaded(var1)
         && var0.getFluidState(var1).is(FluidTags.WATER)
         && var0.getBlockState(var1.above()).isAir()
         && var0.getBlockState(var1.above(2)).isAir();
   }

   public static boolean isOpenWater(Level var0, BlockPos var1) {
      for (int var2 = -2; var2 <= 2; var2++) {
         for (int var3 = -2; var3 <= 2; var3++) {
            BlockPos var4 = var1.offset(var2, 0, var3);
            if (!var0.isLoaded(var4)) {
               return false;
            }

            if (!var0.getFluidState(var4).is(FluidTags.WATER)) {
               return false;
            }

            if (!var0.getFluidState(var4.below()).is(FluidTags.WATER)) {
               return false;
            }

            if (!var0.getBlockState(var4.above()).isAir()) {
               return false;
            }
         }
      }

      return true;
   }

   private static Vec3 waterSurfacePos(BlockPos var0) {
      return new Vec3(var0.getX() + 0.5, var0.getY() + 0.9, var0.getZ() + 0.5);
   }

   public static ItemStack findRodInBag(BoryaEntity var0) {
      Container var1 = var0.bag();
      ItemStack var2 = ItemStack.EMPTY;

      for (int var3 = 0; var3 < var1.getContainerSize(); var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (!var4.isEmpty() && var4.getItem() instanceof FishingRodItem && (var2.isEmpty() || var4.isEnchanted())) {
            var2 = var4;
         }
      }

      if (var2.isEmpty() && !AddonBoryaState.of(var0).holdingVisualProp) {
         ItemStack var5 = var0.getMainHandItem();
         if (!var5.isEmpty() && var5.getItem() instanceof FishingRodItem) {
            var2 = var5;
         }
      }

      return var2;
   }

   private static int getEnchantLevel(ServerLevel var0, ItemStack var1, ResourceKey<Enchantment> var2) {
      if (var1.isEmpty()) {
         return 0;
      }

      Optional var3 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(var2);
      return var3.<Integer>map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var1)).orElse(0);
   }

   private static boolean isNearLitCampfire(ServerLevel var0, BlockPos var1, int var2) {
      for (BlockPos var4 : BlockPos.betweenClosed(var1.offset(-var2, -3, -var2), var1.offset(var2, 3, var2))) {
         if (var0.isLoaded(var4)) {
            BlockState var5 = var0.getBlockState(var4);
            if ((var5.is(Blocks.CAMPFIRE) || var5.is(Blocks.SOUL_CAMPFIRE))
               && var5.hasProperty(CampfireBlock.LIT)
               && (Boolean)var5.getValue(CampfireBlock.LIT)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasMainBagFishLoot(BoryaEntity var0) {
      Container var1 = var0.bag();
      int var2 = AddonBoryaState.mainBagLimit(var1);

      for (int var3 = 0; var3 < var2; var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (!var4.isEmpty() && isFishLoot(var4)) {
            return true;
         }
      }

      return false;
   }

   private static ServerPlayer findNearbyFishingPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      ServerPlayer var6 = null;

      for (ServerPlayer var8 : var0.players()) {
         if (var8.isAlive() && !var8.isSpectator() && var8.fishing != null && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var4) {
               var4 = var9;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      ServerPlayer var6 = null;

      for (ServerPlayer var8 : var0.players()) {
         if (var8.isAlive() && !var8.isSpectator() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.distanceToSqr(var1);
            if (var9 < var4) {
               var4 = var9;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   public static boolean isFishLoot(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      }

      Item var1 = var0.getItem();
      return var1 instanceof FishingRodItem
         ? false
         : var1 == Items.COD
            || var1 == Items.COOKED_COD
            || var1 == Items.SALMON
            || var1 == Items.COOKED_SALMON
            || var1 == Items.TROPICAL_FISH
            || var1 == Items.PUFFERFISH
            || var1 == Items.NAUTILUS_SHELL
            || var1 == Items.SADDLE
            || var1 == Items.NAME_TAG
            || var1 == Items.LILY_PAD
            || var1 == Items.BOWL
            || var1 == Items.LEATHER
            || var1 == Items.LEATHER_BOOTS
            || var1 == Items.ROTTEN_FLESH
            || var1 == Items.STRING
            || var1 == Items.INK_SAC
            || var1 == Items.TRIPWIRE_HOOK
            || var1 == Items.BAMBOO
            || var1 == Items.BONE
            || var1 == Items.ENCHANTED_BOOK
            || var1 == Items.PRISMARINE_SHARD
            || var1 == Items.PRISMARINE_CRYSTALS
            || var1 == Items.WET_SPONGE;
   }

   private enum Phase {
      FIND_SPOT,
      WALK_TO_SHORE,
      CAST_ANIM,
      WAIT_BITE,
      BITE_SPLASH,
      SHOW_CATCH,
      WALK_STORAGE,
      STORAGE_WORK;
   }

   private enum StorageAction {
      NONE,
      FETCH_ROD,
      STASH_LOOT;
   }
}
