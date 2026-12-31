package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SortedMap;
import java.util.Map.Entry;
import net.minecraft.class_1076;
import net.minecraft.class_1077;
import net.minecraft.class_1109;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_9246;

public final class BoryaLanguageScreen extends class_437 {
   private static final int ROW_H = 20;
   private static final int ROW_GAP = 2;
   private static final int ROW_STRIDE = 22;
   private static final BoryaLanguageScreen.QuickPreset[] PRESETS = new BoryaLanguageScreen.QuickPreset[]{
      new BoryaLanguageScreen.QuickPreset("ru_ru", "RU Русский"),
      new BoryaLanguageScreen.QuickPreset("en_us", "EN English"),
      new BoryaLanguageScreen.QuickPreset("uk_ua", "UK Українська"),
      new BoryaLanguageScreen.QuickPreset("be_by", "BE Беларуская"),
      new BoryaLanguageScreen.QuickPreset("kk_kz", "KK Қазақша")
   };
   private final class_437 parent;
   private final class_315 options;
   private final class_1076 languageManager;
   private final List<BoryaLanguageScreen.LangEntry> allLanguages = new ArrayList<>();
   private final List<BoryaLanguageScreen.LangEntry> filtered = new ArrayList<>();
   private final List<BoryaLanguageScreen.QuickPreset> activePresets = new ArrayList<>();
   private String initialCode;
   private String selectedCode;
   private String searchQuery = "";
   private class_342 searchBox;
   private double scrollOffset = 0.0;
   private double maxScroll = 0.0;
   private boolean draggingScrollbar = false;
   private String lastClickCode = null;
   private long lastClickMs = 0L;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private int listX;
   private int listY;
   private int listW;
   private int listH;
   private int quickY;
   private int quickH;
   private final List<int[]> quickBounds = new ArrayList<>();
   private int[] clearSearchBounds;
   private int scrollTrackX;
   private int scrollTrackY;
   private int scrollTrackH;
   private int scrollThumbY;
   private int scrollThumbH;

   public BoryaLanguageScreen(class_437 var1, class_315 var2, class_1076 var3) {
      super(class_2561.method_43471("options.language"));
      this.parent = var1;
      this.options = var2;
      this.languageManager = var3;
      this.initialCode = var3 != null ? var3.method_4669() : "en_us";
      this.selectedCode = this.initialCode;
      this.loadLanguages();
   }

   private void loadLanguages() {
      this.allLanguages.clear();
      this.activePresets.clear();
      if (this.languageManager != null) {
         SortedMap var1 = this.languageManager.method_4665();

         for (BoryaLanguageScreen.QuickPreset var5 : PRESETS) {
            if (var1.containsKey(var5.code())) {
               this.activePresets.add(var5);
            }
         }

         for (Entry var10 : var1.entrySet()) {
            String var11 = (String)var10.getKey();
            class_1077 var12 = (class_1077)var10.getValue();
            if (var11 != null && var12 != null) {
               String var6 = var12.comp_1199() != null ? var12.comp_1199() : var11;
               String var7 = var12.comp_1198() != null ? var12.comp_1198() : "";
               String var8 = (var6 + " " + var7 + " " + var11).toLowerCase(Locale.ROOT);
               this.allLanguages.add(new BoryaLanguageScreen.LangEntry(var11, var6, var7, var8));
            }
         }

         this.rebuildFiltered(true);
      }
   }

   private void rebuildFiltered(boolean var1) {
      this.filtered.clear();
      String var2 = this.searchQuery == null ? "" : this.searchQuery.trim().toLowerCase(Locale.ROOT);

      for (BoryaLanguageScreen.LangEntry var4 : this.allLanguages) {
         if (var2.isEmpty() || var4.searchBlob().contains(var2)) {
            this.filtered.add(var4);
         }
      }

      this.recomputeScrollBounds();
      if (var1) {
         this.scrollToCode(this.selectedCode);
      } else {
         this.scrollOffset = class_3532.method_15350(this.scrollOffset, 0.0, this.maxScroll);
      }
   }

   private void scrollToCode(String var1) {
      if (var1 != null && this.listH > 0) {
         for (int var2 = 0; var2 < this.filtered.size(); var2++) {
            if (var1.equals(this.filtered.get(var2).code())) {
               double var3 = var2 * 22.0;
               double var5 = var3 - (this.listH - 20) * 0.45;
               this.scrollOffset = class_3532.method_15350(var5, 0.0, this.maxScroll);
               return;
            }
         }
      }
   }

   private void recomputeLayout() {
      this.panelW = class_3532.method_15340(this.field_22789 - 32, 316, 420);
      this.panelH = class_3532.method_15340(this.field_22790 - 24, 218, 286);
      this.panelX = (this.field_22789 - this.panelW) / 2;
      this.panelY = (this.field_22790 - this.panelH) / 2;
      this.quickY = this.panelY + 42;
      this.quickH = this.activePresets.isEmpty() ? 0 : 17;
      this.quickBounds.clear();
      if (!this.activePresets.isEmpty()) {
         int var1 = this.activePresets.size();
         byte var2 = 4;
         int var3 = this.panelW - 28;
         int var4 = (var3 - var2 * (var1 - 1)) / var1;

         for (int var5 = 0; var5 < var1; var5++) {
            this.quickBounds.add(new int[]{this.panelX + 14 + var5 * (var4 + var2), this.quickY, var4, this.quickH});
         }
      }

      int var6 = this.quickY + (this.quickH > 0 ? this.quickH + 6 : 0);
      int var7 = this.panelW - 28;
      this.clearSearchBounds = new int[]{this.panelX + 14 + var7 - 18, var6 + 1, 16, 16};
      this.listX = this.panelX + 14;
      this.listY = var6 + 24;
      this.listW = this.panelW - 28;
      this.listH = Math.max(64, this.panelY + this.panelH - 38 - this.listY);
      this.recomputeScrollBounds();
   }

   private void recomputeScrollBounds() {
      int var1 = this.filtered.isEmpty() ? 0 : this.filtered.size() * 22 - 2 + 8;
      this.maxScroll = Math.max(0.0, var1 - (this.listH - 8));
      this.scrollOffset = class_3532.method_15350(this.scrollOffset, 0.0, this.maxScroll);
      this.scrollTrackX = this.listX + this.listW - 7;
      this.scrollTrackY = this.listY + 4;
      this.scrollTrackH = Math.max(16, this.listH - 8);
      if (this.maxScroll > 0.5) {
         double var2 = (double)(this.listH - 8) / Math.max(1, var1);
         this.scrollThumbH = class_3532.method_15340((int)Math.round(this.scrollTrackH * var2), 18, this.scrollTrackH);
         double var4 = this.scrollOffset / this.maxScroll;
         this.scrollThumbY = this.scrollTrackY + (int)Math.round((this.scrollTrackH - this.scrollThumbH) * var4);
      } else {
         this.scrollThumbH = this.scrollTrackH;
         this.scrollThumbY = this.scrollTrackY;
      }
   }

   protected void method_25426() {
      super.method_25426();
      this.recomputeLayout();
      int var1 = this.quickY + (this.quickH > 0 ? this.quickH + 6 : 0);
      int var2 = this.panelW - 28;
      this.searchBox = new class_342(this.field_22793, this.panelX + 14, var1, var2, 18, class_2561.method_43470("Поиск языка"));
      this.searchBox.method_1880(48);
      this.searchBox.method_1852(this.searchQuery);
      this.searchBox.method_47404(class_2561.method_43470("§8Поиск языка... (ru, english, deutsch...)"));
      this.searchBox.method_1863(var1x -> {
         this.searchQuery = var1x != null ? var1x : "";
         this.rebuildFiltered(false);
      });
      this.method_37063(this.searchBox);
      this.method_48265(this.searchBox);
      int var3 = this.panelY + this.panelH - 28;
      byte var4 = 8;
      int var5 = (this.panelW - 28 - var4) / 2;
      this.method_37063(class_4185.method_46430(class_2561.method_43471("options.font"), var1x -> {
         if (this.field_22787 != null) {
            this.field_22787.method_1507(new class_9246(this, this.options));
         }
      }).method_46434(this.panelX + 14, var3, var5, 20).method_46431());
      this.method_37063(
         class_4185.method_46430(class_2561.method_43471("gui.done"), var1x -> this.applyAndClose())
            .method_46434(this.panelX + 14 + var5 + var4, var3, var5, 20)
            .method_46431()
      );
      this.scrollToCode(this.selectedCode);
   }

   private void applyAndClose() {
      if (this.field_22787 != null) {
         if (this.selectedCode != null && this.languageManager != null && !this.selectedCode.equals(this.languageManager.method_4669())) {
            this.languageManager.method_4667(this.selectedCode);
            if (this.options != null) {
               this.options.field_1883 = this.selectedCode;
               this.options.method_1640();
            }

            this.field_22787.method_1521();
         }

         this.field_22787.method_1507(this.parent);
      }
   }

   public void method_25419() {
      if (this.field_22787 != null) {
         this.field_22787.method_1507(this.parent);
      }
   }

   private void playClick(float var1) {
      if (this.field_22787 != null && this.field_22787.method_1483() != null) {
         this.field_22787.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, var1));
      }
   }

   private static boolean hit(int[] var0, double var1, double var3) {
      return var0 != null && var1 >= var0[0] && var1 < var0[0] + var0[2] && var3 >= var0[1] && var3 < var0[1] + var0[3];
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (var1 >= this.listX && var1 < this.listX + this.listW && var3 >= this.listY && var3 < this.listY + this.listH) {
         this.scrollOffset = class_3532.method_15350(this.scrollOffset - var7 * 26.0, 0.0, this.maxScroll);
         this.recomputeScrollBounds();
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   public boolean method_25402(double var1, double var3, int var5) {
      if (var5 == 0) {
         if (!this.searchQuery.isEmpty() && hit(this.clearSearchBounds, var1, var3)) {
            this.searchQuery = "";
            if (this.searchBox != null) {
               this.searchBox.method_1852("");
            }

            this.rebuildFiltered(true);
            this.playClick(1.15F);
            return true;
         }

         for (int var6 = 0; var6 < this.quickBounds.size() && var6 < this.activePresets.size(); var6++) {
            if (hit(this.quickBounds.get(var6), var1, var3)) {
               String var7 = this.activePresets.get(var6).code();
               long var8 = class_156.method_658();
               boolean var10 = var7.equals(this.lastClickCode) && var8 - this.lastClickMs <= 380L;
               this.lastClickCode = var7;
               this.lastClickMs = var8;
               this.selectedCode = var7;
               if (!this.searchQuery.isEmpty()) {
                  this.searchQuery = "";
                  if (this.searchBox != null) {
                     this.searchBox.method_1852("");
                  }

                  this.rebuildFiltered(true);
               } else {
                  this.scrollToCode(var7);
               }

               this.playClick(var10 ? 1.25F : 1.1F);
               if (var10) {
                  this.applyAndClose();
               }

               return true;
            }
         }

         if (this.maxScroll > 0.5
            && var1 >= this.scrollTrackX - 3
            && var1 <= this.scrollTrackX + 7
            && var3 >= this.scrollTrackY
            && var3 <= this.scrollTrackY + this.scrollTrackH) {
            this.draggingScrollbar = true;
            this.updateScrollFromMouseY(var3);
            return true;
         }

         int var16 = this.maxScroll > 0.5 ? this.scrollTrackX - 4 : this.listX + this.listW - 4;
         if (var1 >= this.listX + 4 && var1 < var16 && var3 >= this.listY + 4 && var3 < this.listY + this.listH - 4) {
            double var17 = var3 - (this.listY + 4) + this.scrollOffset;
            int var9 = (int)Math.floor(var17 / 22.0);
            double var18 = var17 - var9 * 22.0;
            if (var9 >= 0 && var9 < this.filtered.size() && var18 <= 20.0) {
               String var12 = this.filtered.get(var9).code();
               long var13 = class_156.method_658();
               boolean var15 = var12.equals(this.lastClickCode) && var13 - this.lastClickMs <= 380L;
               this.lastClickCode = var12;
               this.lastClickMs = var13;
               this.selectedCode = var12;
               this.playClick(var15 ? 1.25F : 1.05F);
               if (var15) {
                  this.applyAndClose();
               }

               return true;
            }
         }
      }

      return super.method_25402(var1, var3, var5);
   }

   public boolean method_25403(double var1, double var3, int var5, double var6, double var8) {
      if (this.draggingScrollbar && var5 == 0) {
         this.updateScrollFromMouseY(var3);
         return true;
      } else {
         return super.method_25403(var1, var3, var5, var6, var8);
      }
   }

   public boolean method_25406(double var1, double var3, int var5) {
      if (var5 == 0 && this.draggingScrollbar) {
         this.draggingScrollbar = false;
         return true;
      } else {
         return super.method_25406(var1, var3, var5);
      }
   }

   private void updateScrollFromMouseY(double var1) {
      if (!(this.maxScroll <= 0.5) && this.scrollTrackH > this.scrollThumbH) {
         double var3 = (var1 - this.scrollTrackY - this.scrollThumbH * 0.5) / Math.max(1, this.scrollTrackH - this.scrollThumbH);
         this.scrollOffset = class_3532.method_15350(var3, 0.0, 1.0) * this.maxScroll;
         this.recomputeScrollBounds();
      }
   }

   public boolean method_25404(int var1, int var2, int var3) {
      if (var1 == 264 && !this.filtered.isEmpty()) {
         this.moveSelection(1);
         return true;
      }

      if (var1 == 265 && !this.filtered.isEmpty()) {
         this.moveSelection(-1);
         return true;
      }

      if (var1 != 257 && var1 != 335) {
         return super.method_25404(var1, var2, var3);
      }

      this.applyAndClose();
      return true;
   }

   private void moveSelection(int var1) {
      int var2 = -1;

      for (int var3 = 0; var3 < this.filtered.size(); var3++) {
         if (this.filtered.get(var3).code().equals(this.selectedCode)) {
            var2 = var3;
            break;
         }
      }

      int var10 = var2 < 0 ? 0 : class_3532.method_15340(var2 + var1, 0, this.filtered.size() - 1);
      this.selectedCode = this.filtered.get(var10).code();
      double var4 = var10 * 22.0;
      double var6 = var4 + 20.0;
      double var8 = this.listH - 8;
      if (var4 < this.scrollOffset) {
         this.scrollOffset = var4;
      } else if (var6 > this.scrollOffset + var8) {
         this.scrollOffset = var6 - var8;
      }

      this.recomputeScrollBounds();
   }

   private static void fillChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25296(var1, var2 + 2, var3, var4 - 2, var5, var6);
      var0.method_25294(var1 + 1, var4 - 2, var3 - 1, var4 - 1, var6);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var6);
   }

   private static void outlineChamfered(class_332 var0, int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var0.method_25294(var1 + 2, var2, var3 - 2, var2 + 1, var5);
      var0.method_25294(var1 + 1, var2 + 1, var1 + 2, var2 + 2, var5);
      var0.method_25294(var3 - 2, var2 + 1, var3 - 1, var2 + 2, var5);
      var0.method_25294(var1, var2 + 2, var1 + 1, var4 - 2, var6);
      var0.method_25294(var3 - 1, var2 + 2, var3, var4 - 2, var6);
      var0.method_25294(var1 + 1, var4 - 2, var1 + 2, var4 - 1, var7);
      var0.method_25294(var3 - 2, var4 - 2, var3 - 1, var4 - 1, var7);
      var0.method_25294(var1 + 2, var4 - 1, var3 - 2, var4, var7);
   }

   private static void drawBoryaBadge(class_332 var0, int var1, int var2, boolean var3) {
      var0.method_25294(var1, var2, var1 + 22, var2 + 20, -870440661);
      var0.method_49601(var1, var2, 22, 20, var3 ? 1721689343 : 1727055461);
      var0.method_25294(var1 + 4, var2 + 3, var1 + 7, var2 + 6, -15856110);
      var0.method_25294(var1 + 15, var2 + 3, var1 + 18, var2 + 6, -15856110);
      var0.method_25294(var1 + 5, var2 + 4, var1 + 6, var2 + 5, -11128261);
      var0.method_25294(var1 + 16, var2 + 4, var1 + 17, var2 + 5, -11128261);
      var0.method_25294(var1 + 4, var2 + 6, var1 + 18, var2 + 17, -15856110);
      var0.method_25294(var1 + 6, var2 + 9, var1 + 9, var2 + 13, -10166);
      var0.method_25294(var1 + 13, var2 + 9, var1 + 16, var2 + 13, -10166);
      var0.method_25294(var1 + 7, var2 + 10, var1 + 8, var2 + 12, -15592938);
      var0.method_25294(var1 + 14, var2 + 10, var1 + 15, var2 + 12, -15592938);
      var0.method_25294(var1 + 10, var2 + 13, var1 + 12, var2 + 14, -2523764);
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      try {
         super.method_25420(var1, var2, var3, var4);
      } catch (Throwable var37) {
      }

      this.recomputeLayout();
      boolean var5 = BoryaUiThemeConfig.getTheme() == BoryaUiThemeConfig.UiTheme.WINTER;
      int var6 = var5 ? -6363905 : -997787;
      int var7 = var5 ? 715056383 : 653313637;
      int var8 = var5 ? -1432427265 : -1427061147;
      var1.method_25296(0, 0, this.field_22789, this.field_22790, 1846086159, -1677326581);
      fillChamfered(var1, this.panelX - 4, this.panelY - 2, this.panelX + this.panelW + 4, this.panelY + this.panelH + 6, 637534208, 939524096);
      fillChamfered(var1, this.panelX - 2, this.panelY - 1, this.panelX + this.panelW + 2, this.panelY + this.panelH + 3, 1140850688, 1426063360);
      fillChamfered(var1, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, -334096353, -233828073);
      var1.method_25296(this.panelX + 2, this.panelY + 1, this.panelX + this.panelW - 2, this.panelY + 40, var5 ? 411752703 : 352311403, 1447967);
      outlineChamfered(
         var1, this.panelX, this.panelY, this.panelX + this.panelW, this.panelY + this.panelH, var5 ? -1717639937 : -1998208663, 922746879, 620756991
      );
      drawBoryaBadge(var1, this.panelX + 14, this.panelY + 11, var5);
      var1.method_51439(this.field_22793, this.field_22785, this.panelX + 42, this.panelY + 12, -723206, true);
      class_1077 var9 = this.languageManager != null && this.selectedCode != null ? this.languageManager.method_4668(this.selectedCode) : null;
      String var10 = var9 != null
         ? var9.comp_1199() + (var9.comp_1198() != null && !var9.comp_1198().isEmpty() ? " (" + var9.comp_1198() + ")" : "") + " · " + this.selectedCode
         : (this.selectedCode != null ? this.selectedCode : "");
      int var11 = this.panelW - 108;
      if (this.field_22793.method_1727(var10) > var11) {
         var10 = this.field_22793.method_27523(var10, Math.max(20, var11 - 8)) + "...";
      }

      var1.method_51433(this.field_22793, var10, this.panelX + 42, this.panelY + 23, var6, false);
      String var12 = this.filtered.size() + "/" + this.allLanguages.size();
      int var13 = this.field_22793.method_1727(var12);
      int var14 = this.panelX + this.panelW - 14 - var13 - 8;
      var1.method_25294(var14, this.panelY + 14, var14 + var13 + 8, this.panelY + 26, 1712000016);
      var1.method_49601(var14, this.panelY + 14, var13 + 8, 12, 654311423);
      var1.method_51433(this.field_22793, var12, var14 + 4, this.panelY + 16, -5392698, false);
      var1.method_25294(this.panelX + 14, this.panelY + 36, this.panelX + this.panelW - 14, this.panelY + 37, 553648127);

      for (int var15 = 0; var15 < this.quickBounds.size() && var15 < this.activePresets.size(); var15++) {
         int[] var16 = this.quickBounds.get(var15);
         BoryaLanguageScreen.QuickPreset var17 = this.activePresets.get(var15);
         boolean var18 = var17.code().equals(this.selectedCode);
         boolean var19 = hit(var16, var2, var3);
         int var20 = var18 ? var7 : (var19 ? 654311423 : 1510739476);
         int var21 = var18 ? var8 : (var19 ? 1442840575 : 587202559);
         var1.method_25294(var16[0], var16[1], var16[0] + var16[2], var16[1] + var16[3], var20);
         var1.method_49601(var16[0], var16[1], var16[2], var16[3], var21);
         String var22 = var17.shortLabel();
         if (this.field_22793.method_1727(var22) > var16[2] - 6) {
            var22 = this.field_22793.method_27523(var22, Math.max(12, var16[2] - 6));
         }

         int var23 = var16[0] + (var16[2] - this.field_22793.method_1727(var22)) / 2;
         var1.method_51433(this.field_22793, var22, var23, var16[1] + 5, var18 ? var6 : (var19 ? -1 : -3090462), false);
      }

      fillChamfered(var1, this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, 2047544336, -1979119090);
      outlineChamfered(var1, this.listX, this.listY, this.listX + this.listW, this.listY + this.listH, 587202559, 419430399, 352321535);
      int var38 = this.listX + 4;
      int var39 = this.listY + 4;
      int var40 = this.maxScroll > 0.5 ? this.scrollTrackX - 4 : this.listX + this.listW - 4;
      int var41 = this.listY + this.listH - 4;
      var1.method_44379(var38, var39, var40, var41);
      if (this.filtered.isEmpty()) {
         String var42 = "Ничего не найдено";
         var1.method_51433(this.field_22793, var42, var38 + (var40 - var38 - this.field_22793.method_1727(var42)) / 2, var39 + 20, -7563866, false);
      } else {
         int var43 = Math.max(0, (int)Math.floor(this.scrollOffset / 22.0) - 1);
         int var45 = Math.min(this.filtered.size() - 1, (int)Math.ceil((this.scrollOffset + this.listH) / 22.0) + 1);

         for (int var46 = var43; var46 <= var45; var46++) {
            BoryaLanguageScreen.LangEntry var47 = this.filtered.get(var46);
            int var48 = var39 + var46 * 22 - (int)Math.round(this.scrollOffset);
            if (var48 + 20 >= var39 && var48 <= var41) {
               boolean var24 = var47.code().equals(this.selectedCode);
               boolean var25 = var47.code().equals(this.initialCode);
               boolean var26 = var2 >= var38 && var2 < var40 && var3 >= Math.max(var39, var48) && var3 < Math.min(var41, var48 + 20);
               if (var24) {
                  var1.method_25294(var38, var48, var40, var48 + 20, var7);
                  var1.method_25294(var38, var48 + 1, var38 + 2, var48 + 20 - 1, var6);
                  var1.method_49601(var38, var48, var40 - var38, 20, var5 ? 1721689343 : 1727055461);
               } else if (var26) {
                  var1.method_25294(var38, var48, var40, var48 + 20, 419430399);
               }

               String var27 = var47.code();
               int var28 = this.field_22793.method_1727(var27);
               int var29 = var28 + 8;
               int var30 = var40 - var29 - 4;
               var1.method_25294(var30, var48 + 4, var30 + var29, var48 + 20 - 4, var24 ? 1712000016 : 1141574672);
               var1.method_51433(this.field_22793, var27, var30 + 4, var48 + 6, var24 ? var6 : -7498072, false);
               int var31 = var30 - 6;
               if (var25) {
                  String var32 = "✔";
                  int var33 = this.field_22793.method_1727(var32);
                  var1.method_51433(this.field_22793, var32, var30 - var33 - 5, var48 + 6, -10033504, false);
                  var31 = var30 - var33 - 10;
               }

               int var49 = var38 + 8;
               int var50 = Math.max(24, var31 - var49);
               String var34 = var47.name();
               if (this.field_22793.method_1727(var34) > var50) {
                  var34 = this.field_22793.method_27523(var34, Math.max(12, var50 - 8)) + "...";
                  var1.method_51433(this.field_22793, var34, var49, var48 + 6, var24 ? -1 : -1643790, false);
               } else {
                  var1.method_51433(this.field_22793, var34, var49, var48 + 6, var24 ? -1 : -1643790, false);
                  int var35 = var50 - this.field_22793.method_1727(var34) - 6;
                  if (!var47.region().isEmpty() && var35 > 18) {
                     String var36 = "(" + var47.region() + ")";
                     if (this.field_22793.method_1727(var36) > var35) {
                        var36 = this.field_22793.method_27523(var36, Math.max(10, var35 - 8)) + "...";
                     }

                     var1.method_51433(this.field_22793, var36, var49 + this.field_22793.method_1727(var34) + 5, var48 + 6, -7761245, false);
                  }
               }
            }
         }
      }

      var1.method_44380();
      if (this.maxScroll > 0.5) {
         var1.method_25294(this.scrollTrackX, this.scrollTrackY, this.scrollTrackX + 3, this.scrollTrackY + this.scrollTrackH, 654311423);
         int var44 = this.draggingScrollbar ? var6 : (var5 ? -1717639937 : -1712273819);
         var1.method_25294(this.scrollTrackX, this.scrollThumbY, this.scrollTrackX + 3, this.scrollThumbY + this.scrollThumbH, var44);
      }
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      super.method_25394(var1, var2, var3, var4);
      if (!this.searchQuery.isEmpty() && this.clearSearchBounds != null) {
         boolean var5 = hit(this.clearSearchBounds, var2, var3);
         int var6 = this.clearSearchBounds[0];
         int var7 = this.clearSearchBounds[1];
         var1.method_25294(var6, var7, var6 + this.clearSearchBounds[2], var7 + this.clearSearchBounds[3], var5 ? 1157627903 : 587202559);
         var1.method_51433(this.field_22793, "x", var6 + 5, var7 + 4, var5 ? -1 : -5590078, false);
      }
   }

   private record LangEntry(String code, String name, String region, String searchBlob) {
   }

   private record QuickPreset(String code, String shortLabel) {
   }
}
