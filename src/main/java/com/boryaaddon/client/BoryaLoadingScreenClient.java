package com.boryaaddon.client;

import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4587;

public final class BoryaLoadingScreenClient {
   private static final float[] STAR_NX = new float[]{
      0.06F,
      0.11F,
      0.17F,
      0.22F,
      0.27F,
      0.33F,
      0.39F,
      0.44F,
      0.49F,
      0.54F,
      0.59F,
      0.63F,
      0.68F,
      0.73F,
      0.79F,
      0.84F,
      0.89F,
      0.94F,
      0.14F,
      0.3F,
      0.52F,
      0.66F,
      0.81F,
      0.91F
   };
   private static final float[] STAR_NY = new float[]{
      0.07F,
      0.19F,
      0.05F,
      0.27F,
      0.12F,
      0.08F,
      0.23F,
      0.06F,
      0.16F,
      0.09F,
      0.28F,
      0.14F,
      0.07F,
      0.24F,
      0.11F,
      0.05F,
      0.22F,
      0.15F,
      0.34F,
      0.31F,
      0.33F,
      0.35F,
      0.29F,
      0.36F
   };
   private static final String[] GLYPH_B = new String[]{"11111", "10000", "10000", "11110", "10001", "10001", "11110"};
   private static final String[] GLYPH_O = new String[]{"01110", "10001", "10001", "10001", "10001", "10001", "01110"};
   private static final String[] GLYPH_R = new String[]{"11110", "10001", "10001", "11110", "10000", "10000", "10000"};
   private static final String[] GLYPH_YA = new String[]{"01111", "10001", "10001", "01111", "00101", "01001", "10001"};
   private static final String[][] DIGITS_3X5 = new String[][]{
      {"111", "101", "101", "101", "111"},
      {"010", "110", "010", "010", "111"},
      {"111", "001", "111", "100", "111"},
      {"111", "001", "111", "001", "111"},
      {"101", "101", "111", "001", "001"},
      {"111", "100", "111", "001", "111"},
      {"111", "100", "111", "101", "111"},
      {"111", "001", "001", "010", "010"},
      {"111", "101", "111", "101", "111"},
      {"111", "101", "111", "001", "111"}
   };
   private static final String[] PERCENT_5X5 = new String[]{"11001", "11010", "00100", "01011", "10011"};

   private BoryaLoadingScreenClient() {
   }

   public static void renderFishingScene(class_332 var0, int var1, int var2, float var3, float var4, float var5, boolean var6, long var7) {
      if (var0 != null && !(var4 <= 0.01F) && var1 > 0 && var2 > 0) {
         float var9 = class_3532.method_15363(var3, 0.0F, 1.0F);
         int var10 = Math.max(2, Math.min(var1 / 145, var2 / 84));
         int var11 = var1 / 2;
         int var12 = Math.round(var2 * 0.62F);
         class_4587 var13 = var0.method_51448();
         var13.method_22903();

         try {
            var13.method_46416(0.0F, 0.0F, 400.0F);
            drawSkyAndHorizon(var0, var1, var2, var11, var12, var10, var4, var7);
            drawLakeAndReflections(var0, var1, var2, var11, var12, var10, var4, var7);
            int var14 = var11 - 4 * var10;
            drawPier(var0, var1, var11, var12, var14, var10, var4, var7);
            drawLanternPostAndGlow(var0, var11, var12, var10, var4, var7);
            boolean var15 = var9 >= 0.48F && var9 < 0.74F;
            boolean var16 = var9 >= 0.74F && var9 < 0.9F;
            boolean var17 = var9 >= 0.9F;
            drawWoodenBucket(var0, var11 - 32 * var10, var12 - 11 * var10, var10, var17, var4);
            float var18 = var16 ? class_3532.method_15363((var9 - 0.74F) / 0.16F, 0.0F, 1.0F) : 0.0F;
            drawFishingAction(var0, var11, var12, var10, var9, var15, var16, var18, var17, var4, var7);
            drawSittingBorya(var0, var11, var12, var10, var9, var15, var16, var17, var4, var7);
            drawPixelTitleHeader(var0, var11, var2, var10, var4);
            if (var5 > 0.02F) {
               drawProgressBarAndDigits(var0, var1, var2, var11, var10, var9, var5 * var4, var7);
            }

            var0.method_51452();
         } finally {
            var0.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
            var13.method_22909();
         }
      }
   }

   private static void drawSkyAndHorizon(class_332 var0, int var1, int var2, int var3, int var4, int var5, float var6, long var7) {
      int var9 = Math.round(var4 * 0.28F);
      int var10 = Math.round(var4 * 0.62F);
      int var11 = Math.round(var4 * 0.84F);
      var0.method_25296(0, 0, var1, var9, argb(-16117980, var6), argb(-15326910, var6));
      var0.method_25296(0, var9, var1, var10, argb(-15326910, var6), argb(-13551262, var6));
      var0.method_25296(0, var10, var1, var11, argb(-13551262, var6), argb(-9089698, var6));
      var0.method_25296(0, var11, var1, var4, argb(-9089698, var6), argb(-3046837, var6));

      for (int var12 = 0; var12 < STAR_NX.length; var12++) {
         float var13 = 0.45F + 0.55F * (float)Math.sin(var7 * 0.0024 + var12 * 1.7);
         int var14 = Math.round(STAR_NX[var12] * var1);
         int var15 = Math.round(STAR_NY[var12] * var4);
         int var16 = argb(var12 % 5 == 0 ? -2872 : -2561793, var6 * (0.35F + 0.6F * var13));
         var0.method_25294(var14, var15, var14 + Math.max(1, var5 / 2), var15 + Math.max(1, var5 / 2), var16);
         if (var12 % 7 == 0 && var13 > 0.72F) {
            int var17 = argb(1895823060, var6 * var13);
            var0.method_25294(var14 - 1, var15, var14 + 2, var15 + 1, var17);
            var0.method_25294(var14, var15 - 1, var14 + 1, var15 + 2, var17);
         }
      }

      int var19 = Math.min(var1 - 14 * var5, var3 + 42 * var5);
      int var20 = Math.max(10 * var5, var4 - 40 * var5);
      var0.method_25294(var19 - 6 * var5, var20 - 6 * var5, var19 + 12 * var5, var20 + 12 * var5, argb(385872580, var6));
      var0.method_25294(var19 - 3 * var5, var20 - 3 * var5, var19 + 9 * var5, var20 + 9 * var5, argb(788523946, var6));
      var0.method_25294(var19 - 1 * var5, var20 - 1 * var5, var19 + 7 * var5, var20 + 7 * var5, argb(1442838220, var6));
      var0.method_25294(var19, var20, var19 + 6 * var5, var20 + 6 * var5, argb(-2612, var6));
      var0.method_25294(var19 + var5, var20 + var5, var19 + 2 * var5, var20 + 2 * var5, argb(-2044524, var6));
      var0.method_25294(var19 + 3 * var5, var20 + 3 * var5, var19 + 5 * var5, var20 + 5 * var5, argb(-1649507, var6));

      for (int var21 = 0; var21 < 3; var21++) {
         float var23 = ((float)var7 * (0.004F + var21 * 0.0015F) + var21 * 190.0F) % (var1 + 80 * var5) - 40 * var5;
         int var25 = Math.round(var23);
         int var26 = var4 - (30 - var21 * 6) * var5;
         int var18 = (18 + var21 * 5) * var5;
         var0.method_25294(var25, var26, var25 + var18, var26 + 3 * var5, argb(719763656, var6));
         var0.method_25294(var25 + 3 * var5, var26 - 2 * var5, var25 + var18 - 4 * var5, var26, argb(587190944, var6));
      }

      int var22 = argb(-14737352, var6);
      int var24 = argb(-15525844, var6);
      var0.method_25294(var3 + 12 * var5, var4 - 4 * var5, var1, var4, var22);
      var0.method_25294(var3 + 28 * var5, var4 - 8 * var5, var3 + 68 * var5, var4 - 4 * var5, var22);
      var0.method_25294(var3 + 38 * var5, var4 - 12 * var5, var3 + 58 * var5, var4 - 8 * var5, var22);
      if (var1 > var3 + 75 * var5) {
         var0.method_25294(var3 + 68 * var5, var4 - 10 * var5, var1, var4 - 4 * var5, var22);
      }

      drawSpruceSilhouette(var0, var3 + 46 * var5, var4 - 12 * var5, var5, var24);
      drawSpruceSilhouette(var0, var3 + 60 * var5, var4 - 7 * var5, var5, var24);
      if (var3 + 76 * var5 < var1 - 10) {
         drawSpruceSilhouette(var0, var3 + 76 * var5, var4 - 10 * var5, var5, var24);
      }
   }

   private static void drawSpruceSilhouette(class_332 var0, int var1, int var2, int var3, int var4) {
      var0.method_25294(var1 - var3, var2 - 2 * var3, var1 + var3, var2, var4);
      var0.method_25294(var1 - 4 * var3, var2 - 5 * var3, var1 + 4 * var3, var2 - 2 * var3, var4);
      var0.method_25294(var1 - 3 * var3, var2 - 9 * var3, var1 + 3 * var3, var2 - 5 * var3, var4);
      var0.method_25294(var1 - 2 * var3, var2 - 12 * var3, var1 + 2 * var3, var2 - 9 * var3, var4);
      var0.method_25294(var1 - var3, var2 - 14 * var3, var1 + var3, var2 - 12 * var3, var4);
   }

   private static void drawLakeAndReflections(class_332 var0, int var1, int var2, int var3, int var4, int var5, float var6, long var7) {
      int var9 = var4 + Math.round((var2 - var4) * 0.42F);
      var0.method_25296(0, var4, var1, var9, argb(-15388330, var6), argb(-15916739, var6));
      var0.method_25296(0, var9, var1, var2, argb(-15916739, var6), argb(-16379872, var6));
      var0.method_25294(0, var4, var1, var4 + Math.max(1, var5 / 2), argb(1256627046, var6));
      int var10 = Math.min(var1 - 10 * var5, var3 + 44 * var5);

      for (int var11 = 0; var11 < 9; var11++) {
         float var12 = (float)Math.sin(var7 * 0.0022 + var11 * 1.15) * 2.5F * var5;
         int var13 = var4 + (2 + var11 * 3) * var5;
         if (var13 >= var2 - 18) {
            break;
         }

         int var14 = Math.max(3 * var5, (14 - var11) * var5);
         int var15 = Math.round(var10 - var14 * 0.5F + var12);
         int var16 = argb(var11 % 2 == 0 ? 1124062856 : 919898718, var6 * (1.0F - var11 * 0.08F));
         var0.method_25294(var15, var13, var15 + var14, var13 + Math.max(1, var5 / 2), var16);
      }

      for (int var17 = 0; var17 < 8; var17++) {
         float var19 = ((float)var7 * 0.008F + var17 * 57.0F) % (var1 - 40) + 20.0F;
         int var21 = Math.round(var19);
         int var23 = var4 + (4 + var17 * 5 % 24) * var5;
         if (var23 < var2 - 14) {
            var0.method_25294(var21, var23, var21 + (5 + var17 % 3 * 2) * var5, var23 + Math.max(1, var5 / 2), argb(677090774, var6));
         }
      }

      for (int var18 = 0; var18 < 6; var18++) {
         float var20 = var3 + (var18 - 2.5F) * 18.0F * var5 + (float)Math.sin(var7 * 0.0013 + var18 * 2.1) * 6.0F * var5;
         float var22 = var4 - (5 + var18 % 3 * 4) * var5 + (float)Math.cos(var7 * 0.0019 + var18 * 1.6) * 2.5F * var5;
         float var24 = 0.35F + 0.65F * (float)Math.sin(var7 * 0.0038 + var18 * 1.9);
         if (!(var24 <= 0.1F)) {
            int var25 = Math.round(var20);
            int var26 = Math.round(var22);
            var0.method_25294(var25 - var5, var26 - var5, var25 + 2 * var5, var26 + 2 * var5, argb(687855690, var6 * var24));
            var0.method_25294(var25, var26, var25 + var5, var26 + var5, argb(-3160, var6 * var24));
         }
      }
   }

   private static void drawPier(class_332 var0, int var1, int var2, int var3, int var4, int var5, float var6, long var7) {
      int var9 = var3 - 4 * var5;
      int var10 = var3 - var5;
      int[] var11 = new int[]{var2 - 10 * var5, var2 - 26 * var5, var2 - 42 * var5, var2 - 58 * var5};

      for (int var15 : var11) {
         if (var15 >= -3 * var5) {
            var0.method_25294(var15, var9, var15 + 3 * var5, var3, argb(-10733028, var6));
            var0.method_25294(var15 + var5, var9, var15 + 2 * var5, var3, argb(-9418716, var6));
            var0.method_25294(var15, var3, var15 + 3 * var5, var3 + 12 * var5, argb(-14147544, var6));
            int var16 = Math.round((float)Math.sin(var7 * 0.003 + var15) * var5);
            var0.method_25294(var15 - var5 + var16, var3, var15 + 4 * var5 + var16, var3 + Math.max(1, var5 / 2), argb(1165997288, var6));
         }
      }

      var0.method_25294(0, var9, var4, var9 + var5, argb(-4552626, var6));
      var0.method_25294(0, var9 + var5, var4, var9 + 2 * var5, argb(-6525640, var6));
      var0.method_25294(0, var9 + 2 * var5, var4, var10, argb(-9549790, var6));

      for (int var17 = var4 - 7 * var5; var17 > 0; var17 -= 7 * var5) {
         var0.method_25294(var17, var9, var17 + Math.max(1, var5 / 2), var10, argb(-11324651, var6));
      }
   }

   private static void drawLanternPostAndGlow(class_332 var0, int var1, int var2, int var3, float var4, long var5) {
      int var7 = var1 - 28 * var3;
      int var8 = var2 - 4 * var3;
      int var9 = var2 - 29 * var3;
      var0.method_25294(var7, var9, var7 + 2 * var3, var8, argb(-8761562, var4));
      var0.method_25294(var7 + var3, var9, var7 + 2 * var3, var8, argb(-10601701, var4));
      var0.method_25294(var7, var9, var7 + 9 * var3, var9 + 2 * var3, argb(-7578320, var4));
      var0.method_25294(var7 + 2 * var3, var9 + 2 * var3, var7 + 4 * var3, var9 + 4 * var3, argb(-9813218, var4));
      int var10 = Math.round((float)Math.sin(var5 * 0.0018) * (var3 * 0.45F));
      int var11 = var7 + 7 * var3 + var10;
      int var12 = var9 + 4 * var3;
      var0.method_25294(var7 + 8 * var3, var9 + 2 * var3, var7 + 8 * var3 + Math.max(1, var3 / 2), var12, argb(-12432807, var4));
      float var13 = 0.85F + 0.15F * (float)Math.sin(var5 * 0.0045);
      var0.method_25294(var11 - 11 * var3, var12 - 8 * var3, var11 + 14 * var3, var12 + 17 * var3, argb(385857592, var4 * var13));
      var0.method_25294(var11 - 6 * var3, var12 - 4 * var3, var11 + 9 * var3, var12 + 12 * var3, argb(687852621, var4 * var13));
      var0.method_25294(var11 - 2 * var3, var12 - var3, var11 + 5 * var3, var12 + 8 * var3, argb(1191175802, var4 * var13));
      var0.method_25294(var11, var12, var11 + 3 * var3, var12 + var3, argb(-13814979, var4));
      var0.method_25294(var11, var12 + var3, var11 + 3 * var3, var12 + 5 * var3, argb(-12480, var4));
      var0.method_25294(var11 + var3, var12 + 2 * var3, var11 + 2 * var3, var12 + 4 * var3, argb(-1844, var4));
      var0.method_25294(var11, var12 + 5 * var3, var11 + 3 * var3, var12 + 6 * var3, argb(-13814979, var4));
   }

   private static void drawWoodenBucket(class_332 var0, int var1, int var2, int var3, boolean var4, float var5) {
      int var6 = 6 * var3;
      int var7 = 7 * var3;
      if (var4) {
         var0.method_25294(var1 + var3, var2 - 3 * var3, var1 + 4 * var3, var2, argb(-2074056, var5));
         var0.method_25294(var1 + 2 * var3, var2 - 4 * var3, var1 + 5 * var3, var2 - 2 * var3, argb(-881045, var5));
         var0.method_25294(var1 + 4 * var3, var2 - 5 * var3, var1 + 6 * var3, var2 - 3 * var3, argb(-4046297, var5));
      }

      var0.method_25294(var1, var2, var1 + var6, var2 + var3, argb(-14412276, var5));
      var0.method_25294(var1, var2 + var3, var1 + var6, var2 + var7, argb(-8564698, var5));
      var0.method_25294(var1 + var3, var2 + var3, var1 + 3 * var3, var2 + var7, argb(-7052751, var5));
      var0.method_25294(var1 + var6 - var3, var2 + var3, var1 + var6, var2 + var7, argb(-10864873, var5));
      var0.method_25294(var1, var2 + 2 * var3, var1 + var6, var2 + 3 * var3, argb(-7563608, var5));
      var0.method_25294(var1, var2 + 5 * var3, var1 + var6, var2 + 6 * var3, argb(-9011054, var5));
   }

   private static void drawFishingAction(
      class_332 var0, int var1, int var2, int var3, float var4, boolean var5, boolean var6, float var7, boolean var8, float var9, long var10
   ) {
      float var12 = var6 ? (float)Math.sin(var7 * Math.PI) * 9.0F : (var8 ? 2.0F : 0.0F);
      int var13 = var1 + Math.round((18.0F - (var6 ? 4.0F * (float)Math.sin(var7 * Math.PI) : 0.0F)) * var3);
      int var14 = var2 - Math.round((31.0F + var12) * var3);
      int var15 = var1 + 19 * var3;
      float var16 = (float)Math.sin(var10 * 0.0042) * 0.65F * var3;
      if (var5) {
         var16 += (float)Math.abs(Math.sin(var10 * 0.022)) * 1.9F * var3;
      }

      int var17 = var2 + Math.round(var16);
      if (var4 < 0.76F) {
         float var18 = class_3532.method_15363(var4 / 0.5F, 0.0F, 1.0F);
         int var19 = Math.round(class_3532.method_16439(var18, var1 + 48 * var3, var15 + 4 * var3));
         int var20 = var2 + Math.round((5.5F - var18 * 2.5F) * var3 + (float)Math.sin(var10 * 0.008) * var3);
         int var21 = argb(-2012999134, var9);
         var0.method_25294(var19, var20, var19 + 5 * var3, var20 + 2 * var3, var21);
         var0.method_25294(var19 + 5 * var3, var20 - var3, var19 + 7 * var3, var20 + 3 * var3, var21);
      }

      if (!var6 && !var8) {
         for (int var29 = 0; var29 < 2; var29++) {
            float var31 = ((float)var10 * 9.0E-4F + var29 * 0.5F) % 1.0F;
            int var33 = Math.round((2.0F + var31 * (var5 ? 9.0F : 6.0F)) * var3);
            float var36 = (1.0F - var31) * (var5 ? 0.65F : 0.4F) * var9;
            var0.method_25294(var15 - var33, var2 + var3, var15 + var33, var2 + var3 + Math.max(1, var3 / 2), argb(-6499073, var36));
         }
      }

      int var30 = var15 + var3 / 2;
      int var32 = !var6 && !var8 ? var17 : var14 + 12 * var3;
      drawPixelLine(var0, var13, var14, var30, var32, var3, argb(-1193481995, var9));
      if (!var6 && !var8) {
         var0.method_25294(var15, var17 - var3, var15 + 2 * var3, var17 + var3, argb(-2543568, var9));
         var0.method_25294(var15, var17 + var3, var15 + 2 * var3, var17 + 2 * var3, argb(-657931, var9));
         if (var5) {
            for (int var34 = 0; var34 < 3; var34++) {
               float var37 = ((float)var10 * 0.005F + var34 * 0.33F) % 1.0F;
               int var22 = var15 + (var34 - 1) * 3 * var3;
               int var23 = var2 - Math.round((float)Math.sin(var37 * Math.PI) * 4.5F * var3);
               var0.method_25294(var22, var23, var22 + var3, var23 + var3, argb(-859904769, var9 * (1.0F - var37)));
            }
         }
      }

      if (var6) {
         int var35 = var1 - 29 * var3;
         int var38 = var2 - 12 * var3;
         int var39 = Math.round(class_3532.method_16439(var7, var15, var35));
         int var40 = Math.round(class_3532.method_16439(var7, var2, var38) - (float)Math.sin(var7 * Math.PI) * 26.0F * var3);
         if (var7 < 0.65F) {
            float var24 = var7 / 0.65F;
            float var25 = (1.0F - var24) * var9;

            for (int var26 = -2; var26 <= 2; var26++) {
               int var27 = var15 + var26 * 2 * var3 + Math.round(var26 * var24 * 4.0F * var3);
               int var28 = var2 - Math.round((float)Math.sin(var24 * Math.PI) * (9.0F - Math.abs(var26) * 2.0F) * var3);
               var0.method_25294(var27, var28, var27 + var3, var28 + var3, argb(-2690817, var25));
            }
         }

         var0.method_25294(var39 - 3 * var3, var40 - var3, var39 + 3 * var3, var40 + var3, argb(-2073798, var9));
         var0.method_25294(var39 - 2 * var3, var40, var39 + 2 * var3, var40 + var3, argb(-877962, var9));
         var0.method_25294(var39 + 3 * var3, var40 - 2 * var3, var39 + 5 * var3, var40 + 2 * var3, argb(-3915225, var9));
         var0.method_25294(var39 - 2 * var3, var40 - var3, var39 - var3, var40, argb(-15722464, var9));
         drawMiniSparkle(var0, var39 + 2 * var3, var40 - 3 * var3, -10166, var9);
         drawMiniSparkle(var0, var39 - 4 * var3, var40 + 2 * var3, -2714, var9 * 0.85F);
      }
   }

   private static void drawSittingBorya(
      class_332 var0, int var1, int var2, int var3, float var4, boolean var5, boolean var6, boolean var7, float var8, long var9
   ) {
      int var11 = Math.round((float)Math.sin(var9 * (var7 ? 0.008 : 0.0028)) * var3);
      int var12 = argb(-16119286, var8);
      int var13 = argb(-15263977, var8);
      int var14 = argb(-12245203, var8);
      var0.method_25294(var1 - 21 * var3, var2 - 6 * var3, var1 - 16 * var3, var2 - 4 * var3, var12);
      var0.method_25294(var1 - 22 * var3, var2 - 9 * var3 + var11, var1 - 19 * var3, var2 - 6 * var3, var12);
      var0.method_25294(var1 - 23 * var3, var2 - 11 * var3 + var11, var1 - 21 * var3, var2 - 9 * var3 + var11, var13);
      int var15 = Math.round((float)Math.sin(var9 * 0.0032) * var3);
      var0.method_25294(var1 - 8 * var3, var2 - 3 * var3, var1 - 6 * var3, var2 + 2 * var3 + var15, var12);
      var0.method_25294(var1 - 6 * var3, var2 - 3 * var3, var1 - 4 * var3, var2 + 2 * var3 - var15, argb(-15592942, var8));
      int var16 = var7 ? Math.round(Math.abs((float)Math.sin(var9 * 0.008)) * var3) : 0;
      int var17 = var1 - 16 * var3;
      int var18 = var2 - 15 * var3 - var16;
      var0.method_25294(var17, var18, var17 + 9 * var3, var2 - 4 * var3, var12);
      var0.method_25294(var17 + var3, var18, var17 + 3 * var3, var2 - 5 * var3, var13);
      var0.method_25294(var17 + var3, var18 + var3, var17 + 9 * var3, var18 + 2 * var3, argb(-2872276, var8));
      var0.method_25294(var17 + 7 * var3, var18 + 2 * var3, var17 + 9 * var3, var18 + 3 * var3, argb(-10166, var8));
      int var19 = var1 - 17 * var3;
      int var20 = var18 - 10 * var3 + (var5 ? var3 : 0);
      int var21 = !var5 && !var6 && !var7 ? 0 : -var3;
      var0.method_25294(var19, var20 - 2 * var3 + var21, var19 + 3 * var3, var20, var12);
      var0.method_25294(var19 + var3, var20 - 3 * var3 + var21, var19 + 2 * var3, var20 - 2 * var3 + var21, var13);
      var0.method_25294(var19 + var3, var20 - 2 * var3 + var21, var19 + 2 * var3, var20, var14);
      var0.method_25294(var19 + 7 * var3, var20 - 2 * var3 + var21, var19 + 10 * var3, var20, var12);
      var0.method_25294(var19 + 8 * var3, var20 - 3 * var3 + var21, var19 + 9 * var3, var20 - 2 * var3 + var21, var13);
      var0.method_25294(var19 + 8 * var3, var20 - 2 * var3 + var21, var19 + 9 * var3, var20, var14);
      var0.method_25294(var19, var20, var19 + 10 * var3, var20 + 10 * var3, var12);
      var0.method_25294(var19, var20, var19 + 10 * var3, var20 + var3, var13);
      var0.method_25294(var19 + 7 * var3, var20 + 7 * var3, var19 + 9 * var3, var20 + 8 * var3, var14);
      long var22 = var9 % 3800L;
      boolean var24 = !var7 && !var6 && var22 > 3620L;
      int var25 = argb(-2714, var8);
      int var26 = argb(-71401, var8);
      int var27 = argb(-15790321, var8);
      int var28 = argb(-544, var8);
      int var29 = var19 + 3 * var3;
      int var30 = var19 + 7 * var3;
      int var31 = var20 + 4 * var3;
      if (var6 || var7) {
         var0.method_25294(var29, var31, var29 + 2 * var3, var31 + var3, var25);
         var0.method_25294(var29 - Math.max(1, var3 / 2), var31 + var3, var29 + 2 * var3, var31 + 2 * var3, var26);
         var0.method_25294(var30, var31, var30 + 2 * var3, var31 + var3, var25);
         var0.method_25294(var30, var31 + var3, var30 + 2 * var3 + Math.max(1, var3 / 2), var31 + 2 * var3, var26);
      } else if (!var24) {
         var0.method_25294(var29, var31, var29 + 2 * var3, var31 + 2 * var3, var26);
         var0.method_25294(var30, var31, var30 + 2 * var3, var31 + 2 * var3, var26);
         int var32 = var3;
         int var33 = var5 ? 0 : Math.max(1, var3 / 2);
         var0.method_25294(var29 + var32, var31 + var33, var29 + var32 + var3, var31 + 2 * var3, var27);
         var0.method_25294(var30 + var32, var31 + var33, var30 + var32 + var3, var31 + 2 * var3, var27);
         var0.method_25294(var29 + var32, var31, var29 + var32 + Math.max(1, var3 / 2), var31 + Math.max(1, var3 / 2), var28);
         var0.method_25294(var30 + var32, var31, var30 + var32 + Math.max(1, var3 / 2), var31 + Math.max(1, var3 / 2), var28);
      }

      if (var7) {
         int var38 = Math.round((float)Math.sin(var9 * 0.005) * 2.0F * var3);
         drawMiniHeartPixel(var0, var1 - 12 * var3, var20 - 8 * var3 + var38, var3, var8);
      }

      float var39 = var6 ? class_3532.method_15363((var4 - 0.74F) / 0.16F, 0.0F, 1.0F) : 0.0F;
      float var40 = var6 ? (float)Math.sin(var39 * Math.PI) * 9.0F : (var7 ? 2.0F : 0.0F);
      int var34 = var1 - 7 * var3;
      int var35 = var2 - 12 * var3 - (var6 ? 2 * var3 : 0);
      var0.method_25294(var17 + 7 * var3, var18 + 2 * var3, var34 + 2 * var3, var35 + 2 * var3, var13);
      int var36 = var1 + Math.round((18.0F - (var6 ? 4.0F * (float)Math.sin(var39 * Math.PI) : 0.0F)) * var3);
      int var37 = var2 - Math.round((31.0F + var40) * var3);
      drawPixelLine(var0, var34 + var3, var35 + var3, var36, var37, var3, argb(-6658509, var8));
      drawPixelLine(var0, var34 + var3, var35, var36 - var3, var37 - var3, Math.max(1, var3 / 2), argb(-4026798, var8));
   }

   private static void drawPixelTitleHeader(class_332 var0, int var1, int var2, int var3, float var4) {
      int var5 = Math.max(2, var3);
      int var6 = Math.max(10, Math.round(var2 * 0.13F));
      String[][] var7 = new String[][]{GLYPH_B, GLYPH_O, GLYPH_R, GLYPH_YA};
      int var8 = 5 * var5;
      int var9 = 2 * var5;
      int var10 = var7.length * var8 + (var7.length - 1) * var9;
      int var11 = var1 - var10 / 2;
      int var12 = argb(1711276032, var4);
      int var13 = argb(-3124, var4);
      int var14 = argb(-1, var4 * 0.9F);

      for (int var15 = 0; var15 < var7.length; var15++) {
         String[] var16 = var7[var15];
         int var17 = var11 + var15 * (var8 + var9);

         for (int var18 = 0; var18 < var16.length; var18++) {
            String var19 = var16[var18];

            for (int var20 = 0; var20 < var19.length(); var20++) {
               if (var19.charAt(var20) == '1') {
                  int var21 = var17 + var20 * var5;
                  int var22 = var6 + var18 * var5;
                  var0.method_25294(var21 + var5 / 2, var22 + var5 / 2, var21 + var5 + var5 / 2, var22 + var5 + var5 / 2, var12);
                  var0.method_25294(var21, var22, var21 + var5, var22 + var5, var18 <= 1 ? var14 : var13);
               }
            }
         }
      }

      int var23 = var6 + 7 * var5 + 4 * Math.max(1, var5 / 2);
      int var24 = var10 / 2 + 8;
      var0.method_25294(var1 - var24, var23, var1 - 5, var23 + 1, argb(1728043082, var4));
      var0.method_25294(var1 + 5, var23, var1 + var24, var23 + 1, argb(1728043082, var4));
      int var25 = argb(-855648182, var4);
      var0.method_25294(var1 - 1, var23, var1 + 2, var23 + 2, var25);
      var0.method_25294(var1 - 3, var23 - 2, var1 - 2, var23 - 1, var25);
      var0.method_25294(var1, var23 - 2, var1 + 1, var23 - 1, var25);
      var0.method_25294(var1 + 2, var23 - 2, var1 + 3, var23 - 1, var25);
   }

   private static void drawProgressBarAndDigits(class_332 var0, int var1, int var2, int var3, int var4, float var5, float var6, long var7) {
      int var9 = Math.min(var1 - 40, Math.max(160, 96 * var4));
      int var10 = Math.max(8, var4 * 2 + 2);
      int var11 = var3 - var9 / 2;
      int var12 = Math.min(var2 - 24, Math.round(var2 * 0.86F));
      int var13 = var11 + var9;
      int var14 = var12 + var10;
      var0.method_25294(var11 + 1, var12 + 2, var13 + 1, var14 + 2, argb(1711276032, var6));
      var0.method_25294(var11, var12, var13, var14, argb(-1073148646, var6));
      int var15 = argb(-1459627958, var6);
      var0.method_25294(var11, var12, var13, var12 + 1, var15);
      var0.method_25294(var11, var14 - 1, var13, var14, var15);
      var0.method_25294(var11, var12, var11 + 1, var14, var15);
      var0.method_25294(var13 - 1, var12, var13, var14, var15);
      int var16 = var9 - 4;
      int var17 = Math.round(var16 * class_3532.method_15363(var5, 0.0F, 1.0F));
      if (var17 > 0) {
         int var18 = var11 + 2;
         int var19 = var18 + var17;
         var0.method_25296(var18, var12 + 2, var19, var14 - 2, argb(-6556, var6), argb(-2517990, var6));
         var0.method_25294(var18, var12 + 2, var19, var12 + 3, argb(-855639860, var6));
         int var20 = Math.round((float)Math.sin(var7 * 0.012) * 0.8F);
         int var21 = Math.min(var13 - 7, var19);
         int var22 = (var12 + var14) / 2 + var20;
         var0.method_25294(var21 - 3, var22 - 1, var21 + 2, var22 + 2, argb(-34230, var6));
         var0.method_25294(var21 - 5, var22 - 2, var21 - 3, var22 + 3, argb(-2076117, var6));
         var0.method_25294(var21, var22 - 1, var21 + 1, var22, argb(-16117990, var6));
      }

      int var32 = class_3532.method_15340(Math.round(var5 * 100.0F), 0, 100);
      String var33 = Integer.toString(var32);
      int var34 = Math.max(1, var4 / 2 + 1);
      int var35 = 3 * var34;
      int var36 = 5 * var34;
      int var23 = var34;
      int var24 = var33.length() * (var35 + var23) + var36;
      int var25 = var3 - var24 / 2;
      int var26 = var14 + 5;
      int var27 = argb(-4424, var6);
      int var28 = argb(1996488704, var6);
      int var29 = var25;

      for (int var30 = 0; var30 < var33.length(); var30++) {
         int var31 = var33.charAt(var30) - '0';
         if (var31 >= 0 && var31 <= 9) {
            drawBitmap(var0, DIGITS_3X5[var31], var29, var26, var34, var27, var28);
         }

         var29 += var35 + var23;
      }

      drawBitmap(var0, PERCENT_5X5, var29, var26, var34, argb(-855648182, var6), var28);
   }

   private static void drawBitmap(class_332 var0, String[] var1, int var2, int var3, int var4, int var5, int var6) {
      for (int var7 = 0; var7 < var1.length; var7++) {
         String var8 = var1[var7];

         for (int var9 = 0; var9 < var8.length(); var9++) {
            if (var8.charAt(var9) == '1') {
               int var10 = var2 + var9 * var4;
               int var11 = var3 + var7 * var4;
               var0.method_25294(var10 + 1, var11 + 1, var10 + var4 + 1, var11 + var4 + 1, var6);
               var0.method_25294(var10, var11, var10 + var4, var11 + var4, var5);
            }
         }
      }
   }

   private static void drawPixelLine(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      int var7 = Math.max(1, Math.max(Math.abs(var3 - var1), Math.abs(var4 - var2)) / Math.max(1, var5));

      for (int var8 = 0; var8 <= var7; var8++) {
         float var9 = (float)var8 / var7;
         int var10 = Math.round(class_3532.method_16439(var9, var1, var3));
         int var11 = Math.round(class_3532.method_16439(var9, var2, var4));
         var0.method_25294(var10, var11, var10 + var5, var11 + var5, var6);
      }
   }

   private static void drawMiniHeartPixel(class_332 var0, int var1, int var2, int var3, float var4) {
      int var5 = argb(-38006, var4);
      int var6 = argb(-18229, var4);
      var0.method_25294(var1 - 2 * var3, var2 - var3, var1, var2 + var3, var5);
      var0.method_25294(var1 + var3, var2 - var3, var1 + 3 * var3, var2 + var3, var5);
      var0.method_25294(var1 - var3, var2, var1 + 2 * var3, var2 + 2 * var3, var5);
      var0.method_25294(var1, var2 + 2 * var3, var1 + var3, var2 + 3 * var3, var5);
      var0.method_25294(var1 - var3, var2 - var3, var1, var2, var6);
   }

   private static void drawMiniSparkle(class_332 var0, int var1, int var2, int var3, float var4) {
      int var5 = argb(var3, var4);
      int var6 = argb(-1844, var4);
      var0.method_25294(var1 - 2, var2, var1 + 3, var2 + 1, var5);
      var0.method_25294(var1, var2 - 2, var1 + 1, var2 + 3, var5);
      var0.method_25294(var1, var2, var1 + 1, var2 + 1, var6);
   }

   private static int argb(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = class_3532.method_15340(Math.round(var2 * class_3532.method_15363(var1, 0.0F, 1.0F)), 0, 255);
      return var3 << 24 | var0 & 16777215;
   }
}
