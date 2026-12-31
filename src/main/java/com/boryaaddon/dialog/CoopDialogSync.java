package com.boryaaddon.dialog;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class CoopDialogSync implements ModInitializer {
   private static final Map<BoryaEntity, CoopDialogSync.Speech> ACTIVE = new IdentityHashMap<>();
   private static int tick;
   private static volatile BiFunction<BoryaEntity, Integer, String> clientLookup = (b, seq) -> "";

   public void onInitialize() {
      PayloadTypeRegistry.playS2C().register(DialogPayload.TYPE, DialogPayload.CODEC);
      ServerTickEvents.END_SERVER_TICK.register(CoopDialogSync::flush);
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> {
         ACTIVE.clear();
         tick = 0;
      });
   }

   public static void installClient(BiFunction<BoryaEntity, Integer, String> lookup) {
      clientLookup = lookup;
   }

   public static String fallback(BoryaEntity b, int nativeSequence) {
      return clientLookup.apply(b, nativeSequence);
   }

   public static void committed(BoryaEntity b, int seq, String line, boolean directed) {
      Level var5;
      if ((var5 = b.level()) instanceof ServerLevel) {
         ServerLevel world = (ServerLevel)var5;
         if (world.getServer().isSameThread()) {
            String dimension = world.dimension().identifier().toString();
            if (dimension.length() > 256) {
               return;
            }

            DialogPayload packet = new DialogPayload(b.getId(), b.getUUID(), seq, dimension, DialogPayload.limit(line));
            ACTIVE.put(b, new CoopDialogSync.Speech(packet, directed, tick));
            return;
         }
      }
   }

   public static boolean visible(BoryaEntity b, Player p) {
      return p != null
         && p.level() == b.level()
         && p.isAlive()
         && !p.isSpectator()
         && !b.isRemoved()
         && b.isAlive()
         && !b.isInvisible()
         && !b.isInvisibleTo(p)
         && p.distanceToSqr(b) <= 576.0;
   }

   static boolean recipient(boolean directed, UUID owner, UUID viewer) {
      return !directed || owner != null && owner.equals(viewer);
   }

   private static void flush(MinecraftServer server) {
      Iterator<Entry<BoryaEntity, CoopDialogSync.Speech>> it = ACTIVE.entrySet().iterator();

      while (it.hasNext()) {
         Entry<BoryaEntity, CoopDialogSync.Speech> entry = it.next();
         BoryaEntity b = entry.getKey();
         CoopDialogSync.Speech speech = entry.getValue();
         DialogPayload packet = speech.packet();
         int age = tick - speech.start();
         Level var8;
         if (!b.isRemoved() && b.isAlive() && age <= 240 && (var8 = b.level()) instanceof ServerLevel) {
            ServerLevel world = (ServerLevel)var8;
            if (world.getServer() == server && world.dimension().identifier().toString().equals(packet.dimension())) {
               if (age % 20 == 0) {
                  if (packet.line().isEmpty()) {
                     it.remove();
                  }

                  UUID owner = speech.directed() ? BoryaMultiplayerHelper.getOwnerUuid(b) : null;

                  for (ServerPlayer p : PlayerLookup.tracking(b)) {
                     if (visible(b, p) && recipient(speech.directed(), owner, p.getUUID())) {
                        try {
                           if (ServerPlayNetworking.canSend(p, DialogPayload.TYPE)) {
                              ServerPlayNetworking.send(p, packet);
                           }
                        } catch (IllegalStateException var12) {
                        }
                     }
                  }
               }
               continue;
            }
         }

         it.remove();
      }

      tick++;
   }

   private record Speech(DialogPayload packet, boolean directed, int start) {
   }
}
