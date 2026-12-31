package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.FieldOrders;
import net.donila.friend.client.BubbleHud;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChatScreen.class, remap = false)
public final class ChatScreenBubbleOnTopMixin {
   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$drawBoryaBubbleAboveOpenChat(GuiGraphics var1, int var2, int var3, float var4, CallbackInfo var5) {
      FieldOrders.inChatBubbleRender = true;

      try {
         BubbleHud.draw(var1);
      } finally {
         FieldOrders.inChatBubbleRender = false;
      }
   }
}
