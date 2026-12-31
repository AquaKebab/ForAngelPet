package com.boryaaichat;

import com.boryaaichat.voice.BoryaVoiceNetwork;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BoryaAiFallback {
   private BoryaAiFallback() {
   }

   private static String pick(String... var0) {
      return var0 != null && var0.length != 0 ? var0[ThreadLocalRandom.current().nextInt(var0.length)] : "Я тут, рядом!";
   }

   private static String preset(BoryaAiConfig var0) {
      return var0 != null && var0.personalityPreset != null ? var0.personalityPreset.trim().toLowerCase(Locale.ROOT) : "default";
   }

   public static BoryaAiFallback.LocalLine pickProactiveRemark(String var0, BoryaAiConfig var1) {
      String var2 = preset(var1);

      return switch (var0) {
         case "nether" -> {
            switch (var2) {
               case "tsundere":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Хмф, жара какая! Только в лаву не свались, я тебя доставать не буду... ладно, прикрою.", "Фу, тут шерсть дымится! Держись ближе!"),
                     "ворчит"
                  );
               case "sarcastic":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Хороший курорт: лава, гасты и запах серы. Пять звёзд.", "Зато не замёрзнем. Главное в лаву не шагни!"), "радость"
                  );
               case "cute":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Ой, как тут жарко. Я буду идти прямо рядом!", "Мы в Аду! Держись поближе, вдвоём пройдём!"), "испуг"
                  );
               case "warrior":
                  yield new BoryaAiFallback.LocalLine(pick("Незер. Смотри наверх и под ноги.", "Опасно тут. Идём плотно, я прикрою."), "спокойно");
               default:
                  yield new BoryaAiFallback.LocalLine(
                     pick("Ух, ну и пекло! Следим за гастами и лавой!", "В Незере шерсть аж дыбом. Главное в лаву не улететь!", "Жарковато тут, но прорвёмся!"),
                     "испуг"
                  );
            }
         }
         case "end" -> {
            switch (var2) {
               case "tsundere":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Энд?! Ты серьёзно?! Ладно, только эндерменам в глаза не смотри!", "Внизу одна пустота. Если упадёшь, я за тобой не прыгну!"),
                     "ворчит"
                  );
               case "sarcastic":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Добро пожаловать в Энд. Смотри под ноги и не переглядывайся с местными.", "Хороший вид на бездну, только без полётов вниз."),
                     "вопрос"
                  );
               case "cute":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Ого, мы в Энде! Не отходи далеко, ладно?", "Сколько пустоты вокруг! Будь аккуратнее, я рядом."), "испуг"
                  );
               case "warrior":
                  yield new BoryaAiFallback.LocalLine(pick("Край. Глаза в пол, держимся дальше от обрыва.", "Вышли в Энд. Без лишнего риска."), "спокойно");
               default:
                  yield new BoryaAiFallback.LocalLine(
                     pick(
                        "Ого, мы реально в Энде! Не смотри эндерменам в глаза и аккуратнее у края!",
                        "Жутковатое место, но прорвёмся. Смотри под ноги.",
                        "Уши на макушке, в Энде шутки плохи."
                     ),
                     "испуг"
                  );
            }
         }
         case "low_hp" -> {
            switch (var2) {
               case "tsundere":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Эй, ты чего чуть не отъехал?! Поешь быстро!", "Опять лезешь на рожон! Отойди и отхилься, я прикрою!"), "злой"
                  );
               case "sarcastic":
                  yield new BoryaAiFallback.LocalLine(pick("Отличный план: ходить с парой сердечек. Может поешь?", "ХП на нуле почти! Поешь срочно!"), "ворчит");
               case "cute":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Ой, у тебя совсем мало сердечек! Поешь скорее, я прикрою!", "Отойди чуть назад и подлечись, пожалуйста!"), "испуг"
                  );
               case "warrior":
                  yield new BoryaAiFallback.LocalLine(pick("Мало ХП! Отступай и лечись, я держу их.", "Уйди в сторону и восстановись!"), "злой");
               default:
                  yield new BoryaAiFallback.LocalLine(
                     pick(
                        "Эй, у тебя мало ХП! Поешь срочно, я прикрою!",
                        "Сердечек почти нет! Отбеги назад и отхилься!",
                        "Осторожнее, сейчас прилетит! Перекуси быстрее!"
                     ),
                     "испуг"
                  );
            }
         }
         case "thunder" -> {
            switch (var2) {
               case "tsundere":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Фу, гроза! Вся шерсть мокрая! Пошли под крышу!", "Опять ливень. Терпеть не могу мокнуть!"), "ворчит"
                  );
               case "sarcastic":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Отличная погода для мокрого кота. Пошли под крышу?", "Шерсть весит тонну, зато помылся. Идём в укрытие?"), "ворчит"
                  );
               case "cute":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Ой, гром гремит! Пошли спрячемся под крышу!", "Мокро и молнии сверкают. Давай переждём грозу!"), "испуг"
                  );
               case "warrior":
                  yield new BoryaAiFallback.LocalLine(pick("Гроза. Лучше переждать под крышей.", "Ливень мешает обзору. Держись ближе."), "спокойно");
               default:
                  yield new BoryaAiFallback.LocalLine(
                     pick(
                        "Брр, гроза! Вся шерсть намокла, пошли под крышу!",
                        "Ого как гремит! Не люблю я этот дождь.",
                        "Ливень с грозой. Сейчас бы к печке и рыбки пожарить."
                     ),
                     "ворчит"
                  );
            }
         }
         default -> {
            switch (var2) {
               case "tsundere":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Чего притих? Просто проверяю, тут ли ты.", "Тихо как-то. Может добудем чего или рыбу пожарим?"), "ворчит"
                  );
                  break;
               case "sarcastic":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Подозрительно тихо. Обычно в этот момент подходит крипер.", "Напомни, за охрану мне рыбой платят?"), "спокойно"
                  );
                  break;
               case "cute":
                  yield new BoryaAiFallback.LocalLine(
                     pick("Хорошо просто ходить вместе! Если что надо, скажи.", "Спокойно так рядом с тобой. Чем займёмся?"), "радость"
                  );
                  break;
               case "warrior":
                  yield new BoryaAiFallback.LocalLine(pick("Вокруг чисто. Куда дальше?", "Тихо. Идём дальше или привал?"), "спокойно");
                  break;
               default:
                  yield new BoryaAiFallback.LocalLine(
                     pick(
                        "Тихо вокруг. Сейчас бы жареного лосося.",
                        "Если надо что сломать или сбегать в шахту, я готов!",
                        "Хорошо когда криперов рядом нет. Что делаем дальше?"
                     ),
                     "радость"
                  );
            }
         }
      };
   }

   public static void handleOfflineFallback(
      BoryaEntity var0, ServerLevel var1, ServerPlayer var2, String var3, BoryaActionBridge.AimSnapshot var4, BoryaAiConfig var5
   ) {
      if (var0 != null && var1 != null && var2 != null && var3 != null) {
         if (var5.allowActions) {
            String[] var6 = BoryaAiClient.inferFallbackAction(var3);
            if (var6 != null) {
               String var7 = var6[0];
               String var8 = var6[1];
               if ("look_sky".equals(var7)) {
                  BoryaVoiceNetwork.holdSkyGaze(var0, var1, 38);
                  BoryaAiFallback.LocalLine var12;
                  if (!var1.dimension().equals(Level.OVERWORLD)) {
                     var12 = new BoryaAiFallback.LocalLine("Глянул наверх — тут вообще не обычный мир, дождя точно нет!", "вопрос");
                  } else if (!var1.canSeeSky(var0.blockPosition().above())) {
                     var12 = new BoryaAiFallback.LocalLine(
                        var1.isRaining() ? "Мы под крышей, но слышно — снаружи вроде капает!" : "Мы под крышей, неба не видно, но снаружи вроде сухо!",
                        "вопрос"
                     );
                  } else if (var1.isThundering()) {
                     var12 = new BoryaAiFallback.LocalLine("Гляжу на небо — оёй, там прямо гроза и ливень!", "испуг");
                  } else if (var1.isRaining()) {
                     var12 = new BoryaAiFallback.LocalLine("Смотрю на небо — ага, идёт дождь! Вся шерсть мокрая!", "ворчит");
                  } else {
                     var12 = new BoryaAiFallback.LocalLine("Дождь? Глянул на небо — не, чисто всё, никакого дождя!", "спокойно");
                  }

                  BoryaActionBridge.setAddonSuppression(var0, var1.getGameTime(), 20L);
                  BoryaActionBridge.speak(var0, var2, var12.text(), var12.mood());
                  return;
               }

               if ("look_around".equals(var7)) {
                  BoryaActionBridge.executeAction(var0, var1, var2, "emote", "look", var4);
                  BoryaAiFallback.LocalLine var11 = new BoryaAiFallback.LocalLine("Осмотрелся вокруг — вроде всё спокойно!", "вопрос");
                  BoryaActionBridge.setAddonSuppression(var0, var1.getGameTime(), 20L);
                  BoryaActionBridge.speak(var0, var2, var11.text(), var11.mood());
                  return;
               }

               BoryaActionBridge.executeAction(var0, var1, var2, var7, var8, var4);
               BoryaAiFallback.LocalLine var9 = pickActionReply(var7, var5);
               BoryaActionBridge.setAddonSuppression(var0, var1.getGameTime(), 20L);
               BoryaActionBridge.speak(var0, var2, var9.text(), var9.mood());
               BoryaActionBridge.playMoodEmote(var0, var1, var9.mood(), var7, var3);
               return;
            }
         }

         BoryaAiFallback.LocalLine var10 = pickConversationalReply(var0, var1, var3, var5);
         BoryaActionBridge.setAddonSuppression(var0, var1.getGameTime(), 20L);
         BoryaActionBridge.speak(var0, var2, var10.text(), var10.mood());
         BoryaActionBridge.playMoodEmote(var0, var1, var10.mood(), null, var3);
      }
   }

   private static String safeBubbleText(BoryaEntity var0) {
      try {
         if (var0.bubble() != null) {
            return String.valueOf(var0.bubble());
         }
      } catch (Throwable var2) {
      }

      return "";
   }

   private static BoryaAiFallback.LocalLine pickActionReply(String var0, BoryaAiConfig var1) {
      String var2 = preset(var1);
      boolean var3 = "tsundere".equals(var2) || "sarcastic".equals(var2);

      return switch (var0) {
         case "break" -> new BoryaAiFallback.LocalLine(var3 ? "Ладно, сейчас сломаю этот блок." : "Понял, ломаю!", "радость");
         case "place", "torch" -> new BoryaAiFallback.LocalLine(var3 ? "Опять за тебя ставить... держи!" : "Ставлю!", "радость");
         case "mine" -> new BoryaAiFallback.LocalLine(var3 ? "В шахту так в шахту, потом с тебя лосось." : "Пошёл копать!", "радость");
         case "wood" -> new BoryaAiFallback.LocalLine("Щас нарублю дерева!", "радость");
         case "fish" -> new BoryaAiFallback.LocalLine("О, рыбалка! Уже иду!", "радость");
         case "garden" -> new BoryaAiFallback.LocalLine("Окей, займусь огородом!", "радость");
         case "herd" -> new BoryaAiFallback.LocalLine("Иду к животным!", "радость");
         case "sort", "stash" -> new BoryaAiFallback.LocalLine("Щас разберу сундуки.", "спокойно");
         case "cook" -> new BoryaAiFallback.LocalLine("Погнали пожарим еду!", "радость");
         case "eat" -> new BoryaAiFallback.LocalLine("Поесть я всегда за!", "радость");
         case "sleep" -> new BoryaAiFallback.LocalLine("Хорошая идея, пойдём спать.", "спокойно");
         case "follow" -> new BoryaAiFallback.LocalLine(var3 ? "Ладно, иду за тобой." : "Иду за тобой!", "радость");
         case "come" -> new BoryaAiFallback.LocalLine("Бегу к тебе!", "радость");
         case "stay" -> new BoryaAiFallback.LocalLine("Хорошо, жду тут.", "спокойно");
         case "stop" -> new BoryaAiFallback.LocalLine("Понял, стоп!", "спокойно");
         case "home" -> new BoryaAiFallback.LocalLine("Иду домой!", "спокойно");
         case "attack" -> new BoryaAiFallback.LocalLine("В бой! Я прикрою!", "злой");
         case "give" -> new BoryaAiFallback.LocalLine("Держи, лови!", "радость");
         case "equip" -> new BoryaAiFallback.LocalLine("Взял в лапы!", "радость");
         case "unequip" -> new BoryaAiFallback.LocalLine("Убрал из рук.", "спокойно");
         case "scan_ores" -> new BoryaAiFallback.LocalLine("Щас проверю, есть ли руда рядом!", "вопрос");
         case "camp" -> new BoryaAiFallback.LocalLine("Норм место для привала!", "радость");
         case "portal" -> new BoryaAiFallback.LocalLine("Погнали в портал!", "радость");
         case "ride" -> new BoryaAiFallback.LocalLine("Запрыгиваю, поехали!", "радость");
         case "dismount" -> new BoryaAiFallback.LocalLine("Вылезаю!", "спокойно");
         case "jump" -> new BoryaAiFallback.LocalLine("Оп-ля!", "радость");
         case "pet" -> new BoryaAiFallback.LocalLine(var3 ? "Хмф... ну ладно, чуть-чуть за ушком." : "Мррр, вот тут хорошо!", "радость");
         case "hug" -> new BoryaAiFallback.LocalLine(var3 ? "Ладно, обнимемся, только быстро!" : "Иди сюда!", "радость");
         case "highfive" -> new BoryaAiFallback.LocalLine("Лови пять!", "радость");
         case "dance" -> new BoryaAiFallback.LocalLine("О, танцы! Смотри!", "радость");
         case "dig" -> new BoryaAiFallback.LocalLine(var3 ? "Ладно, меняю направление и копаю!" : "Принял, рою в нужную сторону!", "спокойно");
         case "build" -> new BoryaAiFallback.LocalLine("Ща поставлю, прикрывай!", "радость");
         case "craft" -> new BoryaAiFallback.LocalLine("Сейчас скрафчу из того, что есть в сумке!", "радость");
         case "guard" -> new BoryaAiFallback.LocalLine("Встаю на прикрытие, меч наготове!", "злой");
         case "scout" -> new BoryaAiFallback.LocalLine("Сбегаю вперёд на разведку, сейчас доложу!", "вопрос");
         default -> new BoryaAiFallback.LocalLine("Понял, делаю!", "радость");
      };
   }

   private static BoryaAiFallback.LocalLine pickConversationalReply(BoryaEntity var0, ServerLevel var1, String var2, BoryaAiConfig var3) {
      String var4 = var2.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
      String var5 = preset(var3);
      if (var4.contains("сколько хп") || var4.contains("здоров") || var4.contains("как самочувств")) {
         int var11 = Math.round(var0.getHealth());
         int var15 = Math.round(var0.getMaxHealth());
         return new BoryaAiFallback.LocalLine("У меня " + var11 + " из " + var15 + " сердечек, держусь бодрячком!", var11 < var15 / 2 ? "испуг" : "радость");
      }

      if (var4.contains("голод") || var4.contains("есть хочеш") || var4.contains("кушать хочеш") || var4.contains("рыб") || var4.contains("лосос")) {
         return new BoryaAiFallback.LocalLine(pick("От жареного лосося я вообще никогда не откажусь!", "Хрустнуть рыбкой сейчас было бы идеально!"), "радость");
      }

      if (var4.contains("дом") || var4.contains("постро") || var4.contains("баз") || var4.contains("место")) {
         return new BoryaAiFallback.LocalLine(
            pick("Давай найдём уютную полянку и обустроимся!", "Хорошая идея! Пошли подыщем классное место для базы!"), "радость"
         );
      }

      if (var4.contains("шахт") || var4.contains("алмаз") || var4.contains("руд") || var4.contains("пещер")) {
         return new BoryaAiFallback.LocalLine(
            pick("В шахте темно, но ради алмазов я готов! Только факелов возьмём.", "О, за рудой? Погнали, кирка наготове!"), "радость"
         );
      }

      if (var4.contains("крипер")
         || var4.contains("зомб")
         || var4.contains("скелет")
         || var4.contains("монстр")
         || var4.contains("моб")
         || var4.contains("страшн")) {
         return new BoryaAiFallback.LocalLine(
            pick("Криперов терпеть не могу! Держись рядом, прикрою!", "Не боись, прорвёмся! Главное крипера близко не подпускать."), "спокойно"
         );
      }

      if (var4.contains("дожд") || var4.contains("гроз") || var4.contains("погод")) {
         return new BoryaAiFallback.LocalLine(
            var1 != null && var1.isRaining() ? "Брр, терпеть не могу мокрую шерсть… пойдём под крышу?" : "Погода отличная, самое время побродить по миру!",
            "спокойно"
         );
      }

      if (var4.contains("ноч") || var4.contains("спат") || var4.contains("кроват") || var4.contains("устал")) {
         return new BoryaAiFallback.LocalLine("Если стемнеет — ставим кровати и на боковую, мобов ночью не люблю.", "спокойно");
      }

      if (var4.contains("ад") || var4.contains("незер") || var4.contains("энд") || var4.contains("дракон")) {
         return new BoryaAiFallback.LocalLine("Ого, серьёзный поход! Главное золотую броню и еду не забыть.", "радость");
      }

      if (var4.contains("люблю") || var4.contains("хорош") || var4.contains("мил") || var4.contains("классн") || var4.contains("крут")) {
         return new BoryaAiFallback.LocalLine(pick("Мрр… засмущал прямо! Ты тоже лучший друг!", "Хех, спасибо! С тобой круто играть!"), "радость");
      }

      if (var4.startsWith("привет")
         || var4.startsWith("здаров")
         || var4.startsWith("хай")
         || var4.equals("ку")
         || var4.startsWith("ку ")
         || var4.contains("доброе утро")
         || var4.contains("добрый вечер")) {
         return switch (var5) {
            case "tsundere" -> new BoryaAiFallback.LocalLine(pick("Хмф, привет! Явился наконец.", "Ну привет. Чем займёмся?"), "ворчит");
            case "sarcastic" -> new BoryaAiFallback.LocalLine(pick("О, явился! Что сегодня ломаем?", "Здарова! Рыбу принёс?"), "радость");
            case "cute" -> new BoryaAiFallback.LocalLine(pick("Привет! Рад тебя видеть!", "Ура, ты пришёл!"), "радость");
            case "warrior" -> new BoryaAiFallback.LocalLine(pick("Привет. Готов идти.", "На связи. Какая задача?"), "спокойно");
            default -> new BoryaAiFallback.LocalLine(pick("Привет! Что делаем сегодня?", "Здарова! Я на месте."), "радость");
         };
      } else if (var4.contains("как дел") || var4.contains("как ты") || var4.contains("как сам") || var4.contains("че как") || var4.contains("что нового")) {
         return switch (var5) {
            case "tsundere" -> new BoryaAiFallback.LocalLine("Нормально у меня всё! Лосося принёс?", "ворчит");
            case "sarcastic" -> new BoryaAiFallback.LocalLine("Живу отлично, ни один крипер сегодня не победил.", "радость");
            case "cute" -> new BoryaAiFallback.LocalLine("Всё хорошо, особенно когда ты рядом! А ты как?", "радость");
            case "warrior" -> new BoryaAiFallback.LocalLine("В норме. Как сам?", "спокойно");
            default -> new BoryaAiFallback.LocalLine(pick("Да всё норм, хочу жареного лосося! А ты как?", "Отлично! У тебя как?"), "радость");
         };
      } else if (var4.contains("спасиб") || var4.contains("благодар") || var4.contains("молодец") || var4.contains("красав") || var4.contains("лучший")) {
         return switch (var5) {
            case "tsundere" -> new BoryaAiFallback.LocalLine("Хмф, ну конечно я молодец. Но от рыбки не откажусь.", "ворчит");
            case "sarcastic" -> new BoryaAiFallback.LocalLine("Знаю, без меня бы тут всё развалилось. Обращайся!", "радость");
            case "cute" -> new BoryaAiFallback.LocalLine("Спасибо! Всегда рад помочь!", "радость");
            case "warrior" -> new BoryaAiFallback.LocalLine("Без проблем. Всегда прикрою.", "спокойно");
            default -> new BoryaAiFallback.LocalLine(pick("Не за что! Мы ж команда.", "Обращайся! С тебя потом рыбка."), "радость");
         };
      } else if (!var4.contains("кто ты") && !var4.contains("ты кто") && !var4.contains("что ты умеешь") && !var4.contains("что умеешь")) {
         return switch (var5) {
            case "tsundere" -> new BoryaAiFallback.LocalLine(pick("Услышал тебя. Надо что-то сделать, скажи прямо.", "Ладно, я рядом."), "ворчит");
            case "sarcastic" -> new BoryaAiFallback.LocalLine(pick("Понял. Нужна помощь лапами, только скажи.", "Звучит норм. Что делаем?"), "спокойно");
            case "cute" -> new BoryaAiFallback.LocalLine(
               pick("Слушаю тебя! Всегда рядом, если что.", "Понял! Позови, если пойдём копать или рыбачить."), "радость"
            );
            case "warrior" -> new BoryaAiFallback.LocalLine(pick("Принял. Жду команду.", "На связи. Куда идём?"), "спокойно");
            default -> new BoryaAiFallback.LocalLine(
               pick("Ага, слышу! Надо помочь с блоками, шахтой или боем, просто скажи.", "Я тут рядом! Что делаем?", "Понял тебя!"), "спокойно"
            );
         };
      } else {
         return new BoryaAiFallback.LocalLine(
            "Я Боря, твой кот! Могу копать, ломать и ставить блоки, рубить лес, рыбачить, жарить еду и драться с мобами.", "радость"
         );
      }
   }

   public record LocalLine(String text, String mood) {
   }
}
