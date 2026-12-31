package com.boryaaddon.mixin.client;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.BoryaModel", priority = 1200, remap = false)
public abstract class BoryaDrinkAnimMixin extends PlayerModel<WalkerEntity> {
   protected BoryaDrinkAnimMixin(ModelPart var1, boolean var2) {
      super(var1, var2);
   }

   @Inject(method = "setupAnim(Lnet/donila/friend/entity/WalkerEntity;FFFFF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$animateDrinkItem(WalkerEntity var1, float var2, float var3, float var4, float var5, float var6, CallbackInfo var7) {
      if (var1 != null && var1.isUsingItem()) {
         ItemUseAnimation var8 = var1.getUseItem().getUseAnimation();
         if (var8 == ItemUseAnimation.DRINK || var8 == ItemUseAnimation.EAT) {
            boolean var9 = var1.getUsedItemHand() == InteractionHand.MAIN_HAND;
            float var10 = Mth.sin(var4 * (var8 == ItemUseAnimation.DRINK ? 0.85F : 1.15F)) * (var8 == ItemUseAnimation.DRINK ? 0.08F : 0.14F);
            if (var9) {
               this.rightArm.xRot = (var8 == ItemUseAnimation.DRINK ? -1.35F : -1.18F) + var10;
               this.rightArm.yRot = -0.38F;
               this.rightArm.zRot = 0.12F;
               this.rightSleeve.copyFrom(this.rightArm);
            } else {
               this.leftArm.xRot = (var8 == ItemUseAnimation.DRINK ? -1.35F : -1.18F) + var10;
               this.leftArm.yRot = 0.38F;
               this.leftArm.zRot = -0.12F;
               this.leftSleeve.copyFrom(this.leftArm);
            }

            if (var8 == ItemUseAnimation.DRINK) {
               this.head.xRot = -0.22F + var10 * 0.45F;
               this.hat.copyFrom(this.head);
            }
         }
      }
   }
}
