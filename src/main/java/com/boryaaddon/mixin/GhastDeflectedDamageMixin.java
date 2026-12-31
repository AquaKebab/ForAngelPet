package com.boryaaddon.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Ghast.class, remap = false)
public abstract class GhastDeflectedDamageMixin {
   @Inject(method = "isReflectedFireball(Lnet/minecraft/world/damagesource/DamageSource;)Z", at = @At("RETURN"), cancellable = true, remap = false)
   private static void boryaaddon$allowBoryaDeflectedFireballKill(DamageSource var0, CallbackInfoReturnable<Boolean> var1) {
      if (!var1.getReturnValueZ() && var0 != null && var0.getDirectEntity() instanceof LargeFireball && var0.getEntity() instanceof BoryaEntity) {
         var1.setReturnValue(true);
      }
   }
}
