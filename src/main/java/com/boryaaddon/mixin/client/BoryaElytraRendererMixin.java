package com.boryaaddon.mixin.client;

import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.WalkerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaRenderer.class, remap = false)
public abstract class BoryaElytraRendererMixin extends WalkerRenderer {
   protected BoryaElytraRendererMixin(Context var1) {
      super(var1);
   }

   @Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$addElytraLayer(Context var1, CallbackInfo var2) {
      if (var1 != null) {
         this.addLayer(new WingsLayer(this, var1.getModelSet()));
      }
   }
}
