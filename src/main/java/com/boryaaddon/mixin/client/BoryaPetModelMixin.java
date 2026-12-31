package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import com.boryaaddon.client.BoryaAnimContinuityClient;
import com.boryaaddon.client.BoryaEmoteClient;
import com.boryaaddon.client.BoryaModCompatClient;
import com.boryaaddon.client.BoryaPetClient;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_591;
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

   private static void syncAllOuter(class_591<?> var0) {
      var0.field_3394.method_17138(var0.field_3398);
      var0.field_3483.method_17138(var0.field_3391);
      var0.field_3484.method_17138(var0.field_27433);
      var0.field_3486.method_17138(var0.field_3401);
      var0.field_3482.method_17138(var0.field_3397);
      var0.field_3479.method_17138(var0.field_3392);
   }

   private static void attachShoulders(class_591<?> var0, float var1) {
      float var2 = class_3532.method_15362(var1);
      float var3 = class_3532.method_15374(var1);
      var0.field_3401.field_3657 = -5.0F * var2;
      var0.field_3401.field_3655 = 5.0F * var3;
      var0.field_27433.field_3657 = 5.0F * var2;
      var0.field_27433.field_3655 = -5.0F * var3;
   }

   private static void applyClimbingAnim(class_591<?> var0, WalkerEntity var1) {
      float var2 = (float)(var1.method_23318() * 4.5);
      float var3 = class_3532.method_15374(var2);
      float var4 = 0.1F;
      var0.field_3391.field_3654 = var4;
      var0.field_3391.field_3675 = var3 * 0.07F;
      var0.field_3391.field_3674 = -var3 * 0.03F;
      attachShoulders(var0, var0.field_3391.field_3675);
      if (!var1.field_6252 && !var1.method_6115()) {
         var0.field_27433.field_3654 = -1.62F + var3 * 0.56F;
         var0.field_3401.field_3654 = -1.62F - var3 * 0.56F;
         var0.field_27433.field_3675 = 0.08F;
         var0.field_3401.field_3675 = -0.08F;
         var0.field_27433.field_3674 = -0.06F;
         var0.field_3401.field_3674 = 0.06F;
      }

      var0.field_3397.field_3654 = -0.34F - var3 * 0.52F;
      var0.field_3392.field_3654 = -0.34F + var3 * 0.52F;
      var0.field_3397.field_3675 = -0.05F;
      var0.field_3392.field_3675 = 0.05F;
      var0.field_3397.field_3674 = 0.0F;
      var0.field_3392.field_3674 = 0.0F;
      var0.field_3398.field_3654 = class_3532.method_15363(var0.field_3398.field_3654 - 0.14F, -0.75F, 0.55F);
   }

   private static void applyTaczTwoHandedPose(class_591<?> var0, WalkerEntity var1, float var2) {
      class_1799 var3 = var1.method_6047();
      boolean var4 = BoryaTaczCompatHelper.isHeavyHipGun(var3);
      float var5 = class_3532.method_15363(var0.field_3398.field_3654, -0.7F, 0.7F);
      float var6 = class_3532.method_15363(var0.field_3398.field_3675, -0.6F, 0.6F);
      float var7 = class_3532.method_15374(var2 * 0.08F) * 0.015F;
      float var8 = var1.field_6252 ? -0.1F * class_3532.method_15374(var1.field_6251 * (float) Math.PI) : 0.0F;
      float var9 = BoryaEmoteClient.getActiveEmoteProgress(var1.method_5628(), 27);
      if (var9 >= 0.0F) {
         var0.field_3391.field_3675 = -0.16F;
         var0.field_3391.field_3654 = 0.05F;
         attachShoulders(var0, var0.field_3391.field_3675);
         float var10 = var9 < 0.3F ? var9 / 0.3F : (var9 < 0.8F ? 1.0F : 1.0F - (var9 - 0.8F) / 0.2F);
         var0.field_3401.field_3654 = class_3532.method_16439(var10, var4 ? -0.92F : -1.46F, -1.12F) + var5 * 0.35F;
         var0.field_3401.field_3675 = class_3532.method_16439(var10, -0.12F, -0.3F);
         var0.field_3401.field_3674 = class_3532.method_16439(var10, 0.04F, -0.26F);
         if (var9 < 0.32F) {
            float var11 = var9 / 0.32F;
            var0.field_27433.field_3654 = class_3532.method_16439(var11, -1.32F, -0.34F);
            var0.field_27433.field_3675 = class_3532.method_16439(var11, 0.54F, 0.14F);
            var0.field_27433.field_3674 = class_3532.method_16439(var11, -0.06F, -0.18F);
         } else if (var9 < 0.72F) {
            float var13 = (var9 - 0.32F) / 0.4F;
            float var12 = var13 > 0.75F ? class_3532.method_15374((var13 - 0.75F) / 0.25F * (float) Math.PI) * 0.14F : 0.0F;
            var0.field_27433.field_3654 = class_3532.method_16439(var13, -0.34F, -1.28F) - var12;
            var0.field_27433.field_3675 = class_3532.method_16439(var13, 0.14F, 0.66F);
            var0.field_27433.field_3674 = class_3532.method_16439(var13, -0.18F, -0.04F);
         } else {
            float var14 = (var9 - 0.72F) / 0.28F;
            float var15 = class_3532.method_15374(var14 * (float) Math.PI) * 0.18F;
            var0.field_27433.field_3654 = -1.34F - var15;
            var0.field_27433.field_3675 = class_3532.method_16439(var14, 0.66F, var4 ? 0.46F : 0.56F);
            var0.field_27433.field_3674 = -0.06F;
         }

         var0.field_3398.field_3654 = class_3532.method_15363(var0.field_3398.field_3654 + 0.16F * var10, -0.55F, 0.65F);
      } else {
         if (var4) {
            var0.field_3391.field_3654 = -0.04F;
            var0.field_3391.field_3675 = -0.12F + var6 * 0.16F;
            attachShoulders(var0, var0.field_3391.field_3675);
            var0.field_3401.field_3654 = -0.96F + var5 * 0.55F + var7 + var8;
            var0.field_3401.field_3675 = -0.16F + var6 * 0.65F;
            var0.field_3401.field_3674 = 0.08F;
            var0.field_27433.field_3654 = -1.22F + var5 * 0.55F + var7 + var8 * 0.7F;
            var0.field_27433.field_3675 = 0.48F + var6 * 0.62F;
            var0.field_27433.field_3674 = -0.06F;
         } else {
            var0.field_3391.field_3654 = 0.02F;
            var0.field_3391.field_3675 = -0.14F + var6 * 0.18F;
            attachShoulders(var0, var0.field_3391.field_3675);
            var0.field_3401.field_3654 = -1.48F + var5 * 0.9F + var7 + var8;
            var0.field_3401.field_3675 = -0.1F + var6 * 0.84F;
            var0.field_3401.field_3674 = 0.04F;
            var0.field_27433.field_3654 = -1.38F + var5 * 0.86F + var7 + var8 * 0.85F;
            var0.field_27433.field_3675 = 0.56F + var6 * 0.78F;
            var0.field_27433.field_3674 = -0.08F;
         }
      }
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$animatePetSitting(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null) {
         class_591 var8 = (class_591)this;

         try {
            this.boryaaddon$computeCustomPose(var8, var1, var2, var3, var4);
            BoryaAnimContinuityClient.smoothFinalPose(var8, var1, var3, var4);
         } catch (Throwable var13) {
         } finally {
            BoryaModCompatClient.afterBoryaModelSetupAnim(var8);
         }
      }
   }

   private void boryaaddon$computeCustomPose(class_591<?> var1, WalkerEntity var2, float var3, float var4, float var5) {
      var1.field_3398.field_3655 = 0.0F;
      var1.field_3394.field_3655 = 0.0F;
      var1.field_3391.field_3655 = 0.0F;
      var1.field_3483.field_3655 = 0.0F;
      var1.field_3391.field_3674 = 0.0F;
      var1.field_3483.field_3674 = 0.0F;
      if (!var2.method_6128()) {
         boolean var6 = BoryaPetClient.hasAnyActiveScene();
         float var7 = var6 ? BoryaPetClient.getSitProgress(var2.method_5628()) : 0.0F;
         if (var7 <= 0.001F) {
            var1.field_3398.field_3674 = 0.0F;
            var1.field_3394.field_3674 = 0.0F;
            var1.field_3397.field_3657 = 1.9F;
            var1.field_3392.field_3657 = -1.9F;
            var1.field_3397.field_3674 = 0.0F;
            var1.field_3392.field_3674 = 0.0F;
            var1.field_3482.field_3657 = 1.9F;
            var1.field_3479.field_3657 = -1.9F;
            var1.field_3482.field_3674 = 0.0F;
            var1.field_3479.field_3674 = 0.0F;
            if (!var2.field_6252) {
               var1.field_3401.field_3657 = -5.0F;
               var1.field_3401.field_3655 = 0.0F;
               var1.field_27433.field_3657 = 5.0F;
               var1.field_27433.field_3655 = 0.0F;
               var1.field_3486.field_3657 = -5.0F;
               var1.field_3486.field_3655 = 0.0F;
               var1.field_3484.field_3657 = 5.0F;
               var1.field_3484.field_3655 = 0.0F;
            }

            if (var2.method_5765()) {
               var1.field_3398.field_3654 = class_3532.method_15363(var1.field_3398.field_3654, -0.35F, 0.22F);
               var1.field_3394.method_17138(var1.field_3398);
               var1.field_3397.field_3654 = -1.41F;
               var1.field_3392.field_3654 = -1.41F;
               var1.field_3397.field_3675 = -0.14F;
               var1.field_3392.field_3675 = 0.14F;
               var1.field_3397.field_3674 = 0.0F;
               var1.field_3392.field_3674 = 0.0F;
               if (!var2.method_6115()) {
                  var1.field_27433.field_3654 = -0.58F;
                  var1.field_3401.field_3654 = -0.58F;
                  var1.field_27433.field_3675 = 0.16F;
                  var1.field_3401.field_3675 = -0.16F;
                  var1.field_27433.field_3674 = 0.04F;
                  var1.field_3401.field_3674 = -0.04F;
                  var1.field_3484.method_17138(var1.field_27433);
                  var1.field_3486.method_17138(var1.field_3401);
               }

               var1.field_3482.method_17138(var1.field_3397);
               var1.field_3479.method_17138(var1.field_3392);
               BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
            } else if (!var6) {
               if (!var2.method_24828() && var2.method_6101()) {
                  applyClimbingAnim(var1, var2);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               } else if (BoryaTaczCompatHelper.isGun(var2.method_6047())) {
                  applyTaczTwoHandedPose(var1, var2, var5);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, 0.0F);
               } else {
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               }
            } else {
               int var26 = BoryaPetClient.getSocialSceneTypeForBorya(var2.method_5628());
               if (var26 == 1) {
                  float var30 = BoryaPetClient.getSocialWeightForBorya(var2.method_5628());
                  float var34 = BoryaPetClient.getSocialElapsedSecForBorya(var2.method_5628());
                  float var38 = BoryaPetClient.sampleTrack(var34, B_HF_YDROP) * var30;
                  float var42 = BoryaPetClient.sampleTrack(var34, B_HF_BODY_Y);
                  float var46 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_X);
                  float var50 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_Y);
                  float var54 = BoryaPetClient.sampleTrack(var34, B_HF_LARM_Z);
                  float var58 = BoryaPetClient.sampleTrack(var34, B_HF_RARM_X);
                  float var62 = BoryaPetClient.sampleTrack(var34, B_HF_HEAD_X);
                  var1.field_3398.field_3656 += var38;
                  var1.field_3391.field_3656 += var38;
                  var1.field_27433.field_3656 += var38;
                  var1.field_3401.field_3656 += var38;
                  if (var38 > 0.0F) {
                     var1.field_3397.field_3656 += var38 * 0.55F;
                     var1.field_3392.field_3656 += var38 * 0.55F;
                  } else {
                     var1.field_3397.field_3656 += var38 * 0.85F;
                     var1.field_3392.field_3656 += var38 * 0.85F;
                     float var66 = class_3532.method_15363(-var38 * 0.2F, 0.0F, 0.3F);
                     var1.field_3397.field_3654 = class_3532.method_16439(var30, var1.field_3397.field_3654, var66);
                     var1.field_3392.field_3654 = class_3532.method_16439(var30, var1.field_3392.field_3654, -var66 * 0.65F);
                  }

                  var1.field_3391.field_3675 = class_3532.method_16439(var30, var1.field_3391.field_3675, var42);
                  attachShoulders(var1, var1.field_3391.field_3675);
                  var1.field_27433.field_3654 = class_3532.method_16439(var30, var1.field_27433.field_3654, var46);
                  var1.field_27433.field_3675 = class_3532.method_16439(var30, var1.field_27433.field_3675, var50 + var1.field_3391.field_3675 * 0.5F);
                  var1.field_27433.field_3674 = class_3532.method_16439(var30, var1.field_27433.field_3674, var54);
                  var1.field_3401.field_3654 = class_3532.method_16439(var30, var1.field_3401.field_3654, var58);
                  var1.field_3401.field_3675 = class_3532.method_16439(var30, var1.field_3401.field_3675, var1.field_3391.field_3675);
                  var1.field_3401.field_3674 = class_3532.method_16439(var30, var1.field_3401.field_3674, 0.14F);
                  var1.field_3398.field_3654 = class_3532.method_16439(var30, var1.field_3398.field_3654, var62);
                  var1.field_3398.field_3675 = class_3532.method_16439(var30, var1.field_3398.field_3675, 0.0F);
                  var1.field_3398.field_3674 = class_3532.method_16439(var30, var1.field_3398.field_3674, -var42 * 0.22F);
                  syncAllOuter(var1);
               } else if (var26 == 2) {
                  float var29 = BoryaPetClient.getSocialWeightForBorya(var2.method_5628());
                  float var33 = BoryaPetClient.getSocialElapsedSecForBorya(var2.method_5628());
                  float var37 = BoryaPetClient.smoothstep((var33 - 1.05F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var33 - 3.15F) / 0.3F));
                  float var41 = class_3532.method_15374(var33 * 3.8F) * 0.03F * var37;
                  float var45 = BoryaPetClient.sampleTrack(var33, B_HUG_LEAN_Z) * var29;
                  float var49 = BoryaPetClient.sampleTrack(var33, B_HUG_ARM_X) + var41;
                  float var53 = BoryaPetClient.sampleTrack(var33, B_HUG_RARM_Y) - var41 * 0.6F;
                  float var57 = BoryaPetClient.sampleTrack(var33, B_HUG_RARM_Z);
                  float var61 = BoryaPetClient.sampleTrack(var33, B_HUG_BODY_X);
                  float var65 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_X);
                  float var68 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_Y);
                  float var70 = BoryaPetClient.sampleTrack(var33, B_HUG_HEAD_Z) - class_3532.method_15374(var33 * 2.4F) * 0.03F * var37;
                  var1.field_3398.field_3655 = var45;
                  var1.field_3391.field_3655 = var45;
                  var1.field_3401.field_3657 = -5.0F;
                  var1.field_3401.field_3655 = var45;
                  var1.field_27433.field_3657 = 5.0F;
                  var1.field_27433.field_3655 = var45;
                  var1.field_3391.field_3654 = class_3532.method_16439(var29, var1.field_3391.field_3654, var61);
                  var1.field_3391.field_3675 = class_3532.method_16439(var29, var1.field_3391.field_3675, 0.0F);
                  var1.field_3391.field_3674 = 0.0F;
                  float var72 = var45 + 12.0F * class_3532.method_15374(var61) * var29;
                  var1.field_3397.field_3655 = class_3532.method_16439(var29, var1.field_3397.field_3655, var72);
                  var1.field_3392.field_3655 = class_3532.method_16439(var29, var1.field_3392.field_3655, var72);
                  var1.field_3397.field_3654 = class_3532.method_16439(var29, var1.field_3397.field_3654, -0.04F);
                  var1.field_3392.field_3654 = class_3532.method_16439(var29, var1.field_3392.field_3654, 0.04F);
                  var1.field_3401.field_3654 = class_3532.method_16439(var29, var1.field_3401.field_3654, var49);
                  var1.field_3401.field_3675 = class_3532.method_16439(var29, var1.field_3401.field_3675, var53);
                  var1.field_3401.field_3674 = class_3532.method_16439(var29, var1.field_3401.field_3674, var57);
                  var1.field_27433.field_3654 = class_3532.method_16439(var29, var1.field_27433.field_3654, var49);
                  var1.field_27433.field_3675 = class_3532.method_16439(var29, var1.field_27433.field_3675, -var53);
                  var1.field_27433.field_3674 = class_3532.method_16439(var29, var1.field_27433.field_3674, -var57);
                  var1.field_3398.field_3654 = class_3532.method_16439(var29, var1.field_3398.field_3654, var65);
                  var1.field_3398.field_3675 = class_3532.method_16439(var29, var1.field_3398.field_3675, var68);
                  var1.field_3398.field_3674 = class_3532.method_16439(var29, var1.field_3398.field_3674, var70);
                  syncAllOuter(var1);
               } else if (var26 == 4) {
                  float var28 = BoryaPetClient.getSocialWeightForBorya(var2.method_5628());
                  float var32 = BoryaPetClient.getSocialElapsedSecForBorya(var2.method_5628());
                  float var36 = BoryaPetClient.smoothstep((var32 - 0.45F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var32 - 2.15F) / 0.45F));
                  float var40 = class_3532.method_15374(var32 * 5.2F) * 0.045F * var36;
                  float var44 = BoryaPetClient.sampleTrack(var32, B_CARE_YDROP) * var28;
                  float var48 = BoryaPetClient.sampleTrack(var32, B_CARE_BODY_X);
                  float var52 = BoryaPetClient.sampleTrack(var32, B_CARE_RARM_X) + var40;
                  float var56 = BoryaPetClient.sampleTrack(var32, B_CARE_LARM_X) - var40 * 0.7F;
                  float var60 = BoryaPetClient.sampleTrack(var32, B_CARE_HEAD_X);
                  float var64 = BoryaPetClient.sampleTrack(var32, B_CARE_HEAD_Z);
                  var1.field_3398.field_3656 += var44;
                  var1.field_3391.field_3656 += var44;
                  var1.field_27433.field_3656 += var44;
                  var1.field_3401.field_3656 += var44;
                  var1.field_3397.field_3656 += var44 * 0.45F;
                  var1.field_3392.field_3656 += var44 * 0.45F;
                  var1.field_3391.field_3654 = class_3532.method_16439(var28, var1.field_3391.field_3654, var48);
                  var1.field_3391.field_3675 = class_3532.method_16439(var28, var1.field_3391.field_3675, class_3532.method_15374(var32 * 3.0F) * 0.05F * var36);
                  attachShoulders(var1, var1.field_3391.field_3675);
                  var1.field_3401.field_3654 = class_3532.method_16439(var28, var1.field_3401.field_3654, var52);
                  var1.field_3401.field_3675 = class_3532.method_16439(var28, var1.field_3401.field_3675, 0.34F * var36);
                  var1.field_3401.field_3674 = class_3532.method_16439(var28, var1.field_3401.field_3674, -0.14F * var36);
                  var1.field_27433.field_3654 = class_3532.method_16439(var28, var1.field_27433.field_3654, var56);
                  var1.field_27433.field_3675 = class_3532.method_16439(var28, var1.field_27433.field_3675, -0.34F * var36);
                  var1.field_27433.field_3674 = class_3532.method_16439(var28, var1.field_27433.field_3674, 0.14F * var36);
                  var1.field_3398.field_3654 = class_3532.method_16439(var28, var1.field_3398.field_3654, var60);
                  var1.field_3398.field_3675 = class_3532.method_16439(var28, var1.field_3398.field_3675, 0.0F);
                  var1.field_3398.field_3674 = class_3532.method_16439(var28, var1.field_3398.field_3674, var64);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.65F * var36);
               } else if (BoryaPetClient.isLocalInteractiveOpenFor(var2.method_5628())) {
                  float var27 = BoryaPetClient.getInteractivePress(var2.method_5628());
                  float var31 = BoryaPetClient.getSpringHeadPitch(var2.method_5628());
                  float var35 = BoryaPetClient.getSpringHeadYaw(var2.method_5628());
                  float var39 = BoryaPetClient.getSpringHeadRoll(var2.method_5628());
                  float var43 = BoryaPetClient.getSpringHeadSquish(var2.method_5628());
                  float var47 = BoryaPetClient.getInteractiveRubEnergy(var2.method_5628());
                  var1.field_3398.field_3654 = class_3532.method_15363(var1.field_3398.field_3654 + var31, -0.72F, 0.62F);
                  var1.field_3398.field_3675 = class_3532.method_15363(var1.field_3398.field_3675 + var35, -0.82F, 0.82F);
                  var1.field_3398.field_3674 = class_3532.method_15363(var39 + class_3532.method_15374(var5 * 0.25F) * 0.014F * var47, -0.28F, 0.28F);
                  var1.field_3398.field_3656 += var43;
                  float var51 = class_3532.method_15363(var35 * 0.18F, -0.1F, 0.1F);
                  var1.field_3391.field_3675 = class_3532.method_15363(var1.field_3391.field_3675 + var51, -0.18F, 0.18F);
                  var1.field_3391.field_3674 = class_3532.method_15363(var39 * 0.16F, -0.06F, 0.06F);
                  var1.field_3391.field_3654 = class_3532.method_15363(var1.field_3391.field_3654 + var31 * 0.12F + var43 * 0.04F, -0.1F, 0.14F);
                  attachShoulders(var1, var1.field_3391.field_3675);
                  if (!var2.field_6252 && !var2.method_6115()) {
                     var1.field_27433.field_3674 *= 0.25F;
                     var1.field_3401.field_3674 *= 0.25F;
                  }

                  float var55 = BoryaPetClient.getSpringLeftArmX(var2.method_5628());
                  float var59 = BoryaPetClient.getSpringLeftArmY(var2.method_5628());
                  float var63 = BoryaPetClient.getSpringLeftArmZ(var2.method_5628());
                  float var67 = BoryaPetClient.getSpringRightArmX(var2.method_5628());
                  float var69 = BoryaPetClient.getSpringRightArmY(var2.method_5628());
                  float var71 = BoryaPetClient.getSpringRightArmZ(var2.method_5628());
                  float var73 = BoryaPetClient.getSpringLeftLegX(var2.method_5628());
                  float var23 = BoryaPetClient.getSpringLeftLegZ(var2.method_5628());
                  float var24 = BoryaPetClient.getSpringRightLegX(var2.method_5628());
                  float var25 = BoryaPetClient.getSpringRightLegZ(var2.method_5628());
                  var1.field_27433.field_3654 = class_3532.method_15363(var1.field_27433.field_3654 + var55, -1.18F, 0.35F);
                  var1.field_27433.field_3675 = class_3532.method_15363(var1.field_27433.field_3675 + var59 + var51 * 0.6F, -0.34F, 0.38F);
                  var1.field_27433.field_3674 = class_3532.method_15363(var1.field_27433.field_3674 + var63, -0.14F, 0.2F);
                  var1.field_3401.field_3654 = class_3532.method_15363(var1.field_3401.field_3654 + var67, -1.18F, 0.35F);
                  var1.field_3401.field_3675 = class_3532.method_15363(var1.field_3401.field_3675 + var69 + var51 * 0.6F, -0.38F, 0.34F);
                  var1.field_3401.field_3674 = class_3532.method_15363(var1.field_3401.field_3674 + var71, -0.2F, 0.14F);
                  var1.field_3397.field_3654 = class_3532.method_15363(var1.field_3397.field_3654 + var73, -0.52F, 0.32F);
                  var1.field_3397.field_3674 = class_3532.method_15363(var1.field_3397.field_3674 + var23, -0.1F, 0.1F);
                  var1.field_3392.field_3654 = class_3532.method_15363(var1.field_3392.field_3654 + var24, -0.52F, 0.32F);
                  var1.field_3392.field_3674 = class_3532.method_15363(var1.field_3392.field_3674 + var25, -0.1F, 0.1F);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, var27);
               } else if (!var2.method_24828() && var2.method_6101()) {
                  applyClimbingAnim(var1, var2);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               } else if (BoryaTaczCompatHelper.isGun(var2.method_6047())) {
                  applyTaczTwoHandedPose(var1, var2, var5);
                  syncAllOuter(var1);
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.05F, 0.0F);
               } else {
                  BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, 0.0F, 0.0F);
               }
            }
         } else {
            boolean var8 = BoryaPetClient.isLocalInteractiveOpenFor(var2.method_5628());
            float var9 = BoryaPetClient.getHandProgressForBorya(var2.method_5628());
            float var10 = BoryaPetClient.getStrokeWaveForBorya(var2.method_5628());
            float var11 = var8 ? BoryaPetClient.getInteractivePress(var2.method_5628()) : BoryaPetClient.getStrokePressForBorya(var2.method_5628());
            float var12 = var8 ? BoryaPetClient.getInteractiveRubEnergy(var2.method_5628()) : 0.0F;
            float var13 = 1.38F * var7;
            float var14 = Math.max(4.8F, 12.0F * class_3532.method_15362(var13) + 2.0F * class_3532.method_15374(var13));
            float var15 = class_3532.method_15363(12.0F - var14, 0.0F, 7.2F);
            float var16 = var8 ? BoryaPetClient.getSpringHeadSquish(var2.method_5628()) : 0.0F;
            float var17 = var8 ? var16 + 0.1F * var12 : 0.15F * var11;
            var1.field_3398.field_3656 += var15 + var17;
            var1.field_3391.field_3656 += var15 + (var8 ? var16 * 0.25F : 0.0F);
            var1.field_27433.field_3656 += var15 + 0.25F * var7;
            var1.field_3401.field_3656 += var15 + 0.25F * var7;
            var1.field_3397.field_3656 += var15;
            var1.field_3392.field_3656 += var15;
            var1.field_3397.field_3657 = 1.9F + 0.45F * var7;
            var1.field_3392.field_3657 = -1.9F - 0.45F * var7;
            var1.field_3397.field_3654 = class_3532.method_16439(var7, var1.field_3397.field_3654, -var13);
            var1.field_3392.field_3654 = class_3532.method_16439(var7, var1.field_3392.field_3654, -var13);
            var1.field_3397.field_3675 = class_3532.method_16439(var7, var1.field_3397.field_3675, -0.45F);
            var1.field_3392.field_3675 = class_3532.method_16439(var7, var1.field_3392.field_3675, 0.45F);
            var1.field_3397.field_3674 = class_3532.method_16439(var7, var1.field_3397.field_3674, 0.0F);
            var1.field_3392.field_3674 = class_3532.method_16439(var7, var1.field_3392.field_3674, 0.0F);
            float var18 = class_3532.method_15374(var5 * (0.3F + 0.22F * var12)) * (0.012F + 0.018F * var12) * var7;
            var1.field_3391.field_3654 = class_3532.method_16439(var7, var1.field_3391.field_3654, 0.04F + var18 + (var8 ? var16 * 0.08F : 0.0F));
            var1.field_27433.field_3654 = class_3532.method_16439(var7, var1.field_27433.field_3654, -0.62F + 0.06F * var11);
            var1.field_3401.field_3654 = class_3532.method_16439(var7, var1.field_3401.field_3654, -0.62F + 0.06F * var11);
            var1.field_27433.field_3675 = class_3532.method_16439(var7, var1.field_27433.field_3675, 0.24F);
            var1.field_3401.field_3675 = class_3532.method_16439(var7, var1.field_3401.field_3675, -0.24F);
            var1.field_27433.field_3674 = class_3532.method_16439(var7, var1.field_27433.field_3674, 0.06F);
            var1.field_3401.field_3674 = class_3532.method_16439(var7, var1.field_3401.field_3674, -0.06F);
            if (var8) {
               float var19 = class_3532.method_15374(var5 * 0.62F) * 0.042F * var12;
               float var20 = BoryaPetClient.getSpringHeadPitch(var2.method_5628());
               float var21 = BoryaPetClient.getSpringHeadYaw(var2.method_5628());
               float var22 = BoryaPetClient.getSpringHeadRoll(var2.method_5628());
               var1.field_3398.field_3654 = class_3532.method_16439(var7, var1.field_3398.field_3654, var20);
               var1.field_3398.field_3675 = class_3532.method_16439(var7, var1.field_3398.field_3675, var21);
               var1.field_3398.field_3674 = class_3532.method_16439(var7, var1.field_3398.field_3674, var22 + var19);
               var1.field_3391.field_3675 = class_3532.method_16439(var7, var1.field_3391.field_3675, var21 * 0.18F);
               var1.field_3391.field_3674 = class_3532.method_16439(var7, var1.field_3391.field_3674, var22 * 0.14F);
            } else {
               var1.field_3398.field_3654 = class_3532.method_16439(var7, var1.field_3398.field_3654, -0.16F + 0.12F * var11);
               var1.field_3398.field_3675 = class_3532.method_16439(var7, var1.field_3398.field_3675, 0.0F);
               var1.field_3398.field_3674 = class_3532.method_16439(var7, var1.field_3398.field_3674, 0.14F * var7 + 0.08F * var10 * var9);
            }

            syncAllOuter(var1);
            if (!var8) {
               BoryaEmoteClient.applyEarsToModel(var1, var2, var3, var4, var5, var7, var11);
            }
         }
      }
   }
}
