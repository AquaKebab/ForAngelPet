package com.boryaaddon.client;

import com.boryaaddon.ai.CoreBugFixHooks;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.donila.friend.wheel.WheelShow;

public final class WheelPageState {
   private static int currentPageIndex = 0;
   private static List<WheelPageState.PageBucket> lastBuckets = List.of();

   private WheelPageState() {
   }

   public static void reset() {
      currentPageIndex = 0;
      lastBuckets = List.of();
   }

   public static boolean isPagingActive() {
      return lastBuckets.size() > 1;
   }

   public static int getCurrentPageNumber() {
      return lastBuckets.isEmpty() ? 1 : currentPageIndex % lastBuckets.size() + 1;
   }

   public static int getTotalPages() {
      return Math.max(1, lastBuckets.size());
   }

   public static String getCurrentPageTitle() {
      return lastBuckets.isEmpty() ? "Основное" : lastBuckets.get(currentPageIndex % lastBuckets.size()).title();
   }

   public static boolean stepPage(int var0) {
      if (lastBuckets.size() <= 1) {
         return false;
      }

      int var1 = lastBuckets.size();
      currentPageIndex = ((currentPageIndex + var0) % var1 + var1) % var1;
      return true;
   }

   private static boolean isQuestionAnswerId(String var0) {
      if (CoreBugFixHooks.isHuntQuestionId(var0)) {
         return true;
      } else if (CoreBugFixHooks.isNonQuestionWoodId(var0)) {
         return false;
      } else {
         return var0 != null && !var0.isEmpty()
            ? "addon_craft_yes".equals(var0)
               || "addon_craft_no".equals(var0)
               || "провожу".equals(var0)
               || "не_провожу".equals(var0)
               || "шахта_пошли".equals(var0)
               || "шахта_нет".equals(var0)
               || "верстак_покажу".equals(var0)
               || "верстак_где_хочешь".equals(var0)
               || "снаряжение_пока".equals(var0)
               || "еда_нет".equals(var0)
               || var0.startsWith("дрова_")
            : false;
      }
   }

   public static List<WheelShow.Ответ> computeAndFilterRoot(List<WheelShow.Ответ> var0, List<WheelShow.Ответ> var1) {
      if (var0 != null && var0.size() > 4) {
         for (WheelShow.Ответ var3 : var0) {
            if (var3 != null && isQuestionAnswerId(var3.id())) {
               lastBuckets = List.of();
               currentPageIndex = 0;
               CoreBugFixHooks.injectMissingAskSubfolders(var0, lastBuckets);
               return var1;
            }
         }

         ArrayList var17 = new ArrayList();
         ArrayList var18 = new ArrayList();
         ArrayList var4 = new ArrayList();
         ArrayList var5 = new ArrayList();
         ArrayList var6 = new ArrayList();
         ArrayList var7 = new ArrayList();
         WheelShow.Ответ var8 = null;
         WheelShow.Ответ var9 = null;
         WheelShow.Ответ var10 = null;

         for (WheelShow.Ответ var12 : var0) {
            String var13 = var12.id() != null ? var12.id() : "";
            String var14 = var12.текст() != null ? var12.текст().toLowerCase(Locale.ROOT) : "";
            String var15 = var12.папка() != null ? var12.папка() : "";
            if (var13.equals("addon_guide_portal")) {
               var10 = var12;
               var7.add(var12);
            } else if (var13.equals("addon_enter_portal")
               || var13.equals("addon_piglin_barter")
               || var13.equals("addon_nether_sniff")
               || var13.equals("addon_dragon_help")
               || var13.equals("addon_toggle_elytra")
               || var13.equals("addon_elytra_fireworks")) {
               var7.add(var12);
            } else if (var13.equals("addon_smelt_ore") || var13.equals("addon_smelt_food") || var13.equals("addon_toggle_auto_smelt")) {
               var5.add(unfolder(var12));
            } else if (var13.equals("addon_herd")
               || var13.equals("addon_toggle_auto_herd")
               || var13.equals("addon_garden")
               || var13.equals("addon_fish")
               || var13.equals("addon_stop_farm")) {
               var6.add(unfolder(var12));
            } else if (var13.equals("addon_come_here")) {
               var9 = unfolder(var12);
            } else if (!var13.equals("иди") && !var13.equals("не_ходи") && !var13.equals("addon_follow_toggle")) {
               if (!var13.equals("addon_mine_together")
                  && !var13.equals("addon_ore_sense")
                  && !var13.equals("addon_sort_chests")
                  && !var13.contains("шахт")
                  && !var13.contains("дерев")
                  && !var13.contains("дров")
                  && !var13.equals("еды")
                  && !var13.equals("отдай_руду")
                  && !var14.contains("шахт")
                  && !var14.contains("дров")
                  && !var14.contains("дерев")
                  && !var14.contains("руд")
                  && !var14.contains("сундук")
                  && !var14.contains("добуд")
                  && !var14.contains("копа")) {
                  if (!var13.equals("addon_ping_borya") && !var13.equals("addon_boat_toggle") && !var13.equals("addon_drop_xp")) {
                     if (var15.isEmpty()) {
                        if (!var13.equals("домой") && !var14.contains("иди ко мне") && !var14.contains("иди сюда") && !var14.contains("за мной")) {
                           var18.add(var12);
                        } else {
                           var17.add(var12);
                        }
                     }
                  } else {
                     var18.add(unfolder(var12));
                  }
               } else if (var15.isEmpty() || var15.equals("Попросить…")) {
                  var4.add(unfolder(var12));
               }
            } else if (var8 == null) {
               var8 = unfolder(var12);
            }
         }

         ArrayList var19 = new ArrayList();
         if (var8 != null && !containsId(var19, var8.id())) {
            var19.add(var8);
         }

         if (var9 != null && !containsId(var19, var9.id())) {
            var19.add(var9);
         }

         for (WheelShow.Ответ var23 : var17) {
            if (!containsId(var19, var23.id())) {
               var19.add(var23);
            }
         }

         for (WheelShow.Ответ var24 : var18) {
            if (!containsId(var19, var24.id())) {
               var19.add(var24);
            }
         }

         if (var10 != null && !containsId(var19, var10.id())) {
            var19.add(var10);
         }

         ArrayList var22 = new ArrayList();

         for (WheelShow.Ответ var27 : var4) {
            if (!containsId(var22, var27.id())) {
               var22.add(var27);
            }
         }

         ArrayList var26 = new ArrayList();

         for (WheelShow.Ответ var32 : var5) {
            if (!containsId(var26, var32.id())) {
               var26.add(var32);
            }
         }

         for (WheelShow.Ответ var33 : var6) {
            if (!containsId(var26, var33.id())) {
               var26.add(var33);
            }
         }

         for (WheelShow.Ответ var34 : var1) {
            if (var34.id() != null && var34.id().startsWith("папка:")) {
               String var16 = var34.текст() != null ? var34.текст().toLowerCase(Locale.ROOT) : "";
               if (!var16.contains("попрос")) {
                  if (!var16.contains("шахт") && !var16.contains("дров") && !var16.contains("добы")) {
                     if (!containsId(var19, var34.id())) {
                        var19.add(var34);
                     }
                  } else if (!containsId(var22, var34.id())) {
                     var22.add(var34);
                  }
               }
            }
         }

         ArrayList var31 = new ArrayList(4);
         if (!var19.isEmpty()) {
            var31.add(new WheelPageState.PageBucket("Основное", var19));
         }

         if (!var22.isEmpty()) {
            var31.add(new WheelPageState.PageBucket("Добыча и база", var22));
         }

         if (!var26.isEmpty()) {
            var31.add(new WheelPageState.PageBucket("Хозяйство", var26));
         }

         if (!var7.isEmpty()) {
            var31.add(new WheelPageState.PageBucket("Ад и Энд", var7));
         }

         if (var31.isEmpty()) {
            lastBuckets = List.of();
            currentPageIndex = 0;
            CoreBugFixHooks.injectMissingAskSubfolders(var0, lastBuckets);
            return var1;
         }

         lastBuckets = var31;
         if (currentPageIndex >= var31.size()) {
            currentPageIndex = 0;
         }

         List var10000 = ((WheelPageState.PageBucket)var31.get(currentPageIndex)).items();
         CoreBugFixHooks.injectMissingAskSubfolders(var0, lastBuckets);
         return var10000;
      } else {
         lastBuckets = List.of();
         currentPageIndex = 0;
         CoreBugFixHooks.injectMissingAskSubfolders(var0, lastBuckets);
         return var1;
      }
   }

   private static WheelShow.Ответ unfolder(WheelShow.Ответ var0) {
      String var1 = var0.почему() != null ? var0.почему() : "";
      if (var0.папка() != null && !var0.папка().isEmpty()) {
         return new WheelShow.Ответ(var0.id(), var0.текст(), var0.можно(), var1, "");
      } else {
         return var0.почему() == null ? new WheelShow.Ответ(var0.id(), var0.текст(), var0.можно(), "", "") : var0;
      }
   }

   private static boolean containsId(List<WheelShow.Ответ> var0, String var1) {
      if (var1 == null) {
         return false;
      }

      for (WheelShow.Ответ var3 : var0) {
         if (var1.equals(var3.id())) {
            return true;
         }
      }

      return false;
   }

   public record PageBucket(String title, List<WheelShow.Ответ> items) {
   }
}
