package com.boryaaddon.mixin;

import com.boryaaddon.BoryaAddonMod;
import com.boryaaddon.client.AddonClientState;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkillsData;
import net.donila.friend.skills.SkillTiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SkillTiers.class, remap = false)
public final class SkillTiersMixin {
   @Inject(target = @Desc(value = "есть", args = String.class, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$hasBranch(String id, CallbackInfoReturnable<Boolean> cir) {
      if (AddonBranch.isAddonBranch(id)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(target = @Desc(value = "ступень", args = String.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$getTier(String id, CallbackInfoReturnable<Integer> cir) {
      AddonBranch branch = AddonBranch.byId(id);
      if (branch != null) {
         AddonSkillsData srv = AddonSkillsData.getActive();
         if (srv != null) {
            cir.setReturnValue(srv.state(branch).computedTier(branch));
         } else {
            cir.setReturnValue(AddonClientState.get(branch).tier(branch));
         }
      }
   }

   @Inject(target = @Desc(value = "показано", args = String.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$getShownTier(String id, CallbackInfoReturnable<Integer> cir) {
      AddonBranch branch = AddonBranch.byId(id);
      if (branch != null) {
         AddonSkillsData srv = AddonSkillsData.getActive();
         int actual;
         int shown;
         if (srv != null) {
            AddonSkillsData.BranchState st = srv.state(branch);
            actual = st.computedTier(branch);
            shown = st.shownTier;
         } else {
            AddonClientState.ClientBranch cb = AddonClientState.get(branch);
            actual = cb.tier(branch);
            shown = cb.shownTier;
         }

         cir.setReturnValue(Math.min(actual, shown));
      }
   }

   @Inject(target = @Desc(value = "показать", args = {String.class, int.class}), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$markTierSeen(String id, int tier, CallbackInfo ci) {
      AddonBranch branch = AddonBranch.byId(id);
      if (branch != null) {
         AddonClientState.markLocalTierSeen(branch, tier);
         if (BoryaAddonMod.clientTierSeenSender != null) {
            BoryaAddonMod.clientTierSeenSender.accept(branch, tier);
         }

         ci.cancel();
      }
   }
}
