package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBaseFixesHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДеревянныеВещи;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ДеревянныеВещи.class, priority = 1100, remap = false)
public abstract class BoryaCraftingTableChestMixin {
   @Inject(
      target = @Desc(value = "сделатьВерстак", args = {BoryaEntity.class, ServerLevel.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$reuseChestCraftingTable(BoryaEntity var0, ServerLevel var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null && var1 != null) {
         if (ДеревянныеВещи.верстакВМешке(var0) || BoryaBaseFixesHelper.tryTakeCraftingTableFromNearbyChest(var0, var1)) {
            var2.setReturnValue(true);
         }
      }
   }
}
