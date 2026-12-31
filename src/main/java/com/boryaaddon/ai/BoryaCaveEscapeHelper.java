package com.boryaaddon.ai;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.MinecraftServer;

public final class BoryaCaveEscapeHelper {
   private static final long RESCUE_COOLDOWN_TICKS = 900L;
   private static final long CALL_RESCUE_COOLDOWN_TICKS = 1200L;
   private static final Map<UUID, BoryaCaveEscapeHelper.StuckTrack> STUCK_TRACK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> RESCUE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.CallRescue> PENDING_CALL_RESCUE = new ConcurrentHashMap<>();
   private static final Set<UUID> WAS_DOWNED = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, BoryaCaveEscapeHelper.DownedReviveState> DOWNED_REVIVE = new ConcurrentHashMap<>();
   private static final int AUTO_REVIVE_NORMAL_TICKS = 900;
   private static final int AUTO_REVIVE_TOTEM_TICKS = 100;
   private static final Map<UUID, Long> LAVA_HOP_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAVA_AIR_STUCK_TICKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> FIRE_STEP_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POWDER_SNOW_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> POWDER_SNOW_SPEAK_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> POWDER_SNOW_TICKS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NETHER_ROOF_RESCUE_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> TORCH_CHEST_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LADDER_EXIT_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.ClimbGoal> ACTIVE_CLIMB_GOAL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SURFACE_CHECK_TICK = new ConcurrentHashMap<>();
   private static final Set<UUID> SCAFFOLD_DESCENDING = ConcurrentHashMap.newKeySet();
   private static final ThreadLocal<Boolean> IN_ROOF_REDIRECT = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, double[]> PIT_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> PIT_ACTION_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> FENCE_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.TempFenceStep> TEMP_FENCE_STEP = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaCaveEscapeHelper.PendingFenceRestore> PENDING_FENCE_RESTORE = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> BAMBOO_STUCK_STATE = new ConcurrentHashMap<>();
   private static final Map<UUID, double[]> CLIMB_PROGRESS = new ConcurrentHashMap<>();

   private BoryaCaveEscapeHelper() {
   }

   public static void clearAll() {
      STUCK_TRACK.clear();
      RESCUE_COOLDOWN.clear();
      PENDING_CALL_RESCUE.clear();
      WAS_DOWNED.clear();
      DOWNED_REVIVE.clear();
      LAVA_HOP_COOLDOWN.clear();
      LAVA_AIR_STUCK_TICKS.clear();
      FIRE_STEP_COOLDOWN.clear();
      POWDER_SNOW_COOLDOWN.clear();
      POWDER_SNOW_SPEAK_COOLDOWN.clear();
      POWDER_SNOW_TICKS.clear();
      NETHER_ROOF_RESCUE_COOLDOWN.clear();
      TORCH_CHEST_COOLDOWN.clear();
      LADDER_EXIT_COOLDOWN.clear();
      ACTIVE_CLIMB_GOAL.clear();
      NEXT_SURFACE_CHECK_TICK.clear();
      SCAFFOLD_DESCENDING.clear();
      PIT_STUCK_STATE.clear();
      PIT_ACTION_COOLDOWN.clear();
      FENCE_STUCK_STATE.clear();
      TEMP_FENCE_STEP.clear();
      PENDING_FENCE_RESTORE.clear();
      CLIMB_PROGRESS.clear();
      BAMBOO_STUCK_STATE.clear();
   }

   private static boolean isAnyPlayerOnNetherRoofNear(ServerLevel var0, double var1, double var3, double var5) {
      double var7 = var5 * var5;

      for (ServerPlayer var10 : var0.players()) {
         if (var10 != null && var10.isAlive() && !var10.isSpectator() && var10.getY() >= 123.5) {
            double var11 = var10.getX() - var1;
            double var13 = var10.getZ() - var3;
            if (var11 * var11 + var13 * var13 <= var7) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean interceptNetherRoofTeleport(BoryaEntity var0, ServerLevel var1, double var2, double var4, double var6) {
      if (var0 == null || var1 == null || Boolean.TRUE.equals(IN_ROOF_REDIRECT.get())) {
         return false;
      }

      if (!Level.NETHER.equals(var1.dimension()) || var4 < 122.5) {
         return false;
      }

      if (isAnyPlayerOnNetherRoofNear(var1, var2, var6, 64.0)) {
         return false;
      }

      BlockPos var8 = findSafeSpotBelowNetherRoof(var0, var1, BlockPos.containing(var2, 118.0, var6));
      if (var8 != null) {
         IN_ROOF_REDIRECT.set(Boolean.TRUE);

         try {
            if (var0.level() != var1) {
               var0.teleportTo(var1, var8.getX() + 0.5, var8.getY() + 0.05, var8.getZ() + 0.5, Set.of(), var0.getYRot(), 0.0F);
            } else {
               var0.teleportTo(var8.getX() + 0.5, var8.getY() + 0.05, var8.getZ() + 0.5);
            }

            var0.setDeltaMovement(Vec3.ZERO);
            var0.fallDistance = 0.0F;
         } finally {
            IN_ROOF_REDIRECT.set(Boolean.FALSE);
         }
      }

      return true;
   }

   private static void tickNetherRoofSafety(BoryaEntity var0, ServerLevel var1, long var2) {
      if (Level.NETHER.equals(var1.dimension()) && !(var0.getY() < 122.5)) {
         if (!isAnyPlayerOnNetherRoofNear(var1, var0.getX(), var0.getZ(), 64.0)) {
            UUID var4 = var0.getUUID();
            if (var2 >= NETHER_ROOF_RESCUE_COOLDOWN.getOrDefault(var4, 0L)) {
               NETHER_ROOF_RESCUE_COOLDOWN.put(var4, var2 + 20L);
               BlockPos var5 = findSafeSpotBelowNetherRoof(var0, var1, var0.blockPosition());
               if (var5 != null) {
                  ElytraFlightHelper.forceLandIfFlying(var0);
                  if (var0.isPassenger()) {
                     var0.stopRiding();
                  }

                  if (var0.tasks() != null && var0.tasks().current() != null) {
                     try {
                        var0.tasks().прервать(var0, "крыша ада");
                     } catch (Throwable var13) {
                     }
                  }

                  try {
                     var0.stop();
                  } catch (Throwable var12) {
                  }

                  var0.getNavigation().stop();
                  IN_ROOF_REDIRECT.set(Boolean.TRUE);

                  try {
                     var0.teleportTo(var5.getX() + 0.5, var5.getY() + 0.08, var5.getZ() + 0.5);
                  } finally {
                     IN_ROOF_REDIRECT.set(Boolean.FALSE);
                  }

                  var0.setDeltaMovement(Vec3.ZERO);
                  var0.clearFire();
                  var0.fallDistance = 0.0F;
                  var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
                  var1.sendParticles(
                     ParticleTypes.PORTAL, var5.getX() + 0.5, var5.getY() + 0.8, var5.getZ() + 0.5, 16, 0.35, 0.4, 0.35, 0.06
                  );
                  if (!var0.погиб() && !var0.вОбмороке()) {
                     ServerPlayer var6 = findNearestBelowRoofPlayer(var0, var1, 320.0);
                     AddonSpeech.speakExact(
                        var0,
                        "Ого, как я вообще оказался над бедроком?! Спустился обратно вниз!",
                        "удивление",
                        6,
                        null,
                        var6 != null ? var6.getEyePosition() : null
                     );
                  }
               }
            }
         }
      }
   }

   private static ServerPlayer findNearestBelowRoofPlayer(BoryaEntity var0, ServerLevel var1, double var2) {
      ServerPlayer var4 = resolveOwnerOrNearestInLevel(var0, var1, var2);
      if (var4 != null && var4.getY() < 122.0) {
         return var4;
      }

      ServerPlayer var5 = null;
      double var6 = var2 * var2;

      for (ServerPlayer var9 : var1.players()) {
         if (var9 != null && var9.isAlive() && !var9.isSpectator() && var9.getY() < 122.0) {
            double var10 = var9.distanceToSqr(var0);
            if (var10 < var6) {
               var6 = var10;
               var5 = var9;
            }
         }
      }

      return var5;
   }

   private static BlockPos findSafeSpotBelowNetherRoof(BoryaEntity var0, ServerLevel var1, BlockPos var2) {
      ServerPlayer var3 = findNearestBelowRoofPlayer(var0, var1, 320.0);
      if (var3 != null) {
         BlockPos var4 = var3.blockPosition();

         for (int var5 = 0; var5 <= 5; var5++) {
            for (int var6 = -var5; var6 <= var5; var6++) {
               for (int var7 = -var5; var7 <= var5; var7++) {
                  if (var5 <= 0 || Math.abs(var6) == var5 || Math.abs(var7) == var5) {
                     for (int var8 = -2; var8 <= 2; var8++) {
                        BlockPos var9 = var4.offset(var6, var8, var7);
                        if (var9.getY() < 122 && var1.isLoaded(var9) && isDrySafeBlock(var1, var9)) {
                           return var9.immutable();
                        }
                     }
                  }
               }
            }
         }

         if (var4.getY() < 122 && !var3.isInLava() && var1.getFluidState(var4).isEmpty()) {
            return var4.immutable();
         }
      }

      MutableBlockPos var11 = new MutableBlockPos();

      for (byte var12 = 0; var12 <= 16; var12 += 2) {
         for (int var13 = -var12; var13 <= var12; var13 += var12 == 0 ? 1 : 2) {
            for (int var14 = -var12; var14 <= var12; var14 += var12 == 0 ? 1 : 2) {
               if (var12 <= 0 || Math.abs(var13) == var12 || Math.abs(var14) == var12) {
                  int var15 = var2.getX() + var13;
                  int var16 = var2.getZ() + var14;

                  for (int var10 = 120; var10 >= 32; var10--) {
                     var11.set(var15, var10, var16);
                     if (!var1.isLoaded(var11)) {
                        break;
                     }

                     if (isDrySafeBlock(var1, var11)) {
                        return var11.immutable();
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   public static void tickLavaSafety(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && !var0.isRemoved()) {
         UUID var2 = var0.getUUID();
         long var3 = var1.getGameTime();
         tickNetherRoofSafety(var0, var1, var3);
         boolean var5 = var0.погиб() || var0.вОбмороке();
         if (var5) {
            WAS_DOWNED.add(var2);
            if (isInLavaOrHazard(var0, var1)) {
               moveOutOfLavaHazard(var0, var1, false);
            } else if (var0.isOnFire()) {
               var0.clearFire();
            }

            if (var0.погиб()) {
               tickAutoSelfRevive(var0, var1, var2, var3);
            }
         } else {
            DOWNED_REVIVE.remove(var2);
            if (WAS_DOWNED.remove(var2)) {
               var0.clearFire();
               var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0, false, true));
               var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 1, false, false));
               if (isInLavaOrHazard(var0, var1)) {
                  moveOutOfLavaHazard(var0, var1, true);
               }
            } else {
               if (var0.isNoGravity() && !ElytraFlightHelper.isFlying(var0) && !var0.isPassenger()) {
                  var0.setNoGravity(false);
               }

               if (var0.isAlive() && !var0.isPassenger() && !ElytraFlightHelper.isFlying(var0)) {
                  boolean var6 = var0.isInLava();
                  if (var6) {
                     var0.fallDistance = 0.0F;
                     if (var3 >= LAVA_HOP_COOLDOWN.getOrDefault(var2, 0L)) {
                        LAVA_HOP_COOLDOWN.put(var2, var3 + 5L);
                        BlockPos var13 = findDryShoreNear(var1, var0.blockPosition(), 14);
                        if (var13 != null) {
                           var0.getNavigation().moveTo(var13.getX() + 0.5, var13.getY(), var13.getZ() + 0.5, 1.25);
                           Vec3 var14 = new Vec3(
                              var13.getX() + 0.5 - var0.getX(), 0.0, var13.getZ() + 0.5 - var0.getZ()
                           );
                           double var16 = Math.hypot(var14.x, var14.z);
                           if (var16 > 0.1) {
                              double var17 = var0.horizontalCollision ? 0.36 : Math.min(0.14, var0.getDeltaMovement().y + 0.06);
                              var0.setDeltaMovement(var14.x / var16 * 0.16, var17, var14.z / var16 * 0.16);
                              var0.hurtMarked = true;
                           }
                        } else {
                           double var15 = Math.min(0.14, var0.getDeltaMovement().y + 0.06);
                           var0.setDeltaMovement(var0.getDeltaMovement().x, var15, var0.getDeltaMovement().z);
                           var0.hurtMarked = true;
                        }
                     }

                     return;
                  }

                  LAVA_AIR_STUCK_TICKS.remove(var2);
                  if (!var0.hasEffect(MobEffects.FIRE_RESISTANCE) && var3 >= FIRE_STEP_COOLDOWN.getOrDefault(var2, 0L)) {
                     BlockPos var7 = var0.blockPosition();
                     if (var1.isLoaded(var7)) {
                        BlockState var8 = var1.getBlockState(var7);
                        if (var8.is(Blocks.FIRE) || var8.is(Blocks.SOUL_FIRE)) {
                           FIRE_STEP_COOLDOWN.put(var2, var3 + 12L);
                           BlockPos var9 = findDryShoreNear(var1, var7, 4);
                           if (var9 != null) {
                              var0.getNavigation().moveTo(var9.getX() + 0.5, var9.getY(), var9.getZ() + 0.5, 1.28);
                              Vec3 var10 = new Vec3(
                                 var9.getX() + 0.5 - var0.getX(), 0.0, var9.getZ() + 0.5 - var0.getZ()
                              );
                              double var11 = Math.hypot(var10.x, var10.z);
                              if (var11 > 0.1) {
                                 var0.setDeltaMovement(
                                    var10.x / var11 * 0.28, Math.max(var0.getDeltaMovement().y, 0.15), var10.z / var11 * 0.28
                                 );
                                 var0.hurtMarked = true;
                              }
                           }
                        }
                     }
                  }

                  tickPowderSnowSafety(var0, var1, var2, var3);
               }
            }
         }
      }
   }

   private static void tickPowderSnowSafety(BoryaEntity var0, ServerLevel var1, UUID var2, long var3) {
      BlockPos var5 = var0.blockPosition();
      if (var1.isLoaded(var5)) {
         boolean var6 = var1.getBlockState(var5).is(Blocks.POWDER_SNOW);
         boolean var7 = var1.getBlockState(var5.above()).is(Blocks.POWDER_SNOW);
         boolean var8 = var0.isInPowderSnow || var6 || var7;
         if (!var8) {
            POWDER_SNOW_TICKS.remove(var2);
         } else if (var0.getItemBySlot(EquipmentSlot.FEET).is(Items.LEATHER_BOOTS)) {
            POWDER_SNOW_TICKS.remove(var2);
         } else {
            var0.setIsInPowderSnow(true);
            int var9 = POWDER_SNOW_TICKS.getOrDefault(var2, 0) + 1;
            POWDER_SNOW_TICKS.put(var2, var9);
            int var10 = var0.getTicksRequiredToFreeze();
            if (var0.getTicksFrozen() < var10) {
               var0.setTicksFrozen(Math.min(var10, var0.getTicksFrozen() + 2));
            }

            if (var9 >= 90 && var9 % 30 == 0 && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
               var0.hurtClient(var1.damageSources().freeze(), 1.5F);
            }

            if (var9 >= 12 && var3 >= POWDER_SNOW_SPEAK_COOLDOWN.getOrDefault(var2, 0L) && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping()) {
               POWDER_SNOW_SPEAK_COOLDOWN.put(var2, var3 + 200L);
               BoryaReactionAnimHelper.playEmote(var0, var1, 2, 44);
               ServerPlayer var11 = resolveOwnerOrNearestInLevel(var0, var1, 24.0);
               AddonSpeech.speakExact(var0, "Брр, провалился в рыхлый снег! Холодно, вылезаю!", "испуг", 16, null, var11 != null ? var11.getEyePosition() : null);
            }

            if (var3 >= POWDER_SNOW_COOLDOWN.getOrDefault(var2, 0L)) {
               POWDER_SNOW_COOLDOWN.put(var2, var3 + 6L);
               BlockPos var24 = null;
               double var12 = Double.MAX_VALUE;

               for (int var14 = 1; var14 <= 4; var14++) {
                  for (int var15 = -var14; var15 <= var14; var15++) {
                     for (int var16 = -var14; var16 <= var14; var16++) {
                        if (Math.abs(var15) == var14 || Math.abs(var16) == var14) {
                           for (int var17 = 1; var17 >= -1; var17--) {
                              BlockPos var18 = var5.offset(var15, var17, var16);
                              if (var1.isLoaded(var18)) {
                                 BlockState var19 = var1.getBlockState(var18);
                                 BlockState var20 = var1.getBlockState(var18.above());
                                 BlockState var21 = var1.getBlockState(var18.below());
                                 if (!var19.is(Blocks.POWDER_SNOW)
                                    && !var20.is(Blocks.POWDER_SNOW)
                                    && !var21.is(Blocks.POWDER_SNOW)
                                    && var19.getCollisionShape(var1, var18).isEmpty()
                                    && var20.getCollisionShape(var1, var18.above()).isEmpty()
                                    && !var21.getCollisionShape(var1, var18.below()).isEmpty()
                                    && var1.getFluidState(var18).isEmpty()
                                    && var1.getFluidState(var18.below()).isEmpty()) {
                                    double var22 = var18.distSqr(var5);
                                    if (var22 < var12) {
                                       var12 = var22;
                                       var24 = var18.immutable();
                                    }
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var24 != null) {
                     break;
                  }
               }

               if (var24 != null) {
                  double var25 = var24.getX() + 0.5 - var0.getX();
                  double var27 = var24.getZ() + 0.5 - var0.getZ();
                  double var28 = Math.max(0.2, Math.hypot(var25, var27));
                  double var29 = var24.getY() <= var5.getY() && !var7 ? 0.22 : 0.38;
                  var0.move(MoverType.SELF, new Vec3(var25 / var28 * 0.28, var29 * 0.65, var27 / var28 * 0.28));
                  var0.setDeltaMovement(var25 / var28 * 0.28, var29, var27 / var28 * 0.28);
                  var0.hurtMarked = true;
                  var0.getNavigation().moveTo(var24.getX() + 0.5, var24.getY(), var24.getZ() + 0.5, 1.25);
               }

               if (var9 >= 24) {
                  BlockPos var26 = var7 ? var5.above() : (var6 ? var5 : null);
                  if (var26 != null && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var26, true)) {
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.destroyBlock(var26, false, var0);
                     var0.setDeltaMovement(var0.getDeltaMovement().x, 0.42, var0.getDeltaMovement().z);
                     var0.hurtMarked = true;
                  }
               }
            }
         }
      }
   }

   private static void tickAutoSelfRevive(BoryaEntity var0, ServerLevel var1, UUID var2, long var3) {
      BoryaCaveEscapeHelper.DownedReviveState var5 = DOWNED_REVIVE.computeIfAbsent(var2, var1x -> {
         BoryaCaveEscapeHelper.DownedReviveState var2x = new BoryaCaveEscapeHelper.DownedReviveState();
         var2x.hasTotem = hasRealTotem(var0);
         var2x.targetTicks = var2x.hasTotem ? 100 : 900;
         return var2x;
      });
      if (!var5.hasTotem && var3 % 10L == 0L && hasRealTotem(var0)) {
         var5.hasTotem = true;
         var5.targetTicks = 100;
      }

      if (!var5.announced) {
         var5.announced = true;
         ServerPlayer var6 = resolveOwnerOrNearestInLevel(var0, var1, 256.0);
         if (var6 == null && var1.getServer() != null) {
            UUID var7 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            if (var7 != null) {
               var6 = var1.getServer().getPlayerList().getPlayer(var7);
            }
         }

         if (var6 != null && !var6.hasDisconnected()) {
            var6.sendSystemMessage(
               Component.literal(
                  var5.hasTotem
                     ? "§6✦ §eБоря §8» §fпотерял сознание, но сработал §eТотем бессмертия§f! Он сам очнётся через 5 сек."
                     : "§6✦ §eБоря §8» §fпотерял сознание! Он §aсам придёт в себя через 45 сек §7(присядь рядом — оклемается вдвое быстрее, /боря очнись больше не нужен)."
               )
            );
         }
      }

      boolean var14 = false;
      if (var3 % 4L == 0L) {
         for (ServerPlayer var8 : var1.players()) {
            if (var8 != null && var8.isAlive() && !var8.isSpectator() && var8.isCrouching() && var8.distanceToSqr(var0) <= 25.0) {
               var14 = true;
               break;
            }
         }
      }

      var5.progressTicks += var14 ? 2 : 1;
      if (var14 && var3 % 24L == 0L) {
         var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 0.6, var0.getZ(), 2, 0.25, 0.12, 0.25, 0.02);
      }

      if (var5.progressTicks >= var5.targetTicks) {
         boolean var16 = var5.hasTotem && consumeOneRealTotem(var0);
         DOWNED_REVIVE.remove(var2);
         WAS_DOWNED.remove(var2);

         try {
            var0.очнуться();
         } catch (Throwable var13) {
            return;
         }

         var0.clearFire();
         var0.fallDistance = 0.0F;
         var0.setPose(Pose.STANDING);
         if (isInLavaOrHazard(var0, var1)) {
            moveOutOfLavaHazard(var0, var1, true);
         }

         float var17 = Math.max(20.0F, var0.getMaxHealth());
         if (var16) {
            var0.setHealth(Math.min(var17, var17 * 0.8F));
            var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 300, 0, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 1, false, false));
            var1.playSound(null, var0.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.NEUTRAL, 0.85F, 1.05F);
            var1.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, var0.getX(), var0.getY() + 1.0, var0.getZ(), 24, 0.45, 0.65, 0.45, 0.22);
         } else {
            var0.setHealth(Math.min(var17, Math.max(10.0F, var17 * 0.55F)));
            var0.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0, false, true));
            var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 1, false, false));
            var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.78F, 1.06F);
            var1.playSound(null, var0.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.55F, 1.18F);
            var1.sendParticles(ParticleTypes.HEART, var0.getX(), var0.getY() + 1.2, var0.getZ(), 7, 0.35, 0.3, 0.35, 0.03);
            var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 0.9, var0.getZ(), 8, 0.35, 0.35, 0.35, 0.03);
         }

         ServerPlayer var9 = resolveOwnerOrNearestInLevel(var0, var1, 64.0);
         String var10 = var16
            ? "Фух, тотем спас! Аж искры из глаз посыпались, но я снова в строю!"
            : (
               var3 % 3L == 0L
                  ? "Уф, голова гудит... сам еле оклемался, но я снова на лапах!"
                  : (
                     var3 % 3L == 1L
                        ? "Ох, отлежался и пришёл в себя! Больше так глупо падать не буду!"
                        : "Фух, очнулся! Потянулся, отряхнулся — можно идти дальше!"
                  )
            );
         AddonSpeech.speakExact(var0, var10, "радость", 9, null, var9 != null ? var9.getEyePosition() : null);
         if (var1.getServer() != null) {
            UUID var11 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            ServerPlayer var12 = var11 != null ? var1.getServer().getPlayerList().getPlayer(var11) : null;
            if (var12 != null && !var12.hasDisconnected() && (var12.level() != var1 || var12.distanceToSqr(var0) > 576.0)) {
               var12.sendSystemMessage(Component.literal("§6✦ §eБоря §8» §aсам пришёл в себя и снова на лапах!"));
            }
         }
      }
   }

   private static boolean hasRealTotem(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (!var0.getMainHandItem().is(Items.TOTEM_OF_UNDYING) && !var0.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
         Container var1 = var0.bag();
         if (var1 != null) {
            for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
               if (var1.getItem(var2).is(Items.TOTEM_OF_UNDYING)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private static boolean consumeOneRealTotem(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      ItemStack var1 = var0.getOffhandItem();
      if (var1.is(Items.TOTEM_OF_UNDYING)) {
         var1.shrink(1);
         if (var1.isEmpty()) {
            var0.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
         }

         return true;
      } else {
         ItemStack var2 = var0.getMainHandItem();
         if (var2.is(Items.TOTEM_OF_UNDYING)) {
            var2.shrink(1);
            if (var2.isEmpty()) {
               var0.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }

            return true;
         } else {
            Container var3 = var0.bag();
            if (var3 != null) {
               for (int var4 = 0; var4 < var3.getContainerSize(); var4++) {
                  ItemStack var5 = var3.getItem(var4);
                  if (var5.is(Items.TOTEM_OF_UNDYING)) {
                     var5.shrink(1);
                     if (var5.isEmpty()) {
                        var3.setItem(var4, ItemStack.EMPTY);
                     }

                     var3.setChanged();
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   public static void boostDownedReviveShortly(BoryaEntity var0) {
      if (var0 != null && var0.погиб()) {
         BoryaCaveEscapeHelper.DownedReviveState var1 = DOWNED_REVIVE.computeIfAbsent(
            var0.getUUID(), var0x -> new BoryaCaveEscapeHelper.DownedReviveState()
         );
         var1.progressTicks = Math.max(var1.progressTicks, var1.targetTicks - 60);
      }
   }

   private static boolean isHoveringOverLava(ServerLevel var0, BlockPos var1) {
      if (var1 != null && var0.isLoaded(var1)) {
         if (var0.getFluidState(var1).is(FluidTags.LAVA)) {
            return true;
         }

         MutableBlockPos var2 = new MutableBlockPos(var1.getX(), var1.getY(), var1.getZ());

         for (int var3 = 1; var3 <= 5; var3++) {
            var2.setY(var1.getY() - var3);
            if (var2.getY() <= var0.getMinY()) {
               return false;
            }

            if (var0.getFluidState(var2).is(FluidTags.LAVA)) {
               return true;
            }

            if (!var0.getBlockState(var2).getCollisionShape(var0, var2).isEmpty()) {
               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isInLavaOrHazard(BoryaEntity var0, ServerLevel var1) {
      BlockPos var2 = var0.blockPosition();
      if (var2.getY() <= var1.getMinY()) {
         return true;
      } else if (var0.isInLava()) {
         return true;
      } else if (!var1.isLoaded(var2)) {
         return false;
      } else if (!var1.getFluidState(var2).is(FluidTags.LAVA) && !var1.getFluidState(var2.below()).is(FluidTags.LAVA)) {
         BlockState var3 = var1.getBlockState(var2);
         BlockState var4 = var1.getBlockState(var2.below());
         return var3.is(Blocks.FIRE) || var3.is(Blocks.SOUL_FIRE) || var4.is(Blocks.MAGMA_BLOCK);
      } else {
         return true;
      }
   }

   private static void moveOutOfLavaHazard(BoryaEntity var0, ServerLevel var1, boolean var2) {
      BlockPos var3 = findDryShoreNear(var1, var0.blockPosition(), 24);
      if (var3 == null) {
         ServerPlayer var4 = resolveOwnerOrNearestInLevel(var0, var1, 160.0);
         if (var4 != null) {
            var3 = findSafeStandNear(var1, var4.blockPosition());
         }
      }

      if (var3 != null) {
         try {
            var0.stop();
         } catch (Throwable var5) {
         }

         var0.getNavigation().stop();
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         var0.teleportTo(var3.getX() + 0.5, var3.getY() + 0.08, var3.getZ() + 0.5);
         var0.setDeltaMovement(Vec3.ZERO);
         var0.clearFire();
         var0.fallDistance = 0.0F;
         var1.sendParticles(ParticleTypes.SMOKE, var3.getX() + 0.5, var3.getY() + 0.6, var3.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
         if (var2) {
            AddonSpeech.speakExact(var0, "Фух, еле выкарабкался из этой лавы! Больше близко к ней не подойду!", "страх", 16, null, null);
         }
      }
   }

   private static BlockPos findDryShoreNear(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;
      MutableBlockPos var6 = new MutableBlockPos();

      for (int var7 = 1; var7 <= var2; var7++) {
         for (int var8 = -var7; var8 <= var7; var8++) {
            for (int var9 = -var7; var9 <= var7; var9++) {
               if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                  for (int var10 = -2; var10 <= 6; var10++) {
                     var6.set(var1.getX() + var8, var1.getY() + var10, var1.getZ() + var9);
                     if (var6.getY() > var0.getMinY() + 1 && var0.isLoaded(var6) && isDrySafeBlock(var0, var6)) {
                        double var11 = var6.distSqr(var1);
                        if (var11 < var4) {
                           var4 = var11;
                           var3 = var6.immutable();
                        }
                     }
                  }
               }
            }
         }

         if (var3 != null) {
            return var3;
         }
      }

      return null;
   }

   private static boolean isDrySafeBlock(ServerLevel var0, BlockPos var1) {
      if (Level.NETHER.equals(var0.dimension()) && var1.getY() >= 123) {
         return false;
      }

      if (var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.below()).isEmpty() && var0.getFluidState(var1.above()).isEmpty()
         )
       {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (Level.NETHER.equals(var0.dimension()) && var1.getY() >= 120 && var4.is(Blocks.BEDROCK)) {
            return false;
         } else if (!var2.getCollisionShape(var0, var1).isEmpty() || !var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else {
            return !var2.is(Blocks.FIRE)
                  && !var2.is(Blocks.SOUL_FIRE)
                  && !var2.is(Blocks.LAVA)
                  && !var2.is(Blocks.CAMPFIRE)
                  && !var2.is(Blocks.SOUL_CAMPFIRE)
               ? var4.isFaceSturdy(var0, var1.below(), Direction.UP)
                  && !var4.is(Blocks.MAGMA_BLOCK)
                  && !var4.is(Blocks.CACTUS)
                  && !var4.is(Blocks.CAMPFIRE)
                  && !var4.is(Blocks.SOUL_CAMPFIRE)
               : false;
         }
      } else {
         return false;
      }
   }

   public static void scheduleFairCallRescue(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && var2 != null) {
         if (!BoryaFollowHelper.isStayMode(var0) && !var0.isPassenger() && !var0.isSleeping() && !var0.погиб() && !var0.вОбмороке()) {
            long var3 = var1.getGameTime();
            if (var3 >= RESCUE_COOLDOWN.getOrDefault(var0.getUUID(), 0L)) {
               double var5 = var0.distanceToSqr(var2);
               double var7 = var2.getY() - var0.getY();
               if (var5 >= 400.0 || var7 >= 8.0) {
                  PENDING_CALL_RESCUE.put(var0.getUUID(), new BoryaCaveEscapeHelper.CallRescue(var2.getUUID(), var5, var3 + 100L));
               }
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке() && !var0.isSleeping() && !var0.isPassenger()) {
         long var2 = var1.getGameTime();
         tickLadderClimb(var0, var1, var2);
         tickPitEscape(var0, var1, var2);
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_SURFACE_CHECK_TICK.getOrDefault(var4, 0L)) {
            NEXT_SURFACE_CHECK_TICK.put(var4, var2 + 20L);
            tickOffhandTorchAndCaveLighting(var0, var1, var2);
            tickFairCaveRescue(var0, var1, var2);
         }
      }
   }

   private static void tickOffhandTorchAndCaveLighting(BoryaEntity var0, ServerLevel var1, long var2) {
      if (MineProgress.взят("факел")) {
         BlockPos var4 = var0.blockPosition();
         int var5 = var1.getBrightness(LightLayer.BLOCK, var4);
         int var6 = var1.getBrightness(LightLayer.SKY, var4);
         boolean var7 = var5 <= 5 && (var6 <= 4 || var1.isDarkOutside());
         boolean var8 = var6 >= 10 && !var1.isDarkOutside();
         ItemStack var9 = var0.getOffhandItem();
         if (var7 && var9.isEmpty()) {
            ItemStack var15 = takeOneTorchFromBag(var0, var1, var2);
            if (!var15.isEmpty()) {
               var0.setItemSlot(EquipmentSlot.OFFHAND, var15);
               var9 = var0.getOffhandItem();
            }
         } else if (var8 && var9.is(Items.TORCH)) {
            ItemStack var10 = var9.copy();
            ItemStack var11 = var0.stow(var10);
            var0.setItemSlot(EquipmentSlot.OFFHAND, var11.isEmpty() ? ItemStack.EMPTY : var11);
            var9 = var0.getOffhandItem();
         }

         AddonBoryaState.Data var16 = AddonBoryaState.of(var0);
         if (var16 != null && var2 >= var16.nextMineTorchTick) {
            if (var0.getTarget() == null && !var0.isInWater() && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
               if (var5 <= 2 && var6 <= 4 && !hasTorchNearby(var1, var4, 6)) {
                  BlockState[] var17 = new BlockState[1];
                  BlockPos var12 = findTorchPlaceTarget(var1, var4, var17);
                  if (var12 != null && var17[0] != null) {
                     boolean var13 = false;
                     if (var9.is(Items.TORCH)) {
                        var9.shrink(1);
                        if (var9.isEmpty()) {
                           var0.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                           ItemStack var14 = takeOneTorchFromBag(var0, var1, var2);
                           if (!var14.isEmpty()) {
                              var0.setItemSlot(EquipmentSlot.OFFHAND, var14);
                           }
                        }

                        var13 = true;
                     } else {
                        ItemStack var18 = takeOneTorchFromBag(var0, var1, var2);
                        if (!var18.isEmpty()) {
                           var13 = true;
                        }
                     }

                     if (var13) {
                        var1.setBlock(var12, var17[0], 3);
                        var0.swing(InteractionHand.OFF_HAND);
                        var1.playSound(null, var12, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.72F, 1.05F);
                        var16.nextMineTorchTick = var2 + 160L;
                     }
                  }
               }
            }
         }
      }
   }

   private static BlockPos findTorchPlaceTarget(ServerLevel var0, BlockPos var1, BlockState[] var2) {
      if (var0.getBlockState(var1).isAir() && var0.getBlockState(var1.below()).isFaceSturdy(var0, var1.below(), Direction.UP)) {
         var2[0] = Blocks.TORCH.defaultBlockState();
         return var1;
      }

      BlockPos[] var3 = new BlockPos[]{var1, var1.above()};

      for (BlockPos var7 : var3) {
         if (var0.getBlockState(var7).isAir()) {
            for (Direction var9 : Plane.HORIZONTAL) {
               BlockState var10 = (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, var9);
               if (var10.canSurvive(var0, var7)) {
                  var2[0] = var10;
                  return var7;
               }
            }
         }
      }

      return null;
   }

   private static ItemStack takeOneTorchFromBag(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      } else {
         Container var4 = var0.bag();
         ItemStack var5 = extractOneTorchFromContainer(var4);
         if (!var5.isEmpty()) {
            return var5;
         } else {
            ItemStack var6 = tryCraftTorchesInBag(var0, var4);
            if (!var6.isEmpty()) {
               return var6;
            } else if (var1 != null && var2 >= TORCH_CHEST_COOLDOWN.getOrDefault(var0.getUUID(), 0L)) {
               TORCH_CHEST_COOLDOWN.put(var0.getUUID(), var2 + 200L);
               return tryRestockTorchesFromChests(var0, var1, var4);
            } else {
               return ItemStack.EMPTY;
            }
         }
      }
   }

   private static ItemStack extractOneTorchFromContainer(Container var0) {
      if (var0 == null) {
         return ItemStack.EMPTY;
      }

      for (int var1 = 0; var1 < var0.getContainerSize(); var1++) {
         ItemStack var2 = var0.getItem(var1);
         if (!var2.isEmpty() && var2.is(Items.TORCH)) {
            ItemStack var3 = var2.split(1);
            if (var2.isEmpty()) {
               var0.setItem(var1, ItemStack.EMPTY);
            }

            var0.setChanged();
            return var3;
         }
      }

      return ItemStack.EMPTY;
   }

   private static int findSlotMatching(Container var0, Predicate<ItemStack> var1) {
      if (var0 == null) {
         return -1;
      }

      for (int var2 = 0; var2 < var0.getContainerSize(); var2++) {
         ItemStack var3 = var0.getItem(var2);
         if (!var3.isEmpty() && var1.test(var3)) {
            return var2;
         }
      }

      return -1;
   }

   private static Item planksItemForLog(ItemStack var0) {
      String var1 = BuiltInRegistries.ITEM.getKey(var0.getItem()).getPath();
      if (var1.contains("spruce")) {
         return Items.SPRUCE_PLANKS;
      } else if (var1.contains("birch")) {
         return Items.BIRCH_PLANKS;
      } else if (var1.contains("jungle")) {
         return Items.JUNGLE_PLANKS;
      } else if (var1.contains("acacia")) {
         return Items.ACACIA_PLANKS;
      } else if (var1.contains("dark_oak")) {
         return Items.DARK_OAK_PLANKS;
      } else if (var1.contains("mangrove")) {
         return Items.MANGROVE_PLANKS;
      } else if (var1.contains("cherry")) {
         return Items.CHERRY_PLANKS;
      } else if (var1.contains("crimson")) {
         return Items.CRIMSON_PLANKS;
      } else if (var1.contains("warped")) {
         return Items.WARPED_PLANKS;
      } else {
         return var1.contains("bamboo") ? Items.BAMBOO_PLANKS : Items.OAK_PLANKS;
      }
   }

   private static boolean canBagReceiveSticks(Container var0, int var1) {
      if (var1 > 0) {
         return true;
      }

      int var2 = AddonBoryaState.mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         ItemStack var4 = var0.getItem(var3);
         if (var4.isEmpty()) {
            return true;
         }

         if (var4.is(Items.STICK) && var4.getCount() <= var4.getMaxStackSize() - 4) {
            return true;
         }
      }

      return false;
   }

   private static boolean ensureSticksInBag(BoryaEntity var0, Container var1) {
      if (findSlotMatching(var1, var0x -> var0x.is(Items.STICK)) >= 0) {
         return true;
      }

      int var2 = findSlotMatching(var1, var0x -> var0x.is(ItemTags.PLANKS));
      if (var2 >= 0) {
         ItemStack var3 = var1.getItem(var2);
         if (var3.getCount() >= 2) {
            if (!canBagReceiveSticks(var1, var3.getCount() == 2 ? 1 : 0)) {
               return false;
            }

            var3.shrink(2);
            if (var3.isEmpty()) {
               var1.setItem(var2, ItemStack.EMPTY);
            }

            var1.setChanged();
            AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, 4));
            return true;
         }

         for (int var4 = var2 + 1; var4 < var1.getContainerSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
            if (!var5.isEmpty() && var5.is(ItemTags.PLANKS)) {
               int var6 = (var3.getCount() == 1 ? 1 : 0) + (var5.getCount() == 1 ? 1 : 0);
               if (!canBagReceiveSticks(var1, var6)) {
                  return false;
               }

               var3.shrink(1);
               if (var3.isEmpty()) {
                  var1.setItem(var2, ItemStack.EMPTY);
               }

               var5.shrink(1);
               if (var5.isEmpty()) {
                  var1.setItem(var4, ItemStack.EMPTY);
               }

               var1.setChanged();
               AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, 4));
               return true;
            }
         }
      }

      int var7 = findSlotMatching(var1, var0x -> var0x.is(ItemTags.LOGS));
      if (var7 >= 0) {
         ItemStack var8 = var1.getItem(var7);
         if (!canBagReceiveSticks(var1, 0)) {
            return false;
         }

         ItemStack var9 = var8.split(1);
         if (var8.isEmpty()) {
            var1.setItem(var7, ItemStack.EMPTY);
         }

         var1.setChanged();
         Item var10 = planksItemForLog(var9);
         AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.STICK, 4));
         AddonBoryaState.stowOrDrop(var0, new ItemStack(var10, 2));
         return true;
      } else {
         return false;
      }
   }

   private static ItemStack tryCraftTorchesInBag(BoryaEntity var0, Container var1) {
      if (var0 != null && var1 != null) {
         int var2 = findSlotMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL));
         if (var2 < 0) {
            return ItemStack.EMPTY;
         }

         if (!ensureSticksInBag(var0, var1)) {
            return ItemStack.EMPTY;
         }

         int var3 = findSlotMatching(var1, var0x -> var0x.is(Items.STICK));
         var2 = findSlotMatching(var1, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL));
         if (var2 >= 0 && var3 >= 0) {
            ItemStack var4 = var1.getItem(var2);
            var4.shrink(1);
            if (var4.isEmpty()) {
               var1.setItem(var2, ItemStack.EMPTY);
            }

            ItemStack var5 = var1.getItem(var3);
            var5.shrink(1);
            if (var5.isEmpty()) {
               var1.setItem(var3, ItemStack.EMPTY);
            }

            var1.setChanged();
            AddonBoryaState.stowOrDrop(var0, new ItemStack(Items.TORCH, 3));
            return new ItemStack(Items.TORCH, 1);
         } else {
            return ItemStack.EMPTY;
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static ItemStack tryRestockTorchesFromChests(BoryaEntity var0, ServerLevel var1, Container var2) {
      List var3 = BoryaSmartChestHelper.scanChests(var1, var0.blockPosition());
      if (var3 != null && !var3.isEmpty()) {
         var3.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var0.blockPosition())));

         for (BlockPos var5 : var3) {
            if (var5.distSqr(var0.blockPosition()) > 100.0) {
               break;
            }

            if (!BoryaSmartChestHelper.isChestProtected(var1, var5)) {
               Container var6 = AddonBoryaState.resolveStorageContainer(var1, var5);
               if (var6 != null) {
                  int var7 = pullItemsFromContainer(var6, var0x -> var0x.is(Items.TORCH), 8, var0, true);
                  if (var7 > 0) {
                     return new ItemStack(Items.TORCH, 1);
                  }
               }
            }
         }

         boolean var9 = findSlotMatching(var2, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL)) < 0;
         boolean var10 = findSlotMatching(
               var2,
               var0x -> var0x.is(Items.STICK) || var0x.is(ItemTags.PLANKS) || var0x.is(ItemTags.LOGS)
            )
            < 0;
         if (!var9 && !var10) {
            return ItemStack.EMPTY;
         }

         for (BlockPos var12 : var3) {
            if (var12.distSqr(var0.blockPosition()) > 100.0) {
               break;
            }

            if (!BoryaSmartChestHelper.isChestProtected(var1, var12)) {
               Container var8 = AddonBoryaState.resolveStorageContainer(var1, var12);
               if (var8 != null) {
                  if (var9
                     && pullItemsFromContainer(
                           var8, var0x -> var0x.is(Items.COAL) || var0x.is(Items.CHARCOAL), 4, var0, false
                        )
                        > 0) {
                     var9 = false;
                  }

                  if (var10
                     && pullItemsFromContainer(
                           var8, var0x -> var0x.is(Items.STICK) || var0x.is(ItemTags.PLANKS), 4, var0, false
                        )
                        > 0) {
                     var10 = false;
                  }

                  if (!var9 && !var10) {
                     break;
                  }
               }
            }
         }

         return tryCraftTorchesInBag(var0, var2);
      } else {
         return ItemStack.EMPTY;
      }
   }

   private static int pullItemsFromContainer(Container var0, Predicate<ItemStack> var1, int var2, BoryaEntity var3, boolean var4) {
      int var5 = 0;
      boolean var6 = false;

      for (int var7 = 0; var7 < var0.getContainerSize() && var5 < var2; var7++) {
         ItemStack var8 = var0.getItem(var7);
         if (!var8.isEmpty() && var1.test(var8)) {
            int var9 = Math.min(var2 - var5, var8.getCount());
            ItemStack var10 = var8.split(var9);
            if (var8.isEmpty()) {
               var0.setItem(var7, ItemStack.EMPTY);
            }

            var0.setChanged();
            var5 += var10.getCount();
            if (var4 && !var6 && !var10.isEmpty()) {
               var6 = true;
               var10.shrink(1);
               if (!var10.isEmpty()) {
                  AddonBoryaState.stowOrDrop(var3, var10);
               }
            } else if (!var10.isEmpty()) {
               AddonBoryaState.stowOrDrop(var3, var10);
            }
         }
      }

      return var5;
   }

   private static boolean hasTorchNearby(ServerLevel var0, BlockPos var1, int var2) {
      MutableBlockPos var3 = new MutableBlockPos();

      for (int var4 = -var2; var4 <= var2; var4++) {
         for (int var5 = -2; var5 <= 2; var5++) {
            for (int var6 = -var2; var6 <= var2; var6++) {
               var3.set(var1.getX() + var4, var1.getY() + var5, var1.getZ() + var6);
               if (var0.isLoaded(var3)) {
                  BlockState var7 = var0.getBlockState(var3);
                  if (var7.is(Blocks.TORCH)
                     || var7.is(Blocks.WALL_TORCH)
                     || var7.is(Blocks.SOUL_TORCH)
                     || var7.is(Blocks.SOUL_WALL_TORCH)
                     || var7.is(Blocks.LANTERN)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static void releaseScaffoldCrouch(BoryaEntity var0) {
      if (var0 != null && SCAFFOLD_DESCENDING.remove(var0.getUUID())) {
         try {
            var0.setShiftKeyDown(false);
         } catch (Throwable var2) {
         }
      }
   }

   private static void tryOpenWoodenTrapdoor(ServerLevel var0, BlockPos var1) {
      if (var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         if (var2.getBlock() instanceof TrapDoorBlock
            && !var2.is(Blocks.IRON_TRAPDOOR)
            && !Boolean.TRUE.equals(var2.getValue(TrapDoorBlock.OPEN))) {
            var0.setBlock(var1, (BlockState)var2.setValue(TrapDoorBlock.OPEN, true), 3);
            var0.playSound(null, var1, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7F, 1.0F);
         }
      }
   }

   public static void clearClimbGoal(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         ACTIVE_CLIMB_GOAL.remove(var1);
         CLIMB_PROGRESS.remove(var1);
         releaseScaffoldCrouch(var0);
      }
   }

   public static boolean isAnyClimbable(BlockState var0) {
      return isLadderOrScaffold(var0) || isWildVine(var0);
   }

   public static BlockPos findClimbApproachPos(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         BlockPos var2 = var1.immutable();

         label58:
         for (int var3 = 0; var3 < 24; var3++) {
            BlockPos var4 = var2.below();
            if (!var0.isLoaded(var4)) {
               break;
            }

            BlockState var5 = var0.getBlockState(var4);
            if (!isAnyClimbable(var5)) {
               if (var5.getCollisionShape(var0, var4).isEmpty() && var0.getFluidState(var4).isEmpty()) {
                  BlockPos var6 = var4;

                  for (int var7 = 0; var7 < 3; var7++) {
                     BlockPos var8 = var6.below();
                     if (!var0.isLoaded(var8)) {
                        break label58;
                     }

                     if (var0.getBlockState(var8).isFaceSturdy(var0, var8, Direction.UP)
                        && var0.getFluidState(var6).isEmpty()
                        && var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()) {
                        return var6.immutable();
                     }

                     var6 = var8;
                  }
               }
               break;
            }

            var2 = var4;
         }

         if (var0.getBlockState(var2.below()).isFaceSturdy(var0, var2.below(), Direction.UP) && var0.getFluidState(var2).isEmpty()) {
            return var2.immutable();
         }

         BlockPos var9 = findNearestNonVineFloor(var0, var2);
         return var9 != null ? var9 : var2.immutable();
      } else {
         return var1;
      }
   }

   public static void setExplicitClimbGoal(BoryaEntity var0, ServerLevel var1, BlockPos var2, long var3) {
      if (var0 != null && var1 != null && var2 != null) {
         UUID var5 = var0.getUUID();
         long var6 = var1.getGameTime();
         LADDER_EXIT_COOLDOWN.remove(var5);
         CLIMB_PROGRESS.remove(var5);
         BlockState var8 = var1.getBlockState(var2);
         if (!isAnyClimbable(var8)) {
            BlockPos var13 = var2.above();
            ACTIVE_CLIMB_GOAL.put(
               var5, new BoryaCaveEscapeHelper.ClimbGoal(var13.getX() + 0.5, var13.getY(), var13.getZ() + 0.5, var6 + var3, true, null)
            );
         } else {
            if (var2.getY() >= var0.getBlockY() - 1) {
               BlockPos var9 = var2.immutable();

               for (int var10 = 0; var10 < 24; var10++) {
                  BlockPos var11 = var9.above();
                  if (!var1.isLoaded(var11) || !isAnyClimbable(var1.getBlockState(var11))) {
                     break;
                  }

                  var9 = var11;
               }

               BlockPos var14 = findBestTopLedge(var1, var9, var9.getX() + 0.5, var9.getZ() + 0.5);
               if (var14 != null) {
                  ACTIVE_CLIMB_GOAL.put(
                     var5,
                     new BoryaCaveEscapeHelper.ClimbGoal(var14.getX() + 0.5, var14.getY(), var14.getZ() + 0.5, var6 + var3, true, var9)
                  );
               } else {
                  double var15 = Math.max(var2.getY() + 0.5, var9.getY());
                  ACTIVE_CLIMB_GOAL.put(
                     var5, new BoryaCaveEscapeHelper.ClimbGoal(var9.getX() + 0.5, var15, var9.getZ() + 0.5, var6 + var3, true, var9)
                  );
               }
            } else {
               ACTIVE_CLIMB_GOAL.put(
                  var5,
                  new BoryaCaveEscapeHelper.ClimbGoal(
                     var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, var6 + var3, true, var2.immutable()
                  )
               );
            }
         }
      }
   }

   private static void alignFacingToClimbable(BoryaEntity var0, BlockState var1) {
      if (var1 != null) {
         if (var1.is(Blocks.LADDER) && var1.hasProperty(LadderBlock.FACING)) {
            Direction var4 = ((Direction)var1.getValue(LadderBlock.FACING)).getOpposite();
            float var5 = var4.toYRot();
            var0.setYRot(var5);
            var0.yBodyRot = var5;
            var0.setYHeadRot(var5);
         } else {
            if (var1.is(Blocks.VINE)) {
               Direction var2 = null;
               if (var1.hasProperty(VineBlock.NORTH) && Boolean.TRUE.equals(var1.getValue(VineBlock.NORTH))) {
                  var2 = Direction.NORTH;
               } else if (var1.hasProperty(VineBlock.SOUTH) && Boolean.TRUE.equals(var1.getValue(VineBlock.SOUTH))) {
                  var2 = Direction.SOUTH;
               } else if (var1.hasProperty(VineBlock.EAST) && Boolean.TRUE.equals(var1.getValue(VineBlock.EAST))) {
                  var2 = Direction.EAST;
               } else if (var1.hasProperty(VineBlock.WEST) && Boolean.TRUE.equals(var1.getValue(VineBlock.WEST))) {
                  var2 = Direction.WEST;
               }

               if (var2 != null) {
                  float var3 = var2.toYRot();
                  var0.setYRot(var3);
                  var0.yBodyRot = var3;
                  var0.setYHeadRot(var3);
               }
            }
         }
      }
   }

   private static void tickLadderClimb(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      if (!BoryaFollowHelper.isStayMode(var0) && var0.getTarget() == null && !var0.isSleeping() && !var0.isPassenger()) {
         if (var2 < LADDER_EXIT_COOLDOWN.getOrDefault(var4, 0L)) {
            ACTIVE_CLIMB_GOAL.remove(var4);
            var0.setJumping(false);
            releaseScaffoldCrouch(var0);
         } else if (CoreBugFixHooks.isPhase8ExclusiveActive(var0) && !BoryaPortalAndSleepHelper.isSleepActive(var0)) {
            ACTIVE_CLIMB_GOAL.remove(var4);
            var0.setJumping(false);
            releaseScaffoldCrouch(var0);
         } else {
            boolean var5 = BoryaFollowHelper.isFollowingPlayer(var0) || PENDING_CALL_RESCUE.containsKey(var4);
            boolean var6 = var0.вПутиДомой();
            BoryaCaveEscapeHelper.ClimbGoal var7 = ACTIVE_CLIMB_GOAL.get(var4);
            if (var7 != null && var2 > var7.expiresTick) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               var7 = null;
            }

            Vec3 var8 = GhastAndCommandFixes.getComeHereSpotTarget(var0);
            Vec3 var9 = BoryaPingHelper.getActivePingTargetVec(var0, var1);
            boolean var10 = false;
            boolean var11 = false;
            boolean var12 = false;
            boolean var13 = false;
            BlockPos var14 = null;
            double var15;
            double var17;
            double var19;
            if (var7 != null && var7.explicitVineAllowed) {
               var10 = true;
               var13 = true;
               var14 = var7.preferredColumn;
               var15 = var7.x;
               var17 = var7.y;
               var19 = var7.z;
            } else if (var8 != null) {
               var11 = true;
               var13 = true;
               var15 = var8.x;
               var17 = var8.y;
               var19 = var8.z;
            } else if (var9 != null) {
               var12 = true;
               var13 = true;
               var15 = var9.x;
               var17 = var9.y;
               var19 = var9.z;
            } else if (var5) {
               ServerPlayer var69 = resolveOwnerOrNearestInLevel(var0, var1, 96.0);
               if (var69 == null) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               var15 = var69.getX();
               var17 = var69.getY();
               var19 = var69.getZ();
               boolean var72 = isWildVine(var1.getBlockState(var0.blockPosition())) || isWildVine(var1.getBlockState(var0.blockPosition().above()));
               double var74 = Math.hypot(var15 - var0.getX(), var19 - var0.getZ());
               var13 = var72 && var17 - var0.getY() >= 1.8 && var74 <= 4.5;
               ACTIVE_CLIMB_GOAL.remove(var4);
            } else if (var6) {
               HomeMemory.Дом var68 = var0.дом() != null ? var0.дом().дом() : null;
               if (var68 == null) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               var15 = var68.x();
               var17 = var68.низ() + 1.0;
               var19 = var68.z();
               var13 = false;
               ACTIVE_CLIMB_GOAL.remove(var4);
            } else {
               BlockPos var21 = null;

               try {
                  Path var22 = var0.getNavigation().getPath();
                  if (var22 != null && !var22.isDone()) {
                     var21 = var22.getTarget();
                  }
               } catch (Throwable var66) {
               }

               if (var21 == null) {
                  try {
                     var21 = var0.цельХода();
                  } catch (Throwable var65) {
                  }
               }

               if (var21 != null) {
                  var15 = var21.getX() + 0.5;
                  var17 = var21.getY();
                  var19 = var21.getZ() + 0.5;
                  var13 = var1.isLoaded(var21) && isWildVine(var1.getBlockState(var21));
               } else if (var7 != null) {
                  var15 = var7.x;
                  var17 = var7.y;
                  var19 = var7.z;
                  var13 = var7.explicitVineAllowed;
                  var14 = var7.preferredColumn;
               } else {
                  ServerPlayer var71 = resolveOwnerOrNearestInLevel(var0, var1, 18.0);
                  BlockPos var23 = var0.blockPosition();
                  boolean var24 = isAnyClimbable(var1.getBlockState(var23))
                     || isAnyClimbable(var1.getBlockState(var23.above()))
                     || isAnyClimbable(var1.getBlockState(var23.north()))
                     || isAnyClimbable(var1.getBlockState(var23.south()))
                     || isAnyClimbable(var1.getBlockState(var23.east()))
                     || isAnyClimbable(var1.getBlockState(var23.west()));
                  if (var71 == null
                     || !var24
                     || !(var71.getY() - var0.getY() >= 1.2)
                     || !(Math.hypot(var71.getX() - var0.getX(), var71.getZ() - var0.getZ()) <= 14.0)) {
                     ACTIVE_CLIMB_GOAL.remove(var4);
                     releaseScaffoldCrouch(var0);
                     return;
                  }

                  var15 = var71.getX();
                  var17 = var71.getY();
                  var19 = var71.getZ();
                  boolean var25 = isWildVine(var1.getBlockState(var23)) || isWildVine(var1.getBlockState(var23.above()));
                  var13 = var25 && var17 - var0.getY() >= 1.8 && Math.hypot(var15 - var0.getX(), var19 - var0.getZ()) <= 4.5;
               }
            }

            BlockPos var70 = var0.blockPosition();
            BlockState var73 = var1.getBlockState(var70);
            BlockState var75 = var1.getBlockState(var70.above());
            BlockState var76 = var1.getBlockState(var70.below());
            double var77 = var17 - var0.getY();
            double var27 = Math.hypot(var15 - var0.getX(), var19 - var0.getZ());
            boolean var29 = var10 || var11 || var12;
            if (var10 && var27 <= 1.25 && Math.abs(var77) <= 0.85) {
               if (!isAnyClimbable(var73) && var0.onGround()) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  CLIMB_PROGRESS.remove(var4);
                  releaseScaffoldCrouch(var0);
                  return;
               }

               if (isWildVine(var73) || isWildVine(var75)) {
                  BlockPos var30 = isWildVine(var73) ? var70 : var70.above();
                  BlockPos var31 = findBestTopLedge(var1, var30, var15, var19);
                  if (var31 == null) {
                     try {
                        var0.stop();
                     } catch (Throwable var59) {
                     }

                     var0.getNavigation().stop();
                     alignFacingToClimbable(var0, var1.getBlockState(var30));
                     double var80 = var30.getX() + 0.5 - var0.getX();
                     double var81 = var30.getZ() + 0.5 - var0.getZ();
                     var0.setDeltaMovement(var80 * 0.18, 0.02, var81 * 0.18);
                     var0.fallDistance = 0.0F;
                     var0.hurtMarked = true;
                     return;
                  }
               }
            }

            boolean var78 = isClimbable(var73, var13) || isClimbable(var75, var13);
            boolean var79 = !var78 && isClimbable(var76, var13) && findBestTopLedge(var1, var70.below(), var15, var19) != null;
            boolean var32 = var73.is(Blocks.SCAFFOLDING)
               || var75.is(Blocks.SCAFFOLDING)
               || var1.getBlockState(var70.north()).is(Blocks.SCAFFOLDING)
               || var1.getBlockState(var70.south()).is(Blocks.SCAFFOLDING)
               || var1.getBlockState(var70.east()).is(Blocks.SCAFFOLDING)
               || var1.getBlockState(var70.west()).is(Blocks.SCAFFOLDING);
            boolean var33 = var73.is(Blocks.LADDER)
               || var75.is(Blocks.LADDER)
               || var76.is(Blocks.LADDER)
               || var1.getBlockState(var70.north()).is(Blocks.LADDER)
               || var1.getBlockState(var70.south()).is(Blocks.LADDER)
               || var1.getBlockState(var70.east()).is(Blocks.LADDER)
               || var1.getBlockState(var70.west()).is(Blocks.LADDER);
            boolean var34;
            if (!var78 && !var79) {
               var34 = !var29 && !var32 && !var33 ? var77 >= 1.45 : var77 >= 0.7;
            } else {
               BlockPos var35 = isClimbable(var73, var13) ? var70 : (isClimbable(var75, var13) ? var70.above() : var70.below());
               var34 = var77 >= 0.2 || var77 >= -0.55 && (var79 || !isClimbable(var1.getBlockState(var35.above()), var13));
            }

            boolean var82 = !var34 && (var29 ? var77 <= -1.35 : var77 <= -1.75);
            if (!var34 && !var82) {
               if ((isWildVine(var73) || isWildVine(var75)) && !var10) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  BlockPos var86 = findBestNonVineFloorToward(var1, var70, var15, var19);
                  if (var86 != null) {
                     double var90 = var86.getX() + 0.5 - var0.getX();
                     double var99 = var86.getZ() + 0.5 - var0.getZ();
                     double var109 = Math.max(0.25, Math.hypot(var90, var99));
                     var0.move(MoverType.SELF, new Vec3(var90 / var109 * 0.28, 0.08, var99 / var109 * 0.28));
                     var0.setDeltaMovement(var90 / var109 * 0.3, 0.22, var99 / var109 * 0.3);
                     var0.hurtMarked = true;
                  } else {
                     if (var73.is(Blocks.VINE)) {
                        var1.destroyBlock(var70, false, var0);
                     }

                     if (var75.is(Blocks.VINE)) {
                        var1.destroyBlock(var70.above(), false, var0);
                     }
                  }

                  LADDER_EXIT_COOLDOWN.put(var4, var2 + 10L);
               } else {
                  if (!var10) {
                     ACTIVE_CLIMB_GOAL.remove(var4);
                  }

                  var0.setJumping(false);
                  releaseScaffoldCrouch(var0);
               }
            } else if ((isWildVine(var73) || isWildVine(var75)) && !var13) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               releaseScaffoldCrouch(var0);
               BlockPos var85 = findBestNonVineFloorToward(var1, var70, var15, var19);
               if (var85 != null) {
                  double var89 = var85.getX() + 0.5 - var0.getX();
                  double var98 = var85.getZ() + 0.5 - var0.getZ();
                  double var108 = Math.max(0.25, Math.hypot(var89, var98));
                  var0.move(MoverType.SELF, new Vec3(var89 / var108 * 0.28, 0.08, var98 / var108 * 0.28));
                  var0.setDeltaMovement(var89 / var108 * 0.3, 0.22, var98 / var108 * 0.3);
                  var0.hurtMarked = true;
               } else {
                  if (var73.is(Blocks.VINE)) {
                     var1.destroyBlock(var70, false, var0);
                  }

                  if (var75.is(Blocks.VINE)) {
                     var1.destroyBlock(var70.above(), false, var0);
                  }
               }

               LADDER_EXIT_COOLDOWN.put(var4, var2 + 10L);
            } else if (var34 && (var78 || var79)) {
               BlockPos var36 = isClimbable(var73, var13) ? var70 : (isClimbable(var75, var13) ? var70.above() : var70.below());
               BlockState var37 = var1.getBlockState(var36);
               boolean var38 = !var79 && isClimbable(var1.getBlockState(var36.above()), var13);
               if (isClimbStalled(var4, var0.getY(), var2)) {
                  ACTIVE_CLIMB_GOAL.remove(var4);
                  releaseScaffoldCrouch(var0);
                  BlockPos var94 = !var38 ? findBestTopLedge(var1, var36, var15, var19) : null;
                  if (var94 != null) {
                     var0.setJumping(false);
                     var0.teleportTo(var94.getX() + 0.5, var94.getY() + 0.05, var94.getZ() + 0.5);
                     var0.setDeltaMovement(0.0, 0.0, 0.0);
                     var0.fallDistance = 0.0F;
                     var0.hurtMarked = true;
                     LADDER_EXIT_COOLDOWN.put(var4, var2 + 26L);
                  } else {
                     BlockPos var101 = findNearestNonVineFloor(var1, var70);
                     if (var101 != null) {
                        double var103 = var101.getX() + 0.5 - var0.getX();
                        double var113 = var101.getZ() + 0.5 - var0.getZ();
                        double var45 = Math.max(0.25, Math.hypot(var103, var113));
                        var0.setDeltaMovement(var103 / var45 * 0.28, 0.12, var113 / var45 * 0.28);
                        var0.hurtMarked = true;
                     }

                     LADDER_EXIT_COOLDOWN.put(var4, var2 + 35L);
                  }
               } else {
                  releaseScaffoldCrouch(var0);
                  if (!var5 && !var6 && !var10 && !var11 && !var12) {
                     ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 45L, var13, var14));
                  }

                  try {
                     var0.stop();
                  } catch (Throwable var60) {
                  }

                  var0.getNavigation().stop();
                  tryOpenWoodenTrapdoor(var1, var36.above());
                  tryOpenWoodenTrapdoor(var1, var36.above(2));
                  alignFacingToClimbable(var0, var37);
                  if (!var38) {
                     BlockPos var39 = findBestTopLedge(var1, var36, var15, var19);
                     if (var39 != null) {
                        double var100 = var39.getX() + 0.5 - var0.getX();
                        double var110 = var39.getZ() + 0.5 - var0.getZ();
                        double var115 = Math.hypot(var100, var110);
                        double var120 = Math.max(0.2, var115);
                        double var48 = var36.getX() + 0.5 - var0.getX();
                        double var50 = var36.getZ() + 0.5 - var0.getZ();
                        var0.setShiftKeyDown(false);
                        var0.setJumping(true);
                        var0.setOnGround(false);
                        var0.hasImpulse = true;
                        if (var0.getY() < var39.getY() - 0.06) {
                           double var52 = Math.min(0.26, Math.max(0.14, var39.getY() + 0.08 - var0.getY()));
                           boolean var54 = var0.getY() >= var39.getY() - 0.3;
                           double var55 = var54 ? var100 / var120 * 0.14 : var48 * 0.22;
                           double var57 = var54 ? var110 / var120 * 0.14 : var50 * 0.22;
                           var0.move(MoverType.SELF, new Vec3(var55, var52, var57));
                           var0.setDeltaMovement(var55, 0.22, var57);
                        } else {
                           double var126 = Math.min(0.3, var115);
                           var0.move(MoverType.SELF, new Vec3(var100 / var120 * var126, 0.04, var110 / var120 * var126));
                           var0.setDeltaMovement(var100 / var120 * 0.26, 0.08, var110 / var120 * 0.26);
                        }

                        var0.fallDistance = 0.0F;
                        var0.hurtMarked = true;
                        double var127 = Math.hypot(var39.getX() + 0.5 - var0.getX(), var39.getZ() + 0.5 - var0.getZ());
                        if (var0.getY() >= var39.getY() - 0.1 && var127 <= 0.65) {
                           var0.setJumping(false);
                           LADDER_EXIT_COOLDOWN.put(var4, var2 + 26L);
                           ACTIVE_CLIMB_GOAL.remove(var4);
                           CLIMB_PROGRESS.remove(var4);
                        }

                        return;
                     }

                     if (var37.is(Blocks.SCAFFOLDING)
                        && var1.getBlockState(var36.above()).getCollisionShape(var1, var36.above()).isEmpty()
                        && var1.getBlockState(var36.above(2)).getCollisionShape(var1, var36.above(2)).isEmpty()) {
                        double var40 = var36.getX() + 0.5 - var0.getX();
                        double var42 = var36.getZ() + 0.5 - var0.getZ();
                        double var44 = var36.getY() + 1.04;
                        double var46 = Math.min(0.26, Math.max(0.1, var44 - var0.getY()));
                        var0.setShiftKeyDown(false);
                        var0.setJumping(true);
                        var0.setOnGround(false);
                        var0.hasImpulse = true;
                        var0.move(MoverType.SELF, new Vec3(var40 * 0.24, var46, var42 * 0.24));
                        var0.setDeltaMovement(var40 * 0.18, 0.24, var42 * 0.18);
                        var0.fallDistance = 0.0F;
                        var0.hurtMarked = true;
                        if (var0.getY() >= var36.getY() + 0.96) {
                           var0.setJumping(false);
                           LADDER_EXIT_COOLDOWN.put(var4, var2 + 18L);
                           ACTIVE_CLIMB_GOAL.remove(var4);
                           CLIMB_PROGRESS.remove(var4);
                        }

                        return;
                     }
                  }

                  double var93 = var36.getX() + 0.5 - var0.getX();
                  double var41 = var36.getZ() + 0.5 - var0.getZ();
                  boolean var43 = var37.is(Blocks.SCAFFOLDING) || var75.is(Blocks.SCAFFOLDING);
                  var0.setShiftKeyDown(false);
                  var0.setJumping(true);
                  var0.setOnGround(false);
                  var0.hasImpulse = true;
                  if (var43) {
                     var0.getJumpControl().jump();
                     var0.move(MoverType.SELF, new Vec3(var93 * 0.25, 0.26, var41 * 0.25));
                     var0.setDeltaMovement(var93 * 0.24, 0.3, var41 * 0.24);
                  } else {
                     var0.move(MoverType.SELF, new Vec3(var93 * 0.24, 0.22, var41 * 0.24));
                     var0.setDeltaMovement(var93 * 0.18, 0.22, var41 * 0.18);
                  }

                  var0.fallDistance = 0.0F;
                  var0.hurtMarked = true;
               }
            } else if (!var82 || !isClimbable(var73, var13) && !isClimbable(var76, var13)) {
               releaseScaffoldCrouch(var0);
               boolean var84 = (var32 || var33) && var34 && var27 <= 14.0 && var77 >= 0.7;
               boolean var88 = (var29 || var5 || var6 || ACTIVE_CLIMB_GOAL.containsKey(var4) || var84)
                  && Math.abs(var77) >= (!var29 && !var32 && !var33 ? 1.5 : 0.7)
                  && (var29 || var32 || var33 || var27 <= 24.0 || !var1.canSeeSky(var70.above()));
               if (var88) {
                  boolean var92 = var10 || var29 && var13;
                  if (var34) {
                     BlockPos var96 = findPreferredClimbBase(var1, var14, var70, var92);
                     if (var96 == null) {
                        var96 = findUpwardLadderBase(var1, var70, 2, var15, var19, var92, var29);
                     }

                     if (var96 != null
                        && var96.distSqr(var70) <= 6.25
                        && var96.getY() - var70.getY() >= -1
                        && var96.getY() - var70.getY() <= 2) {
                        try {
                           var0.stop();
                        } catch (Throwable var62) {
                        }

                        var0.getNavigation().stop();
                        BlockState var102 = var1.getBlockState(var96);
                        alignFacingToClimbable(var0, var102);
                        var0.setShiftKeyDown(false);
                        double var107 = var96.getX() + 0.5 - var0.getX();
                        double var114 = var96.getZ() + 0.5 - var0.getZ();
                        double var119 = Math.max(0.2, Math.hypot(var107, var114));
                        if ((var102.is(Blocks.SCAFFOLDING) || var102.is(Blocks.LADDER) || isWildVine(var102))
                           && var96.getY() <= var70.getY()) {
                           var0.setJumping(false);
                           double var123 = Math.min(0.24, var119);
                           var0.move(MoverType.SELF, new Vec3(var107 / var119 * var123, 0.04, var114 / var119 * var123));
                           var0.setDeltaMovement(var107 / var119 * 0.28, Math.max(0.04, var0.getDeltaMovement().y), var114 / var119 * 0.28);
                        } else {
                           var0.setJumping(true);
                           var0.getJumpControl().jump();
                           double var47 = var96.getY() > var70.getY() ? 0.42 : 0.26;
                           double var49 = Math.min(0.22, var119);
                           var0.move(MoverType.SELF, new Vec3(var107 / var119 * var49, 0.14, var114 / var119 * var49));
                           var0.setDeltaMovement(var107 / var119 * 0.28, var47, var114 / var119 * 0.28);
                        }

                        var0.fallDistance = 0.0F;
                        var0.hurtMarked = true;
                        return;
                     }
                  }

                  long var97 = var29 ? 6L : 10L;
                  if (var2 % var97 == 0L) {
                     if (var34) {
                        BlockPos var105 = findPreferredClimbBase(var1, var14, var70, var92);
                        if (var105 == null) {
                           var105 = findUpwardLadderBase(var1, var70, 12, var15, var19, var92, var29);
                        }

                        if (var105 != null) {
                           double var111 = Math.hypot(var105.getX() + 0.5 - var15, var105.getZ() + 0.5 - var19);
                           if (!var29 && var111 > var27 + 10.0 && var1.canSeeSky(var70.above())) {
                              return;
                           }

                           if (!var5 && !var6 && !var10 && !var11 && !var12) {
                              ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 50L, var13, var14));
                           }

                           if (var105.distSqr(var70) <= 6.25
                              && var105.getY() - var70.getY() >= -1
                              && var105.getY() - var70.getY() <= 2) {
                              try {
                                 var0.stop();
                              } catch (Throwable var64) {
                              }

                              var0.getNavigation().stop();
                              var0.setShiftKeyDown(false);
                              var0.setJumping(true);
                              double var117 = var105.getX() + 0.5 - var0.getX();
                              double var121 = var105.getZ() + 0.5 - var0.getZ();
                              double var124 = Math.max(0.2, Math.hypot(var117, var121));
                              double var125 = var105.getY() > var70.getY() ? 0.42 : 0.26;
                              var0.setDeltaMovement(var117 / var124 * 0.28, var125, var121 / var124 * 0.28);
                              var0.hurtMarked = true;
                           } else {
                              BlockPos var116 = findClimbApproachPos(var1, var105);
                              CoreBugFixHooks.navigateToWorkTarget(var0, var1, var116 != null ? var116 : var105, 1.22);
                           }
                        }
                     } else if (var82) {
                        BlockPos var106 = findDownwardLadderTop(var1, var70, 12, var15, var19, var92);
                        if (var106 != null) {
                           double var112 = Math.hypot(var106.getX() + 0.5 - var15, var106.getZ() + 0.5 - var19);
                           if (!var29 && var112 > var27 + 10.0 && var1.canSeeSky(var70.above())) {
                              return;
                           }

                           if (!var5 && !var6 && !var10 && !var11 && !var12) {
                              ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 50L, var13, var14));
                           }

                           tryOpenWoodenTrapdoor(var1, var106);
                           tryOpenWoodenTrapdoor(var1, var106.above());
                           if (var106.distSqr(var70) <= 4.0 && Math.abs(var106.getY() - (var70.getY() - 1)) <= 1) {
                              try {
                                 var0.stop();
                              } catch (Throwable var63) {
                              }

                              var0.getNavigation().stop();
                              if (var1.getBlockState(var106).is(Blocks.SCAFFOLDING)) {
                                 var0.setShiftKeyDown(true);
                                 SCAFFOLD_DESCENDING.add(var4);
                              }

                              double var118 = var106.getX() + 0.5 - var0.getX();
                              double var122 = var106.getZ() + 0.5 - var0.getZ();
                              var0.setDeltaMovement(var118 * 0.24, -0.16, var122 * 0.24);
                              var0.hurtMarked = true;
                           } else {
                              CoreBugFixHooks.navigateToWorkTarget(var0, var1, var106.above(), 1.18);
                           }
                        }
                     }
                  }
               }
            } else if (isClimbStalled(var4, var0.getY(), var2)) {
               ACTIVE_CLIMB_GOAL.remove(var4);
               releaseScaffoldCrouch(var0);
               LADDER_EXIT_COOLDOWN.put(var4, var2 + 100L);
            } else {
               if (!var5 && !var6 && !var10 && !var11 && !var12) {
                  ACTIVE_CLIMB_GOAL.put(var4, new BoryaCaveEscapeHelper.ClimbGoal(var15, var17, var19, var2 + 45L, var13, var14));
               }

               try {
                  var0.stop();
               } catch (Throwable var61) {
               }

               var0.getNavigation().stop();
               BlockPos var83 = isClimbable(var73, var13) ? var70 : var70.below();
               BlockState var87 = var1.getBlockState(var83);
               tryOpenWoodenTrapdoor(var1, var70);
               tryOpenWoodenTrapdoor(var1, var70.below());
               alignFacingToClimbable(var0, var87);
               boolean var91 = var73.is(Blocks.SCAFFOLDING) || var76.is(Blocks.SCAFFOLDING);
               if (var91) {
                  var0.setShiftKeyDown(true);
                  SCAFFOLD_DESCENDING.add(var4);
               } else {
                  releaseScaffoldCrouch(var0);
               }

               double var95 = var83.getX() + 0.5 - var0.getX();
               double var104 = var83.getZ() + 0.5 - var0.getZ();
               var0.setDeltaMovement(var95 * 0.22, -0.18, var104 * 0.22);
               var0.fallDistance = 0.0F;
               var0.hurtMarked = true;
            }
         }
      } else {
         ACTIVE_CLIMB_GOAL.remove(var4);
         releaseScaffoldCrouch(var0);
      }
   }

   private static boolean isBamboo(BlockState var0) {
      return var0 != null && (var0.is(Blocks.BAMBOO) || var0.is(Blocks.BAMBOO_SAPLING));
   }

   private static boolean isNaturalWildBamboo(ServerLevel var0, BoryaEntity var1, BlockPos var2) {
      if (var0.isLoaded(var2) && isBamboo(var0.getBlockState(var2))) {
         if (TargetedMineLogic.isProtectedHouseBlock(var0, var1, var2, true)) {
            return false;
         }

         BlockPos var3 = var2;

         for (int var4 = 0; var4 < 16; var4++) {
            BlockPos var5 = var3.below();
            if (!var0.isLoaded(var5)) {
               return false;
            }

            BlockState var6 = var0.getBlockState(var5);
            if (!isBamboo(var6)) {
               return var6.is(BlockTags.DIRT)
                  || var6.is(Blocks.GRASS_BLOCK)
                  || var6.is(Blocks.PODZOL)
                  || var6.is(Blocks.COARSE_DIRT)
                  || var6.is(Blocks.MYCELIUM)
                  || var6.is(Blocks.MUD)
                  || var6.is(Blocks.GRAVEL)
                  || var6.is(Blocks.SAND)
                  || var6.is(Blocks.RED_SAND);
            }

            var3 = var5;
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean tickBambooNavigation(BoryaEntity var0, ServerLevel var1, UUID var2, long var3) {
      if (!BoryaFollowHelper.isStayMode(var0)
         && var0.getTarget() == null
         && !var0.isSleeping()
         && !var0.isPassenger()
         && !ElytraFlightHelper.isFlying(var0)
         && !var0.isInLava()) {
         BlockPos var5 = var0.blockPosition();
         if (!var1.isLoaded(var5)) {
            return false;
         }

         boolean var6 = isBamboo(var1.getBlockState(var5)) || isBamboo(var1.getBlockState(var5.above()));
         if (!var6) {
            for (Direction var8 : Plane.HORIZONTAL) {
               BlockPos var9 = var5.relative(var8);
               if (var1.isLoaded(var9) && (isBamboo(var1.getBlockState(var9)) || isBamboo(var1.getBlockState(var9.above())))) {
                  var6 = true;
                  break;
               }
            }
         }

         if (!var6) {
            BAMBOO_STUCK_STATE.remove(var2);
            return false;
         }

         ServerPlayer var11 = resolveOwnerOrNearestInLevel(var0, var1, 36.0);
         double var34;
         double var35;
         if (var11 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var0.distanceToSqr(var11) >= 9.0)) {
            if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
               BAMBOO_STUCK_STATE.remove(var2);
               return false;
            }

            HomeMemory.Дом var12 = var0.дом().дом();
            var34 = var12.x();
            var35 = var12.z();
         } else {
            var34 = var11.getX();
            var35 = var11.getZ();
         }

         double var36 = var34 - var0.getX();
         double var14 = var35 - var0.getZ();
         double var16 = Math.hypot(var36, var14);
         if (!(var16 < 2.2) && !(var16 > 40.0)) {
            double[] var18 = BAMBOO_STUCK_STATE.get(var2);
            if (var18 != null && !(Math.hypot(var0.getX() - var18[0], var0.getZ() - var18[1]) > 1.1) && var3 - (long)var18[2] <= 120L) {
               long var19 = var3 - (long)var18[2];
               if (var19 < 10L && !var0.horizontalCollision) {
                  return false;
               }

               BlockPos var21 = null;
               double var22 = var16 + 0.8;

               for (int var24 = -2; var24 <= 2; var24++) {
                  for (int var25 = -2; var25 <= 2; var25++) {
                     if (var24 != 0 || var25 != 0) {
                        for (int var26 = 1; var26 >= -1; var26--) {
                           BlockPos var27 = var5.offset(var24, var26, var25);
                           if (var1.isLoaded(var27)) {
                              BlockState var28 = var1.getBlockState(var27);
                              BlockState var29 = var1.getBlockState(var27.above());
                              BlockState var30 = var1.getBlockState(var27.below());
                              if (!isBamboo(var28)
                                 && !isBamboo(var29)
                                 && !isBamboo(var30)
                                 && var28.getCollisionShape(var1, var27).isEmpty()
                                 && var29.getCollisionShape(var1, var27.above()).isEmpty()
                                 && !var30.getCollisionShape(var1, var27.below()).isEmpty()
                                 && var1.getFluidState(var27).isEmpty()
                                 && var1.getFluidState(var27.below()).isEmpty()) {
                                 double var31 = Math.hypot(var27.getX() + 0.5 - var34, var27.getZ() + 0.5 - var35);
                                 if (var31 < var22) {
                                    var22 = var31;
                                    var21 = var27.immutable();
                                 }
                                 break;
                              }
                           }
                        }
                     }
                  }
               }

               if (var21 != null && var19 < 18L) {
                  double var38 = var21.getX() + 0.5 - var0.getX();
                  double var41 = var21.getZ() + 0.5 - var0.getZ();
                  double var44 = Math.max(0.2, Math.hypot(var38, var41));
                  double var47 = var21.getY() > var5.getY() && var0.onGround() ? 0.42 : 0.04;
                  var0.setJumping(false);
                  var0.move(MoverType.SELF, new Vec3(var38 / var44 * 0.32, var47 > 0.2 ? 0.16 : 0.02, var41 / var44 * 0.32));
                  var0.setDeltaMovement(var38 / var44 * 0.26, var47, var41 / var44 * 0.26);
                  var0.hurtMarked = true;
                  var0.getNavigation().moveTo(var21.getX() + 0.5, var21.getY(), var21.getZ() + 0.5, 1.22);
                  PIT_ACTION_COOLDOWN.put(var2, var3 + 8L);
                  return true;
               }

               Direction var37 = Direction.getApproximateNearest(var36, 0.0, var14);
               if (var37.getAxis().isVertical()) {
                  var37 = Direction.NORTH;
               }

               BlockPos[] var39 = new BlockPos[]{
                  var5,
                  var5.above(),
                  var5.relative(var37),
                  var5.relative(var37).above(),
                  var5.relative(var37.getClockWise()),
                  var5.relative(var37.getCounterClockWise())
               };

               for (BlockPos var45 : var39) {
                  if (isNaturalWildBamboo(var1, var0, var45)) {
                     var0.swing(InteractionHand.MAIN_HAND);
                     var1.destroyBlock(var45, true, var0);
                     var0.setJumping(false);
                     double var46 = var36 / var16;
                     double var32 = var14 / var16;
                     var0.move(MoverType.SELF, new Vec3(var46 * 0.28, 0.02, var32 * 0.28));
                     var0.setDeltaMovement(var46 * 0.26, Math.max(0.02, var0.getDeltaMovement().y), var32 * 0.26);
                     var0.hurtMarked = true;
                     PIT_ACTION_COOLDOWN.put(var2, var3 + 10L);
                     BAMBOO_STUCK_STATE.put(var2, new double[]{var0.getX(), var0.getZ(), var3});
                     return true;
                  }
               }

               return false;
            } else {
               BAMBOO_STUCK_STATE.put(var2, new double[]{var0.getX(), var0.getZ(), var3});
               return false;
            }
         } else {
            BAMBOO_STUCK_STATE.remove(var2);
            return false;
         }
      } else {
         BAMBOO_STUCK_STATE.remove(var2);
         return false;
      }
   }

   private static boolean isFenceOrWall(BlockState var0) {
      return var0 != null && !var0.isAir() && (var0.is(BlockTags.FENCES) || var0.is(BlockTags.WALLS));
   }

   private static boolean isCarpetToppedFence(ServerLevel var0, BlockPos var1) {
      if (var0.isLoaded(var1) && isFenceOrWall(var0.getBlockState(var1))) {
         BlockState var2 = var0.getBlockState(var1.above());
         BlockState var3 = var0.getBlockState(var1.above(2));
         return var2.is(BlockTags.WOOL_CARPETS)
            && var3.getCollisionShape(var0, var1.above(2)).isEmpty()
            && var0.getFluidState(var1.above(2)).isEmpty();
      } else {
         return false;
      }
   }

   private static boolean isSafeFenceLanding(ServerLevel var0, BlockPos var1) {
      if (var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         return !isFenceOrWall(var2) && !isFenceOrWall(var3)
            ? var2.getCollisionShape(var0, var1).isEmpty()
               && var3.getCollisionShape(var0, var1.above()).isEmpty()
               && var0.getFluidState(var1).isEmpty()
               && var0.getFluidState(var1.below()).isEmpty()
               && !var4.isAir()
               && !var4.getCollisionShape(var0, var1.below()).isEmpty()
               && !var4.is(Blocks.MAGMA_BLOCK)
               && !var4.is(Blocks.CAMPFIRE)
               && !var4.is(Blocks.SOUL_CAMPFIRE)
               && !var4.is(Blocks.CACTUS)
            : false;
      } else {
         return false;
      }
   }

   private static BlockPos findFenceOutsideLanding(ServerLevel var0, BlockPos var1, BlockPos var2, double var3, double var5) {
      BlockPos var7 = null;
      double var8 = Double.MAX_VALUE;

      for (Direction var11 : Plane.HORIZONTAL) {
         BlockPos var12 = var1.relative(var11);
         if (!var12.equals(var2)) {
            for (int var13 = 0; var13 >= -1; var13--) {
               BlockPos var14 = var12.above(var13);
               if (isSafeFenceLanding(var0, var14)) {
                  double var15 = (var14.getX() + 0.5 - var3) * (var14.getX() + 0.5 - var3)
                     + (var14.getZ() + 0.5 - var5) * (var14.getZ() + 0.5 - var5);
                  double var17 = (var2.getX() + 0.5 - var3) * (var2.getX() + 0.5 - var3)
                     + (var2.getZ() + 0.5 - var5) * (var2.getZ() + 0.5 - var5);
                  if (var15 < var17 + 1.5 && var15 < var8) {
                     var8 = var15;
                     var7 = var14.immutable();
                  }
                  break;
               }
            }
         }
      }

      return var7;
   }

   private static BlockState consumeOneCarpetFromBag(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return null;
      }

      for (int var2 = 0; var2 < var1.getContainerSize(); var2++) {
         ItemStack var3 = var1.getItem(var2);
         if (!var3.isEmpty() && var3.is(ItemTags.WOOL_CARPETS) && var3.getItem() instanceof BlockItem var4) {
            var3.shrink(1);
            if (var3.isEmpty()) {
               var1.setItem(var2, ItemStack.EMPTY);
            }

            var1.setChanged();
            return var4.getBlock().defaultBlockState();
         }
      }

      return null;
   }

   private static void tickFenceCleanup(BoryaEntity var0, ServerLevel var1, UUID var2, long var3) {
      BoryaCaveEscapeHelper.TempFenceStep var5 = TEMP_FENCE_STEP.get(var2);
      if (var5 != null) {
         double var6 = Math.hypot(var0.getX() - (var5.pos.getX() + 0.5), var0.getZ() - (var5.pos.getZ() + 0.5));
         if (var6 >= 1.35 || var3 - var5.placedTick >= 36L) {
            TEMP_FENCE_STEP.remove(var2);
            if (var1.isLoaded(var5.pos) && var1.getBlockState(var5.pos).is(var5.state.getBlock())) {
               var1.setBlock(var5.pos, Blocks.AIR.defaultBlockState(), 3);
               var1.playSound(null, var5.pos, var5.state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.55F, 1.0F);
               if (var5.refundStack != null && !var5.refundStack.isEmpty()) {
                  AddonBoryaState.stowOrDrop(var0, var5.refundStack.copy());
               }
            }
         }
      }

      BoryaCaveEscapeHelper.PendingFenceRestore var9 = PENDING_FENCE_RESTORE.get(var2);
      if (var9 != null) {
         double var7 = Math.hypot(var0.getX() - (var9.pos.getX() + 0.5), var0.getZ() - (var9.pos.getZ() + 0.5));
         if (var7 >= 1.25 && var3 - var9.brokenTick >= 6L || var3 - var9.brokenTick >= 36L) {
            PENDING_FENCE_RESTORE.remove(var2);
            if (var1.isLoaded(var9.pos) && var1.getBlockState(var9.pos).isAir()) {
               var1.setBlock(var9.pos, var9.state, 3);
               var1.playSound(null, var9.pos, var9.state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.65F, 1.0F);
            }
         }
      }
   }

   private static boolean tickFencePenEscape(BoryaEntity var0, ServerLevel var1, UUID var2, long var3) {
      tickFenceCleanup(var0, var1, var2, var3);
      if (!BoryaFollowHelper.isStayMode(var0)
         && var0.getTarget() == null
         && !var0.isSleeping()
         && !var0.isPassenger()
         && !ElytraFlightHelper.isFlying(var0)
         && !var0.isInLava()) {
         ServerPlayer var9 = resolveOwnerOrNearestInLevel(var0, var1, 28.0);
         double var5;
         double var7;
         if (var9 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var0.distanceToSqr(var9) >= 9.0)) {
            if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
               FENCE_STUCK_STATE.remove(var2);
               return false;
            }

            HomeMemory.Дом var10 = var0.дом().дом();
            var5 = var10.x();
            var7 = var10.z();
         } else {
            var5 = var9.getX();
            var7 = var9.getZ();
         }

         double var34 = Math.hypot(var5 - var0.getX(), var7 - var0.getZ());
         if (!(var34 < 2.6) && !(var34 > 28.0)) {
            BlockPos var12 = var0.blockPosition();
            Direction var13 = Direction.getApproximateNearest(var5 - var0.getX(), 0.0, var7 - var0.getZ());
            if (var13.getAxis().isVertical()) {
               var13 = Direction.NORTH;
            }

            BlockPos var14 = null;
            BlockPos var15 = null;
            Direction[] var16 = new Direction[]{var13, var13.getClockWise(), var13.getCounterClockWise(), var13.getOpposite()};

            for (Direction var20 : var16) {
               for (int var21 = 1; var21 <= 2; var21++) {
                  BlockPos var22 = var12.relative(var20, var21);
                  if (var1.isLoaded(var22) && isFenceOrWall(var1.getBlockState(var22))) {
                     BlockPos var23 = findFenceOutsideLanding(var1, var22, var12, var5, var7);
                     if (var23 != null) {
                        var14 = var22.immutable();
                        var15 = var23;
                        break;
                     }
                  }
               }

               if (var14 != null) {
                  break;
               }
            }

            BlockPos var35 = null;
            BlockPos var36 = null;
            double var37 = Double.MAX_VALUE;

            for (int var38 = -6; var38 <= 6; var38++) {
               for (int var40 = -6; var40 <= 6; var40++) {
                  BlockPos var42 = var12.offset(var38, 0, var40);
                  if (isCarpetToppedFence(var1, var42)) {
                     BlockPos var24 = findFenceOutsideLanding(var1, var42, var12, var5, var7);
                     if (var24 != null) {
                        double var25 = var42.distSqr(var12);
                        if (var25 < var37) {
                           var37 = var25;
                           var35 = var42.immutable();
                           var36 = var24;
                        }
                     }
                  }
               }
            }

            if (var14 == null && var35 == null) {
               FENCE_STUCK_STATE.remove(var2);
               return false;
            }

            double[] var39 = FENCE_STUCK_STATE.get(var2);
            if (var39 != null && !(Math.hypot(var0.getX() - var39[0], var0.getZ() - var39[1]) > 1.05) && var3 - (long)var39[2] <= 140L) {
               long var41 = var3 - (long)var39[2];
               if (var35 != null && var41 >= 12L) {
                  double var43 = Math.hypot(var0.getX() - (var35.getX() + 0.5), var0.getZ() - (var35.getZ() + 0.5));
                  if (var43 <= 2.1) {
                     var0.teleportTo(var36.getX() + 0.5, var36.getY() + 0.15, var36.getZ() + 0.5);
                     double var51 = var36.getX() + 0.5 - (var35.getX() + 0.5);
                     double var54 = var36.getZ() + 0.5 - (var35.getZ() + 0.5);
                     var0.setDeltaMovement(var51 * 0.22, 0.36, var54 * 0.22);
                     var0.hurtMarked = true;
                     var0.fallDistance = 0.0F;
                     var1.playSound(null, var35, SoundEvents.WOOL_STEP, SoundSource.BLOCKS, 0.7F, 1.1F);
                     PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                     FENCE_STUCK_STATE.remove(var2);
                     return true;
                  }

                  var0.getNavigation().moveTo(var35.getX() + 0.5, var35.getY(), var35.getZ() + 0.5, 1.22);
               }

               if (var41 >= 22L && var14 != null && var15 != null) {
                  for (int var44 = -6; var44 <= 6; var44++) {
                     for (int var47 = -6; var47 <= 6; var47++) {
                        BlockPos var26 = var12.offset(var44, 0, var47);
                        if (var1.isLoaded(var26)) {
                           BlockState var27 = var1.getBlockState(var26);
                           if (var27.getBlock() instanceof FenceGateBlock) {
                              if (var26.distSqr(var12) <= 6.0 && !(Boolean)var27.getValue(FenceGateBlock.OPEN)) {
                                 var1.setBlock(var26, (BlockState)var27.setValue(FenceGateBlock.OPEN, true), 10);
                                 var1.playSound(null, var26, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 0.7F, 1.0F);
                                 var0.swing(InteractionHand.MAIN_HAND);
                              }

                              var0.getNavigation().moveTo(var26.getX() + 0.5, var26.getY(), var26.getZ() + 0.5, 1.22);
                              PIT_ACTION_COOLDOWN.put(var2, var3 + 14L);
                              return true;
                           }
                        }
                     }
                  }

                  if (var1.getBlockState(var14.above()).isAir()
                     && var1.getBlockState(var14.above(2)).getCollisionShape(var1, var14.above(2)).isEmpty()) {
                     BlockState var45 = consumeOneCarpetFromBag(var0);
                     if (var45 != null) {
                        var1.setBlock(var14.above(), var45, 3);
                        var0.swing(InteractionHand.MAIN_HAND);
                        var1.playSound(null, var14.above(), SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.75F, 1.0F);
                        var0.teleportTo(var15.getX() + 0.5, var15.getY() + 0.12, var15.getZ() + 0.5);
                        var0.setDeltaMovement(0.0, 0.34, 0.0);
                        var0.hurtMarked = true;
                        var0.fallDistance = 0.0F;
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  BlockState var46 = var1.getBlockState(var12);
                  boolean var48 = (var46.isAir() || BoryaFoliageHelper.canReplaceForPillarOrWood(var46))
                     && var1.getBlockState(var12.above()).getCollisionShape(var1, var12.above()).isEmpty()
                     && var1.getBlockState(var12.above(2)).getCollisionShape(var1, var12.above(2)).isEmpty()
                     && var1.getBlockState(var14.above()).getCollisionShape(var1, var14.above()).isEmpty()
                     && var1.getBlockState(var14.above(2)).getCollisionShape(var1, var14.above(2)).isEmpty();
                  if (var48) {
                     BlockState var49 = consumeOnePitPillarBlock(var0);
                     if (var49 != null) {
                        if (!var46.isAir()) {
                           var1.destroyBlock(var12, true, var0);
                        }

                        var1.setBlock(var12, var49, 3);
                        var0.swing(InteractionHand.MAIN_HAND);
                        var1.playSound(null, var12, var49.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                        var0.teleportTo(var15.getX() + 0.5, var15.getY() + 0.18, var15.getZ() + 0.5);
                        double var53 = var15.getX() + 0.5 - (var12.getX() + 0.5);
                        double var29 = var15.getZ() + 0.5 - (var12.getZ() + 0.5);
                        double var31 = Math.max(0.1, Math.hypot(var53, var29));
                        var0.setDeltaMovement(var53 / var31 * 0.22, 0.34, var29 / var31 * 0.22);
                        var0.hurtMarked = true;
                        var0.fallDistance = 0.0F;
                        TEMP_FENCE_STEP.put(
                           var2,
                           new BoryaCaveEscapeHelper.TempFenceStep(var12.immutable(), var49, new ItemStack(var49.getBlock().asItem(), 1), var3)
                        );
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  if (var41 >= 36L && !CoreBugFixHooks.isNearProtectedVillager(var1, var14)) {
                     BlockState var50 = var1.getBlockState(var14);
                     float var52 = var50.getDestroySpeed(var1, var14);
                     if (var52 >= 0.0F && var52 <= 5.0F) {
                        var0.swing(InteractionHand.MAIN_HAND);
                        var1.setBlock(var14, Blocks.AIR.defaultBlockState(), 3);
                        var1.playSound(null, var14, var50.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.75F, 1.0F);
                        var0.teleportTo(var15.getX() + 0.5, var15.getY() + 0.08, var15.getZ() + 0.5);
                        double var28 = var15.getX() + 0.5 - (var14.getX() + 0.5);
                        double var30 = var15.getZ() + 0.5 - (var14.getZ() + 0.5);
                        double var32 = Math.max(0.1, Math.hypot(var28, var30));
                        var0.setDeltaMovement(var28 / var32 * 0.25, 0.16, var30 / var32 * 0.25);
                        var0.hurtMarked = true;
                        var0.fallDistance = 0.0F;
                        PENDING_FENCE_RESTORE.put(var2, new BoryaCaveEscapeHelper.PendingFenceRestore(var14, var50, var3));
                        PIT_ACTION_COOLDOWN.put(var2, var3 + 18L);
                        FENCE_STUCK_STATE.remove(var2);
                        return true;
                     }
                  }

                  return false;
               } else {
                  return false;
               }
            } else {
               FENCE_STUCK_STATE.put(var2, new double[]{var0.getX(), var0.getZ(), var3});
               return false;
            }
         } else {
            FENCE_STUCK_STATE.remove(var2);
            return false;
         }
      } else {
         FENCE_STUCK_STATE.remove(var2);
         return false;
      }
   }

   private static void tickPitEscape(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var2 % 6L == 0L) {
         UUID var4 = var0.getUUID();
         tickFenceCleanup(var0, var1, var4, var2);
         if (var2 < PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L) || !tickFencePenEscape(var0, var1, var4, var2)) {
            if (var2 < PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L) || !tickBambooNavigation(var0, var1, var4, var2)) {
               if (!BoryaFollowHelper.isStayMode(var0)
                  && var0.getTarget() == null
                  && !var0.isSleeping()
                  && !var0.isPassenger()
                  && !ElytraFlightHelper.isFlying(var0)
                  && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
                  if (var2 >= PIT_ACTION_COOLDOWN.getOrDefault(var4, 0L)) {
                     BlockPos var5 = var0.blockPosition();
                     if (var1.isLoaded(var5) && !var0.isInLava()) {
                        BlockState var6 = var1.getBlockState(var5);
                        BlockState var7 = var1.getBlockState(var5.above());
                        boolean var8 = !var6.isAir() && !var6.getCollisionShape(var1, var5).isEmpty() && !isAnyClimbable(var6) && !isBamboo(var6);
                        boolean var9 = !var7.isAir()
                           && !var7.getCollisionShape(var1, var5.above()).isEmpty()
                           && !isAnyClimbable(var7)
                           && !isBamboo(var7);
                        if (var0.isInWall() || var8 || var9) {
                           if (var9 && canHonestlyDigPitBlock(var0, var1, var5.above(), var7)) {
                              var0.swing(InteractionHand.MAIN_HAND);
                              var1.destroyBlock(var5.above(), true, var0);
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                              return;
                           }

                           if (var8 && canHonestlyDigPitBlock(var0, var1, var5, var6)) {
                              var0.swing(InteractionHand.MAIN_HAND);
                              var1.destroyBlock(var5, true, var0);
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                              return;
                           }

                           BlockPos var10 = findDryShoreNear(var1, var5, 2);
                           if (var10 != null && !var10.equals(var5)) {
                              var0.move(
                                 MoverType.SELF,
                                 new Vec3(
                                    (var10.getX() + 0.5 - var0.getX()) * 0.55,
                                    Math.max(0.0, (var10.getY() - var0.getY()) * 0.55),
                                    (var10.getZ() + 0.5 - var0.getZ()) * 0.55
                                 )
                              );
                              PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                              return;
                           }
                        }
                     }

                     ServerPlayer var12 = resolveOwnerOrNearestInLevel(var0, var1, 28.0);
                     double var47;
                     double var48;
                     double var49;
                     if (var12 == null || !BoryaFollowHelper.isFollowingPlayer(var0) && !(var12.getY() - var0.getY() >= 1.25)) {
                        if (!var0.вПутиДомой() || var0.дом() == null || var0.дом().дом() == null) {
                           PIT_STUCK_STATE.remove(var4);
                           return;
                        }

                        HomeMemory.Дом var13 = var0.дом().дом();
                        var47 = var13.x();
                        var48 = var13.низ() + 1.0;
                        var49 = var13.z();
                     } else {
                        var47 = var12.getX();
                        var48 = var12.getY();
                        var49 = var12.getZ();
                     }

                     double var50 = var48 - var0.getY();
                     double var15 = Math.hypot(var47 - var0.getX(), var49 - var0.getZ());
                     if (!(var50 > 18.0) && !(var15 > 28.0) && (!(var50 < 1.15) || !(var15 < 3.0))) {
                        BlockPos var17 = var0.blockPosition();
                        if (var1.isLoaded(var17) && !isAnyClimbable(var1.getBlockState(var17)) && !isAnyClimbable(var1.getBlockState(var17.above()))) {
                           Direction var18 = Direction.getApproximateNearest(var47 - var0.getX(), 0.0, var49 - var0.getZ());
                           if (var18.getAxis().isVertical()) {
                              var18 = Direction.NORTH;
                           }

                           BlockPos var19 = var17.relative(var18);
                           boolean var20 = !isBamboo(var1.getBlockState(var19)) && !var1.getBlockState(var19).getCollisionShape(var1, var19).isEmpty();
                           boolean var21 = !isBamboo(var1.getBlockState(var19.above()))
                              && !var1.getBlockState(var19.above()).getCollisionShape(var1, var19.above()).isEmpty();
                           boolean var22 = !isBamboo(var1.getBlockState(var19.above(2)))
                              && !var1.getBlockState(var19.above(2)).getCollisionShape(var1, var19.above(2)).isEmpty();
                           boolean var23 = var20 && (var21 || var22);
                           boolean var24 = !var20 && var21 && var15 >= 3.0;
                           int var25 = 0;

                           for (Direction var27 : Plane.HORIZONTAL) {
                              BlockPos var28 = var17.relative(var27);
                              boolean var29 = !isBamboo(var1.getBlockState(var28)) && !var1.getBlockState(var28).getCollisionShape(var1, var28).isEmpty();
                              boolean var30 = !isBamboo(var1.getBlockState(var28.above()))
                                 && !var1.getBlockState(var28.above()).getCollisionShape(var1, var28.above()).isEmpty();
                              boolean var31 = !isBamboo(var1.getBlockState(var28.above(2)))
                                 && !var1.getBlockState(var28.above(2)).getCollisionShape(var1, var28.above(2)).isEmpty();
                              if (var29 && var30 || var29 && var31) {
                                 var25++;
                              }
                           }

                           boolean var51 = var50 >= 1.15 && (var25 >= 2 || var23 || var20);
                           boolean var52 = (var23 || var24) && var15 >= 3.0;
                           if (!var51 && !var52) {
                              PIT_STUCK_STATE.remove(var4);
                           } else {
                              double[] var53 = PIT_STUCK_STATE.get(var4);
                              if (var53 == null
                                 || Math.abs(var0.getY() - var53[0]) > 0.65
                                 || var53.length >= 4 && Math.hypot(var0.getX() - var53[2], var0.getZ() - var53[3]) > 0.95
                                 || var2 - (long)var53[1] > 140L) {
                                 PIT_STUCK_STATE.put(var4, new double[]{var0.getY(), var2, var0.getX(), var0.getZ()});
                              } else if (var2 - (long)var53[1] >= 24L) {
                                 BlockPos var54 = var17;
                                 BlockPos var55 = var17.above(2);
                                 BlockPos var56 = var17.above(3);
                                 boolean var32 = var1.getBlockState(var17.above()).getCollisionShape(var1, var17.above()).isEmpty()
                                    && var1.getBlockState(var55).getCollisionShape(var1, var55).isEmpty()
                                    && (var50 <= 2.3 || var1.getBlockState(var56).getCollisionShape(var1, var56).isEmpty());
                                 BlockState var33 = var1.getBlockState(var54);
                                 boolean var34 = var33.isAir() || BoryaFoliageHelper.canReplaceForPillarOrWood(var33);
                                 if (var50 >= 1.15 && var32 && var34 && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var54, true)) {
                                    BlockState var35 = consumeOnePitPillarBlock(var0);
                                    if (var35 != null) {
                                       if (!var33.isAir()) {
                                          var1.destroyBlock(var54, true, var0);
                                       }

                                       var0.teleportTo(var54.getX() + 0.5, var54.getY() + 1.05, var54.getZ() + 0.5);
                                       var0.setDeltaMovement(0.0, 0.22, 0.0);
                                       var0.hurtMarked = true;
                                       var0.fallDistance = 0.0F;
                                       var1.setBlock(var54, var35, 3);
                                       var0.swing(InteractionHand.MAIN_HAND);
                                       SoundType var58 = var35.getSoundType();
                                       var1.playSound(null, var54, var58.getPlaceSound(), SoundSource.BLOCKS, 0.75F, 0.95F);
                                       PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                                       PIT_STUCK_STATE.put(var4, new double[]{var0.getY(), var2 - 16.0, var0.getX(), var0.getZ()});
                                       return;
                                    }
                                 }

                                 Direction[] var57 = new Direction[]{var18, var18.getClockWise(), var18.getCounterClockWise(), var18.getOpposite()};

                                 for (Direction var39 : var57) {
                                    if (!var39.getAxis().isVertical()) {
                                       BlockPos var40 = var17.relative(var39);
                                       BlockPos[] var41 = var50 >= 0.85
                                          ? new BlockPos[]{var40.above(), var40.above(2)}
                                          : new BlockPos[]{var40.above(), var40};

                                       for (BlockPos var45 : var41) {
                                          BlockState var46 = var1.getBlockState(var45);
                                          if (!var46.isAir()
                                             && !var46.getCollisionShape(var1, var45).isEmpty()
                                             && canHonestlyDigPitBlock(var0, var1, var45, var46)) {
                                             var0.getLookControl()
                                                .setLookAt(var45.getX() + 0.5, var45.getY() + 0.5, var45.getZ() + 0.5, 40.0F, 40.0F);
                                             var0.swing(InteractionHand.MAIN_HAND);
                                             var1.destroyBlock(var45, true, var0);
                                             PIT_ACTION_COOLDOWN.put(var4, var2 + 12L);
                                             return;
                                          }
                                       }

                                       if (!var1.getBlockState(var40).getCollisionShape(var1, var40).isEmpty()
                                          && var1.getBlockState(var40.above()).getCollisionShape(var1, var40.above()).isEmpty()
                                          && var1.getBlockState(var40.above(2)).getCollisionShape(var1, var40.above(2)).isEmpty()
                                          && var1.getFluidState(var40.above()).isEmpty()) {
                                          double var59 = var40.getX() + 0.5 - var0.getX();
                                          double var60 = var40.getZ() + 0.5 - var0.getZ();
                                          var0.setDeltaMovement(var59 * 0.34, 0.44, var60 * 0.34);
                                          var0.hurtMarked = true;
                                          PIT_ACTION_COOLDOWN.put(var4, var2 + 10L);
                                          return;
                                       }
                                    }
                                 }
                              }
                           }
                        } else {
                           PIT_STUCK_STATE.remove(var4);
                        }
                     } else {
                        PIT_STUCK_STATE.remove(var4);
                     }
                  }
               } else {
                  PIT_STUCK_STATE.remove(var4);
               }
            }
         }
      }
   }

   private static BlockState consumeOnePitPillarBlock(BoryaEntity var0) {
      Container var1 = var0.bag();
      if (var1 == null) {
         return null;
      }

      Item[] var2 = new Item[]{
         Items.DIRT,
         Items.COBBLESTONE,
         Items.COBBLED_DEEPSLATE,
         Items.NETHERRACK,
         Items.BASALT,
         Items.BLACKSTONE,
         Items.SOUL_SOIL,
         Items.END_STONE,
         Items.ANDESITE,
         Items.DIORITE,
         Items.GRANITE,
         Items.TUFF,
         Items.STONE,
         Items.SANDSTONE,
         Items.OAK_PLANKS,
         Items.SPRUCE_PLANKS,
         Items.BIRCH_PLANKS,
         Items.CHERRY_PLANKS,
         Items.DARK_OAK_PLANKS,
         Items.ACACIA_PLANKS,
         Items.JUNGLE_PLANKS
      };

      for (Item var6 : var2) {
         for (int var7 = 0; var7 < var1.getContainerSize(); var7++) {
            ItemStack var8 = var1.getItem(var7);
            if (!var8.isEmpty() && var8.is(var6) && var8.getItem() instanceof BlockItem var9) {
               var8.shrink(1);
               if (var8.isEmpty()) {
                  var1.setItem(var7, ItemStack.EMPTY);
               }

               var1.setChanged();
               return var9.getBlock().defaultBlockState();
            }
         }
      }

      return null;
   }

   private static boolean canHonestlyDigPitBlock(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockState var3) {
      if (var3 == null || var3.isAir() || var3.getDestroySpeed(var1, var2) < 0.0F || var3.getDestroySpeed(var1, var2) > 5.0F) {
         return false;
      }

      if (!TargetedMineLogic.isProtectedHouseBlock(var1, var0, var2, true) && !BoryaModCompatHelper.isProtectedModdedBlock(var3)) {
         boolean var4 = var3.is(BlockTags.DIRT)
            || var3.is(BlockTags.SAND)
            || var3.is(BlockTags.SNOW)
            || var3.is(Blocks.GRAVEL)
            || var3.is(Blocks.CLAY)
            || var3.is(BlockTags.LEAVES)
            || var3.is(BlockTags.BASE_STONE_OVERWORLD)
            || var3.is(BlockTags.BASE_STONE_NETHER)
            || var3.is(Blocks.SOUL_SAND)
            || var3.is(Blocks.SOUL_SOIL)
            || var3.is(Blocks.CRIMSON_NYLIUM)
            || var3.is(Blocks.WARPED_NYLIUM)
            || var3.is(Blocks.NETHER_WART_BLOCK)
            || var3.is(Blocks.WARPED_WART_BLOCK)
            || var3.is(Blocks.SMOOTH_BASALT)
            || var3.is(Blocks.MAGMA_BLOCK)
            || var3.is(Blocks.COBBLESTONE)
            || var3.is(Blocks.COBBLED_DEEPSLATE)
            || var3.is(Blocks.SANDSTONE)
            || var3.is(Blocks.RED_SANDSTONE)
            || var3.is(BlockTags.TERRACOTTA)
            || var3.is(Blocks.SNOW_BLOCK)
            || var3.is(Blocks.MUD)
            || var3.is(Blocks.ICE)
            || var3.is(Blocks.PACKED_ICE);
         if (!var4) {
            return false;
         }

         if (!var3.requiresCorrectToolForDrops()) {
            return true;
         }

         if (var0.getMainHandItem().isCorrectToolForDrops(var3)) {
            return true;
         }

         Container var5 = var0.bag();
         if (var5 != null) {
            for (int var6 = 0; var6 < var5.getContainerSize(); var6++) {
               if (var5.getItem(var6).isCorrectToolForDrops(var3)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static BlockPos findBestTopLedge(ServerLevel var0, BlockPos var1, double var2, double var4) {
      BlockPos var6 = null;
      double var7 = Double.MAX_VALUE;

      for (Direction var10 : Plane.HORIZONTAL) {
         for (int var11 = 1; var11 >= 0; var11--) {
            BlockPos var12 = var1.relative(var10).above(var11);
            if (var0.isLoaded(var12)
               && var0.getFluidState(var12).isEmpty()
               && var0.getBlockState(var12).getCollisionShape(var0, var12).isEmpty()
               && var0.getBlockState(var12.above()).getCollisionShape(var0, var12.above()).isEmpty()
               && var0.getBlockState(var12.below()).isFaceSturdy(var0, var12.below(), Direction.UP)) {
               double var13 = var12.getX() + 0.5 - var2;
               double var15 = var12.getZ() + 0.5 - var4;
               double var17 = var13 * var13 + var15 * var15;
               if (var17 < var7) {
                  var7 = var17;
                  var6 = var12.immutable();
               }
               break;
            }
         }
      }

      if (var6 != null) {
         return var6;
      }

      int[][] var22 = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

      for (int[] var26 : var22) {
         for (int var14 = 1; var14 >= 0; var14--) {
            BlockPos var27 = var1.offset(var26[0], var14, var26[1]);
            if (var0.isLoaded(var27)
               && var0.getFluidState(var27).isEmpty()
               && var0.getBlockState(var27).getCollisionShape(var0, var27).isEmpty()
               && var0.getBlockState(var27.above()).getCollisionShape(var0, var27.above()).isEmpty()
               && var0.getBlockState(var27.below()).isFaceSturdy(var0, var27.below(), Direction.UP)) {
               double var16 = var27.getX() + 0.5 - var2;
               double var18 = var27.getZ() + 0.5 - var4;
               double var20 = var16 * var16 + var18 * var18;
               if (var20 < var7) {
                  var7 = var20;
                  var6 = var27.immutable();
               }
               break;
            }
         }
      }

      return var6;
   }

   private static BlockPos findPreferredClimbBase(ServerLevel var0, BlockPos var1, BlockPos var2, boolean var3) {
      if (var1 != null && var2 != null) {
         int var4 = var1.getX();
         int var5 = var1.getZ();
         BlockPos var6 = null;
         int var7 = Integer.MAX_VALUE;

         for (int var8 = -2; var8 <= 3; var8++) {
            int var9 = var2.getY() + var8;
            BlockPos var10 = new BlockPos(var4, var9, var5);
            if (var0.isLoaded(var10) && isClimbable(var0.getBlockState(var10), var3)) {
               int var11 = Math.abs(var8);
               if (var11 < var7) {
                  var7 = var11;
                  var6 = var10;
               }
            }
         }

         if (var6 != null) {
            return var6;
         }

         BlockPos var12 = var1.immutable();

         for (int var13 = 0; var13 < 24; var13++) {
            BlockPos var14 = var12.below();
            if (!var0.isLoaded(var14) || !isClimbable(var0.getBlockState(var14), var3)) {
               break;
            }

            var12 = var14;
         }

         return isClimbable(var0.getBlockState(var12), var3) ? var12 : null;
      } else {
         return null;
      }
   }

   private static BlockPos findDownwardLadderTop(ServerLevel var0, BlockPos var1, int var2, double var3, double var5, boolean var7) {
      BlockPos var8 = null;
      double var9 = Double.MAX_VALUE;
      MutableBlockPos var11 = new MutableBlockPos();
      int var12 = var1.getX();
      int var13 = var1.getY();
      int var14 = var1.getZ();

      for (int var15 = -var2; var15 <= var2; var15++) {
         for (int var16 = -var2; var16 <= var2; var16++) {
            for (int var17 = -2; var17 <= 1; var17++) {
               int var18 = var13 + var17;
               var11.set(var12 + var15, var18, var14 + var16);
               if (var0.isLoaded(var11) && isClimbable(var0.getBlockState(var11), var7)) {
                  var11.setY(var18 - 1);
                  if (isClimbable(var0.getBlockState(var11), var7)) {
                     var11.setY(var18);
                     double var19 = var11.distSqr(var1);
                     double var21 = (var11.getX() + 0.5 - var3) * (var11.getX() + 0.5 - var3)
                        + (var11.getZ() + 0.5 - var5) * (var11.getZ() + 0.5 - var5);
                     double var23 = var19 + var21 * 0.2;
                     if (var23 < var9) {
                        var9 = var23;
                        var8 = var11.immutable();
                     }
                  }
               }
            }
         }
      }

      return var8;
   }

   private static boolean isClimbStalled(UUID var0, double var1, long var3) {
      double[] var5 = CLIMB_PROGRESS.get(var0);
      if (var5 == null || var3 - (long)var5[1] > 90L) {
         CLIMB_PROGRESS.put(var0, new double[]{var1, var3});
         return false;
      } else if (Math.abs(var1 - var5[0]) >= 0.45) {
         var5[0] = var1;
         var5[1] = var3;
         return false;
      } else if (var3 - (long)var5[1] >= 65L) {
         CLIMB_PROGRESS.remove(var0);
         return true;
      } else {
         return false;
      }
   }

   private static boolean isLadderOrScaffold(BlockState var0) {
      return var0 != null && !var0.isAir() ? var0.is(Blocks.LADDER) || var0.is(Blocks.SCAFFOLDING) : false;
   }

   private static boolean isWildVine(BlockState var0) {
      return var0 != null && !var0.isAir()
         ? var0.is(Blocks.VINE)
            || var0.is(Blocks.WEEPING_VINES)
            || var0.is(Blocks.WEEPING_VINES_PLANT)
            || var0.is(Blocks.TWISTING_VINES)
            || var0.is(Blocks.TWISTING_VINES_PLANT)
            || var0.is(Blocks.CAVE_VINES)
            || var0.is(Blocks.CAVE_VINES_PLANT)
         : false;
   }

   private static BlockPos findBestNonVineFloorToward(ServerLevel var0, BlockPos var1, double var2, double var4) {
      BlockPos var6 = null;
      double var7 = Double.MAX_VALUE;

      for (int var9 = -2; var9 <= 2; var9++) {
         for (int var10 = -2; var10 <= 2; var10++) {
            if (var9 != 0 || var10 != 0) {
               for (int var11 = 1; var11 >= -1; var11--) {
                  BlockPos var12 = var1.offset(var9, var11, var10);
                  if (var0.isLoaded(var12)) {
                     BlockState var13 = var0.getBlockState(var12);
                     BlockState var14 = var0.getBlockState(var12.above());
                     if (!isWildVine(var13)
                        && !isWildVine(var14)
                        && !isLadderOrScaffold(var13)
                        && var13.getCollisionShape(var0, var12).isEmpty()
                        && var14.getCollisionShape(var0, var12.above()).isEmpty()
                        && var0.getFluidState(var12).isEmpty()
                        && var0.getBlockState(var12.below()).isFaceSturdy(var0, var12.below(), Direction.UP)) {
                        double var15 = var12.getX() + 0.5 - var2;
                        double var17 = var12.getZ() + 0.5 - var4;
                        double var19 = var15 * var15 + var17 * var17 + (var9 * var9 + var10 * var10) * 0.6;
                        if (var19 < var7) {
                           var7 = var19;
                           var6 = var12.immutable();
                        }
                        break;
                     }
                  }
               }
            }
         }
      }

      return var6 != null ? var6 : findNearestNonVineFloor(var0, var1);
   }

   private static BlockPos findNearestNonVineFloor(ServerLevel var0, BlockPos var1) {
      for (Direction var3 : Plane.HORIZONTAL) {
         for (int var4 = 0; var4 >= -1; var4--) {
            BlockPos var5 = var1.relative(var3).above(var4);
            if (var0.isLoaded(var5)) {
               BlockState var6 = var0.getBlockState(var5);
               BlockState var7 = var0.getBlockState(var5.above());
               if (!isWildVine(var6)
                  && !isLadderOrScaffold(var6)
                  && var6.getCollisionShape(var0, var5).isEmpty()
                  && var7.getCollisionShape(var0, var5.above()).isEmpty()
                  && var0.getFluidState(var5).isEmpty()
                  && var0.getBlockState(var5.below()).isFaceSturdy(var0, var5.below(), Direction.UP)) {
                  return var5.immutable();
               }
            }
         }
      }

      return null;
   }

   private static boolean isClimbable(BlockState var0) {
      return isLadderOrScaffold(var0);
   }

   private static boolean isClimbable(BlockState var0, boolean var1) {
      return var1 ? isAnyClimbable(var0) : isLadderOrScaffold(var0);
   }

   private static BlockPos findUpwardLadderBase(ServerLevel var0, BlockPos var1, int var2, double var3, double var5, boolean var7, boolean var8) {
      BlockPos var9 = null;
      double var10 = Double.MAX_VALUE;
      MutableBlockPos var12 = new MutableBlockPos();
      int var13 = var1.getX();
      int var14 = var1.getY();
      int var15 = var1.getZ();

      for (int var16 = -var2; var16 <= var2; var16++) {
         for (int var17 = -var2; var17 <= var2; var17++) {
            for (int var18 = -2; var18 <= 3; var18++) {
               int var19 = var14 + var18;
               var12.set(var13 + var16, var19, var15 + var17);
               if (var0.isLoaded(var12)) {
                  BlockState var20 = var0.getBlockState(var12);
                  if (isClimbable(var20, var7)) {
                     var12.setY(var19 + 1);
                     boolean var21 = isClimbable(var0.getBlockState(var12), var7);
                     var12.setY(var19);
                     if (var21 || var8 && findBestTopLedge(var0, var12, var3, var5) != null) {
                        double var22 = var12.distSqr(var1);
                        double var24 = (var12.getX() + 0.5 - var3) * (var12.getX() + 0.5 - var3)
                           + (var12.getZ() + 0.5 - var5) * (var12.getZ() + 0.5 - var5);
                        double var26 = isWildVine(var20) ? 1.25 : 0.0;
                        double var28 = var22 + var24 * 0.2 + var26;
                        if (var28 < var10) {
                           var10 = var28;
                           var9 = var12.immutable();
                        }
                     }
                  }
               }
            }
         }
      }

      return var9;
   }

   private static void tickFairCaveRescue(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!ElytraFlightHelper.isFlying(var0) && var0.getTarget() == null && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
         if (!BoryaFollowHelper.isStayMode(var0) && !var0.вПутиДомой()) {
            BoryaCaveEscapeHelper.CallRescue var4 = PENDING_CALL_RESCUE.get(var0.getUUID());
            if (var4 != null) {
               ServerPlayer var5 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var4.playerUuid) : null;
               if (var5 == null || !var5.isAlive() || var5.level() != var1) {
                  PENDING_CALL_RESCUE.remove(var0.getUUID());
               } else if (var2 >= var4.triggerAtTick) {
                  PENDING_CALL_RESCUE.remove(var0.getUUID());
                  double var6 = var0.distanceToSqr(var5);
                  boolean var8 = Math.sqrt(var4.startDistSq) - Math.sqrt(var6) >= 5.0;
                  if (!var8 && var6 > 144.0 && isPlayerSafeForRescue(var1, var5)) {
                     performFairCaveRescue(var0, var1, var5, var2, 1200L);
                     return;
                  }
               }
            }

            if (BoryaFollowHelper.isFollowingPlayer(var0) && !AddonBoryaState.hasAnyOrder(var0)) {
               if (var2 >= RESCUE_COOLDOWN.getOrDefault(var0.getUUID(), 0L)) {
                  ServerPlayer var12 = resolveOwnerOrNearestInLevel(var0, var1, 220.0);
                  if (var12 != null && isPlayerSafeForRescue(var1, var12)) {
                     double var13 = var0.distanceToSqr(var12);
                     double var14 = var12.getY() - var0.getY();
                     boolean var10 = !var1.canSeeSky(var0.blockPosition().above()) || var14 >= 9.0;
                     if (var10 && (!(var13 < 196.0) || !(var14 < 9.0))) {
                        BoryaCaveEscapeHelper.StuckTrack var11 = STUCK_TRACK.computeIfAbsent(var0.getUUID(), var4x -> {
                           BoryaCaveEscapeHelper.StuckTrack var5x = new BoryaCaveEscapeHelper.StuckTrack();
                           var5x.bestDistSq = var13;
                           var5x.lastProgressTick = var2;
                           return var5x;
                        });
                        if (Math.sqrt(var11.bestDistSq) - Math.sqrt(var13) >= 3.0) {
                           var11.bestDistSq = var13;
                           var11.lastProgressTick = var2;
                        } else {
                           if (var13 < var11.bestDistSq) {
                              var11.bestDistSq = var13;
                           }

                           if (var2 - var11.lastProgressTick >= 240L) {
                              STUCK_TRACK.remove(var0.getUUID());
                              performFairCaveRescue(var0, var1, var12, var2, 900L);
                           }
                        }
                     } else {
                        STUCK_TRACK.remove(var0.getUUID());
                     }
                  }
               }
            } else {
               STUCK_TRACK.remove(var0.getUUID());
            }
         } else {
            STUCK_TRACK.remove(var0.getUUID());
            PENDING_CALL_RESCUE.remove(var0.getUUID());
         }
      }
   }

   private static boolean isPlayerSafeForRescue(ServerLevel var0, ServerPlayer var1) {
      if (var1 == null || !var1.isAlive() || var1.isSpectator()) {
         return false;
      }

      if (var1.onGround() && !var1.isFallFlying() && !var1.isInLava() && !var1.isOnFire() && var1.hurtTime <= 0) {
         int var2 = var1.tickCount - var1.getLastHurtByMobTimestamp();
         if (var1.getLastHurtByMobTimestamp() > 0 && var2 >= 0 && var2 < 120) {
            return false;
         }

         List var3 = var0.getEntitiesOfClass(
            Monster.class, var1.getBoundingBox().inflate(7.0), var1x -> var1x != null && var1x.isAlive() && var1x.getTarget() == var1
         );
         return var3.isEmpty();
      } else {
         return false;
      }
   }

   private static void performFairCaveRescue(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3, long var5) {
      if (!CoreBugFixHooks.isAutoTeleportDisabled(var0, var2)) {
         BlockPos var7 = findSafeStandNear(var1, var2.blockPosition());
         if (var7 != null) {
            RESCUE_COOLDOWN.put(var0.getUUID(), var3 + var5);

            try {
               var0.stop();
            } catch (Throwable var9) {
            }

            var0.getNavigation().stop();
            var0.teleportTo(var7.getX() + 0.5, var7.getY() + 0.05, var7.getZ() + 0.5);
            var0.fallDistance = 0.0F;
            CoreBugFixHooks.onBoryaTeleportedCleanup(var0, var1);
            var1.sendParticles(ParticleTypes.CLOUD, var7.getX() + 0.5, var7.getY() + 0.6, var7.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.03);
            var1.playSound(null, var7, SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.75F, 1.1F);
            AddonSpeech.speakExact(var0, "Фух, еле выбрался из этой шахты по обходному ходу! Больше не отстаю!", "радость", 9, null, var2.getEyePosition());
         }
      }
   }

   private static BlockPos findSafeStandNear(ServerLevel var0, BlockPos var1) {
      for (int var2 = 2; var2 <= 4; var2++) {
         for (int var3 = -var2; var3 <= var2; var3++) {
            for (int var4 = -var2; var4 <= var2; var4++) {
               if (Math.abs(var3) == var2 || Math.abs(var4) == var2) {
                  for (int var5 = -2; var5 <= 2; var5++) {
                     BlockPos var6 = var1.offset(var3, var5, var4);
                     if (var0.isLoaded(var6)
                        && (!Level.NETHER.equals(var0.dimension()) || var6.getY() < 123)
                        && var0.getFluidState(var6).isEmpty()
                        && var0.getFluidState(var6.below()).isEmpty()
                        && var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()
                        && var0.getBlockState(var6.above()).getCollisionShape(var0, var6.above()).isEmpty()) {
                        BlockState var7 = var0.getBlockState(var6.below());
                        if ((!Level.NETHER.equals(var0.dimension()) || var6.getY() < 120 || !var7.is(Blocks.BEDROCK))
                           && var7.isFaceSturdy(var0, var6.below(), Direction.UP)
                           && !var7.is(Blocks.MAGMA_BLOCK)
                           && !var7.is(Blocks.CACTUS)) {
                           return var6.immutable();
                        }
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static ServerPlayer resolveOwnerOrNearestInLevel(BoryaEntity var0, ServerLevel var1, double var2) {
      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var0);
      MinecraftServer var5 = var1.getServer();
      if (var4 != null && var5 != null) {
         ServerPlayer var13 = var5.getPlayerList().getPlayer(var4);
         return var13 != null && var13.isAlive() && !var13.isSpectator() && var13.level() == var1 && var13.distanceToSqr(var0) <= var2 * var2
            ? var13
            : null;
      }

      ServerPlayer var6 = null;
      double var7 = var2 * var2;

      for (ServerPlayer var10 : var1.players()) {
         if (var10 != null && var10.isAlive() && !var10.isSpectator()) {
            double var11 = var10.distanceToSqr(var0);
            if (var11 < var7) {
               var7 = var11;
               var6 = var10;
            }
         }
      }

      return var6;
   }

   private static final class CallRescue {
      final UUID playerUuid;
      final double startDistSq;
      final long triggerAtTick;

      CallRescue(UUID var1, double var2, long var4) {
         this.playerUuid = var1;
         this.startDistSq = var2;
         this.triggerAtTick = var4;
      }
   }

   private static final class ClimbGoal {
      final double x;
      final double y;
      final double z;
      final boolean explicitVineAllowed;
      final BlockPos preferredColumn;
      long expiresTick;

      ClimbGoal(double var1, double var3, double var5, long var7) {
         this(var1, var3, var5, var7, false, null);
      }

      ClimbGoal(double var1, double var3, double var5, long var7, boolean var9, BlockPos var10) {
         this.x = var1;
         this.y = var3;
         this.z = var5;
         this.expiresTick = var7;
         this.explicitVineAllowed = var9;
         this.preferredColumn = var10;
      }
   }

   private static final class DownedReviveState {
      int progressTicks = 0;
      int targetTicks = 900;
      boolean hasTotem = false;
      boolean announced = false;
   }

   private static final class PendingFenceRestore {
      final BlockPos pos;
      final BlockState state;
      final long brokenTick;

      PendingFenceRestore(BlockPos var1, BlockState var2, long var3) {
         this.pos = var1;
         this.state = var2;
         this.brokenTick = var3;
      }
   }

   private static final class StuckTrack {
      double bestDistSq = Double.MAX_VALUE;
      long lastProgressTick = 0L;
   }

   private static final class TempFenceStep {
      final BlockPos pos;
      final BlockState state;
      final ItemStack refundStack;
      final long placedTick;

      TempFenceStep(BlockPos var1, BlockState var2, ItemStack var3, long var4) {
         this.pos = var1;
         this.state = var2;
         this.refundStack = var3;
         this.placedTick = var4;
      }
   }
}
