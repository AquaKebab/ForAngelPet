package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.core.registries.BuiltInRegistries;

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

   public static void tickCrystalPillarChain(BoryaEntity var0, ServerLevel var1, EndCrystal var2, long var3) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive() && !BoryaCombatHelper.isIncapacitated(var0)) {
         DragonCrystalChainHelper.ChainState var5 = CHAINS.computeIfAbsent(var0.getUUID(), var0x -> new DragonCrystalChainHelper.ChainState());
         if (!var2.getUUID().equals(var5.crystalId)) {
            resetForCrystal(var5, var2.getUUID(), var0, var3);
         }

         if (isCrystalTemporarilySkipped(var2.getUUID(), var3)) {
            EndCrystal var6 = findAlternateUnskippedCrystal(var1, var0, var3);
            if (var6 == null) {
               var0.getNavigation().stop();
               return;
            }

            var2 = var6;
            if (!var2.getUUID().equals(var5.crystalId)) {
               resetForCrystal(var5, var2.getUUID(), var0, var3);
            }
         }

         Vec3 var11 = var2.position();
         double var7 = var11.y - var0.getY();
         double var9 = Math.hypot(var11.x - var0.getX(), var11.z - var0.getZ());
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
            CHAINS.remove(var0.getUUID());
         }
      }
   }

   private static void tickGatherBlocks(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      int var6 = Math.max(4, (int)Math.ceil(var2.getY() - var0.getY()) + 2);
      int var7 = BoryaSmartBrain.countRealBuildingBlocks(var0);
      if (var7 >= var6) {
         var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
         var3.phaseStartTick = var4;
      } else if (var4 - var3.phaseStartTick <= 240L && BoryaSmartBrain.hasRealPickaxe(var0)) {
         BoryaSmartBrain.equipPickaxeFromBag(var0);
         BlockPos var11 = findNearbyEndStone(var1, var0.blockPosition(), 4);
         if (var11 == null) {
            int var12 = Math.max(1, var6 - var7);
            abortCrystal(var0, var2, var3, var4, "Рядом нет камня Края чтобы накопать блоки (нужно ещё " + var12 + ") — кинь блоки!");
         } else if (var0.distanceToSqr(var11.getX() + 0.5, var11.getY() + 0.5, var11.getZ() + 0.5) > 12.25) {
            var0.getNavigation().moveTo(var11.getX() + 0.5, var11.getY(), var11.getZ() + 0.5, 1.2);
         } else {
            if (mineBlockProgressively(var0, var1, var11, var3, var4, 10)) {
               BlockState var9 = var1.getBlockState(var11);
               ItemStack var10 = new ItemStack(var9.getBlock(), 1);
               var1.destroyBlock(var11, false, var0);
               AddonBoryaState.stowOrDrop(var0, var10);
            }
         }
      } else {
         int var8 = Math.max(1, var6 - var7);
         abortCrystal(var0, var2, var3, var4, "Не хватает " + var8 + " блоков, чтобы залезть на башню к кристаллу! Кинь блоки или стрелы!");
      }
   }

   private static void tickApproachBase(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      int var6 = Math.max(2, (int)Math.ceil(var2.getY() - var0.getY()) + 2);
      int var7 = BoryaSmartBrain.countRealBuildingBlocks(var0);
      if (var7 < var6 && var0.getY() < var2.getY() - 2.0) {
         if (BoryaSmartBrain.hasRealPickaxe(var0) && findNearbyEndStone(var1, var0.blockPosition(), 4) != null) {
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
            var3.lastCheckX = var0.getX();
            var3.lastCheckZ = var0.getZ();
         }

         double var8 = var3.basePos.getX() + 0.5 - var0.getX();
         double var10 = var3.basePos.getZ() + 0.5 - var0.getZ();
         double var12 = Math.hypot(var8, var10);
         if (var12 <= 1.25 && Math.abs(var3.basePos.getY() - var0.getY()) <= 2.5) {
            var0.getNavigation().stop();
            var3.phase = DragonCrystalChainHelper.Phase.PILLAR_UP;
            var3.phaseStartTick = var4;
            var3.lastCheckY = var0.getY();
            var3.lastProgressTick = var4;
            var3.nextPlaceTick = var4;
         } else {
            if (var4 % 6L == 0L) {
               var0.getNavigation().moveTo(var3.basePos.getX() + 0.5, var3.basePos.getY(), var3.basePos.getZ() + 0.5, 1.28);
            }

            double var14 = (var0.getX() - var3.lastCheckX) * (var0.getX() - var3.lastCheckX)
               + (var0.getZ() - var3.lastCheckZ) * (var0.getZ() - var3.lastCheckZ);
            if (var14 >= 0.5) {
               var3.lastCheckX = var0.getX();
               var3.lastCheckZ = var0.getZ();
               var3.lastProgressTick = var4;
            } else if (var4 - var3.lastProgressTick > 50L) {
               var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos);
               BlockPos var16 = pickClearTowerBase(var1, var0, var2, var3.triedSideMask);
               if (var16 == null) {
                  abortCrystal(var0, var2, var3, var4, "Не могу подойти к этой башне — все стороны перекрыты, переключусь на другую цель!");
                  return;
               }

               var3.basePos = var16;
               var3.lastProgressTick = var4;
               if (var0.onGround()) {
                  var0.setDeltaMovement(0.0, 0.42, 0.0);
                  var0.hurtMarked = true;
               }
            }

            if (var4 - var3.phaseStartTick > 240L) {
               abortCrystal(var0, var2, var3, var4, "Слишком долго не могу дойти до башни — попробую другой кристалл!");
            }
         }
      }
   }

   private static void tickPillarUp(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      double var6 = var2.getY() - 0.8;
      if (var0.getY() >= var6) {
         var3.phase = DragonCrystalChainHelper.Phase.TOP_DESTROY;
         var3.phaseStartTick = var4;
         var3.miningPos = null;
         var3.miningTicks = 0;
         var0.getNavigation().stop();
      } else {
         if (var0.getY() > var3.lastCheckY + 0.5) {
            var3.lastCheckY = var0.getY();
            var3.lastProgressTick = var4;
         } else if (var4 - var3.lastProgressTick > 90L) {
            BlockPos var19 = var0.blockPosition().offset(0, 2, 0);
            String var20 = blockPath(var1, var19);
            if (!var20.equals("obsidian") && !var20.equals("bedrock")) {
               abortCrystal(var0, var2, var3, var4, "Упёрся при подъёме на башню — переключусь на другой кристалл!");
               return;
            }

            var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos != null ? var3.basePos : var0.blockPosition());
            var3.basePos = null;
            var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
            var3.phaseStartTick = var4;
            return;
         }

         if (var3.basePos != null) {
            double var8 = var3.basePos.getX() + 0.5;
            double var10 = var3.basePos.getZ() + 0.5;
            double var12 = var8 - var0.getX();
            double var14 = var10 - var0.getZ();
            double var16 = Math.hypot(var12, var14);
            if (var16 > 0.22 && var16 < 2.2) {
               var0.setDeltaMovement(
                  Mth.clamp(var12 * 0.25, -0.18, 0.18), var0.getDeltaMovement().y, Mth.clamp(var14 * 0.25, -0.18, 0.18)
               );
            } else if (var16 >= 2.2) {
               var3.basePos = null;
               var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
               var3.phaseStartTick = var4;
               return;
            }
         }

         BlockPos var18 = var0.blockPosition().offset(0, 2, 0);
         BlockState var9 = var1.getBlockState(var18);
         if (!var9.isAir() && !var9.getCollisionShape(var1, var18).isEmpty()) {
            String var22 = blockPath(var1, var18);
            if (!var22.equals("obsidian") && !var22.equals("bedrock")) {
               BoryaSmartBrain.equipPickaxeFromBag(var0);
               if (mineBlockProgressively(var0, var1, var18, var3, var4, var22.equals("iron_bars") ? 14 : 8)) {
                  var1.destroyBlock(var18, true, var0);
               }
            } else {
               var3.triedSideMask = var3.triedSideMask | 1 << sideIndexOf(var2, var3.basePos != null ? var3.basePos : var0.blockPosition());
               var3.basePos = null;
               var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
               var3.phaseStartTick = var4;
            }
         } else if (var4 >= var3.nextPlaceTick) {
            BlockState var21 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
            if (var21 == null) {
               int var23 = Math.max(1, (int)Math.ceil(var6 - var0.getY()));
               abortCrystal(var0, var2, var3, var4, "Блоки кончились на подъёме — не хватило ещё " + var23 + " шт.! Кинь блоки!");
            } else {
               BlockPos var11 = var3.basePos != null
                  ? new BlockPos(var3.basePos.getX(), Mth.floor(var0.getY()), var3.basePos.getZ())
                  : var0.blockPosition();
               var0.setPos(var11.getX() + 0.5, var11.getY() + 1.05, var11.getZ() + 0.5);
               var0.setDeltaMovement(0.0, 0.14, 0.0);
               var0.hurtMarked = true;
               var1.setBlock(var11, var21, 3);
               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               SoundType var24 = var21.getSoundType();
               var1.playSound(null, var11, var24.getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
               var3.nextPlaceTick = var4 + 7L;
               var3.lastProgressTick = var4;
            }
         }
      }
   }

   private static void tickTopDestroy(BoryaEntity var0, ServerLevel var1, EndCrystal var2, DragonCrystalChainHelper.ChainState var3, long var4) {
      if (var4 - var3.phaseStartTick > 280L) {
         abortCrystal(var0, var2, var3, var4, "Не получается сломать этот кристалл сверху — попробую другой!");
      } else {
         Vec3 var6 = var2.position();
         PortalAndDimensionHelper.facePointSmoothly(var0, var6);
         if (var0.getY() < var6.y - 3.2) {
            var3.basePos = null;
            var3.phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
            var3.phaseStartTick = var4;
         } else {
            BlockPos var7 = findBlockingIronBar(var1, var0, var2);
            if (var7 != null) {
               double var8 = var0.distanceToSqr(var7.getX() + 0.5, var7.getY() + 0.5, var7.getZ() + 0.5);
               if (var8 <= 22.0) {
                  BoryaSmartBrain.equipPickaxeFromBag(var0);
                  if (mineBlockProgressively(var0, var1, var7, var3, var4, 16)) {
                     var1.destroyBlock(var7, true, var0);
                  }

                  return;
               }
            }

            double var22 = var6.x - var0.getX();
            double var10 = var6.z - var0.getZ();
            double var12 = Math.hypot(var22, var10);
            if (var12 > 4.0) {
               double var23 = var22 / Math.max(0.1, var12);
               double var24 = var10 / Math.max(0.1, var12);
               BlockPos var25 = new BlockPos(
                  Mth.floor(var0.getX() + var23 * 1.0),
                  Mth.floor(var0.getY()),
                  Mth.floor(var0.getZ() + var24 * 1.0)
               );
               BlockPos var26 = var25.below();
               if (var1.getBlockState(var26).getCollisionShape(var1, var26).isEmpty() && var4 >= var3.nextPlaceTick) {
                  BlockState var20 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
                  if (var20 == null) {
                     abortCrystal(var0, var2, var3, var4, "Не хватило 1 блока чтобы дотянуться до кристалла! Кинь блоки!");
                     return;
                  }

                  var1.setBlock(var26, var20, 3);
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                  SoundType var21 = var20.getSoundType();
                  var1.playSound(null, var26, var21.getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                  var3.nextPlaceTick = var4 + 6L;
               }

               if (var1.getBlockState(var25).getCollisionShape(var1, var25).isEmpty()
                  && var1.getBlockState(var25.above()).getCollisionShape(var1, var25.above()).isEmpty()) {
                  var0.setDeltaMovement(var23 * 0.22, var0.getDeltaMovement().y, var24 * 0.22);
                  var0.hurtMarked = true;
               } else if (var0.getY() < var6.y - 0.5) {
                  var3.phase = DragonCrystalChainHelper.Phase.PILLAR_UP;
                  var3.basePos = var0.blockPosition();
                  var3.lastCheckY = var0.getY();
                  var3.lastProgressTick = var4;
               }
            } else {
               if (!var3.placedCover && var12 >= 1.8) {
                  var3.placedCover = true;
                  double var14 = var22 / Math.max(0.1, var12);
                  double var16 = var10 / Math.max(0.1, var12);
                  BlockPos var18 = new BlockPos(
                     Mth.floor(var0.getX() + var14 * 1.0),
                     Mth.floor(var0.getY()),
                     Mth.floor(var0.getZ() + var16 * 1.0)
                  );
                  if (var1.getBlockState(var18).isAir()) {
                     BlockState var19 = BoryaSmartBrain.consumeRealBuildingBlock(var0);
                     if (var19 != null) {
                        var1.setBlock(var18, var19, 3);
                        BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
                     }
                  }
               }

               BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
               var2.hurtClient(var0.damageSources().mobAttack(var0), 6.0F);
               CHAINS.remove(var0.getUUID());
               AddonSpeech.speakExact(var0, "ЕСТЬ!! Кристалл разбит!", "радость", 9, null, var6);
            }
         }
      }
   }

   private static boolean mineBlockProgressively(
      BoryaEntity var0, ServerLevel var1, BlockPos var2, DragonCrystalChainHelper.ChainState var3, long var4, int var6
   ) {
      if (!var2.equals(var3.miningPos)) {
         var3.miningPos = var2;
         var3.miningTicks = 0;
      }

      PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var2));
      var3.miningTicks++;
      if (var3.miningTicks % 4 == 1) {
         BoryaSmartBrain.forceVisibleSwing(var0, var1, true);
         BlockState var7 = var1.getBlockState(var2);
         var1.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, var7),
            var2.getX() + 0.5,
            var2.getY() + 0.5,
            var2.getZ() + 0.5,
            4,
            0.22,
            0.22,
            0.22,
            0.04
         );
         var1.playSound(null, var2, var7.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.55F, 1.0F);
      }

      int var8 = Math.min(9, var3.miningTicks * 10 / Math.max(1, var6));
      var1.destroyBlockProgress(var0.getId(), var2, var8);
      if (var3.miningTicks >= var6) {
         var1.destroyBlockProgress(var0.getId(), var2, -1);
         var3.miningPos = null;
         var3.miningTicks = 0;
         return true;
      } else {
         return false;
      }
   }

   private static BlockPos findBlockingIronBar(ServerLevel var0, BoryaEntity var1, EndCrystal var2) {
      BlockPos var3 = var2.blockPosition();
      BlockPos var4 = null;
      double var5 = Double.MAX_VALUE;

      for (int var7 = -2; var7 <= 2; var7++) {
         for (int var8 = -2; var8 <= 2; var8++) {
            for (int var9 = -1; var9 <= 2; var9++) {
               BlockPos var10 = var3.offset(var7, var9, var8);
               if (blockPath(var0, var10).equals("iron_bars")) {
                  double var11 = var1.distanceToSqr(var10.getX() + 0.5, var10.getY() + 0.5, var10.getZ() + 0.5);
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

   private static BlockPos pickClearTowerBase(ServerLevel var0, BoryaEntity var1, EndCrystal var2, int var3) {
      int var4 = var2.blockPosition().getX();
      int var5 = var2.blockPosition().getY();
      int var6 = var2.blockPosition().getZ();
      int[][] var7 = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
      BlockPos var8 = null;
      double var9 = Double.MAX_VALUE;

      for (int var11 = 0; var11 < var7.length; var11++) {
         if ((var3 & 1 << var11) == 0) {
            for (int var12 = 3; var12 <= 5; var12++) {
               int var13 = var4 + var7[var11][0] * var12;
               int var14 = var6 + var7[var11][1] * var12;
               BlockPos var15 = findSurfaceNear(var0, var13, var14, Math.max(45, Mth.floor(var1.getY())));
               if (var15 != null && hasSkyClearanceUpTo(var0, var15, var5 - 1)) {
                  double var16 = Math.hypot(var13 - var1.getX(), var14 - var1.getZ());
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

   private static BlockPos findSurfaceNear(ServerLevel var0, int var1, int var2, int var3) {
      for (int var4 = Math.min(120, var3 + 8); var4 >= Math.max(40, var3 - 14); var4--) {
         BlockPos var5 = new BlockPos(var1, var4, var2);
         BlockState var6 = var0.getBlockState(var5.below());
         BlockState var7 = var0.getBlockState(var5);
         BlockState var8 = var0.getBlockState(var5.above());
         if (!var6.getCollisionShape(var0, var5.below()).isEmpty()
            && var7.getCollisionShape(var0, var5).isEmpty()
            && var8.getCollisionShape(var0, var5.above()).isEmpty()
            && var7.getFluidState().isEmpty()) {
            return var5;
         }
      }

      return null;
   }

   private static boolean hasSkyClearanceUpTo(ServerLevel var0, BlockPos var1, int var2) {
      for (int var3 = var1.getY(); var3 <= var2 + 1; var3++) {
         BlockPos var4 = new BlockPos(var1.getX(), var3, var1.getZ());
         BlockState var5 = var0.getBlockState(var4);
         if (!var5.isAir() && !var5.getCollisionShape(var0, var4).isEmpty()) {
            String var6 = blockPath(var0, var4);
            if (var6.equals("obsidian") || var6.equals("bedrock")) {
               return false;
            }
         }
      }

      return true;
   }

   private static BlockPos findNearbyEndStone(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            for (int var8 = -1; var8 <= 1; var8++) {
               if (var6 != 0 || var7 != 0 || var8 > 0) {
                  BlockPos var9 = var1.offset(var6, var8, var7);
                  if (blockPath(var0, var9).equals("end_stone") && !var0.getBlockState(var9.below()).getCollisionShape(var0, var9.below()).isEmpty()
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

   private static int sideIndexOf(EndCrystal var0, BlockPos var1) {
      int var2 = Integer.compare(var1.getX(), var0.blockPosition().getX());
      int var3 = Integer.compare(var1.getZ(), var0.blockPosition().getZ());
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
      var0.lastCheckX = var2.getX();
      var0.lastCheckY = var2.getY();
      var0.lastCheckZ = var2.getZ();
      var0.lastProgressTick = var3;
      var0.miningPos = null;
      var0.miningTicks = 0;
      var0.placedCover = false;
   }

   private static void abortCrystal(BoryaEntity var0, EndCrystal var1, DragonCrystalChainHelper.ChainState var2, long var3, String var5) {
      CoreBugFixHooks.clearCrystalMiningCrack(var0, var2);
      SKIPPED_CRYSTALS.put(var1.getUUID(), var3 + 500L);
      CHAINS.remove(var0.getUUID());
      var0.getNavigation().stop();
      if (var3 >= var2.nextWarnTick) {
         var2.nextWarnTick = var3 + 240L;
         AddonSpeech.speakExact(var0, var5, "вопрос", 6, null, var1.position());
      }
   }

   private static EndCrystal findAlternateUnskippedCrystal(ServerLevel var0, BoryaEntity var1, long var2) {
      List var4 = var0.getEntitiesOfClass(
         EndCrystal.class, var1.getBoundingBox().inflate(140.0), var2x -> var2x.isAlive() && !isCrystalTemporarilySkipped(var2x.getUUID(), var2)
      );
      EndCrystal var5 = null;
      double var6 = Double.MAX_VALUE;

      for (EndCrystal var9 : var4) {
         double var10 = Math.max(0.0, var9.getY() - var1.getY());
         double var12 = Math.hypot(var9.getX() - var1.getX(), var9.getZ() - var1.getZ());
         double var14 = var10 * 2.5 + var12;
         if (var14 < var6) {
            var6 = var14;
            var5 = var9;
         }
      }

      return var5;
   }

   private static String blockPath(ServerLevel var0, BlockPos var1) {
      return BuiltInRegistries.BLOCK.getKey(var0.getBlockState(var1).getBlock()).getPath();
   }

   private static final class ChainState {
      UUID crystalId;
      DragonCrystalChainHelper.Phase phase = DragonCrystalChainHelper.Phase.APPROACH_BASE;
      BlockPos basePos;
      int triedSideMask;
      long phaseStartTick;
      double lastCheckX;
      double lastCheckY;
      double lastCheckZ;
      long lastProgressTick;
      long nextPlaceTick;
      long nextMineTick;
      BlockPos miningPos;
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
