package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Поесть", priority = 1200, remap = false)
public abstract class BoryaFoodAllowMixin {
   @Inject(target = @Desc(value = "особая", args = ItemStack.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$allowStewAndGoldenApples(ItemStack var0, CallbackInfoReturnable<Boolean> var1) {
      if (var0 != null && !var0.isEmpty()) {
         if (var0.is(Items.SUSPICIOUS_STEW)) {
            var1.setReturnValue(false);
         } else if (var0.is(Items.GOLDEN_APPLE) || var0.is(Items.ENCHANTED_GOLDEN_APPLE)) {
            var1.setReturnValue(true);
         }
      }
   }

   @Inject(target = @Desc(value = "еды", args = BoryaEntity.class, ret = int.class), at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$countGoldenApplesAsFood(BoryaEntity var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 != null && var1 != null) {
         Container var2 = var0.bag();
         if (var2 != null) {
            int var3 = 0;

            for (int var4 = 0; var4 < var2.getContainerSize(); var4++) {
               ItemStack var5 = var2.getItem(var4);
               if (!var5.isEmpty()
                  && (var5.is(Items.GOLDEN_APPLE) || var5.is(Items.ENCHANTED_GOLDEN_APPLE) || var5.is(Items.CAKE))) {
                  var3 += var5.getCount();
               }
            }

            if (var3 > 0) {
               var1.setReturnValue((Integer)var1.getReturnValue() + var3);
            }
         }
      }
   }
}
