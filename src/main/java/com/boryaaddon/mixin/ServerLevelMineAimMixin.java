package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaNativePerks;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public final class ServerLevelMineAimMixin {
   @Inject(method = "destroyBlockProgress", at = @At("HEAD"))
   private void boryaaddon$trackBoryaMiningBlock(int var1, BlockPos var2, int var3, CallbackInfo var4) {
      if (var2 != null) {
         ServerLevel var5 = (ServerLevel)this;
         if (var5.getEntity(var1) instanceof BoryaEntity var7) {
            AddonBoryaState.Data var8 = AddonBoryaState.of(var7);
            long var9 = var5.getGameTime();
            if (var3 >= 0) {
               BlockState var11 = var5.getBlockState(var2);
               var8.activeMineAimPos = var2.immutable();
               if (!var11.isAir()) {
                  var8.activeMineAimState = var11;
               }

               var8.activeMineAimUntilTick = var9 + 10L;
               var7.eyes().смотреть(Vec3.atCenterOf(var2), false);
            } else if (var8.activeMineAimPos != null && var8.activeMineAimPos.equals(var2)) {
               BlockState var12 = var8.activeMineAimState;
               if (var12 != null && !var12.isAir()) {
                  if (!var5.getBlockState(var2).is(var12.getBlock())) {
                     BoryaNativePerks.onBoryaMinedBlock(var7, var5, var2, var12);
                  } else {
                     var8.pendingBreakPos = var2.immutable();
                     var8.pendingBreakState = var12;
                     var8.pendingBreakUntilTick = var9 + 3L;
                  }
               }

               var8.activeMineAimPos = null;
               var8.activeMineAimState = null;
               var8.activeMineAimUntilTick = 0L;
            }
         }
      }
   }
}
