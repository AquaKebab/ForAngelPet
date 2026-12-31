package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaMultiplayerHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1657;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.task.Foe", priority = 1200, remap = false)
public abstract class BoryaFoeOwnerMixin {
   @Inject(
      target = @Desc(value = "игрок", args = {BoryaEntity.class, double.class}, ret = class_1657.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private static void boryaaddon$restrictFoeOwner(BoryaEntity var0, double var1, CallbackInfoReturnable<class_1657> var3) {
      if (var0 != null
         && var0.method_37908() instanceof class_3218 var4
         && !BoryaMultiplayerHelper.isSharedSingleMode(var4.method_8503())
         && BoryaMultiplayerHelper.getOwnerUuid(var0) != null) {
         var3.setReturnValue(BoryaMultiplayerHelper.resolveTargetPlayerForBorya(var4, var0, var1));
      }
   }

   @Inject(target = @Desc(value = "прячетсяЗа", args = BoryaEntity.class, ret = class_1657.class), at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$keepMobAggroIfHidingBehindCreative(BoryaEntity var0, CallbackInfoReturnable<class_1657> var1) {
      class_1657 var2 = (class_1657)var1.getReturnValue();
      if (var2 != null && !var2.method_33190()) {
         var1.setReturnValue(null);
      }
   }
}
