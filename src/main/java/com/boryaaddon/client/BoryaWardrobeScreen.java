package com.boryaaddon.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_156;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_490;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BoryaWardrobeScreen extends class_437 {
   private static final Random RNG = new Random();
   private static final int TAB_HEAD = 0;
   private static final int TAB_BODY = 1;
   private static final int TAB_BACK = 2;
   private static final int TAB_PAWS_STYLES = 3;
   private static final int TAB_EDITOR = 4;
   private static final String[] TAB_LABELS = new String[]{"Голова", "Одежда", "Спина", "Образы", "Редактор"};
   private static final String[] SLIDER_LABELS = new String[]{"Сдвиг X", "Сдвиг Y", "Сдвиг Z", "Размер", "Наклон X", "Поворот Y", "Крен Z"};
   private static final float[] SLIDER_MIN = new float[]{-8.0F, -8.0F, -8.0F, 0.5F, -90.0F, -90.0F, -90.0F};
   private static final float[] SLIDER_MAX = new float[]{8.0F, 8.0F, 8.0F, 1.6F, 90.0F, 90.0F, 90.0F};
   private static final float[] SLIDER_DEF = new float[]{0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F};
   private static final float[] SLIDER_STEP = new float[]{0.25F, 0.25F, 0.25F, 0.05F, 5.0F, 5.0F, 5.0F};
   private static final BoryaWardrobeScreen.GarmentDef[] GARMENTS = new BoryaWardrobeScreen.GarmentDef[]{
      new BoryaWardrobeScreen.GarmentDef(0, false, 2, "beanie", "Шапка", "голова", new class_1799(class_1802.field_8267)),
      new BoryaWardrobeScreen.GarmentDef(0, true, 8, "headphones", "Наушники", "голова", new class_1799(class_1802.field_8725)),
      new BoryaWardrobeScreen.GarmentDef(0, true, 16, "crown", "Корона", "голова", new class_1799(class_1802.field_8862)),
      new BoryaWardrobeScreen.GarmentDef(0, true, 64, "beret", "Берет", "голова", new class_1799(class_1802.field_19054)),
      new BoryaWardrobeScreen.GarmentDef(0, true, 32, "bow", "Бантик", "ушко", new class_1799(class_1802.field_8330)),
      new BoryaWardrobeScreen.GarmentDef(0, false, 16, "glasses", "Очки", "лицо", new class_1799(class_1802.field_27070)),
      new BoryaWardrobeScreen.GarmentDef(1, true, 1, "hoodie", "Худи", "верх", new class_1799(class_1802.field_8577)),
      new BoryaWardrobeScreen.GarmentDef(1, true, 2, "sweater", "Свитер", "верх", new class_1799(class_1802.field_19058)),
      new BoryaWardrobeScreen.GarmentDef(1, false, 1, "scarf", "Шарфик", "шея", new class_1799(class_1802.field_8586)),
      new BoryaWardrobeScreen.GarmentDef(1, false, 4, "bell", "Бубенчик", "ошейник", new class_1799(class_1802.field_16315)),
      new BoryaWardrobeScreen.GarmentDef(1, true, 256, "bowtie", "Бабочка", "грудь", new class_1799(class_1802.field_8226)),
      new BoryaWardrobeScreen.GarmentDef(2, true, 4, "cape", "Плащ", "спина", new class_1799(class_1802.field_8539)),
      new BoryaWardrobeScreen.GarmentDef(2, false, 32, "backpack", "Рюкзак", "спина", new class_1799(class_1802.field_27023)),
      new BoryaWardrobeScreen.GarmentDef(2, false, 64, "belt", "Пояс-фонарь", "пояс", new class_1799(class_1802.field_16539)),
      new BoryaWardrobeScreen.GarmentDef(2, false, 256, "salmon", "Лосось", "плечо", new class_1799(class_1802.field_8209)),
      new BoryaWardrobeScreen.GarmentDef(2, false, 8, "tail", "Хвостик", "хвост", new class_1799(class_1802.field_8153)),
      new BoryaWardrobeScreen.GarmentDef(3, false, 128, "mittens", "Митенки", "лапы", new class_1799(class_1802.field_19044)),
      new BoryaWardrobeScreen.GarmentDef(3, true, 128, "boots", "Сапожки", "ноги", new class_1799(class_1802.field_8370))
   };
   private static final BoryaWardrobeScreen.PresetDef[] PRESETS = new BoryaWardrobeScreen.PresetDef[]{
      new BoryaWardrobeScreen.PresetDef("Уют", 137, 129, 1),
      new BoryaWardrobeScreen.PresetDef("Геймер", 152, 137, 10),
      new BoryaWardrobeScreen.PresetDef("Король", 8, 276, 8),
      new BoryaWardrobeScreen.PresetDef("Зима", 139, 130, 9),
      new BoryaWardrobeScreen.PresetDef("Поход", 120, 128, 3),
      new BoryaWardrobeScreen.PresetDef("Художник", 265, 66, 4)
   };
   private final int initialBaseMask;
   private final int initialExtraMask;
   private final int initialPalette;
   private final Map<String, BoryaWardrobeClient.PieceTransform> initialTransforms;
   private int activeTab = 1;
   private int editorGarmentIdx = 0;
   private int draggingSliderRow = -1;
   private float previewYaw = -22.0F;
   private float previewYawVel = 0.0F;
   private float previewPitch = -5.0F;
   private float previewZoom = 1.08F;
   private float targetZoom = 1.08F;
   private boolean autoSpin = false;
   private boolean draggingPreview = false;
   private long lastTickMs = 0L;
   private long toastUntilMs = 0L;
   private String toastText = null;
   private int panelX;
   private int panelY;
   private int panelW;
   private int panelH;
   private BoryaWardrobeScreen.Rect stageRect;
   private BoryaWardrobeScreen.Rect closeRect;
   private final BoryaWardrobeScreen.Rect[] stageBtnRects = new BoryaWardrobeScreen.Rect[3];
   private BoryaWardrobeScreen.Rect randomRect;
   private BoryaWardrobeScreen.Rect clearRect;
   private final BoryaWardrobeScreen.Rect[] tabRects = new BoryaWardrobeScreen.Rect[5];
   private final BoryaWardrobeScreen.Rect[] cardRects = new BoryaWardrobeScreen.Rect[8];
   private final BoryaWardrobeScreen.Rect[] presetRects = new BoryaWardrobeScreen.Rect[PRESETS.length];
   private final BoryaWardrobeScreen.Rect[] slotRects = new BoryaWardrobeScreen.Rect[3];
   private final BoryaWardrobeScreen.Rect[] swatchRects = new BoryaWardrobeScreen.Rect[16];
   private BoryaWardrobeScreen.Rect edPrevRect;
   private BoryaWardrobeScreen.Rect edNextRect;
   private BoryaWardrobeScreen.Rect edNameRect;
   private BoryaWardrobeScreen.Rect edEquipRect;
   private final BoryaWardrobeScreen.Rect[] edRowRects = new BoryaWardrobeScreen.Rect[7];
   private final BoryaWardrobeScreen.Rect[] edMinusRects = new BoryaWardrobeScreen.Rect[7];
   private final BoryaWardrobeScreen.Rect[] edTrackRects = new BoryaWardrobeScreen.Rect[7];
   private final BoryaWardrobeScreen.Rect[] edPlusRects = new BoryaWardrobeScreen.Rect[7];
   private BoryaWardrobeScreen.Rect edResetOneRect;
   private BoryaWardrobeScreen.Rect edResetAllRect;
   private int paletteLabelY;
   private BoryaWardrobeScreen.Rect revertRect;
   private BoryaWardrobeScreen.Rect doneRect;

   public BoryaWardrobeScreen() {
      super(class_2561.method_43470("Примерочная Бори"));
      this.initialBaseMask = BoryaWardrobeClient.getEffectiveGarmentsMask();
      this.initialExtraMask = BoryaWardrobeClient.getEffectiveExtraMask();
      this.initialPalette = BoryaWardrobeClient.getPaletteIndex();
      this.initialTransforms = BoryaWardrobeClient.snapshotTransforms();
      this.pickFirstEquippedForEditor();
   }

   private void pickFirstEquippedForEditor() {
      if (this.editorGarmentIdx < 0 || this.editorGarmentIdx >= GARMENTS.length || !this.isGarmentEquipped(GARMENTS[this.editorGarmentIdx])) {
         for (int var1 = 0; var1 < GARMENTS.length; var1++) {
            if (this.isGarmentEquipped(GARMENTS[var1])) {
               this.editorGarmentIdx = var1;
               return;
            }
         }

         this.editorGarmentIdx = 0;
      }
   }

   protected void method_25426() {
      super.method_25426();
      BoryaWardrobeClient.loadExtraConfig();
      this.lastTickMs = class_156.method_658();
      this.recomputeLayout();
   }

   public boolean method_25421() {
      return false;
   }

   private void recomputeLayout() {
      this.panelW = class_3532.method_15340(this.field_22789 - 24, 390, 524);
      this.panelH = class_3532.method_15340(this.field_22790 - 20, 236, 296);
      this.panelX = (this.field_22789 - this.panelW) / 2;
      this.panelY = (this.field_22790 - this.panelH) / 2;
      byte var1 = 10;
      byte var2 = 26;
      byte var3 = 28;
      int var4 = class_3532.method_15340(Math.round(this.panelW * 0.37F), 144, 194);
      int var5 = this.panelY + var2 + 4;
      int var6 = this.panelY + this.panelH - var1;
      byte var7 = 22;
      this.stageRect = new BoryaWardrobeScreen.Rect(this.panelX + var1, var5, var4, var6 - var5 - var7 - 4);

      for (int var8 = 0; var8 < 3; var8++) {
         this.stageBtnRects[var8] = new BoryaWardrobeScreen.Rect(this.stageRect.x + this.stageRect.w - 6 - (3 - var8) * 18, this.stageRect.y + 5, 16, 15);
      }

      int var48 = (var4 - 4) / 2;
      int var9 = this.stageRect.y + this.stageRect.h + 4;
      this.randomRect = new BoryaWardrobeScreen.Rect(this.stageRect.x, var9, var48 + 4, 20);
      this.clearRect = new BoryaWardrobeScreen.Rect(this.stageRect.x + var48 + 8, var9, var4 - var48 - 8, 20);
      this.closeRect = new BoryaWardrobeScreen.Rect(this.panelX + this.panelW - 24, this.panelY + 5, 17, 16);
      int var10 = this.stageRect.x + this.stageRect.w + 10;
      int var11 = this.panelX + this.panelW - var1 - var10;
      byte var12 = 3;
      int var13 = var5;
      byte var14 = 19;
      int[] var15 = new int[]{18, 20, 16, 21, 25};
      int var16 = var11 - var12 * 4;
      int var17 = var10;

      for (int var18 = 0; var18 < 5; var18++) {
         int var19 = var18 == 4 ? var10 + var11 - var17 : Math.round(var16 * (var15[var18] / 100.0F));
         this.tabRects[var18] = new BoryaWardrobeScreen.Rect(var17, var13, var19, var14);
         var17 += var19 + var12;
      }

      int var49 = this.panelY + this.panelH - var3 - 2;
      int var50 = Math.min(116, (var11 - 6) / 2);
      this.doneRect = new BoryaWardrobeScreen.Rect(var10 + var11 - var50, var49, var50, 20);
      this.revertRect = new BoryaWardrobeScreen.Rect(var10 + var11 - var50 * 2 - 6, var49, var50, 20);
      byte var20 = 3;
      byte var21 = 3;
      byte var22 = 13;
      int var23 = (var11 - var20 * 7) / 8;
      int var24 = var49 - 8 - (var22 * 2 + var21);
      this.paletteLabelY = var24 - 12;

      for (int var25 = 0; var25 < 16; var25++) {
         int var26 = var25 % 8;
         int var27 = var25 / 8;
         int var28 = var10 + var26 * ((var11 - var23) / 7);
         int var29 = var24 + var27 * (var22 + var21);
         this.swatchRects[var25] = new BoryaWardrobeScreen.Rect(var28, var29, var23, var22);
      }

      int var51 = var13 + var14 + 8;
      int var52 = this.activeTab == 4 ? var49 - 6 : this.paletteLabelY - 6;
      int var53 = Math.max(70, var52 - var51);
      byte var54 = 6;
      int var55 = (var11 - var54) / 2;
      if (this.activeTab == 4) {
         for (int var30 = 0; var30 < this.cardRects.length; var30++) {
            this.cardRects[var30] = null;
         }

         for (int var56 = 0; var56 < PRESETS.length; var56++) {
            this.presetRects[var56] = null;
         }

         for (int var57 = 0; var57 < 3; var57++) {
            this.slotRects[var57] = null;
         }

         byte var58 = 20;
         byte var31 = 18;
         byte var32 = 54;
         this.edPrevRect = new BoryaWardrobeScreen.Rect(var10, var51, var31, var58);
         this.edEquipRect = new BoryaWardrobeScreen.Rect(var10 + var11 - var32, var51, var32, var58);
         this.edNextRect = new BoryaWardrobeScreen.Rect(this.edEquipRect.x - 4 - var31, var51, var31, var58);
         this.edNameRect = new BoryaWardrobeScreen.Rect(var10 + var31 + 3, var51, this.edNextRect.x - (var10 + var31 + 6), var58);
         byte var33 = 18;
         int var34 = var52 - var33;
         int var35 = (var11 - 6) / 2;
         this.edResetOneRect = new BoryaWardrobeScreen.Rect(var10, var34, var35, var33);
         this.edResetAllRect = new BoryaWardrobeScreen.Rect(var10 + var35 + 6, var34, var11 - var35 - 6, var33);
         int var36 = var51 + var58 + 6;
         int var37 = var34 - 5;
         int var38 = Math.max(84, var37 - var36);
         int var39 = Math.max(12, Math.min(18, (var38 - 12) / 7));
         int var40 = Math.max(2, (var38 - var39 * 7) / 6);
         byte var41 = 58;
         byte var42 = 36;
         byte var43 = 14;
         int var44 = var10 + var41 + var43 + 4;
         int var45 = Math.max(40, var11 - var41 - var42 - var43 * 2 - 12);

         for (int var46 = 0; var46 < 7; var46++) {
            int var47 = var36 + var46 * (var39 + var40);
            this.edRowRects[var46] = new BoryaWardrobeScreen.Rect(var10, var47, var11, var39);
            this.edMinusRects[var46] = new BoryaWardrobeScreen.Rect(var10 + var41, var47, var43, var39);
            this.edTrackRects[var46] = new BoryaWardrobeScreen.Rect(var44, var47, var45, var39);
            this.edPlusRects[var46] = new BoryaWardrobeScreen.Rect(var44 + var45 + 4, var47, var43, var39);
         }
      } else if (this.activeTab != 3) {
         this.edPrevRect = this.edNextRect = this.edNameRect = this.edEquipRect = null;
         this.edResetOneRect = this.edResetAllRect = null;

         for (int var59 = 0; var59 < 7; var59++) {
            this.edRowRects[var59] = this.edMinusRects[var59] = this.edTrackRects[var59] = this.edPlusRects[var59] = null;
         }

         byte var60 = 5;
         byte var63 = 3;
         int var67 = class_3532.method_15340((var53 - var60 * (var63 - 1)) / var63, 22, 34);

         for (int var69 = 0; var69 < this.cardRects.length; var69++) {
            int var73 = var69 % 2;
            int var76 = var69 / 2;
            int var79 = var10 + var73 * (var55 + var54);
            int var82 = var51 + var76 * (var67 + var60);
            this.cardRects[var69] = new BoryaWardrobeScreen.Rect(var79, var82, var55, var67);
         }

         for (int var70 = 0; var70 < PRESETS.length; var70++) {
            this.presetRects[var70] = null;
         }

         for (int var71 = 0; var71 < 3; var71++) {
            this.slotRects[var71] = null;
         }
      } else {
         this.edPrevRect = this.edNextRect = this.edNameRect = this.edEquipRect = null;
         this.edResetOneRect = this.edResetAllRect = null;

         for (int var61 = 0; var61 < 7; var61++) {
            this.edRowRects[var61] = this.edMinusRects[var61] = this.edTrackRects[var61] = this.edPlusRects[var61] = null;
         }

         int var62 = class_3532.method_15340(var53 / 4, 22, 27);

         for (int var64 = 0; var64 < 2; var64++) {
            this.cardRects[var64] = new BoryaWardrobeScreen.Rect(var10 + var64 * (var55 + var54), var51, var55, var62);
         }

         for (int var65 = 2; var65 < this.cardRects.length; var65++) {
            this.cardRects[var65] = null;
         }

         int var66 = var51 + var62 + 14;
         int var68 = (var11 - 8) / 3;
         int var72 = class_3532.method_15340((var53 - var62 - 42) / 2, 16, 22);

         for (int var74 = 0; var74 < PRESETS.length; var74++) {
            int var77 = var74 % 3;
            int var80 = var74 / 3;
            this.presetRects[var74] = new BoryaWardrobeScreen.Rect(var10 + var77 * (var68 + 4), var66 + var80 * (var72 + 4), var68, var72);
         }

         int var75 = var66 + (var72 + 4) * 2 + 12;
         int var78 = (var11 - 8) / 3;
         int var81 = Math.max(17, Math.min(22, var52 - var75));

         for (int var83 = 0; var83 < 3; var83++) {
            this.slotRects[var83] = new BoryaWardrobeScreen.Rect(var10 + var83 * (var78 + 4), var75, var78, var81);
         }
      }
   }

   private List<BoryaWardrobeScreen.GarmentDef> currentTabItems() {
      ArrayList var1 = new ArrayList();

      for (BoryaWardrobeScreen.GarmentDef var5 : GARMENTS) {
         if (var5.tab == this.activeTab) {
            var1.add(var5);
         }
      }

      return var1;
   }

   private boolean isGarmentEquipped(BoryaWardrobeScreen.GarmentDef var1) {
      return var1.extra ? BoryaWardrobeClient.hasExtra(var1.bit) : BoryaWardrobeClient.hasPiece(var1.bit);
   }

   private void showToast(String var1) {
      this.toastText = var1;
      this.toastUntilMs = class_156.method_658() + 1800L;
   }

   private void pulsePreviewPhysics() {
      class_310 var1 = this.field_22787;
      if (var1 != null && var1.field_1687 != null) {
         BoryaEntity var2 = findNearestPreviewBorya(var1);
         if (var2 != null) {
            BoryaWardrobeClient.triggerPreviewWindPulse(var2.method_5628());
         }
      }
   }

   private void playUiClick(float var1) {
      if (this.field_22787 != null && this.field_22787.field_1724 != null) {
         this.field_22787.field_1724.method_5783((class_3414)class_3417.field_15015.comp_349(), 0.28F, var1);
      }
   }

   public boolean method_25402(double var1, double var3, int var5) {
      this.recomputeLayout();
      if (var5 == 1 && this.activeTab == 4) {
         for (int var6 = 0; var6 < 7; var6++) {
            BoryaWardrobeScreen.Rect var7 = this.edRowRects[var6];
            if (var7 != null && var7.contains(var1, var3)) {
               this.setSliderValue(var6, SLIDER_DEF[var6], true);
               this.playUiClick(0.95F);
               return true;
            }
         }
      }

      if (var5 == 1 && this.activeTab == 3) {
         for (int var11 = 0; var11 < 3; var11++) {
            BoryaWardrobeScreen.Rect var18 = this.slotRects[var11];
            if (var18 != null && var18.contains(var1, var3)) {
               if (method_25442() && BoryaWardrobeClient.clearSavedSlot(var11)) {
                  this.playUiClick(0.85F);
                  this.showToast("Слот " + (var11 + 1) + " очищен");
                  return true;
               }

               BoryaWardrobeClient.saveCurrentToSlot(var11);
               if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                  this.field_22787.field_1724.method_5783(class_3417.field_26980, 0.45F, 1.35F);
               }

               this.showToast("Образ сохранён в Слот " + (var11 + 1));
               return true;
            }
         }
      }

      if (var5 != 0) {
         return super.method_25402(var1, var3, var5);
      }

      if (this.closeRect.contains(var1, var3)) {
         this.playUiClick(1.0F);
         this.method_25419();
         return true;
      }

      for (int var12 = 0; var12 < 3; var12++) {
         if (this.stageBtnRects[var12].contains(var1, var3)) {
            if (var12 == 0) {
               this.autoSpin = !this.autoSpin;
               this.previewYawVel = 0.0F;
               this.playUiClick(this.autoSpin ? 1.35F : 0.95F);
            } else if (var12 == 1) {
               this.pulsePreviewPhysics();
               if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                  this.field_22787.field_1724.method_5783(class_3417.field_15226, 0.35F, 1.3F);
               }
            } else {
               this.autoSpin = false;
               this.previewYaw = -22.0F;
               this.previewYawVel = 0.0F;
               this.previewPitch = -5.0F;
               this.targetZoom = 1.08F;
               this.playUiClick(1.1F);
            }

            return true;
         }
      }

      if (this.stageRect.contains(var1, var3)) {
         this.draggingPreview = true;
         this.previewYawVel = 0.0F;
         return true;
      }

      if (this.randomRect.contains(var1, var3)) {
         this.applyRandomLook();
         return true;
      }

      if (this.clearRect.contains(var1, var3)) {
         BoryaWardrobeClient.sendSetFullOutfit(0, 0, BoryaWardrobeClient.getPaletteIndex());
         this.playUiClick(0.85F);
         this.showToast("Сняты все вещи");
         return true;
      }

      for (int var13 = 0; var13 < 5; var13++) {
         if (this.tabRects[var13] != null && this.tabRects[var13].contains(var1, var3)) {
            if (this.activeTab != var13) {
               this.activeTab = var13;
               if (var13 == 4) {
                  this.pickFirstEquippedForEditor();
               }

               this.recomputeLayout();
               this.playUiClick(1.22F);
            }

            return true;
         }
      }

      if (this.activeTab == 4) {
         if (this.edPrevRect != null && this.edPrevRect.contains(var1, var3)) {
            this.editorGarmentIdx = (this.editorGarmentIdx - 1 + GARMENTS.length) % GARMENTS.length;
            this.playUiClick(1.12F);
            return true;
         }

         if (this.edNextRect != null && this.edNextRect.contains(var1, var3)) {
            this.editorGarmentIdx = (this.editorGarmentIdx + 1) % GARMENTS.length;
            this.playUiClick(1.18F);
            return true;
         }

         if (this.edEquipRect != null && this.edEquipRect.contains(var1, var3)) {
            BoryaWardrobeScreen.GarmentDef var17 = GARMENTS[this.editorGarmentIdx];
            if (var17.extra) {
               BoryaWardrobeClient.sendToggleExtra(var17.bit);
            } else {
               BoryaWardrobeClient.sendTogglePiece(var17.bit);
            }

            this.pulsePreviewPhysics();
            this.playUiClick(1.15F);
            return true;
         }

         for (int var14 = 0; var14 < 7; var14++) {
            if (this.edMinusRects[var14] != null && this.edMinusRects[var14].contains(var1, var3)) {
               this.nudgeSlider(var14, -SLIDER_STEP[var14]);
               this.playUiClick(0.98F);
               return true;
            }

            if (this.edPlusRects[var14] != null && this.edPlusRects[var14].contains(var1, var3)) {
               this.nudgeSlider(var14, SLIDER_STEP[var14]);
               this.playUiClick(1.08F);
               return true;
            }

            if (this.edTrackRects[var14] != null && this.edTrackRects[var14].contains(var1, var3)) {
               this.draggingSliderRow = var14;
               this.updateSliderFromMouseX(var14, var1, false);
               return true;
            }
         }

         if (this.edResetOneRect != null && this.edResetOneRect.contains(var1, var3)) {
            BoryaWardrobeScreen.GarmentDef var16 = GARMENTS[this.editorGarmentIdx];
            BoryaWardrobeClient.resetTransform(var16.key);
            this.playUiClick(0.88F);
            this.showToast("Сброшено: " + var16.name);
            return true;
         }

         if (this.edResetAllRect != null && this.edResetAllRect.contains(var1, var3)) {
            BoryaWardrobeClient.resetAllTransforms();
            this.playUiClick(0.82F);
            this.showToast("Все позиции сброшены");
            return true;
         }
      }

      List var15 = this.currentTabItems();

      for (int var19 = 0; var19 < var15.size() && var19 < this.cardRects.length; var19++) {
         BoryaWardrobeScreen.Rect var8 = this.cardRects[var19];
         if (var8 != null && var8.contains(var1, var3)) {
            BoryaWardrobeScreen.GarmentDef var9 = (BoryaWardrobeScreen.GarmentDef)var15.get(var19);
            boolean var10 = this.isGarmentEquipped(var9);
            if (var9.extra) {
               BoryaWardrobeClient.sendToggleExtra(var9.bit);
            } else {
               BoryaWardrobeClient.sendTogglePiece(var9.bit);
            }

            this.pulsePreviewPhysics();
            if (this.field_22787 != null && this.field_22787.field_1724 != null) {
               if (!var10) {
                  this.field_22787.field_1724.method_5783(class_3417.field_34376, 0.45F, 1.15F);
               } else {
                  this.playUiClick(0.92F);
               }
            }

            return true;
         }
      }

      if (this.activeTab == 3) {
         for (int var20 = 0; var20 < PRESETS.length; var20++) {
            BoryaWardrobeScreen.Rect var23 = this.presetRects[var20];
            if (var23 != null && var23.contains(var1, var3)) {
               BoryaWardrobeScreen.PresetDef var25 = PRESETS[var20];
               BoryaWardrobeClient.sendSetFullOutfit(var25.baseMask, var25.extraMask, var25.palette);
               this.pulsePreviewPhysics();
               if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                  this.field_22787.field_1724.method_5783(class_3417.field_26980, 0.45F, 1.25F);
               }

               this.showToast("Образ «" + var25.label + "»");
               return true;
            }
         }

         for (int var21 = 0; var21 < 3; var21++) {
            BoryaWardrobeScreen.Rect var24 = this.slotRects[var21];
            if (var24 != null && var24.contains(var1, var3)) {
               BoryaWardrobeClient.SavedSlot var26 = BoryaWardrobeClient.getSavedSlot(var21);
               if (var26.occupied && var1 >= var24.x + var24.w - 15) {
                  if (BoryaWardrobeClient.clearSavedSlot(var21)) {
                     this.playUiClick(0.85F);
                     this.showToast("Слот " + (var21 + 1) + " очищен");
                  }

                  return true;
               }

               if (BoryaWardrobeClient.applySavedSlot(var21)) {
                  this.pulsePreviewPhysics();
                  if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                     this.field_22787.field_1724.method_5783(class_3417.field_26980, 0.45F, 1.2F);
                  }

                  this.showToast("Надет Слот " + (var21 + 1));
               } else {
                  BoryaWardrobeClient.saveCurrentToSlot(var21);
                  if (this.field_22787 != null && this.field_22787.field_1724 != null) {
                     this.field_22787.field_1724.method_5783(class_3417.field_26980, 0.45F, 1.38F);
                  }

                  this.showToast("Сохранено в Слот " + (var21 + 1));
               }

               return true;
            }
         }
      }

      if (this.activeTab != 4) {
         for (int var22 = 0; var22 < 16; var22++) {
            if (this.swatchRects[var22].contains(var1, var3)) {
               BoryaWardrobeClient.sendSetPalette(var22);
               this.playUiClick(1.28F);
               return true;
            }
         }
      }

      if (this.revertRect.contains(var1, var3)) {
         BoryaWardrobeClient.sendSetFullOutfit(this.initialBaseMask, this.initialExtraMask, this.initialPalette);
         BoryaWardrobeClient.restoreTransforms(this.initialTransforms);
         this.pulsePreviewPhysics();
         this.playUiClick(0.9F);
         this.showToast("Возвращён исходный образ");
         return true;
      } else if (this.doneRect.contains(var1, var3)) {
         this.playUiClick(1.15F);
         this.method_25419();
         return true;
      } else {
         return super.method_25402(var1, var3, var5);
      }
   }

   private void applyRandomLook() {
      int var1 = RNG.nextFloat() < 0.85F ? 8 : 0;
      short var2 = 0;
      int var3 = RNG.nextInt(5);
      switch (var3) {
         case 1:
            var1 |= 2;
            break;
         case 2:
            var2 |= 8;
            break;
         case 3:
            var2 |= 16;
            break;
         case 4:
            var2 |= 64;
      }

      int var4 = RNG.nextInt(3);
      if (var4 == 1) {
         var2 |= 1;
      } else if (var4 == 2) {
         var2 |= 2;
      }

      int var5 = RNG.nextInt(3);
      if (var5 == 1) {
         var1 |= 32;
      } else if (var5 == 2) {
         var2 |= 4;
      }

      if (RNG.nextFloat() < 0.45F) {
         var1 |= 1;
      }

      if (RNG.nextFloat() < 0.4F) {
         var1 |= 4;
      }

      if (RNG.nextFloat() < 0.35F) {
         var1 |= 16;
      }

      if (RNG.nextFloat() < 0.35F) {
         var1 |= 64;
      }

      if (RNG.nextFloat() < 0.4F) {
         var1 |= 128;
      }

      if (RNG.nextFloat() < 0.35F) {
         var1 |= 256;
      }

      if (RNG.nextFloat() < 0.3F) {
         var2 |= 32;
      }

      if (RNG.nextFloat() < 0.25F) {
         var2 |= 256;
      }

      if (RNG.nextFloat() < 0.45F) {
         var2 |= 128;
      }

      int var6 = RNG.nextInt(BoryaWardrobeClient.PALETTE_NAMES.length);
      BoryaWardrobeClient.sendSetFullOutfit(var1, var2, var6);
      this.pulsePreviewPhysics();
      if (this.field_22787 != null && this.field_22787.field_1724 != null) {
         this.field_22787.field_1724.method_5783(class_3417.field_26980, 0.45F, 1.35F);
      }
   }

   public boolean method_25403(double var1, double var3, int var5, double var6, double var8) {
      if (this.draggingSliderRow >= 0 && var5 == 0 && this.activeTab == 4) {
         this.updateSliderFromMouseX(this.draggingSliderRow, var1, false);
         return true;
      } else if (this.draggingPreview && var5 == 0) {
         float var10 = (float)var6 * 1.45F;
         this.previewYaw = class_3532.method_15393(this.previewYaw + var10);
         this.previewYawVel = class_3532.method_15363(var10 * 24.0F, -240.0F, 240.0F);
         this.previewPitch = class_3532.method_15363(this.previewPitch + (float)var8 * 0.55F, -28.0F, 22.0F);
         return true;
      } else {
         return super.method_25403(var1, var3, var5, var6, var8);
      }
   }

   public boolean method_25406(double var1, double var3, int var5) {
      if (var5 == 0 && this.draggingSliderRow >= 0) {
         this.updateSliderFromMouseX(this.draggingSliderRow, var1, true);
         this.draggingSliderRow = -1;
         return true;
      } else if (var5 == 0 && this.draggingPreview) {
         this.draggingPreview = false;
         return true;
      } else {
         return super.method_25406(var1, var3, var5);
      }
   }

   private float getSliderValue(BoryaWardrobeClient.PieceTransform var1, int var2) {
      return switch (var2) {
         case 0 -> var1.ox;
         case 1 -> var1.oy;
         case 2 -> var1.oz;
         case 3 -> var1.scale;
         case 4 -> var1.rx;
         case 5 -> var1.ry;
         case 6 -> var1.rz;
         default -> 0.0F;
      };
   }

   private void setSliderValue(int var1, float var2, boolean var3) {
      BoryaWardrobeScreen.GarmentDef var4 = GARMENTS[this.editorGarmentIdx];
      BoryaWardrobeClient.PieceTransform var5 = BoryaWardrobeClient.getTransformOrDefault(var4.key);
      float var6 = class_3532.method_15363(var2, SLIDER_MIN[var1], SLIDER_MAX[var1]);
      float var7 = var1 <= 2 ? 0.1F : (var1 == 3 ? 0.02F : 1.0F);
      var6 = Math.round(var6 / var7) * var7;
      if (Math.abs(var6 - SLIDER_DEF[var1]) < var7 * 0.55F) {
         var6 = SLIDER_DEF[var1];
      }

      switch (var1) {
         case 0:
            var5.ox = var6;
            break;
         case 1:
            var5.oy = var6;
            break;
         case 2:
            var5.oz = var6;
            break;
         case 3:
            var5.scale = var6;
            break;
         case 4:
            var5.rx = var6;
            break;
         case 5:
            var5.ry = var6;
            break;
         case 6:
            var5.rz = var6;
      }

      BoryaWardrobeClient.setTransform(var4.key, var5, var3);
   }

   private void nudgeSlider(int var1, float var2) {
      BoryaWardrobeScreen.GarmentDef var3 = GARMENTS[this.editorGarmentIdx];
      BoryaWardrobeClient.PieceTransform var4 = BoryaWardrobeClient.getTransformOrDefault(var3.key);
      this.setSliderValue(var1, this.getSliderValue(var4, var1) + var2, true);
   }

   private void updateSliderFromMouseX(int var1, double var2, boolean var4) {
      BoryaWardrobeScreen.Rect var5 = this.edTrackRects[var1];
      if (var5 != null && var5.w > 1) {
         float var6 = class_3532.method_15363((float)((var2 - var5.x) / var5.w), 0.0F, 1.0F);
         float var7 = class_3532.method_16439(var6, SLIDER_MIN[var1], SLIDER_MAX[var1]);
         this.setSliderValue(var1, var7, var4);
      }
   }

   private String formatSliderValue(int var1, float var2) {
      if (var1 <= 2) {
         return String.format(Locale.ROOT, "%+.1f", var2);
      } else {
         return var1 == 3 ? String.format(Locale.ROOT, "%.2fx", var2) : String.format(Locale.ROOT, "%+d°", Math.round(var2));
      }
   }

   public boolean method_25401(double var1, double var3, double var5, double var7) {
      if (this.stageRect != null && this.stageRect.contains(var1, var3)) {
         this.targetZoom = class_3532.method_15363(this.targetZoom + (float)var7 * 0.08F, 0.75F, 1.65F);
         return true;
      } else {
         return super.method_25401(var1, var3, var5, var7);
      }
   }

   public boolean method_25404(int var1, int var2, int var3) {
      if (var1 != 257 && var1 != 335) {
         return super.method_25404(var1, var2, var3);
      }

      this.method_25419();
      return true;
   }

   public void method_25420(class_332 var1, int var2, int var3, float var4) {
      var1.method_25294(0, 0, this.field_22789, this.field_22790, -1744370418);
      this.recomputeLayout();
      long var5 = class_156.method_658();
      float var7 = this.lastTickMs <= 0L ? 0.016F : class_3532.method_15363((float)(var5 - this.lastTickMs) * 0.001F, 0.001F, 0.05F);
      this.lastTickMs = var5;
      if (!this.draggingPreview) {
         if (Math.abs(this.previewYawVel) > 0.4F) {
            this.previewYaw = class_3532.method_15393(this.previewYaw + this.previewYawVel * var7);
            this.previewYawVel = this.previewYawVel * (float)Math.exp(-var7 * 5.0);
         } else if (this.autoSpin) {
            this.previewYaw = class_3532.method_15393(this.previewYaw + 24.0F * var7);
         }
      }

      this.previewZoom = class_3532.method_16439(1.0F - (float)Math.exp(-var7 * 12.0), this.previewZoom, this.targetZoom);
      int var8 = BoryaWardrobeClient.getPrimaryColor();
      int var9 = BoryaWardrobeClient.getSecondaryColor();
      int var10 = BoryaWardrobeClient.getAccentColor();
      int var11 = BoryaWardrobeClient.getEffectiveGarmentsMask();
      int var12 = BoryaWardrobeClient.getEffectiveExtraMask();
      int var13 = Integer.bitCount(var11 & 511) + Integer.bitCount(var12 & 511);
      int var14 = this.panelX;
      int var15 = this.panelY;
      int var16 = var14 + this.panelW;
      int var17 = var15 + this.panelH;
      var1.method_25294(var14 + 5, var15 + 6, var16 + 5, var17 + 6, -2013265920);
      var1.method_25294(var14, var15, var16, var17, -233697254);
      var1.method_25296(var14, var15, var16, var15 + 26, 939524096 | var9, 100663296 | var8);
      var1.method_25294(var14, var15, var16, var15 + 2, 0xFF000000 | var10);
      var1.method_25294(var14, var15 + 2, var14 + 1, var17, -13028787);
      var1.method_25294(var16 - 1, var15 + 2, var16, var17, -13028787);
      var1.method_25294(var14, var17 - 1, var16, var17, -13028787);
      var1.method_25294(var14 + 10, var15 + 25, var16 - 10, var15 + 26, 1157627903);
      var1.method_51433(this.field_22793, "✦ Примерочная Бори", var14 + 11, var15 + 9, -5459, true);
      int var18 = BoryaWardrobeClient.getPaletteIndex();
      String var19 = "ЛКМ 3D · Колёсико зум";
      var1.method_51433(this.field_22793, var19, this.closeRect.x - 10 - this.field_22793.method_1727(var19), var15 + 9, -6515534, false);
      this.drawPillButton(var1, this.closeRect, "✕", -6405034, -16439, this.closeRect.contains(var2, var3));
      this.renderStudioStage(var1, this.stageRect, var8, var9, var10, var5);
      this.renderLiveBoryaPreview(
         var1, this.stageRect.x + 1, this.stageRect.y + 1, this.stageRect.x + this.stageRect.w - 1, this.stageRect.y + this.stageRect.h - 1
      );
      String var20 = var13 + "/18";
      int var21 = this.field_22793.method_1727(var20) + 10;
      this.drawGlassRect(var1, this.stageRect.x + 5, this.stageRect.y + 5, var21, 14, -1441394143, -1442840576 | var8);
      var1.method_51433(this.field_22793, var20, this.stageRect.x + 10, this.stageRect.y + 8, -5206, false);
      String[] var22 = new String[]{"⟳", "~", "↺"};

      for (int var23 = 0; var23 < 3; var23++) {
         BoryaWardrobeScreen.Rect var24 = this.stageBtnRects[var23];
         boolean var25 = var24.contains(var2, var3);
         boolean var26 = var23 == 0 && this.autoSpin;
         int var27 = var26 ? -872415232 | var8 : (var25 ? -868929974 : -1441262556);
         int var28 = var26 ? 0xFF000000 | var10 : (var25 ? -3621150 : -11581848);
         this.drawGlassRect(var1, var24.x, var24.y, var24.w, var24.h, var27, var28);
         var1.method_25300(this.field_22793, var22[var23], var24.x + var24.w / 2, var24.y + 4, var26 ? 0xFF000000 | var10 : (var25 ? -1 : -2962714));
      }

      this.drawPillButton(var1, this.randomRect, "✦ Случайно", -2845142, -6754, this.randomRect.contains(var2, var3));
      this.drawPillButton(var1, this.clearRect, "✕ Снять", -4699044, -18236, this.clearRect.contains(var2, var3));

      for (int var39 = 0; var39 < 5; var39++) {
         BoryaWardrobeScreen.Rect var43 = this.tabRects[var39];
         if (var43 != null) {
            boolean var49 = var39 == this.activeTab;
            boolean var54 = var43.contains(var2, var3);
            int var58 = var49 ? -301989888 | blendRgb(2301235, var8, 0.34F) : (var54 ? -584638154 : -870837214);
            int var62 = var49 ? 0xFF000000 | var10 : (var54 ? -8556388 : -13357755);
            this.drawGlassRect(var1, var43.x, var43.y, var43.w, var43.h, var58, var62);
            if (var49) {
               var1.method_25294(var43.x + 2, var43.y + var43.h - 2, var43.x + var43.w - 2, var43.y + var43.h, 0xFF000000 | var10);
            }

            var1.method_25300(this.field_22793, TAB_LABELS[var39], var43.x + var43.w / 2, var43.y + 5, var49 ? -2862 : (var54 ? -1383429 : -4936760));
         }
      }

      if (this.activeTab == 4) {
         this.renderEditorPanel(var1, var2, var3, var8, var10);
      } else {
         List var40 = this.currentTabItems();

         for (int var44 = 0; var44 < var40.size() && var44 < this.cardRects.length; var44++) {
            BoryaWardrobeScreen.Rect var50 = this.cardRects[var44];
            if (var50 != null) {
               this.renderGarmentCard(var1, var50, (BoryaWardrobeScreen.GarmentDef)var40.get(var44), var2, var3, var8, var10);
            }
         }
      }

      if (this.activeTab == 3) {
         BoryaWardrobeScreen.Rect var41 = this.presetRects[0];
         if (var41 != null) {
            var1.method_51433(this.field_22793, "Готовые образы:", var41.x, var41.y - 10, -5923651, false);
         }

         for (int var45 = 0; var45 < PRESETS.length; var45++) {
            BoryaWardrobeScreen.Rect var51 = this.presetRects[var45];
            if (var51 != null) {
               BoryaWardrobeScreen.PresetDef var55 = PRESETS[var45];
               boolean var59 = var11 == var55.baseMask && var12 == var55.extraMask && var18 == var55.palette;
               boolean var63 = var51.contains(var2, var3);
               int var29 = BoryaWardrobeClient.PALETTE_PRIMARY[var55.palette];
               int var30 = BoryaWardrobeClient.PALETTE_ACCENT[var55.palette];
               int var31 = var59 ? -301989888 | blendRgb(2235440, var29, 0.38F) : (var63 ? -299096772 : -585427162);
               int var32 = var59 ? 0xFF000000 | var30 : (var63 ? -7569488 : -13094582);
               this.drawGlassRect(var1, var51.x, var51.y, var51.w, var51.h, var31, var32);
               var1.method_25294(var51.x + 3, var51.y + 3, var51.x + 6, var51.y + var51.h - 3, 0xFF000000 | var29);
               var1.method_25294(var51.x + 6, var51.y + 3, var51.x + 8, var51.y + var51.h - 3, 0xFF000000 | var30);
               var1.method_51433(this.field_22793, var55.label, var51.x + 12, var51.y + (var51.h - 8) / 2, var59 ? -5220 : (var63 ? -1 : -2831128), false);
            }
         }

         BoryaWardrobeScreen.Rect var46 = this.slotRects[0];
         if (var46 != null) {
            var1.method_51433(this.field_22793, "Слоты (ЛКМ надеть · ПКМ сохр. · ✕ очист.):", var46.x, var46.y - 10, -5923651, false);
         }

         for (int var52 = 0; var52 < 3; var52++) {
            BoryaWardrobeScreen.Rect var56 = this.slotRects[var52];
            if (var56 != null) {
               BoryaWardrobeClient.SavedSlot var60 = BoryaWardrobeClient.getSavedSlot(var52);
               boolean var64 = var56.contains(var2, var3);
               boolean var66 = var60.occupied;
               boolean var68 = var66 && var64 && var2 >= var56.x + var56.w - 15;
               int var70 = var66 ? BoryaWardrobeClient.PALETTE_PRIMARY[var60.palette] : 5392746;
               int var72 = var66 ? BoryaWardrobeClient.PALETTE_ACCENT[var60.palette] : 9405613;
               int var33 = var64 ? -299096772 : (var66 ? -585229781 : -1156247009);
               int var34 = var64 ? -6319676 : (var66 ? -1157627904 | var72 : -13357500);
               this.drawGlassRect(var1, var56.x, var56.y, var56.w, var56.h, var33, var34);
               if (var66) {
                  var1.method_25294(var56.x + 3, var56.y + 3, var56.x + 7, var56.y + var56.h - 3, 0xFF000000 | var70);
                  int var35 = var56.x + var56.w - 14;
                  int var36 = var56.y + 2;
                  int var37 = var56.x + var56.w - 2;
                  int var38 = var56.y + var56.h - 2;
                  var1.method_25294(var35, var36, var37, var38, var68 ? -862047416 : 1429874230);
                  var1.method_25300(this.field_22793, "✕", (var35 + var37) / 2, var56.y + (var56.h - 8) / 2, var68 ? -1 : -1727310);
               }

               String var75 = var66 ? "Слот " + (var52 + 1) : "+ Слот " + (var52 + 1);
               int var76 = var66 ? var56.x + (var56.w - 10) / 2 + 2 : var56.x + var56.w / 2;
               var1.method_25300(this.field_22793, var75, var76, var56.y + (var56.h - 8) / 2, var66 ? -1383681 : -7568730);
            }
         }
      }

      if (this.activeTab != 4) {
         int var42 = -1;

         for (int var47 = 0; var47 < 16; var47++) {
            if (this.swatchRects[var47].contains(var2, var3)) {
               var42 = var47;
               break;
            }
         }

         int var48 = var42 >= 0 ? var42 : var18;
         String var53 = var42 >= 0 ? "Предпросмотр палитры: " : "Палитра: ";
         var1.method_51433(this.field_22793, var53, this.swatchRects[0].x, this.paletteLabelY, -4936501, false);
         var1.method_51433(
            this.field_22793,
            BoryaWardrobeClient.PALETTE_NAMES[var48],
            this.swatchRects[0].x + this.field_22793.method_1727(var53),
            this.paletteLabelY,
            0xFF000000 | BoryaWardrobeClient.PALETTE_ACCENT[var48],
            false
         );

         for (int var57 = 0; var57 < 16; var57++) {
            BoryaWardrobeScreen.Rect var61 = this.swatchRects[var57];
            boolean var65 = var57 == var18;
            boolean var67 = var57 == var42;
            int var69 = var65 ? -8085 : (var67 ? -1515777 : -12963251);
            var1.method_25294(var61.x - 1, var61.y - 1, var61.x + var61.w + 1, var61.y + var61.h + 1, var69);
            int var71 = 0xFF000000 | BoryaWardrobeClient.PALETTE_PRIMARY[var57];
            int var73 = 0xFF000000 | BoryaWardrobeClient.PALETTE_SECONDARY[var57];
            int var74 = 0xFF000000 | BoryaWardrobeClient.PALETTE_ACCENT[var57];
            var1.method_25294(var61.x, var61.y, var61.x + var61.w, var61.y + var61.h, var71);
            var1.method_25294(var61.x, var61.y + var61.h - 4, var61.x + var61.w - 6, var61.y + var61.h, var73);
            var1.method_25294(var61.x + var61.w - 6, var61.y + 1, var61.x + var61.w - 1, var61.y + var61.h - 1, var74);
         }
      }

      if (this.toastText != null && var5 < this.toastUntilMs) {
         var1.method_51433(this.field_22793, "✦ " + this.toastText, this.swatchRects[0].x, this.doneRect.y + 6, -5965888, false);
      }

      this.drawPillButton(var1, this.revertRect, "↺ Отмена", -8687456, -1909761, this.revertRect.contains(var2, var3));
      this.drawPillButton(var1, this.doneRect, "✔ Готово", var8 | 0xFF000000, var10 | 0xFF000000, this.doneRect.contains(var2, var3));
   }

   private void renderEditorPanel(class_332 var1, int var2, int var3, int var4, int var5) {
      BoryaWardrobeScreen.GarmentDef var6 = GARMENTS[this.editorGarmentIdx];
      boolean var7 = this.isGarmentEquipped(var6);
      boolean var8 = BoryaWardrobeClient.hasCustomTransform(var6.key);
      BoryaWardrobeClient.PieceTransform var9 = BoryaWardrobeClient.getTransformOrDefault(var6.key);
      if (this.edPrevRect != null) {
         this.drawPillButton(var1, this.edPrevRect, "◀", -8687456, -1383429, this.edPrevRect.contains(var2, var3));
      }

      if (this.edNextRect != null) {
         this.drawPillButton(var1, this.edNextRect, "▶", -8687456, -1383429, this.edNextRect.contains(var2, var3));
      }

      if (this.edNameRect != null) {
         this.drawGlassRect(
            var1,
            this.edNameRect.x,
            this.edNameRect.y,
            this.edNameRect.w,
            this.edNameRect.h,
            var7 ? -301989888 | blendRgb(2104110, var4, 0.28F) : -585492956,
            var8 ? -10133 : (var7 ? 0xFF000000 | var5 : -12962995)
         );
         var1.method_51427(var6.icon, this.edNameRect.x + 3, this.edNameRect.y + (this.edNameRect.h - 16) / 2);
         String var10 = var6.name + (var8 ? " ✦" : "");
         var1.method_51433(this.field_22793, var10, this.edNameRect.x + 22, this.edNameRect.y + (this.edNameRect.h - 8) / 2, var7 ? -2600 : -5594430, false);
      }

      if (this.edEquipRect != null) {
         this.drawPillButton(
            var1, this.edEquipRect, var7 ? "Снять" : "Надеть", var7 ? -13653914 : -2845142, var7 ? -2555928 : -5206, this.edEquipRect.contains(var2, var3)
         );
      }

      for (int var28 = 0; var28 < 7; var28++) {
         BoryaWardrobeScreen.Rect var11 = this.edRowRects[var28];
         BoryaWardrobeScreen.Rect var12 = this.edMinusRects[var28];
         BoryaWardrobeScreen.Rect var13 = this.edTrackRects[var28];
         BoryaWardrobeScreen.Rect var14 = this.edPlusRects[var28];
         if (var11 != null && var12 != null && var13 != null && var14 != null) {
            float var15 = this.getSliderValue(var9, var28);
            float var16 = class_3532.method_15363((var15 - SLIDER_MIN[var28]) / (SLIDER_MAX[var28] - SLIDER_MIN[var28]), 0.0F, 1.0F);
            float var17 = class_3532.method_15363((SLIDER_DEF[var28] - SLIDER_MIN[var28]) / (SLIDER_MAX[var28] - SLIDER_MIN[var28]), 0.0F, 1.0F);
            boolean var18 = Math.abs(var15 - SLIDER_DEF[var28]) > 0.005F;
            int var19 = var11.y + (var11.h - 8) / 2;
            var1.method_51433(this.field_22793, SLIDER_LABELS[var28], var11.x + 1, var19, var18 ? -5206 : -3818023, false);
            this.drawGlassRect(var1, var12.x, var12.y, var12.w, var12.h, var12.contains(var2, var3) ? -583520433 : -1155786711, -12108191);
            var1.method_25300(this.field_22793, "-", var12.x + var12.w / 2, var19, -1383429);
            this.drawGlassRect(var1, var14.x, var14.y, var14.w, var14.h, var14.contains(var2, var3) ? -583520433 : -1155786711, -12108191);
            var1.method_25300(this.field_22793, "+", var14.x + var14.w / 2, var19, -1383429);
            int var20 = var13.y + var13.h / 2 - 2;
            byte var21 = 4;
            var1.method_25294(var13.x, var20, var13.x + var13.w, var20 + var21, -14410189);
            int var22 = var13.x + Math.round(var17 * var13.w);
            int var23 = var13.x + Math.round(var16 * var13.w);
            int var24 = Math.min(var22, var23);
            int var25 = Math.max(var22, var23);
            if (var25 > var24) {
               var1.method_25294(var24, var20, var25, var20 + var21, 0xFF000000 | var5);
            }

            var1.method_25294(var22, var20 - 2, var22 + 1, var20 + var21 + 2, -1996488705);
            boolean var26 = this.draggingSliderRow == var28 || var13.contains(var2, var3);
            var1.method_25294(var23 - 3, var13.y + 1, var23 + 4, var13.y + var13.h - 1, var26 ? -3928 : (var18 ? 0xFF000000 | var5 : -2831128));
            String var27 = this.formatSliderValue(var28, var15);
            var1.method_51433(this.field_22793, var27, var11.x + var11.w - this.field_22793.method_1727(var27), var19, var18 ? -6754 : -6318152, false);
         }
      }

      if (this.edResetOneRect != null) {
         this.drawPillButton(var1, this.edResetOneRect, "↺ Сброс вещи", -7051068, -1516801, this.edResetOneRect.contains(var2, var3));
      }

      if (this.edResetAllRect != null) {
         this.drawPillButton(var1, this.edResetAllRect, "↺ Сброс всех", -4699044, -15668, this.edResetAllRect.contains(var2, var3));
      }
   }

   private void renderGarmentCard(class_332 var1, BoryaWardrobeScreen.Rect var2, BoryaWardrobeScreen.GarmentDef var3, int var4, int var5, int var6, int var7) {
      boolean var8 = this.isGarmentEquipped(var3);
      boolean var9 = var2.contains(var4, var5);
      int var10 = var8 ? (var9 ? blendRgb(2629946, var6, 0.44F) : blendRgb(2038317, var6, 0.34F)) | -301989888 : (var9 ? -299228360 : -585492956);
      int var11 = var8 ? 0xFF000000 | var7 : (var9 ? -8161884 : -13291961);
      this.drawGlassRect(var1, var2.x, var2.y, var2.w, var2.h, var10, var11);
      if (var8) {
         var1.method_25294(var2.x + 1, var2.y + 2, var2.x + 3, var2.y + var2.h - 2, 0xFF000000 | var7);
      }

      int var12 = var2.y + (var2.h - 16) / 2;
      var1.method_51427(var3.icon, var2.x + 5, var12);
      int var13 = var2.x + 25;
      boolean var14 = var2.h >= 25;
      int var15 = var14 ? var2.y + var2.h / 2 - 8 : var2.y + (var2.h - 8) / 2;
      String var16 = BoryaWardrobeClient.hasCustomTransform(var3.key) ? var3.name + " ✦" : var3.name;
      var1.method_51433(this.field_22793, var16, var13, var15, var8 ? -2340 : (var9 ? -1251588 : -4015400), false);
      if (var14) {
         var1.method_51433(this.field_22793, var3.slotTag, var13, var15 + 10, var8 ? -3817764 : -9476217, false);
      }

      byte var17 = 20;
      byte var18 = 10;
      int var19 = var2.x + var2.w - var17 - 6;
      int var20 = var2.y + (var2.h - var18) / 2;
      int var21 = var8 ? -13653914 : -14147019;
      int var22 = var8 ? var19 + var17 - 8 : var19 + 2;
      var1.method_25294(var19, var20, var19 + var17, var20 + var18, var21);
      var1.method_25294(var22, var20 + 2, var22 + 6, var20 + var18 - 2, var8 ? -1507342 : -9081713);
   }

   public void method_25394(class_332 var1, int var2, int var3, float var4) {
      super.method_25394(var1, var2, var3, var4);
      String[] var5 = new String[]{"Автоповорот 360°", "Импульс ветерка (физика)", "Сбросить камеру"};

      for (int var6 = 0; var6 < 3; var6++) {
         if (this.stageBtnRects[var6] != null && this.stageBtnRects[var6].contains(var2, var3)) {
            var1.method_51438(this.field_22793, class_2561.method_43470(var5[var6]), var2, var3);
            break;
         }
      }
   }

   private void renderStudioStage(class_332 var1, BoryaWardrobeScreen.Rect var2, int var3, int var4, int var5, long var6) {
      int var8 = var2.x;
      int var9 = var2.y;
      int var10 = var2.x + var2.w;
      int var11 = var2.y + var2.h;
      int var12 = 0xFF000000 | blendRgb(1578283, var4, 0.2F);
      int var13 = 0xFF000000 | blendRgb(3090248, var3, 0.28F);
      var1.method_25296(var8, var9, var10, var11, var12, var13);
      int var14 = (var8 + var10) / 2;
      int var15 = (var9 + var11) / 2 - 12;
      var1.method_25294(var14 - 58, var15 - 64, var14 + 58, var15 + 64, 268435456 | var5);
      var1.method_25294(var14 - 42, var15 - 46, var14 + 42, var15 + 46, 352316616);
      var1.method_25294(var14 - 26, var15 - 28, var14 + 26, var15 + 28, 385875967);
      int var16 = var11 - 24;
      var1.method_25296(var8 + 1, var16 - 12, var10 - 1, var11 - 1, 0, 838860800 | var3);
      var1.method_25294(var14 - 52, var16 + 4, var14 + 52, var16 + 14, 1426063360);
      var1.method_25294(var14 - 46, var16, var14 + 46, var16 + 9, -14870485);
      var1.method_25294(var14 - 41, var16 - 3, var14 + 41, var16 + 5, -13949888);
      var1.method_25294(var14 - 37, var16 - 4, var14 + 37, var16 - 2, -872415232 | var5);
      var1.method_25294(var14 - 22, var16 - 2, var14 + 22, var16 + 2, 1711276032);
      float var17 = (float)(var6 % 60000L) * 0.001F;
      int var18 = Math.max(12, var2.w - 12);
      int var19 = Math.max(12, var2.h - 22);

      for (int var20 = 0; var20 < 12; var20++) {
         int var21 = var8 + 6 + (var20 * 41 + 17) % var18;
         float var22 = (var17 * (0.18F + var20 % 3 * 0.07F) + var20 * 0.29F) % 1.0F;
         int var23 = var11 - 14 - Math.round(var22 * var19);
         int var24 = var20 % 2 == 0 ? 1711276032 : 1140850688;
         var1.method_25294(var21, var23, var21 + 2, var23 + 2, var24 | (var20 % 3 == 0 ? 16770720 : var5));
      }

      var1.method_25294(var8, var9, var10, var9 + 1, -11122061);
      var1.method_25294(var8, var11 - 1, var10, var11, -11122061);
      var1.method_25294(var8, var9, var8 + 1, var11, -11122061);
      var1.method_25294(var10 - 1, var9, var10, var11, -11122061);
   }

   private void drawGlassRect(class_332 var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      var1.method_25294(var2, var3, var2 + var4, var3 + var5, var6);
      var1.method_25294(var2, var3, var2 + var4, var3 + 1, var7);
      var1.method_25294(var2, var3 + var5 - 1, var2 + var4, var3 + var5, var7);
      var1.method_25294(var2, var3, var2 + 1, var3 + var5, var7);
      var1.method_25294(var2 + var4 - 1, var3, var2 + var4, var3 + var5, var7);
   }

   private void drawPillButton(class_332 var1, BoryaWardrobeScreen.Rect var2, String var3, int var4, int var5, boolean var6) {
      int var7 = var6 ? -301989888 | blendRgb(2235440, var4 & 16777215, 0.42F) : -585492956;
      int var8 = var6 ? 0xFF000000 | var5 & 16777215 : -1442840576 | var4 & 16777215;
      this.drawGlassRect(var1, var2.x, var2.y, var2.w, var2.h, var7, var8);
      var1.method_25294(var2.x + 2, var2.y + 1, var2.x + var2.w - 2, var2.y + 2, var6 ? var8 : 1711276032 | var4 & 16777215);
      var1.method_25300(this.field_22793, var3, var2.x + var2.w / 2, var2.y + (var2.h - 8) / 2, var6 ? -1 : var5);
   }

   private void renderLiveBoryaPreview(class_332 var1, int var2, int var3, int var4, int var5) {
      class_310 var6 = this.field_22787;
      if (var6 != null && var6.field_1687 != null) {
         BoryaEntity var7 = findNearestPreviewBorya(var6);
         if (var7 == null) {
            var1.method_25300(this.field_22793, "Подойди к Боре", (var2 + var4) / 2, (var3 + var5) / 2 - 6, -5265724);
            var1.method_25300(this.field_22793, "для 3D-примерочной", (var2 + var4) / 2, (var3 + var5) / 2 + 6, -5265724);
         } else {
            float var8 = var7.field_6283;
            float var9 = var7.field_6220;
            float var10 = var7.method_36454();
            float var11 = var7.field_5982;
            float var12 = var7.method_36455();
            float var13 = var7.field_6004;
            float var14 = var7.field_6241;
            float var15 = var7.field_6259;

            try {
               var1.method_44379(var2, var3, var4, var5);
               float var16 = 180.0F + this.previewYaw;
               var7.field_6283 = var16;
               var7.field_6220 = var16;
               var7.method_36456(var16);
               var7.field_5982 = var16;
               var7.method_36457(0.0F);
               var7.field_6004 = 0.0F;
               var7.field_6241 = var16;
               var7.field_6259 = var16;
               float var17 = Math.max(0.5F, var7.method_55693());
               Quaternionf var18 = new Quaternionf().rotateZ((float) Math.PI);
               Quaternionf var19 = new Quaternionf().rotateX((float)Math.toRadians(this.previewPitch));
               var18.mul(var19);
               float var20 = Math.max(120.0F, var5 - var3);
               float var21 = Math.min(68.0F, Math.max(48.0F, var20 * 0.3F));
               float var22 = (var2 + var4) * 0.5F;
               float var23 = (var3 + var5) * 0.5F + 16.0F;
               Vector3f var24 = new Vector3f(0.0F, var7.method_17682() * 0.5F + 0.06F * var17, 0.0F);
               class_490.method_48472(var1, var22, var23, var21 * this.previewZoom / var17, var24, var18, var19, var7);
            } catch (Throwable var28) {
            } finally {
               var1.method_44380();
               var7.field_6283 = var8;
               var7.field_6220 = var9;
               var7.method_36456(var10);
               var7.field_5982 = var11;
               var7.method_36457(var12);
               var7.field_6004 = var13;
               var7.field_6241 = var14;
               var7.field_6259 = var15;
            }
         }
      }
   }

   private static BoryaEntity findNearestPreviewBorya(class_310 var0) {
      List var1 = BoryaEmoteClient.getCachedBoryas(var0.field_1687);
      BoryaEntity var2 = null;
      double var3 = Double.MAX_VALUE;

      for (BoryaEntity var6 : var1) {
         if (var6 != null && var6.method_5805() && !var6.method_31481()) {
            double var7 = var0.field_1724 != null ? var6.method_5858(var0.field_1724) : 0.0;
            if (var7 < var3) {
               var3 = var7;
               var2 = var6;
            }
         }
      }

      return var2;
   }

   private static int blendRgb(int var0, int var1, float var2) {
      int var3 = var0 >>> 16 & 0xFF;
      int var4 = var0 >>> 8 & 0xFF;
      int var5 = var0 & 0xFF;
      int var6 = var1 >>> 16 & 0xFF;
      int var7 = var1 >>> 8 & 0xFF;
      int var8 = var1 & 0xFF;
      int var9 = class_3532.method_15340(Math.round(var3 + (var6 - var3) * var2), 0, 255);
      int var10 = class_3532.method_15340(Math.round(var4 + (var7 - var4) * var2), 0, 255);
      int var11 = class_3532.method_15340(Math.round(var5 + (var8 - var5) * var2), 0, 255);
      return var9 << 16 | var10 << 8 | var11;
   }

   private record GarmentDef(int tab, boolean extra, int bit, String key, String name, String slotTag, class_1799 icon) {
   }

   private record PresetDef(String label, int baseMask, int extraMask, int palette) {
   }

   private record Rect(int x, int y, int w, int h) {
      boolean contains(double var1, double var3) {
         return var1 >= this.x && var1 < this.x + this.w && var3 >= this.y && var3 < this.y + this.h;
      }
   }
}
