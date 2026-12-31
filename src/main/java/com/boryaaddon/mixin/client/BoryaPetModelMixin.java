package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.client.BoryaAnimContinuityClient;
import com.boryaaddon.client.BoryaEmoteClient;
import com.boryaaddon.client.BoryaModCompatClient;
import com.boryaaddon.client.BoryaPetClient;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel", priority = 1150, remap = false)
public abstract class BoryaPetModelMixin {
   private static final float[] B_HF_LARM_X = new float[]{0.0F, 0.0F, 0.42F, -2.42F, 0.72F, -2.62F, 0.95F, -2.18F, 1.12F, -2.32F, 1.5F, -2.18F, 2.7F, 0.0F};
   private static final float[] B_HF_LARM_Y = new float[]{0.0F, 0.0F, 0.42F, -0.14F, 0.72F, -0.18F, 0.95F, 0.0F, 1.12F, -0.04F, 1.5F, 0.0F, 2.7F, 0.0F};
   private static final float[] B_HF_LARM_Z = new float[]{0.0F, 0.0F, 0.42F, -0.18F, 0.72F, -0.22F, 0.95F, 0.0F, 1.12F, -0.06F, 1.5F, 0.0F, 2.7F, 0.0F};
   private static final float[] B_HF_RARM_X = new float[]{0.0F, 0.0F, 0.42F, -0.24F, 0.72F, -0.32F, 0.95F, 0.26F, 1.5F, 0.08F, 2.7F, 0.0F};
   private static final float[] B_HF_BODY_Y = new float[]{0.0F, 0.0F, 0.42F, -0.16F, 0.72F, -0.22F, 0.95F, 0.1F, 1.12F, 0.02F, 1.5F, 0.06F, 2.7F, 0.0F};
   private static final float[] B_HF_YDROP = new float[]{0.0F, 0.0F, 0.42F, 0.55F, 0.72F, 0.95F, 0.95F, -0.85F, 1.18F, -0.2F, 1.5F, 0.15F, 2.7F, 0.0F};
   private static final float[] B_HF_HEAD_X = new float[]{0.0F, 0.0F, 0.42F, -0.1F, 0.95F, -0.04F, 1.35F, 0.1F, 1.8F, -0.05F, 2.7F, 0.0F};
   private static final float[] B_HUG_LEAN_Z = new float[]{0.0F, 0.0F, 0.52F, 0.0F, 1.08F, -1.15F, 3.25F, -1.15F, 3.82F, 0.0F, 4.3F, 0.0F};
   private static final float[] B_HUG_ARM_X = new float[]{0.0F, 0.0F, 0.52F, -1.18F, 1.08F, -1.26F, 3.25F, -1.24F, 3.82F, -0.92F, 4.3F, 0.0F};
   private static final float[] B_HUG_RARM_Y = new float[]{0.0F, 0.0F, 0.52F, 0.44F, 1.08F, -0.24F, 3.25F, -0.24F, 3.82F, 0.24F, 4.3F, 0.0F};
   private static final float[] B_HUG_RARM_Z = new float[]{0.0F, 0.0F, 0.52F, 0.42F, 1.08F, -0.05F, 3.25F, -0.04F, 3.82F, 0.24F, 4.3F, 0.0F};
   private static final float[] B_HUG_BODY_X = new float[]{0.0F, 0.0F, 0.52F, 0.02F, 1.08F, 0.1F, 3.25F, 0.1F, 3.82F, 0.02F, 4.3F, 0.0F};
   private static final float[] B_HUG_HEAD_X = new float[]{0.0F, 0.0F, 0.52F, -0.03F, 1.08F, 0.16F, 3.25F, 0.15F, 3.82F, -0.02F, 4.3F, 0.0F};
   private static final float[] B_HUG_HEAD_Y = new float[]{0.0F, 0.0F, 0.52F, 0.0F, 1.08F, 0.28F, 3.25F, 0.26F, 3.82F, 0.0F, 4.3F, 0.0F};
   private static final float[] B_HUG_HEAD_Z = new float[]{0.0F, 0.0F, 0.52F, 0.02F, 1.08F, 0.2F, 3.25F, 0.18F, 3.82F, 0.0F, 4.3F, 0.0F};
   private static final float[] B_CARE_YDROP = new float[]{0.0F, 0.0F, 0.35F, 0.65F, 0.8F, -0.35F, 1.3F, -0.5F, 1.75F, 0.25F, 2.25F, -0.15F, 2.8F, 0.0F};
   private static final float[] B_CARE_BODY_X = new float[]{0.0F, 0.0F, 0.45F, 0.16F, 1.3F, 0.12F, 1.85F, 0.05F, 2.8F, 0.0F};
   private static final float[] B_CARE_RARM_X = new float[]{0.0F, 0.0F, 0.48F, -1.35F, 1.3F, -1.52F, 1.75F, -1.28F, 2.2F, -0.95F, 2.8F, 0.0F};
   private static final float[] B_CARE_LARM_X = new float[]{0.0F, 0.0F, 0.48F, -1.18F, 1.3F, -1.34F, 1.75F, -1.14F, 2.2F, -0.82F, 2.8F, 0.0F};
   private static final float[] B_CARE_HEAD_X = new float[]{0.0F, 0.0F, 0.45F, -0.06F, 1.15F, -0.08F, 1.45F, 0.2F, 1.8F, -0.04F, 2.8F, 0.0F};
   private static final float[] B_CARE_HEAD_Z = new float[]{0.0F, 0.0F, 0.55F, 0.16F, 1.35F, -0.12F, 2.05F, 0.1F, 2.8F, 0.0F};

   private static void syncAllOuter(PlayerModel<?> var0) {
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

   private static void applyClimbingAnim(PlayerModel<?> var0, WalkerEntity var1) {
      float var2 = (float)(var1.getY() * 4.5);
      float var3 = Mth.sin(var2);
      float var4 = 0.1F;
      var0.body.xRot = var4;
      var0.body.yRot = var3 * 0.07F;
      var0.body.zRot = -var3 * 0.03F;
      attachShoulders(var0, var0.body.yRot);
      if (!var1.swinging && !var1.isUsingItem()) {
         var0.leftArm.xRot = -1.62F + var3 * 0.56F;
         var0.rightArm.xRot = -1.62F - var3 * 0.56F;
         var0.leftArm.yRot = 0.08F;
         var0.rightArm.yRot = -0.08F;
         var0.leftArm.zRot = -0.06F;
         var0.rightArm.zRot = 0.06F;
      }

      var0.leftLeg.xRot = -0.34F - var3 * 0.52F;
      var0.rightLeg.xRot = -0.34F + var3 * 0.52F;
      var0.leftLeg.yRot = -0.05F;
      var0.rightLeg.yRot = 0.05F;
      var0.leftLeg.zRot = 0.0F;
      var0.rightLeg.zRot = 0.0F;
      var0.head.xRot = Mth.clamp(var0.head.xRot - 0.14F, -0.75F, 0.55F);
   }

   private static void applyTaczTwoHandedPose(PlayerModel<?> var0, WalkerEntity var1, float var2) {
      ItemStack var3 = var1.getMainHandItem();
      boolean var4 = BoryaTaczCompatHelper.isHeavyHipGun(var3);
      float var5 = Mth.clamp(var0.head.xRot, -0.7F, 0.7F);
      float var6 = Mth.clamp(var0.head.yRot, -0.6F, 0.6F);
      float var7 = Mth.sin(var2 * 0.08F) * 0.015F;
      float var8 = var1.swinging ? -0.1F * Mth.sin(var1.attackAnim * (float) Math.PI) : 0.0F;
      float var9 = BoryaEmoteClient.getActiveEmoteProgress(var1.getId(), 27);
      if (var9 >= 0.0F) {
         var0.body.yRot = -0.16F;
         var0.body.xRot = 0.05F;
         attachShoulders(var0, var0.body.yRot);
         float var10 = var9 < 0.3F ? var9 / 0.3F : (var9 < 0.8F ? 1.0F : 1.0F - (var9 - 0.8F) / 0.2F);
         var0.rightArm.xRot = Mth.lerp(var10, var4 ? -0.92F : -1.46F, -1.12F) + var5 * 0.35F;
         var0.rightArm.yRot = Mth.lerp(var10, -0.12F, -0.3F);
         var0.rightArm.zRot = Mth.lerp(var10, 0.04F, -0.26F);
         if (var9 < 0.32F) {
            float var11 = var9 / 0.32F;
            var0.leftArm.xRot = Mth.lerp(var11, -1.32F, -0.34F);
            var0.leftArm.yRot = Mth.lerp(var11, 0.54F, 0.14F);
            var0.leftArm.zRot = Mth.lerp(var11, -0.06F, -0.18F);
         } else if (var9 < 0.72F) {
            float var13 = (var9 - 0.32F) / 0.4F;
            float var12 = var13 > 0.75F ? Mth.sin((var13 - 0.75F) / 0.25F * (float) Math.PI) * 0.14F : 0.0F;
            var0.leftArm.xRot = Mth.lerp(var13, -0.34F, -1.28F) - var12;
            var0.leftArm.yRot = Mth.lerp(var13, 0.14F, 0.66F);
            var0.leftArm.zRot = Mth.lerp(var13, -0.18F, -0.04F);
         } else {
            float var14 = (var9 - 0.72F) / 0.28F;
            float var15 = Mth.sin(var14 * (float) Math.PI) * 0.18F;
            var0.leftArm.xRot = -1.34F - var15;
            var0.leftArm.yRot = Mth.lerp(var14, 0.66F, var4 ? 0.46F : 0.56F);
            var0.leftArm.zRot = -0.06F;
         }

         var0.head.xRot = Mth.clamp(var0.head.xRot + 0.16F * var10, -0.55F, 0.65F);
      } else {
         if (var4) {
            var0.body.xRot = -0.04F;
            var0.body.yRot = -0.12F + var6 * 0.16F;
            attachShoulders(var0, var0.body.yRot);
            var0.rightArm.xRot = -0.96F + var5 * 0.55F + var7 + var8;
            var0.rightArm.yRot = -0.16F + var6 * 0.65F;
            var0.rightArm.zRot = 0.08F;
            var0.leftArm.xRot = -1.22F + var5 * 0.55F + var7 + var8 * 0.7F;
            var0.leftArm.yRot = 0.48F + var6 * 0.62F;
            var0.leftArm.zRot = -0.06F;
         } else {
            var0.body.xRot = 0.02F;
            var0.body.yRot = -0.14F + var6 * 0.18F;
            attachShoulders(var0, var0.body.yRot);
            var0.rightArm.xRot = -1.48F + var5 * 0.9F + var7 + var8;
            var0.rightArm.yRot = -0.1F + var6 * 0.84F;
            var0.rightArm.zRot = 0.04F;
            var0.leftArm.xRot = -1.38F + var5 * 0.86F + var7 + var8 * 0.85F;
            var0.leftArm.yRot = 0.56F + var6 * 0.78F;
            var0.leftArm.zRot = -0.08F;
         }
      }
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$animatePetSitting(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null) {
         PlayerModel var8 = (PlayerModel)this;

         try {
            this.boryaaddon$computeCustomPose(var8, var1, var2, var3, var4);
            BoryaAnimContinuityClient.smoothFinalPose(var8, var1, var3, var4);
         } catch (Throwable var13) {
         } finally {
            BoryaModCompatClient.afterBoryaModelSetupAnim(var8);
         }
      }
   }

   private void boryaaddon$computeCustomPose(PlayerModel<?> var1, WalkerEntity var2, float var3, float var4, float var5) {
      var1.head.z = 0.0F;
      var1.hat.z = 0.0F;
      var1.body.z = 0.0F;
      var1.jacket.z = 0.0F;
      var1.body.zRot = 0.0F;
      var1.jacket.zRot = 0.0F;
      if (!var2.isFallFlying()) {
         boolean var6 = BoryaPetClient.hasAnyActiveScene();
         float var7 = var6 ? BoryaPetClient.getSitProgress(var2.getId()) : 0.0F;
         if (var7 <= 0.001F) {
            var1.head.zRot = 0.0F;
            var1.hat.zRot = 0.0F;
            var1.leftLeg.x = 1.9F;
            var1.rightLeg.x = -1.9F;
            var1.leftLeg.zRot = 0.0F;
            var1.rightLeg.zRot = 0.0F;
            var1.leftPants.x = 1.9F;
            var1.rightPants.x = -1.9F;
            var1.leftPants.zRot = 0.0F;
            var1.rightPants.zRot = 0.0F;
            if (!var2.swinging) {
               var1.rightArm.x = -5.0F;
               var1.rightArm.z = 0.0F;
               var1.leftArm.x = 5.0F;
               var1.leftArm.z = 0.0F;
               var1.rightSleeve.x = -5.0F;
               var1.rightSleeve.z = 0.0F;
               var1.leftSleeve.x = 5.0F;
               var1.leftSleeve.z = 0.0F;
            }

            if (var2.isPassenger()) {
               var1.head.xRot = Mth.clamp(var1.head.xRot, -0.35F, 0.22F);
               var1.hat.copyFrom(var1.head);
               var1.leftLeg.xRot = -1.41F;
               var1.rightLeg.xRot = -1.41F;
               var1.leftLeg.yRot = -0.14F;
               var1.rightLeg.yRot = 0.14F;
               var1.leftLeg.zRot = 0.0F;
               var1.rightLeg.zRot = 0.0F;
               if (!var2.isUsingItem()) {
                  var1.leftArm.xRot = -0.58F;
                  var1.rightArm.xRot = -0.58F;
                  var1.leftArm.yRot = 0.16F;
                  var1.rightArm.yRot = -0.16F;
                  var1.leftArm.zRot = 0.04F;
                  var1.rightArm.zRot = -0.04F;
                  var1.leftSleeve.copyFrom(var1.leftArm);
                  var1.rightSleeve.copyFrom(var1.rightArm);
               }

               var1.leftPants.copyFrom(var1.leftLeg);
               var1.rightPants.copyFrom(var1.rightLeg);
               BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
            } else if (!var6) {
               if (!var2.onGround() && var2.onClimbable()) {
                  applyClimbingAnim(var1, var2);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               } else if (BoryaTaczCompatHelper.isGun(var2.getMainHandItem())) {
                  applyTaczTwoHandedPose(var1, var2, var5);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, 0.0F);
               } else {
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               }
            } else {
               int var26 = BoryaPetClient.getSocialSceneTypeForBorya(var2.getId());
               if (var26 == 1) {
                  float var30 = BoryaPetClient.getSocialWeightForBorya(var2.getId());
                  float var34 = BoryaPetClient.getSocialElapsedSecForBorya(var2.getId());
                  float var38 = BoryaPetClient.sampleTrack(var34, B_HF_YDROP) * var30;
                  float var42 = BoryaPetClient.sampleTrack(var34, B_HF_BODY_Y);
                  float var46 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_X);
                  float var50 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_Y);
                  float var54 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_Z);
                  float var58 = BoryaPetClient.sampleTrack(var34, B_HF_RARM_X);
                  float var62 = BoryaPetClient.sampleTrack(var34, B_HF_HEAD_X);
                  var1.head.y += var38;
                  var1.body.y += var38;
                  var1.leftArm.y += var38;
                  var1.rightArm.y += var38;
                  if (var38 > 0.0F) {
                     var1.leftLeg.y += var38 * 0.55F;
                     var1.rightLeg.y += var38 * 0.55F;
                  } else {
                     var1.leftLeg.y += var38 * 0.85F;
                     var1.rightLeg.y += var38 * 0.85F;
                     float var66 = Mth.clamp(-var38 * 0.2F, 0.0F, 0.3F);
                     var1.leftLeg.xRot = Mth.lerp(var30, var1.leftLeg.xRot, var66);
                     var1.rightLeg.xRot = Mth.lerp(var30, var1.rightLeg.xRot, -var66 * 0.65F);
                  }

                  var1.body.yRot = Mth.lerp(var30, var1.body.yRot, var42);
                  attachShoulders(var1, var1.body.yRot);
                  var1.leftArm.xRot = Mth.lerp(var30, var1.leftArm.xRot, var46);
                  var1.leftArm.yRot = Mth.lerp(var30, var1.leftArm.yRot, var50 + var1.body.yRot * 0.5F);
                  var1.leftArm.zRot = Mth.lerp(var30, var1.leftArm.zRot, var54);
                  var1.rightArm.xRot = Mth.lerp(var30, var1.rightArm.xRot, var58);
                  var1.rightArm.yRot = Mth.lerp(var30, var1.rightArm.yRot, var1.body.yRot);
                  var1.rightArm.zRot = Mth.lerp(var30, var1.rightArm.zRot, 0.14F);
                  var1.head.xRot = Mth.lerp(var30, var1.head.xRot, var62);
                  var1.head.yRot = Mth.lerp(var30, var1.head.yRot, 0.0F);
                  var1.head.zRot = Mth.lerp(var30, var1.head.zRot, -var42 * 0.22F);
                  syncAllOuter(var1);
               } else if (var26 == 2) {
                  float var29 = BoryaPetClient.getSocialWeightForBorya(var2.getId());
                  float var33 = BoryaPetClient.getSocialElapsedSecForBorya(var2.getId());
                  float var37 = BoryaPetClient.smoothstep((var33 - 1.05F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var33 - 3.15F) / 0.3F));
                  float var41 = Mth.sin(var33 * 3.8F) * 0.03F * var37;
                  float var45 = BoryaPetClient.sampleTrack(var33, B_HUG_LEAN_Z) * var29;
                  float var49 = BoryaPetClient.sampleTrack(var33, B_HUG_ARM_X) + var41;
                  float var53 = BoryaPetClient.sampleTrack(var33, B_HUG_RARM_Y) - var41 * 0.6F;
                  float var57 = BoryaPetClient.sampleTrack(var33, B_HUG_RARM_Z);
                  float var61 = BoryaPetClient.sampleTrack(var33, B_HUG_BODY_X);
                  float var65 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_X);
                  float var68 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_Y);
                  float var70 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_Z) - Mth.sin(var33 * 2.4F) * 0.03F * var37;
                  var1.head.z = var45;
                  var1.body.z = var45;
                  var1.rightArm.x = -5.0F;
                  var1.rightArm.z = var45;
                  var1.leftArm.x = 5.0F;
                  var1.leftArm.z = var45;
                  var1.body.xRot = Mth.lerp(var29, var1.body.xRot, var61);
                  var1.body.yRot = Mth.lerp(var29, var1.body.yRot, 0.0F);
                  var1.body.zRot = 0.0F;
                  float var72 = var45 + 12.0F * Mth.sin(var61) * var29;
                  var1.leftLeg.z = Mth.lerp(var29, var1.leftLeg.z, var72);
                  var1.rightLeg.z = Mth.lerp(var29, var1.rightLeg.z, var72);
                  var1.leftLeg.xRot = Mth.lerp(var29, var1.leftLeg.xRot, -0.04F);
                  var1.rightLeg.xRot = Mth.lerp(var29, var1.rightLeg.xRot, 0.04F);
                  var1.rightArm.xRot = Mth.lerp(var29, var1.rightArm.xRot, var49);
                  var1.rightArm.yRot = Mth.lerp(var29, var1.rightArm.yRot, var53);
                  var1.rightArm.zRot = Mth.lerp(var29, var1.rightArm.zRot, var57);
                  var1.leftArm.xRot = Mth.lerp(var29, var1.leftArm.xRot, var49);
                  var1.leftArm.yRot = Mth.lerp(var29, var1.leftArm.yRot, -var53);
                  var1.leftArm.zRot = Mth.lerp(var29, var1.leftArm.zRot, -var57);
                  var1.head.xRot = Mth.lerp(var29, var1.head.xRot, var65);
                  var1.head.yRot = Mth.lerp(var29, var1.head.yRot, var68);
                  var1.head.zRot = Mth.lerp(var29, var1.head.zRot, var70);
                  syncAllOuter(var1);
               } else if (var26 == 4) {
                  float var28 = BoryaPetClient.getSocialWeightForBorya(var2.getId());
                  float var32 = BoryaPetClient.getSocialElapsedSecForBorya(var2.getId());
                  float var36 = BoryaPetClient.smoothstep((var32 - 0.45F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var32 - 2.15F) / 0.45F));
                  float var40 = Mth.sin(var32 * 5.2F) * 0.045F * var36;
                  float var44 = BoryaPetClient.sampleTrack(var32, B_CARE_YDROP) * var28;
                  float var48 = BoryaPetClient.sampleTrack(var32, B_CARE_BODY_X);
                  float var52 = BoryaPetClient.sampleTrack(var32, B_CARE_RARM_X) + var40;
                  float var56 = BoryaPetClient.sampleTrack(var32, B_CARE_LARM_X) - var40 * 0.7F;
                  float var60 = BoryaPetClient.sampleTrack(var32, B_CARE_HEAD_X);
                  float var64 = BoryaPetClient.sampleTrack(var32, B_CARE_HEAD_Z);
                  var1.head.y += var44;
                  var1.body.y += var44;
                  var1.leftArm.y += var44;
                  var1.rightArm.y += var44;
                  var1.leftLeg.y += var44 * 0.45F;
                  var1.rightLeg.y += var44 * 0.45F;
                  var1.body.xRot = Mth.lerp(var28, var1.body.xRot, var48);
                  var1.body.yRot = Mth.lerp(var28, var1.body.yRot, Mth.sin(var32 * 3.0F) * 0.05F * var36);
                  attachShoulders(var1, var1.body.yRot);
                  var1.rightArm.xRot = Mth.lerp(var28, var1.rightArm.xRot, var52);
                  var1.rightArm.yRot = Mth.lerp(var28, var1.rightArm.yRot, 0.34F * var36);
                  var1.rightArm.zRot = Mth.lerp(var28, var1.rightArm.zRot, -0.14F * var36);
                  var1.leftArm.xRot = Mth.lerp(var28, var1.leftArm.xRot, var56);
                  var1.leftArm.yRot = Mth.lerp(var28, var1.leftArm.yRot, -0.34F * var36);
                  var1.leftArm.zRot = Mth.lerp(var28, var1.leftArm.zRot, 0.14F * var36);
                  var1.head.xRot = Mth.lerp(var28, var1.head.xRot, var60);
                  var1.head.yRot = Mth.lerp(var28, var1.head.yRot, 0.0F);
                  var1.head.zRot = Mth.lerp(var28, var1.head.zRot, var64);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.65F * var36);
               } else if (BoryaPetClient.isLocalInteractiveOpenFor(var2.getId())) {
                  float var27 = BoryaPetClient.getInteractivePress(var2.getId());
                  float var31 = BoryaPetClient.getSpringHeadPitch(var2.getId());
                  float var35 = BoryaPetClient.getSpringHeadYaw(var2.getId());
                  float var39 = BoryaPetClient.getSpringHeadRoll(var2.getId());
                  float var43 = BoryaPetClient.getSpringHeadSquish(var2.getId());
                  float var47 = BoryaPetClient.getInteractiveRubEnergy(var2.getId());
                  var1.head.xRot = Mth.clamp(var1.head.xRot + var31, -0.72F, 0.62F);
                  var1.head.yRot = Mth.clamp(var1.head.yRot + var35, -0.82F, 0.82F);
                  var1.head.zRot = Mth.clamp(var39 + Mth.sin(var5 * 0.25F) * 0.014F * var47, -0.28F, 0.28F);
                  var1.head.y += var43;
                  float var51 = Mth.clamp(var35 * 0.18F, -0.1F, 0.1F);
                  var1.body.yRot = Mth.clamp(var1.body.yRot + var51, -0.18F, 0.18F);
                  var1.body.zRot = Mth.clamp(var39 * 0.16F, -0.06F, 0.06F);
                  var1.body.xRot = Mth.clamp(var1.body.xRot + var31 * 0.12F + var43 * 0.04F, -0.1F, 0.14F);
                  attachShoulders(var1, var1.body.yRot);
                  if (!var2.swinging && !var2.isUsingItem()) {
                     var1.leftArm.zRot *= 0.25F;
                     var1.rightArm.zRot *= 0.25F;
                  }

                  float var55 = BoryaPetClient.getSpringLeftArmX(var2.getId());
                  float var59 = BoryaPetClient.getSpringLeftArmY(var2.getId());
                  float var63 = BoryaPetClient.getSpringLeftArmZ(var2.getId());
                  float var67 = BoryaPetClient.getSpringRightArmX(var2.getId());
                  float var69 = BoryaPetClient.getSpringRightArmY(var2.getId());
                  float var71 = BoryaPetClient.getSpringRightArmZ(var2.getId());
                  float var73 = BoryaPetClient.getSpringLeftLegX(var2.getId());
                  float var23 = BoryaPetClient.getSpringLeftLegZ(var2.getId());
                  float var24 = BoryaPetClient.getSpringRightLegX(var2.getId());
                  float var25 = BoryaPetClient.getSpringRightLegZ(var2.getId());
                  var1.leftArm.xRot = Mth.clamp(var1.leftArm.xRot + var55, -1.18F, 0.35F);
                  var1.leftArm.yRot = Mth.clamp(var1.leftArm.yRot + var59 + var51 * 0.6F, -0.34F, 0.38F);
                  var1.leftArm.zRot = Mth.clamp(var1.leftArm.zRot + var63, -0.14F, 0.2F);
                  var1.rightArm.xRot = Mth.clamp(var1.rightArm.xRot + var67, -1.18F, 0.35F);
                  var1.rightArm.yRot = Mth.clamp(var1.rightArm.yRot + var69 + var51 * 0.6F, -0.38F, 0.34F);
                  var1.rightArm.zRot = Mth.clamp(var1.rightArm.zRot + var71, -0.2F, 0.14F);
                  var1.leftLeg.xRot = Mth.clamp(var1.leftLeg.xRot + var73, -0.52F, 0.32F);
                  var1.leftLeg.zRot = Mth.clamp(var1.leftLeg.zRot + var23, -0.1F, 0.1F);
                  var1.rightLeg.xRot = Mth.clamp(var1.rightLeg.xRot + var24, -0.52F, 0.32F);
                  var1.rightLeg.zRot = Mth.clamp(var1.rightLeg.zRot + var25, -0.1F, 0.1F);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, var27);
               } else if (!var2.onGround() && var2.onClimbable()) {
                  applyClimbingAnim(var1, var2);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               } else if (BoryaTaczCompatHelper.isGun(var2.getMainHandItem())) {
                  applyTaczTwoHandedPose(var1, var2, var5);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, 0.0F);
               } else {
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               }
            }
         } else {
            boolean var8 = BoryaPetClient.isLocalInteractiveOpenFor(var2.getId());
            float var9 = BoryaPetClient.getHandProgressForBorya(var2.getId());
            float var10 = BoryaPetClient.getStrokeWaveForBorya(var2.getId());
            float var11 = var8 ? BoryaPetClient.getInteractivePress(var2.getId()) : BoryaPetClient.getStrokePressForBorya(var2.getId());
            float var12 = var8 ? BoryaPetClient.getInteractiveRubEnergy(var2.getId()) : 0.0F;
            float var13 = 1.38F * var7;
            float var14 = Math.max(4.8F, 12.0F * Mth.cos(var13) + 2.0F * Mth.sin(var13));
            float var15 = Mth.clamp(12.0F - var14, 0.0F, 7.2F);
            float var16 = var8 ? BoryaPetClient.getSpringHeadSquish(var2.getId()) : 0.0F;
            float var17 = var8 ? var16 + 0.1F * var12 : 0.15F * var11;
            var1.head.y += var15 + var17;
            var1.body.y += var15 + (var8 ? var16 * 0.25F : 0.0F);
            var1.leftArm.y += var15 + 0.25F * var7;
            var1.rightArm.y += var15 + 0.25F * var7;
            var1.leftLeg.y += var15;
            var1.rightLeg.y += var15;
            var1.leftLeg.x = 1.9F + 0.45F * var7;
            var1.rightLeg.x = -1.9F - 0.45F * var7;
            var1.leftLeg.xRot = Mth.lerp(var7, var1.leftLeg.xRot, -var13);
            var1.rightLeg.xRot = Mth.lerp(var7, var1.rightLeg.xRot, -var13);
            var1.leftLeg.yRot = Mth.lerp(var7, var1.leftLeg.yRot, -0.45F);
            var1.rightLeg.yRot = Mth.lerp(var7, var1.rightLeg.yRot, 0.45F);
            var1.leftLeg.zRot = Mth.lerp(var7, var1.leftLeg.zRot, 0.0F);
            var1.rightLeg.zRot = Mth.lerp(var7, var1.rightLeg.zRot, 0.0F);
            float var18 = Mth.sin(var5 * (0.3F + 0.22F * var12)) * (0.012F + 0.018F * var12) * var7;
            var1.body.xRot = Mth.lerp(var7, var1.body.xRot, 0.04F + var18 + (var8 ? var16 * 0.08F : 0.0F));
            var1.leftArm.xRot = Mth.lerp(var7, var1.leftArm.xRot, -0.62F + 0.06F * var11);
            var1.rightArm.xRot = Mth.lerp(var7, var1.rightArm.xRot, -0.62F + 0.06F * var11);
            var1.leftArm.yRot = Mth.lerp(var7, var1.leftArm.yRot, 0.24F);
            var1.rightArm.yRot = Mth.lerp(var7, var1.rightArm.yRot, -0.24F);
            var1.leftArm.zRot = Mth.lerp(var7, var1.leftArm.zRot, 0.06F);
            var1.rightArm.zRot = Mth.lerp(var7, var1.rightArm.zRot, -0.06F);
            if (var8) {
               float var19 = Mth.sin(var5 * 0.62F) * 0.042F * var12;
               float var20 = BoryaPetClient.getSpringHeadPitch(var2.getId());
               float var21 = BoryaPetClient.getSpringHeadYaw(var2.getId());
               float var22 = BoryaPetClient.getSpringHeadRoll(var2.getId());
               var1.head.xRot = Mth.lerp(var7, var1.head.xRot, var20);
               var1.head.yRot = Mth.lerp(var7, var1.head.yRot, var21);
               var1.head.zRot = Mth.lerp(var7, var1.head.zRot, var22 + var19);
               var1.body.yRot = Mth.lerp(var7, var1.body.yRot, var21 * 0.18F);
               var1.body.zRot = Mth.lerp(var7, var1.body.zRot, var22 * 0.14F);
            } else {
               var1.head.xRot = Mth.lerp(var7, var1.head.xRot, -0.16F + 0.12F * var11);
               var1.head.yRot = Mth.lerp(var7, var1.head.yRot, 0.0F);
               var1.head.zRot = Mth.lerp(var7, var1.head.zRot, 0.14F * var7 + 0.08F * var10 * var9);
            }

            syncAllOuter(var1);
            if (!var8) {
               BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, var7, var11);
            }
         }
      }
   }
}
