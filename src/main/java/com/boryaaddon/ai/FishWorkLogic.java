package com.boryaaddon.ai;

import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Optional;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_173;
import net.minecraft.class_1787;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_181;
import net.minecraft.class_1887;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_3708;
import net.minecraft.class_39;
import net.minecraft.class_3922;
import net.minecraft.class_52;
import net.minecraft.class_5321;
import net.minecraft.class_5819;
import net.minecraft.class_7924;
import net.minecraft.class_8567;
import net.minecraft.class_8567.class_8568;

public final class FishWorkLogic {
   private FishWorkLogic.Phase phase = FishWorkLogic.Phase.FIND_SPOT;
   private FishWorkLogic.StorageAction storageAction = FishWorkLogic.StorageAction.NONE;
   private class_2338 shorePos = null;
   private class_2338 waterPos = null;
   private class_2338 storagePos = null;
   private class_1799 savedMainHand = class_1799.field_8037;
   private class_1799 savedOffHand = class_1799.field_8037;
   private boolean holdingRodProp = false;
   private class_1792 heldOffCatch = null;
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
      if (!(var1.method_37908() instanceof class_3218 var4)) {
         return false;
      } else if (!var1.погиб()
         && !var1.вОбмороке()
         && !var1.method_6113()
         && !var1.неДоРазговоров()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && (var2 || !PortalAndDimensionHelper.hasActivePlayerCommand(var1))) {
         if (var2) {
            return AddonSkillsData.has(AddonSkill.FISH_CAST) && AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.FISH);
         }

         if (var4.method_27983() != class_1937.field_25179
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

         if (var4.method_8510() < AddonBoryaState.of(var1).nextCoopFishRetryTick) {
            return false;
         }

         if (findRodInBag(var1).method_7960()) {
            return false;
         }

         class_3222 var5 = findNearbyFishingPlayer(var4, var1, 14.0);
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
      this.savedMainHand = var1.method_6047().method_7972();
      this.savedOffHand = var1.method_6079().method_7972();
      this.holdingRodProp = false;
      this.heldOffCatch = null;
      AddonBoryaState.setStatus(var1, this.coopMode ? "Рыбачит вместе с тобой" : "Рыбачит у воды", class_1802.field_8378);
      if (this.coopMode && var1.method_37908() instanceof class_3218 var4) {
         class_3222 var5 = findNearbyFishingPlayer(var4, var1, 14.0);
         AddonSpeech.speak(var1, AddonSpeech.Group.FISH_COOP_JOIN, var5 != null ? var5.method_33571() : null, true, 160L);
      }
   }

   public void end(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         AddonNetworking.broadcastBobber(var3, var1.method_5628(), false, 0.0, 0.0, 0.0, false);
      }

      this.restoreHands(var1);
      var1.присесть(false);
      var1.показывать(false);
      var1.stop();
      var1.method_5942().method_6340();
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

      if (!var1.method_5805()
         || var1.погиб()
         || var1.вОбмороке()
         || var1.method_6113()
         || var1.method_5765()
         || var1.неДоРазговоров()
         || ElytraFlightHelper.isFlying(var1)
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         || !var2 && PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var2 && (!var1.method_5805() || var1.погиб() || var1.method_6113() || var1.вОбмороке() || var1.method_5765() || ElytraFlightHelper.isFlying(var1))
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
            AddonSpeech.speakExact(var1, "фух, славно порыбачили! весь мешок рыбой пахнет", "радость", 9, (String)null, (class_243)null);
            return true;
         }
      }
   }

   public void tick(BoryaEntity var1, boolean var2) {
      if (var1.method_37908() instanceof class_3218 var4) {
         this.sessionTicks++;
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         if (this.coopMode) {
            class_3222 var5 = findNearbyFishingPlayer(var4, var1, 18.0);
            if (var5 == null) {
               this.coopMissingPlayerTicks++;
               if (this.coopMissingPlayerTicks > 140) {
                  if (this.phase == FishWorkLogic.Phase.WAIT_BITE || this.phase == FishWorkLogic.Phase.BITE_SPLASH) {
                     var4.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15093, class_3419.field_15254, 0.7F, 1.0F);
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

   private void tickFindSpot(BoryaEntity var1, class_3218 var2, boolean var3) {
      if (var2.method_27983() == class_1937.field_25180) {
         if (var3) {
            AddonSpeech.speakExact(var1, "в Аду воды нет, тут не порыбачишь!", "вопрос", 8, (String)null, (class_243)null);
            AddonBoryaState.stopOrder(var1);
         }

         this.finished = true;
      } else {
         if (AddonSkillsData.has(AddonSkill.FISH_STASH) && AddonBoryaState.countOccupiedSlots(var1.bag()) >= 14 && hasMainBagFishLoot(var1)) {
            class_2338 var4 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var1.method_24515(), 16);
            if (var4 != null) {
               this.storageAction = FishWorkLogic.StorageAction.STASH_LOOT;
               this.storagePos = var4;
               this.approachTicks = 0;
               this.repathCooldown = 0;
               this.phase = FishWorkLogic.Phase.WALK_STORAGE;
               boolean var9 = var2.method_8320(var4).method_26204() instanceof class_3708;
               AddonBoryaState.setStatus(
                  var1, var9 ? "Складывает улов в бочку" : "Складывает улов в сундук", var9 ? class_1802.field_16307 : class_1802.field_8106
               );
               return;
            }
         }

         class_1799 var7 = findRodInBag(var1);
         if (var7.method_7960()) {
            if (AddonSkillsData.has(AddonSkill.FISH_STASH) && AddonBoryaState.canAddToMainBag(var1.bag(), new class_1799(class_1802.field_8378))) {
               class_2338 var5 = AddonBoryaState.findNearestStoragePosContaining(
                  var1, var2, var1.method_24515(), 16, var0 -> var0.method_7909() instanceof class_1787
               );
               if (var5 != null) {
                  this.storageAction = FishWorkLogic.StorageAction.FETCH_ROD;
                  this.storagePos = var5;
                  this.approachTicks = 0;
                  this.repathCooldown = 0;
                  this.phase = FishWorkLogic.Phase.WALK_STORAGE;
                  AddonBoryaState.setStatus(var1, "Идёт за удочкой", class_1802.field_8378);
                  return;
               }
            }

            if (!this.warnedNoRod) {
               this.warnedNoRod = true;
               AddonSpeech.speakExact(var1, "мне нужна удочка в мешке! положи удочку и пойдём рыбачить", "вопрос", 8, (String)null, (class_243)null);
            }

            if (var3) {
               AddonBoryaState.stopOrder(var1);
            }

            this.finished = true;
         } else if (this.shorePos != null
            && this.waterPos != null
            && isWalkableDrySpot(var2, this.shorePos)
            && isFishableWater(var2, this.waterPos)
            && var1.method_24515().method_10262(this.shorePos) <= 6.25
            && var1.method_5707(waterSurfacePos(this.waterPos)) <= 42.0) {
            this.holdRod(var1, var7);
            this.beginCast(var1, var2);
         } else {
            if (this.idleTicks > 0 && this.idleTicks % 5 != 0) {
               this.idleTicks++;
               return;
            }

            class_2338 var8 = var1.method_24515();
            if (this.coopMode) {
               class_3222 var6 = findNearbyFishingPlayer(var2, var1, 16.0);
               if (var6 != null) {
                  var8 = var6.method_24515();
               }
            }

            class_2338[] var10 = findBestFishingSpot(var2, var1, var8, this.coopMode ? 8 : 16);
            if (var10 == null) {
               this.idleTicks++;
               if (this.coopMode) {
                  AddonBoryaState.of(var1).nextCoopFishRetryTick = var2.method_8510() + 200L;
                  this.finished = true;
                  return;
               }

               if (!this.warnedNoWater) {
                  this.warnedNoWater = true;
                  AddonSpeech.speakExact(var1, "воды рядом не вижу, отведи меня к речке или озеру!", "вопрос", 8, (String)null, (class_243)null);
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
               AddonBoryaState.setStatus(var1, this.coopMode ? "Идёт рыбачить с тобой" : "Идёт к берегу", class_1802.field_8378);
            }
         }
      }
   }

   private void tickWalkToShore(BoryaEntity var1, class_3218 var2) {
      if (this.shorePos != null && this.waterPos != null && isFishableWater(var2, this.waterPos)) {
         double var3 = this.shorePos.method_10263() + 0.5 - var1.method_23317();
         double var5 = this.shorePos.method_10260() + 0.5 - var1.method_23321();
         double var7 = var3 * var3 + var5 * var5;
         double var9 = Math.abs(this.shorePos.method_10264() - var1.method_23318());
         if (var7 <= 2.2 && var9 <= 1.5) {
            var1.stop();
            var1.method_5942().method_6340();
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

            var1.eyes().смотреть(class_243.method_24953(this.waterPos), false);
         } else {
            AddonBoryaState.markBlockUnreachable(var1, this.shorePos);
            this.shorePos = null;
            this.waterPos = null;
            this.lastWalkDistSq = Double.MAX_VALUE;
            this.noProgressTicks = 0;
            var1.stop();
            var1.method_5942().method_6340();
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

   private void beginCast(BoryaEntity var1, class_3218 var2) {
      var1.stop();
      var1.method_5942().method_6340();
      class_243 var3 = waterSurfacePos(this.waterPos);
      var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
      var1.eyes().смотреть(var3, false);
      this.phaseTimer = 16;
      this.phase = FishWorkLogic.Phase.CAST_ANIM;
   }

   private void tickCastAnim(BoryaEntity var1, class_3218 var2) {
      if (this.waterPos != null && isFishableWater(var2, this.waterPos)) {
         class_243 var3 = waterSurfacePos(this.waterPos);
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            var1.присесть(false);
            var1.method_6104(class_1268.field_5808);
            var2.method_8396(
               (class_1657)null, var1.method_24515(), class_3417.field_14596, class_3419.field_15254, 0.75F, 0.9F + var2.method_8409().method_43057() * 0.2F
            );
            var2.method_14199(class_2398.field_11202, var3.field_1352, var3.field_1351 + 0.05, var3.field_1350, 8, 0.18, 0.08, 0.18, 0.05);
            AddonNetworking.broadcastBobber(var2, var1.method_5628(), true, var3.field_1352, var3.field_1351, var3.field_1350, false);
            class_1799 var4 = findRodInBag(var1);
            this.waitTicksLeft = this.computeWaitTicks(var2, var4, this.waterPos);
            this.wakeAngle = var2.method_8409().method_43057() * (float) (Math.PI * 2);
            this.wakeAngleTicks = 0;
            this.phase = FishWorkLogic.Phase.WAIT_BITE;
            AddonBoryaState.setStatus(var1, this.coopMode ? "Рыбачит рядом" : "Ждёт поклёвку", class_1802.field_8378);
         }
      } else {
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickWaitBite(BoryaEntity var1, class_3218 var2) {
      if (this.waterPos != null
         && isFishableWater(var2, this.waterPos)
         && !findRodInBag(var1).method_7960()
         && var1.method_5707(waterSurfacePos(this.waterPos)) <= 49.0) {
         class_243 var3 = waterSurfacePos(this.waterPos);
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 30.0F, 30.0F);
         var1.eyes().смотреть(var3, false);
         if (this.sessionTicks % 20 == 0) {
            AddonNetworking.broadcastBobber(var2, var1.method_5628(), true, var3.field_1352, var3.field_1351, var3.field_1350, false);
         }

         if (this.waitTicksLeft <= 35 && this.waitTicksLeft > 0) {
            if (this.waitTicksLeft == 35) {
               var1.eyes().лицоРеплики(3, 2.5F);
            }

            this.wakeAngleTicks++;
            float var4 = this.waitTicksLeft / 35.0F;
            float var5 = 0.25F + var4 * 1.45F;
            float var6 = this.wakeAngle + (1.0F - var4) * 0.55F;
            double var7 = var3.field_1352 + Math.cos(var6) * var5;
            double var9 = var3.field_1350 + Math.sin(var6) * var5;
            if (this.waitTicksLeft % 3 == 0) {
               var2.method_14199(class_2398.field_11244, var7, var3.field_1351 + 0.04, var9, 2, 0.06, 0.02, 0.06, 0.01);
            }
         }

         if (--this.waitTicksLeft <= 0) {
            AddonNetworking.broadcastBobber(var2, var1.method_5628(), true, var3.field_1352, var3.field_1351, var3.field_1350, true);
            var2.method_8396(
               (class_1657)null, this.waterPos, class_3417.field_14660, class_3419.field_15254, 0.85F, 1.0F + (var2.method_8409().method_43057() - 0.5F) * 0.2F
            );
            var2.method_14199(class_2398.field_11202, var3.field_1352, var3.field_1351 + 0.08, var3.field_1350, 18, 0.28, 0.12, 0.28, 0.1);
            var2.method_14199(class_2398.field_11241, var3.field_1352, var3.field_1351 + 0.05, var3.field_1350, 6, 0.22, 0.08, 0.22, 0.04);
            var1.eyes().лицоРеплики(6, 2.2F);
            this.phaseTimer = 11;
            this.phase = FishWorkLogic.Phase.BITE_SPLASH;
         }
      } else {
         AddonNetworking.broadcastBobber(var2, var1.method_5628(), false, 0.0, 0.0, 0.0, false);
         var1.присесть(false);
         this.shorePos = null;
         this.waterPos = null;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickBiteSplash(BoryaEntity var1, class_3218 var2) {
      if (this.waterPos != null && isFishableWater(var2, this.waterPos) && !findRodInBag(var1).method_7960()) {
         class_243 var3 = waterSurfacePos(this.waterPos).method_1031(0.0, -0.16, 0.0);
         var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
         if (--this.phaseTimer <= 0) {
            AddonNetworking.broadcastBobber(var2, var1.method_5628(), false, 0.0, 0.0, 0.0, false);
            var1.присесть(false);
            var1.method_6104(class_1268.field_5808);
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15093, class_3419.field_15254, 0.8F, 1.05F);
            this.performCatch(var1, var2);
            this.phaseTimer = 42;
            this.phase = FishWorkLogic.Phase.SHOW_CATCH;
         }
      } else {
         AddonNetworking.broadcastBobber(var2, var1.method_5628(), false, 0.0, 0.0, 0.0, false);
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void tickShowCatch(BoryaEntity var1, class_3218 var2, boolean var3) {
      class_3222 var4 = findNearestPlayer(var2, var1, 14.0);
      if (var4 != null) {
         var1.method_5988().method_6226(var4, 30.0F, 30.0F);
         var1.eyes().смотреть(var4);
      }

      if (--this.phaseTimer <= 0) {
         var1.показывать(false);
         this.restoreOffHand(var1);
         if (var3 && this.catchesDone >= 24 && AddonSkillsData.has(AddonSkill.FISH_STASH)) {
            class_2338 var5 = AddonBoryaState.findNearestStorageWithSpace(var1, var2, var1.method_24515(), 16);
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

   private void tickWalkStorage(BoryaEntity var1, class_3218 var2) {
      if (this.storagePos != null && AddonBoryaState.resolveStorageContainer(var2, this.storagePos) != null) {
         class_243 var3 = class_243.method_24953(this.storagePos);
         if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, this.storagePos, 2.35, 1.8)) {
            var1.stop();
            var1.method_5942().method_6340();
            var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
            boolean var4 = var2.method_8320(this.storagePos).method_26204() instanceof class_3708;
            var2.method_8396((class_1657)null, this.storagePos, var4 ? class_3417.field_17604 : class_3417.field_14982, class_3419.field_15245, 0.6F, 1.0F);
            this.phaseTimer = 14;
            this.phase = FishWorkLogic.Phase.STORAGE_WORK;
         } else if (++this.approachTicks > 110) {
            AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
            this.storagePos = null;
            var1.stop();
            var1.method_5942().method_6340();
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

   private void tickStorageWork(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.storagePos != null) {
            class_1263 var3 = AddonBoryaState.resolveStorageContainer(var2, this.storagePos);
            if (var3 != null) {
               boolean var4 = var2.method_8320(this.storagePos).method_26204() instanceof class_3708;
               var1.method_6104(class_1268.field_5808);
               if (this.storageAction == FishWorkLogic.StorageAction.FETCH_ROD) {
                  int var5 = AddonBoryaState.pullMatchingFromContainer(var1, var3, var0 -> var0.method_7909() instanceof class_1787, 1);
                  if (var5 > 0) {
                     AddonSpeech.speakExact(var1, "взял запасную удочку, возвращаюсь к воде!", "радость", 9, (String)null, (class_243)null);
                  } else {
                     AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
                     AddonSpeech.speakExact(var1, "мешок забит, некуда положить удочку!", "вопрос", 8, (String)null, (class_243)null);
                     if (!this.coopMode) {
                        AddonBoryaState.stopOrder(var1);
                     }

                     this.finished = true;
                  }
               } else if (this.storageAction == FishWorkLogic.StorageAction.STASH_LOOT) {
                  int var6 = AddonBoryaState.depositMatchingToContainer(var1.bag(), var3, FishWorkLogic::isFishLoot, 0);
                  if (var6 > 0) {
                     AddonSpeech.speakExact(
                        var1, var4 ? "сложил улов в бочку, порядок!" : "сложил улов в сундук, порядок!", "спокойно", 9, (String)null, (class_243)null
                     );
                  } else {
                     AddonBoryaState.markBlockUnreachable(var1, this.storagePos);
                  }
               }

               var2.method_8396((class_1657)null, this.storagePos, var4 ? class_3417.field_17603 : class_3417.field_14823, class_3419.field_15245, 0.6F, 1.0F);
            }
         }

         this.storagePos = null;
         this.storageAction = FishWorkLogic.StorageAction.NONE;
         this.phase = FishWorkLogic.Phase.FIND_SPOT;
      }
   }

   private void performCatch(BoryaEntity var1, class_3218 var2) {
      class_1799 var3 = findRodInBag(var1);
      if (!var3.method_7960()) {
         class_5819 var4 = var2.method_8409();
         int var5 = getEnchantLevel(var2, var3, class_1893.field_9114);
         int var6 = getEnchantLevel(var2, var3, class_1893.field_9119);
         int var7 = getEnchantLevel(var2, var3, class_1893.field_9101);
         boolean var8 = isOpenWater(var2, this.waterPos);
         float var9 = var8 ? 0.05F + var5 * 0.022F + (AddonSkillsData.has(AddonSkill.FISH_TREASURE) ? 0.06F : 0.0F) : 0.0F;
         float var10 = Math.max(0.01F, 0.1F - var5 * 0.02F - (AddonSkillsData.has(AddonSkill.FISH_TREASURE) ? 0.04F : 0.0F));
         float var11 = var4.method_43057();
         class_5321 var12 = class_39.field_795;
         String var13;
         if (var11 < var9) {
            var13 = "treasure";
            var12 = class_39.field_854;
         } else if (var11 < var9 + var10) {
            var13 = "junk";
            var12 = class_39.field_266;
         } else {
            var13 = "fish";
            var12 = class_39.field_795;
         }

         class_8567 var14 = new class_8568(var2)
            .method_51874(class_181.field_24424, waterSurfacePos(this.waterPos))
            .method_51874(class_181.field_1229, var3)
            .method_51877(class_181.field_1226, var1)
            .method_51871(var5 + (AddonSkillsData.has(AddonSkill.FISH_MASTER) ? 1.0F : 0.0F))
            .method_51875(class_173.field_1176);
         class_52 var15 = var2.method_8503().method_58576().method_58295(var12);
         ObjectArrayList var16 = var15.method_51878(var14);
         class_1799 var17 = var16.isEmpty() ? new class_1799(class_1802.field_8429) : ((class_1799)var16.get(0)).method_7972();
         boolean var18 = false;
         if (AddonSkillsData.has(AddonSkill.FISH_COOK) && isNearLitCampfire(var2, var1.method_24515(), 12)) {
            if (var17.method_31574(class_1802.field_8429)) {
               var17 = new class_1799(class_1802.field_8373, var17.method_7947());
               var18 = true;
            } else if (var17.method_31574(class_1802.field_8209)) {
               var17 = new class_1799(class_1802.field_8509, var17.method_7947());
               var18 = true;
            }
         }

         boolean var19 = false;
         if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
            if ("fish".equals(var13) && var4.method_43057() < 0.25F) {
               var17.method_7933(1);
               var19 = true;
            }

            if (var8 && "treasure".equals(var13) && var4.method_43057() < 0.14F) {
               class_1792 var21 = switch (var4.method_43048(3)) {
                  case 0 -> class_1802.field_8662;
                  case 1 -> class_1802.field_8434;
                  default -> class_1802.field_8554;
               };
               AddonBoryaState.stowOrDrop(var1, new class_1799(var21, var21 == class_1802.field_8554 ? 1 : 1 + var4.method_43048(2)));
            }
         }

         class_243 var32 = waterSurfacePos(this.waterPos);
         class_243 var33 = var1.method_33571();

         for (int var22 = 1; var22 <= 5; var22++) {
            double var23 = var22 / 6.0;
            double var25 = class_3532.method_16436(var23, var32.field_1352, var33.field_1352);
            double var27 = class_3532.method_16436(var23, var32.field_1351, var33.field_1351) + Math.sin(var23 * Math.PI) * 1.1;
            double var29 = class_3532.method_16436(var23, var32.field_1350, var33.field_1350);
            var2.method_14199(class_2398.field_11202, var25, var27, var29, 3, 0.08, 0.08, 0.08, 0.02);
         }

         var2.method_14199(new class_2392(class_2398.field_11218, var17), var33.field_1352, var33.field_1351, var33.field_1350, 8, 0.22, 0.22, 0.22, 0.07);
         if (var18) {
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_17483, class_3419.field_15245, 0.8F, 1.1F);
            var2.method_14199(class_2398.field_17430, var1.method_23317(), var1.method_23318() + 1.1, var1.method_23321(), 4, 0.18, 0.15, 0.18, 0.02);
         }

         boolean var34 = false;
         if (var18) {
            class_3222 var35 = findNearestPlayer(var2, var1, 8.0);
            if (var35 != null
               && var35.method_5805()
               && !var35.method_7337()
               && !var35.method_7325()
               && var35.method_7344().method_7586() <= 15
               && var17.method_7947() >= 1) {
               class_1799 var24 = var17.method_7971(1);
               if (!var35.method_31548().method_7394(var24)) {
                  var35.method_7328(var24, false);
               }

               var2.method_8396((class_1657)null, var35.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.6F, 1.2F);
               AddonSpeech.speakExact(var1, "держи горячую рыбку прямо с костра!", "радость", 9, (String)null, var35.method_33571());
               var34 = true;
            }
         }

         class_1792 var36 = var17.method_7960() ? class_1802.field_8373 : var17.method_7909();
         this.holdOffCatch(var1, new class_1799(var36));
         if (!var17.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, var17.method_7972());
         }

         boolean var37 = AddonSkillsData.has(AddonSkill.FISH_TREASURE) && var4.method_43057() < 0.35F || var6 > 0 && var4.method_43048(var6 + 1) > 0;
         if (var7 > 0 && var3.method_7986()) {
            var3.method_7974(Math.max(0, var3.method_7919() - 2));
         } else if (!var37 && var3.method_7963()) {
            var3.method_7974(var3.method_7919() + 1);
            if (var3.method_7919() >= var3.method_7936()) {
               var3.method_7934(1);
               this.restoreHands(var1);
               var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15075, class_3419.field_15254, 0.8F, 1.0F);
               AddonSpeech.speakExact(var1, "ой, удочка сломалась!", "испуг", 6, (String)null, (class_243)null);
            }
         }

         var1.bag().method_5431();
         int var38 = "treasure".equals(var13) ? 6 : ("junk".equals(var13) ? 2 : 4);
         if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
            var38 = Math.max(var38 + 1, Math.round(var38 * 1.3F));
         }

         AddonSkillsData var26 = AddonSkillsData.get(var2.method_8503());
         if (var26 != null) {
            var26.addXp(var2.method_8503(), AddonBranch.FISH, var38);
         }

         this.catchesDone++;
         if (!var34) {
            if ("treasure".equals(var13)) {
               var2.method_14199(class_2398.field_11220, var1.method_23317(), var1.method_23318() + 1.2, var1.method_23321(), 10, 0.35, 0.35, 0.35, 0.08);
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_TREASURE, (class_243)null, true, 220L);
            } else if ("junk".equals(var13)) {
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_JUNK, (class_243)null, false, 360L);
            } else if (var19) {
               AddonSpeech.speakExact(var1, "ОГО! сразу две рыбины на один крючок!", "радость", 6, "CELEBRATE_HOP", (class_243)null);
            } else if (var4.method_43057() < 0.38F) {
               AddonSpeech.speak(var1, AddonSpeech.Group.FISH_BORYA_CATCH, (class_243)null, false, 340L);
            } else {
               var1.eyes().лицоРеплики(9, 2.2F);
            }
         }
      }
   }

   private int computeWaitTicks(class_3218 var1, class_1799 var2, class_2338 var3) {
      class_5819 var4 = var1.method_8409();
      int var5 = getEnchantLevel(var1, var2, class_1893.field_9100);
      int var6 = 300 + var4.method_43048(260) - var5 * 45;
      if (AddonSkillsData.has(AddonSkill.FISH_QUICK)) {
         var6 = Math.round(var6 * 0.82F);
      }

      if (var1.method_8520(var3.method_10084())) {
         var6 = Math.round(var6 * 0.88F);
      }

      if (isOpenWater(var1, var3)) {
         var6 = Math.round(var6 * 0.95F);
      }

      return class_3532.method_15340(var6, 150, 620);
   }

   private void holdRod(BoryaEntity var1, class_1799 var2) {
      if (var2 != var1.method_6047()) {
         if (!this.holdingRodProp) {
            this.savedMainHand = var1.method_6047().method_7972();
         }

         this.holdingRodProp = true;
         AddonBoryaState.of(var1).holdingVisualProp = true;
         var1.method_6122(class_1268.field_5808, var2.method_7972());
      }
   }

   private void holdOffCatch(BoryaEntity var1, class_1799 var2) {
      var1.показывать(true);
   }

   private void restoreOffHand(BoryaEntity var1) {
      if (this.heldOffCatch != null) {
         if (var1.method_6079().method_31574(this.heldOffCatch)) {
            var1.method_6122(class_1268.field_5810, this.savedOffHand);
         } else if (!this.savedOffHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffHand.method_7972());
         }

         this.savedOffHand = class_1799.field_8037;
         this.heldOffCatch = null;
      }
   }

   private void restoreHands(BoryaEntity var1) {
      if (this.holdingRodProp) {
         if (var1.method_6047().method_7909() instanceof class_1787) {
            var1.method_6122(class_1268.field_5808, this.savedMainHand);
         } else if (!this.savedMainHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.method_7972());
         }

         this.savedMainHand = class_1799.field_8037;
         this.holdingRodProp = false;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }

      this.restoreOffHand(var1);
   }

   private static class_2338[] findBestFishingSpot(class_3218 var0, BoryaEntity var1, class_2338 var2, int var3) {
      class_2338 var4 = null;
      class_2338 var5 = null;
      double var6 = Double.MAX_VALUE;
      int var8 = 0;

      for (int var9 = -var3; var9 <= var3; var9 += 2) {
         for (int var10 = -var3; var10 <= var3; var10 += 2) {
            for (int var11 = -3; var11 <= 2; var11++) {
               class_2338 var12 = var2.method_10069(var9, var11, var10);
               if (isFishableWater(var0, var12)) {
                  boolean var13 = !var0.method_8316(var12.method_10069(3, 0, 0)).method_15767(class_3486.field_15517)
                     || !var0.method_8316(var12.method_10069(-3, 0, 0)).method_15767(class_3486.field_15517)
                     || !var0.method_8316(var12.method_10069(0, 0, 3)).method_15767(class_3486.field_15517)
                     || !var0.method_8316(var12.method_10069(0, 0, -3)).method_15767(class_3486.field_15517)
                     || !var0.method_8316(var12.method_10069(2, 1, 2)).method_15767(class_3486.field_15517)
                     || !var0.method_8316(var12.method_10069(-2, 1, -2)).method_15767(class_3486.field_15517);
                  if (var13) {
                     class_2338 var14 = findShoreForWater(var0, var1, var12);
                     var8++;
                     if (var14 != null) {
                        boolean var15 = isOpenWater(var0, var12);
                        double var16 = Math.sqrt(var14.method_10262(var2)) - (var15 ? 6.5 : 0.0);
                        if (var16 < var6) {
                           var6 = var16;
                           var4 = var14;
                           var5 = var12.method_10062();
                        }
                     }

                     if (var8 >= 80 && var4 != null) {
                        return new class_2338[]{var4, var5};
                     }
                     break;
                  }
               }
            }
         }
      }

      return var4 != null ? new class_2338[]{var4, var5} : null;
   }

   private static class_2338 findShoreForWater(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -4; var6 <= 4; var6++) {
         for (int var7 = -4; var7 <= 4; var7++) {
            int var8 = var6 * var6 + var7 * var7;
            if (var8 >= 4 && var8 <= 17) {
               for (int var9 = 0; var9 <= 2; var9++) {
                  class_2338 var10 = var2.method_10069(var6, var9, var7);
                  if (!AddonBoryaState.isBlockUnreachable(var1, var10) && isWalkableDrySpot(var0, var10)) {
                     double var11 = var10.method_10262(var1.method_24515());
                     if (var11 < var4) {
                        var4 = var11;
                        var3 = var10.method_10062();
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static boolean isWalkableDrySpot(class_3218 var0, class_2338 var1) {
      if (!var0.method_8477(var1)) {
         return false;
      }

      if (var0.method_8316(var1).method_15769() && var0.method_8316(var1.method_10074()).method_15769()) {
         class_2680 var2 = var0.method_8320(var1);
         class_2680 var3 = var0.method_8320(var1.method_10084());
         class_2680 var4 = var0.method_8320(var1.method_10074());
         if (!var2.method_26220(var0, var1).method_1110()) {
            return false;
         } else if (!var3.method_26220(var0, var1.method_10084()).method_1110()) {
            return false;
         } else if (var4.method_26220(var0, var1.method_10074()).method_1110()) {
            return false;
         } else {
            return !var4.method_26164(class_3481.field_16584) && !var4.method_26164(class_3481.field_15504) && !var4.method_26164(class_3481.field_25147)
               ? !var4.method_27852(class_2246.field_10029)
                  && !var4.method_27852(class_2246.field_10092)
                  && !var4.method_27852(class_2246.field_17350)
                  && !var4.method_27852(class_2246.field_23860)
               : false;
         }
      } else {
         return false;
      }
   }

   public static boolean isFishableWater(class_1937 var0, class_2338 var1) {
      return var0.method_8477(var1)
         && var0.method_8316(var1).method_15767(class_3486.field_15517)
         && var0.method_8320(var1.method_10084()).method_26215()
         && var0.method_8320(var1.method_10086(2)).method_26215();
   }

   public static boolean isOpenWater(class_1937 var0, class_2338 var1) {
      for (int var2 = -2; var2 <= 2; var2++) {
         for (int var3 = -2; var3 <= 2; var3++) {
            class_2338 var4 = var1.method_10069(var2, 0, var3);
            if (!var0.method_8477(var4)) {
               return false;
            }

            if (!var0.method_8316(var4).method_15767(class_3486.field_15517)) {
               return false;
            }

            if (!var0.method_8316(var4.method_10074()).method_15767(class_3486.field_15517)) {
               return false;
            }

            if (!var0.method_8320(var4.method_10084()).method_26215()) {
               return false;
            }
         }
      }

      return true;
   }

   private static class_243 waterSurfacePos(class_2338 var0) {
      return new class_243(var0.method_10263() + 0.5, var0.method_10264() + 0.9, var0.method_10260() + 0.5);
   }

   public static class_1799 findRodInBag(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      class_1799 var2 = class_1799.field_8037;

      for (int var3 = 0; var3 < var1.method_5439(); var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (!var4.method_7960() && var4.method_7909() instanceof class_1787 && (var2.method_7960() || var4.method_7942())) {
            var2 = var4;
         }
      }

      if (var2.method_7960() && !AddonBoryaState.of(var0).holdingVisualProp) {
         class_1799 var5 = var0.method_6047();
         if (!var5.method_7960() && var5.method_7909() instanceof class_1787) {
            var2 = var5;
         }
      }

      return var2;
   }

   private static int getEnchantLevel(class_3218 var0, class_1799 var1, class_5321<class_1887> var2) {
      if (var1.method_7960()) {
         return 0;
      }

      Optional var3 = var0.method_30349().method_30530(class_7924.field_41265).method_40264(var2);
      return var3.<Integer>map(var1x -> class_1890.method_8225(var1x, var1)).orElse(0);
   }

   private static boolean isNearLitCampfire(class_3218 var0, class_2338 var1, int var2) {
      for (class_2338 var4 : class_2338.method_10097(var1.method_10069(-var2, -3, -var2), var1.method_10069(var2, 3, var2))) {
         if (var0.method_8477(var4)) {
            class_2680 var5 = var0.method_8320(var4);
            if ((var5.method_27852(class_2246.field_17350) || var5.method_27852(class_2246.field_23860))
               && var5.method_28498(class_3922.field_17352)
               && (Boolean)var5.method_11654(class_3922.field_17352)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean hasMainBagFishLoot(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      int var2 = AddonBoryaState.mainBagLimit(var1);

      for (int var3 = 0; var3 < var2; var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (!var4.method_7960() && isFishLoot(var4)) {
            return true;
         }
      }

      return false;
   }

   private static class_3222 findNearbyFishingPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      class_3222 var6 = null;

      for (class_3222 var8 : var0.method_18456()) {
         if (var8.method_5805() && !var8.method_7325() && var8.field_7513 != null && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.method_5858(var1);
            if (var9 < var4) {
               var4 = var9;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      class_3222 var6 = null;

      for (class_3222 var8 : var0.method_18456()) {
         if (var8.method_5805() && !var8.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.method_5858(var1);
            if (var9 < var4) {
               var4 = var9;
               var6 = var8;
            }
         }
      }

      return var6;
   }

   public static boolean isFishLoot(class_1799 var0) {
      if (var0.method_7960()) {
         return false;
      }

      class_1792 var1 = var0.method_7909();
      return var1 instanceof class_1787
         ? false
         : var1 == class_1802.field_8429
            || var1 == class_1802.field_8373
            || var1 == class_1802.field_8209
            || var1 == class_1802.field_8509
            || var1 == class_1802.field_8846
            || var1 == class_1802.field_8323
            || var1 == class_1802.field_8864
            || var1 == class_1802.field_8175
            || var1 == class_1802.field_8448
            || var1 == class_1802.field_17524
            || var1 == class_1802.field_8428
            || var1 == class_1802.field_8745
            || var1 == class_1802.field_8370
            || var1 == class_1802.field_8511
            || var1 == class_1802.field_8276
            || var1 == class_1802.field_8794
            || var1 == class_1802.field_8366
            || var1 == class_1802.field_8648
            || var1 == class_1802.field_8606
            || var1 == class_1802.field_8598
            || var1 == class_1802.field_8662
            || var1 == class_1802.field_8434
            || var1 == class_1802.field_8554;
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
