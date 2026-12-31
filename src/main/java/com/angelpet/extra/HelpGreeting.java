package com.angelpet.extra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class HelpGreeting implements ModInitializer {
   static final String[] LINES = new String[]{
      "§b§l✦ Для Лёши (АнгелПета) ✦",
      "§eВсе команды мода и что они делают:",
      "§a/boryahelp§7 — короткая справка по Боре",
      "§a/boryamode full|classic|status§7 — режим «Живой мир» / классический",
      "§a/boryawardrobe§7 — 3D-примерочная  §a/boryaoutfit§7 — наряд Бори",
      "§a/boryadiary§7 — дневник Бори (режим «Живой мир»)",
      "§a/boryareturn§7 (§a/борявернуть§7) — найти своего Борю / вернуть, если потерялся",
      "§a/боряубрать§7 — убрать Борю  §a/boryabeta on|off|status§7 — бета-функции",
      "§a/boryaskills sync§7 — пересинхронизировать навыки",
      "§a/боря очнись§7 — разбудить Борю  §a/гдеборя§7 — где Боря",
      "§a/борядоп find|status|open|xp|unlockall|reset§7 — 6 веток навыков: Животноводство, Сад, Рыбалка, Дружба, Ад, Энд",
      "§a/навыки уровень [N]§7, §a/навыки шахта уровень|опыт|сброс§7, §a/навыки сброс§7 — прокачка боя и шахты (оп)",
      "§a/boryaai status|on|off|proactive|memory|personality|provider|key|model|url|actions|echo|clear|forget|reload|help|test§7 — ИИ-чат Бори (нейросеть, память, приказы)",
      "§a/boryavoice status|on|off|echo|hud|url§7 — голосовой чат с Борей, клавиша §eU",
      "§a/borya4thwall§7, §a/boryacompat§7 — служебные режимы аддона",
      "§a/points give|take <0-1000> [ветка]§7 — выдать/забрать очки навыков (оп). Ветки: fight mine borya herd garden friend fish nether end coop all",
      "§7В чат без слеша: §fборя за мной§7, §fборя стой§7, §fборя маяк§7, §fборя что тебе подарить§7, §fборя мои подарки§7. Колесо приказов — §eR§7."
   };

   public void onInitialize() {
      ServerPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> {
         ServerPlayer var3 = var0.getPlayer();

         for (String var7 : LINES) {
            var3.sendSystemMessage(Component.literal(var7));
         }
      });
   }
}
