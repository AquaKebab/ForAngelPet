package com.boryaaddon.ai;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1688;
import net.minecraft.class_1690;
import net.minecraft.class_1695;
import net.minecraft.class_2241;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2768;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3532;
import net.minecraft.class_1688.class_1689;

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
      if (var0 != null && var0.method_37908() instanceof class_3218 var1) {
         Long var3 = CART_NO_REBOARD_UNTIL.get(var0.method_5667());
         return var3 != null && var1.method_8510() < var3;
      } else {
         return false;
      }
   }

   public static boolean isRidingMinecart(BoryaEntity var0) {
      return var0 != null && var0.method_5765() && var0.method_5854() instanceof class_1688;
   }

   public static boolean isPendingMinecart(BoryaEntity var0) {
      return var0 != null && PENDING_CARTS.containsKey(var0.method_5667());
   }

   public static void cancelPendingCart(BoryaEntity var0) {
      if (var0 != null) {
         PENDING_CARTS.remove(var0.method_5667());
      }
   }

   public static boolean hasNearbyFreeMinecart(BoryaEntity var0, class_3222 var1, class_3218 var2) {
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

   public static boolean tryHandleChat(class_3218 var0, class_3222 var1, String var2) {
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

   public static boolean toggleMinecartCommand(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      } else {
         return isRidingMinecart(var0) ? requestDismountMinecart(var0, var1, var2) : requestBoardMinecart(var0, var1, var2);
      }
   }

   public static boolean requestBoardMinecart(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 == null || var1 == null || var2 == null) {
         return false;
      }

      if (BoryaCombatHelper.isUnavailable(var0)) {
         return false;
      }

      if (isRidingMinecart(var0)) {
         AddonSpeech.speakExact(var0, "Я уже в вагонетке! Толкай или включай рельсы!", "радость", 9, null, var2.method_33571());
         return true;
      }

      class_1695 var3 = findBestFreeMinecart(var0, var2, var1, 18.0);
      if (var3 == null) {
         AddonSpeech.speakExact(
            var0, "Рядом нет свободной вагонетки! Поставь обычную вагонетку на рельсы, и я сразу сяду!", "вопрос", 8, null, var2.method_33571()
         );
         return true;
      }

      if (var0.method_5765()) {
         if (var0.method_5854() instanceof class_1690) {
            BoryaSmartBrain.requestDismountBoat(var0, var1, null);
         } else {
            var0.method_5848();
         }
      }

      CoreBugFixHooks.cancelAllPhase8Tasks(var0);
      BoryaSmartBrain.cancelPendingBoat(var0);
      PortalAndDimensionHelper.interruptCompetingTasks(var0);
      PortalAndDimensionHelper.markPlayerCommandPriority(var0, var1.method_8510(), 180L);
      CART_NO_REBOARD_UNTIL.remove(var0.method_5667());
      MANUAL_DECLINED_PLAYER_CART.remove(var0.method_5667());
      if (var0.method_5858(var3) <= 9.0 && boardCartNow(var0, var1, var3, var2, false)) {
         AddonSpeech.speakExact(var0, "Запрыгнул в вагонетку! Погнали кататься!", "радость", 9, null, var2.method_33571());
         return true;
      } else {
         BoryaVehicleHelper.PendingCart var4 = new BoryaVehicleHelper.PendingCart();
         var4.cartUuid = var3.method_5667();
         var4.playerUuid = var2.method_5667();
         var4.untilTick = var1.method_8510() + 160L;
         var4.autoBoard = false;
         PENDING_CARTS.put(var0.method_5667(), var4);
         var0.stop();
         var0.method_5942().method_6335(var3, 1.22);
         AddonSpeech.speakExact(var0, "Бегу садиться в вагонетку!", "радость", 9, null, var2.method_33571());
         return true;
      }
   }

   public static boolean requestDismountMinecart(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null) {
         BoryaVehicleHelper.PendingCart var3 = PENDING_CARTS.remove(var0.method_5667());
         RIDE_STATES.remove(var0.method_5667());
         CART_NO_REBOARD_UNTIL.put(var0.method_5667(), var1.method_8510() + 100L);
         if (var2 != null && var2.method_5765() && var2.method_5854() instanceof class_1688 var4) {
            MANUAL_DECLINED_PLAYER_CART.put(var0.method_5667(), var4.method_5667());
         }

         if (isRidingMinecart(var0)) {
            class_1297 var7 = var0.method_5854();
            var0.method_5848();
            if (var7 != null) {
               class_243 var8 = var0.method_19538().method_1020(var7.method_19538());
               class_243 var6 = new class_243(var8.field_1352, 0.0, var8.field_1350);
               if (var6.method_1027() > 0.01) {
                  var6 = var6.method_1029().method_1021(0.35);
                  var0.method_18800(var6.field_1352, 0.15, var6.field_1350);
               }
            }

            if (var2 != null) {
               AddonSpeech.speakExact(var0, "Вылез из вагонетки! Отлично прокатились!", "радость", 9, null, var2.method_33571());
            }

            return true;
         } else if (var3 != null) {
            var0.stop();
            var0.method_5942().method_6340();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void prepareTickInVehicle(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var0.method_5765()) {
         class_1297 var2 = var0.method_5854();
         if (var2 instanceof class_1690 || var2 instanceof class_1688) {
            try {
               var0.stop();
            } catch (Throwable var5) {
            }

            var0.method_5942().method_6340();
            if (var0.method_5681()) {
               var0.method_5796(false);
            }

            if (var0.method_5968() != null) {
               var0.method_5980(null);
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
            if (!var0.method_6115()) {
               var0.field_6252 = false;
               var0.field_6279 = 0;
               var0.field_6251 = 0.0F;
               var0.field_6229 = 0.0F;
            }
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null) {
         if (!var0.method_5805()) {
            PENDING_CARTS.remove(var0.method_5667());
            RIDE_STATES.remove(var0.method_5667());
            MANUAL_DECLINED_PLAYER_CART.remove(var0.method_5667());
         } else {
            long var2 = var1.method_8510();
            if (var0.method_5765()) {
               class_1297 var6 = var0.method_5854();
               if (var6 instanceof class_1690 var7) {
                  var0.stop();
                  alignBodyWithVehicle(var0, var7.method_36454());
                  tickBoatAliveHead(var0, var1, var7, var2);
               } else if (var6 instanceof class_1688 var5) {
                  var0.stop();
                  tickInsideMinecart(var0, var1, var5, var2);
               }
            } else {
               RIDE_STATES.remove(var0.method_5667());
               BoryaVehicleHelper.PendingCart var4 = PENDING_CARTS.get(var0.method_5667());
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

   private static void tickInsideMinecart(BoryaEntity var0, class_3218 var1, class_1688 var2, long var3) {
      BoryaVehicleHelper.CartRideState var5 = RIDE_STATES.computeIfAbsent(var0.method_5667(), var4 -> {
         BoryaVehicleHelper.CartRideState var5x = new BoryaVehicleHelper.CartRideState();
         var5x.cartUuid = var2.method_5667();
         var5x.boardTick = var3;
         var5x.lastYaw = var0.field_6283;
         var5x.hasLastYaw = true;
         return var5x;
      });
      class_243 var6 = var2.method_18798();
      float var7 = var5.hasLastYaw ? var5.lastYaw : var0.field_6283;
      if (var6.method_37268() > 0.0025) {
         var7 = (float)(class_3532.method_15349(var6.field_1350, var6.field_1352) * (180.0 / Math.PI)) - 90.0F;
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
      if (var6.method_37268() < 0.01 && var3 % 8L == 0L) {
         for (class_1548 var9 : var1.method_8390(class_1548.class, var0.method_5829().method_1014(4.5), class_1309::method_5805)) {
            if (var9.method_7007() > 0) {
               requestDismountMinecart(var0, var1, null);
               return;
            }
         }
      }

      if (var5.autoBoard && var3 - var5.boardTick > 40L) {
         class_3222 var13 = var5.playerUuid != null && var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var5.playerUuid) : null;
         boolean var14 = var13 != null
            && var13.method_5805()
            && var13.method_37908() == var1
            && var13.method_5765()
            && var13.method_5854() instanceof class_1688;
         if (!var14) {
            var5.playerDismountedTicks++;
            boolean var10 = var6.method_37268() < 0.003;
            boolean var11 = var13 == null || !var13.method_5805() || var13.method_37908() != var1 || var0.method_5858(var13) <= 144.0;
            if (var5.playerDismountedTicks >= 25 && var10 && var11) {
               requestDismountMinecart(var0, var1, null);
            }
         } else {
            var5.playerDismountedTicks = 0;
         }
      }
   }

   private static Float computeRailAlignedYaw(class_3218 var0, class_1688 var1, float var2) {
      class_2338 var3 = var1.method_24515();
      class_2680 var4 = var0.method_8320(var3);
      class_2241 var5;
      if (var4.method_26204() instanceof class_2241 var6) {
         var5 = var6;
      } else {
         var4 = var0.method_8320(var3.method_10074());
         if (!(var4.method_26204() instanceof class_2241 var12)) {
            return null;
         }

         var5 = var12;
      }

      class_2768 var11 = (class_2768)var4.method_11654(var5.method_9474());
      float var13;
      float var14;
      switch (var11) {
         case field_12665:
         case field_12670:
         case field_12668:
            var13 = 0.0F;
            var14 = 180.0F;
            break;
         case field_12674:
         case field_12667:
         case field_12666:
            var13 = 90.0F;
            var14 = -90.0F;
            break;
         case field_12663:
         case field_12671:
            var13 = -45.0F;
            var14 = 135.0F;
            break;
         case field_12672:
         case field_12664:
            var13 = 45.0F;
            var14 = -135.0F;
            break;
         default:
            return null;
      }

      float var9 = Math.abs(class_3532.method_15393(var13 - var2));
      float var10 = Math.abs(class_3532.method_15393(var14 - var2));
      return var9 <= var10 ? var13 : var14;
   }

   private static void tickBoatAliveHead(BoryaEntity var0, class_3218 var1, class_1690 var2, long var3) {
      class_243 var5 = var0.method_33571();
      class_243 var6 = null;
      long var7 = var3 % 140L;
      if (var7 < 75L) {
         for (class_1297 var10 : var2.method_5685()) {
            if (var10 instanceof class_3222 var11 && var11.method_5805() && !var11.method_7325()) {
               var6 = var11.method_33571();
               break;
            }
         }

         if (var6 == null) {
            class_3222 var22 = CoreBugFixHooks.findOwnedNearestPlayer(var1, var0, 10.0);
            if (var22 != null && var22.method_5805()) {
               var6 = var22.method_33571();
            }
         }
      }

      float var23;
      float var24;
      if (var6 != null) {
         double var25 = var6.field_1352 - var5.field_1352;
         double var13 = var6.field_1351 - var5.field_1351;
         double var15 = var6.field_1350 - var5.field_1350;
         double var17 = Math.hypot(var25, var15);
         float var19 = (float)(class_3532.method_15349(var15, var25) * (180.0 / Math.PI)) - 90.0F;
         float var20 = class_3532.method_15363(class_3532.method_15393(var19 - var0.field_6283), -62.0F, 62.0F);
         var23 = var0.field_6283 + var20;
         var24 = class_3532.method_15363((float)(-(class_3532.method_15349(var13, Math.max(0.1, var17)) * (180.0 / Math.PI))), -12.0F, 10.0F);
      } else {
         float var26 = (float)(Math.sin(var3 * 0.045) * 34.0);
         var23 = var0.field_6283 + var26;
         var24 = (float)(Math.cos(var3 * 0.032) * 4.5) - 1.5F;
         double var12 = Math.toRadians(var23 + 90.0F);
         var6 = var5.method_1031(Math.cos(var12) * 6.0, -Math.sin(Math.toRadians(var24)) * 6.0, Math.sin(var12) * 6.0);
      }

      float var27 = class_3532.method_17821(0.18F, var0.field_6241, var23);
      float var28 = class_3532.method_15363(class_3532.method_16439(0.2F, var0.method_36455(), var24), -15.0F, 12.0F);
      var0.field_6241 = var27;
      var0.method_36457(var28);

      try {
         var0.method_5988().method_6230(var6.field_1352, var6.field_1351, var6.field_1350, 18.0F, 18.0F);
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
      float var2 = class_3532.method_17821(0.24F, var0.field_6283, var1);
      var0.field_6283 = var2;
      var0.method_36456(var2);
      float var3 = class_3532.method_15393(var0.field_6241 - var2);
      if (Math.abs(var3) > 65.0F) {
         var0.field_6241 = var2 + class_3532.method_15363(var3, -65.0F, 65.0F);
      }

      float var4 = class_3532.method_15363(class_3532.method_16439(0.32F, var0.method_36455(), 0.0F), -15.0F, 12.0F);
      var0.method_36457(var4);
      var0.field_6004 = var4;

      try {
         if (var0.eyes() instanceof EyesPitchAccessor var6) {
            var6.boryaaddon$forceHeadPitch(var4);
         }
      } catch (Throwable var7) {
      }

      if (!var0.method_6115()) {
         var0.field_6252 = false;
         var0.field_6279 = 0;
         var0.field_6251 = 0.0F;
         var0.field_6229 = 0.0F;
      }
   }

   private static void tickPendingCart(BoryaEntity var0, class_3218 var1, BoryaVehicleHelper.PendingCart var2, long var3) {
      if (var3 <= var2.untilTick && !BoryaCombatHelper.isUnavailable(var0)) {
         if (var1.method_14190(var2.cartUuid) instanceof class_1695 var6 && var6.method_5805() && var6.method_5685().isEmpty()) {
            class_3222 var7 = var2.playerUuid != null && var1.method_8503() != null ? var1.method_8503().method_3760().method_14602(var2.playerUuid) : null;
            double var8 = var0.method_5858(var6);
            if (var8 <= 6.25) {
               PENDING_CARTS.remove(var0.method_5667());
               if (boardCartNow(var0, var1, var6, var7, var2.autoBoard) && var7 != null) {
                  AddonSpeech.speakExact(
                     var0, var2.autoBoard ? "Я тоже в вагонетке, поехали!" : "Сел в вагонетку! Можно ехать!", "радость", 9, null, var7.method_33571()
                  );
               }
            } else {
               if (var3 % 6L == 0L) {
                  var0.method_5942().method_6335(var6, 1.24);
               }
            }
         } else {
            PENDING_CARTS.remove(var0.method_5667());
         }
      } else {
         PENDING_CARTS.remove(var0.method_5667());
      }
   }

   private static void tryAutoJoinPlayerMinecart(BoryaEntity var0, class_3218 var1, long var2) {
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
         && (var0.method_5968() == null || !var0.method_5968().method_5805())) {
         class_3222 var4 = null;
         double var5 = 144.0;

         for (class_3222 var8 : var1.method_18456()) {
            if (var8 != null
               && var8.method_5805()
               && !var8.method_7325()
               && BoryaMultiplayerHelper.isOwnedByOrUnowned(var0, var8)
               && var8.method_5765()
               && var8.method_5854() instanceof class_1688) {
               double var9 = var8.method_5858(var0);
               if (var9 < var5) {
                  var5 = var9;
                  var4 = var8;
               }
            }
         }

         if (var4 == null) {
            MANUAL_DECLINED_PLAYER_CART.remove(var0.method_5667());
         } else {
            UUID var11 = MANUAL_DECLINED_PLAYER_CART.get(var0.method_5667());
            if (var11 == null || var4.method_5854() == null || !var11.equals(var4.method_5854().method_5667())) {
               class_1695 var12 = findBestFreeMinecart(var0, var4, var1, 9.0);
               if (var12 != null) {
                  BoryaVehicleHelper.PendingCart var13 = new BoryaVehicleHelper.PendingCart();
                  var13.cartUuid = var12.method_5667();
                  var13.playerUuid = var4.method_5667();
                  var13.untilTick = var2 + 100L;
                  var13.autoBoard = true;
                  PENDING_CARTS.put(var0.method_5667(), var13);
                  var0.method_5942().method_6335(var12, 1.24);
               }
            }
         }
      }
   }

   private static boolean boardCartNow(BoryaEntity var0, class_3218 var1, class_1695 var2, class_3222 var3, boolean var4) {
      if (var0 != null && var2 != null && var2.method_5805() && var2.method_5685().isEmpty()) {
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
            var5 = var0.method_5873(var2, true);
         } finally {
            INTENTIONAL_CART_BOARD.set(Boolean.FALSE);
         }

         if (var5) {
            BoryaVehicleHelper.CartRideState var6 = new BoryaVehicleHelper.CartRideState();
            var6.cartUuid = var2.method_5667();
            var6.playerUuid = var3 != null ? var3.method_5667() : null;
            var6.autoBoard = var4;
            var6.boardTick = var1.method_8510();
            Float var7 = computeRailAlignedYaw(var1, var2, var0.field_6283);
            var6.lastYaw = var7 != null ? var7 : var0.field_6283;
            var6.hasLastYaw = true;
            RIDE_STATES.put(var0.method_5667(), var6);
            alignBodyWithVehicle(var0, var6.lastYaw);
            var1.method_8396(null, var2.method_24515(), class_3417.field_14832, class_3419.field_15248, 0.45F, 1.15F);
         }

         return var5;
      } else {
         return false;
      }
   }

   private static class_1695 findBestFreeMinecart(BoryaEntity var0, class_3222 var1, class_3218 var2, double var3) {
      if (var0 != null && var2 != null) {
         List var5 = var2.method_8390(
            class_1695.class,
            var0.method_5829().method_1014(var3),
            var0x -> var0x != null && var0x.method_5805() && var0x.method_5685().isEmpty() && var0x.method_7518() == class_1689.field_7674
         );
         class_1695 var6 = null;
         double var7 = Double.MAX_VALUE;

         for (class_1695 var10 : var5) {
            double var11 = var0.method_5858(var10);
            double var13 = var1 != null ? var1.method_5858(var10) : var11;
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
