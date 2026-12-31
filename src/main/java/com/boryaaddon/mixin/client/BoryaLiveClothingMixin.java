package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaLiveClothingLayer;
import net.donila.friend.client.BoryaRenderer;
import net.donila.friend.client.WalkerRenderer;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_3883;
import net.minecraft.class_591;
import net.minecraft.class_5617.class_5618;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BoryaRenderer.class, remap = false)
public abstract class BoryaLiveClothingMixin extends WalkerRenderer {
   protected BoryaLiveClothingMixin(class_5618 var1) {
      super(var1);
   }

   @Inject(method = "<init>", at = @At("TAIL"), require = 0, remap = false)
   private void boryaaddon$addLiveClothingLayer(class_5618 var1, CallbackInfo var2) {
      this.method_4046(new BoryaLiveClothingLayer((class_3883<WalkerEntity, class_591<WalkerEntity>>)this));
   }
}
