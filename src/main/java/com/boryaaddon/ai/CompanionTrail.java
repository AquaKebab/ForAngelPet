package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.pathfinder.Node;

public final class CompanionTrail {
   private static final Map<BoryaEntity, TrailMemory> TRACK = Collections.synchronizedMap(new WeakHashMap<>());

   private CompanionTrail() {
   }

   public static void clear() {
      TRACK.clear();
   }

   public static void forget(BoryaEntity var0) {
      if (var0 != null) {
         TRACK.remove(var0);
      }
   }

   private static TrailMemory.Cell cell(BlockPos var0) {
      return new TrailMemory.Cell(var0.getX(), var0.getY(), var0.getZ());
   }

   private static BlockPos pos(TrailMemory.Cell var0) {
      return new BlockPos(var0.x(), var0.y(), var0.z());
   }

   public static double observe(double var0, BoryaEntity var2, ServerLevel var3, ServerPlayer var4, long var5) {
      Task var7 = var2.tasks() == null ? null : var2.tasks().current();
      if (var4.level() == var3
         && var2.level() == var3
         && BoryaOrderController.isIdleOrPassiveTask(var7)
         && !var2.fleeing()
         && !var2.ordered()
         && !BoryaPortalAndSleepHelper.isSleepActive(var2)
         && !var2.закрываетДверь()
         && !var2.выбирается()
         && !var2.копаетСейчас()
         && !var2.кладётСейчас()
         && !CoreBugFixHooks.shouldSkipStuckRecovery(var2)) {
         TrailMemory var8 = TRACK.computeIfAbsent(var2, var0x -> new TrailMemory());
         BlockPos var9 = var4.blockPosition();
         boolean var10 = var4.onGround() && !var4.isPassenger() && !var4.isInWater() && !var4.isInLava();
         var8.sample(var4.getUUID(), var3.dimension(), var5, cell(var9), var10);
         int var11 = var9.getY() - var2.blockPosition().getY();
         var8.closeDetour = var0 > 3.99 && var0 <= 22.0 && RecallPolicy.roomToRetry(var0, var11, Math.abs(var11) >= 2 || var2.hasLineOfSight(var4));
         if (!var8.waitForSearch(var2.ищетДорогу(), var5) && !var2.вПрыжке() && (var2.onGround() || var2.isInWater())) {
            return var8.closeDetour ? 23.0 : var0;
         } else {
            return 0.0;
         }
      } else {
         forget(var2);
         return 0.0;
      }
   }

   public static boolean retry(BoryaEntity var0, BlockPos var1) {
      TrailMemory var2 = TRACK.get(var0);
      if (var2 != null && var0.onGround() && !var0.isInWater() && !var0.isInLava() && var0.level() instanceof ServerLevel var3) {
         var2.resetGrace();
         long var8 = var3.getGameTime();
         TrailMemory.Cell var6 = var2.next(cell(var0.blockPosition()), cell(var1), new CompanionTrail.WorldGrid(var3), var8);
         if (var6 == null) {
            return var0.sendTo(var1);
         }

         BlockPos var7 = pos(var6);
         if (!var0.sendTo(var7)) {
            return false;
         }

         if (var7.equals(var0.цельХода())) {
            var2.commit(var6, var8);
         }

         return true;
      } else {
         return var0.sendTo(var1);
      }
   }

   public static int grace(BoryaEntity var0) {
      TrailMemory var1 = TRACK.get(var0);
      if (var1 == null) {
         return 0;
      }

      BlockPos var2 = var0.цельХода();
      return var2 == null ? 0 : var1.grace(cell(var2), var0.level().getGameTime());
   }

   private static boolean present(ServerLevel var0, BlockPos var1) {
      return var0.isInWorldBounds(var1) && var0.getChunkSource().hasChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }

   private static boolean hazard(BlockState var0) {
      return var0.isAir()
         ? false
         : var0.is(Blocks.MAGMA_BLOCK)
            || var0.is(Blocks.CAMPFIRE)
            || var0.is(Blocks.SOUL_CAMPFIRE)
            || var0.is(Blocks.CACTUS)
            || var0.is(Blocks.FIRE)
            || var0.is(Blocks.SOUL_FIRE)
            || var0.is(Blocks.SWEET_BERRY_BUSH)
            || var0.is(Blocks.WITHER_ROSE)
            || var0.is(Blocks.POINTED_DRIPSTONE)
            || var0.is(Blocks.COBWEB)
            || var0.is(Blocks.POWDER_SNOW)
            || var0.is(Blocks.LAVA)
            || var0.is(Blocks.NETHER_PORTAL)
            || var0.is(Blocks.END_PORTAL)
            || var0.is(Blocks.END_GATEWAY)
            || var0.is(Blocks.BIG_DRIPLEAF);
   }

   private static boolean free(ServerLevel var0, BlockPos var1, boolean var2) {
      if (!present(var0, var1)) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1);
      return var3.isAir()
         ? true
         : !hazard(var3)
            && var3.getCollisionShape(var0, var1).isEmpty()
            && (var3.getFluidState().isEmpty() || var2 && var3.getFluidState().is(FluidTags.WATER));
   }

   private static boolean safeLanding(ServerLevel var0, BlockPos var1, boolean var2) {
      if (!present(var0, var1) || !free(var0, var1.above(), false)) {
         return false;
      }

      if (var2 && var0.getBlockState(var1).is(Blocks.LILY_PAD)) {
         return true;
      }

      if (!free(var0, var1, false)) {
         return false;
      }

      BlockPos var3 = var1.below();
      if (!present(var0, var3)) {
         return false;
      }

      BlockState var4 = var0.getBlockState(var3);
      return !hazard(var4) && var4.getFluidState().isEmpty() && var4.isFaceSturdy(var0, var3, Direction.UP);
   }

   public static BlockPos guardHop(BlockPos var0, BoryaEntity var1, ServerLevel var2) {
      if (var0 != null && safeLanding(var2, var0, true)) {
         double var3 = var1.getX();
         double var5 = var1.getY();
         double var7 = var1.getZ();
         double var9 = var0.getX() + 0.5 - var3;
         double var11 = var0.getZ() + 0.5 - var7;
         double var13 = var0.getY() - var5;
         double var15 = Math.hypot(var9, var11);
         if (Double.isFinite(var15) && !(var15 < 0.3) && !(Math.abs(var13) > 1.3) && !(var15 > (var13 > 0.15 ? 3.35 : 3.95))) {
            boolean var17 = var1.isInWater();
            double var18 = Math.min(0.45, var1.getBbWidth() * 0.5);
            int var20 = (int)Math.ceil(var15 * 2.5);

            for (int var21 = 1; var21 < var20; var21++) {
               double var22 = (double)var21 / var20;
               double var24 = var5 + var13 * var22 + 4.0 * var22 * (1.0 - var22) * (!(var13 > 0.15) && !var17 ? 1.2 : 1.25);

               for (int var26 = -1; var26 <= 1; var26++) {
                  double var27 = var3 + var9 * var22 - var26 * var11 / var15 * var18;
                  double var29 = var7 + var11 * var22 + var26 * var9 / var15 * var18;
                  int var31 = (int)Math.floor(var24 + var1.getBbHeight() - 0.02);

                  for (int var32 = (int)Math.floor(var24); var32 <= var31; var32++) {
                     BlockPos var33 = BlockPos.containing(var27, var32, var29);
                     if (!free(var2, var33, var17)) {
                        return null;
                     }
                  }
               }

               BlockPos var34 = BlockPos.containing(var3 + var9 * var22, Math.min(var5, var5 + var13) - 0.1, var7 + var11 * var22);
               if (!present(var2, var34) || var2.getFluidState(var34).is(FluidTags.LAVA)) {
                  return null;
               }
            }

            return var0;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean dryRoute(ServerLevel var0, Path var1, BlockPos var2, double var3) {
      if (var1 != null && var2 != null && !var1.isDone() && var1.getNodeCount() != 0) {
         Node var5 = var1.getEndNode();
         if (var5 == null) {
            return false;
         }

         double var6 = var5.x - var2.getX();
         double var8 = var5.y - var2.getY();
         double var10 = var5.z - var2.getZ();
         if (var6 * var6 + 2.0 * var8 * var8 + var10 * var10 > var3) {
            return false;
         }

         int var12 = var1.getNextNodeIndex();

         for (int var13 = var1.getNodeCount(); var12 < var13; var12++) {
            BlockPos var14 = var1.getNodePos(var12);
            if (!present(var0, var14) || !var0.getFluidState(var14).isEmpty() || hazard(var0.getBlockState(var14))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private record WorldGrid(ServerLevel world) implements TrailMemory.Grid {
      @Override
      public boolean safe(TrailMemory.Cell var1) {
         return CompanionTrail.safeLanding(this.world, CompanionTrail.pos(var1), false);
      }

      @Override
      public boolean headClear(TrailMemory.Cell var1) {
         return CompanionTrail.free(this.world, CompanionTrail.pos(var1), false);
      }
   }
}
