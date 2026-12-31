package com.boryaaddon.mixin.client;

import com.boryaaddon.client.WinterTrim;
import net.minecraft.class_332;
import net.minecraft.class_442;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_442.class)
public abstract class WinterDecorMixin {
   @Inject(method = "method_57728", at = @At("RETURN"), remap = false)
   private void borya$addLight(class_332 var1, float var2, CallbackInfo var3) {
      class_442 var4 = (class_442)this;
      WinterTrim.render(var1, var4.field_22789, var4.field_22790);
   }
}
