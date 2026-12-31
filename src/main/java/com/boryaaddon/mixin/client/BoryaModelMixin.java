package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaBobberRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel")
public final class BoryaModelMixin {
   @Inject(method = "prepareMobModel(Lnet/donila/friend/entity/WalkerEntity;FFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$holdRodArmPose(WalkerEntity entity, float limbSwing, float limbSwingAmount, float partialTick, CallbackInfo ci) {
      if (entity != null && entity.getMainHandItem().getItem() instanceof FishingRodItem) {
         PlayerModel<?> model = (PlayerModel<?>)this;
         if (model.rightArmPose == ArmPose.EMPTY) {
            model.rightArmPose = ArmPose.ITEM;
         }
      }
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$raiseFishingRodArm(
      WalkerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci
   ) {
      if (entity != null) {
         PlayerModel<?> model = (PlayerModel<?>)this;
         Item held = entity.getMainHandItem().getItem();
         if (held instanceof FishingRodItem && BoryaBobberRenderer.isBoryaCasting(entity.getId())) {
            if (model.attackTime <= 0.0F) {
               model.rightArm.xRot = -0.54F + Mth.sin(ageInTicks * 0.08F) * 0.025F;
               model.rightArm.yRot = -0.08F;
               model.rightArm.zRot = 0.04F;
               model.rightSleeve.copyFrom(model.rightArm);
            }
         } else {
            boolean holdingMiningTool = held instanceof PickaxeItem || held instanceof AxeItem || held instanceof ShovelItem || held instanceof HoeItem;
            if ((holdingMiningTool || model.attackTime > 0.0F) && Math.abs(headPitch) > 18.0F && !entity.isSleeping()) {
               float pitchRad = Mth.clamp(headPitch * (float) (Math.PI / 180.0) * 0.72F, -1.15F, 1.05F);
               model.rightArm.xRot += pitchRad;
               model.rightSleeve.copyFrom(model.rightArm);
            }
         }
      }
   }
}
