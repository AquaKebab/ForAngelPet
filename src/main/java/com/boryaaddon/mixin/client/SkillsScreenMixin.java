package com.boryaaddon.mixin.client;

import com.boryaaddon.client.AddonClientState;
import com.boryaaddon.client.gui.AddonBranchScreen;
import com.boryaaddon.skills.AddonBranch;
import com.boryaaddon.skills.AddonSkill;
import java.util.List;
import java.util.Map;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkillsScreen.class)
public abstract class SkillsScreenMixin {
   private static final List<String> ALL_BORYA_NODES = List.of(
      "и1", "и2", "и3", "и4", "и5", "бой", "шахта", "добыча", "ловк5", "вын1", "вын3", "вын5", "меш2", "меш3", "меш5"
   );
   private static final List<String> ALL_FIGHT_NODES = List.of(
      "м1", "м2", "м3", "м4", "м5", "б1", "б2", "б3", "б4", "лук", "скелеты", "крипер", "размах", "щит", "прыжок"
   );
   private static final List<String> ALL_MINE_NODES = List.of("к1", "к2", "к3", "к4", "к5", "сам", "удача1", "удача2", "удача3", "находки", "факел");
   @Shadow(remap = false)
   private Map<String, Boolean> над;
   @Shadow(remap = false)
   private boolean позади;

   @Shadow(remap = false)
   private boolean заперто() {
      throw new AssertionError();
   }

   @Inject(target = @Desc(value = "заперта", args = String.class, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$unlockThreeBranches(String var0, CallbackInfoReturnable<Boolean> var1) {
      if ("fight".equals(var0) && !OpenSkills.бой()) {
         var1.setReturnValue(true);
      } else {
         AddonBranch var2 = AddonBranch.byId(var0);
         if (var2 != null) {
            var1.setReturnValue(!AddonClientState.get(var2).discovered);
         }
      }
   }

   @Inject(target = @Desc(value = "уровень", args = SkillBranches.Ветка.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$branchLevel(SkillBranches.Ветка var0, CallbackInfoReturnable<Integer> var1) {
      AddonBranch var2 = AddonBranch.byId(var0.id());
      if (var2 != null) {
         var1.setReturnValue(AddonClientState.get(var2).level);
      }
   }

   @Inject(target = @Desc(value = "опыт", args = SkillBranches.Ветка.class, ret = float.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$branchXpFraction(SkillBranches.Ветка var0, CallbackInfoReturnable<Float> var1) {
      AddonBranch var2 = AddonBranch.byId(var0.id());
      if (var2 != null) {
         var1.setReturnValue(AddonClientState.get(var2).xpFraction(var2));
      }
   }

   @Inject(target = @Desc(value = "очки", args = SkillBranches.Ветка.class, ret = int.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$branchPoints(SkillBranches.Ветка var0, CallbackInfoReturnable<Integer> var1) {
      if (var0 != null) {
         String var2 = var0.id();
         AddonBranch var3 = AddonBranch.byId(var2);
         if (var3 != null) {
            boolean var8 = false;

            for (AddonSkill var12 : AddonSkill.forBranch(var3)) {
               if (!AddonClientState.has(var12)) {
                  var8 = true;
                  break;
               }
            }

            var1.setReturnValue(var8 ? AddonClientState.get(var3).availablePoints() : 0);
         } else {
            if ("borya".equals(var2)) {
               if (!BoryaProgress.естьЧтоВзять()) {
                  var1.setReturnValue(0);
               }
            } else if ("fight".equals(var2)) {
               boolean var4 = false;

               for (String var6 : ALL_FIGHT_NODES) {
                  if (!FightProgress.взят(var6) && !OpenSkills.открыт("fight", var6)) {
                     var4 = true;
                     break;
                  }
               }

               if (!var4) {
                  var1.setReturnValue(0);
               }
            } else if ("mine".equals(var2)) {
               boolean var7 = false;

               for (String var11 : ALL_MINE_NODES) {
                  if (!MineProgress.скоро(var11) && !MineProgress.взят(var11) && !OpenSkills.открыт("mine", var11)) {
                     var7 = true;
                     break;
                  }
               }

               if (!var7) {
                  var1.setReturnValue(0);
               }
            }
         }
      }
   }

   @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$openAddonBranch(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      if (var5 == 0 && !this.заперто() && this.над != null) {
         for (AddonBranch var10 : AddonBranch.values()) {
            if (AddonClientState.get(var10).discovered && Boolean.TRUE.equals(this.над.get(var10.id))) {
               this.позади = true;
               Minecraft var11 = Minecraft.getInstance();
               var11.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
               var11.setScreen(new AddonBranchScreen((SkillsScreen)this, var10));
               var6.setReturnValue(true);
               return;
            }
         }
      }
   }
}
