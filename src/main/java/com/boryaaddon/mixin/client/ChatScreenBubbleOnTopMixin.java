package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.FieldOrders;
import net.donila.friend.client.BubbleHud;
import net.minecraft.class_332;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_408.class, remap = false)
public final class ChatScreenBubbleOnTopMixin {
   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$drawBoryaBubbleAboveOpenChat(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      FieldOrders.inChatBubbleRender = true;

      try {
         BubbleHud.draw(var1);
      } finally {
         FieldOrders.inChatBubbleRender = false;
      }
   }
}
