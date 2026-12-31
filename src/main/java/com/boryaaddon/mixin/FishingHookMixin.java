package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonObserver;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
   @Shadow
   private int timeUntilLured;

   @Shadow
   public abstract Player getPlayerOwner();

   @Shadow
   public abstract Entity getHookedIn();

   @Inject(method = "onHitEntity", at = @At("HEAD"))
   private void boryaaddon$onHookedBorya(EntityHitResult result, CallbackInfo ci) {
      if (result != null && result.getEntity() instanceof BoryaEntity borya) {
         FishingHook self = (FishingHook)this;
         if (self.level() instanceof ServerLevel sl) {
            if (borya.isAlive() && !CoreBugFixHooks.isSilentIncapacitated(borya) && !borya.isSleeping()) {
               long now = sl.getGameTime();
               AddonBoryaState.Data st = AddonBoryaState.of(borya);
               if (now >= st.nextHookReactTick) {
                  st.nextHookReactTick = now + 80L;
                  Player owner = this.getPlayerOwner();
                  Vec3 look = owner != null ? owner.getEyePosition() : self.position();
                  AddonSpeech.speak(borya, AddonSpeech.Group.FISH_HOOKED_BORYA, look, true, 80L);
               }
            }
         }
      }
   }

   @Inject(method = "retrieve", at = @At("HEAD"))
   private void boryaaddon$onReeledBorya(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      if (this.getHookedIn() instanceof BoryaEntity borya) {
         FishingHook self = (FishingHook)this;
         if (self.level() instanceof ServerLevel sl) {
            if (borya.isAlive() && !CoreBugFixHooks.isSilentIncapacitated(borya) && !borya.isSleeping()) {
               long now = sl.getGameTime();
               AddonBoryaState.Data st = AddonBoryaState.of(borya);
               if (now >= st.nextHookReactTick) {
                  st.nextHookReactTick = now + 80L;
                  Player owner = this.getPlayerOwner();
                  Vec3 look = owner != null ? owner.getEyePosition() : self.position();
                  AddonSpeech.speak(borya, AddonSpeech.Group.FISH_HOOKED_BORYA, look, true, 80L);
               }
            }
         }
      }
   }

   @Inject(method = "catchingFish", at = @At("HEAD"))
   private void boryaaddon$boostCoopFishingSpeed(BlockPos pos, CallbackInfo ci) {
      if (this.timeUntilLured > 2) {
         if (AddonSkillsData.has(AddonSkill.FISH_COOP)) {
            FishingHook self = (FishingHook)this;
            if (self.level() instanceof ServerLevel sl) {
               if (this.getPlayerOwner() instanceof ServerPlayer sp) {
                  if (sl.getRandom().nextFloat() < 0.3F) {
                     List<BoryaEntity> near = CoreBugFixHooks.filterOwnedBoryaList(
                        sl.getEntitiesOfClass(BoryaEntity.class, sp.getBoundingBox().inflate(14.0), b -> CoreBugFixHooks.isLivingBoryaFishingHelper(b)), sp
                     );
                     if (!near.isEmpty()) {
                        this.timeUntilLured = Math.max(1, this.timeUntilLured - 1);
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(method = "retrieve", at = @At("RETURN"))
   private void boryaaddon$onPlayerCatch(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      if ((Integer)cir.getReturnValue() == 1) {
         FishingHook self = (FishingHook)this;
         if (self.level() instanceof ServerLevel sl) {
            if (this.getPlayerOwner() instanceof ServerPlayer sp) {
               List<BoryaEntity> near = CoreBugFixHooks.filterOwnedBoryaList(
                  sl.getEntitiesOfClass(BoryaEntity.class, sp.getBoundingBox().inflate(18.0), b -> CoreBugFixHooks.isLivingBoryaFishingHelper(b)), sp
               );
               if (!near.isEmpty()) {
                  AddonObserver.onPlayerFishingCatch(near.get(0), sl, sp, self.position());
                  if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
                     sp.giveExperiencePoints(2);
                  }
               }
            }
         }
      }
   }
}
