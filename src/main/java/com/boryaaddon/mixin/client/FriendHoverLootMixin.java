package com.boryaaddon.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.donila.friend.client.skills.SkillHover", remap = false)
public abstract class FriendHoverLootMixin {
   @Shadow(remap = false)
   boolean дружба;
   @Shadow(remap = false)
   long биениеНачало;
   @Unique
   private long boryaaddon$lastFriendBurstMs = 0L;

   @Shadow(remap = false)
   abstract void всплеск(long var1);

   @Inject(target = @Desc(value = "мур", args = {}, ret = void.class), at = @At("TAIL"))
   private void boryaaddon$spawnFriendLootOnHover(CallbackInfo var1) {
      if (this.дружба) {
         long var2 = System.currentTimeMillis();
         if (var2 - this.boryaaddon$lastFriendBurstMs >= 1600L) {
            this.boryaaddon$lastFriendBurstMs = var2;
            this.всплеск(var2);
         }
      }
   }
}
