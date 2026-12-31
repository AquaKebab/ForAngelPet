package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import com.boryaaddon.client.BoryaPingClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class, remap = false)
public abstract class BoryaTouchMouseMixin {
   @Shadow(remap = false)
   private boolean mouseGrabbed;

   @Inject(method = "onButton(JIII)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchMousePress(long var1, int var3, int var4, int var5, CallbackInfo var6) {
      if (this.mouseGrabbed) {
         Minecraft var7 = Minecraft.getInstance();
         if (var7 != null && var7.screen == null && var7.level != null && var7.getWindow().handle() == var1) {
            try {
               if (BoryaPetClient.handle3DTouchMouseButton(var3, var4)) {
                  var6.cancel();
                  return;
               }
            } catch (Throwable var10) {
            }

            if (var3 == 2 && var4 == 1 && var7.player != null) {
               try {
                  if (BoryaPingClient.tryInterceptMiddleClick(var7)) {
                     var6.cancel();
                     return;
                  }

                  if (var7.player.isCreative()
                     && !var7.player.isShiftKeyDown()
                     && var7.options != null
                     && var7.options.keyPickItem != null
                     && var7.options.keyPickItem.matchesMouse(2)
                     && var7 instanceof BoryaMinecraftPickInvoker var8) {
                     var8.boryaaddon$invokePickBlock();
                     var6.cancel();
                  }
               } catch (Throwable var9) {
               }
            }
         }
      }
   }

   @Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchMouseScroll(long var1, double var3, double var5, CallbackInfo var7) {
      if (this.mouseGrabbed) {
         Minecraft var8 = Minecraft.getInstance();
         if (var8 != null && var8.screen == null && var8.level != null && var8.getWindow().handle() == var1) {
            try {
               if (BoryaPetClient.handle3DTouchMouseScroll(var5)) {
                  var7.cancel();
               }
            } catch (Throwable var10) {
            }
         }
      }
   }
}
