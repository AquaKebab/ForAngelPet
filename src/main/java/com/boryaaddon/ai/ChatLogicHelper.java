package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;

public final class ChatLogicHelper {
   private static final String[] NAME_CALL_REPLIES = new String[]{"а? что случилось?", "да, я тут! чего надо?", "слушаю тебя!", "мяу? звал?"};
   private static final String[] DONT_UNDERSTAND_REPLIES = new String[]{
      "эээ... я не понял, о чём ты",
      "чё-то я тебя не понял, скажи попроще",
      "я не понимаю, о чём речь...",
      "прости, не понял — повтори по-простому",
      "хм, не разобрал... я ж кот, мне попроще надо",
      "не понимаю, что ты имеешь в виду"
   };
   private static final Set<String> CALL_ONLY_WORDS = Set.of(
      "боря", "борь", "борис", "барсик", "кот", "котяра", "котейка", "эй", "слушай", "алло", "ау", "ты", "тут", "здесь", "слышишь", "меня", "ну"
   );
   private static final Map<UUID, List<Integer>> CONFUSED_BAGS = new ConcurrentHashMap<>();
   private static final Random RNG = new Random();

   private ChatLogicHelper() {
   }

   public static int scoreMatch(String var0, String[] var1, String[] var2, String[] var3) {
      if (var0 != null && !var0.isEmpty()) {
         int var4 = 0;
         if (var2 != null) {
            for (String var8 : var2) {
               if (var8 != null && !var8.isEmpty() && containsWholePhrase(var0, var8)) {
                  var4 = Math.max(var4, 16 + var8.length());
               }
            }
         }

         if (var3 != null && var1 != null) {
            for (String var16 : var1) {
               if (var16 != null && var16.length() >= 2) {
                  for (String var12 : var3) {
                     if (var12 != null && !var12.isEmpty()) {
                        if (var12.length() <= 3) {
                           if (var16.equals(var12)) {
                              var4 = Math.max(var4, 10 + var12.length());
                           }
                        } else if (var16.startsWith(var12) && var16.length() <= var12.length() + 5) {
                           var4 = Math.max(var4, 8 + var12.length());
                        }
                     }
                  }
               }
            }
         }

         return var4;
      } else {
         return 0;
      }
   }

   private static boolean containsWholePhrase(String var0, String var1) {
      int var2 = 0;
      int var3 = var1.length();
      int var4 = var0.length();

      while (true) {
         int var5 = var0.indexOf(var1, var2);
         if (var5 < 0) {
            return false;
         }

         boolean var6 = var5 == 0 || !Character.isLetterOrDigit(var0.charAt(var5 - 1));
         int var7 = var5 + var3;
         boolean var8 = var7 >= var4 || !Character.isLetterOrDigit(var0.charAt(var7));
         if (var6 && (var8 || var1.indexOf(32) >= 0 && var3 >= 6)) {
            return true;
         }

         var2 = var5 + 1;
      }
   }

   public static void handleFallback(BoryaEntity var0, ServerPlayer var1, String var2, String[] var3, boolean var4, boolean var5) {
      if (var0 != null && var1 != null) {
         Vec3 var6 = var1.getEyePosition();
         if (var5 && isPureNameCall(var3)) {
            String var9 = NAME_CALL_REPLIES[RNG.nextInt(NAME_CALL_REPLIES.length)];
            AddonSpeech.speakExact(var0, var9, "вопрос", 6, null, var6);
         } else {
            int var7 = nextConfusedIndex(var0.getUUID());
            String var8 = DONT_UNDERSTAND_REPLIES[var7];
            AddonSpeech.speakExact(var0, var8, "вопрос", 4, null, var6);
         }
      }
   }

   private static boolean isPureNameCall(String[] var0) {
      if (var0 != null && var0.length != 0 && var0.length <= 3) {
         for (String var4 : var0) {
            if (var4 != null && !var4.isEmpty() && !CALL_ONLY_WORDS.contains(var4)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static int nextConfusedIndex(UUID var0) {
      List var1 = CONFUSED_BAGS.computeIfAbsent(var0, var0x -> new ArrayList<>());
      if (var1.isEmpty()) {
         for (int var2 = 0; var2 < DONT_UNDERSTAND_REPLIES.length; var2++) {
            var1.add(var2);
         }

         Collections.shuffle(var1, RNG);
      }

      return (Integer)var1.remove(var1.size() - 1);
   }
}
