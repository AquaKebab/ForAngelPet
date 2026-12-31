package com.boryaaddon.client;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public final class MenuDecor {
   public static final int MODE_COLOR = 0;
   public static final int MODE_GOLD = 1;
   public static final int MODE_ICE = 2;
   public static final int MODE_STEADY = 3;
   public static final int MODE_OFF = 4;
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("borya-menu-effects.txt");
   private static volatile int mode = loadMode();

   private static int loadMode() {
      try {
         String var0 = Files.readString(FILE).trim().toLowerCase(Locale.ROOT);

         return switch (var0) {
            case "off" -> 4;
            case "gold" -> 1;
            case "ice" -> 2;
            case "steady" -> 3;
            default -> 0;
         };
      } catch (NoSuchFileException var3) {
         return 0;
      } catch (IOException var4) {
         System.getLogger("boryaaddon").log(Level.WARNING, "Reading menu effects", var4);
         return 0;
      }
   }

   private static String serialize(int var0) {
      return switch (var0) {
         case 1 -> "gold";
         case 2 -> "ice";
         case 3 -> "steady";
         case 4 -> "off";
         default -> "on";
      };
   }

   public static int mode() {
      return mode;
   }

   public static String modeLabel() {
      return switch (mode) {
         case 1 -> "Золотая";
         case 2 -> "Ледяная";
         case 3 -> "Ровная";
         case 4 -> "Выкл";
         default -> "Цветная";
      };
   }

   public static boolean enabled() {
      return mode != 4 && mode != 3;
   }

   public static boolean garlandVisible() {
      return mode != 4;
   }

   private static synchronized boolean saveMode(int var0) {
      Path var1 = null;

      try {
         Files.createDirectories(FILE.getParent());
         var1 = Files.createTempFile(FILE.getParent(), "borya-menu-", ".tmp");
         Files.writeString(var1, serialize(var0));

         try {
            Files.move(var1, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var14) {
            Files.move(var1, FILE, StandardCopyOption.REPLACE_EXISTING);
         }

         mode = var0;
         return true;
      } catch (IOException var15) {
         System.getLogger("boryaaddon").log(Level.WARNING, "Saving menu effects", var15);
         return false;
      } finally {
         if (var1 != null) {
            try {
               Files.deleteIfExists(var1);
            } catch (IOException var13) {
            }
         }
      }
   }

   static synchronized boolean cycleMode() {
      return saveMode((mode + 1) % 5);
   }

   static synchronized boolean toggle() {
      return saveMode(mode == 4 ? 0 : 4);
   }
}
