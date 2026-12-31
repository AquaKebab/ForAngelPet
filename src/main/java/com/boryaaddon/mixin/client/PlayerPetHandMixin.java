package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_759.class, remap = false)
public abstract class PlayerPetHandMixin {
   @Inject(
      method = "method_3228(Lnet/minecraft/class_742;FFLnet/minecraft/class_1268;FLnet/minecraft/class_1799;FLnet/minecraft/class_4587;Lnet/minecraft/class_4597;I)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void boryaaddon$renderFirstPersonPetHand(
      class_742 var1,
      float var2,
      float var3,
      class_1268 var4,
      float var5,
      class_1799 var6,
      float var7,
      class_4587 var8,
      class_4597 var9,
      int var10,
      CallbackInfo var11
   ) {
      if (var1 != null && BoryaPetClient.hasAnyActiveScene()) {
         try {
            class_310 var12 = class_310.method_1551();
            int var13 = var12 != null && var12.field_1724 == var1 ? BoryaPetClient.getLocalCameraSceneType() : -1;
            int var14 = BoryaPetClient.getSocialSceneTypeForPlayer(var1.method_5667());
            if (var14 == 2 || var14 == 1 || var13 == 2 || var13 == 1) {
               var11.cancel();
            }
         } catch (Throwable var15) {
         }
      }
   }
}
