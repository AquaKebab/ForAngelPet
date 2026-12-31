package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1738;
import net.minecraft.class_1743;
import net.minecraft.class_1747;
import net.minecraft.class_1753;
import net.minecraft.class_1755;
import net.minecraft.class_1764;
import net.minecraft.class_1786;
import net.minecraft.class_1787;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1812;
import net.minecraft.class_1819;
import net.minecraft.class_1820;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1835;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2531;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3719;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_2350.class_2353;

public final class ChestSortLogic {
   private ChestSortLogic.Phase phase = ChestSortLogic.Phase.DONE;
   private final List<class_2338> allChests = new ArrayList<>();
   private final List<ChestSortLogic.TransferJob> transfers = new ArrayList<>();
   private final List<class_2338> sortQueue = new ArrayList<>();
   private final List<class_1799> carrying = new ArrayList<>();
   private ChestSortLogic.TransferJob activeTransfer = null;
   private class_2338 activeSortChest = null;
   private class_1799 savedMainHand = class_1799.field_8037;
   private boolean holdingVisual = false;
   private int sortedCount = 0;
   private int movedStacks = 0;
   private int phaseTimer = 0;
   private int approachTicks = 0;
   private int repathCooldown = 0;

   public boolean canRun(BoryaEntity var1) {
      if (!(var1.method_37908() instanceof class_3218)) {
         return false;
      } else {
         return !var1.погиб()
               && !var1.вОбмороке()
               && !var1.method_6113()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaSmartChestHelper.isActive(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)
            : false;
      }
   }

   public void begin(BoryaEntity var1) {
      this.phase = ChestSortLogic.Phase.PLAN;
      this.allChests.clear();
      this.transfers.clear();
      this.sortQueue.clear();
      this.carrying.clear();
      this.activeTransfer = null;
      this.activeSortChest = null;
      this.savedMainHand = class_1799.field_8037;
      this.holdingVisual = false;
      this.sortedCount = 0;
      this.movedStacks = 0;
      this.phaseTimer = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      AddonBoryaState.setStatus(var1, "Наводит порядок в сундуках", class_1802.field_8106);
   }

   public void end(BoryaEntity var1) {
      if (!this.carrying.isEmpty() && var1.method_37908() instanceof class_3218 var3) {
         class_2338 var4 = this.activeTransfer != null ? this.activeTransfer.from : null;
         class_1263 var5 = var4 != null ? resolveContainer(var3, var4) : null;

         for (class_1799 var7 : this.carrying) {
            if (!var7.method_7960()) {
               class_1799 var8 = var5 != null ? AddonBoryaState.insertInto(var5, var7) : var7;
               if (!var8.method_7960()) {
                  AddonBoryaState.stowOrDrop(var1, var8);
               }
            }
         }

         if (var5 != null) {
            var5.method_5431();
         }

         this.carrying.clear();
      }

      this.restoreVisualHand(var1);
      var1.stop();
      var1.method_5942().method_6340();
      AddonBoryaState.Data var9 = AddonBoryaState.of(var1);
      var9.holdingVisualProp = false;
      var9.sortSpecificChestPos = null;
      var9.sortAnchorPos = null;
      var9.statusText = null;
      if (AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)) {
         AddonBoryaState.stopOrder(var1);
      }

      this.phase = ChestSortLogic.Phase.DONE;
   }

   private void restoreVisualHand(BoryaEntity var1) {
      if (this.holdingVisual) {
         class_1799 var2 = var1.method_6047();
         if (AddonBoryaState.of(var1).holdingVisualProp || var2.method_7960()) {
            var1.method_6122(class_1268.field_5808, this.savedMainHand.method_7972());
         } else if (!this.savedMainHand.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, this.savedMainHand.method_7972());
         }

         this.savedMainHand = class_1799.field_8037;
         this.holdingVisual = false;
         AddonBoryaState.of(var1).holdingVisualProp = false;
      }
   }

   public boolean isDone(BoryaEntity var1) {
      if (this.phase == ChestSortLogic.Phase.DONE) {
         return true;
      } else {
         return var1.method_5805()
               && !var1.погиб()
               && !var1.вОбмороке()
               && !var1.method_6113()
               && !var1.method_5765()
               && !ElytraFlightHelper.isFlying(var1)
               && !BoryaPetHelper.isAnyPetSessionActive(var1)
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)
            ? !AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.SORT_CHESTS)
            : true;
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         switch (this.phase) {
            case PLAN:
               this.tickPlan(var1, var3);
               break;
            case WALK_PICKUP:
               this.tickWalkTo(var1, var3, this.activeTransfer != null ? this.activeTransfer.from : null, ChestSortLogic.Phase.DO_PICKUP, 10);
               break;
            case DO_PICKUP:
               this.tickDoPickup(var1, var3);
               break;
            case WALK_DELIVER:
               this.tickWalkTo(var1, var3, this.activeTransfer != null ? this.activeTransfer.to : null, ChestSortLogic.Phase.DO_DELIVER, 10);
               break;
            case DO_DELIVER:
               this.tickDoDeliver(var1, var3);
               break;
            case WALK_SORT:
               this.tickWalkTo(var1, var3, this.activeSortChest, ChestSortLogic.Phase.DO_SORT, 12);
               break;
            case DO_SORT:
               this.tickDoSort(var1, var3);
            case DONE:
         }
      }
   }

   private void tickPlan(BoryaEntity var1, class_3218 var2) {
      AddonBoryaState.Data var3 = AddonBoryaState.of(var1);
      if (var3.sortSpecificChestPos != null) {
         class_2338 var4 = canonicalChestPos(var2, var3.sortSpecificChestPos);
         if (resolveContainer(var2, var4) != null) {
            this.allChests.add(var4);
            this.sortQueue.add(var4);
         }
      } else {
         class_2338 var5 = var3.sortAnchorPos != null ? var3.sortAnchorPos : var1.method_24515();
         this.allChests.addAll(findStorageChests(var2, var5, 14));
         if (this.allChests.size() >= 2) {
            this.buildMultiChestTransfers(var2);
         }

         this.sortQueue.addAll(this.allChests);
         this.sortQueue.sort(Comparator.comparingDouble(var1x -> var1x.method_10262(var1.method_24515())));
      }

      if (this.allChests.isEmpty()) {
         AddonSpeech.speakExact(var1, "рядом сундуков для сортировки не нашлось!", "вопрос", 8, (String)null, (class_243)null);
         AddonBoryaState.stopOrder(var1);
         this.phase = ChestSortLogic.Phase.DONE;
      } else {
         this.advanceNextJob(var1);
      }
   }

   private void buildMultiChestTransfers(class_3218 var1) {
      HashMap var2 = new HashMap();
      HashMap var3 = new HashMap();

      for (class_2338 var5 : this.allChests) {
         class_1263 var6 = resolveContainer(var1, var5);
         if (var6 != null) {
            int[] var7 = new int[8];
            int var8 = 0;

            for (int var9 = 0; var9 < var6.method_5439(); var9++) {
               class_1799 var10 = var6.method_5438(var9);
               if (var10.method_7960()) {
                  var8++;
               } else {
                  int var11 = categoryOf(var10);
                  var7[var11] += var10.method_7947();
               }
            }

            var2.put(var5, var7);
            var3.put(var5, var8);
         }
      }

      HashMap var13 = new HashMap();
      HashSet var14 = new HashSet();

      for (int var15 = 0; var15 < 8; var15++) {
         class_2338 var17 = null;
         int var19 = 0;

         for (class_2338 var23 : this.allChests) {
            int[] var25 = (int[])var2.get(var23);
            if (var25 != null && var25[var15] > var19 && (!var14.contains(var23) || this.allChests.size() < 4)) {
               var19 = var25[var15];
               var17 = var23;
            }
         }

         if (var17 != null && var19 >= 4) {
            var13.put(var15, var17);
            var14.add(var17);
         }
      }

      HashSet var16 = new HashSet();

      for (class_2338 var20 : this.allChests) {
         int[] var22 = (int[])var2.get(var20);
         if (var22 != null) {
            for (int var24 = 0; var24 < 8; var24++) {
               if (var22[var24] > 0) {
                  class_2338 var26 = (class_2338)var13.get(var24);
                  if (var26 != null && !var26.equals(var20) && var3.getOrDefault(var26, 0) > 0) {
                     String var12 = var20 + "->" + var26 + ":" + var24;
                     if (var16.add(var12)) {
                        this.transfers.add(new ChestSortLogic.TransferJob(var20, var26, var24));
                        if (this.transfers.size() >= 14) {
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void advanceNextJob(BoryaEntity var1) {
      if (!this.transfers.isEmpty()) {
         this.activeTransfer = this.transfers.remove(0);
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.phase = ChestSortLogic.Phase.WALK_PICKUP;
         AddonBoryaState.setStatus(var1, "Перекладывает вещи по сундукам", class_1802.field_8106);
      } else if (!this.sortQueue.isEmpty()) {
         this.activeSortChest = this.sortQueue.remove(0);
         this.approachTicks = 0;
         this.repathCooldown = 0;
         this.phase = ChestSortLogic.Phase.WALK_SORT;
         AddonBoryaState.setStatus(var1, "Сортирует сундук", class_1802.field_8106);
      } else {
         this.restoreVisualHand(var1);
         if (this.movedStacks == 0 && this.sortedCount == 0) {
            AddonSpeech.speakExact(var1, "не смог добраться до сундуков, путь перекрыт!", "вопрос", 8, (String)null, (class_243)null);
         } else {
            String var2;
            if (this.movedStacks > 0) {
               var2 = "готово! навёл идеальный порядок в сундуках, разобрал " + this.sortedCount + " и переложил " + this.movedStacks + " стопок!";
            } else if (this.sortedCount == 1) {
               var2 = "готово! аккуратно рассортировал сундук, теперь красота!";
            } else {
               var2 = "готово! навёл идеальный порядок во всех сундуках, их тут " + this.sortedCount + "!";
            }

            AddonSpeech.speakExact(var1, var2, "радость", 9, "CELEBRATE_HOP", var1.method_19538());
         }

         AddonBoryaState.stopOrder(var1);
         this.phase = ChestSortLogic.Phase.DONE;
      }
   }

   private void tickWalkTo(BoryaEntity var1, class_3218 var2, class_2338 var3, ChestSortLogic.Phase var4, int var5) {
      if (var3 == null) {
         this.advanceNextJob(var1);
      } else if (CoreBugFixHooks.hasDirectBlockReach(var1, var2, var3, 2.15, 1.55)) {
         var1.stop();
         var1.method_5942().method_6340();
         class_243 var6 = class_243.method_24953(var3);
         var1.method_5988().method_6230(var6.field_1352, var6.field_1351, var6.field_1350, 20.0F, 20.0F);
         var1.eyes().смотреть(var6, false);
         boolean var7 = var2.method_8321(var3) instanceof class_3719;
         var2.method_8396((class_1657)null, var3, var7 ? class_3417.field_17604 : class_3417.field_14982, class_3419.field_15245, 0.55F, 1.05F);
         var1.method_6104(class_1268.field_5808);
         this.phaseTimer = var5;
         this.phase = var4;
      } else if (++this.approachTicks <= 140) {
         if (this.repathCooldown <= 0) {
            CoreBugFixHooks.navigateToWorkTarget(var1, var2, var3, 1.12);
            this.repathCooldown = var1.method_5799() ? 6 : 10;
         }
      } else {
         var1.stop();
         var1.method_5942().method_6340();
         if (!this.carrying.isEmpty() && this.activeTransfer != null) {
            class_1263 var10 = resolveContainer(var2, this.activeTransfer.from);

            for (class_1799 var8 : this.carrying) {
               class_1799 var9 = var10 != null ? AddonBoryaState.insertInto(var10, var8) : var8;
               if (!var9.method_7960()) {
                  AddonBoryaState.stowOrDrop(var1, var9);
               }
            }

            if (var10 != null) {
               var10.method_5431();
            }

            this.carrying.clear();
         }

         this.restoreVisualHand(var1);
         this.activeTransfer = null;
         this.activeSortChest = null;
         this.advanceNextJob(var1);
      }
   }

   private void tickDoPickup(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeTransfer == null) {
            this.advanceNextJob(var1);
         } else {
            class_1263 var3 = resolveContainer(var2, this.activeTransfer.from);
            class_1263 var4 = resolveContainer(var2, this.activeTransfer.to);
            if (var3 != null && var4 != null) {
               int var5 = countFreeSlots(var4);
               if (var5 <= 0) {
                  this.activeTransfer = null;
                  this.advanceNextJob(var1);
                  return;
               }

               int var6 = Math.min(4, var5);
               this.carrying.clear();

               for (int var7 = 0; var7 < var3.method_5439() && this.carrying.size() < var6; var7++) {
                  class_1799 var8 = var3.method_5438(var7);
                  if (!var8.method_7960() && categoryOf(var8) == this.activeTransfer.category) {
                     this.carrying.add(var8.method_7972());
                     var3.method_5447(var7, class_1799.field_8037);
                  }
               }

               var3.method_5431();
               boolean var9 = var2.method_8321(this.activeTransfer.from) instanceof class_3719;
               var2.method_8396(
                  (class_1657)null, this.activeTransfer.from, var9 ? class_3417.field_17603 : class_3417.field_14823, class_3419.field_15245, 0.5F, 1.0F
               );
               if (this.carrying.isEmpty()) {
                  this.activeTransfer = null;
                  this.advanceNextJob(var1);
               } else {
                  if (!this.holdingVisual) {
                     this.savedMainHand = var1.method_6047().method_7972();
                  }

                  var1.method_6122(class_1268.field_5808, this.carrying.get(0).method_7972());
                  this.holdingVisual = true;
                  AddonBoryaState.of(var1).holdingVisualProp = true;
                  this.approachTicks = 0;
                  this.repathCooldown = 0;
                  this.phase = ChestSortLogic.Phase.WALK_DELIVER;
               }
            } else {
               this.activeTransfer = null;
               this.advanceNextJob(var1);
            }
         }
      }
   }

   private void tickDoDeliver(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeTransfer == null) {
            this.advanceNextJob(var1);
         } else {
            class_1263 var3 = resolveContainer(var2, this.activeTransfer.to);
            class_1263 var4 = resolveContainer(var2, this.activeTransfer.from);

            for (class_1799 var6 : this.carrying) {
               if (!var6.method_7960()) {
                  class_1799 var7 = var3 != null ? AddonBoryaState.insertInto(var3, var6) : var6;
                  if (var7.method_7947() < var6.method_7947()) {
                     this.movedStacks++;
                  }

                  if (!var7.method_7960()) {
                     class_1799 var8 = var4 != null ? AddonBoryaState.insertInto(var4, var7) : var7;
                     if (!var8.method_7960()) {
                        AddonBoryaState.stowOrDrop(var1, var8);
                     }
                  }
               }
            }

            this.carrying.clear();
            if (var3 != null) {
               var3.method_5431();
            }

            if (var4 != null) {
               var4.method_5431();
            }

            var1.method_6104(class_1268.field_5808);
            boolean var9 = var2.method_8321(this.activeTransfer.to) instanceof class_3719;
            var2.method_8396(
               (class_1657)null, this.activeTransfer.to, var9 ? class_3417.field_17603 : class_3417.field_14823, class_3419.field_15245, 0.55F, 1.05F
            );
            var2.method_14199(
               class_2398.field_11211,
               this.activeTransfer.to.method_10263() + 0.5,
               this.activeTransfer.to.method_10264() + 1.0,
               this.activeTransfer.to.method_10260() + 0.5,
               5,
               0.28,
               0.18,
               0.28,
               0.03
            );
            this.restoreVisualHand(var1);
            this.activeTransfer = null;
            this.advanceNextJob(var1);
         }
      }
   }

   private void tickDoSort(BoryaEntity var1, class_3218 var2) {
      if (--this.phaseTimer <= 0) {
         if (this.activeSortChest != null) {
            class_1263 var3 = resolveContainer(var2, this.activeSortChest);
            if (var3 != null) {
               sortSingleContainer(var3);
               BoryaSmeltHelper.rememberSortedChest(var1, var2, this.activeSortChest, var3);
               this.sortedCount++;
               var1.method_6104(class_1268.field_5808);
               var2.method_8396((class_1657)null, this.activeSortChest, class_3417.field_14823, class_3419.field_15245, 0.55F, 1.12F);
               var2.method_14199(
                  class_2398.field_11211,
                  this.activeSortChest.method_10263() + 0.5,
                  this.activeSortChest.method_10264() + 1.0,
                  this.activeSortChest.method_10260() + 0.5,
                  8,
                  0.35,
                  0.2,
                  0.35,
                  0.04
               );
            }
         }

         this.activeSortChest = null;
         this.advanceNextJob(var1);
      }
   }

   public static void sortSingleContainer(class_1263 var0) {
      int var1 = var0.method_5439();
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var1; var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960()) {
            class_1799 var5 = var4.method_7972();

            for (class_1799 var7 : var2) {
               if (var5.method_7960()) {
                  break;
               }

               if (class_1799.method_31577(var7, var5) && var7.method_7947() < var7.method_7914()) {
                  int var8 = Math.min(var5.method_7947(), var7.method_7914() - var7.method_7947());
                  var7.method_7933(var8);
                  var5.method_7934(var8);
               }
            }

            if (!var5.method_7960()) {
               var2.add(var5);
            }
         }
      }

      var2.sort((var0x, var1x) -> {
         int var2x = categoryOf(var0x);
         int var3x = categoryOf(var1x);
         if (var2x != var3x) {
            return Integer.compare(var2x, var3x);
         }

         String var4x = class_7923.field_41178.method_10221(var0x.method_7909()).toString();
         String var5x = class_7923.field_41178.method_10221(var1x.method_7909()).toString();
         int var6 = var4x.compareTo(var5x);
         if (var6 != 0) {
            return var6;
         }

         int var7x = Integer.compare(var1x.method_7947(), var0x.method_7947());
         return var7x != 0 ? var7x : Integer.compare(var0x.method_7919(), var1x.method_7919());
      });

      for (int var9 = 0; var9 < var1; var9++) {
         var0.method_5447(var9, var9 < var2.size() ? (class_1799)var2.get(var9) : class_1799.field_8037);
      }

      var0.method_5431();
   }

   public static List<class_2338> findStorageChests(class_3218 var0, class_2338 var1, int var2) {
      HashSet var3 = new HashSet();
      ArrayList var4 = new ArrayList();
      if (var0 != null && var1 != null) {
         int var5 = var1.method_10263() - var2 >> 4;
         int var6 = var1.method_10263() + var2 >> 4;
         int var7 = var1.method_10260() - var2 >> 4;
         int var8 = var1.method_10260() + var2 >> 4;
         int var9 = var2 * var2;

         for (int var10 = var5; var10 <= var6; var10++) {
            for (int var11 = var7; var11 <= var8; var11++) {
               class_2818 var12 = var0.method_14178().method_21730(var10, var11);
               if (var12 != null) {
                  for (class_2586 var14 : var12.method_12214().values()) {
                     if (var14 instanceof class_2595 || var14 instanceof class_3719) {
                        class_2338 var15 = var14.method_11016();
                        int var16 = var15.method_10263() - var1.method_10263();
                        int var17 = var15.method_10260() - var1.method_10260();
                        int var18 = Math.abs(var15.method_10264() - var1.method_10264());
                        if (var18 <= 3 && var16 * var16 + var17 * var17 <= var9) {
                           class_2338 var19 = canonicalChestPos(var0, var15.method_10062());
                           if (!BoryaSmartChestHelper.isChestProtected(var0, var19) && var3.add(var19) && resolveContainer(var0, var19) != null) {
                              var4.add(var19);
                           }
                        }
                     }
                  }
               }
            }
         }

         return var4;
      } else {
         return var4;
      }
   }

   public static class_2338 canonicalChestPos(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         if (var2.method_26204() instanceof class_2281 && var2.method_28498(class_2281.field_10770)) {
            class_2745 var3 = (class_2745)var2.method_11654(class_2281.field_10770);
            if (var3 != class_2745.field_12569) {
               class_2350 var4 = class_2281.method_9758(var2);
               class_2338 var5 = var1.method_10093(var4);
               if (var5.method_10265(var1) < 0) {
                  return var5.method_10062();
               }
            }
         }

         return var1.method_10062();
      } else {
         return var1 == null ? class_2338.field_10980 : var1.method_10062();
      }
   }

   public static class_1263 resolveContainer(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1) && !BoryaSmartChestHelper.isChestProtected(var0, var1) && !Box.trapped(var0, var1)) {
         class_2680 var2 = var0.method_8320(var1);
         class_2248 var3 = var2.method_26204();
         if (var3 instanceof class_2531) {
            return null;
         } else if (var3 instanceof class_2281 var4) {
            return class_2281.method_17458(var4, var2, var0, var1, true);
         } else {
            return var0.method_8321(var1) instanceof class_3719 var6 ? var6 : null;
         }
      } else {
         return null;
      }
   }

   private static int countFreeSlots(class_1263 var0) {
      int var1 = 0;

      for (int var2 = 0; var2 < var0.method_5439(); var2++) {
         if (var0.method_5438(var2).method_7960()) {
            var1++;
         }
      }

      return var1;
   }

   private static class_2338 findStandPosNear(class_3218 var0, class_2338 var1) {
      for (int var2 = 0; var2 >= -2; var2--) {
         for (class_2350 var4 : class_2353.field_11062) {
            class_2338 var5 = var1.method_10069(var4.method_10148(), var2, var4.method_10165());
            if (!var0.method_8320(var5).method_51366()
               && !var0.method_8320(var5.method_10084()).method_51366()
               && var0.method_8320(var5.method_10074()).method_26206(var0, var5.method_10074(), class_2350.field_11036)) {
               return var5.method_10062();
            }
         }
      }

      return var1;
   }

   public static int categoryOf(class_1799 var0) {
      class_1792 var1 = var0.method_7909();
      if (var1 instanceof class_1829
         || var1 instanceof class_1738
         || var1 instanceof class_1819
         || var1 instanceof class_1753
         || var1 instanceof class_1764
         || var1 instanceof class_1835
         || var0.method_31573(class_3489.field_18317)
         || var0.method_31574(class_1802.field_8288)) {
         return 0;
      }

      if (!(var1 instanceof class_1810)
         && !(var1 instanceof class_1743)
         && !(var1 instanceof class_1821)
         && !(var1 instanceof class_1794)
         && !(var1 instanceof class_1820)
         && !(var1 instanceof class_1787)
         && !(var1 instanceof class_1786)
         && !(var1 instanceof class_1755)
         && !var0.method_31574(class_1802.field_8810)
         && !var0.method_31574(class_1802.field_22001)
         && !var0.method_31574(class_1802.field_16539)
         && !var0.method_31574(class_1802.field_22016)
         && !var0.method_31574(class_1802.field_8251)
         && !var0.method_31574(class_1802.field_8557)
         && !var0.method_31574(class_1802.field_27070)
         && !var0.method_31574(class_1802.field_8719)
         && !var0.method_31574(class_1802.field_8448)
         && !var0.method_31574(class_1802.field_8175)) {
         String var2 = class_7923.field_41178.method_10221(var1).method_12832();
         if (var2.contains("_ore")
            || var2.startsWith("raw_")
            || var2.endsWith("_ingot")
            || var2.endsWith("_nugget")
            || var0.method_31574(class_1802.field_8713)
            || var0.method_31574(class_1802.field_8665)
            || var0.method_31574(class_1802.field_8477)
            || var0.method_31574(class_1802.field_8687)
            || var0.method_31574(class_1802.field_8725)
            || var0.method_31574(class_1802.field_8759)
            || var0.method_31574(class_1802.field_8155)
            || var0.method_31574(class_1802.field_27063)
            || var0.method_31574(class_1802.field_22021)
            || var0.method_31574(class_1802.field_22019)
            || var0.method_31574(class_1802.field_8797)
            || var0.method_31574(class_1802.field_8773)
            || var0.method_31574(class_1802.field_8494)
            || var0.method_31574(class_1802.field_8603)
            || var0.method_31574(class_1802.field_8733)
            || var0.method_31574(class_1802.field_27071)
            || var0.method_31574(class_1802.field_8793)
            || var0.method_31574(class_1802.field_8055)
            || var0.method_31574(class_1802.field_22018)) {
            return 2;
         } else if (var0.method_57826(class_9334.field_50075)
            || var1 instanceof class_1812
            || var0.method_31574(class_1802.field_17534)
            || var0.method_31574(class_1802.field_8479)
            || var0.method_31574(class_1802.field_8803)) {
            return 3;
         } else if (var0.method_31573(class_3489.field_15528)
            || var0.method_31573(class_3489.field_20344)
            || var0.method_31573(class_3489.field_15544)
            || var2.contains("seed")
            || var0.method_31574(class_1802.field_8861)
            || var0.method_31574(class_1802.field_8606)
            || var0.method_31574(class_1802.field_8324)
            || var0.method_31574(class_1802.field_8276)
            || var0.method_31574(class_1802.field_8745)
            || var0.method_31574(class_1802.field_8153)
            || var0.method_31574(class_1802.field_8054)
            || var0.method_31574(class_1802.field_8634)
            || var0.method_31574(class_1802.field_8894)
            || var0.method_31574(class_1802.field_8183)
            || var0.method_31574(class_1802.field_8777)
            || var0.method_31574(class_1802.field_8794)
            || var0.method_31574(class_1802.field_28410)
            || var0.method_31574(class_1802.field_20414)
            || var0.method_31574(class_1802.field_8648)
            || var0.method_31574(class_1802.field_17531)
            || var0.method_31574(class_1802.field_17520)
            || var0.method_31574(class_1802.field_8790)
            || var0.method_31574(class_1802.field_8614)
            || var0.method_31574(class_1802.field_8070)
            || var0.method_31574(class_1802.field_8135)) {
            return 4;
         } else if (var0.method_31573(class_3489.field_15539)
            || var0.method_31573(class_3489.field_15537)
            || var0.method_31573(class_3489.field_15552)
            || var0.method_31573(class_3489.field_17620)
            || var0.method_31573(class_3489.field_15557)
            || var0.method_31573(class_3489.field_15534)
            || var0.method_31573(class_3489.field_15550)
            || var0.method_31573(class_3489.field_15533)
            || var0.method_31573(class_3489.field_15536)
            || var0.method_31574(class_1802.field_8600)
            || var0.method_31574(class_1802.field_8465)
            || var0.method_31574(class_1802.field_8106)
            || var0.method_31574(class_1802.field_16307)
            || var0.method_31574(class_1802.field_8121)
            || var0.method_31574(class_1802.field_8536)) {
            return 5;
         } else if (!var2.contains("rail")
            && !var2.contains("piston")
            && !var2.contains("minecart")
            && !var2.contains("redstone")
            && !var2.contains("repeater")
            && !var2.contains("comparator")
            && !var2.contains("observer")
            && !var2.contains("hopper")
            && !var2.contains("dropper")
            && !var2.contains("dispenser")
            && !var2.contains("lever")
            && !var2.contains("button")
            && !var2.contains("pressure_plate")
            && !var2.contains("book")
            && !var0.method_31574(class_1802.field_8407)
            && !var2.contains("map")
            && !var2.contains("dye")
            && !var2.contains("music_disc")) {
            return var1 instanceof class_1747 ? 6 : 7;
         } else {
            return 7;
         }
      } else {
         return 1;
      }
   }

   private enum Phase {
      PLAN,
      WALK_PICKUP,
      DO_PICKUP,
      WALK_DELIVER,
      DO_DELIVER,
      WALK_SORT,
      DO_SORT,
      DONE;
   }

   private record TransferJob(class_2338 from, class_2338 to, int category) {
   }
}
