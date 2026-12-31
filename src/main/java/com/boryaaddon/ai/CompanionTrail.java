package com.boryaaddon.ai;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Task;
import net.minecraft.class_11;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3486;
import net.minecraft.class_9;

public final class CompanionTrail {
   private static final Map<BoryaEntity, TrailMemory> TRACK = Collections.synchronizedMap(new WeakHashMap<>());

   private CompanionTrail() {
   }

   public static void clear() {
      TRACK.clear();
   }

   public static void forget(BoryaEntity var0) {
      if (var0 != null) {
         TRACK.remove(var0);
      }
   }

   private static TrailMemory.Cell cell(class_2338 var0) {
      return new TrailMemory.Cell(var0.method_10263(), var0.method_10264(), var0.method_10260());
   }

   private static class_2338 pos(TrailMemory.Cell var0) {
      return new class_2338(var0.x(), var0.y(), var0.z());
   }

   public static double observe(double var0, BoryaEntity var2, class_3218 var3, class_3222 var4, long var5) {
      Task var7 = var2.tasks() == null ? null : var2.tasks().current();
      if (var4.method_37908() == var3
         && var2.method_37908() == var3
         && BoryaOrderController.isIdleOrPassiveTask(var7)
         && !var2.fleeing()
         && !var2.ordered()
         && !BoryaPortalAndSleepHelper.isSleepActive(var2)
         && !var2.закрываетДверь()
         && !var2.выбирается()
         && !var2.копаетСейчас()
         && !var2.кладётСейчас()
         && !CoreBugFixHooks.shouldSkipStuckRecovery(var2)) {
         TrailMemory var8 = TRACK.computeIfAbsent(var2, var0x -> new TrailMemory());
         class_2338 var9 = var4.method_24515();
         boolean var10 = var4.method_24828() && !var4.method_5765() && !var4.method_5799() && !var4.method_5771();
         var8.sample(var4.method_5667(), var3.method_27983(), var5, cell(var9), var10);
         int var11 = var9.method_10264() - var2.method_24515().method_10264();
         var8.closeDetour = var0 > 3.99 && var0 <= 22.0 && RecallPolicy.roomToRetry(var0, var11, Math.abs(var11) >= 2 || var2.method_6057(var4));
         if (!var8.waitForSearch(var2.ищетДорогу(), var5) && !var2.вПрыжке() && (var2.method_24828() || var2.method_5799())) {
            return var8.closeDetour ? 23.0 : var0;
         } else {
            return 0.0;
         }
      } else {
         forget(var2);
         return 0.0;
      }
   }

   public static boolean retry(BoryaEntity var0, class_2338 var1) {
      TrailMemory var2 = TRACK.get(var0);
      if (var2 != null && var0.method_24828() && !var0.method_5799() && !var0.method_5771() && var0.method_37908() instanceof class_3218 var3) {
         var2.resetGrace();
         long var8 = var3.method_8510();
         TrailMemory.Cell var6 = var2.next(cell(var0.method_24515()), cell(var1), new CompanionTrail.WorldGrid(var3), var8);
         if (var6 == null) {
            return var0.sendTo(var1);
         }

         class_2338 var7 = pos(var6);
         if (!var0.sendTo(var7)) {
            return false;
         }

         if (var7.equals(var0.цельХода())) {
            var2.commit(var6, var8);
         }

         return true;
      } else {
         return var0.sendTo(var1);
      }
   }

   public static int grace(BoryaEntity var0) {
      TrailMemory var1 = TRACK.get(var0);
      if (var1 == null) {
         return 0;
      }

      class_2338 var2 = var0.цельХода();
      return var2 == null ? 0 : var1.grace(cell(var2), var0.method_37908().method_8510());
   }

   private static boolean present(class_3218 var0, class_2338 var1) {
      return var0.method_24794(var1) && var0.method_8398().method_12123(var1.method_10263() >> 4, var1.method_10260() >> 4);
   }

   private static boolean hazard(class_2680 var0) {
      return var0.method_26215()
         ? false
         : var0.method_27852(class_2246.field_10092)
            || var0.method_27852(class_2246.field_17350)
            || var0.method_27852(class_2246.field_23860)
            || var0.method_27852(class_2246.field_10029)
            || var0.method_27852(class_2246.field_10036)
            || var0.method_27852(class_2246.field_22089)
            || var0.method_27852(class_2246.field_16999)
            || var0.method_27852(class_2246.field_10606)
            || var0.method_27852(class_2246.field_28048)
            || var0.method_27852(class_2246.field_10343)
            || var0.method_27852(class_2246.field_27879)
            || var0.method_27852(class_2246.field_10164)
            || var0.method_27852(class_2246.field_10316)
            || var0.method_27852(class_2246.field_10027)
            || var0.method_27852(class_2246.field_10613)
            || var0.method_27852(class_2246.field_28682);
   }

   private static boolean free(class_3218 var0, class_2338 var1, boolean var2) {
      if (!present(var0, var1)) {
         return false;
      }

      class_2680 var3 = var0.method_8320(var1);
      return var3.method_26215()
         ? true
         : !hazard(var3)
            && var3.method_26220(var0, var1).method_1110()
            && (var3.method_26227().method_15769() || var2 && var3.method_26227().method_15767(class_3486.field_15517));
   }

   private static boolean safeLanding(class_3218 var0, class_2338 var1, boolean var2) {
      if (!present(var0, var1) || !free(var0, var1.method_10084(), false)) {
         return false;
      }

      if (var2 && var0.method_8320(var1).method_27852(class_2246.field_10588)) {
         return true;
      }

      if (!free(var0, var1, false)) {
         return false;
      }

      class_2338 var3 = var1.method_10074();
      if (!present(var0, var3)) {
         return false;
      }

      class_2680 var4 = var0.method_8320(var3);
      return !hazard(var4) && var4.method_26227().method_15769() && var4.method_26206(var0, var3, class_2350.field_11036);
   }

   public static class_2338 guardHop(class_2338 var0, BoryaEntity var1, class_3218 var2) {
      if (var0 != null && safeLanding(var2, var0, true)) {
         double var3 = var1.method_23317();
         double var5 = var1.method_23318();
         double var7 = var1.method_23321();
         double var9 = var0.method_10263() + 0.5 - var3;
         double var11 = var0.method_10260() + 0.5 - var7;
         double var13 = var0.method_10264() - var5;
         double var15 = Math.hypot(var9, var11);
         if (Double.isFinite(var15) && !(var15 < 0.3) && !(Math.abs(var13) > 1.3) && !(var15 > (var13 > 0.15 ? 3.35 : 3.95))) {
            boolean var17 = var1.method_5799();
            double var18 = Math.min(0.45, var1.method_17681() * 0.5);
            int var20 = (int)Math.ceil(var15 * 2.5);

            for (int var21 = 1; var21 < var20; var21++) {
               double var22 = (double)var21 / var20;
               double var24 = var5 + var13 * var22 + 4.0 * var22 * (1.0 - var22) * (!(var13 > 0.15) && !var17 ? 1.2 : 1.25);

               for (int var26 = -1; var26 <= 1; var26++) {
                  double var27 = var3 + var9 * var22 - var26 * var11 / var15 * var18;
                  double var29 = var7 + var11 * var22 + var26 * var9 / var15 * var18;
                  int var31 = (int)Math.floor(var24 + var1.method_17682() - 0.02);

                  for (int var32 = (int)Math.floor(var24); var32 <= var31; var32++) {
                     class_2338 var33 = class_2338.method_49637(var27, var32, var29);
                     if (!free(var2, var33, var17)) {
                        return null;
                     }
                  }
               }

               class_2338 var34 = class_2338.method_49637(var3 + var9 * var22, Math.min(var5, var5 + var13) - 0.1, var7 + var11 * var22);
               if (!present(var2, var34) || var2.method_8316(var34).method_15767(class_3486.field_15518)) {
                  return null;
               }
            }

            return var0;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean dryRoute(class_3218 var0, class_11 var1, class_2338 var2, double var3) {
      if (var1 != null && var2 != null && !var1.method_46() && var1.method_38() != 0) {
         class_9 var5 = var1.method_45();
         if (var5 == null) {
            return false;
         }

         double var6 = var5.field_40 - var2.method_10263();
         double var8 = var5.field_39 - var2.method_10264();
         double var10 = var5.field_38 - var2.method_10260();
         if (var6 * var6 + 2.0 * var8 * var8 + var10 * var10 > var3) {
            return false;
         }

         int var12 = var1.method_39();

         for (int var13 = var1.method_38(); var12 < var13; var12++) {
            class_2338 var14 = var1.method_31031(var12);
            if (!present(var0, var14) || !var0.method_8316(var14).method_15769() || hazard(var0.method_8320(var14))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private record WorldGrid(class_3218 world) implements TrailMemory.Grid {
      @Override
      public boolean safe(TrailMemory.Cell var1) {
         return CompanionTrail.safeLanding(this.world, CompanionTrail.pos(var1), false);
      }

      @Override
      public boolean headClear(TrailMemory.Cell var1) {
         return CompanionTrail.free(this.world, CompanionTrail.pos(var1), false);
      }
   }
}
