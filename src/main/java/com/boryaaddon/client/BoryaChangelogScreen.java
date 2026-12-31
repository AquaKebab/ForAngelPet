package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1109;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;

public final class BoryaChangelogScreen extends class_437 {
   private static final int TAB_NEW = 0;
   private static final int TAB_FIXES = 1;
   private static final int TAB_ARCHIVE = 2;
   private static final String[] TAB_NAMES = new String[]{"✦ Новое 2.9.0", "⚒ Фиксы 2.9.0", "★ Архив 2.8.x"};
   private static final List<BoryaChangelogScreen.Entry> NEW_ENTRIES = List.of(
      new BoryaChangelogScreen.Entry(
         "НОВИНКА", 6088447, "Окно обновлений в главном меню", "Теперь все изменения и новые фичи можно посмотреть прямо на главном экране игры в один клик."
      ),
      new BoryaChangelogScreen.Entry(
         "ДЕКОР",
         10217727,
         "Кастомизация иконок и тем (Новогодняя и др.)",
         "В настройках (и по ПКМ на кнопку темы в меню) можно выбрать Снежную Новогоднюю тему со снежками на кнопках, гирляндой и шапочкой Санты на Боре, а также Сакуру, Адское пламя и Космос."
      ),
      new BoryaChangelogScreen.Entry(
         "ПРОКАЧКА",
         16767050,
         "Бесконечная прокачка уровней",
         "Снят потолок уровней во всех ветках («Бой», «Шахта» и 6 веток дополнения) — уровни растут выше 11 и 15 до 50, 100 и дальше."
      ),
      new BoryaChangelogScreen.Entry(
         "3D-РЕДАКТОР",
         16741560,
         "Редактор положения аксессуаров в Примерочной",
         "В 3D-примерочной появилась вкладка «Редактор»: можно точно двигать X/Y/Z, менять размер и повороты каждого аксессуара с сохранением."
      ),
      new BoryaChangelogScreen.Entry(
         "4-Я СТЕНА",
         12090623,
         "Четвёртая стена с окном согласия",
         "Боря аккуратно спрашивает разрешение и по желанию реагирует на OBS, Discord, Telegram, музыку, ночное время и сворачивание игры."
      ),
      new BoryaChangelogScreen.Entry(
         "ОПТИМИЗАЦИЯ",
         5436061,
         "Ускорение TPS и FPS",
         "Добавлен быстрый реестр живых Борь, троттлинг тяжёлых сканов и кэширование — игра идёт ощутимо плавнее."
      )
   );
   private static final List<BoryaChangelogScreen.Entry> FIX_ENTRIES = List.of(
      new BoryaChangelogScreen.Entry(
         "БОЙ",
         16739179,
         "Криперы, лук и мобы",
         "Боря больше не замирает со щитом перед крипером (убегает спринтом, сбрасывая фитиль), сам меняет меч на лук против стрелков, получает урон от магмакубов, а брутальные пиглины его атакуют."
      ),
      new BoryaChangelogScreen.Entry(
         "АД",
         16750159,
         "Лава, костры и застревания в блоках",
         "Возвращён реальный урон от лавы и костров, убран баг с полётом и телепортом из лавы на сушу (честно плывёт к берегу), добавлен автоматический выход из застреваний в блоках Ада."
      ),
      new BoryaChangelogScreen.Entry(
         "ПОРТАЛЫ",
         13007103,
         "Порталы в Ад и запрет копать обсидиан",
         "Боря больше не пытается прокопать обсидиановую рамку портала вниз, заходит в фиолетовый портал когда стоит в нём, а команда «иди за мной» больше не уводит его обратно."
      ),
      new BoryaChangelogScreen.Entry(
         "ЭНД",
         6088447,
         "Дракон и кристаллы на башнях",
         "Исправлена стрельба по открытым кристаллам с земли, достройка столба до самой крыши без падения с 1x1 столба и безопасный спуск с башни после клетки вместо ступора."
      ),
      new BoryaChangelogScreen.Entry(
         "ДВИЖЕНИЕ",
         5436061,
         "Горы, строительные леса и костры",
         "Боря сам выбирает кратчайший путь вверх по горам (ставит блок или прорубает ступеньку), поднимается по строительным лесам и перепрыгивает костры."
      ),
      new BoryaChangelogScreen.Entry(
         "КОМАНДЫ",
         16767050,
         "Отклик приказов, шахта, сон и еда",
         "Мгновенный отклик на команды, слышимость чата до 56 блоков, стабильный поход в шахту, сон с сумерек, /борядоп unlockall открывает факел, золотые яблоки не тратятся на сытый желудок."
      )
   );
   private static final List<BoryaChangelogScreen.Entry> ARCHIVE_ENTRIES = List.of(
      new BoryaChangelogScreen.Entry(
         "2.8.x",
         16767050,
         "3D-примерочная с палитрами и слотами",
         "18 3D-аксессуаров (без крыльев), 16 двухцветных палитр, 6 готовых образов, 3 слота сохранения с очисткой и синхронная прорисовка одежды до 80 блоков."
      ),
      new BoryaChangelogScreen.Entry(
         "2.8.x",
         5436061,
         "6 веток дополнения и Дневник приключений",
         "Ветки Ад, Энд, Рыбалка, Садовничество, Животноводство и Дружба, памятные главы Дневника и честная прогрессия."
      ),
      new BoryaChangelogScreen.Entry(
         "2.8.x",
         6088447,
         "Умная шахта, ремонт после крипера и мультиплеер",
         "Изоляция личных Борь по владельцам в мультиплеере, ремонт разрушенного крипером дома, безопасные сундуки-ловушки и защита дома от раскопок."
      )
   );
   private final class_437 parent;
   private int activeTab = 0;
   private double scrollOffset = 0.0;
   private double maxScroll = 0.0;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private final int[][] tabBounds = new int[3][4];
   private int[] closeBtn;
   private int[] themeBtn;
   private int[] settingsBtn;
   private int[] doneBtn;

   public BoryaChangelogScreen(class_437 var1) {
      super(class_2561.method_43470("Обновление Бори 2.9.0"));
      this.parent = var1;
      BoryaUiThemeConfig.markChangelogRead();
   }

   public void method_25419() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   private void recomputeLayout() {
      this.panelW = class_3532.method_15340(this.field_22789 - 36, 300, 460);
      this.panelH = class_3532.method_15340(this.field_22790 - 28, 210, 310);
      this.panelX = (this.field_22789 - this.panelW) / 2;
      this.panelY = (this.field_22790 - this.panelH) / 2;
      this.closeBtn = new int[]{this.panelX + this.panelW - 22, this.panelY + 6, 16, 15};
      byte var1 = 6;
      int var2 = this.panelY + 29;
      byte var3 = 18;
      int var4 = this.panelW - 24;
      int var5 = (var4 - var1 * 2) / 3;

      for (int var6 = 0; var6 < 3; var6++) {
         this.tabBounds[var6][0] = this.panelX + 12 + var6 * (var5 + var1);
         this.tabBounds[var6][1] = var2;
         this.tabBounds[var6][2] = var5;
         this.tabBounds[var6][3] = var3;
      }

      this.listX = this.panelX + 12;
      this.listY = var2 + var3 + 8;
      this.listW = this.panelW - 24;
      this.listH = this.panelH - (this.listY - this.panelY) - 34;
      int var7 = this.panelY + this.panelH - 26;
      this.themeBtn = new int[]{this.panelX + 12, var7, 128, 18};
      this.settingsBtn = new int[]{this.panelX + 146, var7, 96, 18};
      this.doneBtn = new int[]{this.panelX + this.panelW - 94, var7, 82, 18};
   }

   private List<BoryaChangelogScreen.Entry> currentEntries() {
      return switch (this.activeTab) {
         case 1 -> FIX_ENTRIES;
         case 2 -> ARCHIVE_ENTRIES;
         default -> NEW_ENTRIES;
      };
   }

   private static boolean hit(int[] var0, double var1, double var3) {
      return var0 != null && var1 >= var0[0] && var1 < var0[0] + var0[2] && var3 >= var0[1] && var3 < var0[1] + var0[3];
   }

   private void playClick(float var1) {
      if (this.field_22787 != null && this.field_22787.method_1483() != null) {
         this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, var1));
      }
   }

   public boolean method_25402(double var1, double var3, int var5) {
      if (var5 != 0) {
         return super.method_25402(var1, var3, var5);
      }

      this.recomputeLayout();
      if (!hit(this.closeBtn, var1, var3) && !hit(this.doneBtn, var1, var3)) {
         for (int var6 = 0; var6 < 3; var6++) {
            if (hit(this.tabBounds[var6], var1, var3)) {
               if (this.activeTab != var6) {
                  this.activeTab = var6;
                  this.scrollOffset = 0.0;
                  this.playClick(1.18F);
               }

               return true;
            }
         }

         if (hit(this.themeBtn, var1, var3)) {
            BoryaUiThemeConfig.cycleTheme();
            this.playClick(1.28F);
            return true;
         }

         if (hit(this.settingsBtn, var1, var3)) {
            this.playClick(1.12F);
            if (this.field_22787 != null) {
               this.field_22787.method_1507(new BoryaSettingsScreen(this));
            }

            return true;
         } else {
            return super.method_25402(var1, var3, var5);
         }
      } else {
         this.playClick(1.05F);
         this.method_25419();
         return true;
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.maxScroll > 0.0) {
         this.scrollOffset = class_3532.method_15350(this.scrollOffset - var7 * 22.0, 0.0, this.maxScroll);
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      this.recomputeLayout();
      BoryaUiThemeConfig.UiTheme var5 = BoryaUiThemeConfig.getTheme();
      long var6 = class_156.method_658();
      var1.method_25294(0, 0, this.field_22789, this.field_22790, -1543043568);
      int var8 = this.panelX;
      int var9 = this.panelY;
      int var10 = var8 + this.panelW;
      int var11 = var9 + this.panelH;
      var1.method_25294(var8 + 4, var9 + 5, var10 + 4, var11 + 5, Integer.MIN_VALUE);
      var1.method_25294(var8, var9, var10, var11, -200142821);
      var1.method_25296(var8, var9, var10, var9 + 26, 905969664 | var5.accentA, 100663296 | var5.accentB);
      var1.method_25294(var8, var9, var10, var9 + 2, 0xFF000000 | var5.accentA);
      var1.method_25294(var8, var9 + 2, var8 + 1, var11, -12962993);
      var1.method_25294(var10 - 1, var9 + 2, var10, var11, -12962993);
      var1.method_25294(var8, var11 - 1, var10, var11, -12962993);
      var1.method_25294(var8 + 10, var9 + 25, var10 - 10, var9 + 26, 872415231);
      if (var5 == BoryaUiThemeConfig.UiTheme.WINTER) {
         BoryaButtonHoverClient.drawSnowCapStrip(var1, var8 + 2, var9 - 1, this.panelW - 4, 1.0F);
         drawMiniGarland(var1, var8 + 12, var9 + 2, var10 - 30, var6);
      }

      String var12 = var5.symbol + " Боря 2.9.0 — Что нового";
      var1.method_51433(this.field_22793, var12, var8 + 12, var9 + 9, 0xFF000000 | var5.highlight, true);
      this.drawPill(var1, this.closeBtn, "✕", 10372182, 16761548, hit(this.closeBtn, var2, var3));

      for (int var13 = 0; var13 < 3; var13++) {
         int[] var14 = this.tabBounds[var13];
         boolean var15 = var13 == this.activeTab;
         boolean var16 = hit(var14, var2, var3);
         int var17 = var15 ? -300017106 | (var5.accentA & 16711422) >> 3 & 2039583 : (var16 ? -584638152 : -870902750);
         int var18 = var15 ? 0xFF000000 | var5.accentA : (var16 ? -8687458 : -13423291);
         drawBox(var1, var14[0], var14[1], var14[2], var14[3], var17, var18);
         if (var15) {
            var1.method_25294(var14[0] + 2, var14[1] + var14[3] - 2, var14[0] + var14[2] - 2, var14[1] + var14[3], 0xFF000000 | var5.accentB);
         }

         var1.method_25300(this.field_22793, TAB_NAMES[var13], var14[0] + var14[2] / 2, var14[1] + 5, var15 ? -2602 : (var16 ? -1383429 : -5199674));
      }

      drawBox(var1, this.listX, this.listY, this.listW, this.listH, -1442051564, -13949637);
      List var27 = this.currentEntries();
      int var28 = this.listW - 14;
      ArrayList var29 = new ArrayList(var27.size());
      int var30 = 6;

      for (BoryaChangelogScreen.Entry var33 : var27) {
         List var19 = this.wrapText(var33.desc, var28 - 16);
         var29.add(var19);
         var30 += 22 + var19.size() * 10 + 6;
      }

      this.maxScroll = Math.max(0.0, var30 - this.listH);
      this.scrollOffset = class_3532.method_15350(this.scrollOffset, 0.0, this.maxScroll);
      var1.method_44379(this.listX + 1, this.listY + 1, this.listX + this.listW - 1, this.listY + this.listH - 1);
      int var32 = this.listY + 6 - (int)Math.round(this.scrollOffset);

      for (int var34 = 0; var34 < var27.size(); var34++) {
         BoryaChangelogScreen.Entry var37 = (BoryaChangelogScreen.Entry)var27.get(var34);
         List var20 = (List)var29.get(var34);
         int var21 = 20 + var20.size() * 10;
         if (var32 + var21 >= this.listY && var32 <= this.listY + this.listH) {
            int var22 = this.listX + 6;
            drawBox(var1, var22, var32, var28, var21, -585690332, 1426063360 | var37.tagRgb);
            var1.method_25294(var22, var32 + 1, var22 + 3, var32 + var21 - 1, 0xFF000000 | var37.tagRgb);
            int var23 = this.field_22793.method_1727(var37.tag) + 8;
            var1.method_25294(var22 + 7, var32 + 4, var22 + 7 + var23, var32 + 14, 855638016 | var37.tagRgb);
            var1.method_51433(this.field_22793, var37.tag, var22 + 11, var32 + 5, 0xFF000000 | var37.tagRgb, false);
            var1.method_51433(this.field_22793, var37.title, var22 + 12 + var23, var32 + 5, -527617, true);
            int var24 = var32 + 17;

            for (String var26 : var20) {
               var1.method_51433(this.field_22793, var26, var22 + 8, var24, -4673332, false);
               var24 += 10;
            }
         }

         var32 += var21 + 6;
      }

      var1.method_44380();
      if (this.maxScroll > 0.0) {
         int var35 = this.listX + this.listW - 5;
         int var38 = this.listY + 4;
         int var39 = this.listH - 8;
         var1.method_25294(var35, var38, var35 + 3, var38 + var39, 1157627903);
         int var40 = Math.max(18, Math.round(var39 * ((float)this.listH / var30)));
         int var41 = var38 + (int)Math.round((var39 - var40) * (this.scrollOffset / this.maxScroll));
         var1.method_25294(var35, var41, var35 + 3, var41 + var40, -872415232 | var5.accentA);
      }

      String var36 = var5.symbol + " Тема: " + var5.ruName;
      this.drawPill(var1, this.themeBtn, var36, var5.accentA, var5.highlight, hit(this.themeBtn, var2, var3));
      this.drawPill(var1, this.settingsBtn, "⚙ Настройки", 8089760, 15130623, hit(this.settingsBtn, var2, var3));
      this.drawPill(var1, this.doneBtn, "✔ Готово", var5.accentA, var5.accentB, hit(this.doneBtn, var2, var3));
   }

   private List<String> wrapText(String var1, int var2) {
      ArrayList var3 = new ArrayList();
      if (var1 != null && !var1.isEmpty()) {
         String[] var4 = var1.split(" ");
         StringBuilder var5 = new StringBuilder();

         for (String var9 : var4) {
            String var10 = var5.isEmpty() ? var9 : var5 + " " + var9;
            if (this.field_22793.method_1727(var10) <= var2) {
               var5.setLength(0);
               var5.append(var10);
            } else {
               if (!var5.isEmpty()) {
                  var3.add(var5.toString());
               }

               var5.setLength(0);
               var5.append(var9);
            }
         }

         if (!var5.isEmpty()) {
            var3.add(var5.toString());
         }

         return var3;
      } else {
         return var3;
      }
   }

   private static void drawBox(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.method_25294(var1, var2, var1 + var3, var2 + var4, var5);
      var0.method_25294(var1, var2, var1 + var3, var2 + 1, var6);
      var0.method_25294(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var6);
      var0.method_25294(var1, var2, var1 + 1, var2 + var4, var6);
      var0.method_25294(var1 + var3 - 1, var2, var1 + var3, var2 + var4, var6);
   }

   private void drawPill(class_332 var1, int[] var2, String var3, int var4, int var5, boolean var6) {
      int var7 = var6 ? -584703688 : -870837212;
      int var8 = var6 ? 0xFF000000 | var4 : -2013265920 | var4;
      drawBox(var1, var2[0], var2[1], var2[2], var2[3], var7, var8);
      var1.method_25300(this.field_22793, var3, var2[0] + var2[2] / 2, var2[1] + (var2[3] - 8) / 2, var6 ? -1 : 0xFF000000 | var5);
   }

   private static void drawMiniGarland(class_332 var0, int var1, int var2, int var3, long var4) {
      int[] var6 = new int[]{-43674, -10166, -11341155, -10036993};
      byte var7 = 22;
      int var8 = 0;

      for (int var9 = var1; var9 < var3; var8++) {
         float var10 = 0.55F + 0.45F * (float)Math.sin(var4 * 0.0045 + var8 * 1.15);
         int var11 = var6[var8 % var6.length] & 16777215;
         int var12 = Math.round(90.0F * var10) << 24;
         int var13 = Math.round(235.0F * var10) << 24;
         var0.method_25294(var9 - 1, var2 + 1, var9 + 3, var2 + 4, var12 | var11);
         var0.method_25294(var9, var2 + 1, var9 + 2, var2 + 3, var13 | var11);
         var9 += var7;
      }
   }

   private record Entry(String tag, int tagRgb, String title, String desc) {
   }
}
