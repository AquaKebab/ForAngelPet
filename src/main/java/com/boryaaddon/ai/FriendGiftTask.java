package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Comparator;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3830;
import net.minecraft.class_5803;
import net.minecraft.class_9334;

public final class FriendGiftTask implements Task {
   private FriendGiftTask.Phase phase = FriendGiftTask.Phase.SEARCH_BLOCK;
   private class_1542 targetDrop = null;
   private class_2338 targetBlock = null;
   private class_1799 realGift = class_1799.field_8037;
   private class_1799 savedOffhand = class_1799.field_8037;
   private class_1792 heldOffhandItem = null;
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
      return this.realGift.method_7960() ? "ищет подарок для тебя" : "несёт тебе гостинец";
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (!AddonSkillsData.has(AddonSkill.FRIEND_GIFT)) {
            return false;
         }

         if (!var1.погиб()
            && !var1.вОбмороке()
            && !var1.method_6113()
            && !var1.неДоРазговоров()
            && !ElytraFlightHelper.isFlying(var1)
            && !BoryaFollowHelper.isFollowingPlayer(var1)
            && !BoryaFollowHelper.isStayMode(var1)
            && !BoryaPetHelper.isAnyPetSessionActive(var1)
            && !BoryaCookingHelper.isCookingActive(var1)
            && !BoryaSmartChestHelper.isActive(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1, var3.method_8510())
            && !AddonBoryaState.hasAnyOrder(var1)) {
            AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
            if (!var4.wantToFindGift) {
               return false;
            }

            long var5 = var3.method_8510();
            if (var5 < this.nextClaimsScanTick) {
               return false;
            }

            this.nextClaimsScanTick = var5 + 30L;
            class_3222 var7 = findNearestPlayer(var3, var1, 14.0);
            if (var7 != null && !var7.method_5624() && !var7.method_6128()) {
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
      class_3218 var2 = (class_3218)var1.method_37908();
      AddonBoryaState.of(var1).wantToFindGift = false;
      this.targetDrop = null;
      this.targetBlock = null;
      this.realGift = class_1799.field_8037;
      this.savedOffhand = var1.method_6079().method_7972();
      this.heldOffhandItem = null;
      this.timer = 0;
      this.totalTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.finished = false;
      class_1542 var3 = findGiftDrop(var2, var1);
      if (var3 != null) {
         this.targetDrop = var3;
         this.phase = FriendGiftTask.Phase.SEARCH_DROP;
         AddonBoryaState.setStatus(var1, "Ищет подарок для тебя", var3.method_6983().method_7909());
         var1.eyes().смотреть(var3.method_19538(), false);
      } else {
         class_2338 var4 = findNaturalGiftBlock(var2, var1);
         if (var4 != null) {
            this.targetBlock = var4;
            this.phase = FriendGiftTask.Phase.SEARCH_BLOCK;
            AddonBoryaState.setStatus(var1, "Ищет подарок для тебя", class_1802.field_8880);
            var1.eyes().смотреть(class_243.method_24953(var4), false);
         } else {
            class_1799 var5 = takeSpareGiftFromBag(var1.bag());
            if (!var5.method_7960()) {
               this.startDelivery(var1, var5);
            } else {
               this.finished = true;
            }
         }
      }
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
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

   private void tickSearchDrop(BoryaEntity var1, class_3218 var2) {
      if (this.targetDrop != null && this.targetDrop.method_5805() && !this.targetDrop.method_6983().method_7960()) {
         double var3 = var1.method_5858(this.targetDrop);
         if (var3 > 6.5) {
            if (++this.approachTicks > 90) {
               AddonBoryaState.markEntityUnreachable(var1, this.targetDrop.method_5667());
               this.finished = true;
            } else {
               if (this.repathCooldown <= 0) {
                  var1.sendTo(this.targetDrop.method_24515());
                  this.repathCooldown = 16;
               }

               var1.eyes().смотреть(this.targetDrop.method_19538(), false);
            }
         } else {
            var1.stop();
            var1.присесть(true);
            var1.eyes().разглядывать(this.targetDrop.method_19538(), 25);
            this.timer = 12;
            this.phase = FriendGiftTask.Phase.CROUCH_PICK;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickSearchBlock(BoryaEntity var1, class_3218 var2) {
      if (this.targetBlock != null && isNaturalGiftBlock(var2.method_8320(this.targetBlock))) {
         class_243 var3 = class_243.method_24953(this.targetBlock);
         if (var1.method_5649(var3.field_1352, var3.field_1351, var3.field_1350) > 4.2) {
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
            var1.method_5988().method_6230(var3.field_1352, var3.field_1351, var3.field_1350, 34.0F, 34.0F);
            var1.eyes().разглядывать(var3, 30);
            var1.eyes().лицоРеплики(9, 2.0F);
            this.timer = 15 + var2.method_8409().method_43048(10);
            this.phase = FriendGiftTask.Phase.CROUCH_PICK;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickCrouchPick(BoryaEntity var1, class_3218 var2) {
      if (--this.timer <= 0) {
         var1.присесть(false);
         var1.method_6104(class_1268.field_5808);
         class_1799 var3 = class_1799.field_8037;
         if (this.targetDrop != null && this.targetDrop.method_5805() && !this.targetDrop.method_6983().method_7960()) {
            class_1799 var7 = this.targetDrop.method_6983();
            var3 = var7.method_7971(1);
            if (var7.method_7960()) {
               this.targetDrop.method_31472();
            } else {
               this.targetDrop.method_6979(var7);
            }

            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.5F, 1.3F);
            this.targetDrop = null;
         } else if (this.targetBlock != null) {
            class_2680 var4 = var2.method_8320(this.targetBlock);
            var2.method_14199(
               new class_2388(class_2398.field_11217, var4),
               this.targetBlock.method_10263() + 0.5,
               this.targetBlock.method_10264() + 0.45,
               this.targetBlock.method_10260() + 0.5,
               8,
               0.22,
               0.18,
               0.22,
               0.05
            );
            if (var4.method_26204() instanceof class_3830 && (Integer)var4.method_11654(class_3830.field_17000) >= 2) {
               var3 = new class_1799(class_1802.field_16998, 1 + var2.method_8409().method_43048(2));
               var2.method_8652(this.targetBlock, (class_2680)var4.method_11657(class_3830.field_17000, 1), 2);
               var2.method_8396((class_1657)null, this.targetBlock, class_3417.field_17617, class_3419.field_15245, 0.85F, 1.0F);
            } else if (class_5803.method_33618(var4)) {
               var3 = new class_1799(class_1802.field_28659, 1);
               var2.method_8652(this.targetBlock, (class_2680)var4.method_11657(class_5803.field_28688, false), 2);
               var2.method_8396((class_1657)null, this.targetBlock, class_3417.field_28575, class_3419.field_15245, 0.85F, 1.0F);
            } else if (isNaturalGiftBlock(var4)) {
               List var5 = class_2248.method_9609(var4, var2, this.targetBlock, (class_2586)null, var1, class_1799.field_8037);
               var2.method_8651(this.targetBlock, false, var1);
               if (!var5.isEmpty()) {
                  var3 = ((class_1799)var5.get(0)).method_7972();

                  for (int var6 = 1; var6 < var5.size(); var6++) {
                     AddonBoryaState.stowOrDrop(var1, ((class_1799)var5.get(var6)).method_7972());
                  }
               }
            }

            this.targetBlock = null;
         }

         if (var3.method_7960()) {
            this.finished = true;
         } else {
            this.startDelivery(var1, var3);
         }
      }
   }

   private void startDelivery(BoryaEntity var1, class_1799 var2) {
      this.realGift = var2.method_7972();
      this.savedOffhand = class_1799.field_8037;
      this.heldOffhandItem = null;
      var1.показывать(true);
      var1.eyes().лицоРеплики(9, 3.5F);
      AddonBoryaState.setStatus(var1, "Несёт тебе гостинец", this.realGift.method_7909());
      this.phase = FriendGiftTask.Phase.WALK_TO_PLAYER;
      this.approachTicks = 0;
      this.repathCooldown = 0;
   }

   private void tickWalkToPlayer(BoryaEntity var1, class_3218 var2) {
      class_3222 var3 = findNearestPlayer(var2, var1, 24.0);
      if (var3 != null && !this.realGift.method_7960()) {
         var1.eyes().смотреть(var3);
         if (var1.method_5858(var3) > 4.6) {
            if (++this.approachTicks > 105) {
               this.finished = true;
            } else if (this.repathCooldown <= 0) {
               var1.sendTo(var3.method_24515());
               this.repathCooldown = 10;
            }
         } else {
            var1.stop();
            var1.присесть(true);
            var1.method_5988().method_6226(var3, 36.0F, 36.0F);
            var1.eyes().смотреть(var3);
            var1.eyes().лицоРеплики(9, 3.2F);
            AddonSpeech.speak(var1, AddonSpeech.Group.FRIEND_GIFT, var3.method_33571(), true, 160L);
            this.timer = 24;
            this.phase = FriendGiftTask.Phase.PRESENT_GIFT;
         }
      } else {
         this.finished = true;
      }
   }

   private void tickPresentGift(BoryaEntity var1, class_3218 var2) {
      class_3222 var3 = findNearestPlayer(var2, var1, 18.0);
      if (var3 != null) {
         var1.method_5988().method_6226(var3, 35.0F, 35.0F);
         var1.eyes().смотреть(var3);
      }

      if (--this.timer <= 0) {
         var1.присесть(false);
         if (var3 != null && !this.realGift.method_7960()) {
            var1.method_6104(class_1268.field_5810);
            class_1799 var4 = this.realGift.method_7972();
            this.realGift = class_1799.field_8037;
            this.restoreOffhand(var1);
            var1.показывать(false);
            class_1542 var5 = new class_1542(var2, var1.method_23317(), var1.method_23320() - 0.15, var1.method_23321(), var4);
            class_243 var6 = var3.method_19538().method_1031(0.0, 0.55, 0.0).method_1020(var1.method_33571()).method_1029().method_1021(0.24);
            var5.method_18800(var6.field_1352, Math.max(0.14, var6.field_1351), var6.field_1350);
            var5.method_6982(6);
            var2.method_8649(var5);
            var2.method_14199(class_2398.field_11201, var1.method_23317(), var1.method_23318() + 1.3, var1.method_23321(), 5, 0.3, 0.3, 0.3, 0.04);
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.7F, 1.15F);
            AddonSkillsData var7 = AddonSkillsData.get(var2.method_8503());
            if (var7 != null) {
               var7.addXp(var2.method_8503(), AddonBranch.FRIEND, 2);
            }
         }

         this.finished = true;
      }
   }

   @Override
   public boolean done(BoryaEntity var1) {
      return this.finished
         ? true
         : !var1.method_5805()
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
      if (!this.realGift.method_7960()) {
         AddonBoryaState.stowOrDrop(var1, this.realGift);
         this.realGift = class_1799.field_8037;
      }

      var1.stop();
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

   private static class_1542 findGiftDrop(class_3218 var0, BoryaEntity var1) {
      class_238 var2 = var1.method_5829().method_1009(14.0, 4.0, 14.0);
      List var3 = var0.method_8390(
         class_1542.class,
         var2,
         var1x -> var1x.method_5805()
            && !var1x.method_6983().method_7960()
            && isNiceGiftItem(var1x.method_6983())
            && !AddonBoryaState.isEntityUnreachable(var1, var1x.method_5667())
      );
      var3.sort(Comparator.comparingDouble(var1::method_5858));
      return var3.isEmpty() ? null : (class_1542)var3.get(0);
   }

   private static class_2338 findNaturalGiftBlock(class_3218 var0, BoryaEntity var1) {
      class_2338 var2 = var1.method_24515();
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (class_2338 var7 : class_2338.method_10097(var2.method_10069(-14, -3, -14), var2.method_10069(14, 3, 14))) {
         if (var0.method_8477(var7) && !AddonBoryaState.isBlockUnreachable(var1, var7)) {
            class_2680 var8 = var0.method_8320(var7);
            if (isNaturalGiftBlock(var8)) {
               double var9 = var7.method_10262(var2);
               if (var9 < var4) {
                  var4 = var9;
                  var3 = var7.method_10062();
               }
            }
         }
      }

      return var3;
   }

   private static boolean isNaturalGiftBlock(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      if (var1 == class_2246.field_10182
         || var1 == class_2246.field_10449
         || var1 == class_2246.field_10086
         || var1 == class_2246.field_10226
         || var1 == class_2246.field_10573
         || var1 == class_2246.field_10270
         || var1 == class_2246.field_10048
         || var1 == class_2246.field_10156
         || var1 == class_2246.field_10315
         || var1 == class_2246.field_10554
         || var1 == class_2246.field_9995
         || var1 == class_2246.field_10548) {
         return true;
      } else if (var1 instanceof class_3830) {
         return (Integer)var0.method_11654(class_3830.field_17000) >= 2;
      } else {
         return class_5803.method_33618(var0) ? true : var1 == class_2246.field_10559 || var1 == class_2246.field_10251;
      }
   }

   private static boolean hasSpareBagGift(class_1263 var0) {
      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (!var3.method_7960() && isSpareShareableFromBag(var3)) {
            return true;
         }
      }

      return false;
   }

   private static class_1799 takeSpareGiftFromBag(class_1263 var0) {
      int var1 = AddonBoryaState.mainBagLimit(var0);

      for (int var2 = 0; var2 < var1; var2++) {
         class_1799 var3 = var0.method_5438(var2);
         if (!var3.method_7960() && isSpareShareableFromBag(var3)) {
            class_1799 var4 = var3.method_7971(1);
            if (var3.method_7960()) {
               var0.method_5447(var2, class_1799.field_8037);
            }

            var0.method_5431();
            return var4;
         }
      }

      return class_1799.field_8037;
   }

   private static boolean isSpareShareableFromBag(class_1799 var0) {
      if (var0.method_31573(class_3489.field_20344)) {
         return isNiceGiftItem(var0);
      } else {
         return var0.method_7947() < 3 ? false : isNiceGiftItem(var0);
      }
   }

   private static boolean isNiceGiftItem(class_1799 var0) {
      if (var0.method_31573(class_3489.field_20344)) {
         return !var0.method_31574(class_1802.field_17515) && !var0.method_31574(class_1802.field_42694) && !var0.method_31574(class_1802.field_28649);
      }

      class_1792 var1 = var0.method_7909();
      return var0.method_57826(class_9334.field_50075) && FriendshipPerks.isSafeGiftFood(var0)
         ? true
         : var1 == class_1802.field_8279
            || var1 == class_1802.field_16998
            || var1 == class_1802.field_28659
            || var1 == class_1802.field_17517
            || var1 == class_1802.field_17516
            || var1 == class_1802.field_8713
            || var1 == class_1802.field_33400
            || var1 == class_1802.field_33402
            || var1 == class_1802.field_8759
            || var1 == class_1802.field_27063
            || var1 == class_1802.field_8803
            || var1 == class_1802.field_20414
            || var1 == class_1802.field_8153;
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (!var8.method_7325() && var8.method_5805() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
            double var9 = var8.method_5858(var1);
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
