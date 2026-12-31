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

@Mixin(value = ЖелезныеВещи.class, remap = false)
public final class IronToolsFixMixin {
   @Inject(
      target = @Desc(value = "нужнаЖелезная", args = {BoryaEntity.class, ДеревянныеВещи.Вещь.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true
   )
   private static void boryaaddon$skipIronCraftIfAlreadyHasTool(BoryaEntity var0, ДеревянныеВещи.Вещь var1, CallbackInfoReturnable<Boolean> var2) {
      if (var0 != null
         && var1 != null
         && ToolCheckHelper.hasWorkingItem(
            var0, var1x -> var1x != null && !var1x.method_7960() && var1.этоОна(var1x) && ToolCheckHelper.toolTierRank(var1x) >= 3
         )) {
         var2.setReturnValue(false);
      }
   }
}
