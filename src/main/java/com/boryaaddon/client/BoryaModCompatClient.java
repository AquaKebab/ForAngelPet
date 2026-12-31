package com.boryaaddon.client;

import java.lang.reflect.Method;
import net.minecraft.class_591;
import net.minecraft.class_630;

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
            pmResetRoot = var5.getMethod("reset", class_591.class);
         } catch (Throwable var1) {
            pmResetRoot = null;
         }
      }
   }

   public static void afterBoryaModelSetupAnim(class_591<?> var0) {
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

         sanitizePart(var0.field_3398);
         sanitizePart(var0.field_3394);
         sanitizePart(var0.field_3391);
         sanitizePart(var0.field_3483);
         sanitizePart(var0.field_27433);
         sanitizePart(var0.field_3484);
         sanitizePart(var0.field_3401);
         sanitizePart(var0.field_3486);
         sanitizePart(var0.field_3397);
         sanitizePart(var0.field_3482);
         sanitizePart(var0.field_3392);
         sanitizePart(var0.field_3479);
      }
   }

   private static void sanitizePart(class_630 var0) {
      if (var0 != null) {
         if (!Float.isFinite(var0.field_3657)) {
            var0.field_3657 = 0.0F;
         }

         if (!Float.isFinite(var0.field_3656)) {
            var0.field_3656 = 0.0F;
         }

         if (!Float.isFinite(var0.field_3655)) {
            var0.field_3655 = 0.0F;
         }

         if (!Float.isFinite(var0.field_3654)) {
            var0.field_3654 = 0.0F;
         }

         if (!Float.isFinite(var0.field_3675)) {
            var0.field_3675 = 0.0F;
         }

         if (!Float.isFinite(var0.field_3674)) {
            var0.field_3674 = 0.0F;
         }

         if (!Float.isFinite(var0.field_37938) || var0.field_37938 == 0.0F) {
            var0.field_37938 = 1.0F;
         }

         if (!Float.isFinite(var0.field_37939) || var0.field_37939 == 0.0F) {
            var0.field_37939 = 1.0F;
         }

         if (!Float.isFinite(var0.field_37940) || var0.field_37940 == 0.0F) {
            var0.field_37940 = 1.0F;
         }
      }
   }
}
