package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ДолгийБег;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ДолгийБег.class, remap = false)
public abstract class BoryaLongRunFixMixin {
   @Inject(
      target = @Desc(value = "сказать", args = {BoryaEntity.class, ServerLevel.class, Player.class}),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$skipLongRunSpeechWhenStill(BoryaEntity var1, ServerLevel var2, Player var3, CallbackInfo var4) {
      if (!CoreBugFixHooks.isPlayerActivelyTraveling(var3)) {
         var4.cancel();
      }
   }
}
