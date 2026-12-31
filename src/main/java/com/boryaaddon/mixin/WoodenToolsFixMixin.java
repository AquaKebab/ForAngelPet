package com.boryaaddon.mixin;

import com.boryaaddon.ai.ToolCheckHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ДеревянныеВещи.class, remap = false)
public final class WoodenToolsFixMixin {
   @Inject(
      target = @Desc(value = "какаяНужна", args = {BoryaEntity.class, ДеревянныеВещи.Вещь.class}, ret = ДеревянныеВещи.Ступень.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private static void boryaaddon$skipIfToolAlreadyInBag(BoryaEntity var0, ДеревянныеВещи.Вещь var1, CallbackInfoReturnable<ДеревянныеВещи.Ступень> var2) {
      if (var0 != null && var1 != null) {
         byte var3 = 1;
         if (ЖелезныеВещи.нужнаЖелезная(var0, var1) && ЖелезныеВещи.цель(var0, var1)) {
            var3 = 3;
         } else {
            ДеревянныеВещи.Ступень var4 = ДеревянныеВещи.лучшая(var1);
            if (var4 == ДеревянныеВещи.Ступень.КАМЕНЬ) {
               var3 = 2;
            } else {
               if (var4 != ДеревянныеВещи.Ступень.ДЕРЕВО) {
                  return;
               }

               var3 = 1;
            }
         }

         byte var6 = var3;
         if (ToolCheckHelper.hasWorkingItem(
            var0, var2x -> var2x != null && !var2x.method_7960() && var1.этоОна(var2x) && ToolCheckHelper.toolTierRank(var2x) >= var6
         )) {
            var2.setReturnValue((ДеревянныеВещи.Ступень)null);
         }
      }
   }
}
