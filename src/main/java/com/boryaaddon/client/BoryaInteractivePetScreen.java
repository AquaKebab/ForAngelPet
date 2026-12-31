package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_2398;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;

public final class BoryaInteractivePetScreen extends class_437 {
   private static final int KEY_ESCAPE = 256;
   private static final int KEY_SPACE = 32;
   private static final int KEY_LEFT_SHIFT = 340;
   private static final int KEY_RIGHT_SHIFT = 344;
   public static final int ZONE_NONE = 0;
   public static final int ZONE_CROWN = 1;
   public static final int ZONE_EAR_LEFT = 2;
   public static final int ZONE_EAR_RIGHT = 3;
   public static final int ZONE_NOSE = 4;
   public static final int ZONE_CHEEK_LEFT = 5;
   public static final int ZONE_CHEEK_RIGHT = 6;
   public static final int ZONE_CHIN = 7;
   public static final int MODE_PET = 0;
   public static final int MODE_SCRATCH = 1;
   public static final int MODE_BOOP = 2;
   private static final String[] MODE_NAMES = new String[]{"Гладить", "Чесать", "Коснуться"};
   private static final String[] BOOP_NOSE_TEXTS = new String[]{"Буп!", "Ой, носик!", "Хихи, щекотно!"};
   private static final String[] SCRATCH_EAR_TEXTS = new String[]{"Мррр...", "Вот за ушком!", "Уф, кайф..."};
   private static final String[] PET_CROWN_TEXTS = new String[]{"Мур-мур...", "Тепло...", "Хорошо..."};
   private static final String[] CHIN_TEXTS = new String[]{"Тррр-мурр!", "Ещё под шейкой!"};
   private final int boryaId;
   private int handMode = 0;
   private boolean dragging;
   private double lastMouseX;
   private double lastMouseY;
   private boolean hasLastMouse;
   private float rubAccumPx;
   private long lastPurrMs;
   private long lastMicroFloatMs;
   private int currentZone = 0;
   private float smoothedPress;
   private float blissLevel;
   private long openMs;
   private long lastRenderMs;
   private long pokeAnimUntilMs;
   private final List<BoryaInteractivePetScreen.UiParticle> particles = new ArrayList<>();
   private final List<BoryaInteractivePetScreen.FloatText> floatTexts = new ArrayList<>();

   public BoryaInteractivePetScreen(int var1) {
      super(class_2561.method_43470("Коснуться Бори"));
      this.boryaId = var1;
      this.openMs = class_156.method_658();
      this.lastRenderMs = this.openMs;
   }

   public int getBoryaId() {
      return this.boryaId;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
   }

   protected void method_25426() {
      super.method_25426();
      BoryaPetClient.setLocalInteractiveOpen(true, this.boryaId);
   }

   public void method_25432() {
      super.method_25432();
      BoryaPetClient.setLocalInteractiveOpen(false, this.boryaId);
   }

   public void method_25419() {
      BoryaPetClient.setLocalInteractiveOpen(false, this.boryaId);
      BoryaPetClient.requestCancelLocalPet(this.boryaId);
      super.method_25419();
   }

   public boolean method_25404(int var1, int var2, int var3) {
      if (var1 != 256 && var1 != 340 && var1 != 344 && var1 != 32) {
         class_310 var4 = this.field_22787;
         if (var4 != null && var4.field_1690 != null && var4.field_1690.field_1822.method_1417(var1, var2)) {
            this.method_25419();
            return true;
         } else {
            return super.method_25404(var1, var2, var3);
         }
      } else {
         this.method_25419();
         return true;
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (Math.abs(var7) > 0.01) {
         int var9 = var7 > 0.0 ? -1 : 1;
         this.handMode = (this.handMode + var9 + MODE_NAMES.length) % MODE_NAMES.length;
         BoryaPetClient.setInteractiveHandMode(this.handMode);
         class_310 var10 = this.field_22787;
         if (var10 != null && var10.field_1724 != null) {
            var10.field_1724.method_5783((class_3414)class_3417.field_15015.comp_349(), 0.25F, 1.35F);
         }

         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   private float computeNormX(double var1) {
      float var3 = this.field_22789 * 0.5F;
      float var4 = Math.max(52.0F, Math.min(this.field_22789, this.field_22790) * 0.25F);
      return class_3532.method_15363((float)((var1 - var3) / var4), -1.6F, 1.6F);
   }

   private float computeNormY(double var1) {
      float var3 = this.field_22790 * 0.49F;
      float var4 = Math.max(52.0F, Math.min(this.field_22789, this.field_22790) * 0.25F);
      return class_3532.method_15363((float)((var1 - var3) / var4), -1.6F, 1.6F);
   }

   private static int classifyZone(float var0, float var1) {
      if (!(Math.abs(var0) > 1.35F) && !(var1 < -1.3F) && !(var1 > 1.08F)) {
         if (var1 >= -1.28F && var1 <= -0.22F) {
            if (var0 <= -0.46F && var0 >= -1.3F) {
               return 2;
            }

            if (var0 >= 0.46F && var0 <= 1.3F) {
               return 3;
            }
         }

         if (var1 >= -1.22F && var1 <= -0.26F && Math.abs(var0) < 0.48F) {
            return 1;
         } else if (var1 > -0.1F && var1 <= 0.34F && Math.abs(var0) <= 0.34F) {
            return 4;
         } else if (var1 > -0.26F && var1 <= 0.54F && Math.abs(var0) <= 1.12F) {
            return var0 < 0.0F ? 5 : 6;
         } else {
            return var1 > 0.54F && var1 <= 1.05F && Math.abs(var0) <= 0.78F ? 7 : 0;
         }
      } else {
         return 0;
      }
   }

   private static String zoneLabel(int var0) {
      return switch (var0) {
         case 1 -> "Макушка";
         case 2 -> "Левое ушко";
         case 3 -> "Правое ушко";
         case 4 -> "Носик";
         case 5, 6 -> "Щёчка";
         case 7 -> "Подбородок";
         default -> null;
      };
   }

   private void updateCursorState(double var1, double var3, boolean var5) {
      float var6 = this.computeNormX(var1);
      float var7 = this.computeNormY(var3);
      int var8 = classifyZone(var6, var7);
      this.currentZone = var8;
      float var9 = 0.0F;
      float var10 = 0.0F;
      float var11 = 0.0F;
      if (this.hasLastMouse) {
         var9 = (float)(var1 - this.lastMouseX);
         var10 = (float)(var3 - this.lastMouseY);
         var11 = (float)Math.sqrt(var9 * var9 + var10 * var10);
      }

      this.lastMouseX = var1;
      this.lastMouseY = var3;
      this.hasLastMouse = true;
      boolean var12 = var5 && var8 != 0;
      BoryaPetClient.setInteractiveHandMode(this.handMode);
      BoryaPetClient.updateInteractiveInput(var6, var7, var12, var8, var12 ? var11 : 0.0F);
      if (var12 && var11 > 0.45F) {
         float var13 = Math.max(52.0F, Math.min(this.field_22789, this.field_22790) * 0.25F);
         BoryaPetClient.addRubVelocity(var9 / var13, var10 / var13, var8, this.handMode);
         float var14 = this.handMode != 1 || var8 != 2 && var8 != 3 && var8 != 7 ? 0.0014F : 0.0022F;
         this.blissLevel = Math.min(1.0F, this.blissLevel + var11 * var14);
         long var15 = class_156.method_658();
         if (var11 > 2.2F && this.particles.size() < 34) {
            int var17 = this.handMode == 1 ? 16769689 : 14264575;
            this.particles
               .add(
                  new BoryaInteractivePetScreen.UiParticle(
                     (float)var1 + ((float)(var15 % 9L) - 4.0F) * 1.4F,
                     (float)var3 - 5.0F,
                     ((float)(var15 % 7L) - 3.0F) * 7.0F,
                     -22.0F - (float)(var15 % 5L) * 4.0F,
                     var15,
                     520.0F,
                     false,
                     var17
                  )
               );
         }

         float var18 = this.handMode == 1 ? 24.0F : 32.0F;
         this.rubAccumPx += var11;
         if (this.rubAccumPx >= var18) {
            this.rubAccumPx = 0.0F;
            this.emitPetFeedback((float)var1, (float)var3, var8, false);
         }
      }
   }

   private void triggerTouchPoke(double var1, double var3) {
      float var5 = this.computeNormX(var1);
      float var6 = this.computeNormY(var3);
      int var7 = classifyZone(var5, var6);
      this.currentZone = var7;
      if (var7 != 0) {
         long var8 = class_156.method_658();
         this.pokeAnimUntilMs = var8 + 220L;
         switch (var7) {
            case 1:
               BoryaPetClient.applyTouchImpulse(2.8F, 0.0F, var5 >= 0.0F ? -1.4F : 1.4F, 3.4F);
               break;
            case 2:
               BoryaPetClient.applyTouchImpulse(0.9F, 2.5F, 3.2F, 1.4F);
               break;
            case 3:
               BoryaPetClient.applyTouchImpulse(0.9F, -2.5F, -3.2F, 1.4F);
               break;
            case 4:
               BoryaPetClient.applyTouchImpulse(-3.6F, 0.0F, var8 % 2L == 0L ? 1.8F : -1.8F, -1.8F);
               break;
            case 5:
               BoryaPetClient.applyTouchImpulse(0.4F, 3.2F, 2.2F, 0.9F);
               break;
            case 6:
               BoryaPetClient.applyTouchImpulse(0.4F, -3.2F, -2.2F, 0.9F);
               break;
            case 7:
               BoryaPetClient.applyTouchImpulse(-2.9F, 0.0F, 0.9F, -0.8F);
         }

         this.blissLevel = Math.min(1.0F, this.blissLevel + 0.09F);
         this.emitPetFeedback((float)var1, (float)var3, var7, true);
      }
   }

   private void emitPetFeedback(float var1, float var2, int var3, boolean var4) {
      long var5 = class_156.method_658();
      int var7 = var4 ? 3 : 1;

      for (int var8 = 0; var8 < var7 && this.particles.size() < 36; var8++) {
         float var9 = ((float)((var5 + var8 * 17L) % 13L) - 6.0F) * 5.0F;
         float var10 = -34.0F - (float)((var5 + var8 * 11L) % 7L) * 4.5F;
         int var11 = var3 == 4 && var4 ? 16767050 : 16742572;
         this.particles.add(new BoryaInteractivePetScreen.UiParticle(var1 + var9 * 0.12F, var2 - 8.0F, var9, var10, var5, 880.0F, true, var11));
      }

      if ((var4 || var5 - this.lastMicroFloatMs >= 2100L) && this.floatTexts.size() < 4) {
         this.lastMicroFloatMs = var5;
         String var19 = null;
         short var21 = -6496;
         if (var3 == 4 && var4) {
            var19 = BOOP_NOSE_TEXTS[(int)(Math.abs(var5) % BOOP_NOSE_TEXTS.length)];
            var21 = -10166;
         } else if (var3 == 2 || var3 == 3) {
            var19 = SCRATCH_EAR_TEXTS[(int)(Math.abs(var5) % SCRATCH_EAR_TEXTS.length)];
            var21 = -18732;
         } else if (var3 == 7) {
            var19 = CHIN_TEXTS[(int)(Math.abs(var5) % CHIN_TEXTS.length)];
            var21 = -13941;
         } else if (var3 == 1 || var3 == 5 || var3 == 6) {
            var19 = PET_CROWN_TEXTS[(int)(Math.abs(var5) % PET_CROWN_TEXTS.length)];
         }

         if (var19 != null) {
            this.floatTexts.add(new BoryaInteractivePetScreen.FloatText(var19, var1 + 6.0F, var2 - 18.0F, var5, var21));
         }
      }

      class_310 var20 = this.field_22787;
      if (var20 != null && var20.field_1687 != null) {
         class_1297 var22 = var20.field_1687.method_8469(this.boryaId);
         if (var22 != null && var22.method_5805()) {
            boolean var23 = this.blissLevel >= 0.99F;
            int var24 = var23 ? 5 : (var4 ? 2 : 1);

            for (int var12 = 0; var12 < var24; var12++) {
               double var13 = (var20.field_1687.field_9229.method_43058() - 0.5) * 0.52;
               double var15 = 1.24 + var20.field_1687.field_9229.method_43058() * 0.34;
               double var17 = (var20.field_1687.field_9229.method_43058() - 0.5) * 0.52;
               var20.field_1687
                  .method_8406(
                     var23 && var12 % 2 == 0 ? class_2398.field_11224 : class_2398.field_11201,
                     var22.method_23317() + var13,
                     var22.method_23318() + var15,
                     var22.method_23321() + var17,
                     0.0,
                     0.05,
                     0.0
                  );
            }

            if (var23) {
               this.blissLevel = 0.25F;
               if (var20.field_1724 != null) {
                  var20.field_1724.method_5783(class_3417.field_14589, 0.72F, 1.12F);
               }

               this.lastPurrMs = var5;
               return;
            }

            long var25 = var4 ? 260L : (this.handMode == 1 ? 620L : 820L);
            if (var5 - this.lastPurrMs >= var25 && var20.field_1724 != null) {
               this.lastPurrMs = var5;
               boolean var14 = var3 == 2 || var3 == 3 || var3 == 4;
               float var26 = (var14 ? 1.12F : 0.96F) + var20.field_1687.field_9229.method_43057() * 0.12F;
               class_3414 var16 = var3 == 4 && var4 ? class_3417.field_15051 : (var14 ? class_3417.field_14589 : class_3417.field_14741);
               var20.field_1724.method_5783(var16, var4 ? 0.62F : 0.52F, var26);
            }
         }
      }
   }

   public boolean method_25402(double var1, double var3, int var5) {
      this.lastMouseX = var1;
      this.lastMouseY = var3;
      this.hasLastMouse = true;
      if (var5 == 0) {
         if (this.handMode == 2) {
            this.triggerTouchPoke(var1, var3);
            return true;
         }

         this.dragging = true;
         this.updateCursorState(var1, var3, true);
         if (this.currentZone != 0) {
            BoryaPetClient.applyTouchImpulse(1.2F, 0.0F, 0.0F, 1.6F);
            this.emitPetFeedback((float)var1, (float)var3, this.currentZone, false);
         }

         return true;
      } else if (var5 == 1) {
         this.triggerTouchPoke(var1, var3);
         return true;
      } else {
         return super.method_25402(var1, var3, var5);
      }
   }

   public boolean method_25406(double var1, double var3, int var5) {
      if (var5 == 0) {
         this.dragging = false;
         this.updateCursorState(var1, var3, false);
         return true;
      } else {
         return super.method_25406(var1, var3, var5);
      }
   }

   public void method_16014(double var1, double var3) {
      this.updateCursorState(var1, var3, this.dragging);
      super.method_16014(var1, var3);
   }

   public boolean method_25403(double var1, double var3, int var5, double var6, double var8) {
      if (var5 == 0 && this.handMode != 2) {
         this.dragging = true;
         this.updateCursorState(var1, var3, true);
         return true;
      } else {
         return super.method_25403(var1, var3, var5, var6, var8);
      }
   }

   private static void drawPixelHandIcon(class_332 var0, int var1, int var2, int var3, boolean var4, boolean var5, float var6) {
      int var7 = class_3532.method_15340(Math.round(245.0F * var6), 16, 255);
      int var8 = var7 << 24 | 16776696;
      int var9 = var7 << 24 | 14209224;
      int var10 = class_3532.method_15340(Math.round(190.0F * var6), 16, 210) << 24 | 2235172;
      int var11 = !var4 && !var5 ? 0 : 2;
      int var12 = var1 - 5;
      int var13 = var2 - 4 + var11;
      if (var3 == 2 || var5) {
         var0.method_25294(var12 + 3, var13 - 2, var12 + 7, var13 + 6, var10);
         var0.method_25294(var12 + 1, var13 + 2, var12 + 9, var13 + 7, var10);
         var0.method_25294(var12 + 4, var13 - 1, var12 + 6, var13 + 4, var8);
         var0.method_25294(var12 + 2, var13 + 3, var12 + 8, var13 + 6, var8);
         var0.method_25294(var12 + 2, var13 + 5, var12 + 8, var13 + 6, var9);
      } else if (var3 == 1) {
         var0.method_25294(var12, var13 + 1, var12 + 10, var13 + 7, var10);
         var0.method_25294(var12 + 1, var13 - 1, var12 + 3, var13 + 3, var8);
         var0.method_25294(var12 + 4, var13 - 2, var12 + 6, var13 + 3, var8);
         var0.method_25294(var12 + 7, var13 - 1, var12 + 9, var13 + 3, var8);
         var0.method_25294(var12 + 1, var13 + 2, var12 + 9, var13 + 6, var8);
         var0.method_25294(var12 + 2, var13 + 5, var12 + 8, var13 + 6, var9);
      } else {
         var0.method_25294(var12 - 1, var13 + 1, var12 + 11, var13 + 6, var10);
         var0.method_25294(var12 + 1, var13, var12 + 10, var13 + 7, var10);
         var0.method_25294(var12, var13 + 2, var12 + 10, var13 + 5, var8);
         var0.method_25294(var12 + 2, var13 + 1, var12 + 9, var13 + 6, var8);
         var0.method_25294(var12 + 2, var13 + 5, var12 + 9, var13 + 6, var9);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      this.updateCursorState(var2, var3, this.dragging);
      long var5 = class_156.method_658();
      float var7 = class_3532.method_15363((float)(var5 - this.lastRenderMs) * 0.001F, 0.001F, 0.08F);
      this.lastRenderMs = var5;
      this.blissLevel = Math.max(0.0F, this.blissLevel - var7 * 0.045F);
      float var8 = class_3532.method_15363((float)(var5 - this.openMs) / 260.0F, 0.0F, 1.0F);
      boolean var9 = var5 < this.pokeAnimUntilMs;
      float var10 = (!this.dragging || this.currentZone == 0) && !var9 ? 0.0F : 1.0F;
      this.smoothedPress = class_3532.method_16439(0.24F, this.smoothedPress, var10);
      Iterator var11 = this.particles.iterator();

      while (var11.hasNext()) {
         BoryaInteractivePetScreen.UiParticle var12 = (BoryaInteractivePetScreen.UiParticle)var11.next();
         float var13 = (float)(var5 - var12.bornMs);
         if (var13 >= var12.lifeMs) {
            var11.remove();
         } else {
            float var14 = var13 / var12.lifeMs;
            float var15 = var12.x + var12.vx * var14;
            float var16 = var12.y + var12.vy * var14;
            int var17 = class_3532.method_15340(Math.round(235.0F * (1.0F - var14 * var14)), 12, 235);
            int var18 = var17 << 24 | var12.colorRgb & 16777215;
            if (var12.heart) {
               var1.method_25300(this.field_22793, "♥", Math.round(var15), Math.round(var16), var18);
            } else {
               int var19 = Math.round(var15);
               int var20 = Math.round(var16);
               var1.method_25294(var19 - 1, var20 - 1, var19 + 1, var20 + 1, var18);
            }
         }
      }

      Iterator var21 = this.floatTexts.iterator();

      while (var21.hasNext()) {
         BoryaInteractivePetScreen.FloatText var22 = (BoryaInteractivePetScreen.FloatText)var21.next();
         float var24 = (float)(var5 - var22.bornMs);
         if (var24 >= 1050.0F) {
            var21.remove();
         } else {
            float var28 = var24 / 1050.0F;
            int var32 = class_3532.method_15340(Math.round(240.0F * (1.0F - var28 * var28)), 16, 240);
            int var35 = var32 << 24 | var22.colorRgb & 16777215;
            var1.method_25300(this.field_22793, var22.text, Math.round(var22.x), Math.round(var22.y - var28 * 26.0F), var35);
         }
      }

      String var23 = zoneLabel(this.currentZone);
      if (var23 != null && var8 > 0.08F) {
         drawPixelHandIcon(var1, var2, var3, this.handMode, this.dragging, var9, var8);
         int var25 = class_3532.method_15340(Math.round(248.0F * var8), 20, 255);
         int var29 = var25 << 24 | (!this.dragging && !var9 ? -1187672 : -10166);
         var1.method_25300(this.field_22793, var23, var2, var3 + 9, var29);
      } else if (var8 > 0.08F) {
         drawPixelHandIcon(var1, var2, var3, this.handMode, false, false, var8 * 0.55F);
      }

      if (this.blissLevel > 0.02F && var8 > 0.2F) {
         byte var26 = 92;
         int var30 = (this.field_22789 - var26) / 2;
         int var33 = this.field_22790 - 32;
         int var36 = Math.round(var26 * this.blissLevel);
         int var38 = class_3532.method_15340(Math.round(140.0F * var8), 16, 150);
         int var40 = class_3532.method_15340(Math.round(230.0F * var8), 16, 235);
         var1.method_25294(var30 - 1, var33 - 1, var30 + var26 + 1, var33 + 5, var38 << 24);
         var1.method_25294(var30, var33, var30 + var36, var33 + 4, var40 << 24 | 16744115);
      }

      byte var27 = 19;
      int var31 = class_3532.method_15340(Math.round(145.0F * var8), 16, 155);
      int var34 = class_3532.method_15340(Math.round(235.0F * var8), 16, 240);
      var1.method_25294(0, this.field_22790 - var27, this.field_22789, this.field_22790, var31 << 24);
      String var37 = this.handMode == 2 ? "ЛКМ — бупнуть" : "ЛКМ + мышь — " + MODE_NAMES[this.handMode].toLowerCase();
      String var39 = "Рука: [" + MODE_NAMES[this.handMode] + "]  |  Колесо — сменить  |  " + var37 + "  |  ПКМ — коснуться  |  ESC — выйти";
      var1.method_25300(this.field_22793, var39, this.field_22789 / 2, this.field_22790 - var27 + 5, var34 << 24 | 16770760);
   }

   private static final class FloatText {
      final String text;
      float x;
      float y;
      long bornMs;
      final float lifeMs = 1050.0F;
      final int colorRgb;

      FloatText(String var1, float var2, float var3, long var4, int var6) {
         this.text = var1;
         this.x = var2;
         this.y = var3;
         this.bornMs = var4;
         this.colorRgb = var6;
      }
   }

   private static final class UiParticle {
      float x;
      float y;
      float vx;
      float vy;
      long bornMs;
      final float lifeMs;
      final boolean heart;
      final int colorRgb;

      UiParticle(float var1, float var2, float var3, float var4, long var5, float var7, boolean var8, int var9) {
         this.x = var1;
         this.y = var2;
         this.vx = var3;
         this.vy = var4;
         this.bornMs = var5;
         this.lifeMs = var7;
         this.heart = var8;
         this.colorRgb = var9;
      }
   }
}
