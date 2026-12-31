package com.boryaaddon.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.class_1109;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_364;
import net.minecraft.class_442;
import net.minecraft.class_4587;
import net.minecraft.class_7833;

public final class BoryaTitleEasterEggClient {
   private static final class_2960 BORYA_BLACK_SKIN = class_2960.method_60655("mcfriend", "textures/entity/borya2.png");
   private static final Random RNG = new Random();
   private static final int MODE_AUTO = 0;
   private static final int MODE_NIGHT = 1;
   private static final int MODE_DAY = 2;
   private static final int FUR_MAIN = -16119286;
   private static final int FUR_EDGE = -15329770;
   private static final int EAR_IN = -12245203;
   private static final int EAR_DARK = -12639958;
   private static final int PAW_CREASE = -16579837;
   private static final int BUBBLE_ACCENT = -10166;
   private static final String[] CUTE_LINES = new String[]{
      "мяу! погнали играть?",
      "я уже тут, жду тебя!",
      "мурр, щекотно!",
      "калитки проверил, честно!",
      "у тебя рыбка найдётся?",
      "привет! куда сегодня?",
      "ой, ты меня нашёл!",
      "мяу! я соскучился!",
      "тихо, я тут подглядываю",
      "нажми одиночную, погнали!"
   };
   private static final String[] MORNING_LINES = new String[]{"доброе утро! выспался?", "с добрым утром! погнали гулять!"};
   private static final String[] SLEEPY_WAKE_LINES = new String[]{
      "мм, я не сплю! погнали играть!", "зеваю чуть-чуть, но я готов!", "ой, уже ночь! погнали в шахту?", "мурр, ты тоже не спишь?"
   };
   private static final String[] HIDE_LINES = new String[]{"ой, всё, я спрятался!", "хи-хи, не поймаешь!"};
   private static final int PARTICLE_HEART = 0;
   private static final int PARTICLE_SPARKLE = 1;
   private static final int PARTICLE_ZZZ = 2;
   private static final List<BoryaTitleEasterEggClient.FloatingParticle> PARTICLES = new ArrayList<>();
   private static final List<BoryaTitleEasterEggClient.DustMote> MOTES = new ArrayList<>();
   private static int changelogBtnX;
   private static int changelogBtnY;
   private static int changelogBtnW;
   private static int changelogBtnH;
   private static int styleBtnX;
   private static int styleBtnY;
   private static int styleBtnW;
   private static int styleBtnH;
   private static long initMs = 0L;
   private static long lastFrameMs = 0L;
   private static float lastFadeAlpha = 0.0F;
   private static float peekAmount = 0.0F;
   private static float pupilOx = 0.0F;
   private static float pupilOy = 0.0F;
   private static float headTiltDeg = 0.0F;
   private static long nextBlinkMs = 0L;
   private static long blinkStartMs = -1L;
   private static boolean pendingDoubleBlink = false;
   private static long nextTwitchMs = 0L;
   private static long twitchStartMs = -1L;
   private static boolean twitchRightEar = false;
   private static long nextIdleDuckMs = 0L;
   private static long hideUntilMs = 0L;
   private static long purrUntilMs = 0L;
   private static int manualTimeMode = 0;
   private static long wakeUntilMs = 0L;
   private static long nextYawnMs = 0L;
   private static long yawnStartMs = -1L;
   private static long nextZzzMs = 0L;
   private static long quitHoverMs = 0L;
   private static long singleHoverStartMs = 0L;
   private static boolean wasSingleHovered = false;
   private static long bubbleStartMs = 0L;
   private static long bubbleUntilMs = 0L;
   private static String bubbleText = null;
   private static int lastLineIdx = -1;
   private static long rapidWindowStartMs = 0L;
   private static int rapidClicks = 0;
   private static int totalClicks = 0;
   private static String cachedSingleLabel;
   private static String cachedQuitLabel;
   private static final BoryaTitleEasterEggClient.CardLayout SHARED_CARD = new BoryaTitleEasterEggClient.CardLayout();
   private static long lastCardScanMs = -1L;
   private static int lastCardMouseX = Integer.MIN_VALUE;
   private static int lastCardMouseY = Integer.MIN_VALUE;
   private static int cachedLocalHour = -1;
   private static long lastHourCheckMs = -1L;

   private BoryaTitleEasterEggClient() {
   }

   public static void onTitleInit() {
      long var0 = class_156.method_658();
      ensureMotesInitialized();
      if (initMs <= 0L || var0 - lastFrameMs > 600L) {
         initMs = var0;
         peekAmount = 0.0F;
         PARTICLES.clear();
         bubbleText = null;
         bubbleUntilMs = 0L;
         purrUntilMs = 0L;
         hideUntilMs = 0L;
         wakeUntilMs = 0L;
         wasSingleHovered = false;
         singleHoverStartMs = 0L;
         rapidClicks = 0;
         nextBlinkMs = var0 + 2200L + RNG.nextInt(2400);
         nextTwitchMs = var0 + 3500L + RNG.nextInt(4000);
         nextIdleDuckMs = var0 + 18000L + RNG.nextInt(14000);
         nextYawnMs = var0 + 4000L + RNG.nextInt(4500);
         nextZzzMs = var0 + 1100L;
      }

      lastFrameMs = var0;
   }

   private static void ensureMotesInitialized() {
      if (MOTES.isEmpty()) {
         Random var0 = new Random(20261206L);

         for (int var1 = 0; var1 < 16; var1++) {
            BoryaTitleEasterEggClient.DustMote var2 = new BoryaTitleEasterEggClient.DustMote();
            var2.nx = var0.nextFloat();
            var2.ny = var0.nextFloat();
            var2.vx = (var0.nextFloat() - 0.5F) * 0.012F;
            var2.vy = -0.008F - var0.nextFloat() * 0.014F;
            var2.phase = var0.nextFloat() * 6.283F;
            var2.size = var1 % 4 == 0 ? 2 : 1;
            MOTES.add(var2);
         }
      }
   }

   private static boolean isSupportedLayout(int var0, int var1, float var2) {
      return var0 >= 280 && var1 >= 180 && var2 > 0.02F;
   }

   private static int getEffectiveHour() {
      if (manualTimeMode == 1) {
         return 2;
      }

      if (manualTimeMode == 2) {
         return 13;
      }

      long var0 = class_156.method_658();
      if (cachedLocalHour < 0 || var0 - lastHourCheckMs >= 10000L) {
         cachedLocalHour = LocalTime.now().getHour();
         lastHourCheckMs = var0;
      }

      return cachedLocalHour;
   }

   private static boolean isNightHour(int var0) {
      return var0 >= 23 || var0 < 5;
   }

   private static float blackAnchorX(int var0) {
      return var0 * 0.5F - 44.0F;
   }

   private static float headCenterY(float var0, long var1, boolean var3, boolean var4) {
      float var5 = (float)Math.sin(var1 * (var3 ? 0.0014 : 0.0023)) * (var3 ? 0.55F : 0.42F) * class_3532.method_15363(var0, 0.0F, 1.0F);
      float var6 = var4 ? Math.abs((float)Math.sin((var1 - singleHoverStartMs) * 0.0055)) * 1.15F * class_3532.method_15363(var0, 0.0F, 1.0F) : 0.0F;
      float var7 = class_3532.method_16439(var0, 44.5F, 24.5F);
      if (var3 && var0 > 0.5F) {
         var7 += 1.8F;
      }

      return var7 + var5 - var6;
   }

   private static boolean isHoveredCat(float var0, float var1, double var2, double var4) {
      return var2 >= var0 - 18.0 && var2 <= var0 + 18.0 && var4 >= var1 - 18.0 && var4 <= 32.0;
   }

   private static void ensureLocalizedLabels() {
      if (cachedSingleLabel == null) {
         cachedSingleLabel = class_2561.method_43471("menu.singleplayer").getString();
         cachedQuitLabel = class_2561.method_43471("menu.quit").getString();
      }
   }

   private static int classifyWidget(class_442 var0, class_339 var1) {
      ensureLocalizedLabels();
      String var2 = var1.method_25369() != null ? var1.method_25369().getString() : "";
      if (!var2.isEmpty()) {
         if (var2.equals(cachedSingleLabel)) {
            return 1;
         }

         if (var2.equals(cachedQuitLabel)) {
            return 3;
         }
      }

      int var3 = var0.field_22790 / 4 + 48;
      if (var1.method_25368() >= 180 && Math.abs(var1.method_46427() - var3) <= 6) {
         return 1;
      } else {
         return var1.method_25368() >= 80 && var1.method_25368() <= 110 && var1.method_46426() >= var0.field_22789 / 2 && var1.method_46427() >= var3 + 72
            ? 3
            : 0;
      }
   }

   private static BoryaTitleEasterEggClient.CardLayout inspectMenuCard(class_442 var0, int var1, int var2) {
      long var3 = class_156.method_658();
      if (lastCardScanMs == var3 && lastCardMouseX == var1 && lastCardMouseY == var2) {
         return SHARED_CARD;
      }

      lastCardScanMs = var3;
      lastCardMouseX = var1;
      lastCardMouseY = var2;
      BoryaTitleEasterEggClient.CardLayout var5 = SHARED_CARD;
      var5.singleHovered = false;
      var5.quitHovered = false;
      int var6 = Integer.MAX_VALUE;
      int var7 = Integer.MAX_VALUE;
      int var8 = Integer.MIN_VALUE;
      int var9 = Integer.MIN_VALUE;
      if (var0 != null) {
         int var10 = var0.field_22789 / 2 - 165;
         int var11 = var0.field_22789 / 2 + 165;

         for (class_364 var14 : var0.method_25396()) {
            if (var14 instanceof class_339 var15 && var15.field_22764) {
               int var16 = var15.method_46426();
               int var17 = var15.method_46427();
               int var18 = var15.method_25368();
               int var19 = var15.method_25364();
               if (var18 >= 16 && var19 >= 14 && var17 < var0.field_22790 - 25 && var16 >= var10 && var16 + var18 <= var11) {
                  var6 = Math.min(var6, var16);
                  var7 = Math.min(var7, var17);
                  var8 = Math.max(var8, var16 + var18);
                  var9 = Math.max(var9, var17 + var19);
                  boolean var20 = var1 >= var16 && var1 < var16 + var18 && var2 >= var17 && var2 < var17 + var19;
                  if (var20) {
                     int var21 = classifyWidget(var0, var15);
                     if (var21 == 1) {
                        var5.singleHovered = true;
                     } else if (var21 == 3) {
                        var5.quitHovered = true;
                     }
                  }
               }
            }
         }
      }

      if (var6 == Integer.MAX_VALUE) {
         int var22 = var0 != null ? var0.field_22790 / 4 + 48 : 108;
         int var24 = var0 != null ? var0.field_22789 : 400;
         var6 = var24 / 2 - 124;
         var8 = var24 / 2 + 124;
         var7 = var22;
         var9 = var22 + 104;
      }

      int var23 = Math.min(13, Math.max(4, var7 - 82));
      var5.left = var6 - 10;
      var5.top = var7 - var23;
      var5.right = var8 + 10;
      var5.bottom = var9 + 10;
      var5.pillX = var5.right - 16;
      var5.pillY = var5.top + 3;
      return var5;
   }

   private static boolean isHoveredTimePill(BoryaTitleEasterEggClient.CardLayout var0, double var1, double var3) {
      return var1 >= var0.pillX - 1 && var1 <= var0.pillX + 13 && var3 >= var0.pillY - 1 && var3 <= var0.pillY + 11;
   }

   public static void renderBehindWidgets(class_442 var0, class_332 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null && isSupportedLayout(var0.field_22789, var0.field_22790, var4)) {
         long var5 = class_156.method_658();
         float var7 = lastFrameMs > 0L ? class_3532.method_15363((float)(var5 - lastFrameMs) / 1000.0F, 0.001F, 0.05F) : 0.016F;
         ensureMotesInitialized();
         int var8 = getEffectiveHour();
         boolean var9 = isNightHour(var8);
         boolean var10 = var8 >= 5 && var8 < 11;
         boolean var11 = var8 >= 18 && var8 < 23;
         int var12;
         int var13;
         if (var9) {
            var12 = argb(1174866714, var4);
            var13 = argb(1376061460, var4);
         } else if (var10) {
            var12 = argb(672994316, var4);
            var13 = argb(906759960, var4);
         } else if (var11) {
            var12 = argb(840765706, var4);
            var13 = argb(1074400278, var4);
         } else {
            var12 = argb(571084054, var4);
            var13 = argb(872942098, var4);
         }

         var1.method_25296(0, 0, var0.field_22789, Math.min(95, var0.field_22790 / 3), var12, argb(0, var4));
         var1.method_25296(0, Math.max(0, var0.field_22790 - 95), var0.field_22789, var0.field_22790, argb(0, var4), var13);
         float var14 = ((float)var2 / var0.field_22789 - 0.5F) * -10.0F;
         float var15 = ((float)var3 / var0.field_22790 - 0.5F) * -6.0F;
         BoryaUiThemeConfig.UiTheme var16 = BoryaUiThemeConfig.getTheme();
         boolean var17 = var16 == BoryaUiThemeConfig.UiTheme.WINTER || var16 == BoryaUiThemeConfig.UiTheme.SAKURA;

         for (int var18 = 0; var18 < MOTES.size(); var18++) {
            BoryaTitleEasterEggClient.DustMote var19 = MOTES.get(var18);
            float var20 = var17 ? (float)Math.sin(var5 * 0.0014 + var19.phase) * 0.015F : var19.vx;
            float var21 = var17 ? Math.abs(var19.vy) * (var16 == BoryaUiThemeConfig.UiTheme.WINTER ? 1.55F : 1.15F) : var19.vy;
            var19.nx += var20 * var7;
            var19.ny += var21 * var7;
            if (var17) {
               if (var19.ny > 1.04F) {
                  var19.ny = -0.04F;
                  var19.nx = (var19.nx + 0.37F) % 1.0F;
               }
            } else if (var19.ny < -0.04F) {
               var19.ny = 1.04F;
               var19.nx = (var19.nx + 0.37F) % 1.0F;
            }

            if (var19.nx < -0.02F) {
               var19.nx += 1.04F;
            }

            if (var19.nx > 1.02F) {
               var19.nx -= 1.04F;
            }

            float var22 = 0.45F + 0.55F * (float)Math.sin(var5 * 0.0018 + var19.phase);
            float var23 = var22 * (var16 == BoryaUiThemeConfig.UiTheme.WINTER ? 0.65F : (var9 ? 0.36F : 0.24F)) * var4;
            int var24;
            if (var16 == BoryaUiThemeConfig.UiTheme.WINTER) {
               var24 = var18 % 3 == 0 ? -4657921 : -1;
            } else if (var16 == BoryaUiThemeConfig.UiTheme.SAKURA) {
               var24 = var18 % 2 == 0 ? -25648 : -10004;
            } else if (var16 == BoryaUiThemeConfig.UiTheme.NETHER) {
               var24 = var18 % 2 == 0 ? -30669 : -11702;
            } else if (var16 == BoryaUiThemeConfig.UiTheme.COSMOS) {
               var24 = var18 % 2 == 0 ? -3830785 : -10032385;
            } else {
               var24 = var9 ? (var18 % 3 == 0 ? -5715713 : -6512) : -8320;
            }

            int var25 = argb(var24, var23);
            int var26 = Math.round(var19.nx * var0.field_22789 + var14 * (0.6F + 0.4F * var19.size));
            int var27 = Math.round(var19.ny * var0.field_22790 + var15 * (0.6F + 0.4F * var19.size));
            int var28 = var16 == BoryaUiThemeConfig.UiTheme.WINTER ? var19.size + 1 : var19.size;
            var1.method_25294(var26, var27, var26 + var28, var27 + var28, var25);
         }

         BoryaTitleEasterEggClient.CardLayout var29 = inspectMenuCard(var0, var2, var3);
         drawMenuGlassCard(var1, var29, var5, var4, var9);
         boolean var30 = isHoveredTimePill(var29, var2, var3);
         drawTimeModePillIcon(var1, var29, var9, var30, var4);
      }
   }

   private static void drawMenuGlassCard(class_332 var0, BoryaTitleEasterEggClient.CardLayout var1, long var2, float var4, boolean var5) {
      int var6 = var1.left;
      int var7 = var1.top;
      int var8 = var1.right;
      int var9 = var1.bottom;
      var0.method_25294(var6 + 2, var7 + 2, var8 + 2, var9 + 3, argb(905969664, var4));
      int var10 = argb(var5 ? 1644694036 : 1410010388, var4);
      var0.method_25294(var6 + 2, var7, var8 - 2, var7 + 1, var10);
      var0.method_25294(var6 + 1, var7 + 1, var8 - 1, var7 + 2, var10);
      var0.method_25294(var6, var7 + 2, var8, var9 - 2, var10);
      var0.method_25294(var6 + 1, var9 - 2, var8 - 1, var9 - 1, var10);
      var0.method_25294(var6 + 2, var9 - 1, var8 - 2, var9, var10);
      BoryaUiThemeConfig.UiTheme var11 = BoryaUiThemeConfig.getTheme();
      int var12 = argb(var11 == BoryaUiThemeConfig.UiTheme.WINTER ? 1218177279 : 687865855, var4);
      int var13 = var11 == BoryaUiThemeConfig.UiTheme.CLASSIC ? 16767050 : var11.accentA;
      int var14 = withAlpha(var13, var4 * 0.45F);
      var0.method_25294(var6 + 2, var7, var8 - 2, var7 + 1, var14);
      var0.method_25294(var6 + 2, var9 - 1, var8 - 2, var9, var12);
      var0.method_25294(var6, var7 + 2, var6 + 1, var9 - 2, var12);
      var0.method_25294(var8 - 1, var7 + 2, var8, var9 - 2, var12);
      int var15 = withAlpha(var13, var4 * 0.62F);
      var0.method_25294(var6 + 1, var7 + 1, var6 + 5, var7 + 2, var15);
      var0.method_25294(var6 + 1, var7 + 2, var6 + 2, var7 + 5, var15);
      var0.method_25294(var8 - 5, var7 + 1, var8 - 1, var7 + 2, var15);
      var0.method_25294(var8 - 2, var7 + 2, var8 - 1, var7 + 5, var15);
      var0.method_25294(var6 + 1, var9 - 2, var6 + 5, var9 - 1, var15);
      var0.method_25294(var6 + 1, var9 - 5, var6 + 2, var9 - 2, var15);
      var0.method_25294(var8 - 5, var9 - 2, var8 - 1, var9 - 1, var15);
      var0.method_25294(var8 - 2, var9 - 5, var8 - 1, var9 - 2, var15);
      if (var11 == BoryaUiThemeConfig.UiTheme.WINTER) {
         BoryaButtonHoverClient.drawSnowCapStrip(var0, var6 + 4, var7 - 1, var8 - var6 - 8, var4 * 0.95F);
         int[] var16 = new int[]{16733542, 16767050, 5436061, 6740223};
         int var17 = 0;

         for (int var18 = var6 + 14; var18 < var8 - 22; var17++) {
            float var19 = 0.5F + 0.5F * (float)Math.sin(var2 * 0.0045 + var17 * 1.2);
            int var20 = var16[var17 % var16.length];
            var0.method_25294(var18 - 1, var7 + 1, var18 + 3, var7 + 4, withAlpha(var20, var4 * var19 * 0.35F));
            var0.method_25294(var18, var7 + 1, var18 + 2, var7 + 3, withAlpha(var20, var4 * var19 * 0.92F));
            var18 += 20;
         }
      }

      long var22 = var2 % 8500L;
      if (var22 < 1100L) {
         float var23 = (float)var22 / 1100.0F;
         int var24 = Math.max(16, var8 - var6 - 24);
         int var25 = var6 + 4 + Math.round(var23 * var24);
         byte var21 = 20;
         var0.method_25294(var25, var7, Math.min(var8 - 2, var25 + var21), var7 + 1, argb(-654314582, var4));
      }
   }

   private static void drawTimeModePillIcon(class_332 var0, BoryaTitleEasterEggClient.CardLayout var1, boolean var2, boolean var3, float var4) {
      int var5 = var1.pillX;
      int var6 = var1.pillY;
      int var7 = argb(var3 ? -1877467864 : 1443893784, var4);
      int var8 = argb(var3 ? -1426073526 : 1157627903, var4);
      var0.method_25294(var5, var6, var5 + 12, var6 + 10, var7);
      var0.method_25294(var5, var6, var5 + 12, var6 + 1, var8);
      var0.method_25294(var5, var6 + 9, var5 + 12, var6 + 10, var8);
      var0.method_25294(var5, var6 + 1, var5 + 1, var6 + 9, var8);
      var0.method_25294(var5 + 11, var6 + 1, var5 + 12, var6 + 9, var8);
      if (var2) {
         int var9 = argb(-5712641, var4);
         var0.method_25294(var5 + 4, var6 + 2, var5 + 8, var6 + 3, var9);
         var0.method_25294(var5 + 3, var6 + 3, var5 + 6, var6 + 7, var9);
         var0.method_25294(var5 + 4, var6 + 7, var5 + 8, var6 + 8, var9);
         var0.method_25294(var5 + 8, var6 + 3, var5 + 9, var6 + 4, argb(-4455, var4));
      } else {
         int var11 = argb(-10166, var4);
         int var10 = argb(-2646, var4);
         var0.method_25294(var5 + 4, var6 + 3, var5 + 8, var6 + 7, var11);
         var0.method_25294(var5 + 5, var6 + 4, var5 + 7, var6 + 6, var10);
         var0.method_25294(var5 + 5, var6 + 2, var5 + 7, var6 + 3, var11);
         var0.method_25294(var5 + 5, var6 + 7, var5 + 7, var6 + 8, var11);
         var0.method_25294(var5 + 3, var6 + 4, var5 + 4, var6 + 6, var11);
         var0.method_25294(var5 + 8, var6 + 4, var5 + 9, var6 + 6, var11);
      }

      if (manualTimeMode != 0) {
         var0.method_25294(var5 + 9, var6 + 7, var5 + 11, var6 + 9, argb(-10166, var4));
      }
   }

   private static void drawTimeModeTooltip(class_332 var0, BoryaTitleEasterEggClient.CardLayout var1, boolean var2, float var3) {
      class_310 var4 = class_310.method_1551();
      class_327 var5 = var4 != null ? var4.field_1772 : null;
      if (var5 != null) {
         String var6 = switch (manualTimeMode) {
            case 1 -> "Ночь (сонный Боря)";
            case 2 -> "День (режим)";
            default -> var2 ? "Время: авто (ночь)" : "Время: авто";
         };
         int var7 = var5.method_1727(var6);
         int var8 = Math.max(6, Math.min(var1.pillX + 12 - var7 - 8, var1.right - var7 - 8));
         int var9 = var1.pillY - 14;
         int var10 = argb(-657931, var3);
         if ((var10 >>> 24 & 0xFF) >= 8) {
            var0.method_25294(var8, var9, var8 + var7 + 8, var9 + 12, argb(-871362024, var3));
            var0.method_25294(var8, var9, var8 + var7 + 8, var9 + 1, argb(-1996498870, var3));
            var0.method_51433(var5, var6, var8 + 4, var9 + 2, var10, true);
         }
      }
   }

   private static void updateCatsState(class_442 var0, int var1, int var2, float var3, long var4) {
      if (initMs <= 0L) {
         onTitleInit();
      }

      float var6 = lastFrameMs > 0L ? class_3532.method_15363((float)(var4 - lastFrameMs) / 1000.0F, 0.001F, 0.05F) : 0.016F;
      lastFrameMs = var4;
      lastFadeAlpha = var3;
      BoryaTitleEasterEggClient.CardLayout var7 = inspectMenuCard(var0, var1, var2);
      int var8 = getEffectiveHour();
      boolean var9 = isNightHour(var8);
      float var10 = blackAnchorX(var0.field_22789);
      if (var7.singleHovered) {
         if (!wasSingleHovered) {
            singleHoverStartMs = var4;
         }

         wasSingleHovered = true;
      } else {
         wasSingleHovered = false;
         singleHoverStartMs = 0L;
      }

      if (var7.quitHovered) {
         quitHoverMs = var4;
      }

      boolean var11 = var4 < purrUntilMs;
      boolean var12 = var4 < hideUntilMs;
      boolean var13 = var9 && var4 >= wakeUntilMs && !var11 && !var12 && !var7.singleHovered;
      float var14 = headCenterY(peekAmount, var4, var13, var7.singleHovered);
      boolean var15 = isHoveredCat(var10, var14, var1, var2);
      if (var15 || var7.singleHovered) {
         nextIdleDuckMs = Math.max(nextIdleDuckMs, var4 + 15000L);
      }

      if (!var15 && !var11 && !var12 && !var13 && !var7.singleHovered && var3 >= 0.95F && nextIdleDuckMs > 0L && var4 >= nextIdleDuckMs) {
         hideUntilMs = var4 + 2200L;
         var12 = true;
         nextIdleDuckMs = var4 + 22000L + RNG.nextInt(14000);
      }

      float var16;
      if (var3 < 0.35F) {
         var16 = 0.0F;
      } else if (var12) {
         var16 = 0.25F;
      } else if (var11) {
         var16 = 1.12F;
      } else if (!var15 && !var7.singleHovered) {
         var16 = 1.0F;
      } else {
         var16 = 1.09F;
      }

      float var17 = 1.0F - (float)Math.exp(-9.0 * var6);
      peekAmount = class_3532.method_16439(var17, peekAmount, var16);
      float var18 = var1 - var10;
      float var19 = var2 - var14;
      float var20;
      float var21;
      if (var13 && !var15) {
         var20 = (float)Math.sin(var4 * 0.0012) * 0.4F;
         var21 = 0.85F;
      } else {
         var20 = class_3532.method_15363(var18 / 95.0F, -1.0F, 1.0F) * (var15 ? 1.0F : 1.5F);
         var21 = class_3532.method_15363(var19 / 80.0F, -0.75F, 1.0F) * 1.1F;
      }

      if (var12) {
         var20 *= 0.35F;
         var21 = 0.0F;
      }

      float var22 = 1.0F - (float)Math.exp(-15.0 * var6);
      pupilOx = class_3532.method_16439(var22, pupilOx, var20);
      pupilOy = class_3532.method_16439(var22, pupilOy, var21);
      float var23 = var12
         ? 0.0F
         : (var13 && !var15 ? -3.2F + (float)Math.sin(var4 * 0.0014) * 1.4F : class_3532.method_15363(var18 / 170.0F, -1.0F, 1.0F) * 4.5F);
      if (var11) {
         var23 += (float)Math.sin((var4 - (purrUntilMs - 1850L)) * 0.017) * 5.0F;
      }

      headTiltDeg = class_3532.method_16439(1.0F - (float)Math.exp(-11.0 * var6), headTiltDeg, var23);
      if (blinkStartMs < 0L && var4 >= nextBlinkMs) {
         blinkStartMs = var4;
         if (!pendingDoubleBlink && RNG.nextInt(5) == 0) {
            pendingDoubleBlink = true;
         }
      }

      if (blinkStartMs >= 0L && var4 - blinkStartMs > 190L) {
         blinkStartMs = -1L;
         if (pendingDoubleBlink) {
            pendingDoubleBlink = false;
            nextBlinkMs = var4 + 110L;
         } else {
            nextBlinkMs = var4 + 2800L + RNG.nextInt(3400);
         }
      }

      if (twitchStartMs < 0L && var4 >= nextTwitchMs) {
         twitchStartMs = var4;
         twitchRightEar = RNG.nextBoolean();
      }

      if (twitchStartMs >= 0L && var4 - twitchStartMs > 180L) {
         twitchStartMs = -1L;
         nextTwitchMs = var4 + 4200L + RNG.nextInt(5200);
      }

      if (var13 && peekAmount > 0.75F && !var15) {
         if (yawnStartMs < 0L && var4 >= nextYawnMs) {
            yawnStartMs = var4;
         }

         if (yawnStartMs >= 0L && var4 - yawnStartMs > 1100L) {
            yawnStartMs = -1L;
            nextYawnMs = var4 + 6800L + RNG.nextInt(5200);
         }

         if (var4 >= nextZzzMs) {
            nextZzzMs = var4 + 1450L;
            if (PARTICLES.size() < 22) {
               BoryaTitleEasterEggClient.FloatingParticle var24 = new BoryaTitleEasterEggClient.FloatingParticle();
               var24.x = var10 + 8.0F + RNG.nextFloat() * 6.0F;
               var24.y = var14 - 12.0F;
               var24.vx = 5.5F + RNG.nextFloat() * 3.5F;
               var24.vy = -10.5F - RNG.nextFloat() * 3.5F;
               var24.startMs = var4;
               var24.lifeMs = 1750L;
               var24.kind = 2;
               var24.color = -4663041;
               var24.bigZ = RNG.nextBoolean();
               PARTICLES.add(var24);
            }
         }
      } else {
         yawnStartMs = -1L;
      }

      if (!PARTICLES.isEmpty()) {
         Iterator var26 = PARTICLES.iterator();

         while (var26.hasNext()) {
            BoryaTitleEasterEggClient.FloatingParticle var25 = (BoryaTitleEasterEggClient.FloatingParticle)var26.next();
            if (var4 - var25.startMs >= var25.lifeMs) {
               var26.remove();
            } else {
               var25.x = var25.x + var25.vx * var6;
               var25.y = var25.y + var25.vy * var6;
               var25.vx *= 1.0F - 1.4F * var6;
            }
         }
      }
   }

   public static void renderBehindLogo(class_442 var0, class_332 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null && isSupportedLayout(var0.field_22789, var0.field_22790, var4)) {
         long var5 = class_156.method_658();
         updateCatsState(var0, var2, var3, var4, var5);
         int var7 = getEffectiveHour();
         boolean var8 = isNightHour(var7);
         BoryaTitleEasterEggClient.CardLayout var9 = inspectMenuCard(var0, var2, var3);
         boolean var10 = var5 < purrUntilMs;
         boolean var11 = var5 < hideUntilMs;
         boolean var12 = var8 && var5 >= wakeUntilMs && !var10 && !var11 && !var9.singleHovered;
         if (peekAmount > 0.02F) {
            float var13 = blackAnchorX(var0.field_22789);
            float var14 = headCenterY(peekAmount, var5, var12, var9.singleHovered);
            boolean var15 = isHoveredCat(var13, var14, var2, var3);
            boolean var16 = !var10 && !var12 && var5 - quitHoverMs < 350L;
            boolean var17 = var12 && !var15 && yawnStartMs >= 0L && var5 - yawnStartMs <= 1100L;
            float var18 = blinkStartMs >= 0L ? (float)Math.sin(class_3532.method_15363((float)(var5 - blinkStartMs) / 190.0F, 0.0F, 1.0F) * Math.PI) : 0.0F;
            int var19 = 0;
            int var20 = 0;
            if (twitchStartMs >= 0L) {
               int var21 = Math.round((float)Math.sin(class_3532.method_15363((float)(var5 - twitchStartMs) / 180.0F, 0.0F, 1.0F) * Math.PI) * 1.4F);
               if (twitchRightEar) {
                  var20 = var21;
               } else {
                  var19 = var21;
               }
            }

            drawSingleCatHead(
               var1, var13, var14, headTiltDeg, pupilOx, pupilOy, var15 || var9.singleHovered, var10, var16, var12 && !var15, var17, var18, var19, var20, var4
            );
         }
      }
   }

   private static void drawSingleCatHead(
      class_332 var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      float var11,
      int var12,
      int var13,
      float var14
   ) {
      class_4587 var15 = var0.method_51448();
      var15.method_22903();

      try {
         var15.method_46416(var1, var2, 0.0F);
         var15.method_22907(class_7833.field_40718.rotationDegrees(var3));
         var0.method_25294(-13, -13, 13, 12, argb(905969664, var14));
         int var16 = !var6 && !var7 ? (var9 ? 1 : 0) : -1;
         drawCatEar(var0, -12, -12 + var16 + var12, false, var14);
         drawCatEar(var0, 4, -12 + var16 + var13, true, var14);
         RenderSystem.enableBlend();
         var0.method_51422(1.0F, 1.0F, 1.0F, var14);
         var0.method_25294(-12, -12, 12, -3, argb(-16119286, var14));
         var0.method_25294(-11, -12, 11, -11, argb(-15329770, var14));
         var0.method_25293(BORYA_BLACK_SKIN, -12, -3, 24, 15, 8.0F, 11.0F, 8, 5, 64, 64);
         var0.method_25293(BORYA_BLACK_SKIN, -12, -3, 24, 15, 40.0F, 11.0F, 8, 5, 64, 64);
         var0.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
         drawCatEyes(var0, var4, var5, var6, var7, var8, var9, var10, var11, var14);
         if (var10) {
            var0.method_25294(-2, 4, 2, 7, argb(-12971492, var14));
            var0.method_25294(-1, 5, 1, 7, argb(-34150, var14));
         }

         if (BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER) {
            int var17 = argb(-2741446, var14);
            int var18 = argb(-45730, var14);
            int var19 = argb(-656641, var14);
            int var20 = argb(-3283211, var14);
            var0.method_25294(-11, -13, 11, -10, var19);
            var0.method_25294(-10, -11, 10, -10, var20);
            var0.method_25294(-8, -16, 8, -13, var17);
            var0.method_25294(-5, -18, 6, -16, var17);
            var0.method_25294(-2, -19, 4, -18, var18);
            var0.method_25294(-6, -15, -3, -13, var18);
            var0.method_25294(6, -17, 10, -14, var17);
            var0.method_25294(9, -15, 12, -12, var19);
         }
      } finally {
         var0.method_51422(1.0F, 1.0F, 1.0F, 1.0F);
         var15.method_22909();
      }
   }

   private static void drawCatEar(class_332 var0, int var1, int var2, boolean var3, float var4) {
      int var5 = argb(-16119286, var4);
      int var6 = argb(-15329770, var4);
      int var7 = argb(-12639958, var4);
      int var8 = argb(-12245203, var4);
      int var9 = var3 ? var1 + 4 : var1 + 1;
      var0.method_25294(var1 - 1, var2 - 3, var1 + 9, var2 + 1, argb(671088640, var4));
      var0.method_25294(var1, var2 - 2, var1 + 8, var2, var5);
      var0.method_25294(var1 + 1, var2 - 4, var1 + 7, var2 - 2, var5);
      var0.method_25294(var9, var2 - 5, var9 + 3, var2 - 4, var6);
      var0.method_25294(var3 ? var1 + 6 : var1 + 1, var2 - 3, var3 ? var1 + 7 : var1 + 2, var2 - 1, var6);
      var0.method_25294(var1 + 2, var2 - 2, var1 + 6, var2, var7);
      var0.method_25294(var1 + 3, var2 - 3, var1 + 5, var2 - 1, var8);
   }

   private static void drawCatEyes(
      class_332 var0, float var1, float var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7, float var8, float var9
   ) {
      drawSingleEye(var0, -9, -2, true, var1, var2, var3, var4, var5, var6, var7, var8, var9);
      drawSingleEye(var0, 3, -2, false, var1, var2, var3, var4, var5, var6, var7, var8, var9);
   }

   private static void drawSingleEye(
      class_332 var0,
      int var1,
      int var2,
      boolean var3,
      float var4,
      float var5,
      boolean var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      float var11,
      float var12
   ) {
      int var13 = argb(-16119286, var12);
      int var14 = argb(-2714, var12);
      int var15 = argb(-71401, var12);
      int var16 = argb(-668633, var12);
      int var17 = argb(-15790321, var12);
      int var18 = argb(-544, var12);
      if (var10) {
         var0.method_25294(var1, var2, var1 + 6, var2 + 6, var13);
         var0.method_25294(var1 + 1, var2 + 4, var1 + 5, var2 + 5, var16);
      } else {
         var0.method_25294(var1, var2, var1 + 6, var2 + 6, var15);
         var0.method_25294(var1, var2, var1 + 6, var2 + 2, var14);
         var0.method_25294(var1, var2 + 5, var1 + 6, var2 + 6, var16);
         int var19 = !var6 && !var7 ? 2 : 3;
         byte var20 = 4;
         float var21 = 6.0F - var19;
         int var22 = var1 + Math.round(class_3532.method_15363((6.0F - var19) * 0.5F + var4, 0.0F, var21));
         int var23 = var2 + Math.round(class_3532.method_15363(1.0F + var5, 0.0F, 2.0F));
         var0.method_25294(var22, var23, var22 + var19, var23 + var20, var17);
         var0.method_25294(var22, var23, var22 + 1, var23 + 1, var18);
         if (var7) {
            int var24 = var3 ? var1 - 1 : var1 + 5;
            var0.method_25294(var24, var2 + 6, var24 + 2, var2 + 7, argb(1728019098, var12));
         }

         if (var9) {
            var0.method_25294(var1, var2, var1 + 6, var2 + 4, var13);
            var0.method_25294(var1, var2 + 5, var1 + 6, var2 + 6, argb(-16119286, var12 * 0.35F));
         } else if (var8 && !var7) {
            if (var3) {
               var0.method_25294(var1, var2, var1 + 3, var2 + 2, var13);
               var0.method_25294(var1 + 3, var2, var1 + 5, var2 + 1, var13);
            } else {
               var0.method_25294(var1 + 3, var2, var1 + 6, var2 + 2, var13);
               var0.method_25294(var1 + 1, var2, var1 + 3, var2 + 1, var13);
            }
         }

         if (var11 > 0.04F) {
            int var25 = class_3532.method_15340(Math.round(var11 * 6.0F), 1, 6);
            var0.method_25294(var1, var2, var1 + 6, var2 + var25, var13);
            if (var25 >= 5 && var25 < 6) {
               var0.method_25294(var1 + 1, var2 + 5, var1 + 5, var2 + 6, var16);
            }
         }
      }
   }

   public static void renderInFrontOfLogo(class_442 var0, class_332 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null && isSupportedLayout(var0.field_22789, var0.field_22790, var4)) {
         long var5 = class_156.method_658();
         float var7 = blackAnchorX(var0.field_22789);
         if (peekAmount > 0.08F) {
            boolean var8 = var5 < purrUntilMs;
            float var9 = class_3532.method_15363((peekAmount - 0.08F) / 0.25F, 0.0F, 1.0F) * var4;
            int var10 = peekAmount < 0.35F ? 1 : 0;
            int var11 = var8 ? (int)(var5 / 210L & 1L) : -1;
            drawGrippingPaw(var1, Math.round(var7) - 18, 28 + var10 + (var11 == 0 ? -1 : 0), var9);
            drawGrippingPaw(var1, Math.round(var7) + 11, 28 + var10 + (var11 == 1 ? -1 : 0), var9);
         }

         if (!PARTICLES.isEmpty()) {
            for (BoryaTitleEasterEggClient.FloatingParticle var18 : PARTICLES) {
               float var20 = class_3532.method_15363((float)(var5 - var18.startMs) / (float)var18.lifeMs, 0.0F, 1.0F);
               float var22 = (var20 < 0.2F ? var20 / 0.2F : 1.0F - (var20 - 0.2F) / 0.8F) * var4;
               if (!(var22 <= 0.04F)) {
                  int var12 = Math.round(var18.x);
                  int var13 = Math.round(var18.y);
                  if (var18.kind == 0) {
                     drawMiniHeart(var1, var12, var13, var22);
                  } else if (var18.kind == 2) {
                     drawMiniZzz(var1, var12, var13, var18.bigZ, var18.color, var22);
                  } else {
                     drawMiniSparkle(var1, var12, var13, var18.color, var22);
                  }
               }
            }
         }

         if (bubbleText != null && !bubbleText.isEmpty() && var5 < bubbleUntilMs) {
            long var16 = var5 - bubbleStartMs;
            long var21 = bubbleUntilMs - var5;
            float var23 = class_3532.method_15363((float)var16 / 180.0F, 0.0F, 1.0F);
            float var24 = class_3532.method_15363((float)var21 / 420.0F, 0.0F, 1.0F);
            float var14 = Math.min(var23, var24) * var4;
            if (var14 > 0.04F) {
               drawMiniSpeechBubble(var1, var0.field_22789, var7, var14);
            }
         } else if (var5 >= bubbleUntilMs) {
            bubbleText = null;
         }

         BoryaTitleEasterEggClient.CardLayout var17 = inspectMenuCard(var0, var2, var3);
         if (isHoveredTimePill(var17, var2, var3)) {
            boolean var19 = isNightHour(getEffectiveHour());
            drawTimeModeTooltip(var1, var17, var19, var4);
         }

         drawTopCornerButtons(var0, var1, var2, var3, var5, var4);
      }
   }

   private static void drawTopCornerButtons(class_442 var0, class_332 var1, int var2, int var3, long var4, float var6) {
      changelogBtnX = 8;
      changelogBtnY = 7;
      changelogBtnW = 68;
      changelogBtnH = 16;
      styleBtnX = 80;
      styleBtnY = 7;
      styleBtnW = 88;
      styleBtnH = 16;
      WinterTrim.tabs(var1, var2, var3);
   }

   private static boolean isInRect(double var0, double var2, int var4, int var5, int var6, int var7) {
      return var6 > 0 && var7 > 0 && var0 >= var4 && var0 < var4 + var6 && var2 >= var5 && var2 < var5 + var7;
   }

   private static void drawGrippingPaw(class_332 var0, int var1, int var2, float var3) {
      if (!(var3 <= 0.04F)) {
         var0.method_25294(var1, var2 + 4, var1 + 7, var2 + 6, argb(1426063360, var3));
         int var4 = argb(-16119286, var3);
         int var5 = argb(-15329770, var3);
         int var6 = argb(-16579837, var3);
         var0.method_25294(var1 + 1, var2, var1 + 6, var2 + 1, var5);
         var0.method_25294(var1, var2 + 1, var1 + 7, var2 + 4, var4);
         var0.method_25294(var1 + 1, var2 + 4, var1 + 6, var2 + 5, var4);
         var0.method_25294(var1 + 2, var2 + 3, var1 + 3, var2 + 5, var6);
         var0.method_25294(var1 + 4, var2 + 3, var1 + 5, var2 + 5, var6);
      }
   }

   private static void drawMiniHeart(class_332 var0, int var1, int var2, float var3) {
      int var4 = argb(-38006, var3);
      int var5 = argb(-19514, var3);
      var0.method_25294(var1 - 2, var2 - 1, var1, var2 + 1, var4);
      var0.method_25294(var1 + 1, var2 - 1, var1 + 3, var2 + 1, var4);
      var0.method_25294(var1 - 1, var2, var1 + 2, var2 + 2, var4);
      var0.method_25294(var1, var2 + 2, var1 + 1, var2 + 3, var4);
      var0.method_25294(var1 - 1, var2 - 1, var1, var2, var5);
   }

   private static void drawMiniSparkle(class_332 var0, int var1, int var2, int var3, float var4) {
      int var5 = argb(var3, var4);
      int var6 = argb(-1844, var4);
      var0.method_25294(var1 - 1, var2, var1 + 2, var2 + 1, var5);
      var0.method_25294(var1, var2 - 1, var1 + 1, var2 + 2, var5);
      var0.method_25294(var1, var2, var1 + 1, var2 + 1, var6);
   }

   private static void drawMiniZzz(class_332 var0, int var1, int var2, boolean var3, int var4, float var5) {
      int var6 = argb(var4, var5);
      if (var3) {
         var0.method_25294(var1, var2, var1 + 4, var2 + 1, var6);
         var0.method_25294(var1 + 3, var2 + 1, var1 + 4, var2 + 2, var6);
         var0.method_25294(var1 + 2, var2 + 2, var1 + 3, var2 + 3, var6);
         var0.method_25294(var1 + 1, var2 + 3, var1 + 2, var2 + 4, var6);
         var0.method_25294(var1, var2 + 4, var1 + 4, var2 + 5, var6);
      } else {
         var0.method_25294(var1, var2, var1 + 3, var2 + 1, var6);
         var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var6);
         var0.method_25294(var1, var2 + 2, var1 + 3, var2 + 3, var6);
      }
   }

   private static void drawMiniSpeechBubble(class_332 var0, int var1, float var2, float var3) {
      class_310 var4 = class_310.method_1551();
      class_327 var5 = var4 != null ? var4.field_1772 : null;
      if (var5 != null) {
         int var6 = argb(-657931, var3);
         if ((var6 >>> 24 & 0xFF) >= 8) {
            int var7 = var5.method_1727(bubbleText);
            int var8 = var7 + 12;
            byte var9 = 14;
            int var10 = Math.round(var2 + 18.0F);
            int var11 = class_3532.method_15340(var10, 8, Math.max(8, var1 - var8 - 8));
            byte var12 = 7;
            int var13 = argb(-972025836, var3);
            int var14 = argb(-10166, var3);
            int var15 = withAlpha(-10166, var3 * 0.36F);
            var0.method_25294(var11, var12, var11 + var8, var12 + var9, var13);
            var0.method_25294(var11, var12, var11 + 2, var12 + var9, var14);
            var0.method_25294(var11 + 2, var12, var11 + var8, var12 + 1, var15);
            var0.method_25294(var11 + 2, var12 + var9 - 1, var11 + var8, var12 + var9, var15);
            var0.method_25294(var11 + var8 - 1, var12 + 1, var11 + var8, var12 + var9 - 1, var15);
            var0.method_51433(var5, bubbleText, var11 + 7, var12 + 3, var6, true);
         }
      }
   }

   public static boolean handleClick(class_442 var0, double var1, double var3, int var5) {
      if (var0 != null && (var5 == 0 || var5 == 1) && isSupportedLayout(var0.field_22789, var0.field_22790, lastFadeAlpha)) {
         long var6 = class_156.method_658();
         class_310 var8 = class_310.method_1551();
         if (var5 == 0 && isInRect(var1, var3, changelogBtnX, changelogBtnY, changelogBtnW, changelogBtnH)) {
            if (var8 != null && var8.method_1483() != null) {
               var8.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.12F));
            }

            if (var8 != null) {
               var8.method_1507(new ReleaseNotes(var0));
            }

            return true;
         } else if (isInRect(var1, var3, styleBtnX, styleBtnY, styleBtnW, styleBtnH)) {
            if (var5 == 1) {
               BoryaUiThemeConfig.cycleTheme();
               if (var8 != null && var8.method_1483() != null) {
                  var8.method_1483().method_4873(class_1109.method_4757(class_3417.field_26980, 1.25F, 0.55F));
               }
            } else {
               if (var8 != null && var8.method_1483() != null) {
                  var8.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.1F));
               }

               if (var8 != null) {
                  var8.method_1507(new SettingsHub(var0));
               }
            }

            return true;
         } else {
            if (var5 != 0) {
               return false;
            }

            BoryaTitleEasterEggClient.CardLayout var9 = inspectMenuCard(var0, (int)var1, (int)var3);
            if (isHoveredTimePill(var9, var1, var3)) {
               manualTimeMode = (manualTimeMode + 1) % 3;
               if (manualTimeMode == 1) {
                  wakeUntilMs = 0L;
                  yawnStartMs = var6;
                  nextZzzMs = var6 + 450L;
               }

               if (var8 != null && var8.method_1483() != null) {
                  var8.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.15F));
               }

               return true;
            } else {
               if (peekAmount < 0.12F) {
                  return false;
               }

               int var10 = getEffectiveHour();
               boolean var11 = isNightHour(var10);
               boolean var12 = var11 && var6 >= wakeUntilMs;
               float var13 = blackAnchorX(var0.field_22789);
               float var14 = headCenterY(peekAmount, var6, var12, false);
               if (!isHoveredCat(var13, var14, var1, var3)) {
                  return false;
               }

               totalClicks++;
               if (rapidWindowStartMs > 0L && var6 - rapidWindowStartMs <= 6500L) {
                  rapidClicks++;
               } else {
                  rapidWindowStartMs = var6;
                  rapidClicks = 1;
               }

               wakeUntilMs = var6 + 20000L;
               yawnStartMs = -1L;
               boolean var15 = false;
               if (rapidClicks >= 5) {
                  rapidClicks = 0;
                  var15 = true;
                  hideUntilMs = var6 + 2400L;
                  purrUntilMs = 0L;
                  bubbleText = HIDE_LINES[RNG.nextInt(HIDE_LINES.length)];
               } else {
                  purrUntilMs = var6 + 1850L;
                  if (var6 - quitHoverMs < 2500L) {
                     bubbleText = "не жми выйти, пошли в мир!";
                  } else if (var12) {
                     bubbleText = SLEEPY_WAKE_LINES[RNG.nextInt(SLEEPY_WAKE_LINES.length)];
                  } else if (var10 >= 5 && var10 < 11 && RNG.nextInt(3) == 0) {
                     bubbleText = MORNING_LINES[RNG.nextInt(MORNING_LINES.length)];
                  } else {
                     int var16 = RNG.nextInt(CUTE_LINES.length);
                     if (CUTE_LINES.length > 1 && var16 == lastLineIdx) {
                        var16 = (var16 + 1 + RNG.nextInt(CUTE_LINES.length - 1)) % CUTE_LINES.length;
                     }

                     lastLineIdx = var16;
                     bubbleText = CUTE_LINES[var16];
                  }
               }

               bubbleStartMs = var6;
               bubbleUntilMs = var6 + 3300L;
               nextIdleDuckMs = var6 + 22000L + RNG.nextInt(12000);
               spawnClickBurst(var13, var14, -10166, var6);
               if (var8 != null && var8.method_1483() != null) {
                  class_3414 var18 = var15 ? class_3417.field_15051 : (totalClicks % 3 == 1 ? class_3417.field_14741 : class_3417.field_14589);
                  float var17 = 0.96F + RNG.nextFloat() * 0.14F;
                  var8.method_1483().method_4873(class_1109.method_4757(var18, var17, 0.45F));
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static void spawnClickBurst(float var0, float var1, int var2, long var3) {
      for (int var5 = 0; var5 < 5; var5++) {
         if (PARTICLES.size() >= 22) {
            PARTICLES.remove(0);
         }

         BoryaTitleEasterEggClient.FloatingParticle var6 = new BoryaTitleEasterEggClient.FloatingParticle();
         var6.x = var0 + (RNG.nextFloat() - 0.5F) * 26.0F;
         var6.y = var1 - 5.0F + (RNG.nextFloat() - 0.5F) * 10.0F;
         var6.vx = (RNG.nextFloat() - 0.5F) * 14.0F;
         var6.vy = -12.0F - RNG.nextFloat() * 11.0F;
         var6.startMs = var3 + var5 * 45L;
         var6.lifeMs = 950L + RNG.nextInt(350);
         var6.kind = var5 % 2 == 0 ? 0 : 1;
         var6.color = var2;
         PARTICLES.add(var6);
      }
   }

   private static int argb(int var0, float var1) {
      int var2 = var0 >>> 24 & 0xFF;
      int var3 = class_3532.method_15340(Math.round(var2 * class_3532.method_15363(var1, 0.0F, 1.0F)), 0, 255);
      return var3 << 24 | var0 & 16777215;
   }

   private static int withAlpha(int var0, float var1) {
      int var2 = class_3532.method_15340(Math.round(255.0F * class_3532.method_15363(var1, 0.0F, 1.0F)), 0, 255);
      return var2 << 24 | var0 & 16777215;
   }

   private static final class CardLayout {
      int left;
      int top;
      int right;
      int bottom;
      int pillX;
      int pillY;
      boolean singleHovered;
      boolean quitHovered;
   }

   private static final class DustMote {
      float nx;
      float ny;
      float vx;
      float vy;
      float phase;
      int size;
   }

   private static final class FloatingParticle {
      float x;
      float y;
      float vx;
      float vy;
      long startMs;
      long lifeMs;
      int kind;
      int color;
      boolean bigZ;
   }
}
