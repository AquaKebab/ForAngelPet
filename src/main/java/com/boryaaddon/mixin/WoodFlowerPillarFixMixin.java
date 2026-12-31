package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFoliageHelper;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Wood;
import net.donila.friend.wood.Request;
import net.donila.friend.wood.Trees;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wood.class, remap = false)
public final class WoodFlowerPillarFixMixin {
   @Redirect(
      target = {
            @Desc(value = "прыжок", args = {BoryaEntity.class, class_3218.class, Request.class}),
            @Desc(value = "мостик", args = {BoryaEntity.class, class_3218.class, Request.class}, ret = boolean.class),
            @Desc(value = "мягкое", args = {class_3218.class, class_2338.class, class_2680.class}, ret = boolean.class)
      },
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_2680;method_45474()Z"),
      remap = false
   )
   private static boolean boryaaddon$allowClearingFlowersAndPetals(class_2680 var0) {
      return BoryaFoliageHelper.canReplaceForPillarOrWood(var0);
   }

   @Inject(
      target = @Desc(value = "выбрать", args = {BoryaEntity.class, class_3218.class, Request.class, List.class}, ret = Trees.Дерево.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$preferNearbyTreeOverCrossMapSpecies(
      BoryaEntity var1, class_3218 var2, Request var3, List<Trees.Дерево> var4, CallbackInfoReturnable<Trees.Дерево> var5
   ) {
      try {
         Trees.Дерево var6 = (Trees.Дерево)var5.getReturnValue();
         if (var1 == null || var3 == null || var4 == null || var4.size() < 2) {
            return;
         }

         double var7 = var6 != null && var6.низ() != null
            ? Math.sqrt(var1.method_5649(var6.низ().method_10263() + 0.5, var6.низ().method_10264(), var6.низ().method_10260() + 0.5))
            : 999.0;
         if (var7 <= 12.0) {
            return;
         }

         Trees.Дерево var9 = null;
         double var10 = Double.MAX_VALUE;

         for (Trees.Дерево var13 : var4) {
            if (var13 != null && var13.низ() != null && (var3.нельзя == null || !var3.нельзя.contains(var13.низ().method_10063()))) {
               boolean var14 = false;
               if (var3.нельзя != null && var13.брёвна() != null) {
                  for (class_2338 var16 : var13.брёвна()) {
                     if (var3.нельзя.contains(var16.method_10063())) {
                        var14 = true;
                        break;
                     }
                  }
               }

               if (!var14) {
                  double var18 = Math.sqrt(var1.method_5649(var13.низ().method_10263() + 0.5, var13.низ().method_10264(), var13.низ().method_10260() + 0.5));
                  if (var18 < var10) {
                     var10 = var18;
                     var9 = var13;
                  }
               }
            }
         }

         if (var9 != null && var9 != var6 && var10 <= 24.0 && var7 - var10 >= 8.0) {
            var5.setReturnValue(var9);
         }
      } catch (Throwable var17) {
      }
   }
}
