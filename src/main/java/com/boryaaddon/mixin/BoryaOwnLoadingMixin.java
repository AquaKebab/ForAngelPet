package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaChunkLoadingHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.OwnLoading;
import net.minecraft.class_3218;
import net.minecraft.class_1297.class_5529;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = OwnLoading.class, priority = 1100, remap = false)
public abstract class BoryaOwnLoadingMixin {
   @Shadow(remap = false)
   private static void отпустить(BoryaEntity var0, class_5529 var1) {
      throw new AssertionError();
   }

   @Inject(target = @Desc(value = "держать", args = BoryaEntity.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$respectChunkToggleKeep(BoryaEntity var0, CallbackInfo var1) {
      if (!BoryaChunkLoadingHelper.isEnabled()) {
         if (var0 != null && var0.method_37908() instanceof class_3218 && BoryaChunkLoadingHelper.needsTicketRelease(var0)) {
            отпустить(var0, class_5529.field_27000);
         }

         var1.cancel();
      }
   }

   @Inject(target = @Desc(value = "разбудить", args = MinecraftServer.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$respectChunkToggleWake(MinecraftServer var0, CallbackInfo var1) {
      if (!BoryaChunkLoadingHelper.isEnabled()) {
         var1.cancel();
      }
   }
}
