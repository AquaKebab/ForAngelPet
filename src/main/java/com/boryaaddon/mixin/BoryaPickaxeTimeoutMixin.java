package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartMineHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.task.Кирка", remap = false)
public abstract class BoryaPickaxeTimeoutMixin {
   @Shadow(remap = false)
   abstract void отложить(class_2338 var1);

   @Shadow(remap = false)
   abstract void недостать(class_3218 var1, class_2338 var2);

   @Inject(method = "tick(Lnet/donila/friend/entity/BoryaEntity;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$deferStuckTargetFromWatchdog(BoryaEntity var1, CallbackInfo var2) {
      class_2338 var3 = BoryaSmartMineHelper.pollKirkaDefer(var1);
      if (var3 != null && var1 != null && var1.method_37908() instanceof class_3218 var4) {
         this.отложить(var3);
         this.недостать(var4, var3);
      }
   }
}
