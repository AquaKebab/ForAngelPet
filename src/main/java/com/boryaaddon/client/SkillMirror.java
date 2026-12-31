package com.boryaaddon.client;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.mixin.WorldSkillsAccessor;
import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.class_2487;
import net.minecraft.class_2497;
import net.minecraft.class_2499;
import net.minecraft.class_2519;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_7225.class_7874;

public final class SkillMirror {
   private static WorldSkills installed;
   private static class_634 connection;
   private static long nextWarnMs = 0L;

   private SkillMirror() {
   }

   public static void receive(BoryaPetNetwork.WorldSkillsSyncPayload var0, Context var1) {
      if (var0 != null && var1 != null) {
         class_310 var2 = var1.client();
         if (var2 != null) {
            class_2487 var3 = var0.nbt();
            if (var3 != null) {
               class_2487 var4 = var3.method_10553();
               var2.execute(() -> {
                  class_634 var2x = var2.method_1562();
                  if (var2x != null && var2.method_1576() == null && var2.field_1687 != null) {
                     try {
                        boolean var3x = var2x == connection;
                        if (install(var4, var2.field_1687.method_30349(), var3x)) {
                           connection = var2x;
                        }
                     } catch (Throwable var6) {
                        long var4x = System.currentTimeMillis();
                        if (var4x >= nextWarnMs) {
                           nextWarnMs = var4x + 30000L;
                           BoryaAddonMod.LOGGER.warn("[BoryaMP] Failed to install world skills update: {}", var6.toString());
                        }
                     }
                  }
               });
            }
         }
      }
   }

   static boolean install(class_2487 var0, class_7874 var1, boolean var2) {
      if (var0 != null && var0.method_10573("прожито", 4) && var0.method_10573("открытые", 9)) {
         class_2487 var3 = var0.method_10553();
         if (var2 && installed != null && WorldSkills.get() == installed) {
            class_2487 var4 = installed.method_75(new class_2487(), var1);
            boolean var5 = var3.method_10537("прожито") >= 0L;
            boolean var6 = var3.method_10550("уровеньБоя") > 0 || hasBranchOpen(var3, "borya.бой");
            boolean var7 = var3.method_10550("уровеньШахты") > 0 || hasBranchOpen(var3, "borya.шахта");
            if (var5) {
               preserveMaxIntIfPresent(var4, var3, "ступеньБориПоказана");
               int var8 = var4.method_10550("очкиБориПоказано");
               if (var8 > var3.method_10550("очкиБориПоказано")) {
                  var3.method_10569("очкиБориПоказано", var8);
               }
            }

            if (var6) {
               if (var4.method_10577("замокБояСломан")) {
                  var3.method_10556("замокБояСломан", true);
               }

               preserveMaxIntIfPresent(var4, var3, "ступеньБояПоказана");
               mergeIntList(var4, var3, "стенкиПоказаны");
               mergeStringList(var4, var3, "узлыПоказаны");
            }

            if (var7) {
               if (var4.method_10577("киркаШахтыПоказана")) {
                  var3.method_10556("киркаШахтыПоказана", true);
               }

               preserveMaxIntIfPresent(var4, var3, "ступеньШахтыПоказана");
               mergeIntList(var4, var3, "стенкиШахтыПоказаны");
               mergeStringList(var4, var3, "узлыШахтыПоказаны");
            }
         }

         WorldSkills var9 = WorldSkillsAccessor.boryaaddon$read(var3, var1);
         WorldSkillsAccessor.boryaaddon$install(var9);
         installed = var9;
         return true;
      } else {
         return false;
      }
   }

   private static boolean hasBranchOpen(class_2487 var0, String var1) {
      class_2499 var2 = var0.method_10554("открытые", 8);

      for (int var3 = 0; var3 < var2.size(); var3++) {
         if (var1.equals(var2.method_10608(var3))) {
            return true;
         }
      }

      return false;
   }

   private static void preserveMaxIntIfPresent(class_2487 var0, class_2487 var1, String var2) {
      if (var0.method_10573(var2, 3)) {
         int var3 = var0.method_10550(var2);
         if (!var1.method_10573(var2, 3) || var3 > var1.method_10550(var2)) {
            var1.method_10569(var2, var3);
         }
      }
   }

   private static void mergeIntList(class_2487 var0, class_2487 var1, String var2) {
      boolean var3 = var0.method_10573(var2, 9);
      boolean var4 = var1.method_10573(var2, 9);
      if (var3 || var4) {
         LinkedHashSet var5 = new LinkedHashSet();
         if (var4) {
            class_2499 var6 = var1.method_10554(var2, 3);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               var5.add(var6.method_10600(var7));
            }
         }

         if (var3) {
            class_2499 var9 = var0.method_10554(var2, 3);

            for (int var11 = 0; var11 < var9.size(); var11++) {
               var5.add(var9.method_10600(var11));
            }
         }

         class_2499 var10 = new class_2499();

         for (Integer var8 : new ArrayList(var5)) {
            var10.add(class_2497.method_23247(var8));
         }

         var1.method_10566(var2, var10);
      }
   }

   private static void mergeStringList(class_2487 var0, class_2487 var1, String var2) {
      boolean var3 = var0.method_10573(var2, 9);
      boolean var4 = var1.method_10573(var2, 9);
      if (var3 || var4) {
         LinkedHashSet var5 = new LinkedHashSet();
         if (var4) {
            class_2499 var6 = var1.method_10554(var2, 8);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               var5.add(var6.method_10608(var7));
            }
         }

         if (var3) {
            class_2499 var9 = var0.method_10554(var2, 8);

            for (int var11 = 0; var11 < var9.size(); var11++) {
               var5.add(var9.method_10608(var11));
            }
         }

         class_2499 var10 = new class_2499();

         for (String var8 : new ArrayList(var5)) {
            var10.add(class_2519.method_23256(var8));
         }

         var1.method_10566(var2, var10);
      }
   }

   public static void disconnect(class_634 var0, class_310 var1) {
      if (var0 == connection || connection == null) {
         boolean var2 = var1 == null || var1.method_1576() != null;
         clear(var2);
      }
   }

   static void clear(boolean var0) {
      if (!var0 && installed != null && WorldSkills.get() == installed) {
         try {
            WorldSkills var1 = WorldSkillsAccessor.boryaaddon$read(new class_2487(), null);
            WorldSkillsAccessor.boryaaddon$install(var1);
         } catch (Throwable var2) {
         }
      }

      installed = null;
      connection = null;
   }
}
