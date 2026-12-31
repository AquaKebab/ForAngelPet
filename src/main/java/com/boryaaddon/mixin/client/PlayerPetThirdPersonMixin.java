package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_3532;
import net.minecraft.class_591;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_591.class, priority = 1050, remap = false)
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

   private static void syncOuter(class_591<?> var0) {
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

   @Inject(method = "method_17087(Lnet/minecraft/class_1309;FFFFF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$animateThirdPersonPetArm(class_1309 var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (BoryaPetClient.hasAnyActiveScene() && var1 instanceof class_742 var8) {
         try {
            this.boryaaddon$applyThirdPersonPetArm(var8, (class_591<?>)this);
         } catch (Throwable var10) {
         }
      }
   }

   private void boryaaddon$applyThirdPersonPetArm(class_742 var1, class_591<?> var2) {
      if (BoryaPetClient.isRenderingFirstPersonHand()) {
         var2.field_3401.field_3655 = 0.0F;
         var2.field_3486.field_3655 = 0.0F;
      } else {
         int var3 = BoryaPetClient.getSocialSceneTypeForPlayer(var1.method_5667());
         if (var3 == 1) {
            float var27 = BoryaPetClient.getSocialWeightForPlayer(var1.method_5667());
            float var30 = BoryaPetClient.getSocialElapsedSecForPlayer(var1.method_5667());
            var2.field_3398.field_3665 = true;
            float var33 = BoryaPetClient.sampleTrack(var30, P_HF_YDROP) * var27;
            float var36 = BoryaPetClient.sampleTrack(var30, P_HF_BODY_Y);
            float var38 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_X);
            float var40 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_Y);
            float var42 = BoryaPetClient.sampleTrack(var30, P_HF_RARM_Z);
            float var44 = BoryaPetClient.sampleTrack(var30, P_HF_LARM_X);
            var2.field_3398.field_3656 += var33;
            var2.field_3391.field_3656 += var33;
            var2.field_3401.field_3656 += var33;
            var2.field_27433.field_3656 += var33;
            if (var33 > 0.0F) {
               var2.field_3397.field_3656 += var33 * 0.55F;
               var2.field_3392.field_3656 += var33 * 0.55F;
            }

            var2.field_3398.field_3655 = 0.0F;
            var2.field_3391.field_3655 = 0.0F;
            var2.field_3391.field_3675 = class_3532.method_16439(var27, var2.field_3391.field_3675, var36);
            var2.field_3391.field_3674 = 0.0F;
            attachShoulders(var2, var2.field_3391.field_3675);
            var2.field_3401.field_3654 = class_3532.method_16439(var27, var2.field_3401.field_3654, var38);
            var2.field_3401.field_3675 = class_3532.method_16439(var27, var2.field_3401.field_3675, var40 + var2.field_3391.field_3675 * 0.5F);
            var2.field_3401.field_3674 = class_3532.method_16439(var27, var2.field_3401.field_3674, var42);
            var2.field_27433.field_3654 = class_3532.method_16439(var27, var2.field_27433.field_3654, var44);
            var2.field_27433.field_3675 = class_3532.method_16439(var27, var2.field_27433.field_3675, var2.field_3391.field_3675);
            var2.field_27433.field_3674 = class_3532.method_16439(var27, var2.field_27433.field_3674, -0.12F);
            var2.field_3398.field_3654 = class_3532.method_16439(var27, var2.field_3398.field_3654, -0.04F);
            var2.field_3398.field_3675 = class_3532.method_16439(var27, var2.field_3398.field_3675, 0.0F);
            var2.field_3398.field_3674 = class_3532.method_16439(var27, var2.field_3398.field_3674, -var36 * 0.22F);
            syncOuter(var2);
         } else if (var3 == 2) {
            float var26 = BoryaPetClient.getSocialWeightForPlayer(var1.method_5667());
            float var29 = BoryaPetClient.getSocialElapsedSecForPlayer(var1.method_5667());
            var2.field_3398.field_3665 = true;
            float var32 = BoryaPetClient.smoothstep((var29 - 1.05F) / 0.3F) * (1.0F - BoryaPetClient.smoothstep((var29 - 3.15F) / 0.3F));
            float var35 = 0.0F;
            if (var29 > 1.4F && var29 < 2.95F) {
               var35 = Math.max(0.0F, class_3532.method_15374((var29 - 1.4F) * 4.2F)) * 0.11F * var32;
            }

            float var37 = class_3532.method_15374(var29 * 3.0F) * 0.025F * var32;
            float var39 = BoryaPetClient.sampleTrack(var29, P_HUG_LEAN_Z) * var26;
            float var41 = BoryaPetClient.sampleTrack(var29, P_HUG_ARM_X) + var37;
            float var43 = BoryaPetClient.sampleTrack(var29, P_HUG_RARM_Y);
            float var46 = BoryaPetClient.sampleTrack(var29, P_HUG_RARM_Z);
            float var47 = BoryaPetClient.sampleTrack(var29, P_HUG_BODY_X);
            float var49 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_X);
            float var15 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_Y);
            float var50 = BoryaPetClient.sampleTrack(var29, P_HUG_HEAD_Z) + class_3532.method_15374(var29 * 2.4F) * 0.03F * var32;
            var2.field_3398.field_3655 = var39;
            var2.field_3391.field_3655 = var39;
            var2.field_3401.field_3657 = -5.0F;
            var2.field_3401.field_3655 = var39;
            var2.field_27433.field_3657 = 5.0F;
            var2.field_27433.field_3655 = var39;
            var2.field_3391.field_3654 = class_3532.method_16439(var26, var2.field_3391.field_3654, var47);
            var2.field_3391.field_3675 = class_3532.method_16439(var26, var2.field_3391.field_3675, 0.0F);
            var2.field_3391.field_3674 = 0.0F;
            float var17 = var39 + 12.0F * class_3532.method_15374(var47) * var26;
            var2.field_3397.field_3655 = class_3532.method_16439(var26, var2.field_3397.field_3655, var17);
            var2.field_3392.field_3655 = class_3532.method_16439(var26, var2.field_3392.field_3655, var17);
            var2.field_3397.field_3654 = class_3532.method_16439(var26, var2.field_3397.field_3654, -0.04F);
            var2.field_3392.field_3654 = class_3532.method_16439(var26, var2.field_3392.field_3654, 0.04F);
            var2.field_3401.field_3654 = class_3532.method_16439(var26, var2.field_3401.field_3654, var41 + var35 * 0.45F);
            var2.field_3401.field_3675 = class_3532.method_16439(var26, var2.field_3401.field_3675, var43 - var35 * 0.65F);
            var2.field_3401.field_3674 = class_3532.method_16439(var26, var2.field_3401.field_3674, var46);
            var2.field_27433.field_3654 = class_3532.method_16439(var26, var2.field_27433.field_3654, var41);
            var2.field_27433.field_3675 = class_3532.method_16439(var26, var2.field_27433.field_3675, -var43);
            var2.field_27433.field_3674 = class_3532.method_16439(var26, var2.field_27433.field_3674, -var46);
            var2.field_3398.field_3654 = class_3532.method_16439(var26, var2.field_3398.field_3654, var49);
            var2.field_3398.field_3675 = class_3532.method_16439(var26, var2.field_3398.field_3675, var15);
            var2.field_3398.field_3674 = class_3532.method_16439(var26, var2.field_3398.field_3674, var50);
            syncOuter(var2);
         } else if (BoryaPetClient.isPlayerPetting(var1.method_5667())) {
            class_1297 var25 = BoryaPetClient.getPetTargetEntityForPlayer(var1.method_5667());
            float var28 = var25 != null ? BoryaPetClient.getInteractivePress(var25.method_5628()) : 0.0F;
            if (var28 > 0.02F) {
               float var31 = BoryaPetClient.getInteractiveHandX(var25.method_5628());
               float var34 = BoryaPetClient.getInteractiveHandY(var25.method_5628());
               var2.field_3401.field_3654 = class_3532.method_16439(var28, var2.field_3401.field_3654, -1.52F + var34 * 0.22F);
               var2.field_3401.field_3675 = class_3532.method_16439(var28, var2.field_3401.field_3675, -0.18F - var31 * 0.28F);
               var2.field_3401.field_3674 = class_3532.method_16439(var28, var2.field_3401.field_3674, -0.05F + var31 * 0.12F);
               syncOuter(var2);
            }
         } else {
            float var4 = BoryaPetClient.getSitProgressForPlayer(var1.method_5667());
            if (var4 <= 0.002F) {
               var2.field_3398.field_3655 = 0.0F;
               var2.field_3398.field_3674 = 0.0F;
               var2.field_3394.field_3655 = 0.0F;
               var2.field_3394.field_3674 = 0.0F;
               var2.field_3391.field_3655 = 0.0F;
               var2.field_3391.field_3674 = 0.0F;
               var2.field_3483.field_3655 = 0.0F;
               var2.field_3483.field_3674 = 0.0F;
            } else {
               var2.field_3398.field_3665 = true;
               float var5 = BoryaPetClient.getHandProgressForPlayer(var1.method_5667());
               float var6 = BoryaPetClient.getStrokeCycleForPlayer(var1.method_5667());
               float var7 = class_3532.method_15374(var6);
               float var8 = Math.max(0.0F, -class_3532.method_15362(var6));
               var2.field_3391.field_3654 = class_3532.method_16439(var4, var2.field_3391.field_3654, 0.28F);
               var2.field_3391.field_3656 = class_3532.method_16439(var4, var2.field_3391.field_3656, 1.8F);
               var2.field_3391.field_3655 = 0.0F;
               var2.field_3398.field_3656 = class_3532.method_16439(var4, var2.field_3398.field_3656, 2.0F);
               var2.field_3398.field_3655 = 0.0F;
               var2.field_3401.field_3656 = class_3532.method_16439(var4, var2.field_3401.field_3656, 3.6F);
               var2.field_27433.field_3656 = class_3532.method_16439(var4, var2.field_27433.field_3656, 3.6F);
               var2.field_3401.field_3655 = 0.0F;
               var2.field_27433.field_3655 = 0.0F;
               var2.field_3397.field_3655 = class_3532.method_16439(var4, var2.field_3397.field_3655, 3.3F);
               var2.field_3392.field_3655 = class_3532.method_16439(var4, var2.field_3392.field_3655, 3.3F);
               var2.field_3397.field_3656 = class_3532.method_16439(var4, var2.field_3397.field_3656, 12.2F);
               var2.field_3392.field_3656 = class_3532.method_16439(var4, var2.field_3392.field_3656, 12.2F);
               var2.field_3397.field_3654 = class_3532.method_16439(var4, var2.field_3397.field_3654, -0.06F);
               var2.field_3392.field_3654 = class_3532.method_16439(var4, var2.field_3392.field_3654, 0.06F);
               var2.field_27433.field_3654 = class_3532.method_16439(var4, var2.field_27433.field_3654, 0.16F);
               var2.field_27433.field_3675 = class_3532.method_16439(var4, var2.field_27433.field_3675, 0.0F);
               var2.field_27433.field_3674 = class_3532.method_16439(var4, var2.field_27433.field_3674, -0.08F);
               float var9 = -1.42F;
               float var10 = 0.4F;
               class_1297 var11 = BoryaPetClient.getPetTargetEntityForPlayer(var1.method_5667());
               if (var11 != null && var11.method_5805()) {
                  double var12 = var1.method_23318() + 1.28;
                  double var14 = var11.method_23318() + 1.34;
                  double var16 = var11.method_23317() - var1.method_23317();
                  double var18 = var11.method_23321() - var1.method_23321();
                  double var20 = Math.max(0.45, Math.sqrt(var16 * var16 + var18 * var18) - 0.14);
                  double var22 = var14 - var12;
                  float var24 = (float)Math.atan2(var22, var20);
                  var9 = class_3532.method_15363((float) (-Math.PI / 2) - var24, -1.62F, -1.18F);
                  var10 = class_3532.method_15363((float)(-Math.atan2(var11.method_23318() + 1.08 - (var1.method_23318() + 1.5), var20)), 0.18F, 0.62F);
               }

               float var45 = var9 - 0.11F * var7 - 0.05F * var8;
               float var13 = -0.24F + 0.06F * class_3532.method_15362(var6);
               float var48 = -0.04F + 0.03F * var7;
               var2.field_3401.field_3654 = class_3532.method_16439(var5, var2.field_3401.field_3654, var45);
               var2.field_3401.field_3675 = class_3532.method_16439(var5, var2.field_3401.field_3675, var13);
               var2.field_3401.field_3674 = class_3532.method_16439(var5, var2.field_3401.field_3674, var48);
               var2.field_3398.field_3654 = class_3532.method_16439(var4, var2.field_3398.field_3654, var10);
               var2.field_3398.field_3675 = class_3532.method_16439(var4, var2.field_3398.field_3675, 0.0F);
               var2.field_3398.field_3674 = class_3532.method_16439(var4, var2.field_3398.field_3674, -0.05F * var5);
               syncOuter(var2);
            }
         }
      }
   }
}
