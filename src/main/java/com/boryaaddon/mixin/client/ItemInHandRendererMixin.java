package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaBobberRenderer;
import net.minecraft.class_1087;
import net.minecraft.class_1309;
import net.minecraft.class_1787;
import net.minecraft.class_1799;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_759;
import net.minecraft.class_811;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(class_759.class)
public final class ItemInHandRendererMixin {
   @Inject(method = "renderItem", at = @At("HEAD"))
   private void boryaaddon$captureFishingRodTip(
      class_1309 entity, class_1799 stack, class_811 displayContext, boolean leftHand, class_4587 poseStack, class_4597 buffer, int seed, CallbackInfo ci
   ) {
      if (!leftHand && displayContext == class_811.field_4320) {
         if (entity != null && stack != null && stack.method_7909() instanceof class_1787) {
            if (BoryaBobberRenderer.isBoryaCasting(entity.method_5628())) {
               class_310 mc = class_310.method_1551();
               if (mc.field_1687 != null) {
                  poseStack.method_22903();

                  try {
                     class_1087 model = mc.method_1480().method_4019(stack, entity.method_37908(), entity, entity.method_5628());
                     model.method_4709().method_3503(displayContext).method_23075(false, poseStack);
                     poseStack.method_46416(-0.5F, -0.5F, -0.5F);
                     Vector4f tipLocal = new Vector4f(0.875F, 0.90625F, 0.5F, 1.0F);
                     poseStack.method_23760().method_23761().transform(tipLocal);
                     class_243 camPos = mc.field_1773.method_19418().method_19326();
                     class_243 worldTip = new class_243(camPos.field_1352 + tipLocal.x(), camPos.field_1351 + tipLocal.y(), camPos.field_1350 + tipLocal.z());
                     if (worldTip.method_1028(entity.method_23317(), entity.method_23318() + 1.0, entity.method_23321()) <= 9.0) {
                        BoryaBobberRenderer.recordRodTip(entity.method_5628(), worldTip);
                     }
                  } finally {
                     poseStack.method_22909();
                  }
               }
            }
         }
      }
   }
}
