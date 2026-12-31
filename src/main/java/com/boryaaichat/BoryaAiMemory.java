package com.boryaaichat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.loader.api.FabricLoader;

public final class BoryaAiMemory {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
   private static final int MAX_FACTS_PER_PAIR = 24;
   private static final int MIN_STORED_TURNS = 40;
   private static final int MAX_RECENT_EVENTS = 8;
   private static final long EVENT_TTL_MS = 300000L;
   private static final Map<String, BoryaAiMemory.ConvData> STORE = new ConcurrentHashMap<>();
   private static final Map<String, Deque<BoryaAiMemory.WorldEvent>> RECENT_EVENTS = new ConcurrentHashMap<>();
   private static final AtomicBoolean LOADED = new AtomicBoolean(false);
   private static final AtomicBoolean DIRTY = new AtomicBoolean(false);
   private static final AtomicBoolean SAVE_SCHEDULED = new AtomicBoolean(false);
   private static final ScheduledExecutorService IO_EXEC = Executors.newSingleThreadScheduledExecutor(var0 -> {
      Thread var1 = new Thread(var0, "borya-ai-memory-io");
      var1.setDaemon(true);
      return var1;
   });

   private BoryaAiMemory() {
   }

   public static String key(UUID var0, UUID var1) {
      return (var0 != null ? var0 : "p") + ":" + (var1 != null ? var1 : "b");
   }

   public static Path memoryPath() {
      return FabricLoader.getInstance().getConfigDir().resolve("borya-ai-memory.json");
   }

   public static void ensureLoaded() {
      if (LOADED.compareAndSet(false, true)) {
         Path var0 = memoryPath();
         if (Files.exists(var0)) {
            try {
               String var1 = Files.readString(var0, StandardCharsets.UTF_8);
               Type var2 = (new TypeToken<Map<String, BoryaAiMemory.ConvData>>() {}).getType();
               Map var3 = (Map)GSON.fromJson(var1, var2);
               if (var3 != null) {
                  for (Entry var5 : var3.entrySet()) {
                     if (var5.getKey() != null && var5.getValue() != null) {
                        BoryaAiMemory.ConvData var6 = (BoryaAiMemory.ConvData)var5.getValue();
                        if (var6.facts == null) {
                           var6.facts = new ArrayList<>();
                        }

                        if (var6.turns == null) {
                           var6.turns = new ArrayList<>();
                        }

                        STORE.put((String)var5.getKey(), var6);
                     }
                  }
               }
            } catch (Throwable var7) {
               BoryaAiConfig.LOGGER.warn("[BoryaAI] Failed to load memory file {}: {}", var0, var7.toString());
            }
         }
      }
   }

   public static String playerProfileKey(UUID var0) {
      return (var0 != null ? var0 : "p") + ":player";
   }

   private static String extractPlayerPrefix(String var0) {
      if (var0 == null) {
         return null;
      }

      int var1 = var0.indexOf(58);
      return var1 <= 0 ? null : var0.substring(0, var1);
   }

   public static List<BoryaAiMemory.StoredTurn> getTurnsSnapshot(String var0) {
      ensureLoaded();
      if (var0 == null) {
         return List.of();
      }

      BoryaAiMemory.ConvData var1 = STORE.get(var0);
      if (var1 != null) {
         synchronized (var1) {
            if (!var1.turns.isEmpty()) {
               return new ArrayList<>(var1.turns);
            }
         }
      }

      String var2 = extractPlayerPrefix(var0);
      if (var2 != null) {
         BoryaAiMemory.ConvData var3 = STORE.get(var2 + ":player");
         if (var3 != null) {
            synchronized (var3) {
               if (!var3.turns.isEmpty()) {
                  int var5 = Math.max(0, var3.turns.size() - 12);
                  return new ArrayList<>(var3.turns.subList(var5, var3.turns.size()));
               }
            }
         }
      }

      return List.of();
   }

   public static String getLastAssistantReply(String var0) {
      ensureLoaded();
      if (var0 == null) {
         return "";
      }

      BoryaAiMemory.ConvData var1 = STORE.get(var0);
      if (var1 == null) {
         return "";
      }

      synchronized (var1) {
         for (int var3 = var1.turns.size() - 1; var3 >= 0; var3--) {
            BoryaAiMemory.StoredTurn var4 = var1.turns.get(var3);
            if (var4 != null && "assistant".equals(var4.role) && var4.content != null && !var4.content.isBlank()) {
               return var4.content;
            }
         }

         return "";
      }
   }

   public static void appendExchange(String var0, String var1, String var2, int var3) {
      ensureLoaded();
      if (var0 != null) {
         int var4 = Math.max(40, var3 * 2);
         appendToBucket(var0, var1, var2, var4);
         String var5 = extractPlayerPrefix(var0);
         if (var5 != null) {
            String var6 = var5 + ":player";
            if (!var6.equals(var0)) {
               appendToBucket(var6, var1, var2, var4);
            }
         }

         markDirty();
      }
   }

   private static void appendToBucket(String var0, String var1, String var2, int var3) {
      BoryaAiMemory.ConvData var4 = STORE.computeIfAbsent(var0, var0x -> new BoryaAiMemory.ConvData());
      synchronized (var4) {
         if (var1 != null && !var1.isBlank()) {
            var4.turns.add(new BoryaAiMemory.StoredTurn("user", var1.trim()));
         }

         if (var2 != null && !var2.isBlank()) {
            var4.turns.add(new BoryaAiMemory.StoredTurn("assistant", var2.trim()));
         }

         while (var4.turns.size() > var3) {
            var4.turns.remove(0);
         }
      }
   }

   public static void appendAssistantOnly(String var0, String var1, int var2) {
      ensureLoaded();
      if (var0 != null && var1 != null && !var1.isBlank()) {
         BoryaAiMemory.ConvData var3 = STORE.computeIfAbsent(var0, var0x -> new BoryaAiMemory.ConvData());
         int var4 = Math.max(2, var2 * 2);
         synchronized (var3) {
            var3.turns.add(new BoryaAiMemory.StoredTurn("assistant", var1.trim()));

            while (var3.turns.size() > var4) {
               var3.turns.remove(0);
            }
         }

         markDirty();
      }
   }

   public static String extractAndStoreUserMemories(String var0, String var1) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         String var2 = var1.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
         String var3 = var2.toLowerCase(Locale.ROOT).replace('ё', 'е');
         String[] var4 = new String[]{
            "запомни что ", "запомни, что ", "запомни ", "не забудь что ", "не забудь, что ", "не забудь ", "запиши что ", "запиши, что ", "запиши "
         };

         for (String var8 : var4) {
            int var9 = var3.indexOf(var8);
            if (var9 >= 0) {
               String var10 = var2.substring(var9 + var8.length()).replaceAll("^[.,:;\\-\\s]+", "").trim();
               if (var10.length() >= 3 && var10.length() <= 140 && addFact(var0, var10)) {
                  return var10;
               }
            }
         }

         int var11 = var3.indexOf("меня зовут ");
         if (var11 >= 0) {
            String var12 = var2.substring(var11 + "меня зовут ".length()).trim();
            String[] var13 = var12.split("[,.!?\\s]+");
            if (var13.length > 0 && var13[0].length() >= 2 && var13[0].length() <= 24) {
               String var14 = "Игрока зовут " + var13[0];
               if (addFact(var0, var14)) {
                  return var14;
               }
            }
         }

         return (var3.contains("я люблю ") || var3.contains("мой любим") || var3.contains("моя любим")) && var2.length() <= 110 && addFact(var0, var2)
            ? var2
            : null;
      } else {
         return null;
      }
   }

   public static boolean addFact(String var0, String var1) {
      ensureLoaded();
      if (var0 != null && var1 != null) {
         String var2 = var1.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
         if (var2.length() < 3) {
            return false;
         }

         if (var2.length() > 120) {
            var2 = var2.substring(0, 120).trim();
         }

         String var3 = var2.toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (!var3.equals("факт")
            && !var3.equals("короткий факт")
            && !var3.equals("none")
            && !var3.equals("пусто")
            && !var3.startsWith("факт до")
            && !var3.startsWith("обожает лосос")
            && !var3.startsWith("боря ")
            && !var3.startsWith("недавно ставил")
            && !var3.startsWith("недавноставил")
            && !var3.startsWith("сломал блок")
            && !var3.startsWith("поставил ")) {
            addFactToBucket(var0, var2, var3);
            String var4 = extractPlayerPrefix(var0);
            if (var4 != null) {
               String var5 = var4 + ":player";
               if (!var5.equals(var0)) {
                  addFactToBucket(var5, var2, var3);
               }
            }

            markDirty();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void addFactToBucket(String var0, String var1, String var2) {
      BoryaAiMemory.ConvData var3 = STORE.computeIfAbsent(var0, var0x -> new BoryaAiMemory.ConvData());
      synchronized (var3) {
         boolean var5 = var2.startsWith("имя") || var2.contains("зовут ");

         for (int var6 = var3.facts.size() - 1; var6 >= 0; var6--) {
            String var7 = var3.facts.get(var6);
            String var8 = var7.toLowerCase(Locale.ROOT).replace('ё', 'е');
            if (var8.equals(var2) || var8.contains(var2) || var2.contains(var8)) {
               var3.facts.remove(var6);
            } else if (var5 && (var8.startsWith("имя ") || var8.contains("зовут "))) {
               var3.facts.remove(var6);
            }
         }

         var3.facts.add(var1);

         while (var3.facts.size() > 24) {
            var3.facts.remove(0);
         }
      }
   }

   public static List<String> getFactsSnapshot(String var0) {
      ensureLoaded();
      if (var0 == null) {
         return List.of();
      }

      BoryaAiMemory.ConvData var1 = STORE.get(var0);
      if (var1 == null) {
         return List.of();
      }

      synchronized (var1) {
         return new ArrayList<>(var1.facts);
      }
   }

   public static List<String> getFactsForPlayer(UUID var0) {
      ensureLoaded();
      if (var0 == null) {
         return List.of();
      }

      String var1 = var0.toString() + ":";
      LinkedHashSet var2 = new LinkedHashSet();
      BoryaAiMemory.ConvData var3 = STORE.get(playerProfileKey(var0));
      if (var3 != null) {
         synchronized (var3) {
            var2.addAll(var3.facts);
         }
      }

      for (Entry var5 : STORE.entrySet()) {
         if (((String)var5.getKey()).startsWith(var1)) {
            BoryaAiMemory.ConvData var6 = (BoryaAiMemory.ConvData)var5.getValue();
            synchronized (var6) {
               var2.addAll(var6.facts);
            }
         }
      }

      return new ArrayList<>(var2);
   }

   public static int turnCountForPlayer(UUID var0) {
      ensureLoaded();
      if (var0 == null) {
         return 0;
      }

      String var1 = var0.toString() + ":";
      int var2 = 0;

      for (Entry var4 : STORE.entrySet()) {
         if (((String)var4.getKey()).startsWith(var1)) {
            BoryaAiMemory.ConvData var5 = (BoryaAiMemory.ConvData)var4.getValue();
            synchronized (var5) {
               var2 += var5.turns.size();
            }
         }
      }

      return var2;
   }

   public static int totalFactCount() {
      ensureLoaded();
      int var0 = 0;

      for (BoryaAiMemory.ConvData var2 : STORE.values()) {
         synchronized (var2) {
            var0 += var2.facts.size();
         }
      }

      return var0;
   }

   public static void recordEvent(String var0, String var1) {
      if (var0 != null && var1 != null && !var1.isBlank()) {
         long var2 = System.currentTimeMillis();
         Deque var4 = RECENT_EVENTS.computeIfAbsent(var0, var0x -> new ArrayDeque<>());
         synchronized (var4) {
            while (!var4.isEmpty() && var2 - ((BoryaAiMemory.WorldEvent)var4.peekFirst()).tsMs() > 300000L) {
               var4.removeFirst();
            }

            for (BoryaAiMemory.WorldEvent var7 : var4) {
               if (var7.text().equals(var1) && var2 - var7.tsMs() < 45000L) {
                  return;
               }
            }

            var4.addLast(new BoryaAiMemory.WorldEvent(var2, var1));

            while (var4.size() > 8) {
               var4.removeFirst();
            }
         }
      }
   }

   public static List<String> getRecentEvents(String var0) {
      if (var0 == null) {
         return List.of();
      }

      Deque var1 = RECENT_EVENTS.get(var0);
      if (var1 == null) {
         return List.of();
      }

      long var2 = System.currentTimeMillis();
      ArrayList var4 = new ArrayList();
      synchronized (var1) {
         while (!var1.isEmpty() && var2 - ((BoryaAiMemory.WorldEvent)var1.peekFirst()).tsMs() > 300000L) {
            var1.removeFirst();
         }

         for (BoryaAiMemory.WorldEvent var7 : var1) {
            var4.add(var7.text());
         }

         return var4;
      }
   }

   public static void clearRuntimeEvents() {
      RECENT_EVENTS.clear();
   }

   public static void clearHistoryForPlayer(UUID var0, boolean var1) {
      ensureLoaded();
      if (var0 != null) {
         String var2 = var0.toString() + ":";
         boolean var3 = false;

         for (Entry var5 : STORE.entrySet()) {
            if (((String)var5.getKey()).startsWith(var2)) {
               BoryaAiMemory.ConvData var6 = (BoryaAiMemory.ConvData)var5.getValue();
               synchronized (var6) {
                  if (!var6.turns.isEmpty()) {
                     var6.turns.clear();
                     var3 = true;
                  }

                  if (var1 && !var6.facts.isEmpty()) {
                     var6.facts.clear();
                     var3 = true;
                  }
               }
            }
         }

         if (var3) {
            markDirty();
         }
      }
   }

   public static void clearAll(boolean var0) {
      ensureLoaded();
      if (var0) {
         STORE.clear();
         RECENT_EVENTS.clear();
      } else {
         for (BoryaAiMemory.ConvData var2 : STORE.values()) {
            synchronized (var2) {
               var2.turns.clear();
            }
         }
      }

      markDirty();
   }

   private static void markDirty() {
      DIRTY.set(true);
      if (SAVE_SCHEDULED.compareAndSet(false, true)) {
         IO_EXEC.schedule(() -> {
            SAVE_SCHEDULED.set(false);
            if (DIRTY.compareAndSet(true, false)) {
               writeToDisk();
            }
         }, 1500L, TimeUnit.MILLISECONDS);
      }
   }

   public static void flushNow() {
      if (DIRTY.compareAndSet(true, false)) {
         writeToDisk();
      }
   }

   private static void writeToDisk() {
      Path var0 = memoryPath();

      try {
         LinkedHashMap var1 = new LinkedHashMap();

         for (Entry var3 : STORE.entrySet()) {
            BoryaAiMemory.ConvData var4 = (BoryaAiMemory.ConvData)var3.getValue();
            BoryaAiMemory.ConvData var5 = new BoryaAiMemory.ConvData();
            synchronized (var4) {
               if (var4.facts.isEmpty() && var4.turns.isEmpty()) {
                  continue;
               }

               var5.facts = new ArrayList<>(var4.facts);
               var5.turns = new ArrayList<>(var4.turns);
            }

            var1.put((String)var3.getKey(), var5);
         }

         if (var0.getParent() != null) {
            Files.createDirectories(var0.getParent());
         }

         Files.writeString(var0, GSON.toJson(var1), StandardCharsets.UTF_8);
      } catch (Throwable var9) {
         BoryaAiConfig.LOGGER.warn("[BoryaAI] Failed to save memory {}: {}", var0, var9.toString());
      }
   }

   public static final class ConvData {
      public List<String> facts = new ArrayList<>();
      public List<BoryaAiMemory.StoredTurn> turns = new ArrayList<>();
   }

   public static final class StoredTurn {
      public String role;
      public String content;

      public StoredTurn() {
      }

      public StoredTurn(String var1, String var2) {
         this.role = var1;
         this.content = var2;
      }
   }

   private record WorldEvent(long tsMs, String text) {
   }
}
