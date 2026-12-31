package com.boryaaddon.mixin;

import com.boryaaddon.ai.PiglinBarterHelper;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LivingEntity.class, remap = false)
public abstract class PiglinBarterNoDamageMixin {
   @Inject(method = "hurtClient(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$protectRegularPiglinFromBoryaDuringBarter(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (this instanceof Piglin && var1 != null) {
         BoryaEntity var4 = null;
         if (var1.getEntity() instanceof BoryaEntity var5) {
            var4 = var5;
         } else if (var1.getDirectEntity() instanceof BoryaEntity var6) {
            var4 = var6;
         }

         if (var4 != null && PiglinBarterHelper.isBarteringActive(var4)) {
            var3.setReturnValue(false);
         }
      }
   }
}
