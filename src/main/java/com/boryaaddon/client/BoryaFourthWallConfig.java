package com.boryaaddon.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class BoryaFourthWallConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("borya_fourth_wall.json");
   private static volatile boolean loaded = false;
   private static volatile boolean consentDecided = false;
   private static volatile boolean enabled = false;

   private BoryaFourthWallConfig() {
   }

   public static synchronized void load() {
      if (!loaded) {
         loaded = true;

         try {
            if (Files.isRegularFile(CONFIG_PATH)) {
               String var0 = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
               BoryaFourthWallConfig.JsonData var1 = (BoryaFourthWallConfig.JsonData)GSON.fromJson(var0, BoryaFourthWallConfig.JsonData.class);
               if (var1 != null) {
                  consentDecided = var1.consentDecided;
                  enabled = var1.enabled;
               }
            }
         } catch (Throwable var2) {
            consentDecided = false;
            enabled = false;
         }
      }
   }

   public static synchronized void save() {
      loaded = true;

      try {
         Files.createDirectories(CONFIG_PATH.getParent());
         BoryaFourthWallConfig.JsonData var0 = new BoryaFourthWallConfig.JsonData();
         var0.consentDecided = consentDecided;
         var0.enabled = enabled;
         Files.writeString(CONFIG_PATH, GSON.toJson(var0), StandardCharsets.UTF_8);
      } catch (Throwable var1) {
      }
   }

   public static boolean isConsentDecided() {
      if (!loaded) {
         load();
      }

      return consentDecided;
   }

   public static boolean isEnabled() {
      if (!loaded) {
         load();
      }

      return enabled;
   }

   public static synchronized void setChoice(boolean var0) {
      consentDecided = true;
      enabled = var0;
      save();
   }

   public static synchronized void resetPrompt() {
      consentDecided = false;
      enabled = false;
      save();
   }

   private static final class JsonData {
      boolean consentDecided;
      boolean enabled;
   }
}
