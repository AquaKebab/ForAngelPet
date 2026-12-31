package com.boryaaddon.mixin.client;

import java.util.WeakHashMap;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ElytraModel.class, remap = false)
public abstract class BoryaElytraWingModelMixin<T extends LivingEntity> {
   @Shadow(remap = false)
   @Final
   private ModelPart leftWing;
   @Shadow(remap = false)
   @Final
   private ModelPart rightWing;
   @Unique
   private static final WeakHashMap<WalkerEntity, float[]> boryaaddon$WING_ROT = new WeakHashMap<>();

   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$smoothBoryaWings(T var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 instanceof WalkerEntity var8) {
         float var9 = (float) (Math.PI / 12);
         float var10 = (float) (-Math.PI / 12);
         float var11 = 0.0F;
         float var12 = 0.0F;
         if (var8.isFallFlying()) {
            float var13 = 1.0F;
            double var14 = var8.getX() - var8.xo;
            double var16 = var8.getY() - var8.yo;
            double var18 = var8.getZ() - var8.zo;
            Vec3 var20 = var14 * var14 + var16 * var16 + var18 * var18 > 1.0E-4 ? new Vec3(var14, var16, var18) : var8.getDeltaMovement();
            if (var20.y < -0.05 && var20.lengthSqr() > 1.0E-4) {
               Vec3 var21 = var20.normalize();
               var13 = 1.0F - (float)Math.pow(-var21.y, 1.5);
            }

            var9 = var13 * (float) (Math.PI / 9) + (1.0F - var13) * var9;
            var10 = var13 * (float) (-Math.PI / 2) + (1.0F - var13) * var10;
         } else if (var8.isCrouching()) {
            var9 = (float) (Math.PI * 2.0 / 9.0);
            var10 = (float) (-Math.PI / 4);
            var12 = 3.0F;
            var11 = 0.08726646F;
         }

         float[] var22 = boryaaddon$WING_ROT.computeIfAbsent(var8, var0 -> new float[]{(float) (Math.PI / 12), 0.0F, (float) (-Math.PI / 12)});
         var22[0] += (var9 - var22[0]) * 0.14F;
         var22[1] += (var11 - var22[1]) * 0.14F;
         var22[2] += (var10 - var22[2]) * 0.14F;
         this.leftWing.y = var12;
         this.leftWing.xRot = var22[0];
         this.leftWing.yRot = var22[1];
         this.leftWing.zRot = var22[2];
         this.rightWing.y = var12;
         this.rightWing.xRot = var22[0];
         this.rightWing.yRot = -var22[1];
         this.rightWing.zRot = -var22[2];
      }
   }
}
