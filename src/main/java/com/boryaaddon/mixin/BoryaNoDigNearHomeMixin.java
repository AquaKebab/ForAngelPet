package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.ЗапасБлоков;
import net.minecraft.class_2248;
import net.minecraft.class_2304;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2587;
import net.minecraft.class_2595;
import net.minecraft.class_2609;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3719;
import net.minecraft.class_2338.class_2339;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ЗапасБлоков.class, remap = false)
public abstract class BoryaNoDigNearHomeMixin {
   private static final double HOME_KEEP_OUT_RADIUS_SQ = 576.0;

   @Inject(
      target = @Desc(value = "можноТутГде", args = {class_3218.class, BoryaEntity.class, class_2338.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigHereNearHome(class_3218 var1, BoryaEntity var2, class_2338 var3, CallbackInfoReturnable<Boolean> var4) {
      if (isTooCloseToHomeOrBase(var1, var2, null, var3)) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "считатьРядом", args = {class_3218.class, BoryaEntity.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigNearbyAtHome(class_3218 var1, BoryaEntity var2, long var3, CallbackInfoReturnable<Boolean> var5) {
      if (var2 != null && isTooCloseToHomeOrBase(var1, var2, null, var2.method_24515())) {
         var5.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "считатьУВхода", args = {class_3218.class, BoryaEntity.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$forbidDigAtEntranceNearHome(class_3218 var1, BoryaEntity var2, CallbackInfoReturnable<Boolean> var3) {
      if (var2 != null && isTooCloseToHomeOrBase(var1, var2, null, var2.method_24515())) {
         var3.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "найтиМесто", args = {class_3218.class, BoryaEntity.class, HomeMemory.Дом.class, class_2338.class}, ret = class_2338.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$rejectDigSpotNearHome(
      class_3218 var1, BoryaEntity var2, HomeMemory.Дом var3, class_2338 var4, CallbackInfoReturnable<class_2338> var5
   ) {
      class_2338 var6 = (class_2338)var5.getReturnValue();
      if (var6 != null && isTooCloseToHomeOrBase(var1, var2, var3, var6)) {
         var5.setReturnValue(null);
      }
   }

   private static boolean isTooCloseToHomeOrBase(class_3218 var0, BoryaEntity var1, HomeMemory.Дом var2, class_2338 var3) {
      if (var0 != null && var3 != null) {
         HomeMemory.Дом var4 = var2;
         if (var4 == null && var1 != null && var1.дом() != null) {
            var4 = var1.дом().дом();
         }

         if (var4 != null) {
            double var5 = var3.method_10263() + 0.5 - var4.x();
            double var7 = var3.method_10260() + 0.5 - var4.z();
            if (var5 * var5 + var7 * var7 <= 576.0) {
               return true;
            }
         }

         for (class_3222 var6 : var0.method_18456()) {
            if (var6 != null && var6.method_26280() != null && var0.method_27983().equals(var6.method_26281())) {
               class_2338 var13 = var6.method_26280();
               double var8 = var3.method_10263() - var13.method_10263();
               double var10 = var3.method_10260() - var13.method_10260();
               if (var8 * var8 + var10 * var10 <= 576.0) {
                  return true;
               }
            }
         }

         return hasBaseStationNearby(var0, var3);
      } else {
         return false;
      }
   }

   private static boolean hasBaseStationNearby(class_3218 var0, class_2338 var1) {
      class_2338 var2 = CoreBugFixHooks.findBlockEntityNearby(
         var0,
         var1,
         12,
         3,
         5,
         var0x -> var0x instanceof class_2587 || var0x instanceof class_2595 || var0x instanceof class_3719 || var0x instanceof class_2609
      );
      if (var2 != null) {
         return true;
      }

      class_2339 var3 = new class_2339();
      int var4 = var1.method_10263();
      int var5 = var1.method_10264();
      int var6 = var1.method_10260();

      for (byte var7 = -10; var7 <= 10; var7 += 2) {
         for (byte var8 = -10; var8 <= 10; var8 += 2) {
            for (byte var9 = -2; var9 <= 4; var9 += 2) {
               var3.method_10103(var4 + var7, var5 + var9, var6 + var8);
               if (var0.method_8477(var3)) {
                  class_2248 var10 = var0.method_8320(var3).method_26204();
                  if (var10 instanceof class_2304 || var10 instanceof class_2323) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }
}
