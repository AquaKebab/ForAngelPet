package com.boryaaddon.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class BoryaUiThemeConfig {
   public static final String CURRENT_VERSION = "2.9.6";
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CFG_PATH = FabricLoader.getInstance().getConfigDir().resolve("borya_ui_theme.json");
   private static volatile boolean loaded = false;
   private static volatile BoryaUiThemeConfig.UiTheme activeTheme = BoryaUiThemeConfig.UiTheme.CLASSIC;
   private static volatile String lastSeenVersion = "";

   private BoryaUiThemeConfig() {
   }

   private static synchronized void ensureLoaded() {
      if (!loaded) {
         loaded = true;

         try {
            if (Files.isRegularFile(CFG_PATH)) {
               String var0 = Files.readString(CFG_PATH, StandardCharsets.UTF_8);
               BoryaUiThemeConfig.JsonData var1 = (BoryaUiThemeConfig.JsonData)GSON.fromJson(var0, BoryaUiThemeConfig.JsonData.class);
               if (var1 != null) {
                  activeTheme = BoryaUiThemeConfig.UiTheme.byId(var1.theme);
                  lastSeenVersion = var1.lastSeenChangelogVersion != null ? var1.lastSeenChangelogVersion : "";
               }
            }
         } catch (Throwable var2) {
         }
      }
   }

   private static synchronized void save() {
      try {
         Files.createDirectories(CFG_PATH.getParent());
         BoryaUiThemeConfig.JsonData var0 = new BoryaUiThemeConfig.JsonData();
         var0.theme = activeTheme.id;
         var0.lastSeenChangelogVersion = lastSeenVersion;
         Files.writeString(CFG_PATH, GSON.toJson(var0), StandardCharsets.UTF_8);
      } catch (Throwable var1) {
      }
   }

   public static BoryaUiThemeConfig.UiTheme getTheme() {
      if (!loaded) {
         ensureLoaded();
      }

      return activeTheme;
   }

   public static void setTheme(BoryaUiThemeConfig.UiTheme var0) {
      ensureLoaded();
      BoryaUiThemeConfig.UiTheme var1 = var0 == BoryaUiThemeConfig.UiTheme.WINTER ? BoryaUiThemeConfig.UiTheme.WINTER : BoryaUiThemeConfig.UiTheme.CLASSIC;
      if (var1 != activeTheme) {
         activeTheme = var1;
         save();
      }
   }

   public static BoryaUiThemeConfig.UiTheme cycleTheme() {
      ensureLoaded();
      activeTheme = activeTheme.next();
      save();
      return activeTheme;
   }

   public static boolean hasUnreadChangelog() {
      if (!loaded) {
         ensureLoaded();
      }

      return !"2.9.6".equals(lastSeenVersion);
   }

   public static void markChangelogRead() {
      ensureLoaded();
      if (!"2.9.6".equals(lastSeenVersion)) {
         lastSeenVersion = "2.9.6";
         save();
      }
   }

   private static final class JsonData {
      String theme = "classic";
      String lastSeenChangelogVersion = "";
   }

   public enum UiTheme {
      CLASSIC("classic", "Классика", "✦", 16767050, 6088447, 16750159),
      WINTER("winter", "Новогодняя", "❄", 10217727, 16777215, 16767334),
      SAKURA("sakura", "Классика", "✦", 16767050, 6088447, 16750159),
      NETHER("nether", "Классика", "✦", 16767050, 6088447, 16750159),
      COSMOS("cosmos", "Классика", "✦", 16767050, 6088447, 16750159);

      private static final BoryaUiThemeConfig.UiTheme[] SELECTABLE = new BoryaUiThemeConfig.UiTheme[]{CLASSIC, WINTER};
      public final String id;
      public final String ruName;
      public final String symbol;
      public final int accentA;
      public final int accentB;
      public final int highlight;

      public static BoryaUiThemeConfig.UiTheme[] selectable() {
         return (BoryaUiThemeConfig.UiTheme[])SELECTABLE.clone();
      }

      UiTheme(String nullxx, String nullxxx, String nullxxxx, int nullxxxxx, int nullxxxxxx, int nullxxxxxxx) {
         this.id = nullxx;
         this.ruName = nullxxx;
         this.symbol = nullxxxx;
         this.accentA = nullxxxxx;
         this.accentB = nullxxxxxx;
         this.highlight = nullxxxxxxx;
      }

      public BoryaUiThemeConfig.UiTheme next() {
         return this == WINTER ? CLASSIC : WINTER;
      }

      public static BoryaUiThemeConfig.UiTheme byId(String var0) {
         return var0 != null && WINTER.id.equalsIgnoreCase(var0) ? WINTER : CLASSIC;
      }
   }
}
