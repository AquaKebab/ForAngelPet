package com.boryaaddon.client;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_310;

public final class BoryaDiaryClient {
   private static boolean pendingBetaPrompt = false;
   private static int betaPromptDelayTicks = 0;
   public static volatile boolean betaEnabled = false;
   public static volatile long worldDay = 1L;
   public static volatile long firstMeetDay = 1L;
   public static volatile int totalPets = 0;
   public static volatile int totalGifts = 0;
   public static volatile int mobsDefeated = 0;
   public static volatile int diamondsFound = 0;
   public static volatile Map<String, Long> unlockedChapters = new LinkedHashMap<>();
   public static volatile List<String> likedItems = new ArrayList<>();
   public static volatile List<String> dislikedItems = new ArrayList<>();

   private BoryaDiaryClient() {
   }

   public static void clearAll() {
      pendingBetaPrompt = false;
      betaPromptDelayTicks = 0;
      betaEnabled = false;
      worldDay = 1L;
      firstMeetDay = 1L;
      totalPets = 0;
      totalGifts = 0;
      mobsDefeated = 0;
      diamondsFound = 0;
      unlockedChapters = new LinkedHashMap<>();
      likedItems = new ArrayList<>();
      dislikedItems = new ArrayList<>();
   }

   public static void onBetaPromptPacket() {
      pendingBetaPrompt = true;
      betaPromptDelayTicks = 4;
   }

   public static void onDiarySyncPacket(BoryaPetNetwork.DiarySyncPayload var0) {
      if (var0 != null) {
         betaEnabled = var0.betaEnabled();
         worldDay = Math.max(1L, var0.worldDay());
         firstMeetDay = Math.max(1L, var0.firstMeetDay());
         totalPets = Math.max(0, var0.totalPets());
         totalGifts = Math.max(0, var0.totalGifts());
         mobsDefeated = Math.max(0, var0.mobsDefeated());
         diamondsFound = Math.max(0, var0.diamondsFound());
         LinkedHashMap var1 = new LinkedHashMap();
         List var2 = var0.unlockedIds();
         List var3 = var0.unlockedDays();
         int var4 = Math.min(var2.size(), var3.size());

         for (int var5 = 0; var5 < var4; var5++) {
            var1.put((String)var2.get(var5), (Long)var3.get(var5));
         }

         unlockedChapters = var1;
         likedItems = new ArrayList<>(var0.likedItems());
         dislikedItems = new ArrayList<>(var0.dislikedItems());
         if (var0.openScreen()) {
            class_310 var6 = class_310.method_1551();
            if (var6 != null && var6.field_1724 != null) {
               var6.method_1507(new BoryaDiaryScreen());
            }
         }
      }
   }

   public static void tickClient(class_310 var0) {
      if (pendingBetaPrompt && var0 != null && var0.field_1724 != null && var0.field_1687 != null) {
         if (var0.field_1755 == null) {
            if (betaPromptDelayTicks > 0) {
               betaPromptDelayTicks--;
            } else {
               pendingBetaPrompt = false;
               var0.method_1507(new BoryaBetaChoiceScreen());
            }
         }
      }
   }
}
