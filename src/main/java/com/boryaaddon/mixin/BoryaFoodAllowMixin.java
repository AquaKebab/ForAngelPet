package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Поесть", priority = 1200, remap = false)
public abstract class BoryaFoodAllowMixin {
   @Inject(target = @Desc(value = "особая", args = class_1799.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$allowStewAndGoldenApples(class_1799 var0, CallbackInfoReturnable<Boolean> var1) {
      if (var0 != null && !var0.method_7960()) {
         if (var0.method_31574(class_1802.field_8766)) {
            var1.setReturnValue(false);
         } else if (var0.method_31574(class_1802.field_8463) || var0.method_31574(class_1802.field_8367)) {
            var1.setReturnValue(true);
         }
      }
   }

   @Inject(target = @Desc(value = "еды", args = BoryaEntity.class, ret = int.class), at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$countGoldenApplesAsFood(BoryaEntity var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 != null && var1 != null) {
         class_1263 var2 = var0.bag();
         if (var2 != null) {
            int var3 = 0;

            for (int var4 = 0; var4 < var2.method_5439(); var4++) {
               class_1799 var5 = var2.method_5438(var4);
               if (!var5.method_7960()
                  && (var5.method_31574(class_1802.field_8463) || var5.method_31574(class_1802.field_8367) || var5.method_31574(class_1802.field_17534))) {
                  var3 += var5.method_7947();
               }
            }

            if (var3 > 0) {
               var1.setReturnValue((Integer)var1.getReturnValue() + var3);
            }
         }
      }
   }
}
