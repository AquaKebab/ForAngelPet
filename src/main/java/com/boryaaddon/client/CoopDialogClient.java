package com.boryaaddon.client;

import com.boryaaddon.dialog.CoopDialogSync;
import com.boryaaddon.dialog.DialogPayload;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.BagArmorRules;
import net.donila.friend.entity.BoryaEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class CoopDialogClient implements ClientModInitializer {
   private static final CoopDialogCache CACHE = new CoopDialogCache();

   public void onInitializeClient() {
      BagArmorRules.registerWingsPreview(() -> AddonClientState.has(AddonSkill.END_ELYTRA_FLIGHT));
      CoopDialogSync.installClient(CoopDialogClient::missing);
      ClientPlayNetworking.registerGlobalReceiver(DialogPayload.TYPE, (packet, ctx) -> {
         Minecraft client = ctx.client();
         client.execute(() -> receive(client, packet));
      });
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> CACHE.tick(client.level));
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> CACHE.changeWorld(null));
   }

   private static void receive(Minecraft client, DialogPayload packet) {
      ClientLevel world = client.level;
      CACHE.changeWorld(world);
      if (world != null && packet.dimension().equals(world.dimension().identifier().toString())) {
         Entity var4;
         if ((var4 = world.getEntity(packet.id())) instanceof BoryaEntity) {
            BoryaEntity b = (BoryaEntity)var4;
            if (b.getUUID().equals(packet.uuid())) {
               if (packet.line().isEmpty() || CoopDialogSync.visible(b, client.player)) {
                  CACHE.receive(world, packet);
               }

               return;
            }
         }
      }
   }

   private static String missing(BoryaEntity b, int nativeSequence) {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.level == b.level() && client.isSameThread()) {
         String candidate = CACHE.missing(client.level, b.getId(), b.getUUID(), nativeSequence);
         return !candidate.isEmpty() && CoopDialogSync.visible(b, client.player) ? candidate : "";
      } else {
         return "";
      }
   }
}
