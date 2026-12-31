package com.boryaaichat.client;

import com.boryaaichat.BoryaAiConfig;
import com.boryaaichat.client.voice.BoryaVoiceController;
import com.boryaaichat.client.voice.BoryaVoiceHud;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.minecraft.class_2561;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_429;
import net.minecraft.class_5250;
import net.minecraft.class_7919;

public final class BoryaAiChatClientMod implements ClientModInitializer {
   private static final String MARKER_PREFIX = "✦ ИИ-чат Бори";
   private static final String MARKER_SHORT = "✦ ИИ Бори";

   public void onInitializeClient() {
      BoryaVoiceController.registerClient();
      BoryaVoiceHud.register();
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (var1 instanceof class_429) {
                  List var4 = Screens.getButtons(var1);
                  if (var4 != null) {
                     var4.removeIf(var0x -> {
                        if (var0x != null && var0x.method_25369() != null) {
                           String var1x = var0x.method_25369().getString().replaceAll("§.", "");
                           return var1x.contains("ИИ-чат Бори") || var1x.contains("ИИ Бори") || var1x.contains("✦ ИИ-чат Бори") || var1x.contains("✦ ИИ Бори");
                        } else {
                           return false;
                        }
                     });
                     int var5 = var3 - 27;
                     int var6 = var2 / 2 + 100;

                     for (class_339 var8 : var4) {
                        if (var8.method_46427() >= var3 - 40) {
                           var5 = Math.min(var5, var8.method_46427());
                           var6 = Math.max(var6, var8.method_46426() + var8.method_25368());
                        }
                     }

                     int var16 = 0;

                     for (class_339 var9 : var4) {
                        if (var9.method_46427() + var9.method_25364() < var5 - 6 && var9.method_46427() >= 48) {
                           var16 = Math.max(var16, var9.method_46427() + var9.method_25364());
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
                     class_5250 var14 = var18 >= 200
                        ? class_2561.method_43470("§6✦ §fИИ-чат Бори: " + var13 + " §7(Настройки...)")
                        : class_2561.method_43470("§6✦ §fИИ Бори: " + var13);
                     class_4185 var15 = class_4185.method_46430(var14, var2x -> var0.method_1507(new BoryaAiSettingsScreen(var1)))
                        .method_46434(var10, var11, var18, var20)
                        .method_46436(
                           class_7919.method_47407(
                              class_2561.method_43470(
                                 "§6Боря: Живой ИИ-чат\n§7Вкл/выкл ИИ, выбор бесплатной модели или своего API-ключа, приказы и проверка связи."
                              )
                           )
                        )
                        .method_46431();
                     var4.add(var15);
                  }
               }
            }
         );
   }
}
