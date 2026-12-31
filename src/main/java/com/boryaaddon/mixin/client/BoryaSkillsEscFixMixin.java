package com.boryaaddon.mixin.client;

import com.boryaaddon.client.BoryaCoopBranchClient;
import net.donila.friend.client.skills.SkillsScreen;
import net.minecraft.class_156;
import net.minecraft.class_304;
import net.minecraft.class_310;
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
      boryaaddon$lastClosedMs = class_156.method_658();
      ждётОтпускания = true;
      class_304 var0 = SkillsScreen.клавиша;
      if (var0 != null) {
         var0.method_23481(false);

         while (var0.method_1436()) {
         }
      }
   }

   @Inject(method = "method_25404(III)Z", at = @At("HEAD"), remap = false)
   private void boryaaddon$clearAutoReopenOnKey(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      if (var1 == 256) {
         boryaaddon$suppressImmediateReopen();
      } else {
         class_304 var5 = SkillsScreen.клавиша;
         if (var5 != null && var5.method_1417(var1, var2)) {
            SkillsScreen.шахтуСразу = false;
            ждётОтпускания = true;
            boryaaddon$lastClosedMs = class_156.method_658();
         }
      }
   }

   @Inject(method = "method_25432()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$suppressReopenOnRemoved(CallbackInfo var1) {
      if (!this.позади) {
         boryaaddon$suppressImmediateReopen();
      }
   }

   @Inject(target = @Desc(value = "можноОткрыть", args = class_310.class, ret = boolean.class), at = @At("HEAD"), cancellable = true, remap = false)
   private static void boryaaddon$cooldownAfterClose(class_310 var0, CallbackInfoReturnable<Boolean> var1) {
      long var2 = class_156.method_658() - boryaaddon$lastClosedMs;
      if (var2 >= 0L && var2 < 300L) {
         class_304 var4 = SkillsScreen.клавиша;
         if (var4 != null) {
            while (var4.method_1436()) {
            }
         }

         var1.setReturnValue(Boolean.FALSE);
      }
   }

   @Inject(
      method = "method_25402(DDI)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1507(Lnet/minecraft/class_437;)V", ordinal = 2),
      remap = false
   )
   private void boryaaddon$preserveParentForBranchScreen(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      this.позади = true;
      BoryaCoopBranchClient.trackBranchParent((SkillsScreen)this);
   }
}
