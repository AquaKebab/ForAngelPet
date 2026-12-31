package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.task.Лишнее;
import net.minecraft.class_1258;
import net.minecraft.class_1263;
import net.minecraft.class_1799;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Лишнее", priority = 1200, remap = false)
public final class BoryaSmartChestMixin {
   @Inject(
      target = @Desc(value = "сундук", args = {BoryaEntity.class, class_3218.class, double.class}, ret = class_2338.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$pickSmartestChest(BoryaEntity var0, class_3218 var1, double var2, CallbackInfoReturnable<class_2338> var4) {
      if (var0 != null && var1 != null && var0.bag() != null) {
         int[] var5 = Лишнее.своё(var0);
         class_1263 var6 = var0.bag();
         class_1799 var7 = class_1799.field_8037;
         int var8 = 0;

         for (int var9 = 0; var9 < Math.min(27, var6.method_5439()); var9++) {
            class_1799 var10 = var6.method_5438(var9);
            if (var10 != null && !var10.method_7960()) {
               int var11 = var10.method_7947() - (var9 < var5.length ? var5[var9] : 0);
               if (var11 > var8) {
                  var8 = var11;
                  var7 = var10.method_46651(var11);
               }
            }
         }

         if (!var7.method_7960()) {
            HomeMemory.Дом var15 = var0.дом() != null ? var0.дом().дом() : null;
            if (var15 != null) {
               List var16 = BoryaSmartChestHelper.scanChests(var1, var0.method_24515());
               if (!var16.isEmpty()) {
                  double var17 = var2 * var2;
                  List var13 = var16.stream()
                     .filter(var3 -> var0.method_24515().method_10262(var3) <= var17)
                     .filter(var1x -> var1.method_8320(var1x).method_26204() instanceof class_2281)
                     .filter(var1x -> !Box.trapped(var1, var1x))
                     .filter(var1x -> !BoryaSmartChestHelper.isChestProtected(var1, var1x))
                     .filter(var1x -> BoryaBed.вДоме(var15, var1x))
                     .toList();
                  if (!var13.isEmpty()) {
                     class_2338 var14 = BoryaSmartChestHelper.findBestChestForItem(var0, var1, var7, var13);
                     if (var14 != null) {
                        var4.setReturnValue(var14);
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(
      target = @Desc(value = "положить", args = {BoryaEntity.class, class_1263.class}, ret = int.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$depositOnlyMatchingAndSort(BoryaEntity var0, class_1263 var1, CallbackInfoReturnable<Integer> var2) {
      if (var0 != null && var1 != null && var0.bag() != null && var0.method_37908() instanceof class_3218 var3) {
         class_2338 var13 = resolvePosNearBorya(var3, var0, var1);
         if (var13 != null && BoryaSmartChestHelper.isChestProtected(var3, var13)) {
            var2.setReturnValue(0);
         } else {
            List var5 = var13 != null ? BoryaSmartChestHelper.scanChests(var3, var0.method_24515()) : List.of();
            class_1263 var6 = var0.bag();
            int[] var7 = Лишнее.своё(var0);
            int var8 = 0;

            for (int var9 = 0; var9 < Math.min(27, var6.method_5439()); var9++) {
               class_1799 var10 = var6.method_5438(var9);
               if (var10 != null && !var10.method_7960()) {
                  int var11 = var10.method_7947() - (var9 < var7.length ? var7[var9] : 0);
                  if (var11 > 0 && (var13 == null || var5.size() <= 1 || BoryaSmartChestHelper.doesItemBelongInChest(var0, var3, var13, var10, var5))) {
                     int var12 = putIntoChest(var1, var10, var11);
                     if (var12 > 0) {
                        var10.method_7934(var12);
                        if (var10.method_7960()) {
                           var6.method_5447(var9, class_1799.field_8037);
                        }

                        var8 += var12;
                     }
                  }
               }
            }

            if (var8 == 0) {
               for (int var14 = 0; var14 < Math.min(27, var6.method_5439()); var14++) {
                  class_1799 var15 = var6.method_5438(var14);
                  if (var15 != null && !var15.method_7960()) {
                     int var16 = var15.method_7947() - (var14 < var7.length ? var7[var14] : 0);
                     if (var16 > 0) {
                        int var17 = putIntoChest(var1, var15, var16);
                        if (var17 > 0) {
                           var15.method_7934(var17);
                           if (var15.method_7960()) {
                              var6.method_5447(var14, class_1799.field_8037);
                           }

                           var8 += var17;
                        }
                     }
                  }
               }
            }

            if (var8 > 0) {
               BoryaSmartChestHelper.compactAndSortContainer(var1);
               var6.method_5431();
               var1.method_5431();
            }

            var2.setReturnValue(var8);
         }
      }
   }

   private static int putIntoChest(class_1263 var0, class_1799 var1, int var2) {
      class_1799 var3 = var1.method_46651(var2);

      for (int var4 = 0; var4 < var0.method_5439() && !var3.method_7960(); var4++) {
         class_1799 var5 = var0.method_5438(var4);
         int var6 = Math.min(var5.method_7914(), var0.method_5444());
         if (!var5.method_7960() && class_1799.method_31577(var5, var3) && var5.method_7947() < var6 && var0.method_5437(var4, var3)) {
            int var7 = Math.min(var6 - var5.method_7947(), var3.method_7947());
            var5.method_7933(var7);
            var3.method_7934(var7);
         }
      }

      for (int var8 = 0; var8 < var0.method_5439() && !var3.method_7960(); var8++) {
         if (var0.method_5438(var8).method_7960() && var0.method_5437(var8, var3)) {
            int var9 = Math.min(var3.method_7914(), Math.min(var0.method_5444(), var3.method_7947()));
            var0.method_5447(var8, var3.method_7971(var9));
         }
      }

      return var2 - var3.method_7947();
   }

   private static class_2338 resolvePosNearBorya(class_3218 var0, BoryaEntity var1, class_1263 var2) {
      if (var2 instanceof class_2586 var11) {
         return var11.method_11016();
      } else {
         if (var2 instanceof class_1258 var3) {
            class_2338 var4 = var1.method_24515();

            for (int var5 = -5; var5 <= 5; var5++) {
               for (int var6 = -3; var6 <= 3; var6++) {
                  for (int var7 = -5; var7 <= 5; var7++) {
                     class_2338 var8 = var4.method_10069(var5, var6, var7);
                     if (var0.method_8477(var8) && var0.method_8321(var8) instanceof class_1263 var10 && var3.method_5405(var10)) {
                        return var8;
                     }
                  }
               }
            }
         }

         return null;
      }
   }
}
