package com.boryaaddon.mixin;

import com.boryaaddon.ai.BoryaCombatHelper;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Снаряжение;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Снаряжение.class, remap = false)
public abstract class WeaponKeepMixin {
   @Shadow(remap = false)
   private long дракаВ;

   @Inject(target = @Desc(value = "тик", args = BoryaEntity.class, ret = void.class), at = @At("HEAD"))
   private void boryaaddon$keepWeaponDrawnInCombat(BoryaEntity var1, CallbackInfo var2) {
      if (var1 != null && var1.method_37908() != null && BoryaCombatHelper.shouldKeepWeaponDrawn(var1)) {
         this.дракаВ = var1.method_37908().method_8510();
         BoryaCombatHelper.ensureMeleeWeaponEquipped(var1);
      }
   }
}
