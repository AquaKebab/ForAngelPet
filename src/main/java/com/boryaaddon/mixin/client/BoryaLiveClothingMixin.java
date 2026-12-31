package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaLiveClothingLayer;
import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaRenderer.class, remap = false)
public abstract class BoryaLiveClothingMixin extends WalkerRenderer {
   protected BoryaLiveClothingMixin(Context var1) {
      super(var1);
   }

   @Inject(method = "<init>", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$addLiveClothingLayer(Context var1, CallbackInfo var2) {
      this.addLayer(new BoryaLiveClothingLayer((RenderLayerParent<WalkerEntity, PlayerModel<WalkerEntity>>)this));
   }
}
