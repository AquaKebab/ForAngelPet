package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class FriendCareTask implements Task {
   private static final String[] PET_LINES = new String[]{
      "мурр... нормально гладишь, не останавливайся",
      "ой, за ушком вообще классно",
      "ладно, признаю, приятно",
      "хех, спасибо. сразу настроение лучше",
      "мурр... вот так бы и сидел весь день"
   };
   private static final String[] COZY_LINES = new String[]{
      "хорошо просто посидеть вдвоём, тихо так", "передохнём минутку? я рядом посижу", "с тобой тут вообще спокойно", "лапы гудят, посидеть самое то"
   };
   private FriendCareTask.Mode mode = FriendCareTask.Mode.NONE;
   private class_3222 targetPlayer = null;
   private class_2338 orePos = null;
   private String oreName = null;
   private boolean oreExplicit = false;
   private boolean isCrouchHangout = false;
   private class_1799 realSnack = class_1799.field_8037;
   private class_1799 savedOffhand = class_1799.field_8037;
   private class_1792 heldOffhandItem = null;
   private int stage = 0;
   private int timer = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private boolean finished = false;

   @Override
   public String name() {
      return "addon_friend_care";
   }

   @Override
   public int rank() {
      return 11;
   }

   @Override
   public String doing() {
      return switch (this.mode) {
         case SHARE_FOOD -> "несёт тебе перекусить";
         case ORE_POINT -> "прислушивается к руде";
         case PET_OR_COZY -> this.isCrouchHangout ? "сидит рядом с тобой" : "мурчит от ласки";
         default -> "рядом с другом";
      };
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (!var1.погиб()
            && !var1.вОбмороке()
            && !var1.method_6113()
            && !var1.неДоРазговоров()
            && !ElytraFlightHelper.isFlying(var1)
            && !BoryaPetHelper.isAnyPetSessionActive(var1)
            && !BoryaCookingHelper.isCookingActive(var1)
            && !BoryaSmartChestHelper.isActive(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1, var3.method_8510())) {
            long var4 = var3.method_8510();
            AddonBoryaState.Data var6 = AddonBoryaState.of(var1);
            if (var6.pendingOrePointPos != null) {
               if (var4 <= var6.pendingOreExpiresTick) {
                  return true;
               }

               var6.pendingOrePointPos = null;
            }

            if (var6.pendingSnackPlayerId != null) {
               if (var4 <= var6.pendingSnackExpiresTick
                  && AddonSkillsData.has(AddonSkill.FRIEND_SHARE_FOOD)
                  && var3.method_14190(var6.pendingSnackPlayerId) instanceof class_3222 var8
                  && var8.method_5805()
                  && !var8.method_7325()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)
                  && var1.method_5858(var8) <= 484.0) {
                  return true;
               }

               var6.pendingSnackPlayerId = null;
            }

            if (var6.pendingPetPlayerId != null) {
               if (var4 <= var6.pendingPetExpiresTick
                  && var3.method_14190(var6.pendingPetPlayerId) instanceof class_3222 var10
                  && var10.method_5805()
                  && !var10.method_7325()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var10)
                  && var1.method_5858(var10) <= 100.0) {
                  return true;
               }

               var6.pendingPetPlayerId = null;
            }

            return false;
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
      long var4 = var2.method_8510();
      this.mode = FriendCareTask.Mode.NONE;
      this.targetPlayer = null;
      this.orePos = null;
      this.oreName = null;
      this.oreExplicit = false;
      this.isCrouchHangout = false;
      this.realSnack = class_1799.field_8037;
      this.savedOffhand = var1.method_6079().method_7972();
      this.heldOffhandItem = null;
      this.stage = 0;
      this.timer = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.finished = false;
      if (var3.pendingOrePointPos != null && var4 <= var3.pendingOreExpiresTick) {
         this.mode = FriendCareTask.Mode.ORE_POINT;
         this.orePos = var3.pendingOrePointPos;
         this.oreName = var3.pendingOrePointName != null ? var3.pendingOrePointName : "руду";
         this.oreExplicit = var3.pendingOreExplicit;
         var3.pendingOrePointPos = null;
         var1.stop();
         var1.присесть(true);
         var1.осматриваться();
         var1.eyes().лицоРеплики(3, 2.2F);
         AddonBoryaState.setStatus(var1, "Прислушивается к руде", class_1802.field_27063);
         this.stage = 0;
         this.timer = 18;
      } else {
         if (var3.pendingSnackPlayerId != null && var4 <= var3.pendingSnackExpiresTick) {
            class_1297 var6 = var2.method_14190(var3.pendingSnackPlayerId);
            var3.pendingSnackPlayerId = null;
            if (var6 instanceof class_3222 var7 && var7.method_5805() && !var7.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var7)) {
               class_1799 var8 = FriendshipPerks.takeSpareFoodFromBag(var1.bag());
               if (!var8.method_7960()) {
                  this.mode = FriendCareTask.Mode.SHARE_FOOD;
                  this.targetPlayer = var7;
                  this.realSnack = var8;
                  this.heldOffhandItem = null;
                  var1.показывать(true);
                  var1.eyes().смотреть(var7);
                  var1.eyes().лицоРеплики(9, 3.0F);
                  AddonBoryaState.setStatus(var1, "Несёт тебе перекусить", var8.method_7909());
                  this.stage = 0;
                  return;
               }
            }
         }

         if (var3.pendingPetPlayerId != null && var4 <= var3.pendingPetExpiresTick) {
            class_1297 var9 = var2.method_14190(var3.pendingPetPlayerId);
            boolean var10 = var3.pendingPetIsCrouch;
            var3.pendingPetPlayerId = null;
            if (var9 instanceof class_3222 var11 && var11.method_5805() && !var11.method_7325() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var11)) {
               this.mode = FriendCareTask.Mode.PET_OR_COZY;
               this.targetPlayer = var11;
               this.isCrouchHangout = var10;
               this.stage = 0;
               var1.eyes().смотреть(var11);
               AddonBoryaState.setStatus(var1, var10 ? "Сидит рядом с тобой" : "Мурчит от ласки", class_1802.field_8880);
               return;
            }
         }

         this.finished = true;
      }
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         switch (this.mode) {
            case SHARE_FOOD:
               this.tickShareFood(var1, var3);
               break;
            case ORE_POINT:
               this.tickOrePoint(var1, var3);
               break;
            case PET_OR_COZY:
               this.tickPetOrCozy(var1, var3);
               break;
            default:
               this.finished = true;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickShareFood(BoryaEntity var1, class_3218 var2) {
      if (this.targetPlayer != null
         && this.targetPlayer.method_5805()
         && !this.targetPlayer.method_7325()
         && this.targetPlayer.method_37908() == var2
         && !this.realSnack.method_7960()) {
         var1.eyes().смотреть(this.targetPlayer);
         if (this.stage == 0) {
            if (!(var1.method_5858(this.targetPlayer) > 5.0) && var1.method_6057(this.targetPlayer)) {
               var1.stop();
               var1.присесть(true);
               var1.method_5988().method_6226(this.targetPlayer, 20.0F, 20.0F);
               var1.eyes().лицоРеплики(9, 3.0F);
               AddonSpeech.speakExact(
                  var1, "на, перекуси, а то живот у тебя громче крипера урчит", "радость", 9, (String)null, this.targetPlayer.method_33571()
               );
               this.timer = 20;
               this.stage = 1;
            } else if (++this.approachTicks > 100) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(this.targetPlayer.method_24515());
               this.repathCooldown = 10;
            }
         } else {
            var1.method_5988().method_6226(this.targetPlayer, 20.0F, 20.0F);
            if (--this.timer <= 0) {
               var1.присесть(false);
               var1.method_6104(class_1268.field_5810);
               class_1799 var3 = this.realSnack.method_7972();
               this.realSnack = class_1799.field_8037;
               this.restoreOffhand(var1);
               var1.показывать(false);
               class_1542 var4 = new class_1542(var2, var1.method_23317(), var1.method_23320() - 0.15, var1.method_23321(), var3);
               class_243 var5 = this.targetPlayer.method_19538().method_1031(0.0, 0.55, 0.0).method_1020(var1.method_33571()).method_1029().method_1021(0.24);
               var4.method_18800(var5.field_1352, Math.max(0.14, var5.field_1351), var5.field_1350);
               var4.method_6982(6);
               var2.method_8649(var4);
               var2.method_14199(class_2398.field_11201, var1.method_23317(), var1.method_23318() + 1.3, var1.method_23321(), 5, 0.3, 0.25, 0.3, 0.04);
               var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.65F, 1.15F);
               AddonSkillsData var6 = AddonSkillsData.get(var2.method_8503());
               if (var6 != null) {
                  var6.addXp(var2.method_8503(), AddonBranch.FRIEND, 2);
               }

               this.finished = true;
            }
         }
      } else {
         this.finished = true;
      }
   }

   private void tickOrePoint(BoryaEntity var1, class_3218 var2) {
      if (this.orePos == null) {
         this.finished = true;
      } else {
         class_243 var3 = class_243.method_24953(this.orePos);
         if (this.stage == 0) {
            if (--this.timer <= 0) {
               var1.присесть(false);
               var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
               var1.eyes().разглядывать(var3, 45);
               var1.eyes().лицоРеплики(6, 3.2F);
               var1.показывать(true);
               int var4 = (int)Math.round(Math.sqrt(this.orePos.method_10262(var1.method_24515())));
               String var5 = FriendshipPerks.describeDirection(var1.method_24515(), this.orePos);
               String var6 = FriendshipPerks.describeVertical(var1.method_24515().method_10264(), this.orePos.method_10264());
               AddonSpeech.speakExact(var1, "о, чую " + this.oreName + "! " + var5 + ", блоков " + var4 + var6, "радость", 6, (String)null, var3);
               class_243 var7 = var1.method_33571();
               class_243 var8 = var3.method_1020(var7).method_1029();

               for (int var9 = 1; var9 <= 9; var9++) {
                  class_243 var10 = var7.method_1019(var8.method_1021(var9 * 0.7));
                  var2.method_14199(class_2398.field_11207, var10.field_1352, var10.field_1351, var10.field_1350, 1, 0.04, 0.04, 0.04, 0.01);
               }

               var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_26980, class_3419.field_15254, 0.8F, 1.35F);
               if (this.oreExplicit) {
                  AddonSkillsData var15 = AddonSkillsData.get(var2.method_8503());
                  if (var15 != null) {
                     var15.addXp(var2.method_8503(), AddonBranch.FRIEND, 4);
                  }
               }

               this.timer = 28;
               this.stage = 1;
            }
         } else {
            var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 20.0F, 20.0F);
            if (this.timer == 14) {
               class_243 var11 = var1.method_33571();
               class_243 var12 = var3.method_1020(var11).method_1029();

               for (int var13 = 1; var13 <= 5; var13++) {
                  class_243 var14 = var11.method_1019(var12.method_1021(var13 * 0.8));
                  var2.method_14199(class_2398.field_11207, var14.field_1352, var14.field_1351, var14.field_1350, 1, 0.03, 0.03, 0.03, 0.01);
               }
            }

            if (--this.timer <= 0) {
               this.finished = true;
            }
         }
      }
   }

   private void tickPetOrCozy(BoryaEntity var1, class_3218 var2) {
      if (this.targetPlayer != null && this.targetPlayer.method_5805() && !this.targetPlayer.method_7325() && this.targetPlayer.method_37908() == var2) {
         var1.eyes().смотреть(this.targetPlayer);
         if (this.stage == 0) {
            if (!(var1.method_5858(this.targetPlayer) > 5.8) && var1.method_6057(this.targetPlayer)) {
               var1.stop();
               var1.method_5988().method_6226(this.targetPlayer, 20.0F, 20.0F);
               var1.присесть(true);
               var1.eyes().лицоРеплики(4, 3.2F);
               var2.method_8396(
                  (class_1657)null,
                  var1.method_24515(),
                  class_3417.field_14741,
                  class_3419.field_15254,
                  0.8F,
                  1.05F + var2.method_8409().method_43057() * 0.12F
               );
               var2.method_14199(class_2398.field_11201, var1.method_23317(), var1.method_23318() + 1.35, var1.method_23321(), 6, 0.35, 0.25, 0.35, 0.04);
               double var3 = var1.meters().value("отношения");
               if (var3 < 9.9) {
                  var1.meters().set("отношения", Math.min(10.0, var3 + 0.15));
               }

               if (!var1.bubble().говорит()) {
                  String[] var5 = this.isCrouchHangout ? COZY_LINES : PET_LINES;
                  String var6 = var5[var2.method_8409().method_43048(var5.length)];
                  AddonSpeech.speakExact(var1, var6, "радость", 4, (String)null, this.targetPlayer.method_33571());
               }

               this.timer = this.isCrouchHangout ? 46 : 30;
               this.stage = 1;
            } else if (++this.approachTicks > 50) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(this.targetPlayer.method_24515());
               this.repathCooldown = 10;
            }
         } else {
            var1.method_5988().method_6226(this.targetPlayer, 20.0F, 20.0F);
            if (this.timer % 16 == 0) {
               var2.method_14199(class_2398.field_11201, var1.method_23317(), var1.method_23318() + 1.35, var1.method_23321(), 2, 0.25, 0.2, 0.25, 0.03);
            }

            if (this.isCrouchHangout && !this.targetPlayer.method_18276() && this.timer > 12) {
               this.timer = 10;
            }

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
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || PortalAndDimensionHelper.hasActivePlayerCommand(var1);
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.присесть(false);
      var1.показывать(false);
      this.restoreOffhand(var1);
      if (!this.realSnack.method_7960()) {
         AddonBoryaState.stowOrDrop(var1, this.realSnack);
         this.realSnack = class_1799.field_8037;
      }

      var1.stop();
      this.mode = FriendCareTask.Mode.NONE;
      this.targetPlayer = null;
      this.orePos = null;
      AddonBoryaState.of(var1).statusText = null;
   }

   private void restoreOffhand(BoryaEntity var1) {
      if (this.heldOffhandItem != null) {
         if (var1.method_6079().method_31574(this.heldOffhandItem)) {
            var1.method_6122(class_1268.field_5810, this.savedOffhand);
         } else if (!this.savedOffhand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedOffhand);
         }

         this.savedOffhand = class_1799.field_8037;
         this.heldOffhandItem = null;
      }
   }

   private enum Mode {
      NONE,
      SHARE_FOOD,
      ORE_POINT,
      PET_OR_COZY;
   }
}
