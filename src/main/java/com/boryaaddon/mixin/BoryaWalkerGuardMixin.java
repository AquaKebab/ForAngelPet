package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_5134;
import net.minecraft.class_5132.class_5133;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WalkerEntity.class, remap = false)
public abstract class BoryaWalkerGuardMixin {
   @Shadow(remap = false)
   private class_2338 opened;
   @Shadow(remap = false)
   private int turning;

   @Inject(target = @Desc(value = "open", args = {class_2338.class, class_2350.class}, ret = void.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardFenceGateOpen(class_2338 var1, class_2350 var2, CallbackInfo var3) {
      if (this instanceof BoryaEntity var4 && var4.method_37908() instanceof class_3218 var5 && CoreBugFixHooks.shouldBlockWalkerGateOpen(var4, var5, var1)) {
         var3.cancel();
      }
   }

   @Inject(method = "closeUp()Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$guardFenceGateClose(CallbackInfoReturnable<Boolean> var1) {
      if (this.opened != null) {
         if (this instanceof BoryaEntity var2
            && var2.method_37908() instanceof class_3218 var3
            && CoreBugFixHooks.shouldHandoffWalkerGateClose(var2, var3, this.opened)) {
            this.opened = null;
            this.turning = 0;
            var1.setReturnValue(false);
         }
      }
   }

   @Inject(
      target = @Desc(value = "выкапывать", args = {class_2338.class, class_2680.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$guardUnrequestedBreak(class_2338 var1, class_2680 var2, CallbackInfo var3) {
      if (this instanceof BoryaEntity var4
         && var4.method_37908() instanceof class_3218 var5
         && CoreBugFixHooks.shouldBlockUnrequestedBreak(var4, var5, var1, var2)) {
         var3.cancel();
      }
   }

   @Inject(method = "createAttributes()Lnet/minecraft/class_5132$class_5133;", at = @At("RETURN"), remap = false)
   private static void boryaaddon$ensureAttackAttributes(CallbackInfoReturnable<class_5133> var0) {
      class_5133 var1 = (class_5133)var0.getReturnValue();
      if (var1 != null) {
         var1.method_26868(class_5134.field_23721, 2.0);
         var1.method_26868(class_5134.field_23722, 0.0);
      }
   }
}
