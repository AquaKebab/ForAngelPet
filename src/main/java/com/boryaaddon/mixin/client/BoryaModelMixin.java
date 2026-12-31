package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaBobberRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1743;
import net.minecraft.class_1787;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_3532;
import net.minecraft.class_591;
import net.minecraft.class_572.class_573;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel")
public final class BoryaModelMixin {
   @Inject(method = "prepareMobModel(Lnet/donila/friend/entity/WalkerEntity;FFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$holdRodArmPose(WalkerEntity entity, float limbSwing, float limbSwingAmount, float partialTick, CallbackInfo ci) {
      if (entity != null && entity.method_6047().method_7909() instanceof class_1787) {
         class_591<?> model = (class_591<?>)this;
         if (model.field_3395 == class_573.field_3409) {
            model.field_3395 = class_573.field_3410;
         }
      }
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$raiseFishingRodArm(
      WalkerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci
   ) {
      if (entity != null) {
         class_591<?> model = (class_591<?>)this;
         class_1792 held = entity.method_6047().method_7909();
         if (held instanceof class_1787 && BoryaBobberRenderer.isBoryaCasting(entity.method_5628())) {
            if (model.field_3447 <= 0.0F) {
               model.field_3401.field_3654 = -0.54F + class_3532.method_15374(ageInTicks * 0.08F) * 0.025F;
               model.field_3401.field_3675 = -0.08F;
               model.field_3401.field_3674 = 0.04F;
               model.field_3486.method_17138(model.field_3401);
            }
         } else {
            boolean holdingMiningTool = held instanceof class_1810 || held instanceof class_1743 || held instanceof class_1821 || held instanceof class_1794;
            if ((holdingMiningTool || model.field_3447 > 0.0F) && Math.abs(headPitch) > 18.0F && !entity.method_6113()) {
               float pitchRad = class_3532.method_15363(headPitch * (float) (Math.PI / 180.0) * 0.72F, -1.15F, 1.05F);
               model.field_3401.field_3654 += pitchRad;
               model.field_3486.method_17138(model.field_3401);
            }
         }
      }
   }
}
