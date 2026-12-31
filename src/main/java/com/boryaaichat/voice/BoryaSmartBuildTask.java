package com.boryaaichat.voice;

import com.boryaaichat.BoryaActionBridge;
import com.boryaaichat.BoryaAddonBridge;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.server.MinecraftServer;

public final class BoryaSmartBuildTask {
   private static final Map<UUID, BoryaSmartBuildTask.BuildJob> ACTIVE_JOBS = new ConcurrentHashMap<>();

   private BoryaSmartBuildTask() {
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         ACTIVE_JOBS.remove(var0.getUUID());
      }
   }

   public static void clearAll() {
      ACTIVE_JOBS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_JOBS.containsKey(var0.getUUID());
   }

   public static boolean isSmartBuildMode(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().toLowerCase(Locale.ROOT);
         return var1.contains("tower")
            || var1.contains("pillar")
            || var1.contains("столб")
            || var1.contains("башн")
            || var1.equals("up")
            || var1.contains("наверх")
            || var1.contains("stairs")
            || var1.contains("лестниц")
            || var1.contains("climb")
            || var1.contains("to_aim")
            || var1.contains("to_player")
            || var1.contains("bridge")
            || var1.contains("мост");
      } else {
         return false;
      }
   }

   public static String describeLongAimAndPortal(ServerLevel var0, BoryaEntity var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null) {
         StringBuilder var3 = new StringBuilder();

         try {
            if (var2.pick(36.0, 0.0F, false) instanceof BlockHitResult var5 && var5.getType() == Type.BLOCK) {
               BlockPos var6 = var5.getBlockPos();
               double var7 = Math.sqrt(var2.blockPosition().distSqr(var6));
               int var9 = var6.getY() - var1.blockPosition().getY();
               if (var7 > 7.2 || var9 >= 2 || isPortalBlock(var0.getBlockState(var6).getBlock())) {
                  String var10 = var0.getBlockState(var6).getBlock().getName().getString();
                  var3.append("Игрок указывает на «").append(var10).append("» (").append(Math.round(var7)).append("м");
                  if (var9 >= 2) {
                     var3.append(", выше тебя на +").append(var9).append("м");
                  } else if (var9 <= -3) {
                     var3.append(", ниже тебя на ").append(-var9).append("м");
                  }

                  var3.append("). ");
               }
            }
         } catch (Throwable var11) {
         }

         int var12 = var2.blockPosition().getY() - var1.blockPosition().getY();
         if (var12 >= 3) {
            var3.append("Игрок выше тебя на +").append(var12).append("м. ");
         } else if (var12 <= -3) {
            var3.append("Игрок ниже тебя на ").append(-var12).append("м. ");
         }

         BlockPos var13 = findNearbyPortal(var0, var1.blockPosition(), var2.blockPosition(), 26);
         if (var13 != null) {
            int var14 = (int)Math.round(Math.sqrt(var1.blockPosition().distSqr(var13)));
            int var16 = var13.getY() - var1.blockPosition().getY();
            Block var8 = var0.getBlockState(var13).getBlock();
            String var17 = var8 != Blocks.END_PORTAL && var8 != Blocks.END_GATEWAY ? "портал в Незер" : "Энд-портал";
            var3.append("Рядом ").append(var17).append(" (").append(var14).append("м");
            if (var16 >= 2) {
               var3.append(", выше на +").append(var16).append("м");
            }

            var3.append("). ");
         }

         int var15 = countBuildingBlocks(var1);
         var3.append("Блоков для стройки у тебя: ").append(var15).append(". ");
         return var3.toString();
      } else {
         return "";
      }
   }

   public static BlockPos findNearbyPortal(ServerLevel var0, BlockPos var1, BlockPos var2, int var3) {
      if (var0 != null && var1 != null) {
         int var4 = Math.max(4, Math.min(36, var3));
         int var5 = Math.max(var0.getMinY() + 1, var1.getY() - 16);
         int var6 = Math.min(var0.getMaxY() - 2, var1.getY() + 20);
         BlockPos var7 = null;
         double var8 = Double.MAX_VALUE;
         BlockPos var10 = var2 != null ? var2 : var1;

         for (int var11 = -var4; var11 <= var4; var11++) {
            for (int var12 = -var4; var12 <= var4; var12++) {
               if (var11 * var11 + var12 * var12 <= var4 * var4) {
                  int var13 = var1.getX() + var11;
                  int var14 = var1.getZ() + var12;
                  if (var0.hasChunkAt(new BlockPos(var13, var1.getY(), var14))) {
                     for (int var15 = var5; var15 <= var6; var15++) {
                        BlockPos var16 = new BlockPos(var13, var15, var14);
                        Block var17 = var0.getBlockState(var16).getBlock();
                        if (isPortalBlock(var17)) {
                           double var18 = var16.distSqr(var1) * 0.7 + var16.distSqr(var10) * 0.3;
                           if (var18 < var8) {
                              var8 = var18;
                              var7 = var16;
                           }
                        }
                     }
                  }
               }
            }
         }

         return var7;
      } else {
         return null;
      }
   }

   public static boolean isPortalBlock(Block var0) {
      return var0 == Blocks.NETHER_PORTAL || var0 == Blocks.END_PORTAL || var0 == Blocks.END_GATEWAY;
   }

   public static BoryaSmartBuildTask.StartStatus start(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var0.isAlive() && !var0.isSleeping()) {
         String var4 = var3 == null ? "tower" : var3.trim().toLowerCase(Locale.ROOT);
         boolean var5 = var4.contains("bridge") || var4.contains("мост");
         if (countBuildingBlocks(var0) <= 0) {
            String var15 = var3;
            return BoryaSmartOrders.tryAutoGatherThenBuild(var0, var1, var2, 8, () -> start(var0, var1, var2, var15))
               ? BoryaSmartBuildTask.StartStatus.STARTED
               : BoryaSmartBuildTask.StartStatus.NO_BLOCKS;
         }

         BlockPos var6 = var0.blockPosition();
         Direction var7 = var2.getDirection();
         BlockPos var8 = null;
         boolean var9 = false;
         if (var5) {
            if (var2.pick(24.0, 0.0F, false) instanceof BlockHitResult var11 && var11.getType() == Type.BLOCK) {
               BlockPos var12 = var11.getBlockPos();
               if (var12.distSqr(var6) <= 676.0 && Math.abs(var12.getY() - var6.getY()) <= 2) {
                  var8 = var12.above();
               }
            }

            if (var8 == null) {
               var8 = var6.relative(var7, 12);
            }
         } else {
            try {
               if (var2.pick(36.0, 0.0F, false) instanceof BlockHitResult var19 && var19.getType() == Type.BLOCK) {
                  BlockPos var20 = var19.getBlockPos();
                  if (var20.distSqr(var6) <= 1296.0 && var20.getY() >= var6.getY()) {
                     if (isPortalBlock(var1.getBlockState(var20).getBlock())) {
                        var8 = var20;
                        var9 = true;
                     } else {
                        BlockPos var13 = findNearbyPortal(var1, var20, var20, 4);
                        if (var13 != null && var13.getY() >= var6.getY() + 1) {
                           var8 = var13;
                           var9 = true;
                        } else {
                           var8 = var20.above();
                        }
                     }
                  }
               }
            } catch (Throwable var14) {
            }

            if (var8 == null && var2.blockPosition().getY() >= var6.getY() + 2 && var2.blockPosition().distSqr(var6) <= 1156.0) {
               var8 = var2.blockPosition();
            }

            if (var8 == null && var2.getXRot() < -18.0F) {
               BlockPos var17 = findNearbyPortal(var1, var6, var2.blockPosition(), 24);
               if (var17 != null && var17.getY() >= var6.getY() + 2) {
                  var8 = var17;
                  var9 = true;
               }
            }

            if (var8 == null) {
               var8 = var6.above(6);
            }

            int var18 = Math.min(Math.min(var8.getY(), var6.getY() + 20), var1.getMaxY() - 3);
            if (var18 <= var6.getY()) {
               var18 = Math.min(var6.getY() + 5, var1.getMaxY() - 3);
            }

            var8 = new BlockPos(var8.getX(), var18, var8.getZ());
         }

         return startJob(var0, var1, var2, var8, var5, var7, var9);
      } else {
         return BoryaSmartBuildTask.StartStatus.FAILED;
      }
   }

   public static BoryaSmartBuildTask.StartStatus startToPos(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BlockPos var3, boolean var4) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || !var0.isAlive() || var0.isSleeping()) {
         return BoryaSmartBuildTask.StartStatus.FAILED;
      } else if (countBuildingBlocks(var0) > 0) {
         BlockPos var5 = var0.blockPosition();
         int var6 = Math.min(Math.min(var3.getY(), var5.getY() + 20), var1.getMaxY() - 3);
         BlockPos var7 = new BlockPos(var3.getX(), var6, var3.getZ());
         return startJob(var0, var1, var2, var7, false, var2.getDirection(), var4);
      } else {
         return BoryaSmartOrders.tryAutoGatherThenBuild(var0, var1, var2, 8, () -> startToPos(var0, var1, var2, var3, var4))
            ? BoryaSmartBuildTask.StartStatus.STARTED
            : BoryaSmartBuildTask.StartStatus.NO_BLOCKS;
      }
   }

   private static BoryaSmartBuildTask.StartStatus startJob(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BlockPos var3, boolean var4, Direction var5, boolean var6
   ) {
      try {
         var0.getNavigation().stop();
         if (var0.tasks() != null) {
            var0.tasks().прервать(var0, "команда");
         }
      } catch (Throwable var8) {
      }

      BoryaSmartBuildTask.BuildJob var7 = new BoryaSmartBuildTask.BuildJob(var1, var2.getUUID(), var3, var4, var5, var6, var1.getGameTime());
      ACTIVE_JOBS.put(var0.getUUID(), var7);
      facePos(var0, var3);
      return BoryaSmartBuildTask.StartStatus.STARTED;
   }

   public static void tickAll(MinecraftServer var0) {
      if (!ACTIVE_JOBS.isEmpty() && var0 != null) {
         Iterator var1 = ACTIVE_JOBS.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            BoryaSmartBuildTask.BuildJob var3 = (BoryaSmartBuildTask.BuildJob)var2.getValue();
            if (var3 != null && var3.level != null) {
               long var4 = var3.level.getGameTime();
               if (var4 <= var3.untilTick && var3.placedBlocks < 48) {
                  if (!(
                     var3.level.getEntity((UUID)var2.getKey()) instanceof BoryaEntity var7
                        && var7.isAlive()
                        && !var7.isSleeping()
                        && var7.level() == var3.level
                        && var7.getTarget() == null
                  )) {
                     var1.remove();
                  } else if (var4 >= var3.nextStepTick) {
                     var3.nextStepTick = var4 + 5L;
                     boolean var8 = var3.isBridge ? stepBridge(var7, var3) : stepTower(var7, var3);
                     if (!var8) {
                        var1.remove();
                     }
                  }
               } else {
                  var1.remove();
               }
            } else {
               var1.remove();
            }
         }
      }
   }

   private static boolean stepBridge(BoryaEntity var0, BoryaSmartBuildTask.BuildJob var1) {
      ServerLevel var2 = var1.level;
      if (var1.bridgeSteps >= 14) {
         return false;
      }

      BlockPos var3 = var0.blockPosition();
      BlockPos var4 = var3.relative(var1.bridgeDir);
      if (isPassable(var2, var4) && isPassable(var2, var4.above())) {
         BlockPos var5 = var4.below();
         boolean var6 = false;
         if (isReplaceableForBuild(var2, var5)) {
            if (!placeBlockFromBag(var2, var0, var5)) {
               return false;
            }

            var1.placedBlocks++;
            var6 = true;
         } else if (var1.bridgeSteps >= 3 && !var2.getBlockState(var5).getCollisionShape(var2, var5).isEmpty()) {
            moveSmoothly(var0, var4, var1.bridgeDir.getStepX() * 0.14, 0.04, var1.bridgeDir.getStepZ() * 0.14);
            BoryaSmartOrders.reportToPlayer(var0, var2, var1.playerId, "Мост готов!");
            return false;
         }

         var1.bridgeSteps++;
         facePos(var0, var4);
         moveSmoothly(var0, var4, var1.bridgeDir.getStepX() * 0.15, var6 ? 0.08 : 0.04, var1.bridgeDir.getStepZ() * 0.15);
         return true;
      } else {
         return false;
      }
   }

   private static boolean stepTower(BoryaEntity var0, BoryaSmartBuildTask.BuildJob var1) {
      ServerLevel var2 = var1.level;
      BlockPos var3 = var0.blockPosition();
      int var4 = var1.targetPos.getX() - var3.getX();
      int var5 = var1.targetPos.getZ() - var3.getZ();
      int var6 = var1.targetPos.getY() - var3.getY();
      int var7 = var4 * var4 + var5 * var5;
      facePos(var0, var1.targetPos);
      if (var6 <= 1 && var7 <= 4) {
         if (var1.enterPortalOnArrival) {
            triggerPortalEntry(var0, var2, var1.playerId);
         } else if (var1.placedBlocks > 0) {
            BoryaSmartOrders.reportToPlayer(var0, var2, var1.playerId, "Достроился наверх!");
         }

         return false;
      } else {
         if (var6 > 0 && var7 > 16 && var1.approachTicks < 30) {
            boolean var8 = var1.lastPos == null || !var1.lastPos.equals(var3);
            var1.lastPos = var3;
            var1.approachTicks += 5;
            if (var8 || var1.approachTicks <= 10) {
               var0.getNavigation().moveTo(var1.targetPos.getX() + 0.5, var3.getY(), var1.targetPos.getZ() + 0.5, 1.25);
               return true;
            }
         }

         int var14 = 0;
         int var9 = 0;
         if (Math.abs(var4) >= Math.abs(var5) && var4 != 0) {
            var14 = Integer.signum(var4);
         } else if (var5 != 0) {
            var9 = Integer.signum(var5);
         }

         if (var6 > 0) {
            var0.getNavigation().stop();
            if (var7 >= 4 && (var14 != 0 || var9 != 0)) {
               BlockPos var15 = var3.offset(var14, 0, var9);
               BlockPos var17 = var15.above();
               if (isPassable(var2, var3.above(2)) && isPassable(var2, var17) && isPassable(var2, var17.above())) {
                  if (isReplaceableForBuild(var2, var15)) {
                     if (!placeBlockFromBag(var2, var0, var15)) {
                        return false;
                     }

                     var1.placedBlocks++;
                  }

                  if (!var2.getBlockState(var15).getCollisionShape(var2, var15).isEmpty()) {
                     moveSmoothly(var0, var17, var14 * 0.14, 0.24, var9 * 0.14);
                     var1.stuckSteps = 0;
                     return true;
                  }
               }
            }

            BlockPos var16 = var3.above(2);
            if (!isPassable(var2, var16)) {
               BlockPos var18 = findOpenSideStep(var2, var3, var14, var9);
               if (var18 != null) {
                  if (isReplaceableForBuild(var2, var18.below()) && placeBlockFromBag(var2, var0, var18.below())) {
                     var1.placedBlocks++;
                  }

                  moveSmoothly(var0, var18, 0.0, 0.08, 0.0);
                  return true;
               } else {
                  return false;
               }
            } else {
               if (!isPassable(var2, var3.above())) {
                  return false;
               }

               if (!placeBlockFromBag(var2, var0, var3)) {
                  return false;
               }

               var1.placedBlocks++;
               moveSmoothly(var0, var3.above(), 0.0, 0.22, 0.0);
               var1.stuckSteps = 0;
               return true;
            }
         } else if (var14 == 0 && var9 == 0) {
            if (var1.enterPortalOnArrival) {
               triggerPortalEntry(var0, var2, var1.playerId);
            }

            return false;
         } else {
            BlockPos var10 = var3.offset(var14, 0, var9);
            if (isPortalBlock(var2.getBlockState(var10).getBlock()) || isPortalBlock(var2.getBlockState(var10.above()).getBlock())) {
               moveSmoothly(var0, var10, var14 * 0.16, 0.08, var9 * 0.16);
               triggerPortalEntry(var0, var2, var1.playerId);
               return false;
            }

            if (isPassable(var2, var10) && isPassable(var2, var10.above())) {
               if (isReplaceableForBuild(var2, var10.below())) {
                  if (!placeBlockFromBag(var2, var0, var10.below())) {
                     return false;
                  }

                  var1.placedBlocks++;
               }

               moveSmoothly(var0, var10, var14 * 0.15, 0.06, var9 * 0.15);
               var1.stuckSteps = 0;
               return true;
            } else {
               if (isPassable(var2, var10.above()) && isPassable(var2, var10.above(2))) {
                  moveSmoothly(var0, var10.above(), var14 * 0.14, 0.24, var9 * 0.14);
                  var1.stuckSteps = 0;
                  return true;
               }

               int var11 = var14 == 0 && var4 != 0 ? Integer.signum(var4) : 0;
               int var12 = var9 == 0 && var5 != 0 ? Integer.signum(var5) : 0;
               if (var11 != 0 || var12 != 0) {
                  BlockPos var13 = var3.offset(var11, 0, var12);
                  if (isPassable(var2, var13) && isPassable(var2, var13.above())) {
                     if (isReplaceableForBuild(var2, var13.below())) {
                        if (!placeBlockFromBag(var2, var0, var13.below())) {
                           return false;
                        }

                        var1.placedBlocks++;
                     }

                     moveSmoothly(var0, var13, var11 * 0.15, 0.06, var12 * 0.15);
                     var1.stuckSteps = 0;
                     return true;
                  }
               }

               var1.stuckSteps++;
               var0.getNavigation().moveTo(var1.targetPos.getX() + 0.5, var1.targetPos.getY(), var1.targetPos.getZ() + 0.5, 1.25);
               if (var1.stuckSteps >= 4) {
                  if (var1.enterPortalOnArrival) {
                     triggerPortalEntry(var0, var2, var1.playerId);
                  }

                  return false;
               } else {
                  return true;
               }
            }
         }
      }
   }

   private static BlockPos findOpenSideStep(ServerLevel var0, BlockPos var1, int var2, int var3) {
      int[][] var4 = new int[][]{{var2, var3}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};

      for (int[] var8 : var4) {
         if (var8[0] != 0 || var8[1] != 0) {
            BlockPos var9 = var1.offset(var8[0], 0, var8[1]);
            if (isPassable(var0, var9) && isPassable(var0, var9.above()) && isPassable(var0, var9.above(2))) {
               return var9;
            }
         }
      }

      return null;
   }

   private static void triggerPortalEntry(BoryaEntity var0, ServerLevel var1, UUID var2) {
      try {
         ServerPlayer var3 = var2 != null ? var1.getServer().getPlayerList().getPlayer(var2) : null;
         if (var3 != null && BoryaActionBridge.hasAddon()) {
            BoryaAddonBridge.executeAction(var0, var1, var3, "portal", "", null);
         }
      } catch (Throwable var4) {
      }
   }

   private static void moveSmoothly(BoryaEntity var0, BlockPos var1, double var2, double var4, double var6) {
      var0.fallDistance = 0.0F;
      var0.setPos(var1.getX() + 0.5, var1.getY() + 0.04, var1.getZ() + 0.5);
      var0.setDeltaMovement(var2, var4, var6);
      var0.hurtMarked = true;
   }

   private static void facePos(BoryaEntity var0, BlockPos var1) {
      try {
         Vec3 var2 = Vec3.atCenterOf(var1);
         var0.getLookControl().setLookAt(var2.x, var2.y, var2.z, 60.0F, 60.0F);
      } catch (Throwable var3) {
      }
   }

   private static boolean isPassable(ServerLevel var0, BlockPos var1) {
      if (var1.getY() >= var0.getMinY() + 1 && var1.getY() < var0.getMaxY() - 1) {
         BlockState var2 = var0.getBlockState(var1);
         return var2.getCollisionShape(var0, var1).isEmpty() && var2.getFluidState().isEmpty();
      } else {
         return false;
      }
   }

   private static boolean isReplaceableForBuild(ServerLevel var0, BlockPos var1) {
      if (var1.getY() >= var0.getMinY() + 1 && var1.getY() < var0.getMaxY() - 1) {
         BlockState var2 = var0.getBlockState(var1);
         if (isPortalBlock(var2.getBlock())) {
            return false;
         } else if (!var2.isAir() && !var2.canBeReplaced()) {
            Block var3 = var2.getBlock();
            return var3 != Blocks.WITHER_ROSE
               && (
                  var2.is(Blocks.PINK_PETALS)
                     || var2.is(BlockTags.FLOWERS)
                     || var2.is(Blocks.MOSS_CARPET)
                     || var2.is(Blocks.DEAD_BUSH)
                     || var2.is(Blocks.SNOW)
               );
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static int countBuildingBlocks(BoryaEntity var0) {
      if (var0 == null) {
         return 0;
      }

      int var1 = 0;
      if (isSafeBuildingBlockStack(var0.getMainHandItem())) {
         var1 += var0.getMainHandItem().getCount();
      }

      if (isSafeBuildingBlockStack(var0.getOffhandItem())) {
         var1 += var0.getOffhandItem().getCount();
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.getContainerSize());

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = var2.getItem(var4);
            if (isSafeBuildingBlockStack(var5)) {
               var1 += var5.getCount();
            }
         }
      }

      return var1;
   }

   private static boolean placeBlockFromBag(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      if (!isReplaceableForBuild(var0, var2)) {
         return false;
      }

      ItemStack var3 = findAndConsumeBuildingBlock(var1);
      if (!var3.isEmpty() && var3.getItem() instanceof BlockItem var4) {
         BlockState var8 = var0.getBlockState(var2);
         if (!var8.isAir()) {
            var0.destroyBlock(var2, true, var1);
         }

         BlockState var6 = var4.getBlock().defaultBlockState();
         if (!var0.setBlock(var2, var6, 3)) {
            return false;
         }

         var1.swing(InteractionHand.MAIN_HAND);
         SoundType var7 = var6.getSoundType();
         var0.playSound(null, var2, var7.getPlaceSound(), SoundSource.BLOCKS, (var7.getVolume() + 1.0F) / 2.0F, var7.getPitch() * 0.85F);
         return true;
      } else {
         return false;
      }
   }

   private static ItemStack findAndConsumeBuildingBlock(BoryaEntity var0) {
      ItemStack var1 = takeFromInventory(var0, false);
      return !var1.isEmpty() ? var1 : takeFromInventory(var0, true);
   }

   private static ItemStack takeFromInventory(BoryaEntity var0, boolean var1) {
      Container var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.getContainerSize());

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = var2.getItem(var4);
            if (matchesBuildingBlock(var5, var1)) {
               ItemStack var6 = var5.copyWithCount(1);
               var5.shrink(1);
               if (var5.isEmpty()) {
                  var2.setItem(var4, ItemStack.EMPTY);
               }

               var2.setChanged();
               return var6;
            }
         }
      }

      ItemStack var7 = var0.getMainHandItem();
      if (matchesBuildingBlock(var7, var1)) {
         ItemStack var9 = var7.copyWithCount(1);
         var7.shrink(1);
         return var9;
      } else {
         ItemStack var8 = var0.getOffhandItem();
         if (matchesBuildingBlock(var8, var1)) {
            ItemStack var10 = var8.copyWithCount(1);
            var8.shrink(1);
            return var10;
         } else {
            return ItemStack.EMPTY;
         }
      }
   }

   private static boolean isSafeBuildingBlockStack(ItemStack var0) {
      return matchesBuildingBlock(var0, true);
   }

   private static boolean matchesBuildingBlock(ItemStack var0, boolean var1) {
      if (var0 != null && !var0.isEmpty() && var0.getItem() instanceof BlockItem var2) {
         Block var6 = var2.getBlock();
         if (var6 != Blocks.AIR
            && var6 != Blocks.TNT
            && var6 != Blocks.CRAFTING_TABLE
            && var6 != Blocks.FURNACE
            && var6 != Blocks.BLAST_FURNACE
            && var6 != Blocks.SMOKER
            && var6 != Blocks.CHEST
            && var6 != Blocks.TRAPPED_CHEST
            && var6 != Blocks.ENDER_CHEST
            && var6 != Blocks.BARREL
            && var6 != Blocks.ANVIL
            && var6 != Blocks.ENCHANTING_TABLE
            && var6 != Blocks.SPAWNER
            && var6 != Blocks.MAGMA_BLOCK
            && var6 != Blocks.CACTUS
            && var6 != Blocks.CAMPFIRE
            && var6 != Blocks.SOUL_CAMPFIRE) {
            String var4 = BuiltInRegistries.BLOCK.getKey(var6).getPath().toLowerCase(Locale.ROOT);
            if (var4.contains("bed")
               || var4.contains("shulker")
               || var4.contains("door")
               || var4.contains("trapdoor")
               || var4.contains("fence")
               || var4.contains("slab")
               || var4.contains("stairs")
               || var4.contains("button")
               || var4.contains("plate")
               || var4.contains("sign")
               || var4.contains("banner")
               || var4.contains("torch")
               || var4.contains("sapling")
               || var4.contains("flower")
               || var4.contains("carpet")
               || var4.contains("glass_pane")
               || var4.contains("ore")
               || var4.contains("diamond_block")
               || var4.contains("emerald_block")
               || var4.contains("netherite_block")
               || var4.contains("ancient_debris")
               || var4.contains("beacon")) {
               return false;
            }

            if (!var1 && var6 instanceof FallingBlock) {
               return false;
            }

            BlockState var5 = var6.defaultBlockState();
            return var5.isSolid() && !var5.hasBlockEntity();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static final class BuildJob {
      final ServerLevel level;
      final UUID playerId;
      final BlockPos targetPos;
      final boolean isBridge;
      final Direction bridgeDir;
      final boolean enterPortalOnArrival;
      final long untilTick;
      long nextStepTick;
      int placedBlocks;
      int approachTicks;
      int stuckSteps;
      int bridgeSteps;
      BlockPos lastPos;

      BuildJob(ServerLevel var1, UUID var2, BlockPos var3, boolean var4, Direction var5, boolean var6, long var7) {
         this.level = var1;
         this.playerId = var2;
         this.targetPos = var3;
         this.isBridge = var4;
         this.bridgeDir = var5;
         this.enterPortalOnArrival = var6;
         this.untilTick = var7 + 360L;
         this.nextStepTick = var7 + 2L;
      }
   }

   public enum StartStatus {
      STARTED,
      NO_BLOCKS,
      FAILED;
   }
}
