package com.boryaaddon.mixin.client;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_3532;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel", remap = false)
public abstract class BoryaElytraModelMixin extends class_591<WalkerEntity> {
   protected BoryaElytraModelMixin(class_630 var1) {
      super(var1, true);
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("RETURN"), remap = false)
   private void boryaaddon$elytraLimbPose(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var1.method_6128()) {
         float var8 = Math.max(1, var1.method_6003());
         float var9 = class_3532.method_15363(var8 * var8 / 100.0F, 0.0F, 1.0F);
         this.field_3398.field_3654 = class_3532.method_16439(var9, this.field_3398.field_3654, (float) (-Math.PI / 4));
         this.field_3398.field_3675 = class_3532.method_15363(this.field_3398.field_3675, -0.55F, 0.55F);
         this.field_3401.field_3654 = class_3532.method_16439(var9, this.field_3401.field_3654, 0.22F);
         this.field_3401.field_3675 = 0.0F;
         this.field_3401.field_3674 = class_3532.method_16439(var9, this.field_3401.field_3674, 0.18F);
         this.field_27433.field_3654 = class_3532.method_16439(var9, this.field_27433.field_3654, 0.22F);
         this.field_27433.field_3675 = 0.0F;
         this.field_27433.field_3674 = class_3532.method_16439(var9, this.field_27433.field_3674, -0.18F);
         this.field_3392.field_3654 = class_3532.method_16439(var9, this.field_3392.field_3654, 0.08F);
         this.field_3392.field_3675 = 0.0F;
         this.field_3392.field_3674 = class_3532.method_16439(var9, this.field_3392.field_3674, 0.04F);
         this.field_3397.field_3654 = class_3532.method_16439(var9, this.field_3397.field_3654, 0.08F);
         this.field_3397.field_3675 = 0.0F;
         this.field_3397.field_3674 = class_3532.method_16439(var9, this.field_3397.field_3674, -0.04F);
         this.field_3394.method_17138(this.field_3398);
         this.field_3486.method_17138(this.field_3401);
         this.field_3484.method_17138(this.field_27433);
         this.field_3479.method_17138(this.field_3392);
         this.field_3482.method_17138(this.field_3397);
      }
   }
}
