package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.class_1297;
import net.minecraft.class_1922;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_4184;
import net.minecraft.class_239.class_240;
import net.minecraft.class_3959.class_242;
import net.minecraft.class_3959.class_3960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_4184.class, remap = false)
public abstract class PetCutsceneCameraMixin {
   @Shadow(remap = false)
   private boolean field_18719;

   @Shadow(remap = false)
   protected abstract void method_19327(double var1, double var3, double var5);

   @Shadow(remap = false)
   protected abstract void method_19325(float var1, float var2);

   private static class_243 clipCameraTarget(class_1922 var0, class_1297 var1, class_243 var2, class_243 var3) {
      if (var0 == null) {
         return var3;
      }

      class_3965 var4 = var0.method_17742(new class_3959(var2, var3, class_3960.field_23142, class_242.field_1348, var1));
      if (var4 != null && var4.method_17783() != class_240.field_1333) {
         class_243 var5 = var3.method_1020(var2);
         double var6 = var5.method_1033();
         if (var6 > 0.05) {
            double var8 = var4.method_17784().method_1022(var2);
            double var10 = Math.max(0.05, Math.min(var8 - 0.22, var8 * 0.85));
            return var2.method_1019(var5.method_1021(var10 / var6));
         }
      }

      return var3;
   }

   @Inject(method = "method_19321(Lnet/minecraft/class_1922;Lnet/minecraft/class_1297;ZZF)V", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$framePetCutsceneCamera(class_1922 var1, class_1297 var2, boolean var3, boolean var4, float var5, CallbackInfo var6) {
      if (!var3 && var2 != null && BoryaPetClient.hasAnyActiveScene()) {
         try {
            this.boryaaddon$applyPetCutsceneCamera(var1, var2, var5);
         } catch (Throwable var8) {
         }
      }
   }

   private void boryaaddon$applyPetCutsceneCamera(class_1922 var1, class_1297 var2, float var3) {
      int var4 = BoryaPetClient.getLocalCameraSceneType();
      if (var4 >= 0) {
         float var5 = BoryaPetClient.getCameraBlend();
         if (!(var5 <= 0.002F)) {
            class_1297 var6 = BoryaPetClient.getLocalPetTargetEntity();
            if (var6 != null && var6.method_5805()) {
               class_4184 var7 = (class_4184)this;
               class_243 var8 = var7.method_19326();
               double var9 = class_3532.method_16436(var3, var6.field_6014, var6.method_23317());
               double var11 = class_3532.method_16436(var3, var6.field_6036, var6.method_23318());
               double var13 = class_3532.method_16436(var3, var6.field_5969, var6.method_23321());
               if (var4 == 2 || var4 == 1) {
                  double var15 = class_3532.method_16436(var3, var2.field_6014, var2.method_23317());
                  double var17 = class_3532.method_16436(var3, var2.field_6036, var2.method_23318());
                  double var19 = class_3532.method_16436(var3, var2.field_5969, var2.method_23321());
                  double var21 = var9 - var15;
                  double var23 = var13 - var19;
                  double var25 = Math.sqrt(var21 * var21 + var23 * var23);
                  if (!(var25 < 0.05)) {
                     var21 /= var25;
                     var23 /= var25;
                     boolean var27 = var4 == 2;
                     double var28 = (var17 + var11) * 0.5 + (var27 ? 1.24 : 1.38);
                     class_243 var30 = new class_243((var15 + var9) * 0.5, var28, (var19 + var13) * 0.5);
                     int var31 = BoryaPetClient.getLockedCameraSideSign();
                     if (var31 == 0) {
                        double var32 = var27 ? 2.15 : 2.28;
                        double var34 = var27 ? 0.58 : 0.48;
                        class_243 var36 = var30.method_1031(-var23 * var32 - var21 * var34, 0.22, var21 * var32 - var23 * var34);
                        class_243 var37 = var30.method_1031(var23 * var32 - var21 * var34, 0.22, -var21 * var32 - var23 * var34);
                        double var38 = clipCameraTarget(var1, var2, var30, var36).method_1025(var30);
                        double var40 = clipCameraTarget(var1, var2, var30, var37).method_1025(var30);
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
                     class_243 var69 = var30.method_1031(var67 * var65 - var21 * var66, var27 ? 0.2 : 0.24, var68 * var65 - var23 * var66);
                     class_243 var43 = clipCameraTarget(var1, var2, var30, var69);
                     double var44 = class_3532.method_16436(var5, var8.field_1352, var43.field_1352);
                     double var46 = class_3532.method_16436(var5, var8.field_1351, var43.field_1351);
                     double var48 = class_3532.method_16436(var5, var8.field_1350, var43.field_1350);
                     double var50 = var30.field_1352 - var44;
                     double var52 = var30.field_1351 - var46;
                     double var54 = var30.field_1350 - var48;
                     double var56 = Math.sqrt(var50 * var50 + var54 * var54);
                     if (var56 > 0.05) {
                        float var58 = (float)(class_3532.method_15349(var54, var50) * (180.0 / Math.PI)) - 90.0F;
                        float var59 = class_3532.method_15363((float)(-(class_3532.method_15349(var52, var56) * (180.0 / Math.PI))), -25.0F, 30.0F);
                        float var60 = class_3532.method_17821(var5, var7.method_19330(), var58);
                        float var61 = class_3532.method_16439(var5, var7.method_19329(), var59);
                        if (var5 > 0.08F) {
                           this.field_18719 = true;
                        }

                        this.method_19327(var44, var46, var48);
                        this.method_19325(var60, var61);
                     }
                  }
               }
            }
         }
      }
   }
}
