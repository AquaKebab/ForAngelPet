package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PlayerModel.class, priority = 1050, remap = false)
public abstract class PlayerPetThirdPersonMixin {
   private static final float[] P_HF_RARM_X = new float[]{0.0F, 0.0F, 0.42F, -2.42F, 0.72F, -2.62F, 0.95F, -2.18F, 1.12F, -2.32F, 1.5F, -2.18F, 2.7F, 0.0F};
   private static final float[] P_HF_RARM_Y = new float[]{0.0F, 0.0F, 0.42F, 0.14F, 0.72F, 0.18F, 0.95F, 0.0F, 1.12F, 0.04F, 1.5F, 0.0F, 2.7F, 0.0F};
   private static final float[] P_HF_RARM_Z = new float[]{0.0F, 0.0F, 0.42F, 0.18F, 0.72F, 0.22F, 0.95F, 0.0F, 1.12F, 0.06F, 1.5F, 0.0F, 2.7F, 0.0F};
   private static final float[] P_HF_LARM_X = new float[]{0.0F, 0.0F, 0.42F, -0.22F, 0.72F, -0.28F, 0.95F, 0.22F, 1.5F, 0.08F, 2.7F, 0.0F};
   private static final float[] P_HF_BODY_Y = new float[]{0.0F, 0.0F, 0.42F, 0.16F, 0.72F, 0.22F, 0.95F, -0.1F, 1.12F, -0.02F, 1.5F, -0.06F, 2.7F, 0.0F};
   private static final float[] P_HF_YDROP = new float[]{0.0F, 0.0F, 0.42F, 0.45F, 0.72F, 0.7F, 0.95F, -0.35F, 1.25F, 0.15F, 2.7F, 0.0F};
   private static final float[] P_HUG_LEAN_Z = new float[]{0.0F, 0.0F, 0.52F, 0.0F, 1.08F, -1.15F, 3.25F, -1.15F, 3.82F, 0.0F, 4.3F, 0.0F};
   private static final float[] P_HUG_ARM_X = new float[]{0.0F, 0.0F, 0.52F, -1.24F, 1.08F, -1.54F, 3.25F, -1.52F, 3.82F, -1.0F, 4.3F, 0.0F};
   private static final float[] P_HUG_RARM_Y = new float[]{0.0F, 0.0F, 0.52F, 0.42F, 1.08F, -0.24F, 3.25F, -0.24F, 3.82F, 0.22F, 4.3F, 0.0F};
   private static final float[] P_HUG_RARM_Z = new float[]{0.0F, 0.0F, 0.52F, 0.4F, 1.08F, -0.06F, 3.25F, -0.05F, 3.82F, 0.22F, 4.3F, 0.0F};
   private static final float[] P_HUG_BODY_X = new float[]{0.0F, 0.0F, 0.52F, 0.02F, 1.08F, 0.1F, 3.25F, 0.1F, 3.82F, 0.02F, 4.3F, 0.0F};
   private static final float[] P_HUG_HEAD_X = new float[]{0.0F, 0.0F, 0.52F, 0.03F, 1.08F, 0.16F, 3.25F, 0.15F, 3.82F, 0.02F, 4.3F, 0.0F};
   private static final float[] P_HUG_HEAD_Y = new float[]{0.0F, 0.0F, 0.52F, 0.0F, 1.08F, 0.28F, 3.25F, 0.26F, 3.82F, 0.0F, 4.3F, 0.0F};
   private static final float[] P_HUG_HEAD_Z = new float[]{0.0F, 0.0F, 0.52F, 0.02F, 1.08F, 0.18F, 3.25F, 0.16F, 3.82F, 0.0F, 4.3F, 0.0F};

   private static void syncOuter(PlayerModel<?> var0) {
      var0.hat.copyFrom(var0.head);
      var0.jacket.copyFrom(var0.body);
      var0.leftSleeve.copyFrom(var0.leftArm);
      var0.rightSleeve.copyFrom(var0.rightArm);
      var0.leftPants.copyFrom(var0.leftLeg);
      var0.rightPants.copyFrom(var0.rightLeg);
   }

   private static void attachShoulders(PlayerModel<?> var0, float var1) {
      float var2 = Mth.cos(var1);
      float var3 = Mth.sin(var1);
      var0.rightArm.x = -5.0F * var2;
      var0.rightArm.z = 5.0F * var3;
      var0.leftArm.x = 5.0F * var2;
      var0.leftArm.z = -5.0F * var3;
   }

   @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$animateThirdPersonPetArm(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (BoryaPetClient.hasAnyActiveScene() && var1 instanceof AbstractClientPlayer var8) {
         try {
            this.boryaaddon$applyThirdPersonPetArm(var8, (PlayerModel<?>)this);
         } catch (Throwable var10) {
         }
      }
   }

   private void boryaaddon$applyThirdPersonPetArm(AbstractClientPlayer var1, PlayerModel<?> var2) {
      if (BoryaPetClient.isRenderingFirstPersonHand()) {
         var2.rightArm.z = 0.0F;
         var2.rightSleeve.z = 0.0F;
      } else {
         int var3 = BoryaPetClient.getSocialSceneTypeForPlayer(var1.getUUID());
         if (var3 == 1) {
            float var27 = BoryaPetClient.getSocialWeightForPlayer(var1.getUUID());
            float var30 = BoryaPetClient.getSocialElapsedSecForPlayer(var1.getUUID());
            var2.head.visible = true;
            float var33 = BoryaPetClient.sampleTrack(var30, P_HF_YDROP) * var27;
            float var36 = BoryaPetClient.sampleTrack(var30, P_HF_BODY_Y);
            float var38 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_X);
            float var40 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_Y);
            float var42 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_Z);
            float var44 = BoryaPetClient.sampleTrack(var30, P_HF_LARM_X);
            var2.head.y += var33;
            var2.body.y += var33;
            var2.rightArm.y += var33;
            var2.leftArm.y += var33;
            if (var33 > 0.0F) {
               var2.leftLeg.y += var33 * 0.55F;
               var2.rightLeg.y += var33 * 0.55F;
            }

            var2.head.z = 0.0F;
            var2.body.z = 0.0F;
            var2.body.yRot = Mth.lerp(var27, var2.body.yRot, var36);
            var2.body.zRot = 0.0F;
            attachShoulders(var2, var2.body.yRot);
            var2.rightArm.xRot = Mth.lerp(var27, var2.rightArm.xRot, var38);
            var2.rightArm.yRot = Mth.lerp(var27, var2.rightArm.yRot, var40 + var2.body.yRot * 0.5F);
            var2.rightArm.zRot = Mth.lerp(var27, var2.rightArm.zRot, var42);
            var2.leftArm.xRot = Mth.lerp(var27, var2.leftArm.xRot, var44);
            var2.leftArm.yRot = Mth.lerp(var27, var2.leftArm.yRot, var2.body.yRot);
            var2.leftArm.zRot = Mth.lerp(var27, var2.leftArm.zRot, -0.12F);
            var2.head.xRot = Mth.lerp(var27, var2.head.xRot, -0.04F);
            var2.head.yRot = Mth.lerp(var27, var2.head.yRot, 0.0F);
            var2.head.zRot = Mth.lerp(var27, var2.head.zRot, -var36 * 0.22F);
            syncOuter(var2);
         } else if (var3 == 2) {
            float var26 = BoryaPetClient.getSocialWeightForPlayer(var1.getUUID());
            float var29 = BoryaPetClient.getSocialElapsedSecForPlayer(var1.getUUID());
            var2.head.visible = true;
            float var32 = BoryaPetClient.smoothstep((var29 - 1.05F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var29 - 3.15F) / 0.3F));
            float var35 = 0.0F;
            if (var29 > 1.4F && var29 < 2.95F) {
               var35 = Math.max(0.0F, Mth.sin((var29 - 1.4F) * 4.2F)) * 0.11F * var32;
            }

            float var37 = Mth.sin(var29 * 3.0F) * 0.025F * var32;
            float var39 = BoryaPetClient.sampleTrack(var29, P_HUG_LEAN_Z) * var26;
            float var41 = BoryaPetClient.sampleTrack(var29, P_HUG_ARM_X) + var37;
            float var43 = BoryaPetClient.sampleTrack(var29, P_HUG_RARM_Y);
            float var46 = BoryaPetClient.sampleTrack(var29, P_HUG_RARM_Z);
            float var47 = BoryaPetClient.sampleTrack(var29, P_HUG_BODY_X);
            float var49 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_X);
            float var15 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_Y);
            float var50 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_Z) + Mth.sin(var29 * 2.4F) * 0.03F * var32;
            var2.head.z = var39;
            var2.body.z = var39;
            var2.rightArm.x = -5.0F;
            var2.rightArm.z = var39;
            var2.leftArm.x = 5.0F;
            var2.leftArm.z = var39;
            var2.body.xRot = Mth.lerp(var26, var2.body.xRot, var47);
            var2.body.yRot = Mth.lerp(var26, var2.body.yRot, 0.0F);
            var2.body.zRot = 0.0F;
            float var17 = var39 + 12.0F * Mth.sin(var47) * var26;
            var2.leftLeg.z = Mth.lerp(var26, var2.leftLeg.z, var17);
            var2.rightLeg.z = Mth.lerp(var26, var2.rightLeg.z, var17);
            var2.leftLeg.xRot = Mth.lerp(var26, var2.leftLeg.xRot, -0.04F);
            var2.rightLeg.xRot = Mth.lerp(var26, var2.rightLeg.xRot, 0.04F);
            var2.rightArm.xRot = Mth.lerp(var26, var2.rightArm.xRot, var41 + var35 * 0.45F);
            var2.rightArm.yRot = Mth.lerp(var26, var2.rightArm.yRot, var43 - var35 * 0.65F);
            var2.rightArm.zRot = Mth.lerp(var26, var2.rightArm.zRot, var46);
            var2.leftArm.xRot = Mth.lerp(var26, var2.leftArm.xRot, var41);
            var2.leftArm.yRot = Mth.lerp(var26, var2.leftArm.yRot, -var43);
            var2.leftArm.zRot = Mth.lerp(var26, var2.leftArm.zRot, -var46);
            var2.head.xRot = Mth.lerp(var26, var2.head.xRot, var49);
            var2.head.yRot = Mth.lerp(var26, var2.head.yRot, var15);
            var2.head.zRot = Mth.lerp(var26, var2.head.zRot, var50);
            syncOuter(var2);
         } else if (BoryaPetClient.isPlayerPetting(var1.getUUID())) {
            Entity var25 = BoryaPetClient.getPetTargetEntityForPlayer(var1.getUUID());
            float var28 = var25 != null ? BoryaPetClient.getInteractivePress(var25.getId()) : 0.0F;
            if (var28 > 0.02F) {
               float var31 = BoryaPetClient.getInteractiveHandX(var25.getId());
               float var34 = BoryaPetClient.getInteractiveHandY(var25.getId());
               var2.rightArm.xRot = Mth.lerp(var28, var2.rightArm.xRot, -1.52F + var34 * 0.22F);
               var2.rightArm.yRot = Mth.lerp(var28, var2.rightArm.yRot, -0.18F - var31 * 0.28F);
               var2.rightArm.zRot = Mth.lerp(var28, var2.rightArm.zRot, -0.05F + var31 * 0.12F);
               syncOuter(var2);
            }
         } else {
            float var4 = BoryaPetClient.getSitProgressForPlayer(var1.getUUID());
            if (var4 <= 0.002F) {
               var2.head.z = 0.0F;
               var2.head.zRot = 0.0F;
               var2.hat.z = 0.0F;
               var2.hat.zRot = 0.0F;
               var2.body.z = 0.0F;
               var2.body.zRot = 0.0F;
               var2.jacket.z = 0.0F;
               var2.jacket.zRot = 0.0F;
            } else {
               var2.head.visible = true;
               float var5 = BoryaPetClient.getHandProgressForPlayer(var1.getUUID());
               float var6 = BoryaPetClient.getStrokeCycleForPlayer(var1.getUUID());
               float var7 = Mth.sin(var6);
               float var8 = Math.max(0.0F, -Mth.cos(var6));
               var2.body.xRot = Mth.lerp(var4, var2.body.xRot, 0.28F);
               var2.body.y = Mth.lerp(var4, var2.body.y, 1.8F);
               var2.body.z = 0.0F;
               var2.head.y = Mth.lerp(var4, var2.head.y, 2.0F);
               var2.head.z = 0.0F;
               var2.rightArm.y = Mth.lerp(var4, var2.rightArm.y, 3.6F);
               var2.leftArm.y = Mth.lerp(var4, var2.leftArm.y, 3.6F);
               var2.rightArm.z = 0.0F;
               var2.leftArm.z = 0.0F;
               var2.leftLeg.z = Mth.lerp(var4, var2.leftLeg.z, 3.3F);
               var2.rightLeg.z = Mth.lerp(var4, var2.rightLeg.z, 3.3F);
               var2.leftLeg.y = Mth.lerp(var4, var2.leftLeg.y, 12.2F);
               var2.rightLeg.y = Mth.lerp(var4, var2.rightLeg.y, 12.2F);
               var2.leftLeg.xRot = Mth.lerp(var4, var2.leftLeg.xRot, -0.06F);
               var2.rightLeg.xRot = Mth.lerp(var4, var2.rightLeg.xRot, 0.06F);
               var2.leftArm.xRot = Mth.lerp(var4, var2.leftArm.xRot, 0.16F);
               var2.leftArm.yRot = Mth.lerp(var4, var2.leftArm.yRot, 0.0F);
               var2.leftArm.zRot = Mth.lerp(var4, var2.leftArm.zRot, -0.08F);
               float var9 = -1.42F;
               float var10 = 0.4F;
               Entity var11 = BoryaPetClient.getPetTargetEntityForPlayer(var1.getUUID());
               if (var11 != null && var11.isAlive()) {
                  double var12 = var1.getY() + 1.28;
                  double var14 = var11.getY() + 1.34;
                  double var16 = var11.getX() - var1.getX();
                  double var18 = var11.getZ() - var1.getZ();
                  double var20 = Math.max(0.45, Math.sqrt(var16 * var16 + var18 * var18) - 0.14);
                  double var22 = var14 - var12;
                  float var24 = (float)Math.atan2(var22, var20);
                  var9 = Mth.clamp((float) (-Math.PI / 2) - var24, -1.62F, -1.18F);
                  var10 = Mth.clamp((float)(-Math.atan2(var11.getY() + 1.08 - (var1.getY() + 1.5), var20)), 0.18F, 0.62F);
               }

               float var45 = var9 - 0.11F * var7 - 0.05F * var8;
               float var13 = -0.24F + 0.06F * Mth.cos(var6);
               float var48 = -0.04F + 0.03F * var7;
               var2.rightArm.xRot = Mth.lerp(var5, var2.rightArm.xRot, var45);
               var2.rightArm.yRot = Mth.lerp(var5, var2.rightArm.yRot, var13);
               var2.rightArm.zRot = Mth.lerp(var5, var2.rightArm.zRot, var48);
               var2.head.xRot = Mth.lerp(var4, var2.head.xRot, var10);
               var2.head.yRot = Mth.lerp(var4, var2.head.yRot, 0.0F);
               var2.head.zRot = Mth.lerp(var4, var2.head.zRot, -0.05F * var5);
               syncOuter(var2);
            }
         }
      }
   }
}
