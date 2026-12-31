package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DiaryJourney {
   private static final Set<String> CORE = Set.of(
      "first_meet",
      "our_home",
      "first_diamond",
      "mine_trip",
      "tasty_dinner",
      "true_friends",
      "fishing_day",
      "nether_trip",
      "end_journey",
      "combat_hero",
      "campfire_tales",
      "amulet_gift"
   );
   public static final int CORE_TOTAL = 12;
   private static final String DAWN = "path_dawn";
   private static final String STARS = "path_stars";
   private static final String PEAK = "path_peak";
   private static final String DEEP = "path_deep";
   private static final String BOAT = "path_boat";
   private static final String STORM = "path_storm";
   private static final String HOME = "path_home";
   private static final String WEEK = "path_week";
   private static final String TASTE = "path_taste";
   private static final String DIAMONDS = "path_diamonds";
   private static final String VICTORY = "path_victory";
   private static final String PURR = "path_purr";
   private static final List<BoryaDiaryData.ChapterDef> EXTRA = List.of(
      chapter(
         "path_dawn",
         "На минуту раньше",
         "clock",
         "После первого дня встретьте ясное утро под открытым небом, с 6 до 7.",
         "Я проснулся раньше солнца. Хотел тебя растолкать, а ты уже сидишь рядом и смотришь на восток."
      ),
      chapter(
         "path_stars",
         "Самая яркая",
         "spyglass",
         "Выйдите под ясное небо между 23:00 и 1:00.",
         "Мы выбрали по звезде и поспорили, чья ярче. А потом оказалось, что мы показываем на одну и ту же."
      ),
      chapter(
         "path_boat",
         "Второй капитан",
         "oak_boat",
         "Сядьте вдвоём в одну лодку и останьтесь в ней ненадолго.",
         "Мы с тобой в одной лодке. Я назначил себя капитаном и сразу приказал грести к берегу с рыбой."
      ),
      chapter(
         "path_peak",
         "Выше облаков",
         "goat_horn",
         "Поднимитесь вдвоём на высоту Y 170 или выше под открытым небом.",
         "Я крикнул с вершины: «Мяу!» Сразу три горы ответили. Надо будет как-нибудь с ними познакомиться."
      ),
      chapter(
         "path_deep",
         "Тише камня",
         "echo_shard",
         "Спуститесь вдвоём в пещеру на Y −30 или ниже.",
         "Там, в глубине, каждый шаг звучит как чужой. Мы стали идти в ногу. Сразу стало вдвое тише."
      ),
      chapter(
         "path_storm",
         "Считаем до грома",
         "lightning_rod",
         "В грозу попадите вдвоём под открытый дождь.",
         "Сверкнуло! Ты считал секунды до грома, а я считал, сколько ещё шагов до сухого места."
      ),
      chapter(
         "path_home",
         "Запах дома",
         "lantern",
         "После вылазки в Незер вернитесь к отмеченному дому в обычном мире.",
         "За порталом я вытряхнул из шерсти пепел. А у двери пахло деревом, печкой и совсем чуть-чуть мной."
      ),
      chapter(
         "path_week",
         "Семь рассветов",
         "sunflower",
         "На седьмой день знакомства или позже побудьте рядом.",
         "Уже неделю я собираюсь спросить, почему ты выбрал именно меня. Теперь думаю: да я ведь тоже тебя выбрал."
      ),
      chapter(
         "path_taste",
         "Дегустация",
         "pumpkin_pie",
         "Открой три разных подарка, которые нравятся Боре.",
         "Я придумал, как выбрать лучший подарок. Нужен второй круг дегустации. На всякий случай и третий."
      ),
      chapter(
         "path_diamonds",
         "Голубая россыпь",
         "diamond_block",
         "Добудь алмазную руду или подари алмаз. Всего нужно восемь находок.",
         "Я сложил все наши находки в ряд. Выглядит как крошечная речка, только лапы не намокают."
      ),
      chapter(
         "path_victory",
         "Больше не дрожу",
         "shield",
         "Одержите вместе 25 побед над враждебными мобами.",
         "Помнишь, как я прятался за твоей спиной? Теперь, если ты оглядываешься, я уже рядом."
      ),
      chapter(
         "path_purr",
         "Мотор в кармане",
         "pink_wool",
         "Погладь Борю в трёх сеансах с наградой. Между ними проходит шесть минут.",
         "Сначала я старался мурлыкать потише. Но ты подставил вторую ладонь, и тут уж было не остановиться."
      )
   );

   private DiaryJourney() {
   }

   private static BoryaDiaryData.ChapterDef chapter(String id, String title, String icon, String hint, String story) {
      return new BoryaDiaryData.ChapterDef(id, title, "minecraft:" + icon, hint, story);
   }

   public static List<BoryaDiaryData.ChapterDef> extend(List<BoryaDiaryData.ChapterDef> original) {
      List<BoryaDiaryData.ChapterDef> result = new ArrayList<>(original.size() + EXTRA.size());

      for (BoryaDiaryData.ChapterDef c : original) {
         String var10000;
         label28: {
            String var5;
            switch ((var5 = c.id()).hashCode()) {
               case -1369097827:
                  if (var5.equals("amulet_gift")) {
                     var10000 = "Открой 5 основных глав и подойди к Боре вне боя.";
                     break label28;
                  }
                  break;
               case 1471281124:
                  if (var5.equals("true_friends")) {
                     var10000 = "Обними Борю, дай ему пять или погладь в 12 сеансах с наградой.";
                     break label28;
                  }
            }

            var10000 = c.hint();
         }

         String hint = var10000;
         result.add(hint.equals(c.hint()) ? c : new BoryaDiaryData.ChapterDef(c.id(), c.title(), c.iconItemId(), hint, c.story()));
      }

      result.addAll(EXTRA);
      return List.copyOf(result);
   }

   public static boolean isCore(String id) {
      return CORE.contains(id);
   }

   public static int coreCount(Map<String, Long> earned) {
      int count = 0;

      for (String id : CORE) {
         if (earned.containsKey(id)) {
            count++;
         }
      }

      return count;
   }

   public static DiaryJourney.Gauge gauge(String id, DiaryJourney.Progress stats) {
      String var2 = id;
      switch (id.hashCode()) {
         case -1369097827:
            if (var2.equals("amulet_gift")) {
               return new DiaryJourney.Gauge(stats.coreCount(), 5);
            }
            break;
         case -377695521:
            if (var2.equals("path_purr")) {
               return new DiaryJourney.Gauge(stats.pets(), 3);
            }
            break;
         case -377502770:
            if (var2.equals("path_week")) {
               return new DiaryJourney.Gauge(stats.days(), 7);
            }
            break;
         case -258166663:
            if (var2.equals("path_diamonds")) {
               return new DiaryJourney.Gauge(stats.diamonds(), 8);
            }
            break;
         case 1010418277:
            if (var2.equals("combat_hero")) {
               return new DiaryJourney.Gauge(stats.victories(), 5);
            }
            break;
         case 1179440125:
            if (var2.equals("path_taste")) {
               return new DiaryJourney.Gauge(stats.likes(), 3);
            }
            break;
         case 1471281124:
            if (var2.equals("true_friends")) {
               return new DiaryJourney.Gauge(stats.pets(), 12);
            }
            break;
         case 1559871480:
            if (var2.equals("path_victory")) {
               return new DiaryJourney.Gauge(stats.victories(), 25);
            }
      }

      return null;
   }

   private static boolean satisfied(String id, DiaryJourney.Progress stats, DiaryJourney.Scene scene, Map<String, Long> known) {
      DiaryJourney.Gauge gauge = gauge(id, stats);
      if (gauge != null) {
         return gauge.value >= gauge.target;
      }

      if (id.equals("path_boat")) {
         return scene.boat;
      }

      if (!scene.overworld) {
         return false;
      }

      String var5 = id;
      switch (id.hashCode()) {
         case -378072082:
            if (var5.equals("path_dawn")) {
               return stats.days > 1L && scene.sky && scene.clear && scene.time >= 0 && scene.time < 1000;
            }
            break;
         case -378068794:
            if (var5.equals("path_deep")) {
               return scene.underground && scene.highY <= -30;
            }
            break;
         case -377939783:
            if (var5.equals("path_home")) {
               return known.containsKey("nether_trip") && known.containsKey("our_home") && scene.home;
            }
            break;
         case -377711431:
            if (var5.equals("path_peak")) {
               return scene.sky && scene.lowY >= 170;
            }
            break;
         case 1179065287:
            if (var5.equals("path_stars")) {
               return scene.sky && scene.clear && scene.time >= 17000 && scene.time < 19000;
            }
            break;
         case 1179078735:
            if (var5.equals("path_storm")) {
               return scene.storm;
            }
      }

      return false;
   }

   public static List<BoryaDiaryData.ChapterDef> discover(DiaryJourney.Progress stats, DiaryJourney.Scene scene, Map<String, Long> known, long today) {
      List<BoryaDiaryData.ChapterDef> added = new ArrayList<>();

      for (BoryaDiaryData.ChapterDef c : EXTRA) {
         if (!known.containsKey(c.id()) && satisfied(c.id(), stats, scene, known)) {
            known.put(c.id(), Math.max(1L, today));
            added.add(c);
         }
      }

      return added;
   }

   public static List<BoryaDiaryData.ChapterDef> timeline(List<BoryaDiaryData.ChapterDef> chapters, Map<String, Long> earned) {
      Map<String, BoryaDiaryData.ChapterDef> byId = new LinkedHashMap<>();

      for (BoryaDiaryData.ChapterDef c : chapters) {
         byId.put(c.id(), c);
      }

      List<BoryaDiaryData.ChapterDef> result = new ArrayList<>();

      for (String id : earned.keySet()) {
         BoryaDiaryData.ChapterDef c = byId.get(id);
         if (c != null && earned.get(id) != null) {
            result.addFirst(c);
         }
      }

      result.sort(Comparator.<BoryaDiaryData.ChapterDef>comparingLong(cx -> earned.get(cx.id())).reversed());
      return List.copyOf(result);
   }

   public record Gauge(long value, int target) {
      public long filled() {
         return Math.clamp(this.value, 0, this.target);
      }

      public String text() {
         return this.filled() + "/" + this.target;
      }
   }

   public record Progress(long days, int pets, int gifts, int victories, int diamonds, int likes, int coreCount) {
      public static long daysTogether(long today, long first) {
         return Math.max(1L, Math.max(1L, today) - Math.max(1L, first) + 1L);
      }
   }

   public record Scene(
      boolean overworld, int time, int lowY, int highY, boolean sky, boolean clear, boolean underground, boolean boat, boolean storm, boolean home
   ) {
   }
}
