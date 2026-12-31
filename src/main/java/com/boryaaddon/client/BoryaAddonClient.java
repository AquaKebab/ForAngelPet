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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants.Type;

public final class BoryaAddonClient implements ClientModInitializer {
   private static KeyMapping pingBoryaKey;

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
      BoryaEmoteClient.safeRegisterItemProperty(Items.FISHING_ROD, Identifier.withDefaultNamespace("cast"), (stack, level, entity, seed) -> {
         if (entity == null) {
            return 0.0F;
         }

         boolean inMain = entity.getMainHandItem() == stack;
         boolean inOff = entity.getOffhandItem() == stack;
         if (entity.getMainHandItem().getItem() instanceof FishingRodItem) {
            inOff = false;
         }

         if (entity instanceof Player p) {
            return (inMain || inOff) && p.fishing != null ? 1.0F : 0.0F;
         } else {
            return inMain && BoryaBobberRenderer.isBoryaCasting(entity.getId()) ? 1.0F : 0.0F;
         }
      });
      pingBoryaKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("Подсветить Борю (100 бл.)", Type.KEYSYM, 86, "Боря: Навыки"));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         while (pingBoryaKey.consumeClick()) {
            if (client.player != null && ClientPlayNetworking.canSend(AddonNetworking.PingBoryaPayload.TYPE)) {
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
