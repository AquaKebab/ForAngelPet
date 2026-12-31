package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.FieldOrders;
import net.donila.friend.client.BubbleHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.DeltaTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Gui.class, remap = false)
public final class GuiBubbleOnTopMixin {
   @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$drawBubbleAfterChat(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (var1 != null) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4 != null && !(var4.screen instanceof ChatScreen)) {
            FieldOrders.inChatBubbleRender = true;

            try {
               BubbleHud.draw(var1);
            } finally {
               FieldOrders.inChatBubbleRender = false;
            }
         }
      }
   }
}
