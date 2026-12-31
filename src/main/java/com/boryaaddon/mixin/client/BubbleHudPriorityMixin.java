package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.FieldOrders;
import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.client.BubbleHud;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BubbleHud.class, priority = 500, remap = false)
public final class BubbleHudPriorityMixin {
   private static boolean boryaaddon$pushed = false;

   @Inject(method = "draw(Lnet/minecraft/class_332;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$pushAboveChat(class_332 var0, CallbackInfo var1) {
      boryaaddon$pushed = false;
      if (!FieldOrders.inChatBubbleRender) {
         var1.cancel();
      } else {
         if (var0 != null) {
            var0.method_51452();
            RenderSystem.disableDepthTest();
            var0.method_51448().method_22903();
            var0.method_51448().method_46416(0.0F, 0.0F, 5000.0F);
            boryaaddon$pushed = true;
         }
      }
   }

   @ModifyArg(
      method = "draw(Lnet/minecraft/class_332;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_25294(IIIII)V"),
      index = 4,
      require = 0,
      remap = false
   )
   private static int boryaaddon$opaqueBubbleBackdrop(int var0) {
      return var0 == Integer.MIN_VALUE ? -334754026 : var0;
   }

   @Inject(method = "draw(Lnet/minecraft/class_332;)V", at = @At("RETURN"), remap = false)
   private static void boryaaddon$popAboveChat(class_332 var0, CallbackInfo var1) {
      if (boryaaddon$pushed && var0 != null) {
         var0.method_51452();
         var0.method_51448().method_22909();
      }

      boryaaddon$pushed = false;
   }
}
