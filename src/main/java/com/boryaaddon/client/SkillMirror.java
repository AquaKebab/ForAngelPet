package com.boryaaddon.client;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.mixin.WorldSkillsAccessor;
import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.HolderLookup.Provider;

public final class SkillMirror {
   private static WorldSkills installed;
   private static ClientPacketListener connection;
   private static long nextWarnMs = 0L;

   private SkillMirror() {
   }

   public static void receive(BoryaPetNetwork.WorldSkillsSyncPayload var0, Context var1) {
      if (var0 != null && var1 != null) {
         Minecraft var2 = var1.client();
         if (var2 != null) {
            CompoundTag var3 = var0.nbt();
            if (var3 != null) {
               CompoundTag var4 = var3.copy();
               var2.execute(() -> {
                  ClientPacketListener var2x = var2.getConnection();
                  if (var2x != null && var2.getSingleplayerServer() == null && var2.level != null) {
                     try {
                        boolean var3x = var2x == connection;
                        if (install(var4, var2.level.registryAccess(), var3x)) {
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

   static boolean install(CompoundTag var0, Provider var1, boolean var2) {
      if (var0 != null && var0.contains("прожито") && var0.contains("открытые")) {
         CompoundTag var3 = var0.copy();
         if (var2 && installed != null && WorldSkills.get() == installed) {
            CompoundTag var4 = installed.save(new CompoundTag(), var1);
            boolean var5 = var3.getLongOr("прожито", 0L) >= 0L;
            boolean var6 = var3.getIntOr("уровеньБоя", 0) > 0 || hasBranchOpen(var3, "borya.бой");
            boolean var7 = var3.getIntOr("уровеньШахты", 0) > 0 || hasBranchOpen(var3, "borya.шахта");
            if (var5) {
               preserveMaxIntIfPresent(var4, var3, "ступеньБориПоказана");
               int var8 = var4.getIntOr("очкиБориПоказано", 0);
               if (var8 > var3.getIntOr("очкиБориПоказано", 0)) {
                  var3.putInt("очкиБориПоказано", var8);
               }
            }

            if (var6) {
               if (var4.getBooleanOr("замокБояСломан", false)) {
                  var3.putBoolean("замокБояСломан", true);
               }

               preserveMaxIntIfPresent(var4, var3, "ступеньБояПоказана");
               mergeIntList(var4, var3, "стенкиПоказаны");
               mergeStringList(var4, var3, "узлыПоказаны");
            }

            if (var7) {
               if (var4.getBooleanOr("киркаШахтыПоказана", false)) {
                  var3.putBoolean("киркаШахтыПоказана", true);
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

   private static boolean hasBranchOpen(CompoundTag var0, String var1) {
      ListTag var2 = var0.getListOrEmpty("открытые");

      for (int var3 = 0; var3 < var2.size(); var3++) {
         if (var1.equals(var2.getString(var3))) {
            return true;
         }
      }

      return false;
   }

   private static void preserveMaxIntIfPresent(CompoundTag var0, CompoundTag var1, String var2) {
      if (var0.contains(var2)) {
         int var3 = var0.getIntOr(var2, 0);
         if (!var1.contains(var2) || var3 > var1.getIntOr(var2, 0)) {
            var1.putInt(var2, var3);
         }
      }
   }

   private static void mergeIntList(CompoundTag var0, CompoundTag var1, String var2) {
      boolean var3 = var0.contains(var2);
      boolean var4 = var1.contains(var2);
      if (var3 || var4) {
         LinkedHashSet var5 = new LinkedHashSet();
         if (var4) {
            ListTag var6 = var1.getListOrEmpty(var2);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               var5.add(var6.getInt(var7));
            }
         }

         if (var3) {
            ListTag var9 = var0.getListOrEmpty(var2);

            for (int var11 = 0; var11 < var9.size(); var11++) {
               var5.add(var9.getInt(var11));
            }
         }

         ListTag var10 = new ListTag();

         for (Integer var8 : new ArrayList(var5)) {
            var10.add(IntTag.valueOf(var8));
         }

         var1.put(var2, var10);
      }
   }

   private static void mergeStringList(CompoundTag var0, CompoundTag var1, String var2) {
      boolean var3 = var0.contains(var2);
      boolean var4 = var1.contains(var2);
      if (var3 || var4) {
         LinkedHashSet var5 = new LinkedHashSet();
         if (var4) {
            ListTag var6 = var1.getListOrEmpty(var2);

            for (int var7 = 0; var7 < var6.size(); var7++) {
               var5.add(var6.getString(var7));
            }
         }

         if (var3) {
            ListTag var9 = var0.getListOrEmpty(var2);

            for (int var11 = 0; var11 < var9.size(); var11++) {
               var5.add(var9.getString(var11));
            }
         }

         ListTag var10 = new ListTag();

         for (String var8 : new ArrayList(var5)) {
            var10.add(StringTag.valueOf(var8));
         }

         var1.put(var2, var10);
      }
   }

   public static void disconnect(ClientPacketListener var0, Minecraft var1) {
      if (var0 == connection || connection == null) {
         boolean var2 = var1 == null || var1.getSingleplayerServer() != null;
         clear(var2);
      }
   }

   static void clear(boolean var0) {
      if (!var0 && installed != null && WorldSkills.get() == installed) {
         try {
            WorldSkills var1 = WorldSkillsAccessor.boryaaddon$read(new CompoundTag(), null);
            WorldSkillsAccessor.boryaaddon$install(var1);
         } catch (Throwable var2) {
         }
      }

      installed = null;
      connection = null;
   }
}
