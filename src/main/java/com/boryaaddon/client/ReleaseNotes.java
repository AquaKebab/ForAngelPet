package com.boryaaddon.client;

import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class ReleaseNotes extends JournalPage {
   private static final ReleaseNotes.Row[] TIMELINE = new ReleaseNotes.Row[]{
      ReleaseNotes.Row.header("v2.9.6", "Сервера, Энд, лестницы и быстрая добыча", true),
      ReleaseNotes.Row.item(class_1802.field_8281, "Прокачка всех веток на серверах", "Вкладки «Боря», «Шахта» и «Бой» качаются и синкаются у всех игроков"),
      ReleaseNotes.Row.item(class_1802.field_8449, "Портал в Энд и мгновенный переход", "Боря больше не отказывается от Энда и заходит за игроком без провалов"),
      ReleaseNotes.Row.item(
         class_1802.field_8874, "Лестницы без зацикливания и полные жилы", "Чистый шаг на верхний уступ, копает крупные жилы без пауз по 10 сек"
      ),
      ReleaseNotes.Row.item(class_1802.field_16539, "Чистые реплики и меню навыков", "Убран нолик на замке «Боя», обрывки пауз и ложные фразы про огонь"),
      ReleaseNotes.Row.header("v2.9.5", "Светящиеся глаза, выбор языка и фиксы", false),
      ReleaseNotes.Row.item(class_1802.field_8643, "Новый экран выбора языка", "Удобный поиск, быстрые пресеты и чистый интерфейс языков"),
      ReleaseNotes.Row.item(class_1802.field_8833, "Светящиеся кошачьи глаза в темноте", "Ночью и в пещерах у Бори мягко светятся глаза"),
      ReleaseNotes.Row.item(
         class_1802.field_8836, "Элитры, кристаллы, Ад и без дублей в чат", "Фикс полёта в коробке, кристаллов, спавна в Аду и «встань сюда»"
      ),
      ReleaseNotes.Row.header("v2.9.4", "Зима, голос, лестницы и исправления", false),
      ReleaseNotes.Row.item(class_1802.field_16539, "Новогоднее меню и гирлянда", "Гирлянда во всю ширину, выбор цвета, снег и Боря в шапке"),
      ReleaseNotes.Row.item(class_1802.field_8874, "Загоны, коврики и лестницы", "Выход из загонов без калитки, коврики и плавный подъём"),
      ReleaseNotes.Row.item(class_1802.field_8281, "Проводник к порталу и команды добычи", "Реально ведёт к порталу и понимает «добудь/наруби/покопай»"),
      ReleaseNotes.Row.item(class_1802.field_8643, "Голосовой чат и перебинд ГС", "Перебинд на любую клавишу/мышь и прокси без сбоев"),
      ReleaseNotes.Row.item(class_1802.field_8810, "Летучие мыши и умная шахта", "Мыши не обычные звери; не зовёт в шахту, когда вы уже там"),
      ReleaseNotes.Row.header("v2.9.0", "Бесконечная прокачка, 3D-редактор и фиксы", false),
      ReleaseNotes.Row.item(class_1802.field_8137, "Бесконечная прокачка уровней", "Снят потолок уровней во всех ветках — прокачка выше 15+"),
      ReleaseNotes.Row.item(class_1802.field_8058, "3D-редактор аксессуаров в Примерочной", "Сдвиг X/Y/Z, масштаб и повороты каждого аксессуара"),
      ReleaseNotes.Row.item(class_1802.field_8301, "Фиксы боя, дракона, Ада и лавы", "Сбивает кристаллы, убегает от криперов, честный урон лавы"),
      ReleaseNotes.Row.item(class_1802.field_8725, "Оптимизация TPS/FPS и 4-я стена", "Ускорение тиков и опциональная 4-я стена с окном согласия"),
      ReleaseNotes.Row.header("v2.8.8", "Защита дома, ремонт и мультиплеер", false),
      ReleaseNotes.Row.item(class_1802.field_8403, "Защита дома и ремонт после крипера", "Не копает ямы возле дома, чинит воронки и видит сундуки"),
      ReleaseNotes.Row.item(class_1802.field_8251, "Личные Бори в мультиплеере", "Изоляция владельцев, перенос команд и слышимость 56 блоков"),
      ReleaseNotes.Row.header("v2.8.0", "3D-гардероб и совместимость с модами", false),
      ReleaseNotes.Row.item(class_1802.field_8687, "3D-примерочная с палитрами и слотами", "18 3D-аксессуаров, 16 палитр, 6 образов и 3 слота сохранения"),
      ReleaseNotes.Row.item(class_1802.field_8857, "Совместимость с популярными модами", "TaCZ, Farmer's Delight, Create, Carry On, Jade, ModMenu, VR"),
      ReleaseNotes.Row.header("v2.7.0", "6 веток дополнения и Дневник", false),
      ReleaseNotes.Row.item(class_1802.field_8674, "6 веток навыков и Дневник приключений", "Ад, Энд, Рыбалка, Садовничество, Животноводство и Дружба"),
      ReleaseNotes.Row.item(class_1802.field_8378, "24+ навыка, медали I–V и колесо R", "Живая эволюция медалей в меню K и новые приказы в R"),
      ReleaseNotes.Row.header("v2.6.0", "ИИ-чат и голосовое общение", false),
      ReleaseNotes.Row.item(class_1802.field_8802, "Живой ИИ-чат и голос (borya-ai-chat)", "Свободный чат текстом и голосом, память и реакции на мир")
   };
   private static final int HEADER_H = 24;
   private static final int ITEM_H = 38;
   private double scrollY = 0.0;

   public ReleaseNotes(class_437 var1) {
      super(var1, "История обновлений", "Все релизы Бори · v2.6.0 — v2.9.6");
      BoryaUiThemeConfig.markChangelogRead();
   }

   @Override
   int prefWidth() {
      return 428;
   }

   @Override
   int prefHeight() {
      return 254;
   }

   @Override
   int boxBottomPad() {
      return 42;
   }

   private int viewHeight() {
      return this.h - this.boxBottomPad() - this.boxTop() - 2;
   }

   private int contentHeight() {
      byte var1 = 4;

      for (ReleaseNotes.Row var5 : TIMELINE) {
         var1 += var5.header ? 24 : 38;
      }

      return var1 + 4;
   }

   private int maxScroll() {
      return Math.max(0, this.contentHeight() - this.viewHeight());
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      short var1 = 152;
      this.button("Готово", (this.w - var1) / 2, this.h - 31, var1, var1x -> this.method_25419());
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      int var9 = this.maxScroll();
      if (var9 > 0) {
         this.scrollY = Math.max(0.0, Math.min(var9, this.scrollY - var7 * 28.0));
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   private void drawVersionHeader(class_332 var1, int var2, ReleaseNotes.Row var3, boolean var4, int var5) {
      int var6 = this.x + 22;
      int var7 = this.x + this.w - 22 - var5;
      int var8 = var3.latest ? (var4 ? -6363905 : -997787) : -6378816;
      int var9 = var3.latest ? (var4 ? 782165247 : 787531365) : 587202559;
      int var10 = this.field_22793.method_1727(var3.version) + 10;
      int var11 = var2 + 6;
      var1.method_25294(var6, var11, var6 + var10, var11 + 13, var9);
      var1.method_25294(var6, var11, var6 + var10, var11 + 1, var8 & 16777215 | 1711276032);
      var1.method_51433(this.field_22793, var3.version, var6 + 5, var11 + 3, var8, true);
      int var12 = var6 + var10 + 8;
      var1.method_51433(this.field_22793, var3.title, var12, var11 + 3, var3.latest ? -1709326 : -6708302, false);
      int var13 = var12 + this.field_22793.method_1727(var3.title) + 8;
      if (var13 < var7 - 4) {
         var1.method_25294(var13, var11 + 6, var7, var11 + 7, 553648127);
      }
   }

   @Override
   void rows(class_332 var1) {
      int var2 = this.y + this.boxTop() + 1;
      int var3 = this.y + this.h - this.boxBottomPad() - 1;
      int var4 = this.maxScroll();
      if (this.scrollY > var4) {
         this.scrollY = var4;
      }

      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      if (var4 > 0) {
         String var6 = this.scrollY < var4 - 2 ? "Листай колёсиком ↓" : "Самое начало ↑";
         int var7 = this.field_22793.method_1727(var6);
         var1.method_51433(this.field_22793, var6, this.x + this.w - var7 - 16, this.y + 29, -8550506, false);
      }

      var1.method_44379(this.x + 15, var2, this.x + this.w - 15, var3);
      int var16 = var2 + 3 - (int)Math.round(this.scrollY);
      boolean var17 = false;
      int var8 = var4 > 0 ? 8 : 0;

      for (int var9 = 0; var9 < TIMELINE.length; var9++) {
         ReleaseNotes.Row var10 = TIMELINE[var9];
         int var11 = var10.header ? 24 : 38;
         if (var16 + var11 >= var2 && var16 <= var3) {
            if (var10.header) {
               this.drawVersionHeader(var1, var16, var10, var5, var8);
            } else {
               class_1792 var12 = var9 == 1 && var5 ? class_1802.field_22016 : var10.item;
               this.rowItem(var1, var16, new class_1799(var12), var10.title, var10.desc, var17, var8);
            }
         }

         var17 = !var10.header;
         var16 += var11;
      }

      var1.method_44380();
      if (var4 > 0) {
         int var18 = this.x + this.w - 20;
         int var19 = var2 + 4;
         int var20 = var3 - 4;
         int var21 = Math.max(12, var20 - var19);
         var1.method_25294(var18, var19, var18 + 2, var20, 587202559);
         int var13 = Math.max(18, (int)Math.round(var21 * ((double)this.viewHeight() / this.contentHeight())));
         int var14 = var19 + (int)Math.round((var21 - var13) * (this.scrollY / var4));
         int var15 = var5 ? -1147214593 : -1141848475;
         var1.method_25294(var18, var14, var18 + 2, var14 + var13, var15);
      }
   }

   private static final class Row {
      final boolean header;
      final boolean latest;
      final String version;
      final class_1792 item;
      final String title;
      final String desc;

      static ReleaseNotes.Row header(String var0, String var1, boolean var2) {
         return new ReleaseNotes.Row(true, var2, var0, null, var1, "");
      }

      static ReleaseNotes.Row item(class_1792 var0, String var1, String var2) {
         return new ReleaseNotes.Row(false, false, "", var0, var1, var2);
      }

      private Row(boolean var1, boolean var2, String var3, class_1792 var4, String var5, String var6) {
         this.header = var1;
         this.latest = var2;
         this.version = var3;
         this.item = var4;
         this.title = var5;
         this.desc = var6;
      }
   }
}
