package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFoliageHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.donila.friend.task.Pillar", remap = false)
public final class PillarFlowerFixMixin {
   @Redirect(
      target = @Desc(value = "прыжок", args = {BoryaEntity.class, class_3218.class, long.class}, ret = boolean.class),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_2680;method_45474()Z"),
      remap = false
   )
   private static boolean boryaaddon$allowClearingFlowersInPillarJump(class_2680 var0) {
      return BoryaFoliageHelper.canReplaceForPillarOrWood(var0);
   }
}
