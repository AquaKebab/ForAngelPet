package com.boryaaddon.client;

import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.DiaryJourney;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;
import net.minecraft.class_7923;

public final class BoryaDiaryScreen extends class_437 {
   private static final String[] TABS = new String[]{"Обзор", "Цели", "Истории", "Вкусы"};
   private static final int CREAM = -398636;
   private static final int SAND = -2701648;
   private static final int HONEY = -12677;
   private static final int MINT = -6887987;
   private static final int BERRY = -22884;
   private static final int CARD = -13357781;
   private static final int RULE = -10926021;
   private static final int GAP = 4;
   private final class_4185[] tabs = new class_4185[4];
   private class_4185 prev;
   private class_4185 next;
   private int tab;
   private int page;
   private int pages;
   private int panelX;
   private int panelY;
   private int w;
   private int h;
   private int x;
   private int y;
   private int width;
   private int height;
   private int columns;
   private int rows;
   private double scrollCarry;
   private Map<String, Long> earned;
   private List<String> liked;
   private List<String> disliked;
   private DiaryJourney.Progress stats;
   private List<BoryaDiaryData.ChapterDef> stories = List.of();
   private List<BoryaDiaryData.ChapterDef> goals = List.of();
   private List<List<BoryaDiaryScreen.Row>> sheets = List.of();
   private final Map<String, class_1799> icons = new HashMap<>();
   private class_1799 hover;
   private String detail;

   public BoryaDiaryScreen() {
      super(class_2561.method_43470("Дневник приключений Бори"));
   }

   private class_4185 button(String title, int left, int top, int wide, Runnable action) {
      return (class_4185)this.method_37063(
         class_4185.method_46430(class_2561.method_43470(title), b -> action.run()).method_46434(left, top, wide, 18).method_46431()
      );
   }

   protected void method_25426() {
      super.method_25426();
      this.w = Math.min(406, this.field_22789 - 8);
      this.h = Math.min(282, this.field_22790 - 8);
      this.panelX = (this.field_22789 - this.w) / 2;
      this.panelY = (this.field_22790 - this.h) / 2;
      this.x = this.panelX + 10;
      this.y = this.panelY + 47;
      this.width = this.w - 20;
      this.height = this.h - 78;

      for (int i = 0; i < this.tabs.length; i++) {
         int idx = i;
         int start = this.x + (this.width + 3) * i / 4;
         int end = this.x + (this.width + 3) * (i + 1) / 4 - 3;
         this.tabs[i] = this.button(i + 1 + " " + TABS[i], start, this.panelY + 22, end - start, () -> this.choose(idx));
      }

      int foot = this.panelY + this.h - 25;
      int buttonW = Math.min(82, (this.width - 10) / 3);
      this.prev = this.button("< Назад", this.x, foot, buttonW, () -> this.turn(-1));
      this.button("Закрыть", this.x + (this.width - buttonW) / 2, foot, buttonW, this::method_25419);
      this.next = this.button("Далее >", this.x + this.width - buttonW, foot, buttonW, () -> this.turn(1));
      this.icons.clear();
      this.refresh();
   }

   private void refresh() {
      this.earned = BoryaDiaryClient.unlockedChapters;
      this.liked = BoryaDiaryClient.likedItems;
      this.disliked = BoryaDiaryClient.dislikedItems;
      this.stats = new DiaryJourney.Progress(
         DiaryJourney.Progress.daysTogether(BoryaDiaryClient.worldDay, BoryaDiaryClient.firstMeetDay),
         BoryaDiaryClient.totalPets,
         BoryaDiaryClient.totalGifts,
         BoryaDiaryClient.mobsDefeated,
         BoryaDiaryClient.diamondsFound,
         this.liked.size(),
         DiaryJourney.coreCount(this.earned)
      );
      this.stories = DiaryJourney.timeline(BoryaDiaryData.CHAPTERS, this.earned);
      this.goals = BoryaDiaryData.CHAPTERS.stream().filter(c -> this.earned.get(c.id()) == null).toList();
      this.arrange();
   }

   private void choose(int target) {
      if (target >= 0 && target < TABS.length && target != this.tab) {
         this.tab = target;
         this.page = 0;
         this.scrollCarry = 0.0;
         this.arrange();
      }
   }

   private void arrange() {
      this.pages = 1;
      this.sheets = List.of();
      if (this.tab == 1 || this.tab == 2) {
         List<List<BoryaDiaryScreen.Row>> built = new ArrayList<>();
         int space = this.height - (this.tab == 1 ? 14 : 0);
         int remaining = 0;

         for (BoryaDiaryData.ChapterDef c : this.tab == 1 ? this.goals : this.stories) {
            String note;
            if (this.tab == 2) {
               note = "День " + this.earned.get(c.id());
            } else {
               DiaryJourney.Gauge gauge = DiaryJourney.gauge(c.id(), this.stats);
               note = (DiaryJourney.isCore(c.id()) ? "Глава" : "Путь") + (gauge != null ? "  " + gauge.text() : "");
            }

            List<class_5481> lines = this.field_22793.method_1728(class_2561.method_43470(this.tab == 1 ? c.hint() : c.story()), Math.max(12, this.width - 38));
            int total = lines.size();
            int capacity = Math.max(1, (space - 19) / 10);

            for (int offset = 0; offset < Math.max(1, total); offset += capacity) {
               List<class_5481> span = lines.subList(offset, Math.min(offset + capacity, total));
               int box = Math.max(33, 19 + span.size() * 10);
               if (remaining < box) {
                  built.add(new ArrayList<>());
                  remaining = space;
               }

               built.getLast().add(new BoryaDiaryScreen.Row(c, span, box, offset == 0 ? note : "Дальше"));
               remaining -= box + 4;
            }
         }

         this.sheets = built;
         this.pages = Math.max(1, built.size());
      } else if (this.tab == 3) {
         this.columns = Math.max(1, (this.width - 8) / 20);
         this.rows = Math.max(1, (this.height / 2 - 20) / 20);
         int max = Math.max(this.liked.size(), this.disliked.size());
         this.pages = Math.max(1, Math.ceilDiv(max, this.columns * this.rows));
      }

      for (int i = 0; i < this.tabs.length; i++) {
         this.tabs[i].field_22763 = i != this.tab;
      }

      this.turn(0);
   }

   private void turn(int by) {
      this.page = Math.clamp(this.page + by, 0, this.pages - 1);
      this.prev.field_22763 = this.page > 0;
      this.next.field_22763 = this.page + 1 < this.pages;
      this.prev.field_22764 = this.next.field_22764 = this.pages > 1;
   }

   public boolean method_25421() {
      return false;
   }

   public boolean method_25404(int key, int scanCode, int modifiers) {
      if (key >= 49 && key <= 52) {
         this.choose(key - 49);
         return true;
      }

      if (key != 268 && key != 269) {
         if (key != 266 && key != 267 && key != 263 && key != 262) {
            return super.method_25404(key, scanCode, modifiers);
         }

         int step = key != 266 && key != 263 ? 1 : -1;
         if (this.page + step >= 0 && this.page + step < this.pages) {
            this.turn(step);
         } else if (key == 263 || key == 262) {
            this.choose(Math.clamp(this.tab + step, 0, TABS.length - 1));
         }

         return true;
      } else {
         this.turn(key == 268 ? -this.pages : this.pages);
         return true;
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.pages > 1 && vertical != 0.0) {
         if (Math.signum(this.scrollCarry) != Math.signum(vertical)) {
            this.scrollCarry = 0.0;
         }

         this.scrollCarry += vertical;
         if (Math.abs(this.scrollCarry) >= 1.0) {
            this.turn(this.scrollCarry > 0.0 ? -1 : 1);
            this.scrollCarry %= 1.0;
         }

         return true;
      } else {
         return super.method_25401(mouseX, mouseY, horizontal, vertical);
      }
   }

   public void method_25394(class_332 g, int mx, int my, float delta) {
      this.hover = null;
      this.detail = null;
      if (BoryaDiaryClient.unlockedChapters != this.earned || BoryaDiaryClient.likedItems != this.liked || BoryaDiaryClient.dislikedItems != this.disliked) {
         this.refresh();
      }

      super.method_25394(g, mx, my, delta);
      if (this.hover != null) {
         g.method_51446(this.field_22793, this.hover, mx, my);
      } else if (this.detail != null) {
         g.method_51438(this.field_22793, class_2561.method_43470(this.detail), mx, my);
      }
   }

   public void method_25420(class_332 g, int mx, int my, float delta) {
      super.method_25420(g, mx, my, delta);
      int right = this.panelX + this.w;
      int bottom = this.panelY + this.h;
      g.method_25294(this.panelX + 2, this.panelY + 3, right + 2, bottom + 3, -1862270976);
      g.method_25294(this.panelX, this.panelY, right, bottom, -6061224);
      g.method_25294(this.panelX + 1, this.panelY + 1, right - 1, bottom - 1, -14607074);
      g.method_25294(this.panelX + 1, this.panelY + 1, this.panelX + 4, bottom - 1, -9088713);
      g.method_25294(this.x, this.panelY + 42, this.x + this.width, this.panelY + 43, -10926021);
      g.method_25294(this.x + (this.width + 3) * this.tab / 4, this.panelY + 41, this.x + (this.width + 3) * (this.tab + 1) / 4 - 3, this.panelY + 43, -12677);
      g.method_25294(this.x, bottom - 29, this.x + this.width, bottom - 28, -10926021);
      String header = this.stories.size() + "/" + BoryaDiaryData.CHAPTERS.size() + (this.pages > 1 ? "   Стр. " + (this.page + 1) + "/" + this.pages : "");
      this.titleLine(g, "Дневник Бори", header, this.x, this.panelY + 8, this.width, -12677, -2701648, mx, my);
      switch (this.tab) {
         case 0:
            this.overview(g, mx, my);
            break;
         case 1:
         case 2:
            this.cards(g, mx, my);
            break;
         case 3:
            this.collection(g, this.liked, "Любит", -6887987, this.y, mx, my);
            this.collection(g, this.disliked, "Не любит", -22884, this.y + this.height / 2, mx, my);
      }
   }

   private void overview(class_332 g, int mx, int my) {
      int base = this.stats.coreCount();
      String rank = this.stories.size() == BoryaDiaryData.CHAPTERS.size()
         ? "Все пути пройдены"
         : (
            base == 12
               ? "Легенды одного мира"
               : (base >= 9 ? "Неразлучные души" : (base >= 6 ? "Лучшие друзья" : (base >= 3 ? "Верные напарники" : "Знакомый котик")))
         );
      this.titleLine(g, rank, "Дней вместе: " + this.stats.days(), this.x, this.y + 1, this.width, -12677, -398636, mx, my);
      int half = (this.width - 6) / 2;
      bar(g, this.x, this.y + 15, half, base, 12, -12677);
      bar(g, this.x + half + 6, this.y + 15, half, this.stories.size() - base, BoryaDiaryData.CHAPTERS.size() - 12, -6887987);
      this.line(g, "Главы: " + base + "/12", this.x, this.y + 23, half, -12677, mx, my);
      this.line(
         g, "Путь: " + (this.stories.size() - base) + "/" + (BoryaDiaryData.CHAPTERS.size() - 12), this.x + half + 6, this.y + 23, half, -6887987, mx, my
      );
      int stride = Math.max(13, Math.min(18, (this.height - 104) / 3));
      int a = this.y + 38;
      this.line(g, "Подарки: " + this.stats.gifts(), this.x, a, half, -398636, mx, my);
      this.line(g, "Поглаживания: " + this.stats.pets(), this.x + half + 6, a, half, -398636, mx, my);
      this.line(g, "Победы: " + this.stats.victories(), this.x, a + stride, half, -398636, mx, my);
      this.line(g, "Алмазы: " + this.stats.diamonds(), this.x + half + 6, a + stride, half, -398636, mx, my);
      int middle = a + 2 * stride + 1;
      g.method_25294(this.x, middle, this.x + this.width, this.y + this.height, -13357781);
      g.method_25294(this.x, middle, this.x + 2, this.y + this.height, this.stories.isEmpty() ? -12677 : -6887987);
      if (this.stories.isEmpty()) {
         this.line(g, "Первая страница", this.x + 8, middle + 7, this.width - 16, -12677, mx, my);
         this.line(g, "Подойди к Боре и побудь с ним рядом.", this.x + 8, middle + 23, this.width - 16, -398636, mx, my);
      } else {
         BoryaDiaryData.ChapterDef c = this.stories.getFirst();
         g.method_51427(this.icon(c.iconItemId()), this.x + 7, middle + 6);
         this.titleLine(g, c.title(), "День " + this.earned.get(c.id()), this.x + 30, middle + 9, this.width - 37, -6887987, -2701648, mx, my);
         int ty = middle + 27;

         for (class_5481 row : this.field_22793.method_1728(class_2561.method_43470(c.story()), Math.max(12, this.width - 16))) {
            if (ty + 10 > this.y + this.height - 4) {
               break;
            }

            g.method_51430(this.field_22793, row, this.x + 8, ty, -398636, false);
            ty += 10;
         }
      }
   }

   private void cards(class_332 g, int mx, int my) {
      int top = this.y;
      if (this.sheets.isEmpty()) {
         this.line(g, this.tab == 1 ? "Все истории открыты!" : "В дневнике пока тихо.", this.x, top + 9, this.width, -12677, mx, my);
         this.line(
            g, this.tab == 1 ? "Загляни в «Истории» и вспомни ваш путь." : "В разделе «Цели» есть подсказки.", this.x, top + 25, this.width, -398636, mx, my
         );
      } else {
         if (this.tab == 1) {
            this.line(g, "Путь: побудь рядом с Борей вне боя до 5 с.", this.x, top + 1, this.width, -2701648, mx, my);
            top += 14;
         }

         for (BoryaDiaryScreen.Row row : this.sheets.get(this.page)) {
            BoryaDiaryData.ChapterDef c = row.chapter();
            int accent = DiaryJourney.isCore(c.id()) ? -12677 : -6887987;
            int low = top + row.height();
            g.method_25294(this.x, top, this.x + this.width, low, -13357781);
            g.method_25294(this.x, top, this.x + 2, low, accent);
            g.method_51427(this.icon(c.iconItemId()), this.x + 7, top + row.height() / 2 - 8);
            this.titleLine(g, c.title(), row.note(), this.x + 30, top + 5, this.width - 37, accent, -2701648, mx, my);
            int yy = top + 16;

            for (class_5481 r : row.lines()) {
               g.method_51430(this.field_22793, r, this.x + 30, yy, -398636, false);
               yy += 10;
            }

            top = low + 4;
         }
      }
   }

   private void collection(class_332 g, List<String> items, String label, int color, int top, int mx, int my) {
      int stride = this.columns * this.rows;
      int start = this.page * stride;
      int end = Math.min(items.size(), start + stride);
      g.method_25294(this.x, top, this.x + this.width, top + this.height / 2 - 2, -13357781);
      g.method_25294(this.x, top, this.x + 2, top + this.height / 2 - 2, color);
      String note = items.isEmpty() ? "Пока нет записей" : (start >= end ? "На прошлой странице" : (items.size() <= stride ? "" : start + 1 + "–" + end));
      this.titleLine(g, label + ": " + items.size(), note, this.x + 7, top + 5, this.width - 14, color, -2701648, mx, my);
      if (items.isEmpty()) {
         this.line(g, "Подари предмет и посмотри на реакцию.", this.x + 7, top + 24, this.width - 14, -2701648, mx, my);
      } else {
         for (int i = start; i < end; i++) {
            int left = this.x + 6 + (i - start) % this.columns * 20;
            int row = top + 18 + (i - start) / this.columns * 20;
            boolean hot = mx >= left - 1 && mx < left + 17 && my >= row - 1 && my < row + 17;
            g.method_25294(left - 1, row - 1, left + 17, row + 17, hot ? color : -11911626);
            class_1799 stack = this.icon(items.get(i));
            g.method_51427(stack, left, row);
            if (hot) {
               this.hover = stack;
            }
         }
      }
   }

   private void titleLine(class_332 g, String left, String right, int at, int top, int room, int accent, int secondary, int mx, int my) {
      int tail = Math.min(room / 2, this.field_22793.method_1727(right));
      this.line(g, left, at, top, room - tail - 6, accent, mx, my);
      this.line(g, right, at + room - tail, top, tail, secondary, mx, my);
   }

   private void line(class_332 g, String content, int left, int top, int room, int color, int mx, int my) {
      if (room >= 1 && !content.isEmpty()) {
         String display = content;
         if (this.field_22793.method_1727(content) > room) {
            display = this.field_22793.method_27523(content, Math.max(0, room - this.field_22793.method_1727("…"))) + "…";
            if (mx >= left && mx < left + room && my >= top && my < top + 10) {
               this.detail = content;
            }
         }

         g.method_51433(this.field_22793, display, left, top, color, false);
      }
   }

   private static void bar(class_332 g, int left, int top, int size, int value, int max, int tint) {
      g.method_25294(left, top, left + size, top + 4, -10926021);
      int filled = max < 1 ? 0 : (int)((long)size * Math.clamp(value, 0, max) / max);
      if (filled > 0) {
         g.method_25294(left, top, left + filled, top + 4, tint);
      }
   }

   private class_1799 icon(String raw) {
      return this.icons.computeIfAbsent(raw == null ? "" : raw, key -> {
         class_2960 id = class_2960.method_12829(key);
         class_1792 item = id == null ? null : (class_1792)class_7923.field_41178.method_10223(id);
         if (item == null || item == class_1802.field_8162) {
            item = class_1802.field_8529;
         }

         return new class_1799(item);
      });
   }

   private record Row(BoryaDiaryData.ChapterDef chapter, List<class_5481> lines, int height, String note) {
   }
}
