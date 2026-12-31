package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaEmoteClient;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerRenderer.class, remap = false)
public abstract class WalkerElytraRotationMixin {
   @Inject(method = "setupRotations(Lnet/donila/friend/entity/WalkerEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V", at = @At("RETURN"), remap = false)
   private void boryaaddon$applyPlayerLikeElytraRotation(WalkerEntity var1, PoseStack var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var2 != null && var1.isFallFlying()) {
         if (!(var1.getSwimAmount(var5) > 0.0F)) {
            float var8 = Math.max(1, var1.getFallFlyingTicks()) + var5;
            float var9 = Mth.clamp(var8 * var8 / 100.0F, 0.0F, 1.0F);
            double var10 = var1.getX() - var1.xo;
            double var12 = var1.getY() - var1.yo;
            double var14 = var1.getZ() - var1.zo;
            Vec3 var16 = var10 * var10 + var12 * var12 + var14 * var14 > 1.0E-4 ? new Vec3(var10, var12, var14) : var1.getDeltaMovement();
            float var17 = Mth.clamp(var1.getViewXRot(var5), -55.0F, 55.0F);
            float var18 = var17;
            double var19 = Math.hypot(var16.x, var16.z);
            if (var19 > 0.06) {
               float var21 = Mth.clamp((float)(-Math.toDegrees(Math.atan2(var16.y, var19))), -52.0F, 52.0F);
               var18 = Mth.lerp(0.55F, var17, var21);
            }

            var2.mulPose(Axis.XP.rotationDegrees(var9 * (-90.0F - var18)));
            Vec3 var31 = var1.getViewVector(var5);
            double var22 = var16.horizontalDistanceSqr();
            double var24 = var31.horizontalDistanceSqr();
            if (var22 > 1.0E-4 && var24 > 1.0E-4) {
               double var32 = Mth.clamp(
                  (var16.x * var31.x + var16.z * var31.z) / Math.sqrt(var22 * var24), -1.0, 1.0
               );
               double var28 = var16.x * var31.z - var16.z * var31.x;
               float var30 = (float)(Math.signum(var28) * Math.acos(var32));
               var30 = Mth.clamp(var30, -0.62F, 0.62F) * var9;
               if (Math.abs(var30) > 0.01F) {
                  var2.mulPose(Axis.YP.rotation(var30));
               }
            } else {
               float var26 = Mth.wrapDegrees(var1.getYHeadRot() - var4);
               float var27 = Mth.clamp(-var26 * 0.75F, -30.0F, 30.0F) * var9;
               if (Math.abs(var27) > 0.5F) {
                  var2.mulPose(Axis.YP.rotationDegrees(var27));
               }
            }
         }
      }
   }

   @Inject(
      method = "getTextureLocation(Lnet/donila/friend/entity/WalkerEntity;)Lnet/minecraft/resources/Identifier;",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$overrideBoryaFurColor(WalkerEntity var1, CallbackInfoReturnable<Identifier> var2) {
      Identifier var3 = BoryaEmoteClient.getBoryaTextureOrNull(var1);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }
}
