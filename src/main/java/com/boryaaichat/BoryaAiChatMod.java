package com.boryaaichat;

import com.boryaaichat.voice.BoryaVoiceNetwork;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaAiChatMod implements ModInitializer {
   private static final Set<UUID> GREETED_SESSION = ConcurrentHashMap.newKeySet();

   public void onInitialize() {
      BoryaAiConfig var1 = BoryaAiConfig.get();
      BoryaActionBridge.syncAiMuteFlag(var1.enabled);
      BoryaAiMemory.ensureLoaded();
      BoryaVoiceNetwork.registerCommon();
      BoryaAiChatManager.register();
      BoryaAiProactive.register();
      BoryaAiCommands.register();
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1x, var2) -> {
         if (var0 != null && var0.getPlayer() != null) {
            ServerPlayer var3 = var0.getPlayer();
            GREETED_SESSION.add(var3.getUUID());
         }
      });
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)var0 -> {
         GREETED_SESSION.clear();
         BoryaAiMemory.flushNow();
         BoryaAiChatManager.clearRuntimeState();
         BoryaAiProactive.clearRuntimeState();
         BoryaVoiceNetwork.clearRuntimeState();
      });
      BoryaAiConfig.LOGGER
         .info(
            "[BoryaAI] Initialized standalone borya-ai-chat v3.3.1 (enabled={}, provider={}, voice={}, proactive={}, boryaaddon={})",
            new Object[]{var1.enabled, var1.provider, var1.voiceEnabled, var1.proactiveReplies, BoryaActionBridge.hasAddon()}
         );
   }
}
