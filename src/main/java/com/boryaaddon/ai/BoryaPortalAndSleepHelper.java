package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.server.MinecraftServer;

public final class BoryaPortalAndSleepHelper {
   private static final Map<UUID, ResourceKey<Level>> LAST_PLAYER_DIM = new ConcurrentHashMap<>();
   private static final Map<UUID, Vec3> LAST_END_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, ResourceKey<Level>> PLAYER_DIED_IN_DIM = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot> STRANDED_ON_DEATH = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot> LAST_KNOWN_BORYA_LOC = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPortalAndSleepHelper.PendingChunkRecall> PENDING_CHUNK_RECALLS = new ConcurrentHashMap<>();
   private static final UUID SINGLEPLAYER_FALLBACK_KEY = new UUID(0L, 1L);
   private static final Map<UUID, BoryaPortalAndSleepHelper.PortalAssistState> PORTAL_ASSIST = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaPortalAndSleepHelper.SleepSession> SLEEP_SESSIONS = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NO_BED_WAITING = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NATIVE_SLEEP_SCAN_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NO_BED_LAST_SPOKEN_DAY = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> END_GATEWAY_COOLDOWN = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> END_GATEWAY_NOTP_HINT = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_GATEWAY_CHECK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_LOC_SNAPSHOT_TICK = new ConcurrentHashMap<>();
   private static boolean portalReflectInit;
   private static Field statesMapField;
   private static Field pendingPortalPosField;
   private static Field pendingEndPortalField;
   private static Field pendingUntilField;
   private static Method teleportThroughMethod;
   private static final Map<UUID, Long> MANUAL_WAKE_COOLDOWN = new ConcurrentHashMap<>();
   private static Field customTeleportField;
   private static boolean customTeleportChecked;

   private BoryaPortalAndSleepHelper() {
   }

   public static void clearAll() {
      LAST_PLAYER_DIM.clear();
      LAST_END_POS.clear();
      PLAYER_DIED_IN_DIM.clear();
      STRANDED_ON_DEATH.clear();
      LAST_KNOWN_BORYA_LOC.clear();
      PENDING_CHUNK_RECALLS.clear();
      PORTAL_ASSIST.clear();
      SLEEP_SESSIONS.clear();
      NO_BED_WAITING.clear();
      NATIVE_SLEEP_SCAN_COOLDOWN.clear();
      NO_BED_LAST_SPOKEN_DAY.clear();
      END_GATEWAY_COOLDOWN.clear();
      END_GATEWAY_NOTP_HINT.clear();
      NEXT_GATEWAY_CHECK_TICK.clear();
      NEXT_LOC_SNAPSHOT_TICK.clear();
      MANUAL_WAKE_COOLDOWN.clear();
   }

   public static boolean isSleepActive(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.getUUID());
      return var1 != null;
   }

   public static boolean isSleepingSessionSleeping(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.getUUID());
      return var1 != null && var1.sleepingNow;
   }

   public static boolean isWaitingWithoutBed(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         Long var3 = NO_BED_WAITING.get(var0.getUUID());
         if (var3 == null) {
            return false;
         }

         if (var1.getGameTime() < var3 && isOwnerSleepingNearby(var0)) {
            return true;
         }

         NO_BED_WAITING.remove(var0.getUUID(), var3);
         return false;
      } else {
         return false;
      }
   }

   public static void anchorSleepingBorya(BoryaEntity var0) {
      if (var0 != null) {
         BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.getUUID());
         BlockPos var2 = var1 != null && var1.bedHeadPos != null ? var1.bedHeadPos : (BlockPos)var0.getSleepingPos().orElse(null);
         if (var2 != null) {
            var0.setPos(var2.getX() + 0.5, var2.getY() + 0.6875, var2.getZ() + 0.5);
            var0.setDeltaMovement(Vec3.ZERO);
            var0.fallDistance = 0.0F;
         }
      }
   }

   public static boolean isHeadingToBed(BoryaEntity var0) {
      return isSleepActive(var0) || var0 != null && var0.isSleeping();
   }

   public static boolean hasSleptLongEnough(BoryaEntity var0) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var1)) {
         return false;
      }

      if (var0.свояШахта() != null && var0.свояШахта().вПоходе()) {
         return true;
      }

      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var0);
      if (var4 != null && var1.getServer() != null) {
         ServerPlayer var3 = var1.getServer().getPlayerList().getPlayer(var4);
         if (var3 == null || !var3.isAlive() || !var3.level().dimension().equals(Level.OVERWORLD) || !var3.isSleeping()) {
            return true;
         }
      }

      if (!var0.isSleeping()) {
         return false;
      }

      BoryaPortalAndSleepHelper.SleepSession var5 = SLEEP_SESSIONS.get(var0.getUUID());
      return var5 != null && var5.sleepingNow ? var1.getGameTime() - var5.startedTick >= 35L : false;
   }

   public static boolean isOwnerSleepingNearby(BoryaEntity var0) {
      if (!(var0 != null && var0.level() instanceof ServerLevel var1)) {
         return false;
      } else {
         return var1.dimension().equals(Level.OVERWORLD) && isNightOrThunder(var1) ? findNearbySleepingPlayer(var1, var0, 36.0) != null : false;
      }
   }

   public static boolean isTaskAllowedAtBedtime(Task var0) {
      if (var0 == null) {
         return true;
      }

      if (var0 instanceof Sleep) {
         return true;
      }

      String var1 = var0.getClass().getSimpleName();
      return "Sleep".equals(var1)
         || "BedShelter".equals(var1)
         || "Shelter".equals(var1)
         || "Fight".equals(var1)
         || "Foe".equals(var1)
         || "Faint".equals(var1)
         || "Fallen".equals(var1)
         || "Поесть".equals(var1);
   }

   public static boolean wakeUpManually(BoryaEntity var0, ServerLevel var1) {
      if (var0 == null) {
         return false;
      }

      boolean var2 = SLEEP_SESSIONS.containsKey(var0.getUUID()) || var0.isSleeping() || var0.tasks() != null && var0.tasks().current() instanceof Sleep;
      cancelSleep(var0);
      if (var1 != null) {
         MANUAL_WAKE_COOLDOWN.put(var0.getUUID(), var1.getGameTime() + 2400L);
      }

      return var2;
   }

   public static void cancelSleep(BoryaEntity var0) {
      if (var0 != null) {
         NO_BED_WAITING.remove(var0.getUUID());
         NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.getUUID());
         BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.remove(var0.getUUID());
         boolean var2 = var0.isSleeping();
         boolean var3 = var0.tasks() != null && var0.tasks().current() instanceof Sleep;
         if (var1 != null || var2 || var3) {
            if (var2) {
               try {
                  var0.stopSleeping();
               } catch (Throwable var9) {
               }
            }

            if (var3 && var0.tasks() != null) {
               try {
                  var0.tasks().прервать(var0, "пора вставать");
               } catch (Throwable var8) {
               }
            }

            try {
               var0.stop();
            } catch (Throwable var7) {
            }

            try {
               var0.getNavigation().stop();
            } catch (Throwable var6) {
            }

            try {
               if (var0.bubble() != null) {
                  var0.bubble().спит(false);
               }
            } catch (Throwable var5) {
            }

            AddonBoryaState.Data var4 = AddonBoryaState.of(var0);
            if (var4 != null && ("Идёт к кровати".equals(var4.statusText) || "Спит".equals(var4.statusText))) {
               var4.statusText = null;
            }
         }
      }
   }

   public static void onServerTick(MinecraftServer var0) {
      if (var0 != null) {
         tickPendingChunkRecalls(var0);

         for (ServerPlayer var2 : var0.getPlayerList().getPlayers()) {
            if (var2 != null) {
               ServerLevel var3 = var2.level();
               if (var3 != null) {
                  ResourceKey var4 = var3.dimension();
                  if (!var2.isAlive()) {
                     LAST_END_POS.remove(var2.getUUID());
                     if (PLAYER_DIED_IN_DIM.putIfAbsent(var2.getUUID(), var4) == null) {
                        snapshotOwnedBoryaInDim(var3, var2, var4);
                     }
                  } else {
                     ResourceKey var5 = LAST_PLAYER_DIM.put(var2.getUUID(), var4);
                     if (var5 != null && !var5.equals(var4)) {
                        BoryaPetNetwork.sendLockedChestsTo(var2);
                     }

                     ResourceKey var6 = PLAYER_DIED_IN_DIM.get(var2.getUUID());
                     if (var6 != null) {
                        PLAYER_DIED_IN_DIM.remove(var2.getUUID());
                        BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var7 = STRANDED_ON_DEATH.remove(var2.getUUID());
                        if (!var6.equals(var4)) {
                           pullBoryasFromDimToPlayer(var0, var2, var3, var6, var7, true);
                           continue;
                        }

                        pullFarSameDimBoryaOnRespawn(var0, var3, var2, var7);
                     }

                     if (Level.END.equals(var5) && Level.OVERWORLD.equals(var4)) {
                        LAST_END_POS.remove(var2.getUUID());
                        pullBoryasFromDimToPlayer(var0, var2, var3, Level.END, null, false);
                     } else if (Level.END.equals(var4)) {
                        Vec3 var16 = var2.position();
                        Vec3 var8 = LAST_END_POS.put(var2.getUUID(), var16);
                        if (Level.END.equals(var5) && var8 != null) {
                           double var9 = var16.x - var8.x;
                           double var11 = var16.z - var8.z;
                           double var13 = var9 * var9 + var11 * var11;
                           boolean var15 = var13 >= 25600.0
                              || var13 >= 4096.0
                                 && (hasEndGatewayNear(var3, BlockPos.containing(var16), 14) || hasEndGatewayNear(var3, BlockPos.containing(var8), 14));
                           if (var15) {
                              pullBoryaThroughEndGateway(var0, var3, var2, var8);
                           }
                        }
                     } else {
                        LAST_END_POS.remove(var2.getUUID());
                     }
                  }
               }
            }
         }
      }
   }

   private static void enqueueChunkRecall(MinecraftServer var0, ServerPlayer var1, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         ServerLevel var4 = var0.getLevel(var2.dim);
         if (var4 != null) {
            BoryaPortalAndSleepHelper.PendingChunkRecall var5 = PENDING_CHUNK_RECALLS.get(var1.getUUID());
            boolean var6 = var5 != null && var5.srcDim.equals(var2.dim) && var5.chunkX == var2.chunkX && var5.chunkZ == var2.chunkZ;
            long var7 = ChunkPos.asLong(var2.chunkX, var2.chunkZ);
            boolean var9 = var4.getForceLoadedChunks().contains(var7);
            boolean var10 = var6 && var5.forcedByUs;
            if (!var9 && !var10) {
               try {
                  var4.setChunkForced(var2.chunkX, var2.chunkZ, true);
                  var10 = true;
               } catch (Throwable var12) {
               }
            }

            BoryaPortalAndSleepHelper.PendingChunkRecall var11 = PENDING_CHUNK_RECALLS.put(
               var1.getUUID(),
               new BoryaPortalAndSleepHelper.PendingChunkRecall(var1.getUUID(), var2.boryaUuid, var2.dim, var2.chunkX, var2.chunkZ, var10, var3)
            );
            if (var11 != null && var11.forcedByUs && !var6) {
               releaseForcedChunk(var0, var11);
            }
         }
      }
   }

   private static void releaseForcedChunk(MinecraftServer var0, BoryaPortalAndSleepHelper.PendingChunkRecall var1) {
      if (var0 != null && var1 != null && var1.forcedByUs) {
         ServerLevel var2 = var0.getLevel(var1.srcDim);
         if (var2 != null) {
            try {
               var2.setChunkForced(var1.chunkX, var1.chunkZ, false);
            } catch (Throwable var4) {
            }
         }
      }
   }

   private static void tickPendingChunkRecalls(MinecraftServer var0) {
      if (!PENDING_CHUNK_RECALLS.isEmpty()) {
         Iterator var1 = PENDING_CHUNK_RECALLS.entrySet().iterator();

         while (var1.hasNext()) {
            BoryaPortalAndSleepHelper.PendingChunkRecall var2 = (BoryaPortalAndSleepHelper.PendingChunkRecall)((Entry)var1.next()).getValue();
            ServerPlayer var3 = var0.getPlayerList().getPlayer(var2.playerUuid);
            ServerLevel var4 = var0.getLevel(var2.srcDim);
            if (var3 != null && var3.isAlive() && var4 != null) {
               if (var4.getEntity(var2.boryaUuid) instanceof BoryaEntity var6
                  && var6.isAlive()
                  && !var6.isRemoved()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var6, var3)) {
                  ServerLevel var7 = var3.level();
                  if ("gateway".equals(var2.mode)) {
                     executeGatewayTeleport(var7, var3, var6);
                  } else if ("respawn".equals(var2.mode)) {
                     executeRespawnTeleport(var7, var3, var6);
                  } else {
                     executeChatRecallTeleport(var7, var3, var6);
                  }

                  releaseForcedChunk(var0, var2);
                  var1.remove();
               } else if (--var2.ticksRemaining <= 0) {
                  releaseForcedChunk(var0, var2);
                  var1.remove();
               }
            } else {
               releaseForcedChunk(var0, var2);
               var1.remove();
            }
         }
      }
   }

   private static void pullBoryaThroughEndGateway(MinecraftServer var0, ServerLevel var1, ServerPlayer var2, Vec3 var3) {
      if (var1 != null && var2 != null && var2.isAlive()) {
         BoryaEntity var4 = findLoadedOwnedOrUnownedInDim(var1, var2, var3, false);
         if (var4 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var5 = getSnapshotForPlayer(var2);
            if (var5 != null && var1.dimension().equals(var5.dim)) {
               enqueueChunkRecall(var0, var2, var5, "gateway");
            } else {
               if (var3 != null) {
                  BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var0);
                  BoryaMultiplayerData.Profile var7 = var6 != null ? var6.getByOwner(var2.getUUID()) : null;
                  if (var7 != null && var7.boryaUuid != null) {
                     BlockPos var8 = BlockPos.containing(var3);
                     enqueueChunkRecall(
                        var0,
                        var2,
                        new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                           var7.boryaUuid, Level.END, var8.getX() >> 4, var8.getZ() >> 4
                        ),
                        "gateway"
                     );
                  }
               }
            }
         } else {
            executeGatewayTeleport(var1, var2, var4);
         }
      }
   }

   private static void executeGatewayTeleport(ServerLevel var0, ServerPlayer var1, BoryaEntity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive() && !var2.isRemoved() && !var2.погиб() && !var2.вОбмороке()) {
         if (CoreBugFixHooks.isAutoTeleportDisabled(var2, var1)) {
            long var8 = var0.getGameTime();
            long var9 = END_GATEWAY_NOTP_HINT.getOrDefault(var1.getUUID(), 0L);
            if (var8 >= var9) {
               END_GATEWAY_NOTP_HINT.put(var1.getUUID(), var8 + 400L);
               var1.sendSystemMessage(
                  Component.literal("§6✦ §eБоря §8» §7остался у врат Энда, потому что включён запрет ТП (§eN§7). Нажми §eN §7или напиши §f«боря тп»§7.")
               );
            }
         } else if (!BoryaFollowHelper.isStayMode(var2) && !BoryaSmartBrain.isExplicitStayMode(var2)) {
            AddonBoryaState.Data var3 = AddonBoryaState.of(var2);
            if (var3 == null || var3.rescueDeathPos == null || !var3.rescuedItems.isEmpty()) {
               if (var2.level() != var0 || !(var2.distanceToSqr(var1) <= 1024.0)) {
                  Vec3 var4 = findSafeSpotNearPlayer(var0, var1);
                  if (!isSafeStandPos(var0, BlockPos.containing(var4))) {
                     var4 = var1.position().add(0.0, 0.25, 0.0);
                  }

                  try {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var2);
                     ElytraFlightHelper.forceLandIfFlying(var2);
                     if (var2.isPassenger()) {
                        var2.stopRiding();
                     }

                     var2.setTarget(null);
                     var2.stop();
                     var2.getNavigation().stop();
                     var2.clearFire();
                     var2.setDeltaMovement(Vec3.ZERO);
                     var2.fallDistance = 0.0F;
                     var2.teleportTo(var4.x, var4.y, var4.z);
                     var2.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
                     END_GATEWAY_COOLDOWN.put(var2.getUUID(), var0.getGameTime() + 100L);
                     BoryaFollowHelper.onClearedStayMode(var2);
                     UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var2);
                     LAST_KNOWN_BORYA_LOC.put(
                        var5 != null ? var5 : SINGLEPLAYER_FALLBACK_KEY,
                        new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                           var2.getUUID(), var0.dimension(), var2.chunkPosition().x, var2.chunkPosition().z
                        )
                     );
                     var0.playSound(null, var2.blockPosition(), SoundEvents.ENDER_PEARL_THROW, SoundSource.NEUTRAL, 0.65F, 1.12F);
                     var0.playSound(null, var2.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL, 0.75F, 1.1F);
                     var0.sendParticles(ParticleTypes.PORTAL, var2.getX(), var2.getY() + 1.0, var2.getZ(), 28, 0.45, 0.7, 0.45, 0.16);
                     BoryaReactionAnimHelper.playEmote(var2, var0, 4, 55);
                     AddonSpeech.speakExact(var2, "Проскочил за тобой через врата Энда! Ух, какие тут острова!", "радость", 9, null, var1.getEyePosition());
                  } catch (Throwable var7) {
                  }
               }
            }
         }
      }
   }

   private static boolean hasEndGatewayNear(ServerLevel var0, BlockPos var1, int var2) {
      if (var0 != null && var1 != null) {
         MutableBlockPos var3 = new MutableBlockPos();

         for (int var4 = -var2; var4 <= var2; var4 += 2) {
            for (int var5 = -var2; var5 <= var2; var5 += 2) {
               for (byte var6 = -4; var6 <= 6; var6 += 2) {
                  var3.set(var1.getX() + var4, var1.getY() + var6, var1.getZ() + var5);
                  if (var0.isLoaded(var3) && var0.getBlockState(var3).is(Blocks.END_GATEWAY)) {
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

   private static void tickEndGatewayProximity(BoryaEntity var0, ServerLevel var1) {
      if (Level.END.equals(var1.dimension()) && !var0.isPassenger() && !var0.isSleeping()) {
         long var2 = var1.getGameTime();
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_GATEWAY_CHECK_TICK.getOrDefault(var4, 0L)) {
            NEXT_GATEWAY_CHECK_TICK.put(var4, var2 + 8L);
            if (var2 >= END_GATEWAY_COOLDOWN.getOrDefault(var4, 0L)) {
               BlockPos var5 = var0.blockPosition();
               BlockPos var6 = null;
               MutableBlockPos var7 = new MutableBlockPos();

               label148:
               for (int var8 = -2; var8 <= 2; var8++) {
                  for (int var9 = -1; var9 <= 2; var9++) {
                     for (int var10 = -2; var10 <= 2; var10++) {
                        var7.set(var5.getX() + var8, var5.getY() + var9, var5.getZ() + var10);
                        if (var1.isLoaded(var7) && var1.getBlockState(var7).is(Blocks.END_GATEWAY)) {
                           var6 = var7.immutable();
                           break label148;
                        }
                     }
                  }
               }

               if (var6 != null) {
                  ServerPlayer var20 = null;
                  UUID var21 = BoryaMultiplayerHelper.getOwnerUuid(var0);
                  if (var21 != null && var1.getServer() != null) {
                     ServerPlayer var22 = var1.getServer().getPlayerList().getPlayer(var21);
                     if (var22 != null && var22.isAlive() && var22.level() == var1) {
                        var20 = var22;
                     }
                  }

                  if (var20 == null && var1.getNearestPlayer(var0, 2000.0) instanceof ServerPlayer var23 && var23.isAlive()) {
                     var20 = var23;
                  }

                  if (var20 != null && var20.distanceToSqr(var0) > 4096.0) {
                     executeGatewayTeleport(var1, var20, var0);
                  } else {
                     double var24 = var0.position().distanceToSqr(Vec3.atCenterOf(var6));
                     boolean var12 = hasTrapdoorAdjacent(var1, var6) && var24 <= 3.6;
                     boolean var13 = var24 <= 2.35 || var0.isCrouching();
                     if (var12 || var13) {
                        if (var20 == null || !(var20.distanceToSqr(var0) <= 256.0) || var12 || !(var24 > 1.75)) {
                           if (var1.getBlockEntity(var6) instanceof TheEndGatewayBlockEntity var14) {
                              Vec3 var25 = var14.getPortalPosition(var1, var6);
                              if (var25 != null
                                 && Double.isFinite(var25.x)
                                 && Double.isFinite(var25.y)
                                 && Double.isFinite(var25.z)
                                 && !(Math.abs(var25.x) > 100000.0)
                                 && !(Math.abs(var25.z) > 100000.0)
                                 && !(var25.y < 10.0)
                                 && !(var25.y > 250.0)) {
                                 BlockPos var16 = BlockPos.containing(var25);
                                 var1.getChunk(var16);
                                 Vec3 var17 = findSafeSpotNearBlock(var1, var16, 6);
                                 if (var17 != null) {
                                    try {
                                       CoreBugFixHooks.cancelAllPhase8Tasks(var0);
                                       ElytraFlightHelper.forceLandIfFlying(var0);
                                       var0.setTarget(null);
                                       var0.stop();
                                       var0.getNavigation().stop();
                                       var0.setDeltaMovement(Vec3.ZERO);
                                       var0.fallDistance = 0.0F;
                                       var0.teleportTo(var17.x, var17.y, var17.z);
                                       var0.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
                                       END_GATEWAY_COOLDOWN.put(var0.getUUID(), var2 + 100L);
                                       LAST_KNOWN_BORYA_LOC.put(
                                          var21 != null ? var21 : SINGLEPLAYER_FALLBACK_KEY,
                                          new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                                             var0.getUUID(), var1.dimension(), var0.chunkPosition().x, var0.chunkPosition().z
                                          )
                                       );
                                       var1.playSound(null, var0.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL, 0.75F, 1.1F);
                                       var1.sendParticles(
                                          ParticleTypes.PORTAL,
                                          var0.getX(),
                                          var0.getY() + 1.0,
                                          var0.getZ(),
                                          28,
                                          0.45,
                                          0.7,
                                          0.45,
                                          0.16
                                       );
                                    } catch (Throwable var19) {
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

   private static boolean hasTrapdoorAdjacent(ServerLevel var0, BlockPos var1) {
      MutableBlockPos var2 = new MutableBlockPos();

      for (int var3 = -2; var3 <= 2; var3++) {
         for (int var4 = -2; var4 <= 1; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               var2.set(var1.getX() + var3, var1.getY() + var4, var1.getZ() + var5);
               if (var0.isLoaded(var2) && var0.getBlockState(var2).getBlock() instanceof TrapDoorBlock) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static Vec3 findSafeSpotNearBlock(ServerLevel var0, BlockPos var1, int var2) {
      for (int var3 = 0; var3 <= var2; var3++) {
         for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
               if (var3 <= 0 || Math.abs(var4) == var3 || Math.abs(var5) == var3) {
                  for (int var6 = -3; var6 <= 4; var6++) {
                     BlockPos var7 = var1.offset(var4, var6, var5);
                     if (var7.getY() >= 10 && isSafeStandPos(var0, var7)) {
                        return new Vec3(var7.getX() + 0.5, var7.getY(), var7.getZ() + 0.5);
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static void pullFarSameDimBoryaOnRespawn(
      MinecraftServer var0, ServerLevel var1, ServerPlayer var2, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var3
   ) {
      if (var1 != null && var2 != null && var2.isAlive()) {
         BoryaEntity var4 = findLoadedOwnedOrUnownedInDim(var1, var2, null, true);
         if (var4 != null) {
            executeRespawnTeleport(var1, var2, var4);
         } else {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var5 = var3 != null && var1.dimension().equals(var3.dim) ? var3 : getSnapshotForPlayer(var2);
            if (var5 != null && var1.dimension().equals(var5.dim)) {
               enqueueChunkRecall(var0, var2, var5, "respawn");
            }
         }
      }
   }

   private static void executeRespawnTeleport(ServerLevel var0, ServerPlayer var1, BoryaEntity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.isAlive() && !var2.isRemoved()) {
         if (!CoreBugFixHooks.isAutoTeleportDisabled(var2, var1)) {
            if (var2.level() != var0 || !(var2.distanceToSqr(var1) <= 2304.0)) {
               if (!BoryaFollowHelper.isStayMode(var2) && !BoryaSmartBrain.isExplicitStayMode(var2)) {
                  AddonBoryaState.Data var3 = AddonBoryaState.of(var2);
                  if (var3 == null || var3.rescueDeathPos == null && var3.rescuedItems.isEmpty()) {
                     ResourceKey var4 = var2.level() != null ? var2.level().dimension() : var0.dimension();
                     boolean var5 = !var4.equals(var0.dimension());
                     Vec3 var6 = findOutOfViewRespawnSpot(var0, var1, var4, var5);

                     try {
                        CoreBugFixHooks.cancelAllPhase8Tasks(var2);
                        ElytraFlightHelper.forceLandIfFlying(var2);
                        if (var2.isPassenger()) {
                           var2.stopRiding();
                        }

                        var2.setTarget(null);
                        var2.stop();
                        var2.getNavigation().stop();
                        var2.clearFire();
                        var2.setDeltaMovement(Vec3.ZERO);
                        var2.fallDistance = 0.0F;
                        BoryaEntity var7 = var2;
                        if (var2.level() != var0) {
                           TeleportTransition var8 = new TeleportTransition(var0, var6, Vec3.ZERO, var2.getYRot(), 0.0F, TeleportTransition.DO_NOTHING);
                           if (!(changeDimensionPreservingDest(var2, var8) instanceof BoryaEntity var10)) {
                              return;
                           }

                           var7 = var10;
                        } else {
                           var7.teleportTo(var6.x, var6.y, var6.z);
                        }

                        BoryaFollowHelper.onClearedStayMode(var7);
                        if (var7.погиб()) {
                           BoryaCaveEscapeHelper.boostDownedReviveShortly(var7);
                        }

                        if (!var7.погиб() && !var7.вОбмороке()) {
                           var7.getNavigation().moveTo(var1.getX(), var1.getY(), var1.getZ(), 1.15);
                        }

                        if (var5) {
                           var0.playSound(null, var7.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.NEUTRAL, 0.45F, 1.15F);
                           var0.sendParticles(
                              ParticleTypes.PORTAL, var7.getX(), var7.getY() + 1.0, var7.getZ(), 20, 0.4, 0.65, 0.4, 0.12
                           );
                        }

                        if (!var7.погиб() && !var7.вОбмороке()) {
                           AddonSpeech.speakExact(
                              var7,
                              var5
                                 ? "Фух, еле успел выбежать через портал обратно! Рад, что ты цел!"
                                 : "Фух, еле выбрался к тебе обратно! Рад, что ты цел, больше не пугай меня так!",
                              "радость",
                              9,
                              null,
                              var1.getEyePosition()
                           );
                        }
                     } catch (Throwable var11) {
                     }
                  }
               }
            }
         }
      }
   }

   private static BoryaPortalAndSleepHelper.StrandedBoryaSnapshot getSnapshotForPlayer(ServerPlayer var0) {
      if (var0 == null) {
         return null;
      }

      BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var1 = LAST_KNOWN_BORYA_LOC.get(var0.getUUID());
      if (var1 == null) {
         var1 = LAST_KNOWN_BORYA_LOC.get(SINGLEPLAYER_FALLBACK_KEY);
      }

      return var1;
   }

   private static BoryaEntity findLoadedOwnedOrUnownedInDim(ServerLevel var0, ServerPlayer var1, Vec3 var2, boolean var3) {
      BoryaEntity var4 = null;
      double var5 = Double.MAX_VALUE;
      BoryaEntity var7 = null;
      double var8 = Double.MAX_VALUE;
      MinecraftServer var10 = var0.getServer();
      BoryaMultiplayerData var11 = var10 != null ? BoryaMultiplayerData.get(var10) : null;
      BoryaMultiplayerData.Profile var12 = var11 != null ? var11.getByOwner(var1.getUUID()) : null;
      UUID var13 = var12 != null ? var12.boryaUuid : null;

      for (BoryaEntity var15 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var15 != null && var15.isAlive() && !var15.isRemoved() && (var3 || !var15.погиб())) {
            double var16 = var2 != null ? var15.position().distanceToSqr(var2) : var15.distanceToSqr(var1);
            UUID var18 = BoryaMultiplayerHelper.getOwnerUuid(var15);
            if (var1.getUUID().equals(var18) || var13 != null && var13.equals(var15.getUUID())) {
               if (var16 < var5) {
                  var5 = var16;
                  var4 = var15;
               }
            } else if (var18 == null && var13 == null && var16 < var8) {
               var8 = var16;
               var7 = var15;
            }
         }
      }

      return var4 != null ? var4 : var7;
   }

   public static boolean isExplicitTeleportChat(String var0) {
      return var0 != null && !var0.isBlank()
         ? var0.equals("тп ко мне")
            || var0.equals("тп сюда")
            || var0.equals("боря тп")
            || var0.equals("тп боря")
            || var0.equals("тп борю")
            || var0.contains("боря тп ко мне")
            || var0.contains("тп ко мне боря")
            || var0.contains("телепортируй борю")
            || var0.contains("телепортируйся ко мне")
            || var0.contains("телепорт ко мне")
            || var0.contains("телепорт боря")
            || var0.contains("тепни борю")
            || var0.contains("тепнись ко мне")
            || var0.contains("верни борю")
         : false;
   }

   public static boolean isFarRecallChatCommand(String var0) {
      if (var0 == null || var0.isBlank()) {
         return false;
      } else {
         return isExplicitTeleportChat(var0)
            ? true
            : var0.equals("боря ко мне")
               || var0.equals("боря сюда")
               || var0.equals("боря иди сюда")
               || var0.equals("боря иди ко мне")
               || var0.equals("боря вернись")
               || var0.equals("ко мне боря")
               || var0.equals("боря в врата")
               || var0.equals("боря через врата")
               || var0.equals("зайди в врата");
      }
   }

   public static boolean shouldInterceptFarRecall(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && isFarRecallChatCommand(var2)) {
         double var3 = isExplicitTeleportChat(var2) ? 10.0 : 32.0;
         return BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var3) == null;
      } else {
         return false;
      }
   }

   public static boolean tryHandleFarRecallChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var1.isAlive() && var0.getServer() != null) {
         MinecraftServer var3 = var0.getServer();
         double var4 = isExplicitTeleportChat(var2) ? 10.0 : 32.0;
         if (BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var4) != null) {
            return false;
         }

         BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var3);
         BoryaMultiplayerData.Profile var7 = var6 != null ? var6.getByOwner(var1.getUUID()) : null;
         UUID var8 = var7 != null ? var7.boryaUuid : null;
         BoryaEntity var9 = findExplicitOwnedAcrossServer(var3, var1.getUUID(), var8);
         if (var9 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var10 = getSnapshotForPlayer(var1);
            if (var10 != null) {
               ServerLevel var11 = var3.getLevel(var10.dim);
               if (var11 != null) {
                  if (!(var11.getEntity(var10.boryaUuid) instanceof BoryaEntity var13)
                     || !var13.isAlive()
                     || var13.isRemoved()
                     || !BoryaMultiplayerHelper.isOwnedByOrUnowned(var13, var1)) {
                     enqueueChunkRecall(var3, var1, var10, "chat");
                     return true;
                  }

                  var9 = var13;
               }
            }
         }

         if (var9 == null && var8 == null) {
            var9 = findLoadedOwnedOrUnownedInDim(var0, var1, null, true);
         }

         if (var9 == null) {
            var1.sendSystemMessage(
               Component.literal(
                  "§6✦ §eБоря §8» §7Боря не найден в загруженных чанках (возможно, пропал после краша мира). Напиши §e/boryareturn §7— он вернётся с сохранением всех навыков и Дневника!"
               )
            );
            return true;
         } else {
            return executeChatRecallTeleport(var0, var1, var9);
         }
      } else {
         return false;
      }
   }

   public static int recoverOrRespawnBorya(ServerPlayer var0) {
      if (var0 != null && var0.isAlive() && var0.level() instanceof ServerLevel var1 && var1.getServer() != null) {
         MinecraftServer var22 = var1.getServer();
         BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var22);
         if (var3 != null && var3.isPlayerDisabled(var0.getUUID())) {
            var0.sendSystemMessage(Component.literal("§6✦ §eБоря §8» §7Твой личный Боря сейчас отключён. Включи обратно командой §e/boryamp on§7."));
            return 0;
         }

         BoryaMultiplayerData.Profile var4 = var3 != null ? var3.getByOwner(var0.getUUID()) : null;
         UUID var5 = var4 != null ? var4.boryaUuid : null;
         BoryaEntity var6 = findExplicitOwnedAcrossServer(var22, var0.getUUID(), var5);
         if (var6 == null && var3 != null && var3.isSharedSingleMode()) {
            for (BoryaEntity var8 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var8 != null && var8.isAlive() && !var8.isRemoved()) {
                  var6 = var8;
                  break;
               }
            }
         }

         if (var6 == null) {
            for (ServerLevel var26 : var22.getAllLevels()) {
               for (Entity var10 : var26.getAllEntities()) {
                  if (var10 instanceof BoryaEntity var11 && var11.isAlive() && !var11.isRemoved()) {
                     if (var5 != null && var5.equals(var11.getUUID())) {
                        var6 = var11;
                        break;
                     }

                     if (var6 == null && BoryaMultiplayerHelper.isOwnedByOrUnowned(var11, var0)) {
                        var6 = var11;
                     }
                  }
               }

               if (var6 != null && var5 != null && var5.equals(var6.getUUID())) {
                  break;
               }
            }
         }

         if (var6 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var24 = LAST_KNOWN_BORYA_LOC.get(var0.getUUID());
            if (var24 == null) {
               var24 = LAST_KNOWN_BORYA_LOC.get(SINGLEPLAYER_FALLBACK_KEY);
            }

            if (var24 != null) {
               ServerLevel var27 = var22.getLevel(var24.dim);
               if (var27 != null) {
                  var27.getChunk(var24.chunkX, var24.chunkZ);
                  if (var27.getEntity(var24.boryaUuid) instanceof BoryaEntity var31
                     && var31.isAlive()
                     && !var31.isRemoved()
                     && BoryaMultiplayerHelper.isOwnedByOrUnowned(var31, var0)) {
                     var6 = var31;
                  }
               }
            }
         }

         if (var6 == null) {
            BoryaEntity var25 = (BoryaEntity)ModEntities.BORYA.create(var1, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            if (var25 == null) {
               var0.sendSystemMessage(Component.literal("§cНе удалось вернуть Борю — попробуй ещё раз в другом месте."));
               return 0;
            }

            Vec3 var28 = findSafeSpotNearPlayer(var1, var0);
            double var30 = var28 != null ? var28.x : var0.getX() + 1.5;
            double var32 = var28 != null ? var28.y : var0.getY();
            double var13 = var28 != null ? var28.z : var0.getZ() + 1.5;
            BlockPos var15 = BlockPos.containing(var30, var32, var13);
            float var16 = (float)(Math.toDegrees(Math.atan2(var0.getZ() - var13, var0.getX() - var30)) - 90.0);
            var25.snapTo(var30, var32, var13, var16, 0.0F);
            var25.setYHeadRot(var16);

            try {
               var25.finalizeSpawn(var1, var1.getCurrentDifficultyAt(var15), EntitySpawnReason.COMMAND, null);
            } catch (Throwable var20) {
            }

            try {
               if (var25.bag() != null) {
                  var25.bag().setItem(0, new ItemStack(Items.APPLE, 2));
                  var25.bag().setChanged();
               }
            } catch (Throwable var19) {
            }

            if (!var1.addFreshEntity(var25)) {
               var0.sendSystemMessage(Component.literal("§cНе удалось призвать Борю в этом чанке — отойди на пару блоков и повтори /boryareturn."));
               return 0;
            }

            CoreBugFixHooks.registerLiveBorya(var25);
            if (var3 != null) {
               var3.bindBorya(var0.getUUID(), var0.getScoreboardName(), var25.getUUID());
               BoryaMultiplayerData.Profile var17 = var3.getByOwner(var0.getUUID());
               if (var17 != null) {
                  if (var17.customNick != null && !var17.customNick.isBlank()) {
                     var25.setCustomName(Component.literal(var17.customNick));
                  }

                  if (var17.furColor > 0) {
                     BoryaPetNetwork.broadcastFurColor(var1, var25.getId(), var17.furColor);
                  }
               }
            }

            var1.sendParticles(ParticleTypes.HEART, var30, var32 + 1.8, var13, 10, 0.45, 0.35, 0.45, 0.03);
            var1.playSound(null, var15, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.9F, 1.15F);
            var0.sendSystemMessage(
               Component.literal("§6✦ §eБоря §8» §aБоря вернулся в твой мир! §7Все открытые навыки, Дневник и одежда полностью сохранились.")
            );

            try {
               CoreBugFixHooks.runWithAiSpeechAllowed(
                  () -> AddonSpeech.speakExact(var25, "Фух, еле выбрался обратно! Я снова здесь, не теряй меня!", "радость", 9, null, var0.getEyePosition())
               );
            } catch (Throwable var18) {
            }

            return 1;
         } else {
            try {
               if (var6.вОбмороке() || var6.погиб()) {
                  var6.очнуться();
               }
            } catch (Throwable var21) {
            }

            if (var6.isSleeping()) {
               var6.stopSleeping();
            }

            executeChatRecallTeleport(var1, var0, var6);
            var0.sendSystemMessage(Component.literal("§6✦ §eБоря §8» §aБоря нашёлся и телепортирован прямо к тебе!"));
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static BoryaEntity findExplicitOwnedAcrossServer(MinecraftServer var0, UUID var1, UUID var2) {
      for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
         if (var4 != null && var4.isAlive() && !var4.isRemoved()) {
            UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var4);
            if (var1.equals(var5) || var2 != null && var2.equals(var4.getUUID())) {
               return var4;
            }
         }
      }

      return null;
   }

   private static boolean executeChatRecallTeleport(ServerLevel var0, ServerPlayer var1, BoryaEntity var2) {
      Vec3 var3 = findSafeSpotNearPlayer(var0, var1);

      try {
         CoreBugFixHooks.cancelAllPhase8Tasks(var2);
         ElytraFlightHelper.forceLandIfFlying(var2);
         if (var2.isPassenger()) {
            var2.stopRiding();
         }

         var2.setTarget(null);
         var2.stop();
         var2.getNavigation().stop();
         var2.clearFire();
         var2.setDeltaMovement(Vec3.ZERO);
         var2.fallDistance = 0.0F;
         BoryaEntity var4 = var2;
         if (var2.level() != var0) {
            TeleportTransition var5 = new TeleportTransition(var0, var3, Vec3.ZERO, var2.getYRot(), 0.0F, TeleportTransition.DO_NOTHING);
            if (!(changeDimensionPreservingDest(var2, var5) instanceof BoryaEntity var7)) {
               return false;
            }

            var4 = var7;
         } else {
            var4.teleportTo(var3.x, var3.y, var3.z);
         }

         var4.fallDistance = 0.0F;
         var4.clearFire();
         var4.setDeltaMovement(Vec3.ZERO);
         AddonBoryaState.stopOrder(var4);
         BoryaFollowHelper.onClearedStayMode(var4);
         var4.flip("ходить за мной", true);
         BoryaFollowHelper.onFollowStarted(var4);
         var0.playSound(null, var4.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.7F, 1.15F);
         var0.sendParticles(ParticleTypes.PORTAL, var4.getX(), var4.getY() + 1.0, var4.getZ(), 26, 0.45, 0.7, 0.45, 0.15);
         if (!var4.погиб() && !var4.вОбмороке()) {
            BoryaReactionAnimHelper.playEmote(var4, var0, 4, 50);
            AddonSpeech.speakExact(var4, "Телепортировался прямо к тебе! Я снова рядом, не теряй меня!", "радость", 9, null, var1.getEyePosition());
         }

         return true;
      } catch (Throwable var8) {
         return false;
      }
   }

   private static void snapshotOwnedBoryaInDim(ServerLevel var0, ServerPlayer var1, ResourceKey<Level> var2) {
      BoryaEntity var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BoryaEntity var7 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var7 != null && var7.isAlive() && !var7.isRemoved() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var7, var1)) {
            double var8 = var7.distanceToSqr(var1);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }
      }

      if (var3 != null) {
         STRANDED_ON_DEATH.put(
            var1.getUUID(),
            new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(var3.getUUID(), var2, var3.chunkPosition().x, var3.chunkPosition().z)
         );
      }
   }

   private static void pullBoryasFromDimToPlayer(
      MinecraftServer var0, ServerPlayer var1, ServerLevel var2, ResourceKey<Level> var3, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var4, boolean var5
   ) {
      ServerLevel var6 = var0.getLevel(var3);
      if (var6 != null) {
         ArrayList var7 = new ArrayList();

         for (BoryaEntity var9 : CoreBugFixHooks.getLiveBoryasInLevel(var6)) {
            if (var9 != null && var9.isAlive() && !var9.isRemoved() && (!var9.погиб() || var5) && BoryaMultiplayerHelper.isOwnedByOrUnowned(var9, var1)) {
               var7.add(var9);
            }
         }

         if (var7.isEmpty()) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var17 = var4 != null && var3.equals(var4.dim) ? var4 : getSnapshotForPlayer(var1);
            if (var17 != null && var3.equals(var17.dim)) {
               enqueueChunkRecall(var0, var1, var17, "respawn");
            }
         } else {
            Vec3 var16 = var5 ? findOutOfViewRespawnSpot(var2, var1, var3, true) : findSafeSpotNearPlayer(var2, var1);

            for (BoryaEntity var10 : var7) {
               if (!CoreBugFixHooks.isAutoTeleportDisabled(var10, var1) && !BoryaFollowHelper.isStayMode(var10) && !BoryaSmartBrain.isExplicitStayMode(var10)) {
                  try {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var10);
                     ElytraFlightHelper.forceLandIfFlying(var10);
                     if (var10.isPassenger()) {
                        var10.stopRiding();
                     }

                     var10.setTarget(null);
                     var10.stop();
                     var10.clearFire();
                     var10.setDeltaMovement(Vec3.ZERO);
                     var10.fallDistance = 0.0F;
                     TeleportTransition var11 = new TeleportTransition(var2, var16, Vec3.ZERO, var10.getYRot(), 0.0F, TeleportTransition.DO_NOTHING);
                     if (changeDimensionPreservingDest(var10, var11) instanceof BoryaEntity var13) {
                        var13.fallDistance = 0.0F;
                        var13.clearFire();
                        var13.setDeltaMovement(Vec3.ZERO);
                        if (Level.NETHER.equals(var3)) {
                           var13.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false));
                        }

                        BoryaFollowHelper.onClearedStayMode(var13);
                        if (!var13.погиб() && !var13.вОбмороке()) {
                           var13.getNavigation().moveTo(var1.getX(), var1.getY(), var1.getZ(), 1.15);
                        }

                        var2.playSound(null, var13.blockPosition(), SoundEvents.PORTAL_TRAVEL, SoundSource.NEUTRAL, 0.55F, 1.15F);
                        var2.sendParticles(
                           ParticleTypes.PORTAL, var13.getX(), var13.getY() + 1.0, var13.getZ(), 24, 0.45, 0.7, 0.45, 0.15
                        );
                        if (!var13.погиб() && !var13.вОбмороке()) {
                           BoryaReactionAnimHelper.playEmote(var13, var2, 4, 60);
                           String var14;
                           if (var5 && Level.NETHER.equals(var3)) {
                              var14 = "Фух, еле успел выбежать за тобой из Ада через портал! Больше не пропадай так, я волновался!";
                           } else if (var5) {
                              var14 = "Еле успел проскочить за тобой из Энда обратно домой! Рад, что ты цел!";
                           } else {
                              var14 = "Успел прыгнуть в портал Энда прямо за тобой! Фух, наконец-то мы снова дома!";
                           }

                           AddonSpeech.speakExact(var13, var14, "радость", 9, null, var1.getEyePosition());
                        }
                     }
                  } catch (Throwable var15) {
                  }
               }
            }
         }
      }
   }

   private static Entity changeDimensionPreservingDest(BoryaEntity var0, TeleportTransition var1) {
      ThreadLocal var2 = null;

      try {
         if (!customTeleportChecked) {
            customTeleportChecked = true;
            customTeleportField = PortalAndDimensionHelper.class.getDeclaredField("CUSTOM_TELEPORT_ACTIVE");
            customTeleportField.setAccessible(true);
         }

         if (customTeleportField != null) {
            var2 = (ThreadLocal)customTeleportField.get(null);
         }
      } catch (Throwable var11) {
      }

      if (var2 != null) {
         var2.set(Boolean.TRUE);

         try {
            Entity var12 = var0.teleport(var1);
            if (var12 instanceof BoryaEntity var13 && var13.level() instanceof ServerLevel var14) {
               BoryaSmartMineHelper.ensureSafePostPortalArrival(var13, var14);
            }

            return var12;
         } finally {
            var2.remove();
         }
      } else {
         Entity var3 = var0.teleport(var1);
         if (var3 instanceof BoryaEntity var4 && var4.level() instanceof ServerLevel var5) {
            BoryaSmartMineHelper.ensureSafePostPortalArrival(var4, var5);
         }

         return var3;
      }
   }

   private static Vec3 findOutOfViewRespawnSpot(ServerLevel var0, ServerPlayer var1, ResourceKey<Level> var2, boolean var3) {
      BlockPos var4 = var1.blockPosition();
      if (var3) {
         BlockPos var5 = CoreBugFixHooks.findNearestPortalFastOptimized(var0, var4, var4, 48, Level.END.equals(var2));
         if (var5 == null && Level.END.equals(var2)) {
            var5 = CoreBugFixHooks.findNearestPortalFastOptimized(var0, var4, var4, 48, false);
         }

         if (var5 != null) {
            for (int var6 = 1; var6 <= 3; var6++) {
               for (int var7 = -var6; var7 <= var6; var7++) {
                  for (int var8 = -var6; var8 <= var6; var8++) {
                     if (Math.abs(var7) == var6 || Math.abs(var8) == var6) {
                        for (int var9 = -2; var9 <= 2; var9++) {
                           BlockPos var10 = var5.offset(var7, var9, var8);
                           if (!(var10.distSqr(var4) < 9.0) && isSafeNonBedStandPos(var0, var10)) {
                              return new Vec3(var10.getX() + 0.5, var10.getY(), var10.getZ() + 0.5);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      Vec3 var41 = var1.getEyePosition();
      Vec3 var42 = var1.getLookAngle();
      double var43 = Math.hypot(var42.x, var42.z);
      double var44 = var43 > 1.0E-4 ? var42.x / var43 : 0.0;
      double var11 = var43 > 1.0E-4 ? var42.z / var43 : 1.0;
      Object var13 = null;
      double var14 = Double.MAX_VALUE;
      Vec3 var16 = null;
      double var17 = Double.MAX_VALUE;
      int[] var19 = new int[]{8, 10, 12, 14, 16, 6, 18, 20};
      int var20 = 0;

      for (int var24 : var19) {
         for (int var25 = -var24; var25 <= var24; var25++) {
            for (int var26 = -var24; var26 <= var24; var26++) {
               if ((Math.abs(var25) == var24 || Math.abs(var26) == var24) && (var24 < 12 || (var25 + var26 & 1) == 0)) {
                  double var27 = Math.hypot(var25, var26);
                  if (!(var27 < 5.5)) {
                     double var29 = var25 / var27;
                     double var31 = var26 / var27;
                     double var33 = var29 * var44 + var31 * var11;
                     boolean var35 = var33 < -0.15;
                     if (var35 || var16 == null) {
                        for (int var36 = -3; var36 <= 3; var36++) {
                           BlockPos var37 = var4.offset(var25, var36, var26);
                           if (isSafeNonBedStandPos(var0, var37)) {
                              boolean var38 = false;
                              if (var20 < 24) {
                                 var20++;
                                 Vec3 var39 = new Vec3(var37.getX() + 0.5, var37.getY() + 1.4, var37.getZ() + 0.5);
                                 BlockHitResult var40 = var0.clip(new ClipContext(var41, var39, Block.COLLIDER, Fluid.NONE, var1));
                                 var38 = var40.getType() == Type.BLOCK
                                    && !var40.getBlockPos().equals(var37)
                                    && !var40.getBlockPos().equals(var37.above());
                              }

                              if (var35 || var38) {
                                 double var45 = Math.abs(var27 - 11.0) + Math.abs(var36) * 2.5 + var33 * 4.0;
                                 if (var35 && var38) {
                                    return new Vec3(var37.getX() + 0.5, var37.getY(), var37.getZ() + 0.5);
                                 }

                                 if (var45 < var17) {
                                    var17 = var45;
                                    var16 = new Vec3(var37.getX() + 0.5, var37.getY(), var37.getZ() + 0.5);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         if (var16 != null && var24 >= 14) {
            return var16;
         }
      }

      if (var13 != null) {
         return (Vec3)var13;
      } else {
         return var16 != null ? var16 : findSafeSpotNearPlayer(var0, var1);
      }
   }

   private static boolean isSafeNonBedStandPos(ServerLevel var0, BlockPos var1) {
      if (!isSafeStandPos(var0, var1)) {
         return false;
      }

      BlockState var2 = var0.getBlockState(var1);
      BlockState var3 = var0.getBlockState(var1.below());
      return !(var2.getBlock() instanceof BedBlock) && !(var3.getBlock() instanceof BedBlock);
   }

   private static Vec3 findSafeSpotNearPlayer(ServerLevel var0, ServerPlayer var1) {
      BlockPos var2 = var1.blockPosition();

      for (int var3 = 1; var3 <= 4; var3++) {
         for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
               if (Math.abs(var4) == var3 || Math.abs(var5) == var3) {
                  for (int var6 = -2; var6 <= 2; var6++) {
                     BlockPos var7 = var2.offset(var4, var6, var5);
                     if (isSafeStandPos(var0, var7)) {
                        return new Vec3(var7.getX() + 0.5, var7.getY(), var7.getZ() + 0.5);
                     }
                  }
               }
            }
         }
      }

      return var1.position().add(0.0, 0.25, 0.0);
   }

   private static boolean isSafeStandPos(ServerLevel var0, BlockPos var1) {
      return BoryaSmartMineHelper.isStrictlySafeArrival(var0, var1);
   }

   private static void initPortalReflection() {
      if (!portalReflectInit) {
         portalReflectInit = true;

         try {
            statesMapField = PortalAndDimensionHelper.class.getDeclaredField("STATES");
            statesMapField.setAccessible(true);
            Class var0 = Class.forName("com.boryaaddon.ai.PortalAndDimensionHelper$DimState");
            pendingPortalPosField = var0.getDeclaredField("pendingPortalPos");
            pendingPortalPosField.setAccessible(true);
            pendingEndPortalField = var0.getDeclaredField("pendingEndPortal");
            pendingEndPortalField.setAccessible(true);
            pendingUntilField = var0.getDeclaredField("pendingPortalUntilTick");
            pendingUntilField.setAccessible(true);
            teleportThroughMethod = PortalAndDimensionHelper.class
               .getDeclaredMethod("teleportBoryaThroughPortal", BoryaEntity.class, ServerLevel.class, boolean.class, var0, long.class);
            teleportThroughMethod.setAccessible(true);
         } catch (Throwable var1) {
         }
      }
   }

   private static void tickNetherPortalAssist(BoryaEntity var0, ServerLevel var1) {
      if (!PortalAndDimensionHelper.isEnteringPortal(var0)) {
         PORTAL_ASSIST.remove(var0.getUUID());
      } else {
         initPortalReflection();
         if (statesMapField != null && pendingPortalPosField != null && teleportThroughMethod != null) {
            try {
               if (!(statesMapField.get(null) instanceof Map var3)) {
                  return;
               }

               Object var4 = var3.get(var0.getUUID());
               if (var4 == null) {
                  return;
               }

               if (!(pendingPortalPosField.get(var4) instanceof BlockPos var6)) {
                  return;
               }

               boolean var7 = pendingEndPortalField.getBoolean(var4);
               long var8 = var1.getGameTime();
               if (var0.getTarget() != null) {
                  var0.setTarget(null);
               }

               if (isSleepActive(var0)) {
                  cancelSleep(var0);
               }

               BoryaPortalAndSleepHelper.PortalAssistState var10 = PORTAL_ASSIST.computeIfAbsent(
                  var0.getUUID(), var0x -> new BoryaPortalAndSleepHelper.PortalAssistState()
               );
               if (var10.portalPos == null || !var10.portalPos.equals(var6)) {
                  var10.portalPos = var6.immutable();
                  var10.ticksTrying = 0;
                  var10.bestDistSq = Double.MAX_VALUE;
                  var10.noProgressTicks = 0;
               }

               var10.ticksTrying++;
               Vec3 var11 = Vec3.atBottomCenterOf(var6);
               double var12 = var0.position().distanceToSqr(var11);
               if (var12 + 0.15 < var10.bestDistSq) {
                  var10.bestDistSq = var12;
                  var10.noProgressTicks = 0;
               } else {
                  var10.noProgressTicks++;
               }

               if (var12 <= 100.0 && var10.ticksTrying % 4 == 0) {
                  var0.stop();
                  var0.getNavigation().moveTo(var11.x, var11.y, var11.z, 1.25);
               }

               if (var12 <= 25.0 && var10.noProgressTicks >= 12) {
                  Vec3 var14 = var11.subtract(var0.position());
                  double var15 = Math.hypot(var14.x, var14.z);
                  if (var15 > 0.15) {
                     double var17 = 0.24;
                     double var19 = var11.y > var0.getY() + 0.35 && var0.onGround() ? 0.42 : var0.getDeltaMovement().y;
                     var0.setDeltaMovement(var14.x / var15 * var17, var19, var14.z / var15 * var17);
                     var0.hurtMarked = true;
                  }
               }

               boolean var22 = var12 <= 6.76
                  || var12 <= 49.0 && var10.noProgressTicks >= 44
                  || var12 <= 144.0 && var10.ticksTrying >= 120 && var10.noProgressTicks >= 55;
               if (var22) {
                  PORTAL_ASSIST.remove(var0.getUUID());
                  var0.stop();
                  var0.getNavigation().stop();
                  teleportThroughMethod.invoke(null, var0, var1, var7, var4, var8);
               }
            } catch (Throwable var21) {
            }
         }
      }
   }

   public static boolean canBedsWork(ServerLevel var0) {
      return var0 != null && var0.dimensionType().comp_648();
   }

   public static boolean isNightOrThunder(ServerLevel var0) {
      if (var0 == null) {
         return false;
      }

      long var1 = var0.getDayTime() % 24000L;
      return var1 >= 12000L || var0.isThundering();
   }

   public static void requestSleep(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null && !var0.погиб() && !var0.вОбмороке()) {
         if (!canBedsWork(var1)) {
            if (var0.isSleeping()) {
               cancelSleep(var0);
            }

            AddonSpeech.speakExact(
               var0, "Тут спать нельзя, кровать сразу взорвется! Давай вернемся в обычный мир!", "страх", 16, null, var2 != null ? var2.getEyePosition() : null
            );
         } else {
            long var3 = var1.getDayTime() % 24000L;
            if (!isNightOrThunder(var1) && var3 < 11800L) {
               AddonSpeech.speakExact(
                  var0, "Сейчас же день на дворе! Спать можно вечером, ночью или в грозу!", "вопрос", 8, null, var2 != null ? var2.getEyePosition() : null
               );
            } else if (var0.isSleeping()) {
               AddonSpeech.speakExact(var0, "Я уже сладко сплю в кроватке!", "радость", 7, null, var2 != null ? var2.getEyePosition() : null);
            } else {
               BlockPos var5 = findPreferredFreeBedHead(var0, var1, var0.blockPosition(), var2 != null ? var2.blockPosition() : var0.blockPosition(), 48, var2);
               if (var5 == null) {
                  AddonSpeech.speakExact(
                     var0,
                     "Рядом не вижу свободной кровати! Поставь кровать поблизости, и я сразу лягу!",
                     "вопрос",
                     12,
                     null,
                     var2 != null ? var2.getEyePosition() : null
                  );
               } else {
                  startSleepSession(var0, var1, var5, var2, true);
               }
            }
         }
      }
   }

   private static void startSleepSession(BoryaEntity var0, ServerLevel var1, BlockPos var2, ServerPlayer var3, boolean var4) {
      if (canBedsWork(var1)) {
         NO_BED_WAITING.remove(var0.getUUID());
         NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.getUUID());
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         ElytraFlightHelper.forceLandIfFlying(var0);
         AddonBoryaState.stopOrder(var0);
         var0.flip("ходить за мной", false);
         if (var4 && var3 != null && !var3.isSleeping()) {
            BoryaFollowHelper.onClearedStayMode(var0);
         }

         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         if (var0.tasks() != null && var0.tasks().current() != null) {
            try {
               var0.tasks().прервать(var0, "пора спать");
            } catch (Throwable var7) {
            }
         }

         var0.setTarget(null);
         var0.stop();
         var0.getNavigation().stop();
         BoryaPortalAndSleepHelper.SleepSession var5 = new BoryaPortalAndSleepHelper.SleepSession();
         var5.bedHeadPos = var2.immutable();
         var5.dimension = var1.dimension();
         var5.requesterId = var3 != null ? var3.getUUID() : null;
         var5.approachTicks = 0;
         var5.sleepingNow = false;
         var5.startedTick = var1.getGameTime();
         var5.wakeGraceTicks = 0;
         SLEEP_SESSIONS.put(var0.getUUID(), var5);
         AddonBoryaState.setStatus(var0, "Идёт к кровати", Items.RED_BED);
         if (var4) {
            Vec3 var6 = CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var2)
               ? Vec3.atCenterOf(var2)
               : (var3 != null ? var3.getEyePosition() : null);
            AddonSpeech.speakExact(var0, "Ура, спать! Бегу к кроватке, спокойной ночи!", "радость", 2, null, var6);
         }
      }
   }

   private static boolean hasAnySleepingPlayer(ServerLevel var0) {
      for (ServerPlayer var2 : var0.players()) {
         if (var2 != null && var2.isAlive() && var2.isSleeping()) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasMultipleLiveBoryasNear(ServerLevel var0, BoryaEntity var1, double var2) {
      for (BoryaEntity var5 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var5 != var1 && var5.isAlive() && !var5.isRemoved() && !var5.погиб() && var5.distanceToSqr(var1) <= var2) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasImmediateSleepThreat(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         LivingEntity var1 = var0.getTarget();
         if (var1 != null && var1.isAlive() && !var1.isRemoved()) {
            return !(var0.distanceToSqr(var1) > 100.0) && !(Math.abs(var1.getY() - var0.getY()) > 3.5) ? var0.hasLineOfSight(var1) : false;
         } else {
            return false;
         }
      }
   }

   private static void tickSleep(BoryaEntity var0, ServerLevel var1) {
      long var2 = var1.getGameTime();
      BoryaPortalAndSleepHelper.SleepSession var4 = SLEEP_SESSIONS.get(var0.getUUID());
      if (var4 == null) {
         if (!canBedsWork(var1)) {
            NO_BED_WAITING.remove(var0.getUUID());
            if (var0.isSleeping()) {
               cancelSleep(var0);
            }
         } else {
            boolean var16 = hasAnySleepingPlayer(var1);
            if (!isNightOrThunder(var1) && !var16) {
               NO_BED_WAITING.remove(var0.getUUID());
               if (var0.isSleeping()) {
                  cancelSleep(var0);
               }
            } else if (var0.isSleeping()) {
               if (var0.switched("ходить за мной") || BoryaFollowHelper.isExplicitFollow(var0) || AddonBoryaState.hasAnyOrder(var0)) {
                  cancelSleep(var0);
               }

               NO_BED_WAITING.remove(var0.getUUID());
            } else {
               boolean var19 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
               if (!var19
                  && !var0.isPassenger()
                  && !hasImmediateSleepThreat(var0)
                  && !BoryaPetHelper.isAnyPetSessionActive(var0)
                  && !PortalAndDimensionHelper.isEnteringPortal(var0)) {
                  ServerPlayer var21 = var16 ? findNearbySleepingPlayer(var1, var0, 64.0) : null;
                  if (var21 != null) {
                     MANUAL_WAKE_COOLDOWN.remove(var0.getUUID());
                  } else {
                     Long var23 = MANUAL_WAKE_COOLDOWN.get(var0.getUUID());
                     if (var23 != null) {
                        if (var2 < var23) {
                           return;
                        }

                        MANUAL_WAKE_COOLDOWN.remove(var0.getUUID());
                     }
                  }

                  if (var21 != null) {
                     if (BoryaCampHelper.isActive(var0)) {
                        BoryaCampHelper.cancel(var0);
                     }

                     if (var0.getTarget() != null && !hasImmediateSleepThreat(var0)) {
                        var0.setTarget(null);
                     }

                     Long var25 = NO_BED_WAITING.get(var0.getUUID());
                     if (var25 != null && var2 < var25) {
                        var0.stop();
                        var0.getNavigation().stop();
                     } else {
                        BlockPos var27 = findPreferredFreeBedHead(var0, var1, var0.blockPosition(), var21.blockPosition(), 48, var21);
                        if (var27 != null) {
                           NO_BED_WAITING.remove(var0.getUUID());
                           startSleepSession(var0, var1, var27, var21, true);
                        } else {
                           NO_BED_WAITING.put(var0.getUUID(), var2 + 40L);
                           var0.stop();
                           var0.getNavigation().stop();
                           long var10 = var1.getDayTime() / 24000L;
                           Long var28 = NO_BED_LAST_SPOKEN_DAY.get(var0.getUUID());
                           if (var28 == null || var28 != var10) {
                              NO_BED_LAST_SPOKEN_DAY.put(var0.getUUID(), var10);
                              AddonSpeech.speakExact(
                                 var0,
                                 "Ой, мне свободной кровати не хватило! Поставь ещё одну кровать рядом, и я сразу лягу!",
                                 "грусть",
                                 12,
                                 null,
                                 var21.getEyePosition()
                              );
                           }
                        }
                     }
                  } else {
                     boolean var24 = var0.tasks() != null && var0.tasks().current() instanceof Sleep;
                     long var26 = var1.getDayTime() % 24000L;
                     boolean var11 = (var26 >= 12541L || var1.isThundering())
                        && !AddonBoryaState.hasAnyOrder(var0)
                        && !var0.switched("ходить за мной")
                        && !BoryaFollowHelper.isStayMode(var0)
                        && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
                        && (
                           var0.tasks() == null
                              || var0.tasks().current() == null
                              || !"Поесть".equals(var0.tasks().current().getClass().getSimpleName())
                                 && !"Fight".equals(var0.tasks().current().getClass().getSimpleName())
                        );
                     if (!var24 && !var11) {
                        NO_BED_WAITING.remove(var0.getUUID());
                        NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.getUUID());
                     } else {
                        Long var12 = NATIVE_SLEEP_SCAN_COOLDOWN.get(var0.getUUID());
                        if (var12 != null && var2 < var12) {
                           return;
                        }

                        int var13 = var24 ? 36 : 22;
                        BlockPos var14 = findPreferredFreeBedHead(var0, var1, var0.blockPosition(), var0.blockPosition(), var13, null);
                        if (var14 != null) {
                           NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.getUUID());
                           startSleepSession(var0, var1, var14, null, false);
                        } else {
                           NATIVE_SLEEP_SCAN_COOLDOWN.put(var0.getUUID(), var2 + (var24 ? 40L : 80L));
                        }
                     }
                  }
               } else {
                  NO_BED_WAITING.remove(var0.getUUID());
               }
            }
         }
      } else if (!canBedsWork(var1) || !isNightOrThunder(var1) && !hasAnySleepingPlayer(var1) || !var1.dimension().equals(var4.dimension)) {
         cancelSleep(var0);
      } else if (!var1.isLoaded(var4.bedHeadPos)) {
         cancelSleep(var0);
      } else {
         BlockState var5 = var1.getBlockState(var4.bedHeadPos);
         if (!(var5.getBlock() instanceof BedBlock) || var5.getValue(BedBlock.PART) != BedPart.HEAD) {
            cancelSleep(var0);
         } else if (var4.sleepingNow) {
            AddonBoryaState.setStatus(var0, "Спит", Items.RED_BED);
            if (var0.isSleeping()) {
               var4.wakeGraceTicks = 0;
               anchorSleepingBorya(var0);

               try {
                  if (var0.bubble() != null) {
                     var0.bubble().спит(true);
                  }
               } catch (Throwable var15) {
               }
            } else {
               var4.wakeGraceTicks++;
               if (var4.wakeGraceTicks == 2) {
                  Set var18 = collectBlockedBedHeads(var0, var1);
                  if (isBedHeadAvailable(var1, var4.bedHeadPos, var18)) {
                     lieDownOnBed(var0, var1, var4, var2);
                     return;
                  }
               }

               if (var4.wakeGraceTicks >= 12) {
                  cancelSleep(var0);
               }
            }
         } else {
            var4.approachTicks++;
            if (var4.approachTicks % 8 == 1) {
               Set var6 = collectBlockedBedHeads(var0, var1);
               if (!isBedHeadAvailable(var1, var4.bedHeadPos, var6)) {
                  ServerPlayer var7 = var4.requesterId != null ? var1.getServer().getPlayerList().getPlayer(var4.requesterId) : null;
                  BlockPos var8 = findPreferredFreeBedHead(var0, var1, var0.blockPosition(), var4.bedHeadPos, 28, var7);
                  if (var8 == null) {
                     cancelSleep(var0);
                     if (hasAnySleepingPlayer(var1)) {
                        NO_BED_WAITING.put(var0.getUUID(), var2 + 40L);
                     }

                     return;
                  }

                  var4.bedHeadPos = var8.immutable();
                  var4.approachTicks = 0;
               }
            }

            Vec3 var17 = Vec3.atCenterOf(var4.bedHeadPos);
            boolean var20 = var4.approachTicks >= 40 && CoreBugFixHooks.canReachBedCloseFallback(var0, var1, var4.bedHeadPos);
            if (CoreBugFixHooks.canPhysicallyEnterBed(var0, var1, var4.bedHeadPos) || var20) {
               tryLieDownOrRedirect(var0, var1, var4, var2);
            } else if (var4.approachTicks > 340) {
               BlockPos var22 = var4.bedHeadPos;
               boolean var9 = CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var22);
               if (var22 != null && var0.blockPosition().distSqr(var22) > 25.0) {
                  AddonBoryaState.markBlockUnreachable(var0, var22);
               }

               cancelSleep(var0);
               if (hasAnySleepingPlayer(var1)) {
                  NO_BED_WAITING.put(var0.getUUID(), var2 + 80L);
               } else {
                  NATIVE_SLEEP_SCAN_COOLDOWN.put(var0.getUUID(), var2 + 120L);
               }

               AddonSpeech.speakExact(var0, "Не могу пробраться к кровати, что-то мешает на пути!", "грусть", 12, null, var9 ? var17 : null);
            } else if (var4.approachTicks % 8 == 1) {
               CoreBugFixHooks.navigateToBedCleanly(var0, var1, var4.bedHeadPos, 1.15);
               if (CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var4.bedHeadPos)) {
                  var0.getLookControl().setLookAt(var17.x, var17.y, var17.z, 20.0F, 20.0F);
               }
            }
         }
      }
   }

   private static void tryLieDownOrRedirect(BoryaEntity var0, ServerLevel var1, BoryaPortalAndSleepHelper.SleepSession var2, long var3) {
      Set var5 = collectBlockedBedHeads(var0, var1);
      if (!isBedHeadAvailable(var1, var2.bedHeadPos, var5)) {
         ServerPlayer var6 = var2.requesterId != null ? var1.getServer().getPlayerList().getPlayer(var2.requesterId) : null;
         BlockPos var7 = findPreferredFreeBedHead(var0, var1, var0.blockPosition(), var2.bedHeadPos, 28, var6);
         if (var7 != null) {
            var2.bedHeadPos = var7.immutable();
            var2.approachTicks = 0;
         } else {
            cancelSleep(var0);
            if (hasAnySleepingPlayer(var1)) {
               NO_BED_WAITING.put(var0.getUUID(), var3 + 10L);
            }
         }
      } else {
         lieDownOnBed(var0, var1, var2, var3);
      }
   }

   private static void lieDownOnBed(BoryaEntity var0, ServerLevel var1, BoryaPortalAndSleepHelper.SleepSession var2, long var3) {
      var0.setShiftKeyDown(false);
      var0.stop();
      var0.getNavigation().stop();
      var0.setDeltaMovement(Vec3.ZERO);
      var0.startSleeping(var2.bedHeadPos);
      var2.sleepingNow = true;
      var2.startedTick = var3;
      var2.wakeGraceTicks = 0;
      anchorSleepingBorya(var0);

      try {
         if (var0.bubble() != null) {
            var0.bubble().спит(true);
         }
      } catch (Throwable var6) {
      }

      AddonBoryaState.setStatus(var0, "Спит", Items.RED_BED);
      var1.playSound(null, var2.bedHeadPos, SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.55F, 1.0F);
   }

   private static BlockPos resolveBedHeadPos(ServerLevel var0, BlockPos var1) {
      if (var0 != null && var1 != null && var0.isLoaded(var1)) {
         BlockState var2 = var0.getBlockState(var1);
         if (!(var2.getBlock() instanceof BedBlock)) {
            return null;
         }

         if (var2.getValue(BedBlock.PART) == BedPart.HEAD) {
            return var1.immutable();
         }

         Direction var3 = (Direction)var2.getValue(BedBlock.FACING);
         BlockPos var4 = var1.relative(var3);
         if (var0.isLoaded(var4)) {
            BlockState var5 = var0.getBlockState(var4);
            if (var5.getBlock() instanceof BedBlock && var5.getValue(BedBlock.PART) == BedPart.HEAD) {
               return var4.immutable();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static Set<BlockPos> collectBlockedBedHeads(BoryaEntity var0, ServerLevel var1) {
      HashSet var2 = new HashSet();
      UUID var3 = var0 != null ? var0.getUUID() : null;

      for (ServerPlayer var5 : var1.players()) {
         if (var5 != null && var5.isAlive() && var5.isSleeping()) {
            BlockPos var6 = (BlockPos)var5.getSleepingPos().orElse(null);
            BlockPos var7 = resolveBedHeadPos(var1, var6);
            if (var7 != null) {
               var2.add(var7);
            } else if (var6 != null) {
               var2.add(var6.immutable());
            }
         }
      }

      Iterator var10 = SLEEP_SESSIONS.entrySet().iterator();

      while (var10.hasNext()) {
         Entry var11 = (Entry)var10.next();
         UUID var13 = (UUID)var11.getKey();
         BoryaPortalAndSleepHelper.SleepSession var15 = (BoryaPortalAndSleepHelper.SleepSession)var11.getValue();
         if (var13 == null || var15 == null || var15.bedHeadPos == null) {
            var10.remove();
         } else if (!var13.equals(var3) && var1.dimension().equals(var15.dimension)) {
            Entity var8 = var1.getEntity(var13);
            if (var8 instanceof BoryaEntity var9 && var9.isAlive() && !var9.isRemoved() && !var9.погиб()) {
               var2.add(var15.bedHeadPos);
            } else if (var8 == null) {
               var10.remove();
            }
         }
      }

      for (BoryaEntity var14 : CoreBugFixHooks.getLiveBoryasInLevel(var1)) {
         if (var14 != var0 && var14.isAlive() && !var14.isRemoved() && var14.isSleeping()) {
            BlockPos var16 = (BlockPos)var14.getSleepingPos().orElse(null);
            BlockPos var17 = resolveBedHeadPos(var1, var16);
            if (var17 != null) {
               var2.add(var17);
            }
         }
      }

      return var2;
   }

   private static Set<BlockPos> collectOtherBoryaHomeBeds(BoryaEntity var0, ServerLevel var1) {
      HashSet var2 = new HashSet();

      for (BoryaEntity var4 : CoreBugFixHooks.getLiveBoryasInLevel(var1)) {
         if (var4 != var0 && var4.isAlive() && !var4.isRemoved() && !var4.погиб()) {
            try {
               if (var4.кровать() != null) {
                  BlockPos var5 = var4.кровать().где();
                  BlockPos var6 = resolveBedHeadPos(var1, var5);
                  if (var6 != null) {
                     var2.add(var6);
                  }
               }
            } catch (Throwable var7) {
            }
         }
      }

      return var2;
   }

   private static boolean isBedHeadAvailable(ServerLevel var0, BlockPos var1, Set<BlockPos> var2) {
      if (var1 == null || !var0.isLoaded(var1)) {
         return false;
      }

      if (var2 != null && var2.contains(var1)) {
         return false;
      }

      BlockState var3 = var0.getBlockState(var1);
      return var3.getBlock() instanceof BedBlock && var3.getValue(BedBlock.PART) == BedPart.HEAD
         ? !Boolean.TRUE.equals(var3.getValue(BedBlock.OCCUPIED))
         : false;
   }

   private static BlockPos findPreferredFreeBedHead(BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockPos var3, int var4, ServerPlayer var5) {
      Set var6 = collectBlockedBedHeads(var0, var1);
      if (var5 != null && var5.isSleeping()) {
         BlockPos var7 = (BlockPos)var5.getSleepingPos().orElse(null);
         BlockPos var8 = resolveBedHeadPos(var1, var7);
         if (var8 != null) {
            var6.add(var8);
         }
      }

      if (var0 != null && var0.кровать() != null) {
         try {
            BlockPos var10 = var0.кровать().где();
            BlockPos var12 = resolveBedHeadPos(var1, var10);
            if (var12 != null
               && var12.distSqr(var3) <= 1296.0
               && !AddonBoryaState.isBlockUnreachable(var0, var12)
               && isBedHeadAvailable(var1, var12, var6)) {
               return var12;
            }
         } catch (Throwable var9) {
         }
      }

      Set var11 = collectOtherBoryaHomeBeds(var0, var1);
      return findNearestFreeBedHead(var0, var1, var2, var3, var4, var6, var11);
   }

   private static ServerPlayer findNearbySleepingPlayer(ServerLevel var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      ServerPlayer var6 = null;
      double var7 = var4;
      ServerPlayer var9 = null;
      double var10 = var4;
      UUID var12 = BoryaMultiplayerHelper.getOwnerUuid(var1);
      boolean var13 = true;
      if (var12 != null && var0.getServer() != null) {
         ServerPlayer var14 = var0.getServer().getPlayerList().getPlayer(var12);
         if (var14 != null && var14.isAlive() && var14.level().dimension().equals(Level.OVERWORLD) && !var14.isSleeping()) {
            var13 = false;
         }
      }

      for (ServerPlayer var15 : var0.players()) {
         if (var15 != null && var15.isAlive() && var15.isSleeping()) {
            double var16 = var15.distanceToSqr(var1);
            if (var16 <= var4) {
               if (BoryaMultiplayerHelper.isOwnedByOrUnowned(var1, var15)) {
                  if (var16 < var7) {
                     var7 = var16;
                     var6 = var15;
                  }
               } else if (var13 && var16 < var10) {
                  var10 = var16;
                  var9 = var15;
               }
            }
         }
      }

      return var6 != null ? var6 : var9;
   }

   private static BlockPos findNearestFreeBedHead(
      BoryaEntity var0, ServerLevel var1, BlockPos var2, BlockPos var3, int var4, Set<BlockPos> var5, Set<BlockPos> var6
   ) {
      BlockPos var7 = null;
      double var8 = Double.MAX_VALUE;
      int var10 = var2.getX() - var4;
      int var11 = var2.getX() + var4;
      int var12 = var2.getY() - 8;
      int var13 = var2.getY() + 8;
      int var14 = var2.getZ() - var4;
      int var15 = var2.getZ() + var4;
      int var16 = var10 >> 4;
      int var17 = var11 >> 4;
      int var18 = var14 >> 4;
      int var19 = var15 >> 4;
      ServerChunkCache var20 = var1.getChunkSource();

      for (int var21 = var16; var21 <= var17; var21++) {
         for (int var22 = var18; var22 <= var19; var22++) {
            LevelChunk var23 = var20.getChunkNow(var21, var22);
            if (var23 != null) {
               Map var24 = var23.getBlockEntities();
               if (!var24.isEmpty()) {
                  for (BlockEntity var26 : var24.values()) {
                     if (var26 instanceof BedBlockEntity && !var26.isRemoved()) {
                        BlockPos var27 = var26.getBlockPos();
                        int var28 = var27.getX();
                        int var29 = var27.getY();
                        int var30 = var27.getZ();
                        if (var28 >= var10 && var28 <= var11 && var29 >= var12 && var29 <= var13 && var30 >= var14 && var30 <= var15) {
                           BlockState var31 = var26.getBlockState();
                           if (var31.getBlock() instanceof BedBlock
                              && var31.getValue(BedBlock.PART) == BedPart.HEAD
                              && !Boolean.TRUE.equals(var31.getValue(BedBlock.OCCUPIED))
                              && (var5 == null || !var5.contains(var27))
                              && (var0 == null || !AddonBoryaState.isBlockUnreachable(var0, var27))) {
                              double var32 = var27.distSqr(var2) * 0.6 + var27.distSqr(var3) * 0.4;
                              if (var6 != null && var6.contains(var27)) {
                                 var32 += 400.0;
                              }

                              if (var32 < var8) {
                                 var8 = var32;
                                 var7 = var27.immutable();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return var7;
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
         long var2 = var1.getGameTime();
         UUID var4 = var0.getUUID();
         if (var2 >= NEXT_LOC_SNAPSHOT_TICK.getOrDefault(var4, 0L)) {
            NEXT_LOC_SNAPSHOT_TICK.put(var4, var2 + 40L);
            UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            UUID var6 = var5 != null ? var5 : SINGLEPLAYER_FALLBACK_KEY;
            LAST_KNOWN_BORYA_LOC.put(
               var6,
               new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(var4, var1.dimension(), var0.chunkPosition().x, var0.chunkPosition().z)
            );
         }

         tickNetherPortalAssist(var0, var1);
         tickEndGatewayProximity(var0, var1);
         tickSleep(var0, var1);
      }
   }

   private static final class PendingChunkRecall {
      final UUID playerUuid;
      final UUID boryaUuid;
      final ResourceKey<Level> srcDim;
      final int chunkX;
      final int chunkZ;
      final boolean forcedByUs;
      final String mode;
      int ticksRemaining;

      PendingChunkRecall(UUID var1, UUID var2, ResourceKey<Level> var3, int var4, int var5, boolean var6, String var7) {
         this.playerUuid = var1;
         this.boryaUuid = var2;
         this.srcDim = var3;
         this.chunkX = var4;
         this.chunkZ = var5;
         this.forcedByUs = var6;
         this.mode = var7;
         this.ticksRemaining = 40;
      }
   }

   private static final class PortalAssistState {
      BlockPos portalPos;
      int ticksTrying;
      double bestDistSq = Double.MAX_VALUE;
      int noProgressTicks;
   }

   private static final class SleepSession {
      BlockPos bedHeadPos;
      ResourceKey<Level> dimension;
      UUID requesterId;
      int approachTicks;
      boolean sleepingNow;
      long startedTick;
      int wakeGraceTicks;
   }

   private static final class StrandedBoryaSnapshot {
      final UUID boryaUuid;
      final ResourceKey<Level> dim;
      final int chunkX;
      final int chunkZ;

      StrandedBoryaSnapshot(UUID var1, ResourceKey<Level> var2, int var3, int var4) {
         this.boryaUuid = var1;
         this.dim = var2;
         this.chunkX = var3;
         this.chunkZ = var4;
      }
   }
}
