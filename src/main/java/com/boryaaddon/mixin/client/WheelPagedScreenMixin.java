package com.boryaaddon.mixin.client;

import com.boryaaddon.client.WheelPageState;
import java.lang.reflect.Field;
import java.util.List;
import net.donila.friend.client.wheel.WheelScreen;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WheelScreen.class, remap = false)
public abstract class WheelPagedScreenMixin extends class_437 {
   @Unique
   private static Field boryaaddon$btnXField;
   @Unique
   private static Field boryaaddon$btnYField;
   @Unique
   private static boolean boryaaddon$btnFieldsResolved;
   @Shadow(remap = false)
   private String папка;
   @Shadow(remap = false)
   private boolean начато;
   @Shadow(remap = false)
   private List<?> кнопки;
   @Shadow(remap = false)
   private float радиус;
   @Shadow(remap = false)
   private float доля;
   @Shadow(remap = false)
   private float cx;
   @Shadow(remap = false)
   private float cy;

   protected WheelPagedScreenMixin() {
      super(null);
   }

   @Shadow(remap = false)
   private void открытьПапку(String var1) {
   }

   @Unique
   private static void boryaaddon$ensureButtonFields(Object var0) {
      if (!boryaaddon$btnFieldsResolved && var0 != null) {
         boryaaddon$btnFieldsResolved = true;

         try {
            Class var1 = var0.getClass();
            Field var2 = var1.getDeclaredField("местоX");
            Field var3 = var1.getDeclaredField("местоY");
            var2.setAccessible(true);
            var3.setAccessible(true);
            boryaaddon$btnXField = var2;
            boryaaddon$btnYField = var3;
         } catch (Throwable var4) {
         }
      }
   }

   @Inject(method = "method_25426()V", at = @At("HEAD"), remap = false)
   private void boryaaddon$resetPageOnOpen(CallbackInfo var1) {
      if (!this.начато) {
         WheelPageState.reset();
      }
   }

   @Inject(target = @Desc("разложить"), at = @At("HEAD"))
   private void boryaaddon$resetCenterBeforeLayout(CallbackInfo var1) {
      if (this.field_22790 > 0) {
         this.cy = this.field_22790 / 2.0F;
      }
   }

   @Inject(target = @Desc("разложить"), at = @At("RETURN"))
   private void boryaaddon$clampWheelBelowPageBar(CallbackInfo var1) {
      if (this.папка == null || this.папка.isEmpty()) {
         if (WheelPageState.isPagingActive() && this.кнопки != null && !this.кнопки.isEmpty()) {
            int var2 = this.field_22790;
            if (var2 > 40) {
               boryaaddon$ensureButtonFields(this.кнопки.get(0));
               if (boryaaddon$btnXField != null && boryaaddon$btnYField != null) {
                  try {
                     int var3 = this.кнопки.size();
                     float[] var4 = new float[var3];
                     float[] var5 = new float[var3];

                     for (int var6 = 0; var6 < var3; var6++) {
                        Object var7 = this.кнопки.get(var6);
                        var4[var6] = boryaaddon$btnXField.getFloat(var7);
                        var5[var6] = boryaaddon$btnYField.getFloat(var7);
                     }

                     float var18 = 28.0F;
                     float var19 = Math.max(var18 + 60.0F, var2 - 12.0F);
                     float var8 = var19 - var18;
                     float var9 = 11.0F * this.доля;
                     float var10 = (this.радиус + 6.0F) * this.доля;
                     float var11 = this.cy - var10;
                     float var12 = this.cy + var10;

                     for (int var13 = 0; var13 < var3; var13++) {
                        if (var5[var13] - var9 < var11) {
                           var11 = var5[var13] - var9;
                        }

                        if (var5[var13] + var9 > var12) {
                           var12 = var5[var13] + var9;
                        }
                     }

                     float var22 = var12 - var11;
                     if (var22 > var8 && var22 > 1.0F) {
                        float var14 = Math.max(0.5F, var8 / var22);
                        this.доля *= var14;

                        for (int var15 = 0; var15 < var3; var15++) {
                           var4[var15] = this.cx + (var4[var15] - this.cx) * var14;
                           var5[var15] = this.cy + (var5[var15] - this.cy) * var14;
                        }

                        var9 = 11.0F * this.доля;
                        var10 = (this.радиус + 6.0F) * this.доля;
                        var11 = this.cy - var10;
                        var12 = this.cy + var10;

                        for (int var24 = 0; var24 < var3; var24++) {
                           if (var5[var24] - var9 < var11) {
                              var11 = var5[var24] - var9;
                           }

                           if (var5[var24] + var9 > var12) {
                              var12 = var5[var24] + var9;
                           }
                        }
                     }

                     float var23 = 0.0F;
                     if (var11 < var18) {
                        var23 = var18 - var11;
                        if (var12 + var23 > var19) {
                           var23 = (var18 + var19) * 0.5F - (var11 + var12) * 0.5F;
                        }
                     } else if (var12 > var19) {
                        var23 = var19 - var12;
                        if (var11 + var23 < var18) {
                           var23 = (var18 + var19) * 0.5F - (var11 + var12) * 0.5F;
                        }
                     }

                     this.cy += var23;

                     for (int var25 = 0; var25 < var3; var25++) {
                        Object var16 = this.кнопки.get(var25);
                        boryaaddon$btnXField.setFloat(var16, var4[var25]);
                        boryaaddon$btnYField.setFloat(var16, var5[var25] + var23);
                     }
                  } catch (Throwable var17) {
                  }
               }
            }
         }
      }
   }

   @Inject(method = "method_25404(III)Z", at = @At("HEAD"), cancellable = true, remap = false)
   private void boryaaddon$switchPageWithAD(int var1, int var2, int var3, CallbackInfoReturnable<Boolean> var4) {
      if (this.папка == null || this.папка.isEmpty()) {
         if (WheelPageState.isPagingActive()) {
            if (var1 != 65 && var1 != 263) {
               if ((var1 == 68 || var1 == 262) && WheelPageState.stepPage(1)) {
                  this.открытьПапку("");
                  var4.setReturnValue(true);
               }
            } else if (WheelPageState.stepPage(-1)) {
               this.открытьПапку("");
               var4.setReturnValue(true);
            }
         }
      }
   }

   @Inject(method = "method_25394(Lnet/minecraft/class_332;IIF)V", at = @At("TAIL"), remap = false)
   private void boryaaddon$renderPageBar(class_332 var1, int var2, int var3, float var4, CallbackInfo var5) {
      if (var1 != null && (this.папка == null || this.папка.isEmpty()) && WheelPageState.isPagingActive()) {
         class_310 var6 = class_310.method_1551();
         if (var6 != null && var6.field_1772 != null) {
            class_327 var7 = var6.field_1772;
            String var8 = "§e[A]  §f"
               + WheelPageState.getCurrentPageTitle()
               + " §7("
               + WheelPageState.getCurrentPageNumber()
               + "/"
               + WheelPageState.getTotalPages()
               + ")  §e[D]";
            int var9 = var7.method_1727(var8);
            int var10 = var1.method_51421() / 2;
            byte var11 = 6;
            int var12 = var10 - var9 / 2;
            var1.method_25294(var12 - 10, var11 - 3, var12 + var9 + 10, var11 + 11, -1206906856);
            var1.method_25294(var12 - 10, var11 + 11, var12 + var9 + 10, var11 + 12, -865184600);
            var1.method_25303(var7, var8, var12, var11, 16777215);
         }
      }
   }
}
