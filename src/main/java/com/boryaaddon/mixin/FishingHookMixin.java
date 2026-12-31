package com.boryaaddon.mixin;

import com.boryaaddon.ai.AddonBoryaState;
import com.boryaaddon.ai.AddonObserver;
import com.boryaaddon.ai.AddonSpeech;
import com.boryaaddon.ai.CoreBugFixHooks;
import com.boryaaddon.skills.AddonSkill;
import com.boryaaddon.skills.AddonSkillsData;
import java.util.List;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1297;
import net.minecraft.class_1536;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3966;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1536.class)
public abstract class FishingHookMixin {
   @Shadow
   private int field_7174;

   @Shadow
   public abstract class_1657 method_6947();

   @Shadow
   public abstract class_1297 method_26957();

   @Inject(method = "onHitEntity", at = @At("HEAD"))
   private void boryaaddon$onHookedBorya(class_3966 result, CallbackInfo ci) {
      if (result != null && result.method_17782() instanceof BoryaEntity borya) {
         class_1536 self = (class_1536)this;
         if (self.method_37908() instanceof class_3218 sl) {
            if (borya.method_5805() && !CoreBugFixHooks.isSilentIncapacitated(borya) && !borya.method_6113()) {
               long now = sl.method_8510();
               AddonBoryaState.Data st = AddonBoryaState.of(borya);
               if (now >= st.nextHookReactTick) {
                  st.nextHookReactTick = now + 80L;
                  class_1657 owner = this.method_6947();
                  class_243 look = owner != null ? owner.method_33571() : self.method_19538();
                  AddonSpeech.speak(borya, AddonSpeech.Group.FISH_HOOKED_BORYA, look, true, 80L);
               }
            }
         }
      }
   }

   @Inject(method = "retrieve", at = @At("HEAD"))
   private void boryaaddon$onReeledBorya(class_1799 stack, CallbackInfoReturnable<Integer> cir) {
      if (this.method_26957() instanceof BoryaEntity borya) {
         class_1536 self = (class_1536)this;
         if (self.method_37908() instanceof class_3218 sl) {
            if (borya.method_5805() && !CoreBugFixHooks.isSilentIncapacitated(borya) && !borya.method_6113()) {
               long now = sl.method_8510();
               AddonBoryaState.Data st = AddonBoryaState.of(borya);
               if (now >= st.nextHookReactTick) {
                  st.nextHookReactTick = now + 80L;
                  class_1657 owner = this.method_6947();
                  class_243 look = owner != null ? owner.method_33571() : self.method_19538();
                  AddonSpeech.speak(borya, AddonSpeech.Group.FISH_HOOKED_BORYA, look, true, 80L);
               }
            }
         }
      }
   }

   @Inject(method = "catchingFish", at = @At("HEAD"))
   private void boryaaddon$boostCoopFishingSpeed(class_2338 pos, CallbackInfo ci) {
      if (this.field_7174 > 2) {
         if (AddonSkillsData.has(AddonSkill.FISH_COOP)) {
            class_1536 self = (class_1536)this;
            if (self.method_37908() instanceof class_3218 sl) {
               if (this.method_6947() instanceof class_3222 sp) {
                  if (sl.method_8409().method_43057() < 0.3F) {
                     List<BoryaEntity> near = CoreBugFixHooks.filterOwnedBoryaList(
                        sl.method_8390(BoryaEntity.class, sp.method_5829().method_1014(14.0), b -> CoreBugFixHooks.isLivingBoryaFishingHelper(b)), sp
                     );
                     if (!near.isEmpty()) {
                        this.field_7174 = Math.max(1, this.field_7174 - 1);
                     }
                  }
               }
            }
         }
      }
   }

   @Inject(method = "retrieve", at = @At("RETURN"))
   private void boryaaddon$onPlayerCatch(class_1799 stack, CallbackInfoReturnable<Integer> cir) {
      if ((Integer)cir.getReturnValue() == 1) {
         class_1536 self = (class_1536)this;
         if (self.method_37908() instanceof class_3218 sl) {
            if (this.method_6947() instanceof class_3222 sp) {
               List<BoryaEntity> near = CoreBugFixHooks.filterOwnedBoryaList(
                  sl.method_8390(BoryaEntity.class, sp.method_5829().method_1014(18.0), b -> CoreBugFixHooks.isLivingBoryaFishingHelper(b)), sp
               );
               if (!near.isEmpty()) {
                  AddonObserver.onPlayerFishingCatch(near.get(0), sl, sp, self.method_19538());
                  if (AddonSkillsData.has(AddonSkill.FISH_MASTER)) {
                     sp.method_7255(2);
                  }
               }
            }
         }
      }
   }
}
