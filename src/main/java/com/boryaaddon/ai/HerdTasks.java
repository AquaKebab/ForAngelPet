package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1429;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2392;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class HerdTasks {
   private HerdTasks() {
   }

   public static final class AutoTask implements Task {
      private final HerdWorkLogic logic = new HerdWorkLogic();

      @Override
      public String name() {
         return "addon_herd_auto";
      }

      @Override
      public int rank() {
         return 9;
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         return this.logic.canRun(var1, false);
      }

      @Override
      public void begin(BoryaEntity var1) {
         this.logic.begin(var1, false);
      }

      @Override
      public void tick(BoryaEntity var1) {
         this.logic.tick(var1, false);
      }

      @Override
      public void end(BoryaEntity var1) {
         this.logic.end(var1);
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.logic.isDone(var1, false);
      }

      @Override
      public String doing() {
         return "присматривает за двором";
      }
   }

   public static final class CoopFeedTask implements Task {
      private class_1429 partner = null;
      private HerdTasks.CoopFeedTask.Step step = HerdTasks.CoopFeedTask.Step.APPROACH;
      private class_1799 savedOffhand = class_1799.field_8037;
      private class_1792 heldFoodItem = null;
      private int timer = 0;
      private int approachTicks = 0;
      private int repathCooldown = 0;
      private boolean finished = false;

      @Override
      public String name() {
         return "addon_herd_coop_feed";
      }

      @Override
      public int rank() {
         return 5;
      }

      @Override
      public String doing() {
         return "помогает покормить животное";
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         if (var1.method_37908() instanceof class_3218 var3) {
            if (!AddonSkillsData.has(AddonSkill.HERD_FEED)) {
               return false;
            }

            if (!var1.погиб()
               && !var1.вОбмороке()
               && !var1.method_6113()
               && !var1.неДоРазговоров()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaFollowHelper.isStayMode(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !BoryaCookingHelper.isCookingActive(var1)
               && !BoryaSmartChestHelper.isActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !AddonBoryaState.hasAnyOrder(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
               AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
               if (var4.coopFeedPartnerId == null) {
                  return false;
               } else if (var3.method_8510() > var4.coopFeedExpiresTick) {
                  var4.coopFeedPartnerId = null;
                  return false;
               } else if (!(
                  var3.method_14190(var4.coopFeedPartnerId) instanceof class_1429 var6
                     && HerdWorkLogic.isSafeFarmAnimal(var6, true)
                     && var6.method_5618() == 0
                     && var6.method_6482()
               )) {
                  var4.coopFeedPartnerId = null;
                  return false;
               } else if (AddonBoryaState.findInBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(var6, var1x), 0).method_7960()) {
                  var4.coopFeedPartnerId = null;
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
      }

      @Override
      public void begin(BoryaEntity var1) {
         class_3218 var2 = (class_3218)var1.method_37908();
         AddonBoryaState.Data var3 = AddonBoryaState.of(var1);
         class_1297 var4 = var3.coopFeedPartnerId != null ? var2.method_14190(var3.coopFeedPartnerId) : null;
         var3.coopFeedPartnerId = null;
         this.finished = false;
         this.step = HerdTasks.CoopFeedTask.Step.APPROACH;
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.timer = 0;
         this.savedOffhand = class_1799.field_8037;
         this.heldFoodItem = null;
         if (var4 instanceof class_1429 var5 && HerdWorkLogic.isSafeFarmAnimal(var5, true)) {
            class_1799 var6 = AddonBoryaState.findInBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(var5, var1x), 0);
            if (var6.method_7960()) {
               this.finished = true;
            } else {
               this.partner = var5;
               this.heldFoodItem = var6.method_7909();
               var1.показывать(CoreBugFixHooks.hasClearPenAccessToEntity(var1, var2, var5));
               var1.eyes().смотреть(var5);
               AddonBoryaState.setStatus(var1, "Помогает покормить пару", this.heldFoodItem);
               if (var2.method_8409().method_43057() < 0.7F) {
                  AddonSpeech.speakExact(var1, "о, давай я вторую покормлю!", "радость", 9, (String)null, var5.method_33571());
               }
            }
         } else {
            this.finished = true;
         }
      }

      @Override
      public void tick(BoryaEntity var1) {
         if (var1.method_37908() instanceof class_3218 var3 && this.partner != null && this.partner.method_5805()) {
            if (this.repathCooldown > 0) {
               this.repathCooldown--;
            }

            switch (this.step) {
               case APPROACH:
                  if (this.partner.method_5618() != 0 || !this.partner.method_6482()) {
                     this.finished = true;
                     return;
                  }

                  if (CoreBugFixHooks.tickHerdGateEntry(var1, var3, this.partner)) {
                     var1.крадётся(false);
                     var1.показывать(false);
                     if (++this.approachTicks > 150) {
                        this.finished = true;
                     }

                     return;
                  }

                  boolean var4 = CoreBugFixHooks.hasClearPenAccessToEntity(var1, var3, this.partner);
                  double var5 = var1.method_5858(this.partner);
                  if (var4) {
                     var1.показывать(true);
                     if (var5 <= 36.0) {
                        this.partner.method_5988().method_6226(var1, 30.0F, 30.0F);
                        if (var5 > 3.6 && this.approachTicks % 12 == 0) {
                           this.partner.method_5942().method_6335(var1, 1.0);
                        }
                     }
                  } else {
                     var1.показывать(false);
                  }

                  if (!(var5 > 4.2) && var4) {
                     var1.крадётся(false);
                     var1.stop();
                     var1.method_5942().method_6340();
                     var1.присесть(true);
                     var1.eyes().смотреть(this.partner);
                     var1.eyes().лицоРеплики(4, 2.5F);
                     this.timer = 18;
                     this.step = HerdTasks.CoopFeedTask.Step.CROUCH_FEED;
                     break;
                  }

                  if (++this.approachTicks > 130) {
                     this.finished = true;
                     return;
                  }

                  var1.крадётся(var4 && var5 <= 7.0);
                  if (this.repathCooldown <= 0) {
                     var1.method_5942().method_6340();
                     var1.sendTo(this.partner.method_24515());
                     this.repathCooldown = 10;
                  }

                  var1.eyes().смотреть(this.partner);
                  return;
               case CROUCH_FEED:
                  var1.method_5988()
                     .method_6230(
                        this.partner.method_33571().field_1352, this.partner.method_33571().field_1351, this.partner.method_33571().field_1350, 35.0F, 35.0F
                     );
                  this.partner.method_5988().method_6226(var1, 30.0F, 30.0F);
                  if (--this.timer > 0) {
                     return;
                  }

                  boolean var7 = AddonSkillsData.has(AddonSkill.HERD_MILK) && var3.method_8409().method_43057() < 0.3F;
                  if (this.partner.method_6482()
                     && (var7 || AddonBoryaState.consumeOneFromBagOrChest(var1, var1x -> HerdWorkLogic.isSafeAnimalFood(this.partner, var1x), 0))) {
                     var1.method_6104(class_1268.field_5810);
                     this.partner.method_6480((class_1657)null);
                     class_243 var8 = this.partner.method_33571().method_1019(this.partner.method_5720().method_1021(0.35));
                     var3.method_14199(
                        new class_2392(class_2398.field_11218, new class_1799(this.heldFoodItem != null ? this.heldFoodItem : class_1802.field_8861)),
                        var8.field_1352,
                        var8.field_1351 - 0.1,
                        var8.field_1350,
                        9,
                        0.16,
                        0.12,
                        0.16,
                        0.06
                     );
                     var3.method_8396((class_1657)null, this.partner.method_24515(), class_3417.field_20614, class_3419.field_15254, 0.8F, 1.1F);
                     var3.method_14199(
                        class_2398.field_11201,
                        this.partner.method_23317(),
                        this.partner.method_23318() + 0.9,
                        this.partner.method_23321(),
                        6,
                        0.3,
                        0.3,
                        0.3,
                        0.05
                     );
                     AddonSkillsData var9 = AddonSkillsData.get(var3.method_8503());
                     if (var9 != null) {
                        var9.addXp(var3.method_8503(), AddonBranch.HERD, 3);
                     }
                  }

                  var1.присесть(false);
                  var1.показывать(false);
                  this.restoreOffhand(var1);
                  var1.eyes().лицоРеплики(9, 2.5F);
                  this.timer = 22;
                  this.step = HerdTasks.CoopFeedTask.Step.ADMIRE;
                  break;
               case ADMIRE:
                  var1.method_5988()
                     .method_6230(
                        this.partner.method_33571().field_1352, this.partner.method_33571().field_1351, this.partner.method_33571().field_1350, 25.0F, 25.0F
                     );
                  if (--this.timer <= 0) {
                     this.finished = true;
                  }
            }
         } else {
            this.finished = true;
         }
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.finished
            || !var1.method_5805()
            || var1.погиб()
            || var1.вОбмороке()
            || var1.method_6113()
            || var1.неДоРазговоров()
            || ElytraFlightHelper.isFlying(var1)
            || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
            || AddonBoryaState.hasAnyOrder(var1)
            || PortalAndDimensionHelper.hasActivePlayerCommand(var1);
      }

      @Override
      public void end(BoryaEntity var1) {
         var1.присесть(false);
         var1.крадётся(false);
         var1.показывать(false);
         this.restoreOffhand(var1);
         var1.stop();
         var1.method_5942().method_6340();
         this.partner = null;
         AddonBoryaState.of(var1).statusText = null;
      }

      private void restoreOffhand(BoryaEntity var1) {
         this.heldFoodItem = null;
         this.savedOffhand = class_1799.field_8037;
      }

      private enum Step {
         APPROACH,
         CROUCH_FEED,
         ADMIRE;
      }
   }

   public static final class OrderTask implements Task {
      private final HerdWorkLogic logic = new HerdWorkLogic();

      @Override
      public String name() {
         return "addon_herd_order";
      }

      @Override
      public int rank() {
         return 11;
      }

      @Override
      public boolean claims(BoryaEntity var1) {
         return this.logic.canRun(var1, true);
      }

      @Override
      public void begin(BoryaEntity var1) {
         this.logic.begin(var1, true);
      }

      @Override
      public void tick(BoryaEntity var1) {
         this.logic.tick(var1, true);
      }

      @Override
      public void end(BoryaEntity var1) {
         this.logic.end(var1);
      }

      @Override
      public boolean done(BoryaEntity var1) {
         return this.logic.isDone(var1, true);
      }

      @Override
      public String doing() {
         return "ухаживает за животными";
      }
   }
}
