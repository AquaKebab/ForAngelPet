package com.boryaaddon.client;

import net.donila.friend.entity.WalkerEntity;
import net.minecraft.class_1304;
import net.minecraft.class_1802;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_591;
import net.minecraft.class_7833;
import net.minecraft.class_4587.class_4665;

public final class BoryaLiveClothingLayer extends class_3887<WalkerEntity, class_591<WalkerEntity>> {
   private static final class_2960 WHITE_TEX = class_2960.method_60656("textures/misc/white.png");
   private static final class_2960 KNIT_WOOL_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/knit_wool.png");
   private static final class_2960 HOODIE_FABRIC_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/hoodie_fabric.png");
   private static final class_2960 LEATHER_CRAFT_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/leather_craft.png");
   private static final class_2960 ROYAL_VELVET_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/royal_velvet.png");
   private static final class_2960 FLUFF_FUR_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/fluff_fur.png");
   private static final class_2960 CYBER_METAL_TEX = class_2960.method_60655("boryaaddon", "textures/wardrobe/cyber_metal.png");
   private static final class_1921 RT_WHITE = class_1921.method_23578(WHITE_TEX);
   private static final class_1921 RT_KNIT_WOOL = class_1921.method_23578(KNIT_WOOL_TEX);
   private static final class_1921 RT_HOODIE_FABRIC = class_1921.method_23578(HOODIE_FABRIC_TEX);
   private static final class_1921 RT_LEATHER_CRAFT = class_1921.method_23578(LEATHER_CRAFT_TEX);
   private static final class_1921 RT_ROYAL_VELVET = class_1921.method_23578(ROYAL_VELVET_TEX);
   private static final class_1921 RT_FLUFF_FUR = class_1921.method_23578(FLUFF_FUR_TEX);
   private static final class_1921 RT_CYBER_METAL = class_1921.method_23578(CYBER_METAL_TEX);
   private static final class_1921 RT_TRANSLUCENT_WHITE = class_1921.method_23580(WHITE_TEX);
   private static final float PX = 0.0625F;

   public BoryaLiveClothingLayer(class_3883<WalkerEntity, class_591<WalkerEntity>> var1) {
      super(var1);
   }

   private static class_4588 solid(class_4597 var0, class_2960 var1) {
      if (var1 == WHITE_TEX) {
         return var0.getBuffer(RT_WHITE);
      } else if (var1 == KNIT_WOOL_TEX) {
         return var0.getBuffer(RT_KNIT_WOOL);
      } else if (var1 == HOODIE_FABRIC_TEX) {
         return var0.getBuffer(RT_HOODIE_FABRIC);
      } else if (var1 == LEATHER_CRAFT_TEX) {
         return var0.getBuffer(RT_LEATHER_CRAFT);
      } else if (var1 == ROYAL_VELVET_TEX) {
         return var0.getBuffer(RT_ROYAL_VELVET);
      } else if (var1 == FLUFF_FUR_TEX) {
         return var0.getBuffer(RT_FLUFF_FUR);
      } else {
         return var1 == CYBER_METAL_TEX ? var0.getBuffer(RT_CYBER_METAL) : var0.getBuffer(class_1921.method_23578(var1));
      }
   }

   public void render(class_4587 var1, class_4597 var2, int var3, WalkerEntity var4, float var5, float var6, float var7, float var8, float var9, float var10) {
      if (var4 != null && !var4.method_5767() && BoryaWardrobeClient.isWardrobeActive()) {
         class_310 var11 = class_310.method_1551();
         boolean var12 = var11 != null && var11.field_1755 instanceof BoryaWardrobeScreen;
         double var13 = !var12 && var11 != null && var11.field_1724 != null ? var4.method_5858(var11.field_1724) : 0.0;
         if (var12 || !(var13 > 6400.0)) {
            boolean var15 = var12 || var13 <= 400.0;

            try {
               int var16 = BoryaWardrobeClient.getEffectiveGarmentsMask();
               int var17 = BoryaWardrobeClient.getEffectiveExtraMask();
               if (var16 == 0 && var17 == 0) {
                  return;
               }

               BoryaWardrobeClient.ClothingPhysics var18 = BoryaWardrobeClient.stepForRender(var4, var8);
               class_591 var19 = (class_591)this.method_17165();
               if (var19 == null || var2 == null || var1 == null) {
                  return;
               }

               int var20 = BoryaWardrobeClient.getPrimaryColor();
               int var21 = BoryaWardrobeClient.getSecondaryColor();
               int var22 = BoryaWardrobeClient.getAccentColor();
               boolean var23 = !var4.method_6118(class_1304.field_6169).method_7960();
               boolean var24 = !var4.method_6118(class_1304.field_6174).method_7960()
                  && !var4.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
               boolean var25 = var4.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
               boolean var26 = !var4.method_6118(class_1304.field_6166).method_7960();
               boolean var27 = (var16 & 4) != 0;
               boolean var28 = (var16 & 1) != 0;
               boolean var29 = (var16 & 32) != 0;
               boolean var30 = (var17 & 1) != 0;
               boolean var31 = (var17 & 2) != 0 && !var30;
               boolean var32 = (var17 & 4) != 0;
               boolean var33 = (var17 & 8) != 0;
               boolean var34 = (var17 & 16) != 0;
               boolean var35 = (var17 & 32) != 0;
               boolean var36 = (var17 & 64) != 0;
               boolean var37 = (var17 & 128) != 0;
               boolean var38 = (var17 & 256) != 0;
               if ((var16 & 8) != 0) {
                  class_4588 var39 = solid(var2, WHITE_TEX);
                  if (var39 != null) {
                     renderCatTail(var1, var39, var3, var4, var19, var18);
                  }
               }

               if (var30) {
                  var1.method_22903();

                  try {
                     if (var24) {
                        var1.method_22905(1.07F, 1.02F, 1.09F);
                     }

                     renderHoodie(var1, var2, var3, var19, var18, var20, var21, var22);
                  } finally {
                     var1.method_22909();
                  }
               } else if (var31) {
                  var1.method_22903();

                  try {
                     if (var24) {
                        var1.method_22905(1.07F, 1.02F, 1.09F);
                     }

                     renderSweater(var1, var2, var3, var19, var20, var21, var22);
                  } finally {
                     var1.method_22909();
                  }
               }

               if (var37) {
                  var1.method_22903();

                  try {
                     if (var26) {
                        var1.method_22905(1.06F, 1.01F, 1.06F);
                     }

                     renderBoots(var1, var2, var3, var19, var20, var21, var22);
                  } finally {
                     var1.method_22909();
                  }
               }

               if (var29 && !var25) {
                  class_4588 var81 = solid(var2, LEATHER_CRAFT_TEX);
                  if (var81 != null) {
                     renderBackpack(var1, var81, var3, var19, var18, var20, var21, var22);
                  }
               } else if (var32 && !var25) {
                  renderCape(var1, var2, var3, var19, var18, var20, var21, var22);
               }

               if (var27 && var15) {
                  class_4588 var82 = solid(var2, LEATHER_CRAFT_TEX);
                  if (var82 != null) {
                     renderBellCollar(var1, var82, var3, var19, var18, var21);
                  }
               }

               if (var38 && var15) {
                  class_4588 var83 = solid(var2, ROYAL_VELVET_TEX);
                  if (var83 != null) {
                     renderBowtie(var1, var83, var3, var19, var20, var21, var22, var28);
                  }
               }

               if (var28) {
                  class_4588 var84 = solid(var2, KNIT_WOOL_TEX);
                  if (var84 != null) {
                     renderScarf(var1, var84, var3, var19, var18, var20, var21, var22, var27 || var38);
                  }
               }

               if (var15 && (var16 & 64) != 0) {
                  renderBeltLantern(var1, var2, var3, var19, var18, var20, var21, var22);
               }

               if (var15 && (var16 & 128) != 0) {
                  class_4588 var85 = solid(var2, KNIT_WOOL_TEX);
                  if (var85 != null) {
                     renderMittens(var1, var85, var3, var19, var20, var21, var22);
                  }
               }

               if (var15 && (var16 & 256) != 0) {
                  class_4588 var86 = solid(var2, WHITE_TEX);
                  if (var86 != null) {
                     renderShoulderSalmon(var1, var86, var3, var19, var18, var22, var28);
                  }
               }

               var1.method_22903();

               try {
                  if (var23) {
                     var1.method_22905(1.08F, 1.06F, 1.08F);
                  }

                  if ((var16 & 2) != 0) {
                     renderBeanie(var1, var2, var3, var19, var18, var20, var21, var22);
                  } else if (var33) {
                     renderHeadphonesSolid(var1, var2, var3, var19, var20, var21);
                  } else if (var34) {
                     renderCrown(var1, var2, var3, var19, var20, var22);
                  } else if (var36) {
                     class_4588 var87 = solid(var2, HOODIE_FABRIC_TEX);
                     if (var87 != null) {
                        renderBeret(var1, var87, var3, var19, var20, var21, var22);
                     }
                  }

                  if (var35 && var15) {
                     class_4588 var88 = solid(var2, HOODIE_FABRIC_TEX);
                     if (var88 != null) {
                        renderBow(var1, var88, var3, var19, var18, var20, var21, var22);
                     }
                  }
               } finally {
                  var1.method_22909();
               }

               if (var15 && (var16 & 16) != 0) {
                  class_4588 var89 = solid(var2, CYBER_METAL_TEX);
                  if (var89 != null) {
                     renderGlassesFrames(var1, var89, var3, var19, var20);
                  }
               }

               if (var15 && ((var16 & 16) != 0 || var33)) {
                  class_4588 var90 = var2.getBuffer(RT_TRANSLUCENT_WHITE);
                  if (var90 != null) {
                     if ((var16 & 16) != 0) {
                        renderGlassesLenses(var1, var90, var3, var19, var22);
                     }

                     if (var33) {
                        var1.method_22903();

                        try {
                           if (var23) {
                              var1.method_22905(1.08F, 1.06F, 1.08F);
                           }

                           renderHeadphonesGlow(var1, var90, var19, var22);
                        } finally {
                           var1.method_22909();
                        }
                     }
                  }
               }
            } catch (Throwable var80) {
            }
         }
      }
   }

   private static void applyCustomTransform(class_4587 var0, String var1, boolean var2) {
      BoryaWardrobeClient.PieceTransform var3 = BoryaWardrobeClient.getTransform(var1);
      if (var3 != null) {
         float var4 = var2 ? -1.0F : 1.0F;
         if (Math.abs(var3.ox) > 0.005F || Math.abs(var3.oy) > 0.005F || Math.abs(var3.oz) > 0.005F) {
            var0.method_46416(var3.ox * var4 * 0.0625F, var3.oy * 0.0625F, var3.oz * 0.0625F);
         }

         if (Math.abs(var3.ry) > 0.05F) {
            var0.method_22907(class_7833.field_40716.rotationDegrees(var3.ry * var4));
         }

         if (Math.abs(var3.rx) > 0.05F) {
            var0.method_22907(class_7833.field_40714.rotationDegrees(var3.rx));
         }

         if (Math.abs(var3.rz) > 0.05F) {
            var0.method_22907(class_7833.field_40718.rotationDegrees(var3.rz * var4));
         }

         if (Math.abs(var3.scale - 1.0F) > 0.005F) {
            var0.method_22905(var3.scale, var3.scale, var3.scale);
         }
      }
   }

   private static int rOf(int var0) {
      return var0 >>> 16 & 0xFF;
   }

   private static int gOf(int var0) {
      return var0 >>> 8 & 0xFF;
   }

   private static int bOf(int var0) {
      return var0 & 0xFF;
   }

   private static void renderCatTail(
      class_4587 var0, class_4588 var1, int var2, WalkerEntity var3, class_591<WalkerEntity> var4, BoryaWardrobeClient.ClothingPhysics var5
   ) {
      int var6 = BoryaEmoteClient.getFurColorIndex(var3.method_5628());
      short var7;
      short var8;
      short var9;
      short var10;
      short var11;
      short var12;
      switch (var6) {
         case 1:
            var7 = 214;
            var8 = 118;
            var9 = 46;
            var10 = 244;
            var11 = 218;
            var12 = 178;
            break;
         case 2:
            var7 = 236;
            var8 = 238;
            var9 = 242;
            var10 = 210;
            var11 = 216;
            var12 = 226;
            break;
         case 3:
            var7 = 132;
            var8 = 140;
            var9 = 152;
            var10 = 186;
            var11 = 194;
            var12 = 204;
            break;
         case 4:
            var7 = 112;
            var8 = 68;
            var9 = 44;
            var10 = 178;
            var11 = 130;
            var12 = 88;
            break;
         case 5:
            var7 = 64;
            var8 = 138;
            var9 = 214;
            var10 = 154;
            var11 = 212;
            var12 = 248;
            break;
         default:
            var7 = 24;
            var8 = 22;
            var9 = 28;
            var10 = 42;
            var11 = 38;
            var12 = 46;
      }

      float var13 = 1.0F + var5.tailPuff * 0.24F;
      float var14 = 0.85F * var13;
      float var15 = 0.78F * var13;
      float var16 = 0.72F * var13;
      float var17 = 0.64F * var13;
      var0.method_22903();

      try {
         var4.field_3391.method_22703(var0);
         applyCustomTransform(var0, "tail", false);
         var0.method_46416(0.0F, 0.6125F, 0.125F);
         var0.method_22907(class_7833.field_40716.rotation(var5.tailBaseYaw));
         var0.method_22907(class_7833.field_40714.rotation(var5.tailBasePitch));
         drawBox(var0, var1, var2, -var14, -var14, 0.0F, var14, var14, 3.2F, var7, var8, var9);
         var0.method_22903();

         try {
            var0.method_46416(0.0F, 0.0F, 0.1875F);
            var0.method_22907(class_7833.field_40716.rotation(var5.tailMidYaw));
            var0.method_22907(class_7833.field_40714.rotation(var5.tailMidPitch));
            drawBox(var0, var1, var2, -var15, -var15, 0.0F, var15, var15, 3.2F, var7, var8, var9);
            var0.method_22903();

            try {
               var0.method_46416(0.0F, 0.0F, 0.1875F);
               var0.method_22907(class_7833.field_40716.rotation(var5.tailTipYaw * 0.65F));
               var0.method_22907(class_7833.field_40714.rotation(var5.tailTipPitch * 0.45F + 0.14F));
               drawBox(var0, var1, var2, -var16, -var16, 0.0F, var16, var16, 3.0F, var7, var8, var9);
               var0.method_22903();

               try {
                  var0.method_46416(0.0F, 0.0F, 0.175F);
                  var0.method_22907(class_7833.field_40716.rotation(var5.tailTipYaw));
                  var0.method_22907(class_7833.field_40714.rotation(var5.tailTipPitch));
                  drawBox(var0, var1, var2, -var17, -var17, 0.0F, var17, var17, 2.6F, var10, var11, var12);
               } finally {
                  var0.method_22909();
               }
            } finally {
               var0.method_22909();
            }
         } finally {
            var0.method_22909();
         }
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBeanie(
      class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      class_4588 var8 = solid(var1, KNIT_WOOL_TEX);
      if (var8 != null) {
         var0.method_22903();

         try {
            var3.field_3398.method_22703(var0);
            applyCustomTransform(var0, "beanie", false);
            var0.method_46416(0.0F, -0.5F, 0.0F);
            var0.method_22907(class_7833.field_40718.rotation(var4.beanieTiltZ));
            var0.method_22907(class_7833.field_40714.rotation(var4.beanieTiltX));
            float var9 = 1.0F - var4.beanieSquish * 0.45F;
            float var10 = 1.0F + var4.beanieSquish * 0.22F;
            var0.method_22905(var10, var9, var10);
            drawBoxTex(var0, var8, var2, -4.45F, 0.2F, -4.45F, 4.45F, 2.3F, 4.45F, rOf(var6), gOf(var6), bOf(var6));
            drawBoxTex(var0, var8, var2, -4.52F, 1.35F, -4.52F, 4.52F, 1.95F, 4.52F, rOf(var7), gOf(var7), bOf(var7));
            drawBoxTex(var0, var8, var2, -4.15F, -1.5F, -4.15F, 4.15F, 0.35F, 4.15F, rOf(var5), gOf(var5), bOf(var5));
            drawBoxTex(var0, var8, var2, -3.25F, -2.55F, -3.25F, 3.25F, -1.4F, 3.25F, clamp(rOf(var5) + 12), clamp(gOf(var5) + 12), clamp(bOf(var5) + 12));
         } finally {
            var0.method_22909();
         }
      }

      class_4588 var19 = solid(var1, FLUFF_FUR_TEX);
      if (var19 != null) {
         var0.method_22903();

         try {
            var3.field_3398.method_22703(var0);
            applyCustomTransform(var0, "beanie", false);
            var0.method_46416(0.0F, -0.5F, 0.0F);
            var0.method_22907(class_7833.field_40718.rotation(var4.beanieTiltZ));
            var0.method_22907(class_7833.field_40714.rotation(var4.beanieTiltX));
            float var20 = 1.0F - var4.beanieSquish * 0.45F;
            float var11 = 1.0F + var4.beanieSquish * 0.22F;
            var0.method_22905(var11, var20, var11);
            var0.method_46416(0.0F, -0.15625F, 0.0F);
            var0.method_22907(class_7833.field_40714.rotation(var4.pomX));
            var0.method_22907(class_7833.field_40718.rotation(var4.pomZ));
            drawBoxTex(var0, var19, var2, -1.55F, -2.5F, -1.55F, 1.55F, 0.15F, 1.55F, 246, 240, 234);
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderBellCollar(
      class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5
   ) {
      var0.method_22903();

      try {
         var3.field_3391.method_22703(var0);
         applyCustomTransform(var0, "bell", false);
         drawBoxTex(var0, var1, var2, -4.32F, 0.05F, -2.38F, 4.32F, 1.45F, 2.38F, rOf(var5), gOf(var5), bOf(var5));
         drawBoxTex(var0, var1, var2, -0.85F, 0.15F, -2.58F, 0.85F, 1.35F, -2.25F, 224, 182, 68);
         var0.method_22903();

         try {
            var0.method_46416(0.0F, 0.084375F, -0.1575F);
            var0.method_22907(class_7833.field_40714.rotation(var4.bellX));
            var0.method_22907(class_7833.field_40718.rotation(var4.bellZ));
            drawBox(var0, var1, var2, -0.35F, -0.15F, -0.35F, 0.35F, 0.45F, 0.35F, 205, 162, 52);
            drawBox(var0, var1, var2, -1.05F, 0.35F, -1.05F, 1.05F, 2.25F, 1.05F, 248, 206, 72);
            drawBox(var0, var1, var2, -0.65F, 1.55F, -1.12F, 0.65F, 1.95F, -0.95F, 72, 52, 20);
         } finally {
            var0.method_22909();
         }
      } finally {
         var0.method_22909();
      }
   }

   private static void renderScarf(
      class_4587 var0,
      class_4588 var1,
      int var2,
      class_591<WalkerEntity> var3,
      BoryaWardrobeClient.ClothingPhysics var4,
      int var5,
      int var6,
      int var7,
      boolean var8
   ) {
      int var9 = rOf(var5);
      int var10 = gOf(var5);
      int var11 = bOf(var5);
      int var12 = rOf(var6);
      int var13 = gOf(var6);
      int var14 = bOf(var6);
      int var15 = rOf(var7);
      int var16 = gOf(var7);
      int var17 = bOf(var7);
      var0.method_22903();

      try {
         var3.field_3391.method_22703(var0);
         applyCustomTransform(var0, "scarf", false);
         drawBoxTex(var0, var1, var2, -4.58F, -0.65F, -2.72F, 4.58F, 1.85F, 2.72F, var9, var10, var11);
         drawBoxTex(var0, var1, var2, -4.64F, 0.35F, -2.78F, 4.64F, 0.95F, 2.78F, var15, var16, var17);
         var0.method_22903();

         try {
            var0.method_46416((var8 ? 1.95F : 1.55F) * 0.0625F, 0.096875F, -0.165625F);
            var0.method_22907(class_7833.field_40714.rotation(var4.scarfFrontX));
            var0.method_22907(class_7833.field_40718.rotation(var4.scarfFrontZ));
            drawBoxTex(var0, var1, var2, -1.15F, 0.0F, -0.42F, 1.15F, 4.3F, 0.42F, clamp(var9 + 10), clamp(var10 + 6), clamp(var11 + 6));
            var0.method_22903();

            try {
               var0.method_46416(0.0F, 0.259375F, 0.0F);
               var0.method_22907(class_7833.field_40714.rotation(var4.scarfFrontX * 0.45F - var4.clothWave * 1.15F));
               var0.method_22907(class_7833.field_40718.rotation(var4.scarfFrontZ * 0.48F + var4.clothWave * 0.95F));
               drawBoxTex(var0, var1, var2, -1.12F, 0.0F, -0.38F, 1.12F, 2.6F, 0.38F, var12, var13, var14);
               drawBoxTex(var0, var1, var2, -1.15F, 1.6F, -0.42F, 1.15F, 2.15F, 0.42F, var15, var16, var17);
               drawBoxTex(var0, var1, var2, -0.95F, 2.55F, -0.3F, -0.45F, 3.35F, 0.3F, var15, var16, var17);
               drawBoxTex(var0, var1, var2, -0.25F, 2.55F, -0.3F, 0.25F, 3.35F, 0.3F, var15, var16, var17);
               drawBoxTex(var0, var1, var2, 0.45F, 2.55F, -0.3F, 0.95F, 3.35F, 0.3F, var15, var16, var17);
            } finally {
               var0.method_22909();
            }
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var0.method_46416((var8 ? -1.85F : -1.35F) * 0.0625F, 0.09375F, -0.159375F);
            var0.method_22907(class_7833.field_40714.rotation(var4.scarfSideX));
            var0.method_22907(class_7833.field_40718.rotation(var4.scarfSideZ));
            drawBoxTex(var0, var1, var2, -1.0F, 0.0F, -0.38F, 1.0F, 4.1F, 0.38F, var12, var13, var14);
            drawBoxTex(var0, var1, var2, -1.03F, 3.05F, -0.42F, 1.03F, 3.6F, 0.42F, var15, var16, var17);
            drawBoxTex(var0, var1, var2, -0.8F, 4.05F, -0.28F, -0.3F, 4.75F, 0.28F, var15, var16, var17);
            drawBoxTex(var0, var1, var2, 0.3F, 4.05F, -0.28F, 0.8F, 4.75F, 0.28F, var15, var16, var17);
         } finally {
            var0.method_22909();
         }
      } finally {
         var0.method_22909();
      }
   }

   private static void renderGlassesFrames(class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, int var4) {
      var0.method_22903();

      try {
         var3.field_3398.method_22703(var0);
         applyCustomTransform(var0, "glasses", false);
         int var5 = clamp(rOf(var4) - 35);
         int var6 = clamp(gOf(var4) - 35);
         int var7 = clamp(bOf(var4) - 35);
         drawBoxTex(var0, var1, var2, -0.85F, -4.05F, -4.38F, 0.85F, -3.55F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, 0.75F, -4.65F, -4.38F, 3.85F, -4.25F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, 0.75F, -2.35F, -4.38F, 3.85F, -1.95F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, 3.55F, -4.35F, -4.38F, 4.15F, -2.25F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, -3.85F, -4.65F, -4.38F, -0.75F, -4.25F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, -3.85F, -2.35F, -4.38F, -0.75F, -1.95F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, -4.15F, -4.35F, -4.38F, -3.55F, -2.25F, -4.02F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, 3.95F, -4.1F, -4.15F, 4.22F, -3.55F, 0.85F, var5, var6, var7);
         drawBoxTex(var0, var1, var2, -4.22F, -4.1F, -4.15F, -3.95F, -3.55F, 0.85F, var5, var6, var7);
         drawBox(var0, var1, var2, 1.25F, -4.15F, -4.42F, 1.85F, -3.75F, -4.32F, 245, 250, 255);
         drawBox(var0, var1, var2, -3.45F, -4.15F, -4.42F, -2.85F, -3.75F, -4.32F, 245, 250, 255);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderGlassesLenses(class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, int var4) {
      var0.method_22903();

      try {
         var3.field_3398.method_22703(var0);
         applyCustomTransform(var0, "glasses", false);
         int var5 = rOf(var4);
         int var6 = gOf(var4);
         int var7 = bOf(var4);
         drawBoxAlpha(var0, var1, var2, 0.9F, -4.25F, -4.22F, 3.55F, -2.35F, -4.12F, var5, var6, var7, 68);
         drawBoxAlpha(var0, var1, var2, -3.55F, -4.25F, -4.22F, -0.9F, -2.35F, -4.12F, var5, var6, var7, 68);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBackpack(
      class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      var0.method_22903();

      try {
         var3.field_3391.method_22703(var0);
         applyCustomTransform(var0, "backpack", false);
         drawBoxTex(var0, var1, var2, 2.05F, -0.05F, -2.22F, 3.05F, 4.95F, 2.15F, rOf(var6), gOf(var6), bOf(var6));
         drawBoxTex(var0, var1, var2, -3.05F, -0.05F, -2.22F, -2.05F, 4.95F, 2.15F, rOf(var6), gOf(var6), bOf(var6));
         var0.method_46416(0.0F, var4.backpackBounce * 0.0625F, 0.0F);
         drawBoxTex(var0, var1, var2, -3.55F, 1.4F, 2.05F, 3.55F, 8.6F, 5.25F, rOf(var5), gOf(var5), bOf(var5));
         drawBoxTex(var0, var1, var2, -3.75F, 0.8F, 1.95F, 3.75F, 3.2F, 5.55F, rOf(var6), gOf(var6), bOf(var6));
         drawBoxTex(var0, var1, var2, -2.55F, 4.6F, 5.15F, 2.55F, 8.1F, 6.05F, rOf(var6), gOf(var6), bOf(var6));
         drawBoxTex(var0, var1, var2, -0.75F, 2.6F, 5.45F, 0.75F, 4.1F, 5.85F, rOf(var7), gOf(var7), bOf(var7));
         drawBoxTex(var0, var1, var2, -3.25F, -0.45F, 2.45F, 3.25F, 0.85F, 4.35F, rOf(var7), gOf(var7), bOf(var7));
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBeltLantern(
      class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      class_4588 var8 = solid(var1, LEATHER_CRAFT_TEX);
      if (var8 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "belt", false);
            drawBoxTex(var0, var8, var2, -4.28F, 9.1F, -2.28F, 4.28F, 10.6F, 2.28F, rOf(var6), gOf(var6), bOf(var6));
            drawBoxTex(var0, var8, var2, -1.05F, 8.95F, -2.42F, 1.05F, 10.75F, -2.18F, rOf(var7), gOf(var7), bOf(var7));
            drawBoxTex(var0, var8, var2, -5.15F, 8.8F, -1.25F, -4.15F, 11.5F, 1.25F, rOf(var5), gOf(var5), bOf(var5));
            drawBoxTex(var0, var8, var2, -5.25F, 8.7F, -1.32F, -4.1F, 9.75F, 1.32F, rOf(var7), gOf(var7), bOf(var7));
         } finally {
            var0.method_22909();
         }
      }

      class_4588 var9 = solid(var1, CYBER_METAL_TEX);
      if (var9 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "belt", false);
            var0.method_46416(0.28625F, 0.615625F, -0.009375F);
            var0.method_22907(class_7833.field_40714.rotation(var4.lanternSwingX));
            var0.method_22907(class_7833.field_40718.rotation(var4.lanternSwingZ));
            int var10 = clamp(rOf(var6) - 24);
            int var11 = clamp(gOf(var6) - 24);
            int var12 = clamp(bOf(var6) - 24);
            drawBoxTex(var0, var9, var2, -0.35F, -0.15F, -0.35F, 0.35F, 0.55F, 0.35F, var10, var11, var12);
            drawBoxTex(var0, var9, var2, -1.05F, 0.5F, -1.05F, 1.05F, 1.05F, 1.05F, var10, var11, var12);
            drawBoxTex(var0, var9, var2, -1.0F, 2.85F, -1.0F, 1.0F, 3.35F, 1.0F, var10, var11, var12);
            drawBox(var0, var9, 15728880, -0.82F, 1.05F, -0.82F, 0.82F, 2.85F, 0.82F, 255, 220, 128);
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderMittens(class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5, int var6) {
      int var7 = rOf(var4);
      int var8 = gOf(var4);
      int var9 = bOf(var4);
      int var10 = rOf(var5);
      int var11 = gOf(var5);
      int var12 = bOf(var5);
      int var13 = rOf(var6);
      int var14 = gOf(var6);
      int var15 = bOf(var6);
      var0.method_22903();

      try {
         var3.field_27433.method_22703(var0);
         applyCustomTransform(var0, "mittens", false);
         drawBoxTex(var0, var1, var2, -1.32F, 5.2F, -2.32F, 2.32F, 9.2F, 2.32F, var7, var8, var9);
         drawBoxTex(var0, var1, var2, -1.38F, 6.45F, -2.38F, 2.38F, 7.35F, 2.38F, var13, var14, var15);
         drawBoxTex(var0, var1, var2, -1.42F, 4.55F, -2.42F, 2.42F, 5.35F, 2.42F, var10, var11, var12);
         drawBoxTex(var0, var1, var2, -1.36F, 9.05F, -2.36F, 2.36F, 9.65F, 2.36F, var13, var14, var15);
      } finally {
         var0.method_22909();
      }

      var0.method_22903();

      try {
         var3.field_3401.method_22703(var0);
         applyCustomTransform(var0, "mittens", true);
         drawBoxTex(var0, var1, var2, -2.32F, 5.2F, -2.32F, 1.32F, 9.2F, 2.32F, var7, var8, var9);
         drawBoxTex(var0, var1, var2, -2.38F, 6.45F, -2.38F, 1.38F, 7.35F, 2.38F, var13, var14, var15);
         drawBoxTex(var0, var1, var2, -2.42F, 4.55F, -2.42F, 1.42F, 5.35F, 2.42F, var10, var11, var12);
         drawBoxTex(var0, var1, var2, -2.36F, 9.05F, -2.36F, 1.36F, 9.65F, 2.36F, var13, var14, var15);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderShoulderSalmon(
      class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, boolean var6
   ) {
      var0.method_22903();

      try {
         var3.field_3391.method_22703(var0);
         applyCustomTransform(var0, "salmon", false);
         var0.method_46416(0.346875F, (var6 ? -0.55F : -0.15F) * 0.0625F + var4.salmonBob * 0.55F * 0.0625F, 0.015625F);
         var0.method_22907(class_7833.field_40716.rotation(0.16F));
         var0.method_22907(class_7833.field_40718.rotation(var4.salmonBob * 0.14F));
         drawBox(var0, var1, var2, -1.05F, -0.95F, -2.4F, 1.05F, 0.75F, 1.95F, 226, 96, 82);
         drawBox(var0, var1, var2, -0.95F, -1.35F, -2.1F, 0.95F, -0.85F, 1.75F, 98, 146, 140);
         drawBox(var0, var1, var2, -0.85F, 0.65F, -2.05F, 0.85F, 1.05F, 1.65F, 240, 198, 178);
         drawBox(var0, var1, var2, -0.85F, -0.75F, -3.2F, 0.85F, 0.55F, -2.35F, 108, 158, 148);
         drawBox(var0, var1, var2, -0.95F, -0.55F, -2.95F, -0.78F, -0.15F, -2.55F, 24, 24, 30);
         drawBox(var0, var1, var2, 0.78F, -0.55F, -2.95F, 0.95F, -0.15F, -2.55F, 24, 24, 30);
         drawBox(var0, var1, var2, -1.12F, -1.02F, -2.42F, 1.12F, 0.82F, -2.12F, rOf(var5), gOf(var5), bOf(var5));
         drawBox(var0, var1, var2, -0.22F, -1.95F, -0.6F, 0.22F, -1.25F, 0.75F, 226, 96, 82);
         drawBox(var0, var1, var2, -1.55F, 0.05F, -1.1F, -1.02F, 0.55F, -0.15F, 240, 146, 128);
         drawBox(var0, var1, var2, 1.02F, 0.05F, -1.1F, 1.55F, 0.55F, -0.15F, 240, 146, 128);
         drawBox(var0, var1, var2, -0.55F, -0.55F, 1.9F, 0.55F, 0.45F, 2.75F, 214, 88, 76);
         drawBox(var0, var1, var2, -0.25F, -1.35F, 2.65F, 0.25F, 1.15F, 3.85F, 242, 122, 106);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderHoodie(
      class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      int var8 = rOf(var5);
      int var9 = gOf(var5);
      int var10 = bOf(var5);
      int var11 = rOf(var6);
      int var12 = gOf(var6);
      int var13 = bOf(var6);
      int var14 = rOf(var7);
      int var15 = gOf(var7);
      int var16 = bOf(var7);
      class_4588 var17 = solid(var1, HOODIE_FABRIC_TEX);
      if (var17 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "hoodie", false);
            drawBoxTex(var0, var17, var2, -4.34F, -0.1F, -2.36F, 4.34F, 10.65F, 2.36F, var8, var9, var10);
            drawBoxTex(var0, var17, var2, -4.38F, 10.65F, -2.38F, 4.38F, 11.75F, 2.38F, var11, var12, var13);
            drawBoxTex(var0, var17, var2, -3.15F, 5.8F, -2.62F, 3.15F, 10.1F, -2.3F, var11, var12, var13);
            drawBoxTex(var0, var17, var2, -2.75F, 5.45F, -2.56F, 2.75F, 5.85F, -2.3F, var14, var15, var16);
            drawBoxTex(var0, var17, var2, -1.18F, 0.65F, -2.52F, -0.68F, 4.05F, -2.32F, var14, var15, var16);
            drawBoxTex(var0, var17, var2, 0.68F, 0.65F, -2.52F, 1.18F, 4.05F, -2.32F, var14, var15, var16);
            drawBoxTex(var0, var17, var2, -4.25F, -0.85F, -2.3F, 4.25F, 1.35F, 2.85F, var8, var9, var10);
            drawBoxTex(var0, var17, var2, -3.85F, 0.25F, 2.2F, 3.85F, 3.65F, 4.45F, var8, var9, var10);
            drawBoxTex(var0, var17, var2, -3.2F, -0.15F, 2.35F, 3.2F, 2.85F, 3.95F, var14, var15, var16);
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var3.field_27433.method_22703(var0);
            applyCustomTransform(var0, "hoodie", false);
            drawBoxTex(var0, var17, var2, -1.32F, -2.22F, -2.32F, 2.32F, 7.65F, 2.32F, var8, var9, var10);
            drawBoxTex(var0, var17, var2, -1.36F, 7.65F, -2.36F, 2.36F, 8.95F, 2.36F, var11, var12, var13);
            drawBoxTex(var0, var17, var2, -1.38F, 7.2F, -2.38F, 2.38F, 7.7F, 2.38F, var14, var15, var16);
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var3.field_3401.method_22703(var0);
            applyCustomTransform(var0, "hoodie", true);
            drawBoxTex(var0, var17, var2, -2.32F, -2.22F, -2.32F, 1.32F, 7.65F, 2.32F, var8, var9, var10);
            drawBoxTex(var0, var17, var2, -2.36F, 7.65F, -2.36F, 1.36F, 8.95F, 2.36F, var11, var12, var13);
            drawBoxTex(var0, var17, var2, -2.38F, 7.2F, -2.38F, 1.38F, 7.7F, 2.38F, var14, var15, var16);
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderSweater(class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5, int var6) {
      int var7 = rOf(var4);
      int var8 = gOf(var4);
      int var9 = bOf(var4);
      int var10 = rOf(var5);
      int var11 = gOf(var5);
      int var12 = bOf(var5);
      int var13 = rOf(var6);
      int var14 = gOf(var6);
      int var15 = bOf(var6);
      class_4588 var16 = solid(var1, KNIT_WOOL_TEX);
      if (var16 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "sweater", false);
            drawBoxTex(var0, var16, var2, -4.38F, -0.75F, -2.42F, 4.38F, 1.1F, 2.42F, var10, var11, var12);
            drawBoxTex(var0, var16, var2, -4.32F, 0.9F, -2.32F, 4.32F, 10.6F, 2.32F, var7, var8, var9);
            drawBoxTex(var0, var16, var2, -4.38F, 3.1F, -2.38F, 4.38F, 4.75F, 2.38F, var13, var14, var15);
            drawBoxTex(var0, var16, var2, -4.38F, 5.1F, -2.38F, 4.38F, 5.75F, 2.38F, var10, var11, var12);
            drawBoxTex(var0, var16, var2, -1.15F, 2.75F, -2.44F, 1.15F, 5.1F, -2.25F, var10, var11, var12);
            drawBoxTex(var0, var16, var2, -0.55F, 3.35F, -2.48F, 0.55F, 4.5F, -2.25F, var13, var14, var15);
            drawBoxTex(var0, var16, var2, -4.36F, 10.6F, -2.36F, 4.36F, 11.75F, 2.36F, var10, var11, var12);
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var3.field_27433.method_22703(var0);
            applyCustomTransform(var0, "sweater", false);
            drawBoxTex(var0, var16, var2, -1.3F, -2.2F, -2.3F, 2.3F, 7.6F, 2.3F, var7, var8, var9);
            drawBoxTex(var0, var16, var2, -1.34F, 2.6F, -2.34F, 2.34F, 3.6F, 2.34F, var13, var14, var15);
            drawBoxTex(var0, var16, var2, -1.34F, 7.6F, -2.34F, 2.34F, 8.9F, 2.34F, var10, var11, var12);
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var3.field_3401.method_22703(var0);
            applyCustomTransform(var0, "sweater", true);
            drawBoxTex(var0, var16, var2, -2.3F, -2.2F, -2.3F, 1.3F, 7.6F, 2.3F, var7, var8, var9);
            drawBoxTex(var0, var16, var2, -2.34F, 2.6F, -2.34F, 1.34F, 3.6F, 2.34F, var13, var14, var15);
            drawBoxTex(var0, var16, var2, -2.34F, 7.6F, -2.34F, 1.34F, 8.9F, 2.34F, var10, var11, var12);
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderCape(
      class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      int var8 = rOf(var5);
      int var9 = gOf(var5);
      int var10 = bOf(var5);
      int var11 = rOf(var6);
      int var12 = gOf(var6);
      int var13 = bOf(var6);
      int var14 = rOf(var7);
      int var15 = gOf(var7);
      int var16 = bOf(var7);
      class_4588 var17 = solid(var1, FLUFF_FUR_TEX);
      if (var17 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "cape", false);
            drawBoxTex(var0, var17, var2, -4.85F, -0.35F, -2.55F, 4.85F, 1.65F, 2.75F, 242, 238, 232);
            drawBoxTex(var0, var17, var2, -3.55F, 0.35F, 2.1F, 3.55F, 2.35F, 3.05F, 232, 228, 222);
            drawBox(var0, var17, var2, -3.35F, 0.45F, -2.72F, -2.25F, 1.55F, -2.35F, 244, 202, 72);
            drawBox(var0, var17, var2, 2.25F, 0.45F, -2.72F, 3.35F, 1.55F, -2.35F, 244, 202, 72);
            drawBox(var0, var17, var2, -2.35F, 0.9F, -2.65F, 2.35F, 1.25F, -2.42F, 224, 182, 62);
         } finally {
            var0.method_22909();
         }
      }

      class_4588 var18 = solid(var1, ROYAL_VELVET_TEX);
      if (var18 != null) {
         var0.method_22903();

         try {
            var3.field_3391.method_22703(var0);
            applyCustomTransform(var0, "cape", false);
            var0.method_46416(0.0F, 0.053125F, 0.146875F);
            var0.method_22907(class_7833.field_40714.rotation(var4.capePitch));
            var0.method_22907(class_7833.field_40718.rotation(var4.capeRoll));
            drawBoxTex(var0, var18, var2, -4.45F, 0.0F, -0.35F, 4.45F, 9.2F, 0.35F, var8, var9, var10);
            drawBoxTex(var0, var18, var2, -4.55F, 0.0F, -0.38F, -3.8F, 9.2F, 0.38F, var11, var12, var13);
            drawBoxTex(var0, var18, var2, 3.8F, 0.0F, -0.38F, 4.55F, 9.2F, 0.38F, var11, var12, var13);
            var0.method_22903();

            try {
               var0.method_46416(0.0F, 0.5625F, 0.0F);
               var0.method_22907(class_7833.field_40714.rotation(var4.capePitch * 0.42F + Math.abs(var4.clothWave) * 0.95F));
               var0.method_22907(class_7833.field_40718.rotation(var4.capeRoll * 0.4F + var4.clothWave * 0.65F));
               drawBoxTex(var0, var18, var2, -4.75F, 0.0F, -0.32F, 4.75F, 8.2F, 0.32F, var8, var9, var10);
               drawBoxTex(var0, var18, var2, -4.85F, 7.1F, -0.38F, 4.85F, 8.5F, 0.38F, var14, var15, var16);
            } finally {
               var0.method_22909();
            }
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderHeadphonesSolid(class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5) {
      class_4588 var6 = solid(var1, CYBER_METAL_TEX);
      if (var6 != null) {
         int var7 = rOf(var4);
         int var8 = gOf(var4);
         int var9 = bOf(var4);
         int var10 = rOf(var5);
         int var11 = gOf(var5);
         int var12 = bOf(var5);
         var0.method_22903();

         try {
            var3.field_3398.method_22703(var0);
            applyCustomTransform(var0, "headphones", false);
            drawBoxTex(var0, var6, var2, -4.65F, -8.85F, -0.95F, 4.65F, -7.85F, 0.95F, var10, var11, var12);
            drawBoxTex(var0, var6, var2, -3.2F, -9.05F, -1.05F, 3.2F, -8.35F, 1.05F, var7, var8, var9);
            drawBoxTex(var0, var6, var2, 4.05F, -8.45F, -0.75F, 4.75F, -3.55F, 0.75F, var10, var11, var12);
            drawBoxTex(var0, var6, var2, -4.75F, -8.45F, -0.75F, -4.05F, -3.55F, 0.75F, var10, var11, var12);
            drawBoxTex(var0, var6, var2, 3.95F, -5.85F, -1.85F, 4.95F, -1.85F, 1.85F, 36, 36, 44);
            drawBoxTex(var0, var6, var2, -4.95F, -5.85F, -1.85F, -3.95F, -1.85F, 1.85F, 36, 36, 44);
            drawBoxTex(var0, var6, var2, 4.75F, -5.25F, -1.35F, 5.45F, -2.45F, 1.35F, var7, var8, var9);
            drawBoxTex(var0, var6, var2, -5.45F, -5.25F, -1.35F, -4.75F, -2.45F, 1.35F, var7, var8, var9);

            for (byte var13 = -1; var13 <= 1; var13 += 2) {
               var0.method_22903();

               try {
                  var0.method_46416(var13 * 2.85F * 0.0625F, -0.546875F, 0.0F);
                  var0.method_22907(class_7833.field_40718.rotation(var13 * 0.24F));
                  drawBoxTex(var0, var6, var2, -1.15F, -2.25F, -0.65F, 1.15F, 0.15F, 0.65F, var10, var11, var12);
                  drawBoxTex(var0, var6, var2, -0.72F, -3.15F, -0.52F, 0.72F, -2.15F, 0.52F, var10, var11, var12);
               } finally {
                  var0.method_22909();
               }
            }
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderHeadphonesGlow(class_4587 var0, class_4588 var1, class_591<WalkerEntity> var2, int var3) {
      int var4 = rOf(var3);
      int var5 = gOf(var3);
      int var6 = bOf(var3);
      int var7 = 15728880;
      var0.method_22903();

      try {
         var2.field_3398.method_22703(var0);
         applyCustomTransform(var0, "headphones", false);
         drawBoxAlpha(var0, var1, var7, 5.38F, -4.75F, -0.95F, 5.62F, -2.95F, 0.95F, var4, var5, var6, 220);
         drawBoxAlpha(var0, var1, var7, -5.62F, -4.75F, -0.95F, -5.38F, -2.95F, 0.95F, var4, var5, var6, 220);

         for (byte var8 = -1; var8 <= 1; var8 += 2) {
            var0.method_22903();

            try {
               var0.method_46416(var8 * 2.85F * 0.0625F, -0.546875F, 0.0F);
               var0.method_22907(class_7833.field_40718.rotation(var8 * 0.24F));
               drawBoxAlpha(var0, var1, var7, -0.68F, -2.05F, -0.74F, 0.68F, -0.35F, 0.15F, var4, var5, var6, 230);
            } finally {
               var0.method_22909();
            }
         }
      } finally {
         var0.method_22909();
      }
   }

   private static void renderCrown(class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5) {
      int var6 = rOf(var4);
      int var7 = gOf(var4);
      int var8 = bOf(var4);
      int var9 = rOf(var5);
      int var10 = gOf(var5);
      int var11 = bOf(var5);
      class_4588 var12 = solid(var1, ROYAL_VELVET_TEX);
      if (var12 != null) {
         var0.method_22903();

         try {
            var3.field_3398.method_22703(var0);
            applyCustomTransform(var0, "crown", false);
            var0.method_46416(0.0F, -0.5F, 0.0F);
            drawBoxTex(var0, var12, var2, -3.55F, -1.85F, -3.55F, 3.55F, -0.15F, 3.55F, var6, var7, var8);
         } finally {
            var0.method_22909();
         }
      }

      class_4588 var13 = solid(var1, CYBER_METAL_TEX);
      if (var13 != null) {
         var0.method_22903();

         try {
            var3.field_3398.method_22703(var0);
            applyCustomTransform(var0, "crown", false);
            var0.method_46416(0.0F, -0.5F, 0.0F);
            drawBoxTex(var0, var13, var2, -4.35F, -1.25F, -4.35F, 4.35F, 0.35F, 4.35F, 248, 204, 62);
            drawBoxTex(var0, var13, var2, -0.95F, -3.45F, -4.45F, 0.95F, -1.15F, -3.75F, 255, 222, 86);
            drawBoxTex(var0, var13, var2, -3.85F, -2.85F, -4.4F, -2.25F, -1.15F, -3.75F, 248, 204, 62);
            drawBoxTex(var0, var13, var2, 2.25F, -2.85F, -4.4F, 3.85F, -1.15F, -3.75F, 248, 204, 62);
            drawBoxTex(var0, var13, var2, -4.4F, -2.75F, 2.1F, -2.75F, -1.15F, 4.4F, 236, 188, 52);
            drawBoxTex(var0, var13, var2, 2.75F, -2.75F, 2.1F, 4.4F, -1.15F, 4.4F, 236, 188, 52);
            drawBox(var0, var13, 15728880, -0.6F, -2.45F, -4.55F, 0.6F, -0.45F, -4.15F, var9, var10, var11);
            drawBox(var0, var13, 15728880, -3.35F, -0.85F, -4.48F, -2.65F, -0.15F, -4.15F, var6, var7, var8);
            drawBox(var0, var13, 15728880, 2.65F, -0.85F, -4.48F, 3.35F, -0.15F, -4.15F, var6, var7, var8);
         } finally {
            var0.method_22909();
         }
      }
   }

   private static void renderBeret(class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5, int var6) {
      int var7 = rOf(var4);
      int var8 = gOf(var4);
      int var9 = bOf(var4);
      int var10 = rOf(var5);
      int var11 = gOf(var5);
      int var12 = bOf(var5);
      int var13 = rOf(var6);
      int var14 = gOf(var6);
      int var15 = bOf(var6);
      var0.method_22903();

      try {
         var3.field_3398.method_22703(var0);
         applyCustomTransform(var0, "beret", false);
         var0.method_46416(0.034375F, -0.509375F, 0.015625F);
         var0.method_22907(class_7833.field_40718.rotation(0.24F));
         var0.method_22907(class_7833.field_40714.rotation(-0.1F));
         drawBoxTex(var0, var1, var2, -4.3F, -0.35F, -4.3F, 4.3F, 0.65F, 4.3F, var10, var11, var12);
         drawBoxTex(var0, var1, var2, -5.15F, -1.95F, -4.85F, 5.15F, -0.25F, 4.85F, var7, var8, var9);
         drawBoxTex(var0, var1, var2, -4.15F, -2.75F, -4.15F, 4.15F, -1.85F, 4.15F, clamp(var7 + 14), clamp(var8 + 14), clamp(var9 + 14));
         drawBoxTex(var0, var1, var2, -0.55F, -3.65F, -0.55F, 0.55F, -2.65F, 0.55F, var13, var14, var15);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBow(
      class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, BoryaWardrobeClient.ClothingPhysics var4, int var5, int var6, int var7
   ) {
      int var8 = rOf(var5);
      int var9 = gOf(var5);
      int var10 = bOf(var5);
      int var11 = rOf(var6);
      int var12 = gOf(var6);
      int var13 = bOf(var6);
      int var14 = rOf(var7);
      int var15 = gOf(var7);
      int var16 = bOf(var7);
      var0.method_22903();

      try {
         var3.field_3398.method_22703(var0);
         applyCustomTransform(var0, "bow", false);
         var0.method_46416(-0.215625F, -0.490625F, -0.103125F);
         var0.method_22907(class_7833.field_40716.rotation(-0.45F));
         var0.method_22907(class_7833.field_40718.rotation(-0.28F));
         drawBoxTex(var0, var1, var2, -0.65F, -0.65F, -0.6F, 0.65F, 0.65F, 0.6F, var14, var15, var16);
         drawBoxTex(var0, var1, var2, -2.65F, -1.15F, -0.5F, -0.55F, 1.05F, 0.5F, var8, var9, var10);
         drawBoxTex(var0, var1, var2, 0.55F, -1.15F, -0.5F, 2.65F, 1.05F, 0.5F, var8, var9, var10);
         drawBoxTex(var0, var1, var2, -2.15F, -0.55F, -0.62F, -1.05F, 0.45F, 0.62F, var11, var12, var13);
         drawBoxTex(var0, var1, var2, 1.05F, -0.55F, -0.62F, 2.15F, 0.45F, 0.62F, var11, var12, var13);
         var0.method_22903();

         try {
            var0.method_46416(-0.034375F, 0.034375F, 0.0F);
            var0.method_22907(class_7833.field_40718.rotation(0.22F + var4.clothWave * 1.4F));
            var0.method_22907(class_7833.field_40714.rotation(var4.scarfSideX * 0.35F));
            drawBoxTex(var0, var1, var2, -0.5F, 0.0F, -0.25F, 0.5F, 2.65F, 0.25F, var11, var12, var13);
         } finally {
            var0.method_22909();
         }

         var0.method_22903();

         try {
            var0.method_46416(0.034375F, 0.034375F, 0.0F);
            var0.method_22907(class_7833.field_40718.rotation(-0.22F - var4.clothWave * 1.2F));
            var0.method_22907(class_7833.field_40714.rotation(var4.scarfFrontX * 0.3F));
            drawBoxTex(var0, var1, var2, -0.5F, 0.0F, -0.25F, 0.5F, 2.85F, 0.25F, var14, var15, var16);
         } finally {
            var0.method_22909();
         }
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBowtie(class_4587 var0, class_4588 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5, int var6, boolean var7) {
      int var8 = rOf(var4);
      int var9 = gOf(var4);
      int var10 = bOf(var4);
      int var11 = rOf(var5);
      int var12 = gOf(var5);
      int var13 = bOf(var5);
      int var14 = rOf(var6);
      int var15 = gOf(var6);
      int var16 = bOf(var6);
      var0.method_22903();

      try {
         var3.field_3391.method_22703(var0);
         applyCustomTransform(var0, "bowtie", false);
         var0.method_46416(0.0F, (var7 ? 2.25F : 1.15F) * 0.0625F, -0.159375F);
         drawBoxTex(var0, var1, var2, -0.65F, -0.65F, -0.45F, 0.65F, 0.65F, 0.35F, var14, var15, var16);
         drawBoxTex(var0, var1, var2, -2.75F, -1.05F, -0.35F, -0.55F, 1.05F, 0.35F, var8, var9, var10);
         drawBoxTex(var0, var1, var2, 0.55F, -1.05F, -0.35F, 2.75F, 1.05F, 0.35F, var8, var9, var10);
         drawBoxTex(var0, var1, var2, -2.25F, -0.55F, -0.42F, -1.15F, 0.55F, 0.38F, var11, var12, var13);
         drawBoxTex(var0, var1, var2, 1.15F, -0.55F, -0.42F, 2.25F, 0.55F, 0.38F, var11, var12, var13);
      } finally {
         var0.method_22909();
      }
   }

   private static void renderBoots(class_4587 var0, class_4597 var1, int var2, class_591<WalkerEntity> var3, int var4, int var5, int var6) {
      int var7 = rOf(var4);
      int var8 = gOf(var4);
      int var9 = bOf(var4);
      int var10 = rOf(var5);
      int var11 = gOf(var5);
      int var12 = bOf(var5);
      class_4588 var13 = solid(var1, LEATHER_CRAFT_TEX);
      if (var13 != null) {
         for (int var14 = 0; var14 < 2; var14++) {
            var0.method_22903();

            try {
               (var14 == 0 ? var3.field_3397 : var3.field_3392).method_22703(var0);
               applyCustomTransform(var0, "boots", var14 == 1);
               drawBoxTex(var0, var13, var2, -2.28F, 7.6F, -2.28F, 2.28F, 11.4F, 2.28F, var7, var8, var9);
               drawBoxTex(var0, var13, var2, -2.35F, 11.35F, -2.65F, 2.35F, 12.25F, 2.35F, var10, var11, var12);
               drawBoxTex(var0, var13, var2, -2.32F, 10.15F, -2.55F, 2.32F, 11.45F, -2.1F, var10, var11, var12);
               drawBox(var0, var13, var2, -0.65F, 8.2F, -2.42F, 0.65F, 9.05F, -2.22F, rOf(var6), gOf(var6), bOf(var6));
            } finally {
               var0.method_22909();
            }
         }
      }

      class_4588 var23 = solid(var1, FLUFF_FUR_TEX);
      if (var23 != null) {
         for (int var15 = 0; var15 < 2; var15++) {
            var0.method_22903();

            try {
               (var15 == 0 ? var3.field_3397 : var3.field_3392).method_22703(var0);
               applyCustomTransform(var0, "boots", var15 == 1);
               drawBoxTex(var0, var23, var2, -2.42F, 6.75F, -2.42F, 2.42F, 7.95F, 2.42F, 244, 240, 234);
            } finally {
               var0.method_22909();
            }
         }
      }
   }

   private static void drawBox(
      class_4587 var0, class_4588 var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, int var11
   ) {
      drawBoxInternal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, 255, false);
   }

   private static void drawBoxTex(
      class_4587 var0, class_4588 var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, int var11
   ) {
      drawBoxInternal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, 255, true);
   }

   private static void drawBoxAlpha(
      class_4587 var0,
      class_4588 var1,
      int var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      int var11,
      int var12
   ) {
      drawBoxInternal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, false);
   }

   private static void drawBoxInternal(
      class_4587 var0,
      class_4588 var1,
      int var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      int var9,
      int var10,
      int var11,
      int var12,
      boolean var13
   ) {
      class_4665 var14 = var0.method_23760();
      float var15 = var3 * 0.0625F;
      float var16 = var4 * 0.0625F;
      float var17 = var5 * 0.0625F;
      float var18 = var6 * 0.0625F;
      float var19 = var7 * 0.0625F;
      float var20 = var8 * 0.0625F;
      float var21 = var13 ? Math.max(0.08F, Math.min(1.0F, Math.abs(var6 - var3) / 10.0F)) : 1.0F;
      float var22 = var13 ? Math.max(0.08F, Math.min(1.0F, Math.abs(var7 - var4) / 10.0F)) : 1.0F;
      float var23 = var13 ? Math.max(0.08F, Math.min(1.0F, Math.abs(var8 - var5) / 10.0F)) : 1.0F;
      quadUv(
         var1,
         var14,
         var2,
         var15,
         var16,
         var17,
         var18,
         var16,
         var17,
         var18,
         var16,
         var20,
         var15,
         var16,
         var20,
         0.0F,
         -1.0F,
         0.0F,
         clamp(var9 + 12),
         clamp(var10 + 12),
         clamp(var11 + 12),
         var12,
         var21,
         var23
      );
      quadUv(
         var1,
         var14,
         var2,
         var15,
         var19,
         var20,
         var18,
         var19,
         var20,
         var18,
         var19,
         var17,
         var15,
         var19,
         var17,
         0.0F,
         1.0F,
         0.0F,
         clamp(var9 - 22),
         clamp(var10 - 22),
         clamp(var11 - 22),
         var12,
         var21,
         var23
      );
      quadUv(
         var1,
         var14,
         var2,
         var15,
         var16,
         var17,
         var15,
         var19,
         var17,
         var18,
         var19,
         var17,
         var18,
         var16,
         var17,
         0.0F,
         0.0F,
         -1.0F,
         var9,
         var10,
         var11,
         var12,
         var21,
         var22
      );
      quadUv(
         var1,
         var14,
         var2,
         var18,
         var16,
         var20,
         var18,
         var19,
         var20,
         var15,
         var19,
         var20,
         var15,
         var16,
         var20,
         0.0F,
         0.0F,
         1.0F,
         clamp(var9 - 12),
         clamp(var10 - 12),
         clamp(var11 - 12),
         var12,
         var21,
         var22
      );
      quadUv(
         var1,
         var14,
         var2,
         var15,
         var16,
         var20,
         var15,
         var19,
         var20,
         var15,
         var19,
         var17,
         var15,
         var16,
         var17,
         -1.0F,
         0.0F,
         0.0F,
         clamp(var9 - 8),
         clamp(var10 - 8),
         clamp(var11 - 8),
         var12,
         var23,
         var22
      );
      quadUv(
         var1,
         var14,
         var2,
         var18,
         var16,
         var17,
         var18,
         var19,
         var17,
         var18,
         var19,
         var20,
         var18,
         var16,
         var20,
         1.0F,
         0.0F,
         0.0F,
         clamp(var9 - 8),
         clamp(var10 - 8),
         clamp(var11 - 8),
         var12,
         var23,
         var22
      );
   }

   private static void quadUv(
      class_4588 var0,
      class_4665 var1,
      int var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      float var16,
      float var17,
      int var18,
      int var19,
      int var20,
      int var21,
      float var22,
      float var23
   ) {
      var0.method_56824(var1, var3, var4, var5)
         .method_1336(var18, var19, var20, var21)
         .method_22913(0.0F, 0.0F)
         .method_22922(class_4608.field_21444)
         .method_60803(var2)
         .method_60831(var1, var15, var16, var17);
      var0.method_56824(var1, var6, var7, var8)
         .method_1336(var18, var19, var20, var21)
         .method_22913(0.0F, var23)
         .method_22922(class_4608.field_21444)
         .method_60803(var2)
         .method_60831(var1, var15, var16, var17);
      var0.method_56824(var1, var9, var10, var11)
         .method_1336(var18, var19, var20, var21)
         .method_22913(var22, var23)
         .method_22922(class_4608.field_21444)
         .method_60803(var2)
         .method_60831(var1, var15, var16, var17);
      var0.method_56824(var1, var12, var13, var14)
         .method_1336(var18, var19, var20, var21)
         .method_22913(var22, 0.0F)
         .method_22922(class_4608.field_21444)
         .method_60803(var2)
         .method_60831(var1, var15, var16, var17);
   }

   private static int clamp(int var0) {
      return Math.max(0, Math.min(255, var0));
   }
}
