package com.boryaaddon.mixin;

import com.boryaaddon.ai.DragonFightHelper;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EnderDragon.class, remap = false)
public abstract class EnderDragonBoryaDamageMixin {
   @Redirect(
      method = "hurt(Lnet/minecraft/world/entity/boss/enderdragon/EnderDragonPart;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z"),
      remap = false
   )
   private boolean boryaaddon$allowBoryaDamage(DamageSource var1, TagKey<DamageType> var2) {
      return var1 != null && var1.getEntity() instanceof BoryaEntity ? true : var1.is(var2);
   }

   @Inject(method = "knockBack(Lnet/minecraft/server/level/ServerLevel;Ljava/util/List;)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$protectPortalBasinStance(ServerLevel var1, List<Entity> var2, CallbackInfo var3) {
      if (var2 != null && !var2.isEmpty()) {
         EnderDragon var4 = (EnderDragon)this;
         DragonPhaseInstance var5 = var4.getPhaseManager().getCurrentPhase();
         boolean var6 = var5 != null && (var5.isSitting() || var5.getPhase() == EnderDragonPhase.LANDING || var5.getPhase() == EnderDragonPhase.LANDING_APPROACH);
         if (var6) {
            try {
               var2.removeIf(var0 -> var0 instanceof BoryaEntity var1x && DragonFightHelper.isHoldingPortalCritStance(var1x));
            } catch (UnsupportedOperationException var8) {
            }
         }
      }
   }
}
