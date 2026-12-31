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
import net.minecraft.class_1282;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_3218;
import net.minecraft.class_3414;
import net.minecraft.class_4050;
import net.minecraft.class_5454;
import net.minecraft.class_8103;
import net.minecraft.class_8111;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BoryaEntity.class, remap = false)
public abstract class BoryaPortalMixin extends WalkerEntity implements BoryaFlightAccessor {
   protected BoryaPortalMixin(class_1299<? extends WalkerEntity> var1, class_1937 var2) {
      super(var1, var2);
   }

   @Override
   public void boryaaddon$setFallFlying(boolean var1) {
      this.method_5729(7, var1);
      if (var1) {
         this.method_24830(false);
         if (this.method_18376() != class_4050.field_18077) {
            this.method_18380(class_4050.field_18077);
         }
      } else if (this.method_18376() == class_4050.field_18077) {
         this.method_18380(class_4050.field_18076);
      }
   }

   @Inject(method = "method_5822(Z)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$allowPortalsOnlyThroughHelper(boolean var1, CallbackInfoReturnable<Boolean> var2) {
      var2.setReturnValue(PortalAndDimensionHelper.isCustomTeleportInProgress());
   }

   @Inject(method = "method_61113(Lnet/minecraft/class_1937;Lnet/minecraft/class_1937;)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$allowNetherAndEndChange(class_1937 var1, class_1937 var2, CallbackInfoReturnable<Boolean> var3) {
      if (PortalAndDimensionHelper.isAllowedDimension(var2)) {
         var3.setReturnValue(true);
      }
   }

   @Inject(method = "method_5731(Lnet/minecraft/class_5454;)Lnet/minecraft/class_1297;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$teleportToNetherOrEnd(class_5454 var1, CallbackInfoReturnable<class_1297> var2) {
      if (var1 != null && PortalAndDimensionHelper.isAllowedDimension(var1.comp_2820())) {
         BoryaEntity var3 = (BoryaEntity)this;
         class_5454 var4 = PortalAndDimensionHelper.ensurePlayerNearTransition(var3, var1);
         var2.setReturnValue(super.method_5731(var4));
      }
   }

   @Inject(target = @Desc(value = "неВСвоёмМире", args = {}, ret = boolean.class), at = @At("HEAD"), cancellable = true)
   private void boryaaddon$allowLivingInNetherAndEnd(CallbackInfoReturnable<Boolean> var1) {
      if (PortalAndDimensionHelper.isAllowedDimension(this.method_37908())) {
         var1.setReturnValue(false);
      }
   }

   @Inject(method = "method_5958()V", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$pauseGroundAiWhileFlying(CallbackInfo var1) {
      BoryaEntity var2 = (BoryaEntity)this;
      if (ElytraFlightHelper.isFlying(var2)) {
         this.method_5942().method_6340();
         var1.cancel();
      } else if (DragonFightHelper.isControllingBorya(var2)) {
         var1.cancel();
      }
   }

   @Inject(method = "method_5773()V", at = @At("TAIL"), remap = false)
   private void boryaaddon$fastResponsiveTick(CallbackInfo var1) {
      if (this.method_37908() instanceof class_3218 var3) {
         BoryaEntity var4 = (BoryaEntity)this;
         PortalAndDimensionHelper.tickEveryTick(var4, var3);
      }
   }

   @Inject(method = "method_5643(Lnet/minecraft/class_1282;F)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$netherFireImmunityAndPlayerHit(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      BoryaEntity var4 = (BoryaEntity)this;
      if (var1 != null) {
         if (this.method_37908() instanceof class_3218 var5) {
            long var8 = var5.method_8510();
            if (ElytraFlightHelper.isProtectedFromFlightDamage(var4, var8)
               && (var1.method_48789(class_8103.field_42250) || var1.method_49708(class_8111.field_42346))) {
               var3.setReturnValue(false);
               return;
            }

            if (DragonFightHelper.isProtectedFromCrystalBlast(var4, var8)
               && (var1.method_48789(class_8103.field_42249) || var1.method_48789(class_8103.field_42250))) {
               var3.setReturnValue(false);
               return;
            }
         }

         if (var1.method_48789(class_8103.field_42246)) {
            if (var1.method_49708(class_8111.field_51566)) {
               if (var4.method_6059(class_1294.field_5918)) {
                  var3.setReturnValue(false);
                  return;
               }
            } else if (var1.method_49708(class_8111.field_42338)) {
               if (var4.method_6059(class_1294.field_5918)) {
                  var3.setReturnValue(false);
                  return;
               }
            } else if (AddonSkillsData.has(AddonSkill.NETHER_LORD) || var4.method_6059(class_1294.field_5918)) {
               var3.setReturnValue(false);
               return;
            }
         }
      }
   }

   @Inject(method = "method_5643(Lnet/minecraft/class_1282;F)Z", at = @At("RETURN"), remap = false)
   private void boryaaddon$postHurtEmotionReaction(class_1282 var1, float var2, CallbackInfoReturnable<Boolean> var3) {
      if (Boolean.TRUE.equals(var3.getReturnValue()) && var1 != null && !(var2 <= 0.0F)) {
         BoryaEntity var4 = (BoryaEntity)this;
         if (var4.method_5805() && !var4.вОбмороке() && !var4.method_6113() && this.method_37908() instanceof class_3218 var5) {
            if (var1.method_49708(class_8111.field_51566)) {
               BoryaBugfixes281Helper.hopOffCampfire(var4, var5);
            }

            PlayerEmotionAndReactionsHelper.onBoryaDamaged(var4, var5, var1, var2);
         }
      }
   }

   @Inject(method = "method_5652(Lnet/minecraft/class_2487;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$saveAddonEntityState(class_2487 var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      ElytraFlightHelper.saveChestplateToNbt(var3, var1);
      AddonBoryaState.saveRescuedToNbt(var3, var1);
   }

   @Inject(method = "method_5749(Lnet/minecraft/class_2487;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$loadAddonEntityState(class_2487 var1, CallbackInfo var2) {
      BoryaEntity var3 = (BoryaEntity)this;
      ElytraFlightHelper.loadChestplateFromNbt(var3, var1);
      AddonBoryaState.loadRescuedFromNbt(var3, var1);
   }

   @Inject(method = "method_6011(Lnet/minecraft/class_1282;)Lnet/minecraft/class_3414;", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$removeDefaultCatHurtSound(class_1282 var1, CallbackInfoReturnable<class_3414> var2) {
      var2.setReturnValue(null);
   }

   @ModifyVariable(method = "method_5643(Lnet/minecraft/class_1282;F)Z", at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
   private float boryaaddon$netherHeatFurReduction(float var1, class_1282 var2) {
      if (var2 == null || var2.method_49708(class_8111.field_51566)) {
         return var1;
      } else if (var2.method_49708(class_8111.field_42338) && AddonSkillsData.has(AddonSkill.NETHER_LORD)) {
         return Math.max(1.0F, var1 * 0.35F);
      } else {
         return var2.method_48789(class_8103.field_42246) && AddonSkillsData.has(AddonSkill.NETHER_HEAT_FUR) ? var1 * 0.5F : var1;
      }
   }
}
