package com.boryaaddon.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

final class WardrobeShelf {
   static final String FILE = "borya-outfits-v1.properties";
   private final Path file;
   private final int[] slots = new int[]{-1, -1, -1};
   private boolean readable = true;

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   WardrobeShelf(Path file) {
      this.file = file;

      try {
         if (Files.notExists(file)) {
            return;
         }

         if (Files.size(file) > 4096L) {
            this.readable = false;
            return;
         }

         Properties data = new Properties();
         Throwable i = null;
         String text = null;

         try {
            InputStream input = Files.newInputStream(file);

            try {
               data.load(input);
            } finally {
               if (input != null) {
                  input.close();
               }
            }
         } catch (Throwable var13) {
            if (i == null) {
               i = var13;
            } else if (i != var13) {
               i.addSuppressed(var13);
            }

            throw i;
         }

         for (int ix = 0; ix < this.slots.length; ix++) {
            text = data.getProperty("look." + (ix + 1));
            if (text != null) {
               int value = Integer.parseInt(text.trim());
               if (WardrobeDraft.normalize(value) != value) {
                  this.readable = false;
               } else {
                  this.slots[ix] = value;
               }
            }
         }
      } catch (IOException | RuntimeException var14) {
         this.readable = false;
      }
   }

   int get(int index) {
      return this.slots[index];
   }

   // $VF: Could not inline inconsistent finally blocks
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   boolean save(int index, int value) {
      if (this.readable && index >= 0 && index < this.slots.length && value == WardrobeDraft.normalize(value)) {
         Path tmp = null;

         try {
            Path dir = this.file.getParent();
            Files.createDirectories(dir);
            Properties data = new Properties();

            for (int i = 0; i < this.slots.length; i++) {
               int v = i == index ? value : this.slots[i];
               if (v >= 0) {
                  data.setProperty("look." + (i + 1), Integer.toString(v));
               }
            }

            tmp = Files.createTempFile(dir, "borya-outfits-", ".tmp");
            Throwable var36 = null;
            Object var37 = null;

            try {
               OutputStream out = Files.newOutputStream(tmp);

               try {
                  data.store(out, "Borya wardrobe | look = garments + palette * 1024");
               } finally {
                  if (out != null) {
                     out.close();
                  }
               }
            } catch (Throwable var33) {
               if (var36 == null) {
                  var36 = var33;
               } else if (var36 != var33) {
                  var36.addSuppressed(var33);
               }

               throw var36;
            }

            try {
               Files.move(tmp, this.file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException var31) {
               Files.move(tmp, this.file, StandardCopyOption.REPLACE_EXISTING);
            }

            this.slots[index] = value;
            return true;
         } catch (IOException | RuntimeException var34) {
         } finally {
            if (tmp != null) {
               try {
                  Files.deleteIfExists(tmp);
               } catch (IOException | RuntimeException var30) {
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
