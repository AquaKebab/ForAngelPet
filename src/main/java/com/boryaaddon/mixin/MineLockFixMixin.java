package com.boryaaddon.mixin;

import com.boryaaddon.ai.MineLockAccessor;
import net.donila.friend.task.Шахта;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Шахта.class)
public final class MineLockFixMixin implements MineLockAccessor {
   @Shadow(remap = false)
   private boolean вместе;
   @Shadow(remap = false)
   private boolean внизу;
   @Shadow(remap = false)
   private boolean просится;
   @Shadow(remap = false)
   private boolean ждётОтвета;

   @Override
   public void boryaaddon$clearStuckMineLock() {
      this.вместе = false;
      this.внизу = false;
      this.просится = false;
      this.ждётОтвета = false;
   }
}
