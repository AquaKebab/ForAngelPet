package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaBobberRenderer;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public final class ItemInHandRendererMixin {
   @Inject(method = "renderItem", at = @At("HEAD"))
   private void boryaaddon$captureFishingRodTip(
      LivingEntity entity, ItemStack stack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource buffer, int seed, CallbackInfo ci
   ) {
      if (!leftHand && displayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
         if (entity != null && stack != null && stack.getItem() instanceof FishingRodItem) {
            if (BoryaBobberRenderer.isBoryaCasting(entity.getId())) {
               Minecraft mc = Minecraft.getInstance();
               if (mc.level != null) {
                  poseStack.pushPose();

                  try {
                     BlockStateModel model = mc.getItemRenderer().getModel(stack, entity.level(), entity, entity.getId());
                     model.getTransforms().getTransform(displayContext).apply(false, poseStack);
                     poseStack.translate(-0.5F, -0.5F, -0.5F);
                     Vector4f tipLocal = new Vector4f(0.875F, 0.90625F, 0.5F, 1.0F);
                     poseStack.last().pose().transform(tipLocal);
                     Vec3 camPos = mc.gameRenderer.getMainCamera().getPosition();
                     Vec3 worldTip = new Vec3(camPos.x + tipLocal.x(), camPos.y + tipLocal.y(), camPos.z + tipLocal.z());
                     if (worldTip.distanceToSqr(entity.getX(), entity.getY() + 1.0, entity.getZ()) <= 9.0) {
                        BoryaBobberRenderer.recordRodTip(entity.getId(), worldTip);
                     }
                  } finally {
                     poseStack.popPose();
                  }
               }
            }
         }
      }
   }
}
