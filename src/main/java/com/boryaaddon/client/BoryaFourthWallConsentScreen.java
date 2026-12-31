package com.boryaaddon.client;

import net.minecraft.class_1109;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;

public final class BoryaFourthWallConsentScreen extends class_437 {
   private static final int PANEL_W = 328;
   private static final int PANEL_H = 196;
   private final class_437 parent;
   private boolean decided = false;

   public BoryaFourthWallConsentScreen() {
      this(null);
   }

   public BoryaFourthWallConsentScreen(class_437 var1) {
      super(class_2561.method_43470("4-я стена Бори — согласие"));
      this.parent = var1;
   }

   protected void method_25426() {
      super.method_25426();
      int var1 = (this.field_22789 - 328) / 2;
      int var2 = (this.field_22790 - 196) / 2;
      short var3 = 144;
      byte var4 = 22;
      int var5 = var2 + 196 - 36;
      this.method_37063(
         class_4185.method_46430(class_2561.method_43470("§a✔ Разрешить 4-ю стену"), var1x -> this.applyChoice(true))
            .method_46434(var1 + 14, var5, var3, var4)
            .method_46431()
      );
      this.method_37063(
         class_4185.method_46430(class_2561.method_43470("§7✖ Не включать"), var1x -> this.applyChoice(false))
            .method_46434(var1 + 328 - 14 - var3, var5, var3, var4)
            .method_46431()
      );
   }

   private void applyChoice(boolean var1) {
      if (!this.decided) {
         this.decided = true;
         BoryaFourthWallConfig.setChoice(var1);
         if (this.field_22787 != null && this.field_22787.method_1483() != null) {
            this.field_22787
               .method_1483()
               .method_4873(class_1109.method_4758(var1 ? class_3417.field_14627 : (class_3414)class_3417.field_15015.comp_349(), 1.0F));
         }

         if (this.field_22787 != null && this.field_22787.field_1724 != null) {
            this.field_22787
               .field_1724
               .method_7353(
                  class_2561.method_43470(
                     var1
                        ? "§e[Боря]§r 4-я стена §aвключена§r! Выключить можно в любой момент командой /borya4thwall off или через ModMenu."
                        : "§e[Боря]§r Хорошо, 4-я стена §7выключена§r. Я смотрю только на мир игры."
                  ),
                  false
               );
         }
      }

      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   public void method_25419() {
      this.applyChoice(false);
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      var1.method_25294(0, 0, this.field_22789, this.field_22790, -1677195762);
      int var5 = (this.field_22789 - 328) / 2;
      int var6 = (this.field_22790 - 196) / 2;
      var1.method_25294(var5 - 2, var6 - 2, var5 + 328 + 2, var6 + 196 + 2, -16777216);
      var1.method_25294(var5, var6, var5 + 328, var6 + 196, -233565925);
      var1.method_25294(var5, var6, var5 + 328, var6 + 2, -1660875);
      var1.method_25294(var5, var6 + 196 - 2, var5 + 328, var6 + 196, -1660875);
      int var7 = var5 + 328 - 28;
      int var8 = var6 + 10;
      var1.method_25294(var7 + 1, var8, var7 + 4, var8 + 4, -14738138);
      var1.method_25294(var7 + 12, var8, var7 + 15, var8 + 4, -14738138);
      var1.method_25294(var7 + 2, var8 + 3, var7 + 14, var8 + 15, -14738138);
      var1.method_25294(var7 + 4, var8 + 7, var7 + 6, var8 + 10, -10163);
      var1.method_25294(var7 + 10, var8 + 7, var7 + 12, var8 + 10, -10163);
      var1.method_25294(var7 + 7, var8 + 11, var7 + 9, var8 + 12, -881790);
      var1.method_25300(this.field_22793, "§e✦ 4-я стена Бори (по желанию)", var5 + 164 - 8, var6 + 12, -10163);
      int var9 = var6 + 34;
      var9 = this.drawWrapped(var1, "§fЕсли разрешишь, Боря сможет реагировать на живую атмосферу вокруг игры:", var5 + 16, var9, 296, -1118482);
      var9 += 4;
      var9 = this.drawWrapped(
         var1,
         "§a• §7Только узкий список программ (OBS / Bandicam / Medal, Discord, Telegram, Spotify, VR) — проверяет запущена ли программа.",
         var5 + 16,
         var9,
         296,
         -3355444
      );
      var9 = this.drawWrapped(var1, "§a• §7Возврат из Alt-Tab, ночное время суток и VR-режим.", var5 + 16, var9, 296, -3355444);
      var9 += 4;
      var9 = this.drawWrapped(
         var1, "§b• Никакие файлы, личные данные, чаты или реестр не читаются и никуда в интернет не отправляются.", var5 + 16, var9, 296, -5580545
      );
      this.drawWrapped(
         var1, "§8Поменять решение или выключить: /borya4thwall или кнопка настроек в ModMenu (ESC = отказ).", var5 + 16, var6 + 196 - 54, 296, -6710887
      );
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      super.method_25394(var1, var2, var3, var4);
   }

   private int drawWrapped(class_332 var1, String var2, int var3, int var4, int var5, int var6) {
      for (class_5481 var8 : this.field_22793.method_1728(class_2561.method_43470(var2), var5)) {
         var1.method_51430(this.field_22793, var8, var3, var4, var6, false);
         var4 += 11;
      }

      return var4;
   }

   public boolean method_25421() {
      return false;
   }
}
