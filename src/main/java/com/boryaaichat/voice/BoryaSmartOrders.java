package com.boryaaichat.voice;

import com.boryaaichat.BoryaActionBridge;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1542;
import net.minecraft.class_1569;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_1810;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2498;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_239.class_240;
import net.minecraft.server.MinecraftServer;

public final class BoryaSmartOrders {
   private static final Map<UUID, BoryaSmartOrders.SmartJob> ACTIVE = new ConcurrentHashMap<>();
   private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b(\\d{1,3})\\b");
   private static final Pattern DIM_PATTERN = Pattern.compile("(\\d)\\s*[xх×*]\\s*(\\d)");

   private BoryaSmartOrders() {
   }

   public static void cancel(BoryaEntity var0) {
      if (var0 != null) {
         ACTIVE.remove(var0.method_5667());
      }
   }

   public static void clearAll() {
      ACTIVE.clear();
   }

   public static boolean isActive(BoryaEntity var0) {
      return var0 != null && ACTIVE.containsKey(var0.method_5667());
   }

   public static void reportToPlayer(BoryaEntity var0, class_3218 var1, UUID var2, String var3) {
      if (var0 != null && var1 != null && var3 != null && !var3.isBlank()) {
         try {
            class_3222 var4 = var2 != null ? var1.method_8503().method_3760().method_14602(var2) : null;
            if (var4 != null && !var4.method_14239() && var4.method_51469() == var1) {
               var0.method_5988().method_6230(var4.method_23317(), var4.method_23320(), var4.method_23321(), 50.0F, 50.0F);
               BoryaActionBridge.speak(var0, var4, var3, "радость");
               var4.method_43496(class_2561.method_43470("§6✦ Боря §8» §f" + var3));
            }
         } catch (Throwable var5) {
         }
      }
   }

   public static class_1309 findAimedMob(class_3218 var0, class_3222 var1, double var2) {
      if (var0 != null && var1 != null) {
         class_243 var4 = var1.method_33571();
         class_243 var5 = var1.method_5720().method_1029();
         class_243 var6 = var4.method_1019(var5.method_1021(var2));
         class_238 var7 = var1.method_5829().method_18804(var5.method_1021(var2)).method_1014(2.0);
         class_1309 var8 = null;
         double var9 = Double.MAX_VALUE;

         for (class_1297 var12 : var0.method_8333(
            var1, var7, var0x -> var0x instanceof class_1309 var1x && var1x.method_5805() && !(var0x instanceof BoryaEntity) && !(var0x instanceof class_3222)
         )) {
            class_1309 var13 = (class_1309)var12;
            class_238 var14 = var13.method_5829().method_1014(0.75);
            Optional var15 = var14.method_992(var4, var6);
            if (var15.isPresent()) {
               double var16 = var4.method_1025((class_243)var15.get());
               if (var16 < var9) {
                  var9 = var16;
                  var8 = var13;
               }
            }
         }

         return var8;
      } else {
         return null;
      }
   }

   public static boolean trySmartAttack(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
         class_1309 var5 = null;
         class_1309 var6 = findAimedMob(var1, var2, 36.0);
         if (var6 != null && (var4.isEmpty() || var4.equals("aim") || mobMatchesRussian(var6, var4))) {
            var5 = var6;
         }

         if (var5 == null && !var4.isEmpty() && !var4.equals("aim")) {
            List var7 = var1.method_8390(
               class_1309.class,
               var0.method_5829().method_1014(30.0),
               var1x -> var1x.method_5805() && !(var1x instanceof BoryaEntity) && !(var1x instanceof class_3222) && mobMatchesRussian(var1x, var4)
            );
            var7.sort(Comparator.comparingDouble(var1x -> var1x.method_5858(var0)));
            if (!var7.isEmpty()) {
               var5 = (class_1309)var7.get(0);
            }
         }

         if (var5 == null) {
            List var8 = var1.method_8390(class_1309.class, var0.method_5829().method_1014(28.0), var0x -> var0x.method_5805() && var0x instanceof class_1569);
            var8.sort(Comparator.comparingDouble(var1x -> var1x.method_5858(var0)));
            if (!var8.isEmpty()) {
               var5 = (class_1309)var8.get(0);
            }
         }

         if (var5 == null) {
            return false;
         }

         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         var0.method_5980(var5);
         var0.method_5942().method_6335(var5, 1.3);
         var0.method_5988().method_6226(var5, 60.0F, 60.0F);
         return true;
      } else {
         return false;
      }
   }

   private static boolean mobMatchesRussian(class_1309 var0, String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = class_7923.field_41177.method_10221(var0.method_5864()).method_12832().toLowerCase(Locale.ROOT);
         String var3 = var0.method_5864().method_5897().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (var3.contains(var1) || var2.contains(var1)) {
            return true;
         }

         if (var1.contains("скелет") && var2.contains("skeleton")) {
            return true;
         }

         if (!var1.contains("зомб") || !var2.contains("zombie") && !var2.contains("husk") && !var2.contains("drowned")) {
            if (var1.contains("крипер") && var2.contains("creeper")) {
               return true;
            }

            if (var1.contains("паук") && var2.contains("spider")) {
               return true;
            }

            if (var1.contains("эндер") && var2.contains("enderman")) {
               return true;
            }

            if (var1.contains("ведьм") && var2.contains("witch")) {
               return true;
            }

            if (var1.contains("пиглин") && var2.contains("piglin")) {
               return true;
            }

            if (var1.contains("ифрит") && var2.contains("blaze")) {
               return true;
            }

            if (var1.contains("гаст") && var2.contains("ghast")) {
               return true;
            }

            if (var1.contains("слиз") && var2.contains("slime")) {
               return true;
            }

            if (var1.contains("магм") && var2.contains("magma_cube")) {
               return true;
            }

            if (!var1.contains("разбойн") || !var2.contains("pillager") && !var2.contains("vindicator") && !var2.contains("evoker")) {
               if (var1.contains("утопл") && var2.contains("drowned")) {
                  return true;
               } else if (var1.contains("шалкер") && var2.contains("shulker")) {
                  return true;
               } else if (var1.contains("коров") && var2.contains("cow")) {
                  return true;
               } else if (var1.contains("свин") && var2.contains("pig")) {
                  return true;
               } else {
                  return var1.contains("овц") && var2.contains("sheep") ? true : var1.contains("кур") && var2.contains("chicken");
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   public static boolean startLootPickup(BoryaEntity var0, class_3218 var1, class_3222 var2) {
      if (var0 != null && var1 != null && var2 != null) {
         List var3 = var1.method_8390(
            class_1542.class, var0.method_5829().method_1014(24.0), var0x -> var0x != null && var0x.method_5805() && !var0x.method_6983().method_7960()
         );
         if (var3.isEmpty()) {
            return false;
         }

         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         BoryaSmartOrders.SmartJob var4 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.LOOT, var1, var2.method_5667(), var1.method_8510(), 280L);
         ACTIVE.put(var0.method_5667(), var4);
         return true;
      } else {
         return false;
      }
   }

   public static boolean startDigPit(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         int var4 = 3;
         int var5 = 3;
         byte var6 = 2;
         if (var3 != null) {
            Matcher var7 = DIM_PATTERN.matcher(var3.toLowerCase(Locale.ROOT));
            if (var7.find()) {
               var4 = Math.max(2, Math.min(5, Integer.parseInt(var7.group(1))));
               var5 = Math.max(2, Math.min(5, Integer.parseInt(var7.group(2))));
            }
         }

         class_2338 var16 = null;

         try {
            if (var2.method_5745(24.0, 0.0F, false) instanceof class_3965 var9 && var9.method_17783() == class_240.field_1332) {
               class_2338 var10 = var9.method_17777();
               if (var10.method_10262(var0.method_24515()) <= 676.0) {
                  var16 = var10;
               }
            }
         } catch (Throwable var15) {
         }

         if (var16 == null) {
            var16 = var0.method_24515().method_10079(var2.method_5735(), 2).method_10074();
         }

         BoryaSmartOrders.SmartJob var17 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.PIT, var1, var2.method_5667(), var1.method_8510(), 420L);
         int var18 = var4 / 2;
         int var19 = var5 / 2;

         for (int var11 = 0; var11 < var6; var11++) {
            for (int var12 = -var18; var12 <= var18 && var12 + var18 < var4; var12++) {
               for (int var13 = -var19; var13 <= var19 && var13 + var19 < var5; var13++) {
                  class_2338 var14 = var16.method_10069(var12, -var11, var13);
                  if (isSafeBreakableBlock(var1, var14)) {
                     var17.targets.add(var14);
                  }
               }
            }
         }

         if (var17.targets.isEmpty()) {
            return false;
         }

         var17.goalCount = var17.targets.size();
         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         ACTIVE.put(var0.method_5667(), var17);
         return true;
      } else {
         return false;
      }
   }

   public static boolean startBreakFarAim(BoryaEntity var0, class_3218 var1, class_3222 var2, boolean var3) {
      if (var0 != null && var1 != null && var2 != null) {
         class_2338 var4 = null;

         try {
            if (var2.method_5745(30.0, 0.0F, false) instanceof class_3965 var6 && var6.method_17783() == class_240.field_1332) {
               var4 = var6.method_17777();
            }
         } catch (Throwable var10) {
         }

         if (var4 != null && !(var4.method_10262(var0.method_24515()) > 1024.0)) {
            BoryaSmartOrders.SmartJob var11 = new BoryaSmartOrders.SmartJob(
               BoryaSmartOrders.JobKind.BREAK_FAR, var1, var2.method_5667(), var1.method_8510(), 300L
            );
            if (var3) {
               class_2350 var12 = var2.method_5735().method_10170();

               for (int var7 = 0; var7 <= 1; var7++) {
                  for (int var8 = -1; var8 <= 1; var8++) {
                     class_2338 var9 = var4.method_10086(var7).method_10079(var12, var8);
                     if (isSafeBreakableBlock(var1, var9)) {
                        var11.targets.add(var9);
                     }
                  }
               }
            } else if (isSafeBreakableBlock(var1, var4)) {
               var11.targets.add(var4);
            }

            if (var11.targets.isEmpty()) {
               return false;
            }

            var11.goalCount = var11.targets.size();
            cancel(var0);
            BoryaSmartBuildTask.cancel(var0);
            ACTIVE.put(var0.method_5667(), var11);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean startPlaceAtAim(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null) {
         String var4 = var3 == null ? "" : var3.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (findMatchingBlockSlot(var0, var4) < 0) {
            return false;
         }

         class_2338 var5 = null;

         try {
            if (var2.method_5745(24.0, 0.0F, false) instanceof class_3965 var7 && var7.method_17783() == class_240.field_1332) {
               class_2338 var8 = var7.method_17777();
               if (var8.method_10262(var0.method_24515()) <= 676.0) {
                  var5 = var8.method_10093(var7.method_17780());
               }
            }
         } catch (Throwable var9) {
         }

         if (var5 == null) {
            var5 = var0.method_24515().method_10079(var2.method_5735(), 1);
         }

         BoryaSmartOrders.SmartJob var10 = new BoryaSmartOrders.SmartJob(BoryaSmartOrders.JobKind.PLACE_AIM, var1, var2.method_5667(), var1.method_8510(), 220L);
         var10.targets.add(var5);
         var10.itemKeyword = var4;
         cancel(var0);
         BoryaSmartBuildTask.cancel(var0);
         ACTIVE.put(var0.method_5667(), var10);
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasQuantityHint(String var0) {
      if (var0 != null && !var0.isBlank()) {
         String var1 = var0.toLowerCase(Locale.ROOT).replace('ё', 'е');
         return NUMBER_PATTERN.matcher(var1).find() || var1.contains("half") || var1.contains("половин");
      } else {
         return false;
      }
   }

   public static String tryGiveWithQuantity(BoryaEntity var0, class_3218 var1, class_3222 var2, String var3) {
      if (var0 != null && var1 != null && var2 != null && var0.bag() != null) {
         String var4 = var3 == null ? "" : var3.toLowerCase(Locale.ROOT).replace('ё', 'е').trim();
         boolean var5 = var4.contains("half") || var4.contains("половин");
         int var6 = -1;
         Matcher var7 = NUMBER_PATTERN.matcher(var4);
         if (var7.find()) {
            var6 = Math.max(1, Math.min(256, Integer.parseInt(var7.group(1))));
         }

         String var8 = var4.replaceAll("\\b\\d{1,3}\\b", "").replace("half", "").replace("половину", "").replace("половина", "").replace(":", " ").trim();
         class_1263 var9 = var0.bag();
         int var10 = 0;
         ArrayList var11 = new ArrayList();
         int var12 = Math.min(54, var9.method_5439());

         for (int var13 = 0; var13 < var12; var13++) {
            class_1799 var14 = var9.method_5438(var13);
            if (!var14.method_7960() && itemStackMatchesRussian(var14, var8)) {
               var11.add(var13);
               var10 += var14.method_7947();
            }
         }

         if (var10 <= 0) {
            return "NONE";
         }

         int var26 = var5 ? Math.max(1, var10 / 2) : (var6 > 0 ? Math.min(var6, var10) : Math.min(64, var10));
         int var27 = var26;
         int var15 = 0;
         class_243 var16 = var2.method_33571().method_1020(var0.method_33571());
         double var17 = Math.max(0.1, var16.method_1033());
         class_243 var19 = var16.method_1021(Math.min(0.42, var17 * 0.08) / var17).method_1031(0.0, 0.18, 0.0);

         for (int var21 : var11) {
            if (var27 <= 0) {
               break;
            }

            class_1799 var22 = var9.method_5438(var21);
            if (!var22.method_7960()) {
               int var23 = Math.min(var27, var22.method_7947());
               class_1799 var24 = var22.method_46651(var23);
               var22.method_7934(var23);
               if (var22.method_7960()) {
                  var9.method_5447(var21, class_1799.field_8037);
               }

               class_1542 var25 = new class_1542(var1, var0.method_23317(), var0.method_23320() - 0.2, var0.method_23321(), var24);
               var25.method_18799(var19);
               var25.method_6982(10);
               var1.method_8649(var25);
               var27 -= var23;
               var15 += var23;
            }
         }

         var9.method_5431();
         var0.method_6104(class_1268.field_5808);
         var1.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.6F, 1.15F);
         return var6 > 0 && var15 < var6 ? "PARTIAL:" + var15 : "OK:" + var15;
      } else {
         return null;
      }
   }

   public static boolean tryAutoGatherThenBuild(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3, Runnable var4) {
      if (var0 != null && var1 != null && var2 != null && var4 != null) {
         class_2338 var5 = var0.method_24515();
         BoryaSmartOrders.SmartJob var6 = new BoryaSmartOrders.SmartJob(
            BoryaSmartOrders.JobKind.AUTO_GATHER_BLOCKS, var1, var2.method_5667(), var1.method_8510(), 240L
         );
         var6.goalCount = Math.max(4, Math.min(12, var3));
         var6.onComplete = var4;

         for (int var7 = 1; var7 <= 8 && var6.targets.size() < var6.goalCount + 4; var7++) {
            for (int var8 = -var7; var8 <= var7 && var6.targets.size() < var6.goalCount + 4; var8++) {
               for (int var9 = -var7; var9 <= var7 && var6.targets.size() < var6.goalCount + 4; var9++) {
                  if (Math.abs(var8) == var7 || Math.abs(var9) == var7) {
                     for (int var10 = 1; var10 >= -1; var10--) {
                        class_2338 var11 = var5.method_10069(var8, var10, var9);
                        if (!var11.equals(var5.method_10074()) && isSafeNaturalGatherBlock(var1, var11)) {
                           var6.targets.add(var11);
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (var6.targets.size() < 2) {
            return false;
         }

         cancel(var0);
         ACTIVE.put(var0.method_5667(), var6);
         reportToPlayer(var0, var1, var2.method_5667(), "Блоков нет — ща быстро копну рядом и сразу построюсь!");
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasPickaxe(BoryaEntity var0) {
      if (var0 == null) {
         return false;
      }

      if (!isPickaxe(var0.method_6047()) && !isPickaxe(var0.method_6079())) {
         class_1263 var1 = var0.bag();
         if (var1 != null) {
            int var2 = Math.min(54, var1.method_5439());

            for (int var3 = 0; var3 < var2; var3++) {
               if (isPickaxe(var1.method_5438(var3))) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean canCraftPickaxeFromBag(BoryaEntity var0) {
      if (var0 != null && var0.bag() != null) {
         int var1 = 0;
         int var2 = 0;
         int var3 = 0;
         int var4 = 0;
         class_1263 var5 = var0.bag();
         int var6 = Math.min(54, var5.method_5439());

         for (int var7 = 0; var7 < var6; var7++) {
            class_1799 var8 = var5.method_5438(var7);
            if (!var8.method_7960()) {
               if (var8.method_31573(class_3489.field_15537)) {
                  var1 += var8.method_7947();
               } else if (var8.method_31573(class_3489.field_15539)) {
                  var2 += var8.method_7947();
               } else if (!var8.method_31574(class_2246.field_10445.method_8389()) && !var8.method_31574(class_2246.field_29031.method_8389())) {
                  if (class_7923.field_41178.method_10221(var8.method_7909()).method_12832().equals("stick")) {
                     var4 += var8.method_7947();
                  }
               } else {
                  var3 += var8.method_7947();
               }
            }
         }

         int var10 = var1 + var2 * 4;
         boolean var11 = var4 >= 2 || var10 >= 2;
         boolean var9 = var3 >= 3 || (var4 >= 2 ? var10 >= 3 : var10 >= 5);
         return var11 && var9;
      } else {
         return false;
      }
   }

   public static boolean hasNearbyTrees(class_3218 var0, BoryaEntity var1, int var2) {
      if (var0 != null && var1 != null) {
         class_2338 var3 = var1.method_24515();
         int var4 = Math.min(44, var2);

         for (int var5 = -var4; var5 <= var4; var5 += 2) {
            for (int var6 = -var4; var6 <= var4; var6 += 2) {
               if (var5 * var5 + var6 * var6 <= var4 * var4) {
                  int var7 = var3.method_10263() + var5;
                  int var8 = var3.method_10260() + var6;
                  if (var0.method_22340(new class_2338(var7, var3.method_10264(), var8))) {
                     for (byte var9 = -6; var9 <= 14; var9 += 2) {
                        class_2338 var10 = new class_2338(var7, var3.method_10264() + var9, var8);
                        if (var0.method_8320(var10).method_26164(class_3481.field_15475)) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static int parseRequestedCount(String var0) {
      if (var0 != null && !var0.isBlank()) {
         Matcher var1 = NUMBER_PATTERN.matcher(var0);
         return var1.find() ? Math.max(1, Math.min(128, Integer.parseInt(var1.group(1)))) : 0;
      } else {
         return 0;
      }
   }

   public static void startWoodCountWatcher(BoryaEntity var0, class_3218 var1, class_3222 var2, int var3) {
      if (var0 != null && var1 != null && var2 != null && var3 > 0) {
         BoryaSmartOrders.SmartJob var4 = new BoryaSmartOrders.SmartJob(
            BoryaSmartOrders.JobKind.WOOD_COUNT, var1, var2.method_5667(), var1.method_8510(), 1200L
         );
         var4.initialBagLogs = countLogsInBag(var0);
         var4.goalCount = var3;
         ACTIVE.put(var0.method_5667(), var4);
      }
   }

   private static int countLogsInBag(BoryaEntity var0) {
      int var1 = 0;
      if (var0.method_6047().method_31573(class_3489.field_15539)) {
         var1 += var0.method_6047().method_7947();
      }

      class_1263 var2 = var0.bag();
      if (var2 != null) {
         int var3 = Math.min(54, var2.method_5439());

         for (int var4 = 0; var4 < var3; var4++) {
            class_1799 var5 = var2.method_5438(var4);
            if (var5.method_31573(class_3489.field_15539)) {
               var1 += var5.method_7947();
            }
         }
      }

      return var1;
   }

   public static void tickAll(MinecraftServer var0) {
      if (!ACTIVE.isEmpty() && var0 != null) {
         Iterator var1 = ACTIVE.entrySet().iterator();

         while (var1.hasNext()) {
            Entry var2 = (Entry)var1.next();
            BoryaSmartOrders.SmartJob var3 = (BoryaSmartOrders.SmartJob)var2.getValue();
            if (var3 != null && var3.level != null) {
               long var4 = var3.level.method_8510();
               if (var4 > var3.untilTick) {
                  var1.remove();
               } else if (!(
                  var3.level.method_14190((UUID)var2.getKey()) instanceof BoryaEntity var7
                     && var7.method_5805()
                     && !var7.method_6113()
                     && var7.method_37908() == var3.level
               )) {
                  var1.remove();
               } else if (var4 >= var3.nextStepTick) {
                  var3.nextStepTick = var4 + 5L;

                  boolean var8 = switch (var3.kind) {
                     case LOOT -> tickLoot(var7, var3);
                     case PIT, BREAK_FAR -> tickBreakList(var7, var3);
                     case PLACE_AIM -> tickPlaceAim(var7, var3);
                     case AUTO_GATHER_BLOCKS -> tickAutoGather(var7, var3);
                     case WOOD_COUNT -> tickWoodCount(var7, var3);
                  };
                  if (!var8) {
                     Runnable var9 = var3.onComplete;
                     var1.remove();
                     if (var9 != null) {
                        try {
                           var9.run();
                        } catch (Throwable var11) {
                        }
                     }
                  }
               }
            } else {
               var1.remove();
            }
         }
      }
   }

   private static boolean tickLoot(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      class_3218 var2 = var1.level;
      List var3 = var2.method_8390(
         class_1542.class, var0.method_5829().method_1014(24.0), var0x -> var0x != null && var0x.method_5805() && !var0x.method_6983().method_7960()
      );
      if (var3.isEmpty()) {
         if (var1.doneCount > 0) {
            reportToPlayer(var0, var2, var1.playerId, "Собрал " + var1.doneCount + " шт. с земли в мешок!");
         }

         return false;
      } else {
         var3.sort(Comparator.comparingDouble(var1x -> var1x.method_5858(var0)));
         class_1542 var4 = (class_1542)var3.get(0);
         if (var0.method_5858(var4) <= 6.25) {
            class_1799 var5 = var4.method_6983().method_7972();
            int var6 = insertIntoBag(var0, var5);
            if (var6 > 0) {
               var1.doneCount += var6;
               var0.method_6104(class_1268.field_5808);
               var2.method_8396(null, var0.method_24515(), class_3417.field_15197, class_3419.field_15248, 0.5F, 1.2F);
               if (var5.method_7960()) {
                  var4.method_31472();
               } else {
                  var4.method_6979(var5);
               }

               return true;
            } else {
               reportToPlayer(var0, var2, var1.playerId, "Мешок забит! Собрал " + var1.doneCount + " шт.");
               return false;
            }
         } else {
            var0.method_5942().method_6335(var4, 1.3);
            return true;
         }
      }
   }

   private static boolean tickBreakList(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      class_3218 var2 = var1.level;

      while (!var1.targets.isEmpty() && !isSafeBreakableBlock(var2, var1.targets.get(0))) {
         var1.targets.remove(0);
      }

      if (var1.targets.isEmpty()) {
         if (var1.doneCount > 0) {
            String var6 = var1.kind == BoryaSmartOrders.JobKind.PIT
               ? "Выкопал яму (" + var1.doneCount + " бл.)!"
               : "Сломал указанные блоки (" + var1.doneCount + " шт.)!";
            reportToPlayer(var0, var2, var1.playerId, var6);
         }

         return false;
      } else {
         class_2338 var3 = var1.targets.get(0);
         if (var0.method_24515().method_10262(var3) <= 22.0) {
            var0.method_5942().method_6340();
            faceBlock(var0, var3);
            class_2680 var4 = var2.method_8320(var3);
            if (var2.method_8651(var3, false, var0)) {
               class_1799 var5 = new class_1799(var4.method_26204().method_8389());
               if (!var5.method_7960()) {
                  insertIntoBag(var0, var5);
               }

               var0.method_6104(class_1268.field_5808);
               var1.doneCount++;
            }

            var1.targets.remove(0);
            var1.stuckSteps = 0;
            return true;
         } else {
            if (stepApproachOrUnstick(var0, var2, var1, var3)) {
               return true;
            }

            var1.targets.remove(0);
            return !var1.targets.isEmpty();
         }
      }
   }

   private static boolean tickPlaceAim(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      class_3218 var2 = var1.level;
      if (var1.targets.isEmpty()) {
         return false;
      }

      class_2338 var3 = var1.targets.get(0);
      if (var0.method_24515().method_10262(var3) <= 22.0) {
         var0.method_5942().method_6340();
         int var4 = findMatchingBlockSlot(var0, var1.itemKeyword);
         if (var4 < 0) {
            reportToPlayer(var0, var2, var1.playerId, "В мешке не нашлось нужного блока для установки.");
            return false;
         }

         class_1263 var5 = var0.bag();
         class_1799 var6 = var5.method_5438(var4);
         if (var6.method_7909() instanceof class_1747 var7) {
            class_2680 var11 = var2.method_8320(var3);
            if (var11.method_26215() || var11.method_45474() || var11.method_27852(class_2246.field_42750) || var11.method_26164(class_3481.field_20339)) {
               if (!var11.method_26215()) {
                  var2.method_8651(var3, true, var0);
               }

               class_2680 var9 = var7.method_7711().method_9564();
               if (var2.method_8652(var3, var9, 3)) {
                  var6.method_7934(1);
                  if (var6.method_7960()) {
                     var5.method_5447(var4, class_1799.field_8037);
                  }

                  var5.method_5431();
                  var0.method_6104(class_1268.field_5808);
                  class_2498 var10 = var9.method_26231();
                  var2.method_8396(null, var3, var10.method_10598(), class_3419.field_15245, 0.8F, var10.method_10599());
                  reportToPlayer(var0, var2, var1.playerId, "Поставил «" + var9.method_26204().method_9518().getString() + "» туда, куда ты указал!");
               }
            }
         }

         return false;
      } else {
         return stepApproachOrUnstick(var0, var2, var1, var3);
      }
   }

   private static boolean tickAutoGather(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      class_3218 var2 = var1.level;
      if (BoryaSmartBuildTask.countBuildingBlocks(var0) >= var1.goalCount) {
         return false;
      }

      while (!var1.targets.isEmpty() && !isSafeNaturalGatherBlock(var2, var1.targets.get(0))) {
         var1.targets.remove(0);
      }

      if (var1.targets.isEmpty()) {
         if (BoryaSmartBuildTask.countBuildingBlocks(var0) <= 0) {
            var1.onComplete = null;
            reportToPlayer(var0, var2, var1.playerId, "Не нашлось блоков рядом — скинь земли или булыжника!");
         }

         return false;
      } else {
         class_2338 var3 = var1.targets.get(0);
         if (var0.method_24515().method_10262(var3) <= 20.0) {
            class_2680 var4 = var2.method_8320(var3);
            if (var2.method_8651(var3, false, var0)) {
               class_2248 var5 = var4.method_27852(class_2246.field_10219)
                  ? class_2246.field_10566
                  : (var4.method_27852(class_2246.field_10340) ? class_2246.field_10445 : var4.method_26204());
               insertIntoBag(var0, new class_1799(var5.method_8389()));
               var0.method_6104(class_1268.field_5808);
               var1.doneCount++;
            }

            var1.targets.remove(0);
            return true;
         } else {
            if (stepApproachOrUnstick(var0, var2, var1, var3)) {
               return true;
            }

            var1.targets.remove(0);
            return true;
         }
      }
   }

   private static boolean tickWoodCount(BoryaEntity var0, BoryaSmartOrders.SmartJob var1) {
      int var2 = countLogsInBag(var0) - var1.initialBagLogs;
      if (var2 >= var1.goalCount) {
         try {
            if (var0.tasks() != null) {
               var0.tasks().прервать(var0, "готово");
            }
         } catch (Throwable var4) {
         }

         reportToPlayer(var0, var1.level, var1.playerId, "Нарубил " + var2 + " брёвен, как ты просил!");
         return false;
      } else {
         return true;
      }
   }

   private static boolean stepApproachOrUnstick(BoryaEntity var0, class_3218 var1, BoryaSmartOrders.SmartJob var2, class_2338 var3) {
      class_2338 var4 = var0.method_24515();
      if (var2.lastPos != null && var2.lastPos.equals(var4)) {
         var2.stuckSteps++;
         if (var2.stuckSteps == 3) {
            class_2338 var5 = var4.method_10093(var0.method_5735());
            class_2680 var6 = var1.method_8320(var5);
            if (var6.method_26164(class_3481.field_15503) || var6.method_27852(class_2246.field_42750) || var6.method_26164(class_3481.field_20339)) {
               var1.method_8651(var5, true, var0);
            }

            if (var0.method_24828()) {
               var0.method_18800(var0.method_18798().field_1352, 0.44, var0.method_18798().field_1350);
               var0.field_6037 = true;
            }
         } else if (var2.stuckSteps >= 7) {
            return false;
         }
      } else {
         var2.stuckSteps = 0;
         var2.lastPos = var4;
      }

      var0.method_5942().method_6337(var3.method_10263() + 0.5, var3.method_10264(), var3.method_10260() + 0.5, 1.25);
      faceBlock(var0, var3);
      return true;
   }

   private static void faceBlock(BoryaEntity var0, class_2338 var1) {
      try {
         class_243 var2 = class_243.method_24953(var1);
         var0.method_5988().method_6230(var2.field_1352, var2.field_1351, var2.field_1350, 60.0F, 60.0F);
      } catch (Throwable var3) {
      }
   }

   private static boolean isSafeBreakableBlock(class_3218 var0, class_2338 var1) {
      if (var1.method_10264() > var0.method_31607() + 1 && var1.method_10264() < var0.method_31600() - 1) {
         class_2680 var2 = var0.method_8320(var1);
         if (!var2.method_26215() && var2.method_26227().method_15769() && !var2.method_31709()) {
            float var3 = var2.method_26214(var0, var1);
            if (!(var3 < 0.0F) && !(var3 > 15.0F)) {
               class_2248 var4 = var2.method_26204();
               if (var4 != class_2246.field_10316 && var4 != class_2246.field_10027 && var4 != class_2246.field_10613 && var4 != class_2246.field_9980) {
                  String var5 = class_7923.field_41175.method_10221(var4).method_12832().toLowerCase(Locale.ROOT);
                  return !var5.contains("bed") && !var5.contains("chest") && !var5.contains("furnace") && !var5.contains("shulker");
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean isSafeNaturalGatherBlock(class_3218 var0, class_2338 var1) {
      if (!isSafeBreakableBlock(var0, var1)) {
         return false;
      }

      class_2248 var2 = var0.method_8320(var1).method_26204();
      return var2 == class_2246.field_10566
         || var2 == class_2246.field_10219
         || var2 == class_2246.field_10253
         || var2 == class_2246.field_10515
         || var2 == class_2246.field_10471
         || var2 == class_2246.field_10340
         || var2 == class_2246.field_10445
         || var2 == class_2246.field_28888
         || var2 == class_2246.field_9979
         || var2 == class_2246.field_27165
         || var2 == class_2246.field_10115
         || var2 == class_2246.field_10508
         || var2 == class_2246.field_10474;
   }

   private static int findMatchingBlockSlot(BoryaEntity var0, String var1) {
      class_1263 var2 = var0.bag();
      if (var2 == null) {
         return -1;
      }

      int var3 = Math.min(54, var2.method_5439());

      for (int var4 = 0; var4 < var3; var4++) {
         class_1799 var5 = var2.method_5438(var4);
         if (!var5.method_7960() && var5.method_7909() instanceof class_1747 && itemStackMatchesRussian(var5, var1)) {
            return var4;
         }
      }

      return -1;
   }

   private static boolean itemStackMatchesRussian(class_1799 var0, String var1) {
      if (var1 != null && !var1.isBlank() && !var1.equals("all") && !var1.equals("блок")) {
         String var2 = class_7923.field_41178.method_10221(var0.method_7909()).method_12832().toLowerCase(Locale.ROOT);
         String var3 = var0.method_7964().getString().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (var3.contains(var1) || var2.contains(var1)) {
            return true;
         }

         if (var1.contains("ед") && var0.method_57826(class_9334.field_50075)) {
            return true;
         }

         if (!var1.contains("булыж") && !var1.contains("камен") || !var2.contains("cobblestone") && !var2.equals("stone")) {
            if (!var1.contains("земл") || !var2.equals("dirt") && !var2.equals("grass_block")) {
               if ((var1.contains("брев") || var1.contains("дерев") || var1.contains("дров")) && var0.method_31573(class_3489.field_15539)) {
                  return true;
               } else if (var1.contains("доск") && var0.method_31573(class_3489.field_15537)) {
                  return true;
               } else if (var1.contains("факел") && var2.contains("torch")) {
                  return true;
               } else if (var1.contains("верстак") && var2.equals("crafting_table")) {
                  return true;
               } else if (var1.contains("сундук") && var2.contains("chest")) {
                  return true;
               } else if (var1.contains("печк") && var2.contains("furnace")) {
                  return true;
               } else if (var1.contains("желез") && var2.contains("iron")) {
                  return true;
               } else if (var1.contains("алмаз") && var2.contains("diamond")) {
                  return true;
               } else {
                  return (var1.contains("угол") || var1.contains("угл")) && var2.contains("coal") ? true : var1.contains("палк") && var2.equals("stick");
               }
            } else {
               return true;
            }
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private static boolean isPickaxe(class_1799 var0) {
      return var0 != null
         && !var0.method_7960()
         && (var0.method_7909() instanceof class_1810 || class_7923.field_41178.method_10221(var0.method_7909()).method_12832().endsWith("_pickaxe"));
   }

   private static int insertIntoBag(BoryaEntity var0, class_1799 var1) {
      if (var0 != null && var0.bag() != null && var1 != null && !var1.method_7960()) {
         class_1263 var2 = var0.bag();
         int var3 = Math.min(54, var2.method_5439());
         int var4 = var1.method_7947();

         for (int var5 = 0; var5 < var3 && !var1.method_7960(); var5++) {
            class_1799 var6 = var2.method_5438(var5);
            if (!var6.method_7960() && class_1799.method_31577(var6, var1) && var6.method_7947() < var6.method_7914()) {
               int var7 = Math.min(var1.method_7947(), var6.method_7914() - var6.method_7947());
               var6.method_7933(var7);
               var1.method_7934(var7);
            }
         }

         for (int var8 = 0; var8 < var3 && !var1.method_7960(); var8++) {
            if (var2.method_5438(var8).method_7960()) {
               var2.method_5447(var8, var1.method_7972());
               var1.method_7939(0);
            }
         }

         var2.method_5431();
         return var4 - var1.method_7947();
      } else {
         return 0;
      }
   }

   private enum JobKind {
      LOOT,
      PIT,
      BREAK_FAR,
      PLACE_AIM,
      AUTO_GATHER_BLOCKS,
      WOOD_COUNT;
   }

   private static final class SmartJob {
      final BoryaSmartOrders.JobKind kind;
      final class_3218 level;
      final UUID playerId;
      final long untilTick;
      long nextStepTick;
      final List<class_2338> targets = new ArrayList<>();
      String itemKeyword = "";
      int doneCount = 0;
      int goalCount = 0;
      int initialBagLogs = 0;
      int stuckSteps = 0;
      class_2338 lastPos = null;
      Runnable onComplete = null;

      SmartJob(BoryaSmartOrders.JobKind var1, class_3218 var2, UUID var3, long var4, long var6) {
         this.kind = var1;
         this.level = var2;
         this.playerId = var3;
         this.untilTick = var4 + var6;
         this.nextStepTick = var4 + 2L;
      }
   }
}
