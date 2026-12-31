package com.boryaaddon.mixin;

import net.donila.friend.move.Terrain;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_2533;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2760;
import net.minecraft.class_3481;
import net.minecraft.class_3486;
import net.minecraft.class_2338.class_2339;
import net.minecraft.class_2350.class_2351;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Terrain.class, priority = 1100, remap = false)
public abstract class BoryaTrapdoorTerrainMixin {
   private static boolean boryaaddon$isPassableWoodenTrapdoor(class_1922 var0, class_2338 var1, class_2680 var2) {
      if (var0 != null && var1 != null && var2 != null && var2.method_26204() instanceof class_2533 && var2.method_26164(class_3481.field_15491)) {
         if (var2.method_26227().method_15767(class_3486.field_15518)) {
            return false;
         } else {
            return var2.method_28498(class_2533.field_11631) && var2.method_11654(class_2533.field_11631)
               ? true
               : var2.method_28498(class_2533.field_11625)
                  && var2.method_11654(class_2533.field_11625) == class_2760.field_12619
                  && var0.method_8320(var1.method_10074()).method_26164(class_3481.field_22414);
         }
      } else {
         return false;
      }
   }

   @Inject(
      target = @Desc(value = "passable", args = {class_1922.class, class_2338.class, class_2680.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowWoodenTrapdoorPassable(class_1922 var0, class_2338 var1, class_2680 var2, CallbackInfoReturnable<Boolean> var3) {
      if (boryaaddon$isPassableWoodenTrapdoor(var0, var1, var2)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(
      target = @Desc(value = "enters", args = {class_1922.class, class_2338.class, double.class, class_2680.class}, ret = boolean.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$allowWoodenTrapdoorHeadroom(
      class_1922 var0, class_2338 var1, double var2, class_2680 var4, CallbackInfoReturnable<Boolean> var5
   ) {
      if (!Boolean.TRUE.equals(var5.getReturnValue()) && var0 != null && var1 != null && var4 != null) {
         class_2339 var6 = new class_2339();
         boolean var7 = false;
         int var8 = var1.method_10263();
         int var9 = var1.method_10260();

         for (int var10 = var1.method_10264() + 1; var10 < var2; var10++) {
            var6.method_10103(var8, var10, var9);
            if (var0.method_8320(var6).method_26204() instanceof class_2533) {
               var7 = true;
               break;
            }
         }

         if (var7) {
            if (Terrain.passable(var0, var1, var4)) {
               boolean var16 = false;

               for (int var11 = var1.method_10264() + 1; var11 < var2; var11++) {
                  var6.method_10103(var8, var11, var9);
                  class_2680 var12 = var0.method_8320(var6);
                  if (Terrain.burning(var0, var6) || Terrain.ранит(var0, var6)) {
                     return;
                  }

                  if (!var12.method_26215() && !var12.method_26164(class_3481.field_22414) && !Terrain.openableDoor(var12)) {
                     if (!var12.method_26227().method_15769() && var12.method_26227().method_15767(class_3486.field_15518)) {
                        return;
                     }

                     if (var12.method_26204() instanceof class_2533
                        && var12.method_26164(class_3481.field_15491)
                        && !var12.method_26227().method_15767(class_3486.field_15518)) {
                        var16 = true;
                     } else {
                        if (!var12.method_26227().method_15769() && !var12.method_26227().method_15767(class_3486.field_15517)) {
                           return;
                        }

                        class_265 var13 = var12.method_26220(var0, var6);
                        if (!var13.method_1110()) {
                           double var14 = var13.method_1091(class_2351.field_11052);
                           if (var14 < var2 - var11) {
                              return;
                           }
                        }
                     }
                  }
               }

               if (var16) {
                  var5.setReturnValue(true);
               }
            }
         }
      }
   }
}
