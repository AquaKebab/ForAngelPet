package com.boryaaddon.ai;

import com.boryaaddon.compat.BoryaModCompatHelper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.task.Task;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.core.HolderLookup.RegistryLookup;

public final class BoryaSmartMineHelper {
   private static final Map<UUID, BoryaSmartMineHelper.NativeMineWatch> NATIVE_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, BlockPos> KIRKA_DEFER_QUEUE = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmartMineHelper.MineStreak> PLAYER_MINE_STREAK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ASSIST_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ASSIST_SPEAK_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> ACTIVE_AUTO_ASSIST = new ConcurrentHashMap<>();
   private static final Set<UUID> RESTORE_FOLLOW_AFTER_ASSIST = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, ResourceKey<Level>> LAST_BORYA_DIM = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_MINE_FIND_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_MINE_FINDS_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_PROACTIVE_SCAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaSmartMineHelper.SoloMineWatch> SOLO_MINE_WATCH = new ConcurrentHashMap<>();
   private static final Item[] FIND_DISCS = new Item[]{
      Items.MUSIC_DISC_CAT,
      Items.MUSIC_DISC_BLOCKS,
      Items.MUSIC_DISC_CHIRP,
      Items.MUSIC_DISC_FAR,
      Items.MUSIC_DISC_MALL,
      Items.MUSIC_DISC_MELLOHI,
      Items.MUSIC_DISC_STAL,
      Items.MUSIC_DISC_STRAD,
      Items.MUSIC_DISC_WARD,
      Items.MUSIC_DISC_WAIT,
      Items.MUSIC_DISC_OTHERSIDE,
      Items.MUSIC_DISC_RELIC
   };

   public static void watchSoloMineStart(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         long var4 = var1.getGameTime();
         SOLO_MINE_WATCH.put(var0.getUUID(), new BoryaSmartMineHelper.SoloMineWatch(var2.getUUID(), var3, var4, var4 + 300L));
      }
   }

   private BoryaSmartMineHelper() {
   }

   public static void clearAll() {
      NATIVE_WATCH.clear();
      KIRKA_DEFER_QUEUE.clear();
      PLAYER_MINE_STREAK.clear();
      ASSIST_COOLDOWN.clear();
      ASSIST_SPEAK_COOLDOWN.clear();
      ACTIVE_AUTO_ASSIST.clear();
      RESTORE_FOLLOW_AFTER_ASSIST.clear();
      LAST_BORYA_DIM.clear();
      LAST_MINE_FIND_TICK.clear();
      NEXT_MINE_FINDS_TICK.clear();
      NEXT_PROACTIVE_SCAN_TICK.clear();
      SOLO_MINE_WATCH.clear();
   }

   public static BlockPos findSmartMineEntrance(BoryaEntity var0, ServerLevel var1, Set<?> var2) {
      if (var0 == null || var1 == null || !Level.OVERWORLD.equals(var1.dimension())) {
         return null;
      }

      if (var2 != null && var2.size() >= 4) {
         return null;
      }

      HomeMemory.Дом var3 = var0.дом() != null ? var0.дом().дом() : null;
      BlockPos var4 = var3 != null ? BlockPos.containing(var3.x(), var0.getY(), var3.z()) : var0.blockPosition();
      BlockPos var5 = null;
      int var6 = Integer.MIN_VALUE;
      int[] var7 = new int[3];

      for (byte var8 = 12; var8 <= 40; var8 += 4) {
         for (int var9 = -var8; var9 <= var8; var9 += 4) {
            for (int var10 = -var8; var10 <= var8; var10 += 4) {
               if (Math.abs(var9) >= var8 - 3 || Math.abs(var10) >= var8 - 3) {
                  int var11 = var4.getX() + var9;
                  int var12 = var4.getZ() + var10;
                  if (var1.hasChunk(var11 >> 4, var12 >> 4)) {
                     int var13 = var1.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var11, var12);
                     int var14 = var1.getMinY() + 6;
                     int var15 = var1.getMaxY() - 6;
                     var7[0] = Math.max(var14, Math.min(var15, var13));
                     var7[1] = Math.max(var14, Math.min(var15, var4.getY()));
                     var7[2] = Math.max(var14, Math.min(var15, var13 - 6));

                     for (int var16 = 0; var16 < var7.length; var16++) {
                        int var17 = var7[var16];
                        if (var16 <= 0 || Math.abs(var17 - var7[var16 - 1]) >= 3) {
                           BlockPos var18 = new BlockPos(var11, var17, var12);
                           if (var1.isLoaded(var18)
                              && !isInsideHouseZone(var0, var3, var18)
                              && !isNearBadSpot(var2, var18)
                              && isWalkableSafeGround(var1, var18)
                              && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var18.below(), false)) {
                              int var19 = scoreCoveredMineOpeningNear(var1, var18);
                              if (var19 > 0) {
                                 int var20 = (int)Math.round(Math.sqrt(var18.distSqr(var4)));
                                 int var21 = var19 - var20;
                                 if (var21 > var6) {
                                    var6 = var21;
                                    var5 = var18.immutable();
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var6 >= 55 || var5 != null && var8 >= 24) {
            return var5;
         }
      }

      if (var5 != null) {
         return var5;
      }

      BlockPos var22 = null;
      double var23 = Double.MAX_VALUE;

      for (byte var24 = 14; var24 <= 44; var24 += 3) {
         for (int var25 = -var24; var25 <= var24; var25 += 3) {
            for (int var26 = -var24; var26 <= var24; var26 += 3) {
               if (Math.abs(var25) >= var24 - 2 || Math.abs(var26) >= var24 - 2) {
                  int var27 = var4.getX() + var25;
                  int var28 = var4.getZ() + var26;
                  if (var1.hasChunk(var27 >> 4, var28 >> 4)) {
                     int var29 = var1.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var27, var28);
                     BlockPos var30 = new BlockPos(var27, var29, var28);
                     if (var1.isLoaded(var30)
                        && !isInsideHouseZone(var0, var3, var30)
                        && !isNearBadSpot(var2, var30)
                        && isWalkableSafeGround(var1, var30)
                        && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var30.below(), false)
                        && hasHillsideCliffAdjacent(var1, var30)) {
                        double var31 = var30.distSqr(var4);
                        if (var31 < var23) {
                           var23 = var31;
                           var22 = var30.immutable();
                        }
                     }
                  }
               }
            }
         }

         if (var22 != null && var24 <= 38) {
            return var22;
         }
      }

      return var22;
   }

   private static boolean isInsideHouseZone(BoryaEntity var0, HomeMemory.Дом var1, BlockPos var2) {
      if (TargetedMineLogic.isNearHome(var0, var2)) {
         return true;
      } else {
         return var1 == null
            ? false
            : Math.abs(var2.getX() + 0.5 - var1.x()) <= 11.0
               && Math.abs(var2.getZ() + 0.5 - var1.z()) <= 11.0
               && var2.getY() >= var1.низ() - 4
               && var2.getY() <= var1.верх() + 6;
      }
   }

   private static boolean isNearBadSpot(Set<?> var0, BlockPos var1) {
      if (var0 != null && !var0.isEmpty()) {
         for (Object var3 : var0) {
            BlockPos var4 = null;
            if (var3 instanceof Long var5) {
               var4 = BlockPos.of(var5);
            } else if (var3 instanceof BlockPos var6) {
               var4 = var6;
            }

            if (var4 != null && var4.distSqr(var1) <= 9.0) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static boolean isWalkableSafeGround(ServerLevel var0, BlockPos var1) {
      if (var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.above()).isEmpty() && var0.getFluidState(var1.below()).isEmpty()
         )
       {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         return var2.getCollisionShape(var0, var1).isEmpty() && var3.getCollisionShape(var0, var1.above()).isEmpty()
            ? var4.isFaceSturdy(var0, var1.below(), Direction.UP)
               && !var4.is(Blocks.MAGMA_BLOCK)
               && !var4.is(Blocks.CACTUS)
            : false;
      } else {
         return false;
      }
   }

   private static int scoreCoveredMineOpeningNear(ServerLevel var0, BlockPos var1) {
      int var2 = 0;

      for (byte var3 = -2; var3 <= 2; var3 += 2) {
         for (byte var4 = -2; var4 <= 2; var4 += 2) {
            for (byte var5 = -2; var5 <= 0; var5 += 2) {
               BlockPos var6 = var1.offset(var3, var5, var4);
               if (var0.isLoaded(var6)
                  && var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()
                  && var0.getBlockState(var6.above()).getCollisionShape(var0, var6.above()).isEmpty()
                  && var0.getFluidState(var6).isEmpty()
                  && var0.getFluidState(var6.below()).isEmpty()
                  && var0.getBrightness(LightLayer.SKY, var6) <= 4
                  && hasNaturalRockCeiling(var0, var6)) {
                  boolean var7 = hasInwardShaftAir(var0, var6);
                  boolean var8 = var7 && hasPlayerMineCues(var0, var6);
                  if (var8 || var7) {
                     int var9 = (var8 ? 60 : 0) + (var7 ? 30 : 0);
                     if (hasNaturalStoneWalls(var0, var6)) {
                        var9 += 15;
                     }

                     if (var9 > var2) {
                        var2 = var9;
                     }
                  }
               }
            }
         }
      }

      return var2;
   }

   private static boolean hasNaturalRockCeiling(ServerLevel var0, BlockPos var1) {
      for (int var2 = 2; var2 <= 6; var2++) {
         BlockState var3 = var0.getBlockState(var1.above(var2));
         if (isNaturalRockOrDirt(var3)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isNaturalRockOrDirt(BlockState var0) {
      Block var1 = var0.getBlock();
      return var0.is(BlockTags.BASE_STONE_OVERWORLD)
         || var0.is(BlockTags.DIRT)
         || var1 == Blocks.COBBLESTONE
         || var1 == Blocks.COBBLED_DEEPSLATE
         || var1 == Blocks.GRAVEL
         || var1 == Blocks.SANDSTONE
         || var1 == Blocks.RED_SANDSTONE;
   }

   private static boolean hasPlayerMineCues(ServerLevel var0, BlockPos var1) {
      MutableBlockPos var2 = new MutableBlockPos();

      for (int var3 = -2; var3 <= 2; var3++) {
         for (int var4 = -1; var4 <= 1; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               var2.set(var1.getX() + var3, var1.getY() + var4, var1.getZ() + var5);
               Block var6 = var0.getBlockState(var2).getBlock();
               if (var6 == Blocks.TORCH
                  || var6 == Blocks.WALL_TORCH
                  || var6 == Blocks.LADDER
                  || var6 == Blocks.RAIL
                  || var6 == Blocks.POWERED_RAIL
                  || var6 == Blocks.DETECTOR_RAIL
                  || var6 == Blocks.COBBLESTONE_STAIRS
                  || var6 == Blocks.STONE_STAIRS) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static boolean hasInwardShaftAir(ServerLevel var0, BlockPos var1) {
      for (Direction var3 : Plane.HORIZONTAL) {
         int var4 = 0;

         for (int var5 = 1; var5 <= 4; var5++) {
            BlockPos var6 = var1.relative(var3, var5);
            BlockPos var7 = var6.below(Math.min(2, var5 - 1));
            if (var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty() && var0.getBrightness(LightLayer.SKY, var6) <= 4
               || var0.getBlockState(var7).getCollisionShape(var0, var7).isEmpty() && var0.getBrightness(LightLayer.SKY, var7) <= 4) {
               var4++;
            }
         }

         if (var4 >= 3) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasNaturalStoneWalls(ServerLevel var0, BlockPos var1) {
      int var2 = 0;

      for (Direction var4 : Plane.HORIZONTAL) {
         if (isNaturalRockOrDirt(var0.getBlockState(var1.relative(var4))) || isNaturalRockOrDirt(var0.getBlockState(var1.above().relative(var4)))) {
            var2++;
         }
      }

      return var2 >= 2;
   }

   private static boolean hasHillsideCliffAdjacent(ServerLevel var0, BlockPos var1) {
      for (Direction var3 : Plane.HORIZONTAL) {
         for (int var4 = 1; var4 <= 2; var4++) {
            BlockPos var5 = var1.relative(var3, var4);
            int var6 = 0;

            for (int var7 = 0; var7 <= 5; var7++) {
               BlockState var8 = var0.getBlockState(var5.above(var7));
               if (!isNaturalRockOrDirt(var8) || !var8.isCollisionShapeFullBlock(var0, var5.above(var7))) {
                  break;
               }

               var6++;
            }

            if (var6 >= 4) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean checkNativeMineStuck(BoryaEntity var0, BlockPos var1, int var2, int var3) {
      if (var0 != null && var0.level() instanceof ServerLevel var4 && var1 != null) {
         UUID var20 = var0.getUUID();
         long var6 = var4.getGameTime();
         double var8 = var0.distanceToSqr(var1.getX() + 0.5, var1.getY() + 0.5, var1.getZ() + 0.5);
         BoryaSmartMineHelper.NativeMineWatch var10 = NATIVE_WATCH.get(var20);
         if (var10 != null && var1.equals(var10.targetPos)) {
            int var21 = var2 > 0 ? Math.max(0, var0.tickCount - var2) : 0;
            int var12 = var3 > 0 ? Math.max(0, var0.tickCount - var3) : 0;
            boolean var13 = var3 > 0 && var12 < 360 && var8 <= 30.0;
            double var14 = (var0.getX() - var10.lastX) * (var0.getX() - var10.lastX)
               + (var0.getY() - var10.lastY) * (var0.getY() - var10.lastY)
               + (var0.getZ() - var10.lastZ) * (var0.getZ() - var10.lastZ);
            if (var14 >= 0.36) {
               var10.lastX = var0.getX();
               var10.lastY = var0.getY();
               var10.lastZ = var0.getZ();
               var10.sinceTick = var6;
            }

            if (var8 < var10.bestDistSq - 0.36) {
               var10.bestDistSq = var8;
               var10.sinceTick = var6;
            } else if (var13 && var6 - var10.firstTick < 600L) {
               var10.sinceTick = var6;
            }

            boolean var16 = !var13 && var21 > 440 && var6 - var10.sinceTick > 220L
               || !var13 && var6 - var10.sinceTick > 340L && var8 >= var10.bestDistSq - 0.36
               || var6 - var10.firstTick > 900L;
            if (var16) {
               NATIVE_WATCH.remove(var20);
               var4.destroyBlockProgress(var0.getId(), var1, -1);

               try {
                  var0.stop();
               } catch (Throwable var19) {
               }

               try {
                  var0.getNavigation().stop();
               } catch (Throwable var18) {
               }

               queueKirkaDefer(var0, var1);
               return true;
            } else {
               return false;
            }
         } else {
            BoryaSmartMineHelper.NativeMineWatch var11 = new BoryaSmartMineHelper.NativeMineWatch();
            var11.targetPos = var1.immutable();
            var11.firstTick = var6;
            var11.sinceTick = var6;
            var11.bestDistSq = var8;
            var11.lastX = var0.getX();
            var11.lastY = var0.getY();
            var11.lastZ = var0.getZ();
            NATIVE_WATCH.put(var20, var11);
            return false;
         }
      } else {
         if (var0 != null) {
            NATIVE_WATCH.remove(var0.getUUID());
         }

         return false;
      }
   }

   public static void queueKirkaDefer(BoryaEntity var0, BlockPos var1) {
      if (var0 != null && var1 != null) {
         KIRKA_DEFER_QUEUE.put(var0.getUUID(), var1.immutable());
      }
   }

   public static BlockPos pollKirkaDefer(BoryaEntity var0) {
      return var0 == null ? null : KIRKA_DEFER_QUEUE.remove(var0.getUUID());
   }

   public static void onPlayerBrokeBlock(ServerLevel var0, Player var1, BlockPos var2, BlockState var3) {
      if (var0 != null && var1 instanceof ServerPlayer var4 && var2 != null && var3 != null && !var3.isAir()) {
         if (!var4.isSpectator() && !var4.isCreative()) {
            if (!TargetedMineLogic.isAlwaysProtectedBlock(var0, var2, var3) && !TargetedMineLogic.isBuiltMaterial(var3)) {
               boolean var5 = TargetedMineLogic.isAnyOre(var3);
               if (var5) {
                  boolean var6 = false;
                  long var7 = var0.getGameTime();
                  String var9 = var5 ? oreFamilyKey(var3) : "";
                  BoryaSmartMineHelper.MineStreak var10 = PLAYER_MINE_STREAK.get(var4.getUUID());
                  boolean var11 = var10 != null
                     && var7 - var10.lastTick <= 120L
                     && var10.lastPos != null
                     && var2.distSqr(var10.lastPos) <= 49.0
                     && (var5 ? var9.equals(var10.oreGroup) : var10.block == var3.getBlock());
                  if (var11) {
                     var10.count++;
                     var10.lastPos = var2.immutable();
                     var10.lastTick = var7;
                  } else {
                     var10 = new BoryaSmartMineHelper.MineStreak();
                     var10.block = var3.getBlock();
                     var10.oreGroup = var9;
                     var10.lastPos = var2.immutable();
                     var10.lastTick = var7;
                     var10.count = 1;
                     PLAYER_MINE_STREAK.put(var4.getUUID(), var10);
                  }

                  int var12 = var5 ? 1 : 3;
                  if (var10.count >= var12) {
                     List var13 = var0.getEntitiesOfClass(
                        BoryaEntity.class,
                        var4.getBoundingBox().inflate(14.0),
                        var1x -> var1x != null
                           && var1x.isAlive()
                           && var1x.distanceToSqr(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5) <= 196.0
                     );
                     if (!var13.isEmpty()) {
                        var13.sort(
                           Comparator.comparingDouble(
                              var1x -> var1x.distanceToSqr(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5)
                           )
                        );
                        BoryaEntity var14 = null;

                        for (BoryaEntity var16 : var13) {
                           if (isEligibleForAutoAssist(var16, var0, var4, var2, var3, var7)) {
                              var14 = var16;
                              break;
                           }
                        }

                        if (var14 != null) {
                           BoryaEntity var23 = var14;
                           List var24 = var5
                              ? collectOreAssistTargets(var0, var23, var4, var2, var3)
                              : collectTunnelAssistTargets(var0, var23, var4, var2, var3);
                           if (!var24.isEmpty()) {
                              boolean var17 = false;

                              for (BlockPos var19 : var24) {
                                 if (hasAnyAirNeighbor(var0, var19) && Math.abs(var19.getY() - var23.getBlockY()) <= 4) {
                                    var17 = true;
                                    break;
                                 }
                              }

                              if (var17) {
                                 AddonBoryaState.Data var25 = AddonBoryaState.of(var23);
                                 LinkedHashSet var26 = new LinkedHashSet<>(var25.targetedMineQueue);
                                 int var20 = 0;

                                 for (BlockPos var22 : var24) {
                                    if (var26.size() >= 40) {
                                       break;
                                    }

                                    if (var26.add(var22)) {
                                       var25.targetedMineQueue.add(var22);
                                       var20++;
                                    }
                                 }

                                 if (var20 > 0) {
                                    boolean var27 = ACTIVE_AUTO_ASSIST.containsKey(var23.getUUID())
                                       && AddonBoryaState.isOrderActive(var23, AddonBoryaState.Order.MINE_TARGET);
                                    var25.targetedMineLabel = var5 ? "руду рядом" : "породу рядом";
                                    var25.targetedMineDeliverTo = var4.getUUID();
                                    ACTIVE_AUTO_ASSIST.put(var23.getUUID(), var4.getUUID());
                                    if (!var27) {
                                       if (BoryaFollowHelper.isFollowingPlayer(var23)) {
                                          RESTORE_FOLLOW_AFTER_ASSIST.add(var23.getUUID());
                                       }

                                       var23.flip("ходить за мной", false);
                                       BoryaFollowHelper.onClearedStayMode(var23);
                                       AddonBoryaState.startOrder(var23, AddonBoryaState.Order.MINE_TARGET, 1800L);
                                       if (var7 >= ASSIST_SPEAK_COOLDOWN.getOrDefault(var23.getUUID(), 0L)) {
                                          ASSIST_SPEAK_COOLDOWN.put(var23.getUUID(), var7 + 900L);
                                          AddonSpeech.speakExact(var23, "Помогу докопать!", "радость", 9, null, Vec3.atCenterOf(var2));
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isEligibleForAutoAssist(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BlockPos var3, BlockState var4, long var5) {
      if (!BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var2)) {
         return false;
      }

      if (var0.погиб()
         || var0.вОбмороке()
         || var0.isSleeping()
         || var0.isPassenger()
         || ElytraFlightHelper.isFlying(var0)
         || BoryaFollowHelper.isStayMode(var0)) {
         return false;
      }

      if (var0.getTarget() != null || CoreBugFixHooks.isPhase8ExclusiveActive(var0) || TargetedMineLogic.isNearHome(var0, var3)) {
         return false;
      }

      if (BoryaModCompatHelper.isProtectedModdedBlock(var4)) {
         return false;
      }

      if (TargetedMineLogic.isAnyOre(var4) && !CoreBugFixHooks.canBoryaMineOre()) {
         return false;
      }

      if (var4.requiresCorrectToolForDrops() && var4.is(BlockTags.MINEABLE_WITH_PICKAXE) && !CoreBugFixHooks.canBoryaMineOre()) {
         return false;
      }

      if (!hasUsableToolFor(var0, var4)) {
         return false;
      }

      if (var0.tasks() != null && var0.tasks().current() != null) {
         Task var7 = var0.tasks().current();
         String var8 = var7.name();
         if ("Fight".equals(var8)
            || "Foe".equals(var8)
            || "Sleep".equals(var8)
            || "Faint".equals(var8)
            || "Fallen".equals(var8)
            || "Burrow".equals(var8)
            || "Bunker".equals(var8)
            || "Boom".equals(var8)) {
            return false;
         }
      }

      UUID var10 = var0.getUUID();
      AddonBoryaState.Data var11 = AddonBoryaState.of(var0);
      boolean var9 = AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)
         && var2.getUUID().equals(ACTIVE_AUTO_ASSIST.get(var10))
         && var11.targetedMineQueue.size() < 32;
      if (var9) {
         return true;
      } else {
         return AddonBoryaState.hasAnyOrder(var0) ? false : var5 >= ASSIST_COOLDOWN.getOrDefault(var10, 0L);
      }
   }

   private static boolean isNaturalTunnelStone(BlockState var0) {
      Block var1 = var0.getBlock();
      return var0.is(BlockTags.BASE_STONE_OVERWORLD)
         || var0.is(BlockTags.BASE_STONE_NETHER)
         || var1 == Blocks.STONE
         || var1 == Blocks.DEEPSLATE
         || var1 == Blocks.COBBLED_DEEPSLATE
         || var1 == Blocks.COBBLESTONE
         || var1 == Blocks.ANDESITE
         || var1 == Blocks.DIORITE
         || var1 == Blocks.GRANITE
         || var1 == Blocks.TUFF
         || var1 == Blocks.NETHERRACK
         || var1 == Blocks.BASALT
         || var1 == Blocks.BLACKSTONE
         || var1 == Blocks.SANDSTONE
         || var1 == Blocks.RED_SANDSTONE
         || var1 == Blocks.GRAVEL
         || var1 == Blocks.CLAY
         || var1 == Blocks.DIRT;
   }

   private static String oreFamilyKey(BlockState var0) {
      String var1 = BuiltInRegistries.BLOCK.getKey(var0.getBlock()).getPath();
      return var1.startsWith("deepslate_") ? var1.substring("deepslate_".length()) : var1;
   }

   private static boolean matchesSameOreOrBlock(BlockState var0, BlockState var1) {
      if (var0 != null && !var0.isAir()) {
         return var0.getBlock() == var1.getBlock()
            ? true
            : TargetedMineLogic.isAnyOre(var1) && TargetedMineLogic.isAnyOre(var0) && oreFamilyKey(var0).equals(oreFamilyKey(var1));
      } else {
         return false;
      }
   }

   private static boolean hasUsableToolFor(BoryaEntity var0, BlockState var1) {
      if (isMatchingToolStack(var0.getMainHandItem(), var1)) {
         return true;
      }

      Container var2 = var0.bag();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.getContainerSize(); var3++) {
            if (isMatchingToolStack(var2.getItem(var3), var1)) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean isMatchingToolStack(ItemStack var0, BlockState var1) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else if (!(var0.getItem() instanceof PickaxeItem) && !(var0.getItem() instanceof ShovelItem)) {
         return false;
      } else {
         return !CoreBugFixHooks.canBoryaUseToolOrWeapon(var0) ? false : !var1.requiresCorrectToolForDrops() || var0.isCorrectToolForDrops(var1);
      }
   }

   private static List<BlockPos> collectOreAssistTargets(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, BlockPos var3, BlockState var4) {
      BlockPos var5 = var2.blockPosition().below();
      BlockPos var6 = var1.blockPosition().below();
      LinkedHashSet var7 = new LinkedHashSet();
      Predicate var8 = var5x -> {
         if (!var5x.equals(var5) && !var5x.equals(var6)) {
            BlockState var6x = var0.getBlockState(var5x);
            return matchesSameOreOrBlock(var6x, var4)
               && !BoryaModCompatHelper.isProtectedModdedBlock(var6x)
               && TargetedMineLogic.isSafeToMineBlock(var0, var1, var5x, var6x)
               && !TargetedMineLogic.isProtectedHouseBlock(var0, var1, var5x, false);
         } else {
            return false;
         }
      };
      ArrayList var9 = new ArrayList();

      for (int var10 = -1; var10 <= 1; var10++) {
         for (int var11 = -1; var11 <= 1; var11++) {
            for (int var12 = -1; var12 <= 1; var12++) {
               if (var10 != 0 || var11 != 0 || var12 != 0) {
                  BlockPos var13 = var3.offset(var10, var11, var12);
                  if (var8.test(var13)) {
                     var9.add(var13.immutable());
                  }
               }
            }
         }
      }

      var9.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var3)));

      for (BlockPos var16 : var9) {
         if (var7.size() >= 36) {
            break;
         }

         if (!var7.contains(var16)) {
            List var17 = TargetedMineLogic.expandSafeVein(var0, var16, var8, 36 - var7.size());
            var7.addAll(var17);
         }
      }

      ArrayList var15 = new ArrayList(var7);
      var15.sort(Comparator.<BlockPos, Boolean>comparing(var1x -> !hasAnyAirNeighbor(var0, var1x)).thenComparingDouble(var1x -> var1x.distSqr(var3)));
      return var15;
   }

   private static List<BlockPos> collectTunnelAssistTargets(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, BlockPos var3, BlockState var4) {
      BlockPos var5 = var2.blockPosition();
      BlockPos var6 = var5.below();
      BlockPos var7 = var1.blockPosition().below();
      boolean var8 = var3.getY() < var5.getY();
      ArrayList var9 = new ArrayList();

      for (int var10 = -3; var10 <= 3; var10++) {
         for (int var11 = -3; var11 <= 3; var11++) {
            for (int var12 = -1; var12 <= 2; var12++) {
               BlockPos var13 = var3.offset(var10, var12, var11);
               if (!var13.equals(var6) && !var13.equals(var7) && (var8 || var13.getY() >= var5.getY())) {
                  BlockState var14 = var0.getBlockState(var13);
                  if (matchesSameOreOrBlock(var14, var4)
                     && hasAnyAirNeighbor(var0, var13)
                     && !BoryaModCompatHelper.isProtectedModdedBlock(var14)
                     && TargetedMineLogic.isSafeToMineBlock(var0, var1, var13, var14)
                     && !TargetedMineLogic.isProtectedHouseBlock(var0, var1, var13, false)) {
                     var9.add(var13.immutable());
                  }
               }
            }
         }
      }

      var9.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var3)));
      return var9.size() > 6 ? new ArrayList<>(var9.subList(0, 6)) : var9;
   }

   private static boolean hasAnyAirNeighbor(ServerLevel var0, BlockPos var1) {
      for (Direction var5 : Direction.values()) {
         BlockPos var6 = var1.relative(var5);
         if (var0.getBlockState(var6).getCollisionShape(var0, var6).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && !var0.isRemoved()) {
         UUID var2 = var0.getUUID();
         ResourceKey var3 = var1.dimension();
         ResourceKey var4 = LAST_BORYA_DIM.put(var2, var3);
         if (var4 != null && !var4.equals(var3)) {
            ensureSafePostPortalArrival(var0, var1);
         }

         long var5 = var1.getGameTime();
         BoryaSmartMineHelper.SoloMineWatch var7 = SOLO_MINE_WATCH.get(var2);
         if (var7 != null) {
            if (var5 <= var7.expiresTick
               && !BoryaFollowHelper.isStayMode(var0)
               && !BoryaFollowHelper.isFollowingPlayer(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !var0.вПутиДомой()) {
               if (var5 - var7.startTick >= 40L) {
                  boolean var8 = var0.свояШахта() != null && (var0.свояШахта().вПоходе() || var0.свояШахта().ждётДождя());
                  if (!var8) {
                     SOLO_MINE_WATCH.remove(var2);
                     List var9 = TargetedMineLogic.findSafeResourceBlocks(
                        var1,
                        var0,
                        var0.blockPosition(),
                        36,
                        var0x -> var0x.is(BlockTags.COAL_ORES)
                           || var0x.is(BlockTags.IRON_ORES)
                           || var0x.is(BlockTags.COPPER_ORES)
                           || var0x.is(BlockTags.GOLD_ORES)
                           || var0x.is(BlockTags.DIAMOND_ORES)
                           || var0x.is(BlockTags.REDSTONE_ORES)
                           || var0x.is(BlockTags.LAPIS_ORES)
                           || var0x.is(BlockTags.EMERALD_ORES),
                        14,
                        false
                     );
                     if (var9.isEmpty()) {
                        var9 = TargetedMineLogic.findSafeResourceBlocks(
                           var1,
                           var0,
                           var0.blockPosition(),
                           24,
                           var0x -> var0x.is(Blocks.STONE)
                              || var0x.is(Blocks.DEEPSLATE)
                              || var0x.is(Blocks.COAL_ORE),
                           10,
                           false
                        );
                     }

                     if (!var9.isEmpty()) {
                        AddonBoryaState.Data var10 = AddonBoryaState.of(var0);
                        var10.targetedMineQueue.clear();
                        var10.targetedMineQueue.addAll(var9);
                        var10.targetedMineLabel = var7.label != null ? var7.label : "руду";
                        var10.targetedMineDeliverTo = var7.requesterId;
                        AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, 4800L);
                     }
                  }
               }
            } else {
               SOLO_MINE_WATCH.remove(var2);
            }
         }

         if (var5 >= NEXT_MINE_FINDS_TICK.getOrDefault(var2, 0L)) {
            NEXT_MINE_FINDS_TICK.put(var2, var5 + 20L);
            tickMineFindsTreasure(var0, var1);
         }

         if (var5 >= NEXT_PROACTIVE_SCAN_TICK.getOrDefault(var2, 0L)) {
            NEXT_PROACTIVE_SCAN_TICK.put(var2, var5 + 40L);
            tryStartProactiveOreMining(var0, var1, var5);
         }

         UUID var11 = ACTIVE_AUTO_ASSIST.get(var2);
         if (var11 != null) {
            if (!AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)) {
               clearAutoAssist(var0);
            } else {
               ServerPlayer var12 = var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var11) : null;
               if (var0.getTarget() != null || var12 == null || !var12.isAlive() || var12.level() != var1 || var12.distanceToSqr(var0) > 784.0) {
                  AddonBoryaState.Data var13 = AddonBoryaState.of(var0);
                  var13.targetedMineQueue.clear();
               }
            }
         }
      }
   }

   public static boolean isAutoAssistActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_AUTO_ASSIST.containsKey(var0.getUUID());
   }

   private static void tryStartProactiveOreMining(BoryaEntity var0, ServerLevel var1, long var2) {
      UUID var4 = var0.getUUID();
      if (!ACTIVE_AUTO_ASSIST.containsKey(var4)
         && CoreBugFixHooks.canBoryaMineOre()
         && BoryaFollowHelper.isFollowingPlayer(var0)
         && !AddonBoryaState.hasAnyOrder(var0)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
         && var0.getTarget() == null
         && !var0.погиб()
         && !var0.вОбмороке()
         && !var0.isSleeping()
         && !var0.isPassenger()
         && !ElytraFlightHelper.isFlying(var0)
         && var2 >= ASSIST_COOLDOWN.getOrDefault(var4, 0L)) {
         ServerPlayer var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 16.0);
         if (var5 != null && var5.isAlive() && !var5.isSpectator() && !var5.isCreative()) {
            BlockPos var6 = var0.blockPosition();
            BlockPos var7 = var5.blockPosition().below();
            BlockPos var8 = var6.below();
            BlockPos var9 = null;
            BlockState var10 = null;
            double var11 = Double.MAX_VALUE;
            MutableBlockPos var13 = new MutableBlockPos();

            for (int var14 = -5; var14 <= 5; var14++) {
               for (int var15 = -5; var15 <= 5; var15++) {
                  for (int var16 = -2; var16 <= 3; var16++) {
                     var13.set(var6.getX() + var14, var6.getY() + var16, var6.getZ() + var15);
                     if (var1.isLoaded(var13) && !var13.equals(var7) && !var13.equals(var8) && !TargetedMineLogic.isNearHome(var0, var13)) {
                        BlockState var17 = var1.getBlockState(var13);
                        if (TargetedMineLogic.isAnyOre(var17)
                           && hasAnyAirNeighbor(var1, var13)
                           && !BoryaModCompatHelper.isProtectedModdedBlock(var17)
                           && hasUsableToolFor(var0, var17)
                           && TargetedMineLogic.isSafeToMineBlock(var1, var0, var13, var17)
                           && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var13, false)) {
                           double var18 = var13.distSqr(var6);
                           if (var18 < var11) {
                              var11 = var18;
                              var9 = var13.immutable();
                              var10 = var17;
                           }
                        }
                     }
                  }
               }
            }

            if (var9 != null && var10 != null) {
               BlockPos var21 = var9;
               BlockState var22 = var10;
               List var23 = TargetedMineLogic.expandSafeVein(
                  var1,
                  var21,
                  var5x -> var1.isLoaded(var5x)
                     && !var5x.equals(var7)
                     && !var5x.equals(var8)
                     && matchesSameOreOrBlock(var1.getBlockState(var5x), var22)
                     && TargetedMineLogic.isSafeToMineBlock(var1, var0, var5x, var1.getBlockState(var5x))
                     && !TargetedMineLogic.isProtectedHouseBlock(var1, var0, var5x, false),
                  16
               );
               if (!var23.isEmpty()) {
                  AddonBoryaState.Data var24 = AddonBoryaState.of(var0);
                  LinkedHashSet var25 = new LinkedHashSet<>(var24.targetedMineQueue);

                  for (BlockPos var20 : var23) {
                     if (var25.size() >= 18) {
                        break;
                     }

                     if (var25.add(var20)) {
                        var24.targetedMineQueue.add(var20);
                     }
                  }

                  if (!var24.targetedMineQueue.isEmpty()) {
                     var24.targetedMineLabel = "руду рядом";
                     var24.targetedMineDeliverTo = var5.getUUID();
                     ACTIVE_AUTO_ASSIST.put(var4, var5.getUUID());
                     RESTORE_FOLLOW_AFTER_ASSIST.add(var4);
                     var0.flip("ходить за мной", false);
                     BoryaFollowHelper.onClearedStayMode(var0);
                     AddonBoryaState.startOrder(var0, AddonBoryaState.Order.MINE_TARGET, 1800L);
                     if (var2 >= ASSIST_SPEAK_COOLDOWN.getOrDefault(var4, 0L)) {
                        ASSIST_SPEAK_COOLDOWN.put(var4, var2 + 900L);
                        AddonSpeech.speakExact(
                           var0, "Смотри, тут жила руды! Щас быстренько добуду и догоню!", "радость", 9, null, Vec3.atCenterOf(var21)
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static void clearAutoAssist(BoryaEntity var0) {
      if (var0 != null) {
         UUID var1 = var0.getUUID();
         if (ACTIVE_AUTO_ASSIST.remove(var1) != null && var0.level() instanceof ServerLevel var2) {
            ASSIST_COOLDOWN.put(var1, var2.getGameTime() + 40L);
         }

         if (RESTORE_FOLLOW_AFTER_ASSIST.remove(var1) && var0.isAlive() && !BoryaFollowHelper.isStayMode(var0) && !AddonBoryaState.hasAnyOrder(var0)) {
            var0.flip("ходить за мной", true);
            BoryaFollowHelper.onFollowStarted(var0);
         }
      }
   }

   public static boolean isStrictlySafeArrival(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         if (var1.getY() <= var0.getMinY() + 1) {
            return false;
         }

         if (Level.NETHER.equals(var0.dimension()) && var1.getY() >= 122) {
            return false;
         }

         if (var0.getFluidState(var1).isEmpty()
            && var0.getFluidState(var1.above()).isEmpty()
            && var0.getFluidState(var1.below()).isEmpty()) {
            BlockState var2 = var0.getBlockState(var1);
            BlockState var3 = var0.getBlockState(var1.above());
            BlockState var4 = var0.getBlockState(var1.below());
            if (!var2.getCollisionShape(var0, var1).isEmpty() || !var3.getCollisionShape(var0, var1.above()).isEmpty()) {
               return false;
            }

            if (!isHazardArrivalBlock(var2) && !isHazardArrivalBlock(var3) && !isHazardArrivalBlock(var4)) {
               if (Level.NETHER.equals(var0.dimension()) && var1.getY() >= 120 && var4.is(Blocks.BEDROCK)) {
                  return false;
               } else {
                  return !var4.isFaceSturdy(var0, var1.below(), Direction.UP) ? false : hasOpenHorizontalNeighbor(var0, var1);
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean hasOpenHorizontalNeighbor(ServerLevel var0, BlockPos var1) {
      for (Direction var3 : Plane.HORIZONTAL) {
         BlockPos var4 = var1.relative(var3);
         if (var0.getBlockState(var4).getCollisionShape(var0, var4).isEmpty()
            && var0.getBlockState(var4.above()).getCollisionShape(var0, var4.above()).isEmpty()
            && var0.getFluidState(var4).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private static boolean isHazardArrivalBlock(BlockState var0) {
      if (var0 != null && !var0.isAir()) {
         Block var1 = var0.getBlock();
         return var1 == Blocks.LAVA
            || var1 == Blocks.FIRE
            || var1 == Blocks.SOUL_FIRE
            || var1 == Blocks.MAGMA_BLOCK
            || var1 == Blocks.CAMPFIRE
            || var1 == Blocks.SOUL_CAMPFIRE
            || var1 == Blocks.CACTUS
            || var1 == Blocks.SWEET_BERRY_BUSH
            || var1 == Blocks.POWDER_SNOW
            || var1 == Blocks.WITHER_ROSE
            || var1 == Blocks.NETHER_PORTAL
            || var1 == Blocks.END_PORTAL;
      } else {
         return false;
      }
   }

   public static BlockPos findStrictlySafeArrival(ServerLevel var0, BlockPos var1, int var2) {
      if (var0 != null && var1 != null) {
         BlockPos var3 = null;
         double var4 = Double.MAX_VALUE;
         MutableBlockPos var6 = new MutableBlockPos();

         for (int var7 = 0; var7 <= var2; var7++) {
            for (int var8 = -var7; var8 <= var7; var8++) {
               for (int var9 = -var7; var9 <= var7; var9++) {
                  if (var7 <= 0 || Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                     for (int var10 = -4; var10 <= 6; var10++) {
                        var6.set(var1.getX() + var8, var1.getY() + var10, var1.getZ() + var9);
                        if (isStrictlySafeArrival(var0, var6)) {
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

         if (Level.END.equals(var0.dimension())) {
            BlockPos var13 = new BlockPos(100, 49, 0);

            for (int var14 = 0; var14 <= 4; var14++) {
               for (int var15 = -var14; var15 <= var14; var15++) {
                  for (int var16 = -var14; var16 <= var14; var16++) {
                     for (int var17 = -2; var17 <= 3; var17++) {
                        var6.set(var13.getX() + var15, var13.getY() + var17, var13.getZ() + var16);
                        if (isStrictlySafeArrival(var0, var6)) {
                           return var6.immutable();
                        }
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static void ensureSafePostPortalArrival(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && !var0.isRemoved()) {
         LAST_BORYA_DIM.put(var0.getUUID(), var1.dimension());
         var0.clearFire();
         var0.fallDistance = 0.0F;
         if (Level.NETHER.equals(var1.dimension())) {
            var0.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false));
            var0.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 0, false, false));
         }

         BlockPos var2 = var0.blockPosition();
         if (!Level.END.equals(var1.dimension())
            && (
               var1.getBlockState(var2).is(Blocks.NETHER_PORTAL)
                  || var1.getBlockState(var2.above()).is(Blocks.NETHER_PORTAL)
                  || var1.getBlockState(var2.below()).is(Blocks.NETHER_PORTAL)
            )) {
            BlockPos var3 = PortalAndDimensionHelper.findExactNetherPortalInteriorFeet(var1, var2, 2);
            if (var3 != null) {
               var0.snapTo(var3.getX() + 0.5, var3.getY() + 0.05, var3.getZ() + 0.5, var0.getYRot(), var0.getXRot());
               var0.setDeltaMovement(Vec3.ZERO);
               var0.fallDistance = 0.0F;
               var0.setPortalCooldown();
               return;
            }
         }

         if (!isStrictlySafeArrival(var1, var2) || !var1.noCollision(var0) || var0.isInWall()) {
            if (!Level.END.equals(var1.dimension())) {
               BlockPos var11 = PortalAndDimensionHelper.findExactNetherPortalInteriorFeet(var1, var2, 24);
               if (var11 != null) {
                  var0.snapTo(
                     var11.getX() + 0.5, var11.getY() + 0.05, var11.getZ() + 0.5, var0.getYRot(), var0.getXRot()
                  );
                  var0.setDeltaMovement(Vec3.ZERO);
                  var0.fallDistance = 0.0F;
                  var0.setPortalCooldown();
                  return;
               }
            }

            BlockPos var12 = findStrictlySafeArrival(var1, var2, 12);
            if (var12 == null) {
               ServerPlayer var4 = null;
               double var5 = 2304.0;

               for (ServerPlayer var8 : var1.players()) {
                  if (var8 != null && var8.isAlive() && !var8.isSpectator()) {
                     double var9 = var8.distanceToSqr(var0);
                     if (var9 < var5) {
                        var5 = var9;
                        var4 = var8;
                     }
                  }
               }

               if (var4 != null) {
                  var12 = findStrictlySafeArrival(var1, var4.blockPosition(), 5);
               }
            }

            if (var12 != null) {
               var0.snapTo(var12.getX() + 0.5, var12.getY() + 0.05, var12.getZ() + 0.5, var0.getYRot(), var0.getXRot());
               var0.setDeltaMovement(Vec3.ZERO);
               var0.fallDistance = 0.0F;
            }
         }
      }
   }

   private static void tickMineFindsTreasure(BoryaEntity var0, ServerLevel var1) {
      if (MineProgress.взят("находки")) {
         if (!(var0.getY() > 48.0) && var0.getTarget() == null) {
            boolean var2 = AddonBoryaState.isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET) || var0.свояШахта() != null && var0.свояШахта().вПоходе();
            if (!var2) {
               Task var3 = var0.tasks() != null ? var0.tasks().current() : null;
               if (var3 != null) {
                  String var4 = var3.getClass().getSimpleName();
                  var2 = "Добывает".equals(var4) || "СамВШахту".equals(var4) || "СвояШахта".equals(var4);
               }
            }

            if (var2 || var0.swinging && var0.getMainHandItem().getItem() instanceof PickaxeItem) {
               long var16 = var1.getGameTime();
               long var5 = LAST_MINE_FIND_TICK.getOrDefault(var0.getUUID(), -99999L);
               if (var16 - var5 >= 2400L) {
                  if (var1.random.nextInt(45) == 0) {
                     ItemStack var7 = rollMineFindLoot(var1);
                     if (!var7.isEmpty()) {
                        LAST_MINE_FIND_TICK.put(var0.getUUID(), var16);
                        AddonBoryaState.stowOrDrop(var0, var7);
                        var1.sendParticles(ParticleTypes.ENCHANT, var0.getX(), var0.getY() + 1.1, var0.getZ(), 14, 0.4, 0.45, 0.4, 0.15);
                        var1.sendParticles(ParticleTypes.HAPPY_VILLAGER, var0.getX(), var0.getY() + 1.2, var0.getZ(), 5, 0.3, 0.25, 0.3, 0.02);
                        var1.playSound(null, var0.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.15F);
                        ServerPlayer var8 = null;
                        UUID var9 = BoryaMultiplayerHelper.getOwnerUuid(var0);
                        if (var9 != null && var1.getServer() != null) {
                           ServerPlayer var10 = var1.getServer().getPlayerList().getPlayer(var9);
                           if (var10 != null && var10.isAlive() && var10.level() == var1 && var10.distanceToSqr(var0) <= 576.0) {
                              var8 = var10;
                           }
                        }

                        if (var8 == null) {
                           double var17 = 576.0;

                           for (ServerPlayer var13 : var1.players()) {
                              if (var13 != null && var13.isAlive() && !var13.isSpectator()) {
                                 double var14 = var13.distanceToSqr(var0);
                                 if (var14 < var17) {
                                    var17 = var14;
                                    var8 = var13;
                                 }
                              }
                           }
                        }

                        if (var8 != null) {
                           String var18 = var7.is(Items.GOLDEN_APPLE)
                              ? "золотое яблоко"
                              : (var7.is(Items.ENCHANTED_BOOK) ? "зачарованную книгу" : "пластинку");
                           AddonSpeech.speakExact(
                              var0,
                              "Ого!! Смотри какую находку я откопал в шахте — " + var18 + "! Положил в свой мешок!",
                              "радость",
                              9,
                              null,
                              var8.getEyePosition()
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static ItemStack rollMineFindLoot(ServerLevel var0) {
      int var1 = var0.random.nextInt(100);
      if (var1 < 45) {
         try {
            RegistryLookup var2 = var0.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            ResourceKey[] var3 = new ResourceKey[]{
               Enchantments.EFFICIENCY,
               Enchantments.UNBREAKING,
               Enchantments.FORTUNE,
               Enchantments.SHARPNESS,
               Enchantments.PROTECTION,
               Enchantments.FEATHER_FALLING,
               Enchantments.LOOTING,
               Enchantments.SILK_TOUCH,
               Enchantments.MENDING
            };
            int[] var4 = new int[]{4, 3, 2, 3, 3, 3, 2, 1, 1};
            int var5 = var0.random.nextInt(var3.length);
            Holder var6 = (Holder)var2.get(var3[var5]).orElse(null);
            if (var6 != null) {
               int var7 = 1 + var0.random.nextInt(var4[var5]);
               return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(var6, var7));
            }
         } catch (Throwable var8) {
         }

         return new ItemStack(Items.GOLDEN_APPLE);
      } else {
         return var1 < 75 ? new ItemStack(Items.GOLDEN_APPLE) : new ItemStack(FIND_DISCS[var0.random.nextInt(FIND_DISCS.length)]);
      }
   }

   private static final class MineStreak {
      Block block;
      String oreGroup;
      BlockPos lastPos;
      long lastTick;
      int count;
   }

   private static final class NativeMineWatch {
      BlockPos targetPos;
      long firstTick;
      long sinceTick;
      double bestDistSq;
      double lastX;
      double lastY;
      double lastZ;
   }

   private static final class SoloMineWatch {
      final UUID requesterId;
      final String label;
      final long startTick;
      final long expiresTick;

      SoloMineWatch(UUID var1, String var2, long var3, long var5) {
         this.requesterId = var1;
         this.label = var2;
         this.startTick = var3;
         this.expiresTick = var5;
      }
   }
}
