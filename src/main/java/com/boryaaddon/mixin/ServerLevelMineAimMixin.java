package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaNativePerks;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_3218.class)
public final class ServerLevelMineAimMixin {
   @Inject(method = "destroyBlockProgress", at = @At("HEAD"))
   private void boryaaddon$trackBoryaMiningBlock(int var1, class_2338 var2, int var3, CallbackInfo var4) {
      if (var2 != null) {
         class_3218 var5 = (class_3218)this;
         if (var5.method_8469(var1) instanceof BoryaEntity var7) {
            AddonBoryaState.Data var8 = AddonBoryaState.of(var7);
            long var9 = var5.method_8510();
            if (var3 >= 0) {
               class_2680 var11 = var5.method_8320(var2);
               var8.activeMineAimPos = var2.method_10062();
               if (!var11.method_26215()) {
                  var8.activeMineAimState = var11;
               }

               var8.activeMineAimUntilTick = var9 + 10L;
               var7.eyes().смотреть(class_243.method_24953(var2), false);
            } else if (var8.activeMineAimPos != null && var8.activeMineAimPos.equals(var2)) {
               class_2680 var12 = var8.activeMineAimState;
               if (var12 != null && !var12.method_26215()) {
                  if (!var5.method_8320(var2).method_27852(var12.method_26204())) {
                     BoryaNativePerks.onBoryaMinedBlock(var7, var5, var2, var12);
                  } else {
                     var8.pendingBreakPos = var2.method_10062();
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
