package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.FieldOrders;
import net.donila.friend.client.BubbleHud;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_329.class, remap = false)
public final class GuiBubbleOnTopMixin {
   @Inject(method = "method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$drawBubbleAfterChat(class_332 var1, class_9779 var2, CallbackInfo var3) {
      if (var1 != null) {
         class_310 var4 = class_310.method_1551();
         if (var4 != null && !(var4.field_1755 instanceof class_408)) {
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
