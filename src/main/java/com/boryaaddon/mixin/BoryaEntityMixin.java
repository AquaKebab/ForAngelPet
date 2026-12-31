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
import net.minecraft.class_1282;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2398;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_7;
import net.minecraft.class_8103;
import net.minecraft.class_8111;
import net.minecraft.class_9236;
import net.minecraft.class_1297.class_5529;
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
         class_1937 var3 = var2.method_37908();
         if (var3 instanceof class_3218 var4) {
            if (var2.method_5805() && var2.method_23318() < var4.method_31607() - 8.0) {
               BoryaMultiplayerHelper.rescueFromVoid(var2, var4);
               return;
            }

            if (var2.field_6012 % 20 == 0) {
               BoryaMultiplayerHelper.recordSafeGround(var2, var4);
            }
         }

         if (BoryaCombatHelper.abortAllIfIncapacitated(var2)) {
            return;
         }

         boryaaddon$alignSwimmingFacing(var2);
         if (var3 instanceof class_3218 var6) {
            if (var2.field_6012 == 1 || var2.field_6012 % 200 == 0) {
               var2.method_5941(class_7.field_3, -1.0F);
               var2.method_5941(class_7.field_9, 16.0F);
            }

            CoreBugFixHooks.checkTeleportAndRemoteBreakGuard(var2, var6);
            CoreBugFixHooks.tickAnimatedEat(var2, var6);
            boryaaddon$applyActiveMineHeadLock(var2, var6);
            if (var2.field_6012 % 2 == 0) {
               BoryaBugfixes281Helper.tickFastMovementFixes(var2, var6);
            }

            if (var2.field_6012 % 4 == 0) {
               FriendshipPerks.tickFast(var2);
            }

            if (var2.field_6012 % 20 == 0) {
               FriendshipPerks.tickSecond(var2);
            }
         }
      } catch (Throwable var5) {
      }
   }

   @Unique
   private static void boryaaddon$alignSwimmingFacing(BoryaEntity var0) {
      if (var0.method_5805() && !var0.method_6113() && !var0.method_5765() && !var0.погиб() && !var0.вОбмороке()) {
         if (var0.method_5799()) {
            if (var0.method_5681() || var0.method_18376() == class_4050.field_18079) {
               double var1 = var0.method_23317() - var0.field_6014;
               double var3 = var0.method_23321() - var0.field_5969;
               double var5 = var1 * var1 + var3 * var3;
               if (var5 < 0.001) {
                  class_243 var7 = var0.method_18798();
                  double var8 = var7.field_1352;
                  double var10 = var7.field_1350;
                  if (var8 * var8 + var10 * var10 < 0.002) {
                     return;
                  }

                  var1 = var8;
                  var3 = var10;
               }

               float var15 = (float)(class_3532.method_15349(var3, var1) * (180.0 / Math.PI)) - 90.0F;
               float var16 = class_3532.method_15393(var15 - var0.field_6283);
               float var9 = Math.abs(var16) > 90.0F ? 45.0F : 28.0F;
               float var17 = class_3532.method_15363(var16, -var9, var9);
               var0.field_6283 += var17;
               if (Math.abs(var0.field_6283 - var0.field_6220) > 180.0F) {
                  var0.field_6220 = var0.field_6283 - var17;
               }

               float var11 = class_3532.method_15393(var15 - var0.method_36454());
               float var12 = class_3532.method_15363(var11, -var9, var9);
               var0.method_36456(var0.method_36454() + var12);
               if (Math.abs(var0.method_36454() - var0.field_5982) > 180.0F) {
                  var0.field_5982 = var0.method_36454() - var12;
               }

               float var13 = class_3532.method_15393(var0.method_5791() - var0.field_6283);
               if (Math.abs(var13) > 35.0F) {
                  float var14 = var0.field_6283 + class_3532.method_15363(var13, -35.0F, 35.0F);
                  var0.method_5847(var14);
                  if (Math.abs(var0.field_6241 - var0.field_6259) > 180.0F) {
                     var0.field_6259 = var14;
                  }
               }
            }
         }
      }
   }

   @Unique
   private static void boryaaddon$applyActiveMineHeadLock(BoryaEntity var0, class_3218 var1) {
      if (var0.method_5805() && !var0.погиб() && !var0.method_6113() && !var0.вОбмороке()) {
         AddonBoryaState.Data var2 = AddonBoryaState.of(var0);
         long var3 = var1.method_8510();
         if (var2.pendingBreakPos != null) {
            if (var3 > var2.pendingBreakUntilTick) {
               var2.pendingBreakPos = null;
               var2.pendingBreakState = null;
            } else if (!var1.method_8320(var2.pendingBreakPos).method_27852(var2.pendingBreakState.method_26204())) {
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
               class_243 var5 = class_243.method_24953(var2.activeMineAimPos);
               if (!(var0.method_5707(var5) > 42.0)) {
                  class_243 var6 = var0.method_33571();
                  double var7 = var5.field_1352 - var6.field_1352;
                  double var9 = var5.field_1351 - var6.field_1351;
                  double var11 = var5.field_1350 - var6.field_1350;
                  double var13 = Math.hypot(var7, var11);
                  float var15 = var13 >= 0.08 ? (float)(class_3532.method_15349(var11, var7) * (180.0 / Math.PI)) - 90.0F : var0.method_5791();
                  float var16 = class_3532.method_15363((float)(-(class_3532.method_15349(var9, Math.max(0.05, var13)) * (180.0 / Math.PI))), -85.0F, 85.0F);
                  var0.eyes().смотреть(var5, false);
                  if (var0.eyes() instanceof EyesPitchAccessor var18) {
                     var18.boryaaddon$forceHeadPitch(var16);
                  }

                  var0.method_5988().method_6230(var5.field_1352, var5.field_1351, var5.field_1350, 18.0F, 18.0F);
                  float var21 = class_3532.method_15388(var0.method_5791(), var15, 16.0F);
                  float var19 = class_3532.method_15388(var0.field_6283, var15, 10.0F);
                  float var20 = class_3532.method_15388(var0.method_36455(), var16, 14.0F);
                  var0.method_5847(var21);
                  var0.method_5636(var19);
                  var0.method_36456(var19);
                  var0.method_36457(var20);
               }
            }
         }
      }
   }

   @Inject(method = "given", at = @At("TAIL"))
   private void boryaaddon$onGivenGift(class_1657 var1, class_1799 var2, CallbackInfo var3) {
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
      if (var4.method_37908() instanceof class_3218 var8 && var2 != null && !var2.method_7960()) {
         boolean var9 = var2.method_31574(class_1802.field_8477)
            || var2.method_31574(class_1802.field_8603)
            || var2.method_31574(class_1802.field_8687)
            || var2.method_31574(class_1802.field_8463)
            || var2.method_31574(class_1802.field_8367)
            || var2.method_31574(class_1802.field_8509)
            || var2.method_31574(class_1802.field_8373)
            || var2.method_31574(class_1802.field_17534)
            || var2.method_31574(class_1802.field_8423)
            || var2.method_31574(class_1802.field_16998)
            || var2.method_31573(class_3489.field_20344);
         AddonObserver.onFriendshipMoment(var4, var8, var9 ? 3 : 2, true);
         if (var2.method_31574(class_1802.field_8477) || var2.method_31574(class_1802.field_8603)) {
            class_3222 var10 = var1 instanceof class_3222 var11 ? var11 : null;
            if (var10 == null) {
               double var19 = 576.0;

               for (class_3222 var14 : var8.method_18456()) {
                  if (var14 != null && var14.method_5805() && !var14.method_7325()) {
                     double var15 = var14.method_5858(var4);
                     if (var15 < var19) {
                        var19 = var15;
                        var10 = var14;
                     }
                  }
               }
            }

            BoryaDiaryData.onDiamondFound(var8, var10);
         }

         if (var2.method_7909() instanceof class_1787) {
            AddonSkillsData var18 = AddonSkillsData.get(var8.method_8503());
            if (AddonSkillsData.has(AddonSkill.FISH_CAST)) {
               AddonSpeech.speakExact(
                  var4, "о, удочка! спасибо, припрячу в мешок, пошли рыбачить!", "радость", 9, (String)null, var1 != null ? var1.method_33571() : null
               );
            } else if (AddonSkillsData.isDiscovered(AddonBranch.FISH)) {
               AddonSpeech.speakExact(
                  var4,
                  "о, удочка! открой Первый заброс в Рыбалке (K) и пойдём на берег!",
                  "радость",
                  9,
                  (String)null,
                  var1 != null ? var1.method_33571() : null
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
                  var1 != null ? var1.method_33571() : null
               );
            }

            CoreBugFixHooks.markGiftSpoken(var4, var8.method_8510());
         } else {
            CoreBugFixHooks.onGiftGivenFallback(var4, var8, var1, var2, var6);
         }
      }
   }

   @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
   private void boryaaddon$onHurtReactions(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      try {
         BoryaEntity var4 = (BoryaEntity)this;
         if (var4.method_37908() instanceof class_3218 var6) {
            if (var1 != null && var1.method_49708(class_8111.field_42347) && var4.method_5805() && BoryaMultiplayerHelper.rescueFromVoid(var4, var6)) {
               var3.setReturnValue(false);
               return;
            }

            if (var4.method_5805() && (var4.погиб() || var4.вОбмороке()) && (var1 == null || !var1.method_48789(class_8103.field_42242))) {
               if (var4.method_32312() > 0) {
                  var4.method_32317(0);
               }

               var3.setReturnValue(false);
               return;
            }

            if (var4.method_5805() && !var4.погиб() && !var4.вОбмороке() && !var4.method_6113() && var1 != null) {
               if (var1.method_49708(class_8111.field_47737) || var1.method_5526() instanceof class_9236) {
                  var4.field_6017 = 0.0F;
                  if (var4.method_5740() && !ElytraFlightHelper.isFlying(var4)) {
                     var4.method_5875(false);
                  }
               }

               if (BoryaNativePerks.has("ловк5") && var1.method_5529() instanceof class_1588 && var6.method_8409().method_43057() < 0.05F) {
                  var6.method_14199(class_2398.field_11204, var4.method_23317(), var4.method_23318() + 0.8, var4.method_23321(), 6, 0.25, 0.2, 0.25, 0.04);
                  var6.method_8396((class_1657)null, var4.method_24515(), class_3417.field_14706, class_3419.field_15254, 0.5F, 1.55F);
                  var3.setReturnValue(false);
                  return;
               }
            }
         }
      } catch (Throwable var7) {
      }
   }

   @Inject(method = "hurt", at = @At("RETURN"))
   private void boryaaddon$onPostHurtGenericReaction(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      try {
         BoryaEntity var4 = (BoryaEntity)this;
         if (BoryaCombatHelper.isIncapacitated(var4)) {
            return;
         }

         if (!Boolean.TRUE.equals(var3.getReturnValue()) || var1 == null) {
            return;
         }

         if (var4.method_37908() instanceof class_3218 var6 && var4.method_5805() && !var4.погиб() && !var4.вОбмороке() && !var4.method_6113()) {
            long var7 = var6.method_8510();
            AddonBoryaState.Data var9 = AddonBoryaState.of(var4);
            class_1297 var10 = var1.method_5529();
            boolean var11 = var1.method_48789(class_8103.field_42246)
               || var1.method_49708(class_8111.field_42339)
               || var1.method_49708(class_8111.field_42344)
               || var1.method_49708(class_8111.field_42353)
               || var1.method_49708(class_8111.field_42342)
               || var1.method_49708(class_8111.field_42340)
               || var1.method_49708(class_8111.field_42354)
               || var1.method_48789(class_8103.field_42250)
               || var1.method_49708(class_8111.field_42349)
               || var1.method_49708(class_8111.field_42350);
            if (!(var10 instanceof class_1657) && !var11 && var2 >= 1.5F && var7 >= var9.nextHurtReactTick) {
               var9.nextHurtReactTick = var7 + 160L;
               AddonSpeech.speak(var4, AddonSpeech.Group.BORYA_HURT_GENERIC, (class_243)null, false, 140L);
            }
         }
      } catch (Throwable var12) {
      }
   }

   @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
   private float boryaaddon$reduceHazardDamage(float var1, class_1282 var2) {
      try {
         if (var2 == null) {
            return var1;
         }

         float var3 = var1;
         if (var2.method_49708(class_8111.field_51566)) {
            return var1;
         }

         if (AddonSkillsData.has(AddonSkill.FRIEND_SOULBOUND) && (var2.method_48789(class_8103.field_42250) || var2.method_48789(class_8103.field_42246))) {
            var3 = var1 * 0.7F;
         }

         if (BoryaNativePerks.has("ловк5") && var2.method_48789(class_8103.field_42250)) {
            var3 *= 0.4F;
         }

         return var3;
      } catch (Throwable var4) {
         return var1;
      }
   }

   @Inject(method = "die", at = @At("HEAD"))
   private void boryaaddon$dropRescuedLootOnDie(class_1282 var1, CallbackInfo var2) {
      try {
         BoryaEntity var3 = (BoryaEntity)this;
         if (var3.method_37908() instanceof class_3218 var5) {
            try {
               var3.stop();
            } catch (Throwable var10) {
            }

            CoreBugFixHooks.cancelAllPhase8Tasks(var3);
            boolean var6 = var1 != null && var1.method_48789(class_8103.field_42242);
            if (!var6) {
               ElytraFlightHelper.forceLandIfFlying(var3);
               return;
            }

            BoryaMultiplayerHelper.onBoryaTrueDeath(var3, var5);
            BoryaMultiplayerHelper.onBoryaRemovedOrLost(var3, var5, class_5529.field_26998);
            ElytraFlightHelper.dropSavedChestplateOnDeath(var3, var5);
            AddonBoryaState.Data var7 = AddonBoryaState.of(var3);
            if (!var7.rescuedItems.isEmpty()) {
               for (class_1799 var9 : var7.rescuedItems) {
                  if (!var9.method_7960()) {
                     var5.method_8649(new class_1542(var5, var3.method_23317(), var3.method_23318() + 0.3, var3.method_23321(), var9.method_7972()));
                  }
               }

               var7.rescuedItems.clear();
               var7.rescueDeathPos = null;
               var7.rescueDeathDim = null;
            }

            if (!var7.targetedMineCollected.isEmpty()) {
               for (class_1799 var13 : var7.targetedMineCollected) {
                  if (var13 != null && !var13.method_7960()) {
                     var5.method_8649(new class_1542(var5, var3.method_23317(), var3.method_23318() + 0.3, var3.method_23321(), var13.method_7972()));
                  }
               }

               var7.targetedMineCollected.clear();
            }
         }
      } catch (Throwable var11) {
      }
   }
}
