package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class GiftAlbum {
   static final int CAP = 1000000;
   static final int KEEP = 3;
   static final long MAX_DAY = 384307168202283L;
   static final String[] HOBBY = new String[]{"string", "coal", "wheat", "paper", "white_wool"};
   static final String[] NATURE = new String[]{"torch", "poppy", "book", "apple", "flint"};
   static final String[] POCKET = new String[]{"feather", "dandelion", "stick", "sugar", "carrot", "clay_ball", "wheat_seeds"};
   static final Set<String> FOOD = Set.of(
      "cooked_salmon", "cooked_cod", "cooked_beef", "cooked_porkchop", "cookie", "pumpkin_pie", "cake", "sweet_berries", "golden_apple", "baked_potato"
   );
   static final Set<String> LIKED = Set.of(
      "cooked_salmon", "cooked_cod", "cake", "golden_apple", "enchanted_golden_apple", "cookie", "sweet_berries", "diamond", "string", "feather"
   );
   static final Set<String> DISLIKED = Set.of("rotten_flesh", "spider_eye", "fermented_spider_eye", "pufferfish", "poisonous_potato");
   private static final Map<String, GiftAlbum.Card> CARDS = new LinkedHashMap<>();

   static {
      add(
         "string",
         "нить",
         "На берегу так тихо… Подари мне нитку для удочки?",
         "Паутина даёт нить, если срезать её мечом.",
         "Нитка! Ой, она сама дернулась. Честно, я её не трогал!"
      );
      add(
         "coal",
         "уголь",
         "В шахте пахнет грозой. Найдёшь мне уголёк?",
         "Ищи чёрные крапинки в скале. Нужен каменный уголь, не древесный.",
         "Вот и уголёк! Даже лапы теперь в крапинку."
      );
      add(
         "wheat",
         "пшеница",
         "Хочу послушать, как шуршит спелая пшеница. Принесёшь?",
         "Найди золотые колосья на грядке или разбери сноп сена.",
         "Шур-шур… Не смейся. Я репетирую осень."
      );
      add(
         "paper",
         "бумага",
         "Хочу нарисовать карту наших дорог. Мне бы лист бумаги.",
         "Три сахарных тростника в ряд на верстаке. И вот у нас бумага!",
         "На карте сначала нарисую дом. Чтобы всегда знать, куда возвращаться."
      );
      add(
         "white_wool",
         "белая шерсть",
         "А если спать на облаке? Принесёшь белую шерсть?",
         "Постриги белую овцу. Ещё можно сложить четыре нити квадратом.",
         "Похоже на облако. Проверку лапой прошло!"
      );
      add(
         "torch",
         "факел",
         "Я темноты не боюсь. А вот хвост… Подари обычный факел?",
         "Положи уголь над палкой. Подойдёт и древесный уголь.",
         "Видишь, как хвост поднялся? Это он тебе спасибо говорит."
      );
      add(
         "poppy",
         "мак",
         "У окна не хватает красного пятнышка. Найдёшь мне мак?",
         "Поищи красный мак на равнине. У него всего один цветок.",
         "Как будто маленький закат принесли прямо домой."
      );
      add(
         "book",
         "книга",
         "Если закрыть книгу, история спит? Хочу проверить. Принесёшь книгу?",
         "Для обычной книги нужны три листа бумаги и кусочек кожи.",
         "Давай читать вслух по очереди. Я пока полежу на обложке."
      );
      add(
         "apple",
         "яблоко",
         "Хочется чего-нибудь звонкого и хрустящего. Принесёшь яблоко?",
         "Иногда яблоки падают из листвы дуба или тёмного дуба.",
         "Хрусть! Кажется, на том берегу тоже услышали."
      );
      add(
         "flint",
         "кремень",
         "Интересно, что прячется в гравии. Найдёшь кремень?",
         "Из гравия иногда выпадает кремень. Шёлковое касание тут помешает.",
         "Как гладко блестит! И всё это время лежал среди серых камней."
      );
      add(
         "feather",
         "перо",
         "Хочу выиграть у ветра гонку. Подари мне перо?",
         "Присмотрись к курам. Ещё перья встречаются в сундуках затонувших кораблей.",
         "Перо падает, я ловлю. Ты дунь ещё!"
      );
      add(
         "dandelion",
         "одуванчик",
         "Мне бы солнышко в карман. Принесёшь одуванчик?",
         "На равнине ищи маленькие жёлтые цветы.",
         "Смотри, у нас теперь два солнца. И одно всегда рядом."
      );
      add(
         "stick",
         "палка",
         "У меня есть идея для игры. Нужна одна палка!",
         "Две доски одна над другой. Из них получатся четыре палки.",
         "Ты один конец держи, а я за другим охотиться буду!"
      );
      add(
         "sugar",
         "сахар",
         "Вот бы увидеть сладкий снег. Угостишь сахаром?",
         "Из одного сахарного тростника получается сахар.",
         "Как снег, только усы слипаются."
      );
      add(
         "carrot",
         "морковь",
         "Мне сегодня снились кролики. Принесёшь морковку?",
         "Проверь деревенские грядки. Только посади одну морковку обратно.",
         "Морковка! Спрячу за ухом. Ну как, похож на зайца?"
      );
      add(
         "clay_ball",
         "комок глины",
         "Хочу оставить отпечаток лапки. Нужен комок глины.",
         "Серые блоки на дне реки часто оказываются глиной.",
         "Видишь эти четыре ямки? Теперь ты тоже оставь след."
      );
      add(
         "wheat_seeds",
         "семена пшеницы",
         "А что, если начать целое поле с одного семечка? Мне бы семена пшеницы.",
         "Семена пшеницы иногда выпадают из обычной травы.",
         "Такое маленькое, а в нём уже прячется хлеб."
      );
      add(
         "cooked_salmon",
         "жареный лосось",
         "Моя мечта сегодня: жареный лосось. Особенно с дымком!",
         "Приготовь сырого лосося на костре или в печке.",
         "Лосось! Сейчас у меня усы завьются от счастья."
      );
      add(
         "cooked_cod",
         "жареная треска",
         "В животе урчит целое море. Хочу жареную треску!",
         "Приготовь сырую треску на костре или в печке.",
         "Треска, как я люблю! Пока пахнет морем, посидим тут?"
      );
      add(
         "cooked_beef",
         "стейк",
         "Я бы сейчас всё отдал за стейк. Ну, кроме хвоста.",
         "Приготовь сырую говядину в печке или на костре.",
         "Стейк! Секунду, мне надо перестать улыбаться, чтобы откусить."
      );
      add(
         "cooked_porkchop",
         "жареная свинина",
         "Слышишь, как у меня в животе скворчит? Мечтаю о жареной свинине.",
         "Приготовь сырую свинину в печке или на костре.",
         "Угадали даже с корочкой! Вот это угощение."
      );
      add(
         "cookie",
         "печенье",
         "Хочу печенье! Крошки с усов я сам слижу.",
         "На верстаке положи какао-бобы между двумя колосками пшеницы.",
         "Слышишь хруст? Так звучит счастливый кот."
      );
      add(
         "pumpkin_pie",
         "тыквенный пирог",
         "Вот бы тыквенный пирог. Поможешь устроить праздник?",
         "Сложи тыкву, сахар и одно яйцо в сетку крафта.",
         "Тыквенный пирог! Теперь у нас официально праздник."
      );
      add(
         "cake",
         "торт",
         "У меня придумался повод для торта: мы с тобой встретились!",
         "Сверху три ведра молока, в центре яйцо между сахаром, снизу три пшеницы.",
         "Торт! Давай загадаем желание. Моё уже сбылось."
      );
      add(
         "sweet_berries",
         "сладкие ягоды",
         "Хочется сладких ягод. Только лапки в кустах колются.",
         "Ищи в тайге кусты с красными ягодами. Собирать лучше с края.",
         "Усы красные? Значит, ягоды были правильные."
      );
      add(
         "golden_apple",
         "золотое яблоко",
         "Мечтаю о золотом яблоке. Но если оно последнее, оставь себе.",
         "Окружи яблоко восемью золотыми слитками на верстаке.",
         "Какое сияние! Хочу, чтобы нам обоим всегда так везло."
      );
      add(
         "baked_potato",
         "печёный картофель",
         "Мне бы горячую печёную картошку. И место рядом с тобой.",
         "Запеки обычную картошку в печке или на костре.",
         "Ух, горячо! Подую и тебе оставлю кусочек."
      );
      add("diamond", "алмаз", "", "", "Видишь, какая искорка внутри? Похожа на звезду.");
      add("enchanted_golden_apple", "зачарованное золотое яблоко", "", "", "Ух ты. Такие сокровища я даже во сне не встречал.");
   }

   private GiftAlbum() {
   }

   private static void add(String key, String name, String wish, String hint, String thanks) {
      if (CARDS.put(key, new GiftAlbum.Card(name, wish, hint, thanks)) != null) {
         throw new IllegalStateException(key);
      }
   }

   static GiftAlbum.Card card(String id) {
      return CARDS.get(id);
   }

   static boolean known(String id) {
      return id != null && id.length() <= 40 && CARDS.containsKey(id);
   }

   static long day(long ticks) {
      return Math.max(0L, ticks / 24000L) + 1L;
   }

   static String wish(UUID owner, int hobby, int personality, String favorite, long day) {
      int salt = owner.hashCode() & 2147483647;
      long at = day + salt % 28;

      return switch (Math.floorMod(at, 4)) {
         case 0 -> HOBBY[Math.floorMod(hobby, HOBBY.length)];
         case 1 -> POCKET[Math.floorMod(Math.floorDiv(at, 4L) + salt, POCKET.length)];
         case 2 -> NATURE[Math.floorMod(personality, NATURE.length)];
         default -> favorite != null && FOOD.contains(favorite) ? favorite : "cooked_cod";
      };
   }

   static GiftAlbum.Ask ask(String normalized) {
      if (normalized != null && normalized.length() <= 96) {
         String s = normalized.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (s.startsWith("боря ")) {
            s = s.substring(5);
         } else if (s.startsWith("борь ")) {
            s = s.substring(5);
         } else {
            if (!s.endsWith(" боря")) {
               return GiftAlbum.Ask.NONE;
            }

            s = s.substring(0, s.length() - 5);
         }

         String var2 = s;
         switch (s.hashCode()) {
            case -1835934484:
               if (var2.equals("желание дня")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case -1826645661:
               if (var2.equals("что я тебе подарила")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case -1788282484:
               if (var2.equals("вспомни подарки")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case -1650199526:
               if (var2.equals("что подарить")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case -1633054735:
               if (var2.equals("где найти подарок")) {
                  return GiftAlbum.Ask.HINT;
               }
               break;
            case -1567772507:
               if (var2.equals("наши отношения")) {
                  return GiftAlbum.Ask.FRIENDSHIP;
               }
               break;
            case -1397540988:
               if (var2.equals("что я тебе дарила")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case -880509373:
               if (var2.equals("наша дружба")) {
                  return GiftAlbum.Ask.FRIENDSHIP;
               }
               break;
            case -868499692:
               if (var2.equals("мы друзья")) {
                  return GiftAlbum.Ask.FRIENDSHIP;
               }
               break;
            case -298742061:
               if (var2.equals("подсказка к подарку")) {
                  return GiftAlbum.Ask.HINT;
               }
               break;
            case 16489301:
               if (var2.equals("помнишь мои подарки")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case 91252009:
               if (var2.equals("что тебе подарить")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case 226072294:
               if (var2.equals("уровень дружбы")) {
                  return GiftAlbum.Ask.FRIENDSHIP;
               }
               break;
            case 231718827:
               if (var2.equals("какой подарок хочешь")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case 799215223:
               if (var2.equals("история подарков")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case 1188001901:
               if (var2.equals("что я тебе подарил")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case 1354139704:
               if (var2.equals("что ты хочешь в подарок")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case 1466912909:
               if (var2.equals("загадай желание")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case 1556337113:
               if (var2.equals("мои подарки")) {
                  return GiftAlbum.Ask.HISTORY;
               }
               break;
            case 1624041369:
               if (var2.equals("чего хочешь сегодня")) {
                  return GiftAlbum.Ask.WISH;
               }
               break;
            case 1873237201:
               if (var2.equals("подсказка дня")) {
                  return GiftAlbum.Ask.HINT;
               }
               break;
            case 1906182119:
               if (var2.equals("как наша дружба")) {
                  return GiftAlbum.Ask.FRIENDSHIP;
               }
               break;
            case 2031185558:
               if (var2.equals("где искать подарок")) {
                  return GiftAlbum.Ask.HINT;
               }
               break;
            case 2033127980:
               if (var2.equals("что я тебе дарил")) {
                  return GiftAlbum.Ask.HISTORY;
               }
         }

         return GiftAlbum.Ask.NONE;
      } else {
         return GiftAlbum.Ask.NONE;
      }
   }

   static int limit(int n) {
      return Math.clamp(n, 0, 1000000);
   }

   enum Ask {
      NONE,
      WISH,
      HINT,
      HISTORY,
      FRIENDSHIP;
   }

   record Card(String name, String wish, String hint, String thanks) {
   }

   static final class Memory {
      final List<String> recent = new ArrayList<>(3);
      int fulfilled;
      long lastDay;
      long lastSpeakTick = Long.MIN_VALUE;
      long lastAskTick = Long.MIN_VALUE;

      boolean remember(String id, long day, String wanted) {
         if (!GiftAlbum.known(id)) {
            return false;
         }

         this.recent.remove(id);
         this.recent.add(0, id);
         if (this.recent.size() > 3) {
            this.recent.remove(3);
         }

         if (day > this.lastDay && day <= 384307168202283L && id.equals(wanted)) {
            this.lastDay = day;
            this.fulfilled = Math.min(1000000, this.fulfilled + 1);
            return true;
         } else {
            return false;
         }
      }

      void restore(List<String> stored, int total, long day) {
         this.recent.clear();

         for (String id : stored) {
            if (GiftAlbum.known(id) && !this.recent.contains(id)) {
               this.recent.add(id);
            }

            if (this.recent.size() == 3) {
               break;
            }
         }

         this.lastDay = day > 0L && day <= 384307168202283L ? day : 0L;
         this.fulfilled = GiftAlbum.limit(total);
      }

      String history() {
         if (this.recent.isEmpty()) {
            return "Давай начнём нашу коллекцию! Спроси: «Боря, что тебе подарить?»";
         }

         List<String> labels = new ArrayList<>();

         for (String id : this.recent) {
            labels.add(GiftAlbum.card(id).name());
         }

         return "Помню! Последние находки: " + String.join(", ", labels) + ". Исполнено желаний: " + this.fulfilled + ".";
      }

      String answer(GiftAlbum.Ask ask, long day, String wanted, int personality, double friendship) {
         GiftAlbum.Card c = GiftAlbum.card(wanted);
         if (ask == GiftAlbum.Ask.HISTORY) {
            return this.history();
         }

         if (ask == GiftAlbum.Ask.FRIENDSHIP) {
            String var10000;
            if (friendship < 3.5) {
               var10000 = "Я пока осторожничаю. Побудешь со мной?";
            } else if (friendship < 7.0) {
               var10000 = "Уже привыкаю к твоим шагам. И узнаю их издалека!";
            } else {
               switch (Math.floorMod(personality, 5)) {
                  case 0:
                     var10000 = "Если ты первый в пещеру, я второй. Договорились?";
                     break;
                  case 1:
                     var10000 = "Знаешь, где мой дом? Там, где мы с тобой вместе.";
                     break;
                  case 2:
                     var10000 = "Среди всех кубов в мире я бы снова выбрал тебя.";
                     break;
                  case 3:
                     var10000 = "С тобой даже последним печеньем поделюсь!";
                     break;
                  default:
                     var10000 = "По одному следу неинтересно. Давай оставим два!";
               }
            }

            String line = var10000;
            return line + " Дружба: " + Math.round(Math.clamp(friendship, 0.0, 10.0) * 10.0) + "%.";
         } else if (day <= this.lastDay) {
            return "Сегодня мне уже ничего не нужно. Давай просто побудем вместе до завтра.";
         } else {
            return ask == GiftAlbum.Ask.HINT ? c.hint() : c.wish();
         }
      }
   }
}
