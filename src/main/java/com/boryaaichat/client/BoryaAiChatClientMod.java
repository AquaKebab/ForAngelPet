package com.boryaaichat.client;

import com.boryaaichat.BoryaAiConfig;
import com.boryaaichat.client.voice.BoryaVoiceController;
import com.boryaaichat.client.voice.BoryaVoiceHud;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.client.gui.components.Tooltip;

public final class BoryaAiChatClientMod implements ClientModInitializer {
   private static final String MARKER_PREFIX = "✦ ИИ-чат Бори";
   private static final String MARKER_SHORT = "✦ ИИ Бори";

   public void onInitializeClient() {
      BoryaVoiceController.registerClient();
      BoryaVoiceHud.register();
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (var1 instanceof OptionsScreen) {
                  List var4 = Screens.getButtons(var1);
                  if (var4 != null) {
                     var4.removeIf(var0x -> {
                        if (var0x != null && var0x.getMessage() != null) {
                           String var1x = var0x.getMessage().getString().replaceAll("§.", "");
                           return var1x.contains("ИИ-чат Бори") || var1x.contains("ИИ Бори") || var1x.contains("✦ ИИ-чат Бори") || var1x.contains("✦ ИИ Бори");
                        } else {
                           return false;
                        }
                     });
                     int var5 = var3 - 27;
                     int var6 = var2 / 2 + 100;

                     for (AbstractWidget var8 : var4) {
                        if (var8.getY() >= var3 - 40) {
                           var5 = Math.min(var5, var8.getY());
                           var6 = Math.max(var6, var8.getX() + var8.getWidth());
                        }
                     }

                     int var16 = 0;

                     for (AbstractWidget var9 : var4) {
                        if (var9.getY() + var9.getHeight() < var5 - 6 && var9.getY() >= 48) {
                           var16 = Math.max(var16, var9.getY() + var9.getHeight());
                        }
                     }

                     short var18 = 200;
                     byte var20 = 20;
                     int var10 = (var2 - var18) / 2;
                     int var11;
                     if (var16 > 0 && var16 + 6 + var20 <= var5 - 4) {
                        var18 = 310;
                        var10 = (var2 - var18) / 2;
                        var11 = var16 + 6;
                     } else if (var6 + 8 + 124 <= var2 - 4) {
                        var18 = 124;
                        var10 = var6 + 8;
                        var11 = var5;
                     } else {
                        var18 = 108;
                        var10 = Math.max(6, var2 - var18 - 6);
                        var11 = 6;
                     }

                     BoryaAiConfig var12 = BoryaAiConfig.get();
                     String var13 = var12.enabled ? "§aВКЛ" : "§cВЫКЛ";
                     MutableComponent var14 = var18 >= 200
                        ? Component.literal("§6✦ §fИИ-чат Бори: " + var13 + " §7(Настройки...)")
                        : Component.literal("§6✦ §fИИ Бори: " + var13);
                     Button var15 = Button.builder(var14, var2x -> var0.setScreen(new BoryaAiSettingsScreen(var1)))
                        .bounds(var10, var11, var18, var20)
                        .tooltip(
                           Tooltip.create(
                              Component.literal(
                                 "§6Боря: Живой ИИ-чат\n§7Вкл/выкл ИИ, выбор бесплатной модели или своего API-ключа, приказы и проверка связи."
                              )
                           )
                        )
                        .build();
                     var4.add(var15);
                  }
               }
            }
         );
   }
}
