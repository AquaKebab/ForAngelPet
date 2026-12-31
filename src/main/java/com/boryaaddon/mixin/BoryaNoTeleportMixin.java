package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Teleport;
import net.minecraft.class_1657;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Teleport.class, priority = 1200, remap = false)
public abstract class BoryaNoTeleportMixin {
   @Inject(method = "tick(Lnet/donila/friend/entity/BoryaEntity;)V", at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$blockAutoTeleportTick(BoryaEntity var0, CallbackInfo var1) {
      if (CoreBugFixHooks.isAutoTeleportDisabled(var0, null)) {
         var1.cancel();
      }
   }

   @Inject(
      target = @Desc(value = "поближе", args = {BoryaEntity.class, class_1657.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockAutoTeleportCloser(BoryaEntity var0, class_1657 var1, CallbackInfoReturnable<Boolean> var2) {
      if (CoreBugFixHooks.isAutoTeleportDisabled(var0, var1)) {
         var2.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "заСпину", args = {BoryaEntity.class, class_1657.class, double.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockAutoTeleportBehind(BoryaEntity var0, class_1657 var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      if (CoreBugFixHooks.isAutoTeleportDisabled(var0, var1)) {
         var4.setReturnValue(false);
      }
   }

   @Inject(
      target = @Desc(value = "кТебеНетДороги", args = {BoryaEntity.class, class_1657.class, String.class}, ret = boolean.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$blockAutoTeleportNoPath(BoryaEntity var0, class_1657 var1, String var2, CallbackInfoReturnable<Boolean> var3) {
      if (CoreBugFixHooks.isAutoTeleportDisabled(var0, var1)) {
         var3.setReturnValue(false);
      }
   }
}
