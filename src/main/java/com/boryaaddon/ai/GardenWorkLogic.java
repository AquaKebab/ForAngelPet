package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Direction.Plane;

public final class GardenWorkLogic {
   private GardenWorkLogic.ActionType action = GardenWorkLogic.ActionType.NONE;
   private GardenWorkLogic.Phase phase = GardenWorkLogic.Phase.FIND;
   private BlockPos orderOrigin = null;
   private BlockPos targetPos = null;
   private BlockPos standPos = null;
   private ItemEntity targetDrop = null;
   private GardenWorkLogic.FetchKind fetchKind = GardenWorkLogic.FetchKind.SEEDS;
   private Block pendingReplantBlock = null;
   private Item pendingReplantSeed = null;
   private Item experimentItem = null;
   private ItemStack savedMainHand = ItemStack.EMPTY;
   private Item heldPropItem = null;
   private ItemStack savedOffHand = ItemStack.EMPTY;
   private Item heldOffPropItem = null;
   private int phaseTimer = 0;
   private int idleTicks = 0;
   private int sessionTicks = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private int actionsDone = 0;
   private int tilledThisSession = 0;
   private int experimentsThisSession = 0;
   private int experimentCooldown = 0;
   private boolean fetchedOnceThisIdle = false;
   private int bonemealBudget = 0;
   private int bonemealReserve = 1;
   private int bonemealUsedThisSession = 0;
   private boolean warnedBonemealReserve = false;
   private boolean warnedDryFarmland = false;
   private final Set<BlockPos> plantedThisSession = new HashSet<>();
   private final Set<BlockPos> bonemealedThisSession = new HashSet<>();

   public boolean canRun(BoryaEntity var1, boolean var2) {
      if (!var2) {
         return false;
      } else if (!(var1.level() instanceof ServerLevel)) {
         return false;
      } else {
         return var1.isAlive()
               && !var1.погиб()
               && !var1.вОбмороке()
               && !var1.isSleeping()
               && !var1.isPassenger()
               && !var1.неДоРазговоров()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? AddonSkillsData.has(AddonSkill.GARDEN_HARVEST) && AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.GARDEN)
            : false;
      }
   }

   public void begin(BoryaEntity var1, boolean var2) {
      this.action = GardenWorkLogic.ActionType.NONE;
      this.phase = GardenWorkLogic.Phase.FIND;
      this.orderOrigin = var1.blockPosition().immutable();
      this.targetPos = null;
      this.standPos = null;
      this.targetDrop = null;
      this.pendingReplantBlock = null;
      this.pendingReplantSeed = null;
      this.experimentItem = null;
      this.phaseTimer = 0;
      this.idleTicks = 0;
      this.sessionTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.actionsDone = 0;
      this.tilledThisSession = 0;
      this.experimentsThisSession = 0;
      this.experimentCooldown = 0;
      this.fetchedOnceThisIdle = false;
      int var3 = countBoneMealInBag(var1);
      this.bonemealBudget = Math.min(8, var3 / 2);
      this.bonemealReserve = Math.max(1, var3 - this.bonemealBudget);
      this.bonemealUsedThisSession = 0;
      this.warnedBonemealReserve = false;
      this.warnedDryFarmland = false;
      this.plantedThisSession.clear();
      this.bonemealedThisSession.clear();
      this.savedMainHand = var1.getMainHandItem().copy();
      this.heldPropItem = null;
      this.savedOffHand = var1.getOffhandItem().copy();
      this.heldOffPropItem = null;
      if (var2) {
         AddonBoryaState.setStatus(var1, "Работает в огороде", Items.IRON_HOE);
      }
   }

   public void end(BoryaEntity var1) {
      this.restoreHand(var1);
      var1.присесть(false);
      var1.крадётся(false);
      var1.setSprinting(false);
      var1.показывать(false);
      AddonBoryaState.of(var1).nextAutoGardenMs = System.currentTimeMillis() + 300000L;
      this.action = GardenWorkLogic.ActionType.NONE;
      this.phase = GardenWorkLogic.Phase.FIND;
      this.orderOrigin = null;
      this.targetPos = null;
      this.standPos = null;
      this.targetDrop = null;
      this.pendingReplantBlock = null;
      this.pendingReplantSeed = null;
      this.experimentItem = null;
      this.plantedThisSession.clear();
      this.bonemealedThisSession.clear();
      var1.stop();
      var1.getNavigation().stop();
      AddonBoryaState.of(var1).statusText = null;
   }

   public boolean isDone(BoryaEntity var1, boolean var2) {
      if (var1.isAlive()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.isSleeping()
         && !var1.isPassenger()
         && !var1.неДоРазговоров()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var2 && !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.GARDEN)) {
            return true;
         } else if (this.actionsDone >= 80 || this.sessionTicks >= 4200) {
            AddonBoryaState.stopOrder(var1);
            AddonSpeech.speakExact(var1, "фух, славно поработал на грядках! пойду передохну", "радость", 9, (String)null, (Vec3)null);
            return true;
         } else if (this.idleTicks >= 24) {
            AddonBoryaState.stopOrder(var1);
            String var3 = this.actionsDone > 0 ? "всё, с огородом разобрался! порядок" : "глянул грядки, пока делать нечего";
            AddonSpeech.speakExact(var1, var3, "радость", 9, (String)null, (Vec3)null);
            return true;
         } else {
            return false;
         }
      } else {
         if (var2 && (!var1.isAlive() || var1.погиб() || var1.isSleeping() || var1.вОбмороке() || var1.isPassenger() || ElytraFlightHelper.isFlying(var1))
            )
          {
            AddonBoryaState.stopOrder(var1);
         }

         return true;
      }
   }

   public void tick(BoryaEntity var1, boolean var2) {
      if (var1.level() instanceof ServerLevel var4) {
         this.sessionTicks++;
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         if (this.experimentCooldown > 0) {
            this.experimentCooldown--;
         }

         if (isStandingOnFarmland(var1, var4)) {
            var1.setSprinting(false);
         }

         switch (this.phase) {
            case FIND:
               this.tickFind(var1, var4);
               break;
            case APPROACH:
               this.tickApproach(var1, var4);
               break;
            case CROUCH_WORK:
               this.tickCrouchWork(var1, var4);
               break;
            case EXP_POKE_WAIT:
               this.tickExperimentPokeWait(var1, var4);
               break;
            case EXP_SAD_SIGH:
               this.tickExperimentSadSigh(var1, var4);
               break;
            case REPLANT_WAIT:
               this.tickReplantWait(var1, var4);
               break;
            case PAUSE:
               this.tickPause(var1, var4);
         }
      }
   }

   private int masteryStage(ServerLevel var1) {
      if (AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN)) {
         return 3;
      } else {
         AddonSkillsData var2 = AddonSkillsData.get(var1.getServer());
         int var3 = var2 != null ? var2.plantedCount : 0;
         if (var3 >= 60) {
            return 3;
         } else if (var3 >= 25) {
            return 2;
         } else {
            return var3 >= 8 ? 1 : 0;
         }
      }
   }

   private void tickFind(BoryaEntity var1, ServerLevel var2) {
      if (this.findNextWork(var1, var2, 15, false)) {
         this.idleTicks = 0;
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.showPropForAction(var1);
         if (this.isWithinWorkReach(var1)) {
            this.beginWorkAtTarget(var1, var2);
         } else {
            var1.присесть(false);
            this.phase = GardenWorkLogic.Phase.APPROACH;
            Vec3 var3 = this.currentLookVec();
            if (var3 != null) {
               var1.eyes().смотреть(var3, false);
            }
         }
      } else {
         var1.присесть(false);
         var1.показывать(false);
         var1.setSprinting(false);
         this.idleTicks++;
      }
   }

   private void tickApproach(BoryaEntity var1, ServerLevel var2) {
      if (!this.isCurrentTargetValid(var2, var1)) {
         this.resetToFind(var1, false);
      } else {
         Vec3 var3 = this.currentLookVec();
         if (var3 == null) {
            this.resetToFind(var1, false);
         } else if (!this.isWithinWorkReach(var1)) {
            this.approachTicks++;
            if (this.approachTicks > 100) {
               if (this.targetDrop != null) {
                  AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.getUUID());
               } else if (this.targetPos != null) {
                  AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
               }

               var1.крадётся(false);
               var1.stop();
               var1.getNavigation().stop();
               this.resetToFind(var1, true);
            } else {
               BlockPos var4 = this.targetDrop != null ? this.targetDrop.blockPosition() : (this.standPos != null ? this.standPos : this.workSurfacePos());
               if (var4 != null && this.repathCooldown <= 0) {
                  if (this.action != GardenWorkLogic.ActionType.STASH && this.action != GardenWorkLogic.ActionType.FETCH_SUPPLIES) {
                     CoreBugFixHooks.navigateToWorkTarget(var1, var2, var4, 1.12);
                  } else {
                     CoreBugFixHooks.navigateToWorkTarget(var1, var2, this.targetPos != null ? this.targetPos : var4, 1.12);
                  }

                  this.repathCooldown = 12;
               }

               var1.eyes().смотреть(var3, false);
            }
         } else {
            this.beginWorkAtTarget(var1, var2);
         }
      }
   }

   private void beginWorkAtTarget(BoryaEntity var1, ServerLevel var2) {
      var1.крадётся(false);
      var1.setSprinting(false);
      var1.stop();
      var1.getNavigation().stop();
      Vec3 var3 = this.currentLookVec();
      if (var3 != null) {
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
         var1.eyes().разглядывать(var3, 24);
      }

      if (this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT) {
         var1.присесть(true);
         var1.eyes().лицоРеплики(8, 3.0F);
         this.speakExperimentThought(var1, this.experimentItem);
         this.experimentsThisSession++;
         this.phaseTimer = 22 + var2.getRandom().nextInt(10);
         this.phase = GardenWorkLogic.Phase.CROUCH_WORK;
      } else {
         if (this.action != GardenWorkLogic.ActionType.PLANT_EMPTY
            && this.action != GardenWorkLogic.ActionType.HARVEST_CROP
            && this.action != GardenWorkLogic.ActionType.BONEMEAL
            && this.action != GardenWorkLogic.ActionType.TILL
            && this.action != GardenWorkLogic.ActionType.PICKUP_DROP) {
            var1.присесть(false);
         } else {
            var1.присесть(true);
         }

         int var4 = this.masteryStage(var2);
         if (this.action != GardenWorkLogic.ActionType.FETCH_SUPPLIES && this.action != GardenWorkLogic.ActionType.STASH) {
            int var6 = switch (var4) {
               case 0 -> 14 + var2.getRandom().nextInt(6);
               case 1 -> 8 + var2.getRandom().nextInt(4);
               case 2 -> 4 + var2.getRandom().nextInt(2);
               default -> 2;
            };
            this.phaseTimer = AddonSkillsData.has(AddonSkill.GARDEN_AUTO) ? Math.max(2, var6 * 2 / 3) : var6;
            this.phase = GardenWorkLogic.Phase.CROUCH_WORK;
         } else {
            var2.playSound((Player)null, this.targetPos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.55F, 1.0F);
            this.phaseTimer = 14;
            this.phase = GardenWorkLogic.Phase.CROUCH_WORK;
         }
      }
   }

   private void tickCrouchWork(BoryaEntity var1, ServerLevel var2) {
      if (!this.isCurrentTargetValid(var2)) {
         this.resetToFind(var1, false);
      } else {
         Vec3 var3 = this.currentLookVec();
         if (var3 != null) {
            var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
         }

         if (--this.phaseTimer <= 0) {
            if (this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT) {
               var1.swing(InteractionHand.OFF_HAND);
               var2.playSound((Player)null, this.targetPos.above(), SoundEvents.GRAVEL_STEP, SoundSource.BLOCKS, 0.7F, 0.85F);
               var2.sendParticles(
                  new BlockParticleOption(ParticleTypes.BLOCK, Blocks.FARMLAND.defaultBlockState()),
                  this.targetPos.getX() + 0.5,
                  this.targetPos.getY() + 1.05,
                  this.targetPos.getZ() + 0.5,
                  8,
                  0.18,
                  0.08,
                  0.18,
                  0.04
               );
               if (var3 != null) {
                  var1.eyes().разглядывать(var3, 30);
               }

               this.phaseTimer = 24;
               this.phase = GardenWorkLogic.Phase.EXP_POKE_WAIT;
            } else {
               int var4 = this.masteryStage(var2);
               boolean var5 = this.action == GardenWorkLogic.ActionType.PLANT_EMPTY || this.action == GardenWorkLogic.ActionType.BONEMEAL;
               var1.swing(var5 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
               boolean var6 = false;
               switch (this.action) {
                  case HARVEST_CROP:
                     var6 = this.performHarvestCrop(var1, var2);
                     break;
                  case HARVEST_SPECIAL:
                     this.performHarvestSpecial(var1, var2);
                     break;
                  case PLANT_EMPTY:
                     this.performPlantEmpty(var1, var2);
                  case EXPERIMENT_PLANT:
                  default:
                     break;
                  case BONEMEAL:
                     this.performBoneMeal(var1, var2);
                     break;
                  case TILL:
                     var6 = this.performTill(var1, var2);
                     break;
                  case PICKUP_DROP:
                     this.performPickupDrop(var1, var2);
                     break;
                  case FETCH_SUPPLIES:
                     this.performFetchSupplies(var1, var2);
                     break;
                  case STASH:
                     this.performStash(var1, var2);
               }

               if (this.action != GardenWorkLogic.ActionType.FETCH_SUPPLIES && this.action != GardenWorkLogic.ActionType.STASH) {
                  this.actionsDone++;
               }

               if (var6 && this.pendingReplantBlock != null && this.pendingReplantSeed != null) {
                  this.holdOffProp(var1, new ItemStack(this.pendingReplantSeed));
                  var1.показывать(true);

                  this.phaseTimer = switch (var4) {
                     case 0 -> 10;
                     case 1 -> 6;
                     case 2 -> 3;
                     default -> 2;
                  };
                  this.phase = GardenWorkLogic.Phase.REPLANT_WAIT;
               } else {
                  this.finishTileAndChain(var1, var2, var4);
               }
            }
         }
      }
   }

   private void tickReplantWait(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null && this.pendingReplantBlock != null && this.pendingReplantSeed != null) {
         BlockPos var3 = this.action == GardenWorkLogic.ActionType.TILL ? this.targetPos.above() : this.targetPos;
         Vec3 var4 = Vec3.atCenterOf(var3);
         var1.getLookControl().setLookAt(var4.x, var4.y - 0.1, var4.z, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            BlockState var5 = var2.getBlockState(var3.below());
            boolean var6 = this.pendingReplantBlock == Blocks.NETHER_WART
               ? var5.is(Blocks.SOUL_SAND)
               : var5.is(Blocks.FARMLAND);
            if (var2.getBlockState(var3).isAir()
               && var6
               && AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> var1x.is(this.pendingReplantSeed), 0)) {
               var1.swing(InteractionHand.OFF_HAND);
               var2.setBlock(var3, this.pendingReplantBlock.defaultBlockState(), 3);
               this.plantedThisSession.add(var3.immutable());
               var2.sendParticles(
                  new BlockParticleOption(ParticleTypes.BLOCK, var5),
                  var3.getX() + 0.5,
                  var3.getY() + 0.08,
                  var3.getZ() + 0.5,
                  5,
                  0.16,
                  0.04,
                  0.16,
                  0.02
               );
               var2.playSound((Player)null, var3, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.7F, 1.04F);
               this.onSeedPlanted(var1, var2, this.pendingReplantSeed, var3);
            }

            this.pendingReplantBlock = null;
            this.pendingReplantSeed = null;
            this.finishTileAndChain(var1, var2, this.masteryStage(var2));
         }
      } else {
         this.finishTileAndChain(var1, var2, this.masteryStage(var2));
      }
   }

   private void finishTileAndChain(BoryaEntity var1, ServerLevel var2, int var3) {
      if (this.findNextWork(var1, var2, 3, true)) {
         this.idleTicks = 0;
         this.approachTicks = 0;
         this.showPropForAction(var1);
         this.beginWorkAtTarget(var1, var2);
      } else {
         var1.присесть(false);
         var1.показывать(false);
         this.restoreOffHand(var1);
         if (this.actionsDone > 0 && this.actionsDone % 10 == 0 && var2.getRandom().nextFloat() < 0.55F) {
            ServerPlayer var4 = findNearestPlayer(var2, var1);
            if (var4 != null) {
               var1.eyes().смотреть(var4);
               var1.getLookControl().setLookAt(var4, 20.0F, 20.0F);
               var1.eyes().лицоРеплики(9, 2.0F);
            }

            if (var2.getRandom().nextFloat() < 0.55F) {
               AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_WORK_CHATTER, (Vec3)null, false, 420L);
            }

            this.phaseTimer = 14;
         } else {
            this.phaseTimer = var3 >= 2 ? 2 : 5;
         }

         this.action = GardenWorkLogic.ActionType.NONE;
         this.targetPos = null;
         this.standPos = null;
         this.targetDrop = null;
         this.phase = GardenWorkLogic.Phase.PAUSE;
      }
   }

   private void tickPause(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         this.phase = GardenWorkLogic.Phase.FIND;
      }
   }

   private void tickExperimentPokeWait(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null) {
         Vec3 var3 = Vec3.atCenterOf(this.targetPos);
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 25.0F, 25.0F);
      }

      if (--this.phaseTimer <= 0) {
         var1.показывать(false);
         AddonSkillsData var5 = AddonSkillsData.get(var2.getServer());
         if (var5 != null && this.experimentItem != null) {
            var5.recordFailedPlantItem(BuiltInRegistries.ITEM.getKey(this.experimentItem).toString());
         }

         var1.eyes().лицоРеплики(12, 3.8F);
         AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_EXP_FAIL_SAD, this.targetPos != null ? Vec3.atCenterOf(this.targetPos) : null, true, 140L);
         var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.55F, 0.72F);
         ServerPlayer var4 = findNearestPlayer(var2, var1);
         if (var4 != null) {
            var1.eyes().смотреть(var4);
         }

         awardXp(var2, 1);
         this.experimentItem = null;
         this.experimentCooldown = 220;
         this.phaseTimer = 28;
         this.phase = GardenWorkLogic.Phase.EXP_SAD_SIGH;
      }
   }

   private void tickExperimentSadSigh(BoryaEntity var1, ServerLevel var2) {
      if (--this.phaseTimer <= 0) {
         var1.присесть(false);
         this.restoreHand(var1);
         this.resetToFind(var1, true);
      }
   }

   private void resetToFind(BoryaEntity var1, boolean var2) {
      if (var2) {
         var1.присесть(false);
         var1.показывать(false);
      }

      var1.крадётся(false);
      this.action = GardenWorkLogic.ActionType.NONE;
      this.targetPos = null;
      this.standPos = null;
      this.targetDrop = null;
      this.pendingReplantBlock = null;
      this.pendingReplantSeed = null;
      this.experimentItem = null;
      this.phase = GardenWorkLogic.Phase.FIND;
   }

   private boolean isWithinWorkReach(BoryaEntity var1) {
      if (this.targetDrop != null) {
         return var1.distanceToSqr(this.targetDrop) <= 5.2;
      }

      BlockPos var2 = this.workSurfacePos();
      if (var2 == null) {
         return false;
      }

      if ((this.action == GardenWorkLogic.ActionType.STASH || this.action == GardenWorkLogic.ActionType.FETCH_SUPPLIES)
         && this.targetPos != null
         && var1.level() instanceof ServerLevel var13) {
         return CoreBugFixHooks.hasDirectBlockReach(var1, var13, this.targetPos, 2.35, 1.8);
      }

      double var3 = var1.getX() - (var2.getX() + 0.5);
      double var5 = var1.getY() - var2.getY();
      double var7 = var1.getZ() - (var2.getZ() + 0.5);
      double var9 = var3 * var3 + var7 * var7;
      double var11 = this.action != GardenWorkLogic.ActionType.STASH && this.action != GardenWorkLogic.ActionType.FETCH_SUPPLIES ? 6.5 : 7.0;
      return var9 <= var11 && Math.abs(var5) <= 1.8;
   }

   private BlockPos workSurfacePos() {
      if (this.targetPos == null) {
         return null;
      }

      boolean var1 = this.action == GardenWorkLogic.ActionType.PLANT_EMPTY
         || this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT
         || this.action == GardenWorkLogic.ActionType.TILL;
      return var1 ? this.targetPos.above() : this.targetPos;
   }

   private Vec3 currentLookVec() {
      if (this.targetDrop != null) {
         return this.targetDrop.position();
      }

      if (this.targetPos == null) {
         return null;
      }

      boolean var1 = this.action == GardenWorkLogic.ActionType.PLANT_EMPTY
         || this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT
         || this.action == GardenWorkLogic.ActionType.TILL;
      return var1
         ? new Vec3(this.targetPos.getX() + 0.5, this.targetPos.getY() + 0.95, this.targetPos.getZ() + 0.5)
         : Vec3.atCenterOf(this.targetPos);
   }

   private BlockPos computeBestStandPos(ServerLevel var1, BoryaEntity var2, BlockPos var3, boolean var4) {
      BlockPos var5 = var4 ? var3.above() : var3;
      BlockPos var6 = null;
      double var7 = Double.MAX_VALUE;
      BlockPos var9 = var2.blockPosition();

      for (int var10 = -2; var10 <= 2; var10++) {
         for (int var11 = -2; var11 <= 2; var11++) {
            if (var10 * var10 + var11 * var11 <= 5) {
               for (int var12 = -1; var12 <= 1; var12++) {
                  BlockPos var13 = var5.offset(var10, var12, var11);
                  if (isWalkableSpot(var1, var13)) {
                     double var14 = Math.sqrt(var13.distSqr(var9));
                     boolean var16 = var1.getBlockState(var13.below()).is(Blocks.FARMLAND);
                     if (!var16) {
                        var14 -= 8.0;
                     }

                     if (var13.equals(var5)) {
                        var14 += 3.0;
                     }

                     if (var13.getY() != var9.getY()) {
                        var14 += 2.2;
                     }

                     if (var14 < var7) {
                        var7 = var14;
                        var6 = var13.immutable();
                     }
                  }
               }
            }
         }
      }

      return var6 != null ? var6 : var5;
   }

   private static boolean isWalkableSpot(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      } else {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (!var2.getCollisionShape(var0, var1).isEmpty()) {
            return false;
         } else if (!var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else if (var4.getCollisionShape(var0, var1.below()).isEmpty()) {
            return false;
         } else if (var4.is(BlockTags.FENCES) || var4.is(BlockTags.WALLS) || var4.is(BlockTags.FENCE_GATES)) {
            return false;
         } else {
            return var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.below()).isEmpty()
               ? !var4.is(Blocks.CACTUS) && !var4.is(Blocks.SWEET_BERRY_BUSH) && !var4.is(Blocks.MAGMA_BLOCK)
               : false;
         }
      }
   }

   private void showPropForAction(BoryaEntity var1) {
      this.restoreHand(var1);
      var1.показывать(false);
      switch (this.action) {
         case HARVEST_CROP:
         case HARVEST_SPECIAL:
         case TILL:
            ItemStack var2 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.getItem() instanceof HoeItem, 0);
            if (!var2.isEmpty()) {
               this.holdProp(var1, var2.copy());
            }
            break;
         case PLANT_EMPTY:
            Item var3;
            if (this.targetPos != null && var1.level() instanceof ServerLevel var5) {
               var3 = pickBestSeedForPos(var1, var5, this.targetPos);
            } else {
               var3 = null;
            }

            Item var6 = var3;
            if (var6 == null) {
               ItemStack var7 = AddonBoryaState.findInBagOrChest(var1, GardenWorkLogic::isPlantableSeed, 0);
               if (!var7.isEmpty()) {
                  var6 = var7.getItem();
               }
            }

            if (var6 != null) {
               this.holdOffProp(var1, new ItemStack(var6));
               var1.показывать(true);
            }
            break;
         case EXPERIMENT_PLANT:
            if (this.experimentItem != null) {
               this.holdOffProp(var1, new ItemStack(this.experimentItem));
               var1.показывать(true);
            }
            break;
         case BONEMEAL:
            this.holdOffProp(var1, new ItemStack(Items.BONE_MEAL));
            var1.показывать(true);
      }
   }

   private void holdProp(BoryaEntity var1, ItemStack var2) {
      if (this.heldPropItem == null) {
         this.savedMainHand = var1.getMainHandItem().copy();
      }

      this.heldPropItem = var2.getItem();
      AddonBoryaState.of(var1).holdingVisualProp = true;
      var1.setItemInHand(InteractionHand.MAIN_HAND, var2);
   }

   private void holdOffProp(BoryaEntity var1, ItemStack var2) {
   }

   private void restoreOffHand(BoryaEntity var1) {
      if (this.heldOffPropItem != null) {
         if (var1.getOffhandItem().is(this.heldOffPropItem)) {
            var1.setItemInHand(InteractionHand.OFF_HAND, this.savedOffHand);
         } else if (!this.savedOffHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffHand.copy());
         }

         this.savedOffHand = ItemStack.EMPTY;
         this.heldOffPropItem = null;
      }
   }

   private void restoreHand(BoryaEntity var1) {
      if (this.heldPropItem != null) {
         if (var1.getMainHandItem().is(this.heldPropItem)) {
            var1.setItemInHand(InteractionHand.MAIN_HAND, this.savedMainHand);
         } else if (!this.savedMainHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.copy());
         }

         this.savedMainHand = ItemStack.EMPTY;
         this.heldPropItem = null;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }

      this.restoreOffHand(var1);
   }

   private boolean isCurrentTargetValid(ServerLevel var1) {
      return this.isCurrentTargetValid(var1, (BoryaEntity)null);
   }

   private boolean isCurrentTargetValid(ServerLevel var1, BoryaEntity var2) {
      if (this.action == GardenWorkLogic.ActionType.NONE) {
         return false;
      }

      if (this.action == GardenWorkLogic.ActionType.PICKUP_DROP) {
         return this.targetDrop != null && this.targetDrop.isAlive() && !this.targetDrop.getItem().isEmpty();
      }

      if (this.targetPos != null && var1.isLoaded(this.targetPos)) {
         BlockState var3 = var1.getBlockState(this.targetPos);

         return switch (this.action) {
            case HARVEST_CROP -> isMatureCrop(var3);
            case HARVEST_SPECIAL -> isMatureSpecial(var1, this.targetPos, var3);
            case PLANT_EMPTY -> isPlantableSoilTile(var1, this.targetPos, var3);
            case EXPERIMENT_PLANT -> isHydratedFarmland(var1, this.targetPos, var3) && var1.getBlockState(this.targetPos.above()).isAir();
            case BONEMEAL -> this.canSpendMoreBoneMeal(var2) && this.isEligibleForSmartBonemeal(var1, this.targetPos, var3);
            case TILL -> isTillableNearGarden(var1, this.targetPos, var3, this.orderOrigin);
            default -> false;
            case FETCH_SUPPLIES, STASH -> AddonBoryaState.resolveStorageContainer(var1, this.targetPos) != null;
         };
      } else {
         return false;
      }
   }

   private boolean findNextWork(BoryaEntity var1, ServerLevel var2, int var3, boolean var4) {
      BlockPos var5 = var1.blockPosition();
      if (!var4 && AddonSkillsData.has(AddonSkill.GARDEN_AUTO) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 12 && hasMainBagGardenProduce(var1)) {
         BlockPos var6 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var5, 16);
         if (var6 != null && !AddonBoryaState.isBlockUnreachable(var1, var6)) {
            this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.STASH, var6, false, "Складывает урожай в сундук", Items.CHEST);
            return true;
         }
      }

      double var42 = var4 ? 2.6 : Math.min(var3, 14);
      AABB var8 = var1.getBoundingBox().inflate(var42, 2.5, var42);
      List var9 = var2.getEntitiesOfClass(
         ItemEntity.class,
         var8,
         var1x -> var1x.isAlive()
            && !var1x.getItem().isEmpty()
            && isGardenDrop(var1x.getItem())
            && AddonBoryaState.canAddToMainBag(var1.bag(), var1x.getItem())
            && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
      );
      var9.sort(Comparator.comparingDouble(var1::distanceToSqr));
      if (var9.isEmpty() || !var4 && !(var1.distanceToSqr((Entity)var9.get(0)) <= 20.0)) {
         boolean var10 = AddonSkillsData.has(AddonSkill.GARDEN_HARVEST);
         boolean var11 = AddonSkillsData.has(AddonSkill.GARDEN_BERRIES);
         boolean var12 = !AddonBoryaState.findInBagOrChest(var1, GardenWorkLogic::isPlantableSeed, 0).isEmpty();
         boolean var13 = !AddonBoryaState.findInBagOrChest(var1, var0 -> var0.is(Items.NETHER_WART), 0).isEmpty();
         boolean var14 = this.canSpendMoreBoneMeal(var1);
         boolean var15 = !this.findHoeInHandOrBag(var1).isEmpty();
         Item var16 = !var4 && this.experimentsThisSession < 1 && this.experimentCooldown <= 0 ? this.pickUntestedFunnyItem(var1, var2) : null;
         boolean var17 = AddonSkillsData.has(AddonSkill.GARDEN_REPLANT);
         boolean var18 = AddonSkillsData.has(AddonSkill.GARDEN_BONEMEAL);
         boolean var19 = this.tilledThisSession < 20 && AddonSkillsData.has(AddonSkill.GARDEN_TILL);
         GardenWorkLogic.ActionType var20 = GardenWorkLogic.ActionType.NONE;
         BlockPos var21 = null;
         double var22 = Double.MAX_VALUE;
         boolean var24 = false;
         boolean var25 = false;
         boolean var26 = false;
         BlockPos var27 = null;
         int var28 = var4 ? 1 : 3;

         for (BlockPos var30 : BlockPos.betweenClosed(var5.offset(-var3, -var28, -var3), var5.offset(var3, var28, var3))) {
            if (var2.isLoaded(var30)) {
               BlockState var31 = var2.getBlockState(var30);
               if (!var31.isAir() && !AddonBoryaState.isBlockUnreachable(var1, var30)) {
                  double var32 = var30.getX() + 0.5 - var1.getX();
                  double var34 = var30.getZ() + 0.5 - var1.getZ();
                  double var36 = Math.hypot(var32, var34);
                  if (!var4 || !(var36 > 2.45)) {
                     if (var17 && var31.is(Blocks.FARMLAND) && var2.getBlockState(var30.above()).isAir()) {
                        if (isHydratedFarmland(var2, var30, var31) && hasLightForCrop(var2, var30.above())) {
                           var24 = true;
                           if (var12 && pickBestSeedForPos(var1, var2, var30) != null) {
                              double var54 = var36 - 0.8;
                              if (var54 < var22) {
                                 var22 = var54;
                                 var20 = GardenWorkLogic.ActionType.PLANT_EMPTY;
                                 var21 = var30.immutable();
                              }
                           } else if (var16 != null) {
                              double var53 = var36 + 1.0;
                              if (var53 < var22) {
                                 var22 = var53;
                                 var20 = GardenWorkLogic.ActionType.EXPERIMENT_PLANT;
                                 var21 = var30.immutable();
                              }
                           }
                        } else if (var27 == null && var12) {
                           var27 = var30.immutable();
                        }
                     } else if (var17 && var13 && isPlantableSoulSand(var2, var30, var31)) {
                        double var52 = var36 - 0.8;
                        if (var52 < var22) {
                           var22 = var52;
                           var20 = GardenWorkLogic.ActionType.PLANT_EMPTY;
                           var21 = var30.immutable();
                        }
                     } else if (var10 && isMatureCrop(var31)) {
                        double var51 = var36 - 1.2;
                        if (var51 < var22) {
                           var22 = var51;
                           var20 = GardenWorkLogic.ActionType.HARVEST_CROP;
                           var21 = var30.immutable();
                        }
                     } else if (var11 && isMatureSpecial(var2, var30, var31)) {
                        double var50 = var36 - 0.5;
                        if (var50 < var22) {
                           var22 = var50;
                           var20 = GardenWorkLogic.ActionType.HARVEST_SPECIAL;
                           var21 = var30.immutable();
                        }
                     } else if (var19 && isTillableNearGarden(var2, var30, var31, this.orderOrigin)) {
                        var26 = true;
                        if (var15 && var12) {
                           int var49 = waterChebyshevDistance(var2, var30);
                           int var39 = countAdjacentFarmland(var2, var30);
                           double var55 = var36 + 2.4 + (var49 > 0 ? var49 * 0.35 : 0.0) - var39 * 0.45;
                           if (var55 < var22) {
                              var22 = var55;
                              var20 = GardenWorkLogic.ActionType.TILL;
                              var21 = var30.immutable();
                           }
                        }
                     } else if (var18 && this.isEligibleForSmartBonemeal(var2, var30, var31)) {
                        var25 = true;
                        if (var14) {
                           double var38 = isHalfGrownCrop(var31) ? -3.0 : 0.0;
                           double var40 = var36 + 7.0 + var38;
                           if (var40 < var22) {
                              var22 = var40;
                              var20 = GardenWorkLogic.ActionType.BONEMEAL;
                              var21 = var30.immutable();
                           }
                        }
                     }
                  }
               }
            }
         }

         if (!var4
            && var20 == GardenWorkLogic.ActionType.PLANT_EMPTY
            && var16 != null
            && var21 != null
            && var2.getBlockState(var21).is(Blocks.FARMLAND)) {
            int var43 = this.masteryStage(var2);
            float var48 = var43 == 0 ? 0.3F : (var43 == 1 ? 0.1F : 0.0F);
            if (var2.getRandom().nextFloat() < var48) {
               var20 = GardenWorkLogic.ActionType.EXPERIMENT_PLANT;
            }
         }

         if (var20 != GardenWorkLogic.ActionType.NONE && var21 != null) {
            this.fetchedOnceThisIdle = false;
            switch (var20) {
               case HARVEST_CROP:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.HARVEST_CROP, var21, false, "Собирает урожай", Items.WHEAT);
                  break;
               case HARVEST_SPECIAL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.HARVEST_SPECIAL, var21, false, "Собирает ягоды и плоды", Items.SWEET_BERRIES);
                  break;
               case PLANT_EMPTY:
                  Item var47 = pickBestSeedForPos(var1, var2, var21);
                  this.assignBlockWork(
                     var2,
                     var1,
                     GardenWorkLogic.ActionType.PLANT_EMPTY,
                     var21,
                     true,
                     this.masteryStage(var2) >= 3 ? "Быстро засевает грядки" : "Засевает грядки",
                     var47 != null ? var47 : Items.WHEAT_SEEDS
                  );
                  break;
               case EXPERIMENT_PLANT:
                  this.experimentItem = var16;
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.EXPERIMENT_PLANT, var21, true, "Пробует посадить предмет", var16);
                  break;
               case BONEMEAL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.BONEMEAL, var21, false, "Бережно удобряет посевы", Items.BONE_MEAL);
                  break;
               case TILL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.TILL, var21, true, "Вспахивает грядки у воды", Items.IRON_HOE);
            }

            return true;
         } else {
            if (var4) {
               return false;
            }

            if (var27 != null && !this.warnedDryFarmland) {
               this.warnedDryFarmland = true;
               AddonSpeech.speakExact(
                  var1, "дальше 4 блоков от воды грядка сухая, сажаю только где влажно", "спокойно", 3, (String)null, Vec3.atCenterOf(var27)
               );
            }

            if (var25 && var18 && !var14 && this.bonemealUsedThisSession > 0 && !this.warnedBonemealReserve) {
               this.warnedBonemealReserve = true;
               AddonSpeech.speakExact(var1, "хватит пока, остальную костную муку приберегу про запас", "спокойно", 9, (String)null, (Vec3)null);
            }

            if (!var9.isEmpty()) {
               this.action = GardenWorkLogic.ActionType.PICKUP_DROP;
               this.targetDrop = (ItemEntity)var9.get(0);
               this.targetPos = null;
               this.standPos = null;
               AddonBoryaState.setStatus(var1, "Подбирает урожай", ((ItemEntity)var9.get(0)).getItem().getItem());
               return true;
            }

            if (!this.fetchedOnceThisIdle) {
               if (var24 && var17 && !var12) {
                  BlockPos var44 = AddonBoryaState.findNearestStoragePosContaining(var1, var2, var5, 16, GardenWorkLogic::isPlantableSeed);
                  if (var44 != null && !AddonBoryaState.isBlockUnreachable(var1, var44)) {
                     this.fetchKind = GardenWorkLogic.FetchKind.SEEDS;
                     this.fetchedOnceThisIdle = true;
                     this.assignBlockWork(
                        var2, var1, GardenWorkLogic.ActionType.FETCH_SUPPLIES, var44, false, "Идёт за семенами к сундуку", Items.WHEAT_SEEDS
                     );
                     AddonSpeech.speakExact(var1, "семена кончились, щас из сундука возьму", "спокойно", 3, (String)null, Vec3.atCenterOf(var44));
                     return true;
                  }
               }

               if (var26 && var19 && var12 && !var15) {
                  BlockPos var45 = AddonBoryaState.findNearestStoragePosContaining(var1, var2, var5, 16, var0 -> var0.getItem() instanceof HoeItem);
                  if (var45 != null && !AddonBoryaState.isBlockUnreachable(var1, var45)) {
                     this.fetchKind = GardenWorkLogic.FetchKind.HOE;
                     this.fetchedOnceThisIdle = true;
                     this.assignBlockWork(
                        var2, var1, GardenWorkLogic.ActionType.FETCH_SUPPLIES, var45, false, "Идёт за мотыгой к сундуку", Items.IRON_HOE
                     );
                     return true;
                  }
               }
            }

            if (this.actionsDone > 0 && AddonSkillsData.has(AddonSkill.GARDEN_AUTO) && hasMainBagGardenProduce(var1)) {
               BlockPos var46 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var5, 16);
               if (var46 != null && !AddonBoryaState.isBlockUnreachable(var1, var46)) {
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.STASH, var46, false, "Складывает урожай в сундук", Items.CHEST);
                  return true;
               }
            }

            return false;
         }
      } else {
         this.action = GardenWorkLogic.ActionType.PICKUP_DROP;
         this.targetDrop = (ItemEntity)var9.get(0);
         this.targetPos = null;
         this.standPos = null;
         AddonBoryaState.setStatus(var1, "Подбирает урожай", ((ItemEntity)var9.get(0)).getItem().getItem());
         return true;
      }
   }

   private void assignBlockWork(ServerLevel var1, BoryaEntity var2, GardenWorkLogic.ActionType var3, BlockPos var4, boolean var5, String var6, Item var7) {
      this.action = var3;
      this.targetPos = var4;
      this.targetDrop = null;
      this.standPos = this.computeBestStandPos(var1, var2, var4, var5);
      AddonBoryaState.setStatus(var2, var6, var7);
   }

   private Item pickUntestedFunnyItem(BoryaEntity var1, ServerLevel var2) {
      AddonSkillsData var3 = AddonSkillsData.get(var2.getServer());
      if (var3 != null && var3.plantedCount < 25) {
         Container var4 = var1.bag();
         int var5 = AddonBoryaState.mainBagLimit(var4);

         for (int var6 = 0; var6 < var5; var6++) {
            ItemStack var7 = var4.getItem(var6);
            if (!var7.isEmpty()) {
               Item var8 = var7.getItem();
               if (!isPlantableSeed(var7)
                  && !(var8 instanceof TieredItem)
                  && !(var8 instanceof ArmorItem)
                  && var8 != Items.BONE_MEAL
                  && var8 != Items.SHEARS
                  && var8 != Items.BUCKET) {
                  boolean var9 = !(var8 instanceof BlockItem)
                     || var8 == Items.COBBLESTONE
                     || var8 == Items.DIRT
                     || var8 == Items.SAND;
                  if (var9) {
                     String var10 = BuiltInRegistries.ITEM.getKey(var8).toString();
                     if (!var3.failedPlantItems.contains(var10)) {
                        return var8;
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private void speakExperimentThought(BoryaEntity var1, Item var2) {
      if (var2 == Items.APPLE) {
         AddonSpeech.speakExact(var1, "погоди, а если яблоко закопать, яблоня вырастет?! щас проверю", "вопрос", 8, (String)null, (Vec3)null);
      } else if (var2 == Items.BREAD) {
         AddonSpeech.speakExact(var1, "если пшеница растёт из земли, то и хлеб должен. логично же", "вопрос", 8, (String)null, (Vec3)null);
      } else if (var2 == Items.EGG) {
         AddonSpeech.speakExact(var1, "а вдруг если посадить яйцо, вырастет куриный куст?! дай попробую", "вопрос", 6, (String)null, (Vec3)null);
      } else if (var2 == Items.COBBLESTONE) {
         AddonSpeech.speakExact(var1, "интересно, а каменное дерево бывает? щас воткну булыжник", "вопрос", 8, (String)null, (Vec3)null);
      } else if (var2 == Items.STICK) {
         AddonSpeech.speakExact(var1, "палка почти как саженец. а ну ка, воткну в грядку", "вопрос", 8, (String)null, (Vec3)null);
      } else if (var2 == Items.COAL) {
         AddonSpeech.speakExact(var1, "хм, чёрный камешек похож на большое семечко. попробую посадить", "вопрос", 3, (String)null, (Vec3)null);
      } else if (var2 == Items.BAKED_POTATO) {
         AddonSpeech.speakExact(var1, "обычная картошка растёт, а печёная сразу горячей вырастет?!", "вопрос", 6, (String)null, (Vec3)null);
      } else {
         AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_EXP_THINK, (Vec3)null, true, 120L);
      }
   }

   private void onSeedPlanted(BoryaEntity var1, ServerLevel var2, Item var3, BlockPos var4) {
      awardXp(var2, 1);
      AddonSkillsData var5 = AddonSkillsData.get(var2.getServer());
      if (var5 != null) {
         String var6 = BuiltInRegistries.ITEM.getKey(var3).toString();
         boolean var7 = !var5.learnedSeeds.contains(var6);
         int var8 = var5.recordPlanted(var6);
         if (var7) {
            var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var4.getX() + 0.5, var4.getY() + 0.6, var4.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.05);
            AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_FIRST_SEED_SUCCESS, Vec3.atCenterOf(var4), true, 140L);
         } else if (var8 == 8) {
            AddonSpeech.speakExact(var1, "глянь как я наловчился! уже намного быстрее сажаю", "радость", 9, (String)null, (Vec3)null);
         } else if (var8 == 25) {
            AddonSpeech.speakExact(var1, "ого, лапы уже сами всё помнят, грядка за грядкой летит", "радость", 9, (String)null, (Vec3)null);
         } else if (var8 == 60) {
            AddonSpeech.speakExact(var1, "всё, теперь я настоящий мастер огорода! грядки за секунду", "радость", 9, (String)null, (Vec3)null);
         }
      }
   }

   private static boolean isStandingOnFarmland(BoryaEntity var0, ServerLevel var1) {
      BlockPos var2 = var0.blockPosition();
      return var1.getBlockState(var2).is(Blocks.FARMLAND) || var1.getBlockState(var2.below()).is(Blocks.FARMLAND);
   }

   private boolean performHarvestCrop(BoryaEntity var1, ServerLevel var2) {
      BlockState var3 = var2.getBlockState(this.targetPos);
      if (!isMatureCrop(var3)) {
         return false;
      }

      List var4 = Block.getDrops(var3, var2, this.targetPos, (BlockEntity)null, var1, var1.getMainHandItem());
      var2.sendParticles(
         new BlockParticleOption(ParticleTypes.BLOCK, var3),
         this.targetPos.getX() + 0.5,
         this.targetPos.getY() + 0.4,
         this.targetPos.getZ() + 0.5,
         10,
         0.25,
         0.2,
         0.25,
         0.06
      );
      var2.destroyBlock(this.targetPos, false, var1);

      for (ItemStack var6 : var4) {
         if (!var6.isEmpty()) {
            Block.popResource(var2, this.targetPos, var6.copy());
         }
      }

      this.applyMasterHarvestBonus(var1, var2, this.targetPos, var4);
      awardXp(var2, 1);
      if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)) {
         Item var7 = seedForCropBlock(var3.getBlock());
         if (var7 != null && !AddonBoryaState.findInBagOrChest(var1, var1x -> var1x.is(var7), 0).isEmpty()) {
            this.pendingReplantBlock = var3.getBlock();
            this.pendingReplantSeed = var7;
            return true;
         }
      }

      return false;
   }

   private void performHarvestSpecial(BoryaEntity var1, ServerLevel var2) {
      BlockState var3 = var2.getBlockState(this.targetPos);
      if (var3.getBlock() instanceof SweetBerryBushBlock) {
         int var4 = (Integer)var3.getValue(SweetBerryBushBlock.AGE);
         if (var4 >= 2) {
            int var5 = (var4 == 3 ? 2 : 1) + var2.getRandom().nextInt(2);
            Block.popResource(var2, this.targetPos, new ItemStack(Items.SWEET_BERRIES, var5));
            var2.setBlock(this.targetPos, (BlockState)var3.setValue(SweetBerryBushBlock.AGE, 1), 2);
            var2.playSound((Player)null, this.targetPos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 0.9F, 1.0F);
            this.applyMasterHarvestBonus(var1, var2, this.targetPos, List.of(new ItemStack(Items.SWEET_BERRIES)));
            awardXp(var2, 1);
         }
      } else if (CaveVines.hasGlowBerries(var3)) {
         Block.popResource(var2, this.targetPos, new ItemStack(Items.GLOW_BERRIES, 1));
         var2.setBlock(this.targetPos, (BlockState)var3.setValue(CaveVines.BERRIES, false), 2);
         var2.playSound((Player)null, this.targetPos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 0.9F, 1.0F);
         awardXp(var2, 1);
      } else if (var3.is(Blocks.SUGAR_CANE) && var2.getBlockState(this.targetPos.below()).is(Blocks.SUGAR_CANE)) {
         BlockPos var9 = this.targetPos;

         while (var2.getBlockState(var9.above()).is(Blocks.SUGAR_CANE)) {
            var9 = var9.above();
         }

         while (var9.getY() >= this.targetPos.getY() && var2.getBlockState(var9).is(Blocks.SUGAR_CANE)) {
            var2.destroyBlock(var9, false, var1);
            Block.popResource(var2, var9, new ItemStack(Items.SUGAR_CANE, 1));
            var9 = var9.below();
         }

         awardXp(var2, 2);
      } else if (var3.is(Blocks.MELON) || var3.is(Blocks.PUMPKIN)) {
         List var8 = Block.getDrops(var3, var2, this.targetPos, (BlockEntity)null, var1, var1.getMainHandItem());
         var2.destroyBlock(this.targetPos, false, var1);

         for (ItemStack var6 : var8) {
            if (!var6.isEmpty()) {
               Block.popResource(var2, this.targetPos, var6.copy());
            }
         }

         this.applyMasterHarvestBonus(var1, var2, this.targetPos, var8);
         awardXp(var2, 2);
      } else if (var3.getBlock() instanceof CocoaBlock && (Integer)var3.getValue(CocoaBlock.AGE) >= 2) {
         Direction var7 = (Direction)var3.getValue(CocoaBlock.FACING);
         var2.destroyBlock(this.targetPos, false, var1);
         Block.popResource(var2, this.targetPos, new ItemStack(Items.COCOA_BEANS, 3));
         if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)
            && AddonBoryaState.consumeOneFromBagOrChest(var1, var0 -> var0.is(Items.COCOA_BEANS), 0)) {
            var2.setBlock(
               this.targetPos,
               (BlockState)((BlockState)Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.FACING, var7))
                  .setValue(CocoaBlock.AGE, 0),
               3
            );
         }

         awardXp(var2, 2);
      }
   }

   private void performPlantEmpty(BoryaEntity var1, ServerLevel var2) {
      BlockState var3 = var2.getBlockState(this.targetPos);
      if (isPlantableSoilTile(var2, this.targetPos, var3)) {
         Item var4 = pickBestSeedForPos(var1, var2, this.targetPos);
         if (var4 != null) {
            Block var5 = var4 == Items.NETHER_WART ? Blocks.NETHER_WART : cropBlockForSeed(var4);
            if (var5 != null && AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> var1x.is(var4), 0)) {
               var2.setBlock(this.targetPos.above(), var5.defaultBlockState(), 3);
               this.plantedThisSession.add(this.targetPos.above().immutable());
               var2.sendParticles(
                  new BlockParticleOption(ParticleTypes.BLOCK, var3),
                  this.targetPos.getX() + 0.5,
                  this.targetPos.getY() + 1.05,
                  this.targetPos.getZ() + 0.5,
                  5,
                  0.18,
                  0.05,
                  0.18,
                  0.02
               );
               var2.playSound((Player)null, this.targetPos.above(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 0.7F, 1.05F);
               this.onSeedPlanted(var1, var2, var4, this.targetPos.above());
            }
         }
      }
   }

   private void performBoneMeal(BoryaEntity var1, ServerLevel var2) {
      if (this.canSpendMoreBoneMeal(var1)) {
         BlockState var3 = var2.getBlockState(this.targetPos);
         if (this.isEligibleForSmartBonemeal(var2, this.targetPos, var3)) {
            boolean var4 = AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && var2.getRandom().nextFloat() < 0.25F;
            if (var4) {
               if (AddonBoryaState.findInBagOrChest(var1, var0 -> var0.is(Items.BONE_MEAL), 0).isEmpty()) {
                  return;
               }
            } else if (!AddonBoryaState.consumeOneFromBagOrChest(var1, var0 -> var0.is(Items.BONE_MEAL), 0)) {
               return;
            }

            BonemealableBlock var5 = (BonemealableBlock)var3.getBlock();
            var5.performBonemeal(var2, var2.getRandom(), this.targetPos, var3);
            this.bonemealedThisSession.add(this.targetPos.immutable());
            this.bonemealUsedThisSession++;
            var2.sendParticles(
               ParticleTypes.HAPPY_VILLAGER,
               this.targetPos.getX() + 0.5,
               this.targetPos.getY() + 0.5,
               this.targetPos.getZ() + 0.5,
               10,
               0.35,
               0.3,
               0.35,
               0.05
            );
            var2.playSound((Player)null, this.targetPos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 0.8F, 1.0F);
            if (isMatureCrop(var2.getBlockState(this.targetPos))) {
               var1.eyes().лицоРеплики(6, 2.4F);
            }

            awardXp(var2, 2);
         }
      }
   }

   private boolean performTill(BoryaEntity var1, ServerLevel var2) {
      BlockState var3 = var2.getBlockState(this.targetPos);
      if (!isTillableNearGarden(var2, this.targetPos, var3, this.orderOrigin)) {
         return false;
      }

      ItemStack var4 = this.findHoeInHandOrBag(var1);
      if (var4.isEmpty()) {
         return false;
      }

      var2.setBlock(this.targetPos, Blocks.FARMLAND.defaultBlockState(), 3);
      var2.sendParticles(
         new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
         this.targetPos.getX() + 0.5,
         this.targetPos.getY() + 1.02,
         this.targetPos.getZ() + 0.5,
         8,
         0.22,
         0.08,
         0.22,
         0.05
      );
      this.tilledThisSession++;
      var2.playSound((Player)null, this.targetPos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 0.9F, 1.0F);
      boolean var5 = AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && var2.getRandom().nextFloat() < 0.5F;
      if (!var5 && var4.isDamageableItem()) {
         int var6 = 0;

         try {
            Optional var7 = var2.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.UNBREAKING);
            var6 = var7.<Integer>map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var4)).orElse(0);
         } catch (Throwable var8) {
         }

         if (var6 <= 0 || var2.getRandom().nextInt(var6 + 1) == 0) {
            var4.setDamageValue(var4.getDamageValue() + 1);
            if (var4.getDamageValue() >= var4.getMaxDamage()) {
               var4.shrink(1);
               var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.8F, 1.0F);
            }

            var1.bag().setChanged();
         }
      }

      awardXp(var2, 2);
      if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)) {
         Item var9 = pickBestSeedForPos(var1, var2, this.targetPos);
         if (var9 != null) {
            Block var10 = cropBlockForSeed(var9);
            if (var10 != null) {
               this.pendingReplantBlock = var10;
               this.pendingReplantSeed = var9;
               return true;
            }
         }
      }

      return false;
   }

   private void performPickupDrop(BoryaEntity var1, ServerLevel var2) {
      if (this.targetDrop != null && this.targetDrop.isAlive() && !this.targetDrop.getItem().isEmpty()) {
         int var3 = this.targetDrop.getItem().getCount();
         ItemStack var4 = var1.stow(this.targetDrop.getItem().copy());
         if (var4.isEmpty()) {
            var1.take(this.targetDrop, var3);
            this.targetDrop.discard();
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.55F, 1.25F);
         } else if (var4.getCount() < var3) {
            var1.take(this.targetDrop, var3 - var4.getCount());
            this.targetDrop.setItem(var4);
            var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.55F, 1.25F);
         } else {
            AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.getUUID());
         }

         this.targetDrop = null;
      }
   }

   private void performFetchSupplies(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null) {
         Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            Predicate var4;
            byte var5;
            switch (this.fetchKind) {
               case SEEDS:
                  var4 = GardenWorkLogic::isPlantableSeed;
                  var5 = 32;
                  break;
               case HOE:
                  var4 = var0 -> var0.getItem() instanceof HoeItem;
                  var5 = 1;
                  break;
               default:
                  throw new MatchException((String)null, (Throwable)null);
            }

            int var6 = AddonBoryaState.pullMatchingFromContainer(var1, var3, var4, var5);
            if (var6 > 0) {
               var2.playSound((Player)null, this.targetPos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55F, 1.0F);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   private void performStash(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null) {
         Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, GardenWorkLogic::isGardenProduce, 0);
            if (var4 > 0) {
               var2.playSound((Player)null, this.targetPos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.6F, 1.0F);
               AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_WORK_CHATTER, (Vec3)null, false, 400L);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   private void applyMasterHarvestBonus(BoryaEntity var1, ServerLevel var2, BlockPos var3, List<ItemStack> var4) {
      if (AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && !var4.isEmpty() && var2.getRandom().nextFloat() < 0.35F) {
         AddonBoryaState.stowOrDrop(var1, new ItemStack(((ItemStack)var4.get(0)).getItem(), 1));
         var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var3.getX() + 0.5, var3.getY() + 0.6, var3.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.03);
      }
   }

   private ItemStack findHoeInHandOrBag(BoryaEntity var1) {
      ItemStack var2 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.getItem() instanceof HoeItem, 0);
      if (!var2.isEmpty()) {
         return var2;
      }

      if (this.heldPropItem == null && !AddonBoryaState.of(var1).holdingVisualProp) {
         ItemStack var3 = var1.getMainHandItem();
         if (!var3.isEmpty() && var3.getItem() instanceof HoeItem) {
            return var3;
         }
      } else if (!this.savedMainHand.isEmpty() && this.savedMainHand.getItem() instanceof HoeItem) {
         return this.savedMainHand;
      }

      return ItemStack.EMPTY;
   }

   private static boolean hasMainBagGardenProduce(BoryaEntity var0) {
      Container var1 = var0.bag();
      int var2 = AddonBoryaState.mainBagLimit(var1);

      for (int var3 = 0; var3 < var2; var3++) {
         ItemStack var4 = var1.getItem(var3);
         if (!var4.isEmpty() && isGardenProduce(var4)) {
            return true;
         }
      }

      return false;
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, 16.0);
   }

   private static void awardXp(ServerLevel var0, int var1) {
      AddonSkillsData var2 = AddonSkillsData.get(var0.getServer());
      if (var2 != null) {
         var2.addXp(var0.getServer(), AddonBranch.GARDEN, var1);
      }
   }

   public static boolean isMatureCrop(BlockState var0) {
      if (var0.getBlock() instanceof CropBlock var2) {
         return var2.isMaxAge(var0);
      } else {
         return var0.getBlock() instanceof NetherWartBlock ? (Integer)var0.getValue(NetherWartBlock.AGE) >= 3 : false;
      }
   }

   private static boolean isMatureSpecial(Level var0, BlockPos var1, BlockState var2) {
      if (var2.getBlock() instanceof SweetBerryBushBlock) {
         return (Integer)var2.getValue(SweetBerryBushBlock.AGE) >= 2;
      }

      if (CaveVines.hasGlowBerries(var2)) {
         return true;
      }

      if (var2.is(Blocks.SUGAR_CANE)) {
         return var0.getBlockState(var1.below()).is(Blocks.SUGAR_CANE);
      }

      if (var2.getBlock() instanceof CocoaBlock) {
         return (Integer)var2.getValue(CocoaBlock.AGE) >= 2;
      }

      if (var2.is(Blocks.MELON) || var2.is(Blocks.PUMPKIN)) {
         for (Direction var4 : Plane.HORIZONTAL) {
            BlockState var5 = var0.getBlockState(var1.relative(var4));
            if (var5.is(Blocks.ATTACHED_MELON_STEM)
               || var5.is(Blocks.ATTACHED_PUMPKIN_STEM)
               || var5.is(Blocks.MELON_STEM)
               || var5.is(Blocks.PUMPKIN_STEM)) {
               return true;
            }
         }
      }

      return false;
   }

   private static int countBoneMealInBag(BoryaEntity var0) {
      if (var0 == null) {
         return 0;
      }

      Container var1 = var0.bag();
      int var2 = 0;
      int var3 = AddonBoryaState.mainBagLimit(var1);

      for (int var4 = 0; var4 < var3; var4++) {
         ItemStack var5 = var1.getItem(var4);
         if (!var5.isEmpty() && var5.is(Items.BONE_MEAL)) {
            var2 += var5.getCount();
         }
      }

      return var2;
   }

   private boolean canSpendMoreBoneMeal(BoryaEntity var1) {
      return this.bonemealBudget > 0 && this.bonemealUsedThisSession < this.bonemealBudget
         ? var1 == null || countBoneMealInBag(var1) > this.bonemealReserve
         : false;
   }

   private boolean isEligibleForSmartBonemeal(ServerLevel var1, BlockPos var2, BlockState var3) {
      if (!this.bonemealedThisSession.contains(var2) && !this.plantedThisSession.contains(var2)) {
         Block var4 = var3.getBlock();
         if (var4 instanceof CropBlock var7) {
            if (!var7.isMaxAge(var3) && var7.isValidBonemealTarget(var1, var2, var3)) {
               BlockPos var6 = var2.below();
               return isHydratedFarmland(var1, var6, var1.getBlockState(var6));
            } else {
               return false;
            }
         } else {
            return !(var4 instanceof SweetBerryBushBlock var5) ? false : (Integer)var3.getValue(SweetBerryBushBlock.AGE) < 2 && var5.isValidBonemealTarget(var1, var2, var3);
         }
      } else {
         return false;
      }
   }

   private static boolean isHalfGrownCrop(BlockState var0) {
      return var0.getBlock() instanceof CropBlock var2 ? var2.getAge(var0) >= var2.getMaxAge() / 2 : false;
   }

   private static BlockPos findNearestHydratingWater(Level var0, BlockPos var1) {
      BlockPos var2 = null;
      int var3 = Integer.MAX_VALUE;

      for (BlockPos var5 : BlockPos.betweenClosed(var1.offset(-4, 0, -4), var1.offset(4, 1, 4))) {
         if (var0.isLoaded(var5) && var0.getFluidState(var5).is(FluidTags.WATER)) {
            int var6 = Math.max(Math.abs(var5.getX() - var1.getX()), Math.abs(var5.getZ() - var1.getZ()));
            if (var6 < var3) {
               var3 = var6;
               var2 = var5.immutable();
               if (var6 <= 1) {
                  break;
               }
            }
         }
      }

      return var2;
   }

   private static boolean hasHydratingWater(Level var0, BlockPos var1) {
      return findNearestHydratingWater(var0, var1) != null;
   }

   private static int waterChebyshevDistance(Level var0, BlockPos var1) {
      BlockPos var2 = findNearestHydratingWater(var0, var1);
      return var2 == null ? -1 : Math.max(Math.abs(var2.getX() - var1.getX()), Math.abs(var2.getZ() - var1.getZ()));
   }

   private static boolean isHydratedFarmland(Level var0, BlockPos var1, BlockState var2) {
      if (!var2.is(Blocks.FARMLAND)) {
         return false;
      } else {
         return var2.hasProperty(FarmBlock.MOISTURE) && var2.getValue(FarmBlock.MOISTURE) > 0 ? true : hasHydratingWater(var0, var1);
      }
   }

   private static boolean hasLightForCrop(ServerLevel var0, BlockPos var1) {
      return var0.canSeeSky(var1) || var0.getRawBrightness(var1, 0) >= 8;
   }

   private static boolean isPlantableSoulSand(Level var0, BlockPos var1, BlockState var2) {
      if (var2.is(Blocks.SOUL_SAND) && var0.getBlockState(var1.above()).isAir()) {
         for (Direction var4 : Plane.HORIZONTAL) {
            if (var0.getBlockState(var1.relative(var4).above()).is(Blocks.NETHER_WART)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isPlantableSoilTile(ServerLevel var0, BlockPos var1, BlockState var2) {
      return isHydratedFarmland(var0, var1, var2) && var0.getBlockState(var1.above()).isAir() && hasLightForCrop(var0, var1.above())
         ? true
         : isPlantableSoulSand(var0, var1, var2);
   }

   private static boolean isSmallIrrigationWater(Level var0, BlockPos var1) {
      HashSet var2 = new HashSet();
      ArrayDeque var3 = new ArrayDeque();
      BlockPos var4 = var1.immutable();
      var2.add(var4);
      var3.add(var4);

      while (!var3.isEmpty()) {
         BlockPos var5 = (BlockPos)var3.poll();

         for (Direction var7 : Plane.HORIZONTAL) {
            BlockPos var8 = var5.relative(var7);
            if (!var2.contains(var8) && var0.isLoaded(var8) && var0.getFluidState(var8).is(FluidTags.WATER)) {
               var2.add(var8);
               if (var2.size() > 8) {
                  return false;
               }

               var3.add(var8);
            }
         }
      }

      return true;
   }

   private static int countAdjacentFarmland(Level var0, BlockPos var1) {
      int var2 = 0;

      for (Direction var4 : Plane.HORIZONTAL) {
         if (var0.getBlockState(var1.relative(var4)).is(Blocks.FARMLAND)) {
            var2++;
         }
      }

      return var2;
   }

   private static boolean isNearStructureObstacle(Level var0, BlockPos var1) {
      BlockPos var2 = var1.above();

      for (Direction var4 : Plane.HORIZONTAL) {
         Block var5 = var0.getBlockState(var2.relative(var4)).getBlock();
         if (var5 instanceof DoorBlock || var5 instanceof ChestBlock || var5 instanceof BarrelBlock || var5 instanceof FenceGateBlock || var5 instanceof BedBlock
            )
          {
            return true;
         }
      }

      return false;
   }

   private static boolean isTillableNearGarden(ServerLevel var0, BlockPos var1, BlockState var2, BlockPos var3) {
      if (!var2.is(Blocks.GRASS_BLOCK) && !var2.is(Blocks.DIRT)) {
         return false;
      } else if (!var0.getBlockState(var1.above()).isAir()) {
         return false;
      } else if (!hasLightForCrop(var0, var1.above())) {
         return false;
      } else if (isNearStructureObstacle(var0, var1)) {
         return false;
      } else {
         BlockPos var4 = findNearestHydratingWater(var0, var1);
         if (var4 == null) {
            return false;
         } else {
            return countAdjacentFarmland(var0, var1) > 0 ? true : var3 != null && var1.distSqr(var3) <= 42.0 && isSmallIrrigationWater(var0, var4);
         }
      }
   }

   private static Item pickBestSeedForPos(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (var1.getBlockState(var2).is(Blocks.SOUL_SAND)) {
         return !AddonBoryaState.findInBagOrChest(var0, var0x -> var0x.is(Items.NETHER_WART), 0).isEmpty() ? Items.NETHER_WART : null;
      }

      for (Direction var4 : Plane.HORIZONTAL) {
         Block var5 = var1.getBlockState(var2.above().relative(var4)).getBlock();
         Item var6 = seedForCropBlock(var5);
         if (var6 != null
            && var6 != Items.NETHER_WART
            && (var6 != Items.PUMPKIN_SEEDS && var6 != Items.MELON_SEEDS || hasOpenFruitSpace(var1, var2))
            && !AddonBoryaState.findInBagOrChest(var0, var1x -> var1x.is(var6), 0).isEmpty()) {
            return var6;
         }
      }

      ItemStack var7 = AddonBoryaState.findInBagOrChest(var0, GardenWorkLogic::isStandardCropSeed, 0);
      if (!var7.isEmpty()) {
         return var7.getItem();
      }

      ItemStack var8 = AddonBoryaState.findInBagOrChest(
         var0, var0x -> var0x.is(Items.PUMPKIN_SEEDS) || var0x.is(Items.MELON_SEEDS), 0
      );
      return !var8.isEmpty() && hasOpenFruitSpace(var1, var2) ? var8.getItem() : null;
   }

   private static boolean hasOpenFruitSpace(Level var0, BlockPos var1) {
      for (Direction var3 : Plane.HORIZONTAL) {
         BlockPos var4 = var1.relative(var3);
         BlockState var5 = var0.getBlockState(var4);
         BlockState var6 = var0.getBlockState(var4.above());
         boolean var7 = var5.is(Blocks.DIRT)
            || var5.is(Blocks.GRASS_BLOCK)
            || var5.is(Blocks.FARMLAND)
            || var5.is(Blocks.COARSE_DIRT);
         if (var7 && var6.isAir()) {
            return true;
         }
      }

      return false;
   }

   private static boolean isStandardCropSeed(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      }

      Item var1 = var0.getItem();
      return var1 == Items.WHEAT_SEEDS || var1 == Items.CARROT || var1 == Items.POTATO || var1 == Items.BEETROOT_SEEDS;
   }

   public static boolean isPlantableSeed(ItemStack var0) {
      return !var0.isEmpty() && cropBlockForSeed(var0.getItem()) != null;
   }

   public static Block cropBlockForSeed(Item var0) {
      if (var0 == Items.WHEAT_SEEDS) {
         return Blocks.WHEAT;
      } else if (var0 == Items.CARROT) {
         return Blocks.CARROTS;
      } else if (var0 == Items.POTATO) {
         return Blocks.POTATOES;
      } else if (var0 == Items.BEETROOT_SEEDS) {
         return Blocks.BEETROOTS;
      } else if (var0 == Items.PUMPKIN_SEEDS) {
         return Blocks.PUMPKIN_STEM;
      } else {
         return var0 == Items.MELON_SEEDS ? Blocks.MELON_STEM : null;
      }
   }

   public static Item seedForCropBlock(Block var0) {
      if (var0 == Blocks.WHEAT) {
         return Items.WHEAT_SEEDS;
      } else if (var0 == Blocks.CARROTS) {
         return Items.CARROT;
      } else if (var0 == Blocks.POTATOES) {
         return Items.POTATO;
      } else if (var0 == Blocks.BEETROOTS) {
         return Items.BEETROOT_SEEDS;
      } else if (var0 == Blocks.PUMPKIN_STEM) {
         return Items.PUMPKIN_SEEDS;
      } else if (var0 == Blocks.MELON_STEM) {
         return Items.MELON_SEEDS;
      } else {
         return var0 == Blocks.NETHER_WART ? Items.NETHER_WART : null;
      }
   }

   public static boolean isGardenProduce(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      }

      Item var1 = var0.getItem();
      return var1 == Items.WHEAT
         || var1 == Items.BEETROOT
         || var1 == Items.SWEET_BERRIES
         || var1 == Items.GLOW_BERRIES
         || var1 == Items.MELON_SLICE
         || var1 == Items.PUMPKIN
         || var1 == Items.SUGAR_CANE
         || var1 == Items.COCOA_BEANS
         || var1 == Items.NETHER_WART
         || var1 == Items.POISONOUS_POTATO;
   }

   private static boolean isGardenDrop(ItemStack var0) {
      return isPlantableSeed(var0) || isGardenProduce(var0);
   }

   private enum ActionType {
      NONE,
      HARVEST_CROP,
      HARVEST_SPECIAL,
      PLANT_EMPTY,
      EXPERIMENT_PLANT,
      BONEMEAL,
      TILL,
      PICKUP_DROP,
      FETCH_SUPPLIES,
      STASH;
   }

   private enum FetchKind {
      SEEDS,
      HOE;
   }

   private enum Phase {
      FIND,
      APPROACH,
      CROUCH_WORK,
      EXP_POKE_WAIT,
      EXP_SAD_SIGH,
      REPLANT_WAIT,
      PAUSE;
   }
}
