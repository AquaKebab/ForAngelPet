package com.boryaaddon.client;

import com.boryaaddon.network.BoryaUpdate28Network;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class BoryaFourthWallClient {
   private static final ExecutorService SCAN_EXEC = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "Borya-4thWall-Allowlist");
      var1.setDaemon(true);
      return var1;
   });
   private static final Map<String, Long> EVENT_COOLDOWNS_MS = new ConcurrentHashMap<>();
   private static final Set<String> ONCE_PER_SESSION = ConcurrentHashMap.newKeySet();
   private static volatile boolean scanInFlight = false;
   private static volatile long lastScanStartMs = 0L;
   private static volatile long lastGlobalSpeakMs = 0L;
   private static volatile String pendingQueuedEvent = null;
   private static int clearScreenTicks = 0;
   private static boolean consentShownThisSession = false;
   private static boolean prevWindowFocused = true;
   private static long unfocusedSinceMs = 0L;

   private BoryaFourthWallClient() {
   }

   public static void resetSession() {
      EVENT_COOLDOWNS_MS.clear();
      ONCE_PER_SESSION.clear();
      pendingQueuedEvent = null;
      clearScreenTicks = 0;
      consentShownThisSession = false;
      prevWindowFocused = true;
      unfocusedSinceMs = 0L;
   }

   public static void tick(Minecraft var0) {
   }

   private static void runAllowlistedProcessScan() {
      try {
         if (BoryaFourthWallConfig.isEnabled()) {
            HashSet var0 = new HashSet();
            ProcessHandle.allProcesses()
               .forEach(
                  var1 -> {
                     try {
                        String var2 = var1.info().command().orElse(null);
                        if (var2 == null || var2.isEmpty()) {
                           return;
                        }

                        int var3 = Math.max(var2.lastIndexOf(47), var2.lastIndexOf(92));
                        String var4x = (var3 >= 0 ? var2.substring(var3 + 1) : var2).toLowerCase(Locale.ROOT);
                        if ("obs64.exe".equals(var4x)
                           || "obs32.exe".equals(var4x)
                           || "obs.exe".equals(var4x)
                           || "bandicam.exe".equals(var4x)
                           || "medal.exe".equals(var4x)
                           || "streamlabs obs.exe".equals(var4x)) {
                           var0.add("obs");
                        } else if ("discord.exe".equals(var4x) || "discordptb.exe".equals(var4x) || "discordcanary.exe".equals(var4x)) {
                           var0.add("discord");
                        } else if ("telegram.exe".equals(var4x)) {
                           var0.add("telegram");
                        } else if ("spotify.exe".equals(var4x) || "yandexmusic.exe".equals(var4x)) {
                           var0.add("music");
                        }
                     } catch (Throwable var5x) {
                     }
                  }
               );
            if (var0.contains("obs") && var0.contains("discord") && !ONCE_PER_SESSION.contains("obs_and_discord")) {
               pendingQueuedEvent = "obs_and_discord";
               return;
            }

            if (var0.contains("obs") && !ONCE_PER_SESSION.contains("obs_running")) {
               pendingQueuedEvent = "obs_running";
               return;
            }

            if (var0.contains("discord") && !ONCE_PER_SESSION.contains("discord_running")) {
               pendingQueuedEvent = "discord_running";
               return;
            }

            if (var0.contains("telegram") && !ONCE_PER_SESSION.contains("telegram_running")) {
               pendingQueuedEvent = "telegram_running";
               return;
            }

            if (var0.contains("music") && !ONCE_PER_SESSION.contains("music_running")) {
               pendingQueuedEvent = "music_running";
            }

            return;
         }
      } catch (Throwable var4) {
         return;
      } finally {
         scanInFlight = false;
      }
   }

   private static boolean tryEmitEvent(String var0, long var1) {
      if (!BoryaFourthWallConfig.isEnabled()) {
         return false;
      }

      if (var1 - lastGlobalSpeakMs < 180000L) {
         return false;
      }

      long var3 = "returned_from_alttab".equals(var0) ? 600000L : 1800000L;
      long var5 = EVENT_COOLDOWNS_MS.getOrDefault(var0, 0L);
      if (var1 < var5) {
         return false;
      }

      if (!ClientPlayNetworking.canSend(BoryaUpdate28Network.FourthWallEventPayload.TYPE)) {
         return false;
      }

      lastGlobalSpeakMs = var1;
      EVENT_COOLDOWNS_MS.put(var0, var1 + var3);
      if ("obs_and_discord".equals(var0)
         || "obs_running".equals(var0)
         || "discord_running".equals(var0)
         || "telegram_running".equals(var0)
         || "music_running".equals(var0)) {
         ONCE_PER_SESSION.add(var0);
      }

      ClientPlayNetworking.send(new BoryaUpdate28Network.FourthWallEventPayload(var0));
      return true;
   }
}
