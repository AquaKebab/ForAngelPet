package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaSmartChestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChestMenu.class, priority = 1100, remap = false)
public abstract class PlayerChestObserveMixin {
   @Inject(method = "removed(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$learnFromPlayerChestClose(Player var1, CallbackInfo var2) {
      if (var1 instanceof ServerPlayer var3 && !var3.isSpectator() && var3.level() instanceof ServerLevel var4) {
         Container var6 = ((ChestMenu)this).getContainer();
         if (var6 != null) {
            BoryaSmartChestHelper.onPlayerClosedChest(var4, var3, var6);
         }
      }
   }
}
