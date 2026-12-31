package com.boryaaddon.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.minecraft.class_1263;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3719;
import net.minecraft.class_5321;
import net.minecraft.class_5455;
import net.minecraft.class_7924;

public final class AddonBoryaState {
   private static final Map<UUID, AddonBoryaState.Data> STATES = new ConcurrentHashMap<>();

   private AddonBoryaState() {
   }

   public static AddonBoryaState.Data of(BoryaEntity var0) {
      return STATES.computeIfAbsent(var0.method_5667(), var0x -> new AddonBoryaState.Data());
   }

   public static void clearAll() {
      STATES.clear();
   }

   public static void stowOrDrop(BoryaEntity var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         class_1799 var2 = var0.stow(var1);
         if (var0.bag() != null) {
            var0.bag().method_5431();
         }

         if (var2 != null && !var2.method_7960()) {
            var0.method_5775(var2);
         }
      }
   }

   public static boolean canAddToMainBag(class_1263 var0, class_1799 var1) {
      if (var0 != null && var1 != null && !var1.method_7960()) {
         int var2 = mainBagLimit(var0);

         for (int var3 = 0; var3 < var2; var3++) {
            class_1799 var4 = var0.method_5438(var3);
            if (var4.method_7960()) {
               return true;
            }

            if (class_1799.method_31577(var4, var1) && var4.method_7947() < Math.min(var4.method_7914(), var0.method_5444())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void saveRescuedToNbt(BoryaEntity var0, class_2487 var1) {
      if (var0 != null && var1 != null) {
         AddonBoryaState.Data var2 = STATES.get(var0.method_5667());
         if (var2 != null && (!var2.rescuedItems.isEmpty() || var2.rescueDeathPos != null)) {
            class_5455 var3 = var0.method_37908().method_30349();
            class_2487 var4 = new class_2487();
            if (var2.rescueDeathPos != null) {
               var4.method_10569("dx", var2.rescueDeathPos.method_10263());
               var4.method_10569("dy", var2.rescueDeathPos.method_10264());
               var4.method_10569("dz", var2.rescueDeathPos.method_10260());
            }

            if (var2.rescueDeathDim != null) {
               var4.method_10582("dim", var2.rescueDeathDim.method_29177().toString());
            }

            if (var2.rescueOwnerUuid != null) {
               var4.method_25927("owner", var2.rescueOwnerUuid);
            }

            var4.method_10544("until", var2.rescueUntilTick);
            class_2499 var5 = new class_2499();

            for (class_1799 var7 : var2.rescuedItems) {
               if (var7 != null && !var7.method_7960()) {
                  var5.add(var7.method_57358(var3));
               }
            }

            var4.method_10566("items", var5);
            var1.method_10566("BoryaAddonRescue", var4);
         }
      }
   }

   public static void loadRescuedFromNbt(BoryaEntity var0, class_2487 var1) {
      if (var0 != null && var1 != null && var1.method_10573("BoryaAddonRescue", 10)) {
         class_2487 var2 = var1.method_10562("BoryaAddonRescue");
         AddonBoryaState.Data var3 = of(var0);
         if (var2.method_10545("dx")) {
            var3.rescueDeathPos = new class_2338(var2.method_10550("dx"), var2.method_10550("dy"), var2.method_10550("dz"));
         }

         if (var2.method_10545("dim")) {
            class_2960 var4 = class_2960.method_12829(var2.method_10558("dim"));
            if (var4 != null) {
               var3.rescueDeathDim = class_5321.method_29179(class_7924.field_41223, var4);
            }
         }

         if (var2.method_25928("owner")) {
            var3.rescueOwnerUuid = var2.method_25926("owner");
         }

         var3.rescueUntilTick = var2.method_10537("until");
         var3.rescuedItems.clear();
         class_5455 var7 = var0.method_37908().method_30349();
         class_2499 var5 = var2.method_10554("items", 10);

         for (int var6 = 0; var6 < var5.size(); var6++) {
            class_1799.method_57360(var7, var5.method_10602(var6)).ifPresent(var3.rescuedItems::add);
         }
      }
   }

   public static void startOrder(BoryaEntity var0, AddonBoryaState.Order var1, long var2) {
      FieldOrders.replaceOldOrder(var0, var1);
      AddonBoryaState.Data var4 = of(var0);
      var4.activeOrder = var1;
      var4.orderUntilTick = var0.method_37908().method_8510() + var2;
      var4.anchorPos = var0.method_24515();
      BoryaBugfixes281Helper.preemptForImmediateOrder(var0);
   }

   public static void stopOrder(BoryaEntity var0) {
      AddonBoryaState.Data var1 = of(var0);
      var1.activeOrder = AddonBoryaState.Order.NONE;
      var1.orderUntilTick = 0L;
      var1.statusText = null;
      long var2 = System.currentTimeMillis() + 300000L;
      if (var1.nextAutoGardenMs < var2) {
         var1.nextAutoGardenMs = var2;
      }

      if (var1.nextAutoHerdMs < var2) {
         var1.nextAutoHerdMs = var2;
      }
   }

   public static boolean isOrderActive(BoryaEntity var0, AddonBoryaState.Order var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.activeOrder != var1) {
         return false;
      } else if (var0.method_37908().method_8510() > var2.orderUntilTick) {
         var2.activeOrder = AddonBoryaState.Order.NONE;
         var2.statusText = null;
         return false;
      } else {
         return true;
      }
   }

   public static boolean hasAnyOrder(BoryaEntity var0) {
      return isOrderActive(var0, AddonBoryaState.Order.HERD)
         || isOrderActive(var0, AddonBoryaState.Order.GARDEN)
         || isOrderActive(var0, AddonBoryaState.Order.FISH)
         || isOrderActive(var0, AddonBoryaState.Order.CRAFT)
         || isOrderActive(var0, AddonBoryaState.Order.MINE_TARGET)
         || isOrderActive(var0, AddonBoryaState.Order.SORT_CHESTS);
   }

   public static void setStatus(BoryaEntity var0, String var1, class_1792 var2) {
      AddonBoryaState.Data var3 = of(var0);
      var3.statusText = var1;
      var3.statusIcon = var2 == null ? class_1802.field_8861 : var2;
      var3.statusUntilTick = var0.method_37908().method_8510() + 60L;
   }

   public static void sayCool(BoryaEntity var0, String var1, long var2) {
      AddonBoryaState.Data var4 = of(var0);
      long var5 = var0.method_37908().method_8510();
      if (var5 >= var4.nextBubbleTick) {
         var4.nextBubbleTick = var5 + var2;
         if (!var0.bubble().говорит()) {
            var0.bubble().сказать(var1);
         }
      }
   }

   public static boolean hasOrPullAdjacent(BoryaEntity var0, Predicate<class_1799> var1, int var2, boolean var3) {
      class_1263 var4 = var0.bag();

      for (int var5 = 0; var5 < var4.method_5439(); var5++) {
         class_1799 var6 = var4.method_5438(var5);
         if (!var6.method_7960() && var1.test(var6)) {
            return true;
         }
      }

      class_1263 var13 = findChestContaining(var0.method_37908(), var0.method_24515(), 4, var1);
      if (var13 == null) {
         return false;
      }

      if (!var3) {
         return true;
      }

      int var14 = 0;

      for (int var7 = 0; var7 < var13.method_5439() && var14 < var2; var7++) {
         class_1799 var8 = var13.method_5438(var7);
         if (!var8.method_7960() && var1.test(var8)) {
            int var9 = Math.min(var8.method_7947(), var2 - var14);
            class_1799 var10 = var8.method_7971(var9);
            if (var8.method_7960()) {
               var13.method_5447(var7, class_1799.field_8037);
            }

            class_1799 var11 = var0.stow(var10);
            if (!var11.method_7960()) {
               class_1799 var12 = insertInto(var13, var11);
               if (!var12.method_7960()) {
                  var0.method_5775(var12);
               }

               var14 += var9 - var11.method_7947();
               break;
            }

            var14 += var9;
         }
      }

      if (var14 > 0) {
         var13.method_5431();
         var4.method_5431();
      }

      return var14 > 0;
   }

   public static class_1799 findInBagOrChest(BoryaEntity var0, Predicate<class_1799> var1, int var2) {
      class_1263 var3 = var0.bag();

      for (int var4 = 0; var4 < var3.method_5439(); var4++) {
         class_1799 var5 = var3.method_5438(var4);
         if (!var5.method_7960() && var1.test(var5)) {
            return var5;
         }
      }

      int var8 = Math.min(var2, 4);
      if (var8 > 0) {
         class_1263 var9 = findChestContaining(var0.method_37908(), var0.method_24515(), var8, var1);
         if (var9 != null) {
            for (int var6 = 0; var6 < var9.method_5439(); var6++) {
               class_1799 var7 = var9.method_5438(var6);
               if (!var7.method_7960() && var1.test(var7)) {
                  return var7;
               }
            }
         }
      }

      return class_1799.field_8037;
   }

   public static boolean consumeOneFromBagOrChest(BoryaEntity var0, Predicate<class_1799> var1, int var2) {
      class_1263 var3 = var0.bag();

      for (int var4 = 0; var4 < var3.method_5439(); var4++) {
         class_1799 var5 = var3.method_5438(var4);
         if (!var5.method_7960() && var1.test(var5)) {
            var5.method_7934(1);
            if (var5.method_7960()) {
               var3.method_5447(var4, class_1799.field_8037);
            }

            var3.method_5431();
            return true;
         }
      }

      int var8 = Math.min(var2, 4);
      if (var8 > 0) {
         class_1263 var9 = findChestContaining(var0.method_37908(), var0.method_24515(), var8, var1);
         if (var9 != null) {
            for (int var6 = 0; var6 < var9.method_5439(); var6++) {
               class_1799 var7 = var9.method_5438(var6);
               if (!var7.method_7960() && var1.test(var7)) {
                  var7.method_7934(1);
                  if (var7.method_7960()) {
                     var9.method_5447(var6, class_1799.field_8037);
                  }

                  var9.method_5431();
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean isBlockUnreachable(BoryaEntity var0, class_2338 var1) {
      Long var2 = of(var0).unreachableBlocks.get(var1);
      if (var2 == null) {
         return false;
      } else if (var0.method_37908().method_8510() >= var2) {
         of(var0).unreachableBlocks.remove(var1);
         return false;
      } else {
         return true;
      }
   }

   public static void markBlockUnreachable(BoryaEntity var0, class_2338 var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.unreachableBlocks.size() > 64) {
         var2.unreachableBlocks.clear();
      }

      var2.unreachableBlocks.put(var1.method_10062(), var0.method_37908().method_8510() + 1200L);
   }

   public static boolean isEntityUnreachable(BoryaEntity var0, UUID var1) {
      Long var2 = of(var0).unreachableEntities.get(var1);
      if (var2 == null) {
         return false;
      } else if (var0.method_37908().method_8510() >= var2) {
         of(var0).unreachableEntities.remove(var1);
         return false;
      } else {
         return true;
      }
   }

   public static void markEntityUnreachable(BoryaEntity var0, UUID var1) {
      AddonBoryaState.Data var2 = of(var0);
      if (var2.unreachableEntities.size() > 64) {
         var2.unreachableEntities.clear();
      }

      var2.unreachableEntities.put(var1, var0.method_37908().method_8510() + 1200L);
   }

   public static boolean isStorageContainer(class_2586 var0) {
      return var0 instanceof class_2595 || var0 instanceof class_3719;
   }

   public static class_1263 resolveStorageContainer(class_1937 var0, class_2338 var1) {
      if (var0 != null && var1 != null) {
         class_2586 var2 = var0.method_8321(var1);
         if (var2 instanceof class_2595) {
            class_2680 var6 = var0.method_8320(var1);
            if (var6.method_26204() instanceof class_2281 var4) {
               class_1263 var7 = class_2281.method_17458(var4, var6, var0, var1, true);
               if (var7 != null) {
                  return var7;
               }
            }

            return (class_2595)var2;
         } else {
            return var2 instanceof class_3719 var3 ? var3 : null;
         }
      } else {
         return null;
      }
   }

   public static class_2338 findNearestStoragePosContaining(class_1937 var0, class_2338 var1, int var2, Predicate<class_1799> var3) {
      return findNearestStoragePosContaining(null, var0, var1, var2, var3);
   }

   public static class_2338 findNearestStoragePosContaining(BoryaEntity var0, class_1937 var1, class_2338 var2, int var3, Predicate<class_1799> var4) {
      class_2338 var5 = null;
      double var6 = Double.MAX_VALUE;

      for (class_2338 var9 : class_2338.method_10097(var2.method_10069(-var3, -3, -var3), var2.method_10069(var3, 3, var3))) {
         if (var0 == null || !isBlockUnreachable(var0, var9)) {
            class_1263 var10 = resolveStorageContainer(var1, var9);
            if (var10 != null) {
               for (int var11 = 0; var11 < var10.method_5439(); var11++) {
                  class_1799 var12 = var10.method_5438(var11);
                  if (!var12.method_7960() && var4.test(var12)) {
                     double var13 = var9.method_10262(var2);
                     if (var13 < var6) {
                        var6 = var13;
                        var5 = var9.method_10062();
                     }
                     break;
                  }
               }
            }
         }
      }

      return var5;
   }

   public static class_2338 findNearestStorageWithSpace(class_1937 var0, class_2338 var1, int var2) {
      return findNearestStorageWithSpace(null, var0, var1, var2);
   }

   public static class_2338 findNearestStorageWithSpace(BoryaEntity var0, class_1937 var1, class_2338 var2, int var3) {
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (class_2338 var8 : class_2338.method_10097(var2.method_10069(-var3, -3, -var3), var2.method_10069(var3, 3, var3))) {
         if (var0 == null || !isBlockUnreachable(var0, var8)) {
            class_1263 var9 = resolveStorageContainer(var1, var8);
            if (var9 != null && hasAnyFreeSlot(var9)) {
               double var10 = var8.method_10262(var2);
               if (var10 < var5) {
                  var5 = var10;
                  var4 = var8.method_10062();
               }
            }
         }
      }

      return var4;
   }

   public static int pullMatchingFromContainer(BoryaEntity var0, class_1263 var1, Predicate<class_1799> var2, int var3) {
      class_1263 var4 = var0.bag();
      int var5 = 0;
      boolean var6 = false;

      for (int var7 = 0; var7 < var1.method_5439() && var5 < var3; var7++) {
         class_1799 var8 = var1.method_5438(var7);
         if (!var8.method_7960() && var2.test(var8)) {
            int var9 = Math.min(var8.method_7947(), var3 - var5);
            class_1799 var10 = var8.method_7971(var9);
            var6 = true;
            if (var8.method_7960()) {
               var1.method_5447(var7, class_1799.field_8037);
            }

            class_1799 var11 = var0.stow(var10);
            if (!var11.method_7960()) {
               class_1799 var12 = insertInto(var1, var11);
               if (!var12.method_7960()) {
                  var0.method_5775(var12);
               }

               var5 += var9 - var11.method_7947();
               break;
            }

            var5 += var9;
         }
      }

      if (var6 || var5 > 0) {
         var1.method_5431();
         var4.method_5431();
      }

      return var5;
   }

   public static int mainBagLimit(class_1263 var0) {
      if (var0 == null) {
         return 0;
      } else {
         return var0 instanceof МешокБори ? Math.min(27, var0.method_5439()) : var0.method_5439();
      }
   }

   public static int depositMatchingToContainer(class_1263 var0, class_1263 var1, Predicate<class_1799> var2, int var3) {
      int var4 = 0;
      int var5 = 0;
      int var6 = mainBagLimit(var0);

      for (int var7 = 0; var7 < var6; var7++) {
         class_1799 var8 = var0.method_5438(var7);
         if (!var8.method_7960() && var2.test(var8)) {
            if (var5 < var3) {
               int var9 = Math.min(var8.method_7947(), var3 - var5);
               var5 += var9;
               if (var8.method_7947() > var9) {
                  class_1799 var10 = var8.method_7971(var8.method_7947() - var9);
                  class_1799 var11 = insertInto(var1, var10);
                  var4 += var10.method_7947() - var11.method_7947();
                  if (!var11.method_7960()) {
                     var8.method_7933(var11.method_7947());
                  }
               }
            } else {
               class_1799 var12 = insertInto(var1, var8.method_7972());
               int var13 = var8.method_7947() - var12.method_7947();
               if (var13 > 0) {
                  var4 += var13;
                  var0.method_5447(var7, var12);
               }
            }
         }
      }

      if (var4 > 0) {
         var0.method_5431();
         var1.method_5431();
      }

      return var4;
   }

   public static class_2338 findNearestChestPosContaining(class_1937 var0, class_2338 var1, int var2, Predicate<class_1799> var3) {
      class_2338 var4 = null;
      double var5 = Double.MAX_VALUE;

      for (class_2338 var8 : class_2338.method_10097(var1.method_10069(-var2, -3, -var2), var1.method_10069(var2, 3, var2))) {
         if (var0.method_8321(var8) instanceof class_2595 var10) {
            for (int var11 = 0; var11 < var10.method_5439(); var11++) {
               class_1799 var12 = var10.method_5438(var11);
               if (!var12.method_7960() && var3.test(var12)) {
                  double var13 = var8.method_10262(var1);
                  if (var13 < var5) {
                     var5 = var13;
                     var4 = var8.method_10062();
                  }
                  break;
               }
            }
         }
      }

      return var4;
   }

   public static int pullMatchingFromChest(BoryaEntity var0, class_2595 var1, Predicate<class_1799> var2, int var3) {
      class_1263 var4 = var0.bag();
      int var5 = 0;

      for (int var6 = 0; var6 < var1.method_5439() && var5 < var3; var6++) {
         class_1799 var7 = var1.method_5438(var6);
         if (!var7.method_7960() && var2.test(var7)) {
            int var8 = Math.min(var7.method_7947(), var3 - var5);
            class_1799 var9 = var7.method_7971(var8);
            if (var7.method_7960()) {
               var1.method_5447(var6, class_1799.field_8037);
            }

            class_1799 var10 = var0.stow(var9);
            if (!var10.method_7960()) {
               class_1799 var11 = insertInto(var1, var10);
               if (!var11.method_7960()) {
                  var0.method_5775(var11);
               }

               var5 += var8 - var10.method_7947();
               break;
            }

            var5 += var8;
         }
      }

      if (var5 > 0) {
         var1.method_5431();
         var4.method_5431();
      }

      return var5;
   }

   public static class_1263 findChestContaining(class_1937 var0, class_2338 var1, int var2, Predicate<class_1799> var3) {
      for (class_2338 var5 : class_2338.method_10097(var1.method_10069(-var2, -3, -var2), var1.method_10069(var2, 3, var2))) {
         if (var0.method_8321(var5) instanceof class_2595 var7) {
            for (int var8 = 0; var8 < var7.method_5439(); var8++) {
               class_1799 var9 = var7.method_5438(var8);
               if (!var9.method_7960() && var3.test(var9)) {
                  return var7;
               }
            }
         }
      }

      return null;
   }

   public static class_2338 findNearestChestWithSpace(class_1937 var0, class_2338 var1, int var2) {
      class_2338 var3 = null;
      double var4 = Double.MAX_VALUE;

      for (class_2338 var7 : class_2338.method_10097(var1.method_10069(-var2, -3, -var2), var1.method_10069(var2, 3, var2))) {
         if (var0.method_8321(var7) instanceof class_2595 var9 && hasAnyFreeSlot(var9)) {
            double var10 = var7.method_10262(var1);
            if (var10 < var4) {
               var4 = var10;
               var3 = var7.method_10062();
            }
         }
      }

      return var3;
   }

   private static boolean hasAnyFreeSlot(class_1263 var0) {
      for (int var1 = 0; var1 < var0.method_5439(); var1++) {
         if (var0.method_5438(var1).method_7960()) {
            return true;
         }
      }

      return false;
   }

   public static int countOccupiedSlots(class_1263 var0) {
      int var1 = 0;
      int var2 = mainBagLimit(var0);

      for (int var3 = 0; var3 < var2; var3++) {
         if (!var0.method_5438(var3).method_7960()) {
            var1++;
         }
      }

      return var1;
   }

   public static int depositMatchingToChest(class_1263 var0, class_2595 var1, Predicate<class_1799> var2, int var3) {
      int var4 = 0;
      int var5 = 0;
      int var6 = mainBagLimit(var0);

      for (int var7 = 0; var7 < var6; var7++) {
         class_1799 var8 = var0.method_5438(var7);
         if (!var8.method_7960() && var2.test(var8)) {
            if (var5 < var3) {
               int var9 = Math.min(var8.method_7947(), var3 - var5);
               var5 += var9;
               if (var8.method_7947() > var9) {
                  class_1799 var10 = var8.method_7971(var8.method_7947() - var9);
                  class_1799 var11 = insertInto(var1, var10);
                  var4 += var10.method_7947() - var11.method_7947();
                  if (!var11.method_7960()) {
                     var8.method_7933(var11.method_7947());
                  }
               }
            } else {
               class_1799 var12 = insertInto(var1, var8.method_7972());
               int var13 = var8.method_7947() - var12.method_7947();
               if (var13 > 0) {
                  var4 += var13;
                  var0.method_5447(var7, var12);
               }
            }
         }
      }

      if (var4 > 0) {
         var0.method_5431();
         var1.method_5431();
      }

      return var4;
   }

   public static class_1799 insertInto(class_1263 var0, class_1799 var1) {
      if (var1.method_7960()) {
         return class_1799.field_8037;
      }

      class_1799 var2 = var1.method_7972();

      for (int var3 = 0; var3 < var0.method_5439() && !var2.method_7960(); var3++) {
         class_1799 var4 = var0.method_5438(var3);
         int var5 = Math.min(var4.method_7914(), var0.method_5444());
         if (!var4.method_7960() && class_1799.method_31577(var4, var2) && var4.method_7947() < var5) {
            int var6 = Math.min(var2.method_7947(), var5 - var4.method_7947());
            var4.method_7933(var6);
            var2.method_7934(var6);
         }
      }

      for (int var7 = 0; var7 < var0.method_5439() && !var2.method_7960(); var7++) {
         if (var0.method_5438(var7).method_7960()) {
            int var8 = Math.min(var2.method_7947(), Math.min(var2.method_7914(), var0.method_5444()));
            var0.method_5447(var7, var2.method_7971(var8));
         }
      }

      return var2;
   }

   public static final class Data {
      public AddonBoryaState.Order activeOrder = AddonBoryaState.Order.NONE;
      public long orderUntilTick = 0L;
      public class_2338 anchorPos = null;
      public String statusText = null;
      public class_1792 statusIcon = class_1802.field_8861;
      public long statusUntilTick = 0L;
      public long nextWarmthTick = 0L;
      public long nextFriendXpTick = 0L;
      public long nextGiftTick = 0L;
      public long nextFoodShareTick = 0L;
      public long nextOrePingTick = 0L;
      public long nextShieldTick = 0L;
      public long nextSoulboundTick = 0L;
      public long nextGreenThumbTick = 0L;
      public long nextHerdCareTick = 0L;
      public long nextBubbleTick = 0L;
      public long nextHerdObsTick = 0L;
      public long nextGardenObsTick = 0L;
      public long nextFriendObsTick = 0L;
      public long nextFishObsTick = 0L;
      public long nextFishPerkTick = 0L;
      public long nextFishWatchReactTick = 0L;
      public boolean wasSleeping = false;
      public boolean wasInWater = false;
      public long lastNightDay = -1L;
      public long nextWetReactTick = 0L;
      public long nextHookReactTick = 0L;
      public long nextPlayerHitReactTick = 0L;
      public long nextHurtReactTick = 0L;
      public long nextRainReactTick = 0L;
      public long nextEatReactTick = 0L;
      public long nextCasualChatTick = 0L;
      public long nextAmbientReactTick = 0L;
      public long nextLowHpWarnTick = 0L;
      public long lastDawnDay = -1L;
      public long crouchUntilTick = 0L;
      public int togetherSeconds = 0;
      public boolean wantToFindGift = false;
      public long nextAutoGardenMs = 0L;
      public long nextAutoHerdMs = 0L;
      public long nextAutoCraftMs = 0L;
      public long nextCraftAskDeniedMs = 0L;
      public long nextCraftCheckTick = 0L;
      public long nextAutoGardenScanTick = 0L;
      public long nextAutoHerdScanTick = 0L;
      public long craftAskUntilTick = 0L;
      public Boolean craftAskReply = null;
      public boolean craftAskHasReadyChest = false;
      public String craftAskSummary = null;
      public double lastMineX = 0.0;
      public double lastMineY = 0.0;
      public double lastMineZ = 0.0;
      public int mineStuckSeconds = 0;
      public long nextMineTorchTick = 0L;
      public String pendingReactType = null;
      public class_243 pendingReactTarget = null;
      public int pendingReactTrick = 0;
      public long pendingReactExpiresTick = 0L;
      public UUID coopFeedPartnerId = null;
      public long coopFeedExpiresTick = 0L;
      public long nextCoopFeedTick = 0L;
      public UUID pendingSnackPlayerId = null;
      public long pendingSnackExpiresTick = 0L;
      public class_2338 pendingOrePointPos = null;
      public String pendingOrePointName = null;
      public boolean pendingOreExplicit = false;
      public long pendingOreExpiresTick = 0L;
      public UUID pendingPetPlayerId = null;
      public boolean pendingPetIsCrouch = false;
      public long pendingPetExpiresTick = 0L;
      public long nextPetReactTick = 0L;
      public long nextCrouchHangoutTick = 0L;
      public long nextTorchPlaceTick = 0L;
      public long nextAmbushWarnTick = 0L;
      public long nextAntiCreeperTick = 0L;
      public long creeperAlertUntilTick = 0L;
      public long creeperShameUntilTick = 0L;
      public long nextCreeperStopLineTick = 0L;
      public long nextChatTriggerTick = 0L;
      public long nextNineLivesTick = 0L;
      public long nextArrowBlockTick = 0L;
      public long nextBerserkTick = 0L;
      public long nextMedicPotionTick = 0L;
      public UUID lastPlayerHitMobId = null;
      public long lastPlayerHitTick = 0L;
      public UUID lastBoryaHitMobId = null;
      public long lastBoryaHitTick = 0L;
      public long nextComboTick = 0L;
      public final List<class_2338> targetedMineQueue = new ArrayList<>();
      public String targetedMineLabel = null;
      public UUID targetedMineDeliverTo = null;
      public final List<class_1799> targetedMineCollected = new ArrayList<>();
      public class_2338 sortSpecificChestPos = null;
      public class_2338 sortAnchorPos = null;
      public boolean holdingVisualProp = false;
      public long nextCoopFishRetryTick = 0L;
      public class_2338 activeMineAimPos = null;
      public class_2680 activeMineAimState = null;
      public long activeMineAimUntilTick = 0L;
      public class_2338 pendingBreakPos = null;
      public class_2680 pendingBreakState = null;
      public long pendingBreakUntilTick = 0L;
      public class_2338 rescueDeathPos = null;
      public class_5321<class_1937> rescueDeathDim = null;
      public UUID rescueOwnerUuid = null;
      public long rescueUntilTick = 0L;
      public final List<class_1799> rescuedItems = new ArrayList<>();
      public final Map<UUID, Long> warnedAmbushMobs = new ConcurrentHashMap<>();
      public final Map<UUID, Long> milkCooldowns = new ConcurrentHashMap<>();
      public final Map<UUID, Boolean> trackedAnimals = new ConcurrentHashMap<>();
      public final Map<UUID, Long> reactedInLove = new ConcurrentHashMap<>();
      public final Set<UUID> seenEggDrops = ConcurrentHashMap.newKeySet();
      public final Map<class_2338, Integer> watchedCrops = new ConcurrentHashMap<>();
      public final Set<class_2338> watchedSaplings = ConcurrentHashMap.newKeySet();
      public final Set<class_2338> watchedFarmland = ConcurrentHashMap.newKeySet();
      public final Map<class_2338, Long> unreachableBlocks = new ConcurrentHashMap<>();
      public final Map<UUID, Long> unreachableEntities = new ConcurrentHashMap<>();
   }

   public enum Order {
      NONE,
      HERD,
      GARDEN,
      FISH,
      CRAFT,
      MINE_TARGET,
      SORT_CHESTS;
   }
}
