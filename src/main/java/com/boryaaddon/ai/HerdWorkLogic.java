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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1296;
import net.minecraft.class_1297;
import net.minecraft.class_1321;
import net.minecraft.class_1429;
import net.minecraft.class_1472;
import net.minecraft.class_1496;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1657;
import net.minecraft.class_1767;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3708;
import net.minecraft.class_4466;
import net.minecraft.class_4985;
import net.minecraft.class_5354;
import net.minecraft.class_5762;
import net.minecraft.class_7924;

public final class HerdWorkLogic {
   private static final Map<class_1767, class_1792> WOOL_BY_COLOR = Map.ofEntries(
      Map.entry(class_1767.field_7952, class_1802.field_19044),
      Map.entry(class_1767.field_7946, class_1802.field_19045),
      Map.entry(class_1767.field_7958, class_1802.field_19046),
      Map.entry(class_1767.field_7951, class_1802.field_19047),
      Map.entry(class_1767.field_7947, class_1802.field_19048),
      Map.entry(class_1767.field_7961, class_1802.field_19049),
      Map.entry(class_1767.field_7954, class_1802.field_19050),
      Map.entry(class_1767.field_7944, class_1802.field_19051),
      Map.entry(class_1767.field_7967, class_1802.field_19052),
      Map.entry(class_1767.field_7955, class_1802.field_19053),
      Map.entry(class_1767.field_7945, class_1802.field_19054),
      Map.entry(class_1767.field_7966, class_1802.field_19055),
      Map.entry(class_1767.field_7957, class_1802.field_19056),
      Map.entry(class_1767.field_7942, class_1802.field_19057),
      Map.entry(class_1767.field_7964, class_1802.field_19058),
      Map.entry(class_1767.field_7963, class_1802.field_19059)
   );
   private HerdWorkLogic.ActionType action = HerdWorkLogic.ActionType.NONE;
   private HerdWorkLogic.Phase phase = HerdWorkLogic.Phase.FIND;
   private class_1297 targetEntity = null;
   private class_2338 targetPos = null;
   private Predicate<class_1799> fetchPred = null;
   private int fetchMax = 16;
   private class_1799 savedMainHand = class_1799.field_8037;
   private class_1792 heldMainPropItem = null;
   private class_1799 savedOffHand = class_1799.field_8037;
   private class_1792 heldOffPropItem = null;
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
      if (!(var1.method_37908() instanceof class_3218 var4)) {
         return false;
      } else {
         if (var1.погиб()
            || var1.вОбмороке()
            || var1.method_6113()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || BoryaPetHelper.isAnyPetSessionActive(var1)
            || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
            return false;
         }

         if (!var2) {
            if (var4.method_27983() != class_1937.field_25179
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

            if (var1.method_37908().method_23886()) {
               return false;
            }

            if (var1.switched("ходить за мной")) {
               return false;
            }

            long var5 = var4.method_8510();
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
      this.savedMainHand = class_1799.field_8037;
      this.heldMainPropItem = null;
      this.savedOffHand = class_1799.field_8037;
      this.heldOffPropItem = null;
      if (var2) {
         AddonBoryaState.setStatus(var1, "Ухаживает за животными", class_1802.field_8861);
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
      this.savedMainHand = class_1799.field_8037;
      this.savedOffHand = class_1799.field_8037;
      var1.stop();
      var1.method_5942().method_6340();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      var2.holdingVisualProp = false;
      var2.statusText = null;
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
         if (var2 && !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.HERD)) {
            return true;
         }

         if (!var2) {
            if (!AddonSkillsData.isAutoHerdEnabled()
               || AddonBoryaState.hasAnyOrder(var1)
               || var1.method_37908().method_23886()
               || var1.switched("ходить за мной")
               || var1.method_37908().method_27983() != class_1937.field_25179) {
               return true;
            }

            if (this.actionsDone >= 8 || this.sessionTicks >= 520) {
               return true;
            }
         } else if (this.actionsDone >= 28 || this.sessionTicks >= 2800) {
            AddonBoryaState.stopOrder(var1);
            AddonSpeech.speakExact(var1, "фух, вроде всех обошёл и покормил. пойду отдохну", "спокойно", 9, (String)null, (class_243)null);
            return true;
         }

         if (this.idleTicks > (var2 ? 40 : 25)) {
            if (var2) {
               AddonBoryaState.stopOrder(var1);
               String var3 = this.actionsDone > 0
                  ? "все накормлены и довольны, делать тут больше нечего"
                  : "глянул двор, но животных рядом нет или корма не хватает";
               AddonSpeech.speakExact(var1, var3, this.actionsDone > 0 ? "радость" : "спокойно", this.actionsDone > 0 ? 9 : 3, (String)null, (class_243)null);
            }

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
            && !(var1.method_37908() instanceof class_3218 var5 && CoreBugFixHooks.hasClearPenAccessToEntity(var1, var5, this.targetEntity))) {
            this.restoreAllHands(var1);
            var1.показывать(false);
         } else {
            this.showPropForAction(var1);
         }
      } else {
         this.idleTicks++;
      }
   }

   private void tickApproach(BoryaEntity var1, class_3218 var2) {
      if (!this.isCurrentTargetValid(var1)) {
         this.resetToFind(var1);
      } else {
         class_2338 var3 = this.targetEntity != null ? this.targetEntity.method_24515() : this.targetPos;
         if (var3 == null) {
            this.resetToFind(var1);
         } else {
            if (this.targetEntity != null && CoreBugFixHooks.tickHerdGateEntry(var1, var2, this.targetEntity)) {
               var1.крадётся(false);
               var1.показывать(false);
               if (++this.approachTicks > 180) {
                  AddonBoryaState.markEntityUnreachable(var1, this.targetEntity.method_5667());
                  var1.stop();
                  var1.method_5942().method_6340();
                  this.resetToFind(var1);
               }

               return;
            }

            class_243 var4 = this.targetEntity != null ? this.targetEntity.method_33571() : class_243.method_24953(var3);
            double var5 = this.targetEntity != null ? var1.method_5858(this.targetEntity) : var1.method_5649(var4.field_1352, var4.field_1351, var4.field_1350);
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

            if (var7 && var11 && this.targetEntity instanceof class_1429 var13 && var5 <= 36.0) {
               var13.method_5988().method_6226(var1, 30.0F, 30.0F);
               if (var5 > 3.6 && this.approachTicks % 12 == 0) {
                  var13.method_5942().method_6335(var1, 1.0);
               }
            }

            boolean var14 = this.targetEntity != null ? var5 <= var9 && var11 : CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.15, 1.65);
            if (!var14) {
               this.approachTicks++;
               if (this.approachTicks > 140) {
                  if (this.targetEntity != null) {
                     AddonBoryaState.markEntityUnreachable(var1, this.targetEntity.method_5667());
                  } else if (this.targetPos != null) {
                     AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
                  }

                  var1.крадётся(false);
                  var1.stop();
                  var1.method_5942().method_6340();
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
                        var1.method_5942().method_6340();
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
               var1.method_5942().method_6340();
               var1.method_5988().method_6230(var4.field_1352, var4.field_1351, var4.field_1350, 20.0F, 20.0F);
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
                     ? 26 + var2.method_8409().method_43048(12)
                     : 15 + var2.method_8409().method_43048(9);
                  this.phase = HerdWorkLogic.Phase.CROUCH_FOCUS;
               } else {
                  boolean var15 = this.targetPos != null && var2.method_8320(this.targetPos).method_26204() instanceof class_3708;
                  var2.method_8396(
                     (class_1657)null, this.targetPos, var15 ? class_3417.field_17604 : class_3417.field_14982, class_3419.field_15245, 0.55F, 1.0F
                  );
                  this.phaseTimer = 14;
                  this.phase = HerdWorkLogic.Phase.CROUCH_FOCUS;
               }
            }
         }
      }
   }

   private void tickCrouchFocus(BoryaEntity var1, class_3218 var2) {
      if (!this.isCurrentTargetValid(var1)) {
         this.resetToFind(var1);
      } else {
         class_243 var3 = this.targetEntity != null ? this.targetEntity.method_33571() : class_243.method_24953(this.targetPos);
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
         if (this.targetEntity instanceof class_1429 var5
            && (
               this.action == HerdWorkLogic.ActionType.FEED_BREED
                  || this.action == HerdWorkLogic.ActionType.FEED_BABY
                  || this.action == HerdWorkLogic.ActionType.FEED_SNACK
            )) {
            var5.method_5988().method_6226(var1, 30.0F, 30.0F);
         }

         if (--this.phaseTimer <= 0) {
            boolean var8 = false;
            boolean var6 = true;
            switch (this.action) {
               case SHEAR:
                  var1.method_6104(class_1268.field_5808);
                  this.performShear(var1, var2);
                  break;
               case FEED_BREED:
               case FEED_BABY:
               case FEED_SNACK:
                  var1.method_6104(class_1268.field_5810);
                  this.performFeed(var1, var2);
                  break;
               case PICKUP:
                  var1.method_6104(class_1268.field_5808);
                  var6 = this.performPickup(var1, var2);
                  break;
               case HEAL:
                  var1.method_6104(class_1268.field_5808);
                  this.performHeal(var1, var2);
                  break;
               case ADMIRE_BABY:
                  this.performAdmireBaby(var1, var2);
                  break;
               case FETCH_SUPPLIES:
                  var1.method_6104(class_1268.field_5808);
                  this.performFetchSupplies(var1, var2);
                  break;
               case STASH:
                  var1.method_6104(class_1268.field_5808);
                  this.performStash(var1, var2);
            }

            if (var6 && this.action != HerdWorkLogic.ActionType.FETCH_SUPPLIES && this.action != HerdWorkLogic.ActionType.STASH) {
               this.actionsDone++;
            }

            if (var8) {
               var1.присесть(false);
               class_3222 var7 = findNearestPlayer(var2, var1);
               if (var7 != null) {
                  var1.eyes().смотреть(var7);
                  var1.method_5988().method_6226(var7, 20.0F, 20.0F);
               }

               var1.eyes().лицоРеплики(9, 2.6F);
               this.phaseTimer = 22;
               this.phase = HerdWorkLogic.Phase.SHOW_RESULT;
            } else {
               var1.присесть(false);
               var1.показывать(false);
               this.restoreOffHand(var1);
               this.phase = HerdWorkLogic.Phase.ADMIRE_PAUSE;
               if (this.actionsDone > 0 && this.actionsDone % 3 == 0 && var2.method_8409().method_43057() < 0.55F) {
                  class_3222 var9 = findNearestPlayer(var2, var1);
                  if (var9 != null) {
                     var1.eyes().смотреть(var9);
                     var1.method_5988().method_6226(var9, 30.0F, 30.0F);
                     var1.eyes().лицоРеплики(9, 2.2F);
                  }

                  this.phaseTimer = 20 + var2.method_8409().method_43048(14);
                  if (var2.method_8409().method_43057() < 0.5F) {
                     AddonSpeech.speak(var1, AddonSpeech.Group.HERD_WORK_CHATTER, (class_243)null, false, 420L);
                  }
               } else {
                  this.phaseTimer = 12 + var2.method_8409().method_43048(10);
               }
            }
         }
      }
   }

   private void tickShowResult(BoryaEntity var1, class_3218 var2) {
      class_3222 var3 = findNearestPlayer(var2, var1);
      if (var3 != null) {
         var1.method_5988().method_6226(var3, 30.0F, 30.0F);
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
         var1.method_5942().method_6340();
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
            this.holdMainProp(var1, new class_1799(class_1802.field_8868));
            break;
         case FEED_BREED:
         case FEED_BABY:
         case FEED_SNACK:
            if (this.targetEntity instanceof class_1429 var6) {
               class_1799 var7 = AddonBoryaState.findInBagOrChest(var1, var1x -> isSafeAnimalFood(var6, var1x), 0);
               if (!var7.method_7960()) {
                  this.holdOffProp(var1, new class_1799(var7.method_7909()));
                  var1.показывать(true);
               }
            }
         case PICKUP:
         default:
            break;
         case HEAL:
            if (this.targetEntity instanceof class_1429 var4) {
               class_1799 var5 = AddonBoryaState.findInBagOrChest(var1, var1x -> isSafeAnimalFood(var4, var1x), 0);
               if (!var5.method_7960()) {
                  this.holdOffProp(var1, new class_1799(var5.method_7909()));
                  var1.показывать(true);
               }
            }
      }
   }

   private void holdMainProp(BoryaEntity var1, class_1799 var2) {
      if (this.heldMainPropItem == null) {
         this.savedMainHand = var1.method_6047().method_7972();
      }

      this.heldMainPropItem = var2.method_7909();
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

   private void restoreAllHands(BoryaEntity var1) {
      if (this.heldMainPropItem != null) {
         if (var1.method_6047().method_31574(this.heldMainPropItem)) {
            var1.method_6122(class_1268.field_5808, this.savedMainHand);
         } else if (!this.savedMainHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.method_7972());
         }

         this.savedMainHand = class_1799.field_8037;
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
         if (this.targetEntity != null && this.targetEntity.method_5805()) {
            return switch (this.action) {
               case SHEAR -> {
                  if (this.targetEntity instanceof class_1472 var12 && var12.method_27072()) {
                     yield true;
                  }

                  yield false;
               }
               case FEED_BREED, FEED_SNACK -> {
                  if (this.targetEntity instanceof class_1429 var13 && var13.method_5618() == 0 && var13.method_6482()) {
                     yield true;
                  }

                  yield false;
               }
               case FEED_BABY -> {
                  if (this.targetEntity instanceof class_1429 var14 && var14.method_6109()) {
                     yield true;
                  }

                  yield false;
               }
               case PICKUP -> {
                  if (this.targetEntity instanceof class_1542 var15
                     && !var15.method_6983().method_7960()
                     && AddonBoryaState.canAddToMainBag(var1.bag(), var15.method_6983())) {
                     yield true;
                  }

                  yield false;
               }
               case HEAL -> {
                  if (this.targetEntity instanceof class_1429 var16 && isSafeFarmAnimal(var16, false) && var16.method_6032() < var16.method_6063()) {
                     yield true;
                  }

                  yield false;
               }
               case ADMIRE_BABY -> {
                  if (this.targetEntity instanceof class_1429 var9 && isSafeFarmAnimal(var9, false) && var9.method_6109()) {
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
            && var1.method_37908() instanceof class_3218 var2
            && AddonBoryaState.resolveStorageContainer(var2, this.targetPos) != null;
      }
   }

   private boolean findNextWork(BoryaEntity var1, double var2, boolean var4) {
      class_3218 var5 = (class_3218)var1.method_37908();
      class_238 var6 = var1.method_5829().method_1009(var2, 5.0, var2);
      if (AddonSkillsData.has(AddonSkill.HERD_EGGS) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 14) {
         boolean var7 = !AddonBoryaState.findInBagOrChest(var1, HerdWorkLogic::isFarmLoot, 0).method_7960();
         if (var7) {
            class_2338 var8 = AddonBoryaState.findNearestStorageWithSpace(var1, var5, var1.method_24515(), 16);
            if (var8 != null) {
               if (var4) {
                  this.action = HerdWorkLogic.ActionType.STASH;
                  this.targetPos = var8;
                  AddonBoryaState.setStatus(var1, "Складывает добычу фермы", class_1802.field_8106);
               }

               return true;
            }
         }
      }

      class_1429 var16 = null;
      boolean var17 = false;
      if (AddonSkillsData.has(AddonSkill.HERD_FEED)) {
         List var9 = var5.method_8390(
            class_1429.class,
            var6,
            var1x -> isSafeFarmAnimal(var1x, true)
               && var1x.method_5618() == 0
               && var1x.method_6482()
               && !(var1x instanceof class_1321)
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
         );
         var9.sort(Comparator.comparingDouble(var1::method_5858));

         for (class_1429 var11 : var9) {
            boolean var12 = var9.stream().anyMatch(var1x -> var1x != var11 && var1x.getClass() == var11.getClass());
            boolean var13 = !var5.method_8390(var11.getClass(), var6, var1x -> var1x != var11 && var1x.method_6479()).isEmpty();
            if (var12 || var13) {
               Predicate var14 = var1x -> isSafeAnimalFood(var11, var1x);
               if (AddonBoryaState.hasOrPullAdjacent(var1, var14, 8, var4)) {
                  class_1799 var15 = AddonBoryaState.findInBagOrChest(var1, var14, 0);
                  if (var4) {
                     this.fetchedOnceThisIdle = false;
                     this.action = HerdWorkLogic.ActionType.FEED_BREED;
                     this.targetEntity = var11;
                     AddonBoryaState.setStatus(var1, "Кормит и разводит животных", var15.method_7960() ? class_1802.field_8861 : var15.method_7909());
                  }

                  return true;
               }

               if (var16 == null) {
                  var16 = var11;
               }
            }
         }

         List var25 = var5.method_8390(
            class_1429.class,
            var6,
            var2x -> isSafeFarmAnimal(var2x, true)
               && var2x.method_6109()
               && !(var2x instanceof class_1321)
               && !this.sessionFedBabies.contains(var2x.method_5667())
               && !AddonBoryaState.isEntityUnreachable(var1, var2x.method_5667())
         );
         var25.sort(Comparator.comparingDouble(var1::method_5858));

         for (class_1429 var32 : var25) {
            Predicate var34 = var1x -> isSafeAnimalFood(var32, var1x);
            if (AddonBoryaState.hasOrPullAdjacent(var1, var34, 4, var4)) {
               class_1799 var36 = AddonBoryaState.findInBagOrChest(var1, var34, 0);
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.FEED_BABY;
                  this.targetEntity = var32;
                  AddonBoryaState.setStatus(var1, "Подкармливает малыша", var36.method_7960() ? class_1802.field_8861 : var36.method_7909());
               }

               return true;
            }

            if (var16 == null) {
               var16 = var32;
            }
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_SHEAR)) {
         List var18 = var5.method_8390(class_1472.class, var6, var1x -> var1x.method_27072() && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667()));
         var18.sort(Comparator.comparingDouble(var1::method_5858));
         if (!var18.isEmpty()) {
            boolean var26 = this.heldMainPropItem != null && !this.savedMainHand.method_7960() && this.savedMainHand.method_31574(class_1802.field_8868)
               || this.heldMainPropItem == null && var1.method_6047().method_31574(class_1802.field_8868);
            if (var26 || AddonBoryaState.hasOrPullAdjacent(var1, var0 -> var0.method_31574(class_1802.field_8868), 1, var4)) {
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.SHEAR;
                  this.targetEntity = (class_1297)var18.get(0);
                  AddonBoryaState.setStatus(var1, "Стрижёт овец", class_1802.field_8868);
               }

               return true;
            }

            var17 = true;
         }
      }

      if (this.lastExplicitOrder && AddonSkillsData.has(AddonSkill.HERD_FEED)) {
         List var19 = var5.method_8390(
            class_1429.class,
            var6,
            var1x -> isSafeFarmAnimal(var1x, true)
               && var1x.method_5618() == 0
               && var1x.method_6482()
               && !(var1x instanceof class_1321)
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
         );
         var19.sort(Comparator.comparingDouble(var1::method_5858));

         for (class_1429 var30 : var19) {
            Predicate var33 = var1x -> isSafeAnimalFood(var30, var1x);
            if (AddonBoryaState.hasOrPullAdjacent(var1, var33, 4, var4)) {
               class_1799 var35 = AddonBoryaState.findInBagOrChest(var1, var33, 0);
               if (var4) {
                  this.fetchedOnceThisIdle = false;
                  this.action = HerdWorkLogic.ActionType.FEED_SNACK;
                  this.targetEntity = var30;
                  AddonBoryaState.setStatus(var1, "Кормит животное с руки", var35.method_7960() ? class_1802.field_8861 : var35.method_7909());
               }

               return true;
            }

            if (var16 == null) {
               var16 = var30;
            }
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_EGGS)) {
         List var20 = var5.method_8390(
            class_1542.class,
            var6,
            var1x -> var1x.method_5805()
               && !var1x.method_6983().method_7960()
               && isFarmLoot(var1x.method_6983())
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
               && AddonBoryaState.canAddToMainBag(var1.bag(), var1x.method_6983())
         );
         var20.sort(Comparator.comparingDouble(var1::method_5858));
         if (!var20.isEmpty()) {
            if (var4) {
               this.fetchedOnceThisIdle = false;
               this.action = HerdWorkLogic.ActionType.PICKUP;
               this.targetEntity = (class_1297)var20.get(0);
               AddonBoryaState.setStatus(var1, "Собирает яйца и шерсть", class_1802.field_8803);
            }

            return true;
         }
      }

      if (AddonSkillsData.has(AddonSkill.HERD_CARE)) {
         List var21 = var5.method_8390(
            class_1429.class,
            var6,
            var1x -> var1x.method_5805()
               && isSafeFarmAnimal(var1x, false)
               && var1x.method_6032() < var1x.method_6063() - 0.5F
               && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
         );
         var21.sort(Comparator.comparingDouble(var1::method_5858));
         if (!var21.isEmpty()) {
            if (var4) {
               this.fetchedOnceThisIdle = false;
               this.action = HerdWorkLogic.ActionType.HEAL;
               this.targetEntity = (class_1297)var21.get(0);
               AddonBoryaState.setStatus(var1, "Лечит животное", class_1802.field_8463);
            }

            return true;
         }
      }

      if (!this.fetchedOnceThisIdle && AddonSkillsData.has(AddonSkill.HERD_AUTO)) {
         if (var16 != null) {
            class_1429 var22 = var16;
            Predicate var28 = var1x -> isSafeAnimalFood(var22, var1x);
            class_2338 var31 = AddonBoryaState.findNearestStoragePosContaining(var1, var5, var1.method_24515(), 16, var28);
            if (var31 != null) {
               if (var4) {
                  this.fetchedOnceThisIdle = true;
                  this.action = HerdWorkLogic.ActionType.FETCH_SUPPLIES;
                  this.targetPos = var31;
                  this.fetchPred = var28;
                  this.fetchMax = 16;
                  AddonBoryaState.setStatus(var1, "Идёт к сундуку за кормом", class_1802.field_8861);
                  AddonSpeech.speakExact(var1, "корм кончился, щас из сундука возьму", "спокойно", 3, (String)null, class_243.method_24953(var31));
               }

               return true;
            }
         }

         if (var17) {
            class_2338 var23 = AddonBoryaState.findNearestStoragePosContaining(
               var1, var5, var1.method_24515(), 16, var0 -> var0.method_31574(class_1802.field_8868)
            );
            if (var23 != null) {
               if (var4) {
                  this.fetchedOnceThisIdle = true;
                  this.action = HerdWorkLogic.ActionType.FETCH_SUPPLIES;
                  this.targetPos = var23;
                  this.fetchPred = var0 -> var0.method_31574(class_1802.field_8868);
                  this.fetchMax = 1;
                  AddonBoryaState.setStatus(var1, "Идёт за ножницами", class_1802.field_8868);
               }

               return true;
            }
         }
      }

      if (this.lastExplicitOrder && this.actionsDone > 0) {
         List var24 = var5.method_8390(
            class_1429.class,
            var6,
            var2x -> isSafeFarmAnimal(var2x, false)
               && var2x.method_6109()
               && !(var2x instanceof class_1321)
               && !this.sessionAdmiredBabies.contains(var2x.method_5667())
               && !AddonBoryaState.isEntityUnreachable(var1, var2x.method_5667())
         );
         var24.sort(Comparator.comparingDouble(var1::method_5858));
         if (!var24.isEmpty()) {
            if (var4) {
               this.action = HerdWorkLogic.ActionType.ADMIRE_BABY;
               this.targetEntity = (class_1297)var24.get(0);
               AddonBoryaState.setStatus(var1, "Любуется малышом", class_1802.field_8880);
            }

            return true;
         }
      }

      return false;
   }

   private void performShear(BoryaEntity var1, class_3218 var2) {
      if (this.targetEntity instanceof class_1472 var4 && var4.method_27072()) {
         class_1799 var5 = AddonBoryaState.findInBagOrChest(var1, var0 -> var0.method_31574(class_1802.field_8868), 0);
         boolean var6 = false;
         boolean var7 = false;
         if (var5.method_7960()) {
            if (this.heldMainPropItem != null && !this.savedMainHand.method_7960() && this.savedMainHand.method_31574(class_1802.field_8868)) {
               var5 = this.savedMainHand;
               var6 = true;
            } else if (this.heldMainPropItem == null && var1.method_6047().method_31574(class_1802.field_8868)) {
               var5 = var1.method_6047();
               var7 = true;
            }
         }

         if (!var5.method_7960()) {
            class_1767 var8 = var4.method_6633();
            class_1792 var9 = WOOL_BY_COLOR.getOrDefault(var8, class_1802.field_19044);
            var4.method_6636(class_3419.field_15254);
            var2.method_14199(
               new class_2392(class_2398.field_11218, new class_1799(var9)),
               var4.method_23317(),
               var4.method_23318() + 0.75,
               var4.method_23321(),
               10,
               0.35,
               0.25,
               0.35,
               0.08
            );
            if (var5.method_7963()) {
               int var10 = 0;

               try {
                  Optional var11 = var2.method_30349().method_30530(class_7924.field_41265).method_40264(class_1893.field_9119);
                  class_1799 var12 = var5;
                  var10 = var11.<Integer>map(var1x -> class_1890.method_8225(var1x, var12)).orElse(0);
               } catch (Throwable var13) {
               }

               if (var10 <= 0 || var2.method_8409().method_43048(var10 + 1) == 0) {
                  var5.method_7974(var5.method_7919() + 1);
                  if (var5.method_7919() >= var5.method_7936()) {
                     var5.method_7934(1);
                     var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15075, class_3419.field_15254, 0.8F, 1.0F);
                     if (var6) {
                        this.savedMainHand = class_1799.field_8037;
                     } else if (var7 && var5.method_7960()) {
                        var1.method_6122(class_1268.field_5808, class_1799.field_8037);
                     }
                  }

                  var1.bag().method_5431();
               }
            }

            if (AddonSkillsData.has(AddonSkill.HERD_BOUNTY)) {
               AddonBoryaState.stowOrDrop(var1, new class_1799(var9, 1 + var2.method_8409().method_43048(2)));
               var2.method_14199(class_2398.field_11211, var4.method_23317(), var4.method_23318() + 0.85, var4.method_23321(), 6, 0.3, 0.3, 0.3, 0.05);
            }

            awardXp(var2, 3);
         }
      }
   }

   private void performFeed(BoryaEntity var1, class_3218 var2) {
      if (this.targetEntity instanceof class_1429 var4) {
         Predicate var5 = var1x -> isSafeAnimalFood(var4, var1x);
         class_1799 var6 = AddonBoryaState.findInBagOrChest(var1, var5, 0);
         if (!var6.method_7960()) {
            class_1799 var7 = new class_1799(var6.method_7909());
            boolean var8 = AddonSkillsData.has(AddonSkill.HERD_MILK) && var2.method_8409().method_43057() < 0.3F;
            if (var8 || AddonBoryaState.consumeOneFromBagOrChest(var1, var5, 0)) {
               class_243 var9 = var4.method_33571().method_1019(var4.method_5720().method_1021(0.35));
               var2.method_14199(
                  new class_2392(class_2398.field_11218, var7), var9.field_1352, var9.field_1351 - 0.1, var9.field_1350, 9, 0.16, 0.12, 0.16, 0.06
               );
               var2.method_8396(
                  (class_1657)null,
                  var4.method_24515(),
                  class_3417.field_20614,
                  class_3419.field_15254,
                  0.8F,
                  1.05F + var2.method_8409().method_43057() * 0.12F
               );
               if (this.action == HerdWorkLogic.ActionType.FEED_BABY && var4.method_6109()) {
                  this.sessionFedBabies.add(var4.method_5667());
                  var4.method_5615(AddonSkillsData.has(AddonSkill.HERD_CARE) ? 60 : 25);
                  var2.method_14199(class_2398.field_11211, var4.method_23317(), var4.method_23318() + 0.65, var4.method_23321(), 8, 0.25, 0.25, 0.25, 0.05);
                  var2.method_14199(class_2398.field_11201, var4.method_23317(), var4.method_23318() + 0.85, var4.method_23321(), 3, 0.2, 0.2, 0.2, 0.04);
                  var1.eyes().лицоРеплики(4, 2.8F);
                  if (var2.method_8409().method_43057() < 0.55F) {
                     AddonSpeech.speakExact(var1, "на, кушай, кроха! расти быстрее", "радость", 4, (String)null, var4.method_33571());
                  }

                  awardXp(var2, 2);
               } else {
                  if (var4.method_6482()) {
                     var4.method_6480((class_1657)null);
                  }

                  var2.method_14199(class_2398.field_11201, var4.method_23317(), var4.method_23318() + 0.9, var4.method_23321(), 6, 0.3, 0.3, 0.3, 0.05);
                  var1.eyes().лицоРеплики(9, 2.4F);
                  if (AddonSkillsData.has(AddonSkill.HERD_BOUNTY)) {
                     List var10 = var2.method_8390(var4.getClass(), var4.method_5829().method_1014(8.0), var1x -> var1x != var4 && var1x.method_6479());
                     if (!var10.isEmpty() && var2.method_8409().method_43057() < 0.35F) {
                        class_1296 var11 = var4.method_5613(var2, (class_1296)var10.get(0));
                        if (var11 != null) {
                           var11.method_7217(true);
                           var11.method_5808(var4.method_23317(), var4.method_23318(), var4.method_23321(), var2.method_8409().method_43057() * 360.0F, 0.0F);
                           var2.method_8649(var11);
                           var2.method_14199(
                              class_2398.field_11220, var4.method_23317(), var4.method_23318() + 1.0, var4.method_23321(), 10, 0.4, 0.4, 0.4, 0.1
                           );
                           AddonSpeech.speakExact(var1, "ого, сразу двойня вылезла! какие милые", "радость", 6, "CELEBRATE_HOP", var4.method_33571());
                        }
                     }
                  }

                  awardXp(var2, 3);
               }
            }
         }
      }
   }

   private void performAdmireBaby(BoryaEntity var1, class_3218 var2) {
      if (this.targetEntity instanceof class_1429 var4 && var4.method_5805()) {
         this.sessionAdmiredBabies.add(var4.method_5667());
         var2.method_14199(class_2398.field_11201, var4.method_23317(), var4.method_23318() + 0.75, var4.method_23321(), 4, 0.25, 0.2, 0.25, 0.03);
         var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.65F, 1.15F);
         AddonSpeech.speak(var1, AddonSpeech.Group.HERD_BABY_BORN, var4.method_33571(), false, 240L);
      }
   }

   private boolean performPickup(BoryaEntity var1, class_3218 var2) {
      if (this.targetEntity instanceof class_1542 var4 && var4.method_5805() && !var4.method_6983().method_7960()) {
         class_1799 var5 = var4.method_6983().method_7972();
         int var6 = var5.method_7947();
         class_1799 var7 = var1.stow(var5);
         if (var7.method_7947() >= var6) {
            AddonBoryaState.markEntityUnreachable(var1, var4.method_5667());
            return false;
         }

         if (var7.method_7960()) {
            var4.method_31472();
         } else {
            var4.method_6979(var7);
         }

         var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.5F, 1.3F);
         awardXp(var2, 1);
         return true;
      } else {
         return false;
      }
   }

   private void performHeal(BoryaEntity var1, class_3218 var2) {
      if (this.targetEntity instanceof class_1429 var4 && var4.method_5805()) {
         var4.method_6025(6.0F);
         var2.method_14199(class_2398.field_11201, var4.method_23317(), var4.method_23318() + 0.9, var4.method_23321(), 6, 0.35, 0.3, 0.35, 0.04);
         var2.method_8396((class_1657)null, var4.method_24515(), class_3417.field_14741, class_3419.field_15254, 0.7F, 1.1F);
         var1.eyes().лицоРеплики(9, 2.5F);
         if (var2.method_8409().method_43057() < 0.5F) {
            AddonSpeech.speakExact(var1, "тише, тише, сейчас всё пройдёт", "спокойно", 9, (String)null, var4.method_33571());
         }

         awardXp(var2, 2);
      }
   }

   private void performFetchSupplies(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null && this.fetchPred != null) {
         class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.pullMatchingFromContainer(var1, var3, this.fetchPred, this.fetchMax);
            if (var4 <= 0) {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }

            boolean var5 = var2.method_8320(this.targetPos).method_26204() instanceof class_3708;
            var2.method_8396((class_1657)null, this.targetPos, var5 ? class_3417.field_17603 : class_3417.field_14823, class_3419.field_15245, 0.55F, 1.0F);
         }
      }
   }

   private void performStash(BoryaEntity var1, class_3218 var2) {
      if (this.targetPos != null) {
         class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.targetPos);
         if (var3 != null) {
            int var4 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, HerdWorkLogic::isFarmLoot, 0);
            boolean var5 = var2.method_8320(this.targetPos).method_26204() instanceof class_3708;
            var2.method_8396((class_1657)null, this.targetPos, var5 ? class_3417.field_17603 : class_3417.field_14823, class_3419.field_15245, 0.6F, 1.0F);
            if (var4 > 0) {
               AddonSpeech.speak(var1, AddonSpeech.Group.HERD_WORK_CHATTER, (class_243)null, false, 400L);
            } else {
               AddonBoryaState.markBlockUnreachable(var1, this.targetPos);
            }
         }
      }
   }

   public static boolean isSafeFarmAnimal(class_1429 var0, boolean var1) {
      if (var0 == null || !var0.method_5805()) {
         return false;
      } else if (!(var0 instanceof class_1569) && !(var0 instanceof class_4985) && !(var0 instanceof class_5762) && !(var0 instanceof class_4466)) {
         return var0 instanceof class_5354 var2 && var2.method_29511() ? false : !var1 || !(var0 instanceof class_1496);
      } else {
         return false;
      }
   }

   public static boolean isSafeAnimalFood(class_1429 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         class_1792 var2 = var1.method_7909();
         return var2 != class_1802.field_8463
               && var2 != class_1802.field_8367
               && var2 != class_1802.field_8071
               && var2 != class_1802.field_8597
               && var2 != class_1802.field_8478
               && var2 != class_1802.field_8323
               && var2 != class_1802.field_8680
               && var2 != class_1802.field_8511
               && var2 != class_1802.field_8233
            ? var0.method_6481(var1)
            : false;
      } else {
         return false;
      }
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1) {
      return CoreBugFixHooks.findOwnedNearestPlayer(var0, var1, 16.0);
   }

   private static void awardXp(class_3218 var0, int var1) {
      AddonSkillsData var2 = AddonSkillsData.get(var0.method_8503());
      if (var2 != null) {
         var2.addXp(var0.method_8503(), AddonBranch.HERD, var1);
      }
   }

   public static boolean isFarmLoot(class_1799 var0) {
      if (var0.method_7960()) {
         return false;
      }

      class_1792 var1 = var0.method_7909();
      return var1 == class_1802.field_8803 || var1 == class_1802.field_8153 || WOOL_BY_COLOR.containsValue(var1);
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
