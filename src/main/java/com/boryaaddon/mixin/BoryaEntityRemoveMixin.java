package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaHumanBehaviorHelper;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaSmartChestHelper;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.ElytraFlightHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Entity.class, remap = false)
public abstract class BoryaEntityRemoveMixin {
   @Inject(method = "setRemoved(Lnet/minecraft/world/entity/Entity$RemovalReason;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$onBoryaSetRemoved(RemovalReason var1, CallbackInfo var2) {
      if (this instanceof BoryaEntity var3 && var3.level() instanceof ServerLevel var4) {
         try {
            BoryaSmartChestHelper.cancel(var3);
            BoryaHumanBehaviorHelper.onEntityRemoved(var3);
            BoryaMultiplayerHelper.onBoryaRemovedOrLost(var3, var4, var1);
            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            if (var1 != RemovalReason.CHANGED_DIMENSION) {
               ElytraFlightHelper.forceLandIfFlying(var3);
            }
         } catch (Throwable var6) {
         }
      }
   }
}
