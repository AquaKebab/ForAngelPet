package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaBaseFixesHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeEvents;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HomeEvents.class, remap = false)
public abstract class BoryaHomeEventsFixMixin {
   @Inject(
      target = @Desc(value = "пунктПервый", args = {BoryaEntity.class, class_3218.class, List.class, long.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$blockHomeStartWhileBreaking(BoryaEntity var1, class_3218 var2, List<?> var3, long var4, CallbackInfoReturnable<Boolean> var6) {
      if (BoryaBaseFixesHelper.hasManualHome(var1) || CoreBugFixHooks.shouldBlockHomeStartWhileBreaking(var1, var2, var4)) {
         var6.setReturnValue(Boolean.FALSE);
      }
   }
}
