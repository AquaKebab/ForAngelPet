package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.ClipContext.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, remap = false)
public abstract class PetCutsceneCameraMixin {
   @Shadow(remap = false)
   private boolean detached;

   @Shadow(remap = false)
   protected abstract void setPosition(double var1, double var3, double var5);

   @Shadow(remap = false)
   protected abstract void setRotation(float var1, float var2);

   private static Vec3 clipCameraTarget(BlockGetter var0, Entity var1, Vec3 var2, Vec3 var3) {
      if (var0 == null) {
         return var3;
      }

      BlockHitResult var4 = var0.clip(new ClipContext(var2, var3, Block.VISUAL, Fluid.NONE, var1));
      if (var4 != null && var4.getType() != Type.MISS) {
         Vec3 var5 = var3.subtract(var2);
         double var6 = var5.length();
         if (var6 > 0.05) {
            double var8 = var4.getLocation().distanceTo(var2);
            double var10 = Math.max(0.05, Math.min(var8 - 0.22, var8 * 0.85));
            return var2.add(var5.scale(var10 / var6));
         }
      }

      return var3;
   }

   @Inject(method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$framePetCutsceneCamera(BlockGetter var1, Entity var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      if (!var3 && var2 != null && BoryaPetClient.hasAnyActiveScene()) {
         try {
            this.boryaaddon$applyPetCutsceneCamera(var1, var2, var5);
         } catch (Throwable var8) {
         }
      }
   }

   private void boryaaddon$applyPetCutsceneCamera(BlockGetter var1, Entity var2, float var3) {
      int var4 = BoryaPetClient.getLocalCameraSceneType();
      if (var4 >= 0) {
         float var5 = BoryaPetClient.getCameraBlend();
         if (!(var5 <= 0.002F)) {
            Entity var6 = BoryaPetClient.getLocalPetTargetEntity();
            if (var6 != null && var6.isAlive()) {
               Camera var7 = (Camera)this;
               Vec3 var8 = var7.getPosition();
               double var9 = Mth.lerp(var3, var6.xo, var6.getX());
               double var11 = Mth.lerp(var3, var6.yo, var6.getY());
               double var13 = Mth.lerp(var3, var6.zo, var6.getZ());
               if (var4 == 2 || var4 == 1) {
                  double var15 = Mth.lerp(var3, var2.xo, var2.getX());
                  double var17 = Mth.lerp(var3, var2.yo, var2.getY());
                  double var19 = Mth.lerp(var3, var2.zo, var2.getZ());
                  double var21 = var9 - var15;
                  double var23 = var13 - var19;
                  double var25 = Math.sqrt(var21 * var21 + var23 * var23);
                  if (!(var25 < 0.05)) {
                     var21 /= var25;
                     var23 /= var25;
                     boolean var27 = var4 == 2;
                     double var28 = (var17 + var11) * 0.5 + (var27 ? 1.24 : 1.38);
                     Vec3 var30 = new Vec3((var15 + var9) * 0.5, var28, (var19 + var13) * 0.5);
                     int var31 = BoryaPetClient.getLockedCameraSideSign();
                     if (var31 == 0) {
                        double var32 = var27 ? 2.15 : 2.28;
                        double var34 = var27 ? 0.58 : 0.48;
                        Vec3 var36 = var30.add(-var23 * var32 - var21 * var34, 0.22, var21 * var32 - var23 * var34);
                        Vec3 var37 = var30.add(var23 * var32 - var21 * var34, 0.22, -var21 * var32 - var23 * var34);
                        double var38 = clipCameraTarget(var1, var2, var30, var36).distanceToSqr(var30);
                        double var40 = clipCameraTarget(var1, var2, var30, var37).distanceToSqr(var30);
                        int var42 = var27 ? (var38 >= var40 ? 1 : -1) : (var38 >= var40 * 0.8 ? 1 : -1);
                        var31 = BoryaPetClient.getOrLockCameraSideSign(var42);
                     }

                     float var64 = BoryaPetClient.getLocalElapsedSec();
                     float var33 = 1.0F;
                     if (var27) {
                        var33 = 1.0F - 0.1F * BoryaPetClient.smoothstep((var64 - 0.55F) / 0.85F) * (1.0F - BoryaPetClient.smoothstep((var64 - 3.25F) / 0.7F));
                     }

                     double var65 = (var27 ? 2.15 : 2.28) * var33;
                     double var66 = (var27 ? 0.58 : 0.48) * var33;
                     double var67 = -var23 * var31;
                     double var68 = var21 * var31;
                     Vec3 var69 = var30.add(var67 * var65 - var21 * var66, var27 ? 0.2 : 0.24, var68 * var65 - var23 * var66);
                     Vec3 var43 = clipCameraTarget(var1, var2, var30, var69);
                     double var44 = Mth.lerp(var5, var8.x, var43.x);
                     double var46 = Mth.lerp(var5, var8.y, var43.y);
                     double var48 = Mth.lerp(var5, var8.z, var43.z);
                     double var50 = var30.x - var44;
                     double var52 = var30.y - var46;
                     double var54 = var30.z - var48;
                     double var56 = Math.sqrt(var50 * var50 + var54 * var54);
                     if (var56 > 0.05) {
                        float var58 = (float)(Mth.atan2(var54, var50) * (180.0 / Math.PI)) - 90.0F;
                        float var59 = Mth.clamp((float)(-(Mth.atan2(var52, var56) * (180.0 / Math.PI))), -25.0F, 30.0F);
                        float var60 = Mth.rotLerp(var5, var7.yRot(), var58);
                        float var61 = Mth.lerp(var5, var7.xRot(), var59);
                        if (var5 > 0.08F) {
                           this.detached = true;
                        }

                        this.setPosition(var44, var46, var48);
                        this.setRotation(var60, var61);
                     }
                  }
               }
            }
         }
      }
   }
}
