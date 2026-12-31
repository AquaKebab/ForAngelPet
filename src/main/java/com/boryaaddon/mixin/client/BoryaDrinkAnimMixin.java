package com.boryaaddon.mixin.client;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1268;
import net.minecraft.class_1839;
import net.minecraft.class_3532;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel", priority = 1200, remap = false)
public abstract class BoryaDrinkAnimMixin extends class_591<WalkerEntity> {
   protected BoryaDrinkAnimMixin(class_630 var1, boolean var2) {
      super(var1, var2);
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$animateDrinkItem(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var1.method_6115()) {
         class_1839 var8 = var1.method_6030().method_7976();
         if (var8 == class_1839.field_8946 || var8 == class_1839.field_8950) {
            boolean var9 = var1.method_6058() == class_1268.field_5808;
            float var10 = class_3532.method_15374(var4 * (var8 == class_1839.field_8946 ? 0.85F : 1.15F)) * (var8 == class_1839.field_8946 ? 0.08F : 0.14F);
            if (var9) {
               this.field_3401.field_3654 = (var8 == class_1839.field_8946 ? -1.35F : -1.18F) + var10;
               this.field_3401.field_3675 = -0.38F;
               this.field_3401.field_3674 = 0.12F;
               this.field_3486.method_17138(this.field_3401);
            } else {
               this.field_27433.field_3654 = (var8 == class_1839.field_8946 ? -1.35F : -1.18F) + var10;
               this.field_27433.field_3675 = 0.38F;
               this.field_27433.field_3674 = -0.12F;
               this.field_3484.method_17138(this.field_27433);
            }

            if (var8 == class_1839.field_8946) {
               this.field_3398.field_3654 = -0.22F + var10 * 0.45F;
               this.field_3394.method_17138(this.field_3398);
            }
         }
      }
   }
}
