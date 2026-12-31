package com.boryaaddon.client;

import com.boryaaddon.network.BoryaPetNetwork;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_746;

public final class BoryaPetClient {
   public static final int TOUCH_ZONE_NONE = 0;
   public static final int TOUCH_ZONE_CROWN = 1;
   public static final int TOUCH_ZONE_EAR_LEFT = 2;
   public static final int TOUCH_ZONE_EAR_RIGHT = 3;
   public static final int TOUCH_ZONE_NOSE = 4;
   public static final int TOUCH_ZONE_CHEEK = 5;
   public static final int TOUCH_ZONE_CHIN = 6;
   public static final int TOUCH_ZONE_ARM_LEFT = 7;
   public static final int TOUCH_ZONE_ARM_RIGHT = 8;
   public static final int TOUCH_ZONE_LEG_LEFT = 9;
   public static final int TOUCH_ZONE_LEG_RIGHT = 10;
   public static final int TOUCH_ZONE_BEANIE = 11;
   public static final int TOUCH_ZONE_SCARF = 12;
   public static final int TOUCH_ZONE_BELL = 13;
   public static final int TOUCH_ZONE_CAPE = 14;
   public static final int TOUCH_ZONE_TAIL = 15;
   private static final String[] HAND_SPRITE_OPEN = new String[]{
      "....OO.....", "...OWWO....", ".OOWWWOO...", "OWWWWWWO...", "OWWWWWWWOO.", "OWWWWWWWWWO", ".OWWWWWWWSO", "..OWWWWWWSO", "...OSSSSSO.", "....OOOOO.."
   };
   private static final String[] HAND_SPRITE_SCRATCH = new String[]{
      "..OO.OO.OO.", ".OWOOWOOWO.", ".OWWWWWWWWO", "OOWWWWWWWWO", "OWWWWWWWWSO", ".OWWWWWWWSO", "..OWWWWWSSO", "...OWWWSSO.", "....OOOOO.."
   };
   private static final String[] HAND_SPRITE_HOLD = new String[]{
      "...OOOOOO..", "..OWWWWWWO.", ".OWWSWWSWWO", ".OWWWWWWWWO", ".OWWWWWWSO.", "..OWWWWWSO.", "...OSSSSO..", "....OOOO..."
   };
   private static final float CANCEL_OUT_MS = 320.0F;
   private static boolean renderingFirstPersonHand;
   private static Object lastLevel;
   private static final Map<Integer, BoryaPetClient.PetAnimState> ACTIVE = new ConcurrentHashMap<>();
   private static volatile boolean localInteractiveOpen;
   private static volatile int localInteractiveBoryaId = -1;
   private static volatile int interHandMode;
   private static volatile boolean touchLmbHeld;
   private static volatile int hoveredZone = 0;
   private static volatile int hoveredSideSign = 1;
   private static volatile int activeDragZone = 0;
   private static volatile int activeDragSideSign = 1;
   private static volatile float interTargetX;
   private static volatile float interTargetY;
   private static volatile float interTargetPress;
   private static volatile int interZone;
   private static volatile float interRubEnergy;
   private static float interSmoothX;
   private static float interSmoothY;
   private static float interSmoothPress;
   private static float dragTargetPitch;
   private static float dragTargetYaw;
   private static float dragTargetRoll;
   private static float springPitch;
   private static float springPitchVel;
   private static float springYaw;
   private static float springYawVel;
   private static float springRoll;
   private static float springRollVel;
   private static float springSquish;
   private static float springSquishVel;
   private static float springLArmX;
   private static float springLArmXVel;
   private static float springLArmY;
   private static float springLArmYVel;
   private static float springLArmZ;
   private static float springLArmZVel;
   private static float springRArmX;
   private static float springRArmXVel;
   private static float springRArmY;
   private static float springRArmYVel;
   private static float springRArmZ;
   private static float springRArmZVel;
   private static float springLLegX;
   private static float springLLegXVel;
   private static float springLLegZ;
   private static float springLLegZVel;
   private static float springRLegX;
   private static float springRLegXVel;
   private static float springRLegZ;
   private static float springRLegZVel;
   private static volatile double hoveredHitDist = 1.6;
   private static volatile class_243 hoveredLocalAnchor = class_243.field_1353;
   private static double grabDist = 1.6;
   private static class_243 grabAnchorLocal = class_243.field_1353;
   private static boolean grabUsesHeadFrame;
   private static class_243 lastHandWorld = null;
   private static float handStrokePhase;
   private static volatile boolean careOfferActive;
   private static volatile int careOfferBoryaId = -1;
   private static volatile int careOfferReason;
   private static volatile String careOfferTitle = "";
   private static volatile String careOfferSubtitle = "";
   private static volatile long careOfferStartMs;
   private static volatile long careOfferEndMs;
   private static volatile long careOfferDismissMs;
   private static volatile boolean careOfferDismissing;
   private static float rubAccum;
   private static long lastServerReactionMs;
   private static long interLastFrameMs;
   private static final List<BoryaPetClient.HudHeart> HUD_HEARTS = new ArrayList<>();

   private BoryaPetClient() {
   }

   public static void clearAll() {
      ACTIVE.clear();
      HUD_HEARTS.clear();
      lastLevel = null;
      resetTouchState();
      clearCareOffer();
   }

   private static void resetTouchState() {
      localInteractiveOpen = false;
      localInteractiveBoryaId = -1;
      touchLmbHeld = false;
      hoveredZone = 0;
      activeDragZone = 0;
      interTargetX = 0.0F;
      interTargetY = 0.0F;
      interTargetPress = 0.0F;
      interSmoothX = 0.0F;
      interSmoothY = 0.0F;
      interSmoothPress = 0.0F;
      interZone = 0;
      interRubEnergy = 0.0F;
      dragTargetPitch = 0.0F;
      dragTargetYaw = 0.0F;
      dragTargetRoll = 0.0F;
      springPitch = 0.0F;
      springPitchVel = 0.0F;
      springYaw = 0.0F;
      springYawVel = 0.0F;
      springRoll = 0.0F;
      springRollVel = 0.0F;
      springSquish = 0.0F;
      springSquishVel = 0.0F;
      springLArmZVel = 0.0F;
      springLArmZ = 0.0F;
      springLArmYVel = 0.0F;
      springLArmY = 0.0F;
      springLArmXVel = 0.0F;
      springLArmX = 0.0F;
      springRArmZVel = 0.0F;
      springRArmZ = 0.0F;
      springRArmYVel = 0.0F;
      springRArmY = 0.0F;
      springRArmXVel = 0.0F;
      springRArmX = 0.0F;
      springLLegZVel = 0.0F;
      springLLegZ = 0.0F;
      springLLegXVel = 0.0F;
      springLLegX = 0.0F;
      springRLegZVel = 0.0F;
      springRLegZ = 0.0F;
      springRLegXVel = 0.0F;
      springRLegX = 0.0F;
      hoveredHitDist = 1.6;
      hoveredLocalAnchor = class_243.field_1353;
      grabDist = 1.6;
      grabAnchorLocal = class_243.field_1353;
      grabUsesHeadFrame = false;
      lastHandWorld = null;
      handStrokePhase = 0.0F;
      rubAccum = 0.0F;
   }

   private static void clearCareOffer() {
      careOfferActive = false;
      careOfferDismissing = false;
      careOfferBoryaId = -1;
      careOfferReason = 0;
      careOfferTitle = "";
      careOfferSubtitle = "";
   }

   public static void setLocalInteractiveOpen(boolean var0, int var1) {
      localInteractiveOpen = var0;
      localInteractiveBoryaId = var0 ? var1 : -1;
      if (!var0) {
         touchLmbHeld = false;
         interTargetPress = 0.0F;
         interZone = 0;
         hoveredZone = 0;
         activeDragZone = 0;
         interRubEnergy = 0.0F;
         dragTargetPitch = 0.0F;
         dragTargetYaw = 0.0F;
         dragTargetRoll = 0.0F;
      } else {
         interLastFrameMs = class_156.method_658();
      }
   }

   public static void setInteractiveHandMode(int var0) {
      interHandMode = var0 & 1;
   }

   public static int getInteractiveHandMode() {
      return interHandMode;
   }

   public static boolean isLocalInteractiveOpen() {
      return localInteractiveOpen;
   }

   public static boolean isLocalInteractiveOpenFor(int var0) {
      return localInteractiveOpen && localInteractiveBoryaId == var0;
   }

   public static boolean shouldLockCameraFor3DTouchDrag() {
      return false;
   }

   public static void on3DTouchMouseDrag(double var0, double var2) {
   }

   private static boolean isHeadZone(int var0) {
      return var0 >= 1 && var0 <= 6;
   }

   public static boolean isInteractiveTouchTarget(int var0) {
      return localInteractiveOpen && localInteractiveBoryaId == var0;
   }

   private static void release3DTouchContact() {
      touchLmbHeld = false;
      activeDragZone = 0;
      interTargetPress = 0.0F;
      interTargetX = 0.0F;
      interTargetY = 0.0F;
      lastHandWorld = null;
   }

   public static boolean handle3DTouchMouseButton(int var0, int var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 == null || var2.field_1724 == null || var2.field_1687 == null) {
         return false;
      }

      if (!localInteractiveOpen) {
         return false;
      }

      if (var0 == 0) {
         if (var1 == 1) {
            update3DRaycast(var2);
            if (hoveredZone != 0) {
               touchLmbHeld = true;
               activeDragZone = hoveredZone;
               activeDragSideSign = hoveredSideSign;
               interZone = hoveredZone;
               interTargetPress = 1.0F;
               grabDist = class_3532.method_15350(hoveredHitDist, 0.55, 3.15);
               grabAnchorLocal = hoveredLocalAnchor;
               grabUsesHeadFrame = isHeadZone(hoveredZone);
               if (var2.field_1773 != null) {
                  class_4184 var6 = var2.field_1773.method_19418();
                  class_243 var4 = class_243.method_1030(var6.method_19329(), var6.method_19330()).method_1029();
                  lastHandWorld = var6.method_19326().method_1019(var4.method_1021(grabDist));
               } else {
                  lastHandWorld = null;
               }

               applyZoneTapImpulse(hoveredZone, hoveredSideSign);
               spawnHudHeart(-30536);
               long var7 = class_156.method_658();
               if (var7 - lastServerReactionMs >= 850L) {
                  lastServerReactionMs = var7;
                  sendTouchAction(localInteractiveBoryaId, 1, hoveredZone);
               }

               return true;
            }

            class_1297 var5 = var2.field_1687.method_8469(localInteractiveBoryaId);
            if (var5 != null && var5.method_5858(var2.field_1724) <= 16.0) {
               return true;
            }
         } else if (var1 == 0) {
            boolean var8 = touchLmbHeld;
            release3DTouchContact();
            return var8;
         }

         return false;
      } else {
         if (var0 == 1 && var1 == 1) {
            update3DRaycast(var2);
            if (hoveredZone != 0) {
               interZone = hoveredZone;
               applyZoneTapImpulse(hoveredZone, hoveredSideSign);
               spawnHudHeart(hoveredZone == 4 ? -10144 : -20264);
               long var3 = class_156.method_658();
               if (var3 - lastServerReactionMs >= 850L) {
                  lastServerReactionMs = var3;
                  sendTouchAction(localInteractiveBoryaId, 1, hoveredZone);
               }

               return true;
            }
         }

         return false;
      }
   }

   public static boolean handle3DTouchMouseScroll(double var0) {
      if (Math.abs(var0) < 0.01) {
         return false;
      }

      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1724 != null) {
         if (localInteractiveOpen && (touchLmbHeld || hoveredZone != 0)) {
            interHandMode = interHandMode == 0 ? 1 : 0;
            var2.field_1724.method_5783((class_3414)class_3417.field_15015.comp_349(), 0.28F, interHandMode == 1 ? 1.35F : 1.05F);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean handleEscapeKey() {
      class_310 var0 = class_310.method_1551();
      if (var0 == null || var0.field_1724 == null) {
         return false;
      } else if (localInteractiveOpen) {
         int var1 = localInteractiveBoryaId;
         setLocalInteractiveOpen(false, -1);
         requestCancelLocalPet(var1);
         return true;
      } else {
         return false;
      }
   }

   public static void onCareOfferPacket(BoryaPetNetwork.CareOfferPayload var0) {
      if (var0 != null) {
         if (var0.reason() > 0 && var0.durationTicks() > 0) {
            long var1 = class_156.method_658();
            careOfferBoryaId = var0.boryaId();
            careOfferReason = var0.reason();
            careOfferTitle = var0.title() != null ? var0.title() : "Боря хочет помочь тебе";
            careOfferSubtitle = var0.subtitle() != null ? var0.subtitle() : "";
            careOfferStartMs = var1;
            careOfferEndMs = var1 + Math.max(3000L, var0.durationTicks() * 50L);
            careOfferDismissing = false;
            careOfferActive = true;
            class_310 var3 = class_310.method_1551();
            if (var3 != null && var3.field_1724 != null) {
               var3.field_1724.method_5783(class_3417.field_14627, 0.35F, 1.32F);
            }
         } else {
            if (careOfferActive && !careOfferDismissing) {
               careOfferDismissing = true;
               careOfferDismissMs = class_156.method_658();
            }
         }
      }
   }

   public static boolean hasCareOffer() {
      return careOfferActive;
   }

   public static boolean handleCareKey(boolean var0) {
      if (careOfferActive && !careOfferDismissing) {
         int var1 = careOfferBoryaId;
         careOfferDismissing = true;
         careOfferDismissMs = class_156.method_658();
         class_310 var2 = class_310.method_1551();
         if (var2 != null && var2.field_1724 != null) {
            var2.field_1724
               .method_5783(var0 ? class_3417.field_26980 : (class_3414)class_3417.field_15015.comp_349(), var0 ? 0.55F : 0.35F, var0 ? 1.25F : 0.85F);
         }

         if (var1 >= 0 && ClientPlayNetworking.canSend(BoryaPetNetwork.CareResponsePayload.TYPE)) {
            ClientPlayNetworking.send(new BoryaPetNetwork.CareResponsePayload(var1, var0));
         }

         return true;
      } else {
         return false;
      }
   }

   private static void sendTouchAction(int var0, int var1, int var2) {
      if (var0 >= 0 && ClientPlayNetworking.canSend(BoryaPetNetwork.TouchActionPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaPetNetwork.TouchActionPayload(var0, var1, var2));
      }
   }

   private static void applyZoneTapImpulse(int var0, int var1) {
      switch (var0) {
         case 1:
            applyTouchImpulse(0.55F, 0.0F, -0.25F * var1, 0.65F);
            break;
         case 2:
            applyTouchImpulse(0.2F, 0.45F, 0.55F, 0.3F);
            break;
         case 3:
            applyTouchImpulse(0.2F, -0.45F, -0.55F, 0.3F);
            break;
         case 4:
            applyTouchImpulse(-0.7F, 0.0F, class_156.method_658() % 2L == 0L ? 0.35F : -0.35F, -0.3F);
            break;
         case 5:
            applyTouchImpulse(0.15F, 0.5F * var1, 0.35F * var1, 0.2F);
            break;
         case 6:
            applyTouchImpulse(-0.55F, 0.0F, 0.2F, -0.2F);
            break;
         case 7:
            springLArmXVel = class_3532.method_15363(springLArmXVel - 0.42F, -1.0F, 1.0F);
            springLArmZVel = class_3532.method_15363(springLArmZVel + 0.1F, -0.5F, 0.5F);
            applyTouchImpulse(0.18F, 0.32F, 0.14F, 0.04F);
            break;
         case 8:
            springRArmXVel = class_3532.method_15363(springRArmXVel - 0.42F, -1.0F, 1.0F);
            springRArmZVel = class_3532.method_15363(springRArmZVel - 0.1F, -0.5F, 0.5F);
            applyTouchImpulse(0.18F, -0.32F, -0.14F, 0.04F);
            break;
         case 9:
            springLLegXVel = class_3532.method_15363(springLLegXVel - 0.32F, -0.85F, 0.85F);
            springLLegZVel = class_3532.method_15363(springLLegZVel + 0.04F, -0.4F, 0.4F);
            applyTouchImpulse(0.32F, 0.24F, 0.14F, 0.03F);
            break;
         case 10:
            springRLegXVel = class_3532.method_15363(springRLegXVel - 0.32F, -0.85F, 0.85F);
            springRLegZVel = class_3532.method_15363(springRLegZVel - 0.04F, -0.4F, 0.4F);
            applyTouchImpulse(0.32F, -0.24F, -0.14F, 0.03F);
            break;
         case 11:
            BoryaWardrobeClient.applyTouchImpulse(localInteractiveBoryaId, var0, var1);
            applyTouchImpulse(0.35F, 0.0F, -0.2F * var1, 0.45F);
            break;
         case 12:
            BoryaWardrobeClient.applyTouchImpulse(localInteractiveBoryaId, var0, var1);
            applyTouchImpulse(0.24F, 0.14F * var1, 0.08F * var1, 0.06F);
            break;
         case 13:
            BoryaWardrobeClient.applyTouchImpulse(localInteractiveBoryaId, var0, var1);
            applyTouchImpulse(0.32F, 0.0F, 0.12F * var1, 0.04F);
            break;
         case 14:
            BoryaWardrobeClient.applyTouchImpulse(localInteractiveBoryaId, var0, var1);
            applyTouchImpulse(-0.1F, 0.36F * var1, 0.1F * var1, 0.04F);
            break;
         case 15:
            BoryaWardrobeClient.applyTouchImpulse(localInteractiveBoryaId, var0, var1);
            applyTouchImpulse(0.18F, -0.22F * var1, 0.12F * var1, 0.05F);
            break;
         default:
            applyTouchImpulse(0.3F, 0.0F, 0.0F, 0.35F);
      }
   }

   private static void spawnHudHeart(int var0) {
      if (HUD_HEARTS.size() > 14) {
         HUD_HEARTS.remove(0);
      }

      BoryaPetClient.HudHeart var1 = new BoryaPetClient.HudHeart();
      long var2 = class_156.method_658() ^ HUD_HEARTS.size() * 2654435761L;
      float var4 = (float)(var2 & 255L) / 255.0F * 2.0F - 1.0F;
      var1.ox = var4 * 10.0F;
      var1.oy = -8.0F;
      var1.vx = var4 * 10.0F;
      var1.vy = -24.0F - (float)(var2 >>> 8 & 15L);
      var1.bornMs = class_156.method_658();
      var1.lifeMs = 680.0F;
      var1.color = var0;
      HUD_HEARTS.add(var1);
   }

   private static void update3DRaycast(class_310 var0) {
      if (localInteractiveOpen && var0 != null && var0.field_1687 != null && var0.field_1773 != null) {
         if (var0.field_1687.method_8469(localInteractiveBoryaId) instanceof class_1309 var2 && var2.method_5805()) {
            class_4184 var3 = var0.field_1773.method_19418();
            class_243 var4 = var3.method_19326();
            class_243 var5 = class_243.method_1030(var3.method_19329(), var3.method_19330()).method_1029();
            double var6 = Math.toRadians(var2.field_6241);
            double var8 = -Math.sin(var6);
            double var10 = Math.cos(var6);
            double var12 = Math.cos(var6);
            double var14 = Math.sin(var6);
            double var16 = var2.method_5765() ? -0.45 : 0.0;
            class_243 var18 = var4.method_1020(var2.method_19538());
            class_243 var19 = new class_243(
               var18.field_1352 * var12 + var18.field_1350 * var14, var18.field_1351 - var16, var18.field_1352 * var8 + var18.field_1350 * var10
            );
            class_243 var20 = new class_243(
                  var5.field_1352 * var12 + var5.field_1350 * var14, var5.field_1351, var5.field_1352 * var8 + var5.field_1350 * var10
               )
               .method_1029();
            double var21 = Double.MAX_VALUE;
            int var23 = 0;
            int var24 = 1;
            double var25 = 1.6;
            class_243 var27 = class_243.field_1353;
            double[][] var28 = new double[][]{
               {0.0, 1.78, 0.0, 0.28, 1.0, 1.0, 0.0},
               {0.18, 1.88, 0.02, 0.17, 2.0, 1.0, -0.07},
               {-0.18, 1.88, 0.02, 0.17, 3.0, -1.0, -0.07},
               {0.0, 1.54, 0.27, 0.15, 4.0, 1.0, -0.08},
               {0.2, 1.52, 0.19, 0.18, 5.0, 1.0, -0.02},
               {-0.2, 1.52, 0.19, 0.18, 5.0, -1.0, -0.02},
               {0.0, 1.33, 0.16, 0.18, 6.0, 1.0, -0.02}
            };

            for (double[] var32 : var28) {
               double var33 = raySphereT(var19, var20, var32[0], var32[1], var32[2], var32[3]);
               if (var33 > 0.12 && var33 < 3.45) {
                  double var35 = var33 + var32[6];
                  if (var35 < var21) {
                     var21 = var35;
                     var23 = (int)var32[4];
                     var24 = (int)var32[5];
                     var25 = var33;
                     var27 = var19.method_1019(var20.method_1021(var33));
                  }
               }
            }

            double var50 = Math.toRadians(var2.field_6283);
            double var51 = -Math.sin(var50);
            double var52 = Math.cos(var50);
            double var53 = Math.cos(var50);
            double var37 = Math.sin(var50);
            class_243 var39 = new class_243(
               var18.field_1352 * var53 + var18.field_1350 * var37, var18.field_1351 - var16, var18.field_1352 * var51 + var18.field_1350 * var52
            );
            class_243 var40 = new class_243(
                  var5.field_1352 * var53 + var5.field_1350 * var37, var5.field_1351, var5.field_1352 * var51 + var5.field_1350 * var52
               )
               .method_1029();
            double[][] var41 = new double[][]{
               {0.34, 1.16, 0.03, 0.21, 7.0, 1.0, -0.02},
               {0.35, 0.85, 0.05, 0.21, 7.0, 1.0, -0.03},
               {-0.34, 1.16, 0.03, 0.21, 8.0, -1.0, -0.02},
               {-0.35, 0.85, 0.05, 0.21, 8.0, -1.0, -0.03},
               {0.14, 0.54, 0.02, 0.2, 9.0, 1.0, -0.01},
               {0.14, 0.22, 0.02, 0.2, 9.0, 1.0, -0.02},
               {-0.14, 0.54, 0.02, 0.2, 10.0, -1.0, -0.01},
               {-0.14, 0.22, 0.02, 0.2, 10.0, -1.0, -0.02}
            };

            for (double[] var45 : var41) {
               double var46 = raySphereT(var39, var40, var45[0], var45[1], var45[2], var45[3]);
               if (var46 > 0.12 && var46 < 3.55) {
                  double var48 = var46 + var45[6];
                  if (var48 < var21) {
                     var21 = var48;
                     var23 = (int)var45[4];
                     var24 = (int)var45[5];
                     var25 = var46;
                     var27 = var39.method_1019(var40.method_1021(var46));
                  }
               }
            }

            if (BoryaWardrobeClient.isWardrobeActive()) {
               if (BoryaWardrobeClient.hasPiece(2) && var2.method_6118(class_1304.field_6169).method_7960()) {
                  double var54 = raySphereT(var19, var20, 0.0, 1.96, 0.0, 0.23);
                  if (var54 > 0.12 && var54 < 3.45 && var54 - 0.1 < var21) {
                     var21 = var54 - 0.1;
                     var23 = 11;
                     class_243 var60 = var19.method_1019(var20.method_1021(var54));
                     var24 = var60.field_1352 >= 0.0 ? 1 : -1;
                     var25 = var54;
                     var27 = var60;
                  }
               }

               if (BoryaWardrobeClient.hasPiece(4)) {
                  double var55 = raySphereT(var39, var40, 0.0, 1.24, 0.22, 0.14);
                  if (var55 > 0.12 && var55 < 3.45 && var55 - 0.12 < var21) {
                     var21 = var55 - 0.12;
                     var23 = 13;
                     class_243 var61 = var39.method_1019(var40.method_1021(var55));
                     var24 = var61.field_1352 >= 0.0 ? 1 : -1;
                     var25 = var55;
                     var27 = var61;
                  }
               }

               if (BoryaWardrobeClient.hasPiece(1)) {
                  double[][] var56 = new double[][]{{0.1, 1.14, 0.2, 0.18}, {-0.09, 1.18, 0.19, 0.17}, {0.0, 1.32, 0.18, 0.18}};

                  for (double[] var66 : var56) {
                     double var47 = raySphereT(var39, var40, var66[0], var66[1], var66[2], var66[3]);
                     if (var47 > 0.12 && var47 < 3.45 && var47 - 0.08 < var21) {
                        var21 = var47 - 0.08;
                        var23 = 12;
                        class_243 var49 = var39.method_1019(var40.method_1021(var47));
                        var24 = var49.field_1352 >= 0.0 ? 1 : -1;
                        var25 = var47;
                        var27 = var49;
                     }
                  }
               }

               if (BoryaWardrobeClient.hasPiece(8)) {
                  double[][] var57 = new double[][]{{0.0, 0.84, -0.28, 0.16}, {0.0, 0.92, -0.44, 0.16}};

                  for (double[] var67 : var57) {
                     double var68 = raySphereT(var39, var40, var67[0], var67[1], var67[2], var67[3]);
                     if (var68 > 0.12 && var68 < 3.55 && var68 - 0.08 < var21) {
                        var21 = var68 - 0.08;
                        var23 = 15;
                        class_243 var69 = var39.method_1019(var40.method_1021(var68));
                        var24 = var69.field_1352 >= 0.0 ? 1 : -1;
                        var25 = var68;
                        var27 = var69;
                     }
                  }
               }
            }

            hoveredZone = var23;
            hoveredSideSign = var24;
            hoveredHitDist = var25;
            hoveredLocalAnchor = var27;
         } else {
            hoveredZone = 0;
         }
      } else {
         hoveredZone = 0;
      }
   }

   private static double raySphereT(class_243 var0, class_243 var1, double var2, double var4, double var6, double var8) {
      double var10 = var0.field_1352 - var2;
      double var12 = var0.field_1351 - var4;
      double var14 = var0.field_1350 - var6;
      double var16 = var10 * var1.field_1352 + var12 * var1.field_1351 + var14 * var1.field_1350;
      double var18 = var10 * var10 + var12 * var12 + var14 * var14 - var8 * var8;
      double var20 = var16 * var16 - var18;
      if (var20 < 0.0) {
         return -1.0;
      }

      double var22 = Math.sqrt(var20);
      double var24 = -var16 - var22;
      if (var24 > 0.05) {
         return var24;
      }

      double var26 = -var16 + var22;
      return var26 > 0.05 ? var26 : -1.0;
   }

   public static void updateInteractiveInput(float var0, float var1, boolean var2, int var3, float var4) {
      interTargetX = class_3532.method_15363(var0, -0.85F, 0.85F);
      interTargetY = class_3532.method_15363(var1, -0.85F, 0.85F);
      interTargetPress = var2 ? 1.0F : 0.0F;
      interZone = var3;
      if (var2 && var4 > 0.2F) {
         interRubEnergy = Math.min(1.0F, interRubEnergy + var4 * 0.015F);
      }
   }

   public static void addRubVelocity(float var0, float var1, int var2, int var3) {
      dragTargetYaw = class_3532.method_15363(dragTargetYaw - var0 * 0.22F, -0.26F, 0.26F);
      dragTargetRoll = class_3532.method_15363(dragTargetRoll - var0 * 0.16F, -0.2F, 0.2F);
      dragTargetPitch = class_3532.method_15363(dragTargetPitch + var1 * 0.16F, -0.18F, 0.22F);
   }

   public static void applyTouchImpulse(float var0, float var1, float var2, float var3) {
      springPitchVel = class_3532.method_15363(springPitchVel + var0, -1.6F, 1.6F);
      springYawVel = class_3532.method_15363(springYawVel + var1, -1.6F, 1.6F);
      springRollVel = class_3532.method_15363(springRollVel + var2, -1.4F, 1.4F);
      springSquishVel = class_3532.method_15363(springSquishVel + var3, -1.2F, 1.4F);
      interRubEnergy = Math.min(1.0F, interRubEnergy + 0.2F);
   }

   private static void stepInteractiveSmoothing() {
      long var0 = class_156.method_658();
      long var2 = interLastFrameMs <= 0L ? 16L : class_3532.method_53062(var0 - interLastFrameMs, 1L, 50L);
      interLastFrameMs = var0;
      float var4 = (float)var2 * 0.001F;
      float var5 = 1.0F - (float)Math.exp(-var4 * 12.0);
      interSmoothPress = class_3532.method_16439(var5, interSmoothPress, touchLmbHeld ? 1.0F : 0.0F);
      interRubEnergy = Math.max(0.0F, interRubEnergy - var4 * 0.85F);
      float var6 = 0.0F;
      float var7 = 0.0F;
      float var8 = 0.0F;
      class_310 var9 = class_310.method_1551();
      if (touchLmbHeld && activeDragZone != 0 && var9 != null && var9.field_1687 != null && var9.field_1773 != null) {
         if (var9.field_1687.method_8469(localInteractiveBoryaId) instanceof class_1309 var11
            && var11.method_5805()
            && var9.field_1724 != null
            && !(var11.method_5858(var9.field_1724) > 16.0)) {
            if (isHeadZone(activeDragZone)) {
               update3DRaycast(var9);
               if (isHeadZone(hoveredZone)) {
                  activeDragZone = hoveredZone;
                  activeDragSideSign = hoveredSideSign;
                  interZone = hoveredZone;
               }
            }

            class_4184 var12 = var9.field_1773.method_19418();
            class_243 var13 = var12.method_19326();
            class_243 var14 = class_243.method_1030(var12.method_19329(), var12.method_19330()).method_1029();
            class_243 var15 = var13.method_1019(var14.method_1021(grabDist));
            double var16 = grabUsesHeadFrame ? var11.field_6241 : var11.field_6283;
            double var18 = Math.toRadians(var16);
            double var20 = -Math.sin(var18);
            double var22 = Math.cos(var18);
            double var24 = Math.cos(var18);
            double var26 = Math.sin(var18);
            double var28 = var11.method_5765() ? -0.45 : 0.0;
            class_243 var30 = new class_243(
               var11.method_23317() + grabAnchorLocal.field_1352 * var24 + grabAnchorLocal.field_1350 * var20,
               var11.method_23318() + var28 + grabAnchorLocal.field_1351,
               var11.method_23321() + grabAnchorLocal.field_1352 * var26 + grabAnchorLocal.field_1350 * var22
            );
            class_243 var31 = var15.method_1020(var30);
            double var32 = var31.method_1027();
            if (var32 > 1.6900000000000002) {
               release3DTouchContact();
            } else {
               double var34 = var31.field_1352 * var24 + var31.field_1350 * var26;
               double var36 = var31.field_1351;
               double var38 = var31.field_1352 * var20 + var31.field_1350 * var22;
               double var40 = var34 / 0.38;
               double var42 = var36 / 0.38;
               double var44 = var38 / 0.38;
               double var46 = Math.sqrt(var40 * var40 + var42 * var42 + var44 * var44);
               if (var46 > 1.0) {
                  var40 /= var46;
                  var42 /= var46;
                  var44 /= var46;
               }

               var6 = (float)var40;
               var7 = (float)var42;
               var8 = (float)var44;
               if (lastHandWorld != null) {
                  double var48 = var15.method_1022(lastHandWorld);
                  double var50 = var48 / Math.max(0.004, var4);
                  if (var48 > 0.0025) {
                     handStrokePhase = handStrokePhase + (float)Math.min(0.45, var48 * 7.5);
                     interRubEnergy = Math.min(1.0F, interRubEnergy + (float)(var48 * 1.8));
                     rubAccum += (float)(var48 * 120.0);
                     if (rubAccum >= 26.0F) {
                        rubAccum = 0.0F;
                        spawnHudHeart(interHandMode == 1 ? -20376 : -30536);
                        if (var0 - lastServerReactionMs >= 1050L) {
                           lastServerReactionMs = var0;
                           sendTouchAction(localInteractiveBoryaId, 1, activeDragZone);
                        }
                     }
                  }

                  if (var50 > 0.05) {
                     interTargetX = class_3532.method_15363((float)(-var34 * 2.2), -0.85F, 0.85F);
                     interTargetY = class_3532.method_15363((float)(-var36 * 2.2), -0.85F, 0.85F);
                  }
               }

               lastHandWorld = var15;
            }
         } else {
            release3DTouchContact();
         }
      } else {
         interTargetX = 0.0F;
         interTargetY = 0.0F;
         lastHandWorld = null;
      }

      interSmoothX = class_3532.method_16439(var5, interSmoothX, interTargetX);
      interSmoothY = class_3532.method_16439(var5, interSmoothY, interTargetY);
      float var52 = 0.0F;
      float var53 = 0.0F;
      float var54 = 0.0F;
      float var55 = 0.0F;
      float var56 = 0.0F;
      float var57 = 0.0F;
      float var58 = 0.0F;
      float var17 = 0.0F;
      float var59 = 0.0F;
      float var19 = 0.0F;
      float var60 = 0.0F;
      float var21 = 0.0F;
      float var61 = 0.0F;
      float var23 = 0.0F;
      if (interSmoothPress > 0.02F) {
         float var62 = interSmoothPress;
         float var25 = interHandMode == 1 ? 1.15F : 1.0F;
         switch (interZone) {
            case 1:
               var53 = class_3532.method_15363(var6 * 0.28F * var25, -0.3F, 0.3F) * var62;
               var54 = class_3532.method_15363(var6 * 0.22F * var25, -0.24F, 0.24F) * var62;
               var52 = class_3532.method_15363(0.08F - var7 * 0.22F, -0.18F, 0.26F) * var62;
               var55 = (0.18F + Math.max(0.0F, -var7) * 0.14F) * var62;
               break;
            case 2:
               var54 = class_3532.method_15363((0.12F + var6 * 0.18F) * var25, -0.24F, 0.26F) * var62;
               var53 = class_3532.method_15363((0.08F + var6 * 0.22F) * var25, -0.28F, 0.3F) * var62;
               var52 = class_3532.method_15363(-var7 * 0.18F, -0.18F, 0.22F) * var62;
               var55 = 0.1F * var62;
               break;
            case 3:
               var54 = class_3532.method_15363((-0.12F + var6 * 0.18F) * var25, -0.26F, 0.24F) * var62;
               var53 = class_3532.method_15363((-0.08F + var6 * 0.22F) * var25, -0.3F, 0.28F) * var62;
               var52 = class_3532.method_15363(-var7 * 0.18F, -0.18F, 0.22F) * var62;
               var55 = 0.1F * var62;
               break;
            case 4:
               var52 = class_3532.method_15363(-0.08F - var7 * 0.16F, -0.22F, 0.16F) * var62;
               var53 = class_3532.method_15363(var6 * 0.2F, -0.24F, 0.24F) * var62;
               var54 = class_3532.method_15363(var6 * 0.12F, -0.16F, 0.16F) * var62;
               break;
            case 5:
               var53 = class_3532.method_15363(0.1F * activeDragSideSign + var6 * 0.24F, -0.3F, 0.3F) * var62;
               var54 = class_3532.method_15363(0.11F * activeDragSideSign + var6 * 0.16F, -0.24F, 0.24F) * var62;
               var52 = class_3532.method_15363(-var7 * 0.16F, -0.16F, 0.2F) * var62;
               break;
            case 6:
               var52 = class_3532.method_15363(-0.14F - var7 * 0.22F, -0.28F, 0.14F) * var62;
               var53 = class_3532.method_15363(var6 * 0.24F, -0.26F, 0.26F) * var62;
               var54 = class_3532.method_15363(var6 * 0.14F, -0.18F, 0.18F) * var62;
               var55 = -0.05F * var62;
               break;
            case 7:
               float var68 = class_3532.method_15363(0.28F + var7 * 0.65F + Math.max(0.0F, var8) * 0.26F, -0.14F, 0.94F);
               var56 = -var68 * var62;
               var57 = class_3532.method_15363(-var6 * 0.24F + var68 * 0.18F, -0.2F, 0.34F) * var62;
               var58 = class_3532.method_15363(-var6 * 0.14F + 0.04F, -0.11F, 0.15F) * var62;
               var53 = 0.16F * var62;
               var52 = class_3532.method_15363(0.12F - var68 * 0.12F, -0.06F, 0.2F) * var62;
               break;
            case 8:
               float var67 = class_3532.method_15363(0.28F + var7 * 0.65F + Math.max(0.0F, var8) * 0.26F, -0.14F, 0.94F);
               var17 = -var67 * var62;
               var59 = class_3532.method_15363(-var6 * 0.24F - var67 * 0.18F, -0.34F, 0.2F) * var62;
               var19 = class_3532.method_15363(-var6 * 0.14F - 0.04F, -0.15F, 0.11F) * var62;
               var53 = -0.16F * var62;
               var52 = class_3532.method_15363(0.12F - var67 * 0.12F, -0.06F, 0.2F) * var62;
               break;
            case 9:
               float var66 = class_3532.method_15363(0.14F + var7 * 0.34F + Math.max(0.0F, var8) * 0.16F, -0.16F, 0.44F);
               var60 = -var66 * var62;
               var21 = class_3532.method_15363(-var6 * 0.08F, -0.07F, 0.07F) * var62;
               var52 = 0.2F * var62;
               var53 = 0.1F * var62;
               var54 = -0.04F * var62;
               break;
            case 10:
               float var65 = class_3532.method_15363(0.14F + var7 * 0.34F + Math.max(0.0F, var8) * 0.16F, -0.16F, 0.44F);
               var61 = -var65 * var62;
               var23 = class_3532.method_15363(-var6 * 0.08F, -0.07F, 0.07F) * var62;
               var52 = 0.2F * var62;
               var53 = -0.1F * var62;
               var54 = 0.04F * var62;
               break;
            case 11:
               BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, interZone, var6, var7, var8, var62);
               var52 = class_3532.method_15363(0.09F - var7 * 0.16F, -0.14F, 0.22F) * var62;
               var54 = class_3532.method_15363(var6 * 0.18F, -0.2F, 0.2F) * var62;
               var55 = (0.14F + Math.max(0.0F, -var7) * 0.12F) * var62;
               break;
            case 12:
               BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, interZone, var6, var7, var8, var62);
               var52 = 0.16F * var62;
               var53 = class_3532.method_15363(var6 * 0.18F, -0.2F, 0.2F) * var62;
               var54 = class_3532.method_15363(var6 * 0.1F, -0.14F, 0.14F) * var62;
               break;
            case 13:
               BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, interZone, var6, var7, var8, var62);
               var52 = 0.22F * var62;
               var54 = class_3532.method_15363(var6 * 0.12F, -0.14F, 0.14F) * var62;
               break;
            case 14:
               BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, interZone, var6, var7, var8, var62);
               var53 = class_3532.method_15363(0.22F * activeDragSideSign + var6 * 0.16F, -0.3F, 0.3F) * var62;
               var52 = -0.05F * var62;
               break;
            case 15:
               BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, interZone, var6, var7, var8, var62);
               var53 = class_3532.method_15363(-0.18F * activeDragSideSign + var6 * 0.14F, -0.28F, 0.28F) * var62;
               var52 = 0.08F * var62;
               break;
            default:
               var55 = 0.08F * var62;
         }
      } else if (localInteractiveBoryaId >= 0) {
         BoryaWardrobeClient.applyTouchForce(localInteractiveBoryaId, 0, 0.0F, 0.0F, 0.0F, 0.0F);
      }

      float var63 = var4;
      float var64 = 26.0F;
      float var69 = 11.2F;
      float var27 = 13.5F;
      float var70 = 8.6F;

      while (var63 > 1.0E-5F) {
         float var29 = Math.min(var63, 0.008333F);
         var63 -= var29;
         springPitchVel = springPitchVel + ((var52 - springPitch) * var64 - springPitchVel * var69) * var29;
         springYawVel = springYawVel + ((var53 - springYaw) * var64 - springYawVel * var69) * var29;
         springRollVel = springRollVel + ((var54 - springRoll) * var64 - springRollVel * var69) * var29;
         springSquishVel = springSquishVel + ((var55 - springSquish) * 24.0F - springSquishVel * 11.0F) * var29;
         springPitch = class_3532.method_15363(springPitch + springPitchVel * var29, -0.32F, 0.32F);
         springYaw = class_3532.method_15363(springYaw + springYawVel * var29, -0.36F, 0.36F);
         springRoll = class_3532.method_15363(springRoll + springRollVel * var29, -0.28F, 0.28F);
         springSquish = class_3532.method_15363(springSquish + springSquishVel * var29, -0.14F, 0.34F);
         springLArmXVel = springLArmXVel + ((var56 - springLArmX) * var27 - springLArmXVel * var70) * var29;
         springLArmYVel = springLArmYVel + ((var57 - springLArmY) * var27 - springLArmYVel * var70) * var29;
         springLArmZVel = springLArmZVel + ((var58 - springLArmZ) * var27 - springLArmZVel * var70) * var29;
         springRArmXVel = springRArmXVel + ((var17 - springRArmX) * var27 - springRArmXVel * var70) * var29;
         springRArmYVel = springRArmYVel + ((var59 - springRArmY) * var27 - springRArmYVel * var70) * var29;
         springRArmZVel = springRArmZVel + ((var19 - springRArmZ) * var27 - springRArmZVel * var70) * var29;
         springLLegXVel = springLLegXVel + ((var60 - springLLegX) * var27 - springLLegXVel * var70) * var29;
         springLLegZVel = springLLegZVel + ((var21 - springLLegZ) * var27 - springLLegZVel * var70) * var29;
         springRLegXVel = springRLegXVel + ((var61 - springRLegX) * var27 - springRLegXVel * var70) * var29;
         springRLegZVel = springRLegZVel + ((var23 - springRLegZ) * var27 - springRLegZVel * var70) * var29;
         springLArmX = class_3532.method_15363(springLArmX + springLArmXVel * var29, -1.05F, 0.26F);
         springLArmY = class_3532.method_15363(springLArmY + springLArmYVel * var29, -0.26F, 0.38F);
         springLArmZ = class_3532.method_15363(springLArmZ + springLArmZVel * var29, -0.13F, 0.17F);
         springRArmX = class_3532.method_15363(springRArmX + springRArmXVel * var29, -1.05F, 0.26F);
         springRArmY = class_3532.method_15363(springRArmY + springRArmYVel * var29, -0.38F, 0.26F);
         springRArmZ = class_3532.method_15363(springRArmZ + springRArmZVel * var29, -0.17F, 0.13F);
         springLLegX = class_3532.method_15363(springLLegX + springLLegXVel * var29, -0.48F, 0.24F);
         springLLegZ = class_3532.method_15363(springLLegZ + springLLegZVel * var29, -0.09F, 0.09F);
         springRLegX = class_3532.method_15363(springRLegX + springRLegXVel * var29, -0.48F, 0.24F);
         springRLegZ = class_3532.method_15363(springRLegZ + springRLegZVel * var29, -0.09F, 0.09F);
      }
   }

   public static float getSpringLeftArmX(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springLArmX : 0.0F;
   }

   public static float getSpringLeftArmY(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springLArmY : 0.0F;
   }

   public static float getSpringLeftArmZ(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springLArmZ : 0.0F;
   }

   public static float getSpringRightArmX(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRArmX : 0.0F;
   }

   public static float getSpringRightArmY(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRArmY : 0.0F;
   }

   public static float getSpringRightArmZ(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRArmZ : 0.0F;
   }

   public static float getSpringLeftLegX(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springLLegX : 0.0F;
   }

   public static float getSpringLeftLegZ(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springLLegZ : 0.0F;
   }

   public static float getSpringRightLegX(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRLegX : 0.0F;
   }

   public static float getSpringRightLegZ(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRLegZ : 0.0F;
   }

   public static float getInteractiveHandX(int var0) {
      if (!isLocalInteractiveOpenFor(var0)) {
         return 0.0F;
      }

      stepInteractiveSmoothing();
      return interSmoothX;
   }

   public static float getInteractiveHandY(int var0) {
      return isLocalInteractiveOpenFor(var0) ? interSmoothY : 0.0F;
   }

   public static float getInteractivePress(int var0) {
      if (!isLocalInteractiveOpenFor(var0)) {
         return 0.0F;
      }

      stepInteractiveSmoothing();
      return interSmoothPress;
   }

   public static float getSpringHeadPitch(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springPitch : 0.0F;
   }

   public static float getSpringHeadYaw(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springYaw : 0.0F;
   }

   public static float getSpringHeadRoll(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springRoll : 0.0F;
   }

   public static float getSpringHeadSquish(int var0) {
      return isLocalInteractiveOpenFor(var0) ? springSquish : 0.0F;
   }

   public static int getInteractiveZone(int var0) {
      return isLocalInteractiveOpenFor(var0) ? interZone : 0;
   }

   public static float getInteractiveRubEnergy(int var0) {
      return isLocalInteractiveOpenFor(var0) ? interRubEnergy : 0.0F;
   }

   public static void requestCancelLocalPet(int var0) {
      long var1 = class_156.method_658();
      BoryaPetClient.PetAnimState var3 = ACTIVE.get(var0);
      if (var3 != null && !var3.ending) {
         var3.endStartSocial = computeSocialWeightRaw(var3, var1);
         var3.endStartCamera = computeCameraBlendRaw(var3, var1);
         var3.ending = true;
         var3.endStartMs = var1;
      }

      if (ClientPlayNetworking.canSend(BoryaPetNetwork.PetCancelPayload.TYPE)) {
         ClientPlayNetworking.send(new BoryaPetNetwork.PetCancelPayload(var0));
      }
   }

   public static boolean hasAnyActiveScene() {
      return !ACTIVE.isEmpty();
   }

   public static boolean isRenderingFirstPersonHand() {
      return renderingFirstPersonHand;
   }

   public static void setRenderingFirstPersonHand(boolean var0) {
      renderingFirstPersonHand = var0;
   }

   public static void onScenePacket(BoryaPetNetwork.PetScenePayload var0) {
      if (var0 != null) {
         handleSceneUpdate(var0.boryaId(), var0.playerUuid(), 0, false, 0.0F, var0.active(), var0.durationTicks());
      }
   }

   public static void onSocialScenePacket(BoryaPetNetwork.SocialScenePayload var0) {
      if (var0 != null) {
         boolean var1 = var0.sceneType() == 1 || var0.sceneType() == 2;
         handleSceneUpdate(var0.boryaId(), var0.playerUuid(), var0.sceneType(), var1, var0.playerYaw(), var0.active(), var0.durationTicks());
      }
   }

   private static void syncLevel(class_310 var0) {
      if (var0 != null && var0.field_1687 != null) {
         if (lastLevel != var0.field_1687) {
            clearAll();
            lastLevel = var0.field_1687;
         }
      }
   }

   private static void handleSceneUpdate(int var0, UUID var1, int var2, boolean var3, float var4, boolean var5, int var6) {
      syncLevel(class_310.method_1551());
      long var7 = class_156.method_658();
      if (var5) {
         float var9 = var2 == 0 ? 2000.0F : 1500.0F;
         float var10 = Math.max(var9, var6 * 50.0F);
         BoryaPetClient.PetAnimState var11 = new BoryaPetClient.PetAnimState(var0, var1, var2, var3, var4, var7, var10);
         ACTIVE.put(var0, var11);
         class_310 var12 = class_310.method_1551();
         if (var12 != null && var12.field_1724 != null && var12.field_1724.method_5667().equals(var1)) {
            if (var2 == 0) {
               setLocalInteractiveOpen(true, var0);
            } else if (localInteractiveOpen && localInteractiveBoryaId == var0) {
               setLocalInteractiveOpen(false, -1);
            }
         }

         if (var12 != null && var12.field_1687 != null && var3) {
            float var13 = var4;
            float var14 = class_3532.method_15393(var4 + 180.0F);
            class_1657 var15 = var12.field_1687.method_18470(var1);
            if (var15 != null) {
               var15.field_6283 = var13;
               var15.field_6220 = var13;
               var15.field_6241 = var13;
               var15.field_6259 = var13;
               if (var15 == var12.field_1724) {
                  var15.method_36456(var13);
                  var15.field_5982 = var13;
               }
            }

            if (var12.field_1687.method_8469(var0) instanceof class_1309 var17) {
               var17.field_6283 = var14;
               var17.field_6220 = var14;
               var17.field_6241 = var14;
               var17.field_6259 = var14;
               var17.method_36456(var14);
               var17.field_5982 = var14;
            }
         }
      } else {
         BoryaPetClient.PetAnimState var18 = ACTIVE.get(var0);
         if (var18 != null && !var18.ending && var18.sceneType == var2) {
            var18.endStartSocial = computeSocialWeightRaw(var18, var7);
            var18.endStartCamera = computeCameraBlendRaw(var18, var7);
            var18.ending = true;
            var18.endStartMs = var7;
            if (var2 == 0 && localInteractiveOpen && localInteractiveBoryaId == var0) {
               setLocalInteractiveOpen(false, -1);
            }
         }
      }
   }

   public static void tickClient(class_310 var0) {
      if (var0 != null && var0.field_1687 != null) {
         syncLevel(var0);
         if (var0.method_1493()) {
            for (BoryaPetClient.PetAnimState var2 : ACTIVE.values()) {
               var2.startMs += 50L;
               if (var2.ending) {
                  var2.endStartMs += 50L;
               }
            }

            if (careOfferActive) {
               careOfferStartMs += 50L;
               careOfferEndMs += 50L;
               if (careOfferDismissing) {
                  careOfferDismissMs += 50L;
               }
            }
         } else {
            long var1 = class_156.method_658();
            if (careOfferActive) {
               if (careOfferDismissing) {
                  if (var1 - careOfferDismissMs >= 260L) {
                     clearCareOffer();
                  }
               } else if (var1 >= careOfferEndMs) {
                  careOfferDismissing = true;
                  careOfferDismissMs = var1;
               }
            }

            class_746 var3 = var0.field_1724;
            if (localInteractiveOpen) {
               BoryaPetClient.PetAnimState var4 = ACTIVE.get(localInteractiveBoryaId);
               if (var4 == null || var4.ending || var4.sceneType != 0) {
                  setLocalInteractiveOpen(false, -1);
               } else if (var0.field_1755 == null && var0.method_1569()) {
                  if (!touchLmbHeld) {
                     update3DRaycast(var0);
                  }
               } else if (touchLmbHeld) {
                  release3DTouchContact();
               }
            }

            Iterator var12 = ACTIVE.entrySet().iterator();

            while (var12.hasNext()) {
               BoryaPetClient.PetAnimState var5 = (BoryaPetClient.PetAnimState)((Entry)var12.next()).getValue();
               if (var5.ending) {
                  if (var1 - var5.endStartMs >= 380L) {
                     var12.remove();
                  }
               } else if (var1 - var5.startMs >= (long)var5.totalMs + 250L) {
                  var12.remove();
               } else {
                  class_1297 var6 = var0.field_1687.method_8469(var5.boryaId);
                  class_1657 var7 = var0.field_1687.method_18470(var5.playerUuid);
                  if (var6 != null && var7 != null && var5.hasLockedYaw) {
                     float var8 = var5.lockedPlayerYaw;
                     float var9 = class_3532.method_15393(var8 + 180.0F);
                     var7.field_6283 = var8;
                     var7.field_6220 = var8;
                     var7.field_6241 = var8;
                     var7.field_6259 = var8;
                     if (var7 == var3) {
                        var3.method_36456(var8);
                        var3.field_5982 = var8;
                     }

                     if (var6 instanceof class_1309 var10) {
                        var10.field_6283 = var9;
                        var10.field_6220 = var9;
                        var10.field_6241 = var9;
                        var10.field_6259 = var9;
                        var10.method_36456(var9);
                        var10.field_5982 = var9;
                     }
                  }

                  if (var3 != null && var3.method_5667().equals(var5.playerUuid) && var3.field_3913 != null && var5.sceneType != 0 && var5.sceneType != 4) {
                     boolean var13 = var5.sceneType == 1 || var5.sceneType == 2;
                     boolean var14 = var3.field_3913.field_3903 || var13 && var3.field_3913.field_3904;
                     if (var14) {
                        var5.endStartSocial = computeSocialWeightRaw(var5, var1);
                        var5.endStartCamera = computeCameraBlendRaw(var5, var1);
                        var5.ending = true;
                        var5.endStartMs = var1;
                        if (ClientPlayNetworking.canSend(BoryaPetNetwork.PetCancelPayload.TYPE)) {
                           ClientPlayNetworking.send(new BoryaPetNetwork.PetCancelPayload(var5.boryaId));
                        }
                     }
                  }
               }
            }
         }
      } else {
         clearAll();
      }
   }

   public static float smoothstep(float var0) {
      var0 = class_3532.method_15363(var0, 0.0F, 1.0F);
      return var0 * var0 * (3.0F - 2.0F * var0);
   }

   public static float sampleTrack(float var0, float[] var1) {
      int var2 = var1.length / 2;
      if (var2 <= 0) {
         return 0.0F;
      }

      if (var0 <= var1[0]) {
         return var1[1];
      }

      int var3 = (var2 - 1) * 2;
      if (var0 >= var1[var3]) {
         return var1[var3 + 1];
      }

      for (int var4 = 0; var4 < var2 - 1; var4++) {
         float var5 = var1[var4 * 2];
         float var6 = var1[(var4 + 1) * 2];
         if (var0 >= var5 && var0 <= var6) {
            float var7 = var6 - var5;
            float var8 = var7 > 1.0E-4F ? smoothstep((var0 - var5) / var7) : 1.0F;
            return class_3532.method_16439(var8, var1[var4 * 2 + 1], var1[(var4 + 1) * 2 + 1]);
         }
      }

      return var1[var3 + 1];
   }

   private static float computeSocialWeightRaw(BoryaPetClient.PetAnimState var0, long var1) {
      if (var0.sceneType == 0) {
         return 0.0F;
      } else if (var0.ending) {
         float var8 = 1.0F - smoothstep((float)(var1 - var0.endStartMs) / 320.0F);
         return var0.endStartSocial * var8;
      } else {
         float var3 = (float)(var1 - var0.startMs);
         if (!(var3 <= 0.0F) && !(var3 >= var0.totalMs)) {
            float var4 = var0.sceneType == 2 ? 280.0F : 220.0F;
            float var5 = var0.sceneType == 2 ? 420.0F : 340.0F;
            float var6 = smoothstep(var3 / var4);
            float var7 = smoothstep((var0.totalMs - var3) / var5);
            return Math.min(var6, var7);
         } else {
            return 0.0F;
         }
      }
   }

   private static float computeCameraBlendRaw(BoryaPetClient.PetAnimState var0, long var1) {
      if (var0.sceneType == 0 || var0.sceneType == 4) {
         return 0.0F;
      } else if (var0.ending) {
         float var6 = 1.0F - smoothstep((float)(var1 - var0.endStartMs) / 320.0F);
         return var0.endStartCamera * var6;
      } else {
         float var3 = (float)(var1 - var0.startMs);
         if (var3 <= 0.0F || var3 >= var0.totalMs) {
            return 0.0F;
         } else if (var0.sceneType == 2) {
            float var7 = smoothstep(var3 / 420.0F);
            float var8 = smoothstep((var0.totalMs - var3) / 520.0F);
            return Math.min(var7, var8);
         } else {
            float var4 = smoothstep(var3 / 300.0F);
            float var5 = smoothstep((var0.totalMs - var3) / 480.0F);
            return Math.min(var4, var5);
         }
      }
   }

   public static float getSitProgress(int var0) {
      return 0.0F;
   }

   public static float getHandProgressForBorya(int var0) {
      BoryaPetClient.PetAnimState var1 = ACTIVE.get(var0);
      return var1 != null && !var1.ending && var1.sceneType == 0 ? 1.0F : 0.0F;
   }

   public static float getStrokeWaveForBorya(int var0) {
      return 0.0F;
   }

   public static float getStrokePressForBorya(int var0) {
      return getInteractivePress(var0);
   }

   private static BoryaPetClient.PetAnimState findStateForPlayer(UUID var0) {
      if (var0 == null) {
         return null;
      }

      BoryaPetClient.PetAnimState var1 = null;

      for (BoryaPetClient.PetAnimState var3 : ACTIVE.values()) {
         if (var0.equals(var3.playerUuid)) {
            if (!var3.ending) {
               return var3;
            }

            var1 = var3;
         }
      }

      return var1;
   }

   public static boolean isPlayerPetting(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      return var1 != null && !var1.ending && var1.sceneType == 0;
   }

   public static boolean isLocalPlayerPetting() {
      class_310 var0 = class_310.method_1551();
      return var0 != null && var0.field_1724 != null && isPlayerPetting(var0.field_1724.method_5667());
   }

   public static float getSitProgressForPlayer(UUID var0) {
      return 0.0F;
   }

   public static float getHandProgressForPlayer(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      return var1 != null && !var1.ending && var1.sceneType == 0 ? 1.0F : 0.0F;
   }

   public static float getStrokeCycleForPlayer(UUID var0) {
      return 0.0F;
   }

   public static int getSocialSceneTypeForBorya(int var0) {
      BoryaPetClient.PetAnimState var1 = ACTIVE.get(var0);
      if (var1 != null && var1.sceneType != 0) {
         return computeSocialWeightRaw(var1, class_156.method_658()) > 0.002F ? var1.sceneType : 0;
      } else {
         return 0;
      }
   }

   public static float getSocialWeightForBorya(int var0) {
      BoryaPetClient.PetAnimState var1 = ACTIVE.get(var0);
      return var1 == null ? 0.0F : computeSocialWeightRaw(var1, class_156.method_658());
   }

   public static float getSocialElapsedSecForBorya(int var0) {
      BoryaPetClient.PetAnimState var1 = ACTIVE.get(var0);
      if (var1 == null) {
         return 0.0F;
      }

      long var2 = var1.ending ? var1.endStartMs : class_156.method_658();
      return Math.max(0.0F, (float)(var2 - var1.startMs) * 0.001F);
   }

   public static int getSocialSceneTypeForPlayer(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      if (var1 != null && var1.sceneType != 0) {
         return computeSocialWeightRaw(var1, class_156.method_658()) > 0.002F ? var1.sceneType : 0;
      } else {
         return 0;
      }
   }

   public static float getSocialWeightForPlayer(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      return var1 == null ? 0.0F : computeSocialWeightRaw(var1, class_156.method_658());
   }

   public static float getSocialElapsedSecForPlayer(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      if (var1 == null) {
         return 0.0F;
      }

      long var2 = var1.ending ? var1.endStartMs : class_156.method_658();
      return Math.max(0.0F, (float)(var2 - var1.startMs) * 0.001F);
   }

   public static boolean isHidingHeldItemsForPlayer(UUID var0) {
      BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0);
      if (var1 == null) {
         return false;
      } else {
         return var1.sceneType != 0 && var1.sceneType != 4 ? computeSocialWeightRaw(var1, class_156.method_658()) > 0.05F : false;
      }
   }

   public static boolean isHidingHeldItemsForBorya(int var0) {
      BoryaPetClient.PetAnimState var1 = ACTIVE.get(var0);
      if (var1 == null) {
         return false;
      } else {
         return var1.sceneType != 0 && var1.sceneType != 4 ? computeSocialWeightRaw(var1, class_156.method_658()) > 0.05F : false;
      }
   }

   public static float getLockedPlayerYawForLocal() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1724 != null) {
         BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0.field_1724.method_5667());
         return var1 != null ? var1.lockedPlayerYaw : var0.field_1724.method_36454();
      } else {
         return 0.0F;
      }
   }

   public static class_1297 getPetTargetEntityForPlayer(UUID var0) {
      class_310 var1 = class_310.method_1551();
      if (var1 != null && var1.field_1687 != null && var0 != null) {
         BoryaPetClient.PetAnimState var2 = findStateForPlayer(var0);
         return var2 == null ? null : var1.field_1687.method_8469(var2.boryaId);
      } else {
         return null;
      }
   }

   public static int getLocalCameraSceneType() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1724 != null) {
         BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0.field_1724.method_5667());
         if (var1 != null && var1.sceneType != 0) {
            return computeCameraBlendRaw(var1, class_156.method_658()) > 0.002F ? var1.sceneType : -1;
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   public static float getCameraBlend() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1724 != null) {
         BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0.field_1724.method_5667());
         return var1 == null ? 0.0F : computeCameraBlendRaw(var1, class_156.method_658());
      } else {
         return 0.0F;
      }
   }

   public static float getLocalElapsedSec() {
      class_310 var0 = class_310.method_1551();
      return var0 != null && var0.field_1724 != null ? getSocialElapsedSecForPlayer(var0.field_1724.method_5667()) : 0.0F;
   }

   public static class_1297 getLocalPetTargetEntity() {
      class_310 var0 = class_310.method_1551();
      return var0 != null && var0.field_1724 != null ? getPetTargetEntityForPlayer(var0.field_1724.method_5667()) : null;
   }

   public static int getOrLockCameraSideSign(int var0) {
      class_310 var1 = class_310.method_1551();
      if (var1 != null && var1.field_1724 != null) {
         BoryaPetClient.PetAnimState var2 = findStateForPlayer(var1.field_1724.method_5667());
         if (var2 == null) {
            return var0;
         }

         if (var2.preferredSideSign == 0) {
            var2.preferredSideSign = var0 >= 0 ? 1 : -1;
         }

         return var2.preferredSideSign;
      } else {
         return var0;
      }
   }

   public static int getLockedCameraSideSign() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1724 != null) {
         BoryaPetClient.PetAnimState var1 = findStateForPlayer(var0.field_1724.method_5667());
         return var1 == null ? 0 : var1.preferredSideSign;
      } else {
         return 0;
      }
   }

   public static boolean shouldHideCutsceneHud() {
      int var0 = getLocalCameraSceneType();
      return var0 >= 0 && getCameraBlend() > 0.015F;
   }

   public static boolean shouldHideCrosshair() {
      return localInteractiveOpen || shouldHideCutsceneHud();
   }

   public static void renderCutsceneBars(class_332 var0) {
      if (var0 != null) {
         class_310 var1 = class_310.method_1551();
         if (var1 != null && var1.field_1724 != null && var1.field_1755 == null && (var1.field_1690 == null || !var1.field_1690.field_1842)) {
            if (careOfferActive) {
               renderCareOfferCard(var0, var1);
            }

            BoryaPetClient.PetAnimState var2 = findStateForPlayer(var1.field_1724.method_5667());
            if (var2 != null) {
               if (var2.sceneType == 0 && localInteractiveOpen) {
                  render3DTouchHud(var0, var1);
               } else {
                  int var3 = getLocalCameraSceneType();
                  if (var3 == 2 || var3 == 1) {
                     float var4 = getCameraBlend();
                     if (!(var4 <= 0.02F)) {
                        int var5 = var0.method_51421();
                        int var6 = var0.method_51443();
                        int var7 = Math.round(18.0F * var4);
                        int var8 = class_3532.method_15340(Math.round(175.0F * var4), 0, 200);
                        int var9 = var8 << 24;
                        if (var7 > 0) {
                           var0.method_25294(0, 0, var5, var7, var9);
                           var0.method_25294(0, var6 - var7, var5, var6, var9);
                        }

                        if (var4 > 0.45F && var1.field_1772 != null) {
                           int var10 = class_3532.method_15340(Math.round(220.0F * ((var4 - 0.45F) / 0.55F)), 16, 230);
                           int var11 = var10 << 24 | 16770760;
                           String var12 = var3 == 2 ? "Shift — отпустить" : "Shift — отменить";
                           var0.method_25300(var1.field_1772, var12, var5 / 2, var6 - var7 + Math.max(2, (var7 - 8) / 2), var11);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void render3DTouchHud(class_332 var0, class_310 var1) {
      if (!touchLmbHeld) {
         update3DRaycast(var1);
      }

      int var2 = var0.method_51421();
      int var3 = var0.method_51443();
      int var4 = var2 / 2;
      int var5 = var3 / 2;
      int var6 = touchLmbHeld ? activeDragZone : hoveredZone;
      long var7 = class_156.method_658();
      Iterator var9 = HUD_HEARTS.iterator();

      while (var9.hasNext()) {
         BoryaPetClient.HudHeart var10 = (BoryaPetClient.HudHeart)var9.next();
         float var11 = (float)(var7 - var10.bornMs);
         if (!(var11 < 0.0F) && !(var11 >= var10.lifeMs)) {
            float var12 = var11 / var10.lifeMs;
            int var13 = var4 + Math.round(var10.ox + var10.vx * var12 * 0.7F);
            int var14 = var5 + Math.round(var10.oy + var10.vy * var12);
            int var15 = class_3532.method_15340(Math.round((1.0F - var12) * 235.0F), 0, 235);
            int var16 = var15 << 24 | var10.color & 16777215;
            var0.method_25294(var13 - 2, var14 - 1, var13 - 1, var14 + 1, var16);
            var0.method_25294(var13 + 1, var14 - 1, var13 + 2, var14 + 1, var16);
            var0.method_25294(var13 - 1, var14, var13 + 1, var14 + 2, var16);
            var0.method_25294(var13, var14 + 2, var13 + 1, var14 + 3, var16);
         } else {
            var9.remove();
         }
      }

      String[] var23;
      if (touchLmbHeld) {
         var23 = interHandMode == 1 ? HAND_SPRITE_SCRATCH : HAND_SPRITE_HOLD;
      } else {
         var23 = interHandMode == 1 ? HAND_SPRITE_SCRATCH : HAND_SPRITE_OPEN;
      }

      int var24 = var4 - 5 + Math.round(class_3532.method_15374(handStrokePhase) * 1.6F * interSmoothPress);
      int var25 = var5 - 5 + Math.round(class_3532.method_15362(handStrokePhase * 1.3F) * 1.1F * interSmoothPress) + (touchLmbHeld ? 1 : 0);
      int var26 = var6 != 0 ? -1 : -1193419299;
      int var27 = var6 != 0 ? -6954 : -1715749957;
      int var28 = -668985312;

      for (int var29 = 0; var29 < var23.length; var29++) {
         String var17 = var23[var29];

         for (int var18 = 0; var18 < var17.length(); var18++) {
            char var19 = var17.charAt(var18);
            if (var19 != '.') {
               int var20 = var24 + var18;
               int var21 = var25 + var29;
               int var22 = var19 == 'W' ? var26 : (var19 == 'S' ? var27 : var28);
               var0.method_25294(var20, var21, var20 + 1, var21 + 1, var22);
            }
         }
      }

      if (var1.field_1772 != null && var6 != 0) {
         String var30 = formatZoneLabel(var6, touchLmbHeld, interHandMode);
         int var32 = touchLmbHeld ? -6752 : -3124;
         var0.method_25300(var1.field_1772, var30, var4, var5 + 12, var32);
      }

      if (var1.field_1772 != null) {
         String var31 = interHandMode == 1 ? "Чесать" : "Гладить";
         String var33 = "ЛКМ: " + var31.toLowerCase(Locale.ROOT) + "  ·  ПКМ: буп  ·  Колесо: режим  ·  Esc: выйти";
         drawHintPill(var0, var1, var33, var3 - 56, 0.92F);
      }
   }

   private static void renderCareOfferCard(class_332 var0, class_310 var1) {
      if (var1.field_1772 != null) {
         long var2 = class_156.method_658();
         float var4;
         if (careOfferDismissing) {
            var4 = 1.0F - smoothstep((float)(var2 - careOfferDismissMs) / 240.0F);
         } else {
            float var5 = class_3532.method_15363((float)(var2 - careOfferStartMs) / 280.0F, 0.0F, 1.0F);
            float var6 = 1.35F;
            float var7 = var6 + 1.0F;
            float var8 = var5 - 1.0F;
            var4 = 1.0F + var7 * var8 * var8 * var8 + var6 * var8 * var8;
         }

         if (!(var4 <= 0.01F)) {
            String var38 = careOfferTitle;
            String var39 = careOfferSubtitle;
            String var40 = "[Y] Принять";
            String var41 = "[V] Позже";

            int var9 = switch (careOfferReason) {
               case 1 -> -38005;
               case 2 -> -18340;
               case 3 -> -11089665;
               case 4 -> -7543172;
               default -> -13717;
               case 10 -> -11744784;
               case 11 -> -5654308;
               case 12 -> -8723070;
               case 13 -> -13717;
               case 14 -> -24901;
            };

            String var10 = switch (careOfferReason) {
               case 1, 14 -> "♥";
               case 2 -> "✦";
               case 3 -> "❄";
               case 4 -> "✚";
               default -> "✦";
               case 10 -> "≈";
               case 11 -> "◆";
               case 12 -> "✿";
               case 13 -> "★";
            };
            int var11 = var1.field_1772.method_1727(var38);
            int var12 = var39.isEmpty() ? 0 : var1.field_1772.method_1727(var39);
            int var13 = var1.field_1772.method_1727(var40) + var1.field_1772.method_1727(var41) + 28;
            int var14 = Math.max(198, Math.max(Math.max(var11, var12) + 42, var13 + 30));
            int var15 = var39.isEmpty() ? 42 : 52;
            int var16 = var0.method_51421();
            int var17 = (var16 - var14) / 2;
            int var18 = Math.round(class_3532.method_16439(var4, -var15 - 8.0F, 10.0F));
            int var19 = var17 + var14;
            int var20 = var18 + var15;
            float var21 = class_3532.method_15363(var4, 0.0F, 1.0F);
            int var22 = class_3532.method_15340(Math.round(224.0F * var21), 0, 230);
            int var23 = class_3532.method_15340(Math.round(190.0F * var21), 0, 200);
            int var24 = class_3532.method_15340(Math.round(252.0F * var21), 16, 255);
            var0.method_25294(var17 + 2, var18 + 3, var19 + 2, var20 + 3, class_3532.method_15340(var22 / 2, 0, 110) << 24);
            var0.method_25294(var17, var18, var19, var20, var22 << 24 | 1315614);
            var0.method_25294(var17, var18, var19, var18 + 2, var24 << 24 | var9 & 16777215);
            int var25 = var23 << 24 | 3486282;
            var0.method_25294(var17, var18 + 2, var17 + 1, var20, var25);
            var0.method_25294(var19 - 1, var18 + 2, var19, var20, var25);
            var0.method_25294(var17, var20 - 1, var19, var20, var25);
            int var26 = var17 + 8;
            int var27 = var18 + 9;
            var0.method_25294(var26, var27, var26 + 18, var27 + 18, class_3532.method_15340(var22, 0, 220) << 24 | 2236210);
            var0.method_25294(var26, var27, var26 + 18, var27 + 1, var23 << 24 | var9 & 16777215);
            var0.method_25300(var1.field_1772, var10, var26 + 9, var27 + 5, var24 << 24 | var9 & 16777215);
            int var28 = var17 + 32;
            var0.method_51433(var1.field_1772, var38, var28, var18 + 7, var24 << 24 | 16774630, true);
            if (!var39.isEmpty()) {
               var0.method_51433(var1.field_1772, var39, var28, var18 + 18, var24 << 24 | 13026008, false);
            }

            int var29 = var20 - 16;
            int var30 = var1.field_1772.method_1727(var40) + 10;
            int var31 = var1.field_1772.method_1727(var41) + 10;
            byte var32 = 8;
            int var33 = var17 + (var14 - (var30 + var32 + var31)) / 2;
            var0.method_25294(var33, var29 - 2, var33 + var30, var29 + 10, class_3532.method_15340(Math.round(185.0F * var21), 0, 195) << 24 | 1920052);
            var0.method_25300(var1.field_1772, var40, var33 + var30 / 2, var29, var24 << 24 | 12124108);
            int var34 = var33 + var30 + var32;
            var0.method_25294(var34, var29 - 2, var34 + var31, var29 + 10, class_3532.method_15340(Math.round(170.0F * var21), 0, 180) << 24 | 2763067);
            var0.method_25300(var1.field_1772, var41, var34 + var31 / 2, var29, var24 << 24 | 13816034);
            float var35 = Math.max(1.0F, (float)(careOfferEndMs - careOfferStartMs));
            float var36 = careOfferDismissing ? 0.0F : class_3532.method_15363((float)(careOfferEndMs - var2) / var35, 0.0F, 1.0F);
            int var37 = Math.round((var14 - 2) * var36);
            if (var37 > 0) {
               var0.method_25294(var17 + 1, var20 - 2, var17 + 1 + var37, var20 - 1, var24 << 24 | var9 & 16777215);
            }
         }
      }
   }

   private static String formatZoneLabel(int var0, boolean var1, int var2) {
      String var3 = switch (var0) {
         case 1 -> "Макушка";
         case 2 -> "Левое ушко";
         case 3 -> "Правое ушко";
         case 4 -> "Носик";
         case 5 -> "Щёчка";
         case 6 -> "Подбородок";
         case 7 -> "Левая лапка";
         case 8 -> "Правая лапка";
         case 9 -> "Левая ножка";
         case 10 -> "Правая ножка";
         case 11 -> "Шапка с помпоном";
         case 12 -> "Шарфик";
         case 13 -> "Бубенчик";
         case 14 -> "Плащ";
         case 15 -> "Хвостик";
         default -> "";
      };
      if (!var1) {
         return var3;
      } else if (var0 == 15) {
         return var3 + " · погладить!";
      } else if (var0 == 11) {
         return var3 + " · поправить!";
      } else if (var0 == 12) {
         return var3 + " · потянуть!";
      } else if (var0 == 13) {
         return var3 + " · дзинь!";
      } else if (var0 == 14) {
         return var3 + " · пошелестеть!";
      } else if (var0 == 4) {
         return var3 + " · буп!";
      } else if (var0 == 9 || var0 == 10) {
         return var3 + " · щекотка!";
      } else {
         return var0 != 7 && var0 != 8
            ? var3 + (var2 == 1 ? " · почесать" : " · поглаживание")
            : var3 + (var2 == 1 ? " · почесать лапку" : " · погладить лапку");
      }
   }

   private static void drawHintPill(class_332 var0, class_310 var1, String var2, int var3, float var4) {
      int var5 = var1.field_1772.method_1727(var2);
      int var6 = var0.method_51421();
      int var7 = (var6 - var5) / 2 - 7;
      int var8 = (var6 + var5) / 2 + 7;
      int var9 = class_3532.method_15340(Math.round(132.0F * var4), 0, 140);
      int var10 = class_3532.method_15340(Math.round(240.0F * var4), 16, 245);
      var0.method_25294(var7, var3 - 3, var8, var3 + 11, var9 << 24 | 1052696);
      var0.method_25300(var1.field_1772, var2, var6 / 2, var3, var10 << 24 | 16773846);
   }

   private static final class HudHeart {
      float ox;
      float oy;
      float vx;
      float vy;
      long bornMs;
      float lifeMs;
      int color;
   }

   private static final class PetAnimState {
      final int boryaId;
      final UUID playerUuid;
      final int sceneType;
      final boolean hasLockedYaw;
      final float lockedPlayerYaw;
      long startMs;
      final float totalMs;
      boolean ending;
      long endStartMs;
      float endStartSocial;
      float endStartCamera;
      int preferredSideSign = 0;

      PetAnimState(int var1, UUID var2, int var3, boolean var4, float var5, long var6, float var8) {
         this.boryaId = var1;
         this.playerUuid = var2;
         this.sceneType = var3;
         this.hasLockedYaw = var4;
         this.lockedPlayerYaw = var5;
         this.startMs = var6;
         this.totalMs = var8;
      }
   }
}
