package com.boryaaddon.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.entity.WalkerEntity;
import net.minecraft.util.Util;
import net.minecraft.util.Mth;
import net.minecraft.client.model.player.PlayerModel;

public final class BoryaAnimContinuityClient {
   private static final Map<Integer, BoryaAnimContinuityClient.LimbTrack> TRACKS = new ConcurrentHashMap<>();

   private BoryaAnimContinuityClient() {
   }

   public static void clearAll() {
      TRACKS.clear();
   }

   private static void syncAllOuter(PlayerModel<?> var0) {
      var0.hat.copyFrom(var0.head);
      var0.jacket.copyFrom(var0.body);
      var0.leftSleeve.copyFrom(var0.leftArm);
      var0.rightSleeve.copyFrom(var0.rightArm);
      var0.leftPants.copyFrom(var0.leftLeg);
      var0.rightPants.copyFrom(var0.rightLeg);
   }

   private static float damp(float var0, float var1, float var2) {
      float var3 = Mth.lerp(var2, var0, var1);
      return Math.abs(var1 - var3) < 4.0E-4F ? var1 : var3;
   }

   private static void snapFromModel(BoryaAnimContinuityClient.LimbTrack var0, PlayerModel<?> var1) {
      var0.bodyXRot = var1.body.xRot;
      var0.bodyYRot = var1.body.yRot;
      var0.bodyZRot = var1.body.zRot;
      var0.bodyY = var1.body.y;
      var0.bodyZ = var1.body.z;
      var0.headZRot = var1.head.zRot;
      var0.headY = var1.head.y;
      var0.headZ = var1.head.z;
      var0.lArmXRot = var1.leftArm.xRot;
      var0.lArmYRot = var1.leftArm.yRot;
      var0.lArmZRot = var1.leftArm.zRot;
      var0.lArmX = var1.leftArm.x;
      var0.lArmY = var1.leftArm.y;
      var0.lArmZ = var1.leftArm.z;
      var0.rArmXRot = var1.rightArm.xRot;
      var0.rArmYRot = var1.rightArm.yRot;
      var0.rArmZRot = var1.rightArm.zRot;
      var0.rArmX = var1.rightArm.x;
      var0.rArmY = var1.rightArm.y;
      var0.rArmZ = var1.rightArm.z;
      var0.lLegXRot = var1.leftLeg.xRot;
      var0.lLegYRot = var1.leftLeg.yRot;
      var0.lLegZRot = var1.leftLeg.zRot;
      var0.lLegX = var1.leftLeg.x;
      var0.lLegY = var1.leftLeg.y;
      var0.lLegZ = var1.leftLeg.z;
      var0.rLegXRot = var1.rightLeg.xRot;
      var0.rLegYRot = var1.rightLeg.yRot;
      var0.rLegZRot = var1.rightLeg.zRot;
      var0.rLegX = var1.rightLeg.x;
      var0.rLegY = var1.rightLeg.y;
      var0.rLegZ = var1.rightLeg.z;
      var0.init = true;
   }

   private static void applyToModel(BoryaAnimContinuityClient.LimbTrack var0, PlayerModel<?> var1) {
      var1.body.xRot = var0.bodyXRot;
      var1.body.yRot = var0.bodyYRot;
      var1.body.zRot = var0.bodyZRot;
      var1.body.y = var0.bodyY;
      var1.body.z = var0.bodyZ;
      var1.head.zRot = var0.headZRot;
      var1.head.y = var0.headY;
      var1.head.z = var0.headZ;
      var1.leftArm.xRot = var0.lArmXRot;
      var1.leftArm.yRot = var0.lArmYRot;
      var1.leftArm.zRot = var0.lArmZRot;
      var1.leftArm.x = var0.lArmX;
      var1.leftArm.y = var0.lArmY;
      var1.leftArm.z = var0.lArmZ;
      var1.rightArm.xRot = var0.rArmXRot;
      var1.rightArm.yRot = var0.rArmYRot;
      var1.rightArm.zRot = var0.rArmZRot;
      var1.rightArm.x = var0.rArmX;
      var1.rightArm.y = var0.rArmY;
      var1.rightArm.z = var0.rArmZ;
      var1.leftLeg.xRot = var0.lLegXRot;
      var1.leftLeg.yRot = var0.lLegYRot;
      var1.leftLeg.zRot = var0.lLegZRot;
      var1.leftLeg.x = var0.lLegX;
      var1.leftLeg.y = var0.lLegY;
      var1.leftLeg.z = var0.lLegZ;
      var1.rightLeg.xRot = var0.rLegXRot;
      var1.rightLeg.yRot = var0.rLegYRot;
      var1.rightLeg.zRot = var0.rLegZRot;
      var1.rightLeg.x = var0.rLegX;
      var1.rightLeg.y = var0.rLegY;
      var1.rightLeg.z = var0.rLegZ;
      syncAllOuter(var1);
   }

   public static void smoothFinalPose(PlayerModel<?> var0, WalkerEntity var1, float var2, float var3) {
      if (var0 != null && var1 != null) {
         int var4 = var1.getId();
         long var5 = Util.getMillis();
         if (var2 < 0.06F
            && !var1.isSleeping()
            && !var1.isPassenger()
            && !var1.isFallFlying()
            && !var1.onClimbable()
            && !var1.swinging
            && !var1.isUsingItem()
            && !BoryaPetClient.hasAnyActiveScene()) {
            float var7 = Mth.sin(var3 * 0.11F);
            var0.body.xRot += var7 * 0.011F;
            var0.leftArm.xRot += var7 * 0.014F;
            var0.rightArm.xRot += var7 * 0.014F;
         }

         if (TRACKS.size() > 64) {
            TRACKS.entrySet().removeIf(var2x -> var5 - var2x.getValue().lastMs > 15000L);
         }

         BoryaAnimContinuityClient.LimbTrack var14 = TRACKS.computeIfAbsent(var4, var0x -> new BoryaAnimContinuityClient.LimbTrack());
         boolean var8 = !var14.init || var5 - var14.lastMs > 250L || var1.isSleeping() || var1.isFallFlying() || BoryaPetClient.isLocalInteractiveOpenFor(var4);
         if (var8) {
            var14.lastMs = var5;
            snapFromModel(var14, var0);
            syncAllOuter(var0);
         } else {
            float var9 = Mth.clamp((float)(var5 - var14.lastMs) * 0.001F, 0.001F, 0.08F);
            var14.lastMs = var5;
            float var10 = 1.0F - (float)Math.exp(-var9 * 18.0F);
            float var11 = 1.0F - (float)Math.exp(-var9 * 26.0F);
            float var12 = var1.swinging ? Math.max(var11, 0.84F) : var10;
            float var13 = var2 > 0.18F ? var11 : var10;
            var14.bodyXRot = damp(var14.bodyXRot, var0.body.xRot, var10);
            var14.bodyYRot = damp(var14.bodyYRot, var0.body.yRot, var10);
            var14.bodyZRot = damp(var14.bodyZRot, var0.body.zRot, var10);
            var14.bodyY = damp(var14.bodyY, var0.body.y, var11);
            var14.bodyZ = damp(var14.bodyZ, var0.body.z, var11);
            var14.headZRot = damp(var14.headZRot, var0.head.zRot, var11);
            var14.headY = damp(var14.headY, var0.head.y, var11);
            var14.headZ = damp(var14.headZ, var0.head.z, var11);
            var14.lArmXRot = damp(var14.lArmXRot, var0.leftArm.xRot, var10);
            var14.lArmYRot = damp(var14.lArmYRot, var0.leftArm.yRot, var10);
            var14.lArmZRot = damp(var14.lArmZRot, var0.leftArm.zRot, var10);
            var14.lArmX = damp(var14.lArmX, var0.leftArm.x, var11);
            var14.lArmY = damp(var14.lArmY, var0.leftArm.y, var11);
            var14.lArmZ = damp(var14.lArmZ, var0.leftArm.z, var11);
            var14.rArmXRot = damp(var14.rArmXRot, var0.rightArm.xRot, var12);
            var14.rArmYRot = damp(var14.rArmYRot, var0.rightArm.yRot, var12);
            var14.rArmZRot = damp(var14.rArmZRot, var0.rightArm.zRot, var12);
            var14.rArmX = damp(var14.rArmX, var0.rightArm.x, var11);
            var14.rArmY = damp(var14.rArmY, var0.rightArm.y, var11);
            var14.rArmZ = damp(var14.rArmZ, var0.rightArm.z, var11);
            var14.lLegXRot = damp(var14.lLegXRot, var0.leftLeg.xRot, var13);
            var14.lLegYRot = damp(var14.lLegYRot, var0.leftLeg.yRot, var13);
            var14.lLegZRot = damp(var14.lLegZRot, var0.leftLeg.zRot, var13);
            var14.lLegX = damp(var14.lLegX, var0.leftLeg.x, var11);
            var14.lLegY = damp(var14.lLegY, var0.leftLeg.y, var11);
            var14.lLegZ = damp(var14.lLegZ, var0.leftLeg.z, var11);
            var14.rLegXRot = damp(var14.rLegXRot, var0.rightLeg.xRot, var13);
            var14.rLegYRot = damp(var14.rLegYRot, var0.rightLeg.yRot, var13);
            var14.rLegZRot = damp(var14.rLegZRot, var0.rightLeg.zRot, var13);
            var14.rLegX = damp(var14.rLegX, var0.rightLeg.x, var11);
            var14.rLegY = damp(var14.rLegY, var0.rightLeg.y, var11);
            var14.rLegZ = damp(var14.rLegZ, var0.rightLeg.z, var11);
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
