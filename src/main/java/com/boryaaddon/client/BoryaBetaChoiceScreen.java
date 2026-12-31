package com.boryaaddon.client;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;

public final class BoryaBetaChoiceScreen extends Screen {
   private static final int PANEL_W = 316;
   private static final int PANEL_H = 194;
   private static final int KEY_ESCAPE = 256;
   private final ItemStack bookIcon = new ItemStack(Items.WRITABLE_BOOK);
   private final ItemStack starIcon = new ItemStack(Items.NETHER_STAR);
   private boolean choiceSent = false;
   private int escAttempts = 0;
   private long firstEscMs = 0L;
   private long lastEscMs = 0L;

   public BoryaBetaChoiceScreen() {
      super(Component.literal("Режим Бори для этого мира"));
   }

   protected void init() {
      super.init();
      int var1 = (this.width - 316) / 2;
      int var2 = (this.height - 194) / 2;
      short var3 = 140;
      byte var4 = 22;
      int var5 = var2 + 194 - 44;
      this.addRenderableWidget(
         Button.builder(Component.literal("§e✦ Живой Мир (Полный)"), var1x -> this.choose(true))
            .bounds(var1 + 14, var5, var3, var4)
            .build()
      );
      this.addRenderableWidget(
         Button.builder(Component.literal("Классический Боря"), var1x -> this.choose(false))
            .bounds(var1 + 316 - 14 - var3, var5, var3, var4)
            .build()
      );
   }

   private void choose(boolean var1) {
      if (!this.choiceSent) {
         this.choiceSent = true;
         BoryaDiaryClient.betaEnabled = var1;
         if (ClientPlayNetworking.canSend(BoryaPetNetwork.BetaChoicePayload.TYPE)) {
            ClientPlayNetworking.send(new BoryaPetNetwork.BetaChoicePayload(var1));
         }
      }

      if (this.minecraft != null) {
         this.minecraft.setScreen(null);
      }
   }

   public boolean shouldCloseOnEsc() {
      return false;
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (var1 == 256 && !this.choiceSent) {
         long var4 = System.currentTimeMillis();
         if (this.escAttempts == 0) {
            this.firstEscMs = var4;
         }

         this.escAttempts++;
         this.lastEscMs = var4;
         if (this.minecraft != null && this.minecraft.getSoundManager() != null) {
            if (this.escAttempts == 1) {
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_AMBIENT, 1.15F, 0.7F));
            } else if (this.escAttempts == 2) {
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_AMBIENT, 0.92F, 0.75F));
            } else if (this.escAttempts == 3) {
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.CAT_HISS, 1.05F, 0.45F));
            } else {
               this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI((SoundEvent)SoundEvents.NOTE_BLOCK_BASS.comp_349(), 0.75F, 0.4F));
            }
         }

         return true;
      } else {
         return super.keyPressed(var1, var2, var3);
      }
   }

   public void onClose() {
      if (this.choiceSent && this.minecraft != null) {
         this.minecraft.setScreen(null);
      }
   }

   public boolean isPauseScreen() {
      return true;
   }

   private int computeShakeOffsetX(long var1) {
      if (this.lastEscMs <= 0L) {
         return 0;
      } else {
         long var3 = var1 - this.lastEscMs;
         if (var3 >= 0L && var3 <= 360L) {
            double var5 = 1.0 - var3 / 360.0;
            return (int)Math.round(Math.sin(var3 * 0.055) * 5.0 * var5);
         } else {
            return 0;
         }
      }
   }

   private String getEscScoldLine() {
      if (this.escAttempts <= 1) {
         return "Эй! Сначала выбери режим, потом уже закрывай!";
      } else if (this.escAttempts == 2) {
         return "Я же сказал — сначала выбери! Кнопки прямо перед тобой!";
      } else {
         return this.escAttempts == 3 ? "Бесполезно жать ESC! Я никуда не уйду, пока не нажмёшь!" : "...я жду. Выбирай уже!";
      }
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      super.renderBackground(var1, var2, var3, var4);
      long var5 = System.currentTimeMillis();
      int var7 = this.computeShakeOffsetX(var5);
      int var8 = (this.width - 316) / 2 + var7;
      int var9 = (this.height - 194) / 2;
      int var10 = var8 + 316;
      int var11 = var9 + 194;
      if (this.escAttempts > 0) {
         this.renderPeekingBoryaAndBubble(var1, var8, var9, var5, var2, var3);
      }

      var1.fill(var8 + 3, var9 + 4, var10 + 3, var11 + 4, -2013265920);
      var1.fill(var8, var9, var10, var11, -300476894);
      boolean var12 = this.lastEscMs > 0L && var5 - this.lastEscMs < 350L;
      int var13 = var12 ? -37284 : -13988;
      var1.fill(var8, var9, var10, var9 + 2, var13);
      var1.fill(var8, var9 + 2, var8 + 1, var11, -12699052);
      var1.fill(var10 - 1, var9 + 2, var10, var11, -12699052);
      var1.fill(var8, var11 - 1, var10, var11, -12699052);
      if (this.escAttempts > 0) {
         int var14 = var8 + 52;
         float var15 = Math.min(1.0F, (float)(var5 - this.firstEscMs) / 180.0F);
         if (var15 > 0.45F) {
            var1.fill(var14 - 17, var9 - 2, var14 - 10, var9 + 3, -15329770);
            var1.fill(var14 - 16, var9 - 1, var14 - 11, var9 + 2, -14474710);
            var1.fill(var14 + 10, var9 - 2, var14 + 17, var9 + 3, -15329770);
            var1.fill(var14 + 11, var9 - 1, var14 + 16, var9 + 2, -14474710);
         }
      }

      var1.drawCenteredString(this.font, "✦ Добро пожаловать в мир с Борей!", var8 + 158, var9 + 12, -6232);
      var1.drawCenteredString(this.font, "Как ты хочешь играть в этом мире?", var8 + 158, var9 + 25, -3619622);
      short var21 = 140;
      byte var22 = 92;
      int var16 = var9 + 42;
      int var17 = var8 + 14;
      int var18 = var8 + 316 - 14 - var21;
      boolean var19 = var2 >= var17 && var2 <= var17 + var21 && var3 >= var16 && var3 <= var16 + var22 + 28;
      var1.fill(var17, var16, var17 + var21, var16 + var22, var19 ? -299162568 : -584901074);
      var1.fill(var17, var16, var17 + var21, var16 + 2, var19 ? -8326 : -13988);
      var1.fill(var17, var16, var17 + 1, var16 + var22, var19 ? -855652004 : -1996502692);
      var1.fill(var17 + var21 - 1, var16, var17 + var21, var16 + var22, var19 ? -855652004 : -1996502692);
      var1.fill(var17, var16 + var22 - 1, var17 + var21, var16 + var22, var19 ? -855652004 : -1996502692);
      var1.renderItem(this.bookIcon, var17 + 8, var16 + 8);
      var1.drawString(this.font, "Живой Мир", var17 + 28, var16 + 9, -8310, true);
      var1.drawString(this.font, "✦ ПОЛНЫЙ", var17 + 28, var16 + 19, -20926, false);
      this.drawWrapped(var1, "3D-примерочная, эмоциональный хвост, дневник приключений и тактильные реакции Бори!", var17 + 8, var16 + 33, var21 - 16, -2501144);
      boolean var20 = var2 >= var18 && var2 <= var18 + var21 && var3 >= var16 && var3 <= var16 + var22 + 28;
      var1.fill(var18, var16, var18 + var21, var16 + var22, var20 ? -299752908 : -585360344);
      var1.fill(var18, var16, var18 + var21, var16 + 2, var20 ? -6634753 : -8476960);
      var1.fill(var18, var16, var18 + 1, var16 + var22, var20 ? -1434540320 : 1719576288);
      var1.fill(var18 + var21 - 1, var16, var18 + var21, var16 + var22, var20 ? -1434540320 : 1719576288);
      var1.fill(var18, var16 + var22 - 1, var18 + var21, var16 + var22, var20 ? -1434540320 : 1719576288);
      var1.renderItem(this.starIcon, var18 + 8, var16 + 8);
      var1.drawString(this.font, "Классический", var18 + 28, var16 + 9, -2561793, true);
      var1.drawString(this.font, "Стандарт", var18 + 28, var16 + 19, -7686920, false);
      this.drawWrapped(
         var1, "Базовый Боря со всеми основными функциями и фиксами, без дневника и стартовой одежды.", var18 + 8, var16 + 33, var21 - 16, -3814948
      );
      var1.drawCenteredString(this.font, "Переключить в любой момент: /boryamode full  или  /boryamode classic", var8 + 158, var11 - 15, -6843476);
   }

   private void renderPeekingBoryaAndBubble(GuiGraphics var1, int var2, int var3, long var4, int var6, int var7) {
      float var8 = Math.min(1.0F, (float)(var4 - this.firstEscMs) / 220.0F);
      float var9 = 1.0F - (1.0F - var8) * (1.0F - var8);
      int var10 = var2 + 52;
      byte var11 = 22;
      byte var12 = 24;
      int var13 = Math.round(var11 * var9);
      int var14 = var3 - var13;
      int var15 = var10 - var12 / 2;
      int var16 = this.escAttempts >= 3 ? 2 : 0;
      var1.fill(var15 + 1, var14 - 6 + var16, var15 + 7, var14 + 1, -15461352);
      var1.fill(var15 + 2, var14 - 5 + var16, var15 + 6, var14, -14540758);
      var1.fill(var15 + 3, var14 - 3 + var16, var15 + 5, var14, -10864826);
      var1.fill(var15 + var12 - 7, var14 - 6 + var16, var15 + var12 - 1, var14 + 1, -15461352);
      var1.fill(var15 + var12 - 6, var14 - 5 + var16, var15 + var12 - 2, var14, -14540758);
      var1.fill(var15 + var12 - 5, var14 - 3 + var16, var15 + var12 - 3, var14, -10864826);
      var1.fill(var15, var14, var15 + var12, var3 + 1, -15461352);
      var1.fill(var15 + 1, var14 + 1, var15 + var12 - 1, var3 + 1, -14803676);
      boolean var17 = this.escAttempts >= 4 && (var4 - this.lastEscMs < 120L || var4 % 3400L < 110L);
      int var18 = var14 + 7;
      if (var18 + 6 <= var3) {
         int var19 = Integer.compare(var6, var10);
         int var20 = var7 > var3 + 40 ? 1 : 0;
         if (var17) {
            var1.fill(var15 + 3, var18 + 3, var15 + 9, var18 + 4, -1519547);
            var1.fill(var15 + 15, var18 + 3, var15 + 21, var18 + 4, -1519547);
         } else {
            var1.fill(var15 + 3, var18, var15 + 9, var18 + 6, -861109);
            var1.fill(var15 + 15, var18, var15 + 21, var18 + 6, -861109);
            var1.fill(var15 + 5 + var19, var18 + 2 + var20, var15 + 7 + var19, var18 + 5 + var20, -15461864);
            var1.fill(var15 + 17 + var19, var18 + 2 + var20, var15 + 19 + var19, var18 + 5 + var20, -15461864);
            if (this.escAttempts == 2) {
               var1.fill(var15 + 15, var18, var15 + 21, var18 + 2, -14803676);
            } else if (this.escAttempts >= 3) {
               var1.fill(var15 + 3, var18, var15 + 9, var18 + 1, -14803676);
               var1.fill(var15 + 6, var18 + 1, var15 + 9, var18 + 2, -14803676);
               var1.fill(var15 + 15, var18, var15 + 21, var18 + 1, -14803676);
               var1.fill(var15 + 15, var18 + 1, var15 + 18, var18 + 2, -14803676);
            }
         }

         if (var18 + 8 <= var3) {
            var1.fill(var15 + 11, var18 + 6, var15 + 13, var18 + 8, -9747886);
         }
      }

      String var34 = this.getEscScoldLine();
      short var35 = 224;
      List var21 = this.font.split(Component.literal(var34), var35);
      int var22 = 0;

      for (FormattedCharSequence var24 : var21) {
         var22 = Math.max(var22, this.font.width(var24));
      }

      byte var36 = 8;
      byte var37 = 5;
      int var25 = var22 + var36 * 2;
      int var26 = var21.size() * 10 + var37 * 2;
      int var27 = var10 + 18;
      int var28 = Math.max(4, var3 - var26 - 6);
      int var29 = this.escAttempts >= 3 ? -37284 : -13988;
      var1.fill(var27 + 2, var28 + 2, var27 + var25 + 2, var28 + var26 + 2, 1711276032);
      var1.fill(var27, var28, var27 + var25, var28 + var26, -266594264);
      var1.fill(var27, var28, var27 + var25, var28 + 1, var29);
      var1.fill(var27, var28 + var26 - 1, var27 + var25, var28 + var26, var29);
      var1.fill(var27, var28, var27 + 1, var28 + var26, var29);
      var1.fill(var27 + var25 - 1, var28, var27 + var25, var28 + var26, var29);
      var1.fill(var27 - 3, var28 + var26 - 8, var27, var28 + var26 - 4, var29);
      int var30 = var28 + var37 + 1;
      int var31 = this.escAttempts >= 3 ? -12088 : -3900;

      for (FormattedCharSequence var33 : var21) {
         var1.drawString(this.font, var33, var27 + var36, var30, var31, false);
         var30 += 10;
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
   }

   private void drawWrapped(GuiGraphics var1, String var2, int var3, int var4, int var5, int var6) {
      int var7 = var4;

      for (FormattedCharSequence var9 : this.font.split(Component.literal(var2), var5)) {
         var1.drawString(this.font, var9, var3, var7, var6, false);
         var7 += 10;
      }
   }
}
