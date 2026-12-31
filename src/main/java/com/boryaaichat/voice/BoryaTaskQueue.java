package com.boryaaichat.voice;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class BoryaTaskQueue {
   private static final Map<UUID, List<BoryaTaskQueue.Step>> STAGED_PLANS = new ConcurrentHashMap<>();
   private static final Map<UUID, BoryaTaskQueue.ActiveQueue> ACTIVE = new ConcurrentHashMap<>();

   private BoryaTaskQueue() {
   }

   public static void stagePlan(UUID var0, List<BoryaTaskQueue.Step> var1) {
      if (var0 != null && var1 != null && var1.size() >= 2) {
         ArrayList var2 = new ArrayList(Math.min(4, var1.size()));

         for (int var3 = 0; var3 < Math.min(4, var1.size()); var3++) {
            BoryaTaskQueue.Step var4 = (BoryaTaskQueue.Step)var1.get(var3);
            if (var4 != null && var4.action() != null && !var4.action().isBlank()) {
               var2.add(var4);
            }
         }

         if (var2.size() >= 2) {
            STAGED_PLANS.put(var0, var2);
         }
      }
   }

   public static List<BoryaTaskQueue.Step> consumeStagedPlan(BoryaEntity var0) {
      return var0 == null ? null : consumeStagedPlan(var0.method_5667());
   }

   public static List<BoryaTaskQueue.Step> consumeStagedPlan(UUID var0) {
      return var0 == null ? null : STAGED_PLANS.remove(var0);
   }

   public static void enqueueRemaining(
      BoryaEntity var0, class_3218 var1, class_3222 var2, String var3, List<BoryaTaskQueue.Step> var4, BoryaTaskQueue.StepRunner var5
   ) {
      if (var0 != null && var1 != null && var2 != null && var4 != null && !var4.isEmpty() && var5 != null) {
         BoryaTaskQueue.ActiveQueue var6 = new BoryaTaskQueue.ActiveQueue(var1, var2.method_5667(), var3, var4, var5, var1.method_8510());
         ACTIVE.put(var0.method_5667(), var6);
      }
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         ACTIVE.remove(var0.method_5667());
         STAGED_PLANS.remove(var0.method_5667());
      }
   }

   public static void clearAll() {
      ACTIVE.clear();
      STAGED_PLANS.clear();
   }

   public static boolean hasQueuedSteps(BoryaEntity var0) {
      return var0 != null && ACTIVE.containsKey(var0.method_5667());
   }

   public static void tickAll(MinecraftServer var0) {
      if (!ACTIVE.isEmpty() && var0 != null) {
         Iterator var1 = ACTIVE.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            BoryaTaskQueue.ActiveQueue var3 = (BoryaTaskQueue.ActiveQueue)var2.getValue();
            if (var3 != null && var3.level != null) {
               long var4 = var3.level.method_8510();
               if (var4 % 5L == 0L) {
                  if (var3.level.method_14190((UUID)var2.getKey()) instanceof BoryaEntity var7
                     && var7.method_5805()
                     && !var7.method_6113()
                     && var7.method_37908() == var3.level) {
                     class_3222 var8 = var0.method_3760().method_14602(var3.playerId);
                     if (var8 != null && !var8.method_14239() && var8.method_51469() == var3.level) {
                        long var9 = var4 - var3.currentStartedTick;
                        boolean var11 = isBoryaBusyWithStep(var7, var3.currentAction);
                        long var12 = isInstantAction(var3.currentAction) ? 12L : 28L;
                        long var14 = isInstantAction(var3.currentAction) ? 60L : 460L;
                        if (var11 && var9 < var14) {
                           var3.idleTicks = 0;
                        } else if (var9 >= var12) {
                           var3.idleTicks += 5;
                           if (var3.idleTicks >= 10 || var9 >= var14) {
                              var3.completedCount++;
                              BoryaTaskQueue.Step var16 = var3.remaining.pollFirst();
                              if (var16 == null) {
                                 if (var3.completedCount >= 2) {
                                    BoryaSmartOrders.reportToPlayer(var7, var3.level, var3.playerId, "Готово! Выполнил весь план.");
                                 }

                                 var1.remove();
                              } else {
                                 boolean var17 = false;

                                 try {
                                    var17 = var3.runner.runStep(var7, var3.level, var8, var16.action(), var16.param());
                                 } catch (Throwable var19) {
                                 }

                                 if (!var17) {
                                    BoryaSmartOrders.reportToPlayer(
                                       var7,
                                       var3.level,
                                       var3.playerId,
                                       "Первый шаг сделал, но дальше («" + describeStepRu(var16.action()) + "») не получилось — проверь ресурсы или цель!"
                                    );
                                    var1.remove();
                                 } else {
                                    var3.currentAction = var16.action();
                                    var3.currentStartedTick = var4;
                                    var3.idleTicks = 0;
                                 }
                              }
                           }
                        }
                     } else {
                        var1.remove();
                     }
                  } else {
                     var1.remove();
                  }
               }
            } else {
               var1.remove();
            }
         }
      }
   }

   private static boolean isInstantAction(String var0) {
      if (var0 == null) {
         return true;
      }

      return switch (var0) {
         case "craft", "give", "equip", "unequip", "torch", "jump", "emote", "look_sky", "look_around", "pet", "hug", "highfive", "dance" -> true;
         default -> false;
      };
   }

   private static boolean isBoryaBusyWithStep(BoryaEntity var0, String var1) {
      if (BoryaSmartBuildTask.isActive(var0) || BoryaSmartOrders.isActive(var0)) {
         return true;
      }

      if ("attack".equals(var1) && var0.method_5968() != null && var0.method_5968().method_5805()) {
         return true;
      }

      try {
         if (var0.tasks() != null) {
            Object var2 = var0.tasks().getClass().getMethod("current").invoke(var0.tasks());
            if (var2 != null) {
               String var3 = var2.getClass().getSimpleName().toLowerCase(Locale.ROOT);
               if (!var3.contains("nothing") && !var3.contains("idle") && !var3.contains("follow")) {
                  return true;
               }
            }
         }
      } catch (Throwable var4) {
      }

      return !var0.method_5942().method_6357();
   }

   private static String describeStepRu(String var0) {
      if (var0 == null) {
         return "следующий шаг";
      }

      return switch (var0) {
         case "craft" -> "крафт";
         case "mine" -> "шахта";
         case "wood" -> "рубка дерева";
         case "build" -> "стройка";
         case "portal" -> "портал";
         case "give" -> "передача вещей";
         case "place" -> "установка блока";
         case "break", "dig" -> "копка";
         case "loot" -> "сбор лута";
         case "attack" -> "атака";
         default -> var0;
      };
   }

   private static final class ActiveQueue {
      final class_3218 level;
      final UUID playerId;
      final Deque<BoryaTaskQueue.Step> remaining = new ArrayDeque<>();
      final BoryaTaskQueue.StepRunner runner;
      String currentAction;
      long currentStartedTick;
      int idleTicks;
      int completedCount;
      final int totalSteps;

      ActiveQueue(class_3218 var1, UUID var2, String var3, List<BoryaTaskQueue.Step> var4, BoryaTaskQueue.StepRunner var5, long var6) {
         this.level = var1;
         this.playerId = var2;
         this.currentAction = var3;
         this.remaining.addAll(var4);
         this.runner = var5;
         this.currentStartedTick = var6;
         this.totalSteps = 1 + var4.size();
      }
   }

   public record Step(String action, String param) {
   }

   @FunctionalInterface
   public interface StepRunner {
      boolean runStep(BoryaEntity var1, class_3218 var2, class_3222 var3, String var4, String var5);
   }
}
