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
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2346;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_239.class_240;
import net.minecraft.server.MinecraftServer;

public final class BoryaSmartBuildTask {
   private static final Map<UUID, BoryaSmartBuildTask.BuildJob> ACTIVE_JOBS = new ConcurrentHashMap<>();

   private BoryaSmartBuildTask() {
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         ACTIVE_JOBS.remove(var0.method_5667());
      }
   }

   public static void clearAll() {
      ACTIVE_JOBS.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE_JOBS.containsKey(var0.method_5667());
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

   public static String describeLongAimAndPortal(class_3218 var0, BoryaEntity var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         StringBuilder var3 = new StringBuilder();

         try {
            if (var2.method_5745(36.0, 0.0F, false) instanceof class_3965 var5 && var5.method_17783() == class_240.field_1332) {
               class_2338 var6 = var5.method_17777();
               double var7 = Math.sqrt(var2.method_24515().method_10262(var6));
               int var9 = var6.method_10264() - var1.method_24515().method_10264();
               if (var7 > 7.2 || var9 >= 2 || isPortalBlock(var0.method_8320(var6).method_26204())) {
                  String var10 = var0.method_8320(var6).method_26204().method_9518().getString();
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

         int var12 = var2.method_24515().method_10264() - var1.method_24515().method_10264();
         if (var12 >= 3) {
            var3.append("Игрок выше тебя на +").append(var12).append("м. ");
         } else if (var12 <= -3) {
            var3.append("Игрок ниже тебя на ").append(-var12).append("м. ");
         }

         class_2338 var13 = findNearbyPortal(var0, var1.method_24515(), var2.method_24515(), 26);
         if (var13 != null) {
            int var14 = (int)Math.round(Math.sqrt(var1.method_24515().method_10262(var13)));
            int var16 = var13.method_10264() - var1.method_24515().method_10264();
            class_2248 var8 = var0.method_8320(var13).method_26204();
            String var17 = var8 != class_2246.field_10027 && var8 != class_2246.field_10613 ? "портал в Незер" : "Энд-портал";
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

   public static class_2338 findNearbyPortal(class_3218 var0, class_2338 var1, class_2338 var2, int var3) {
      if (var0 != null && var1 != null) {
         int var4 = Math.max(4, Math.min(36, var3));
         int var5 = Math.max(var0.method_31607() + 1, var1.method_10264() - 16);
         int var6 = Math.min(var0.method_31600() - 2, var1.method_10264() + 20);
         class_2338 var7 = null;
         double var8 = Double.MAX_VALUE;
         class_2338 var10 = var2 != null ? var2 : var1;

         for (int var11 = -var4; var11 <= var4; var11++) {
            for (int var12 = -var4; var12 <= var4; var12++) {
               if (var11 * var11 + var12 * var12 <= var4 * var4) {
                  int var13 = var1.method_10263() + var11;
                  int var14 = var1.method_10260() + var12;
                  if (var0.method_22340(new class_2338(var13, var1.method_10264(), var14))) {
                     for (int var15 = var5; var15 <= var6; var15++) {
                        class_2338 var16 = new class_2338(var13, var15, var14);
                        class_2248 var17 = var0.method_8320(var16).method_26204();
                        if (isPortalBlock(var17)) {
                           double var18 = var16.method_10262(var1) * 0.7 + var16.method_10262(var10) * 0.3;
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

   public static boolean isPortalBlock(class_2248 var0) {
      return var0 == class_2246.field_10316 || var0 == class_2246.field_10027 || var0 == class_2246.field_10613;
   }

   public static BoryaSmartBuildTask.StartStatus start(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var0.method_5805() && !var0.method_6113()) {
         String var4 = var3 == null ? "tower" : var3.trim().toLowerCase(Locale.ROOT);
         boolean var5 = var4.contains("bridge") || var4.contains("мост");
         if (countBuildingBlocks(var0) <= 0) {
            String var15 = var3;
            return BoryaSmartOrders.tryAutoGatherThenBuild(var0, var1, var2, 8, () -> start(var0, var1, var2, var15))
               ? BoryaSmartBuildTask.StartStatus.STARTED
               : BoryaSmartBuildTask.StartStatus.NO_BLOCKS;
         }

         class_2338 var6 = var0.method_24515();
         class_2350 var7 = var2.method_5735();
         class_2338 var8 = null;
         boolean var9 = false;
         if (var5) {
            if (var2.method_5745(24.0, 0.0F, false) instanceof class_3965 var11 && var11.method_17783() == class_240.field_1332) {
               class_2338 var12 = var11.method_17777();
               if (var12.method_10262(var6) <= 676.0 && Math.abs(var12.method_10264() - var6.method_10264()) <= 2) {
                  var8 = var12.method_10084();
               }
            }

            if (var8 == null) {
               var8 = var6.method_10079(var7, 12);
            }
         } else {
            try {
               if (var2.method_5745(36.0, 0.0F, false) instanceof class_3965 var19 && var19.method_17783() == class_240.field_1332) {
                  class_2338 var20 = var19.method_17777();
                  if (var20.method_10262(var6) <= 1296.0 && var20.method_10264() >= var6.method_10264()) {
                     if (isPortalBlock(var1.method_8320(var20).method_26204())) {
                        var8 = var20;
                        var9 = true;
                     } else {
                        class_2338 var13 = findNearbyPortal(var1, var20, var20, 4);
                        if (var13 != null && var13.method_10264() >= var6.method_10264() + 1) {
                           var8 = var13;
                           var9 = true;
                        } else {
                           var8 = var20.method_10084();
                        }
                     }
                  }
               }
            } catch (Throwable var14) {
            }

            if (var8 == null && var2.method_24515().method_10264() >= var6.method_10264() + 2 && var2.method_24515().method_10262(var6) <= 1156.0) {
               var8 = var2.method_24515();
            }

            if (var8 == null && var2.method_36455() < -18.0F) {
               class_2338 var17 = findNearbyPortal(var1, var6, var2.method_24515(), 24);
               if (var17 != null && var17.method_10264() >= var6.method_10264() + 2) {
                  var8 = var17;
                  var9 = true;
               }
            }

            if (var8 == null) {
               var8 = var6.method_10086(6);
            }

            int var18 = Math.min(Math.min(var8.method_10264(), var6.method_10264() + 20), var1.method_31600() - 3);
            if (var18 <= var6.method_10264()) {
               var18 = Math.min(var6.method_10264() + 5, var1.method_31600() - 3);
            }

            var8 = new class_2338(var8.method_10263(), var18, var8.method_10260());
         }

         return startJob(var0, var1, var2, var8, var5, var7, var9);
      } else {
         return BoryaSmartBuildTask.StartStatus.FAILED;
      }
   }

   public static BoryaSmartBuildTask.StartStatus startToPos(BoryaEntity var0, class_3218 var1, class_3222 var2, class_2338 var3, boolean var4) {
      if (var0 == null || var1 == null || var2 == null || var3 == null || !var0.method_5805() || var0.method_6113()) {
         return BoryaSmartBuildTask.StartStatus.FAILED;
      } else if (countBuildingBlocks(var0) > 0) {
         class_2338 var5 = var0.method_24515();
         int var6 = Math.min(Math.min(var3.method_10264(), var5.method_10264() + 20), var1.method_31600() - 3);
         class_2338 var7 = new class_2338(var3.method_10263(), var6, var3.method_10260());
         return startJob(var0, var1, var2, var7, false, var2.method_5735(), var4);
      } else {
         return BoryaSmartOrders.tryAutoGatherThenBuild(var0, var1, var2, 8, () -> startToPos(var0, var1, var2, var3, var4))
            ? BoryaSmartBuildTask.StartStatus.STARTED
            : BoryaSmartBuildTask.StartStatus.NO_BLOCKS;
      }
   }

   private static BoryaSmartBuildTask.StartStatus startJob(
      BoryaEntity var0, class_3218 var1, class_3222 var2, class_2338 var3, boolean var4, class_2350 var5, boolean var6
   ) {
      try {
         var0.method_5942().method_6340();
         if (var0.tasks() != null) {
            var0.tasks().прервать(var0, "команда");
         }
      } catch (Throwable var8) {
      }

      BoryaSmartBuildTask.BuildJob var7 = new BoryaSmartBuildTask.BuildJob(var1, var2.method_5667(), var3, var4, var5, var6, var1.method_8510());
      ACTIVE_JOBS.put(var0.method_5667(), var7);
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
               long var4 = var3.level.method_8510();
               if (var4 <= var3.untilTick && var3.placedBlocks < 48) {
                  if (!(
                     var3.level.method_14190((UUID)var2.getKey()) instanceof BoryaEntity var7
                        && var7.method_5805()
                        && !var7.method_6113()
                        && var7.method_37908() == var3.level
                        && var7.method_5968() == null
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
      class_3218 var2 = var1.level;
      if (var1.bridgeSteps >= 14) {
         return false;
      }

      class_2338 var3 = var0.method_24515();
      class_2338 var4 = var3.method_10093(var1.bridgeDir);
      if (isPassable(var2, var4) && isPassable(var2, var4.method_10084())) {
         class_2338 var5 = var4.method_10074();
         boolean var6 = false;
         if (isReplaceableForBuild(var2, var5)) {
            if (!placeBlockFromBag(var2, var0, var5)) {
               return false;
            }

            var1.placedBlocks++;
            var6 = true;
         } else if (var1.bridgeSteps >= 3 && !var2.method_8320(var5).method_26220(var2, var5).method_1110()) {
            moveSmoothly(var0, var4, var1.bridgeDir.method_10148() * 0.14, 0.04, var1.bridgeDir.method_10165() * 0.14);
            BoryaSmartOrders.reportToPlayer(var0, var2, var1.playerId, "Мост готов!");
            return false;
         }

         var1.bridgeSteps++;
         facePos(var0, var4);
         moveSmoothly(var0, var4, var1.bridgeDir.method_10148() * 0.15, var6 ? 0.08 : 0.04, var1.bridgeDir.method_10165() * 0.15);
         return true;
      } else {
         return false;
      }
   }

   private static boolean stepTower(BoryaEntity var0, BoryaSmartBuildTask.BuildJob var1) {
      class_3218 var2 = var1.level;
      class_2338 var3 = var0.method_24515();
      int var4 = var1.targetPos.method_10263() - var3.method_10263();
      int var5 = var1.targetPos.method_10260() - var3.method_10260();
      int var6 = var1.targetPos.method_10264() - var3.method_10264();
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
               var0.method_5942().method_6337(var1.targetPos.method_10263() + 0.5, var3.method_10264(), var1.targetPos.method_10260() + 0.5, 1.25);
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
            var0.method_5942().method_6340();
            if (var7 >= 4 && (var14 != 0 || var9 != 0)) {
               class_2338 var15 = var3.method_10069(var14, 0, var9);
               class_2338 var17 = var15.method_10084();
               if (isPassable(var2, var3.method_10086(2)) && isPassable(var2, var17) && isPassable(var2, var17.method_10084())) {
                  if (isReplaceableForBuild(var2, var15)) {
                     if (!placeBlockFromBag(var2, var0, var15)) {
                        return false;
                     }

                     var1.placedBlocks++;
                  }

                  if (!var2.method_8320(var15).method_26220(var2, var15).method_1110()) {
                     moveSmoothly(var0, var17, var14 * 0.14, 0.24, var9 * 0.14);
                     var1.stuckSteps = 0;
                     return true;
                  }
               }
            }

            class_2338 var16 = var3.method_10086(2);
            if (!isPassable(var2, var16)) {
               class_2338 var18 = findOpenSideStep(var2, var3, var14, var9);
               if (var18 != null) {
                  if (isReplaceableForBuild(var2, var18.method_10074()) && placeBlockFromBag(var2, var0, var18.method_10074())) {
                     var1.placedBlocks++;
                  }

                  moveSmoothly(var0, var18, 0.0, 0.08, 0.0);
                  return true;
               } else {
                  return false;
               }
            } else {
               if (!isPassable(var2, var3.method_10084())) {
                  return false;
               }

               if (!placeBlockFromBag(var2, var0, var3)) {
                  return false;
               }

               var1.placedBlocks++;
               moveSmoothly(var0, var3.method_10084(), 0.0, 0.22, 0.0);
               var1.stuckSteps = 0;
               return true;
            }
         } else if (var14 == 0 && var9 == 0) {
            if (var1.enterPortalOnArrival) {
               triggerPortalEntry(var0, var2, var1.playerId);
            }

            return false;
         } else {
            class_2338 var10 = var3.method_10069(var14, 0, var9);
            if (isPortalBlock(var2.method_8320(var10).method_26204()) || isPortalBlock(var2.method_8320(var10.method_10084()).method_26204())) {
               moveSmoothly(var0, var10, var14 * 0.16, 0.08, var9 * 0.16);
               triggerPortalEntry(var0, var2, var1.playerId);
               return false;
            }

            if (isPassable(var2, var10) && isPassable(var2, var10.method_10084())) {
               if (isReplaceableForBuild(var2, var10.method_10074())) {
                  if (!placeBlockFromBag(var2, var0, var10.method_10074())) {
                     return false;
                  }

                  var1.placedBlocks++;
               }

               moveSmoothly(var0, var10, var14 * 0.15, 0.06, var9 * 0.15);
               var1.stuckSteps = 0;
               return true;
            } else {
               if (isPassable(var2, var10.method_10084()) && isPassable(var2, var10.method_10086(2))) {
                  moveSmoothly(var0, var10.method_10084(), var14 * 0.14, 0.24, var9 * 0.14);
                  var1.stuckSteps = 0;
                  return true;
               }

               int var11 = var14 == 0 && var4 != 0 ? Integer.signum(var4) : 0;
               int var12 = var9 == 0 && var5 != 0 ? Integer.signum(var5) : 0;
               if (var11 != 0 || var12 != 0) {
                  class_2338 var13 = var3.method_10069(var11, 0, var12);
                  if (isPassable(var2, var13) && isPassable(var2, var13.method_10084())) {
                     if (isReplaceableForBuild(var2, var13.method_10074())) {
                        if (!placeBlockFromBag(var2, var0, var13.method_10074())) {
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
               var0.method_5942().method_6337(var1.targetPos.method_10263() + 0.5, var1.targetPos.method_10264(), var1.targetPos.method_10260() + 0.5, 1.25);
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

   private static class_2338 findOpenSideStep(class_3218 var0, class_2338 var1, int var2, int var3) {
      int[][] var4 = new int[][]{{var2, var3}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}};

      for (int[] var8 : var4) {
         if (var8[0] != 0 || var8[1] != 0) {
            class_2338 var9 = var1.method_10069(var8[0], 0, var8[1]);
            if (isPassable(var0, var9) && isPassable(var0, var9.method_10084()) && isPassable(var0, var9.method_10086(2))) {
               return var9;
            }
         }
      }

      return null;
   }

   private static void triggerPortalEntry(BoryaEntity var0, class_3218 var1, UUID var2) {
      try {
         class_3222 var3 = var2 != null ? var1.method_8503().method_3760().method_14602(var2) : null;
         if (var3 != null && BoryaActionBridge.hasAddon()) {
            BoryaAddonBridge.executeAction(var0, var1, var3, "portal", "", null);
         }
      } catch (Throwable var4) {
      }
   }

   private static void moveSmoothly(BoryaEntity var0, class_2338 var1, double var2, double var4, double var6) {
      var0.field_6017 = 0.0F;
      var0.method_5814(var1.method_10263() + 0.5, var1.method_10264() + 0.04, var1.method_10260() + 0.5);
      var0.method_18800(var2, var4, var6);
      var0.field_6037 = true;
   }

   private static void facePos(BoryaEntity var0, class_2338 var1) {
      try {
         class_243 var2 = class_243.method_24953(var1);
         var0.method_5988().method_6230(var2.field_1352, var2.field_1351, var2.field_1350, 60.0F, 60.0F);
      } catch (Throwable var3) {
      }
   }

   private static boolean isPassable(class_3218 var0, class_2338 var1) {
      if (var1.method_10264() >= var0.method_31607() + 1 && var1.method_10264() < var0.method_31600() - 1) {
         class_2680 var2 = var0.method_8320(var1);
         return var2.method_26220(var0, var1).method_1110() && var2.method_26227().method_15769();
      } else {
         return false;
      }
   }

   private static boolean isReplaceableForBuild(class_3218 var0, class_2338 var1) {
      if (var1.method_10264() >= var0.method_31607() + 1 && var1.method_10264() < var0.method_31600() - 1) {
         class_2680 var2 = var0.method_8320(var1);
         if (isPortalBlock(var2.method_26204())) {
            return false;
         } else if (!var2.method_26215() && !var2.method_45474()) {
            class_2248 var3 = var2.method_26204();
            return var3 != class_2246.field_10606
               && (
                  var2.method_27852(class_2246.field_42750)
                     || var2.method_26164(class_3481.field_20339)
                     || var2.method_27852(class_2246.field_28680)
                     || var2.method_27852(class_2246.field_10428)
                     || var2.method_27852(class_2246.field_10477)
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
      if (isSafeBuildingBlockStack(var0.method_6047())) {
         var1 += var0.method_6047().method_7947();
      }

      if (isSafeBuildingBlockStack(var0.method_6079())) {
         var1 += var0.method_6079().method_7947();
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.method_5439());

         for (int var4 = 0; var4 < var3; var4++) {
            class_1799 var5 = var2.method_5438(var4);
            if (isSafeBuildingBlockStack(var5)) {
               var1 += var5.method_7947();
            }
         }
      }

      return var1;
   }

   private static boolean placeBlockFromBag(class_3218 var0, BoryaEntity var1, class_2338 var2) {
      if (!isReplaceableForBuild(var0, var2)) {
         return false;
      }

      class_1799 var3 = findAndConsumeBuildingBlock(var1);
      if (!var3.method_7960() && var3.method_7909() instanceof class_1747 var4) {
         class_2680 var8 = var0.method_8320(var2);
         if (!var8.method_26215()) {
            var0.method_8651(var2, true, var1);
         }

         class_2680 var6 = var4.method_7711().method_9564();
         if (!var0.method_8652(var2, var6, 3)) {
            return false;
         }

         var1.method_6104(class_1268.field_5808);
         class_2498 var7 = var6.method_26231();
         var0.method_8396(null, var2, var7.method_10598(), class_3419.field_15245, (var7.method_10597() + 1.0F) / 2.0F, var7.method_10599() * 0.85F);
         return true;
      } else {
         return false;
      }
   }

   private static class_1799 findAndConsumeBuildingBlock(BoryaEntity var0) {
      class_1799 var1 = takeFromInventory(var0, false);
      return !var1.method_7960() ? var1 : takeFromInventory(var0, true);
   }

   private static class_1799 takeFromInventory(BoryaEntity var0, boolean var1) {
      class_1263 var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.method_5439());

         for (int var4 = 0; var4 < var3; var4++) {
            class_1799 var5 = var2.method_5438(var4);
            if (matchesBuildingBlock(var5, var1)) {
               class_1799 var6 = var5.method_46651(1);
               var5.method_7934(1);
               if (var5.method_7960()) {
                  var2.method_5447(var4, class_1799.field_8037);
               }

               var2.method_5431();
               return var6;
            }
         }
      }

      class_1799 var7 = var0.method_6047();
      if (matchesBuildingBlock(var7, var1)) {
         class_1799 var9 = var7.method_46651(1);
         var7.method_7934(1);
         return var9;
      } else {
         class_1799 var8 = var0.method_6079();
         if (matchesBuildingBlock(var8, var1)) {
            class_1799 var10 = var8.method_46651(1);
            var8.method_7934(1);
            return var10;
         } else {
            return class_1799.field_8037;
         }
      }
   }

   private static boolean isSafeBuildingBlockStack(class_1799 var0) {
      return matchesBuildingBlock(var0, true);
   }

   private static boolean matchesBuildingBlock(class_1799 var0, boolean var1) {
      if (var0 != null && !var0.method_7960() && var0.method_7909() instanceof class_1747 var2) {
         class_2248 var6 = var2.method_7711();
         if (var6 != class_2246.field_10124
            && var6 != class_2246.field_10375
            && var6 != class_2246.field_9980
            && var6 != class_2246.field_10181
            && var6 != class_2246.field_16333
            && var6 != class_2246.field_16334
            && var6 != class_2246.field_10034
            && var6 != class_2246.field_10380
            && var6 != class_2246.field_10443
            && var6 != class_2246.field_16328
            && var6 != class_2246.field_10535
            && var6 != class_2246.field_10485
            && var6 != class_2246.field_10260
            && var6 != class_2246.field_10092
            && var6 != class_2246.field_10029
            && var6 != class_2246.field_17350
            && var6 != class_2246.field_23860) {
            String var4 = class_7923.field_41175.method_10221(var6).method_12832().toLowerCase(Locale.ROOT);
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

            if (!var1 && var6 instanceof class_2346) {
               return false;
            }

            class_2680 var5 = var6.method_9564();
            return var5.method_51367() && !var5.method_31709();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static final class BuildJob {
      final class_3218 level;
      final UUID playerId;
      final class_2338 targetPos;
      final boolean isBridge;
      final class_2350 bridgeDir;
      final boolean enterPortalOnArrival;
      final long untilTick;
      long nextStepTick;
      int placedBlocks;
      int approachTicks;
      int stuckSteps;
      int bridgeSteps;
      class_2338 lastPos;

      BuildJob(class_3218 var1, UUID var2, class_2338 var3, boolean var4, class_2350 var5, boolean var6, long var7) {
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
