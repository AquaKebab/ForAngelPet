package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.core.registries.Registries;

public final class HerdWorkLogic {
   private static final Map<DyeColor, Item> WOOL_BY_COLOR = Map.ofEntries(
      Map.entry(DyeColor.WHITE, Items.WHITE_WOOL),
      Map.entry(DyeColor.ORANGE, Items.ORANGE_WOOL),
      Map.entry(DyeColor.MAGENTA, Items.MAGENTA_WOOL),
      Map.entry(DyeColor.LIGHT_BLUE, Items.LIGHT_BLUE_WOOL),
      Map.entry(DyeColor.YELLOW, Items.YELLOW_WOOL),
      Map.entry(DyeColor.LIME, Items.LIME_WOOL),
      Map.entry(DyeColor.PINK, Items.PINK_WOOL),
      Map.entry(DyeColor.GRAY, Items.GRAY_WOOL),
      Map.entry(DyeColor.LIGHT_GRAY, Items.LIGHT_GRAY_WOOL),
      Map.entry(DyeColor.CYAN, Items.CYAN_WOOL),
      Map.entry(DyeColor.PURPLE, Items.PURPLE_WOOL),
      Map.entry(DyeColor.BLUE, Items.BLUE_WOOL),
      Map.entry(DyeColor.BROWN, Items.BROWN_WOOL),
      Map.entry(DyeColor.GREEN, Items.GREEN_WOOL),
      Map.entry(DyeColor.RED, Items.RED_WOOL),
      Map.entry(DyeColor.BLACK, Items.BLACK_WOOL)
   );
   private HerdWorkLogic.ActionType action = HerdWorkLogic.ActionType.NONE;
   private HerdWorkLogic.Phase phase = HerdWorkLogic.Phase.FIND;
   private Entity targetEntity = null;
   private BlockPos targetPos = null;
   private Predicate<ItemStack> fetchPred = null;
   private int fetchMax = 16;
   private ItemStack savedMainHand = ItemStack.EMPTY;
   private Item heldMainPropItem = null;
   private ItemStack savedOffHand = ItemStack.EMPTY;
   private Item heldOffPropItem = null;
   private boolean lastExplicitOrder = false;
   private final Set<UUID> sessionFedBabies = new HashSet<>();
   private final Set<UUID> sessionAdmiredBabies = new HashSet<>();
   private int phaseTimer = 0;
   private int idleTicks = 0;
   private int sessionTicks = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private int actionsDone = 0;
   private boolean fetchedOnceThisIdle = false;

   public boolean canRun(BoryaEntity var1, boolean var2) {
      if (!(var1.level() instanceof ServerLevel var4)) {
         return false;
      } else {
         if (var1.погиб()
            || var1.вОбмороке()
            || var1.isSleeping()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || BoryaPetHelper.isAnyPetSessionActive(var1)
            || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
            return false;
         }

         if (!var2) {
            if (var4.dimension() != Level.OVERWORLD
               || BoryaFollowHelper.isStayMode(var1)
               || AddonBoryaState.hasAnyOrder(var1)
               || BoryaCookingHelper.isCookingActive(var1)
               || BoryaSmartChestHelper.isActive(var1)) {
               return false;
            }

            if (!AddonSkillsData.has(AddonSkill.HERD_AUTO)) {
               return false;
            }

            if (!AddonSkillsData.isAutoHerdEnabled()) {
               return false;
            }

            if (var1.level().isDarkOutside()) {
               return false;
            }

            if (var1.switched("ходить за мной")) {
               return false;
            }

            long var5 = var4.getGameTime();
            AddonBoryaState.Data var7 = AddonBoryaState.of(var1);
            if (System.currentTimeMillis() < var7.nextAutoHerdMs) {
               return false;
            }

            if (var5 < var7.nextAutoHerdScanTick) {
               return false;
            }

            var7.nextAutoHerdScanTick = var5 + 60L;
            return this.findNextWork(var1, 12.0, false);
         } else {
            return AddonSkillsData.has(AddonSkill.HERD_FEED) && AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.HERD);
         }
      }
   }

   public void begin(BoryaEntity var1, boolean var2) {
      this.action = HerdWorkLogic.ActionType.NONE;
      this.phase = HerdWorkLogic.Phase.FIND;
      this.targetEntity = null;
      this.targetPos = null;
      this.fetchPred = null;
      this.lastExplicitOrder = var2;
      this.phaseTimer = 0;
      this.idleTicks = 0;
      this.sessionTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.actionsDone = 0;
      this.fetchedOnceThisIdle = false;
      this.sessionFedBabies.clear();
      this.sessionAdmiredBabies.clear();
      this.savedMainHand = ItemStack.EMPTY;
      this.heldMainPropItem = null;
      this.savedOffHand = ItemStack.EMPTY;
      this.heldOffPropItem = null;
      if (var2) {
         AddonBoryaState.setStatus(var1, "Ухаживает за животными", Items.WHEAT);
      }
   }

   public void end(BoryaEntity var1) {
      this.restoreAllHands(var1);
      var1.присесть(false);
      var1.крадётся(false);
      var1.показывать(false);
      AddonBoryaState.of(var1).nextAutoHerdMs = System.currentTimeMillis() + FieldOrders.herdDelay(this.actionsDone);
      this.action = HerdWorkLogic.ActionType.NONE;
      this.phase = HerdWorkLogic.Phase.FIND;
      this.targetEntity = null;
      this.targetPos = null;
      this.fetchPred = null;
      this.fetchedOnceThisIdle = false;
      this.lastExplicitOrder = false;
      this.actionsDone = 0;
      this.sessionFedBabies.clear();
      this.sessionAdmiredBabies.clear();
      this.savedMainHand = ItemStack.EMPTY;
      this.savedOffHand = ItemStack.EMPTY;
      var1.stop();
      var1.getNavigation().stop();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      var2.holdingVisualProp = false;
      var2.statusText = null;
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
         if (var2 && !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.HERD)) {
            return true;
         }

         if (!var2) {
            if (!AddonSkillsData.isAutoHerdEnabled()
               || AddonBoryaState.hasAnyOrder(var1)
               || var1.level().isDarkOutside()
               || var1.switched("ходить за мной")
               || var1.level().dimension() != Level.OVERWORLD) {
               return true;
            }

            if (this.actionsDone >= 8 || this.sessionTicks >= 520) {
               return true;
            }
         } else if (this.actionsDone >= 28 || this.sessionTicks >= 2800) {
            AddonBoryaState.stopOrder(var1);
            AddonSpeech.speakExact(var1, "фух, вроде всех обошёл и покормил. пойду отдохну", "спокойно", 9, (String)null, (Vec3)null);
            return true;
         }

         if (this.idleTicks > (var2 ? 40 : 25)) {
            if (var2) {
               AddonBoryaState.stopOrder(var1);
               String var3 = this.actionsDone > 0
                  ? "все накормлены и довольны, делать тут больше нечего"
                  : "глянул двор, но животных рядом нет или корма не хватает";
               AddonSpeech.speakExact(var1, var3, this.actionsDone > 0 ? "радость" : "спокойно", this.actionsDone > 0 ? 9 : 3, (String)null, (Vec3)null);
            }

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

         switch (this.phase) {
            case FIND:
               this.tickFind(var1, var2);
               break;
            case APPROACH:
               this.tickApproach(var1, var4);
               break;
            case CROUCH_FOCUS:
               this.tickCrouchFocus(var1, var4);
               break;
            case SHOW_RESULT:
               this.tickShowResult(var1, var4);
               break;
            case ADMIRE_PAUSE:
               this.tickAdmirePause(var1);
         }
      }
   }

   private void tickFind(BoryaEntity var1, boolean var2) {
      double var3 = var2 ? 16.0 : 12.0;
      if (this.findNextWork(var1, var3, true)) {
         this.idleTicks = 0;
         this.approachTicks = 0;
         this.phase = HerdWorkLogic.Phase.APPROACH;
         this.repathCooldown = 0;
         if (this.targetEntity != null
            && !(var1.level() instanceof ServerLevel var5 && CoreBugFixHooks.hasClearPenAccessToEntity(var1, var5, this.targetEntity))) {
            this.restoreAllHands(var1);
            var1.показывать(false);
         } else {
            this.showPropForAction(var1);
         }
      } else {
         this.idleTicks++;
      }
   }

   private void tickApproach(BoryaEntity var1, ServerLevel var2) {
      if (!this.isCurrentTargetValid(var1)) {
         this.resetToFind(var1);
      } else {
         BlockPos var3 = this.targetEntity != null ? this.targetEntity.blockPosition() : this.targetPos;
         if (var3 == null) {
            this.resetToFind(var1);
         } else {
            if (this.targetEntity != null && CoreBugFixHooks.tickHerdGateEntry(var1, var2, this.targetEntity)) {
               var1.крадётся(false);
               var1.показывать(false);
               if (++this.approachTicks > 180) {
                  AddonBoryaState.markEntityUnreachable(var1, this.targetEntity.getUUID());
                  var1.stop();
                  var1.getNavigation().stop();
                  this.resetToFind(var1);
               }

               return;
            }

            Vec3 var4 = this.targetEntity != null ? this.targetEntity.getEyePosition() : Vec3.atCenterOf(var3);
            double var5 = this.targetEntity != null ? var1.distanceToSqr(this.targetEntity) : var1.distanceToSqr(var4.x, var4.y, var4.z);
            boolean var7 = this.action == HerdWorkLogic.ActionType.FEED_BREED
               || this.action == HerdWorkLogic.ActionType.FEED_BABY
               || this.action == HerdWorkLogic.ActionType.FEED_SNACK;
            boolean var8 = var7
               || this.action == HerdWorkLogic.ActionType.SHEAR
               || this.action == HerdWorkLogic.ActionType.HEAL
               || this.action == HerdWorkLogic.ActionType.ADMIRE_BABY;
            double var9 = this.action != HerdWorkLogic.ActionType.STASH && this.action != HerdWorkLogic.ActionType.FETCH_SUPPLIES ? 4.2 : 6.5;
            boolean var11 = this.targetEntity == null || CoreBugFixHooks.hasClearPenAccessToEntity(var1, var2, this.targetEntity);
            if (var11 && this.targetEntity != null) {
               if ((var7 || this.action == HerdWorkLogic.ActionType.HEAL) && !var1.показывает()) {
                  this.showPropForAction(var1);
               } else if (this.action == HerdWorkLogic.ActionType.SHEAR && this.heldMainPropItem == null) {
                  this.showPropForAction(var1);
               }
            } else if (!var11) {
               var1.показывать(false);
            }

            if (var7 && var11 && this.targetEntity instanceof Animal var13 && var5 <= 36.0) {
               var13.getLookControl().setLookAt(var1, 30.0F, 30.0F);
               if (var5 > 3.6 && this.approachTicks % 12 == 0) {
                  var13.getNavigation().moveTo(var1, 1.0);
               }
            }

            boolean var14 = this.targetEntity != null ? var5 <= var9 && var11 : CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.15, 1.65);
            if (!var14) {
               this.approachTicks++;
               if (this.approachTicks > 140) {
                  if (this.targetEntity != null) {
                     AddonBoryaState.markEntityUnreachable(var1, this.targetEntity.getUUID());
                  } else if (this.targetPos != null) {
                     AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
                  }

                  var1.крадётся(false);
                  var1.stop();
                  var1.getNavigation().stop();
                  this.resetToFind(var1);
               } else {
                  if (var8 && var11 && var5 <= 7.0) {
                     var1.крадётся(true);
                  } else {
                     var1.крадётся(false);
                  }

                  if (this.repathCooldown <= 0) {
                     if (this.targetEntity == null) {
                        CoreBugFixHooks.navigateToWorkTarget(var1, var2, var3, 1.12);
                     } else {
                        var1.getNavigation().stop();
                        var1.sendTo(var3);
                     }

                     this.repathCooldown = var5 <= 16.0 ? 8 : 14;
                  }

                  if (this.targetEntity != null) {
                     var1.eyes().смотреть(this.targetEntity);
                  } else {
                     var1.eyes().смотреть(var4, false);
                  }
               }
            } else {
               var1.крадётся(false);
               var1.stop();
               var1.getNavigation().stop();
               var1.getLookControl().setLookAt(var4.x, var4.y, var4.z, 20.0F, 20.0F);
               if (this.targetEntity != null) {
                  var1.eyes().смотреть(this.targetEntity);
               }

               var1.eyes().разглядывать(var4, 36);
               if (this.action != HerdWorkLogic.ActionType.FETCH_SUPPLIES && this.action != HerdWorkLogic.ActionType.STASH) {
                  if (var8 || this.action == HerdWorkLogic.ActionType.PICKUP) {
                     var1.присесть(true);
                  }

                  if (var7 || this.action == HerdWorkLogic.ActionType.ADMIRE_BABY) {
                     var1.eyes().лицоРеплики(this.action == HerdWorkLogic.ActionType.ADMIRE_BABY ? 4 : 9, 2.8F);
                  } else if (this.action == HerdWorkLogic.ActionType.HEAL) {
                     var1.eyes().лицоРеплики(12, 2.4F);
                  } else if (this.action == HerdWorkLogic.ActionType.SHEAR) {
                     var1.eyes().лицоРеплики(3, 2.2F);
                  }

                  this.phaseTimer = this.action == HerdWorkLogic.ActionType.ADMIRE_BABY
                     ? 26 + var2.getRandom().nextInt(12)
                     : 15 + var2.getRandom().nextInt(9);
                  this.phase = HerdWorkLogic.Phase.CROUCH_FOCUS;
               } else {
                  boolean var15 = this.targetPos != null && var2.getBlockState(this.targetPos).getBlock() instanceof BarrelBlock;
                  var2.playSound(
                     (Player)null, this.targetPos, var15 ? SoundEvents.BARREL_OPEN : SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.55F, 1.0F
                  );
                  this.phaseTimer = 14;
                  this.phase = HerdWorkLogic.Phase.CROUCH_FOCUS;
               }
            }
         }
      }
   }

   private void tickCrouchFocus(BoryaEntity var1, ServerLevel var2) {
      if (!this.isCurrentTargetValid(var1)) {
         this.resetToFind(var1);
      } else {
         Vec3 var3 = this.targetEntity != null ? this.targetEntity.getEyePosition() : Vec3.atCenterOf(this.targetPos);
         var1.getLookControl().setLookAt(var3.x, var3.y, var3.z, 20.0F, 20.0F);
         if (this.targetEntity instanceof Animal var5
            && (
               this.action == HerdWorkLogic.ActionType.FEED_BREED
                  || this.action == HerdWorkLogic.ActionType.FEED_BABY
                  || this.action == HerdWorkLogic.ActionType.FEED_SNACK
            )) {
            var5.getLookControl().setLookAt(var1, 30.0F, 30.0F);
         }

         if (--this.phaseTimer <= 0) {
            boolean var8 = false;
            boolean var6 = true;
            switch (this.action) {
               case SHEAR:
                  var1.swing(InteractionHand.MAIN_HAND);
                  this.performShear(var1, var2);
                  break;
               case FEED_BREED:
               case FEED_BABY:
               case FEED_SNACK:
                  var1.swing(InteractionHand.OFF_HAND);
                  this.performFeed(var1, var2);
                  break;
               case PICKUP:
                  var1.swing(InteractionHand.MAIN_HAND);
                  var6 = this.performPickup(var1, var2);
                  break;
               case HEAL:
                  var1.swing(InteractionHand.MAIN_HAND);
                  this.performHeal(var1, var2);
                  break;
               case ADMIRE_BABY:
                  this.performAdmireBaby(var1, var2);
                  break;
               case FETCH_SUPPLIES:
                  var1.swing(InteractionHand.MAIN_HAND);
                  this.performFetchSupplies(var1, var2);
                  break;
               case STASH:
                  var1.swing(InteractionHand.MAIN_HAND);
                  this.performStash(var1, var2);
            }

            if (var6 && this.action != HerdWorkLogic.ActionType.FETCH_SUPPLIES && this.action != HerdWorkLogic.ActionType.STASH) {
               this.actionsDone++;
            }

            if (var8) {
               var1.присесть(false);
               ServerPlayer var7 = findNearestPlayer(var2, var1);
               if (var7 != null) {
                  var1.eyes().смотреть(var7);
                  var1.getLookControl().setLookAt(var7, 20.0F, 20.0F);
               }

               var1.eyes().лицоРеплики(9, 2.6F);
               this.phaseTimer = 22;
               this.phase = HerdWorkLogic.Phase.SHOW_RESULT;
            } else {
               var1.присесть(false);
               var1.показывать(false);
               this.restoreOffHand(var1);
               this.phase = HerdWorkLogic.Phase.ADMIRE_PAUSE;
               if (this.actionsDone > 0 && this.actionsDone % 3 == 0 && var2.getRandom().nextFloat() < 0.55F) {
                  ServerPlayer var9 = findNearestPlayer(var2, var1);
                  if (var9 != null) {
                     var1.eyes().смотреть(var9);
                     var1.getLookControl().setLookAt(var9, 30.0F, 30.0F);
                     var1.eyes().лицоРеплики(9, 2.2F);
                  }

                  this.phaseTimer = 20 + var2.getRandom().nextInt(14);
                  if (var2.getRandom().nextFloat() < 0.5F) {
                     AddonSpeech.speak(var1, AddonSpeech.Group.HERD_WORK_CHATTER, (Vec3)null, false, 420L);
                  }
               } else {
                  this.phaseTimer = 12 + var2.getRandom().nextInt(10);
               }
            }
         }
      }
   }

   private void tickShowResult(BoryaEntity var1, ServerLevel var2) {
      ServerPlayer var3 = findNearestPlayer(var2, var1);
      if (var3 != null) {
         var1.getLookControl().setLookAt(var3, 30.0F, 30.0F);
      }

      if (--this.phaseTimer <= 0) {
         var1.показывать(false);
         this.restoreOffHand(var1);
         this.phase = HerdWorkLogic.Phase.ADMIRE_PAUSE;
         this.phaseTimer = 10;
      }
   }

   private void tickAdmirePause(BoryaEntity var1) {
      if (--this.phaseTimer <= 0) {
         var1.stop();
         var1.getNavigation().stop();
         this.resetToFind(var1);
      }
   }

   private void resetToFind(BoryaEntity var1) {
      var1.присесть(false);
      var1.крадётся(false);
      var1.показывать(false);
      this.restoreAllHands(var1);
      this.action = HerdWorkLogic.ActionType.NONE;
      this.targetEntity = null;
      this.targetPos = null;
      this.fetchPred = null;
      this.phase = HerdWorkLogic.Phase.FIND;
   }

   private void showPropForAction(BoryaEntity var1) {
      this.restoreAllHands(var1);
      var1.показывать(false);
      switch (this.action) {
         case SHEAR:
            this.holdMainProp(var1, new ItemStack(Items.SHEARS));
            break;
         case FEED_BREED:
         case FEED_BABY:
         case FEED_SNACK:
            if (this.targetEntity instanceof Animal var6) {
               ItemStack var7 = AddonBoryaState.findInBagOrChest(var1, var1x -> isSafeAnimalFood(var6, var1x), 0);
               if (!var7.isEmpty()) {
                  this.holdOffProp(var1, new ItemStack(var7.getItem()));
                  var1.показывать(true);
               }
            }
         case PICKUP:
         default:
            break;
         case HEAL:
            if (this.targetEntity instanceof Animal var4) {
               ItemStack var5 = AddonBoryaState.findInBagOrChest(var1, var1x -> isSafeAnimalFood(var4, var1x), 0);
               if (!var5.isEmpty()) {
                  this.holdOffProp(var1, new ItemStack(var5.getItem()));
                  var1.показывать(true);
               }
            }
      }
   }

   private void holdMainProp(BoryaEntity var1, ItemStack var2) {
      if (this.heldMainPropItem == null) {
         this.savedMainHand = var1.getMainHandItem().copy();
      }

      this.heldMainPropItem = var2.getItem();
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

   private void restoreAllHands(BoryaEntity var1) {
      if (this.heldMainPropItem != null) {
         if (var1.getMainHandItem().is(this.heldMainPropItem)) {
            var1.setItemInHand(InteractionHand.MAIN_HAND, this.savedMainHand);
         } else if (!this.savedMainHand.isEmpty()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.copy());
         }

         this.savedMainHand = ItemStack.EMPTY;
         this.heldMainPropItem = null;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }

      this.restoreOffHand(var1);
   }

   private boolean isCurrentTargetValid(BoryaEntity var1) {
      if (this.action == HerdWorkLogic.ActionType.NONE) {
         return false;
      }

      if (this.action != HerdWorkLogic.ActionType.STASH && this.action != HerdWorkLogic.ActionType.FETCH_SUPPLIES) {
         if (this.targetEntity != null && this.targetEntity.isAlive()) {
            return switch (this.action) {
               case SHEAR -> {
                  if (this.targetEntity instanceof Sheep var12 && var12.readyForShearing()) {
                     yield true;
                  }

                  yield false;
               }
               case FEED_BREED, FEED_SNACK -> {
                  if (this.targetEntity instanceof Animal var13 && var13.getAge() == 0 && var13.canFallInLove()) {
                     yield true;
                  }

                  yield false;
               }
               case FEED_BABY -> {
                  if (this.targetEntity instanceof Animal var14 && var14.isBaby()) {
                     yield true;
                  }

                  yield false;
               }
               case PICKUP -> {
                  if (this.targetEntity instanceof ItemEntity var15
                     && !var15.getItem().isEmpty()
                     && AddonBoryaState.canAddToMainBag(var1.bag(), var15.getItem())) {
                     yield true;
                  }

                  yield false;
               }
               case HEAL -> {
                  if (this.targetEntity instanceof Animal var16 && isSafeFarmAnimal(var16, false) && var16.getHealth() < var16.getMaxHealth()) {
                     yield true;
                  }

                  yield false;
               }
               case ADMIRE_BABY -> {
                  if (this.targetEntity instanceof Animal var9 && isSafeFarmAnimal(var9, false) && var9.isBaby()) {
                     yield true;
                  }

                  yield false;
               }
               default -> false;
            };
         } else {
            return false;
         }
      } else {
         return this.targetPos != null
            && var1.level() instanceof ServerLevel var2
            && AddonBoryaState.resolveStorageContainer(var2, this.targetPos) != null;
      }
   }

   private boolean findNextWork(BoryaEntity var1, double var2, boolean var4) {
      ServerLevel var5 = (ServerLevel)var1.level();
      AABB var6 = var1.getBoundingBox().inflate(var2, 5.0, var2);
      if (AddonSkillsData.has(AddonSkill.HERD_EGGS) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 14) {
         boolean var7 = !AddonBoryaState.findInBagOrChest(var1, HerdWorkLogic::isFarmLoot, 0).isEmpty();
         if (var7) {
            BlockPos var8 = AddonBoryaState.findNearestStorageWithSpace(var1, var5, var1.blockPosition(), 16);
            if (var8 != null) {
               if (var4) {
                  this.action = HerdWorkLogic.ActionType.STASH;
                  this.targetPos = var8;
                  AddonBoryaState.setStatus(var1, "Складывает добычу фермы", Items.CHEST);
               }

               return true;
            }
         }
      }

      Animal var16 = null;
      boolean var17 = false;
      if (AddonSkillsData.has(AddonSkill.HERD_FEED)) {
         List var9 = var5.getEntitiesOfClass(
            Animal.class,
            var6,
            var1x -> isSafeFarmAnimal(var1x, true)
               && var1x.getAge() == 0
               && var1x.canFallInLove()
               && !(var1x instanceof TamableAnimal)
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
         );
         var9.sort(Comparator.comparingDouble(var1::distanceToSqr));

         for (Animal var11 : var9) {
            boolean var12 = var9.stream().anyMatch(var1x -> var1x != var11 && var1x.getClass() == var11.getClass());
            boolean var13 = !var5.getEntitiesOfClass(var11.getClass(), var6, var1x -> var1x != var11 && var1x.isInLove()).isEmpty();
            if (var12 || var13) {
               Predicate var14 = var1x -> isSafeAnimalFood(var11, var1x);
               if (AddonBoryaState.hasOrPullAdjacent(var1, var14, 8, var4)) {
                  ItemStack var15 = AddonBoryaState.findInBagOrChest(var1, var14, 0);
                  if (var4) {
                     this.fetchedOnceThisIdle = false;
                     this.action = HerdWorkLogic.ActionType.FEED_BREED;
                     this.targetEntity = var11;
                     AddonBoryaState.setStatus(var1, "Кормит и разводит животных", var15.isEmpty() ? Items.WHEAT : var15.getItem());
                  }

                  return true;
               }

               if (var16 == null) {
                  var16 = var11;
               }
            }
         }

         List var25 = var5.getEntitiesOfClass(
            Animal.class,
            var6,
            var2x -> isSafeFarmAnimal(var2x, true)
               && var2x.isBaby()
               && !(var2x instanceof TamableAnimal)
               && !this.sessionFedBabies.contains(var2x.getUUID())
               && !AddonBoryaState.isEntityUnreachable(var1, var2x.getUUID())
         );
         var25.sort(Comparator.comparingDouble(var1::distanceToSqr));

         for (Animal var32 : var25) {
            Predicate var34 = var1x -> isSafeAnimalFood(var32, var1x);
            if (AddonBoryaState.hasOrPullAdjacent(var1, var34, 4, var4)) {
               ItemStack var36 = AddonBoryaState.findInBagOrChest(var1, var34, 0);
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.FEED_BABY;
                  this.targetEntity = var32;
                  AddonBoryaState.setStatus(var1, "Подкармливает малыша", var36.isEmpty() ? Items.WHEAT : var36.getItem());
               }

               return true;
            }

            if (var16 == null) {
               var16 = var32;
            }
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_SHEAR)) {
         List var18 = var5.getEntitiesOfClass(Sheep.class, var6, var1x -> var1x.readyForShearing() && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID()));
         var18.sort(Comparator.comparingDouble(var1::distanceToSqr));
         if (!var18.isEmpty()) {
            boolean var26 = this.heldMainPropItem != null && !this.savedMainHand.isEmpty() && this.savedMainHand.is(Items.SHEARS)
               || this.heldMainPropItem == null && var1.getMainHandItem().is(Items.SHEARS);
            if (var26 || AddonBoryaState.hasOrPullAdjacent(var1, var0 -> var0.is(Items.SHEARS), 1, var4)) {
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.SHEAR;
                  this.targetEntity = (Entity)var18.get(0);
                  AddonBoryaState.setStatus(var1, "Стрижёт овец", Items.SHEARS);
               }

               return true;
            }

            var17 = true;
         }
      }

      if (this.lastExplicitOrder && AddonSkillsData.has(AddonSkill.HERD_FEED)) {
         List var19 = var5.getEntitiesOfClass(
            Animal.class,
            var6,
            var1x -> isSafeFarmAnimal(var1x, true)
               && var1x.getAge() == 0
               && var1x.canFallInLove()
               && !(var1x instanceof TamableAnimal)
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
         );
         var19.sort(Comparator.comparingDouble(var1::distanceToSqr));

         for (Animal var30 : var19) {
            Predicate var33 = var1x -> isSafeAnimalFood(var30, var1x);
            if (AddonBoryaState.hasOrPullAdjacent(var1, var33, 4, var4)) {
               ItemStack var35 = AddonBoryaState.findInBagOrChest(var1, var33, 0);
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.FEED_SNACK;
                  this.targetEntity = var30;
                  AddonBoryaState.setStatus(var1, "Кормит животное с руки", var35.isEmpty() ? Items.WHEAT : var35.getItem());
               }

               return true;
            }

            if (var16 == null) {
               var16 = var30;
            }
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_EGGS)) {
         List var20 = var5.getEntitiesOfClass(
            ItemEntity.class,
            var6,
            var1x -> var1x.isAlive()
               && !var1x.getItem().isEmpty()
               && isFarmLoot(var1x.getItem())
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
               && AddonBoryaState.canAddToMainBag(var1.bag(), var1x.getItem())
         );
         var20.sort(Comparator.comparingDouble(var1::distanceToSqr));
         if (!var20.isEmpty()) {
            if (var4) {
               this.fetchedOnceThisIdle = false;
               this.action = HerdWorkLogic.ActionType.PICKUP;
               this.targetEntity = (Entity)var20.get(0);
               AddonBoryaState.setStatus(var1, "Собирает яйца и шерсть", Items.EGG);
            }

            return true;
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_CARE)) {
         List var21 = var5.getEntitiesOfClass(
            Animal.class,
            var6,
            var1x -> var1x.isAlive()
               && isSafeFarmAnimal(var1x, false)
               && var1x.getHealth() < var1x.getMaxHealth() - 0.5F
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.getUUID())
         );
         var21.sort(Comparator.comparingDouble(var1::distanceToSqr));
         if (!var21.isEmpty()) {
            if (var4) {
               this.fetchedOnceThisIdle = false;
               this.action = HerdWorkLogic.ActionType.HEAL;
               this.targetEntity = (Entity)var21.get(0);
               AddonBoryaState.setStatus(var1, "Лечит животное", Items.GOLDEN_APPLE);
            }

            return true;
         }
      }

      if (!this.fetchedOnceThisIdle && AddonSkillsData.has(AddonSkill.HERD_AUTO)) {
         if (var16 != null) {
            Animal var22 = var16;
            Predicate var28 = var1x -> isSafeAnimalFood(var22, var1x);
            BlockPos var31 = AddonBoryaState.findNearestStoragePosContaining(var1, var5, var1.blockPosition(), 16, var28);
            if (var31 != null) {
               if (var4) {
                  this.fetchedOnceThisIdle = true;
                  this.action = HerdWorkLogic.ActionType.FETCH_SUPPLIES;
                  this.targetPos = var31;
                  this.fetchPred = var28;
                  this.fetchMax = 16;
                  AddonBoryaState.setStatus(var1, "Идёт к сундуку за кормом", Items.WHEAT);
                  AddonSpeech.speakExact(var1, "корм кончился, щас из сундука возьму", "спокойно", 3, (String)null, Vec3.atCenterOf(var31));
               }

               return true;
            }
         }

         if (var17) {
            BlockPos var23 = AddonBoryaState.findNearestStoragePosContaining(
               var1, var5, var1.blockPosition(), 16, var0 -> var0.is(Items.SHEARS)
            );
            if (var23 != null) {
               if (var4) {
                  this.fetchedOnceThisIdle = true;
                  this.action = HerdWorkLogic.ActionType.FETCH_SUPPLIES;
                  this.targetPos = var23;
                  this.fetchPred = var0 -> var0.is(Items.SHEARS);
                  this.fetchMax = 1;
                  AddonBoryaState.setStatus(var1, "Идёт за ножницами", Items.SHEARS);
               }

               return true;
            }
         }
      }

      if (this.lastExplicitOrder && this.actionsDone > 0) {
         List var24 = var5.getEntitiesOfClass(
            Animal.class,
            var6,
            var2x -> isSafeFarmAnimal(var2x, false)
               && var2x.isBaby()
               && !(var2x instanceof TamableAnimal)
               && !this.sessionAdmiredBabies.contains(var2x.getUUID())
               && !AddonBoryaState.isEntityUnreachable(var1, var2x.getUUID())
         );
         var24.sort(Comparator.comparingDouble(var1::distanceToSqr));
         if (!var24.isEmpty()) {
            if (var4) {
               this.action = HerdWorkLogic.ActionType.ADMIRE_BABY;
               this.targetEntity = (Entity)var24.get(0);
               AddonBoryaState.setStatus(var1, "Любуется малышом", Items.POPPY);
            }

            return true;
         }
      }

      return false;
   }

   private void performShear(BoryaEntity var1, ServerLevel var2) {
      if (this.targetEntity instanceof Sheep var4 && var4.readyForShearing()) {
         ItemStack var5 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.is(Items.SHEARS), 0);
         boolean var6 = false;
         boolean var7 = false;
         if (var5.isEmpty()) {
            if (this.heldMainPropItem != null && !this.savedMainHand.isEmpty() && this.savedMainHand.is(Items.SHEARS)) {
               var5 = this.savedMainHand;
               var6 = true;
            } else if (this.heldMainPropItem == null && var1.getMainHandItem().is(Items.SHEARS)) {
               var5 = var1.getMainHandItem();
               var7 = true;
            }
         }

         if (!var5.isEmpty()) {
            DyeColor var8 = var4.getColor();
            Item var9 = WOOL_BY_COLOR.getOrDefault(var8, Items.WHITE_WOOL);
            var4.shear(SoundSource.NEUTRAL);
            var2.sendParticles(
               new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(var9)),
               var4.getX(),
               var4.getY() + 0.75,
               var4.getZ(),
               10,
               0.35,
               0.25,
               0.35,
               0.08
            );
            if (var5.isDamageableItem()) {
               int var10 = 0;

               try {
                  Optional var11 = var2.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.UNBREAKING);
                  ItemStack var12 = var5;
                  var10 = var11.<Integer>map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var12)).orElse(0);
               } catch (Throwable var13) {
               }

               if (var10 <= 0 || var2.getRandom().nextInt(var10 + 1) == 0) {
                  var5.setDamageValue(var5.getDamageValue() + 1);
                  if (var5.getDamageValue() >= var5.getMaxDamage()) {
                     var5.shrink(1);
                     var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.8F, 1.0F);
                     if (var6) {
                        this.savedMainHand = ItemStack.EMPTY;
                     } else if (var7 && var5.isEmpty()) {
                        var1.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                     }
                  }

                  var1.bag().setChanged();
               }
            }

            if (AddonSkillsData.has(AddonSkill.HERD_BOUNTY)) {
               AddonBoryaState.stowOrDrop(var1, new ItemStack(var9, 1 + var2.getRandom().nextInt(2)));
               var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var4.getX(), var4.getY() + 0.85, var4.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
            }

            awardXp(var2, 3);
         }
      }
   }

   private void performFeed(BoryaEntity var1, ServerLevel var2) {
      if (this.targetEntity instanceof Animal var4) {
         Predicate var5 = var1x -> isSafeAnimalFood(var4, var1x);
         ItemStack var6 = AddonBoryaState.findInBagOrChest(var1, var5, 0);
         if (!var6.isEmpty()) {
            ItemStack var7 = new ItemStack(var6.getItem());
            boolean var8 = AddonSkillsData.has(AddonSkill.HERD_MILK) && var2.getRandom().nextFloat() < 0.3F;
            if (var8 || AddonBoryaState.consumeOneFromBagOrChest(var1, var5, 0)) {
               Vec3 var9 = var4.getEyePosition().add(var4.getLookAngle().scale(0.35));
               var2.sendParticles(
                  new ItemParticleOption(ParticleTypes.ITEM, var7), var9.x, var9.y - 0.1, var9.z, 9, 0.16, 0.12, 0.16, 0.06
               );
               var2.playSound(
                  (Player)null,
                  var4.blockPosition(),
                  SoundEvents.GENERIC_EAT,
                  SoundSource.NEUTRAL,
                  0.8F,
                  1.05F + var2.getRandom().nextFloat() * 0.12F
               );
               if (this.action == HerdWorkLogic.ActionType.FEED_BABY && var4.isBaby()) {
                  this.sessionFedBabies.add(var4.getUUID());
                  var4.ageUp(AddonSkillsData.has(AddonSkill.HERD_CARE) ? 60 : 25);
                  var2.sendParticles(ParticleTypes.HAPPY_VILLAGER, var4.getX(), var4.getY() + 0.65, var4.getZ(), 8, 0.25, 0.25, 0.25, 0.05);
                  var2.sendParticles(ParticleTypes.HEART, var4.getX(), var4.getY() + 0.85, var4.getZ(), 3, 0.2, 0.2, 0.2, 0.04);
                  var1.eyes().лицоРеплики(4, 2.8F);
                  if (var2.getRandom().nextFloat() < 0.55F) {
                     AddonSpeech.speakExact(var1, "на, кушай, кроха! расти быстрее", "радость", 4, (String)null, var4.getEyePosition());
                  }

                  awardXp(var2, 2);
               } else {
                  if (var4.canFallInLove()) {
                     var4.setInLove((Player)null);
                  }

                  var2.sendParticles(ParticleTypes.HEART, var4.getX(), var4.getY() + 0.9, var4.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
                  var1.eyes().лицоРеплики(9, 2.4F);
                  if (AddonSkillsData.has(AddonSkill.HERD_BOUNTY)) {
                     List var10 = var2.getEntitiesOfClass(var4.getClass(), var4.getBoundingBox().inflate(8.0), var1x -> var1x != var4 && var1x.isInLove());
                     if (!var10.isEmpty() && var2.getRandom().nextFloat() < 0.35F) {
                        AgeableMob var11 = var4.getBreedOffspring(var2, (AgeableMob)var10.get(0));
                        if (var11 != null) {
                           var11.setBaby(true);
                           var11.snapTo(var4.getX(), var4.getY(), var4.getZ(), var2.getRandom().nextFloat() * 360.0F, 0.0F);
                           var2.addFreshEntity(var11);
                           var2.sendParticles(
                              ParticleTypes.TOTEM_OF_UNDYING, var4.getX(), var4.getY() + 1.0, var4.getZ(), 10, 0.4, 0.4, 0.4, 0.1
                           );
                           AddonSpeech.speakExact(var1, "ого, сразу двойня вылезла! какие милые", "радость", 6, "CELEBRATE_HOP", var4.getEyePosition());
                        }
                     }
                  }

                  awardXp(var2, 3);
               }
            }
         }
      }
   }

   private void performAdmireBaby(BoryaEntity var1, ServerLevel var2) {
      if (this.targetEntity instanceof Animal var4 && var4.isAlive()) {
         this.sessionAdmiredBabies.add(var4.getUUID());
         var2.sendParticles(ParticleTypes.HEART, var4.getX(), var4.getY() + 0.75, var4.getZ(), 4, 0.25, 0.2, 0.25, 0.03);
         var2.playSound((Player)null, var1.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.65F, 1.15F);
         AddonSpeech.speak(var1, AddonSpeech.Group.HERD_BABY_BORN, var4.getEyePosition(), false, 240L);
      }
   }

   private boolean performPickup(BoryaEntity var1, ServerLevel var2) {
      if (this.targetEntity instanceof ItemEntity var4 && var4.isAlive() && !var4.getItem().isEmpty()) {
         ItemStack var5 = var4.getItem().copy();
         int var6 = var5.getCount();
         ItemStack var7 = var1.stow(var5);
         if (var7.getCount() >= var6) {
            AddonBoryaState.markEntityUnreachable(var1, var4.getUUID());
            return false;
         }

         if (var7.isEmpty()) {
            var4.discard();
         } else {
            var4.setItem(var7);
         }

         var2.playSound((Player)null, var1.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.5F, 1.3F);
         awardXp(var2, 1);
         return true;
      } else {
         return false;
      }
   }

   private void performHeal(BoryaEntity var1, ServerLevel var2) {
      if (this.targetEntity instanceof Animal var4 && var4.isAlive()) {
         var4.heal(6.0F);
         var2.sendParticles(ParticleTypes.HEART, var4.getX(), var4.getY() + 0.9, var4.getZ(), 6, 0.35, 0.3, 0.35, 0.04);
         var2.playSound((Player)null, var4.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.7F, 1.1F);
         var1.eyes().лицоРеплики(9, 2.5F);
         if (var2.getRandom().nextFloat() < 0.5F) {
            AddonSpeech.speakExact(var1, "тише, тише, сейчас всё пройдёт", "спокойно", 9, (String)null, var4.getEyePosition());
         }

         awardXp(var2, 2);
      }
   }

   private void performFetchSupplies(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null && this.fetchPred != null) {
         Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.pullMatchingFromContainer(var1, var3, this.fetchPred, this.fetchMax);
            if (var4 <= 0) {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }

            boolean var5 = var2.getBlockState(this.targetPos).getBlock() instanceof BarrelBlock;
            var2.playSound((Player)null, this.targetPos, var5 ? SoundEvents.BARREL_CLOSE : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.55F, 1.0F);
         }
      }
   }

   private void performStash(BoryaEntity var1, ServerLevel var2) {
      if (this.targetPos != null) {
         Container var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, HerdWorkLogic::isFarmLoot, 0);
            boolean var5 = var2.getBlockState(this.targetPos).getBlock() instanceof BarrelBlock;
            var2.playSound((Player)null, this.targetPos, var5 ? SoundEvents.BARREL_CLOSE : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.6F, 1.0F);
            if (var4 > 0) {
               AddonSpeech.speak(var1, AddonSpeech.Group.HERD_WORK_CHATTER, (Vec3)null, false, 400L);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   public static boolean isSafeFarmAnimal(Animal var0, boolean var1) {
      if (var0 == null || !var0.isAlive()) {
         return false;
      } else if (!(var0 instanceof Enemy) && !(var0 instanceof Strider) && !(var0 instanceof Axolotl) && !(var0 instanceof Bee)) {
         return var0 instanceof NeutralMob var2 && var2.isAngry() ? false : !var1 || !(var0 instanceof AbstractHorse);
      } else {
         return false;
      }
   }

   public static boolean isSafeAnimalFood(Animal var0, ItemStack var1) {
      if (var0 != null && var1 != null && !var1.isEmpty()) {
         Item var2 = var1.getItem();
         return var2 != Items.GOLDEN_APPLE
               && var2 != Items.ENCHANTED_GOLDEN_APPLE
               && var2 != Items.GOLDEN_CARROT
               && var2 != Items.GLISTERING_MELON_SLICE
               && var2 != Items.TROPICAL_FISH_BUCKET
               && var2 != Items.PUFFERFISH
               && var2 != Items.SPIDER_EYE
               && var2 != Items.ROTTEN_FLESH
               && var2 != Items.CHORUS_FRUIT
            ? var0.isFood(var1)
            : false;
      } else {
         return false;
      }
   }

   private static ServerPlayer findNearestPlayer(ServerLevel var0, BoryaEntity var1) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, 16.0);
   }

   private static void awardXp(ServerLevel var0, int var1) {
      AddonSkillsData var2 = AddonSkillsData.get(var0.getServer());
      if (var2 != null) {
         var2.addXp(var0.getServer(), AddonBranch.HERD, var1);
      }
   }

   public static boolean isFarmLoot(ItemStack var0) {
      if (var0.isEmpty()) {
         return false;
      }

      Item var1 = var0.getItem();
      return var1 == Items.EGG || var1 == Items.FEATHER || WOOL_BY_COLOR.containsValue(var1);
   }

   private enum ActionType {
      NONE,
      SHEAR,
      FEED_BREED,
      FEED_BABY,
      FEED_SNACK,
      PICKUP,
      HEAL,
      ADMIRE_BABY,
      FETCH_SUPPLIES,
      STASH;
   }

   private enum Phase {
      FIND,
      APPROACH,
      CROUCH_FOCUS,
      SHOW_RESULT,
      ADMIRE_PAUSE;
   }
}
