package com.boryaaddon.mixin;

import java.util.List;
import net.donila.friend.home.Placed;
import net.minecraft.class_2338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Placed.class, remap = false)
public abstract class BoryaPlacedFreshFixMixin {
   @Inject(target = @Desc(value = "свежие", args = {class_2338.class, int.class, long.class}, ret = List.class), at = @At("RETURN"), remap = false)
   private void boryaaddon$filterBrokenFromFresh(class_2338 var1, int var2, long var3, CallbackInfoReturnable<List<class_2338>> var5) {
      List var6 = (List)var5.getReturnValue();
      if (var6 != null && !var6.isEmpty()) {
         Placed var7 = (Placed)this;
         var6.removeIf(var1x -> var1x == null || !var7.есть(var1x));
      }
   }
}
