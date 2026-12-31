package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import com.boryaaddon.client.BoryaPingClient;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_312.class, remap = false)
public abstract class BoryaTouchMouseMixin {
   @Shadow(remap = false)
   private boolean field_1783;

   @Inject(method = "method_1601(JIII)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchMousePress(long var1, int var3, int var4, int var5, CallbackInfo var6) {
      if (this.field_1783) {
         class_310 var7 = class_310.method_1551();
         if (var7 != null && var7.field_1755 == null && var7.field_1687 != null && var7.method_22683().method_4490() == var1) {
            try {
               if (BoryaPetClient.handle3DTouchMouseButton(var3, var4)) {
                  var6.cancel();
                  return;
               }
            } catch (Throwable var10) {
            }

            if (var3 == 2 && var4 == 1 && var7.field_1724 != null) {
               try {
                  if (BoryaPingClient.tryInterceptMiddleClick(var7)) {
                     var6.cancel();
                     return;
                  }

                  if (var7.field_1724.method_7337()
                     && !var7.field_1724.method_5715()
                     && var7.field_1690 != null
                     && var7.field_1690.field_1871 != null
                     && var7.field_1690.field_1871.method_1433(2)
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

   @Inject(method = "method_1598(JDD)V", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
   private void boryaaddon$interceptTouchMouseScroll(long var1, double var3, double var5, CallbackInfo var7) {
      if (this.field_1783) {
         class_310 var8 = class_310.method_1551();
         if (var8 != null && var8.field_1755 == null && var8.field_1687 != null && var8.method_22683().method_4490() == var1) {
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
