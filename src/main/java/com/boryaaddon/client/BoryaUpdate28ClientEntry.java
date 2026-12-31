package com.boryaaddon.client;

import com.boryaaddon.network.BoryaUpdate28Network;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.FontOptionsScreen;

public final class BoryaUpdate28ClientEntry implements ClientModInitializer {
   private static Screen lastParentBeforeLanguage;

   public void onInitializeClient() {
      BoryaFourthWallConfig.load();
      BoryaWardrobeClient.loadExtraConfig();
      ScreenEvents.AFTER_INIT.register((AfterInit)(var0, var1, var2, var3) -> {
         if (var1 instanceof LanguageSelectScreen) {
            Screen var4 = lastParentBeforeLanguage;
            var0.setScreen(new BoryaLanguageScreen(var4, var0.options, var0.getLanguageManager()));
         } else if (!(var1 instanceof BoryaLanguageScreen) && !(var1 instanceof FontOptionsScreen)) {
            lastParentBeforeLanguage = var1;
         }
      });
      ClientPlayNetworking.registerGlobalReceiver(BoryaUpdate28Network.WardrobeExtraSyncPayload.TYPE, (var0, var1) -> {
         int var2 = var0.extraMask();
         var1.client().execute(() -> BoryaWardrobeClient.onWardrobeExtraSync(var2));
      });
      ClientPlayNetworking.registerGlobalReceiver(
         BoryaUpdate28Network.FourthWallControlPayload.TYPE,
         (var0, var1) -> {
            String var2 = var0.action();
            Minecraft var3 = var1.client();
            var3.execute(
               () -> {
                  if ("consent".equals(var2)) {
                     var3.setScreen(new BoryaFourthWallConsentScreen(var3.screen));
                  } else if ("settings".equals(var2)) {
                     var3.setScreen(new BoryaSettingsScreen(var3.screen));
                  } else if ("on".equals(var2)) {
                     BoryaFourthWallConfig.setChoice(true);
                     if (var3.player != null) {
                        var3.player.displayClientMessage(Component.literal("§e[Боря]§r 4-я стена §aвключена§r!"), false);
                     }
                  } else if ("off".equals(var2)) {
                     BoryaFourthWallConfig.setChoice(false);
                     if (var3.player != null) {
                        var3.player.displayClientMessage(Component.literal("§e[Боря]§r 4-я стена §7выключена§r."), false);
                     }
                  } else if ("status".equals(var2) && var3.player != null) {
                     var3.player
                        .displayClientMessage(
                           Component.literal(
                              "§e[Боря]§r 4-я стена сейчас "
                                 + (BoryaFourthWallConfig.isEnabled() ? "§aВКЛ" : "§7ВЫКЛ")
                                 + "§r (согласие: "
                                 + (BoryaFourthWallConfig.isConsentDecided() ? "выбрано" : "ещё не выбрано")
                                 + ")."
                           ),
                           false
                        );
                  }
               }
            );
         }
      );
      ClientPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> {
         BoryaFourthWallClient.resetSession();
         BoryaWardrobeClient.syncLocalExtraOnJoin();
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> BoryaFourthWallClient.resetSession());
      ClientTickEvents.END_CLIENT_TICK.register(BoryaFourthWallClient::tick);
   }
}
