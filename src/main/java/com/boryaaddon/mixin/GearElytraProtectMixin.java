package com.boryaaddon.mixin;

import com.boryaaddon.ai.DragonFightHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Снаряжение;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Снаряжение.class, remap = false)
public final class GearElytraProtectMixin {
   @Inject(target = @Desc(value = "надеть", args = BoryaEntity.class, ret = void.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$keepElytraEquippedWhileFlying(BoryaEntity var0, CallbackInfo var1) {
      if (var0 != null
         && (
            ElytraFlightHelper.isFlying(var0)
               || DragonFightHelper.isControllingBorya(var0)
               || var0.isFallFlying() && var0.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
         )) {
         var1.cancel();
      }
   }
}
