package com.boryaaichat;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.AllowChatMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.MinecraftServer;

public final class BoryaAiChatManager {
   private static final Identifier AI_PHASE = Identifier.fromNamespaceAndPath("boryaaichat", "ai_first");
   private static final Map<UUID, Long> LAST_REQUEST_MS = new ConcurrentHashMap<>();
   private static final Set<UUID> IN_FLIGHT = ConcurrentHashMap.newKeySet();
   private static final Map<UUID, String> PENDING_FOLLOWUP = new ConcurrentHashMap<>();
   private static volatile long lastOfflineWarnMs = 0L;

   private BoryaAiChatManager() {
   }

   public static void register() {
      ServerMessageEvents.ALLOW_CHAT_MESSAGE.addPhaseOrdering(AI_PHASE, Event.DEFAULT_PHASE);
      ServerMessageEvents.ALLOW_CHAT_MESSAGE.register(AI_PHASE, (AllowChatMessage)(var0, var1, var2) -> {
         if (var1 != null && var0 != null) {
            String var3 = extractText(var0);
            if (var3 != null && !var3.isBlank()) {
               handleChat(var1, var3, false);
            }
         }

         return true;
      });
   }

   public static void clearRuntimeState() {
      LAST_REQUEST_MS.clear();
      IN_FLIGHT.clear();
      PENDING_FOLLOWUP.clear();
      BoryaAiMemory.clearRuntimeEvents();
   }

   public static boolean isInFlight(UUID var0) {
      return var0 != null && IN_FLIGHT.contains(var0);
   }

   public static long lastChatTimeMs(UUID var0) {
      return var0 == null ? 0L : LAST_REQUEST_MS.getOrDefault(var0, 0L);
   }

   private static String extractText(PlayerChatMessage var0) {
      String var1 = var0.signedContent();
      if (var1 == null || var1.isBlank()) {
         try {
            var1 = var0.decoratedContent().getString();
         } catch (Throwable var3) {
         }
      }

      return var1;
   }

   public static boolean handleChat(ServerPlayer var0, String var1, boolean var2) {
      BoryaAiConfig var3 = BoryaAiConfig.get();
      if (!var3.enabled) {
         if (var2) {
            var0.sendSystemMessage(Component.literal("§e[Боря ИИ] §7ИИ-чат сейчас выключен. Включить: §f/boryaai on"));
         }

         return false;
      } else if (var0 != null && var1 != null && !var1.isBlank()) {
         ServerLevel var4 = var0.level();
         if (var4 == null) {
            return false;
         }

         String var5 = var1.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[!?,.;:«»\"'()]", " ").replaceAll("\\s+", " ").trim();
         if (var5.isEmpty()) {
            return false;
         }

         if (var2 || !isInstantLocalUtility(var5) && !BoryaActionBridge.isPendingHuntConfirm(var4, var0, var5)) {
            double var6 = var2 ? Math.max(48.0, var3.hearRadius) : var3.hearRadius;
            boolean var8 = var5.contains("встава") || var5.contains("проснис") || var5.contains("подъем") || var5.contains("подъём") || var5.contains("разбуд");
            BoryaEntity var9 = BoryaActionBridge.findBoryaForPlayer(var4, var0, var6, var2 || var8);
            if (var9 == null) {
               if (var2) {
                  var0.sendSystemMessage(Component.literal("§e[Боря ИИ] §7Боря слишком далеко (дальше " + Math.round(var6) + " блоков)."));
               }

               return false;
            } else {
               if (var9.isSleeping()) {
                  if (!var8) {
                     if (var2) {
                        var0.sendSystemMessage(Component.literal("§6✦ §eБоря §8» §7тихо сопит во сне... (напиши «вставай», чтобы разбудить)"));
                        return true;
                     }

                     return false;
                  }

                  var9.stopSleeping();
               }

               long var10 = var4.getGameTime();
               if (!var2 && var3.requireNameInMultiplayer) {
                  MinecraftServer var12 = var4.getServer();
                  if (var12 != null && var12.getPlayerCount() > 1) {
                     boolean var13 = isAddressedToBorya(var5, var9);
                     boolean var14 = var9.distanceToSqr(var0) <= 64.0;
                     if (!var13 && !var14) {
                        return false;
                     }
                  }
               }

               long var17 = System.currentTimeMillis();
               UUID var18 = var0.getUUID();
               if (IN_FLIGHT.add(var18)) {
                  long var15 = LAST_REQUEST_MS.getOrDefault(var18, 0L);
                  if (!var2 && var17 - var15 < var3.cooldownMs) {
                     IN_FLIGHT.remove(var18);
                     if (isUrgentInterrupt(var5)) {
                        return false;
                     }

                     BoryaActionBridge.suppressAddonTriggers(var9, var10, 60L);
                     return true;
                  } else {
                     dispatchChatTurn(var0, var4, var9, var1, var2, var3);
                     return true;
                  }
               } else {
                  if (!var2 && isUrgentInterrupt(var5)) {
                     return false;
                  }

                  BoryaActionBridge.suppressAddonTriggers(var9, var10, 200L);
                  PENDING_FOLLOWUP.merge(var18, var1.trim(), (var0x, var1x) -> {
                     String var2x = var0x + ". " + var1x;
                     return (String)(var2x.length() > 260 ? var1x : var2x);
                  });
                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void dispatchChatTurn(ServerPlayer var0, ServerLevel var1, BoryaEntity var2, String var3, boolean var4, BoryaAiConfig var5) {
      UUID var6 = var0.getUUID();
      UUID var7 = var2.getUUID();
      long var8 = var1.getGameTime();
      LAST_REQUEST_MS.put(var6, System.currentTimeMillis());
      BoryaActionBridge.AimSnapshot var10 = BoryaActionBridge.capturePlayerAim(var1, var0);
      String var11 = var5.allowActions ? tryPreExecuteDirectOrder(var2, var1, var0, var3, var10) : null;
      BoryaActionBridge.suppressAddonTriggers(var2, var8, 260L);

      try {
         var2.getLookControl().setLookAt(var0.getX(), var0.getEyeY(), var0.getZ(), 45.0F, 45.0F);
      } catch (Throwable var15) {
      }

      String var12 = BoryaAiMemory.key(var6, var7);
      String var13 = BoryaAiClient.buildWorldContext(var2, var1, var0, var12, var10);
      MinecraftServer var14 = var1.getServer();
      BoryaAiClient.askAsync(var6, var7, var13, var3)
         .whenComplete(
            (var10x, var11x) -> {
               if (var14 == null) {
                  IN_FLIGHT.remove(var6);
                  PENDING_FOLLOWUP.remove(var6);
               } else {
                  var14.execute(
                     () -> {
                        try {
                           if (var0.hasDisconnected() || !var0.isAlive() || var0.level() != var1) {
                              PENDING_FOLLOWUP.remove(var6);
                              return;
                           }

                           BoryaEntity var11xx = var1.getEntity(var7) instanceof BoryaEntity var12x && var12x.isAlive()
                              ? var12x
                              : BoryaActionBridge.findBoryaForPlayer(var1, var0, var5.hearRadius + 8.0);
                           if (var11xx == null) {
                              PENDING_FOLLOWUP.remove(var6);
                              return;
                           }

                           if (var11x != null || var10x == null || !var10x.ok()) {
                              String var29 = var11x != null ? var11x.getMessage() : (var10x != null ? var10x.error() : "нет связи");
                              String var30 = var10x != null && var10x.errorCode() != null ? var10x.errorCode() : "network";
                              BoryaAiConfig.LOGGER.warn("[BoryaAI] Fallback to local chat (code={}, err={})", var30, var29);
                              if ("no_key".equals(var30) || "auth".equals(var30)) {
                                 var0.sendSystemMessage(Component.literal("§c[Боря ИИ] §7" + var29));
                              }

                              PENDING_FOLLOWUP.remove(var6);
                              BoryaAiFallback.handleOfflineFallback(var11xx, var1, var0, var3, var10, var5);
                              return;
                           }

                           if (var10x.savedFact() != null) {
                              BoryaAiConfig.LOGGER.info("[BoryaAI] Memorized fact for {}: {}", var0.getName().getString(), var10x.savedFact());
                           }

                           if (var5.allowActions && var10x.action() != null && !var10x.action().isBlank()) {
                              boolean var27 = var11 != null
                                 && (
                                    var11.equals(var10x.action())
                                       || "come".equals(var11) && "follow".equals(var10x.action())
                                       || "follow".equals(var11) && "come".equals(var10x.action())
                                       || "stay".equals(var11) && "stop".equals(var10x.action())
                                       || "stop".equals(var11) && "stay".equals(var10x.action())
                                 );
                              if (!var27) {
                                 BoryaAiConfig.LOGGER
                                    .info(
                                       "[BoryaAI] Execute action={} param='{}' for player={}",
                                       new Object[]{var10x.action(), var10x.actionParam(), var0.getName().getString()}
                                    );
                                 BoryaActionBridge.clearAddonSuppression(var11xx);
                                 BoryaActionBridge.executeAction(var11xx, var1, var0, var10x.action(), var10x.actionParam(), var10);
                              }

                              if (var10x.secondAction() != null
                                 && !var10x.secondAction().isBlank()
                                 && !var10x.secondAction().equals(var10x.action())
                                 && !var10x.secondAction().equals(var11)) {
                                 BoryaAiConfig.LOGGER
                                    .info(
                                       "[BoryaAI] Execute chained secondAction={} param='{}' for player={}",
                                       new Object[]{var10x.secondAction(), var10x.secondActionParam(), var0.getName().getString()}
                                    );
                                 BoryaActionBridge.executeAction(var11xx, var1, var0, var10x.secondAction(), var10x.secondActionParam(), var10);
                              }
                           }

                           BoryaActionBridge.setAddonSuppression(var11xx, var1.getGameTime(), 20L);
                           BoryaActionBridge.speak(var11xx, var0, var10x.text(), var10x.mood());
                           BoryaActionBridge.playMoodEmote(var11xx, var1, var10x.mood(), var10x.action(), var3);
                           if ((var10x.action() == null || var10x.action().isBlank() || "none".equals(var10x.action()))
                              && !BoryaActionBridge.isBusyWithSceneOrExclusive(var11xx)
                              && !var11xx.isPassenger()
                              && !var11xx.isSleeping()
                              && var11xx.getTarget() == null) {
                              double var28 = var11xx.distanceToSqr(var0);
                              if (var28 > 30.0 && var28 < 256.0) {
                                 try {
                                    var11xx.sendTo(var0.blockPosition());
                                 } catch (Throwable var25) {
                                 }
                              }
                           }
                        } finally {
                           String var19 = PENDING_FOLLOWUP.remove(var6);
                           if (var19 != null && !var19.isBlank() && !var0.hasDisconnected() && var0.isAlive() && var0.level() == var1) {
                              BoryaEntity var20 = var1.getEntity(var7) instanceof BoryaEntity var21 && var21.isAlive()
                                 ? var21
                                 : BoryaActionBridge.findBoryaForPlayer(var1, var0, var5.hearRadius);
                              if (var20 != null) {
                                 dispatchChatTurn(var0, var1, var20, var19, var4, BoryaAiConfig.get());
                                 return;
                              }
                           }

                           IN_FLIGHT.remove(var6);
                        }
                     }
                  );
               }
            }
         );
   }

   public static void sendProactiveAsync(MinecraftServer var0, ServerLevel var1, ServerPlayer var2, UUID var3, String var4, String var5) {
      UUID var6 = var2.getUUID();
      if (IN_FLIGHT.add(var6)) {
         BoryaAiClient.askProactiveAsync(var6, var3, var4, var5).whenComplete((var5x, var6x) -> {
            if (var0 == null) {
               IN_FLIGHT.remove(var6);
            } else {
               var0.execute(() -> {
                  try {
                     if (var6x != null || var5x == null || !var5x.ok()) {
                        return;
                     }

                     if (var2.hasDisconnected() || !var2.isAlive() || var2.level() != var1) {
                        return;
                     }

                     BoryaEntity var6xx = var1.getEntity(var3) instanceof BoryaEntity var7 && var7.isAlive() ? var7 : null;
                     if (var6xx == null || var6xx.isSleeping() || var6xx.вОбмороке() || var6xx.погиб()) {
                        return;
                     }

                     if (!BoryaActionBridge.isBusyWithSceneOrExclusive(var6xx)) {
                        BoryaActionBridge.setAddonSuppression(var6xx, var1.getGameTime(), 25L);
                        BoryaActionBridge.speak(var6xx, var2, var5x.text(), var5x.mood());
                        BoryaActionBridge.playMoodEmote(var6xx, var1, var5x.mood(), null, null);
                        return;
                     }
                  } finally {
                     IN_FLIGHT.remove(var6);
                  }
               });
            }
         });
      }
   }

   private static String tryPreExecuteDirectOrder(BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, BoryaActionBridge.AimSnapshot var4) {
      if (var0 != null && var1 != null && var2 != null && var3 != null && !var3.contains("?")) {
         String var5 = var3.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("[!?,.;:«»\"'()]", " ").replaceAll("\\s+", " ").trim();
         if (!var5.isEmpty() && var5.length() <= 72) {
            boolean var6 = var5.contains("не ") || var5.startsWith("не ");
            if (var5.equals("стой")
               || var5.equals("стоп")
               || var5.equals("боря стой")
               || var5.equals("стой боря")
               || var5.contains("стой тут")
               || var5.contains("стой здесь")
               || var5.contains("жди тут")
               || var5.contains("жди здесь")
               || var5.contains("не ходи за мной")
               || var5.contains("не иди за мной")
               || var5.contains("остановись")
               || var5.contains("хватит работать")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "stay", "", var4);
               return "stay";
            }

            if (var6) {
               return null;
            }

            if (var5.contains("иди за мной")
               || var5.contains("пошли за мной")
               || var5.contains("следуй за мной")
               || var5.contains("пошли со мной")
               || var5.contains("идем со мной")
               || var5.equals("за мной")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "follow", "", var4);
               return "follow";
            }

            if (var5.equals("ко мне")
               || var5.equals("иди сюда")
               || var5.equals("боря сюда")
               || var5.equals("сюда боря")
               || var5.equals("подойди")
               || var5.contains("иди ко мне")
               || var5.contains("подойди ко мне")
               || var5.contains("подойди сюда")
               || var5.contains("беги сюда")
               || var5.contains("беги ко мне")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "come", "", var4);
               return "come";
            }

            if (var5.equals("домой") || var5.contains("иди домой") || var5.contains("беги домой") || var5.contains("вернись домой")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "home", "", var4);
               return "home";
            }

            if (var5.equals("спать") || var5.equals("ложись") || var5.contains("иди спать") || var5.contains("ложись спать")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "sleep", "", var4);
               return "sleep";
            }

            if (var5.contains("на рыбалку") || var5.contains("иди рыбачь") || var5.contains("лови рыбу")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "fish", "", var4);
               return "fish";
            }

            if (var5.contains("в огород") || var5.contains("займись огородом") || var5.contains("собери урожай")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "garden", "", var4);
               return "garden";
            }

            if (var5.contains("покорми животных") || var5.contains("займись животными") || var5.contains("постриги овец")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "herd", "", var4);
               return "herd";
            }

            if (var5.equals("иди в шахту") || var5.equals("сходи в шахту") || var5.equals("боря иди в шахту") || var5.equals("боря сходи в шахту")) {
               BoryaActionBridge.executeAction(var0, var1, var2, "mine", "", var4);
               return "mine";
            }

            if (!var5.equals("фас") && !var5.contains("бей его") && !var5.contains("убей его") && !var5.contains("атакуй")) {
               return null;
            }

            BoryaActionBridge.executeAction(var0, var1, var2, "attack", "", var4);
            return "attack";
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean isUrgentInterrupt(String var0) {
      return var0.equals("стой")
         || var0.equals("стоп")
         || var0.equals("фас")
         || var0.startsWith("стой ")
         || var0.startsWith("стоп ")
         || var0.contains("атакуй")
         || var0.contains("помоги");
   }

   private static boolean isInstantLocalUtility(String var0) {
      if (var0.equals("где ты")
         || var0.equals("ты где")
         || var0.equals("где боря")
         || var0.equals("боря где")
         || var0.equals("боря ау")
         || var0.equals("подсвети себя")) {
         return true;
      } else {
         return var0.startsWith("чанк") || var0.contains("приват") || var0.contains("сундук не трог") || var0.contains("передай ")
            ? true
            : var0.equals("камень") || var0.equals("ножницы") || var0.equals("бумага") || var0.equals("кнб");
      }
   }

   private static boolean isAddressedToBorya(String var0, BoryaEntity var1) {
      if (!var0.contains("боря")
         && !var0.contains("борь")
         && !var0.contains("борис")
         && !var0.contains("кот")
         && !var0.contains("котик")
         && !var0.contains("кис")
         && !var0.contains("напарник")
         && !var0.startsWith("эй ")) {
         if (var1 != null && var1.hasCustomName() && var1.getCustomName() != null) {
            String var2 = var1.getCustomName().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
            if (!var2.isBlank() && var0.contains(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
