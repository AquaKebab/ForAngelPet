package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFollowHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.compat.BoryaModCompatHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2199;
import net.minecraft.class_2238;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2260;
import net.minecraft.class_2281;
import net.minecraft.class_2304;
import net.minecraft.class_2315;
import net.minecraft.class_2323;
import net.minecraft.class_2331;
import net.minecraft.class_2336;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2363;
import net.minecraft.class_2377;
import net.minecraft.class_2387;
import net.minecraft.class_2459;
import net.minecraft.class_2480;
import net.minecraft.class_2527;
import net.minecraft.class_2533;
import net.minecraft.class_2680;
import net.minecraft.class_3708;
import net.minecraft.class_3709;
import net.minecraft.class_3715;
import net.minecraft.class_3749;
import net.minecraft.class_3922;
import net.minecraft.class_4969;
import net.minecraft.class_5544;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = class_1937.class, priority = 1200, remap = false)
public abstract class BoryaProtectHomeBlocksMixin {
   @Inject(method = "method_30093(Lnet/minecraft/class_2338;ZLnet/minecraft/class_1297;I)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$protectHomeStationsAndTorches(class_2338 var1, boolean var2, class_1297 var3, int var4, CallbackInfoReturnable<Boolean> var5) {
      if (var3 instanceof BoryaEntity var6 && var1 != null) {
         class_1937 var7 = (class_1937)this;
         if (BoryaFollowHelper.isComeHereHoldActive(var6)) {
            try {
               var7.method_8517(var6.method_5628(), var1, -1);
            } catch (Throwable var12) {
            }

            var5.setReturnValue(false);
         } else {
            double var8 = var6.method_33571().method_1028(var1.method_10263() + 0.5, var1.method_10264() + 0.5, var1.method_10260() + 0.5);
            if (var8 > 72.25) {
               try {
                  var7.method_8517(var6.method_5628(), var1, -1);
               } catch (Throwable var13) {
               }

               CoreBugFixHooks.abortStaleRemoteBreakTask(var6, var1);
               var5.setReturnValue(false);
            } else {
               class_2680 var10 = var7.method_8320(var1);
               if (isProtectedBlockForBorya(var10) || CoreBugFixHooks.isForbiddenHardBlockForAutoDig(var7, var6, var1)) {
                  try {
                     var7.method_8517(var6.method_5628(), var1, -1);
                  } catch (Throwable var14) {
                  }

                  var5.setReturnValue(false);
               }
            }
         }
      }
   }

   private static boolean isProtectedBlockForBorya(class_2680 var0) {
      if (var0 != null && !var0.method_26215()) {
         class_2248 var1 = var0.method_26204();
         if (var1 instanceof class_2244
            || var1 instanceof class_2363
            || var1 instanceof class_2304
            || var1 instanceof class_2281
            || var1 instanceof class_3708
            || var1 instanceof class_2480
            || var1 instanceof class_2336
            || var1 instanceof class_2377
            || var1 instanceof class_2315
            || var1 instanceof class_2527
            || var1 instanceof class_2459
            || var1 instanceof class_3749
            || var1 instanceof class_3922
            || var1 instanceof class_5544
            || var1 instanceof class_2199
            || var1 instanceof class_2331
            || var1 instanceof class_2260
            || var1 instanceof class_3715
            || var1 instanceof class_2387
            || var1 instanceof class_3709
            || var1 instanceof class_2238
            || var1 instanceof class_4969
            || var1 instanceof class_2323
            || var1 instanceof class_2533
            || var1 instanceof class_2349) {
            return true;
         } else {
            return var1 != class_2246.field_16329
                  && var1 != class_2246.field_16336
                  && var1 != class_2246.field_16331
                  && var1 != class_2246.field_10083
                  && var1 != class_2246.field_16335
                  && var1 != class_2246.field_16337
                  && var1 != class_2246.field_23261
                  && var1 != class_2246.field_10179
                  && var1 != class_2246.field_10171
                  && var1 != class_2246.field_10174
                  && var1 != class_2246.field_22122
                  && var1 != class_2246.field_10455
               ? BoryaModCompatHelper.isProtectedModdedBlock(var0)
               : true;
         }
      } else {
         return false;
      }
   }
}
