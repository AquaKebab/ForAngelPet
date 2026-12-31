package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public final class WorldSkillsRelay {
   private static long nextLog;

   private WorldSkillsRelay() {
   }

   private static void warn(RuntimeException e) {
      long now = System.currentTimeMillis();
      if (now >= nextLog) {
         nextLog = now + 30000L;
         BoryaAddonMod.LOGGER.warn("[BoryaMP] Could not sync a guest's skills; retrying next heartbeat", e);
      }
   }

   public static boolean canReceive(class_3222 player, MinecraftServer server) {
      return server != null
         && player != null
         && !player.method_14239()
         && (server.method_3816() || !server.method_19466(player.method_7334()))
         && ServerPlayNetworking.canSend(player, BoryaPetNetwork.WorldSkillsSyncPayload.TYPE);
   }

   private static BoryaPetNetwork.WorldSkillsSyncPayload snapshot(MinecraftServer server) {
      return new BoryaPetNetwork.WorldSkillsSyncPayload(WorldSkills.get().method_75(new class_2487(), server.method_30611()));
   }

   public static void send(class_3222 player, MinecraftServer server) {
      try {
         if (canReceive(player, server)) {
            ServerPlayNetworking.send(player, snapshot(server));
         }
      } catch (RuntimeException e) {
         warn(e);
      }
   }

   static <T> void each(Iterable<T> peers, Consumer<T> send) {
      for (T peer : peers) {
         try {
            send.accept(peer);
         } catch (RuntimeException e) {
            warn(e);
         }
      }
   }

   public static void tick(MinecraftServer server, boolean force, Map<UUID, Long> pending) {
      if (server != null) {
         class_3218 level = server.method_30002();
         if (level != null && !pending.isEmpty()) {
            long now = level.method_8510();
            each(pending.entrySet(), entry -> {
               if (now >= entry.getValue() && pending.remove(entry.getKey(), entry.getValue())) {
                  class_3222 player = server.method_3760().method_14602(entry.getKey());
                  if (player != null && !player.method_14239()) {
                     send(player, server);
                     AddonSkillsData addon = AddonSkillsData.get(server);
                     if (addon != null) {
                        AddonNetworking.syncTo(player, addon);
                     }
                  }
               }
            });
         }

         if (force || server.method_3780() % 20 == 0) {
            BoryaPetNetwork.WorldSkillsSyncPayload[] view = new BoryaPetNetwork.WorldSkillsSyncPayload[1];
            each(server.method_3760().method_14571(), player -> {
               if (canReceive(player, server)) {
                  if (view[0] == null) {
                     view[0] = snapshot(server);
                  }

                  ServerPlayNetworking.send(player, view[0]);
               }
            });
         }
      }
   }
}
