package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.meter.Meter;
import net.donila.friend.task.Task;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.MinecraftServer;

public final class BoryaBugfixes281Helper {
   private static final Random RNG = new Random();
   private static final Map<BoryaBed, Long> BED_SUPPRESS_UNTIL = Collections.synchronizedMap(new WeakHashMap<>());
   private static final Map<String, Long> LEVEL_BED_SUPPRESS_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBugfixes281Helper.IdleWatch> IDLE_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SPECIAL_EAT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAKE_BITE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_BED_BOUNCE_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> BED_BOUNCE_STREAK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAMPFIRE_LEAP_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_ORE_CALLOUT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_ORE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> LAST_EMPTY_ORE_SCAN_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_MOB_CALLOUT_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_CAKE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> CACHED_CAKE_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_ANNOUNCED_ORE_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> LAST_ANNOUNCED_MOB_ID = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> FOLLOW_STUCK_CHECKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Vec3> FOLLOW_LAST_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaBugfixes281Helper.HopWatch> HOP_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ANTI_HOP_SUPPRESS_UNTIL = new ConcurrentHashMap<>();
   private static final MutableBlockPos SCRATCH_POS = new MutableBlockPos();
   private static final MutableBlockPos SCRATCH_POS_2 = new MutableBlockPos();

   private BoryaBugfixes281Helper() {
   }

   public static void clearAll() {
      BED_SUPPRESS_UNTIL.clear();
      LEVEL_BED_SUPPRESS_UNTIL.clear();
      IDLE_WATCH.clear();
      NEXT_SPECIAL_EAT_TICK.clear();
      NEXT_CAKE_BITE_TICK.clear();
      NEXT_BED_BOUNCE_TICK.clear();
      BED_BOUNCE_STREAK.clear();
      NEXT_CAMPFIRE_LEAP_TICK.clear();
      NEXT_ORE_CALLOUT_TICK.clear();
      NEXT_ORE_SCAN_TICK.clear();
      LAST_EMPTY_ORE_SCAN_POS.clear();
      NEXT_MOB_CALLOUT_TICK.clear();
      NEXT_CAKE_SCAN_TICK.clear();
      CACHED_CAKE_POS.clear();
      LAST_ANNOUNCED_ORE_POS.clear();
      LAST_ANNOUNCED_MOB_ID.clear();
      FOLLOW_STUCK_CHECKS.clear();
      FOLLOW_LAST_POS.clear();
      HOP_WATCH.clear();
      ANTI_HOP_SUPPRESS_UNTIL.clear();
   }

   public static boolean canSeeOutsideSky(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.dimensionType().comp_642()) {
         BlockPos var2 = var1.above();
         if (hasDirectOpenSky(var0, var2)) {
            return true;
         }

         for (Direction var4 : Plane.HORIZONTAL) {
            MutableBlockPos var5 = var2.mutable();

            for (int var6 = 1; var6 <= 5; var6++) {
               var5.move(var4);
               if (!var0.isLoaded(var5)) {
                  break;
               }

               BlockState var7 = var0.getBlockState(var5);
               if (isOpaqueBlocker(var0, var5, var7)) {
                  break;
               }

               if (hasDirectOpenSky(var0, var5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean hasDirectOpenSky(ServerLevel var0, BlockPos var1) {
      if (!var0.canSeeSky(var1) && var0.getBrightness(LightLayer.SKY, var1) < 12) {
         return false;
      }

      int var2 = Math.min(var0.getMaxY() - 1, var1.getY() + 32);
      MutableBlockPos var3 = var1.mutable();

      for (int var4 = var1.getY(); var4 <= var2; var4++) {
         var3.setY(var4);
         BlockState var5 = var0.getBlockState(var3);
         if (isOpaqueBlocker(var0, var3, var5)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isOpaqueBlocker(ServerLevel var0, BlockPos var1, BlockState var2) {
      return var2 != null && !var2.isAir() && var2.canOcclude() && var2.getLightBlock(var0, var1) >= 15;
   }

   public static boolean isBedAutoClaimSuppressed(BoryaBed var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = BED_SUPPRESS_UNTIL.get(var0);
      return var3 != null && var1 < var3;
   }

   public static boolean isAnyBedAutoClaimSuppressed(ServerLevel var0) {
      if (var0 == null) {
         return false;
      }

      Long var1 = LEVEL_BED_SUPPRESS_UNTIL.get(var0.dimension().identifier().toString());
      return var1 != null && var0.getGameTime() < var1;
   }

   public static void clearBedAutoClaimSuppression(BoryaBed var0, ServerLevel var1) {
      if (var0 != null) {
         BED_SUPPRESS_UNTIL.remove(var0);
      }

      if (var1 != null) {
         LEVEL_BED_SUPPRESS_UNTIL.remove(var1.dimension().identifier().toString());
      }
   }

   public static void onPlayerBrokeBlock(Level var0, Player var1, BlockPos var2, BlockState var3) {
      if (var0 instanceof ServerLevel var4 && var3 != null && var3.getBlock() instanceof BedBlock) {
         long var5 = var4.getGameTime();

         for (BoryaEntity var8 : CoreBugFixHooks.getAllLiveBoryas()) {
            if (var8 != null && var8.isAlive() && var8.level() == var4 && var8.кровать() != null) {
               BoryaBed var9 = var8.кровать();
               BlockPos var10 = var9.где();
               if (var10 != null && var10.distSqr(var2) <= 4.5) {
                  BED_SUPPRESS_UNTIL.put(var9, var5 + 24000L);
                  LEVEL_BED_SUPPRESS_UNTIL.put(var4.dimension().identifier().toString(), var5 + 24000L);

                  try {
                     var9.нетНаМесте(var8);
                  } catch (Throwable var12) {
                  }
               }
            }
         }
      }
   }

   public static void hopOffCampfire(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && !var0.isPassenger()) {
         BlockPos var2 = var0.blockPosition();
         BlockState var3 = var1.getBlockState(var2);
         BlockState var4 = var1.getBlockState(var2.below());
         if (var3.getBlock() instanceof CampfireBlock || var4.getBlock() instanceof CampfireBlock) {
            BlockPos var5 = findSafeAdjacentGround(var1, var2, 3);
            if (var5 != null) {
               Vec3 var6 = Vec3.atCenterOf(var5).subtract(var0.position());
               double var7 = Math.hypot(var6.x, var6.z);
               if (var7 > 0.05) {
                  var0.setDeltaMovement(var6.x / var7 * 0.34, 0.32, var6.z / var7 * 0.34);
                  var0.hurtMarked = true;
               }

               var0.getNavigation().moveTo(var5.getX() + 0.5, var5.getY(), var5.getZ() + 0.5, 1.2);
            }
         }
      }
   }

   public static void tickFastMovementFixes(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null
         && var1 != null
         && var0.isAlive()
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.isSleeping()
         && !var0.isPassenger()
         && !var0.isFallFlying()) {
         long var2 = var1.getGameTime();
         UUID var4 = var0.getUUID();
         BlockPos var5 = var0.blockPosition();
         BlockState var6 = var1.getBlockState(var5);
         BlockState var7 = var1.getBlockState(var5.below());
         if (!isLitCampfire(var6) && !isLitCampfire(var7)) {
            if (var0.onGround() && var2 >= NEXT_CAMPFIRE_LEAP_TICK.getOrDefault(var4, 0L)) {
               Vec3 var8 = var0.getDeltaMovement();
               double var9 = var8.x;
               double var11 = var8.z;
               double var13 = var9 * var9 + var11 * var11;
               if (var13 < 0.002) {
                  var9 = var0.getX() - var0.xo;
                  var11 = var0.getZ() - var0.zo;
                  var13 = var9 * var9 + var11 * var11;
               }

               if (var13 < 0.002 && !BoryaFollowHelper.isStayMode(var0) && !var0.isSleeping()) {
                  ServerPlayer var15 = BoryaFollowHelper.isFollowingPlayer(var0) ? findClosestOwnerOrPlayer(var1, var0, 24.0) : null;
                  if (var15 != null && var15.distanceToSqr(var0) > 2.25) {
                     var9 = var15.getX() - var0.getX();
                     var11 = var15.getZ() - var0.getZ();
                     var13 = var9 * var9 + var11 * var11;
                  } else if (var0.getTarget() != null && var0.getTarget().isAlive()) {
                     var9 = var0.getTarget().getX() - var0.getX();
                     var11 = var0.getTarget().getZ() - var0.getZ();
                     var13 = var9 * var9 + var11 * var11;
                  } else if (AddonBoryaState.hasAnyOrder(var0) || var0.getNavigation().isInProgress() || var0.вПутиДомой()) {
                     Vec3 var16 = var0.getLookAngle();
                     var9 = var16.x;
                     var11 = var16.z;
                     var13 = var9 * var9 + var11 * var11;
                  }
               }

               if (var13 >= 0.002) {
                  double var51 = Math.sqrt(var13);
                  double var17 = var9 / var51;
                  double var19 = var11 / var51;
                  double var21 = -1.0;

                  for (double var26 : new double[]{0.8, 1.2, 1.55}) {
                     int var28 = Mth.floor(var0.getX() + var17 * var26);
                     int var29 = Mth.floor(var0.getY() + 0.1);
                     int var30 = Mth.floor(var0.getZ() + var19 * var26);
                     SCRATCH_POS.set(var28, var29, var30);
                     SCRATCH_POS_2.set(var28, var29 - 1, var30);
                     if (isLitCampfire(var1.getBlockState(SCRATCH_POS)) || isLitCampfire(var1.getBlockState(SCRATCH_POS_2))) {
                        var21 = var26;
                        break;
                     }
                  }

                  if (var21 > 0.0) {
                     BlockPos var53 = null;

                     for (double var27 : new double[]{1.15, 1.65, 2.2}) {
                        double var61 = var21 + var27;
                        int var31 = Mth.floor(var0.getX() + var17 * var61);
                        int var32 = Mth.floor(var0.getY());
                        int var33 = Mth.floor(var0.getZ() + var19 * var61);
                        BlockPos var34 = new BlockPos(var31, var32, var33);
                        BlockState var35 = var1.getBlockState(var34);
                        BlockState var36 = var1.getBlockState(var34.above());
                        BlockState var37 = var1.getBlockState(var34.below());
                        if (!isLitCampfire(var35)
                           && !isLitCampfire(var37)
                           && var1.getFluidState(var34).isEmpty()
                           && var35.getCollisionShape(var1, var34).isEmpty()
                           && var36.getCollisionShape(var1, var34.above()).isEmpty()
                           && !var37.getCollisionShape(var1, var34.below()).isEmpty()
                           && !var37.is(Blocks.MAGMA_BLOCK)) {
                           var53 = var34;
                           break;
                        }
                     }

                     if (var53 != null) {
                        double var56 = var53.getX() + 0.5 - var0.getX();
                        double var59 = var53.getZ() + 0.5 - var0.getZ();
                        double var60 = Math.max(0.5, Math.hypot(var56, var59));
                        double var62 = Math.min(0.54, Math.max(0.42, var60 * 0.21));

                        try {
                           var0.stop();
                        } catch (Throwable var38) {
                        }

                        var0.getNavigation().stop();
                        var0.setJumping(true);
                        var0.getJumpControl().jump();
                        var0.setOnGround(false);
                        var0.hasImpulse = true;
                        var0.setDeltaMovement(var56 / var60 * var62, 0.48, var59 / var60 * var62);
                        var0.hurtMarked = true;
                        NEXT_CAMPFIRE_LEAP_TICK.put(var4, var2 + 14L);
                        return;
                     }

                     BlockPos var55 = findSafeAdjacentGround(var1, var5, 2);
                     if (var55 != null) {
                        var0.getNavigation().moveTo(var55.getX() + 0.5, var55.getY(), var55.getZ() + 0.5, 1.15);
                        NEXT_CAMPFIRE_LEAP_TICK.put(var4, var2 + 16L);
                        return;
                     }
                  }
               }
            }

            boolean var39 = var6.getBlock() instanceof BedBlock || var7.getBlock() instanceof BedBlock;
            if (var39
               && var0.onGround()
               && var0.getTarget() == null
               && !var0.isUsingItem()
               && !BoryaFollowHelper.isStayMode(var0)
               && var2 >= NEXT_BED_BOUNCE_TICK.getOrDefault(var4, 0L)) {
               ServerPlayer var40 = findClosestOwnerOrPlayer(var1, var0, 8.0);
               boolean var10 = var40 != null
                  && (
                     var40.getDeltaMovement().y > 0.12
                        || var1.getBlockState(var40.blockPosition()).getBlock() instanceof BedBlock
                        || var1.getBlockState(var40.blockPosition().below()).getBlock() instanceof BedBlock
                  );
               int var45 = BED_BOUNCE_STREAK.getOrDefault(var4, 0);
               if (var10 || var40 != null && var45 < 3) {
                  var0.setJumping(true);
                  var0.getJumpControl().jump();
                  var0.setDeltaMovement(var0.getDeltaMovement().x * 0.5, 0.48, var0.getDeltaMovement().z * 0.5);
                  var0.hurtMarked = true;
                  var1.playSound(
                     null, var0.getX(), var0.getY(), var0.getZ(), SoundEvents.WOOL_STEP, SoundSource.NEUTRAL, 0.65F, 1.25F
                  );
                  var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getEyeY() + 0.2, var0.getZ(), 2, 0.2, 0.15, 0.2, 0.02);
                  int var12 = var45 + 1;
                  if (var12 >= 3 && !var10) {
                     BED_BOUNCE_STREAK.put(var4, 0);
                     NEXT_BED_BOUNCE_TICK.put(var4, var2 + 220L);
                  } else {
                     BED_BOUNCE_STREAK.put(var4, var12);
                     NEXT_BED_BOUNCE_TICK.put(var4, var2 + 18L);
                  }
               }
            } else if (!var39 && BED_BOUNCE_STREAK.containsKey(var4)) {
               BED_BOUNCE_STREAK.remove(var4);
            }

            tickAntiHopInPlace(var0, var1, var4, var2, var5, var6, var7, var39);
            if (var0.tickCount % 6 == 0 && var0.invulnerableTime <= 0) {
               for (Slime var43 : var1.getEntitiesOfClass(
                  Slime.class,
                  var0.getBoundingBox().inflate(0.32),
                  var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved() && (var0x instanceof MagmaCube || !var0x.isTiny())
               )) {
                  if (var43.getBoundingBox().inflate(0.24).intersects(var0.getBoundingBox()) && var43.hasLineOfSight(var0)) {
                     float var46 = var43 instanceof MagmaCube ? var43.getSize() + 2 : Math.max(1, var43.getSize());
                     if (var0.hurtClient(var1.damageSources().mobAttack(var43), var46)) {
                        var1.playSound(
                           null,
                           var0.getX(),
                           var0.getY(),
                           var0.getZ(),
                           var43 instanceof MagmaCube ? SoundEvents.MAGMA_CUBE_SQUISH : SoundEvents.SLIME_ATTACK,
                           SoundSource.HOSTILE,
                           0.85F,
                           1.0F
                        );
                        double var48 = var0.getX() - var43.getX();
                        double var14 = var0.getZ() - var43.getZ();
                        double var52 = Math.max(0.1, Math.hypot(var48, var14));
                        var0.push(var48 / var52 * 0.28, 0.16, var14 / var52 * 0.28);
                     }
                     break;
                  }
               }
            }

            int var42 = Level.NETHER.equals(var1.dimension()) ? 10 : 40;
            if (var0.tickCount % var42 == 0) {
               for (PiglinBrute var47 : var1.getEntitiesOfClass(
                  PiglinBrute.class, var0.getBoundingBox().inflate(14.0, 6.0, 14.0), var0x -> var0x != null && var0x.isAlive() && !var0x.isRemoved()
               )) {
                  if (var47.hasLineOfSight(var0)) {
                     Brain var49 = var47.getBrain();
                     Optional var50 = var49.getMemory(MemoryModuleType.ATTACK_TARGET);
                     if (var50.isEmpty() || !((LivingEntity)var50.get()).isAlive()) {
                        var49.setMemory(MemoryModuleType.ATTACK_TARGET, var0);
                        var49.setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, var0.getUUID(), 600L);
                        var47.setTarget(var0);
                     }
                  }
               }
            }
         } else {
            hopOffCampfire(var0, var1);
         }
      }
   }

   private static ServerPlayer findClosestOwnerOrPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      if (var0 != null && var1 != null) {
         double var4 = var2 * var2;
         ServerPlayer var6 = null;

         for (ServerPlayer var8 : var0.players()) {
            if (var8 != null && !var8.isSpectator() && var8.isAlive() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var8)) {
               double var9 = var8.distanceToSqr(var1);
               if (var9 <= var4) {
                  var4 = var9;
                  var6 = var8;
               }
            }
         }

         return var6;
      } else {
         return null;
      }
   }

   private static void tickAntiHopInPlace(
      BoryaEntity var0, ServerLevel var1, UUID var2, long var3, BlockPos var5, BlockState var6, BlockState var7, boolean var8
   ) {
      Long var9 = ANTI_HOP_SUPPRESS_UNTIL.get(var2);
      if (var9 != null) {
         if (var3 < var9) {
            var0.setJumping(false);
            Vec3 var23 = var0.getDeltaMovement();
            if (!var0.onGround() && var23.y > 0.16 && var23.x * var23.x + var23.z * var23.z < 0.015) {
               var0.setDeltaMovement(var23.x, 0.0, var23.z);
               var0.hurtMarked = true;
            }

            return;
         }

         ANTI_HOP_SUPPRESS_UNTIL.remove(var2);
      }

      if (!var8
         && !var0.isInWater()
         && !var0.isInLava()
         && var0.getTarget() == null
         && !var0.onClimbable()
         && !BoryaCaveEscapeHelper.isAnyClimbable(var6)
         && !BoryaCaveEscapeHelper.isAnyClimbable(var1.getBlockState(var5.above()))
         && var3 >= NEXT_CAMPFIRE_LEAP_TICK.getOrDefault(var2, 0L)) {
         BoryaBugfixes281Helper.HopWatch var10 = HOP_WATCH.computeIfAbsent(var2, var0x -> new BoryaBugfixes281Helper.HopWatch());
         boolean var11 = var0.onGround();
         Vec3 var12 = var0.getDeltaMovement();
         if (var10.wasOnGround && !var11 && var12.y > 0.22) {
            double var13 = (var0.getX() - var10.originX) * (var0.getX() - var10.originX)
               + (var0.getZ() - var10.originZ) * (var0.getZ() - var10.originZ);
            if (var10.hopsInPlace != 0 && var3 - var10.windowStartTick <= 75L && !(var13 > 0.45)) {
               var10.hopsInPlace++;
               if (var10.hopsInPlace >= 3) {
                  var10.hopsInPlace = 0;
                  ANTI_HOP_SUPPRESS_UNTIL.put(var2, var3 + 16L);
                  var0.setJumping(false);

                  try {
                     var0.stop();
                  } catch (Throwable var22) {
                  }

                  var0.getNavigation().stop();
                  BlockPos var15 = findSafeAdjacentGround(var1, var5, 2);
                  if (var15 != null) {
                     double var16 = var15.getX() + 0.5 - var0.getX();
                     double var18 = var15.getZ() + 0.5 - var0.getZ();
                     double var20 = Math.max(0.25, Math.hypot(var16, var18));
                     var0.setDeltaMovement(var16 / var20 * 0.24, Math.min(0.05, var12.y), var18 / var20 * 0.24);
                     var0.getNavigation().moveTo(var15.getX() + 0.5, var15.getY(), var15.getZ() + 0.5, 1.12);
                  } else {
                     var0.setDeltaMovement(var12.x, Math.min(0.0, var12.y), var12.z);
                  }

                  var0.hurtMarked = true;
               }
            } else {
               var10.originX = var0.getX();
               var10.originZ = var0.getZ();
               var10.windowStartTick = var3;
               var10.hopsInPlace = 1;
            }
         }

         var10.wasOnGround = var11;
      } else {
         HOP_WATCH.remove(var2);
      }
   }

   private static boolean isLitCampfire(BlockState var0) {
      return var0 != null && var0.getBlock() instanceof CampfireBlock
         ? !var0.hasProperty(CampfireBlock.LIT) || Boolean.TRUE.equals(var0.getValue(CampfireBlock.LIT))
         : false;
   }

   public static void tickServer(MinecraftServer var0) {
      if (var0 != null) {
         long var1 = var0.getTickCount();
         if (var1 % 20L == 0L) {
            for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var4 != null
                  && var4.isAlive()
                  && !var4.isRemoved()
                  && !var4.погиб()
                  && !var4.вОбмороке()
                  && !var4.isSleeping()
                  && var4.level() instanceof ServerLevel var5) {
                  long var8 = var5.getGameTime();
                  tickSpecialFoodsIfHungry(var4, var5, var8);
                  tickNearbyCakeBlockEat(var4, var5, var8);
                  tickAntiFreezeWatchdog(var4, var5, var8);
                  tickPromptOreAndMobCallouts(var4, var5, var8);
                  tickSoloIdleActivity(var4, var5, var8);
               }
            }
         }
      }
   }

   private static void tickSpecialFoodsIfHungry(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!var0.isUsingItem() && var0.getTarget() == null) {
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_SPECIAL_EAT_TICK.getOrDefault(var4, 0L)) {
            double var5;
            try {
               var5 = var0.meters().value("сытость");
            } catch (Throwable var15) {
               return;
            }

            boolean var7 = var0.getHealth() < var0.getMaxHealth() * 0.62F;
            boolean var8 = var5 < 5.0;
            boolean var9 = var5 < 3.0;
            if (var8 || var7) {
               Container var10 = var0.bag();
               if (var10 != null) {
                  boolean var11 = false;

                  for (int var12 = 0; var12 < var10.getContainerSize(); var12++) {
                     ItemStack var13 = var10.getItem(var12);
                     if (!var13.isEmpty()
                        && !var13.is(Items.GOLDEN_APPLE)
                        && !var13.is(Items.ENCHANTED_GOLDEN_APPLE)
                        && !var13.is(Items.SUSPICIOUS_STEW)
                        && !var13.is(Items.CAKE)
                        && BoryaCookingHelper.isReadyToEatFood(var13)) {
                        var11 = true;
                        break;
                     }
                  }

                  int var16 = -1;

                  for (int var17 = 0; var17 < var10.getContainerSize(); var17++) {
                     ItemStack var14 = var10.getItem(var17);
                     if (!var14.isEmpty()) {
                        if (var14.is(Items.CAKE) && (var8 || var7)) {
                           var16 = var17;
                           break;
                        }

                        if (var14.is(Items.SUSPICIOUS_STEW) && (var8 || var7)) {
                           var16 = var17;
                           break;
                        }

                        if ((var14.is(Items.GOLDEN_APPLE) || var14.is(Items.ENCHANTED_GOLDEN_APPLE)) && (var7 || var9 && !var11) && var16 < 0) {
                           var16 = var17;
                        }
                     }
                  }

                  if (var16 >= 0 && !CoreBugFixHooks.isAnimatedEating(var0) && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
                     NEXT_SPECIAL_EAT_TICK.put(var4, var2 + 180L);
                     CoreBugFixHooks.startAnimatedEat(var0, var1, var16, false, null, null);
                  }
               }
            }
         }
      }
   }

   private static void tickNearbyCakeBlockEat(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!var0.isUsingItem()
         && var0.getTarget() == null
         && !var0.isPassenger()
         && !CoreBugFixHooks.isAnimatedEating(var0)
         && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_CAKE_BITE_TICK.getOrDefault(var4, 0L)) {
            double var5;
            try {
               var5 = var0.meters() != null ? var0.meters().value("сытость") : 10.0;
            } catch (Throwable var21) {
               return;
            }

            boolean var7 = var0.getHealth() < var0.getMaxHealth() * 0.72F;
            if (!(var5 >= 7.2) || var7) {
               BlockPos var8 = var0.blockPosition();
               BlockPos var9 = CACHED_CAKE_POS.get(var4);
               if (var9 != null && (var9.distSqr(var8) > 100.0 || !(var1.getBlockState(var9).getBlock() instanceof CakeBlock))) {
                  CACHED_CAKE_POS.remove(var4);
                  var9 = null;
               }

               if (var9 == null) {
                  if (var2 < NEXT_CAKE_SCAN_TICK.getOrDefault(var4, 0L)) {
                     return;
                  }

                  NEXT_CAKE_SCAN_TICK.put(var4, var2 + 80L);
                  double var10 = Double.MAX_VALUE;
                  int var12 = var8.getX();
                  int var13 = var8.getY();
                  int var14 = var8.getZ();

                  for (int var15 = -6; var15 <= 6; var15++) {
                     for (int var16 = -6; var16 <= 6; var16++) {
                        for (int var17 = -2; var17 <= 2; var17++) {
                           SCRATCH_POS.set(var12 + var15, var13 + var17, var14 + var16);
                           if (var1.getBlockState(SCRATCH_POS).getBlock() instanceof CakeBlock) {
                              double var18 = var15 * var15 + var17 * var17 + var16 * var16;
                              if (var18 < var10) {
                                 var10 = var18;
                                 var9 = SCRATCH_POS.immutable();
                              }
                           }
                        }
                     }
                  }

                  if (var9 != null) {
                     CACHED_CAKE_POS.put(var4, var9);
                  }
               }

               if (var9 != null) {
                  Vec3 var22 = Vec3.atCenterOf(var9);
                  if (var0.position().distanceToSqr(var22) > 7.5) {
                     if (!BoryaFollowHelper.isStayMode(var0)) {
                        var0.getNavigation().moveTo(var22.x, var9.getY(), var22.z, 1.05);
                     }
                  } else {
                     BlockState var11 = var1.getBlockState(var9);
                     if (var11.getBlock() instanceof CakeBlock) {
                        PortalAndDimensionHelper.facePointSmoothly(var0, var22);
                        var0.swing(InteractionHand.MAIN_HAND);
                        int var23 = var11.hasProperty(CakeBlock.BITES) ? (Integer)var11.getValue(CakeBlock.BITES) : 0;
                        if (var23 < 6) {
                           var1.setBlock(var9, (BlockState)var11.setValue(CakeBlock.BITES, var23 + 1), 3);
                        } else {
                           var1.removeBlock(var9, false);
                        }

                        if (var0.meters() != null) {
                           Meter var24 = var0.meters().get("сытость");
                           if (var24 != null) {
                              var24.add(2.2);
                           }
                        }

                        try {
                           var0.усталость().поел(var0);
                        } catch (Throwable var20) {
                        }

                        if (var0.getHealth() < var0.getMaxHealth()) {
                           var0.heal(2.0F);
                        }

                        var1.playSound(
                           null, var22.x, var22.y, var22.z, SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.8F, 1.05F
                        );
                        var1.sendParticles(
                           new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.CAKE)),
                           var22.x,
                           var22.y + 0.35,
                           var22.z,
                           10,
                           0.22,
                           0.15,
                           0.22,
                           0.05
                        );
                        NEXT_CAKE_BITE_TICK.put(var4, var2 + 50L);
                        if (!var0.bubble().говорит() && (var23 == 0 || var23 == 6)) {
                           AddonSpeech.speakExact(
                              var0, var23 == 6 ? "Ммм, доел тортик до последней крошки!" : "Ммм, какой вкусный тортик!", "радость", 9, "CELEBRATE_HOP", var22
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void tickAntiFreezeWatchdog(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      boolean var5 = BoryaPetHelper.isAnyPetSessionActive(var0) || BoryaFriendAnimHelper.isActive(var0);
      if (var0.isNoAi() && !var5) {
         var0.setNoAi(false);
      }

      if (!var5
         && !var0.isPassenger()
         && !var0.isFallFlying()
         && var0.getTarget() == null
         && !BoryaFollowHelper.isStayMode(var0)
         && !CoreBugFixHooks.isAnimatedEating(var0)
         && !CoreBugFixHooks.isNativeEatTaskActive(var0)) {
         boolean var6 = BoryaFollowHelper.isFollowingPlayer(var0);
         if (!var6) {
            FOLLOW_STUCK_CHECKS.remove(var4);
            FOLLOW_LAST_POS.put(var4, var0.position());
         } else {
            ServerPlayer var7 = findClosestOwnerOrPlayer(var1, var0, 96.0);
            if (var7 != null && !var7.isSpectator()) {
               double var8 = var0.distanceToSqr(var7);
               if (var8 <= 25.0) {
                  FOLLOW_STUCK_CHECKS.remove(var4);
                  FOLLOW_LAST_POS.put(var4, var0.position());
               } else {
                  Vec3 var10 = var0.position();
                  Vec3 var11 = FOLLOW_LAST_POS.put(var4, var10);
                  if (var11 != null && var11.distanceToSqr(var10) < 0.04) {
                     int var12 = FOLLOW_STUCK_CHECKS.getOrDefault(var4, 0) + 1;
                     FOLLOW_STUCK_CHECKS.put(var4, var12);
                     if (var12 >= 5) {
                        FOLLOW_STUCK_CHECKS.put(var4, 0);
                        var0.setShiftKeyDown(false);
                        var0.setNoAi(false);

                        try {
                           var0.stop();
                        } catch (Throwable var14) {
                        }

                        var0.getNavigation().stop();
                        if (var8 > 784.0 && !CoreBugFixHooks.isAutoTeleportDisabled(var0, var7)) {
                           BlockPos var13 = findSafeAdjacentGround(var1, var7.blockPosition(), 3);
                           if (var13 != null) {
                              var0.teleportTo(var13.getX() + 0.5, var13.getY(), var13.getZ() + 0.5);
                              var0.setDeltaMovement(Vec3.ZERO);
                              var0.fallDistance = 0.0F;
                              CoreBugFixHooks.onBoryaTeleportedCleanup(var0, var1);
                              return;
                           }
                        }

                        BlockPos var15 = findSafeWaypoint(var1, var7.blockPosition());
                        if (var15 != null) {
                           var0.getNavigation().moveTo(var15.getX() + 0.5, var15.getY(), var15.getZ() + 0.5, 1.25);
                        } else {
                           var0.getNavigation().moveTo(var7, 1.25);
                        }
                     }
                  } else {
                     FOLLOW_STUCK_CHECKS.put(var4, 0);
                  }
               }
            } else {
               FOLLOW_STUCK_CHECKS.remove(var4);
            }
         }
      } else {
         FOLLOW_STUCK_CHECKS.remove(var4);
         FOLLOW_LAST_POS.put(var4, var0.position());
      }
   }

   private static void tickPromptOreAndMobCallouts(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!var0.bubble().говорит() && !var0.неДоРазговоров() && !var0.isPassenger()) {
         UUID var4 = var0.getUUID();
         ServerPlayer var5 = findClosestOwnerOrPlayer(var1, var0, 24.0);
         if (var5 != null) {
            if (var2 >= NEXT_MOB_CALLOUT_TICK.getOrDefault(var4, 0L)) {
               Mob var6 = null;
               double var7 = 144.0;

               for (Mob var10 : var1.getEntitiesOfClass(
                  Mob.class,
                  var0.getBoundingBox().inflate(12.0, 4.0, 12.0),
                  var1x -> var1x != null && var1x.isAlive() && var1x instanceof Enemy && !CoreBugFixHooks.isProtectedNonHostileMob(var0, var1x)
               )) {
                  double var11 = var0.distanceToSqr(var10);
                  if (var11 < var7 && var0.hasLineOfSight(var10)) {
                     var7 = var11;
                     var6 = var10;
                  }
               }

               if (var6 != null && !var6.getUUID().equals(LAST_ANNOUNCED_MOB_ID.get(var4))) {
                  LAST_ANNOUNCED_MOB_ID.put(var4, var6.getUUID());
                  NEXT_MOB_CALLOUT_TICK.put(var4, var2 + 240L);
                  String var22 = var6.getDisplayName() != null ? var6.getDisplayName().getString() : "моб";
                  AddonSpeech.speakExact(var0, "Осторожно, рядом " + var22 + "!", "испуг", 5, null, var6.getEyePosition());
                  return;
               }
            }

            if (var0.getTarget() == null && var2 >= NEXT_ORE_CALLOUT_TICK.getOrDefault(var4, 0L) && var2 >= NEXT_ORE_SCAN_TICK.getOrDefault(var4, 0L)) {
               BlockPos var19 = var0.blockPosition();
               BlockPos var20 = LAST_EMPTY_ORE_SCAN_POS.get(var4);
               if (var20 != null && var20.distSqr(var19) < 9.0) {
                  return;
               }

               NEXT_ORE_SCAN_TICK.put(var4, var2 + 60L);
               BlockPos var8 = null;
               String var21 = null;
               int var23 = -1;
               int var24 = var19.getX();
               int var12 = var19.getY();
               int var13 = var19.getZ();

               for (int var14 = -6; var14 <= 6; var14++) {
                  for (int var15 = -6; var15 <= 6; var15++) {
                     for (int var16 = -3; var16 <= 3; var16++) {
                        SCRATCH_POS.set(var24 + var14, var12 + var16, var13 + var15);
                        Block var17 = var1.getBlockState(SCRATCH_POS).getBlock();
                        int var18 = orePriority(var17);
                        if (var18 > var23
                           && isOreExposed(var1, SCRATCH_POS)
                           && SCRATCH_POS.asLong() != LAST_ANNOUNCED_ORE_POS.getOrDefault(var4, Long.MIN_VALUE)) {
                           var23 = var18;
                           var8 = SCRATCH_POS.immutable();
                           var21 = oreRuName(var17);
                        }
                     }
                  }
               }

               if (var8 != null && var21 != null) {
                  LAST_EMPTY_ORE_SCAN_POS.remove(var4);
                  LAST_ANNOUNCED_ORE_POS.put(var4, var8.asLong());
                  NEXT_ORE_CALLOUT_TICK.put(var4, var2 + 500L);
                  Vec3 var25 = Vec3.atCenterOf(var8);
                  PortalAndDimensionHelper.facePointSmoothly(var0, var25);
                  AddonSpeech.speakExact(var0, "О, смотри — вижу " + var21 + "!", "удивление", 6, null, var25);
               } else {
                  LAST_EMPTY_ORE_SCAN_POS.put(var4, var19);
               }
            }
         }
      }
   }

   private static int orePriority(Block var0) {
      if (var0 == Blocks.ANCIENT_DEBRIS) {
         return 10;
      } else if (var0 == Blocks.DIAMOND_ORE || var0 == Blocks.DEEPSLATE_DIAMOND_ORE) {
         return 9;
      } else if (var0 == Blocks.EMERALD_ORE || var0 == Blocks.DEEPSLATE_EMERALD_ORE) {
         return 8;
      } else if (var0 == Blocks.GOLD_ORE || var0 == Blocks.DEEPSLATE_GOLD_ORE || var0 == Blocks.NETHER_GOLD_ORE) {
         return 6;
      } else if (var0 == Blocks.IRON_ORE || var0 == Blocks.DEEPSLATE_IRON_ORE) {
         return 5;
      } else if (var0 == Blocks.LAPIS_ORE || var0 == Blocks.DEEPSLATE_LAPIS_ORE) {
         return 4;
      } else if (var0 == Blocks.REDSTONE_ORE || var0 == Blocks.DEEPSLATE_REDSTONE_ORE) {
         return 3;
      } else if (var0 == Blocks.COAL_ORE || var0 == Blocks.DEEPSLATE_COAL_ORE) {
         return 2;
      } else {
         return var0 != Blocks.COPPER_ORE && var0 != Blocks.DEEPSLATE_COPPER_ORE && var0 != Blocks.NETHER_QUARTZ_ORE ? -1 : 1;
      }
   }

   private static String oreRuName(Block var0) {
      if (var0 == Blocks.ANCIENT_DEBRIS) {
         return "древние обломки";
      } else if (var0 == Blocks.DIAMOND_ORE || var0 == Blocks.DEEPSLATE_DIAMOND_ORE) {
         return "алмазы";
      } else if (var0 == Blocks.EMERALD_ORE || var0 == Blocks.DEEPSLATE_EMERALD_ORE) {
         return "изумруды";
      } else if (var0 == Blocks.GOLD_ORE || var0 == Blocks.DEEPSLATE_GOLD_ORE || var0 == Blocks.NETHER_GOLD_ORE) {
         return "золото";
      } else if (var0 == Blocks.IRON_ORE || var0 == Blocks.DEEPSLATE_IRON_ORE) {
         return "железо";
      } else if (var0 == Blocks.LAPIS_ORE || var0 == Blocks.DEEPSLATE_LAPIS_ORE) {
         return "лазурит";
      } else if (var0 == Blocks.REDSTONE_ORE || var0 == Blocks.DEEPSLATE_REDSTONE_ORE) {
         return "редстоун";
      } else if (var0 == Blocks.COAL_ORE || var0 == Blocks.DEEPSLATE_COAL_ORE) {
         return "уголь";
      } else {
         return var0 == Blocks.NETHER_QUARTZ_ORE ? "кварц" : "медь";
      }
   }

   private static boolean isOreExposed(ServerLevel var0, BlockPos var1) {
      int var2 = var1.getX();
      int var3 = var1.getY();
      int var4 = var1.getZ();

      for (Direction var8 : Direction.values()) {
         SCRATCH_POS_2.set(var2 + var8.getStepX(), var3 + var8.getStepY(), var4 + var8.getStepZ());
         if (var0.getBlockState(SCRATCH_POS_2).getCollisionShape(var0, SCRATCH_POS_2).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static void tickSoloIdleActivity(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      if (Level.OVERWORLD.equals(var1.dimension())
         && !var0.isPassenger()
         && var0.getTarget() == null
         && !var0.ordered()
         && !DragonFightHelper.isControllingBorya(var0)
         && !DragonFightHelper.isManualFocusActive(var0)
         && !BoryaFollowHelper.isStayMode(var0)
         && !BoryaFollowHelper.isFollowingPlayer(var0)
         && !AddonBoryaState.hasAnyOrder(var0)
         && !PortalAndDimensionHelper.hasActivePlayerCommand(var0)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
         && !BoryaCookingHelper.isCookingActive(var0)
         && !BoryaSmartChestHelper.isActive(var0)
         && !ElytraFlightHelper.isFlying(var0)) {
         for (ServerPlayer var6 : var1.players()) {
            if (!var6.isSpectator() && var6.distanceToSqr(var0) <= 324.0) {
               IDLE_WATCH.remove(var4);
               return;
            }
         }

         BoryaBugfixes281Helper.IdleWatch var18 = IDLE_WATCH.computeIfAbsent(var4, var1x -> {
            BoryaBugfixes281Helper.IdleWatch var2x = new BoryaBugfixes281Helper.IdleWatch();
            var2x.lastX = var0.getX();
            var2x.lastY = var0.getY();
            var2x.lastZ = var0.getZ();
            return var2x;
         });
         double var19 = (var0.getX() - var18.lastX) * (var0.getX() - var18.lastX)
            + (var0.getZ() - var18.lastZ) * (var0.getZ() - var18.lastZ);
         var18.lastX = var0.getX();
         var18.lastY = var0.getY();
         var18.lastZ = var0.getZ();
         if (!(var19 > 0.25) && var0.getNavigation().isDone()) {
            var18.stillChecks++;
            if (var18.stillChecks >= 8 && var2 >= var18.nextMoveTick) {
               var18.stillChecks = 0;
               var18.nextMoveTick = var2 + 120L;
               HomeMemory.Дом var8 = var0.дом() != null ? var0.дом().дом() : null;
               if (var8 != null && Level.OVERWORLD.equals(var1.dimension())) {
                  double var9 = var8.x() - var0.getX();
                  double var11 = var8.z() - var0.getZ();
                  double var13 = Math.hypot(var9, var11);
                  if (var13 > 12.0 && var13 < 240.0) {
                     double var15 = Math.min(12.0, var13);
                     BlockPos var17 = findSafeWaypoint(
                        var1,
                        BlockPos.containing(var0.getX() + var9 / var13 * var15, var0.getY(), var0.getZ() + var11 / var13 * var15)
                     );
                     if (var17 != null) {
                        var0.getNavigation().moveTo(var17.getX() + 0.5, var17.getY(), var17.getZ() + 0.5, 1.05);
                        return;
                     }
                  }
               }

               BlockPos var20 = var0.blockPosition();

               for (int var10 = 0; var10 < 8; var10++) {
                  double var21 = RNG.nextDouble() * Math.PI * 2.0;
                  double var22 = 4.0 + RNG.nextDouble() * 4.5;
                  BlockPos var23 = findSafeWaypoint(
                     var1, var20.offset((int)Math.round(Math.cos(var21) * var22), 0, (int)Math.round(Math.sin(var21) * var22))
                  );
                  if (var23 != null) {
                     var0.getNavigation().moveTo(var23.getX() + 0.5, var23.getY(), var23.getZ() + 0.5, 0.95);
                     return;
                  }
               }
            }
         } else {
            var18.stillChecks = 0;
         }
      } else {
         IDLE_WATCH.remove(var4);
      }
   }

   public static BlockPos findSafeWaypoint(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         for (int var2 = 0; var2 <= 5; var2++) {
            for (int var6 : var2 == 0 ? new int[]{0} : new int[]{1, -1}) {
               BlockPos var7 = var1.offset(0, var2 * var6, 0);
               if (isStandableDry(var0, var7)) {
                  return var7;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static BlockPos findSafeAdjacentGround(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = -var2; var6 <= var2; var6++) {
         for (int var7 = -var2; var7 <= var2; var7++) {
            if (var6 != 0 || var7 != 0) {
               for (int var8 = -1; var8 <= 1; var8++) {
                  BlockPos var9 = var1.offset(var6, var8, var7);
                  if (isStandableDry(var0, var9)) {
                     double var10 = var9.distSqr(var1);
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

   private static boolean isStandableDry(ServerLevel var0, BlockPos var1) {
      if (!var0.isLoaded(var1)) {
         return false;
      } else {
         BlockState var2 = var0.getBlockState(var1.below());
         if (var2.isAir() || !var2.getFluidState().isEmpty() || var2.getCollisionShape(var0, var1.below()).isEmpty()) {
            return false;
         } else if (!var2.is(Blocks.LAVA)
            && !var2.is(Blocks.MAGMA_BLOCK)
            && !var2.is(Blocks.FIRE)
            && !var2.is(Blocks.SOUL_FIRE)
            && !(var2.getBlock() instanceof CampfireBlock)) {
            BlockState var3 = var0.getBlockState(var1);
            BlockState var4 = var0.getBlockState(var1.above());
            return var3.getCollisionShape(var0, var1).isEmpty()
               && var3.getFluidState().isEmpty()
               && !var3.is(Blocks.LAVA)
               && !var3.is(Blocks.FIRE)
               && !var3.is(Blocks.SOUL_FIRE)
               && !(var3.getBlock() instanceof CampfireBlock)
               && var4.getCollisionShape(var0, var1.above()).isEmpty()
               && var4.getFluidState().isEmpty();
         } else {
            return false;
         }
      }
   }

   public static void preemptForImmediateOrder(BoryaEntity var0) {
      if (var0 != null && !var0.level().isClientSide()) {
         try {
            AddonBoryaState.Data var1 = AddonBoryaState.of(var0);
            if (var1 != null) {
               var1.pendingReactType = null;
               var1.pendingReactTarget = null;
            }
         } catch (Throwable var5) {
         }

         try {
            if (var0.tasks() != null) {
               Task var7 = var0.tasks().current();
               if (var7 != null) {
                  String var2 = var7.getClass().getSimpleName();
                  boolean var3 = "Fallen".equals(var2)
                     || "Faint".equals(var2)
                     || "Fight".equals(var2)
                     || "Foe".equals(var2)
                     || "Boom".equals(var2)
                     || "Fear".equals(var2)
                     || "Тушится".equals(var2);
                  if (!var3) {
                     var0.tasks().прервать(var0, "player_order");
                  }
               }
            }
         } catch (Throwable var6) {
         }

         try {
            if (!var0.isPassenger()) {
               var0.stop();
            }
         } catch (Throwable var4) {
         }
      }
   }

   private static final class HopWatch {
      boolean wasOnGround = true;
      double originX;
      double originZ;
      long windowStartTick;
      int hopsInPlace;
   }

   private static final class IdleWatch {
      double lastX;
      double lastY;
      double lastZ;
      int stillChecks;
      long nextMoveTick;
   }
}
