package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_1268;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;

public final class FriendLootRescueTask implements Task {
   private FriendLootRescueTask.Phase phase = FriendLootRescueTask.Phase.COLLECT;
   private int repathCooldown = 0;
   private int guardTicks = 0;
   private int returnTicks = 0;
   private long nextReturnRetryTick = 0L;
   private int collectApproachTicks = 0;
   private int dropChaseTicks = 0;
   private UUID lastChasedDrop = null;
   private final Set<UUID> skippedDrops = new HashSet<>();
   private class_1799 savedOffhand = class_1799.field_8037;
   private class_1792 heldOffhandItem = null;
   private boolean finished = false;

   @Override
   public String name() {
      return "addon_friend_loot_rescue";
   }

   @Override
   public int rank() {
      return 12;
   }

   @Override
   public String doing() {
      return switch (this.phase) {
         case COLLECT -> "собирает твои вещи после гибели";
         case GUARD -> "сторожит твои спасённые вещи";
         case RETURN -> "возвращает тебе спасённый лут";
      };
   }

   @Override
   public boolean claims(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (!AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND)) {
            return false;
         }

         if (var1.method_5805()
            && !var1.погиб()
            && !var1.вОбмороке()
            && !var1.method_6113()
            && !var1.method_5765()
            && !ElytraFlightHelper.isFlying(var1)
            && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
            AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
            class_3222 var5 = findOwner(var3, var4);
            if (!(var1.meters().value("сытость") < 2.5) || var5 != null && !(var1.method_5858(var5) > 256.0)) {
               if (!var4.rescuedItems.isEmpty()) {
                  if (var5 != null
                     && var5.method_5805()
                     && !var5.method_7325()
                     && var1.method_5858(var5) <= 324.0
                     && var3.method_8510() >= this.nextReturnRetryTick) {
                     return true;
                  }

                  boolean var6 = var4.rescueDeathDim == null || var3.method_27983().equals(var4.rescueDeathDim);
                  return var4.rescueDeathPos != null
                     && var6
                     && var3.method_8510() <= var4.rescueUntilTick
                     && var1.method_24515().method_10262(var4.rescueDeathPos) <= 1936.0;
               } else {
                  return var4.rescueDeathPos != null
                        && (var4.rescueDeathDim == null || var3.method_27983().equals(var4.rescueDeathDim))
                        && var3.method_8510() <= var4.rescueUntilTick
                     ? var1.method_24515().method_10262(var4.rescueDeathPos) <= 1936.0
                     : false;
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
      this.finished = false;
      this.repathCooldown = 0;
      this.guardTicks = 0;
      this.collectApproachTicks = 0;
      this.dropChaseTicks = 0;
      this.lastChasedDrop = null;
      this.skippedDrops.clear();
      this.savedOffhand = var1.method_6079().method_7972();
      this.heldOffhandItem = null;
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      long var3 = var1.method_37908() != null ? var1.method_37908().method_8510() : 0L;
      boolean var5 = var2.rescueDeathDim == null || var1.method_37908() != null && var1.method_37908().method_27983().equals(var2.rescueDeathDim);
      this.returnTicks = 0;
      this.phase = var2.rescueDeathPos != null && var5 && var3 <= var2.rescueUntilTick && var2.rescuedItems.size() < 42
         ? FriendLootRescueTask.Phase.COLLECT
         : FriendLootRescueTask.Phase.GUARD;
      AddonBoryaState.setStatus(var1, "Спасает твои вещи", class_1802.field_8106);
   }

   @Override
   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         class_3222 var5 = findOwner(var3, var4);
         if (var5 != null
            && var5.method_5805()
            && !var5.method_7325()
            && !var4.rescuedItems.isEmpty()
            && var1.method_5858(var5) <= 256.0
            && this.phase == FriendLootRescueTask.Phase.GUARD
            && var3.method_8510() >= this.nextReturnRetryTick) {
            this.enterReturnPhase(var1, var4, var5);
         }

         switch (this.phase) {
            case COLLECT:
               this.tickCollect(var1, var3, var4, var5);
               break;
            case GUARD:
               this.tickGuard(var1, var3, var4, var5);
               break;
            case RETURN:
               this.tickReturn(var1, var3, var4, var5);
         }
      } else {
         this.finished = true;
      }
   }

   private void tickCollect(BoryaEntity var1, class_3218 var2, AddonBoryaState.Data var3, class_3222 var4) {
      class_2338 var5 = var3.rescueDeathPos;
      long var6 = var2.method_8510();
      boolean var8 = var3.rescueDeathDim == null || var2.method_27983().equals(var3.rescueDeathDim);
      if (var5 != null && var8 && var6 <= var3.rescueUntilTick && var2.method_8477(var5)) {
         if (var1.method_24515().method_10262(var5) > 16.0) {
            if (++this.collectApproachTicks > 240) {
               if (var3.rescuedItems.isEmpty()) {
                  var3.rescueDeathPos = null;
                  this.finished = true;
               } else {
                  this.phase = FriendLootRescueTask.Phase.GUARD;
                  this.guardTicks = 0;
                  var1.stop();
               }

               return;
            }

            var1.method_5728(true);
            if (this.repathCooldown <= 0) {
               var1.sendTo(var5);
               this.repathCooldown = 10;
            }

            var1.eyes().смотреть(class_243.method_24953(var5), false);
         } else {
            this.collectApproachTicks = 0;
            var1.method_5728(false);
            class_238 var9 = new class_238(var5).method_1009(7.5, 4.0, 7.5);
            List var10 = var2.method_8390(
               class_1542.class,
               var9,
               var2x -> var2x.method_5805()
                  && !var2x.method_6983().method_7960()
                  && var3.rescuedItems.size() < 42
                  && !this.skippedDrops.contains(var2x.method_5667())
            );
            var10.sort(Comparator.comparingDouble(var1::method_5858));
            if (!var10.isEmpty()) {
               class_1542 var11 = (class_1542)var10.get(0);
               if (var1.method_5858(var11) <= 9.0) {
                  this.dropChaseTicks = 0;
                  this.lastChasedDrop = null;

                  for (class_1542 var13 : var10) {
                     if (var3.rescuedItems.size() >= 42) {
                        break;
                     }

                     if (var1.method_5858(var13) <= 9.5 && var13.method_5805() && !var13.method_6983().method_7960()) {
                        var3.rescuedItems.add(var13.method_6983().method_7972());
                        var13.method_31472();
                     }
                  }

                  var1.method_6104(class_1268.field_5808);
                  var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.7F, 1.25F);
                  var2.method_14199(class_2398.field_11211, var1.method_23317(), var1.method_23318() + 0.9, var1.method_23321(), 5, 0.3, 0.3, 0.3, 0.04);
                  AddonBoryaState.setStatus(var1, "Спас вещей: " + var3.rescuedItems.size(), class_1802.field_8106);
               } else {
                  if (var11.method_5667().equals(this.lastChasedDrop)) {
                     if (++this.dropChaseTicks > 80) {
                        this.skippedDrops.add(var11.method_5667());
                        this.dropChaseTicks = 0;
                        this.lastChasedDrop = null;
                        return;
                     }
                  } else {
                     this.lastChasedDrop = var11.method_5667();
                     this.dropChaseTicks = 0;
                  }

                  if (this.repathCooldown <= 0) {
                     var1.sendTo(var11.method_24515());
                     this.repathCooldown = 8;
                  }
               }
            } else if (++this.guardTicks >= 30) {
               if (var3.rescuedItems.isEmpty()) {
                  var3.rescueDeathPos = null;
                  this.finished = true;
               } else if (var4 != null && var4.method_5805() && var1.method_5858(var4) <= 256.0) {
                  this.enterReturnPhase(var1, var3, var4);
               } else {
                  this.phase = FriendLootRescueTask.Phase.GUARD;
                  this.guardTicks = 0;
                  var1.stop();
                  AddonBoryaState.setStatus(var1, "Сторожит твои вещи (" + var3.rescuedItems.size() + ")", class_1802.field_8255);
               }
            }
         }
      } else {
         if (var3.rescuedItems.isEmpty()) {
            if (var8 && (var5 == null || var6 > var3.rescueUntilTick)) {
               var3.rescueDeathPos = null;
            }

            this.finished = true;
         } else {
            this.phase = FriendLootRescueTask.Phase.GUARD;
            this.guardTicks = 0;
            var1.stop();
         }
      }
   }

   private void tickGuard(BoryaEntity var1, class_3218 var2, AddonBoryaState.Data var3, class_3222 var4) {
      if (var3.rescuedItems.isEmpty()) {
         var3.rescueDeathPos = null;
         this.finished = true;
      } else {
         this.guardTicks++;
         if (this.guardTicks % 40 == 0) {
            var1.осматриваться();
         }

         boolean var5 = var3.rescueDeathDim == null || var2.method_27983().equals(var3.rescueDeathDim);
         long var6 = var2.method_8510();
         if (var5
            && var3.rescueDeathPos != null
            && var6 <= var3.rescueUntilTick
            && var2.method_8477(var3.rescueDeathPos)
            && var1.method_24515().method_10262(var3.rescueDeathPos) <= 36.0
            && this.guardTicks % 30 == 0
            && var3.rescuedItems.size() < 42) {
            class_238 var8 = new class_238(var3.rescueDeathPos).method_1009(5.0, 3.0, 5.0);

            for (class_1542 var10 : var2.method_8390(
               class_1542.class, var8, var1x -> var1x.method_5805() && !var1x.method_6983().method_7960() && !this.skippedDrops.contains(var1x.method_5667())
            )) {
               if (var3.rescuedItems.size() >= 42) {
                  break;
               }

               var3.rescuedItems.add(var10.method_6983().method_7972());
               var10.method_31472();
            }
         }

         if (var4 != null && var4.method_5805() && !var4.method_7325() && var1.method_5858(var4) <= 324.0 && var6 >= this.nextReturnRetryTick) {
            this.enterReturnPhase(var1, var3, var4);
         } else if (this.guardTicks <= 600 && (var3.rescueDeathPos == null || var6 <= var3.rescueUntilTick)) {
            if (var5
               && var3.rescueDeathPos != null
               && var2.method_8477(var3.rescueDeathPos)
               && var1.method_24515().method_10262(var3.rescueDeathPos) > 25.0
               && this.repathCooldown <= 0) {
               var1.sendTo(var3.rescueDeathPos);
               this.repathCooldown = 20;
            }
         } else {
            this.finished = true;
         }
      }
   }

   private void enterReturnPhase(BoryaEntity var1, AddonBoryaState.Data var2, class_3222 var3) {
      this.phase = FriendLootRescueTask.Phase.RETURN;
      this.repathCooldown = 0;
      this.returnTicks = 0;
      if (!var2.rescuedItems.isEmpty()) {
         class_1792 var4 = var2.rescuedItems.get(0).method_7909();
         var1.показывать(true);
         AddonBoryaState.setStatus(var1, "Несёт твои спасённые вещи!", var4);
      }

      var1.eyes().смотреть(var3);
      var1.eyes().лицоРеплики(9, 3.5F);
   }

   private void tickReturn(BoryaEntity var1, class_3218 var2, AddonBoryaState.Data var3, class_3222 var4) {
      if (var3.rescuedItems.isEmpty()) {
         var3.rescueDeathPos = null;
         this.finished = true;
      } else if (var4 != null && var4.method_5805() && !var4.method_7325()) {
         double var5 = var1.method_5858(var4);
         if (var5 > 1024.0 || ++this.returnTicks > 200) {
            var1.показывать(false);
            this.restoreOffhand(var1);
            this.nextReturnRetryTick = var2.method_8510() + 120L;
            this.phase = FriendLootRescueTask.Phase.GUARD;
            this.guardTicks = 0;
            this.returnTicks = 0;
            this.finished = true;
            return;
         }

         var1.eyes().смотреть(var4);
         if (var5 > 7.5) {
            if (this.repathCooldown <= 0) {
               var1.sendTo(var4.method_24515());
               this.repathCooldown = 10;
            }
         } else {
            var1.stop();
            var1.method_6104(class_1268.field_5810);
            var1.показывать(false);
            this.restoreOffhand(var1);

            for (class_1799 var8 : var3.rescuedItems) {
               if (!var8.method_7960()) {
                  class_1799 var9 = var8.method_7972();
                  if (!var4.method_31548().method_7394(var9) || !var9.method_7960()) {
                     class_1542 var10 = new class_1542(var2, var4.method_23317(), var4.method_23318() + 0.3, var4.method_23321(), var9);
                     var10.method_6982(0);
                     var2.method_8649(var10);
                  }
               }
            }

            var3.rescuedItems.clear();
            var3.rescueDeathPos = null;
            var3.rescueDeathDim = null;
            var3.rescueOwnerUuid = null;
            var2.method_14199(class_2398.field_11201, var1.method_23317(), var1.method_23318() + 1.35, var1.method_23321(), 10, 0.4, 0.35, 0.4, 0.05);
            var2.method_14199(class_2398.field_11211, var4.method_23317(), var4.method_23318() + 1.0, var4.method_23321(), 10, 0.4, 0.4, 0.4, 0.05);
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_14589, class_3419.field_15254, 0.85F, 1.15F);
            AddonSpeech.speakExact(var1, "фух, всё уберёг! забирай своё добро, больше так не пугай!", "радость", 9, "CELEBRATE_HOP", var4.method_33571());
            this.finished = true;
         }
      } else {
         var1.показывать(false);
         this.restoreOffhand(var1);
         this.phase = FriendLootRescueTask.Phase.GUARD;
      }
   }

   @Override
   public boolean done(BoryaEntity var1) {
      if (!this.finished
         && var1.method_5805()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.method_6113()
         && !var1.method_5765()
         && !ElytraFlightHelper.isFlying(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         if (var1.method_37908() instanceof class_3218 var2) {
            AddonBoryaState.Data var5 = AddonBoryaState.of(var1);
            if (var5.rescuedItems.isEmpty() && (var5.rescueDeathPos == null || var2.method_8510() > var5.rescueUntilTick)) {
               return true;
            }

            if ((this.phase == FriendLootRescueTask.Phase.GUARD || this.phase == FriendLootRescueTask.Phase.RETURN) && var1.meters().value("сытость") < 2.5) {
               class_3222 var4 = findOwner(var2, var5);
               return var4 == null || var1.method_5858(var4) > 256.0;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public void end(BoryaEntity var1) {
      var1.method_5728(false);
      var1.показывать(false);
      this.restoreOffhand(var1);
      var1.stop();
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      var2.statusText = null;
      if (!var1.method_5805() && var1.method_37908() instanceof class_3218 var3 && !var2.rescuedItems.isEmpty()) {
         for (class_1799 var5 : var2.rescuedItems) {
            if (!var5.method_7960()) {
               class_1542 var6 = new class_1542(var3, var1.method_23317(), var1.method_23318() + 0.3, var1.method_23321(), var5.method_7972());
               var6.method_6982(10);
               var3.method_8649(var6);
            }
         }

         var2.rescuedItems.clear();
      }
   }

   private void restoreOffhand(BoryaEntity var1) {
      if (this.heldOffhandItem != null) {
         if (var1.method_6079().method_31574(this.heldOffhandItem)) {
            var1.method_6122(class_1268.field_5810, this.savedOffhand);
         }

         this.heldOffhandItem = null;
      }
   }

   private static class_3222 findOwner(class_3218 var0, AddonBoryaState.Data var1) {
      if (var1.rescueOwnerUuid != null && var0.method_8503() != null) {
         class_3222 var2 = var0.method_8503().method_3760().method_14602(var1.rescueOwnerUuid);
         if (var2 != null && var2.method_37908() == var0 && var2.method_5805() && !var2.method_7325()) {
            return var2;
         }
      }

      return null;
   }

   private enum Phase {
      COLLECT,
      GUARD,
      RETURN;
   }
}
