package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.BoryaBugfixes281Helper;
import com.boryaaddon.ai.BoryaFlightAccessor;
import com.boryaaddon.ai.DragonFightHelper;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.PlayerEmotionAndReactionsHelper;
import com.boryaaddon.ai.PortalAndDimensionHelper;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, remap = false)
public abstract class BoryaPortalMixin extends WalkerEntity implements BoryaFlightAccessor {
   protected BoryaPortalMixin(EntityType<? extends WalkerEntity> var1, Level var2) {
      super(var1, var2);
   }

   @Override
   public void boryaaddon$setFallFlying(boolean var1) {
      this.setSharedFlag(7, var1);
      if (var1) {
         this.setOnGround(false);
         if (this.getPose() != Pose.FALL_FLYING) {
            this.setPose(Pose.FALL_FLYING);
         }
      } else if (this.getPose() == Pose.FALL_FLYING) {
         this.setPose(Pose.STANDING);
      }
   }

   @Inject(method = "canUsePortal(Z)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$allowPortalsOnlyThroughHelper(boolean var1, CallbackInfoReturnable<Boolean> var2) {
      var2.setReturnValue(PortalAndDimensionHelper.isCustomTeleportInProgress());
   }

   @Inject(method = "canTeleport(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/Level;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$allowNetherAndEndChange(Level var1, Level var2, CallbackInfoReturnable<Boolean> var3) {
      if (PortalAndDimensionHelper.isAllowedDimension(var2)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/world/entity/Entity;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$teleportToNetherOrEnd(TeleportTransition var1, CallbackInfoReturnable<Entity> var2) {
      if (var1 != null && PortalAndDimensionHelper.isAllowedDimension(var1.comp_2820())) {
         BoryaEntity var3 = (BoryaEntity)this;
         TeleportTransition var4 = PortalAndDimensionHelper.ensurePlayerNearTransition(var3, var1);
         var2.setReturnValue(super.teleport(var4));
      }
   }

   @Inject(target = @Desc(value = "неВСвоёмМире", args = {}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$allowLivingInNetherAndEnd(CallbackInfoReturnable<Boolean> var1) {
      if (PortalAndDimensionHelper.isAllowedDimension(this.level())) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "customServerAiStep()V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$pauseGroundAiWhileFlying(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (ElytraFlightHelper.isFlying(var2)) {
         this.getNavigation().stop();
         var1.cancel();
      } else if (DragonFightHelper.isControllingBorya(var2)) {
         var1.cancel();
      }
   }

   @Inject(method = "tick()V", at = @At("TAIL"), remap = false)
   private void boryaaddon$fastResponsiveTick(CallbackInfo var1) {
      if (this.level() instanceof ServerLevel var3) {
         BoryaEntity var4 = (BoryaEntity)this;
         PortalAndDimensionHelper.tickEveryTick(var4, var3);
      }
   }

   @Inject(method = "hurtClient(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$netherFireImmunityAndPlayerHit(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      BoryaEntity var4 = (BoryaEntity)this;
      if (var1 != null) {
         if (this.level() instanceof ServerLevel var5) {
            long var8 = var5.getGameTime();
            if (ElytraFlightHelper.isProtectedFromFlightDamage(var4, var8)
               && (var1.is(DamageTypeTags.IS_FALL) || var1.is(DamageTypes.FLY_INTO_WALL))) {
               var3.setReturnValue(false);
               return;
            }

            if (DragonFightHelper.isProtectedFromCrystalBlast(var4, var8)
               && (var1.is(DamageTypeTags.IS_EXPLOSION) || var1.is(DamageTypeTags.IS_FALL))) {
               var3.setReturnValue(false);
               return;
            }
         }

         if (var1.is(DamageTypeTags.IS_FIRE)) {
            if (var1.is(DamageTypes.CAMPFIRE)) {
               if (var4.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                  var3.setReturnValue(false);
                  return;
               }
            } else if (var1.is(DamageTypes.LAVA)) {
               if (var4.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                  var3.setReturnValue(false);
                  return;
               }
            } else if (AddonSkillsData.has(AddonSkill.NETHER_LORD) || var4.hasEffect(MobEffects.FIRE_RESISTANCE)) {
               var3.setReturnValue(false);
               return;
            }
         }
      }
   }

   @Inject(method = "hurtClient(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$postHurtEmotionReaction(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (Boolean.TRUE.equals(var3.getReturnValue()) && var1 != null && !(var2 <= 0.0F)) {
         BoryaEntity var4 = (BoryaEntity)this;
         if (var4.isAlive() && !var4.вОбмороке() && !var4.isSleeping() && this.level() instanceof ServerLevel var5) {
            if (var1.is(DamageTypes.CAMPFIRE)) {
               BoryaBugfixes281Helper.hopOffCampfire(var4, var5);
            }

            PlayerEmotionAndReactionsHelper.onBoryaDamaged(var4, var5, var1, var2);
         }
      }
   }

   @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$saveAddonEntityState(CompoundTag var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      ElytraFlightHelper.saveChestplateToNbt(var3, var1);
      AddonBoryaState.saveRescuedToNbt(var3, var1);
   }

   @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$loadAddonEntityState(CompoundTag var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      ElytraFlightHelper.loadChestplateFromNbt(var3, var1);
      AddonBoryaState.loadRescuedFromNbt(var3, var1);
   }

   @Inject(method = "getHurtSound(Lnet/minecraft/world/damagesource/DamageSource;)Lnet/minecraft/sounds/SoundEvent;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$removeDefaultCatHurtSound(DamageSource var1, CallbackInfoReturnable<SoundEvent> var2) {
      var2.setReturnValue(null);
   }

   @ModifyVariable(method = "hurtClient(Lnet/minecraft/world/damagesource/DamageSource;F)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
   private float boryaaddon$netherHeatFurReduction(float var1, DamageSource var2) {
      if (var2 == null || var2.is(DamageTypes.CAMPFIRE)) {
         return var1;
      } else if (var2.is(DamageTypes.LAVA) && AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         return Math.max(1.0F, var1 * 0.35F);
      } else {
         return var2.is(DamageTypeTags.IS_FIRE) && AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) ? var1 * 0.5F : var1;
      }
   }
}
