package com.boryaaddon.client;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public final class SettingsHub extends JournalPage {
   public SettingsHub(Screen var1) {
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
   protected void init() {
      super.init();
      int var1 = this.w - 114;
      this.button(
         BoryaUiThemeConfig.getTheme().ruName, var1, 62, 92, var0 -> var0.setMessage(Component.literal(BoryaUiThemeConfig.cycleTheme().ruName))
      );
      this.button(
         this.garlandText(), var1, 100, 92, var1x -> var1x.setMessage(Component.literal(MenuDecor.cycleMode() ? this.garlandText() : "Ошибка записи"))
      );
      int var2 = this.w - 28;
      byte var3 = 8;
      int var4 = (var2 - var3) / 2;
      int var5 = this.h - 32;
      this.button("Моды и 4-я стена", 14, var5, var4, var1x -> this.go(new BoryaSettingsScreen(this)));
      this.button("Готово", 14 + var4 + var3, var5, var2 - var4 - var3, var1x -> this.onClose());
   }

   @Override
   void rows(GuiGraphics var1) {
      boolean var2 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      this.rowItem(
         var1, this.y + 53, new ItemStack(var2 ? Items.SNOWBALL : Items.SUNFLOWER), "Тема меню", "Классика или новогодний стиль", false, 0
      );
      this.rowItem(var1, this.y + 91, new ItemStack(var2 ? Items.SOUL_LANTERN : Items.LANTERN), "Гирлянда", "Цвет, золото, лёд или выкл", true, 0);
   }
}
