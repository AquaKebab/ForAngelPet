package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaPetClient;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemInHandRenderer.class, remap = false)
public abstract class PlayerPetHandMixin {
   @Inject(
      method = "renderArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FFLnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 0,
      remap = false
   )
   private void boryaaddon$renderFirstPersonPetHand(
      AbstractClientPlayer var1,
      float var2,
      float var3,
      InteractionHand var4,
      float var5,
      ItemStack var6,
      float var7,
      PoseStack var8,
      MultiBufferSource var9,
      int var10,
      CallbackInfo var11
   ) {
      if (var1 != null && BoryaPetClient.hasAnyActiveScene()) {
         try {
            Minecraft var12 = Minecraft.getInstance();
            int var13 = var12 != null && var12.player == var1 ? BoryaPetClient.getLocalCameraSceneType() : -1;
            int var14 = BoryaPetClient.getSocialSceneTypeForPlayer(var1.getUUID());
            if (var14 == 2 || var14 == 1 || var13 == 2 || var13 == 1) {
               var11.cancel();
            }
         } catch (Throwable var15) {
         }
      }
   }
}
