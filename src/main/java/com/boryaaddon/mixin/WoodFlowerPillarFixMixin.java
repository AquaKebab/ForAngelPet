package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaFoliageHelper;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Wood;
import net.donila.friend.wood.Request;
import net.donila.friend.wood.Trees;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wood.class, remap = false)
public final class WoodFlowerPillarFixMixin {
   @Redirect(
      target = {
            @Desc(value = "прыжок", args = {BoryaEntity.class, ServerLevel.class, Request.class}),
            @Desc(value = "мостик", args = {BoryaEntity.class, ServerLevel.class, Request.class}, ret = boolean.class),
            @Desc(value = "мягкое", args = {ServerLevel.class, BlockPos.class, BlockState.class}, ret = boolean.class)
      },
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;canBeReplaced()Z"),
      remap = false
   )
   private static boolean boryaaddon$allowClearingFlowersAndPetals(BlockState var0) {
      return BoryaFoliageHelper.canReplaceForPillarOrWood(var0);
   }

   @Inject(
      target = @Desc(value = "выбрать", args = {BoryaEntity.class, ServerLevel.class, Request.class, List.class}, ret = Trees.Дерево.class),
      at = @At("RETURN"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$preferNearbyTreeOverCrossMapSpecies(
      BoryaEntity var1, ServerLevel var2, Request var3, List<Trees.Дерево> var4, CallbackInfoReturnable<Trees.Дерево> var5
   ) {
      try {
         Trees.Дерево var6 = (Trees.Дерево)var5.getReturnValue();
         if (var1 == null || var3 == null || var4 == null || var4.size() < 2) {
            return;
         }

         double var7 = var6 != null && var6.низ() != null
            ? Math.sqrt(var1.distanceToSqr(var6.низ().getX() + 0.5, var6.низ().getY(), var6.низ().getZ() + 0.5))
            : 999.0;
         if (var7 <= 12.0) {
            return;
         }

         Trees.Дерево var9 = null;
         double var10 = Double.MAX_VALUE;

         for (Trees.Дерево var13 : var4) {
            if (var13 != null && var13.низ() != null && (var3.нельзя == null || !var3.нельзя.contains(var13.низ().asLong()))) {
               boolean var14 = false;
               if (var3.нельзя != null && var13.брёвна() != null) {
                  for (BlockPos var16 : var13.брёвна()) {
                     if (var3.нельзя.contains(var16.asLong())) {
                        var14 = true;
                        break;
                     }
                  }
               }

               if (!var14) {
                  double var18 = Math.sqrt(var1.distanceToSqr(var13.низ().getX() + 0.5, var13.низ().getY(), var13.низ().getZ() + 0.5));
                  if (var18 < var10) {
                     var10 = var18;
                     var9 = var13;
                  }
               }
            }
         }

         if (var9 != null && var9 != var6 && var10 <= 24.0 && var7 - var10 >= 8.0) {
            var5.setReturnValue(var9);
         }
      } catch (Throwable var17) {
      }
   }
}
