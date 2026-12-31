package com.boryaaddon.mixin;

import com.boryaaddon.ai.CoreBugFixHooks;
import net.donila.friend.task.Enemies;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Enemies.class, remap = false)
public abstract class BoryaSmartEnemiesMixin {
   @Inject(target = @Desc(value = "невраждебенСейчас", args = Mob.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$markProtectedMobsNonHostile(Mob var0, CallbackInfoReturnable<Boolean> var1) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(null, var0)) {
            var1.setReturnValue(true);
         }
      } catch (Throwable var3) {
      }
   }

   @Inject(target = @Desc(value = "подходит", args = Mob.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$excludeProtectedMobs(Mob var1, CallbackInfoReturnable<Boolean> var2) {
      try {
         if (CoreBugFixHooks.isProtectedNonHostileMob(null, var1)) {
            var2.setReturnValue(false);
         }
      } catch (Throwable var4) {
      }
   }
}
