package com.boryaaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_156;
import net.minecraft.class_3532;
import net.minecraft.class_591;

public final class BoryaAnimContinuityClient {
   private static final Map<Integer, BoryaAnimContinuityClient.LimbTrack> TRACKS = new ConcurrentHashMap<>();

   private BoryaAnimContinuityClient() {
   }

   public static void clearAll() {
      TRACKS.clear();
   }

   private static void syncAllOuter(class_591<?> var0) {
      var0.field_3394.method_17138(var0.field_3398);
      var0.field_3483.method_17138(var0.field_3391);
      var0.field_3484.method_17138(var0.field_27433);
      var0.field_3486.method_17138(var0.field_3401);
      var0.field_3482.method_17138(var0.field_3397);
      var0.field_3479.method_17138(var0.field_3392);
   }

   private static float damp(float var0, float var1, float var2) {
      float var3 = class_3532.method_16439(var2, var0, var1);
      return Math.abs(var1 - var3) < 4.0E-4F ? var1 : var3;
   }

   private static void snapFromModel(BoryaAnimContinuityClient.LimbTrack var0, class_591<?> var1) {
      var0.bodyXRot = var1.field_3391.field_3654;
      var0.bodyYRot = var1.field_3391.field_3675;
      var0.bodyZRot = var1.field_3391.field_3674;
      var0.bodyY = var1.field_3391.field_3656;
      var0.bodyZ = var1.field_3391.field_3655;
      var0.headZRot = var1.field_3398.field_3674;
      var0.headY = var1.field_3398.field_3656;
      var0.headZ = var1.field_3398.field_3655;
      var0.lArmXRot = var1.field_27433.field_3654;
      var0.lArmYRot = var1.field_27433.field_3675;
      var0.lArmZRot = var1.field_27433.field_3674;
      var0.lArmX = var1.field_27433.field_3657;
      var0.lArmY = var1.field_27433.field_3656;
      var0.lArmZ = var1.field_27433.field_3655;
      var0.rArmXRot = var1.field_3401.field_3654;
      var0.rArmYRot = var1.field_3401.field_3675;
      var0.rArmZRot = var1.field_3401.field_3674;
      var0.rArmX = var1.field_3401.field_3657;
      var0.rArmY = var1.field_3401.field_3656;
      var0.rArmZ = var1.field_3401.field_3655;
      var0.lLegXRot = var1.field_3397.field_3654;
      var0.lLegYRot = var1.field_3397.field_3675;
      var0.lLegZRot = var1.field_3397.field_3674;
      var0.lLegX = var1.field_3397.field_3657;
      var0.lLegY = var1.field_3397.field_3656;
      var0.lLegZ = var1.field_3397.field_3655;
      var0.rLegXRot = var1.field_3392.field_3654;
      var0.rLegYRot = var1.field_3392.field_3675;
      var0.rLegZRot = var1.field_3392.field_3674;
      var0.rLegX = var1.field_3392.field_3657;
      var0.rLegY = var1.field_3392.field_3656;
      var0.rLegZ = var1.field_3392.field_3655;
      var0.init = true;
   }

   private static void applyToModel(BoryaAnimContinuityClient.LimbTrack var0, class_591<?> var1) {
      var1.field_3391.field_3654 = var0.bodyXRot;
      var1.field_3391.field_3675 = var0.bodyYRot;
      var1.field_3391.field_3674 = var0.bodyZRot;
      var1.field_3391.field_3656 = var0.bodyY;
      var1.field_3391.field_3655 = var0.bodyZ;
      var1.field_3398.field_3674 = var0.headZRot;
      var1.field_3398.field_3656 = var0.headY;
      var1.field_3398.field_3655 = var0.headZ;
      var1.field_27433.field_3654 = var0.lArmXRot;
      var1.field_27433.field_3675 = var0.lArmYRot;
      var1.field_27433.field_3674 = var0.lArmZRot;
      var1.field_27433.field_3657 = var0.lArmX;
      var1.field_27433.field_3656 = var0.lArmY;
      var1.field_27433.field_3655 = var0.lArmZ;
      var1.field_3401.field_3654 = var0.rArmXRot;
      var1.field_3401.field_3675 = var0.rArmYRot;
      var1.field_3401.field_3674 = var0.rArmZRot;
      var1.field_3401.field_3657 = var0.rArmX;
      var1.field_3401.field_3656 = var0.rArmY;
      var1.field_3401.field_3655 = var0.rArmZ;
      var1.field_3397.field_3654 = var0.lLegXRot;
      var1.field_3397.field_3675 = var0.lLegYRot;
      var1.field_3397.field_3674 = var0.lLegZRot;
      var1.field_3397.field_3657 = var0.lLegX;
      var1.field_3397.field_3656 = var0.lLegY;
      var1.field_3397.field_3655 = var0.lLegZ;
      var1.field_3392.field_3654 = var0.rLegXRot;
      var1.field_3392.field_3675 = var0.rLegYRot;
      var1.field_3392.field_3674 = var0.rLegZRot;
      var1.field_3392.field_3657 = var0.rLegX;
      var1.field_3392.field_3656 = var0.rLegY;
      var1.field_3392.field_3655 = var0.rLegZ;
      syncAllOuter(var1);
   }

   public static void smoothFinalPose(class_591<?> var0, WalkerEntity var1, float var2, float var3) {
      if (var0 != null && var1 != null) {
         int var4 = var1.method_5628();
         long var5 = class_156.method_658();
         if (var2 < 0.06F
            && !var1.method_6113()
            && !var1.method_5765()
            && !var1.method_6128()
            && !var1.method_6101()
            && !var1.field_6252
            && !var1.method_6115()
            && !BoryaPetClient.hasAnyActiveScene()) {
            float var7 = class_3532.method_15374(var3 * 0.11F);
            var0.field_3391.field_3654 += var7 * 0.011F;
            var0.field_27433.field_3654 += var7 * 0.014F;
            var0.field_3401.field_3654 += var7 * 0.014F;
         }

         if (TRACKS.size() > 64) {
            TRACKS.entrySet().removeIf(var2x -> var5 - var2x.getValue().lastMs > 15000L);
         }

         BoryaAnimContinuityClient.LimbTrack var14 = TRACKS.computeIfAbsent(var4, var0x -> new BoryaAnimContinuityClient.LimbTrack());
         boolean var8 = !var14.init || var5 - var14.lastMs > 250L || var1.method_6113() || var1.method_6128() || BoryaPetClient.isLocalInteractiveOpenFor(var4);
         if (var8) {
            var14.lastMs = var5;
            snapFromModel(var14, var0);
            syncAllOuter(var0);
         } else {
            float var9 = class_3532.method_15363((float)(var5 - var14.lastMs) * 0.001F, 0.001F, 0.08F);
            var14.lastMs = var5;
            float var10 = 1.0F - (float)Math.exp(-var9 * 18.0F);
            float var11 = 1.0F - (float)Math.exp(-var9 * 26.0F);
            float var12 = var1.field_6252 ? Math.max(var11, 0.84F) : var10;
            float var13 = var2 > 0.18F ? var11 : var10;
            var14.bodyXRot = damp(var14.bodyXRot, var0.field_3391.field_3654, var10);
            var14.bodyYRot = damp(var14.bodyYRot, var0.field_3391.field_3675, var10);
            var14.bodyZRot = damp(var14.bodyZRot, var0.field_3391.field_3674, var10);
            var14.bodyY = damp(var14.bodyY, var0.field_3391.field_3656, var11);
            var14.bodyZ = damp(var14.bodyZ, var0.field_3391.field_3655, var11);
            var14.headZRot = damp(var14.headZRot, var0.field_3398.field_3674, var11);
            var14.headY = damp(var14.headY, var0.field_3398.field_3656, var11);
            var14.headZ = damp(var14.headZ, var0.field_3398.field_3655, var11);
            var14.lArmXRot = damp(var14.lArmXRot, var0.field_27433.field_3654, var10);
            var14.lArmYRot = damp(var14.lArmYRot, var0.field_27433.field_3675, var10);
            var14.lArmZRot = damp(var14.lArmZRot, var0.field_27433.field_3674, var10);
            var14.lArmX = damp(var14.lArmX, var0.field_27433.field_3657, var11);
            var14.lArmY = damp(var14.lArmY, var0.field_27433.field_3656, var11);
            var14.lArmZ = damp(var14.lArmZ, var0.field_27433.field_3655, var11);
            var14.rArmXRot = damp(var14.rArmXRot, var0.field_3401.field_3654, var12);
            var14.rArmYRot = damp(var14.rArmYRot, var0.field_3401.field_3675, var12);
            var14.rArmZRot = damp(var14.rArmZRot, var0.field_3401.field_3674, var12);
            var14.rArmX = damp(var14.rArmX, var0.field_3401.field_3657, var11);
            var14.rArmY = damp(var14.rArmY, var0.field_3401.field_3656, var11);
            var14.rArmZ = damp(var14.rArmZ, var0.field_3401.field_3655, var11);
            var14.lLegXRot = damp(var14.lLegXRot, var0.field_3397.field_3654, var13);
            var14.lLegYRot = damp(var14.lLegYRot, var0.field_3397.field_3675, var13);
            var14.lLegZRot = damp(var14.lLegZRot, var0.field_3397.field_3674, var13);
            var14.lLegX = damp(var14.lLegX, var0.field_3397.field_3657, var11);
            var14.lLegY = damp(var14.lLegY, var0.field_3397.field_3656, var11);
            var14.lLegZ = damp(var14.lLegZ, var0.field_3397.field_3655, var11);
            var14.rLegXRot = damp(var14.rLegXRot, var0.field_3392.field_3654, var13);
            var14.rLegYRot = damp(var14.rLegYRot, var0.field_3392.field_3675, var13);
            var14.rLegZRot = damp(var14.rLegZRot, var0.field_3392.field_3674, var13);
            var14.rLegX = damp(var14.rLegX, var0.field_3392.field_3657, var11);
            var14.rLegY = damp(var14.rLegY, var0.field_3392.field_3656, var11);
            var14.rLegZ = damp(var14.rLegZ, var0.field_3392.field_3655, var11);
            applyToModel(var14, var0);
         }
      }
   }

   private static final class LimbTrack {
      long lastMs;
      boolean init;
      float bodyXRot;
      float bodyYRot;
      float bodyZRot;
      float bodyY;
      float bodyZ;
      float headZRot;
      float headY;
      float headZ;
      float lArmXRot;
      float lArmYRot;
      float lArmZRot;
      float lArmX;
      float lArmY;
      float lArmZ;
      float rArmXRot;
      float rArmYRot;
      float rArmZRot;
      float rArmX;
      float rArmY;
      float rArmZ;
      float lLegXRot;
      float lLegYRot;
      float lLegZRot;
      float lLegX;
      float lLegY;
      float lLegZ;
      float rLegXRot;
      float rLegYRot;
      float rLegZRot;
      float rLegX;
      float rLegY;
      float rLegZ;
   }
}
