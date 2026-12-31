package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1511;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2388;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_7923;

public final class DragonCrystalChainHelper {
   private static final Map<UUID, DragonCrystalChainHelper.ChainState> CHAINS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> SKIPPED_CRYSTALS = new ConcurrentHashMap<>();

   private DragonCrystalChainHelper() {
   }

   public static void clearAll() {
      CHAINS.clear();
      SKIPPED_CRYSTALS.clear();
   }

   public static boolean isCrystalTemporarilySkipped(UUID var0, long var1) {
      if (var0 == null) {
         return false;
      }

      long var3 = SKIPPED_CRYSTALS.getOrDefault(var0, 0L);
      return var1 < var3;
   }

   public static void tickCrystalPillarChain(BoryaEntity var0, class_3218 var1, class_1511 var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805() && !BoryaCombatHelper.isIncapacitated(var0)) {
         DragonCrystalChainHelper.ChainState var5 = CHAINS.computeIfAbsent(var0.method_5667(), var0x -> new DragonCrystalChainHelper.ChainState());
         if (!var2.method_5667().equals(var5.crystalId)) {
            resetForCrystal(var5, var2.method_5667(), var0, var3);
         }

         if (isCrystalTemporarilySkipped(var2.method_5667(), var3)) {
            class_1511 var6 = findAlternateUnskippedCrystal(var1, var0, var3);
            if (var6 == null) {
               var0.method_5942().method_6340();
               return;
            }

            var2 = var6;
            if (!var2.method_5667().equals(var5.crystalId)) {
               resetForCrystal(var5, var2.method_5667(), var0, var3);
            }
         }

         class_243 var11 = var2.method_19538();
         double var7 = var11.field_1351 - var0.method_23318();
         double var9 = Math.hypot(var11.field_1352 - var0.method_23317(), var11.field_1350 - var0.method_23321());
         if (var7 <= 1.8 && var9 <= 7.0 && var5.phase != DragonCrystalChainHelper.Phase.TOP_DESTROY) {
            var5.phase = DragonCrystalChainHelper.Phase.TOP_DESTROY;
            var5.phaseStartTick = var3;
            var5.miningPos = null;
            var5.miningTicks = 0;
         }

         switch (var5.phase) {
            case GATHER_BLOCKS:
               tickGatherBlocks(var0, var1, var2, var5, var3);
               break;
            case APPROACH_BASE:
               tickApproachBase(var0, var1, var2, var5, var3);
               break;
            case PILLAR_UP:
               tickPillarUp(var0, var1, var2, var5, var3);
               break;
            case TOP_DESTROY:
               tickTopDestroy(var0, var1, var2, var5, var3);
         }
      } else {
         if (var0 != null) {
            CHAINS.remove(var0.method_5667());
         }
      }
   }

   private static void tickGatherBlocks(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      int var6 = Math.max(4, (int)Math.ceil(var2.method_23318() - var0.method_23318()) + 2);
      int var7 = BoryaSmartBrain.countRealBuildingBlocks(var0);
      if (var7 >= var6) {
         var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
         var3.phaseStartTick = var4;
      } else if (var4 - var3.phaseStartTick <= 240L && BoryaSmartBrain.hasRealPickaxe(var0)) {
         BoryaSmartBrain.equipPickaxeFromBag(var0);
         class_2338 var11 = findNearbyEndStone(var1, var0.method_24515(), 4);
         if (var11 == null) {
            int var12 = Math.max(1, var6 - var7);
            abortCrystal(var0, var2, var3, var4, "Рядом нет камня Края чтобы накопать блоки (нужно ещё " + var12 + ") — кинь блоки!");
         } else if (var0.method_5649(var11.method_10263() + 0.5, var11.method_10264() + 0.5, var11.method_10260() + 0.5) > 12.25) {
            var0.method_5942().method_6337(var11.method_10263() + 0.5, var11.method_10264(), var11.method_10260() + 0.5, 1.2);
         } else {
            if (mineBlockProgressively(var0, var1, var11, var3, var4, 10)) {
               class_2680 var9 = var1.method_8320(var11);
               class_1799 var10 = new class_1799(var9.method_26204(), 1);
               var1.method_8651(var11, false, var0);
               AddonBoryaState.stowOrDrop(var0, var10);
            }
         }
      } else {
         int var8 = Math.max(1, var6 - var7);
         abortCrystal(var0, var2, var3, var4, "Не хватает " + var8 + " блоков, чтобы залезть на башню к кристаллу! Кинь блоки или стрелы!");
      }
   }

   private static void tickApproachBase(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      int var6 = Math.max(2, (int)Math.ceil(var2.method_23318() - var0.method_23318()) + 2);
      int var7 = BoryaSmartBrain.countRealBuildingBlocks(var0);
      if (var7 < var6 && var0.method_23318() < var2.method_23318() - 2.0) {
         if (BoryaSmartBrain.hasRealPickaxe(var0) && findNearbyEndStone(var1, var0.method_24515(), 4) != null) {
            var3.phase = DragonCrystalChainHelper.Phase.GATHER_BLOCKS;
            var3.phaseStartTick = var4;
         } else {
            int var17 = Math.max(1, var6 - var7);
            abortCrystal(var0, var2, var3, var4, "Не хватает " + var17 + " блоков чтобы достроиться до кристалла! Кинь блоки или стрелы!");
         }
      } else {
         if (var3.basePos == null) {
            var3.basePos = pickClearTowerBase(var1, var0, var2, var3.triedSideMask);
            if (var3.basePos == null) {
               abortCrystal(var0, var2, var3, var4, "Не вижу чистого места у основания башни, чтобы простроиться к кристаллу!");
               return;
            }

            var3.lastProgressTick = var4;
            var3.lastCheckX = var0.method_23317();
            var3.lastCheckZ = var0.method_23321();
         }

         double var8 = var3.basePos.method_10263() + 0.5 - var0.method_23317();
         double var10 = var3.basePos.method_10260() + 0.5 - var0.method_23321();
         double var12 = Math.hypot(var8, var10);
         if (var12 <= 1.25 && Math.abs(var3.basePos.method_10264() - var0.method_23318()) <= 2.5) {
            var0.method_5942().method_6340();
            var3.phase = DragonCrystalChainHelper.Phase.PILLAR_UP;
            var3.phaseStartTick = var4;
            var3.lastCheckY = var0.method_23318();
            var3.lastProgressTick = var4;
            var3.nextPlaceTick = var4;
         } else {
            if (var4 % 6L == 0L) {
               var0.method_5942().method_6337(var3.basePos.method_10263() + 0.5, var3.basePos.method_10264(), var3.basePos.method_10260() + 0.5, 1.28);
            }

            double var14 = (var0.method_23317() - var3.lastCheckX) * (var0.method_23317() - var3.lastCheckX)
               + (var0.method_23321() - var3.lastCheckZ) * (var0.method_23321() - var3.lastCheckZ);
            if (var14 >= 0.5) {
               var3.lastCheckX = var0.method_23317();
               var3.lastCheckZ = var0.method_23321();
               var3.lastProgressTick = var4;
            } else if (var4 - var3.lastProgressTick > 50L) {
               var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos);
               class_2338 var16 = pickClearTowerBase(var1, var0, var2, var3.triedSideMask);
               if (var16 == null) {
                  abortCrystal(var0, var2, var3, var4, "Не могу подойти к этой башне — все стороны перекрыты, переключусь на другую цель!");
                  return;
               }

               var3.basePos = var16;
               var3.lastProgressTick = var4;
               if (var0.method_24828()) {
                  var0.method_18800(0.0, 0.42, 0.0);
                  var0.field_6037 = true;
               }
            }

            if (var4 - var3.phaseStartTick > 240L) {
               abortCrystal(var0, var2, var3, var4, "Слишком долго не могу дойти до башни — попробую другой кристалл!");
            }
         }
      }
   }

   private static void tickPillarUp(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      double var6 = var2.method_23318() - 0.8;
      if (var0.method_23318() >= var6) {
         var3.phase = DragonCrystalChainHelper.Phase.TOP_DESTROY;
         var3.phaseStartTick = var4;
         var3.miningPos = null;
         var3.miningTicks = 0;
         var0.method_5942().method_6340();
      } else {
         if (var0.method_23318() > var3.lastCheckY + 0.5) {
            var3.lastCheckY = var0.method_23318();
            var3.lastProgressTick = var4;
         } else if (var4 - var3.lastProgressTick > 90L) {
            class_2338 var19 = var0.method_24515().method_10069(0, 2, 0);
            String var20 = blockPath(var1, var19);
            if (!var20.equals("obsidian") && !var20.equals("bedrock")) {
               abortCrystal(var0, var2, var3, var4, "Упёрся при подъёме на башню — переключусь на другой кристалл!");
               return;
            }

            var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos != null ? var3.basePos : var0.method_24515());
            var3.basePos = null;
            var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
            var3.phaseStartTick = var4;
            return;
         }

         if (var3.basePos != null) {
            double var8 = var3.basePos.method_10263() + 0.5;
            double var10 = var3.basePos.method_10260() + 0.5;
            double var12 = var8 - var0.method_23317();
            double var14 = var10 - var0.method_23321();
            double var16 = Math.hypot(var12, var14);
            if (var16 > 0.22 && var16 < 2.2) {
               var0.method_18800(
                  class_3532.method_15350(var12 * 0.25, -0.18, 0.18), var0.method_18798().field_1351, class_3532.method_15350(var14 * 0.25, -0.18, 0.18)
               );
            } else if (var16 >= 2.2) {
               var3.basePos = null;
               var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
               var3.phaseStartTick = var4;
               return;
            }
         }

         class_2338 var18 = var0.method_24515().method_10069(0, 2, 0);
         class_2680 var9 = var1.method_8320(var18);
         if (!var9.method_26215() && !var9.method_26220(var1, var18).method_1110()) {
            String var22 = blockPath(var1, var18);
            if (!var22.equals("obsidian") && !var22.equals("bedrock")) {
               BoryaSmartBrain.equipPickaxeFromBag(var0);
               if (mineBlockProgressively(var0, var1, var18, var3, var4, var22.equals("iron_bars") ? 14 : 8)) {
                  var1.method_8651(var18, true, var0);
               }
            } else {
               var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos != null ? var3.basePos : var0.method_24515());
               var3.basePos = null;
               var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
               var3.phaseStartTick = var4;
            }
         } else if (var4 >= var3.nextPlaceTick) {
            class_2680 var21 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
            if (var21 == null) {
               int var23 = Math.max(1, (int)Math.ceil(var6 - var0.method_23318()));
               abortCrystal(var0, var2, var3, var4, "Блоки кончились на подъёме — не хватило ещё " + var23 + " шт.! Кинь блоки!");
            } else {
               class_2338 var11 = var3.basePos != null
                  ? new class_2338(var3.basePos.method_10263(), class_3532.method_15357(var0.method_23318()), var3.basePos.method_10260())
                  : var0.method_24515();
               var0.method_5814(var11.method_10263() + 0.5, var11.method_10264() + 1.05, var11.method_10260() + 0.5);
               var0.method_18800(0.0, 0.14, 0.0);
               var0.field_6037 = true;
               var1.method_8652(var11, var21, 3);
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               class_2498 var24 = var21.method_26231();
               var1.method_8396(null, var11, var24.method_10598(), class_3419.field_15245, 0.75F, 1.0F);
               var3.nextPlaceTick = var4 + 7L;
               var3.lastProgressTick = var4;
            }
         }
      }
   }

   private static void tickTopDestroy(BoryaEntity var0, class_3218 var1, class_1511 var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      if (var4 - var3.phaseStartTick > 280L) {
         abortCrystal(var0, var2, var3, var4, "Не получается сломать этот кристалл сверху — попробую другой!");
      } else {
         class_243 var6 = var2.method_19538();
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         if (var0.method_23318() < var6.field_1351 - 3.2) {
            var3.basePos = null;
            var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
            var3.phaseStartTick = var4;
         } else {
            class_2338 var7 = findBlockingIronBar(var1, var0, var2);
            if (var7 != null) {
               double var8 = var0.method_5649(var7.method_10263() + 0.5, var7.method_10264() + 0.5, var7.method_10260() + 0.5);
               if (var8 <= 22.0) {
                  BoryaSmartBrain.equipPickaxeFromBag(var0);
                  if (mineBlockProgressively(var0, var1, var7, var3, var4, 16)) {
                     var1.method_8651(var7, true, var0);
                  }

                  return;
               }
            }

            double var22 = var6.field_1352 - var0.method_23317();
            double var10 = var6.field_1350 - var0.method_23321();
            double var12 = Math.hypot(var22, var10);
            if (var12 > 4.0) {
               double var23 = var22 / Math.max(0.1, var12);
               double var24 = var10 / Math.max(0.1, var12);
               class_2338 var25 = new class_2338(
                  class_3532.method_15357(var0.method_23317() + var23 * 1.0),
                  class_3532.method_15357(var0.method_23318()),
                  class_3532.method_15357(var0.method_23321() + var24 * 1.0)
               );
               class_2338 var26 = var25.method_10074();
               if (var1.method_8320(var26).method_26220(var1, var26).method_1110() && var4 >= var3.nextPlaceTick) {
                  class_2680 var20 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
                  if (var20 == null) {
                     abortCrystal(var0, var2, var3, var4, "Не хватило 1 блока чтобы дотянуться до кристалла! Кинь блоки!");
                     return;
                  }

                  var1.method_8652(var26, var20, 3);
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  class_2498 var21 = var20.method_26231();
                  var1.method_8396(null, var26, var21.method_10598(), class_3419.field_15245, 0.75F, 1.0F);
                  var3.nextPlaceTick = var4 + 6L;
               }

               if (var1.method_8320(var25).method_26220(var1, var25).method_1110()
                  && var1.method_8320(var25.method_10084()).method_26220(var1, var25.method_10084()).method_1110()) {
                  var0.method_18800(var23 * 0.22, var0.method_18798().field_1351, var24 * 0.22);
                  var0.field_6037 = true;
               } else if (var0.method_23318() < var6.field_1351 - 0.5) {
                  var3.phase = DragonCrystalChainHelper.Phase.PILLAR_UP;
                  var3.basePos = var0.method_24515();
                  var3.lastCheckY = var0.method_23318();
                  var3.lastProgressTick = var4;
               }
            } else {
               if (!var3.placedCover && var12 >= 1.8) {
                  var3.placedCover = true;
                  double var14 = var22 / Math.max(0.1, var12);
                  double var16 = var10 / Math.max(0.1, var12);
                  class_2338 var18 = new class_2338(
                     class_3532.method_15357(var0.method_23317() + var14 * 1.0),
                     class_3532.method_15357(var0.method_23318()),
                     class_3532.method_15357(var0.method_23321() + var16 * 1.0)
                  );
                  if (var1.method_8320(var18).method_26215()) {
                     class_2680 var19 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
                     if (var19 != null) {
                        var1.method_8652(var18, var19, 3);
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     }
                  }
               }

               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var2.method_5643(var0.method_48923().method_48812(var0), 6.0F);
               CHAINS.remove(var0.method_5667());
               AddonSpeech.speakExact(var0, "ЕСТЬ!! Кристалл разбит!", "радость", 9, null, var6);
            }
         }
      }
   }

   private static boolean mineBlockProgressively(
      BoryaEntity var0, class_3218 var1, class_2338 var2, DragonCrystalChainHelper.ChainState var3, long var4, int var6
   ) {
      if (!var2.equals(var3.miningPos)) {
         var3.miningPos = var2;
         var3.miningTicks = 0;
      }

      PortalAndDimensionHelper.facePointSmoothly(var0, class_243.method_24953(var2));
      var3.miningTicks++;
      if (var3.miningTicks % 4 == 1) {
         BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
         class_2680 var7 = var1.method_8320(var2);
         var1.method_14199(
            new class_2388(class_2398.field_11217, var7),
            var2.method_10263() + 0.5,
            var2.method_10264() + 0.5,
            var2.method_10260() + 0.5,
            4,
            0.22,
            0.22,
            0.22,
            0.04
         );
         var1.method_8396(null, var2, var7.method_26231().method_10595(), class_3419.field_15245, 0.55F, 1.0F);
      }

      int var8 = Math.min(9, var3.miningTicks * 10 / Math.max(1, var6));
      var1.method_8517(var0.method_5628(), var2, var8);
      if (var3.miningTicks >= var6) {
         var1.method_8517(var0.method_5628(), var2, -1);
         var3.miningPos = null;
         var3.miningTicks = 0;
         return true;
      } else {
         return false;
      }
   }

   private static class_2338 findBlockingIronBar(class_3218 var0, BoryaEntity var1, class_1511 var2) {
      class_2338 var3 = var2.method_24515();
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (int var7 = -2; var7 <= 2; var7++) {
         for (int var8 = -2; var8 <= 2; var8++) {
            for (int var9 = -1; var9 <= 2; var9++) {
               class_2338 var10 = var3.method_10069(var7, var9, var8);
               if (blockPath(var0, var10).equals("iron_bars")) {
                  double var11 = var1.method_5649(var10.method_10263() + 0.5, var10.method_10264() + 0.5, var10.method_10260() + 0.5);
                  if (var11 < var5) {
                     var5 = var11;
                     var4 = var10;
                  }
               }
            }
         }
      }

      return var4;
   }

   private static class_2338 pickClearTowerBase(class_3218 var0, BoryaEntity var1, class_1511 var2, int var3) {
      int var4 = var2.method_24515().method_10263();
      int var5 = var2.method_24515().method_10264();
      int var6 = var2.method_24515().method_10260();
      int[][] var7 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
      class_2338 var8 = null;
      double var9 = Double.MAX_VALUE;

      for (int var11 = 0; var11 < var7.length; var11++) {
         if ((var3 & 1 << var11) == 0) {
            for (int var12 = 3; var12 <= 5; var12++) {
               int var13 = var4 + var7[var11][0] * var12;
               int var14 = var6 + var7[var11][1] * var12;
               class_2338 var15 = findSurfaceNear(var0, var13, var14, Math.max(45, class_3532.method_15357(var1.method_23318())));
               if (var15 != null && hasSkyClearanceUpTo(var0, var15, var5 - 1)) {
                  double var16 = Math.hypot(var13 - var1.method_23317(), var14 - var1.method_23321());
                  double var18 = var16 + var12 * 2.5;
                  if (var18 < var9) {
                     var9 = var18;
                     var8 = var15;
                  }
                  break;
               }
            }
         }
      }

      return var8;
   }

   private static class_2338 findSurfaceNear(class_3218 var0, int var1, int var2, int var3) {
      for (int var4 = Math.min(120, var3 + 8); var4 >= Math.max(40, var3 - 14); var4--) {
         class_2338 var5 = new class_2338(var1, var4, var2);
         class_2680 var6 = var0.method_8320(var5.method_10074());
         class_2680 var7 = var0.method_8320(var5);
         class_2680 var8 = var0.method_8320(var5.method_10084());
         if (!var6.method_26220(var0, var5.method_10074()).method_1110()
            && var7.method_26220(var0, var5).method_1110()
            && var8.method_26220(var0, var5.method_10084()).method_1110()
            && var7.method_26227().method_15769()) {
            return var5;
         }
      }

      return null;
   }

   private static boolean hasSkyClearanceUpTo(class_3218 var0, class_2338 var1, int var2) {
      for (int var3 = var1.method_10264(); var3 <= var2 + 1; var3++) {
         class_2338 var4 = new class_2338(var1.method_10263(), var3, var1.method_10260());
         class_2680 var5 = var0.method_8320(var4);
         if (!var5.method_26215() && !var5.method_26220(var0, var4).method_1110()) {
            String var6 = blockPath(var0, var4);
            if (var6.equals("obsidian") || var6.equals("bedrock")) {
               return false;
            }
         }
      }

      return true;
   }

   private static class_2338 findNearbyEndStone(class_3218 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -1; var8 <= 1; var8++) {
               if (var6 != 0 || var7 != 0 || var8 > 0) {
                  class_2338 var9 = var1.method_10069(var6, var8, var7);
                  if (blockPath(var0, var9).equals("end_stone") && !var0.method_8320(var9.method_10074()).method_26220(var0, var9.method_10074()).method_1110()
                     )
                   {
                     double var10 = var6 * var6 + var8 * var8 + var7 * var7;
                     if (var10 < var4) {
                        var4 = var10;
                        var3 = var9;
                     }
                  }
               }
            }
         }
      }

      return var3;
   }

   private static int sideIndexOf(class_1511 var0, class_2338 var1) {
      int var2 = Integer.compare(var1.method_10263(), var0.method_24515().method_10263());
      int var3 = Integer.compare(var1.method_10260(), var0.method_24515().method_10260());
      if (var2 == 1 && var3 == 0) {
         return 0;
      } else if (var2 == -1 && var3 == 0) {
         return 1;
      } else if (var2 == 0 && var3 == 1) {
         return 2;
      } else if (var2 == 0 && var3 == -1) {
         return 3;
      } else if (var2 == 1 && var3 == 1) {
         return 4;
      } else if (var2 == 1 && var3 == -1) {
         return 5;
      } else {
         return var2 == -1 && var3 == 1 ? 6 : 7;
      }
   }

   private static void resetForCrystal(DragonCrystalChainHelper.ChainState var0, UUID var1, BoryaEntity var2, long var3) {
      CoreBugFixHooks.clearCrystalMiningCrack(var2, var0);
      var0.crystalId = var1;
      var0.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
      var0.basePos = null;
      var0.triedSideMask = 0;
      var0.phaseStartTick = var3;
      var0.lastCheckX = var2.method_23317();
      var0.lastCheckY = var2.method_23318();
      var0.lastCheckZ = var2.method_23321();
      var0.lastProgressTick = var3;
      var0.miningPos = null;
      var0.miningTicks = 0;
      var0.placedCover = false;
   }

   private static void abortCrystal(BoryaEntity var0, class_1511 var1, DragonCrystalChainHelper.ChainState var2, long var3, String var5) {
      CoreBugFixHooks.clearCrystalMiningCrack(var0, var2);
      SKIPPED_CRYSTALS.put(var1.method_5667(), var3 + 500L);
      CHAINS.remove(var0.method_5667());
      var0.method_5942().method_6340();
      if (var3 >= var2.nextWarnTick) {
         var2.nextWarnTick = var3 + 240L;
         AddonSpeech.speakExact(var0, var5, "вопрос", 6, null, var1.method_19538());
      }
   }

   private static class_1511 findAlternateUnskippedCrystal(class_3218 var0, BoryaEntity var1, long var2) {
      List var4 = var0.method_8390(
         class_1511.class, var1.method_5829().method_1014(140.0), var2x -> var2x.method_5805() && !isCrystalTemporarilySkipped(var2x.method_5667(), var2)
      );
      class_1511 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (class_1511 var9 : var4) {
         double var10 = Math.max(0.0, var9.method_23318() - var1.method_23318());
         double var12 = Math.hypot(var9.method_23317() - var1.method_23317(), var9.method_23321() - var1.method_23321());
         double var14 = var10 * 2.5 + var12;
         if (var14 < var6) {
            var6 = var14;
            var5 = var9;
         }
      }

      return var5;
   }

   private static String blockPath(class_3218 var0, class_2338 var1) {
      return class_7923.field_41175.method_10221(var0.method_8320(var1).method_26204()).method_12832();
   }

   private static final class ChainState {
      UUID crystalId;
      DragonCrystalChainHelper.Phase phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
      class_2338 basePos;
      int triedSideMask;
      long phaseStartTick;
      double lastCheckX;
      double lastCheckY;
      double lastCheckZ;
      long lastProgressTick;
      long nextPlaceTick;
      long nextMineTick;
      class_2338 miningPos;
      int miningTicks;
      boolean placedCover;
      long nextWarnTick;
   }

   private enum Phase {
      GATHER_BLOCKS,
      APPROACH_BASE,
      PILLAR_UP,
      TOP_DESTROY;
   }
}
