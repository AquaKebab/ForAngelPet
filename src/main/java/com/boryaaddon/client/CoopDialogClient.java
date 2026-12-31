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
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_638;

public final class CoopDialogClient implements ClientModInitializer {
   private static final CoopDialogCache CACHE = new CoopDialogCache();

   public void onInitializeClient() {
      BagArmorRules.registerWingsPreview(() -> AddonClientState.has(AddonSkill.END_ELYTRA_FLIGHT));
      CoopDialogSync.installClient(CoopDialogClient::missing);
      ClientPlayNetworking.registerGlobalReceiver(DialogPayload.TYPE, (packet, ctx) -> {
         class_310 client = ctx.client();
         client.execute(() -> receive(client, packet));
      });
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> CACHE.tick(client.field_1687));
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> CACHE.changeWorld(null));
   }

   private static void receive(class_310 client, DialogPayload packet) {
      class_638 world = client.field_1687;
      CACHE.changeWorld(world);
      if (world != null && packet.dimension().equals(world.method_27983().method_29177().toString())) {
         class_1297 var4;
         if ((var4 = world.method_8469(packet.id())) instanceof BoryaEntity) {
            BoryaEntity b = (BoryaEntity)var4;
            if (b.method_5667().equals(packet.uuid())) {
               if (packet.line().isEmpty() || CoopDialogSync.visible(b, client.field_1724)) {
                  CACHE.receive(world, packet);
               }

               return;
            }
         }
      }
   }

   private static String missing(BoryaEntity b, int nativeSequence) {
      class_310 client = class_310.method_1551();
      if (client != null && client.field_1687 == b.method_37908() && client.method_18854()) {
         String candidate = CACHE.missing(client.field_1687, b.method_5628(), b.method_5667(), nativeSequence);
         return !candidate.isEmpty() && CoopDialogSync.visible(b, client.field_1724) ? candidate : "";
      } else {
         return "";
      }
   }
}
