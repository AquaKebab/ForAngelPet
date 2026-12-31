package com.boryaaddon.ai;

import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup;

public final class CrystalRoute {
   private static final Map<BoryaEntity, CrystalRoute.Route> routes = new WeakHashMap<>();

   private CrystalRoute() {
   }

   public static boolean isBowActive(BoryaEntity var0) {
      CrystalRoute.Route var1 = routes.get(var0);
      return var1 != null && var0 != null && var0.level() != null && var0.level().getGameTime() <= var1.bowHoldUntil;
   }

   private static boolean clear(ServerLevel var0, BlockPos var1) {
      return var0.getBlockState(var1).getCollisionShape(var0, var1).isEmpty() && var0.getBlockState(var1).getFluidState().isEmpty();
   }

   private static boolean solid(ServerLevel var0, BlockPos var1) {
      return var0.getBlockState(var1).isRedstoneConductor(var0, var1);
   }

   private static boolean walkable(ServerLevel var0, BlockPos var1) {
      return solid(var0, var1.below()) && clear(var0, var1) && clear(var0, var1.above());
   }

   private static Path pathToTop(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      HashSet var3 = new HashSet();

      for (int var4 = -3; var4 <= 3; var4++) {
         for (int var5 = -3; var5 <= 3; var5++) {
            if (var4 * var4 + var5 * var5 <= 10 && (var4 != 0 || var5 != 0)) {
               for (int var6 = -1; var6 <= 1; var6++) {
                  BlockPos var7 = var2.offset(var4, var6, var5);
                  if (walkable(var1, var7)) {
                     var3.add(var7);
                  }
               }
            }
         }
      }

      if (var3.isEmpty()) {
         return null;
      }

      Path var8 = var0.getNavigation().createPath(var3, 0);
      return var8 != null && var8.canReach() ? var8 : null;
   }

   static int[] nextStep(int var0, int var1, int var2) {
      int var3 = Math.abs(var0);
      int var4 = Math.abs(var2);
      if (var3 + var4 == 0) {
         return null;
      }

      int var5 = var1 < -1 ? -1 : (var1 > 1 ? 1 : 0);
      return new int[]{var3 >= var4 ? Integer.signum(var0) : 0, var5, var4 > var3 ? Integer.signum(var2) : 0};
   }

   private static boolean putSupport(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      if (solid(var1, var2)) {
         return true;
      }

      if (!var1.getBlockState(var2).isAir()) {
         return false;
      }

      for (int var3 = -1; var3 < var0.bag().getContainerSize(); var3++) {
         ItemStack var4 = var3 < 0 ? var0.getMainHandItem() : var0.bag().getItem(var3);
         if (BoryaSmartBrain.isValidBuildingBlockStack(var4)) {
            Block var5 = ((BlockItem)var4.getItem()).getBlock();
            if (!(var5 instanceof FallingBlock)) {
               BlockState var6 = var5.defaultBlockState();
               if (var6.isRedstoneConductor(var1, var2) && var6.canSurvive(var1, var2)) {
                  if (!var1.setBlock(var2, var6, 3)) {
                     return false;
                  }

                  var4.shrink(1);
                  var0.bag().setChanged();
                  BoryaSmartBrain.forceVisibleSwing(var0, var1, false);
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean advanceBridge(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockPos var3, CrystalRoute.Route var4, long var5) {
      int var7 = var3.getX() - var2.getX();
      int var8 = var3.getZ() - var2.getZ();
      int var9 = var3.getY() - var2.getY();
      if (var2.getY() < 72 || Math.max(Math.abs(var7), Math.abs(var8)) <= 3 || !solid(var1, var2.below())) {
         return false;
      }

      if (!var0.onGround()) {
         return var4.step != null;
      }

      if (var4.step != null && !var4.step.equals(var2) && var5 - var4.changedAt < 30L && walkable(var1, var4.step)) {
         if (var5 >= var4.moveAt) {
            var4.moveAt = var5 + 6L;
            return var0.getNavigation().moveTo(var4.step.getX() + 0.5, var4.step.getY(), var4.step.getZ() + 0.5, 1.05);
         } else {
            return true;
         }
      } else {
         if (var4.step != null && !var4.step.equals(var2)) {
            var4.step = null;
            return false;
         }

         if (var5 < var4.moveAt) {
            return true;
         }

         var4.moveAt = var5 + 5L;
         int[] var10 = nextStep(var7, var9, var8);
         BlockPos var11 = var2.offset(var10[0], 0, var10[2]);
         BlockPos[] var12 = new BlockPos[]{var11.offset(0, var10[1], 0), var11, var11.above(), var11.below()};
         BlockPos var13 = null;

         for (BlockPos var17 : var12) {
            if (walkable(var1, var17)) {
               var13 = var17;
               break;
            }
         }

         if (var13 == null) {
            var13 = var12[0];
            if (!clear(var1, var13) || !clear(var1, var13.above())) {
               return false;
            }

            BlockPos var18 = var13.below();
            BlockPos var19 = var10[1] > 0 ? var11.below() : var2.below().below();
            if (var10[1] != 0 && !solid(var1, var19)) {
               if (!putSupport(var0, var1, var19)) {
                  return false;
               }

               return true;
            }

            if (!putSupport(var0, var1, var18)) {
               return false;
            }
         }

         if (!walkable(var1, var13)) {
            return false;
         }

         var4.step = var13;
         return var0.getNavigation().moveTo(var13.getX() + 0.5, var13.getY(), var13.getZ() + 0.5, 1.05);
      }
   }

   private static boolean hasIronCage(ServerLevel var0, BlockPos var1) {
      for (int var2 = -2; var2 <= 2; var2++) {
         for (int var3 = -1; var3 <= 2; var3++) {
            for (int var4 = -2; var4 <= 2; var4++) {
               if (var0.getBlockState(var1.offset(var2, var3, var4)).is(Blocks.BLACK_CONCRETE_POWDER)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean isArrow(ItemStack var0) {
      return var0 != null
         && !var0.isEmpty()
         && (var0.is(Items.ARROW) || var0.is(Items.TIPPED_ARROW) || var0.is(Items.SPLASH_POTION));
   }

   private static ItemStack findArrowStack(BoryaEntity var0) {
      if (isArrow(var0.getOffhandItem())) {
         return var0.getOffhandItem();
      }

      Container var1 = var0.bag();
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
            ItemStack var3 = var1.getItem(var2);
            if (isArrow(var3)) {
               return var3;
            }
         }
      }

      return ItemStack.EMPTY;
   }

   private static boolean ensureBowEquipped(BoryaEntity var0) {
      ItemStack var1 = var0.getMainHandItem();
      if (var1 != null && !var1.isEmpty() && var1.is(Items.BOW)) {
         return true;
      }

      Container var2 = var0.bag();
      if (var2 == null) {
         return false;
      }

      for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (var4 != null && !var4.isEmpty() && var4.is(Items.BOW)) {
            var2.setItem(var3, var1 == null ? ItemStack.EMPTY : var1);
            var0.setItemInHand(InteractionHand.MAIN_HAND, var4);
            return true;
         }
      }

      return false;
   }

   private static boolean tryShootCrystalWithBow(BoryaEntity var0, ServerLevel var1, EndCrystal var2, CrystalRoute.Route var3, long var4) {
      double var6 = var0.distanceToSqr(var2);
      if (var6 < 20.25 || var6 > 2304.0) {
         return false;
      }

      if (var0.hasLineOfSight(var2) && !hasIronCage(var1, var2.blockPosition())) {
         ItemStack var8 = findArrowStack(var0);
         if (!var8.isEmpty() && ensureBowEquipped(var0)) {
            var3.bowHoldUntil = var4 + 30L;
            var0.getNavigation().stop();
            PortalAndDimensionHelper.facePointSmoothly(var0, var2.getEyePosition());
            if (var4 < var3.bowShotAt) {
               return true;
            }

            var3.bowShotAt = var4 + 24L;
            ItemStack var9 = var0.getMainHandItem();
            ItemStack var10 = new ItemStack(var8.getItem(), 1);
            AbstractArrow var11 = ProjectileUtil.getMobArrow(var0, var10, 1.0F, var9);
            var11.pickup = Pickup.ALLOWED;
            double var12 = var2.getX() - var0.getX();
            double var14 = var2.getZ() - var0.getZ();
            double var16 = Math.max(0.01, Math.hypot(var12, var14));
            var11.snapTo(var0.getX() + var12 / var16 * 0.5, var0.getEyeY() - 0.15, var0.getZ() + var14 / var16 * 0.5);
            double var18 = var16 / 2.75;
            double var20 = var2.getY() + 1.0 - var11.getY() + 0.024 * var18 * var18;
            var11.shoot(var12, var20, var14, 2.9F, 0.2F);
            var1.addFreshEntity(var11);
            var0.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (var0.getRandom().nextFloat() * 0.4F + 0.8F));
            var0.swing(InteractionHand.MAIN_HAND);
            var8.shrink(1);
            if (var0.bag() != null) {
               var0.bag().setChanged();
            }

            var9.hurtAndBreak(1, var0, EquipmentSlot.MAINHAND);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1, EndCrystal var2, long var3) {
      if (var2.isAlive() && !BoryaCombatHelper.isIncapacitated(var0)) {
         if (!DragonCrystalChainHelper.isCrystalTemporarilySkipped(var2.getUUID(), var3)) {
            CrystalRoute.Route var5 = routes.computeIfAbsent(var0, var0x -> new CrystalRoute.Route());
            BlockPos var6 = var0.blockPosition();
            BlockPos var7 = var2.blockPosition();
            boolean var8 = !var2.getUUID().equals(var5.target);
            if (var8) {
               var5.target = var2.getUUID();
               var5.searchAt = var3;
               var5.moveAt = var3;
               var5.path = null;
               var5.step = null;
               var5.last = var6;
               var5.changedAt = var3;
               var0.getNavigation().stop();
            }

            if (!var6.equals(var5.last)) {
               var5.last = var6;
               var5.changedAt = var3;
            }

            if (Math.abs(var0.getY() - var2.getY()) <= 2.5
               && Math.hypot(var0.getX() - var2.getX(), var0.getZ() - var2.getZ()) <= 3.75) {
               DragonCrystalChainHelper.tickCrystalPillarChain(var0, var1, var2, var3);
            } else if (!tryShootCrystalWithBow(var0, var1, var2, var5, var3)) {
               if (var5.path == null || var0.getNavigation().getPath() != var5.path || var5.path.isDone() || var3 - var5.changedAt >= 40L) {
                  var5.path = null;
                  if (var3 >= var5.searchAt) {
                     var5.searchAt = var3 + 32L;
                     Path var9 = pathToTop(var0, var1, var7);
                     if (var9 != null && !var9.isDone() && var0.getNavigation().moveTo(var9, 1.2)) {
                        var5.path = var0.getNavigation().getPath();
                        var5.step = null;
                        var5.changedAt = var3;
                        return;
                     }
                  }

                  if (!advanceBridge(var0, var1, var6, var7, var5, var3)) {
                     DragonCrystalChainHelper.tickCrystalPillarChain(var0, var1, var2, var3);
                  }
               }
            }
         }
      }
   }

   private static final class Route {
      UUID target;
      long searchAt;
      long moveAt;
      long changedAt;
      long bowShotAt;
      long bowHoldUntil;
      BlockPos last;
      BlockPos step;
      Path path;
   }
}
