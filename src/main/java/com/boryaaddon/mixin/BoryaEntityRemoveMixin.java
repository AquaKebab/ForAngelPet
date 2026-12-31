package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaHumanBehaviorHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.ElytraFlightHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_3218;
import net.minecraft.class_1297.class_5529;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_1297.class, remap = false)
public abstract class BoryaEntityRemoveMixin {
   @Inject(method = "method_31745(Lnet/minecraft/class_1297$class_5529;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$onBoryaSetRemoved(class_5529 var1, CallbackInfo var2) {
      if (this instanceof BoryaEntity var3 && var3.method_37908() instanceof class_3218 var4) {
         try {
            BoryaSmartChestHelper.cancel(var3);
            BoryaHumanBehaviorHelper.onEntityRemoved(var3);
            BoryaMultiplayerHelper.onBoryaRemovedOrLost(var3, var4, var1);
            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            if (var1 != class_5529.field_27002) {
               ElytraFlightHelper.forceLandIfFlying(var3);
            }
         } catch (Throwable var6) {
         }
      }
   }
}
