package com.boryaaddon.ai;

import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1743;
import net.minecraft.class_1792;
import net.minecraft.class_1794;
import net.minecraft.class_1799;
import net.minecraft.class_1810;
import net.minecraft.class_1821;
import net.minecraft.class_1829;
import net.minecraft.class_1831;
import net.minecraft.class_1832;
import net.minecraft.class_1834;

public final class ToolCheckHelper {
   private ToolCheckHelper() {
   }

   public static boolean isNotNearlyBroken(class_1799 var0) {
      if (var0 == null || var0.method_7960()) {
         return false;
      }

      if (!var0.method_7963()) {
         return true;
      }

      int var1 = var0.method_7936();
      if (var1 <= 0) {
         return true;
      }

      int var2 = var1 - var0.method_7919();
      return var2 > Math.max(4, var1 / 10);
   }

   public static boolean hasWorkingItem(BoryaEntity var0, Predicate<class_1799> var1) {
      if (var0 != null && var1 != null) {
         class_1799 var2 = var0.method_6047();
         if (var1.test(var2) && isNotNearlyBroken(var2)) {
            return true;
         }

         class_1799 var3 = var0.method_6079();
         if (var1.test(var3) && isNotNearlyBroken(var3)) {
            return true;
         }

         class_1263 var4 = var0.bag();
         if (var4 != null) {
            int var5 = var4.method_5439();

            for (int var6 = 0; var6 < var5; var6++) {
               class_1799 var7 = var4.method_5438(var6);
               if (var1.test(var7) && isNotNearlyBroken(var7)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasAnyWorkingPickaxe(BoryaEntity var0) {
      return hasWorkingItem(var0, var0x -> !var0x.method_7960() && var0x.method_7909() instanceof class_1810);
   }

   public static int effectiveToolTier(BoryaEntity var0, Predicate<class_1799> var1, int var2) {
      if (var2 > 0 && hasWorkingItem(var0, var1)) {
         return Math.max(var2, 5);
      } else {
         return hasWorkingItem(var0, var1) ? 5 : var2;
      }
   }

   public static boolean isAnyToolCategory(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         class_1792 var1 = var0.method_7909();
         return var1 instanceof class_1810
            || var1 instanceof class_1829
            || var1 instanceof class_1743
            || var1 instanceof class_1821
            || var1 instanceof class_1794
            || var1 instanceof class_1831;
      } else {
         return false;
      }
   }

   public static int toolTierRank(class_1799 var0) {
      if (var0 != null && !var0.method_7960()) {
         if (var0.method_7909() instanceof class_1831 var2) {
            class_1832 var3 = var2.method_8022();
            if (var3 == class_1834.field_22033) {
               return 5;
            }

            if (var3 == class_1834.field_8930) {
               return 4;
            }

            if (var3 == class_1834.field_8923) {
               return 3;
            }

            if (var3 == class_1834.field_8927) {
               return 2;
            }

            if (var3 != class_1834.field_8922 && var3 != class_1834.field_8929) {
               float var4 = var3.method_8028();
               if (var4 >= 4.0F) {
                  return 5;
               } else if (var4 >= 3.0F) {
                  return 4;
               } else if (var4 >= 2.0F) {
                  return 3;
               } else {
                  return var4 >= 1.0F ? 2 : 1;
               }
            } else {
               return 1;
            }
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }
}
