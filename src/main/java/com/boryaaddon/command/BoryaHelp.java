package com.boryaaddon.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2561;

public final class BoryaHelp implements ModInitializer {
   static final String[] LINES = new String[]{
      "§6✦ §eКоманды Бори",
      "§fВ чат без слеша: §aборя за мной§7, §aборя стой§7, §aборя маяк§7.",
      "§fЖелание и история подарков: §aборя что тебе подарить§7, §aборя мои подарки§7.",
      "§f§a/boryawardrobe§7 — 3D-примерочная; §a/boryadiary§7 — дневник в режиме «Живой мир».",
      "§f§a/boryamode full§7 — режим «Живой мир»; §a/boryamode classic§7 — классический.",
      "§f§a/boryareturn§7 — поиск своего Бори. Если след потерян, команда спросит подтверждение перед созданием нового.",
      "§7Если сущность удалена из сохранения, команда не восстановит её старую сумку. Сохрани резервную копию мира."
   };

   public void onInitialize() {
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(var0, var1, var2) -> {
         LiteralArgumentBuilder var3 = class_2170.method_9247("boryahelp");
         var0.register((LiteralArgumentBuilder)var3.executes(var0x -> {
            class_2168 var1x = (class_2168)var0x.getSource();

            for (String var5 : LINES) {
               var1x.method_9226(() -> class_2561.method_43470(var5), false);
            }

            return 1;
         }));
      });
   }
}
