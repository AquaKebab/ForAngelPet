package com.boryaaddon.mixin;

import net.donila.friend.talk.Sounds;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Sounds.class, remap = false)
public abstract class SilentHurtSpeechSoundMixin {
   @Inject(target = @Desc(value = "мяу", args = {Entity.class, String.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$replaceVanillaCatHurtMyau(Entity var0, String var1, CallbackInfo var2) {
      if ("тихо".equals(var1)) {
         var2.cancel();
      } else {
         if ("урон".equals(var1)) {
            if (var0 != null) {
               Sounds.мяу(var0, "ворчит");
            }

            var2.cancel();
         }
      }
   }

   @Inject(target = @Desc(value = "голосом", args = {Entity.class, String.class}, ret = void.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$replaceVanillaCatHurtVoice(Entity var0, String var1, CallbackInfo var2) {
      if ("тихо".equals(var1)) {
         var2.cancel();
      } else {
         if ("урон".equals(var1)) {
            if (var0 != null) {
               Sounds.голосом(var0, "ворчит");
            }

            var2.cancel();
         }
      }
   }

   @Inject(target = @Desc(value = "ай", args = Entity.class, ret = void.class), at = @At("HEAD"), cancellable = true)
   private static void boryaaddon$replaceVanillaCatHurtAi(Entity var0, CallbackInfo var1) {
      if (var0 != null) {
         Sounds.голосом(var0, "ворчит");
      }

      var1.cancel();
   }
}
