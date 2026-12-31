package com.boryaaddon.ai;

import com.boryaaddon.network.BoryaPetNetwork;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.face.Eyes;
import net.minecraft.class_1267;
import net.minecraft.class_1282;
import net.minecraft.class_1294;
import net.minecraft.class_1548;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_2586;
import net.minecraft.class_2609;
import net.minecraft.class_2619;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2818;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3924;
import net.minecraft.class_5321;
import net.minecraft.class_8103;
import net.minecraft.class_8111;
import net.minecraft.class_2338.class_2339;

public final class BoryaReactionAnimHelper {
   public static final int EYE_NONE = 0;
   public static final int EYE_GLANCE = 1;
   public static final int EYE_LOOK_DOWN = 2;
   public static final int EYE_SQUINT = 3;
   public static final int EYE_CAT = 4;
   public static final int EYE_WINCE = 5;
   public static final int EYE_SURPRISE = 6;
   public static final int EYE_BIG_SQUINT = 7;
   public static final int EYE_QUESTION = 8;
   public static final int EYE_JOY = 9;
   public static final int EYE_BRAVE = 10;
   public static final int EYE_ANGRY = 11;
   public static final int EYE_SAD = 12;
   public static final int EYE_HURT_FEEL = 13;
   public static final int EYE_GRUMPY = 14;
   public static final int EYE_ALERT = 15;
   public static final int EYE_FEAR = 16;
   public static final int EYE_HUNT = 17;
   private static final Random RNG = new Random();
   private static final Map<UUID, BoryaReactionAnimHelper.ReactionState> STATES = new ConcurrentHashMap<>();
   private static final Map<UUID, Long> LAST_EYE_TRICK_TICK = new ConcurrentHashMap<>();
   private static final Map<UUID, Integer> LAST_EYE_TRICK_ID = new ConcurrentHashMap<>();
   private static Method eyesTrickMethod;
   private static boolean eyesTrickChecked;
   private static final String[] LAVA_PANIC_LINES = new String[]{
      "АААА! ЛАВА! ГОРЮ! СПАСАЙ ШЕРСТЬ!",
      "ГОРЯЧО! ПЯТКИ ПОДЖАРИЛИСЬ! ВЫТАСКИВАЙ МЕНЯ!",
      "МЯУУУУ! ЭТО НЕ ТЕПЛАЯ ВАННА, ЭТО ЛАВА!",
      "ОЙ-ОЙ-ОЙ! ХВОСТ ДЫМИТСЯ! ВОДЫ МНЕ СРОЧНО!",
      "ПАЛАЮ КАК ФАКЕЛ! НЕ ХОЧУ СТАТЬ ЖАРЕНЫМ КОТОМ!",
      "АЙ-АЙ-АЙ! ЖЖЕТСЯ! ГДЕ ВЕДРО ВОДЫ?!",
      "СПАСИТЕ! УСЫ ПОДПАЛИЛ! ЛАВА ЗЛАЯ!",
      "ОГОНЬ! ГОРЮ! МОИ УШИ ЩАС ПОДЖАРЯТСЯ!",
      "ПОМОГИ! СЕЙЧАС ПРЕВРАЩУСЬ В УГОЛЕК!",
      "АААА, ТАК ГОРЯЧО, ЧТО ДАЖЕ БРОНЯ ШКВОРЧИТ!",
      "НЕ ЛЮБЛЮ ЛАВУ! НИКОГДА НЕ ЛЮБИЛ! ВЫТАЩИ!",
      "ТУШИТЕ БОРЮ! КОТ В ОГНЕ!",
      "ОХ МАМОЧКИ, ОГНЕННЫЙ СУП ИЗ БОРИ! НЕ НАДО!",
      "СЛИШКОМ ТЕПЛО! ЭТО ЯВНО НЕ БАТАРЕЯ, ЭТО ЛАВА!"
   };
   private static final String[] FIRE_SURVIVED_LINES = new String[]{
      "Фух, выбрался! Пахну теперь как шашлык, но жив!",
      "Уф, еле потух! Усы вроде на месте, чуть подкрутились только!",
      "Больше туда ни лапой! Чуть шубу не спалил!",
      "Ох, сердце колотится! Спасибо что не дал мне прожариться!",
      "Вылез! Надо теперь отряхнуться и держаться подальше от огня!",
      "Фух! Я кот, а не ифрит, мне такой курорт не подходит!",
      "Еле спасся! Шерсть паленая, но настроение все равно боевое!",
      "Ура, потух! В следующий раз бери с собой зелье огнестойкости!"
   };
   private static final String[] FALL_AIR_LINES = new String[]{
      "ААААА! ЛЕЧУУУУ! Я ЖЕ НЕ ПТИЦА!",
      "ОЙ МАМОЧКИ, КАК ВЫСОКО! ЛАПЫ, НЕ ПОДВЕДИТЕ!",
      "ПАДАЮ! ГДЕ МОИ ЭЛИТРЫ КОГДА ОНИ НУЖНЫ?!",
      "МЯУУУ! ЗЕМЛЯ БЫСТРО ПРИБЛИЖАЕТСЯ!",
      "ААА, НАДЕЮСЬ ВНИЗУ ВОДА! ПОЖАЛУЙСТА, ВОДА!",
      "СВОБОДНОЕ ПАДЕНИЕ! Я НА ЭТО НЕ ПОДПИСЫВАЛСЯ!",
      "ДЕРЖИТЕ МЕНЯ! СЕЙЧАС БУДЕТ БОЛЬНО!",
      "ВЕТЕР В УШАХ СВИСТИТ! ОСТАНОВИТЕ ГРАВИТАЦИЮ!"
   };
   private static final String[] HARD_LAND_LINES = new String[]{
      "Ай! Говорили же, коты всегда на лапы падают! Забыли сказать, что все равно больно!",
      "Ох, мои лапки! Земля сегодня какая-то слишком твердая!",
      "Ух, приземлился! Все косточки пересчитал!",
      "Ауч! В следующий раз давай пойдем по лесенке, ладно?",
      "Ой, аж искры из глаз посыпались! Но я крепкий, встаю!",
      "Бум! Вот это посадка! Хорошо хоть не в лаву!",
      "Уф, мягкой посадки не вышло! Зато я все еще с тобой!",
      "Мяу, больно! Надо было сено внизу постелить!"
   };
   private static final String[] WATER_SHAKE_LINES = new String[]{
      "Брр! Мокрый как губка. Сейчас всё вокруг забрызгаю!",
      "Фу, вода в уши попала. Отряхиваюсь!",
      "Терпеть не могу мокрую шерсть. Тяжёлая такая.",
      "Брр, прохладненько! Коты воду вообще-то не любят.",
      "Фырк! Вся шубка мокрая, хочу к печке.",
      "Ой, промок до самых усов. Больше туда не полезу!"
   };
   private static final String[] RAIN_LINES = new String[]{
      "Эх, дождик пошёл. Пойдём под крышу?",
      "Брр, сыро. Капли прямо на нос падают!",
      "Люблю дождь, только когда смотрю на него из окна.",
      "Мокро и скользко. Зато трава потом так вкусно пахнет.",
      "Мяу, ушки намокли. Хочу под тёплую крышу!",
      "Кап-кап по макушке. Ну вот, прощай, пушистость."
   };
   private static final String[] THUNDER_LINES = new String[]{
      "ОЙ! Гроза! Молния прямо рядом сверкнула, жуть!",
      "Ай, как громко гремит! Не люблю грозу, давай переждем!",
      "Брр, шерсть дыбом от электричества! Аккуратнее с молниями!",
      "Ух, какой гром! Аж уши прижал! Может, поспим и пропустим грозу?",
      "Бабах! Вот это громыхнуло! Прячься под крышу, тут опасно!",
      "Гроза! Говорят, в грозу могут заряженные криперы появиться, будь начеку!"
   };
   private static final String[] FREEZE_LINES = new String[]{
      "Бррр! Зубы стучат! Вытащи меня из этого холодного снега!",
      "Ай, лапы заледенели! Рыхлый снег это ловушка!",
      "Холодно! Я превращаюсь в сосульку! Помоги выбраться!",
      "Д-д-дрожу весь! Кожаные ботинки бы сюда!",
      "Брр, мороз пробирает до хвоста! Хочу к печке!",
      "Ой, нос замерз! Тут слишком холодно для кота!",
      "Уши обледенели! Ломай этот снег, я в нем застрял!"
   };
   private static final String[] CACTUS_BERRY_LINES = new String[]{
      "Ай! Колючка! Кто вообще придумал кусачие растения?!",
      "Ауч! Укололся! Этот куст явно настроен враждебно!",
      "Мяу! Острые иголки прямо в лапу!",
      "Ой, колется! Обхожу эту зеленую гадость стороной!",
      "Ай-ай! Вся шерсть в колючках!",
      "Фырк! Меня только что обидело растение! Это нечестно!"
   };
   private static final String[] MAGMA_LINES = new String[]{
      "Ай! Пол горячий! Надо на шифте или обходить магму!",
      "Ой-ой, пятки жжет! Это ж магмовый блок!",
      "Горячо лапам! Кто расстелил тут раскаленный ковер?!",
      "Прыг-прыг! На этом камне стоять невозможно, жжется!"
   };
   private static final String[] DROWN_SUFFOCATE_LINES = new String[]{
      "Буль-буль! Воздуха нет! Выплываем!",
      "Кхе-кхе! Задыхаюсь! Срочно на поверхность!",
      "Ай, тесно и дышать нечем! Выбираюсь отсюда!",
      "Пузырьки кончились! Вверх, скорее вверх!",
      "Застрял в блоке! Темно и тесно, вытащи меня!"
   };
   private static final String[] POISON_WITHER_LINES = new String[]{
      "Ууух, голова кружится! Что-то мне совсем нехорошо!",
      "Ой, все плывет перед глазами! Молочка бы выпить!",
      "Фу, гадость какая, тошнит! Надеюсь скоро пройдет!",
      "Эх, мутит сильно! Прикрой меня, пока я в себя прихожу!",
      "В глазах двоится! Ненавижу яды и ведьм!"
   };
   private static final String[] CREEPER_ALERT_LINES = new String[]{
      "ОЙ! КРИПЕР РЯДОМ! ОТОЙДИ ПОКА НЕ БАХНУЛО!",
      "Тссс слышишь?! Зеленый шипит! Бежим назад!",
      "КРИПЕР! Не дай ему взорвать нашу красоту!",
      "Осторожно! Вон тот зеленый сейчас рванет!",
      "ААА, крипер! Я потом снова чинить не хочу, бей и отходи!",
      "Тревога! Крипер подкрался! Держи дистанцию!",
      "Уши прижал! Зеленая бомба прямо рядом с нами!"
   };
   private static final String[] LOW_HP_LINES = new String[]{
      "Ой, мне совсем больно! Прикрой меня, дай передохнуть!",
      "Уф, еле на лапах держусь! Поесть бы чего-нибудь вкусного!",
      "Мало здоровья осталось! Давай на секунду отступим!",
      "Ай, сильно досталось! Мне нужно подлечиться!",
      "Ох, еще пару ударов и я свалюсь! Береги меня!",
      "Мне нехорошо, сердечек почти нет! Дай перевести дух!"
   };
   private static final String[] HUNGRY_LINES = new String[]{
      "Уррр! Слышишь? Это мой живот поет! Есть что перекусить?",
      "Эх, проголодался я! Хоть бы кусочек рыбки или стейка!",
      "Живот совсем пустой! Покорми Борю, а то сил нет!",
      "Мяу, так есть хочется! Дашь вкусняшку или пожарим чего?",
      "У меня уже в глазах жареная курица мерещится! Я голодный!",
      "Если сейчас не поем, начну грызть деревянный сундук!",
      "Рыбки бы сейчас! Совсем проголодался в наших походах!"
   };
   private static final String[] MORNING_LINES = new String[]{
      "Доброе утро! Погнали, чего стоим?",
      "Рассвет! Солнце встало, зомби горят, кайф!",
      "Новый день! Какие планы?",
      "Доброе утро! Наконец-то светло!",
      "Утро! Пойдём копать, строить или гулять?",
      "Солнце взошло, можно выходить!"
   };
   private static final String[] NIGHT_LINES = new String[]{
      "Ох, темнеет уже! Глаза слипаются, да и монстры скоро вылезут!",
      "Ночь пришла! Может, поставим кроватки и поспим до утра?",
      "Ууу, темно становится! Держи факелы поближе, я рядом!",
      "Сонно как-то! Но если ты не спишь, я буду тебя охранять!",
      "Наступила ночь! Навострил уши, слушаю каждый шорох!",
      "Звезды вышли! Красиво, конечно, но скелеты уже точат стрелы!"
   };
   private static final String[] DEEP_CAVE_LINES = new String[]{
      "Ух, как глубоко мы забрались! Темно, сыро, зато где-то тут прячутся алмазы!",
      "Слушай, эхо в этой пещере жутковатое! Ставь побольше факелов!",
      "Уши навострил! Внизу тихо, но в пещерах тишина всегда обманчивая!",
      "Глубоко под землей! Надеюсь, крипер не свалится нам прямо на голову!",
      "Ого, мы на глубине сланца! Тут самые жирные руды и самые страшные звуки!",
      "Темновато тут! Хорошо, что у меня кошачье чутье, не пропадем!"
   };
   private static final String[] NETHER_ARRIVAL_LINES = new String[]{
      "Ух, жарища в Незере! Только не урони меня в лаву, ладно?",
      "Мы в Аду! Огонь, лава и гасты, держимся вместе!",
      "Ой, тут пахнет серой и поджаренным беконом! Будь начеку!",
      "Незер! Не забудь надеть что-нибудь золотое, чтобы пиглины не злились!",
      "Вот это пекло! Глаза от жара щурятся, идем аккуратно!"
   };
   private static final String[] END_ARRIVAL_LINES = new String[]{
      "Ого, это Энд! Бездна со всех сторон, смотрим под ноги!",
      "Ух ты, фиолетовое небо и эндермены повсюду! Главное не смотреть им в глаза!",
      "Мы в Краю! Аж мурашки по шерсти, но вдвоем мы справимся!",
      "Энд! Держись подальше от края острова, я тебя прикрою!",
      "Какое странное место! Даже воздух тут звенит от магии!"
   };
   private static final String[] OVERWORLD_RETURN_LINES = new String[]{
      "Дом, милый дом! Как же хорошо снова видеть траву и небо!",
      "Фух, вернулись в обычный мир! Тут дышится намного легче!",
      "Наконец-то обратно! Солнце, воздух, никаких гастов над головой!",
      "Ура, обычный мир! Сразу и уши расслабились!"
   };
   private static final String[] DANCE_MUSIC_LINES = new String[]{
      "О, музыка! Классная пластинка!",
      "Хороший трек, качает!",
      "О, пластинку поставил! Норм тема!",
      "Люблю эту мелодию!",
      "Хорошая музыка, аж присесть в ритм хочется!"
   };
   private static final String[] VICTORY_LINES = new String[]{
      "Есть! Отлично сработали! Никто нас не остановит!",
      "Ура! Мы лучшие!",
      "Победа за нами! Вот это команда!",
      "Готово! Не зря я тренировал когти!",
      "Красиво разобрались! Даже шерсть не помяли!"
   };
   private static final String[] IDLE_BANTER_LINES = new String[]{
      "Тихо тут. Хорошо.",
      "Эй, я рядом если что.",
      "Рыбки бы сейчас пожарить.",
      "Всё спокойно вокруг, мобов не видно.",
      "Интересно, о чём жители думают, когда весь день хмыкают?",
      "Вон то облако похоже на лосося. Или я просто есть хочу.",
      "Я не мурчал! Ну ладно, чуть-чуть.",
      "Хорошо, когда никто не шипит за спиной.",
      "Чего дальше делать будем?"
   };
   private static final String[] CHAT_HELLO_LINES = new String[]{
      "Привет-привет! Рад тебя видеть!",
      "О, привет! Как ты?",
      "Мяу, привет! Я тут, рядом!",
      "Привет! Ты мне всегда поднимаешь настроение.",
      "Приветик! Ушки навострил, слушаю тебя!"
   };
   private static final String[] CHAT_HOW_ARE_YOU_LINES = new String[]{
      "У меня всё хорошо! Усы на месте, настроение отличное.",
      "Замечательно! Когда ты рядом, мне никогда не скучно.",
      "Хорошо! Чуть бы рыбки, и вообще счастье.",
      "Всё отлично! А ты как?",
      "Бодро и уютно! Надеюсь, сегодня без криперов."
   };
   private static final String[] CHAT_PRAISE_LINES = new String[]{
      "Мур-мур, спасибо! Так приятно слышать!",
      "Хех, я стараюсь для тебя!",
      "Ой, ну ты меня засмущал! Спасибо!",
      "Мрр! Ты тоже самый лучший друг на свете!",
      "Спасибо! У меня аж хвост распушился!"
   };
   private static final String[] CHAT_GOODNIGHT_LINES = new String[]{
      "Спокойной ночи! Пусть приснится что-то доброе.", "Добрых снов! Я рядышком.", "Мур, спокойной ночки! Увидимся утром!"
   };
   private static final String[] CHAT_EARS_LINES = new String[]{
      "Смотри, ушки туда-сюда! Милые, правда?", "Дерг-дерг ушками! Слышу каждый шорох!", "Мяу! Мои кошачьи ушки всегда начеку!"
   };
   private static final String[] PHILOSOPHY_LINES = new String[]{
      "Если у котов девять жизней, я бы все девять с тобой бегал.",
      "Нормально так, можно минутку передохнуть.",
      "Интересно, о чём корова думает, когда просто стоит в поле?",
      "Хорошо, когда есть база, куда вернуться.",
      "С тобой в любом биоме веселее, чем одному.",
      "Лапы чуть устали, но я ещё готов бегать!"
   };
   private static final String[] NETHER_PHILOSOPHY_LINES = new String[]{
      "В Аду жарко, аж усы щекочет, но с тобой не страшно.",
      "Ни неба, ни дождя, одна лава шумит.",
      "Хорошо, что за порталом ждёт наш дом.",
      "Держимся подальше от края лавы, ладно?"
   };
   private static final String[] END_PHILOSOPHY_LINES = new String[]{
      "В Энде тихо и пусто, жутковато немного.", "Острова прямо в пустоте висят. Смотри под ноги!", "Хорошо, что потом вернёмся обратно на базу."
   };
   private static final String[] COZY_FIRE_LINES = new String[]{
      "О, тепло у огня! Хорошо тут.",
      "Печка греет, мобов нет, кайф.",
      "Хорошее местечко ты тут сделал!",
      "Слышишь как огонь трещит? Прикольно.",
      "Погрею тут лапы минутку."
   };
   private static final String[] COZY_RAIN_INDOORS_LINES = new String[]{
      "Дождь по крыше стучит, а у нас сухо!",
      "На улице ливень, а я сухой, кайф!",
      "Хорошо, что успели под крышу зайти до дождя.",
      "Пусть там льёт, мы в тепле."
   };
   private static final String[] SUNSET_COZY_LINES = new String[]{
      "Смотри, закат красивый.", "Солнце садится, скоро мобы пойдут.", "Хороший сегодня день вышел!"
   };
   private static final String[] STARRY_NIGHT_LINES = new String[]{
      "Ого, сколько звёзд сегодня.", "Луна яркая, всё видно вокруг.", "Тихо ночью. Главное крипера не прозевать."
   };
   private static final String[] BIOME_COZY_LINES = new String[]{
      "Хорошее место тут.", "Неплохая полянка, можно и базу поставить.", "Спокойно вокруг, ни одного моба."
   };
   private static final String[] CHAT_COZY_LINES = new String[]{"Ага, хорошо тут!", "Согласен, норм место.", "Давай чуть передохнём, я рядом."};

   private static String[] pickPhilosophyLines(class_3218 var0) {
      if (var0 != null) {
         if (var0.method_27983().equals(class_1937.field_25180)) {
            return NETHER_PHILOSOPHY_LINES;
         }

         if (var0.method_27983().equals(class_1937.field_25181)) {
            return END_PHILOSOPHY_LINES;
         }
      }

      return PHILOSOPHY_LINES;
   }

   private BoryaReactionAnimHelper() {
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void playEmote(BoryaEntity var0, class_3218 var1, int var2, int var3) {
      if (var0 != null && var1 != null && !var0.погиб()) {
         BoryaPetNetwork.broadcastEmote(var1, var0.method_5628(), var2, var3);
      }
   }

   public static void playEyeTrickSilent(BoryaEntity var0, int var1, float var2) {
      if (var0 != null && var1 > 0 && var1 != 4 && !var0.погиб() && !var0.method_6113()) {
         try {
            long var3 = var0.method_37908() != null ? var0.method_37908().method_8510() : 0L;
            UUID var5 = var0.method_5667();
            Long var6 = LAST_EYE_TRICK_TICK.get(var5);
            Integer var7 = LAST_EYE_TRICK_ID.get(var5);
            if (var6 != null && var3 >= var6) {
               long var8 = var7 != null && var7 == var1 ? 35L : 12L;
               if (var3 - var6 < var8) {
                  return;
               }
            }

            Eyes var11 = var0.eyes();
            if (var11 != null) {
               LAST_EYE_TRICK_TICK.put(var5, var3);
               LAST_EYE_TRICK_ID.put(var5, var1);
               var11.лицоРеплики(var1, var2);
            }
         } catch (Throwable var10) {
         }
      }
   }

   public static void onVictoryMoment(BoryaEntity var0, class_3218 var1, boolean var2) {
      if (var0 != null && var1 != null && !var0.погиб()) {
         BoryaReactionAnimHelper.ReactionState var3 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaReactionAnimHelper.ReactionState());
         playEmote(var0, var1, 4, 48);
         playEyeTrickSilent(var0, 9, 2.8F);
         BoryaHumanBehaviorHelper.onVictory(var0, var1);
         if (var2) {
            trySpeak(var0, var1, var3, "victory", VICTORY_LINES, "радость", 9, 260L, 60L, null, false);
         }
      }
   }

   public static void tick(BoryaEntity var0, class_3218 var1) {
      if (var0 != null && var1 != null && var0.method_5805() && !var0.погиб() && !var0.вОбмороке() && !var0.method_6113()) {
         long var2 = var1.method_8510();
         BoryaReactionAnimHelper.ReactionState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaReactionAnimHelper.ReactionState());
         class_5321 var5 = var1.method_27983();
         if (var4.lastDimension == null) {
            var4.lastDimension = var5;
            var4.nextIdleBanterTick = var2 + 1500L + RNG.nextInt(1400);
            var4.nextAmbientEyeTick = var2 + 120L + RNG.nextInt(140);
         } else if (!var4.lastDimension.equals(var5)) {
            var4.lastDimension = var5;
            if (var5.equals(class_1937.field_25180)) {
               playEmote(var0, var1, 5, 60);
               trySpeak(var0, var1, var4, "dim_nether", NETHER_ARRIVAL_LINES, "удивление", 6, 600L, 60L, nearestPlayerEye(var1, var0, 24.0), true);
            } else if (var5.equals(class_1937.field_25181)) {
               playEmote(var0, var1, 5, 60);
               trySpeak(var0, var1, var4, "dim_end", END_ARRIVAL_LINES, "удивление", 6, 600L, 60L, nearestPlayerEye(var1, var0, 24.0), true);
            } else if (var5.equals(class_1937.field_25179)) {
               playEmote(var0, var1, 9, 60);
               trySpeak(var0, var1, var4, "dim_over", OVERWORLD_RETURN_LINES, "радость", 9, 600L, 60L, nearestPlayerEye(var1, var0, 24.0), true);
            }
         }

         if (!BoryaPetHelper.isAnyPetSessionActive(var0)) {
            if (!BoryaFriendAnimHelper.isActive(var0)) {
               boolean var6 = (var0.method_5771() || var0.method_5809()) && !var0.method_6059(class_1294.field_5918);
               if (var6) {
                  var4.wasInDangerFire = true;
                  if (var2 >= var4.nextLavaVfxTick) {
                     var4.nextLavaVfxTick = var2 + 16L;
                     playEmote(var0, var1, 1, 30);
                     playEyeTrickSilent(var0, 16, 1.6F);
                     var1.method_14199(class_2398.field_11251, var0.method_23317(), var0.method_23318() + 1.1, var0.method_23321(), 4, 0.25, 0.3, 0.25, 0.02);
                  }

                  trySpeak(var0, var1, var4, "lava_panic", LAVA_PANIC_LINES, "страх", 16, 100L, 45L, nearestPlayerEye(var1, var0, 24.0), true);
               } else {
                  if (var4.wasInDangerFire) {
                     var4.wasInDangerFire = false;
                     playEmote(var0, var1, 3, 48);
                     trySpeak(var0, var1, var4, "fire_survived", FIRE_SURVIVED_LINES, "радость", 10, 200L, 65L, nearestPlayerEye(var1, var0, 20.0), false);
                  }

                  if (!var0.method_5765() && !var0.method_24828() && !var0.method_5799() && !var0.method_6128()) {
                     double var7 = var0.field_6017;
                     if (var7 > var4.peakFallDist) {
                        var4.peakFallDist = var7;
                     }

                     if (var7 >= 4.0 && var0.method_18798().field_1351 < -0.5 && !var4.wasAirFalling) {
                        var4.wasAirFalling = true;
                        playEmote(var0, var1, 13, 42);
                        playEyeTrickSilent(var0, 16, 2.2F);
                        trySpeak(var0, var1, var4, "fall_air", FALL_AIR_LINES, "страх", 16, 130L, 45L, null, true);
                     }
                  } else if (var0.method_24828() || var0.method_5799()) {
                     if (var4.wasAirFalling && var4.peakFallDist >= 5.2 && !var0.method_5799()) {
                        playEmote(var0, var1, 14, 42);
                        trySpeak(var0, var1, var4, "hard_land", HARD_LAND_LINES, "грусть", 5, 180L, 60L, nearestPlayerEye(var1, var0, 18.0), false);
                     }

                     var4.wasAirFalling = false;
                     var4.peakFallDist = 0.0;
                  }

                  if (var0.method_40071() && var2 >= var4.nextFreezeCheckTick) {
                     var4.nextFreezeCheckTick = var2 + 20L;
                     playEmote(var0, var1, 2, 46);
                     playEyeTrickSilent(var0, 16, 2.0F);
                     trySpeak(var0, var1, var4, "freeze", FREEZE_LINES, "страх", 16, 180L, 65L, nearestPlayerEye(var1, var0, 20.0), true);
                  }

                  boolean var14 = var0.method_5799();
                  if (var14) {
                     var4.wasInWater = true;
                  } else if (var4.wasInWater && var0.method_24828()) {
                     var4.wasInWater = false;
                     playEmote(var0, var1, 3, 40);
                     playEyeTrickSilent(var0, 14, 2.2F);
                     var1.method_14199(class_2398.field_11202, var0.method_23317(), var0.method_23318() + 0.9, var0.method_23321(), 10, 0.35, 0.35, 0.35, 0.08);
                     var1.method_8396(null, var0.method_24515(), class_3417.field_15042, class_3419.field_15254, 0.55F, 1.25F);
                     trySpeak(var0, var1, var4, "water_shake", WATER_SHAKE_LINES, "грусть", 14, 400L, 85L, nearestPlayerEye(var1, var0, 16.0), false);
                  }

                  if (var2 >= var4.nextPeriodicCheckTick) {
                     var4.nextPeriodicCheckTick = var2 + 20L;
                     class_1657 var8 = findNearestPlayer(var1, var0, 20.0);
                     if (var8 != null) {
                        if (var1.method_8407() != class_1267.field_5801 && var2 >= var4.nextCreeperScanTick) {
                           var4.nextCreeperScanTick = var2 + 30L;
                           class_238 var9 = var0.method_5829().method_1009(6.0, 3.0, 6.0);

                           for (class_1548 var12 : var1.method_8390(
                              class_1548.class, var9, var0x -> var0x != null && var0x.method_5805() && !var0x.method_31481()
                           )) {
                              if (var12.method_7000() || var12.method_7007() > 0 || var12.method_5858(var0) <= 20.0) {
                                 playEmote(var0, var1, 5, 48);
                                 playEyeTrickSilent(var0, 16, 2.5F);
                                 trySpeak(var0, var1, var4, "creeper_alert", CREEPER_ALERT_LINES, "страх", 16, 170L, 45L, var12.method_33571(), true);
                                 return;
                              }
                           }
                        }

                        if (var0.method_6059(class_1294.field_5899) || var0.method_6059(class_1294.field_5920) || var0.method_6059(class_1294.field_5916)) {
                           playEmote(var0, var1, 16, 46);
                           playEyeTrickSilent(var0, 12, 2.2F);
                           trySpeak(var0, var1, var4, "poison", POISON_WITHER_LINES, "грусть", 12, 250L, 75L, var8.method_33571(), false);
                        } else if (var0.method_6032() > 0.0F
                           && var0.method_6032() <= var0.method_6063() * 0.32F
                           && trySpeak(var0, var1, var4, "low_hp", LOW_HP_LINES, "страх", 16, 480L, 85L, var8.method_33571(), false)) {
                           playEmote(var0, var1, 5, 50);
                        } else {
                           try {
                              double var15 = var0.meters() != null ? var0.meters().value("сытость") : 10.0;
                              if (var15 <= 2.8 && trySpeak(var0, var1, var4, "hungry", HUNGRY_LINES, "грусть", 12, 820L, 95L, var8.method_33571(), false)) {
                                 playEmote(var0, var1, 10, 55);
                                 return;
                              }
                           } catch (Throwable var13) {
                           }

                           if (!BoryaAfkAnimHelper.isPlayingAfkAnim(var0)) {
                              if (var2 >= var4.nextJukeboxScanTick) {
                                 var4.nextJukeboxScanTick = var2 + 100L;
                                 var4.nearPlayingJukebox = hasPlayingJukeboxNearby(var1, var0.method_24515(), 9);
                              }

                              if (var4.nearPlayingJukebox) {
                                 if (var2 >= var4.nextDanceEmoteTick) {
                                    var4.nextDanceEmoteTick = var2 + 50L;
                                    playEmote(var0, var1, 12, 95);
                                    playEyeTrickSilent(var0, 9, 3.2F);
                                 }

                                 trySpeak(var0, var1, var4, "jukebox_dance", DANCE_MUSIC_LINES, "радость", 9, 650L, 95L, var8.method_33571(), false);
                              } else if (!CoreBugFixHooks.isAiChatMuteScriptedSpeech()) {
                                 if (var1.method_27983().equals(class_1937.field_25179)) {
                                    boolean var16 = var1.method_8311(var0.method_24515().method_10084());
                                    if (var16) {
                                       if (var1.method_8546()) {
                                          if (trySpeak(var0, var1, var4, "thunder", THUNDER_LINES, "страх", 16, 1200L, 95L, var8.method_33571(), false)) {
                                             playEmote(var0, var1, 5, 50);
                                             return;
                                          }
                                       } else if (var1.method_8520(var0.method_24515().method_10084())
                                          && trySpeak(var0, var1, var4, "rain", RAIN_LINES, "грусть", 14, 1400L, 95L, var8.method_33571(), false)) {
                                          playEmote(var0, var1, 2, 50);
                                          return;
                                       }
                                    } else if (var1.method_8419()
                                       && var0.method_24515().method_10264() >= 56
                                       && trySpeak(
                                          var0, var1, var4, "cozy_rain_indoors", COZY_RAIN_INDOORS_LINES, "радость", 7, 1500L, 95L, var8.method_33571(), false
                                       )) {
                                       playEmote(var0, var1, 9, 55);
                                       var1.method_14199(
                                          class_2398.field_11201,
                                          var0.method_23317(),
                                          var0.method_23318() + 1.9,
                                          var0.method_23321(),
                                          2,
                                          0.25,
                                          0.15,
                                          0.25,
                                          0.01
                                       );
                                       return;
                                    }
                                 }

                                 if (var2 >= var4.nextCozyScanTick) {
                                    var4.nextCozyScanTick = var2 + 80L;
                                    var4.nearWarmHearth = hasWarmCozyBlockNearby(var1, var0.method_24515(), 4);
                                 }

                                 if (var4.nearWarmHearth && var0.method_5858(var8) <= 100.0 && !CoreBugFixHooks.isPhase8ExclusiveActive(var0)) {
                                    if (!hasWarmCozyBlockNearby(var1, var0.method_24515(), 4)) {
                                       var4.nearWarmHearth = false;
                                    } else if (trySpeak(var0, var1, var4, "cozy_fire", COZY_FIRE_LINES, "радость", 7, 1800L, 95L, var8.method_33571(), false)) {
                                       playEmote(var0, var1, 9, 58);
                                       var1.method_14199(
                                          class_2398.field_11201,
                                          var0.method_23317(),
                                          var0.method_23318() + 1.9,
                                          var0.method_23321(),
                                          2,
                                          0.25,
                                          0.15,
                                          0.25,
                                          0.01
                                       );
                                       return;
                                    }
                                 }

                                 if (var1.method_27983().equals(class_1937.field_25179)
                                    && var0.method_24515().method_10264() <= 20
                                    && !var1.method_8311(var0.method_24515().method_10084())
                                    && var1.method_22339(var0.method_24515()) <= 7
                                    && trySpeak(var0, var1, var4, "deep_cave", DEEP_CAVE_LINES, "вопрос", 15, 1800L, 100L, var8.method_33571(), false)) {
                                    playEmote(var0, var1, 7, 55);
                                 } else {
                                    if (var1.method_27983().equals(class_1937.field_25179)) {
                                       long var17 = var1.method_8532() % 24000L;
                                       if (var17 >= 11700L && var17 <= 13100L && var1.method_8311(var0.method_24515().method_10084())) {
                                          if (trySpeak(var0, var1, var4, "sunset_cozy", SUNSET_COZY_LINES, "радость", 9, 2600L, 95L, var8.method_33571(), false)
                                             )
                                           {
                                             playEmote(var0, var1, 7, 55);
                                             return;
                                          }
                                       } else if (var17 >= 14500L
                                          && var17 <= 21500L
                                          && !var1.method_8419()
                                          && var1.method_8311(var0.method_24515().method_10084())
                                          && trySpeak(
                                             var0, var1, var4, "starry_night", STARRY_NIGHT_LINES, "спокойно", 0, 2600L, 95L, var8.method_33571(), false
                                          )) {
                                          playEmote(var0, var1, 7, 55);
                                          return;
                                       }

                                       int var22 = var17 < 23400L && var17 >= 1400L ? (var17 >= 12600L ? 2 : 1) : 0;
                                       if (var4.lastDayPhase != -1 && var4.lastDayPhase != var22 && var1.method_8311(var0.method_24515().method_10084())) {
                                          if (var22 != 0 || var17 < 23400L && var17 >= 1400L) {
                                             if (var22 == 2 && var17 >= 12600L && var17 <= 14500L) {
                                                playEmote(var0, var1, 11, 60);
                                                trySpeak(var0, var1, var4, "night", NIGHT_LINES, "спокойно", 2, 2800L, 320L, var8.method_33571(), false);
                                             }
                                          } else {
                                             playEmote(var0, var1, 9, 60);
                                             trySpeak(var0, var1, var4, "morning", MORNING_LINES, "радость", 9, 2800L, 320L, var8.method_33571(), false);
                                          }
                                       }

                                       var4.lastDayPhase = var22;
                                    }

                                    if (var2 >= var4.nextAmbientEyeTick) {
                                       var4.nextAmbientEyeTick = var2 + 500L + RNG.nextInt(320);
                                       if (var0.bubble() == null || !var0.bubble().говорит()) {
                                          int var18 = var1.method_22339(var0.method_24515());
                                          if (var18 <= 5) {
                                             playEyeTrickSilent(var0, 15, 2.0F);
                                          } else if (var1.method_8520(var0.method_24515().method_10084())) {
                                             playEyeTrickSilent(var0, 14, 2.0F);
                                          } else {
                                             int[] var20 = new int[]{1, 9};
                                             playEyeTrickSilent(var0, var20[RNG.nextInt(var20.length)], 2.0F);
                                          }
                                       }
                                    }

                                    if (var2 >= var4.nextIdleBanterTick && !CoreBugFixHooks.isPhase8ExclusiveActive(var0) && var0.method_5858(var8) <= 130.0) {
                                       var4.nextIdleBanterTick = var2 + 3600L + RNG.nextInt(2400);
                                       int var19 = RNG.nextInt(100);
                                       if (var19 < 35) {
                                          playEmote(var0, var1, 7, 52);
                                          trySpeak(
                                             var0, var1, var4, "philosophy", pickPhilosophyLines(var1), "спокойно", 0, 2800L, 320L, var8.method_33571(), false
                                          );
                                       } else if (var19 < 62
                                          && var1.method_27983().equals(class_1937.field_25179)
                                          && var1.method_8311(var0.method_24515().method_10084())) {
                                          playEmote(var0, var1, 9, 50);
                                          trySpeak(var0, var1, var4, "biome_cozy", BIOME_COZY_LINES, "радость", 9, 2800L, 320L, var8.method_33571(), false);
                                       } else {
                                          int[] var21 = new int[]{9, 6, 7, 15};
                                          int[] var23 = new int[]{0, 9, 1, 9};
                                          int var24 = RNG.nextInt(var21.length);
                                          playEmote(var0, var1, var21[var24], 50);
                                          trySpeak(
                                             var0,
                                             var1,
                                             var4,
                                             "idle_banter",
                                             IDLE_BANTER_LINES,
                                             "радость",
                                             var23[var24],
                                             2800L,
                                             320L,
                                             var8.method_33571(),
                                             false
                                          );
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void onHurt(BoryaEntity var0, class_3218 var1, class_1282 var2, float var3) {
      if (var0 != null && var1 != null && var2 != null && !(var3 <= 0.0F) && !var0.погиб() && !var0.вОбмороке()) {
         if (var2.method_5529() instanceof class_3222) {
            playEmote(var0, var1, 14, 32);
            playEyeTrickSilent(var0, 13, 2.0F);
         } else {
            BoryaReactionAnimHelper.ReactionState var4 = STATES.computeIfAbsent(var0.method_5667(), var0x -> new BoryaReactionAnimHelper.ReactionState());
            class_243 var5 = nearestPlayerEye(var1, var0, 22.0);
            if (var2.method_49708(class_8111.field_42338) || var2.method_49708(class_8111.field_42335) || var2.method_49708(class_8111.field_42337)) {
               playEmote(var0, var1, 1, 44);
               trySpeak(var0, var1, var4, "lava_panic", LAVA_PANIC_LINES, "страх", 16, 95L, 45L, var5, true);
            } else if (var2.method_49708(class_8111.field_42339)) {
               playEmote(var0, var1, 1, 36);
               trySpeak(var0, var1, var4, "magma", MAGMA_LINES, "страх", 5, 150L, 55L, var5, true);
            } else if (var2.method_49708(class_8111.field_42344) || var2.method_49708(class_8111.field_42353)) {
               playEmote(var0, var1, 14, 34);
               trySpeak(var0, var1, var4, "cactus_berry", CACTUS_BERRY_LINES, "грусть", 5, 150L, 55L, var5, false);
            } else if (var2.method_49708(class_8111.field_42342) || var2.method_49708(class_8111.field_42340)) {
               playEmote(var0, var1, 16, 40);
               trySpeak(var0, var1, var4, "drown_wall", DROWN_SUFFOCATE_LINES, "страх", 16, 130L, 50L, var5, true);
            } else if (var2.method_49708(class_8111.field_42354)) {
               playEmote(var0, var1, 2, 44);
               trySpeak(var0, var1, var4, "freeze", FREEZE_LINES, "страх", 16, 150L, 55L, var5, true);
            } else if (var2.method_48789(class_8103.field_42250) && var3 >= 2.5F) {
               playEmote(var0, var1, 14, 40);
               trySpeak(var0, var1, var4, "hard_land", HARD_LAND_LINES, "грусть", 5, 150L, 55L, var5, false);
            } else if (var2.method_48789(class_8103.field_42249)) {
               playEmote(var0, var1, 5, 55);
               playEyeTrickSilent(var0, 16, 2.5F);
            } else if (!var2.method_49708(class_8111.field_42349) && !var2.method_49708(class_8111.field_42350)) {
               playEmote(var0, var1, 14, 28);
               playEyeTrickSilent(var0, 5, 1.4F);
            } else {
               playEmote(var0, var1, 16, 42);
               trySpeak(var0, var1, var4, "poison", POISON_WITHER_LINES, "грусть", 12, 200L, 65L, var5, false);
            }
         }
      }
   }

   public static boolean isSocialOrEmoteChat(String var0) {
      if (var0 == null || var0.isEmpty()) {
         return false;
      } else {
         return containsCommandIntent(var0)
            ? false
            : isWaveHelloChat(var0) || isPraiseChat(var0) || isGoodnightChat(var0) || isEarsChat(var0) || isPhilosophyChat(var0) || isCozyChat(var0);
      }
   }

   private static boolean containsCommandIntent(String var0) {
      return var0.contains("добуд")
         || var0.contains("копа")
         || var0.contains("иди ")
         || var0.contains("пошли")
         || var0.contains("спать")
         || var0.contains("ложись")
         || var0.contains("домой")
         || var0.contains("сундук")
         || var0.contains("пожар")
         || var0.contains("переплав")
         || var0.contains("рыбалк")
         || var0.contains("огород")
         || var0.contains("шахт")
         || var0.contains("стой")
         || var0.contains("хватит")
         || var0.contains("отдай")
         || var0.contains("скинь")
         || var0.contains("возьми")
         || var0.contains("портал")
         || var0.contains("атаку")
         || var0.contains("бей ")
         || var0.contains("тп ")
         || var0.contains("телепорт")
         || var0.contains("ко мне")
         || var0.contains("за мной");
   }

   private static boolean isPhilosophyChat(String var0) {
      return var0.contains("философ")
         || var0.contains("умную мысль")
         || var0.contains("умное")
         || var0.contains("о чем думаешь")
         || var0.contains("о чем ты думаешь")
         || var0.contains("смысл жизни")
         || var0.contains("поговори со мной")
         || var0.contains("расскажи мысли")
         || var0.contains("мудрость");
   }

   private static boolean isCozyChat(String var0) {
      return var0.contains("уютно")
         || var0.contains("как красиво")
         || var0.contains("хорошо тут")
         || var0.contains("давай отдохнем")
         || var0.contains("посидим")
         || var0.contains("тепло тут");
   }

   private static boolean isWaveHelloChat(String var0) {
      return var0.equals("привет")
         || var0.equals("привет боря")
         || var0.equals("боря привет")
         || var0.equals("здарова")
         || var0.equals("здарова боря")
         || var0.equals("ку боря")
         || var0.equals("доброе утро")
         || var0.equals("доброе утро боря");
   }

   private static boolean isHowAreYouChat(String var0) {
      return var0.contains("как дела") || var0.contains("как ты") || var0.contains("как настроение") || var0.contains("че как");
   }

   private static boolean isPraiseChat(String var0) {
      return var0.contains("молодец")
         || var0.contains("красавчик")
         || var0.contains("хороший кот")
         || var0.contains("умничка")
         || var0.contains("люблю тебя боря")
         || var0.equals("спасибо боря")
         || var0.equals("боря спасибо");
   }

   private static boolean isGoodnightChat(String var0) {
      return var0.contains("спокойной ночи") || var0.contains("сладких снов") || var0.equals("доброй ночи");
   }

   private static boolean isEarsChat(String var0) {
      return var0.contains("пошевели уш") || var0.contains("ушками") || var0.contains("подмигни");
   }

   public static void tryHandleSocialChat(class_3218 var0, class_3222 var1, String var2) {
      if (var0 != null && var1 != null && var2 != null) {
         BoryaEntity var3 = BoryaCookingHelper.findNearestBorya(var0, var1, 24.0);
         if (var3 != null && !var3.погиб() && !var3.вОбмороке()) {
            BoryaReactionAnimHelper.ReactionState var4 = STATES.computeIfAbsent(var3.method_5667(), var0x -> new BoryaReactionAnimHelper.ReactionState());
            class_243 var5 = var1.method_33571();
            if (isPhilosophyChat(var2)) {
               playEmote(var3, var0, 7, 65);
               speakNonRepeating(var3, var4, "philosophy", pickPhilosophyLines(var0), "спокойно", 0, var5);
            } else if (isCozyChat(var2)) {
               playEmote(var3, var0, 9, 60);
               var0.method_14199(class_2398.field_11201, var3.method_23317(), var3.method_23318() + 1.9, var3.method_23321(), 4, 0.3, 0.2, 0.3, 0.02);
               speakNonRepeating(var3, var4, "chat_cozy", CHAT_COZY_LINES, "радость", 9, var5);
            } else if (isEarsChat(var2)) {
               playEmote(var3, var0, 12, 70);
               speakNonRepeating(var3, var4, "chat_ears", CHAT_EARS_LINES, "радость", 9, var5);
            } else if (isWaveHelloChat(var2)) {
               playEmote(var3, var0, 6, 55);
               speakNonRepeating(var3, var4, "chat_hello", CHAT_HELLO_LINES, "радость", 9, var5);
            } else if (isHowAreYouChat(var2)) {
               playEmote(var3, var0, 15, 55);
               speakNonRepeating(var3, var4, "chat_how", CHAT_HOW_ARE_YOU_LINES, "радость", 9, var5);
            } else if (isPraiseChat(var2)) {
               playEmote(var3, var0, 4, 60);
               var0.method_14199(class_2398.field_11201, var3.method_23317(), var3.method_23318() + 1.9, var3.method_23321(), 5, 0.35, 0.25, 0.35, 0.02);
               speakNonRepeating(var3, var4, "chat_praise", CHAT_PRAISE_LINES, "радость", 9, var5);
            } else if (isGoodnightChat(var2)) {
               playEmote(var3, var0, 11, 65);
               speakNonRepeating(var3, var4, "chat_gn", CHAT_GOODNIGHT_LINES, "спокойно", 2, var5);
            }
         }
      }
   }

   private static boolean trySpeak(
      BoryaEntity var0,
      class_3218 var1,
      BoryaReactionAnimHelper.ReactionState var2,
      String var3,
      String[] var4,
      String var5,
      int var6,
      long var7,
      long var9,
      class_243 var11,
      boolean var12
   ) {
      long var13 = var1.method_8510();
      long var15 = var2.categoryCooldown.getOrDefault(var3, 0L);
      if (var13 < var15) {
         return false;
      }

      if (!var12 && var13 < var2.globalSpeakCooldownUntil) {
         return false;
      }

      if (!var12) {
         try {
            if (var0.bubble() != null && var0.bubble().говорит()) {
               return false;
            }
         } catch (Throwable var18) {
         }
      }

      var2.categoryCooldown.put(var3, var13 + var7);
      var2.globalSpeakCooldownUntil = var13 + var9;
      speakNonRepeating(var0, var2, var3, var4, var5, var6, var11);
      return true;
   }

   private static void speakNonRepeating(
      BoryaEntity var0, BoryaReactionAnimHelper.ReactionState var1, String var2, String[] var3, String var4, int var5, class_243 var6
   ) {
      if (var3 != null && var3.length != 0) {
         int var7 = var1.lastLineIdx.getOrDefault(var2, -1);
         int var8 = RNG.nextInt(var3.length);
         if (var3.length > 1 && var8 == var7) {
            var8 = (var8 + 1 + RNG.nextInt(var3.length - 1)) % var3.length;
         }

         var1.lastLineIdx.put(var2, var8);
         AddonSpeech.speakExact(var0, var3[var8], var4, var5, null, var6);
      }
   }

   private static class_1657 findNearestPlayer(class_3218 var0, BoryaEntity var1, double var2) {
      return var0.method_18460(var1, var2);
   }

   private static class_243 nearestPlayerEye(class_3218 var0, BoryaEntity var1, double var2) {
      class_1657 var4 = var0.method_18460(var1, var2);
      return var4 == null ? null : var4.method_33571();
   }

   private static boolean hasPlayingJukeboxNearby(class_3218 var0, class_2338 var1, int var2) {
      int var3 = var1.method_10263() - var2 >> 4;
      int var4 = var1.method_10263() + var2 >> 4;
      int var5 = var1.method_10260() - var2 >> 4;
      int var6 = var1.method_10260() + var2 >> 4;
      int var7 = var2 * var2;

      for (int var8 = var3; var8 <= var4; var8++) {
         for (int var9 = var5; var9 <= var6; var9++) {
            class_2818 var10 = var0.method_14178().method_21730(var8, var9);
            if (var10 != null) {
               for (class_2586 var12 : var10.method_12214().values()) {
                  if (var12 instanceof class_2619 var13) {
                     class_2338 var14 = var12.method_11016();
                     if (Math.abs(var14.method_10264() - var1.method_10264()) <= 4) {
                        int var15 = var14.method_10263() - var1.method_10263();
                        int var16 = var14.method_10260() - var1.method_10260();
                        if (var15 * var15 + var16 * var16 <= var7 && var13.method_60784() != null && var13.method_60784().method_60754()) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private static boolean hasWarmCozyBlockNearby(class_3218 var0, class_2338 var1, int var2) {
      int var3 = Math.min(var2, 4);
      if (CoreBugFixHooks.hasBlockEntityNearby(var0, var1, var3, 1, 2, var0x -> {
         if (!(var0x instanceof class_3924) && !(var0x instanceof class_2609)) {
            return false;
         }

         class_2680 var1x = var0x.method_11010();
         return var1x.method_28498(class_2741.field_12548) && Boolean.TRUE.equals(var1x.method_11654(class_2741.field_12548));
      })) {
         return true;
      }

      class_2339 var4 = new class_2339();

      for (int var5 = -var3; var5 <= var3; var5++) {
         for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -var3; var7 <= var3; var7++) {
               var4.method_10103(var1.method_10263() + var5, var1.method_10264() + var6, var1.method_10260() + var7);
               if (var0.method_8477(var4)) {
                  class_2680 var8 = var0.method_8320(var4);
                  if (var8.method_27852(class_2246.field_10036) || var8.method_27852(class_2246.field_22089)) {
                     return true;
                  }

                  if ((var8.method_27852(class_2246.field_17350) || var8.method_27852(class_2246.field_23860))
                     && var8.method_28498(class_2741.field_12548)
                     && Boolean.TRUE.equals(var8.method_11654(class_2741.field_12548))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static final class ReactionState {
      long globalSpeakCooldownUntil = 0L;
      final Map<String, Long> categoryCooldown = new ConcurrentHashMap<>();
      final Map<String, Integer> lastLineIdx = new ConcurrentHashMap<>();
      boolean wasInDangerFire = false;
      boolean wasInWater = false;
      boolean wasAirFalling = false;
      double peakFallDist = 0.0;
      int lastDayPhase = -1;
      class_5321<class_1937> lastDimension = null;
      long nextIdleBanterTick = 0L;
      long nextAmbientEyeTick = 0L;
      long nextJukeboxScanTick = 0L;
      long nextDanceEmoteTick = 0L;
      long nextCreeperScanTick = 0L;
      long nextCozyScanTick = 0L;
      long nextLavaVfxTick = 0L;
      long nextFreezeCheckTick = 0L;
      long nextPeriodicCheckTick = 0L;
      boolean nearPlayingJukebox = false;
      boolean nearWarmHearth = false;
   }
}
