package com.boryaaddon.client;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;

public final class BoryaFourthWallConsentScreen extends Screen {
   private static final int PANEL_W = 328;
   private static final int PANEL_H = 196;
   private final Screen parent;
   private boolean decided = false;

   public BoryaFourthWallConsentScreen() {
      this(null);
   }

   public BoryaFourthWallConsentScreen(Screen var1) {
      super(Component.literal("4-я стена Бори — согласие"));
      this.parent = var1;
   }

   protected void init() {
      super.init();
      int var1 = (this.width - 328) / 2;
      int var2 = (this.height - 196) / 2;
      short var3 = 144;
      byte var4 = 22;
      int var5 = var2 + 196 - 36;
      this.addRenderableWidget(
         Button.builder(Component.literal("§a✔ Разрешить 4-ю стену"), var1x -> this.applyChoice(true))
            .bounds(var1 + 14, var5, var3, var4)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("§7✖ Не включать"), var1x -> this.applyChoice(false))
            .bounds(var1 + 328 - 14 - var3, var5, var3, var4)
            .build()
      );
   }

   private void applyChoice(boolean var1) {
      if (!this.decided) {
         this.decided = true;
         BoryaFourthWallConfig.setChoice(var1);
         if (this.minecraft != null && this.minecraft.getSoundManager() != null) {
            this.minecraft
               .getSoundManager()
               .play(SimpleSoundInstance.forUI(var1 ? SoundEvents.EXPERIENCE_ORB_PICKUP : (SoundEvent)SoundEvents.UI_BUTTON_CLICK.comp_349(), 1.0F));
         }

         if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft
               .player
               .displayClientMessage(
                  Component.literal(
                     var1
                        ? "§e[Боря]§r 4-я стена §aвключена§r! Выключить можно в любой момент командой /borya4thwall off или через ModMenu."
                        : "§e[Боря]§r Хорошо, 4-я стена §7выключена§r. Я смотрю только на мир игры."
                  ),
                  false
               );
         }
      }

      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent);
      }
   }

   public void onClose() {
      this.applyChoice(false);
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1677195762);
      int var5 = (this.width - 328) / 2;
      int var6 = (this.height - 196) / 2;
      var1.fill(var5 - 2, var6 - 2, var5 + 328 + 2, var6 + 196 + 2, -16777216);
      var1.fill(var5, var6, var5 + 328, var6 + 196, -233565925);
      var1.fill(var5, var6, var5 + 328, var6 + 2, -1660875);
      var1.fill(var5, var6 + 196 - 2, var5 + 328, var6 + 196, -1660875);
      int var7 = var5 + 328 - 28;
      int var8 = var6 + 10;
      var1.fill(var7 + 1, var8, var7 + 4, var8 + 4, -14738138);
      var1.fill(var7 + 12, var8, var7 + 15, var8 + 4, -14738138);
      var1.fill(var7 + 2, var8 + 3, var7 + 14, var8 + 15, -14738138);
      var1.fill(var7 + 4, var8 + 7, var7 + 6, var8 + 10, -10163);
      var1.fill(var7 + 10, var8 + 7, var7 + 12, var8 + 10, -10163);
      var1.fill(var7 + 7, var8 + 11, var7 + 9, var8 + 12, -881790);
      var1.drawCenteredString(this.font, "§e✦ 4-я стена Бори (по желанию)", var5 + 164 - 8, var6 + 12, -10163);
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

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
   }

   private int drawWrapped(GuiGraphics var1, String var2, int var3, int var4, int var5, int var6) {
      for (FormattedCharSequence var8 : this.font.split(Component.literal(var2), var5)) {
         var1.drawString(this.font, var8, var3, var4, var6, false);
         var4 += 11;
      }

      return var4;
   }

   public boolean isPauseScreen() {
      return false;
   }
}
