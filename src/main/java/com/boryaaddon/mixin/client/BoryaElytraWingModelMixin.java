package com.boryaaddon.mixin.client;

import java.util.WeakHashMap;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_563;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_563.class, remap = false)
public abstract class BoryaElytraWingModelMixin<T extends class_1309> {
   @Shadow(remap = false)
   @Final
   private class_630 field_3365;
   @Shadow(remap = false)
   @Final
   private class_630 field_27412;
   @Unique
   private static final WeakHashMap<WalkerEntity, float[]> boryaaddon$WING_ROT = new WeakHashMap<>();

   @Inject(method = "method_17079(Lnet/minecraft/class_1309;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$smoothBoryaWings(T var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 instanceof WalkerEntity var8) {
         float var9 = (float) (Math.PI / 12);
         float var10 = (float) (-Math.PI / 12);
         float var11 = 0.0F;
         float var12 = 0.0F;
         if (var8.method_6128()) {
            float var13 = 1.0F;
            double var14 = var8.method_23317() - var8.field_6014;
            double var16 = var8.method_23318() - var8.field_6036;
            double var18 = var8.method_23321() - var8.field_5969;
            class_243 var20 = var14 * var14 + var16 * var16 + var18 * var18 > 1.0E-4 ? new class_243(var14, var16, var18) : var8.method_18798();
            if (var20.field_1351 < -0.05 && var20.method_1027() > 1.0E-4) {
               class_243 var21 = var20.method_1029();
               var13 = 1.0F - (float)Math.pow(-var21.field_1351, 1.5);
            }

            var9 = var13 * (float) (Math.PI / 9) + (1.0F - var13) * var9;
            var10 = var13 * (float) (-Math.PI / 2) + (1.0F - var13) * var10;
         } else if (var8.method_18276()) {
            var9 = (float) (Math.PI * 2.0 / 9.0);
            var10 = (float) (-Math.PI / 4);
            var12 = 3.0F;
            var11 = 0.08726646F;
         }

         float[] var22 = boryaaddon$WING_ROT.computeIfAbsent(var8, var0 -> new float[]{(float) (Math.PI / 12), 0.0F, (float) (-Math.PI / 12)});
         var22[0] += (var9 - var22[0]) * 0.14F;
         var22[1] += (var11 - var22[1]) * 0.14F;
         var22[2] += (var10 - var22[2]) * 0.14F;
         this.field_3365.field_3656 = var12;
         this.field_3365.field_3654 = var22[0];
         this.field_3365.field_3675 = var22[1];
         this.field_3365.field_3674 = var22[2];
         this.field_27412.field_3656 = var12;
         this.field_27412.field_3654 = var22[0];
         this.field_27412.field_3675 = -var22[1];
         this.field_27412.field_3674 = -var22[2];
      }
   }
}
