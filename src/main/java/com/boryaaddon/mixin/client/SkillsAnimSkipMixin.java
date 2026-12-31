package com.boryaaddon.mixin.client;

import com.boryaaddon.client.AddonClientState;
import com.boryaaddon.client.BoryaAddonClient;
import com.boryaaddon.skills.AddonBranch;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.donila.friend.client.skills.SkillBranches;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.skills.FightProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.skills.SkillTiers;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SkillsScreen.class, remap = false)
public abstract class SkillsAnimSkipMixin extends class_437 {
   @Unique
   private static boolean boryaaddon$reflInit = false;
   @Unique
   private static Field boryaaddon$fUpgrades;
   @Unique
   private static Field boryaaddon$fOpening;
   @Unique
   private static Field boryaaddon$fHovers;
   @Unique
   private static Field boryaaddon$fKeyReleased;
   @Unique
   private static Method boryaaddon$mLocked;
   @Unique
   private static Method boryaaddon$mOpeningDone;
   @Unique
   private static Field boryaaddon$fOpeningT0;
   @Unique
   private static Field boryaaddon$fOpeningBoryaSnd;
   @Unique
   private static Field boryaaddon$fOpeningFlew;
   @Unique
   private static Field boryaaddon$fHoverBranch;
   @Unique
   private static Field boryaaddon$fHoverShards;
   @Unique
   private static Field boryaaddon$fHoverLock;
   @Unique
   private static Field boryaaddon$fHoverLockBroken;
   @Unique
   private static Field boryaaddon$fHoverSelfClip;
   @Unique
   private static Method boryaaddon$mHoverClearUpgrade;
   @Unique
   private static Object boryaaddon$lockNoneEnum;

   protected SkillsAnimSkipMixin(class_2561 var1) {
      super(var1);
   }

   @Unique
   private static void boryaaddon$ensureRefl() {
      if (!boryaaddon$reflInit) {
         boryaaddon$reflInit = true;

         try {
            boryaaddon$fUpgrades = SkillsScreen.class.getDeclaredField("повышения");
            boryaaddon$fUpgrades.setAccessible(true);
            boryaaddon$fOpening = SkillsScreen.class.getDeclaredField("появление");
            boryaaddon$fOpening.setAccessible(true);
            boryaaddon$fHovers = SkillsScreen.class.getDeclaredField("наведение");
            boryaaddon$fHovers.setAccessible(true);
            boryaaddon$fKeyReleased = SkillsScreen.class.getDeclaredField("клавишаОтпущена");
            boryaaddon$fKeyReleased.setAccessible(true);
            boryaaddon$mLocked = SkillsScreen.class.getDeclaredMethod("заперто");
            boryaaddon$mLocked.setAccessible(true);
            Class var0 = Class.forName("net.donila.friend.client.skills.SkillOpening");
            boryaaddon$mOpeningDone = var0.getDeclaredMethod("встали", long.class);
            boryaaddon$mOpeningDone.setAccessible(true);
            boryaaddon$fOpeningT0 = var0.getDeclaredField("t0");
            boryaaddon$fOpeningT0.setAccessible(true);
            boryaaddon$fOpeningBoryaSnd = var0.getDeclaredField("звукБори");
            boryaaddon$fOpeningBoryaSnd.setAccessible(true);
            boryaaddon$fOpeningFlew = var0.getDeclaredField("вылетел");
            boryaaddon$fOpeningFlew.setAccessible(true);
            Class var1 = Class.forName("net.donila.friend.client.skills.SkillHover");
            boryaaddon$fHoverBranch = var1.getDeclaredField("ветка");
            boryaaddon$fHoverBranch.setAccessible(true);
            boryaaddon$fHoverShards = var1.getDeclaredField("осколки");
            boryaaddon$fHoverShards.setAccessible(true);
            boryaaddon$fHoverLock = var1.getDeclaredField("замок");
            boryaaddon$fHoverLock.setAccessible(true);
            boryaaddon$fHoverLockBroken = var1.getDeclaredField("сломан");
            boryaaddon$fHoverLockBroken.setAccessible(true);
            boryaaddon$fHoverSelfClip = var1.getDeclaredField("сам");
            boryaaddon$fHoverSelfClip.setAccessible(true);
            boryaaddon$mHoverClearUpgrade = var1.getDeclaredMethod("снятьПовышение");
            boryaaddon$mHoverClearUpgrade.setAccessible(true);
            Class var2 = Class.forName("net.donila.friend.client.skills.SkillHover$Замок");

            for (Object var6 : var2.getEnumConstants()) {
               if ("НЕТ".equals(((Enum)var6).name())) {
                  boryaaddon$lockNoneEnum = var6;
                  break;
               }
            }
         } catch (Throwable var7) {
         }
      }
   }

   @Unique
   private boolean boryaaddon$isAnimating() {
      boryaaddon$ensureRefl();

      try {
         if (boryaaddon$mLocked != null && Boolean.TRUE.equals(boryaaddon$mLocked.invoke(this))) {
            return true;
         }

         Object var1 = boryaaddon$fOpening != null ? boryaaddon$fOpening.get(this) : null;
         if (var1 != null && boryaaddon$mOpeningDone != null) {
            long var2 = class_156.method_658();
            if (!Boolean.TRUE.equals(boryaaddon$mOpeningDone.invoke(var1, var2))) {
               return true;
            }
         }
      } catch (Throwable var4) {
      }

      return false;
   }

   @Unique
   private boolean boryaaddon$isUpgradeLocked() {
      boryaaddon$ensureRefl();

      try {
         return boryaaddon$mLocked != null && Boolean.TRUE.equals(boryaaddon$mLocked.invoke(this));
      } catch (Throwable var2) {
         return false;
      }
   }

   @Unique
   private void boryaaddon$skipAllAnimations() {
      boryaaddon$ensureRefl();

      try {
         Object var1 = boryaaddon$fOpening != null ? boryaaddon$fOpening.get(this) : null;
         if (var1 != null) {
            if (boryaaddon$fOpeningT0 != null) {
               boryaaddon$fOpeningT0.setLong(var1, class_156.method_658() - 10000L);
            }

            if (boryaaddon$fOpeningBoryaSnd != null) {
               boryaaddon$fOpeningBoryaSnd.setBoolean(var1, true);
            }

            if (boryaaddon$fOpeningFlew != null && boryaaddon$fOpeningFlew.get(var1) instanceof boolean[] var3) {
               Arrays.fill(var3, true);
            }
         }

         if ((boryaaddon$fHovers != null ? boryaaddon$fHovers.get(this) : null) instanceof Map var13) {
            for (Object var5 : var13.values()) {
               if (var5 != null) {
                  if (boryaaddon$mHoverClearUpgrade != null) {
                     boryaaddon$mHoverClearUpgrade.invoke(var5);
                  }

                  if (boryaaddon$fHoverShards != null && boryaaddon$fHoverShards.get(var5) instanceof List var7) {
                     var7.clear();
                  }

                  if ((boryaaddon$fHoverBranch != null ? boryaaddon$fHoverBranch.get(var5) : null) instanceof SkillBranches.Ветка var15) {
                     String var8 = var15.id();
                     int var9 = SkillTiers.ступень(var8);
                     SkillTiers.показать(var8, var9);
                     AddonBranch var10 = AddonBranch.byId(var8);
                     if (var10 != null) {
                        AddonClientState.markLocalTierSeen(var10, var9);
                        BoryaAddonClient.sendMarkTierSeen(var10, var9);
                     }

                     if ("fight".equals(var8) && OpenSkills.бой()) {
                        FightProgress.замокСломан(true);
                        if (boryaaddon$fHoverLock != null && boryaaddon$lockNoneEnum != null) {
                           boryaaddon$fHoverLock.set(var5, boryaaddon$lockNoneEnum);
                        }

                        if (boryaaddon$fHoverLockBroken != null) {
                           boryaaddon$fHoverLockBroken.setLong(var5, Long.MIN_VALUE);
                        }

                        if (boryaaddon$fHoverSelfClip != null) {
                           boryaaddon$fHoverSelfClip.setBoolean(var5, false);
                        }
                     }
                  }
               }
            }
         }
      } catch (Throwable var11) {
      }
   }

   @Inject(method = "method_25422()Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$alwaysAllowEscClose(CallbackInfoReturnable<Boolean> var1) {
      var1.setReturnValue(true);
   }

   @Inject(method = "method_25432()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$finishPendingOnRemoved(CallbackInfo var1) {
      if (this.boryaaddon$isUpgradeLocked()) {
         this.boryaaddon$skipAllAnimations();
      }
   }

   @Inject(method = "method_25404(III)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$skipOrExitOnKey(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      if (var1 == 256) {
         if (this.boryaaddon$isAnimating()) {
            this.boryaaddon$skipAllAnimations();
         }

         this.method_25419();
         var4.setReturnValue(true);
      } else {
         if (SkillsScreen.клавиша != null && SkillsScreen.клавиша.method_1417(var1, var2) && this.boryaaddon$isUpgradeLocked()) {
            boolean var5 = true;

            try {
               if (boryaaddon$fKeyReleased != null) {
                  var5 = boryaaddon$fKeyReleased.getBoolean(this);
               }
            } catch (Throwable var7) {
            }

            if (var5) {
               this.boryaaddon$skipAllAnimations();
               this.method_25419();
               var4.setReturnValue(true);
               return;
            }
         }

         if ((var1 == 32 || var1 == 257 || var1 == 335) && this.boryaaddon$isAnimating()) {
            this.boryaaddon$skipAllAnimations();
            var4.setReturnValue(true);
         }
      }
   }

   @Inject(method = "method_25402(DDI)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$skipOrDoneOnClick(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      if (this.boryaaddon$isUpgradeLocked()) {
         boolean var7 = Math.abs(var1 - this.field_22789 * 0.5) <= 105.0 && var3 >= this.field_22790 - 42;
         this.boryaaddon$skipAllAnimations();
         if (var7) {
            this.method_25419();
         }

         var6.setReturnValue(true);
      }
   }

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("HEAD"), remap = false)
   private void boryaaddon$clearDepthBeforeSkillsRender(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (var1 != null) {
         var1.method_51452();
      }

      RenderSystem.depthMask(true);
      RenderSystem.clearDepth(1.0);
      RenderSystem.clear(256, class_310.field_1703);
   }

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$drawSkipHint(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      boolean var6 = var2 <= -5000 && var3 <= -5000;
      if (var6) {
         if (var1 != null) {
            var1.method_51452();
         }

         RenderSystem.depthMask(true);
         RenderSystem.clearDepth(1.0);
         RenderSystem.clear(256, class_310.field_1703);
      } else {
         if (this.boryaaddon$isUpgradeLocked() && this.field_22793 != null) {
            String var7 = "§eПробел / Клик §7— пропустить анимацию  §8|  §eESC §7— выйти";
            int var8 = Math.max(8, this.field_22790 - 44);
            var1.method_25300(this.field_22793, var7, this.field_22789 / 2, var8, 16777215);
         }
      }
   }
}
