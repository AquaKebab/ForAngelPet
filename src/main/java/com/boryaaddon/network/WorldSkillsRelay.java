package com.boryaaddon.network;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.donila.friend.skills.WorldSkills;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

   public static boolean canReceive(ServerPlayer player, MinecraftServer server) {
      return server != null
         && player != null
         && !player.hasDisconnected()
         && (server.isDedicatedServer() || !server.isSingleplayerOwner(player.getGameProfile()))
         && ServerPlayNetworking.canSend(player, BoryaPetNetwork.WorldSkillsSyncPayload.TYPE);
   }

   private static BoryaPetNetwork.WorldSkillsSyncPayload snapshot(MinecraftServer server) {
      return new BoryaPetNetwork.WorldSkillsSyncPayload(WorldSkills.get().save(new CompoundTag(), server.registryAccess()));
   }

   public static void send(ServerPlayer player, MinecraftServer server) {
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
         ServerLevel level = server.overworld();
         if (level != null && !pending.isEmpty()) {
            long now = level.getGameTime();
            each(pending.entrySet(), entry -> {
               if (now >= entry.getValue() && pending.remove(entry.getKey(), entry.getValue())) {
                  ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                  if (player != null && !player.hasDisconnected()) {
                     send(player, server);
                     AddonSkillsData addon = AddonSkillsData.get(server);
                     if (addon != null) {
                        AddonNetworking.syncTo(player, addon);
                     }
                  }
               }
            });
         }

         if (force || server.getTickCount() % 20 == 0) {
            BoryaPetNetwork.WorldSkillsSyncPayload[] view = new BoryaPetNetwork.WorldSkillsSyncPayload[1];
            each(server.getPlayerList().getPlayers(), player -> {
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
