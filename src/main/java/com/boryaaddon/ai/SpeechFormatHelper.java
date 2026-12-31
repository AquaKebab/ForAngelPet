package com.boryaaddon.ai;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class SpeechFormatHelper {
   private static final Map<UUID, Long> LAST_PING_MS = new ConcurrentHashMap<>();
   private static final long PING_COOLDOWN_MS = 5000L;
   private static final Set<String> CASUAL_LOWER_STARTS = Set.of(
      "эх", "ух", "ой", "ну", "мм", "ммм", "хм", "ладно", "ого", "уф", "фух", "ага", "угу", "блин", "тихо", "мяу", "мур", "кхм", "опа", "эй", "фу", "брр", "ах"
   );
   private static final Map<String, String> PROPER_NOUNS = Map.ofEntries(
      Map.entry("боря", "Боря"),
      Map.entry("бори", "Бори"),
      Map.entry("боре", "Боре"),
      Map.entry("борю", "Борю"),
      Map.entry("борей", "Борей"),
      Map.entry("энд", "Энд"),
      Map.entry("энде", "Энде"),
      Map.entry("энда", "Энда"),
      Map.entry("энду", "Энду"),
      Map.entry("край", "Край"),
      Map.entry("края", "Края"),
      Map.entry("крае", "Крае"),
      Map.entry("ад", "Ад"),
      Map.entry("аду", "Аду"),
      Map.entry("ада", "Ада"),
      Map.entry("незер", "Незер"),
      Map.entry("незере", "Незере"),
      Map.entry("незера", "Незера")
   );

   private SpeechFormatHelper() {
   }

   public static void clearAll() {
      LAST_PING_MS.clear();
   }

   public static boolean isPingReady(ServerPlayer var0) {
      if (var0 == null) {
         return false;
      } else {
         long var1 = System.currentTimeMillis();
         Long var3 = LAST_PING_MS.get(var0.getUUID());
         if (var3 != null && var1 - var3 < 5000L) {
            long var4 = Math.max(1L, (5000L - (var1 - var3) + 999L) / 1000L);
            var0.displayClientMessage(Component.literal("§7Подсветка Бори перезаряжается (" + var4 + " сек)"), true);
            return false;
         } else {
            return true;
         }
      }
   }

   public static void recordPing(ServerPlayer var0) {
      if (var0 != null) {
         LAST_PING_MS.put(var0.getUUID(), System.currentTimeMillis());
      }
   }

   public static boolean canPingHighlight(ServerPlayer var0) {
      if (!isPingReady(var0)) {
         return false;
      }

      recordPing(var0);
      return true;
   }

   public static String formatNaturalCase(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.trim().replaceFirst("^\\s*\\d{1,2}\\)\\s*", "").trim();
         if (var1.isEmpty()) {
            return var0.trim();
         }

         if (isAllCapsShout(var1)) {
            return var1;
         }

         String var2 = extractFirstWord(var1).toLowerCase(Locale.ROOT);
         boolean var3 = var1.startsWith("...") || var1.startsWith("—") || CASUAL_LOWER_STARTS.contains(var2) && !var1.endsWith("!!");
         StringBuilder var4 = new StringBuilder(var1.length());
         int var5 = var1.length();
         boolean var6 = !var3;
         int var7 = 0;

         while (var7 < var5) {
            char var8 = var1.charAt(var7);
            if (Character.isLetter(var8)) {
               int var15 = var7;

               while (var7 < var5 && (Character.isLetter(var1.charAt(var7)) || var1.charAt(var7) == '-')) {
                  var7++;
               }

               String var10 = var1.substring(var15, var7);
               boolean var11 = isWordAllCaps(var10);
               if (var11) {
                  var4.append(var10);
                  var6 = false;
               } else {
                  String var12 = var10.toLowerCase(Locale.ROOT);
                  String var13 = PROPER_NOUNS.get(var12);
                  if (var13 != null) {
                     var4.append(var13);
                  } else if (var6) {
                     var4.append(Character.toUpperCase(var10.charAt(0))).append(var10.substring(1));
                  } else {
                     var4.append(var10);
                  }

                  var6 = false;
               }
            } else {
               var4.append(var8);
               if (var8 == '!' || var8 == '?') {
                  if (var7 + 1 < var5 && var1.charAt(var7 + 1) == ' ') {
                     String var14 = extractFirstWord(var1.substring(var7 + 1)).toLowerCase(Locale.ROOT);
                     var6 = !CASUAL_LOWER_STARTS.contains(var14);
                  }
               } else if (var8 == '.'
                  && (var7 <= 0 || var1.charAt(var7 - 1) != '.')
                  && (var7 + 1 >= var5 || var1.charAt(var7 + 1) != '.')
                  && var7 + 1 < var5
                  && var1.charAt(var7 + 1) == ' ') {
                  String var9 = extractFirstWord(var1.substring(var7 + 1)).toLowerCase(Locale.ROOT);
                  var6 = !CASUAL_LOWER_STARTS.contains(var9);
               }

               var7++;
            }
         }

         return var4.toString();
      } else {
         return var0;
      }
   }

   private static boolean isAllCapsShout(String var0) {
      int var1 = 0;
      int var2 = 0;

      for (int var3 = 0; var3 < var0.length(); var3++) {
         char var4 = var0.charAt(var3);
         if (Character.isLetter(var4)) {
            var1++;
            if (Character.isUpperCase(var4)) {
               var2++;
            }
         }
      }

      return var1 >= 3 && var2 == var1;
   }

   private static boolean isWordAllCaps(String var0) {
      int var1 = 0;
      int var2 = 0;

      for (int var3 = 0; var3 < var0.length(); var3++) {
         char var4 = var0.charAt(var3);
         if (Character.isLetter(var4)) {
            var1++;
            if (Character.isUpperCase(var4)) {
               var2++;
            }
         }
      }

      return var1 >= 2 && var2 == var1;
   }

   private static String extractFirstWord(String var0) {
      int var1 = 0;
      int var2 = var0.length();

      while (var1 < var2 && !Character.isLetter(var0.charAt(var1))) {
         var1++;
      }

      int var3 = var1;

      while (var1 < var2 && Character.isLetter(var0.charAt(var1))) {
         var1++;
      }

      return var0.substring(var3, var1);
   }
}
