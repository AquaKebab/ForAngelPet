package com.boryaaddon.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1890;
import net.minecraft.class_1893;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2388;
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
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_2350.class_2353;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;

public final class TargetedMineLogic {
   private class_2338 currentTarget = null;
   private int breakTicks = 0;
   private int breakTicksNeeded = 20;
   private int approachTicks = 0;
   private int repathCooldown = 0;
   private int minedCount = 0;
   private boolean delivering = false;
   private int deliverTicks = 0;
   private class_1799 savedMain = class_1799.field_8037;
   private int swappedBagSlot = -1;
   private boolean swappedFromEmptyHand = false;
   private boolean warnedWeakTool = false;
   private final Map<Long, Long> skippedUntil = new HashMap<>();
   private final Set<UUID> spawnedDropIds = new HashSet<>();
   private class_1542 pickupTarget = null;
   private int pickupTicks = 0;
   private boolean collectingDrops = false;
   private double bestApproachDistSq = Double.MAX_VALUE;
   private int noProgressTicks = 0;
   private final Set<class_1792> minedItemTypes = new HashSet<>();
   private int expectedDroppedCount = 0;
   private static final Map<UUID, Boolean> RESTORE_FOLLOW_AFTER_MINE = new ConcurrentHashMap<>();

   public static void clearAll() {
      RESTORE_FOLLOW_AFTER_MINE.clear();
   }

   public static void rememberFollowBeforeMine(BoryaEntity var0, boolean var1) {
      if (var0 != null) {
         if (var1) {
            RESTORE_FOLLOW_AFTER_MINE.put(var0.method_5667(), Boolean.TRUE);
         } else {
            RESTORE_FOLLOW_AFTER_MINE.remove(var0.method_5667());
         }
      }
   }

   private static void maybeRestoreFollowAfterMine(BoryaEntity var0) {
      if (var0 != null) {
         Boolean var1 = RESTORE_FOLLOW_AFTER_MINE.remove(var0.method_5667());
         if (Boolean.TRUE.equals(var1) && !BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой() && !var0.погиб() && !var0.вОбмороке()) {
            BoryaFollowHelper.onFollowStarted(var0);
         }
      }
   }

   public boolean canRun(BoryaEntity var1) {
      if (!(var1.method_37908() instanceof class_3218)) {
         return false;
      } else if (var1.method_5805()
         && !var1.погиб()
         && !var1.вОбмороке()
         && !var1.method_6113()
         && !var1.method_5765()
         && !ElytraFlightHelper.isFlying(var1)
         && !BoryaPetHelper.isAnyPetSessionActive(var1)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
         return AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)
            && (!var2.targetedMineQueue.isEmpty() || !var2.targetedMineCollected.isEmpty());
      } else {
         return false;
      }
   }

   public void begin(BoryaEntity var1) {
      this.currentTarget = null;
      this.breakTicks = 0;
      this.approachTicks = 0;
      this.repathCooldown = 0;
      this.minedCount = 0;
      this.delivering = false;
      this.deliverTicks = 0;
      this.savedMain = class_1799.field_8037;
      this.swappedBagSlot = -1;
      this.swappedFromEmptyHand = false;
      this.warnedWeakTool = false;
      this.skippedUntil.clear();
      this.spawnedDropIds.clear();
      this.pickupTarget = null;
      this.pickupTicks = 0;
      this.collectingDrops = false;
      this.bestApproachDistSq = Double.MAX_VALUE;
      this.noProgressTicks = 0;
      this.minedItemTypes.clear();
      this.expectedDroppedCount = 0;
      AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
      String var3 = var2.targetedMineLabel;
      AddonBoryaState.setStatus(var1, var3 != null ? "Добывает: " + var3 : "Добывает блоки", class_1802.field_8403);
   }

   public void end(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3 && this.currentTarget != null) {
         var3.method_8517(var1.method_5628(), this.currentTarget, -1);
      }

      this.restoreSwappedTool(var1);
      var1.stop();
      var1.method_5942().method_6340();
      BoryaSmartMineHelper.clearAutoAssist(var1);
      AddonBoryaState.Data var6 = AddonBoryaState.of(var1);

      for (class_1799 var5 : var6.targetedMineCollected) {
         if (!var5.method_7960()) {
            AddonBoryaState.stowOrDrop(var1, var5.method_7972());
         }
      }

      var6.targetedMineCollected.clear();
      var6.targetedMineDeliverTo = null;
      var6.targetedMineQueue.clear();
      var6.targetedMineLabel = null;
      var6.statusText = null;
      if (AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)) {
         AddonBoryaState.stopOrder(var1);
      }

      RESTORE_FOLLOW_AFTER_MINE.remove(var1.method_5667());
      this.currentTarget = null;
      this.delivering = false;
      this.collectingDrops = false;
      this.pickupTarget = null;
      this.pickupTicks = 0;
      this.spawnedDropIds.clear();
      this.skippedUntil.clear();
      this.bestApproachDistSq = Double.MAX_VALUE;
      this.noProgressTicks = 0;
      this.minedItemTypes.clear();
      this.expectedDroppedCount = 0;
   }

   public boolean isDone(BoryaEntity var1) {
      if (!var1.method_5805()
         || var1.погиб()
         || var1.вОбмороке()
         || var1.method_6113()
         || var1.method_5765()
         || ElytraFlightHelper.isFlying(var1)
         || BoryaPetHelper.isAnyPetSessionActive(var1)
         || CoreBugFixHooks.isPhase8ExclusiveActive(var1)
         || PortalAndDimensionHelper.hasActivePlayerCommand(var1)) {
         return true;
      } else if (!AddonBoryaState.isOrderActive(var1, AddonBoryaState.Order.MINE_TARGET)) {
         return true;
      } else {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var1);
         if (this.delivering || this.collectingDrops) {
            return false;
         } else {
            return var2.targetedMineDeliverTo != null && !var2.targetedMineCollected.isEmpty()
               ? false
               : this.currentTarget == null && var2.targetedMineQueue.isEmpty();
         }
      }
   }

   public void tick(BoryaEntity var1) {
      if (var1.method_37908() instanceof class_3218 var3) {
         if (this.repathCooldown > 0) {
            this.repathCooldown--;
         }

         AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
         if (this.delivering) {
            this.tickDelivery(var1, var3, var4);
         } else if (this.collectingDrops) {
            this.tickCollectDrops(var1, var3, var4);
         } else {
            long var5 = var3.method_8510();

            while (true) {
               if (this.currentTarget == null && !var4.targetedMineQueue.isEmpty()) {
                  class_2338 var7 = this.pickNextClosestTarget(var3, var1, var4, var5);
                  if (var7 != null) {
                     class_2680 var30 = var3.method_8320(var7);
                     if (isSafeToMineBlock(var3, var1, var7, var30)) {
                        if (!isAnyOre(var30) || CoreBugFixHooks.canBoryaMineOre()) {
                           this.swapBestToolFor(var1, var30);
                           class_1799 var32 = var1.method_6047();
                           boolean var33 = CoreBugFixHooks.canBoryaUseToolOrWeapon(var32);
                           if (var30.method_29291() && (!var33 || !var32.method_7951(var30))) {
                              if (!this.warnedWeakTool) {
                                 this.warnedWeakTool = true;
                                 AddonSpeech.speakExact(
                                    var1,
                                    "у меня нет подходящего инструмента (или я им ещё не умею пользоваться — проверь навыки K)!",
                                    "вопрос",
                                    8,
                                    (String)null,
                                    class_243.method_24953(var7)
                                 );
                              }
                           } else {
                              this.currentTarget = var7;
                              this.breakTicks = 0;
                              this.approachTicks = 0;
                              this.repathCooldown = 0;
                              this.bestApproachDistSq = Double.MAX_VALUE;
                              this.noProgressTicks = 0;
                              float var11 = Math.max(0.4F, var30.method_26214(var3, var7));
                              float var34 = var32.method_7960() ? 1.0F : Math.max(1.5F, var32.method_7924(var30));
                              this.breakTicksNeeded = class_3532.method_15340(Math.round(var11 * 28.0F / var34), 10, 75);
                           }
                        } else if (!this.warnedWeakTool) {
                           this.warnedWeakTool = true;
                           String var31 = !OpenSkills.шахта()
                              ? "я ещё не умею добывать руду — открой навык «Шахта» во вкладке Боря (K)!"
                              : "я ещё не научился пользоваться киркой — сходим в шахту!";
                           AddonSpeech.speakExact(var1, var31, "вопрос", 8, (String)null, class_243.method_24953(var7));
                        }
                     }
                     continue;
                  }
               }

               if (this.currentTarget == null) {
                  if (!this.spawnedDropIds.isEmpty()) {
                     this.collectingDrops = true;
                     this.pickupTarget = null;
                     this.pickupTicks = 0;
                  } else {
                     this.finishOrDeliver(var1, var4);
                  }
               } else {
                  if (var4.targetedMineDeliverTo != null && var3.method_8503() != null) {
                     class_3222 var28 = var3.method_8503().method_3760().method_14602(var4.targetedMineDeliverTo);
                     if (var28 != null && var28.method_37908() == var3 && (!var3.method_8477(this.currentTarget) || var1.method_5858(var28) > 2304.0)) {
                        var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                        this.currentTarget = null;
                        var4.targetedMineQueue.clear();
                        this.finishOrDeliver(var1, var4);
                        return;
                     }
                  }

                  class_2680 var29 = var3.method_8320(this.currentTarget);
                  if (isSafeToMineBlock(var3, var1, this.currentTarget, var29)) {
                     class_243 var8 = var1.method_33571();
                     class_243 var9 = class_243.method_24953(this.currentTarget);
                     double var10 = var9.field_1352 - var1.method_23317();
                     double var12 = var9.field_1350 - var1.method_23321();
                     double var14 = var10 * var10 + var12 * var12;
                     double var16 = var8.method_1025(var9);
                     boolean var18 = var29.method_26164(class_3481.field_15475);
                     if (var18 && var14 <= 20.25 && Math.abs(this.currentTarget.method_10264() - var1.method_31478()) <= 5) {
                        clearObstructingLeavesToward(var1, var3, this.currentTarget, var5);
                     }

                     if (var18 && this.currentTarget.method_10264() - var1.method_31478() > 5 && var14 <= 9.0) {
                        var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                        this.skippedUntil.put(this.currentTarget.method_10063(), var5 + 600L);
                        this.currentTarget = null;
                        return;
                     }

                     boolean var19 = var18
                        ? var14 <= 6.25
                           && Math.abs(this.currentTarget.method_10264() - var1.method_31478()) <= 4
                           && var16 <= 14.5
                           && CoreBugFixHooks.hasLineOfSightToBlock(var1, var3, this.currentTarget)
                        : var14 <= 12.96
                           && Math.abs(this.currentTarget.method_10264() - var1.method_31478()) <= 4
                           && var16 <= 18.5
                           && CoreBugFixHooks.hasLineOfSightToBlock(var1, var3, this.currentTarget);
                     if (!var19) {
                        if (var16 < this.bestApproachDistSq - 0.35) {
                           this.bestApproachDistSq = var16;
                           this.noProgressTicks = 0;
                        } else {
                           this.noProgressTicks++;
                        }

                        int var20 = var18 ? 55 : 35;
                        int var21 = Math.min(240, Math.max(70, (int)(Math.sqrt(var16) * 12.0) + 50));
                        if (this.noProgressTicks <= var20 && ++this.approachTicks <= var21) {
                           if (this.noProgressTicks == 16 || this.noProgressTicks == 28) {
                              class_2338 var37 = findStandPosNearBlock(var3, var1, this.currentTarget);
                              clearObstructingLeavesToward(var1, var3, this.currentTarget, 0L);
                              var1.method_5942().method_6337(var37.method_10263() + 0.5, var37.method_10264(), var37.method_10260() + 0.5, 1.24);
                           } else if (this.repathCooldown <= 0) {
                              class_2338 var22 = findStandPosNearBlock(var3, var1, this.currentTarget);
                              CoreBugFixHooks.navigateToWorkTarget(var1, var3, var22, 1.2);
                              this.repathCooldown = 6;
                           }

                           var1.method_5988().method_6230(var9.field_1352, var9.field_1351, var9.field_1350, 20.0F, 20.0F);
                           registerAimTarget(var1, var3, this.currentTarget, var29);
                        } else {
                           var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                           this.skippedUntil.put(this.currentTarget.method_10063(), var5 + 300L);
                           this.currentTarget = null;
                        }
                     } else {
                        this.noProgressTicks = 0;
                        var1.stop();
                        var1.method_5942().method_6340();
                        var1.method_5988().method_6230(var9.field_1352, var9.field_1351, var9.field_1350, 20.0F, 20.0F);
                        registerAimTarget(var1, var3, this.currentTarget, var29);
                        if (++this.breakTicks > this.breakTicksNeeded + 40) {
                           var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                           this.skippedUntil.put(this.currentTarget.method_10063(), var5 + 240L);
                           this.currentTarget = null;
                           return;
                        }

                        if (this.breakTicks % 5 == 1) {
                           var1.method_6104(class_1268.field_5808);
                           var3.method_8396((class_1657)null, this.currentTarget, var29.method_26231().method_10596(), class_3419.field_15245, 0.5F, 1.0F);
                           var3.method_14199(
                              new class_2388(class_2398.field_11217, var29), var9.field_1352, var9.field_1351, var9.field_1350, 4, 0.25, 0.25, 0.25, 0.04
                           );
                        }

                        int var35 = class_3532.method_15340(this.breakTicks * 10 / Math.max(1, this.breakTicksNeeded), 0, 9);
                        var3.method_8517(var1.method_5628(), this.currentTarget, var35);
                        if (this.breakTicks >= this.breakTicksNeeded) {
                           class_1799 var36 = var1.method_6047();
                           if (var29.method_29291() && !var36.method_7951(var29)) {
                              var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                              this.currentTarget = null;
                              return;
                           }

                           if (CoreBugFixHooks.isNearProtectedVillager(var3, this.currentTarget)) {
                              var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                              this.skippedUntil.put(this.currentTarget.method_10063(), var5 + 1200L);
                              this.currentTarget = null;
                              return;
                           }

                           boolean var38 = isAnyOre(var29);
                           List var23 = class_2248.method_9609(var29, var3, this.currentTarget, var3.method_8321(this.currentTarget), var1, var36);
                           var3.method_8651(this.currentTarget, false, var1);
                           var3.method_8517(var1.method_5628(), this.currentTarget, -1);

                           try {
                              BoryaXpShareHelper.onBoryaMinedBlock(var1, var3, this.currentTarget, var29);
                           } catch (Throwable var27) {
                           }

                           this.minedCount++;
                           if (var36.method_7963() && var3.method_8409().method_43057() < 0.85F) {
                              int var24 = 0;

                              try {
                                 Optional var25 = var3.method_30349().method_30530(class_7924.field_41265).method_40264(class_1893.field_9119);
                                 var24 = var25.<Integer>map(var1x -> class_1890.method_8225(var1x, var36)).orElse(0);
                              } catch (Throwable var26) {
                              }

                              if (var24 <= 0 || var3.method_8409().method_43048(var24 + 1) == 0) {
                                 var36.method_7974(var36.method_7919() + 1);
                                 if (var36.method_7919() >= var36.method_7936()) {
                                    var36.method_7934(1);
                                    var3.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15075, class_3419.field_15254, 0.8F, 1.0F);
                                    if (var36.method_7960()) {
                                       var1.method_6122(class_1268.field_5808, class_1799.field_8037);
                                    }
                                 }

                                 var1.bag().method_5431();
                              }
                           }

                           for (class_1799 var41 : var23) {
                              if (var41 != null && !var41.method_7960()) {
                                 this.minedItemTypes.add(var41.method_7909());
                                 this.expectedDroppedCount = this.expectedDroppedCount + var41.method_7947();
                              }
                           }

                           for (class_1542 var42 : spawnPhysicalDrops(var3, this.currentTarget, var23)) {
                              this.spawnedDropIds.add(var42.method_5667());
                           }

                           if (var38) {
                              MineProgress.добавитьОпыт(2);
                           }

                           this.currentTarget = null;
                           if (var4.targetedMineQueue.isEmpty() || this.spawnedDropIds.size() >= 6) {
                              if (!this.spawnedDropIds.isEmpty()) {
                                 this.collectingDrops = true;
                                 this.pickupTarget = null;
                                 this.pickupTicks = 0;
                              } else if (var4.targetedMineQueue.isEmpty()) {
                                 this.finishOrDeliver(var1, var4);
                              }
                           }
                        }
                     }
                  } else {
                     var3.method_8517(var1.method_5628(), this.currentTarget, -1);
                     this.currentTarget = null;
                  }
               }
               break;
            }
         }
      }
   }

   private static void clearObstructingLeavesToward(BoryaEntity var0, class_3218 var1, class_2338 var2, long var3) {
      if (var3 % 6L == 0L) {
         class_243 var5 = var0.method_33571();
         class_243 var6 = class_243.method_24953(var2);
         class_3965 var7 = var1.method_17742(new class_3959(var5, var6, class_3960.field_17558, class_242.field_1348, var0));
         if (var7.method_17783() == class_240.field_1332) {
            class_2338 var8 = var7.method_17777();
            if (tryBreakTreeLeaf(var0, var1, var8)) {
               return;
            }
         }

         int var12 = Integer.signum(var2.method_10263() - var0.method_31477());
         int var9 = Integer.signum(var2.method_10260() - var0.method_31479());
         class_2338 var10 = var0.method_24515();
         if (var12 != 0 || var9 != 0) {
            for (int var11 = 1; var11 >= 0; var11--) {
               if (tryBreakTreeLeaf(var0, var1, var10.method_10069(var12, var11, var9))) {
                  return;
               }
            }

            if (tryBreakTreeLeaf(var0, var1, var10.method_10069(var12, 2, var9))) {
               return;
            }
         }
      }
   }

   private static boolean tryBreakTreeLeaf(BoryaEntity var0, class_3218 var1, class_2338 var2) {
      if (var2 != null && var1.method_8477(var2)) {
         class_2680 var3 = var1.method_8320(var2);
         if (!var3.method_26164(class_3481.field_15503)) {
            return false;
         } else if (!isProtectedHouseBlock(var1, var0, var2, false) && !CoreBugFixHooks.isNearProtectedVillager(var1, var2)) {
            var0.method_6104(class_1268.field_5808);
            var1.method_8651(var2, true, var0);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasExposedFace(class_3218 var0, class_2338 var1) {
      for (class_2350 var5 : class_2350.values()) {
         class_2338 var6 = var1.method_10093(var5);
         if (var0.method_8477(var6) && var0.method_8320(var6).method_26220(var0, var6).method_1110()) {
            return true;
         }
      }

      return false;
   }

   private class_2338 pickNextClosestTarget(class_3218 var1, BoryaEntity var2, AddonBoryaState.Data var3, long var4) {
      this.skippedUntil.entrySet().removeIf(var2x -> var2x.getValue() <= var4);
      class_2338 var6 = null;
      int var7 = -1;
      double var8 = Double.MAX_VALUE;
      Iterator var10 = var3.targetedMineQueue.iterator();
      int var11 = 0;

      while (var10.hasNext()) {
         class_2338 var12 = (class_2338)var10.next();
         if (var12 == null) {
            var10.remove();
         } else {
            class_2680 var13 = var1.method_8320(var12);
            if (!isSafeToMineBlock(var1, var2, var12, var13)) {
               if (var13.method_26204() instanceof class_2346 && var3.targetedMineQueue.contains(var12.method_10084())) {
                  var11++;
               } else {
                  var10.remove();
               }
            } else if (var4 < this.skippedUntil.getOrDefault(var12.method_10063(), 0L)) {
               var11++;
            } else {
               double var14 = var2.method_5649(var12.method_10263() + 0.5, var12.method_10264() + 0.5, var12.method_10260() + 0.5);
               boolean var16 = hasExposedFace(var1, var12);
               boolean var17 = var16 && var14 <= 20.25 && CoreBugFixHooks.hasLineOfSightToBlock(var2, var1, var12);
               double var18 = var14 + (var16 ? 0.0 : 1000.0) + (var17 ? -250.0 : 0.0);
               if (var18 < var8) {
                  var8 = var18;
                  var6 = var12;
                  var7 = var11;
               }

               var11++;
            }
         }
      }

      if (var7 >= 0) {
         var3.targetedMineQueue.remove(var7);
         return var6;
      } else {
         return !var3.targetedMineQueue.isEmpty() ? var3.targetedMineQueue.remove(0) : null;
      }
   }

   public static List<class_1542> spawnPhysicalDrops(class_3218 var0, class_2338 var1, List<class_1799> var2) {
      ArrayList var3 = new ArrayList();
      if (var0 != null && var1 != null && var2 != null && !var2.isEmpty()) {
         double var4 = var1.method_10263() + 0.5;
         double var6 = var1.method_10264() + 0.35;
         double var8 = var1.method_10260() + 0.5;

         for (class_1799 var11 : var2) {
            if (var11 != null && !var11.method_7960()) {
               double var12 = (var0.method_8409().method_43058() - 0.5) * 0.14;
               double var14 = 0.15 + var0.method_8409().method_43058() * 0.08;
               double var16 = (var0.method_8409().method_43058() - 0.5) * 0.14;
               class_1542 var18 = new class_1542(var0, var4, var6, var8, var11.method_7972(), var12, var14, var16);
               var18.method_6982(10);
               var0.method_8649(var18);
               var3.add(var18);
            }
         }

         return var3;
      } else {
         return var3;
      }
   }

   private void tickCollectDrops(BoryaEntity var1, class_3218 var2, AddonBoryaState.Data var3) {
      Iterator var4 = this.spawnedDropIds.iterator();

      while (var4.hasNext()) {
         UUID var5 = (UUID)var4.next();
         if (!(
            var2.method_14190(var5) instanceof class_1542 var7 && var7.method_5805() && !var7.method_6983().method_7960() && !(var1.method_5858(var7) > 256.0)
         )) {
            var4.remove();
         }
      }

      if (this.pickupTarget == null
         || !this.pickupTarget.method_5805()
         || this.pickupTarget.method_6983().method_7960()
         || !this.spawnedDropIds.contains(this.pickupTarget.method_5667())) {
         this.pickupTarget = null;
         this.pickupTicks = 0;
         double var12 = Double.MAX_VALUE;

         for (UUID var8 : this.spawnedDropIds) {
            if (var2.method_14190(var8) instanceof class_1542 var9 && var9.method_5805() && !var9.method_6983().method_7960()) {
               double var16 = var1.method_5858(var9);
               if (var16 < var12) {
                  var12 = var16;
                  this.pickupTarget = var9;
               }
            }
         }

         if (this.pickupTarget == null) {
            this.collectingDrops = false;
            if (var3.targetedMineQueue.isEmpty()) {
               this.finishOrDeliver(var1, var3);
            }

            return;
         }
      }

      double var13 = var1.method_5858(this.pickupTarget);
      if (var13 <= 3.24) {
         if (this.pickupTarget.method_6977() && this.pickupTicks < 14) {
            this.pickupTicks++;
            var1.method_5942().method_6340();
            var1.method_5988().method_6226(this.pickupTarget, 20.0F, 20.0F);
         } else {
            class_1799 var15 = this.pickupTarget.method_6983().method_7972();
            var1.method_6103(this.pickupTarget, var15.method_7947());
            var2.method_8396((class_1657)null, var1.method_24515(), class_3417.field_15197, class_3419.field_15254, 0.55F, 1.25F);
            this.spawnedDropIds.remove(this.pickupTarget.method_5667());
            this.pickupTarget.method_31472();
            this.pickupTarget = null;
            this.pickupTicks = 0;
            if (!var15.method_7960()) {
               if (var3.targetedMineDeliverTo != null) {
                  var3.targetedMineCollected.add(var15);
               } else {
                  AddonBoryaState.stowOrDrop(var1, var15);
               }
            }
         }
      } else if (++this.pickupTicks > 70) {
         this.spawnedDropIds.remove(this.pickupTarget.method_5667());
         this.pickupTarget = null;
         this.pickupTicks = 0;
      } else {
         if (this.repathCooldown <= 0) {
            var1.method_5942().method_6335(this.pickupTarget, 1.18);
            this.repathCooldown = 8;
         }

         var1.method_5988().method_6226(this.pickupTarget, 20.0F, 20.0F);
      }
   }

   private void finishOrDeliver(BoryaEntity var1, AddonBoryaState.Data var2) {
      this.restoreSwappedTool(var1);
      if (var2.targetedMineDeliverTo != null && this.expectedDroppedCount > 0 && !this.minedItemTypes.isEmpty() && var1.bag() != null) {
         int var3 = 0;

         for (class_1799 var5 : var2.targetedMineCollected) {
            if (var5 != null && !var5.method_7960()) {
               var3 += var5.method_7947();
            }
         }

         int var11 = this.expectedDroppedCount - var3;
         if (var11 > 0) {
            class_1263 var13 = var1.bag();
            int var6 = var13.method_5439();

            for (int var7 = 0; var7 < var6 && var11 > 0; var7++) {
               class_1799 var8 = var13.method_5438(var7);
               if (!var8.method_7960() && this.minedItemTypes.contains(var8.method_7909())) {
                  int var9 = Math.min(var11, var8.method_7947());
                  var2.targetedMineCollected.add(var8.method_7971(var9));
                  if (var8.method_7960()) {
                     var13.method_5447(var7, class_1799.field_8037);
                  }

                  var11 -= var9;
               }
            }

            var13.method_5431();
         }
      }

      if (var2.targetedMineDeliverTo != null && !var2.targetedMineCollected.isEmpty()) {
         this.delivering = true;
         this.deliverTicks = 0;
         this.repathCooldown = 0;
         AddonBoryaState.setStatus(var1, "Несёт добычу тебе", class_1802.field_8713);
      } else {
         boolean var10 = BoryaSmartMineHelper.isAutoAssistActive(var1);
         BoryaSmartMineHelper.clearAutoAssist(var1);
         if (this.minedCount > 0) {
            String var12 = var10 ? "Вот, помог докопать!" : "Готово, добыл все что просил!";
            AddonSpeech.speakExact(var1, var12, "радость", 9, (String)null, (class_243)null);
            if (var1.method_37908() instanceof class_3218 var14) {
               BoryaReactionAnimHelper.playEmote(var1, var14, 15, 40);
            }
         }

         var2.targetedMineQueue.clear();
         AddonBoryaState.stopOrder(var1);
         maybeRestoreFollowAfterMine(var1);
      }
   }

   private static class_2338 findStandPosNearBlock(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      class_2338 var3 = var2;

      for (int var4 = 0; var4 <= 5; var4++) {
         class_2338 var5 = var2.method_10087(var4);
         class_2680 var6 = var0.method_8320(var5.method_10074());
         if (!var6.method_26215()
            && var6.method_26216(var0, var5.method_10074())
            && !var6.method_26164(class_3481.field_15475)
            && !var6.method_26164(class_3481.field_15503)) {
            var3 = var5;
            break;
         }
      }

      class_2338 var14 = null;
      double var15 = Double.MAX_VALUE;

      for (class_2350 var8 : class_2353.field_11062) {
         for (int var9 = -1; var9 <= 1; var9++) {
            class_2338 var10 = var3.method_10093(var8).method_10086(var9);
            class_2680 var11 = var0.method_8320(var10.method_10074());
            if (var0.method_8320(var10).method_26220(var0, var10).method_1110()
               && var0.method_8320(var10.method_10084()).method_26220(var0, var10.method_10084()).method_1110()
               && !var11.method_26220(var0, var10.method_10074()).method_1110()
               && !var11.method_26164(class_3481.field_16584)
               && !var11.method_26164(class_3481.field_15504)
               && !var11.method_26164(class_3481.field_25147)) {
               double var12 = var1.method_5649(var10.method_10263() + 0.5, var10.method_10264(), var10.method_10260() + 0.5);
               if (var12 < var15) {
                  var15 = var12;
                  var14 = var10;
               }
            }
         }
      }

      return var14 != null ? var14 : var3;
   }

   private void tickDelivery(BoryaEntity var1, class_3218 var2, AddonBoryaState.Data var3) {
      class_3222 var4 = var3.targetedMineDeliverTo != null ? var2.method_8503().method_3760().method_14602(var3.targetedMineDeliverTo) : null;
      if (var4 != null && var4.method_5805() && !var4.method_7325() && var4.method_37908() == var2 && ++this.deliverTicks <= 600) {
         double var17 = var1.method_5858(var4);
         if (var17 <= 6.25) {
            var1.stop();
            var1.method_5942().method_6340();
            var1.method_5988().method_6226(var4, 20.0F, 20.0F);
            var1.eyes().смотреть(var4.method_33571(), true);
            ArrayList var7 = new ArrayList();
            int var8 = 0;

            for (class_1799 var10 : var3.targetedMineCollected) {
               if (var10 != null && !var10.method_7960()) {
                  var8 += var10.method_7947();
                  class_1799 var11 = var10.method_7972();

                  for (class_1799 var13 : var7) {
                     if (class_1799.method_31577(var13, var11) && var13.method_7947() < var13.method_7914()) {
                        int var14 = Math.min(var11.method_7947(), var13.method_7914() - var13.method_7947());
                        var13.method_7933(var14);
                        var11.method_7934(var14);
                        if (var11.method_7960()) {
                           break;
                        }
                     }
                  }

                  if (!var11.method_7960()) {
                     var7.add(var11);
                  }
               }
            }

            var1.method_6104(class_1268.field_5808);
            class_243 var18 = var1.method_33571().method_1031(0.0, -0.25, 0.0);
            class_243 var19 = var4.method_19538().method_1031(0.0, 0.9, 0.0).method_1020(var18);
            double var20 = Math.max(0.01, var19.method_1033());
            class_243 var21 = var19.method_1021(1.0 / var20);

            for (class_1799 var15 : var7) {
               class_1542 var16 = new class_1542(
                  var2, var18.field_1352 + var21.field_1352 * 0.45, var18.field_1351, var18.field_1350 + var21.field_1350 * 0.45, var15
               );
               var16.method_18800(var21.field_1352 * 0.16, 0.12, var21.field_1350 * 0.16);
               var16.method_6982(6);
               var2.method_8649(var16);
            }

            var3.targetedMineCollected.clear();
            var3.targetedMineDeliverTo = null;
            this.delivering = false;
            boolean var23 = BoryaSmartMineHelper.isAutoAssistActive(var1);
            BoryaSmartMineHelper.clearAutoAssist(var1);
            String var24 = var3.targetedMineLabel != null ? var3.targetedMineLabel : "добычу";
            BoryaReactionAnimHelper.playEmote(var1, var2, 15, 45);
            String var25 = var23 ? "Держи, помог добыть: " + var8 + "!" : "Держи, принес " + var24 + ", всего " + var8 + "!";
            AddonSpeech.speakExact(var1, var25, "радость", 9, (String)null, var4.method_33571());
            AddonBoryaState.stopOrder(var1);
            maybeRestoreFollowAfterMine(var1);
         } else {
            if (this.repathCooldown <= 0) {
               CoreBugFixHooks.navigateToWorkTarget(var1, var2, var4.method_24515(), 1.22);
               this.repathCooldown = 8;
            }

            var1.method_5988().method_6226(var4, 20.0F, 20.0F);
         }
      } else {
         for (class_1799 var6 : var3.targetedMineCollected) {
            if (!var6.method_7960()) {
               AddonBoryaState.stowOrDrop(var1, var6.method_7972());
            }
         }

         var3.targetedMineCollected.clear();
         var3.targetedMineDeliverTo = null;
         this.delivering = false;
         AddonBoryaState.stopOrder(var1);
         maybeRestoreFollowAfterMine(var1);
      }
   }

   private static void registerAimTarget(BoryaEntity var0, class_3218 var1, class_2338 var2, class_2680 var3) {
      AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
      var4.activeMineAimPos = var2.method_10062();
      var4.activeMineAimState = var3;
      var4.activeMineAimUntilTick = var1.method_8510() + 8L;
      var0.eyes().смотреть(class_243.method_24953(var2), false);
   }

   private void restoreSwappedTool(BoryaEntity var1) {
      if (this.swappedBagSlot >= 0) {
         class_1799 var2 = var1.method_6047().method_7972();
         class_1263 var3 = var1.bag();
         class_1799 var4 = this.savedMain;
         boolean var5 = !this.swappedFromEmptyHand && var4.method_7960() && var3 != null && this.swappedBagSlot < var3.method_5439();
         if (var5) {
            var4 = var3.method_5438(this.swappedBagSlot).method_7972();
         }

         if (var1.method_5968() != null
            && (var2.method_7909() instanceof class_1829 || var2.method_7909() instanceof class_1743)
            && (var4.method_7909() instanceof class_1810 || var4.method_7909() instanceof class_1821 || var4.method_7909() instanceof class_1794)) {
            this.savedMain = class_1799.field_8037;
            this.swappedBagSlot = -1;
            this.swappedFromEmptyHand = false;
            return;
         }

         if (var5) {
            var3.method_5447(this.swappedBagSlot, class_1799.field_8037);
            var3.method_5431();
         }

         if (!var2.method_7960()) {
            if (var3 != null
               && this.swappedBagSlot < var3.method_5439()
               && var3.method_5438(this.swappedBagSlot).method_7960()
               && var3.method_5437(this.swappedBagSlot, var2)) {
               var3.method_5447(this.swappedBagSlot, var2);
               var3.method_5431();
            } else {
               AddonBoryaState.stowOrDrop(var1, var2);
            }
         }

         var1.method_6122(class_1268.field_5808, var4);
         this.savedMain = class_1799.field_8037;
         this.swappedBagSlot = -1;
         this.swappedFromEmptyHand = false;
      }
   }

   private static float toolScoreForBlock(class_1799 var0, class_2680 var1, boolean var2, boolean var3, boolean var4) {
      if (!var0.method_7960() && CoreBugFixHooks.canBoryaUseToolOrWeapon(var0)) {
         boolean var5 = var2 && var0.method_7909() instanceof class_1743
            || var3 && var0.method_7909() instanceof class_1821
            || var4 && var0.method_7909() instanceof class_1794
            || !var2 && !var3 && !var4 && var0.method_7909() instanceof class_1810;
         boolean var6 = !var1.method_29291() || var0.method_7951(var1);
         if (!var5 && !var0.method_7951(var1)) {
            return 0.0F;
         }

         float var7 = var0.method_7924(var1);
         return (var6 ? 100.0F : 0.0F) + var7;
      } else {
         return 0.0F;
      }
   }

   private void swapBestToolFor(BoryaEntity var1, class_2680 var2) {
      this.restoreSwappedTool(var1);
      boolean var3 = var2.method_26164(class_3481.field_33713);
      boolean var4 = var2.method_26164(class_3481.field_33716);
      boolean var5 = var2.method_26164(class_3481.field_33714);
      class_1799 var6 = var1.method_6047();
      float var7 = toolScoreForBlock(var6, var2, var3, var4, var5);
      class_1263 var8 = var1.bag();
      int var9 = -1;

      for (int var10 = 0; var10 < var8.method_5439(); var10++) {
         class_1799 var11 = var8.method_5438(var10);
         float var12 = toolScoreForBlock(var11, var2, var3, var4, var5);
         if (var12 > var7) {
            var7 = var12;
            var9 = var10;
         }
      }

      if (var9 >= 0) {
         class_1799 var15 = var8.method_5438(var9).method_7972();
         class_1799 var16 = var6.method_7972();
         if (var16.method_7960()) {
            var8.method_5447(var9, class_1799.field_8037);
            var8.method_5431();
            var1.method_6122(class_1268.field_5808, var15);
            this.savedMain = class_1799.field_8037;
            this.swappedBagSlot = var9;
            this.swappedFromEmptyHand = true;
         } else if (var9 < AddonBoryaState.mainBagLimit(var8) && var8.method_5437(var9, var16)) {
            var8.method_5447(var9, var16);
            var8.method_5431();
            var1.method_6122(class_1268.field_5808, var15);
            this.savedMain = class_1799.field_8037;
            this.swappedBagSlot = var9;
            this.swappedFromEmptyHand = false;
         } else {
            int var17 = AddonBoryaState.mainBagLimit(var8);
            int var13 = -1;

            for (int var14 = 0; var14 < var17; var14++) {
               if (var8.method_5438(var14).method_7960() && var8.method_5437(var14, var16)) {
                  var13 = var14;
                  break;
               }
            }

            if (var13 >= 0) {
               var8.method_5447(var9, class_1799.field_8037);
               var8.method_5447(var13, var16);
               var8.method_5431();
               var1.method_6122(class_1268.field_5808, var15);
               this.savedMain = class_1799.field_8037;
               this.swappedBagSlot = var13;
               this.swappedFromEmptyHand = false;
            } else {
               this.savedMain = var16;
               var8.method_5447(var9, class_1799.field_8037);
               var8.method_5431();
               var1.method_6122(class_1268.field_5808, var15);
               this.swappedBagSlot = var9;
               this.swappedFromEmptyHand = false;
            }
         }
      }
   }

   public static boolean isSafeToMineBlock(class_3218 var0, BoryaEntity var1, class_2338 var2, class_2680 var3) {
      if (var2 == null
         || !var0.method_8477(var2)
         || var3 == null
         || var3.method_26215()
         || var3.method_26214(var0, var2) < 0.0F
         || !var0.method_8316(var2).method_15769()) {
         return false;
      }

      if (isAlwaysProtectedBlock(var0, var2, var3)) {
         return false;
      }

      class_2680 var4 = var0.method_8320(var2.method_10084());
      if (isAlwaysProtectedBlock(var0, var2.method_10084(), var4)) {
         return false;
      }

      if (var4.method_26204() instanceof class_2346) {
         return false;
      }

      if (!var0.method_8316(var2.method_10084()).method_15769()) {
         return false;
      }

      for (class_2350 var8 : class_2350.values()) {
         class_2338 var9 = var2.method_10093(var8);
         if (var0.method_8316(var9).method_15767(class_3486.field_15518)) {
            return false;
         }

         if (var3.method_27852(class_2246.field_10540) && var0.method_8320(var9).method_27852(class_2246.field_10316)) {
            return false;
         }
      }

      if (var1 != null && var2.equals(var1.method_24515().method_10074())) {
         boolean var10 = false;

         for (int var11 = 1; var11 <= 3; var11++) {
            class_2338 var12 = var2.method_10087(var11);
            if (var0.method_8316(var12).method_15767(class_3486.field_15518)) {
               return false;
            }

            if (!var0.method_8320(var12).method_26220(var0, var12).method_1110()) {
               var10 = true;
               break;
            }
         }

         if (!var10) {
            return false;
         }
      }

      return true;
   }

   public static boolean isAlwaysProtectedBlock(class_3218 var0, class_2338 var1, class_2680 var2) {
      if (var2 == null || var2.method_26215()) {
         return false;
      } else if (var0.method_8321(var1) != null) {
         return true;
      } else {
         class_2248 var3 = var2.method_26204();
         if (var2.method_26164(class_3481.field_16443)
            || var2.method_26164(class_3481.field_15495)
            || var2.method_26164(class_3481.field_15487)
            || var2.method_26164(class_3481.field_16584)
            || var2.method_26164(class_3481.field_25147)
            || var2.method_26164(class_3481.field_15504)
            || var2.method_26164(class_3481.field_15500)
            || var2.method_26164(class_3481.field_15501)
            || var2.method_26164(class_3481.field_23799)
            || var2.method_26164(class_3481.field_15486)
            || var2.method_26164(class_3481.field_15463)
            || var2.method_26164(class_3481.field_15493)
            || var2.method_26164(class_3481.field_24076)
            || var2.method_26164(class_3481.field_21490)
            || var2.method_26164(class_3481.field_15479)
            || var2.method_26164(class_3481.field_26983)
            || var2.method_26164(class_3481.field_15470)) {
            return true;
         } else if (var3 != class_2246.field_9980
            && var3 != class_2246.field_16329
            && var3 != class_2246.field_16337
            && var3 != class_2246.field_16335
            && var3 != class_2246.field_10083
            && var3 != class_2246.field_16336
            && var3 != class_2246.field_16331
            && var3 != class_2246.field_10485
            && var3 != class_2246.field_10333
            && var3 != class_2246.field_10593
            && var3 != class_2246.field_27097
            && var3 != class_2246.field_27098
            && var3 != class_2246.field_17563
            && var3 != class_2246.field_10179
            && var3 != class_2246.field_10223
            && var3 != class_2246.field_10336
            && var3 != class_2246.field_10099
            && var3 != class_2246.field_22092
            && var3 != class_2246.field_22093
            && var3 != class_2246.field_16541
            && var3 != class_2246.field_22110
            && var3 != class_2246.field_9983
            && var3 != class_2246.field_16492
            && var3 != class_2246.field_10504
            && var3 != class_2246.field_40276
            && var3 != class_2246.field_16332
            && var3 != class_2246.field_10363
            && var3 != class_2246.field_10523
            && var3 != class_2246.field_10301
            && var3 != class_2246.field_10524
            && var3 != class_2246.field_10560
            && var3 != class_2246.field_10615
            && var3 != class_2246.field_10282
            && var3 != class_2246.field_10450
            && var3 != class_2246.field_10377
            && var3 != class_2246.field_10316
            && var3 != class_2246.field_10027
            && var3 != class_2246.field_10398
            && var3 != class_2246.field_10362
            && var3 != class_2246.field_23261
            && var3 != class_2246.field_23152
            && var3 != class_2246.field_10081
            && var3 != class_2246.field_10183
            && var3 != class_2246.field_10375
            && var3 != class_2246.field_10260
            && var3 != class_2246.field_10327
            && var3 != class_2246.field_10502
            && var3 != class_2246.field_10613
            && var3 != class_2246.field_38420) {
            String var4 = class_7923.field_41175.method_10221(var3).method_12832();
            return var4.contains("glass")
               || var4.contains("furnace")
               || var4.contains("chest")
               || var4.contains("barrel")
               || var4.contains("hopper")
               || var4.contains("dispenser")
               || var4.contains("dropper")
               || var4.contains("smoker")
               || var4.contains("bed")
               || var4.contains("door")
               || var4.contains("lantern")
               || var4.contains("sign");
         } else {
            return true;
         }
      }
   }

   public static boolean isProtectedHouseBlock(class_3218 var0, BoryaEntity var1, class_2338 var2, boolean var3) {
      class_2680 var4 = var0.method_8320(var2);
      if (isAlwaysProtectedBlock(var0, var2, var4)) {
         return true;
      } else if (!var3) {
         return isNearHome(var1, var2) ? true : isBuiltMaterial(var4);
      } else {
         return isNearHome(var1, var2) && isBuiltMaterial(var4);
      }
   }

   public static boolean isBuiltMaterial(class_2680 var0) {
      if (!var0.method_26164(class_3481.field_15471)
         && !var0.method_26164(class_3481.field_15459)
         && !var0.method_26164(class_3481.field_15469)
         && !var0.method_26164(class_3481.field_15481)
         && !var0.method_26164(class_3481.field_36265)) {
         String var1 = class_7923.field_41175.method_10221(var0.method_26204()).method_12832();
         return var1.contains("bricks")
            || var1.contains("concrete")
            || var1.contains("polished_")
            || var1.contains("smooth_")
            || var1.contains("chiseled_")
            || var1.contains("stripped_")
            || var1.endsWith("_wood")
            || var1.endsWith("_hyphae");
      } else {
         return true;
      }
   }

   public static boolean isNearHome(BoryaEntity var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         HomeMemory.Дом var2 = var0.дом().дом();
         if (var2 == null) {
            return false;
         }

         if (BoryaBed.вДоме(var2, var1)) {
            return true;
         }

         double var3 = Math.abs(var1.method_10263() + 0.5 - var2.x());
         double var5 = Math.abs(var1.method_10260() + 0.5 - var2.z());
         if (var1.method_10264() >= var2.низ() - 1 && var1.method_10264() <= var2.верх() + 3 && var3 <= 10.0 && var5 <= 10.0) {
            for (byte var7 = -2; var7 <= 2; var7 += 2) {
               for (byte var8 = -2; var8 <= 2; var8 += 2) {
                  if (BoryaBed.вДоме(var2, var1.method_10069(var7, 0, var8))) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isNaturalTreeLog(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      class_2680 var3 = var0.method_8320(var2);
      if (!var3.method_26164(class_3481.field_15475)) {
         return false;
      }

      if (isProtectedHouseBlock(var0, var1, var2, false)) {
         return false;
      }

      for (int var4 = -2; var4 <= 2; var4++) {
         for (int var5 = -1; var5 <= 2; var5++) {
            for (int var6 = -2; var6 <= 2; var6++) {
               if (var4 != 0 || var5 != 0 || var6 != 0) {
                  class_2338 var7 = var2.method_10069(var4, var5, var6);
                  class_2680 var8 = var0.method_8320(var7);
                  if (!var8.method_26215()
                     && !var8.method_26164(class_3481.field_15475)
                     && !var8.method_26164(class_3481.field_15503)
                     && (isAlwaysProtectedBlock(var0, var7, var8) || isBuiltMaterial(var8))) {
                     return false;
                  }
               }
            }
         }
      }

      class_2338 var11 = var2;

      for (int var12 = 1; var12 <= 24; var12++) {
         class_2338 var14 = var11.method_10084();
         if (var0.method_8320(var14).method_26164(class_3481.field_15475)) {
            var11 = var14;
         } else {
            class_2338 var16 = null;

            for (int var18 = -1; var18 <= 1 && var16 == null; var18++) {
               for (int var9 = -1; var9 <= 1 && var16 == null; var9++) {
                  if (var18 != 0 || var9 != 0) {
                     class_2338 var10 = var11.method_10069(var18, 1, var9);
                     if (var0.method_8320(var10).method_26164(class_3481.field_15475)) {
                        var16 = var10;
                     }
                  }
               }
            }

            if (var16 == null) {
               break;
            }

            var11 = var16;
         }
      }

      for (int var13 = 0; var13 <= 6; var13++) {
         for (int var15 = -3; var15 <= 3; var15++) {
            for (int var17 = -3; var17 <= 3; var17++) {
               if (var0.method_8320(var11.method_10069(var15, var13, var17)).method_26164(class_3481.field_15503)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static List<class_2338> findSafeResourceBlocks(
      class_3218 var0, BoryaEntity var1, class_2338 var2, int var3, Predicate<class_2680> var4, int var5, boolean var6
   ) {
      int var7 = var6 ? 4 : 16;
      int var8 = var6 ? 7 : 12;
      ArrayList var9 = new ArrayList();

      for (class_2338 var11 : class_2338.method_10097(var2.method_10069(-var3, -var7, -var3), var2.method_10069(var3, var8, var3))) {
         if (var0.method_8477(var11)) {
            class_2680 var12 = var0.method_8320(var11);
            if (var4.test(var12) && (var6 ? isNaturalTreeLog(var0, var1, var11) : !isProtectedHouseBlock(var0, var1, var11, false))) {
               var9.add(var11.method_10062());
            }
         }
      }

      if (var9.isEmpty()) {
         return List.of();
      }

      var9.sort(Comparator.comparingDouble(var3x -> {
         if (!var6) {
            double var11x = var3x.method_10262(var2);
            class_2338 var12x = var3x.method_10084();
            boolean var7x = !var0.method_8316(var12x).method_15769();
            boolean var13 = !var0.method_8320(var12x).method_26215() && !var7x;
            return var11x + (var7x ? 180.0 : (var13 ? 60.0 : 0.0));
         } else {
            double var4x = var3x.method_10263() - var2.method_10263();
            double var6x = var3x.method_10260() - var2.method_10260();
            double var8x = Math.abs(var3x.method_10264() - var2.method_10264()) * 24.0;
            boolean var10 = !var0.method_8320(var3x.method_10074()).method_26164(class_3481.field_15475);
            return var4x * var4x + var6x * var6x + var8x + (var10 ? 0.0 : 18.0);
         }
      }));
      ArrayList var21 = new ArrayList();
      HashSet var22 = new HashSet();
      Predicate var23 = var4x -> {
         class_2680 var5x = var0.method_8320(var4x);
         if (!var4.test(var5x)) {
            return false;
         } else {
            return var6 ? isNaturalTreeLog(var0, var1, var4x) : !isProtectedHouseBlock(var0, var1, var4x, false);
         }
      };

      for (class_2338 var14 : var9) {
         if (var21.size() >= var5) {
            break;
         }

         if (!var22.contains(var14)) {
            int var15 = var5 - var21.size();
            int var16 = var14.method_10264() + 4;
            Predicate var17 = var6 ? var2x -> var2x.method_10264() <= var16 && var23.test(var2x) : var23;
            List var18 = expandSafeVein(var0, var14, var17, var15);
            if (var6) {
               var18.sort(Comparator.comparingInt(class_2382::method_10264));
            }

            for (class_2338 var20 : var18) {
               if (var22.add(var20)) {
                  var21.add(var20);
                  if (var21.size() >= var5) {
                     break;
                  }
               }
            }
         }
      }

      return var21;
   }

   public static List<class_2338> expandSafeVein(class_3218 var0, class_2338 var1, Predicate<class_2338> var2, int var3) {
      ArrayList var4 = new ArrayList();
      HashSet var5 = new HashSet();
      ArrayDeque var6 = new ArrayDeque();
      class_2338 var7 = var1.method_10062();
      var6.add(var7);
      var5.add(var7);

      while (!var6.isEmpty() && var4.size() < var3) {
         class_2338 var8 = (class_2338)var6.poll();
         if (var2.test(var8)) {
            var4.add(var8);

            for (int var9 = -1; var9 <= 1; var9++) {
               for (int var10 = -1; var10 <= 1; var10++) {
                  for (int var11 = -1; var11 <= 1; var11++) {
                     if (var9 != 0 || var10 != 0 || var11 != 0) {
                        class_2338 var12 = var8.method_10069(var9, var10, var11).method_10062();
                        if (var5.add(var12) && var2.test(var12)) {
                           var6.add(var12);
                        }
                     }
                  }
               }
            }
         }
      }

      return var4;
   }

   public static List<class_2338> expandVein(class_3218 var0, class_2338 var1, Predicate<class_2680> var2, int var3) {
      return expandSafeVein(var0, var1, var2x -> var2.test(var0.method_8320(var2x)) && !isAlwaysProtectedBlock(var0, var2x, var0.method_8320(var2x)), var3);
   }

   public static class_2338 findNearestMatchingBlock(class_3218 var0, class_2338 var1, int var2, Predicate<class_2680> var3) {
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (class_2338 var8 : class_2338.method_10097(var1.method_10069(-var2, -6, -var2), var1.method_10069(var2, 8, var2))) {
         if (var0.method_8477(var8)) {
            class_2680 var9 = var0.method_8320(var8);
            if (var3.test(var9) && !isAlwaysProtectedBlock(var0, var8, var9)) {
               double var10 = var8.method_10262(var1);
               if (var10 < var5) {
                  var5 = var10;
                  var4 = var8.method_10062();
               }
            }
         }
      }

      return var4;
   }

   public static boolean isAnyOre(class_2680 var0) {
      class_2248 var1 = var0.method_26204();
      return var0.method_26164(class_3481.field_29193)
         || var0.method_26164(class_3481.field_28988)
         || var0.method_26164(class_3481.field_29195)
         || var0.method_26164(class_3481.field_23062)
         || var0.method_26164(class_3481.field_28990)
         || var0.method_26164(class_3481.field_28991)
         || var0.method_26164(class_3481.field_28989)
         || var0.method_26164(class_3481.field_29194)
         || var1 == class_2246.field_10213
         || var1 == class_2246.field_22109;
   }
}
