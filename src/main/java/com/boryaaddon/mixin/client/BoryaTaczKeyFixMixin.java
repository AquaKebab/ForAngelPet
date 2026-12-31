package com.boryaaddon.mixin.client;

import com.boryaaddon.ai.BoryaTaczCompatHelper;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = KeyMapping.class, remap = false)
public abstract class BoryaTaczKeyFixMixin {
   @Shadow(remap = false)
   @Final
   private static Map<String, KeyMapping> ALL;
   @Shadow(remap = false)
   @Final
   private static Map<Key, KeyMapping> MAP;
   @Shadow(remap = false)
   private Key key;
   @Shadow(remap = false)
   private int clickCount;

   @Unique
   private static boolean boryaaddon$isTaczKeyName(String var0) {
      return var0 != null && var0.startsWith("key.tacz.");
   }

   @Unique
   private static boolean boryaaddon$isPlayerHoldingGun() {
      Minecraft var0 = Minecraft.getInstance();
      return var0 != null && var0.player != null && BoryaTaczCompatHelper.isGun(var0.player.getMainHandItem());
   }

   @Unique
   private static boolean boryaaddon$isTaczSharedKey(Key var0, KeyMapping var1) {
      if (var0 != null && !var0.equals(InputConstants.UNKNOWN)) {
         if (var1 != null && boryaaddon$isTaczKeyName(var1.getName())) {
            return true;
         }

         if (ALL == null) {
            return false;
         }

         for (KeyMapping var3 : ALL.values()) {
            if (var3 != null && var3 != var1) {
               Key var4 = ((BoryaTaczKeyFixMixin)var3).key;
               if (var0.equals(var4) && boryaaddon$isTaczKeyName(var3.getName())) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Unique
   private static boolean boryaaddon$shouldForwardTo(KeyMapping var0, boolean var1, boolean var2) {
      if (var2) {
         return true;
      }

      String var3 = var0.getName();
      return !boryaaddon$isTaczKeyName(var3) && !"key.attack".equals(var3) && !"key.use".equals(var3) ? !var1 : true;
   }

   @Inject(method = "click(Lcom/mojang/blaze3d/platform/InputConstants$Key;)V", at = @At("TAIL"), require = 0, remap = false)
   private static void boryaaddon$forwardTaczSharedClick(Key var0, CallbackInfo var1) {
      if (BoryaTaczCompatHelper.isTaczLoaded() && ALL != null && MAP != null) {
         KeyMapping var2 = MAP.get(var0);
         if (boryaaddon$isTaczSharedKey(var0, var2)) {
            boolean var3 = boryaaddon$isPlayerHoldingGun();

            for (KeyMapping var5 : ALL.values()) {
               if (var5 != null && var5 != var2) {
                  BoryaTaczKeyFixMixin var6 = (BoryaTaczKeyFixMixin)var5;
                  if (var0.equals(var6.key) && boryaaddon$shouldForwardTo(var5, var3, false)) {
                     var6.clickCount++;
                  }
               }
            }
         }
      }
   }

   @Inject(method = "set(Lcom/mojang/blaze3d/platform/InputConstants$Key;Z)V", at = @At("TAIL"), require = 0, remap = false)
   private static void boryaaddon$forwardTaczSharedSet(Key var0, boolean var1, CallbackInfo var2) {
      if (BoryaTaczCompatHelper.isTaczLoaded() && ALL != null && MAP != null) {
         KeyMapping var3 = MAP.get(var0);
         if (boryaaddon$isTaczSharedKey(var0, var3)) {
            boolean var4 = var1 && boryaaddon$isPlayerHoldingGun();

            for (KeyMapping var6 : ALL.values()) {
               if (var6 != null && var6 != var3) {
                  BoryaTaczKeyFixMixin var7 = (BoryaTaczKeyFixMixin)var6;
                  if (var0.equals(var7.key) && boryaaddon$shouldForwardTo(var6, var4, !var1)) {
                     var6.setDown(var1);
                  }
               }
            }
         }
      }
   }
}
