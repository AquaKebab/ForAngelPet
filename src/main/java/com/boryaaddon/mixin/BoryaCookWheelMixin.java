package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaCookingHelper;
import com.boryaaddon.ai.FieldOrders;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelShow;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Wheel.class, priority = 1270, remap = false)
public final class BoryaCookWheelMixin {
   @Inject(
      target = @Desc(value = "ответы", args = {ServerPlayer.class, BoryaEntity.class, BlockPos.class}, ret = List.class),
      at = @At("RETURN"),
      remap = false
   )
   private static void boryaaddon$enableFoodCookOption(ServerPlayer var0, BoryaEntity var1, BlockPos var2, CallbackInfoReturnable<List<WheelShow.Ответ>> var3) {
      if (FieldOrders.canCookFood() || BoryaCookingHelper.isCookingActive(var1)) {
         if (var0 != null && var1 != null && !BoryaCombatHelper.isUnavailable(var1) && !Wheel.ждётОтвета(var1)) {
            AddonBoryaState.Data var4 = AddonBoryaState.of(var1);
            if (var1.level() == null || var4.craftAskUntilTick <= var1.level().getGameTime() || var4.craftAskReply != null) {
               List var5 = (List)var3.getReturnValue();
               if (var5 != null && !var5.isEmpty()) {
                  for (WheelShow.Ответ var7 : var5) {
                     if (var7 != null && ("addon_craft_yes".equals(var7.id()) || "addon_craft_no".equals(var7.id()))) {
                        return;
                     }
                  }

                  boolean var12 = BoryaCookingHelper.isCookingActive(var1);
                  String var13 = var12 ? "Остановить готовку" : "Пожарь еду";
                  WheelShow.Ответ var8 = new WheelShow.Ответ("addon_smelt_food", var13, true, "", "");

                  try {
                     for (int var9 = 0; var9 < var5.size(); var9++) {
                        WheelShow.Ответ var10 = (WheelShow.Ответ)var5.get(var9);
                        if (var10 != null && "addon_smelt_food".equals(var10.id())) {
                           var5.set(var9, var8);
                           return;
                        }
                     }

                     var5.add(var8);
                  } catch (UnsupportedOperationException var11) {
                  }
               }
            }
         }
      }
   }
}
