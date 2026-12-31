package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import java.util.Map;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_3675.class_306;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_304.class, remap = false)
public abstract class BoryaTaczKeyFixMixin {
   @Shadow(remap = false)
   @Final
   private static Map<String, class_304> field_1657;
   @Shadow(remap = false)
   @Final
   private static Map<class_306, class_304> field_1658;
   @Shadow(remap = false)
   private class_306 field_1655;
   @Shadow(remap = false)
   private int field_1661;

   @Unique
   private static boolean boryaaddon$isTaczKeyName(String var0) {
      return var0 != null && var0.startsWith("key.tacz.");
   }

   @Unique
   private static boolean boryaaddon$isPlayerHoldingGun() {
      class_310 var0 = class_310.method_1551();
      return var0 != null && var0.field_1724 != null && BoryaTaczCompatHelper.isGun(var0.field_1724.method_6047());
   }

   @Unique
   private static boolean boryaaddon$isTaczSharedKey(class_306 var0, class_304 var1) {
      if (var0 != null && !var0.equals(class_3675.field_16237)) {
         if (var1 != null && boryaaddon$isTaczKeyName(var1.method_1431())) {
            return true;
         }

         if (field_1657 == null) {
            return false;
         }

         for (class_304 var3 : field_1657.values()) {
            if (var3 != null && var3 != var1) {
               class_306 var4 = ((BoryaTaczKeyFixMixin)var3).field_1655;
               if (var0.equals(var4) && boryaaddon$isTaczKeyName(var3.method_1431())) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Unique
   private static boolean boryaaddon$shouldForwardTo(class_304 var0, boolean var1, boolean var2) {
      if (var2) {
         return true;
      }

      String var3 = var0.method_1431();
      return !boryaaddon$isTaczKeyName(var3) && !"key.attack".equals(var3) && !"key.use".equals(var3) ? !var1 : true;
   }

   @Inject(method = "method_1420(Lnet/minecraft/class_3675$class_306;)V", at = @At("TAIL"), require = 0, remap = false)
   private static void boryaaddon$forwardTaczSharedClick(class_306 var0, CallbackInfo var1) {
      if (BoryaTaczCompatHelper.isTaczLoaded() && field_1657 != null && field_1658 != null) {
         class_304 var2 = field_1658.get(var0);
         if (boryaaddon$isTaczSharedKey(var0, var2)) {
            boolean var3 = boryaaddon$isPlayerHoldingGun();

            for (class_304 var5 : field_1657.values()) {
               if (var5 != null && var5 != var2) {
                  BoryaTaczKeyFixMixin var6 = (BoryaTaczKeyFixMixin)var5;
                  if (var0.equals(var6.field_1655) && boryaaddon$shouldForwardTo(var5, var3, false)) {
                     var6.field_1661++;
                  }
               }
            }
         }
      }
   }

   @Inject(method = "method_1416(Lnet/minecraft/class_3675$class_306;Z)V", at = @At("TAIL"), require = 0, remap = false)
   private static void boryaaddon$forwardTaczSharedSet(class_306 var0, boolean var1, CallbackInfo var2) {
      if (BoryaTaczCompatHelper.isTaczLoaded() && field_1657 != null && field_1658 != null) {
         class_304 var3 = field_1658.get(var0);
         if (boryaaddon$isTaczSharedKey(var0, var3)) {
            boolean var4 = var1 && boryaaddon$isPlayerHoldingGun();

            for (class_304 var6 : field_1657.values()) {
               if (var6 != null && var6 != var3) {
                  BoryaTaczKeyFixMixin var7 = (BoryaTaczKeyFixMixin)var6;
                  if (var0.equals(var7.field_1655) && boryaaddon$shouldForwardTo(var6, var4, !var1)) {
                     var6.method_23481(var1);
                  }
               }
            }
         }
      }
   }
}
