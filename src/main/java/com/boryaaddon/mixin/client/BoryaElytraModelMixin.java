package com.boryaaddon.mixin.client;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel", remap = false)
public abstract class BoryaElytraModelMixin extends PlayerModel<WalkerEntity> {
   protected BoryaElytraModelMixin(ModelPart var1) {
      super(var1, true);
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("RETURN"), remap = false)
   private void boryaaddon$elytraLimbPose(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var1.isFallFlying()) {
         float var8 = Math.max(1, var1.getFallFlyingTicks());
         float var9 = Mth.clamp(var8 * var8 / 100.0F, 0.0F, 1.0F);
         this.head.xRot = Mth.lerp(var9, this.head.xRot, (float) (-Math.PI / 4));
         this.head.yRot = Mth.clamp(this.head.yRot, -0.55F, 0.55F);
         this.rightArm.xRot = Mth.lerp(var9, this.rightArm.xRot, 0.22F);
         this.rightArm.yRot = 0.0F;
         this.rightArm.zRot = Mth.lerp(var9, this.rightArm.zRot, 0.18F);
         this.leftArm.xRot = Mth.lerp(var9, this.leftArm.xRot, 0.22F);
         this.leftArm.yRot = 0.0F;
         this.leftArm.zRot = Mth.lerp(var9, this.leftArm.zRot, -0.18F);
         this.rightLeg.xRot = Mth.lerp(var9, this.rightLeg.xRot, 0.08F);
         this.rightLeg.yRot = 0.0F;
         this.rightLeg.zRot = Mth.lerp(var9, this.rightLeg.zRot, 0.04F);
         this.leftLeg.xRot = Mth.lerp(var9, this.leftLeg.xRot, 0.08F);
         this.leftLeg.yRot = 0.0F;
         this.leftLeg.zRot = Mth.lerp(var9, this.leftLeg.zRot, -0.04F);
         this.hat.copyFrom(this.head);
         this.rightSleeve.copyFrom(this.rightArm);
         this.leftSleeve.copyFrom(this.leftArm);
         this.rightPants.copyFrom(this.rightLeg);
         this.leftPants.copyFrom(this.leftLeg);
      }
   }
}
