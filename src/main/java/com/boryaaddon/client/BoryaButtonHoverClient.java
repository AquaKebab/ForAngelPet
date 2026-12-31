package com.boryaaddon.client;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_156;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_3532;
import net.minecraft.class_357;
import net.minecraft.class_4264;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_7077;

public final class BoryaButtonHoverClient {
   private static final int[] PALETTE = new int[]{16767050, 6088447, 16741560, 5436061, 12090623, 16750159, 6727935, 14087510};
   private static final Map<class_339, BoryaButtonHoverClient.HoverAnim> ANIMS = new IdentityHashMap<>();
   private static WeakReference<class_437> lastScreenRef = new WeakReference<>(null);

   private BoryaButtonHoverClient() {
   }

   public static void renderGlobalHover(class_339 var0, class_332 var1, int var2, int var3, float var4) {
      if (WinterTrim.widgetDecor()) {
         if (var0 != null && var1 != null && var0.field_22764 && !(var4 <= 0.04F)) {
            if (!(var0 instanceof class_7077)) {
               if (var0 instanceof class_4264 || var0 instanceof class_357) {
                  int var5 = var0.method_25368();
                  int var6 = var0.method_25364();
                  if (var5 >= 18 && var6 >= 14 && var6 <= 48) {
                     class_310 var7 = class_310.method_1551();
                     class_437 var8 = var7 != null ? var7.field_1755 : null;
                     if (var8 != lastScreenRef.get()) {
                        lastScreenRef = new WeakReference<>(var8);
                        ANIMS.clear();
                     }

                     if (!(var8 instanceof class_465) || var5 > 24 || var6 > 24) {
                        BoryaUiThemeConfig.UiTheme var9 = BoryaUiThemeConfig.getTheme();
                        if (var9 != BoryaUiThemeConfig.UiTheme.CLASSIC) {
                           renderThemeWidgetDecor(var0, var1, var5, var6, var4, var9);
                        }

                        boolean var10 = var0.method_49606();
                        BoryaButtonHoverClient.HoverAnim var11 = ANIMS.get(var0);
                        if (var10 || var11 != null && !(var11.blend <= 0.02F)) {
                           if (ANIMS.size() > 128) {
                              ANIMS.clear();
                           }

                           long var12 = class_156.method_658();
                           if (var11 == null) {
                              var11 = new BoryaButtonHoverClient.HoverAnim();
                              ANIMS.put(var0, var11);
                           }

                           float var14 = var11.lastMs > 0L ? class_3532.method_15363((float)(var12 - var11.lastMs) / 1000.0F, 0.001F, 0.05F) : 0.016F;
                           var11.lastMs = var12;
                           if (var10 && !var11.wasHovered && var0.field_22763) {
                              var11.sheenStartMs = var12;
                           }

                           var11.wasHovered = var10;
                           float var15 = var10 && var0.field_22763 ? 1.0F : (var10 ? 0.3F : 0.0F);
                           var11.blend = class_3532.method_16439(1.0F - (float)Math.exp(-15.0 * var14), var11.blend, var15);
                           if (!(var11.blend <= 0.02F)) {
                              String var16 = var0.method_25369() != null ? var0.method_25369().getString() : "";
                              if (!var16.equals(var11.cachedMsg) || var5 != var11.cachedWidth) {
                                 var11.cachedMsg = var16;
                                 var11.cachedWidth = var5;
                                 var11.cachedColors = pickAccentColors(var0, var16.toLowerCase(Locale.ROOT));
                                 class_327 var17 = var7 != null ? var7.field_1772 : null;
                                 var11.cachedFitsChevrons = var17 != null && var17.method_1727(var16) <= var5 - 26;
                              }

                              long var37 = var11.cachedColors;
                              int var19 = (int)(var37 >>> 32);
                              int var20 = (int)var37;
                              if (var9 != BoryaUiThemeConfig.UiTheme.CLASSIC) {
                                 var19 = var9.accentA;
                                 var20 = var9.accentB;
                              }

                              int var21 = var0.method_46426();
                              int var22 = var0.method_46427();
                              float var23 = var11.blend * class_3532.method_15363(var4, 0.0F, 1.0F);
                              int var24 = var22 + var6 / 2;
                              int var25 = var21 + var5 / 2;
                              int var26 = withAlpha(var19, var23 * 0.11F);
                              int var27 = withAlpha(var20, var23 * 0.11F);
                              var1.method_25294(var21 + 1, var22 + 1, var25, var22 + var6 - 1, var26);
                              var1.method_25294(var25, var22 + 1, var21 + var5 - 1, var22 + var6 - 1, var27);
                              int var28 = Math.max(2, Math.round(var6 * 0.5F * var11.blend));
                              var1.method_25294(var21, var24 - var28, var21 + 2, var24 + var28, withAlpha(var19, var23 * 0.94F));
                              var1.method_25294(var21 + var5 - 2, var24 - var28, var21 + var5, var24 + var28, withAlpha(var20, var23 * 0.94F));
                              int var29 = Math.max(2, var5 - 4);
                              byte var30 = 6;

                              for (int var31 = 0; var31 < var30; var31++) {
                                 int var32 = var21 + 2 + var31 * var29 / var30;
                                 int var33 = var21 + 2 + (var31 + 1) * var29 / var30;
                                 if (var33 > var32) {
                                    float var34 = (var31 + 0.5F) / var30;
                                    int var35 = withAlpha(lerpRgb(var19, var20, var34), var23 * 0.72F);
                                    var1.method_25294(var32, var22, var33, var22 + 1, var35);
                                    var1.method_25294(var32, var22 + var6 - 1, var33, var22 + var6, var35);
                                 }
                              }

                              if (var11.sheenStartMs > 0L) {
                                 long var38 = var12 - var11.sheenStartMs;
                                 if (var38 >= 0L && var38 < 380L) {
                                    float var40 = (float)var38 / 380.0F;
                                    int var41 = var21 + 1 + Math.round(var40 * Math.max(4, var5 - 16));
                                    int var42 = Math.min(var21 + var5 - 1, var41 + 14);
                                    float var36 = (1.0F - Math.abs(var40 * 2.0F - 1.0F)) * 0.2F * class_3532.method_15363(var4, 0.0F, 1.0F);
                                    var1.method_25294(var41, var22 + 1, var42, var22 + var6 - 1, withAlpha(16775388, var36));
                                 }
                              }

                              if (var0 instanceof class_4264 && var0.field_22763 && var5 >= 110 && var11.cachedFitsChevrons) {
                                 int var39 = Math.round(var11.blend * 2.0F);
                                 drawTinyChevron(var1, var21 + 6 + var39, var24, true, withAlpha(var19, var23 * 0.9F));
                                 drawTinyChevron(var1, var21 + var5 - 9 - var39, var24, false, withAlpha(var20, var23 * 0.9F));
                              }
                           }
                        } else {
                           if (var11 != null) {
                              var11.blend = 0.0F;
                              var11.wasHovered = false;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static long pickAccentColors(class_339 var0, String var1) {
      if (containsAny(var1, "quit", "exit", "disconnect", "cancel", "delete", "back", "выйти", "отключиться", "удалить", "отмена", "назад")) {
         return packColors(16735852, 16750159);
      }

      if (containsAny(var1, "multiplayer", "server", "lan", "сетевая", "сервер", "сеть", "открыть для сети")) {
         return packColors(6088447, 6727935);
      }

      if (containsAny(var1, "realms", "advancements", "achievements", "достижения", "ресурс")) {
         return packColors(5436061, 6088447);
      }

      if (containsAny(var1, "options", "settings", "video", "audio", "controls", "настройки", "графика", "музыка", "звук", "управление", "язык")) {
         return packColors(12090623, 16741560);
      }

      if (containsAny(
         var1, "singleplayer", "play", "done", "save", "create", "apply", "resume", "одиночная", "играть", "готово", "вернуться", "создать", "сохранить"
      )) {
         return packColors(16767050, 16750159);
      }

      int var2 = var1.isEmpty() ? 0 : var1.hashCode() & 7;
      int var3 = Math.floorMod(var0.method_46427() / 22 * 3 + var0.method_46426() / 95 + var2, PALETTE.length);
      int var4 = PALETTE[var3];
      int var5 = PALETTE[(var3 + 1) % PALETTE.length];
      return packColors(var4, var5);
   }

   private static boolean containsAny(String var0, String... var1) {
      if (var0.isEmpty()) {
         return false;
      }

      for (String var5 : var1) {
         if (var0.contains(var5)) {
            return true;
         }
      }

      return false;
   }

   private static long packColors(int var0, int var1) {
      return (long)(var0 & 16777215) << 32 | var1 & 16777215;
   }

   private static int lerpRgb(int var0, int var1, float var2) {
      int var3 = var0 >>> 16 & 0xFF;
      int var4 = var0 >>> 8 & 0xFF;
      int var5 = var0 & 0xFF;
      int var6 = var1 >>> 16 & 0xFF;
      int var7 = var1 >>> 8 & 0xFF;
      int var8 = var1 & 0xFF;
      int var9 = class_3532.method_15340(Math.round(class_3532.method_16439(var2, var3, var6)), 0, 255);
      int var10 = class_3532.method_15340(Math.round(class_3532.method_16439(var2, var4, var7)), 0, 255);
      int var11 = class_3532.method_15340(Math.round(class_3532.method_16439(var2, var5, var8)), 0, 255);
      return var9 << 16 | var10 << 8 | var11;
   }

   private static int withAlpha(int var0, float var1) {
      int var2 = class_3532.method_15340(Math.round(255.0F * class_3532.method_15363(var1, 0.0F, 1.0F)), 0, 255);
      return var2 << 24 | var0 & 16777215;
   }

   public static void drawSnowCapStrip(class_332 var0, int var1, int var2, int var3, float var4) {
      if (var3 >= 8 && !(var4 <= 0.05F)) {
         int var5 = withAlpha(16777215, var4 * 0.94F);
         int var6 = withAlpha(14677759, var4 * 0.88F);
         int var7 = withAlpha(8964328, var4 * 0.62F);
         var0.method_25294(var1 + 1, var2, var1 + var3 - 1, var2 + 1, var5);
         var0.method_25294(var1, var2 + 1, var1 + var3, var2 + 2, var6);
         var0.method_25294(var1 + 1, var2 + 2, var1 + var3 - 1, var2 + 3, var7);
         int var8 = var3 <= 26 ? 7 : 15;

         for (int var9 = 3; var9 < var3 - 4; var9 += var8) {
            int var10 = var9 * 7 % 3 + 2;
            int var11 = Math.min(var1 + var3 - 2, var1 + var9 + var10);
            var0.method_25294(var1 + var9, var2 - 1, var11, var2, var5);
            if ((var9 + var3 & 1) == 0) {
               var0.method_25294(var1 + var9 + 1, var2 + 2, var1 + var9 + 2, var2 + 4, var6);
            }
         }
      }
   }

   private static void renderThemeWidgetDecor(class_339 var0, class_332 var1, int var2, int var3, float var4, BoryaUiThemeConfig.UiTheme var5) {
      int var6 = var0.method_46426();
      int var7 = var0.method_46427();
      float var8 = class_3532.method_15363(var4, 0.0F, 1.0F) * (var0.field_22763 ? 1.0F : 0.45F);
      boolean var9 = var2 <= 26 && var3 <= 26;
      if (var5 == BoryaUiThemeConfig.UiTheme.WINTER) {
         int var10 = withAlpha(10217727, var8 * (var9 ? 0.68F : 0.42F));
         var1.method_25294(var6, var7 + var3 - 1, var6 + var2, var7 + var3, var10);
         var1.method_25294(var6, var7 + 2, var6 + 1, var7 + var3 - 1, var10);
         var1.method_25294(var6 + var2 - 1, var7 + 2, var6 + var2, var7 + var3 - 1, var10);
         drawSnowCapStrip(var1, var6, var7, var2, var8);
         if (var9) {
            int var11 = withAlpha(15268607, var8 * 0.9F);
            int var12 = var6 + var2 - 4;
            int var13 = var7 + var3 - 4;
            var1.method_25294(var12 - 1, var13, var12 + 2, var13 + 1, var11);
            var1.method_25294(var12, var13 - 1, var12 + 1, var13 + 2, var11);
         }
      } else if (var5 == BoryaUiThemeConfig.UiTheme.SAKURA) {
         int var14 = withAlpha(16747718, var8 * (var9 ? 0.65F : 0.42F));
         int var17 = withAlpha(16766188, var8 * 0.88F);
         var1.method_25294(var6 + 1, var7, var6 + var2 - 1, var7 + 1, var14);
         var1.method_25294(var6 + 1, var7 + var3 - 1, var6 + var2 - 1, var7 + var3, withAlpha(16747718, var8 * 0.28F));
         var1.method_25294(var6 + 2, var7 + 1, var6 + 5, var7 + 2, var17);
         var1.method_25294(var6 + var2 - 5, var7 + 1, var6 + var2 - 2, var7 + 2, var17);
         if (var9) {
            var1.method_25294(var6 + var2 - 4, var7 + var3 - 4, var6 + var2 - 2, var7 + var3 - 2, var17);
         }
      } else if (var5 == BoryaUiThemeConfig.UiTheme.NETHER) {
         int var15 = withAlpha(16743209, var8 * (var9 ? 0.65F : 0.44F));
         int var18 = withAlpha(16765258, var8 * 0.8F);
         var1.method_25294(var6 + 1, var7 + var3 - 1, var6 + var2 - 1, var7 + var3, var15);
         var1.method_25294(var6 + 1, var7, var6 + var2 - 1, var7 + 1, withAlpha(16743209, var8 * 0.28F));
         var1.method_25294(var6 + 1, var7 + var3 - 2, var6 + 3, var7 + var3, var18);
         var1.method_25294(var6 + var2 - 3, var7 + var3 - 2, var6 + var2 - 1, var7 + var3, var18);
      } else if (var5 == BoryaUiThemeConfig.UiTheme.COSMOS) {
         int var16 = withAlpha(12090623, var8 * (var9 ? 0.65F : 0.4F));
         int var19 = withAlpha(6088447, var8 * 0.82F);
         var1.method_25294(var6 + 1, var7, var6 + var2 - 1, var7 + 1, var16);
         var1.method_25294(var6 + 1, var7 + var3 - 1, var6 + var2 - 1, var7 + var3, withAlpha(6088447, var8 * 0.35F));
         var1.method_25294(var6 + 2, var7 + 1, var6 + 3, var7 + 2, var19);
         var1.method_25294(var6 + var2 - 3, var7 + 1, var6 + var2 - 2, var7 + 2, var19);
         if (var9) {
            var1.method_25294(var6 + var2 - 4, var7 + var3 - 4, var6 + var2 - 3, var7 + var3 - 3, withAlpha(16777215, var8 * 0.9F));
         }
      }
   }

   private static void drawTinyChevron(class_332 var0, int var1, int var2, boolean var3, int var4) {
      if (var3) {
         var0.method_25294(var1, var2 - 2, var1 + 1, var2 - 1, var4);
         var0.method_25294(var1 + 1, var2 - 1, var1 + 2, var2, var4);
         var0.method_25294(var1 + 2, var2, var1 + 3, var2 + 1, var4);
         var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var4);
         var0.method_25294(var1, var2 + 2, var1 + 1, var2 + 3, var4);
      } else {
         var0.method_25294(var1 + 2, var2 - 2, var1 + 3, var2 - 1, var4);
         var0.method_25294(var1 + 1, var2 - 1, var1 + 2, var2, var4);
         var0.method_25294(var1, var2, var1 + 1, var2 + 1, var4);
         var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var4);
         var0.method_25294(var1 + 2, var2 + 2, var1 + 3, var2 + 3, var4);
      }
   }

   private static final class HoverAnim {
      float blend;
      boolean wasHovered;
      long sheenStartMs;
      long lastMs;
      String cachedMsg;
      long cachedColors;
      int cachedWidth = -1;
      boolean cachedFitsChevrons;
   }
}
