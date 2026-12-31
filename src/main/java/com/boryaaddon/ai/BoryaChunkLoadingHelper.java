package com.boryaaddon.ai;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaChunkLoadingHelper {
   private static final String CONFIG_FILE = "borya_chunk_radius.txt";
   private static final int DEFAULT_RADIUS = 0;
   private static final Map<UUID, Long> LAST_CHAT_TICK = new ConcurrentHashMap<>();
   private static final Set<UUID> RELEASED_TICKETS = ConcurrentHashMap.newKeySet();
   private static volatile boolean loaded = false;
   private static volatile int cachedRadius = 0;

   private BoryaChunkLoadingHelper() {
   }

   public static void clearAll() {
      LAST_CHAT_TICK.clear();
      RELEASED_TICKETS.clear();
   }

   public static boolean needsTicketRelease(BoryaEntity var0) {
      return var0 != null && RELEASED_TICKETS.add(var0.getUUID());
   }

   public static int getRadius() {
      if (!loaded) {
         synchronized (BoryaChunkLoadingHelper.class) {
            if (!loaded) {
               cachedRadius = readConfig();
               loaded = true;
            }
         }
      }

      return cachedRadius;
   }

   public static boolean isEnabled() {
      return getRadius() > 0;
   }

   public static void setRadius(int var0) {
      int var1 = Math.max(0, Math.min(3, var0));
      cachedRadius = var1;
      loaded = true;
      RELEASED_TICKETS.clear();
      writeConfig(var1);
   }

   public static String getWheelLabel() {
      int var0 = getRadius();
      return var0 <= 0 ? "Чанки: выкл" : "Чанки: " + var0;
   }

   public static String getWheelHint() {
      int var0 = getRadius();
      return var0 <= 0 ? "Прогрузка чанков выключена (максимум FPS)" : "Боря держит активными чанки в радиусе " + var0 + " (нажми для смены)";
   }

   public static void cycleRadius(ServerLevel var0, BoryaEntity var1, ServerPlayer var2) {
      int var3 = getRadius();
      int var4 = (var3 + 1) % 4;
      setRadius(var4);
      if (var1 != null && var2 != null && !BoryaCombatHelper.isIncapacitated(var1)) {
         String var5;
         if (var4 <= 0) {
            var5 = "Отключил свою прогрузку чанков, теперь экономия FPS!";
         } else if (var4 == 1) {
            var5 = "Снизил прогрузку чанков до радиуса 1, так легче для компьютера!";
         } else if (var4 == 2) {
            var5 = "Стандартный радиус прогрузки чанков: 2!";
         } else {
            var5 = "Включил широкий радиус прогрузки чанков: 3!";
         }

         AddonSpeech.speakExact(var1, var5, "спокойно", 8, null, var2.getEyePosition());
      }
   }

   public static boolean isChunkChatCommand(String var0) {
      return var0 != null && !var0.isEmpty()
         ? var0.equals("прогрузка чанков")
            || var0.equals("чанки выкл")
            || var0.equals("чанки 0")
            || var0.equals("чанки 1")
            || var0.equals("чанки 2")
            || var0.equals("чанки 3")
            || var0.equals("выключи чанки")
            || var0.equals("отключи чанки")
            || var0.equals("включи чанки")
         : false;
   }

   public static void tryHandleChat(ServerLevel var0, ServerPlayer var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaMultiplayerHelper.findOwnedBorya(var0, var1, 32.0);
         if (var3 == null) {
            BoryaEntity var4 = BoryaCookingHelper.findNearestBorya(var0, var1, 32.0);
            if (var4 != null && !BoryaMultiplayerHelper.isOwnedByOther(var4, var1)) {
               var3 = var4;
            }
         }

         if (var3 != null && !BoryaCombatHelper.isIncapacitated(var3)) {
            long var9 = var0.getGameTime();
            Long var6 = LAST_CHAT_TICK.put(var3.getUUID(), var9);
            if (var6 == null || var9 - var6 >= 10L) {
               int var7;
               if (var2.contains("выкл") || var2.contains("откл") || var2.endsWith("0")) {
                  var7 = 0;
               } else if (var2.endsWith("1")) {
                  var7 = 1;
               } else if (var2.endsWith("2") || var2.equals("включи чанки")) {
                  var7 = 2;
               } else if (var2.endsWith("3")) {
                  var7 = 3;
               } else {
                  var7 = (getRadius() + 1) % 4;
               }

               setRadius(var7);
               String var8 = var7 <= 0 ? "Прогрузку чанков выключил, FPS скажет спасибо!" : "Поставил радиус прогрузки чанков на " + var7 + "!";
               AddonSpeech.speakExact(var3, var8, "спокойно", 8, null, var1.getEyePosition());
            }
         }
      }
   }

   private static int readConfig() {
      try {
         Path var0 = FabricLoader.getInstance().getConfigDir().resolve("borya_chunk_radius.txt");
         if (Files.exists(var0)) {
            String var1 = Files.readString(var0, StandardCharsets.UTF_8).trim();
            int var2 = Integer.parseInt(var1);
            return Math.max(0, Math.min(3, var2));
         }
      } catch (Throwable var3) {
      }

      return 0;
   }

   private static void writeConfig(int var0) {
      try {
         Path var1 = FabricLoader.getInstance().getConfigDir();
         Files.createDirectories(var1);
         Path var2 = var1.resolve("borya_chunk_radius.txt");
         Files.writeString(var2, Integer.toString(var0), StandardCharsets.UTF_8);
      } catch (Throwable var3) {
      }
   }
}
