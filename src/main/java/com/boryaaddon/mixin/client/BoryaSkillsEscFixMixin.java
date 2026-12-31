package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaCoopBranchClient;
import net.donila.friend.client.skills.SkillsScreen;
import net.minecraft.util.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SkillsScreen.class, priority = 900, remap = false)
public abstract class BoryaSkillsEscFixMixin {
   @Shadow(remap = false)
   private boolean позади;
   @Shadow(remap = false)
   private static boolean ждётОтпускания;
   @Unique
   private static long boryaaddon$lastClosedMs = 0L;

   @Unique
   private static void boryaaddon$suppressImmediateReopen() {
      SkillsScreen.шахтуСразу = false;
      boryaaddon$lastClosedMs = Util.getMillis();
      ждётОтпускания = true;
      KeyMapping var0 = SkillsScreen.клавиша;
      if (var0 != null) {
         var0.setDown(false);

         while (var0.consumeClick()) {
         }
      }
   }

   @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), remap = false)
   private void boryaaddon$clearAutoReopenOnKey(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      if (var1 == 256) {
         boryaaddon$suppressImmediateReopen();
      } else {
         KeyMapping var5 = SkillsScreen.клавиша;
         if (var5 != null && var5.matches(var1, var2)) {
            SkillsScreen.шахтуСразу = false;
            ждётОтпускания = true;
            boryaaddon$lastClosedMs = Util.getMillis();
         }
      }
   }

   @Inject(method = "removed()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$suppressReopenOnRemoved(CallbackInfo var1) {
      if (!this.позади) {
         boryaaddon$suppressImmediateReopen();
      }
   }

   @Inject(target = @Desc(value = "можноОткрыть", args = Minecraft.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$cooldownAfterClose(Minecraft var0, CallbackInfoReturnable<Boolean> var1) {
      long var2 = Util.getMillis() - boryaaddon$lastClosedMs;
      if (var2 >= 0L && var2 < 300L) {
         KeyMapping var4 = SkillsScreen.клавиша;
         if (var4 != null) {
            while (var4.consumeClick()) {
            }
         }

         var1.setReturnValue(Boolean.FALSE);
      }
   }

   @Inject(
      method = "mouseClicked(DDI)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", ordinal = 2),
      remap = false
   )
   private void boryaaddon$preserveParentForBranchScreen(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      this.позади = true;
      BoryaCoopBranchClient.trackBranchParent((SkillsScreen)this);
   }
}
