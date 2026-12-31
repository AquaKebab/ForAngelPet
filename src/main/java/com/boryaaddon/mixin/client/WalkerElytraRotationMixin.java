package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaEmoteClient;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerRenderer.class, remap = false)
public abstract class WalkerElytraRotationMixin {
   @Inject(method = "setupRotations(Lnet/donila/friend/entity/WalkerEntity;Lnet/minecraft/class_4587;FFFF)V", at = @At("RETURN"), remap = false)
   private void boryaaddon$applyPlayerLikeElytraRotation(WalkerEntity var1, class_4587 var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var2 != null && var1.method_6128()) {
         if (!(var1.method_6024(var5) > 0.0F)) {
            float var8 = Math.max(1, var1.method_6003()) + var5;
            float var9 = class_3532.method_15363(var8 * var8 / 100.0F, 0.0F, 1.0F);
            double var10 = var1.method_23317() - var1.field_6014;
            double var12 = var1.method_23318() - var1.field_6036;
            double var14 = var1.method_23321() - var1.field_5969;
            class_243 var16 = var10 * var10 + var12 * var12 + var14 * var14 > 1.0E-4 ? new class_243(var10, var12, var14) : var1.method_18798();
            float var17 = class_3532.method_15363(var1.method_5695(var5), -55.0F, 55.0F);
            float var18 = var17;
            double var19 = Math.hypot(var16.field_1352, var16.field_1350);
            if (var19 > 0.06) {
               float var21 = class_3532.method_15363((float)(-Math.toDegrees(Math.atan2(var16.field_1351, var19))), -52.0F, 52.0F);
               var18 = class_3532.method_16439(0.55F, var17, var21);
            }

            var2.method_22907(class_7833.field_40714.rotationDegrees(var9 * (-90.0F - var18)));
            class_243 var31 = var1.method_5828(var5);
            double var22 = var16.method_37268();
            double var24 = var31.method_37268();
            if (var22 > 1.0E-4 && var24 > 1.0E-4) {
               double var32 = class_3532.method_15350(
                  (var16.field_1352 * var31.field_1352 + var16.field_1350 * var31.field_1350) / Math.sqrt(var22 * var24), -1.0, 1.0
               );
               double var28 = var16.field_1352 * var31.field_1350 - var16.field_1350 * var31.field_1352;
               float var30 = (float)(Math.signum(var28) * Math.acos(var32));
               var30 = class_3532.method_15363(var30, -0.62F, 0.62F) * var9;
               if (Math.abs(var30) > 0.01F) {
                  var2.method_22907(class_7833.field_40716.rotation(var30));
               }
            } else {
               float var26 = class_3532.method_15393(var1.method_5791() - var4);
               float var27 = class_3532.method_15363(-var26 * 0.75F, -30.0F, 30.0F) * var9;
               if (Math.abs(var27) > 0.5F) {
                  var2.method_22907(class_7833.field_40716.rotationDegrees(var27));
               }
            }
         }
      }
   }

   @Inject(
      method = "getTextureLocation(Lnet/donila/friend/entity/WalkerEntity;)Lnet/minecraft/class_2960;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$overrideBoryaFurColor(WalkerEntity var1, CallbackInfoReturnable<class_2960> var2) {
      class_2960 var3 = BoryaEmoteClient.getBoryaTextureOrNull(var1);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }
}
