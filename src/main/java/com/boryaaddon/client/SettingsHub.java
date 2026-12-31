package com.boryaaddon.client;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

public final class SettingsHub extends JournalPage {
   public SettingsHub(class_437 var1) {
      super(var1, "Настройки Бори", "Кастомизация меню и гирлянды");
   }

   @Override
   int prefWidth() {
      return 356;
   }

   @Override
   int prefHeight() {
      return 178;
   }

   private String garlandText() {
      return MenuDecor.modeLabel();
   }

   @Override
   protected void method_25426() {
      super.method_25426();
      int var1 = this.w - 114;
      this.button(
         BoryaUiThemeConfig.getTheme().ruName, var1, 62, 92, var0 -> var0.method_25355(class_2561.method_43470(BoryaUiThemeConfig.cycleTheme().ruName))
      );
      this.button(
         this.garlandText(), var1, 100, 92, var1x -> var1x.method_25355(class_2561.method_43470(MenuDecor.cycleMode() ? this.garlandText() : "Ошибка записи"))
      );
      int var2 = this.w - 28;
      byte var3 = 8;
      int var4 = (var2 - var3) / 2;
      int var5 = this.h - 32;
      this.button("Моды и 4-я стена", 14, var5, var4, var1x -> this.go(new BoryaSettingsScreen(this)));
      this.button("Готово", 14 + var4 + var3, var5, var2 - var4 - var3, var1x -> this.method_25419());
   }

   @Override
   void rows(class_332 var1) {
      boolean var2 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      this.rowItem(
         var1, this.y + 53, new class_1799(var2 ? class_1802.field_8543 : class_1802.field_17525), "Тема меню", "Классика или новогодний стиль", false, 0
      );
      this.rowItem(var1, this.y + 91, new class_1799(var2 ? class_1802.field_22016 : class_1802.field_16539), "Гирлянда", "Цвет, золото, лёд или выкл", true, 0);
   }
}
