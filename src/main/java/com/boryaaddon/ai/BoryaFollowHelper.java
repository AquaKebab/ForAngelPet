package com.boryaaddon.ai;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.BlockPos.MutableBlockPos;

public final class BoryaFollowHelper {
   private static final Set<UUID> EXPLICIT_FOLLOW = ConcurrentHashMap.newKeySet();
   private static final Set<UUID> RESET_FOLLOW_REST = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, BoryaFollowHelper.FollowWatch> FOLLOW_WATCH = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> INTENTIONAL_SWIM_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_PARKOUR_HOP_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_WATER_PLAN_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> ICE_LAND_BRAKE_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> NEXT_SEA_GRUMBLE_TICK = new ConcurrentHashMap<>();
   private static final Map<BlockPos, Long> OPENED_IRON_DOORS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaFollowHelper.ComeHereHold> COME_HERE_HOLDS = new ConcurrentHashMap<>();
   private static final String[] COME_HERE_HOLD_LINES = new String[]{
      "Понял, спешу к тебе!", "Иду-иду! Уже бегу вставать туда!", "Уже рядом, бегу!", "Есть! Сейчас подойду и встану тут!"
   };
   private static final String[] SEA_SWIM_GRUMBLE_LINES = new String[]{
      "Брр, холодная вода! Ни мостика, ни льдинки рядом — приходится плыть!",
      "Фу, я же кот, я воду терпеть не могу! Зачем ты в это море полез?!",
      "Вся шерсть насквозь мокрая... плыву уже, плыву!",
      "Ох, лапы сводит! Не люблю плавать, но тебя одного не брошу!",
      "Мяу, мокро и холодно! Давай поскорее на сушу!"
   };

   public static boolean isIntentionalSwimActive(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = INTENTIONAL_SWIM_UNTIL.get(var0.getUUID());
      return var3 != null && var1 <= var3;
   }

   public static boolean isParkourHopActive(BoryaEntity var0, long var1) {
      if (var0 == null) {
         return false;
      }

      Long var3 = NEXT_PARKOUR_HOP_TICK.get(var0.getUUID());
      return var3 != null && var1 <= var3 + 6L;
   }

   private BoryaFollowHelper() {
   }

   public static void clearAll() {
      EXPLICIT_FOLLOW.clear();
      RESET_FOLLOW_REST.clear();
      FOLLOW_WATCH.clear();
      INTENTIONAL_SWIM_UNTIL.clear();
      NEXT_PARKOUR_HOP_TICK.clear();
      NEXT_WATER_PLAN_TICK.clear();
      ICE_LAND_BRAKE_UNTIL.clear();
      NEXT_SEA_GRUMBLE_TICK.clear();
      OPENED_IRON_DOORS.clear();
      COME_HERE_HOLDS.clear();
   }

   public static void onBoryaRemoved(UUID var0) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0);
         RESET_FOLLOW_REST.remove(var0);
         FOLLOW_WATCH.remove(var0);
         INTENTIONAL_SWIM_UNTIL.remove(var0);
         NEXT_PARKOUR_HOP_TICK.remove(var0);
         NEXT_WATER_PLAN_TICK.remove(var0);
         ICE_LAND_BRAKE_UNTIL.remove(var0);
         NEXT_SEA_GRUMBLE_TICK.remove(var0);
         COME_HERE_HOLDS.remove(var0);
      }
   }

   public static boolean consumeFollowRestReset(BoryaEntity var0) {
      return var0 != null && RESET_FOLLOW_REST.remove(var0.getUUID());
   }

   public static boolean isStayMode(BoryaEntity var0) {
      return var0 != null && BoryaSmartBrain.isExplicitStayMode(var0);
   }

   public static boolean isExplicitFollow(BoryaEntity var0) {
      return var0 != null && EXPLICIT_FOLLOW.contains(var0.getUUID());
   }

   private static boolean isFollowTask(Task var0) {
      return var0 != null && ("Follow".equals(var0.getClass().getSimpleName()) || "ходить за мной".equals(var0.name()));
   }

   public static boolean isFollowingPlayer(BoryaEntity var0) {
      if (var0 != null && !isStayMode(var0)) {
         if (EXPLICIT_FOLLOW.contains(var0.getUUID())) {
            return true;
         } else {
            return var0.switched("ходить за мной") ? true : var0.tasks() != null && isFollowTask(var0.tasks().current());
         }
      } else {
         return false;
      }
   }

   public static void onFollowStarted(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmartBrain.setExplicitStayMode(var0, false);
         EXPLICIT_FOLLOW.add(var0.getUUID());
         RESET_FOLLOW_REST.add(var0.getUUID());
         FOLLOW_WATCH.remove(var0.getUUID());
         var0.flip("ходить за мной", true);
      }
   }

   public static void startFollowReliably(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         PortalAndDimensionHelper.suppressPortalForSameDimFollow(var0, var1.getGameTime(), 240L);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         cancelComeHereHold(var0);
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         if (var0.isNoGravity() && !ElytraFlightHelper.isFlying(var0)) {
            var0.setNoGravity(false);
         }

         if (var0.getTarget() != null && var0.distanceToSqr(var0.getTarget()) > 25.0) {
            var0.setTarget(null);
         }

         if (var0.tasks() != null && var0.tasks().current() != null) {
            String var4 = var0.tasks().current().getClass().getSimpleName();
            if (!"Fight".equals(var4) && !"Foe".equals(var4) && !"Faint".equals(var4) && !"Fallen".equals(var4)) {
               try {
                  var0.tasks().прервать(var0, "иди за мной");
               } catch (Throwable var8) {
               }
            }
         }

         onFollowStarted(var0);

         try {
            var0.stop();
         } catch (Throwable var7) {
         }

         try {
            var0.getNavigation().stop();
            PortalAndDimensionHelper.stepOutOfPortalToward(var0, var1, var2.position());
            var0.sendTo(var2.blockPosition());
            var0.getNavigation().moveTo(var2, 1.22);
         } catch (Throwable var6) {
         }

         if (var3) {
            String[] var9 = new String[]{
               "Есть! Бегу прямо за тобой, не отстану!",
               "Понял, иду следом!",
               "Погнали! Я прямо за спиной!",
               "Уже бегу к тебе, напарник!",
               "За тобой хоть на край света!"
            };
            AddonSpeech.speakExact(var0, var9[var1.getRandom().nextInt(var9.length)], "радость", 9, null, var2.getEyePosition());
         }
      }
   }

   public static void onClearedStayMode(BoryaEntity var0) {
      if (var0 != null) {
         BoryaSmartBrain.setExplicitStayMode(var0, false);
      }
   }

   public static void onSentHome(BoryaEntity var0) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0.getUUID());
         FOLLOW_WATCH.remove(var0.getUUID());
         COME_HERE_HOLDS.remove(var0.getUUID());
         BoryaSmartBrain.setExplicitStayMode(var0, false);
      }
   }

   public static void stopFollowing(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, boolean var3) {
      if (var0 != null) {
         EXPLICIT_FOLLOW.remove(var0.getUUID());
         FOLLOW_WATCH.remove(var0.getUUID());
         COME_HERE_HOLDS.remove(var0.getUUID());
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PiglinBarterHelper.stopBarter(var0, null, false);
         DragonFightHelper.stopManualFocus(var0);
         ElytraFlightHelper.forceLandIfFlying(var0);
         BoryaSmartBrain.setExplicitStayMode(var0, true);
         var0.flip("ходить за мной", false);

         try {
            if (var0.запасБлоков() != null) {
               var0.запасБлоков().отпустил();
            }
         } catch (Throwable var9) {
         }

         if (var0.tasks() != null && isFollowTask(var0.tasks().current())) {
            try {
               var0.tasks().прервать(var0, "не ходи за мной");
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

         if (var3 && var2 != null) {
            String[] var4 = new String[]{
               "Хорошо, остаюсь здесь! Займусь пока своими делами.",
               "Понял, не бегу за тобой — подожду тут!",
               "Ладно, побуду на месте. Если что — позови!",
               "Договорились, я тут передохну пока.",
               "Окей, никуда за тобой не иду, я на подхвате!"
            };
            int var5 = var1 != null ? var1.getRandom().nextInt(var4.length) : 0;
            AddonSpeech.speakExact(var0, var4[var5], "спокойно", 3, null, var2.getEyePosition());
         }
      }
   }

   public static void restoreFollowBeforeTasks(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1 && var0.isAlive()) {
         if (!isComeHereHoldActive(var0)) {
            if (!isStayMode(var0) && !var0.вПутиДомой()) {
               if (EXPLICIT_FOLLOW.contains(var0.getUUID()) && !var0.switched("ходить за мной")) {
                  if (CoreBugFixHooks.isPhase8ExclusiveActive(var0)
                     || AddonBoryaState.hasAnyOrder(var0)
                     || BoryaOrderController.isExclusiveAddonMovementActive(var0)
                     || var0.getTarget() != null) {
                     return;
                  }

                  String var3 = var0.tasks() != null && var0.tasks().current() != null ? var0.tasks().current().getClass().getSimpleName() : "";
                  if ("Fight".equals(var3) || "Foe".equals(var3) || "Faint".equals(var3) || "Fallen".equals(var3)) {
                     return;
                  }

                  var0.flip("ходить за мной", true);
                  RESET_FOLLOW_REST.add(var0.getUUID());
               }
            } else {
               EXPLICIT_FOLLOW.remove(var0.getUUID());
               if (var0.switched("ходить за мной")) {
                  var0.flip("ходить за мной", false);
               }
            }
         }
      }
   }

   public static boolean isStopFollowChatCommand(String var0) {
      if (var0 == null || var0.isBlank()) {
         return false;
      } else {
         return var0.contains("не стой")
            ? false
            : var0.contains("не иди за мной")
               || var0.contains("не ходи за мной")
               || var0.contains("хватит ходить за мной")
               || var0.contains("отстань")
               || var0.contains("стой тут")
               || var0.contains("жди тут")
               || var0.contains("останься тут")
               || var0.equals("стой")
               || var0.equals("боря стой");
      }
   }

   public static boolean isStartFollowChatCommand(String var0) {
      if (var0 == null || var0.isBlank() || isStopFollowChatCommand(var0)) {
         return false;
      } else {
         return var0.contains("не ")
            ? false
            : var0.contains("иди за мной")
               || var0.contains("ходи за мной")
               || var0.contains("следуй за мной")
               || var0.contains("пошли со мной")
               || var0.contains("пойдём со мной")
               || var0.contains("пойдем со мной")
               || var0.equals("за мной")
               || var0.endsWith(" за мной");
      }
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 == null || var1 == null) {
         return false;
      }

      if (isStopFollowChatCommand(var2)) {
         BoryaEntity var4 = BoryaCookingHelper.findNearestBorya(var0, var1, 32.0);
         if (var4 != null && !BoryaCombatHelper.isUnavailable(var4)) {
            stopFollowing(var4, var0, var1, true);
            return true;
         } else {
            return false;
         }
      } else if (isStartFollowChatCommand(var2)) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 48.0);
         if (var3 != null && !var3.погиб() && !var3.вОбмороке()) {
            startFollowReliably(var3, var0, var1, true);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         long var2 = var1.getGameTime();
         if (!OPENED_IRON_DOORS.isEmpty() && var2 % 10L == 0L) {
            tickCloseOpenedIronDoors(var1, var2);
         }

         UUID var4 = var0.getUUID();
         if (!var0.isAlive()) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
         } else if (var0.вПутиДомой()) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
            BoryaSmartBrain.setExplicitStayMode(var0, false);
         } else if (isStayMode(var0)) {
            EXPLICIT_FOLLOW.remove(var4);
            FOLLOW_WATCH.remove(var4);
            if (var0.switched("ходить за мной")) {
               var0.flip("ходить за мной", false);
            }

            if (var0.tasks() != null && isFollowTask(var0.tasks().current())) {
               try {
                  var0.tasks().прервать(var0, "не ходи за мной");
               } catch (Throwable var26) {
               }

               try {
                  var0.stop();
               } catch (Throwable var25) {
               }

               try {
                  var0.getNavigation().stop();
               } catch (Throwable var24) {
               }
            }
         } else if (isComeHereHoldActive(var0)) {
            FOLLOW_WATCH.remove(var4);
         } else {
            if (EXPLICIT_FOLLOW.contains(var4)
               && !var0.switched("ходить за мной")
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.isSleeping()
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
               var0.flip("ходить за мной", true);
            }

            if (isFollowingPlayer(var0)
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.isSleeping()
               && !var0.isPassenger()
               && !ElytraFlightHelper.isFlying(var0)
               && var0.getTarget() == null
               && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
               && !AddonBoryaState.hasAnyOrder(var0)
               && !BoryaOrderController.isExclusiveAddonMovementActive(var0)) {
               if (var2 % 5L != 0L) {
                  Long var28 = ICE_LAND_BRAKE_UNTIL.get(var4);
                  if (var28 != null) {
                     if (var2 > var28) {
                        ICE_LAND_BRAKE_UNTIL.remove(var4);
                     } else if (var0.onGround() && !var0.isInWater()) {
                        Vec3 var29 = var0.getDeltaMovement();
                        if (var29.x * var29.x + var29.z * var29.z > 0.01) {
                           var0.setDeltaMovement(var29.x * 0.45, var29.y, var29.z * 0.45);
                           var0.hurtMarked = true;
                        }

                        ICE_LAND_BRAKE_UNTIL.remove(var4);
                     }
                  }
               } else {
                  ServerPlayer var5 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 128.0);
                  if (var5 != null && var5.isAlive() && !var5.isSpectator()) {
                     double var6 = var0.distanceToSqr(var5);
                     if (var6 <= 22.0) {
                        FOLLOW_WATCH.remove(var4);
                     } else {
                        openNearbyIronDoorForPassage(var0, var1, var2);
                        BoryaFollowHelper.FollowWatch var8 = FOLLOW_WATCH.computeIfAbsent(var4, var1x -> {
                           BoryaFollowHelper.FollowWatch var2x = new BoryaFollowHelper.FollowWatch();
                           var2x.lastX = var0.getX();
                           var2x.lastY = var0.getY();
                           var2x.lastZ = var0.getZ();
                           return var2x;
                        });
                        assistRiverCrossing(var0, var1, var5, var2, var8);
                        assistDryParkourGap(var0, var1, var5, var2, var8);
                        double var9 = (var0.getX() - var8.lastX) * (var0.getX() - var8.lastX)
                           + (var0.getY() - var8.lastY) * (var0.getY() - var8.lastY)
                           + (var0.getZ() - var8.lastZ) * (var0.getZ() - var8.lastZ);
                        if (var9 >= 0.16) {
                           var8.lastX = var0.getX();
                           var8.lastY = var0.getY();
                           var8.lastZ = var0.getZ();
                           var8.stillTicks = 0;
                        } else {
                           var8.stillTicks += 5;
                        }

                        int var11 = !var1.canSeeSky(var0.blockPosition().above()) ? 10 : 15;
                        boolean var12 = var0.getNavigation().isDone() && var6 > 25.0 && var8.stillTicks >= 10;
                        if ((var8.stillTicks >= var11 || var12) && var2 - var8.lastNudgeTick >= 15L) {
                           var8.lastNudgeTick = var2;
                           var8.stillTicks = 0;
                           RESET_FOLLOW_REST.add(var4);

                           try {
                              var0.stop();
                              var0.getNavigation().stop();
                              boolean var13 = false;
                              if (var6 > 225.0) {
                                 double var14 = var5.getX() - var0.getX();
                                 double var16 = var5.getZ() - var0.getZ();
                                 double var18 = Math.hypot(var14, var16);
                                 if (var18 > 1.0) {
                                    double var20 = Math.min(12.0, var18 - 2.0);
                                    BlockPos var22 = BlockPos.containing(
                                       var0.getX() + var14 / var18 * var20, var0.getY(), var0.getZ() + var16 / var18 * var20
                                    );
                                    BlockPos var23 = BoryaBugfixes281Helper.findSafeWaypoint(var1, var22);
                                    if (var23 != null) {
                                       var13 = var0.getNavigation()
                                          .moveTo(var23.getX() + 0.5, var23.getY(), var23.getZ() + 0.5, 1.24);
                                       if (!var13) {
                                          var13 = var0.sendTo(var23);
                                       }
                                    }
                                 }
                              }

                              if (!var13 && !var0.sendTo(var5.blockPosition())) {
                                 var0.getNavigation().moveTo(var5, 1.24);
                              }
                           } catch (Throwable var27) {
                           }
                        }
                     }
                  } else {
                     FOLLOW_WATCH.remove(var4);
                  }
               }
            } else {
               FOLLOW_WATCH.remove(var4);
            }
         }
      }
   }

   private static void assistRiverCrossing(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3, BoryaFollowHelper.FollowWatch var5) {
      double var6 = var2.getX() - var0.getX();
      double var8 = var2.getZ() - var0.getZ();
      double var10 = Math.hypot(var6, var8);
      if (!(var10 < 3.5) && !(var10 > 60.0)) {
         boolean var12 = var0.isInWater();
         boolean var13 = var2.isInWater();
         boolean var14 = var12;
         double var15 = var6 / var10;
         double var17 = var8 / var10;
         int var19 = -1;
         if (!var14) {
            int var20 = (int)Math.min(10.0, Math.ceil(var10));
            MutableBlockPos var21 = new MutableBlockPos();

            for (int var22 = 1; var22 <= var20; var22++) {
               int var23 = (int)Math.floor(var0.getX() + var15 * var22);
               int var24 = (int)Math.floor(var0.getZ() + var17 * var22);
               int var25 = (int)Math.floor(var0.getY());
               var21.set(var23, var25, var24);
               boolean var26 = var1.isLoaded(var21) && var1.getFluidState(var21).is(FluidTags.WATER);
               if (!var26) {
                  var21.set(var23, var25 - 1, var24);
                  var26 = var1.isLoaded(var21) && var1.getFluidState(var21).is(FluidTags.WATER);
               }

               if (var26) {
                  var14 = true;
                  var19 = var22;
                  break;
               }
            }
         }

         if (var14) {
            if (!var12 && !var13) {
               try {
                  INTENTIONAL_SWIM_UNTIL.remove(var0.getUUID());
                  var0.вплавь(false);
                  var0.вплавьДо(0L);
               } catch (Throwable var31) {
               }

               int var32 = (int)Math.ceil(var10 * 2.5 + 16.0);
               Path var34 = var0.getNavigation().getPath();
               if (isDryPathReachingNear(var1, var34, var2.blockPosition(), 16.0) && var34.getNodeCount() <= var32) {
                  return;
               }

               UUID var35 = var0.getUUID();
               boolean var38 = var3 >= NEXT_WATER_PLAN_TICK.getOrDefault(var35, 0L);
               BlockPos var40 = null;
               if (var38) {
                  NEXT_WATER_PLAN_TICK.put(var35, var3 + 20L);
                  Path var42 = var0.getNavigation().createPath(var2, 1);
                  if (isDryPathReachingNear(var1, var42, var2.blockPosition(), 16.0) && var42.getNodeCount() <= var32) {
                     var0.getNavigation().moveTo(var42, 1.22);
                     return;
                  }

                  var40 = findNearbyBridgeOrDryCrossing(var1, var0, var2, var15, var17, var19 > 0 ? var19 : 3);
                  if (var40 != null && var40.distSqr(var0.blockPosition()) <= 81.0) {
                     Path var45 = var0.getNavigation().createPath(var40, 1);
                     if (isDryPathReachingNear(var1, var45, var40, 9.0)) {
                        var0.getNavigation().moveTo(var45, 1.22);
                        return;
                     }
                  }
               }

               if (trySteppingStoneHop(var0, var1, var2, var3, false)) {
                  if (var5 != null) {
                     var5.stillTicks = 0;
                  }

                  return;
               }

               if (var40 != null) {
                  Path var43 = var0.getNavigation().createPath(var40, 1);
                  if (isDryPathReachingNear(var1, var43, var40, 9.0)) {
                     var0.getNavigation().moveTo(var43, 1.22);
                     return;
                  }
               }

               if (var5 != null && var5.stillTicks < 15) {
                  return;
               }
            }

            if (var12 && !var13 && trySteppingStoneHop(var0, var1, var2, var3, true)) {
               if (var5 != null) {
                  var5.stillTicks = 0;
               }
            } else {
               INTENTIONAL_SWIM_UNTIL.put(var0.getUUID(), var3 + 100L);

               try {
                  var0.вплавь(true);
                  var0.вплавьДо(var3 + 100L);
               } catch (Throwable var30) {
               }

               if (var12) {
                  long var33 = NEXT_SEA_GRUMBLE_TICK.getOrDefault(var0.getUUID(), 0L);
                  if (var3 >= var33 && var10 >= 6.0 && !var0.неДоРазговоров() && (var0.bubble() == null || !var0.bubble().говорит())) {
                     NEXT_SEA_GRUMBLE_TICK.put(var0.getUUID(), var3 + 800L);
                     String var36 = SEA_SWIM_GRUMBLE_LINES[var1.getRandom().nextInt(SEA_SWIM_GRUMBLE_LINES.length)];
                     AddonSpeech.speakExact(var0, var36, "ворчит", 14, null, var2.getEyePosition());
                  }

                  Vec3 var37 = var0.getDeltaMovement();
                  BlockPos var39 = BlockPos.containing(var0.getX() + var15 * 0.85, var0.getY() + 0.15, var0.getZ() + var17 * 0.85);
                  boolean var41 = var1.isLoaded(var39)
                     && !var1.getBlockState(var39).getCollisionShape(var1, var39).isEmpty()
                     && var1.getBlockState(var39.above()).getCollisionShape(var1, var39.above()).isEmpty();
                  double var44 = var41 ? 0.34 : Math.max(var37.y, 0.04);
                  var0.setDeltaMovement(var15 * 0.2, var44, var17 * 0.2);
                  float var27 = (float)(Math.toDegrees(Math.atan2(var17, var15)) - 90.0);
                  float var28 = Mth.wrapDegrees(var27 - var0.yBodyRot);
                  float var29 = Mth.clamp(var28, -35.0F, 35.0F);
                  var0.yBodyRot += var29;
                  if (Math.abs(var0.yBodyRot - var0.yBodyRotO) > 180.0F) {
                     var0.yBodyRotO = var0.yBodyRot - var29;
                  }

                  var0.setYRot(var0.yBodyRot);
                  var0.setYHeadRot(var0.yBodyRot);
                  var0.getLookControl().setLookAt(var2.getX(), var2.getEyeY(), var2.getZ(), 35.0F, 35.0F);
                  var0.hurtMarked = true;
               }
            }
         }
      }
   }

   private static void assistDryParkourGap(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3, BoryaFollowHelper.FollowWatch var5) {
      if (!var0.isInWater() && !var0.isInLava() && var0.onGround() && !var2.isInWater()) {
         UUID var6 = var0.getUUID();
         if (var3 >= NEXT_PARKOUR_HOP_TICK.getOrDefault(var6, 0L)) {
            double var7 = var2.getX() - var0.getX();
            double var9 = var2.getZ() - var0.getZ();
            double var11 = Math.hypot(var7, var9);
            if (!(var11 < 2.2) && !(var11 > 48.0)) {
               double var13 = var7 / var11;
               double var15 = var9 / var11;
               int var17 = var0.blockPosition().getX();
               int var18 = var0.blockPosition().getY();
               int var19 = var0.blockPosition().getZ();
               int var20 = (int)Math.floor(var0.getX() + var13 * 1.15);
               int var21 = (int)Math.floor(var0.getZ() + var15 * 1.15);
               if (var20 != var17 || var21 != var19) {
                  MutableBlockPos var22 = new MutableBlockPos();
                  var22.set(var20, var18 - 1, var21);
                  if (var1.isLoaded(var22) && var1.getBlockState(var22).getCollisionShape(var1, var22).isEmpty() && var1.getFluidState(var22).isEmpty()) {
                     var22.set(var20, var18 - 2, var21);
                     if (var1.isLoaded(var22) && var1.getBlockState(var22).getCollisionShape(var1, var22).isEmpty()) {
                        BlockPos var23 = null;
                        double var24 = Double.MAX_VALUE;
                        MutableBlockPos var26 = new MutableBlockPos();

                        for (int var27 = -4; var27 <= 4; var27++) {
                           for (int var28 = -4; var28 <= 4; var28++) {
                              double var29 = Math.hypot(var27, var28);
                              if (!(var29 < 1.65) && !(var29 > 4.25)) {
                                 double var31 = var17 + var27 + 0.5;
                                 double var33 = var19 + var28 + 0.5;
                                 double var35 = Math.hypot(var2.getX() - var31, var2.getZ() - var33);
                                 if (!(var11 - var35 < 0.75) && !((var27 * var13 + var28 * var15) / var29 < 0.35)) {
                                    for (int var37 = 1; var37 >= -1; var37--) {
                                       int var38 = var18 + var37;
                                       var26.set(var17 + var27, var38 - 1, var19 + var28);
                                       if (var1.isLoaded(var26)
                                          && !var1.getBlockState(var26).getCollisionShape(var1, var26).isEmpty()
                                          && var1.getFluidState(var26).isEmpty()) {
                                          var26.set(var17 + var27, var38, var19 + var28);
                                          if (var1.getBlockState(var26).getCollisionShape(var1, var26).isEmpty() && var1.getFluidState(var26).isEmpty()) {
                                             var26.set(var17 + var27, var38 + 1, var19 + var28);
                                             if (var1.getBlockState(var26).getCollisionShape(var1, var26).isEmpty()) {
                                                if (var35 < var24) {
                                                   var24 = var35;
                                                   var23 = new BlockPos(var17 + var27, var38, var19 + var28);
                                                }
                                                break;
                                             }
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        if (var23 != null) {
                           double var42 = var23.getX() + 0.5;
                           double var43 = var23.getZ() + 0.5;
                           double var44 = var42 - var0.getX();
                           double var45 = var43 - var0.getZ();
                           double var46 = Math.max(0.2, Math.hypot(var44, var45));
                           float var47 = (float)(Math.toDegrees(Math.atan2(var45, var44)) - 90.0);
                           var0.setYRot(var47);
                           var0.setYHeadRot(var47);
                           var0.getNavigation().stop();
                           double var48 = var23.getY() > var18 ? 0.49 : 0.43;
                           double var40 = Math.max(0.24, Math.min(0.45, var46 / 9.6));
                           var0.setDeltaMovement(var44 / var46 * var40, var48, var45 / var46 * var40);
                           var0.hurtMarked = true;
                           var0.fallDistance = 0.0F;
                           NEXT_PARKOUR_HOP_TICK.put(var6, var3 + 12L);
                           ICE_LAND_BRAKE_UNTIL.put(var6, var3 + 18L);
                           if (var5 != null) {
                              var5.stillTicks = 0;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean trySteppingStoneHop(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, long var3, boolean var5) {
      UUID var6 = var0.getUUID();
      if (var3 < NEXT_PARKOUR_HOP_TICK.getOrDefault(var6, 0L)) {
         return true;
      }

      if (!var5 && !var0.onGround()) {
         return false;
      }

      double var7 = Math.hypot(var2.getX() - var0.getX(), var2.getZ() - var0.getZ());
      int var9 = var0.blockPosition().getX();
      int var10 = var0.blockPosition().getY();
      int var11 = var0.blockPosition().getZ();
      int var12 = var5 ? 3 : 4;
      double var13 = var5 ? 0.9 : 1.35;
      double var15 = var5 ? 2.8 : 4.25;
      BlockPos[] var17 = new BlockPos[3];
      double[] var18 = new double[]{Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
      double[] var19 = new double[3];
      MutableBlockPos var20 = new MutableBlockPos();
      MutableBlockPos var21 = new MutableBlockPos();

      for (int var22 = -var12; var22 <= var12; var22++) {
         label218:
         for (int var23 = -var12; var23 <= var12; var23++) {
            double var24 = Math.hypot(var22, var23);
            if (!(var24 < var13) && !(var24 > var15)) {
               int var26 = 1;

               boolean var31;
               BlockState var32;
               double var37;
               while (true) {
                  if (var26 < -1) {
                     continue label218;
                  }

                  int var27 = var9 + var22;
                  int var28 = var10 + var26;
                  int var29 = var11 + var23;
                  var20.set(var27, var28, var29);
                  if (var1.isLoaded(var20) && var1.getFluidState(var20).isEmpty()) {
                     BlockState var30 = var1.getBlockState(var20);
                     var31 = var30.is(Blocks.LILY_PAD);
                     if (var31 || var30.getCollisionShape(var1, var20).isEmpty()) {
                        var21.set(var27, var28 + 1, var29);
                        if (var1.getBlockState(var21).getCollisionShape(var1, var21).isEmpty()) {
                           var21.set(var27, var28 - 1, var29);
                           var32 = var1.getBlockState(var21);
                           if (var31 || !var32.getCollisionShape(var1, var21).isEmpty() && var1.getFluidState(var21).isEmpty()) {
                              double var33 = var27 + 0.5;
                              double var35 = var29 + 0.5;
                              var37 = Math.hypot(var2.getX() - var33, var2.getZ() - var35);
                              double var39 = var7 - var37;
                              if (!(var39 < (var5 ? 0.25 : 0.65))) {
                                 if (var5) {
                                    break;
                                 }

                                 int var41 = (int)Math.floor((var0.getX() + var33) * 0.5);
                                 int var42 = Math.min(var10, var28);
                                 int var43 = (int)Math.floor((var0.getZ() + var35) * 0.5);
                                 var21.set(var41, var42, var43);
                                 boolean var44 = var1.isLoaded(var21) && var1.getFluidState(var21).is(FluidTags.WATER);
                                 if (!var44) {
                                    var21.set(var41, var42 - 1, var43);
                                    var44 = var1.isLoaded(var21) && var1.getFluidState(var21).is(FluidTags.WATER);
                                 }

                                 if (var44) {
                                    break;
                                 }
                              }
                           }
                        }
                     }
                  }

                  var26--;
               }

               boolean var59 = var32.is(Blocks.ICE)
                  || var32.is(Blocks.PACKED_ICE)
                  || var32.is(Blocks.BLUE_ICE)
                  || var32.is(Blocks.SNOW_BLOCK);
               double var60 = var37 - (!var59 && !var31 ? 0.0 : 0.65) + Math.abs(var26) * 0.45;
               if (var60 < var18[2]) {
                  int var62 = var60 < var18[0] ? 0 : (var60 < var18[1] ? 1 : 2);

                  for (int var45 = 2; var45 > var62; var45--) {
                     var18[var45] = var18[var45 - 1];
                     var17[var45] = var17[var45 - 1];
                     var19[var45] = var19[var45 - 1];
                  }

                  var18[var62] = var60;
                  var17[var62] = var20.immutable();
                  var19[var62] = var37;
               }
            }
         }
      }

      BlockPos var47 = null;
      double var48 = Double.MAX_VALUE;

      for (int var25 = 0; var25 < 3; var25++) {
         if (var17[var25] != null) {
            boolean var50 = var19[var25] <= 4.2 || hasContinuationStone(var1, var17[var25], var2, var19[var25]);
            double var51 = var18[var25] - (var50 ? 3.5 : -3.0);
            if (var51 < var48) {
               var48 = var51;
               var47 = var17[var25];
            }
         }
      }

      if (var47 == null) {
         return false;
      }

      double var49 = var47.getX() + 0.5;
      double var52 = var47.getZ() + 0.5;
      double var53 = var49 - var0.getX();
      double var54 = var52 - var0.getZ();
      double var55 = Math.max(0.2, Math.hypot(var53, var54));
      double var56 = var53 / var55;
      double var57 = var54 / var55;
      float var58 = (float)(Math.toDegrees(Math.atan2(var54, var53)) - 90.0);
      var0.setYRot(var58);
      var0.setYHeadRot(var58);
      var0.getNavigation().stop();
      double var40 = !(var47.getY() > var0.getY() + 0.15) && !var5 ? 0.43 : 0.48;
      double var61 = Math.max(0.24, Math.min(0.45, var55 / 10.0));
      var0.setDeltaMovement(var56 * var61, var40, var57 * var61);
      var0.hurtMarked = true;
      var0.fallDistance = 0.0F;
      INTENTIONAL_SWIM_UNTIL.remove(var6);

      try {
         var0.вплавь(false);
         var0.вплавьДо(0L);
      } catch (Throwable var46) {
      }

      NEXT_PARKOUR_HOP_TICK.put(var6, var3 + 12L);
      ICE_LAND_BRAKE_UNTIL.put(var6, var3 + 18L);
      var1.playSound(null, var0.blockPosition(), SoundEvents.CAT_AMBIENT, SoundSource.NEUTRAL, 0.25F, 1.35F);
      return true;
   }

   private static boolean hasContinuationStone(ServerLevel var0, BlockPos var1, ServerPlayer var2, double var3) {
      MutableBlockPos var5 = new MutableBlockPos();

      for (byte var6 = -4; var6 <= 4; var6 += 2) {
         for (byte var7 = -4; var7 <= 4; var7 += 2) {
            if (var6 != 0 || var7 != 0) {
               double var8 = Math.hypot(var2.getX() - (var1.getX() + var6 + 0.5), var2.getZ() - (var1.getZ() + var7 + 0.5));
               if (!(var8 >= var3 - 0.6)) {
                  for (int var10 = 1; var10 >= -1; var10--) {
                     var5.set(var1.getX() + var6, var1.getY() + var10, var1.getZ() + var7);
                     if (var0.isLoaded(var5) && var0.getFluidState(var5).isEmpty()) {
                        BlockState var11 = var0.getBlockState(var5);
                        boolean var12 = var11.is(Blocks.LILY_PAD);
                        if ((var12 || var11.getCollisionShape(var0, var5).isEmpty())
                           && var0.getBlockState(var5.above()).getCollisionShape(var0, var5.above()).isEmpty()
                           && (
                              var12
                                 || !var0.getBlockState(var5.below()).getCollisionShape(var0, var5.below()).isEmpty()
                                    && var0.getFluidState(var5.below()).isEmpty()
                           )) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean isDryPathReachingNear(ServerLevel var0, Path var1, BlockPos var2, double var3) {
      if (var1 != null && var1.getNodeCount() != 0 && var2 != null) {
         Node var5 = var1.getEndNode();
         if (var5 == null) {
            return false;
         }

         double var6 = var5.x + 0.5 - (var2.getX() + 0.5);
         double var8 = var5.y - var2.getY();
         double var10 = var5.z + 0.5 - (var2.getZ() + 0.5);
         if (var6 * var6 + var8 * var8 * 2.0 + var10 * var10 > var3) {
            return false;
         }

         int var12 = var1.getNodeCount();
         MutableBlockPos var13 = new MutableBlockPos();

         for (int var14 = var1.getNextNodeIndex(); var14 < var12; var14++) {
            Node var15 = var1.getNode(var14);
            var13.set(var15.x, var15.y, var15.z);
            if (var0.isLoaded(var13) && var0.getFluidState(var13).is(FluidTags.WATER)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static BlockPos findNearbyBridgeOrDryCrossing(ServerLevel var0, BoryaEntity var1, ServerPlayer var2, double var3, double var5, int var7) {
      double var8 = -var5;
      double var10 = var3;
      double var12 = Math.min(Math.max(var7 + 1.5, 3.0), 10.0);
      double var14 = var1.getX() + var3 * var12;
      double var16 = var1.getZ() + var5 * var12;
      int var18 = var1.blockPosition().getY();
      BlockPos var19 = null;
      double var20 = Double.MAX_VALUE;
      MutableBlockPos var22 = new MutableBlockPos();

      for (byte var23 = 2; var23 <= 16; var23 += 2) {
         for (byte var24 = -1; var24 <= 1; var24 += 2) {
            int var25 = (int)Math.floor(var14 + var8 * (var23 * var24));
            int var26 = (int)Math.floor(var16 + var10 * (var23 * var24));

            for (int var27 = 3; var27 >= -2; var27--) {
               int var28 = var18 + var27;
               var22.set(var25, var28, var26);
               if (var0.isLoaded(var22)
                  && var0.getFluidState(var22).isEmpty()
                  && var0.getBlockState(var22).getCollisionShape(var0, var22).isEmpty()
                  && var0.getBlockState(var22.above()).getCollisionShape(var0, var22.above()).isEmpty()) {
                  BlockPos var29 = var22.below();
                  if (!var0.getBlockState(var29).getCollisionShape(var0, var29).isEmpty() && var0.getFluidState(var29).isEmpty()) {
                     boolean var30 = var0.getFluidState(var29.below()).is(FluidTags.WATER)
                        || var0.getFluidState(var29.north()).is(FluidTags.WATER)
                        || var0.getFluidState(var29.south()).is(FluidTags.WATER)
                        || var0.getFluidState(var29.east()).is(FluidTags.WATER)
                        || var0.getFluidState(var29.west()).is(FluidTags.WATER);
                     double var31 = var23 + (var30 ? -3.0 : 2.0) + Math.abs(var27) * 0.6;
                     if (var31 < var20) {
                        var20 = var31;
                        var19 = var22.immutable();
                     }
                     break;
                  }
               }
            }
         }
      }

      return var19;
   }

   private static void openNearbyIronDoorForPassage(BoryaEntity var0, ServerLevel var1, long var2) {
      BlockPos var4 = var0.blockPosition();
      MutableBlockPos var5 = new MutableBlockPos();

      for (int var6 = -2; var6 <= 2; var6++) {
         for (int var7 = 0; var7 <= 1; var7++) {
            for (int var8 = -2; var8 <= 2; var8++) {
               var5.set(var4.getX() + var6, var4.getY() + var7, var4.getZ() + var8);
               if (var1.isLoaded(var5)) {
                  BlockState var9 = var1.getBlockState(var5);
                  if (var9.is(Blocks.IRON_DOOR)
                     && var9.hasProperty(DoorBlock.OPEN)
                     && !Boolean.TRUE.equals(var9.getValue(DoorBlock.OPEN))) {
                     BlockPos var10 = var5.immutable();
                     var1.setBlock(var10, (BlockState)var9.setValue(DoorBlock.OPEN, true), 10);
                     var1.playSound(null, var10, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.55F, 1.0F);
                     OPENED_IRON_DOORS.put(var10, var2 + 50L);
                  }
               }
            }
         }
      }
   }

   private static void tickCloseOpenedIronDoors(ServerLevel var0, long var1) {
      Iterator var3 = OPENED_IRON_DOORS.entrySet().iterator();

      while (var3.hasNext()) {
         Entry var4 = (Entry)var3.next();
         if (var1 >= (Long)var4.getValue()) {
            BlockPos var5 = (BlockPos)var4.getKey();
            var3.remove();
            if (var0.isLoaded(var5)) {
               BlockState var6 = var0.getBlockState(var5);
               if (var6.is(Blocks.IRON_DOOR)
                  && var6.hasProperty(DoorBlock.OPEN)
                  && Boolean.TRUE.equals(var6.getValue(DoorBlock.OPEN))) {
                  var0.setBlock(var5, (BlockState)var6.setValue(DoorBlock.OPEN, false), 10);
                  var0.playSound(null, var5, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.45F, 1.0F);
               }
            }
         }
      }
   }

   public static boolean isComeHereHoldActive(BoryaEntity var0) {
      return var0 != null && COME_HERE_HOLDS.containsKey(var0.getUUID());
   }

   public static void cancelComeHereHold(BoryaEntity var0) {
      if (var0 != null) {
         COME_HERE_HOLDS.remove(var0.getUUID());
      }
   }

   public static void startComeHereHold(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, BlockPos var3, boolean var4) {
      if (var0 != null && var1 != null && var2 != null && var0.isAlive() && !var0.погиб() && !var0.вОбмороке()) {
         long var5 = var1.getGameTime();
         boolean var7 = isFollowingPlayer(var0);
         BoryaPortalAndSleepHelper.cancelSleep(var0);
         PortalAndDimensionHelper.cancelActiveOrders(var0);
         PortalAndDimensionHelper.suppressPortalForSameDimFollow(var0, var5, 260L);
         PortalAndDimensionHelper.markPlayerCommandPriority(var0, var5, 320L);
         CoreBugFixHooks.cancelAllPhase8Tasks(var0);
         AddonBoryaState.stopOrder(var0);
         GhastAndCommandFixes.clearComeHereSpot(var0);
         GhastAndCommandFixes.clearPausedFollow(var0);
         onClearedStayMode(var0);
         if (var0.isPassenger()) {
            var0.stopRiding();
         }

         if (var0.isNoGravity() && !ElytraFlightHelper.isFlying(var0)) {
            var0.setNoGravity(false);
         }

         if (var0.getTarget() != null && var0.distanceToSqr(var0.getTarget()) > 25.0) {
            var0.setTarget(null);
         }

         var0.flip("ходить за мной", false);
         if (var0.tasks() != null && var0.tasks().current() != null) {
            String var8 = var0.tasks().current().getClass().getSimpleName();
            if (!"Fight".equals(var8) && !"Foe".equals(var8) && !"Faint".equals(var8) && !"Fallen".equals(var8)) {
               try {
                  var0.tasks().прервать(var0, "иди сюда");
               } catch (Throwable var12) {
               }
            }
         }

         try {
            var0.stop();
         } catch (Throwable var11) {
         }

         var0.getNavigation().stop();
         BlockPos var13;
         if (var3 != null) {
            BlockPos var9 = var3.above();
            var13 = isSafeComeHereStandTile(var1, var9) ? var9 : findBestComeHereSpotNear(var1, var9, 2);
            if (var13 == null) {
               var13 = var9;
            }
         } else {
            BlockPos var14 = var2.blockPosition();
            var13 = isSafeComeHereStandTile(var1, var14) ? var14 : findBestComeHereSpotNear(var1, var14, 2);
            if (var13 == null) {
               var13 = var14;
            }
         }

         BoryaFollowHelper.ComeHereHold var15 = new BoryaFollowHelper.ComeHereHold();
         var15.targetPos = var13.immutable();
         var15.callerId = var2.getUUID();
         var15.explicitBlock = var3 != null;
         var15.wasFollowing = var7;
         var15.arrived = false;
         var15.walkUntilTick = var5 + 320L;
         var15.holdUntilTick = 0L;
         var15.nextNavTick = var5;
         var15.nextStepAssistTick = var5 + 4L;
         var15.lastX = var0.getX();
         var15.lastY = var0.getY();
         var15.lastZ = var0.getZ();
         var15.stallTicks = 0;
         COME_HERE_HOLDS.put(var0.getUUID(), var15);
         var0.getNavigation().moveTo(var15.targetPos.getX() + 0.5, var15.targetPos.getY(), var15.targetPos.getZ() + 0.5, 1.24);
         PortalAndDimensionHelper.facePointSmoothly(var0, var3 != null ? Vec3.atCenterOf(var15.targetPos) : var2.getEyePosition());
         BoryaCaveEscapeHelper.scheduleFairCallRescue(var0, var1, var2);
         if (var4) {
            String var10 = var3 != null ? "Бегу вставать на эту точку!" : COME_HERE_HOLD_LINES[var1.getRandom().nextInt(COME_HERE_HOLD_LINES.length)];
            AddonSpeech.speakExact(var0, var10, "радость", 9, null, var2.getEyePosition());
         }
      }
   }

   public static void tickComeHereHold(BoryaEntity var0, ServerLevel var1, long var2) {
      if (var0 != null && var1 != null) {
         UUID var4 = var0.getUUID();
         BoryaFollowHelper.ComeHereHold var5 = COME_HERE_HOLDS.get(var4);
         if (var5 != null) {
            if (var0.isAlive()
               && !var0.погиб()
               && !var0.вОбмороке()
               && !var0.isSleeping()
               && !var0.isPassenger()
               && !ElytraFlightHelper.isFlying(var0)
               && !isStayMode(var0)
               && !var0.вПутиДомой()) {
               if (var0.getTarget() != null && var0.getTarget().isAlive() && var0.distanceToSqr(var0.getTarget()) <= 25.0) {
                  COME_HERE_HOLDS.remove(var4);
               } else {
                  ServerPlayer var6 = null;
                  if (var5.callerId != null && var1.getServer() != null) {
                     ServerPlayer var7 = var1.getServer().getPlayerList().getPlayer(var5.callerId);
                     if (var7 != null && var7.isAlive() && !var7.isSpectator() && var7.level() == var1) {
                        var6 = var7;
                     }
                  }

                  double var40 = var5.targetPos.getX() + 0.5;
                  double var9 = var5.targetPos.getY();
                  double var11 = var5.targetPos.getZ() + 0.5;
                  double var13 = var40 - var0.getX();
                  double var15 = var9 - var0.getY();
                  double var17 = var11 - var0.getZ();
                  double var19 = Math.hypot(var13, var17);
                  if (var5.arrived) {
                     if (var2 > var5.holdUntilTick) {
                        COME_HERE_HOLDS.remove(var4);
                        if (var5.wasFollowing && var6 != null) {
                           onFollowStarted(var0);
                        }
                     } else {
                        if (var5.wasFollowing && var6 != null) {
                           double var41 = var6.distanceToSqr(var40, var9, var11);
                           if (var41 > 42.25) {
                              COME_HERE_HOLDS.remove(var4);
                              startFollowReliably(var0, var1, var6, false);
                              return;
                           }
                        }

                        if (!var0.getNavigation().isDone()) {
                           var0.getNavigation().stop();
                        }

                        if (var0.onGround() && !var0.isInLava() && !var0.isInWater()) {
                           Vec3 var42 = var0.getDeltaMovement();
                           if (var42.x * var42.x + var42.z * var42.z > 0.0025) {
                              var0.setDeltaMovement(var42.x * 0.2, var42.y, var42.z * 0.2);
                              var0.hurtMarked = true;
                           }
                        }

                        if (var6 != null && var2 % 5L == 0L) {
                           PortalAndDimensionHelper.facePointSmoothly(var0, var6.getEyePosition());

                           try {
                              if (var0.eyes() != null) {
                                 var0.eyes().смотреть(var6.getEyePosition(), false);
                              }
                           } catch (Throwable var38) {
                           }
                        }
                     }
                  } else if (var2 > var5.walkUntilTick) {
                     COME_HERE_HOLDS.remove(var4);
                     var0.getNavigation().stop();
                     if (var5.wasFollowing && var6 != null) {
                        onFollowStarted(var0);
                     }
                  } else {
                     double var21 = var5.explicitBlock ? 1.15 : 1.6;
                     if (var19 <= var21 && Math.abs(var15) <= 0.85 && var0.onGround()) {
                        var5.arrived = true;
                        var5.holdUntilTick = var2 + 400L;

                        try {
                           var0.stop();
                        } catch (Throwable var39) {
                        }

                        var0.getNavigation().stop();
                        Vec3 var43 = var0.getDeltaMovement();
                        var0.setDeltaMovement(0.0, var43.y, 0.0);
                        var0.hurtMarked = true;
                        if (var6 != null) {
                           PortalAndDimensionHelper.facePointSmoothly(var0, var6.getEyePosition());
                        }
                     } else {
                        double var23 = (var0.getX() - var5.lastX) * (var0.getX() - var5.lastX)
                           + (var0.getY() - var5.lastY) * (var0.getY() - var5.lastY)
                           + (var0.getZ() - var5.lastZ) * (var0.getZ() - var5.lastZ);
                        if (var23 >= 0.04) {
                           var5.lastX = var0.getX();
                           var5.lastY = var0.getY();
                           var5.lastZ = var0.getZ();
                           var5.stallTicks = 0;
                        } else {
                           var5.stallTicks++;
                        }

                        if (var2 >= var5.nextNavTick || var0.getNavigation().isDone()) {
                           var5.nextNavTick = var2 + 6L;
                           var0.getNavigation().moveTo(var40, var9, var11, 1.24);
                        }

                        boolean var25 = var0.getNavigation().isDone() || var0.horizontalCollision || var5.stallTicks >= 5;
                        if (var25 && var0.onGround() && !var0.isInLava() && var2 >= var5.nextStepAssistTick && var19 <= 12.0 && Math.abs(var15) <= 3.5) {
                           BlockPos var26 = findSafeBridgeStep(var1, var0.blockPosition(), var5.targetPos);
                           if (var26 != null) {
                              double var27 = var26.getX() + 0.5 - var0.getX();
                              double var29 = var26.getZ() + 0.5 - var0.getZ();
                              double var31 = Math.max(0.15, Math.hypot(var27, var29));
                              boolean var33 = var26.getY() > var0.blockPosition().getY();
                              double var34 = var33 ? 0.24 : 0.22;
                              double var36 = var33 ? 0.44 : var0.getDeltaMovement().y;
                              if (var33) {
                                 var0.setOnGround(false);
                                 var0.hasImpulse = true;
                              }

                              var0.setDeltaMovement(var27 / var31 * var34, var36, var29 / var31 * var34);
                              var0.hurtMarked = true;
                              PortalAndDimensionHelper.facePointSmoothly(var0, Vec3.atCenterOf(var26));
                              var5.nextStepAssistTick = var2 + (var33 ? 10L : 5L);
                              var5.stallTicks = 0;
                           }
                        }
                     }
                  }
               }
            } else {
               COME_HERE_HOLDS.remove(var4);
            }
         }
      }
   }

   private static boolean isSafeComeHereStandTile(ServerLevel var0, BlockPos var1) {
      if (var0 == null || var1 == null || !var0.isLoaded(var1)) {
         return false;
      }

      if (var0.getFluidState(var1).isEmpty() && var0.getFluidState(var1.above()).isEmpty() && var0.getFluidState(var1.below()).isEmpty()
         )
       {
         BlockState var2 = var0.getBlockState(var1);
         BlockState var3 = var0.getBlockState(var1.above());
         BlockState var4 = var0.getBlockState(var1.below());
         if (!var2.getCollisionShape(var0, var1).isEmpty() || !var3.getCollisionShape(var0, var1.above()).isEmpty()) {
            return false;
         } else {
            return !var2.is(Blocks.LAVA)
                  && !var2.is(Blocks.FIRE)
                  && !var2.is(Blocks.SOUL_FIRE)
                  && !var2.is(Blocks.CAMPFIRE)
                  && !var2.is(Blocks.SOUL_CAMPFIRE)
                  && !var2.is(Blocks.SWEET_BERRY_BUSH)
                  && !var2.is(Blocks.CACTUS)
                  && !var2.is(Blocks.POWDER_SNOW)
               ? !var4.getCollisionShape(var0, var1.below()).isEmpty()
                  && !var4.is(Blocks.LAVA)
                  && !var4.is(Blocks.MAGMA_BLOCK)
                  && !var4.is(Blocks.FIRE)
                  && !var4.is(Blocks.SOUL_FIRE)
                  && !var4.is(Blocks.CAMPFIRE)
                  && !var4.is(Blocks.SOUL_CAMPFIRE)
                  && !var4.is(Blocks.CACTUS)
               : false;
         }
      } else {
         return false;
      }
   }

   private static BlockPos findBestComeHereSpotNear(ServerLevel var0, BlockPos var1, int var2) {
      BlockPos var3 = null;
      double var4 = Double.MAX_VALUE;

      for (int var6 = 0; var6 <= var2; var6++) {
         for (int var7 = -var6; var7 <= var6; var7++) {
            for (int var8 = -var6; var8 <= var6; var8++) {
               if (var6 <= 0 || Math.abs(var7) == var6 || Math.abs(var8) == var6) {
                  for (int var9 = 0; var9 <= 1; var9++) {
                     int[] var10 = var9 == 0 ? new int[]{0} : new int[]{1, -1};

                     for (int var14 : var10) {
                        BlockPos var15 = var1.offset(var7, var9 * var14, var8);
                        if (isSafeComeHereStandTile(var0, var15)) {
                           double var16 = var15.distSqr(var1);
                           if (var16 < var4) {
                              var4 = var16;
                              var3 = var15;
                           }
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

   private static BlockPos findSafeBridgeStep(ServerLevel var0, BlockPos var1, BlockPos var2) {
      double var3 = var1.distSqr(var2);
      BlockPos var5 = null;
      double var6 = Double.MAX_VALUE;

      for (int var8 = -1; var8 <= 1; var8++) {
         for (int var9 = -1; var9 <= 1; var9++) {
            if (var8 != 0 || var9 != 0) {
               if (var8 != 0 && var9 != 0) {
                  BlockPos var10 = var1.offset(var8, 0, 0);
                  BlockPos var11 = var1.offset(0, 0, var9);
                  boolean var12 = !var0.getBlockState(var10).getCollisionShape(var0, var10).isEmpty();
                  boolean var13 = !var0.getBlockState(var11).getCollisionShape(var0, var11).isEmpty();
                  boolean var14 = var0.getBlockState(var10.below()).getCollisionShape(var0, var10.below()).isEmpty()
                     || var0.getFluidState(var10.below()).is(FluidTags.LAVA);
                  boolean var15 = var0.getBlockState(var11.below()).getCollisionShape(var0, var11.below()).isEmpty()
                     || var0.getFluidState(var11.below()).is(FluidTags.LAVA);
                  if (var12 || var13 || var14 || var15) {
                     continue;
                  }
               }

               for (int var16 = 1; var16 >= -1; var16--) {
                  BlockPos var17 = var1.offset(var8, var16, var9);
                  if (isSafeComeHereStandTile(var0, var17)
                     && (var16 != 1 || var0.getBlockState(var1.above(2)).getCollisionShape(var0, var1.above(2)).isEmpty())) {
                     double var18 = var17.distSqr(var2);
                     if (!(var18 >= var3 - 0.05)) {
                        double var19 = var18 + (var8 != 0 && var9 != 0 ? 0.35 : 0.0);
                        if (var19 < var6) {
                           var6 = var19;
                           var5 = var17;
                        }
                     }
                  }
               }
            }
         }
      }

      return var5;
   }

   private static final class ComeHereHold {
      BlockPos targetPos;
      UUID callerId;
      boolean explicitBlock;
      boolean wasFollowing;
      boolean arrived;
      long walkUntilTick;
      long holdUntilTick;
      long nextNavTick;
      long nextStepAssistTick;
      double lastX;
      double lastY;
      double lastZ;
      int stallTicks;
   }

   private static final class FollowWatch {
      double lastX;
      double lastY;
      double lastZ;
      int stillTicks;
      long lastNudgeTick;
   }
}
