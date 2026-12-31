package com.boryaaddon.mixin;

import net.donila.friend.wheel.WheelShow;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = WheelShow.class, remap = false)
public abstract class WheelShowNullSafeMixin {
   @Redirect(
      method = "write(Lnet/minecraft/network/FriendlyByteBuf;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeUtf(Ljava/lang/String;)Lnet/minecraft/network/FriendlyByteBuf;"),
      require = 1,
      remap = false
   )
   private FriendlyByteBuf boryaaddon$nullSafeUtf(FriendlyByteBuf var1, String var2) {
      return var1.writeUtf(var2 == null ? "" : var2);
   }
}
