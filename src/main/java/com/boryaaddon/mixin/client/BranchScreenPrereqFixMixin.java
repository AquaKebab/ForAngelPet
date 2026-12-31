package com.boryaaddon.mixin.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.donila.friend.client.skills.BranchScreen", priority = 1150, remap = false)
public abstract class BranchScreenPrereqFixMixin {
   private static boolean boryaaddon$init;
   private static Field boryaaddon$fPod;
   private static Method boryaaddon$mScale;
   private static Method boryaaddon$mFind;

   private static void boryaaddon$ensureInit() {
      if (!boryaaddon$init) {
         boryaaddon$init = true;

         try {
            Class var0 = Class.forName("net.donila.friend.client.skills.BranchScreen");
            boryaaddon$fPod = var0.getDeclaredField("под");
            boryaaddon$fPod.setAccessible(true);
            boryaaddon$mScale = var0.getDeclaredMethod("масштаб");
            boryaaddon$mScale.setAccessible(true);
            boryaaddon$mFind = var0.getDeclaredMethod("найти", double.class, double.class);
            boryaaddon$mFind.setAccessible(true);
         } catch (Throwable var1) {
            boryaaddon$fPod = null;
         }
      }
   }

   @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), remap = false)
   private void boryaaddon$refreshHoveredNodeOnClick(double var1, double var3, int var5, CallbackInfoReturnable<Boolean> var6) {
      if (var5 == 0) {
         boryaaddon$ensureInit();
         if (boryaaddon$fPod != null && boryaaddon$mScale != null && boryaaddon$mFind != null) {
            try {
               Minecraft var7 = Minecraft.getInstance();
               if (var7 == null || var7.getWindow() == null) {
                  return;
               }

               float var8 = (Float)boryaaddon$mScale.invoke(this);
               if (var8 <= 0.001F) {
                  return;
               }

               Window var9 = var7.getWindow();
               double var10 = var9.getGuiScale();
               double var12 = var8 * var10;
               float var14 = (float)(Math.floor((var9.getWidth() - 370.0 * var12) / 2.0) / var10);
               float var15 = (float)(Math.floor((var9.getHeight() - 244.0 * var12) / 2.0 + 3.0 * var12) / var10);
               double var16 = (var1 - var14) / var8;
               double var18 = (var3 - var15) / var8;
               Object var20 = boryaaddon$mFind.invoke(this, var16, var18);
               if (var20 != null) {
                  boryaaddon$fPod.set(this, var20);
               }
            } catch (Throwable var21) {
            }
         }
      }
   }
}
