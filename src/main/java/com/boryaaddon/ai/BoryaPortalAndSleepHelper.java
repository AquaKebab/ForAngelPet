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
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1923;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2533;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2587;
import net.minecraft.class_2643;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2818;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3730;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_5321;
import net.minecraft.class_5454;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import net.minecraft.server.MinecraftServer;

public final class BoryaPortalAndSleepHelper {
   private static final Map<UUID, class_5321<class_1937>> LAST_PLAYER_DIM = new ConcurrentHashMap<>();
   private static final Map<UUID, class_243> LAST_END_POS = new ConcurrentHashMap<>();
   private static final Map<UUID, class_5321<class_1937>> PLAYER_DIED_IN_DIM = new ConcurrentHashMap<>();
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

      BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.method_5667());
      return var1 != null;
   }

   public static boolean isSleepingSessionSleeping(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.method_5667());
      return var1 != null && var1.sleepingNow;
   }

   public static boolean isWaitingWithoutBed(BoryaEntity var0) {
      if (var0 != null && var0.method_37908() instanceof class_3218 var1) {
         Long var3 = NO_BED_WAITING.get(var0.method_5667());
         if (var3 == null) {
            return false;
         }

         if (var1.method_8510() < var3 && isOwnerSleepingNearby(var0)) {
            return true;
         }

         NO_BED_WAITING.remove(var0.method_5667(), var3);
         return false;
      } else {
         return false;
      }
   }

   public static void anchorSleepingBorya(BoryaEntity var0) {
      if (var0 != null) {
         BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.get(var0.method_5667());
         class_2338 var2 = var1 != null && var1.bedHeadPos != null ? var1.bedHeadPos : (class_2338)var0.method_18398().orElse(null);
         if (var2 != null) {
            var0.method_5814(var2.method_10263() + 0.5, var2.method_10264() + 0.6875, var2.method_10260() + 0.5);
            var0.method_18799(class_243.field_1353);
            var0.field_6017 = 0.0F;
         }
      }
   }

   public static boolean isHeadingToBed(BoryaEntity var0) {
      return isSleepActive(var0) || var0 != null && var0.method_6113();
   }

   public static boolean hasSleptLongEnough(BoryaEntity var0) {
      if (!(var0 != null && var0.method_37908() instanceof class_3218 var1)) {
         return false;
      }

      if (var0.свояШахта() != null && var0.свояШахта().вПоходе()) {
         return true;
      }

      UUID var4 = BoryaMultiplayerHelper.getOwnerUuid(var0);
      if (var4 != null && var1.method_8503() != null) {
         class_3222 var3 = var1.method_8503().method_3760().method_14602(var4);
         if (var3 == null || !var3.method_5805() || !var3.method_51469().method_27983().equals(class_1937.field_25179) || !var3.method_6113()) {
            return true;
         }
      }

      if (!var0.method_6113()) {
         return false;
      }

      BoryaPortalAndSleepHelper.SleepSession var5 = SLEEP_SESSIONS.get(var0.method_5667());
      return var5 != null && var5.sleepingNow ? var1.method_8510() - var5.startedTick >= 35L : false;
   }

   public static boolean isOwnerSleepingNearby(BoryaEntity var0) {
      if (!(var0 != null && var0.method_37908() instanceof class_3218 var1)) {
         return false;
      } else {
         return var1.method_27983().equals(class_1937.field_25179) && isNightOrThunder(var1) ? findNearbySleepingPlayer(var1, var0, 36.0) != null : false;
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

   public static boolean wakeUpManually(BoryaEntity var0, class_3218 var1) {
      if (var0 == null) {
         return false;
      }

      boolean var2 = SLEEP_SESSIONS.containsKey(var0.method_5667()) || var0.method_6113() || var0.tasks() != null && var0.tasks().current() instanceof Sleep;
      cancelSleep(var0);
      if (var1 != null) {
         MANUAL_WAKE_COOLDOWN.put(var0.method_5667(), var1.method_8510() + 2400L);
      }

      return var2;
   }

   public static void cancelSleep(BoryaEntity var0) {
      if (var0 != null) {
         NO_BED_WAITING.remove(var0.method_5667());
         NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.method_5667());
         BoryaPortalAndSleepHelper.SleepSession var1 = SLEEP_SESSIONS.remove(var0.method_5667());
         boolean var2 = var0.method_6113();
         boolean var3 = var0.tasks() != null && var0.tasks().current() instanceof Sleep;
         if (var1 != null || var2 || var3) {
            if (var2) {
               try {
                  var0.method_18400();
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
               var0.method_5942().method_6340();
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

         for (class_3222 var2 : var0.method_3760().method_14571()) {
            if (var2 != null) {
               class_3218 var3 = var2.method_51469();
               if (var3 != null) {
                  class_5321 var4 = var3.method_27983();
                  if (!var2.method_5805()) {
                     LAST_END_POS.remove(var2.method_5667());
                     if (PLAYER_DIED_IN_DIM.putIfAbsent(var2.method_5667(), var4) == null) {
                        snapshotOwnedBoryaInDim(var3, var2, var4);
                     }
                  } else {
                     class_5321 var5 = LAST_PLAYER_DIM.put(var2.method_5667(), var4);
                     if (var5 != null && !var5.equals(var4)) {
                        BoryaPetNetwork.sendLockedChestsTo(var2);
                     }

                     class_5321 var6 = PLAYER_DIED_IN_DIM.get(var2.method_5667());
                     if (var6 != null) {
                        PLAYER_DIED_IN_DIM.remove(var2.method_5667());
                        BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var7 = STRANDED_ON_DEATH.remove(var2.method_5667());
                        if (!var6.equals(var4)) {
                           pullBoryasFromDimToPlayer(var0, var2, var3, var6, var7, true);
                           continue;
                        }

                        pullFarSameDimBoryaOnRespawn(var0, var3, var2, var7);
                     }

                     if (class_1937.field_25181.equals(var5) && class_1937.field_25179.equals(var4)) {
                        LAST_END_POS.remove(var2.method_5667());
                        pullBoryasFromDimToPlayer(var0, var2, var3, class_1937.field_25181, null, false);
                     } else if (class_1937.field_25181.equals(var4)) {
                        class_243 var16 = var2.method_19538();
                        class_243 var8 = LAST_END_POS.put(var2.method_5667(), var16);
                        if (class_1937.field_25181.equals(var5) && var8 != null) {
                           double var9 = var16.field_1352 - var8.field_1352;
                           double var11 = var16.field_1350 - var8.field_1350;
                           double var13 = var9 * var9 + var11 * var11;
                           boolean var15 = var13 >= 25600.0
                              || var13 >= 4096.0
                                 && (hasEndGatewayNear(var3, class_2338.method_49638(var16), 14) || hasEndGatewayNear(var3, class_2338.method_49638(var8), 14));
                           if (var15) {
                              pullBoryaThroughEndGateway(var0, var3, var2, var8);
                           }
                        }
                     } else {
                        LAST_END_POS.remove(var2.method_5667());
                     }
                  }
               }
            }
         }
      }
   }

   private static void enqueueChunkRecall(MinecraftServer var0, class_3222 var1, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         class_3218 var4 = var0.method_3847(var2.dim);
         if (var4 != null) {
            BoryaPortalAndSleepHelper.PendingChunkRecall var5 = PENDING_CHUNK_RECALLS.get(var1.method_5667());
            boolean var6 = var5 != null && var5.srcDim.equals(var2.dim) && var5.chunkX == var2.chunkX && var5.chunkZ == var2.chunkZ;
            long var7 = class_1923.method_8331(var2.chunkX, var2.chunkZ);
            boolean var9 = var4.method_17984().contains(var7);
            boolean var10 = var6 && var5.forcedByUs;
            if (!var9 && !var10) {
               try {
                  var4.method_17988(var2.chunkX, var2.chunkZ, true);
                  var10 = true;
               } catch (Throwable var12) {
               }
            }

            BoryaPortalAndSleepHelper.PendingChunkRecall var11 = PENDING_CHUNK_RECALLS.put(
               var1.method_5667(),
               new BoryaPortalAndSleepHelper.PendingChunkRecall(var1.method_5667(), var2.boryaUuid, var2.dim, var2.chunkX, var2.chunkZ, var10, var3)
            );
            if (var11 != null && var11.forcedByUs && !var6) {
               releaseForcedChunk(var0, var11);
            }
         }
      }
   }

   private static void releaseForcedChunk(MinecraftServer var0, BoryaPortalAndSleepHelper.PendingChunkRecall var1) {
      if (var0 != null && var1 != null && var1.forcedByUs) {
         class_3218 var2 = var0.method_3847(var1.srcDim);
         if (var2 != null) {
            try {
               var2.method_17988(var1.chunkX, var1.chunkZ, false);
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
            class_3222 var3 = var0.method_3760().method_14602(var2.playerUuid);
            class_3218 var4 = var0.method_3847(var2.srcDim);
            if (var3 != null && var3.method_5805() && var4 != null) {
               if (var4.method_14190(var2.boryaUuid) instanceof BoryaEntity var6
                  && var6.method_5805()
                  && !var6.method_31481()
                  && BoryaMultiplayerHelper.isOwnedByOrUnowned(var6, var3)) {
                  class_3218 var7 = var3.method_51469();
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

   private static void pullBoryaThroughEndGateway(MinecraftServer var0, class_3218 var1, class_3222 var2, class_243 var3) {
      if (var1 != null && var2 != null && var2.method_5805()) {
         BoryaEntity var4 = findLoadedOwnedOrUnownedInDim(var1, var2, var3, false);
         if (var4 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var5 = getSnapshotForPlayer(var2);
            if (var5 != null && var1.method_27983().equals(var5.dim)) {
               enqueueChunkRecall(var0, var2, var5, "gateway");
            } else {
               if (var3 != null) {
                  BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var0);
                  BoryaMultiplayerData.Profile var7 = var6 != null ? var6.getByOwner(var2.method_5667()) : null;
                  if (var7 != null && var7.boryaUuid != null) {
                     class_2338 var8 = class_2338.method_49638(var3);
                     enqueueChunkRecall(
                        var0,
                        var2,
                        new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                           var7.boryaUuid, class_1937.field_25181, var8.method_10263() >> 4, var8.method_10260() >> 4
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

   private static void executeGatewayTeleport(class_3218 var0, class_3222 var1, BoryaEntity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805() && !var2.method_31481() && !var2.погиб() && !var2.вОбмороке()) {
         if (CoreBugFixHooks.isAutoTeleportDisabled(var2, var1)) {
            long var8 = var0.method_8510();
            long var9 = END_GATEWAY_NOTP_HINT.getOrDefault(var1.method_5667(), 0L);
            if (var8 >= var9) {
               END_GATEWAY_NOTP_HINT.put(var1.method_5667(), var8 + 400L);
               var1.method_43496(
                  class_2561.method_43470("§6✦ §eБоря §8» §7остался у врат Энда, потому что включён запрет ТП (§eN§7). Нажми §eN §7или напиши §f«боря тп»§7.")
               );
            }
         } else if (!BoryaFollowHelper.isStayMode(var2) && !BoryaSmartBrain.isExplicitStayMode(var2)) {
            AddonBoryaState.Data var3 = AddonBoryaState.of(var2);
            if (var3 == null || var3.rescueDeathPos == null || !var3.rescuedItems.isEmpty()) {
               if (var2.method_37908() != var0 || !(var2.method_5858(var1) <= 1024.0)) {
                  class_243 var4 = findSafeSpotNearPlayer(var0, var1);
                  if (!isSafeStandPos(var0, class_2338.method_49638(var4))) {
                     var4 = var1.method_19538().method_1031(0.0, 0.25, 0.0);
                  }

                  try {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var2);
                     ElytraFlightHelper.forceLandIfFlying(var2);
                     if (var2.method_5765()) {
                        var2.method_5848();
                     }

                     var2.method_5980(null);
                     var2.stop();
                     var2.method_5942().method_6340();
                     var2.method_5646();
                     var2.method_18799(class_243.field_1353);
                     var2.field_6017 = 0.0F;
                     var2.method_5859(var4.field_1352, var4.field_1351, var4.field_1350);
                     var2.method_6092(new class_1293(class_1294.field_5906, 80, 0, false, false));
                     END_GATEWAY_COOLDOWN.put(var2.method_5667(), var0.method_8510() + 100L);
                     BoryaFollowHelper.onClearedStayMode(var2);
                     UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var2);
                     LAST_KNOWN_BORYA_LOC.put(
                        var5 != null ? var5 : SINGLEPLAYER_FALLBACK_KEY,
                        new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                           var2.method_5667(), var0.method_27983(), var2.method_31476().field_9181, var2.method_31476().field_9180
                        )
                     );
                     var0.method_8396(null, var2.method_24515(), class_3417.field_14757, class_3419.field_15254, 0.65F, 1.12F);
                     var0.method_8396(null, var2.method_24515(), class_3417.field_14890, class_3419.field_15254, 0.75F, 1.1F);
                     var0.method_14199(class_2398.field_11214, var2.method_23317(), var2.method_23318() + 1.0, var2.method_23321(), 28, 0.45, 0.7, 0.45, 0.16);
                     BoryaReactionAnimHelper.playEmote(var2, var0, 4, 55);
                     AddonSpeech.speakExact(var2, "Проскочил за тобой через врата Энда! Ух, какие тут острова!", "радость", 9, null, var1.method_33571());
                  } catch (Throwable var7) {
                  }
               }
            }
         }
      }
   }

   private static boolean hasEndGatewayNear(class_3218 var0, class_2338 var1, int var2) {
      if (var0 != null && var1 != null) {
         class_2339 var3 = new class_2339();

         for (int var4 = -var2; var4 <= var2; var4 += 2) {
            for (int var5 = -var2; var5 <= var2; var5 += 2) {
               for (byte var6 = -4; var6 <= 6; var6 += 2) {
                  var3.method_10103(var1.method_10263() + var4, var1.method_10264() + var6, var1.method_10260() + var5);
                  if (var0.method_8477(var3) && var0.method_8320(var3).method_27852(class_2246.field_10613)) {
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

   private static void tickEndGatewayProximity(BoryaEntity var0, class_3218 var1) {
      if (class_1937.field_25181.equals(var1.method_27983()) && !var0.method_5765() && !var0.method_6113()) {
         long var2 = var1.method_8510();
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_GATEWAY_CHECK_TICK.getOrDefault(var4, 0L)) {
            NEXT_GATEWAY_CHECK_TICK.put(var4, var2 + 8L);
            if (var2 >= END_GATEWAY_COOLDOWN.getOrDefault(var4, 0L)) {
               class_2338 var5 = var0.method_24515();
               class_2338 var6 = null;
               class_2339 var7 = new class_2339();

               label148:
               for (int var8 = -2; var8 <= 2; var8++) {
                  for (int var9 = -1; var9 <= 2; var9++) {
                     for (int var10 = -2; var10 <= 2; var10++) {
                        var7.method_10103(var5.method_10263() + var8, var5.method_10264() + var9, var5.method_10260() + var10);
                        if (var1.method_8477(var7) && var1.method_8320(var7).method_27852(class_2246.field_10613)) {
                           var6 = var7.method_10062();
                           break label148;
                        }
                     }
                  }
               }

               if (var6 != null) {
                  class_3222 var20 = null;
                  UUID var21 = BoryaMultiplayerHelper.getOwnerUuid(var0);
                  if (var21 != null && var1.method_8503() != null) {
                     class_3222 var22 = var1.method_8503().method_3760().method_14602(var21);
                     if (var22 != null && var22.method_5805() && var22.method_37908() == var1) {
                        var20 = var22;
                     }
                  }

                  if (var20 == null && var1.method_18460(var0, 2000.0) instanceof class_3222 var23 && var23.method_5805()) {
                     var20 = var23;
                  }

                  if (var20 != null && var20.method_5858(var0) > 4096.0) {
                     executeGatewayTeleport(var1, var20, var0);
                  } else {
                     double var24 = var0.method_19538().method_1025(class_243.method_24953(var6));
                     boolean var12 = hasTrapdoorAdjacent(var1, var6) && var24 <= 3.6;
                     boolean var13 = var24 <= 2.35 || var0.method_18276();
                     if (var12 || var13) {
                        if (var20 == null || !(var20.method_5858(var0) <= 256.0) || var12 || !(var24 > 1.75)) {
                           if (var1.method_8321(var6) instanceof class_2643 var14) {
                              class_243 var25 = var14.method_60787(var1, var6);
                              if (var25 != null
                                 && Double.isFinite(var25.field_1352)
                                 && Double.isFinite(var25.field_1351)
                                 && Double.isFinite(var25.field_1350)
                                 && !(Math.abs(var25.field_1352) > 100000.0)
                                 && !(Math.abs(var25.field_1350) > 100000.0)
                                 && !(var25.field_1351 < 10.0)
                                 && !(var25.field_1351 > 250.0)) {
                                 class_2338 var16 = class_2338.method_49638(var25);
                                 var1.method_22350(var16);
                                 class_243 var17 = findSafeSpotNearBlock(var1, var16, 6);
                                 if (var17 != null) {
                                    try {
                                       CoreBugFixHooks.cancelAllPhase8Tasks(var0);
                                       ElytraFlightHelper.forceLandIfFlying(var0);
                                       var0.method_5980(null);
                                       var0.stop();
                                       var0.method_5942().method_6340();
                                       var0.method_18799(class_243.field_1353);
                                       var0.field_6017 = 0.0F;
                                       var0.method_5859(var17.field_1352, var17.field_1351, var17.field_1350);
                                       var0.method_6092(new class_1293(class_1294.field_5906, 80, 0, false, false));
                                       END_GATEWAY_COOLDOWN.put(var0.method_5667(), var2 + 100L);
                                       LAST_KNOWN_BORYA_LOC.put(
                                          var21 != null ? var21 : SINGLEPLAYER_FALLBACK_KEY,
                                          new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(
                                             var0.method_5667(), var1.method_27983(), var0.method_31476().field_9181, var0.method_31476().field_9180
                                          )
                                       );
                                       var1.method_8396(null, var0.method_24515(), class_3417.field_14890, class_3419.field_15254, 0.75F, 1.1F);
                                       var1.method_14199(
                                          class_2398.field_11214,
                                          var0.method_23317(),
                                          var0.method_23318() + 1.0,
                                          var0.method_23321(),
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

   private static boolean hasTrapdoorAdjacent(class_3218 var0, class_2338 var1) {
      class_2339 var2 = new class_2339();

      for (int var3 = -2; var3 <= 2; var3++) {
         for (int var4 = -2; var4 <= 1; var4++) {
            for (int var5 = -2; var5 <= 2; var5++) {
               var2.method_10103(var1.method_10263() + var3, var1.method_10264() + var4, var1.method_10260() + var5);
               if (var0.method_8477(var2) && var0.method_8320(var2).method_26204() instanceof class_2533) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static class_243 findSafeSpotNearBlock(class_3218 var0, class_2338 var1, int var2) {
      for (int var3 = 0; var3 <= var2; var3++) {
         for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
               if (var3 <= 0 || Math.abs(var4) == var3 || Math.abs(var5) == var3) {
                  for (int var6 = -3; var6 <= 4; var6++) {
                     class_2338 var7 = var1.method_10069(var4, var6, var5);
                     if (var7.method_10264() >= 10 && isSafeStandPos(var0, var7)) {
                        return new class_243(var7.method_10263() + 0.5, var7.method_10264(), var7.method_10260() + 0.5);
                     }
                  }
               }
            }
         }
      }

      return null;
   }

   private static void pullFarSameDimBoryaOnRespawn(
      MinecraftServer var0, class_3218 var1, class_3222 var2, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var3
   ) {
      if (var1 != null && var2 != null && var2.method_5805()) {
         BoryaEntity var4 = findLoadedOwnedOrUnownedInDim(var1, var2, null, true);
         if (var4 != null) {
            executeRespawnTeleport(var1, var2, var4);
         } else {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var5 = var3 != null && var1.method_27983().equals(var3.dim) ? var3 : getSnapshotForPlayer(var2);
            if (var5 != null && var1.method_27983().equals(var5.dim)) {
               enqueueChunkRecall(var0, var2, var5, "respawn");
            }
         }
      }
   }

   private static void executeRespawnTeleport(class_3218 var0, class_3222 var1, BoryaEntity var2) {
      if (var0 != null && var1 != null && var2 != null && var2.method_5805() && !var2.method_31481()) {
         if (!CoreBugFixHooks.isAutoTeleportDisabled(var2, var1)) {
            if (var2.method_37908() != var0 || !(var2.method_5858(var1) <= 2304.0)) {
               if (!BoryaFollowHelper.isStayMode(var2) && !BoryaSmartBrain.isExplicitStayMode(var2)) {
                  AddonBoryaState.Data var3 = AddonBoryaState.of(var2);
                  if (var3 == null || var3.rescueDeathPos == null && var3.rescuedItems.isEmpty()) {
                     class_5321 var4 = var2.method_37908() != null ? var2.method_37908().method_27983() : var0.method_27983();
                     boolean var5 = !var4.equals(var0.method_27983());
                     class_243 var6 = findOutOfViewRespawnSpot(var0, var1, var4, var5);

                     try {
                        CoreBugFixHooks.cancelAllPhase8Tasks(var2);
                        ElytraFlightHelper.forceLandIfFlying(var2);
                        if (var2.method_5765()) {
                           var2.method_5848();
                        }

                        var2.method_5980(null);
                        var2.stop();
                        var2.method_5942().method_6340();
                        var2.method_5646();
                        var2.method_18799(class_243.field_1353);
                        var2.field_6017 = 0.0F;
                        BoryaEntity var7 = var2;
                        if (var2.method_37908() != var0) {
                           class_5454 var8 = new class_5454(var0, var6, class_243.field_1353, var2.method_36454(), 0.0F, class_5454.field_52245);
                           if (!(changeDimensionPreservingDest(var2, var8) instanceof BoryaEntity var10)) {
                              return;
                           }

                           var7 = var10;
                        } else {
                           var7.method_5859(var6.field_1352, var6.field_1351, var6.field_1350);
                        }

                        BoryaFollowHelper.onClearedStayMode(var7);
                        if (var7.погиб()) {
                           BoryaCaveEscapeHelper.boostDownedReviveShortly(var7);
                        }

                        if (!var7.погиб() && !var7.вОбмороке()) {
                           var7.method_5942().method_6337(var1.method_23317(), var1.method_23318(), var1.method_23321(), 1.15);
                        }

                        if (var5) {
                           var0.method_8396(null, var7.method_24515(), class_3417.field_14716, class_3419.field_15254, 0.45F, 1.15F);
                           var0.method_14199(
                              class_2398.field_11214, var7.method_23317(), var7.method_23318() + 1.0, var7.method_23321(), 20, 0.4, 0.65, 0.4, 0.12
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
                              var1.method_33571()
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

   private static BoryaPortalAndSleepHelper.StrandedBoryaSnapshot getSnapshotForPlayer(class_3222 var0) {
      if (var0 == null) {
         return null;
      }

      BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var1 = LAST_KNOWN_BORYA_LOC.get(var0.method_5667());
      if (var1 == null) {
         var1 = LAST_KNOWN_BORYA_LOC.get(SINGLEPLAYER_FALLBACK_KEY);
      }

      return var1;
   }

   private static BoryaEntity findLoadedOwnedOrUnownedInDim(class_3218 var0, class_3222 var1, class_243 var2, boolean var3) {
      BoryaEntity var4 = null;
      double var5 = Double.MAX_VALUE;
      BoryaEntity var7 = null;
      double var8 = Double.MAX_VALUE;
      MinecraftServer var10 = var0.method_8503();
      BoryaMultiplayerData var11 = var10 != null ? BoryaMultiplayerData.get(var10) : null;
      BoryaMultiplayerData.Profile var12 = var11 != null ? var11.getByOwner(var1.method_5667()) : null;
      UUID var13 = var12 != null ? var12.boryaUuid : null;

      for (BoryaEntity var15 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var15 != null && var15.method_5805() && !var15.method_31481() && (var3 || !var15.погиб())) {
            double var16 = var2 != null ? var15.method_19538().method_1025(var2) : var15.method_5858(var1);
            UUID var18 = BoryaMultiplayerHelper.getOwnerUuid(var15);
            if (var1.method_5667().equals(var18) || var13 != null && var13.equals(var15.method_5667())) {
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

   public static boolean shouldInterceptFarRecall(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && isFarRecallChatCommand(var2)) {
         double var3 = isExplicitTeleportChat(var2) ? 10.0 : 32.0;
         return BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var3) == null;
      } else {
         return false;
      }
   }

   public static boolean tryHandleFarRecallChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var1.method_5805() && var0.method_8503() != null) {
         MinecraftServer var3 = var0.method_8503();
         double var4 = isExplicitTeleportChat(var2) ? 10.0 : 32.0;
         if (BoryaMultiplayerHelper.findOwnedBorya(var0, var1, var4) != null) {
            return false;
         }

         BoryaMultiplayerData var6 = BoryaMultiplayerData.get(var3);
         BoryaMultiplayerData.Profile var7 = var6 != null ? var6.getByOwner(var1.method_5667()) : null;
         UUID var8 = var7 != null ? var7.boryaUuid : null;
         BoryaEntity var9 = findExplicitOwnedAcrossServer(var3, var1.method_5667(), var8);
         if (var9 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var10 = getSnapshotForPlayer(var1);
            if (var10 != null) {
               class_3218 var11 = var3.method_3847(var10.dim);
               if (var11 != null) {
                  if (!(var11.method_14190(var10.boryaUuid) instanceof BoryaEntity var13)
                     || !var13.method_5805()
                     || var13.method_31481()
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
            var1.method_43496(
               class_2561.method_43470(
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

   public static int recoverOrRespawnBorya(class_3222 var0) {
      if (var0 != null && var0.method_5805() && var0.method_37908() instanceof class_3218 var1 && var1.method_8503() != null) {
         MinecraftServer var22 = var1.method_8503();
         BoryaMultiplayerData var3 = BoryaMultiplayerData.get(var22);
         if (var3 != null && var3.isPlayerDisabled(var0.method_5667())) {
            var0.method_43496(class_2561.method_43470("§6✦ §eБоря §8» §7Твой личный Боря сейчас отключён. Включи обратно командой §e/boryamp on§7."));
            return 0;
         }

         BoryaMultiplayerData.Profile var4 = var3 != null ? var3.getByOwner(var0.method_5667()) : null;
         UUID var5 = var4 != null ? var4.boryaUuid : null;
         BoryaEntity var6 = findExplicitOwnedAcrossServer(var22, var0.method_5667(), var5);
         if (var6 == null && var3 != null && var3.isSharedSingleMode()) {
            for (BoryaEntity var8 : CoreBugFixHooks.getAllLiveBoryas()) {
               if (var8 != null && var8.method_5805() && !var8.method_31481()) {
                  var6 = var8;
                  break;
               }
            }
         }

         if (var6 == null) {
            for (class_3218 var26 : var22.method_3738()) {
               for (class_1297 var10 : var26.method_27909()) {
                  if (var10 instanceof BoryaEntity var11 && var11.method_5805() && !var11.method_31481()) {
                     if (var5 != null && var5.equals(var11.method_5667())) {
                        var6 = var11;
                        break;
                     }

                     if (var6 == null && BoryaMultiplayerHelper.isOwnedByOrUnowned(var11, var0)) {
                        var6 = var11;
                     }
                  }
               }

               if (var6 != null && var5 != null && var5.equals(var6.method_5667())) {
                  break;
               }
            }
         }

         if (var6 == null) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var24 = LAST_KNOWN_BORYA_LOC.get(var0.method_5667());
            if (var24 == null) {
               var24 = LAST_KNOWN_BORYA_LOC.get(SINGLEPLAYER_FALLBACK_KEY);
            }

            if (var24 != null) {
               class_3218 var27 = var22.method_3847(var24.dim);
               if (var27 != null) {
                  var27.method_8497(var24.chunkX, var24.chunkZ);
                  if (var27.method_14190(var24.boryaUuid) instanceof BoryaEntity var31
                     && var31.method_5805()
                     && !var31.method_31481()
                     && BoryaMultiplayerHelper.isOwnedByOrUnowned(var31, var0)) {
                     var6 = var31;
                  }
               }
            }
         }

         if (var6 == null) {
            BoryaEntity var25 = (BoryaEntity)ModEntities.BORYA.method_5883(var1);
            if (var25 == null) {
               var0.method_43496(class_2561.method_43470("§cНе удалось вернуть Борю — попробуй ещё раз в другом месте."));
               return 0;
            }

            class_243 var28 = findSafeSpotNearPlayer(var1, var0);
            double var30 = var28 != null ? var28.field_1352 : var0.method_23317() + 1.5;
            double var32 = var28 != null ? var28.field_1351 : var0.method_23318();
            double var13 = var28 != null ? var28.field_1350 : var0.method_23321() + 1.5;
            class_2338 var15 = class_2338.method_49637(var30, var32, var13);
            float var16 = (float)(Math.toDegrees(Math.atan2(var0.method_23321() - var13, var0.method_23317() - var30)) - 90.0);
            var25.method_5808(var30, var32, var13, var16, 0.0F);
            var25.method_5847(var16);

            try {
               var25.method_5943(var1, var1.method_8404(var15), class_3730.field_16462, null);
            } catch (Throwable var20) {
            }

            try {
               if (var25.bag() != null) {
                  var25.bag().method_5447(0, new class_1799(class_1802.field_8279, 2));
                  var25.bag().method_5431();
               }
            } catch (Throwable var19) {
            }

            if (!var1.method_8649(var25)) {
               var0.method_43496(class_2561.method_43470("§cНе удалось призвать Борю в этом чанке — отойди на пару блоков и повтори /boryareturn."));
               return 0;
            }

            CoreBugFixHooks.registerLiveBorya(var25);
            if (var3 != null) {
               var3.bindBorya(var0.method_5667(), var0.method_5820(), var25.method_5667());
               BoryaMultiplayerData.Profile var17 = var3.getByOwner(var0.method_5667());
               if (var17 != null) {
                  if (var17.customNick != null && !var17.customNick.isBlank()) {
                     var25.method_5665(class_2561.method_43470(var17.customNick));
                  }

                  if (var17.furColor > 0) {
                     BoryaPetNetwork.broadcastFurColor(var1, var25.method_5628(), var17.furColor);
                  }
               }
            }

            var1.method_14199(class_2398.field_11201, var30, var32 + 1.8, var13, 10, 0.45, 0.35, 0.45, 0.03);
            var1.method_8396(null, var15, class_3417.field_14627, class_3419.field_15248, 0.9F, 1.15F);
            var0.method_43496(
               class_2561.method_43470("§6✦ §eБоря §8» §aБоря вернулся в твой мир! §7Все открытые навыки, Дневник и одежда полностью сохранились.")
            );

            try {
               CoreBugFixHooks.runWithAiSpeechAllowed(
                  () -> AddonSpeech.speakExact(var25, "Фух, еле выбрался обратно! Я снова здесь, не теряй меня!", "радость", 9, null, var0.method_33571())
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

            if (var6.method_6113()) {
               var6.method_18400();
            }

            executeChatRecallTeleport(var1, var0, var6);
            var0.method_43496(class_2561.method_43470("§6✦ §eБоря §8» §aБоря нашёлся и телепортирован прямо к тебе!"));
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static BoryaEntity findExplicitOwnedAcrossServer(MinecraftServer var0, UUID var1, UUID var2) {
      for (BoryaEntity var4 : CoreBugFixHooks.getAllLiveBoryas()) {
         if (var4 != null && var4.method_5805() && !var4.method_31481()) {
            UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var4);
            if (var1.equals(var5) || var2 != null && var2.equals(var4.method_5667())) {
               return var4;
            }
         }
      }

      return null;
   }

   private static boolean executeChatRecallTeleport(class_3218 var0, class_3222 var1, BoryaEntity var2) {
      class_243 var3 = findSafeSpotNearPlayer(var0, var1);

      try {
         CoreBugFixHooks.cancelAllPhase8Tasks(var2);
         ElytraFlightHelper.forceLandIfFlying(var2);
         if (var2.method_5765()) {
            var2.method_5848();
         }

         var2.method_5980(null);
         var2.stop();
         var2.method_5942().method_6340();
         var2.method_5646();
         var2.method_18799(class_243.field_1353);
         var2.field_6017 = 0.0F;
         BoryaEntity var4 = var2;
         if (var2.method_37908() != var0) {
            class_5454 var5 = new class_5454(var0, var3, class_243.field_1353, var2.method_36454(), 0.0F, class_5454.field_52245);
            if (!(changeDimensionPreservingDest(var2, var5) instanceof BoryaEntity var7)) {
               return false;
            }

            var4 = var7;
         } else {
            var4.method_5859(var3.field_1352, var3.field_1351, var3.field_1350);
         }

         var4.field_6017 = 0.0F;
         var4.method_5646();
         var4.method_18799(class_243.field_1353);
         AddonBoryaState.stopOrder(var4);
         BoryaFollowHelper.onClearedStayMode(var4);
         var4.flip("ходить за мной", true);
         BoryaFollowHelper.onFollowStarted(var4);
         var0.method_8396(null, var4.method_24515(), class_3417.field_14879, class_3419.field_15254, 0.7F, 1.15F);
         var0.method_14199(class_2398.field_11214, var4.method_23317(), var4.method_23318() + 1.0, var4.method_23321(), 26, 0.45, 0.7, 0.45, 0.15);
         if (!var4.погиб() && !var4.вОбмороке()) {
            BoryaReactionAnimHelper.playEmote(var4, var0, 4, 50);
            AddonSpeech.speakExact(var4, "Телепортировался прямо к тебе! Я снова рядом, не теряй меня!", "радость", 9, null, var1.method_33571());
         }

         return true;
      } catch (Throwable var8) {
         return false;
      }
   }

   private static void snapshotOwnedBoryaInDim(class_3218 var0, class_3222 var1, class_5321<class_1937> var2) {
      BoryaEntity var3 = null;
      double var4 = Double.MAX_VALUE;

      for (BoryaEntity var7 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var7 != null && var7.method_5805() && !var7.method_31481() && BoryaMultiplayerHelper.isOwnedByOrUnowned(var7, var1)) {
            double var8 = var7.method_5858(var1);
            if (var8 < var4) {
               var4 = var8;
               var3 = var7;
            }
         }
      }

      if (var3 != null) {
         STRANDED_ON_DEATH.put(
            var1.method_5667(),
            new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(var3.method_5667(), var2, var3.method_31476().field_9181, var3.method_31476().field_9180)
         );
      }
   }

   private static void pullBoryasFromDimToPlayer(
      MinecraftServer var0, class_3222 var1, class_3218 var2, class_5321<class_1937> var3, BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var4, boolean var5
   ) {
      class_3218 var6 = var0.method_3847(var3);
      if (var6 != null) {
         ArrayList var7 = new ArrayList();

         for (BoryaEntity var9 : CoreBugFixHooks.getLiveBoryasInLevel(var6)) {
            if (var9 != null && var9.method_5805() && !var9.method_31481() && (!var9.погиб() || var5) && BoryaMultiplayerHelper.isOwnedByOrUnowned(var9, var1)) {
               var7.add(var9);
            }
         }

         if (var7.isEmpty()) {
            BoryaPortalAndSleepHelper.StrandedBoryaSnapshot var17 = var4 != null && var3.equals(var4.dim) ? var4 : getSnapshotForPlayer(var1);
            if (var17 != null && var3.equals(var17.dim)) {
               enqueueChunkRecall(var0, var1, var17, "respawn");
            }
         } else {
            class_243 var16 = var5 ? findOutOfViewRespawnSpot(var2, var1, var3, true) : findSafeSpotNearPlayer(var2, var1);

            for (BoryaEntity var10 : var7) {
               if (!CoreBugFixHooks.isAutoTeleportDisabled(var10, var1) && !BoryaFollowHelper.isStayMode(var10) && !BoryaSmartBrain.isExplicitStayMode(var10)) {
                  try {
                     CoreBugFixHooks.cancelAllPhase8Tasks(var10);
                     ElytraFlightHelper.forceLandIfFlying(var10);
                     if (var10.method_5765()) {
                        var10.method_5848();
                     }

                     var10.method_5980(null);
                     var10.stop();
                     var10.method_5646();
                     var10.method_18799(class_243.field_1353);
                     var10.field_6017 = 0.0F;
                     class_5454 var11 = new class_5454(var2, var16, class_243.field_1353, var10.method_36454(), 0.0F, class_5454.field_52245);
                     if (changeDimensionPreservingDest(var10, var11) instanceof BoryaEntity var13) {
                        var13.field_6017 = 0.0F;
                        var13.method_5646();
                        var13.method_18799(class_243.field_1353);
                        if (class_1937.field_25180.equals(var3)) {
                           var13.method_6092(new class_1293(class_1294.field_5918, 100, 0, false, false));
                        }

                        BoryaFollowHelper.onClearedStayMode(var13);
                        if (!var13.погиб() && !var13.вОбмороке()) {
                           var13.method_5942().method_6337(var1.method_23317(), var1.method_23318(), var1.method_23321(), 1.15);
                        }

                        var2.method_8396(null, var13.method_24515(), class_3417.field_14716, class_3419.field_15254, 0.55F, 1.15F);
                        var2.method_14199(
                           class_2398.field_11214, var13.method_23317(), var13.method_23318() + 1.0, var13.method_23321(), 24, 0.45, 0.7, 0.45, 0.15
                        );
                        if (!var13.погиб() && !var13.вОбмороке()) {
                           BoryaReactionAnimHelper.playEmote(var13, var2, 4, 60);
                           String var14;
                           if (var5 && class_1937.field_25180.equals(var3)) {
                              var14 = "Фух, еле успел выбежать за тобой из Ада через портал! Больше не пропадай так, я волновался!";
                           } else if (var5) {
                              var14 = "Еле успел проскочить за тобой из Энда обратно домой! Рад, что ты цел!";
                           } else {
                              var14 = "Успел прыгнуть в портал Энда прямо за тобой! Фух, наконец-то мы снова дома!";
                           }

                           AddonSpeech.speakExact(var13, var14, "радость", 9, null, var1.method_33571());
                        }
                     }
                  } catch (Throwable var15) {
                  }
               }
            }
         }
      }
   }

   private static class_1297 changeDimensionPreservingDest(BoryaEntity var0, class_5454 var1) {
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
            class_1297 var12 = var0.method_5731(var1);
            if (var12 instanceof BoryaEntity var13 && var13.method_37908() instanceof class_3218 var14) {
               BoryaSmartMineHelper.ensureSafePostPortalArrival(var13, var14);
            }

            return var12;
         } finally {
            var2.remove();
         }
      } else {
         class_1297 var3 = var0.method_5731(var1);
         if (var3 instanceof BoryaEntity var4 && var4.method_37908() instanceof class_3218 var5) {
            BoryaSmartMineHelper.ensureSafePostPortalArrival(var4, var5);
         }

         return var3;
      }
   }

   private static class_243 findOutOfViewRespawnSpot(class_3218 var0, class_3222 var1, class_5321<class_1937> var2, boolean var3) {
      class_2338 var4 = var1.method_24515();
      if (var3) {
         class_2338 var5 = CoreBugFixHooks.findNearestPortalFastOptimized(var0, var4, var4, 48, class_1937.field_25181.equals(var2));
         if (var5 == null && class_1937.field_25181.equals(var2)) {
            var5 = CoreBugFixHooks.findNearestPortalFastOptimized(var0, var4, var4, 48, false);
         }

         if (var5 != null) {
            for (int var6 = 1; var6 <= 3; var6++) {
               for (int var7 = -var6; var7 <= var6; var7++) {
                  for (int var8 = -var6; var8 <= var6; var8++) {
                     if (Math.abs(var7) == var6 || Math.abs(var8) == var6) {
                        for (int var9 = -2; var9 <= 2; var9++) {
                           class_2338 var10 = var5.method_10069(var7, var9, var8);
                           if (!(var10.method_10262(var4) < 9.0) && isSafeNonBedStandPos(var0, var10)) {
                              return new class_243(var10.method_10263() + 0.5, var10.method_10264(), var10.method_10260() + 0.5);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      class_243 var41 = var1.method_33571();
      class_243 var42 = var1.method_5720();
      double var43 = Math.hypot(var42.field_1352, var42.field_1350);
      double var44 = var43 > 1.0E-4 ? var42.field_1352 / var43 : 0.0;
      double var11 = var43 > 1.0E-4 ? var42.field_1350 / var43 : 1.0;
      Object var13 = null;
      double var14 = Double.MAX_VALUE;
      class_243 var16 = null;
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
                           class_2338 var37 = var4.method_10069(var25, var36, var26);
                           if (isSafeNonBedStandPos(var0, var37)) {
                              boolean var38 = false;
                              if (var20 < 24) {
                                 var20++;
                                 class_243 var39 = new class_243(var37.method_10263() + 0.5, var37.method_10264() + 1.4, var37.method_10260() + 0.5);
                                 class_3965 var40 = var0.method_17742(new class_3959(var41, var39, class_3960.field_17558, class_242.field_1348, var1));
                                 var38 = var40.method_17783() == class_240.field_1332
                                    && !var40.method_17777().equals(var37)
                                    && !var40.method_17777().equals(var37.method_10084());
                              }

                              if (var35 || var38) {
                                 double var45 = Math.abs(var27 - 11.0) + Math.abs(var36) * 2.5 + var33 * 4.0;
                                 if (var35 && var38) {
                                    return new class_243(var37.method_10263() + 0.5, var37.method_10264(), var37.method_10260() + 0.5);
                                 }

                                 if (var45 < var17) {
                                    var17 = var45;
                                    var16 = new class_243(var37.method_10263() + 0.5, var37.method_10264(), var37.method_10260() + 0.5);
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
         return (class_243)var13;
      } else {
         return var16 != null ? var16 : findSafeSpotNearPlayer(var0, var1);
      }
   }

   private static boolean isSafeNonBedStandPos(class_3218 var0, class_2338 var1) {
      if (!isSafeStandPos(var0, var1)) {
         return false;
      }

      class_2680 var2 = var0.method_8320(var1);
      class_2680 var3 = var0.method_8320(var1.method_10074());
      return !(var2.method_26204() instanceof class_2244) && !(var3.method_26204() instanceof class_2244);
   }

   private static class_243 findSafeSpotNearPlayer(class_3218 var0, class_3222 var1) {
      class_2338 var2 = var1.method_24515();

      for (int var3 = 1; var3 <= 4; var3++) {
         for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
               if (Math.abs(var4) == var3 || Math.abs(var5) == var3) {
                  for (int var6 = -2; var6 <= 2; var6++) {
                     class_2338 var7 = var2.method_10069(var4, var6, var5);
                     if (isSafeStandPos(var0, var7)) {
                        return new class_243(var7.method_10263() + 0.5, var7.method_10264(), var7.method_10260() + 0.5);
                     }
                  }
               }
            }
         }
      }

      return var1.method_19538().method_1031(0.0, 0.25, 0.0);
   }

   private static boolean isSafeStandPos(class_3218 var0, class_2338 var1) {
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
               .getDeclaredMethod("teleportBoryaThroughPortal", BoryaEntity.class, class_3218.class, boolean.class, var0, long.class);
            teleportThroughMethod.setAccessible(true);
         } catch (Throwable var1) {
         }
      }
   }

   private static void tickNetherPortalAssist(BoryaEntity var0, class_3218 var1) {
      if (!PortalAndDimensionHelper.isEnteringPortal(var0)) {
         PORTAL_ASSIST.remove(var0.method_5667());
      } else {
         initPortalReflection();
         if (statesMapField != null && pendingPortalPosField != null && teleportThroughMethod != null) {
            try {
               if (!(statesMapField.get(null) instanceof Map var3)) {
                  return;
               }

               Object var4 = var3.get(var0.method_5667());
               if (var4 == null) {
                  return;
               }

               if (!(pendingPortalPosField.get(var4) instanceof class_2338 var6)) {
                  return;
               }

               boolean var7 = pendingEndPortalField.getBoolean(var4);
               long var8 = var1.method_8510();
               if (var0.method_5968() != null) {
                  var0.method_5980(null);
               }

               if (isSleepActive(var0)) {
                  cancelSleep(var0);
               }

               BoryaPortalAndSleepHelper.PortalAssistState var10 = PORTAL_ASSIST.computeIfAbsent(
                  var0.method_5667(), var0x -> new BoryaPortalAndSleepHelper.PortalAssistState()
               );
               if (var10.portalPos == null || !var10.portalPos.equals(var6)) {
                  var10.portalPos = var6.method_10062();
                  var10.ticksTrying = 0;
                  var10.bestDistSq = Double.MAX_VALUE;
                  var10.noProgressTicks = 0;
               }

               var10.ticksTrying++;
               class_243 var11 = class_243.method_24955(var6);
               double var12 = var0.method_19538().method_1025(var11);
               if (var12 + 0.15 < var10.bestDistSq) {
                  var10.bestDistSq = var12;
                  var10.noProgressTicks = 0;
               } else {
                  var10.noProgressTicks++;
               }

               if (var12 <= 100.0 && var10.ticksTrying % 4 == 0) {
                  var0.stop();
                  var0.method_5942().method_6337(var11.field_1352, var11.field_1351, var11.field_1350, 1.25);
               }

               if (var12 <= 25.0 && var10.noProgressTicks >= 12) {
                  class_243 var14 = var11.method_1020(var0.method_19538());
                  double var15 = Math.hypot(var14.field_1352, var14.field_1350);
                  if (var15 > 0.15) {
                     double var17 = 0.24;
                     double var19 = var11.field_1351 > var0.method_23318() + 0.35 && var0.method_24828() ? 0.42 : var0.method_18798().field_1351;
                     var0.method_18800(var14.field_1352 / var15 * var17, var19, var14.field_1350 / var15 * var17);
                     var0.field_6037 = true;
                  }
               }

               boolean var22 = var12 <= 6.76
                  || var12 <= 49.0 && var10.noProgressTicks >= 44
                  || var12 <= 144.0 && var10.ticksTrying >= 120 && var10.noProgressTicks >= 55;
               if (var22) {
                  PORTAL_ASSIST.remove(var0.method_5667());
                  var0.stop();
                  var0.method_5942().method_6340();
                  teleportThroughMethod.invoke(null, var0, var1, var7, var4, var8);
               }
            } catch (Throwable var21) {
            }
         }
      }
   }

   public static boolean canBedsWork(class_3218 var0) {
      return var0 != null && var0.method_8597().comp_648();
   }

   public static boolean isNightOrThunder(class_3218 var0) {
      if (var0 == null) {
         return false;
      }

      long var1 = var0.method_8532() % 24000L;
      return var1 >= 12000L || var0.method_8546();
   }

   public static void requestSleep(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && !var0.погиб() && !var0.вОбмороке()) {
         if (!canBedsWork(var1)) {
            if (var0.method_6113()) {
               cancelSleep(var0);
            }

            AddonSpeech.speakExact(
               var0, "Тут спать нельзя, кровать сразу взорвется! Давай вернемся в обычный мир!", "страх", 16, null, var2 != null ? var2.method_33571() : null
            );
         } else {
            long var3 = var1.method_8532() % 24000L;
            if (!isNightOrThunder(var1) && var3 < 11800L) {
               AddonSpeech.speakExact(
                  var0, "Сейчас же день на дворе! Спать можно вечером, ночью или в грозу!", "вопрос", 8, null, var2 != null ? var2.method_33571() : null
               );
            } else if (var0.method_6113()) {
               AddonSpeech.speakExact(var0, "Я уже сладко сплю в кроватке!", "радость", 7, null, var2 != null ? var2.method_33571() : null);
            } else {
               class_2338 var5 = findPreferredFreeBedHead(var0, var1, var0.method_24515(), var2 != null ? var2.method_24515() : var0.method_24515(), 48, var2);
               if (var5 == null) {
                  AddonSpeech.speakExact(
                     var0,
                     "Рядом не вижу свободной кровати! Поставь кровать поблизости, и я сразу лягу!",
                     "вопрос",
                     12,
                     null,
                     var2 != null ? var2.method_33571() : null
                  );
               } else {
                  startSleepSession(var0, var1, var5, var2, true);
               }
            }
         }
      }
   }

   private static void startSleepSession(BoryaEntity var0, class_3218 var1, class_2338 var2, class_3222 var3, boolean var4) {
      if (canBedsWork(var1)) {
         NO_BED_WAITING.remove(var0.method_5667());
         NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.method_5667());
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         ElytraFlightHelper.forceLandIfFlying(var0);
         AddonBoryaState.stopOrder(var0);
         var0.flip("ходить за мной", false);
         if (var4 && var3 != null && !var3.method_6113()) {
            BoryaFollowHelper.onClearedStayMode(var0);
         }

         if (var0.method_5765()) {
            var0.method_5848();
         }

         if (var0.tasks() != null && var0.tasks().current() != null) {
            try {
               var0.tasks().прервать(var0, "пора спать");
            } catch (Throwable var7) {
            }
         }

         var0.method_5980(null);
         var0.stop();
         var0.method_5942().method_6340();
         BoryaPortalAndSleepHelper.SleepSession var5 = new BoryaPortalAndSleepHelper.SleepSession();
         var5.bedHeadPos = var2.method_10062();
         var5.dimension = var1.method_27983();
         var5.requesterId = var3 != null ? var3.method_5667() : null;
         var5.approachTicks = 0;
         var5.sleepingNow = false;
         var5.startedTick = var1.method_8510();
         var5.wakeGraceTicks = 0;
         SLEEP_SESSIONS.put(var0.method_5667(), var5);
         AddonBoryaState.setStatus(var0, "Идёт к кровати", class_1802.field_8789);
         if (var4) {
            class_243 var6 = CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var2)
               ? class_243.method_24953(var2)
               : (var3 != null ? var3.method_33571() : null);
            AddonSpeech.speakExact(var0, "Ура, спать! Бегу к кроватке, спокойной ночи!", "радость", 2, null, var6);
         }
      }
   }

   private static boolean hasAnySleepingPlayer(class_3218 var0) {
      for (class_3222 var2 : var0.method_18456()) {
         if (var2 != null && var2.method_5805() && var2.method_6113()) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasMultipleLiveBoryasNear(class_3218 var0, BoryaEntity var1, double var2) {
      for (BoryaEntity var5 : CoreBugFixHooks.getLiveBoryasInLevel(var0)) {
         if (var5 != var1 && var5.method_5805() && !var5.method_31481() && !var5.погиб() && var5.method_5858(var1) <= var2) {
            return true;
         }
      }

      return false;
   }

   private static boolean hasImmediateSleepThreat(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      } else {
         class_1309 var1 = var0.method_5968();
         if (var1 != null && var1.method_5805() && !var1.method_31481()) {
            return !(var0.method_5858(var1) > 100.0) && !(Math.abs(var1.method_23318() - var0.method_23318()) > 3.5) ? var0.method_6057(var1) : false;
         } else {
            return false;
         }
      }
   }

   private static void tickSleep(BoryaEntity var0, class_3218 var1) {
      long var2 = var1.method_8510();
      BoryaPortalAndSleepHelper.SleepSession var4 = SLEEP_SESSIONS.get(var0.method_5667());
      if (var4 == null) {
         if (!canBedsWork(var1)) {
            NO_BED_WAITING.remove(var0.method_5667());
            if (var0.method_6113()) {
               cancelSleep(var0);
            }
         } else {
            boolean var16 = hasAnySleepingPlayer(var1);
            if (!isNightOrThunder(var1) && !var16) {
               NO_BED_WAITING.remove(var0.method_5667());
               if (var0.method_6113()) {
                  cancelSleep(var0);
               }
            } else if (var0.method_6113()) {
               if (var0.switched("ходить за мной") || BoryaFollowHelper.isExplicitFollow(var0) || AddonBoryaState.hasAnyOrder(var0)) {
                  cancelSleep(var0);
               }

               NO_BED_WAITING.remove(var0.method_5667());
            } else {
               boolean var19 = var0.свояШахта() != null && var0.свояШахта().вПоходе();
               if (!var19
                  && !var0.method_5765()
                  && !hasImmediateSleepThreat(var0)
                  && !BoryaPetHelper.isAnyPetSessionActive(var0)
                  && !PortalAndDimensionHelper.isEnteringPortal(var0)) {
                  class_3222 var21 = var16 ? findNearbySleepingPlayer(var1, var0, 64.0) : null;
                  if (var21 != null) {
                     MANUAL_WAKE_COOLDOWN.remove(var0.method_5667());
                  } else {
                     Long var23 = MANUAL_WAKE_COOLDOWN.get(var0.method_5667());
                     if (var23 != null) {
                        if (var2 < var23) {
                           return;
                        }

                        MANUAL_WAKE_COOLDOWN.remove(var0.method_5667());
                     }
                  }

                  if (var21 != null) {
                     if (BoryaCampHelper.isActive(var0)) {
                        BoryaCampHelper.cancel(var0);
                     }

                     if (var0.method_5968() != null && !hasImmediateSleepThreat(var0)) {
                        var0.method_5980(null);
                     }

                     Long var25 = NO_BED_WAITING.get(var0.method_5667());
                     if (var25 != null && var2 < var25) {
                        var0.stop();
                        var0.method_5942().method_6340();
                     } else {
                        class_2338 var27 = findPreferredFreeBedHead(var0, var1, var0.method_24515(), var21.method_24515(), 48, var21);
                        if (var27 != null) {
                           NO_BED_WAITING.remove(var0.method_5667());
                           startSleepSession(var0, var1, var27, var21, true);
                        } else {
                           NO_BED_WAITING.put(var0.method_5667(), var2 + 40L);
                           var0.stop();
                           var0.method_5942().method_6340();
                           long var10 = var1.method_8532() / 24000L;
                           Long var28 = NO_BED_LAST_SPOKEN_DAY.get(var0.method_5667());
                           if (var28 == null || var28 != var10) {
                              NO_BED_LAST_SPOKEN_DAY.put(var0.method_5667(), var10);
                              AddonSpeech.speakExact(
                                 var0,
                                 "Ой, мне свободной кровати не хватило! Поставь ещё одну кровать рядом, и я сразу лягу!",
                                 "грусть",
                                 12,
                                 null,
                                 var21.method_33571()
                              );
                           }
                        }
                     }
                  } else {
                     boolean var24 = var0.tasks() != null && var0.tasks().current() instanceof Sleep;
                     long var26 = var1.method_8532() % 24000L;
                     boolean var11 = (var26 >= 12541L || var1.method_8546())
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
                        NO_BED_WAITING.remove(var0.method_5667());
                        NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.method_5667());
                     } else {
                        Long var12 = NATIVE_SLEEP_SCAN_COOLDOWN.get(var0.method_5667());
                        if (var12 != null && var2 < var12) {
                           return;
                        }

                        int var13 = var24 ? 36 : 22;
                        class_2338 var14 = findPreferredFreeBedHead(var0, var1, var0.method_24515(), var0.method_24515(), var13, null);
                        if (var14 != null) {
                           NATIVE_SLEEP_SCAN_COOLDOWN.remove(var0.method_5667());
                           startSleepSession(var0, var1, var14, null, false);
                        } else {
                           NATIVE_SLEEP_SCAN_COOLDOWN.put(var0.method_5667(), var2 + (var24 ? 40L : 80L));
                        }
                     }
                  }
               } else {
                  NO_BED_WAITING.remove(var0.method_5667());
               }
            }
         }
      } else if (!canBedsWork(var1) || !isNightOrThunder(var1) && !hasAnySleepingPlayer(var1) || !var1.method_27983().equals(var4.dimension)) {
         cancelSleep(var0);
      } else if (!var1.method_8477(var4.bedHeadPos)) {
         cancelSleep(var0);
      } else {
         class_2680 var5 = var1.method_8320(var4.bedHeadPos);
         if (!(var5.method_26204() instanceof class_2244) || var5.method_11654(class_2244.field_9967) != class_2742.field_12560) {
            cancelSleep(var0);
         } else if (var4.sleepingNow) {
            AddonBoryaState.setStatus(var0, "Спит", class_1802.field_8789);
            if (var0.method_6113()) {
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
                  class_3222 var7 = var4.requesterId != null ? var1.method_8503().method_3760().method_14602(var4.requesterId) : null;
                  class_2338 var8 = findPreferredFreeBedHead(var0, var1, var0.method_24515(), var4.bedHeadPos, 28, var7);
                  if (var8 == null) {
                     cancelSleep(var0);
                     if (hasAnySleepingPlayer(var1)) {
                        NO_BED_WAITING.put(var0.method_5667(), var2 + 40L);
                     }

                     return;
                  }

                  var4.bedHeadPos = var8.method_10062();
                  var4.approachTicks = 0;
               }
            }

            class_243 var17 = class_243.method_24953(var4.bedHeadPos);
            boolean var20 = var4.approachTicks >= 40 && CoreBugFixHooks.canReachBedCloseFallback(var0, var1, var4.bedHeadPos);
            if (CoreBugFixHooks.canPhysicallyEnterBed(var0, var1, var4.bedHeadPos) || var20) {
               tryLieDownOrRedirect(var0, var1, var4, var2);
            } else if (var4.approachTicks > 340) {
               class_2338 var22 = var4.bedHeadPos;
               boolean var9 = CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var22);
               if (var22 != null && var0.method_24515().method_10262(var22) > 25.0) {
                  AddonBoryaState.markBlockUnreachable(var0, var22);
               }

               cancelSleep(var0);
               if (hasAnySleepingPlayer(var1)) {
                  NO_BED_WAITING.put(var0.method_5667(), var2 + 80L);
               } else {
                  NATIVE_SLEEP_SCAN_COOLDOWN.put(var0.method_5667(), var2 + 120L);
               }

               AddonSpeech.speakExact(var0, "Не могу пробраться к кровати, что-то мешает на пути!", "грусть", 12, null, var9 ? var17 : null);
            } else if (var4.approachTicks % 8 == 1) {
               CoreBugFixHooks.navigateToBedCleanly(var0, var1, var4.bedHeadPos, 1.15);
               if (CoreBugFixHooks.hasLineOfSightToBlock(var0, var1, var4.bedHeadPos)) {
                  var0.method_5988().method_6230(var17.field_1352, var17.field_1351, var17.field_1350, 20.0F, 20.0F);
               }
            }
         }
      }
   }

   private static void tryLieDownOrRedirect(BoryaEntity var0, class_3218 var1, BoryaPortalAndSleepHelper.SleepSession var2, long var3) {
      Set var5 = collectBlockedBedHeads(var0, var1);
      if (!isBedHeadAvailable(var1, var2.bedHeadPos, var5)) {
         class_3222 var6 = var2.requesterId != null ? var1.method_8503().method_3760().method_14602(var2.requesterId) : null;
         class_2338 var7 = findPreferredFreeBedHead(var0, var1, var0.method_24515(), var2.bedHeadPos, 28, var6);
         if (var7 != null) {
            var2.bedHeadPos = var7.method_10062();
            var2.approachTicks = 0;
         } else {
            cancelSleep(var0);
            if (hasAnySleepingPlayer(var1)) {
               NO_BED_WAITING.put(var0.method_5667(), var3 + 10L);
            }
         }
      } else {
         lieDownOnBed(var0, var1, var2, var3);
      }
   }

   private static void lieDownOnBed(BoryaEntity var0, class_3218 var1, BoryaPortalAndSleepHelper.SleepSession var2, long var3) {
      var0.method_5660(false);
      var0.stop();
      var0.method_5942().method_6340();
      var0.method_18799(class_243.field_1353);
      var0.method_18403(var2.bedHeadPos);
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

      AddonBoryaState.setStatus(var0, "Спит", class_1802.field_8789);
      var1.method_8396(null, var2.bedHeadPos, class_3417.field_14741, class_3419.field_15254, 0.55F, 1.0F);
   }

   private static class_2338 resolveBedHeadPos(class_3218 var0, class_2338 var1) {
      if (var0 != null && var1 != null && var0.method_8477(var1)) {
         class_2680 var2 = var0.method_8320(var1);
         if (!(var2.method_26204() instanceof class_2244)) {
            return null;
         }

         if (var2.method_11654(class_2244.field_9967) == class_2742.field_12560) {
            return var1.method_10062();
         }

         class_2350 var3 = (class_2350)var2.method_11654(class_2244.field_11177);
         class_2338 var4 = var1.method_10093(var3);
         if (var0.method_8477(var4)) {
            class_2680 var5 = var0.method_8320(var4);
            if (var5.method_26204() instanceof class_2244 && var5.method_11654(class_2244.field_9967) == class_2742.field_12560) {
               return var4.method_10062();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private static Set<class_2338> collectBlockedBedHeads(BoryaEntity var0, class_3218 var1) {
      HashSet var2 = new HashSet();
      UUID var3 = var0 != null ? var0.method_5667() : null;

      for (class_3222 var5 : var1.method_18456()) {
         if (var5 != null && var5.method_5805() && var5.method_6113()) {
            class_2338 var6 = (class_2338)var5.method_18398().orElse(null);
            class_2338 var7 = resolveBedHeadPos(var1, var6);
            if (var7 != null) {
               var2.add(var7);
            } else if (var6 != null) {
               var2.add(var6.method_10062());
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
         } else if (!var13.equals(var3) && var1.method_27983().equals(var15.dimension)) {
            class_1297 var8 = var1.method_14190(var13);
            if (var8 instanceof BoryaEntity var9 && var9.method_5805() && !var9.method_31481() && !var9.погиб()) {
               var2.add(var15.bedHeadPos);
            } else if (var8 == null) {
               var10.remove();
            }
         }
      }

      for (BoryaEntity var14 : CoreBugFixHooks.getLiveBoryasInLevel(var1)) {
         if (var14 != var0 && var14.method_5805() && !var14.method_31481() && var14.method_6113()) {
            class_2338 var16 = (class_2338)var14.method_18398().orElse(null);
            class_2338 var17 = resolveBedHeadPos(var1, var16);
            if (var17 != null) {
               var2.add(var17);
            }
         }
      }

      return var2;
   }

   private static Set<class_2338> collectOtherBoryaHomeBeds(BoryaEntity var0, class_3218 var1) {
      HashSet var2 = new HashSet();

      for (BoryaEntity var4 : CoreBugFixHooks.getLiveBoryasInLevel(var1)) {
         if (var4 != var0 && var4.method_5805() && !var4.method_31481() && !var4.погиб()) {
            try {
               if (var4.кровать() != null) {
                  class_2338 var5 = var4.кровать().где();
                  class_2338 var6 = resolveBedHeadPos(var1, var5);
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

   private static boolean isBedHeadAvailable(class_3218 var0, class_2338 var1, Set<class_2338> var2) {
      if (var1 == null || !var0.method_8477(var1)) {
         return false;
      }

      if (var2 != null && var2.contains(var1)) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1);
      return var3.method_26204() instanceof class_2244 && var3.method_11654(class_2244.field_9967) == class_2742.field_12560
         ? !Boolean.TRUE.equals(var3.method_11654(class_2244.field_9968))
         : false;
   }

   private static class_2338 findPreferredFreeBedHead(BoryaEntity var0, class_3218 var1, class_2338 var2, class_2338 var3, int var4, class_3222 var5) {
      Set var6 = collectBlockedBedHeads(var0, var1);
      if (var5 != null && var5.method_6113()) {
         class_2338 var7 = (class_2338)var5.method_18398().orElse(null);
         class_2338 var8 = resolveBedHeadPos(var1, var7);
         if (var8 != null) {
            var6.add(var8);
         }
      }

      if (var0 != null && var0.кровать() != null) {
         try {
            class_2338 var10 = var0.кровать().где();
            class_2338 var12 = resolveBedHeadPos(var1, var10);
            if (var12 != null
               && var12.method_10262(var3) <= 1296.0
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

   private static class_3222 findNearbySleepingPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      double var4 = var2 * var2;
      class_3222 var6 = null;
      double var7 = var4;
      class_3222 var9 = null;
      double var10 = var4;
      UUID var12 = BoryaMultiplayerHelper.getOwnerUuid(var1);
      boolean var13 = true;
      if (var12 != null && var0.method_8503() != null) {
         class_3222 var14 = var0.method_8503().method_3760().method_14602(var12);
         if (var14 != null && var14.method_5805() && var14.method_51469().method_27983().equals(class_1937.field_25179) && !var14.method_6113()) {
            var13 = false;
         }
      }

      for (class_3222 var15 : var0.method_18456()) {
         if (var15 != null && var15.method_5805() && var15.method_6113()) {
            double var16 = var15.method_5858(var1);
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

   private static class_2338 findNearestFreeBedHead(
      BoryaEntity var0, class_3218 var1, class_2338 var2, class_2338 var3, int var4, Set<class_2338> var5, Set<class_2338> var6
   ) {
      class_2338 var7 = null;
      double var8 = Double.MAX_VALUE;
      int var10 = var2.method_10263() - var4;
      int var11 = var2.method_10263() + var4;
      int var12 = var2.method_10264() - 8;
      int var13 = var2.method_10264() + 8;
      int var14 = var2.method_10260() - var4;
      int var15 = var2.method_10260() + var4;
      int var16 = var10 >> 4;
      int var17 = var11 >> 4;
      int var18 = var14 >> 4;
      int var19 = var15 >> 4;
      class_3215 var20 = var1.method_14178();

      for (int var21 = var16; var21 <= var17; var21++) {
         for (int var22 = var18; var22 <= var19; var22++) {
            class_2818 var23 = var20.method_21730(var21, var22);
            if (var23 != null) {
               Map var24 = var23.method_12214();
               if (!var24.isEmpty()) {
                  for (class_2586 var26 : var24.values()) {
                     if (var26 instanceof class_2587 && !var26.method_11015()) {
                        class_2338 var27 = var26.method_11016();
                        int var28 = var27.method_10263();
                        int var29 = var27.method_10264();
                        int var30 = var27.method_10260();
                        if (var28 >= var10 && var28 <= var11 && var29 >= var12 && var29 <= var13 && var30 >= var14 && var30 <= var15) {
                           class_2680 var31 = var26.method_11010();
                           if (var31.method_26204() instanceof class_2244
                              && var31.method_11654(class_2244.field_9967) == class_2742.field_12560
                              && !Boolean.TRUE.equals(var31.method_11654(class_2244.field_9968))
                              && (var5 == null || !var5.contains(var27))
                              && (var0 == null || !AddonBoryaState.isBlockUnreachable(var0, var27))) {
                              double var32 = var27.method_10262(var2) * 0.6 + var27.method_10262(var3) * 0.4;
                              if (var6 != null && var6.contains(var27)) {
                                 var32 += 400.0;
                              }

                              if (var32 < var8) {
                                 var8 = var32;
                                 var7 = var27.method_10062();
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

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке()) {
         long var2 = var1.method_8510();
         UUID var4 = var0.method_5667();
         if (var2 >= NEXT_LOC_SNAPSHOT_TICK.getOrDefault(var4, 0L)) {
            NEXT_LOC_SNAPSHOT_TICK.put(var4, var2 + 40L);
            UUID var5 = BoryaMultiplayerHelper.getOwnerUuid(var0);
            UUID var6 = var5 != null ? var5 : SINGLEPLAYER_FALLBACK_KEY;
            LAST_KNOWN_BORYA_LOC.put(
               var6,
               new BoryaPortalAndSleepHelper.StrandedBoryaSnapshot(var4, var1.method_27983(), var0.method_31476().field_9181, var0.method_31476().field_9180)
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
      final class_5321<class_1937> srcDim;
      final int chunkX;
      final int chunkZ;
      final boolean forcedByUs;
      final String mode;
      int ticksRemaining;

      PendingChunkRecall(UUID var1, UUID var2, class_5321<class_1937> var3, int var4, int var5, boolean var6, String var7) {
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
      class_2338 portalPos;
      int ticksTrying;
      double bestDistSq = Double.MAX_VALUE;
      int noProgressTicks;
   }

   private static final class SleepSession {
      class_2338 bedHeadPos;
      class_5321<class_1937> dimension;
      UUID requesterId;
      int approachTicks;
      boolean sleepingNow;
      long startedTick;
      int wakeGraceTicks;
   }

   private static final class StrandedBoryaSnapshot {
      final UUID boryaUuid;
      final class_5321<class_1937> dim;
      final int chunkX;
      final int chunkZ;

      StrandedBoryaSnapshot(UUID var1, class_5321<class_1937> var2, int var3, int var4) {
         this.boryaUuid = var1;
         this.dim = var2;
         this.chunkX = var3;
         this.chunkZ = var4;
      }
   }
}
