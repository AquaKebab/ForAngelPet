package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFoliageHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.donila.friend.task.Pillar", remap = false)
public final class PillarFlowerFixMixin {
   @Redirect(
      target = @Desc(value = "прыжок", args = {BoryaEntity.class, ServerLevel.class, long.class}, ret = boolean.class),
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;canBeReplaced()Z"),
      remap = false
   )
   private static boolean boryaaddon$allowClearingFlowersInPillarJump(BlockState var0) {
      return BoryaFoliageHelper.canReplaceForPillarOrWood(var0);
   }
}
