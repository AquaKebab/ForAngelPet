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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1831;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2256;
import net.minecraft.class_2281;
import net.minecraft.class_2282;
import net.minecraft.class_2302;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2344;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_2421;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3708;
import net.minecraft.class_3830;
import net.minecraft.class_5803;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_2350.class_2353;

public final class GardenWorkLogic {
   private GardenWorkLogic.ActionType action = GardenWorkLogic.ActionType.NONE;
   private GardenWorkLogic.Phase phase = GardenWorkLogic.Phase.FIND;
   private class_2338 orderOrigin = null;
   private class_2338 targetPos = null;
   private class_2338 standPos = null;
   private class_1542 targetDrop = null;
   private GardenWorkLogic.FetchKind fetchKind = GardenWorkLogic.FetchKind.SEEDS;
   private class_2248 pendingReplantBlock = null;
   private class_1792 pendingReplantSeed = null;
   private class_1792 experimentItem = null;
   private class_1799 savedMainHand = class_1799.field_8037;
   private class_1792 heldPropItem = null;
   private class_1799 savedOffHand = class_1799.field_8037;
   private class_1792 heldOffPropItem = null;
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
   private final Set<class_2338> plantedThisSession = new HashSet<>();
   private final Set<class_2338> bonemealedThisSession = new HashSet<>();

   public boolean canRun(BoryaEntity var1, boolean var2) {
      if (!var2) {
         return false;
      } else if (!(var1.method_37908() instanceof class_3218)) {
         return false;
      } else {
         return var1.method_5805()
               && !var1.погиб()
               && !var1.вОбмороке()
               && !var1.method_6113()
               && !var1.method_5765()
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
      this.orderOrigin = var1.method_24515().method_10062();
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
      this.savedMainHand = var1.method_6047().method_7972();
      this.heldPropItem = null;
      this.savedOffHand = var1.method_6079().method_7972();
      this.heldOffPropItem = null;
      if (var2) {
         AddonBoryaState.setStatus(var1, "Работает в огороде", class_1802.field_8609);
      }
   }

   public void end(BoryaEntity var1) {
      this.restoreHand(var1);
      var1.присесть(false);
      var1.крадётся(false);
      var1.method_5728(false);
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
      var1.method_5942().method_6340();
      AddonBoryaState.of(var1).statusText = null;
   }

   public boolean isDone(BoryaEntity var1, boolean var2) {
      if (var1.method_5805()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.method_6113()
         && !var1.method_5765()
         && !var1.неДоРазговоров()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var2 && !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.GARDEN)) {
            return true;
         } else if (this.actionsDone >= 80 || this.sessionTicks >= 4200) {
            AddonBoryaState.stopOrder(var1);
            AddonSpeech.speakExact(var1, "фух, славно поработал на грядках! пойду передохну", "радость", 9, (String)null, (class_243)null);
            return true;
         } else if (this.idleTicks >= 24) {
            AddonBoryaState.stopOrder(var1);
            String var3 = this.actionsDone > 0 ? "всё, с огородом разобрался! порядок" : "глянул грядки, пока делать нечего";
            AddonSpeech.speakExact(var1, var3, "радость", 9, (String)null, (class_243)null);
            return true;
         } else {
            return false;
         }
      } else {
         if (var2 && (!var1.method_5805() || var1.погиб() || var1.method_6113() || var1.вОбмороке() || var1.method_5765() || ElytraFlightHelper.isFlying(var1))
            )
          {
            AddonBoryaState.stopOrder(var1);
         }

         return true;
      }
   }

   public void tick(BoryaEntity var1, boolean var2) {
      if (var1.method_37908() instanceof class_3218 var4) {
         this.sessionTicks++;
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         if (this.experimentCooldown > 0) {
            this.experimentCooldown--;
         }

         if (isStandingOnFarmland(var1, var4)) {
            var1.method_5728(false);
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

   private int masteryStage(class_3218 var1) {
      if (AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN)) {
         return 3;
      } else {
         AddonSkillsData var2 = AddonSkillsData.get(var1.method_8503());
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

   private void tickFind(BoryaEntity var1, class_3218 var2) {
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
            class_243 var3 = this.currentLookVec();
            if (var3 != null) {
               var1.eyes().смотреть(var3, false);
            }
         }
      } else {
         var1.присесть(false);
         var1.показывать(false);
         var1.method_5728(false);
         this.idleTicks++;
      }
   }

   private void tickApproach(BoryaEntity var1, class_3218 var2) {
      if (!this.isCurrentTargetValid(var2, var1)) {
         this.resetToFind(var1, false);
      } else {
         class_243 var3 = this.currentLookVec();
         if (var3 == null) {
            this.resetToFind(var1, false);
         } else if (!this.isWithinWorkReach(var1)) {
            this.approachTicks++;
            if (this.approachTicks > 100) {
               if (this.targetDrop != null) {
                  AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.method_5667());
               } else if (this.targetPos != null) {
                  AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
               }

               var1.крадётся(false);
               var1.stop();
               var1.method_5942().method_6340();
               this.resetToFind(var1, true);
            } else {
               class_2338 var4 = this.targetDrop != null ? this.targetDrop.method_24515() : (this.standPos != null ? this.standPos : this.workSurfacePos());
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

   private void beginWorkAtTarget(BoryaEntity var1, class_3218 var2) {
      var1.крадётся(false);
      var1.method_5728(false);
      var1.stop();
      var1.method_5942().method_6340();
      class_243 var3 = this.currentLookVec();
      if (var3 != null) {
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
         var1.eyes().разглядывать(var3, 24);
      }

      if (this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT) {
         var1.присесть(true);
         var1.eyes().лицоРеплики(8, 3.0F);
         this.speakExperimentThought(var1, this.experimentItem);
         this.experimentsThisSession++;
         this.phaseTimer = 22 + var2.method_8409().method_43048(10);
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
               case 0 -> 14 + var2.method_8409().method_43048(6);
               case 1 -> 8 + var2.method_8409().method_43048(4);
               case 2 -> 4 + var2.method_8409().method_43048(2);
               default -> 2;
            };
            this.phaseTimer = AddonSkillsData.has(AddonSkill.GARDEN_AUTO) ? Math.max(2, var6 * 2 / 3) : var6;
            this.phase = GardenWorkLogic.Phase.CROUCH_WORK;
         } else {
            var2.method_8396((class_1657)null, this.targetPos, class_3417.field_14982, class_3419.field_15245, 0.55F, 1.0F);
            this.phaseTimer = 14;
            this.phase = GardenWorkLogic.Phase.CROUCH_WORK;
         }
      }
   }

   private void tickCrouchWork(BoryaEntity var1, class_3218 var2) {
      if (!this.isCurrentTargetValid(var2)) {
         this.resetToFind(var1, false);
      } else {
         class_243 var3 = this.currentLookVec();
         if (var3 != null) {
            var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
         }

         if (--this.phaseTimer <= 0) {
            if (this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT) {
               var1.method_6104(class_1268.field_5810);
               var2.method_8396((class_1657)null, this.targetPos.method_10084(), class_3417.field_14798, class_3419.field_15245, 0.7F, 0.85F);
               var2.method_14199(
                  new class_2388(class_2398.field_11217, class_2246.field_10362.method_9564()),
                  this.targetPos.method_10263() + 0.5,
                  this.targetPos.method_10264() + 1.05,
                  this.targetPos.method_10260() + 0.5,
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
               var1.method_6104(var5 ? class_1268.field_5810 : class_1268.field_5808);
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
                  this.holdOffProp(var1, new class_1799(this.pendingReplantSeed));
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

   private void tickReplantWait(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null && this.pendingReplantBlock != null && this.pendingReplantSeed != null) {
         class_2338 var3 = this.action == GardenWorkLogic.ActionType.TILL ? this.targetPos.method_10084() : this.targetPos;
         class_243 var4 = class_243.method_24953(var3);
         var1.method_5988().method_6230(var4.field_1352, var4.field_1351 - 0.1, var4.field_1350, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            class_2680 var5 = var2.method_8320(var3.method_10074());
            boolean var6 = this.pendingReplantBlock == class_2246.field_9974
               ? var5.method_27852(class_2246.field_10114)
               : var5.method_27852(class_2246.field_10362);
            if (var2.method_8320(var3).method_26215()
               && var6
               && AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> var1x.method_31574(this.pendingReplantSeed), 0)) {
               var1.method_6104(class_1268.field_5810);
               var2.method_8652(var3, this.pendingReplantBlock.method_9564(), 3);
               this.plantedThisSession.add(var3.method_10062());
               var2.method_14199(
                  new class_2388(class_2398.field_11217, var5),
                  var3.method_10263() + 0.5,
                  var3.method_10264() + 0.08,
                  var3.method_10260() + 0.5,
                  5,
                  0.16,
                  0.04,
                  0.16,
                  0.02
               );
               var2.method_8396((class_1657)null, var3, class_3417.field_17611, class_3419.field_15245, 0.7F, 1.04F);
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

   private void finishTileAndChain(BoryaEntity var1, class_3218 var2, int var3) {
      if (this.findNextWork(var1, var2, 3, true)) {
         this.idleTicks = 0;
         this.approachTicks = 0;
         this.showPropForAction(var1);
         this.beginWorkAtTarget(var1, var2);
      } else {
         var1.присесть(false);
         var1.показывать(false);
         this.restoreOffHand(var1);
         if (this.actionsDone > 0 && this.actionsDone % 10 == 0 && var2.method_8409().method_43057() < 0.55F) {
            class_3222 var4 = findNearestPlayer(var2, var1);
            if (var4 != null) {
               var1.eyes().смотреть(var4);
               var1.method_5988().method_6226(var4, 20.0F, 20.0F);
               var1.eyes().лицоРеплики(9, 2.0F);
            }

            if (var2.method_8409().method_43057() < 0.55F) {
               AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_WORK_CHATTER, (class_243)null, false, 420L);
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

   private void tickPause(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         this.phase = GardenWorkLogic.Phase.FIND;
      }
   }

   private void tickExperimentPokeWait(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null) {
         class_243 var3 = class_243.method_24953(this.targetPos);
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 25.0F, 25.0F);
      }

      if (--this.phaseTimer <= 0) {
         var1.показывать(false);
         AddonSkillsData var5 = AddonSkillsData.get(var2.method_8503());
         if (var5 != null && this.experimentItem != null) {
            var5.recordFailedPlantItem(class_7923.field_41178.method_10221(this.experimentItem).toString());
         }

         var1.eyes().лицоРеплики(12, 3.8F);
         AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_EXP_FAIL_SAD, this.targetPos != null ? class_243.method_24953(this.targetPos) : null, true, 140L);
         var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15051, class_3419.field_15254, 0.55F, 0.72F);
         class_3222 var4 = findNearestPlayer(var2, var1);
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

   private void tickExperimentSadSigh(BoryaEntity var1, class_3218 var2) {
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
         return var1.method_5858(this.targetDrop) <= 5.2;
      }

      class_2338 var2 = this.workSurfacePos();
      if (var2 == null) {
         return false;
      }

      if ((this.action == GardenWorkLogic.ActionType.STASH || this.action == GardenWorkLogic.ActionType.FETCH_SUPPLIES)
         && this.targetPos != null
         && var1.method_37908() instanceof class_3218 var13) {
         return CoreBugFixHooks.hasDirectBlockReach(var1, var13, this.targetPos, 2.35, 1.8);
      }

      double var3 = var1.method_23317() - (var2.method_10263() + 0.5);
      double var5 = var1.method_23318() - var2.method_10264();
      double var7 = var1.method_23321() - (var2.method_10260() + 0.5);
      double var9 = var3 * var3 + var7 * var7;
      double var11 = this.action != GardenWorkLogic.ActionType.STASH && this.action != GardenWorkLogic.ActionType.FETCH_SUPPLIES ? 6.5 : 7.0;
      return var9 <= var11 && Math.abs(var5) <= 1.8;
   }

   private class_2338 workSurfacePos() {
      if (this.targetPos == null) {
         return null;
      }

      boolean var1 = this.action == GardenWorkLogic.ActionType.PLANT_EMPTY
         || this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT
         || this.action == GardenWorkLogic.ActionType.TILL;
      return var1 ? this.targetPos.method_10084() : this.targetPos;
   }

   private class_243 currentLookVec() {
      if (this.targetDrop != null) {
         return this.targetDrop.method_19538();
      }

      if (this.targetPos == null) {
         return null;
      }

      boolean var1 = this.action == GardenWorkLogic.ActionType.PLANT_EMPTY
         || this.action == GardenWorkLogic.ActionType.EXPERIMENT_PLANT
         || this.action == GardenWorkLogic.ActionType.TILL;
      return var1
         ? new class_243(this.targetPos.method_10263() + 0.5, this.targetPos.method_10264() + 0.95, this.targetPos.method_10260() + 0.5)
         : class_243.method_24953(this.targetPos);
   }

   private class_2338 computeBestStandPos(class_3218 var1, BoryaEntity var2, class_2338 var3, boolean var4) {
      class_2338 var5 = var4 ? var3.method_10084() : var3;
      class_2338 var6 = null;
      double var7 = Double.MAX_VALUE;
      class_2338 var9 = var2.method_24515();

      for (int var10 = -2; var10 <= 2; var10++) {
         for (int var11 = -2; var11 <= 2; var11++) {
            if (var10 * var10 + var11 * var11 <= 5) {
               for (int var12 = -1; var12 <= 1; var12++) {
                  class_2338 var13 = var5.method_10069(var10, var12, var11);
                  if (isWalkableSpot(var1, var13)) {
                     double var14 = Math.sqrt(var13.method_10262(var9));
                     boolean var16 = var1.method_8320(var13.method_10074()).method_27852(class_2246.field_10362);
                     if (!var16) {
                        var14 -= 8.0;
                     }

                     if (var13.equals(var5)) {
                        var14 += 3.0;
                     }

                     if (var13.method_10264() != var9.method_10264()) {
                        var14 += 2.2;
                     }

                     if (var14 < var7) {
                        var7 = var14;
                        var6 = var13.method_10062();
                     }
                  }
               }
            }
         }
      }

      return var6 != null ? var6 : var5;
   }

   private static boolean isWalkableSpot(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      } else {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         if (!var2.method_26220(var0, var1).method_1110()) {
            return false;
         } else if (!var3.method_26220(var0, var1.method_10084()).method_1110()) {
            return false;
         } else if (var4.method_26220(var0, var1.method_10074()).method_1110()) {
            return false;
         } else if (var4.method_26164(class_3481.field_16584) || var4.method_26164(class_3481.field_15504) || var4.method_26164(class_3481.field_25147)) {
            return false;
         } else {
            return var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10074()).method_15769()
               ? !var4.method_27852(class_2246.field_10029) && !var4.method_27852(class_2246.field_16999) && !var4.method_27852(class_2246.field_10092)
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
            class_1799 var2 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.method_7909() instanceof class_1794, 0);
            if (!var2.method_7960()) {
               this.holdProp(var1, var2.method_7972());
            }
            break;
         case PLANT_EMPTY:
            class_1792 var3;
            if (this.targetPos != null && var1.method_37908() instanceof class_3218 var5) {
               var3 = pickBestSeedForPos(var1, var5, this.targetPos);
            } else {
               var3 = null;
            }

            class_1792 var6 = var3;
            if (var6 == null) {
               class_1799 var7 = AddonBoryaState.findInBagOrChest(var1, GardenWorkLogic::isPlantableSeed, 0);
               if (!var7.method_7960()) {
                  var6 = var7.method_7909();
               }
            }

            if (var6 != null) {
               this.holdOffProp(var1, new class_1799(var6));
               var1.показывать(true);
            }
            break;
         case EXPERIMENT_PLANT:
            if (this.experimentItem != null) {
               this.holdOffProp(var1, new class_1799(this.experimentItem));
               var1.показывать(true);
            }
            break;
         case BONEMEAL:
            this.holdOffProp(var1, new class_1799(class_1802.field_8324));
            var1.показывать(true);
      }
   }

   private void holdProp(BoryaEntity var1, class_1799 var2) {
      if (this.heldPropItem == null) {
         this.savedMainHand = var1.method_6047().method_7972();
      }

      this.heldPropItem = var2.method_7909();
      AddonBoryaState.of(var1).holdingVisualProp = true;
      var1.method_6122(class_1268.field_5808, var2);
   }

   private void holdOffProp(BoryaEntity var1, class_1799 var2) {
   }

   private void restoreOffHand(BoryaEntity var1) {
      if (this.heldOffPropItem != null) {
         if (var1.method_6079().method_31574(this.heldOffPropItem)) {
            var1.method_6122(class_1268.field_5810, this.savedOffHand);
         } else if (!this.savedOffHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffHand.method_7972());
         }

         this.savedOffHand = class_1799.field_8037;
         this.heldOffPropItem = null;
      }
   }

   private void restoreHand(BoryaEntity var1) {
      if (this.heldPropItem != null) {
         if (var1.method_6047().method_31574(this.heldPropItem)) {
            var1.method_6122(class_1268.field_5808, this.savedMainHand);
         } else if (!this.savedMainHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.method_7972());
         }

         this.savedMainHand = class_1799.field_8037;
         this.heldPropItem = null;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }

      this.restoreOffHand(var1);
   }

   private boolean isCurrentTargetValid(class_3218 var1) {
      return this.isCurrentTargetValid(var1, (BoryaEntity)null);
   }

   private boolean isCurrentTargetValid(class_3218 var1, BoryaEntity var2) {
      if (this.action == GardenWorkLogic.ActionType.NONE) {
         return false;
      }

      if (this.action == GardenWorkLogic.ActionType.PICKUP_DROP) {
         return this.targetDrop != null && this.targetDrop.method_5805() && !this.targetDrop.method_6983().method_7960();
      }

      if (this.targetPos != null && var1.method_8477(this.targetPos)) {
         class_2680 var3 = var1.method_8320(this.targetPos);

         return switch (this.action) {
            case HARVEST_CROP -> isMatureCrop(var3);
            case HARVEST_SPECIAL -> isMatureSpecial(var1, this.targetPos, var3);
            case PLANT_EMPTY -> isPlantableSoilTile(var1, this.targetPos, var3);
            case EXPERIMENT_PLANT -> isHydratedFarmland(var1, this.targetPos, var3) && var1.method_8320(this.targetPos.method_10084()).method_26215();
            case BONEMEAL -> this.canSpendMoreBoneMeal(var2) && this.isEligibleForSmartBonemeal(var1, this.targetPos, var3);
            case TILL -> isTillableNearGarden(var1, this.targetPos, var3, this.orderOrigin);
            default -> false;
            case FETCH_SUPPLIES, STASH -> AddonBoryaState.resolveStorageContainer(var1, this.targetPos) != null;
         };
      } else {
         return false;
      }
   }

   private boolean findNextWork(BoryaEntity var1, class_3218 var2, int var3, boolean var4) {
      class_2338 var5 = var1.method_24515();
      if (!var4 && AddonSkillsData.has(AddonSkill.GARDEN_AUTO) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 12 && hasMainBagGardenProduce(var1)) {
         class_2338 var6 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var5, 16);
         if (var6 != null && !AddonBoryaState.isBlockUnreachable(var1, var6)) {
            this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.STASH, var6, false, "Складывает урожай в сундук", class_1802.field_8106);
            return true;
         }
      }

      double var42 = var4 ? 2.6 : Math.min(var3, 14);
      class_238 var8 = var1.method_5829().method_1009(var42, 2.5, var42);
      List var9 = var2.method_8390(
         class_1542.class,
         var8,
         var1x -> var1x.method_5805()
            && !var1x.method_6983().method_7960()
            && isGardenDrop(var1x.method_6983())
            && AddonBoryaState.canAddToMainBag(var1.bag(), var1x.method_6983())
            && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
      );
      var9.sort(Comparator.comparingDouble(var1::method_5858));
      if (var9.isEmpty() || !var4 && !(var1.method_5858((class_1297)var9.get(0)) <= 20.0)) {
         boolean var10 = AddonSkillsData.has(AddonSkill.GARDEN_HARVEST);
         boolean var11 = AddonSkillsData.has(AddonSkill.GARDEN_BERRIES);
         boolean var12 = !AddonBoryaState.findInBagOrChest(var1, GardenWorkLogic::isPlantableSeed, 0).method_7960();
         boolean var13 = !AddonBoryaState.findInBagOrChest(var1, var0 -> var0.method_31574(class_1802.field_8790), 0).method_7960();
         boolean var14 = this.canSpendMoreBoneMeal(var1);
         boolean var15 = !this.findHoeInHandOrBag(var1).method_7960();
         class_1792 var16 = !var4 && this.experimentsThisSession < 1 && this.experimentCooldown <= 0 ? this.pickUntestedFunnyItem(var1, var2) : null;
         boolean var17 = AddonSkillsData.has(AddonSkill.GARDEN_REPLANT);
         boolean var18 = AddonSkillsData.has(AddonSkill.GARDEN_BONEMEAL);
         boolean var19 = this.tilledThisSession < 20 && AddonSkillsData.has(AddonSkill.GARDEN_TILL);
         GardenWorkLogic.ActionType var20 = GardenWorkLogic.ActionType.NONE;
         class_2338 var21 = null;
         double var22 = Double.MAX_VALUE;
         boolean var24 = false;
         boolean var25 = false;
         boolean var26 = false;
         class_2338 var27 = null;
         int var28 = var4 ? 1 : 3;

         for (class_2338 var30 : class_2338.method_10097(var5.method_10069(-var3, -var28, -var3), var5.method_10069(var3, var28, var3))) {
            if (var2.method_8477(var30)) {
               class_2680 var31 = var2.method_8320(var30);
               if (!var31.method_26215() && !AddonBoryaState.isBlockUnreachable(var1, var30)) {
                  double var32 = var30.method_10263() + 0.5 - var1.method_23317();
                  double var34 = var30.method_10260() + 0.5 - var1.method_23321();
                  double var36 = Math.hypot(var32, var34);
                  if (!var4 || !(var36 > 2.45)) {
                     if (var17 && var31.method_27852(class_2246.field_10362) && var2.method_8320(var30.method_10084()).method_26215()) {
                        if (isHydratedFarmland(var2, var30, var31) && hasLightForCrop(var2, var30.method_10084())) {
                           var24 = true;
                           if (var12 && pickBestSeedForPos(var1, var2, var30) != null) {
                              double var54 = var36 - 0.8;
                              if (var54 < var22) {
                                 var22 = var54;
                                 var20 = GardenWorkLogic.ActionType.PLANT_EMPTY;
                                 var21 = var30.method_10062();
                              }
                           } else if (var16 != null) {
                              double var53 = var36 + 1.0;
                              if (var53 < var22) {
                                 var22 = var53;
                                 var20 = GardenWorkLogic.ActionType.EXPERIMENT_PLANT;
                                 var21 = var30.method_10062();
                              }
                           }
                        } else if (var27 == null && var12) {
                           var27 = var30.method_10062();
                        }
                     } else if (var17 && var13 && isPlantableSoulSand(var2, var30, var31)) {
                        double var52 = var36 - 0.8;
                        if (var52 < var22) {
                           var22 = var52;
                           var20 = GardenWorkLogic.ActionType.PLANT_EMPTY;
                           var21 = var30.method_10062();
                        }
                     } else if (var10 && isMatureCrop(var31)) {
                        double var51 = var36 - 1.2;
                        if (var51 < var22) {
                           var22 = var51;
                           var20 = GardenWorkLogic.ActionType.HARVEST_CROP;
                           var21 = var30.method_10062();
                        }
                     } else if (var11 && isMatureSpecial(var2, var30, var31)) {
                        double var50 = var36 - 0.5;
                        if (var50 < var22) {
                           var22 = var50;
                           var20 = GardenWorkLogic.ActionType.HARVEST_SPECIAL;
                           var21 = var30.method_10062();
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
                              var21 = var30.method_10062();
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
                              var21 = var30.method_10062();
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
            && var2.method_8320(var21).method_27852(class_2246.field_10362)) {
            int var43 = this.masteryStage(var2);
            float var48 = var43 == 0 ? 0.3F : (var43 == 1 ? 0.1F : 0.0F);
            if (var2.method_8409().method_43057() < var48) {
               var20 = GardenWorkLogic.ActionType.EXPERIMENT_PLANT;
            }
         }

         if (var20 != GardenWorkLogic.ActionType.NONE && var21 != null) {
            this.fetchedOnceThisIdle = false;
            switch (var20) {
               case HARVEST_CROP:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.HARVEST_CROP, var21, false, "Собирает урожай", class_1802.field_8861);
                  break;
               case HARVEST_SPECIAL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.HARVEST_SPECIAL, var21, false, "Собирает ягоды и плоды", class_1802.field_16998);
                  break;
               case PLANT_EMPTY:
                  class_1792 var47 = pickBestSeedForPos(var1, var2, var21);
                  this.assignBlockWork(
                     var2,
                     var1,
                     GardenWorkLogic.ActionType.PLANT_EMPTY,
                     var21,
                     true,
                     this.masteryStage(var2) >= 3 ? "Быстро засевает грядки" : "Засевает грядки",
                     var47 != null ? var47 : class_1802.field_8317
                  );
                  break;
               case EXPERIMENT_PLANT:
                  this.experimentItem = var16;
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.EXPERIMENT_PLANT, var21, true, "Пробует посадить предмет", var16);
                  break;
               case BONEMEAL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.BONEMEAL, var21, false, "Бережно удобряет посевы", class_1802.field_8324);
                  break;
               case TILL:
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.TILL, var21, true, "Вспахивает грядки у воды", class_1802.field_8609);
            }

            return true;
         } else {
            if (var4) {
               return false;
            }

            if (var27 != null && !this.warnedDryFarmland) {
               this.warnedDryFarmland = true;
               AddonSpeech.speakExact(
                  var1, "дальше 4 блоков от воды грядка сухая, сажаю только где влажно", "спокойно", 3, (String)null, class_243.method_24953(var27)
               );
            }

            if (var25 && var18 && !var14 && this.bonemealUsedThisSession > 0 && !this.warnedBonemealReserve) {
               this.warnedBonemealReserve = true;
               AddonSpeech.speakExact(var1, "хватит пока, остальную костную муку приберегу про запас", "спокойно", 9, (String)null, (class_243)null);
            }

            if (!var9.isEmpty()) {
               this.action = GardenWorkLogic.ActionType.PICKUP_DROP;
               this.targetDrop = (class_1542)var9.get(0);
               this.targetPos = null;
               this.standPos = null;
               AddonBoryaState.setStatus(var1, "Подбирает урожай", ((class_1542)var9.get(0)).method_6983().method_7909());
               return true;
            }

            if (!this.fetchedOnceThisIdle) {
               if (var24 && var17 && !var12) {
                  class_2338 var44 = AddonBoryaState.findNearestStoragePosContaining(var1, var2, var5, 16, GardenWorkLogic::isPlantableSeed);
                  if (var44 != null && !AddonBoryaState.isBlockUnreachable(var1, var44)) {
                     this.fetchKind = GardenWorkLogic.FetchKind.SEEDS;
                     this.fetchedOnceThisIdle = true;
                     this.assignBlockWork(
                        var2, var1, GardenWorkLogic.ActionType.FETCH_SUPPLIES, var44, false, "Идёт за семенами к сундуку", class_1802.field_8317
                     );
                     AddonSpeech.speakExact(var1, "семена кончились, щас из сундука возьму", "спокойно", 3, (String)null, class_243.method_24953(var44));
                     return true;
                  }
               }

               if (var26 && var19 && var12 && !var15) {
                  class_2338 var45 = AddonBoryaState.findNearestStoragePosContaining(var1, var2, var5, 16, var0 -> var0.method_7909() instanceof class_1794);
                  if (var45 != null && !AddonBoryaState.isBlockUnreachable(var1, var45)) {
                     this.fetchKind = GardenWorkLogic.FetchKind.HOE;
                     this.fetchedOnceThisIdle = true;
                     this.assignBlockWork(
                        var2, var1, GardenWorkLogic.ActionType.FETCH_SUPPLIES, var45, false, "Идёт за мотыгой к сундуку", class_1802.field_8609
                     );
                     return true;
                  }
               }
            }

            if (this.actionsDone > 0 && AddonSkillsData.has(AddonSkill.GARDEN_AUTO) && hasMainBagGardenProduce(var1)) {
               class_2338 var46 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var5, 16);
               if (var46 != null && !AddonBoryaState.isBlockUnreachable(var1, var46)) {
                  this.assignBlockWork(var2, var1, GardenWorkLogic.ActionType.STASH, var46, false, "Складывает урожай в сундук", class_1802.field_8106);
                  return true;
               }
            }

            return false;
         }
      } else {
         this.action = GardenWorkLogic.ActionType.PICKUP_DROP;
         this.targetDrop = (class_1542)var9.get(0);
         this.targetPos = null;
         this.standPos = null;
         AddonBoryaState.setStatus(var1, "Подбирает урожай", ((class_1542)var9.get(0)).method_6983().method_7909());
         return true;
      }
   }

   private void assignBlockWork(class_3218 var1, BoryaEntity var2, GardenWorkLogic.ActionType var3, class_2338 var4, boolean var5, String var6, class_1792 var7) {
      this.action = var3;
      this.targetPos = var4;
      this.targetDrop = null;
      this.standPos = this.computeBestStandPos(var1, var2, var4, var5);
      AddonBoryaState.setStatus(var2, var6, var7);
   }

   private class_1792 pickUntestedFunnyItem(BoryaEntity var1, class_3218 var2) {
      AddonSkillsData var3 = AddonSkillsData.get(var2.method_8503());
      if (var3 != null && var3.plantedCount < 25) {
         class_1263 var4 = var1.bag();
         int var5 = AddonBoryaState.mainBagLimit(var4);

         for (int var6 = 0; var6 < var5; var6++) {
            class_1799 var7 = var4.method_5438(var6);
            if (!var7.method_7960()) {
               class_1792 var8 = var7.method_7909();
               if (!isPlantableSeed(var7)
                  && !(var8 instanceof class_1831)
                  && !(var8 instanceof class_1738)
                  && var8 != class_1802.field_8324
                  && var8 != class_1802.field_8868
                  && var8 != class_1802.field_8550) {
                  boolean var9 = !(var8 instanceof class_1747)
                     || var8 == class_1802.field_20412
                     || var8 == class_1802.field_8831
                     || var8 == class_1802.field_8858;
                  if (var9) {
                     String var10 = class_7923.field_41178.method_10221(var8).toString();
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

   private void speakExperimentThought(BoryaEntity var1, class_1792 var2) {
      if (var2 == class_1802.field_8279) {
         AddonSpeech.speakExact(var1, "погоди, а если яблоко закопать, яблоня вырастет?! щас проверю", "вопрос", 8, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_8229) {
         AddonSpeech.speakExact(var1, "если пшеница растёт из земли, то и хлеб должен. логично же", "вопрос", 8, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_8803) {
         AddonSpeech.speakExact(var1, "а вдруг если посадить яйцо, вырастет куриный куст?! дай попробую", "вопрос", 6, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_20412) {
         AddonSpeech.speakExact(var1, "интересно, а каменное дерево бывает? щас воткну булыжник", "вопрос", 8, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_8600) {
         AddonSpeech.speakExact(var1, "палка почти как саженец. а ну ка, воткну в грядку", "вопрос", 8, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_8713) {
         AddonSpeech.speakExact(var1, "хм, чёрный камешек похож на большое семечко. попробую посадить", "вопрос", 3, (String)null, (class_243)null);
      } else if (var2 == class_1802.field_8512) {
         AddonSpeech.speakExact(var1, "обычная картошка растёт, а печёная сразу горячей вырастет?!", "вопрос", 6, (String)null, (class_243)null);
      } else {
         AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_EXP_THINK, (class_243)null, true, 120L);
      }
   }

   private void onSeedPlanted(BoryaEntity var1, class_3218 var2, class_1792 var3, class_2338 var4) {
      awardXp(var2, 1);
      AddonSkillsData var5 = AddonSkillsData.get(var2.method_8503());
      if (var5 != null) {
         String var6 = class_7923.field_41178.method_10221(var3).toString();
         boolean var7 = !var5.learnedSeeds.contains(var6);
         int var8 = var5.recordPlanted(var6);
         if (var7) {
            var2.method_14199(class_2398.field_11211, var4.method_10263() + 0.5, var4.method_10264() + 0.6, var4.method_10260() + 0.5, 8, 0.3, 0.2, 0.3, 0.05);
            AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_FIRST_SEED_SUCCESS, class_243.method_24953(var4), true, 140L);
         } else if (var8 == 8) {
            AddonSpeech.speakExact(var1, "глянь как я наловчился! уже намного быстрее сажаю", "радость", 9, (String)null, (class_243)null);
         } else if (var8 == 25) {
            AddonSpeech.speakExact(var1, "ого, лапы уже сами всё помнят, грядка за грядкой летит", "радость", 9, (String)null, (class_243)null);
         } else if (var8 == 60) {
            AddonSpeech.speakExact(var1, "всё, теперь я настоящий мастер огорода! грядки за секунду", "радость", 9, (String)null, (class_243)null);
         }
      }
   }

   private static boolean isStandingOnFarmland(BoryaEntity var0, class_3218 var1) {
      class_2338 var2 = var0.method_24515();
      return var1.method_8320(var2).method_27852(class_2246.field_10362) || var1.method_8320(var2.method_10074()).method_27852(class_2246.field_10362);
   }

   private boolean performHarvestCrop(BoryaEntity var1, class_3218 var2) {
      class_2680 var3 = var2.method_8320(this.targetPos);
      if (!isMatureCrop(var3)) {
         return false;
      }

      List var4 = class_2248.method_9609(var3, var2, this.targetPos, (class_2586)null, var1, var1.method_6047());
      var2.method_14199(
         new class_2388(class_2398.field_11217, var3),
         this.targetPos.method_10263() + 0.5,
         this.targetPos.method_10264() + 0.4,
         this.targetPos.method_10260() + 0.5,
         10,
         0.25,
         0.2,
         0.25,
         0.06
      );
      var2.method_8651(this.targetPos, false, var1);

      for (class_1799 var6 : var4) {
         if (!var6.method_7960()) {
            class_2248.method_9577(var2, this.targetPos, var6.method_7972());
         }
      }

      this.applyMasterHarvestBonus(var1, var2, this.targetPos, var4);
      awardXp(var2, 1);
      if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)) {
         class_1792 var7 = seedForCropBlock(var3.method_26204());
         if (var7 != null && !AddonBoryaState.findInBagOrChest(var1, var1x -> var1x.method_31574(var7), 0).method_7960()) {
            this.pendingReplantBlock = var3.method_26204();
            this.pendingReplantSeed = var7;
            return true;
         }
      }

      return false;
   }

   private void performHarvestSpecial(BoryaEntity var1, class_3218 var2) {
      class_2680 var3 = var2.method_8320(this.targetPos);
      if (var3.method_26204() instanceof class_3830) {
         int var4 = (Integer)var3.method_11654(class_3830.field_17000);
         if (var4 >= 2) {
            int var5 = (var4 == 3 ? 2 : 1) + var2.method_8409().method_43048(2);
            class_2248.method_9577(var2, this.targetPos, new class_1799(class_1802.field_16998, var5));
            var2.method_8652(this.targetPos, (class_2680)var3.method_11657(class_3830.field_17000, 1), 2);
            var2.method_8396((class_1657)null, this.targetPos, class_3417.field_17617, class_3419.field_15245, 0.9F, 1.0F);
            this.applyMasterHarvestBonus(var1, var2, this.targetPos, List.of(new class_1799(class_1802.field_16998)));
            awardXp(var2, 1);
         }
      } else if (class_5803.method_33618(var3)) {
         class_2248.method_9577(var2, this.targetPos, new class_1799(class_1802.field_28659, 1));
         var2.method_8652(this.targetPos, (class_2680)var3.method_11657(class_5803.field_28688, false), 2);
         var2.method_8396((class_1657)null, this.targetPos, class_3417.field_28575, class_3419.field_15245, 0.9F, 1.0F);
         awardXp(var2, 1);
      } else if (var3.method_27852(class_2246.field_10424) && var2.method_8320(this.targetPos.method_10074()).method_27852(class_2246.field_10424)) {
         class_2338 var9 = this.targetPos;

         while (var2.method_8320(var9.method_10084()).method_27852(class_2246.field_10424)) {
            var9 = var9.method_10084();
         }

         while (var9.method_10264() >= this.targetPos.method_10264() && var2.method_8320(var9).method_27852(class_2246.field_10424)) {
            var2.method_8651(var9, false, var1);
            class_2248.method_9577(var2, var9, new class_1799(class_1802.field_17531, 1));
            var9 = var9.method_10074();
         }

         awardXp(var2, 2);
      } else if (var3.method_27852(class_2246.field_46283) || var3.method_27852(class_2246.field_46282)) {
         List var8 = class_2248.method_9609(var3, var2, this.targetPos, (class_2586)null, var1, var1.method_6047());
         var2.method_8651(this.targetPos, false, var1);

         for (class_1799 var6 : var8) {
            if (!var6.method_7960()) {
               class_2248.method_9577(var2, this.targetPos, var6.method_7972());
            }
         }

         this.applyMasterHarvestBonus(var1, var2, this.targetPos, var8);
         awardXp(var2, 2);
      } else if (var3.method_26204() instanceof class_2282 && (Integer)var3.method_11654(class_2282.field_10779) >= 2) {
         class_2350 var7 = (class_2350)var3.method_11654(class_2282.field_11177);
         var2.method_8651(this.targetPos, false, var1);
         class_2248.method_9577(var2, this.targetPos, new class_1799(class_1802.field_8116, 3));
         if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)
            && AddonBoryaState.consumeOneFromBagOrChest(var1, var0 -> var0.method_31574(class_1802.field_8116), 0)) {
            var2.method_8652(
               this.targetPos,
               (class_2680)((class_2680)class_2246.field_10302.method_9564().method_11657(class_2282.field_11177, var7))
                  .method_11657(class_2282.field_10779, 0),
               3
            );
         }

         awardXp(var2, 2);
      }
   }

   private void performPlantEmpty(BoryaEntity var1, class_3218 var2) {
      class_2680 var3 = var2.method_8320(this.targetPos);
      if (isPlantableSoilTile(var2, this.targetPos, var3)) {
         class_1792 var4 = pickBestSeedForPos(var1, var2, this.targetPos);
         if (var4 != null) {
            class_2248 var5 = var4 == class_1802.field_8790 ? class_2246.field_9974 : cropBlockForSeed(var4);
            if (var5 != null && AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> var1x.method_31574(var4), 0)) {
               var2.method_8652(this.targetPos.method_10084(), var5.method_9564(), 3);
               this.plantedThisSession.add(this.targetPos.method_10084().method_10062());
               var2.method_14199(
                  new class_2388(class_2398.field_11217, var3),
                  this.targetPos.method_10263() + 0.5,
                  this.targetPos.method_10264() + 1.05,
                  this.targetPos.method_10260() + 0.5,
                  5,
                  0.18,
                  0.05,
                  0.18,
                  0.02
               );
               var2.method_8396((class_1657)null, this.targetPos.method_10084(), class_3417.field_17611, class_3419.field_15245, 0.7F, 1.05F);
               this.onSeedPlanted(var1, var2, var4, this.targetPos.method_10084());
            }
         }
      }
   }

   private void performBoneMeal(BoryaEntity var1, class_3218 var2) {
      if (this.canSpendMoreBoneMeal(var1)) {
         class_2680 var3 = var2.method_8320(this.targetPos);
         if (this.isEligibleForSmartBonemeal(var2, this.targetPos, var3)) {
            boolean var4 = AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && var2.method_8409().method_43057() < 0.25F;
            if (var4) {
               if (AddonBoryaState.findInBagOrChest(var1, var0 -> var0.method_31574(class_1802.field_8324), 0).method_7960()) {
                  return;
               }
            } else if (!AddonBoryaState.consumeOneFromBagOrChest(var1, var0 -> var0.method_31574(class_1802.field_8324), 0)) {
               return;
            }

            class_2256 var5 = (class_2256)var3.method_26204();
            var5.method_9652(var2, var2.method_8409(), this.targetPos, var3);
            this.bonemealedThisSession.add(this.targetPos.method_10062());
            this.bonemealUsedThisSession++;
            var2.method_14199(
               class_2398.field_11211,
               this.targetPos.method_10263() + 0.5,
               this.targetPos.method_10264() + 0.5,
               this.targetPos.method_10260() + 0.5,
               10,
               0.35,
               0.3,
               0.35,
               0.05
            );
            var2.method_8396((class_1657)null, this.targetPos, class_3417.field_33433, class_3419.field_15245, 0.8F, 1.0F);
            if (isMatureCrop(var2.method_8320(this.targetPos))) {
               var1.eyes().лицоРеплики(6, 2.4F);
            }

            awardXp(var2, 2);
         }
      }
   }

   private boolean performTill(BoryaEntity var1, class_3218 var2) {
      class_2680 var3 = var2.method_8320(this.targetPos);
      if (!isTillableNearGarden(var2, this.targetPos, var3, this.orderOrigin)) {
         return false;
      }

      class_1799 var4 = this.findHoeInHandOrBag(var1);
      if (var4.method_7960()) {
         return false;
      }

      var2.method_8652(this.targetPos, class_2246.field_10362.method_9564(), 3);
      var2.method_14199(
         new class_2388(class_2398.field_11217, class_2246.field_10566.method_9564()),
         this.targetPos.method_10263() + 0.5,
         this.targetPos.method_10264() + 1.02,
         this.targetPos.method_10260() + 0.5,
         8,
         0.22,
         0.08,
         0.22,
         0.05
      );
      this.tilledThisSession++;
      var2.method_8396((class_1657)null, this.targetPos, class_3417.field_14846, class_3419.field_15245, 0.9F, 1.0F);
      boolean var5 = AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && var2.method_8409().method_43057() < 0.5F;
      if (!var5 && var4.method_7963()) {
         int var6 = 0;

         try {
            Optional var7 = var2.method_30349().method_30530(class_7924.field_41265).method_40264(class_1893.field_9119);
            var6 = var7.<Integer>map(var1x -> class_1890.method_8225(var1x, var4)).orElse(0);
         } catch (Throwable var8) {
         }

         if (var6 <= 0 || var2.method_8409().method_43048(var6 + 1) == 0) {
            var4.method_7974(var4.method_7919() + 1);
            if (var4.method_7919() >= var4.method_7936()) {
               var4.method_7934(1);
               var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15075, class_3419.field_15254, 0.8F, 1.0F);
            }

            var1.bag().method_5431();
         }
      }

      awardXp(var2, 2);
      if (AddonSkillsData.has(AddonSkill.GARDEN_REPLANT)) {
         class_1792 var9 = pickBestSeedForPos(var1, var2, this.targetPos);
         if (var9 != null) {
            class_2248 var10 = cropBlockForSeed(var9);
            if (var10 != null) {
               this.pendingReplantBlock = var10;
               this.pendingReplantSeed = var9;
               return true;
            }
         }
      }

      return false;
   }

   private void performPickupDrop(BoryaEntity var1, class_3218 var2) {
      if (this.targetDrop != null && this.targetDrop.method_5805() && !this.targetDrop.method_6983().method_7960()) {
         int var3 = this.targetDrop.method_6983().method_7947();
         class_1799 var4 = var1.stow(this.targetDrop.method_6983().method_7972());
         if (var4.method_7960()) {
            var1.method_6103(this.targetDrop, var3);
            this.targetDrop.method_31472();
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.55F, 1.25F);
         } else if (var4.method_7947() < var3) {
            var1.method_6103(this.targetDrop, var3 - var4.method_7947());
            this.targetDrop.method_6979(var4);
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.55F, 1.25F);
         } else {
            AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.method_5667());
         }

         this.targetDrop = null;
      }
   }

   private void performFetchSupplies(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null) {
         class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            Predicate var4;
            byte var5;
            switch (this.fetchKind) {
               case SEEDS:
                  var4 = GardenWorkLogic::isPlantableSeed;
                  var5 = 32;
                  break;
               case HOE:
                  var4 = var0 -> var0.method_7909() instanceof class_1794;
                  var5 = 1;
                  break;
               default:
                  throw new MatchException((String)null, (Throwable)null);
            }

            int var6 = AddonBoryaState.pullMatchingFromContainer(var1, var3, var4, var5);
            if (var6 > 0) {
               var2.method_8396((class_1657)null, this.targetPos, class_3417.field_14823, class_3419.field_15245, 0.55F, 1.0F);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   private void performStash(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null) {
         class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, GardenWorkLogic::isGardenProduce, 0);
            if (var4 > 0) {
               var2.method_8396((class_1657)null, this.targetPos, class_3417.field_14823, class_3419.field_15245, 0.6F, 1.0F);
               AddonSpeech.speak(var1, AddonSpeech.Group.GARDEN_WORK_CHATTER, (class_243)null, false, 400L);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   private void applyMasterHarvestBonus(BoryaEntity var1, class_3218 var2, class_2338 var3, List<class_1799> var4) {
      if (AddonSkillsData.has(AddonSkill.GARDEN_GOLDEN) && !var4.isEmpty() && var2.method_8409().method_43057() < 0.35F) {
         AddonBoryaState.stowOrDrop(var1, new class_1799(((class_1799)var4.get(0)).method_7909(), 1));
         var2.method_14199(class_2398.field_11211, var3.method_10263() + 0.5, var3.method_10264() + 0.6, var3.method_10260() + 0.5, 4, 0.25, 0.2, 0.25, 0.03);
      }
   }

   private class_1799 findHoeInHandOrBag(BoryaEntity var1) {
      class_1799 var2 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.method_7909() instanceof class_1794, 0);
      if (!var2.method_7960()) {
         return var2;
      }

      if (this.heldPropItem == null && !AddonBoryaState.of(var1).holdingVisualProp) {
         class_1799 var3 = var1.method_6047();
         if (!var3.method_7960() && var3.method_7909() instanceof class_1794) {
            return var3;
         }
      } else if (!this.savedMainHand.method_7960() && this.savedMainHand.method_7909() instanceof class_1794) {
         return this.savedMainHand;
      }

      return class_1799.field_8037;
   }

   private static boolean hasMainBagGardenProduce(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      int var2 = AddonBoryaState.mainBagLimit(var1);

      for (int var3 = 0; var3 < var2; var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (!var4.method_7960() && isGardenProduce(var4)) {
            return true;
         }
      }

      return false;
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, 16.0);
   }

   private static void awardXp(class_3218 var0, int var1) {
      AddonSkillsData var2 = AddonSkillsData.get(var0.method_8503());
      if (var2 != null) {
         var2.addXp(var0.method_8503(), AddonBranch.GARDEN, var1);
      }
   }

   public static boolean isMatureCrop(class_2680 var0) {
      if (var0.method_26204() instanceof class_2302 var2) {
         return var2.method_9825(var0);
      } else {
         return var0.method_26204() instanceof class_2421 ? (Integer)var0.method_11654(class_2421.field_11306) >= 3 : false;
      }
   }

   private static boolean isMatureSpecial(class_1937 var0, class_2338 var1, class_2680 var2) {
      if (var2.method_26204() instanceof class_3830) {
         return (Integer)var2.method_11654(class_3830.field_17000) >= 2;
      }

      if (class_5803.method_33618(var2)) {
         return true;
      }

      if (var2.method_27852(class_2246.field_10424)) {
         return var0.method_8320(var1.method_10074()).method_27852(class_2246.field_10424);
      }

      if (var2.method_26204() instanceof class_2282) {
         return (Integer)var2.method_11654(class_2282.field_10779) >= 2;
      }

      if (var2.method_27852(class_2246.field_46283) || var2.method_27852(class_2246.field_46282)) {
         for (class_2350 var4 : class_2353.field_11062) {
            class_2680 var5 = var0.method_8320(var1.method_10093(var4));
            if (var5.method_27852(class_2246.field_46285)
               || var5.method_27852(class_2246.field_46284)
               || var5.method_27852(class_2246.field_46287)
               || var5.method_27852(class_2246.field_46286)) {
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

      class_1263 var1 = var0.bag();
      int var2 = 0;
      int var3 = AddonBoryaState.mainBagLimit(var1);

      for (int var4 = 0; var4 < var3; var4++) {
         class_1799 var5 = var1.method_5438(var4);
         if (!var5.method_7960() && var5.method_31574(class_1802.field_8324)) {
            var2 += var5.method_7947();
         }
      }

      return var2;
   }

   private boolean canSpendMoreBoneMeal(BoryaEntity var1) {
      return this.bonemealBudget > 0 && this.bonemealUsedThisSession < this.bonemealBudget
         ? var1 == null || countBoneMealInBag(var1) > this.bonemealReserve
         : false;
   }

   private boolean isEligibleForSmartBonemeal(class_3218 var1, class_2338 var2, class_2680 var3) {
      if (!this.bonemealedThisSession.contains(var2) && !this.plantedThisSession.contains(var2)) {
         class_2248 var4 = var3.method_26204();
         if (var4 instanceof class_2302 var7) {
            if (!var7.method_9825(var3) && var7.method_9651(var1, var2, var3)) {
               class_2338 var6 = var2.method_10074();
               return isHydratedFarmland(var1, var6, var1.method_8320(var6));
            } else {
               return false;
            }
         } else {
            return !(var4 instanceof class_3830 var5) ? false : (Integer)var3.method_11654(class_3830.field_17000) < 2 && var5.method_9651(var1, var2, var3);
         }
      } else {
         return false;
      }
   }

   private static boolean isHalfGrownCrop(class_2680 var0) {
      return var0.method_26204() instanceof class_2302 var2 ? var2.method_9829(var0) >= var2.method_9827() / 2 : false;
   }

   private static class_2338 findNearestHydratingWater(class_1937 var0, class_2338 var1) {
      class_2338 var2 = null;
      int var3 = Integer.MAX_VALUE;

      for (class_2338 var5 : class_2338.method_10097(var1.method_10069(-4, 0, -4), var1.method_10069(4, 1, 4))) {
         if (var0.method_8477(var5) && var0.method_8316(var5).method_15767(class_3486.field_15517)) {
            int var6 = Math.max(Math.abs(var5.method_10263() - var1.method_10263()), Math.abs(var5.method_10260() - var1.method_10260()));
            if (var6 < var3) {
               var3 = var6;
               var2 = var5.method_10062();
               if (var6 <= 1) {
                  break;
               }
            }
         }
      }

      return var2;
   }

   private static boolean hasHydratingWater(class_1937 var0, class_2338 var1) {
      return findNearestHydratingWater(var0, var1) != null;
   }

   private static int waterChebyshevDistance(class_1937 var0, class_2338 var1) {
      class_2338 var2 = findNearestHydratingWater(var0, var1);
      return var2 == null ? -1 : Math.max(Math.abs(var2.method_10263() - var1.method_10263()), Math.abs(var2.method_10260() - var1.method_10260()));
   }

   private static boolean isHydratedFarmland(class_1937 var0, class_2338 var1, class_2680 var2) {
      if (!var2.method_27852(class_2246.field_10362)) {
         return false;
      } else {
         return var2.method_28498(class_2344.field_11009) && var2.method_11654(class_2344.field_11009) > 0 ? true : hasHydratingWater(var0, var1);
      }
   }

   private static boolean hasLightForCrop(class_3218 var0, class_2338 var1) {
      return var0.method_8311(var1) || var0.method_22335(var1, 0) >= 8;
   }

   private static boolean isPlantableSoulSand(class_1937 var0, class_2338 var1, class_2680 var2) {
      if (var2.method_27852(class_2246.field_10114) && var0.method_8320(var1.method_10084()).method_26215()) {
         for (class_2350 var4 : class_2353.field_11062) {
            if (var0.method_8320(var1.method_10093(var4).method_10084()).method_27852(class_2246.field_9974)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isPlantableSoilTile(class_3218 var0, class_2338 var1, class_2680 var2) {
      return isHydratedFarmland(var0, var1, var2) && var0.method_8320(var1.method_10084()).method_26215() && hasLightForCrop(var0, var1.method_10084())
         ? true
         : isPlantableSoulSand(var0, var1, var2);
   }

   private static boolean isSmallIrrigationWater(class_1937 var0, class_2338 var1) {
      HashSet var2 = new HashSet();
      ArrayDeque var3 = new ArrayDeque();
      class_2338 var4 = var1.method_10062();
      var2.add(var4);
      var3.add(var4);

      while (!var3.isEmpty()) {
         class_2338 var5 = (class_2338)var3.poll();

         for (class_2350 var7 : class_2353.field_11062) {
            class_2338 var8 = var5.method_10093(var7);
            if (!var2.contains(var8) && var0.method_8477(var8) && var0.method_8316(var8).method_15767(class_3486.field_15517)) {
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

   private static int countAdjacentFarmland(class_1937 var0, class_2338 var1) {
      int var2 = 0;

      for (class_2350 var4 : class_2353.field_11062) {
         if (var0.method_8320(var1.method_10093(var4)).method_27852(class_2246.field_10362)) {
            var2++;
         }
      }

      return var2;
   }

   private static boolean isNearStructureObstacle(class_1937 var0, class_2338 var1) {
      class_2338 var2 = var1.method_10084();

      for (class_2350 var4 : class_2353.field_11062) {
         class_2248 var5 = var0.method_8320(var2.method_10093(var4)).method_26204();
         if (var5 instanceof class_2323 || var5 instanceof class_2281 || var5 instanceof class_3708 || var5 instanceof class_2349 || var5 instanceof class_2244
            )
          {
            return true;
         }
      }

      return false;
   }

   private static boolean isTillableNearGarden(class_3218 var0, class_2338 var1, class_2680 var2, class_2338 var3) {
      if (!var2.method_27852(class_2246.field_10219) && !var2.method_27852(class_2246.field_10566)) {
         return false;
      } else if (!var0.method_8320(var1.method_10084()).method_26215()) {
         return false;
      } else if (!hasLightForCrop(var0, var1.method_10084())) {
         return false;
      } else if (isNearStructureObstacle(var0, var1)) {
         return false;
      } else {
         class_2338 var4 = findNearestHydratingWater(var0, var1);
         if (var4 == null) {
            return false;
         } else {
            return countAdjacentFarmland(var0, var1) > 0 ? true : var3 != null && var1.method_10262(var3) <= 42.0 && isSmallIrrigationWater(var0, var4);
         }
      }
   }

   private static class_1792 pickBestSeedForPos(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var1.method_8320(var2).method_27852(class_2246.field_10114)) {
         return !AddonBoryaState.findInBagOrChest(var0, var0x -> var0x.method_31574(class_1802.field_8790), 0).method_7960() ? class_1802.field_8790 : null;
      }

      for (class_2350 var4 : class_2353.field_11062) {
         class_2248 var5 = var1.method_8320(var2.method_10084().method_10093(var4)).method_26204();
         class_1792 var6 = seedForCropBlock(var5);
         if (var6 != null
            && var6 != class_1802.field_8790
            && (var6 != class_1802.field_46249 && var6 != class_1802.field_46250 || hasOpenFruitSpace(var1, var2))
            && !AddonBoryaState.findInBagOrChest(var0, var1x -> var1x.method_31574(var6), 0).method_7960()) {
            return var6;
         }
      }

      class_1799 var7 = AddonBoryaState.findInBagOrChest(var0, GardenWorkLogic::isStandardCropSeed, 0);
      if (!var7.method_7960()) {
         return var7.method_7909();
      }

      class_1799 var8 = AddonBoryaState.findInBagOrChest(
         var0, var0x -> var0x.method_31574(class_1802.field_46249) || var0x.method_31574(class_1802.field_46250), 0
      );
      return !var8.method_7960() && hasOpenFruitSpace(var1, var2) ? var8.method_7909() : null;
   }

   private static boolean hasOpenFruitSpace(class_1937 var0, class_2338 var1) {
      for (class_2350 var3 : class_2353.field_11062) {
         class_2338 var4 = var1.method_10093(var3);
         class_2680 var5 = var0.method_8320(var4);
         class_2680 var6 = var0.method_8320(var4.method_10084());
         boolean var7 = var5.method_27852(class_2246.field_10566)
            || var5.method_27852(class_2246.field_10219)
            || var5.method_27852(class_2246.field_10362)
            || var5.method_27852(class_2246.field_10253);
         if (var7 && var6.method_26215()) {
            return true;
         }
      }

      return false;
   }

   private static boolean isStandardCropSeed(class_1799 var0) {
      if (var0.method_7960()) {
         return false;
      }

      class_1792 var1 = var0.method_7909();
      return var1 == class_1802.field_8317 || var1 == class_1802.field_8179 || var1 == class_1802.field_8567 || var1 == class_1802.field_8309;
   }

   public static boolean isPlantableSeed(class_1799 var0) {
      return !var0.method_7960() && cropBlockForSeed(var0.method_7909()) != null;
   }

   public static class_2248 cropBlockForSeed(class_1792 var0) {
      if (var0 == class_1802.field_8317) {
         return class_2246.field_10293;
      } else if (var0 == class_1802.field_8179) {
         return class_2246.field_10609;
      } else if (var0 == class_1802.field_8567) {
         return class_2246.field_10247;
      } else if (var0 == class_1802.field_8309) {
         return class_2246.field_10341;
      } else if (var0 == class_1802.field_46249) {
         return class_2246.field_46286;
      } else {
         return var0 == class_1802.field_46250 ? class_2246.field_46287 : null;
      }
   }

   public static class_1792 seedForCropBlock(class_2248 var0) {
      if (var0 == class_2246.field_10293) {
         return class_1802.field_8317;
      } else if (var0 == class_2246.field_10609) {
         return class_1802.field_8179;
      } else if (var0 == class_2246.field_10247) {
         return class_1802.field_8567;
      } else if (var0 == class_2246.field_10341) {
         return class_1802.field_8309;
      } else if (var0 == class_2246.field_46286) {
         return class_1802.field_46249;
      } else if (var0 == class_2246.field_46287) {
         return class_1802.field_46250;
      } else {
         return var0 == class_2246.field_9974 ? class_1802.field_8790 : null;
      }
   }

   public static boolean isGardenProduce(class_1799 var0) {
      if (var0.method_7960()) {
         return false;
      }

      class_1792 var1 = var0.method_7909();
      return var1 == class_1802.field_8861
         || var1 == class_1802.field_8186
         || var1 == class_1802.field_16998
         || var1 == class_1802.field_28659
         || var1 == class_1802.field_8497
         || var1 == class_1802.field_17518
         || var1 == class_1802.field_17531
         || var1 == class_1802.field_8116
         || var1 == class_1802.field_8790
         || var1 == class_1802.field_8635;
   }

   private static boolean isGardenDrop(class_1799 var0) {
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
