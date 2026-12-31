package com.boryaaddon.client;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.network.AddonNetworking;
import com.boryaaddon.skills.AddonBranch;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.class_1657;
import net.minecraft.class_1787;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_3675.class_307;

public final class BoryaAddonClient implements ClientModInitializer {
   private static class_304 pingBoryaKey;

   public void onInitializeClient() {
      ClientPlayNetworking.registerGlobalReceiver(
         AddonNetworking.SyncSkillsPayload.TYPE,
         (payload, ctx) -> ctx.client()
            .execute(
               () -> payload.branches()
                  .forEach((branch, snap) -> AddonClientState.applySync(branch, snap.discovered(), snap.level(), snap.xp(), snap.shownTier(), snap.unlocked()))
            )
      );
      ClientPlayNetworking.registerGlobalReceiver(
         AddonNetworking.BoryaBobberPayload.TYPE,
         (payload, ctx) -> ctx.client()
            .execute(() -> BoryaBobberRenderer.update(payload.entityId(), payload.active(), payload.x(), payload.y(), payload.z(), payload.dipped()))
      );
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
         AddonClientState.resetOnDisconnect();
         BoryaBobberRenderer.clear();
      });
      BoryaBobberRenderer.register();
      BoryaEmoteClient.safeRegisterItemProperty(class_1802.field_8378, class_2960.method_60656("cast"), (stack, level, entity, seed) -> {
         if (entity == null) {
            return 0.0F;
         }

         boolean inMain = entity.method_6047() == stack;
         boolean inOff = entity.method_6079() == stack;
         if (entity.method_6047().method_7909() instanceof class_1787) {
            inOff = false;
         }

         if (entity instanceof class_1657 p) {
            return (inMain || inOff) && p.field_7513 != null ? 1.0F : 0.0F;
         } else {
            return inMain && BoryaBobberRenderer.isBoryaCasting(entity.method_5628()) ? 1.0F : 0.0F;
         }
      });
      pingBoryaKey = KeyBindingHelper.registerKeyBinding(new class_304("Подсветить Борю (100 бл.)", class_307.field_1668, 86, "Боря: Навыки"));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         while (pingBoryaKey.method_1436()) {
            if (client.field_1724 != null && ClientPlayNetworking.canSend(AddonNetworking.PingBoryaPayload.TYPE)) {
               ClientPlayNetworking.send(new AddonNetworking.PingBoryaPayload());
            }
         }
      });
      BoryaAddonMod.clientTierSeenSender = (branch, tier) -> {
         if (ClientPlayNetworking.canSend(AddonNetworking.MarkTierSeenPayload.TYPE)) {
            ClientPlayNetworking.send(new AddonNetworking.MarkTierSeenPayload(branch.id, tier));
         }
      };
      BoryaAddonMod.preloadModClasses(true);
      BoryaPingClient.registerClient();
   }

   public static void requestUnlock(String skillId) {
      if (ClientPlayNetworking.canSend(AddonNetworking.UnlockSkillPayload.TYPE)) {
         ClientPlayNetworking.send(new AddonNetworking.UnlockSkillPayload(skillId));
      }
   }

   public static void sendMarkTierSeen(AddonBranch branch, int tier) {
      if (branch != null && ClientPlayNetworking.canSend(AddonNetworking.MarkTierSeenPayload.TYPE)) {
         ClientPlayNetworking.send(new AddonNetworking.MarkTierSeenPayload(branch.id, tier));
      }
   }
}
