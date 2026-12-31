package com.boryaaddon.client;

import java.lang.reflect.Method;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

public final class BoryaModCompatClient {
   private static boolean initialized;
   private static Method pmFinishLocomotion;
   private static Method pmClearPoseJournal;
   private static Method pmResetRoot;

   private BoryaModCompatClient() {
   }

   private static void ensureInit() {
      if (!initialized) {
         initialized = true;

         try {
            Class var0 = Class.forName("punchymoves.client.render.ForeignLocomotionFrame");
            pmFinishLocomotion = var0.getMethod("finish", Object.class);
         } catch (Throwable var3) {
            pmFinishLocomotion = null;
         }

         try {
            Class var4 = Class.forName("punchymoves.client.render.ForeignPoseJournal");
            pmClearPoseJournal = var4.getMethod("beginFrame", Object.class);
         } catch (Throwable var2) {
            pmClearPoseJournal = null;
         }

         try {
            Class var5 = Class.forName("punchymoves.client.render.PlayerModelRoot");
            pmResetRoot = var5.getMethod("reset", PlayerModel.class);
         } catch (Throwable var1) {
            pmResetRoot = null;
         }
      }
   }

   public static void afterBoryaModelSetupAnim(PlayerModel<?> var0) {
      if (var0 != null) {
         ensureInit();
         if (pmFinishLocomotion != null) {
            try {
               pmFinishLocomotion.invoke(null, var0);
            } catch (Throwable var4) {
               pmFinishLocomotion = null;
            }
         }

         if (pmClearPoseJournal != null) {
            try {
               pmClearPoseJournal.invoke(null, var0);
            } catch (Throwable var3) {
               pmClearPoseJournal = null;
            }
         }

         if (pmResetRoot != null) {
            try {
               pmResetRoot.invoke(null, var0);
            } catch (Throwable var2) {
               pmResetRoot = null;
            }
         }

         sanitizePart(var0.head);
         sanitizePart(var0.hat);
         sanitizePart(var0.body);
         sanitizePart(var0.jacket);
         sanitizePart(var0.leftArm);
         sanitizePart(var0.leftSleeve);
         sanitizePart(var0.rightArm);
         sanitizePart(var0.rightSleeve);
         sanitizePart(var0.leftLeg);
         sanitizePart(var0.leftPants);
         sanitizePart(var0.rightLeg);
         sanitizePart(var0.rightPants);
      }
   }

   private static void sanitizePart(ModelPart var0) {
      if (var0 != null) {
         if (!Float.isFinite(var0.x)) {
            var0.x = 0.0F;
         }

         if (!Float.isFinite(var0.y)) {
            var0.y = 0.0F;
         }

         if (!Float.isFinite(var0.z)) {
            var0.z = 0.0F;
         }

         if (!Float.isFinite(var0.xRot)) {
            var0.xRot = 0.0F;
         }

         if (!Float.isFinite(var0.yRot)) {
            var0.yRot = 0.0F;
         }

         if (!Float.isFinite(var0.zRot)) {
            var0.zRot = 0.0F;
         }

         if (!Float.isFinite(var0.xScale) || var0.xScale == 0.0F) {
            var0.xScale = 1.0F;
         }

         if (!Float.isFinite(var0.yScale) || var0.yScale == 0.0F) {
            var0.yScale = 1.0F;
         }

         if (!Float.isFinite(var0.zScale) || var0.zScale == 0.0F) {
            var0.zScale = 1.0F;
         }
      }
   }
}
