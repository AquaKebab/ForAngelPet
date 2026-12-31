package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.minecart.Minecart;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart.Type;

public final class BoryaVehicleHelper {
   private static final long CART_COOLDOWN_TICKS = 100L;
   private static final long PENDING_TIMEOUT_TICKS = 160L;
   private static final ThreadLocal<Boolean> INTENTIONAL_CART_BOARD = ThreadLocal.withInitial(() -> Boolean.FALSE);
   private static final Map<UUID, Long> CART_NO_REBOARD_UNTIL = new ConcurrentHashMap<>();
   private static final Map<UUID, UUID> MANUAL_DECLINED_PLAYER_CART = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaVehicleHelper.PendingCart> PENDING_CARTS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaVehicleHelper.CartRideState> RIDE_STATES = new ConcurrentHashMap<>();

   private BoryaVehicleHelper() {
   }

   public static void clearAll() {
      CART_NO_REBOARD_UNTIL.clear();
      MANUAL_DECLINED_PLAYER_CART.clear();
      PENDING_CARTS.clear();
      RIDE_STATES.clear();
   }

   public static boolean isIntentionalCartBoard() {
      return Boolean.TRUE.equals(INTENTIONAL_CART_BOARD.get());
   }

   public static boolean isCartCooldownActive(BoryaEntity var0) {
      if (var0 != null && var0.level() instanceof ServerLevel var1) {
         Long var3 = CART_NO_REBOARD_UNTIL.get(var0.getUUID());
         return var3 != null && var1.getGameTime() < var3;
      } else {
         return false;
      }
   }

   public static boolean isRidingMinecart(BoryaEntity var0) {
      return var0 != null && var0.isPassenger() && var0.getVehicle() instanceof AbstractMinecart;
   }

   public static boolean isPendingMinecart(BoryaEntity var0) {
      return var0 != null && PENDING_CARTS.containsKey(var0.getUUID());
   }

   public static void cancelPendingCart(BoryaEntity var0) {
      if (var0 != null) {
         PENDING_CARTS.remove(var0.getUUID());
      }
   }

   public static boolean hasNearbyFreeMinecart(BoryaEntity var0, ServerPlayer var1, ServerLevel var2) {
      return findBestFreeMinecart(var0, var1, var2, 14.0) != null;
   }

   private static boolean hasBoardVerb(String var0) {
      return var0.contains("сяд")
         || var0.contains("сад")
         || var0.contains("залез")
         || var0.contains("в вагонетк")
         || var0.contains("поехал")
         || var0.contains("катай");
   }

   private static boolean hasExitVerb(String var0) {
      return var0.contains("вылез")
         || var0.contains("выйд")
         || var0.contains("слез")
         || var0.contains("выход")
         || var0.contains("выпрыг")
         || var0.contains("вылезай");
   }

   private static boolean isNegatedCartBoard(String var0) {
      return var0.contains("не сад") || var0.contains("не сяд") || var0.contains("не лез") || var0.contains("не залез");
   }

   public static boolean isMinecartChatCommand(String var0) {
      if (var0 == null || var0.isBlank() || !var0.contains("вагонетк")) {
         return false;
      } else {
         return isNegatedCartBoard(var0) ? false : hasBoardVerb(var0) || hasExitVerb(var0);
      }
   }

   public static boolean isPlainExitChatCommand(String var0) {
      return var0 != null && !var0.isBlank() && hasExitVerb(var0) && !var0.contains("лодк");
   }

   public static boolean tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null && !var2.isBlank()) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 28.0);
         if (var3 != null && !BoryaCombatHelper.isUnavailable(var3)) {
            boolean var4 = var2.contains("вагонетк");
            boolean var5 = hasExitVerb(var2);
            boolean var6 = hasBoardVerb(var2) && !isNegatedCartBoard(var2);
            if (var4) {
               if (var5) {
                  return requestDismountMinecart(var3, var0, var1);
               } else {
                  return var6 ? requestBoardMinecart(var3, var0, var1) : false;
               }
            } else {
               return isRidingMinecart(var3) && var5 && !var2.contains("лодк") ? requestDismountMinecart(var3, var0, var1) : false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean toggleMinecartCommand(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else {
         return isRidingMinecart(var0) ? requestDismountMinecart(var0, var1, var2) : requestBoardMinecart(var0, var1, var2);
      }
   }

   public static boolean requestBoardMinecart(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (BoryaCombatHelper.isUnavailable(var0)) {
         return false;
      }

      if (isRidingMinecart(var0)) {
         AddonSpeech.speakExact(var0, "Я уже в вагонетке! Толкай или включай рельсы!", "радость", 9, null, var2.getEyePosition());
         return true;
      }

      Minecart var3 = findBestFreeMinecart(var0, var2, var1, 18.0);
      if (var3 == null) {
         AddonSpeech.speakExact(
            var0, "Рядом нет свободной вагонетки! Поставь обычную вагонетку на рельсы, и я сразу сяду!", "вопрос", 8, null, var2.getEyePosition()
         );
         return true;
      }

      if (var0.isPassenger()) {
         if (var0.getVehicle() instanceof Boat) {
            BoryaSmartBrain.requestDismountBoat(var0, var1, null);
         } else {
            var0.stopRiding();
         }
      }

      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      BoryaSmartBrain.cancelPendingBoat(var0);
      PortalAndDimensionHelper.interruptCompetingTasks(var0);
      PortalAndDimensionHelper.markPlayerCommandPriority(var0, var1.getGameTime(), 180L);
      CART_NO_REBOARD_UNTIL.remove(var0.getUUID());
      MANUAL_DECLINED_PLAYER_CART.remove(var0.getUUID());
      if (var0.distanceToSqr(var3) <= 9.0 && boardCartNow(var0, var1, var3, var2, false)) {
         AddonSpeech.speakExact(var0, "Запрыгнул в вагонетку! Погнали кататься!", "радость", 9, null, var2.getEyePosition());
         return true;
      } else {
         BoryaVehicleHelper.PendingCart var4 = new BoryaVehicleHelper.PendingCart();
         var4.cartUuid = var3.getUUID();
         var4.playerUuid = var2.getUUID();
         var4.untilTick = var1.getGameTime() + 160L;
         var4.autoBoard = false;
         PENDING_CARTS.put(var0.getUUID(), var4);
         var0.stop();
         var0.getNavigation().moveTo(var3, 1.22);
         AddonSpeech.speakExact(var0, "Бегу садиться в вагонетку!", "радость", 9, null, var2.getEyePosition());
         return true;
      }
   }

   public static boolean requestDismountMinecart(BoryaEntity var0, ServerLevel var1, ServerPlayer var2) {
      if (var0 != null && var1 != null) {
         BoryaVehicleHelper.PendingCart var3 = PENDING_CARTS.remove(var0.getUUID());
         RIDE_STATES.remove(var0.getUUID());
         CART_NO_REBOARD_UNTIL.put(var0.getUUID(), var1.getGameTime() + 100L);
         if (var2 != null && var2.isPassenger() && var2.getVehicle() instanceof AbstractMinecart var4) {
            MANUAL_DECLINED_PLAYER_CART.put(var0.getUUID(), var4.getUUID());
         }

         if (isRidingMinecart(var0)) {
            Entity var7 = var0.getVehicle();
            var0.stopRiding();
            if (var7 != null) {
               Vec3 var8 = var0.position().subtract(var7.position());
               Vec3 var6 = new Vec3(var8.x, 0.0, var8.z);
               if (var6.lengthSqr() > 0.01) {
                  var6 = var6.normalize().scale(0.35);
                  var0.setDeltaMovement(var6.x, 0.15, var6.z);
               }
            }

            if (var2 != null) {
               AddonSpeech.speakExact(var0, "Вылез из вагонетки! Отлично прокатились!", "радость", 9, null, var2.getEyePosition());
            }

            return true;
         } else if (var3 != null) {
            var0.stop();
            var0.getNavigation().stop();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void prepareTickInVehicle(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var0.isPassenger()) {
         Entity var2 = var0.getVehicle();
         if (var2 instanceof Boat || var2 instanceof AbstractMinecart) {
            try {
               var0.stop();
            } catch (Throwable var5) {
            }

            var0.getNavigation().stop();
            if (var0.isSwimming()) {
               var0.setSwimming(false);
            }

            if (var0.getTarget() != null) {
               var0.setTarget(null);
            }

            try {
               AddonBoryaState.Data var3 = AddonBoryaState.of(var0);
               if (var3 != null) {
                  var3.activeMineAimPos = null;
                  var3.activeMineAimState = null;
                  var3.pendingBreakPos = null;
                  var3.pendingBreakState = null;
               }
            } catch (Throwable var4) {
            }

            BoryaSocialChatHelper.cancelForBorya(var0);
            BoryaCoopSocialHelper.cancelPlayAndGiftForBorya(var0);
            if (!var0.isUsingItem()) {
               var0.swinging = false;
               var0.swingTime = 0;
               var0.attackAnim = 0.0F;
               var0.oAttackAnim = 0.0F;
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, ServerLevel var1) {
      if (var0 != null && var1 != null) {
         if (!var0.isAlive()) {
            PENDING_CARTS.remove(var0.getUUID());
            RIDE_STATES.remove(var0.getUUID());
            MANUAL_DECLINED_PLAYER_CART.remove(var0.getUUID());
         } else {
            long var2 = var1.getGameTime();
            if (var0.isPassenger()) {
               Entity var6 = var0.getVehicle();
               if (var6 instanceof Boat var7) {
                  var0.stop();
                  alignBodyWithVehicle(var0, var7.getYRot());
                  tickBoatAliveHead(var0, var1, var7, var2);
               } else if (var6 instanceof AbstractMinecart var5) {
                  var0.stop();
                  tickInsideMinecart(var0, var1, var5, var2);
               }
            } else {
               RIDE_STATES.remove(var0.getUUID());
               BoryaVehicleHelper.PendingCart var4 = PENDING_CARTS.get(var0.getUUID());
               if (var4 != null) {
                  tickPendingCart(var0, var1, var4, var2);
               } else {
                  if (var2 % 15L == 0L && !isCartCooldownActive(var0)) {
                     tryAutoJoinPlayerMinecart(var0, var1, var2);
                  }
               }
            }
         }
      }
   }

   private static void tickInsideMinecart(BoryaEntity var0, ServerLevel var1, AbstractMinecart var2, long var3) {
      BoryaVehicleHelper.CartRideState var5 = RIDE_STATES.computeIfAbsent(var0.getUUID(), var4 -> {
         BoryaVehicleHelper.CartRideState var5x = new BoryaVehicleHelper.CartRideState();
         var5x.cartUuid = var2.getUUID();
         var5x.boardTick = var3;
         var5x.lastYaw = var0.yBodyRot;
         var5x.hasLastYaw = true;
         return var5x;
      });
      Vec3 var6 = var2.getDeltaMovement();
      float var7 = var5.hasLastYaw ? var5.lastYaw : var0.yBodyRot;
      if (var6.horizontalDistanceSqr() > 0.0025) {
         var7 = (float)(Mth.atan2(var6.z, var6.x) * (180.0 / Math.PI)) - 90.0F;
         var5.lastYaw = var7;
         var5.hasLastYaw = true;
      } else {
         Float var8 = computeRailAlignedYaw(var1, var2, var7);
         if (var8 != null) {
            var7 = var8;
            var5.lastYaw = var7;
            var5.hasLastYaw = true;
         }
      }

      alignBodyWithVehicle(var0, var7);
      if (var6.horizontalDistanceSqr() < 0.01 && var3 % 8L == 0L) {
         for (Creeper var9 : var1.getEntitiesOfClass(Creeper.class, var0.getBoundingBox().inflate(4.5), LivingEntity::isAlive)) {
            if (var9.getSwellDir() > 0) {
               requestDismountMinecart(var0, var1, null);
               return;
            }
         }
      }

      if (var5.autoBoard && var3 - var5.boardTick > 40L) {
         ServerPlayer var13 = var5.playerUuid != null && var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var5.playerUuid) : null;
         boolean var14 = var13 != null
            && var13.isAlive()
            && var13.level() == var1
            && var13.isPassenger()
            && var13.getVehicle() instanceof AbstractMinecart;
         if (!var14) {
            var5.playerDismountedTicks++;
            boolean var10 = var6.horizontalDistanceSqr() < 0.003;
            boolean var11 = var13 == null || !var13.isAlive() || var13.level() != var1 || var0.distanceToSqr(var13) <= 144.0;
            if (var5.playerDismountedTicks >= 25 && var10 && var11) {
               requestDismountMinecart(var0, var1, null);
            }
         } else {
            var5.playerDismountedTicks = 0;
         }
      }
   }

   private static Float computeRailAlignedYaw(ServerLevel var0, AbstractMinecart var1, float var2) {
      BlockPos var3 = var1.blockPosition();
      BlockState var4 = var0.getBlockState(var3);
      BaseRailBlock var5;
      if (var4.getBlock() instanceof BaseRailBlock var6) {
         var5 = var6;
      } else {
         var4 = var0.getBlockState(var3.below());
         if (!(var4.getBlock() instanceof BaseRailBlock var12)) {
            return null;
         }

         var5 = var12;
      }

      RailShape var11 = (RailShape)var4.getValue(var5.getShapeProperty());
      float var13;
      float var14;
      switch (var11) {
         case NORTH_SOUTH:
         case ASCENDING_NORTH:
         case ASCENDING_SOUTH:
            var13 = 0.0F;
            var14 = 180.0F;
            break;
         case EAST_WEST:
         case ASCENDING_EAST:
         case ASCENDING_WEST:
            var13 = 90.0F;
            var14 = -90.0F;
            break;
         case NORTH_EAST:
         case SOUTH_WEST:
            var13 = -45.0F;
            var14 = 135.0F;
            break;
         case NORTH_WEST:
         case SOUTH_EAST:
            var13 = 45.0F;
            var14 = -135.0F;
            break;
         default:
            return null;
      }

      float var9 = Math.abs(Mth.wrapDegrees(var13 - var2));
      float var10 = Math.abs(Mth.wrapDegrees(var14 - var2));
      return var9 <= var10 ? var13 : var14;
   }

   private static void tickBoatAliveHead(BoryaEntity var0, ServerLevel var1, Boat var2, long var3) {
      Vec3 var5 = var0.getEyePosition();
      Vec3 var6 = null;
      long var7 = var3 % 140L;
      if (var7 < 75L) {
         for (Entity var10 : var2.getPassengers()) {
            if (var10 instanceof ServerPlayer var11 && var11.isAlive() && !var11.isSpectator()) {
               var6 = var11.getEyePosition();
               break;
            }
         }

         if (var6 == null) {
            ServerPlayer var22 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 10.0);
            if (var22 != null && var22.isAlive()) {
               var6 = var22.getEyePosition();
            }
         }
      }

      float var23;
      float var24;
      if (var6 != null) {
         double var25 = var6.x - var5.x;
         double var13 = var6.y - var5.y;
         double var15 = var6.z - var5.z;
         double var17 = Math.hypot(var25, var15);
         float var19 = (float)(Mth.atan2(var15, var25) * (180.0 / Math.PI)) - 90.0F;
         float var20 = Mth.clamp(Mth.wrapDegrees(var19 - var0.yBodyRot), -62.0F, 62.0F);
         var23 = var0.yBodyRot + var20;
         var24 = Mth.clamp((float)(-(Mth.atan2(var13, Math.max(0.1, var17)) * (180.0 / Math.PI))), -12.0F, 10.0F);
      } else {
         float var26 = (float)(Math.sin(var3 * 0.045) * 34.0);
         var23 = var0.yBodyRot + var26;
         var24 = (float)(Math.cos(var3 * 0.032) * 4.5) - 1.5F;
         double var12 = Math.toRadians(var23 + 90.0F);
         var6 = var5.add(Math.cos(var12) * 6.0, -Math.sin(Math.toRadians(var24)) * 6.0, Math.sin(var12) * 6.0);
      }

      float var27 = Mth.rotLerp(0.18F, var0.yHeadRot, var23);
      float var28 = Mth.clamp(Mth.lerp(0.2F, var0.getXRot(), var24), -15.0F, 12.0F);
      var0.yHeadRot = var27;
      var0.setXRot(var28);

      try {
         var0.getLookControl().setLookAt(var6.x, var6.y, var6.z, 18.0F, 18.0F);
         if (var0.eyes() instanceof EyesPitchAccessor var14) {
            var14.boryaaddon$forceHeadPitch(var28);
         }

         if (var3 % 6L == 0L && var0.eyes() != null) {
            var0.eyes().смотреть(var6, false);
         }
      } catch (Throwable var21) {
      }
   }

   private static void alignBodyWithVehicle(BoryaEntity var0, float var1) {
      float var2 = Mth.rotLerp(0.24F, var0.yBodyRot, var1);
      var0.yBodyRot = var2;
      var0.setYRot(var2);
      float var3 = Mth.wrapDegrees(var0.yHeadRot - var2);
      if (Math.abs(var3) > 65.0F) {
         var0.yHeadRot = var2 + Mth.clamp(var3, -65.0F, 65.0F);
      }

      float var4 = Mth.clamp(Mth.lerp(0.32F, var0.getXRot(), 0.0F), -15.0F, 12.0F);
      var0.setXRot(var4);
      var0.xRotO = var4;

      try {
         if (var0.eyes() instanceof EyesPitchAccessor var6) {
            var6.boryaaddon$forceHeadPitch(var4);
         }
      } catch (Throwable var7) {
      }

      if (!var0.isUsingItem()) {
         var0.swinging = false;
         var0.swingTime = 0;
         var0.attackAnim = 0.0F;
         var0.oAttackAnim = 0.0F;
      }
   }

   private static void tickPendingCart(BoryaEntity var0, ServerLevel var1, BoryaVehicleHelper.PendingCart var2, long var3) {
      if (var3 <= var2.untilTick && !BoryaCombatHelper.isUnavailable(var0)) {
         if (var1.getEntity(var2.cartUuid) instanceof Minecart var6 && var6.isAlive() && var6.getPassengers().isEmpty()) {
            ServerPlayer var7 = var2.playerUuid != null && var1.getServer() != null ? var1.getServer().getPlayerList().getPlayer(var2.playerUuid) : null;
            double var8 = var0.distanceToSqr(var6);
            if (var8 <= 6.25) {
               PENDING_CARTS.remove(var0.getUUID());
               if (boardCartNow(var0, var1, var6, var7, var2.autoBoard) && var7 != null) {
                  AddonSpeech.speakExact(
                     var0, var2.autoBoard ? "Я тоже в вагонетке, поехали!" : "Сел в вагонетку! Можно ехать!", "радость", 9, null, var7.getEyePosition()
                  );
               }
            } else {
               if (var3 % 6L == 0L) {
                  var0.getNavigation().moveTo(var6, 1.24);
               }
            }
         } else {
            PENDING_CARTS.remove(var0.getUUID());
         }
      } else {
         PENDING_CARTS.remove(var0.getUUID());
      }
   }

   private static void tryAutoJoinPlayerMinecart(BoryaEntity var0, ServerLevel var1, long var2) {
      if (!BoryaCombatHelper.isUnavailable(var0)
         && !BoryaFollowHelper.isStayMode(var0)
         && !var0.вПутиДомой()
         && !BoryaOrderController.hasActivePlayerOrder(var0)
         && !ElytraFlightHelper.isFlying(var0)
         && !BoryaSmartBrain.hasPendingBoatBoard(var0)
         && !BoryaPetHelper.isAnyPetSessionActive(var0)
         && !CreeperRepairHelper.isRepairing(var0)
         && !BoryaCookingHelper.isCookingActive(var0)
         && !BoryaSmartChestHelper.isActive(var0)
         && !BoryaFriendAnimHelper.isActive(var0)
         && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)
         && !PortalAndDimensionHelper.isEnteringPortal(var0)
         && (var0.getTarget() == null || !var0.getTarget().isAlive())) {
         ServerPlayer var4 = null;
         double var5 = 144.0;

         for (ServerPlayer var8 : var1.players()) {
            if (var8 != null
               && var8.isAlive()
               && !var8.isSpectator()
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var8)
               && var8.isPassenger()
               && var8.getVehicle() instanceof AbstractMinecart) {
               double var9 = var8.distanceToSqr(var0);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         if (var4 == null) {
            MANUAL_DECLINED_PLAYER_CART.remove(var0.getUUID());
         } else {
            UUID var11 = MANUAL_DECLINED_PLAYER_CART.get(var0.getUUID());
            if (var11 == null || var4.getVehicle() == null || !var11.equals(var4.getVehicle().getUUID())) {
               Minecart var12 = findBestFreeMinecart(var0, var4, var1, 9.0);
               if (var12 != null) {
                  BoryaVehicleHelper.PendingCart var13 = new BoryaVehicleHelper.PendingCart();
                  var13.cartUuid = var12.getUUID();
                  var13.playerUuid = var4.getUUID();
                  var13.untilTick = var2 + 100L;
                  var13.autoBoard = true;
                  PENDING_CARTS.put(var0.getUUID(), var13);
                  var0.getNavigation().moveTo(var12, 1.24);
               }
            }
         }
      }
   }

   private static boolean boardCartNow(BoryaEntity var0, ServerLevel var1, Minecart var2, ServerPlayer var3, boolean var4) {
      if (var0 != null && var2 != null && var2.isAlive() && var2.getPassengers().isEmpty()) {
         var0.stop();
         if (var0.tasks() != null && var0.tasks().current() != null) {
            try {
               var0.tasks().прервать(var0, "вагонетка");
            } catch (Throwable var11) {
            }
         }

         INTENTIONAL_CART_BOARD.set(Boolean.TRUE);

         boolean var5;
         try {
            var5 = var0.startRiding(var2, true);
         } finally {
            INTENTIONAL_CART_BOARD.set(Boolean.FALSE);
         }

         if (var5) {
            BoryaVehicleHelper.CartRideState var6 = new BoryaVehicleHelper.CartRideState();
            var6.cartUuid = var2.getUUID();
            var6.playerUuid = var3 != null ? var3.getUUID() : null;
            var6.autoBoard = var4;
            var6.boardTick = var1.getGameTime();
            Float var7 = computeRailAlignedYaw(var1, var2, var0.yBodyRot);
            var6.lastYaw = var7 != null ? var7 : var0.yBodyRot;
            var6.hasLastYaw = true;
            RIDE_STATES.put(var0.getUUID(), var6);
            alignBodyWithVehicle(var0, var6.lastYaw);
            var1.playSound(null, var2.blockPosition(), SoundEvents.MINECART_INSIDE, SoundSource.PLAYERS, 0.45F, 1.15F);
         }

         return var5;
      } else {
         return false;
      }
   }

   private static Minecart findBestFreeMinecart(BoryaEntity var0, ServerPlayer var1, ServerLevel var2, double var3) {
      if (var0 != null && var2 != null) {
         List var5 = var2.getEntitiesOfClass(
            Minecart.class,
            var0.getBoundingBox().inflate(var3),
            var0x -> var0x != null && var0x.isAlive() && var0x.getPassengers().isEmpty() && var0x.getMinecartType() == Type.RIDEABLE
         );
         Minecart var6 = null;
         double var7 = Double.MAX_VALUE;

         for (Minecart var10 : var5) {
            double var11 = var0.distanceToSqr(var10);
            double var13 = var1 != null ? var1.distanceToSqr(var10) : var11;
            double var15 = var11 * 0.65 + var13 * 0.35;
            if (var15 < var7) {
               var7 = var15;
               var6 = var10;
            }
         }

         return var6;
      } else {
         return null;
      }
   }

   private static final class CartRideState {
      UUID cartUuid;
      UUID playerUuid;
      boolean autoBoard;
      long boardTick;
      int playerDismountedTicks;
      float lastYaw;
      boolean hasLastYaw;
   }

   private static final class PendingCart {
      UUID cartUuid;
      UUID playerUuid;
      long untilTick;
      boolean autoBoard;
   }
}
