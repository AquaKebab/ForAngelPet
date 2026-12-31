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
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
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
      class_1937 var5;
      if ((var5 = b.method_37908()) instanceof class_3218) {
         class_3218 world = (class_3218)var5;
         if (world.method_8503().method_18854()) {
            String dimension = world.method_27983().method_29177().toString();
            if (dimension.length() > 256) {
               return;
            }

            DialogPayload packet = new DialogPayload(b.method_5628(), b.method_5667(), seq, dimension, DialogPayload.limit(line));
            ACTIVE.put(b, new CoopDialogSync.Speech(packet, directed, tick));
            return;
         }
      }
   }

   public static boolean visible(BoryaEntity b, class_1657 p) {
      return p != null
         && p.method_37908() == b.method_37908()
         && p.method_5805()
         && !p.method_7325()
         && !b.method_31481()
         && b.method_5805()
         && !b.method_5767()
         && !b.method_5756(p)
         && p.method_5858(b) <= 576.0;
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
         class_1937 var8;
         if (!b.method_31481() && b.method_5805() && age <= 240 && (var8 = b.method_37908()) instanceof class_3218) {
            class_3218 world = (class_3218)var8;
            if (world.method_8503() == server && world.method_27983().method_29177().toString().equals(packet.dimension())) {
               if (age % 20 == 0) {
                  if (packet.line().isEmpty()) {
                     it.remove();
                  }

                  UUID owner = speech.directed() ? BoryaMultiplayerHelper.getOwnerUuid(b) : null;

                  for (class_3222 p : PlayerLookup.tracking(b)) {
                     if (visible(b, p) && recipient(speech.directed(), owner, p.method_5667())) {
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
