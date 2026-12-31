package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_1309;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_742;
import net.minecraft.class_989;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_989.class, remap = false)
public abstract class PetHideHeldItemLayerMixin {
   @Inject(
      method = "method_17162(Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;ILnet/minecraft/class_1309;FFFFFF)V",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$hideHeldItemDuringPetting(
      class_4587 var1, class_4597 var2, int var3, class_1309 var4, float var5, float var6, float var7, float var8, float var9, float var10, CallbackInfo var11
   ) {
      if (var4 != null && BoryaPetClient.hasAnyActiveScene()) {
         try {
            if (var4 instanceof class_742 var12) {
               if (BoryaPetClient.isHidingHeldItemsForPlayer(var12.method_5667())) {
                  var11.cancel();
               }

               return;
            }

            if (BoryaPetClient.isHidingHeldItemsForBorya(var4.method_5628())) {
               var11.cancel();
            }
         } catch (Throwable var13) {
         }
      }
   }
}
