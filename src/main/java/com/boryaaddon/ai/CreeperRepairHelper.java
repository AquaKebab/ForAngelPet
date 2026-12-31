package com.boryaaddon.ai;

import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1548;
import net.minecraft.class_1738;
import net.minecraft.class_1747;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1770;
import net.minecraft.class_1781;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1819;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2281;
import net.minecraft.class_2320;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2343;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2472;
import net.minecraft.class_2482;
import net.minecraft.class_2488;
import net.minecraft.class_2498;
import net.minecraft.class_2542;
import net.minecraft.class_2680;
import net.minecraft.class_2771;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3708;
import net.minecraft.class_5321;
import net.minecraft.class_5544;
import net.minecraft.class_7923;
import net.minecraft.class_8169;
import net.minecraft.server.MinecraftServer;

public final class CreeperRepairHelper {
   private static final int MAX_TRACKED_PER_DIM = 4096;
   private static final Random RNG = new Random();
   private static final Map<class_5321<class_1937>, LinkedHashMap<class_2338, class_2680>> PLAYER_BLOCKS = new ConcurrentHashMap<>();
   private static final Map<UUID, CreeperRepairHelper.PendingBlast> PENDING_BLASTS = new ConcurrentHashMap<>();
   private static final Map<UUID, CreeperRepairHelper.RepairJob> ACTIVE_REPAIRS = new ConcurrentHashMap<>();
   private static final String[] APOLOGY_LINES = new String[]{
      "Ой нет! Это же из-за меня крипер твой дом разнёс! Прости пожалуйста, сейчас соберу все вещи и помогу починить!",
      "Вот я растяпа, не уберёг твою постройку от крипера! Прости меня, уже бегу собирать ресурсы и заделывать дыру!",
      "Прости! Не успел отвести крипера подальше! Сейчас подберу всё, что выпало, и помогу восстановить!"
   };
   private static final String[] PLAYER_HELPING_LINES = new String[]{
      "Спасибо, что чинишь вместе со мной, вдвоём быстрее справимся!", "Прости ещё раз, я стараюсь всё аккуратно поставить на место!"
   };
   private static final String[] DONE_FULL_LINES = new String[]{
      "Фух, всё залатал! Прости ещё раз, в следующий раз крипера близко не подпущу!", "Готово, почти как новенькое! Обещаю быть аккуратнее с криперами!"
   };
   private static final String[] DONE_PARTIAL_LINES = new String[]{
      "Всё, что смог найти и скрафтить из твоих ресурсов, поставил обратно! На остальное блоков не хватило, прости меня!",
      "Поставил обратно все блоки, на которые хватило материалов! Осталось совсем чуть-чуть достроить, прости ещё раз!"
   };

   private CreeperRepairHelper() {
   }

   public static void clearAll() {
      PLAYER_BLOCKS.clear();
      PENDING_BLASTS.clear();
      ACTIVE_REPAIRS.clear();
   }

   public static boolean isRepairing(BoryaEntity var0) {
      return var0 != null && ACTIVE_REPAIRS.containsKey(var0.method_5667());
   }

   public static void cancelRepair(BoryaEntity var0) {
      if (var0 != null) {
         CreeperRepairHelper.RepairJob var1 = ACTIVE_REPAIRS.remove(var0.method_5667());
         if (var1 != null) {
            restoreSwappedHand(var0, var1);
         }

         PENDING_BLASTS.remove(var0.method_5667());
      }
   }

   public static void recordPlayerPlacedBlock(class_3218 var0, class_2338 var1, class_2680 var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.method_26215()) {
         if (isSimpleRebuildable(var2)) {
            LinkedHashMap var3 = PLAYER_BLOCKS.computeIfAbsent(var0.method_27983(), var0x -> new LinkedHashMap<class_2338, class_2680>(256, 0.75F, true) {
               @Override
               protected boolean removeEldestEntry(Entry<class_2338, class_2680> var1) {
                  return this.size() > 4096;
               }
            });
            synchronized (var3) {
               var3.put(var1.method_10062(), var2);
            }
         }
      }
   }

   public static void recordPlayerBrokeBlock(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         LinkedHashMap var2 = PLAYER_BLOCKS.get(var0.method_27983());
         if (var2 != null) {
            synchronized (var2) {
               var2.remove(var1);
            }
         }
      }
   }

   public static void onCreeperAboutToExplode(class_1548 var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var1) {
         BoryaEntity var19 = null;
         double var3 = 576.0;

         for (BoryaEntity var6 : var1.method_8390(BoryaEntity.class, var0.method_5829().method_1014(24.0), class_1309::method_5805)) {
            if (!var6.погиб() && !var6.вОбмороке() && !var6.method_6113()) {
               boolean var7 = var0.method_5968() == var6 || var6.method_5968() == var0 || var6.method_5858(var0) <= 576.0;
               if (var7) {
                  double var8 = var6.method_5858(var0);
                  if (var8 < var3) {
                     var3 = var8;
                     var19 = var6;
                  }
               }
            }
         }

         if (var19 != null) {
            class_2338 var20 = var0.method_24515();
            LinkedHashMap var21 = PLAYER_BLOCKS.get(var1.method_27983());
            LinkedHashMap var22 = new LinkedHashMap();
            ArrayList var23 = new ArrayList();
            byte var9 = 5;

            for (int var10 = -3; var10 <= 4; var10++) {
               for (int var11 = -var9; var11 <= var9; var11++) {
                  for (int var12 = -var9; var12 <= var9; var12++) {
                     if (var11 * var11 + var10 * var10 + var12 * var12 <= var9 * var9 + 2) {
                        class_2338 var13 = var20.method_10069(var11, var10, var12);
                        class_2680 var14 = var1.method_8320(var13);
                        if (!var14.method_26215()) {
                           if (var14.method_26204() instanceof class_2281 || var14.method_26204() instanceof class_3708) {
                              var23.add(var13.method_10062());
                           } else if (isSimpleRebuildable(var14)) {
                              boolean var15 = false;
                              if (var21 != null) {
                                 synchronized (var21) {
                                    var15 = var21.containsKey(var13);
                                 }
                              }

                              boolean var16 = TargetedMineLogic.isNearHome(var19, var13);
                              if (var15 || var16 || isClearlyBuiltStructureBlock(var14)) {
                                 var22.put(var13.method_10062(), var14);
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!var22.isEmpty() || !var23.isEmpty()) {
               PENDING_BLASTS.put(var19.method_5667(), new CreeperRepairHelper.PendingBlast(var20.method_10062(), var1.method_8510() + 3L, var22, var23));
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         long var6 = var1.method_8510();
         CreeperRepairHelper.PendingBlast var4 = PENDING_BLASTS.get(var0.method_5667());
         if (var4 != null && var6 >= var4.resolveAtTick) {
            PENDING_BLASTS.remove(var0.method_5667());
            evaluateAndStartRepair(var0, var1, var4, var6);
         }

         CreeperRepairHelper.RepairJob var5 = ACTIVE_REPAIRS.get(var0.method_5667());
         if (var5 != null) {
            if (var6 <= var5.expireAtTick
               && !BoryaPetHelper.isAnyPetSessionActive(var0)
               && !var0.method_6128()
               && !PortalAndDimensionHelper.hasActivePlayerCommand(var0, var6)
               && !PortalAndDimensionHelper.isEnteringPortal(var0)) {
               if (var0.method_5968() != null && var0.method_5968().method_5805() && var0.method_5858(var0.method_5968()) < 64.0) {
                  restoreSwappedHand(var0, var5);
               } else {
                  switch (var5.phase) {
                     case COLLECT_DROPS:
                        tickCollectDrops(var0, var1, var5, var6, false);
                        break;
                     case FETCH_SUPPLY:
                        tickFetchSupply(var0, var1, var5, var6);
                        break;
                     case CRAFT_AT_TABLE:
                        tickCraftAtTable(var0, var1, var5, var6);
                        break;
                     case PLACE_BLOCKS:
                        tickPlaceBlocks(var0, var1, var5, var6);
                        break;
                     case FINAL_COLLECT:
                        tickCollectDrops(var0, var1, var5, var6, true);
                        break;
                     case PLACE_CHEST:
                        tickPlaceChest(var0, var1, var5, var6);
                        break;
                     case DEPOSIT_LOOT:
                        tickDepositLoot(var0, var1, var5, var6);
                  }
               }
            } else {
               restoreSwappedHand(var0, var5);
               ACTIVE_REPAIRS.remove(var0.method_5667());
            }
         }
      } else {
         CreeperRepairHelper.RepairJob var2 = var0 != null ? ACTIVE_REPAIRS.get(var0.method_5667()) : null;
         if (var2 != null) {
            restoreSwappedHand(var0, var2);
         }
      }
   }

   private static void evaluateAndStartRepair(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.PendingBlast var2, long var3) {
      ArrayList var5 = new ArrayList();

      for (Entry var7 : var2.beforeSnapshot.entrySet()) {
         class_2338 var8 = (class_2338)var7.getKey();
         class_2680 var9 = var1.method_8320(var8);
         if (var9.method_26215() || var9.method_45474()) {
            var5.add(new CreeperRepairHelper.RepairTarget(var8, (class_2680)var7.getValue()));
         }
      }

      ArrayList var10 = new ArrayList();

      for (class_2338 var13 : var2.chestPositions) {
         class_2680 var15 = var1.method_8320(var13);
         if (var15.method_26215() || var15.method_45474()) {
            var10.add(var13);
         }
      }

      if (!var5.isEmpty() || !var10.isEmpty()) {
         var5.sort(
            Comparator.<CreeperRepairHelper.RepairTarget>comparingInt(var0x -> var0x.desiredState.method_27852(class_2246.field_9980) ? -1 : 0)
               .thenComparingInt(var0x -> var0x.pos.method_10264())
               .thenComparingDouble(var1x -> var1x.pos.method_10262(var2.center))
         );
         if (var5.size() > 36) {
            var5 = new ArrayList(var5.subList(0, 36));
         }

         PortalAndDimensionHelper.interruptCompetingTasks(var0);
         CreeperRepairHelper.RepairJob var12 = ACTIVE_REPAIRS.remove(var0.method_5667());
         if (var12 != null) {
            restoreSwappedHand(var0, var12);
         }

         ACTIVE_REPAIRS.put(var0.method_5667(), new CreeperRepairHelper.RepairJob(var2.center, var5, var10, var3));
         var0.eyes().лицоРеплики(5, 5.0F);
         var1.method_8396(null, var0.method_24515(), class_3417.field_14589, class_3419.field_15248, 0.78F, 0.8F);
         class_3222 var14 = findNearestPlayer(var1, var0, 26.0);
         class_243 var16 = var14 != null ? var14.method_33571() : class_243.method_24953(var2.center);
         AddonSpeech.speakExact(var0, APOLOGY_LINES[RNG.nextInt(APOLOGY_LINES.length)], "грусть", 5, null, var16);
      }
   }

   private static void tickCollectDrops(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3, boolean var5) {
      if (var3 < var2.collectUntilTick && countFreeBagSlots(var0) > 1) {
         if (var3 >= var2.nextCollectSweepTick) {
            var2.nextCollectSweepTick = var3 + 6L;
            class_238 var6 = new class_238(var2.craterCenter).method_1009(11.0, 5.0, 11.0);
            List var7 = var1.method_8390(class_1542.class, var6, var0x -> var0x.method_5805() && !var0x.method_6983().method_7960());
            if (var7.isEmpty()) {
               advanceAfterCollect(var0, var1, var2, var3, var5);
            } else {
               List var8 = new ArrayList(var7.size());

               for (class_1542 var10 : var7) {
                  if (!var10.method_6977()) {
                     var8.add(var10);
                  }
               }

               if (var8.isEmpty()) {
                  var8 = var7;
               }

               class_1542 var17 = null;
               double var18 = Double.MAX_VALUE;

               for (class_1542 var13 : var8) {
                  double var14 = var0.method_5858(var13);
                  if (var14 < var18) {
                     var18 = var14;
                     var17 = var13;
                  }
               }

               if (var17 == null) {
                  advanceAfterCollect(var0, var1, var2, var3, var5);
               } else {
                  aimAtPoint(var0, var17.method_19538().method_1031(0.0, 0.25, 0.0));
                  if (var18 <= 3.8) {
                     class_1799 var19 = var17.method_6983().method_7972();
                     int var20 = var19.method_7947();
                     class_1792 var21 = var19.method_7909();
                     class_1799 var15 = insertIntoBag(var0, var19);
                     int var16 = var20 - (var15.method_7960() ? 0 : var15.method_7947());
                     if (var16 > 0) {
                        var2.rescuedTotalPicked += var16;
                        var2.rescuedCounts.merge(var21, var16, Integer::sum);
                        if (var15.method_7960()) {
                           var17.method_31472();
                        } else {
                           var17.method_6979(var15);
                        }

                        var0.method_6104(class_1268.field_5808);
                        var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.48F, 1.12F);
                     } else {
                        advanceAfterCollect(var0, var1, var2, var3, var5);
                     }
                  } else if (var3 % 6L == 0L) {
                     CoreBugFixHooks.navigateToWorkTarget(var0, var1, var17.method_24515(), 1.24);
                  }
               }
            }
         }
      } else {
         advanceAfterCollect(var0, var1, var2, var3, var5);
      }
   }

   private static void advanceAfterCollect(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3, boolean var5) {
      if (!var5 && !var2.targets.isEmpty()) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
         var2.nextActionTick = var3 + 4L;
      } else {
         beginLootStoragePhase(var0, var1, var2, var3);
      }
   }

   private static void tickPlaceBlocks(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         Iterator var5 = var2.targets.iterator();

         while (var5.hasNext()) {
            CreeperRepairHelper.RepairTarget var6 = (CreeperRepairHelper.RepairTarget)var5.next();
            class_2680 var7 = var1.method_8320(var6.pos);
            if (!var7.method_26215() && !var7.method_45474()) {
               var5.remove();
               var2.playerHelpedCount++;
            }
         }

         if (var2.playerHelpedCount >= 2 && !var2.thankedPlayer) {
            var2.thankedPlayer = true;
            class_3222 var19 = findNearestPlayer(var1, var0, 16.0);
            if (var19 != null) {
               AddonSpeech.speakExact(var0, PLAYER_HELPING_LINES[RNG.nextInt(PLAYER_HELPING_LINES.length)], "радость", 9, null, var19.method_33571());
            }
         }

         if (var2.targets.isEmpty()) {
            restoreSwappedHand(var0, var2);
            startFinalCollectOrStore(var0, var1, var2, var3);
         } else {
            CreeperRepairHelper.RepairTarget var20 = null;
            int var21 = -1;

            for (int var8 = 0; var8 < var2.targets.size(); var8++) {
               CreeperRepairHelper.RepairTarget var9 = var2.targets.get(var8);
               if (findExactBlockSlot(var0, var9.desiredState.method_26204().method_8389()) != -99) {
                  var20 = var9;
                  var21 = var8;
                  break;
               }
            }

            if (var20 == null) {
               for (CreeperRepairHelper.RepairTarget var26 : var2.targets) {
                  class_1792 var10 = var26.desiredState.method_26204().method_8389();
                  if (!var2.failedCrafts.contains(var10) && canFitResultInBag(var0, var10) && canHonestlyCraftInBag(var0, var10)) {
                     class_2338 var11 = findNearestCraftingTable(var1, var2.craterCenter, 14);
                     var2.activeCraft = new CreeperRepairHelper.CraftOrder(var10, var11);
                     var2.phase = CreeperRepairHelper.RepairPhase.CRAFT_AT_TABLE;
                     var2.nextActionTick = var3 + 2L;
                     restoreSwappedHand(var0, var2);
                     return;
                  }
               }
            }

            if (var20 == null && countFreeBagSlots(var0) > 0) {
               CreeperRepairHelper.SupplyFetch var23 = findSupplyInNearbyChests(var0, var1, var2);
               if (var23 != null) {
                  var2.activeFetch = var23;
                  var2.phase = CreeperRepairHelper.RepairPhase.FETCH_SUPPLY;
                  var2.nextActionTick = var3 + 2L;
                  restoreSwappedHand(var0, var2);
                  return;
               }
            }

            if (var20 == null) {
               for (int var24 = 0; var24 < var2.targets.size(); var24++) {
                  CreeperRepairHelper.RepairTarget var27 = var2.targets.get(var24);
                  if (findFamilySubstituteSlot(var0, var27.desiredState) != -99) {
                     var20 = var27;
                     var21 = var24;
                     break;
                  }
               }
            }

            if (var20 == null) {
               restoreSwappedHand(var0, var2);
               startFinalCollectOrStore(var0, var1, var2, var3);
            } else {
               class_243 var25 = class_243.method_24953(var20.pos);
               double var28 = var0.method_19538().method_1025(var25);
               if (var28 > 13.0) {
                  aimAtPoint(var0, var25);
                  if (var3 % 6L == 0L) {
                     CoreBugFixHooks.navigateToWorkTarget(var0, var1, var20.pos, 1.2);
                  }

                  var20.stuckTicks++;
                  if (var20.stuckTicks > 85) {
                     var2.targets.remove(var21);
                  }
               } else {
                  class_238 var29 = new class_238(var20.pos);
                  if (var0.method_5829().method_994(var29)) {
                     class_243 var30 = var0.method_19538().method_1020(var25);
                     double var31 = Math.hypot(var30.field_1352, var30.field_1350);
                     double var15 = var31 < 0.05 ? 1.0 : var30.field_1352 / var31;
                     double var17 = var31 < 0.05 ? 0.0 : var30.field_1350 / var31;
                     var0.method_18800(var15 * 0.3, 0.34, var17 * 0.3);
                     var20.stuckTicks += 5;
                     if (var20.stuckTicks > 65) {
                        var2.targets.remove(var21);
                     }

                     var2.nextActionTick = var3 + 5L;
                  } else if (!var1.method_8390(class_3222.class, var29, var0x -> var0x.method_5805() && !var0x.method_7325()).isEmpty()) {
                     var20.stuckTicks += 4;
                     if (var20.stuckTicks > 65) {
                        var2.targets.remove(var21);
                     }

                     var2.nextActionTick = var3 + 8L;
                  } else if (!var20.desiredState.method_26184(var1, var20.pos)) {
                     var20.stuckTicks += 10;
                     if (var20.stuckTicks > 40) {
                        var2.targets.remove(var21);
                     } else {
                        var2.targets.remove(var21);
                        var2.targets.add(var20);
                     }
                  } else {
                     int var12 = findExactBlockSlot(var0, var20.desiredState.method_26204().method_8389());
                     if (var12 == -99) {
                        var12 = findFamilySubstituteSlot(var0, var20.desiredState);
                     }

                     if (var12 != -99) {
                        equipRealBlockInMainHand(var0, var2, var12);
                        var0.method_5942().method_6340();
                        aimAtPoint(var0, var25);
                        if (var20.aimTicks < 4) {
                           var20.aimTicks++;
                        } else {
                           class_2680 var13 = consumeRealBlockForTarget(var0, var2, var20.desiredState);
                           if (var13 == null) {
                              var2.targets.remove(var21);
                           } else {
                              var0.method_6104(class_1268.field_5808);
                              var1.method_8652(var20.pos, var13, 3);
                              recordPlayerPlacedBlock(var1, var20.pos, var13);
                              class_2498 var14 = var13.method_26231();
                              var1.method_8396(
                                 null,
                                 var20.pos,
                                 var14.method_10598(),
                                 class_3419.field_15245,
                                 (var14.method_10597() + 1.0F) * 0.5F,
                                 var14.method_10599() * 0.88F
                              );
                              var1.method_14199(
                                 new class_2388(class_2398.field_11217, var13), var25.field_1352, var25.field_1351, var25.field_1350, 7, 0.25, 0.25, 0.25, 0.05
                              );
                              var2.targets.remove(var21);
                              var2.placedCount++;
                              var2.nextActionTick = var3 + 8L;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickFetchSupply(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      CreeperRepairHelper.SupplyFetch var5 = var2.activeFetch;
      if (var5 == null) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
      } else {
         class_243 var6 = class_243.method_24953(var5.chestPos);
         double var7 = var0.method_19538().method_1025(var6);
         aimAtPoint(var0, var6);
         double var9 = Math.abs(var0.method_23318() - var5.chestPos.method_10264());
         if (!(var7 > 13.0) && !(var9 > 1.85)) {
            var0.method_5942().method_6340();
            class_1263 var20 = ChestSortLogic.resolveContainer(var1, var5.chestPos);
            if (var20 != null) {
               int var12 = var5.amount;
               int var13 = 0;

               for (int var14 = 0; var14 < var20.method_5439() && var12 > 0; var14++) {
                  class_1799 var15 = var20.method_5438(var14);
                  if (!var15.method_7960() && var15.method_7909() == var5.item) {
                     int var16 = Math.min(var12, var15.method_7947());
                     class_1799 var17 = var15.method_46651(var16);
                     class_1799 var18 = insertIntoBag(var0, var17);
                     int var19 = var16 - (var18.method_7960() ? 0 : var18.method_7947());
                     if (var19 <= 0) {
                        break;
                     }

                     var15.method_7934(var19);
                     if (var15.method_7960()) {
                        var20.method_5447(var14, class_1799.field_8037);
                     }

                     var12 -= var19;
                     var13 += var19;
                  }
               }

               if (var13 > 0) {
                  var20.method_5431();
                  var0.method_6104(class_1268.field_5808);
                  var1.method_8396(null, var5.chestPos, class_3417.field_14982, class_3419.field_15245, 0.55F, 1.0F);
                  var1.method_14199(class_2398.field_11211, var6.field_1352, var6.field_1351 + 0.65, var6.field_1350, 3, 0.2, 0.15, 0.2, 0.02);
               } else {
                  var2.failedChests.add(var5.chestPos);
               }
            } else {
               var2.failedChests.add(var5.chestPos);
            }

            var2.activeFetch = null;
            var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            var2.nextActionTick = var3 + 6L;
         } else {
            if (var3 % 6L == 0L) {
               class_243 var11 = CoreBugFixHooks.findAdjacentStandablePos(var0, var5.chestPos);
               CoreBugFixHooks.navigateToWorkTarget(var0, var1, class_2338.method_49637(var11.field_1352, var11.field_1351, var11.field_1350), 1.22);
            }

            var5.approachTicks++;
            if (var5.approachTicks > 80) {
               var2.failedChests.add(var5.chestPos);
               var2.activeFetch = null;
               var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            }
         }
      }
   }

   private static void tickCraftAtTable(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      CreeperRepairHelper.CraftOrder var5 = var2.activeCraft;
      if (var5 == null) {
         var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
      } else {
         if (var5.tablePos != null) {
            class_243 var6 = class_243.method_24953(var5.tablePos);
            double var7 = var0.method_19538().method_1025(var6);
            aimAtPoint(var0, var6);
            if (var7 > 13.0) {
               if (var3 % 6L == 0L) {
                  CoreBugFixHooks.navigateToWorkTarget(var0, var1, var5.tablePos, 1.22);
               }

               var5.approachTicks++;
               if (var5.approachTicks <= 75) {
                  return;
               }
            }

            var0.method_5942().method_6340();
         }

         if (var5.workTicks < 6) {
            var5.workTicks++;
            if (var5.workTicks == 3) {
               var0.method_6104(class_1268.field_5808);
               var1.method_8396(null, var0.method_24515(), class_3417.field_14808, class_3419.field_15245, 0.55F, 1.15F);
            }
         } else {
            boolean var10 = executeHonestCraftInBag(var0, var5.desiredItem);
            if (var10) {
               var2.craftedCount++;
               var0.method_6104(class_1268.field_5808);
               class_243 var11 = var5.tablePos != null ? class_243.method_24953(var5.tablePos).method_1031(0.0, 0.65, 0.0) : var0.method_33571();
               var1.method_8396(null, var0.method_24515(), class_3417.field_17484, class_3419.field_15248, 0.65F, 1.05F);
               var1.method_14199(class_2398.field_11211, var11.field_1352, var11.field_1351, var11.field_1350, 5, 0.25, 0.2, 0.25, 0.02);
               if (!var2.announcedCraft) {
                  var2.announcedCraft = true;
                  class_3222 var8 = findNearestPlayer(var1, var0, 20.0);
                  class_243 var9 = var8 != null ? var8.method_33571() : var11;
                  AddonSpeech.speakExact(var0, "Блоков не хватило, но я сейчас скрафчу из твоих материалов и дострою!", "спокойно", 9, null, var9);
               }
            } else {
               var2.failedCrafts.add(var5.desiredItem);
            }

            var2.activeCraft = null;
            var2.phase = CreeperRepairHelper.RepairPhase.PLACE_BLOCKS;
            var2.nextActionTick = var3 + 5L;
         }
      }
   }

   private static void startFinalCollectOrStore(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      class_238 var5 = new class_238(var2.craterCenter).method_1009(11.0, 5.0, 11.0);
      List var6 = var1.method_8390(class_1542.class, var5, var0x -> var0x.method_5805() && !var0x.method_6983().method_7960());
      if (!var6.isEmpty() && countFreeBagSlots(var0) > 1) {
         var2.phase = CreeperRepairHelper.RepairPhase.FINAL_COLLECT;
         var2.collectUntilTick = var3 + 90L;
      } else {
         beginLootStoragePhase(var0, var1, var2, var3);
      }
   }

   private static void beginLootStoragePhase(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      boolean var5 = hasDepositableRescuedLoot(var0, var2);
      boolean var6 = !var2.destroyedChests.isEmpty();
      if (!var5 && !var6) {
         finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
      } else {
         class_2338 var7 = findNearbyChestWithSpace(var1, var2.craterCenter, 14);
         boolean var8 = var7 == null || var6 && hasRealChestOrWoodForChest(var0);
         if (var8) {
            class_2338 var9 = findChestPlacementSpot(var1, var2);
            if (var9 != null) {
               boolean var10 = countItemInBag(var0, class_1802.field_8106) > 0;
               boolean var11 = false;
               if (!var10 && canFitResultInBag(var0, class_1802.field_8106)) {
                  var11 = tryHonestlyCraftChestInBag(var0);
                  var10 = var11 && countItemInBag(var0, class_1802.field_8106) > 0;
               }

               if (var10) {
                  var2.targetChestPlacePos = var9;
                  var2.craftedNewChest = var11;
                  var2.chestPlaceAimTicks = 0;
                  var2.chestPlaceStuckTicks = 0;
                  var2.phase = CreeperRepairHelper.RepairPhase.PLACE_CHEST;
                  var2.nextActionTick = var3 + 4L;
                  if (var11) {
                     var1.method_8396(null, var0.method_24515(), class_3417.field_17484, class_3419.field_15248, 0.7F, 1.0F);
                     class_3222 var12 = findNearestPlayer(var1, var0, 24.0);
                     class_243 var13 = var12 != null ? var12.method_33571() : class_243.method_24953(var9);
                     AddonSpeech.speakExact(
                        var0, "Сундука рядом нет, скрафтил новый из досок! Сейчас поставлю и сложу туда всё, что выпало!", "радость", 9, null, var13
                     );
                  }

                  return;
               }
            }
         }

         if (var7 != null && var5) {
            var2.depositChestPos = var7;
            var2.depositStuckTicks = 0;
            var2.phase = CreeperRepairHelper.RepairPhase.DEPOSIT_LOOT;
            var2.nextActionTick = var3 + 4L;
         } else {
            if (var5) {
               finishRepair(
                  var0,
                  var1,
                  var2,
                  var2.targets.isEmpty(),
                  "Собрал всё, что выпало после взрыва, но дерева на сундук не хватило! Забери вещи у меня из рюкзака (Shift+ПКМ)!"
               );
            } else {
               finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
            }
         }
      }
   }

   private static void tickPlaceChest(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         class_2338 var5 = var2.targetChestPlacePos;
         if (var5 == null) {
            beginDepositOrFinish(var0, var1, var2, var3, null);
         } else {
            class_243 var6 = class_243.method_24953(var5);
            double var7 = var0.method_19538().method_1025(var6);
            if (var7 > 13.0) {
               aimAtPoint(var0, var6);
               if (var3 % 6L == 0L) {
                  var0.method_5942().method_6337(var6.field_1352, var5.method_10264(), var6.field_1350, 1.22);
               }

               var2.chestPlaceStuckTicks++;
               if (var2.chestPlaceStuckTicks > 85) {
                  restoreSwappedHand(var0, var2);
                  beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
               }
            } else {
               class_238 var9 = new class_238(var5);
               if (var0.method_5829().method_994(var9)) {
                  class_243 var17 = var0.method_19538().method_1020(var6);
                  double var18 = Math.hypot(var17.field_1352, var17.field_1350);
                  double var20 = var18 < 0.05 ? 1.0 : var17.field_1352 / var18;
                  double var15 = var18 < 0.05 ? 0.0 : var17.field_1350 / var18;
                  var0.method_18800(var20 * 0.3, 0.34, var15 * 0.3);
                  var2.chestPlaceStuckTicks += 5;
                  if (var2.chestPlaceStuckTicks > 85) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  }

                  var2.nextActionTick = var3 + 5L;
               } else if (!var1.method_8390(class_3222.class, var9, var0x -> var0x.method_5805() && !var0x.method_7325()).isEmpty()) {
                  var2.chestPlaceStuckTicks += 5;
                  if (var2.chestPlaceStuckTicks > 85) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  }

                  var2.nextActionTick = var3 + 6L;
               } else {
                  int var10 = findExactBlockSlot(var0, class_1802.field_8106);
                  if (var10 == -99) {
                     restoreSwappedHand(var0, var2);
                     beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                  } else {
                     equipRealBlockInMainHand(var0, var2, var10);
                     var0.method_5942().method_6340();
                     aimAtPoint(var0, var6);
                     if (var2.chestPlaceAimTicks < 5) {
                        var2.chestPlaceAimTicks++;
                     } else {
                        class_2680 var11 = var1.method_8320(var5);
                        if (!var11.method_26215() && !var11.method_45474()) {
                           class_2338 var19 = findChestPlacementSpot(var1, var2);
                           if (var19 == null) {
                              restoreSwappedHand(var0, var2);
                              beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                           } else {
                              var2.targetChestPlacePos = var19;
                              var2.chestPlaceAimTicks = 0;
                           }
                        } else if (!consumeOneItemFromHandOrBag(var0, var2, class_1802.field_8106)) {
                           restoreSwappedHand(var0, var2);
                           beginDepositOrFinish(var0, var1, var2, var3, findNearbyChestWithSpace(var1, var2.craterCenter, 14));
                        } else {
                           class_2350 var12 = var0.method_5735().method_10153();
                           class_2680 var13 = class_2246.field_10034.method_9564();
                           if (var13.method_28498(class_2281.field_10768)) {
                              var13 = (class_2680)var13.method_11657(class_2281.field_10768, var12);
                           }

                           var0.method_6104(class_1268.field_5808);
                           var1.method_8652(var5, var13, 3);
                           var1.method_8396(null, var5, class_3417.field_14718, class_3419.field_15245, 0.85F, 0.92F);
                           var1.method_14199(
                              new class_2388(class_2398.field_11217, var13), var6.field_1352, var6.field_1351, var6.field_1350, 8, 0.28, 0.28, 0.28, 0.05
                           );
                           var2.placedNewChest = true;
                           restoreSwappedHand(var0, var2);
                           beginDepositOrFinish(var0, var1, var2, var3, var5);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void beginDepositOrFinish(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3, class_2338 var5) {
      if (var5 != null && hasDepositableRescuedLoot(var0, var2)) {
         var2.depositChestPos = var5;
         var2.depositStuckTicks = 0;
         var2.phase = CreeperRepairHelper.RepairPhase.DEPOSIT_LOOT;
         var2.nextActionTick = var3 + 5L;
      } else {
         finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
      }
   }

   private static void tickDepositLoot(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, long var3) {
      if (var3 >= var2.nextActionTick) {
         class_2338 var5 = var2.depositChestPos;
         if (var5 == null) {
            finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
         } else {
            class_243 var6 = class_243.method_24953(var5);
            double var7 = var0.method_19538().method_1025(var6);
            aimAtPoint(var0, var6);
            double var9 = Math.abs(var0.method_23318() - var5.method_10264());
            if (!(var7 > 13.0) && !(var9 > 1.85)) {
               var0.method_5942().method_6340();
               class_1263 var13 = ChestSortLogic.resolveContainer(var1, var5);
               if (var13 != null) {
                  int var12 = depositRescuedLootIntoChest(var0, var2, var13);
                  if (var12 > 0) {
                     var2.depositedStacks += var12;
                     var13.method_5431();
                     var0.method_6104(class_1268.field_5808);
                     var1.method_8396(null, var5, class_3417.field_14823, class_3419.field_15245, 0.65F, 1.02F);
                     var1.method_14199(class_2398.field_11211, var6.field_1352, var6.field_1351 + 0.65, var6.field_1350, 6, 0.28, 0.2, 0.28, 0.02);
                  }
               }

               String var14 = null;
               if (var2.depositedStacks > 0) {
                  if (var2.craftedNewChest) {
                     var14 = "Починил всё, что мог, скрафтил сундук из досок и аккуратно сложил туда все спасённые вещи!";
                  } else if (var2.placedNewChest) {
                     var14 = "Поставил сундук обратно и сложил туда все уцелевшие ресурсы! Прости ещё раз за крипера!";
                  } else {
                     var14 = "Всё починил и сложил выпавшие вещи в ближайший сундук! Обещаю быть осторожнее с криперами!";
                  }
               }

               finishRepair(var0, var1, var2, var2.targets.isEmpty(), var14);
            } else {
               if (var3 % 6L == 0L) {
                  class_243 var11 = CoreBugFixHooks.findAdjacentStandablePos(var0, var5);
                  var0.method_5942().method_6337(var11.field_1352, var11.field_1351, var11.field_1350, 1.2);
               }

               var2.depositStuckTicks++;
               if (var2.depositStuckTicks > 85) {
                  finishRepair(var0, var1, var2, var2.targets.isEmpty(), null);
               }
            }
         }
      }
   }

   private static void finishRepair(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2, boolean var3, String var4) {
      restoreSwappedHand(var0, var2);
      ACTIVE_REPAIRS.remove(var0.method_5667());
      class_3222 var5 = findNearestPlayer(var1, var0, 26.0);
      class_243 var6 = var5 != null ? var5.method_33571() : class_243.method_24953(var2.craterCenter);
      if (var4 != null && !var4.isEmpty()) {
         var0.eyes().лицоРеплики(9, 4.0F);
         AddonSpeech.speakExact(var0, var4, "радость", 9, null, var6);
      } else if (var3) {
         var0.eyes().лицоРеплики(9, 4.0F);
         AddonSpeech.speakExact(var0, DONE_FULL_LINES[RNG.nextInt(DONE_FULL_LINES.length)], "радость", 9, null, var6);
      } else if (var2.placedCount > 0 || var2.depositedStacks > 0 || var2.rescuedTotalPicked > 0) {
         var0.eyes().лицоРеплики(5, 3.5F);
         AddonSpeech.speakExact(var0, DONE_PARTIAL_LINES[RNG.nextInt(DONE_PARTIAL_LINES.length)], "грусть", 5, null, var6);
      }

      if (var2.placedCount > 0 || var2.depositedStacks > 0) {
         MinecraftServer var7 = var1.method_8503();
         if (var7 != null) {
            AddonSkillsData var8 = AddonSkillsData.get(var7);
            var8.discoverBranch(var7, AddonBranch.FRIEND);
            var8.addXp(var7, AddonBranch.FRIEND, Math.min(6, 2 + (var2.placedCount + var2.depositedStacks) / 2));
         }
      }
   }

   private static boolean canHonestlyCraftInBag(BoryaEntity var0, class_1792 var1) {
      if (var0 != null && var1 != null && var1 != class_1802.field_8162) {
         class_2960 var2 = class_7923.field_41178.method_10221(var1);
         if (var2 != null && "minecraft".equals(var2.method_12836())) {
            String var3 = var2.method_12832();
            if (var3.endsWith("_planks")) {
               return findMatchingLogInBag(var0, var3.substring(0, var3.length() - "_planks".length())) != null;
            }

            if (var1 == class_1802.field_8465) {
               return countTotalPlanksOrConvertibleLogs(var0) >= 4;
            }

            if (var1 == class_1802.field_8106) {
               return countTotalPlanksOrConvertibleLogs(var0) >= 8;
            }

            if (var1 == class_1802.field_20395) {
               return countItemInBag(var0, class_1802.field_20391) >= 4;
            }

            if (var1 == class_1802.field_8141) {
               return countItemInBag(var0, class_1802.field_8280) >= 6;
            }

            if (var1 == class_1802.field_8392) {
               return countItemInBag(var0, class_1802.field_20412) >= 6;
            }

            if (var1 == class_1802.field_8337) {
               return countItemInBag(var0, class_1802.field_20395) >= 6 || countItemInBag(var0, class_1802.field_20391) >= 8;
            }

            if (var3.endsWith("_stairs")) {
               class_1792 var9 = resolveBaseMaterialForShape(var3.substring(0, var3.length() - "_stairs".length()));
               return var9 != null && countMaterialWithLogConversion(var0, var9) >= 6;
            }

            if (var3.endsWith("_slab")) {
               class_1792 var8 = resolveBaseMaterialForShape(var3.substring(0, var3.length() - "_slab".length()));
               return var8 != null && countMaterialWithLogConversion(var0, var8) >= 3;
            }

            if (var3.endsWith("_fence")) {
               class_1792 var7 = (class_1792)class_7923.field_41178
                  .method_10223(class_2960.method_60656(var3.substring(0, var3.length() - "_fence".length()) + "_planks"));
               if (var7 == class_1802.field_8162) {
                  return false;
               }

               int var5 = countItemInBag(var0, class_1802.field_8600);
               int var6 = var5 >= 2 ? 0 : 2;
               return countMaterialWithLogConversion(var0, var7) >= 4 && (var6 == 0 || countTotalPlanksOrConvertibleLogs(var0) >= 4 + var6);
            } else {
               if (!var3.endsWith("_trapdoor")) {
                  return false;
               }

               class_1792 var4 = (class_1792)class_7923.field_41178
                  .method_10223(class_2960.method_60656(var3.substring(0, var3.length() - "_trapdoor".length()) + "_planks"));
               return var4 != class_1802.field_8162 && countMaterialWithLogConversion(var0, var4) >= 6;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean executeHonestCraftInBag(BoryaEntity var0, class_1792 var1) {
      if (!canHonestlyCraftInBag(var0, var1)) {
         return false;
      }

      String var2 = class_7923.field_41178.method_10221(var1).method_12832();
      if (var2.endsWith("_planks")) {
         String var7 = var2.substring(0, var2.length() - "_planks".length());
         return craftPlanksFromRealLog(var0, var7, var1);
      }

      if (var1 == class_1802.field_8465) {
         if (!ensureAnyPlanksInBag(var0, 4)) {
            return false;
         }

         if (!consumeAnyPlanksFromBag(var0, 4)) {
            return false;
         }

         insertOrDrop(var0, new class_1799(class_1802.field_8465, 1));
         return true;
      } else {
         if (var1 == class_1802.field_8106) {
            return tryHonestlyCraftChestInBag(var0);
         }

         if (var1 == class_1802.field_20395) {
            if (!consumeExactFromBag(var0, class_1802.field_20391, 4)) {
               return false;
            }

            insertOrDrop(var0, new class_1799(class_1802.field_20395, 4));
            return true;
         } else if (var1 == class_1802.field_8141) {
            if (!consumeExactFromBag(var0, class_1802.field_8280, 6)) {
               return false;
            }

            insertOrDrop(var0, new class_1799(class_1802.field_8141, 16));
            return true;
         } else if (var1 == class_1802.field_8392) {
            if (!consumeExactFromBag(var0, class_1802.field_20412, 6)) {
               return false;
            }

            insertOrDrop(var0, new class_1799(class_1802.field_8392, 6));
            return true;
         } else if (var1 != class_1802.field_8337) {
            if (var2.endsWith("_stairs")) {
               class_1792 var6 = resolveBaseMaterialForShape(var2.substring(0, var2.length() - "_stairs".length()));
               if (var6 == null || !ensureMaterialInBag(var0, var6, 6)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var6, 6)) {
                  return false;
               }

               insertOrDrop(var0, new class_1799(var1, 4));
               return true;
            } else if (var2.endsWith("_slab")) {
               class_1792 var5 = resolveBaseMaterialForShape(var2.substring(0, var2.length() - "_slab".length()));
               if (var5 == null || !ensureMaterialInBag(var0, var5, 3)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var5, 3)) {
                  return false;
               }

               insertOrDrop(var0, new class_1799(var1, 6));
               return true;
            } else if (var2.endsWith("_fence")) {
               class_1792 var4 = (class_1792)class_7923.field_41178
                  .method_10223(class_2960.method_60656(var2.substring(0, var2.length() - "_fence".length()) + "_planks"));
               if (var4 != class_1802.field_8162 && ensureMaterialInBag(var0, var4, 4)) {
                  if (countItemInBag(var0, class_1802.field_8600) < 2) {
                     if (!ensureAnyPlanksInBag(var0, 6)) {
                        return false;
                     }

                     if (!consumeAnyPlanksReserving(var0, 2, var4, 4)) {
                        return false;
                     }

                     insertOrDrop(var0, new class_1799(class_1802.field_8600, 4));
                  }

                  if (countItemInBag(var0, var4) >= 4 && countItemInBag(var0, class_1802.field_8600) >= 2) {
                     consumeExactFromBag(var0, var4, 4);
                     consumeExactFromBag(var0, class_1802.field_8600, 2);
                     insertOrDrop(var0, new class_1799(var1, 3));
                     return true;
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else if (var2.endsWith("_trapdoor")) {
               class_1792 var3 = (class_1792)class_7923.field_41178
                  .method_10223(class_2960.method_60656(var2.substring(0, var2.length() - "_trapdoor".length()) + "_planks"));
               if (var3 == class_1802.field_8162 || !ensureMaterialInBag(var0, var3, 6)) {
                  return false;
               }

               if (!consumeExactFromBag(var0, var3, 6)) {
                  return false;
               }

               insertOrDrop(var0, new class_1799(var1, 2));
               return true;
            } else {
               return false;
            }
         } else {
            while (
               countItemInBag(var0, class_1802.field_20395) < 6
                  && countItemInBag(var0, class_1802.field_20391) >= 4
                  && consumeExactFromBag(var0, class_1802.field_20391, 4)
            ) {
               insertOrDrop(var0, new class_1799(class_1802.field_20395, 4));
            }

            if (!consumeExactFromBag(var0, class_1802.field_20395, 6)) {
               return false;
            }

            insertOrDrop(var0, new class_1799(class_1802.field_8337, 6));
            return true;
         }
      }
   }

   private static boolean hasRealChestOrWoodForChest(BoryaEntity var0) {
      return countItemInBag(var0, class_1802.field_8106) > 0 || countTotalPlanksOrConvertibleLogs(var0) >= 8;
   }

   private static boolean tryHonestlyCraftChestInBag(BoryaEntity var0) {
      if (countTotalPlanksOrConvertibleLogs(var0) < 8) {
         return false;
      }

      if (!ensureAnyPlanksInBag(var0, 8)) {
         return false;
      }

      if (!consumeAnyPlanksFromBag(var0, 8)) {
         return false;
      }

      insertOrDrop(var0, new class_1799(class_1802.field_8106, 1));
      return true;
   }

   private static class_1792 resolveBaseMaterialForShape(String var0) {
      if ("stone_brick".equals(var0)) {
         return class_1802.field_20395;
      }

      if ("brick".equals(var0)) {
         return class_1802.field_20390;
      }

      if ("deepslate_brick".equals(var0)) {
         return class_1802.field_28859;
      }

      if ("deepslate_tile".equals(var0)) {
         return class_1802.field_28860;
      }

      class_1792 var1 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var0));
      if (var1 != class_1802.field_8162 && var1 instanceof class_1747) {
         return var1;
      }

      class_1792 var2 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var0 + "_planks"));
      return var2 != class_1802.field_8162 && var2 instanceof class_1747 ? var2 : null;
   }

   private static class_1792 findMatchingLogInBag(BoryaEntity var0, String var1) {
      String[] var2 = new String[]{
         var1 + "_log",
         "stripped_" + var1 + "_log",
         var1 + "_wood",
         "stripped_" + var1 + "_wood",
         var1 + "_stem",
         "stripped_" + var1 + "_stem",
         var1 + "_hyphae",
         "bamboo".equals(var1) ? "bamboo_block" : ""
      };

      for (String var6 : var2) {
         if (!var6.isEmpty()) {
            class_1792 var7 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var6));
            if (var7 != class_1802.field_8162 && countItemInBag(var0, var7) >= 1) {
               return var7;
            }
         }
      }

      return null;
   }

   private static boolean craftPlanksFromRealLog(BoryaEntity var0, String var1, class_1792 var2) {
      class_1792 var3 = findMatchingLogInBag(var0, var1);
      if (var3 == null) {
         return false;
      }

      if (!consumeExactFromBag(var0, var3, 1)) {
         return false;
      }

      int var4 = "bamboo".equals(var1) ? 2 : 4;
      insertOrDrop(var0, new class_1799(var2, var4));
      return true;
   }

   private static int countMaterialWithLogConversion(BoryaEntity var0, class_1792 var1) {
      int var2 = countItemInBag(var0, var1);
      String var3 = class_7923.field_41178.method_10221(var1).method_12832();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());
         int var5 = "bamboo".equals(var4) ? 2 : 4;
         var2 += countAllMatchingLogsInBag(var0, var4) * var5;
      } else if (var1 == class_1802.field_20395) {
         var2 += countItemInBag(var0, class_1802.field_20391) / 4 * 4;
      }

      return var2;
   }

   private static boolean ensureMaterialInBag(BoryaEntity var0, class_1792 var1, int var2) {
      String var3 = class_7923.field_41178.method_10221(var1).method_12832();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());

         while (countItemInBag(var0, var1) < var2 && craftPlanksFromRealLog(var0, var4, var1)) {
         }
      } else if (var1 == class_1802.field_20395) {
         while (
            countItemInBag(var0, class_1802.field_20395) < var2
               && countItemInBag(var0, class_1802.field_20391) >= 4
               && consumeExactFromBag(var0, class_1802.field_20391, 4)
         ) {
            insertOrDrop(var0, new class_1799(class_1802.field_20395, 4));
         }
      }

      return countItemInBag(var0, var1) >= var2;
   }

   private static int countAllMatchingLogsInBag(BoryaEntity var0, String var1) {
      int var2 = 0;
      String[] var3 = new String[]{
         var1 + "_log",
         "stripped_" + var1 + "_log",
         var1 + "_wood",
         "stripped_" + var1 + "_wood",
         var1 + "_stem",
         "stripped_" + var1 + "_stem",
         "bamboo".equals(var1) ? "bamboo_block" : ""
      };

      for (String var7 : var3) {
         if (!var7.isEmpty()) {
            class_1792 var8 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var7));
            if (var8 != class_1802.field_8162) {
               var2 += countItemInBag(var0, var8);
            }
         }
      }

      return var2;
   }

   private static int countTotalPlanksOrConvertibleLogs(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < var1.method_5439(); var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (!var4.method_7960()) {
            String var5 = class_7923.field_41178.method_10221(var4.method_7909()).method_12832();
            if (var5.endsWith("_planks")) {
               var2 += var4.method_7947();
            } else if (isConvertibleLogPath(var5)) {
               var2 += var4.method_7947() * ("bamboo_block".equals(var5) ? 2 : 4);
            }
         }
      }

      return var2;
   }

   private static boolean ensureAnyPlanksInBag(BoryaEntity var0, int var1) {
      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      int var3 = countAnyPlanksInBag(var0);

      label57:
      while (var3 < var1) {
         boolean var4 = false;

         for (int var5 = 0; var5 < var2.method_5439(); var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (!var6.method_7960()) {
               String var7 = class_7923.field_41178.method_10221(var6.method_7909()).method_12832();
               if (isConvertibleLogPath(var7)) {
                  class_1792 var8 = planksForLogPath(var7);
                  if (var8 != class_1802.field_8162 && canFitResultInBag(var0, var8)) {
                     var6.method_7934(1);
                     if (var6.method_7960()) {
                        var2.method_5447(var5, class_1799.field_8037);
                     }

                     var2.method_5431();
                     int var9 = "bamboo_block".equals(var7) ? 2 : 4;
                     insertOrDrop(var0, new class_1799(var8, var9));
                     int var10 = countAnyPlanksInBag(var0);
                     if (var10 <= var3) {
                        return false;
                     }

                     var3 = var10;
                     var4 = true;
                     if (!var4) {
                        return var3 >= var1;
                     }
                     continue label57;
                  }
               }
            }
         }
         break;
      }

      return var3 >= var1;
   }

   private static boolean consumeAnyPlanksReserving(BoryaEntity var0, int var1, class_1792 var2, int var3) {
      class_1263 var4 = var0.bag();
      if (var4 == null) {
         return false;
      }

      int var5 = var1;

      for (int var6 = 0; var6 < var4.method_5439() && var5 > 0; var6++) {
         class_1799 var7 = var4.method_5438(var6);
         if (!var7.method_7960() && var7.method_7909() != var2 && class_7923.field_41178.method_10221(var7.method_7909()).method_12832().endsWith("_planks")) {
            int var8 = Math.min(var5, var7.method_7947());
            var7.method_7934(var8);
            if (var7.method_7960()) {
               var4.method_5447(var6, class_1799.field_8037);
            }

            var5 -= var8;
         }
      }

      int var9 = Math.max(0, countItemInBag(var0, var2) - var3);
      if (var5 > 0 && var9 > 0) {
         int var10 = Math.min(var5, var9);
         if (consumeExactFromBag(var0, var2, var10)) {
            var5 -= var10;
         }
      }

      var4.method_5431();
      return var5 == 0;
   }

   private static boolean canFitResultInBag(BoryaEntity var0, class_1792 var1) {
      class_1263 var2 = var0.bag();
      if (var2 != null && var1 != null && var1 != class_1802.field_8162) {
         int var3 = AddonBoryaState.mainBagLimit(var2);
         class_1799 var4 = new class_1799(var1);

         for (int var5 = 0; var5 < var3; var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (var6.method_7960() && var2.method_5437(var5, var4)) {
               return true;
            }

            if (var6.method_7909() == var1 && var6.method_7947() < Math.min(var6.method_7914(), var2.method_5444())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static int countAnyPlanksInBag(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = 0;

      for (int var3 = 0; var3 < var1.method_5439(); var3++) {
         class_1799 var4 = var1.method_5438(var3);
         if (!var4.method_7960() && class_7923.field_41178.method_10221(var4.method_7909()).method_12832().endsWith("_planks")) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static boolean consumeAnyPlanksFromBag(BoryaEntity var0, int var1) {
      if (countAnyPlanksInBag(var0) < var1) {
         return false;
      }

      class_1263 var2 = var0.bag();
      int var3 = var1;

      for (int var4 = 0; var4 < var2.method_5439() && var3 > 0; var4++) {
         class_1799 var5 = var2.method_5438(var4);
         if (!var5.method_7960() && class_7923.field_41178.method_10221(var5.method_7909()).method_12832().endsWith("_planks")) {
            int var6 = Math.min(var3, var5.method_7947());
            var5.method_7934(var6);
            if (var5.method_7960()) {
               var2.method_5447(var4, class_1799.field_8037);
            }

            var3 -= var6;
         }
      }

      return var3 == 0;
   }

   private static boolean isConvertibleLogPath(String var0) {
      return var0.endsWith("_log") || var0.endsWith("_wood") || var0.endsWith("_stem") || "bamboo_block".equals(var0);
   }

   private static class_1792 planksForLogPath(String var0) {
      if ("bamboo_block".equals(var0)) {
         return class_1802.field_40213;
      }

      String var1 = var0;
      if (var1.startsWith("stripped_")) {
         var1 = var1.substring("stripped_".length());
      }

      for (String var5 : new String[]{"_log", "_wood", "_stem"}) {
         if (var1.endsWith(var5)) {
            var1 = var1.substring(0, var1.length() - var5.length());
            break;
         }
      }

      return (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var1 + "_planks"));
   }

   private static CreeperRepairHelper.SupplyFetch findSupplyInNearbyChests(BoryaEntity var0, class_3218 var1, CreeperRepairHelper.RepairJob var2) {
      List var3 = ChestSortLogic.findStorageChests(var1, var2.craterCenter, 12);
      if (var3.isEmpty()) {
         return null;
      }

      LinkedHashMap var4 = new LinkedHashMap();

      for (CreeperRepairHelper.RepairTarget var6 : var2.targets) {
         class_1792 var7 = var6.desiredState.method_26204().method_8389();
         if (var7 instanceof class_1747) {
            var4.merge(var7, 1, Integer::sum);
         }
      }

      for (class_2338 var14 : var3) {
         if (!var2.failedChests.contains(var14)) {
            class_1263 var16 = ChestSortLogic.resolveContainer(var1, var14);
            if (var16 != null) {
               for (Entry var9 : var4.entrySet()) {
                  int var10 = countItemInContainer(var16, (class_1792)var9.getKey());
                  if (var10 > 0) {
                     return new CreeperRepairHelper.SupplyFetch(var14, (class_1792)var9.getKey(), Math.min(var10, Math.min(16, (Integer)var9.getValue())));
                  }
               }
            }
         }
      }

      for (class_2338 var15 : var3) {
         if (!var2.failedChests.contains(var15)) {
            class_1263 var17 = ChestSortLogic.resolveContainer(var1, var15);
            if (var17 != null) {
               for (class_1792 var19 : var4.keySet()) {
                  if (!var2.failedCrafts.contains(var19)) {
                     class_1792 var20 = findIngredientForInContainer(var0, var17, var19);
                     if (var20 != null) {
                        int var11 = countItemInContainer(var17, var20);
                        return new CreeperRepairHelper.SupplyFetch(var15, var20, Math.min(var11, 8));
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static class_1792 findIngredientForInContainer(BoryaEntity var0, class_1263 var1, class_1792 var2) {
      String var3 = class_7923.field_41178.method_10221(var2).method_12832();
      if (var3.endsWith("_planks")) {
         String var4 = var3.substring(0, var3.length() - "_planks".length());
         class_1792 var5 = (class_1792)class_7923.field_41178.method_10223(class_2960.method_60656(var4 + "_log"));
         if (var5 != class_1802.field_8162 && countItemInContainer(var1, var5) > 0) {
            return var5;
         }
      } else if (!var3.endsWith("_stairs") && !var3.endsWith("_slab") && !var3.endsWith("_fence") && !var3.endsWith("_trapdoor")) {
         if (var2 == class_1802.field_20395
            && countItemInContainer(var1, class_1802.field_20391) > 0
            && countItemInBag(var0, class_1802.field_20391) + countItemInContainer(var1, class_1802.field_20391) >= 4) {
            return class_1802.field_20391;
         }

         if (var2 == class_1802.field_8141
            && countItemInContainer(var1, class_1802.field_8280) > 0
            && countItemInBag(var0, class_1802.field_8280) + countItemInContainer(var1, class_1802.field_8280) >= 6) {
            return class_1802.field_8280;
         }
      } else {
         int var7 = var3.lastIndexOf(95);
         class_1792 var8 = resolveBaseMaterialForShape(var3.substring(0, var7));
         int var6 = var3.endsWith("_slab") ? 3 : (var3.endsWith("_fence") ? 4 : 6);
         if (var8 != null && countItemInContainer(var1, var8) > 0 && countItemInBag(var0, var8) + countItemInContainer(var1, var8) >= var6) {
            return var8;
         }
      }

      return null;
   }

   private static class_2338 findNearestCraftingTable(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -3; var6 <= 4; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -var2; var8 <= var2; var8++) {
               class_2338 var9 = var1.method_10069(var7, var6, var8);
               if (var0.method_8477(var9) && var0.method_8320(var9).method_27852(class_2246.field_9980)) {
                  double var10 = var9.method_10262(var1);
                  if (var10 < var4) {
                     var4 = var10;
                     var3 = var9.method_10062();
                  }
               }
            }
         }
      }

      return var3;
   }

   private static class_2338 findNearbyChestWithSpace(class_3218 var0, class_2338 var1, int var2) {
      List var3 = ChestSortLogic.findStorageChests(var0, var1, var2);
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (class_2338 var8 : var3) {
         class_1263 var9 = ChestSortLogic.resolveContainer(var0, var8);
         if (var9 != null && hasAnyFreeSlot(var9)) {
            double var10 = var8.method_10262(var1);
            if (var10 < var5) {
               var5 = var10;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static class_2338 findChestPlacementSpot(class_3218 var0, CreeperRepairHelper.RepairJob var1) {
      for (class_2338 var3 : var1.destroyedChests) {
         if (isValidChestSpot(var0, var3)) {
            return var3;
         }
      }

      class_2338 var8 = var1.craterCenter;

      for (int var9 = 1; var9 <= 4; var9++) {
         for (int var4 = -1; var4 <= 2; var4++) {
            for (int var5 = -var9; var5 <= var9; var5++) {
               for (int var6 = -var9; var6 <= var9; var6++) {
                  if (Math.max(Math.abs(var5), Math.abs(var6)) == var9) {
                     class_2338 var7 = var8.method_10069(var5, var4, var6);
                     if (isValidChestSpot(var0, var7)) {
                        return var7.method_10062();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static boolean isValidChestSpot(class_3218 var0, class_2338 var1) {
      class_2680 var2 = var0.method_8320(var1);
      if (!var2.method_26215() && !var2.method_45474()) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1.method_10084());
      if (var3.method_26212(var0, var1.method_10084())) {
         return false;
      }

      class_2680 var4 = var0.method_8320(var1.method_10074());
      return var4.method_26206(var0, var1.method_10074(), class_2350.field_11036);
   }

   private static boolean hasDepositableRescuedLoot(BoryaEntity var0, CreeperRepairHelper.RepairJob var1) {
      if (var1.rescuedCounts.isEmpty()) {
         return false;
      }

      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (Entry var4 : var1.rescuedCounts.entrySet()) {
         if ((Integer)var4.getValue() > 0 && !isBoryaPersonalGear((class_1792)var4.getKey()) && countItemInBag(var0, (class_1792)var4.getKey()) > 0) {
            return true;
         }
      }

      return false;
   }

   private static int depositRescuedLootIntoChest(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, class_1263 var2) {
      class_1263 var3 = var0.bag();
      if (var3 != null && var2 != null) {
         int var4 = 0;
         HashMap var5 = new HashMap<>(var1.rescuedCounts);

         for (int var6 = 0; var6 < var3.method_5439(); var6++) {
            class_1799 var7 = var3.method_5438(var6);
            if (!var7.method_7960() && !isBoryaPersonalGear(var7.method_7909())) {
               class_1792 var8 = var7.method_7909();
               int var9 = var5.getOrDefault(var8, 0);
               if (var9 > 0) {
                  int var10 = Math.min(var9, var7.method_7947());
                  class_1799 var11 = var7.method_46651(var10);
                  class_1799 var12 = insertIntoContainer(var2, var11);
                  int var13 = var10 - (var12.method_7960() ? 0 : var12.method_7947());
                  if (var13 > 0) {
                     var7.method_7934(var13);
                     if (var7.method_7960()) {
                        var3.method_5447(var6, class_1799.field_8037);
                     }

                     var5.put(var8, var9 - var13);
                     var4++;
                  }
               }
            }
         }

         if (var4 > 0) {
            var3.method_5431();
         }

         return var4;
      } else {
         return 0;
      }
   }

   private static boolean isBoryaPersonalGear(class_1792 var0) {
      return var0 instanceof class_1829
         || var0 instanceof class_1831
         || var0 instanceof class_1753
         || var0 instanceof class_1764
         || var0 instanceof class_1819
         || var0 instanceof class_1738
         || var0 instanceof class_1770
         || var0 instanceof class_1781;
   }

   private static void aimAtPoint(BoryaEntity var0, class_243 var1) {
      PortalAndDimensionHelper.facePointSmoothly(var0, var1);
      var0.method_5988().method_6230(var1.field_1352, var1.field_1351, var1.field_1350, 35.0F, 35.0F);
      var0.eyes().смотреть(var1, true);
   }

   private static void equipRealBlockInMainHand(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, int var2) {
      if (var2 >= 0) {
         class_1263 var3 = var0.bag();
         if (var3 != null && var2 < var3.method_5439()) {
            if (var1.swappedBagSlot == var2) {
               restoreSwappedHand(var0, var1);
            } else {
               if (var1.swappedBagSlot >= 0) {
                  restoreSwappedHand(var0, var1);
               }

               class_1799 var4 = var0.method_6047().method_7972();
               class_1799 var5 = var3.method_5438(var2).method_7972();
               if (!var4.method_7960() && (var2 >= AddonBoryaState.mainBagLimit(var3) || !var3.method_5437(var2, var4))) {
                  int var6 = AddonBoryaState.mainBagLimit(var3);
                  int var7 = -1;

                  for (int var8 = 0; var8 < var6; var8++) {
                     if (var3.method_5438(var8).method_7960() && var3.method_5437(var8, var4)) {
                        var7 = var8;
                        break;
                     }
                  }

                  if (var7 >= 0) {
                     var0.method_6122(class_1268.field_5808, var5);
                     var3.method_5447(var2, class_1799.field_8037);
                     var3.method_5447(var7, var4);
                     var3.method_5431();
                     var1.swappedBagSlot = var7;
                  }
               } else {
                  var0.method_6122(class_1268.field_5808, var5);
                  var3.method_5447(var2, var4);
                  var3.method_5431();
                  var1.swappedBagSlot = var2;
               }
            }
         }
      }
   }

   private static void restoreSwappedHand(BoryaEntity var0, CreeperRepairHelper.RepairJob var1) {
      if (var1 != null && var1.swappedBagSlot >= 0) {
         class_1263 var2 = var0.bag();
         int var3 = var1.swappedBagSlot;
         var1.swappedBagSlot = -1;
         if (var2 != null && var3 < var2.method_5439()) {
            class_1799 var4 = var0.method_6047().method_7972();
            class_1799 var5 = var2.method_5438(var3).method_7972();
            var0.method_6122(class_1268.field_5808, var5);
            var2.method_5447(var3, var4);
            var2.method_5431();
         }
      }
   }

   private static int findExactBlockSlot(BoryaEntity var0, class_1792 var1) {
      if (!(var1 instanceof class_1747)) {
         return -99;
      }

      class_1799 var2 = var0.method_6047();
      if (!var2.method_7960() && var2.method_7909() == var1) {
         return -1;
      }

      class_1263 var3 = var0.bag();
      if (var3 != null) {
         for (int var4 = 0; var4 < var3.method_5439(); var4++) {
            class_1799 var5 = var3.method_5438(var4);
            if (!var5.method_7960() && var5.method_7909() == var1) {
               return var4;
            }
         }
      }

      return -99;
   }

   private static int findFamilySubstituteSlot(BoryaEntity var0, class_2680 var1) {
      String var2 = class_7923.field_41175.method_10221(var1.method_26204()).method_12832();
      class_1799 var3 = var0.method_6047();
      if (!var3.method_7960() && var3.method_7909() instanceof class_1747 var4 && isSameMaterialFamily(var2, var4.method_7711())) {
         return -1;
      }

      class_1263 var9 = var0.bag();
      if (var9 != null) {
         for (int var10 = 0; var10 < var9.method_5439(); var10++) {
            class_1799 var6 = var9.method_5438(var10);
            if (!var6.method_7960() && var6.method_7909() instanceof class_1747 var7 && isSameMaterialFamily(var2, var7.method_7711())) {
               return var10;
            }
         }
      }

      return -99;
   }

   private static class_2680 consumeRealBlockForTarget(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, class_2680 var2) {
      int var3 = findExactBlockSlot(var0, var2.method_26204().method_8389());
      if (var3 == -99) {
         var3 = findFamilySubstituteSlot(var0, var2);
      }

      if (var3 == -99) {
         return null;
      }

      class_1799 var4 = var3 == -1 ? var0.method_6047() : var0.bag().method_5438(var3);
      if (!var4.method_7960() && var4.method_7909() instanceof class_1747 var5) {
         boolean var12 = var5.method_7711() == var2.method_26204();
         class_2680 var7 = var12 ? var2 : var5.method_7711().method_9564();
         class_1747 var8 = var5;
         boolean var9 = var12
            && var2.method_26204() instanceof class_2482
            && var2.method_28498(class_2482.field_11501)
            && var2.method_11654(class_2482.field_11501) == class_2771.field_12682;
         byte var10 = 1;
         if (var9) {
            if (countItemInBag(var0, var8) >= 2) {
               var10 = 2;
            } else {
               var7 = (class_2680)var2.method_11657(class_2482.field_11501, class_2771.field_12681);
            }
         }

         var4.method_7934(1);
         if (var3 == -1 && var4.method_7960()) {
            var0.method_6122(class_1268.field_5808, class_1799.field_8037);
         } else if (var3 >= 0) {
            if (var4.method_7960()) {
               var0.bag().method_5447(var3, class_1799.field_8037);
            }

            var0.bag().method_5431();
         }

         if (var10 == 2 && !consumeOneItemFromHandOrBag(var0, var1, var8)) {
            var7 = (class_2680)var2.method_11657(class_2482.field_11501, class_2771.field_12681);
         }

         int var11 = var1.rescuedCounts.getOrDefault(var8, 0);
         if (var11 > 0) {
            var1.rescuedCounts.put(var8, var11 - 1);
         }

         return var7;
      } else {
         return null;
      }
   }

   private static boolean consumeOneItemFromHandOrBag(BoryaEntity var0, CreeperRepairHelper.RepairJob var1, class_1792 var2) {
      class_1799 var3 = var0.method_6047();
      if (!var3.method_7960() && var3.method_7909() == var2) {
         var3.method_7934(1);
         if (var3.method_7960()) {
            var0.method_6122(class_1268.field_5808, class_1799.field_8037);
         }

         int var5 = var1.rescuedCounts.getOrDefault(var2, 0);
         if (var5 > 0) {
            var1.rescuedCounts.put(var2, var5 - 1);
         }

         return true;
      } else if (consumeExactFromBag(var0, var2, 1)) {
         int var4 = var1.rescuedCounts.getOrDefault(var2, 0);
         if (var4 > 0) {
            var1.rescuedCounts.put(var2, var4 - 1);
         }

         return true;
      } else {
         return false;
      }
   }

   private static int countItemInBag(BoryaEntity var0, class_1792 var1) {
      class_1263 var2 = var0.bag();
      int var3 = 0;
      class_1799 var4 = var0.method_6047();
      if (!var4.method_7960() && var4.method_7909() == var1) {
         var3 += var4.method_7947();
      }

      if (var2 != null) {
         var3 += countItemInContainer(var2, var1);
      }

      return var3;
   }

   private static int countItemInContainer(class_1263 var0, class_1792 var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < var0.method_5439(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         if (!var4.method_7960() && var4.method_7909() == var1) {
            var2 += var4.method_7947();
         }
      }

      return var2;
   }

   private static boolean consumeExactFromBag(BoryaEntity var0, class_1792 var1, int var2) {
      if (countItemInBag(var0, var1) < var2) {
         return false;
      }

      int var3 = var2;
      class_1263 var4 = var0.bag();
      if (var4 != null) {
         boolean var5 = false;

         for (int var6 = 0; var6 < var4.method_5439() && var3 > 0; var6++) {
            class_1799 var7 = var4.method_5438(var6);
            if (!var7.method_7960() && var7.method_7909() == var1) {
               int var8 = Math.min(var3, var7.method_7947());
               var7.method_7934(var8);
               if (var7.method_7960()) {
                  var4.method_5447(var6, class_1799.field_8037);
               }

               var3 -= var8;
               var5 = true;
            }
         }

         if (var5) {
            var4.method_5431();
         }
      }

      if (var3 > 0) {
         class_1799 var9 = var0.method_6047();
         if (!var9.method_7960() && var9.method_7909() == var1) {
            int var10 = Math.min(var3, var9.method_7947());
            var9.method_7934(var10);
            if (var9.method_7960()) {
               var0.method_6122(class_1268.field_5808, class_1799.field_8037);
            }

            var3 -= var10;
         }
      }

      return var3 == 0;
   }

   private static int countFreeBagSlots(BoryaEntity var0) {
      class_1263 var1 = var0.bag();
      if (var1 == null) {
         return 0;
      }

      int var2 = AddonBoryaState.mainBagLimit(var1);
      int var3 = 0;

      for (int var4 = 0; var4 < var2; var4++) {
         if (var1.method_5438(var4).method_7960()) {
            var3++;
         }
      }

      return var3;
   }

   private static boolean hasAnyFreeSlot(class_1263 var0) {
      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         if (var0.method_5438(var1).method_7960()) {
            return true;
         }
      }

      return false;
   }

   private static class_1799 insertIntoBag(BoryaEntity var0, class_1799 var1) {
      return insertIntoContainer(var0.bag(), var1);
   }

   private static void insertOrDrop(BoryaEntity var0, class_1799 var1) {
      class_1799 var2 = insertIntoBag(var0, var1);
      if (!var2.method_7960() && var0.method_37908() instanceof class_3218 var3) {
         class_1542 var5 = new class_1542(var3, var0.method_23317(), var0.method_23318() + 0.4, var0.method_23321(), var2);
         var3.method_8649(var5);
      }
   }

   private static class_1799 insertIntoContainer(class_1263 var0, class_1799 var1) {
      if (var0 != null && !var1.method_7960()) {
         boolean var2 = false;
         int var3 = var0.method_5444();
         int var4 = AddonBoryaState.mainBagLimit(var0);

         for (int var5 = 0; var5 < var4 && !var1.method_7960(); var5++) {
            class_1799 var6 = var0.method_5438(var5);
            int var7 = Math.min(var6.method_7914(), var3);
            if (!var6.method_7960() && class_1799.method_31577(var6, var1) && var6.method_7947() < var7) {
               int var8 = Math.min(var1.method_7947(), var7 - var6.method_7947());
               var6.method_7933(var8);
               var1.method_7934(var8);
               var2 = true;
            }
         }

         for (int var9 = 0; var9 < var4 && !var1.method_7960(); var9++) {
            if (var0.method_5438(var9).method_7960() && var0.method_5437(var9, var1)) {
               int var10 = Math.min(var1.method_7947(), Math.min(var1.method_7914(), var3));
               var0.method_5447(var9, var1.method_46651(var10));
               var1.method_7934(var10);
               var2 = true;
            }
         }

         if (var2) {
            var0.method_5431();
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static boolean isSameMaterialFamily(String var0, class_2248 var1) {
      if (!isSimpleRebuildable(var1.method_9564())) {
         return false;
      }

      String var2 = class_7923.field_41175.method_10221(var1).method_12832();
      if (!var2.startsWith("infested_") && !var0.startsWith("infested_")) {
         boolean var3 = var0.endsWith("_slab") || var0.endsWith("_stairs") || var0.endsWith("_wall");
         boolean var4 = var2.endsWith("_slab") || var2.endsWith("_stairs") || var2.endsWith("_wall");
         if (var3 || var4) {
            return false;
         } else if (var0.endsWith("_planks") && var2.endsWith("_planks")) {
            return true;
         } else if (!var0.equals("cobblestone")
               && !var0.equals("stone_bricks")
               && !var0.equals("stone")
               && !var0.equals("mossy_cobblestone")
               && !var0.equals("cracked_stone_bricks")
               && !var0.equals("mossy_stone_bricks")
            || !var2.equals("cobblestone")
               && !var2.equals("stone_bricks")
               && !var2.equals("stone")
               && !var2.equals("mossy_cobblestone")
               && !var2.equals("cracked_stone_bricks")
               && !var2.equals("mossy_stone_bricks")) {
            return !var0.equals("dirt") && !var0.equals("coarse_dirt") && !var0.equals("grass_block") || !var2.equals("dirt") && !var2.equals("coarse_dirt")
               ? var0.endsWith("_log") && var2.endsWith("_log")
               : true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static boolean isSimpleRebuildable(class_2680 var0) {
      if (var0 != null && !var0.method_26215() && var0.method_26227().method_15769()) {
         class_2248 var1 = var0.method_26204();
         return !(var1 instanceof class_2343)
               && !(var1 instanceof class_2323)
               && !(var1 instanceof class_2244)
               && !(var1 instanceof class_2320)
               && !(var1 instanceof class_5544)
               && !(var1 instanceof class_2488)
               && !(var1 instanceof class_8169)
               && !(var1 instanceof class_2472)
               && !(var1 instanceof class_2542)
            ? var1.method_8389() instanceof class_1747
            : false;
      } else {
         return false;
      }
   }

   private static boolean isClearlyBuiltStructureBlock(class_2680 var0) {
      String var1 = class_7923.field_41175.method_10221(var0.method_26204()).method_12832();
      return var1.contains("planks")
         || var1.contains("stairs")
         || var1.contains("slab")
         || var1.contains("fence")
         || var1.contains("wall")
         || var1.contains("glass")
         || var1.contains("brick")
         || var1.contains("cobblestone")
         || var1.contains("concrete")
         || var1.contains("terracotta")
         || var1.contains("wool")
         || var1.contains("stripped_")
         || var1.contains("polished_")
         || var1.contains("lantern")
         || var1.contains("torch")
         || var1.contains("trapdoor")
         || var1.contains("bookshelf")
         || var1.contains("crafting_table");
   }

   private static class_3222 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      class_3222 var4 = null;
      double var5 = var2 * var2;

      for (class_3222 var8 : var0.method_18456()) {
         if (var8 != null && var8.method_5805() && !var8.method_7325()) {
            double var9 = var8.method_5858(var1);
            if (var9 < var5) {
               var5 = var9;
               var4 = var8;
            }
         }
      }

      return var4;
   }

   private static final class CraftOrder {
      final class_1792 desiredItem;
      final class_2338 tablePos;
      int approachTicks;
      int workTicks;

      CraftOrder(class_1792 var1, class_2338 var2) {
         this.desiredItem = var1;
         this.tablePos = var2;
      }
   }

   private static final class PendingBlast {
      final class_2338 center;
      final long resolveAtTick;
      final Map<class_2338, class_2680> beforeSnapshot;
      final List<class_2338> chestPositions;

      PendingBlast(class_2338 var1, long var2, Map<class_2338, class_2680> var4, List<class_2338> var5) {
         this.center = var1;
         this.resolveAtTick = var2;
         this.beforeSnapshot = var4;
         this.chestPositions = var5;
      }
   }

   private static final class RepairJob {
      final class_2338 craterCenter;
      final List<CreeperRepairHelper.RepairTarget> targets;
      final List<class_2338> destroyedChests;
      final Map<class_1792, Integer> rescuedCounts = new LinkedHashMap<>();
      final Set<class_2338> failedChests = new HashSet<>();
      final Set<class_1792> failedCrafts = new HashSet<>();
      CreeperRepairHelper.RepairPhase phase = CreeperRepairHelper.RepairPhase.COLLECT_DROPS;
      long collectUntilTick;
      long expireAtTick;
      long nextActionTick;
      long nextCollectSweepTick;
      int placedCount;
      int craftedCount;
      int rescuedTotalPicked;
      int depositedStacks;
      int playerHelpedCount;
      boolean thankedPlayer;
      boolean announcedCraft;
      boolean craftedNewChest;
      boolean placedNewChest;
      int swappedBagSlot = -1;
      CreeperRepairHelper.SupplyFetch activeFetch;
      CreeperRepairHelper.CraftOrder activeCraft;
      class_2338 targetChestPlacePos;
      int chestPlaceAimTicks;
      int chestPlaceStuckTicks;
      class_2338 depositChestPos;
      int depositStuckTicks;

      RepairJob(class_2338 var1, List<CreeperRepairHelper.RepairTarget> var2, List<class_2338> var3, long var4) {
         this.craterCenter = var1;
         this.targets = var2;
         this.destroyedChests = var3;
         this.collectUntilTick = var4 + 140L;
         this.expireAtTick = var4 + 1800L;
         this.nextActionTick = var4 + 8L;
      }
   }

   private enum RepairPhase {
      COLLECT_DROPS,
      FETCH_SUPPLY,
      CRAFT_AT_TABLE,
      PLACE_BLOCKS,
      FINAL_COLLECT,
      PLACE_CHEST,
      DEPOSIT_LOOT;
   }

   private static final class RepairTarget {
      final class_2338 pos;
      final class_2680 desiredState;
      int stuckTicks;
      int aimTicks;

      RepairTarget(class_2338 var1, class_2680 var2) {
         this.pos = var1;
         this.desiredState = var2;
      }
   }

   private static final class SupplyFetch {
      final class_2338 chestPos;
      final class_1792 item;
      final int amount;
      int approachTicks;

      SupplyFetch(class_2338 var1, class_1792 var2, int var3) {
         this.chestPos = var1;
         this.item = var2;
         this.amount = var3;
      }
   }
}
