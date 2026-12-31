package com.boryaaddon.ai;

import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2356;
import net.minecraft.class_2521;
import net.minecraft.class_2563;
import net.minecraft.class_2680;
import net.minecraft.class_3481;
import net.minecraft.class_8169;

public final class BoryaFoliageHelper {
   private BoryaFoliageHelper() {
   }

   public static boolean canReplaceForPillarOrWood(class_2680 var0) {
      if (var0 == null) {
         return false;
      } else if (var0.method_45474()) {
         return true;
      } else {
         class_2248 var1 = var0.method_26204();
         if (var1 == class_2246.field_10606 || var1 instanceof class_2563) {
            return false;
         } else {
            return !var0.method_27852(class_2246.field_42750)
                  && !var0.method_26164(class_3481.field_20339)
                  && !var0.method_26164(class_3481.field_15480)
                  && !var0.method_26164(class_3481.field_20338)
                  && !var0.method_27852(class_2246.field_28680)
                  && !var0.method_27852(class_2246.field_10428)
                  && !var0.method_27852(class_2246.field_10251)
                  && !var0.method_27852(class_2246.field_10559)
                  && !var0.method_27852(class_2246.field_10477)
               ? var1 instanceof class_2356 || var1 instanceof class_8169 || var1 instanceof class_2521
               : true;
         }
      }
   }
}
