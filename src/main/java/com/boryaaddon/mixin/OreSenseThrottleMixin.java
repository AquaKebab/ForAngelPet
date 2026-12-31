package com.boryaaddon.mixin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.ПодЗемлёй;
import net.minecraft.class_3218;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ПодЗемлёй.class, remap = false)
public abstract class OreSenseThrottleMixin {
   private static final Map<UUID, Long> NEXT_ORE_SCAN_TICK = new ConcurrentHashMap<>();

   @Inject(
      target = @Desc(value = "осмотреть", args = {class_3218.class, BoryaEntity.class}, ret = void.class),
      at = @At("HEAD"),
      cancellable = true,
      remap = false
   )
   private void boryaaddon$throttlePassiveUndergroundOreScan(class_3218 var1, BoryaEntity var2, CallbackInfo var3) {
      if (var1 != null && var2 != null) {
         long var4 = var1.method_8510();
         Long var6 = NEXT_ORE_SCAN_TICK.get(var2.method_5667());
         if (var6 != null && var4 < var6) {
            var3.cancel();
         } else {
            NEXT_ORE_SCAN_TICK.put(var2.method_5667(), var4 + 160L);
         }
      }
   }
}
