package com.boryaaddon.client;

import com.boryaaddon.network.BoryaPingNetwork;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

public final class PingWheelScreen extends Screen {
   private final String targetTitle;
   private final int targetKind;
   private final int entityId;
   private final BlockPos blockPos;
   private final List<PingWheelScreen.PingOption> options;
   private float[] btnX;
   private float[] btnY;
   private int[] btnW;
   private static final int BTN_H = 20;

   public PingWheelScreen(String var1, int var2, int var3, BlockPos var4, List<PingWheelScreen.PingOption> var5) {
      super(Component.literal(var1 != null ? var1 : "Метка"));
      this.targetTitle = var1 != null && !var1.isBlank() ? var1 : "Метка";
      this.targetKind = var2;
      this.entityId = var3;
      this.blockPos = var4;
      this.options = var5;
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      int var1 = this.options.size();
      this.btnX = new float[var1];
      this.btnY = new float[var1];
      this.btnW = new int[var1];
      Font var2 = this.font;
      float var3 = this.width / 2.0F;
      float var4 = this.height / 2.0F;

      for (int var5 = 0; var5 < var1; var5++) {
         int var6 = var2 != null ? var2.width(this.options.get(var5).label()) : 70;
         this.btnW[var5] = Math.max(78, Math.min(180, var6 + 22));
      }

      float var10 = Math.min(112.0F, Math.max(76.0F, this.width * 0.22F));
      float var11 = Math.min(72.0F, Math.max(52.0F, this.height * 0.22F));

      for (int var7 = 0; var7 < var1; var7++) {
         double var8 = (Math.PI * 2) * var7 / Math.max(1, var1) - (Math.PI / 2);
         this.btnX[var7] = var3 + (float)(Math.cos(var8) * var10);
         this.btnY[var7] = var4 + (float)(Math.sin(var8) * var11);
      }
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, 1141377040);
      Font var5 = this.font;
      int var6 = this.width / 2;
      int var7 = this.height / 2;
      String var8 = "§d✦ §f" + this.targetTitle;
      int var9 = var5.width(var8);
      int var10 = var6 - var9 / 2;
      int var11 = var7 - 4;
      var1.fill(var10 - 10, var11 - 5, var10 + var9 + 10, var11 + 13, -871230948);
      var1.fill(var10 - 10, var11 + 13, var10 + var9 + 10, var11 + 14, -292853544);
      var1.drawString(var5, var8, var10, var11, 16777215);

      for (int var12 = 0; var12 < this.options.size(); var12++) {
         PingWheelScreen.PingOption var13 = this.options.get(var12);
         int var14 = this.btnW[var12];
         int var15 = Math.round(this.btnX[var12] - var14 / 2.0F);
         int var16 = Math.round(this.btnY[var12] - 10.0F);
         int var17 = var15 + var14;
         int var18 = var16 + 20;
         boolean var19 = var2 >= var15 && var2 <= var17 && var3 >= var16 && var3 <= var18;
         int var20 = var19 ? -433709000 : -871099360;
         int var21 = var19 ? var13.accentColor() : -1723186080;
         var1.fill(var15, var16, var17, var18, var20);
         var1.fill(var15, var16, var17, var16 + 1, var21);
         var1.fill(var15, var18 - 1, var17, var18, var21);
         var1.fill(var15, var16, var15 + 1, var18, var21);
         var1.fill(var17 - 1, var16, var17, var18, var21);
         int var22 = var5.width(var13.label());
         int var23 = var15 + (var14 - var22) / 2;
         int var24 = var16 + 6;
         var1.drawString(var5, var13.label(), var23, var24, var19 ? 16777215 : 14540008);
      }

      String var25 = "§7ЛКМ — выбрать   •   ПКМ / ESC — отмена";
      int var26 = var5.width(var25);
      var1.drawString(var5, var25, var6 - var26 / 2, this.height - 18, 11184810);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 1) {
         this.onClose();
         return true;
      }

      if (var5 == 2) {
         return true;
      }

      if (var5 == 0) {
         for (int var6 = 0; var6 < this.options.size(); var6++) {
            int var7 = this.btnW[var6];
            int var8 = Math.round(this.btnX[var6] - var7 / 2.0F);
            int var9 = Math.round(this.btnY[var6] - 10.0F);
            if (var1 >= var8 && var1 <= var8 + var7 && var3 >= var9 && var3 <= var9 + 20) {
               this.sendAction(this.options.get(var6).actionId());
               this.onClose();
               return true;
            }
         }

         this.onClose();
         return true;
      } else {
         return super.mouseClicked(var1, var3, var5);
      }
   }

   private void sendAction(String var1) {
      if (ClientPlayNetworking.canSend(BoryaPingNetwork.PingActionPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaPingNetwork.PingActionPayload(this.targetKind, this.entityId, this.blockPos, var1));
      }
   }

   public void onClose() {
      Minecraft var1 = Minecraft.getInstance();
      if (var1 != null && var1.screen == this) {
         var1.setScreen(null);
      }
   }

   public record PingOption(String actionId, String label, int accentColor) {
   }
}
