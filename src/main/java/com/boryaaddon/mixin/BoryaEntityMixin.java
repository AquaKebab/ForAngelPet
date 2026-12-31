package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonObserver;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.BoryaBugfixes281Helper;
import com.boryaaddon.ai.BoryaCombatHelper;
import com.boryaaddon.ai.BoryaCuriosityHelper;
import com.boryaaddon.ai.BoryaDiaryData;
import com.boryaaddon.ai.BoryaMultiplayerHelper;
import com.boryaaddon.ai.BoryaNativePerks;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.ai.ElytraFlightHelper;
import com.boryaaddon.ai.EyesPitchAccessor;
import com.boryaaddon.ai.FriendshipPerks;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoryaEntity.class)
public final class BoryaEntityMixin {
   @Inject(method = "tick", at = @At("TAIL"))
   private void boryaaddon$tickPerks(CallbackInfo var1) {
      try {
         BoryaEntity var2 = (BoryaEntity)this;
         Level var3 = var2.level();
         if (var3 instanceof ServerLevel var4) {
            if (var2.isAlive() && var2.getY() < var4.getMinY() - 8.0) {
               BoryaMultiplayerHelper.rescueFromVoid(var2, var4);
               return;
            }

            if (var2.tickCount % 20 == 0) {
               BoryaMultiplayerHelper.recordSafeGround(var2, var4);
            }
         }

         if (BoryaCombatHelper.abortAllIfIncapacitated(var2)) {
            return;
         }

         boryaaddon$alignSwimmingFacing(var2);
         if (var3 instanceof ServerLevel var6) {
            if (var2.tickCount == 1 || var2.tickCount % 200 == 0) {
               var2.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
               var2.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
            }

            CoreBugFixHooks.checkTeleportAndRemoteBreakGuard(var2, var6);
            CoreBugFixHooks.tickAnimatedEat(var2, var6);
            boryaaddon$applyActiveMineHeadLock(var2, var6);
            if (var2.tickCount % 2 == 0) {
               BoryaBugfixes281Helper.tickFastMovementFixes(var2, var6);
            }

            if (var2.tickCount % 4 == 0) {
               FriendshipPerks.tickFast(var2);
            }

            if (var2.tickCount % 20 == 0) {
               FriendshipPerks.tickSecond(var2);
            }
         }
      } catch (Throwable var5) {
      }
   }

   @Unique
   private static void boryaaddon$alignSwimmingFacing(BoryaEntity var0) {
      if (var0.isAlive() && !var0.isSleeping() && !var0.isPassenger() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.isInWater()) {
            if (var0.isSwimming() || var0.getPose() == Pose.SWIMMING) {
               double var1 = var0.getX() - var0.xo;
               double var3 = var0.getZ() - var0.zo;
               double var5 = var1 * var1 + var3 * var3;
               if (var5 < 0.001) {
                  Vec3 var7 = var0.getDeltaMovement();
                  double var8 = var7.x;
                  double var10 = var7.z;
                  if (var8 * var8 + var10 * var10 < 0.002) {
                     return;
                  }

                  var1 = var8;
                  var3 = var10;
               }

               float var15 = (float)(Mth.atan2(var3, var1) * (180.0 / Math.PI)) - 90.0F;
               float var16 = Mth.wrapDegrees(var15 - var0.yBodyRot);
               float var9 = Math.abs(var16) > 90.0F ? 45.0F : 28.0F;
               float var17 = Mth.clamp(var16, -var9, var9);
               var0.yBodyRot += var17;
               if (Math.abs(var0.yBodyRot - var0.yBodyRotO) > 180.0F) {
                  var0.yBodyRotO = var0.yBodyRot - var17;
               }

               float var11 = Mth.wrapDegrees(var15 - var0.getYRot());
               float var12 = Mth.clamp(var11, -var9, var9);
               var0.setYRot(var0.getYRot() + var12);
               if (Math.abs(var0.getYRot() - var0.yRotO) > 180.0F) {
                  var0.yRotO = var0.getYRot() - var12;
               }

               float var13 = Mth.wrapDegrees(var0.getYHeadRot() - var0.yBodyRot);
               if (Math.abs(var13) > 35.0F) {
                  float var14 = var0.yBodyRot + Mth.clamp(var13, -35.0F, 35.0F);
                  var0.setYHeadRot(var14);
                  if (Math.abs(var0.yHeadRot - var0.yHeadRotO) > 180.0F) {
                     var0.yHeadRotO = var14;
                  }
               }
            }
         }
      }
   }

   @Unique
   private static void boryaaddon$applyActiveMineHeadLock(BoryaEntity var0, ServerLevel var1) {
      if (var0.isAlive() && !var0.погиб() && !var0.isSleeping() && !var0.вОбмороке()) {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var0);
         long var3 = var1.getGameTime();
         if (var2.pendingBreakPos != null) {
            if (var3 > var2.pendingBreakUntilTick) {
               var2.pendingBreakPos = null;
               var2.pendingBreakState = null;
            } else if (!var1.getBlockState(var2.pendingBreakPos).is(var2.pendingBreakState.getBlock())) {
               BoryaNativePerks.onBoryaMinedBlock(var0, var1, var2.pendingBreakPos, var2.pendingBreakState);
               var2.pendingBreakPos = null;
               var2.pendingBreakState = null;
            }
         }

         if (var2.activeMineAimPos != null) {
            if (var3 > var2.activeMineAimUntilTick) {
               var2.activeMineAimPos = null;
               var2.activeMineAimState = null;
            } else {
               Vec3 var5 = Vec3.atCenterOf(var2.activeMineAimPos);
               if (!(var0.distanceToSqr(var5) > 42.0)) {
                  Vec3 var6 = var0.getEyePosition();
                  double var7 = var5.x - var6.x;
                  double var9 = var5.y - var6.y;
                  double var11 = var5.z - var6.z;
                  double var13 = Math.hypot(var7, var11);
                  float var15 = var13 >= 0.08 ? (float)(Mth.atan2(var11, var7) * (180.0 / Math.PI)) - 90.0F : var0.getYHeadRot();
                  float var16 = Mth.clamp((float)(-(Mth.atan2(var9, Math.max(0.05, var13)) * (180.0 / Math.PI))), -85.0F, 85.0F);
                  var0.eyes().смотреть(var5, false);
                  if (var0.eyes() instanceof EyesPitchAccessor var18) {
                     var18.boryaaddon$forceHeadPitch(var16);
                  }

                  var0.getLookControl().setLookAt(var5.x, var5.y, var5.z, 18.0F, 18.0F);
                  float var21 = Mth.approachDegrees(var0.getYHeadRot(), var15, 16.0F);
                  float var19 = Mth.approachDegrees(var0.yBodyRot, var15, 10.0F);
                  float var20 = Mth.approachDegrees(var0.getXRot(), var16, 14.0F);
                  var0.setYHeadRot(var21);
                  var0.setYBodyRot(var19);
                  var0.setYRot(var19);
                  var0.setXRot(var20);
               }
            }
         }
      }
   }

   @Inject(method = "given", at = @At("TAIL"))
   private void boryaaddon$onGivenGift(Player var1, ItemStack var2, CallbackInfo var3) {
      BoryaEntity var4 = (BoryaEntity)this;
      boolean var5 = false;

      try {
         if (var4.bubble() != null) {
            var5 = var4.bubble().говорит();
         }
      } catch (Throwable var17) {
      }

      String var6 = var5 ? "SPEAKING" : "QUIET";
      BoryaCuriosityHelper.onGiftGiven(var4, var1, var2);
      if (var4.level() instanceof ServerLevel var8 && var2 != null && !var2.isEmpty()) {
         boolean var9 = var2.is(Items.DIAMOND)
            || var2.is(Items.DIAMOND_BLOCK)
            || var2.is(Items.EMERALD)
            || var2.is(Items.GOLDEN_APPLE)
            || var2.is(Items.ENCHANTED_GOLDEN_APPLE)
            || var2.is(Items.COOKED_SALMON)
            || var2.is(Items.COOKED_COD)
            || var2.is(Items.CAKE)
            || var2.is(Items.COOKIE)
            || var2.is(Items.SWEET_BERRIES)
            || var2.is(ItemTags.FLOWERS);
         AddonObserver.onFriendshipMoment(var4, var8, var9 ? 3 : 2, true);
         if (var2.is(Items.DIAMOND) || var2.is(Items.DIAMOND_BLOCK)) {
            ServerPlayer var10 = var1 instanceof ServerPlayer var11 ? var11 : null;
            if (var10 == null) {
               double var19 = 576.0;

               for (ServerPlayer var14 : var8.players()) {
                  if (var14 != null && var14.isAlive() && !var14.isSpectator()) {
                     double var15 = var14.distanceToSqr(var4);
                     if (var15 < var19) {
                        var19 = var15;
                        var10 = var14;
                     }
                  }
               }
            }

            BoryaDiaryData.onDiamondFound(var8, var10);
         }

         if (var2.getItem() instanceof FishingRodItem) {
            AddonSkillsData var18 = AddonSkillsData.get(var8.getServer());
            if (AddonSkillsData.has(AddonSkill.FISH_CAST)) {
               AddonSpeech.speakExact(
                  var4, "о, удочка! спасибо, припрячу в мешок, пошли рыбачить!", "радость", 9, (String)null, var1 != null ? var1.getEyePosition() : null
               );
            } else if (AddonSkillsData.isDiscovered(AddonBranch.FISH)) {
               AddonSpeech.speakExact(
                  var4,
                  "о, удочка! открой Первый заброс в Рыбалке (K) и пойдём на берег!",
                  "радость",
                  9,
                  (String)null,
                  var1 != null ? var1.getEyePosition() : null
               );
            } else {
               if (var18 != null) {
                  var18.recordObservation(AddonBranch.FISH, 2, false);
               }

               AddonSpeech.speakExact(
                  var4,
                  "о, удочка! пока не умею, но припрячу в мешок, покажи у воды как ловить!",
                  "вопрос",
                  6,
                  (String)null,
                  var1 != null ? var1.getEyePosition() : null
               );
            }

            CoreBugFixHooks.markGiftSpoken(var4, var8.getGameTime());
         } else {
            CoreBugFixHooks.onGiftGivenFallback(var4, var8, var1, var2, var6);
         }
      }
   }

   @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$onHurtReactions(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      try {
         BoryaEntity var4 = (BoryaEntity)this;
         if (var4.level() instanceof ServerLevel var6) {
            if (var1 != null && var1.is(DamageTypes.FELL_OUT_OF_WORLD) && var4.isAlive() && BoryaMultiplayerHelper.rescueFromVoid(var4, var6)) {
               var3.setReturnValue(false);
               return;
            }

            if (var4.isAlive() && (var4.погиб() || var4.вОбмороке()) && (var1 == null || !var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY))) {
               if (var4.getTicksFrozen() > 0) {
                  var4.setTicksFrozen(0);
               }

               var3.setReturnValue(false);
               return;
            }

            if (var4.isAlive() && !var4.погиб() && !var4.вОбмороке() && !var4.isSleeping() && var1 != null) {
               if (var1.is(DamageTypes.WIND_CHARGE) || var1.getDirectEntity() instanceof AbstractWindCharge) {
                  var4.fallDistance = 0.0F;
                  if (var4.isNoGravity() && !ElytraFlightHelper.isFlying(var4)) {
                     var4.setNoGravity(false);
                  }
               }

               if (BoryaNativePerks.has("ловк5") && var1.getEntity() instanceof Monster && var6.getRandom().nextFloat() < 0.05F) {
                  var6.sendParticles(ParticleTypes.CLOUD, var4.getX(), var4.getY() + 0.8, var4.getZ(), 6, 0.25, 0.2, 0.25, 0.04);
                  var6.playSound((Player)null, var4.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.5F, 1.55F);
                  var3.setReturnValue(false);
                  return;
               }
            }
         }
      } catch (Throwable var7) {
      }
   }

   @Inject(method = "hurt", at = @At("RETURN"))
   private void boryaaddon$onPostHurtGenericReaction(DamageSource var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      try {
         BoryaEntity var4 = (BoryaEntity)this;
         if (BoryaCombatHelper.isIncapacitated(var4)) {
            return;
         }

         if (!Boolean.TRUE.equals(var3.getReturnValue()) || var1 == null) {
            return;
         }

         if (var4.level() instanceof ServerLevel var6 && var4.isAlive() && !var4.погиб() && !var4.вОбмороке() && !var4.isSleeping()) {
            long var7 = var6.getGameTime();
            AddonBoryaState.Data var9 = AddonBoryaState.of(var4);
            Entity var10 = var1.getEntity();
            boolean var11 = var1.is(DamageTypeTags.IS_FIRE)
               || var1.is(DamageTypes.HOT_FLOOR)
               || var1.is(DamageTypes.CACTUS)
               || var1.is(DamageTypes.SWEET_BERRY_BUSH)
               || var1.is(DamageTypes.DROWN)
               || var1.is(DamageTypes.IN_WALL)
               || var1.is(DamageTypes.FREEZE)
               || var1.is(DamageTypeTags.IS_FALL)
               || var1.is(DamageTypes.MAGIC)
               || var1.is(DamageTypes.WITHER);
            if (!(var10 instanceof Player) && !var11 && var2 >= 1.5F && var7 >= var9.nextHurtReactTick) {
               var9.nextHurtReactTick = var7 + 160L;
               AddonSpeech.speak(var4, AddonSpeech.Group.BORYA_HURT_GENERIC, (Vec3)null, false, 140L);
            }
         }
      } catch (Throwable var12) {
      }
   }

   @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
   private float boryaaddon$reduceHazardDamage(float var1, DamageSource var2) {
      try {
         if (var2 == null) {
            return var1;
         }

         float var3 = var1;
         if (var2.is(DamageTypes.CAMPFIRE)) {
            return var1;
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND) && (var2.is(DamageTypeTags.IS_FALL) || var2.is(DamageTypeTags.IS_FIRE))) {
            var3 = var1 * 0.7F;
         }

         if (BoryaNativePerks.has("ловк5") && var2.is(DamageTypeTags.IS_FALL)) {
            var3 *= 0.4F;
         }

         return var3;
      } catch (Throwable var4) {
         return var1;
      }
   }

   @Inject(method = "die", at = @At("HEAD"))
   private void boryaaddon$dropRescuedLootOnDie(DamageSource var1, CallbackInfo var2) {
      try {
         BoryaEntity var3 = (BoryaEntity)this;
         if (var3.level() instanceof ServerLevel var5) {
            try {
               var3.stop();
            } catch (Throwable var10) {
            }

            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            boolean var6 = var1 != null && var1.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
            if (!var6) {
               ElytraFlightHelper.forceLandIfFlying(var3);
               return;
            }

            BoryaMultiplayerHelper.onBoryaTrueDeath(var3, var5);
            BoryaMultiplayerHelper.onBoryaRemovedOrLost(var3, var5, RemovalReason.KILLED);
            ElytraFlightHelper.dropSavedChestplateOnDeath(var3, var5);
            AddonBoryaState.Data var7 = AddonBoryaState.of(var3);
            if (!var7.rescuedItems.isEmpty()) {
               for (ItemStack var9 : var7.rescuedItems) {
                  if (!var9.isEmpty()) {
                     var5.addFreshEntity(new ItemEntity(var5, var3.getX(), var3.getY() + 0.3, var3.getZ(), var9.copy()));
                  }
               }

               var7.rescuedItems.clear();
               var7.rescueDeathPos = null;
               var7.rescueDeathDim = null;
            }

            if (!var7.targetedMineCollected.isEmpty()) {
               for (ItemStack var13 : var7.targetedMineCollected) {
                  if (var13 != null && !var13.isEmpty()) {
                     var5.addFreshEntity(new ItemEntity(var5, var3.getX(), var3.getY() + 0.3, var3.getZ(), var13.copy()));
                  }
               }

               var7.targetedMineCollected.clear();
            }
         }
      } catch (Throwable var11) {
      }
   }
}
